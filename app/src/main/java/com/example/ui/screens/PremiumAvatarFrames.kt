package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight GPU-friendly Canvas animated avatar frames designed for smooth 60fps
 * even on entry-level phones like Redmi 13C (single infinite transition, zero blur shaders).
 * All frames sit strictly OUTSIDE the DP radius so the face is NEVER covered.
 */
@Composable
fun PremiumFrameCanvas(
    style: FrameVisualStyle,
    avatarSize: Dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "zyroFrame")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 5200, easing = LinearEasing)),
        label = "spin"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1500), RepeatMode.Reverse),
        label = "pulse"
    )

    val outerSize = when (style) {
        FrameVisualStyle.FIRE_DRAGON,
        FrameVisualStyle.ROYAL_SQUARE_GOLD,
        FrameVisualStyle.CROWN_CARD,
        FrameVisualStyle.RANK_TOP_1,
        FrameVisualStyle.RANK_TOP_2,
        FrameVisualStyle.RANK_TOP_3,
        FrameVisualStyle.RUBY_PHOENIX,
        FrameVisualStyle.DIAMOND_TIARA -> avatarSize * 1.34f
        else -> avatarSize * 1.26f
    }

    // Use requiredSize so the frame draws cleanly BEYOND the DP bounds without expanding layout or shrinking the DP
    Canvas(modifier = modifier.requiredSize(outerSize)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = avatarSize.toPx() / 2f
        val ringR = r + 2.5.dp.toPx()
        val center = Offset(cx, cy)

        when (style) {
            FrameVisualStyle.FIRE_RING, FrameVisualStyle.FIRE_FLAME -> {
                // Spinning molten fire ring
                rotate(degrees = spin, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFFFF176),
                                Color(0xFFFF9800),
                                Color(0xFFDC2626),
                                Color(0xFF7F1D1D),
                                Color(0xFFFF5722),
                                Color(0xFFFFF176)
                            ),
                            center = center
                        ),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = 3.8.dp.toPx())
                    )
                    // 6 stylized flame wisps orbiting outward
                    for (i in 0 until 6) {
                        val a = i * (PI / 3.0)
                        val sx = cx + (cos(a) * (ringR + 1.dp.toPx())).toFloat()
                        val sy = cy + (sin(a) * (ringR + 1.dp.toPx())).toFloat()
                        val tipR = ringR + (5.5.dp.toPx() * pulse)
                        val tx = cx + (cos(a + 0.16) * tipR).toFloat()
                        val ty = cy + (sin(a + 0.16) * tipR).toFloat()
                        drawLine(
                            color = if (i % 2 == 0) Color(0xFFFFD54F) else Color(0xFFFF5722),
                            start = Offset(sx, sy),
                            end = Offset(tx, ty),
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            FrameVisualStyle.FIRE_DRAGON -> {
                // Blazing dragon rim + curling side flame horns/wings
                rotate(degrees = -spin * 0.5f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFFDC2626), Color(0xFFFDE047), Color(0xFF991B1B), Color(0xFFFF6D00), Color(0xFFDC2626)),
                            center = center
                        ),
                        radius = ringR + 1.dp.toPx(),
                        center = center,
                        style = Stroke(width = 3.6.dp.toPx())
                    )
                }
                // Twin blazing dragon crest wings (outside DP!)
                listOf(-1f, 1f).forEach { dir ->
                    val wing = Path().apply {
                        moveTo(cx + dir * (r + 2.dp.toPx()), cy - r * 0.15f)
                        quadraticTo(cx + dir * (r + 12.dp.toPx()), cy - r * 0.65f, cx + dir * (r + 9.dp.toPx()), cy - r * 1.05f)
                        quadraticTo(cx + dir * (r + 6.dp.toPx()), cy - r * 0.55f, cx + dir * (r + 4.dp.toPx()), cy - r * 0.35f)
                        quadraticTo(cx + dir * (r + 11.dp.toPx()), cy + r * 0.15f, cx + dir * (r + 8.dp.toPx()), cy + r * 0.58f)
                        quadraticTo(cx + dir * (r + 4.dp.toPx()), cy + r * 0.25f, cx + dir * (r + 2.dp.toPx()), cy + r * 0.18f)
                        close()
                    }
                    drawPath(
                        wing,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFFEF08A), Color(0xFFFF5722), Color(0xFF991B1B))
                        )
                    )
                }
                // Dragon horn crest on top
                val crest = Path().apply {
                    moveTo(cx - r * 0.38f, cy - r * 0.94f)
                    lineTo(cx, cy - r * 1.38f)
                    lineTo(cx + r * 0.38f, cy - r * 0.94f)
                    quadraticTo(cx, cy - r * 1.08f, cx - r * 0.38f, cy - r * 0.94f)
                    close()
                }
                drawPath(crest, brush = Brush.verticalGradient(listOf(Color(0xFFFEF9C3), Color(0xFFEF4444))))
            }

            FrameVisualStyle.ROYAL_SQUARE_GOLD, FrameVisualStyle.GOLDEN_PALACE -> {
                // Ornate CIRCULAR golden sovereign ring with jewels & crown crest (NEVER a square box!)
                rotate(degrees = spin * 0.28f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFFFEF08A), Color(0xFFD97706), Color(0xFFFEF9C3), Color(0xFFB45309), Color(0xFFFEF08A)),
                            center = center
                        ),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = 3.2.dp.toPx())
                    )
                }
                drawCircle(
                    color = Color(0xFFFFF8E1).copy(alpha = 0.65f * pulse),
                    radius = ringR + 2.8.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                // 4 compass ruby-gold gems outside the circle
                for (i in 0 until 4) {
                    val a = i * (PI / 2.0) + PI / 4.0
                    val gx = cx + (cos(a) * (ringR + 1.8.dp.toPx())).toFloat()
                    val gy = cy + (sin(a) * (ringR + 1.8.dp.toPx())).toFloat()
                    drawCircle(color = Color(0xFFFEF08A), radius = 2.6.dp.toPx(), center = Offset(gx, gy))
                    drawCircle(color = Color(0xFFE11D48), radius = 1.3.dp.toPx(), center = Offset(gx, gy))
                }
                // Mini royal finial crown sitting cleanly above top edge
                val topY = cy - ringR
                val finial = Path().apply {
                    moveTo(cx - r * 0.26f, topY)
                    lineTo(cx - r * 0.14f, topY - 6.dp.toPx())
                    lineTo(cx, topY - 2.5.dp.toPx())
                    lineTo(cx + r * 0.14f, topY - 6.dp.toPx())
                    lineTo(cx + r * 0.26f, topY)
                    close()
                }
                drawPath(finial, brush = Brush.verticalGradient(listOf(Color(0xFFFEF9C3), Color(0xFFF59E0B))))
            }

            FrameVisualStyle.BLUE_CRYSTAL, FrameVisualStyle.ELECTRIC_BLUE -> {
                // Shimmering sapphire crystal shards around outer ring
                rotate(degrees = spin * 0.35f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFFE0F2FE), Color(0xFF0EA5E9), Color(0xFF1D4ED8), Color(0xFF38BDF8), Color(0xFFE0F2FE)),
                            center = center
                        ),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = 2.8.dp.toPx())
                    )
                    for (i in 0 until 8) {
                        val a = i * (PI / 4.0)
                        val inner = ringR - 0.5.dp.toPx()
                        val outer = ringR + (if (i % 2 == 0) 6.5.dp.toPx() else 4.dp.toPx()) * pulse
                        val sideA = 0.14
                        val shard = Path().apply {
                            moveTo(cx + (cos(a - sideA) * inner).toFloat(), cy + (sin(a - sideA) * inner).toFloat())
                            lineTo(cx + (cos(a) * outer).toFloat(), cy + (sin(a) * outer).toFloat())
                            lineTo(cx + (cos(a + sideA) * inner).toFloat(), cy + (sin(a + sideA) * inner).toFloat())
                            close()
                        }
                        drawPath(shard, brush = Brush.linearGradient(listOf(Color.White, Color(0xFF38BDF8), Color(0xFF1D4ED8))))
                    }
                }
            }

            FrameVisualStyle.FLORAL_BLOSSOM -> {
                // Soft animated blooming floral petal wreath
                drawCircle(
                    color = Color(0xFFF9A8D4).copy(alpha = 0.85f),
                    radius = ringR,
                    center = center,
                    style = Stroke(width = 2.4.dp.toPx())
                )
                rotate(degrees = spin * 0.18f, pivot = center) {
                    val petalCount = 8
                    for (i in 0 until petalCount) {
                        val a = i * (2.0 * PI / petalCount)
                        val px = cx + (cos(a) * (ringR + 3.dp.toPx())).toFloat()
                        val py = cy + (sin(a) * (ringR + 3.dp.toPx())).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) Color(0xFFF472B6).copy(alpha = pulse) else Color(0xFFFCE7F3),
                            radius = 3.5.dp.toPx(),
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = Color(0xFFFDE047),
                            radius = 1.2.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }
            }

            FrameVisualStyle.PURPLE_NEON, FrameVisualStyle.PURPLE_PHOENIX -> {
                // Rotating electric purple-magenta neon double ring
                rotate(degrees = spin, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFFC084FC), Color(0xFFEC4899), Color(0xFF6D28D9), Color(0xFF38BDF8), Color(0xFFC084FC)),
                            center = center
                        ),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                rotate(degrees = -spin * 0.7f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFFEC4899).copy(alpha = 0.85f * pulse), Color.Transparent, Color(0xFFA855F7).copy(alpha = 0.85f * pulse), Color.Transparent),
                            center = center
                        ),
                        radius = ringR + 4.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }
            }

            FrameVisualStyle.GOLDEN_STARS, FrameVisualStyle.GOLDEN_WINGS -> {
                // Orbiting 4-point golden stars around satin gold ring
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(Color(0xFFFEF08A), Color(0xFFD97706), Color(0xFFFFF8E1), Color(0xFFB45309), Color(0xFFFEF08A)),
                        center = center
                    ),
                    radius = ringR,
                    center = center,
                    style = Stroke(width = 2.6.dp.toPx())
                )
                rotate(degrees = spin * 0.45f, pivot = center) {
                    for (i in 0 until 5) {
                        val a = i * (2.0 * PI / 5.0)
                        val sx = cx + (cos(a) * (ringR + 4.dp.toPx())).toFloat()
                        val sy = cy + (sin(a) * (ringR + 4.dp.toPx())).toFloat()
                        val sr = (if (i % 2 == 0) 4.6.dp.toPx() else 3.2.dp.toPx()) * pulse
                        val star = Path().apply {
                            moveTo(sx, sy - sr)
                            lineTo(sx + sr * 0.35f, sy - sr * 0.35f)
                            lineTo(sx + sr, sy)
                            lineTo(sx + sr * 0.35f, sy + sr * 0.35f)
                            lineTo(sx, sy + sr)
                            lineTo(sx - sr * 0.35f, sy + sr * 0.35f)
                            lineTo(sx - sr, sy)
                            lineTo(sx - sr * 0.35f, sy - sr * 0.35f)
                            close()
                        }
                        drawPath(star, color = if (i % 2 == 0) Color(0xFFFEF08A) else Color.White)
                    }
                }
            }

            FrameVisualStyle.CROWN_CARD -> {
                // Imperial crown + card bracket frame
                drawCircle(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706), Color(0xFF78350F))),
                    radius = ringR,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                // Ornate side card brackets
                listOf(-1f, 1f).forEach { dir ->
                    val bx = cx + dir * (ringR + 3.dp.toPx())
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFEF9C3), Color(0xFFDC2626), Color(0xFFFEF08A))),
                        topLeft = Offset(bx - 2.dp.toPx(), cy - r * 0.5f),
                        size = Size(4.dp.toPx(), r),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
                // Crown top crest
                val crown = Path().apply {
                    moveTo(cx - r * 0.42f, cy - r * 0.96f)
                    lineTo(cx - r * 0.52f, cy - r * 1.32f)
                    lineTo(cx - r * 0.2f, cy - r * 1.12f)
                    lineTo(cx, cy - r * 1.44f)
                    lineTo(cx + r * 0.2f, cy - r * 1.12f)
                    lineTo(cx + r * 0.52f, cy - r * 1.32f)
                    lineTo(cx + r * 0.42f, cy - r * 0.96f)
                    close()
                }
                drawPath(crown, brush = Brush.verticalGradient(listOf(Color(0xFFFEF9C3), Color(0xFFF59E0B))))
                drawCircle(color = Color(0xFFEF4444).copy(alpha = pulse), radius = 2.4.dp.toPx(), center = Offset(cx, cy - r * 1.15f))
            }

            FrameVisualStyle.RANK_TOP_1, FrameVisualStyle.RANK_TOP_2, FrameVisualStyle.RANK_TOP_3 -> {
                val (c1, c2, gem) = when (style) {
                    FrameVisualStyle.RANK_TOP_1 -> Triple(Color(0xFFFEF9C3), Color(0xFFD97706), Color(0xFFEF4444))
                    FrameVisualStyle.RANK_TOP_2 -> Triple(Color(0xFFF8FAFC), Color(0xFF64748B), Color(0xFF38BDF8))
                    else -> Triple(Color(0xFFFED7AA), Color(0xFFB45309), Color(0xFFF97316))
                }
                rotate(degrees = spin * 0.3f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(c1, c2, Color.White, c2, c1), center = center),
                        radius = ringR + 1.dp.toPx(),
                        center = center,
                        style = Stroke(width = 3.6.dp.toPx())
                    )
                }
                // Royal ribbon wings bottom
                val ribbon = Path().apply {
                    moveTo(cx - r * 0.85f, cy + r * 0.7f)
                    quadraticTo(cx, cy + r * 1.32f, cx + r * 0.85f, cy + r * 0.7f)
                    quadraticTo(cx, cy + r * 1.02f, cx - r * 0.85f, cy + r * 0.7f)
                    close()
                }
                drawPath(ribbon, brush = Brush.horizontalGradient(listOf(c2, c1, c2)))
                // Top crown jewel
                val crown = Path().apply {
                    moveTo(cx - r * 0.36f, cy - r * 0.96f)
                    lineTo(cx - r * 0.2f, cy - r * 1.34f)
                    lineTo(cx, cy - r * 1.15f)
                    lineTo(cx + r * 0.2f, cy - r * 1.34f)
                    lineTo(cx + r * 0.36f, cy - r * 0.96f)
                    close()
                }
                drawPath(crown, brush = Brush.verticalGradient(listOf(c1, c2)))
                drawCircle(color = gem.copy(alpha = pulse), radius = 2.6.dp.toPx(), center = Offset(cx, cy - r * 1.1f))
            }

            FrameVisualStyle.NEON_LOTUS -> {
                rotate(degrees = spin * 0.3f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(Color(0xFF22D3EE), Color(0xFFF472B6), Color(0xFF67E8F9), Color(0xFFE879F9), Color(0xFF22D3EE)), center = center),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = 2.8.dp.toPx())
                    )
                    for (i in 0 until 8) {
                        val a = i * (2.0 * PI / 8.0)
                        val px = cx + (cos(a) * (ringR + 3.dp.toPx())).toFloat()
                        val py = cy + (sin(a) * (ringR + 3.dp.toPx())).toFloat()
                        drawCircle(color = if (i % 2 == 0) Color(0xFF67E8F9).copy(alpha = pulse) else Color(0xFFF472B6), radius = 2.8.dp.toPx(), center = Offset(px, py))
                    }
                }
            }

            FrameVisualStyle.EMERALD_EMPEROR -> {
                rotate(degrees = -spin * 0.25f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(Color(0xFF10B981), Color(0xFFFEF08A), Color(0xFF047857), Color(0xFF6EE7B7), Color(0xFF10B981)), center = center),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = 3.2.dp.toPx())
                    )
                }
                for (i in 0 until 6) {
                    val a = i * (PI / 3.0)
                    val gx = cx + (cos(a) * (ringR + 2.dp.toPx())).toFloat()
                    val gy = cy + (sin(a) * (ringR + 2.dp.toPx())).toFloat()
                    drawCircle(color = Color(0xFFFEF08A), radius = 2.2.dp.toPx(), center = Offset(gx, gy))
                    drawCircle(color = Color(0xFF10B981), radius = 1.2.dp.toPx(), center = Offset(gx, gy))
                }
            }

            FrameVisualStyle.STARLIGHT_HALO -> {
                drawCircle(
                    brush = Brush.sweepGradient(listOf(Color(0xFFE0F2FE), Color(0xFFFEF08A), Color.White, Color(0xFFBAE6FD), Color(0xFFE0F2FE)), center = center),
                    radius = ringR,
                    center = center,
                    style = Stroke(width = 2.2.dp.toPx())
                )
                rotate(degrees = spin * 0.5f, pivot = center) {
                    for (i in 0 until 6) {
                        val a = i * (PI / 3.0)
                        val sx = cx + (cos(a) * (ringR + 3.dp.toPx())).toFloat()
                        val sy = cy + (sin(a) * (ringR + 3.dp.toPx())).toFloat()
                        drawCircle(color = Color.White.copy(alpha = if (i % 2 == 0) pulse else 0.7f), radius = if (i % 2 == 0) 2.2.dp.toPx() else 1.4.dp.toPx(), center = Offset(sx, sy))
                    }
                }
            }

            FrameVisualStyle.RUBY_PHOENIX -> {
                rotate(degrees = spin * 0.45f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(Color(0xFFEF4444), Color(0xFFFDE047), Color(0xFF9F1239), Color(0xFFFB7185), Color(0xFFEF4444)), center = center),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = 3.2.dp.toPx())
                    )
                }
                listOf(-1f, 1f).forEach { dir ->
                    val wing = Path().apply {
                        moveTo(cx + dir * (r + 2.dp.toPx()), cy - r * 0.1f)
                        quadraticTo(cx + dir * (r + 8.dp.toPx()), cy - r * 0.55f, cx + dir * (r + 5.dp.toPx()), cy - r * 0.85f)
                        quadraticTo(cx + dir * (r + 3.dp.toPx()), cy - r * 0.4f, cx + dir * (r + 2.dp.toPx()), cy + r * 0.2f)
                        close()
                    }
                    drawPath(wing, brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFEF4444))))
                }
            }

            FrameVisualStyle.GALAXY_SWIRL -> {
                rotate(degrees = spin * 0.65f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(Color(0xFF6366F1), Color(0xFFA855F7), Color(0xFF38BDF8), Color(0xFFEC4899), Color(0xFF6366F1)), center = center),
                        radius = ringR,
                        center = center,
                        style = Stroke(width = 2.8.dp.toPx())
                    )
                }
                rotate(degrees = -spin * 0.9f, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(Color.White.copy(alpha = 0.85f * pulse), Color.Transparent, Color(0xFF818CF8).copy(alpha = 0.8f), Color.Transparent), center = center),
                        radius = ringR + 2.6.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }

            FrameVisualStyle.DIAMOND_TIARA -> {
                drawCircle(
                    brush = Brush.sweepGradient(listOf(Color.White, Color(0xFF7DD3FC), Color(0xFFFEF08A), Color(0xFFE0F2FE), Color.White), center = center),
                    radius = ringR,
                    center = center,
                    style = Stroke(width = 2.6.dp.toPx())
                )
                val topY = cy - ringR
                val tiara = Path().apply {
                    moveTo(cx - r * 0.36f, topY + 1.dp.toPx())
                    lineTo(cx - r * 0.26f, topY - 6.dp.toPx())
                    lineTo(cx - r * 0.1f, topY - 2.dp.toPx())
                    lineTo(cx, topY - 9.dp.toPx())
                    lineTo(cx + r * 0.1f, topY - 2.dp.toPx())
                    lineTo(cx + r * 0.26f, topY - 6.dp.toPx())
                    lineTo(cx + r * 0.36f, topY + 1.dp.toPx())
                    close()
                }
                drawPath(tiara, brush = Brush.verticalGradient(listOf(Color.White, Color(0xFF38BDF8))))
                drawCircle(color = Color(0xFFFEF08A).copy(alpha = pulse), radius = 2.dp.toPx(), center = Offset(cx, topY - 4.dp.toPx()))
            }

            else -> Unit
        }
    }
}

/**
 * Renders live Seat Effects (shop `seat_*` items and exclusive permanent Owner Royal Throne
 * `seat_zyro_owner_royal`) strictly behind and beneath the seated avatar DP.
 */
@Composable
fun SeatEffectAuraCanvas(
    seatId: String,
    avatarSize: Dp,
    modifier: Modifier = Modifier
) {
    if (seatId.isBlank()) return
    if (seatId == com.example.data.ZyroDomainRules.ZYRO_OWNER_SEAT_ID) {
        val transition = rememberInfiniteTransition(label = "ownerSeatAnim")
        val pulse by transition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
            label = "ownerSeatPulse"
        )
        val orbit by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "ownerSeatOrbit"
        )
        val w = avatarSize * 1.62f
        val h = avatarSize * 1.54f
        Canvas(modifier = modifier.requiredSize(width = w, height = h)) {
            val cx = size.width / 2f
            val cy = size.height * 0.56f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color(0xFFFEF08A).copy(alpha = 0.45f * pulse),
                        Color(0xFFDC2626).copy(alpha = 0.25f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.52f
                ),
                center = Offset(cx, cy)
            )
            // Wide royal pedestal arc under the seat
            val pedTop = size.height * 0.74f
            val pedBot = size.height * 0.96f
            val pedW = size.width * 0.46f
            val ped = Path().apply {
                moveTo(cx - pedW * 0.85f, pedTop)
                lineTo(cx + pedW * 0.85f, pedTop)
                lineTo(cx + pedW, pedBot)
                lineTo(cx - pedW, pedBot)
                close()
            }
            drawPath(ped, brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706), Color(0xFF78350F))))
            drawPath(ped, color = Color(0xFF7F1D1D), style = Stroke(width = 1.6.dp.toPx()))
            // 2 orbiting jewel sparkles under pedestal
            val rad = orbit * (PI / 180.0)
            listOf(0.0, PI).forEach { off ->
                val ox = cx + (cos(rad + off) * pedW * 0.9f).toFloat()
                val oy = pedTop + 4.dp.toPx() + (sin(rad + off) * 3.dp.toPx()).toFloat()
                drawCircle(color = Color.White, radius = 2.4.dp.toPx(), center = Offset(ox, oy))
            }
        }
        VipRoyalChairCanvas(
            avatarSize = avatarSize,
            isOwnerVip = true,
            modifier = modifier
        )
        return
    }
    val (c1, c2) = when (seatId) {
        "seat_emerald_lotus" -> Color(0xFF10B981) to Color(0xFF6EE7B7)
        "seat_neon_pulse" -> Color(0xFF06B6D4) to Color(0xFF38BDF8)
        "seat_golden_aura" -> Color(0xFFF59E0B) to Color(0xFFFEF08A)
        "seat_crimson_flame" -> Color(0xFFDC2626) to Color(0xFFFB923C)
        "seat_galaxy_throne" -> Color(0xFF7C3AED) to Color(0xFF38BDF8)
        "seat_sakura_cushion" -> Color(0xFFEC4899) to Color(0xFFFBCFE8)
        else -> return
    }
    val transition = rememberInfiniteTransition(label = "seatAuraAnim")
    val pulse by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "seatAuraPulse"
    )
    val w = avatarSize * 1.44f
    val h = avatarSize * 1.32f
    Canvas(modifier = modifier.requiredSize(width = w, height = h)) {
        val cx = size.width / 2f
        val baseY = size.height * 0.78f
        drawOval(
            brush = Brush.radialGradient(
                listOf(c2.copy(alpha = 0.55f * pulse), c1.copy(alpha = 0.25f * pulse), Color.Transparent),
                center = Offset(cx, baseY),
                radius = size.width * 0.48f
            ),
            topLeft = Offset(cx - size.width * 0.46f, baseY - size.height * 0.16f),
            size = Size(size.width * 0.92f, size.height * 0.32f)
        )
        drawOval(
            color = c2.copy(alpha = 0.85f * pulse),
            topLeft = Offset(cx - size.width * 0.40f, baseY - size.height * 0.12f),
            size = Size(size.width * 0.80f, size.height * 0.24f),
            style = Stroke(width = 2.dp.toPx())
        )
        drawOval(
            color = c1.copy(alpha = 0.7f),
            topLeft = Offset(cx - size.width * 0.32f, baseY - size.height * 0.09f),
            size = Size(size.width * 0.64f, size.height * 0.18f),
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

/**
 * Original Royal VIP Throne Chair drawn strictly BEHIND and BELOW the DP.
 * Uses requiredSize so it never pushes neighboring seats, shrinks the DP, or covers the user's face/name.
 */
@Composable
fun VipRoyalChairCanvas(
    avatarSize: Dp,
    isOwnerVip: Boolean = false,
    modifier: Modifier = Modifier
) {
    val w = avatarSize * 1.44f
    val h = avatarSize * 1.38f
    val primaryVelvet = if (isOwnerVip) Color(0xFF7F1D1D) else Color(0xFF4C1D95)
    val darkVelvet = if (isOwnerVip) Color(0xFF3B0707) else Color(0xFF210A47)
    val brightGold = Color(0xFFFEF08A)
    val midGold = Color(0xFFD97706)
    val deepGold = Color(0xFF78350F)

    Canvas(modifier = modifier.requiredSize(width = w, height = h)) {
        val cx = size.width / 2f
        val topY = size.height * 0.04f
        val botY = size.height * 0.96f
        val backHalfW = size.width * 0.42f
        val armOuterW = size.width * 0.49f

        // 1) Carved golden throne pedestal base below seat
        val basePath = Path().apply {
            moveTo(cx - backHalfW * 0.85f, size.height * 0.80f)
            lineTo(cx + backHalfW * 0.85f, size.height * 0.80f)
            lineTo(cx + backHalfW * 0.96f, botY)
            lineTo(cx - backHalfW * 0.96f, botY)
            close()
        }
        drawPath(
            basePath,
            brush = Brush.verticalGradient(listOf(midGold, deepGold))
        )
        drawPath(
            basePath,
            color = brightGold.copy(alpha = 0.7f),
            style = Stroke(width = 1.4.dp.toPx())
        )

        // 2) Ornate arched velvet throne backrest
        val backPath = Path().apply {
            moveTo(cx - backHalfW, size.height * 0.78f)
            lineTo(cx - backHalfW, size.height * 0.30f)
            quadraticTo(cx - backHalfW * 0.92f, topY + size.height * 0.08f, cx, topY)
            quadraticTo(cx + backHalfW * 0.92f, topY + size.height * 0.08f, cx + backHalfW, size.height * 0.30f)
            lineTo(cx + backHalfW, size.height * 0.78f)
            close()
        }
        drawPath(
            backPath,
            brush = Brush.verticalGradient(listOf(primaryVelvet, darkVelvet))
        )
        drawPath(
            backPath,
            brush = Brush.linearGradient(listOf(brightGold, midGold, brightGold)),
            style = Stroke(width = 2.4.dp.toPx())
        )

        // 3) Side gilded armrests peeking cleanly left & right of DP
        listOf(-1f, 1f).forEach { dir ->
            val armX = if (dir < 0f) cx - armOuterW else cx + backHalfW * 0.66f
            val armW = armOuterW - backHalfW * 0.66f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(brightGold, midGold, deepGold)),
                topLeft = Offset(armX, size.height * 0.56f),
                size = Size(armW, size.height * 0.28f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            // Golden finial knob on top of each armrest
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, brightGold, midGold)),
                radius = 3.2.dp.toPx(),
                center = Offset(cx + dir * (armOuterW - armW * 0.45f), size.height * 0.55f)
            )
        }

        // 4) Plush cushion edge peeking underneath the DP circle
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(darkVelvet, primaryVelvet, darkVelvet)),
            topLeft = Offset(cx - backHalfW * 0.92f, size.height * 0.73f),
            size = Size(backHalfW * 1.84f, size.height * 0.14f),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )
        drawRoundRect(
            color = brightGold.copy(alpha = 0.85f),
            topLeft = Offset(cx - backHalfW * 0.92f, size.height * 0.73f),
            size = Size(backHalfW * 1.84f, size.height * 0.14f),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            style = Stroke(width = 1.4.dp.toPx())
        )

        // Small center ruby gem on pedestal front
        drawCircle(
            color = if (isOwnerVip) Color(0xFFEF4444) else Color(0xFF38BDF8),
            radius = 2.6.dp.toPx(),
            center = Offset(cx, size.height * 0.89f)
        )
    }
}
