package com.example.data

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Exact Part 7 & Part 8 Family System specs:
 * - Creation gate: Charm Diamond 4 (30,000), Fee: 12,800 Gold
 * - Roles: Leader, Deputy (opens chests), Admin (assigns tasks), Member
 * - Daily reset 00:00 PKT (UTC+5); Weekly reset Monday 00:00 PKT
 * - Equal reward across Family Coin, Fund, and Activity
 */
object FamilySystemSpecs {
    const val CREATE_REQUIRED_CHARM = 30_000L // Diamond 4
    const val CREATE_FEE_GOLD = 12_800L
    const val GACHA_FREE_PER_DAY = 1
    const val GACHA_X1_CARDS = 2
    const val GACHA_X10_CARDS = 18
    const val GACHA_DAILY_SERVICE_FEE_FUND = 1_000L

    val ROLES = listOf("Leader", "Deputy", "Admin", "Member")

    // Lv4 explicitly = 80 members as required
    fun memberLimitForLevel(level: Int): Int = when (level.coerceIn(1, 10)) {
        1 -> 30
        2 -> 45
        3 -> 60
        4 -> 80
        5 -> 100
        6 -> 125
        7 -> 150
        8 -> 180
        9 -> 220
        else -> 260
    }

    data class DailyTaskDef(
        val id: String,
        val title: String,
        val detail: String,
        val rewardAmount: Long // Granted equally to Family Coin, Fund, and Activity!
    )

    val dailyTasks = listOf(
        DailyTaskDef("gacha_1", "Open Gacha (1x)", "Open Family Gacha once today", 5L),
        DailyTaskDef("gacha_10", "Open Gacha (10x)", "Open Family Gacha 10 times today", 50L),
        DailyTaskDef("group_gift_100k", "Family Group Gifts", "Send 100,000 Gold gifts in Family group", 50L),
        DailyTaskDef("gift_new_member", "Welcome New Member", "Send a gift to a new Family member", 5L),
        DailyTaskDef("game_1", "Play 1 Family Game", "Complete 1 game with Family (3 min+)", 5L),
        DailyTaskDef("game_3", "Play 3 Family Games", "Complete 3 games with Family (3 min+)", 10L),
        DailyTaskDef("voice_10m", "Voice Room 10 min", "Stay together in a Voice Room 10 min", 10L),
        DailyTaskDef("voice_30m", "Voice Room 30 min", "Stay together in a Voice Room 30 min", 20L),
        DailyTaskDef("donate", "Donate to Family", "Contribute Gold/Activity donation", 5L),
        DailyTaskDef("cheer_1", "Cheer Family (1x)", "Cheer your Family once today", 5L),
        DailyTaskDef("cheer_10", "Cheer Family (10x)", "Cheer your Family 10 times today", 50L)
    )

    val dailyBoxes = listOf(
        20L to "Daily Box 20",
        60L to "Daily Box 60",
        100L to "Daily Box 100"
    )

    data class WeeklyChestDef(
        val targetActiveness: Long,
        val tier: String,
        val label: String
    )

    // Resets every Monday 00:00 PKT
    val weeklyChests = listOf(
        WeeklyChestDef(8_000L, "NORMAL", "Normal Chest"),
        WeeklyChestDef(24_000L, "NORMAL", "Normal+ Chest"),
        WeeklyChestDef(60_000L, "ADVANCED", "Advanced Chest"),
        WeeklyChestDef(120_000L, "RARE", "Rare Chest")
    )

    data class GachaRewardOdds(
        val id: String,
        val title: String,
        val category: String, // GOLD, FAMILY_COIN, CHEST, GIFT_CARD, BARRIER, STEAL, FRAME, BUBBLE, ENTRANCE
        val chancePct: Double,
        val durationLabel: String = "",
        val lv8SuperOnly: Boolean = false
    )

    val gachaOddsTable = listOf(
        GachaRewardOdds("gc_20", "20 Gold / Family Coins", "CURRENCY", 32.0),
        GachaRewardOdds("gc_288", "288 Gold / Family Coins", "CURRENCY", 8.0),
        GachaRewardOdds("gc_588", "588 Gold / Family Coins", "CURRENCY", 2.0),
        GachaRewardOdds("card_gift", "Gift Cards Pack", "GIFT_CARD", 20.0),
        GachaRewardOdds("chest_norm", "Family Treasure Chest", "CHEST", 12.0),
        GachaRewardOdds("barrier", "Steal Barrier Shield", "BARRIER", 8.0),
        GachaRewardOdds("steal_try", "Steal Attempt Ticket", "STEAL", 7.0),
        GachaRewardOdds("frame_137", "Animated Frame", "FRAME", 4.5, "1 / 3 / 7 days"),
        GachaRewardOdds("bubble_137", "Family Chat Bubble", "BUBBLE", 3.5, "1 / 3 / 7 days"),
        GachaRewardOdds("ent_137", "Entrance Effect", "ENTRANCE", 2.0, "1 / 3 / 7 days"),
        GachaRewardOdds("super_lv8", "Lv.8 Super Sovereign Pack", "SUPER", 1.0, "Lv.8+ Family only", true)
    )

    data class FamilyShopOffer(
        val id: String,
        val title: String,
        val costFamilyCoins: Long,
        val description: String
    )

    val familyShopOffers = listOf(
        FamilyShopOffer("fs_barrier", "Steal Barrier", 120L, "Blocks 1 rival chest steal attempt"),
        FamilyShopOffer("fs_steal_ticket", "Steal Ticket", 90L, "Attempt to steal from an unprotected chest"),
        FamilyShopOffer("fs_gacha_card", "Gacha Card (x2)", 80L, "Use 2 cards for x1 Gacha or 18 for x10"),
        FamilyShopOffer("fs_frame_3d", "Family Crest Frame (3d)", 240L, "Original animated family frame"),
        FamilyShopOffer("fs_bubble_3d", "Family Chat Bubble (3d)", 180L, "Exclusive family chat bubble"),
        FamilyShopOffer("fs_entrance_3d", "Family Entrance (3d)", 360L, "VIP room arrival banner")
    )
}

@Keep
@IgnoreExtraProperties
data class FamilyNewsDoc(
    val id: String = "",
    val familyId: String = "",
    val familyName: String = "",
    val scope: String = "FAMILY", // "WORLD" or "FAMILY"
    val kind: String = "JOIN", // LEVEL_UP, CHEST, JOIN, EXIT, GACHA, STEAL
    val text: String = "",
    val createdAtMs: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class FamilyChatMessageDoc(
    val id: String = "",
    val familyId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderAvatar: String = "✨",
    val senderDpUri: String = "",
    val roleBadge: String = "Member",
    val kind: String = "CHAT", // CHAT, STICKER, PHOTO, VOICE, GIFT, ROOM_INVITE, SYSTEM_JOIN, SYSTEM_LEAVE, REWARD, BARRIER
    val giftTab: String = "", // PACKAGE, GIFT, SPECIAL, VIP
    val comboCount: Int = 1,
    val text: String = "",
    val mediaBase64: String = "",
    val stickerId: String = "",
    val voiceDurationSec: Int = 0,
    val roomIdInvite: String = "",
    val roomTitleInvite: String = "",
    val createdAtMs: Long = 0L
)
