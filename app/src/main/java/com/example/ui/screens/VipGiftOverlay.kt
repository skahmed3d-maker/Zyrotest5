package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.GiftAnimationEvent
import com.example.data.GiftAudioPlayer
import com.example.data.GiftSfxResolver
import com.example.data.GiftSoundPoolPlayer
import com.example.data.GiftSoundPrefs
import com.example.data.ZyroDomainRules
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoyalViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Upgraded ZYRO Gift Animation Overlay supporting Levels 1-4:
 * - Level 1 (< 1,000 G): Compact floating effect near seat + left-side GiftSenderComboPill (no fullscreen tint)
 * - Level 2: Premium rising ribbon with shimmer particles + GiftSenderComboPill
 * - Level 3 (1,000..9,999 G): Transparent full-screen stage (4–5.5s) + top RoomGiftTopBanner + GiftSenderComboPill
 * - Level 4 (>= 10,000 G): Legendary full-screen spectacle (5.5–8s) + Royal Tiger / Fireworks + top banner + pill
 * Touches ALWAYS pass through to the room underneath.
 */
@Composable
fun VipGiftOverlay(
    event: GiftAnimationEvent?,
    soundEnabled: Boolean = true,
    reduceEffects: Boolean = false,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (event == null) return

    val context = LocalContext.current
    val soundPoolPlayer = remember(context) { GiftSoundPoolPlayer(context) }
    DisposableEffect(soundPoolPlayer) {
        onDispose { soundPoolPlayer.release() }
    }
    val effectiveSoundEnabled = soundEnabled && GiftSoundPrefs.isSoundEnabled(context)

    val giftKey = remember(event.gift.id, event.gift.name) { "${event.gift.id} ${event.gift.name}".lowercase() }
    val isZyroLegendary = event.gift.id.equals(ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID, ignoreCase = true) ||
        giftKey.startsWith("g_zyro_legendary")
    val isFireworksGift = "firework" in giftKey
    val isRoyalTiger = event.gift.id.equals(ZyroDomainRules.ROYAL_TIGER_GIFT_ID, ignoreCase = true) || "royal tiger" in giftKey

    if (isZyroLegendary) {
        Box(modifier = modifier.fillMaxSize()) {
            ZyroSignatureVideoOverlay(
                event = event,
                soundEnabled = effectiveSoundEnabled,
                onFinished = onFinished,
                modifier = Modifier.fillMaxSize()
            )
            RoomGiftTopBanner(
                event = event,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 62.dp, start = 14.dp, end = 14.dp)
            )
        }
        return
    }

    val liveStyle = remember(event.gift.id, event.gift.coinCost, reduceEffects) {
        if (reduceEffects) null else resolveLiveEliminationStyle(event.gift.id, event.gift.coinCost)
    }
    if (liveStyle != null) {
        Box(modifier = modifier.fillMaxSize()) {
            LuxuryLiveEliminationOverlay(
                event = event,
                style = liveStyle,
                soundEnabled = effectiveSoundEnabled,
                onFinished = onFinished,
                modifier = Modifier.fillMaxSize()
            )
            RoomGiftTopBanner(
                event = event,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 62.dp, start = 14.dp, end = 14.dp)
            )
            GiftSenderComboPill(
                event = event,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
            )
        }
        return
    }

    if (isRoyalTiger && !reduceEffects) {
        Box(modifier = modifier.fillMaxSize()) {
            RoyalTigerFullScreenOverlay(
                event = event,
                soundEnabled = effectiveSoundEnabled,
                soundPoolPlayer = soundPoolPlayer,
                onFinished = onFinished,
                modifier = Modifier.fillMaxSize()
            )
            RoomGiftTopBanner(
                event = event,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 62.dp, start = 14.dp, end = 14.dp)
            )
            GiftSenderComboPill(
                event = event,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
            )
        }
        return
    }

    if (isFireworksGift) {
        Box(modifier = modifier.fillMaxSize()) {
            FireworksFullScreenOverlay(
                event = event,
                soundEnabled = effectiveSoundEnabled,
                soundPoolPlayer = soundPoolPlayer,
                onFinished = onFinished,
                modifier = Modifier.fillMaxSize()
            )
            RoomGiftTopBanner(
                event = event,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 62.dp, start = 14.dp, end = 14.dp)
            )
            GiftSenderComboPill(
                event = event,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
            )
        }
        return
    }

    val tierFloorLevel = when {
        event.gift.coinCost >= 10_000L -> 4
        event.gift.coinCost >= 500L -> 3
        else -> event.animationLevel.coerceIn(1, 2)
    }
    val effectiveLevel = if (reduceEffects) tierFloorLevel.coerceAtMost(2) else maxOf(event.animationLevel, tierFloorLevel).coerceIn(1, 4)
    val theme = remember(event.gift.id) { CinematicGiftEngine.resolveTheme(event.gift) }
    val palette = remember(theme) { CinematicGiftEngine.themePalette(theme) }
    val progress = remember(event.id, event.comboCount) { Animatable(0f) }
    val popScale = remember(event.id, event.comboCount) { Animatable(0.55f) }

    val baseDuration = ZyroDomainRules.giftDurationMsFor(event.gift.id, event.gift.coinCost)
    val showMs = remember(event.id, effectiveLevel, event.isComboStep, event.durationMs, baseDuration) {
        when {
            effectiveLevel >= 4 -> if (event.isComboStep) 4800L else maxOf(event.durationMs, baseDuration).coerceIn(6000L, 12000L)
            effectiveLevel == 3 -> if (event.isComboStep) 2800L else maxOf(event.durationMs, baseDuration).coerceIn(4000L, 5800L)
            effectiveLevel == 2 -> if (event.isComboStep) 2000L else 2800L
            else -> if (event.isComboStep) 1800L else 2400L
        }
    }

    DisposableEffect(event.id, event.gift.id, effectiveSoundEnabled, showMs) {
        if (!effectiveSoundEnabled) {
            return@DisposableEffect onDispose {}
        }
        val token = GiftAudioPlayer.play(
            context = context,
            rawResId = GiftSfxResolver.rawResIdFor(event.gift),
            durationMs = showMs,
            shouldDuck = GiftSfxResolver.shouldDuckRoomMusic(event.gift),
            volume = when {
                event.isComboStep -> 0.72f
                event.gift.coinCost >= 100_000L -> 1.0f
                event.gift.coinCost >= 10_000L -> 0.94f
                else -> 0.80f
            }
        )
        onDispose {
            GiftAudioPlayer.stopIfToken(token)
        }
    }

    LaunchedEffect(event.id, event.comboCount) {
        launch {
            popScale.animateTo(1.12f, tween(220, easing = FastOutSlowInEasing))
            popScale.animateTo(1.0f, tween(160))
        }
        progress.animateTo(1f, tween(showMs.toInt(), easing = LinearEasing))
        delay(80L)
        onFinished()
    }

    val p = progress.value
    val fadeOutAlpha = if (p > 0.84f) ((1f - p) / 0.16f).coerceIn(0f, 1f) else 1f

    val movingKind = remember(event.gift.id, event.gift.name, event.gift.coinCost, reduceEffects) {
        if (reduceEffects) MovingGiftKind.NONE
        else resolveMovingGiftKind(event.gift.id, event.gift.name, event.gift.coinCost)
    }

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.85f),
        exit = fadeOut(tween(220)),
        modifier = modifier
    ) {
        if (effectiveLevel >= 3 && movingKind != MovingGiftKind.NONE) {
            Box(modifier = Modifier.fillMaxSize()) {
                MovingGiftShowcaseOverlay(
                    event = event,
                    kind = movingKind,
                    progress = p,
                    fadeOutAlpha = fadeOutAlpha,
                    palette = palette,
                    effectiveLevel = effectiveLevel,
                    modifier = Modifier.fillMaxSize()
                )
                RoomGiftTopBanner(
                    event = event,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 62.dp, start = 14.dp, end = 14.dp)
                )
                GiftSenderComboPill(
                    event = event,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                )
            }
        } else if (effectiveLevel >= 3) {
            // Level 3 (Grand) & Level 4 (Legendary) Transparent Full-Screen Cinematic Stage
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(fadeOutAlpha)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.getOrElse(2) { ObsidianVoid }.copy(alpha = if (effectiveLevel == 4) 0.38f else 0.22f),
                                ObsidianVoid.copy(alpha = if (effectiveLevel == 4) 0.34f else 0.20f),
                                palette.getOrElse(0) { RoyalViolet }.copy(alpha = if (effectiveLevel == 4) 0.28f else 0.16f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                RoomGiftTopBanner(
                    event = event,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 62.dp, start = 14.dp, end = 14.dp)
                )
                GiftSenderComboPill(
                    event = event,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                )
                // Distinct theme Canvas choreography (video-style volumetric spotlights + meteors + shockwaves)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.44f
                    val minDim = size.minDimension

                    // Volumetric sweeping spotlight beams for blockbuster feel
                    val beamAngle = sin(p * PI * 2.0).toFloat() * size.width * 0.28f
                    drawLine(
                        brush = Brush.verticalGradient(
                            listOf(palette[0].copy(alpha = 0.28f), Color.Transparent)
                        ),
                        start = Offset(cx * 0.35f + beamAngle, 0f),
                        end = Offset(cx * 1.1f - beamAngle, size.height * 0.72f),
                        strokeWidth = minDim * 0.24f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.verticalGradient(
                            listOf(palette.getOrElse(1) { ElectricCyan }.copy(alpha = 0.22f), Color.Transparent)
                        ),
                        start = Offset(cx * 1.65f - beamAngle, 0f),
                        end = Offset(cx * 0.9f + beamAngle, size.height * 0.72f),
                        strokeWidth = minDim * 0.20f,
                        cap = StrokeCap.Round
                    )

                    // Expanding plasma shockwave rings
                    val ringCount = if (effectiveLevel == 4) 5 else 3
                    for (r in 0 until ringCount) {
                        val rp = ((p * 1.5f) - r * 0.16f).coerceIn(0f, 1f)
                        if (rp > 0f) {
                            drawCircle(
                                color = palette[r % palette.size].copy(alpha = (1f - rp) * 0.70f),
                                radius = minDim * (0.10f + rp * 0.72f),
                                center = Offset(cx, cy),
                                style = Stroke(width = if (effectiveLevel == 4) 9f else 5.5f)
                            )
                        }
                    }

                    // Theme-specific visual signature
                    when (theme) {
                        GiftVisualTheme.SUPERCAR -> {
                            for (i in 0 until 12) {
                                val y = size.height * (0.18f + i * 0.065f)
                                val xStart = size.width * (-0.35f + (p * 1.8f) - (i % 4) * 0.12f)
                                drawLine(
                                    color = palette[i % palette.size].copy(alpha = 0.80f),
                                    start = Offset(xStart, y),
                                    end = Offset(xStart - 280f, y),
                                    strokeWidth = if (i % 2 == 0) 10f else 4.5f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        GiftVisualTheme.ROCKET -> {
                            for (i in 0 until 18) {
                                val spread = (i - 9) * 26f
                                val startX = cx + spread - p * 140f
                                val startY = size.height * (0.98f - p * 1.15f) + (i % 4) * 34f
                                drawCircle(
                                    color = palette[i % palette.size].copy(alpha = 0.84f),
                                    radius = 5f + (i % 4) * 4.5f,
                                    center = Offset(startX, startY)
                                )
                            }
                        }
                        GiftVisualTheme.FIREWORKS, GiftVisualTheme.GALAXY -> {
                            val centers = listOf(Offset(cx, cy), Offset(cx * 0.5f, cy * 0.65f), Offset(cx * 1.5f, cy * 0.72f), Offset(cx * 0.75f, cy * 1.25f))
                            centers.forEachIndexed { idx, c ->
                                val bp = ((p * 1.45f) - idx * 0.12f).coerceIn(0f, 1f)
                                if (bp > 0f) {
                                    for (a in 0 until 18) {
                                        val ang = (a / 18.0) * 2.0 * PI + idx
                                        val dist = bp * minDim * 0.38f
                                        drawCircle(
                                            color = palette[(a + idx) % palette.size].copy(alpha = (1f - bp * 0.75f)),
                                            radius = 6f + (1f - bp) * 7f,
                                            center = Offset(c.x + (cos(ang) * dist).toFloat(), c.y + (sin(ang) * dist).toFloat())
                                        )
                                    }
                                }
                            }
                        }
                        GiftVisualTheme.SAKURA -> {
                            // Drifting pink sakura petals & kiss sparkle storm
                            val petalCount = if (effectiveLevel == 4) 44 else 28
                            for (i in 0 until petalCount) {
                                val seed = i * 1.37f
                                val px = (size.width * ((i * 0.083f + p * (0.28f + (i % 5) * 0.06f)) % 1.15f - 0.075f)) +
                                    sin(p * PI * 3.0 + seed).toFloat() * 34f
                                val py = size.height * (((i * 0.071f) + p * (0.95f + (i % 4) * 0.14f)) % 1.18f - 0.08f)
                                val petalSize = 7f + (i % 4) * 4.5f
                                val alpha = (1f - (p * 0.3f)).coerceIn(0.35f, 0.92f)
                                val petalColor = when (i % 3) {
                                    0 -> Color(0xFFFFB7C5).copy(alpha = alpha)
                                    1 -> Color(0xFFFF7AA2).copy(alpha = alpha * 0.92f)
                                    else -> Color(0xFFFFE4EC).copy(alpha = alpha * 0.85f)
                                }
                                drawOval(
                                    color = petalColor,
                                    topLeft = Offset(px - petalSize, py - petalSize * 0.55f),
                                    size = androidx.compose.ui.geometry.Size(petalSize * 2f, petalSize * 1.15f)
                                )
                            }
                            // Soft rose-pink kiss halo bursts around center
                            for (h in 0 until 12) {
                                val ang = (h / 12.0) * 2.0 * PI + p * 1.4
                                val dist = minDim * (0.18f + p * 0.34f)
                                drawCircle(
                                    color = Color(0xFFFF7AA2).copy(alpha = (1f - p * 0.65f).coerceIn(0.18f, 0.8f)),
                                    radius = 5f + (h % 3) * 3.5f,
                                    center = Offset(cx + (cos(ang) * dist).toFloat(), cy + (sin(ang) * dist).toFloat())
                                )
                            }
                        }
                        else -> {
                            val count = if (effectiveLevel == 4) 38 else 22
                            for (i in 0 until count) {
                                val angle = (i * (360f / count) + p * 260f) * PI / 180.0
                                val rad = minDim * (0.16f + (p * 0.44f)) + sin(i * 1.9f + p * 8f) * 36f
                                drawCircle(
                                    color = palette[i % palette.size].copy(alpha = (1f - p * 0.45f).coerceIn(0.24f, 1f)),
                                    radius = (4.5f + (i % 5) * 3.5f),
                                    center = Offset(cx + (cos(angle) * rad).toFloat(), cy + (sin(angle) * rad).toFloat())
                                )
                            }
                        }
                    }

                    // Diagonal golden meteor rain across full screen
                    val meteors = if (effectiveLevel == 4) 10 else 5
                    for (m in 0 until meteors) {
                        val mp = ((p * 1.9f + m * 0.17f) % 1f)
                        val sx = size.width * (0.12f + (m * 0.09f)) + mp * 180f
                        val sy = size.height * (-0.1f + mp * 1.2f)
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.85f), palette[m % palette.size].copy(alpha = 0f)),
                                start = Offset(sx, sy),
                                end = Offset(sx - 68f, sy - 86f)
                            ),
                            start = Offset(sx, sy),
                            end = Offset(sx - 68f, sy - 86f),
                            strokeWidth = if (effectiveLevel == 4) 4f else 2.5f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Center Hero Stage Card with Unique Realistic Gift Artwork
                val cinematicBreath = 1f + sin(p * PI * 3.0).toFloat() * 0.045f

                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .scale(popScale.value),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = Color(0xCC0D0A22),
                        shape = RoundedCornerShape(99.dp),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, Brush.horizontalGradient(palette))
                    ) {
                        Text(
                            text = if (effectiveLevel == 4) "✦ LEGENDARY SHOWCASE ✦" else "★ GRAND CINEMATIC GIFT ★",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Frameless large floating 3D object with soft atmospheric glow (NO circular frame border!)
                    val emblemSize = if (effectiveLevel == 4) 248.dp else 208.dp
                    Box(
                        modifier = Modifier
                            .size(emblemSize)
                            .scale(cinematicBreath),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.size(emblemSize),
                            contentAlignment = Alignment.Center
                        ) {
                            RealisticAnimatedGiftObject(
                                giftId = event.gift.id,
                                giftName = event.gift.name,
                                progress = p,
                                primaryColor = palette[0],
                                secondaryColor = palette.getOrElse(1) { ElectricCyan },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = if (event.comboCount > 1) "${event.gift.name} ×${event.comboCount}" else event.gift.name,
                        color = Color.White,
                        fontSize = if (effectiveLevel == 4) 28.sp else 23.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(10.dp))

                    // Sender → Receiver Showcase with DPs
                    Row(
                        modifier = Modifier
                            .background(Color(0xD90E1226), RoundedCornerShape(22.dp))
                            .border(1.dp, palette[0].copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        MiniOverlayAvatar(event.senderDpUri, event.senderAvatar, palette[0])
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(event.senderName, color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("sent to ${event.recipientName}", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (event.charmAdded > 0L) {
                            StatPill("+${event.charmAdded} Charm", ElectricCyan)
                        }
                        if (event.rebateCoins > 0L) {
                            StatPill(if (event.isLuckyJackpot) "RARE RETURN +${event.rebateCoins}G" else "+${event.rebateCoins}G Back", EmeraldPulse)
                        }
                    }
                }
            }
        } else {
            // Level 1–2 Normal Gifts (5–520 G): Side Banner + Bottom Rise-and-Fall Floating Gift FX
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(fadeOutAlpha)
            ) {
                val isHeartGift = remember(event.gift.id, event.gift.name) {
                    val key = "${event.gift.id} ${event.gift.name}".lowercase()
                    "heart" in key || "love" in key || "kiss" in key
                }
                // Heart gifts hover prominently near center while beating & bursting; other L1-2 rise & fall
                val normY = if (isHeartGift) {
                    when {
                        p < 0.16f -> 0.62f - (p / 0.16f) * 0.20f
                        p < 0.86f -> 0.42f
                        else -> 0.42f - ((p - 0.86f) / 0.14f) * 0.05f
                    }
                } else {
                    when {
                        p < 0.34f -> {
                            val t = (p / 0.34f).coerceIn(0f, 1f)
                            val eased = 1f - (1f - t) * (1f - t)
                            0.82f - eased * 0.44f
                        }
                        p < 0.66f -> {
                            val t = ((p - 0.34f) / 0.32f).coerceIn(0f, 1f)
                            0.38f + sin(t * PI * 2.0).toFloat() * 0.025f
                        }
                        else -> {
                            val t = ((p - 0.66f) / 0.34f).coerceIn(0f, 1f)
                            val eased = t * t
                            0.38f + eased * 0.50f
                        }
                    }
                }
                val giftScale = if (isHeartGift) {
                    when {
                        p < 0.18f -> 0.72f + (p / 0.18f) * 0.42f
                        else -> 1.14f
                    }
                } else {
                    when {
                        p < 0.25f -> 0.55f + (p / 0.25f) * 0.60f
                        p < 0.70f -> 1.15f + sin(p * PI * 4.0).toFloat() * 0.06f
                        else -> 1.15f - ((p - 0.70f) / 0.30f) * 0.35f
                    }.coerceIn(0.45f, 1.25f)
                }
                val sideDriftX = if (isHeartGift) 0f else sin(p * PI * 2.0).toFloat() * 0.08f
                val giftBoxDp = if (isHeartGift) 224.dp else 168.dp

                // Floating sparkle trail (skip circular glow behind hearts so the heart draws its own pulsing aura)
                if (!isHeartGift) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val fx = size.width * (0.5f + sideDriftX)
                        val fy = size.height * normY
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(palette[0].copy(alpha = 0.42f), Color.Transparent),
                                center = Offset(fx, fy),
                                radius = size.minDimension * 0.22f
                            ),
                            radius = size.minDimension * 0.22f,
                            center = Offset(fx, fy)
                        )
                        val sparkles = if (event.comboCount > 1) 14 else 9
                        for (s in 0 until sparkles) {
                            val ang = (s / sparkles.toFloat()) * 2.0 * PI + p * 4.0
                            val dist = size.minDimension * (0.09f + (s % 3) * 0.035f) * (0.85f + sin(p * 6f + s) * 0.25f)
                            drawCircle(
                                color = palette[s % palette.size].copy(alpha = (1f - p * 0.35f).coerceIn(0.25f, 0.9f)),
                                radius = 3.5f + (s % 3) * 2.2f,
                                center = Offset(fx + (cos(ang) * dist).toFloat(), fy + (sin(ang) * dist).toFloat())
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .graphicsLayer {
                            translationY = 0f
                        }
                        .fillMaxSize()
                ) {
                    androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val floatX = maxWidth * (0.5f + sideDriftX) - (giftBoxDp / 2f)
                        val floatY = maxHeight * normY - (giftBoxDp / 2f)
                        val floatXPx = with(density) { floatX.toPx() }
                        val floatYPx = with(density) { floatY.toPx() }
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    translationX = floatXPx
                                    translationY = floatYPx
                                    scaleX = giftScale
                                    scaleY = giftScale
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(giftBoxDp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    RealisticAnimatedGiftObject(
                                        giftId = event.gift.id,
                                        giftName = event.gift.name,
                                        progress = p,
                                        primaryColor = palette[0],
                                        secondaryColor = palette.getOrElse(1) { ElectricCyan },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Surface(
                                    color = Color(0xD90E1226),
                                    shape = RoundedCornerShape(99.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        Brush.horizontalGradient(listOf(ChampagneGold, palette[0]))
                                    )
                                ) {
                                    val resultLine = buildString {
                                        append(event.recipientName.take(10))
                                        append("'s ")
                                        if (event.rebateCoins > 0L) append("Gold +${event.rebateCoins}  ")
                                        append("Charm +${event.charmAdded}")
                                    }
                                    Text(
                                        text = resultLine,
                                        color = ChampagneGold,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact left-side sender pill with animated combo counter (x1, x3, x5...)
                GiftSenderComboPill(
                    event = event,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniOverlayAvatar(dpUri: String, emoji: String, ringColor: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(ringColor.copy(alpha = 0.25f))
            .border(1.5.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (dpUri.isNotBlank()) {
            AsyncImage(
                model = dpUri,
                contentDescription = "Sender avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        } else {
            Text(emoji.ifBlank { "✨" }, fontSize = 17.sp)
        }
    }
}

@Composable
private fun StatPill(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.20f),
        shape = RoundedCornerShape(99.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.7f))
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun VipEntranceBanner(
    text: String?,
    entranceId: String = "",
    vipLevel: Int = 0,
    isVipActive: Boolean = false,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(text) {
        if (text != null) {
            delay(3600L)
            onFinished()
        }
    }
    AnimatedVisibility(
        visible = text != null,
        enter = androidx.compose.animation.slideInHorizontally(
            initialOffsetX = { -it },
            animationSpec = tween(360, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(220)),
        exit = androidx.compose.animation.slideOutHorizontally(
            targetOffsetX = { it / 2 },
            animationSpec = tween(300)
        ) + fadeOut(tween(240)),
        modifier = modifier
    ) {
        val raw = text.orEmpty()
        val extractedTier = VipStyleSystem.extractVipTierFromId(entranceId)
        val effectiveVipLv = when {
            isVipActive && vipLevel >= 2 -> VipStyleSystem.clampedLevel(vipLevel)
            isVipActive && extractedTier >= 2 -> extractedTier
            else -> 0
        }
        val isTierVipEntrance = effectiveVipLv >= 2
        val isZyroOwnerVip = entranceId == "ent_zyro_owner_vip"
        val isZyroVip = isZyroOwnerVip || isTierVipEntrance || (isVipActive && ("VIP" in raw.uppercase() || "SOVEREIGN" in raw.uppercase()))
        val isJet = entranceId == "ent_golden_jet" || isZyroOwnerVip || "JET" in raw.uppercase()
        val isCar = entranceId == "ent_hypercar"
        val isSakura = entranceId == "ent_sakura_wind"
        val isPalace = entranceId == "ent_royal_palace"
        val leadIcon = when {
            isZyroOwnerVip -> "👑"
            isTierVipEntrance && effectiveVipLv >= 8 -> "👑"
            isTierVipEntrance && effectiveVipLv >= 5 -> "🏆"
            isTierVipEntrance && effectiveVipLv >= 3 -> "💎"
            isTierVipEntrance -> "♦️"
            isJet -> "✈️"
            isCar -> "🏎️"
            isSakura -> "🌸"
            isPalace -> "🏰"
            entranceId == "ent_star" -> "🌌"
            entranceId == "ent_crystal" -> "💎"
            else -> "✈️"
        }
        val bgColors = when {
            isZyroOwnerVip -> listOf(Color(0xF5581C87), Color(0xF5B45309), Color(0xD81E1038), Color.Transparent)
            isTierVipEntrance && effectiveVipLv >= 8 -> listOf(Color(0xF57C3AED), Color(0xF5EC4899), Color(0xEEB45309), Color.Transparent)
            isTierVipEntrance && effectiveVipLv >= 5 -> listOf(Color(0xF592400E), Color(0xF5D97706), Color(0xCCF59E0B), Color.Transparent)
            isTierVipEntrance && effectiveVipLv >= 3 -> listOf(Color(0xF5881337), Color(0xF5E11D48), Color(0xCCBE185D), Color.Transparent)
            isTierVipEntrance -> listOf(Color(0xF57F1D1D), Color(0xF5DC2626), Color(0xCC991B1B), Color.Transparent)
            isSakura -> listOf(Color(0xEC881337), Color(0xCCBE185D), Color(0x883B0764), Color.Transparent)
            isCar -> listOf(Color(0xEC0C4A6E), Color(0xCC1D4ED8), Color(0x88090D24), Color.Transparent)
            else -> listOf(Color(0xEE3B140C), Color(0xDD92400E), Color(0x991C0D26), Color.Transparent)
        }
        val borderAccent = when {
            isZyroOwnerVip -> Color(0xFFFDE047)
            isTierVipEntrance && effectiveVipLv >= 8 -> Color(0xFFFDE047)
            isTierVipEntrance && effectiveVipLv >= 5 -> Color(0xFFFDE68A)
            isTierVipEntrance && effectiveVipLv >= 3 -> Color(0xFFFDA4AF)
            isTierVipEntrance -> Color(0xFFFCA5A5)
            isSakura -> Color(0xFFF9A8D4)
            isCar -> Color(0xFF38BDF8)
            else -> Color(0xFFFFD54F)
        }
        val displayParts = remember(raw) {
            val cleaned = raw.trim()
            val idx = cleaned.indexOf("entered", ignoreCase = true)
            if (idx > 0) cleaned.substring(0, idx).trim() to cleaned.substring(idx).trim()
            else cleaned to "entered the room"
        }
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 50.dp, bottomEnd = 50.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = if (isZyroVip) 1.7.dp else 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(borderAccent, borderAccent.copy(alpha = 0.6f), Color.Transparent)
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .background(Brush.horizontalGradient(bgColors))
                    .padding(start = 10.dp, end = 24.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isTierVipEntrance || isZyroOwnerVip) {
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, borderAccent)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .background(
                                    if (isZyroOwnerVip) VipStyleSystem.badgeBgBrush(11)
                                    else VipStyleSystem.badgeBgBrush(effectiveVipLv)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(leadIcon, fontSize = 13.sp)
                            Text(
                                text = if (isZyroOwnerVip) "VIP" else "V$effectiveVipLv",
                                color = if (effectiveVipLv in 5..7 && !isZyroOwnerVip) Color(0xFF281400) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                } else {
                    Text(leadIcon, fontSize = 16.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = displayParts.first,
                            color = when {
                                isZyroOwnerVip || effectiveVipLv >= 5 -> Color(0xFFFEF08A)
                                isTierVipEntrance -> Color.White
                                else -> Color(0xFFFFE082)
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        if (isTierVipEntrance || isZyroOwnerVip) {
                            Text(
                                text = if (isZyroOwnerVip) "ROYAL" else "VIP $effectiveVipLv",
                                color = Color(0xFF1F1202),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(borderAccent)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = displayParts.second.ifBlank { "entered the room" },
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Massive full-screen frameless VIP animated entrance exclusively for the App Owner
 * (or anyone granted permanent `ent_zyro_owner_royal` via the Owner Panel).
 * Displays a flying Private Jet + volumetric golden spotlights + shockwaves + huge "<Name> entered the room".
 */
@Composable
fun OwnerRoyalEntranceOverlay(
    text: String?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(text) {
        if (text != null) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 5200, easing = LinearEasing))
            onFinished()
        }
    }
    if (text == null) return
    val p = progress.value
    val fade = when {
        p < 0.08f -> p / 0.08f
        p > 0.86f -> ((1f - p) / 0.14f).coerceIn(0f, 1f)
        else -> 1f
    }
    val displayParts = remember(text) {
        val cleaned = text.trim()
        val idx = cleaned.indexOf("entered", ignoreCase = true)
        if (idx > 0) cleaned.substring(0, idx).trim() to cleaned.substring(idx).trim()
        else cleaned to "entered the room"
    }
    val pulseInf = rememberInfiniteTransition(label = "ownerEntryPulse")
    val shimmer by pulseInf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart),
        label = "ownerEntryShimmer"
    )
    val jetProgress = ((p - 0.02f) / 0.82f).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fade },
        contentAlignment = Alignment.Center
    ) {
        // Volumetric spotlights & shockwave rings (transparent backdrop — room stays visible!)
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.44f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color(0xFFFEF08A).copy(alpha = 0.28f),
                        Color(0xFFDC2626).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = androidx.compose.ui.geometry.Offset(cx, cy),
                    radius = size.minDimension * 0.68f
                ),
                center = androidx.compose.ui.geometry.Offset(cx, cy)
            )
            // Expanding golden shockwave ring
            val ringR = size.minDimension * (0.14f + 0.52f * ((p * 1.4f) % 1f))
            val ringAlpha = (1f - ((p * 1.4f) % 1f)) * 0.6f
            drawCircle(
                color = Color(0xFFFEF08A).copy(alpha = ringAlpha),
                radius = ringR,
                center = androidx.compose.ui.geometry.Offset(cx, cy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5.dp.toPx())
            )
        }
        // Real frameless 60fps Private Jet flying across the screen
        RealisticAnimatedGiftObject(
            giftId = "g_imperial_private_jet",
            giftName = "Private Jet",
            progress = jetProgress,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFFDC2626),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .align(Alignment.Center)
                .offset(y = (-54).dp)
        )
        // Grand Sovereign Title Card with animated shining name
        Surface(
            color = Color(0xCC1E0A2E),
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(
                width = 2.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFFEF4444), Color(0xFFFEF08A), Color.White, Color(0xFFF59E0B), Color(0xFFEF4444))
                )
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 64.dp)
                .padding(horizontal = 24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(horizontal = 26.dp, vertical = 12.dp)
            ) {
                Text(
                    "👑 ROYAL SOVEREIGN 👑",
                    color = Color(0xFFFEF08A),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Text(
                    displayParts.first.ifBlank { "Owner" },
                    style = androidx.compose.ui.text.TextStyle(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFEF4444), Color(0xFFFACC15), Color.White, Color(0xFFFEF08A)),
                            start = androidx.compose.ui.geometry.Offset(shimmer - 160f, 0f),
                            end = androidx.compose.ui.geometry.Offset(shimmer + 160f, 30f)
                        ),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    ),
                    maxLines = 1
                )
                Text(
                    displayParts.second.ifBlank { "entered the room" },
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

/**
 * Live looping entrance effect preview used inside Shop and Backpack dialogs
 * (replaces flat static photos so users see the real animation with their own name!).
 */
@Composable
fun LiveEntrancePreviewStage(
    entranceId: String,
    userName: String,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "liveEntPreview")
    val animProgress by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "liveEntP"
    )
    val giftKey = when {
        entranceId == com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_ID -> "g_imperial_private_jet" to "Private Jet"
        entranceId == "ent_golden_jet" || entranceId == "ent_zyro_owner_vip" -> "g_imperial_private_jet" to "Private Jet"
        entranceId == "ent_hypercar" -> "g_lamborghini" to "Lamborghini"
        entranceId == "ent_royal_palace" -> "g_castle" to "Royal Palace"
        entranceId == "ent_sakura_wind" -> "g_sakura" to "Sakura"
        entranceId == "ent_star" -> "g_galaxy" to "Galaxy"
        entranceId == "ent_crystal" -> "g_diamond_ring" to "Diamond"
        else -> "g_rocket" to "Rocket"
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.radialGradient(listOf(Color(0xFF3E1C6B), Color(0xFF0D0821)))),
        contentAlignment = Alignment.Center
    ) {
        RealisticAnimatedGiftObject(
            giftId = giftKey.first,
            giftName = giftKey.second,
            progress = animProgress,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFF38BDF8),
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
        )
        Surface(
            color = Color(0xD81B0F38),
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFFEF08A)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp, start = 10.dp, end = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text("✨", fontSize = 11.sp)
                Text(
                    "${userName.ifBlank { "You" }} entered the room",
                    color = Color(0xFFFEF08A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

