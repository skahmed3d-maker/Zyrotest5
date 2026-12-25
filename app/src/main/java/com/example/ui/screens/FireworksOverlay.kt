package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GiftAnimationEvent
import com.example.data.GiftAudioPlayer
import com.example.data.GiftSfxResolver
import com.example.data.GiftSoundPoolPlayer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class FireworkShell(
    val launchXFrac: Float,
    val burstXFrac: Float,
    val burstYFrac: Float,
    val startAt: Float,
    val launchDur: Float,
    val burstDur: Float,
    val radiusFrac: Float,
    val primaryColor: Color,
    val secondaryColor: Color,
    val tipColor: Color,
    val rayCount: Int,
    val phaseOffset: Float
)

/**
 * Full-screen explosive realistic fireworks celebration for the 2,000 Gold Fireworks gift.
 * Features multi-wave rising rockets, shockwave flash rings, chrysanthemum starbursts,
 * secondary crackling sparks, drifting golden willow embers, and a sleek sender ribbon.
 */
@Composable
fun FireworksFullScreenOverlay(
    event: GiftAnimationEvent,
    soundEnabled: Boolean,
    soundPoolPlayer: GiftSoundPoolPlayer? = null,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(event.id, event.comboCount) { Animatable(0f) }

    val shells = remember(event.id) {
        listOf(
            FireworkShell(0.50f, 0.50f, 0.28f, 0.00f, 0.14f, 0.34f, 0.34f, Color(0xFFFFD166), Color(0xFFFF6B35), Color.White, 38, 0.1f),
            FireworkShell(0.22f, 0.24f, 0.22f, 0.08f, 0.13f, 0.32f, 0.26f, Color(0xFFFF4D8D), Color(0xFFFDE047), Color(0xFFFFE4EC), 30, 0.7f),
            FireworkShell(0.78f, 0.76f, 0.24f, 0.13f, 0.13f, 0.32f, 0.27f, Color(0xFF38BDF8), Color(0xFFA855F7), Color.White, 32, 1.3f),
            FireworkShell(0.36f, 0.32f, 0.44f, 0.24f, 0.12f, 0.34f, 0.25f, Color(0xFF34D399), Color(0xFFFFD166), Color.White, 28, 2.0f),
            FireworkShell(0.68f, 0.70f, 0.42f, 0.29f, 0.12f, 0.34f, 0.26f, Color(0xFFC084FC), Color(0xFFFF75A0), Color(0xFFE0F2FE), 30, 2.5f),
            FireworkShell(0.50f, 0.48f, 0.19f, 0.38f, 0.13f, 0.36f, 0.36f, Color(0xFFFF3B30), Color(0xFFFFD166), Color.White, 42, 0.4f),
            FireworkShell(0.18f, 0.20f, 0.56f, 0.46f, 0.12f, 0.32f, 0.24f, Color(0xFFFACC15), Color(0xFF22D3EE), Color.White, 28, 1.8f),
            FireworkShell(0.84f, 0.80f, 0.54f, 0.51f, 0.12f, 0.32f, 0.25f, Color(0xFFF43F5E), Color(0xFFFFB7C5), Color(0xFFFFF3B0), 28, 2.9f),
            FireworkShell(0.50f, 0.52f, 0.36f, 0.56f, 0.12f, 0.38f, 0.40f, Color(0xFFFFE066), Color(0xFFFF9F1C), Color.White, 46, 0.9f),
            FireworkShell(0.30f, 0.28f, 0.30f, 0.63f, 0.10f, 0.30f, 0.28f, Color(0xFF00F0FF), Color(0xFFFDE047), Color.White, 32, 1.5f),
            FireworkShell(0.72f, 0.72f, 0.29f, 0.66f, 0.10f, 0.30f, 0.28f, Color(0xFFFF6B9D), Color(0xFFFFD166), Color.White, 32, 2.2f)
        )
    }

    val context = LocalContext.current
    val showMs = if (event.isComboStep) 4200L else 5800L
    DisposableEffect(event.id, soundEnabled, showMs) {
        if (!soundEnabled) return@DisposableEffect onDispose {}
        val token = GiftAudioPlayer.play(
            context = context,
            rawResId = R.raw.sfx_fireworks_burst,
            durationMs = showMs,
            shouldDuck = GiftSfxResolver.shouldDuckRoomMusic(event.gift),
            volume = 0.95f
        )
        onDispose {
            GiftAudioPlayer.stopIfToken(token)
        }
    }

    LaunchedEffect(event.id, event.comboCount) {
        progress.animateTo(1f, tween(showMs.toInt(), easing = LinearEasing))
        delay(80L)
        onFinished()
    }

    val p = progress.value
    val overallAlpha = when {
        p < 0.05f -> (p / 0.05f).coerceIn(0f, 1f)
        p > 0.86f -> ((1f - p) / 0.14f).coerceIn(0f, 1f)
        else -> 1f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overallAlpha)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0x88040615),
                        Color(0x5A0A0820),
                        Color(0x6E12051B)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val minDim = size.minDimension

            // Soft sky flash glow reacting to currently blooming shells
            var skyFlash = 0f
            shells.forEach { sh ->
                val bt = ((p - (sh.startAt + sh.launchDur)) / sh.burstDur)
                if (bt in 0f..0.28f) {
                    val f = (1f - bt / 0.28f)
                    skyFlash += f * f * 0.10f
                }
            }
            if (skyFlash > 0f) {
                drawRect(color = Color(0xFFFFF3C4).copy(alpha = skyFlash.coerceAtMost(0.28f)))
            }

            // Render every firework shell: rocket ascent -> explosive chrysanthemum -> willow glitter fall
            shells.forEach { sh ->
                val launchEnd = sh.startAt + sh.launchDur
                val bx = w * sh.burstXFrac
                val by = h * sh.burstYFrac
                val maxR = minDim * sh.radiusFrac

                if (p in sh.startAt..launchEnd) {
                    val lt = ((p - sh.startAt) / sh.launchDur).coerceIn(0f, 1f)
                    val eased = 1f - (1f - lt) * (1f - lt)
                    val lx = w * sh.launchXFrac + (bx - w * sh.launchXFrac) * eased
                    val ly = h * 0.98f + (by - h * 0.98f) * eased
                    val tx = w * sh.launchXFrac + (bx - w * sh.launchXFrac) * (eased - 0.18f).coerceAtLeast(0f)
                    val ty = h * 0.98f + (by - h * 0.98f) * (eased - 0.18f).coerceAtLeast(0f)

                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, sh.primaryColor.copy(alpha = 0.85f), Color.White),
                            start = Offset(tx, ty),
                            end = Offset(lx, ly)
                        ),
                        start = Offset(tx, ty),
                        end = Offset(lx, ly),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = Color.White, radius = 7f, center = Offset(lx, ly))
                    // Trailing golden rocket embers
                    for (e in 0 until 5) {
                        val ef = e * 0.04f
                        val ex = w * sh.launchXFrac + (bx - w * sh.launchXFrac) * (eased - ef).coerceAtLeast(0f) +
                            sin(e * 3.1f + p * 40f) * 8f
                        val ey = h * 0.98f + (by - h * 0.98f) * (eased - ef).coerceAtLeast(0f)
                        drawCircle(
                            color = sh.primaryColor.copy(alpha = 0.7f - e * 0.12f),
                            radius = 3.5f,
                            center = Offset(ex, ey)
                        )
                    }
                } else if (p >= launchEnd && p <= launchEnd + sh.burstDur) {
                    val bt = ((p - launchEnd) / sh.burstDur).coerceIn(0f, 1f)
                    val expand = 1f - (1f - bt) * (1f - bt) * (1f - bt)
                    val fade = ((1f - bt) * 1.15f).coerceIn(0f, 1f)
                    val gravityDrop = bt * bt * h * 0.14f

                    // Expanding glowing shockwave core
                    if (bt < 0.35f) {
                        val st = bt / 0.35f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = (1f - st) * 0.95f), sh.primaryColor.copy(alpha = (1f - st) * 0.45f), Color.Transparent),
                                center = Offset(bx, by),
                                radius = maxR * (0.28f + st * 0.45f)
                            ),
                            radius = maxR * (0.28f + st * 0.45f),
                            center = Offset(bx, by)
                        )
                        drawCircle(
                            color = sh.tipColor.copy(alpha = (1f - st) * 0.65f),
                            radius = maxR * (0.14f + st * 0.68f),
                            center = Offset(bx, by),
                            style = Stroke(width = (7f * (1f - st)).coerceAtLeast(1.5f))
                        )
                    }

                    // Primary chrysanthemum streaks + crackling glowing tips
                    for (r in 0 until sh.rayCount) {
                        val angle = (r.toDouble() / sh.rayCount.toDouble()) * 2.0 * PI + sh.phaseOffset
                        val lenMul = 0.78f + ((r * 37) % 10) * 0.032f
                        val dist = maxR * expand * lenMul
                        val tailDist = (dist * (0.58f + bt * 0.24f)).coerceAtLeast(0f)

                        val headX = bx + (cos(angle) * dist).toFloat()
                        val headY = by + (sin(angle) * dist).toFloat() + gravityDrop
                        val tailX = bx + (cos(angle) * tailDist).toFloat()
                        val tailY = by + (sin(angle) * tailDist).toFloat() + gravityDrop * 0.55f

                        val rayColor = if (r % 3 == 0) sh.secondaryColor else sh.primaryColor
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, rayColor.copy(alpha = fade * 0.95f), sh.tipColor.copy(alpha = fade)),
                                start = Offset(tailX, tailY),
                                end = Offset(headX, headY)
                            ),
                            start = Offset(tailX, tailY),
                            end = Offset(headX, headY),
                            strokeWidth = (5.2f * (1f - bt * 0.55f)).coerceAtLeast(1.6f),
                            cap = StrokeCap.Round
                        )
                        // Twinkling tip spark
                        val twinkle = if ((r + (bt * 24f).toInt()) % 3 == 0) 1.35f else 0.75f
                        drawCircle(
                            color = sh.tipColor.copy(alpha = (fade * twinkle).coerceIn(0f, 1f)),
                            radius = (4.8f * (1f - bt * 0.48f)).coerceAtLeast(1.2f),
                            center = Offset(headX, headY)
                        )
                        // Inner secondary spark ring
                        if (r % 2 == 0) {
                            val inDist = dist * 0.52f
                            val ix = bx + (cos(angle + 0.16) * inDist).toFloat()
                            val iy = by + (sin(angle + 0.16) * inDist).toFloat() + gravityDrop * 0.72f
                            drawCircle(
                                color = sh.secondaryColor.copy(alpha = (fade * 0.85f).coerceIn(0f, 1f)),
                                radius = (3.4f * (1f - bt * 0.4f)).coerceAtLeast(1f),
                                center = Offset(ix, iy)
                            )
                        }
                    }
                }
            }

            // Ambient drifting golden celebration embers across the full screen
            for (g in 0 until 36) {
                val gx = (w * ((g * 0.097f + sin(p * 3f + g) * 0.03f) % 1f)).coerceIn(0f, w)
                val gy = (h * (((g * 0.083f) + p * (0.45f + (g % 4) * 0.14f)) % 1.05f))
                val twinkle = 0.35f + 0.65f * ((sin(p * 18f + g * 1.9f) + 1f) * 0.5f)
                drawCircle(
                    color = (if (g % 2 == 0) Color(0xFFFFD166) else Color(0xFFFFFFFF)).copy(alpha = twinkle * 0.75f),
                    radius = 2f + (g % 3) * 1.8f,
                    center = Offset(gx, gy)
                )
            }
        }

        // Sleek floating Fireworks celebration ribbon at lower-center so sky bursts shine unobscured
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 104.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color(0xCC0D0A22),
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.3.dp, Brush.horizontalGradient(listOf(ChampagneGold, Color(0xFFFF4D8D), ElectricCyan)))
            ) {
                Text(
                    text = if (event.comboCount > 1) "GRAND FIREWORKS ×${event.comboCount}" else "GRAND FIREWORKS SHOW",
                    color = ChampagneGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.size(10.dp))
            Row(
                modifier = Modifier
                    .background(Color(0xD90E1226), RoundedCornerShape(24.dp))
                    .border(1.3.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                RealisticGiftVisual(
                    giftId = event.gift.id,
                    giftName = event.gift.name,
                    size = 44.dp,
                    selected = true,
                    accent = ChampagneGold
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "${event.senderName} → ${event.recipientName}",
                        color = ChampagneGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Text(
                        buildString {
                            append("2,000 G Fireworks")
                            if (event.charmAdded > 0L) append(" · +${event.charmAdded} Charm")
                            if (event.rebateCoins > 0L) append(" · +${event.rebateCoins}G")
                        },
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (event.senderDpUri.isNotBlank()) {
                    Spacer(Modifier.width(10.dp))
                    AsyncImage(
                        model = event.senderDpUri,
                        contentDescription = event.senderName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, EmeraldPulse, CircleShape)
                    )
                }
            }
        }
    }
}
