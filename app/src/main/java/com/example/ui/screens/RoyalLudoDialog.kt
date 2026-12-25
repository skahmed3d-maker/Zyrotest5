package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LudoEmoteDoc
import com.example.data.LudoHistoryEntry
import com.example.data.LudoMatchDoc
import com.example.data.LudoRepository
import com.example.data.LudoRules
import com.example.data.LudoSeat
import com.example.data.UserAccount
import com.example.data.VoiceConnectionState
import com.example.data.ZyroLiveKitManager
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RoyalLudoDialog(
    account: UserAccount,
    serverBaseUrl: String,
    livekitUrl: String,
    tokenServerUrl: String,
    onReportPlayer: (zyroId: String) -> Unit = {},
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { LudoRepository(context) }
    val liveKit = remember(context) { ZyroLiveKitManager.getInstance(context) }
    val voiceStatus by liveKit.status.collectAsStateWithLifecycle()

    var selectedMaxPlayers by remember { mutableIntStateOf(4) }
    var joinCodeInput by remember { mutableStateOf("") }
    var activeMatchId by remember { mutableStateOf<String?>(null) }
    var activeMatch by remember { mutableStateOf<LudoMatchDoc?>(null) }
    var reconnectCandidate by remember { mutableStateOf<LudoMatchDoc?>(null) }
    var emotes by remember { mutableStateOf<List<LudoEmoteDoc>>(emptyList()) }
    var history by remember { mutableStateOf<List<LudoHistoryEntry>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var actionInFlight by remember { mutableStateOf(false) }
    var serverError by remember { mutableStateOf<String?>(null) }
    var micOn by remember { mutableStateOf(false) }
    var speakerOn by remember { mutableStateOf(true) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var diceSpinCount by remember { mutableIntStateOf(0) }
    var showReportPicker by remember { mutableStateOf(false) }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            micOn = true
            scope.launch { liveKit.setMicrophoneEnabled(true) }
        } else {
            onToast("Microphone permission is required for Ludo voice chat.")
        }
    }

    val audioMgr = remember(context) {
        context.getSystemService(android.content.Context.AUDIO_SERVICE) as AudioManager
    }
    val toneGen = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { toneGen?.release() }
            scope.launch { runCatching { liveKit.disconnect() } }
        }
    }

    // Observe history + check for reconnectable active match
    LaunchedEffect(account.userId) {
        reconnectCandidate = repo.findActiveMatchForReconnect(account.userId)
        repo.observeHistory(account.userId).collect { history = it }
    }

    // Observe active match & emotes in real time
    LaunchedEffect(activeMatchId) {
        val mid = activeMatchId ?: return@LaunchedEffect
        launch { repo.observeMatch(mid).collect { activeMatch = it } }
        launch { repo.observeEmotes(mid).collect { emotes = it } }
    }

    // Connect LiveKit strictly per Ludo match
    LaunchedEffect(activeMatch?.id, activeMatch?.status) {
        val m = activeMatch ?: return@LaunchedEffect
        if (m.status == "ACTIVE" || m.status == "LOBBY") {
            liveKit.connectRoom(
                roomId = "ludo_${m.id}",
                userName = account.displayName.ifBlank { "Player" },
                livekitUrl = livekitUrl.ifBlank { ZyroLiveKitManager.DEFAULT_LIVEKIT_URL },
                tokenServerUrl = tokenServerUrl.ifBlank { ZyroLiveKitManager.DEFAULT_TOKEN_SERVER_URL }
            )
        }
    }

    // Keep heartbeat alive every 10s & tick countdown every 500ms
    LaunchedEffect(activeMatch?.id, activeMatch?.status, micOn) {
        val m = activeMatch ?: return@LaunchedEffect
        if (m.status != "ACTIVE") return@LaunchedEffect
        var tick = 0
        while (true) {
            nowMs = System.currentTimeMillis()
            if (tick % 20 == 0) {
                repo.sendHeartbeat(m.id, micOn)
            }
            if (m.turnDeadlineMs > 0L && nowMs > m.turnDeadlineMs + 800L && !actionInFlight) {
                actionInFlight = true
                repo.triggerTimeoutServer(serverBaseUrl, m.id)
                delay(2000L)
                actionInFlight = false
            }
            tick++
            delay(500L)
        }
    }

    // Sound feedback when dice rolls or token moves
    LaunchedEffect(activeMatch?.moveNumber) {
        val m = activeMatch ?: return@LaunchedEffect
        if (m.moveNumber > 0L) {
            diceSpinCount++
            runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 80) }
        }
    }

    fun shareInvite(code: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Join my ZYRO Royal Ludo match! Room code: $code")
        }
        runCatching { context.startActivity(Intent.createChooser(sendIntent, "Invite Friends to Royal Ludo")) }
    }

    val diceRotation by animateFloatAsState(
        targetValue = (diceSpinCount * 360f),
        animationSpec = tween(durationMillis = 360),
        label = "dice_spin"
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF28164D), Color(0xFF150C2E), Color(0xFF0C071B))))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("royal_ludo_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("👑 ZYRO Royal Ludo", color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text(
                            activeMatch?.let { "Room ${it.roomCode} · ${it.maxPlayers} Players · ${it.status}" }
                                ?: "Real Multiplayer · No bots · No coin betting",
                            color = Color(0xFFD9CEF5),
                            fontSize = 11.sp
                        )
                    }
                    if (activeMatch != null) {
                        IconButton(onClick = { showReportPicker = true }) {
                            Icon(Icons.Default.Flag, contentDescription = "Report player", tint = RoseQuartz)
                        }
                    }
                    IconButton(onClick = {
                        val leavingLobby = activeMatch?.takeIf { it.status == "LOBBY" }?.id
                        scope.launch {
                            if (leavingLobby != null) repo.leaveLobby(leavingLobby)
                            runCatching { liveKit.disconnect() }
                        }
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "Close Ludo", tint = Color.White)
                    }
                }

                serverError?.let { err ->
                    Surface(
                        color = RoseQuartz.copy(0.22f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, RoseQuartz.copy(0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(err, color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { serverError = null }) { Text("OK", color = StarYellow, fontSize = 11.sp) }
                        }
                    }
                }

                val match = activeMatch
                when {
                    match == null -> {
                        // --- LOBBY SCREEN ---
                        reconnectCandidate?.let { cand ->
                            Surface(
                                color = EmeraldPulse.copy(0.18f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldPulse),
                                modifier = Modifier.fillMaxWidth().clickable { activeMatchId = cand.id }
                            ) {
                                Row(
                                    Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Active match found!", color = EmeraldPulse, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                        Text("Tap to rejoin Room ${cand.roomCode} (${cand.playerUids.size}/${cand.maxPlayers})", color = Color.White, fontSize = 11.sp)
                                    }
                                    Icon(Icons.Default.Refresh, contentDescription = "Rejoin", tint = EmeraldPulse)
                                }
                            }
                        }

                        // 2 or 4 Player selector
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(2, 4).forEach { count ->
                                val selected = selectedMaxPlayers == count
                                Surface(
                                    color = if (selected) ChampagneGold else Color(0xFF231547),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (selected) ChampagneGold else Color.White.copy(0.2f)),
                                    modifier = Modifier.weight(1f).clickable { selectedMaxPlayers = count }.testTag("ludo_mode_${count}p")
                                ) {
                                    Text(
                                        "$count Players",
                                        color = if (selected) Color(0xFF1A1038) else Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (busy) return@Button
                                    busy = true; serverError = null
                                    scope.launch {
                                        repo.quickMatch(account, selectedMaxPlayers)
                                            .onSuccess { activeMatchId = it.id }
                                            .onFailure { serverError = it.message }
                                        busy = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = Color(0xFF0A2018)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("ludo_quick_match_btn")
                            ) {
                                Text("Quick Match", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                            Button(
                                onClick = {
                                    if (busy) return@Button
                                    busy = true; serverError = null
                                    scope.launch {
                                        repo.createMatch(account, selectedMaxPlayers)
                                            .onSuccess { activeMatchId = it.id }
                                            .onFailure { serverError = it.message }
                                        busy = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1038)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("ludo_create_room_btn")
                            ) {
                                Text("Create Room", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = joinCodeInput,
                                onValueChange = { if (it.length <= 6) joinCodeInput = it.uppercase() },
                                placeholder = { Text("Enter 6-char room code", color = Color.White.copy(0.5f), fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = ElectricCyan),
                                modifier = Modifier.weight(1f).testTag("ludo_join_code_input")
                            )
                            Button(
                                onClick = {
                                    if (busy) return@Button
                                    busy = true; serverError = null
                                    scope.launch {
                                        repo.joinByCode(account, joinCodeInput)
                                            .onSuccess { activeMatchId = it.id }
                                            .onFailure { serverError = it.message }
                                        busy = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0A1B2E)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(52.dp).testTag("ludo_join_code_btn")
                            ) {
                                Text("Join", fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        if (busy) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = ChampagneGold)
                        }

                        // Recently Played & Match History
                        Text("Match History (${history.size})", color = StarYellow, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (history.isEmpty()) {
                                item {
                                    Text(
                                        "No finished matches yet. Create a room or tap Quick Match with friends!",
                                        color = TextMuted,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            } else {
                                items(history, key = { it.id }) { h ->
                                    val dateStr = remember(h.finishedAtMs) {
                                        if (h.finishedAtMs > 0L) SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(h.finishedAtMs)) else ""
                                    }
                                    Surface(color = Color(0xFF211442), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(Modifier.weight(1f)) {
                                                Text("Rank #${h.rank} · ${h.maxPlayers}P (${h.color})", color = if (h.rank == 1) ChampagneGold else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Text(
                                                    "vs ${h.opponentNames.joinToString(", ").ifBlank { "Opponents" }}",
                                                    color = Color(0xFFD5CCF2),
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(dateStr, color = TextMuted, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    match.status == "LOBBY" -> {
                        // --- WAITING ROOM ---
                        Surface(
                            color = Color(0xFF24164A),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Room Code", color = TextMuted, fontSize = 10.sp)
                                    Text(match.roomCode, color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 22.sp)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(onClick = {
                                        clipboard.setText(AnnotatedString(match.roomCode))
                                        onToast("Room code ${match.roomCode} copied!")
                                    }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy room code", tint = ElectricCyan)
                                    }
                                    Button(
                                        onClick = { shareInvite(match.roomCode) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0A1B2E)),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.height(40.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Invite", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Text("Players (${match.seats.size}/${match.maxPlayers})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            for (i in 0 until match.maxPlayers) {
                                val seat = match.seats.getOrNull(i)
                                Surface(
                                    color = if (seat != null) Color(0xFF281B54) else Color(0xFF1A1134),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, seat?.let { ludoColorForName(it.color).copy(0.8f) } ?: Color.White.copy(0.14f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (seat != null) {
                                            UserAvatarCircle(seat.avatarEmoji, seat.dpUri, size = 40.dp, borderColor = ludoColorForName(seat.color))
                                            Column(Modifier.weight(1f)) {
                                                Text(seat.displayName + if (seat.uid == match.hostUid) " (Host)" else "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("Color: ${seat.color}", color = ludoColorForName(seat.color), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Surface(
                                                color = if (seat.ready || seat.uid == match.hostUid) EmeraldPulse.copy(0.2f) else ChampagneGold.copy(0.16f),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    if (seat.ready || seat.uid == match.hostUid) "READY" else "WAITING",
                                                    color = if (seat.ready || seat.uid == match.hostUid) EmeraldPulse else ChampagneGold,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        } else {
                                            Box(Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(0.08f)), contentAlignment = Alignment.Center) {
                                                Text("+", color = Color.White.copy(0.4f), fontSize = 18.sp)
                                            }
                                            Text("Waiting for real player...", color = TextMuted, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        val isHost = match.hostUid == account.userId
                        val canStart = isHost && match.seats.size >= 2 && match.seats.all { it.ready || it.uid == match.hostUid }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        repo.leaveLobby(match.id)
                                        activeMatchId = null
                                        activeMatch = null
                                    }
                                },
                                border = BorderStroke(1.dp, RoseQuartz),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Leave", color = RoseQuartz, fontWeight = FontWeight.Bold)
                            }
                            if (isHost) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            repo.startMatch(match.id)
                                                .onFailure { serverError = it.message }
                                        }
                                    },
                                    enabled = canStart,
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1038)),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("ludo_start_match_btn")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Text("Start Match", fontWeight = FontWeight.ExtraBold)
                                }
                            } else {
                                val myReady = match.seats.firstOrNull { it.uid == account.userId }?.ready == true
                                Button(
                                    onClick = { scope.launch { repo.toggleReady(match.id) } },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (myReady) VelvetBg else EmeraldPulse, contentColor = if (myReady) Color.White else Color(0xFF0A2018)),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("ludo_ready_btn")
                                ) {
                                    Text(if (myReady) "Unready" else "Ready!", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    match.status == "ACTIVE" -> {
                        // --- ACTIVE MATCH ---
                        val isMyTurn = match.currentTurnUid == account.userId
                        val mySeat = match.seats.firstOrNull { it.uid == account.userId }
                        val validTokens = if (isMyTurn && match.awaitingMove && mySeat != null) {
                            LudoRules.validTokenIndices(mySeat.tokens, match.diceValue).toSet()
                        } else emptySet()
                        val remainingSec = ((match.turnDeadlineMs - nowMs) / 1000L).coerceIn(0L, 15L)

                        // Player corners row (top 2 seats)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            match.seats.take(2).forEach { s ->
                                LudoPlayerCornerChip(
                                    seat = s,
                                    isTurn = match.currentTurnUid == s.uid,
                                    remainingSec = remainingSec,
                                    isMicOn = s.uid in match.micOnUids,
                                    isRemoved = s.uid in match.removedUids,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Responsive 15x15 Board
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            LudoBoardCanvas(
                                seats = match.seats,
                                myUid = account.userId,
                                highlightedTokens = validTokens,
                                onTokenTap = { tokenIdx ->
                                    if (!isMyTurn || !match.awaitingMove || actionInFlight) return@LudoBoardCanvas
                                    actionInFlight = true
                                    serverError = null
                                    scope.launch {
                                        repo.moveTokenServer(serverBaseUrl, match.id, tokenIdx, match.moveNumber)
                                            .onFailure { serverError = it.message }
                                        actionInFlight = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(0.96f)
                            )
                        }

                        // Player corners row (bottom seats for 4P)
                        if (match.seats.size > 2) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                match.seats.drop(2).forEach { s ->
                                    LudoPlayerCornerChip(
                                        seat = s,
                                        isTurn = match.currentTurnUid == s.uid,
                                        remainingSec = remainingSec,
                                        isMicOn = s.uid in match.micOnUids,
                                        isRemoved = s.uid in match.removedUids,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Last emote ticker
                        emotes.firstOrNull()?.let { em ->
                            Text(
                                "${em.senderName}: ${em.text}",
                                color = StarYellow,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Dice + Voice Controls Bar
                        Surface(
                            color = Color(0xFF231547),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (isMyTurn) ChampagneGold else Color.White.copy(0.14f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Voice controls
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                        if (!granted && !micOn) {
                                            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        } else {
                                            micOn = !micOn
                                            scope.launch { liveKit.setMicrophoneEnabled(micOn) }
                                        }
                                    }) {
                                        Icon(
                                            if (micOn) Icons.Default.Mic else Icons.Default.MicOff,
                                            contentDescription = "Toggle voice mic",
                                            tint = if (micOn) EmeraldPulse else Color.White.copy(0.7f)
                                        )
                                    }
                                    IconButton(onClick = {
                                        speakerOn = !speakerOn
                                        runCatching { audioMgr.isSpeakerphoneOn = speakerOn }
                                    }) {
                                        Icon(
                                            if (speakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                            contentDescription = "Toggle speaker",
                                            tint = if (speakerOn) ElectricCyan else Color.White.copy(0.6f)
                                        )
                                    }
                                }

                                // Status / Turn cue
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text(
                                        when {
                                            isMyTurn && match.awaitingMove -> "Tap a glowing token!"
                                            isMyTurn -> "Your Turn · Roll Dice"
                                            else -> "Waiting · ${remainingSec}s"
                                        },
                                        color = if (isMyTurn) ChampagneGold else Color.White.copy(0.8f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        if (voiceStatus.state == VoiceConnectionState.CONNECTED) "Voice Live" else "Voice ${voiceStatus.state.name.lowercase()}",
                                        color = if (voiceStatus.state == VoiceConnectionState.CONNECTED) EmeraldPulse else TextMuted,
                                        fontSize = 9.sp
                                    )
                                }

                                // Big Animated Dice Button
                                Surface(
                                    color = if (isMyTurn && !match.awaitingMove) ChampagneGold else Color(0xFF3A2968),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .rotate(diceRotation)
                                        .clickable(enabled = isMyTurn && !match.awaitingMove && !actionInFlight) {
                                            actionInFlight = true
                                            serverError = null
                                            scope.launch {
                                                repo.rollDiceServer(serverBaseUrl, match.id, match.moveNumber)
                                                    .onFailure { serverError = it.message }
                                                actionInFlight = false
                                            }
                                        }
                                        .testTag("ludo_roll_dice_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (actionInFlight) {
                                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Color(0xFF1A1038))
                                        } else {
                                            Text(
                                                diceFaceEmoji(match.diceValue),
                                                fontSize = 26.sp,
                                                color = if (isMyTurn && !match.awaitingMove) Color(0xFF1A1038) else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Quick Emotes Row
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            items(LudoRules.QUICK_EMOTES) { emText ->
                                Surface(
                                    color = Color(0xFF28194E),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.clickable {
                                        scope.launch { repo.sendEmote(match.id, account, emText) }
                                    }
                                ) {
                                    Text(emText, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }

                    else -> {
                        // --- FINISHED / RESULT SCREEN ---
                        val ordered = (match.winners + match.seats.map { it.uid }.filterNot { it in match.winners }).distinct()
                        Text("🏆 Final Rankings", color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                            ordered.forEachIndexed { idx, uid ->
                                val s = match.seats.firstOrNull { it.uid == uid } ?: return@forEachIndexed
                                Surface(
                                    color = if (idx == 0) ChampagneGold.copy(0.24f) else Color(0xFF251748),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (idx == 0) ChampagneGold else Color.White.copy(0.16f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("#${idx + 1}", color = if (idx == 0) ChampagneGold else Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                                        UserAvatarCircle(s.avatarEmoji, s.dpUri, size = 40.dp, borderColor = ludoColorForName(s.color))
                                        Column(Modifier.weight(1f)) {
                                            Text(s.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(s.color, color = ludoColorForName(s.color), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        if (idx == 0) Text("👑 Winner", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    activeMatchId = null
                                    activeMatch = null
                                },
                                border = BorderStroke(1.dp, Color.White.copy(0.4f)),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Exit", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        repo.requestRematch(match.id)
                                        repo.createMatch(account, match.maxPlayers)
                                            .onSuccess { activeMatchId = it.id }
                                            .onFailure { serverError = it.message }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1038)),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1.2f).height(48.dp)
                            ) {
                                Text("Rematch", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReportPicker && activeMatch != null) {
        val others = activeMatch!!.seats.filter { it.uid != account.userId }
        AlertDialog(
            onDismissRequest = { showReportPicker = false },
            containerColor = Color(0xFF1E1340),
            title = { Text("Report Player", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (others.isEmpty()) {
                        Text("No other players in this room yet.", color = TextMuted)
                    } else {
                        others.forEach { p ->
                            Surface(
                                color = Color(0xFF2B1C54),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    showReportPicker = false
                                    onReportPlayer(p.zyroId.ifBlank { p.uid })
                                    onToast("Opened report for ${p.displayName}.")
                                }
                            ) {
                                Text("${p.displayName} (${p.color})", color = Color.White, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReportPicker = false }) { Text("Close", color = ChampagneGold) }
            }
        )
    }
}

private val VelvetBg = Color(0xFF3E2A6E)

private fun diceFaceEmoji(value: Int): String = when (value) {
    1 -> "⚀"
    2 -> "⚁"
    3 -> "⚂"
    4 -> "⚃"
    5 -> "⚄"
    6 -> "⚅"
    else -> "🎲"
}

@Composable
private fun LudoPlayerCornerChip(
    seat: LudoSeat,
    isTurn: Boolean,
    remainingSec: Long,
    isMicOn: Boolean,
    isRemoved: Boolean,
    modifier: Modifier = Modifier
) {
    val seatColor = ludoColorForName(seat.color)
    Surface(
        color = if (isTurn) seatColor.copy(alpha = 0.25f) else Color(0xFF221544),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isTurn) 2.dp else 1.dp, if (isTurn) ChampagneGold else seatColor.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            UserAvatarCircle(seat.avatarEmoji, seat.dpUri, size = 30.dp, borderColor = seatColor)
            Column(Modifier.weight(1f)) {
                Text(
                    seat.displayName.ifBlank { "Player" },
                    color = if (isRemoved) Color.Gray else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    when {
                        isRemoved -> "Removed"
                        isTurn -> "${remainingSec}s · Turn"
                        else -> seat.color
                    },
                    color = if (isRemoved) RoseQuartz else if (isTurn) ChampagneGold else seatColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                if (isMicOn) Icons.Default.Mic else Icons.Default.MicOff,
                contentDescription = if (isMicOn) "Mic on" else "Mic off",
                tint = if (isMicOn) EmeraldPulse else Color.White.copy(0.35f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
