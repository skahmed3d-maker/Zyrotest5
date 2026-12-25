package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RoomDoc
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow

private data class RoomLevelSpec(
    val level: Int,
    val exp: String,
    val members: String,
    val admins: String,
    val coOwners: String,
    val recCards: String,
    val background: String,
    val guestSeatsLabel: String
)

private val roomLevelSpecs = listOf(
    RoomLevelSpec(1, "-", "1k", "3", "-", "2", "-", "✗"),
    RoomLevelSpec(2, "8k", "2k", "4", "-", "2", "Club", "✗"),
    RoomLevelSpec(3, "30k", "3k", "5", "-", "2", "-", "✗"),
    RoomLevelSpec(4, "100k", "5k", "6", "-", "2", "Secret Kingdom", "✗"),
    RoomLevelSpec(5, "300k", "7k", "7", "1", "3", "-", "✗"),
    RoomLevelSpec(6, "800k", "10k", "8", "1", "3", "Stars of a different world", "✗ (+2 Small)"),
    RoomLevelSpec(7, "2000k", "20k", "9", "1", "4", "-", "✓ (+4 Small)"),
    RoomLevelSpec(8, "4800k", "30k", "10", "2", "4", "Future City", "✓ (+6 Small)"),
    RoomLevelSpec(9, "11000k", "40k", "12", "2", "5", "-", "✓ (+6 Small)"),
    RoomLevelSpec(10, "24000k", "50k", "15", "2", "5", "Custom background", "✓ (+6 Small)")
)

/**
 * Full Room "Levels of Advance" modal (Lv.1 - Lv.10)
 * Tasks Today + exact Level Explanation comparison table.
 */
@Composable
fun RoomLevelsOfAdvanceDialog(
    room: RoomDoc,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf("Level Explanation") }
    val currentLvl = room.level.toInt().coerceIn(1, 10)
    val nextThreshold = ZyroCatalog.roomLevelThresholds.getOrNull(currentLvl) ?: 24_000_000L
    val prevThreshold = ZyroCatalog.roomLevelThresholds.getOrNull((currentLvl - 1).coerceAtLeast(0)) ?: 0L
    val progress = ((room.points - prevThreshold).toFloat() / (nextThreshold - prevThreshold).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(1.5.dp, Brush.linearGradient(listOf(StarYellow, ElectricCyan)), RoundedCornerShape(28.dp))
                .testTag("room_levels_of_advance_dialog"),
            color = Color(0xFF120B2A),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF281859), Color(0xFF120B2A))))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Levels of Advancement", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close levels", tint = Color.White)
                    }
                }

                // Glowing Room Level Crest Card
                Surface(
                    color = Color(0xFF1E1340),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, ElectricCyan.copy(0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .background(
                                    Brush.radialGradient(listOf(ElectricCyan.copy(0.55f), Color.Transparent)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = Color(0xFF1B88E5),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(2.dp, StarYellow)
                            ) {
                                Text(
                                    "$currentLvl",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Lv.$currentLvl", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("${room.points} / $nextThreshold EXP", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("Lv.${(currentLvl + 1).coerceAtMost(10)}", color = Color(0xFFC5B9E8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = ElectricCyan,
                            trackColor = Color(0xFF0E0820),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                // Tabs: Tasks Today / Level Explanation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF201040), RoundedCornerShape(50))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Tasks Today", "Level Explanation").forEach { tab ->
                        val active = activeTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ChampagneGold else Color.Transparent)
                                .clickable { activeTab = tab }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                tab,
                                color = if (active) Color(0xFF1A0E38) else Color.White.copy(0.75f),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                if (activeTab == "Tasks Today") {
                    Surface(color = Color(0xFF1E1340), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Play Voice Room", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("5 Minutes / 5 EXP (Double for VIP)", color = EmeraldPulse, fontSize = 11.sp)
                                }
                                Text("Live Sync", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Send Gifts or Red Packets", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("10 Gold / 1 EXP • Max 55k EXP daily cap", color = ElectricCyan, fontSize = 11.sp)
                                }
                                Text("Active", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Text(
                                "1. Room EXP updates automatically on verified gifts & active sessions.\n2. Locked live backgrounds unlock immediately upon leveling up.",
                                color = Color(0xFFB3A6D6),
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Color(0xFF2D1C5E), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableCell("Levels", 50, true, StarYellow)
                            TableCell("EXP", 68, true, StarYellow)
                            TableCell("Members", 66, true, StarYellow)
                            TableCell("Admins", 54, true, StarYellow)
                            TableCell("Co-Owners", 68, true, StarYellow)
                            TableCell("Rec Card", 60, true, StarYellow)
                            TableCell("Voice Room Background", 162, true, StarYellow)
                            TableCell("Guest seat", 68, true, StarYellow)
                        }
                        roomLevelSpecs.forEach { spec ->
                            val isCurrent = spec.level == currentLvl
                            Row(
                                modifier = Modifier
                                    .background(if (isCurrent) Color(0xFF3A2478) else Color(0xFF1A1136))
                                    .border(if (isCurrent) 1.dp else 0.dp, if (isCurrent) StarYellow else Color.Transparent)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TableCell("Lv.${spec.level}", 50, true, if (isCurrent) StarYellow else ElectricCyan)
                                TableCell(spec.exp, 68, false, Color.White)
                                TableCell(spec.members, 66, false, Color.White)
                                TableCell(spec.admins, 54, false, EmeraldPulse)
                                TableCell(spec.coOwners, 68, false, Color(0xFFD6CEEE))
                                TableCell(spec.recCards, 60, false, StarYellow)
                                TableCell(spec.background, 162, false, if (spec.level >= 6) ElectricCyan else Color.White)
                                TableCell(spec.guestSeatsLabel, 68, true, if (spec.level >= 6) EmeraldPulse else RoseQuartz)
                            }
                        }
                    }
                    Text(
                        "Co-owner is not available in family rooms (More Level Privileges to Come). Extra small bottom guest seats unlock at Lv.6 (+2), Lv.7 (+4 total), and Lv.8+ (+6 total).",
                        color = Color(0xFFB3A6D6),
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TableCell(text: String, widthDp: Int, bold: Boolean, color: Color) {
    Text(
        text = text,
        color = color,
        fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium,
        fontSize = 11.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(widthDp.dp).padding(horizontal = 2.dp)
    )
}

/**
 * Part 3 Video (00:34 - 00:44): Sleek Dark-Glass Room More Control Sheet
 * Room mode selector (Normal / Auction / Video / Games), Room Tag selector, and Function Icon Grid.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomMoreControlSheetDialog(
    room: RoomDoc,
    isOwner: Boolean,
    onSelectModeConfirmed: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenPk: () -> Unit = {},
    onInviteFans: () -> Unit,
    onUseDoubleCard: () -> Unit,
    onOpenReport: () -> Unit,
    onExit: () -> Unit,
    onToggleHighQualityAudio: ((Boolean) -> Unit)? = null,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pendingMode by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf("Music") }
    var giftSoundsOn by remember { mutableStateOf(true) }
    var giftEffectsOn by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .clip(RoundedCornerShape(28.dp))
                .border(1.2.dp, ChampagneGold.copy(0.55f), RoundedCornerShape(28.dp))
                .testTag("room_more_control_sheet"),
            color = Color(0xFF130D26),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF211447), Color(0xFF100920))))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Room Controls", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close controls", tint = Color.White)
                    }
                }

                // Room Mode Selector (WePlay 00:35)
                if (isOwner) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Room mode", color = Color(0xFFC5B9E8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple("VOICE", "Normal", Icons.Default.Mic),
                                Triple("ACTION", "Auction", Icons.Default.Gavel),
                                Triple("VIDEO", "Video", Icons.Default.PlayCircle),
                                Triple("GAME", "Games", Icons.Default.SportsEsports)
                            ).forEach { (cat, label, icon) ->
                                val active = room.category == cat
                                Surface(
                                    color = if (active) Color(0xFF2E3B78) else Color(0xFF1E143D),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) ElectricCyan else Color.White.copy(0.14f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (cat == "GAME") {
                                                onDismiss()
                                                onSelectModeConfirmed("GAME")
                                            } else if (!active) {
                                                pendingMode = cat
                                            }
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(icon, contentDescription = label, tint = if (active) ElectricCyan else StarYellow, modifier = Modifier.size(22.dp))
                                        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }

                    // Room Tag Chips
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Friends", "Music", "Game", "Talk", "Birthday").forEach { tag ->
                            val active = selectedTag == tag
                            Surface(
                                color = if (active) Color(0xFF2A4C8C) else Color(0xFF1E143D),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (active) ElectricCyan else Color.White.copy(0.16f)),
                                modifier = Modifier.clickable {
                                    selectedTag = tag
                                    onToast("Room tag set to $tag")
                                }
                            ) {
                                Text(tag, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        }
                    }
                }

                // Room Function Grid (WePlay 00:36)
                Text("Room function", color = Color(0xFFC5B9E8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val gridItems: List<Triple<ImageVector, String, () -> Unit>> = buildList {
                    add(Triple(Icons.Default.PersonAdd, "Invite", { onDismiss(); onInviteFans() }))
                    add(Triple(Icons.Default.MusicNote, if (giftSoundsOn) "Gift Sound" else "Sound Off", { giftSoundsOn = !giftSoundsOn; onToast(if (giftSoundsOn) "Gift sounds ON" else "Gift sounds muted") }))
                    add(Triple(Icons.Default.Flag, "Report", { onDismiss(); onOpenReport() }))
                    add(Triple(Icons.AutoMirrored.Filled.ExitToApp, "Exit", { onDismiss(); onExit() }))
                    add(Triple(Icons.Default.Settings, "Settings", { onDismiss(); onOpenSettings() }))
                    if (room.permanent) {
                        add(Triple(Icons.Default.Star, "Room Levels", { onDismiss(); onOpenLevels() }))
                    }
                    add(Triple(Icons.Default.Groups, "Rally Fans", { onDismiss(); onInviteFans() }))
                    add(Triple(Icons.Default.CardGiftcard, if (giftEffectsOn) "Gift FX ON" else "Gift FX OFF", { giftEffectsOn = !giftEffectsOn; onToast(if (giftEffectsOn) "Gift animations ON" else "Gift animations reduced") }))
                    if (room.permanent) {
                        add(Triple(Icons.Default.GraphicEq, "2× Card", { onDismiss(); onUseDoubleCard() }))
                    }
                    if (room.permanent && isOwner && onToggleHighQualityAudio != null) {
                        val hqNow = room.highQualityAudio
                        add(Triple(Icons.Default.GraphicEq, if (hqNow) "HQ ON" else "HQ OFF", {
                            onDismiss()
                            onToggleHighQualityAudio(!hqNow)
                        }))
                    }
                    add(Triple(Icons.AutoMirrored.Filled.VolumeUp, "Music", { onDismiss(); onOpenMusic() }))
                    if (room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)) {
                        add(Triple(Icons.Default.AutoAwesome, "PK Battle", { onDismiss(); onOpenPk() }))
                    }
                }
                gridItems.chunked(4).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { (icon, label, action) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { action() }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface(
                                    color = if (label == "Exit") CrimsonAlert.copy(0.22f) else Color(0xFF23164A),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(icon, contentDescription = label, tint = if (label == "Exit") CrimsonAlert else Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Text(label, color = Color(0xFFD6CEEE), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    pendingMode?.let { targetCat ->
        AlertDialog(
            onDismissRequest = { pendingMode = null },
            containerColor = Color(0xFF1D133D),
            title = { Text("Switch Room Mode?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "By switching the mode all the players using the mic will stand up. Switch it anyway?",
                    color = Color(0xFFD6CEEE),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingMode = null
                        onDismiss()
                        onSelectModeConfirmed(targetCat)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF10172B))
                ) { Text("Confirm", fontWeight = FontWeight.ExtraBold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingMode = null }) { Text("Cancel", color = StarYellow) }
            }
        )
    }
}

/**
 * Part 3 Video (01:12 - 01:15): Choose Game & Mode Sheet inside Voice Room
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameModePickerSheetDialog(
    currentGame: String,
    currentMode: String,
    onConfirm: (game: String, mode: String) -> Unit,
    onDismiss: () -> Unit
) {
    var chosenGame by remember { mutableStateOf(currentGame.ifBlank { "Ludo" }) }
    var chosenMode by remember { mutableStateOf(currentMode.ifBlank { "FREE" }) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF1A1138),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, ElectricCyan.copy(0.6f)),
            modifier = Modifier.fillMaxWidth().testTag("game_mode_picker_dialog")
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Please select a game", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Jakaro" to "🃏", "My Card" to "♠️", "Ludo" to "🎲").forEach { (g, emoji) ->
                        val active = chosenGame == g
                        Surface(
                            color = if (active) Color(0xFF2B3E7E) else Color(0xFF26184E),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) StarYellow else Color.White.copy(0.15f)),
                            modifier = Modifier.weight(1f).clickable { chosenGame = g }
                        ) {
                            Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(emoji, fontSize = 26.sp)
                                Text(g, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Text("Please select a mode", color = Color(0xFFC5B9E8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("FREE" to "Classic Free", "JUNIOR_10" to "Junior 10 Gold", "MEDIUM_50" to "Medium 50 Gold").forEach { (m, label) ->
                        val active = chosenMode == m
                        Surface(
                            color = if (active) ChampagneGold else Color(0xFF26184E),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable { chosenMode = m }
                        ) {
                            Text(
                                label,
                                color = if (active) Color(0xFF1A1033) else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                Text(
                    "By switching the mode all the players using the mic will stand up. Switch it anyway?",
                    color = Color(0xFFB3A6D6),
                    fontSize = 11.sp
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Cancel", color = Color.White)
                    }
                    Button(
                        onClick = {
                            onConfirm(chosenGame, chosenMode)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0E172E)),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Confirm", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
