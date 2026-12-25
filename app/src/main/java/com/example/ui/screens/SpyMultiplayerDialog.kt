package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SpyGameRepository
import com.example.data.SpyPlayerEntry
import com.example.data.SpyRoomDoc
import com.example.data.SpySecretDoc
import com.example.data.UserAccount
import com.example.data.VoiceConnectionState
import com.example.data.ZyroLiveKitManager
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Real multiplayer "Who is the Spy" game powered by Firestore realtime + LiveKit Cloud voice.
 * Zero bots, zero fake demos. Strictly 4-8 real players.
 */
@Composable
fun SpyMultiplayerDialog(
    account: UserAccount,
    livekitUrl: String,
    tokenServerUrl: String,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) {
        val dbId = context.getString(R.string.firestore_database_id)
        SpyGameRepository(FirebaseFirestore.getInstance(dbId))
    }
    val liveKit = remember(context) { ZyroLiveKitManager.getInstance(context) }
    val voiceStatus by liveKit.status.collectAsStateWithLifecycle()

    var activeRoomId by remember { mutableStateOf("") }
    var joinCodeInput by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var revealMyWord by remember { mutableStateOf(false) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPermission = granted
        if (!granted) onToast("Mic permission needed to speak during your turn.")
    }

    val openRooms by remember(repo) { repo.observeOpenRooms() }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val activeRoom: SpyRoomDoc? by remember(repo, activeRoomId) { repo.observeRoom(activeRoomId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val mySecret: SpySecretDoc? by remember(repo, activeRoomId, account.userId) {
        repo.observeMySecret(activeRoomId, account.userId)
    }.collectAsStateWithLifecycle(initialValue = null)

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeRoom?.phase, activeRoom?.turnEndsAtMs, activeRoom?.voteEndsAtMs) {
        while (activeRoom != null && activeRoom?.phase in listOf("CLUE", "VOTE", "REVEAL")) {
            nowMs = System.currentTimeMillis()
            delay(400L)
        }
    }

    // LiveKit voice connection strictly scoped to active spy room
    LaunchedEffect(activeRoom?.roomCode) {
        val code = activeRoom?.roomCode.orEmpty()
        if (code.isNotBlank()) {
            liveKit.connectRoom(
                roomId = "spy_$code",
                userName = account.displayName.ifBlank { "Player" },
                livekitUrl = livekitUrl.ifBlank { ZyroLiveKitManager.DEFAULT_LIVEKIT_URL },
                tokenServerUrl = tokenServerUrl.ifBlank { ZyroLiveKitManager.DEFAULT_TOKEN_SERVER_URL }
            )
        }
    }

    // Turn-based mic enforcement: ONLY the active living speaker has mic ON!
    val isMyTurnToSpeak = activeRoom?.let { r ->
        r.phase == "CLUE" &&
            r.currentSpeakerUid == account.userId &&
            account.userId !in r.eliminatedUids
    } == true

    LaunchedEffect(isMyTurnToSpeak, hasMicPermission, voiceStatus.state) {
        if (isMyTurnToSpeak && !hasMicPermission) {
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        val shouldEnable = isMyTurnToSpeak && hasMicPermission && voiceStatus.state == VoiceConnectionState.CONNECTED
        liveKit.setMicrophoneEnabled(shouldEnable)
    }

    // Reset word reveal card whenever a new match starts
    LaunchedEffect(activeRoom?.roundNumber, activeRoom?.phase) {
        if (activeRoom?.phase == "LOBBY") revealMyWord = false
    }

    // Immediate eviction if the Host removes this user from the lobby
    LaunchedEffect(activeRoom?.kickedUids) {
        val room = activeRoom ?: return@LaunchedEffect
        if (account.userId in room.kickedUids) {
            liveKit.disconnect()
            activeRoomId = ""
            onToast("You were removed from the Spy lobby by the Host.")
        }
    }

    // Auto-advance timers & reveal publication so the game NEVER stalls even if someone disconnects
    LaunchedEffect(activeRoom?.phase, activeRoom?.currentTurnIndex, activeRoom?.turnEndsAtMs, activeRoom?.voteEndsAtMs, activeRoom?.votes, mySecret, nowMs) {
        val room = activeRoom ?: return@LaunchedEffect
        when (room.phase) {
            "CLUE" -> {
                if (room.turnEndsAtMs > 0L && nowMs >= room.turnEndsAtMs) {
                    repo.advanceClueTurn(room.id, room.currentTurnIndex)
                }
            }
            "VOTE" -> {
                val alive = room.aliveUids()
                val allVoted = alive.isNotEmpty() && alive.all { it in room.votes.keys }
                if (allVoted || (room.voteEndsAtMs > 0L && nowMs >= room.voteEndsAtMs)) {
                    repo.tallyVotes(room.id)
                }
            }
            "REVEAL" -> {
                val secret = mySecret
                if (room.lastEliminatedUid == account.userId && secret != null && room.lastEliminatedWasSpy == null) {
                    repo.publishEliminatedReveal(room, account.userId, secret)
                } else if (room.voteEndsAtMs > 0L && nowMs >= room.voteEndsAtMs && room.hostUid == account.userId) {
                    repo.skipStalledReveal(room)
                }
            }
            "RESULT" -> {
                val secret = mySecret
                if (secret != null && secret.isSpy && room.revealedSpyUid.isBlank()) {
                    repo.revealSpyIdentityOnResult(room, account.userId, secret)
                }
            }
        }
    }

    val exitGame: () -> Unit = {
        val leavingId = activeRoomId
        scope.launch {
            runCatching { liveKit.disconnect() }
            if (leavingId.isNotBlank()) repo.leaveRoom(leavingId, account.userId)
            activeRoomId = ""
            onDismiss()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            liveKit.disconnect()
        }
    }

    Dialog(
        onDismissRequest = exitGame,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = exitGame)
        Surface(
            color = Color(0xFF0E0A1F),
            modifier = Modifier
                .fillMaxSize()
                .testTag("spy_multiplayer_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF231348), Color(0xFF120C29), Color(0xFF090616))
                        )
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (activeRoomId.isNotBlank()) {
                                val leaving = activeRoomId
                                activeRoomId = ""
                                scope.launch {
                                    liveKit.disconnect()
                                    repo.leaveRoom(leaving, account.userId)
                                }
                            } else {
                                exitGame()
                            }
                        },
                        modifier = Modifier.testTag("spy_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Who is the Spy",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        val subtitle = activeRoom?.let { r ->
                            "Room ${r.roomCode} · ${r.playerUids.size}/8 Players · ${
                                when (voiceStatus.state) {
                                    VoiceConnectionState.CONNECTED -> "Voice Live"
                                    VoiceConnectionState.CONNECTING -> "Voice Connecting..."
                                    else -> "Voice Standby"
                                }
                            }"
                        } ?: "4–8 Real Players · Live Voice"
                        Text(
                            text = subtitle,
                            color = ElectricCyan,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (activeRoom != null) {
                        Surface(
                            color = if (isMyTurnToSpeak) EmeraldPulse.copy(0.22f) else CrimsonAlert.copy(0.2f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (isMyTurnToSpeak) EmeraldPulse else CrimsonAlert.copy(0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    if (isMyTurnToSpeak) Icons.Filled.Mic else Icons.Filled.MicOff,
                                    contentDescription = "Mic status",
                                    tint = if (isMyTurnToSpeak) EmeraldPulse else CrimsonAlert,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    if (isMyTurnToSpeak) "ON" else "OFF",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                val room = activeRoom
                if (room == null) {
                    // ENTRY SCREEN: Quick Join / Create Room / Join by Code
                    SpyEntryLobby(
                        openRooms = openRooms,
                        joinCodeInput = joinCodeInput,
                        busy = busy,
                        onJoinCodeChange = { joinCodeInput = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(8) },
                        onQuickJoin = {
                            busy = true
                            scope.launch {
                                repo.quickJoin(account)
                                    .onSuccess { code -> activeRoomId = code }
                                    .onFailure { onToast(it.message ?: "Unable to join room.") }
                                busy = false
                            }
                        },
                        onCreateRoom = {
                            busy = true
                            scope.launch {
                                repo.createRoom(account)
                                    .onSuccess { created ->
                                        activeRoomId = created.roomCode
                                        onToast("Room created: ${created.roomCode}")
                                    }
                                    .onFailure { onToast(it.message ?: "Unable to create room.") }
                                busy = false
                            }
                        },
                        onJoinByCode = { code ->
                            if (code.isBlank()) {
                                onToast("Enter a room code first.")
                                return@SpyEntryLobby
                            }
                            busy = true
                            scope.launch {
                                repo.joinRoomByCode(account, code)
                                    .onSuccess { joined -> activeRoomId = joined }
                                    .onFailure { onToast(it.message ?: "Room not found.") }
                                busy = false
                            }
                        }
                    )
                } else {
                    when (room.phase) {
                        "LOBBY" -> SpyWaitingRoom(
                            room = room,
                            myUid = account.userId,
                            busy = busy,
                            onStart = {
                                busy = true
                                scope.launch {
                                    repo.startGame(room, account.userId)
                                        .onFailure { onToast(it.message ?: "Need 4–8 players.") }
                                    busy = false
                                }
                            },
                            onToggleLockSeat = { seatIdx ->
                                scope.launch {
                                    repo.toggleLockSeat(room.id, account.userId, seatIdx)
                                        .onSuccess { locked ->
                                            onToast(if (locked) "Seat ${seatIdx + 1} locked." else "Seat ${seatIdx + 1} unlocked.")
                                        }
                                        .onFailure { onToast(it.message ?: "Could not update seat lock.") }
                                }
                            },
                            onKickPlayer = { target ->
                                scope.launch {
                                    repo.kickPlayer(room.id, account.userId, target.uid)
                                        .onSuccess { onToast("Removed ${target.name} from lobby.") }
                                        .onFailure { onToast(it.message ?: "Could not remove player.") }
                                }
                            },
                            onLeave = {
                                val id = room.id
                                activeRoomId = ""
                                scope.launch {
                                    liveKit.disconnect()
                                    repo.leaveRoom(id, account.userId)
                                }
                            }
                        )
                        "CLUE", "VOTE", "REVEAL" -> SpyActiveMatchView(
                            room = room,
                            myUid = account.userId,
                            mySecret = mySecret,
                            revealMyWord = revealMyWord,
                            nowMs = nowMs,
                            onToggleRevealWord = { revealMyWord = !revealMyWord },
                            onDoneSpeaking = {
                                scope.launch { repo.advanceClueTurn(room.id, room.currentTurnIndex) }
                            },
                            onVote = { targetUid ->
                                scope.launch {
                                    repo.castVote(room.id, account.userId, targetUid)
                                        .onFailure { onToast(it.message ?: "Unable to cast vote.") }
                                }
                            }
                        )
                        "RESULT" -> SpyResultView(
                            room = room,
                            myUid = account.userId,
                            mySecret = mySecret,
                            busy = busy,
                            onPlayAgain = {
                                busy = true
                                scope.launch {
                                    repo.resetToLobby(room.id, account.userId)
                                        .onFailure { onToast(it.message ?: "Only host can start again.") }
                                    busy = false
                                }
                            },
                            onLeave = {
                                val id = room.id
                                activeRoomId = ""
                                scope.launch {
                                    liveKit.disconnect()
                                    repo.leaveRoom(id, account.userId)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpyEntryLobby(
    openRooms: List<SpyRoomDoc>,
    joinCodeInput: String,
    busy: Boolean,
    onJoinCodeChange: (String) -> Unit,
    onQuickJoin: () -> Unit,
    onCreateRoom: () -> Unit,
    onJoinByCode: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = Color(0xFF1D133B),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.2.dp, ChampagneGold.copy(0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Who is the Spy",
                        color = ChampagneGold,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "4–8 real players · Secret words · 30s live voice clues · 30s voting",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onQuickJoin,
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("spy_quick_join_btn")
                    ) {
                        if (busy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.FlashOn, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Quick Join", fontWeight = FontWeight.Black, fontSize = 15.sp)
                        }
                    }
                    OutlinedButton(
                        onClick = onCreateRoom,
                        enabled = !busy,
                        border = BorderStroke(1.2.dp, ChampagneGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("spy_create_room_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = ChampagneGold)
                        Spacer(Modifier.width(6.dp))
                        Text("Create Room", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }

        item {
            Surface(
                color = Color(0xFF191133),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ElectricCyan.copy(0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Join Room (Code)", color = ElectricCyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = joinCodeInput,
                            onValueChange = onJoinCodeChange,
                            label = { Text("Room Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("spy_code_input")
                        )
                        Button(
                            onClick = { onJoinByCode(joinCodeInput) },
                            enabled = !busy && joinCodeInput.length >= 4,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                            modifier = Modifier.height(50.dp).testTag("spy_join_code_btn")
                        ) {
                            Icon(Icons.Filled.Login, contentDescription = "Join")
                            Spacer(Modifier.width(4.dp))
                            Text("Join", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Open Multiplayer Rooms (${openRooms.size})",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }

        if (openRooms.isEmpty()) {
            item {
                Surface(
                    color = Color.White.copy(0.05f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No open rooms yet. Tap Create Room or Quick Join!",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(openRooms, key = { it.id }) { room ->
                Surface(
                    color = Color(0xFF1D133B),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(0.14f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !busy) { onJoinByCode(room.roomCode) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Room ${room.roomCode}", color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                            Text("${room.playerUids.size}/8 Real Players · Waiting", color = TextSecondary, fontSize = 12.sp)
                        }
                        Surface(color = EmeraldPulse.copy(0.2f), shape = RoundedCornerShape(50)) {
                            Text("JOIN", color = EmeraldPulse, fontSize = 11.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpyWaitingRoom(
    room: SpyRoomDoc,
    myUid: String,
    busy: Boolean,
    onStart: () -> Unit,
    onToggleLockSeat: (Int) -> Unit,
    onKickPlayer: (SpyPlayerEntry) -> Unit,
    onLeave: () -> Unit
) {
    val players = room.players()
    val isHost = room.hostUid == myUid
    val lockedSet = room.lockedSeats.toSet()
    val openCapacity = room.effectiveMaxPlayers()
    val canStart = isHost && players.size in 4..8

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = Color(0xFF1F1442),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, ChampagneGold.copy(0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("ROOM CODE", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    room.roomCode,
                    color = ChampagneGold,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                )
                Text(
                    "Players: ${players.size}/$openCapacity open · Min 4 to start${if (isHost) " · Tap 🔒 to lock or ✕ to kick" else ""}",
                    color = ElectricCyan,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 2-Column Left vs Right Arena Table (4 rows x 2 facing seats)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(4) { rowIdx ->
                val leftSeatIdx = rowIdx
                val rightSeatIdx = rowIdx + 4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpySeatCard(
                        seatIndex = leftSeatIdx,
                        sideLabel = "L${rowIdx + 1}",
                        player = players.getOrNull(leftSeatIdx),
                        hostUid = room.hostUid,
                        isMeHost = isHost,
                        isLocked = leftSeatIdx in lockedSet,
                        onToggleLock = { onToggleLockSeat(leftSeatIdx) },
                        onKick = { p -> onKickPlayer(p) },
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = Color.White.copy(0.06f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ChampagneGold.copy(0.35f))
                    ) {
                        Text(
                            "VS",
                            color = ChampagneGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    SpySeatCard(
                        seatIndex = rightSeatIdx,
                        sideLabel = "R${rowIdx + 1}",
                        player = players.getOrNull(rightSeatIdx),
                        hostUid = room.hostUid,
                        isMeHost = isHost,
                        isLocked = rightSeatIdx in lockedSet,
                        onToggleLock = { onToggleLockSeat(rightSeatIdx) },
                        onKick = { p -> onKickPlayer(p) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (isHost) {
            Button(
                onClick = onStart,
                enabled = canStart && !busy,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("spy_start_game_btn")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (players.size < 4) "Need ${4 - players.size} more player(s)" else "Start Game (${players.size} Players)",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
        } else {
            Surface(
                color = Color.White.copy(0.08f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Waiting for the Host to start the match...",
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        OutlinedButton(
            onClick = onLeave,
            border = BorderStroke(1.dp, RoseQuartz.copy(0.6f)),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Leave Room", color = RoseQuartz, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SpySeatCard(
    seatIndex: Int,
    sideLabel: String,
    player: SpyPlayerEntry?,
    hostUid: String,
    isMeHost: Boolean,
    isLocked: Boolean,
    onToggleLock: () -> Unit,
    onKick: (SpyPlayerEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSeatHost = player != null && player.uid == hostUid
    Surface(
        color = when {
            isSeatHost -> Color(0xFF3E2B07)
            player != null -> VelvetSlate
            isLocked -> Color(0xFF28131A)
            else -> Color.White.copy(0.08f)
        },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSeatHost) 1.6.dp else 1.dp,
            color = when {
                isSeatHost -> ChampagneGold
                player != null -> ElectricCyan.copy(0.65f)
                isLocked -> CrimsonAlert.copy(0.55f)
                else -> Color.White.copy(0.16f)
            }
        ),
        modifier = modifier.height(92.dp).testTag("spy_seat_$seatIndex")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                    if (player != null) {
                        UserAvatarCircle(
                            avatarEmoji = player.avatarEmoji,
                            customDpUri = player.customDpUri,
                            size = 44.dp,
                            borderColor = if (isSeatHost) ChampagneGold else ElectricCyan
                        )
                        val fStyle = resolveFrameVisualStyle(player.equippedFrameId, isSeatHost, player.isVip, false)
                        if (fStyle != FrameVisualStyle.NONE) {
                            SeatFrameOverlay(style = fStyle, size = 44.dp)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isLocked) CrimsonAlert.copy(0.18f) else Color.White.copy(0.08f))
                                .border(1.dp, if (isLocked) CrimsonAlert.copy(0.5f) else Color.White.copy(0.24f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLocked) {
                                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                            } else {
                                Text("+", color = Color.White.copy(0.55f), fontSize = 18.sp)
                            }
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("S${seatIndex + 1}", color = ChampagneGold, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        Text(sideLabel, color = TextSecondary, fontSize = 9.sp)
                        if (isSeatHost) {
                            Surface(color = ChampagneGold, shape = RoundedCornerShape(4.dp)) {
                                Text("HOST", color = ObsidianVoid, fontSize = 7.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp))
                            }
                        }
                    }
                    Text(
                        text = when {
                            player != null -> player.name
                            isLocked -> "Locked"
                            else -> "Open Seat"
                        },
                        color = when {
                            player != null -> VipStyleSystem.nameColor(isVipActive = player.isVip, vipLevel = if (player.isVip) 3 else 0, onLightBg = false)
                            isLocked -> CrimsonAlert
                            else -> TextSecondary
                        },
                        fontSize = 12.sp,
                        fontWeight = if (player != null) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isMeHost) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (player == null) {
                                Surface(
                                    color = if (isLocked) EmeraldPulse.copy(0.2f) else CrimsonAlert.copy(0.2f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clickable { onToggleLock() }
                                        .testTag("spy_lock_seat_$seatIndex")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            if (isLocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                            contentDescription = if (isLocked) "Unlock seat" else "Lock seat",
                                            tint = if (isLocked) EmeraldPulse else CrimsonAlert,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            if (isLocked) "Unlock" else "Lock",
                                            color = if (isLocked) EmeraldPulse else CrimsonAlert,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else if (!isSeatHost) {
                                Surface(
                                    color = CrimsonAlert.copy(0.22f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clickable { onKick(player) }
                                        .testTag("spy_kick_${player.uid}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.PersonRemove,
                                            contentDescription = "Kick player",
                                            tint = CrimsonAlert,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text("Kick", color = CrimsonAlert, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpyActiveMatchView(
    room: SpyRoomDoc,
    myUid: String,
    mySecret: SpySecretDoc?,
    revealMyWord: Boolean,
    nowMs: Long,
    onToggleRevealWord: () -> Unit,
    onDoneSpeaking: () -> Unit,
    onVote: (String) -> Unit
) {
    val players = room.players()
    val amEliminated = myUid in room.eliminatedUids
    val myVote = room.votes[myUid]
    val activeSpeaker = players.firstOrNull { it.uid == room.currentSpeakerUid }
    val secondsLeft = when (room.phase) {
        "CLUE" -> ((room.turnEndsAtMs - nowMs).coerceAtLeast(0L) / 1000L).toInt()
        "VOTE" -> ((room.voteEndsAtMs - nowMs).coerceAtLeast(0L) / 1000L).toInt()
        else -> ((room.voteEndsAtMs - nowMs).coerceAtLeast(0L) / 1000L).toInt()
    }
    val progress = (secondsLeft / 30f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Private Secret Word Card (strictly readable only by YOU via Firestore rules)
        Surface(
            color = Color(0xFF2B175A),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.4.dp, ChampagneGold.copy(0.75f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleRevealWord() }
                .testTag("spy_secret_word_card")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("YOUR SECRET WORD (ONLY YOU SEE THIS)", color = ChampagneGold, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Text(
                        text = when {
                            mySecret == null -> "Loading..."
                            revealMyWord -> mySecret.word
                            else -> "Tap to peek your word"
                        },
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Icon(
                    if (revealMyWord) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = "Toggle word visibility",
                    tint = ChampagneGold
                )
            }
        }

        if (amEliminated) {
            Surface(
                color = CrimsonAlert.copy(0.2f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CrimsonAlert),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "You are eliminated — Spectator mode (watch only)",
                    color = Color(0xFFFCA5A5),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Phase Banner + Countdown
        Surface(
            color = Color(0xFF191236),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (room.phase == "VOTE") RoseQuartz else ElectricCyan),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (room.phase) {
                            "CLUE" -> if (room.currentSpeakerUid == myUid) "YOUR TURN — Give 1 clue!" else "${activeSpeaker?.name ?: "Player"}'s turn to speak"
                            "VOTE" -> "VOTING PHASE — Pick who is the Spy"
                            else -> room.lastVoteNote.ifBlank { "Revealing eliminated player..." }
                        },
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${secondsLeft}s",
                        color = if (secondsLeft <= 7) CrimsonAlert else StarYellow,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = if (room.phase == "VOTE") RoseQuartz else EmeraldPulse,
                    trackColor = Color.White.copy(0.14f),
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                )
                if (room.lastVoteNote.isNotBlank() && room.phase != "REVEAL") {
                    Text(room.lastVoteNote, color = ChampagneGold, fontSize = 11.sp)
                }
                if (room.phase == "CLUE" && room.currentSpeakerUid == myUid && !amEliminated) {
                    Button(
                        onClick = onDoneSpeaking,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("spy_done_speaking_btn")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Done Speaking", fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Players Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(players, key = { it.uid }) { player ->
                val isElim = player.uid in room.eliminatedUids
                val isSpeaking = room.phase == "CLUE" && room.currentSpeakerUid == player.uid && !isElim
                val votesForPlayer = room.votes.values.count { it == player.uid }
                val canVoteTarget = room.phase == "VOTE" && !amEliminated && !isElim && player.uid != myUid && myVote == null
                val iVotedThis = myVote == player.uid

                Surface(
                    color = when {
                        isElim -> Color(0xFF1F2937)
                        isSpeaking -> Color(0xFF064E3B)
                        iVotedThis -> Color(0xFF4C0519)
                        else -> VelvetSlate
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        if (isSpeaking || iVotedThis) 2.dp else 1.dp,
                        when {
                            isSpeaking -> EmeraldPulse
                            iVotedThis -> RoseQuartz
                            else -> Color.White.copy(0.14f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = canVoteTarget) { onVote(player.uid) }
                        .testTag("spy_player_card_${player.uid}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp)) {
                            UserAvatarCircle(
                                avatarEmoji = player.avatarEmoji,
                                customDpUri = player.customDpUri,
                                size = 48.dp,
                                borderColor = if (isSpeaking) EmeraldPulse else if (isElim) Color.Gray else ChampagneGold
                            )
                            val fStyle = resolveFrameVisualStyle(player.equippedFrameId, false, player.isVip, false)
                            if (!isElim && fStyle != FrameVisualStyle.NONE) {
                                SeatFrameOverlay(style = fStyle, size = 48.dp)
                            }
                        }
                        Text(
                            player.name,
                            color = if (isElim) TextMuted else VipStyleSystem.nameColor(isVipActive = player.isVip, vipLevel = if (player.isVip) 3 else 0, onLightBg = false),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                isElim -> "OUT"
                                isSpeaking -> "SPEAKING..."
                                canVoteTarget -> "Tap to Vote"
                                iVotedThis -> "VOTED"
                                room.phase == "VOTE" && votesForPlayer > 0 -> "$votesForPlayer vote(s)"
                                else -> "ALIVE"
                            },
                            color = when {
                                isElim -> Color(0xFF64748B)
                                isSpeaking -> Color(0xFF047857)
                                iVotedThis || canVoteTarget -> Color(0xFFBE123C)
                                else -> Color(0xFF0284C7)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpyResultView(
    room: SpyRoomDoc,
    myUid: String,
    mySecret: SpySecretDoc?,
    busy: Boolean,
    onPlayAgain: () -> Unit,
    onLeave: () -> Unit
) {
    val civiliansWon = room.winner == "CIVILIANS"
    val isHost = room.hostUid == myUid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = Color(0xFF1F1442),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.6.dp, if (civiliansWon) EmeraldPulse else RoseQuartz),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (civiliansWon) "CIVILIANS WIN!" else "SPY WINS!",
                    color = if (civiliansWon) EmeraldPulse else RoseQuartz,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                if (room.revealedSpyName.isNotBlank()) {
                    Text(
                        text = "The Spy was: ${room.revealedSpyName}",
                        color = ChampagneGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
                Surface(
                    color = Color.Black.copy(0.28f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Civilian Word: ${room.revealedCivilianWord.ifBlank { "—" }}",
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Spy Word: ${room.revealedSpyWord.ifBlank { "—" }}",
                            color = RoseQuartz,
                            fontWeight = FontWeight.Bold
                        )
                        if (mySecret != null) {
                            Text(
                                "Your role: ${if (mySecret.isSpy) "SPY" else "Civilian"}",
                                color = StarYellow,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                if (isHost) {
                    Button(
                        onClick = onPlayAgain,
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("spy_play_again_btn")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Play Again", fontWeight = FontWeight.Black)
                    }
                } else {
                    Text("Waiting for host to start Play Again...", color = TextSecondary, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onLeave,
                    border = BorderStroke(1.dp, RoseQuartz.copy(0.6f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Leave Room", color = RoseQuartz, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
