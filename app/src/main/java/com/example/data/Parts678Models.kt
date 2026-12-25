package com.example.data

import androidx.annotation.Keep
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Shared models & pure helpers for Parts 6, 7, and 8:
 * - CP Ring request & mutual divorce docs (3000+ guard points requirement)
 * - Owner Action Audit Log (immutable record of every owner action)
 * - Ban / Disabled evaluation & remaining time formatting
 * - Family next milestone fix (prevents "3123323 / 8000" display bug)
 */
const val RING_MIN_GUARD_POINTS = 3_000L

@Keep
@IgnoreExtraProperties
data class CpRequestDoc(
    @DocumentId val id: String = "",
    val kind: String = "CP_REQUEST", // "CP_REQUEST" or "DIVORCE_REQUEST"
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "REJECTED", "CANCELLED"
    val fromUid: String = "",
    val fromZyroId: String = "",
    val fromName: String = "",
    val fromAvatar: String = "💍",
    val fromDpUri: String = "",
    val toUid: String = "",
    val toZyroId: String = "",
    val toName: String = "",
    val toAvatar: String = "✨",
    val toDpUri: String = "",
    val ringItemId: String = "",
    val ringName: String = "",
    val ringPrice: Long = 0L,
    val ringCharm: Long = 0L,
    val guardPointsAtSend: Long = 0L,
    val charmGrantedOnce: Boolean = false,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class OwnerAuditLogDoc(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorZyroId: String = "",
    val action: String = "",
    val targetType: String = "", // USER, ROOM, FAMILY, ECONOMY, REPORT, MOMENT, SYSTEM
    val targetId: String = "",
    val targetLabel: String = "",
    val detail: String = "",
    val createdAtMs: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class RoomReportDoc(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val messageId: String = "",
    val photoId: String = "",
    val reporterUid: String = "",
    val targetUid: String = "",
    val targetName: String = "",
    val reason: String = "",
    val status: String = "OPEN", // OPEN, RESOLVED, DISMISSED
    val resolutionNote: String = "",
    val createdAtMs: Long = 0L
)

data class BanCheckResult(
    val isLockedOut: Boolean,
    val title: String,
    val reason: String,
    val remainingLabel: String
)

fun formatDurationRemaining(untilMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    if (untilMs <= 0L) return "Permanent"
    val diff = (untilMs - nowMs).coerceAtLeast(0L)
    if (diff == 0L) return "Expired"
    val days = diff / 86_400_000L
    val hours = (diff % 86_400_000L) / 3_600_000L
    val mins = (diff % 3_600_000L) / 60_000L
    return when {
        days >= 30L -> "${days / 30L}mo ${days % 30L}d left"
        days >= 1L -> "${days}d ${hours}h left"
        hours >= 1L -> "${hours}h ${mins}m left"
        else -> "${mins.coerceAtLeast(1L)}m left"
    }
}

fun isUserCurrentlyBanned(account: UserAccount, nowMs: Long = System.currentTimeMillis()): BanCheckResult {
    if (account.disabled) {
        return BanCheckResult(
            isLockedOut = true,
            title = "Account Disabled",
            reason = account.banReason.ifBlank { "This ZYRO ID has been disabled by the App Owner." },
            remainingLabel = "Disabled"
        )
    }
    val status = account.banStatus.uppercase()
    if (status == "PERMANENT") {
        return BanCheckResult(
            isLockedOut = true,
            title = "Account Permanently Banned",
            reason = account.banReason.ifBlank { "Violation of ZYRO community guidelines." },
            remainingLabel = "Permanent"
        )
    }
    if (status in setOf("BAN_1D", "BAN_7D", "TIMED")) {
        val active = account.banUntilMs == 0L || account.banUntilMs > nowMs
        if (active) {
            return BanCheckResult(
                isLockedOut = true,
                title = "Account Temporarily Banned",
                reason = account.banReason.ifBlank { "Temporarily suspended by moderation." },
                remainingLabel = if (account.banUntilMs > 0L) formatDurationRemaining(account.banUntilMs, nowMs) else status
            )
        }
    }
    return BanCheckResult(false, "", "", "")
}

/**
 * Fixes Point 21 bug where activeness displayed "3123323 / 8000".
 * Always derives the TRUE level and the NEXT milestone strictly above current activityPoints.
 */
data class FamilyMilestoneProgress(
    val effectiveLevel: Int,
    val currentPoints: Long,
    val nextMilestone: Long,
    val previousMilestone: Long,
    val progressFraction: Float,
    val isMaxLevel: Boolean
)

fun computeFamilyMilestone(activityPoints: Long, storedLevel: Int): FamilyMilestoneProgress {
    val safePts = activityPoints.coerceAtLeast(0L)
    val thresholds = ZyroCatalog.familyLevelThresholds
    val derivedLvl = ZyroCatalog.familyLevelForActiveness(safePts)
    val effectiveLvl = maxOf(derivedLvl, storedLevel.coerceIn(1, ZyroCatalog.FAMILY_MAX_LEVEL))
        .coerceIn(1, ZyroCatalog.FAMILY_MAX_LEVEL)
    val nextIdx = thresholds.indexOfFirst { it > safePts }
    if (nextIdx == -1) {
        val cap = thresholds.last().coerceAtLeast(1L)
        return FamilyMilestoneProgress(
            effectiveLevel = ZyroCatalog.FAMILY_MAX_LEVEL,
            currentPoints = safePts,
            nextMilestone = maxOf(cap, safePts),
            previousMilestone = cap,
            progressFraction = 1f,
            isMaxLevel = true
        )
    }
    val nextGoal = thresholds[nextIdx]
    val prevGoal = if (nextIdx > 0) thresholds[nextIdx - 1] else 0L
    val span = (nextGoal - prevGoal).coerceAtLeast(1L)
    val prog = ((safePts - prevGoal).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    return FamilyMilestoneProgress(
        effectiveLevel = nextIdx.coerceIn(1, ZyroCatalog.FAMILY_MAX_LEVEL),
        currentPoints = safePts,
        nextMilestone = nextGoal,
        previousMilestone = prevGoal,
        progressFraction = prog,
        isMaxLevel = false
    )
}
