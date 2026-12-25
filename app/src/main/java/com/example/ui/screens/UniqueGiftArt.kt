package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.theme.ElectricCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class GiftArtKind {
    SAKURA_KISS, CASTLE, VILLA, LOLLIPOP, ROSE, HEART, GOLD_HEART,
    HYPER_CAR, SUPERBIKE, PRIVATE_JET, ROCKET, YACHT, MOON_BOAT,
    ORB, LOVE_KETTLE, POTION, TREASURE_BOX, FIREWORKS, BALLOONS,
    LIPSTICK, WATCH, FAN, CREST_ANIMAL, VIP_CARD, BAT, FRUIT,
    SCARF_BOOTS, MICRO_MUSIC, MAGIC_LAMP, DEFAULT_GEM
}

private fun classifyGiftArt(id: String, name: String): GiftArtKind {
    val k = "$id $name".lowercase()
    return when {
        "sakura" in k || "kiss" in k -> GiftArtKind.SAKURA_KISS
        "castle" in k || "palace" in k -> GiftArtKind.CASTLE
        "villa" in k -> GiftArtKind.VILLA
        "lollipop" in k -> GiftArtKind.LOLLIPOP
        "rose" in k || "flower" in k -> GiftArtKind.ROSE
        "gold_heart" in k || "golden heart" in k -> GiftArtKind.GOLD_HEART
        "heart" in k || "love u" in k || "love_u" in k || "love_letter" in k || "letter" in k -> GiftArtKind.HEART
        "car" in k || "coupe" in k -> GiftArtKind.HYPER_CAR
        "bike" in k || "moto" in k || "scooter" in k -> GiftArtKind.SUPERBIKE
        "jet" in k || "plane" in k || "mirage" in k || "ufo" in k -> GiftArtKind.PRIVATE_JET
        "rocket" in k -> GiftArtKind.ROCKET
        "yacht" in k || "ferry" in k -> GiftArtKind.YACHT
        "moon_boat" in k || "moon" in k -> GiftArtKind.MOON_BOAT
        "lamp" in k -> GiftArtKind.MAGIC_LAMP
        "kettle" in k || "tea" in k || "chai" in k -> GiftArtKind.LOVE_KETTLE
        "potion" in k || "fizz" in k -> GiftArtKind.POTION
        "orb" in k || "crystal_egg" in k || "egg" in k -> GiftArtKind.ORB
        "box" in k || "chest" in k || "packet" in k || "tbox" in k -> GiftArtKind.TREASURE_BOX
        "firework" in k || "celebrat" in k || "superstar" in k -> GiftArtKind.FIREWORKS
        "balloon" in k -> GiftArtKind.BALLOONS
        "lipstick" in k -> GiftArtKind.LIPSTICK
        "watch" in k || "visor" in k -> GiftArtKind.WATCH
        "fan" in k -> GiftArtKind.FAN
        "sphinx" in k || "wolf" in k || "falcon" in k || "helm" in k || "outlaw" in k || "dragon" in k -> GiftArtKind.CREST_ANIMAL
        "card" in k || "invite" in k || "board" in k || "thumbs" in k -> GiftArtKind.VIP_CARD
        "bat" in k || "cricket" in k -> GiftArtKind.BAT
        "melon" in k || "lemon" in k -> GiftArtKind.FRUIT
        "scarf" in k || "boot" in k || "pillow" in k -> GiftArtKind.SCARF_BOOTS
        "music" in k -> GiftArtKind.MICRO_MUSIC
        else -> GiftArtKind.DEFAULT_GEM
    }
}

private fun giftBackdrop(kind: GiftArtKind): Pair<Color, Color> = when (kind) {
    GiftArtKind.SAKURA_KISS -> Color(0xFF6B1E47) to Color(0xFF1C0916)
    GiftArtKind.CASTLE, GiftArtKind.VILLA -> Color(0xFF3E2970) to Color(0xFF110A26)
    GiftArtKind.LOLLIPOP -> Color(0xFF5D215B) to Color(0xFF1A0A20)
    GiftArtKind.ROSE -> Color(0xFF631325) to Color(0xFF19060C)
    GiftArtKind.HEART -> Color(0xFF5E1638) to Color(0xFF1A0712)
    GiftArtKind.GOLD_HEART, GiftArtKind.MAGIC_LAMP -> Color(0xFF5C3E0D) to Color(0xFF191003)
    GiftArtKind.HYPER_CAR, GiftArtKind.SUPERBIKE -> Color(0xFF0C3454) to Color(0xFF050E1B)
    GiftArtKind.PRIVATE_JET, GiftArtKind.ROCKET -> Color(0xFF1A255E) to Color(0xFF070B22)
    GiftArtKind.YACHT -> Color(0xFF0C4859) to Color(0xFF04141D)
    GiftArtKind.MOON_BOAT -> Color(0xFF1F235C) to Color(0xFF08091E)
    GiftArtKind.ORB, GiftArtKind.POTION -> Color(0xFF391D6E) to Color(0xFF0E0721)
    GiftArtKind.TREASURE_BOX, GiftArtKind.VIP_CARD -> Color(0xFF54340F) to Color(0xFF180E04)
    GiftArtKind.FIREWORKS, GiftArtKind.BALLOONS -> Color(0xFF471A5E) to Color(0xFF12071D)
    GiftArtKind.FRUIT -> Color(0xFF184A32) to Color(0xFF071911)
    GiftArtKind.BAT -> Color(0xFF193C5C) to Color(0xFF071321)
    else -> Color(0xFF282050) to Color(0xFF0C091F)
}

@Composable
fun RealisticUniqueGiftCanvas(
    giftId: String,
    giftName: String,
    size: Dp = 46.dp,
    selected: Boolean = false,
    accent: Color = ElectricCyan,
    modifier: Modifier = Modifier
) {
    val kind = remember(giftId, giftName) { classifyGiftArt(giftId, giftName) }
    val (bgIn, bgOut) = remember(kind) { giftBackdrop(kind) }
    val scale = animateFloatAsState(
        targetValue = if (selected) 1.09f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "gift_art_scale"
    ).value

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape((size.value * 0.24f).dp))
            .background(Brush.radialGradient(listOf(bgIn, bgOut)))
            .border(
                width = if (selected) 1.6.dp else 0.9.dp,
                color = if (selected) accent else Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape((size.value * 0.24f).dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.92f * scale.coerceAtMost(1.06f))) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            when (kind) {
                GiftArtKind.SAKURA_KISS -> drawSakuraKiss(w, h, cx, cy)
                GiftArtKind.CASTLE -> drawRoyalCastle(w, h, cx, cy)
                GiftArtKind.VILLA -> drawRoseVilla(w, h, cx, cy)
                GiftArtKind.LOLLIPOP -> drawSwirlLollipop(w, h, cx, cy)
                GiftArtKind.ROSE -> drawVelvetRose(w, h, cx, cy)
                GiftArtKind.HEART -> drawGlassHeart(w, h, cx, cy, Color(0xFFFFB4C8), Color(0xFFE11D48), Color(0xFF881337))
                GiftArtKind.GOLD_HEART -> drawGlassHeart(w, h, cx, cy, Color(0xFFFFF8C9), Color(0xFFF59E0B), Color(0xFF92400E))
                GiftArtKind.HYPER_CAR -> drawHyperCar(w, h, cx, cy)
                GiftArtKind.SUPERBIKE -> drawSuperbike(w, h, cx, cy)
                GiftArtKind.PRIVATE_JET -> drawPrivateJet(w, h, cx, cy)
                GiftArtKind.ROCKET -> drawGalaxyRocket(w, h, cx, cy)
                GiftArtKind.YACHT -> drawLuxuryYacht(w, h, cx, cy)
                GiftArtKind.MOON_BOAT -> drawMoonBoat(w, h, cx, cy)
                GiftArtKind.ORB -> drawCrystalOrb(w, h, cx, cy)
                GiftArtKind.LOVE_KETTLE -> drawLoveKettle(w, h, cx, cy)
                GiftArtKind.POTION -> drawGlowPotion(w, h, cx, cy)
                GiftArtKind.TREASURE_BOX -> drawTreasureBox(w, h, cx, cy)
                GiftArtKind.FIREWORKS -> drawFireworksBurst(w, h, cx, cy)
                GiftArtKind.BALLOONS -> drawBalloons(w, h, cx, cy)
                GiftArtKind.LIPSTICK -> drawLipstick(w, h, cx, cy)
                GiftArtKind.WATCH -> drawLuxuryWatch(w, h, cx, cy)
                GiftArtKind.FAN -> drawSilkFan(w, h, cx, cy)
                GiftArtKind.CREST_ANIMAL -> drawRoyalCrest(w, h, cx, cy)
                GiftArtKind.VIP_CARD -> drawVipGoldCard(w, h, cx, cy)
                GiftArtKind.BAT -> drawCricketBat(w, h, cx, cy)
                GiftArtKind.FRUIT -> drawWatermelonSlice(w, h, cx, cy)
                GiftArtKind.SCARF_BOOTS -> drawSilkScarf(w, h, cx, cy)
                GiftArtKind.MICRO_MUSIC -> drawMusicBox(w, h, cx, cy)
                GiftArtKind.MAGIC_LAMP -> drawMagicLamp(w, h, cx, cy)
                GiftArtKind.DEFAULT_GEM -> drawFacetedGem(w, h, cx, cy)
            }
            // Crisp studio top glint
            drawGiftSparkle(Offset(w * 0.80f, h * 0.20f), w * 0.08f, Color.White.copy(alpha = 0.9f))
        }
    }
}

private fun DrawScope.drawSakuraKiss(w: Float, h: Float, cx: Float, cy: Float) {
    // 5-petal luminous sakura blossom behind glossy lips
    val br = w * 0.24f
    for (i in 0 until 5) {
        val ang = (2.0 * PI * i / 5.0 - PI / 2.0).toFloat()
        val px = cx + cos(ang) * br * 0.72f
        val py = cy - h * 0.08f + sin(ang) * br * 0.72f
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF0F5), Color(0xFFFF9BB8), Color(0xFFDB2777)), Offset(px, py), br * 0.75f),
            radius = br * 0.65f,
            center = Offset(px, py)
        )
    }
    drawCircle(Color(0xFFFDE047), radius = w * 0.06f, center = Offset(cx, cy - h * 0.08f))
    // Glossy crimson-pink kiss lips
    val lips = Path().apply {
        moveTo(cx - w * 0.28f, cy + h * 0.16f)
        quadraticTo(cx - w * 0.12f, cy + h * 0.01f, cx, cy + h * 0.11f)
        quadraticTo(cx + w * 0.12f, cy + h * 0.01f, cx + w * 0.28f, cy + h * 0.16f)
        quadraticTo(cx, cy + h * 0.34f, cx - w * 0.28f, cy + h * 0.16f)
        close()
    }
    drawPath(lips, Brush.verticalGradient(listOf(Color(0xFFFF4D8D), Color(0xFFBE123C))))
    drawOval(Color.White.copy(alpha = 0.55f), Offset(cx - w * 0.11f, cy + h * 0.10f), Size(w * 0.12f, h * 0.05f))
    // Falling sakura petals
    drawCircle(Color(0xFFFFC1D6), w * 0.045f, Offset(w * 0.20f, h * 0.28f))
    drawCircle(Color(0xFFFF9BB8), w * 0.035f, Offset(w * 0.82f, h * 0.66f))
}

private fun DrawScope.drawRoyalCastle(w: Float, h: Float, cx: Float, cy: Float) {
    // Glowing moon halo behind palace
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFFF3B0).copy(0.6f), Color.Transparent), Offset(cx, h * 0.38f), w * 0.42f),
        radius = w * 0.42f, center = Offset(cx, h * 0.38f)
    )
    // Center keep & side turrets
    val gold = Brush.verticalGradient(listOf(Color(0xFFFFF8D6), Color(0xFFF5B700), Color(0xFF92400E)))
    drawRect(gold, Offset(cx - w * 0.14f, h * 0.40f), Size(w * 0.28f, h * 0.42f))
    drawRect(gold, Offset(cx - w * 0.33f, h * 0.50f), Size(w * 0.16f, h * 0.32f))
    drawRect(gold, Offset(cx + w * 0.17f, h * 0.50f), Size(w * 0.16f, h * 0.32f))
    // Spires
    listOf(Triple(cx, h * 0.14f, w * 0.17f), Triple(cx - w * 0.25f, h * 0.28f, w * 0.11f), Triple(cx + w * 0.25f, h * 0.28f, w * 0.11f)).forEach { (sx, sy, sw) ->
        val roof = Path().apply {
            moveTo(sx, sy)
            lineTo(sx - sw, if (sx == cx) h * 0.42f else h * 0.52f)
            lineTo(sx + sw, if (sx == cx) h * 0.42f else h * 0.52f)
            close()
        }
        drawPath(roof, Brush.verticalGradient(listOf(Color(0xFFFF4D8D), Color(0xFF7E22CE))))
    }
    // Arch gate
    drawRoundRect(Color(0xFF1E1B4B), Offset(cx - w * 0.08f, h * 0.62f), Size(w * 0.16f, h * 0.20f), CornerRadius(w * 0.08f, w * 0.08f))
    drawCircle(Color(0xFFFDE047), w * 0.028f, Offset(cx, h * 0.50f))
    drawCircle(Color(0xFF38BDF8), w * 0.024f, Offset(cx - w * 0.25f, h * 0.60f))
    drawCircle(Color(0xFF38BDF8), w * 0.024f, Offset(cx + w * 0.25f, h * 0.60f))
    drawGiftSparkle(Offset(w * 0.22f, h * 0.20f), w * 0.06f, Color(0xFFFFE066))
}

private fun DrawScope.drawRoseVilla(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFE4EC), Color(0xFFF472B6))), Offset(cx - w * 0.30f, h * 0.46f), Size(w * 0.60f, h * 0.34f), CornerRadius(8f, 8f))
    val roof = Path().apply {
        moveTo(cx, h * 0.20f); lineTo(cx - w * 0.38f, h * 0.48f); lineTo(cx + w * 0.38f, h * 0.48f); close()
    }
    drawPath(roof, Brush.verticalGradient(listOf(Color(0xFFE11D48), Color(0xFF881337))))
    drawRoundRect(Color(0xFFFFF8DC), Offset(cx - w * 0.09f, h * 0.58f), Size(w * 0.18f, h * 0.22f), CornerRadius(12f, 12f))
    drawCircle(Color(0xFF38BDF8), w * 0.055f, Offset(cx - w * 0.20f, h * 0.58f))
    drawCircle(Color(0xFF38BDF8), w * 0.055f, Offset(cx + w * 0.20f, h * 0.58f))
}

private fun DrawScope.drawSwirlLollipop(w: Float, h: Float, cx: Float, cy: Float) {
    // Stick
    drawLine(Color(0xFFF8FAFC), Offset(cx, cy + h * 0.08f), Offset(cx, h * 0.90f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
    val cCenter = Offset(cx, cy - h * 0.10f)
    val cr = w * 0.29f
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFFF4D8D), Color(0xFFFDE047), Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFFFF4D8D))), cr, cCenter)
    drawCircle(Color.White.copy(alpha = 0.72f), cr * 0.62f, cCenter, style = Stroke(width = w * 0.055f))
    drawCircle(Color.White.copy(alpha = 0.8f), cr * 0.28f, cCenter, style = Stroke(width = w * 0.045f))
    drawCircle(Color.White.copy(alpha = 0.65f), cr * 0.22f, Offset(cCenter.x - cr * 0.35f, cCenter.y - cr * 0.35f))
}

private fun DrawScope.drawVelvetRose(w: Float, h: Float, cx: Float, cy: Float) {
    drawLine(Color(0xFF10B981), Offset(cx, cy + h * 0.10f), Offset(cx, h * 0.88f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    drawOval(Color(0xFF059669), Offset(cx - w * 0.24f, cy + h * 0.16f), Size(w * 0.22f, h * 0.11f))
    drawOval(Color(0xFF34D399), Offset(cx + w * 0.02f, cy + h * 0.20f), Size(w * 0.22f, h * 0.11f))
    val roseCenter = Offset(cx, cy - h * 0.10f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF4D6D), Color(0xFFBE123C), Color(0xFF4C0519))), w * 0.27f, roseCenter)
    drawArc(Color(0xFFFFCCD5), 20f, 160f, false, Offset(cx - w * 0.16f, roseCenter.y - w * 0.16f), Size(w * 0.32f, w * 0.32f), style = Stroke(w * 0.036f, cap = StrokeCap.Round))
    drawArc(Color(0xFFFF8FA3), 180f, 190f, false, Offset(cx - w * 0.09f, roseCenter.y - w * 0.09f), Size(w * 0.18f, w * 0.18f), style = Stroke(w * 0.032f, cap = StrokeCap.Round))
}

private fun DrawScope.drawGlassHeart(w: Float, h: Float, cx: Float, cy: Float, hi: Color, mid: Color, deep: Color) {
    val r = w * 0.30f
    val heart = Path().apply {
        moveTo(cx, cy + r * 1.05f)
        cubicTo(cx - r * 1.45f, cy + r * 0.15f, cx - r * 1.32f, cy - r * 1.02f, cx, cy - r * 0.24f)
        cubicTo(cx + r * 1.32f, cy - r * 1.02f, cx + r * 1.45f, cy + r * 0.15f, cx, cy + r * 1.05f)
        close()
    }
    drawPath(heart, Brush.radialGradient(listOf(hi, mid, deep), Offset(cx - r * 0.25f, cy - r * 0.25f), r * 1.5f))
    drawPath(heart, Color.White.copy(0.65f), style = Stroke(w * 0.025f))
    drawOval(Color.White.copy(0.65f), Offset(cx - r * 0.62f, cy - r * 0.45f), Size(r * 0.38f, r * 0.22f))
}

private fun DrawScope.drawHyperCar(w: Float, h: Float, cx: Float, cy: Float) {
    val body = Path().apply {
        moveTo(w * 0.10f, h * 0.64f)
        lineTo(w * 0.24f, h * 0.46f)
        quadraticTo(cx, h * 0.30f, w * 0.72f, h * 0.44f)
        lineTo(w * 0.90f, h * 0.56f)
        lineTo(w * 0.88f, h * 0.68f)
        lineTo(w * 0.12f, h * 0.68f)
        close()
    }
    drawPath(body, Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFF2563EB), Color(0xFF0F172A))))
    drawPath(body, Color(0xFF7DD3FC), style = Stroke(w * 0.022f))
    drawLine(Color(0xFF67E8F9), Offset(w * 0.34f, h * 0.46f), Offset(w * 0.66f, h * 0.46f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF0F172A), w * 0.105f, Offset(w * 0.28f, h * 0.68f))
    drawCircle(Color(0xFF38BDF8), w * 0.05f, Offset(w * 0.28f, h * 0.68f))
    drawCircle(Color(0xFF0F172A), w * 0.105f, Offset(w * 0.73f, h * 0.68f))
    drawCircle(Color(0xFF38BDF8), w * 0.05f, Offset(w * 0.73f, h * 0.68f))
    drawCircle(Color(0xFFFFE066), w * 0.045f, Offset(w * 0.86f, h * 0.57f))
}

private fun DrawScope.drawSuperbike(w: Float, h: Float, cx: Float, cy: Float) {
    drawCircle(Color(0xFF0F172A), w * 0.14f, Offset(w * 0.24f, h * 0.66f))
    drawCircle(Color(0xFFEF4444), w * 0.075f, Offset(w * 0.24f, h * 0.66f))
    drawCircle(Color(0xFF0F172A), w * 0.14f, Offset(w * 0.76f, h * 0.66f))
    drawCircle(Color(0xFFEF4444), w * 0.075f, Offset(w * 0.76f, h * 0.66f))
    drawLine(Color(0xFFFF6B6B), Offset(w * 0.24f, h * 0.62f), Offset(w * 0.58f, h * 0.42f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    drawLine(Color(0xFF38BDF8), Offset(w * 0.56f, h * 0.40f), Offset(w * 0.76f, h * 0.62f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFF8DC), w * 0.04f, Offset(w * 0.72f, h * 0.46f))
}

private fun DrawScope.drawPrivateJet(w: Float, h: Float, cx: Float, cy: Float) {
    val jet = Path().apply {
        moveTo(w * 0.88f, h * 0.28f)
        lineTo(w * 0.18f, h * 0.66f)
        lineTo(w * 0.28f, h * 0.50f)
        lineTo(w * 0.54f, h * 0.40f)
        close()
    }
    val wing = Path().apply {
        moveTo(w * 0.44f, h * 0.48f); lineTo(w * 0.66f, h * 0.74f); lineTo(w * 0.54f, h * 0.76f); lineTo(w * 0.34f, h * 0.54f); close()
    }
    drawPath(wing, Brush.linearGradient(listOf(Color(0xFFFFD166), Color(0xFFB45309))))
    drawPath(jet, Brush.linearGradient(listOf(Color.White, Color(0xFFCBD5E1), Color(0xFF475569))))
    drawLine(Color(0xFF38BDF8), Offset(w * 0.12f, h * 0.72f), Offset(w * 0.34f, h * 0.58f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
}

private fun DrawScope.drawGalaxyRocket(w: Float, h: Float, cx: Float, cy: Float) {
    val flame = Path().apply {
        moveTo(cx - w * 0.09f, h * 0.68f); lineTo(cx, h * 0.92f); lineTo(cx + w * 0.09f, h * 0.68f); close()
    }
    drawPath(flame, Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF97316), Color(0xFFEF4444))))
    val body = Path().apply {
        moveTo(cx, h * 0.14f)
        quadraticTo(cx + w * 0.20f, h * 0.42f, cx + w * 0.14f, h * 0.70f)
        lineTo(cx - w * 0.14f, h * 0.70f)
        quadraticTo(cx - w * 0.20f, h * 0.42f, cx, h * 0.14f)
        close()
    }
    drawPath(body, Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFF93C5FD), Color(0xFF4F46E5))))
    drawCircle(Color(0xFF00F0FF), w * 0.075f, Offset(cx, h * 0.44f))
    drawCircle(Color.White, w * 0.075f, Offset(cx, h * 0.44f), style = Stroke(w * 0.02f))
}

private fun DrawScope.drawLuxuryYacht(w: Float, h: Float, cx: Float, cy: Float) {
    drawLine(Color(0xFF22D3EE), Offset(w * 0.10f, h * 0.74f), Offset(w * 0.90f, h * 0.74f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
    val hull = Path().apply {
        moveTo(w * 0.14f, h * 0.56f); lineTo(w * 0.88f, h * 0.56f); lineTo(w * 0.74f, h * 0.72f); lineTo(w * 0.20f, h * 0.72f); close()
    }
    drawPath(hull, Brush.verticalGradient(listOf(Color.White, Color(0xFFCBD5E1))))
    drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.28f, h * 0.42f), Size(w * 0.40f, h * 0.15f), CornerRadius(10f, 10f))
    drawLine(Color(0xFFFFD166), Offset(w * 0.22f, h * 0.58f), Offset(w * 0.80f, h * 0.58f), strokeWidth = w * 0.025f)
}

private fun DrawScope.drawMoonBoat(w: Float, h: Float, cx: Float, cy: Float) {
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF8C9), Color(0xFFFCD34D), Color(0xFFD97706))), w * 0.32f, Offset(cx, cy))
    drawCircle(Color(0xFF1F235C), w * 0.26f, Offset(cx + w * 0.12f, cy - h * 0.09f))
    drawGiftSparkle(Offset(cx + w * 0.16f, cy - h * 0.12f), w * 0.09f, Color(0xFFE0F2FE))
}

private fun DrawScope.drawCrystalOrb(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF78350F), Color(0xFFF5B700), Color(0xFF78350F))), Offset(cx - w * 0.20f, h * 0.70f), Size(w * 0.40f, h * 0.12f), CornerRadius(10f, 10f))
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF67E8F9), Color(0xFF7C3AED)), Offset(cx - w * 0.1f, cy - h * 0.12f), w * 0.38f), w * 0.29f, Offset(cx, cy - h * 0.04f))
    drawCircle(Color.White.copy(0.75f), w * 0.06f, Offset(cx - w * 0.11f, cy - h * 0.14f))
}

private fun DrawScope.drawLoveKettle(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Brush.radialGradient(listOf(Color(0xFFFFD6DF), Color(0xFFEC4899), Color(0xFF9D174D))), Offset(cx - w * 0.24f, h * 0.34f), Size(w * 0.48f, h * 0.44f), CornerRadius(w * 0.18f, w * 0.18f))
    drawArc(Color(0xFFFFD166), -180f, 180f, false, Offset(cx - w * 0.18f, h * 0.18f), Size(w * 0.36f, h * 0.28f), style = Stroke(w * 0.045f))
    drawLine(Color(0xFFFFD166), Offset(cx + w * 0.22f, h * 0.54f), Offset(w * 0.86f, h * 0.40f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFE066), w * 0.06f, Offset(cx, h * 0.31f))
}

private fun DrawScope.drawGlowPotion(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Color(0xFFD97706), Offset(cx - w * 0.08f, h * 0.18f), Size(w * 0.16f, h * 0.16f), CornerRadius(6f, 6f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFE9D5FF), Color(0xFFA855F7), Color(0xFF4C1D95))), w * 0.26f, Offset(cx, h * 0.58f))
    drawCircle(Color(0xFF67E8F9).copy(0.75f), w * 0.14f, Offset(cx, h * 0.62f))
    drawCircle(Color.White.copy(0.7f), w * 0.055f, Offset(cx - w * 0.09f, h * 0.48f))
}

private fun DrawScope.drawTreasureBox(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFB45309), Color(0xFF78350F))), Offset(w * 0.16f, h * 0.42f), Size(w * 0.68f, h * 0.38f), CornerRadius(10f, 10f))
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706))), Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.18f), CornerRadius(10f, 10f))
    drawLine(Color(0xFFFFF8C9), Offset(cx, h * 0.28f), Offset(cx, h * 0.80f), strokeWidth = w * 0.08f)
    drawCircle(Color(0xFF38BDF8), w * 0.07f, Offset(cx, h * 0.48f))
}

private fun DrawScope.drawFireworksBurst(w: Float, h: Float, cx: Float, cy: Float) {
    val cols = listOf(Color(0xFFFF4D8D), Color(0xFFFDE047), Color(0xFF00F0FF), Color(0xFFC084FC))
    for (i in 0 until 12) {
        val ang = (2.0 * PI * i / 12.0).toFloat()
        val end = Offset(cx + cos(ang) * w * 0.36f, cy + sin(ang) * h * 0.36f)
        drawLine(cols[i % cols.size], Offset(cx, cy), end, strokeWidth = w * 0.032f, cap = StrokeCap.Round)
        drawCircle(Color.White, w * 0.028f, end)
    }
    drawCircle(Color(0xFFFFF8C9), w * 0.08f, Offset(cx, cy))
}

private fun DrawScope.drawBalloons(w: Float, h: Float, cx: Float, cy: Float) {
    val b = listOf(Triple(cx - w * 0.16f, cy - h * 0.06f, Color(0xFFFF4D8D)), Triple(cx + w * 0.15f, cy - h * 0.12f, Color(0xFF38BDF8)), Triple(cx, cy + h * 0.04f, Color(0xFFFDE047)))
    b.forEach { (bx, by, col) ->
        drawLine(Color.White.copy(0.6f), Offset(bx, by + h * 0.16f), Offset(cx, h * 0.86f), strokeWidth = 1.6f)
        drawOval(Brush.radialGradient(listOf(Color.White, col), Offset(bx - w * 0.05f, by - h * 0.05f), w * 0.25f), Offset(bx - w * 0.14f, by - h * 0.16f), Size(w * 0.28f, h * 0.34f))
    }
}

private fun DrawScope.drawLipstick(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF1F2937), Color(0xFF6B7280), Color(0xFF111827))), Offset(cx - w * 0.12f, h * 0.52f), Size(w * 0.24f, h * 0.34f), CornerRadius(6f, 6f))
    drawRect(Brush.horizontalGradient(listOf(Color(0xFF78350F), Color(0xFFFDE047), Color(0xFF92400E))), Offset(cx - w * 0.10f, h * 0.42f), Size(w * 0.20f, h * 0.12f))
    val tip = Path().apply {
        moveTo(cx - w * 0.085f, h * 0.42f); lineTo(cx - w * 0.085f, h * 0.22f); lineTo(cx + w * 0.085f, h * 0.14f); lineTo(cx + w * 0.085f, h * 0.42f); close()
    }
    drawPath(tip, Brush.verticalGradient(listOf(Color(0xFFFF4D6D), Color(0xFF9F1239))))
}

private fun DrawScope.drawLuxuryWatch(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF92400E), Color(0xFFF5B700))), Offset(cx - w * 0.11f, h * 0.10f), Size(w * 0.22f, h * 0.80f), CornerRadius(8f, 8f))
    drawCircle(Color(0xFFFFD166), w * 0.24f, Offset(cx, cy))
    drawCircle(Color(0xFF0F172A), w * 0.19f, Offset(cx, cy))
    drawLine(Color(0xFF67E8F9), Offset(cx, cy), Offset(cx, cy - w * 0.12f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFFE066), Offset(cx, cy), Offset(cx + w * 0.10f, cy), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
}

private fun DrawScope.drawSilkFan(w: Float, h: Float, cx: Float, cy: Float) {
    drawArc(Brush.sweepGradient(listOf(Color(0xFFFF4D8D), Color(0xFFFDE047), Color(0xFF38BDF8), Color(0xFFFF4D8D))), 200f, 140f, true, Offset(cx - w * 0.36f, cy - h * 0.18f), Size(w * 0.72f, h * 0.72f))
    drawCircle(Color(0xFFFFD166), w * 0.055f, Offset(cx, cy + h * 0.18f))
}

private fun DrawScope.drawRoyalCrest(w: Float, h: Float, cx: Float, cy: Float) {
    val shield = Path().apply {
        moveTo(cx, h * 0.16f); lineTo(w * 0.78f, h * 0.30f); lineTo(w * 0.70f, h * 0.66f); lineTo(cx, h * 0.86f); lineTo(w * 0.30f, h * 0.66f); lineTo(w * 0.22f, h * 0.30f); close()
    }
    drawPath(shield, Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706), Color(0xFF78350F))))
    drawPath(shield, Color.White.copy(0.6f), style = Stroke(w * 0.025f))
    drawGiftSparkle(Offset(cx, h * 0.48f), w * 0.16f, Color(0xFFFFF8DC))
}

private fun DrawScope.drawVipGoldCard(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706), Color(0xFF92400E))), Offset(w * 0.12f, h * 0.26f), Size(w * 0.76f, h * 0.48f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF1F163D), Offset(w * 0.22f, h * 0.44f), Size(w * 0.18f, h * 0.14f), CornerRadius(6f, 6f))
    drawLine(Color.White.copy(0.65f), Offset(w * 0.48f, h * 0.56f), Offset(w * 0.78f, h * 0.56f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCricketBat(w: Float, h: Float, cx: Float, cy: Float) {
    drawLine(Color(0xFF1E293B), Offset(w * 0.74f, h * 0.18f), Offset(w * 0.54f, h * 0.38f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    drawLine(Brush.linearGradient(listOf(Color(0xFFFDE68A), Color(0xFFD97706))), Offset(w * 0.54f, h * 0.38f), Offset(w * 0.24f, h * 0.72f), strokeWidth = w * 0.19f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFEF4444), w * 0.095f, Offset(w * 0.72f, h * 0.68f))
}

private fun DrawScope.drawWatermelonSlice(w: Float, h: Float, cx: Float, cy: Float) {
    drawArc(Color(0xFF10B981), 0f, 180f, true, Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.56f))
    drawArc(Color(0xFFF43F5E), 0f, 180f, true, Offset(w * 0.20f, h * 0.24f), Size(w * 0.60f, h * 0.46f))
    listOf(Offset(cx - w * 0.12f, h * 0.56f), Offset(cx, h * 0.62f), Offset(cx + w * 0.12f, h * 0.56f)).forEach {
        drawCircle(Color(0xFF1F2937), w * 0.025f, it)
    }
}

private fun DrawScope.drawSilkScarf(w: Float, h: Float, cx: Float, cy: Float) {
    val s = Path().apply {
        moveTo(w * 0.20f, h * 0.34f); quadraticTo(cx, h * 0.18f, w * 0.80f, h * 0.36f)
        quadraticTo(w * 0.70f, h * 0.58f, cx, h * 0.48f); lineTo(w * 0.34f, h * 0.84f)
        lineTo(w * 0.20f, h * 0.78f); lineTo(w * 0.32f, h * 0.48f); close()
    }
    drawPath(s, Brush.linearGradient(listOf(Color(0xFFFF75A0), Color(0xFFF59E0B), Color(0xFF9333EA))))
}

private fun DrawScope.drawMusicBox(w: Float, h: Float, cx: Float, cy: Float) {
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFC084FC), Color(0xFF6D28D9))), Offset(w * 0.18f, h * 0.42f), Size(w * 0.64f, h * 0.38f), CornerRadius(10f, 10f))
    drawCircle(Color(0xFFFDE047), w * 0.09f, Offset(cx - w * 0.08f, h * 0.30f))
    drawLine(Color(0xFFFDE047), Offset(cx, h * 0.30f), Offset(cx, h * 0.14f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFDE047), Offset(cx, h * 0.14f), Offset(cx + w * 0.12f, h * 0.19f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
}

private fun DrawScope.drawMagicLamp(w: Float, h: Float, cx: Float, cy: Float) {
    drawOval(Brush.verticalGradient(listOf(Color(0xFFFFF8C9), Color(0xFFF59E0B), Color(0xFF92400E))), Offset(w * 0.20f, h * 0.48f), Size(w * 0.56f, h * 0.28f))
    drawLine(Color(0xFFF5B700), Offset(w * 0.72f, h * 0.56f), Offset(w * 0.88f, h * 0.38f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF67E8F9).copy(0.6f), w * 0.12f, Offset(w * 0.84f, h * 0.26f))
    drawRect(Color(0xFFB45309), Offset(cx - w * 0.14f, h * 0.76f), Size(w * 0.28f, h * 0.08f))
}

private fun DrawScope.drawFacetedGem(w: Float, h: Float, cx: Float, cy: Float) {
    val dia = Path().apply {
        moveTo(cx - w * 0.18f, h * 0.24f); lineTo(cx + w * 0.18f, h * 0.24f)
        lineTo(w * 0.84f, h * 0.46f); lineTo(cx, h * 0.82f); lineTo(w * 0.16f, h * 0.46f); close()
    }
    drawPath(dia, Brush.linearGradient(listOf(Color.White, Color(0xFF38BDF8), Color(0xFF7C3AED))))
    drawPath(dia, Color.White.copy(0.85f), style = Stroke(w * 0.025f, join = StrokeJoin.Round))
}

private fun DrawScope.drawGiftSparkle(center: Offset, size: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y - size)
        quadraticTo(center.x + size * 0.18f, center.y - size * 0.18f, center.x + size, center.y)
        quadraticTo(center.x + size * 0.18f, center.y + size * 0.18f, center.x, center.y + size)
        quadraticTo(center.x - size * 0.18f, center.y + size * 0.18f, center.x - size, center.y)
        quadraticTo(center.x - size * 0.18f, center.y - size * 0.18f, center.x, center.y - size)
        close()
    }
    drawPath(p, color)
}
