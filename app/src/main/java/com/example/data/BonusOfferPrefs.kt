package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class RotatingBonusPackSpec(
    val id: String,
    val title: String,
    val pricePkr: Long,
    val originalPricePkr: Long,
    val goldCoins: Long,
    val giftLabel: String,
    val entranceLabel: String,
    val bubbleId: String,
    val bubbleLabel: String,
    val emoji: String,
    val discountTag: String
)

/**
 * Per-UID client-side tracker for:
 * - One-time daily bonus visibility (purchased bonus disappears immediately until tomorrow).
 * - First-time Monthly VIP pricing (Rs 900 first time -> Rs 2,500 on repeat purchases).
 * - Deterministic 7-day rotating bonus rewards (same Gold coins, new gift/entrance/bubble weekly).
 * - Active timed chat bubble unlocked from bonuses so MessagesScreen displays it immediately.
 */
object BonusOfferPrefs {
    private const val PREF_NAME = "zyro_bonus_offers"
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    const val WEEK_MS = 7L * DAY_MS

    const val FIRST_TIME_VIP_PRICE_PKR = 900L
    const val REPEAT_VIP_PRICE_PKR = 2500L

    private fun safeUid(uid: String) = uid.ifBlank { "guest" }

    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentWeekIndex(nowMs: Long = System.currentTimeMillis()): Int =
        ((nowMs / WEEK_MS) % 4L).toInt()

    fun millisUntilNextRotation(nowMs: Long = System.currentTimeMillis()): Long {
        val rem = nowMs % WEEK_MS
        return (WEEK_MS - rem).coerceAtLeast(1000L)
    }

    fun formatRotationCountdown(nowMs: Long = System.currentTimeMillis()): String {
        val remSec = (millisUntilNextRotation(nowMs) / 1000L).coerceAtLeast(0L)
        val days = remSec / 86_400L
        val hours = (remSec % 86_400L) / 3_600L
        val mins = (remSec % 3_600L) / 60L
        val secs = remSec % 60L
        return if (days > 0L) {
            "%dd %02d:%02d:%02d".format(days, hours, mins, secs)
        } else {
            "%02d:%02d:%02d".format(hours, mins, secs)
        }
    }

    private val rotatingGifts = listOf(
        "Velvet Rose ×5",
        "Golden Eagle ×1",
        "Flame Wolf ×1",
        "Galaxy Rocket ×1"
    )

    private val rotatingEntrances = listOf(
        "Royal Palace Carpet (7d)",
        "Cyber Hypercar Entry (7d)",
        "Starry Sky Carpet (7d)",
        "Crystal Entry (7d)"
    )

    private val rotatingBubbles = listOf(
        "bub_gold" to "ZYRO Gold Crown Bubble",
        "bub_sapphire" to "Sapphire Spark Bubble",
        "bub_rose_foil" to "Royal Rose Foil Bubble",
        "bub_fire" to "Fire Dragon Bubble"
    )

    fun rotatingBonusPacks(nowMs: Long = System.currentTimeMillis()): List<RotatingBonusPackSpec> {
        val w = currentWeekIndex(nowMs)
        val g1 = rotatingGifts[w % rotatingGifts.size]
        val g2 = rotatingGifts[(w + 1) % rotatingGifts.size]
        val g3 = rotatingGifts[(w + 2) % rotatingGifts.size]
        val e1 = rotatingEntrances[w % rotatingEntrances.size]
        val e2 = rotatingEntrances[(w + 1) % rotatingEntrances.size]
        val e3 = rotatingEntrances[(w + 2) % rotatingEntrances.size]
        val b1 = rotatingBubbles[w % rotatingBubbles.size]
        val b2 = rotatingBubbles[(w + 1) % rotatingBubbles.size]
        val b3 = rotatingBubbles[(w + 2) % rotatingBubbles.size]
        return listOf(
            RotatingBonusPackSpec(
                id = "bonus_900",
                title = "900 Bonus Pack",
                pricePkr = 900L,
                originalPricePkr = 1800L,
                goldCoins = 1800L,
                giftLabel = g1,
                entranceLabel = e1,
                bubbleId = b1.first,
                bubbleLabel = "${b1.second} (3d)",
                emoji = "🎁",
                discountTag = "50% OFF · 1×/DAY"
            ),
            RotatingBonusPackSpec(
                id = "bonus_1800",
                title = "1,800 Royal Bonus",
                pricePkr = 1800L,
                originalPricePkr = 3600L,
                goldCoins = 3600L,
                giftLabel = g2,
                entranceLabel = e2,
                bubbleId = b2.first,
                bubbleLabel = "${b2.second} (7d)",
                emoji = "👑",
                discountTag = "HOT · 1×/DAY"
            ),
            RotatingBonusPackSpec(
                id = "bonus_4000",
                title = "4,000 Sovereign Bonus",
                pricePkr = 4000L,
                originalPricePkr = 8000L,
                goldCoins = 10000L,
                giftLabel = g3,
                entranceLabel = e3,
                bubbleId = b3.first,
                bubbleLabel = "${b3.second} (15d)",
                emoji = "💎",
                discountTag = "MEGA · 1×/DAY"
            )
        )
    }

    fun firstRechargeRotation(nowMs: Long = System.currentTimeMillis()): RotatingBonusPackSpec {
        val w = currentWeekIndex(nowMs)
        val bubble = rotatingBubbles[w % rotatingBubbles.size]
        return RotatingBonusPackSpec(
            id = "first_recharge",
            title = "First Recharge Benefits",
            pricePkr = 300L,
            originalPricePkr = 900L,
            goldCoins = 600L,
            giftLabel = rotatingGifts[w % rotatingGifts.size],
            entranceLabel = rotatingEntrances[w % rotatingEntrances.size],
            bubbleId = bubble.first,
            bubbleLabel = "${bubble.second} (3d)",
            emoji = "🌟",
            discountTag = "1×/DAY"
        )
    }

    fun getPurchasedBonusIdsToday(
        context: Context,
        uid: String,
        day: String = todayKey()
    ): Set<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet("bought_${safeUid(uid)}_$day", emptySet())?.toSet() ?: emptySet()
    }

    fun isBonusPurchasedToday(
        context: Context,
        uid: String,
        bonusId: String,
        day: String = todayKey()
    ): Boolean = bonusId in getPurchasedBonusIdsToday(context, uid, day)

    fun markBonusPurchasedToday(
        context: Context,
        uid: String,
        bonusId: String,
        day: String = todayKey()
    ) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val key = "bought_${safeUid(uid)}_$day"
        val updated = (prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()) + bonusId
        prefs.edit().putStringSet(key, updated).apply()
    }

    fun hasPurchasedMonthlyVip(context: Context, uid: String): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean("vip_monthly_bought_${safeUid(uid)}", false)

    fun markMonthlyVipPurchased(context: Context, uid: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("vip_monthly_bought_${safeUid(uid)}", true)
            .apply()
    }

    fun monthlyVipPricePkr(context: Context, uid: String): Long =
        if (hasPurchasedMonthlyVip(context, uid)) REPEAT_VIP_PRICE_PKR else FIRST_TIME_VIP_PRICE_PKR

    fun grantTimedChatBubble(
        context: Context,
        uid: String,
        bubbleId: String,
        durationDays: Int
    ) {
        if (bubbleId.isBlank()) return
        val exp = System.currentTimeMillis() + (durationDays.coerceIn(1, 15).toLong() * DAY_MS)
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("active_bubble_id_${safeUid(uid)}", bubbleId)
            .putLong("active_bubble_exp_${safeUid(uid)}", exp)
            .apply()
    }

    fun getActiveBubbleId(
        context: Context,
        uid: String,
        nowMs: Long = System.currentTimeMillis()
    ): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val id = prefs.getString("active_bubble_id_${safeUid(uid)}", "").orEmpty()
        val exp = prefs.getLong("active_bubble_exp_${safeUid(uid)}", 0L)
        return if (id.isNotBlank() && exp > nowMs) id else ""
    }
}
