package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.ui.graphics.Color
import com.example.data.AppConfigDoc
import com.example.data.GiftAnimationEvent
import com.example.data.GiftCatalogItem
import com.example.data.GiftSoundPoolPlayer
import com.example.data.ZyroDomainRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class GiftVisualTheme {
    ZYRO_LEGENDARY, SOVEREIGN_CROWN, RAINBOW_LAMBORGHINI, LAMBORGHINI, ROYAL_TIGER, DRAGON, CASTLE, SUPERCAR, ROCKET, HEART, SAKURA, CROWN, PHOENIX, CHEST, FIREWORKS, GALAXY, DEFAULT
}

/**
 * Resolves optional external animation assets (WebM with transparency, animated WebP, or Lottie JSON)
 * for any big gift by gift ID.
 *
 * Where to add custom assets:
 * - Royal Tiger (`g_royal_tiger`):
 *     `app/src/main/res/raw/gift_royal_tiger.webm`   (or `.webp` / `.json`)
 *     OR `app/src/main/assets/gifts/g_royal_tiger.json` (Lottie) / `.webm` / `.webp`
 * - Fireworks (`g_fireworks` / `fireworks`):
 *     `app/src/main/res/raw/gift_fireworks.webm`     (or `.webp` / `.json`)
 * - Any other big gift (`<gift_id>`):
 *     Register its ID in [registeredBigGiftIds] and drop the matching file in `res/raw/` or `assets/gifts/`.
 *
 * When no external file is present, the engine automatically uses its high-precision Canvas + studio artwork fallback.
 */
object GiftAssetLoader {
    val registeredBigGiftIds = listOf(
        "g_zyro_legendary",
        "g_imperial_private_jet",
        "g_sovereign_crown",
        "g_celestial_palace",
        "g_golden_phoenix",
        "g_imperial_dragon",
        "g_rainbow_lamborghini",
        "g_royal_yacht",
        "g_sky_cruiser",
        "g_diamond_jet",
        "g_lamborghini",
        "g_neon_superbike",
        "g_royal_tiger",
        "g_fireworks",
        "fireworks",
        "g_sky_castle",
        "g_sky_mirage",
        "g_private_jet",
        "g_sakura_kiss",
        "g_moon_boat",
        "g_rose_villa",
        "g_gold_heart",
        "sp_galaxy_rocket",
        "meteor_shower",
        "imperial_galaxy"
    )

    fun resolveRawResIdOrNull(context: Context, giftId: String): Int? {
        val clean = giftId.lowercase().replace(Regex("[^a-z0-9_]"), "_")
        val candidates = listOf(clean, "gift_$clean", clean.removePrefix("g_"))
        for (name in candidates) {
            val resId = context.resources.getIdentifier(name, "raw", context.packageName)
            if (resId != 0) return resId
        }
        return null
    }

    fun resolveAssetPathOrNull(context: Context, giftId: String): String? {
        val clean = giftId.lowercase().replace(Regex("[^a-z0-9_]"), "_")
        val exts = listOf("webm", "webp", "json")
        return runCatching {
            val files = context.assets.list("gifts")?.toSet() ?: return@runCatching null
            for (ext in exts) {
                if ("$clean.$ext" in files) return@runCatching "gifts/$clean.$ext"
                if ("gift_$clean.$ext" in files) return@runCatching "gifts/gift_$clean.$ext"
            }
            null
        }.getOrNull()
    }
}

/**
 * Priority queue ensuring many simultaneous gifts play smoothly one after another with NO lag:
 * big gifts (>= 10,000 G) play first, then medium (>= 1,000 G), then small (< 1,000 G).
 */
class GiftPlaybackQueue {
    private val pending = mutableListOf<GiftAnimationEvent>()

    fun enqueue(event: GiftAnimationEvent) {
        pending.add(event)
        pending.sortWith(
            compareByDescending<GiftAnimationEvent> { it.gift.coinCost >= ZyroDomainRules.BIG_GIFT_THRESHOLD }
                .thenByDescending { it.gift.coinCost >= ZyroDomainRules.MEDIUM_GIFT_THRESHOLD }
                .thenByDescending { it.gift.coinCost }
        )
        if (pending.size > 24) {
            pending.removeAt(pending.lastIndex)
        }
    }

    fun dequeueNext(): GiftAnimationEvent? = if (pending.isNotEmpty()) pending.removeAt(0) else null
    fun clear() = pending.clear()
    val size: Int get() = pending.size
}

object CinematicGiftEngine {

    /**
     * Resolves animation level 1..4 respecting Owner Panel overrides.
     * < 1,000 G       = Level 1 (Clean compact seat animation + sender pill)
     * 1,000..9,999 G  = Level 3 (Grand full-screen animation; Fireworks gets explosive full-screen show)
     * >= 10,000 G     = Level 4 (Legendary blockbuster full-screen showcase + Global Banner)
     */
    fun resolveLevel(gift: GiftCatalogItem, config: AppConfigDoc): Int {
        val override = config.giftLevelOverrides
            .firstOrNull { it.startsWith("${gift.id}:") }
            ?.substringAfter(":")
            ?.toIntOrNull()
        val rawLevel = override ?: when {
            gift.id.equals(ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID, ignoreCase = true) -> 4
            gift.id.equals(ZyroDomainRules.ROYAL_TIGER_GIFT_ID, ignoreCase = true) -> 4
            gift.coinCost >= 10_000L -> 4 // Legendary blockbuster full-screen + global banner
            gift.coinCost >= 1_000L -> 3  // Grand live full-screen showcase
            else -> 1                     // Normal crisp compact seat FX + sender pill
        }
        return if (!config.grandAnimationsEnabled && rawLevel >= 3) 2 else rawLevel.coerceIn(1, 4)
    }

    fun resolveDurationMs(gift: GiftCatalogItem, config: AppConfigDoc): Long =
        maxOf(config.giftDurationMs, ZyroDomainRules.giftDurationMsFor(gift.id, gift.coinCost))
            .coerceIn(1800L, 12000L)

    fun resolveTheme(gift: GiftCatalogItem): GiftVisualTheme {
        val key = "${gift.id} ${gift.name}".lowercase()
        return when {
            gift.id.equals(ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID, ignoreCase = true) -> GiftVisualTheme.ZYRO_LEGENDARY
            gift.id.equals(ZyroDomainRules.SOVEREIGN_CROWN_GIFT_ID, ignoreCase = true) -> GiftVisualTheme.SOVEREIGN_CROWN
            gift.id.equals(ZyroDomainRules.RAINBOW_LAMBORGHINI_GIFT_ID, ignoreCase = true) || ("rainbow" in key && "lamborghini" in key) -> GiftVisualTheme.RAINBOW_LAMBORGHINI
            gift.id.equals(ZyroDomainRules.LAMBORGHINI_GIFT_ID, ignoreCase = true) || "lamborghini" in key -> GiftVisualTheme.LAMBORGHINI
            "tiger" in key -> GiftVisualTheme.ROYAL_TIGER
            "sakura" in key || "kiss" in key || "cherry" in key || "blossom" in key -> GiftVisualTheme.SAKURA
            "dragon" in key -> GiftVisualTheme.DRAGON
            "castle" in key || "palace" in key || "villa" in key -> GiftVisualTheme.CASTLE
            "car" in key || "bike" in key || "ferry" in key || "yacht" in key -> GiftVisualTheme.SUPERCAR
            "rocket" in key || "jet" in key || "plane" in key || "aurora" in key || "cruiser" in key -> GiftVisualTheme.ROCKET
            "heart" in key || "love" in key || "rose" in key || "lipstick" in key -> GiftVisualTheme.HEART
            "crown" in key || "ring" in key || "watch" in key -> GiftVisualTheme.CROWN
            "phoenix" in key || "falcon" in key || "wolf" in key -> GiftVisualTheme.PHOENIX
            "chest" in key || "lantern" in key || "box" in key || "card" in key -> GiftVisualTheme.CHEST
            "firework" in key || "meteor" in key || "spark" in key || "celebrat" in key -> GiftVisualTheme.FIREWORKS
            "universe" in key || "galaxy" in key || "moon" in key || "orb" in key || "mirage" in key -> GiftVisualTheme.GALAXY
            else -> GiftVisualTheme.DEFAULT
        }
    }

    fun themePalette(theme: GiftVisualTheme): List<Color> = when (theme) {
        GiftVisualTheme.ZYRO_LEGENDARY -> listOf(Color(0xFFFFD54F), Color(0xFFD97706), Color(0xFF3B0764))
        GiftVisualTheme.SOVEREIGN_CROWN -> listOf(Color(0xFFFFE082), Color(0xFFE11D48), Color(0xFF3B82F6))
        GiftVisualTheme.RAINBOW_LAMBORGHINI -> listOf(Color(0xFF00F5FF), Color(0xFFFF00E5), Color(0xFFFACC15))
        GiftVisualTheme.LAMBORGHINI -> listOf(Color(0xFFFFB703), Color(0xFFFDE047), Color(0xFF1E1B18))
        GiftVisualTheme.ROYAL_TIGER -> listOf(Color(0xFFFFB703), Color(0xFFFF6B00), Color(0xFF3A1602))
        GiftVisualTheme.SAKURA -> listOf(Color(0xFFFF75A0), Color(0xFFFFB7C5), Color(0xFFBE185D))
        GiftVisualTheme.DRAGON -> listOf(Color(0xFFFF6B35), Color(0xFFFFD166), Color(0xFF9B2226))
        GiftVisualTheme.CASTLE -> listOf(Color(0xFFFFD166), Color(0xFFF59E0B), Color(0xFF4F46E5))
        GiftVisualTheme.SUPERCAR -> listOf(Color(0xFF00F0FF), Color(0xFF38BDF8), Color(0xFFEF4444))
        GiftVisualTheme.ROCKET -> listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFFFD166))
        GiftVisualTheme.HEART -> listOf(Color(0xFFFF4D8D), Color(0xFFF472B6), Color(0xFFFDE047))
        GiftVisualTheme.CROWN -> listOf(Color(0xFFFFD166), Color(0xFFFBBF24), Color(0xFFC084FC))
        GiftVisualTheme.PHOENIX -> listOf(Color(0xFFF97316), Color(0xFFEF4444), Color(0xFFFFD166))
        GiftVisualTheme.CHEST -> listOf(Color(0xFFFACC15), Color(0xFF22D3EE), Color(0xFF10B981))
        GiftVisualTheme.FIREWORKS -> listOf(Color(0xFFEC4899), Color(0xFF22D3EE), Color(0xFFFACC15))
        GiftVisualTheme.GALAXY -> listOf(Color(0xFF7C3AED), Color(0xFF00F0FF), Color(0xFFF472B6))
        GiftVisualTheme.DEFAULT -> listOf(Color(0xFF7C5CFF), Color(0xFF00F0FF), Color(0xFFFFD166))
    }

    /**
     * Plays tiered gift sound using [soundPoolPlayer] (res/raw files when present) or procedural
     * ToneGenerator fallback. Strictly silent whenever [soundEnabled] is false or muted.
     */
    suspend fun playGiftCue(
        level: Int,
        soundEnabled: Boolean,
        isComboStep: Boolean,
        gift: GiftCatalogItem? = null,
        soundPoolPlayer: GiftSoundPoolPlayer? = null
    ) {
        if (!soundEnabled) return
        if (soundPoolPlayer != null && gift != null) {
            soundPoolPlayer.playForGift(gift, level, soundEnabled, isComboStep)
            return
        }
        withContext(Dispatchers.Default) {
            runCatching {
                val vol = if (isComboStep) 45 else 65
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, vol)
                try {
                    when {
                        isComboStep -> tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 70)
                        level >= 4 -> {
                            tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180)
                            Thread.sleep(160)
                            tg.startTone(ToneGenerator.TONE_PROP_ACK, 260)
                        }
                        level == 3 -> tg.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                        level == 2 -> tg.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                    }
                    Thread.sleep(240)
                } finally {
                    tg.release()
                }
            }
        }
    }
}
