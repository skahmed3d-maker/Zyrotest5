package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale
import java.util.UUID

/**
 * Modular repository for Parts 6, 7, and 8 using the project's named Firestore database:
 * - Part 6: Members-only Family Chat, rich messages, manage settings, leader/member moderation, fresh-start wipe
 * - Part 7: CP Ring requests (3000+ guard points), atomic accept/reject, mutual divorce
 * - Part 8: Full Owner Panel controls (bans, room blocks, family controls, assets, moderation, immutable audit log)
 */
class Parts678Repository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in first.")

    private suspend fun getAppOwnerUid(): String = runCatching {
        db.collection("appConfig").document("owner").get().await().getString("ownerUid").orEmpty()
    }.getOrDefault("")

    // =========================================================================
    // PART 6: FAMILY CHAT, MEMBERS, NEWS, MANAGE & FRESH START WIPE
    // =========================================================================

    fun observeFamilyChat(familyId: String): Flow<List<FamilyChatMessageDoc>> =
        db.collection("familyChats").document(familyId).collection("messages")
            .orderBy("createdAtMs", Query.Direction.ASCENDING)
            .limitToLast(100)
            .snapshots()
            .map { snap -> snap.toObjects(FamilyChatMessageDoc::class.java) }
            .catch { emit(emptyList()) }

    suspend fun sendFamilyChatMessage(msg: FamilyChatMessageDoc): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = msg.id.ifBlank { UUID.randomUUID().toString().replace("-", "").take(20) }
        val payload = msg.copy(
            id = id,
            senderUid = uid,
            createdAtMs = if (msg.createdAtMs > 0L) msg.createdAtMs else System.currentTimeMillis()
        )
        db.collection("familyChats").document(msg.familyId)
            .collection("messages").document(id).set(payload).await()
    }

    fun observeFamilyNews(familyId: String): Flow<List<FamilyNewsDoc>> =
        db.collection("familyNews")
            .orderBy("createdAtMs", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { snap ->
                snap.toObjects(FamilyNewsDoc::class.java)
                    .filter { it.scope == "WORLD" || it.familyId == familyId }
            }
            .catch { emit(emptyList()) }

    fun observeFamilyMembers(familyId: String): Flow<List<FamilyMemberDoc>> =
        db.collection("families").document(familyId).collection("members")
            .snapshots()
            .map { snap -> snap.toObjects(FamilyMemberDoc::class.java) }
            .catch { emit(emptyList()) }

    suspend fun updateFamilySettings(
        familyId: String,
        name: String,
        title: String,
        tagline: String,
        announcement: String,
        tag: String,
        crestEmoji: String,
        frameId: String,
        applicationsOpen: Boolean,
        verifyRequired: Boolean,
        requiredCharm: Long,
        allowSteal: Boolean
    ): Result<Unit> = runCatching {
        db.collection("families").document(familyId).update(
            mapOf(
                "name" to name.trim().take(40).ifBlank { "ZYRO Family" },
                "title" to title.trim().take(40),
                "tagline" to tagline.trim().take(160),
                "announcement" to announcement.trim().take(300),
                "tag" to tag.trim().uppercase(Locale.US).take(6).ifBlank { "ZYRO" },
                "crestEmoji" to crestEmoji.trim().take(16).ifBlank { "🛡️" },
                "frameId" to frameId.trim().take(64),
                "applicationsOpen" to applicationsOpen,
                "verifyRequired" to verifyRequired,
                "freeJoin" to !verifyRequired,
                "requiredCharm" to requiredCharm.coerceAtLeast(0L),
                "allowSteal" to allowSteal,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun removeFamilyMember(familyId: String, targetUid: String, actorZyroId: String, isOwnerPanel: Boolean): Result<Unit> = runCatching {
        val famRef = db.collection("families").document(familyId)
        val memRef = famRef.collection("members").document(targetUid)
        val userRef = db.collection("users").document(targetUid)
        db.runTransaction { tx ->
            val famSnap = tx.get(famRef)
            if (!famSnap.exists()) throw IllegalStateException("Family not found.")
            if (famSnap.getString("leaderUid") == targetUid) {
                throw IllegalStateException("Transfer leader first before removing the leader.")
            }
            val memCount = ((famSnap.get("memberCount") as? Number)?.toLong() ?: 1L).coerceAtLeast(1L)
            val members = (famSnap.get("memberUids") as? List<*>)?.mapNotNull { it as? String }?.filter { it != targetUid } ?: emptyList()
            val deputies = (famSnap.get("deputyUids") as? List<*>)?.mapNotNull { it as? String }?.filter { it != targetUid } ?: emptyList()
            val admins = (famSnap.get("adminUids") as? List<*>)?.mapNotNull { it as? String }?.filter { it != targetUid } ?: emptyList()
            tx.delete(memRef)
            tx.update(famRef, mapOf(
                "memberCount" to (memCount - 1L).coerceAtLeast(1L),
                "memberUids" to members,
                "deputyUids" to deputies,
                "adminUids" to admins,
                "updatedAt" to FieldValue.serverTimestamp()
            ))
            tx.update(userRef, mapOf("familyId" to "", "updatedAt" to FieldValue.serverTimestamp()))
        }.await()
        if (isOwnerPanel) {
            recordOwnerAuditLog(actorZyroId, "FAMILY_REMOVE_MEMBER", "FAMILY", familyId, familyId, "Removed member $targetUid")
        }
    }

    suspend fun transferFamilyLeader(familyId: String, newLeaderZyroId: String, actorZyroId: String): Result<Unit> = runCatching {
        val cleanId = newLeaderZyroId.trim().uppercase(Locale.US)
        val q = db.collection("publicProfiles").whereEqualTo("zyroId", cleanId).limit(1).get().await()
        val prof = q.documents.firstOrNull() ?: throw IllegalStateException("No user found for ZYRO ID $cleanId.")
        val newUid = prof.id
        db.collection("families").document(familyId).update(
            mapOf(
                "leaderUid" to newUid,
                "leaderZyroId" to cleanId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("families").document(familyId).collection("members").document(newUid).set(
            mapOf("familyId" to familyId, "uid" to newUid, "zyroId" to cleanId, "role" to "OWNER", "status" to "ACTIVE"),
            com.google.firebase.firestore.SetOptions.merge()
        ).await()
        recordOwnerAuditLog(actorZyroId, "FAMILY_CHANGE_LEADER", "FAMILY", familyId, cleanId, "Transferred leader to $cleanId")
    }

    suspend fun resetFamilyIdentity(familyId: String, actorZyroId: String): Result<Unit> = runCatching {
        db.collection("families").document(familyId).update(
            mapOf(
                "name" to "Reset Family",
                "title" to "",
                "crestEmoji" to "🛡️",
                "photoUrl" to "",
                "announcement" to "",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        recordOwnerAuditLog(actorZyroId, "FAMILY_RESET_IDENTITY", "FAMILY", familyId, familyId, "Reset family name and photo")
    }

    suspend fun suspendOrDeleteFamily(familyId: String, deletePermanently: Boolean, suspend: Boolean, actorZyroId: String): Result<Unit> = runCatching {
        if (deletePermanently) {
            val famRef = db.collection("families").document(familyId)
            val famSnap = famRef.get().await()
            val leaderUid = famSnap.getString("leaderUid").orEmpty()
            val membersSnap = famRef.collection("members").get().await()
            for (m in membersSnap.documents) {
                runCatching { db.collection("users").document(m.id).update(mapOf("familyId" to "", "updatedAt" to FieldValue.serverTimestamp())).await() }
                runCatching { m.reference.delete().await() }
            }
            val claimsSnap = famRef.collection("taskClaims").get().await()
            for (c in claimsSnap.documents) runCatching { c.reference.delete().await() }
            val chatsSnap = db.collection("familyChats").document(familyId).collection("messages").get().await()
            for (ch in chatsSnap.documents) runCatching { ch.reference.delete().await() }
            if (leaderUid.isNotBlank()) {
                runCatching { db.collection("familyOwners").document(leaderUid).delete().await() }
                runCatching { db.collection("users").document(leaderUid).update(mapOf("familyId" to "", "updatedAt" to FieldValue.serverTimestamp())).await() }
            }
            famRef.delete().await()
            recordOwnerAuditLog(actorZyroId, "FAMILY_DELETE", "FAMILY", familyId, familyId, "Deleted family permanently")
        } else {
            db.collection("families").document(familyId).update(
                mapOf("suspended" to suspend, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            recordOwnerAuditLog(actorZyroId, if (suspend) "FAMILY_SUSPEND" else "FAMILY_UNSUSPEND", "FAMILY", familyId, familyId, "Set suspended=$suspend")
        }
    }

    /**
     * One-time Fresh Start Wipe (ONLY triggered manually by verified Owner after confirmation dialog!).
     * Deletes all families, their members, taskClaims, chat messages, and familyOwners locks.
     * Clears `familyId` on affected user accounts ONLY — NEVER touches coins, accounts, or other data.
     */
    suspend fun wipeAllFamiliesFreshStart(actorZyroId: String): Result<Int> = runCatching {
        val famDocs = db.collection("families").get().await().documents
        for (fam in famDocs) {
            val fid = fam.id
            val members = fam.reference.collection("members").get().await().documents
            for (m in members) {
                runCatching { db.collection("users").document(m.id).update(mapOf("familyId" to "", "updatedAt" to FieldValue.serverTimestamp())).await() }
                runCatching { m.reference.delete().await() }
            }
            val claims = fam.reference.collection("taskClaims").get().await().documents
            for (c in claims) runCatching { c.reference.delete().await() }
            val msgs = db.collection("familyChats").document(fid).collection("messages").get().await().documents
            for (msg in msgs) runCatching { msg.reference.delete().await() }
            val leaderUid = fam.getString("leaderUid").orEmpty()
            if (leaderUid.isNotBlank()) {
                runCatching { db.collection("familyOwners").document(leaderUid).delete().await() }
                runCatching { db.collection("users").document(leaderUid).update(mapOf("familyId" to "", "updatedAt" to FieldValue.serverTimestamp())).await() }
            }
            fam.reference.delete().await()
        }
        val locks = db.collection("familyOwners").get().await().documents
        for (lk in locks) runCatching { lk.reference.delete().await() }
        val news = db.collection("familyNews").get().await().documents
        for (n in news) runCatching { n.reference.delete().await() }
        recordOwnerAuditLog(actorZyroId, "WIPE_ALL_FAMILIES", "FAMILY", "ALL", "ALL", "Deleted ${famDocs.size} families (fresh start)")
        famDocs.size
    }

    // =========================================================================
    // PART 7: CP RING REQUESTS (3000+ GUARD POINTS) & MUTUAL DIVORCE
    // =========================================================================

    fun observeIncomingCpRequests(uid: String): Flow<List<CpRequestDoc>> =
        db.collection("cpRequests")
            .whereEqualTo("toUid", uid)
            .snapshots()
            .map { snap -> snap.toObjects(CpRequestDoc::class.java).filter { it.status == "PENDING" }.sortedByDescending { it.createdAtMs } }
            .catch { emit(emptyList()) }

    fun observeOutgoingCpRequests(uid: String): Flow<List<CpRequestDoc>> =
        db.collection("cpRequests")
            .whereEqualTo("fromUid", uid)
            .snapshots()
            .map { snap -> snap.toObjects(CpRequestDoc::class.java).filter { it.status == "PENDING" }.sortedByDescending { it.createdAtMs } }
            .catch { emit(emptyList()) }

    /**
     * Computes real guard points between `myUid` and every other user by checking both directions
     * (`myUid_otherUid` and `otherUid_myUid`).
     */
    suspend fun loadGuardPointsWithFriends(myUid: String): Map<String, Long> = runCatching {
        val map = mutableMapOf<String, Long>()
        val incoming = db.collection("guardRecords").whereEqualTo("targetUid", myUid).get().await()
        for (d in incoming.documents) {
            val other = d.getString("senderUid").orEmpty()
            val total = d.getLong("totalCharm") ?: ((d.getLong("giftCharm") ?: 0L) + (d.getLong("protectCharm") ?: 0L))
            if (other.isNotBlank()) map[other] = maxOf(map[other] ?: 0L, total)
        }
        val outgoing = db.collection("guardRecords").whereEqualTo("senderUid", myUid).get().await()
        for (d in outgoing.documents) {
            val other = d.getString("targetUid").orEmpty()
            val total = d.getLong("totalCharm") ?: ((d.getLong("giftCharm") ?: 0L) + (d.getLong("protectCharm") ?: 0L))
            if (other.isNotBlank()) map[other] = maxOf(map[other] ?: 0L, total)
        }
        // Fallback: aggregate durable giftEvents in both directions so friends who received/sent gifts always appear!
        runCatching {
            val sent = db.collection("giftEvents").whereEqualTo("senderUid", myUid).get().await()
            val sentTotals = mutableMapOf<String, Long>()
            for (d in sent.documents) {
                val other = d.getString("receiverUid").orEmpty()
                val charm = d.getLong("charmAdded") ?: 0L
                if (other.isNotBlank() && other != myUid && charm > 0L) {
                    sentTotals[other] = (sentTotals[other] ?: 0L) + charm
                }
            }
            sentTotals.forEach { (other, sum) -> map[other] = maxOf(map[other] ?: 0L, sum) }

            val recv = db.collection("giftEvents").whereEqualTo("receiverUid", myUid).get().await()
            val recvTotals = mutableMapOf<String, Long>()
            for (d in recv.documents) {
                val other = d.getString("senderUid").orEmpty()
                val charm = d.getLong("charmAdded") ?: 0L
                if (other.isNotBlank() && other != myUid && charm > 0L) {
                    recvTotals[other] = (recvTotals[other] ?: 0L) + charm
                }
            }
            recvTotals.forEach { (other, sum) -> map[other] = maxOf(map[other] ?: 0L, sum) }
        }
        map
    }.getOrDefault(emptyMap())

    suspend fun sendRibbonRequest(
        account: UserAccount,
        target: PublicProfile,
        tokenItem: ShopCatalogEntry,
        guardPoints: Long,
        ribbonLabel: String = "BFF"
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        if (guardPoints < ZyroDomainRules.RIBBON_MIN_GUARD_POINTS) {
            throw IllegalStateException("Need at least ${ZyroDomainRules.RIBBON_MIN_GUARD_POINTS} guard points with ${target.displayName} (current: $guardPoints).")
        }
        val cleanLabel = ribbonLabel.trim().ifBlank { "BFF" }.take(10)
        val now = System.currentTimeMillis()
        val reqId = "rib_${uid.take(8)}_${target.userId.take(8)}_$now"
        val doc = CpRequestDoc(
            id = reqId,
            kind = "RIBBON_REQUEST",
            status = "PENDING",
            fromUid = uid,
            fromZyroId = account.zyroId,
            fromName = account.displayName,
            fromAvatar = account.avatarEmoji,
            fromDpUri = account.customDpUri,
            toUid = target.userId,
            toZyroId = target.zyroId,
            toName = target.displayName,
            toAvatar = target.avatarEmoji,
            toDpUri = target.customDpUri,
            ringItemId = tokenItem.id,
            ringName = "$cleanLabel · ${tokenItem.name}",
            ringPrice = tokenItem.price,
            ringCharm = SocialCatalog.tokenCharmFor(tokenItem.price),
            guardPointsAtSend = guardPoints,
            charmGrantedOnce = false,
            createdAtMs = now,
            updatedAtMs = now
        )
        db.collection("cpRequests").document(reqId).set(doc).await()
    }

    suspend fun sendCpRingRequest(
        account: UserAccount,
        target: PublicProfile,
        ringItem: ShopCatalogEntry,
        guardPoints: Long
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        if (account.cpPartnerZyroId.isNotBlank()) {
            throw IllegalStateException("You already have a CP partner. Divorce first before sending a new ring.")
        }
        if (guardPoints < RING_MIN_GUARD_POINTS) {
            throw IllegalStateException("Need at least $RING_MIN_GUARD_POINTS guard points with ${target.displayName} (current: $guardPoints).")
        }
        val existingPending = db.collection("cpRequests")
            .whereEqualTo("fromUid", uid)
            .whereEqualTo("ringItemId", ringItem.id)
            .whereEqualTo("status", "PENDING")
            .get().await()
        if (!existingPending.isEmpty) {
            throw IllegalStateException("This ring already has a Pending CP request.")
        }
        val now = System.currentTimeMillis()
        val reqId = "cp_${uid.take(8)}_${target.userId.take(8)}_$now"
        val doc = CpRequestDoc(
            id = reqId,
            kind = "CP_REQUEST",
            status = "PENDING",
            fromUid = uid,
            fromZyroId = account.zyroId,
            fromName = account.displayName,
            fromAvatar = account.avatarEmoji,
            fromDpUri = account.customDpUri,
            toUid = target.userId,
            toZyroId = target.zyroId,
            toName = target.displayName,
            toAvatar = target.avatarEmoji,
            toDpUri = target.customDpUri,
            ringItemId = ringItem.id,
            ringName = ringItem.name,
            ringPrice = ringItem.price,
            ringCharm = SocialCatalog.ringCharmFor(ringItem.price),
            guardPointsAtSend = guardPoints,
            charmGrantedOnce = false,
            createdAtMs = now,
            updatedAtMs = now
        )
        db.collection("cpRequests").document(reqId).set(doc).await()
    }

    suspend fun respondCpRingRequest(account: UserAccount, req: CpRequestDoc, accept: Boolean): Result<String> = runCatching {
        val uid = requireUid()
        if (req.toUid != uid) throw IllegalStateException("Only the recipient can respond to this request.")
        val reqRef = db.collection("cpRequests").document(req.id)
        val fromRef = db.collection("users").document(req.fromUid)
        val toRef = db.collection("users").document(req.toUid)
        val fromPub = db.collection("publicProfiles").document(req.fromUid)
        val toPub = db.collection("publicProfiles").document(req.toUid)

        db.runTransaction { tx ->
            val snap = tx.get(reqRef)
            if (!snap.exists()) throw IllegalStateException("Request not found.")
            if (snap.getString("status") != "PENDING") throw IllegalStateException("Already handled.")
            if (!accept) {
                tx.update(reqRef, mapOf("status" to "REJECTED", "updatedAtMs" to System.currentTimeMillis()))
                return@runTransaction
            }
            if (req.kind == "DIVORCE_REQUEST") {
                tx.update(fromRef, mapOf("cpPartnerZyroId" to "", "cpPartnerName" to "", "cpRingName" to "", "updatedAt" to FieldValue.serverTimestamp()))
                tx.update(toRef, mapOf("cpPartnerZyroId" to "", "cpPartnerName" to "", "cpRingName" to "", "updatedAt" to FieldValue.serverTimestamp()))
                tx.set(fromPub, mapOf("cpPartnerName" to "", "cpRingName" to "", "updatedAt" to FieldValue.serverTimestamp()), com.google.firebase.firestore.SetOptions.merge())
                tx.set(toPub, mapOf("cpPartnerName" to "", "cpRingName" to "", "updatedAt" to FieldValue.serverTimestamp()), com.google.firebase.firestore.SetOptions.merge())
                tx.update(reqRef, mapOf("status" to "ACCEPTED", "updatedAtMs" to System.currentTimeMillis()))
                return@runTransaction
            }
            if (req.kind == "RIBBON_REQUEST") {
                val fromSnap = tx.get(fromRef)
                val toSnap = tx.get(toRef)
                if (!fromSnap.exists() || !toSnap.exists()) throw IllegalStateException("Account missing.")
                val fromBagRaw = (fromSnap.get("backpackEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val toBagRaw = (toSnap.get("backpackEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val tokenKey = "${ZyroDomainRules.SHOP_TOKEN_PREFIX}${req.ringItemId}"
                val parsedFrom = ZyroCatalog.parseBackpack(fromBagRaw).toMutableMap()
                val qty = parsedFrom[tokenKey] ?: 0
                if (qty > 0) {
                    if (qty == 1) parsedFrom.remove(tokenKey) else parsedFrom[tokenKey] = qty - 1
                }
                val ribLabel = req.ringName.substringBefore(" ·").ifBlank { "BFF" }.take(8)
                val nextFromRaw = parsedFrom.entries.map { "${it.key}:${it.value}" }
                    .filterNot { it.startsWith("${ZyroDomainRules.RIBBON_LINK_PREFIX}${req.toUid}=") } +
                    "${ZyroDomainRules.RIBBON_LINK_PREFIX}${req.toUid}=$ribLabel"
                val nextToRaw = toBagRaw
                    .filterNot { it.startsWith("${ZyroDomainRules.RIBBON_LINK_PREFIX}${req.fromUid}=") } +
                    "${ZyroDomainRules.RIBBON_LINK_PREFIX}${req.fromUid}=$ribLabel"
                val charmGain = req.ringCharm.coerceAtLeast(0L)
                val nextToCharm = ((toSnap.get("chancePoints") as? Number)?.toLong() ?: 0L) + charmGain

                tx.update(fromRef, mapOf(
                    "backpackEntries" to nextFromRaw.takeLast(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
                tx.update(toRef, mapOf(
                    "backpackEntries" to nextToRaw.takeLast(60),
                    "chancePoints" to nextToCharm,
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
                tx.set(toPub, mapOf("chancePoints" to nextToCharm, "updatedAt" to FieldValue.serverTimestamp()), com.google.firebase.firestore.SetOptions.merge())
                tx.update(reqRef, mapOf("status" to "ACCEPTED", "charmGrantedOnce" to true, "updatedAtMs" to System.currentTimeMillis()))
                return@runTransaction
            }
            val fromSnap = tx.get(fromRef)
            val toSnap = tx.get(toRef)
            if (!fromSnap.exists() || !toSnap.exists()) throw IllegalStateException("Account missing.")
            val fromCp = fromSnap.getString("cpPartnerZyroId").orEmpty()
            val toCp = toSnap.getString("cpPartnerZyroId").orEmpty()
            if (fromCp.isNotBlank() || toCp.isNotBlank()) {
                throw IllegalStateException("One of the users already has a CP partner.")
            }
            val fromBagRaw = (fromSnap.get("backpackEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val ringKey = "${ZyroDomainRules.SHOP_RING_PREFIX}${req.ringItemId}"
            val parsedBag = ZyroCatalog.parseBackpack(fromBagRaw).toMutableMap()
            val qty = parsedBag[ringKey] ?: 0
            if (qty <= 0) throw IllegalStateException("Ring is no longer in sender's Backpack.")
            if (qty == 1) parsedBag.remove(ringKey) else parsedBag[ringKey] = qty - 1
            val nextBag = parsedBag.entries.map { "${it.key}:${it.value}" }

            val charmGain = req.ringCharm.coerceAtLeast(0L)
            val nextToCharm = ((toSnap.get("chancePoints") as? Number)?.toLong() ?: 0L) + charmGain

            tx.update(fromRef, mapOf(
                "backpackEntries" to nextBag,
                "cpPartnerZyroId" to toSnap.getString("zyroId").orEmpty(),
                "cpPartnerName" to toSnap.getString("displayName").orEmpty(),
                "cpRingName" to req.ringName,
                "updatedAt" to FieldValue.serverTimestamp()
            ))
            tx.update(toRef, mapOf(
                "chancePoints" to nextToCharm,
                "cpPartnerZyroId" to fromSnap.getString("zyroId").orEmpty(),
                "cpPartnerName" to fromSnap.getString("displayName").orEmpty(),
                "cpRingName" to req.ringName,
                "updatedAt" to FieldValue.serverTimestamp()
            ))
            tx.set(fromPub, mapOf("cpPartnerName" to toSnap.getString("displayName").orEmpty(), "cpRingName" to req.ringName, "updatedAt" to FieldValue.serverTimestamp()), com.google.firebase.firestore.SetOptions.merge())
            tx.set(toPub, mapOf("cpPartnerName" to fromSnap.getString("displayName").orEmpty(), "cpRingName" to req.ringName, "chancePoints" to nextToCharm, "updatedAt" to FieldValue.serverTimestamp()), com.google.firebase.firestore.SetOptions.merge())
            tx.update(reqRef, mapOf("status" to "ACCEPTED", "charmGrantedOnce" to true, "updatedAtMs" to System.currentTimeMillis()))
        }.await()

        when {
            !accept && req.kind == "DIVORCE_REQUEST" -> "Divorce request rejected — you stay CP!"
            !accept && req.kind == "RIBBON_REQUEST" -> "Ribbon request rejected."
            !accept -> "CP Ring request rejected. Ring returned to sender's Backpack."
            req.kind == "DIVORCE_REQUEST" -> "Divorce accepted. CP status ended mutually."
            req.kind == "RIBBON_REQUEST" -> "Ribbon linked with ${req.fromName}! Sit side-by-side in a room to show it!"
            else -> "You and ${req.fromName} are now CP! +${"%,d".format(req.ringCharm)} Charm granted once."
        }
    }

    suspend fun sendDivorceRequest(account: UserAccount, partner: PublicProfile): Result<Unit> = runCatching {
        val uid = requireUid()
        if (account.cpPartnerZyroId.isBlank()) throw IllegalStateException("You don't have a CP partner right now.")
        val now = System.currentTimeMillis()
        val reqId = "div_${uid.take(8)}_${partner.userId.take(8)}_$now"
        val doc = CpRequestDoc(
            id = reqId,
            kind = "DIVORCE_REQUEST",
            status = "PENDING",
            fromUid = uid,
            fromZyroId = account.zyroId,
            fromName = account.displayName,
            fromAvatar = account.avatarEmoji,
            fromDpUri = account.customDpUri,
            toUid = partner.userId,
            toZyroId = partner.zyroId,
            toName = partner.displayName,
            toAvatar = partner.avatarEmoji,
            toDpUri = partner.customDpUri,
            createdAtMs = now,
            updatedAtMs = now
        )
        db.collection("cpRequests").document(reqId).set(doc).await()
    }

    // =========================================================================
    // PART 8: OWNER PANEL FULL CONTROL & IMMUTABLE AUDIT LOG
    // =========================================================================

    fun observeOwnerAuditLogs(): Flow<List<OwnerAuditLogDoc>> =
        db.collection("ownerAuditLogs")
            .orderBy("createdAtMs", Query.Direction.DESCENDING)
            .limit(80)
            .snapshots()
            .map { snap -> snap.toObjects(OwnerAuditLogDoc::class.java) }
            .catch { emit(emptyList()) }

    fun observeRoomReports(): Flow<List<RoomReportDoc>> =
        db.collection("roomReports")
            .orderBy("createdAtMs", Query.Direction.DESCENDING)
            .limit(50)
            .snapshots()
            .map { snap -> snap.toObjects(RoomReportDoc::class.java) }
            .catch { emit(emptyList()) }

    suspend fun recordOwnerAuditLog(
        actorZyroId: String,
        action: String,
        targetType: String,
        targetId: String,
        targetLabel: String,
        detail: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val id = "own_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        runCatching {
            db.collection("ownerAuditLogs").document(id).set(
                OwnerAuditLogDoc(
                    id = id,
                    actorUid = uid,
                    actorZyroId = actorZyroId,
                    action = action.take(60),
                    targetType = targetType.take(24),
                    targetId = targetId.take(128),
                    targetLabel = targetLabel.take(60),
                    detail = detail.take(240),
                    createdAtMs = System.currentTimeMillis()
                )
            ).await()
        }
    }

    suspend fun ownerSearchUserByZyroId(zyroId: String): Result<UserAccount?> = runCatching {
        val clean = zyroId.trim().uppercase(Locale.US)
        val pub = db.collection("publicProfiles").whereEqualTo("zyroId", clean).limit(1).get().await()
        val uid = pub.documents.firstOrNull()?.id ?: return@runCatching null
        db.collection("users").document(uid).get().await().toObject(UserAccount::class.java)
    }

    suspend fun ownerLoadBannedUsers(): Result<List<UserAccount>> = runCatching {
        db.collection("users").get().await()
            .toObjects(UserAccount::class.java)
            .filter { it.disabled || it.banStatus != "NONE" }
    }

    suspend fun ownerBanUser(
        actorZyroId: String,
        targetZyroId: String,
        durationMs: Long?, // null = PERMANENT
        reason: String
    ): Result<Unit> = runCatching {
        val clean = targetZyroId.trim().uppercase(Locale.US)
        val target = ownerSearchUserByZyroId(clean).getOrNull() ?: throw IllegalStateException("User $clean not found.")
        val appOwnerUid = getAppOwnerUid()
        if (target.userId == appOwnerUid || target.userId == auth.currentUser?.uid) {
            throw IllegalStateException("App owner ID can never be banned.")
        }
        val untilMs = if (durationMs == null || durationMs <= 0L) 0L else System.currentTimeMillis() + durationMs
        val status = if (durationMs == null || durationMs <= 0L) "PERMANENT" else "TIMED"
        db.collection("users").document(target.userId).update(
            mapOf(
                "banStatus" to status,
                "banReason" to reason.trim().take(280),
                "banUntilMs" to untilMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        recordOwnerAuditLog(actorZyroId, "BAN_USER", "USER", target.userId, clean, "$status • $reason")
    }

    suspend fun ownerUnbanUser(actorZyroId: String, targetZyroId: String): Result<Unit> = runCatching {
        val clean = targetZyroId.trim().uppercase(Locale.US)
        val target = ownerSearchUserByZyroId(clean).getOrNull() ?: throw IllegalStateException("User $clean not found.")
        db.collection("users").document(target.userId).update(
            mapOf(
                "banStatus" to "NONE",
                "banReason" to "",
                "banUntilMs" to 0L,
                "disabled" to false,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        recordOwnerAuditLog(actorZyroId, "UNBAN_USER", "USER", target.userId, clean, "Unbanned and re-enabled ID")
    }

    suspend fun ownerToggleDisabled(actorZyroId: String, targetZyroId: String, disable: Boolean, reason: String): Result<Unit> = runCatching {
        val clean = targetZyroId.trim().uppercase(Locale.US)
        val target = ownerSearchUserByZyroId(clean).getOrNull() ?: throw IllegalStateException("User $clean not found.")
        val appOwnerUid = getAppOwnerUid()
        if (disable && (target.userId == appOwnerUid || target.userId == auth.currentUser?.uid)) {
            throw IllegalStateException("App owner ID can never be disabled.")
        }
        db.collection("users").document(target.userId).update(
            mapOf("disabled" to disable, "banReason" to if (disable) reason.take(280) else "", "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        recordOwnerAuditLog(actorZyroId, if (disable) "DISABLE_USER" else "ENABLE_USER", "USER", target.userId, clean, reason.ifBlank { "Toggled disabled=$disable" })
    }

    suspend fun ownerGrantAsset(
        actorZyroId: String,
        targetZyroId: String,
        assetKind: String, // "FRAME", "RING", "TITLE"
        assetValue: String,
        durationDays: Int
    ): Result<Unit> = runCatching {
        val clean = targetZyroId.trim().uppercase(Locale.US)
        val target = ownerSearchUserByZyroId(clean).getOrNull() ?: throw IllegalStateException("User $clean not found.")
        val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        when (assetKind) {
            "FRAME" -> {
                val nextOwned = (target.ownedItemIds + assetValue).distinct()
                val expMs = System.currentTimeMillis() + durationDays.coerceIn(1, 365) * 86_400_000L
                val nextBag = ZyroDomainRules.upsertFrameExpiryEntry(target.backpackEntries, assetValue, expMs)
                updates["ownedItemIds"] = nextOwned
                updates["backpackEntries"] = nextBag
            }
            "RING" -> {
                updates["backpackEntries"] = ZyroCatalog.addBackpackItem(target.backpackEntries, "${ZyroDomainRules.SHOP_RING_PREFIX}$assetValue", 1)
            }
            "TITLE" -> {
                updates["activeTitle"] = assetValue.take(60)
                updates["ownedTitles"] = (target.ownedTitles + assetValue.take(60)).distinct()
            }
        }
        db.collection("users").document(target.userId).update(updates).await()
        recordOwnerAuditLog(actorZyroId, "GRANT_$assetKind", "ECONOMY", target.userId, clean, "$assetValue (${durationDays}d)")
    }

    suspend fun ownerBlockOrReopenRoom(
        actorZyroId: String,
        roomId: String,
        blockPermanent: Boolean,
        durationMs: Long?,
        reopen: Boolean
    ): Result<Unit> = runCatching {
        val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        if (reopen) {
            updates["closedByOwner"] = false
            updates["blockedPermanently"] = false
            updates["blockedUntilMs"] = 0L
        } else {
            updates["closedByOwner"] = true
            updates["blockedPermanently"] = blockPermanent
            updates["blockedUntilMs"] = if (!blockPermanent && durationMs != null && durationMs > 0L) System.currentTimeMillis() + durationMs else 0L
            updates["seatOccupantEntries"] = emptyList<String>()
            updates["musicPlaying"] = false
        }
        db.collection("rooms").document(roomId).update(updates).await()
        recordOwnerAuditLog(actorZyroId, if (reopen) "ROOM_REOPEN" else "ROOM_BLOCK", "ROOM", roomId, roomId, if (reopen) "Reopened" else if (blockPermanent) "Blocked permanently" else "Blocked timed")
    }

    suspend fun ownerClearRoomFields(actorZyroId: String, roomId: String, clearChat: Boolean): Result<Unit> = runCatching {
        db.collection("rooms").document(roomId).update(
            mapOf(
                "title" to "Room Cleared",
                "roomDpUri" to "",
                "announcement" to "",
                "musicTitle" to "",
                "musicStreamUrl" to "",
                "musicPlaying" to false,
                "musicQueueEntries" to emptyList<String>(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        if (clearChat) {
            val msgs = db.collection("rooms").document(roomId).collection("messages").get().await().documents
            for (m in msgs) runCatching { m.reference.delete().await() }
        }
        recordOwnerAuditLog(actorZyroId, "ROOM_CLEAR", "ROOM", roomId, roomId, "Cleared name/photo/announcement/music${if (clearChat) "/chat" else ""}")
    }

    suspend fun ownerDeleteMoment(actorZyroId: String, postId: String): Result<Unit> = runCatching {
        db.collection("movements").document(postId).delete().await()
        recordOwnerAuditLog(actorZyroId, "DELETE_MOMENT", "MOMENT", postId, postId, "Deleted moment post")
    }

    suspend fun ownerDeleteRoomPhoto(actorZyroId: String, roomId: String, photoId: String): Result<Unit> = runCatching {
        db.collection("rooms").document(roomId).collection("photos").document(photoId).delete().await()
        recordOwnerAuditLog(actorZyroId, "DELETE_CHAT_PHOTO", "REPORT", photoId, roomId, "Deleted chat photo $photoId")
    }

    suspend fun ownerResolveRoomReport(actorZyroId: String, reportId: String, status: String, note: String): Result<Unit> = runCatching {
        db.collection("roomReports").document(reportId).update(
            mapOf("status" to status, "resolutionNote" to note.take(200))
        ).await()
        recordOwnerAuditLog(actorZyroId, "REPORT_ACT", "REPORT", reportId, status, note)
    }

    suspend fun ownerResolveUserReport(actorZyroId: String, reportId: String, status: String): Result<Unit> = runCatching {
        db.collection("reports").document(reportId).update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        recordOwnerAuditLog(actorZyroId, "USER_REPORT_ACT", "REPORT", reportId, status, "Updated report status")
    }
}
