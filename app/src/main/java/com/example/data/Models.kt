package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zyroId: String = "",
    val displayName: String = "",
    val styledNameStyle: String = "CLASSIC",
    val bio: String = "",
    val avatarEmoji: String = "👑",
    val gender: String = "Unspecified",
    val country: String = "Pakistan",
    val customDpUri: String = "",
    val backpackEntries: List<String> = emptyList(),
    val doublePointsUntilMs: Long = 0L,
    val lastWeeklyClaimWeek: String = "",
    val chancePoints: Long = 0L,
    val goldCoins: Long = 0L,
    val paidCoinsLedgerTotal: Long = 0L,
    val grantCoinsLedgerTotal: Long = 0L,
    val familyCoins: Long = 0L,
    val ownedItemIds: List<String> = emptyList(),
    val equippedFrameId: String = "",
    val equippedBubbleId: String = "",
    val equippedEntranceId: String = "",
    val equippedSeatId: String = "",
    val hideLocation: Boolean = true,
    val invisibleMode: Boolean = false,
    val vipActive: Boolean = false,
    val vipExpiresAtMs: Long = 0L,
    val vipPoints: Long = 0L,
    val vipLevel: Long = 1L,
    val freeGiftEntries: List<String> = emptyList(),
    val loginStreak: Long = 1L,
    val lastDailyClaimDay: String = "",
    val role: String = "USER",
    val banStatus: String = "NONE",
    val banReason: String = "",
    val banUntilMs: Long = 0L,
    val disabled: Boolean = false,
    val activeTitle: String = "",
    val ownedTitles: List<String> = emptyList(),
    val cpPartnerZyroId: String = "",
    val cpPartnerName: String = "",
    val cpRingName: String = "",
    val familyId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zyroId: String = "",
    val displayName: String = "",
    val styledNameStyle: String = "CLASSIC",
    val bio: String = "",
    val avatarEmoji: String = "✨",
    val gender: String = "Unspecified",
    val country: String = "Pakistan",
    val customDpUri: String = "",
    val chancePoints: Long = 0L,
    val vipExpiresAtMs: Long = 0L,
    val vipLevel: Long = 1L,
    val idBadge: String = "No Star",
    val onlineVisible: Boolean = true,
    val activeRoomId: String = "",
    val cpPartnerName: String = "",
    val cpRingName: String = "",
    val familyName: String = "",
    val equippedFrameId: String = "",
    val equippedBubbleId: String = "",
    val equippedEntranceId: String = "",
    val equippedSeatId: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val ownerZyroId: String = "",
    val ownerName: String = "",
    val ownerDpUri: String = "",
    val ownerPresent: Boolean = true,
    val title: String = "",
    val announcement: String = "",
    val category: String = "VOICE", // VOICE, ACTION, VIDEO, GAME
    val permanent: Boolean = false,
    val level: Long = 1L,
    val points: Long = 0L,
    val partnerSeatEnabled: Boolean = false,
    val guestSeatsEnabled: Boolean = false,
    val highQualityAudio: Boolean = false,
    val chatRestricted: Boolean = false,
    val redPacketsDisabled: Boolean = false,
    val bgStyle: String = "SUNSET",
    val roomDpEmoji: String = "🎙️",
    val roomDpUri: String = "",
    val memberUids: List<String> = emptyList(),
    val presenceHeartbeats: List<String> = emptyList(), // "uid:epochMs" entries; stale after 2 min
    val blockedUids: List<String> = emptyList(),
    val kickedEntries: List<String> = emptyList(),
    val memberPointsEntries: List<String> = emptyList(),
    val roomContributions: List<String> = emptyList(),
    val doublePointsUntilMs: Long = 0L,
    val roomAdminUids: List<String> = emptyList(),
    val roomCoLeaderUids: List<String> = emptyList(),
    val lockedSeatIndices: List<Long> = emptyList(),
    val mutedSeatIndices: List<Long> = emptyList(),
    val seatOccupantEntries: List<String> = emptyList(),
    val pkActive: Boolean = false,
    val pkEndMs: Long = 0L,
    val pkRedScore: Long = 0L,
    val pkBlueScore: Long = 0L,
    val pkRedLabel: String = "Red Team",
    val pkBlueLabel: String = "Blue Team",
    val pkMode: String = "MULTI",
    val pkRule: String = "GIFTS",
    val pkStatus: String = "IDLE",
    val pkDurationMinutes: Int = 3,
    val pkVoteEntries: List<String> = emptyList(),
    val musicTitle: String = "Lo-Fi Starlight",
    val musicStreamUrl: String = "",
    val musicPlaying: Boolean = false,
    val musicQueueEntries: List<String> = emptyList(),
    val musicCurrentIndex: Int = 0,
    val musicRepeatMode: String = "LOOP", // LOOP, ONE, SHUFFLE
    val musicQueueMode: String = "AUTO", // AUTO, MANUAL
    val musicVolume: Double = 0.85,
    val musicPositionMs: Long = 0L,
    val musicUpdatedAtMs: Long = 0L,
    val musicAddedByName: String = "",
    val musicAddedByDpUri: String = "",
    val region: String = "Pakistan",
    val videoQueueEntries: List<String> = emptyList(),
    val videoCurrentIndex: Int = 0,
    val videoPlaying: Boolean = false,
    val videoPositionMs: Long = 0L,
    val videoUpdatedAtMs: Long = 0L,
    val selectedGame: String = "Ludo",
    val gameMode: String = "FREE",
    val activeCount: Long = 1L,
    val followersCount: Long = 0L,
    val passwordEnabled: Boolean = false,
    val passwordPin: String = "",
    val activeRedPacketId: String = "",
    val activeRedPacketSenderName: String = "",
    val activeRedPacketAmount: Long = 0L,
    val activeRedPacketShares: Int = 0,
    val activeRedPacketStartMs: Long = 0L,
    val activeRedPacketDropAtMs: Long = 0L,
    val visibility: String = "PUBLIC",
    val closedByOwner: Boolean = false,
    val blockedUntilMs: Long = 0L,
    val blockedPermanently: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val kind: String = "CHAT", // CHAT, GIFT, EMOJI, STICKER, SYSTEM, PHOTO
    val eventMeta: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RedPacketEventDoc(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderAvatar: String = "🧧",
    val totalAmount: Long = 0L,
    val remainingAmount: Long = 0L,
    val totalShares: Int = 1,
    val remainingShares: Int = 1,
    val status: String = "COUNTDOWN", // COUNTDOWN, RAINING, COMPLETED, EXPIRED
    val isGlobal: Boolean = false,
    val startAtMs: Long = 0L,
    val dropAtMs: Long = 0L,
    val rainEndMs: Long = 0L,
    val expiresAtMs: Long = 0L,
    val unclaimedExpiredGold: Long = 0L,
    val participantUids: List<String> = emptyList(),
    val tapperUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RedPacketClaimDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val avatarEmoji: String = "✨",
    val dpUri: String = "",
    val tappedCount: Int = 0,
    val rewardGold: Long = 0L,
    val claimedAtMs: Long = 0L,
    @ServerTimestamp val claimedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomDailyExpDoc(
    @DocumentId val id: String = "",
    val dayKey: String = "",
    val playExpTotal: Long = 0L,
    val giftExpTotal: Long = 0L,
    val totalExp: Long = 0L,
    val lastSyncedAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomUserDailyExpDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val playExp: Long = 0L,
    val giftExp: Long = 0L,
    val lastPlayAwardAtMs: Long = 0L,
    val lastTxId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MemberGroupEntryDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val zyroId: String = "",
    val displayName: String = "",
    val avatarEmoji: String = "💎",
    val dpUri: String = "",
    val points: Long = 0L,
    val playMinutesToday: Long = 0L,
    val chatMessagesToday: Long = 0L,
    val giftGoldToday: Long = 0L,
    val lastActiveAtMs: Long = 0L,
    val dayKey: String = "",
    val claimedLevelRewards: List<Long> = emptyList(),
    val claimedOwnerOnlyWave: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MemberGroupConfigDoc(
    @DocumentId val id: String = "",
    val groupName: String = "Room Members",
    val inactivityGraceDays: Long = 7L,
    val playTargetMinutes: Long = 120L,
    val chatTargetMessages: Long = 60L,
    val giftTargetGold: Long = 15_000L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConversationDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val kind: String = "DIRECT", // DIRECT, GROUP, FAMILY
    val memberUids: List<String> = emptyList(),
    val lastMessage: String = "",
    val initiatorUid: String = "",
    val firstContactCount: Long = 0L,
    val recipientReplied: Boolean = false,
    val mutedByUids: List<String> = emptyList(),
    val blockedByUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConversationMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val mediaType: String = "TEXT", // TEXT, VOICE, PHOTO, VIDEO, STICKER
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MovementPost(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorZyroId: String = "",
    val caption: String = "",
    val tag: String = "Lounge",
    val visibility: String = "PUBLIC",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EventItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val theme: String = "Crown",
    val description: String = "",
    val rulesText: String = "",
    val milestoneTarget: Long = 1000L,
    val rewardSummary: String = "",
    val startLabel: String = "Live Now",
    val endLabel: String = "Ends Soon",
    val status: String = "PUBLISHED",
    val visibility: String = "PUBLIC",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyDoc(
    @DocumentId val id: String = "",
    val leaderUid: String = "",
    val leaderZyroId: String = "",
    val name: String = "",
    val crestEmoji: String = "💎",
    val tagline: String = "",
    val tag: String = "ZYRO",
    val activityPoints: Long = 0L,
    val familyFund: Long = 0L,
    val level: Long = 1L,
    val visibility: String = "PUBLIC",
    val memberCount: Long = 1L,
    val totalPoints: Long = 0L,
    val announcement: String = "",
    val deputyUids: List<String> = emptyList(),
    val adminUids: List<String> = emptyList(),
    val memberUids: List<String> = emptyList(),
    val barriersCount: Long = 0L,
    val chestCount: Long = 0L,
    val applicationsOpen: Boolean = true,
    val freeJoin: Boolean = true,
    val verifyRequired: Boolean = false,
    val requiredCharm: Long = 0L,
    val allowSteal: Boolean = true,
    val title: String = "",
    val frameId: String = "",
    val photoUrl: String = "",
    val suspended: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfigDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val ownerZyroId: String = "Z701110",
    val rechargeWebsiteUrl: String = "https://skahmed3d-maker.github.io/zyrorecharge/",
    val livekitUrl: String = ZyroLiveKitManager.DEFAULT_LIVEKIT_URL,
    val livekitTokenServerUrl: String = ZyroLiveKitManager.DEFAULT_TOKEN_SERVER_URL,
    val announcementBanner: String = "Welcome to ZYRO Live! Join voice rooms, start PK battles, send gifts & catch Red Packets!",
    val maintenanceMode: Boolean = false,
    val roomLevel2Threshold: Long = 8000L,
    val giftPointMultiplier: Long = 5L,
    val rebatePercent: Long = 20L,
    val roomGrowthRatePct: Long = 100L,
    val bonusMultiplierPct: Long = 100L,
    val redPacketFeePct: Long = 0L,
    val weekly1Title: String = "900 Rs Weekly Pack",
    val weekly1PriceRs: Long = 900L,
    val weekly1Gold: Long = 1800L,
    val weekly1FreeGifts: Long = 2L,
    val weekly1Entrance: String = "Royal Entrance Effect",
    val weekly2Title: String = "1,800 Rs Weekly Pack",
    val weekly2PriceRs: Long = 1800L,
    val weekly2Gold: Long = 3800L,
    val weekly2FreeGifts: Long = 4L,
    val weekly2Entrance: String = "VIP Crown Entrance Effect",
    val paymentServerUrl: String = "https://asia-south1-gen-lang-client-0095983112.cloudfunctions.net/api",
    val grandAnimationsEnabled: Boolean = true,
    val giftSoundEnabled: Boolean = true,
    val reduceEffectsEnabled: Boolean = false,
    val comboEnabled: Boolean = true,
    val comboTimeoutSec: Long = 6L,
    val giftDurationMs: Long = 4200L,
    val giftLevelOverrides: List<String> = emptyList(),
    val defaultFrameDurationDays: Long = 7L,
    val maxGiftReturnPct: Long = 85L,
    val minGiftReturnPct: Long = 5L,
    val coinPackRates: List<String> = emptyList(),
    // Master Controls: Global Feature Switches
    val giftsEnabled: Boolean = true,
    val redPacketsEnabled: Boolean = true,
    val pkBattlesEnabled: Boolean = true,
    val videoRoomsEnabled: Boolean = true,
    val familyCreationEnabled: Boolean = true,
    val realisticVectorGiftFxEnabled: Boolean = true,
    // Master Controls: Room Music Queue
    val musicMaxQueueSize: Long = 50L,
    val musicDefaultMode: String = "AUTO",
    // Master Controls: Room Daily XP & Tasks
    val roomDailyXpCap: Long = 55000L,
    val roomPlayXpCap: Long = 5000L,
    val roomGiftXpCap: Long = 50000L,
    // Master Controls: Member Group Defaults
    val memberGroupGraceDays: Long = 7L,
    val memberGroupPlayTargetMin: Long = 120L,
    val memberGroupChatTarget: Long = 60L,
    val memberGroupGiftTargetGold: Long = 15000L,
    val memberGroupVipMultiplier: Long = 2L,
    // Master Controls: VIP Policy
    val vipRelegationEnabled: Boolean = false,
    val vipPointsPer100Gold: Long = 1L,
    // Master Controls: Royal Ludo
    val ludoEnabled: Boolean = true,
    val ludoServerUrl: String = "",
    val ludoTurnSeconds: Long = 15L,
    val ludoReconnectSec: Long = 60L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShopItemDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "FRAMES", // FRAMES, ENTRANCES, BACKGROUNDS, BUBBLES, RINGS, CHESTS, FAMILY_SHOP
    val emoji: String = "✨",
    val description: String = "",
    val currency: String = "GOLD", // GOLD, FAMILY_COIN
    val price: Long = 500L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoinLedgerEntry(
    @DocumentId val id: String = "",
    val targetUid: String = "",
    val targetZyroId: String = "",
    val amount: Long = 0L,
    val sourceType: String = "DAILY_REWARD", // OWNER_GRANT, WEBSITE_QR_VERIFIED, DAILY_REWARD, ROOM_CREATION, DEMO_INAPP_PURCHASE, GIFT_REBATE, FAMILY_CREATION
    val actorUid: String = "",
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportItem(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val targetZyroId: String = "",
    val category: String = "",
    val evidence: String = "",
    val aiVerdict: String = "",
    val recommendedAction: String = "PENDING",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val agentType: String = "JUDGE", // JUDGE, REPORTER, ROOM_INVITE
    val targetRoomId: String = "",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val targetId: String = "",
    val action: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val zyroId: String = "",
    val permissions: List<String> = emptyList(),
    val grantedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GuardRecord(
    @DocumentId val id: String = "",
    val targetUid: String = "",
    val senderUid: String = "",
    val senderZyroId: String = "",
    val senderName: String = "",
    val senderAvatar: String = "🛡️",
    val senderDpUri: String = "",
    val giftCharm: Long = 0L,
    val protectCharm: Long = 0L,
    val totalCharm: Long = 0L,
    val processedEventIds: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class GiftWallEntry(
    val giftId: String = "",
    val giftName: String = "",
    val totalCount: Long = 0L,
    val totalGold: Long = 0L,
    val totalCharm: Long = 0L,
    val unitPrice: Long = 0L,
    val lastReceivedMs: Long = 0L,
    val lastSenderUid: String = "",
    val lastSenderZyroId: String = "",
    val lastSenderName: String = ""
)

@Keep
@IgnoreExtraProperties
data class FamilyMemberDoc(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val uid: String = "",
    val zyroId: String = "",
    val displayName: String = "",
    val avatarEmoji: String = "💎",
    val dpUri: String = "",
    val role: String = "MEMBER", // OWNER, ADMIN, MEMBER
    val status: String = "ACTIVE", // ACTIVE, LEFT, REMOVED
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyTaskClaimDoc(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val uid: String = "",
    val taskId: String = "",
    val periodKey: String = "",
    val activityReward: Long = 0L,
    val fundReward: Long = 0L,
    val familyCoinReward: Long = 0L,
    @ServerTimestamp val claimedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalGiftBroadcastDoc(
    @DocumentId val id: String = "",
    val eventId: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderAvatar: String = "👑",
    val senderDpUri: String = "",
    val recipientName: String = "",
    val giftId: String = "",
    val giftName: String = "",
    val giftEmoji: String = "🎁",
    val coinCost: Long = 0L,
    val comboCount: Int = 1,
    val createdAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopupOrderDoc(
    @DocumentId val id: String = "",
    val orderCode: String = "",
    val targetUid: String = "",
    val targetZyroId: String = "",
    val itemId: String = "",
    val itemTitle: String = "",
    val productType: String = "COINS", // COINS, RED_PACKET, VIP, WEEKLY
    val amountRs: Long = 0L,
    val goldAmount: Long = 0L,
    val provider: String = "EASYPAISA", // EASYPAISA, JAZZCASH, BANK, WEBSITE, OWNER
    val referenceId: String = "",
    val email: String = "",
    val walletNumber: String = "",
    val whatsapp: String = "",
    val refundNote: String = "",
    val expiresAtMs: Long = 0L,
    val status: String = "CREATED", // CREATED, PENDING, CREDITED, EXPIRED, FAILED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Domain Catalogs & Helper Calculations

enum class GiftTier { STANDARD, LUXURY, MYTHIC }

data class GiftCatalogItem(
    val id: String,
    val name: String,
    val emoji: String,
    val coinCost: Long,
    val tier: GiftTier = GiftTier.STANDARD
) {
    val isCinematic: Boolean get() = tier != GiftTier.STANDARD
    val rebatePerUnit: Long get() = ZyroCatalog.giftRebateFor(coinCost)
}

data class GiftAnimationEvent(
    val id: Long,
    val eventId: String = "",
    val senderName: String,
    val senderDpUri: String = "",
    val senderAvatar: String = "✨",
    val recipientName: String,
    val recipientUid: String = "",
    val recipientDpUri: String = "",
    val gift: GiftCatalogItem,
    val comboCount: Int,
    val rebateCoins: Long,
    val roomPointsAdded: Long,
    val charmAdded: Long = 0L,
    val activenessAdded: Long = 0L,
    val isLuckyJackpot: Boolean = false,
    val isGlobalBroadcast: Boolean = false,
    val animationLevel: Int = 1,
    val isComboStep: Boolean = false,
    val durationMs: Long = 3500L
)

data class SeatOccupant(
    val seatIndex: Int,
    val uid: String,
    val name: String,
    val avatarEmoji: String,
    val charmPoints: Long = 0L,
    val isVip: Boolean = false,
    val customDpUri: String = ""
)

data class RoomContributionEntry(
    val uid: String,
    val name: String,
    val avatarEmoji: String,
    val gender: String,
    val chancePoints: Long,
    val totalGold: Long,
    val isVip: Boolean,
    val lastUpdatedMs: Long,
    val customDpUri: String = "",
    val dailyGold: Long = 0L,
    val weeklyGold: Long = 0L,
    val dayKey: String = "",
    val weekKey: String = ""
)

data class PaidWeeklyPackSpec(
    val id: String,
    val title: String,
    val priceUsd: String,
    val pricePkr: String,
    val baseGold: Long,
    val deliveredGold: Long,
    val freeGiftCount: Int,
    val badge: String,
    val description: String
)

data class RechargePackage(
    val id: String,
    val title: String,
    val goldAmount: Long,
    val bonusGold: Long,
    val bonusChance: Long,
    val priceUsd: String,
    val pricePkr: String,
    val badge: String = ""
) {
    val totalGold: Long get() = goldAmount + bonusGold
}

data class GameCatalogItem(
    val id: String,
    val name: String,
    val genre: String,
    val emoji: String,
    val description: String,
    val builtInRoom: Boolean = false
)

data class TimedBoxSpec(
    val index: Int,
    val label: String,
    val unlockMinutes: Int,
    val vipOnly: Boolean,
    val rewardText: String
)

data class BlindBoxWinEvent(
    val boxIndex: Int,
    val boxLabel: String,
    val giftId: String,
    val giftName: String,
    val giftEmoji: String,
    val coinCost: Long,
    val giftQty: Int = 1,
    val goldBonus: Long = 0L,
    val isVip: Boolean = false
)

data class RingSpec(
    val id: String,
    val name: String,
    val emoji: String,
    val goldPrice: Long
)

data class IdBadgeInfo(
    val name: String,
    val emoji: String,
    val minChance: Long,
    val nextChance: Long?
)

data class RibbonSpec(
    val id: String,
    val label: String,
    val emoji: String,
    val level: Int,
    val maxLevel: Int = 10
)

data class FamilyTaskSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val activityReward: Long,
    val familyCoinReward: Long
)

object ZyroCatalog {
    const val ADVANCED_ROOM_COST = 2000L
    const val DIAMOND_4_CHANCE = 30000L
    const val FAMILY_CREATE_COST = 12800L
    const val FAMILY_DP_CHANGE_COST = 1000L
    const val FAMILY_NAME_CHANGE_COST = 1500L
    const val FAMILY_TAG_CHANGE_COST = 2000L
    const val FAMILY_GACHA_FUND_COST = 600L
    const val GIFT_REBATE_MIN_GOLD = 100L
    const val GIFT_REBATE_PERCENT = 20L // Base 20% minimum return; random bonus ranges 20%–120% scaled by gift size!
    const val CHARM_GOLD_PER_POINT = 5L // Exact rule: 1 Charm = 5 Gold (1,000 Charm = Star 1)
    const val ACTIVENESS_GOLD_PER_POINT = 10L // Exact rule: 10 Gold = 1 Family Activeness
    const val OWNER_EMAIL = "sajeelahmedbroken@gmail.com"
    const val GIFT_POINT_MULTIPLIER = 5L
    const val ROOM_HEARTBEAT_TIMEOUT_MS = 120_000L // 2 minutes network-disconnect grace window

    const val RED_PACKET_GLOBAL_THRESHOLD = 10_000L
    val redPacketNormalDenominations = listOf(600L, 1800L, 3000L)
    val redPacketGlobalDenominations = listOf(10_000L, 50_000L, 100_000L)
    val redPacketDenominations = redPacketNormalDenominations + redPacketGlobalDenominations
    val redPacketTimerOptionsSec = listOf(30, 60, 120, 180, 300)
    fun isGlobalRedPacket(amount: Long): Boolean = amount >= RED_PACKET_GLOBAL_THRESHOLD
    val adminPermissionOptions = listOf("COINS", "BANS", "ROOMS", "REPORTS", "MODERATION", "EVENTS", "SHOP")

    val defaultShopItems = listOf(
        ShopItemDoc(id = "frame_royal", name = "Royal Halo Frame", category = "FRAMES", emoji = "👑", description = "Golden crown border around your DP.", currency = "GOLD", price = 1200L),
        ShopItemDoc(id = "frame_neon", name = "Cyan Pulse Frame", category = "FRAMES", emoji = "💠", description = "Electric audio-wave profile ring.", currency = "GOLD", price = 850L),
        ShopItemDoc(id = "ent_dragon", name = "Aurora Jet Entry", category = "ENTRANCES", emoji = "✈️", description = "VIP entrance ribbon when joining rooms.", currency = "GOLD", price = 2400L),
        ShopItemDoc(id = "bg_palace", name = "Starlight Palace BG", category = "BACKGROUNDS", emoji = "🏰", description = "Exclusive dark sapphire room theme.", currency = "GOLD", price = 1800L),
        ShopItemDoc(id = "bubble_velvet", name = "Velvet Gold Bubble", category = "BUBBLES", emoji = "💬", description = "Luxury chat bubble inside rooms.", currency = "GOLD", price = 600L),
        ShopItemDoc(id = "ring_flower", name = "Flower CP Ring", category = "RINGS", emoji = "💐", description = "Classic mutual CP ring starting tier.", currency = "GOLD", price = 5200L),
        ShopItemDoc(id = "chest_rare", name = "Transparent Rare Box", category = "CHESTS", emoji = "🎁", description = "Cosmetic frame shard crate (no Charm or Gold bonus).", currency = "GOLD", price = 900L),
        ShopItemDoc(id = "fam_crest_gift", name = "Family Honor Banner", category = "FAMILY_SHOP", emoji = "🛡️", description = "Exclusive Family Shop gift (Family Coins only).", currency = "FAMILY_COIN", price = 120L),
        ShopItemDoc(id = "fam_spark_frame", name = "Clan Emblem Frame", category = "FAMILY_SHOP", emoji = "🔥", description = "Unlocked with Family Coins from tasks.", currency = "FAMILY_COIN", price = 250L)
    )

    val familyTasks = listOf(
        FamilyTaskSpec("gift_member", "Gift a Family Member", "Send any room gift to a clanmate", 150L, 40L),
        FamilyTaskSpec("room_30m", "Room Hangout (30m)", "Sit together in a Voice Room (anti-idle)", 250L, 60L),
        FamilyTaskSpec("play_3_games", "3 Games (>3 min each)", "Play Ludo, Jakaro, or My Card together", 350L, 90L),
        FamilyTaskSpec("gacha_daily", "Daily Gacha Check-in", "Join the Family Gacha event (600 Fund)", 120L, 30L)
    )

    val sampleRibbons = listOf(
        RibbonSpec("sis", "Pro / Sister", "🌸", 3),
        RibbonSpec("bro", "Bro / Bro", "🤝", 5),
        RibbonSpec("bestie", "Besties", "⚡", 2)
    )

    fun giftRebateFor(unitCost: Long): Long =
        if (unitCost >= GIFT_REBATE_MIN_GOLD) (unitCost * GIFT_REBATE_PERCENT) / 100L else 0L

    /** Gifts in the 5–50 Gold range (e.g., Flower, Lollipop) are single-send only. */
    fun isComboAllowed(unitCost: Long): Boolean = unitCost > 50L

    /**
     * Maximum possible return gold for a gift cost — ALWAYS strictly LESS than the price paid!
     * Free gifts (cost <= 0) or gifts below GIFT_REBATE_MIN_GOLD return 0.
     */
    fun maxReturnGoldFor(unitCost: Long, maxReturnPct: Long = 85L): Long {
        if (unitCost < GIFT_REBATE_MIN_GOLD || unitCost <= 1L) return 0L
        val safePct = maxReturnPct.coerceIn(10L, 95L)
        return minOf(unitCost - 1L, (unitCost * safePct) / 100L).coerceAtLeast(1L)
    }

    /**
     * Weighted random return strictly between 1 Gold and (< totalCost):
     * - Most returns are small (62% low, 28% moderate, 8% uncommon, 2% rare high)
     * - Never equal to or greater than totalCost (no jackpots/bonuses above gift price).
     * - Free gifts (totalCost <= 0 or < GIFT_REBATE_MIN_GOLD) give 0 return.
     */
    fun rollRandomGiftReturn(totalCost: Long, maxReturnPct: Long = 85L): Pair<Long, Boolean> {
        if (totalCost < GIFT_REBATE_MIN_GOLD || totalCost <= 1L) return 0L to false
        val maxAllowed = maxReturnGoldFor(totalCost, maxReturnPct)
        if (maxAllowed <= 1L) return 1L to false
        val safePct = maxReturnPct.coerceIn(10L, 95L).toInt()
        val roll = kotlin.random.Random.nextInt(100)
        val pct = when {
            roll < 62 -> kotlin.random.Random.nextInt(1, minOf(19, safePct + 1).coerceAtLeast(2))
            roll < 90 -> kotlin.random.Random.nextInt(minOf(19, safePct), minOf(46, safePct + 1).coerceAtLeast(minOf(19, safePct) + 1))
            roll < 98 -> kotlin.random.Random.nextInt(minOf(46, safePct), minOf(71, safePct + 1).coerceAtLeast(minOf(46, safePct) + 1))
            else -> kotlin.random.Random.nextInt(minOf(71, safePct), (safePct + 1).coerceAtLeast(minOf(71, safePct) + 1))
        }
        val returned = ((totalCost * pct) / 100L).coerceIn(1L, maxAllowed)
        return returned to (pct >= 71)
    }

    fun parseSeatOccupants(entries: List<String>): Map<Int, SeatOccupant> {
        val map = LinkedHashMap<Int, SeatOccupant>()
        entries.forEach { raw ->
            val p = raw.split(":")
            if (p.size >= 4) {
                val idx = p[0].toIntOrNull() ?: return@forEach
                val decodedDp = p.getOrNull(6)?.let { enc ->
                    if (enc.isBlank()) "" else runCatching { java.net.URLDecoder.decode(enc, "UTF-8") }.getOrDefault("")
                }.orEmpty()
                map[idx] = SeatOccupant(
                    seatIndex = idx,
                    uid = p[1],
                    name = p[2],
                    avatarEmoji = p[3],
                    charmPoints = p.getOrNull(4)?.toLongOrNull() ?: 0L,
                    isVip = p.getOrNull(5) == "1",
                    customDpUri = decodedDp
                )
            }
        }
        return map
    }

    fun parseHeartbeats(entries: List<String>): Map<String, Long> {
        val map = LinkedHashMap<String, Long>()
        entries.forEach { raw ->
            val sep = raw.lastIndexOf(':')
            if (sep > 0) {
                val uid = raw.substring(0, sep)
                val ts = raw.substring(sep + 1).toLongOrNull() ?: return@forEach
                if (uid.isNotBlank()) map[uid] = ts
            }
        }
        return map
    }

    fun encodeHeartbeats(map: Map<String, Long>): List<String> =
        map.entries.sortedByDescending { it.value }.take(400).map { "${it.key}:${it.value}" }

    fun activeMemberUids(room: RoomDoc, nowMs: Long = System.currentTimeMillis()): Set<String> {
        if (room.presenceHeartbeats.isEmpty()) return room.memberUids.toSet()
        val hb = parseHeartbeats(room.presenceHeartbeats)
        return hb.filterValues { ts -> (nowMs - ts) <= ROOM_HEARTBEAT_TIMEOUT_MS }.keys
    }

    fun isRoomOwnerOrCoLeader(room: RoomDoc, uid: String): Boolean =
        uid.isNotBlank() && (uid == room.ownerUid || uid in room.roomCoLeaderUids)

    fun isRoomModerator(room: RoomDoc, uid: String): Boolean =
        isRoomOwnerOrCoLeader(room, uid) || uid in room.roomAdminUids

    fun isRoomLive(room: RoomDoc, nowMs: Long = System.currentTimeMillis()): Boolean {
        val active = activeMemberUids(room, nowMs)
        return if (room.presenceHeartbeats.isEmpty()) {
            room.ownerPresent || room.roomCoLeaderUids.any { it in room.memberUids } || room.roomAdminUids.any { it in room.memberUids }
        } else {
            (room.ownerPresent && room.ownerUid in active) ||
                room.roomCoLeaderUids.any { it in active } ||
                room.roomAdminUids.any { it in active }
        }
    }

    fun isOwnerCurrentlyPresent(room: RoomDoc, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!room.ownerPresent) return false
        if (room.presenceHeartbeats.isEmpty()) return true
        return room.ownerUid in activeMemberUids(room, nowMs)
    }

    fun encodeSeatOccupants(map: Map<Int, SeatOccupant>): List<String> =
        map.values.sortedBy { it.seatIndex }.map {
            val cleanName = it.name.replace(":", "").take(18).ifBlank { "Guest" }
            val vipFlag = if (it.isVip) "1" else "0"
            val encDp = if (it.customDpUri.isBlank() || it.customDpUri.startsWith("data:", ignoreCase = true)) "" else runCatching {
                java.net.URLEncoder.encode(it.customDpUri.take(300), "UTF-8")
            }.getOrDefault("")
            "${it.seatIndex}:${it.uid}:$cleanName:${it.avatarEmoji}:${it.charmPoints}:$vipFlag:$encDp"
        }

    fun parseRoomContributions(entries: List<String>): List<RoomContributionEntry> {
        val todayKey = ZyroUtcPeriods.dayKey()
        val thisWeekKey = ZyroUtcPeriods.weekKey()
        return entries.mapNotNull { raw ->
            val p = raw.split("|")
            if (p.size < 8) return@mapNotNull null
            val decodedDp = p.getOrNull(8)?.let { enc ->
                if (enc.isBlank()) "" else runCatching { java.net.URLDecoder.decode(enc, "UTF-8") }.getOrDefault("")
            }.orEmpty()
            val storedDayKey = p.getOrNull(11).orEmpty()
            val storedWeekKey = p.getOrNull(12).orEmpty()
            val rawDaily = p.getOrNull(9)?.toLongOrNull() ?: 0L
            val rawWeekly = p.getOrNull(10)?.toLongOrNull() ?: 0L
            val effectiveDaily = if (storedDayKey == todayKey) rawDaily else 0L
            val effectiveWeekly = if (storedWeekKey == thisWeekKey) rawWeekly else 0L
            RoomContributionEntry(
                uid = p[0],
                name = p[1],
                avatarEmoji = p[2],
                gender = p[3],
                chancePoints = p[4].toLongOrNull() ?: 0L,
                totalGold = p[5].toLongOrNull() ?: 0L,
                isVip = p[6] == "1",
                lastUpdatedMs = p[7].toLongOrNull() ?: 0L,
                customDpUri = decodedDp,
                dailyGold = effectiveDaily,
                weeklyGold = effectiveWeekly,
                dayKey = storedDayKey,
                weekKey = storedWeekKey
            )
        }.sortedByDescending { it.totalGold }
    }

    fun encodeRoomContributions(items: List<RoomContributionEntry>): List<String> =
        items.sortedByDescending { it.totalGold }.take(50).map {
            val cleanName = it.name.replace("|", "").take(22).ifBlank { "Guest" }
            val cleanGender = it.gender.replace("|", "").take(16)
            val vipFlag = if (it.isVip) "1" else "0"
            val encDp = if (it.customDpUri.isBlank() || it.customDpUri.startsWith("data:", ignoreCase = true)) "" else runCatching {
                java.net.URLEncoder.encode(it.customDpUri.take(300), "UTF-8")
            }.getOrDefault("")
            "${it.uid}|$cleanName|${it.avatarEmoji}|$cleanGender|${it.chancePoints}|${it.totalGold}|$vipFlag|${it.lastUpdatedMs}|$encDp|${it.dailyGold}|${it.weeklyGold}|${it.dayKey}|${it.weekKey}"
        }

    // VIP System Helpers
    const val VIP_DAILY_BONUS_GOLD = 100L
    const val VIP_MONTH_DURATION_MS = 30L * 24L * 60L * 60L * 1000L
    const val VIP_MONTH_PRICE_USD = "$9.99"
    const val VIP_MONTH_PRICE_PKR = "Rs. 2,800"

    fun isUserVipActive(account: UserAccount?): Boolean {
        if (account == null) return false
        return account.vipActive && account.vipExpiresAtMs > System.currentTimeMillis()
    }

    fun isProfileVipActive(expiresAtMs: Long): Boolean = expiresAtMs > System.currentTimeMillis()

    // VIP 1-11 Growth curve: 100 Gold spent while VIP active = 1 growth
    fun vipLevelForPoints(points: Long): Int = when {
        points < 1_000L -> 1
        points < 5_000L -> 2
        points < 25_000L -> 3
        points < 60_000L -> 4
        points < 140_000L -> 5
        points < 300_000L -> 6
        points < 600_000L -> 7
        points < 1_080_000L -> 8
        points < 2_000_000L -> 9
        points < 4_800_000L -> 10
        else -> 11
    }

    fun vipThresholdForLevel(level: Int): Long = when (level.coerceIn(1, 11)) {
        1 -> 0L
        2 -> 1_000L
        3 -> 5_000L
        4 -> 25_000L
        5 -> 60_000L
        6 -> 140_000L
        7 -> 300_000L
        8 -> 600_000L
        9 -> 1_080_000L
        10 -> 2_000_000L
        else -> 4_800_000L
    }

    fun vipRemainingText(expiresAtMs: Long): String {
        val diff = expiresAtMs - System.currentTimeMillis()
        if (diff <= 0L) return "Expired / Locked"
        val days = diff / (24L * 60L * 60L * 1000L)
        val hours = (diff % (24L * 60L * 60L * 1000L)) / (60L * 60L * 1000L)
        return if (days > 0) "${days}d ${hours}h left" else "${hours}h left"
    }

    // Free Gift Bag catalog (won from 6 Free Blind Boxes — 0 VIP pts, 0 Gold cost!)
    val freeGiftCatalog = listOf(
        GiftCatalogItem("fg_rose_5", "Free Rose", "🌹", 5L, GiftTier.STANDARD),
        GiftCatalogItem("fg_lollipop_10", "Free Lollipop", "🍭", 10L, GiftTier.STANDARD),
        GiftCatalogItem("fg_heart_20", "Free Heart", "💖", 20L, GiftTier.STANDARD),
        GiftCatalogItem("fg_star_50", "Free Starlight", "🌟", 50L, GiftTier.STANDARD)
    )

    val paidWeeklyPacks = listOf(
        PaidWeeklyPackSpec(
            id = "paid_weekly_900",
            title = "900 Rs Weekly Pack",
            priceUsd = "$3.20",
            pricePkr = "900 Rs",
            baseGold = 900L,
            deliveredGold = 1800L,
            freeGiftCount = 2,
            badge = "WEEKLY VIP",
            description = "1,800 Gold + 2× Free 200G Gifts + Royal Entrance Effect"
        ),
        PaidWeeklyPackSpec(
            id = "paid_weekly_1800",
            title = "1,800 Rs Weekly Pack",
            priceUsd = "$6.40",
            pricePkr = "1,800 Rs",
            baseGold = 1800L,
            deliveredGold = 3800L,
            freeGiftCount = 4,
            badge = "ROYAL CROWN",
            description = "3,800 Gold + 4× Free 200G Gifts + VIP Crown Entrance Effect"
        )
    )

    fun weeklyPacksFromConfig(config: AppConfigDoc): List<PaidWeeklyPackSpec> {
        val w1Title = config.weekly1Title.ifBlank { "900 Rs Weekly Pack" }
        val w1Rs = if (config.weekly1PriceRs > 0L) config.weekly1PriceRs else 900L
        val w1Gold = if (config.weekly1Gold > 0L) config.weekly1Gold else 1800L
        val w1Free = config.weekly1FreeGifts.toInt().coerceIn(0, 50)
        val w1Ent = config.weekly1Entrance.ifBlank { "Royal Entrance Effect" }

        val w2Title = config.weekly2Title.ifBlank { "1,800 Rs Weekly Pack" }
        val w2Rs = if (config.weekly2PriceRs > 0L) config.weekly2PriceRs else 1800L
        val w2Gold = if (config.weekly2Gold > 0L) config.weekly2Gold else 3800L
        val w2Free = config.weekly2FreeGifts.toInt().coerceIn(0, 50)
        val w2Ent = config.weekly2Entrance.ifBlank { "VIP Crown Entrance Effect" }

        return listOf(
            PaidWeeklyPackSpec(
                id = "paid_weekly_900",
                title = w1Title,
                priceUsd = "$${String.format(java.util.Locale.US, "%.2f", w1Rs / 280.0)}",
                pricePkr = "%,d Rs".format(w1Rs),
                baseGold = w1Rs,
                deliveredGold = w1Gold,
                freeGiftCount = w1Free,
                badge = "WEEKLY HOT",
                description = "%,d Gold + ${w1Free}× Free Gifts (200G) + $w1Ent".format(w1Gold)
            ),
            PaidWeeklyPackSpec(
                id = "paid_weekly_1800",
                title = w2Title,
                priceUsd = "$${String.format(java.util.Locale.US, "%.2f", w2Rs / 280.0)}",
                pricePkr = "%,d Rs".format(w2Rs),
                baseGold = w2Rs,
                deliveredGold = w2Gold,
                freeGiftCount = w2Free,
                badge = "ROYAL CROWN",
                description = "%,d Gold + ${w2Free}× Free Gifts (200G) + $w2Ent".format(w2Gold)
            )
        )
    }

    val dailyStreakRewards = listOf(15L, 15L, 16L, 17L, 18L, 19L, 20L) // Weekly reset · Coins only (no Activeness)

    val genderChoices = listOf("Male", "Female", "Other", "Prefer not to say")
    val countryChoices = listOf("Pakistan", "UAE", "Saudi Arabia", "UK", "USA", "India", "Global")
    val roomDpChoices = listOf("🎙️", "👑", "🔥", "🎉", "💎", "🎵", "🎮", "💖", "🌟", "🦋")
    val roomBgStyles = listOf(
        "SUNSET" to "Coral Sunset (Lv.1)",
        "CRIMSON_LION" to "Crimson Lion (Live)",
        "SKY" to "Bright Sky (Lv.1)",
        "LAVENDER" to "Soft Lavender (Lv.2)",
        "GAMING" to "Mint Arena (Lv.2)",
        "ROYAL" to "Royal Gold (Lv.3)",
        "ACTION" to "Violet Stage (Lv.4)",
        "SKY_PALACE" to "Crystal Palace (Lv.6 Live)",
        "ROYAL_CORRIDOR" to "Royal Corridor (Lv.7 Live)",
        "COSMIC_NEBULA" to "Cosmic Nebula (Lv.8 Live)",
        "CUSTOM_LV10" to "Custom Background (Lv.10 Exclusive)"
    )

    val timedShopBgMap = mapOf(
        "bg_stars" to "BG_STARS",
        "bg_club" to "BG_CLUB",
        "bg_stage" to "BG_STAGE",
        "bg_breeze" to "BG_BREEZE",
        "bg_cyber_arena" to "BG_CYBER_ARENA",
        "bg_gold_palace" to "BG_GOLD_PALACE",
        "bg_crimson_lion" to "CRIMSON_LION"
    )

    val timedShopBgLabels = mapOf(
        "BG_STARS" to "Stars Horizon (Shop Live)",
        "BG_CLUB" to "Acoustic Club (Shop Live)",
        "BG_STAGE" to "Shining Stage (Shop Live)",
        "BG_BREEZE" to "Summer Breeze (Shop Live)",
        "BG_CYBER_ARENA" to "Cyber Neon Arena (Shop Live)",
        "BG_GOLD_PALACE" to "Golden Palace (Shop Live)"
    )

    fun isTimedShopBg(bgId: String): Boolean =
        timedShopBgLabels.containsKey(bgId.uppercase(java.util.Locale.US))

    fun requiredLevelForBg(bgId: String): Int = when (bgId.uppercase(java.util.Locale.US)) {
        "SUNSET", "CRIMSON_LION", "SKY" -> 1
        "BG_STARS", "BG_CLUB", "BG_STAGE", "BG_BREEZE", "BG_CYBER_ARENA", "BG_GOLD_PALACE" -> 1
        "LAVENDER", "GAMING" -> 2
        "ROYAL" -> 3
        "ACTION" -> 4
        "SKY_PALACE" -> 6
        "ROYAL_CORRIDOR" -> 7
        "COSMIC_NEBULA" -> 8
        "CUSTOM_LV10" -> 10
        else -> 1
    }

    fun unlockedBgLabelsForLevel(level: Int): List<String> =
        roomBgStyles.filter { requiredLevelForBg(it.first) == level }.map { it.second }

    fun effectiveBgStyleForLevel(bgStyle: String, level: Int): String =
        if (isTimedShopBg(bgStyle) || level >= requiredLevelForBg(bgStyle)) bgStyle else "SUNSET"

    val musicPresets = listOf(
        "Lo-Fi Starlight" to "",
        "Royal Chill Beats" to "",
        "Late Night QA Vibes" to "",
        "Party Bass Drop" to ""
    )

    val avatarChoices = listOf("👑", "🦊", "🐼", "🦁", "🦋", "🐉", "🌙", "🎧", "⚡", "🌸", "🎮", "💎", "😍", "😎", "🥳", "🐱")
    val familyCrestChoices = listOf("💎", "👑", "🔥", "🐉", "🦅", "⚡", "🌙", "🛡️")

    val stylishNameStyles = listOf(
        "CLASSIC" to "Clean Classic",
        "ROYAL_GOLD" to "Royal Gold",
        "CYBER_CYAN" to "Cyber Glow",
        "SERIF_LUX" to "Velvet Serif"
    )

    // Expanded expressive emoji reactions — shown large across the entire DP circle!
    val emojis = listOf(
        "😂", "🤣", "😭", "😢", "😍", "🥰", "😘", "😎",
        "🥳", "🤩", "😱", "🤔", "😴", "🤗", "🔥", "❤️",
        "💖", "👑", "👏", "🙌", "💯", "🎉", "💃", "🎶"
    )
    val stickers = listOf("✨ GG!", "🎤 Mic Check", "💎 Royal Vibe", "🌸 Salam", "🚀 Let's Go", "🏆 MVP", "😂 Too Funny!", "😭 OMG!")

    // Expanded 27-gift catalog: Fireworks = 2,000 G + mega ultra-luxury VIP gifts with full-screen video FX!
    val gifts = listOf(
        GiftCatalogItem("rose", "Rose", "🌹", 5L, GiftTier.STANDARD),
        GiftCatalogItem("heart_pop", "Heart Pop", "💕", 15L, GiftTier.STANDARD),
        GiftCatalogItem("coffee", "Star Latte", "☕", 25L, GiftTier.STANDARD),
        GiftCatalogItem("teddy", "Cute Teddy", "🧸", 40L, GiftTier.STANDARD),
        GiftCatalogItem("ring_box", "Velvet Ring", "💍", 50L, GiftTier.STANDARD),
        GiftCatalogItem("bouquet", "Flower Bouquet", "💐", 75L, GiftTier.STANDARD),
        GiftCatalogItem("perfume", "Pearl Perfume", "🧴", 80L, GiftTier.STANDARD),
        GiftCatalogItem("meteor_heart", "Meteor Heart", "💖", 100L, GiftTier.LUXURY),
        GiftCatalogItem("free_gift_200", "Spark Star", "🌟", 200L, GiftTier.LUXURY),
        GiftCatalogItem("lantern", "Sky Lantern", "🏮", 250L, GiftTier.LUXURY),
        GiftCatalogItem("unicorn", "Candy Unicorn", "🦄", 400L, GiftTier.LUXURY),
        GiftCatalogItem("crown", "Royal Crown", "👑", 520L, GiftTier.LUXURY),
        GiftCatalogItem("diamond_ring", "Diamond Band", "💎", 800L, GiftTier.LUXURY),
        GiftCatalogItem("aurora", "Aurora Jet", "✈️", 1200L, GiftTier.MYTHIC),
        GiftCatalogItem("fireworks", "Sky Fireworks", "🎆", 2000L, GiftTier.MYTHIC),
        GiftCatalogItem("yacht", "Galaxy Yacht", "🛥️", 2800L, GiftTier.MYTHIC),
        GiftCatalogItem("phoenix", "Golden Phoenix", "🦅", 3800L, GiftTier.MYTHIC),
        GiftCatalogItem("royal_jet", "Royal Private Jet", "🛩️", 5000L, GiftTier.MYTHIC),
        GiftCatalogItem("castle", "Royal Castle", "🏰", 8000L, GiftTier.MYTHIC),
        GiftCatalogItem("dragon", "Celestial Dragon", "🐉", 12000L, GiftTier.MYTHIC),
        GiftCatalogItem("diamond_castle", "Diamond Palace", "🏛️", 15000L, GiftTier.MYTHIC),
        GiftCatalogItem("universe", "ZYRO Galaxy", "🌌", 20000L, GiftTier.MYTHIC),
        GiftCatalogItem("phoenix_throne", "Phoenix Throne", "🔥", 25000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_royal_tiger", "Royal Tiger", "🐯", 50000L, GiftTier.MYTHIC),
        GiftCatalogItem("meteor_shower", "Meteor Shower", "☄️", 50000L, GiftTier.MYTHIC),
        GiftCatalogItem("imperial_galaxy", "Imperial Crown", "🌠", 100000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_neon_superbike", "Neon Superbike", "🏍️", 120000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_lamborghini", "Lamborghini", "🏎️", 180000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_diamond_jet", "Diamond Private Jet", "🛩️", 240000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_sky_cruiser", "Sky Mirage Cruiser", "🛸", 300000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_royal_yacht", "Royal Super Yacht", "🛥️", 380000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_rainbow_lamborghini", "Rainbow Lamborghini", "🌈", 480000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_imperial_dragon", "Imperial Dragon King", "🐉", 650000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_golden_phoenix", "Golden Phoenix Throne", "🦅", 880000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_celestial_palace", "Celestial Sky Palace", "🏰", 1300000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_sovereign_crown", "Royal Sovereign Crown", "👑", 1300000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_imperial_private_jet", "Imperial Private Jet", "🛩️", 1300000L, GiftTier.MYTHIC),
        GiftCatalogItem("g_zyro_legendary", "ZYRO", "👑", 1305200L, GiftTier.MYTHIC)
    )

    // Extra Gift Drawer IDs so every room participant sees live cinematic animations for all 52 drawer gifts!
    val extraDrawerGifts: List<GiftCatalogItem> = listOf(
        GiftCatalogItem("g_sphinx", "Golden Sphinx", "🦁", 200L, GiftTier.STANDARD),
        GiftCatalogItem("g_scarf_d", "Desert Scarf", "🧣", 100L, GiftTier.STANDARD),
        GiftCatalogItem("g_boots", "Ranger Boots", "🥾", 200L, GiftTier.STANDARD),
        GiftCatalogItem("g_helm", "Lion Helm", "⛑️", 300L, GiftTier.STANDARD),
        GiftCatalogItem("g_tbox", "Treasure Box", "🧰", 600L, GiftTier.STANDARD),
        GiftCatalogItem("g_outlaw", "Outlaw Crest", "🏴‍☠️", 9999L, GiftTier.LUXURY),
        GiftCatalogItem("g_crystal_egg", "Crystal Egg", "🥚", 9999L, GiftTier.LUXURY),
        GiftCatalogItem("g_fate_orb", "Fate Orb", "🔮", 100L, GiftTier.STANDARD),
        GiftCatalogItem("g_sky_mirage", "Sky Mirage", "🛸", 69999L, GiftTier.MYTHIC),
        GiftCatalogItem("g_rose_halo", "Rose Halo", "🌹", 999L, GiftTier.LUXURY),
        GiftCatalogItem("g_love_kettle", "Love Kettle", "🫖", 280L, GiftTier.LUXURY),
        GiftCatalogItem("g_flame_wolf", "Flame Wolf", "🐺", 999L, GiftTier.LUXURY),
        GiftCatalogItem("g_warm_scarf", "Warm Scarf", "🧣", 200L, GiftTier.STANDARD),
        GiftCatalogItem("g_wing_watch", "Winged Watch", "⌚", 200L, GiftTier.STANDARD),
        GiftCatalogItem("g_private_jet", "Private Jet", "🛩️", 52013L, GiftTier.MYTHIC),
        GiftCatalogItem("g_fireworks", "Fireworks", "🎆", 2000L, GiftTier.LUXURY),
        GiftCatalogItem("g_hyper_car", "Hyper Car", "🏎️", 9999L, GiftTier.LUXURY),
        GiftCatalogItem("g_sakura_kiss", "Sakura Kiss", "🌸", 19999L, GiftTier.MYTHIC),
        GiftCatalogItem("g_prism_ferry", "Prism Ferry", "⛴️", 9999L, GiftTier.LUXURY),
        GiftCatalogItem("g_calli_fan", "Calligraphy Fan", "🪭", 150L, GiftTier.STANDARD),
        GiftCatalogItem("g_falcon", "Golden Falcon", "🦅", 600L, GiftTier.STANDARD),
        GiftCatalogItem("g_sky_castle", "Sky Castle", "🏰", 131420L, GiftTier.MYTHIC),
        GiftCatalogItem("g_rose_villa", "Rose Villa", "🏡", 39999L, GiftTier.MYTHIC),
        GiftCatalogItem("g_star_kiss", "Star Kiss", "💋", 1200L, GiftTier.LUXURY),
        GiftCatalogItem("g_glow_potion", "Glow Potion", "🧪", 1000L, GiftTier.LUXURY),
        GiftCatalogItem("g_love_u", "Love U", "💖", 30L, GiftTier.STANDARD),
        GiftCatalogItem("g_heart", "Heart", "❤️", 520L, GiftTier.STANDARD),
        GiftCatalogItem("g_summer_sundae", "Taste of Summer", "🍨", 299L, GiftTier.LUXURY),
        GiftCatalogItem("g_moon_boat", "Moon Boat", "🌙", 18888L, GiftTier.MYTHIC),
        GiftCatalogItem("g_balloons", "Balloons", "🎈", 5200L, GiftTier.LUXURY),
        GiftCatalogItem("g_love_letter", "Love Letter", "💌", 200L, GiftTier.STANDARD),
        GiftCatalogItem("g_lipstick", "Lipstick", "💄", 180L, GiftTier.STANDARD),
        GiftCatalogItem("g_lemon_fizz", "Lemon Fizz", "🍋", 188L, GiftTier.STANDARD),
        GiftCatalogItem("g_lollipop", "Lollipop", "🍭", 20L, GiftTier.STANDARD),
        GiftCatalogItem("g_finger_heart", "Finger Heart", "🫰", 90L, GiftTier.STANDARD),
        GiftCatalogItem("g_moon_pillow", "Moon Pillow", "🛏️", 120L, GiftTier.STANDARD),
        GiftCatalogItem("g_cricket_bat", "Cricket Bat", "🏏", 200L, GiftTier.STANDARD),
        GiftCatalogItem("g_watermelon", "Watermelon", "🍉", 150L, GiftTier.STANDARD),
        GiftCatalogItem("g_lemons", "Lemons", "🍋", 192L, GiftTier.STANDARD),
        GiftCatalogItem("g_vip_invite", "VIP Invite", "🎟️", 300L, GiftTier.STANDARD),
        GiftCatalogItem("g_gold_heart", "Golden Heart", "💛", 131420L, GiftTier.MYTHIC),
        GiftCatalogItem("sp_star_box", "Star Box", "🌟", 220L, GiftTier.STANDARD),
        GiftCatalogItem("sp_lucky_box", "Lucky Box", "🎁", 88L, GiftTier.STANDARD),
        GiftCatalogItem("sp_galaxy_rocket", "Galaxy Rocket", "🚀", 99999L, GiftTier.MYTHIC),
        GiftCatalogItem("mb_thumbs_up", "Thumbs Up", "👍", 120L, GiftTier.STANDARD),
        GiftCatalogItem("mb_light_board", "Light Board", "🪧", 200L, GiftTier.STANDARD),
        GiftCatalogItem("mb_celebration", "Celebration", "🎉", 2500L, GiftTier.LUXURY),
        GiftCatalogItem("mb_superstar", "Superstar Aura", "✨", 9999L, GiftTier.LUXURY),
        GiftCatalogItem("vp_vr_visor", "VR Visor", "🥽", 150L, GiftTier.STANDARD),
        GiftCatalogItem("vp_star_orb", "Star Orb", "🪩", 520L, GiftTier.STANDARD),
        GiftCatalogItem("vp_magic_lamp", "Magic Lamp", "🪔", 2000L, GiftTier.LUXURY),
        GiftCatalogItem("vp_music_box", "Music Box", "🎶", 5200L, GiftTier.LUXURY),
        GiftCatalogItem("vp_superbike", "Superbike", "🏍️", 8888L, GiftTier.LUXURY),
        GiftCatalogItem("vp_vip_card", "VIP Card", "💳", 300L, GiftTier.STANDARD)
    )

    fun resolveGiftById(id: String): GiftCatalogItem? {
        val canonicalId = when (id) {
            "lollipop" -> "g_lollipop"
            "love_kettle" -> "g_love_kettle"
            "sports_car" -> "g_hyper_car"
            else -> id
        }
        return gifts.firstOrNull { it.id == canonicalId }
            ?: extraDrawerGifts.firstOrNull { it.id == canonicalId }
    }

    // Backpack Item Definitions
    data class BackpackDef(
        val id: String,
        val name: String,
        val emoji: String,
        val kind: String, // RED_PACKET, RING, FREE_GIFT, BOOST_CARD
        val description: String,
        val valueLong: Long = 0L
    )

    val backpackCatalog = mapOf(
        "rp_600" to BackpackDef("rp_600", "600G Red Packet", "🧧", "RED_PACKET", "Instant room rain (no timer, no global alert).", 600L),
        "rp_1200" to BackpackDef("rp_1200", "1,200G Red Packet", "🧧", "RED_PACKET", "Instant room rain (no timer, no global alert).", 1200L),
        "rp_1800" to BackpackDef("rp_1800", "1,800G Red Packet", "🧧", "RED_PACKET", "Instant room rain (no timer, no global alert).", 1800L),
        "rp_2500" to BackpackDef("rp_2500", "2,500G Red Packet", "🧧", "RED_PACKET", "Instant room rain (no timer, no global alert).", 2500L),
        "rp_3000" to BackpackDef("rp_3000", "3,000G Red Packet", "🧧", "RED_PACKET", "Instant room rain (no timer, no global alert).", 3000L),
        "rp_5000" to BackpackDef("rp_5000", "5,000G Royal Packet", "🧧", "RED_PACKET", "Instant room rain (no timer, no global alert).", 5000L),
        "rp_10000" to BackpackDef("rp_10000", "10,000G Global Packet", "🧧", "RED_PACKET", "Timer + Global top notification across all rooms!", 10000L),
        "rp_21000" to BackpackDef("rp_21000", "21,000G Ring Packet", "🧧", "RED_PACKET", "Bonus Global Red Packet with timer from Wedding Rings!", 21000L),
        "rp_50000" to BackpackDef("rp_50000", "50,000G Grand Packet", "🧧", "RED_PACKET", "Timer + Global top notification across all rooms!", 50000L),
        "rp_100000" to BackpackDef("rp_100000", "100,000G Royal Packet", "🧧", "RED_PACKET", "Massive Timer + Global top broadcast across the game!", 100000L),
        "ring_starlight" to BackpackDef("ring_starlight", "Starlight Ring", "💍", "RING", "Showcase or link your CP Partner badge.", 5200L),
        "gift_free_200" to BackpackDef("gift_free_200", "Free 200G Gift", "🎁", "FREE_GIFT", "Send a 200G Spark Star gift in room for FREE!", 200L),
        "card_2x_1h" to BackpackDef("card_2x_1h", "2x Points Card (1H)", "⚡", "BOOST_CARD", "Earn DOUBLE room points for 1 hour (1 pt / 5 min → 2 pts)!", 60L),
        "zw_card_500" to BackpackDef("zw_card_500", "500G Gift Card", "💳", "FREE_GIFT", "Zyro of the World reward gift card — redeemable for gifts in rooms!", 500L),
        "zw_entry_aurora" to BackpackDef("zw_entry_aurora", "Aurora Jet Entry (7d)", "✈️", "ENTRY_EFFECT", "Show off your Aurora Jet room entrance effect for 7 days.", 3000L),
        "zw_bg_palace" to BackpackDef("zw_bg_palace", "Crystal Palace Room BG", "🏰", "ROOM_BG", "Unlock the photorealistic Crystal Palace voice room background.", 8000L),
        "zw_kettle_gift" to BackpackDef("zw_kettle_gift", "Love Kettle Gift", "🫖", "LUXURY_GIFT", "Exclusive Love Kettle luxury gift from Zyro of the World!", 280L),
        "zw_entry_yacht" to BackpackDef("zw_entry_yacht", "Luxury Yacht Entry", "🛥️", "ENTRY_EFFECT", "Grand superyacht entrance banner for any voice room.", 35000L),
        "zw_frame_sapphire" to BackpackDef("zw_frame_sapphire", "Sapphire Royal Frame", "💎", "FRAME", "Glowing sapphire & gold avatar frame from Zyro of the World.", 35000L),
        "zw_badge_world" to BackpackDef("zw_badge_world", "Zyro of the World Badge", "🌍", "BADGE", "Mythic World Legend title & emblem displayed on your profile.", 75000L)
    )

    fun parseBackpack(entries: List<String>): Map<String, Int> {
        val map = LinkedHashMap<String, Int>()
        entries.forEach { raw ->
            val parts = raw.split(":")
            if (parts.size == 2) {
                val qty = parts[1].toIntOrNull() ?: 0
                if (qty > 0) map[parts[0]] = (map[parts[0]] ?: 0) + qty
            }
        }
        return map
    }

    fun encodeBackpack(map: Map<String, Int>): List<String> =
        map.filterValues { it > 0 }.map { (id, qty) -> "$id:$qty" }

    fun addBackpackItem(entries: List<String>, itemId: String, delta: Int): List<String> {
        val m = parseBackpack(entries).toMutableMap()
        m[itemId] = ((m[itemId] ?: 0) + delta).coerceAtLeast(0)
        return encodeBackpack(m)
    }

    // Weekly Bonuses (900 Gold + 1x200G free gift / 1800 Gold + 2x200G free gifts)
    data class WeeklyBonusSpec(
        val id: String,
        val title: String,
        val goldReward: Long,
        val freeGiftCount: Int,
        val subtitle: String
    )

    val weeklyBonuses = listOf(
        WeeklyBonusSpec("weekly_900", "Weekly Silver Pack", 900L, 1, "900 Gold + 1× Free 200G Gift in Backpack"),
        WeeklyBonusSpec("weekly_1800", "Weekly Royal Pack", 1800L, 2, "1,800 Gold + 2× Free 200G Gifts in Backpack")
    )

    fun memberLevelForPoints(points: Long): Int = when {
        points < 50L -> 1
        points < 150L -> 2
        points < 350L -> 3
        points < 700L -> 4
        points < 1200L -> 5
        else -> 6
    }

    val rechargePackages = listOf(
        RechargePackage("starter", "Starter", 1000L, 0L, 250L, "$0.99", "Rs. 280", ""),
        RechargePackage("social", "Party Pack", 5000L, 500L, 1200L, "$4.99", "Rs. 1,350", "+10%"),
        RechargePackage("family", "Family Pack", 12800L, 1200L, 3500L, "$11.99", "Rs. 3,300", "FAMILY"),
        RechargePackage("vip", "Royal VIP", 33500L, 4000L, 9000L, "$29.99", "Rs. 8,200", "HOT"),
        RechargePackage("vault", "Gold Vault", 67500L, 10000L, 18000L, "$59.99", "Rs. 16,500", "+15%"),
        RechargePackage("diamond4", "Diamond 4", 150000L, 25000L, 30000L, "$129.99", "Rs. 35,000", "DIAMOND 4")
    )

    val gamesCatalogue = listOf(
        GameCatalogItem("spy", "Who Is the Spy", "Social Deduction", "🕵️", "Voice-powered bluffing party game with private rooms.", false),
        GameCatalogItem("werewolf", "Space Werewolf", "Strategy", "🐺", "Crewmates vs impostors aboard the ZYRO station.", false),
        GameCatalogItem("ludo", "Ludo", "Board", "🎲", "Classic 4-player multiplayer race board.", true),
        GameCatalogItem("jakaro", "Jakaro", "Card & Board", "🃏", "Fast team marble race powered by card tactics.", true),
        GameCatalogItem("my_card", "My Card", "Card Arena", "♠️", "Built-in trick & speed card duel.", true),
        GameCatalogItem("petrol_sim", "Petrol Pump Sim", "Simulation", "⛽", "Build, fuel, and manage your night highway station.", false),
        GameCatalogItem("pizza_sim", "Pizza Life Sim", "Life Sim", "🍕", "Craft artisan pizzas and serve lively city orders.", false),
        GameCatalogItem("delivery", "Delivery Driver", "Arcade", "🛵", "Beat city rush hour with co-op voice comms.", false),
        GameCatalogItem("mic_grab", "Mic Grab", "Music Party", "🎤", "Race to grab the mic and sing the lyric prompt.", false)
    )

    val timedBoxes = listOf(
        TimedBoxSpec(1, "Free 1", 5, false, "Random 5G / 10G / 20G / 50G Gift"),
        TimedBoxSpec(2, "Free 2", 15, false, "Random 5G / 10G / 20G / 50G Gift"),
        TimedBoxSpec(3, "Free 3", 25, false, "Random 5G / 10G / 20G / 50G Gift"),
        TimedBoxSpec(4, "Free 4", 30, false, "Random 5G / 10G / 20G / 50G Gift"),
        TimedBoxSpec(5, "Free 5", 45, false, "Random 5G / 10G / 20G / 50G Gift"),
        TimedBoxSpec(6, "Free 6", 60, false, "Random 5G / 10G / 20G / 50G Gift"),
        TimedBoxSpec(7, "VIP Box 1", 25, true, "VIP Exclusive 50G Free Gift + 50 Gold"),
        TimedBoxSpec(8, "VIP Box 2", 60, true, "VIP Exclusive 2× 50G Free Gifts + 120 Gold")
    )

    val rings = listOf(
        RingSpec("starlight", "Starlight Band", "💍", 5200L),
        RingSpec("aurora", "Aurora Halo", "💎", 12800L),
        RingSpec("sovereign", "Sovereign Crown", "👑", 28000L)
    )

    // Advanced Voice Room Daily EXP System Constants
    const val ROOM_DAILY_PLAY_EXP_CAP = 5_000L
    const val ROOM_DAILY_GIFT_EXP_CAP = 50_000L
    const val ROOM_DAILY_TOTAL_EXP_CAP = 55_000L
    const val ROOM_PLAY_EXP_INTERVAL_MS = 5 * 60 * 1000L // 5 minutes
    const val ROOM_PLAY_EXP_NORMAL = 5L
    const val ROOM_PLAY_EXP_VIP = 10L
    const val ROOM_EXP_GOLD_RATIO = 10L // 10 Gold = 1 EXP
    const val RED_PACKET_RAIN_DURATION_MS = 20_000L
    const val RED_PACKET_EXPIRY_GRACE_MS = 5 * 60 * 1000L // 5 min grace after rain ends for unclaimed coins

    /** Only 10,000 G & 50,000 G Red Packets qualify for room EXP (NOT 600/1800/3000/100000, and NOT locked rooms). */
    fun isRedPacketEligibleForRoomExp(amount: Long, passwordEnabled: Boolean): Boolean =
        !passwordEnabled && (amount == 10_000L || amount == 50_000L)

    fun currentUtcDayKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US)
        sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
        return sdf.format(java.util.Date(nowMs))
    }

    // Room progression thresholds matching Advanced Voice Room Level Table (Lv.1 - Lv.10).
    val roomLevelThresholds = listOf(
        0L,             // Lv 1
        8_000L,         // Lv 2 (8k)
        30_000L,        // Lv 3 (30k)
        100_000L,       // Lv 4 (100k)
        300_000L,       // Lv 5 (300k)
        800_000L,       // Lv 6 (800k)
        2_000_000L,     // Lv 7 (2000k)
        4_800_000L,     // Lv 8 (4800k)
        11_000_000L,    // Lv 9 (11000k)
        24_000_000L     // Lv 10 (24000k)
    )

    // Strict Family Level Cap: Lv.8 MAX (NO Lv.9 or Lv.10)
    const val FAMILY_MAX_LEVEL = 8
    val familyLevelThresholds = listOf(
        0L,          // Lv 1
        8_000L,      // Lv 2
        30_000L,     // Lv 3
        100_000L,    // Lv 4
        300_000L,    // Lv 5
        1_000_000L,  // Lv 6
        3_500_000L,  // Lv 7
        12_000_000L  // Lv 8 MAX
    )

    fun familyLevelForActiveness(activityPoints: Long): Int {
        var lvl = 1
        for (i in familyLevelThresholds.indices) {
            if (activityPoints >= familyLevelThresholds[i]) lvl = i + 1
        }
        return lvl.coerceIn(1, FAMILY_MAX_LEVEL)
    }

    fun nextFamilyActivenessGoal(currentLevel: Int): Long {
        val idx = currentLevel.coerceIn(1, FAMILY_MAX_LEVEL - 1)
        return familyLevelThresholds.getOrElse(idx) { familyLevelThresholds.last() }
    }

    fun adminSlotsForLevel(level: Int): Int = when {
        level <= 1 -> 3
        level == 2 -> 4
        level == 3 -> 5
        level == 4 -> 6
        level == 5 -> 7
        level == 6 -> 8
        level == 7 -> 9
        level == 8 -> 10
        level == 9 -> 12
        else -> 15
    }

    fun coLeaderSlotsForLevel(level: Int): Int = when {
        level < 5 -> 0
        level == 5 -> 1
        level == 6 -> 2
        level == 7 -> 3
        else -> 4
    }

    /**
     * Extra small bottom guest seats unlocked in Normal Voice Rooms by Room Level:
     * - Lv.1–5: 0 extra seats
     * - Lv.6: +2 small guest seats (indices 10, 11)
     * - Lv.7: +2 more small guest seats (indices 10..13 — 4 total)
     * - Lv.8+: +2 more small guest seats (indices 10..15 — 6 total)
     */
    fun extraGuestSeatsForLevel(level: Int): Int = when {
        level >= 8 -> 6
        level == 7 -> 4
        level == 6 -> 2
        else -> 0
    }

    fun requiredLevelForSeat(seatIndex: Int): Int = when (seatIndex) {
        10, 11 -> 6
        12, 13 -> 7
        14, 15 -> 8
        else -> 1
    }

    fun levelForPoints(points: Long): Int {
        var lvl = 1
        for (i in roomLevelThresholds.indices) {
            if (points >= roomLevelThresholds[i]) lvl = i + 1
        }
        return lvl.coerceIn(1, 10)
    }

    // Exact 21-tier Charm Icon progression from Part 4 Video 2 (5 Gold gift = 1 Charm)
    data class CharmTier(
        val minCharm: Long,
        val label: String,
        val shortLabel: String,
        val emoji: String
    )

    // 5 Gold Gift = 1 Charm. k = 1,000. Exact 21 levels across 7 3D badge families.
    val charmIconTiers = listOf(
        CharmTier(1_000L, "Star 1", "1k", "L1"),
        CharmTier(4_000L, "Star 2", "4k", "L2"),
        CharmTier(12_000L, "Star 3", "12k", "L3"),
        CharmTier(30_000L, "Diamond 4", "30k", "L4"),
        CharmTier(80_000L, "Diamond 5", "80k", "L5"),
        CharmTier(160_000L, "Diamond 6", "160k", "L6"),
        CharmTier(300_000L, "Crown 7", "300k", "L7"),
        CharmTier(500_000L, "Crown 8", "500k", "L8"),
        CharmTier(1_000_000L, "Crown 9", "1000k", "L9"),
        CharmTier(2_000_000L, "Royal Crown 10", "2000k", "L10"),
        CharmTier(3_500_000L, "Royal Crown 11", "3500k", "L11"),
        CharmTier(6_000_000L, "Royal Crown 12", "6000k", "L12"),
        CharmTier(8_500_000L, "Castle Crown 13", "8500k", "L13"),
        CharmTier(12_000_000L, "Castle Crown 14", "12000k", "L14"),
        CharmTier(16_000_000L, "Castle Crown 15", "16000k", "L15"),
        CharmTier(26_000_000L, "Wing Crown 16", "26000k", "L16"),
        CharmTier(48_000_000L, "Wing Crown 17", "48000k", "L17"),
        CharmTier(86_000_000L, "Wing Crown 18", "86000k", "L18"),
        CharmTier(120_000_000L, "Legend Emblem 19", "120000k", "L19"),
        CharmTier(240_000_000L, "Legend Emblem 20", "240000k", "L20"),
        CharmTier(360_000_000L, "Legend Emblem 21", "360000k", "L21")
    )

    fun badgeForChance(chance: Long): IdBadgeInfo {
        if (chance < 1_000L) return IdBadgeInfo("No Star", "", 0L, 1_000L)
        var currentIdx = 0
        for (i in charmIconTiers.indices) {
            if (chance >= charmIconTiers[i].minCharm) currentIdx = i
        }
        val cur = charmIconTiers[currentIdx]
        val next = charmIconTiers.getOrNull(currentIdx + 1)?.minCharm
        return IdBadgeInfo(cur.label, cur.emoji, cur.minCharm, next)
    }

    fun formatStyledName(name: String, style: String): String = when (style) {
        "ROYAL_GOLD" -> "✦ $name ✦"
        "CYBER_CYAN" -> "⚡ $name"
        "SERIF_LUX" -> "◈ $name ◈"
        else -> name
    }

    fun isVerifiedOwnerEmail(email: String?, emailVerified: Boolean): Boolean =
        emailVerified && email.equals(OWNER_EMAIL, ignoreCase = true)

    fun buildRechargeUrl(baseUrl: String, zyroId: String): String {
        val trimmed = baseUrl.trim()
        if (trimmed.isEmpty()) return ""
        val cleanId = zyroId.trim()
        if (cleanId.isEmpty()) return trimmed
        val separator = if ('?' in trimmed) "&" else "?"
        return "${trimmed}${separator}zyroId=${android.net.Uri.encode(cleanId)}"
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
