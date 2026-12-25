package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CharmBadgeFamily {
    STAR,
    DIAMOND,
    CROWN,
    ROYAL_CROWN,
    CASTLE_CROWN,
    WING_CROWN,
    LEGEND_EMBLEM
}

fun charmLevelForPoints(charm: Long): Int {
    if (charm < 1_000L) return 0
    val tiers = com.example.data.ZyroCatalog.charmIconTiers
    var lvl = 1
    for (i in tiers.indices) {
        if (charm >= tiers[i].minCharm) lvl = i + 1
    }
    return lvl.coerceIn(1, 21)
}

fun charmBadgeFamilyForLevel(level: Int): CharmBadgeFamily = when (level) {
    in 1..3 -> CharmBadgeFamily.STAR
    in 4..6 -> CharmBadgeFamily.DIAMOND
    in 7..9 -> CharmBadgeFamily.CROWN
    in 10..12 -> CharmBadgeFamily.ROYAL_CROWN
    in 13..15 -> CharmBadgeFamily.CASTLE_CROWN
    in 16..18 -> CharmBadgeFamily.WING_CROWN
    else -> CharmBadgeFamily.LEGEND_EMBLEM
}

/**
 * Original 3D metallic vector Charm Badge with level number centered inside (ZERO emojis).
 * 7 distinct silhouettes: Star (1-3), Diamond (4-6), Crown (7-9), Royal Crown (10-12),
 * Castle Crown (13-15), Wing Crown (16-18), Legend Emblem (19-21).
 */
@Composable
fun CharmBadge3D(
    level: Int,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    val safeLevel = level.coerceIn(0, 21)
    if (safeLevel == 0) {
        Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size)) {
                val r = this.size.minDimension * 0.36f
                val c = Offset(this.size.width / 2f, this.size.height / 2f)
                drawCircle(
                    brush = Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))),
                    radius = r,
                    center = c
                )
                drawCircle(
                    color = Color(0xFF94A3B8).copy(alpha = 0.6f),
                    radius = r,
                    center = c,
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
            Text("0", color = Color(0xFFCBD5E1), fontSize = (size.value * 0.34f).sp, fontWeight = FontWeight.Bold)
        }
        return
    }
    val family = charmBadgeFamilyForLevel(safeLevel)
    val (topColor, midColor, botColor, rimColor, textColor) = when (family) {
        CharmBadgeFamily.STAR -> listOf(
            Color(0xFFFFF59D), Color(0xFFF59E0B), Color(0xFF92400E), Color(0xFFFFE082), Color(0xFF2D1603)
        )
        CharmBadgeFamily.DIAMOND -> listOf(
            Color(0xFFE0F7FA), Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFFBAE6FD), Color(0xFF0A1D4D)
        )
        CharmBadgeFamily.CROWN -> listOf(
            Color(0xFFFFF176), Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFFFFFFFF), Color(0xFF2B1502)
        )
        CharmBadgeFamily.ROYAL_CROWN -> listOf(
            Color(0xFFF5D0FE), Color(0xFFA855F7), Color(0xFF581C87), Color(0xFFFFE082), Color(0xFFFFFFFF)
        )
        CharmBadgeFamily.CASTLE_CROWN -> listOf(
            Color(0xFFFCA5A5), Color(0xFFDC2626), Color(0xFF7F1D1D), Color(0xFFFFD54F), Color(0xFFFFFFFF)
        )
        CharmBadgeFamily.WING_CROWN -> listOf(
            Color(0xFFA7F3D0), Color(0xFF10B981), Color(0xFF064E3B), Color(0xFFFFE082), Color(0xFFFFFFFF)
        )
        CharmBadgeFamily.LEGEND_EMBLEM -> listOf(
            Color(0xFFFFFDE7), Color(0xFFE11D48), Color(0xFF4C1D95), Color(0xFFFFD54F), Color(0xFFFFFFFF)
        )
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.44f
            val fillBrush = Brush.verticalGradient(listOf(topColor, midColor, botColor))
            val rimStroke = Stroke(width = (w * 0.055f).coerceAtLeast(1.1f), join = StrokeJoin.Round, cap = StrokeCap.Round)

            when (family) {
                CharmBadgeFamily.STAR -> {
                    val p = Path()
                    for (i in 0 until 10) {
                        val rad = ((i * 36.0) - 90.0) * PI / 180.0
                        val rr = if (i % 2 == 0) r * 1.06f else r * 0.56f
                        val x = cx + (cos(rad) * rr).toFloat()
                        val y = cy + (sin(rad) * rr).toFloat()
                        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                    }
                    p.close()
                    drawPath(p, brush = fillBrush)
                    drawPath(p, color = rimColor, style = rimStroke)
                }
                CharmBadgeFamily.DIAMOND -> {
                    val p = Path().apply {
                        moveTo(cx, cy - r * 1.05f)
                        lineTo(cx + r * 0.94f, cy - r * 0.16f)
                        lineTo(cx, cy + r * 1.06f)
                        lineTo(cx - r * 0.94f, cy - r * 0.16f)
                        close()
                    }
                    drawPath(p, brush = fillBrush)
                    // 3D top facet sheen
                    val facet = Path().apply {
                        moveTo(cx, cy - r * 1.05f)
                        lineTo(cx + r * 0.42f, cy - r * 0.16f)
                        lineTo(cx - r * 0.42f, cy - r * 0.16f)
                        close()
                    }
                    drawPath(facet, color = Color.White.copy(alpha = 0.40f))
                    drawPath(p, color = rimColor, style = rimStroke)
                }
                CharmBadgeFamily.CROWN -> {
                    val p = Path().apply {
                        moveTo(cx - r * 0.86f, cy + r * 0.62f)
                        lineTo(cx - r * 0.98f, cy - r * 0.36f)
                        lineTo(cx - r * 0.40f, cy + r * 0.06f)
                        lineTo(cx, cy - r * 0.82f)
                        lineTo(cx + r * 0.40f, cy + r * 0.06f)
                        lineTo(cx + r * 0.98f, cy - r * 0.36f)
                        lineTo(cx + r * 0.86f, cy + r * 0.62f)
                        close()
                    }
                    drawPath(p, brush = fillBrush)
                    drawPath(p, color = rimColor, style = rimStroke)
                    drawCircle(Color.White, radius = r * 0.11f, center = Offset(cx, cy - r * 0.82f))
                }
                CharmBadgeFamily.ROYAL_CROWN -> {
                    // Shield base + royal 5-point crown top
                    val shield = Path().apply {
                        moveTo(cx - r * 0.84f, cy - r * 0.25f)
                        lineTo(cx + r * 0.84f, cy - r * 0.25f)
                        lineTo(cx + r * 0.72f, cy + r * 0.56f)
                        lineTo(cx, cy + r * 0.96f)
                        lineTo(cx - r * 0.72f, cy + r * 0.56f)
                        close()
                    }
                    val crown = Path().apply {
                        moveTo(cx - r * 0.78f, cy - r * 0.22f)
                        lineTo(cx - r * 0.88f, cy - r * 0.74f)
                        lineTo(cx - r * 0.35f, cy - r * 0.44f)
                        lineTo(cx, cy - r * 1.02f)
                        lineTo(cx + r * 0.35f, cy - r * 0.44f)
                        lineTo(cx + r * 0.88f, cy - r * 0.74f)
                        lineTo(cx + r * 0.78f, cy - r * 0.22f)
                        close()
                    }
                    drawPath(crown, color = Color(0xFFFFD54F))
                    drawPath(shield, brush = fillBrush)
                    drawPath(shield, color = rimColor, style = rimStroke)
                }
                CharmBadgeFamily.CASTLE_CROWN -> {
                    // Twin battlement towers + arch shield
                    val p = Path().apply {
                        moveTo(cx - r * 0.88f, cy + r * 0.82f)
                        lineTo(cx - r * 0.88f, cy - r * 0.62f)
                        lineTo(cx - r * 0.50f, cy - r * 0.62f)
                        lineTo(cx - r * 0.50f, cy - r * 0.28f)
                        lineTo(cx - r * 0.22f, cy - r * 0.28f)
                        lineTo(cx - r * 0.22f, cy - r * 0.92f)
                        lineTo(cx + r * 0.22f, cy - r * 0.92f)
                        lineTo(cx + r * 0.22f, cy - r * 0.28f)
                        lineTo(cx + r * 0.50f, cy - r * 0.28f)
                        lineTo(cx + r * 0.50f, cy - r * 0.62f)
                        lineTo(cx + r * 0.88f, cy - r * 0.62f)
                        lineTo(cx + r * 0.88f, cy + r * 0.82f)
                        close()
                    }
                    drawPath(p, brush = fillBrush)
                    drawPath(p, color = rimColor, style = rimStroke)
                }
                CharmBadgeFamily.WING_CROWN -> {
                    // Swept twin metallic wings + emerald diamond medallion
                    listOf(-1f, 1f).forEach { dir ->
                        val wing = Path().apply {
                            moveTo(cx + dir * r * 0.28f, cy + r * 0.16f)
                            quadraticTo(cx + dir * r * 1.12f, cy - r * 0.24f, cx + dir * r * 1.06f, cy - r * 0.82f)
                            quadraticTo(cx + dir * r * 0.68f, cy - r * 0.34f, cx + dir * r * 0.30f, cy - r * 0.18f)
                            close()
                        }
                        drawPath(wing, color = Color(0xFFFFD54F))
                    }
                    drawCircle(brush = fillBrush, radius = r * 0.72f, center = Offset(cx, cy + r * 0.08f))
                    drawCircle(color = rimColor, radius = r * 0.72f, center = Offset(cx, cy + r * 0.08f), style = rimStroke)
                }
                CharmBadgeFamily.LEGEND_EMBLEM -> {
                    // 8-point radiant legend crest + outer halo ring
                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = 0.28f),
                        radius = r * 1.06f,
                        center = Offset(cx, cy)
                    )
                    val p = Path()
                    for (i in 0 until 16) {
                        val rad = ((i * 22.5) - 90.0) * PI / 180.0
                        val rr = if (i % 2 == 0) r * 1.02f else r * 0.68f
                        val x = cx + (cos(rad) * rr).toFloat()
                        val y = cy + (sin(rad) * rr).toFloat()
                        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                    }
                    p.close()
                    drawPath(p, brush = fillBrush)
                    drawPath(p, color = rimColor, style = rimStroke)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = r * 0.56f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            // Subtle glossy top highlight bar
            drawOval(
                color = Color.White.copy(alpha = 0.24f),
                topLeft = Offset(cx - r * 0.38f, cy - r * 0.55f),
                size = Size(r * 0.76f, r * 0.22f)
            )
        }
        Text(
            text = safeLevel.toString(),
            color = textColor,
            fontSize = (size.value * if (safeLevel >= 10) 0.31f else 0.36f).sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(top = if (family == CharmBadgeFamily.ROYAL_CROWN || family == CharmBadgeFamily.CROWN) 3.dp else 0.dp)
        )
    }
}
