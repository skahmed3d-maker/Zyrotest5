package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GiftAnimationEvent
import com.example.data.GiftAudioPlayer
import com.example.data.GiftSfxResolver
import com.example.data.GiftSoundPrefs
import com.example.data.ZyroDomainRules
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class LiveEliminationStyle {
    LAMBORGHINI,
    RAINBOW_LAMBORGHINI,
    TIGER_ROAR,
    DIAMOND_JET,
    ROYAL_YACHT,
    SOVEREIGN_CROWN,
    MYTHIC_BEAST,
    MYTHIC_PALACE
}

fun resolveLiveEliminationStyle(giftId: String, coinCost: Long): LiveEliminationStyle? {
    val id = giftId.lowercase()
    return when {
        id == ZyroDomainRules.RAINBOW_LAMBORGHINI_GIFT_ID || ("rainbow" in id && "lambo" in id) -> LiveEliminationStyle.RAINBOW_LAMBORGHINI
        id == ZyroDomainRules.LAMBORGHINI_GIFT_ID || "lambo" in id || "hyper_car" in id || "sports_car" in id || "superbike" in id -> LiveEliminationStyle.LAMBORGHINI
        id == ZyroDomainRules.ROYAL_TIGER_GIFT_ID || "tiger" in id || "wolf" in id || "sphinx" in id -> LiveEliminationStyle.TIGER_ROAR
        id == ZyroDomainRules.DIAMOND_JET_GIFT_ID || id == ZyroDomainRules.IMPERIAL_PRIVATE_JET_GIFT_ID || "jet" in id -> LiveEliminationStyle.DIAMOND_JET
        id == ZyroDomainRules.ROYAL_YACHT_GIFT_ID || "yacht" in id || "ferry" in id -> LiveEliminationStyle.ROYAL_YACHT
        id == ZyroDomainRules.SOVEREIGN_CROWN_GIFT_ID || "crown" in id -> LiveEliminationStyle.SOVEREIGN_CROWN
        "dragon" in id || "flame_wolf" in id -> LiveEliminationStyle.MYTHIC_BEAST
        "phoenix" in id || "castle" in id || "palace" in id || "villa" in id || "sky_cruiser" in id || "sky_mirage" in id -> LiveEliminationStyle.MYTHIC_PALACE
        coinCost >= 5_000L -> LiveEliminationStyle.MYTHIC_PALACE
        else -> null
    }
}

/**
 * Plays a full-length stereo MP3 SFX from `res/raw/` synchronized with a live gift elimination,
 * strictly silent when Sound Effects are muted, and cleanly released on dispose.
 */
@Composable
private fun SyncedGiftSoundPlayer(
    eventId: Long,
    @RawRes rawResId: Int,
    durationMs: Long,
    shouldDuck: Boolean,
    soundEnabled: Boolean
) {
    val context = LocalContext.current
    val effectiveSound = soundEnabled && GiftSoundPrefs.isSoundEnabled(context)

    DisposableEffect(eventId, rawResId, durationMs, shouldDuck, effectiveSound) {
        if (!effectiveSound) {
            return@DisposableEffect onDispose {}
        }
        val token = GiftAudioPlayer.play(
            context = context,
            rawResId = rawResId,
            durationMs = durationMs,
            shouldDuck = shouldDuck,
            volume = 0.96f
        )
        onDispose {
            GiftAudioPlayer.stopIfToken(token)
        }
    }
}

/**
 * High-impact, 60fps full-screen live-motion elimination engine for flagship ZYRO gifts:
 * - Lamborghini (250K): Front-charging perspective zoom, highway speedlines, blazing headlights, tire smoke & V12 roar.
 * - Rainbow Lamborghini (600K): Holographic prism tunnel, rainbow underglow cones, RGB speed streaks & V12 roar.
 * - Royal Tiger (50K): Lunging/roaring golden tiger, camera shake, blazing eye flash, sonic shockwaves & fierce roar.
 * - Diamond Jet (350K), Royal Yacht (500K), Sovereign Crown (13L), Dragon (8L), Phoenix (9.5L), Palace (11L).
 *
 * Uses pure-black studio renders blended with radial feathering + dynamic Canvas VFX so vehicles & beasts
 * appear live directly over the voice room while mic, chat, and controls stay 100% interactive.
 */
@Composable
fun LuxuryLiveEliminationOverlay(
    event: GiftAnimationEvent,
    style: LiveEliminationStyle,
    soundEnabled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val durationMs = remember(event.id, event.gift.id, event.gift.coinCost, event.isComboStep) {
        if (event.isComboStep) 4_800L
        else ZyroDomainRules.giftDurationMsFor(event.gift.id, event.gift.coinCost).coerceIn(6_500L, 12_000L)
    }

    @RawRes
    val sfxResId = remember(event.gift.id, event.gift.name, event.gift.coinCost) {
        GiftSfxResolver.rawResIdFor(event.gift)
    }
    SyncedGiftSoundPlayer(
        eventId = event.id,
        rawResId = sfxResId,
        durationMs = durationMs,
        shouldDuck = GiftSfxResolver.shouldDuckRoomMusic(event.gift),
        soundEnabled = soundEnabled
    )

    val progress = remember(event.id, event.comboCount) { Animatable(0f) }
    LaunchedEffect(event.id, event.comboCount) {
        progress.animateTo(1f, tween(durationMs.toInt(), easing = LinearEasing))
        delay(60L)
        onFinished()
    }

    val p = progress.value
    val overallAlpha = when {
        p < 0.05f -> (p / 0.05f).coerceIn(0f, 1f)
        p > 0.90f -> ((1f - p) / 0.10f).coerceIn(0f, 1f)
        else -> 1f
    }

    // Dynamic perspective zoom: rushes straight out of the horizon directly at the camera!
    val heroScale = when (style) {
        LiveEliminationStyle.LAMBORGHINI, LiveEliminationStyle.RAINBOW_LAMBORGHINI -> when {
            p < 0.24f -> {
                val t = p / 0.24f
                0.16f + (t * t) * 0.96f
            }
            p < 0.72f -> 1.12f + sin(((p - 0.24f) / 0.48f) * PI * 3.0).toFloat() * 0.06f
            else -> 1.12f + ((p - 0.72f) / 0.28f) * 0.56f // final turbo zoom past camera!
        }
        LiveEliminationStyle.TIGER_ROAR -> when {
            p < 0.52f -> {
                // Phase 1: Walking/stalking forward steadily toward the room!
                val t = p / 0.52f
                0.24f + (t * t * 0.15f + t * 0.85f) * 0.86f + kotlin.math.abs(sin(t * PI * 6.0)).toFloat() * 0.04f
            }
            p < 0.78f -> {
                // Phase 2: Sudden halt & ferocious rearing roar toward the sky!
                val t = (p - 0.52f) / 0.26f
                1.10f + sin(t * PI).toFloat() * 0.28f
            }
            else -> 1.18f + ((p - 0.78f) / 0.22f) * 0.36f
        }
        LiveEliminationStyle.DIAMOND_JET -> when {
            p < 0.28f -> 0.16f + (p / 0.28f) * 0.92f
            p < 0.76f -> 1.08f + sin(p * 12f) * 0.045f
            else -> 1.08f + ((p - 0.76f) / 0.24f) * 0.58f
        }
        else -> when {
            p < 0.22f -> 0.22f + (p / 0.22f) * 0.88f
            p < 0.80f -> 1.10f + sin(p * 10f) * 0.045f
            else -> 1.10f + ((p - 0.80f) / 0.20f) * 0.28f
        }
    }

    // Authentic camera shake during roaring / V12 redline peaks
    val shakeStrength = when (style) {
        LiveEliminationStyle.TIGER_ROAR -> when {
            p in 0.52f..0.78f -> (1f - (p - 0.52f) / 0.26f * 0.35f) * 18f // thunderous roar shake!
            p < 0.52f -> kotlin.math.abs(sin(p * 18f)).coerceAtLeast(0f) * 3.5f // heavy paw steps!
            else -> 0f
        }
        LiveEliminationStyle.LAMBORGHINI, LiveEliminationStyle.RAINBOW_LAMBORGHINI ->
            if (p in 0.20f..0.38f || p > 0.74f) 9f else 0f
        LiveEliminationStyle.SOVEREIGN_CROWN -> if (p in 0.18f..0.30f) 6f else 0f
        else -> 0f
    }
    val shakeX = if (shakeStrength > 0f) {
        if (style == LiveEliminationStyle.TIGER_ROAR && p < 0.52f) sin(p * PI * 6.0).toFloat() * 16f
        else sin(p * 170f) * shakeStrength
    } else 0f
    val shakeY = if (shakeStrength > 0f) cos(p * 210f) * shakeStrength * 0.7f else 0f

    // Vertical path so vehicles drive DOWN toward camera, jet swoops down, tiger walks forward then rears upward roaring
    val heroTranslateY = when (style) {
        LiveEliminationStyle.LAMBORGHINI, LiveEliminationStyle.RAINBOW_LAMBORGHINI -> when {
            p < 0.24f -> -120f + (p / 0.24f) * 140f
            p > 0.72f -> 20f + ((p - 0.72f) / 0.28f) * 90f
            else -> 20f + sin(p * 24f) * 4f
        }
        LiveEliminationStyle.DIAMOND_JET -> when {
            p < 0.28f -> -160f + (p / 0.28f) * 150f
            else -> -10f + sin(p * 9f) * 14f
        }
        LiveEliminationStyle.ROYAL_YACHT -> sin(p * 8f) * 12f
        LiveEliminationStyle.TIGER_ROAR -> when {
            p < 0.52f -> {
                val t = p / 0.52f
                -90f + t * 115f - kotlin.math.abs(sin(t * PI * 6.0)).toFloat() * 20f // rhythmic paw-stride walk!
            }
            p < 0.78f -> {
                val t = (p - 0.52f) / 0.26f
                25f - sin(t * PI).toFloat() * 88f // lunges & roars straight UPWARD!
            }
            else -> 12f
        }
        else -> sin(p * 7f) * 10f
    }

    val isRainbow = style == LiveEliminationStyle.RAINBOW_LAMBORGHINI
    val primaryColor = when (style) {
        LiveEliminationStyle.RAINBOW_LAMBORGHINI -> Color(0xFF00F5FF)
        LiveEliminationStyle.ROYAL_YACHT -> Color(0xFF38BDF8)
        LiveEliminationStyle.DIAMOND_JET -> Color(0xFF7DD3FC)
        LiveEliminationStyle.TIGER_ROAR, LiveEliminationStyle.MYTHIC_BEAST -> Color(0xFFFF6B00)
        LiveEliminationStyle.SOVEREIGN_CROWN -> Color(0xFFFFD54F)
        else -> ChampagneGold
    }
    val rainbowColors = remember {
        listOf(
            Color(0xFFFF006E),
            Color(0xFFFFBE0B),
            Color(0xFF06D6A0),
            Color(0xFF00F5FF),
            Color(0xFF8338EC),
            Color(0xFFFF006E)
        )
    }

    @DrawableRes
    val artworkRes = remember(event.gift.id, style) {
        exactFlagshipGiftDrawableOrNull(event.gift.id) ?: when (style) {
            LiveEliminationStyle.RAINBOW_LAMBORGHINI -> R.drawable.gift_rainbow_lamborghini_1797879033803
            LiveEliminationStyle.LAMBORGHINI -> R.drawable.gift_lamborghini_1797879033092
            LiveEliminationStyle.TIGER_ROAR -> R.drawable.gift_royal_tiger_1797874016920
            LiveEliminationStyle.DIAMOND_JET -> R.drawable.gift_diamond_jet_1797879034470
            LiveEliminationStyle.ROYAL_YACHT -> R.drawable.gift_royal_yacht_1797879033971
            LiveEliminationStyle.SOVEREIGN_CROWN -> R.drawable.gift_sovereign_crown_1797879033610
            LiveEliminationStyle.MYTHIC_BEAST -> R.drawable.img_gift_imperial_dragon_1797936932728
            LiveEliminationStyle.MYTHIC_PALACE -> R.drawable.img_gift_palace_fx_1797768111132
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overallAlpha)
            .graphicsLayer {
                translationX = shakeX
                translationY = shakeY
            }
            .background(
                Brush.radialGradient(
                    colors = when {
                        isRainbow -> listOf(Color(0x993B0764), Color(0x88090826), Color(0x55000000))
                        style == LiveEliminationStyle.TIGER_ROAR -> listOf(Color(0xB34A1902), Color(0x88140702), Color(0x4D050206))
                        style == LiveEliminationStyle.SOVEREIGN_CROWN -> listOf(Color(0xB34E2E04), Color(0x881A0E2D), Color(0x5005030B))
                        else -> listOf(Color(0x991F1406), Color(0x800B0B1D), Color(0x4D03030A))
                    }
                )
            )
            .testTag("luxury_live_elimination_${event.gift.id}"),
        contentAlignment = Alignment.Center
    ) {
        // BACKGROUND VFX: 3D perspective road / rainbow neon tunnel / sun rays / shockwaves / storm
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.44f
            val minDim = size.minDimension

            when (style) {
                LiveEliminationStyle.LAMBORGHINI, LiveEliminationStyle.RAINBOW_LAMBORGHINI -> {
                    // 3D highway / neon tunnel rushing toward the viewer
                    val laneCount = if (isRainbow) 16 else 10
                    for (i in 0 until laneCount) {
                        val angle = (i.toDouble() / laneCount) * 2.0 * PI + (if (isRainbow) p * 0.5 else 0.0)
                        val ex = cx + (cos(angle) * size.width * 1.1f).toFloat()
                        val ey = cy + (sin(angle) * size.height * 0.95f).toFloat()
                        val lineColor = if (isRainbow) rainbowColors[i % rainbowColors.size] else ChampagneGold
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(Color.Transparent, lineColor.copy(alpha = 0.65f)),
                                start = Offset(cx, cy),
                                end = Offset(ex, ey)
                            ),
                            start = Offset(cx, cy),
                            end = Offset(ex, ey),
                            strokeWidth = if (isRainbow) 6f else 4f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Flashing perspective speed-dashes down the road
                    for (s in 0 until 8) {
                        val sp = ((p * 4.5f + s * 0.125f) % 1f)
                        val yTop = cy + sp * sp * (size.height * 0.58f)
                        val yBot = (yTop + 24f + sp * 75f).coerceAtMost(size.height)
                        val roadColor = if (isRainbow) rainbowColors[s % rainbowColors.size] else Color.White
                        drawLine(
                            color = roadColor.copy(alpha = (1f - sp) * 0.72f),
                            start = Offset(cx, yTop),
                            end = Offset(cx, yBot),
                            strokeWidth = 4f + sp * 10f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Blinding dual headlight beam cones sweeping forward across the room!
                    val beamAlpha = if (p in 0.15f..0.85f) 0.34f + sin(p * 26f) * 0.08f else 0.18f
                    val leftCone = Path().apply {
                        moveTo(cx - minDim * 0.14f, cy + minDim * 0.04f)
                        lineTo(0f, size.height)
                        lineTo(cx * 0.92f, size.height)
                        close()
                    }
                    val rightCone = Path().apply {
                        moveTo(cx + minDim * 0.14f, cy + minDim * 0.04f)
                        lineTo(cx * 1.08f, size.height)
                        lineTo(size.width, size.height)
                        close()
                    }
                    val coneBrush = Brush.verticalGradient(
                        listOf(
                            (if (isRainbow) Color(0xFF00F5FF) else Color(0xFFFFF3C4)).copy(alpha = beamAlpha),
                            (if (isRainbow) Color(0xFFFF00E5) else ChampagneGold).copy(alpha = beamAlpha * 0.35f),
                            Color.Transparent
                        )
                    )
                    drawPath(leftCone, coneBrush)
                    drawPath(rightCone, coneBrush)

                    // Rainbow pulsing tunnel rings
                    if (isRainbow) {
                        for (r in 0 until 6) {
                            val rp = ((p * 3.0f) - r * 0.16f).mod(1f)
                            drawCircle(
                                color = rainbowColors[r % rainbowColors.size].copy(alpha = (1f - rp) * 0.75f),
                                radius = minDim * (0.06f + rp * rp * 0.92f),
                                center = Offset(cx, cy),
                                style = Stroke(width = 6f + rp * 8f)
                            )
                        }
                    }
                }
                LiveEliminationStyle.TIGER_ROAR, LiveEliminationStyle.MYTHIC_BEAST -> {
                    // Fierce roaring flash burst!
                    val roarFlash = if (p in 0.17f..0.34f) sin(((p - 0.17f) / 0.17f) * PI).toFloat() else 0f
                    if (roarFlash > 0f) {
                        drawRect(color = Color(0xFFFFD166).copy(alpha = roarFlash * 0.38f))
                    }
                    // Rotating blazing sun-fire rays
                    for (i in 0 until 18) {
                        val angle = (i.toDouble() / 18.0) * 2.0 * PI + p * 1.8
                        val ex = cx + (cos(angle) * minDim * 0.95f).toFloat()
                        val ey = cy + (sin(angle) * minDim * 0.95f).toFloat()
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(Color(0xFFFFB703).copy(alpha = 0.42f), Color.Transparent),
                                start = Offset(cx, cy),
                                end = Offset(ex, ey)
                            ),
                            start = Offset(cx, cy),
                            end = Offset(ex, ey),
                            strokeWidth = if (i % 2 == 0) 24f else 11f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Expanding roaring sonic shockwave rings
                    for (r in 0 until 5) {
                        val rp = ((p * 2.6f) - r * 0.20f).coerceIn(0f, 1f)
                        if (rp > 0f && rp < 1f) {
                            drawCircle(
                                color = (if (r % 2 == 0) ChampagneGold else Color(0xFFFF4500)).copy(alpha = (1f - rp) * 0.85f),
                                radius = minDim * (0.10f + rp * 0.78f),
                                center = Offset(cx, cy),
                                style = Stroke(width = (14f * (1f - rp)).coerceAtLeast(2.5f))
                            )
                        }
                    }
                }
                LiveEliminationStyle.DIAMOND_JET -> {
                    // High-speed sky streaks / contrails radiating past the jet
                    for (i in 0 until 20) {
                        val ang = (i / 20.0) * 2.0 * PI
                        val sp = ((p * 3.2f + i * 0.08f) % 1f)
                        val r0 = minDim * (0.08f + sp * 0.55f)
                        val r1 = r0 + minDim * 0.22f
                        drawLine(
                            color = (if (i % 2 == 0) Color.White else ElectricCyan).copy(alpha = (1f - sp) * 0.8f),
                            start = Offset(cx + (cos(ang) * r0).toFloat(), cy + (sin(ang) * r0).toFloat()),
                            end = Offset(cx + (cos(ang) * r1).toFloat(), cy + (sin(ang) * r1).toFloat()),
                            strokeWidth = 4f + sp * 5f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                LiveEliminationStyle.ROYAL_YACHT -> {
                    // Rippling glowing ocean wake arcs underneath the yacht
                    for (w in 0 until 6) {
                        val wp = ((p * 2.2f) + w * 0.16f) % 1f
                        drawCircle(
                            color = (if (w % 2 == 0) ElectricCyan else ChampagneGold).copy(alpha = (1f - wp) * 0.55f),
                            radius = minDim * (0.14f + wp * 0.65f),
                            center = Offset(cx, cy + minDim * 0.28f),
                            style = Stroke(width = 6f * (1f - wp))
                        )
                    }
                }
                else -> {
                    // Grand royal sovereign golden spotlights & radiant halo
                    for (i in 0 until 16) {
                        val angle = (i.toDouble() / 16.0) * 2.0 * PI + p * 1.1
                        val ex = cx + (cos(angle) * minDim * 0.95f).toFloat()
                        val ey = cy + (sin(angle) * minDim * 0.95f).toFloat()
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(primaryColor.copy(alpha = 0.42f), Color.Transparent),
                                start = Offset(cx, cy),
                                end = Offset(ex, ey)
                            ),
                            start = Offset(cx, cy),
                            end = Offset(ex, ey),
                            strokeWidth = if (i % 2 == 0) 26f else 12f,
                            cap = StrokeCap.Round
                        )
                    }
                    for (r in 0 until 4) {
                        val rp = ((p * 1.9f) - r * 0.24f).coerceIn(0f, 1f)
                        if (rp > 0f && rp < 1f) {
                            drawCircle(
                                color = (if (r % 2 == 0) ChampagneGold else Color.White).copy(alpha = (1f - rp) * 0.72f),
                                radius = minDim * (0.14f + rp * 0.72f),
                                center = Offset(cx, cy),
                                style = Stroke(width = (10f * (1f - rp)).coerceAtLeast(2f))
                            )
                        }
                    }
                }
            }
        }

        // CENTER HERO: Large, seamless, live-moving vehicle/beast artwork (NO circular cookie-cutter box!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Prominent VIP title badge ABOVE the live animation
            Surface(
                color = Color(0xDE160A02),
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(
                    1.6.dp,
                    if (isRainbow) Brush.horizontalGradient(rainbowColors)
                    else Brush.horizontalGradient(listOf(primaryColor, Color.White, primaryColor))
                )
            ) {
                Text(
                    text = buildString {
                        append(event.gift.emoji).append(" ")
                        append(event.gift.name.uppercase())
                        if (event.comboCount > 1) append(" ×${event.comboCount}")
                        append(" · ")
                        append("%,d".format(event.gift.coinCost))
                        append(" G")
                    },
                    color = if (isRainbow) Color.White else ChampagneGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            // Seamless floating full-width 3D vehicle / beast with screen-style luminous halo
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .widthIn(max = 420.dp)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = heroScale
                        scaleY = heroScale
                        translationY = heroTranslateY
                        compositingStrategy = CompositingStrategy.Offscreen
                    },
                contentAlignment = Alignment.Center
            ) {
                // Soft aura glow behind hero
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.88f)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    primaryColor.copy(alpha = 0.32f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                // Frameless 60fps transparent-background animated object (bike/car/jet/yacht/beast/dragon/phoenix!)
                RealisticAnimatedGiftObject(
                    giftId = event.gift.id,
                    giftName = event.gift.name,
                    progress = p,
                    primaryColor = primaryColor,
                    secondaryColor = if (isRainbow) Color(0xFFFF00E5) else ElectricCyan,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(8.dp))

            // Sender → Receiver + Charm + Gold Return pill
            Surface(
                color = Color(0xE812091E),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.3.dp, primaryColor.copy(alpha = 0.85f)),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiveAvatarDot(event.senderDpUri, event.senderAvatar, ChampagneGold)
                    Column(modifier = Modifier.widthIn(max = 190.dp)) {
                        Text(
                            text = "${event.senderName} → ${event.recipientName}",
                            color = ChampagneGold,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                if (event.charmAdded > 0L) append("+${"%,d".format(event.charmAdded)} Charm")
                                if (event.rebateCoins > 0L) {
                                    if (isNotEmpty()) append(" · ")
                                    append("+${"%,d".format(event.rebateCoins)}G Return")
                                }
                            }.ifBlank { "VIP Live Elimination" },
                            color = if (isRainbow) Color(0xFF67E8F9) else ElectricCyan,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    LiveAvatarDot(event.recipientDpUri, "👑", EmeraldPulse)
                }
            }
        }

        // FOREGROUND SPARKS / TIRE SMOKE / ROARING EMBERS flying over edges for 3D depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = if (isRainbow || style == LiveEliminationStyle.SOVEREIGN_CROWN) 48 else 36
            for (i in 0 until count) {
                val px = (size.width * ((i * 0.083f + sin(p * 6f + i) * 0.04f) % 1f)).coerceIn(0f, size.width)
                val py = size.height * (1.05f - (((i * 0.097f) + p * (0.95f + (i % 4) * 0.25f)) % 1.15f))
                val tw = 0.4f + 0.6f * ((sin(p * 22f + i * 1.9f) + 1f) * 0.5f)
                val c = when {
                    isRainbow -> rainbowColors[i % rainbowColors.size]
                    i % 3 == 0 -> Color.White
                    else -> primaryColor
                }
                drawCircle(
                    color = c.copy(alpha = tw * 0.85f),
                    radius = 2.5f + (i % 4) * 2.2f,
                    center = Offset(px, py)
                )
            }
        }
    }
}

@Composable
private fun LiveAvatarDot(dpUri: String, emoji: String, ring: Color) {
    val decoded = androidx.compose.runtime.remember(dpUri) { decodeDataUrlBitmapCached(dpUri) }
    var imageFailed by androidx.compose.runtime.remember(dpUri) { androidx.compose.runtime.mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(ring.copy(alpha = 0.22f))
            .border(1.5.dp, ring, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            decoded != null -> {
                androidx.compose.foundation.Image(
                    bitmap = decoded,
                    contentDescription = "User avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
            dpUri.isNotBlank() && !dpUri.startsWith("data:", ignoreCase = true) && !imageFailed -> {
                AsyncImage(
                    model = dpUri,
                    contentDescription = "User avatar",
                    contentScale = ContentScale.Crop,
                    onError = { imageFailed = true },
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
            else -> {
                Text(emoji.ifBlank { "👑" }, fontSize = 16.sp)
            }
        }
    }
}
