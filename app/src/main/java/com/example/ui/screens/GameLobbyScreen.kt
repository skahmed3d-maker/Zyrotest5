package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameLobbyMode
import com.example.data.SocialCatalog
import com.example.data.UserAccount
import com.example.data.ZyroGameCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import kotlinx.coroutines.delay

@Composable
fun ZyroGameLobbyDialog(
    account: UserAccount,
    game: ZyroGameCard,
    totalMatches: Int = 19,
    wins: Int = 8,
    rankTier: String = "Iron V",
    rankStars: Int = 3,
    onOpenRecharge: () -> Unit,
    onMatchFinished: (won: Boolean, coinDelta: Long) -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var stage by remember { mutableStateOf("LOBBY") } // LOBBY, LOADING, MATCHING, TABLE, RESULT
    var selectedMode by remember { mutableStateOf(SocialCatalog.gameLobbyModes.first()) }
    var matchSeconds by remember { mutableIntStateOf(0) }
    var micOn by remember { mutableStateOf(false) }
    var showLowCoinPopup by remember { mutableStateOf(false) }
    var showRoomCodeDialog by remember { mutableStateOf(false) }
    var hand by remember { mutableStateOf(listOf("🔴 7", "🔵 3", "🟢 Skip", "🟡 +2", "🔴 9")) }
    var centerCard by remember { mutableStateOf("🔴 4") }
    var wonMatch by remember { mutableStateOf(true) }
    var quickToast by remember { mutableStateOf<String?>(null) }
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(stage) {
        when (stage) {
            "LOADING" -> {
                delay(700L)
                matchSeconds = 0
                stage = "MATCHING"
            }
            "MATCHING" -> {
                while (stage == "MATCHING" && matchSeconds < 5) {
                    delay(1000L)
                    matchSeconds += 1
                }
                if (stage == "MATCHING") stage = "TABLE"
            }
        }
    }

    LaunchedEffect(quickToast) {
        if (quickToast != null) {
            delay(2000L)
            quickToast = null
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        when (stage) {
            "LOADING" -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(game.emoji, fontSize = 58.sp)
                        Text(game.name, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF1A1038))
                        CircularProgressIndicator(color = Color(0xFF6B21A8))
                        Text("Loading...", color = Color(0xFF64748B))
                        Spacer(Modifier.height(32.dp))
                        Text("ZYRO ARENA", fontWeight = FontWeight.Black, letterSpacing = 4.sp, color = Color(0xFF94A3B8))
                    }
                }
            }

            "MATCHING" -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(game.colorStartHex), Color(0xFF130B2C))))
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { stage = "LOBBY" }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cancel match", tint = Color.White)
                            }
                            Text(selectedMode.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clickable {
                                    onToast("Matching continues in background")
                                    stage = "LOBBY"
                                }
                                .testTag("game_match_hide_btn")
                        ) {
                            Text("Hide", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (matchSeconds >= 4) "Match succeeded!" else "Matching...",
                        color = ChampagneGold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("00:${"%02d".format(matchSeconds)}  ·  Expected time 00:07", color = Color.White.copy(0.8f), fontSize = 12.sp)
                    Spacer(Modifier.height(28.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        MatchSlot(account.avatarEmoji, "${account.displayName} ♂")
                        Text("VS", color = ChampagneGold, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        MatchSlot(if (matchSeconds >= 2) "🦊" else "?", if (matchSeconds >= 2) "Raza ♂" else "Empty")
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        MatchSlot(if (matchSeconds >= 3) "🐼" else "?", if (matchSeconds >= 3) "Amina ♀" else "Empty")
                        MatchSlot(if (matchSeconds >= 4) "🦁" else "?", if (matchSeconds >= 4) "Zain ♂" else "Empty")
                    }
                    Spacer(Modifier.weight(1f))
                }
            }

            "TABLE" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.radialGradient(listOf(Color(0xFF15803D), Color(0xFF064E3B), Color(0xFF052E16))))
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .testTag("game_table_screen")
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(onClick = { showExitConfirm = true }, modifier = Modifier.testTag("game_table_menu_btn")) { Text("Menu", color = Color.White) }
                        Surface(color = Color.Black.copy(0.4f), shape = RoundedCornerShape(50)) {
                            Text("04:57", color = ChampagneGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp))
                        }
                        Text("${game.name}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // Opponents around table
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 74.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TableOpponent("🦊", "Raza", 4)
                        TableOpponent("🐼", "Amina", 3)
                        TableOpponent("🦁", "Zain", 5)
                    }

                    // Center card & draw pile
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color(0xFF1E293B),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(2.dp, ChampagneGold),
                                modifier = Modifier.size(64.dp, 88.dp).clickable {
                                    hand = hand + listOf("🟢 5", "🟡 8", "🔵 2").random()
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("DRAW", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                }
                            }
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(2.dp, RoseQuartz),
                                modifier = Modifier.size(64.dp, 88.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(centerCard, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF111827))
                                }
                            }
                        }
                        if (hand.size == 1) {
                            Button(
                                onClick = { quickToast = "LAST CARD called!" },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid)
                            ) { Text("LAST!", fontWeight = FontWeight.Black) }
                        }
                        quickToast?.let { msg ->
                            Surface(color = Color.Black.copy(0.75f), shape = RoundedCornerShape(50)) {
                                Text(msg, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                            }
                        }
                    }

                    // My fanned hand + controls
                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            hand.forEachIndexed { idx, card ->
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, ChampagneGold),
                                    modifier = Modifier.size(58.dp, 80.dp).clickable {
                                        centerCard = card
                                        hand = hand.toMutableList().apply { removeAt(idx) }
                                        if (hand.isEmpty()) {
                                            wonMatch = true
                                            val delta = selectedMode.entryFee.coerceAtLeast(25L)
                                            onMatchFinished(true, delta)
                                            stage = "RESULT"
                                        }
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(card, fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF111827))
                                    }
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row {
                                IconButton(onClick = { onToast("Table speaker toggled") }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "Speaker", tint = Color.White)
                                }
                                IconButton(onClick = { micOn = !micOn }) {
                                    Icon(if (micOn) Icons.Filled.Mic else Icons.Filled.MicOff, contentDescription = "Mic", tint = if (micOn) EmeraldPulse else Color.White)
                                }
                            }
                            TextButton(onClick = { quickToast = "Reconnecting check: connection healthy" }) {
                                Text("Notifications muted (1m)", color = Color.White.copy(0.7f), fontSize = 10.sp)
                            }
                            IconButton(onClick = { quickToast = "Quick chat: Good luck!" }) {
                                Icon(Icons.Filled.ChatBubble, contentDescription = "Quick chat", tint = ChampagneGold)
                            }
                        }
                    }
                }
            }

            "RESULT" -> {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF140D2A)), contentAlignment = Alignment.Center) {
                    Surface(color = MidnightSurface, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.5.dp, ChampagneGold), modifier = Modifier.fillMaxWidth(0.88f)) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (wonMatch) "🏆 Victory!" else "Good Match!", fontSize = 26.sp, fontWeight = FontWeight.Black, color = ChampagneGold)
                            Text("Coins: +${selectedMode.entryFee.coerceAtLeast(25L)} G  ·  Rank: $rankTier +1⭐", color = EmeraldPulse, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = { stage = "LOBBY" }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Exit") }
                                Button(
                                    onClick = {
                                        hand = listOf("🔴 7", "🔵 3", "🟢 Skip", "🟡 +2", "🔴 9")
                                        stage = "LOADING"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) { Text("Play Again", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }

            else -> {
                // LOBBY
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(game.colorStartHex), Color(game.colorEndHex), Color(0xFF140D2A))))
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .testTag("game_lobby_dialog")
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) }
                        Text("${game.emoji} ${game.name}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, modifier = Modifier.weight(1f))
                        Surface(
                            color = Color.Black.copy(0.35f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable { onOpenRecharge() }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${account.goldCoins} +", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            val winRate = if (totalMatches == 0) 0f else (wins * 100f / totalMatches)
                            val winRateText = "%.2f%%".format(winRate)
                            Surface(color = Color.Black.copy(0.32f), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        UserAvatarCircle(account.avatarEmoji, account.customDpUri, size = 50.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Total Matches: $totalMatches  ·  Win Rate $winRateText", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("$rankTier  ${"⭐".repeat(rankStars.coerceIn(0, 5))}", color = ChampagneGold, fontSize = 12.sp)
                                        }
                                        Surface(color = ChampagneGold.copy(0.22f), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, ChampagneGold)) {
                                            Text("NO.45", color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                        }
                                    }
                                    Text("Earn 120 more coins to surpass the player above you", color = Color.White.copy(0.82f), fontSize = 11.sp)
                                }
                            }
                        }
                        items(SocialCatalog.gameLobbyModes, key = { it.id }) { mode ->
                            Surface(
                                color = Color(mode.colorHex),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    selectedMode = mode
                                    if (account.goldCoins < mode.entryFee) {
                                        showLowCoinPopup = true
                                    } else {
                                        hand = listOf("🔴 7", "🔵 3", "🟢 Skip", "🟡 +2", "🔴 9")
                                        stage = "LOADING"
                                    }
                                }
                            ) {
                                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mode.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                        Text("${mode.playersLabel}  ·  Entry: ${if (mode.entryFee == 0L) "Free" else "${mode.entryFee} G"}", color = Color.White.copy(0.88f), fontSize = 12.sp)
                                    }
                                    Surface(color = Color.White.copy(0.25f), shape = RoundedCornerShape(50)) {
                                        Text(mode.multiplier, color = Color.White, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { onToast("Daily reward claimed in Arena leaderboard!") }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text("Ranking", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Surface(
                            color = RoseQuartz,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, ChampagneGold),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onOpenRecharge() }
                                .testTag("game_lobby_vip_pack_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text("🎁 VIP Pack", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            }
                        }
                        Button(
                            onClick = { showRoomCodeDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Create", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    }
                }
            }
        }
    }

    if (showLowCoinPopup) {
        AlertDialog(
            onDismissRequest = { showLowCoinPopup = false },
            containerColor = MidnightSurface,
            title = { Text("Not enough coins") },
            text = { Text("This mode requires ${selectedMode.entryFee} Gold. Recharge to join this arena tier.") },
            confirmButton = { Button(onClick = { showLowCoinPopup = false; onOpenRecharge() }) { Text("Recharge") } },
            dismissButton = { TextButton(onClick = { showLowCoinPopup = false }) { Text("Cancel") } }
        )
    }

    if (showRoomCodeDialog) {
        val code = remember { (100000..999999).random() }
        AlertDialog(
            onDismissRequest = { showRoomCodeDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Private Match Created") },
            text = { Text("Share code $code with friends to join your ${game.name} table.") },
            confirmButton = { Button(onClick = { showRoomCodeDialog = false; stage = "LOADING" }) { Text("Enter Table") } },
            dismissButton = { TextButton(onClick = { showRoomCodeDialog = false }) { Text("Close") } }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = MidnightSurface,
            title = { Text("Exit", fontWeight = FontWeight.Black) },
            text = { Text("The game is in progress. Do you want to quit this game? You will lose 0 golds if you exit halfway.") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        stage = "LOBBY"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_game_exit_btn")
                ) { Text("Exit", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MatchSlot(avatar: String, name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White.copy(0.18f)).border(2.dp, ChampagneGold, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(avatar, fontSize = 28.sp) }
        Spacer(Modifier.height(4.dp))
        Text(name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TableOpponent(avatar: String, name: String, cards: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(46.dp).clip(CircleShape).background(Color.Black.copy(0.3f)).border(1.5.dp, ChampagneGold, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(avatar, fontSize = 22.sp) }
        Text(name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("$cards cards", color = ChampagneGold, fontSize = 10.sp)
    }
}
