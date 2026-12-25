package com.example.data

/**
 * Pure domain helpers for ZYRO gift tiers, Gold return attribution, Guard aggregation
 * idempotency, Family uniqueness, and Daily Task reward state transitions.
 * Kept Android-free so Robolectric/JUnit tests can verify every critical invariant directly.
 */
enum class GiftAnimationTier { SMALL, MEDIUM, BIG }

enum class FamilyTaskUiState { NOT_STARTED, IN_PROGRESS, CLAIM_AVAILABLE, CLAIMED }

object ZyroDomainRules {

    const val MEDIUM_GIFT_THRESHOLD = 1_000L
    const val BIG_GIFT_THRESHOLD = 10_000L
    const val GLOBAL_GIFT_BANNER_THRESHOLD = 10_000L
    const val ROYAL_TIGER_GIFT_ID = "g_royal_tiger"
    const val LAMBORGHINI_GIFT_ID = "g_lamborghini"
    const val RAINBOW_LAMBORGHINI_GIFT_ID = "g_rainbow_lamborghini"
    const val DIAMOND_JET_GIFT_ID = "g_diamond_jet"
    const val IMPERIAL_PRIVATE_JET_GIFT_ID = "g_imperial_private_jet"
    const val ROYAL_YACHT_GIFT_ID = "g_royal_yacht"
    const val SOVEREIGN_CROWN_GIFT_ID = "g_sovereign_crown"
    const val ZYRO_LEGENDARY_GIFT_ID = "g_zyro_legendary"
    const val ZYRO_LEGENDARY_PRICE = 1_305_200L
    const val ZYRO_LEGENDARY_DURATION_MS = 7_500L
    const val ZYRO_OWNER_FRAME_ID = "frm_zyro_owner_vip"
    const val ZYRO_OWNER_FRAME_NAME = "ZYRO Sovereign VIP"
    const val ZYRO_OWNER_ENTRANCE_ID = "ent_zyro_owner_royal"
    const val ZYRO_OWNER_ENTRANCE_NAME = "ZYRO Royal Sovereign Entry"
    const val ZYRO_OWNER_SEAT_ID = "seat_zyro_owner_royal"
    const val ZYRO_OWNER_SEAT_NAME = "ZYRO Royal Sovereign Throne"
    const val FRAME_EXPIRY_PREFIX = "fexp_"
    const val DEFAULT_TIMED_FRAME_DAYS = 7L
    const val SHOP_RING_PREFIX = "sring_"
    const val SHOP_TOKEN_PREFIX = "stok_"
    const val RIBBON_LINK_PREFIX = "rib_"
    const val RIBBON_MIN_GUARD_POINTS = 1_000L
    const val COMBO_WINDOW_MS = 3_000L
    const val MAX_PROCESSED_EVENT_IDS = 120

    fun isPermanentOwnerFrame(frameId: String): Boolean =
        frameId.equals(ZYRO_OWNER_FRAME_ID, ignoreCase = true)

    fun isPermanentOwnerEntrance(entranceId: String): Boolean =
        entranceId.equals(ZYRO_OWNER_ENTRANCE_ID, ignoreCase = true)

    fun isPermanentOwnerSeat(seatId: String): Boolean =
        seatId.equals(ZYRO_OWNER_SEAT_ID, ignoreCase = true)

    fun isPermanentOwnerItem(itemId: String): Boolean =
        isPermanentOwnerFrame(itemId) || isPermanentOwnerEntrance(itemId) || isPermanentOwnerSeat(itemId)

    fun parseFrameExpiries(backpackEntries: List<String>): Map<String, Long> {
        val out = LinkedHashMap<String, Long>()
        backpackEntries.forEach { raw ->
            if (raw.startsWith(FRAME_EXPIRY_PREFIX)) {
                val body = raw.removePrefix(FRAME_EXPIRY_PREFIX)
                val sep = body.lastIndexOf(':')
                if (sep > 0) {
                    val fid = body.substring(0, sep)
                    val exp = body.substring(sep + 1).toLongOrNull() ?: 0L
                    if (fid.isNotBlank() && exp > 0L && exp != Long.MAX_VALUE) {
                        out[fid] = exp
                    }
                }
            }
        }
        return out
    }

    fun isFrameActive(frameId: String, expiresAtMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (isPermanentOwnerFrame(frameId)) return true
        return expiresAtMs > nowMs && expiresAtMs != Long.MAX_VALUE
    }

    fun upsertFrameExpiryEntry(
        entries: List<String>,
        frameId: String,
        expiresAtMs: Long,
        nowMs: Long = System.currentTimeMillis()
    ): List<String> {
        val filtered = entries.filterNot { raw ->
            raw.startsWith("$FRAME_EXPIRY_PREFIX$frameId:") ||
                (raw.startsWith(FRAME_EXPIRY_PREFIX) &&
                    (raw.substringAfterLast(':').toLongOrNull() ?: 0L).let { it == Long.MAX_VALUE || it <= nowMs })
        }
        return (filtered + "$FRAME_EXPIRY_PREFIX$frameId:$expiresAtMs").takeLast(60)
    }

    fun giftTierFor(coinCost: Long): GiftAnimationTier = when {
        coinCost >= BIG_GIFT_THRESHOLD -> GiftAnimationTier.BIG
        coinCost >= MEDIUM_GIFT_THRESHOLD -> GiftAnimationTier.MEDIUM
        else -> GiftAnimationTier.SMALL
    }

    /**
     * Exact duration scaling (longer & more dramatic for pricier gifts):
     * - ZYRO Legendary Signature (1,305,200 G / 13L+): FULL uploaded video (~7.5s, also waits for completion)
     * - 1,300,000 G (13 Lakh Sovereign Crown / Imperial Private Jet / Celestial Sky Palace): 11.0s
     * - 880,000–1,299,999 G (Golden Phoenix Throne): 10.5s
     * - 650,000–879,999 G (Imperial Dragon King): 10.0s
     * - 480,000–649,999 G (Rainbow Lamborghini): 9.5s
     * - 380,000–479,999 G (Royal Super Yacht): 9.0s
     * - 240,000–379,999 G (Sky Mirage Cruiser / Diamond Jet): 8.5s
     * - 180,000–239,999 G (Lamborghini): 8.0s
     * - Royal Tiger (50,000 G): 8.5s roaring charge
     * - 10,000–179,999 G: 6.5s–8.0s
     * - 1,000–9,999 G: 4.2s–5.4s
     * - < 1,000 G: 2.2s compact seat animation
     */
    fun giftDurationMsFor(giftId: String, coinCost: Long): Long = when {
        giftId.equals(ZYRO_LEGENDARY_GIFT_ID, ignoreCase = true) -> ZYRO_LEGENDARY_DURATION_MS
        giftId.equals(SOVEREIGN_CROWN_GIFT_ID, ignoreCase = true) ||
            giftId.equals(IMPERIAL_PRIVATE_JET_GIFT_ID, ignoreCase = true) ||
            coinCost >= 1_300_000L -> 11_000L
        coinCost >= 880_000L -> 10_500L
        coinCost >= 650_000L -> 10_000L
        giftId.equals(RAINBOW_LAMBORGHINI_GIFT_ID, ignoreCase = true) || coinCost >= 480_000L -> 9_500L
        coinCost >= 380_000L -> 9_000L
        giftId.equals(DIAMOND_JET_GIFT_ID, ignoreCase = true) || coinCost >= 240_000L -> 8_500L
        giftId.equals(ROYAL_TIGER_GIFT_ID, ignoreCase = true) -> 8_500L
        giftId.equals(LAMBORGHINI_GIFT_ID, ignoreCase = true) || coinCost >= 180_000L -> 8_000L
        coinCost >= 50_000L -> 8_000L
        coinCost >= 10_000L -> 6_500L
        coinCost >= 2_000L -> 5_400L
        coinCost >= MEDIUM_GIFT_THRESHOLD -> 4_200L
        else -> 2_200L
    }

    /**
     * Computes how much Gold Return is credited to the RECEIVER's account vs sender.
     * Per ZYRO economy rule:
     * - When sender gifts another user (senderUid != receiverUid), the displayed Gold Return
     *   is credited directly to the RECEIVER's balance (and Charm is credited to receiver).
     * - When sender gifts self (senderUid == receiverUid), sender IS the receiver so return
     *   Gold is credited back to their own balance.
     */
    data class GiftCreditAllocation(
        val senderNetDelta: Long,
        val receiverGoldReturn: Long,
        val receiverCharmAdded: Long
    )

    fun computeGiftAllocation(
        senderUid: String,
        receiverUid: String,
        totalCost: Long,
        charmAdded: Long,
        returnGold: Long
    ): GiftCreditAllocation {
        val safeCost = totalCost.coerceAtLeast(0L)
        val safeCharm = charmAdded.coerceAtLeast(0L)
        val safeReturn = returnGold.coerceAtLeast(0L)
        val isSelf = receiverUid.isBlank() || senderUid == receiverUid
        return if (isSelf) {
            GiftCreditAllocation(
                senderNetDelta = -safeCost + safeReturn,
                receiverGoldReturn = safeReturn,
                receiverCharmAdded = safeCharm
            )
        } else {
            GiftCreditAllocation(
                senderNetDelta = -safeCost,
                receiverGoldReturn = safeReturn,
                receiverCharmAdded = safeCharm
            )
        }
    }

    /**
     * Idempotent Guard record update: if [eventId] was already processed, returns the exact
     * existing record unchanged so duplicate listeners or retries NEVER double-count.
     */
    fun applyGuardGiftContribution(
        existing: GuardRecord?,
        targetUid: String,
        senderUid: String,
        senderZyroId: String,
        senderName: String,
        senderAvatar: String,
        senderDpUri: String,
        giftCharm: Long,
        eventId: String
    ): GuardRecord? {
        if (senderUid.isBlank() || targetUid.isBlank() || senderUid == targetUid || giftCharm <= 0L) {
            return existing
        }
        val prevIds = existing?.processedEventIds.orEmpty()
        if (eventId.isNotBlank() && eventId in prevIds) {
            return existing
        }
        val nextGift = (existing?.giftCharm ?: 0L) + giftCharm
        val nextProtect = existing?.protectCharm ?: 0L
        val nextIds = if (eventId.isNotBlank()) {
            (prevIds + eventId).takeLast(MAX_PROCESSED_EVENT_IDS)
        } else prevIds
        return GuardRecord(
            id = "${targetUid}_${senderUid}",
            targetUid = targetUid,
            senderUid = senderUid,
            senderZyroId = senderZyroId,
            senderName = senderName.ifBlank { "Gifter" },
            senderAvatar = senderAvatar.ifBlank { "🎁" },
            senderDpUri = senderDpUri,
            giftCharm = nextGift,
            protectCharm = nextProtect,
            totalCharm = nextGift + nextProtect,
            processedEventIds = nextIds
        )
    }

    fun familyTaskClaimDocId(familyId: String, uid: String, taskId: String, utcDayKey: String): String =
        "${familyId}_${uid}_${taskId}_${utcDayKey}".replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)

    fun resolveFamilyTaskState(
        completedOnServer: Boolean,
        alreadyClaimedToday: Boolean,
        hasStartedProgress: Boolean
    ): FamilyTaskUiState = when {
        alreadyClaimedToday -> FamilyTaskUiState.CLAIMED
        completedOnServer -> FamilyTaskUiState.CLAIM_AVAILABLE
        hasStartedProgress -> FamilyTaskUiState.IN_PROGRESS
        else -> FamilyTaskUiState.NOT_STARTED
    }

    /** Should the sender pill merge as a combo (within 3s, same sender + same gift)? */
    fun shouldExtendCombo(
        activeSenderName: String,
        activeGiftId: String,
        lastTriggeredMs: Long,
        newSenderName: String,
        newGiftId: String,
        nowMs: Long
    ): Boolean = activeSenderName == newSenderName &&
        activeGiftId == newGiftId &&
        (nowMs - lastTriggeredMs) in 0L..COMBO_WINDOW_MS
}
