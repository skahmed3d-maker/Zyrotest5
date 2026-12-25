package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.roundToInt
import com.example.data.InAppDmAlert
import com.example.data.NetworkMonitor
import com.example.data.ZyroMessageNotificationHelper
import com.example.data.RoomMusicService
import com.example.data.UiState
import com.example.data.VoiceRoomForegroundService
import com.example.data.ZyroLiveKitManager
import com.example.data.ZyroMediaPrefs
import com.example.data.ZyroRepository
import com.example.data.attemptAutoSignIn
import com.example.data.configureAppCheck
import com.example.data.signOutUser
import com.example.ui.ZyroViewModel
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.GlobalGiftBanner
import com.example.ui.screens.GlobalRedPacketBanner
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MeScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.OnboardingProfileScreen
import com.example.ui.screens.OwnerPanelScreen
import com.example.ui.screens.RechargeStoreDialog
import com.example.ui.screens.RoomInteriorScreen
import com.example.ui.screens.VoiceRoomDirectoryScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ZyroTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    VOICE("Voice Room", Icons.Filled.Mic, Icons.Outlined.MicNone, "nav_voice"),
    MESSAGES("Messages", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
    DISCOVER("Discover", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
    ME("Me", Icons.Filled.Person, Icons.Outlined.Person, "nav_me")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        handleReopenRoomIntent(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ZyroTheme {
                ZyroAppRoot()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleReopenRoomIntent(intent)
    }

    private fun handleReopenRoomIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(VoiceRoomForegroundService.EXTRA_REOPEN_ROOM, false) == true) {
            reopenRoomRequests.value += 1
        }
        val convId = intent?.getStringExtra(ZyroMessageNotificationHelper.EXTRA_OPEN_CONV_ID).orEmpty()
        if (convId.isNotBlank()) {
            openConvRequests.value = convId
        }
    }

    companion object {
        val reopenRoomRequests = kotlinx.coroutines.flow.MutableStateFlow(0)
        val openConvRequests = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    }
}

@Composable
private fun ZyroAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val firebaseReady = remember(context) { FirebaseApp.getApps(context).isNotEmpty() }
    var currentUser by remember(firebaseReady) {
        mutableStateOf(if (firebaseReady) Firebase.auth.currentUser else null)
    }
    var checkedAutoSignIn by remember { mutableStateOf(false) }

    DisposableEffect(firebaseReady) {
        if (!firebaseReady) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            Firebase.auth.addAuthStateListener(listener)
            onDispose { Firebase.auth.removeAuthStateListener(listener) }
        }
    }

    LaunchedEffect(firebaseReady) {
        if (firebaseReady && !checkedAutoSignIn) {
            checkedAutoSignIn = true
            // Let initial window SurfaceSyncGroup transactions finish before touching CredentialManager
            withFrameNanos { }
            withFrameNanos { }
            kotlinx.coroutines.delay(2000L)
            if (Firebase.auth.currentUser == null) {
                val credentialManager = CredentialManager.create(context)
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                    onUnauthenticated = {},
                    scope = scope
                )
            }
        }
    }

    if (currentUser == null) {
        AuthScreen(
            onAuthSuccess = {
                if (firebaseReady) currentUser = Firebase.auth.currentUser
            },
            configNotice = if (!firebaseReady) {
                "Firebase is not connected yet (missing app/google-services.json). Enable Firebase setup to use Google Sign-In, cloud sync, and Gemini AI agents."
            } else null
        )
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            val vm: ZyroViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        ZyroViewModel(
                            currentUserId = uid,
                            repo = ZyroRepository(context.applicationContext)
                        )
                    }
                }
            )
            ZyroAuthenticatedShell(
                vm = vm,
                suggestedName = currentUser?.displayName.orEmpty(),
                onSignOut = {
                    RoomMusicService.stop(context)
                    ZyroLiveKitManager.getInstance(context).disconnect()
                    val credentialManager = CredentialManager.create(context)
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun ZyroAuthenticatedShell(
    vm: ZyroViewModel,
    suggestedName: String,
    onSignOut: () -> Unit
) {
    val accountState by vm.accountState.collectAsStateWithLifecycle()
    val roomsState by vm.roomsState.collectAsStateWithLifecycle()
    val profilesState by vm.publicProfilesState.collectAsStateWithLifecycle()
    val eventsState by vm.eventsState.collectAsStateWithLifecycle()
    val movementsState by vm.movementsState.collectAsStateWithLifecycle()
    val familiesState by vm.familiesState.collectAsStateWithLifecycle()
    val convsState by vm.conversationsState.collectAsStateWithLifecycle()
    val notifsState by vm.notificationsState.collectAsStateWithLifecycle()
    val ledgerState by vm.ledgerState.collectAsStateWithLifecycle()
    val reportsState by vm.reportsState.collectAsStateWithLifecycle()
    val globalLogs by vm.globalAuditLogsState.collectAsStateWithLifecycle()
    val adminsList by vm.adminsListState.collectAsStateWithLifecycle()
    val appConfig by vm.appConfig.collectAsStateWithLifecycle()
    val shopItems by vm.shopItemsState.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdminUser.collectAsStateWithLifecycle()
    val myGuards by vm.myGuardsState.collectAsStateWithLifecycle()
    val myGiftWall by vm.myGiftWallState.collectAsStateWithLifecycle()
    val viewedGuards by vm.viewedGuardsState.collectAsStateWithLifecycle()
    val myTopupOrders by vm.myTopupOrdersState.collectAsStateWithLifecycle()
    val allTopupOrders by vm.allTopupOrdersState.collectAsStateWithLifecycle()

    val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
    val roomMinimized by vm.roomMinimized.collectAsStateWithLifecycle()
    val roomMessages by vm.visibleRoomMessages.collectAsStateWithLifecycle()
    val roomLogs by vm.activeRoomAuditLogs.collectAsStateWithLifecycle()
    val activeRedPacketEvent by vm.activeRedPacketEvent.collectAsStateWithLifecycle()
    val activeRedPacketClaims by vm.activeRedPacketClaims.collectAsStateWithLifecycle()
    val globalGiftBroadcasts by vm.globalGiftBroadcastsState.collectAsStateWithLifecycle()
    val activeRoomDailyExp by vm.activeRoomDailyExp.collectAsStateWithLifecycle()
    val myRoomDailyExp by vm.myRoomDailyExp.collectAsStateWithLifecycle()
    val activeMemberGroupEntries by vm.activeMemberGroupEntries.collectAsStateWithLifecycle()
    val activeMemberGroupConfig by vm.activeMemberGroupConfig.collectAsStateWithLifecycle()
    val relatedRoomIds by vm.relatedRoomIds.collectAsStateWithLifecycle()
    val followedRoomIds by vm.followedRoomIds.collectAsStateWithLifecycle()
    val activeConvId by vm.activeConvId.collectAsStateWithLifecycle()
    val activeConvMessages by vm.activeConversationMessages.collectAsStateWithLifecycle()
    val emojiBurst by vm.activeEmojiBurst.collectAsStateWithLifecycle()
    val seatEmojiMap by vm.seatEmojiMap.collectAsStateWithLifecycle()
    val giftAnimation by vm.activeGiftAnimation.collectAsStateWithLifecycle()
    val lastBlindBoxWin by vm.lastBlindBoxWin.collectAsStateWithLifecycle()
    val giftSendInFlight by vm.giftSendInFlight.collectAsStateWithLifecycle()
    val vipEntranceBanner by vm.vipEntranceBanner.collectAsStateWithLifecycle()
    val rechargeStoreOpen by vm.rechargeStoreOpen.collectAsStateWithLifecycle()
    val aiBusy by vm.aiBusy.collectAsStateWithLifecycle()
    val aiError by vm.aiError.collectAsStateWithLifecycle()
    val lookupProfile by vm.lookupProfile.collectAsStateWithLifecycle()
    val lookupBusy by vm.lookupBusy.collectAsStateWithLifecycle()
    val lookupError by vm.lookupError.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var openShopSignal by remember { mutableStateOf(0) }
    var showOwnerPanel by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showBindOwnerDialog by remember { mutableStateOf(false) }
    var promptedOwnerBind by remember { mutableStateOf(false) }
    var reportTargetZyroId by remember { mutableStateOf<String?>(null) }

    val voiceContext = androidx.compose.ui.platform.LocalContext.current
    val voiceScope = androidx.compose.runtime.rememberCoroutineScope()
    val liveKitManager = remember(voiceContext) { ZyroLiveKitManager.getInstance(voiceContext) }
    val voiceStatus by liveKitManager.status.collectAsStateWithLifecycle()
    val liveMicEnabled by liveKitManager.micEnabled.collectAsStateWithLifecycle()
    val activeRoomIdForVoice = activeRoom?.id
    val activeRoomTitleForVoice = activeRoom?.title.orEmpty()
    val activeRoomHqAudio = activeRoom?.permanent == true && activeRoom?.highQualityAudio == true
    val currentUserDisplayName = (accountState as? UiState.Success)?.data?.displayName.orEmpty()
    val reopenSignal by MainActivity.reopenRoomRequests.collectAsStateWithLifecycle()
    val pendingOpenConvId by MainActivity.openConvRequests.collectAsStateWithLifecycle()
    var lastHandledReopen by remember { mutableStateOf(reopenSignal) }
    var lastHqAnnouncedRoomKey by remember { mutableStateOf("") }
    var activeInAppDmAlert by remember { mutableStateOf<InAppDmAlert?>(null) }
    var isAppInForeground by remember { mutableStateOf(true) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppInForeground = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isAppInForeground = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && !activeRoomIdForVoice.isNullOrBlank()) {
            VoiceRoomForegroundService.start(voiceContext, activeRoomTitleForVoice.ifBlank { "ZYRO Voice Room" })
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPerm = ContextCompat.checkSelfPermission(
                voiceContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPerm) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(pendingOpenConvId) {
        val targetConvId = pendingOpenConvId
        if (!targetConvId.isNullOrBlank()) {
            MainActivity.openConvRequests.value = null
            vm.minimizeRoom()
            currentTab = MainTab.MESSAGES
            vm.openConversation(targetConvId)
        }
    }

    LaunchedEffect(reopenSignal) {
        if (reopenSignal != lastHandledReopen) {
            lastHandledReopen = reopenSignal
            vm.restoreRoom()
        }
    }
    LaunchedEffect(liveKitManager) {
        liveKitManager.leaveRequests.collect {
            RoomMusicService.stop(voiceContext)
            vm.exitRoomExplicitly()
            liveKitManager.disconnect()
        }
    }
    // Keep LiveKit alive across minimize, screen navigation, onPause, and onStop.
    // Only disconnect when activeRoomIdForVoice actually becomes null (Leave, close, kick, or logout).
    LaunchedEffect(activeRoomIdForVoice, appConfig.livekitUrl, appConfig.livekitTokenServerUrl, activeRoomHqAudio) {
        if (activeRoomIdForVoice.isNullOrBlank()) {
            lastHqAnnouncedRoomKey = ""
            RoomMusicService.stop(voiceContext)
            liveKitManager.disconnect()
        } else {
            val hqKey = "$activeRoomIdForVoice:$activeRoomHqAudio"
            if (lastHqAnnouncedRoomKey != hqKey) {
                val switchedInSameRoom = lastHqAnnouncedRoomKey.startsWith("$activeRoomIdForVoice:")
                lastHqAnnouncedRoomKey = hqKey
                if (activeRoomHqAudio) {
                    vm.emitRoomToast("System: This room applies high quality mode (Media audio)")
                } else if (switchedInSameRoom) {
                    vm.emitRoomToast("Call mic mode active (Call volume)")
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val hasNotifPerm = ContextCompat.checkSelfPermission(
                    voiceContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!hasNotifPerm) {
                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            VoiceRoomForegroundService.start(voiceContext, activeRoomTitleForVoice.ifBlank { "ZYRO Voice Room" })
            liveKitManager.connectRoom(
                roomId = activeRoomIdForVoice,
                roomTitle = activeRoomTitleForVoice,
                userName = currentUserDisplayName.ifBlank { "ZYRO User" },
                livekitUrl = appConfig.livekitUrl,
                tokenServerUrl = appConfig.livekitTokenServerUrl,
                highQualityAudio = activeRoomHqAudio
            )
        }
    }
    LaunchedEffect(activeRoomTitleForVoice) {
        if (activeRoomTitleForVoice.isNotBlank()) {
            liveKitManager.updateRoomTitle(activeRoomTitleForVoice)
            VoiceRoomForegroundService.refreshNotificationIfRunning(voiceContext)
        }
    }
    var lastNonZeroMusicVol by remember { mutableStateOf(0.85f) }
    val activeMusicPlaying = activeRoom?.musicPlaying == true
    val activeMusicUrl = activeRoom?.musicStreamUrl.orEmpty().trim()
    val activeMusicTitle = activeRoom?.musicTitle.orEmpty().ifBlank { "Room Music" }
    LaunchedEffect(activeRoomIdForVoice, activeMusicPlaying, activeMusicUrl, activeMusicTitle) {
        if (activeRoomIdForVoice.isNullOrBlank()) {
            RoomMusicService.stop(voiceContext)
        } else if (activeMusicPlaying && (activeMusicUrl.startsWith("https://", true) || activeMusicUrl.startsWith("http://", true))) {
            RoomMusicService.playStream(voiceContext, activeMusicUrl, activeMusicTitle)
        } else if (!activeMusicPlaying && RoomMusicService.isRunning && !RoomMusicService.isLocalPlayback) {
            RoomMusicService.pause(voiceContext)
        }
    }
    LaunchedEffect(voiceStatus.state, voiceStatus.roomId, voiceStatus.detail) {
        if (voiceStatus.state == com.example.data.VoiceConnectionState.ERROR && voiceStatus.detail.isNotBlank()) {
            vm.emitRoomToast("Voice: ${voiceStatus.detail}")
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val roomSnackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        // Attach secondary Firestore snapshot listeners only after the initial frame renders cleanly
        withFrameNanos { }
        withFrameNanos { }
        kotlinx.coroutines.delay(750L)
        vm.enableSecondaryStreams()
    }
    LaunchedEffect(vm) {
        vm.toastMessage.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }
    LaunchedEffect(vm) {
        vm.roomToastMessage.collect { msg ->
            if (activeRoom != null && !roomMinimized) {
                roomSnackbarHostState.showSnackbar(msg)
            }
        }
    }
    LaunchedEffect(activeRoomIdForVoice, roomMinimized) {
        if (activeRoomIdForVoice.isNullOrBlank() || roomMinimized) {
            roomSnackbarHostState.currentSnackbarData?.dismiss()
        }
    }

    when (val accState = accountState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize().background(ObsidianVoid), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ChampagneGold)
            }
            return
        }
        is UiState.Error -> {
            Box(Modifier.fillMaxSize().background(ObsidianVoid).padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Unable to load ZYRO profile", style = MaterialTheme.typography.titleLarge)
                    Text(accState.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Button(onClick = onSignOut) { Text("Sign Out & Retry") }
                }
            }
            return
        }
        is UiState.Success -> {
            val shellContext = LocalContext.current
            val rawAccount = accState.data
            if (rawAccount == null) {
                OnboardingProfileScreen(
                    suggestedName = suggestedName,
                    onCreateProfile = { name, style, avatar, bio, gender, country, customDpUri ->
                        val authUid = if (FirebaseApp.getApps(shellContext).isNotEmpty()) {
                            Firebase.auth.currentUser?.uid.orEmpty()
                        } else ""
                        if (authUid.isNotBlank() && customDpUri.isNotBlank()) {
                            ZyroMediaPrefs.savePermanentProfileDp(shellContext, authUid, customDpUri)
                        }
                        vm.saveProfile(name, style, avatar, bio, gender, country, customDpUri)
                    }
                )
                return
            }
            val account = remember(rawAccount, shellContext) {
                val savedDp = ZyroMediaPrefs.getPermanentProfileDp(shellContext, rawAccount.userId)
                if (savedDp.isNotBlank() && (rawAccount.customDpUri.isBlank() || rawAccount.customDpUri.startsWith("content://"))) {
                    rawAccount.copy(customDpUri = savedDp)
                } else {
                    rawAccount
                }
            }

            val banCheck = remember(account) { com.example.data.isUserCurrentlyBanned(account) }
            if (banCheck.isLockedOut && !vm.isVerifiedOwner) {
                LaunchedEffect(banCheck.isLockedOut) {
                    RoomMusicService.stop(shellContext)
                    liveKitManager.disconnect()
                    vm.exitRoomExplicitly()
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianVoid)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = MidnightSurface,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.5.dp, CrimsonAlert.copy(alpha = 0.75f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                banCheck.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = CrimsonAlert,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "ZYRO ID: ${account.zyroId}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold
                            )
                            Surface(
                                color = ObsidianVoid,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Reason: ${banCheck.reason}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("Duration: ${banCheck.remainingLabel}", style = MaterialTheme.typography.labelLarge, color = RoseQuartz)
                                }
                            }
                            Button(
                                onClick = onSignOut,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = androidx.compose.ui.graphics.Color.White),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("banned_sign_out_button")
                            ) { Text("Sign Out", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                return
            }

            val rooms = (roomsState as? UiState.Success)?.data ?: emptyList()
            val isDeviceOnline by remember(shellContext) { NetworkMonitor.observeOnline(shellContext) }
                .collectAsStateWithLifecycle(initialValue = remember(shellContext) { NetworkMonitor.isOnlineNow(shellContext) })
            val profiles = (profilesState as? UiState.Success)?.data ?: emptyList()
            val events = (eventsState as? UiState.Success)?.data ?: emptyList()
            val movements = (movementsState as? UiState.Success)?.data ?: emptyList()
            val families = (familiesState as? UiState.Success)?.data ?: emptyList()
            val conversations = (convsState as? UiState.Success)?.data ?: emptyList()
            val notifications = (notifsState as? UiState.Success)?.data ?: emptyList()
            val ledger = (ledgerState as? UiState.Success)?.data ?: emptyList()
            val reports = (reportsState as? UiState.Success)?.data ?: emptyList()

            var seenCreditedOrderIds by remember { mutableStateOf<Set<String>>(emptySet()) }
            LaunchedEffect(myTopupOrders) {
                val credited = myTopupOrders.filter { it.status == "CREDITED" }
                if (seenCreditedOrderIds.isEmpty()) {
                    seenCreditedOrderIds = credited.map { it.id }.toSet()
                } else {
                    val fresh = credited.filter { it.id !in seenCreditedOrderIds }
                    if (fresh.isNotEmpty()) {
                        fresh.forEach { order ->
                            vm.emitToast("🎉 +${order.goldAmount} Gold credited via ${order.provider}!")
                        }
                        seenCreditedOrderIds = seenCreditedOrderIds + fresh.map { it.id }
                    }
                }
            }

            // Build mutual/accepted friend UID + ZYRO ID set for Room mini profile & Full Profile
            val friendUids = remember(conversations, profiles, account.userId) {
                val rawUids = conversations
                    .filter { it.kind == "DIRECT" && it.recipientReplied }
                    .flatMap { it.memberUids }
                    .filter { it.isNotBlank() && it != account.userId }
                    .toSet()
                val zyroIds = profiles.filter { it.userId in rawUids && it.zyroId.isNotBlank() }.map { it.zyroId }.toSet()
                rawUids + zyroIds
            }

            // Real-time WePlay/WhatsApp-style DM Notification Observer (foreground chime + banner, background Android notification)
            val seenConvTimestamps = remember(account.userId) { mutableMapOf<String, Long>() }
            var convBaselineLoaded by remember(account.userId) { mutableStateOf(false) }
            LaunchedEffect(conversations, account.userId) {
                if (conversations.isEmpty()) return@LaunchedEffect
                if (!convBaselineLoaded) {
                    conversations.forEach { c ->
                        seenConvTimestamps[c.id] = c.updatedAt?.toDate()?.time ?: 0L
                    }
                    convBaselineLoaded = true
                    return@LaunchedEffect
                }
                for (c in conversations) {
                    val ts = c.updatedAt?.toDate()?.time ?: 0L
                    val prevTs = seenConvTimestamps[c.id] ?: 0L
                    if (ts > prevTs && ts > 0L) {
                        seenConvTimestamps[c.id] = ts
                        val isOpenNow = isAppInForeground &&
                            currentTab == MainTab.MESSAGES &&
                            (activeRoom == null || roomMinimized) &&
                            activeConvId == c.id
                        if (!isOpenNow) {
                            val latest = vm.fetchLatestMessageForAlert(c.id)
                            if (latest != null && latest.senderUid.isNotBlank() && latest.senderUid != account.userId) {
                                val senderProf = profiles.firstOrNull { it.userId == latest.senderUid }
                                val senderName = senderProf?.displayName?.ifBlank { latest.senderName } ?: latest.senderName.ifBlank { c.title }
                                val msgPreview = when (latest.mediaType) {
                                    "VOICE" -> "🎤 Voice message"
                                    "PHOTO" -> "🖼️ Photo"
                                    "GIFT" -> "🎁 Sent you a gift!"
                                    else -> latest.text.ifBlank { c.lastMessage }
                                }
                                if (isAppInForeground) {
                                    activeInAppDmAlert = InAppDmAlert(
                                        convId = c.id,
                                        senderUid = latest.senderUid,
                                        senderName = senderName,
                                        senderEmoji = senderProf?.avatarEmoji.orEmpty().ifBlank { "💬" },
                                        senderDpUri = senderProf?.customDpUri.orEmpty(),
                                        text = msgPreview,
                                        timestampMs = System.currentTimeMillis()
                                    )
                                    ZyroMessageNotificationHelper.playLoudInAppDmChime(shellContext)
                                } else {
                                    ZyroMessageNotificationHelper.showBackgroundDmNotification(
                                        context = shellContext,
                                        convId = c.id,
                                        senderName = senderName,
                                        messageText = msgPreview
                                    )
                                }
                            }
                        }
                    }
                }
            }
            LaunchedEffect(activeInAppDmAlert?.timestampMs) {
                if (activeInAppDmAlert != null) {
                    kotlinx.coroutines.delay(5200L)
                    activeInAppDmAlert = null
                }
            }

            LaunchedEffect(vm.isVerifiedOwner, appConfig.ownerZyroId) {
                if (vm.isVerifiedOwner && appConfig.ownerZyroId.isBlank() && !promptedOwnerBind) {
                    promptedOwnerBind = true
                    showBindOwnerDialog = true
                }
            }

            if (showBindOwnerDialog && vm.isVerifiedOwner) {
                var ownerIdDraft by remember(account.zyroId) { mutableStateOf(account.zyroId) }
                AlertDialog(
                    onDismissRequest = { showBindOwnerDialog = false },
                    containerColor = MidnightSurface,
                    title = { Text("Bind Your Owner ZYRO ID", color = ChampagneGold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Only your verified Owner Google account can activate Owner Panel. Bind your ZYRO ID so it is displayed across live-ops controls.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            OutlinedTextField(
                                value = ownerIdDraft,
                                onValueChange = { ownerIdDraft = it.uppercase() },
                                label = { Text("Owner ZYRO ID") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("bind_owner_id_dialog_input")
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (ownerIdDraft.isNotBlank()) {
                                    vm.updateAppConfig(ownerZyroId = ownerIdDraft.trim())
                                    showBindOwnerDialog = false
                                }
                            },
                            modifier = Modifier.testTag("confirm_bind_owner_id_button")
                        ) { Text("Bind Owner ID") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showBindOwnerDialog = false }) { Text("Later") }
                    }
                )
            }

            if (rechargeStoreOpen) {
                RechargeStoreDialog(
                    account = account,
                    rechargeWebsiteUrl = appConfig.rechargeWebsiteUrl,
                    appConfig = appConfig,
                    lookupProfile = lookupProfile,
                    lookupBusy = lookupBusy,
                    lookupError = lookupError,
                    onLookupId = vm::lookupZyroId,
                    onClearLookup = vm::clearLookupProfile,
                    onDismiss = { vm.setRechargeStoreOpen(false) },
                    onBuyRedPacketPack = vm::buyRedPacketPack,
                    onToast = vm::emitToast,
                    rooms = rooms,
                    onEnterRoom = { room ->
                        vm.setRechargeStoreOpen(false)
                        vm.joinRoom(room)
                    }
                )
            }

            // Full-screen Room Interior when joined and not minimized
            if (activeRoom != null && !roomMinimized) {
                Box(modifier = Modifier.fillMaxSize()) {
                RoomInteriorScreen(
                    account = account,
                    room = activeRoom!!,
                    profiles = profiles,
                    messages = roomMessages,
                    auditLogs = roomLogs,
                    emojiBurst = emojiBurst,
                    giftAnimation = giftAnimation,
                    vipEntranceBanner = vipEntranceBanner,
                    onClearEmojiBurst = vm::clearEmojiBurst,
                    onClearGiftAnimation = vm::clearGiftAnimation,
                    onClearVipEntrance = vm::clearVipEntranceBanner,
                    onOpenStore = { vm.setRechargeStoreOpen(true) },
                    onMinimize = vm::minimizeRoom,
                    onExitExplicitly = vm::exitRoomExplicitly,
                    onSendChat = { text, kind -> vm.sendRoomChat(activeRoom!!.id, text, kind) },
                    onSendGift = { gift, recipient, combo, pkTeam -> vm.sendGift(activeRoom!!, gift, recipient, combo, pkTeam) },
                    onSendFreeGift = { giftId, recipient -> vm.sendFreeGiftFromBag(activeRoom!!, giftId, recipient) },
                    onOpenBlindBox = vm::openBlindBox,
                    blindBoxWinEvent = lastBlindBoxWin,
                    onClearBlindBoxWin = vm::clearBlindBoxWin,
                    onStartPk = { mins, rLbl, bLbl -> vm.startPkBattle(activeRoom!!, mins, rLbl, bLbl) },
                    onInitiatePk = { mode, rule, mins, rLbl, bLbl -> vm.initiatePkBattle(activeRoom!!, mode, rule, mins, rLbl, bLbl) },
                    onStartPkTimer = { vm.startPkTimer(activeRoom!!) },
                    onCastPkVote = { team -> vm.castPkVote(activeRoom!!, team) },
                    onEndPk = { vm.endPkBattle(activeRoom!!) },
                    onOpenDirectChat = { uid, name ->
                        vm.minimizeRoom()
                        currentTab = MainTab.MESSAGES
                        vm.startConversation(name, "DIRECT", uid.takeIf { it.isNotBlank() && it != account.userId })
                    },
                    onAddFriendUser = { uid, name ->
                        vm.minimizeRoom()
                        currentTab = MainTab.MESSAGES
                        vm.addFriendAndGreet(uid, name)
                    },
                    onUpdateSettings = { t, a, p, gs, hq, cr, rp, bg, dp, dpUri ->
                        vm.updateRoomSettings(activeRoom!!.id, t, a, p, gs, hq, cr, rp, bg, dp, dpUri, activeRoom!!.level.toInt())
                    },
                    onToggleMusic = { play, title, url -> vm.toggleMusic(activeRoom!!, play, title, url) },
                    onSelectGame = { g, m -> vm.selectRoomGame(activeRoom!!, g, m) },
                    onLogModeration = { act, det -> vm.logRoomModeration(activeRoom!!.id, act, det) },
                    onSwitchMode = { cat -> vm.switchRoomCategory(activeRoom!!, cat) },
                    onLaunchRedPacket = { amt, cnt, timerSec -> vm.launchRedPacket(activeRoom!!, amt, cnt, timerSec) },
                    onToggleFollowJoin = { vm.toggleRoomFollowJoin(activeRoom!!) },
                    onKickOrBlockMember = { id, name, blk -> vm.kickOrBlockMember(activeRoom!!, id, name, blk) },
                    onUnblockMember = { id -> vm.unblockRoomMember(activeRoom!!, id) },
                    onUseDoubleCard = { vm.activateDoublePointsCard(activeRoom!!) },
                    onUseBackpackRedPacket = { itemId, timerSec -> vm.useBackpackRedPacket(activeRoom!!, itemId, timerSec) },
                    onUseBackpackFreeGift = { recip -> vm.useBackpackFreeGift(activeRoom!!, recip) },
                    onSaveProfile = vm::saveProfile,
                    onToggleSeatLock = { idx -> vm.toggleSeatLock(activeRoom!!, idx) },
                    onToggleSeatMute = { idx -> vm.toggleSeatMute(activeRoom!!, idx) },
                    onSitOnSeat = { idx -> vm.sitOnSeat(activeRoom!!, idx) },
                    onRemoveFromSeat = { idx -> vm.removeFromSeat(activeRoom!!, idx) },
                    onBatchSeatControl = { act -> vm.batchSeatControl(activeRoom!!, act) },
                    onToggleRoomAdmin = { uid, name -> vm.toggleRoomAdmin(activeRoom!!, uid, name) },
                    onToggleRoomCoLeader = { uid, name -> vm.toggleRoomCoLeader(activeRoom!!, uid, name) },
                    onSetRoomPassword = { enabled, pin -> vm.setRoomPassword(activeRoom!!.id, enabled, pin) },
                    onClaimRedPacketRain = vm::claimRedPacketRainShare,
                    activeRedPacketEvent = activeRedPacketEvent,
                    activeRedPacketClaims = activeRedPacketClaims,
                    roomDailyExp = activeRoomDailyExp,
                    myRoomDailyExp = myRoomDailyExp,
                    onJoinRedPacketEvent = { pid -> vm.joinRedPacketEvent(activeRoom!!, pid) },
                    onRecordRedPacketTapper = { pid -> vm.recordRedPacketTapper(activeRoom!!.id, pid) },
                    onFinalizeExpiredRedPacket = { pid -> vm.finalizeExpiredRedPacketEvent(activeRoom!!.id, pid) },
                    onClaimRedPacketWithId = { r, taps, pid -> vm.claimRedPacketRainShare(r, taps, pid) },
                    onInstantClaimRedPacket = { r, pid, cb -> vm.instantClaimRedPacket(r, pid, cb) },
                    onTriggerInviteAgent = { vm.sendRoomInvitationAgent(activeRoom!!) },
                    viewedGuards = viewedGuards,
                    onLoadGuardsForUser = vm::loadGuardsForUser,
                    onProtectUser = vm::protectUser,
                    seatEmojiMap = seatEmojiMap,
                    soundEnabled = appConfig.giftSoundEnabled,
                    reduceEffects = appConfig.reduceEffectsEnabled,
                    comboEnabled = appConfig.comboEnabled,
                    comboTimeoutSec = appConfig.comboTimeoutSec,
                    giftSendInFlight = giftSendInFlight,
                    onSendLiveEmoji = { def -> vm.sendLiveEmoji(activeRoom!!.id, def) },
                    onSendGiftWithResult = { gift, recipient, qty, pkTeam, isComboStep, onResult ->
                        val room = activeRoom!!
                        val trimmed = recipient.trim()
                        val matchedUid = if (trimmed.equals(room.ownerName.trim(), ignoreCase = true)) {
                            room.ownerUid
                        } else {
                            com.example.data.ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries).values
                                .firstOrNull { it.name.trim().equals(trimmed, ignoreCase = true) || it.uid == trimmed }?.uid
                                ?: profiles.firstOrNull {
                                    it.displayName.trim().equals(trimmed, ignoreCase = true) ||
                                        it.zyroId.trim().equals(trimmed, ignoreCase = true) ||
                                        it.userId == trimmed
                                }?.userId.orEmpty()
                        }
                        vm.sendGift(
                            room = room,
                            gift = gift,
                            recipientName = recipient,
                            comboCount = qty,
                            pkTeam = pkTeam,
                            isComboStep = isComboStep,
                            explicitRecipientUid = matchedUid,
                            onResult = onResult
                        )
                    },
                    friendUids = friendUids,
                    onClearRoomChat = vm::clearRoomChat,
                    isVerifiedOwner = vm.isVerifiedOwner,
                    onEquipFrame = vm::equipFrameById,
                    onUnequipFrame = vm::unequipFrame,
                    onEquipEntrance = { eid ->
                        val item = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == eid }
                            ?: if (eid == com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_ID) {
                                com.example.data.ShopCatalogEntry(
                                    id = eid,
                                    tab = "Voice Room",
                                    section = "Entrance Effects",
                                    name = com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_NAME,
                                    emoji = "👑",
                                    description = "Permanent exclusive Owner Royal Entrance",
                                    currency = "EARNED",
                                    price = 0L,
                                    priceLabel = "Permanent"
                                )
                            } else null
                        item?.let { vm.equipCatalogShopItem(it) }
                    },
                    onUnequipEntrance = vm::unequipEntrance,
                    onEquipSeat = { sid ->
                        val item = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == sid }
                            ?: if (sid == com.example.data.ZyroDomainRules.ZYRO_OWNER_SEAT_ID) {
                                com.example.data.ShopCatalogEntry(
                                    id = sid,
                                    tab = "Voice Room",
                                    section = "Seat Effects",
                                    name = com.example.data.ZyroDomainRules.ZYRO_OWNER_SEAT_NAME,
                                    emoji = "👑",
                                    description = "Permanent exclusive Owner Royal Throne",
                                    currency = "EARNED",
                                    price = 0L,
                                    priceLabel = "Permanent"
                                )
                            } else null
                        item?.let { vm.equipCatalogShopItem(it) }
                    },
                    onUnequipSeat = vm::unequipSeat,
                    onEquipBubble = { bid ->
                        com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == bid }?.let { vm.equipCatalogShopItem(it) }
                    },
                    onUnequipBubble = vm::unequipBubble,
                    voiceStatus = voiceStatus,
                    liveMicEnabled = liveMicEnabled,
                    userStickers = vm.userStickers.collectAsStateWithLifecycle().value,
                    appConfig = appConfig,
                    onAddSongToQueue = { title, artist, url -> vm.addSongToRoomQueue(activeRoom!!, title, artist, url) },
                    onUpdateMusicQueue = { q, idx, play, rep, vol, pos ->
                        vm.updateRoomMusicQueue(activeRoom!!, q, idx, play, rep, vol, pos)
                    },
                    onUpdateMusicQueueMode = { mode ->
                        vm.updateRoomMusicQueue(
                            room = activeRoom!!,
                            queueMode = mode,
                            auditAction = "MUSIC_MODE",
                            auditDetail = "Switched queue mode to $mode"
                        )
                    },
                    memberGroupEntries = activeMemberGroupEntries,
                    memberGroupConfig = activeMemberGroupConfig,
                    onClaimMemberGroupPrivilege = { lvl, ownerOnly ->
                        vm.claimMemberGroupPrivilege(activeRoom!!, lvl, ownerOnly)
                    },
                    onSaveMemberGroupConfig = { name, days ->
                        vm.updateMemberGroupConfig(activeRoom!!, name, days)
                    },
                    onAddVideoToQueue = { title, url -> vm.addVideoToRoomQueue(activeRoom!!, title, url) },
                    onUpdateVideoPlayback = { q, idx, play, pos ->
                        vm.updateRoomVideoPlayback(activeRoom!!, q, idx, play, pos)
                    },
                    onSaveUserSticker = vm::saveUserSticker,
                    onReorderUserStickers = vm::reorderUserStickers,
                    onDeleteUserSticker = vm::deleteUserSticker,
                    onSendRoomPhoto = { b64, caption -> vm.sendRoomPhoto(activeRoom!!.id, b64, caption) },
                    onLoadRoomPhoto = { photoId -> vm.loadRoomPhotoBase64(activeRoom!!.id, photoId) },
                    onDeleteRoomMessage = { msgId, photoId -> vm.deleteRoomMessage(activeRoom!!, msgId, photoId) },
                    onReportRoomPhoto = { msgId, photoId, reason -> vm.reportRoomPhoto(activeRoom!!.id, msgId, photoId, reason) },
                    onToggleLiveMic = { enabled ->
                        voiceScope.launch {
                            val ok = liveKitManager.setMicrophoneEnabled(enabled)
                            if (enabled) {
                                VoiceRoomForegroundService.start(voiceContext, activeRoomTitleForVoice.ifBlank { "ZYRO Voice Room" })
                            }
                            if (enabled && !ok && voiceStatus.state == com.example.data.VoiceConnectionState.TOKEN_PENDING) {
                                vm.emitRoomToast("Voice token server unavailable. Please retry in a moment.")
                            }
                        }
                    },
                    onToggleLiveSpeaker = { enabled ->
                        liveKitManager.setSpeakerOutputEnabled(enabled)
                        if (!enabled) {
                            if (RoomMusicService.currentVolumeSetting > 0.01f) {
                                lastNonZeroMusicVol = RoomMusicService.currentVolumeSetting
                            }
                            RoomMusicService.setVolume(voiceContext, 0f)
                        } else {
                            RoomMusicService.setVolume(voiceContext, lastNonZeroMusicVol.coerceIn(0.05f, 1f))
                        }
                    },
                    onToggleHighQualityAudio = { enableHq ->
                        val rm = activeRoom
                        if (rm != null && rm.permanent) {
                            vm.updateRoomSettings(
                                roomId = rm.id,
                                title = rm.title,
                                announcement = rm.announcement,
                                partnerSeatEnabled = rm.partnerSeatEnabled,
                                guestSeatsEnabled = rm.guestSeatsEnabled,
                                highQualityAudio = enableHq,
                                chatRestricted = rm.chatRestricted,
                                redPacketsDisabled = rm.redPacketsDisabled,
                                bgStyle = rm.bgStyle,
                                roomDpEmoji = rm.roomDpEmoji,
                                roomDpUri = rm.roomDpUri,
                                currentRoomLevel = rm.level.toInt()
                            )
                        }
                    },
                    onRetryVoice = {
                        val rid = activeRoom?.id
                        if (!rid.isNullOrBlank()) {
                            voiceScope.launch {
                                liveKitManager.connectRoom(
                                    roomId = rid,
                                    roomTitle = activeRoomTitleForVoice,
                                    userName = currentUserDisplayName.ifBlank { "ZYRO User" },
                                    livekitUrl = appConfig.livekitUrl,
                                    tokenServerUrl = appConfig.livekitTokenServerUrl,
                                    highQualityAudio = activeRoomHqAudio,
                                    forceReconnect = true
                                )
                            }
                        }
                    },
                    onToast = vm::emitRoomToast
                )
                SnackbarHost(
                    hostState = roomSnackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 68.dp)
                )
                GlobalRedPacketBanner(
                    rooms = rooms,
                    activeRoomId = activeRoom!!.id,
                    onEnterRoom = vm::joinRoom,
                    modifier = Modifier.align(Alignment.TopCenter),
                    applyInsets = true
                )
                GlobalGiftBanner(
                    broadcasts = globalGiftBroadcasts,
                    activeRoomId = activeRoom!!.id,
                    onJoinRoomById = { targetRoomId ->
                        rooms.firstOrNull { it.id == targetRoomId }?.let(vm::joinRoom)
                    },
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
                    applyInsets = true
                )
                }
                return
            }

            // Secondary Owner / Admin Panels
            if (showOwnerPanel && vm.isVerifiedOwner) {
                OwnerPanelScreen(
                    ownerFallbackZyroId = account.zyroId,
                    appConfig = appConfig,
                    roomsCount = rooms.size,
                    rooms = rooms,
                    profiles = profiles,
                    profilesCount = profiles.size,
                    openReportsCount = reports.count { it.status == "OPEN" },
                    events = events,
                    shopItems = shopItems,
                    admins = adminsList,
                    auditLogs = globalLogs,
                    topupOrders = allTopupOrders,
                    previewGiftEvent = giftAnimation,
                    onBack = { showOwnerPanel = false },
                    onUpdateConfig = { ownerId, webUrl, lkUrl, banner, maint, lvl2, mult, reb, growth, bonus, fee ->
                        vm.updateAppConfig(
                            ownerZyroId = ownerId,
                            rechargeWebsiteUrl = webUrl,
                            livekitUrl = lkUrl,
                            announcementBanner = banner,
                            maintenanceMode = maint,
                            roomLevel2Threshold = lvl2,
                            giftPointMultiplier = mult,
                            rebatePercent = reb,
                            roomGrowthRatePct = growth,
                            bonusMultiplierPct = bonus,
                            redPacketFeePct = fee
                        )
                    },
                    onUpdatePaymentServerUrl = { url ->
                        vm.updateAppConfig(paymentServerUrl = url)
                    },
                    onUpdateLivekitTokenUrl = { url ->
                        vm.updateAppConfig(livekitTokenServerUrl = url)
                    },
                    onUpdatePart3Config = { frameDays, maxReturnPct ->
                        vm.updateAppConfig(
                            defaultFrameDurationDays = frameDays,
                            maxGiftReturnPct = maxReturnPct
                        )
                    },
                    onUpdateFxConfig = { grand, sound, reduce, combo, timeoutSec, durMs, overrides ->
                        vm.updateAppConfig(
                            grandAnimationsEnabled = grand,
                            giftSoundEnabled = sound,
                            reduceEffectsEnabled = reduce,
                            comboEnabled = combo,
                            comboTimeoutSec = timeoutSec,
                            giftDurationMs = durMs,
                            giftLevelOverrides = overrides
                        )
                    },
                    onPreviewGift = { gift, lvl -> vm.previewGiftAnimation(gift, lvl) },
                    onClearPreviewGift = vm::clearGiftAnimation,
                    onSaveMasterConfig = vm::updateMasterConfig,
                    onMarkOrderPaid = vm::markOrderPaid,
                    onUpdateOrderNote = vm::updateOrderNote,
                    onUpdateCoinPackRates = vm::updateCoinPackRates,
                    onBackfillPublicIds = vm::backfillPublicProfiles,
                    onUpdateWeeklyPacks = { w1t, w1p, w1g, w1fg, w1e, w2t, w2p, w2g, w2fg, w2e ->
                        vm.updateAppConfig(
                            weekly1Title = w1t,
                            weekly1PriceRs = w1p,
                            weekly1Gold = w1g,
                            weekly1FreeGifts = w1fg,
                            weekly1Entrance = w1e,
                            weekly2Title = w2t,
                            weekly2PriceRs = w2p,
                            weekly2Gold = w2g,
                            weekly2FreeGifts = w2fg,
                            weekly2Entrance = w2e
                        )
                    },
                    onCreateEvent = vm::createEvent,
                    onUpdateEventStatus = vm::updateEventStatus,
                    onDeleteEvent = vm::deleteEvent,
                    onUpsertShopItem = vm::upsertShopItem,
                    onDeleteShopItem = vm::deleteShopItem,
                    onGrantCoins = vm::grantCoins,
                    onAdjustCoins = vm::adjustCoins,
                    onGrantVipDays = vm::grantVipDays,
                    onSetZyroOwnerFrame = vm::setZyroOwnerFrame,
                    onSetZyroOwnerEntrance = vm::setZyroOwnerEntrance,
                    onSetZyroOwnerSeat = vm::setZyroOwnerSeat,
                    onAdjustRoomPoints = vm::adjustRoomPoints,
                    onCloseRoom = vm::forceCloseRoom,
                    onSetAdmin = vm::setAdminRole,
                    onToast = vm::emitToast
                )
                return
            }
            if (showAdminPanel && isAdmin) {
                AdminPanelScreen(
                    reports = reports,
                    auditLogs = globalLogs,
                    rooms = rooms,
                    onBack = { showAdminPanel = false },
                    onResolveReport = vm::resolveReport,
                    onAdjustCoins = vm::adminAdjustCoins,
                    onBanUser = vm::adminBanUser,
                    onCloseRoom = vm::forceCloseRoom
                )
                return
            }

            // Adaptive Main Shell (NavigationBar on Compact, NavigationRail on Expanded)
            BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = ObsidianVoid,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            Surface(
                                color = Color(0xFF1E1442),
                                tonalElevation = 8.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(width = 1.dp, color = ChampagneGold.copy(alpha = 0.28f))
                            ) {
                                NavigationBar(
                                    containerColor = Color(0xFF1E1442),
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        val hasUnreadDot = (tab == MainTab.MESSAGES && (conversations.any { !it.recipientReplied && it.initiatorUid != account.userId && it.initiatorUid.isNotBlank() } || notifications.any { !it.readFlag })) ||
                                            (tab == MainTab.ME && notifications.any { !it.readFlag })
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                BadgedBox(
                                                    badge = {
                                                        if (hasUnreadDot) {
                                                            Badge(containerColor = Color(0xFFEF4444))
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                }
                                            },
                                            label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = Color(0xFF1E1442),
                                                selectedTextColor = ChampagneGold,
                                                indicatorColor = ChampagneGold,
                                                unselectedIconColor = Color(0xFFC5B9E8),
                                                unselectedTextColor = Color(0xFFC5B9E8)
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = Color(0xFF1E1442),
                                    contentColor = Color(0xFFC5B9E8),
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label,
                                                    tint = if (selected) Color(0xFF1E1442) else Color(0xFFC5B9E8)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    tab.label,
                                                    color = if (selected) ChampagneGold else Color(0xFFC5B9E8)
                                                )
                                            },
                                            colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                                selectedIconColor = Color(0xFF1E1442),
                                                selectedTextColor = ChampagneGold,
                                                indicatorColor = ChampagneGold,
                                                unselectedIconColor = Color(0xFFC5B9E8),
                                                unselectedTextColor = Color(0xFFC5B9E8)
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                when (currentTab) {
                                    MainTab.HOME -> HomeScreen(
                                        account = account,
                                        rooms = rooms,
                                        profiles = profiles,
                                        events = events,
                                        families = families,
                                        unreadNotifs = notifications.count { !it.readFlag },
                                        announcementBanner = appConfig.announcementBanner,
                                        maintenanceMode = appConfig.maintenanceMode,
                                        rebatePercent = appConfig.rebatePercent,
                                        rechargeWebsiteUrl = appConfig.rechargeWebsiteUrl,
                                        appConfig = appConfig,
                                        onClaimDaily = vm::claimDailyReward,
                                        onClaimWeeklyBonus = vm::claimWeeklyBonus,
                                        onCompleteTask = vm::completeTask,
                                        onClaimEventMilestone = vm::claimEventMilestone,
                                        onJoinRoom = vm::joinRoom,
                                        onStartDirectChat = { p ->
                                            currentTab = MainTab.MESSAGES
                                            vm.startConversation(p.displayName, "DIRECT", p.userId.takeIf { it.isNotBlank() && it != account.userId })
                                        },
                                        onOpenFriends = { currentTab = MainTab.MESSAGES },
                                        onOpenNotifications = { currentTab = MainTab.ME },
                                        onOpenStore = { vm.setRechargeStoreOpen(true) },
                                        onOpenShop = {
                                            currentTab = MainTab.ME
                                            openShopSignal += 1
                                        },
                                        onReportUser = { reportTargetZyroId = it },
                                        onToast = vm::emitToast
                                    )
                                    MainTab.VOICE -> VoiceRoomDirectoryScreen(
                                        account = account,
                                        rooms = rooms,
                                        relatedRoomIds = relatedRoomIds,
                                        followedRoomIds = followedRoomIds,
                                        onJoinRoom = vm::joinRoom,
                                        onToggleFollow = vm::toggleFollowRoom,
                                        onCreateRoom = vm::createRoom,
                                        isAppOwner = vm.isCurrentUserAppOwner() || vm.isVerifiedOwner
                                    )
                                    MainTab.MESSAGES -> MessagesScreen(
                                        account = account,
                                        conversations = conversations,
                                        profiles = profiles,
                                        notifications = notifications,
                                        rooms = rooms,
                                        events = events,
                                        activeConvId = activeConvId,
                                        activeMessages = activeConvMessages,
                                        rechargeWebsiteUrl = appConfig.rechargeWebsiteUrl,
                                        onOpenConv = vm::openConversation,
                                        onStartConv = vm::startConversation,
                                        onAddFriend = vm::addFriendAndGreet,
                                        onSendMessage = vm::sendConvMessage,
                                        onAcceptChat = vm::acceptChatRequest,
                                        onToggleFlags = vm::updateConversationFlags,
                                        onDeleteConv = vm::deleteConversation,
                                        onReportZyroId = { reportTargetZyroId = it },
                                        onJoinRoom = vm::joinRoom,
                                        onOpenStore = { vm.setRechargeStoreOpen(true) },
                                        onOpenShop = {
                                            currentTab = MainTab.ME
                                            openShopSignal += 1
                                        },
                                        onClaimEventMilestone = vm::claimEventMilestone,
                                        onSendDirectGift = vm::sendDirectGift,
                                        onToast = vm::emitToast
                                    )
                                    MainTab.DISCOVER -> DiscoverScreen(
                                        account = account,
                                        movements = movements,
                                        profiles = profiles,
                                        families = families,
                                        shopItems = shopItems,
                                        onPublishMovement = vm::publishMovement,
                                        onLikeMovement = vm::likeMovement,
                                        onLinkCp = vm::linkCp,
                                        onUnlinkCp = vm::unlinkCp,
                                        onCreateFamily = vm::createFamily,
                                        onJoinFamily = vm::joinFamily,
                                        onCompleteFamilyTask = vm::completeFamilyTask,
                                        onDonateFamilyFund = vm::donateToFamilyFund,
                                        onRunFamilyGacha = vm::runFamilyGacha,
                                        onUpdateFamilyIdentity = vm::updateFamilyIdentity,
                                        onBuyShopItem = vm::buyShopItem,
                                        onEquipShopItem = vm::equipShopItem,
                                        onOpenStore = { vm.setRechargeStoreOpen(true) },
                                        onOpenFamilyChat = { famName ->
                                            currentTab = MainTab.MESSAGES
                                            val fam = conversations.firstOrNull { it.kind == "FAMILY" }
                                            if (fam != null) vm.openConversation(fam.id)
                                            else vm.startConversation("$famName Chat", "FAMILY", null)
                                        },
                                        onReportZyroId = { reportTargetZyroId = it },
                                        onToast = vm::emitToast
                                    )
                                    MainTab.ME -> MeScreen(
                                        account = account,
                                        isVerifiedOwner = vm.isVerifiedOwner,
                                        isAdmin = isAdmin,
                                        ownerZyroId = appConfig.ownerZyroId,
                                        rechargeWebsiteUrl = appConfig.rechargeWebsiteUrl,
                                        ledger = ledger,
                                        notifications = notifications,
                                        guards = myGuards,
                                        giftWall = myGiftWall,
                                        topupOrders = myTopupOrders,
                                        rooms = rooms,
                                        families = families,
                                        profiles = profiles,
                                        aiBusy = aiBusy,
                                        aiError = aiError,
                                        onSaveProfile = vm::saveProfile,
                                        onUpdatePrivacy = vm::updatePrivacy,
                                        onRunJudgeAgent = vm::runJudgeAgentAward,
                                        onOpenStore = { vm.setRechargeStoreOpen(true) },
                                        onOpenRoom = vm::joinRoom,
                                        onOpenReportDialog = { reportTargetZyroId = "" },
                                        onOpenOwnerPanel = { showOwnerPanel = true },
                                        onOpenBindOwnerId = { showBindOwnerDialog = true },
                                        onOpenAdminPanel = { showAdminPanel = true },
                                        onPurchaseCatalogItem = vm::purchaseCatalogShopItem,
                                        onEquipCatalogItem = vm::equipCatalogShopItem,
                                        onEquipFrame = vm::equipFrameById,
                                        onUnequipFrame = vm::unequipFrame,
                                        onUnequipBubble = vm::unequipBubble,
                                        onUnequipEntrance = vm::unequipEntrance,
                                        onUnequipSeat = vm::unequipSeat,
                                        onClearExpiredFrame = vm::clearExpiredEquippedFrame,
                                        onRestoreVipMembership = vm::restoreVipMembership,
                                        onToast = vm::emitToast,
                                        openShopSignal = openShopSignal,
                                        onSignOut = onSignOut
                                    )
                                }
                            }
                        }

                        // Draggable Minimized Room Floating Overlay Bubble (move anywhere on screen!)
                        if (activeRoom != null && roomMinimized) {
                            DraggableMinimizedRoomOverlay(
                                roomTitle = activeRoom!!.title,
                                onRestore = vm::restoreRoom,
                                onExit = vm::exitRoomExplicitly,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Global Floating Top Marquee Banners for Red Packets & Luxury Gifts across all screens
                        GlobalRedPacketBanner(
                            rooms = rooms,
                            activeRoomId = activeRoom?.takeIf { !roomMinimized }?.id,
                            onEnterRoom = vm::joinRoom,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                        GlobalGiftBanner(
                            broadcasts = globalGiftBroadcasts,
                            activeRoomId = activeRoom?.takeIf { !roomMinimized }?.id,
                            onJoinRoomById = { targetRoomId ->
                                rooms.firstOrNull { it.id == targetRoomId }?.let(vm::joinRoom)
                            },
                            modifier = Modifier.align(Alignment.TopCenter)
                        )

                        // Strict Online-Only Overlay when device loses real internet connection
                        if (!isDeviceOnline) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ObsidianVoid.copy(alpha = 0.94f))
                                    .clickable(enabled = true) {}
                                    .testTag("offline_blocking_overlay"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = MidnightSurface,
                                    shape = RoundedCornerShape(24.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ChampagneGold),
                                    modifier = Modifier.padding(horizontal = 28.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.WifiOff,
                                            contentDescription = "No internet connection",
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Text(
                                            "Internet Required",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            "ZYRO runs strictly online. Please turn on mobile data or Wi-Fi to continue.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                        CircularProgressIndicator(
                                            color = ElectricCyan,
                                            modifier = Modifier.size(28.dp),
                                            strokeWidth = 3.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reporter Agent Dialog
            if (reportTargetZyroId != null) {
                var targetId by remember(reportTargetZyroId) { mutableStateOf(reportTargetZyroId.orEmpty()) }
                var category by remember { mutableStateOf("Harassment") }
                var evidence by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { reportTargetZyroId = null },
                    containerColor = MidnightSurface,
                    title = { Text("Reporter Agent Review") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = targetId, onValueChange = { targetId = it }, label = { Text("Target ZYRO ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (Spam, Harassment, Fraud)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = evidence, onValueChange = { if (it.length <= 600) evidence = it }, label = { Text("Evidence Description") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                            Text(
                                "AI Reporter Agent reviews evidence per policy and recommends Chat Ban, 1-day, 7-day, or Permanent Ban.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val t = targetId.ifBlank { "UNKNOWN" }
                                val e = evidence
                                reportTargetZyroId = null
                                vm.submitReportWithAiReview(t, category, e)
                            },
                            enabled = evidence.isNotBlank() && !aiBusy
                        ) { Text("Submit & Review") }
                    },
                    dismissButton = { TextButton(onClick = { reportTargetZyroId = null }) { Text("Cancel") } }
                )
            }
            // In-App Floating Top DM Notification Banner (visible even inside Voice Rooms!)
            activeInAppDmAlert?.let { alert ->
                Box(modifier = Modifier.fillMaxSize()) {
                    InAppDmNotificationBanner(
                        alert = alert,
                        onTap = {
                            val cid = alert.convId
                            activeInAppDmAlert = null
                            vm.minimizeRoom()
                            currentTab = MainTab.MESSAGES
                            vm.openConversation(cid)
                        },
                        onDismiss = { activeInAppDmAlert = null },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DraggableMinimizedRoomOverlay(
    roomTitle: String,
    onRestore: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    BoxWithConstraints(modifier = modifier) {
        val maxW = with(density) { (maxWidth - 220.dp).toPx().coerceAtLeast(0f) }
        val maxH = with(density) { (maxHeight - 110.dp).toPx().coerceAtLeast(0f) }
        val clampedX = offsetX.coerceIn(-maxW / 2f, maxW / 2f)
        val clampedY = offsetY.coerceIn(-maxH, 0f)
        Surface(
            color = GoldContainer.copy(alpha = 0.96f),
            shape = RoundedCornerShape(50),
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                .pointerInput(maxW, maxH) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount.x).coerceIn(-maxW / 2f, maxW / 2f)
                        offsetY = (offsetY + dragAmount.y).coerceIn(-maxH, 0f)
                    }
                }
                .border(1.5.dp, ChampagneGold, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .clickable { onRestore() }
                .testTag("minimized_room_bar")
        ) {
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = "Live room", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.width(126.dp)) {
                    Text(
                        roomTitle.ifBlank { "Voice Room" },
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Drag · Tap to return",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onExit) {
                    Icon(Icons.Filled.Close, contentDescription = "Exit room", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun InAppDmNotificationBanner(
    alert: InAppDmAlert,
    onTap: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xF5191038),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.8f)),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onTap() }
            .testTag("in_app_dm_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            com.example.ui.screens.UserAvatarCircle(
                avatarEmoji = alert.senderEmoji,
                customDpUri = alert.senderDpUri,
                size = 38.dp,
                borderColor = ChampagneGold,
                borderWidth = 1.5.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        alert.senderName,
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampagneGold,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("• now", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                }
                Text(
                    alert.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Dismiss alert", tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

