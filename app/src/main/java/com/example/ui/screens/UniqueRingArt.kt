package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class RingBandStyle {
    SOLITAIRE, DUO_COUPLE, WIDE_SIGNET, OPEN_CUFF, INFINITY_TWIST, VINE_FLORAL, ROYAL_CROWN, HALO_DOUBLE
}

private enum class RingStoneCut {
    ROUND_BRILLIANT, PEARL_ORB, CUSHION_SQUARE, BLOSSOM_PETAL, EMERALD_RECT,
    HEART_CUT, STAR_CREST, TEARDROP_PEAR, MARQUISE_LEAF, CROWN_TIARA,
    CRESCENT_MOON, HEX_SAPPHIRE, PRISM_DIAMOND, NONE_ENGRAVED
}

private data class UniqueRingSpec(
    val backdropInner: Color,
    val backdropOuter: Color,
    val metalLight: Color,
    val metalMid: Color,
    val metalDark: Color,
    val gemHighlight: Color,
    val gemCore: Color,
    val gemDeep: Color,
    val accentSpark: Color,
    val bandStyle: RingBandStyle,
    val stoneCut: RingStoneCut,
    val hasHalo: Boolean = false
)

private fun ringSpecFor(itemId: String, itemName: String): UniqueRingSpec {
    return when (itemId.lowercase()) {
        // --- 15 Unique Wedding Rings ---
        "wed_aurora" -> UniqueRingSpec(
            Color(0xFF1D3566), Color(0xFF0A0D20),
            Color(0xFFF3F6FF), Color(0xFFBCC7E8), Color(0xFF5E6D99),
            Color(0xFFE0FFFF), Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFF7DD3FC),
            RingBandStyle.HALO_DOUBLE, RingStoneCut.STAR_CREST, hasHalo = true
        )
        "wed_celest" -> UniqueRingSpec(
            Color(0xFF3B1A6E), Color(0xFF0B071C),
            Color(0xFFFFF4CC), Color(0xFFE2B857), Color(0xFF7C5613),
            Color(0xFFF5D0FE), Color(0xFFA855F7), Color(0xFF4C1D95), Color(0xFFE879F9),
            RingBandStyle.INFINITY_TWIST, RingStoneCut.PRISM_DIAMOND, hasHalo = true
        )
        "wed_event" -> UniqueRingSpec(
            Color(0xFF17264B), Color(0xFF080A19),
            Color(0xFFFFEBC2), Color(0xFFD6A962), Color(0xFF785124),
            Color(0xFFFFFFFF), Color(0xFF93C5FD), Color(0xFF3730A3), Color(0xFFFDE68A),
            RingBandStyle.OPEN_CUFF, RingStoneCut.CRESCENT_MOON, hasHalo = false
        )
        "wed_silver" -> UniqueRingSpec(
            Color(0xFF283142), Color(0xFF0D111A),
            Color(0xFFFFFFFF), Color(0xFFC8D2E3), Color(0xFF5A657A),
            Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFE0F2FE),
            RingBandStyle.SOLITAIRE, RingStoneCut.ROUND_BRILLIANT, hasHalo = false
        )
        "wed_pearl" -> UniqueRingSpec(
            Color(0xFF382C26), Color(0xFF120C0A),
            Color(0xFFFFF1D6), Color(0xFFE3C08D), Color(0xFF8C6239),
            Color(0xFFFFFFFF), Color(0xFFFFF4EE), Color(0xFFD9C3B8), Color(0xFFFFE4C4),
            RingBandStyle.VINE_FLORAL, RingStoneCut.PEARL_ORB, hasHalo = false
        )
        "wed_sky" -> UniqueRingSpec(
            Color(0xFF103457), Color(0xFF071324),
            Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF475569),
            Color(0xFFE0F2FE), Color(0xFF0EA5E9), Color(0xFF0369A1), Color(0xFF7DD3FC),
            RingBandStyle.HALO_DOUBLE, RingStoneCut.CUSHION_SQUARE, hasHalo = true
        )
        "wed_flower" -> UniqueRingSpec(
            Color(0xFF4A1F36), Color(0xFF180A14),
            Color(0xFFFFDDD2), Color(0xFFE5989B), Color(0xFF9B4B59),
            Color(0xFFFFE4EC), Color(0xFFF472B6), Color(0xFFBE185D), Color(0xFFFBCFE8),
            RingBandStyle.VINE_FLORAL, RingStoneCut.BLOSSOM_PETAL, hasHalo = false
        )
        "wed_amber" -> UniqueRingSpec(
            Color(0xFF4D2F0D), Color(0xFF1A0E04),
            Color(0xFFFFF3B0), Color(0xFFF5B700), Color(0xFF996000),
            Color(0xFFFFFBEB), Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFFFDE047),
            RingBandStyle.DUO_COUPLE, RingStoneCut.EMERALD_RECT, hasHalo = false
        )
        "wed_ruby_duo" -> UniqueRingSpec(
            Color(0xFF521221), Color(0xFF18050B),
            Color(0xFFFFE8B3), Color(0xFFD9A441), Color(0xFF7D5012),
            Color(0xFFFFCCD5), Color(0xFFE11D48), Color(0xFF881337), Color(0xFFFF4D6D),
            RingBandStyle.DUO_COUPLE, RingStoneCut.EMERALD_RECT, hasHalo = true
        )
        "wed_cherry" -> UniqueRingSpec(
            Color(0xFF571B30), Color(0xFF1A0710),
            Color(0xFFFFECE6), Color(0xFFE8A598), Color(0xFF8E4E4A),
            Color(0xFFFFDDE6), Color(0xFFFB7185), Color(0xFF9F1239), Color(0xFFFFB4C8),
            RingBandStyle.HALO_DOUBLE, RingStoneCut.HEART_CUT, hasHalo = true
        )
        "wed_summer" -> UniqueRingSpec(
            Color(0xFF1B1954), Color(0xFF07061C),
            Color(0xFFCBD5E1), Color(0xFF475569), Color(0xFF1E293B),
            Color(0xFFDDD6FE), Color(0xFF6366F1), Color(0xFF312E81), Color(0xFF67E8F9),
            RingBandStyle.WIDE_SIGNET, RingStoneCut.STAR_CREST, hasHalo = true
        )
        "wed_sapphire_crown" -> UniqueRingSpec(
            Color(0xFF0F2961), Color(0xFF050C24),
            Color(0xFFFFFFFF), Color(0xFFD1DAE8), Color(0xFF5C6B82),
            Color(0xFFDBEAFE), Color(0xFF2563EB), Color(0xFF1E3A8A), Color(0xFF93C5FD),
            RingBandStyle.ROYAL_CROWN, RingStoneCut.HEX_SAPPHIRE, hasHalo = true
        )
        "wed_eternal_gold" -> UniqueRingSpec(
            Color(0xFF593D0B), Color(0xFF1B1103),
            Color(0xFFFFF8C9), Color(0xFFFFC93C), Color(0xFF8C5806),
            Color(0xFFFFFDE7), Color(0xFFFACC15), Color(0xFFA16207), Color(0xFFFFEB3B),
            RingBandStyle.ROYAL_CROWN, RingStoneCut.CROWN_TIARA, hasHalo = true
        )
        "wed_imperial_520" -> UniqueRingSpec(
            Color(0xFF5C0D1E), Color(0xFF19030A),
            Color(0xFFFFF1C1), Color(0xFFE6B44C), Color(0xFF804E0C),
            Color(0xFFFFD6DF), Color(0xFFDC2626), Color(0xFF7F1D1D), Color(0xFFFFD166),
            RingBandStyle.ROYAL_CROWN, RingStoneCut.HEART_CUT, hasHalo = true
        )
        "wed_zyro_legend" -> UniqueRingSpec(
            Color(0xFF3A1C6B), Color(0xFF090418),
            Color(0xFFFFFBEB), Color(0xFFFCD34D), Color(0xFFB45309),
            Color(0xFFFFFFFF), Color(0xFF38BDF8), Color(0xFF9333EA), Color(0xFFFFE066),
            RingBandStyle.INFINITY_TWIST, RingStoneCut.PRISM_DIAMOND, hasHalo = true
        )

        // --- 9 Unique Single's Rings ---
        "sng_band" -> UniqueRingSpec(
            Color(0xFF262A36), Color(0xFF0C0E14),
            Color(0xFFE5E7EB), Color(0xFF6B7280), Color(0xFF1F2937),
            Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xFF334155), Color(0xFFE2E8F0),
            RingBandStyle.WIDE_SIGNET, RingStoneCut.NONE_ENGRAVED, hasHalo = false
        )
        "sng_crystal" -> UniqueRingSpec(
            Color(0xFF0E3C4C), Color(0xFF04141C),
            Color(0xFFF8FAFC), Color(0xFFBFD7E8), Color(0xFF47697D),
            Color(0xFFECFEFF), Color(0xFF22D3EE), Color(0xFF0E7490), Color(0xFF67E8F9),
            RingBandStyle.SOLITAIRE, RingStoneCut.TEARDROP_PEAR, hasHalo = false
        )
        "sng_blossom" -> UniqueRingSpec(
            Color(0xFF4C2532), Color(0xFF170B10),
            Color(0xFFFFDFD3), Color(0xFFD99084), Color(0xFF7E4239),
            Color(0xFFFFF1F2), Color(0xFFFDA4AF), Color(0xFFBE123C), Color(0xFFFECDD3),
            RingBandStyle.SOLITAIRE, RingStoneCut.MARQUISE_LEAF, hasHalo = false
        )
        "sng_half" -> UniqueRingSpec(
            Color(0xFF2C2645), Color(0xFF0E0B1A),
            Color(0xFFFFFFFF), Color(0xFFE0DCF5), Color(0xFF6C6396),
            Color(0xFFFFFFFF), Color(0xFFC4B5FD), Color(0xFF6D28D9), Color(0xFFF5F3FF),
            RingBandStyle.OPEN_CUFF, RingStoneCut.PEARL_ORB, hasHalo = false
        )
        "sng_cobalt" -> UniqueRingSpec(
            Color(0xFF0D2159), Color(0xFF04091F),
            Color(0xFF94A3B8), Color(0xFF334155), Color(0xFF0F172A),
            Color(0xFFBFDBFE), Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF60A5FA),
            RingBandStyle.WIDE_SIGNET, RingStoneCut.EMERALD_RECT, hasHalo = false
        )
        "sng_heart" -> UniqueRingSpec(
            Color(0xFF56122E), Color(0xFF19040E),
            Color(0xFFFFE5D4), Color(0xFFE69F8A), Color(0xFF8C4A3A),
            Color(0xFFFFE4F0), Color(0xFFEC4899), Color(0xFF9D174D), Color(0xFFF9A8D4),
            RingBandStyle.VINE_FLORAL, RingStoneCut.HEART_CUT, hasHalo = false
        )
        "sng_crimson" -> UniqueRingSpec(
            Color(0xFF541414), Color(0xFF170505),
            Color(0xFFFFE8A3), Color(0xFFD99A26), Color(0xFF7A4806),
            Color(0xFFFECACA), Color(0xFFEF4444), Color(0xFF7F1D1D), Color(0xFFFCA5A5),
            RingBandStyle.ROYAL_CROWN, RingStoneCut.CROWN_TIARA, hasHalo = false
        )
        "sng_uni" -> UniqueRingSpec(
            Color(0xFF3D2166), Color(0xFF130824),
            Color(0xFFFDF4FF), Color(0xFFD8B4FE), Color(0xFF7E22CE),
            Color(0xFFFFFFFF), Color(0xFFF472B6), Color(0xFF38BDF8), Color(0xFF86EFAC),
            RingBandStyle.INFINITY_TWIST, RingStoneCut.STAR_CREST, hasHalo = true
        )
        "sng_infinity" -> UniqueRingSpec(
            Color(0xFF18364A), Color(0xFF07111A),
            Color(0xFFFFFFFF), Color(0xFFDDE6F2), Color(0xFF64748B),
            Color(0xFFFFFFFF), Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFFFFFFFF),
            RingBandStyle.INFINITY_TWIST, RingStoneCut.HEX_SAPPHIRE, hasHalo = true
        )

        // Fallback derived deterministically from itemId+name so even future rings stay distinct
        else -> {
            val hash = (itemId + itemName).hashCode().let { if (it < 0) -it else it }
            val gemPalette = listOf(
                Triple(Color(0xFFFFCCD5), Color(0xFFE11D48), Color(0xFF881337)),
                Triple(Color(0xFFDBEAFE), Color(0xFF2563EB), Color(0xFF1E3A8A)),
                Triple(Color(0xFFD1FAE5), Color(0xFF10B981), Color(0xFF065F46)),
                Triple(Color(0xFFF3E8FF), Color(0xFFA855F7), Color(0xFF581C87)),
                Triple(Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFF92400E))
            )[hash % 5]
            UniqueRingSpec(
                Color(0xFF271B44), Color(0xFF0C071B),
                Color(0xFFFFF3C7), Color(0xFFD4AF37), Color(0xFF785112),
                gemPalette.first, gemPalette.second, gemPalette.third, gemPalette.first,
                RingBandStyle.values()[hash % RingBandStyle.values().size],
                RingStoneCut.values()[hash % RingStoneCut.values().size],
                hasHalo = (hash % 2 == 0)
            )
        }
    }
}

@Composable
fun RealisticUniqueRingCanvas(
    itemId: String,
    itemName: String,
    size: Dp = 64.dp,
    accent: Color = Color(0xFFFFD166),
    modifier: Modifier = Modifier
) {
    val spec = remember(itemId, itemName) { ringSpecFor(itemId, itemName) }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(spec.backdropInner, spec.backdropOuter)
                )
            )
            .border(1.3.dp, accent.copy(alpha = 0.72f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val ringCy = h * 0.58f
            val ringR = w * 0.25f

            // Studio spotlight sheen behind ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(spec.gemCore.copy(alpha = 0.36f), Color.Transparent),
                    center = Offset(cx, h * 0.38f),
                    radius = w * 0.40f
                ),
                radius = w * 0.40f,
                center = Offset(cx, h * 0.38f)
            )
            // Soft shadow under band
            drawOval(
                color = Color.Black.copy(alpha = 0.52f),
                topLeft = Offset(cx - w * 0.26f, h * 0.79f),
                size = Size(w * 0.52f, h * 0.08f)
            )

            // Draw metal band style
            drawRingBand(spec, cx, ringCy, ringR, w, h)

            // Optional micro-pavé halo diamonds behind centerpiece stone
            val stoneCy = h * 0.33f
            val stoneR = w * 0.145f
            if (spec.hasHalo && spec.stoneCut != RingStoneCut.NONE_ENGRAVED) {
                val haloCount = 10
                for (i in 0 until haloCount) {
                    val ang = (2.0 * PI * i / haloCount).toFloat()
                    val hx = cx + cos(ang) * (stoneR * 1.28f)
                    val hy = stoneCy + sin(ang) * (stoneR * 1.22f)
                    drawCircle(color = Color.White.copy(alpha = 0.92f), radius = w * 0.022f, center = Offset(hx, hy))
                    drawCircle(color = spec.accentSpark.copy(alpha = 0.45f), radius = w * 0.032f, center = Offset(hx, hy))
                }
            }

            // Draw metal prongs cradling the gemstone
            if (spec.stoneCut != RingStoneCut.NONE_ENGRAVED) {
                val prongColor = spec.metalLight
                listOf(-0.85f, -0.35f, 0.35f, 0.85f).forEach { factor ->
                    drawLine(
                        color = prongColor,
                        start = Offset(cx + stoneR * factor * 0.7f, stoneCy + stoneR * 0.95f),
                        end = Offset(cx + stoneR * factor, stoneCy + stoneR * 0.15f),
                        strokeWidth = w * 0.022f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Draw unique gemstone cut
            drawRingStone(spec, cx, stoneCy, stoneR, w)

            // Crisp twin specular star sparkles
            drawFourPointSparkle(Offset(cx + w * 0.18f, h * 0.24f), w * 0.075f, Color.White)
            drawFourPointSparkle(Offset(cx - w * 0.22f, h * 0.31f), w * 0.045f, spec.accentSpark)
        }
    }
}

private fun DrawScope.drawRingBand(
    spec: UniqueRingSpec,
    cx: Float,
    cy: Float,
    r: Float,
    w: Float,
    h: Float
) {
    val metallicBrush = Brush.linearGradient(
        colors = listOf(spec.metalDark, spec.metalLight, spec.metalMid, spec.metalLight, spec.metalDark),
        start = Offset(cx - r * 1.2f, cy - r * 0.8f),
        end = Offset(cx + r * 1.2f, cy + r * 1.2f)
    )
    when (spec.bandStyle) {
        RingBandStyle.SOLITAIRE -> {
            drawCircle(brush = metallicBrush, radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.068f))
            drawCircle(color = Color.White.copy(alpha = 0.45f), radius = r - w * 0.01f, center = Offset(cx, cy), style = Stroke(width = w * 0.012f))
        }
        RingBandStyle.DUO_COUPLE -> {
            // Interlocking pair of rings (shifted left + right)
            drawCircle(brush = metallicBrush, radius = r * 0.82f, center = Offset(cx - w * 0.09f, cy + h * 0.02f), style = Stroke(width = w * 0.062f))
            drawCircle(brush = metallicBrush, radius = r * 0.82f, center = Offset(cx + w * 0.09f, cy - h * 0.01f), style = Stroke(width = w * 0.062f))
        }
        RingBandStyle.WIDE_SIGNET -> {
            drawCircle(brush = metallicBrush, radius = r * 0.96f, center = Offset(cx, cy), style = Stroke(width = w * 0.115f))
            // Inner dark bevel groove
            drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = r * 0.96f, center = Offset(cx, cy), style = Stroke(width = w * 0.018f))
        }
        RingBandStyle.OPEN_CUFF -> {
            drawArc(
                brush = metallicBrush,
                startAngle = -55f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = w * 0.068f, cap = StrokeCap.Round)
            )
            // End-cap mini stud on left cuff tip
            drawCircle(color = spec.metalLight, radius = w * 0.032f, center = Offset(cx - r * 0.6f, cy - r * 0.8f))
        }
        RingBandStyle.INFINITY_TWIST -> {
            drawCircle(brush = metallicBrush, radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.056f))
            val braid = Path().apply {
                moveTo(cx - r, cy)
                cubicTo(cx - r * 0.6f, cy - r * 0.6f, cx + r * 0.6f, cy + r * 0.6f, cx + r, cy)
            }
            drawPath(braid, brush = metallicBrush, style = Stroke(width = w * 0.042f, cap = StrokeCap.Round))
            // Tiny side diamonds
            listOf(-r * 0.9f, r * 0.9f).forEach { dx ->
                drawCircle(color = Color.White, radius = w * 0.02f, center = Offset(cx + dx, cy - r * 0.25f))
            }
        }
        RingBandStyle.VINE_FLORAL -> {
            drawCircle(brush = metallicBrush, radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.06f))
            // Sculpted leaf petals on shoulders
            listOf(-1f, 1f).forEach { dir ->
                val leaf = Path().apply {
                    moveTo(cx + dir * r * 0.45f, cy - r * 0.85f)
                    quadraticTo(cx + dir * r * 0.95f, cy - r * 0.92f, cx + dir * r * 0.95f, cy - r * 0.45f)
                    quadraticTo(cx + dir * r * 0.55f, cy - r * 0.52f, cx + dir * r * 0.45f, cy - r * 0.85f)
                }
                drawPath(leaf, color = spec.metalLight)
            }
        }
        RingBandStyle.ROYAL_CROWN -> {
            drawCircle(brush = metallicBrush, radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.075f))
            val tiara = Path().apply {
                moveTo(cx - r * 0.72f, cy - r * 0.68f)
                lineTo(cx - r * 0.45f, cy - r * 1.15f)
                lineTo(cx - r * 0.18f, cy - r * 0.85f)
                lineTo(cx, cy - r * 1.25f)
                lineTo(cx + r * 0.18f, cy - r * 0.85f)
                lineTo(cx + r * 0.45f, cy - r * 1.15f)
                lineTo(cx + r * 0.72f, cy - r * 0.68f)
            }
            drawPath(tiara, brush = metallicBrush, style = Stroke(width = w * 0.036f, join = StrokeJoin.Round, cap = StrokeCap.Round))
        }
        RingBandStyle.HALO_DOUBLE -> {
            drawCircle(brush = metallicBrush, radius = r, center = Offset(cx, cy + h * 0.01f), style = Stroke(width = w * 0.052f))
            drawCircle(brush = metallicBrush, radius = r * 0.84f, center = Offset(cx, cy + h * 0.01f), style = Stroke(width = w * 0.026f))
        }
    }
}

private fun DrawScope.drawRingStone(
    spec: UniqueRingSpec,
    cx: Float,
    cy: Float,
    r: Float,
    w: Float
) {
    val gemBrush = Brush.radialGradient(
        colors = listOf(spec.gemHighlight, spec.gemCore, spec.gemDeep),
        center = Offset(cx - r * 0.30f, cy - r * 0.30f),
        radius = r * 1.45f
    )
    when (spec.stoneCut) {
        RingStoneCut.ROUND_BRILLIANT -> {
            drawCircle(brush = gemBrush, radius = r, center = Offset(cx, cy))
            drawFacetStar(cx, cy, r * 0.82f, 8)
            drawCircle(color = Color.White.copy(alpha = 0.6f), radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.012f))
        }
        RingStoneCut.PEARL_ORB -> {
            drawCircle(brush = gemBrush, radius = r * 0.96f, center = Offset(cx, cy))
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r * 0.24f, center = Offset(cx - r * 0.28f, cy - r * 0.30f))
        }
        RingStoneCut.CUSHION_SQUARE -> {
            drawRoundRect(
                brush = gemBrush,
                topLeft = Offset(cx - r * 0.92f, cy - r * 0.88f),
                size = Size(r * 1.84f, r * 1.76f),
                cornerRadius = CornerRadius(r * 0.42f, r * 0.42f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.5f),
                topLeft = Offset(cx - r * 0.58f, cy - r * 0.54f),
                size = Size(r * 1.16f, r * 1.08f),
                cornerRadius = CornerRadius(r * 0.22f, r * 0.22f),
                style = Stroke(width = w * 0.013f)
            )
        }
        RingStoneCut.BLOSSOM_PETAL -> {
            for (i in 0 until 5) {
                val ang = (2.0 * PI * i / 5.0 - PI / 2.0).toFloat()
                val px = cx + cos(ang) * r * 0.56f
                val py = cy + sin(ang) * r * 0.56f
                drawCircle(brush = gemBrush, radius = r * 0.50f, center = Offset(px, py))
            }
            drawCircle(color = Color(0xFFFFF8DC), radius = r * 0.30f, center = Offset(cx, cy))
        }
        RingStoneCut.EMERALD_RECT -> {
            val rectPath = Path().apply {
                val rw = r * 0.84f
                val rh = r * 1.06f
                val cut = r * 0.26f
                moveTo(cx - rw + cut, cy - rh)
                lineTo(cx + rw - cut, cy - rh)
                lineTo(cx + rw, cy - rh + cut)
                lineTo(cx + rw, cy + rh - cut)
                lineTo(cx + rw - cut, cy + rh)
                lineTo(cx - rw + cut, cy + rh)
                lineTo(cx - rw, cy + rh - cut)
                lineTo(cx - rw, cy - rh + cut)
                close()
            }
            drawPath(rectPath, brush = gemBrush)
            drawPath(rectPath, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = w * 0.014f))
            drawRect(
                color = Color.White.copy(alpha = 0.42f),
                topLeft = Offset(cx - r * 0.45f, cy - r * 0.6f),
                size = Size(r * 0.9f, r * 1.2f),
                style = Stroke(width = w * 0.01f)
            )
        }
        RingStoneCut.HEART_CUT -> {
            val heart = Path().apply {
                moveTo(cx, cy + r * 0.95f)
                cubicTo(cx - r * 1.35f, cy + r * 0.15f, cx - r * 1.25f, cy - r * 0.98f, cx, cy - r * 0.22f)
                cubicTo(cx + r * 1.25f, cy - r * 0.98f, cx + r * 1.35f, cy + r * 0.15f, cx, cy + r * 0.95f)
                close()
            }
            drawPath(heart, brush = gemBrush)
            drawPath(heart, color = Color.White.copy(alpha = 0.68f), style = Stroke(width = w * 0.014f))
        }
        RingStoneCut.STAR_CREST -> {
            val star = Path().apply {
                for (i in 0 until 10) {
                    val rr = if (i % 2 == 0) r * 1.1f else r * 0.48f
                    val ang = (PI * i / 5.0 - PI / 2.0).toFloat()
                    val sx = cx + cos(ang) * rr
                    val sy = cy + sin(ang) * rr
                    if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
                }
                close()
            }
            drawPath(star, brush = gemBrush)
            drawPath(star, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = w * 0.014f))
        }
        RingStoneCut.TEARDROP_PEAR -> {
            val pear = Path().apply {
                moveTo(cx, cy - r * 1.15f)
                cubicTo(cx + r * 1.05f, cy - r * 0.15f, cx + r * 0.95f, cy + r * 1.02f, cx, cy + r * 1.02f)
                cubicTo(cx - r * 0.95f, cy + r * 1.02f, cx - r * 1.05f, cy - r * 0.15f, cx, cy - r * 1.15f)
                close()
            }
            drawPath(pear, brush = gemBrush)
            drawPath(pear, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = w * 0.014f))
        }
        RingStoneCut.MARQUISE_LEAF -> {
            val marq = Path().apply {
                moveTo(cx - r * 1.1f, cy)
                quadraticTo(cx, cy - r * 1.05f, cx + r * 1.1f, cy)
                quadraticTo(cx, cy + r * 1.05f, cx - r * 1.1f, cy)
                close()
            }
            drawPath(marq, brush = gemBrush)
            drawPath(marq, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = w * 0.014f))
        }
        RingStoneCut.CROWN_TIARA -> {
            val crown = Path().apply {
                moveTo(cx - r * 1.05f, cy + r * 0.6f)
                lineTo(cx - r * 1.12f, cy - r * 0.35f)
                lineTo(cx - r * 0.45f, cy + r * 0.08f)
                lineTo(cx, cy - r * 0.95f)
                lineTo(cx + r * 0.45f, cy + r * 0.08f)
                lineTo(cx + r * 1.12f, cy - r * 0.35f)
                lineTo(cx + r * 1.05f, cy + r * 0.6f)
                close()
            }
            drawPath(crown, brush = gemBrush)
            drawPath(crown, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = w * 0.015f, join = StrokeJoin.Round))
            drawCircle(color = Color.White, radius = r * 0.17f, center = Offset(cx, cy - r * 0.95f))
        }
        RingStoneCut.CRESCENT_MOON -> {
            drawCircle(brush = gemBrush, radius = r * 0.96f, center = Offset(cx, cy))
            drawCircle(color = spec.backdropInner, radius = r * 0.76f, center = Offset(cx + r * 0.42f, cy - r * 0.18f))
            drawFourPointSparkle(Offset(cx + r * 0.42f, cy - r * 0.25f), r * 0.35f, spec.accentSpark)
        }
        RingStoneCut.HEX_SAPPHIRE -> {
            val hex = Path().apply {
                for (i in 0 until 6) {
                    val ang = (PI * i / 3.0 - PI / 2.0).toFloat()
                    val hx = cx + cos(ang) * r * 1.04f
                    val hy = cy + sin(ang) * r * 1.04f
                    if (i == 0) moveTo(hx, hy) else lineTo(hx, hy)
                }
                close()
            }
            drawPath(hex, brush = gemBrush)
            drawFacetStar(cx, cy, r * 0.72f, 6)
            drawPath(hex, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = w * 0.014f))
        }
        RingStoneCut.PRISM_DIAMOND -> {
            val dia = Path().apply {
                moveTo(cx - r * 0.62f, cy - r * 0.72f)
                lineTo(cx + r * 0.62f, cy - r * 0.72f)
                lineTo(cx + r * 1.15f, cy - r * 0.15f)
                lineTo(cx, cy + r * 1.05f)
                lineTo(cx - r * 1.15f, cy - r * 0.15f)
                close()
            }
            drawPath(dia, brush = gemBrush)
            drawLine(Color.White.copy(alpha = 0.6f), Offset(cx - r * 1.15f, cy - r * 0.15f), Offset(cx + r * 1.15f, cy - r * 0.15f), strokeWidth = w * 0.012f)
            drawLine(Color.White.copy(alpha = 0.55f), Offset(cx - r * 0.35f, cy - r * 0.72f), Offset(cx, cy + r * 1.05f), strokeWidth = w * 0.012f)
            drawLine(Color.White.copy(alpha = 0.55f), Offset(cx + r * 0.35f, cy - r * 0.72f), Offset(cx, cy + r * 1.05f), strokeWidth = w * 0.012f)
            drawPath(dia, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = w * 0.016f, join = StrokeJoin.Round))
        }
        RingStoneCut.NONE_ENGRAVED -> {
            // Minimalist brushed steel engraved signet dot on top arc
            drawRoundRect(
                color = spec.metalLight.copy(alpha = 0.85f),
                topLeft = Offset(cx - r * 0.7f, cy + r * 0.25f),
                size = Size(r * 1.4f, r * 0.36f),
                cornerRadius = CornerRadius(r * 0.15f, r * 0.15f)
            )
            drawCircle(color = Color.White.copy(alpha = 0.88f), radius = r * 0.16f, center = Offset(cx, cy + r * 0.43f))
        }
    }
}

private fun DrawScope.drawFacetStar(cx: Float, cy: Float, radius: Float, points: Int) {
    for (i in 0 until points) {
        val ang = (2.0 * PI * i / points).toFloat()
        drawLine(
            color = Color.White.copy(alpha = 0.45f),
            start = Offset(cx, cy),
            end = Offset(cx + cos(ang) * radius, cy + sin(ang) * radius),
            strokeWidth = 1.1f
        )
    }
}

private fun DrawScope.drawFourPointSparkle(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - size)
        quadraticTo(center.x + size * 0.16f, center.y - size * 0.16f, center.x + size, center.y)
        quadraticTo(center.x + size * 0.16f, center.y + size * 0.16f, center.x, center.y + size)
        quadraticTo(center.x - size * 0.16f, center.y + size * 0.16f, center.x - size, center.y)
        quadraticTo(center.x - size * 0.16f, center.y - size * 0.16f, center.x, center.y - size)
        close()
    }
    drawPath(path, color = color)
}
