package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.media.AudioManager
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AuditLogEntry
import com.example.data.GiftAnimationEvent
import com.example.data.GiftCatalogItem
import com.example.data.GuardRecord
import com.example.data.PublicProfile
import com.example.data.RedPacketClaimDoc
import com.example.data.RedPacketEventDoc
import com.example.data.RoomDailyExpDoc
import com.example.data.RoomDoc
import com.example.data.RoomMessage
import com.example.data.RoomUserDailyExpDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

@Composable
fun RoomInteriorScreen(
    account: UserAccount,
    room: RoomDoc,
    profiles: List<PublicProfile> = emptyList(),
    messages: List<RoomMessage>,
    auditLogs: List<AuditLogEntry>,
    emojiBurst: String?,
    giftAnimation: GiftAnimationEvent?,
    vipEntranceBanner: String?,
    onClearEmojiBurst: () -> Unit,
    onClearGiftAnimation: () -> Unit,
    onClearVipEntrance: () -> Unit,
    onOpenStore: () -> Unit,
    onMinimize: () -> Unit,
    onExitExplicitly: () -> Unit,
    onSendChat: (String, String) -> Unit,
    onSendGift: (GiftCatalogItem, String, Int, String?) -> Unit,
    onSendFreeGift: (String, String) -> Unit = { _, _ -> },
    onOpenBlindBox: (Int) -> Unit = {},
    blindBoxWinEvent: com.example.data.BlindBoxWinEvent? = null,
    onClearBlindBoxWin: () -> Unit = {},
    onStartPk: (Int, String, String) -> Unit = { _, _, _ -> },
    onInitiatePk: (String, String, Int, String, String) -> Unit = { _, _, mins, r, b -> onStartPk(mins, r, b) },
    onStartPkTimer: () -> Unit = {},
    onCastPkVote: (String) -> Unit = {},
    onEndPk: () -> Unit = {},
    onOpenDirectChat: (String, String) -> Unit = { _, _ -> },
    onAddFriendUser: (String, String) -> Unit = { u, n -> onOpenDirectChat(u, n) },
    onUpdateSettings: (String, String, Boolean, Boolean, Boolean, Boolean, Boolean, String, String, String) -> Unit,
    onToggleMusic: (Boolean, String, String) -> Unit,
    onSelectGame: (String, String) -> Unit,
    onLogModeration: (String, String) -> Unit,
    onSwitchMode: (String) -> Unit = {},
    onLaunchRedPacket: (Long, Int, Int) -> Unit = { _, _, _ -> },
    onToggleFollowJoin: () -> Unit = {},
    onKickOrBlockMember: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onUnblockMember: (String) -> Unit = {},
    onUseDoubleCard: () -> Unit = {},
    onUseBackpackRedPacket: (String, Int) -> Unit = { _, _ -> },
    onUseBackpackFreeGift: (String) -> Unit = {},
    onSaveProfile: (String, String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onToggleSeatLock: (Int) -> Unit = {},
    onToggleSeatMute: (Int) -> Unit = {},
    onSitOnSeat: (Int) -> Unit = {},
    onRemoveFromSeat: (Int) -> Unit = {},
    onBatchSeatControl: (String) -> Unit = {},
    onToggleRoomAdmin: (String, String) -> Unit = { _, _ -> },
    onToggleRoomCoLeader: (String, String) -> Unit = { _, _ -> },
    viewedGuards: List<GuardRecord> = emptyList(),
    onLoadGuardsForUser: (String) -> Unit = {},
    onProtectUser: (String, String) -> Unit = { _, _ -> },
    seatEmojiMap: Map<String, LiveEmojiBurst> = emptyMap(),
    soundEnabled: Boolean = true,
    reduceEffects: Boolean = false,
    comboEnabled: Boolean = true,
    comboTimeoutSec: Long = 6L,
    giftSendInFlight: Boolean = false,
    onSendLiveEmoji: ((ZyroLiveEmojiDef) -> Unit)? = null,
    onSendGiftWithResult: ((GiftCatalogItem, String, Int, String?, Boolean, (Boolean, String?) -> Unit) -> Unit)? = null,
    onClearRoomChat: () -> Unit = {},
    onSetRoomPassword: (Boolean, String) -> Unit = { _, _ -> },
    onClaimRedPacketRain: (RoomDoc, Int) -> Unit = { _, _ -> },
    activeRedPacketEvent: RedPacketEventDoc? = null,
    activeRedPacketClaims: List<RedPacketClaimDoc> = emptyList(),
    roomDailyExp: RoomDailyExpDoc? = null,
    myRoomDailyExp: RoomUserDailyExpDoc? = null,
    onJoinRedPacketEvent: (String) -> Unit = {},
    onRecordRedPacketTapper: (String) -> Unit = {},
    onFinalizeExpiredRedPacket: (String) -> Unit = {},
    onClaimRedPacketWithId: (RoomDoc, Int, String) -> Unit = { r, c, _ -> onClaimRedPacketRain(r, c) },
    onInstantClaimRedPacket: ((RoomDoc, String, (Result<Long>) -> Unit) -> Unit)? = null,
    onTriggerInviteAgent: () -> Unit,
    isVerifiedOwner: Boolean = false,
    onEquipFrame: (String) -> Unit = {},
    onUnequipFrame: () -> Unit = {},
    onEquipEntrance: (String) -> Unit = {},
    onUnequipEntrance: () -> Unit = {},
    onEquipSeat: (String) -> Unit = {},
    onUnequipSeat: () -> Unit = {},
    onEquipBubble: (String) -> Unit = {},
    onUnequipBubble: () -> Unit = {},
    voiceStatus: com.example.data.VoiceRoomStatus = com.example.data.VoiceRoomStatus(),
    liveMicEnabled: Boolean = false,
    onToggleLiveMic: (Boolean) -> Unit = {},
    onToggleLiveSpeaker: (Boolean) -> Unit = {},
    onToggleHighQualityAudio: ((Boolean) -> Unit)? = null,
    onRetryVoice: () -> Unit = {},
    userStickers: List<com.example.data.UserStickerItem> = emptyList(),
    appConfig: com.example.data.AppConfigDoc = com.example.data.AppConfigDoc(),
    onAddSongToQueue: (String, String, String) -> Unit = { _, _, _ -> },
    onUpdateMusicQueue: (List<com.example.data.RoomSongEntry>?, Int?, Boolean?, String?, Float?, Long?) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateMusicQueueMode: (String) -> Unit = {},
    memberGroupEntries: List<com.example.data.MemberGroupEntryDoc> = emptyList(),
    memberGroupConfig: com.example.data.MemberGroupConfigDoc? = null,
    onClaimMemberGroupPrivilege: (Long, Boolean) -> Unit = { _, _ -> },
    onSaveMemberGroupConfig: (String, Long) -> Unit = { _, _ -> },
    onAddVideoToQueue: (String, String) -> Unit = { _, _ -> },
    onUpdateVideoPlayback: (List<com.example.data.RoomVideoEntry>?, Int?, Boolean?, Long?) -> Unit = { _, _, _, _ -> },
    onSaveUserSticker: (String, String) -> Unit = { _, _ -> },
    onReorderUserStickers: (List<com.example.data.UserStickerItem>) -> Unit = {},
    onDeleteUserSticker: (String) -> Unit = {},
    onSendRoomPhoto: (String, String) -> Unit = { _, _ -> },
    onLoadRoomPhoto: (suspend (String) -> String?)? = null,
    onDeleteRoomMessage: (String, String?) -> Unit = { _, _ -> },
    onReportRoomPhoto: (String, String, String) -> Unit = { _, _, _ -> },
    friendUids: Set<String> = emptySet(),
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val audioPlayer = remember { RoomAudioPlayer() }
    val isHighQualityActive = room.permanent && room.highQualityAudio
    androidx.compose.runtime.DisposableEffect(room.id) {
        onDispose { com.example.data.GiftAudioPlayer.stopCurrent() }
    }
    RoomVolumeStreamEffect(roomId = room.id, isHighQualityActive = isHighQualityActive)
    // Music keeps playing when minimizing the room or backgrounding the app; only explicit Exit stops it.
    // Device Back minimizes room to floating overlay rather than exiting
    BackHandler { onMinimize() }

    // Single source of truth: read mic state directly from app-level ZyroLiveKitManager.
    val micOn = liveMicEnabled
    var pendingMicEnableAfterPerm by remember { mutableStateOf(false) }
    var audioOutOn by remember { mutableStateOf(true) }
    var draftMessage by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    var showGifts by remember { mutableStateOf(false) }
    var giftInitialRecipient by remember { mutableStateOf<String?>(null) }
    var showEmoji by remember { mutableStateOf(false) }
    var showBoxes by remember { mutableStateOf(false) }
    var dailyWatchSeconds by remember(account.userId) { mutableIntStateOf(0) }
    var claimedDailyBoxes by remember(account.userId) { mutableStateOf(emptySet<Int>()) }
    var completedDailyTasks by remember(account.userId) { mutableStateOf(emptySet<String>()) }
    var dailyBoxStoreLoaded by remember(account.userId) { mutableStateOf(false) }
    var boxRewardPopup by remember { mutableStateOf<com.example.data.TimedBoxSpec?>(null) }

    val roomUiScope = rememberCoroutineScope()
    val roomJoinEpochMs = remember(account.userId, room.id) { System.currentTimeMillis() }
    var pendingPhotoPreviewB64 by remember { mutableStateOf<String?>(null) }
    var viewingPhotoMsg by remember { mutableStateOf<Triple<RoomMessage, String, String>?>(null) } // (msg, photoId, base64)
    val roomPhotoPicker = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            roomUiScope.launch {
                val res = withContext(Dispatchers.IO) {
                    com.example.data.RoomPhotoEncoder.encodeUriToBase64Jpeg(context, uri)
                }
                res.onSuccess { b64 -> pendingPhotoPreviewB64 = b64 }
                    .onFailure { onToast(it.message ?: "Could not load photo.") }
            }
        }
    }

    // Load persisted daily box state off the main thread WITHOUT ticking every second at room root
    // (fixes Part 4 #17 full-room redraw lag!)
    LaunchedEffect(account.userId) {
        val loaded = withContext(Dispatchers.IO) {
            Triple(
                DailyTreasureBoxStore.loadWatchSeconds(context, account.userId),
                DailyTreasureBoxStore.loadClaimedBoxes(context, account.userId),
                DailyTreasureBoxStore.loadCompletedTasks(context, account.userId)
            )
        }
        dailyWatchSeconds = loaded.first
        claimedDailyBoxes = loaded.second
        completedDailyTasks = loaded.third
        dailyBoxStoreLoaded = true
    }
    DisposableEffect(account.userId, room.id) {
        onDispose {
            if (dailyBoxStoreLoaded) {
                val elapsedSec = ((System.currentTimeMillis() - roomJoinEpochMs) / 1000L).toInt().coerceAtLeast(0)
                DailyTreasureBoxStore.saveWatchSeconds(context, account.userId, dailyWatchSeconds + elapsedSec)
            }
        }
    }
    val effectiveWatchSec = remember(dailyWatchSeconds, completedDailyTasks) {
        DailyTreasureBoxStore.effectiveWatchSeconds(dailyWatchSeconds, completedDailyTasks)
    }
    val readyDailyBoxCount = remember(effectiveWatchSec, claimedDailyBoxes, account.vipActive, account.vipExpiresAtMs) {
        DailyTreasureBoxStore.countReadyBoxes(
            effectiveWatchSec,
            claimedDailyBoxes,
            ZyroCatalog.isUserVipActive(account)
        )
    }
    var showRedPacket by remember { mutableStateOf(false) }
    var showBackpack by remember { mutableStateOf(false) }
    var showContribution by remember { mutableStateOf(false) }
    var showStartPk by remember { mutableStateOf(false) }
    var showChatComposer by remember { mutableStateOf(false) }
    var showMyProfileSheet by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var kickTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var selectedSeatIndex by remember { mutableStateOf<Int?>(null) }
    var selectedGiftBreakdownMsg by remember { mutableStateOf<RoomMessage?>(null) }

    // Live Gift Combo State (appears after first successful send; 5-7s countdown)
    var activeComboGift by remember { mutableStateOf<GiftCatalogItem?>(null) }
    var activeComboRecipient by remember { mutableStateOf("Owner") }
    var activeComboPkTeam by remember { mutableStateOf<String?>(null) }
    var activeComboCount by remember { mutableIntStateOf(0) }
    var comboDeadlineMs by remember { mutableStateOf(0L) }
    var comboRemainingRatio by remember { mutableStateOf(0f) }
    var comboHolding by remember { mutableStateOf(false) }
    val comboDurationMs = (comboTimeoutSec.coerceIn(5L, 7L)) * 1000L
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current

    fun dispatchGiftSend(gift: GiftCatalogItem, recipient: String, qty: Int, pkTeam: String?, isComboStep: Boolean) {
        val handleSuccess: () -> Unit = {
            ZyroEventPrefs.addEventGiftSpend(context, account.userId, gift.coinCost * qty.toLong())
            if (ZyroCatalog.isComboAllowed(gift.coinCost)) {
                val sameCombo = activeComboGift?.id == gift.id && activeComboRecipient == recipient && System.currentTimeMillis() < comboDeadlineMs
                activeComboGift = gift
                activeComboRecipient = recipient
                activeComboPkTeam = pkTeam
                activeComboCount = if (sameCombo) activeComboCount + qty else qty
                comboDeadlineMs = System.currentTimeMillis() + comboDurationMs
                comboRemainingRatio = 1f
            } else {
                // 5-50G gifts (e.g., Flower, Lollipop) cannot be sent in combo!
                comboHolding = false
                activeComboGift = null
                comboDeadlineMs = 0L
                comboRemainingRatio = 0f
            }
        }
        val handleFail: (String?) -> Unit = { msg ->
            comboHolding = false
            if (msg != null && msg.contains("Insufficient", ignoreCase = true)) {
                activeComboGift = null
                comboDeadlineMs = 0L
            }
        }
        if (onSendGiftWithResult != null) {
            onSendGiftWithResult(gift, recipient, qty, pkTeam, isComboStep) { ok, err ->
                if (ok) {
                    if ("gift" !in completedDailyTasks) {
                        completedDailyTasks = DailyTreasureBoxStore.markTaskCompleted(context, account.userId, "gift")
                    }
                    handleSuccess()
                } else {
                    handleFail(err)
                }
            }
        } else {
            onSendGift(gift, recipient, qty, pkTeam)
            if ("gift" !in completedDailyTasks) {
                completedDailyTasks = DailyTreasureBoxStore.markTaskCompleted(context, account.userId, "gift")
            }
            handleSuccess()
        }
    }

    LaunchedEffect(activeComboGift, comboDeadlineMs) {
        if (activeComboGift == null || comboDeadlineMs <= 0L) return@LaunchedEffect
        while (System.currentTimeMillis() < comboDeadlineMs) {
            comboRemainingRatio = ((comboDeadlineMs - System.currentTimeMillis()).toFloat() / comboDurationMs.toFloat()).coerceIn(0f, 1f)
            delay(80L)
        }
        activeComboGift = null
        activeComboCount = 0
        comboRemainingRatio = 0f
        comboHolding = false
    }

    LaunchedEffect(comboHolding) {
        if (!comboHolding) return@LaunchedEffect
        delay(280L)
        while (comboHolding) {
            val g = activeComboGift ?: break
            if (!giftSendInFlight) {
                if (account.goldCoins < g.coinCost) {
                    onToast("Insufficient Coins")
                    comboHolding = false
                    break
                }
                dispatchGiftSend(g, activeComboRecipient, 1, activeComboPkTeam, true)
            }
            delay(360L)
        }
    }
    var showTools by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showMusicPicker by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showRoomLevels by remember { mutableStateOf(false) }
    var showMemberGroup by remember { mutableStateOf(false) }
    var showGamePicker by remember { mutableStateOf(false) }
    var pendingModeSwitch by remember { mutableStateOf<String?>(null) }
    var guardTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var lastSeenLevel by remember(room.id) { mutableIntStateOf(room.level.toInt()) }
    var levelUpCongratsLevel by remember { mutableStateOf<Int?>(null) }
    var miniProfileTarget by remember { mutableStateOf<MiniProfileData?>(null) }
    var fullProfileTarget by remember { mutableStateOf<com.example.data.FriendRecord?>(null) }

    // Only track and celebrate level-ups in Permanent Advanced Rooms
    LaunchedEffect(room.level, room.permanent) {
        if (!room.permanent) return@LaunchedEffect
        val currentLvl = room.level.toInt()
        if (currentLvl > lastSeenLevel) {
            levelUpCongratsLevel = currentLvl
            lastSeenLevel = currentLvl
        } else if (currentLvl < lastSeenLevel) {
            lastSeenLevel = currentLvl
        }
    }

    // Freeze-free phase-driven Red Packet lifecycle (no 250ms loop recomposing full room!)
    val rpPacketId = activeRedPacketEvent?.id?.ifBlank { room.activeRedPacketId } ?: room.activeRedPacketId
    val rpDropAtMs = activeRedPacketEvent?.dropAtMs?.takeIf { it > 0L } ?: room.activeRedPacketDropAtMs
    val rpTotalAmount = activeRedPacketEvent?.totalAmount?.takeIf { it > 0L } ?: room.activeRedPacketAmount
    val rpSenderName = activeRedPacketEvent?.senderName?.ifBlank { room.activeRedPacketSenderName } ?: room.activeRedPacketSenderName
    val rpRainEndMs = rpDropAtMs + ZyroCatalog.RED_PACKET_RAIN_DURATION_MS
    val rpActive = rpPacketId.isNotBlank() && rpDropAtMs > 0L && (rpTotalAmount > 0L || activeRedPacketEvent?.status == "COMPLETED")
    val rpAlreadyClaimedInDb = activeRedPacketClaims.any { it.uid == account.userId }
    val rpAlreadyJoined = activeRedPacketEvent?.participantUids?.contains(account.userId) == true

    var rpTapCount by remember(rpPacketId) { mutableIntStateOf(0) }
    var rpTapperRegistered by remember(rpPacketId) { mutableStateOf(false) }
    var rpClaimedPacketId by remember { mutableStateOf("") }
    var rpPhase by remember(rpPacketId, rpDropAtMs) { mutableStateOf("IDLE") } // IDLE, COUNTDOWN, RAINING, ENDED
    var rpCalculating by remember(rpPacketId) { mutableStateOf(false) }
    var showRpResults by remember(rpPacketId) { mutableStateOf(false) }
    var rpBurstLabel by remember(rpPacketId) { mutableStateOf("+BLAST!") }
    var rpStatusBanner by remember(rpPacketId) { mutableStateOf<String?>(null) }

    LaunchedEffect(rpPacketId, rpDropAtMs, activeRedPacketEvent?.status) {
        if (!rpActive || rpPacketId.isBlank()) {
            rpPhase = "IDLE"
            rpCalculating = false
            return@LaunchedEffect
        }
        val status = activeRedPacketEvent?.status.orEmpty()
        if (status == "COMPLETED" || status == "EXPIRED") {
            rpPhase = "ENDED"
            rpCalculating = false
            return@LaunchedEffect
        }
        val now = System.currentTimeMillis()
        if (now < rpDropAtMs) {
            rpPhase = "COUNTDOWN"
            delay((rpDropAtMs - now).coerceAtLeast(100L))
        }
        val afterDrop = System.currentTimeMillis()
        if (afterDrop < rpRainEndMs) {
            rpPhase = "RAINING"
            delay((rpRainEndMs - afterDrop).coerceAtLeast(100L))
        }
        rpPhase = "ENDED"
        if (rpTapCount > 0 && rpClaimedPacketId != rpPacketId && !rpAlreadyClaimedInDb) {
            // Brief calculating window lets all concurrent tappers land before exact pool split
            rpCalculating = true
            showRpResults = true
            delay(1400L)
            rpClaimedPacketId = rpPacketId
            onClaimRedPacketWithId(room, rpTapCount, rpPacketId)
            delay(600L)
            rpCalculating = false
        } else if (rpTapCount > 0 || activeRedPacketClaims.isNotEmpty()) {
            rpCalculating = false
            showRpResults = true
        }
        // Check expiry grace period so unclaimed coins finalize cleanly
        val expiresAtMs = activeRedPacketEvent?.expiresAtMs ?: (rpRainEndMs + ZyroCatalog.RED_PACKET_EXPIRY_GRACE_MS)
        val waitExpiry = expiresAtMs - System.currentTimeMillis()
        if (waitExpiry in 1..600_000L) {
            delay(waitExpiry + 500L)
            onFinalizeExpiredRedPacket(rpPacketId)
        } else if (waitExpiry <= 0L) {
            onFinalizeExpiredRedPacket(rpPacketId)
        }
    }
    val rpInCountdown = rpActive && rpPhase == "COUNTDOWN"
    val rpInRain = rpActive && rpPhase == "RAINING" && !rpAlreadyClaimedInDb

    LaunchedEffect(emojiBurst) {
        if (emojiBurst != null) {
            delay(2200)
            onClearEmojiBurst()
        }
    }

    val isAppOwnerUser = com.example.data.RoomOwnerImmunity.isAppOwner(account.userId, account.zyroId, appConfig) || isVerifiedOwner
    val isOwner = room.ownerUid == account.userId
    val isCoLeader = account.userId in room.roomCoLeaderUids
    val isOwnerOrCoLeader = isOwner || isCoLeader || isAppOwnerUser
    val isRoomAdmin = isOwnerOrCoLeader || account.userId in room.roomAdminUids
    val isSelfVip = ZyroCatalog.isUserVipActive(account)
    val activeMemberIds = remember(room.memberUids, room.presenceHeartbeats) {
        ZyroCatalog.activeMemberUids(room)
    }
    val isRoomLive = remember(room.ownerPresent, room.ownerUid, room.roomCoLeaderUids, room.roomAdminUids, room.memberUids, room.presenceHeartbeats) {
        ZyroCatalog.isRoomLive(room)
    }
    val seatOccupants = remember(room.seatOccupantEntries, activeMemberIds, isRoomLive) {
        if (!isRoomLive) emptyMap()
        else ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries).filterValues { occ ->
            room.presenceHeartbeats.isEmpty() || occ.uid in activeMemberIds
        }
    }
    val mySeatIndex = remember(isOwner, seatOccupants, account.userId) {
        if (isOwner) 0
        else seatOccupants.entries.firstOrNull { it.value.uid == account.userId }?.key
    }
    val mySeatMuted = remember(mySeatIndex, room.mutedSeatIndices) {
        mySeatIndex != null && mySeatIndex.toLong() in room.mutedSeatIndices
    }
    val currentMySeatIndex by rememberUpdatedState(mySeatIndex)
    val currentMySeatMuted by rememberUpdatedState(mySeatMuted)
    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val shouldTurnOn = pendingMicEnableAfterPerm
        pendingMicEnableAfterPerm = false
        if (granted) {
            com.example.data.VoiceRoomForegroundService.start(context, room.title.ifBlank { "ZYRO Voice Room" })
            if (shouldTurnOn && currentMySeatIndex != null && !currentMySeatMuted) {
                onToggleLiveMic(true)
                onToast("Microphone ON")
            } else if (currentMySeatIndex == null || currentMySeatMuted) {
                onToggleLiveMic(false)
            }
        } else {
            onToggleLiveMic(false)
            onToast("Microphone permission denied — listening only.")
        }
    }
    // Single mic state rule:
    // - Only force mic OFF if the user leaves their seat or their seat is muted.
    // - NEVER auto-turn mic ON when entering or returning from a minimized room.
    LaunchedEffect(room.id, mySeatIndex, mySeatMuted) {
        if (mySeatIndex == null || mySeatMuted) {
            if (micOn) onToggleLiveMic(false)
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                com.example.data.VoiceRoomForegroundService.start(context, room.title.ifBlank { "ZYRO Voice Room" })
            }
        }
    }
    val effectiveBgStyle = ZyroCatalog.effectiveBgStyleForLevel(room.bgStyle, room.level.toInt())
    val isLiveWallpaper = effectiveBgStyle in setOf(
        "CRIMSON_LION", "SKY_PALACE", "ROYAL_CORRIDOR", "COSMIC_NEBULA",
        "BG_STARS", "BG_CLUB", "BG_STAGE", "BG_BREEZE", "BG_CYBER_ARENA", "BG_GOLD_PALACE"
    )
    val bgRes = when (effectiveBgStyle) {
        "CRIMSON_LION" -> R.drawable.img_room_bg_crimson_lion_1797823917097
        "SKY_PALACE", "BG_BREEZE" -> R.drawable.img_room_lv6_palace
        "ROYAL_CORRIDOR", "BG_GOLD_PALACE" -> R.drawable.img_room_lv7_corridor
        "COSMIC_NEBULA", "BG_STARS", "BG_CYBER_ARENA" -> R.drawable.img_room_lv8_nebula
        "BG_CLUB", "BG_STAGE" -> R.drawable.img_room_bg_gaming
        else -> if (room.category == "GAME") R.drawable.img_room_bg_gaming else R.drawable.img_room_bg_royal
    }

    val modeOverlay = when {
        effectiveBgStyle == "CRIMSON_LION" -> listOf(
            Color(0xFF1F0608).copy(alpha = 0.28f),
            Color(0xFF120406).copy(alpha = 0.14f),
            Color(0xFF0A0306).copy(alpha = 0.56f)
        )
        effectiveBgStyle == "SKY_PALACE" || effectiveBgStyle == "BG_BREEZE" -> listOf(Color(0xFF1E3A8A).copy(alpha = 0.22f), Color(0xFF0F172A).copy(alpha = 0.42f))
        effectiveBgStyle == "ROYAL_CORRIDOR" || effectiveBgStyle == "BG_GOLD_PALACE" -> listOf(Color(0xFF78350F).copy(alpha = 0.22f), Color(0xFF1C1917).copy(alpha = 0.44f))
        effectiveBgStyle == "COSMIC_NEBULA" || effectiveBgStyle == "BG_STARS" -> listOf(Color(0xFF3B0764).copy(alpha = 0.22f), Color(0xFF090D16).copy(alpha = 0.44f))
        effectiveBgStyle == "BG_CLUB" -> listOf(Color(0xFF5B0E49).copy(alpha = 0.28f), Color(0xFF0D0620).copy(alpha = 0.50f))
        effectiveBgStyle == "BG_STAGE" -> listOf(Color(0xFF4A1D96).copy(alpha = 0.24f), Color(0xFF100720).copy(alpha = 0.46f))
        effectiveBgStyle == "BG_CYBER_ARENA" -> listOf(Color(0xFF0E4A66).copy(alpha = 0.24f), Color(0xFF07111F).copy(alpha = 0.48f))
        effectiveBgStyle == "SKY" -> listOf(Color(0xFF4FC3F7).copy(alpha = 0.86f), Color(0xFF1976D2).copy(alpha = 0.90f))
        effectiveBgStyle == "LAVENDER" -> listOf(Color(0xFFB39DDB).copy(alpha = 0.86f), Color(0xFF7E57C2).copy(alpha = 0.92f))
        effectiveBgStyle == "ROYAL" -> listOf(Color(0xFFF6C453).copy(alpha = 0.78f), Color(0xFF9C4221).copy(alpha = 0.88f))
        effectiveBgStyle == "ACTION" -> listOf(Color(0xFF7C4DFF).copy(alpha = 0.82f), Color(0xFF4A148C).copy(alpha = 0.90f))
        effectiveBgStyle == "GAMING" -> listOf(Color(0xFF8C9EFF).copy(alpha = 0.88f), Color(0xFF5C6BC0).copy(alpha = 0.94f))
        else -> listOf(Color(0xFFFF8A80).copy(alpha = 0.82f), Color(0xFFD81B60).copy(alpha = 0.88f)) // Lv.1 Unlocked Coral Sunset!
    }
    val isNormalRoomForPk = room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)
    val pkActiveNow = isNormalRoomForPk && room.pkActive && (room.pkStatus == "READY" || (room.pkStatus == "LIVE" && System.currentTimeMillis() < room.pkEndMs) || (room.pkStatus.isBlank() && System.currentTimeMillis() < room.pkEndMs))

    Box(modifier = Modifier.fillMaxSize()) {
        val bgRequest = remember(context, bgRes) {
            ImageRequest.Builder(context)
                .data(bgRes)
                .size(1080, 1920)
                .crossfade(false)
                .build()
        }
        AsyncImage(
            model = bgRequest,
            contentDescription = "Room background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(modeOverlay))
        )
        if (isLiveWallpaper) {
            LiveRoomParticlesOverlay(
                tint = when (effectiveBgStyle) {
                    "CRIMSON_LION" -> Color(0xFFFF8A47)
                    "ROYAL_CORRIDOR", "BG_GOLD_PALACE" -> Color(0xFFFFE082)
                    "COSMIC_NEBULA", "BG_STARS" -> Color(0xFF7DD3FC)
                    "BG_CLUB" -> Color(0xFFFF5C8A)
                    "BG_STAGE" -> Color(0xFFC084FC)
                    "BG_CYBER_ARENA" -> Color(0xFF22D3EE)
                    else -> Color(0xFFFFFFFF)
                },
                accentSecondary = when (effectiveBgStyle) {
                    "CRIMSON_LION" -> Color(0xFFFFD54F)
                    "ROYAL_CORRIDOR", "BG_GOLD_PALACE" -> Color(0xFFF59E0B)
                    "COSMIC_NEBULA", "BG_STARS" -> Color(0xFFA855F7)
                    "BG_CLUB" -> Color(0xFF38BDF8)
                    "BG_STAGE" -> Color(0xFFFFD54F)
                    "BG_CYBER_ARENA" -> Color(0xFF818CF8)
                    else -> Color(0xFF7DD3FC)
                },
                emberMode = effectiveBgStyle in setOf("CRIMSON_LION", "BG_GOLD_PALACE"),
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Real Top 3 Gifters in this room (derived strictly from live GIFT messages)
            val topGifters = remember(messages, profiles, account) {
                val profById = profiles.associateBy { it.userId }
                val totals = mutableMapOf<String, Long>()
                messages.forEach { m ->
                    if (m.kind == "GIFT" && m.senderUid.isNotBlank()) {
                        val parts = m.eventMeta.split("|")
                        val spent = parts.getOrNull(6)?.toLongOrNull()
                            ?: parts.getOrNull(7)?.toLongOrNull()
                            ?: 1L
                        totals[m.senderUid] = (totals[m.senderUid] ?: 0L) + spent.coerceAtLeast(1L)
                    }
                }
                totals.entries
                    .sortedByDescending { it.value }
                    .take(3)
                    .map { (uid, _) ->
                        val prof = profById[uid]
                        Triple(
                            uid,
                            if (uid == account.userId) account.avatarEmoji else prof?.avatarEmoji.orEmpty().ifBlank { "✨" },
                            if (uid == account.userId) account.customDpUri else prof?.customDpUri.orEmpty()
                        )
                    }
            }

            // Room Header: Back, Level Badge + Name + ID, Follow, Top 3 Gifters, Members Count, Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.size(48.dp).testTag("room_top_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Surface(
                    color = Color(0xFF1B123C).copy(alpha = 0.86f),
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showSettings = true }
                        .testTag("room_header_settings_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatarCircle(
                            avatarEmoji = room.roomDpEmoji.ifBlank { "🎙️" },
                            customDpUri = room.roomDpUri,
                            size = 32.dp,
                            borderColor = ChampagneGold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                RoomLevelBadge(
                                    level = room.level.toInt(),
                                    fontSize = 8.sp,
                                    onClick = if (room.permanent) { { showRoomLevels = true } } else null,
                                    modifier = Modifier.testTag("room_level_badge_btn")
                                )
                                Text(
                                    room.title.ifBlank { "ZYRO Voice Room" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            Text(
                                "ID: ${room.id.takeLast(6).uppercase()} · ${activeMemberIds.size.coerceAtLeast(1)} online",
                                style = MaterialTheme.typography.labelSmall,
                                color = com.example.ui.theme.StarYellow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (room.permanent && !isOwner && account.userId !in room.memberUids) {
                    Surface(
                        color = ChampagneGold,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clickable { onToggleFollowJoin() }
                            .testTag("room_header_follow_button")
                    ) {
                        Text(
                            "+ Follow",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF1A1238),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                        )
                    }
                }
                if (topGifters.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clickable { showContribution = true }
                            .testTag("room_top_gifters_strip"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((-6).dp)
                    ) {
                        topGifters.forEachIndexed { idx, (_, emoji, uri) ->
                            val ringColor = when (idx) {
                                0 -> ChampagneGold
                                1 -> Color(0xFFE2E8F0)
                                else -> Color(0xFFD97706)
                            }
                            UserAvatarCircle(
                                avatarEmoji = emoji,
                                customDpUri = uri,
                                size = 24.dp,
                                borderColor = ringColor,
                                borderWidth = 1.4.dp
                            )
                        }
                    }
                }
                Surface(
                    color = Color(0xFF1B123C).copy(alpha = 0.86f),
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clickable { showContribution = true }
                        .testTag("room_contribution_pill")
                ) {
                    Text(
                        "${seatOccupants.size + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = com.example.ui.theme.StarYellow,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                    )
                }
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(48.dp).testTag("room_menu_button")
                ) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Room options", tint = Color.White)
                }
            }

            if (!isRoomLive) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = Color(0xCC7F1D1D),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFFCA5A5)),
                    modifier = Modifier.fillMaxWidth().testTag("room_off_banner")
                ) {
                    Text(
                        text = "🔴 ROOM OFF — Owner & Admin away. All seats cleared (Chat Only).",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            RoomVoiceStatusAndHqRow(
                voiceStatus = voiceStatus,
                isPermanentRoom = room.permanent,
                highQualityAudio = room.highQualityAudio,
                isOwnerOrCoLeader = isOwnerOrCoLeader,
                onRetryVoice = onRetryVoice,
                onToggleHighQualityAudio = onToggleHighQualityAudio,
                onToast = onToast
            )

            // Compact Utility Pill Row (1-tap Music Order, Backpack, Red Packet, Timed Boxes — NEVER squeezes Room Name!)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF1B123C).copy(alpha = 0.68f),
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable { showMusicPicker = true }
                        .testTag("room_music_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Filled.MusicNote,
                            contentDescription = "Room Music Picker",
                            tint = if (room.musicPlaying) EmeraldPulse else com.example.ui.theme.StarYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            if (room.musicTitle.isBlank()) "No Songs" else room.musicTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    color = Color(0xFF1B123C).copy(alpha = 0.68f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(34.dp).clickable { showBackpack = true }.testTag("room_backpack_button")
                ) {
                    Box(Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                        Text("🎒 Bag", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    color = Color(0xFF1B123C).copy(alpha = 0.68f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(34.dp)
                        .clickable(enabled = !room.redPacketsDisabled) { showRedPacket = true }
                        .testTag("room_red_packet_button")
                ) {
                    Box(Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                        Text("🧧", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clickable { showBoxes = true }
                        .testTag("timed_boxes_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color(0xFF1B123C).copy(alpha = 0.68f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Box(Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Redeem,
                                contentDescription = "Daily Treasure Boxes",
                                tint = com.example.ui.theme.StarYellow,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    if (readyDailyBoxCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = readyDailyBoxCount.coerceAtMost(9).toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            if (pkActiveNow) {
                Spacer(modifier = Modifier.height(4.dp))
                PkBattleBar(
                    room = room,
                    currentUserId = account.userId,
                    isModerator = isRoomAdmin,
                    onStartPkTimer = onStartPkTimer,
                    onCastPkVote = onCastPkVote,
                    onEndPk = onEndPk
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Live 4-Mode Switcher for Room Owner & Co-Leader: Normal / Video / Game / Action
            if (isOwnerOrCoLeader) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "VOICE" to "Normal",
                        "VIDEO" to "Video",
                        "GAME" to "Game",
                        "ACTION" to "Action"
                    ).forEach { (cat, label) ->
                        val active = room.category == cat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable {
                                    if (cat == "GAME") showGamePicker = true
                                    else if (!active && pendingModeSwitch == null) pendingModeSwitch = cat
                                }
                                .testTag("room_mode_${cat.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = if (active) ChampagneGold else Color(0xFF1A1F36).copy(alpha = 0.44f),
                                shape = RoundedCornerShape(50),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (active) ChampagneGold else Color.White.copy(alpha = 0.30f)
                                ),
                                modifier = Modifier.fillMaxWidth().height(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val userProfileMap = remember(profiles) {
                profiles.associateBy { it.userId }
            }
            val userDpMap = remember(profiles, account.userId, account.customDpUri) {
                buildMap {
                    profiles.forEach { p ->
                        if (p.userId.isNotBlank() && p.customDpUri.isNotBlank()) {
                            put(p.userId, p.customDpUri)
                        }
                    }
                    if (account.userId.isNotBlank() && account.customDpUri.isNotBlank()) {
                        put(account.userId, account.customDpUri)
                    }
                }
            }
            val openOwnerProfile = {
                if (room.ownerUid == account.userId || room.ownerUid.isBlank()) {
                    showMyProfileSheet = true
                } else {
                    val ownerProf = userProfileMap[room.ownerUid]
                    miniProfileTarget = MiniProfileData(
                        uid = room.ownerUid,
                        name = ownerProf?.displayName?.ifBlank { room.ownerName } ?: room.ownerName.ifBlank { "Owner" },
                        avatarEmoji = ownerProf?.avatarEmoji?.ifBlank { "👑" } ?: "👑",
                        customDpUri = ownerProf?.customDpUri?.ifBlank { room.ownerDpUri } ?: room.ownerDpUri,
                        chancePoints = ownerProf?.chancePoints ?: 0L,
                        isVip = (ownerProf?.vipExpiresAtMs ?: 0L) > System.currentTimeMillis()
                    )
                }
            }
            val userFrameMap = remember(profiles, account.userId, account.equippedFrameId) {
                buildMap {
                    profiles.forEach { p ->
                        if (p.userId.isNotBlank() && p.equippedFrameId.isNotBlank()) {
                            put(p.userId, p.equippedFrameId)
                        }
                    }
                    if (account.userId.isNotBlank()) {
                        if (account.equippedFrameId.isNotBlank()) put(account.userId, account.equippedFrameId)
                        else remove(account.userId)
                    }
                }
            }
            val userSeatMap = remember(profiles, account.userId, account.equippedSeatId) {
                buildMap {
                    profiles.forEach { p ->
                        if (p.userId.isNotBlank() && p.equippedSeatId.isNotBlank()) {
                            put(p.userId, p.equippedSeatId)
                        }
                    }
                    if (account.userId.isNotBlank()) {
                        if (account.equippedSeatId.isNotBlank()) put(account.userId, account.equippedSeatId)
                        else remove(account.userId)
                    }
                }
            }
            val selfVipLv = remember(account.vipLevel, account.vipPoints) {
                maxOf(account.vipLevel.toInt(), ZyroCatalog.vipLevelForPoints(account.vipPoints)).coerceIn(1, 11)
            }
            val userBubbleMap = remember(profiles, account.userId, account.equippedBubbleId, isSelfVip, selfVipLv) {
                buildMap {
                    profiles.forEach { p ->
                        if (p.userId.isNotBlank()) {
                            val pVipActive = ZyroCatalog.isProfileVipActive(p.vipExpiresAtMs)
                            val pVipLv = p.vipLevel.toInt().coerceIn(1, 11)
                            val raw = p.equippedBubbleId
                            val resolved = when {
                                raw.isNotBlank() && (!VipStyleSystem.isVipBubbleId(raw) || pVipActive) -> raw
                                pVipActive && pVipLv >= 2 -> VipStyleSystem.autoBubbleIdForVip(true, pVipLv)
                                else -> ""
                            }
                            if (resolved.isNotBlank()) put(p.userId, resolved)
                        }
                    }
                    if (account.userId.isNotBlank()) {
                        val raw = account.equippedBubbleId
                        val resolved = when {
                            raw.isNotBlank() && (!VipStyleSystem.isVipBubbleId(raw) || isSelfVip) -> raw
                            isSelfVip && selfVipLv >= 2 -> VipStyleSystem.autoBubbleIdForVip(true, selfVipLv)
                            else -> ""
                        }
                        if (resolved.isNotBlank()) put(account.userId, resolved)
                        else remove(account.userId)
                    }
                }
            }
            // Four Distinct Room Layouts matching ZYRO stage modes (concurrent live emoji, frame & DP overlays!)
            androidx.compose.runtime.CompositionLocalProvider(
                LocalSeatEmojiMap provides seatEmojiMap,
                LocalUserFrameMap provides userFrameMap,
                LocalUserSeatMap provides userSeatMap,
                LocalUserDpMap provides userDpMap
            ) {
                when (room.category) {
                    "ACTION" -> ActionRoomStage(account, room, emojiBurst, micOn, { play, title -> onToggleMusic(play, title, room.musicStreamUrl) }, onTapOwnerSeat = openOwnerProfile, onTapSeat = { selectedSeatIndex = it })
                    "VIDEO" -> VideoRoomStage(
                        account = account,
                        room = room,
                        onToast = onToast,
                        onTapOwnerSeat = openOwnerProfile,
                        onTapSeat = { selectedSeatIndex = it },
                        canControlVideo = isRoomAdmin,
                        onAddVideo = onAddVideoToQueue,
                        onUpdateVideoPlayback = onUpdateVideoPlayback
                    )
                    "GAME" -> GameRoomStage(account, room, onSelectGame, onToast, onTapOwnerSeat = openOwnerProfile, onTapSeat = { selectedSeatIndex = it })
                    else -> StandardAdvancedRoomStage(account, room, emojiBurst, micOn, { play, title -> onToggleMusic(play, title, room.musicStreamUrl) }, onTapOwnerSeat = openOwnerProfile, onTapSeat = { selectedSeatIndex = it })
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // In-Room Chat Stream (Privacy: only shows messages sent AFTER join time!)
            val activeEntranceMeta = remember(vipEntranceBanner, profiles, account.equippedEntranceId, account.displayName, isSelfVip, selfVipLv) {
                val banner = vipEntranceBanner.orEmpty()
                val matched = profiles.firstOrNull { p ->
                    p.displayName.isNotBlank() && banner.contains(p.displayName, ignoreCase = true)
                }
                val isSelfMatch = account.displayName.isNotBlank() && banner.contains(account.displayName, ignoreCase = true)
                val entVipActive = when {
                    matched != null -> ZyroCatalog.isProfileVipActive(matched.vipExpiresAtMs)
                    isSelfMatch -> isSelfVip
                    else -> isSelfVip
                }
                val entVipLv = when {
                    matched != null -> matched.vipLevel.toInt().coerceIn(1, 11)
                    isSelfMatch -> selfVipLv
                    else -> selfVipLv
                }
                val rawEnt = when {
                    matched != null -> matched.equippedEntranceId
                    isSelfMatch -> account.equippedEntranceId
                    else -> account.equippedEntranceId
                }
                val resolvedEnt = when {
                    rawEnt.isNotBlank() && (!VipStyleSystem.isVipEntranceId(rawEnt) || entVipActive) -> rawEnt
                    entVipActive && entVipLv >= 2 -> VipStyleSystem.autoEntranceIdForVip(true, entVipLv)
                    else -> ""
                }
                Triple(resolvedEnt, entVipLv, entVipActive)
            }
            val activeEntranceId = activeEntranceMeta.first
            val activeEntranceVipLv = activeEntranceMeta.second
            val activeEntranceIsVip = activeEntranceMeta.third
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
            Surface(
                color = Color(0xFF14182D).copy(alpha = 0.56f),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 8.dp, top = 4.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Live Chat",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (room.musicPlaying || room.musicQueueEntries.isNotEmpty()) {
                            Box(modifier = Modifier.widthIn(max = 132.dp)) {
                                RoomSpinningMusicDisc(
                                    songTitle = room.musicTitle.ifBlank { "Music" },
                                    isPlaying = room.musicPlaying,
                                    onClick = { showMusicPicker = true }
                                )
                            }
                        }
                        if (isRoomAdmin) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onClearRoomChat() }
                                    .testTag("room_clear_chat_btn")
                            ) {
                                Text(
                                    "Clear",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF7DD3FC),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            Text(
                                "📢 ${room.announcement}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold
                            )
                        }
                        if (messages.isEmpty()) {
                            item {
                                Text(
                                    "New messages since you joined appear here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.55f)
                                )
                            }
                        }
                        items(messages, key = { it.id }) { msg ->
                            val senderIsSelfVip = msg.senderUid == account.userId && isSelfVip
                            val isSystem = msg.kind == "SYSTEM"
                            val metaParts = remember(msg.eventMeta) {
                                if (msg.kind == "GIFT" && msg.eventMeta.isNotBlank()) msg.eventMeta.split("|") else emptyList()
                            }
                            val hasGiftBreakdown = metaParts.getOrNull(9)?.let {
                                it.startsWith("R:") || it.startsWith("M:")
                            } == true
                            val giftGold = metaParts.getOrNull(7)?.toLongOrNull() ?: 0L
                            val giftCharm = metaParts.getOrNull(8)?.toLongOrNull() ?: 0L
                            val giftRecipient = metaParts.getOrNull(4).orEmpty()
                            val senderBubbleId = if (msg.kind == "CHAT") userBubbleMap[msg.senderUid].orEmpty() else ""
                            val bubbleStyle = remember(senderBubbleId) { resolveChatBubbleStyle(senderBubbleId) }
                            val useCustomBubble = msg.kind == "CHAT" && senderBubbleId.isNotBlank() && bubbleStyle.isStylish
                            val isLightChatBubble = msg.kind == "CHAT" && (!useCustomBubble || VipStyleSystem.isVipBubbleId(senderBubbleId))
                            val color = when {
                                isSystem -> Color(0xFFFFD54F)
                                useCustomBubble -> bubbleStyle.textColor
                                msg.kind == "CHAT" -> Color(0xFF1E293B)
                                msg.kind == "GIFT" -> Color(0xFFFFE082)
                                msg.kind == "EMOJI" -> ElectricCyan
                                msg.kind == "STICKER" -> ChampagneGold
                                else -> Color.White
                            }
                            val bubbleShape = if (useCustomBubble) {
                                RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 14.dp)
                            } else {
                                RoundedCornerShape(12.dp)
                            }
                            val bubbleModifier = Modifier
                                .clip(bubbleShape)
                                .then(
                                    if (useCustomBubble) {
                                        Modifier.background(bubbleStyle.bgBrush)
                                            .border(1.dp, bubbleStyle.borderColor, bubbleShape)
                                    } else Modifier
                                )
                                .then(
                                    if (hasGiftBreakdown) {
                                        Modifier.clickable { selectedGiftBreakdownMsg = msg }
                                    } else Modifier
                                )
                            Surface(
                                color = when {
                                    useCustomBubble -> Color.Transparent
                                    isSystem -> Color(0x8818122B)
                                    msg.kind == "GIFT" -> Color(0x88241122)
                                    msg.kind == "CHAT" -> Color.White.copy(alpha = 0.92f)
                                    else -> Color(0x660F172A)
                                },
                                shape = bubbleShape,
                                border = when {
                                    useCustomBubble -> null
                                    hasGiftBreakdown -> BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f))
                                    msg.kind == "GIFT" -> BorderStroke(0.7.dp, Color(0xFFFF8A65).copy(alpha = 0.38f))
                                    msg.kind == "CHAT" -> BorderStroke(0.8.dp, Color(0xFFE2E8F0))
                                    else -> null
                                },
                                modifier = bubbleModifier
                            ) {
                                val senderProf = userProfileMap[msg.senderUid]
                                val senderFrameId = userFrameMap[msg.senderUid].orEmpty()
                                val senderIsVipAny = senderIsSelfVip || (senderProf?.let { ZyroCatalog.isProfileVipActive(it.vipExpiresAtMs) } == true)
                                val senderAvatarEmoji = if (msg.senderUid == account.userId) account.avatarEmoji else senderProf?.avatarEmoji.orEmpty().ifBlank { "✨" }
                                val senderDpUri = if (msg.senderUid == account.userId) account.customDpUri else senderProf?.customDpUri.orEmpty()
                                val senderIsOwnerFrame = com.example.data.ZyroDomainRules.isPermanentOwnerFrame(senderFrameId)
                                val openSenderProfile: () -> Unit = {
                                    if (msg.senderUid == account.userId) {
                                        showMyProfileSheet = true
                                    } else if (msg.senderUid.isNotBlank()) {
                                        miniProfileTarget = MiniProfileData(
                                            uid = msg.senderUid,
                                            name = senderProf?.displayName?.ifBlank { msg.senderName } ?: msg.senderName.ifBlank { "Player" },
                                            avatarEmoji = senderAvatarEmoji,
                                            customDpUri = senderDpUri,
                                            chancePoints = senderProf?.chancePoints ?: 0L,
                                            isVip = senderIsVipAny
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        if (!isSystem) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(horizontal = if (senderFrameId.isNotBlank()) 6.dp else 0.dp)
                                                    .minimumInteractiveComponentSize()
                                                    .size(22.dp)
                                                    .clickable(onClick = openSenderProfile),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                UserAvatarCircle(
                                                    avatarEmoji = senderAvatarEmoji,
                                                    customDpUri = senderDpUri,
                                                    size = 20.dp,
                                                    borderColor = if (senderIsOwnerFrame) ChampagneGold else Color.White.copy(alpha = 0.35f),
                                                    borderWidth = if (senderIsOwnerFrame) 1.5.dp else 0.8.dp
                                                )
                                                if (senderFrameId.isNotBlank()) {
                                                    SeatFrameOverlay(
                                                        style = resolveFrameVisualStyle(
                                                            frameId = senderFrameId,
                                                            crown = false,
                                                            isVip = senderIsVipAny,
                                                            isAdminOrCoLeader = false
                                                        ),
                                                        size = 20.dp
                                                    )
                                                }
                                            }
                                            val senderCharmPts = if (msg.senderUid == account.userId) account.chancePoints else (senderProf?.chancePoints ?: 0L)
                                            CharmBadge3D(
                                                level = charmLevelForPoints(senderCharmPts),
                                                size = 16.dp
                                            )
                                            val senderVipLv = if (msg.senderUid == account.userId) selfVipLv else (senderProf?.vipLevel?.toInt()?.coerceIn(1, 11) ?: 1)
                                            if (senderIsVipAny) {
                                                VipLevelTagPill(
                                                    isVipActive = true,
                                                    vipLevel = senderVipLv,
                                                    compact = true
                                                )
                                            }
                                        }
                                        if (useCustomBubble && bubbleStyle.badgeIcon.isNotBlank()) {
                                            Text(bubbleStyle.badgeIcon, fontSize = 11.sp)
                                        }
                                        val senderVipLv = if (msg.senderUid == account.userId) selfVipLv else (senderProf?.vipLevel?.toInt()?.coerceIn(1, 11) ?: 1)
                                        if (!isSystem && msg.kind == "CHAT") {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.weight(1f, fill = false)
                                            ) {
                                                VipDisplayNameText(
                                                    name = "${msg.senderName}:",
                                                    isVipActive = senderIsVipAny,
                                                    vipLevel = senderVipLv,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (senderIsVipAny || senderIsOwnerFrame) FontWeight.ExtraBold else FontWeight.Bold,
                                                    maxLines = 1,
                                                    onLightBg = isLightChatBubble
                                                )
                                                Text(
                                                    text = msg.text,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (useCustomBubble) bubbleStyle.textColor else Color(0xFF1E293B),
                                                    fontWeight = if (useCustomBubble || senderIsOwnerFrame) FontWeight.SemiBold else FontWeight.Normal,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = if (isSystem) "System: ${msg.text}" else "${msg.senderName}: ${msg.text}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = when {
                                                    isSystem -> Color(0xFFFFD54F)
                                                    senderIsOwnerFrame -> ChampagneGold
                                                    senderIsVipAny -> VipStyleSystem.nameColor(true, senderVipLv, onLightBg = false)
                                                    else -> color
                                                },
                                                fontWeight = if (senderIsOwnerFrame || senderIsVipAny || isSystem || msg.kind == "GIFT") FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                        }
                                    }
                                    if (msg.kind == "PHOTO" && msg.eventMeta.startsWith("PHOTO:")) {
                                        val photoId = msg.eventMeta.removePrefix("PHOTO:")
                                        Surface(
                                            color = ElectricCyan.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .clickable {
                                                    if (onLoadRoomPhoto != null && photoId.isNotBlank()) {
                                                        roomUiScope.launch {
                                                            val b64 = onLoadRoomPhoto.invoke(photoId)
                                                            if (!b64.isNullOrBlank()) {
                                                                viewingPhotoMsg = Triple(msg, photoId, b64)
                                                            } else {
                                                                onToast("Photo was deleted or unavailable.")
                                                            }
                                                        }
                                                    }
                                                }
                                                .testTag("room_chat_photo_chip")
                                        ) {
                                            Text(
                                                "📷 Tap to view photo",
                                                color = ElectricCyan,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    if (msg.kind == "GIFT" && (giftGold > 0L || giftCharm > 0L)) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (giftRecipient.isNotBlank()) {
                                                Text(
                                                    text = "${giftRecipient.take(10)}'s",
                                                    fontSize = 9.sp,
                                                    color = Color.White.copy(alpha = 0.78f),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            if (giftGold > 0L) {
                                                Surface(
                                                    color = ChampagneGold.copy(alpha = 0.18f),
                                                    shape = RoundedCornerShape(99.dp)
                                                ) {
                                                    Text(
                                                        text = "Gold +$giftGold",
                                                        fontSize = 9.sp,
                                                        color = ChampagneGold,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            if (giftCharm > 0L) {
                                                Surface(
                                                    color = ElectricCyan.copy(alpha = 0.18f),
                                                    shape = RoundedCornerShape(99.dp)
                                                ) {
                                                    Text(
                                                        text = "Charm +$giftCharm",
                                                        fontSize = 9.sp,
                                                        color = ElectricCyan,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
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
            }
            // Side-sliding VIP Entrance Banner inside the chat area (Owner Royal Entry renders full-screen!)
            val isOwnerRoyalEntry = activeEntranceId == com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_ID
            if (!isOwnerRoyalEntry) {
                VipEntranceBanner(
                    text = vipEntranceBanner,
                    entranceId = activeEntranceId,
                    vipLevel = activeEntranceVipLv,
                    isVipActive = activeEntranceIsVip,
                    onFinished = onClearVipEntrance,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 28.dp, start = 4.dp, end = 12.dp)
                )
            }
            }
            if (vipEntranceBanner != null && activeEntranceId == com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_ID) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = onClearVipEntrance,
                    properties = androidx.compose.ui.window.DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false
                    )
                ) {
                    OwnerRoyalEntranceOverlay(
                        text = vipEntranceBanner,
                        onFinished = onClearVipEntrance,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom bar: Mute + Type box (with inline emoji trigger) + Speaker + Gift + Backpack + Menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = {
                        if (mySeatIndex == null) {
                            onToggleLiveMic(false)
                            onToast("Sit on a seat first to turn on your mic.")
                        } else if (mySeatMuted) {
                            onToggleLiveMic(false)
                            onToast("Your seat is muted.")
                        } else if (micOn) {
                            onToggleLiveMic(false)
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                com.example.data.VoiceRoomForegroundService.start(context, room.title.ifBlank { "ZYRO Voice Room" })
                                onToggleLiveMic(true)
                            } else {
                                pendingMicEnableAfterPerm = true
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier.size(48.dp).testTag("room_mic_button")
                ) {
                    Icon(
                        if (micOn) Icons.Filled.Mic else Icons.Filled.MicOff,
                        contentDescription = if (micOn) "Mute microphone input" else "Unmute microphone input",
                        tint = if (micOn) ElectricCyan else CrimsonAlert
                    )
                }
                // "Type..." trigger pill with live emoji picker shortcut inside
                Surface(
                    color = Color(0xFF14182D).copy(alpha = 0.72f),
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clickable(enabled = !room.chatRestricted || isOwnerOrCoLeader) { showChatComposer = true }
                        .testTag("room_chat_type_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (room.chatRestricted && !isOwnerOrCoLeader) "Chat restricted"
                            else if (draftMessage.isNotBlank()) draftMessage
                            else "Type...",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (draftMessage.isNotBlank()) Color.White else Color.White.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { showEmoji = true }
                                .testTag("room_emoji_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.EmojiEmotions,
                                contentDescription = "Emojis and stickers",
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = {
                        val next = !audioOutOn
                        audioOutOn = next
                        onToggleLiveSpeaker(next)
                    },
                    modifier = Modifier.size(48.dp).testTag("room_speaker_button")
                ) {
                    Icon(
                        if (audioOutOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (audioOutOn) "Mute speaker output" else "Unmute speaker output",
                        tint = if (audioOutOn) EmeraldPulse else TextMuted
                    )
                }
                IconButton(
                    onClick = { showGifts = true },
                    modifier = Modifier.size(48.dp).testTag("room_gift_button")
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = "Send gift", tint = RoseQuartz)
                }
                IconButton(
                    onClick = { showBackpack = true },
                    modifier = Modifier.size(48.dp).testTag("room_bottom_backpack_button")
                ) {
                    Icon(Icons.Filled.Backpack, contentDescription = "Backpack", tint = ChampagneGold)
                }
                IconButton(
                    onClick = { showTools = true },
                    modifier = Modifier.size(48.dp).testTag("room_tools_button")
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "Room menu and tools", tint = TextSecondary)
                }
            }
        }

        // Keyboard-docked "Enter Content" bar matching Video Part 2 (1:38-1:40)
        if (showChatComposer) {
            val focusRequester = remember { FocusRequester() }
            var showInlineTextEmojis by remember { mutableStateOf(false) }
            val normalTextEmojis = remember {
                listOf(
                    "😀", "😂", "🤣", "😍", "🥰", "😘", "😎", "🤩",
                    "😊", "🥺", "😢", "😭", "😡", "😱", "🤗", "🤔",
                    "👍", "👎", "👏", "🙏", "🤝", "✌️", "👌", "💪",
                    "❤️", "🩷", "💔", "🔥", "✨", "🎉", "💯", "🌹"
                )
            }
            LaunchedEffect(Unit) {
                runCatching { focusRequester.requestFocus() }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable {
                        showInlineTextEmojis = false
                        showChatComposer = false
                    }
            ) {
                Surface(
                    color = Color.White,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .imePadding()
                        .clickable(enabled = false) {}
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (showInlineTextEmojis) {
                            Surface(
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                androidx.compose.foundation.lazy.LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(normalTextEmojis) { em ->
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { draftMessage += em },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(em, fontSize = 22.sp)
                                        }
                                    }
                                }
                            }
                            androidx.compose.material3.HorizontalDivider(color = Color(0xFFE2E8F0))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.foundation.text.BasicTextField(
                                value = draftMessage,
                                onValueChange = { draftMessage = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF0F172A)),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF00B4D8)),
                                decorationBox = { innerTextField ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF1F5F9), RoundedCornerShape(50))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (draftMessage.isEmpty()) {
                                            Text(
                                                "Enter Content",
                                                color = Color(0xFF94A3B8),
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester)
                                    .testTag("room_chat_input")
                            )
                            IconButton(
                                onClick = {
                                    roomPhotoPicker.launch(
                                        androidx.activity.result.PickVisualMediaRequest(
                                            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("room_chat_photo_btn")
                            ) {
                                Icon(
                                    Icons.Filled.Image,
                                    contentDescription = "Send photo",
                                    tint = Color(0xFF00B4D8)
                                )
                            }
                            IconButton(
                                onClick = { showInlineTextEmojis = !showInlineTextEmojis },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("room_chat_inline_emoji_btn")
                            ) {
                                Icon(
                                    Icons.Filled.EmojiEmotions,
                                    contentDescription = "Insert text emoji",
                                    tint = if (showInlineTextEmojis) Color(0xFF00B4D8) else Color(0xFF64748B)
                                )
                            }
                            Button(
                                onClick = {
                                    if (draftMessage.isNotBlank()) {
                                        onSendChat(draftMessage, "CHAT")
                                        if ("msg" !in completedDailyTasks) {
                                            completedDailyTasks = DailyTreasureBoxStore.markTaskCompleted(context, account.userId, "msg")
                                        }
                                        draftMessage = ""
                                    }
                                    showInlineTextEmojis = false
                                    showChatComposer = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4D8), contentColor = Color.White),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("room_send_chat_btn")
                            ) {
                                Text("Send", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Compact bottom-corner Red Packet countdown timer badge (10K / 50K / 100K)
        if (rpInCountdown) {
            val comboVisible = activeComboGift != null && comboRemainingRatio > 0f
            RedPacketInRoomAlertBanner(
                senderName = rpSenderName,
                amount = rpTotalAmount,
                dropAtMs = rpDropAtMs,
                participantCount = activeRedPacketEvent?.participantUids?.size ?: 1,
                alreadyJoined = rpAlreadyJoined,
                onJoin = { onJoinRedPacketEvent(rpPacketId) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = if (comboVisible) 108.dp else 12.dp, bottom = 78.dp)
            )
        }

        // Isolated Red Packet Rain overlay (tappable blast envelopes — immediately claims Gold via Firestore tx!)
        if (rpInRain) {
            RedPacketRainOverlay(
                dropAtMs = rpDropAtMs,
                tapCount = rpTapCount,
                burstLabel = rpBurstLabel,
                statusBanner = rpStatusBanner,
                onTapPacket = {
                    rpTapCount++
                    if (!rpTapperRegistered && rpPacketId.isNotBlank()) {
                        rpTapperRegistered = true
                        onRecordRedPacketTapper(rpPacketId)
                    }
                    // Immediately execute atomic claim on first tap so coins credit RIGHT AWAY
                    if (onInstantClaimRedPacket != null && rpPacketId.isNotBlank() && rpClaimedPacketId != rpPacketId && !rpAlreadyClaimedInDb) {
                        rpClaimedPacketId = rpPacketId
                        rpBurstLabel = "OPENING..."
                        onInstantClaimRedPacket(room, rpPacketId) { res ->
                            res.onSuccess { earned ->
                                rpBurstLabel = "+%,d G!".format(earned)
                                rpStatusBanner = "Claimed +%,d Gold!".format(earned)
                                showRpResults = true
                                rpCalculating = false
                            }.onFailure { err ->
                                when (err.message) {
                                    "ALREADY_CLAIMED" -> {
                                        rpBurstLabel = "Claimed!"
                                        rpStatusBanner = "Already claimed this packet"
                                        showRpResults = true
                                    }
                                    "EVENT_EXPIRED" -> {
                                        rpBurstLabel = "Expired"
                                        rpPhase = "ENDED"
                                    }
                                    "EMPTY" -> {
                                        rpBurstLabel = "Empty"
                                        rpPhase = "ENDED"
                                    }
                                    else -> {
                                        // Allow retry if a transient network error occurred
                                        rpClaimedPacketId = ""
                                        rpBurstLabel = "+BLAST!"
                                    }
                                }
                            }
                        }
                    } else if (rpAlreadyClaimedInDb) {
                        onToast("You already claimed this Red Packet!")
                        showRpResults = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Upgraded Levels 1-4 Original ZYRO Gift Cinematic Overlay
        remember(context) { com.example.data.GiftSoundPrefs.isAnimationEnabled(context) }
        val giftAnimationsAllowed by com.example.data.GiftSoundPrefs.animationEnabledFlow.collectAsStateWithLifecycle()
        LaunchedEffect(giftAnimationsAllowed, giftAnimation?.id) {
            if (!giftAnimationsAllowed && giftAnimation != null) {
                com.example.data.GiftAudioPlayer.stopCurrent()
                onClearGiftAnimation()
            }
        }
        if (giftAnimationsAllowed) {
            VipGiftOverlay(
                event = giftAnimation,
                soundEnabled = soundEnabled && audioOutOn,
                reduceEffects = reduceEffects,
                onFinished = onClearGiftAnimation,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Live Gift Combo Floating Button (Tap OR Press-and-Hold; 5-7s countdown ring)
        val comboGift = activeComboGift
        if (comboGift != null && comboRemainingRatio > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 78.dp)
            ) {
                Surface(
                    color = Color(0xEC1A1033),
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(2.dp, ChampagneGold),
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .testTag("live_gift_combo_button")
                        .clickable {
                            if (giftSendInFlight) return@clickable
                            if (account.goldCoins < comboGift.coinCost) {
                                onToast("Insufficient Coins")
                                activeComboGift = null
                                comboDeadlineMs = 0L
                                return@clickable
                            }
                            dispatchGiftSend(comboGift, activeComboRecipient, 1, activeComboPkTeam, true)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                            drawArc(
                                color = ElectricCyan,
                                startAngle = -90f,
                                sweepAngle = 360f * comboRemainingRatio,
                                useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            RealisticGiftVisual(
                                giftId = comboGift.id,
                                giftName = comboGift.name,
                                size = 34.dp,
                                selected = true,
                                accent = ChampagneGold
                            )
                            Text("×$activeComboCount", color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            Text(if (comboHolding) "HOLDING" else "COMBO", color = Color.White.copy(alpha = 0.85f), fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                // Hold-to-spam small pill toggle under combo ring
                Surface(
                    color = if (comboHolding) RoseQuartz else ElectricCyan.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clickable { comboHolding = !comboHolding }
                        .testTag("live_gift_combo_auto_toggle")
                ) {
                    Text(
                        text = if (comboHolding) "STOP" else "AUTO",
                        color = ObsidianVoid,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Compact Bottom-Sheet Gift Drawer overlaying room stage
        if (showGifts) {
            GiftDrawerDialog(
                account = account,
                room = room,
                initialRecipient = giftInitialRecipient,
                onDismiss = {
                    showGifts = false
                    giftInitialRecipient = null
                },
                onOpenStore = onOpenStore,
                onSendGift = { gift, recipient, qty, pkTeam ->
                    dispatchGiftSend(gift, recipient, qty, pkTeam, false)
                },
                onSendFreeGift = onSendFreeGift
            )
        }
    }
    if (showEmoji) RoomEmoteAndStickerSheet(
        initialTab = 0,
        isSeatedOrOwner = mySeatIndex != null || isOwner || isAppOwnerUser,
        userStickers = userStickers,
        onSendLiveEmoji = { def ->
            if (onSendLiveEmoji != null) {
                onSendLiveEmoji(def)
            } else {
                onSendChat(def.id, "EMOJI")
            }
        },
        onSendSeatEmote = { spec ->
            val def = ZyroLiveEmojis.byId(spec.id) ?: ZyroLiveEmojis.byEmojiChar(spec.emoji)
            if (def != null && onSendLiveEmoji != null) {
                onSendLiveEmoji(def)
            } else {
                onSendChat(spec.emoji, "EMOJI")
            }
        },
        onSendMiniAction = { key ->
            val (msgText, _) = com.example.data.RoomEmoteCatalog.rollMiniAction(key)
            onSendChat(msgText, "CHAT")
        },
        onSendEmoji = { em ->
            val def = ZyroLiveEmojis.byId(em) ?: ZyroLiveEmojis.byEmojiChar(em)
            if (def != null && onSendLiveEmoji != null) {
                onSendLiveEmoji(def)
            } else {
                onSendChat(em, "EMOJI")
            }
        },
        onSendMascotSticker = { mascot ->
            onSendChat("[${mascot.pack}] ${mascot.label}", "STICKER")
        },
        onSendCustomSticker = { stk ->
            onSendChat("[Sticker] ${stk.label}", "STICKER")
        },
        onSaveUserSticker = onSaveUserSticker,
        onReorderUserStickers = onReorderUserStickers,
        onDeleteUserSticker = onDeleteUserSticker,
        onToast = onToast,
        onDismiss = { showEmoji = false }
    )
    pendingPhotoPreviewB64?.let { b64 ->
        RoomChatPhotoPreviewDialog(
            dataBase64 = b64,
            onSend = { caption ->
                onSendRoomPhoto(b64, caption)
                pendingPhotoPreviewB64 = null
                showChatComposer = false
            },
            onDismiss = { pendingPhotoPreviewB64 = null }
        )
    }
    viewingPhotoMsg?.let { (msg, photoId, b64) ->
        RoomChatPhotoViewerDialog(
            senderName = msg.senderName,
            caption = msg.text,
            dataBase64 = b64,
            canDelete = isRoomAdmin,
            onDelete = { onDeleteRoomMessage(msg.id, photoId) },
            onReport = { reason -> onReportRoomPhoto(msg.id, photoId, reason) },
            onDismiss = { viewingPhotoMsg = null }
        )
    }
    if (showBoxes) DailyTaskTreasureBoxSheet(
        vipActive = isSelfVip,
        rawWatchSeconds = dailyWatchSeconds + ((System.currentTimeMillis() - roomJoinEpochMs) / 1000L).toInt().coerceAtLeast(0),
        claimedBoxes = claimedDailyBoxes,
        completedTaskIds = completedDailyTasks,
        onClaimBox = { spec ->
            if (spec.index !in claimedDailyBoxes) {
                onOpenBlindBox(spec.index)
                claimedDailyBoxes = DailyTreasureBoxStore.markBoxClaimed(context, account.userId, spec.index)
            }
        },
        onTaskAction = { taskId ->
            when (taskId) {
                "follow" -> {
                    onToggleFollowJoin()
                    completedDailyTasks = DailyTreasureBoxStore.markTaskCompleted(context, account.userId, "follow")
                    onToast("Task Done! Treasure Box countdown reduced by 1 minute!")
                }
                "gift" -> {
                    showBoxes = false
                    showGifts = true
                    onToast("Send 1 gift to finish task & reduce timer by 1 minute!")
                }
                "msg" -> {
                    showBoxes = false
                    showChatComposer = true
                    onToast("Send 1 message to finish task & reduce timer by 1 minute!")
                }
            }
        },
        onToast = onToast,
        onDismiss = { showBoxes = false }
    )
    blindBoxWinEvent?.let { win ->
        val artRes = exactFlagshipGiftDrawableOrNull(win.giftId)
        val rewardTiles = buildList {
            add(
                RewardTileItem(
                    emoji = win.giftEmoji,
                    amount = "×${win.giftQty} · ${win.coinCost}G",
                    label = win.giftName,
                    drawableRes = artRes
                )
            )
            if (win.goldBonus > 0L) {
                add(
                    RewardTileItem(
                        emoji = "🪙",
                        amount = "+${win.goldBonus}G",
                        label = "VIP Gold Bonus"
                    )
                )
            }
        }
        YouGotRewardDialog(
            rewards = rewardTiles,
            subtitle = "${win.boxLabel} claimed! Saved in your Gift Backpack — send it anytime.",
            onDismiss = {
                boxRewardPopup = null
                onClearBlindBoxWin()
            }
        )
    }
    boxRewardPopup?.let { spec ->
        YouGotRewardDialog(
            rewards = listOf(
                RewardTileItem(
                    emoji = if (spec.vipOnly) "👑" else "🎁",
                    amount = if (spec.vipOnly) "VIP" else "×1",
                    label = spec.rewardText
                )
            ),
            subtitle = "You can find gifts in [Gift] - [Package]",
            onDismiss = { boxRewardPopup = null }
        )
    }
    if (showContribution) RoomContributionBottomSheet(
        room = room,
        account = account,
        initialTab = 2,
        liveDpByUid = remember(profiles, account.userId, account.customDpUri) {
            buildMap {
                profiles.forEach { if (it.userId.isNotBlank() && it.customDpUri.isNotBlank()) put(it.userId, it.customDpUri) }
                if (account.userId.isNotBlank() && account.customDpUri.isNotBlank()) put(account.userId, account.customDpUri)
            }
        },
        onMemberClick = { uid, name ->
            showContribution = false
            val p = profiles.firstOrNull { it.userId == uid }
            miniProfileTarget = MiniProfileData(
                uid = uid,
                name = p?.displayName?.ifBlank { name } ?: name,
                avatarEmoji = p?.avatarEmoji.orEmpty().ifBlank { "✨" },
                customDpUri = p?.customDpUri.orEmpty(),
                chancePoints = p?.chancePoints ?: 0L,
                isVip = p?.let { ZyroCatalog.isProfileVipActive(it.vipExpiresAtMs) } == true
            )
        },
        onDismiss = { showContribution = false }
    )
    if (showStartPk) StartPkBattleDialog(
        onDismiss = { showStartPk = false },
        onStart = onStartPk,
        onInitiatePk = onInitiatePk
    )
    if (showRedPacket) RedPacketDialog(
        account = account,
        room = room,
        onDismiss = { showRedPacket = false },
        onLaunch = onLaunchRedPacket,
        onUseBackpack = onUseBackpackRedPacket
    )
    if (showTools) RoomToolsDialog(
        room = room,
        isVideoRoom = room.category == "VIDEO",
        onDismiss = { showTools = false },
        onToggleMusic = { play, title -> onToggleMusic(play, title, room.musicStreamUrl) },
        onLogToolAction = onLogModeration,
        onTriggerInviteAgent = onTriggerInviteAgent,
        onOpenPk = {
            when {
                !isNormalRoomForPk -> onToast("PK Battle is only available in Normal voice rooms.")
                isRoomAdmin -> showStartPk = true
                else -> onToast("Only Room Owner or Admin can initiate PK.")
            }
        },
        onOpenRedPacket = { showRedPacket = true }
    )
    if (showMusicPicker) RoomMusicQueueDialog(
        room = room,
        isSeatedOrOwner = mySeatIndex != null || isOwner || isAppOwnerUser,
        canControlMusic = isRoomAdmin,
        audioPlayer = audioPlayer,
        onAddSongToQueue = onAddSongToQueue,
        onUpdateQueueState = onUpdateMusicQueue,
        onUpdateQueueMode = onUpdateMusicQueueMode,
        onQueueAuditAction = { action, detail -> onLogModeration(action, detail) },
        onToast = onToast,
        onDismiss = { showMusicPicker = false }
    )
    if (room.permanent && levelUpCongratsLevel != null) RoomLevelUpCongratsDialog(
        newLevel = levelUpCongratsLevel!!,
        onApplyUnlockedBg = { bgId ->
            onUpdateSettings(
                room.title, room.announcement, room.partnerSeatEnabled, room.guestSeatsEnabled,
                room.highQualityAudio, room.chatRestricted, room.redPacketsDisabled,
                bgId, room.roomDpEmoji, room.roomDpUri
            )
            levelUpCongratsLevel = null
        },
        onDismiss = { levelUpCongratsLevel = null }
    )
    if (showSettings) RoomSettingsAndInfoDialog(
        account = account,
        room = room,
        profiles = profiles,
        isOwner = isOwner,
        isCoLeader = isCoLeader,
        auditLogs = auditLogs,
        dailyExp = roomDailyExp,
        onDismiss = { showSettings = false },
        onOpenLevels = { showSettings = false; showRoomLevels = true },
        onOpenMemberGroup = { showSettings = false; showMemberGroup = true },
        onToggleFollowJoin = onToggleFollowJoin,
        onKickMemberRequest = { id, name -> kickTarget = id to name },
        onUnblockMember = onUnblockMember,
        onToggleRoomAdmin = onToggleRoomAdmin,
        onToggleRoomCoLeader = onToggleRoomCoLeader,
        onBatchSeatControl = onBatchSeatControl,
        onSetRoomPassword = onSetRoomPassword,
        onSave = { t, a, p, gs, hq, cr, rp, bg, dp, dpUri ->
            val safeHq = if (room.permanent) hq else false
            onUpdateSettings(t, a, p, gs, safeHq, cr, rp, bg, dp, dpUri)
        }
    )
    if (menuExpanded) RoomMoreControlSheetDialog(
        room = room,
        isOwner = isOwnerOrCoLeader,
        onSelectModeConfirmed = { targetCat ->
            if (room.pkActive && targetCat != "VOICE") onEndPk()
            if (targetCat == "GAME") showGamePicker = true
            else onSwitchMode(targetCat)
        },
        onOpenSettings = { showSettings = true },
        onOpenLevels = { showRoomLevels = true },
        onOpenMusic = { showMusicPicker = true },
        onOpenPk = {
            when {
                !isNormalRoomForPk -> onToast("PK Battle is only available in Normal voice rooms.")
                isRoomAdmin -> showStartPk = true
                else -> onToast("Only Room Owner or Admin can initiate PK.")
            }
        },
        onInviteFans = onTriggerInviteAgent,
        onUseDoubleCard = onUseDoubleCard,
        onOpenReport = { onToast("Report sent to ZYRO Reporter Agent queue.") },
        onExit = { showExitConfirm = true },
        onToggleHighQualityAudio = onToggleHighQualityAudio,
        onToast = onToast,
        onDismiss = { menuExpanded = false }
    )
    if (showRpResults && rpPacketId.isNotBlank()) {
        RedPacketResultsDialog(
            event = activeRedPacketEvent,
            claims = activeRedPacketClaims,
            myUid = account.userId,
            fallbackAmount = rpTotalAmount,
            fallbackSender = rpSenderName,
            calculating = rpCalculating,
            onDismiss = { showRpResults = false }
        )
    }
    if (showRoomLevels) LevelsOfAdvancedVoiceRoomScreen(
        room = room,
        dailyExp = roomDailyExp,
        myDailyExp = myRoomDailyExp,
        isVip = ZyroCatalog.isUserVipActive(account),
        onPreviewBackground = { bgName ->
            onToast("Background unlock preview: $bgName")
        },
        onDismiss = { showRoomLevels = false }
    )
    if (showMemberGroup) MemberGroupDialog(
        room = room,
        account = account,
        entries = memberGroupEntries,
        config = memberGroupConfig,
        canEditConfig = isRoomAdmin,
        onClaimPrivilege = onClaimMemberGroupPrivilege,
        onSaveConfig = onSaveMemberGroupConfig,
        onOpenChat = { showMemberGroup = false },
        onOpenGifts = {
            showMemberGroup = false
            showGifts = true
        },
        onToast = onToast,
        onDismiss = { showMemberGroup = false }
    )
    if (showGamePicker) GameModePickerSheetDialog(
        currentGame = room.selectedGame,
        currentMode = room.gameMode,
        onConfirm = { g, m ->
            onSwitchMode("GAME")
            onSelectGame(g, m)
        },
        onDismiss = { showGamePicker = false }
    )
    pendingModeSwitch?.let { targetCat ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pendingModeSwitch = null },
            containerColor = Color(0xFF1D133D),
            title = { Text("Switch Room Mode?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "By switching the mode all the players using the mic will stand up. Switch it anyway?",
                    color = Color(0xFFE5DEFF)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingModeSwitch = null
                        onSwitchMode(targetCat)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF10172B))
                ) { Text("Confirm", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingModeSwitch = null }) {
                    Text("Cancel", color = com.example.ui.theme.StarYellow)
                }
            }
        )
    }
    if (showBackpack) BackpackDialog(
        account = account,
        room = room,
        isVerifiedOwner = isVerifiedOwner,
        onDismiss = { showBackpack = false },
        onUseRedPacket = onUseBackpackRedPacket,
        onUseFreeGift = onUseBackpackFreeGift,
        onUseDoubleCard = onUseDoubleCard,
        onEquipFrame = onEquipFrame,
        onUnequipFrame = onUnequipFrame,
        onEquipEntrance = onEquipEntrance,
        onUnequipEntrance = onUnequipEntrance,
        onEquipSeat = onEquipSeat,
        onUnequipSeat = onUnequipSeat,
        onEquipBubble = onEquipBubble,
        onUnequipBubble = onUnequipBubble,
        onOpenStore = onOpenStore
    )
    if (showMyProfileSheet) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showMyProfileSheet = false },
            containerColor = MidnightSurface,
            title = { Text("My Profile in Room", fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    UserAvatarCircle(account.avatarEmoji, account.customDpUri, size = 72.dp)
                    Text(ZyroCatalog.formatStyledName(account.displayName, account.styledNameStyle), style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                    StarBadgePill(account.chancePoints, showCharmPoints = true)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("ID: ${account.zyroId}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        Surface(
                            color = ElectricCyan.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .clickable {
                                    clipboard.setText(androidx.compose.ui.text.AnnotatedString(account.zyroId))
                                    onToast("ZYRO ID Copied Successfully")
                                }
                                .testTag("room_profile_copy_zyro_id")
                        ) {
                            Text(
                                "Copy ID",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text("${account.gender} · ${account.country}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(account.bio.ifBlank { "No bio yet" }, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            },
            confirmButton = {
                Button(onClick = { showMyProfileSheet = false; showEditProfile = true }) { Text("Edit Profile") }
            },
            dismissButton = { TextButton(onClick = { showMyProfileSheet = false }) { Text("Close") } }
        )
    }
    if (showEditProfile) {
        EditProfileDialog(
            account = account,
            onDismiss = { showEditProfile = false },
            onSave = onSaveProfile
        )
    }
    kickTarget?.let { (targetId, targetName) ->
        KickMemberDialog(
            targetId = targetId,
            targetName = targetName,
            onDismiss = { kickTarget = null },
            onConfirmKick = { block ->
                kickTarget = null
                onKickOrBlockMember(targetId, targetName, block)
            }
        )
    }
    if (selectedSeatIndex != null) {
        val idx = selectedSeatIndex!!
        val occTarget = seatOccupants[idx]
        val occIsAppOwner = occTarget != null && com.example.data.RoomOwnerImmunity.isAppOwner(occTarget.uid, "", appConfig)
        SeatControlActionDialog(
            account = account,
            room = room,
            seatIndex = idx,
            occupant = occTarget,
            isOwner = isOwner,
            isRoomAdmin = isRoomAdmin,
            onDismiss = { selectedSeatIndex = null },
            onToggleLock = { onToggleSeatLock(idx) },
            onToggleMute = {
                if (occIsAppOwner && !isAppOwnerUser) {
                    onToast(com.example.data.RoomOwnerImmunity.BLOCKED_MESSAGE)
                } else {
                    onToggleSeatMute(idx)
                }
            },
            onSitHere = {
                if (!isRoomLive && !isRoomAdmin) {
                    onToast("Room is OFF — wait for Owner or Admin to return.")
                } else {
                    onSitOnSeat(idx)
                }
            },
            onStandUp = {
                if (occIsAppOwner && occTarget?.uid != account.userId) {
                    onToast(com.example.data.RoomOwnerImmunity.BLOCKED_MESSAGE)
                } else {
                    onRemoveFromSeat(idx)
                }
            },
            onSendGiftToOccupant = { name ->
                giftInitialRecipient = name
                showGifts = true
            },
            onViewOccupantProfile = { occ ->
                miniProfileTarget = MiniProfileData(occ.uid, occ.name, occ.avatarEmoji, occ.customDpUri, occ.charmPoints, occ.isVip)
            },
            onKickOccupant = { uid, name ->
                if (com.example.data.RoomOwnerImmunity.isAppOwner(uid, "", appConfig)) {
                    onToast(com.example.data.RoomOwnerImmunity.BLOCKED_MESSAGE)
                } else {
                    kickTarget = uid to name
                }
            }
        )
    }
    RoomProfileAndExitDialogsHost(
        account = account,
        room = room,
        profiles = profiles,
        friendUids = friendUids,
        viewedGuards = viewedGuards,
        isOwner = isOwner,
        miniProfileTarget = miniProfileTarget,
        fullProfileTarget = fullProfileTarget,
        guardTarget = guardTarget,
        showExitConfirm = showExitConfirm,
        onSetMiniProfile = { miniProfileTarget = it },
        onSetFullProfile = { fullProfileTarget = it },
        onSetGuardTarget = { guardTarget = it },
        onSetShowExitConfirm = { showExitConfirm = it },
        onShowMyProfile = { showMyProfileSheet = true },
        onAddFriendUser = onAddFriendUser,
        onSendGiftToName = { name ->
            giftInitialRecipient = name
            showGifts = true
        },
        onOpenDirectChat = onOpenDirectChat,
        onProtectUser = onProtectUser,
        onLoadGuardsForUser = onLoadGuardsForUser,
        onConfirmExit = {
            audioPlayer.stop(context)
            onExitExplicitly()
        },
        onToast = onToast
    )

    selectedGiftBreakdownMsg?.let { gMsg ->
        val parts = gMsg.eventMeta.split("|")
        val giftId = parts.getOrNull(1).orEmpty()
        val giftName = ZyroCatalog.resolveGiftById(giftId)?.name ?: "Gift"
        val recipientLabel = parts.getOrNull(4).orEmpty().ifBlank { "All" }
        val totalReturn = parts.getOrNull(7)?.toLongOrNull() ?: 0L
        val totalCharm = parts.getOrNull(8)?.toLongOrNull() ?: 0L
        val token = parts.getOrNull(9).orEmpty()
        val isMulti = token.startsWith("M:")
        val entries = token.drop(2).split(";").filter { it.isNotBlank() }

        AlertDialog(
            onDismissRequest = { selectedGiftBreakdownMsg = null },
            containerColor = MidnightSurface,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (isMulti) "All-Seats Gift Breakdown" else "Lottery Combo Breakdown",
                        color = ChampagneGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "${gMsg.senderName} → $recipientLabel · $giftName",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = RoseQuartz.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Total Charm", fontSize = 10.sp, color = TextSecondary)
                                Text("+$totalCharm", fontSize = 14.sp, color = RoseQuartz, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Surface(
                            color = ChampagneGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Total Return", fontSize = 10.sp, color = TextSecondary)
                                Text("+$totalReturn G", fontSize = 14.sp, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(entries.size) { idx ->
                            val raw = entries[idx]
                            val rowLabel: String
                            val retVal: String
                            val charmVal: String
                            if (isMulti && "=" in raw) {
                                val (who, vals) = raw.split("=", limit = 2)
                                val pair = vals.split(":")
                                rowLabel = who
                                retVal = pair.getOrNull(0) ?: "0"
                                charmVal = pair.getOrNull(1) ?: "0"
                            } else {
                                val pair = raw.split(":")
                                rowLabel = "Roll #${idx + 1}"
                                retVal = pair.getOrNull(0) ?: "0"
                                charmVal = pair.getOrNull(1) ?: "0"
                            }
                            Surface(
                                color = Color(0xFF1F163D),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.1f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(rowLabel, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Return +$retVal G · +$charmVal Charm",
                                        fontSize = 11.sp,
                                        color = if ((retVal.toLongOrNull() ?: 0L) > 0L) ChampagneGold else ElectricCyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedGiftBreakdownMsg = null }) {
                    Text("Close", color = ChampagneGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

private data class MiniProfileData(
    val uid: String,
    val name: String,
    val avatarEmoji: String,
    val customDpUri: String,
    val chancePoints: Long,
    val isVip: Boolean
)

private fun Context.findHostActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
private fun RoomVolumeStreamEffect(roomId: String, isHighQualityActive: Boolean) {
    val context = LocalContext.current
    androidx.compose.runtime.DisposableEffect(roomId, isHighQualityActive) {
        val activity = context.findHostActivity()
        val targetStream = if (isHighQualityActive) AudioManager.STREAM_MUSIC else AudioManager.STREAM_VOICE_CALL
        activity?.volumeControlStream = targetStream
        onDispose {
            activity?.volumeControlStream = AudioManager.USE_DEFAULT_STREAM_TYPE
        }
    }
}

@Composable
private fun RoomVoiceStatusAndHqRow(
    voiceStatus: com.example.data.VoiceRoomStatus,
    isPermanentRoom: Boolean,
    highQualityAudio: Boolean,
    isOwnerOrCoLeader: Boolean,
    onRetryVoice: () -> Unit,
    onToggleHighQualityAudio: ((Boolean) -> Unit)?,
    onToast: (String) -> Unit
) {
    val voiceConnected = voiceStatus.state == com.example.data.VoiceConnectionState.CONNECTED
    val voiceConnecting = voiceStatus.state == com.example.data.VoiceConnectionState.CONNECTING
    val voiceDotColor = when {
        voiceConnected -> EmeraldPulse
        voiceConnecting -> com.example.ui.theme.StarYellow
        else -> RoseQuartz
    }
    val voiceLabel = when {
        voiceConnected && voiceStatus.remoteParticipantCount > 0 ->
            "Voice connected · ${voiceStatus.remoteParticipantCount + 1} in audio"
        voiceConnected -> "Voice connected · Waiting for others"
        voiceConnecting -> "Voice connecting…"
        else -> "Voice not connected · Tap to retry"
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            color = Color(0xFF1B123C).copy(alpha = 0.78f),
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.dp, voiceDotColor.copy(alpha = 0.6f)),
            modifier = Modifier
                .clickable {
                    if (!voiceConnected && !voiceConnecting) {
                        onRetryVoice()
                        onToast("Reconnecting voice…")
                    } else if (voiceStatus.detail.isNotBlank()) {
                        onToast(voiceStatus.detail)
                    }
                }
                .testTag("room_voice_status_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(voiceDotColor)
                )
                Text(
                    text = voiceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (isPermanentRoom) {
            val hqAccent = if (highQualityAudio) EmeraldPulse else TextSecondary
            Surface(
                color = if (highQualityAudio) Color(0xFF064E3B).copy(alpha = 0.88f) else Color(0xFF1B123C).copy(alpha = 0.78f),
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, hqAccent.copy(alpha = 0.75f)),
                modifier = Modifier
                    .clickable {
                        if (isOwnerOrCoLeader && onToggleHighQualityAudio != null) {
                            onToggleHighQualityAudio(!highQualityAudio)
                        } else {
                            onToast(
                                if (highQualityAudio) "System: This room applies high quality mode (Media volume)"
                                else "Call mic mode active (Call volume)"
                            )
                        }
                    }
                    .testTag("room_hq_audio_pill")
            ) {
                Text(
                    text = if (highQualityAudio) "🎵 HQ Media" else "📞 Call Mic",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highQualityAudio) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun RoomFullProfileDialogHost(
    viewerAccount: UserAccount,
    target: com.example.data.FriendRecord,
    isFriend: Boolean,
    guards: List<GuardRecord>,
    room: RoomDoc,
    profiles: List<PublicProfile>,
    onDismiss: () -> Unit,
    onSendGift: () -> Unit,
    onChat: () -> Unit,
    onAddFriend: () -> Unit,
    onOpenGuards: () -> Unit,
    onSwitchTarget: (com.example.data.FriendRecord) -> Unit,
    onToast: (String) -> Unit
) {
    FullPublicProfileDialog(
        viewerAccount = viewerAccount,
        target = target,
        isFriend = isFriend,
        isSelf = target.userId == viewerAccount.userId,
        bffSlots = emptyList(),
        guards = guards,
        ownedRooms = listOfNotNull(room.takeIf { it.ownerUid == target.userId }),
        onSendGift = onSendGift,
        onChat = onChat,
        onAddFriend = onAddFriend,
        onDeleteFriend = { onToast("Open Messages tab to manage friends.") },
        onEditOwnProfile = { onToast("Open Me tab to edit your profile.") },
        onOpenGuard = onOpenGuards,
        onTapGuard = { g ->
            val prof = profiles.firstOrNull { it.userId == g.senderUid }
            val charm = prof?.chancePoints ?: g.totalCharm
            onSwitchTarget(
                com.example.data.FriendRecord(
                    userId = g.senderUid,
                    zyroId = prof?.zyroId?.ifBlank { g.senderUid.take(8) } ?: g.senderUid.take(8),
                    displayName = prof?.displayName?.ifBlank { g.senderName } ?: g.senderName,
                    avatarEmoji = prof?.avatarEmoji?.ifBlank { g.senderAvatar } ?: g.senderAvatar,
                    customDpUri = prof?.customDpUri?.ifBlank { g.senderDpUri } ?: g.senderDpUri,
                    country = prof?.country.orEmpty(),
                    level = charmLevelForPoints(charm),
                    charmPoints = charm,
                    vipLevel = (prof?.vipLevel ?: 1L).toInt().coerceAtLeast(1),
                    isVip = com.example.data.ZyroCatalog.isProfileVipActive(prof?.vipExpiresAtMs ?: 0L),
                    online = prof?.onlineVisible ?: false,
                    familyName = prof?.familyName.orEmpty()
                )
            )
        },
        onOpenBff = { onToast("Open Me → My Home to view BFFs.") },
        onOpenRoom = { onDismiss() },
        onReport = { onToast("Report submitted for ${target.displayName}") },
        onBlock = { onToast("Use Messages settings to block users.") },
        onChangeAlias = { onToast("Open Messages chat settings to set alias.") },
        onToast = onToast,
        onDismiss = onDismiss
    )
}

@Composable
private fun RoomProfileAndExitDialogsHost(
    account: UserAccount,
    room: RoomDoc,
    profiles: List<PublicProfile>,
    friendUids: Set<String>,
    viewedGuards: List<GuardRecord>,
    isOwner: Boolean,
    miniProfileTarget: MiniProfileData?,
    fullProfileTarget: com.example.data.FriendRecord?,
    guardTarget: Pair<String, String>?,
    showExitConfirm: Boolean,
    onSetMiniProfile: (MiniProfileData?) -> Unit,
    onSetFullProfile: (com.example.data.FriendRecord?) -> Unit,
    onSetGuardTarget: (Pair<String, String>?) -> Unit,
    onSetShowExitConfirm: (Boolean) -> Unit,
    onShowMyProfile: () -> Unit,
    onAddFriendUser: (String, String) -> Unit,
    onSendGiftToName: (String) -> Unit,
    onOpenDirectChat: (String, String) -> Unit,
    onProtectUser: (String, String) -> Unit,
    onLoadGuardsForUser: (String) -> Unit,
    onConfirmExit: () -> Unit,
    onToast: (String) -> Unit
) {
    if (miniProfileTarget != null) {
        val target = miniProfileTarget
        val matchedProfile = profiles.firstOrNull { it.userId == target.uid }
        val matchedZyroId = matchedProfile?.zyroId?.ifBlank { target.uid.take(10) } ?: target.uid.take(10)
        val isSelfTarget = target.uid == account.userId
        val isFriendTarget = target.uid in friendUids || (matchedZyroId.isNotBlank() && matchedZyroId in friendUids)
        val displayNameResolved = matchedProfile?.displayName?.ifBlank { target.name } ?: target.name
        val avatarResolved = matchedProfile?.avatarEmoji?.ifBlank { target.avatarEmoji } ?: target.avatarEmoji
        val dpResolved = matchedProfile?.customDpUri?.ifBlank { target.customDpUri } ?: target.customDpUri
        val charmResolved = matchedProfile?.chancePoints ?: target.chancePoints
        val isVipResolved = target.isVip || ((matchedProfile?.vipExpiresAtMs ?: 0L) > System.currentTimeMillis())
        MiniToFullProfileDialog(
            name = displayNameResolved,
            zyroId = matchedZyroId,
            avatarEmoji = avatarResolved,
            customDpUri = dpResolved,
            chancePoints = charmResolved,
            isVip = isVipResolved,
            isSelf = isSelfTarget,
            isFriend = isFriendTarget,
            bio = matchedProfile?.bio.orEmpty(),
            onDismiss = { onSetMiniProfile(null) },
            onAddFriend = { onAddFriendUser(target.uid, displayNameResolved) },
            onSendGift = { onSendGiftToName(displayNameResolved) },
            onMessageUser = { onOpenDirectChat(target.uid, displayNameResolved) },
            onProtectUser = { onProtectUser(target.uid, displayNameResolved) },
            onViewGuards = {
                onLoadGuardsForUser(target.uid)
                onSetGuardTarget(target.uid to displayNameResolved)
            },
            onOpenFullProfile = {
                onLoadGuardsForUser(target.uid)
                onSetFullProfile(
                    com.example.data.FriendRecord(
                        userId = target.uid,
                        zyroId = matchedZyroId,
                        displayName = displayNameResolved,
                        avatarEmoji = avatarResolved,
                        customDpUri = dpResolved,
                        gender = matchedProfile?.gender.orEmpty(),
                        country = matchedProfile?.country.orEmpty(),
                        level = charmLevelForPoints(charmResolved),
                        charmPoints = charmResolved,
                        vipLevel = (matchedProfile?.vipLevel ?: 1L).toInt().coerceAtLeast(1),
                        isVip = isVipResolved,
                        online = matchedProfile?.onlineVisible ?: true,
                        activeRoomId = room.id,
                        activeRoomName = room.title,
                        bio = matchedProfile?.bio.orEmpty(),
                        familyName = matchedProfile?.familyName.orEmpty()
                    )
                )
            }
        )
    }
    fullProfileTarget?.let { fTarget ->
        RoomFullProfileDialogHost(
            viewerAccount = account,
            target = fTarget,
            isFriend = fTarget.userId in friendUids || (fTarget.zyroId.isNotBlank() && fTarget.zyroId in friendUids),
            guards = viewedGuards,
            room = room,
            profiles = profiles,
            onDismiss = { onSetFullProfile(null) },
            onSendGift = {
                onSetFullProfile(null)
                onSendGiftToName(fTarget.displayName)
            },
            onChat = {
                onSetFullProfile(null)
                onOpenDirectChat(fTarget.userId, fTarget.displayName)
            },
            onAddFriend = { onAddFriendUser(fTarget.userId, fTarget.displayName) },
            onOpenGuards = {
                onSetFullProfile(null)
                onLoadGuardsForUser(fTarget.userId)
                onSetGuardTarget(fTarget.userId to fTarget.displayName)
            },
            onSwitchTarget = { next ->
                onLoadGuardsForUser(next.userId)
                onSetFullProfile(next)
            },
            onToast = onToast
        )
    }
    if (guardTarget != null) {
        val (gUid, gName) = guardTarget
        GuardLeaderboardDialog(
            targetName = gName,
            targetUid = gUid,
            isSelf = gUid == account.userId,
            guards = viewedGuards,
            onProtect = { onProtectUser(gUid, gName) },
            onTapGuard = { guard ->
                onSetGuardTarget(null)
                if (guard.senderUid == account.userId) {
                    onShowMyProfile()
                } else {
                    val gp = profiles.firstOrNull { it.userId == guard.senderUid }
                    onSetMiniProfile(
                        MiniProfileData(
                            uid = guard.senderUid,
                            name = gp?.displayName?.ifBlank { guard.senderName } ?: guard.senderName,
                            avatarEmoji = gp?.avatarEmoji?.ifBlank { guard.senderAvatar } ?: guard.senderAvatar,
                            customDpUri = gp?.customDpUri?.ifBlank { guard.senderDpUri } ?: guard.senderDpUri,
                            chancePoints = gp?.chancePoints ?: guard.totalCharm,
                            isVip = (gp?.vipExpiresAtMs ?: 0L) > System.currentTimeMillis()
                        )
                    )
                }
            },
            onDismiss = { onSetGuardTarget(null) }
        )
    }
    if (showExitConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { onSetShowExitConfirm(false) },
            containerColor = Color(0xFF1D133D),
            title = { Text("Exit Voice Room?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    when {
                        isOwner && !room.permanent ->
                            "Leaving as Owner will permanently delete this Temporary Room and exit everyone inside. Are you sure?"
                        isOwner && room.permanent ->
                            "Your Permanent Advanced Room will stay saved and visible (Offline until you return). Leave now?"
                        else ->
                            "Are you sure you want to leave ${room.title.ifBlank { "this room" }}?"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE5DEFF)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetShowExitConfirm(false)
                        onConfirmExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_exit_room_btn")
                ) { Text("Confirm", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { onSetShowExitConfirm(false) }) {
                    Text("Cancel", color = com.example.ui.theme.StarYellow)
                }
            }
        )
    }
}


