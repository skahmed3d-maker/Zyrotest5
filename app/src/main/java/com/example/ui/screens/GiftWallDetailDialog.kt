package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GiftWallEntry
import com.example.data.ZyroCatalog
import com.example.data.ZyroDomainRules
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class GiftWallDisplayCard(
    val id: String,
    val giftId: String,
    val name: String,
    val count: Long,
    val unitPrice: Long,
    val goldTotal: Long,
    val stars: Int,
    val lastSenderName: String = "",
    val lastSenderShortId: String = "",
    val lastReceivedMs: Long = 0L,
    val isBadge: Boolean = false,
    val badgeEmoji: String = ""
)

private fun starsForGiftPrice(coinCost: Long): Int = when {
    coinCost >= 250_000L -> 5
    coinCost >= 20_000L -> 4
    coinCost >= 1_000L -> 3
    coinCost >= 100L -> 2
    else -> 1
}

private fun formatGiftDate(timeMs: Long): String {
    if (timeMs <= 0L) return "Recorded in Firestore"
    return runCatching {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(timeMs))
    }.getOrDefault("Recorded in Firestore")
}

/**
 * Live Firestore-backed Gift Wall screen with 3 tabs (Gift Wall / Gift Badge / Received),
 * sender short ID under each gift card, tap-to-view full detail popup (name, coin price,
 * count, sender, date), and zero fake/sample gifts.
 */
@Composable
fun GiftWallDetailDialog(
    ownerName: String,
    charmPoints: Long,
    giftWall: List<GiftWallEntry> = emptyList(),
    errorMessage: String? = null,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Gift Wall") }
    var selectedCard by remember { mutableStateOf<GiftWallDisplayCard?>(null) }
    val tabs = listOf("Gift Wall", "Gift Badge", "Received")
    val nextLevelCharm = ((charmPoints / 5000L) + 1L) * 5000L
    val progress = ((charmPoints % 5000L).toFloat() / 5000f).coerceIn(0.08f, 1f)
    val needed = (nextLevelCharm - charmPoints).coerceAtLeast(0L)

    val realGiftCards = remember(giftWall) {
        giftWall.map { entry ->
            val catalog = ZyroCatalog.resolveGiftById(entry.giftId)
            val resolvedUnit = when {
                entry.unitPrice > 0L -> entry.unitPrice
                catalog != null -> catalog.coinCost
                entry.totalCount > 0L && entry.totalGold > 0L -> entry.totalGold / entry.totalCount
                else -> 0L
            }
            val shortId = entry.lastSenderZyroId.trim()
                .ifBlank { entry.lastSenderUid.trim().take(7) }
            GiftWallDisplayCard(
                id = "gw_${entry.giftId}",
                giftId = entry.giftId,
                name = entry.giftName.ifBlank { catalog?.name ?: entry.giftId },
                count = entry.totalCount,
                unitPrice = resolvedUnit,
                goldTotal = entry.totalGold,
                stars = starsForGiftPrice(resolvedUnit),
                lastSenderName = entry.lastSenderName.trim(),
                lastSenderShortId = shortId,
                lastReceivedMs = entry.lastReceivedMs
            )
        }
    }

    val earnedBadges = remember(giftWall) {
        val list = mutableListOf<GiftWallDisplayCard>()
        if (giftWall.any { it.giftId.equals(ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID, true) }) {
            list.add(GiftWallDisplayCard("bd_zyro", ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID, "ZYRO Legend", 1, ZyroDomainRules.ZYRO_LEGENDARY_PRICE, 0, 5, isBadge = true, badgeEmoji = "👑"))
        }
        if (giftWall.any { it.giftId.equals(ZyroDomainRules.RAINBOW_LAMBORGHINI_GIFT_ID, true) || it.giftId.equals(ZyroDomainRules.LAMBORGHINI_GIFT_ID, true) }) {
            list.add(GiftWallDisplayCard("bd_lambo", ZyroDomainRules.LAMBORGHINI_GIFT_ID, "Supercar VIP", 1, 250_000L, 0, 5, isBadge = true, badgeEmoji = "🏎️"))
        }
        if (giftWall.any { it.giftId.equals(ZyroDomainRules.ROYAL_TIGER_GIFT_ID, true) }) {
            list.add(GiftWallDisplayCard("bd_tiger", ZyroDomainRules.ROYAL_TIGER_GIFT_ID, "Tiger Master", 1, 50_000L, 0, 5, isBadge = true, badgeEmoji = "🐯"))
        }
        if (giftWall.any { it.giftId.equals(ZyroDomainRules.SOVEREIGN_CROWN_GIFT_ID, true) }) {
            list.add(GiftWallDisplayCard("bd_crown", ZyroDomainRules.SOVEREIGN_CROWN_GIFT_ID, "Sovereign", 1, 1_300_000L, 0, 5, isBadge = true, badgeEmoji = "💎"))
        }
        if (giftWall.sumOf { it.totalCount } >= 10L) {
            list.add(GiftWallDisplayCard("bd_pop", "rose", "Rising Star", 1, 0L, 0, 4, isBadge = true, badgeEmoji = "🌟"))
        }
        list
    }

    val totalGifts = remember(giftWall) { giftWall.sumOf { it.totalCount } }
    val totalStars = remember(realGiftCards) { realGiftCards.sumOf { it.stars * it.count.toInt().coerceAtMost(99) } }

    val displayCards = remember(selectedTab, realGiftCards, earnedBadges) {
        when (selectedTab) {
            "Gift Badge" -> earnedBadges
            "Received" -> realGiftCards.sortedByDescending { it.lastReceivedMs }
            else -> realGiftCards.sortedByDescending { it.goldTotal }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            color = Color(0xFF100A22),
            modifier = Modifier
                .fillMaxSize()
                .testTag("gift_wall_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF28144D), Color(0xFF120B26), Color(0xFF0A0618))))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back from Gift Wall", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Gift Wall", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text(ownerName, color = Color(0xFFC5B9E8), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Surface(color = Color(0xFF2E1B5E), shape = RoundedCornerShape(50)) {
                        Text(
                            "$totalGifts Gift · $totalStars★ · ${earnedBadges.size} Badge",
                            color = StarYellow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Tabs: Gift Wall / Gift Badge / Received
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color(0xFF201040), RoundedCornerShape(50))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEach { tab ->
                        val active = selectedTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ChampagneGold else Color.Transparent)
                                .clickable { selectedTab = tab }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                tab,
                                color = if (active) Color(0xFF1A102E) else Color.White.copy(0.75f),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Charm XP Progress Card
                Surface(
                    color = Color(0xFF1D123D),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StarYellow.copy(0.45f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Charm Collection Progress", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("$charmPoints / $nextLevelCharm", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = RoseQuartz,
                            trackColor = Color(0xFF0E0820),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            if (!errorMessage.isNullOrBlank()) "Gift Wall error: $errorMessage"
                            else "Need $needed more Charm to level up · Live from Firestore",
                            color = if (!errorMessage.isNullOrBlank()) RoseQuartz else ElectricCyan,
                            fontSize = 10.sp
                        )
                    }
                }

                if (displayCards.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                Icons.Filled.CardGiftcard,
                                contentDescription = "No gifts yet",
                                tint = ChampagneGold.copy(alpha = 0.65f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                if (selectedTab == "Gift Badge") "No Gift Badges Unlocked Yet"
                                else "Abhi tak koi gift nahi mila",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                if (selectedTab == "Gift Badge") "Receive ZYRO, Lamborghini, Royal Tiger or Sovereign Crown to unlock exclusive Gift Badges."
                                else "Jab bhi koi user is ID par gift bhejega, icon, count aur sender ID ke saath yahan live dikhega.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(displayCards, key = { it.id }) { card ->
                            Surface(
                                color = Color(0xFF1C1338),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    if (card.stars >= 5) 1.5.dp else 1.dp,
                                    if (card.stars >= 5) StarYellow.copy(0.85f) else Color.White.copy(0.16f)
                                ),
                                modifier = Modifier
                                    .clickable { selectedCard = card }
                                    .testTag("gift_wall_card_${card.giftId}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        RealisticGiftVisual(
                                            giftId = card.giftId,
                                            giftName = card.name,
                                            size = 62.dp,
                                            accent = if (card.stars >= 5) ChampagneGold else ElectricCyan
                                        )
                                        if (!card.isBadge) {
                                            Surface(
                                                color = ChampagneGold,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    "×${card.count}",
                                                    color = Color(0xFF1A102E),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        card.name,
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    // Sender's short ID under every received gift
                                    Text(
                                        when {
                                            card.isBadge -> "${card.badgeEmoji} Unlocked"
                                            card.lastSenderShortId.isNotBlank() -> "ID: ${card.lastSenderShortId}"
                                            else -> if (card.goldTotal > 0L) "%,d G".format(card.goldTotal) else "Bag Gift"
                                        },
                                        color = if (card.isBadge) ElectricCyan else StarYellow,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "★".repeat(card.stars),
                                        color = Color(0xFFFFCA28),
                                        fontSize = 8.sp
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    selectedCard?.let { card ->
        AlertDialog(
            onDismissRequest = { selectedCard = null },
            containerColor = MidnightSurface,
            title = {
                Text(
                    card.name,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RealisticGiftVisual(
                        giftId = card.giftId,
                        giftName = card.name,
                        size = 86.dp,
                        accent = if (card.stars >= 5) ChampagneGold else ElectricCyan
                    )
                    Surface(
                        color = Color(0xFF1E133B),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GiftDetailRow("Gift Name", card.name, Color.White)
                            GiftDetailRow(
                                "Coin Price",
                                if (card.unitPrice > 0L) "%,d G (each)".format(card.unitPrice) else "Free / Bag Gift",
                                StarYellow
                            )
                            if (!card.isBadge) {
                                GiftDetailRow("Received Count", "×${card.count}", ElectricCyan)
                                if (card.goldTotal > 0L) {
                                    GiftDetailRow("Total Value", "%,d G".format(card.goldTotal), ChampagneGold)
                                }
                                GiftDetailRow(
                                    "Last Sender",
                                    buildString {
                                        append(card.lastSenderName.ifBlank { "Member" })
                                        if (card.lastSenderShortId.isNotBlank()) append(" (${card.lastSenderShortId})")
                                    },
                                    Color.White
                                )
                                GiftDetailRow("Date", formatGiftDate(card.lastReceivedMs), TextSecondary)
                            } else {
                                GiftDetailRow("Status", "${card.badgeEmoji} Badge Unlocked", ElectricCyan)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedCard = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A102E)),
                    modifier = Modifier.testTag("gift_wall_detail_close_button")
                ) {
                    Text("Close", fontWeight = FontWeight.Black)
                }
            }
        )
    }
}

@Composable
private fun GiftDetailRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Text(
            value,
            color = valueColor,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
