package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class LudoSeat(
    val uid: String = "",
    val zyroId: String = "",
    val displayName: String = "",
    val avatarEmoji: String = "👑",
    val dpUri: String = "",
    val color: String = "RED",
    val ready: Boolean = false,
    val tokens: List<Int> = listOf(-1, -1, -1, -1)
)

@Keep
@IgnoreExtraProperties
data class LudoMatchDoc(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val status: String = "LOBBY", // LOBBY, ACTIVE, FINISHED, CLOSED
    val maxPlayers: Int = 4,
    val playerUids: List<String> = emptyList(),
    val seats: List<LudoSeat> = emptyList(),
    val currentTurnUid: String = "",
    val diceValue: Int = 0,
    val awaitingMove: Boolean = false,
    val consecutiveSixes: Int = 0,
    val moveNumber: Long = 0L,
    val turnDeadlineMs: Long = 0L,
    val winners: List<String> = emptyList(),
    val removedUids: List<String> = emptyList(),
    val missedTurns: Map<String, Long> = emptyMap(),
    val playerHeartbeats: Map<String, Long> = emptyMap(),
    val micOnUids: List<String> = emptyList(),
    val rematchUids: List<String> = emptyList(),
    val lastEvent: String = "",
    val lastEventUid: String = "",
    val lastMovedFrom: Int = -1,
    val lastMovedTo: Int = -1,
    val lastMovedColor: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LudoEmoteDoc(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val createdAtMs: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class LudoHistoryEntry(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val maxPlayers: Int = 4,
    val rank: Int = 0,
    val color: String = "RED",
    val opponentNames: List<String> = emptyList(),
    val finishedAtMs: Long = 0L
)

object LudoRules {
    const val TURN_DURATION_MS = 15_000L
    const val RECONNECT_GRACE_MS = 60_000L
    const val MAX_MISSED_TURNS = 3L

    val START_OFFSETS = mapOf(
        "RED" to 0,
        "GREEN" to 13,
        "YELLOW" to 26,
        "BLUE" to 39
    )

    // 4 start squares + 4 star squares
    val SAFE_GLOBAL_INDICES = setOf(0, 8, 13, 21, 26, 34, 39, 47)

    val COLORS_4P = listOf("RED", "GREEN", "YELLOW", "BLUE")
    val COLORS_2P = listOf("RED", "YELLOW") // Opposite corners

    fun assignColor(maxPlayers: Int, seatIndex: Int): String {
        val list = if (maxPlayers == 2) COLORS_2P else COLORS_4P
        return list.getOrElse(seatIndex) { COLORS_4P[seatIndex % 4] }
    }

    fun canMoveToken(progress: Int, diceValue: Int): Boolean {
        if (diceValue !in 1..6) return false
        if (progress == -1) return diceValue == 6
        if (progress >= 57) return false
        return progress + diceValue <= 57
    }

    fun validTokenIndices(tokens: List<Int>, diceValue: Int): List<Int> {
        val out = mutableListOf<Int>()
        for (i in 0 until 4) {
            if (canMoveToken(tokens.getOrElse(i) { -1 }, diceValue)) {
                out.add(i)
            }
        }
        return out
    }

    fun globalTrackIndex(color: String, progress: Int): Int {
        if (progress < 0 || progress > 50) return -1
        val offset = START_OFFSETS[color] ?: return -1
        return (offset + progress) % 52
    }

    // 52 outer track cells clockwise starting at RED start (6, 1)
    val OUTER_TRACK_COORDS: List<Pair<Int, Int>> = listOf(
        // 0..4 (RED lane heading right)
        6 to 1, 6 to 2, 6 to 3, 6 to 4, 6 to 5,
        // 5..10 (up left side of GREEN)
        5 to 6, 4 to 6, 3 to 6, 2 to 6, 1 to 6, 0 to 6,
        // 11 (top middle turning square)
        0 to 7,
        // 12..17 (down right side of GREEN; 13 = GREEN start)
        0 to 8, 1 to 8, 2 to 8, 3 to 8, 4 to 8, 5 to 8,
        // 18..23 (right top of YELLOW; 21 = star)
        6 to 9, 6 to 10, 6 to 11, 6 to 12, 6 to 13, 6 to 14,
        // 24 (right middle turning square)
        7 to 14,
        // 25..30 (left bottom of YELLOW; 26 = YELLOW start)
        8 to 14, 8 to 13, 8 to 12, 8 to 11, 8 to 10, 8 to 9,
        // 31..36 (down right side of BLUE; 34 = star)
        9 to 8, 10 to 8, 11 to 8, 12 to 8, 13 to 8, 14 to 8,
        // 37 (bottom middle turning square)
        14 to 7,
        // 38..43 (up left side of BLUE; 39 = BLUE start)
        14 to 6, 13 to 6, 12 to 6, 11 to 6, 10 to 6, 9 to 6,
        // 44..49 (left bottom of RED; 47 = star)
        8 to 5, 8 to 4, 8 to 3, 8 to 2, 8 to 1, 8 to 0,
        // 50 (left middle turning square — RED enters home col from here)
        7 to 0,
        // 51
        6 to 0
    )

    val HOME_COLUMN_COORDS: Map<String, List<Pair<Int, Int>>> = mapOf(
        "RED" to listOf(7 to 1, 7 to 2, 7 to 3, 7 to 4, 7 to 5, 7 to 6),
        "GREEN" to listOf(1 to 7, 2 to 7, 3 to 7, 4 to 7, 5 to 7, 6 to 7),
        "YELLOW" to listOf(7 to 13, 7 to 12, 7 to 11, 7 to 10, 7 to 9, 7 to 8),
        "BLUE" to listOf(13 to 7, 12 to 7, 11 to 7, 10 to 7, 9 to 7, 8 to 7)
    )

    val YARD_TOKEN_SLOTS: Map<String, List<Pair<Float, Float>>> = mapOf(
        "RED" to listOf(1.9f to 1.9f, 4.1f to 1.9f, 1.9f to 4.1f, 4.1f to 4.1f),
        "GREEN" to listOf(10.9f to 1.9f, 13.1f to 1.9f, 10.9f to 4.1f, 13.1f to 4.1f),
        "YELLOW" to listOf(10.9f to 10.9f, 13.1f to 10.9f, 10.9f to 13.1f, 13.1f to 13.1f),
        "BLUE" to listOf(1.9f to 10.9f, 4.1f to 10.9f, 1.9f to 13.1f, 4.1f to 13.1f)
    )

    val QUICK_EMOTES = listOf(
        "🔥 Nice Roll!",
        "🍀 Lucky 6!",
        "😱 Watch out!",
        "👑 GG!",
        "😂 Oops!",
        "⚡ Hurry up!"
    )

    fun cellCenterForProgress(color: String, tokenIndex: Int, progress: Int): Pair<Float, Float> {
        return when {
            progress <= -1 -> YARD_TOKEN_SLOTS[color]?.getOrElse(tokenIndex) { 2f to 2f } ?: (2f to 2f)
            progress in 0..50 -> {
                val gi = globalTrackIndex(color, progress)
                val (r, c) = OUTER_TRACK_COORDS.getOrElse(gi) { 7 to 7 }
                (c + 0.5f) to (r + 0.5f)
            }
            progress in 51..56 -> {
                val (r, c) = HOME_COLUMN_COORDS[color]?.getOrElse(progress - 51) { 7 to 7 } ?: (7 to 7)
                (c + 0.5f) to (r + 0.5f)
            }
            else -> {
                val offset = when (color) {
                    "RED" -> -0.35f to 0f
                    "GREEN" -> 0f to -0.35f
                    "YELLOW" -> 0.35f to 0f
                    else -> 0f to 0.35f
                }
                (7.5f + offset.first) to (7.5f + offset.second)
            }
        }
    }
}
