package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.data.BffSlotItem
import com.example.data.SocialCatalog
import com.example.data.UserAccount
import com.example.data.ZyroBadgeSpec
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate

@Composable
fun BadgesScreenDialog(
    account: UserAccount,
    wornBadgeIds: Set<String>,
    onToggleWear: (String) -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var tabIdx by remember { mutableIntStateOf(0) } // 0 = Gallery, 1 = All Badges
    var category by remember { mutableStateOf("ACHIEVEMENT") }
    var selectedBadge by remember { mutableStateOf<ZyroBadgeSpec?>(null) }

    val earnedCount = remember { SocialCatalog.badgesCatalog.count { it.earned } }
    val badgeScore = remember { SocialCatalog.badgesCatalog.filter { it.earned }.sumOf { it.points } }
    val list = remember(tabIdx, category) {
        SocialCatalog.badgesCatalog.filter {
            (tabIdx == 1 || it.earned) && it.category == category
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF3E2718), Color(0xFF21140C), Color(0xFF140B06))))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("badges_screen_dialog")
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold) }
                Text("Badge", style = MaterialTheme.typography.titleLarge, color = ChampagneGold, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                IconButton(onClick = { onToast("Earn badges by playing games, gifting, hosting rooms, and building friendships.") }) {
                    Icon(Icons.Filled.HelpOutline, contentDescription = "Badge help", tint = ChampagneGold)
                }
            }

            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Surface(
                        color = Color(0xFF2E1C11),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.2.dp, ChampagneGold.copy(0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UserAvatarCircle(account.avatarEmoji, account.customDpUri, size = 56.dp, borderColor = ChampagneGold)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(account.displayName, color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                    Text("Badges Earned: $earnedCount  ·  Score: $badgeScore", color = Color(0xFFE7D3B7), fontSize = 12.sp)
                                }
                                Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                                    Text("Progress", color = Color(0xFF21140C), fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("My Rank: No.12", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Top 3: 🥇 👑  🥈 ⭐  🥉 💎", color = Color(0xFFE7D3B7), fontSize = 11.sp)
                            }
                        }
                    }
                }
                item {
                    TabRow(selectedTabIndex = tabIdx, containerColor = Color.Transparent, contentColor = ChampagneGold) {
                        Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("Badge Gallery ($earnedCount)") })
                        Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("All Badges (${SocialCatalog.badgesCatalog.size})") })
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("ACHIEVEMENT", "GROWTH", "GAME", "GIFT")) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
                if (list.isEmpty()) {
                    item { EmptyHintCard("No badges earned in this category yet. Check All Badges to see milestones!") }
                } else {
                    items(list.chunked(3)) { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { b ->
                                val wearing = b.id in wornBadgeIds
                                Surface(
                                    color = Color(0xFF2A1910),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, if (wearing) ChampagneGold else if (b.earned) Color(0xFF8C6239) else Color(0xFF473022)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (b.earned) 1f else 0.55f)
                                        .clickable { selectedBadge = b }
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(b.emoji, fontSize = 30.sp)
                                        Text(b.name, color = Color(0xFFF5E6D3), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                        Text(if (wearing) "Worn" else if (b.earned) "+${b.points} pts" else "${b.progress}/${b.target}", fontSize = 9.sp, color = if (wearing) EmeraldPulse else ChampagneGold)
                                    }
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }

    selectedBadge?.let { b ->
        val wearing = b.id in wornBadgeIds
        AlertDialog(
            onDismissRequest = { selectedBadge = null },
            containerColor = Color(0xFF2A1910),
            title = { Text("${b.emoji} ${b.name}", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(b.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE7D3B7))
                    Text("Progress: ${b.progress}/${b.target} · Score: +${b.points}", color = ElectricCyan, fontSize = 12.sp)
                    if (b.earnedDate.isNotBlank()) Text("Earned on ${b.earnedDate}", color = EmeraldPulse, fontSize = 11.sp)
                }
            },
            confirmButton = {
                if (b.earned) {
                    Button(onClick = {
                        onToggleWear(b.id)
                        selectedBadge = null
                    }) { Text(if (wearing) "Remove" else "Wear Badge") }
                } else {
                    TextButton(onClick = { selectedBadge = null }) { Text("Close") }
                }
            },
            dismissButton = { TextButton(onClick = { selectedBadge = null }) { Text("Close") } }
        )
    }
}

@Composable
fun MyHomeCoupleDialog(
    account: UserAccount,
    partnerName: String,
    partnerAvatar: String,
    blessingCount: Long,
    marriedDays: Int,
    onSendBlessing: () -> Unit,
    onOpenBff: () -> Unit,
    onSendGift: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var sheetTab by remember { mutableIntStateOf(0) }
    var outfitIndex by remember { mutableIntStateOf(0) }
    val outfits = listOf("Royal Suit", "Star Hoodie", "Aurora Robe")

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFFFFE4EC), Color(0xFFE8E0FF), Color(0xFF1A1038))))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("my_home_couple_dialog")
        ) {
            // Top bar
            Row(modifier = Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF3A154A)) }
                Text("My Home", style = MaterialTheme.typography.titleLarge, color = Color(0xFF3A154A), fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Surface(color = Color.White.copy(alpha = 0.7f), shape = RoundedCornerShape(50)) {
                    Text("Blessing $blessingCount", color = Color(0xFFDB2777), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
                IconButton(onClick = { onSendBlessing(); onToast("Sent blessing to your home!") }) {
                    Icon(Icons.Filled.Share, contentDescription = "Send blessing", tint = Color(0xFF3A154A))
                }
            }

            if (partnerName.isNotBlank()) {
                Surface(color = Color.White.copy(alpha = 0.65f), shape = RoundedCornerShape(50), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("You and $partnerName became a couple · $marriedDays days together", fontSize = 11.sp, color = Color(0xFF6B21A8), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
            }

            // Scene with avatars
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            UserAvatarCircle(account.avatarEmoji, account.customDpUri, size = 86.dp, borderColor = ChampagneGold)
                            Text(account.displayName, color = Color(0xFF2D1247), fontWeight = FontWeight.Bold)
                            Text(outfits[outfitIndex], fontSize = 10.sp, color = Color(0xFF6B21A8))
                        }
                        if (partnerName.isNotBlank()) {
                            Text("💞", fontSize = 32.sp)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                UserAvatarCircle(partnerAvatar.ifBlank { "💖" }, "", size = 86.dp, borderColor = RoseQuartz)
                                Text(partnerName, color = Color(0xFF2D1247), fontWeight = FontWeight.Bold)
                                Text("LV3 Partner", fontSize = 10.sp, color = Color(0xFFDB2777))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { outfitIndex = (outfitIndex + 1) % outfits.size }) {
                            Text("Dress: ${outfits[outfitIndex]}")
                        }
                        Button(
                            onClick = onOpenBff,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777), contentColor = Color.White)
                        ) { Text(if (partnerName.isNotBlank()) "Intimate Space" else "Invite Partner") }
                    }
                }
            }

            // Bottom Sheet: Ring Box / Recent gifts
            Surface(color = Color(0xFF1A1038), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TabRow(selectedTabIndex = sheetTab, containerColor = Color.Transparent, contentColor = ChampagneGold) {
                        Tab(selected = sheetTab == 0, onClick = { sheetTab = 0 }, text = { Text("Ring Box") })
                        Tab(selected = sheetTab == 1, onClick = { sheetTab = 1 }, text = { Text("Recent Gifts") })
                    }
                    if (sheetTab == 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val loveLevel = ((blessingCount / 100L) + 1L).coerceAtLeast(1L)
                            val loveFrac = ((blessingCount % 100L).toFloat() / 100f).coerceIn(0f, 1f)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Love Level $loveLevel", color = RoseQuartz, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                Text("Blessing: $blessingCount pts", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            androidx.compose.material3.LinearProgressIndicator(
                                progress = { loveFrac },
                                color = RoseQuartz,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Aurora Ring", "Celestial Ring", "Starlight Ring").forEach { ring ->
                                    Surface(color = VelvetSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                        Text(ring, textAlign = TextAlign.Center, fontSize = 11.sp, color = ChampagneGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(10.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            if (partnerName.isBlank()) "Bind a partner to start tracking couple gifts here."
                            else "Recent couple gifts appear live after you send a gift.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = onSendGift,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899), contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Send Gift", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MyBffAndIntimateSpaceDialog(
    account: UserAccount,
    slots: List<BffSlotItem>,
    equippedBgId: String,
    equippedMicLinkId: String,
    equippedRingId: String,
    onUpdateDeclaration: (String) -> Unit,
    onEquipOutfit: (category: String, itemId: String) -> Unit,
    onInviteSlot: (BffSlotItem) -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf("BFF") } // BFF, INTIMATE, OUTFITS
    var outfitTab by remember { mutableStateOf("BACKGROUND") }
    var showDeclDialog by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val cpSlot = slots.firstOrNull { it.slotType == "CP" } ?: slots.first()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF42124D), Color(0xFF1F0E3B), Color(0xFF120A24))))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("my_bff_dialog")
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (mode == "BFF") onDismiss() else mode = "BFF" }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    when (mode) {
                        "INTIMATE" -> "Intimate Space"
                        "OUTFITS" -> "BFF Outfits"
                        else -> "My BFF"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                if (mode == "INTIMATE") {
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "Menu", tint = Color.White) }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(text = { Text("BFF Outfits") }, onClick = { menuOpen = false; mode = "OUTFITS" })
                            DropdownMenuItem(text = { Text("Rules") }, onClick = { menuOpen = false; onToast("Intimacy grows by gifting, chatting, sitting on mic & playing games.") })
                            DropdownMenuItem(text = { Text("Edit declaration") }, onClick = { menuOpen = false; showDeclDialog = true })
                        }
                    }
                }
            }

            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (mode) {
                    "BFF" -> {
                        item {
                            Surface(
                                color = Color(0xFF56195C),
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.5.dp, RoseQuartz),
                                modifier = Modifier.fillMaxWidth().clickable { mode = "INTIMATE" }
                            ) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                                        Text("CP LV${cpSlot.level}", color = ObsidianVoid, fontWeight = FontWeight.Black, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                        UserAvatarCircle(account.avatarEmoji, account.customDpUri, size = 56.dp, borderColor = ChampagneGold)
                                        Text("💞", fontSize = 26.sp)
                                        UserAvatarCircle(cpSlot.partnerAvatar.ifBlank { "➕" }, "", size = 56.dp, borderColor = RoseQuartz)
                                    }
                                    Text(
                                        if (cpSlot.partnerName.isNotBlank()) "Partner CP · ${cpSlot.daysTogether} days · Tap for My Home & Divorce options"
                                        else "Partner CP (3,000+ Charm + Ring) · Marriage & My Home",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        item {
                            Text(
                                "Brother / Bestie Ribbons (Friendship · 1,000+ Charm)",
                                color = ElectricCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(slots.filter { it.slotType != "CP" }, key = { it.id }) { slot ->
                            Surface(
                                color = MidnightSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, if (slot.locked) SubtleBorder else ElectricCyan.copy(0.45f)),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    when {
                                        slot.locked -> onToast("Reach higher friendship Charm or use a slot unlock item.")
                                        account.chancePoints < 1000L -> onToast("Need 1,000 Charm to bind ${slot.label} ribbon! Send gifts first.")
                                        else -> onInviteSlot(slot)
                                    }
                                }
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (slot.locked) "🔒" else if (slot.partnerAvatar.isNotBlank()) slot.partnerAvatar else "🤝", fontSize = 26.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${slot.label} Ribbon · LV${slot.level}", fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(
                                            when {
                                                slot.locked -> "Tap to unlock extra friendship ribbon slot"
                                                slot.partnerName.isNotBlank() -> "${slot.partnerName} · Friendship Bond"
                                                account.chancePoints < 1000L -> "Needs 1,000 Charm (${account.chancePoints}/1,000) · Friendship only"
                                                else -> "Empty — tap to bind a Brother/Friend ribbon"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "INTIMATE" -> {
                        item {
                            Surface(color = Color(0xFF4B1554), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                        UserAvatarCircle(account.avatarEmoji, account.customDpUri, size = 60.dp)
                                        Text("❤️", fontSize = 24.sp)
                                        UserAvatarCircle(cpSlot.partnerAvatar.ifBlank { "💖" }, "", size = 60.dp)
                                    }
                                    Text("Become CP already ${cpSlot.daysTogether} days", color = ChampagneGold, fontWeight = FontWeight.Bold)
                                    Text(cpSlot.declaration, color = Color.White.copy(0.9f), fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                    TextButton(onClick = { showDeclDialog = true }) { Text("Edit declaration", color = ElectricCyan) }
                                }
                            }
                        }
                        item {
                            val pct = (cpSlot.intimacy.toFloat() / cpSlot.nextLevelIntimacy.coerceAtLeast(1L)).coerceIn(0f, 1f)
                            Surface(color = MidnightSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("LV ${cpSlot.level} · ${cpSlot.intimacy} Intimacy", color = RoseQuartz, fontWeight = FontWeight.Bold)
                                    LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = RoseQuartz, trackColor = VelvetSlate)
                                    Text("Another ${(cpSlot.nextLevelIntimacy - cpSlot.intimacy).coerceAtLeast(0L)} Intimacy needed for LV${cpSlot.level + 1}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                        item {
                            Surface(color = MidnightSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Limited Relationship Wall", color = ChampagneGold, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("LV1 Dawn" to true, "LV3 Promise" to (cpSlot.level >= 3), "LV5 Royal" to (cpSlot.level >= 5)).forEach { (lbl, open) ->
                                            Surface(color = if (open) Color(0xFF4B1554) else VelvetSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(if (open) "🖼️" else "🔒", fontSize = 20.sp)
                                                    Text(lbl, fontSize = 10.sp, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = { onToast("BFF Chest milestone checked! Reach LV${cpSlot.level + 1} for next chest.") },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) { Text("Open BFF Chest", fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { mode = "OUTFITS" },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Open BFF Outfits", fontWeight = FontWeight.Bold) }
                        }
                    }

                    "OUTFITS" -> {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("BACKGROUND" to "Background", "MIC_LINK" to "Mic Connection", "RING" to "Ring").forEach { (key, lbl) ->
                                    FilterChip(selected = outfitTab == key, onClick = { outfitTab = key }, label = { Text(lbl) })
                                }
                            }
                        }
                        val items = SocialCatalog.bffOutfitsCatalog.filter { it.category == outfitTab }
                        items(items, key = { it.id }) { outfit ->
                            val equipped = when (outfitTab) {
                                "BACKGROUND" -> equippedBgId == outfit.id
                                "MIC_LINK" -> equippedMicLinkId == outfit.id
                                else -> equippedRingId == outfit.id
                            }
                            val unlocked = cpSlot.level >= outfit.minLevel
                            Surface(
                                color = Color(outfit.previewColorHex),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) ChampagneGold else Color.White.copy(0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(outfit.emoji, fontSize = 26.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(outfit.name, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(outfit.levelTag, color = ChampagneGold, fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = {
                                            when {
                                                outfitTab == "RING" && account.chancePoints < 3000L -> {
                                                    onToast("Need 3,000 Charm (15,000 Gold) to bind a CP Ring! Send gifts to unlock.")
                                                }
                                                unlocked -> onEquipOutfit(outfitTab, outfit.id)
                                                else -> onToast("Reach LV${outfit.minLevel} intimacy to unlock ${outfit.name}.")
                                            }
                                        },
                                        enabled = unlocked,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(
                                            when {
                                                outfit.name == "Disable" && equipped -> "Disabled"
                                                outfit.name == "Disable" -> "Tap to disable"
                                                equipped -> "Dressing"
                                                else -> "Tap to dress"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeclDialog) {
        var text by remember { mutableStateOf(cpSlot.declaration) }
        AlertDialog(
            onDismissRequest = { showDeclDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Edit Love Declaration") },
            text = {
                OutlinedTextField(value = text, onValueChange = { if (it.length <= 60) text = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = { onUpdateDeclaration(text.trim()); showDeclDialog = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showDeclDialog = false }) { Text("Cancel") } }
        )
    }
}
