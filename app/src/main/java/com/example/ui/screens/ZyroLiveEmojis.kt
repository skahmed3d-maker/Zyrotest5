package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class ZyroEmojiCategory(val label: String) {
    LOVE("Love"),
    ACTIONS("Actions"),
    MOODS("Moods"),
    CELEBRATE("Party"),
    VIBE("VIP"),
    CHAT("Chat")
}

enum class ZyroEmojiMotion {
    BOUNCE, TEARS, LAUGH_SHAKE, HEART_FLOAT, ANGRY_SHAKE,
    SPIN_PARTY, SLEEP_ZZZ, SPARKLE_POP, TILT_CUTE, FIRE_PULSE,
    WAVE_HI, ARROW_SHOT, BLOW_KISS
}

data class ZyroLiveEmojiDef(
    val id: String,
    val emoji: String, // Short chat-log text fallback only; UI renders custom ZyroCuteVectorEmoji!
    val label: String,
    val category: ZyroEmojiCategory,
    val motion: ZyroEmojiMotion,
    val accentHex: Long,
    val particle: String
)

data class LiveEmojiBurst(
    val eventId: String,
    val senderUid: String,
    val seatIndex: Int,
    val emojiDef: ZyroLiveEmojiDef,
    val createdAtMs: Long,
    val rawEmoji: String = "" // Non-empty when sender tapped a plain Unicode emoji
)

object ZyroLiveEmojis {
    const val LIVE_DURATION_MS = 4500L

    private val rawFallbackDef = ZyroLiveEmojiDef(
        id = "raw_unicode",
        emoji = "",
        label = "React",
        category = ZyroEmojiCategory.CHAT,
        motion = ZyroEmojiMotion.BOUNCE,
        accentHex = 0xFFFB7185,
        particle = "✦"
    )

    val catalog: List<ZyroLiveEmojiDef> = listOf(
        // LOVE & KISS (12 — Sakura Rose-Pink & Velvet Peach)
        ZyroLiveEmojiDef("arrow", "[ARROW]", "Love Arrow", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.ARROW_SHOT, 0xFFFF4D8D, "♥"),
        ZyroLiveEmojiDef("kiss", "[KISS]", "Kiss", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.BLOW_KISS, 0xFFFF6B9E, "♥"),
        ZyroLiveEmojiDef("fly_kiss", "[MWUAH]", "Flying Kiss", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.BLOW_KISS, 0xFFFB7185, "♥"),
        ZyroLiveEmojiDef("love", "[LOVE]", "My Love", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.HEART_FLOAT, 0xFFF43F5E, "♥"),
        ZyroLiveEmojiDef("crush", "[CRUSH]", "Heart Eyes", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.ARROW_SHOT, 0xFFFF5E8E, "♥"),
        ZyroLiveEmojiDef("cute", "[CUTE]", "So Cute", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.TILT_CUTE, 0xFFF9A8D4, "✦"),
        ZyroLiveEmojiDef("wink_love", "[WINK]", "Love Wink", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.BLOW_KISS, 0xFFFF7AA2, "♥"),
        ZyroLiveEmojiDef("heart_hands", "[HEARTU]", "Heart You", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.HEART_FLOAT, 0xFFFB7185, "♥"),
        ZyroLiveEmojiDef("miss_u", "[MISSU]", "Miss You", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.TILT_CUTE, 0xFFFDA4AF, "✦"),
        ZyroLiveEmojiDef("sweet", "[SWEET]", "Sweetie", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.BOUNCE, 0xFFFBBF24, "★"),
        ZyroLiveEmojiDef("forever", "[4EVER]", "Forever", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.HEART_FLOAT, 0xFFE11D48, "♥"),
        ZyroLiveEmojiDef("promise", "[RING]", "Promise", ZyroEmojiCategory.LOVE, ZyroEmojiMotion.SPARKLE_POP, 0xFFF59E0B, "◆"),

        // ACTIONS (11 — Mint-Jade, Warm Coral & Peach)
        ZyroLiveEmojiDef("wave", "[WAVE]", "Hi Wave", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.WAVE_HI, 0xFF34D399, "✦"),
        ZyroLiveEmojiDef("hi_wave", "[HEY]", "Hey There", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.WAVE_HI, 0xFF2DD4BF, "✦"),
        ZyroLiveEmojiDef("hug", "[HUG]", "Warm Hug", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.HEART_FLOAT, 0xFFFB923C, "♥"),
        ZyroLiveEmojiDef("clap", "[CLAP]", "Clap Clap", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.BOUNCE, 0xFFFBBF24, "✨"),
        ZyroLiveEmojiDef("dance", "[DANCE]", "Dance", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.SPIN_PARTY, 0xFFA78BFA, "♪"),
        ZyroLiveEmojiDef("dance_hip", "[GROOVE]", "Groove", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.BOUNCE, 0xFF34D399, "♫"),
        ZyroLiveEmojiDef("dj", "[DJ]", "DJ Drop", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.SPIN_PARTY, 0xFFC084FC, "♫"),
        ZyroLiveEmojiDef("sing", "[SING]", "Singing", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.SPIN_PARTY, 0xFFF472B6, "♪"),
        ZyroLiveEmojiDef("play", "[PLAY]", "Gaming", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.BOUNCE, 0xFF2DD4BF, "⚡"),
        ZyroLiveEmojiDef("salute", "[SALUTE]", "Salute", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.SPARKLE_POP, 0xFFF59E0B, "✦"),
        ZyroLiveEmojiDef("think", "[THINK]", "Hmm...", ZyroEmojiCategory.ACTIONS, ZyroEmojiMotion.TILT_CUTE, 0xFFA78BFA, "?"),

        // MOODS (11 — Honey-Gold, Apricot Cream & Soft Rose)
        ZyroLiveEmojiDef("happy", "[HAPPY]", "Happy", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.BOUNCE, 0xFFFACC15, "⭐"),
        ZyroLiveEmojiDef("laugh", "[LAUGH]", "Haha!", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.LAUGH_SHAKE, 0xFFFBBF24, "✨"),
        ZyroLiveEmojiDef("cry", "[CRY]", "Crying", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.TEARS, 0xFFFB923C, "●"),
        ZyroLiveEmojiDef("blush", "[BLUSH]", "Blush", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.TILT_CUTE, 0xFFFF8FAB, "✦"),
        ZyroLiveEmojiDef("shy", "[SHY]", "Shy Peek", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.TILT_CUTE, 0xFFFDA4AF, "✦"),
        ZyroLiveEmojiDef("angry", "[ANGRY]", "Hmph!", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.ANGRY_SHAKE, 0xFFEF4444, "💢"),
        ZyroLiveEmojiDef("shock", "[SHOCK]", "Whoa!", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.SPARKLE_POP, 0xFFF59E0B, "⚡"),
        ZyroLiveEmojiDef("sad", "[SAD]", "Aww Sad", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.TILT_CUTE, 0xFFF9A8D4, "●"),
        ZyroLiveEmojiDef("sleep", "[SLEEP]", "Sleepy", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.SLEEP_ZZZ, 0xFFA78BFA, "Z"),
        ZyroLiveEmojiDef("jealous", "[JELLY]", "Pouty", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.ANGRY_SHAKE, 0xFFFB7185, "!"),
        ZyroLiveEmojiDef("shrug", "[SHRUG]", "Oh Well", ZyroEmojiCategory.MOODS, ZyroEmojiMotion.TILT_CUTE, 0xFFFBBF24, "?"),

        // CELEBRATE / PARTY (10 — Champagne Gold & Coral Sunset)
        ZyroLiveEmojiDef("party", "[PARTY]", "Party!", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.SPIN_PARTY, 0xFFFFD166, "★"),
        ZyroLiveEmojiDef("cheers", "[CHEERS]", "Cheers", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.BOUNCE, 0xFFFBBF24, "✨"),
        ZyroLiveEmojiDef("boom", "[BOOM]", "Sparkle", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.SPARKLE_POP, 0xFFFF6B6B, "✦"),
        ZyroLiveEmojiDef("trophy", "[WIN]", "Winner", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.FIRE_PULSE, 0xFFF59E0B, "★"),
        ZyroLiveEmojiDef("confetti", "[YAY]", "Yay!", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.SPIN_PARTY, 0xFFF472B6, "★"),
        ZyroLiveEmojiDef("bday", "[BDAY]", "Birthday", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.BOUNCE, 0xFFFB923C, "✦"),
        ZyroLiveEmojiDef("mvp", "[MVP]", "MVP", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.FIRE_PULSE, 0xFFFFD54F, "★"),
        ZyroLiveEmojiDef("encore", "[ENCORE]", "Encore", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.SPIN_PARTY, 0xFFC084FC, "♫"),
        ZyroLiveEmojiDef("bravo", "[BRAVO]", "Bravo!", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.BOUNCE, 0xFF34D399, "✨"),
        ZyroLiveEmojiDef("hype", "[HYPE]", "Hype!", ZyroEmojiCategory.CELEBRATE, ZyroEmojiMotion.FIRE_PULSE, 0xFFFB923C, "⚡"),

        // VIP / VIBE (10 — Royal Amethyst, Rose-Gold & Starlight Gold)
        ZyroLiveEmojiDef("crown", "[CROWN]", "VIP King", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.FIRE_PULSE, 0xFFFFD54F, "✦"),
        ZyroLiveEmojiDef("cool", "[COOL]", "Stylish", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.SPARKLE_POP, 0xFFC084FC, "◆"),
        ZyroLiveEmojiDef("fire", "[FIRE]", "On Fire", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.FIRE_PULSE, 0xFFFF6B35, "▲"),
        ZyroLiveEmojiDef("star", "[STAR]", "Starstruck", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.SPARKLE_POP, 0xFFFACC15, "★"),
        ZyroLiveEmojiDef("funny", "[FUNNY]", "Goofy", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.LAUGH_SHAKE, 0xFFFB923C, "★"),
        ZyroLiveEmojiDef("mind", "[MIND]", "MindBlown", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.SPIN_PARTY, 0xFFE879F9, "✦"),
        ZyroLiveEmojiDef("swag", "[SWAG]", "Swag", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.SPARKLE_POP, 0xFFF59E0B, "◆"),
        ZyroLiveEmojiDef("chill", "[CHILL]", "Chill", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.TILT_CUTE, 0xFF34D399, "●"),
        ZyroLiveEmojiDef("electric", "[ZAP]", "Electric", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.FIRE_PULSE, 0xFFFBBF24, "⚡"),
        ZyroLiveEmojiDef("boss", "[BOSS]", "Boss", ZyroEmojiCategory.VIBE, ZyroEmojiMotion.SPARKLE_POP, 0xFFA855F7, "◆"),

        // CHAT (10 — Warm Peach, Rose-Gold & Lavender)
        ZyroLiveEmojiDef("hi", "[HI]", "Hello!", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.WAVE_HI, 0xFFF472B6, "✦"),
        ZyroLiveEmojiDef("bye", "[BYE]", "Bye Bye", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.WAVE_HI, 0xFFFDA4AF, "✦"),
        ZyroLiveEmojiDef("thanks", "[TY]", "Thanks!", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.HEART_FLOAT, 0xFFFB7185, "♥"),
        ZyroLiveEmojiDef("gg", "[GG]", "GG!", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.SPARKLE_POP, 0xFF34D399, "★"),
        ZyroLiveEmojiDef("omg", "[OMG]", "OMG!", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.LAUGH_SHAKE, 0xFFFB923C, "!"),
        ZyroLiveEmojiDef("lol", "[LOL]", "ROFL", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.LAUGH_SHAKE, 0xFFFBBF24, "★"),
        ZyroLiveEmojiDef("sorry", "[SRY]", "Sorry", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.TILT_CUTE, 0xFFA78BFA, "●"),
        ZyroLiveEmojiDef("nice", "[NICE]", "Nice!", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.BOUNCE, 0xFF2DD4BF, "✨"),
        ZyroLiveEmojiDef("wait", "[WAIT]", "Hold On", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.TILT_CUTE, 0xFFF59E0B, "?"),
        ZyroLiveEmojiDef("gn", "[GN]", "Goodnight", ZyroEmojiCategory.CHAT, ZyroEmojiMotion.SLEEP_ZZZ, 0xFFC084FC, "Z")
    )

    fun byId(id: String): ZyroLiveEmojiDef? = catalog.firstOrNull { it.id == id }
    fun byEmojiChar(char: String): ZyroLiveEmojiDef? =
        catalog.firstOrNull { it.emoji == char.trim() || it.label.equals(char.trim(), ignoreCase = true) }

    fun encodeMeta(eventId: String, def: ZyroLiveEmojiDef, seatIndex: Int, senderUid: String): String =
        listOf(eventId, def.id, def.label, seatIndex.toString(), senderUid).joinToString("|").take(290)

    fun encodeRawEmojiMeta(eventId: String, rawEmoji: String, seatIndex: Int, senderUid: String): String =
        listOf(eventId, "raw:${rawEmoji.take(12)}", "React", seatIndex.toString(), senderUid).joinToString("|").take(290)

    fun decodeMeta(meta: String, fallbackUid: String, fallbackMs: Long): LiveEmojiBurst? {
        val parts = meta.split("|")
        if (parts.size < 3) return null
        val seatIdx = if (parts.size >= 6) parts.getOrNull(4)?.toIntOrNull() ?: -1 else parts.getOrNull(3)?.toIntOrNull() ?: -1
        val sender = (if (parts.size >= 6) parts.getOrNull(5) else parts.getOrNull(4))?.ifBlank { fallbackUid } ?: fallbackUid
        val token = parts[1]
        if (token.startsWith("raw:")) {
            val raw = token.removePrefix("raw:").trim()
            if (raw.isBlank()) return null
            return LiveEmojiBurst(
                eventId = parts[0],
                senderUid = sender,
                seatIndex = seatIdx,
                emojiDef = rawFallbackDef,
                createdAtMs = fallbackMs,
                rawEmoji = raw
            )
        }
        val def = byId(token) ?: byEmojiChar(parts[2]) ?: return null
        return LiveEmojiBurst(
            eventId = parts[0],
            senderUid = sender,
            seatIndex = seatIdx,
            emojiDef = def,
            createdAtMs = fallbackMs
        )
    }

    fun makeRawBurst(eventId: String, rawEmoji: String, senderUid: String, seatIndex: Int): LiveEmojiBurst =
        LiveEmojiBurst(
            eventId = eventId,
            senderUid = senderUid,
            seatIndex = seatIndex,
            emojiDef = rawFallbackDef,
            createdAtMs = System.currentTimeMillis(),
            rawEmoji = rawEmoji.take(12)
        )
}

/** Backwards-compatible wrapper pointing to ZYRO's new signature cute VIP animated mascot emojis. */
@Composable
fun ZyroBlueVectorEmoji(
    def: ZyroLiveEmojiDef,
    t: Float,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    ZyroCuteVectorEmoji(def = def, t = t, size = size, modifier = modifier)
}

/**
 * 100% original ZYRO cute plush VIP animated mascot emojis drawn via Compose Canvas.
 * Signature warm rose-gold / honey-peach / lavender-pearl / mint palettes with adorable kitty/fox ears,
 * big starry kawaii eyes, rosy blush cheeks, and live animated props (waving Hi paw, shooting Cupid love arrow,
 * blowing flying kiss heart, clapping paws, DJ headphones, sparkle crown & moving tears).
 */
@Composable
fun ZyroCuteVectorEmoji(
    def: ZyroLiveEmojiDef,
    t: Float,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val wave = sin(t * PI * 2.0).toFloat()
    val pulse = 0.5f + 0.5f * wave
    val blink = if (def.id in setOf("happy", "blush", "cute", "hug", "hi", "wave", "hi_wave", "sweet", "nice")) {
        ((t * 1.15f) % 1f) > 0.93f
    } else false

    val palette = remember(def.category, def.id) {
        when {
            def.id == "angry" || def.id == "jealous" -> listOf(Color(0xFFFFD6D6), Color(0xFFFF6B6B), Color(0xFFC81E4A), Color(0xFF6B0F2A))
            def.id == "fire" || def.id == "hype" -> listOf(Color(0xFFFFF3B0), Color(0xFFFF9F1C), Color(0xFFEA580C), Color(0xFF7C2D12))
            def.category == ZyroEmojiCategory.LOVE -> listOf(Color(0xFFFFECF2), Color(0xFFFF8FAB), Color(0xFFFB4B7C), Color(0xFF9D174D))
            def.category == ZyroEmojiCategory.ACTIONS -> listOf(Color(0xFFECFDF5), Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF065F46))
            def.category == ZyroEmojiCategory.CELEBRATE -> listOf(Color(0xFFFFFBEB), Color(0xFFFCD34D), Color(0xFFF59E0B), Color(0xFF9A3412))
            def.category == ZyroEmojiCategory.VIBE -> listOf(Color(0xFFFAF5FF), Color(0xFFD8B4FE), Color(0xFFA855F7), Color(0xFF581C87))
            def.category == ZyroEmojiCategory.CHAT -> listOf(Color(0xFFFFF1F2), Color(0xFFFDA4AF), Color(0xFFF472B6), Color(0xFF86198F))
            else -> listOf(Color(0xFFFFFBEB), Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFB45309))
        }
    }
    val innerEarColor = when (def.category) {
        ZyroEmojiCategory.LOVE, ZyroEmojiCategory.CHAT -> Color(0xFFFFC2D4)
        ZyroEmojiCategory.ACTIONS -> Color(0xFFA7F3D0)
        ZyroEmojiCategory.VIBE -> Color(0xFFF3E8FF)
        else -> Color(0xFFFEE2B3)
    }
    val auraColor = Color(def.accentHex)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.54f
        val r = minOf(w, h) * 0.36f
        val ink = Color(0xFF2B1228)
        val white = Color.White
        val strokeW = (r * 0.105f).coerceAtLeast(1.8f)

        // 1. Warm VIP aura glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.42f + pulse * 0.20f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.48f
            ),
            radius = r * 1.48f,
            center = Offset(cx, cy)
        )

        // 2. Cute signature ZYRO plush kitty/fox ears (wiggle softly with `wave`!)
        val earWiggle = if (def.motion in setOf(ZyroEmojiMotion.WAVE_HI, ZyroEmojiMotion.BOUNCE, ZyroEmojiMotion.SPIN_PARTY)) wave * 6f else wave * 2.5f
        rotate(degrees = -earWiggle, pivot = Offset(cx - r * 0.55f, cy - r * 0.55f)) {
            val leftEar = Path().apply {
                moveTo(cx - r * 0.88f, cy - r * 0.24f)
                quadraticTo(cx - r * 1.00f, cy - r * 1.08f, cx - r * 0.62f, cy - r * 1.08f)
                quadraticTo(cx - r * 0.28f, cy - r * 1.02f, cx - r * 0.18f, cy - r * 0.68f)
                close()
            }
            drawPath(leftEar, Brush.linearGradient(listOf(palette[1], palette[2])))
            drawPath(leftEar, Color.White.copy(0.65f), style = Stroke(r * 0.055f, join = StrokeJoin.Round))
            val leftInner = Path().apply {
                moveTo(cx - r * 0.72f, cy - r * 0.42f)
                quadraticTo(cx - r * 0.78f, cy - r * 0.88f, cx - r * 0.56f, cy - r * 0.88f)
                quadraticTo(cx - r * 0.38f, cy - r * 0.82f, cx - r * 0.34f, cy - r * 0.64f)
                close()
            }
            drawPath(leftInner, innerEarColor)
        }
        rotate(degrees = earWiggle, pivot = Offset(cx + r * 0.55f, cy - r * 0.55f)) {
            val rightEar = Path().apply {
                moveTo(cx + r * 0.88f, cy - r * 0.24f)
                quadraticTo(cx + r * 1.00f, cy - r * 1.08f, cx + r * 0.62f, cy - r * 1.08f)
                quadraticTo(cx + r * 0.28f, cy - r * 1.02f, cx + r * 0.18f, cy - r * 0.68f)
                close()
            }
            drawPath(rightEar, Brush.linearGradient(listOf(palette[1], palette[2])))
            drawPath(rightEar, Color.White.copy(0.65f), style = Stroke(r * 0.055f, join = StrokeJoin.Round))
            val rightInner = Path().apply {
                moveTo(cx + r * 0.72f, cy - r * 0.42f)
                quadraticTo(cx + r * 0.78f, cy - r * 0.88f, cx + r * 0.56f, cy - r * 0.88f)
                quadraticTo(cx + r * 0.38f, cy - r * 0.82f, cx + r * 0.34f, cy - r * 0.64f)
                close()
            }
            drawPath(rightInner, innerEarColor)
        }

        // 3. Soft chubby plush oval head (squishy cute shape — wider than tall!)
        val headRectTopLeft = Offset(cx - r * 1.05f, cy - r * 0.90f)
        val headSize = Size(r * 2.10f, r * 1.82f)
        drawOval(
            brush = Brush.radialGradient(
                colors = palette,
                center = Offset(cx - r * 0.28f, cy - r * 0.34f),
                radius = r * 1.65f
            ),
            topLeft = headRectTopLeft,
            size = headSize
        )
        // Crisp luminous rim
        drawOval(
            color = Color.White.copy(alpha = 0.78f),
            topLeft = headRectTopLeft,
            size = headSize,
            style = Stroke(width = r * 0.068f)
        )
        // Glossy candy shine highlight
        rotate(degrees = -22f, pivot = Offset(cx - r * 0.34f, cy - r * 0.50f)) {
            drawOval(
                color = Color.White.copy(alpha = 0.56f),
                topLeft = Offset(cx - r * 0.60f, cy - r * 0.64f),
                size = Size(r * 0.54f, r * 0.24f)
            )
        }
        drawCircle(Color.White.copy(0.45f), r * 0.065f, Offset(cx + r * 0.14f, cy - r * 0.66f))

        // 4. Extra cute rosy blush ovals (animated gentle glow on love/blush/kiss)
        val blushAlpha = if (def.id in setOf("blush", "shy", "love", "crush", "kiss", "fly_kiss", "arrow", "heart_hands", "cute")) {
            0.70f + pulse * 0.22f
        } else 0.45f
        val blushColor = Color(0xFFFF4D7D).copy(alpha = blushAlpha)
        drawOval(blushColor, Offset(cx - r * 0.80f, cy + r * 0.04f), Size(r * 0.34f, r * 0.19f))
        drawOval(blushColor, Offset(cx + r * 0.46f, cy + r * 0.04f), Size(r * 0.34f, r * 0.19f))

        // 5. Big Kawaii Starry Eyes per expression
        val eyeY = cy - r * 0.09f
        val leftX = cx - r * 0.38f
        val rightX = cx + r * 0.38f
        when (def.id) {
            "cry" -> {
                drawCuteArc(leftX, eyeY - r * 0.04f, r * 0.21f, -15f, -150f, ink, strokeW)
                drawCuteArc(rightX, eyeY - r * 0.04f, r * 0.21f, -30f, -150f, ink, strokeW)
                val flow = (t * 2.4f) % 1f
                val tearBrush = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8)))
                drawRoundRect(tearBrush, Offset(leftX - r * 0.12f, eyeY + r * 0.04f), Size(r * 0.24f, r * (0.48f + flow * 0.24f)), CornerRadius(r * 0.12f))
                drawRoundRect(tearBrush, Offset(rightX - r * 0.12f, eyeY + r * 0.04f), Size(r * 0.24f, r * (0.48f + (1f - flow) * 0.24f)), CornerRadius(r * 0.12f))
                drawCircle(white, r * 0.055f, Offset(leftX - r * 0.04f, eyeY + r * (0.18f + flow * 0.28f)))
                drawCircle(white, r * 0.055f, Offset(rightX - r * 0.04f, eyeY + r * (0.18f + (1f - flow) * 0.28f)))
            }
            "laugh", "lol" -> {
                val p1 = Path().apply {
                    moveTo(leftX - r * 0.17f, eyeY - r * 0.15f)
                    lineTo(leftX + r * 0.13f, eyeY)
                    lineTo(leftX - r * 0.17f, eyeY + r * 0.15f)
                }
                val p2 = Path().apply {
                    moveTo(rightX + r * 0.17f, eyeY - r * 0.15f)
                    lineTo(rightX - r * 0.13f, eyeY)
                    lineTo(rightX + r * 0.17f, eyeY + r * 0.15f)
                }
                drawPath(p1, ink, style = Stroke(strokeW * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(p2, ink, style = Stroke(strokeW * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                // Happy bouncing sparkle tears
                drawCircle(Color(0xFFBAE6FD), r * 0.10f, Offset(leftX - r * 0.30f, eyeY + r * (0.10f + pulse * 0.12f)))
                drawCircle(Color(0xFFBAE6FD), r * 0.10f, Offset(rightX + r * 0.30f, eyeY + r * (0.10f + pulse * 0.12f)))
            }
            "happy", "blush", "clap", "party", "hug", "hi", "wave", "hi_wave", "bye", "thanks", "bravo", "sweet", "nice" -> {
                if (blink) {
                    drawLine(ink, Offset(leftX - r * 0.16f, eyeY), Offset(leftX + r * 0.16f, eyeY), strokeW, StrokeCap.Round)
                    drawLine(ink, Offset(rightX - r * 0.16f, eyeY), Offset(rightX + r * 0.16f, eyeY), strokeW, StrokeCap.Round)
                } else {
                    drawCuteArc(leftX, eyeY + r * 0.08f, r * 0.21f, 200f, 140f, ink, strokeW * 1.05f)
                    drawCuteArc(rightX, eyeY + r * 0.08f, r * 0.21f, 200f, 140f, ink, strokeW * 1.05f)
                }
            }
            "love", "cute", "crush", "forever", "heart_hands", "arrow", "miss_u" -> {
                val hScale = 1f + pulse * 0.22f
                drawCuteHeart(Offset(leftX, eyeY), r * 0.26f * hScale, Color(0xFFFF1E56))
                drawCuteHeart(Offset(rightX, eyeY), r * 0.26f * hScale, Color(0xFFFF1E56))
            }
            "kiss", "fly_kiss", "wink_love" -> {
                drawCuteArc(leftX, eyeY + r * 0.07f, r * 0.20f, 200f, 140f, ink, strokeW * 1.05f)
                // Big sparkly right eye
                drawCircle(ink, r * 0.18f, Offset(rightX, eyeY))
                drawCircle(white, r * 0.075f, Offset(rightX - r * 0.055f, eyeY - r * 0.06f))
                drawCircle(white.copy(0.85f), r * 0.038f, Offset(rightX + r * 0.06f, eyeY + r * 0.06f))
            }
            "star", "trophy", "mvp", "boss", "electric" -> {
                val sScale = 1f + pulse * 0.20f
                drawCuteStar(Offset(leftX, eyeY), r * 0.27f * sScale, Color(0xFFFFE066))
                drawCuteStar(Offset(rightX, eyeY), r * 0.27f * sScale, Color(0xFFFFE066))
            }
            "cool", "swag" -> {
                // Sleek rose-gold rimmed VIP shades with animated shine sweep
                val glint = (t * 1.8f) % 1f
                drawRoundRect(Color(0xFF1F1035), Offset(cx - r * 0.80f, eyeY - r * 0.22f), Size(r * 0.70f, r * 0.42f), CornerRadius(r * 0.14f))
                drawRoundRect(Color(0xFF1F1035), Offset(cx + r * 0.10f, eyeY - r * 0.22f), Size(r * 0.70f, r * 0.42f), CornerRadius(r * 0.14f))
                drawRoundRect(Color(0xFFFFD166), Offset(cx - r * 0.80f, eyeY - r * 0.22f), Size(r * 0.70f, r * 0.42f), CornerRadius(r * 0.14f), style = Stroke(r * 0.055f))
                drawRoundRect(Color(0xFFFFD166), Offset(cx + r * 0.10f, eyeY - r * 0.22f), Size(r * 0.70f, r * 0.42f), CornerRadius(r * 0.14f), style = Stroke(r * 0.055f))
                drawLine(Color(0xFFFFD166), Offset(cx - r * 0.12f, eyeY - r * 0.04f), Offset(cx + r * 0.12f, eyeY - r * 0.04f), strokeW * 0.9f)
                val gx = -r * 0.60f + glint * r * 0.42f
                drawLine(Color.White.copy(0.75f), Offset(cx + gx, eyeY - r * 0.14f), Offset(cx + gx - r * 0.16f, eyeY + r * 0.10f), strokeW * 0.55f, StrokeCap.Round)
                drawLine(Color.White.copy(0.75f), Offset(cx + r * 0.90f + gx, eyeY - r * 0.14f), Offset(cx + r * 0.74f + gx, eyeY + r * 0.10f), strokeW * 0.55f, StrokeCap.Round)
            }
            "angry", "jealous" -> {
                drawLine(ink, Offset(leftX - r * 0.20f, eyeY - r * 0.24f), Offset(leftX + r * 0.18f, eyeY - r * 0.03f), strokeW * 1.1f, StrokeCap.Round)
                drawLine(ink, Offset(rightX + r * 0.20f, eyeY - r * 0.24f), Offset(rightX - r * 0.18f, eyeY - r * 0.03f), strokeW * 1.1f, StrokeCap.Round)
                drawCircle(ink, r * 0.12f, Offset(leftX, eyeY + r * 0.10f))
                drawCircle(ink, r * 0.12f, Offset(rightX, eyeY + r * 0.10f))
                drawCircle(white, r * 0.045f, Offset(leftX - r * 0.04f, eyeY + r * 0.06f))
                drawCircle(white, r * 0.045f, Offset(rightX - r * 0.04f, eyeY + r * 0.06f))
                // Pulsing cute comic anger puff
                val puffR = r * (0.14f + pulse * 0.05f)
                drawCircle(Color(0xFFFFD166), puffR, Offset(cx + r * 0.78f, cy - r * 0.72f))
                drawCircle(Color(0xFFFF4D6D), puffR * 0.6f, Offset(cx + r * 0.78f, cy - r * 0.72f))
            }
            "shock", "mind", "omg" -> {
                drawCircle(white, r * 0.25f, Offset(leftX, eyeY))
                drawCircle(white, r * 0.25f, Offset(rightX, eyeY))
                drawCircle(ink, r * (0.11f + pulse * 0.025f), Offset(leftX, eyeY))
                drawCircle(ink, r * (0.11f + pulse * 0.025f), Offset(rightX, eyeY))
                drawCircle(white, r * 0.05f, Offset(leftX - r * 0.05f, eyeY - r * 0.06f))
                drawCircle(white, r * 0.05f, Offset(rightX - r * 0.05f, eyeY - r * 0.06f))
            }
            "sleep", "gn" -> {
                drawCuteArc(leftX, eyeY + r * 0.05f, r * 0.19f, 20f, 140f, ink, strokeW)
                drawCuteArc(rightX, eyeY + r * 0.05f, r * 0.19f, 20f, 140f, ink, strokeW)
                // Floating animated cute "Z" bubble
                val zRise = ((t * 1.4f) % 1f) * r * 0.62f
                drawCuteZ(Offset(cx + r * 0.88f, cy - r * 0.50f - zRise), r * 0.22f, Color(0xFFFFE066).copy(alpha = 1f - ((t * 1.4f) % 1f) * 0.65f))
            }
            "funny" -> {
                drawCircle(white, r * 0.23f, Offset(leftX, eyeY))
                drawCircle(ink, r * 0.12f, Offset(leftX + r * 0.03f, eyeY + r * 0.02f))
                drawCircle(white, r * 0.05f, Offset(leftX + r * 0.06f, eyeY - r * 0.04f))
                drawCuteArc(rightX, eyeY + r * 0.07f, r * 0.20f, 200f, 140f, ink, strokeW)
            }
            "sad", "sorry" -> {
                drawCircle(ink, r * 0.22f, Offset(leftX, eyeY + r * 0.02f))
                drawCircle(ink, r * 0.22f, Offset(rightX, eyeY + r * 0.02f))
                drawCircle(white, r * 0.09f, Offset(leftX - r * 0.06f, eyeY - r * 0.06f))
                drawCircle(white, r * 0.09f, Offset(rightX - r * 0.06f, eyeY - r * 0.06f))
                drawCircle(white.copy(0.85f), r * 0.045f, Offset(leftX + r * 0.06f, eyeY + r * 0.09f))
                drawCircle(white.copy(0.85f), r * 0.045f, Offset(rightX + r * 0.06f, eyeY + r * 0.09f))
            }
            else -> {
                val gazeShift = if (def.id in setOf("think", "shy")) r * 0.10f * wave else 0f
                // Big glossy kawaii anime eyes with double catchlight
                drawCircle(ink, r * 0.19f, Offset(leftX + gazeShift, eyeY))
                drawCircle(ink, r * 0.19f, Offset(rightX + gazeShift, eyeY))
                drawCircle(white, r * 0.08f, Offset(leftX - r * 0.055f + gazeShift, eyeY - r * 0.06f))
                drawCircle(white, r * 0.08f, Offset(rightX - r * 0.055f + gazeShift, eyeY - r * 0.06f))
                drawCircle(Color(0xFFFFD6E0), r * 0.042f, Offset(leftX + r * 0.06f + gazeShift, eyeY + r * 0.07f))
                drawCircle(Color(0xFFFFD6E0), r * 0.042f, Offset(rightX + r * 0.06f + gazeShift, eyeY + r * 0.07f))
            }
        }

        // 6. Cute Mouth (tiny cat-w smile or joyful open mouth)
        val mouthY = cy + r * 0.25f
        when (def.id) {
            "laugh", "lol", "happy", "party", "star", "dance", "confetti", "bday", "cheers", "dance_hip", "sing", "encore", "hype", "bravo", "boom" -> {
                val mOpen = r * (0.26f + pulse * 0.09f)
                val mouthPath = Path().apply {
                    moveTo(cx - r * 0.32f, mouthY - r * 0.05f)
                    quadraticTo(cx, mouthY - r * 0.01f, cx + r * 0.32f, mouthY - r * 0.05f)
                    quadraticTo(cx, mouthY + mOpen * 1.48f, cx - r * 0.32f, mouthY - r * 0.05f)
                    close()
                }
                drawPath(mouthPath, ink)
                drawOval(Color(0xFFFF5E8E), Offset(cx - r * 0.15f, mouthY + r * 0.10f), Size(r * 0.30f, r * 0.17f))
            }
            "cry" -> {
                val cryMouth = Path().apply {
                    moveTo(cx - r * 0.28f, mouthY + r * 0.24f)
                    quadraticTo(cx, mouthY - r * 0.14f, cx + r * 0.28f, mouthY + r * 0.24f)
                    close()
                }
                drawPath(cryMouth, ink)
            }
            "shock", "mind", "sleep", "omg", "gn" -> {
                drawOval(ink, Offset(cx - r * 0.14f, mouthY - r * 0.04f), Size(r * 0.28f, r * (if (def.id in setOf("sleep", "gn")) 0.18f + pulse * 0.08f else 0.30f)))
            }
            "angry", "jealous" -> {
                drawCuteArc(cx, mouthY + r * 0.24f, r * 0.24f, 210f, 120f, ink, strokeW)
            }
            "sad", "sorry", "shrug", "think", "wait" -> {
                drawCuteArc(cx, mouthY + r * 0.20f, r * 0.18f, 215f, 110f, ink, strokeW * 0.92f)
            }
            "funny" -> {
                drawCuteArc(cx, mouthY - r * 0.06f, r * 0.26f, 15f, 150f, ink, strokeW)
                drawRoundRect(Color(0xFFFF5E8E), Offset(cx - r * 0.11f, mouthY + r * 0.13f), Size(r * 0.22f, r * (0.24f + pulse * 0.07f)), CornerRadius(r * 0.11f))
            }
            "kiss", "fly_kiss", "wink_love" -> {
                // Cute puckered '3' kiss lips
                drawCuteArc(cx - r * 0.06f, mouthY + r * 0.02f, r * 0.11f, -80f, 175f, Color(0xFFE11D48), strokeW * 0.95f)
                drawCuteArc(cx - r * 0.06f, mouthY + r * 0.18f, r * 0.11f, -95f, 175f, Color(0xFFE11D48), strokeW * 0.95f)
            }
            else -> {
                // Signature adorable kitty/fox 'ω' smile!
                drawCuteArc(cx - r * 0.13f, mouthY - r * 0.01f, r * 0.135f, 12f, 160f, ink, strokeW * 0.85f)
                drawCuteArc(cx + r * 0.13f, mouthY - r * 0.01f, r * 0.135f, 12f, 160f, ink, strokeW * 0.85f)
            }
        }

        // 7. LIVE ANIMATED SIGNATURE PROPS!
        when {
            // 7a. Waving Cute Paw ("Hi!", "Wave", "Bye Bye")
            def.motion == ZyroEmojiMotion.WAVE_HI -> {
                val swing = wave * 28f
                val pivot = Offset(cx + r * 0.88f, cy + r * 0.42f)
                rotate(degrees = swing, pivot = pivot) {
                    // Little fluffy waving arm/paw
                    drawRoundRect(
                        color = palette[1],
                        topLeft = Offset(cx + r * 0.72f, cy - r * 0.16f),
                        size = Size(r * 0.40f, r * 0.54f),
                        cornerRadius = CornerRadius(r * 0.22f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(0.7f),
                        topLeft = Offset(cx + r * 0.72f, cy - r * 0.16f),
                        size = Size(r * 0.40f, r * 0.54f),
                        cornerRadius = CornerRadius(r * 0.22f),
                        style = Stroke(r * 0.055f)
                    )
                    // Cute pink toe beans
                    drawCircle(Color(0xFFFF8FAB), r * 0.08f, Offset(cx + r * 0.92f, cy + r * 0.10f))
                    drawCircle(Color(0xFFFF8FAB), r * 0.045f, Offset(cx + r * 0.82f, cy - r * 0.02f))
                    drawCircle(Color(0xFFFF8FAB), r * 0.045f, Offset(cx + r * 0.92f, cy - r * 0.05f))
                    drawCircle(Color(0xFFFF8FAB), r * 0.045f, Offset(cx + r * 1.02f, cy - r * 0.02f))
                }
                // Animated wave arcs
                val arcAlpha = 0.45f + pulse * 0.5f
                drawCuteArc(cx + r * 1.05f, cy - r * 0.26f, r * 0.22f, -65f, 80f, Color(0xFFFFE066).copy(arcAlpha), strokeW * 0.55f)
                drawCuteArc(cx + r * 1.05f, cy - r * 0.26f, r * 0.34f, -60f, 75f, Color(0xFFFFE066).copy(arcAlpha * 0.75f), strokeW * 0.45f)
            }

            // 7b. Shooting Cupid Love Arrow ("Love Arrow", "Heart Eyes")
            def.motion == ZyroEmojiMotion.ARROW_SHOT -> {
                val p = (t * 1.35f) % 1f
                val dx = -r * 0.32f + p * r * 0.52f
                val dy = r * 0.24f - p * r * 0.36f
                rotate(degrees = -34f, pivot = Offset(cx + dx, cy + dy)) {
                    // Golden arrow shaft
                    drawLine(
                        color = Color(0xFFFFE066),
                        start = Offset(cx - r * 1.05f + dx, cy + dy),
                        end = Offset(cx + r * 0.95f + dx, cy + dy),
                        strokeWidth = r * 0.09f,
                        cap = StrokeCap.Round
                    )
                    // Feathers at tail
                    val feather = Color(0xFFFFC2D4)
                    drawLine(feather, Offset(cx - r * 1.02f + dx, cy + dy), Offset(cx - r * 1.24f + dx, cy - r * 0.18f + dy), r * 0.07f, StrokeCap.Round)
                    drawLine(feather, Offset(cx - r * 1.02f + dx, cy + dy), Offset(cx - r * 1.24f + dx, cy + r * 0.18f + dy), r * 0.07f, StrokeCap.Round)
                    // Big glossy pink heart arrowhead
                    drawCuteHeart(Offset(cx + r * 1.00f + dx, cy + dy), r * 0.25f, Color(0xFFFF1E56))
                }
                // Trailing mini love sparks
                drawCuteHeart(Offset(cx - r * 0.85f, cy - r * (0.45f + pulse * 0.25f)), r * 0.15f, Color(0xFFFF8FAB).copy(0.9f))
                drawCuteStar(Offset(cx + r * 0.92f, cy - r * (0.62f + pulse * 0.18f)), r * 0.16f, Color(0xFFFFE066))
            }

            // 7c. Blowing Animated Flying Kiss Heart ("Kiss", "Flying Kiss", "Love Wink")
            def.motion == ZyroEmojiMotion.BLOW_KISS -> {
                val kp = (t * 1.55f) % 1f
                val kx = cx + r * (0.30f + kp * 0.95f)
                val ky = cy + r * (0.20f - kp * 0.72f) + sin(kp * PI).toFloat() * (-r * 0.16f)
                val ks = r * (0.16f + kp * 0.24f)
                drawCuteHeart(Offset(kx, ky), ks, Color(0xFFFF1E56).copy(alpha = 1f - kp * 0.35f))
                // Second trailing smaller heart
                val kp2 = (t * 1.55f + 0.45f) % 1f
                val kx2 = cx + r * (0.25f + kp2 * 0.82f)
                val ky2 = cy + r * (0.25f - kp2 * 0.60f)
                drawCuteHeart(Offset(kx2, ky2), r * (0.11f + kp2 * 0.14f), Color(0xFFFF8FAB).copy(alpha = 1f - kp2 * 0.4f))
            }

            // 7d. Two Animated Clapping Paws
            def.id == "clap" || def.id == "bravo" -> {
                val gap = abs(wave) * r * 0.18f
                drawCircle(palette[1], r * 0.22f, Offset(cx - r * 0.22f - gap, cy + r * 0.74f))
                drawCircle(palette[1], r * 0.22f, Offset(cx + r * 0.22f + gap, cy + r * 0.74f))
                drawCircle(Color(0xFFFF8FAB), r * 0.08f, Offset(cx - r * 0.22f - gap, cy + r * 0.74f))
                drawCircle(Color(0xFFFF8FAB), r * 0.08f, Offset(cx + r * 0.22f + gap, cy + r * 0.74f))
                drawCuteStar(Offset(cx, cy + r * 0.48f - pulse * r * 0.12f), r * 0.16f, Color(0xFFFFE066))
            }

            // 7e. Hugging Mini Heart Paw
            def.id == "heart_hands" || def.id == "hug" || def.id == "thanks" -> {
                val hs = 1f + pulse * 0.18f
                drawCuteHeart(Offset(cx, cy + r * 0.68f), r * 0.30f * hs, Color(0xFFFF2E63))
                drawCircle(palette[1], r * 0.17f, Offset(cx - r * 0.32f, cy + r * 0.72f))
                drawCircle(palette[1], r * 0.17f, Offset(cx + r * 0.32f, cy + r * 0.72f))
            }

            // 7f. Royal VIP Crown
            def.id in setOf("crown", "trophy", "mvp", "boss") -> {
                val crownPath = Path().apply {
                    moveTo(cx - r * 0.46f, cy - r * 0.80f)
                    lineTo(cx - r * 0.36f, cy - r * 1.24f)
                    lineTo(cx - r * 0.14f, cy - r * 0.98f)
                    lineTo(cx, cy - r * 1.34f)
                    lineTo(cx + r * 0.14f, cy - r * 0.98f)
                    lineTo(cx + r * 0.36f, cy - r * 1.24f)
                    lineTo(cx + r * 0.46f, cy - r * 0.80f)
                    close()
                }
                drawPath(crownPath, Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFB703))))
                drawPath(crownPath, Color(0xFFB45309), style = Stroke(r * 0.05f, join = StrokeJoin.Round))
                drawCircle(Color(0xFFFF1E56), r * 0.075f, Offset(cx, cy - r * 0.96f))
            }

            // 7g. Party Cone Hat + Floating Confetti
            def.id in setOf("party", "confetti", "bday", "hype", "cheers") -> {
                val hatPath = Path().apply {
                    moveTo(cx - r * 0.36f, cy - r * 0.76f)
                    lineTo(cx, cy - r * 1.34f)
                    lineTo(cx + r * 0.36f, cy - r * 0.76f)
                    close()
                }
                drawPath(hatPath, Brush.verticalGradient(listOf(Color(0xFFFF4D8D), Color(0xFFFFB703))))
                drawCircle(Color(0xFFFFF3B0), r * 0.10f, Offset(cx, cy - r * 1.34f))
                drawCuteStar(Offset(cx - r * 0.88f, cy - r * (0.42f + pulse * 0.25f)), r * 0.14f, Color(0xFFFFE066))
                drawCuteStar(Offset(cx + r * 0.90f, cy - r * (0.38f + (1f - pulse) * 0.25f)), r * 0.13f, Color(0xFF34D399))
            }

            // 7h. Glowing VIP DJ Headphones
            def.id in setOf("dj", "play", "gg", "sing", "encore") -> {
                drawArc(
                    color = Color(0xFF1F1035),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.12f, cy - r * 1.06f),
                    size = Size(r * 2.24f, r * 1.72f),
                    style = Stroke(r * 0.14f, cap = StrokeCap.Round)
                )
                val led = if (pulse > 0.5f) Color(0xFFFFD166) else Color(0xFFFF4D8D)
                drawRoundRect(Color(0xFF2D1B4E), Offset(cx - r * 1.24f, cy - r * 0.28f), Size(r * 0.28f, r * 0.56f), CornerRadius(r * 0.12f))
                drawRoundRect(led, Offset(cx - r * 1.24f, cy - r * 0.28f), Size(r * 0.28f, r * 0.56f), CornerRadius(r * 0.12f), style = Stroke(r * 0.055f))
                drawRoundRect(Color(0xFF2D1B4E), Offset(cx + r * 0.96f, cy - r * 0.28f), Size(r * 0.28f, r * 0.56f), CornerRadius(r * 0.12f))
                drawRoundRect(led, Offset(cx + r * 0.96f, cy - r * 0.28f), Size(r * 0.28f, r * 0.56f), CornerRadius(r * 0.12f), style = Stroke(r * 0.055f))
            }
        }
    }
}

private fun DrawScope.drawCuteArc(
    cx: Float,
    cy: Float,
    radius: Float,
    startAngle: Float,
    sweepAngle: Float,
    color: Color,
    strokeWidth: Float
) {
    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = Offset(cx - radius, cy - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawCuteHeart(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.68f)
        cubicTo(
            center.x - size * 1.20f, center.y - size * 0.10f,
            center.x - size * 0.62f, center.y - size * 1.04f,
            center.x, center.y - size * 0.36f
        )
        cubicTo(
            center.x + size * 0.62f, center.y - size * 1.04f,
            center.x + size * 1.20f, center.y - size * 0.10f,
            center.x, center.y + size * 0.68f
        )
        close()
    }
    drawPath(path, color)
    drawCircle(Color.White.copy(0.68f), size * 0.16f, Offset(center.x - size * 0.34f, center.y - size * 0.28f))
}

private fun DrawScope.drawCuteStar(center: Offset, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val ang = (-90.0 + i * 36.0) * PI / 180.0
        val rad = if (i % 2 == 0) radius else radius * 0.44f
        val x = center.x + (cos(ang) * rad).toFloat()
        val y = center.y + (sin(ang) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawCuteZ(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x - size * 0.45f, center.y - size * 0.45f)
        lineTo(center.x + size * 0.45f, center.y - size * 0.45f)
        lineTo(center.x - size * 0.45f, center.y + size * 0.45f)
        lineTo(center.x + size * 0.45f, center.y + size * 0.45f)
    }
    drawPath(path, color, style = Stroke(size * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** Shared smooth animation clock helper for live animated emoji picker grids. */
@Composable
fun rememberZyroEmojiClock(): Float {
    val inf = rememberInfiniteTransition(label = "zyro_emoji_clock")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "zyro_emoji_t"
    )
    return t
}

/**
 * Animated live ZYRO VIP reaction overlay rendered strictly over the SENDER'S OWN seat DP
 * (placed outside any CircleShape clip so waving paws, flying love arrows, and sparkles never glitch/clip!).
 */
@Composable
fun SeatLiveEmojiOverlay(
    burst: LiveEmojiBurst,
    modifier: Modifier = Modifier
) {
    val scale = remember(burst.eventId) { Animatable(0.25f) }
    val alpha = remember(burst.eventId) { Animatable(1f) }
    val cycle = remember(burst.eventId) { Animatable(0f) }

    LaunchedEffect(burst.eventId) {
        launch {
            scale.animateTo(1.18f, animationSpec = tween(220, easing = FastOutSlowInEasing))
            scale.animateTo(1.00f, animationSpec = tween(160))
        }
        launch {
            cycle.animateTo(
                targetValue = 3.2f,
                animationSpec = tween(ZyroLiveEmojis.LIVE_DURATION_MS.toInt(), easing = LinearEasing)
            )
        }
        delay(ZyroLiveEmojis.LIVE_DURATION_MS - 420L)
        alpha.animateTo(0f, animationSpec = tween(420))
    }

    val t = cycle.value
    val wave = sin(t * PI * 2.0).toFloat()
    val rot = when (burst.emojiDef.motion) {
        ZyroEmojiMotion.LAUGH_SHAKE, ZyroEmojiMotion.ANGRY_SHAKE -> wave * 13f
        ZyroEmojiMotion.TILT_CUTE -> wave * 9f
        ZyroEmojiMotion.SPIN_PARTY -> wave * 12f
        ZyroEmojiMotion.WAVE_HI -> wave * 5f
        else -> wave * 3f
    }
    val bobY = when (burst.emojiDef.motion) {
        ZyroEmojiMotion.BOUNCE -> -abs(wave) * 12f
        ZyroEmojiMotion.HEART_FLOAT, ZyroEmojiMotion.BLOW_KISS -> -abs(wave) * 9f - 4f
        ZyroEmojiMotion.FIRE_PULSE -> -abs(wave) * 8f
        else -> wave * 4f
    }
    val accent = Color(burst.emojiDef.accentHex)
    val pProgress = (t % 1f)

    Box(
        modifier = modifier
            .alpha(alpha.value)
            .size(92.dp),
        contentAlignment = Alignment.Center
    ) {
        // Warm VIP Champagne-Gold & Sakura rotating sparkle halo (zero clipping!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = size.minDimension * 0.42f
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        Color(0xFFFFD166).copy(alpha = 0.88f),
                        accent.copy(alpha = 0.25f),
                        Color(0xFFFF8FAB).copy(alpha = 0.92f),
                        Color(0xFFFFD166).copy(alpha = 0.88f)
                    )
                ),
                radius = outerR,
                center = Offset(cx, cy),
                style = Stroke(width = 3.0f)
            )
            // Orbiting golden starlight sparkles & mini rose hearts
            for (i in 0 until 6) {
                val ang = (t * 2.4f + i * (PI / 3.0))
                val dist = outerR * (0.94f + pProgress * 0.14f)
                val px = cx + (cos(ang) * dist).toFloat()
                val py = cy + (sin(ang) * dist).toFloat()
                if (i % 2 == 0) {
                    drawCuteStar(Offset(px, py), 5.5f, Color(0xFFFFF3B0))
                } else {
                    drawCuteHeart(Offset(px, py), 5.0f, Color(0xFFFF6B9E))
                }
            }
        }

        // Main live animated character OR raw Unicode emoji fallback
        Box(
            modifier = Modifier
                .size(72.dp)
                .scale(scale.value * if (burst.emojiDef.motion == ZyroEmojiMotion.FIRE_PULSE) 1f + abs(wave) * 0.10f else 1f)
                .graphicsLayer {
                    rotationZ = rot
                    translationY = bobY
                }
                .background(
                    Brush.radialGradient(listOf(accent.copy(alpha = 0.45f), Color.Transparent)),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (burst.rawEmoji.isNotBlank()) {
                Text(
                    text = burst.rawEmoji,
                    fontSize = 40.sp
                )
            } else {
                ZyroCuteVectorEmoji(
                    def = burst.emojiDef,
                    t = t,
                    size = 68.dp
                )
            }
        }

        // Crisp VIP rose-gold pill label at bottom (only for named ZYRO reactions)
        if (burst.rawEmoji.isBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color(0xEE2B1033), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFFFD166).copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = burst.emojiDef.label,
                    color = Color(0xFFFFF3B0),
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp,
                    maxLines = 1
                )
            }
        }
    }
}
