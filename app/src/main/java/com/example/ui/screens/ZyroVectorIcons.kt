package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class RoomLevelColors(
    val highlight: Color,
    val primary: Color,
    val deep: Color,
    val border: Color
)

/**
 * Canonical room level color scheme:
 * Lv1 = Black, Lv2 = Green, Lv3 = Blue, Lv4 = Blue, Lv5 = Red.
 */
fun roomLevelPalette(level: Int): RoomLevelColors = when (level.coerceIn(1, 10)) {
    1 -> RoomLevelColors(
        highlight = Color(0xFF3A3F4B),
        primary = Color(0xFF14161D),
        deep = Color(0xFF050608),
        border = Color(0xFF9CA3AF)
    )
    2 -> RoomLevelColors(
        highlight = Color(0xFF4ADE80),
        primary = Color(0xFF16A34A),
        deep = Color(0xFF14532D),
        border = Color(0xFFBBF7D0)
    )
    3 -> RoomLevelColors(
        highlight = Color(0xFF60A5FA),
        primary = Color(0xFF2563EB),
        deep = Color(0xFF1E3A8A),
        border = Color(0xFFBFDBFE)
    )
    4 -> RoomLevelColors(
        highlight = Color(0xFF38BDF8),
        primary = Color(0xFF0284C7),
        deep = Color(0xFF1E40AF),
        border = Color(0xFFBAE6FD)
    )
    5 -> RoomLevelColors(
        highlight = Color(0xFFF87171),
        primary = Color(0xFFDC2626),
        deep = Color(0xFF7F1D1D),
        border = Color(0xFFFECACA)
    )
    6 -> RoomLevelColors(
        highlight = Color(0xFFE879F9),
        primary = Color(0xFFC026D3),
        deep = Color(0xFF701A75),
        border = Color(0xFFF5D0FE)
    )
    7 -> RoomLevelColors(
        highlight = Color(0xFFFDBA74),
        primary = Color(0xFFF97316),
        deep = Color(0xFFC2410C),
        border = Color(0xFFFED7AA)
    )
    8 -> RoomLevelColors(
        highlight = Color(0xFFFCA5A5),
        primary = Color(0xFFB91C1C),
        deep = Color(0xFF450A0A),
        border = Color(0xFFFECACA)
    )
    9 -> RoomLevelColors(
        highlight = Color(0xFFC084FC),
        primary = Color(0xFF7E22CE),
        deep = Color(0xFF3B0764),
        border = Color(0xFFE9D5FF)
    )
    else -> RoomLevelColors(
        highlight = Color(0xFFFDE047),
        primary = Color(0xFFD97706),
        deep = Color(0xFF78350F),
        border = Color(0xFFFEF08A)
    )
}

/**
 * Compact 3D metallic badge displaying a room's level next to its name.
 * Lv1 black, Lv2 green, Lv3 blue, Lv4 blue, Lv5 red.
 */
@Composable
fun RoomLevelBadge(
    level: Int,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 9.5.sp,
    onClick: (() -> Unit)? = null
) {
    val safeLevel = level.coerceIn(1, 10)
    val palette = remember(safeLevel) { roomLevelPalette(safeLevel) }
    val shape = RoundedCornerShape(7.dp)

    Box(
        modifier = modifier
            .shadow(elevation = 3.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(palette.highlight, palette.primary, palette.deep)
                )
            )
            .border(width = 1.dp, color = palette.border.copy(alpha = 0.85f), shape = shape)
            .let { base -> if (onClick != null) base.clickable { onClick() } else base }
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(8.dp)) {
                val w = size.width
                val h = size.height
                val gem = Path().apply {
                    moveTo(w / 2f, 0f)
                    lineTo(w, h / 2f)
                    lineTo(w / 2f, h)
                    lineTo(0f, h / 2f)
                    close()
                }
                drawPath(gem, brush = Brush.linearGradient(listOf(Color.White, palette.border)))
            }
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "Lv$safeLevel",
                color = Color.White,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                lineHeight = fontSize
            )
        }
    }
}

/**
 * Original 3D-styled storefront vector icon (awning, glowing windows, arched door, gold trim).
 */
@Composable
fun ShopStorefrontIcon3D(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Ambient shadow base
        drawOval(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.1f, h * 0.86f),
            size = Size(w * 0.8f, h * 0.11f)
        )

        // Storefront building body
        val bodyTop = h * 0.42f
        val bodyBottom = h * 0.88f
        val bodyLeft = w * 0.13f
        val bodyRight = w * 0.87f
        val bodyWidth = bodyRight - bodyLeft
        val bodyHeight = bodyBottom - bodyTop

        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF473770), Color(0xFF281E46), Color(0xFF1A1331))
            ),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Side depth rim / gold base plinth
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFD97706), Color(0xFFFDE047), Color(0xFFB45309))
            ),
            topLeft = Offset(w * 0.09f, h * 0.84f),
            size = Size(w * 0.82f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Left display window (warm lit interior)
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFFF3C4), Color(0xFFF59E0B), Color(0xFF7C2D12))
            ),
            topLeft = Offset(w * 0.2f, h * 0.54f),
            size = Size(w * 0.23f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFFFDE68A),
            topLeft = Offset(w * 0.2f, h * 0.54f),
            size = Size(w * 0.23f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(width = (w * 0.024f).coerceAtLeast(1f))
        )
        // Diagonal glass sheen on left window
        drawLine(
            color = Color.White.copy(alpha = 0.7f),
            start = Offset(w * 0.23f, h * 0.57f),
            end = Offset(w * 0.3f, h * 0.72f),
            strokeWidth = (w * 0.025f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )

        // Right arched boutique door
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFF1E1B4B))
            ),
            topLeft = Offset(w * 0.52f, h * 0.52f),
            size = Size(w * 0.27f, h * 0.32f),
            cornerRadius = CornerRadius(w * 0.1f, w * 0.1f)
        )
        drawRoundRect(
            color = Color(0xFFFACC15),
            topLeft = Offset(w * 0.52f, h * 0.52f),
            size = Size(w * 0.27f, h * 0.32f),
            cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
            style = Stroke(width = (w * 0.028f).coerceAtLeast(1.2f))
        )
        // Door knob
        drawCircle(
            color = Color(0xFFFDE047),
            radius = (w * 0.028f).coerceAtLeast(1.2f),
            center = Offset(w * 0.59f, h * 0.69f)
        )

        // Roof cornice
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFEF08A), Color(0xFFD97706))
            ),
            topLeft = Offset(w * 0.14f, h * 0.16f),
            size = Size(w * 0.72f, h * 0.11f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )

        // 3D striped awning (5 alternating red & cream panels + scalloped bottom)
        val awningTop = h * 0.25f
        val awningBottom = h * 0.44f
        val stripeCount = 5
        for (i in 0 until stripeCount) {
            val t0 = i.toFloat() / stripeCount
            val t1 = (i + 1).toFloat() / stripeCount
            val topX0 = w * (0.15f + 0.7f * t0)
            val topX1 = w * (0.15f + 0.7f * t1)
            val botX0 = w * (0.06f + 0.88f * t0)
            val botX1 = w * (0.06f + 0.88f * t1)
            val isRed = i % 2 == 0
            val panel = Path().apply {
                moveTo(topX0, awningTop)
                lineTo(topX1, awningTop)
                lineTo(botX1, awningBottom)
                lineTo(botX0, awningBottom)
                close()
            }
            drawPath(
                path = panel,
                brush = Brush.verticalGradient(
                    if (isRed) listOf(Color(0xFFF87171), Color(0xFFDC2626), Color(0xFF991B1B))
                    else listOf(Color(0xFFFFFFFF), Color(0xFFFEF3C7), Color(0xFFFDE68A))
                )
            )
            // Scalloped front lip
            val scallopRadius = (botX1 - botX0) * 0.5f
            drawCircle(
                color = if (isRed) Color(0xFFB91C1C) else Color(0xFFFCD34D),
                radius = scallopRadius,
                center = Offset((botX0 + botX1) * 0.5f, awningBottom)
            )
        }

        // Top gloss bar on roof sign
        drawRoundRect(
            color = Color.White.copy(alpha = 0.5f),
            topLeft = Offset(w * 0.2f, h * 0.18f),
            size = Size(w * 0.6f, h * 0.03f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
    }
}

/**
 * Original 3D gold Events badge icon (replaces star emoji).
 */
@Composable
fun EventsBadgeIcon3D(
    size: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Soft halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFDE047).copy(alpha = 0.4f), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.5f
            ),
            radius = w * 0.5f,
            center = Offset(cx, cy)
        )

        // Beveled 3D outer star
        val outerStar = Path().apply {
            val outerR = w * 0.44f
            val innerR = w * 0.2f
            for (i in 0 until 10) {
                val angle = Math.toRadians(-90.0 + i * 36.0)
                val r = if (i % 2 == 0) outerR else innerR
                val x = cx + (Math.cos(angle) * r).toFloat()
                val y = cy + (Math.sin(angle) * r).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = outerStar,
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFEF9C3), Color(0xFFFACC15), Color(0xFFB45309))
            )
        )
        drawPath(
            path = outerStar,
            color = Color.White.copy(alpha = 0.78f),
            style = Stroke(width = (w * 0.04f).coerceAtLeast(1f))
        )

        // Inner glossy facet
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.85f), Color.Transparent),
                center = Offset(cx - w * 0.07f, cy - h * 0.1f),
                radius = w * 0.22f
            ),
            radius = w * 0.22f,
            center = Offset(cx - w * 0.07f, cy - h * 0.1f)
        )
    }
}

/**
 * Rich 3D royal golden crown & velvet cushion icon for Ranking orb (matches Shop 3D quality).
 */
@Composable
fun RankingCrownIcon3D(
    size: Dp = 34.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Ambient shadow base
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(w * 0.12f, h * 0.84f),
            size = Size(w * 0.76f, h * 0.12f)
        )

        // Crimson royal velvet cushion dome inside the crown
        val velvetDome = Path().apply {
            moveTo(w * 0.18f, h * 0.68f)
            cubicTo(w * 0.22f, h * 0.34f, w * 0.78f, h * 0.34f, w * 0.82f, h * 0.68f)
            close()
        }
        drawPath(
            path = velvetDome,
            brush = Brush.verticalGradient(
                listOf(Color(0xFFF43F5E), Color(0xFF9F1239), Color(0xFF4C0519))
            )
        )

        // Back crown dark-gold rim for 3D depth
        val backRim = Path().apply {
            moveTo(w * 0.16f, h * 0.68f)
            lineTo(w * 0.26f, h * 0.38f)
            lineTo(w * 0.50f, h * 0.48f)
            lineTo(w * 0.74f, h * 0.38f)
            lineTo(w * 0.84f, h * 0.68f)
            close()
        }
        drawPath(
            path = backRim,
            brush = Brush.verticalGradient(listOf(Color(0xFF92400E), Color(0xFF451A03)))
        )

        // Front sculpted golden crown body
        val crown = Path().apply {
            moveTo(w * 0.14f, h * 0.72f)
            lineTo(w * 0.08f, h * 0.29f)
            lineTo(w * 0.31f, h * 0.49f)
            lineTo(w * 0.50f, h * 0.17f)
            lineTo(w * 0.69f, h * 0.49f)
            lineTo(w * 0.92f, h * 0.29f)
            lineTo(w * 0.86f, h * 0.72f)
            close()
        }
        drawPath(
            path = crown,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFEF9C3), Color(0xFFFACC15), Color(0xFFD97706), Color(0xFF92400E)),
                start = Offset(w * 0.12f, h * 0.18f),
                end = Offset(w * 0.88f, h * 0.76f)
            )
        )
        drawPath(
            path = crown,
            color = Color(0xFFFFFBEB).copy(alpha = 0.85f),
            style = Stroke(width = (w * 0.032f).coerceAtLeast(1.1f))
        )

        // Pearl / gold orbs on the 3 crown tips
        val tips = listOf(
            Offset(w * 0.09f, h * 0.27f) to w * 0.068f,
            Offset(w * 0.50f, h * 0.15f) to w * 0.082f,
            Offset(w * 0.91f, h * 0.27f) to w * 0.068f
        )
        tips.forEach { (center, r) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFFDE047), Color(0xFFB45309)),
                    center = Offset(center.x - r * 0.3f, center.y - r * 0.3f),
                    radius = r * 1.4f
                ),
                radius = r,
                center = center
            )
        }

        // Beveled 3D base plinth band
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF92400E), Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFF92400E))
            ),
            topLeft = Offset(w * 0.12f, h * 0.70f),
            size = Size(w * 0.76f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
        )
        drawRoundRect(
            color = Color(0xFFFFFBEB).copy(alpha = 0.65f),
            topLeft = Offset(w * 0.12f, h * 0.70f),
            size = Size(w * 0.76f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.055f, w * 0.055f),
            style = Stroke(width = (w * 0.022f).coerceAtLeast(1f))
        )

        // Faceted center ruby + side sapphire & emerald gems on band
        val gemSpecs = listOf(
            Triple(Offset(w * 0.50f, h * 0.77f), w * 0.058f, Color(0xFFE11D48)),
            Triple(Offset(w * 0.29f, h * 0.77f), w * 0.042f, Color(0xFF0EA5E9)),
            Triple(Offset(w * 0.71f, h * 0.77f), w * 0.042f, Color(0xFF10B981))
        )
        gemSpecs.forEach { (center, r, col) ->
            drawCircle(color = Color(0xFFFFFBEB), radius = r * 1.18f, center = center)
            drawCircle(color = col, radius = r, center = center)
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = r * 0.36f,
                center = Offset(center.x - r * 0.28f, center.y - r * 0.28f)
            )
        }

        // Upper centerpiece emerald diamond
        val centerGem = Path().apply {
            moveTo(w * 0.50f, h * 0.43f)
            lineTo(w * 0.59f, h * 0.55f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.41f, h * 0.55f)
            close()
        }
        drawPath(
            path = centerGem,
            brush = Brush.verticalGradient(listOf(Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFF1E3A8A)))
        )
        drawPath(
            path = centerGem,
            color = Color.White.copy(alpha = 0.88f),
            style = Stroke(width = (w * 0.025f).coerceAtLeast(1f))
        )

        // Floating sparkle star top-left
        drawLine(
            color = Color.White.copy(alpha = 0.9f),
            start = Offset(w * 0.25f, h * 0.14f),
            end = Offset(w * 0.25f, h * 0.24f),
            strokeWidth = (w * 0.028f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White.copy(alpha = 0.9f),
            start = Offset(w * 0.20f, h * 0.19f),
            end = Offset(w * 0.30f, h * 0.19f),
            strokeWidth = (w * 0.028f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Rich 3D beveled sapphire clipboard + glowing checkmark badge for Tasks orb (matches Shop 3D quality).
 */
@Composable
fun TasksBoardIcon3D(
    size: Dp = 34.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Ambient shadow base
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(w * 0.12f, h * 0.85f),
            size = Size(w * 0.76f, h * 0.12f)
        )

        // 3D extruded board side/back thickness
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(w * 0.15f, h * 0.21f),
            size = Size(w * 0.68f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Main glossy sapphire board body
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF60A5FA), Color(0xFF2563EB), Color(0xFF1E3A8A)),
                start = Offset(w * 0.14f, h * 0.18f),
                end = Offset(w * 0.82f, h * 0.88f)
            ),
            topLeft = Offset(w * 0.14f, h * 0.18f),
            size = Size(w * 0.68f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        drawRoundRect(
            color = Color(0xFFBFDBFE).copy(alpha = 0.78f),
            topLeft = Offset(w * 0.14f, h * 0.18f),
            size = Size(w * 0.68f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = Stroke(width = (w * 0.028f).coerceAtLeast(1f))
        )

        // Layered cream paper sheet with subtle fold shadow
        drawRoundRect(
            color = Color(0xFF1E40AF).copy(alpha = 0.45f),
            topLeft = Offset(w * 0.24f, h * 0.30f),
            size = Size(w * 0.50f, h * 0.51f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF0F9FF), Color(0xFFDBEAFE))),
            topLeft = Offset(w * 0.22f, h * 0.27f),
            size = Size(w * 0.50f, h * 0.51f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Metallic gold sculpted top clip + ring
        drawCircle(
            color = Color(0xFFFDE047),
            radius = w * 0.085f,
            center = Offset(w * 0.47f, h * 0.14f),
            style = Stroke(width = (w * 0.042f).coerceAtLeast(1.4f))
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFEF9C3), Color(0xFFF59E0B), Color(0xFF92400E))),
            topLeft = Offset(w * 0.31f, h * 0.15f),
            size = Size(w * 0.32f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.72f),
            topLeft = Offset(w * 0.34f, h * 0.17f),
            size = Size(w * 0.26f, h * 0.032f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )

        // Checklist lines + glossy bullets
        listOf(0.41f, 0.54f, 0.67f).forEachIndexed { idx, y ->
            drawCircle(
                color = if (idx < 2) Color(0xFF10B981) else Color(0xFFF59E0B),
                radius = w * 0.046f,
                center = Offset(w * 0.32f, h * y)
            )
            drawLine(
                color = Color(0xFF334155),
                start = Offset(w * 0.42f, h * y),
                end = Offset(if (idx == 2) w * 0.56f else w * 0.64f, h * y),
                strokeWidth = (w * 0.048f).coerceAtLeast(1.4f),
                cap = StrokeCap.Round
            )
        }

        // 3D floating golden/emerald reward seal badge on bottom-right corner
        val sealCenter = Offset(w * 0.75f, h * 0.72f)
        val sealR = w * 0.19f
        drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = sealR * 1.04f, center = Offset(sealCenter.x, sealCenter.y + h * 0.03f))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF065F46)),
                center = Offset(sealCenter.x - sealR * 0.3f, sealCenter.y - sealR * 0.3f),
                radius = sealR * 1.5f
            ),
            radius = sealR,
            center = sealCenter
        )
        drawCircle(
            color = Color(0xFFFEF08A),
            radius = sealR,
            center = sealCenter,
            style = Stroke(width = (w * 0.032f).coerceAtLeast(1.2f))
        )
        // Crisp white checkmark
        val check = Path().apply {
            moveTo(sealCenter.x - sealR * 0.44f, sealCenter.y + sealR * 0.02f)
            lineTo(sealCenter.x - sealR * 0.10f, sealCenter.y + sealR * 0.34f)
            lineTo(sealCenter.x + sealR * 0.46f, sealCenter.y - sealR * 0.30f)
        }
        drawPath(
            path = check,
            color = Color.White,
            style = Stroke(width = (w * 0.052f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Rich 3D emerald & gold twin-bust emblem with floating heart gem for Friends orb (matches Shop 3D quality).
 */
@Composable
fun FriendsEmblemIcon3D(
    size: Dp = 34.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Ambient shadow base
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(w * 0.10f, h * 0.84f),
            size = Size(w * 0.80f, h * 0.12f)
        )

        // Right secondary companion (golden-amber 3D bust)
        val rightHeadCenter = Offset(w * 0.67f, h * 0.41f)
        val rightHeadR = w * 0.145f
        val rightBody = Path().apply {
            moveTo(w * 0.44f, h * 0.82f)
            cubicTo(w * 0.44f, h * 0.56f, w * 0.90f, h * 0.56f, w * 0.90f, h * 0.82f)
            close()
        }
        drawPath(
            rightBody,
            brush = Brush.linearGradient(
                listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFF92400E)),
                start = Offset(w * 0.48f, h * 0.56f),
                end = Offset(w * 0.86f, h * 0.84f)
            )
        )
        drawPath(
            rightBody,
            color = Color(0xFFFFFBEB).copy(alpha = 0.65f),
            style = Stroke(width = (w * 0.025f).coerceAtLeast(1f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF9C3), Color(0xFFFBBF24), Color(0xFFB45309)),
                center = Offset(rightHeadCenter.x - rightHeadR * 0.3f, rightHeadCenter.y - rightHeadR * 0.3f),
                radius = rightHeadR * 1.4f
            ),
            radius = rightHeadR,
            center = rightHeadCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = rightHeadR,
            center = rightHeadCenter,
            style = Stroke(width = (w * 0.022f).coerceAtLeast(1f))
        )

        // Left primary companion (jade-emerald 3D bust in foreground)
        val leftHeadCenter = Offset(w * 0.35f, h * 0.36f)
        val leftHeadR = w * 0.165f
        val leftBody = Path().apply {
            moveTo(w * 0.10f, h * 0.84f)
            cubicTo(w * 0.10f, h * 0.52f, w * 0.60f, h * 0.52f, w * 0.60f, h * 0.84f)
            close()
        }
        drawPath(
            leftBody,
            brush = Brush.linearGradient(
                listOf(Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF065F46)),
                start = Offset(w * 0.15f, h * 0.52f),
                end = Offset(w * 0.58f, h * 0.86f)
            )
        )
        drawPath(
            leftBody,
            color = Color(0xFFECFDF5).copy(alpha = 0.78f),
            style = Stroke(width = (w * 0.026f).coerceAtLeast(1f))
        )
        // Curved shoulder sheen
        drawLine(
            color = Color.White.copy(alpha = 0.48f),
            start = Offset(w * 0.22f, h * 0.62f),
            end = Offset(w * 0.32f, h * 0.57f),
            strokeWidth = (w * 0.03f).coerceAtLeast(1.1f),
            cap = StrokeCap.Round
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFECFDF5), Color(0xFF34D399), Color(0xFF047857)),
                center = Offset(leftHeadCenter.x - leftHeadR * 0.3f, leftHeadCenter.y - leftHeadR * 0.3f),
                radius = leftHeadR * 1.45f
            ),
            radius = leftHeadR,
            center = leftHeadCenter
        )
        drawCircle(
            color = Color(0xFFECFDF5).copy(alpha = 0.75f),
            radius = leftHeadR,
            center = leftHeadCenter,
            style = Stroke(width = (w * 0.024f).coerceAtLeast(1f))
        )

        // Floating 3D ruby-rose heart crest hovering between both friends
        val hx = w * 0.54f
        val hy = h * 0.19f
        val hs = w * 0.13f
        val heart = Path().apply {
            moveTo(hx, hy + hs * 0.85f)
            cubicTo(hx - hs * 1.35f, hy + hs * 0.1f, hx - hs * 1.25f, hy - hs * 0.9f, hx, hy - hs * 0.18f)
            cubicTo(hx + hs * 1.25f, hy - hs * 0.9f, hx + hs * 1.35f, hy + hs * 0.1f, hx, hy + hs * 0.85f)
            close()
        }
        drawPath(
            heart,
            brush = Brush.verticalGradient(listOf(Color(0xFFFDA4AF), Color(0xFFE11D48), Color(0xFF881337)))
        )
        drawPath(
            heart,
            color = Color.White.copy(alpha = 0.82f),
            style = Stroke(width = (w * 0.022f).coerceAtLeast(1f))
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = hs * 0.22f,
            center = Offset(hx - hs * 0.42f, hy - hs * 0.28f)
        )
    }
}

/**
 * Original 3D Gold / Silver / Bronze medal badge (replaces medal emojis).
 */
@Composable
fun RankMedalIcon3D(
    rank: Int,
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    val (light, mid, deep) = remember(rank) {
        when (rank) {
            1 -> Triple(Color(0xFFFEF9C3), Color(0xFFFACC15), Color(0xFFB45309))
            2 -> Triple(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF334155))
            else -> Triple(Color(0xFFFED7AA), Color(0xFFD97706), Color(0xFF78350F))
        }
    }
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.55f
            val r = w * 0.36f
            // Ribbons
            val ribbon = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.06f)
                lineTo(cx, cy - r * 0.3f)
                lineTo(cx + w * 0.24f, h * 0.06f)
                lineTo(cx + w * 0.12f, h * 0.06f)
                lineTo(cx, cy - r * 0.65f)
                lineTo(cx - w * 0.12f, h * 0.06f)
                close()
            }
            drawPath(ribbon, color = if (rank == 1) Color(0xFFDC2626) else Color(0xFF2563EB))
            // Medal disc
            drawCircle(
                brush = Brush.verticalGradient(listOf(light, mid, deep)),
                radius = r,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.78f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = (w * 0.04f).coerceAtLeast(1f))
            )
        }
        Text(
            text = "$rank",
            color = Color(0xFF1F1630),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}
