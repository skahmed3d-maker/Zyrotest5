package com.example.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Persists picked gallery images (such as Profile DP & Room DP) permanently in
 * internal app storage so they never vanish after the app closes or restarts.
 */
object ZyroMediaPrefs {
    private const val PREF_NAME = "zyro_permanent_media"

    fun persistPickedImage(context: Context, sourceUri: Uri, fileName: String): String {
        return runCatching {
            val dir = File(context.filesDir, "zyro_dp").apply { mkdirs() }
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val dest = File(dir, safeName)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            if (dest.exists() && dest.length() > 0L) {
                Uri.fromFile(dest).toString()
            } else {
                sourceUri.toString()
            }
        }.getOrElse { sourceUri.toString() }
    }

    fun savePermanentProfileDp(context: Context, uid: String, persistedUri: String) {
        if (uid.isBlank()) return
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("dp_uri_$uid", persistedUri)
            .apply()
    }

    fun getPermanentProfileDp(context: Context, uid: String): String {
        if (uid.isBlank()) return ""
        val saved = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString("dp_uri_$uid", "")
            .orEmpty()
        if (saved.startsWith("file://")) {
            val path = Uri.parse(saved).path ?: return ""
            if (!File(path).exists()) return ""
        }
        return saved
    }

    private fun isTimedFrameId(itemId: String): Boolean =
        itemId.startsWith("frm_") || itemId.startsWith("ff_") || itemId.startsWith("zw_frame_")

    fun saveShopItemExpiry(context: Context, uid: String, itemId: String, expiresAtMs: Long) {
        if (uid.isBlank() || itemId.isBlank()) return
        val safeExpiry = if (isTimedFrameId(itemId) && (expiresAtMs <= 0L || expiresAtMs == Long.MAX_VALUE)) {
            System.currentTimeMillis() + (7L * 24L * 60L * 60L * 1000L)
        } else {
            expiresAtMs
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong("shop_exp_${uid}_$itemId", safeExpiry)
            .apply()
    }

    fun getShopItemExpiry(context: Context, uid: String, itemId: String): Long {
        if (uid.isBlank() || itemId.isBlank()) return 0L
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getLong("shop_exp_${uid}_$itemId", 0L)
        return if (isTimedFrameId(itemId) && raw == Long.MAX_VALUE) {
            System.currentTimeMillis() + (7L * 24L * 60L * 60L * 1000L)
        } else raw
    }

    fun isShopItemActive(context: Context, uid: String, itemId: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val exp = getShopItemExpiry(context, uid, itemId)
        if (isTimedFrameId(itemId)) return exp != Long.MAX_VALUE && exp > nowMs
        return exp == Long.MAX_VALUE || exp > nowMs
    }

    fun getShopExpiryMap(context: Context, uid: String, nowMs: Long = System.currentTimeMillis()): Map<String, Long> {
        if (uid.isBlank()) return emptyMap()
        val prefix = "shop_exp_${uid}_"
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val result = LinkedHashMap<String, Long>()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith(prefix) && value is Long) {
                val itemId = key.removePrefix(prefix)
                val normalized = if (isTimedFrameId(itemId) && value == Long.MAX_VALUE) {
                    nowMs + (7L * 24L * 60L * 60L * 1000L)
                } else value
                if (normalized == Long.MAX_VALUE || normalized > nowMs) {
                    result[itemId] = normalized
                }
            }
        }
        return result
    }

    fun formatRemainingLabel(expiresAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (expiresAtMs == Long.MAX_VALUE) return "Forever"
        val diff = expiresAtMs - nowMs
        if (diff <= 0L) return "Expired"
        val days = diff / (24L * 60L * 60L * 1000L)
        val hours = (diff % (24L * 60L * 60L * 1000L)) / (60L * 60L * 1000L)
        return if (days > 0L) "${days}d ${hours}h left" else "${hours.coerceAtLeast(1L)}h left"
    }
}
