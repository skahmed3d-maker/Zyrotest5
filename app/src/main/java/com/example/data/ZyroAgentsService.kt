package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ZyroAgentsAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class ReporterVerdict(
    val verdict: String,
    val recommendedAction: String,
    val confidenceNote: String
)

data class JudgeAward(
    val title: String,
    val achievementMessage: String,
    val bonusTip: String
)

/**
 * Powers ZYRO's three AI Agents via Firebase AI Logic (no API key required):
 * - Judge Agent: titles, achievements, rewards, and level-up notifications
 * - Reporter Agent: evidence review & policy action recommendation (NO_ACTION, CHAT_BAN, BAN_1D, BAN_7D, PERMANENT)
 * - Room Invitation Agent: personalized invite messages for eligible followers (never auto-joins)
 */
class ZyroAgentsService {

    private val reporterSchema = Schema.obj(
        properties = mapOf(
            "verdict" to Schema.string(description = "Concise neutral policy review summary"),
            "recommendedAction" to Schema.enumeration(
                values = listOf("NO_ACTION", "CHAT_BAN", "BAN_1D", "BAN_7D", "PERMANENT"),
                description = "Proportional moderation action per policy"
            ),
            "confidenceNote" to Schema.string(description = "Brief note explaining why this action fits the evidence")
        )
    )

    private val judgeSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short celebratory achievement title"),
            "achievementMessage" to Schema.string(description = "Friendly level-up or reward notification copy"),
            "bonusTip" to Schema.string(description = "Transparent next non-wagering milestone tip")
        )
    )

    private fun buildJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun buildTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val reporterPrimary by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, reporterSchema) }
    private val reporterFallback by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, reporterSchema) }

    private val judgePrimary by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, judgeSchema) }
    private val judgeFallback by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, judgeSchema) }

    private val invitePrimary by lazy { buildTextModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val inviteFallback by lazy { buildTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun isFirebaseReady(): Boolean = runCatching { FirebaseApp.getInstance() }.isSuccess

    suspend fun reviewReportWithReporterAgent(
        targetZyroId: String,
        category: String,
        evidence: String
    ): Result<ReporterVerdict> = if (!isFirebaseReady()) {
        Result.success(
            ReporterVerdict(
                verdict = "[Placeholder — Firebase required] Report for $targetZyroId ($category) queued for manual review.",
                recommendedAction = "NO_ACTION",
                confidenceNote = "AI Reporter Agent requires Firebase AI Logic to be enabled."
            )
        )
    } else try {
        val prompt = """
            You are the ZYRO Reporter Agent reviewing a user safety report.
            Target ZYRO ID: $targetZyroId
            Category: $category
            Evidence: $evidence
            Recommend the fairest proportional policy action (NO_ACTION, CHAT_BAN, BAN_1D, BAN_7D, or PERMANENT).
            Keep the verdict concise, neutral, and focused on community safety.
        """.trimIndent()

        val rawJson = runWithFallback(reporterPrimary, reporterFallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val json = JSONObject(rawJson)
        Result.success(
            ReporterVerdict(
                verdict = json.getString("verdict"),
                recommendedAction = json.getString("recommendedAction"),
                confidenceNote = json.getString("confidenceNote")
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Reporter Agent failed", e)
        Result.failure(e)
    }

    suspend fun generateJudgeAward(
        displayName: String,
        chancePoints: Long,
        badgeName: String,
        loginStreak: Long
    ): Result<JudgeAward> = if (!isFirebaseReady()) {
        Result.success(
            JudgeAward(
                title = "Placeholder Award ($badgeName)",
                achievementMessage = "[Placeholder — Firebase required] $displayName has $chancePoints Charm Points and a $loginStreak-day streak.",
                bonusTip = "Enable Firebase AI Logic to unlock personalized AI Judge awards."
            )
        )
    } else try {
        val prompt = """
            You are the ZYRO Judge Agent celebrating a user's honest progression (no gambling or wagering).
            User: $displayName
            Badge: $badgeName
            Chance Points: $chancePoints
            Daily Streak: $loginStreak days
            Write a short achievement title, a crisp notification message, and one transparent next-milestone tip.
        """.trimIndent()

        val rawJson = runWithFallback(judgePrimary, judgeFallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val json = JSONObject(rawJson)
        Result.success(
            JudgeAward(
                title = json.getString("title"),
                achievementMessage = json.getString("achievementMessage"),
                bonusTip = json.getString("bonusTip")
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Judge Agent failed", e)
        Result.failure(e)
    }

    suspend fun draftRoomInvitation(
        roomTitle: String,
        category: String,
        hostName: String
    ): Result<String> = if (!isFirebaseReady()) {
        Result.success("[Placeholder — Firebase required] $hostName invites you to join '$roomTitle' ($category). Tap to join anytime!")
    } else try {
        val prompt = """
            You are the ZYRO Room Invitation Agent.
            Draft ONE concise, warm invitation notification (max 25 words) from host "$hostName"
            for their $category room titled "$roomTitle".
            Remind followers clearly they can tap to join if interested (no automatic join, no spam).
        """.trimIndent()

        val text = runWithFallback(invitePrimary, inviteFallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) sb.append(delta)
            }
            sb.toString().trim()
        }
        if (text.isBlank()) Result.failure(IllegalStateException("Empty invitation returned."))
        else Result.success(text)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Room Invitation Agent failed", e)
        Result.failure(e)
    }
}
