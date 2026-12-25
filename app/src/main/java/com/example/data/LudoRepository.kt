package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

class LudoRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = FirebaseAuth.getInstance()
    )
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars.random() }.joinToString("")
    }

    fun observeMatch(matchId: String): Flow<LudoMatchDoc?> = callbackFlow {
        val reg = db.collection("ludoMatches").document(matchId)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snap?.toObject(LudoMatchDoc::class.java))
            }
        awaitClose { reg.remove() }
    }

    fun observeOpenMatches(maxPlayers: Int): Flow<List<LudoMatchDoc>> = callbackFlow {
        val reg = db.collection("ludoMatches")
            .whereEqualTo("status", "LOBBY")
            .whereEqualTo("maxPlayers", maxPlayers)
            .limit(20)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snap?.documents?.mapNotNull { it.toObject(LudoMatchDoc::class.java) }.orEmpty())
            }
        awaitClose { reg.remove() }
    }

    fun observeEmotes(matchId: String): Flow<List<LudoEmoteDoc>> = callbackFlow {
        val reg = db.collection("ludoMatches").document(matchId)
            .collection("emotes")
            .orderBy("createdAtMs", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snap?.documents?.mapNotNull { it.toObject(LudoEmoteDoc::class.java) }.orEmpty())
            }
        awaitClose { reg.remove() }
    }

    fun observeHistory(uid: String): Flow<List<LudoHistoryEntry>> = callbackFlow {
        val reg = db.collection("ludoHistory").document(uid)
            .collection("matches")
            .orderBy("finishedAtMs", Query.Direction.DESCENDING)
            .limit(25)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snap?.documents?.mapNotNull { it.toObject(LudoHistoryEntry::class.java) }.orEmpty())
            }
        awaitClose { reg.remove() }
    }

    suspend fun createMatch(account: UserAccount, maxPlayers: Int): Result<LudoMatchDoc> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Please sign in first."))
            val safeMax = if (maxPlayers == 2) 2 else 4
            val matchId = "ludo_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val roomCode = generateRoomCode()
            val seat = LudoSeat(
                uid = uid,
                zyroId = account.zyroId,
                displayName = account.displayName.ifBlank { "Player" }.take(28),
                avatarEmoji = account.avatarEmoji.ifBlank { "👑" },
                dpUri = account.customDpUri.take(260),
                color = LudoRules.assignColor(safeMax, 0),
                ready = true,
                tokens = listOf(-1, -1, -1, -1)
            )
            val data = mapOf(
                "roomCode" to roomCode,
                "hostUid" to uid,
                "status" to "LOBBY",
                "maxPlayers" to safeMax,
                "playerUids" to listOf(uid),
                "seats" to listOf(seatToMap(seat)),
                "currentTurnUid" to uid,
                "diceValue" to 0,
                "awaitingMove" to false,
                "consecutiveSixes" to 0,
                "moveNumber" to 0L,
                "turnDeadlineMs" to 0L,
                "winners" to emptyList<String>(),
                "removedUids" to emptyList<String>(),
                "missedTurns" to emptyMap<String, Long>(),
                "playerHeartbeats" to mapOf(uid to System.currentTimeMillis()),
                "micOnUids" to emptyList<String>(),
                "rematchUids" to emptyList<String>(),
                "lastEvent" to "CREATED",
                "lastEventUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("ludoMatches").document(matchId).set(data).await()
            val created = db.collection("ludoMatches").document(matchId).get().await()
                .toObject(LudoMatchDoc::class.java)
                ?: LudoMatchDoc(id = matchId, roomCode = roomCode, hostUid = uid, maxPlayers = safeMax, playerUids = listOf(uid), seats = listOf(seat))
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun findActiveMatchForReconnect(uid: String): LudoMatchDoc? {
        return try {
            val snap = db.collection("ludoMatches")
                .whereEqualTo("status", "ACTIVE")
                .whereArrayContains("playerUids", uid)
                .limit(1)
                .get()
                .await()
            val doc = snap.documents.firstOrNull()?.toObject(LudoMatchDoc::class.java) ?: return null
            val lastBeat = doc.playerHeartbeats[uid] ?: 0L
            if (lastBeat == 0L || System.currentTimeMillis() - lastBeat <= LudoRules.RECONNECT_GRACE_MS) doc else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun quickMatch(account: UserAccount, maxPlayers: Int): Result<LudoMatchDoc> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Please sign in first."))
            val safeMax = if (maxPlayers == 2) 2 else 4
            val existing = db.collection("ludoMatches")
                .whereEqualTo("status", "LOBBY")
                .whereEqualTo("maxPlayers", safeMax)
                .limit(10)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(LudoMatchDoc::class.java) }
                .firstOrNull { uid in it.playerUids || it.playerUids.size < it.maxPlayers }

            if (existing != null) {
                joinMatchById(account, existing.id)
            } else {
                createMatch(account, safeMax)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun joinByCode(account: UserAccount, code: String): Result<LudoMatchDoc> {
        return try {
            val clean = code.trim().uppercase()
            if (clean.length < 4) return Result.failure(IllegalArgumentException("Enter a valid 6-character room code."))
            val snap = db.collection("ludoMatches")
                .whereEqualTo("roomCode", clean)
                .whereEqualTo("status", "LOBBY")
                .limit(1)
                .get()
                .await()
            val match = snap.documents.firstOrNull()?.toObject(LudoMatchDoc::class.java)
                ?: return Result.failure(IllegalStateException("No open Ludo room found for code $clean."))
            joinMatchById(account, match.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun joinMatchById(account: UserAccount, matchId: String): Result<LudoMatchDoc> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Please sign in first."))
            val ref = db.collection("ludoMatches").document(matchId)
            var joined: LudoMatchDoc? = null
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                val match = snap.toObject(LudoMatchDoc::class.java)
                    ?: throw IllegalStateException("Match not found.")
                if (match.status != "LOBBY") {
                    if (uid in match.playerUids) {
                        joined = match
                        return@runTransaction
                    }
                    throw IllegalStateException("This match has already started.")
                }
                if (uid in match.playerUids) {
                    joined = match
                    return@runTransaction
                }
                if (match.playerUids.size >= match.maxPlayers) {
                    throw IllegalStateException("Room is full (${match.maxPlayers}/${match.maxPlayers}).")
                }
                val usedColors = match.seats.map { it.color }.toSet()
                val palette = if (match.maxPlayers == 2) LudoRules.COLORS_2P else LudoRules.COLORS_4P
                val freeColor = palette.firstOrNull { it !in usedColors } ?: LudoRules.assignColor(match.maxPlayers, match.seats.size)
                val newSeat = LudoSeat(
                    uid = uid,
                    zyroId = account.zyroId,
                    displayName = account.displayName.ifBlank { "Player" }.take(28),
                    avatarEmoji = account.avatarEmoji.ifBlank { "👑" },
                    dpUri = account.customDpUri.take(260),
                    color = freeColor,
                    ready = false,
                    tokens = listOf(-1, -1, -1, -1)
                )
                val nextSeats = match.seats + newSeat
                val nextUids = match.playerUids + uid
                tx.update(
                    ref,
                    mapOf(
                        "playerUids" to nextUids,
                        "seats" to nextSeats.map(::seatToMap),
                        "playerHeartbeats.$uid" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                joined = match.copy(playerUids = nextUids, seats = nextSeats)
            }.await()
            Result.success(joined ?: throw IllegalStateException("Could not join match."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleReady(matchId: String): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
            val ref = db.collection("ludoMatches").document(matchId)
            db.runTransaction { tx ->
                val match = tx.get(ref).toObject(LudoMatchDoc::class.java) ?: return@runTransaction
                if (match.status != "LOBBY") return@runTransaction
                val nextSeats = match.seats.map { if (it.uid == uid) it.copy(ready = !it.ready) else it }
                tx.update(ref, mapOf("seats" to nextSeats.map(::seatToMap), "updatedAt" to FieldValue.serverTimestamp()))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun startMatch(matchId: String): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
            val ref = db.collection("ludoMatches").document(matchId)
            db.runTransaction { tx ->
                val match = tx.get(ref).toObject(LudoMatchDoc::class.java)
                    ?: throw IllegalStateException("Match not found.")
                if (match.hostUid != uid) throw IllegalStateException("Only the host can start the match.")
                if (match.playerUids.size < 2) throw IllegalStateException("Need at least 2 real players to start.")
                if (match.seats.any { !it.ready && it.uid != match.hostUid }) {
                    throw IllegalStateException("All players must tap Ready first.")
                }
                tx.update(
                    ref,
                    mapOf(
                        "status" to "ACTIVE",
                        "currentTurnUid" to match.seats.first().uid,
                        "turnDeadlineMs" to (System.currentTimeMillis() + LudoRules.TURN_DURATION_MS),
                        "lastEvent" to "STARTED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun leaveLobby(matchId: String): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val ref = db.collection("ludoMatches").document(matchId)
            db.runTransaction { tx ->
                val match = tx.get(ref).toObject(LudoMatchDoc::class.java) ?: return@runTransaction
                if (match.status != "LOBBY") return@runTransaction
                val nextSeats = match.seats.filterNot { it.uid == uid }
                val nextUids = match.playerUids.filterNot { it == uid }
                if (nextUids.isEmpty() || uid == match.hostUid) {
                    tx.update(ref, mapOf("status" to "CLOSED", "playerUids" to nextUids, "seats" to nextSeats.map(::seatToMap), "updatedAt" to FieldValue.serverTimestamp()))
                } else {
                    tx.update(ref, mapOf("playerUids" to nextUids, "seats" to nextSeats.map(::seatToMap), "updatedAt" to FieldValue.serverTimestamp()))
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendHeartbeat(matchId: String, micOn: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        runCatching {
            val updates = mutableMapOf<String, Any>(
                "playerHeartbeats.$uid" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp(),
                "micOnUids" to if (micOn) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
            )
            db.collection("ludoMatches").document(matchId).update(updates).await()
        }
    }

    suspend fun requestRematch(matchId: String) {
        val uid = auth.currentUser?.uid ?: return
        runCatching {
            db.collection("ludoMatches").document(matchId)
                .update("rematchUids", FieldValue.arrayUnion(uid), "updatedAt", FieldValue.serverTimestamp())
                .await()
        }
    }

    suspend fun sendEmote(matchId: String, account: UserAccount, text: String) {
        val uid = auth.currentUser?.uid ?: return
        val clean = text.trim().take(80)
        if (clean.isEmpty()) return
        runCatching {
            db.collection("ludoMatches").document(matchId)
                .collection("emotes")
                .add(
                    mapOf(
                        "senderUid" to uid,
                        "senderName" to account.displayName.take(24).ifBlank { "Player" },
                        "text" to clean,
                        "createdAtMs" to System.currentTimeMillis()
                    )
                ).await()
        }
    }

    suspend fun rollDiceServer(serverBaseUrl: String, matchId: String, expectedMoveNumber: Long): Result<JSONObject> =
        postLudoApi(serverBaseUrl, "/ludo/roll", JSONObject().apply {
            put("matchId", matchId)
            put("expectedMoveNumber", expectedMoveNumber)
        })

    suspend fun moveTokenServer(serverBaseUrl: String, matchId: String, tokenIndex: Int, expectedMoveNumber: Long): Result<JSONObject> =
        postLudoApi(serverBaseUrl, "/ludo/move", JSONObject().apply {
            put("matchId", matchId)
            put("tokenIndex", tokenIndex)
            put("expectedMoveNumber", expectedMoveNumber)
        })

    suspend fun triggerTimeoutServer(serverBaseUrl: String, matchId: String): Result<JSONObject> =
        postLudoApi(serverBaseUrl, "/ludo/timeout", JSONObject().apply {
            put("matchId", matchId)
        })

    private suspend fun postLudoApi(baseUrl: String, endpoint: String, body: JSONObject): Result<JSONObject> =
        withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: return@withContext Result.failure(IllegalStateException("Sign in required."))
                val idToken = user.getIdToken(false).await().token
                    ?: return@withContext Result.failure(IllegalStateException("Could not get auth token."))
                val cleanBase = baseUrl.trim().trimEnd('/')
                if (cleanBase.isBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException("Ludo server URL is not configured. Deploy Cloud Functions to enable server-verified dice.")
                    )
                }
                val req = Request.Builder()
                    .url("$cleanBase$endpoint")
                    .header("Authorization", "Bearer $idToken")
                    .post(body.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    val json = runCatching { JSONObject(raw) }.getOrNull() ?: JSONObject()
                    if (!resp.isSuccessful) {
                        val errMsg = json.optString("error").ifBlank { "Server returned HTTP ${resp.code}. Ensure Ludo Cloud Functions are deployed." }
                        return@withContext Result.failure(IllegalStateException(errMsg))
                    }
                    Result.success(json)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(IllegalStateException("Ludo server unreachable: ${e.localizedMessage ?: "check Cloud Functions deployment."}"))
            }
        }

    private fun seatToMap(seat: LudoSeat): Map<String, Any> = mapOf(
        "uid" to seat.uid,
        "zyroId" to seat.zyroId,
        "displayName" to seat.displayName,
        "avatarEmoji" to seat.avatarEmoji,
        "dpUri" to seat.dpUri,
        "color" to seat.color,
        "ready" to seat.ready,
        "tokens" to seat.tokens
    )
}
