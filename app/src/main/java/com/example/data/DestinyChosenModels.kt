package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/**
 * Part 9 & Part 10: Destiny Chosen weekly lottery event models & repository.
 * DEFAULT is strictly OFF (enabled = false). When OFF, the event and lottery gifts
 * do NOT appear anywhere in the app.
 * Secret mystery number lives in `eventSecrets/destinyChosen` (Owner/Server ONLY).
 */
@Keep
@IgnoreExtraProperties
data class DestinyChosenConfigDoc(
    @DocumentId val id: String = "destinyChosen",
    val enabled: Boolean = false,
    val roundId: String = "round_1",
    val startDate: String = "",
    val endDate: String = "",
    val endTimeMs: Long = 0L,
    val mysteryMin: Long = 1L,
    val mysteryMax: Long = 999L,
    val poolContributionPct: Long = 15L, // % of lottery gift coin price added to prize pool
    val prizePoolCoins: Long = 0L,
    val goldRebateChancePct: Long = 20L, // Chance on every 10th premium gift
    val rankRewardTop1: String = "Sovereign Destiny Title + Royal Seat Effect",
    val rankRewardTop2to3: String = "Starlight Destiny Title + Glow Seat Effect",
    val rankRewardTop4to10: String = "Lucky Challenger Title",
    // Pipe-encoded strings for clean Firestore serialization without custom converters:
    // Gift: "id|name|price|tier|emoji"
    val lotteryGiftEntries: List<String> = listOf(
        "dc_normal_200|Star Lantern|200|NORMAL|🏮",
        "dc_premium_999|Destiny Crown|999|PREMIUM|👑"
    ),
    // Lucky / Premium / Mystery rewards: "tab|number|title|coins"
    val rewardEntries: List<String> = listOf(
        "PREMIUM|10|Rebate Chest (10th)|500",
        "PREMIUM|30|Golden Aura Box|1500",
        "PREMIUM|100|Sovereign Gift Pack|5000",
        "LUCKY|5|Lucky Spark Reward|200",
        "LUCKY|25|Lucky Star Reward|1000",
        "LUCKY|77|Fortune Crest Reward|3000",
        "MYSTERY|1|Range Narrow Ticket|100",
        "MYSTERY|2|Mystery Clue Charm|300",
        "MYSTERY|3|Jackpot Entry Badge|1000"
    ),
    val lastRoundPool: Long = 0L,
    val lastRoundWinnerName: String = "",
    val lastRoundWinningNumber: Long = 0L,
    val updatedAtMs: Long = 0L
)

/**
 * STRICTLY PRIVATE: stored in `eventSecrets/destinyChosen`.
 * Firestore rules restrict read AND write to `isAppOwner()` (server/admin SDK).
 */
@Keep
@IgnoreExtraProperties
data class DestinyChosenSecretDoc(
    val roundId: String = "round_1",
    val secretMysteryNumber: Long = 0L,
    val updatedAtMs: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class DestinyChosenProgressDoc(
    @DocumentId val uid: String = "",
    val roundId: String = "round_1",
    val totalLotteryGiftsSent: Long = 0L,
    val premiumGiftsSent: Long = 0L,
    val currentMin: Long = 1L,
    val currentMax: Long = 999L,
    val lastDrawnNumber: Long = 0L,
    val claimedRewardKeys: List<String> = emptyList(),
    val updatedAtMs: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class DestinyChosenRankEntry(
    @DocumentId val uid: String = "",
    val displayName: String = "",
    val avatarEmoji: String = "✨",
    val customDpUri: String = "",
    val totalSpentCoins: Long = 0L,
    val weekId: String = "this_week"
)

data class DestinyLotteryGift(
    val id: String,
    val name: String,
    val priceCoins: Long,
    val tier: String, // NORMAL or PREMIUM
    val emoji: String
)

data class DestinyRewardTier(
    val tab: String, // PREMIUM, LUCKY, MYSTERY
    val targetNumber: Long,
    val title: String,
    val rewardCoins: Long
) {
    val claimKey: String get() = "${tab}_${targetNumber}"
}

object DestinyChosenParser {
    fun parseGifts(entries: List<String>): List<DestinyLotteryGift> = entries.mapNotNull { raw ->
        val p = raw.split("|")
        if (p.size < 4) return@mapNotNull null
        DestinyLotteryGift(
            id = p[0],
            name = p[1],
            priceCoins = p[2].toLongOrNull()?.coerceAtLeast(1L) ?: 200L,
            tier = p[3].uppercase().ifBlank { "NORMAL" },
            emoji = p.getOrNull(4)?.ifBlank { "🎁" } ?: "🎁"
        )
    }

    fun encodeGift(gift: DestinyLotteryGift): String =
        "${gift.id}|${gift.name.replace("|", " ").trim()}|${gift.priceCoins}|${gift.tier}|${gift.emoji}"

    fun parseRewards(entries: List<String>): List<DestinyRewardTier> = entries.mapNotNull { raw ->
        val p = raw.split("|")
        if (p.size < 4) return@mapNotNull null
        DestinyRewardTier(
            tab = p[0].uppercase(),
            targetNumber = p[1].toLongOrNull()?.coerceAtLeast(1L) ?: 1L,
            title = p[2],
            rewardCoins = p[3].toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        )
    }

    fun encodeReward(reward: DestinyRewardTier): String =
        "${reward.tab}|${reward.targetNumber}|${reward.title.replace("|", " ").trim()}|${reward.rewardCoins}"
}

class DestinyChosenRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )
    private val configRef get() = db.collection("eventConfig").document("destinyChosen")
    private val secretRef get() = db.collection("eventSecrets").document("destinyChosen")

    fun observeConfig(): Flow<DestinyChosenConfigDoc> = configRef.snapshots()
        .map { snap -> snap.toObject(DestinyChosenConfigDoc::class.java) ?: DestinyChosenConfigDoc(enabled = false) }
        .catch { emit(DestinyChosenConfigDoc(enabled = false)) }

    fun observeProgress(uid: String): Flow<DestinyChosenProgressDoc> =
        db.collection("destinyProgress").document(uid).snapshots()
            .map { snap -> snap.toObject(DestinyChosenProgressDoc::class.java) ?: DestinyChosenProgressDoc(uid = uid) }
            .catch { emit(DestinyChosenProgressDoc(uid = uid)) }

    fun observeRankings(weekId: String): Flow<List<DestinyChosenRankEntry>> =
        db.collection("destinyRanks").document(weekId).collection("entries")
            .orderBy("totalSpentCoins", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(30)
            .snapshots()
            .map { snap -> snap.toObjects(DestinyChosenRankEntry::class.java) }
            .catch { emit(emptyList()) }

    suspend fun saveConfig(config: DestinyChosenConfigDoc): Result<Unit> = runCatching {
        configRef.set(config.copy(updatedAtMs = System.currentTimeMillis())).await()
    }

    suspend fun resetSecretNumber(roundId: String, min: Long, max: Long): Result<Long> = runCatching {
        val lo = min.coerceAtLeast(1L)
        val hi = max.coerceAtLeast(lo + 1L)
        val secret = Random.nextLong(lo, hi + 1L)
        secretRef.set(
            DestinyChosenSecretDoc(
                roundId = roundId,
                secretMysteryNumber = secret,
                updatedAtMs = System.currentTimeMillis()
            )
        ).await()
        secret
    }

    suspend fun claimReward(uid: String, roundId: String, reward: DestinyRewardTier): Result<Unit> = runCatching {
        val ref = db.collection("destinyProgress").document(uid)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            val doc = snap.toObject(DestinyChosenProgressDoc::class.java) ?: DestinyChosenProgressDoc(uid = uid, roundId = roundId)
            if (reward.claimKey in doc.claimedRewardKeys) {
                throw IllegalStateException("Already claimed this reward.")
            }
            val nextKeys = doc.claimedRewardKeys + reward.claimKey
            tx.set(ref, doc.copy(claimedRewardKeys = nextKeys, updatedAtMs = System.currentTimeMillis()))
        }.await()
    }
}
