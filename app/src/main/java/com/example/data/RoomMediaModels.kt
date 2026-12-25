package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.net.URLDecoder
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

/**
 * Shared helpers for Part 4 (music queue, owner immunity) and Part 5
 * (video room sync, YouTube parsing, mini actions, stickers, mascot pack,
 * compressed room chat photos, and Daily/Weekly UTC period keys).
 */
object ZyroUtcPeriods {
    fun dayKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(nowMs))
    }

    fun weekKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US)
        cal.firstDayOfWeek = java.util.Calendar.MONDAY
        cal.minimalDaysInFirstWeek = 4
        cal.timeInMillis = nowMs
        val week = cal.get(java.util.Calendar.WEEK_OF_YEAR)
        val year = cal.get(java.util.Calendar.YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }
}

object RoomOwnerImmunity {
    const val BLOCKED_MESSAGE = "App owner cannot be muted or removed"

    /**
     * Checks global app owner immunity by UID first (primary trusted check),
     * falling back to configured ownerZyroId only when comparing IDs in room block lists.
     * Never matches by display name or client-submitted role strings.
     */
    fun isAppOwner(
        targetUid: String,
        targetZyroId: String = "",
        appConfig: AppConfigDoc?
    ): Boolean {
        if (appConfig == null) return false
        if (targetUid.isNotBlank() && appConfig.ownerUid.isNotBlank() && targetUid == appConfig.ownerUid) {
            return true
        }
        if (targetZyroId.isNotBlank() && appConfig.ownerZyroId.isNotBlank() &&
            targetZyroId.equals(appConfig.ownerZyroId, ignoreCase = true)
        ) {
            return true
        }
        return false
    }

    fun canControlRoom(room: RoomDoc, uid: String, appConfig: AppConfigDoc? = null): Boolean {
        if (uid.isBlank()) return false
        return uid == room.ownerUid ||
            uid in room.roomCoLeaderUids ||
            uid in room.roomAdminUids ||
            isAppOwner(uid, "", appConfig)
    }

    fun isSeatedOrOwner(room: RoomDoc, uid: String, appConfig: AppConfigDoc? = null): Boolean {
        if (uid.isBlank()) return false
        if (uid == room.ownerUid || isAppOwner(uid, "", appConfig)) return true
        return ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries).values.any { it.uid == uid }
    }
}

private fun urlEnc(value: String, maxLen: Int = 320): String =
    if (value.isBlank()) "" else runCatching {
        URLEncoder.encode(value.take(maxLen), "UTF-8")
    }.getOrDefault("")

private fun urlDec(value: String?): String =
    if (value.isNullOrBlank()) "" else runCatching {
        URLDecoder.decode(value, "UTF-8")
    }.getOrDefault("")

data class RoomSongEntry(
    val id: String,
    val title: String,
    val artist: String = "Shared Stream",
    val streamUrl: String,
    val uploaderUid: String,
    val uploaderName: String,
    val uploaderDpUri: String = "",
    val addedAtMs: Long = System.currentTimeMillis()
) {
    val songKey: String get() = streamUrl.trim().lowercase(Locale.US).ifBlank { title.trim().lowercase(Locale.US) }

    fun encode(): String = listOf(
        urlEnc(id, 48),
        urlEnc(title.ifBlank { "Untitled Song" }, 64),
        urlEnc(artist.ifBlank { "Unknown" }, 40),
        urlEnc(streamUrl.trim(), 320),
        urlEnc(uploaderUid, 64),
        urlEnc(uploaderName.ifBlank { "Guest" }, 28),
        urlEnc(uploaderDpUri, 260),
        addedAtMs.toString()
    ).joinToString("|")

    companion object {
        fun decode(raw: String): RoomSongEntry? {
            val p = raw.split("|")
            if (p.size < 6) return null
            val url = urlDec(p[3]).trim()
            val title = urlDec(p[1]).trim()
            if (title.isBlank()) return null
            return RoomSongEntry(
                id = urlDec(p[0]).ifBlank { "${System.nanoTime()}" },
                title = title,
                artist = urlDec(p[2]).ifBlank { "Shared Stream" },
                streamUrl = url,
                uploaderUid = urlDec(p[4]),
                uploaderName = urlDec(p[5]).ifBlank { "Guest" },
                uploaderDpUri = urlDec(p.getOrNull(6)),
                addedAtMs = p.getOrNull(7)?.toLongOrNull() ?: 0L
            )
        }

        fun parseList(rawList: List<String>): List<RoomSongEntry> =
            rawList.mapNotNull { decode(it) }

        const val MAX_QUEUE_SIZE = 50

        fun encodeList(items: List<RoomSongEntry>): List<String> =
            items.take(MAX_QUEUE_SIZE).map { it.encode() }
    }
}

data class RoomVideoEntry(
    val id: String,
    val title: String,
    val url: String,
    val type: String, // "YOUTUBE" or "MEDIA"
    val addedByUid: String,
    val addedByName: String,
    val addedAtMs: Long = System.currentTimeMillis()
) {
    val youtubeId: String? get() = if (type == "YOUTUBE") YouTubeLinkParser.extractVideoId(url) else null

    fun encode(): String = listOf(
        urlEnc(id, 48),
        urlEnc(title.ifBlank { "Room Video" }, 64),
        urlEnc(url.trim(), 340),
        if (type.equals("YOUTUBE", true)) "YOUTUBE" else "MEDIA",
        urlEnc(addedByUid, 64),
        urlEnc(addedByName.ifBlank { "Guest" }, 28),
        addedAtMs.toString()
    ).joinToString("|")

    companion object {
        fun decode(raw: String): RoomVideoEntry? {
            val p = raw.split("|")
            if (p.size < 6) return null
            val url = urlDec(p[2]).trim()
            if (url.isBlank()) return null
            val type = if (p[3].equals("YOUTUBE", true) || YouTubeLinkParser.extractVideoId(url) != null) {
                "YOUTUBE"
            } else {
                "MEDIA"
            }
            return RoomVideoEntry(
                id = urlDec(p[0]).ifBlank { "${System.nanoTime()}" },
                title = urlDec(p[1]).ifBlank { if (type == "YOUTUBE") "YouTube Video" else "Video Stream" },
                url = url,
                type = type,
                addedByUid = urlDec(p[4]),
                addedByName = urlDec(p[5]).ifBlank { "Guest" },
                addedAtMs = p.getOrNull(6)?.toLongOrNull() ?: 0L
            )
        }

        fun parseList(rawList: List<String>): List<RoomVideoEntry> =
            rawList.mapNotNull { decode(it) }

        fun encodeList(items: List<RoomVideoEntry>): List<String> =
            items.take(30).map { it.encode() }
    }
}

object YouTubeLinkParser {
    private val idRegex = Regex("^[a-zA-Z0-9_-]{11}$")

    fun extractVideoId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return null
        if (idRegex.matches(trimmed)) return trimmed
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return null
        val host = uri.host?.lowercase(Locale.US).orEmpty()
        val candidate = when {
            host.contains("youtu.be") -> uri.pathSegments.firstOrNull()
            host.contains("youtube.com") || host.contains("youtube-nocookie.com") -> {
                val segs = uri.pathSegments
                when {
                    segs.isEmpty() -> uri.getQueryParameter("v")
                    segs[0] == "watch" -> uri.getQueryParameter("v")
                    segs[0] == "shorts" && segs.size > 1 -> segs[1]
                    segs[0] == "live" && segs.size > 1 -> segs[1]
                    segs[0] == "embed" && segs.size > 1 -> segs[1]
                    else -> uri.getQueryParameter("v")
                }
            }
            else -> null
        }
        val clean = candidate?.take(11)?.trim().orEmpty()
        return if (idRegex.matches(clean)) clean else null
    }
}

data class RoomSeatEmoteSpec(
    val id: String,
    val label: String,
    val emoji: String,
    val accentHex: Long,
    val animType: String // WAVE, HEART, LAUGH, STAR, PARTY, DJ, FIRE, SLEEP
)

object RoomEmoteCatalog {
    val seatEmotes = listOf(
        RoomSeatEmoteSpec("wave", "Wave", "👋", 0xFF38BDF8, "WAVE"),
        RoomSeatEmoteSpec("thanks", "Thanks", "🙏", 0xFFFBBF24, "STAR"),
        RoomSeatEmoteSpec("joy", "Tears of Joy", "😂", 0xFFFACC15, "LAUGH"),
        RoomSeatEmoteSpec("cheer", "Cheer Up", "🎉", 0xFF34D399, "PARTY"),
        RoomSeatEmoteSpec("kiss", "Kiss", "😘", 0xFFF472B6, "HEART"),
        RoomSeatEmoteSpec("love", "My Love", "💖", 0xFFFB7185, "HEART"),
        RoomSeatEmoteSpec("dj", "DJ Drop", "🎧", 0xFFA78BFA, "DJ"),
        RoomSeatEmoteSpec("fire", "On Fire", "🔥", 0xFFF97316, "FIRE"),
        RoomSeatEmoteSpec("clap", "Clap", "👏", 0xFF2DD4BF, "PARTY"),
        RoomSeatEmoteSpec("crown", "Royal", "👑", 0xFFFFD54F, "STAR"),
        RoomSeatEmoteSpec("wink", "Wink", "😉", 0xFFEC4899, "WAVE"),
        RoomSeatEmoteSpec("sleep", "Sleepy", "😴", 0xFF94A3B8, "SLEEP")
    )

    val miniActions = listOf(
        Triple("LOTTERY", "Lottery", "🎟️"),
        Triple("RPS", "RPS", "✊"),
        Triple("DICE", "Dice", "🎲"),
        Triple("BURST", "Light Burst", "✨"),
        Triple("COIN", "Toss Coin", "🪙")
    )

    fun rollMiniAction(actionKey: String): Pair<String, String> = when (actionKey.uppercase(Locale.US)) {
        "LOTTERY" -> {
            val n = Random.nextInt(1, 100)
            "🎟️ Lottery Number: $n" to "MINI:LOTTERY:$n"
        }
        "RPS" -> {
            val picks = listOf("✊ Rock", "✋ Paper", "✌️ Scissors")
            val choice = picks[Random.nextInt(picks.size)]
            "Mini Game · Rock Paper Scissors → $choice" to "MINI:RPS:$choice"
        }
        "DICE" -> {
            val d = Random.nextInt(1, 7)
            "🎲 Rolled a Dice → $d" to "MINI:DICE:$d"
        }
        "BURST" -> {
            val sparks = listOf("Golden Starlight", "Neon Pulse", "Crimson Comet", "Emerald Nova")
            val spark = sparks[Random.nextInt(sparks.size)]
            "✨ Light Burst triggered → $spark!" to "MINI:BURST:$spark"
        }
        else -> {
            val side = if (Random.nextBoolean()) "HEADS" else "TAILS"
            "🪙 Coin Toss → $side" to "MINI:COIN:$side"
        }
    }
}

data class UserStickerItem(
    val id: String,
    val label: String,
    val dataBase64: String,
    val sortOrder: Int = 0,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class ZyroMascotSticker(
    val id: String,
    val pack: String,
    val label: String,
    val colorPrimary: Long,
    val colorSecondary: Long,
    val expression: String // HAPPY, COOL, LOVE, CHEER, CROWN, DJ, SPARK, WAVE
)

object ZyroMascotCatalog {
    val packs = listOf("ZYRO Nova", "ZYRO Royals")
    val stickers = listOf(
        ZyroMascotSticker("mz_nova_hi", "ZYRO Nova", "Hi!", 0xFF38BDF8, 0xFF6366F1, "WAVE"),
        ZyroMascotSticker("mz_nova_love", "ZYRO Nova", "Love U", 0xFFF472B6, 0xFFEC4899, "LOVE"),
        ZyroMascotSticker("mz_nova_cool", "ZYRO Nova", "So Cool", 0xFF22D3EE, 0xFF0EA5E9, "COOL"),
        ZyroMascotSticker("mz_nova_cheer", "ZYRO Nova", "Yay!", 0xFF34D399, 0xFF10B981, "CHEER"),
        ZyroMascotSticker("mz_nova_dj", "ZYRO Nova", "Vibe", 0xFFA78BFA, 0xFF7C3AED, "DJ"),
        ZyroMascotSticker("mz_nova_happy", "ZYRO Nova", "GG!", 0xFFFBBF24, 0xFFF59E0B, "HAPPY"),
        ZyroMascotSticker("mz_roy_king", "ZYRO Royals", "King", 0xFFFFD54F, 0xFFD97706, "CROWN"),
        ZyroMascotSticker("mz_roy_spark", "ZYRO Royals", "Shine", 0xFFFDE047, 0xFFEC4899, "SPARK"),
        ZyroMascotSticker("mz_roy_heart", "ZYRO Royals", "Thanks", 0xFFFB7185, 0xFFE11D48, "LOVE"),
        ZyroMascotSticker("mz_roy_party", "ZYRO Royals", "Party", 0xFF2DD4BF, 0xFF8B5CF6, "CHEER")
    )
}

object RoomMusicFavoritePrefs {
    private const val PREF = "zyro_room_music_prefs"
    private const val KEY_FAVS = "favorite_song_keys"
    private const val KEY_RECENT = "recent_songs_json"

    fun getFavorites(context: Context): Set<String> =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getStringSet(KEY_FAVS, emptySet())
            ?.toSet()
            .orEmpty()

    fun toggleFavorite(context: Context, songKey: String): Set<String> {
        val sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val current = sp.getStringSet(KEY_FAVS, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (!current.add(songKey)) current.remove(songKey)
        sp.edit().putStringSet(KEY_FAVS, current).apply()
        return current
    }

    fun getRecent(context: Context): List<RoomSongEntry> {
        val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_RECENT, "")
            .orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { RoomSongEntry.decode(it) }
    }

    fun recordRecent(context: Context, entry: RoomSongEntry) {
        val existing = getRecent(context).filterNot { it.songKey == entry.songKey }
        val next = (listOf(entry) + existing).take(15)
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RECENT, next.joinToString("\n") { it.encode() })
            .apply()
    }

    private const val KEY_LOCAL_SONGS = "local_phone_songs_list"

    fun getLocalPhoneSongs(context: Context): List<RoomSongEntry> {
        val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_LOCAL_SONGS, "")
            .orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { RoomSongEntry.decode(it) }
    }

    fun addLocalPhoneSong(context: Context, entry: RoomSongEntry): List<RoomSongEntry> {
        val existing = getLocalPhoneSongs(context).filterNot { it.streamUrl == entry.streamUrl }
        val next = (existing + entry).takeLast(30)
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LOCAL_SONGS, next.joinToString("\n") { it.encode() })
            .apply()
        return next
    }

    fun removeLocalPhoneSong(context: Context, songId: String): List<RoomSongEntry> {
        val next = getLocalPhoneSongs(context).filterNot { it.id == songId }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LOCAL_SONGS, next.joinToString("\n") { it.encode() })
            .apply()
        return next
    }
}

object RoomStickerPrefs {
    private const val PREF = "zyro_room_sticker_prefs"
    private const val KEY_RECENT_EMOJIS = "recent_emojis"

    fun getRecentEmojis(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_RECENT_EMOJIS, "")
            .orEmpty()
        return if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
    }

    fun pushRecentEmoji(context: Context, emoji: String): List<String> {
        val next = (listOf(emoji) + getRecentEmojis(context).filterNot { it == emoji }).take(12)
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RECENT_EMOJIS, next.joinToString("|"))
            .apply()
        return next
    }
}

object RoomPhotoEncoder {
    /**
     * Compresses a picked image Uri to a compact JPEG Base64 string safe for
     * cross-user Firestore room photo / sticker docs (<= maxBytes).
     */
    fun encodeUriToBase64Jpeg(
        context: Context,
        uri: Uri,
        maxDimension: Int = 640,
        maxBytes: Int = 140_000
    ): Result<String> = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        } ?: error("Cannot read selected image")
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) error("Invalid image file")

        var sample = 1
        while (bounds.outWidth / sample > maxDimension * 2 || bounds.outHeight / sample > maxDimension * 2) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val rawBmp = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: error("Could not decode image")

        val scale = minOf(
            1f,
            maxDimension.toFloat() / maxOf(rawBmp.width, rawBmp.height).coerceAtLeast(1)
        )
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                rawBmp,
                (rawBmp.width * scale).toInt().coerceAtLeast(1),
                (rawBmp.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            rawBmp
        }
        var quality = 82
        var bytes: ByteArray
        do {
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            bytes = baos.toByteArray()
            quality -= 10
        } while (bytes.size > maxBytes && quality >= 28)

        if (scaled !== rawBmp) scaled.recycle()
        rawBmp.recycle()

        if (bytes.size > maxBytes * 1.45) {
            error("Photo is too large even after compression. Try a smaller picture.")
        }
        Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? = runCatching {
        val clean = base64.substringAfter("base64,", base64)
        val bytes = Base64.decode(clean, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}
