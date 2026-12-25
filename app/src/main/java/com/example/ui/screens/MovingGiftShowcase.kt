package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.GiftAnimationEvent
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ObsidianVoid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MovingGiftKind {
    NONE,
    PLANE_JET,
    CASTLE_PALACE,
    HYPER_CAR,
    LUXURY_YACHT,
    GALAXY_ROCKET
}

fun resolveMovingGiftKind(giftId: String, giftName: String, coinCost: Long): MovingGiftKind {
    if (coinCost < 500L) return MovingGiftKind.NONE
    val k = "$giftId $giftName".lowercase()
    return when {
        "jet" in k || "plane" in k || "aircraft" in k || "flight" in k || "falcon" in k || "eagle" in k ->
            MovingGiftKind.PLANE_JET
        "rocket" in k || "meteor" in k || "universe" in k || "galaxy" in k ->
            MovingGiftKind.GALAXY_ROCKET
        "castle" in k || "palace" in k || "villa" in k || "sphinx" in k || "carriage" in k ->
            MovingGiftKind.CASTLE_PALACE
        "yacht" in k || "ferry" in k || "moon_boat" in k || "moon boat" in k || "ship" in k ->
            MovingGiftKind.LUXURY_YACHT
        "car" in k || "hyper" in k || "bike" in k || "moto" in k || "coupe" in k ->
            MovingGiftKind.HYPER_CAR
        else -> MovingGiftKind.NONE
    }
}

/**
 * Full-screen choreographed moving showcase for luxury/expensive gifts (>= 1,000 G):
 * - Plane/Jet: banks diagonally across the sky with twin luminous contrails & clouds.
 * - Castle/Palace: rises majestically from below into sweeping golden beams & halo crest.
 * - Hyper Car/Bike: rockets horizontally left-to-right leaving neon afterburners & speed streaks.
 * - Yacht/Ferry: glides across shimmering ocean waves under starlight.
 * - Galaxy Rocket: ignites at bottom center and blasts straight upward into a nebula burst.
 */
@Composable
fun MovingGiftShowcaseOverlay(
    event: GiftAnimationEvent,
    kind: MovingGiftKind,
    progress: Float,
    fadeOutAlpha: Float,
    palette: List<Color>,
    effectiveLevel: Int,
    modifier: Modifier = Modifier
) {
    val primary = palette.getOrElse(0) { ChampagneGold }
    val secondary = palette.getOrElse(1) { ElectricCyan }
    val deep = palette.getOrElse(2) { ObsidianVoid }
    val density = LocalDensity.current

    val titleBadge = when (kind) {
        MovingGiftKind.PLANE_JET -> "SKYLINE FLYOVER"
        MovingGiftKind.CASTLE_PALACE -> "ROYAL ASCENSION"
        MovingGiftKind.HYPER_CAR -> "NITRO HYPER DASH"
        MovingGiftKind.LUXURY_YACHT -> "GOLDEN VOYAGE"
        MovingGiftKind.GALAXY_ROCKET -> "ORBITAL LAUNCH"
        MovingGiftKind.NONE -> "GRAND SHOWCASE"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(fadeOutAlpha)
            .background(
                Brush.verticalGradient(
                    when (kind) {
                        MovingGiftKind.PLANE_JET -> listOf(Color(0xD90A192F), Color(0xCC102A43), Color(0xCC060C18))
                        MovingGiftKind.CASTLE_PALACE -> listOf(Color(0xD92B1440), Color(0xCC1B0D2E), Color(0xCC090612))
                        MovingGiftKind.HYPER_CAR -> listOf(Color(0xD9070B1A), Color(0xCC1A0B2E), Color(0xCC050812))
                        MovingGiftKind.LUXURY_YACHT -> listOf(Color(0xD9041C32), Color(0xCC064663), Color(0xCC041421))
                        MovingGiftKind.GALAXY_ROCKET -> listOf(Color(0xE60B0620), Color(0xCC1E1042), Color(0xCC05030D))
                        MovingGiftKind.NONE -> listOf(deep.copy(alpha = 0.5f), ObsidianVoid.copy(alpha = 0.65f))
                    }
                )
            )
    ) {
        // Background FX layer tailored to each moving vehicle/structure
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Twinkling stars in upper sky
            for (s in 0 until 28) {
                val sx = ((s * 97) % 100) / 100f * w
                val sy = ((s * 53) % 62) / 100f * h
                val twinkle = (0.3f + 0.7f * sin(progress * 10f + s * 1.4f).let { (it + 1f) * 0.5f })
                drawCircle(
                    color = Color.White.copy(alpha = twinkle * 0.75f),
                    radius = 1.6f + (s % 3) * 1.2f,
                    center = Offset(sx, sy)
                )
            }

            when (kind) {
                MovingGiftKind.PLANE_JET -> {
                    val jetX = w * (-0.28f + progress * 1.56f)
                    val jetY = h * (0.72f - progress * 0.54f)
                    // Sweeping drifting cloud ribbons
                    for (c in 0 until 6) {
                        val cloudX = ((w * 1.3f - progress * w * (0.45f + c * 0.08f) + c * w * 0.25f) % (w * 1.4f)) - w * 0.2f
                        val cloudY = h * (0.20f + c * 0.12f)
                        drawOval(
                            color = Color.White.copy(alpha = 0.10f),
                            topLeft = Offset(cloudX, cloudY),
                            size = androidx.compose.ui.geometry.Size(w * 0.42f, h * 0.06f)
                        )
                    }
                    // Twin luminous exhaust contrails behind the flying jet
                    val tailX = jetX - 42f
                    val tailY = jetY + 26f
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.85f), secondary.copy(alpha = 0.35f), Color.Transparent),
                            start = Offset(tailX, tailY),
                            end = Offset(tailX - w * 0.55f, tailY + h * 0.20f)
                        ),
                        start = Offset(tailX, tailY),
                        end = Offset(tailX - w * 0.55f, tailY + h * 0.20f),
                        strokeWidth = 18f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(ChampagneGold.copy(alpha = 0.8f), primary.copy(alpha = 0.28f), Color.Transparent),
                            start = Offset(tailX + 20f, tailY + 22f),
                            end = Offset(tailX - w * 0.48f, tailY + h * 0.25f)
                        ),
                        start = Offset(tailX + 20f, tailY + 22f),
                        end = Offset(tailX - w * 0.48f, tailY + h * 0.25f),
                        strokeWidth = 12f,
                        cap = StrokeCap.Round
                    )
                }

                MovingGiftKind.CASTLE_PALACE -> {
                    val riseT = (progress / 0.45f).coerceIn(0f, 1f)
                    val easedRise = 1f - (1f - riseT) * (1f - riseT) * (1f - riseT)
                    val groundY = h * 0.72f
                    // Grand sweeping golden cathedral beams
                    val beamSway = sin(progress * PI * 2.0).toFloat() * w * 0.16f
                    for (b in listOf(-0.35f, -0.15f, 0.15f, 0.35f)) {
                        drawLine(
                            brush = Brush.verticalGradient(
                                listOf(ChampagneGold.copy(alpha = 0.26f * easedRise), Color.Transparent)
                            ),
                            start = Offset(cx + w * b * 0.2f, groundY),
                            end = Offset(cx + w * b + beamSway, h * 0.02f),
                            strokeWidth = w * 0.16f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Rising golden embers & royal crest dust
                    for (p in 0 until 24) {
                        val px = cx + sin(p * 1.9 + progress * 2.5).toFloat() * w * 0.42f
                        val py = groundY - (((progress * 1.6f + p * 0.09f) % 1f) * h * 0.65f)
                        drawCircle(
                            color = (if (p % 2 == 0) ChampagneGold else Color(0xFFFDE68A)).copy(alpha = 0.78f * easedRise),
                            radius = 3.5f + (p % 4) * 2.2f,
                            center = Offset(px, py)
                        )
                    }
                    // Aurora royal arch glow behind castle
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(ChampagneGold.copy(alpha = 0.42f * easedRise), primary.copy(alpha = 0.18f * easedRise), Color.Transparent),
                            center = Offset(cx, h * (0.64f - easedRise * 0.18f)),
                            radius = size.minDimension * 0.56f
                        ),
                        radius = size.minDimension * 0.56f,
                        center = Offset(cx, h * (0.64f - easedRise * 0.18f))
                    )
                }

                MovingGiftKind.HYPER_CAR -> {
                    val carX = w * (-0.34f + progress * 1.68f)
                    val carY = h * 0.52f
                    // High-velocity neon road streaks
                    for (i in 0 until 16) {
                        val sy = h * (0.36f + (i % 8) * 0.048f)
                        val streakX = ((w * 1.4f - progress * w * (2.6f + (i % 3) * 0.8f) + i * 190f) % (w * 1.5f)) - w * 0.25f
                        drawLine(
                            color = (if (i % 2 == 0) secondary else primary).copy(alpha = 0.55f),
                            start = Offset(streakX, sy),
                            end = Offset(streakX + 180f, sy),
                            strokeWidth = if (i % 3 == 0) 6f else 3f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Glowing asphalt reflection strip
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.Transparent, secondary.copy(alpha = 0.24f), Color.Transparent),
                            startY = carY + 35f,
                            endY = carY + 145f
                        ),
                        topLeft = Offset(0f, carY + 35f),
                        size = androidx.compose.ui.geometry.Size(w, 110f)
                    )
                    // Blazing dual tail-light / turbo afterburner trail behind car
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0xFFEF4444).copy(alpha = 0.7f), ChampagneGold),
                            startX = carX - w * 0.55f,
                            endX = carX - 30f
                        ),
                        start = Offset(carX - w * 0.55f, carY + 18f),
                        end = Offset(carX - 30f, carY + 18f),
                        strokeWidth = 20f,
                        cap = StrokeCap.Round
                    )
                    // Tire spark bursts behind rear wheel
                    for (sp in 0 until 10) {
                        val dx = -48f - sp * 26f - (progress * 90f % 60f)
                        val dy = 42f - absSin(progress * 18f + sp * 0.9f) * 38f
                        drawCircle(
                            color = Color(0xFFFFD166).copy(alpha = (1f - sp / 10f) * 0.95f),
                            radius = 3.5f + (sp % 2) * 2.5f,
                            center = Offset(carX + dx, carY + dy)
                        )
                    }
                }

                MovingGiftKind.LUXURY_YACHT -> {
                    val waterTop = h * 0.56f
                    // Deep shimmering moonlit ocean waves
                    for (layer in 0 until 4) {
                        val yBase = waterTop + layer * h * 0.055f
                        val wavePath = Path().apply {
                            moveTo(0f, h)
                            var x = 0f
                            while (x <= w + 40f) {
                                val wy = yBase + sin((x / w) * 2.0 * PI * (1.8 + layer * 0.35) + progress * 9.0 + layer).toFloat() * (14f + layer * 3f)
                                lineTo(x, wy)
                                x += 28f
                            }
                            lineTo(w, h)
                            close()
                        }
                        drawPath(
                            path = wavePath,
                            color = when (layer) {
                                0 -> Color(0xFF0EA5E9).copy(alpha = 0.25f)
                                1 -> Color(0xFF0284C7).copy(alpha = 0.32f)
                                2 -> Color(0xFF0369A1).copy(alpha = 0.42f)
                                else -> Color(0xFF082F49).copy(alpha = 0.65f)
                            }
                        )
                    }
                    // Moonbeam shimmer on water
                    drawOval(
                        brush = Brush.radialGradient(
                            listOf(ChampagneGold.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(cx, waterTop - h * 0.14f),
                            radius = w * 0.38f
                        ),
                        topLeft = Offset(cx - w * 0.38f, waterTop - h * 0.28f),
                        size = androidx.compose.ui.geometry.Size(w * 0.76f, h * 0.28f)
                    )
                }

                MovingGiftKind.GALAXY_ROCKET -> {
                    val launchT = ((progress - 0.12f) / 0.88f).coerceIn(0f, 1f)
                    val easedLaunch = launchT * launchT
                    val rocketY = h * (0.76f - easedLaunch * 1.12f)
                    val wobble = if (progress < 0.20f) sin(progress * 110f) * 8f else 0f
                    val rocketX = cx + wobble

                    // Expanding launch pad smoke & nebula shockwave rings
                    for (r in 0 until 4) {
                        val rp = ((progress * 1.8f) - r * 0.18f).coerceIn(0f, 1f)
                        if (rp > 0f) {
                            drawCircle(
                                color = (if (r % 2 == 0) secondary else primary).copy(alpha = (1f - rp) * 0.62f),
                                radius = size.minDimension * (0.08f + rp * 0.56f),
                                center = Offset(cx, h * 0.76f),
                                style = Stroke(width = 7f * (1f - rp * 0.5f))
                            )
                        }
                    }

                    // Roaring vertical plasma exhaust plume
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, Color(0xFFFDE047), Color(0xFFF97316), Color(0xFFEF4444).copy(alpha = 0.2f), Color.Transparent),
                            startY = rocketY + 45f,
                            endY = (rocketY + 45f + h * 0.55f).coerceAtMost(h * 1.1f)
                        ),
                        start = Offset(rocketX, rocketY + 45f),
                        end = Offset(rocketX, (rocketY + 45f + h * 0.55f).coerceAtMost(h * 1.1f)),
                        strokeWidth = 42f,
                        cap = StrokeCap.Round
                    )

                    // Orbit sparks bursting near apex
                    if (progress > 0.45f) {
                        val bp = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)
                        for (a in 0 until 20) {
                            val ang = (a / 20.0) * 2.0 * PI + bp * 2.2
                            val dist = bp * size.minDimension * 0.48f
                            drawCircle(
                                color = palette[a % palette.size].copy(alpha = (1f - bp * 0.65f)),
                                radius = 5f + (a % 3) * 4f,
                                center = Offset(cx + (cos(ang) * dist).toFloat(), h * 0.26f + (sin(ang) * dist).toFloat())
                            )
                        }
                    }
                }

                MovingGiftKind.NONE -> Unit
            }
        }

        // Choreographed MOVING photorealistic Gift Artwork
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wPx = with(density) { maxWidth.toPx() }
            val hPx = with(density) { maxHeight.toPx() }
            val objDp = if (effectiveLevel >= 4) 176.dp else 148.dp
            val halfObjPx = with(density) { (objDp / 2).toPx() }

            val tx: Float
            val ty: Float
            val rotZ: Float
            val objScale: Float

            when (kind) {
                MovingGiftKind.PLANE_JET -> {
                    tx = wPx * (-0.28f + progress * 1.56f) - halfObjPx
                    ty = hPx * (0.70f - progress * 0.52f) - halfObjPx
                    rotZ = -18f + sin(progress * PI).toFloat() * 5f
                    objScale = 0.85f + sin(progress * PI).toFloat() * 0.35f
                }
                MovingGiftKind.CASTLE_PALACE -> {
                    val riseT = (progress / 0.45f).coerceIn(0f, 1f)
                    val easedRise = 1f - (1f - riseT) * (1f - riseT) * (1f - riseT)
                    tx = wPx * 0.5f - halfObjPx
                    ty = hPx * (0.92f - easedRise * 0.48f) - halfObjPx + sin(progress * PI * 3.0).toFloat() * 10f
                    rotZ = 0f
                    objScale = 0.62f + easedRise * 0.58f
                }
                MovingGiftKind.HYPER_CAR -> {
                    tx = wPx * (-0.34f + progress * 1.68f) - halfObjPx
                    ty = hPx * 0.50f - halfObjPx + sin(progress * PI * 6.0).toFloat() * 4f
                    rotZ = -3f + sin(progress * PI * 2.0).toFloat() * 3f
                    objScale = 0.92f + sin(progress * PI).toFloat() * 0.28f
                }
                MovingGiftKind.LUXURY_YACHT -> {
                    tx = wPx * (-0.26f + progress * 1.52f) - halfObjPx
                    ty = hPx * 0.50f - halfObjPx + sin(progress * PI * 5.0).toFloat() * 18f
                    rotZ = sin(progress * PI * 5.0).toFloat() * 4f
                    objScale = 0.95f + sin(progress * PI).toFloat() * 0.22f
                }
                MovingGiftKind.GALAXY_ROCKET -> {
                    val launchT = ((progress - 0.12f) / 0.88f).coerceIn(0f, 1f)
                    val easedLaunch = launchT * launchT
                    val wobble = if (progress < 0.20f) sin(progress * 110f) * 8f else 0f
                    tx = wPx * 0.5f - halfObjPx + wobble
                    ty = hPx * (0.74f - easedLaunch * 1.08f) - halfObjPx
                    rotZ = if (progress < 0.20f) sin(progress * 90f) * 3.5f else 0f
                    objScale = 1.05f - easedLaunch * 0.18f
                }
                MovingGiftKind.NONE -> {
                    tx = wPx * 0.5f - halfObjPx
                    ty = hPx * 0.44f - halfObjPx
                    rotZ = 0f
                    objScale = 1f
                }
            }

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = tx
                        translationY = ty
                        rotationZ = rotZ
                        scaleX = objScale
                        scaleY = objScale
                    }
                    .size(objDp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(listOf(primary.copy(alpha = 0.52f), Color.Transparent)),
                            CircleShape
                        )
                )
                RealisticAnimatedGiftObject(
                    giftId = event.gift.id,
                    giftName = event.gift.name,
                    progress = progress,
                    primaryColor = primary,
                    secondaryColor = secondary,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Top cinematic title badge
        Surface(
            color = Color(0xCC0D0A22),
            shape = RoundedCornerShape(99.dp),
            border = BorderStroke(1.3.dp, Brush.horizontalGradient(listOf(ChampagneGold, secondary))),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 84.dp)
        ) {
            Text(
                text = titleBadge,
                color = ChampagneGold,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
            )
        }

        // Bottom sender/receiver banner card (keeps central stage wide open for the moving vehicle/structure!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 88.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (event.comboCount > 1) "${event.gift.name} x${event.comboCount}" else event.gift.name,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .background(Color(0xE00E1226), RoundedCornerShape(24.dp))
                    .border(1.2.dp, primary.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.25f))
                        .border(1.5.dp, primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (event.senderDpUri.isNotBlank()) {
                        AsyncImage(
                            model = event.senderDpUri,
                            contentDescription = event.senderName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = event.senderName.take(1).uppercase().ifBlank { "Z" },
                            color = ChampagneGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(event.senderName, color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("sent to ${event.recipientName}", color = Color.White.copy(alpha = 0.9f), fontSize = 11.5.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (event.charmAdded > 0L) {
                    Surface(
                        color = ElectricCyan.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "+${event.charmAdded} Charm",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (event.rebateCoins > 0L) {
                    Surface(
                        color = EmeraldPulse.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = if (event.isLuckyJackpot) "RARE RETURN +${event.rebateCoins}G" else "+${event.rebateCoins}G Back",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun absSin(x: Float): Float {
    val s = sin(x)
    return if (s < 0f) -s else s
}
