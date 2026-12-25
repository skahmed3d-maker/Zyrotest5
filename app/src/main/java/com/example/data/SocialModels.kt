package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class FriendRecord(
    val userId: String,
    val zyroId: String,
    val displayName: String,
    val avatarEmoji: String = "✨",
    val customDpUri: String = "",
    val alias: String = "",
    val gender: String = "Unspecified",
    val age: Int = 22,
    val country: String = "Pakistan",
    val countryFlag: String = "🇵🇰",
    val level: Int = 1,
    val charmPoints: Long = 0L,
    val vipLevel: Int = 0,
    val isVip: Boolean = false,
    val online: Boolean = false,
    val lastSeenLabel: String = "Recently",
    val activeRoomId: String = "",
    val activeRoomName: String = "",
    val bio: String = "",
    val hideLocation: Boolean = false,
    val invisibleMode: Boolean = false,
    val familyName: String = "",
    val familyTag: String = "",
    val familyRole: String = "",
    val familyLevel: Int = 1,
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val joinDate: String = "2026-01-12",
    val equippedBadgeEmojis: List<String> = emptyList(),
    val equippedFrameId: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
) {
    val shownName: String get() = alias.ifBlank { displayName }
}

@Immutable
data class FriendRequestItem(
    val id: String,
    val fromUid: String,
    val fromZyroId: String,
    val fromName: String,
    val fromAvatar: String,
    val toUid: String,
    val toZyroId: String,
    val toName: String,
    val toAvatar: String,
    val message: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED
    val incoming: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Immutable
data class GroupChatItem(
    val id: String,
    val groupCode: String,
    val name: String,
    val avatarEmoji: String = "👥",
    val ownerUid: String = "",
    val adminUids: List<String> = emptyList(),
    val memberUids: List<String> = emptyList(),
    val memberCount: Int = 1,
    val isFamily: Boolean = false,
    val lastMessage: String = "Welcome to the group!",
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Immutable
data class ChatSettingsState(
    val conversationId: String,
    val alias: String = "",
    val wallpaperId: String = "royal_night",
    val customWallpaperUri: String = "",
    val muted: Boolean = false,
    val blockGameInvites: Boolean = false,
    val blocked: Boolean = false
)

enum class RichMessageStatus { SENDING, SENT, DELIVERED, SEEN }

@Immutable
data class RichChatMessage(
    val id: String,
    val conversationId: String,
    val senderUid: String,
    val senderName: String,
    val senderAvatar: String = "✨",
    val senderRoleTag: String = "", // Owner, Deputy, Admin
    val type: String = "TEXT", // TEXT, EMOJI, STICKER, IMAGE, VOICE, GIFT, ROOM_INVITE, GAME_INVITE, SYSTEM
    val text: String = "",
    val mediaUri: String = "",
    val voiceDurationSec: Int = 0,
    val giftName: String = "",
    val giftEmoji: String = "🎁",
    val giftQty: Int = 1,
    val charmGained: Long = 0L,
    val roomId: String = "",
    val roomName: String = "",
    val roomCode: String = "",
    val gameName: String = "",
    val replyToText: String = "",
    val anonymous: Boolean = false,
    val recalled: Boolean = false,
    val status: RichMessageStatus = RichMessageStatus.SEEN,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Immutable
data class OfficialFeedCard(
    val id: String,
    val kind: String, // EVENT, REWARD, RECHARGE, ROOM_INVITE, REPORT_RECEIVED, REPORT_DONE, REPORT_PROOF, WARNING
    val title: String,
    val body: String,
    val dateRange: String = "",
    val actionLabel: String = "Tap to view",
    val roomId: String = "",
    val roomName: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Immutable
data class BffSlotItem(
    val id: String,
    val slotType: String, // CP, BRO, SIS, BESTIE, CONFIDANT
    val label: String,
    val level: Int = 1,
    val intimacy: Long = 0L,
    val nextLevelIntimacy: Long = 1000L,
    val partnerUid: String = "",
    val partnerName: String = "",
    val partnerAvatar: String = "",
    val daysTogether: Int = 0,
    val declaration: String = "True Bond Forever",
    val locked: Boolean = false
)

@Immutable
data class BffOutfitItem(
    val id: String,
    val category: String, // BACKGROUND, MIC_LINK, RING
    val name: String,
    val emoji: String,
    val levelTag: String,
    val minLevel: Int,
    val previewColorHex: Long
)

@Immutable
data class ZyroBadgeSpec(
    val id: String,
    val name: String,
    val category: String, // ACHIEVEMENT, GROWTH, GAME, GIFT
    val emoji: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val points: Int,
    val earned: Boolean,
    val earnedDate: String = ""
)

@Immutable
data class VisitorEntry(
    val id: String,
    val userId: String,
    val zyroId: String,
    val displayName: String,
    val avatarEmoji: String,
    val timeLabel: String,
    val isVip: Boolean = false
)

@Immutable
data class ShopCatalogEntry(
    val id: String,
    val tab: String, // Relationship, Decorations, Voice Room, Items, Games, Family
    val section: String,
    val name: String,
    val emoji: String,
    val description: String,
    val currency: String, // GOLD, TOKEN, REAL_RS, FAMILY_COIN, EARNED
    val price: Long,
    val priceLabel: String,
    val tag: String = "",
    val durations: List<String> = listOf("3 Days", "7 Days", "15 Days")
)

@Immutable
data class GiftPanelItem(
    val id: String,
    val tab: String, // Package, Gift, Special, VIP
    val name: String,
    val emoji: String,
    val coinCost: Long,
    val charmGain: Long,
    val tag: String = "",
    val vipReq: Int = 0,
    val quantity: Int = 0,
    val expiryLabel: String = ""
)

@Immutable
data class ZyroGameCard(
    val id: String,
    val name: String,
    val emoji: String,
    val tagline: String,
    val tag: String = "",
    val colorStartHex: Long,
    val colorEndHex: Long,
    val featured: Boolean = false
)

@Immutable
data class GameLobbyMode(
    val id: String,
    val title: String,
    val playersLabel: String,
    val entryFee: Long,
    val multiplier: String,
    val colorHex: Long
)

@Immutable
data class MembershipCardSpec(
    val id: String,
    val title: String,
    val durationDays: Int,
    val priceRs: Long,
    val originalPriceRs: Long,
    val discountLabel: String,
    val benefits: List<String>
)
