package com.example.ui.screens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Immutable
data class ChatBubbleVisualStyle(
    val id: String,
    val label: String,
    val badgeIcon: String,
    val bgBrush: Brush,
    val borderColor: Color,
    val textColor: Color,
    val tickColor: Color,
    val outgoingShape: Shape,
    val incomingShape: Shape,
    val isStylish: Boolean
)

/**
 * Resolves the equipped Chat Bubble style (from Shop or First Recharge/Bonus rewards)
 * into a rich WhatsApp-style framed bubble rendered inside MessagesScreen.
 */
fun resolveChatBubbleStyle(bubbleId: String): ChatBubbleVisualStyle {
    val outShape = RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    val inShape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    return when (bubbleId) {
        "bub_gold" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Gold Crown",
            badgeIcon = "👑",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF78350F), Color(0xFFB45309), Color(0xFF92400E))),
            borderColor = Color(0xFFFDE047),
            textColor = Color(0xFFFFFBEB),
            tickColor = Color(0xFFFDE047),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_chick" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Sunny Chick",
            badgeIcon = "🐥",
            bgBrush = Brush.linearGradient(listOf(Color(0xFFA16207), Color(0xFFCA8A04))),
            borderColor = Color(0xFFFEF08A),
            textColor = Color.White,
            tickColor = Color(0xFFFEF9C3),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_sapphire" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Sapphire Spark",
            badgeIcon = "💠",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF1D4ED8))),
            borderColor = Color(0xFF38BDF8),
            textColor = Color(0xFFF0F9FF),
            tickColor = Color(0xFF7DD3FC),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_rose_foil" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Rose Foil",
            badgeIcon = "🌹",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF881337), Color(0xFFBE123C), Color(0xFF9D174D))),
            borderColor = Color(0xFFFDA4AF),
            textColor = Color(0xFFFFF1F2),
            tickColor = Color(0xFFFDE68A),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_neon" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Neon Diamond",
            badgeIcon = "💎",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF134E4A), Color(0xFF0D9488), Color(0xFF0891B2))),
            borderColor = Color(0xFF2DD4BF),
            textColor = Color(0xFFF0FDFA),
            tickColor = Color(0xFF99F6E4),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_fire" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Fire Dragon",
            badgeIcon = "🔥",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF7F1D1D), Color(0xFFDC2626), Color(0xFFEA580C))),
            borderColor = Color(0xFFFDBA74),
            textColor = Color(0xFFFFF7ED),
            tickColor = Color(0xFFFDE047),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "rb_phantom" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Phantom",
            badgeIcon = "🟣",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF312E81), Color(0xFF5B21B6), Color(0xFF4C1D95))),
            borderColor = Color(0xFFC4B5FD),
            textColor = Color(0xFFF5F3FF),
            tickColor = Color(0xFFDDD6FE),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "rb_moon" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Starlight Moon",
            badgeIcon = "🌙",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF1E3A8A))),
            borderColor = Color(0xFFFDE68A),
            textColor = Color(0xFFFEFCE8),
            tickColor = Color(0xFFFDE047),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "rb_foxie" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Foxie Amber",
            badgeIcon = "🦊",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF7C2D12), Color(0xFFC2410C), Color(0xFFD97706))),
            borderColor = Color(0xFFFED7AA),
            textColor = Color(0xFFFFF7ED),
            tickColor = Color(0xFFFDE68A),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_zyro_royal" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "ZYRO Royal VIP",
            badgeIcon = "👑",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF3B0764), Color(0xFF6D28D9), Color(0xFFB45309))),
            borderColor = Color(0xFFFDE047),
            textColor = Color(0xFFFFFBEB),
            tickColor = Color(0xFFFDE047),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_dm_aurora" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Royal Aurora",
            badgeIcon = "🌈",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF0E7490), Color(0xFF4F46E5), Color(0xFF9333EA))),
            borderColor = Color(0xFF67E8F9),
            textColor = Color(0xFFF0F9FF),
            tickColor = Color(0xFFA5F3FC),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_dm_galaxy" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Galaxy Velvet",
            badgeIcon = "🌌",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF581C87))),
            borderColor = Color(0xFFC084FC),
            textColor = Color(0xFFF5F3FF),
            tickColor = Color(0xFFE9D5FF),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_dm_emerald" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Emerald Crown",
            badgeIcon = "💚",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF047857), Color(0xFF0F766E))),
            borderColor = Color(0xFFFDE047),
            textColor = Color(0xFFECFDF5),
            tickColor = Color(0xFFFDE047),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_dm_sakura" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Sakura Glow",
            badgeIcon = "🌸",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF831843), Color(0xFFBE185D), Color(0xFFDB2777))),
            borderColor = Color(0xFFFBCFE8),
            textColor = Color(0xFFFFF1F2),
            tickColor = Color(0xFFFCE7F3),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_dm_frost" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Diamond Frost",
            badgeIcon = "❄️",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF164E63), Color(0xFF0369A1), Color(0xFF1E40AF))),
            borderColor = Color(0xFFE0F2FE),
            textColor = Color(0xFFF0F9FF),
            tickColor = Color(0xFFBAE6FD),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        "bub_dm_ember" -> ChatBubbleVisualStyle(
            id = bubbleId,
            label = "Obsidian Ember",
            badgeIcon = "🌋",
            bgBrush = Brush.linearGradient(listOf(Color(0xFF1C1917), Color(0xFF451A03), Color(0xFF9A3412))),
            borderColor = Color(0xFFFBBF24),
            textColor = Color(0xFFFFFBEB),
            tickColor = Color(0xFFFCD34D),
            outgoingShape = outShape,
            incomingShape = inShape,
            isStylish = true
        )
        else -> {
            if (bubbleId.startsWith("vip_bub_v")) {
                val lv = VipStyleSystem.extractVipTierFromId(bubbleId).coerceIn(2, 11)
                when {
                    lv >= 8 -> ChatBubbleVisualStyle(
                        id = bubbleId,
                        label = "VIP $lv Sovereign",
                        badgeIcon = "👑",
                        bgBrush = Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFDF2F8), Color(0xFFEDE9FE))),
                        borderColor = Color(0xFFD97706),
                        textColor = Color(0xFF1E1B4B),
                        tickColor = Color(0xFFD97706),
                        outgoingShape = outShape,
                        incomingShape = inShape,
                        isStylish = true
                    )
                    lv >= 5 -> ChatBubbleVisualStyle(
                        id = bubbleId,
                        label = "VIP $lv Gold",
                        badgeIcon = "👑",
                        bgBrush = Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7), Color(0xFFFDE68A))),
                        borderColor = Color(0xFFD97706),
                        textColor = Color(0xFF451A03),
                        tickColor = Color(0xFFB45309),
                        outgoingShape = outShape,
                        incomingShape = inShape,
                        isStylish = true
                    )
                    lv >= 3 -> ChatBubbleVisualStyle(
                        id = bubbleId,
                        label = "VIP $lv Ruby",
                        badgeIcon = "💎",
                        bgBrush = Brush.linearGradient(listOf(Color(0xFFFFF1F2), Color(0xFFFFE4E6), Color(0xFFFECDD3))),
                        borderColor = Color(0xFFE11D48),
                        textColor = Color(0xFF4C0519),
                        tickColor = Color(0xFFE11D48),
                        outgoingShape = outShape,
                        incomingShape = inShape,
                        isStylish = true
                    )
                    else -> ChatBubbleVisualStyle(
                        id = bubbleId,
                        label = "VIP 2 Crimson",
                        badgeIcon = "♦️",
                        bgBrush = Brush.linearGradient(listOf(Color(0xFFFEF2F2), Color(0xFFFEE2E2))),
                        borderColor = Color(0xFFDC2626),
                        textColor = Color(0xFF450A0A),
                        tickColor = Color(0xFFDC2626),
                        outgoingShape = outShape,
                        incomingShape = inShape,
                        isStylish = true
                    )
                }
            } else {
                ChatBubbleVisualStyle(
                    id = "",
                    label = "",
                    badgeIcon = "",
                    bgBrush = Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))),
                    borderColor = Color.Transparent,
                    textColor = Color.White,
                    tickColor = Color(0xFF93C5FD),
                    outgoingShape = outShape,
                    incomingShape = inShape,
                    isStylish = false
                )
            }
        }
    }
}
