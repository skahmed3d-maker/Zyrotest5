package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized VIP Level Styling System (strictly active ONLY while VIP is unexpired):
 * - Non-VIP: Crisp Black name (#111827) on light bg / White on dark bg.
 * - VIP 1–3: Vibrant Red (#DC2626)
 * - VIP 4–5: Rich Red-Amber Transition (#EA580C / #F97316)
 * - VIP 6–8: Warm Golden Yellow (#CA8A04 on light / #FACC15 on dark)
 * - VIP 9–11: Animated Shining Bright Yellow-Gold sweep (Red -> Yellow -> Shining White-Gold)
 */
object VipStyleSystem {
    val NonVipBlackName = Color(0xFF111827)
    val LightCardWhite = Color(0xFFFFFFFF)
    val LightSurfacePearl = Color(0xFFF3F5FC)
    val LightSubtleBorder = Color(0xFFE2E8F0)
    val LightTextSecondary = Color(0xFF475569)
    val LightTextMuted = Color(0xFF64748B)

    fun clampedLevel(level: Int): Int = level.coerceIn(1, 11)

    fun autoEntranceIdForVip(isVipActive: Boolean, vipLevel: Int): String {
        if (!isVipActive) return ""
        val lv = clampedLevel(vipLevel)
        return if (lv >= 2) "vip_ent_v$lv" else ""
    }

    fun autoBubbleIdForVip(isVipActive: Boolean, vipLevel: Int): String {
        if (!isVipActive) return ""
        val lv = clampedLevel(vipLevel)
        return if (lv >= 2) "vip_bub_v$lv" else ""
    }

    fun isVipEntranceId(id: String): Boolean = id.startsWith("vip_ent_v")
    fun isVipBubbleId(id: String): Boolean = id.startsWith("vip_bub_v")

    fun extractVipTierFromId(id: String): Int {
        val raw = when {
            id.startsWith("vip_ent_v") -> id.removePrefix("vip_ent_v")
            id.startsWith("vip_bub_v") -> id.removePrefix("vip_bub_v")
            else -> ""
        }
        return raw.toIntOrNull()?.coerceIn(1, 11) ?: 0
    }

    /**
     * Returns the display color for any user's name.
     * Non-VIP users ALWAYS use crisp Black (#111827) when rendered on light backgrounds.
     */
    fun nameColor(isVipActive: Boolean, vipLevel: Int, onLightBg: Boolean = true): Color {
        if (!isVipActive) return if (onLightBg) NonVipBlackName else Color.White
        val lv = clampedLevel(vipLevel)
        return when {
            lv <= 3 -> if (onLightBg) Color(0xFFDC2626) else Color(0xFFEF4444) // Red (VIP 1–3)
            lv <= 5 -> if (onLightBg) Color(0xFFEA580C) else Color(0xFFFB923C) // Red-to-Gold Transition (VIP 4–5)
            lv <= 8 -> if (onLightBg) Color(0xFFCA8A04) else Color(0xFFFACC15) // Golden Yellow (VIP 6–8)
            else -> Color(0xFFFACC15) // Fallback for animated shining yellow-gold (VIP 9–11)
        }
    }

    fun isShiningTier(isVipActive: Boolean, vipLevel: Int): Boolean =
        isVipActive && clampedLevel(vipLevel) >= 9

    fun badgeBgBrush(vipLevel: Int): Brush {
        val lv = clampedLevel(vipLevel)
        return when {
            lv >= 8 -> Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFFF59E0B)))
            lv >= 5 -> Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFFF59E0B), Color(0xFFFDE047)))
            lv >= 3 -> Brush.horizontalGradient(listOf(Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFFFB7185)))
            else -> Brush.horizontalGradient(listOf(Color(0xFF991B1B), Color(0xFFDC2626)))
        }
    }

    fun badgeContentColor(vipLevel: Int): Color {
        val lv = clampedLevel(vipLevel)
        return if (lv in 5..7) Color(0xFF281400) else Color.White
    }
}

/**
 * Renders a user's display name with strict VIP tier coloring:
 * - Non-VIP -> Crisp Black
 * - VIP 1–2 -> Red
 * - VIP 3–4 -> Ruby Crimson
 * - VIP 5–7 -> Royal Gold
 * - VIP 8–11 -> Live Animated Shining Gold-Rainbow Sweep
 */
@Composable
fun VipDisplayNameText(
    name: String,
    isVipActive: Boolean,
    vipLevel: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight = FontWeight.Bold,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    onLightBg: Boolean = true
) {
    if (VipStyleSystem.isShiningTier(isVipActive, vipLevel)) {
        val transition = rememberInfiniteTransition(label = "vip_shining_name")
        val shift by transition.animateFloat(
            initialValue = 0f,
            targetValue = 320f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vip_name_shift"
        )
        val shiningBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFEF4444),
                Color(0xFFFACC15),
                Color(0xFFFEF08A),
                Color(0xFFFFFFFF),
                Color(0xFFFDE047),
                Color(0xFFEF4444)
            ),
            start = Offset(shift - 180f, 0f),
            end = Offset(shift + 180f, 40f)
        )
        Text(
            text = name,
            style = style.copy(brush = shiningBrush, fontWeight = FontWeight.ExtraBold),
            fontSize = fontSize,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier
        )
    } else {
        Text(
            text = name,
            style = style,
            color = VipStyleSystem.nameColor(isVipActive, vipLevel, onLightBg = onLightBg),
            fontSize = fontSize,
            fontWeight = if (isVipActive) FontWeight.ExtraBold else fontWeight,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier
        )
    }
}

/**
 * Compact styled VIP Level tag pill (`VIP 3` / `V3`) shown beside Star/Diamond/Crown level badges.
 * Strictly hidden whenever VIP is inactive or expired.
 */
@Composable
fun VipLevelTagPill(
    isVipActive: Boolean,
    vipLevel: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showFullPrefix: Boolean = true
) {
    if (!isVipActive) return
    val lv = VipStyleSystem.clampedLevel(vipLevel)
    val contentColor = VipStyleSystem.badgeContentColor(lv)
    val icon = if (lv >= 5) Icons.Filled.WorkspacePremium else Icons.Filled.Diamond
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            width = 1.dp,
            color = if (lv >= 5) Color(0xFFFDE047) else Color.White.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(VipStyleSystem.badgeBgBrush(lv))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 7.dp,
                vertical = if (compact) 1.dp else 2.5.dp
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "VIP level $lv",
                tint = contentColor,
                modifier = Modifier.size(if (compact) 10.dp else 12.dp)
            )
            Text(
                text = if (showFullPrefix && !compact) "VIP $lv" else "V$lv",
                color = contentColor,
                fontSize = if (compact) 8.5.sp else 10.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
