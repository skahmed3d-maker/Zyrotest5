package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class ZyroRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in first.")

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun generateZyroId(): String =
        "Z${Random.nextInt(100000, 999999)}"

    private fun <T> Flow<T>.guardFirestore(op: OperationType, path: String, uid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }

    // --- Account & Public Profile ---

    fun observeMyAccount(uid: String): Flow<UserAccount?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestore(OperationType.GET, path, uid)
        )
    }

    fun observeAdminAccess(uid: String): Flow<Boolean> = flow {
        val path = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { it.exists() }
                .guardFirestore(OperationType.GET, path, uid)
        )
    }

    fun observePublicProfiles(uid: String): Flow<List<PublicProfile>> = flow {
        val path = "publicProfiles"
        emitAll(
            db.collection("publicProfiles")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { it.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun createOrUpdateProfile(
        displayName: String,
        styledNameStyle: String,
        avatarEmoji: String,
        bio: String,
        gender: String = "Unspecified",
        country: String = "Pakistan",
        customDpUri: String = ""
    ): Result<UserAccount> {
        val cleanName = displayName.trim().take(40).ifBlank { "ZYRO Member" }
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}"
        return try {
            val activeUid = requireUserId()
            val userRef = db.collection("users").document(activeUid)
            val existing = userRef.get().await()
            val storedZyroId = existing.getString("zyroId")?.takeIf { it.isNotBlank() }
            val zyroId = storedZyroId ?: generateZyroId()

            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to activeUid,
                    "zyroId" to zyroId,
                    "displayName" to cleanName,
                    "styledNameStyle" to styledNameStyle.take(24),
                    "bio" to bio.trim().take(240),
                    "avatarEmoji" to avatarEmoji.take(16),
                    "gender" to gender.take(20).ifBlank { "Unspecified" },
                    "country" to country.take(40).ifBlank { "Pakistan" },
                    "customDpUri" to customDpUri.take(65536),
                    "backpackEntries" to emptyList<String>(),
                    "doublePointsUntilMs" to 0L,
                    "lastWeeklyClaimWeek" to "",
                    "chancePoints" to 0L,
                    "goldCoins" to 100L, // Part 5: new accounts start with only 100 Gold coins
                    "paidCoinsLedgerTotal" to 0L,
                    "grantCoinsLedgerTotal" to 100L,
                    "familyCoins" to 0L,
                    "ownedItemIds" to emptyList<String>(),
                    "equippedFrameId" to "",
                    "equippedBubbleId" to "",
                    "equippedEntranceId" to "",
                    "hideLocation" to true,
                    "invisibleMode" to false,
                    "vipActive" to false,
                    "vipExpiresAtMs" to 0L,
                    "vipPoints" to 0L,
                    "vipLevel" to 1L,
                    "freeGiftEntries" to emptyList<String>(),
                    "loginStreak" to 1L,
                    "lastDailyClaimDay" to "",
                    "role" to "USER",
                    "banStatus" to "NONE",
                    "cpPartnerZyroId" to "",
                    "familyId" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
            } else {
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "styledNameStyle" to styledNameStyle.take(24),
                    "bio" to bio.trim().take(240),
                    "avatarEmoji" to avatarEmoji.take(16),
                    "gender" to gender.take(20).ifBlank { "Unspecified" },
                    "country" to country.take(40).ifBlank { "Pakistan" },
                    "customDpUri" to customDpUri.take(65536),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (storedZyroId == null) {
                    updateMap["zyroId"] = zyroId
                }
                userRef.update(updateMap).await()
            }

            // Mirror non-PII public profile
            val account = userRef.get().await().toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserAccount(userId = activeUid, zyroId = zyroId, displayName = cleanName)
            syncPublicProfile(account, activeRoomId = "")
            ensureOwnerConfigIfEligible(activeUid)
            Result.success(account)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun ensureOwnerConfigIfEligible(uid: String) {
        val user = auth.currentUser ?: return
        if (ZyroCatalog.isVerifiedOwnerEmail(user.email, user.isEmailVerified)) {
            try {
                db.collection("appConfig").document("owner").set(
                    mapOf("ownerUid" to uid, "updatedAt" to FieldValue.serverTimestamp()),
                    SetOptions.merge()
                ).await()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.WRITE, "appConfig/owner")
            }
        }
    }

    // --- App Config (Owner-only writes, signed-in reads) ---

    fun observeAppConfig(uid: String): Flow<AppConfigDoc> = flow {
        val path = "appConfig/owner"
        emitAll(
            db.collection("appConfig").document("owner")
                .snapshots()
                .map { snap ->
                    val raw = snap.toObject(AppConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppConfigDoc()
                    raw.copy(
                        ownerZyroId = raw.ownerZyroId.ifBlank { "Z701110" },
                        rechargeWebsiteUrl = raw.rechargeWebsiteUrl.ifBlank { "https://skahmed3d-maker.github.io/zyrorecharge/" },
                        livekitUrl = raw.livekitUrl.ifBlank { ZyroLiveKitManager.DEFAULT_LIVEKIT_URL },
                        livekitTokenServerUrl = raw.livekitTokenServerUrl.ifBlank { ZyroLiveKitManager.DEFAULT_TOKEN_SERVER_URL },
                        paymentServerUrl = raw.paymentServerUrl.ifBlank { "https://asia-south1-gen-lang-client-0095983112.cloudfunctions.net/api" },
                        announcementBanner = raw.announcementBanner.ifBlank {
                            "Welcome to ZYRO Live! Join voice rooms, start PK battles, send gifts & catch Red Packets!"
                        }
                    )
                }
                .guardFirestore(OperationType.GET, path, uid)
        )
    }

    suspend fun updateAppConfig(
        ownerZyroId: String? = null,
        rechargeWebsiteUrl: String? = null,
        livekitUrl: String? = null,
        livekitTokenServerUrl: String? = null,
        announcementBanner: String? = null,
        maintenanceMode: Boolean? = null,
        roomLevel2Threshold: Long? = null,
        giftPointMultiplier: Long? = null,
        rebatePercent: Long? = null,
        roomGrowthRatePct: Long? = null,
        bonusMultiplierPct: Long? = null,
        redPacketFeePct: Long? = null,
        weekly1Title: String? = null,
        weekly1PriceRs: Long? = null,
        weekly1Gold: Long? = null,
        weekly1FreeGifts: Long? = null,
        weekly1Entrance: String? = null,
        weekly2Title: String? = null,
        weekly2PriceRs: Long? = null,
        weekly2Gold: Long? = null,
        weekly2FreeGifts: Long? = null,
        weekly2Entrance: String? = null,
        paymentServerUrl: String? = null,
        grandAnimationsEnabled: Boolean? = null,
        giftSoundEnabled: Boolean? = null,
        reduceEffectsEnabled: Boolean? = null,
        comboEnabled: Boolean? = null,
        comboTimeoutSec: Long? = null,
        giftDurationMs: Long? = null,
        giftLevelOverrides: List<String>? = null,
        defaultFrameDurationDays: Long? = null,
        maxGiftReturnPct: Long? = null
    ): Result<Unit> {
        val path = "appConfig/owner"
        return try {
            val uid = requireUserId()
            val payload = mutableMapOf<String, Any>(
                "ownerUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (ownerZyroId != null) payload["ownerZyroId"] = ownerZyroId.trim().uppercase(Locale.US).take(24)
            if (rechargeWebsiteUrl != null) {
                val cleanUrl = rechargeWebsiteUrl.trim().take(250)
                if (cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://", ignoreCase = true)) {
                    return Result.failure(IllegalArgumentException("Recharge website URL must start with https://"))
                }
                payload["rechargeWebsiteUrl"] = cleanUrl
            }
            if (livekitUrl != null) {
                val cleanLk = livekitUrl.trim().take(250)
                if (cleanLk.isNotEmpty() && !cleanLk.startsWith("wss://", ignoreCase = true) && !cleanLk.startsWith("https://", ignoreCase = true)) {
                    return Result.failure(IllegalArgumentException("LiveKit URL must start with wss:// or https://"))
                }
                payload["livekitUrl"] = cleanLk
            }
            if (livekitTokenServerUrl != null) {
                val cleanTk = livekitTokenServerUrl.trim().trimEnd('/').take(250)
                if (cleanTk.isNotEmpty() && !cleanTk.startsWith("https://", ignoreCase = true)) {
                    return Result.failure(IllegalArgumentException("LiveKit Token Server URL must start with https://"))
                }
                payload["livekitTokenServerUrl"] = cleanTk
            }
            if (announcementBanner != null) payload["announcementBanner"] = announcementBanner.trim().take(200)
            if (maintenanceMode != null) payload["maintenanceMode"] = maintenanceMode
            if (roomLevel2Threshold != null) payload["roomLevel2Threshold"] = roomLevel2Threshold.coerceIn(1000L, 100000L)
            if (giftPointMultiplier != null) payload["giftPointMultiplier"] = giftPointMultiplier.coerceIn(1L, 100L)
            if (rebatePercent != null) payload["rebatePercent"] = rebatePercent.coerceIn(1L, 95L)
            if (roomGrowthRatePct != null) payload["roomGrowthRatePct"] = roomGrowthRatePct.coerceIn(1L, 100L)
            if (bonusMultiplierPct != null) payload["bonusMultiplierPct"] = bonusMultiplierPct.coerceIn(1L, 100L)
            if (redPacketFeePct != null) payload["redPacketFeePct"] = redPacketFeePct.coerceIn(0L, 50L)
            if (weekly1Title != null) payload["weekly1Title"] = weekly1Title.trim().take(60)
            if (weekly1PriceRs != null) payload["weekly1PriceRs"] = weekly1PriceRs.coerceIn(1L, 500000L)
            if (weekly1Gold != null) payload["weekly1Gold"] = weekly1Gold.coerceIn(1L, 5000000L)
            if (weekly1FreeGifts != null) payload["weekly1FreeGifts"] = weekly1FreeGifts.coerceIn(0L, 50L)
            if (weekly1Entrance != null) payload["weekly1Entrance"] = weekly1Entrance.trim().take(60)
            if (weekly2Title != null) payload["weekly2Title"] = weekly2Title.trim().take(60)
            if (weekly2PriceRs != null) payload["weekly2PriceRs"] = weekly2PriceRs.coerceIn(1L, 500000L)
            if (weekly2Gold != null) payload["weekly2Gold"] = weekly2Gold.coerceIn(1L, 5000000L)
            if (weekly2FreeGifts != null) payload["weekly2FreeGifts"] = weekly2FreeGifts.coerceIn(0L, 50L)
            if (weekly2Entrance != null) payload["weekly2Entrance"] = weekly2Entrance.trim().take(60)
            if (paymentServerUrl != null) {
                val cleanApi = paymentServerUrl.trim().trimEnd('/').take(250)
                if (cleanApi.isNotEmpty() && !cleanApi.startsWith("https://", ignoreCase = true)) {
                    return Result.failure(IllegalArgumentException("Payment Server URL must start with https://"))
                }
                payload["paymentServerUrl"] = cleanApi
            }
            if (grandAnimationsEnabled != null) payload["grandAnimationsEnabled"] = grandAnimationsEnabled
            if (giftSoundEnabled != null) payload["giftSoundEnabled"] = giftSoundEnabled
            if (reduceEffectsEnabled != null) payload["reduceEffectsEnabled"] = reduceEffectsEnabled
            if (comboEnabled != null) payload["comboEnabled"] = comboEnabled
            if (comboTimeoutSec != null) payload["comboTimeoutSec"] = comboTimeoutSec.coerceIn(5L, 10L)
            if (giftDurationMs != null) payload["giftDurationMs"] = giftDurationMs.coerceIn(1500L, 9000L)
            if (giftLevelOverrides != null) payload["giftLevelOverrides"] = giftLevelOverrides.take(80)
            if (defaultFrameDurationDays != null) payload["defaultFrameDurationDays"] = defaultFrameDurationDays.coerceIn(1L, 365L)
            if (maxGiftReturnPct != null) payload["maxGiftReturnPct"] = maxGiftReturnPct.coerceIn(10L, 95L)

            db.collection("appConfig").document("owner").set(payload, SetOptions.merge()).await()
            addGlobalAudit(uid, "appConfig/owner", "CONFIG_UPDATE", "Updated live app configuration")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMasterConfig(
        giftsEnabled: Boolean,
        redPacketsEnabled: Boolean,
        pkBattlesEnabled: Boolean,
        videoRoomsEnabled: Boolean,
        familyCreationEnabled: Boolean,
        realisticVectorGiftFxEnabled: Boolean,
        minGiftReturnPct: Long,
        maxGiftReturnPct: Long,
        musicMaxQueueSize: Long,
        musicDefaultMode: String,
        roomDailyXpCap: Long,
        roomPlayXpCap: Long,
        roomGiftXpCap: Long,
        memberGroupGraceDays: Long,
        memberGroupPlayTargetMin: Long,
        memberGroupChatTarget: Long,
        memberGroupGiftTargetGold: Long,
        memberGroupVipMultiplier: Long,
        vipRelegationEnabled: Boolean,
        vipPointsPer100Gold: Long,
        ludoEnabled: Boolean,
        ludoServerUrl: String,
        ludoTurnSeconds: Long,
        ludoReconnectSec: Long
    ): Result<Unit> {
        val path = "appConfig/owner"
        return try {
            val uid = requireUserId()
            val cleanMaxReturn = maxGiftReturnPct.coerceIn(10L, 95L)
            val cleanMinReturn = minGiftReturnPct.coerceIn(0L, (cleanMaxReturn - 1L).coerceAtLeast(0L))
            val cleanLudoUrl = ludoServerUrl.trim().trimEnd('/').take(250)
            if (cleanLudoUrl.isNotEmpty() && !cleanLudoUrl.startsWith("https://", ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Ludo Server URL must start with https://"))
            }
            val cleanMusicMode = if (musicDefaultMode.equals("MANUAL", ignoreCase = true)) "MANUAL" else "AUTO"
            val payload = mapOf<String, Any>(
                "ownerUid" to uid,
                "giftsEnabled" to giftsEnabled,
                "redPacketsEnabled" to redPacketsEnabled,
                "pkBattlesEnabled" to pkBattlesEnabled,
                "videoRoomsEnabled" to videoRoomsEnabled,
                "familyCreationEnabled" to familyCreationEnabled,
                "realisticVectorGiftFxEnabled" to realisticVectorGiftFxEnabled,
                "minGiftReturnPct" to cleanMinReturn,
                "maxGiftReturnPct" to cleanMaxReturn,
                "musicMaxQueueSize" to musicMaxQueueSize.coerceIn(10L, 50L),
                "musicDefaultMode" to cleanMusicMode,
                "roomDailyXpCap" to roomDailyXpCap.coerceIn(1000L, 500000L),
                "roomPlayXpCap" to roomPlayXpCap.coerceIn(0L, 200000L),
                "roomGiftXpCap" to roomGiftXpCap.coerceIn(0L, 500000L),
                "memberGroupGraceDays" to memberGroupGraceDays.coerceIn(1L, 90L),
                "memberGroupPlayTargetMin" to memberGroupPlayTargetMin.coerceIn(5L, 2000L),
                "memberGroupChatTarget" to memberGroupChatTarget.coerceIn(1L, 1000L),
                "memberGroupGiftTargetGold" to memberGroupGiftTargetGold.coerceIn(100L, 1000000L),
                "memberGroupVipMultiplier" to memberGroupVipMultiplier.coerceIn(1L, 10L),
                "vipRelegationEnabled" to vipRelegationEnabled,
                "vipPointsPer100Gold" to vipPointsPer100Gold.coerceIn(1L, 100L),
                "ludoEnabled" to ludoEnabled,
                "ludoServerUrl" to cleanLudoUrl,
                "ludoTurnSeconds" to ludoTurnSeconds.coerceIn(10L, 60L),
                "ludoReconnectSec" to ludoReconnectSec.coerceIn(15L, 180L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("appConfig").document("owner").set(payload, SetOptions.merge()).await()
            addGlobalAudit(uid, "appConfig/owner", "MASTER_CONFIG_UPDATE", "Updated master game controls")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Shop & Inventory ---

    fun observeShopItems(uid: String): Flow<List<ShopItemDoc>> = flow {
        val path = "shopItems"
        emitAll(
            db.collection("shopItems")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ShopItemDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.price }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun upsertShopItem(item: ShopItemDoc): Result<Unit> {
        val itemId = item.id.ifBlank { "item_${System.currentTimeMillis()}" }.take(64)
        val path = "shopItems/$itemId"
        return try {
            val uid = requireUserId()
            val cleanName = item.name.trim().take(60)
            if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Item name is required."))
            db.collection("shopItems").document(itemId).set(
                mapOf(
                    "name" to cleanName,
                    "category" to item.category,
                    "emoji" to item.emoji.take(16).ifBlank { "✨" },
                    "description" to item.description.trim().take(200),
                    "currency" to item.currency,
                    "price" to item.price.coerceAtLeast(1L),
                    "active" to item.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            addGlobalAudit(uid, itemId, "SHOP_ITEM_UPSERT", "Saved shop item: $cleanName (${item.price} ${item.currency})")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteShopItem(itemId: String): Result<Unit> {
        val path = "shopItems/$itemId"
        return try {
            val uid = requireUserId()
            db.collection("shopItems").document(itemId).delete().await()
            addGlobalAudit(uid, itemId, "SHOP_ITEM_DELETE", "Deleted shop item $itemId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun buyShopItem(account: UserAccount, item: ShopItemDoc): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            if (ZyroDomainRules.isPermanentOwnerFrame(item.id)) {
                return Result.failure(IllegalStateException("ZYRO Sovereign VIP frame is exclusive to the App Owner."))
            }
            if (item.id in account.ownedItemIds && item.category != "FRAMES" && item.category != "FAMILY_SHOP") {
                return Result.failure(IllegalStateException("You already own ${item.name}."))
            }
            val newOwned = (account.ownedItemIds + item.id).distinct()
            val updates = mutableMapOf<String, Any>(
                "ownedItemIds" to newOwned,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (item.category == "FRAMES" || item.category == "FAMILY_SHOP") {
                val cfgDays = runCatching {
                    db.collection("appConfig").document("owner").get().await().getLong("defaultFrameDurationDays")
                }.getOrNull() ?: ZyroDomainRules.DEFAULT_TIMED_FRAME_DAYS
                val safeDays = cfgDays.coerceIn(1L, 365L)
                val expMs = System.currentTimeMillis() + safeDays * 24L * 60L * 60L * 1000L
                updates["backpackEntries"] = ZyroDomainRules.upsertFrameExpiryEntry(account.backpackEntries, item.id, expMs)
            }
            if (item.category == "BUBBLES") {
                updates["equippedBubbleId"] = item.id
            }
            if (item.currency == "FAMILY_COIN") {
                if (account.familyCoins < item.price) {
                    return Result.failure(IllegalStateException("Need ${item.price} Family Coins. Complete Family tasks first!"))
                }
                updates["familyCoins"] = account.familyCoins - item.price
            } else {
                if (account.goldCoins < item.price) {
                    return Result.failure(IllegalStateException("Need ${item.price} Gold for ${item.name}."))
                }
                updates["goldCoins"] = account.goldCoins - item.price
            }
            db.collection("users").document(uid).update(updates).await()
            if (item.category == "BUBBLES") {
                runCatching {
                    db.collection("publicProfiles").document(uid).update(
                        mapOf("equippedBubbleId" to item.id, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = -item.price,
                sourceType = "SHOP_PURCHASE",
                reason = "Purchased ${item.name} (${item.currency})"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipShopItem(account: UserAccount, item: ShopItemDoc): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val field = when (item.category) {
                "FRAMES", "FAMILY_SHOP" -> "equippedFrameId"
                "BUBBLES" -> "equippedBubbleId"
                "ENTRANCES" -> "equippedEntranceId"
                "SEATS", "SEAT_EFFECTS" -> "equippedSeatId"
                else -> return Result.success(Unit)
            }
            db.collection("users").document(uid).update(
                mapOf(field to item.id, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            runCatching {
                db.collection("publicProfiles").document(uid).update(
                    mapOf(field to item.id, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Strict WePlay-style Shop purchase:
     * - Deducts ONLY the duration-scaled price (ZERO Gold refunded to buyer on ANY item!).
     * - Rings (Wedding / Single's): Forever only. Grants scaled Charm + Protection to the
     *   RECIPIENT / proposed partner ONLY (updates recipient chancePoints + buyer rank in
     *   recipient's guardRecords) AND adds a scaled Red Packet to buyer's backpack.
     * - Tokens / Ribbons: Forever only. Grants scaled Charm + Guardian + Intimacy to the
     *   RECIPIENT ONLY (updates recipient chancePoints + guardRecords). NO Gold, NO Red Packet.
     * - ALL other items (Frames, Bubbles, Effects, Backgrounds, Games, Items, Family):
     *   Visual/utility only — ZERO Charm, ZERO Protection, ZERO Gold, ZERO Red Packets!
     */
    suspend fun purchaseCatalogShopItem(
        account: UserAccount,
        item: ShopCatalogEntry,
        duration: String,
        effectivePrice: Long,
        recipientUid: String? = null,
        recipientName: String? = null
    ): Result<String> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            if (ZyroDomainRules.isPermanentOwnerFrame(item.id)) {
                return Result.failure(IllegalStateException("ZYRO Sovereign VIP frame is exclusive to the App Owner and cannot be bought."))
            }
            val isRing = SocialCatalog.isRingItem(item)
            val isTokenRibbon = SocialCatalog.isTokenRibbonItem(item)

            // Part 7 #24: Buying a CP ring or Ribbon token puts it in Backpack if no recipient passed yet.
            val directTokenSend = isTokenRibbon && !recipientUid.isNullOrBlank() && recipientUid != uid
            if (item.currency == "GOLD" && account.goldCoins < effectivePrice) {
                return Result.failure(IllegalStateException("Need ${"%,d".format(effectivePrice)} Gold for ${item.name}."))
            }
            if (item.currency == "FAMILY_COIN" && account.familyCoins < effectivePrice) {
                return Result.failure(IllegalStateException("Need ${"%,d".format(effectivePrice)} Family Coins."))
            }

            val newOwned = (account.ownedItemIds + item.id).distinct()
            val updates = mutableMapOf<String, Any>(
                "ownedItemIds" to newOwned,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (item.currency == "GOLD") {
                updates["goldCoins"] = account.goldCoins - effectivePrice
            } else if (item.currency == "FAMILY_COIN") {
                updates["familyCoins"] = account.familyCoins - effectivePrice
            }

            // ONLY Rings grant a scaled Red Packet bonus to the buyer's backpack (NO Gold refund!)
            var redPacketLabel = ""
            var updatedBackpack = account.backpackEntries
            if (SocialCatalog.isFrameItem(item)) {
                val durMs = SocialCatalog.durationMillis(duration)
                val cfgDays = runCatching {
                    db.collection("appConfig").document("owner").get().await().getLong("defaultFrameDurationDays")
                }.getOrNull() ?: ZyroDomainRules.DEFAULT_TIMED_FRAME_DAYS
                val safeDur = if (durMs <= 0L || durMs > 365L * 24L * 60L * 60L * 1000L) {
                    cfgDays.coerceIn(1L, 365L) * 24L * 60L * 60L * 1000L
                } else durMs
                val expiresAt = System.currentTimeMillis() + safeDur
                updatedBackpack = ZyroDomainRules.upsertFrameExpiryEntry(updatedBackpack, item.id, expiresAt)
            }
            if (isRing) {
                // Part 7 #24: Ring goes into Backpack only. Charm & Red Packet are NOT granted until partner accepts!
                updatedBackpack = ZyroCatalog.addBackpackItem(updatedBackpack, "${ZyroDomainRules.SHOP_RING_PREFIX}${item.id}", 1)
            } else if (isTokenRibbon && !directTokenSend) {
                // Store Ribbon / Token in Backpack so user can tap Use -> pick friend (> 1,000 Charm) -> send request!
                updatedBackpack = ZyroCatalog.addBackpackItem(updatedBackpack, "${ZyroDomainRules.SHOP_TOKEN_PREFIX}${item.id}", 1)
            }
            if (updatedBackpack != account.backpackEntries) {
                updates["backpackEntries"] = updatedBackpack
            }
            val isBubbleItem = item.section in listOf("Chat Bubbles", "Room Bubbles")
            if (isBubbleItem) {
                updates["equippedBubbleId"] = item.id
            }
            if (item.section.equals("Gifts", ignoreCase = true) || item.id.startsWith("g_")) {
                updates["freeGiftEntries"] = ZyroCatalog.addBackpackItem(account.freeGiftEntries, item.id, 1)
            }

            db.collection("users").document(uid).update(updates).await()
            if (isBubbleItem) {
                runCatching {
                    db.collection("publicProfiles").document(uid).update(
                        mapOf("equippedBubbleId" to item.id, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }

            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = -effectivePrice,
                sourceType = "SHOP_PURCHASE",
                reason = "Shop: ${item.name} ($duration)${if (recipientName != null) " → $recipientName" else ""}"
            )

            // Credit Charm + Protection / Guard List ONLY for Tokens/Ribbons here.
            // CP Rings grant Charm ONLY when the friend ACCEPTS the request from Backpack!
            if (isTokenRibbon && !recipientUid.isNullOrBlank() && recipientUid != uid) {
                val charmGain = SocialCatalog.tokenCharmFor(effectivePrice)
                if (charmGain > 0L) {
                    runCatching {
                        db.collection("users").document(recipientUid).update(
                            mapOf(
                                "chancePoints" to FieldValue.increment(charmGain),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    runCatching {
                        db.collection("publicProfiles").document(recipientUid).update(
                            mapOf(
                                "chancePoints" to FieldValue.increment(charmGain),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    runCatching {
                        val guardDocId = "${recipientUid}_${uid}"
                        val guardRef = db.collection("guardRecords").document(guardDocId)
                        val guardSnap = guardRef.get().await()
                        val prevGift = guardSnap.getLong("giftCharm") ?: 0L
                        val prevProtect = guardSnap.getLong("protectCharm") ?: 0L
                        val nextProtect = prevProtect + charmGain
                        guardRef.set(
                            mapOf(
                                "targetUid" to recipientUid.take(128),
                                "senderUid" to uid,
                                "senderZyroId" to account.zyroId.take(24),
                                "senderName" to account.displayName.take(40).ifBlank { "Guardian" },
                                "senderAvatar" to account.avatarEmoji.take(16).ifBlank { "💍" },
                                "senderDpUri" to account.customDpUri.take(65536),
                                "giftCharm" to prevGift,
                                "protectCharm" to nextProtect,
                                "totalCharm" to (prevGift + nextProtect),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    runCatching {
                        createNotification(
                            targetUid = recipientUid,
                            title = "New Token Ribbon!",
                            body = "${account.displayName} sent ${item.name} (+${"%,d".format(charmGain)} Charm, Guardian & Intimacy)!",
                            agentType = "JUDGE"
                        )
                    }
                }
                Result.success("Used ${item.name} for ${recipientName ?: "friend"}! Recipient got +${"%,d".format(charmGain)} Charm, Guardian & Intimacy.")
            } else if (isTokenRibbon) {
                Result.success("${item.name} added to your Backpack! Tap Use with a friend (1,000+ guard points) to send a Ribbon request.")
            } else if (isRing) {
                Result.success("${item.name} added to your Backpack! Tap Use with a friend (3,000+ guard points) to send a CP request.")
            } else if (isBubbleItem) {
                Result.success("${item.name} purchased & equipped! Turn it off anytime in Backpack → Bubbles.")
            } else {
                Result.success("Purchased ${item.name} ($duration)!")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipCatalogShopItem(account: UserAccount, item: ShopCatalogEntry): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val field = when (item.section) {
                "Frames", "Family Frame" -> "equippedFrameId"
                "Chat Bubbles", "Room Bubbles" -> "equippedBubbleId"
                "Entrance Effects" -> "equippedEntranceId"
                "Seat Effects" -> "equippedSeatId"
                else -> return Result.success(Unit)
            }
            db.collection("users").document(uid).update(
                mapOf(field to item.id, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            runCatching {
                db.collection("publicProfiles").document(uid).update(
                    mapOf(field to item.id, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipFrameById(account: UserAccount, frameId: String, isVerifiedOwner: Boolean): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val isOwnerPermanent = ZyroDomainRules.isPermanentOwnerFrame(frameId)
            val expiries = ZyroDomainRules.parseFrameExpiries(account.backpackEntries)
            val serverExp = expiries[frameId] ?: 0L
            val hasUnexpiredServerEntry = serverExp > System.currentTimeMillis()
            val owned = if (isOwnerPermanent) {
                isVerifiedOwner || frameId in account.ownedItemIds
            } else {
                frameId in account.ownedItemIds || hasUnexpiredServerEntry
            }
            if (!owned) {
                return Result.failure(IllegalStateException(if (isOwnerPermanent) "ZYRO Sovereign VIP frame is exclusive to the Owner." else "You do not own this frame."))
            }
            val updates = mutableMapOf<String, Any>(
                "equippedFrameId" to frameId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!isOwnerPermanent) {
                if (serverExp <= 0L) {
                    // Convert legacy permanent non-owner frame into a timed frame with owner-configured duration
                    val cfgDays = runCatching {
                        db.collection("appConfig").document("owner").get().await().getLong("defaultFrameDurationDays")
                    }.getOrNull() ?: ZyroDomainRules.DEFAULT_TIMED_FRAME_DAYS
                    val newExp = System.currentTimeMillis() + cfgDays.coerceIn(1L, 365L) * 24L * 60L * 60L * 1000L
                    updates["backpackEntries"] = ZyroDomainRules.upsertFrameExpiryEntry(account.backpackEntries, frameId, newExp)
                } else if (!ZyroDomainRules.isFrameActive(frameId, serverExp)) {
                    return Result.failure(IllegalStateException("This frame has expired."))
                }
            }
            if (!isOwnerPermanent && frameId !in account.ownedItemIds) {
                updates["ownedItemIds"] = (account.ownedItemIds + frameId).distinct().take(100)
            }
            db.collection("users").document(uid).update(updates).await()
            runCatching {
                db.collection("publicProfiles").document(uid).update(
                    mapOf("equippedFrameId" to frameId, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unequipFrame(account: UserAccount): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf("equippedFrameId" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            runCatching {
                db.collection("publicProfiles").document(uid).update(
                    mapOf("equippedFrameId" to "", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unequipBubble(account: UserAccount): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf("equippedBubbleId" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            runCatching {
                db.collection("publicProfiles").document(uid).update(
                    mapOf("equippedBubbleId" to "", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unequipEntrance(account: UserAccount): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf("equippedEntranceId" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            runCatching {
                db.collection("publicProfiles").document(uid).update(
                    mapOf("equippedEntranceId" to "", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unequipSeat(account: UserAccount): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf("equippedSeatId" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            runCatching {
                db.collection("publicProfiles").document(uid).update(
                    mapOf("equippedSeatId" to "", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCoinPackRates(rates: List<String>): Result<Unit> {
        val path = "appConfig/global"
        return try {
            requireUserId()
            val sanitized = rates.map { it.trim().take(120) }.filter { it.isNotBlank() }.take(20)
            db.collection("appConfig").document("global").set(
                mapOf(
                    "coinPackRates" to sanitized,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                com.google.firebase.firestore.SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearExpiredEquippedFrame(account: UserAccount, frameId: String): Result<Unit> {
        if (frameId.isBlank() || ZyroDomainRules.isPermanentOwnerFrame(frameId)) return Result.success(Unit)
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val cleanedEntries = account.backpackEntries.filterNot { it.startsWith("${ZyroDomainRules.FRAME_EXPIRY_PREFIX}$frameId:") }
            val cleanedOwned = account.ownedItemIds.filterNot { it == frameId }
            val updates = mutableMapOf<String, Any>(
                "backpackEntries" to cleanedEntries,
                "ownedItemIds" to cleanedOwned,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (account.equippedFrameId == frameId) {
                updates["equippedFrameId"] = ""
            }
            db.collection("users").document(uid).update(updates).await()
            if (account.equippedFrameId == frameId) {
                runCatching {
                    db.collection("publicProfiles").document(uid).update(
                        mapOf("equippedFrameId" to "", "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncPublicProfile(
        account: UserAccount,
        activeRoomId: String = "",
        familyNameOverride: String? = null
    ) {
        val uid = account.userId.ifBlank { requireUserId() }
        val userRef = db.collection("users").document(uid)
        val pubRef = db.collection("publicProfiles").document(uid)

        // CRITICAL: Never regenerate zyroId here! Always reuse users/{uid}.zyroId.
        var stableZyroId = account.zyroId.trim()
        if (stableZyroId.isEmpty()) {
            val userSnap = userRef.get().await()
            val stored = userSnap.getString("zyroId")?.trim().orEmpty()
            stableZyroId = if (stored.isNotEmpty()) {
                stored
            } else {
                val created = generateZyroId()
                userRef.update(
                    mapOf(
                        "zyroId" to created,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                created
            }
        }

        val badge = ZyroCatalog.badgeForChance(account.chancePoints)
        val resolvedFamily = familyNameOverride
            ?: if (account.familyId.isNotBlank()) account.familyId.take(40) else ""
        val payload = mapOf(
            "userId" to uid,
            "zyroId" to stableZyroId,
            "displayName" to account.displayName.take(40).ifBlank { "ZYRO Member" },
            "styledNameStyle" to account.styledNameStyle.take(24),
            "bio" to account.bio.take(240),
            "avatarEmoji" to account.avatarEmoji.take(16),
            "gender" to account.gender.take(20),
            "country" to account.country.take(40),
            "customDpUri" to account.customDpUri.take(65536),
            "chancePoints" to account.chancePoints.coerceAtLeast(0L),
            "vipExpiresAtMs" to if (account.vipActive) account.vipExpiresAtMs else 0L,
            "vipLevel" to account.vipLevel.coerceIn(1L, 10L),
            "idBadge" to badge.name,
            "onlineVisible" to !account.invisibleMode,
            "activeRoomId" to if (account.invisibleMode) "" else activeRoomId.take(128),
            "cpPartnerName" to if (account.cpPartnerZyroId.isNotBlank()) "Partner (${account.cpPartnerZyroId})" else "",
            "cpRingName" to if (account.cpPartnerZyroId.isNotBlank()) "Starlight Band" else "",
            "familyName" to resolvedFamily,
            "equippedFrameId" to account.equippedFrameId.take(64),
            "visibility" to "PUBLIC",
            "updatedAt" to FieldValue.serverTimestamp()
        )
        runCatching { pubRef.set(payload).await() }
            .onFailure {
                // Backward-compatible fallback if remote firestore.rules doesn't allow equippedFrameId yet
                pubRef.set(payload - "equippedFrameId").await()
            }
    }

    suspend fun ensurePublicProfileSynced(account: UserAccount): Result<Unit> {
        return try {
            syncPublicProfile(account)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePrivacySettings(
        account: UserAccount,
        hideLocation: Boolean,
        invisibleMode: Boolean
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "hideLocation" to hideLocation,
                    "invisibleMode" to invisibleMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncPublicProfile(account.copy(hideLocation = hideLocation, invisibleMode = invisibleMode))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyReward(account: UserAccount): Result<Long> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val today = todayKey()
            if (account.lastDailyClaimDay == today) {
                return Result.failure(IllegalStateException("Today's login reward is already claimed."))
            }
            // Weekly reset: if last claim was in a previous week, start fresh from Day 1
            val currentWeek = currentWeekKey()
            val lastClaimWeek = runCatching {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(account.lastDailyClaimDay)
                if (parsed != null) SimpleDateFormat("yyyy-'W'ww", Locale.US).format(parsed) else ""
            }.getOrDefault("")
            val nextStreak = if (lastClaimWeek != currentWeek) 1L else ((account.loginStreak % 7L) + 1L)
            val rewardCoins = ZyroCatalog.dailyStreakRewards[(nextStreak - 1).toInt().coerceIn(0, 6)]
            val newGold = account.goldCoins + rewardCoins

            // Coins only — NO Activeness and NO extra Charm from Daily Login
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to newGold,
                    "loginStreak" to nextStreak,
                    "lastDailyClaimDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = rewardCoins,
                sourceType = "DAILY_REWARD",
                reason = "Day $nextStreak weekly login bonus (+$rewardCoins Gold only)"
            )
            Result.success(rewardCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun currentWeekKey(): String =
        SimpleDateFormat("yyyy-'W'ww", Locale.US).format(Date())

    suspend fun claimWeeklyBonus(account: UserAccount, bonus: ZyroCatalog.WeeklyBonusSpec): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val weekKey = "${currentWeekKey()}_${bonus.id}"
            if (account.lastWeeklyClaimWeek == weekKey) {
                return Result.failure(IllegalStateException("Already claimed ${bonus.title} this week!"))
            }
            val newGold = account.goldCoins + bonus.goldReward
            val updatedBag = ZyroCatalog.addBackpackItem(account.backpackEntries, "gift_free_200", bonus.freeGiftCount)
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to newGold,
                    "backpackEntries" to updatedBag,
                    "lastWeeklyClaimWeek" to weekKey,
                    "chancePoints" to account.chancePoints + 150L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = bonus.goldReward,
                sourceType = "WEEKLY_BONUS",
                reason = "${bonus.title}: +${bonus.goldReward} G & ${bonus.freeGiftCount}× Free 200G Gift"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeQuickTask(account: UserAccount, taskTitle: String, rewardCoins: Long): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to account.goldCoins + rewardCoins,
                    "chancePoints" to account.chancePoints + 25L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordLedger(uid, account.zyroId, rewardCoins, "DAILY_REWARD", "Task: $taskTitle")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimEventMilestone(
        account: UserAccount,
        milestoneId: String,
        title: String,
        bonusGold: Long
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            var updatedBag = account.backpackEntries
            var updatedFreeGifts = account.freeGiftEntries
            when (milestoneId) {
                "zw_1500" -> {
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "gift_free_200", 1)
                    updatedFreeGifts = ZyroCatalog.addBackpackItem(updatedFreeGifts, "fg_rose_5", 2)
                }
                "zw_3000" -> {
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "zw_entry_aurora", 1)
                }
                "zw_8000" -> {
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "zw_bg_palace", 1)
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "gift_free_200", 2)
                }
                "zw_18000" -> {
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "zw_kettle_gift", 1)
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "zw_card_500", 1)
                }
                "zw_35000" -> {
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "zw_entry_yacht", 1)
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "zw_frame_sapphire", 1)
                }
                "zw_75000" -> {
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "zw_badge_world", 1)
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "zw_card_500", 3)
                }
                else -> {
                    updatedBag = ZyroCatalog.addBackpackItem(updatedBag, "gift_free_200", 1)
                }
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to account.goldCoins + bonusGold,
                    "backpackEntries" to updatedBag,
                    "freeGiftEntries" to updatedFreeGifts,
                    "chancePoints" to account.chancePoints + 50L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordLedger(uid, account.zyroId, bonusGold, "EVENT_REWARD", "Zyro of the World: $title")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun linkCpPartner(account: UserAccount, partnerZyroId: String, ring: RingSpec): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val cleaned = partnerZyroId.trim().uppercase(Locale.US).take(24)
            if (cleaned.length < 3) return Result.failure(IllegalArgumentException("Enter a valid ZYRO ID."))
            if (account.goldCoins < ring.goldPrice) {
                return Result.failure(IllegalStateException("Need ${ring.goldPrice} Gold for ${ring.name}."))
            }
            val updatedGold = account.goldCoins - ring.goldPrice
            val chanceGain = (ring.goldPrice / 5L) // 5,000 Gold = 1,000 Chance ratio
            val updated = account.copy(
                goldCoins = updatedGold,
                chancePoints = account.chancePoints + chanceGain,
                cpPartnerZyroId = cleaned
            )
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to updatedGold,
                    "chancePoints" to updated.chancePoints,
                    "cpPartnerZyroId" to cleaned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncPublicProfile(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unlinkCpPartner(account: UserAccount): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val updated = account.copy(cpPartnerZyroId = "")
            db.collection("users").document(uid).update(
                mapOf("cpPartnerZyroId" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            syncPublicProfile(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Rooms ---

    fun observeRooms(uid: String): Flow<List<RoomDoc>> = flow {
        val path = "rooms"
        emitAll(
            db.collection("rooms")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.activeCount }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun createRoom(
        account: UserAccount,
        title: String,
        announcement: String,
        category: String,
        permanentAdvanced: Boolean
    ): Result<RoomDoc> {
        val path = "rooms"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(60)
            if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Room title is required."))
            if (permanentAdvanced) {
                // Must include visibility == 'PUBLIC' to satisfy firestore.rules allow list rule
                // ("rules are not filters"). Filter ownerUid/permanent client-side to avoid needing
                // a composite index.
                val existingAdv = db.collection("rooms")
                    .whereEqualTo("visibility", "PUBLIC")
                    .get()
                    .await()
                val alreadyOwnsAdvanced = existingAdv.documents.any { doc ->
                    doc.getString("ownerUid") == uid && doc.getBoolean("permanent") == true
                }
                if (alreadyOwnsAdvanced) {
                    return Result.failure(IllegalStateException("You already own a Permanent Advanced Room."))
                }
            }

            val ref = db.collection("rooms").document()
            val bgStyle = when (category) {
                "GAME" -> "GAMING"
                "ACTION" -> "ACTION"
                else -> "SUNSET"
            }
            val payload = mapOf(
                "ownerUid" to uid,
                "ownerZyroId" to account.zyroId.take(24),
                "ownerName" to account.displayName.take(40),
                "ownerDpUri" to account.customDpUri.take(65536),
                "ownerPresent" to true,
                "title" to cleanTitle,
                "announcement" to announcement.trim().take(240).ifBlank { "Welcome! Respect everyone and enjoy ZYRO." },
                "category" to category,
                "permanent" to permanentAdvanced,
                "level" to 1L,
                "points" to 0L,
                "partnerSeatEnabled" to false, // OFF by default until enabled in Room Settings
                "guestSeatsEnabled" to false, // OFF by default until enabled in Room Settings (Advanced Lv.6+)
                "highQualityAudio" to permanentAdvanced,
                "chatRestricted" to false,
                "redPacketsDisabled" to false,
                "bgStyle" to bgStyle,
                "roomDpEmoji" to "🎙️",
                "roomDpUri" to "",
                "memberUids" to listOf(uid),
                "blockedUids" to emptyList<String>(),
                "kickedEntries" to emptyList<String>(),
                "memberPointsEntries" to listOf("$uid:${account.displayName.take(18)}:0"),
                "roomContributions" to emptyList<String>(),
                "doublePointsUntilMs" to 0L,
                "roomAdminUids" to emptyList<String>(),
                "roomCoLeaderUids" to emptyList<String>(),
                "lockedSeatIndices" to emptyList<Long>(),
                "mutedSeatIndices" to emptyList<Long>(),
                "seatOccupantEntries" to emptyList<String>(),
                "pkActive" to false,
                "pkEndMs" to 0L,
                "pkRedScore" to 0L,
                "pkBlueScore" to 0L,
                "pkRedLabel" to "Red Team",
                "pkBlueLabel" to "Blue Team",
                "musicTitle" to "Lo-Fi Starlight",
                "musicStreamUrl" to "",
                "musicPlaying" to false,
                "selectedGame" to "Ludo",
                "gameMode" to "FREE",
                "activeCount" to 1L,
                "followersCount" to 1L,
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (permanentAdvanced) {
                val userRef = db.collection("users").document(uid)
                db.runTransaction { tx ->
                    val snap = tx.get(userRef)
                    val liveGold = (snap.get("goldCoins") as? Number)?.toLong() ?: account.goldCoins
                    if (liveGold < ZyroCatalog.ADVANCED_ROOM_COST) {
                        throw IllegalStateException(
                            "Insufficient Coins! Need ${"%,d".format(ZyroCatalog.ADVANCED_ROOM_COST)} Gold (Balance: ${"%,d".format(liveGold)} Gold)."
                        )
                    }
                    tx.set(ref, payload)
                    tx.update(
                        userRef,
                        mapOf(
                            "goldCoins" to (liveGold - ZyroCatalog.ADVANCED_ROOM_COST),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
                runCatching {
                    recordLedger(
                        uid,
                        account.zyroId,
                        -ZyroCatalog.ADVANCED_ROOM_COST,
                        "ROOM_CREATION",
                        "Created one-time Advanced Room: $cleanTitle"
                    )
                }
            } else {
                ref.set(payload).await()
            }

            val created = ref.get().await().toObject(RoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: RoomDoc(id = ref.id, ownerUid = uid, title = cleanTitle, category = category, permanent = permanentAdvanced)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomSettings(
        roomId: String,
        title: String,
        announcement: String,
        partnerSeatEnabled: Boolean,
        guestSeatsEnabled: Boolean = false,
        highQualityAudio: Boolean,
        chatRestricted: Boolean,
        redPacketsDisabled: Boolean,
        bgStyle: String,
        roomDpEmoji: String = "🎙️",
        roomDpUri: String = "",
        currentRoomLevel: Int = 10,
        prevPartnerSeat: Boolean = partnerSeatEnabled,
        prevGuestSeats: Boolean = guestSeatsEnabled,
        actorName: String = "Owner"
    ): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            val uid = requireUserId()
            val reqLvl = ZyroCatalog.requiredLevelForBg(bgStyle)
            if (currentRoomLevel < reqLvl) {
                return Result.failure(IllegalStateException("🔒 This background unlocks at Room Level $reqLvl!"))
            }
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "title" to title.trim().take(60).ifBlank { "ZYRO Room" },
                    "announcement" to announcement.trim().take(240),
                    "partnerSeatEnabled" to partnerSeatEnabled,
                    "guestSeatsEnabled" to guestSeatsEnabled,
                    "highQualityAudio" to highQualityAudio,
                    "chatRestricted" to chatRestricted,
                    "redPacketsDisabled" to redPacketsDisabled,
                    "bgStyle" to bgStyle.take(32),
                    "roomDpEmoji" to roomDpEmoji.take(16).ifBlank { "🎙️" },
                    "roomDpUri" to roomDpUri.take(65536),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (prevPartnerSeat != partnerSeatEnabled) {
                sendRoomMessage(
                    roomId = roomId,
                    senderName = "system",
                    text = if (partnerSeatEnabled) "$actorName enabled Partner Seat" else "$actorName disabled Partner Seat",
                    kind = "SYSTEM"
                )
            }
            if (prevGuestSeats != guestSeatsEnabled) {
                val count = ZyroCatalog.extraGuestSeatsForLevel(currentRoomLevel)
                val suffix = if (guestSeatsEnabled && count > 0) " ($count seats)" else ""
                sendRoomMessage(
                    roomId = roomId,
                    senderName = "system",
                    text = if (guestSeatsEnabled) "$actorName enabled Guest Seats$suffix" else "$actorName disabled Guest Seats",
                    kind = "SYSTEM"
                )
            }
            addRoomAuditLog(roomId, uid, "SETTINGS_UPDATE", "Updated room settings, DP & background ($bgStyle)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setRoomPassword(roomId: String, enabled: Boolean, pin: String, actorName: String = "Owner"): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            val uid = requireUserId()
            val cleanPin = if (enabled) pin.filter { it.isDigit() }.take(4) else ""
            if (enabled && cleanPin.length != 4) {
                return Result.failure(IllegalArgumentException("Password must be 4 digits."))
            }
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "passwordEnabled" to enabled,
                    "passwordPin" to cleanPin,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendRoomMessage(
                roomId = roomId,
                senderName = "system",
                text = if (enabled) "$actorName set password" else "$actorName canceled the password",
                kind = "SYSTEM"
            )
            addRoomAuditLog(roomId, uid, "PASSWORD", if (enabled) "$actorName set 4-digit room password" else "$actorName canceled room password")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleRoomFollowJoin(account: UserAccount, room: RoomDoc): Result<Boolean> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val already = uid in room.memberUids
            val newMembers = if (already) room.memberUids - uid else (room.memberUids + uid).distinct()
            val newPoints = room.memberPointsEntries.toMutableList()
            if (!already && newPoints.none { it.startsWith("$uid:") }) {
                newPoints.add("$uid:${account.displayName.replace(":", "").take(18)}:10")
            } else if (already) {
                newPoints.removeAll { it.startsWith("$uid:") }
            }
            val nextFollowers = if (already) (room.followersCount - 1L).coerceAtLeast(0L) else room.followersCount + 1L
            val updates = mutableMapOf<String, Any>(
                "memberUids" to newMembers,
                "memberPointsEntries" to newPoints,
                "followersCount" to nextFollowers,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // Part 4 #17: Do NOT silently strip Room Admin role when a user toggles follow!
            db.collection("rooms").document(room.id).update(updates).await()
            if (!already) {
                sendRoomMessage(room.id, "system", "${account.displayName} followed & joined as a Room Member (Lv.1)!", "SYSTEM")
                addRoomAuditLog(room.id, uid, "MEMBER_JOIN", "${account.displayName} followed & joined room")
            }
            Result.success(!already)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun kickOrBlockRoomMember(
        room: RoomDoc,
        targetId: String,
        targetName: String,
        permanentBlock: Boolean,
        actorName: String
    ): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val cleanTarget = targetId.trim().take(64).ifBlank { targetName.take(32) }
            // STRICT RULE: Nobody can kick or block the Room Owner or the global App Owner!
            if (cleanTarget == room.ownerUid ||
                (room.ownerZyroId.isNotBlank() && cleanTarget.equals(room.ownerZyroId, ignoreCase = true))
            ) {
                return Result.failure(IllegalStateException("Room Owner cannot be kicked or blocked."))
            }
            val ownerCfg = fetchAppOwnerConfigCached()
            if (RoomOwnerImmunity.isAppOwner(cleanTarget, cleanTarget, ownerCfg)) {
                return Result.failure(IllegalStateException(RoomOwnerImmunity.BLOCKED_MESSAGE))
            }
            val expiresAt = System.currentTimeMillis() + 10L * 60L * 1000L // 10 minutes
            val newBlocked = if (permanentBlock) (room.blockedUids + cleanTarget).distinct() else room.blockedUids
            val newKicked = (room.kickedEntries.filterNot { it.startsWith("$cleanTarget:") } + "$cleanTarget:$expiresAt").takeLast(200)
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "blockedUids" to newBlocked,
                    "kickedEntries" to newKicked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val action = if (permanentBlock) "KICK_AND_BLOCK" else "KICK_10MIN"
            val detail = if (permanentBlock)
                "$actorName kicked & permanently blocked $targetName ($cleanTarget)"
            else
                "$actorName kicked $targetName ($cleanTarget) for 10 minutes"
            addRoomAuditLog(room.id, uid, action, detail)
            sendRoomMessage(room.id, "system", detail, "SYSTEM")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unblockRoomMember(room: RoomDoc, targetId: String, actorName: String): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val newBlocked = room.blockedUids - targetId
            val newKicked = room.kickedEntries.filterNot { it.startsWith("$targetId:") }
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "blockedUids" to newBlocked,
                    "kickedEntries" to newKicked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addRoomAuditLog(room.id, uid, "UNBLOCK", "$actorName removed $targetId from block list")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSeatLock(room: RoomDoc, seatIndex: Int, actorName: String): Result<Boolean> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val idx = seatIndex.toLong()
            val currentlyLocked = idx in room.lockedSeatIndices
            val next = if (currentlyLocked) room.lockedSeatIndices - idx else (room.lockedSeatIndices + idx).distinct()
            db.collection("rooms").document(room.id).update(
                mapOf("lockedSeatIndices" to next, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            val label = if (currentlyLocked) "unlocked" else "locked"
            addRoomAuditLog(room.id, uid, "SEAT_${label.uppercase()}", "$actorName $label Seat #$seatIndex")
            sendRoomMessage(room.id, "system", "$actorName $label Seat #$seatIndex", "SYSTEM")
            Result.success(!currentlyLocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSeatMute(room: RoomDoc, seatIndex: Int, actorName: String): Result<Boolean> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val idx = seatIndex.toLong()
            val occupant = ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)[seatIndex]
            if (occupant != null) {
                val ownerCfg = fetchAppOwnerConfigCached()
                if (RoomOwnerImmunity.isAppOwner(occupant.uid, "", ownerCfg)) {
                    return Result.failure(IllegalStateException(RoomOwnerImmunity.BLOCKED_MESSAGE))
                }
                if (occupant.uid == room.ownerUid && uid != room.ownerUid && !RoomOwnerImmunity.isAppOwner(uid, "", ownerCfg)) {
                    return Result.failure(IllegalStateException("Room Owner mic cannot be muted."))
                }
            }
            val currentlyMuted = idx in room.mutedSeatIndices
            val next = if (currentlyMuted) room.mutedSeatIndices - idx else (room.mutedSeatIndices + idx).distinct()
            db.collection("rooms").document(room.id).update(
                mapOf("mutedSeatIndices" to next, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            val label = if (currentlyMuted) "unmuted" else "muted"
            addRoomAuditLog(room.id, uid, "SEAT_${label.uppercase()}", "$actorName $label Seat #$seatIndex")
            sendRoomMessage(room.id, "system", "$actorName $label Seat #$seatIndex mic", "SYSTEM")
            Result.success(!currentlyMuted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sitOnSeat(account: UserAccount, room: RoomDoc, seatIndex: Int): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            // STRICT RULE: Owner stays on Seat 0 throne and cannot move seats!
            if (uid == room.ownerUid) {
                return Result.failure(IllegalStateException("Room Owner cannot change their throne seat."))
            }
            val isNormalRoom = room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)
            val isActionOrVideo = room.category.equals("ACTION", ignoreCase = true) ||
                room.category.equals("VIDEO", ignoreCase = true)
            if (isNormalRoom && seatIndex >= 10) {
                if (!room.permanent || !room.guestSeatsEnabled) {
                    return Result.failure(IllegalStateException("Guest Seat #$seatIndex is disabled. Turn on Guest Seats in Room Settings!"))
                }
                val reqSeatLvl = ZyroCatalog.requiredLevelForSeat(seatIndex)
                if (room.level.toInt() < reqSeatLvl) {
                    return Result.failure(IllegalStateException("Guest Seat #$seatIndex unlocks at Room Level $reqSeatLvl!"))
                }
            } else if (!isActionOrVideo) {
                val reqSeatLvl = ZyroCatalog.requiredLevelForSeat(seatIndex)
                if (room.level.toInt() < reqSeatLvl) {
                    return Result.failure(IllegalStateException("Seat #$seatIndex unlocks at Room Level $reqSeatLvl!"))
                }
            }
            if (seatIndex.toLong() in room.lockedSeatIndices && !ZyroCatalog.isRoomModerator(room, uid)) {
                return Result.failure(IllegalStateException("Seat #$seatIndex is locked by Room Owner/Co-Leader/Admin."))
            }
            val map = ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)
                .filterValues { it.uid != uid } // Leave previous seat first
                .toMutableMap()
            map[seatIndex] = SeatOccupant(
                seatIndex = seatIndex,
                uid = uid,
                name = account.displayName.take(18).ifBlank { "Guest" },
                avatarEmoji = account.avatarEmoji,
                charmPoints = account.chancePoints,
                isVip = ZyroCatalog.isUserVipActive(account),
                customDpUri = account.customDpUri
            )
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "seatOccupantEntries" to ZyroCatalog.encodeSeatOccupants(map),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addRoomAuditLog(room.id, uid, "SEAT_UP", "${account.displayName} sat on Seat #$seatIndex")
            sendRoomMessage(room.id, "system", "${account.displayName} took Seat #$seatIndex", "SYSTEM")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFromSeat(room: RoomDoc, seatIndex: Int, actorName: String, reason: String = "left seat"): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val map = ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries).toMutableMap()
            val existingOcc = map[seatIndex]
            if (existingOcc != null) {
                val ownerCfg = fetchAppOwnerConfigCached()
                if (RoomOwnerImmunity.isAppOwner(existingOcc.uid, "", ownerCfg) && uid != existingOcc.uid) {
                    return Result.failure(IllegalStateException(RoomOwnerImmunity.BLOCKED_MESSAGE))
                }
                if (existingOcc.uid == room.ownerUid && uid != room.ownerUid && !RoomOwnerImmunity.isAppOwner(uid, "", ownerCfg)) {
                    return Result.failure(IllegalStateException("Room Owner cannot be removed from their throne."))
                }
            }
            val removed = map.remove(seatIndex)
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "seatOccupantEntries" to ZyroCatalog.encodeSeatOccupants(map),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val who = removed?.name ?: "Seat #$seatIndex"
            addRoomAuditLog(room.id, uid, "SEAT_STAND_UP", "$actorName moved $who off Seat #$seatIndex ($reason)")
            sendRoomMessage(room.id, "system", "$actorName moved $who off Seat #$seatIndex", "SYSTEM")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun batchSeatControl(room: RoomDoc, action: String, actorName: String): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val allIndices = (1L..15L).toList()
            val updates: Map<String, Any> = when (action) {
                "MUTE_ALL" -> mapOf("mutedSeatIndices" to allIndices, "updatedAt" to FieldValue.serverTimestamp())
                "UNMUTE_ALL" -> mapOf("mutedSeatIndices" to emptyList<Long>(), "updatedAt" to FieldValue.serverTimestamp())
                "LOCK_ALL" -> mapOf("lockedSeatIndices" to allIndices, "updatedAt" to FieldValue.serverTimestamp())
                else -> mapOf("lockedSeatIndices" to emptyList<Long>(), "updatedAt" to FieldValue.serverTimestamp())
            }
            db.collection("rooms").document(room.id).update(updates).await()
            val label = when (action) {
                "MUTE_ALL" -> "muted all guest seats"
                "UNMUTE_ALL" -> "unmuted all seats"
                "LOCK_ALL" -> "locked all guest seats"
                else -> "unlocked all seats"
            }
            addRoomAuditLog(room.id, uid, action, "$actorName $label")
            sendRoomMessage(room.id, "system", "$actorName $label", "SYSTEM")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleRoomAdmin(room: RoomDoc, targetUid: String, targetName: String, actorName: String): Result<Boolean> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val ownerCfg = fetchAppOwnerConfigCached()
            val isGlobalOwner = RoomOwnerImmunity.isAppOwner(uid, "", ownerCfg)
            if (!ZyroCatalog.isRoomOwnerOrCoLeader(room, uid) && !isGlobalOwner) {
                return Result.failure(IllegalStateException("Only the Room Owner or Co-Leader can manage Room Admins."))
            }
            if (targetUid == room.ownerUid) {
                return Result.failure(IllegalStateException("Room Owner cannot be changed."))
            }
            if (targetUid in room.roomCoLeaderUids && uid != room.ownerUid && !isGlobalOwner) {
                return Result.failure(IllegalStateException("Only the Room Owner can modify Co-Leaders."))
            }
            val docRef = db.collection("rooms").document(room.id)
            val promoted = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val liveAdmins = (snap.get("roomAdminUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val liveMembers = (snap.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val liveLevel = (snap.getLong("level") ?: room.level).toInt().coerceAtLeast(1)
                val already = targetUid in liveAdmins
                val maxSlots = ZyroCatalog.adminSlotsForLevel(liveLevel)
                if (!already && liveAdmins.size >= maxSlots) {
                    throw IllegalStateException("Room Lv.$liveLevel allows max $maxSlots Admins. Level up to unlock more!")
                }
                val nextAdmins = if (already) liveAdmins - targetUid else (liveAdmins + targetUid).distinct()
                val updates = mutableMapOf<String, Any>(
                    "roomAdminUids" to nextAdmins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                // Auto-ensure promoted user is in memberUids so admin role never gets rejected or lost!
                if (!already && targetUid !in liveMembers) {
                    updates["memberUids"] = (liveMembers + targetUid).distinct()
                }
                tx.update(docRef, updates)
                !already
            }.await()
            val verb = if (promoted) "promoted to Room Admin" else "removed Admin"
            addRoomAuditLog(room.id, uid, if (promoted) "ADMIN_ADD" else "ADMIN_REMOVE", "$actorName $verb: $targetName")
            sendRoomMessage(room.id, "system", "$actorName $verb: $targetName", "SYSTEM")
            Result.success(promoted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleRoomCoLeader(room: RoomDoc, targetUid: String, targetName: String, actorName: String): Result<Boolean> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            if (uid != room.ownerUid) {
                return Result.failure(IllegalStateException("Only the Room Owner can promote or remove Co-Leaders."))
            }
            if (targetUid == room.ownerUid) {
                return Result.failure(IllegalStateException("Room Owner already owns this room."))
            }
            val already = targetUid in room.roomCoLeaderUids
            if (!already && targetUid !in room.memberUids) {
                return Result.failure(IllegalStateException("Only joined Room Members can be promoted to Co-Leader."))
            }
            val maxSlots = ZyroCatalog.coLeaderSlotsForLevel(room.level.toInt())
            if (!already && maxSlots == 0) {
                return Result.failure(IllegalStateException("Co-Leader unlocks at Room Level 5! (Lv.5 = 1, Lv.6 = 2)"))
            }
            if (!already && room.roomCoLeaderUids.size >= maxSlots) {
                return Result.failure(IllegalStateException("Room Lv.${room.level} allows max $maxSlots Co-Leader(s). Level up to unlock more!"))
            }
            val nextCoLeaders = if (already) room.roomCoLeaderUids - targetUid else (room.roomCoLeaderUids + targetUid).distinct()
            val updates = mutableMapOf<String, Any>(
                "roomCoLeaderUids" to nextCoLeaders,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // Keep role badges clean: promoting to Co-Leader upgrades from Admin list.
            if (!already && targetUid in room.roomAdminUids) {
                updates["roomAdminUids"] = room.roomAdminUids - targetUid
            }
            db.collection("rooms").document(room.id).update(updates).await()
            val verb = if (already) "removed Co-Leader" else "promoted to Co-Leader"
            addRoomAuditLog(room.id, uid, if (already) "CO_LEADER_REMOVE" else "CO_LEADER_ADD", "$actorName $verb: $targetName")
            sendRoomMessage(room.id, "system", "$actorName $verb: $targetName", "SYSTEM")
            Result.success(!already)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun activateDoublePointsCard(account: UserAccount, room: RoomDoc): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val bag = ZyroCatalog.parseBackpack(account.backpackEntries)
            if ((bag["card_2x_1h"] ?: 0) <= 0) {
                return Result.failure(IllegalStateException("No 2× Points Redeem Card in your Backpack."))
            }
            val until = System.currentTimeMillis() + 60L * 60L * 1000L // 1 hour
            val updatedBag = ZyroCatalog.addBackpackItem(account.backpackEntries, "card_2x_1h", -1)
            db.collection("users").document(uid).update(
                mapOf(
                    "backpackEntries" to updatedBag,
                    "doublePointsUntilMs" to until,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "doublePointsUntilMs" to until,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendRoomMessage(room.id, "system", "⚡ ${account.displayName} activated a 1-Hour DOUBLE Points Redeem Card!", "SYSTEM")
            addRoomAuditLog(room.id, uid, "REDEEM_2X_CARD", "${account.displayName} activated 1-hour 2× room points")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun useBackpackRedPacket(
        account: UserAccount,
        room: RoomDoc,
        itemId: String,
        timerSeconds: Int = 60
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            if (room.redPacketsDisabled) {
                return Result.failure(IllegalStateException("Red Packets are disabled in this room."))
            }
            val def = ZyroCatalog.backpackCatalog[itemId]
                ?: return Result.failure(IllegalArgumentException("Unknown backpack item."))
            val amount = def.valueLong.coerceAtLeast(600L)
            val isGlobal = ZyroCatalog.isGlobalRedPacket(amount)
            val nowMs = System.currentTimeMillis()
            val safeTimerSec = timerSeconds.coerceIn(10, 600)
            val dropAtMs = if (isGlobal) nowMs + (safeTimerSec * 1000L) else nowMs
            val rainEndMs = dropAtMs + ZyroCatalog.RED_PACKET_RAIN_DURATION_MS
            val expiresAtMs = rainEndMs + ZyroCatalog.RED_PACKET_EXPIRY_GRACE_MS
            val packetId = "rp_${nowMs}_${uid.take(6)}"
            val initialShares = ZyroCatalog.activeMemberUids(room).size.coerceAtLeast(if (isGlobal) 6 else 1)

            val userRef = db.collection("users").document(uid)
            val roomRef = db.collection("rooms").document(room.id)
            val eventRef = roomRef.collection("redPacketEvents").document(packetId)
            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val liveBagEntries = (userSnap.get("backpackEntries") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?: account.backpackEntries
                val bag = ZyroCatalog.parseBackpack(liveBagEntries)
                if ((bag[itemId] ?: 0) <= 0) {
                    throw IllegalStateException("Red Packet not found in Backpack.")
                }
                val updatedBag = ZyroCatalog.addBackpackItem(liveBagEntries, itemId, -1)
                tx.update(
                    userRef,
                    mapOf("backpackEntries" to updatedBag, "updatedAt" to FieldValue.serverTimestamp())
                )
                tx.set(
                    eventRef,
                    mapOf(
                        "roomId" to room.id,
                        "senderUid" to uid,
                        "senderName" to account.displayName.take(36),
                        "senderAvatar" to account.avatarEmoji.ifBlank { "🧧" },
                        "totalAmount" to amount,
                        "remainingAmount" to amount,
                        "totalShares" to initialShares,
                        "remainingShares" to initialShares,
                        "status" to if (isGlobal) "COUNTDOWN" else "RAINING",
                        "isGlobal" to isGlobal,
                        "startAtMs" to nowMs,
                        "dropAtMs" to dropAtMs,
                        "rainEndMs" to rainEndMs,
                        "expiresAtMs" to expiresAtMs,
                        "unclaimedExpiredGold" to 0L,
                        "participantUids" to listOf(uid),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    roomRef,
                    mapOf(
                        "activeRedPacketId" to packetId,
                        "activeRedPacketSenderName" to account.displayName.take(36),
                        "activeRedPacketAmount" to amount,
                        "activeRedPacketShares" to initialShares,
                        "activeRedPacketStartMs" to nowMs,
                        "activeRedPacketDropAtMs" to dropAtMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            if (room.permanent && ZyroCatalog.isRedPacketEligibleForRoomExp(amount, room.passwordEnabled)) {
                runCatching {
                    awardRoomGiftOrRedPacketExp(room.id, account, amount, "rp_$packetId")
                }
            }

            runCatching {
                val roomText = if (isGlobal) {
                    "🧧 RED PACKET ALERT! ${account.displayName} has started a %,d Gold Red Packet! ⏳ %d seconds remaining. Join now!".format(amount, safeTimerSec)
                } else {
                    "🧧 ${account.displayName} dropped a %,d Gold Instant Red Packet Rain!".format(amount)
                }
                sendRoomMessage(
                    roomId = room.id,
                    senderName = account.displayName,
                    text = roomText,
                    kind = "GIFT"
                )
            }
            runCatching {
                addRoomAuditLog(room.id, uid, "BACKPACK_RED_PACKET", "${account.displayName} dropped ${def.name} from Backpack")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun useBackpackFreeGift(account: UserAccount, room: RoomDoc, recipientName: String): Result<GiftAnimationEvent> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val bag = ZyroCatalog.parseBackpack(account.backpackEntries)
            if ((bag["gift_free_200"] ?: 0) <= 0) {
                return Result.failure(IllegalStateException("No Free 200G Gifts left in your Backpack."))
            }
            val updatedBag = ZyroCatalog.addBackpackItem(account.backpackEntries, "gift_free_200", -1)
            val boostMult = if (System.currentTimeMillis() < room.doublePointsUntilMs) 2L else 1L
            val addedPts = 200L * ZyroCatalog.GIFT_POINT_MULTIPLIER * boostMult
            val newPts = room.points + addedPts
            db.collection("users").document(uid).update(
                mapOf(
                    "backpackEntries" to updatedBag,
                    "chancePoints" to account.chancePoints + 40L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "points" to newPts,
                    "level" to ZyroCatalog.levelForPoints(newPts).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val gift = ZyroCatalog.gifts.firstOrNull { it.id == "free_gift_200" }
                ?: GiftCatalogItem("free_gift_200", "Spark Star", "🌟", 200L, GiftTier.LUXURY)
            sendRoomMessage(
                roomId = room.id,
                senderName = account.displayName,
                text = "sent FREE Backpack ${gift.emoji} ${gift.name} (200 G value) to $recipientName (+$addedPts Room pts)",
                kind = "GIFT"
            )
            Result.success(
                GiftAnimationEvent(
                    id = System.currentTimeMillis(),
                    senderName = account.displayName,
                    recipientName = recipientName,
                    gift = gift,
                    comboCount = 1,
                    rebateCoins = 0L,
                    roomPointsAdded = addedPts
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomMediaState(
        roomId: String,
        musicPlaying: Boolean? = null,
        musicTitle: String? = null,
        musicStreamUrl: String? = null,
        selectedGame: String? = null,
        gameMode: String? = null
    ): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (musicPlaying != null) updates["musicPlaying"] = musicPlaying
            if (musicTitle != null) updates["musicTitle"] = musicTitle.take(80)
            if (musicStreamUrl != null) updates["musicStreamUrl"] = musicStreamUrl.trim().take(300)
            if (selectedGame != null) updates["selectedGame"] = selectedGame.take(40)
            if (gameMode != null) updates["gameMode"] = gameMode.take(32)
            db.collection("rooms").document(roomId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun switchRoomCategory(
        roomId: String,
        newCategory: String,
        actorName: String
    ): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            val uid = requireUserId()
            val normalized = when (newCategory.uppercase(Locale.US)) {
                "VIDEO" -> "VIDEO"
                "GAME" -> "GAME"
                "ACTION" -> "ACTION"
                else -> "VOICE"
            }
            val bgStyle = when (normalized) {
                "GAME" -> "GAMING"
                "ACTION" -> "ACTION"
                else -> "ROYAL"
            }
            val label = when (normalized) {
                "VIDEO" -> "Video"
                "GAME" -> "Game"
                "ACTION" -> "Action / Auction"
                else -> "Normal (Music)"
            }
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "category" to normalized,
                    "bgStyle" to bgStyle,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendRoomMessage(
                roomId = roomId,
                senderName = "system",
                text = "$actorName changed the mode to $label",
                kind = "SYSTEM"
            )
            addRoomAuditLog(roomId, uid, "MODE_SWITCH", "$actorName switched room mode to $normalized")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendGiftInRoom(
        account: UserAccount,
        room: RoomDoc,
        gift: GiftCatalogItem,
        recipientName: String,
        comboCount: Int = 1,
        pointMultiplier: Long = ZyroCatalog.GIFT_POINT_MULTIPLIER,
        pkTeam: String? = null,
        animationLevel: Int = 1,
        durationMs: Long = 3800L,
        explicitRecipientUid: String = "",
        preAssignedEventId: String = ""
    ): Result<GiftAnimationEvent> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val safeCombo = comboCount.coerceIn(1, 99)
            val seatOccupants = ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)
            val isAllSeats = recipientName.equals("ALL_SEATS", ignoreCase = true)

            data class TargetSpec(val uid: String, val name: String)
            val targetList: List<TargetSpec> = if (isAllSeats) {
                val list = mutableListOf<TargetSpec>()
                if (room.ownerUid.isNotBlank() && room.ownerName.isNotBlank()) {
                    list.add(TargetSpec(room.ownerUid, room.ownerName))
                }
                seatOccupants.values.sortedBy { it.seatIndex }.forEach { occ ->
                    if (list.none { (it.uid.isNotBlank() && it.uid == occ.uid) || it.name.equals(occ.name, ignoreCase = true) }) {
                        list.add(TargetSpec(occ.uid, occ.name))
                    }
                }
                if (list.isEmpty()) {
                    list.add(TargetSpec(room.ownerUid, room.ownerName.ifBlank { "Owner" }))
                }
                list
            } else {
                val resolvedUid = when {
                    explicitRecipientUid.isNotBlank() -> explicitRecipientUid
                    recipientName.equals(room.ownerName, ignoreCase = true) || recipientName.equals("Host", ignoreCase = true) -> room.ownerUid
                    recipientName.equals(account.displayName, ignoreCase = true) -> uid
                    else -> seatOccupants.values.firstOrNull {
                        it.name.trim().equals(recipientName.trim(), ignoreCase = true)
                    }?.uid.orEmpty()
                }
                listOf(TargetSpec(resolvedUid, recipientName.ifBlank { room.ownerName.ifBlank { "Owner" } }))
            }

            val unitBundleCost = gift.coinCost * safeCombo
            val totalCost = unitBundleCost * targetList.size.toLong()
            val boostMult = if (System.currentTimeMillis() < room.doublePointsUntilMs) 2L else 1L
            val addedPoints = totalCost * pointMultiplier.coerceAtLeast(1L) * boostMult
            // Exact Charm Rule: 1 Charm = 5 Gold (1,000 Charm = Star 1)
            val perTargetCharm = (unitBundleCost / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L)
            val charmAdded = perTargetCharm * targetList.size.toLong()
            // Exact VIP Points Rule: 100 Gold spent on PAID gifts = +1 VIP Point
            val vipPtsAdded = totalCost / 100L
            val isVip = ZyroCatalog.isUserVipActive(account)
            val activenessAdded = if (account.familyId.isNotBlank()) (totalCost / ZyroCatalog.ACTIVENESS_GOLD_PER_POINT) else 0L

            // Read owner-configured max return pct (strictly capped <= 95%, always < gift cost!)
            val cfgMaxReturnPct = runCatching {
                db.collection("appConfig").document("owner").get().await().getLong("maxGiftReturnPct")
            }.getOrNull()?.coerceIn(10L, 95L) ?: 85L

            // Per-recipient or per-roll return calculation — strictly 1 ..< cost (never >= gift price!)
            // NOTE: Server Cloud Function POST /api/gifts/send implements the authoritative server-side
            // atomic transaction once deployed.
            var rebateCoins = 0L
            var isJackpot = false
            val breakdownParts = mutableListOf<String>()
            val targetReturns = mutableListOf<Pair<TargetSpec, Long>>()
            if (isAllSeats) {
                targetList.forEach { tgt ->
                    val (retRaw, rareHit) = ZyroCatalog.rollRandomGiftReturn(unitBundleCost, cfgMaxReturnPct)
                    val ret = if (unitBundleCost > 1L) retRaw.coerceIn(0L, unitBundleCost - 1L) else 0L
                    rebateCoins += ret
                    if (rareHit) isJackpot = true
                    targetReturns.add(tgt to ret)
                    val cleanName = tgt.name.replace(Regex("[|=;:,]"), " ").trim().take(10).ifBlank { "User" }
                    breakdownParts.add("$cleanName=${ret}:$perTargetCharm")
                }
            } else if (safeCombo > 1) {
                val perRollCharm = (gift.coinCost / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L)
                for (i in 0 until safeCombo) {
                    val (retRaw, rareHit) = ZyroCatalog.rollRandomGiftReturn(gift.coinCost, cfgMaxReturnPct)
                    val ret = if (gift.coinCost > 1L) retRaw.coerceIn(0L, gift.coinCost - 1L) else 0L
                    rebateCoins += ret
                    if (rareHit) isJackpot = true
                    if (i < 20) {
                        breakdownParts.add("$ret:$perRollCharm")
                    }
                }
                rebateCoins = if (totalCost > 1L) rebateCoins.coerceIn(0L, totalCost - 1L) else 0L
                targetReturns.add(targetList.first() to rebateCoins)
            } else {
                val (retRaw, rareHit) = ZyroCatalog.rollRandomGiftReturn(totalCost, cfgMaxReturnPct)
                rebateCoins = if (totalCost > 1L) retRaw.coerceIn(0L, totalCost - 1L) else 0L
                isJackpot = rareHit
                targetReturns.add(targetList.first() to rebateCoins)
            }
            // Final invariant: total return across ALL rolls/targets can NEVER equal or exceed totalCost
            if (totalCost <= 1L) {
                rebateCoins = 0L
                isJackpot = false
            } else if (rebateCoins >= totalCost) {
                rebateCoins = totalCost - 1L
            }

            // Compute self vs non-self return gold so self-gifts credit sender directly inside tx,
            // while gifts to other users credit Gold Return directly to each receiver's balance!
            val selfReturnGold = targetReturns
                .filter { it.first.uid.isBlank() || it.first.uid == uid }
                .sumOf { it.second }
            val selfCharmAdd = targetReturns
                .filter { it.first.uid.isBlank() || it.first.uid == uid }
                .size.toLong() * perTargetCharm
            val eventId = preAssignedEventId.trim().ifBlank {
                "${uid}_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(8)}"
            }
            val nowGiftMs = System.currentTimeMillis()
            val primaryRecUid = when {
                targetReturns.first().first.uid.isNotBlank() -> targetReturns.first().first.uid
                targetReturns.first().first.name.equals(account.displayName, ignoreCase = true) -> uid
                else -> ""
            }.take(128)
            val userRef = db.collection("users").document(uid)
            val primaryGiftEventRef = db.collection("giftEvents").document(eventId)
            var txAttempt = 0
            var txResult: Triple<Long, Long, Long>? = null
            var lastTxError: Throwable? = null
            while (txAttempt < 4 && txResult == null) {
                try {
                    txResult = db.runTransaction { tx ->
                        // Atomic idempotency check: prevent double-charging on retries or duplicate eventIds.
                        val existingEvent = tx.get(primaryGiftEventRef)
                        val snap = tx.get(userRef)
                        if (existingEvent.exists()) {
                            val curGold = snap.getLong("goldCoins") ?: 0L
                            val curChance = snap.getLong("chancePoints") ?: 0L
                            val curVipLevel = snap.getLong("vipLevel") ?: 1L
                            return@runTransaction Triple(curGold, curChance, curVipLevel)
                        }
                        val liveGold = snap.getLong("goldCoins") ?: 0L
                        if (liveGold < totalCost) {
                            throw IllegalStateException("Insufficient Coins! Need $totalCost G (Balance: $liveGold G)")
                        }
                        val liveChance = snap.getLong("chancePoints") ?: 0L
                        val liveVipPts = snap.getLong("vipPoints") ?: 0L
                        // Deduct totalCost from sender; ONLY add selfReturnGold if sender IS the receiver!
                        val nextGold = liveGold - totalCost + selfReturnGold
                        val nextChance = liveChance + selfCharmAdd
                        val nextVipPts = liveVipPts + vipPtsAdded
                        val nextVipLevel = ZyroCatalog.vipLevelForPoints(nextVipPts).toLong().coerceIn(1L, 11L)
                        tx.update(
                            userRef,
                            mapOf(
                                "goldCoins" to nextGold,
                                "chancePoints" to nextChance,
                                "vipPoints" to nextVipPts,
                                "vipLevel" to nextVipLevel,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        tx.set(
                            primaryGiftEventRef,
                            mapOf(
                                "eventId" to eventId,
                                "roomId" to room.id,
                                "senderUid" to uid,
                                "senderZyroId" to account.zyroId.take(24),
                                "senderName" to account.displayName.take(40),
                                "receiverUid" to primaryRecUid,
                                "receiverName" to targetReturns.first().first.name.take(40),
                                "giftId" to gift.id,
                                "giftName" to gift.name.take(50),
                                "quantity" to safeCombo,
                                "coinCost" to if (isAllSeats) unitBundleCost else totalCost,
                                "charmAdded" to if (isAllSeats) perTargetCharm else charmAdded,
                                "returnGold" to if (isAllSeats) {
                                    targetReturns.first().second.coerceIn(0L, (unitBundleCost - 1L).coerceAtLeast(0L))
                                } else {
                                    targetReturns.first().second.coerceIn(0L, (totalCost - 1L).coerceAtLeast(0L))
                                },
                                "createdAtMs" to nowGiftMs,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                        Triple(nextGold, nextChance, nextVipLevel)
                    }.await()
                } catch (e: Throwable) {
                    lastTxError = e
                    val rawMsg = e.message.orEmpty()
                    val isVersionConflict = rawMsg.contains("FAILED_PRECONDITION", ignoreCase = true) ||
                        rawMsg.contains("ABORTED", ignoreCase = true) ||
                        rawMsg.contains("stored version", ignoreCase = true) ||
                        (e is com.google.firebase.firestore.FirebaseFirestoreException &&
                            (e.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION ||
                                e.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.ABORTED))
                    if (isVersionConflict && txAttempt < 3) {
                        txAttempt += 1
                        kotlinx.coroutines.delay(110L * txAttempt + (0L..80L).random())
                    } else if (isVersionConflict) {
                        throw IllegalStateException("Busy sending rapid gifts — please try again in a moment. Balance restored.")
                    } else {
                        throw e
                    }
                }
            }
            val finalTxResult = txResult
                ?: throw (lastTxError ?: IllegalStateException("Busy sending rapid gifts — please try again in a moment. Balance restored."))

            val newChance = finalTxResult.second
            val newVipLevel = finalTxResult.third
            // Merge Room Contribution entry with distinct Daily / Weekly / Total tracking (UTC)
            val nowContribMs = System.currentTimeMillis()
            val todayKey = ZyroUtcPeriods.dayKey(nowContribMs)
            val thisWeekKey = ZyroUtcPeriods.weekKey(nowContribMs)
            val currentContribs = ZyroCatalog.parseRoomContributions(room.roomContributions).toMutableList()
            val existingIdx = currentContribs.indexOfFirst { it.uid == uid }
            val updatedEntry = if (existingIdx >= 0) {
                val prev = currentContribs[existingIdx]
                val prevDaily = if (prev.dayKey == todayKey) prev.dailyGold else 0L
                val prevWeekly = if (prev.weekKey == thisWeekKey) prev.weeklyGold else 0L
                prev.copy(
                    name = account.displayName.take(22).ifBlank { "Guest" },
                    avatarEmoji = account.avatarEmoji,
                    gender = account.gender,
                    chancePoints = newChance,
                    totalGold = prev.totalGold + totalCost,
                    isVip = isVip,
                    lastUpdatedMs = nowContribMs,
                    customDpUri = account.customDpUri,
                    dailyGold = prevDaily + totalCost,
                    weeklyGold = prevWeekly + totalCost,
                    dayKey = todayKey,
                    weekKey = thisWeekKey
                )
            } else {
                RoomContributionEntry(
                    uid = uid,
                    name = account.displayName.take(22).ifBlank { "Guest" },
                    avatarEmoji = account.avatarEmoji,
                    gender = account.gender,
                    chancePoints = newChance,
                    totalGold = totalCost,
                    isVip = isVip,
                    lastUpdatedMs = nowContribMs,
                    customDpUri = account.customDpUri,
                    dailyGold = totalCost,
                    weeklyGold = totalCost,
                    dayKey = todayKey,
                    weekKey = thisWeekKey
                )
            }
            if (existingIdx >= 0) currentContribs[existingIdx] = updatedEntry else currentContribs.add(updatedEntry)

            val roomUpdates = mutableMapOf<String, Any>(
                "roomContributions" to ZyroCatalog.encodeRoomContributions(currentContribs),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // PK Battle live score update if active, Normal room, LIVE, and scored by Gift Charm
            val isNormalRoomForPk = room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)
            val isPkLiveNow = isNormalRoomForPk &&
                room.pkActive &&
                (room.pkStatus == "LIVE" || room.pkStatus.isBlank()) &&
                room.pkRule != "VOTES" &&
                System.currentTimeMillis() < room.pkEndMs
            if (isPkLiveNow && totalCost > 0L) {
                val charmPerUnit = (gift.coinCost / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L)
                val pkCharmDelta = charmPerUnit * safeCombo.coerceAtLeast(1)
                if (isAllSeats) {
                    val isOneVsOne = room.pkMode == "1V1"
                    var redSeats = 0L
                    var blueSeats = 0L
                    seatOccupants.forEach { (seatIdx, _) ->
                        if (isOneVsOne) {
                            if (seatIdx == 5) redSeats++
                            else if (seatIdx == 8) blueSeats++
                        } else {
                            if (seatIdx in listOf(1, 2, 5, 6)) redSeats++
                            else if (seatIdx in listOf(3, 4, 7, 8)) blueSeats++
                        }
                    }
                    if (redSeats > 0L) roomUpdates["pkRedScore"] = FieldValue.increment(pkCharmDelta * redSeats)
                    if (blueSeats > 0L) roomUpdates["pkBlueScore"] = FieldValue.increment(pkCharmDelta * blueSeats)
                } else {
                    val matchedSeat = seatOccupants.entries.firstOrNull {
                        it.value.name.equals(recipientName, ignoreCase = true) ||
                            it.value.uid.equals(recipientName, ignoreCase = true)
                    }?.key
                    val resolvedTeam = when {
                        room.pkMode == "1V1" && matchedSeat == 8 -> "BLUE"
                        room.pkMode == "1V1" && matchedSeat == 5 -> "RED"
                        room.pkMode != "1V1" && matchedSeat in listOf(3, 4, 7, 8) -> "BLUE"
                        room.pkMode != "1V1" && matchedSeat in listOf(1, 2, 5, 6) -> "RED"
                        !pkTeam.isNullOrBlank() -> pkTeam.uppercase()
                        else -> ""
                    }
                    if (resolvedTeam == "BLUE") {
                        roomUpdates["pkBlueScore"] = FieldValue.increment(pkCharmDelta)
                    } else if (resolvedTeam == "RED") {
                        roomUpdates["pkRedScore"] = FieldValue.increment(pkCharmDelta)
                    }
                }
            }
            runCatching {
                db.collection("rooms").document(room.id).update(roomUpdates).await()
            }
            // Apply official Room Daily EXP rule (10 Gold = 1 EXP, 50K/day gift+RP cap, 55K/day total cap)
            val expAddedToRoom = if (room.permanent && totalCost >= ZyroCatalog.ROOM_EXP_GOLD_RATIO) {
                runCatching {
                    awardRoomGiftOrRedPacketExp(
                        roomId = room.id,
                        account = account,
                        goldAmount = totalCost,
                        txId = "gift_${uid}_${System.currentTimeMillis()}"
                    ).getOrDefault(0L)
                }.getOrDefault(0L)
            } else 0L

            if (activenessAdded > 0L && account.familyId.isNotBlank()) {
                runCatching {
                    db.collection("families").document(account.familyId).update(
                        mapOf(
                            "activityPoints" to FieldValue.increment(activenessAdded),
                            "totalPoints" to FieldValue.increment(activenessAdded),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            if (selfReturnGold > 0L) {
                runCatching {
                    recordLedger(
                        targetUid = uid,
                        targetZyroId = account.zyroId,
                        amount = selfReturnGold,
                        sourceType = "GIFT_REBATE",
                        reason = "${if (isJackpot) "Rare " else ""}Gift return on ${safeCombo}x ${gift.name}"
                    )
                }
            }
            runCatching {
                syncPublicProfile(account.copy(chancePoints = newChance, vipLevel = newVipLevel))
            }

            // Credit Charm + GOLD RETURN + Guard List record for EVERY non-self recipient!
            targetReturns.forEach { (tgt, retGold) ->
                if (tgt.uid.isNotBlank() && tgt.uid != uid) {
                    val recUpdates = mutableMapOf<String, Any>(
                        "chancePoints" to FieldValue.increment(perTargetCharm),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (retGold > 0L) {
                        recUpdates["goldCoins"] = FieldValue.increment(retGold)
                    }
                    runCatching {
                        db.collection("users").document(tgt.uid).update(recUpdates).await()
                    }.onFailure { err ->
                        handleFirestoreError(err, OperationType.UPDATE, "users/${tgt.uid}")
                    }
                    runCatching {
                        db.collection("publicProfiles").document(tgt.uid).update(
                            mapOf(
                                "chancePoints" to FieldValue.increment(perTargetCharm),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    if (retGold > 0L) {
                        runCatching {
                            recordLedger(
                                targetUid = tgt.uid,
                                targetZyroId = tgt.name.take(24),
                                amount = retGold,
                                sourceType = "GIFT_RETURN",
                                reason = "Gold return from ${account.displayName} (${safeCombo}x ${gift.name})"
                            )
                        }
                    }
                    runCatching {
                        recordGiftGuardCharm(account, tgt.uid, perTargetCharm, eventId)
                    }.onFailure { err ->
                        android.util.Log.e("ZYRO_GUARD", "recordGiftGuardCharm failed for target=${tgt.uid}: ${err.message}", err)
                        handleFirestoreError(err, OperationType.WRITE, "guardRecords/${tgt.uid}_$uid")
                    }
                }
            }

            // Persist durable gift event records for Gift Wall, reconciliation & audit
            // Record one entry per recipient (including self-send!) so every ID's Gift Wall updates live
            // Persist additional recipient giftEvent docs (index 0 was already written atomically in the transaction above!)
            targetReturns.forEachIndexed { idx, (tgt, retGold) ->
                if (idx == 0) return@forEachIndexed
                val resolvedRecUid = when {
                    tgt.uid.isNotBlank() -> tgt.uid
                    tgt.name.equals(account.displayName, ignoreCase = true) -> uid
                    else -> ""
                }.take(128)
                val docEventId = "${eventId}_$idx"
                runCatching {
                    db.collection("giftEvents").document(docEventId).set(
                        mapOf(
                            "eventId" to docEventId,
                            "roomId" to room.id,
                            "senderUid" to uid,
                            "senderZyroId" to account.zyroId.take(24),
                            "senderName" to account.displayName.take(40),
                            "receiverUid" to resolvedRecUid,
                            "receiverName" to tgt.name.take(40),
                            "giftId" to gift.id,
                            "giftName" to gift.name.take(50),
                            "quantity" to safeCombo,
                            "coinCost" to if (isAllSeats) unitBundleCost else totalCost,
                            "charmAdded" to if (isAllSeats) perTargetCharm else charmAdded,
                            "returnGold" to retGold,
                            "createdAtMs" to nowGiftMs,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // Global Gift Broadcast for expensive gifts (>= 10,000 G or Royal Tiger)
            val isGlobalGift = gift.coinCost >= ZyroDomainRules.GLOBAL_GIFT_BANNER_THRESHOLD ||
                gift.id.equals(ZyroDomainRules.ROYAL_TIGER_GIFT_ID, ignoreCase = true)
            val displayRecipient = if (isAllSeats) "All Seats (${targetList.size})" else targetList.first().name
            if (isGlobalGift) {
                runCatching {
                    db.collection("globalGiftBroadcasts").document(eventId).set(
                        mapOf(
                            "eventId" to eventId,
                            "roomId" to room.id,
                            "roomTitle" to room.title.take(60),
                            "senderUid" to uid,
                            "senderName" to account.displayName.take(40),
                            "senderAvatar" to account.avatarEmoji.take(16),
                            "senderDpUri" to account.customDpUri.take(65536),
                            "recipientName" to displayRecipient.take(40),
                            "giftId" to gift.id,
                            "giftName" to gift.name.take(50),
                            "giftEmoji" to gift.emoji.take(16),
                            "coinCost" to gift.coinCost,
                            "comboCount" to safeCombo,
                            "createdAtMs" to System.currentTimeMillis(),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val rebateTag = when {
                isJackpot -> " • Rare return +$rebateCoins G to receiver!"
                rebateCoins > 0L -> " • +$rebateCoins G returned to receiver!"
                else -> ""
            }
            val breakdownToken = when {
                isAllSeats && breakdownParts.isNotEmpty() -> "M:" + breakdownParts.joinToString(";")
                safeCombo > 1 && breakdownParts.isNotEmpty() -> "R:" + breakdownParts.joinToString(";")
                else -> ""
            }
            val safeDuration = maxOf(
                durationMs,
                ZyroDomainRules.giftDurationMsFor(gift.id, gift.coinCost)
            ).coerceIn(1500L, 12000L)
            val metaPrefix = listOf(
                eventId,
                gift.id,
                safeCombo.toString(),
                animationLevel.coerceIn(1, 4).toString(),
                displayRecipient.replace("|", " ").take(24),
                safeDuration.toString(),
                if (isJackpot) "1" else "0",
                rebateCoins.toString(),
                charmAdded.toString()
            ).joinToString("|")
            val meta = if (breakdownToken.isNotBlank() && metaPrefix.length + 1 + breakdownToken.length <= 295) {
                "$metaPrefix|$breakdownToken"
            } else if (breakdownToken.isNotBlank()) {
                val roomLeft = (295 - metaPrefix.length - 1).coerceAtLeast(0)
                if (roomLeft > 4) "$metaPrefix|${breakdownToken.take(roomLeft)}" else metaPrefix.take(295)
            } else {
                metaPrefix.take(295)
            }

            val comboLabel = if (safeCombo > 1) "${safeCombo}x " else ""
            val detailsHint = if (breakdownToken.isNotBlank()) " · Tap for breakdown" else ""
            val msgText = "sent $comboLabel${gift.emoji} ${gift.name} to $displayRecipient (+$charmAdded Charm)$rebateTag$detailsHint".take(390)
            runCatching {
                sendRoomMessage(
                    roomId = room.id,
                    senderName = account.displayName,
                    text = msgText,
                    kind = "GIFT",
                    eventMeta = meta
                )
            }
            Result.success(
                GiftAnimationEvent(
                    id = System.currentTimeMillis(),
                    eventId = eventId,
                    senderName = account.displayName,
                    senderDpUri = account.customDpUri,
                    senderAvatar = account.avatarEmoji,
                    recipientName = displayRecipient,
                    recipientUid = targetList.first().uid,
                    gift = gift,
                    comboCount = safeCombo,
                    rebateCoins = rebateCoins,
                    roomPointsAdded = expAddedToRoom,
                    charmAdded = charmAdded,
                    activenessAdded = 0L,
                    isLuckyJackpot = isJackpot,
                    isGlobalBroadcast = isGlobalGift,
                    animationLevel = animationLevel.coerceIn(1, 4),
                    durationMs = safeDuration
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // Send a free gift from Free Gifts Bag (0 Gold cost, 0 VIP Points!)
    suspend fun sendFreeGiftFromBag(
        account: UserAccount,
        room: RoomDoc,
        giftId: String,
        recipientName: String
    ): Result<GiftAnimationEvent> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val bag = ZyroCatalog.parseBackpack(account.freeGiftEntries)
            if ((bag[giftId] ?: 0) <= 0) {
                return Result.failure(IllegalStateException("You don't have this free gift in your bag."))
            }
            val gift = ZyroCatalog.freeGiftCatalog.firstOrNull { it.id == giftId }
                ?: ZyroCatalog.resolveGiftById(giftId)
                ?: return Result.failure(IllegalArgumentException("Unknown bag gift."))
            val updatedBag = ZyroCatalog.addBackpackItem(account.freeGiftEntries, giftId, -1)
            val charmAdded = (gift.coinCost / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L)
            db.collection("users").document(uid).update(
                mapOf(
                    "freeGiftEntries" to updatedBag,
                    "chancePoints" to account.chancePoints + charmAdded,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendRoomMessage(
                roomId = room.id,
                senderName = account.displayName,
                text = "sent FREE Bag ${gift.emoji} ${gift.name} to $recipientName (+$charmAdded Charm · 0 VIP pts)",
                kind = "GIFT"
            )
            val resolvedRecUid = when {
                recipientName.equals(account.displayName, ignoreCase = true) -> uid
                recipientName.equals(room.ownerName, ignoreCase = true) || recipientName.equals("Host", ignoreCase = true) -> room.ownerUid
                else -> ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries).values
                    .firstOrNull { it.name.trim().equals(recipientName.trim(), ignoreCase = true) }?.uid.orEmpty()
            }.take(128)
            if (resolvedRecUid.isNotBlank()) {
                val bagEventId = "bag_${uid}_${System.currentTimeMillis()}"
                runCatching {
                    db.collection("giftEvents").document(bagEventId).set(
                        mapOf(
                            "eventId" to bagEventId,
                            "roomId" to room.id,
                            "senderUid" to uid,
                            "senderZyroId" to account.zyroId.take(24),
                            "senderName" to account.displayName.take(40),
                            "receiverUid" to resolvedRecUid,
                            "receiverName" to recipientName.take(40),
                            "giftId" to gift.id,
                            "giftName" to gift.name.take(50),
                            "quantity" to 1,
                            "coinCost" to 0L,
                            "charmAdded" to charmAdded,
                            "returnGold" to 0L,
                            "createdAtMs" to System.currentTimeMillis(),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(
                GiftAnimationEvent(
                    id = System.currentTimeMillis(),
                    senderName = account.displayName,
                    recipientName = recipientName,
                    gift = gift,
                    comboCount = 1,
                    rebateCoins = 0L,
                    roomPointsAdded = 0L,
                    charmAdded = charmAdded
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // 8 Timed Blind Boxes: 6 Free (random 5G/10G/20G/50G) + 2 VIP-Only strictly gated!
    suspend fun claimBlindBoxResult(account: UserAccount, boxIndex: Int): Result<BlindBoxWinEvent> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val spec = ZyroCatalog.timedBoxes.firstOrNull { it.index == boxIndex }
                ?: return Result.failure(IllegalArgumentException("Invalid blind box."))
            if (spec.vipOnly && !ZyroCatalog.isUserVipActive(account)) {
                return Result.failure(IllegalStateException("VIP membership required to open ${spec.label}!"))
            }
            val userRef = db.collection("users").document(uid)
            val chosen = if (!spec.vipOnly) {
                ZyroCatalog.freeGiftCatalog.random()
            } else {
                ZyroCatalog.freeGiftCatalog.firstOrNull { it.id == "fg_star_50" }
                    ?: GiftCatalogItem("fg_star_50", "Free Starlight", "🌟", 50L, GiftTier.STANDARD)
            }
            val goldBonus = if (!spec.vipOnly) 0L else if (boxIndex == 7) 50L else 120L
            val giftQty = if (!spec.vipOnly) 1 else if (boxIndex == 7) 1 else 2

            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val existingBag = (snap.get("freeGiftEntries") as? List<*>)
                    ?.mapNotNull { it as? String } ?: account.freeGiftEntries
                val updatedBag = ZyroCatalog.addBackpackItem(existingBag, chosen.id, giftQty)
                val currentGold = snap.getLong("goldCoins") ?: account.goldCoins
                val updates = mutableMapOf<String, Any>(
                    "freeGiftEntries" to updatedBag,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (goldBonus > 0L) {
                    updates["goldCoins"] = currentGold + goldBonus
                }
                tx.update(userRef, updates)
            }.await()

            if (goldBonus > 0L) {
                recordLedger(uid, account.zyroId, goldBonus, "BLIND_BOX", "VIP ${spec.label}: +$goldBonus G & ${giftQty}× ${chosen.name}")
            }

            Result.success(
                BlindBoxWinEvent(
                    boxIndex = boxIndex,
                    boxLabel = spec.label,
                    giftId = chosen.id,
                    giftName = chosen.name,
                    giftEmoji = chosen.emoji,
                    coinCost = chosen.coinCost,
                    giftQty = giftQty,
                    goldBonus = goldBonus,
                    isVip = spec.vipOnly
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimBlindBox(account: UserAccount, boxIndex: Int): Result<String> {
        return claimBlindBoxResult(account, boxIndex).map { win ->
            if (win.isVip) {
                "VIP ${win.boxLabel}! Won +${win.goldBonus} Gold & ${win.giftQty}× ${win.giftEmoji} ${win.giftName} (${win.coinCost}G)!"
            } else {
                "Opened ${win.boxLabel}! Won ${win.giftQty}× ${win.giftEmoji} ${win.giftName} (${win.coinCost}G) in Free Gifts Bag!"
            }
        }
    }

    // Paid Weekly Packs (NOT free claim!)
    suspend fun purchasePaidWeeklyPack(
        account: UserAccount,
        pack: PaidWeeklyPackSpec,
        targetZyroId: String,
        paymentMethod: String
    ): Result<String> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val updatedBag = ZyroCatalog.addBackpackItem(account.freeGiftEntries, "fg_star_50", pack.freeGiftCount)
            val newGold = account.goldCoins + pack.deliveredGold
            val newPaid = account.paidCoinsLedgerTotal + pack.deliveredGold
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to newGold,
                    "paidCoinsLedgerTotal" to newPaid,
                    "freeGiftEntries" to updatedBag,
                    "chancePoints" to account.chancePoints + 150L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordLedger(
                targetUid = uid,
                targetZyroId = targetZyroId.ifBlank { account.zyroId },
                amount = pack.deliveredGold,
                sourceType = "WEEKLY_BONUS",
                reason = "Purchased ${pack.title} ($paymentMethod) for ID ${targetZyroId.ifBlank { account.zyroId }}"
            )
            Result.success("${pack.title} activated! +${pack.deliveredGold} Gold + ${pack.freeGiftCount}× Free Gifts in Bag + Royal Pass Entry!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // 1-Month VIP Purchase
    suspend fun purchaseVipMonth(
        account: UserAccount,
        targetZyroId: String,
        paymentMethod: String
    ): Result<Long> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val now = System.currentTimeMillis()
            val baseMs = if (account.vipExpiresAtMs > now) account.vipExpiresAtMs else now
            val newExpiry = baseMs + ZyroCatalog.VIP_MONTH_DURATION_MS
            db.collection("users").document(uid).update(
                mapOf(
                    "vipActive" to true,
                    "vipExpiresAtMs" to newExpiry,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordLedger(
                targetUid = uid,
                targetZyroId = targetZyroId.ifBlank { account.zyroId },
                amount = 1L,
                sourceType = "VIP_PURCHASE",
                reason = "1-Month VIP ($paymentMethod) for ${targetZyroId.ifBlank { account.zyroId }}"
            )
            syncPublicProfile(account.copy(vipActive = true, vipExpiresAtMs = newExpiry))
            Result.success(newExpiry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ZYRO ID Lookup Preview for Recharge Store
    suspend fun lookupProfileByZyroId(zyroId: String): Result<PublicProfile?> {
        return try {
            val cleanId = zyroId.trim().uppercase(Locale.US)
            if (cleanId.length < 3) return Result.success(null)
            val snap = db.collection("publicProfiles")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("zyroId", cleanId)
                .get().await()
            val profile = snap.documents.firstOrNull()?.toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // PK Battle controls (1V1, Multiplayer PK, Fun Clash · Gift Charm or Votes)
    suspend fun initiatePkBattle(
        room: RoomDoc,
        mode: String,
        rule: String,
        durationMinutes: Int,
        redLabel: String = "Red Team",
        blueLabel: String = "Blue Team",
        initiatorName: String = "Host"
    ): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val isNormalRoom = room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)
            if (!isNormalRoom) {
                return Result.failure(IllegalStateException("PK Battles are only available in Normal voice rooms."))
            }
            val safeMode = when (mode.uppercase()) {
                "1V1", "FUN_CLASH" -> mode.uppercase()
                else -> "MULTI"
            }
            val safeRule = if (safeMode == "FUN_CLASH") "GIFTS" else if (rule.equals("VOTES", ignoreCase = true)) "VOTES" else "GIFTS"
            val safeMins = durationMinutes.coerceIn(1, 120)
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "pkActive" to true,
                    "pkStatus" to "READY",
                    "pkMode" to safeMode,
                    "pkRule" to safeRule,
                    "pkDurationMinutes" to safeMins,
                    "pkEndMs" to 0L,
                    "pkRedScore" to 0L,
                    "pkBlueScore" to 0L,
                    "pkVoteEntries" to emptyList<String>(),
                    "pkRedLabel" to redLabel.trim().take(24).ifBlank { "Red Team" },
                    "pkBlueLabel" to blueLabel.trim().take(24).ifBlank { "Blue Team" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val ruleText = if (safeRule == "VOTES") "votes" else "Charm received from gifts"
            sendRoomMessage(
                room.id,
                "system",
                "$initiatorName has started a PK. The rule for this round is based on $ruleText.",
                "SYSTEM"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startPkTimer(room: RoomDoc): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val isNormalRoom = room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)
            if (!isNormalRoom) {
                return Result.failure(IllegalStateException("PK Battles are only available in Normal voice rooms."))
            }
            val occupants = ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)
            if (room.pkMode == "1V1") {
                val hasRedSeat = occupants.containsKey(5)
                val hasBlueSeat = occupants.containsKey(8)
                if (!hasRedSeat || !hasBlueSeat) {
                    return Result.failure(IllegalStateException("Both 1v1 PK seats (#5 Red and #8 Blue) must have players seated to start."))
                }
            }
            // Squad PK (all 8 lower seats) can start anytime even if seats are empty.
            val safeMins = room.pkDurationMinutes.coerceIn(1, 120)
            val endMs = System.currentTimeMillis() + (safeMins * 60L * 1000L)
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "pkActive" to true,
                    "pkStatus" to "LIVE",
                    "pkEndMs" to endMs,
                    "pkRedScore" to 0L,
                    "pkBlueScore" to 0L,
                    "pkVoteEntries" to emptyList<String>(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendRoomMessage(room.id, "system", "⚔️ PK Battle is LIVE! (${safeMins} min)", "SYSTEM")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun castPkVote(account: UserAccount, room: RoomDoc, team: String): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            if (!room.pkActive || room.pkStatus != "LIVE" || System.currentTimeMillis() >= room.pkEndMs) {
                return Result.failure(IllegalStateException("PK voting is not active right now."))
            }
            if (room.pkRule != "VOTES") {
                return Result.failure(IllegalStateException("This PK is scored by Gift Charm."))
            }
            val cleanTeam = if (team.equals("BLUE", ignoreCase = true)) "BLUE" else "RED"
            val updated = room.pkVoteEntries
                .filterNot { it.startsWith("${account.userId}:") }
                .toMutableList()
            updated.add("${account.userId}:$cleanTeam")
            val redCount = updated.count { it.endsWith(":RED") }.toLong()
            val blueCount = updated.count { it.endsWith(":BLUE") }.toLong()
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "pkVoteEntries" to updated,
                    "pkRedScore" to redCount,
                    "pkBlueScore" to blueCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startPkBattle(room: RoomDoc, durationMinutes: Int, redLabel: String, blueLabel: String): Result<Unit> =
        initiatePkBattle(room, "MULTI", "GIFTS", durationMinutes, redLabel, blueLabel, "Host")

    suspend fun endPkBattle(room: RoomDoc, closerName: String = "Host"): Result<String> {
        val path = "rooms/${room.id}"
        return try {
            val message = if (room.pkStatus == "LIVE") {
                when {
                    room.pkRedScore > room.pkBlueScore -> "🏆 ${room.pkRedLabel} wins (${room.pkRedScore} vs ${room.pkBlueScore})!"
                    room.pkBlueScore > room.pkRedScore -> "🏆 ${room.pkBlueLabel} wins (${room.pkBlueScore} vs ${room.pkRedScore})!"
                    else -> "⚔️ PK Battle ended in a Draw (${room.pkRedScore} - ${room.pkBlueScore})!"
                }
            } else {
                "$closerName closed the PK."
            }
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "pkActive" to false,
                    "pkStatus" to "IDLE",
                    "pkEndMs" to 0L,
                    "pkRedScore" to 0L,
                    "pkBlueScore" to 0L,
                    "pkVoteEntries" to emptyList<String>(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendRoomMessage(room.id, "system", message, "SYSTEM")
            Result.success(message)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Families (Diamond 4 / 30,000+ Chance & 12,800 Gold) ---

    fun observeFamilies(uid: String): Flow<List<FamilyDoc>> = flow {
        val path = "families"
        emitAll(
            db.collection("families")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FamilyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalPoints }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun createFamily(
        account: UserAccount,
        name: String,
        crestEmoji: String,
        tagline: String
    ): Result<FamilyDoc> {
        val path = "families"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(40)
            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException("Family name must be at least 2 characters."))
            }
            if (account.chancePoints < ZyroCatalog.DIAMOND_4_CHANCE) {
                return Result.failure(
                    IllegalStateException("Diamond 4 (${ZyroCatalog.DIAMOND_4_CHANCE} Charm) is required before creating a Family.")
                )
            }

            val userRef = db.collection("users").document(uid)
            val ownerLockRef = db.collection("familyOwners").document(uid)
            val famRef = db.collection("families").document()
            val ownerMemberRef = famRef.collection("members").document(uid)

            db.runTransaction { tx ->
                val ownerLockSnap = tx.get(ownerLockRef)
                if (ownerLockSnap.exists()) {
                    val existingFid = ownerLockSnap.getString("familyId").orEmpty()
                    throw IllegalStateException("ALREADY_HAS_FAMILY:$existingFid")
                }
                val userSnap = tx.get(userRef)
                val existingFamilyId = userSnap.getString("familyId").orEmpty()
                if (existingFamilyId.isNotBlank()) {
                    throw IllegalStateException("ALREADY_HAS_FAMILY:$existingFamilyId")
                }
                val liveGold = (userSnap.get("goldCoins") as? Number)?.toLong() ?: 0L
                if (liveGold < ZyroCatalog.FAMILY_CREATE_COST) {
                    throw IllegalStateException("Creating a Family costs ${ZyroCatalog.FAMILY_CREATE_COST} Gold (Balance: $liveGold G).")
                }
                val liveChance = (userSnap.get("chancePoints") as? Number)?.toLong() ?: account.chancePoints
                tx.set(
                    famRef,
                    mapOf(
                        "leaderUid" to uid,
                        "leaderZyroId" to account.zyroId.take(24),
                        "name" to cleanName,
                        "crestEmoji" to crestEmoji.take(16).ifBlank { "💎" },
                        "tagline" to tagline.trim().take(160).ifBlank { "Diamond 4 Official Family" },
                        "tag" to cleanName.take(4).uppercase(Locale.US).ifBlank { "ZYRO" },
                        "activityPoints" to 0L,
                        "familyFund" to 0L,
                        "level" to 1L,
                        "visibility" to "PUBLIC",
                        "memberCount" to 1L,
                        "totalPoints" to liveChance,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    ownerLockRef,
                    mapOf(
                        "ownerUid" to uid,
                        "familyId" to famRef.id,
                        "familyName" to cleanName,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    ownerMemberRef,
                    mapOf(
                        "familyId" to famRef.id,
                        "uid" to uid,
                        "zyroId" to account.zyroId.take(24),
                        "displayName" to account.displayName.take(40),
                        "avatarEmoji" to account.avatarEmoji.take(16),
                        "dpUri" to account.customDpUri.take(65536),
                        "role" to "OWNER",
                        "status" to "ACTIVE",
                        "joinedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    userRef,
                    mapOf(
                        "goldCoins" to (liveGold - ZyroCatalog.FAMILY_CREATE_COST),
                        "familyId" to famRef.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = -ZyroCatalog.FAMILY_CREATE_COST,
                sourceType = "FAMILY_CREATION",
                reason = "Created Family: $cleanName"
            )
            syncPublicProfile(account.copy(familyId = famRef.id), familyNameOverride = cleanName)

            val created = famRef.get().await().toObject(FamilyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: FamilyDoc(id = famRef.id, leaderUid = uid, leaderZyroId = account.zyroId, name = cleanName, crestEmoji = crestEmoji)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.message?.startsWith("ALREADY_HAS_FAMILY:") != true) {
                handleFirestoreError(e, OperationType.CREATE, path)
            }
            Result.failure(e)
        }
    }

    suspend fun joinFamily(account: UserAccount, family: FamilyDoc): Result<Unit> {
        val path = "families/${family.id}"
        return try {
            val uid = requireUserId()
            if (family.leaderUid == uid) {
                return Result.failure(IllegalStateException("You are already the Owner of this Family."))
            }
            val famRef = db.collection("families").document(family.id)
            val memberRef = famRef.collection("members").document(uid)
            val userRef = db.collection("users").document(uid)

            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val existingFamId = userSnap.getString("familyId").orEmpty()
                if (existingFamId.isNotBlank()) {
                    throw IllegalStateException("You can only be in one Family at a time.")
                }
                val famSnap = tx.get(famRef)
                if (!famSnap.exists()) throw IllegalStateException("Family not found.")
                if (famSnap.getBoolean("suspended") == true) {
                    throw IllegalStateException("This Family is currently suspended by the App Owner.")
                }
                if (famSnap.getString("leaderUid").orEmpty() == uid) {
                    throw IllegalStateException("You are already the Owner of this Family.")
                }
                val memSnap = tx.get(memberRef)
                if (memSnap.exists() && memSnap.getString("status").orEmpty() == "ACTIVE") {
                    throw IllegalStateException("You are already a member of this Family.")
                }
                val liveMembers = (famSnap.get("memberCount") as? Number)?.toLong() ?: 1L
                val livePoints = (famSnap.get("totalPoints") as? Number)?.toLong() ?: 0L
                val liveMemberUids = ((famSnap.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList())
                val nextMemberUids = (liveMemberUids + uid).distinct()
                tx.set(
                    memberRef,
                    mapOf(
                        "familyId" to family.id,
                        "uid" to uid,
                        "zyroId" to account.zyroId.take(24),
                        "displayName" to account.displayName.take(40),
                        "avatarEmoji" to account.avatarEmoji.take(16),
                        "dpUri" to account.customDpUri.take(65536),
                        "role" to "MEMBER",
                        "status" to "ACTIVE",
                        "joinedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    famRef,
                    mapOf(
                        "memberCount" to (liveMembers + 1L),
                        "memberUids" to nextMemberUids,
                        "totalPoints" to (livePoints + account.chancePoints),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    userRef,
                    mapOf("familyId" to family.id, "updatedAt" to FieldValue.serverTimestamp())
                )
            }.await()
            runCatching {
                val sysId = "join_${System.currentTimeMillis()}"
                db.collection("familyChats").document(family.id).collection("messages").document(sysId).set(
                    FamilyChatMessageDoc(
                        id = sysId,
                        familyId = family.id,
                        senderUid = uid,
                        senderName = account.displayName,
                        roleBadge = "System",
                        kind = "SYSTEM_JOIN",
                        text = "${account.displayName} joined the Family!",
                        createdAtMs = System.currentTimeMillis()
                    )
                ).await()
            }

            syncPublicProfile(account.copy(familyId = family.id), familyNameOverride = family.name)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeFamilyTask(
        account: UserAccount,
        family: FamilyDoc,
        task: FamilyTaskSpec
    ): Result<Unit> {
        val path = "families/${family.id}"
        return try {
            val uid = requireUserId()
            val dayKey = ZyroCatalog.currentUtcDayKey()
            val claimDocId = ZyroDomainRules.familyTaskClaimDocId(family.id, uid, task.id, dayKey)
            val famRef = db.collection("families").document(family.id)
            val claimRef = famRef.collection("taskClaims").document(claimDocId)
            val userRef = db.collection("users").document(uid)

            db.runTransaction { tx ->
                val existingClaim = tx.get(claimRef)
                if (existingClaim.exists()) {
                    throw IllegalStateException("ALREADY_CLAIMED_TODAY")
                }
                val famSnap = tx.get(famRef)
                val userSnap = tx.get(userRef)
                if (!famSnap.exists()) throw IllegalStateException("Family not found.")
                val curActivity = (famSnap.get("activityPoints") as? Number)?.toLong() ?: 0L
                val curTotal = (famSnap.get("totalPoints") as? Number)?.toLong() ?: 0L
                val curFamCoins = (userSnap.get("familyCoins") as? Number)?.toLong() ?: 0L
                val newActivity = curActivity + task.activityReward
                val newLevel = ZyroCatalog.familyLevelForActiveness(newActivity).toLong()

                // Unique claim receipt ensures 1 claim per (family, user, task, UTC day)
                tx.set(
                    claimRef,
                    mapOf(
                        "familyId" to family.id,
                        "uid" to uid,
                        "taskId" to task.id,
                        "periodKey" to dayKey,
                        "activityReward" to task.activityReward,
                        "fundReward" to 0L,
                        "familyCoinReward" to task.familyCoinReward,
                        "claimedAt" to FieldValue.serverTimestamp()
                    )
                )
                // Strictly keep Activity and Family Fund separate!
                tx.update(
                    famRef,
                    mapOf(
                        "activityPoints" to newActivity,
                        "totalPoints" to (curTotal + task.activityReward),
                        "level" to newLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (task.familyCoinReward > 0L) {
                    tx.update(
                        userRef,
                        mapOf(
                            "familyCoins" to (curFamCoins + task.familyCoinReward),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()

            if (task.familyCoinReward > 0L) {
                runCatching {
                    recordLedger(
                        targetUid = uid,
                        targetZyroId = account.zyroId,
                        amount = task.familyCoinReward,
                        sourceType = "FAMILY_TASK",
                        reason = "Family task '${task.title}' ($dayKey, +${task.activityReward} Activity)"
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.message != "ALREADY_CLAIMED_TODAY") {
                handleFirestoreError(e, OperationType.UPDATE, path)
            }
            Result.failure(e)
        }
    }

    fun observeFamilyMembers(familyId: String, uid: String): Flow<List<FamilyMemberDoc>> = flow {
        if (familyId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "families/$familyId/members"
        emitAll(
            db.collection("families").document(familyId).collection("members")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FamilyMemberDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "ACTIVE" }
                        .distinctBy { it.uid }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    fun observeFamilyTaskClaims(familyId: String, uid: String, dayKey: String): Flow<Set<String>> = flow {
        if (familyId.isBlank() || uid.isBlank()) {
            emit(emptySet())
            return@flow
        }
        val path = "families/$familyId/taskClaims"
        emitAll(
            db.collection("families").document(familyId).collection("taskClaims")
                .whereEqualTo("uid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FamilyTaskClaimDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.periodKey == dayKey }
                        .map { it.taskId }
                        .toSet()
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    fun observeGlobalGiftBroadcasts(uid: String): Flow<List<GlobalGiftBroadcastDoc>> = flow {
        val path = "globalGiftBroadcasts"
        emitAll(
            db.collection("globalGiftBroadcasts")
                .orderBy("createdAtMs", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(5)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GlobalGiftBroadcastDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun donateToFamilyFund(
        account: UserAccount,
        family: FamilyDoc,
        goldAmount: Long
    ): Result<Unit> {
        val path = "families/${family.id}"
        return try {
            val uid = requireUserId()
            if (goldAmount <= 0L) return Result.failure(IllegalArgumentException("Donation must be positive."))
            if (account.goldCoins < goldAmount) {
                return Result.failure(IllegalStateException("Need $goldAmount Gold to donate."))
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to account.goldCoins - goldAmount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("families").document(family.id).update(
                mapOf(
                    "familyFund" to family.familyFund + goldAmount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = -goldAmount,
                sourceType = "FAMILY_FUND_DONATION",
                reason = "Donated $goldAmount Gold to ${family.name} Fund"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun runFamilyGacha(account: UserAccount, family: FamilyDoc): Result<String> {
        val path = "families/${family.id}"
        return try {
            val uid = requireUserId()
            val cost = ZyroCatalog.FAMILY_GACHA_FUND_COST
            if (family.familyFund < cost) {
                return Result.failure(IllegalStateException("Need $cost Family Fund (donate Gold or run tasks first)."))
            }
            db.collection("families").document(family.id).update(
                mapOf(
                    "familyFund" to family.familyFund - cost,
                    "activityPoints" to family.activityPoints + 120L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            // Transparent, non-wagering fixed odds table (no real cash)
            val roll = Random.nextInt(100)
            val (label, bonusFamCoins) = when {
                roll < 50 -> "Clan Banner Shard + 50 Family Coins (50%)" to 50L
                roll < 80 -> "Silver Crest Box + 90 Family Coins (30%)" to 90L
                roll < 95 -> "Golden Emblem Frame (3D) + 150 Family Coins (15%)" to 150L
                else -> "Royal Aura Badge (7D) + 300 Family Coins (5%)" to 300L
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "familyCoins" to account.familyCoins + bonusFamCoins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = bonusFamCoins,
                sourceType = "FAMILY_TASK",
                reason = "Daily Gacha (600 Fund): $label"
            )
            Result.success(label)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFamilyIdentity(
        account: UserAccount,
        family: FamilyDoc,
        newName: String? = null,
        newTag: String? = null,
        newCrest: String? = null,
        cost: Long
    ): Result<Unit> {
        val path = "families/${family.id}"
        return try {
            val uid = requireUserId()
            if (family.leaderUid != uid) {
                return Result.failure(IllegalStateException("Only the Family Leader can edit Family identity."))
            }
            if (account.goldCoins < cost) {
                return Result.failure(IllegalStateException("Need $cost Gold for this change."))
            }
            val famUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (!newName.isNullOrBlank()) famUpdates["name"] = newName.trim().take(40)
            if (!newTag.isNullOrBlank()) famUpdates["tag"] = newTag.trim().uppercase(Locale.US).take(6)
            if (!newCrest.isNullOrBlank()) famUpdates["crestEmoji"] = newCrest.take(16)
            db.collection("families").document(family.id).update(famUpdates).await()
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to account.goldCoins - cost,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = -cost,
                sourceType = "SHOP_PURCHASE",
                reason = "Family identity update (${family.name})"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun launchRedPacket(
        account: UserAccount,
        room: RoomDoc,
        amount: Long,
        packetCount: Int,
        timerSeconds: Int = 60
    ): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            if (room.redPacketsDisabled) {
                return Result.failure(IllegalStateException("Red Packets are disabled in this room."))
            }
            if (amount !in ZyroCatalog.redPacketDenominations) {
                return Result.failure(IllegalArgumentException("Select a valid Red Packet Gold tier (600 to 100,000 Gold)."))
            }
            val isGlobal = ZyroCatalog.isGlobalRedPacket(amount)
            val safeTimerSec = timerSeconds.coerceIn(10, 600)
            val safeCount = packetCount.coerceIn(1, 50)
            val nowMs = System.currentTimeMillis()
            val dropAtMs = if (isGlobal) nowMs + (safeTimerSec * 1000L) else nowMs
            val rainEndMs = dropAtMs + ZyroCatalog.RED_PACKET_RAIN_DURATION_MS
            val expiresAtMs = rainEndMs + ZyroCatalog.RED_PACKET_EXPIRY_GRACE_MS
            val packetId = "rp_${nowMs}_${uid.take(6)}"

            val userRef = db.collection("users").document(uid)
            val roomRef = db.collection("rooms").document(room.id)
            val eventRef = roomRef.collection("redPacketEvents").document(packetId)
            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val liveGold = (userSnap.get("goldCoins") as? Number)?.toLong() ?: 0L
                if (liveGold < amount) {
                    throw IllegalStateException("Need ${"%,d".format(amount)} Gold (Balance: ${"%,d".format(liveGold)} Gold).")
                }
                tx.update(
                    userRef,
                    mapOf(
                        "goldCoins" to (liveGold - amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    eventRef,
                    mapOf(
                        "roomId" to room.id,
                        "senderUid" to uid,
                        "senderName" to account.displayName.take(36),
                        "senderAvatar" to account.avatarEmoji.ifBlank { "🧧" },
                        "totalAmount" to amount,
                        "remainingAmount" to amount,
                        "totalShares" to safeCount,
                        "remainingShares" to safeCount,
                        "status" to if (isGlobal) "COUNTDOWN" else "RAINING",
                        "isGlobal" to isGlobal,
                        "startAtMs" to nowMs,
                        "dropAtMs" to dropAtMs,
                        "rainEndMs" to rainEndMs,
                        "expiresAtMs" to expiresAtMs,
                        "unclaimedExpiredGold" to 0L,
                        "participantUids" to listOf(uid),
                        "tapperUids" to emptyList<String>(),
                        "claimedUids" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    roomRef,
                    mapOf(
                        "activeRedPacketId" to packetId,
                        "activeRedPacketSenderName" to account.displayName.take(36),
                        "activeRedPacketAmount" to amount,
                        "activeRedPacketShares" to safeCount,
                        "activeRedPacketStartMs" to nowMs,
                        "activeRedPacketDropAtMs" to dropAtMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            // Only 10,000 G and 50,000 G Red Packets qualify for Room EXP, and never in locked rooms
            if (room.permanent && ZyroCatalog.isRedPacketEligibleForRoomExp(amount, room.passwordEnabled)) {
                runCatching {
                    awardRoomGiftOrRedPacketExp(room.id, account, amount, "rp_$packetId")
                }
            }

            runCatching {
                recordLedger(
                    targetUid = uid,
                    targetZyroId = account.zyroId,
                    amount = -amount,
                    sourceType = "RED_PACKET",
                    reason = if (isGlobal) "Global Red Packet ($amount G, ${safeTimerSec}s timer)" else "Instant Red Packet ($amount G)"
                )
            }
            runCatching {
                val roomText = if (isGlobal) {
                    "🧧 RED PACKET ALERT! ${account.displayName} has started a %,d Gold Red Packet! ⏳ %d seconds remaining. Join now!".format(amount, safeTimerSec)
                } else {
                    "🧧 ${account.displayName} dropped a %,d Gold Instant Red Packet Rain!".format(amount)
                }
                sendRoomMessage(
                    roomId = room.id,
                    senderName = account.displayName,
                    text = roomText,
                    kind = "GIFT"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinRedPacketEvent(roomId: String, packetId: String): Result<Unit> {
        if (roomId.isBlank() || packetId.isBlank()) return Result.success(Unit)
        val path = "rooms/$roomId/redPacketEvents/$packetId"
        return try {
            val uid = requireUserId()
            db.collection("rooms").document(roomId)
                .collection("redPacketEvents").document(packetId)
                .update(
                    mapOf(
                        "participantUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordRedPacketTapper(roomId: String, packetId: String): Result<Unit> {
        if (roomId.isBlank() || packetId.isBlank()) return Result.success(Unit)
        val path = "rooms/$roomId/redPacketEvents/$packetId"
        return try {
            val uid = requireUserId()
            db.collection("rooms").document(roomId)
                .collection("redPacketEvents").document(packetId)
                .update(
                    mapOf(
                        "participantUids" to FieldValue.arrayUnion(uid),
                        "tapperUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    suspend fun claimRedPacketRainShare(
        account: UserAccount,
        room: RoomDoc,
        tappedCount: Int,
        packetIdOverride: String = ""
    ): Result<Long> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val targetPacketId = packetIdOverride.ifBlank { room.activeRedPacketId }
            if (targetPacketId.isBlank()) {
                return Result.success(0L)
            }
            val safeTaps = tappedCount.coerceIn(0, 500)
            if (safeTaps <= 0) return Result.success(0L)

            val activeOccupants = ZyroCatalog.activeMemberUids(room).size.coerceAtLeast(1)
            val nowMs = System.currentTimeMillis()
            val userRef = db.collection("users").document(uid)
            val roomRef = db.collection("rooms").document(room.id)
            val eventRef = roomRef.collection("redPacketEvents").document(targetPacketId)
            val claimRef = eventRef.collection("claims").document(uid)

            val rewardGold = db.runTransaction { tx ->
                // Hard duplicate-claim protection at the Firestore transaction + rules layer
                val existingClaim = tx.get(claimRef)
                if (existingClaim.exists()) {
                    throw IllegalStateException("ALREADY_CLAIMED")
                }
                val userSnap = tx.get(userRef)
                val eventSnap = tx.get(eventRef)
                val roomSnap = tx.get(roomRef)

                val useEventDoc = eventSnap.exists()
                val expiresAtMs = if (useEventDoc) {
                    (eventSnap.get("expiresAtMs") as? Number)?.toLong() ?: (nowMs + 60_000L)
                } else {
                    val dropMs = (roomSnap.get("activeRedPacketDropAtMs") as? Number)?.toLong() ?: nowMs
                    dropMs + ZyroCatalog.RED_PACKET_RAIN_DURATION_MS + ZyroCatalog.RED_PACKET_EXPIRY_GRACE_MS
                }
                val remainingPool = if (useEventDoc) {
                    (eventSnap.get("remainingAmount") as? Number)?.toLong() ?: 0L
                } else {
                    if (roomSnap.getString("activeRedPacketId").orEmpty() != targetPacketId) 0L
                    else (roomSnap.get("activeRedPacketAmount") as? Number)?.toLong() ?: 0L
                }
                val remainingClaims = if (useEventDoc) {
                    ((eventSnap.get("remainingShares") as? Number)?.toInt() ?: 1).coerceAtLeast(0)
                } else {
                    ((roomSnap.get("activeRedPacketShares") as? Number)?.toInt() ?: 1).coerceAtLeast(0)
                }

                if (nowMs > expiresAtMs) {
                    if (useEventDoc && remainingPool > 0L) {
                        tx.update(
                            eventRef,
                            mapOf(
                                "status" to "EXPIRED",
                                "unclaimedExpiredGold" to remainingPool,
                                "remainingAmount" to 0L,
                                "remainingShares" to 0,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    throw IllegalStateException("EVENT_EXPIRED")
                }
                if (remainingPool <= 0L || remainingClaims <= 0) {
                    if (useEventDoc) {
                        tx.update(
                            eventRef,
                            mapOf(
                                "status" to "COMPLETED",
                                "remainingAmount" to 0L,
                                "remainingShares" to 0,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    return@runTransaction 0L
                }

                val tapperSet = if (useEventDoc) {
                    ((eventSnap.get("tapperUids") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()) + uid
                } else {
                    setOf(uid)
                }
                val alreadyClaimedSet = if (useEventDoc) {
                    (eventSnap.get("claimedUids") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()
                } else {
                    emptySet()
                }
                val remainingTappers = (tapperSet - alreadyClaimedSet).size.coerceAtLeast(1)

                val share = if (remainingTappers <= 1) {
                    // Single remaining tapper (including solo looter) receives 100% of remaining pool!
                    remainingPool
                } else {
                    val baseAvg = (remainingPool / remainingTappers).coerceAtLeast(1L)
                    val tapBoost = (safeTaps.coerceIn(1, 30).toDouble() / 8.0).coerceIn(0.75, 1.45)
                    val randomFactor = Random.nextDouble(0.75, 1.25)
                    val maxAllowed = (remainingPool - (remainingTappers - 1L)).coerceAtLeast(1L)
                    (baseAvg * tapBoost * randomFactor).toLong().coerceIn(1L, maxAllowed)
                }
                val nextPool = (remainingPool - share).coerceAtLeast(0L)
                val nextShares = if (remainingTappers <= 1) 0 else (remainingTappers - 1).coerceAtLeast(0)
                val liveGold = (userSnap.get("goldCoins") as? Number)?.toLong() ?: account.goldCoins

                tx.update(
                    userRef,
                    mapOf(
                        "goldCoins" to (liveGold + share),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    claimRef,
                    mapOf(
                        "uid" to uid,
                        "userName" to account.displayName.take(36),
                        "avatarEmoji" to account.avatarEmoji.ifBlank { "✨" },
                        "dpUri" to account.customDpUri,
                        "tappedCount" to safeTaps,
                        "rewardGold" to share,
                        "claimedAtMs" to nowMs,
                        "claimedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (useEventDoc) {
                    tx.update(
                        eventRef,
                        mapOf(
                            "remainingAmount" to nextPool,
                            "remainingShares" to nextShares,
                            "status" to if (nextPool == 0L || nextShares == 0) "COMPLETED" else "RAINING",
                            "participantUids" to FieldValue.arrayUnion(uid),
                            "tapperUids" to FieldValue.arrayUnion(uid),
                            "claimedUids" to FieldValue.arrayUnion(uid),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (roomSnap.getString("activeRedPacketId").orEmpty() == targetPacketId) {
                    tx.update(
                        roomRef,
                        mapOf(
                            "activeRedPacketAmount" to nextPool,
                            "activeRedPacketShares" to nextShares,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                share
            }.await()

            if (rewardGold > 0L) {
                runCatching {
                    recordLedger(
                        uid,
                        account.zyroId,
                        rewardGold,
                        "RED_PACKET_SHARE",
                        "Looted Red Packet rain ($safeTaps taps) in ${room.title}"
                    )
                }
            }
            Result.success(rewardGold)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.message != "ALREADY_CLAIMED" && e.message != "EVENT_EXPIRED") {
                handleFirestoreError(e, OperationType.UPDATE, path)
            }
            Result.failure(e)
        }
    }

    /**
     * Immediately bursts & claims a single share of the active Red Packet inside an atomic
     * Firestore transaction. Enforces once-per-UID claim, credits `goldCoins` straight away,
     * marks the packet COMPLETED when empty/expired, and surfaces ALREADY_CLAIMED / EVENT_EXPIRED / EMPTY.
     */
    suspend fun instantClaimRedPacket(
        account: UserAccount,
        room: RoomDoc,
        packetIdOverride: String = ""
    ): Result<Long> {
        val targetPacketId = packetIdOverride.ifBlank { room.activeRedPacketId }
        if (targetPacketId.isBlank()) return Result.failure(IllegalStateException("EMPTY"))
        val path = "rooms/${room.id}/redPacketEvents/$targetPacketId"
        return try {
            val uid = requireUserId()
            val nowMs = System.currentTimeMillis()
            val userRef = db.collection("users").document(uid)
            val roomRef = db.collection("rooms").document(room.id)
            val eventRef = roomRef.collection("redPacketEvents").document(targetPacketId)
            val claimRef = eventRef.collection("claims").document(uid)

            val rewardGold = db.runTransaction { tx ->
                val existingClaim = tx.get(claimRef)
                if (existingClaim.exists()) {
                    throw IllegalStateException("ALREADY_CLAIMED")
                }
                val userSnap = tx.get(userRef)
                val eventSnap = tx.get(eventRef)
                val roomSnap = tx.get(roomRef)
                val useEventDoc = eventSnap.exists()

                val expiresAtMs = if (useEventDoc) {
                    (eventSnap.get("expiresAtMs") as? Number)?.toLong() ?: (nowMs + 120_000L)
                } else {
                    val dropMs = (roomSnap.get("activeRedPacketDropAtMs") as? Number)?.toLong() ?: nowMs
                    dropMs + ZyroCatalog.RED_PACKET_RAIN_DURATION_MS + ZyroCatalog.RED_PACKET_EXPIRY_GRACE_MS
                }
                if (nowMs > expiresAtMs) {
                    if (useEventDoc) {
                        val rem = (eventSnap.get("remainingAmount") as? Number)?.toLong() ?: 0L
                        tx.update(
                            eventRef,
                            mapOf(
                                "status" to "EXPIRED",
                                "unclaimedExpiredGold" to rem,
                                "remainingAmount" to 0L,
                                "remainingShares" to 0,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    if (roomSnap.getString("activeRedPacketId").orEmpty() == targetPacketId) {
                        tx.update(roomRef, mapOf("activeRedPacketAmount" to 0L, "activeRedPacketShares" to 0, "updatedAt" to FieldValue.serverTimestamp()))
                    }
                    throw IllegalStateException("EVENT_EXPIRED")
                }

                val remainingPool = if (useEventDoc) {
                    (eventSnap.get("remainingAmount") as? Number)?.toLong() ?: 0L
                } else {
                    if (roomSnap.getString("activeRedPacketId").orEmpty() != targetPacketId) 0L
                    else (roomSnap.get("activeRedPacketAmount") as? Number)?.toLong() ?: 0L
                }
                val remainingShares = if (useEventDoc) {
                    ((eventSnap.get("remainingShares") as? Number)?.toInt() ?: 1).coerceAtLeast(0)
                } else {
                    ((roomSnap.get("activeRedPacketShares") as? Number)?.toInt() ?: 1).coerceAtLeast(0)
                }
                if (remainingPool <= 0L || remainingShares <= 0) {
                    if (useEventDoc) {
                        tx.update(eventRef, mapOf("status" to "COMPLETED", "remainingAmount" to 0L, "remainingShares" to 0, "updatedAt" to FieldValue.serverTimestamp()))
                    }
                    if (roomSnap.getString("activeRedPacketId").orEmpty() == targetPacketId) {
                        tx.update(roomRef, mapOf("activeRedPacketAmount" to 0L, "activeRedPacketShares" to 0, "updatedAt" to FieldValue.serverTimestamp()))
                    }
                    throw IllegalStateException("EMPTY")
                }

                val activeMemberCount = ZyroCatalog.activeMemberUids(room).size.coerceAtLeast(1)
                val eventTappers = if (useEventDoc) {
                    ((eventSnap.get("tapperUids") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()) + uid
                } else {
                    setOf(uid)
                }
                val alreadyClaimedSet = if (useEventDoc) {
                    (eventSnap.get("claimedUids") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()
                } else {
                    emptySet()
                }
                val remainingRecipients = maxOf(
                    (eventTappers - alreadyClaimedSet).size,
                    (activeMemberCount - alreadyClaimedSet.size)
                ).coerceAtLeast(1)

                val share = if (remainingRecipients <= 1 || remainingShares <= 1) {
                    // Solo user in the room OR last eligible claimant ALWAYS receives 100% of the remaining pool!
                    remainingPool
                } else {
                    val avg = (remainingPool / remainingRecipients).coerceAtLeast(1L)
                    val maxAllowed = (remainingPool - (remainingRecipients - 1L)).coerceAtLeast(1L)
                    (avg * Random.nextDouble(0.65, 1.35)).toLong().coerceIn(1L, maxAllowed)
                }
                val nextPool = (remainingPool - share).coerceAtLeast(0L)
                val nextShares = if (nextPool == 0L) 0 else (remainingRecipients - 1).coerceAtLeast(0)
                val liveGold = (userSnap.get("goldCoins") as? Number)?.toLong() ?: account.goldCoins

                tx.update(userRef, mapOf("goldCoins" to (liveGold + share), "updatedAt" to FieldValue.serverTimestamp()))
                tx.set(
                    claimRef,
                    mapOf(
                        "uid" to uid,
                        "userName" to account.displayName.take(36),
                        "avatarEmoji" to account.avatarEmoji.ifBlank { "✨" },
                        "dpUri" to account.customDpUri,
                        "tappedCount" to 1,
                        "rewardGold" to share,
                        "claimedAtMs" to nowMs,
                        "claimedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (useEventDoc) {
                    tx.update(
                        eventRef,
                        mapOf(
                            "remainingAmount" to nextPool,
                            "remainingShares" to nextShares,
                            "status" to if (nextPool == 0L || nextShares == 0) "COMPLETED" else "RAINING",
                            "participantUids" to FieldValue.arrayUnion(uid),
                            "tapperUids" to FieldValue.arrayUnion(uid),
                            "claimedUids" to FieldValue.arrayUnion(uid),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (roomSnap.getString("activeRedPacketId").orEmpty() == targetPacketId) {
                    tx.update(
                        roomRef,
                        mapOf(
                            "activeRedPacketAmount" to nextPool,
                            "activeRedPacketShares" to nextShares,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                share
            }.await()

            runCatching {
                recordLedger(uid, account.zyroId, rewardGold, "RED_PACKET_SHARE", "Claimed Red Packet burst in ${room.title}")
            }
            Result.success(rewardGold)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.message !in setOf("ALREADY_CLAIMED", "EVENT_EXPIRED", "EMPTY")) {
                handleFirestoreError(e, OperationType.UPDATE, path)
            }
            Result.failure(e)
        }
    }

    suspend fun finalizeExpiredRedPacketEvent(roomId: String, packetId: String): Result<Unit> {
        if (roomId.isBlank() || packetId.isBlank()) return Result.success(Unit)
        return try {
            requireUserId()
            val eventRef = db.collection("rooms").document(roomId)
                .collection("redPacketEvents").document(packetId)
            val nowMs = System.currentTimeMillis()
            db.runTransaction { tx ->
                val snap = tx.get(eventRef)
                if (!snap.exists()) return@runTransaction
                val status = snap.getString("status").orEmpty()
                if (status == "COMPLETED" || status == "EXPIRED") return@runTransaction
                val remaining = (snap.get("remainingAmount") as? Number)?.toLong() ?: 0L
                val expiresAtMs = (snap.get("expiresAtMs") as? Number)?.toLong() ?: 0L
                if (remaining == 0L) {
                    tx.update(eventRef, mapOf("status" to "COMPLETED", "updatedAt" to FieldValue.serverTimestamp()))
                } else if (expiresAtMs > 0L && nowMs > expiresAtMs) {
                    tx.update(
                        eventRef,
                        mapOf(
                            "status" to "EXPIRED",
                            "unclaimedExpiredGold" to remaining,
                            "remainingAmount" to 0L,
                            "remainingShares" to 0,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    fun observeRedPacketEvent(roomId: String, packetId: String, uid: String): Flow<RedPacketEventDoc?> = flow {
        if (roomId.isBlank() || packetId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "rooms/$roomId/redPacketEvents/$packetId"
        emitAll(
            db.collection("rooms").document(roomId)
                .collection("redPacketEvents").document(packetId)
                .snapshots()
                .map { snap -> snap.toObject(RedPacketEventDoc::class.java) }
                .guardFirestore(OperationType.GET, path, uid)
        )
    }

    fun observeRedPacketClaims(roomId: String, packetId: String, uid: String): Flow<List<RedPacketClaimDoc>> = flow {
        if (roomId.isBlank() || packetId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "rooms/$roomId/redPacketEvents/$packetId/claims"
        emitAll(
            db.collection("rooms").document(roomId)
                .collection("redPacketEvents").document(packetId)
                .collection("claims")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RedPacketClaimDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.rewardGold }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    // --- Advanced Voice Room Daily EXP System (5,000 Play + 50,000 Gift/RP = 55,000 Total/Day) ---

    suspend fun awardRoomSittingExp(roomId: String, account: UserAccount): Result<Long> {
        if (roomId.isBlank()) return Result.success(0L)
        return try {
            val uid = requireUserId()
            val nowMs = System.currentTimeMillis()
            val dayKey = ZyroCatalog.currentUtcDayKey(nowMs)
            val isVip = ZyroCatalog.isUserVipActive(account)
            val grantExp = if (isVip) ZyroCatalog.ROOM_PLAY_EXP_VIP else ZyroCatalog.ROOM_PLAY_EXP_NORMAL

            val roomRef = db.collection("rooms").document(roomId)
            val dayRef = roomRef.collection("dailyExp").document(dayKey)
            val userDayRef = dayRef.collection("users").document(uid)

            val awarded = db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                if (!roomSnap.exists()) return@runTransaction 0L
                val isPermanent = roomSnap.getBoolean("permanent") ?: false
                if (!isPermanent) return@runTransaction 0L
                val daySnap = tx.get(dayRef)
                val userDaySnap = tx.get(userDayRef)

                val lastAwardMs = (userDaySnap.get("lastPlayAwardAtMs") as? Number)?.toLong() ?: 0L
                // Strict duplicate-award guard: must wait at least 4m50s between awards
                if (lastAwardMs > 0L && (nowMs - lastAwardMs) < (ZyroCatalog.ROOM_PLAY_EXP_INTERVAL_MS - 10_000L)) {
                    return@runTransaction 0L
                }
                val curPlayTotal = (daySnap.get("playExpTotal") as? Number)?.toLong() ?: 0L
                val curGiftTotal = (daySnap.get("giftExpTotal") as? Number)?.toLong() ?: 0L
                val curTotal = (daySnap.get("totalExp") as? Number)?.toLong() ?: (curPlayTotal + curGiftTotal)
                val playRemaining = (ZyroCatalog.ROOM_DAILY_PLAY_EXP_CAP - curPlayTotal).coerceAtLeast(0L)
                val totalRemaining = (ZyroCatalog.ROOM_DAILY_TOTAL_EXP_CAP - curTotal).coerceAtLeast(0L)
                val actual = minOf(grantExp, playRemaining, totalRemaining)
                if (actual <= 0L) return@runTransaction 0L

                val curUserPlay = (userDaySnap.get("playExp") as? Number)?.toLong() ?: 0L
                val curUserGift = (userDaySnap.get("giftExp") as? Number)?.toLong() ?: 0L
                val nextPlayTotal = (curPlayTotal + actual).coerceAtMost(ZyroCatalog.ROOM_DAILY_PLAY_EXP_CAP)
                val nextTotal = (curTotal + actual).coerceAtMost(ZyroCatalog.ROOM_DAILY_TOTAL_EXP_CAP)
                val curPoints = (roomSnap.get("points") as? Number)?.toLong() ?: 0L
                val nextPoints = curPoints + actual
                val nextLevel = ZyroCatalog.levelForPoints(nextPoints).toLong()

                tx.set(
                    dayRef,
                    mapOf(
                        "dayKey" to dayKey,
                        "playExpTotal" to nextPlayTotal,
                        "giftExpTotal" to curGiftTotal.coerceAtMost(ZyroCatalog.ROOM_DAILY_GIFT_EXP_CAP),
                        "totalExp" to nextTotal,
                        "lastSyncedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    userDayRef,
                    mapOf(
                        "uid" to uid,
                        "playExp" to (curUserPlay + actual).coerceAtMost(ZyroCatalog.ROOM_DAILY_PLAY_EXP_CAP),
                        "giftExp" to curUserGift.coerceAtMost(ZyroCatalog.ROOM_DAILY_GIFT_EXP_CAP),
                        "lastPlayAwardAtMs" to nowMs,
                        "lastTxId" to "play_${dayKey}_${nowMs}",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    roomRef,
                    mapOf(
                        "points" to nextPoints,
                        "level" to nextLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                actual
            }.await()
            Result.success(awarded)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(0L)
        }
    }

    suspend fun awardRoomGiftOrRedPacketExp(
        roomId: String,
        account: UserAccount,
        goldAmount: Long,
        txId: String
    ): Result<Long> {
        if (roomId.isBlank() || goldAmount < ZyroCatalog.ROOM_EXP_GOLD_RATIO) return Result.success(0L)
        return try {
            val uid = requireUserId()
            val nowMs = System.currentTimeMillis()
            val dayKey = ZyroCatalog.currentUtcDayKey(nowMs)
            val rawExp = goldAmount / ZyroCatalog.ROOM_EXP_GOLD_RATIO

            val roomRef = db.collection("rooms").document(roomId)
            val dayRef = roomRef.collection("dailyExp").document(dayKey)
            val userDayRef = dayRef.collection("users").document(uid)

            val awarded = db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                if (!roomSnap.exists()) return@runTransaction 0L
                val isPermanent = roomSnap.getBoolean("permanent") ?: false
                if (!isPermanent) return@runTransaction 0L

                val daySnap = tx.get(dayRef)
                val userDaySnap = tx.get(userDayRef)
                val lastTxId = userDaySnap.getString("lastTxId").orEmpty()
                if (txId.isNotBlank() && lastTxId == txId) return@runTransaction 0L

                val curPlayTotal = (daySnap.get("playExpTotal") as? Number)?.toLong() ?: 0L
                val curGiftTotal = (daySnap.get("giftExpTotal") as? Number)?.toLong() ?: 0L
                val curTotal = (daySnap.get("totalExp") as? Number)?.toLong() ?: (curPlayTotal + curGiftTotal)
                val giftRemaining = (ZyroCatalog.ROOM_DAILY_GIFT_EXP_CAP - curGiftTotal).coerceAtLeast(0L)
                val totalRemaining = (ZyroCatalog.ROOM_DAILY_TOTAL_EXP_CAP - curTotal).coerceAtLeast(0L)
                val actual = minOf(rawExp, giftRemaining, totalRemaining)
                if (actual <= 0L) return@runTransaction 0L

                val curUserPlay = (userDaySnap.get("playExp") as? Number)?.toLong() ?: 0L
                val curUserGift = (userDaySnap.get("giftExp") as? Number)?.toLong() ?: 0L
                val lastPlayMs = (userDaySnap.get("lastPlayAwardAtMs") as? Number)?.toLong() ?: 0L
                val nextGiftTotal = (curGiftTotal + actual).coerceAtMost(ZyroCatalog.ROOM_DAILY_GIFT_EXP_CAP)
                val nextTotal = (curTotal + actual).coerceAtMost(ZyroCatalog.ROOM_DAILY_TOTAL_EXP_CAP)
                val curPoints = (roomSnap.get("points") as? Number)?.toLong() ?: 0L
                val nextPoints = curPoints + actual
                val nextLevel = ZyroCatalog.levelForPoints(nextPoints).toLong()

                tx.set(
                    dayRef,
                    mapOf(
                        "dayKey" to dayKey,
                        "playExpTotal" to curPlayTotal.coerceAtMost(ZyroCatalog.ROOM_DAILY_PLAY_EXP_CAP),
                        "giftExpTotal" to nextGiftTotal,
                        "totalExp" to nextTotal,
                        "lastSyncedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    userDayRef,
                    mapOf(
                        "uid" to uid,
                        "playExp" to curUserPlay.coerceAtMost(ZyroCatalog.ROOM_DAILY_PLAY_EXP_CAP),
                        "giftExp" to (curUserGift + actual).coerceAtMost(ZyroCatalog.ROOM_DAILY_GIFT_EXP_CAP),
                        "lastPlayAwardAtMs" to lastPlayMs,
                        "lastTxId" to txId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    roomRef,
                    mapOf(
                        "points" to nextPoints,
                        "level" to nextLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                actual
            }.await()
            Result.success(awarded)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(0L)
        }
    }

    fun observeRoomDailyExp(roomId: String, uid: String): Flow<RoomDailyExpDoc?> = flow {
        if (roomId.isBlank()) {
            emit(null)
            return@flow
        }
        val dayKey = ZyroCatalog.currentUtcDayKey()
        val path = "rooms/$roomId/dailyExp/$dayKey"
        emitAll(
            db.collection("rooms").document(roomId)
                .collection("dailyExp").document(dayKey)
                .snapshots()
                .map { snap -> snap.toObject(RoomDailyExpDoc::class.java) }
                .guardFirestore(OperationType.GET, path, uid)
        )
    }

    fun observeMyRoomDailyExp(roomId: String, uid: String): Flow<RoomUserDailyExpDoc?> = flow {
        if (roomId.isBlank() || uid.isBlank()) {
            emit(null)
            return@flow
        }
        val dayKey = ZyroCatalog.currentUtcDayKey()
        val path = "rooms/$roomId/dailyExp/$dayKey/users/$uid"
        emitAll(
            db.collection("rooms").document(roomId)
                .collection("dailyExp").document(dayKey)
                .collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(RoomUserDailyExpDoc::class.java) }
                .guardFirestore(OperationType.GET, path, uid)
        )
    }

    // --- Red Packet Voucher Pack Purchase (Real Wallet Gold -> Backpack) ---

    suspend fun buyRedPacketPack(
        account: UserAccount,
        itemId: String,
        costGold: Long
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            if (costGold <= 0L) return Result.failure(IllegalArgumentException("Invalid Red Packet cost."))
            if (account.goldCoins < costGold) {
                return Result.failure(IllegalStateException("Need $costGold Gold in wallet to purchase this Red Packet pack."))
            }
            val updatedBag = ZyroCatalog.addBackpackItem(account.backpackEntries, itemId, 1)
            db.collection("users").document(uid).update(
                mapOf(
                    "goldCoins" to (account.goldCoins - costGold),
                    "backpackEntries" to updatedBag,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val label = ZyroCatalog.backpackCatalog[itemId]?.name ?: "Red Packet Pack"
            recordLedger(
                targetUid = uid,
                targetZyroId = account.zyroId,
                amount = -costGold,
                sourceType = "RED_PACKET_PACK",
                reason = "Purchased $label into Backpack"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTemporaryRoom(roomId: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun setRoomPresence(room: RoomDoc, uid: String, entering: Boolean): Result<Unit> {
        if (room.id.isBlank() || uid.isBlank()) return Result.success(Unit)
        val path = "rooms/${room.id}"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val liveRoom = runCatching {
                db.collection("rooms").document(room.id).get().await().toObject(RoomDoc::class.java)
            }.getOrNull() ?: room

            val heartbeats = ZyroCatalog.parseHeartbeats(liveRoom.presenceHeartbeats).toMutableMap()
            val members = liveRoom.memberUids.toMutableSet()
            val seats = ZyroCatalog.parseSeatOccupants(liveRoom.seatOccupantEntries).toMutableMap()

            // Prune stale users (> 2 minutes since last heartbeat)
            val staleUids = heartbeats.filterValues { (nowMs - it) > ZyroCatalog.ROOM_HEARTBEAT_TIMEOUT_MS }.keys.toSet()
            staleUids.forEach { staleUid ->
                heartbeats.remove(staleUid)
                members.remove(staleUid)
            }

            if (entering) {
                heartbeats[uid] = nowMs
                members.add(uid)
            } else {
                heartbeats.remove(uid)
                members.remove(uid)
                // Always clear exiting user's seat immediately so their ID disappears!
                seats.entries.removeAll { it.value.uid == uid }
            }

            val activeNow = if (heartbeats.isNotEmpty()) {
                heartbeats.filterValues { (nowMs - it) <= ZyroCatalog.ROOM_HEARTBEAT_TIMEOUT_MS }.keys
            } else {
                members
            }
            // Remove seats of anyone whose heartbeat expired
            if (heartbeats.isNotEmpty()) {
                seats.entries.removeAll { it.value.uid !in activeNow }
            }

            val ownerPresentNext = when {
                uid == liveRoom.ownerUid -> entering
                heartbeats.isNotEmpty() && liveRoom.ownerUid in staleUids -> false
                else -> liveRoom.ownerPresent
            }
            val adminActive = liveRoom.roomCoLeaderUids.any { it in activeNow } || liveRoom.roomAdminUids.any { it in activeNow }
            val roomLiveNext = (ownerPresentNext && (heartbeats.isEmpty() || liveRoom.ownerUid in activeNow)) || adminActive

            // When Owner leaves (and no Room Admin is inside) OR last Admin leaves while Owner is away ->
            // Room goes OFF and ALL users fly off seats into floating chat-only mode!
            if (!roomLiveNext) {
                seats.clear()
            }

            val updates = mutableMapOf<String, Any>(
                "memberUids" to members.toList().take(500),
                "presenceHeartbeats" to ZyroCatalog.encodeHeartbeats(heartbeats),
                "ownerPresent" to ownerPresentNext,
                "seatOccupantEntries" to ZyroCatalog.encodeSeatOccupants(seats),
                "activeCount" to members.size.toLong().coerceIn(0L, 5000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("rooms").document(room.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomHeartbeat(roomId: String, uid: String): Result<Unit> {
        if (roomId.isBlank() || uid.isBlank()) return Result.success(Unit)
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val liveRoom = db.collection("rooms").document(roomId).get().await()
                .toObject(RoomDoc::class.java) ?: return Result.success(Unit)

            val heartbeats = ZyroCatalog.parseHeartbeats(liveRoom.presenceHeartbeats).toMutableMap()
            val members = liveRoom.memberUids.toMutableSet()
            val seats = ZyroCatalog.parseSeatOccupants(liveRoom.seatOccupantEntries).toMutableMap()

            heartbeats[uid] = nowMs
            members.add(uid)

            // Prune users offline for > 2 minutes (120,000 ms)
            val staleUids = heartbeats.filterValues { (nowMs - it) > ZyroCatalog.ROOM_HEARTBEAT_TIMEOUT_MS }.keys.toSet()
            staleUids.forEach { staleUid ->
                heartbeats.remove(staleUid)
                members.remove(staleUid)
            }
            val activeNow = heartbeats.keys.toSet()
            // Keep only users with active heartbeats when heartbeats map is tracking the room
            members.retainAll(activeNow)
            seats.entries.removeAll { it.value.uid !in activeNow }

            val ownerPresentNext = when {
                uid == liveRoom.ownerUid -> true
                liveRoom.ownerUid !in activeNow -> false
                else -> liveRoom.ownerPresent
            }
            val adminActive = liveRoom.roomCoLeaderUids.any { it in activeNow } || liveRoom.roomAdminUids.any { it in activeNow }
            val roomLiveNext = (ownerPresentNext && liveRoom.ownerUid in activeNow) || adminActive
            if (!roomLiveNext) {
                seats.clear()
            }

            val updates = mapOf(
                "memberUids" to members.toList().take(500),
                "presenceHeartbeats" to ZyroCatalog.encodeHeartbeats(heartbeats),
                "ownerPresent" to ownerPresentNext,
                "seatOccupantEntries" to ZyroCatalog.encodeSeatOccupants(seats),
                "activeCount" to members.size.toLong().coerceIn(0L, 5000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("rooms").document(roomId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeRoomMessages(roomId: String, uid: String): Flow<List<RoomMessage>> = flow {
        val path = "rooms/$roomId/messages"
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    fun observeRoomAuditLogs(roomId: String, uid: String): Flow<List<AuditLogEntry>> = flow {
        val path = "rooms/$roomId/auditLogs"
        emitAll(
            db.collection("rooms").document(roomId).collection("auditLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun sendRoomMessage(
        roomId: String,
        senderName: String,
        text: String,
        kind: String = "CHAT",
        eventMeta: String = ""
    ): Result<Unit> {
        val path = "rooms/$roomId/messages"
        return try {
            val uid = requireUserId()
            val clean = text.trim().take(400)
            if (clean.isEmpty()) return Result.success(Unit)
            val payload = mutableMapOf<String, Any>(
                "senderUid" to uid,
                "senderName" to senderName.take(40).ifBlank { "Member" },
                "text" to clean,
                "kind" to kind,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (eventMeta.isNotBlank()) {
                payload["eventMeta"] = eventMeta.take(300)
            }
            db.collection("rooms").document(roomId).collection("messages").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addRoomAuditLog(roomId: String, actorUid: String, action: String, detail: String) {
        try {
            db.collection("rooms").document(roomId).collection("auditLogs").document().set(
                mapOf(
                    "actorUid" to actorUid.take(128),
                    "targetId" to roomId.take(128),
                    "action" to action.take(60),
                    "detail" to detail.take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.CREATE, "rooms/$roomId/auditLogs")
        }
    }

    // --- Conversations & Messages ---

    fun observeConversations(uid: String): Flow<List<ConversationDoc>> = flow {
        val path = "conversations"
        emitAll(
            db.collection("conversations")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ConversationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    fun observeConversationMessages(convId: String, uid: String): Flow<List<ConversationMessage>> = flow {
        val path = "conversations/$convId/messages"
        emitAll(
            db.collection("conversations").document(convId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ConversationMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun fetchLatestConversationMessage(convId: String, uid: String): ConversationMessage? {
        if (convId.isBlank() || uid.isBlank()) return null
        return runCatching {
            val snap = db.collection("conversations").document(convId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .get().await()
            snap.toObjects(ConversationMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .maxByOrNull { it.createdAt?.toDate()?.time ?: 0L }
        }.getOrNull()
    }

    suspend fun createConversation(
        title: String,
        kind: String,
        extraMemberUid: String? = null
    ): Result<ConversationDoc> {
        val path = "conversations"
        return try {
            val uid = requireUserId()
            // Deduplicate existing direct chat between these exact two users
            if (kind == "DIRECT" && !extraMemberUid.isNullOrBlank() && extraMemberUid != uid) {
                val existingSnap = db.collection("conversations")
                    .whereArrayContains("memberUids", uid)
                    .get().await()
                val match = existingSnap.documents.firstOrNull { doc ->
                    val k = doc.getString("kind")
                    val m = (doc.get("memberUids") as? List<*>)?.filterIsInstance<String>().orEmpty()
                    k == "DIRECT" && m.size == 2 && extraMemberUid in m
                }
                if (match != null) {
                    val found = match.toObject(ConversationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    if (found != null) return Result.success(found)
                }
            }
            val members = buildList {
                add(uid)
                if (!extraMemberUid.isNullOrBlank() && extraMemberUid != uid) add(extraMemberUid)
            }
            val ref = db.collection("conversations").document()
            val payload = mapOf(
                "title" to title.trim().take(60).ifBlank { "Chat" },
                "kind" to kind,
                "memberUids" to members,
                "lastMessage" to if (kind == "DIRECT") "Added you! Reply or Add Back to unlock unlimited chat." else "Conversation started",
                "initiatorUid" to uid,
                "firstContactCount" to 0L,
                "recipientReplied" to (kind != "DIRECT"),
                "mutedByUids" to emptyList<String>(),
                "blockedByUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            val created = ref.get().await().toObject(ConversationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: ConversationDoc(id = ref.id, title = title, kind = kind, memberUids = members)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptChatRequest(conv: ConversationDoc): Result<Unit> {
        val path = "conversations/${conv.id}"
        return try {
            requireUserId()
            db.collection("conversations").document(conv.id).update(
                mapOf(
                    "recipientReplied" to true,
                    "lastMessage" to "Added back! Unlimited chat unlocked.",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendConversationMessage(
        conv: ConversationDoc,
        senderName: String,
        text: String,
        mediaType: String = "TEXT"
    ): Result<Unit> {
        val path = "conversations/${conv.id}/messages"
        return try {
            val uid = requireUserId()
            if (conv.blockedByUids.isNotEmpty()) {
                return Result.failure(IllegalStateException("This conversation is blocked."))
            }
            val isInitiatorUnreplied = conv.kind == "DIRECT" && !conv.recipientReplied && conv.initiatorUid == uid
            if (isInitiatorUnreplied && conv.firstContactCount >= 3L) {
                return Result.failure(IllegalStateException("First-contact limit reached (3 messages). Wait for a reply or add-back."))
            }
            val clean = text.trim().take(600)
            if (clean.isEmpty()) return Result.success(Unit)
            db.collection("conversations").document(conv.id).collection("messages").document().set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to senderName.take(40),
                    "text" to clean,
                    "mediaType" to mediaType,
                    "memberUids" to conv.memberUids,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val nextCount = if (isInitiatorUnreplied) (conv.firstContactCount + 1L).coerceAtMost(3L) else conv.firstContactCount
            val replied = conv.recipientReplied || (conv.initiatorUid.isNotBlank() && conv.initiatorUid != uid)
            db.collection("conversations").document(conv.id).update(
                mapOf(
                    "lastMessage" to clean.take(200),
                    "firstContactCount" to nextCount,
                    "recipientReplied" to replied,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Send a gift inside a direct Messages conversation:
     * deducts Gold from sender, computes Lucky Return Gold back to sender,
     * increments recipient's Charm (chancePoints), and posts a real GIFT message bubble.
     */
    suspend fun sendDirectGift(
        account: UserAccount,
        conv: ConversationDoc,
        targetUid: String,
        targetName: String,
        giftId: String,
        giftName: String,
        coinCost: Long,
        qty: Int,
        anonymous: Boolean
    ): Result<Pair<Long, Long>> {
        val path = "conversations/${conv.id}/messages"
        return try {
            val uid = requireUserId()
            val safeQty = qty.coerceIn(1, 99)
            val totalCost = coinCost * safeQty.toLong()
            if (account.goldCoins < totalCost) {
                return Result.failure(IllegalStateException("Insufficient Gold! Need $totalCost G."))
            }
            val charmAdded = (totalCost / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L)
            var returnGold = 0L
            for (i in 0 until safeQty) {
                val (ret, _) = ZyroCatalog.rollRandomGiftReturn(coinCost)
                returnGold += ret
            }

            val alloc = ZyroDomainRules.computeGiftAllocation(uid, targetUid, totalCost, charmAdded, returnGold)
            val eventId = "dm_${uid}_${System.currentTimeMillis()}"

            // Atomic debit on sender (returnGold only returned to sender if gifting self!)
            val senderRef = db.collection("users").document(uid)
            db.runTransaction { tx ->
                val snap = tx.get(senderRef)
                val liveGold = snap.getLong("goldCoins") ?: 0L
                if (liveGold < totalCost) {
                    throw IllegalStateException("Insufficient Gold! Need $totalCost G (Balance: $liveGold G).")
                }
                val liveChance = snap.getLong("chancePoints") ?: 0L
                val isSelf = targetUid.isBlank() || targetUid == uid
                tx.update(
                    senderRef,
                    mapOf(
                        "goldCoins" to (liveGold + alloc.senderNetDelta).coerceAtLeast(0L),
                        "chancePoints" to (if (isSelf) liveChance + alloc.receiverCharmAdded else liveChance),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            // Credit Charm AND Gold Return directly to the recipient (both users doc, publicProfiles mirror & Guard List!)
            if (targetUid.isNotBlank() && targetUid != uid) {
                val recUpdates = mutableMapOf<String, Any>(
                    "chancePoints" to FieldValue.increment(alloc.receiverCharmAdded),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (alloc.receiverGoldReturn > 0L) {
                    recUpdates["goldCoins"] = FieldValue.increment(alloc.receiverGoldReturn)
                }
                runCatching {
                    db.collection("users").document(targetUid).update(recUpdates).await()
                }.onFailure { err ->
                    handleFirestoreError(err, OperationType.UPDATE, "users/$targetUid")
                }
                runCatching {
                    db.collection("publicProfiles").document(targetUid).update(
                        mapOf(
                            "chancePoints" to FieldValue.increment(alloc.receiverCharmAdded),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                if (alloc.receiverGoldReturn > 0L) {
                    runCatching {
                        recordLedger(
                            targetUid = targetUid,
                            targetZyroId = targetName.take(24),
                            amount = alloc.receiverGoldReturn,
                            sourceType = "GIFT_RETURN",
                            reason = "Gold return from ${account.displayName} (${safeQty}x $giftName)"
                        )
                    }
                }
                runCatching {
                    recordGiftGuardCharm(account, targetUid, alloc.receiverCharmAdded, eventId)
                }.onFailure { err ->
                    handleFirestoreError(err, OperationType.WRITE, "guardRecords/${targetUid}_$uid")
                }
            }

            val senderLabel = if (anonymous) "Anonymous" else account.displayName.take(36)
            val msgText = buildString {
                append("[$giftId] Sent $giftName ×$safeQty to $targetName\n")
                append("✨ +$charmAdded Charm")
                if (returnGold > 0L) append(" · 🪙 +$returnGold Return")
            }
            db.collection("conversations").document(conv.id).collection("messages").document().set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to senderLabel,
                    "text" to msgText,
                    "mediaType" to "GIFT",
                    "memberUids" to conv.memberUids,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("conversations").document(conv.id).update(
                mapOf(
                    "lastMessage" to "🎁 Sent $giftName ×$safeQty (+$charmAdded Charm)",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            runCatching {
                recordLedger(uid, account.zyroId, alloc.senderNetDelta, "DIRECT_GIFT", "Sent $giftName ×$safeQty to $targetName (+$charmAdded Charm, +$returnGold Return to receiver)")
            }
            Result.success(charmAdded to returnGold)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleConversationFlag(conv: ConversationDoc, block: Boolean, mute: Boolean): Result<Unit> {
        val path = "conversations/${conv.id}"
        return try {
            val uid = requireUserId()
            val blocked = conv.blockedByUids.toMutableSet().apply { if (block) add(uid) else remove(uid) }.toList()
            val muted = conv.mutedByUids.toMutableSet().apply { if (mute) add(uid) else remove(uid) }.toList()
            db.collection("conversations").document(conv.id).update(
                mapOf(
                    "blockedByUids" to blocked,
                    "mutedByUids" to muted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(convId: String): Result<Unit> {
        val path = "conversations/$convId"
        return try {
            requireUserId()
            db.collection("conversations").document(convId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Movements ---

    fun observeMovements(uid: String): Flow<List<MovementPost>> = flow {
        val path = "movements"
        emitAll(
            db.collection("movements")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MovementPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun postMovement(account: UserAccount, caption: String, tag: String, visibility: String): Result<Unit> {
        val path = "movements"
        return try {
            val uid = requireUserId()
            val clean = caption.trim().take(500)
            if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Caption cannot be empty."))
            db.collection("movements").document().set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to account.displayName.take(40),
                    "authorZyroId" to account.zyroId.take(24),
                    "caption" to clean,
                    "tag" to tag.take(32),
                    "visibility" to visibility,
                    "likesCount" to 0L,
                    "commentsCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun likeMovement(post: MovementPost): Result<Unit> {
        val path = "movements/${post.id}"
        return try {
            requireUserId()
            db.collection("movements").document(post.id).update(
                mapOf("likesCount" to post.likesCount + 1L, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Events (Owner/Admin managed) ---

    fun observeEvents(uid: String): Flow<List<EventItem>> = flow {
        val path = "events"
        emitAll(
            db.collection("events")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(EventItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun createEvent(
        title: String,
        theme: String,
        description: String,
        rulesText: String,
        milestoneTarget: Long,
        rewardSummary: String,
        startLabel: String,
        endLabel: String
    ): Result<Unit> {
        val path = "events"
        return try {
            val uid = requireUserId()
            db.collection("events").document().set(
                mapOf(
                    "title" to title.trim().take(80),
                    "theme" to theme.trim().take(40).ifBlank { "Crown" },
                    "description" to description.trim().take(400),
                    "rulesText" to rulesText.trim().take(600),
                    "milestoneTarget" to milestoneTarget.coerceAtLeast(1L),
                    "rewardSummary" to rewardSummary.trim().take(200),
                    "startLabel" to startLabel.trim().take(40),
                    "endLabel" to endLabel.trim().take(40),
                    "status" to "PUBLISHED",
                    "visibility" to "PUBLIC",
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addGlobalAudit(uid, title.take(60), "EVENT_CREATE", "Published event: $title")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateEventStatus(eventId: String, status: String): Result<Unit> {
        val path = "events/$eventId"
        return try {
            val uid = requireUserId()
            db.collection("events").document(eventId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            addGlobalAudit(uid, eventId, "EVENT_STATUS", "Changed event status to $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(eventId: String): Result<Unit> {
        val path = "events/$eventId"
        return try {
            val uid = requireUserId()
            db.collection("events").document(eventId).delete().await()
            addGlobalAudit(uid, eventId, "EVENT_DELETE", "Removed event $eventId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Ledger, Reports, Notifications, Admin/Owner Governance ---

    fun observeMyLedger(uid: String, isOwner: Boolean): Flow<List<CoinLedgerEntry>> = flow {
        val path = "coinLedger"
        val query = if (isOwner) {
            db.collection("coinLedger")
        } else {
            db.collection("coinLedger").whereEqualTo("targetUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CoinLedgerEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    private suspend fun recordLedger(
        targetUid: String,
        targetZyroId: String,
        amount: Long,
        sourceType: String,
        reason: String
    ) {
        val actorUid = requireUserId()
        db.collection("coinLedger").document().set(
            mapOf(
                "targetUid" to targetUid.take(128),
                "targetZyroId" to targetZyroId.take(24),
                "amount" to amount,
                "sourceType" to sourceType,
                "actorUid" to actorUid,
                "reason" to reason.take(160),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun ownerGrantCoins(targetZyroId: String, amount: Long, reason: String): Result<Unit> =
        ownerAdjustCoins(targetZyroId, amount, reason).map { }

    // Owner / Admin Panel: Add OR Subtract REAL coins for any ZYRO ID (including self for Owner)
    suspend fun ownerAdjustCoins(targetZyroId: String, deltaAmount: Long, reason: String, isAdminAction: Boolean = false): Result<Long> {
        val path = "coinLedger"
        return try {
            val actorUid = requireUserId()
            if (deltaAmount == 0L) return Result.failure(IllegalArgumentException("Enter a non-zero Gold amount."))
            val cleanId = targetZyroId.trim().uppercase(Locale.US)
            val profileQuery = db.collection("publicProfiles")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("zyroId", cleanId)
                .get().await()
            val targetDoc = profileQuery.documents.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("No user found for ZYRO ID $cleanId."))
            val targetUid = targetDoc.id
            val userRef = db.collection("users").document(targetUid)
            val userSnap = userRef.get().await()
            val currentGold = userSnap.getLong("goldCoins") ?: 0L
            val nextGold = (currentGold + deltaAmount).coerceAtLeast(0L)
            val currentGrants = userSnap.getLong("grantCoinsLedgerTotal") ?: 0L
            val nextGrants = if (deltaAmount > 0L) currentGrants + deltaAmount else currentGrants

            userRef.update(
                mapOf(
                    "goldCoins" to nextGold,
                    "grantCoinsLedgerTotal" to nextGrants,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val source = when {
                isAdminAction -> "ADMIN_ADJUST"
                deltaAmount > 0L -> "OWNER_GRANT"
                else -> "OWNER_ADJUST"
            }
            recordLedger(targetUid, cleanId, deltaAmount, source, reason.ifBlank { if (isAdminAction) "Admin coin adjustment" else "Owner coin adjustment" })
            addGlobalAudit(actorUid, cleanId, if (isAdminAction) "ADMIN_COIN_ADJUST" else "OWNER_COIN_ADJUST", "Adjusted Gold by $deltaAmount → $nextGold ($reason)")
            Result.success(nextGold)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminBanUserByZyroId(targetZyroId: String, banStatus: String): Result<Unit> {
        val path = "users"
        return try {
            val actorUid = requireUserId()
            val cleanId = targetZyroId.trim().uppercase(Locale.US)
            val profileQuery = db.collection("publicProfiles")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("zyroId", cleanId)
                .get().await()
            val targetDoc = profileQuery.documents.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("No user found for ZYRO ID $cleanId."))
            val appOwnerUid = runCatching {
                db.collection("appConfig").document("owner").get().await().getString("ownerUid").orEmpty()
            }.getOrDefault("")
            if (targetDoc.id == appOwnerUid && banStatus != "NONE") {
                return Result.failure(IllegalStateException("App owner ID can never be banned."))
            }
            db.collection("users").document(targetDoc.id).update(
                mapOf(
                    "banStatus" to banStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addGlobalAudit(actorUid, cleanId, "BAN_UPDATE", "Set banStatus to $banStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun forceCloseRoom(roomId: String, roomTitle: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            val actorUid = requireUserId()
            db.collection("rooms").document(roomId).delete().await()
            addGlobalAudit(actorUid, roomId, "ROOM_CLOSED", "Closed room: $roomTitle")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // Owner Dev Panel: Grant/Extend 1-Month VIP for any ZYRO ID
    suspend fun ownerGrantVipDays(targetZyroId: String, days: Int = 30): Result<Long> {
        val path = "users"
        return try {
            val actorUid = requireUserId()
            val cleanId = targetZyroId.trim().uppercase(Locale.US)
            val profileQuery = db.collection("publicProfiles")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("zyroId", cleanId)
                .get().await()
            val targetDoc = profileQuery.documents.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("No user found for ZYRO ID $cleanId."))
            val targetUid = targetDoc.id
            val userRef = db.collection("users").document(targetUid)
            val snap = userRef.get().await()
            val now = System.currentTimeMillis()
            val curExp = snap.getLong("vipExpiresAtMs") ?: 0L
            val newExp = (if (curExp > now) curExp else now) + (days.coerceIn(1, 365) * 24L * 60L * 60L * 1000L)
            userRef.update(
                mapOf(
                    "vipActive" to true,
                    "vipExpiresAtMs" to newExp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addGlobalAudit(actorUid, cleanId, "OWNER_VIP_GRANT", "Activated VIP for $days days on $cleanId")
            Result.success(newExp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // Owner Panel: Grant or Revoke the permanent exclusive ZYRO Sovereign VIP Frame
    suspend fun ownerSetZyroVipFrame(targetZyroId: String, grant: Boolean): Result<String> {
        val path = "users"
        return try {
            val actorUid = requireUserId()
            val cleanId = targetZyroId.trim().uppercase(Locale.US)
            val profileQuery = db.collection("publicProfiles")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("zyroId", cleanId)
                .get().await()
            val targetDoc = profileQuery.documents.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("No user found for ZYRO ID $cleanId."))
            val targetUid = targetDoc.id
            val userRef = db.collection("users").document(targetUid)
            val snap = userRef.get().await()
            val currentOwned = (snap.get("ownedItemIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val currentEquipped = snap.getString("equippedFrameId").orEmpty()
            val frameId = ZyroDomainRules.ZYRO_OWNER_FRAME_ID
            val nextOwned = if (grant) {
                (currentOwned + frameId).distinct().take(100)
            } else {
                currentOwned.filterNot { it == frameId }
            }
            val updates = mutableMapOf<String, Any>(
                "ownedItemIds" to nextOwned,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!grant && currentEquipped == frameId) {
                updates["equippedFrameId"] = ""
            }
            userRef.update(updates).await()
            if (!grant && currentEquipped == frameId) {
                runCatching {
                    db.collection("publicProfiles").document(targetUid).update(
                        mapOf("equippedFrameId" to "", "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
            addGlobalAudit(
                actorUid,
                cleanId,
                if (grant) "OWNER_FRAME_GRANT" else "OWNER_FRAME_REVOKE",
                "${if (grant) "Granted" else "Revoked"} permanent ${ZyroDomainRules.ZYRO_OWNER_FRAME_NAME} on $cleanId"
            )
            Result.success(
                if (grant) "Granted permanent ${ZyroDomainRules.ZYRO_OWNER_FRAME_NAME} to $cleanId!"
                else "Revoked ${ZyroDomainRules.ZYRO_OWNER_FRAME_NAME} from $cleanId."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun ownerSetZyroRoyalEntrance(targetZyroId: String, grant: Boolean): Result<String> =
        ownerSetZyroExclusiveItem(
            targetZyroId = targetZyroId,
            itemId = ZyroDomainRules.ZYRO_OWNER_ENTRANCE_ID,
            equippedField = "equippedEntranceId",
            displayName = ZyroDomainRules.ZYRO_OWNER_ENTRANCE_NAME,
            auditPrefix = "OWNER_ENTRANCE",
            grant = grant
        )

    suspend fun ownerSetZyroRoyalSeat(targetZyroId: String, grant: Boolean): Result<String> =
        ownerSetZyroExclusiveItem(
            targetZyroId = targetZyroId,
            itemId = ZyroDomainRules.ZYRO_OWNER_SEAT_ID,
            equippedField = "equippedSeatId",
            displayName = ZyroDomainRules.ZYRO_OWNER_SEAT_NAME,
            auditPrefix = "OWNER_SEAT",
            grant = grant
        )

    private suspend fun ownerSetZyroExclusiveItem(
        targetZyroId: String,
        itemId: String,
        equippedField: String,
        displayName: String,
        auditPrefix: String,
        grant: Boolean
    ): Result<String> {
        val path = "users"
        return try {
            val actorUid = requireUserId()
            val cleanId = targetZyroId.trim().uppercase(Locale.US)
            val profileQuery = db.collection("publicProfiles")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("zyroId", cleanId)
                .get().await()
            val targetDoc = profileQuery.documents.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("No user found for ZYRO ID $cleanId."))
            val targetUid = targetDoc.id
            val userRef = db.collection("users").document(targetUid)
            val snap = userRef.get().await()
            val currentOwned = (snap.get("ownedItemIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val currentEquipped = snap.getString(equippedField).orEmpty()
            val nextOwned = if (grant) {
                (currentOwned + itemId).distinct().take(100)
            } else {
                currentOwned.filterNot { it == itemId }
            }
            val updates = mutableMapOf<String, Any>(
                "ownedItemIds" to nextOwned,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (grant) {
                updates[equippedField] = itemId
            } else if (currentEquipped == itemId) {
                updates[equippedField] = ""
            }
            userRef.update(updates).await()
            if (grant || currentEquipped == itemId) {
                runCatching {
                    db.collection("publicProfiles").document(targetUid).update(
                        mapOf(
                            equippedField to if (grant) itemId else "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            addGlobalAudit(
                actorUid,
                cleanId,
                "${auditPrefix}_${if (grant) "GRANT" else "REVOKE"}",
                "${if (grant) "Granted" else "Revoked"} permanent $displayName on $cleanId"
            )
            Result.success(
                if (grant) "Granted permanent $displayName to $cleanId!"
                else "Revoked $displayName from $cleanId."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // Owner Dev Panel: Adjust Room Points / Level directly
    suspend fun ownerAdjustRoomPoints(roomId: String, deltaPoints: Long): Result<Pair<Long, Int>> {
        val path = "rooms/$roomId"
        return try {
            val actorUid = requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val snap = roomRef.get().await()
            if (!snap.exists()) return Result.failure(IllegalArgumentException("Room not found."))
            val curPts = snap.getLong("points") ?: 0L
            val newPts = (curPts + deltaPoints).coerceAtLeast(0L)
            val newLvl = ZyroCatalog.levelForPoints(newPts)
            roomRef.update(
                mapOf(
                    "points" to newPts,
                    "level" to newLvl.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addGlobalAudit(actorUid, roomId, "OWNER_ROOM_POINTS", "Adjusted room points by $deltaPoints → $newPts (Lv.$newLvl)")
            Result.success(newPts to newLvl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun ownerSetAdminRole(targetZyroId: String, grant: Boolean, permissions: List<String>): Result<Unit> {
        val path = "admins"
        return try {
            val actorUid = requireUserId()
            val cleanId = targetZyroId.trim().uppercase(Locale.US)
            val profileQuery = db.collection("publicProfiles")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("zyroId", cleanId)
                .get().await()
            val targetDoc = profileQuery.documents.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("No user found for ZYRO ID $cleanId."))
            val targetUid = targetDoc.id
            if (grant) {
                db.collection("admins").document(targetUid).set(
                    mapOf(
                        "uid" to targetUid,
                        "zyroId" to cleanId,
                        "permissions" to permissions.take(10),
                        "grantedByUid" to actorUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("users").document(targetUid).update(
                    mapOf("role" to "ADMIN", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
                addGlobalAudit(actorUid, cleanId, "ADMIN_GRANT", "Promoted $cleanId to Admin")
            } else {
                db.collection("admins").document(targetUid).delete().await()
                db.collection("users").document(targetUid).update(
                    mapOf("role" to "USER", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
                addGlobalAudit(actorUid, cleanId, "ADMIN_REVOKE", "Revoked Admin role for $cleanId")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeReports(uid: String, isAdmin: Boolean): Flow<List<ReportItem>> = flow {
        val path = "reports"
        val query = if (isAdmin) {
            db.collection("reports")
        } else {
            db.collection("reports").whereEqualTo("reporterUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ReportItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun submitReport(
        targetZyroId: String,
        category: String,
        evidence: String,
        verdict: ReporterVerdict?
    ): Result<Unit> {
        val path = "reports"
        return try {
            val uid = requireUserId()
            db.collection("reports").document().set(
                mapOf(
                    "reporterUid" to uid,
                    "targetZyroId" to targetZyroId.trim().uppercase(Locale.US).take(24),
                    "category" to category.take(40),
                    "evidence" to evidence.trim().take(600),
                    "aiVerdict" to (verdict?.let { "${it.verdict} — ${it.confidenceNote}" } ?: "Pending AI review").take(400),
                    "recommendedAction" to (verdict?.recommendedAction ?: "PENDING"),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveReport(reportId: String, action: String, verdict: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            val uid = requireUserId()
            db.collection("reports").document(reportId).update(
                mapOf(
                    "recommendedAction" to action,
                    "aiVerdict" to verdict.take(400),
                    "status" to "RESOLVED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addGlobalAudit(uid, reportId, "REPORT_RESOLVED", "Applied policy action: $action")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> = flow {
        val path = "notifications"
        emitAll(
            db.collection("notifications")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun createNotification(
        targetUid: String,
        title: String,
        body: String,
        agentType: String,
        targetRoomId: String = ""
    ): Result<Unit> {
        val path = "notifications"
        return try {
            requireUserId()
            db.collection("notifications").document().set(
                mapOf(
                    "userId" to targetUid.take(128),
                    "title" to title.take(80),
                    "body" to body.take(300),
                    "agentType" to agentType,
                    "targetRoomId" to targetRoomId.take(128),
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeGlobalAuditLogs(uid: String): Flow<List<AuditLogEntry>> = flow {
        val path = "auditLogs"
        emitAll(
            db.collection("auditLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    private suspend fun addGlobalAudit(actorUid: String, targetId: String, action: String, detail: String) {
        try {
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorUid" to actorUid.take(128),
                    "targetId" to targetId.take(128),
                    "action" to action.take(60),
                    "detail" to detail.take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.CREATE, "auditLogs")
        }
    }

    fun observeAdmins(uid: String): Flow<List<AdminRecord>> = flow {
        val path = "admins"
        emitAll(
            db.collection("admins")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    // --- Real Guard List (Top 100 Guards — NO self-protect!) ---

    fun observeGuardList(targetUid: String, currentUid: String): Flow<List<GuardRecord>> = flow {
        val path = "guardRecords"
        emitAll(
            db.collection("guardRecords")
                .whereEqualTo("targetUid", targetUid)
                .snapshots()
                .map { snap ->
                    val merged = LinkedHashMap<String, GuardRecord>()
                    snap.toObjects(GuardRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.senderUid.isNotBlank() && it.senderUid != targetUid && it.totalCharm > 0L }
                        .forEach { rec -> merged[rec.senderUid] = rec }
                    // Fallback merge from durable giftEvents so older gifts (before guardRecords or retries) always show up
                    runCatching {
                        val giftSnap = db.collection("giftEvents")
                            .whereEqualTo("receiverUid", targetUid)
                            .get().await()
                        val giftTotals = LinkedHashMap<String, Triple<Long, String, String>>()
                        giftSnap.documents.forEach { doc ->
                            val sUid = doc.getString("senderUid").orEmpty()
                            if (sUid.isBlank() || sUid == targetUid) return@forEach
                            val charm = ((doc.getLong("charmAdded") ?: doc.getDouble("charmAdded")?.toLong()) ?: 0L).coerceAtLeast(0L)
                            if (charm <= 0L) return@forEach
                            val sName = doc.getString("senderName").orEmpty().ifBlank { "Gifter" }
                            val sZyroId = doc.getString("senderZyroId").orEmpty()
                            val prev = giftTotals[sUid]
                            giftTotals[sUid] = Triple(
                                (prev?.first ?: 0L) + charm,
                                sName.ifBlank { prev?.second ?: "Gifter" },
                                sZyroId.ifBlank { prev?.third.orEmpty() }
                            )
                        }
                        giftTotals.forEach { (sUid, info) ->
                            val (sumGiftCharm, sName, sZyroId) = info
                            val existing = merged[sUid]
                            if (existing == null) {
                                merged[sUid] = GuardRecord(
                                    id = "${targetUid}_${sUid}",
                                    targetUid = targetUid,
                                    senderUid = sUid,
                                    senderZyroId = sZyroId,
                                    senderName = sName,
                                    senderAvatar = "🎁",
                                    giftCharm = sumGiftCharm,
                                    protectCharm = 0L,
                                    totalCharm = sumGiftCharm
                                )
                            } else if (sumGiftCharm > existing.giftCharm) {
                                merged[sUid] = existing.copy(
                                    giftCharm = sumGiftCharm,
                                    totalCharm = sumGiftCharm + existing.protectCharm,
                                    senderName = existing.senderName.ifBlank { sName },
                                    senderZyroId = existing.senderZyroId.ifBlank { sZyroId }
                                )
                            }
                        }
                    }
                    merged.values
                        .filter { it.totalCharm > 0L }
                        .sortedByDescending { it.totalCharm }
                        .take(100)
                }
                .guardFirestore(OperationType.LIST, path, currentUid)
        )
    }

    /**
     * Real-time Gift Wall stream for any user ID from durable Firestore `giftEvents`.
     * Aggregates every received gift (including ZYRO, Lamborghini, Royal Tiger & self-gifts)
     * by giftId without needing any composite index.
     */
    fun observeGiftWall(targetUid: String, currentUid: String): Flow<List<GiftWallEntry>> = flow {
        val path = "giftEvents"
        emitAll(
            db.collection("giftEvents")
                .whereEqualTo("receiverUid", targetUid)
                .snapshots()
                .map { snap ->
                    val grouped = LinkedHashMap<String, GiftWallEntry>()
                    snap.documents.forEach { doc ->
                        val giftId = doc.getString("giftId").orEmpty().ifBlank { return@forEach }
                        val rawName = doc.getString("giftName").orEmpty()
                        val resolved = ZyroCatalog.resolveGiftById(giftId)
                        val name = rawName.ifBlank { resolved?.name ?: giftId }
                        val qty = ((doc.getLong("quantity") ?: doc.getDouble("quantity")?.toLong()) ?: 1L).coerceAtLeast(1L)
                        val cost = ((doc.getLong("coinCost") ?: doc.getDouble("coinCost")?.toLong()) ?: 0L).coerceAtLeast(0L)
                        val charm = ((doc.getLong("charmAdded") ?: doc.getDouble("charmAdded")?.toLong()) ?: 0L).coerceAtLeast(0L)
                        val createdMs = (doc.getLong("createdAtMs") ?: 0L).let { ms ->
                            if (ms > 0L) ms else (doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L)
                        }
                        val senderUid = doc.getString("senderUid").orEmpty()
                        val senderZyroId = doc.getString("senderZyroId").orEmpty()
                        val senderName = doc.getString("senderName").orEmpty()
                        val unitPrice = resolved?.coinCost ?: if (qty > 0L && cost > 0L) cost / qty else 0L
                        val prev = grouped[giftId]
                        grouped[giftId] = if (prev == null) {
                            GiftWallEntry(
                                giftId = giftId,
                                giftName = name,
                                totalCount = qty,
                                totalGold = cost,
                                totalCharm = charm,
                                unitPrice = unitPrice,
                                lastReceivedMs = createdMs,
                                lastSenderUid = senderUid,
                                lastSenderZyroId = senderZyroId,
                                lastSenderName = senderName
                            )
                        } else {
                            val isNewer = createdMs >= prev.lastReceivedMs
                            prev.copy(
                                giftName = name.ifBlank { prev.giftName },
                                totalCount = prev.totalCount + qty,
                                totalGold = prev.totalGold + cost,
                                totalCharm = prev.totalCharm + charm,
                                unitPrice = if (prev.unitPrice > 0L) prev.unitPrice else unitPrice,
                                lastReceivedMs = maxOf(prev.lastReceivedMs, createdMs),
                                lastSenderUid = if (isNewer && senderUid.isNotBlank()) senderUid else prev.lastSenderUid,
                                lastSenderZyroId = if (isNewer && senderZyroId.isNotBlank()) senderZyroId else prev.lastSenderZyroId,
                                lastSenderName = if (isNewer && senderName.isNotBlank()) senderName else prev.lastSenderName
                            )
                        }
                    }
                    grouped.values.sortedWith(
                        compareByDescending<GiftWallEntry> { it.totalGold }
                            .thenByDescending { it.totalCount }
                            .thenByDescending { it.lastReceivedMs }
                    )
                }
                .guardFirestore(OperationType.LIST, path, currentUid)
        )
    }

    suspend fun protectUser(
        account: UserAccount,
        targetUid: String,
        targetName: String,
        charmAmount: Long = 30L
    ): Result<Unit> {
        val path = "guardRecords"
        return try {
            val uid = requireUserId()
            if (uid == targetUid) {
                return Result.failure(IllegalStateException("You cannot protect yourself! Other users protect you."))
            }
            val docId = "${targetUid}_${uid}"
            val ref = db.collection("guardRecords").document(docId)
            val snap = ref.get().await()
            val prevGift = snap.getLong("giftCharm") ?: 0L
            val prevProtect = snap.getLong("protectCharm") ?: 0L
            val nextProtect = prevProtect + charmAmount.coerceAtLeast(1L)
            val payload = mapOf(
                "targetUid" to targetUid.take(128),
                "senderUid" to uid,
                "senderZyroId" to account.zyroId.take(24),
                "senderName" to account.displayName.take(40).ifBlank { "Guardian" },
                "senderAvatar" to account.avatarEmoji.take(16).ifBlank { "🛡️" },
                "senderDpUri" to account.customDpUri.take(65536),
                "giftCharm" to prevGift,
                "protectCharm" to nextProtect,
                "totalCharm" to (prevGift + nextProtect),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            createNotification(
                targetUid = targetUid,
                title = "New Guard Protection!",
                body = "${account.displayName} protected you (+$charmAmount Guard Charm)!",
                agentType = "JUDGE"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun recordGiftGuardCharm(
        account: UserAccount,
        targetUid: String,
        giftCharm: Long,
        eventId: String = ""
    ) {
        val uid = auth.currentUser?.uid ?: return
        if (uid == targetUid || giftCharm <= 0L) return
        val docId = "${targetUid}_${uid}"
        val ref = db.collection("guardRecords").document(docId)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            val existing = if (snap.exists()) {
                snap.toObject(GuardRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            val next = ZyroDomainRules.applyGuardGiftContribution(
                existing = existing,
                targetUid = targetUid,
                senderUid = uid,
                senderZyroId = account.zyroId.take(24),
                senderName = account.displayName.take(40).ifBlank { "Gifter" },
                senderAvatar = account.avatarEmoji.take(16).ifBlank { "🎁" },
                senderDpUri = account.customDpUri.take(65536),
                giftCharm = giftCharm,
                eventId = eventId
            ) ?: return@runTransaction
            tx.set(
                ref,
                mapOf(
                    "targetUid" to next.targetUid,
                    "senderUid" to next.senderUid,
                    "senderZyroId" to next.senderZyroId,
                    "senderName" to next.senderName,
                    "senderAvatar" to next.senderAvatar,
                    "senderDpUri" to next.senderDpUri,
                    "giftCharm" to next.giftCharm,
                    "protectCharm" to next.protectCharm,
                    "totalCharm" to next.totalCharm,
                    "processedEventIds" to next.processedEventIds,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
    }

    // --- External Website Auto-TopUp Orders (read-only for users, Admin SDK / Owner settled) ---

    fun observeMyTopupOrders(uid: String): Flow<List<TopupOrderDoc>> = flow {
        val path = "topupOrders"
        emitAll(
            db.collection("topupOrders")
                .whereEqualTo("targetUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TopupOrderDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .take(30)
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    fun observeAllTopupOrders(uid: String): Flow<List<TopupOrderDoc>> = flow {
        val path = "topupOrders"
        emitAll(
            db.collection("topupOrders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TopupOrderDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .take(150)
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun ownerMarkOrderPaid(orderId: String, note: String = ""): Result<Unit> {
        val path = "topupOrders/$orderId"
        return try {
            val actorUid = requireUserId()
            val orderRef = db.collection("topupOrders").document(orderId)
            val resultGold = db.runTransaction { tx ->
                val orderSnap = tx.get(orderRef)
                if (!orderSnap.exists()) throw IllegalStateException("Order not found.")
                val status = orderSnap.getString("status").orEmpty()
                if (status == "CREDITED") throw IllegalStateException("Order already credited.")
                val targetUid = orderSnap.getString("targetUid").orEmpty()
                val targetZyroId = orderSnap.getString("targetZyroId").orEmpty()
                val goldAmount = (orderSnap.getLong("goldAmount") ?: 0L).coerceAtLeast(0L)
                val productType = orderSnap.getString("productType") ?: "COINS"
                val itemId = orderSnap.getString("itemId").orEmpty()
                val userRef = db.collection("users").document(targetUid)
                val userSnap = tx.get(userRef)
                if (!userSnap.exists()) throw IllegalStateException("Target user not found.")

                val curGold = userSnap.getLong("goldCoins") ?: 0L
                val curPaid = userSnap.getLong("paidCoinsLedgerTotal") ?: 0L
                val patch = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                if (goldAmount > 0L) {
                    patch["goldCoins"] = curGold + goldAmount
                    patch["paidCoinsLedgerTotal"] = curPaid + goldAmount
                }
                if (productType == "VIP") {
                    val days = when (itemId) {
                        "vip_12m" -> 365L
                        "vip_3m" -> 90L
                        else -> 30L
                    }
                    val curExp = userSnap.getLong("vipExpiresAtMs") ?: 0L
                    val base = maxOf(System.currentTimeMillis(), curExp)
                    patch["vipActive"] = true
                    patch["vipExpiresAtMs"] = base + days * 86_400_000L
                }
                tx.update(userRef, patch)
                tx.update(
                    orderRef,
                    mapOf(
                        "status" to "CREDITED",
                        "refundNote" to note.trim().take(290),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                Triple(targetUid, targetZyroId, goldAmount)
            }.await()

            runCatching {
                recordLedger(
                    targetUid = resultGold.first,
                    targetZyroId = resultGold.second,
                    amount = resultGold.third,
                    sourceType = "WEBSITE_QR_VERIFIED",
                    reason = "Owner marked order $orderId paid ${note.trim()}".take(150)
                )
                addGlobalAudit(actorUid, orderId, "ORDER_MARK_PAID", "Credited +${resultGold.third}G to ${resultGold.second}")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun ownerUpdateOrderNote(orderId: String, refundNote: String): Result<Unit> {
        val path = "topupOrders/$orderId"
        return try {
            val actorUid = requireUserId()
            db.collection("topupOrders").document(orderId).update(
                mapOf(
                    "refundNote" to refundNote.trim().take(290),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addGlobalAudit(actorUid, orderId, "ORDER_NOTE", refundNote.trim().take(180))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun backfillPublicProfiles(): Result<Int> {
        val path = "publicProfiles"
        return try {
            val actorUid = requireUserId()
            val usersSnap = db.collection("users").get().await()
            var syncedCount = 0
            for (doc in usersSnap.documents) {
                val acc = doc.toObject(UserAccount::class.java) ?: continue
                val uid = acc.userId.ifBlank { doc.id }
                if (uid != actorUid) {
                    // Note: Firestore rules restrict writing other users' publicProfiles to owner.
                    // The owner's own profile is synced here; other users auto-sync on app launch.
                    continue
                }
                syncPublicProfile(acc.copy(userId = uid))
                syncedCount++
            }
            addGlobalAudit(actorUid, "publicProfiles", "BACKFILL_TRIGGER", "Verified $syncedCount owner doc; scanned ${usersSnap.size()} users (all users auto-sync on login)")
            Result.success(usersSnap.size())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Part 4 & Part 5: Owner Immunity Cache, Music Queue, Video Sync, Stickers & Chat Photos ---
    private var cachedOwnerConfig: AppConfigDoc? = null
    private var cachedOwnerConfigAtMs: Long = 0L

    private suspend fun fetchAppOwnerConfigCached(): AppConfigDoc? {
        val now = System.currentTimeMillis()
        if (cachedOwnerConfig != null && now - cachedOwnerConfigAtMs < 60_000L) {
            return cachedOwnerConfig
        }
        return runCatching {
            val doc = db.collection("appConfig").document("owner").get().await()
            val cfg = doc.toObject(AppConfigDoc::class.java)
            if (cfg != null) {
                cachedOwnerConfig = cfg
                cachedOwnerConfigAtMs = now
            }
            cfg
        }.getOrNull() ?: cachedOwnerConfig
    }

    suspend fun addSongToQueue(
        room: RoomDoc,
        account: UserAccount,
        title: String,
        artist: String,
        streamUrl: String
    ): Result<RoomSongEntry> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val ownerCfg = fetchAppOwnerConfigCached()
            if (!RoomOwnerImmunity.isSeatedOrOwner(room, uid, ownerCfg)) {
                return Result.failure(IllegalStateException("Take a seat to add a song."))
            }
            val cleanTitle = title.trim().take(60).ifBlank { "Shared Song" }
            val cleanArtist = artist.trim().take(36).ifBlank { "Room Stream" }
            val cleanUrl = streamUrl.trim().take(320)
            if (cleanUrl.isBlank() || (!cleanUrl.startsWith("https://", true) && !cleanUrl.startsWith("http://", true))) {
                return Result.failure(IllegalStateException("Enter a valid https:// audio link to share with the room."))
            }
            val entry = RoomSongEntry(
                id = "${System.currentTimeMillis().toString(36)}_${uid.take(6)}",
                title = cleanTitle,
                artist = cleanArtist,
                streamUrl = cleanUrl,
                uploaderUid = uid,
                uploaderName = account.displayName.take(24).ifBlank { "Guest" },
                uploaderDpUri = account.customDpUri.take(260),
                addedAtMs = System.currentTimeMillis()
            )
            val docRef = db.collection("rooms").document(room.id)
            var queueFull = false
            var duplicate = false
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val rawQueue = (snap.get("musicQueueEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val parsed = RoomSongEntry.parseList(rawQueue)
                if (parsed.size >= RoomSongEntry.MAX_QUEUE_SIZE) {
                    queueFull = true
                    return@runTransaction
                }
                if (parsed.any { it.songKey == entry.songKey }) {
                    duplicate = true
                    return@runTransaction
                }
                val nextQueue = rawQueue + entry.encode()
                tx.update(docRef, mapOf("musicQueueEntries" to nextQueue, "updatedAt" to FieldValue.serverTimestamp()))
            }.await()
            if (queueFull) {
                return Result.failure(IllegalStateException("Queue is full (${RoomSongEntry.MAX_QUEUE_SIZE}/${RoomSongEntry.MAX_QUEUE_SIZE})"))
            }
            if (duplicate) {
                return Result.failure(IllegalStateException("This song is already in the room queue."))
            }
            addRoomAuditLog(room.id, uid, "MUSIC_ADD", "${account.displayName} added \"${entry.title}\"")
            // Do NOT auto-play when adding or ordering songs; host taps Play in the queue.
            sendRoomMessage(room.id, "system", "🎵 ${account.displayName} added \"${entry.title}\" to playlist", "SYSTEM")
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMusicQueueState(
        room: RoomDoc,
        queue: List<RoomSongEntry>? = null,
        currentIndex: Int? = null,
        playing: Boolean? = null,
        repeatMode: String? = null,
        volume: Float? = null,
        positionMs: Long? = null,
        queueMode: String? = null,
        auditAction: String? = null,
        auditDetail: String? = null
    ): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val ownerCfg = fetchAppOwnerConfigCached()
            if (!RoomOwnerImmunity.canControlRoom(room, uid, ownerCfg)) {
                return Result.failure(IllegalStateException("Only the Owner or Admin can control room playback."))
            }
            val effectiveQueue = queue ?: RoomSongEntry.parseList(room.musicQueueEntries)
            val updates = mutableMapOf<String, Any>(
                "musicUpdatedAtMs" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (queue != null) {
                updates["musicQueueEntries"] = RoomSongEntry.encodeList(queue)
            }
            val safeIdx = (currentIndex ?: room.musicCurrentIndex)
                .coerceIn(0, (effectiveQueue.size - 1).coerceAtLeast(0))
            if (currentIndex != null || queue != null) {
                updates["musicCurrentIndex"] = safeIdx
                val active = effectiveQueue.getOrNull(safeIdx)
                if (active != null) {
                    updates["musicTitle"] = active.title.take(80)
                    updates["musicStreamUrl"] = active.streamUrl.take(340)
                    updates["musicAddedByName"] = active.uploaderName.take(40)
                    updates["musicAddedByDpUri"] = active.uploaderDpUri.take(65536)
                } else {
                    updates["musicTitle"] = "No Songs"
                    updates["musicStreamUrl"] = ""
                    updates["musicPlaying"] = false
                    updates["musicAddedByName"] = ""
                    updates["musicAddedByDpUri"] = ""
                }
            }
            if (playing != null) updates["musicPlaying"] = playing
            if (repeatMode != null && repeatMode in setOf("LOOP", "ONE", "SHUFFLE")) {
                updates["musicRepeatMode"] = repeatMode
            }
            if (queueMode != null && queueMode in setOf("AUTO", "MANUAL")) {
                updates["musicQueueMode"] = queueMode
            }
            if (volume != null) updates["musicVolume"] = volume.coerceIn(0f, 1f).toDouble()
            if (positionMs != null) updates["musicPositionMs"] = positionMs.coerceAtLeast(0L)
            db.collection("rooms").document(room.id).update(updates).await()
            if (!auditAction.isNullOrBlank()) {
                addRoomAuditLog(room.id, uid, auditAction, auditDetail ?: auditAction)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Section 26: Room Member Group real Firestore tracking ---
    fun observeMemberGroupEntries(roomId: String): Flow<List<MemberGroupEntryDoc>> = callbackFlow {
        val reg = db.collection("rooms").document(roomId)
            .collection("memberGroup")
            .orderBy("points", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject(MemberGroupEntryDoc::class.java) }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeMemberGroupConfig(roomId: String): Flow<MemberGroupConfigDoc?> = callbackFlow {
        val reg = db.collection("rooms").document(roomId)
            .collection("memberGroupConfig").document("settings")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snap?.toObject(MemberGroupConfigDoc::class.java))
            }
        awaitClose { reg.remove() }
    }

    suspend fun recordMemberGroupProgress(
        roomId: String,
        account: UserAccount,
        addPlayMinutes: Long = 0L,
        addChatMessages: Long = 0L,
        addGiftGold: Long = 0L
    ): Result<Unit> {
        val path = "rooms/$roomId/memberGroup/${account.userId}"
        return try {
            val uid = requireUserId()
            if (uid != account.userId) return Result.success(Unit)
            val isVip = ZyroCatalog.isUserVipActive(account)
            val today = ZyroUtcPeriods.dayKey()
            val ref = db.collection("rooms").document(roomId).collection("memberGroup").document(uid)
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                val prev = if (snap.exists()) snap.toObject(MemberGroupEntryDoc::class.java) else null
                val sameDay = prev?.dayKey == today
                val basePlay = if (sameDay) (prev?.playMinutesToday ?: 0L) else 0L
                val baseChat = if (sameDay) (prev?.chatMessagesToday ?: 0L) else 0L
                val baseGift = if (sameDay) (prev?.giftGoldToday ?: 0L) else 0L
                val basePts = prev?.points ?: 0L
                val playPts = if (addPlayMinutes >= 5L) (addPlayMinutes / 5L) * 5L * (if (isVip) 2L else 1L) else 0L
                val chatPts = addChatMessages.coerceAtLeast(0L) * 5L
                val giftPts = if (addGiftGold >= 10L) addGiftGold / 10L else 0L
                val nextPts = (basePts + playPts + chatPts + giftPts).coerceAtMost(5_000_000L)
                tx.set(
                    ref,
                    mapOf(
                        "uid" to uid,
                        "zyroId" to account.zyroId.take(24),
                        "displayName" to account.displayName.take(40).ifBlank { "Member" },
                        "avatarEmoji" to account.avatarEmoji.take(16),
                        "dpUri" to account.customDpUri.take(260),
                        "points" to nextPts,
                        "playMinutesToday" to (basePlay + addPlayMinutes).coerceAtMost(1440L),
                        "chatMessagesToday" to (baseChat + addChatMessages).coerceAtMost(500L),
                        "giftGoldToday" to (baseGift + addGiftGold).coerceAtMost(5_000_000L),
                        "lastActiveAtMs" to System.currentTimeMillis(),
                        "dayKey" to today,
                        "claimedLevelRewards" to (prev?.claimedLevelRewards ?: emptyList()),
                        "claimedOwnerOnlyWave" to (prev?.claimedOwnerOnlyWave ?: false),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun claimMemberGroupPrivilege(
        room: RoomDoc,
        account: UserAccount,
        targetLevel: Long,
        ownerOnly: Boolean
    ): Result<String> {
        return try {
            val uid = requireUserId()
            if (ownerOnly && uid != room.ownerUid) {
                return Result.failure(IllegalStateException("This privilege can only be claimed by the Room Owner."))
            }
            val ref = db.collection("rooms").document(room.id).collection("memberGroup").document(uid)
            var message = "Privilege unlocked!"
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                val entry = snap.toObject(MemberGroupEntryDoc::class.java)
                val pts = entry?.points ?: 0L
                val minPts = memberGroupThresholdForLevel(targetLevel.toInt())
                if (!ownerOnly && pts < minPts) {
                    throw IllegalStateException("Reach Member Lv.$targetLevel ($minPts pts) to claim this privilege.")
                }
                val claimed = (entry?.claimedLevelRewards ?: emptyList()).toMutableList()
                if (ownerOnly && entry?.claimedOwnerOnlyWave == true) {
                    throw IllegalStateException("Owner-only Deluxe Mic Acoustic Wave already claimed.")
                }
                if (!ownerOnly && targetLevel in claimed) {
                    throw IllegalStateException("Member Lv.$targetLevel reward already claimed.")
                }
                if (!ownerOnly) claimed.add(targetLevel)
                tx.set(
                    ref,
                    mapOf(
                        "uid" to uid,
                        "claimedLevelRewards" to claimed,
                        "claimedOwnerOnlyWave" to (ownerOnly || (entry?.claimedOwnerOnlyWave == true)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                message = if (ownerOnly) "Deluxe Mic Acoustic Wave unlocked for Room Owner!" else "Member Lv.$targetLevel privilege claimed!"
            }.await()
            addRoomAuditLog(room.id, uid, "MEMBER_PRIV_CLAIM", "${account.displayName} claimed Lv.$targetLevel privilege")
            Result.success(message)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMemberGroupConfig(
        room: RoomDoc,
        groupName: String,
        inactivityGraceDays: Long
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ownerCfg = fetchAppOwnerConfigCached()
            if (!RoomOwnerImmunity.canControlRoom(room, uid, ownerCfg)) {
                return Result.failure(IllegalStateException("Only Room Owner or Admin can edit Member Group settings."))
            }
            db.collection("rooms").document(room.id)
                .collection("memberGroupConfig").document("settings")
                .set(
                    mapOf(
                        "groupName" to groupName.trim().take(36).ifBlank { "Room Members" },
                        "inactivityGraceDays" to inactivityGraceDays.coerceIn(1L, 90L),
                        "playTargetMinutes" to 120L,
                        "chatTargetMessages" to 60L,
                        "giftTargetGold" to 15_000L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Section 29: Safe idempotent VIP Membership restore/sync check ---
    suspend fun restoreVipMembership(account: UserAccount): Result<String> {
        return try {
            val uid = requireUserId()
            val orders = db.collection("topupOrders")
                .whereEqualTo("targetUid", uid)
                .whereEqualTo("productType", "VIP")
                .whereEqualTo("status", "CREDITED")
                .limit(20)
                .get()
                .await()
            if (orders.isEmpty) {
                return Result.success("No credited VIP orders found for ${account.zyroId}. Contact Support with your order code if you paid recently.")
            }
            val latest = orders.documents.maxByOrNull { it.getTimestamp("updatedAt")?.toDate()?.time ?: 0L }
            val refCode = latest?.getString("orderCode").orEmpty().ifBlank { latest?.id.orEmpty().take(8) }
            val active = ZyroCatalog.isUserVipActive(account)
            val statusMsg = if (active) {
                "VIP membership verified & active (Latest Order: $refCode)."
            } else {
                "Found credited VIP order $refCode. Your server expiry has passed or is syncing — share $refCode with Support if it should still be active."
            }
            Result.success(statusMsg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun memberGroupThresholdForLevel(level: Int): Long = when (level) {
        1 -> 0L
        2 -> 100L
        3 -> 300L
        4 -> 700L
        5 -> 1_400L
        6 -> 2_500L
        7 -> 4_200L
        8 -> 6_800L
        9 -> 10_000L
        else -> 15_000L
    }

    suspend fun addVideoToQueue(
        room: RoomDoc,
        account: UserAccount,
        title: String,
        url: String
    ): Result<RoomVideoEntry> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val ownerCfg = fetchAppOwnerConfigCached()
            if (!RoomOwnerImmunity.canControlRoom(room, uid, ownerCfg)) {
                return Result.failure(IllegalStateException("Only Room Owner, Co-Leader, or Admin can add room videos."))
            }
            val cleanUrl = url.trim().take(340)
            if (!cleanUrl.startsWith("https://", true) && !cleanUrl.startsWith("http://", true)) {
                return Result.failure(IllegalStateException("Enter a valid YouTube or HTTPS video link."))
            }
            val isYt = YouTubeLinkParser.extractVideoId(cleanUrl) != null
            val entry = RoomVideoEntry(
                id = "${System.currentTimeMillis().toString(36)}_${uid.take(5)}",
                title = title.trim().take(60).ifBlank { if (isYt) "YouTube Video" else "Video Stream" },
                url = cleanUrl,
                type = if (isYt) "YOUTUBE" else "MEDIA",
                addedByUid = uid,
                addedByName = account.displayName.take(24).ifBlank { "Host" },
                addedAtMs = System.currentTimeMillis()
            )
            val docRef = db.collection("rooms").document(room.id)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val raw = (snap.get("videoQueueEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val next = (raw + entry.encode()).takeLast(30)
                val updates = mutableMapOf<String, Any>(
                    "videoQueueEntries" to next,
                    "videoUpdatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                // Do NOT auto-play or interrupt current video when adding to list!
                if (raw.isEmpty()) {
                    updates["videoCurrentIndex"] = 0
                    updates["videoPlaying"] = false
                    updates["videoPositionMs"] = 0L
                }
                tx.update(docRef, updates)
            }.await()
            sendRoomMessage(room.id, "system", "🎬 ${account.displayName} added video to list: ${entry.title}", "SYSTEM")
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateVideoPlaybackState(
        room: RoomDoc,
        queue: List<RoomVideoEntry>? = null,
        currentIndex: Int? = null,
        playing: Boolean? = null,
        positionMs: Long? = null
    ): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val ownerCfg = fetchAppOwnerConfigCached()
            if (!RoomOwnerImmunity.canControlRoom(room, uid, ownerCfg)) {
                return Result.failure(IllegalStateException("Only Room Owner, Co-Leader, or Admin can control video playback."))
            }
            val effectiveQueue = queue ?: RoomVideoEntry.parseList(room.videoQueueEntries)
            val updates = mutableMapOf<String, Any>(
                "videoUpdatedAtMs" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (queue != null) updates["videoQueueEntries"] = RoomVideoEntry.encodeList(queue)
            if (currentIndex != null || queue != null) {
                val safeIdx = (currentIndex ?: room.videoCurrentIndex)
                    .coerceIn(0, (effectiveQueue.size - 1).coerceAtLeast(0))
                updates["videoCurrentIndex"] = safeIdx
                if (effectiveQueue.isEmpty()) updates["videoPlaying"] = false
            }
            if (playing != null) updates["videoPlaying"] = playing
            if (positionMs != null) updates["videoPositionMs"] = positionMs.coerceAtLeast(0L)
            db.collection("rooms").document(room.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeUserStickers(uid: String): Flow<List<UserStickerItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/stickers"
        emitAll(
            db.collection("users").document(uid).collection("stickers")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val b64 = doc.getString("dataBase64").orEmpty()
                        if (b64.isBlank()) return@mapNotNull null
                        UserStickerItem(
                            id = doc.id,
                            label = doc.getString("label").orEmpty().ifBlank { "Sticker" },
                            dataBase64 = b64,
                            sortOrder = (doc.getLong("sortOrder") ?: 0L).toInt(),
                            createdAtMs = doc.getLong("createdAtMs") ?: 0L
                        )
                    }.sortedWith(compareBy<UserStickerItem> { it.sortOrder }.thenByDescending { it.createdAtMs })
                }
                .guardFirestore(OperationType.LIST, path, uid)
        )
    }

    suspend fun saveUserSticker(uid: String, label: String, dataBase64: String, sortOrder: Int): Result<Unit> {
        val path = "users/$uid/stickers"
        return try {
            val activeUid = requireUserId()
            if (activeUid != uid) return Result.failure(IllegalStateException("Not authorized"))
            val stickerId = "stk_${System.currentTimeMillis().toString(36)}"
            db.collection("users").document(uid).collection("stickers").document(stickerId).set(
                mapOf(
                    "label" to label.take(28).ifBlank { "Sticker" },
                    "dataBase64" to dataBase64,
                    "sortOrder" to sortOrder.coerceIn(0, 500),
                    "createdAtMs" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun reorderUserStickers(uid: String, ordered: List<UserStickerItem>): Result<Unit> {
        val path = "users/$uid/stickers"
        return try {
            val activeUid = requireUserId()
            if (activeUid != uid) return Result.failure(IllegalStateException("Not authorized"))
            val batch = db.batch()
            ordered.forEachIndexed { idx, item ->
                val ref = db.collection("users").document(uid).collection("stickers").document(item.id)
                batch.update(ref, "sortOrder", idx)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserSticker(uid: String, stickerId: String): Result<Unit> {
        val path = "users/$uid/stickers/$stickerId"
        return try {
            val activeUid = requireUserId()
            if (activeUid != uid) return Result.failure(IllegalStateException("Not authorized"))
            db.collection("users").document(uid).collection("stickers").document(stickerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomPhotoMessage(
        roomId: String,
        account: UserAccount,
        dataBase64: String,
        caption: String
    ): Result<Unit> {
        val photoId = "ph_${System.currentTimeMillis().toString(36)}_${account.userId.take(5)}"
        val path = "rooms/$roomId/photos/$photoId"
        return try {
            val uid = requireUserId()
            if (dataBase64.length > 250_000) {
                return Result.failure(IllegalStateException("Photo is too large after compression."))
            }
            db.collection("rooms").document(roomId).collection("photos").document(photoId).set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to account.displayName.take(40).ifBlank { "Guest" },
                    "dataBase64" to dataBase64,
                    "createdAtMs" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val text = caption.trim().take(120).ifBlank { "Shared a photo" }
            sendRoomMessage(
                roomId = roomId,
                senderName = account.displayName,
                text = text,
                kind = "PHOTO",
                eventMeta = "PHOTO:$photoId"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun loadRoomPhotoBase64(roomId: String, photoId: String): String? = runCatching {
        db.collection("rooms").document(roomId).collection("photos").document(photoId)
            .get().await().getString("dataBase64")
    }.getOrNull()

    suspend fun deleteRoomMessage(room: RoomDoc, messageId: String, photoId: String? = null): Result<Unit> {
        val path = "rooms/${room.id}/messages/$messageId"
        return try {
            val uid = requireUserId()
            val ownerCfg = fetchAppOwnerConfigCached()
            if (!RoomOwnerImmunity.canControlRoom(room, uid, ownerCfg)) {
                return Result.failure(IllegalStateException("Only Room Owner, Co-Leader, or Admin can delete chat photos."))
            }
            db.collection("rooms").document(room.id).collection("messages").document(messageId).delete().await()
            if (!photoId.isNullOrBlank()) {
                runCatching {
                    db.collection("rooms").document(room.id).collection("photos").document(photoId).delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun reportRoomPhoto(roomId: String, messageId: String, photoId: String, reason: String): Result<Unit> {
        val reportId = "rep_${System.currentTimeMillis().toString(36)}"
        val path = "roomReports/$reportId"
        return try {
            val uid = requireUserId()
            db.collection("roomReports").document(reportId).set(
                mapOf(
                    "reporterUid" to uid,
                    "roomId" to roomId,
                    "messageId" to messageId,
                    "photoId" to photoId,
                    "reason" to reason.trim().take(240).ifBlank { "Inappropriate photo" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
