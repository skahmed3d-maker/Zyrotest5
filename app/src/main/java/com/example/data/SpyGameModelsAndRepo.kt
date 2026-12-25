package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

@Keep
@IgnoreExtraProperties
data class SpyPlayerEntry(
    val uid: String = "",
    val name: String = "",
    val zyroId: String = "",
    val avatarEmoji: String = "🕵️",
    val customDpUri: String = "",
    val equippedFrameId: String = "",
    val isVip: Boolean = false
) {
    fun toCompactString(): String = listOf(
        uid.replace("|", ""),
        name.replace("|", "").take(20),
        zyroId.replace("|", "").take(16),
        avatarEmoji.replace("|", "").take(8),
        customDpUri.replace("|", ""),
        equippedFrameId.replace("|", "").take(40),
        if (isVip) "1" else "0"
    ).joinToString("|")

    companion object {
        fun fromCompact(raw: String): SpyPlayerEntry? {
            val parts = raw.split("|")
            if (parts.size < 4 || parts[0].isBlank()) return null
            return SpyPlayerEntry(
                uid = parts[0],
                name = parts.getOrNull(1).orEmpty().ifBlank { "Player" },
                zyroId = parts.getOrNull(2).orEmpty(),
                avatarEmoji = parts.getOrNull(3).orEmpty().ifBlank { "🕵️" },
                customDpUri = parts.getOrNull(4).orEmpty(),
                equippedFrameId = parts.getOrNull(5).orEmpty(),
                isVip = parts.getOrNull(6) == "1"
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class SpyRoomDoc(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val phase: String = "LOBBY", // LOBBY, CLUE, VOTE, REVEAL, RESULT
    val roundNumber: Int = 1,
    val pairIndex: Int = -1,
    val playerUids: List<String> = emptyList(),
    val playerEntries: List<String> = emptyList(),
    val eliminatedUids: List<String> = emptyList(),
    val turnOrder: List<String> = emptyList(),
    val currentTurnIndex: Int = 0,
    val currentSpeakerUid: String = "",
    val turnEndsAtMs: Long = 0L,
    val voteEndsAtMs: Long = 0L,
    val votes: Map<String, String> = emptyMap(), // voterUid -> targetUid
    val lastEliminatedUid: String = "",
    val lastEliminatedName: String = "",
    val lastEliminatedWasSpy: Boolean? = null,
    val lastVoteNote: String = "",
    val winner: String = "", // "", "CIVILIANS", "SPY"
    val revealedSpyUid: String = "",
    val revealedSpyName: String = "",
    val revealedCivilianWord: String = "",
    val revealedSpyWord: String = "",
    val minPlayers: Int = 4,
    val maxPlayers: Int = 8,
    val lockedSeats: List<Int> = emptyList(),
    val kickedUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun players(): List<SpyPlayerEntry> = playerEntries.mapNotNull { SpyPlayerEntry.fromCompact(it) }
    fun aliveUids(): List<String> = playerUids.filter { it !in eliminatedUids }
    fun effectiveMaxPlayers(): Int = (maxPlayers - lockedSeats.distinct().count { it in 0 until maxPlayers }).coerceAtLeast(1)
}

@Keep
@IgnoreExtraProperties
data class SpySecretDoc(
    val uid: String = "",
    val word: String = "",
    val isSpy: Boolean = false,
    val roundNumber: Int = 1,
    val createdAt: Timestamp? = null
)

class SpyGameRepository(private val db: FirebaseFirestore) {

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) { append(chars[Random.nextInt(chars.length)]) }
        }
    }

    private fun toEntry(account: UserAccount): SpyPlayerEntry = SpyPlayerEntry(
        uid = account.userId,
        name = account.displayName.ifBlank { "Player" }.take(20),
        zyroId = account.zyroId.take(16),
        avatarEmoji = account.avatarEmoji.ifBlank { "🕵️" },
        customDpUri = account.customDpUri,
        equippedFrameId = account.equippedFrameId,
        isVip = ZyroCatalog.isUserVipActive(account)
    )

    fun observeOpenRooms(): Flow<List<SpyRoomDoc>> = flow {
        emitAll(
            db.collection("spyRooms")
                .whereEqualTo("phase", "LOBBY")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SpyRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.playerUids.size in 1 until 8 }
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(emptyList())
                }
        )
    }

    fun observeRoom(roomId: String): Flow<SpyRoomDoc?> = flow {
        if (roomId.isBlank()) {
            emit(null)
            return@flow
        }
        emitAll(
            db.collection("spyRooms").document(roomId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(SpyRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(null)
                }
        )
    }

    /**
     * Strictly per-user private word listener.
     * Firestore rules enforce `request.auth.uid == uid` and `allow list: if false`.
     */
    fun observeMySecret(roomId: String, uid: String): Flow<SpySecretDoc?> = flow {
        if (roomId.isBlank() || uid.isBlank()) {
            emit(null)
            return@flow
        }
        emitAll(
            db.collection("spyRooms").document(roomId)
                .collection("secrets").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(SpySecretDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(null)
                }
        )
    }

    suspend fun createRoom(account: UserAccount): Result<SpyRoomDoc> = try {
        require(account.userId.isNotBlank()) { "Please sign in first." }
        val code = generateRoomCode()
        val ref = db.collection("spyRooms").document(code)
        val entry = toEntry(account)
        val data = mapOf(
            "roomCode" to code,
            "hostUid" to account.userId,
            "phase" to "LOBBY",
            "roundNumber" to 1,
            "pairIndex" to -1,
            "playerUids" to listOf(account.userId),
            "playerEntries" to listOf(entry.toCompactString()),
            "eliminatedUids" to emptyList<String>(),
            "turnOrder" to emptyList<String>(),
            "currentTurnIndex" to 0,
            "currentSpeakerUid" to "",
            "turnEndsAtMs" to 0L,
            "voteEndsAtMs" to 0L,
            "votes" to emptyMap<String, String>(),
            "lastEliminatedUid" to "",
            "lastEliminatedName" to "",
            "lastEliminatedWasSpy" to null,
            "lastVoteNote" to "",
            "winner" to "",
            "revealedSpyUid" to "",
            "revealedSpyName" to "",
            "revealedCivilianWord" to "",
            "revealedSpyWord" to "",
            "minPlayers" to 4,
            "maxPlayers" to 8,
            "lockedSeats" to emptyList<Int>(),
            "kickedUids" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        ref.set(data).await()
        Result.success(
            SpyRoomDoc(
                id = code,
                roomCode = code,
                hostUid = account.userId,
                phase = "LOBBY",
                playerUids = listOf(account.userId),
                playerEntries = listOf(entry.toCompactString())
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun joinRoomByCode(account: UserAccount, rawCode: String): Result<String> = try {
        require(account.userId.isNotBlank()) { "Please sign in first." }
        val code = rawCode.trim().uppercase()
        require(code.length in 4..10) { "Enter a valid room code." }
        val ref = db.collection("spyRooms").document(code)
        val entry = toEntry(account)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (!snap.exists()) throw IllegalStateException("Room '$code' not found.")
            val phase = snap.getString("phase").orEmpty()
            val uids = (snap.get("playerUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val entries = (snap.get("playerEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val kicked = (snap.get("kickedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val lockedSeats = (snap.get("lockedSeats") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() }?.distinct() ?: emptyList()
            val maxOpenSeats = (8 - lockedSeats.count { it in 0 until 8 }).coerceAtLeast(1)
            if (account.userId in kicked) {
                throw IllegalStateException("You were removed from room $code by the Host.")
            }
            if (account.userId !in uids) {
                if (phase != "LOBBY") throw IllegalStateException("Match already started in room $code.")
                if (uids.size >= maxOpenSeats) throw IllegalStateException("No unlocked seats left in room $code (${uids.size}/$maxOpenSeats).")
                val newEntries = entries.filterNot { it.startsWith("${account.userId}|") } + entry.toCompactString()
                tx.update(
                    ref,
                    mapOf(
                        "playerUids" to uids + account.userId,
                        "playerEntries" to newEntries,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }.await()
        Result.success(code)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun quickJoin(account: UserAccount): Result<String> = try {
        require(account.userId.isNotBlank()) { "Please sign in first." }
        val openSnap = db.collection("spyRooms")
            .whereEqualTo("phase", "LOBBY")
            .limit(10)
            .get()
            .await()
        val candidate = openSnap.documents.firstOrNull { doc ->
            val uids = (doc.get("playerUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val kicked = (doc.get("kickedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val locked = (doc.get("lockedSeats") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() }?.distinct() ?: emptyList()
            val maxOpen = (8 - locked.count { it in 0 until 8 }).coerceAtLeast(1)
            account.userId !in kicked && uids.size < maxOpen && (account.userId in uids || uids.isNotEmpty())
        }
        if (candidate != null) {
            joinRoomByCode(account, candidate.id)
        } else {
            createRoom(account).map { it.roomCode }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Host starts the game with 4-8 real players.
     * Writes each player's secret word strictly into spyRooms/{roomId}/secrets/{uid}.
     * NEVER writes spyUid or words onto the public room doc during active play.
     */
    suspend fun startGame(room: SpyRoomDoc, hostUid: String): Result<Unit> = try {
        require(room.hostUid == hostUid) { "Only the host can start the game." }
        val players = room.playerUids.distinct()
        require(players.size >= 4) { "Need at least 4 real players to start (${players.size}/4)." }
        require(players.size <= 8) { "Maximum 8 players allowed." }

        val pairIdx = if (SpyWordPairs.all.size > 1) {
            var next = Random.nextInt(SpyWordPairs.all.size)
            if (next == room.pairIndex) next = (next + 1) % SpyWordPairs.all.size
            next
        } else 0
        val (civilianWord, spyWord) = SpyWordPairs.all[pairIdx]
        val spyUid = players[Random.nextInt(players.size)]
        val turnOrder = players.shuffled()
        val nowMs = System.currentTimeMillis()
        val nextRound = if (room.phase == "RESULT") room.roundNumber + 1 else room.roundNumber

        val roomRef = db.collection("spyRooms").document(room.id)
        val batch = db.batch()
        players.forEach { uid ->
            val isSpy = uid == spyUid
            val secretRef = roomRef.collection("secrets").document(uid)
            batch.set(
                secretRef,
                mapOf(
                    "uid" to uid,
                    "word" to if (isSpy) spyWord else civilianWord,
                    "isSpy" to isSpy,
                    "roundNumber" to nextRound,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.update(
            roomRef,
            mapOf(
                "phase" to "CLUE",
                "roundNumber" to nextRound,
                "pairIndex" to pairIdx,
                "eliminatedUids" to emptyList<String>(),
                "turnOrder" to turnOrder,
                "currentTurnIndex" to 0,
                "currentSpeakerUid" to turnOrder.first(),
                "turnEndsAtMs" to nowMs + 30_000L,
                "voteEndsAtMs" to 0L,
                "votes" to emptyMap<String, String>(),
                "lastEliminatedUid" to "",
                "lastEliminatedName" to "",
                "lastVoteNote" to "",
                "winner" to "",
                "revealedSpyUid" to "",
                "revealedSpyName" to "",
                "revealedCivilianWord" to "",
                "revealedSpyWord" to "",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun advanceClueTurn(roomId: String, expectedTurnIndex: Int): Result<Unit> = try {
        val ref = db.collection("spyRooms").document(roomId)
        val nowMs = System.currentTimeMillis()
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (!snap.exists()) return@runTransaction
            val phase = snap.getString("phase").orEmpty()
            if (phase != "CLUE") return@runTransaction
            val currentIdx = (snap.getLong("currentTurnIndex") ?: 0L).toInt()
            if (currentIdx != expectedTurnIndex) return@runTransaction
            val turnOrder = (snap.get("turnOrder") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val eliminated = (snap.get("eliminatedUids") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()
            val activePlayers = (snap.get("playerUids") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()

            var nextIdx = currentIdx + 1
            while (nextIdx < turnOrder.size) {
                val cand = turnOrder[nextIdx]
                if (cand in activePlayers && cand !in eliminated) break
                nextIdx++
            }
            if (nextIdx >= turnOrder.size) {
                tx.update(
                    ref,
                    mapOf(
                        "phase" to "VOTE",
                        "currentSpeakerUid" to "",
                        "turnEndsAtMs" to 0L,
                        "voteEndsAtMs" to nowMs + 30_000L,
                        "votes" to emptyMap<String, String>(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                tx.update(
                    ref,
                    mapOf(
                        "currentTurnIndex" to nextIdx,
                        "currentSpeakerUid" to turnOrder[nextIdx],
                        "turnEndsAtMs" to nowMs + 30_000L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun castVote(roomId: String, voterUid: String, targetUid: String): Result<Unit> = try {
        val ref = db.collection("spyRooms").document(roomId)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (!snap.exists() || snap.getString("phase") != "VOTE") return@runTransaction
            val eliminated = (snap.get("eliminatedUids") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()
            val uids = (snap.get("playerUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            if (voterUid !in uids || voterUid in eliminated) return@runTransaction
            if (targetUid !in uids || targetUid in eliminated || targetUid == voterUid) return@runTransaction
            val votes = ((snap.get("votes") as? Map<*, *>)?.entries?.associate {
                (it.key as? String).orEmpty() to (it.value as? String).orEmpty()
            }?.filterKeys { it.isNotBlank() } ?: emptyMap()).toMutableMap()
            votes[voterUid] = targetUid
            tx.update(
                ref,
                mapOf(
                    "votes" to votes,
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

    suspend fun tallyVotes(roomId: String): Result<Unit> = try {
        val ref = db.collection("spyRooms").document(roomId)
        val nowMs = System.currentTimeMillis()
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (!snap.exists() || snap.getString("phase") != "VOTE") return@runTransaction
            val uids = (snap.get("playerUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val eliminated = (snap.get("eliminatedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val entries = (snap.get("playerEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val nameMap = entries.mapNotNull { SpyPlayerEntry.fromCompact(it) }.associate { it.uid to it.name }
            val alive = uids.filter { it !in eliminated }
            val votes = (snap.get("votes") as? Map<*, *>)?.entries
                ?.mapNotNull { (k, v) ->
                    val kk = k as? String
                    val vv = v as? String
                    if (kk != null && vv != null && kk in alive && vv in alive) vv else null
                } ?: emptyList()

            val counts = votes.groupingBy { it }.eachCount()
            val maxVotes = counts.values.maxOrNull() ?: 0
            val topTargets = counts.filterValues { it == maxVotes }.keys.toList()

            if (maxVotes == 0 || topTargets.size > 1) {
                // Tie or no votes: nobody out -> next Clue round
                val nextOrder = alive.shuffled()
                tx.update(
                    ref,
                    mapOf(
                        "phase" to "CLUE",
                        "turnOrder" to nextOrder,
                        "currentTurnIndex" to 0,
                        "currentSpeakerUid" to nextOrder.firstOrNull().orEmpty(),
                        "turnEndsAtMs" to nowMs + 30_000L,
                        "voteEndsAtMs" to 0L,
                        "votes" to emptyMap<String, String>(),
                        "lastEliminatedUid" to "",
                        "lastEliminatedName" to "",
                        "lastVoteNote" to if (topTargets.size > 1) "Vote tied! Nobody was eliminated." else "No votes cast. Next clue round!",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val outUid = topTargets.first()
                val outName = nameMap[outUid] ?: "Player"
                val newElim = (eliminated + outUid).distinct()
                tx.update(
                    ref,
                    mapOf(
                        "phase" to "REVEAL",
                        "eliminatedUids" to newElim,
                        "currentSpeakerUid" to "",
                        "turnEndsAtMs" to 0L,
                        "voteEndsAtMs" to nowMs + 10_000L,
                        "votes" to emptyMap<String, String>(),
                        "lastEliminatedUid" to outUid,
                        "lastEliminatedName" to outName,
                        "lastEliminatedWasSpy" to null,
                        "lastVoteNote" to "$outName was voted out! Waiting for role reveal…",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Called strictly by the eliminated player's own client reading their private secret doc.
     * Prevents spoofing another player's secret while never exposing who the spy is before elimination.
     */
    suspend fun publishEliminatedReveal(
        room: SpyRoomDoc,
        myUid: String,
        mySecret: SpySecretDoc
    ): Result<Unit> = try {
        if (room.phase != "REVEAL" || room.lastEliminatedUid != myUid) return Result.success(Unit)
        val ref = db.collection("spyRooms").document(room.id)
        val aliveAfter = room.playerUids.filter { it !in room.eliminatedUids }
        val pair = SpyWordPairs.all.getOrNull(room.pairIndex)

        val updates = if (mySecret.isSpy) {
            mapOf(
                "phase" to "RESULT",
                "lastEliminatedWasSpy" to true,
                "lastVoteNote" to "${room.lastEliminatedName} was the SPY! Civilians win!",
                "winner" to "CIVILIANS",
                "revealedSpyUid" to myUid,
                "revealedSpyName" to room.lastEliminatedName,
                "revealedCivilianWord" to (pair?.first ?: ""),
                "revealedSpyWord" to (pair?.second ?: ""),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        } else if (aliveAfter.size <= 2) {
            mapOf(
                "phase" to "RESULT",
                "lastEliminatedWasSpy" to false,
                "lastVoteNote" to "Only 2 players remain and the Spy survived! Spy wins!",
                "winner" to "SPY",
                "revealedCivilianWord" to (pair?.first ?: ""),
                "revealedSpyWord" to (pair?.second ?: ""),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        } else {
            val nextOrder = aliveAfter.shuffled()
            mapOf(
                "phase" to "CLUE",
                "lastEliminatedWasSpy" to false,
                "lastVoteNote" to "${room.lastEliminatedName} was a Civilian. Game continues!",
                "turnOrder" to nextOrder,
                "currentTurnIndex" to 0,
                "currentSpeakerUid" to nextOrder.firstOrNull().orEmpty(),
                "turnEndsAtMs" to System.currentTimeMillis() + 30_000L,
                "voteEndsAtMs" to 0L,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        }
        ref.update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Safety fallback if an eliminated player disconnected before publishing their reveal:
     * advances the match so the room never stalls.
     */
    suspend fun skipStalledReveal(room: SpyRoomDoc): Result<Unit> = try {
        if (room.phase != "REVEAL") return Result.success(Unit)
        val ref = db.collection("spyRooms").document(room.id)
        val aliveAfter = room.aliveUids()
        val pair = SpyWordPairs.all.getOrNull(room.pairIndex)
        if (aliveAfter.size <= 2) {
            ref.update(
                mapOf(
                    "phase" to "RESULT",
                    "lastVoteNote" to "Only 2 players remain! Round finished.",
                    "winner" to "SPY",
                    "revealedCivilianWord" to (pair?.first ?: ""),
                    "revealedSpyWord" to (pair?.second ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            val nextOrder = aliveAfter.shuffled()
            ref.update(
                mapOf(
                    "phase" to "CLUE",
                    "lastVoteNote" to "${room.lastEliminatedName} is out. Moving to next round!",
                    "turnOrder" to nextOrder,
                    "currentTurnIndex" to 0,
                    "currentSpeakerUid" to nextOrder.firstOrNull().orEmpty(),
                    "turnEndsAtMs" to System.currentTimeMillis() + 30_000L,
                    "voteEndsAtMs" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun revealSpyIdentityOnResult(room: SpyRoomDoc, myUid: String, mySecret: SpySecretDoc): Result<Unit> = try {
        if (room.phase != "RESULT" || !mySecret.isSpy || room.revealedSpyUid.isNotBlank()) return Result.success(Unit)
        val name = room.players().firstOrNull { it.uid == myUid }?.name ?: "Spy"
        db.collection("spyRooms").document(room.id).update(
            mapOf(
                "revealedSpyUid" to myUid,
                "revealedSpyName" to name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun resetToLobby(roomId: String, hostUid: String): Result<Unit> = try {
        val ref = db.collection("spyRooms").document(roomId)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (!snap.exists()) return@runTransaction
            if (snap.getString("hostUid") != hostUid) throw IllegalStateException("Only host can restart.")
            tx.update(
                ref,
                mapOf(
                    "phase" to "LOBBY",
                    "eliminatedUids" to emptyList<String>(),
                    "turnOrder" to emptyList<String>(),
                    "currentTurnIndex" to 0,
                    "currentSpeakerUid" to "",
                    "turnEndsAtMs" to 0L,
                    "voteEndsAtMs" to 0L,
                    "votes" to emptyMap<String, String>(),
                    "lastEliminatedUid" to "",
                    "lastEliminatedName" to "",
                    "lastVoteNote" to "",
                    "winner" to "",
                    "revealedSpyUid" to "",
                    "revealedSpyName" to "",
                    "revealedCivilianWord" to "",
                    "revealedSpyWord" to "",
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

    suspend fun leaveRoom(roomId: String, uid: String): Result<Unit> = try {
        val ref = db.collection("spyRooms").document(roomId)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (!snap.exists()) return@runTransaction
            val uids = (snap.get("playerUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val entries = (snap.get("playerEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val newUids = uids.filterNot { it == uid }
            val newEntries = entries.filterNot { it.startsWith("$uid|") }
            if (newUids.isEmpty()) {
                tx.delete(ref)
                return@runTransaction
            }
            val currentHost = snap.getString("hostUid").orEmpty()
            val nextHost = if (currentHost == uid) newUids.first() else currentHost
            val phase = snap.getString("phase").orEmpty()
            val elim = (snap.get("eliminatedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val newAlive = newUids.filter { it !in elim }
            val updates = mutableMapOf<String, Any>(
                "playerUids" to newUids,
                "playerEntries" to newEntries,
                "hostUid" to nextHost,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (phase == "CLUE" && snap.getString("currentSpeakerUid") == uid) {
                val order = (snap.get("turnOrder") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val curIdx = (snap.getLong("currentTurnIndex") ?: 0L).toInt()
                var nextIdx = curIdx + 1
                while (nextIdx < order.size && order[nextIdx] !in newAlive) nextIdx++
                if (nextIdx >= order.size) {
                    updates["phase"] = "VOTE"
                    updates["currentSpeakerUid"] = ""
                    updates["voteEndsAtMs"] = System.currentTimeMillis() + 30_000L
                } else {
                    updates["currentTurnIndex"] = nextIdx
                    updates["currentSpeakerUid"] = order[nextIdx]
                    updates["turnEndsAtMs"] = System.currentTimeMillis() + 30_000L
                }
            }
            if ((phase == "CLUE" || phase == "VOTE" || phase == "REVEAL") && newAlive.size < 2) {
                updates["phase"] = "LOBBY"
                updates["lastVoteNote"] = "Not enough players remaining. Returned to lobby."
                updates["eliminatedUids"] = emptyList<String>()
                updates["votes"] = emptyMap<String, String>()
            }
            tx.update(ref, updates)
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun toggleLockSeat(roomId: String, hostUid: String, seatIndex: Int): Result<Boolean> = try {
        require(seatIndex in 0 until 8) { "Invalid seat." }
        val ref = db.collection("spyRooms").document(roomId)
        var nowLocked = false
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (!snap.exists()) throw IllegalStateException("Room not found.")
            if (snap.getString("hostUid") != hostUid) throw IllegalStateException("Only the host can lock seats.")
            if (snap.getString("phase") != "LOBBY") throw IllegalStateException("Seats can only be locked in the lobby.")
            val locked = ((snap.get("lockedSeats") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList()).toMutableSet()
            if (seatIndex in locked) {
                locked.remove(seatIndex)
                nowLocked = false
            } else {
                locked.add(seatIndex)
                nowLocked = true
            }
            tx.update(
                ref,
                mapOf(
                    "lockedSeats" to locked.sorted(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
        Result.success(nowLocked)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun kickPlayer(roomId: String, hostUid: String, targetUid: String): Result<Unit> = try {
        require(targetUid.isNotBlank() && targetUid != hostUid) { "Cannot kick the host." }
        val ref = db.collection("spyRooms").document(roomId)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            if (!snap.exists()) throw IllegalStateException("Room not found.")
            if (snap.getString("hostUid") != hostUid) throw IllegalStateException("Only the host can kick players.")
            val uids = (snap.get("playerUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val entries = (snap.get("playerEntries") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val kicked = (snap.get("kickedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            tx.update(
                ref,
                mapOf(
                    "playerUids" to uids.filterNot { it == targetUid },
                    "playerEntries" to entries.filterNot { it.startsWith("$targetUid|") },
                    "kickedUids" to (kicked + targetUid).distinct(),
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
