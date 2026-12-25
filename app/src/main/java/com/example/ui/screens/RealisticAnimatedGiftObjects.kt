package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Frameless, transparent-background 60fps procedural vector gift animation engine.
 * Renders the ACTUAL moving object (motorcycle, supercar, rainbow Lamborghini, private jet,
 * luxury yacht, rocket, dragon, phoenix, roaring tiger, castle, crown, diamond ring, hearts,
 * rose/sakura, treasure chest, magic lamp, lollipop, lantern, galaxy, celebration burst)
 * instead of a rectangular or circular photo flying across the room!
 */
enum class AnimatedGiftObjectKind {
    SUPERBIKE,
    SUPERCAR,
    RAINBOW_CAR,
    JET,
    YACHT,
    ROCKET,
    UFO_CRUISER,
    DRAGON,
    PHOENIX_FALCON,
    BEAST_TIGER,
    CASTLE_PALACE,
    CROWN,
    DIAMOND_RING,
    HEART_ROMANCE,
    ROSE_SAKURA,
    TREASURE_CHEST,
    MAGIC_LAMP,
    LOLLIPOP_SWEET,
    LANTERN_MOON,
    COSMIC_GALAXY,
    DEFAULT_CELEBRATION
}

fun resolveAnimatedGiftObjectKind(giftId: String, giftName: String): AnimatedGiftObjectKind {
    val k = "$giftId $giftName".lowercase()
    return when {
        "rainbow" in k && ("lambo" in k || "car" in k) -> AnimatedGiftObjectKind.RAINBOW_CAR
        "superbike" in k || "bike" in k || "moto" in k -> AnimatedGiftObjectKind.SUPERBIKE
        "lambo" in k || "hyper" in k || "car" in k || "coupe" in k -> AnimatedGiftObjectKind.SUPERCAR
        "jet" in k || "aurora" in k || "plane" in k -> AnimatedGiftObjectKind.JET
        "yacht" in k || "ferry" in k || "ship" in k || ("boat" in k && "moon" !in k) -> AnimatedGiftObjectKind.YACHT
        "rocket" in k -> AnimatedGiftObjectKind.ROCKET
        "mirage" in k || "cruiser" in k || "ufo" in k -> AnimatedGiftObjectKind.UFO_CRUISER
        "dragon" in k -> AnimatedGiftObjectKind.DRAGON
        "phoenix" in k || "falcon" in k || "eagle" in k -> AnimatedGiftObjectKind.PHOENIX_FALCON
        "tiger" in k || "lion" in k || "wolf" in k || "sphinx" in k -> AnimatedGiftObjectKind.BEAST_TIGER
        "castle" in k || "palace" in k || "villa" in k || "throne" in k -> AnimatedGiftObjectKind.CASTLE_PALACE
        "crown" in k || "sovereign" in k || "zyro" in k -> AnimatedGiftObjectKind.CROWN
        "ring" in k || "diamond" in k -> AnimatedGiftObjectKind.DIAMOND_RING
        "sakura" in k || "rose" in k || "bouquet" in k || "flower" in k -> AnimatedGiftObjectKind.ROSE_SAKURA
        "heart" in k || "kiss" in k || "love" in k || "lipstick" in k -> AnimatedGiftObjectKind.HEART_ROMANCE
        "treasure" in k || "tbox" in k || "chest" in k || "star_box" in k || "lucky_box" in k -> AnimatedGiftObjectKind.TREASURE_CHEST
        "lamp" in k || "potion" in k || "orb" in k -> AnimatedGiftObjectKind.MAGIC_LAMP
        "lollipop" in k || "candy" in k || "sundae" in k || "watermelon" in k || "lemon" in k -> AnimatedGiftObjectKind.LOLLIPOP_SWEET
        "lantern" in k || "moon" in k || "balloon" in k -> AnimatedGiftObjectKind.LANTERN_MOON
        "galaxy" in k || "universe" in k || "meteor" in k || "star" in k -> AnimatedGiftObjectKind.COSMIC_GALAXY
        else -> AnimatedGiftObjectKind.DEFAULT_CELEBRATION
    }
}

@Composable
fun RealisticAnimatedGiftObject(
    giftId: String,
    giftName: String,
    progress: Float,
    primaryColor: Color = Color(0xFFFFD54F),
    secondaryColor: Color = Color(0xFF38BDF8),
    modifier: Modifier = Modifier
) {
    val kind = remember(giftId, giftName) { resolveAnimatedGiftObjectKind(giftId, giftName) }
    val p = progress.coerceIn(0f, 1f)
    val density = androidx.compose.ui.platform.LocalDensity.current.density
    val drawableRes = remember(giftId, giftName) {
        exactFlagshipGiftDrawableOrNull(giftId)
            ?: CinematicVisualAssets.resolveGiftDrawableByKey(giftId, giftName)
    }

    if (drawableRes != null) {
        // Video-style 3D perspective choreography tailored to each gift category
        val settleT = (p / 0.24f).coerceIn(0f, 1f)
        val easeOutBack = 1f - (1f - settleT) * (1f - settleT) * (1f - settleT)
        val exitT = ((p - 0.82f) / 0.18f).coerceIn(0f, 1f)
        val breath = sin(p * PI * 3.0).toFloat()
        val sway = sin(p * PI * 2.0).toFloat()

        val scale = when (kind) {
            AnimatedGiftObjectKind.SUPERCAR, AnimatedGiftObjectKind.RAINBOW_CAR, AnimatedGiftObjectKind.SUPERBIKE ->
                (0.32f + easeOutBack * 0.78f + sin(p * PI * 5.0).toFloat() * 0.03f) * (1f - exitT * 0.12f)
            AnimatedGiftObjectKind.BEAST_TIGER, AnimatedGiftObjectKind.DRAGON ->
                (0.42f + easeOutBack * 0.68f + (if (p in 0.18f..0.48f) sin(((p - 0.18f) / 0.30f) * PI).toFloat() * 0.14f else 0f)) * (1f - exitT * 0.15f)
            AnimatedGiftObjectKind.JET, AnimatedGiftObjectKind.UFO_CRUISER ->
                (0.38f + easeOutBack * 0.66f + breath * 0.04f)
            AnimatedGiftObjectKind.ROSE_SAKURA, AnimatedGiftObjectKind.HEART_ROMANCE, AnimatedGiftObjectKind.LOLLIPOP_SWEET ->
                (0.50f + easeOutBack * 0.56f + breath * 0.055f) * (1f - exitT * 0.10f)
            else ->
                (0.48f + easeOutBack * 0.58f + breath * 0.045f) * (1f - exitT * 0.12f)
        }.coerceIn(0.28f, 1.25f)

        val rotY = when (kind) {
            AnimatedGiftObjectKind.SUPERCAR, AnimatedGiftObjectKind.RAINBOW_CAR, AnimatedGiftObjectKind.SUPERBIKE ->
                -18f * (1f - easeOutBack) + sway * 11f
            AnimatedGiftObjectKind.JET -> -14f + p * 28f
            AnimatedGiftObjectKind.CROWN, AnimatedGiftObjectKind.DIAMOND_RING, AnimatedGiftObjectKind.TREASURE_CHEST ->
                sway * 22f
            AnimatedGiftObjectKind.BEAST_TIGER, AnimatedGiftObjectKind.DRAGON ->
                sway * 10f
            else -> sway * 12f
        }
        val rotX = when (kind) {
            AnimatedGiftObjectKind.JET -> -8f + sway * 6f
            AnimatedGiftObjectKind.YACHT -> sway * 5f
            AnimatedGiftObjectKind.ROSE_SAKURA, AnimatedGiftObjectKind.HEART_ROMANCE -> 6f * breath
            else -> 4f * (1f - easeOutBack) + breath * 3.5f
        }
        val rotZ = when (kind) {
            AnimatedGiftObjectKind.JET -> -7f + p * 12f
            AnimatedGiftObjectKind.SUPERCAR, AnimatedGiftObjectKind.RAINBOW_CAR -> sway * 2.4f
            AnimatedGiftObjectKind.ROSE_SAKURA -> sway * 6.5f
            else -> sway * 3.0f
        }
        val driftY = when (kind) {
            AnimatedGiftObjectKind.ROCKET -> (1f - p) * 18f - 10f
            AnimatedGiftObjectKind.JET -> (0.5f - p) * 18f
            else -> breath * 8f
        }
        val sheenProgress = (p * 1.9f) % 1.4f - 0.2f

        Box(
            modifier = modifier
                .fillMaxSize()
                .graphicsLayer {
                    cameraDistance = 14f * density
                    scaleX = scale
                    scaleY = scale
                    rotationX = rotX
                    rotationY = rotY
                    rotationZ = rotZ
                    translationY = driftY * density
                },
            contentAlignment = Alignment.Center
        ) {
            // Back volumetric radial bloom so the 3D studio render merges effortlessly over the room
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension * 0.50f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.42f),
                            secondaryColor.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = r
                    ),
                    radius = r,
                    center = center
                )
            }

            // Photorealistic 3D studio image masked with a soft feathered radial vignette (no boxy photo edge!)
            Box(
                modifier = Modifier
                    .fillMaxSize(0.92f)
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        // Diagonal glossy light sheen sweep across the 3D surface
                        val sheenX = size.width * sheenProgress
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.28f),
                                    Color.Transparent
                                ),
                                start = Offset(sheenX - size.width * 0.28f, 0f),
                                end = Offset(sheenX + size.width * 0.18f, size.height)
                            ),
                            blendMode = BlendMode.SrcAtop
                        )
                        // Feathered radial alpha mask so edges dissolve cleanly into the room atmosphere
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        drawCircle(
                            brush = Brush.radialGradient(
                                0.0f to Color.White,
                                0.62f to Color.White,
                                0.84f to Color.White.copy(alpha = 0.52f),
                                1.0f to Color.Transparent,
                                center = Offset(cx, cy),
                                radius = size.minDimension * 0.50f
                            ),
                            radius = size.minDimension * 0.50f,
                            center = Offset(cx, cy),
                            blendMode = BlendMode.DstIn
                        )
                    }
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = giftName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Orbiting specular sparks / rose petals / energy motes in front of the 3D hero
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val baseR = size.minDimension * 0.42f
                val sparkCount = when (kind) {
                    AnimatedGiftObjectKind.ROSE_SAKURA, AnimatedGiftObjectKind.HEART_ROMANCE -> 14
                    else -> 12
                }
                for (i in 0 until sparkCount) {
                    val ang = (i.toDouble() / sparkCount) * 2.0 * PI + p * 3.8
                    val rad = baseR * (0.78f + (i % 3) * 0.14f + sin(p * 8f + i) * 0.07f)
                    val sx = cx + (cos(ang) * rad).toFloat()
                    val sy = cy + (sin(ang) * rad).toFloat() * 0.86f
                    val tw = 0.35f + 0.65f * ((sin(p * 16f + i * 1.7f) + 1f) * 0.5f)
                    val c = when {
                        kind == AnimatedGiftObjectKind.ROSE_SAKURA && i % 2 == 0 -> Color(0xFFFF80AB)
                        kind == AnimatedGiftObjectKind.RAINBOW_CAR -> when (i % 4) {
                            0 -> Color(0xFF00F5FF)
                            1 -> Color(0xFFFF00E5)
                            2 -> Color(0xFFFFE600)
                            else -> Color(0xFF00FF94)
                        }
                        i % 3 == 0 -> Color.White
                        i % 2 == 0 -> primaryColor
                        else -> secondaryColor
                    }
                    drawCircle(
                        color = c.copy(alpha = tw * 0.90f),
                        radius = (if (i % 3 == 0) 5.5f else 3.2f) * density / 2.6f,
                        center = Offset(sx, sy)
                    )
                }
            }
        }
        return
    }

    // Fallback Canvas art only if a gift somehow has no bundled studio drawable
    Canvas(modifier = modifier.fillMaxSize()) {
        when (kind) {
            AnimatedGiftObjectKind.SUPERBIKE -> drawAnimatedSuperbike(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.SUPERCAR -> drawAnimatedSupercar(p, isRainbow = false, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.RAINBOW_CAR -> drawAnimatedSupercar(p, isRainbow = true, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.JET -> drawAnimatedPrivateJet(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.YACHT -> drawAnimatedLuxuryYacht(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.ROCKET -> drawAnimatedRocket(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.UFO_CRUISER -> drawAnimatedUfoCruiser(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.DRAGON -> drawAnimatedDragon(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.PHOENIX_FALCON -> drawAnimatedPhoenix(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.BEAST_TIGER -> drawAnimatedRoaringTiger(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.CASTLE_PALACE -> drawAnimatedCastle(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.CROWN -> drawAnimatedCrown(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.DIAMOND_RING -> drawAnimatedDiamondRing(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.HEART_ROMANCE -> drawAnimatedHearts(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.ROSE_SAKURA -> drawAnimatedRoseSakura(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.TREASURE_CHEST -> drawAnimatedTreasureChest(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.MAGIC_LAMP -> drawAnimatedMagicLamp(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.LOLLIPOP_SWEET -> drawAnimatedLollipop(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.LANTERN_MOON -> drawAnimatedLantern(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.COSMIC_GALAXY -> drawAnimatedGalaxy(p, primaryColor, secondaryColor)
            AnimatedGiftObjectKind.DEFAULT_CELEBRATION -> drawAnimatedCelebration(p, primaryColor, secondaryColor)
        }
    }
}

private fun DrawScope.drawSpinningWheel(center: Offset, radius: Float, angleDeg: Float, rimColor: Color) {
    // Tire outer rubber
    drawCircle(Color(0xFF0E1018), radius = radius, center = center)
    // Neon rim halo
    drawCircle(rimColor.copy(alpha = 0.85f), radius = radius * 0.78f, center = center, style = Stroke(width = radius * 0.14f))
    // Inner alloy disc
    drawCircle(Color(0xFF1E2433), radius = radius * 0.62f, center = center)
    // Brake caliper glow
    drawArc(
        color = Color(0xFFFF3D00),
        startAngle = -55f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.56f, center.y - radius * 0.56f),
        size = Size(radius * 1.12f, radius * 1.12f),
        style = Stroke(width = radius * 0.18f, cap = StrokeCap.Round)
    )
    // Rotating spokes
    rotate(degrees = angleDeg, pivot = center) {
        for (i in 0 until 6) {
            val a = i * (PI / 3.0)
            drawLine(
                color = Color.White.copy(alpha = 0.9f),
                start = center,
                end = Offset(center.x + (cos(a) * radius * 0.66f).toFloat(), center.y + (sin(a) * radius * 0.66f).toFloat()),
                strokeWidth = radius * 0.10f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(rimColor, radius = radius * 0.18f, center = center)
}

private fun DrawScope.drawAnimatedSuperbike(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f
    val wheelR = w * 0.125f
    val wheelSpin = p * 2600f
    val bob = sin(p * PI * 14.0).toFloat() * (h * 0.012f)
    val wheelie = (-4f + sin(p * PI * 4.0).toFloat() * 2.5f)

    // Speed road dashes underneath
    val roadY = cy + wheelR + h * 0.03f
    for (i in 0 until 6) {
        val dx = ((1f - ((p * 4.2f + i * 0.18f) % 1f)) * w * 1.2f) - w * 0.1f
        drawLine(
            color = accent.copy(alpha = 0.45f),
            start = Offset(dx, roadY),
            end = Offset(dx - w * 0.14f, roadY),
            strokeWidth = h * 0.014f,
            cap = StrokeCap.Round
        )
    }

    withTransform({
        translate(left = 0f, top = bob)
        rotate(degrees = wheelie, pivot = Offset(cx, cy))
    }) {
        val rearW = Offset(cx - w * 0.24f, cy + h * 0.02f)
        val frontW = Offset(cx + w * 0.25f, cy + h * 0.02f)

        // Headlight volumetric beam
        val beamPath = Path().apply {
            moveTo(cx + w * 0.22f, cy - h * 0.12f)
            lineTo(w * 1.05f, cy - h * 0.28f)
            lineTo(w * 1.05f, cy + h * 0.08f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFE0F7FA).copy(alpha = 0.72f), secondary.copy(alpha = 0.18f), Color.Transparent),
                startX = cx + w * 0.20f,
                endX = w * 1.05f
            )
        )

        // Blazing exhaust flame cone
        val flameLen = w * (0.18f + sin(p * 85f) * 0.055f)
        val flamePath = Path().apply {
            moveTo(cx - w * 0.26f, cy - h * 0.06f)
            lineTo(cx - w * 0.26f - flameLen, cy - h * 0.03f)
            lineTo(cx - w * 0.26f - flameLen * 0.5f, cy - h * 0.01f)
            lineTo(cx - w * 0.26f, cy + h * 0.00f)
            close()
        }
        drawPath(
            flamePath,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, Color(0xFFFF6D00), Color(0xFF00E5FF), Color.White),
                startX = cx - w * 0.26f - flameLen,
                endX = cx - w * 0.26f
            )
        )

        // Sparks kicking off rear tire
        for (s in 0 until 10) {
            val sp = (p * 5f + s * 0.11f) % 1f
            val sx = rearW.x - sp * w * 0.34f
            val sy = rearW.y + wheelR * 0.7f - sin(sp * PI).toFloat() * h * 0.08f + (s % 3 - 1) * h * 0.018f
            drawCircle(
                color = (if (s % 2 == 0) accent else Color(0xFFFF6D00)).copy(alpha = 1f - sp),
                radius = w * 0.012f * (1f - sp * 0.5f),
                center = Offset(sx, sy)
            )
        }

        // Wheels
        drawSpinningWheel(rearW, wheelR, wheelSpin, secondary)
        drawSpinningWheel(frontW, wheelR, wheelSpin, secondary)

        // Swingarm & front forks
        drawLine(Color(0xFF94A3B8), rearW, Offset(cx - w * 0.04f, cy - h * 0.04f), strokeWidth = w * 0.028f, cap = StrokeCap.Round)
        drawLine(Color(0xFFCBD5E1), frontW, Offset(cx + w * 0.16f, cy - h * 0.14f), strokeWidth = w * 0.025f, cap = StrokeCap.Round)

        // Aerodynamic sportbike chassis / fairing
        val bodyPath = Path().apply {
            moveTo(cx - w * 0.30f, cy - h * 0.09f) // sharp tail
            lineTo(cx - w * 0.14f, cy - h * 0.14f)
            lineTo(cx - w * 0.02f, cy - h * 0.10f) // seat dip
            lineTo(cx + w * 0.08f, cy - h * 0.21f) // fuel tank arch
            lineTo(cx + w * 0.22f, cy - h * 0.16f) // nose fairing
            lineTo(cx + w * 0.28f, cy - h * 0.09f) // front beak
            lineTo(cx + w * 0.14f, cy + h * 0.02f) // belly pan
            lineTo(cx - w * 0.08f, cy + h * 0.03f)
            lineTo(cx - w * 0.20f, cy - h * 0.06f)
            close()
        }
        drawPath(
            bodyPath,
            brush = Brush.linearGradient(
                listOf(Color(0xFF0F172A), secondary, accent, Color(0xFF1E1B4B)),
                start = Offset(cx - w * 0.3f, cy - h * 0.2f),
                end = Offset(cx + w * 0.3f, cy + h * 0.05f)
            )
        )
        drawPath(bodyPath, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = w * 0.008f, join = StrokeJoin.Round))

        // Exhaust pipe
        drawLine(Color(0xFFE2E8F0), Offset(cx - w * 0.12f, cy + h * 0.01f), Offset(cx - w * 0.27f, cy - h * 0.03f), strokeWidth = w * 0.030f, cap = StrokeCap.Round)

        // Glowing neon body strip
        drawLine(secondary, Offset(cx - w * 0.16f, cy - h * 0.08f), Offset(cx + w * 0.20f, cy - h * 0.10f), strokeWidth = w * 0.016f, cap = StrokeCap.Round)

        // Rider tucked silhouette + glowing helmet visor
        val riderPath = Path().apply {
            moveTo(cx - w * 0.12f, cy - h * 0.13f)
            quadraticTo(cx - w * 0.02f, cy - h * 0.33f, cx + w * 0.12f, cy - h * 0.25f)
            lineTo(cx + w * 0.18f, cy - h * 0.17f)
            lineTo(cx + w * 0.04f, cy - h * 0.13f)
            close()
        }
        drawPath(riderPath, Color(0xFF0B0F1A))
        drawPath(riderPath, secondary.copy(alpha = 0.65f), style = Stroke(width = w * 0.007f))
        // Helmet
        val helmetC = Offset(cx + w * 0.12f, cy - h * 0.27f)
        drawCircle(Color(0xFF111827), radius = w * 0.052f, center = helmetC)
        drawArc(
            color = accent,
            startAngle = -30f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(helmetC.x - w * 0.048f, helmetC.y - w * 0.042f),
            size = Size(w * 0.095f, w * 0.085f),
            style = Stroke(width = w * 0.020f, cap = StrokeCap.Round)
        )
        // Bright headlight lens
        drawCircle(Color.White, radius = w * 0.024f, center = Offset(cx + w * 0.25f, cy - h * 0.11f))
    }
}

private fun DrawScope.drawAnimatedSupercar(p: Float, isRainbow: Boolean, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.58f
    val wheelR = w * 0.10f
    val wheelSpin = p * 2800f
    val bounce = sin(p * PI * 16.0).toFloat() * (h * 0.007f)

    // Speed lines rushing past background
    for (i in 0 until 8) {
        val ly = h * (0.18f + i * 0.09f)
        val lx = ((1f - ((p * 3.8f + i * 0.21f) % 1f)) * w * 1.4f) - w * 0.2f
        val lineColor = if (isRainbow) {
            Color.hsv(((i * 45f + p * 360f) % 360f), 0.9f, 1f)
        } else accent
        drawLine(
            color = lineColor.copy(alpha = 0.45f),
            start = Offset(lx, ly),
            end = Offset(lx - w * 0.22f, ly),
            strokeWidth = h * 0.009f,
            cap = StrokeCap.Round
        )
    }

    // Wet asphalt neon reflection glow
    val bodyColors = if (isRainbow) {
        listOf(
            Color.hsv((p * 360f) % 360f, 0.95f, 1f),
            Color.hsv((p * 360f + 90f) % 360f, 0.95f, 1f),
            Color.hsv((p * 360f + 180f) % 360f, 0.95f, 1f),
            Color.hsv((p * 360f + 270f) % 360f, 0.95f, 1f)
        )
    } else {
        listOf(Color(0xFF1A1404), Color(0xFFFFB703), Color(0xFFFFEA8A), Color(0xFF7A4E00))
    }
    val glowColor = if (isRainbow) bodyColors[1] else accent

    drawOval(
        brush = Brush.radialGradient(
            listOf(glowColor.copy(alpha = 0.48f), Color.Transparent),
            center = Offset(cx, cy + wheelR * 1.15f),
            radius = w * 0.46f
        ),
        topLeft = Offset(cx - w * 0.46f, cy + wheelR * 0.72f),
        size = Size(w * 0.92f, h * 0.14f)
    )

    withTransform({ translate(top = bounce) }) {
        // Headlight beams sweeping forward
        val beam = Path().apply {
            moveTo(cx + w * 0.36f, cy - h * 0.03f)
            lineTo(w * 1.08f, cy - h * 0.20f)
            lineTo(w * 1.08f, cy + h * 0.12f)
            close()
        }
        drawPath(
            beam,
            brush = Brush.horizontalGradient(
                listOf(Color.White.copy(alpha = 0.70f), secondary.copy(alpha = 0.15f), Color.Transparent),
                startX = cx + w * 0.36f,
                endX = w * 1.08f
            )
        )

        // Twin nitro exhaust flames
        val flameLen = w * (0.17f + sin(p * 95f) * 0.05f)
        listOf(-0.01f, 0.03f).forEach { yOff ->
            val fp = Path().apply {
                moveTo(cx - w * 0.38f, cy + h * (yOff - 0.025f))
                lineTo(cx - w * 0.38f - flameLen, cy + h * yOff)
                lineTo(cx - w * 0.38f, cy + h * (yOff + 0.025f))
                close()
            }
            drawPath(
                fp,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0xFF00E5FF), Color.White),
                    startX = cx - w * 0.38f - flameLen,
                    endX = cx - w * 0.38f
                )
            )
        }

        // Rear spoiler wing
        val wing = Path().apply {
            moveTo(cx - w * 0.35f, cy - h * 0.08f)
            lineTo(cx - w * 0.42f, cy - h * 0.16f)
            lineTo(cx - w * 0.34f, cy - h * 0.17f)
            lineTo(cx - w * 0.30f, cy - h * 0.08f)
            close()
        }
        drawPath(wing, Color(0xFF0D0F18))
        drawLine(glowColor, Offset(cx - w * 0.42f, cy - h * 0.16f), Offset(cx - w * 0.33f, cy - h * 0.17f), strokeWidth = w * 0.014f, cap = StrokeCap.Round)

        // Sculpted wedge Lamborghini silhouette
        val chassis = Path().apply {
            moveTo(cx - w * 0.40f, cy + h * 0.05f) // rear diffuser
            lineTo(cx - w * 0.38f, cy - h * 0.07f) // rear deck
            lineTo(cx - w * 0.24f, cy - h * 0.11f) // engine bay slope
            lineTo(cx - w * 0.04f, cy - h * 0.21f) // apex roof
            lineTo(cx + w * 0.18f, cy - h * 0.11f) // sharp windshield
            lineTo(cx + w * 0.42f, cy - h * 0.02f) // nose wedge
            lineTo(cx + w * 0.44f, cy + h * 0.05f) // front splitter
            close()
        }
        drawPath(
            chassis,
            brush = Brush.linearGradient(
                bodyColors,
                start = Offset(cx - w * 0.40f, cy - h * 0.20f),
                end = Offset(cx + w * 0.42f, cy + h * 0.08f)
            )
        )
        drawPath(chassis, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = w * 0.008f, join = StrokeJoin.Round))

        // Tinted cockpit canopy
        val canopy = Path().apply {
            moveTo(cx - w * 0.16f, cy - h * 0.10f)
            lineTo(cx - w * 0.03f, cy - h * 0.19f)
            lineTo(cx + w * 0.14f, cy - h * 0.10f)
            close()
        }
        drawPath(
            canopy,
            brush = Brush.linearGradient(listOf(Color(0xFF0A0E1A), Color(0xFF1E293B), Color(0xFF38BDF8).copy(alpha = 0.45f)))
        )

        // Side air vent slash
        val vent = Path().apply {
            moveTo(cx - w * 0.12f, cy - h * 0.05f)
            lineTo(cx - w * 0.02f, cy + h * 0.02f)
            lineTo(cx - w * 0.16f, cy + h * 0.02f)
            close()
        }
        drawPath(vent, Color(0xFF090B12))

        // Taillight laser & glowing headlight
        drawLine(Color(0xFFFF1744), Offset(cx - w * 0.39f, cy - h * 0.06f), Offset(cx - w * 0.33f, cy - h * 0.06f), strokeWidth = h * 0.022f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx + w * 0.33f, cy - h * 0.03f), Offset(cx + w * 0.40f, cy - h * 0.01f), strokeWidth = h * 0.020f, cap = StrokeCap.Round)

        // Spinning alloy rims
        drawSpinningWheel(Offset(cx - w * 0.24f, cy + h * 0.06f), wheelR, wheelSpin, glowColor)
        drawSpinningWheel(Offset(cx + w * 0.24f, cy + h * 0.06f), wheelR, wheelSpin, glowColor)
    }
}

private fun DrawScope.drawAnimatedPrivateJet(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f + sin(p * PI * 3.0).toFloat() * (h * 0.04f)
    val bank = -10f + sin(p * PI * 2.0).toFloat() * 5f

    // Passing cloud wisps
    for (c in 0 until 6) {
        val cw = w * (0.22f + (c % 3) * 0.08f)
        val cxOff = ((1f - ((p * 1.9f + c * 0.23f) % 1f)) * (w + cw * 2f)) - cw
        val cyOff = h * (0.18f + c * 0.13f)
        drawOval(
            color = Color.White.copy(alpha = 0.20f),
            topLeft = Offset(cxOff, cyOff),
            size = Size(cw, h * 0.055f)
        )
    }

    withTransform({ rotate(degrees = bank, pivot = Offset(cx, cy)) }) {
        // Twin vapor contrails
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.65f))),
            start = Offset(cx - w * 0.58f, cy + h * 0.06f),
            end = Offset(cx - w * 0.05f, cy + h * 0.02f),
            strokeWidth = h * 0.032f,
            cap = StrokeCap.Round
        )
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, secondary.copy(alpha = 0.55f))),
            start = Offset(cx - w * 0.55f, cy - h * 0.04f),
            end = Offset(cx - w * 0.12f, cy - h * 0.02f),
            strokeWidth = h * 0.024f,
            cap = StrokeCap.Round
        )

        // Tail fin
        val tail = Path().apply {
            moveTo(cx - w * 0.30f, cy - h * 0.02f)
            lineTo(cx - w * 0.40f, cy - h * 0.22f)
            lineTo(cx - w * 0.28f, cy - h * 0.21f)
            lineTo(cx - w * 0.18f, cy - h * 0.03f)
            close()
        }
        drawPath(tail, Brush.linearGradient(listOf(accent, Color.White, Color(0xFF94A3B8))))

        // Far wing
        val farWing = Path().apply {
            moveTo(cx + w * 0.04f, cy - h * 0.02f)
            lineTo(cx - w * 0.12f, cy - h * 0.18f)
            lineTo(cx - w * 0.20f, cy - h * 0.17f)
            lineTo(cx - w * 0.08f, cy - h * 0.02f)
            close()
        }
        drawPath(farWing, Color(0xFFCBD5E1))

        // Main glossy fuselage
        val fuse = Path().apply {
            moveTo(cx - w * 0.34f, cy + h * 0.01f)
            quadraticTo(cx - w * 0.04f, cy - h * 0.09f, cx + w * 0.30f, cy - h * 0.03f)
            quadraticTo(cx + w * 0.44f, cy + h * 0.00f, cx + w * 0.36f, cy + h * 0.05f)
            quadraticTo(cx + w * 0.04f, cy + h * 0.09f, cx - w * 0.34f, cy + h * 0.03f)
            close()
        }
        drawPath(
            fuse,
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF64748B)))
        )
        // Gold luxury stripe
        drawLine(accent, Offset(cx - w * 0.28f, cy + h * 0.02f), Offset(cx + w * 0.30f, cy + h * 0.02f), strokeWidth = h * 0.015f, cap = StrokeCap.Round)

        // Cockpit & cabin windows
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(cx + w * 0.20f, cy - h * 0.032f),
            size = Size(w * 0.09f, h * 0.035f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        for (i in 0 until 6) {
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.85f), radius = h * 0.014f, center = Offset(cx - w * 0.14f + i * w * 0.05f, cy - h * 0.005f))
        }

        // Near swept wing
        val nearWing = Path().apply {
            moveTo(cx + w * 0.08f, cy + h * 0.04f)
            lineTo(cx - w * 0.12f, cy + h * 0.24f)
            lineTo(cx - w * 0.22f, cy + h * 0.23f)
            lineTo(cx - w * 0.10f, cy + h * 0.04f)
            close()
        }
        drawPath(nearWing, Brush.linearGradient(listOf(Color.White, Color(0xFF94A3B8))))

        // Glowing turbine engine pod + afterburner
        val engPos = Offset(cx - w * 0.18f, cy + h * 0.05f)
        drawRoundRect(Color(0xFF334155), Offset(engPos.x - w * 0.07f, engPos.y - h * 0.03f), Size(w * 0.12f, h * 0.055f), CornerRadius(16f, 16f))
        drawCircle(secondary.copy(alpha = 0.75f + sin(p * 60f) * 0.2f), radius = h * 0.028f, center = Offset(engPos.x - w * 0.08f, engPos.y))

        // Blinking navigation beacons
        val beaconOn = ((p * 12f).toInt() % 2) == 0
        if (beaconOn) {
            drawCircle(Color(0xFFEF4444), radius = w * 0.018f, center = Offset(cx - w * 0.16f, cy + h * 0.23f))
            drawCircle(Color(0xFF22C55E), radius = w * 0.018f, center = Offset(cx - w * 0.16f, cy - h * 0.17f))
        }
    }
}

private fun DrawScope.drawAnimatedLuxuryYacht(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.54f + sin(p * PI * 5.0).toFloat() * (h * 0.022f)
    val tilt = sin(p * PI * 5.0).toFloat() * 2.2f

    // Layered animated ocean waves behind hull
    for (layer in 0 until 2) {
        val wavePath = Path().apply {
            val baseY = h * (0.64f + layer * 0.07f)
            moveTo(-10f, h)
            for (i in 0..20) {
                val x = (w / 20f) * i
                val y = baseY + sin(i * 0.65 + p * PI * (6.0 + layer * 2.0)).toFloat() * (h * 0.028f)
                lineTo(x, y)
            }
            lineTo(w + 10f, h)
            close()
        }
        drawPath(
            wavePath,
            brush = Brush.verticalGradient(
                listOf(
                    (if (layer == 0) secondary else Color(0xFF0369A1)).copy(alpha = if (layer == 0) 0.52f else 0.72f),
                    Color(0xFF082F49).copy(alpha = 0.0f)
                )
            )
        )
    }

    withTransform({ rotate(degrees = tilt, pivot = Offset(cx, cy)) }) {
        // Upper deck 2
        val deck2 = Path().apply {
            moveTo(cx - w * 0.18f, cy - h * 0.10f)
            lineTo(cx + w * 0.10f, cy - h * 0.10f)
            lineTo(cx + w * 0.04f, cy - h * 0.19f)
            lineTo(cx - w * 0.14f, cy - h * 0.19f)
            close()
        }
        drawPath(deck2, Color.White)
        // Radar mast
        drawLine(accent, Offset(cx - w * 0.04f, cy - h * 0.19f), Offset(cx - w * 0.06f, cy - h * 0.30f), strokeWidth = w * 0.014f, cap = StrokeCap.Round)
        drawCircle(accent, radius = w * 0.016f, center = Offset(cx - w * 0.06f, cy - h * 0.30f))

        // Mid deck
        val deck1 = Path().apply {
            moveTo(cx - w * 0.30f, cy + h * 0.00f)
            lineTo(cx + w * 0.24f, cy + h * 0.00f)
            lineTo(cx + w * 0.14f, cy - h * 0.11f)
            lineTo(cx - w * 0.26f, cy - h * 0.11f)
            close()
        }
        drawPath(deck1, Brush.verticalGradient(listOf(Color.White, Color(0xFFCBD5E1))))

        // Sleek Hull
        val hull = Path().apply {
            moveTo(cx - w * 0.38f, cy + h * 0.00f)
            lineTo(cx + w * 0.42f, cy - h * 0.02f) // bow tip
            lineTo(cx + w * 0.30f, cy + h * 0.12f)
            lineTo(cx - w * 0.34f, cy + h * 0.12f)
            close()
        }
        drawPath(hull, Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color.White)))
        // Gold luxury waterline stripe
        drawLine(accent, Offset(cx - w * 0.34f, cy + h * 0.07f), Offset(cx + w * 0.34f, cy + h * 0.06f), strokeWidth = h * 0.016f, cap = StrokeCap.Round)

        // Glowing cabin windows
        for (i in 0 until 5) {
            drawRoundRect(
                color = Color(0xFFFFF3C4),
                topLeft = Offset(cx - w * 0.20f + i * w * 0.072f, cy - h * 0.07f),
                size = Size(w * 0.05f, h * 0.032f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
        // Bow water spray sparkles
        for (s in 0 until 8) {
            val sp = (p * 3.5f + s * 0.14f) % 1f
            drawCircle(
                color = Color.White.copy(alpha = (1f - sp) * 0.85f),
                radius = w * 0.016f * (1f - sp * 0.4f),
                center = Offset(cx + w * 0.34f - sp * w * 0.18f, cy + h * 0.11f - sin(sp * PI).toFloat() * h * 0.09f)
            )
        }
    }
}

private fun DrawScope.drawAnimatedRocket(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.44f
    val wobble = sin(p * 48f) * (w * 0.010f)

    // Thruster roar plume
    val plumeLen = h * (0.30f + sin(p * 90f) * 0.06f)
    val plume = Path().apply {
        moveTo(cx - w * 0.07f + wobble, cy + h * 0.18f)
        lineTo(cx + wobble, cy + h * 0.18f + plumeLen)
        lineTo(cx + w * 0.07f + wobble, cy + h * 0.18f)
        close()
    }
    drawPath(
        plume,
        brush = Brush.verticalGradient(
            listOf(Color.White, Color(0xFFFFEA00), Color(0xFFFF6D00), Color.Transparent)
        )
    )
    // Smoke puffs rising behind
    for (i in 0 until 10) {
        val sp = (p * 2.5f + i * 0.11f) % 1f
        val sx = cx + sin(i * 2.3f + p * 8f) * w * 0.18f * sp
        val sy = cy + h * 0.22f + sp * h * 0.32f
        drawCircle(
            color = Color.White.copy(alpha = (1f - sp) * 0.35f),
            radius = w * (0.04f + sp * 0.08f),
            center = Offset(sx, sy)
        )
    }

    withTransform({ translate(left = wobble) }) {
        // Side fins
        val leftFin = Path().apply {
            moveTo(cx - w * 0.09f, cy + h * 0.04f)
            lineTo(cx - w * 0.21f, cy + h * 0.20f)
            lineTo(cx - w * 0.09f, cy + h * 0.16f)
            close()
        }
        val rightFin = Path().apply {
            moveTo(cx + w * 0.09f, cy + h * 0.04f)
            lineTo(cx + w * 0.21f, cy + h * 0.20f)
            lineTo(cx + w * 0.09f, cy + h * 0.16f)
            close()
        }
        drawPath(leftFin, Color(0xFFE11D48))
        drawPath(rightFin, Color(0xFFE11D48))

        // Rocket fuselage
        val body = Path().apply {
            moveTo(cx, cy - h * 0.32f) // sharp nose
            quadraticTo(cx + w * 0.12f, cy - h * 0.12f, cx + w * 0.095f, cy + h * 0.18f)
            lineTo(cx - w * 0.095f, cy + h * 0.18f)
            quadraticTo(cx - w * 0.12f, cy - h * 0.12f, cx, cy - h * 0.32f)
            close()
        }
        drawPath(body, Brush.horizontalGradient(listOf(Color(0xFF94A3B8), Color.White, Color(0xFFCBD5E1))))
        // Glowing porthole window
        drawCircle(accent, radius = w * 0.048f, center = Offset(cx, cy - h * 0.04f))
        drawCircle(secondary, radius = w * 0.032f, center = Offset(cx, cy - h * 0.04f))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = w * 0.012f, center = Offset(cx - w * 0.01f, cy - h * 0.052f))
    }
}

private fun DrawScope.drawAnimatedUfoCruiser(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.44f + sin(p * PI * 4.0).toFloat() * (h * 0.03f)

    // Tractor light beam
    val beam = Path().apply {
        moveTo(cx - w * 0.14f, cy + h * 0.05f)
        lineTo(cx - w * 0.36f, h * 0.92f)
        lineTo(cx + w * 0.36f, h * 0.92f)
        lineTo(cx + w * 0.14f, cy + h * 0.05f)
        close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(secondary.copy(alpha = 0.55f), Color.Transparent)))

    // Glass dome
    drawArc(
        brush = Brush.radialGradient(listOf(Color.White, secondary, Color(0xFF1E1B4B))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - w * 0.16f, cy - h * 0.16f),
        size = Size(w * 0.32f, h * 0.22f)
    )
    // Saucer body
    drawOval(
        brush = Brush.linearGradient(listOf(Color(0xFF334155), Color.White, Color(0xFF475569))),
        topLeft = Offset(cx - w * 0.38f, cy - h * 0.05f),
        size = Size(w * 0.76f, h * 0.14f)
    )
    // Rotating neon hull lights
    for (i in 0 until 7) {
        val xOff = -0.28f + i * 0.093f
        val lightColor = Color.hsv(((i * 52f + p * 400f) % 360f), 0.9f, 1f)
        drawCircle(lightColor, radius = w * 0.022f, center = Offset(cx + w * xOff, cy + h * 0.025f))
    }
}

private fun DrawScope.drawAnimatedDragon(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f
    val flap = sin(p * PI * 7.0).toFloat()

    // Flaming dragon breath stream
    val breathLen = w * (0.28f + sin(p * 30f) * 0.06f)
    val breathPath = Path().apply {
        moveTo(cx + w * 0.20f, cy - h * 0.08f)
        quadraticTo(cx + w * 0.36f, cy - h * 0.14f + flap * 16f, cx + w * 0.20f + breathLen, cy - h * 0.02f)
        quadraticTo(cx + w * 0.34f, cy + h * 0.05f, cx + w * 0.20f, cy - h * 0.04f)
        close()
    }
    drawPath(
        breathPath,
        brush = Brush.horizontalGradient(listOf(Color.White, Color(0xFFFFEA00), Color(0xFFFF3D00), Color.Transparent))
    )

    // Sweeping scalloped dragon wings
    val wingSpread = h * (0.24f + flap * 0.09f)
    val leftWing = Path().apply {
        moveTo(cx - w * 0.02f, cy - h * 0.04f)
        quadraticTo(cx - w * 0.24f, cy - wingSpread, cx - w * 0.40f, cy - wingSpread * 0.4f)
        lineTo(cx - w * 0.24f, cy - h * 0.02f)
        lineTo(cx - w * 0.30f, cy + h * 0.08f)
        lineTo(cx - w * 0.08f, cy + h * 0.02f)
        close()
    }
    drawPath(leftWing, Brush.linearGradient(listOf(Color(0xFFB91C1C), Color(0xFFF59E0B), Color(0xFF450A0A))))
    drawPath(leftWing, accent.copy(alpha = 0.7f), style = Stroke(width = w * 0.009f))

    // Coiling serpentine golden/crimson body
    val bodyPath = Path().apply {
        moveTo(cx - w * 0.36f, cy + h * 0.22f)
        cubicTo(
            cx - w * 0.14f, cy + h * 0.28f + flap * 24f,
            cx - w * 0.02f, cy - h * 0.22f - flap * 18f,
            cx + w * 0.16f, cy - h * 0.08f
        )
    }
    drawPath(bodyPath, Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFFDC2626), accent)), style = Stroke(width = w * 0.095f, cap = StrokeCap.Round))
    drawPath(bodyPath, accent.copy(alpha = 0.75f), style = Stroke(width = w * 0.024f, cap = StrokeCap.Round))

    // Fierce dragon head & glowing eye
    val head = Path().apply {
        moveTo(cx + w * 0.08f, cy - h * 0.15f)
        lineTo(cx + w * 0.24f, cy - h * 0.10f)
        lineTo(cx + w * 0.18f, cy - h * 0.01f)
        lineTo(cx + w * 0.06f, cy - h * 0.04f)
        close()
    }
    drawPath(head, Brush.linearGradient(listOf(Color(0xFFDC2626), accent)))
    // Golden horns
    drawLine(accent, Offset(cx + w * 0.09f, cy - h * 0.14f), Offset(cx - w * 0.02f, cy - h * 0.28f), strokeWidth = w * 0.018f, cap = StrokeCap.Round)
    drawLine(accent, Offset(cx + w * 0.12f, cy - h * 0.13f), Offset(cx + w * 0.06f, cy - h * 0.26f), strokeWidth = w * 0.015f, cap = StrokeCap.Round)
    // Glowing amber eye
    drawCircle(Color(0xFFFFEA00), radius = w * 0.018f, center = Offset(cx + w * 0.15f, cy - h * 0.09f))
    drawCircle(Color.White, radius = w * 0.008f, center = Offset(cx + w * 0.15f, cy - h * 0.09f))
}

private fun DrawScope.drawAnimatedPhoenix(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f + sin(p * PI * 5.0).toFloat() * (h * 0.035f)
    val flap = sin(p * PI * 8.0).toFloat()

    // Golden trailing tail feathers
    for (t in 0 until 3) {
        val tail = Path().apply {
            moveTo(cx, cy + h * 0.04f)
            quadraticTo(cx + (t - 1) * w * 0.14f, cy + h * 0.24f, cx + (t - 1) * w * 0.22f + flap * 18f, cy + h * 0.40f)
        }
        drawPath(
            tail,
            brush = Brush.verticalGradient(listOf(accent, Color(0xFFFF6D00), Color.Transparent)),
            style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
        )
    }

    // Sweeping blazing wings
    listOf(-1f, 1f).forEach { side ->
        val wingTipY = cy - h * (0.18f + flap * 0.14f)
        val wing = Path().apply {
            moveTo(cx, cy)
            quadraticTo(cx + side * w * 0.22f, cy - h * 0.26f, cx + side * w * 0.46f, wingTipY)
            quadraticTo(cx + side * w * 0.34f, cy + h * 0.02f, cx + side * w * 0.14f, cy + h * 0.08f)
            close()
        }
        drawPath(
            wing,
            brush = Brush.linearGradient(
                listOf(Color(0xFFFFF59D), Color(0xFFFF9800), Color(0xFFE11D48)),
                start = Offset(cx, cy),
                end = Offset(cx + side * w * 0.44f, wingTipY)
            )
        )
    }

    // Radiant phoenix body & crest
    drawOval(
        brush = Brush.radialGradient(listOf(Color.White, accent, Color(0xFFFF6D00))),
        topLeft = Offset(cx - w * 0.08f, cy - h * 0.14f),
        size = Size(w * 0.16f, h * 0.26f)
    )
    drawCircle(Color(0xFFFFEA00), radius = w * 0.055f, center = Offset(cx, cy - h * 0.16f))
    // Golden crown crest
    for (c in -1..1) {
        drawLine(accent, Offset(cx, cy - h * 0.21f), Offset(cx + c * w * 0.045f, cy - h * 0.30f), strokeWidth = w * 0.014f, cap = StrokeCap.Round)
    }
    // Floating fire sparks
    for (e in 0 until 14) {
        val ep = (p * 3f + e * 0.09f) % 1f
        val ex = cx + sin(e * 1.9f + p * 7f) * w * 0.40f
        val ey = cy + h * 0.20f - ep * h * 0.48f
        drawCircle(
            color = (if (e % 2 == 0) accent else Color(0xFFFF6D00)).copy(alpha = 1f - ep),
            radius = w * 0.014f,
            center = Offset(ex, ey)
        )
    }
}

private fun DrawScope.drawAnimatedRoaringTiger(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f
    val roarPulse = 1f + sin(p * PI * 8.0).toFloat() * 0.07f

    // Expanding roaring shockwave rings
    for (r in 0 until 3) {
        val rp = ((p * 2.4f) - r * 0.25f).coerceIn(0f, 1f)
        if (rp > 0f && rp < 1f) {
            drawCircle(
                color = (if (r % 2 == 0) accent else Color(0xFFFF6D00)).copy(alpha = (1f - rp) * 0.65f),
                radius = w * (0.14f + rp * 0.42f),
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.018f * (1f - rp * 0.6f))
            )
        }
    }

    withTransform({ scale(roarPulse, roarPulse, Offset(cx, cy)) }) {
        // Golden mane aura rays
        for (i in 0 until 16) {
            val a = (i / 16.0) * 2.0 * PI + p * 0.6
            val rIn = w * 0.19f
            val rOut = w * (0.29f + (i % 2) * 0.06f)
            drawLine(
                brush = Brush.radialGradient(listOf(accent, Color(0xFFFF6D00).copy(alpha = 0f)), center = Offset(cx, cy), radius = rOut),
                start = Offset(cx + (cos(a) * rIn).toFloat(), cy + (sin(a) * rIn).toFloat()),
                end = Offset(cx + (cos(a) * rOut).toFloat(), cy + (sin(a) * rOut).toFloat()),
                strokeWidth = w * 0.032f,
                cap = StrokeCap.Round
            )
        }

        // Stylized majestic tiger head (NO circular photo frame!)
        val earL = Path().apply {
            moveTo(cx - w * 0.18f, cy - h * 0.11f)
            lineTo(cx - w * 0.24f, cy - h * 0.24f)
            lineTo(cx - w * 0.09f, cy - h * 0.18f)
            close()
        }
        val earR = Path().apply {
            moveTo(cx + w * 0.18f, cy - h * 0.11f)
            lineTo(cx + w * 0.24f, cy - h * 0.24f)
            lineTo(cx + w * 0.09f, cy - h * 0.18f)
            close()
        }
        drawPath(earL, Color(0xFFD97706))
        drawPath(earR, Color(0xFFD97706))

        val head = Path().apply {
            moveTo(cx, cy - h * 0.20f)
            quadraticTo(cx + w * 0.26f, cy - h * 0.16f, cx + w * 0.23f, cy + h * 0.04f)
            lineTo(cx + w * 0.12f, cy + h * 0.20f)
            lineTo(cx - w * 0.12f, cy + h * 0.20f)
            lineTo(cx - w * 0.23f, cy + h * 0.04f)
            quadraticTo(cx - w * 0.26f, cy - h * 0.16f, cx, cy - h * 0.20f)
            close()
        }
        drawPath(head, Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFEA580C), Color(0xFF7C2D12))))
        drawPath(head, accent, style = Stroke(width = w * 0.012f))

        // Fierce black tiger stripes
        listOf(-0.14f, -0.08f, 0.08f, 0.14f).forEach { sx ->
            drawLine(Color(0xFF1C1008), Offset(cx + w * sx, cy - h * 0.02f), Offset(cx + w * (sx * 1.45f), cy + h * 0.02f), strokeWidth = w * 0.022f, cap = StrokeCap.Round)
        }
        drawLine(Color(0xFF1C1008), Offset(cx, cy - h * 0.18f), Offset(cx, cy - h * 0.09f), strokeWidth = w * 0.022f, cap = StrokeCap.Round)

        // Glowing amber/white fierce eyes
        drawOval(Color(0xFFFFEA00), Offset(cx - w * 0.14f, cy - h * 0.06f), Size(w * 0.09f, h * 0.042f))
        drawOval(Color(0xFFFFEA00), Offset(cx + w * 0.05f, cy - h * 0.06f), Size(w * 0.09f, h * 0.042f))
        drawCircle(Color.White, radius = w * 0.016f, center = Offset(cx - w * 0.09f, cy - h * 0.04f))
        drawCircle(Color.White, radius = w * 0.016f, center = Offset(cx + w * 0.09f, cy - h * 0.04f))

        // Snout & roaring jaws with gleaming fangs
        drawOval(Color(0xFFFFE4B5), Offset(cx - w * 0.10f, cy + h * 0.03f), Size(w * 0.20f, h * 0.13f))
        drawOval(Color(0xFF450A0A), Offset(cx - w * 0.065f, cy + h * 0.085f), Size(w * 0.13f, h * 0.075f))
        drawPath(Path().apply { moveTo(cx - w * 0.04f, cy + h * 0.085f); lineTo(cx - w * 0.028f, cy + h * 0.12f); lineTo(cx - w * 0.016f, cy + h * 0.085f); close() }, Color.White)
        drawPath(Path().apply { moveTo(cx + w * 0.04f, cy + h * 0.085f); lineTo(cx + w * 0.028f, cy + h * 0.12f); lineTo(cx + w * 0.016f, cy + h * 0.085f); close() }, Color.White)
        drawPath(Path().apply { moveTo(cx - w * 0.035f, cy + h * 0.03f); lineTo(cx + w * 0.035f, cy + h * 0.03f); lineTo(cx, cy + h * 0.065f); close() }, Color(0xFF1F0D05))
    }

    // Claw slash light streaks on roar peak
    if (p in 0.25f..0.75f) {
        val alpha = sin(((p - 0.25f) / 0.50f) * PI).toFloat()
        for (c in 0 until 3) {
            drawLine(
                color = Color.White.copy(alpha = alpha * 0.85f),
                start = Offset(w * (0.14f + c * 0.06f), h * 0.18f),
                end = Offset(w * (0.72f + c * 0.06f), h * 0.78f),
                strokeWidth = w * 0.016f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawAnimatedCastle(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val rise = (1f - (1f - (p * 2.2f).coerceIn(0f, 1f)) * (1f - (p * 2.2f).coerceIn(0f, 1f))) * h * 0.10f
    val baseY = h * 0.82f - rise * 0.3f

    // Sweeping golden spotlights
    val sway = sin(p * PI * 3.0).toFloat() * w * 0.20f
    drawLine(Brush.verticalGradient(listOf(accent.copy(alpha = 0.28f), Color.Transparent)), Offset(cx - w * 0.28f, baseY), Offset(cx - w * 0.35f + sway, 0f), strokeWidth = w * 0.16f, cap = StrokeCap.Round)
    drawLine(Brush.verticalGradient(listOf(secondary.copy(alpha = 0.26f), Color.Transparent)), Offset(cx + w * 0.28f, baseY), Offset(cx + w * 0.35f - sway, 0f), strokeWidth = w * 0.16f, cap = StrokeCap.Round)

    // Towers & spires
    listOf(-0.24f to 0.40f, 0f to 0.54f, 0.24f to 0.40f).forEach { (xOff, th) ->
        val tx = cx + w * xOff
        val tw = if (xOff == 0f) w * 0.20f else w * 0.13f
        val topY = baseY - h * th
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF475569))),
            topLeft = Offset(tx - tw / 2f, topY),
            size = Size(tw, h * th)
        )
        // Golden cone spire roof
        val spire = Path().apply {
            moveTo(tx, topY - h * 0.16f)
            lineTo(tx + tw * 0.65f, topY + 2f)
            lineTo(tx - tw * 0.65f, topY + 2f)
            close()
        }
        drawPath(spire, Brush.linearGradient(listOf(Color(0xFFFFF59D), accent, Color(0xFF92400E))))
        // Glowing arched window
        drawRoundRect(Color(0xFFFFEA00), Offset(tx - tw * 0.16f, topY + h * 0.08f), Size(tw * 0.32f, h * 0.06f), CornerRadius(12f, 12f))
    }
    // Grand gate arch
    drawRoundRect(Color(0xFF3B140C), Offset(cx - w * 0.065f, baseY - h * 0.12f), Size(w * 0.13f, h * 0.12f), CornerRadius(24f, 24f))
    // Sparkles bursting above spires
    for (s in 0 until 12) {
        val sp = (p * 2.2f + s * 0.15f) % 1f
        drawCircle(accent.copy(alpha = 1f - sp), radius = w * 0.014f, center = Offset(cx + sin(s * 2.1f) * w * 0.38f, h * 0.24f + sin(p * 6f + s) * h * 0.10f))
    }
}

private fun DrawScope.drawAnimatedCrown(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.50f + sin(p * PI * 4.0).toFloat() * (h * 0.025f)
    val tilt = sin(p * PI * 3.0).toFloat() * 6f

    withTransform({ rotate(tilt, Offset(cx, cy)) }) {
        val crown = Path().apply {
            moveTo(cx - w * 0.30f, cy + h * 0.16f)
            lineTo(cx - w * 0.34f, cy - h * 0.14f)
            lineTo(cx - w * 0.14f, cy + h * 0.02f)
            lineTo(cx, cy - h * 0.24f)
            lineTo(cx + w * 0.14f, cy + h * 0.02f)
            lineTo(cx + w * 0.34f, cy - h * 0.14f)
            lineTo(cx + w * 0.30f, cy + h * 0.16f)
            close()
        }
        drawPath(crown, Brush.linearGradient(listOf(Color(0xFFFFF59D), accent, Color(0xFFB45309), accent)))
        drawPath(crown, Color.White.copy(alpha = 0.75f), style = Stroke(width = w * 0.012f, join = StrokeJoin.Round))
        // Jewels
        drawCircle(Color(0xFFE11D48), radius = w * 0.036f, center = Offset(cx, cy + h * 0.08f))
        drawCircle(secondary, radius = w * 0.026f, center = Offset(cx - w * 0.16f, cy + h * 0.08f))
        drawCircle(Color(0xFF10B981), radius = w * 0.026f, center = Offset(cx + w * 0.16f, cy + h * 0.08f))
        // Point pearls
        listOf(Offset(cx, cy - h * 0.24f), Offset(cx - w * 0.34f, cy - h * 0.14f), Offset(cx + w * 0.34f, cy - h * 0.14f)).forEach { pt ->
            drawCircle(Color.White, radius = w * 0.028f, center = pt)
        }
    }
    // Twinkling diamond flare rays
    for (i in 0 until 8) {
        val a = (i / 8.0) * 2.0 * PI + p * 2.2
        val dist = w * 0.40f
        val pt = Offset(cx + (cos(a) * dist).toFloat(), cy + (sin(a) * dist).toFloat())
        val tw = 0.3f + 0.7f * ((sin(p * 18f + i * 1.6f) + 1f) * 0.5f)
        drawCircle(Color.White.copy(alpha = tw), radius = w * 0.016f, center = pt)
    }
}

private fun DrawScope.drawAnimatedDiamondRing(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f
    // Gold/platinum band
    drawCircle(
        brush = Brush.sweepGradient(listOf(accent, Color.White, accent, Color(0xFF94A3B8), accent)),
        radius = w * 0.23f,
        center = Offset(cx, cy),
        style = Stroke(width = w * 0.055f)
    )
    // Sparkling diamond gem atop band
    val gemY = cy - w * 0.28f
    val gem = Path().apply {
        moveTo(cx, gemY - h * 0.13f)
        lineTo(cx + w * 0.14f, gemY - h * 0.02f)
        lineTo(cx, gemY + h * 0.10f)
        lineTo(cx - w * 0.14f, gemY - h * 0.02f)
        close()
    }
    drawPath(gem, Brush.linearGradient(listOf(Color.White, Color(0xFFBAE6FD), secondary, Color.White)))
    drawPath(gem, Color.White, style = Stroke(width = w * 0.010f))
    // Rotating starburst flare
    rotate(p * 240f, Offset(cx, gemY - h * 0.02f)) {
        drawLine(Color.White, Offset(cx - w * 0.20f, gemY - h * 0.02f), Offset(cx + w * 0.20f, gemY - h * 0.02f), strokeWidth = w * 0.014f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx, gemY - h * 0.20f), Offset(cx, gemY + h * 0.16f), strokeWidth = w * 0.014f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.buildHeartPath(center: Offset, sizeVal: Float): Path {
    return Path().apply {
        moveTo(center.x, center.y + sizeVal * 0.48f)
        cubicTo(
            center.x - sizeVal * 0.90f, center.y - sizeVal * 0.04f,
            center.x - sizeVal * 0.50f, center.y - sizeVal * 0.76f,
            center.x, center.y - sizeVal * 0.24f
        )
        cubicTo(
            center.x + sizeVal * 0.50f, center.y - sizeVal * 0.76f,
            center.x + sizeVal * 0.90f, center.y - sizeVal * 0.04f,
            center.x, center.y + sizeVal * 0.48f
        )
        close()
    }
}

private fun DrawScope.drawHeartShape(center: Offset, sizeVal: Float, color: Color) {
    drawPath(buildHeartPath(center, sizeVal), color)
}

private fun DrawScope.drawVolumetricHeart3D(center: Offset, sizeVal: Float, baseColor: Color, highlightColor: Color) {
    val hp = buildHeartPath(center, sizeVal)
    // Soft deep shadow underneath for 3D depth (frameless over room)
    drawPath(
        buildHeartPath(Offset(center.x, center.y + sizeVal * 0.045f), sizeVal * 1.03f),
        Color(0xFF450A1F).copy(alpha = 0.52f)
    )
    // Main glossy volumetric radial ruby/gold gradient
    drawPath(
        path = hp,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFD1DC),
                highlightColor,
                baseColor,
                Color(0xFF6B0628)
            ),
            center = Offset(center.x - sizeVal * 0.16f, center.y - sizeVal * 0.18f),
            radius = sizeVal * 0.92f
        )
    )
    // Fine metallic rim glow
    drawPath(
        path = hp,
        brush = Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.85f), highlightColor.copy(alpha = 0.4f), Color(0xFFFDE047).copy(alpha = 0.65f))
        ),
        style = Stroke(width = (sizeVal * 0.032f).coerceAtLeast(1.8f))
    )
    // Curved upper-left specular glass reflection
    val specPath = Path().apply {
        moveTo(center.x - sizeVal * 0.34f, center.y - sizeVal * 0.22f)
        cubicTo(
            center.x - sizeVal * 0.30f, center.y - sizeVal * 0.42f,
            center.x - sizeVal * 0.12f, center.y - sizeVal * 0.42f,
            center.x - sizeVal * 0.08f, center.y - sizeVal * 0.28f
        )
    }
    drawPath(specPath, Color.White.copy(alpha = 0.72f), style = Stroke(width = (sizeVal * 0.055f).coerceAtLeast(2.2f), cap = StrokeCap.Round))
    drawCircle(Color.White.copy(alpha = 0.8f), radius = sizeVal * 0.045f, center = Offset(center.x - sizeVal * 0.24f, center.y - sizeVal * 0.08f))
}

private fun DrawScope.drawAnimatedHearts(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f

    val isGoldHeart = (accent.red > 0.85f && accent.green > 0.65f && accent.blue < 0.35f)
    val mainRuby = if (isGoldHeart) Color(0xFFFF1E62) else Color(0xFFFF175A)
    val rimGlow = if (isGoldHeart) Color(0xFFFDE047) else Color(0xFFFF7AA2)

    val burstStart = 0.64f
    val blastP = ((p - burstStart) / (1f - burstStart)).coerceIn(0f, 1f)

    // Phase 1 (0..0.64): Realistic double-pulse LUB-DUB heartbeat + growing glow + pre-blast tremble
    val cycle = (p * 4.2f) % 1f
    val lub = kotlin.math.exp(-((cycle - 0.16f) * (cycle - 0.16f)) / 0.0055f)
    val dub = kotlin.math.exp(-((cycle - 0.34f) * (cycle - 0.34f)) / 0.0080f) * 0.68f
    val pulseBoost = (lub + dub).coerceIn(0f, 1.15f)
    val preBurstSwell = if (p in 0.48f..burstStart) ((p - 0.48f) / 0.16f) * 0.26f else 0f
    val heartScale = 1f + pulseBoost * 0.20f + preBurstSwell
    val shakeAmp = if (p in 0.50f..burstStart) ((p - 0.50f) / 0.14f) * w * 0.022f else 0f
    val shakeX = sin(p * 115f) * shakeAmp
    val shakeY = cos(p * 95f) * shakeAmp * 0.6f

    // Pulsing heartbeat aura ring (frameless — fades cleanly into the room)
    val auraAlpha = if (blastP > 0f) (1f - blastP) * 0.45f else (0.18f + pulseBoost * 0.26f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(mainRuby.copy(alpha = auraAlpha), rimGlow.copy(alpha = auraAlpha * 0.38f), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * (0.42f + pulseBoost * 0.10f)
        ),
        radius = w * (0.42f + pulseBoost * 0.10f),
        center = Offset(cx, cy)
    )

    // Rising ambient mini hearts during beating phase
    if (blastP < 0.7f) {
        val ambAlpha = (1f - blastP / 0.7f).coerceIn(0f, 1f)
        for (i in 0 until 8) {
            val hp = (p * 1.45f + i * 0.13f) % 1f
            val hx = cx + sin(i * 2.1f + p * 5f) * w * 0.32f
            val hy = h * (0.82f - hp * 0.74f)
            drawHeartShape(
                Offset(hx, hy),
                w * (0.036f + (i % 3) * 0.014f),
                (if (i % 2 == 0) mainRuby else rimGlow).copy(alpha = (1f - hp) * 0.75f * ambAlpha)
            )
        }
    }

    // Center 3D Heart while beating (scales up rapidly & dissolves at burst)
    if (blastP < 0.28f) {
        val burstFade = (1f - blastP / 0.28f).coerceIn(0f, 1f)
        val popScale = heartScale * (1f + blastP * 1.45f)
        withTransform({
            translate(shakeX, shakeY)
            scale(popScale, popScale, Offset(cx, cy))
        }) {
            drawVolumetricHeart3D(
                Offset(cx, cy),
                w * 0.29f,
                mainRuby.copy(alpha = burstFade),
                rimGlow.copy(alpha = burstFade)
            )
        }
    }

    // Heartbeat shockwave ring on each beat + huge rings on final burst
    if (pulseBoost > 0.35f && blastP == 0f) {
        drawCircle(
            color = rimGlow.copy(alpha = (pulseBoost - 0.35f) * 0.55f),
            radius = w * (0.24f + pulseBoost * 0.16f),
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.016f)
        )
    }

    // Phase 2 (0.64..1.0): Dramatic Heart Burst / Blast into mini-hearts, shockwaves & gold sparkles!
    if (blastP > 0f) {
        val eased = 1f - (1f - blastP) * (1f - blastP)
        val fade = (1f - blastP * 0.92f).coerceIn(0f, 1f)
        // Double expanding blast shockwave rings
        drawCircle(
            color = Color.White.copy(alpha = fade * 0.72f),
            radius = w * (0.14f + eased * 0.44f),
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.022f * (1f - blastP * 0.6f))
        )
        drawCircle(
            color = rimGlow.copy(alpha = fade * 0.85f),
            radius = w * (0.08f + eased * 0.52f),
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.015f)
        )
        // 20 flying mini-hearts blasting radially outward with slight gravity arc
        for (i in 0 until 20) {
            val angle = (i / 20.0) * 2.0 * PI + (i % 3) * 0.18
            val speed = 0.28f + (i % 4) * 0.11f
            val dist = w * speed * eased
            val px = cx + (cos(angle) * dist).toFloat()
            val py = cy + (sin(angle) * dist).toFloat() + blastP * blastP * h * 0.10f
            val miniSize = w * (0.055f + (i % 3) * 0.022f) * (1f - blastP * 0.42f)
            val color = when (i % 4) {
                0 -> Color(0xFFFF175A)
                1 -> Color(0xFFFF6B9E)
                2 -> Color(0xFFFDE047)
                else -> Color(0xFFFFC1D9)
            }
            rotate((i * 29f + blastP * 110f), Offset(px, py)) {
                drawHeartShape(Offset(px, py), miniSize, color.copy(alpha = fade))
            }
        }
        // 16 bright golden diamond sparkles scattering out
        for (s in 0 until 16) {
            val ang = (s / 16.0) * 2.0 * PI + 0.22
            val dist = w * (0.18f + (s % 3) * 0.14f) * eased
            val sx = cx + (cos(ang) * dist).toFloat()
            val sy = cy + (sin(ang) * dist).toFloat()
            drawCircle(
                color = (if (s % 2 == 0) Color.White else Color(0xFFFDE047)).copy(alpha = fade),
                radius = w * (0.014f + (s % 3) * 0.008f),
                center = Offset(sx, sy)
            )
        }
    }
}

private fun DrawScope.drawAnimatedRoseSakura(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f
    // Drifting swirling petals
    for (i in 0 until 18) {
        val pp = (p * 1.6f + i * 0.09f) % 1f
        val ang = i * 0.85 + p * 5.0
        val rad = w * (0.18f + pp * 0.36f)
        val px = cx + (cos(ang) * rad).toFloat()
        val py = cy + (sin(ang) * rad).toFloat()
        rotate((p * 360f + i * 40f), Offset(px, py)) {
            drawOval(Color(0xFFFF9EB5).copy(alpha = 1f - pp * 0.5f), Offset(px - w * 0.03f, py - w * 0.016f), Size(w * 0.06f, w * 0.032f))
        }
    }
    // Layered blooming center flower
    val bloom = 0.85f + sin(p * PI * 3.0).toFloat() * 0.15f
    withTransform({ scale(bloom, bloom, Offset(cx, cy)); rotate(p * 75f, Offset(cx, cy)) }) {
        for (k in 0 until 6) {
            val a = k * (PI / 3.0)
            val px = cx + (cos(a) * w * 0.11f).toFloat()
            val py = cy + (sin(a) * w * 0.11f).toFloat()
            drawCircle(if (k % 2 == 0) Color(0xFFFF4D8D) else Color(0xFFFFB7C5), radius = w * 0.11f, center = Offset(px, py))
        }
        drawCircle(accent, radius = w * 0.06f, center = Offset(cx, cy))
    }
}

private fun DrawScope.drawAnimatedTreasureChest(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.58f
    val open = (p * 2.5f).coerceIn(0f, 1f)
    // Light rays bursting from chest
    for (r in 0 until 7) {
        val ang = -PI * 0.85 + r * (PI * 0.70 / 6.0)
        drawLine(
            brush = Brush.linearGradient(listOf(accent.copy(alpha = open * 0.8f), Color.Transparent), Offset(cx, cy - h * 0.06f), Offset(cx + (cos(ang) * w * 0.45f).toFloat(), cy + (sin(ang) * h * 0.48f).toFloat())),
            start = Offset(cx, cy - h * 0.06f),
            end = Offset(cx + (cos(ang) * w * 0.45f).toFloat(), cy + (sin(ang) * h * 0.48f).toFloat()),
            strokeWidth = w * 0.04f,
            cap = StrokeCap.Round
        )
    }
    // Fountain of spinning gold coins
    for (c in 0 until 12) {
        val cp = (p * 2.1f + c * 0.11f) % 1f
        val x = cx + sin(c * 2.3f) * w * 0.34f * cp
        val y = cy - h * 0.06f - sin(cp * PI).toFloat() * h * 0.36f
        drawCircle(accent, radius = w * 0.032f, center = Offset(x, y))
        drawCircle(Color.White.copy(alpha = 0.7f), radius = w * 0.014f, center = Offset(x - w * 0.008f, y - w * 0.008f))
    }
    // Chest base & gold trim
    drawRoundRect(Color(0xFF78350F), Offset(cx - w * 0.28f, cy - h * 0.04f), Size(w * 0.56f, h * 0.22f), CornerRadius(18f, 18f))
    drawRoundRect(accent, Offset(cx - w * 0.28f, cy - h * 0.04f), Size(w * 0.56f, h * 0.22f), CornerRadius(18f, 18f), style = Stroke(width = w * 0.022f))
    // Hinged lid opening
    rotate(-open * 38f, Offset(cx - w * 0.28f, cy - h * 0.04f)) {
        drawRoundRect(Color(0xFF92400E), Offset(cx - w * 0.28f, cy - h * 0.16f), Size(w * 0.56f, h * 0.12f), CornerRadius(24f, 24f))
        drawRoundRect(accent, Offset(cx - w * 0.28f, cy - h * 0.16f), Size(w * 0.56f, h * 0.12f), CornerRadius(24f, 24f), style = Stroke(width = w * 0.020f))
    }
}

private fun DrawScope.drawAnimatedMagicLamp(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.58f
    // Swirling mystical smoke rising from spout
    for (i in 0 until 10) {
        val sp = (p * 1.9f + i * 0.12f) % 1f
        val sx = cx + w * 0.24f - sp * w * 0.24f + sin(sp * PI * 3.0).toFloat() * w * 0.08f
        val sy = cy - h * 0.04f - sp * h * 0.42f
        drawCircle(secondary.copy(alpha = (1f - sp) * 0.55f), radius = w * (0.03f + sp * 0.07f), center = Offset(sx, sy))
    }
    // Golden lamp body
    drawOval(Brush.linearGradient(listOf(Color(0xFFFFF59D), accent, Color(0xFFB45309))), Offset(cx - w * 0.22f, cy - h * 0.08f), Size(w * 0.40f, h * 0.18f))
    // Spout
    drawLine(accent, Offset(cx + w * 0.14f, cy - h * 0.01f), Offset(cx + w * 0.30f, cy - h * 0.12f), strokeWidth = w * 0.048f, cap = StrokeCap.Round)
    // Handle ring
    drawCircle(accent, radius = w * 0.07f, center = Offset(cx - w * 0.25f, cy - h * 0.01f), style = Stroke(width = w * 0.024f))
}

private fun DrawScope.drawAnimatedLollipop(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.42f
    drawLine(Color.White, Offset(cx, cy + w * 0.18f), Offset(cx, h * 0.88f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
    rotate(p * 360f, Offset(cx, cy)) {
        drawCircle(
            brush = Brush.sweepGradient(listOf(Color(0xFFFF4D8D), Color(0xFFFFEA00), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFFF4D8D))),
            radius = w * 0.22f,
            center = Offset(cx, cy)
        )
        drawCircle(Color.White.copy(alpha = 0.7f), radius = w * 0.13f, center = Offset(cx, cy), style = Stroke(width = w * 0.028f))
        drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.05f, center = Offset(cx, cy))
    }
}

private fun DrawScope.drawAnimatedLantern(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f + sin(p * PI * 3.0).toFloat() * w * 0.06f
    val cy = h * 0.48f - sin(p * PI * 2.0).toFloat() * h * 0.05f
    val flicker = 0.75f + sin(p * 28f) * 0.25f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFB703).copy(alpha = 0.5f * flicker), Color.Transparent), Offset(cx, cy), w * 0.36f), radius = w * 0.36f, center = Offset(cx, cy))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFF6D00), Color(0xFFDC2626))),
        topLeft = Offset(cx - w * 0.18f, cy - h * 0.22f),
        size = Size(w * 0.36f, h * 0.40f),
        cornerRadius = CornerRadius(48f, 48f)
    )
    drawLine(accent, Offset(cx - w * 0.12f, cy + h * 0.18f), Offset(cx + w * 0.12f, cy + h * 0.18f), strokeWidth = w * 0.02f)
}

private fun DrawScope.drawAnimatedGalaxy(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f
    rotate(p * 180f, Offset(cx, cy)) {
        for (arm in 0 until 4) {
            val baseAng = arm * (PI / 2.0)
            for (s in 0 until 16) {
                val frac = s / 16f
                val ang = baseAng + frac * 3.4
                val r = frac * w * 0.44f
                val pt = Offset(cx + (cos(ang) * r).toFloat(), cy + (sin(ang) * r).toFloat())
                val col = when (arm % 3) {
                    0 -> secondary
                    1 -> accent
                    else -> Color(0xFFE879F9)
                }
                drawCircle(col.copy(alpha = 1f - frac * 0.4f), radius = w * (0.012f + (1f - frac) * 0.022f), center = pt)
            }
        }
    }
    drawCircle(Brush.radialGradient(listOf(Color.White, accent, Color.Transparent), Offset(cx, cy), w * 0.18f), radius = w * 0.18f, center = Offset(cx, cy))
}

private fun DrawScope.drawAnimatedCelebration(p: Float, accent: Color, secondary: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f
    // Bursting multi-ring sparkles & glowing star
    for (i in 0 until 16) {
        val a = (i / 16.0) * 2.0 * PI + p * 3.2
        val r = w * (0.14f + sin(p * PI).toFloat() * 0.28f)
        drawCircle(
            color = (if (i % 2 == 0) accent else secondary).copy(alpha = 1f - p * 0.35f),
            radius = w * (0.022f + (i % 3) * 0.010f),
            center = Offset(cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat())
        )
    }
    rotate(p * 180f, Offset(cx, cy)) {
        val star = Path().apply {
            for (i in 0 until 8) {
                val r = if (i % 2 == 0) w * 0.20f else w * 0.08f
                val a = (i / 8.0) * 2.0 * PI - PI / 2.0
                val px = cx + (cos(a) * r).toFloat()
                val py = cy + (sin(a) * r).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(star, Brush.radialGradient(listOf(Color.White, accent, secondary), Offset(cx, cy), w * 0.20f))
    }
}
