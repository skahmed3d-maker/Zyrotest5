package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminRecord
import com.example.data.AppConfigDoc
import com.example.data.AuditLogEntry
import com.example.data.CoinLedgerEntry
import com.example.data.ConversationDoc
import com.example.data.ConversationMessage
import com.example.data.EventItem
import com.example.data.FamilyDoc
import com.example.data.FamilyMemberDoc
import com.example.data.FamilyTaskClaimDoc
import com.example.data.FamilyTaskSpec
import com.example.data.GiftAnimationEvent
import com.example.data.GiftCatalogItem
import com.example.data.GiftWallEntry
import com.example.data.GlobalGiftBroadcastDoc
import com.example.data.GuardRecord
import com.example.data.MemberGroupConfigDoc
import com.example.data.MemberGroupEntryDoc
import com.example.data.MovementPost
import com.example.data.NotificationItem
import com.example.data.PaidWeeklyPackSpec
import com.example.data.PublicProfile
import com.example.data.RedPacketClaimDoc
import com.example.data.RedPacketEventDoc
import com.example.data.ReportItem
import com.example.data.RingSpec
import com.example.data.RoomDailyExpDoc
import com.example.data.RoomDoc
import com.example.data.RoomMessage
import com.example.data.RoomOwnerImmunity
import com.example.data.RoomSongEntry
import com.example.data.RoomUserDailyExpDoc
import com.example.data.RoomVideoEntry
import com.example.data.ShopCatalogEntry
import com.example.data.ShopItemDoc
import com.example.data.TopupOrderDoc
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.UserStickerItem
import com.example.data.ZyroAgentsService
import com.example.data.ZyroCatalog
import com.example.data.ZyroDomainRules
import com.example.data.ZyroRepository
import com.example.ui.screens.CinematicGiftEngine
import com.example.ui.screens.GiftPlaybackQueue
import com.example.ui.screens.LiveEmojiBurst
import com.example.ui.screens.ZyroLiveEmojiDef
import com.example.ui.screens.ZyroLiveEmojis
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@OptIn(ExperimentalCoroutinesApi::class)
class ZyroViewModel(
    private val currentUserId: String,
    private val repo: ZyroRepository,
    private val agents: ZyroAgentsService = ZyroAgentsService()
) : ViewModel() {

    private fun unwrapFirestoreError(error: Throwable, fallback: String): UiState.Error {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        return UiState.Error((fsErr ?: error).message ?: fallback)
    }

    val isVerifiedOwner: Boolean =
        ZyroCatalog.isVerifiedOwnerEmail(
            Firebase.auth.currentUser?.email,
            Firebase.auth.currentUser?.isEmailVerified == true
        )

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    /** Room-scoped notices/toasts shown strictly inside the active, unminimized room. */
    private val _roomToastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val roomToastMessage: SharedFlow<String> = _roomToastMessage.asSharedFlow()

    private val _secondaryStreamsEnabled = MutableStateFlow(false)

    fun enableSecondaryStreams() {
        _secondaryStreamsEnabled.value = true
    }

    /** Per-gift-send pending optimistic gold deductions keyed by unique eventId. */
    private val _pendingGiftDebits = MutableStateFlow<Map<String, Long>>(emptyMap())

    /** Per-room optimistic gift chat lines keyed by roomId so messages appear instantaneously on tap. */
    private val _optimisticRoomMessages = MutableStateFlow<Map<String, List<RoomMessage>>>(emptyMap())

    /** Serializes Firestore gift send transactions per user so rapid taps never collide with FAILED_PRECONDITION. */
    private val giftSendMutex = Mutex()

    private val rawAccountState: StateFlow<UiState<UserAccount?>> = repo.observeMyAccount(currentUserId)
        .map<UserAccount?, UiState<UserAccount?>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreError(it, "Failed to load account.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val accountState: StateFlow<UiState<UserAccount?>> = combine(
        rawAccountState,
        _pendingGiftDebits
    ) { state, debits ->
        val totalDebit = debits.values.sum()
        if (totalDebit > 0L && state is UiState.Success && state.data != null) {
            state.copy(data = state.data.copy(goldCoins = (state.data.goldCoins - totalDebit).coerceAtLeast(0L)))
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val hasAdminDoc: StateFlow<Boolean> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(false)
            else repo.observeAdminAccess(currentUserId)
                .catch { if (it is CancellationException) throw it; emit(false) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val isAdminUser: StateFlow<Boolean> = hasAdminDoc
        .map { it || isVerifiedOwner }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), isVerifiedOwner)

    val roomsState: StateFlow<UiState<List<RoomDoc>>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(UiState.Success(emptyList()))
            else repo.observeRooms(currentUserId)
                .map<List<RoomDoc>, UiState<List<RoomDoc>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "Failed to load rooms.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val publicProfilesState: StateFlow<UiState<List<PublicProfile>>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(UiState.Success(emptyList()))
            else repo.observePublicProfiles(currentUserId)
                .map<List<PublicProfile>, UiState<List<PublicProfile>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "Failed to load profiles.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val eventsState: StateFlow<UiState<List<EventItem>>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(UiState.Success(emptyList()))
            else repo.observeEvents(currentUserId)
                .map<List<EventItem>, UiState<List<EventItem>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "Failed to load events.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val movementsState: StateFlow<UiState<List<MovementPost>>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(UiState.Success(emptyList()))
            else repo.observeMovements(currentUserId)
                .map<List<MovementPost>, UiState<List<MovementPost>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "Failed to load movements.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val familiesState: StateFlow<UiState<List<FamilyDoc>>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(UiState.Success(emptyList()))
            else repo.observeFamilies(currentUserId)
                .map<List<FamilyDoc>, UiState<List<FamilyDoc>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "Failed to load families.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _viewedFamilyId = MutableStateFlow("")
    fun setViewedFamilyId(familyId: String) {
        _viewedFamilyId.value = familyId
    }

    val familyMembersState: StateFlow<List<FamilyMemberDoc>> = combine(
        _secondaryStreamsEnabled,
        _viewedFamilyId,
        accountState
    ) { enabled, viewedId, accState ->
        val fid = viewedId.ifBlank { (accState as? UiState.Success)?.data?.familyId.orEmpty() }
        if (enabled) fid else ""
    }.distinctUntilChanged().flatMapLatest { fid ->
        if (fid.isBlank()) flowOf(emptyList())
        else repo.observeFamilyMembers(fid, currentUserId).catch { if (it is CancellationException) throw it; emit(emptyList()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val familyTaskClaimsState: StateFlow<Set<String>> = combine(
        _secondaryStreamsEnabled,
        _viewedFamilyId,
        accountState
    ) { enabled, viewedId, accState ->
        val fid = viewedId.ifBlank { (accState as? UiState.Success)?.data?.familyId.orEmpty() }
        if (enabled) fid else ""
    }.distinctUntilChanged().flatMapLatest { fid ->
        val dayKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(java.util.Date())
        if (fid.isBlank()) flowOf(emptySet())
        else repo.observeFamilyTaskClaims(fid, currentUserId, dayKey).catch { if (it is CancellationException) throw it; emit(emptySet()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val globalGiftBroadcastsState: StateFlow<List<GlobalGiftBroadcastDoc>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(emptyList())
            else repo.observeGlobalGiftBroadcasts(currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val conversationsState: StateFlow<UiState<List<ConversationDoc>>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(UiState.Success(emptyList()))
            else repo.observeConversations(currentUserId)
                .map<List<ConversationDoc>, UiState<List<ConversationDoc>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "Failed to load messages.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(UiState.Success(emptyList()))
            else repo.observeNotifications(currentUserId)
                .map<List<NotificationItem>, UiState<List<NotificationItem>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "Failed to load notifications.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val ledgerState: StateFlow<UiState<List<CoinLedgerEntry>>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(UiState.Success(emptyList()))
            else repo.observeMyLedger(currentUserId, isVerifiedOwner)
                .map<List<CoinLedgerEntry>, UiState<List<CoinLedgerEntry>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "Failed to load coin ledger.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val reportsState: StateFlow<UiState<List<ReportItem>>> = combine(_secondaryStreamsEnabled, isAdminUser) { enabled, admin ->
        enabled to admin
    }.flatMapLatest { (enabled, admin) ->
        if (!enabled) flowOf(UiState.Success(emptyList()))
        else repo.observeReports(currentUserId, admin)
            .map<List<ReportItem>, UiState<List<ReportItem>>> { UiState.Success(it) }
            .catch { emit(unwrapFirestoreError(it, "Failed to load reports.")) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val globalAuditLogsState: StateFlow<List<AuditLogEntry>> = combine(_secondaryStreamsEnabled, isAdminUser) { enabled, admin ->
        enabled && admin
    }.flatMapLatest { active ->
        if (!active) flowOf(emptyList())
        else repo.observeGlobalAuditLogs(currentUserId)
            .catch { if (it is CancellationException) throw it; emit(emptyList()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminsListState: StateFlow<List<AdminRecord>> =
        if (!isVerifiedOwner) MutableStateFlow(emptyList())
        else _secondaryStreamsEnabled
            .flatMapLatest { enabled ->
                if (!enabled) flowOf(emptyList())
                else repo.observeAdmins(currentUserId)
                    .catch { if (it is CancellationException) throw it; emit(emptyList()) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val appConfig: StateFlow<AppConfigDoc> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(AppConfigDoc())
            else repo.observeAppConfig(currentUserId)
                .catch { if (it is CancellationException) throw it; emit(AppConfigDoc()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppConfigDoc())

    val userStickers: StateFlow<List<UserStickerItem>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled || currentUserId.isBlank()) flowOf(emptyList())
            else repo.observeUserStickers(currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val shopItemsState: StateFlow<List<ShopItemDoc>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(ZyroCatalog.defaultShopItems)
            else repo.observeShopItems(currentUserId)
                .map { remote ->
                    val byId = LinkedHashMap<String, ShopItemDoc>()
                    ZyroCatalog.defaultShopItems.forEach { byId[it.id] = it }
                    remote.forEach { byId[it.id] = it }
                    byId.values.toList()
                }
                .catch { if (it is CancellationException) throw it; emit(ZyroCatalog.defaultShopItems) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ZyroCatalog.defaultShopItems)

    // Real Guard List (Top 100 Guards for self and viewed profiles)
    val myGuardsState: StateFlow<List<GuardRecord>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(emptyList())
            else repo.observeGuardList(currentUserId, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _viewedGuardTargetUid = MutableStateFlow<String?>(null)
    val viewedGuardsState: StateFlow<List<GuardRecord>> = _viewedGuardTargetUid
        .flatMapLatest { target ->
            if (target.isNullOrBlank()) flowOf(emptyList())
            else repo.observeGuardList(target, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Real-time Gift Wall from Firestore giftEvents (updates live for self + other users!)
    val myGiftWallState: StateFlow<List<GiftWallEntry>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(emptyList())
            else repo.observeGiftWall(currentUserId, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Website Auto-TopUp Orders (EasyPaisa / JazzCash / Bank)
    val myTopupOrdersState: StateFlow<List<TopupOrderDoc>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled) flowOf(emptyList())
            else repo.observeMyTopupOrders(currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Owner-only view of all topupOrders
    val allTopupOrdersState: StateFlow<List<TopupOrderDoc>> = _secondaryStreamsEnabled
        .flatMapLatest { enabled ->
            if (!enabled || !isVerifiedOwner) flowOf(emptyList())
            else repo.observeAllTopupOrders(currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Active / Minimized Room Overlay State
    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _roomMinimized = MutableStateFlow(false)
    val roomMinimized: StateFlow<Boolean> = _roomMinimized.asStateFlow()

    val activeRoom: StateFlow<RoomDoc?> = combine(activeRoomId, roomsState) { id, state ->
        if (id == null) null
        else (state as? UiState.Success)?.data?.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeRoomMessages: StateFlow<List<RoomMessage>> = activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repo.observeRoomMessages(id, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoomAuditLogs: StateFlow<List<AuditLogEntry>> = activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repo.observeRoomAuditLogs(id, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val activeRoomPacketKey = activeRoom
        .map { room -> if (room == null) ("" to "") else (room.id to room.activeRedPacketId) }
        .distinctUntilChanged()

    val activeRedPacketEvent: StateFlow<RedPacketEventDoc?> = activeRoomPacketKey
        .flatMapLatest { (roomId, packetId) ->
            if (roomId.isBlank() || packetId.isBlank()) flowOf(null)
            else repo.observeRedPacketEvent(roomId, packetId, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(null) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeRedPacketClaims: StateFlow<List<RedPacketClaimDoc>> = activeRoomPacketKey
        .flatMapLatest { (roomId, packetId) ->
            if (roomId.isBlank() || packetId.isBlank()) flowOf(emptyList())
            else repo.observeRedPacketClaims(roomId, packetId, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoomDailyExp: StateFlow<RoomDailyExpDoc?> = activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null)
            else repo.observeRoomDailyExp(id, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(null) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val myRoomDailyExp: StateFlow<RoomUserDailyExpDoc?> = activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank() || currentUserId.isBlank()) flowOf(null)
            else repo.observeMyRoomDailyExp(id, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(null) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeMemberGroupEntries: StateFlow<List<MemberGroupEntryDoc>> = activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repo.observeMemberGroupEntries(id)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeMemberGroupConfig: StateFlow<MemberGroupConfigDoc?> = activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null)
            else repo.observeMemberGroupConfig(id)
                .catch { if (it is CancellationException) throw it; emit(null) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private var redPacketClaimInFlight = false

    // Active Conversation
    private val _activeConvId = MutableStateFlow<String?>(null)
    val activeConvId: StateFlow<String?> = _activeConvId.asStateFlow()

    val activeConversationMessages: StateFlow<List<ConversationMessage>> = activeConvId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repo.observeConversationMessages(id, currentUserId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Local session history
    private val _relatedRoomIds = MutableStateFlow<Set<String>>(emptySet())
    val relatedRoomIds: StateFlow<Set<String>> = _relatedRoomIds.asStateFlow()

    private val _followedRoomIds = MutableStateFlow<Set<String>>(emptySet())
    val followedRoomIds: StateFlow<Set<String>> = _followedRoomIds.asStateFlow()

    private val _activeEmojiBurst = MutableStateFlow<String?>(null)
    val activeEmojiBurst: StateFlow<String?> = _activeEmojiBurst.asStateFlow()

    private val _seatEmojiMap = MutableStateFlow<Map<String, LiveEmojiBurst>>(emptyMap())
    val seatEmojiMap: StateFlow<Map<String, LiveEmojiBurst>> = _seatEmojiMap.asStateFlow()

    private val giftPlaybackQueue = GiftPlaybackQueue()
    private var lastGiftStartedAtMs: Long = 0L
    private var lastGiftSenderName: String = ""
    private var lastGiftId: String = ""

    private val _activeGiftAnimation = MutableStateFlow<GiftAnimationEvent?>(null)
    val activeGiftAnimation: StateFlow<GiftAnimationEvent?> = _activeGiftAnimation.asStateFlow()

    private val _lastBlindBoxWin = MutableStateFlow<com.example.data.BlindBoxWinEvent?>(null)
    val lastBlindBoxWin: StateFlow<com.example.data.BlindBoxWinEvent?> = _lastBlindBoxWin.asStateFlow()

    fun clearBlindBoxWin() {
        _lastBlindBoxWin.value = null
    }

    private fun enqueueOrExtendGiftAnimation(incoming: GiftAnimationEvent) {
        val now = System.currentTimeMillis()
        val current = _activeGiftAnimation.value
        val canExtend = current != null && ZyroDomainRules.shouldExtendCombo(
            activeSenderName = current.senderName,
            activeGiftId = current.gift.id,
            lastTriggeredMs = lastGiftStartedAtMs,
            newSenderName = incoming.senderName,
            newGiftId = incoming.gift.id,
            nowMs = now
        )
        if (canExtend && current != null) {
            lastGiftStartedAtMs = now
            lastGiftSenderName = incoming.senderName
            lastGiftId = incoming.gift.id
            _activeGiftAnimation.value = current.copy(
                comboCount = current.comboCount + incoming.comboCount.coerceAtLeast(1),
                rebateCoins = current.rebateCoins + incoming.rebateCoins,
                charmAdded = current.charmAdded + incoming.charmAdded,
                isComboStep = true
            )
            return
        }
        if (current == null) {
            lastGiftStartedAtMs = now
            lastGiftSenderName = incoming.senderName
            lastGiftId = incoming.gift.id
            _activeGiftAnimation.value = incoming
        } else {
            giftPlaybackQueue.enqueue(incoming)
        }
    }

    private val _giftSendInFlight = MutableStateFlow(false)
    val giftSendInFlight: StateFlow<Boolean> = _giftSendInFlight.asStateFlow()

    private val _vipEntranceBanner = MutableStateFlow<String?>(null)
    val vipEntranceBanner: StateFlow<String?> = _vipEntranceBanner.asStateFlow()

    private val _roomJoinedAtMs = MutableStateFlow(0L)
    val roomJoinedAtMsFlow: StateFlow<Long> = _roomJoinedAtMs.asStateFlow()

    private val _chatClearedAtMs = MutableStateFlow(0L)

    val visibleRoomMessages: StateFlow<List<RoomMessage>> = combine(
        activeRoomId,
        activeRoomMessages,
        _optimisticRoomMessages,
        _roomJoinedAtMs,
        _chatClearedAtMs
    ) { roomId, msgs, optimisticMap, joinedAt, clearedAt ->
        val cutoff = maxOf(joinedAt, clearedAt)
        val persisted = if (cutoff <= 0L) emptyList()
        else msgs.filter { m ->
            val ts = m.createdAt?.toDate()?.time
            ts == null || ts >= cutoff - 1500L
        }
        val persistedEventIds = persisted.mapNotNull { it.eventMeta.substringBefore('|').takeIf(String::isNotBlank) }.toSet()
        val pending = if (roomId.isNullOrBlank()) emptyList()
        else optimisticMap[roomId].orEmpty().filter { opt ->
            val evId = opt.eventMeta.substringBefore('|')
            evId.isBlank() || evId !in persistedEventIds
        }
        persisted + pending
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private var heartbeatJob: kotlinx.coroutines.Job? = null
    private val seenEmojiEventIds = mutableSetOf<String>()
    private val seenGiftEventIds = mutableSetOf<String>()
    private var lastSyncedAccountKey: String = ""
    private var lastKnownAdminRoomId: String? = null
    private var lastKnownIsAdminInRoom: Boolean = false

    init {
        // Auto-sync publicProfiles/{uid} with permanent zyroId once account loads
        viewModelScope.launch {
            accountState.collect { st ->
                val acc = (st as? UiState.Success)?.data ?: return@collect
                val key = "${acc.zyroId}|${acc.displayName}|${acc.customDpUri}|${acc.avatarEmoji}|${acc.chancePoints}"
                if (acc.userId.isNotBlank() && key != lastSyncedAccountKey) {
                    lastSyncedAccountKey = key
                    repo.ensurePublicProfileSynced(acc)
                }
            }
        }
        // Real-time Room Admin assign/remove notification + auto-exit everyone if Temporary Room is closed/deleted
        var seenActiveRoomId: String? = null
        viewModelScope.launch {
            combine(activeRoomId, roomsState) { id, state -> id to state }.collect { (id, state) ->
                if (id == null) {
                    seenActiveRoomId = null
                    lastKnownAdminRoomId = null
                    lastKnownIsAdminInRoom = false
                    return@collect
                }
                val loadedRooms = (state as? UiState.Success)?.data ?: return@collect
                val room = loadedRooms.firstOrNull { it.id == id }
                if (room == null) {
                    if (seenActiveRoomId == id) {
                        heartbeatJob?.cancel()
                        heartbeatJob = null
                        seenActiveRoomId = null
                        lastKnownAdminRoomId = null
                        lastKnownIsAdminInRoom = false
                        _activeRoomId.value = null
                        _roomMinimized.value = false
                        _roomJoinedAtMs.value = 0L
                        _chatClearedAtMs.value = 0L
                        _seatEmojiMap.value = emptyMap()
                        _activeGiftAnimation.value = null
                        _activeEmojiBurst.value = null
                        _vipEntranceBanner.value = null
                        emitToast("Room closed by owner.")
                    }
                    return@collect
                }
                seenActiveRoomId = id
                val isCurrentlyAdmin = room.permanent && currentUserId in room.roomAdminUids
                if (lastKnownAdminRoomId == room.id && room.ownerUid != currentUserId && room.permanent) {
                    if (!lastKnownIsAdminInRoom && isCurrentlyAdmin) {
                        emitToast("You have been assigned as Admin")
                        _vipEntranceBanner.value = "👑 You have been assigned as Admin"
                    } else if (lastKnownIsAdminInRoom && !isCurrentlyAdmin) {
                        emitToast("You are no longer Admin")
                        _vipEntranceBanner.value = "You are no longer Admin"
                    }
                }
                lastKnownAdminRoomId = room.id
                lastKnownIsAdminInRoom = isCurrentlyAdmin
            }
        }
        // Live real-time sync for animated emojis & cinematic gifts (NO replay on join/reconnect)
        viewModelScope.launch {
            activeRoomMessages.collect { msgs ->
                val joinedAt = _roomJoinedAtMs.value
                if (joinedAt <= 0L) return@collect
                for (msg in msgs.takeLast(20)) {
                    val createdMs = msg.createdAt?.toDate()?.time ?: continue
                    if (createdMs < joinedAt - 1500L) continue
                    val meta = msg.eventMeta
                    if (msg.kind == "EMOJI" && meta.isNotBlank()) {
                        val burst = ZyroLiveEmojis.decodeMeta(meta, msg.senderUid, createdMs) ?: continue
                        if (seenEmojiEventIds.add(burst.eventId)) {
                            _seatEmojiMap.value = _seatEmojiMap.value + (burst.senderUid to burst)
                            launch {
                                delay(5200L)
                                val current = _seatEmojiMap.value[burst.senderUid]
                                if (current?.eventId == burst.eventId) {
                                    _seatEmojiMap.value = _seatEmojiMap.value - burst.senderUid
                                }
                            }
                        }
                    } else if (msg.kind == "GIFT" && meta.isNotBlank() && msg.senderUid != currentUserId) {
                        val parts = meta.split("|")
                        val evId = parts.getOrNull(0).orEmpty()
                        if (evId.isBlank() || !seenGiftEventIds.add(evId)) continue
                        val giftId = parts.getOrNull(1).orEmpty()
                        val gift = ZyroCatalog.resolveGiftById(giftId) ?: continue
                        val combo = parts.getOrNull(2)?.toIntOrNull()?.coerceIn(1, 99) ?: 1
                        val level = parts.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 4)
                            ?: CinematicGiftEngine.resolveLevel(gift, appConfig.value)
                        val recip = parts.getOrNull(4).orEmpty().ifBlank { "Host" }
                        val dur = parts.getOrNull(5)?.toLongOrNull() ?: appConfig.value.giftDurationMs
                        val jackpot = parts.getOrNull(6) == "1"
                        val rebate = parts.getOrNull(7)?.toLongOrNull() ?: 0L
                        val charm = parts.getOrNull(8)?.toLongOrNull() ?: 0L
                        val profiles = (publicProfilesState.value as? UiState.Success)?.data.orEmpty()
                        val senderProf = profiles.firstOrNull { it.userId == msg.senderUid }
                        val recipProf = profiles.firstOrNull { it.displayName.equals(recip, ignoreCase = true) }
                        val currentRoom = activeRoom.value
                        val recipDp = recipProf?.customDpUri?.takeIf { it.isNotBlank() }
                            ?: currentRoom?.takeIf { it.ownerName.equals(recip, ignoreCase = true) }?.ownerDpUri.orEmpty()
                            .ifBlank {
                                currentRoom?.let { r ->
                                    ZyroCatalog.parseSeatOccupants(r.seatOccupantEntries).values
                                        .firstOrNull { it.name.equals(recip, ignoreCase = true) }?.customDpUri.orEmpty()
                                }.orEmpty()
                            }
                        enqueueOrExtendGiftAnimation(
                            GiftAnimationEvent(
                                id = createdMs,
                                eventId = evId,
                                senderName = msg.senderName,
                                senderDpUri = senderProf?.customDpUri.orEmpty(),
                                senderAvatar = senderProf?.avatarEmoji ?: "✨",
                                recipientName = recip,
                                recipientUid = recipProf?.userId.orEmpty(),
                                recipientDpUri = recipDp,
                                gift = gift,
                                comboCount = combo,
                                rebateCoins = rebate,
                                roomPointsAdded = 0L,
                                charmAdded = charm,
                                isLuckyJackpot = jackpot,
                                animationLevel = level,
                                isComboStep = combo > 1 && level <= 2,
                                durationMs = dur,
                                isGlobalBroadcast = gift.coinCost >= ZyroDomainRules.BIG_GIFT_THRESHOLD
                            )
                        )
                    }
                }
            }
        }
    }

    private val _rechargeStoreOpen = MutableStateFlow(false)
    val rechargeStoreOpen: StateFlow<Boolean> = _rechargeStoreOpen.asStateFlow()

    private val _aiBusy = MutableStateFlow(false)
    val aiBusy: StateFlow<Boolean> = _aiBusy.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _lookupProfile = MutableStateFlow<PublicProfile?>(null)
    val lookupProfile: StateFlow<PublicProfile?> = _lookupProfile.asStateFlow()

    private val _lookupBusy = MutableStateFlow(false)
    val lookupBusy: StateFlow<Boolean> = _lookupBusy.asStateFlow()

    private val _lookupError = MutableStateFlow<String?>(null)
    val lookupError: StateFlow<String?> = _lookupError.asStateFlow()

    fun currentAccount(): UserAccount? = (accountState.value as? UiState.Success)?.data

    fun emitToast(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    fun emitRoomToast(msg: String) {
        if (_activeRoomId.value != null && !_roomMinimized.value) {
            _roomToastMessage.tryEmit(msg)
        }
    }

    fun clearAiError() {
        _aiError.value = null
    }

    // --- Profile & Rewards ---

    fun saveProfile(
        displayName: String,
        styledNameStyle: String,
        avatarEmoji: String,
        bio: String,
        gender: String = "Unspecified",
        country: String = "Pakistan",
        customDpUri: String = ""
    ) {
        viewModelScope.launch {
            repo.createOrUpdateProfile(displayName, styledNameStyle, avatarEmoji, bio, gender, country, customDpUri)
                .onSuccess { emitToast("ZYRO profile saved (${it.zyroId})") }
                .onFailure { emitToast(it.message ?: "Failed to save profile.") }
        }
    }

    fun updatePrivacy(hideLocation: Boolean, invisibleMode: Boolean) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.updatePrivacySettings(acc, hideLocation, invisibleMode)
                .onSuccess { emitToast("Privacy settings updated") }
                .onFailure { emitToast(it.message ?: "Failed to update privacy.") }
        }
    }

    fun claimDailyReward() {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.claimDailyReward(acc)
                .onSuccess { emitToast("+$it Gold daily streak reward claimed!") }
                .onFailure { emitToast(it.message ?: "Unable to claim reward.") }
        }
    }

    fun claimWeeklyBonus(bonus: ZyroCatalog.WeeklyBonusSpec) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.claimWeeklyBonus(acc, bonus)
                .onSuccess { emitToast("${bonus.title} claimed! +${bonus.goldReward} G & ${bonus.freeGiftCount}× Free 200G Gift in Backpack!") }
                .onFailure { emitToast(it.message ?: "Unable to claim weekly bonus.") }
        }
    }

    fun completeTask(title: String, coins: Long) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.completeQuickTask(acc, title, coins)
                .onSuccess { emitToast("Task completed: +$coins Gold") }
                .onFailure { emitToast(it.message ?: "Task reward failed.") }
        }
    }

    fun claimEventMilestone(milestoneId: String, title: String, bonusGold: Long) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.claimEventMilestone(acc, milestoneId, title, bonusGold)
                .onSuccess { emitToast("Sent to Bag! $title (+$bonusGold Gold)") }
                .onFailure { emitToast(it.message ?: "Unable to claim milestone reward.") }
        }
    }

    fun linkCp(partnerZyroId: String, ring: RingSpec) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.linkCpPartner(acc, partnerZyroId, ring)
                .onSuccess { emitToast("Linked ${ring.name} with $partnerZyroId") }
                .onFailure { emitToast(it.message ?: "CP link failed.") }
        }
    }

    fun unlinkCp() {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.unlinkCpPartner(acc)
                .onSuccess { emitToast("CP link removed safely.") }
                .onFailure { emitToast(it.message ?: "Unlink failed.") }
        }
    }

    // --- Rooms ---

    fun joinRoom(room: RoomDoc) {
        val previousRoom = activeRoom.value?.takeIf { it.id.isNotBlank() && it.id != room.id }
        val now = System.currentTimeMillis()
        _roomJoinedAtMs.value = now
        _chatClearedAtMs.value = 0L
        seenEmojiEventIds.clear()
        seenGiftEventIds.clear()
        _seatEmojiMap.value = emptyMap()
        _activeGiftAnimation.value = null
        _activeRoomId.value = room.id
        _roomMinimized.value = false
        _relatedRoomIds.value = _relatedRoomIds.value + room.id
        heartbeatJob?.cancel()
        val acc = currentAccount()
        if (acc != null) {
            if (previousRoom != null) {
                viewModelScope.launch {
                    runCatching { repo.setRoomPresence(previousRoom, acc.userId, entering = false) }
                }
            }
            val isVipActive = ZyroCatalog.isUserVipActive(acc)
            val vipLv = ZyroCatalog.vipLevelForPoints(acc.vipPoints).coerceIn(1, 11)
            val badge = ZyroCatalog.badgeForChance(acc.chancePoints)
            _vipEntranceBanner.value = if (isVipActive && vipLv >= 2) {
                "👑 ${acc.displayName} entered!"
            } else {
                "${badge.emoji} ${acc.displayName} (${badge.name}) entered!"
            }
            viewModelScope.launch {
                runCatching { repo.setRoomPresence(room, acc.userId, entering = true) }
            }
            val uid = acc.userId
            val targetRoomId = room.id
            heartbeatJob = viewModelScope.launch {
                var ticks = 0
                while (_activeRoomId.value == targetRoomId) {
                    delay(25_000L)
                    ticks++
                    if (_activeRoomId.value == targetRoomId && uid.isNotBlank()) {
                        runCatching { repo.sendRoomHeartbeat(targetRoomId, uid) }
                        // Every 12 ticks (5 minutes) grant sitting EXP in permanent Advanced Rooms (guarded by Firestore timestamp)
                        if (ticks % 12 == 0 && room.permanent) {
                            currentAccount()?.let { liveAcc ->
                                runCatching { repo.awardRoomSittingExp(targetRoomId, liveAcc) }
                            }
                        }
                    }
                }
            }
        }
    }

    fun clearRoomChat() {
        val room = activeRoom.value
        val canClear = room != null && ZyroCatalog.isRoomModerator(room, currentUserId)
        if (!canClear) {
            emitToast("Only Room Owner, Co-Leader, or Admin can clear chat.")
            return
        }
        _chatClearedAtMs.value = System.currentTimeMillis()
        emitToast("Room chat cleared.")
    }

    fun clearVipEntranceBanner() {
        _vipEntranceBanner.value = null
    }

    fun setRechargeStoreOpen(open: Boolean) {
        _rechargeStoreOpen.value = open
    }

    fun buyRedPacketPack(itemId: String, costGold: Long) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.buyRedPacketPack(acc, itemId, costGold)
                .onSuccess {
                    val label = ZyroCatalog.backpackCatalog[itemId]?.name ?: "Red Packet Pack"
                    emitToast("Added $label to your Backpack!")
                }
                .onFailure { emitToast(it.message ?: "Red Packet purchase failed.") }
        }
    }

    fun lookupZyroId(zyroId: String) {
        viewModelScope.launch {
            _lookupBusy.value = true
            _lookupError.value = null
            _lookupProfile.value = null
            repo.lookupProfileByZyroId(zyroId)
                .onSuccess { p ->
                    if (p == null) _lookupError.value = "No ZYRO ID found matching '${zyroId.trim()}'"
                    else _lookupProfile.value = p
                }
                .onFailure { _lookupError.value = it.message ?: "Lookup failed." }
            _lookupBusy.value = false
        }
    }

    fun clearLookupProfile() {
        _lookupProfile.value = null
        _lookupError.value = null
    }

    fun buyPaidWeeklyPack(pack: PaidWeeklyPackSpec, targetZyroId: String, paymentMethod: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.purchasePaidWeeklyPack(acc, pack, targetZyroId, paymentMethod)
                .onSuccess { emitToast(it) }
                .onFailure { emitToast(it.message ?: "Weekly pack purchase failed.") }
        }
    }

    fun buyVipMonth(targetZyroId: String, paymentMethod: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.purchaseVipMonth(acc, targetZyroId, paymentMethod)
                .onSuccess { emitToast("👑 VIP Activated for 30 days! Name is now RED + +100G daily bonus!") }
                .onFailure { emitToast(it.message ?: "VIP activation failed.") }
        }
    }

    fun openBlindBox(boxIndex: Int) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.claimBlindBoxResult(acc, boxIndex)
                .onSuccess { win ->
                    _lastBlindBoxWin.value = win
                }
                .onFailure { emitToast(it.message ?: "Could not open box.") }
        }
    }

    fun sendFreeGiftFromBag(room: RoomDoc, giftId: String, recipientName: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.sendFreeGiftFromBag(acc, room, giftId, recipientName)
                .onSuccess { _activeGiftAnimation.value = it }
                .onFailure { emitToast(it.message ?: "Failed to send free gift.") }
        }
    }

    fun initiatePkBattle(room: RoomDoc, mode: String, rule: String, durationMinutes: Int, redLabel: String = "Red Team", blueLabel: String = "Blue Team") {
        val acc = currentAccount()
        val name = acc?.displayName?.ifBlank { "Host" } ?: "Host"
        viewModelScope.launch {
            repo.initiatePkBattle(room, mode, rule, durationMinutes, redLabel, blueLabel, name)
                .onSuccess { emitToast("⚔️ PK ready! Sit on PK seats & tap Start.") }
                .onFailure { emitToast(it.message ?: "Could not create PK.") }
        }
    }

    fun startPkTimer(room: RoomDoc) {
        viewModelScope.launch {
            repo.startPkTimer(room)
                .onSuccess { emitToast("⚔️ PK Battle started!") }
                .onFailure { emitToast(it.message ?: "The PK cannot start since the seat is empty") }
        }
    }

    fun castPkVote(room: RoomDoc, team: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.castPkVote(acc, room, team)
                .onSuccess { emitToast("Vote recorded for ${if (team.equals("BLUE", true)) room.pkBlueLabel else room.pkRedLabel}!") }
                .onFailure { emitToast(it.message ?: "Could not cast vote.") }
        }
    }

    fun startPkBattle(room: RoomDoc, durationMinutes: Int, redLabel: String = "Red Team", blueLabel: String = "Blue Team") {
        initiatePkBattle(room, "MULTI", "GIFTS", durationMinutes, redLabel, blueLabel)
    }

    fun endPkBattle(room: RoomDoc) {
        val name = currentAccount()?.displayName?.ifBlank { "Host" } ?: "Host"
        viewModelScope.launch {
            repo.endPkBattle(room, name)
                .onSuccess { emitToast(it) }
                .onFailure { emitToast(it.message ?: "Could not end PK.") }
        }
    }

    fun createFamily(name: String, crestEmoji: String, tagline: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.createFamily(acc, name, crestEmoji, tagline)
                .onSuccess { fam ->
                    emitToast("${fam.crestEmoji} Family '${fam.name}' created! You are the Leader.")
                }
                .onFailure { emitToast(it.message ?: "Unable to create family.") }
        }
    }

    fun joinFamily(family: FamilyDoc) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.joinFamily(acc, family)
                .onSuccess { emitToast("Joined ${family.crestEmoji} ${family.name}!") }
                .onFailure { emitToast(it.message ?: "Could not join family.") }
        }
    }

    fun completeFamilyTask(family: FamilyDoc, task: FamilyTaskSpec) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.completeFamilyTask(acc, family, task)
                .onSuccess { emitToast("+${task.familyCoinReward} Family Coins & +${task.activityReward} Activity!") }
                .onFailure { emitToast(it.message ?: "Task failed.") }
        }
    }

    fun donateToFamilyFund(family: FamilyDoc, amount: Long) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.donateToFamilyFund(acc, family, amount)
                .onSuccess { emitToast("Donated $amount Gold to ${family.name} Fund!") }
                .onFailure { emitToast(it.message ?: "Donation failed.") }
        }
    }

    fun runFamilyGacha(family: FamilyDoc) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.runFamilyGacha(acc, family)
                .onSuccess { reward -> emitToast("Gacha: $reward") }
                .onFailure { emitToast(it.message ?: "Gacha unavailable.") }
        }
    }

    fun updateFamilyIdentity(
        family: FamilyDoc,
        newName: String? = null,
        newTag: String? = null,
        newCrest: String? = null,
        cost: Long
    ) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.updateFamilyIdentity(acc, family, newName, newTag, newCrest, cost)
                .onSuccess { emitToast("Family updated (-$cost Gold)") }
                .onFailure { emitToast(it.message ?: "Update failed.") }
        }
    }

    fun buyShopItem(item: ShopItemDoc) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.buyShopItem(acc, item)
                .onSuccess { emitToast("Owned ${item.emoji} ${item.name}!") }
                .onFailure { emitToast(it.message ?: "Purchase failed.") }
        }
    }

    fun equipShopItem(item: ShopItemDoc) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.equipShopItem(acc, item)
                .onSuccess { emitToast("Equipped ${item.emoji} ${item.name}") }
                .onFailure { emitToast(it.message ?: "Equip failed.") }
        }
    }

    fun purchaseCatalogShopItem(
        item: ShopCatalogEntry,
        duration: String,
        effectivePrice: Long,
        recipientUid: String?,
        recipientName: String?,
        onPurchased: (ShopCatalogEntry, String) -> Unit = { _, _ -> }
    ) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.purchaseCatalogShopItem(acc, item, duration, effectivePrice, recipientUid, recipientName)
                .onSuccess { msg ->
                    onPurchased(item, duration)
                    emitToast(msg)
                }
                .onFailure { emitToast(it.message ?: "Purchase failed.") }
        }
    }

    fun equipCatalogShopItem(item: ShopCatalogEntry) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.equipCatalogShopItem(acc, item)
                .onSuccess { emitToast("Equipped ${item.name}!") }
                .onFailure { emitToast(it.message ?: "Equip failed.") }
        }
    }

    fun equipFrameById(frameId: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.equipFrameById(acc, frameId, isVerifiedOwner)
                .onSuccess {
                    val label = if (com.example.data.ZyroDomainRules.isPermanentOwnerFrame(frameId))
                        com.example.data.ZyroDomainRules.ZYRO_OWNER_FRAME_NAME
                    else com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == frameId }?.name ?: "Frame"
                    emitToast("Equipped $label!")
                }
                .onFailure { emitToast(it.message ?: "Could not equip frame.") }
        }
    }

    fun unequipFrame() {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.unequipFrame(acc)
                .onSuccess { emitToast("Frame removed.") }
                .onFailure { emitToast(it.message ?: "Failed to remove frame.") }
        }
    }

    fun clearExpiredEquippedFrame(frameId: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.clearExpiredEquippedFrame(acc, frameId)
        }
    }

    fun unequipBubble() {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.unequipBubble(acc)
                .onSuccess { emitToast("Chat bubble removed.") }
                .onFailure { emitToast(it.message ?: "Failed to remove chat bubble.") }
        }
    }

    fun unequipEntrance() {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.unequipEntrance(acc)
                .onSuccess { emitToast("Entry effect removed.") }
                .onFailure { emitToast(it.message ?: "Failed to remove entry effect.") }
        }
    }

    fun unequipSeat() {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.unequipSeat(acc)
                .onSuccess { emitToast("Seat effect removed.") }
                .onFailure { emitToast(it.message ?: "Failed to remove seat effect.") }
        }
    }

    fun updateCoinPackRates(rates: List<String>) {
        viewModelScope.launch {
            repo.updateCoinPackRates(rates)
                .onSuccess { emitToast("Coin pack prices updated live!") }
                .onFailure { emitToast(it.message ?: "Failed to update coin rates.") }
        }
    }

    fun launchRedPacket(room: RoomDoc, amount: Long, packetCount: Int, timerSeconds: Int = 60) {
        val acc = currentAccount() ?: return
        val isGlobal = ZyroCatalog.isGlobalRedPacket(amount)
        viewModelScope.launch {
            repo.launchRedPacket(acc, room, amount, packetCount, timerSeconds)
                .onSuccess {
                    emitToast(
                        if (isGlobal) "🧧 %,d G Global Red Packet! Rain in %ds!".format(amount, timerSeconds)
                        else "🧧 %,d G Red Packet Rain started!".format(amount)
                    )
                }
                .onFailure { emitToast(it.message ?: "Red Packet failed.") }
        }
    }

    fun minimizeRoom() {
        if (_activeRoomId.value != null) _roomMinimized.value = true
    }

    fun restoreRoom() {
        if (_activeRoomId.value != null) _roomMinimized.value = false
    }

    fun exitRoomExplicitly() {
        heartbeatJob?.cancel()
        heartbeatJob = null
        val room = activeRoom.value
        _activeRoomId.value = null
        _roomMinimized.value = false
        _roomJoinedAtMs.value = 0L
        _chatClearedAtMs.value = 0L
        _seatEmojiMap.value = emptyMap()
        _activeGiftAnimation.value = null
        _activeEmojiBurst.value = null
        _vipEntranceBanner.value = null
        if (room != null) {
            val exitingUid = currentUserId
            viewModelScope.launch {
                if (!room.permanent && room.ownerUid == exitingUid) {
                    // Normal / Temporary Room: completely delete room so it disappears & auto-exits everyone inside
                    runCatching { repo.deleteTemporaryRoom(room.id) }
                    emitToast("Temporary room closed and removed.")
                } else if (exitingUid.isNotBlank()) {
                    // Permanent Advanced Room OR guest leaving: keep Advanced Room alive forever!
                    runCatching { repo.setRoomPresence(room, exitingUid, entering = false) }
                    if (room.permanent && room.ownerUid == exitingUid) {
                        emitToast("Left Advanced Room (saved permanently).")
                    }
                }
            }
        }
    }

    fun joinRedPacketEvent(room: RoomDoc, packetId: String) {
        if (packetId.isBlank()) return
        viewModelScope.launch {
            repo.joinRedPacketEvent(room.id, packetId)
                .onSuccess { emitToast("You joined the Red Packet! Get ready to blast when it rains!") }
                .onFailure { emitToast("Could not join right now. You can still tap when rain starts.") }
        }
    }

    fun recordRedPacketTapper(roomId: String, packetId: String) {
        if (roomId.isBlank() || packetId.isBlank()) return
        viewModelScope.launch {
            runCatching { repo.recordRedPacketTapper(roomId, packetId) }
        }
    }

    fun finalizeExpiredRedPacketEvent(roomId: String, packetId: String) {
        if (roomId.isBlank() || packetId.isBlank()) return
        viewModelScope.launch {
            runCatching { repo.finalizeExpiredRedPacketEvent(roomId, packetId) }
        }
    }

    fun claimRedPacketRainShare(room: RoomDoc, tappedCount: Int, packetId: String = "") {
        val acc = currentAccount() ?: return
        if (redPacketClaimInFlight) return
        redPacketClaimInFlight = true
        viewModelScope.launch {
            try {
                repo.claimRedPacketRainShare(acc, room, tappedCount, packetId)
                    .onSuccess { earned ->
                        if (earned > 0L) emitToast("🧧 You looted +%,d Gold from the Red Packet rain!".format(earned))
                        else emitToast("All Red Packets were already looted!")
                    }
                    .onFailure { err ->
                        when (err.message) {
                            "ALREADY_CLAIMED" -> emitToast("You already claimed your reward from this Red Packet.")
                            "EVENT_EXPIRED" -> emitToast("This Red Packet event has expired.")
                            else -> emitToast(err.message ?: "Could not claim Red Packet share.")
                        }
                    }
            } finally {
                redPacketClaimInFlight = false
            }
        }
    }

    fun instantClaimRedPacket(
        room: RoomDoc,
        packetId: String = "",
        onResult: (Result<Long>) -> Unit = {}
    ) {
        val acc = currentAccount() ?: run {
            onResult(Result.failure(IllegalStateException("Account not loaded.")))
            return
        }
        if (redPacketClaimInFlight) return
        redPacketClaimInFlight = true
        viewModelScope.launch {
            try {
                val res = repo.instantClaimRedPacket(acc, room, packetId)
                res.onSuccess { earned ->
                    emitToast("🧧 Burst! +%,d Gold credited to your balance!".format(earned))
                }.onFailure { err ->
                    when (err.message) {
                        "ALREADY_CLAIMED" -> emitToast("You already claimed this Red Packet!")
                        "EVENT_EXPIRED" -> emitToast("This Red Packet has expired.")
                        "EMPTY" -> emitToast("All shares of this Red Packet were already claimed.")
                        else -> emitToast(err.message ?: "Could not claim Red Packet.")
                    }
                }
                onResult(res)
            } finally {
                redPacketClaimInFlight = false
            }
        }
    }

    fun loadGuardsForUser(targetUid: String) {
        _viewedGuardTargetUid.value = targetUid
    }

    fun protectUser(targetUid: String, targetName: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.protectUser(acc, targetUid, targetName)
                .onSuccess { emitToast("🛡️ You protected $targetName (+30 Guard Charm)!") }
                .onFailure { emitToast(it.message ?: "Protect failed.") }
        }
    }

    fun toggleFollowRoom(roomId: String) {
        val set = _followedRoomIds.value.toMutableSet()
        if (set.contains(roomId)) {
            set.remove(roomId)
            emitToast("Unfollowed room")
        } else {
            set.add(roomId)
            emitToast("Following room")
        }
        _followedRoomIds.value = set
    }

    fun createRoom(title: String, announcement: String, category: String, permanent: Boolean) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.createRoom(acc, title, announcement, category, permanent)
                .onSuccess { room ->
                    joinRoom(room)
                    emitToast(
                        if (permanent) "Permanent Advanced Room created (Lv.1)"
                        else "Temporary Room opened"
                    )
                }
                .onFailure { emitToast(it.message ?: "Room creation failed.") }
        }
    }

    fun updateRoomSettings(
        roomId: String,
        title: String,
        announcement: String,
        partnerSeatEnabled: Boolean,
        guestSeatsEnabled: Boolean,
        highQualityAudio: Boolean,
        chatRestricted: Boolean,
        redPacketsDisabled: Boolean,
        bgStyle: String,
        roomDpEmoji: String = "🎙️",
        roomDpUri: String = "",
        currentRoomLevel: Int = 10
    ) {
        val currentRoom = activeRoom.value?.takeIf { it.id == roomId }
        val prevPartner = currentRoom?.partnerSeatEnabled ?: partnerSeatEnabled
        val prevGuest = currentRoom?.guestSeatsEnabled ?: guestSeatsEnabled
        val actor = currentAccount()?.displayName?.ifBlank { "Owner" } ?: "Owner"
        viewModelScope.launch {
            repo.updateRoomSettings(
                roomId = roomId,
                title = title,
                announcement = announcement,
                partnerSeatEnabled = partnerSeatEnabled,
                guestSeatsEnabled = guestSeatsEnabled,
                highQualityAudio = highQualityAudio,
                chatRestricted = chatRestricted,
                redPacketsDisabled = redPacketsDisabled,
                bgStyle = bgStyle,
                roomDpEmoji = roomDpEmoji,
                roomDpUri = roomDpUri,
                currentRoomLevel = currentRoomLevel,
                prevPartnerSeat = prevPartner,
                prevGuestSeats = prevGuest,
                actorName = actor
            )
                .onSuccess { emitToast("Room settings updated") }
                .onFailure { emitToast(it.message ?: "Could not update room.") }
        }
    }

    fun setRoomPassword(roomId: String, enabled: Boolean, pin: String) {
        val actor = currentAccount()?.displayName?.ifBlank { "Host" } ?: "Host"
        viewModelScope.launch {
            repo.setRoomPassword(roomId, enabled, pin, actor)
                .onSuccess { emitToast(if (enabled) "Room password enabled" else "Room password canceled") }
                .onFailure { emitToast(it.message ?: "Could not update password.") }
        }
    }

    fun toggleRoomFollowJoin(room: RoomDoc) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.toggleRoomFollowJoin(acc, room)
                .onSuccess { joined -> emitToast(if (joined) "Followed & Joined ${room.title}! Member Lv.1 unlocked." else "Unfollowed room") }
                .onFailure { emitToast(it.message ?: "Follow action failed.") }
        }
    }

    fun kickOrBlockMember(room: RoomDoc, targetId: String, targetName: String, permanentBlock: Boolean) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.kickOrBlockRoomMember(room, targetId, targetName, permanentBlock, acc.displayName)
                .onSuccess {
                    emitToast(if (permanentBlock) "$targetName permanently blocked from room" else "$targetName kicked for 10 min")
                }
                .onFailure { emitToast(it.message ?: "Moderation action failed.") }
        }
    }

    fun unblockRoomMember(room: RoomDoc, targetId: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.unblockRoomMember(room, targetId, acc.displayName)
                .onSuccess { emitToast("Removed $targetId from room block list") }
                .onFailure { emitToast(it.message ?: "Unblock failed.") }
        }
    }

    fun toggleSeatLock(room: RoomDoc, seatIndex: Int) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.toggleSeatLock(room, seatIndex, acc.displayName)
                .onSuccess { locked -> emitToast(if (locked) "Seat #$seatIndex locked 🔒" else "Seat #$seatIndex unlocked 🔓") }
                .onFailure { emitToast(it.message ?: "Seat lock failed.") }
        }
    }

    fun toggleSeatMute(room: RoomDoc, seatIndex: Int) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.toggleSeatMute(room, seatIndex, acc.displayName)
                .onSuccess { muted -> emitToast(if (muted) "Seat #$seatIndex muted 🔇" else "Seat #$seatIndex unmuted 🎙️") }
                .onFailure { emitToast(it.message ?: "Seat mute failed.") }
        }
    }

    fun sitOnSeat(room: RoomDoc, seatIndex: Int) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.sitOnSeat(acc, room, seatIndex)
                .onSuccess { emitToast("Took Seat #$seatIndex") }
                .onFailure { emitToast(it.message ?: "Cannot take seat.") }
        }
    }

    fun removeFromSeat(room: RoomDoc, seatIndex: Int, reason: String = "left seat") {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.removeFromSeat(room, seatIndex, acc.displayName, reason)
                .onSuccess { emitToast("Seat #$seatIndex cleared") }
                .onFailure { emitToast(it.message ?: "Could not clear seat.") }
        }
    }

    fun batchSeatControl(room: RoomDoc, action: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.batchSeatControl(room, action, acc.displayName)
                .onSuccess { emitToast("Seat control applied: $action") }
                .onFailure { emitToast(it.message ?: "Batch seat action failed.") }
        }
    }

    fun toggleRoomAdmin(room: RoomDoc, targetUid: String, targetName: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.toggleRoomAdmin(room, targetUid, targetName, acc.displayName)
                .onSuccess { promoted ->
                    emitToast(if (promoted) "👑 $targetName promoted to Room Admin!" else "Removed $targetName from Room Admins")
                }
                .onFailure { emitToast(it.message ?: "Admin update failed.") }
        }
    }

    fun toggleRoomCoLeader(room: RoomDoc, targetUid: String, targetName: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.toggleRoomCoLeader(room, targetUid, targetName, acc.displayName)
                .onSuccess { promoted ->
                    emitToast(if (promoted) "⭐ $targetName promoted to Co-Leader!" else "Removed $targetName from Co-Leaders")
                }
                .onFailure { emitToast(it.message ?: "Co-Leader update failed.") }
        }
    }

    fun activateDoublePointsCard(room: RoomDoc) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.activateDoublePointsCard(acc, room)
                .onSuccess { emitToast("⚡ 2× Room Points Redeem Card active for 1 hour!") }
                .onFailure { emitToast(it.message ?: "Redeem card failed.") }
        }
    }

    fun useBackpackRedPacket(room: RoomDoc, itemId: String, timerSeconds: Int = 60) {
        val acc = currentAccount() ?: return
        val amount = ZyroCatalog.backpackCatalog[itemId]?.valueLong ?: 600L
        val isGlobal = ZyroCatalog.isGlobalRedPacket(amount)
        viewModelScope.launch {
            repo.useBackpackRedPacket(acc, room, itemId, timerSeconds)
                .onSuccess {
                    emitToast(
                        if (isGlobal) "🧧 %,d G Global Red Packet from Backpack! Rain in %ds!".format(amount, timerSeconds)
                        else "🧧 %,d G Red Packet Rain started from Backpack!".format(amount)
                    )
                }
                .onFailure { emitToast(it.message ?: "Failed to drop Red Packet.") }
        }
    }

    fun useBackpackFreeGift(room: RoomDoc, recipientName: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.useBackpackFreeGift(acc, room, recipientName)
                .onSuccess { event -> _activeGiftAnimation.value = event }
                .onFailure { emitToast(it.message ?: "Failed to send free gift.") }
        }
    }

    fun toggleMusic(room: RoomDoc, play: Boolean, trackTitle: String = room.musicTitle, streamUrl: String = room.musicStreamUrl) {
        viewModelScope.launch {
            repo.updateRoomMediaState(room.id, musicPlaying = play, musicTitle = trackTitle, musicStreamUrl = streamUrl)
                .onSuccess {
                    val notice = if (play) "Owner enabled music" else "Owner disabled music"
                    repo.sendRoomMessage(room.id, "system", notice, "SYSTEM")
                }
                .onFailure { emitToast(it.message ?: "Music update failed.") }
        }
    }

    fun selectRoomGame(room: RoomDoc, game: String, mode: String) {
        viewModelScope.launch {
            repo.updateRoomMediaState(room.id, selectedGame = game, gameMode = mode)
                .onSuccess { emitRoomToast("Loaded $game ($mode)") }
                .onFailure { emitRoomToast(it.message ?: "Game switch failed.") }
        }
    }

    fun switchRoomCategory(room: RoomDoc, newCategory: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.switchRoomCategory(room.id, newCategory, acc.displayName)
                .onSuccess { emitRoomToast("Switched room mode to $newCategory") }
                .onFailure { emitRoomToast(it.message ?: "Mode switch failed.") }
        }
    }

    fun sendRoomChat(roomId: String, text: String, kind: String = "CHAT") {
        val acc = currentAccount() ?: return
        val resolvedSeat = activeRoom.value?.let { r ->
            if (r.ownerUid == currentUserId) 0
            else ZyroCatalog.parseSeatOccupants(r.seatOccupantEntries).entries
                .firstOrNull { it.value.uid == currentUserId }?.key ?: -1
        } ?: -1
        viewModelScope.launch {
            if (kind == "EMOJI") {
                val evId = "${currentUserId}_${System.currentTimeMillis()}"
                val matchedDef = ZyroLiveEmojis.byId(text.trim()) ?: ZyroLiveEmojis.byEmojiChar(text.trim())
                val burst = if (matchedDef != null) {
                    LiveEmojiBurst(
                        eventId = evId,
                        senderUid = currentUserId,
                        seatIndex = resolvedSeat,
                        emojiDef = matchedDef,
                        createdAtMs = System.currentTimeMillis()
                    )
                } else {
                    ZyroLiveEmojis.makeRawBurst(
                        eventId = evId,
                        rawEmoji = text.trim(),
                        senderUid = currentUserId,
                        seatIndex = resolvedSeat
                    )
                }
                val meta = if (matchedDef != null) {
                    ZyroLiveEmojis.encodeMeta(evId, matchedDef, resolvedSeat, currentUserId)
                } else {
                    ZyroLiveEmojis.encodeRawEmojiMeta(evId, text.trim(), resolvedSeat, currentUserId)
                }
                seenEmojiEventIds.add(evId)
                // Always attach ONLY to sender's own UID — never to the room host!
                _seatEmojiMap.value = _seatEmojiMap.value + (currentUserId to burst)
                launch {
                    delay(ZyroLiveEmojis.LIVE_DURATION_MS + 250L)
                    if (_seatEmojiMap.value[currentUserId]?.eventId == evId) {
                        _seatEmojiMap.value = _seatEmojiMap.value - currentUserId
                    }
                }
                repo.sendRoomMessage(
                    roomId = roomId,
                    senderName = acc.displayName,
                    text = if (matchedDef != null) "${matchedDef.emoji} ${matchedDef.label}" else text,
                    kind = "EMOJI",
                    eventMeta = meta
                ).onFailure { emitToast(it.message ?: "Emoji failed.") }
            } else {
                repo.sendRoomMessage(roomId, acc.displayName, text, kind)
                    .onSuccess {
                        val wordCount = text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
                        val room = activeRoom.value
                        if (kind == "TEXT" && wordCount > 5 && room != null && room.permanent) {
                            launch { repo.recordMemberGroupProgress(roomId, acc, addChatMessages = 1L) }
                        }
                    }
                    .onFailure { emitToast(it.message ?: "Message failed.") }
            }
        }
    }

    fun sendLiveEmoji(roomId: String, emojiDef: ZyroLiveEmojiDef, seatIndex: Int = -1) {
        val acc = currentAccount() ?: return
        val resolvedSeat = if (seatIndex >= 0) seatIndex else {
            activeRoom.value?.let { r ->
                if (r.ownerUid == currentUserId) 0
                else ZyroCatalog.parseSeatOccupants(r.seatOccupantEntries).entries
                    .firstOrNull { it.value.uid == currentUserId }?.key ?: -1
            } ?: -1
        }
        val evId = "${currentUserId}_${System.currentTimeMillis()}"
        val burst = LiveEmojiBurst(
            eventId = evId,
            senderUid = currentUserId,
            seatIndex = resolvedSeat,
            emojiDef = emojiDef,
            createdAtMs = System.currentTimeMillis()
        )
        // Optimistic immediate overlay strictly for sender without replacing avatar DP
        seenEmojiEventIds.add(evId)
        _seatEmojiMap.value = _seatEmojiMap.value + (currentUserId to burst)
        viewModelScope.launch {
            launch {
                delay(ZyroLiveEmojis.LIVE_DURATION_MS + 250L)
                if (_seatEmojiMap.value[currentUserId]?.eventId == evId) {
                    _seatEmojiMap.value = _seatEmojiMap.value - currentUserId
                }
            }
            val meta = ZyroLiveEmojis.encodeMeta(evId, emojiDef, resolvedSeat, currentUserId)
            repo.sendRoomMessage(
                roomId = roomId,
                senderName = acc.displayName,
                text = "${emojiDef.emoji} ${emojiDef.label}",
                kind = "EMOJI",
                eventMeta = meta
            ).onFailure { emitToast(it.message ?: "Emoji failed.") }
        }
    }

    fun clearEmojiBurst() {
        _activeEmojiBurst.value = null
    }

    fun sendGift(
        room: RoomDoc,
        gift: GiftCatalogItem,
        recipientName: String,
        comboCount: Int = 1,
        pkTeam: String? = null,
        isComboStep: Boolean = false,
        explicitRecipientUid: String = "",
        onResult: ((Boolean, String?) -> Unit)? = null
    ) {
        val acc = currentAccount() ?: run {
            onResult?.invoke(false, "Account not loaded.")
            return
        }
        val safeCombo = comboCount.coerceIn(1, 99)
        val isAllSeats = recipientName.equals("ALL_SEATS", ignoreCase = true)
        val seatOccupants = ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)
        val targetCount = if (isAllSeats) {
            val names = mutableSetOf<String>()
            if (room.ownerUid.isNotBlank() && room.ownerName.isNotBlank()) names.add(room.ownerUid)
            seatOccupants.values.forEach { occ -> names.add(occ.uid.ifBlank { occ.name }) }
            names.size.coerceAtLeast(1)
        } else 1
        val totalCost = gift.coinCost * safeCombo * targetCount.toLong()
        if (acc.goldCoins < totalCost) {
            val msg = "Insufficient Coins! Need $totalCost G (Balance: ${acc.goldCoins} G)"
            emitRoomToast(msg)
            onResult?.invoke(false, msg)
            return
        }

        val cfg = appConfig.value
        val mult = cfg.giftPointMultiplier.coerceAtLeast(1L)
        val level = CinematicGiftEngine.resolveLevel(gift, cfg)
        val duration = CinematicGiftEngine.resolveDurationMs(gift, cfg)
        val eventId = "${currentUserId}_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(8)}"
        val displayRecipient = if (isAllSeats) "All Seats ($targetCount)" else recipientName.ifBlank { room.ownerName.ifBlank { "Owner" } }
        val charmPreview = (totalCost / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L)
        val previewMaxReturn = if (totalCost > 1L) (totalCost * cfg.maxGiftReturnPct.coerceIn(10L, 95L) / 100L).coerceAtMost(totalCost - 1L) else 0L
        val previewReturnGold = if (totalCost >= 100L && previewMaxReturn >= 1L) (totalCost * 10L / 100L).coerceIn(1L, previewMaxReturn) else 0L
        val resolvedRecipUid = when {
            isAllSeats -> ""
            explicitRecipientUid.isNotBlank() -> explicitRecipientUid
            recipientName.equals(room.ownerName, ignoreCase = true) || recipientName.equals("Host", ignoreCase = true) -> room.ownerUid
            recipientName.equals(acc.displayName, ignoreCase = true) -> currentUserId
            else -> seatOccupants.values.firstOrNull {
                it.name.trim().equals(recipientName.trim(), ignoreCase = true)
            }?.uid.orEmpty()
        }
        val resolvedRecipDp = (publicProfilesState.value as? UiState.Success)?.data.orEmpty()
            .firstOrNull {
                (resolvedRecipUid.isNotBlank() && it.userId == resolvedRecipUid) ||
                    it.displayName.equals(displayRecipient, ignoreCase = true)
            }?.customDpUri.orEmpty().ifBlank {
                if (room.ownerName.equals(displayRecipient, ignoreCase = true)) room.ownerDpUri
                else seatOccupants.values.firstOrNull { it.name.equals(displayRecipient, ignoreCase = true) }?.customDpUri.orEmpty()
            }

        // 1) IMMEDIATELY show optimistic balance debit, animation, Charm & estimated Gold return — never wait for network.
        seenGiftEventIds.add(eventId)
        _pendingGiftDebits.value = _pendingGiftDebits.value + (eventId to totalCost)
        val optimisticEvent = GiftAnimationEvent(
            id = System.currentTimeMillis(),
            eventId = eventId,
            senderName = acc.displayName,
            senderDpUri = acc.customDpUri,
            senderAvatar = acc.avatarEmoji,
            recipientName = displayRecipient,
            recipientUid = resolvedRecipUid,
            recipientDpUri = resolvedRecipDp,
            gift = gift,
            comboCount = safeCombo,
            rebateCoins = previewReturnGold,
            roomPointsAdded = 0L,
            charmAdded = charmPreview,
            isLuckyJackpot = false,
            isGlobalBroadcast = gift.coinCost >= ZyroDomainRules.GLOBAL_GIFT_BANNER_THRESHOLD,
            animationLevel = level.coerceIn(1, 4),
            durationMs = maxOf(duration, ZyroDomainRules.giftDurationMsFor(gift.id, gift.coinCost)).coerceIn(1500L, 12000L),
            isComboStep = isComboStep
        )
        enqueueOrExtendGiftAnimation(optimisticEvent)

        val comboLabel = if (safeCombo > 1) "${safeCombo}x " else ""
        val previewReturnLabel = if (previewReturnGold > 0L) " · est. +$previewReturnGold G return" else ""
        val optimisticMsg = RoomMessage(
            id = "opt_$eventId",
            senderUid = currentUserId,
            senderName = acc.displayName,
            text = "sent $comboLabel${gift.emoji} ${gift.name} to $displayRecipient (+$charmPreview Charm)$previewReturnLabel",
            kind = "GIFT",
            eventMeta = "$eventId|${gift.id}|$safeCombo|${level.coerceIn(1, 4)}|${displayRecipient.replace("|", " ").take(24)}|$duration|0|$previewReturnGold|$charmPreview",
            createdAt = null
        )
        _optimisticRoomMessages.value = _optimisticRoomMessages.value + (
            room.id to (_optimisticRoomMessages.value[room.id].orEmpty() + optimisticMsg).takeLast(30)
        )
        // Notify caller immediately so combo timer & rapid repeated taps never stall.
        onResult?.invoke(true, null)

        // 2) Persist atomically & sequentially per user to avoid FAILED_PRECONDITION conflicts on rapid taps.
        viewModelScope.launch {
            val sendResult = giftSendMutex.withLock {
                repo.sendGiftInRoom(
                    account = acc,
                    room = room,
                    gift = gift,
                    recipientName = recipientName,
                    comboCount = safeCombo,
                    pointMultiplier = mult,
                    pkTeam = pkTeam,
                    animationLevel = level,
                    durationMs = duration,
                    explicitRecipientUid = resolvedRecipUid,
                    preAssignedEventId = eventId
                )
            }
            sendResult
                .onSuccess { realEvent ->
                    val realCharm = realEvent.charmAdded
                    val realReturn = realEvent.rebateCoins
                    val realReturnLabel = if (realReturn > 0L) " · +$realReturn G return" else ""
                    val updatedMsg = optimisticMsg.copy(
                        text = "sent $comboLabel${gift.emoji} ${gift.name} to $displayRecipient (+$realCharm Charm)$realReturnLabel",
                        eventMeta = "$eventId|${gift.id}|$safeCombo|${level.coerceIn(1, 4)}|${displayRecipient.replace("|", " ").take(24)}|$duration|${if (realEvent.isLuckyJackpot) "1" else "0"}|$realReturn|$realCharm"
                    )
                    _optimisticRoomMessages.value = _optimisticRoomMessages.value + (
                        room.id to _optimisticRoomMessages.value[room.id].orEmpty().map {
                            if (it.id == "opt_$eventId") updatedMsg else it
                        }
                    )
                    if (realReturn != previewReturnGold || realCharm != charmPreview) {
                        val confirmMsg = buildString {
                            append("Gift confirmed: +$realCharm Charm")
                            if (realReturn > 0L) append(" · +$realReturn G return")
                        }
                        emitRoomToast(confirmMsg)
                    }
                    if (room.permanent && totalCost > 0L) {
                        launch { repo.recordMemberGroupProgress(room.id, acc, addGiftGold = totalCost) }
                    }
                    // Remove pending debit after Firestore transaction commits and snapshot syncs.
                    delay(450L)
                    _pendingGiftDebits.value = _pendingGiftDebits.value - eventId
                    delay(2000L)
                    val remaining = _optimisticRoomMessages.value[room.id].orEmpty().filterNot { it.id == "opt_$eventId" }
                    _optimisticRoomMessages.value = if (remaining.isEmpty()) {
                        _optimisticRoomMessages.value - room.id
                    } else {
                        _optimisticRoomMessages.value + (room.id to remaining)
                    }
                }
                .onFailure { err ->
                    // Roll back optimistic gold deduction & chat line immediately on server error.
                    _pendingGiftDebits.value = _pendingGiftDebits.value - eventId
                    val remaining = _optimisticRoomMessages.value[room.id].orEmpty().filterNot { it.id == "opt_$eventId" }
                    _optimisticRoomMessages.value = if (remaining.isEmpty()) {
                        _optimisticRoomMessages.value - room.id
                    } else {
                        _optimisticRoomMessages.value + (room.id to remaining)
                    }
                    val raw = err.message.orEmpty()
                    val msg = if (raw.contains("FAILED_PRECONDITION", ignoreCase = true) || raw.contains("stored version", ignoreCase = true)) {
                        "Busy sending rapid gifts — please try again in a moment. Balance restored."
                    } else {
                        raw.ifBlank { "Gift failed — balance restored." }
                    }
                    emitRoomToast(msg)
                }
        }
    }

    fun previewGiftAnimation(gift: GiftCatalogItem, overrideLevel: Int? = null) {
        val acc = currentAccount()
        val cfg = appConfig.value
        val level = (overrideLevel ?: CinematicGiftEngine.resolveLevel(gift, cfg)).coerceIn(1, 4)
        enqueueOrExtendGiftAnimation(
            GiftAnimationEvent(
                id = System.currentTimeMillis(),
                eventId = "preview_${System.currentTimeMillis()}",
                senderName = acc?.displayName?.ifBlank { "Owner" } ?: "Owner",
                senderDpUri = acc?.customDpUri.orEmpty(),
                senderAvatar = acc?.avatarEmoji ?: "👑",
                recipientName = "ZYRO Stage",
                gift = gift,
                comboCount = 1,
                rebateCoins = 0L,
                roomPointsAdded = 0L,
                charmAdded = (gift.coinCost / 5L).coerceAtLeast(1L),
                animationLevel = level,
                durationMs = CinematicGiftEngine.resolveDurationMs(gift, cfg)
            )
        )
    }

    fun clearGiftAnimation() {
        val next = giftPlaybackQueue.dequeueNext()
        if (next != null) {
            lastGiftStartedAtMs = System.currentTimeMillis()
            lastGiftSenderName = next.senderName
            lastGiftId = next.gift.id
        }
        _activeGiftAnimation.value = next
    }

    fun logRoomModeration(roomId: String, action: String, detail: String) {
        viewModelScope.launch {
            repo.addRoomAuditLog(roomId, currentUserId, action, detail)
            emitToast("$action logged in room audit")
        }
    }

    // --- Messages ---

    fun openConversation(convId: String?) {
        _activeConvId.value = convId
    }

    suspend fun fetchLatestMessageForAlert(convId: String): ConversationMessage? {
        val uid = currentUserId
        if (uid.isBlank() || convId.isBlank()) return null
        return repo.fetchLatestConversationMessage(convId, uid)
    }

    fun startConversation(title: String, kind: String, extraUid: String? = null) {
        viewModelScope.launch {
            repo.createConversation(title, kind, extraUid)
                .onSuccess { _activeConvId.value = it.id }
                .onFailure { emitToast(it.message ?: "Could not open chat.") }
        }
    }

    fun addFriendAndGreet(targetUid: String, targetName: String, note: String = "") {
        val acc = currentAccount() ?: return
        if (targetUid.isBlank() || targetUid == acc.userId) {
            emitToast("You cannot add yourself.")
            return
        }
        viewModelScope.launch {
            repo.createConversation(targetName, "DIRECT", targetUid)
                .onSuccess { conv ->
                    _activeConvId.value = conv.id
                    if (!conv.recipientReplied && conv.initiatorUid == acc.userId && conv.firstContactCount == 0L) {
                        val greet = note.trim().ifBlank {
                            "Hi! I added you on ZYRO, how are you doing? Add me back to chat freely!"
                        }
                        repo.sendConversationMessage(conv, acc.displayName, greet, "TEXT")
                            .onSuccess { emitToast("Added $targetName & sent greeting (1/3 until Add Back).") }
                            .onFailure { emitToast(it.message ?: "Could not send greeting.") }
                    } else if (conv.recipientReplied) {
                        emitToast("You are already mutual friends with $targetName!")
                    } else {
                        emitToast("Chat opened with $targetName.")
                    }
                }
                .onFailure { emitToast(it.message ?: "Could not add friend.") }
        }
    }

    fun sendConvMessage(conv: ConversationDoc, text: String, mediaType: String = "TEXT") {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.sendConversationMessage(conv, acc.displayName, text, mediaType)
                .onFailure { emitToast(it.message ?: "Could not send message.") }
        }
    }

    fun sendDirectGift(
        conv: ConversationDoc,
        targetUid: String,
        targetName: String,
        giftId: String,
        giftName: String,
        coinCost: Long,
        qty: Int,
        anonymous: Boolean
    ) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.sendDirectGift(acc, conv, targetUid, targetName, giftId, giftName, coinCost, qty, anonymous)
                .onSuccess { (charm, returnGold) ->
                    val retText = if (returnGold > 0L) " · +$returnGold Return" else ""
                    emitToast("🎁 Sent $giftName ×$qty (+$charm Charm$retText)")
                }
                .onFailure { emitToast(it.message ?: "Could not send gift.") }
        }
    }

    fun acceptChatRequest(conv: ConversationDoc) {
        viewModelScope.launch {
            repo.acceptChatRequest(conv)
                .onSuccess { emitToast("Added back! Full unlimited chat unlocked.") }
                .onFailure { emitToast(it.message ?: "Could not accept chat request.") }
        }
    }

    fun updateConversationFlags(conv: ConversationDoc, block: Boolean, mute: Boolean) {
        viewModelScope.launch {
            repo.toggleConversationFlag(conv, block, mute)
                .onSuccess { emitToast("Chat settings updated") }
                .onFailure { emitToast(it.message ?: "Action failed.") }
        }
    }

    fun deleteConversation(convId: String) {
        viewModelScope.launch {
            repo.deleteConversation(convId)
                .onSuccess {
                    if (_activeConvId.value == convId) _activeConvId.value = null
                    emitToast("Chat deleted")
                }
                .onFailure { emitToast(it.message ?: "Delete failed.") }
        }
    }

    // --- Movements ---

    fun publishMovement(caption: String, tag: String, visibility: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.postMovement(acc, caption, tag, visibility)
                .onSuccess { emitToast("Movement published") }
                .onFailure { emitToast(it.message ?: "Could not post movement.") }
        }
    }

    fun likeMovement(post: MovementPost) {
        viewModelScope.launch {
            repo.likeMovement(post).onFailure { emitToast(it.message ?: "Like failed.") }
        }
    }

    // --- Owner / Admin ---

    fun createEvent(
        title: String,
        theme: String,
        description: String,
        rulesText: String,
        milestoneTarget: Long,
        rewardSummary: String,
        startLabel: String,
        endLabel: String
    ) {
        viewModelScope.launch {
            repo.createEvent(title, theme, description, rulesText, milestoneTarget, rewardSummary, startLabel, endLabel)
                .onSuccess { emitToast("Event published!") }
                .onFailure { emitToast(it.message ?: "Failed to publish event.") }
        }
    }

    fun updateEventStatus(eventId: String, status: String) {
        viewModelScope.launch {
            repo.updateEventStatus(eventId, status)
                .onSuccess { emitToast("Event set to $status") }
                .onFailure { emitToast(it.message ?: "Status update failed.") }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            repo.deleteEvent(eventId)
                .onSuccess { emitToast("Event removed") }
                .onFailure { emitToast(it.message ?: "Remove failed.") }
        }
    }

    fun grantCoins(targetZyroId: String, amount: Long, reason: String) {
        adjustCoins(targetZyroId, amount, reason)
    }

    fun adjustCoins(targetZyroId: String, deltaAmount: Long, reason: String) {
        viewModelScope.launch {
            repo.ownerAdjustCoins(targetZyroId, deltaAmount, reason, isAdminAction = false)
                .onSuccess { newBal ->
                    val sign = if (deltaAmount >= 0) "+$deltaAmount" else "$deltaAmount"
                    emitToast("Adjusted $targetZyroId by $sign Gold (Balance: $newBal G)")
                }
                .onFailure { emitToast(it.message ?: "Coin adjustment failed.") }
        }
    }

    fun adminAdjustCoins(targetZyroId: String, deltaAmount: Long, reason: String) {
        viewModelScope.launch {
            repo.ownerAdjustCoins(targetZyroId, deltaAmount, reason, isAdminAction = true)
                .onSuccess { newBal ->
                    val sign = if (deltaAmount >= 0) "+$deltaAmount" else "$deltaAmount"
                    emitToast("Admin adjusted $targetZyroId by $sign Gold (Balance: $newBal G)")
                }
                .onFailure { emitToast(it.message ?: "Admin coin adjustment failed.") }
        }
    }

    fun adminBanUser(targetZyroId: String, banStatus: String) {
        viewModelScope.launch {
            repo.adminBanUserByZyroId(targetZyroId, banStatus)
                .onSuccess {
                    emitToast("Updated ban status for $targetZyroId → $banStatus")
                }
                .onFailure { emitToast(it.message ?: "Ban update failed.") }
        }
    }

    fun forceCloseRoom(roomId: String, roomTitle: String) {
        viewModelScope.launch {
            repo.forceCloseRoom(roomId, roomTitle)
                .onSuccess {
                    if (_activeRoomId.value == roomId) {
                        _activeRoomId.value = null
                        _roomMinimized.value = false
                    }
                    emitToast("Closed room '$roomTitle'")
                }
                .onFailure { emitToast(it.message ?: "Failed to close room.") }
        }
    }

    fun grantVipDays(targetZyroId: String, days: Int = 30) {
        viewModelScope.launch {
            repo.ownerGrantVipDays(targetZyroId, days)
                .onSuccess { emitToast("👑 Granted $days days VIP to $targetZyroId!") }
                .onFailure { emitToast(it.message ?: "VIP grant failed.") }
        }
    }

    fun setZyroOwnerFrame(targetZyroId: String, grant: Boolean) {
        viewModelScope.launch {
            repo.ownerSetZyroVipFrame(targetZyroId, grant)
                .onSuccess { emitToast(it) }
                .onFailure { emitToast(it.message ?: "Frame update failed.") }
        }
    }

    fun setZyroOwnerEntrance(targetZyroId: String, grant: Boolean) {
        viewModelScope.launch {
            repo.ownerSetZyroRoyalEntrance(targetZyroId, grant)
                .onSuccess { emitToast(it) }
                .onFailure { emitToast(it.message ?: "Entrance update failed.") }
        }
    }

    fun setZyroOwnerSeat(targetZyroId: String, grant: Boolean) {
        viewModelScope.launch {
            repo.ownerSetZyroRoyalSeat(targetZyroId, grant)
                .onSuccess { emitToast(it) }
                .onFailure { emitToast(it.message ?: "Seat update failed.") }
        }
    }

    fun adjustRoomPoints(roomId: String, deltaPoints: Long) {
        viewModelScope.launch {
            repo.ownerAdjustRoomPoints(roomId, deltaPoints)
                .onSuccess { (pts, lvl) -> emitToast("Room updated → $pts pts (Lv.$lvl)") }
                .onFailure { emitToast(it.message ?: "Room point adjustment failed.") }
        }
    }

    fun setAdminRole(targetZyroId: String, grant: Boolean, permissions: List<String>) {
        viewModelScope.launch {
            repo.ownerSetAdminRole(targetZyroId, grant, permissions)
                .onSuccess { emitToast(if (grant) "Admin role assigned" else "Admin role revoked") }
                .onFailure { emitToast(it.message ?: "Role update failed.") }
        }
    }

    fun updateAppConfig(
        ownerZyroId: String? = null,
        rechargeWebsiteUrl: String? = null,
        livekitUrl: String? = null,
        livekitTokenServerUrl: String? = null,
        announcementBanner: String? = null,
        maintenanceMode: Boolean? = null,
        roomLevel2Threshold: Long? = null,
        giftPointMultiplier: Long? = null,
        rebatePercent: Long? = null,
        roomGrowthRatePct: Long? = null,
        bonusMultiplierPct: Long? = null,
        redPacketFeePct: Long? = null,
        weekly1Title: String? = null,
        weekly1PriceRs: Long? = null,
        weekly1Gold: Long? = null,
        weekly1FreeGifts: Long? = null,
        weekly1Entrance: String? = null,
        weekly2Title: String? = null,
        weekly2PriceRs: Long? = null,
        weekly2Gold: Long? = null,
        weekly2FreeGifts: Long? = null,
        weekly2Entrance: String? = null,
        paymentServerUrl: String? = null,
        grandAnimationsEnabled: Boolean? = null,
        giftSoundEnabled: Boolean? = null,
        reduceEffectsEnabled: Boolean? = null,
        comboEnabled: Boolean? = null,
        comboTimeoutSec: Long? = null,
        giftDurationMs: Long? = null,
        giftLevelOverrides: List<String>? = null,
        defaultFrameDurationDays: Long? = null,
        maxGiftReturnPct: Long? = null
    ) {
        viewModelScope.launch {
            repo.updateAppConfig(
                ownerZyroId = ownerZyroId,
                rechargeWebsiteUrl = rechargeWebsiteUrl,
                livekitUrl = livekitUrl,
                livekitTokenServerUrl = livekitTokenServerUrl,
                announcementBanner = announcementBanner,
                maintenanceMode = maintenanceMode,
                roomLevel2Threshold = roomLevel2Threshold,
                giftPointMultiplier = giftPointMultiplier,
                rebatePercent = rebatePercent,
                roomGrowthRatePct = roomGrowthRatePct,
                bonusMultiplierPct = bonusMultiplierPct,
                redPacketFeePct = redPacketFeePct,
                weekly1Title = weekly1Title,
                weekly1PriceRs = weekly1PriceRs,
                weekly1Gold = weekly1Gold,
                weekly1FreeGifts = weekly1FreeGifts,
                weekly1Entrance = weekly1Entrance,
                weekly2Title = weekly2Title,
                weekly2PriceRs = weekly2PriceRs,
                weekly2Gold = weekly2Gold,
                weekly2FreeGifts = weekly2FreeGifts,
                weekly2Entrance = weekly2Entrance,
                paymentServerUrl = paymentServerUrl,
                grandAnimationsEnabled = grandAnimationsEnabled,
                giftSoundEnabled = giftSoundEnabled,
                reduceEffectsEnabled = reduceEffectsEnabled,
                comboEnabled = comboEnabled,
                comboTimeoutSec = comboTimeoutSec,
                giftDurationMs = giftDurationMs,
                giftLevelOverrides = giftLevelOverrides,
                defaultFrameDurationDays = defaultFrameDurationDays,
                maxGiftReturnPct = maxGiftReturnPct
            )
                .onSuccess { emitToast("Live config saved!") }
                .onFailure { emitToast(it.message ?: "Config update failed.") }
        }
    }

    fun updateMasterConfig(
        giftsEnabled: Boolean,
        redPacketsEnabled: Boolean,
        pkBattlesEnabled: Boolean,
        videoRoomsEnabled: Boolean,
        familyCreationEnabled: Boolean,
        realisticVectorGiftFxEnabled: Boolean,
        minGiftReturnPct: Long,
        maxGiftReturnPct: Long,
        musicMaxQueueSize: Long,
        musicDefaultMode: String,
        roomDailyXpCap: Long,
        roomPlayXpCap: Long,
        roomGiftXpCap: Long,
        memberGroupGraceDays: Long,
        memberGroupPlayTargetMin: Long,
        memberGroupChatTarget: Long,
        memberGroupGiftTargetGold: Long,
        memberGroupVipMultiplier: Long,
        vipRelegationEnabled: Boolean,
        vipPointsPer100Gold: Long,
        ludoEnabled: Boolean,
        ludoServerUrl: String,
        ludoTurnSeconds: Long,
        ludoReconnectSec: Long
    ) {
        viewModelScope.launch {
            repo.updateMasterConfig(
                giftsEnabled = giftsEnabled,
                redPacketsEnabled = redPacketsEnabled,
                pkBattlesEnabled = pkBattlesEnabled,
                videoRoomsEnabled = videoRoomsEnabled,
                familyCreationEnabled = familyCreationEnabled,
                realisticVectorGiftFxEnabled = realisticVectorGiftFxEnabled,
                minGiftReturnPct = minGiftReturnPct,
                maxGiftReturnPct = maxGiftReturnPct,
                musicMaxQueueSize = musicMaxQueueSize,
                musicDefaultMode = musicDefaultMode,
                roomDailyXpCap = roomDailyXpCap,
                roomPlayXpCap = roomPlayXpCap,
                roomGiftXpCap = roomGiftXpCap,
                memberGroupGraceDays = memberGroupGraceDays,
                memberGroupPlayTargetMin = memberGroupPlayTargetMin,
                memberGroupChatTarget = memberGroupChatTarget,
                memberGroupGiftTargetGold = memberGroupGiftTargetGold,
                memberGroupVipMultiplier = memberGroupVipMultiplier,
                vipRelegationEnabled = vipRelegationEnabled,
                vipPointsPer100Gold = vipPointsPer100Gold,
                ludoEnabled = ludoEnabled,
                ludoServerUrl = ludoServerUrl,
                ludoTurnSeconds = ludoTurnSeconds,
                ludoReconnectSec = ludoReconnectSec
            )
                .onSuccess { emitToast("All Master Controls saved live!") }
                .onFailure { emitToast(it.message ?: "Master Controls update failed.") }
        }
    }

    fun markOrderPaid(orderId: String, note: String = "") {
        viewModelScope.launch {
            repo.ownerMarkOrderPaid(orderId, note)
                .onSuccess { emitToast("Order marked paid & credited!") }
                .onFailure { emitToast(it.message ?: "Failed to credit order.") }
        }
    }

    fun updateOrderNote(orderId: String, note: String) {
        viewModelScope.launch {
            repo.ownerUpdateOrderNote(orderId, note)
                .onSuccess { emitToast("Order note saved") }
                .onFailure { emitToast(it.message ?: "Failed to save note.") }
        }
    }

    fun backfillPublicProfiles() {
        viewModelScope.launch {
            repo.backfillPublicProfiles()
                .onSuccess { scanned -> emitToast("Owner public profile verified ($scanned users auto-sync on login)") }
                .onFailure { emitToast(it.message ?: "Backfill check failed.") }
        }
    }

    fun upsertShopItem(item: ShopItemDoc) {
        viewModelScope.launch {
            repo.upsertShopItem(item)
                .onSuccess { emitToast("Saved shop item: ${item.name}") }
                .onFailure { emitToast(it.message ?: "Failed to save item.") }
        }
    }

    fun deleteShopItem(itemId: String) {
        viewModelScope.launch {
            repo.deleteShopItem(itemId)
                .onSuccess { emitToast("Removed shop item") }
                .onFailure { emitToast(it.message ?: "Failed to remove item.") }
        }
    }

    // --- AI Agents (Judge, Reporter, Room Invitation) via Firebase AI Logic ---

    fun submitReportWithAiReview(targetZyroId: String, category: String, evidence: String) {
        viewModelScope.launch {
            _aiBusy.value = true
            _aiError.value = null
            val aiResult = agents.reviewReportWithReporterAgent(targetZyroId, category, evidence)
            val verdict = aiResult.getOrNull()
            if (aiResult.isFailure) {
                _aiError.value = "Reporter Agent AI review failed: ${aiResult.exceptionOrNull()?.localizedMessage ?: "unknown error"}"
            }
            repo.submitReport(targetZyroId, category, evidence, verdict)
                .onSuccess {
                    emitToast(
                        if (verdict != null) "Reporter Agent reviewed: ${verdict.recommendedAction}"
                        else "Report queued for manual Admin review"
                    )
                }
                .onFailure { emitToast(it.message ?: "Report submission failed.") }
            _aiBusy.value = false
        }
    }

    fun resolveReport(reportId: String, action: String, verdict: String) {
        viewModelScope.launch {
            repo.resolveReport(reportId, action, verdict)
                .onSuccess { emitToast("Moderation action applied: $action") }
                .onFailure { emitToast(it.message ?: "Resolve failed.") }
        }
    }

    fun runJudgeAgentAward() {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            _aiBusy.value = true
            _aiError.value = null
            val badge = ZyroCatalog.badgeForChance(acc.chancePoints)
            agents.generateJudgeAward(acc.displayName, acc.chancePoints, badge.name, acc.loginStreak)
                .onSuccess { award ->
                    repo.createNotification(
                        targetUid = currentUserId,
                        title = award.title,
                        body = "${award.achievementMessage} • Tip: ${award.bonusTip}",
                        agentType = "JUDGE"
                    )
                    emitToast("Judge Agent sent achievement: ${award.title}")
                }
                .onFailure {
                    _aiError.value = "Judge Agent error: ${it.localizedMessage ?: "Check Firebase AI Logic & App Check."}"
                }
            _aiBusy.value = false
        }
    }

    fun sendRoomInvitationAgent(room: RoomDoc) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            _aiBusy.value = true
            _aiError.value = null
            agents.draftRoomInvitation(room.title, room.category, acc.displayName)
                .onSuccess { copy ->
                    repo.createNotification(
                        targetUid = currentUserId,
                        title = "Room Invite: ${room.title}",
                        body = copy,
                        agentType = "ROOM_INVITE",
                        targetRoomId = room.id
                    )
                    emitToast("Room Invitation Agent notified eligible followers (no auto-join).")
                }
                .onFailure {
                    _aiError.value = "Room Invitation Agent error: ${it.localizedMessage ?: "Unable to draft invite."}"
                }
            _aiBusy.value = false
        }
    }

    // --- Part 4 & Part 5: Owner Immunity, Music Queue, Video Sync, Stickers & Chat Photos ---
    fun isTargetAppOwner(targetUid: String, targetZyroId: String = ""): Boolean =
        RoomOwnerImmunity.isAppOwner(targetUid, targetZyroId, appConfig.value)

    fun isCurrentUserAppOwner(): Boolean =
        RoomOwnerImmunity.isAppOwner(currentUserId, currentAccount()?.zyroId.orEmpty(), appConfig.value)

    fun addSongToRoomQueue(room: RoomDoc, title: String, artist: String, streamUrl: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.addSongToQueue(room, acc, title, artist, streamUrl)
                .onSuccess { emitToast("🎵 Added \"${it.title}\" to room queue") }
                .onFailure { emitToast(it.message ?: "Could not add song.") }
        }
    }

    fun updateRoomMusicQueue(
        room: RoomDoc,
        queue: List<RoomSongEntry>? = null,
        currentIndex: Int? = null,
        playing: Boolean? = null,
        repeatMode: String? = null,
        volume: Float? = null,
        positionMs: Long? = null,
        queueMode: String? = null,
        auditAction: String? = null,
        auditDetail: String? = null
    ) {
        viewModelScope.launch {
            repo.updateMusicQueueState(room, queue, currentIndex, playing, repeatMode, volume, positionMs, queueMode, auditAction, auditDetail)
                .onFailure { emitToast(it.message ?: "Music control failed.") }
        }
    }

    fun claimMemberGroupPrivilege(room: RoomDoc, targetLevel: Long, ownerOnly: Boolean) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.claimMemberGroupPrivilege(room, acc, targetLevel, ownerOnly)
                .onSuccess { emitToast(it) }
                .onFailure { emitToast(it.message ?: "Could not claim privilege.") }
        }
    }

    fun updateMemberGroupConfig(room: RoomDoc, groupName: String, inactivityGraceDays: Long) {
        viewModelScope.launch {
            repo.updateMemberGroupConfig(room, groupName, inactivityGraceDays)
                .onSuccess { emitToast("Member Group settings saved.") }
                .onFailure { emitToast(it.message ?: "Could not save settings.") }
        }
    }

    fun restoreVipMembership(onResult: (String) -> Unit = {}) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.restoreVipMembership(acc)
                .onSuccess { msg ->
                    emitToast(msg)
                    onResult(msg)
                }
                .onFailure { err ->
                    val msg = err.message ?: "Unable to verify membership orders right now."
                    emitToast(msg)
                    onResult(msg)
                }
        }
    }

    fun addVideoToRoomQueue(room: RoomDoc, title: String, url: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.addVideoToQueue(room, acc, title, url)
                .onSuccess { emitToast("🎬 Added \"${it.title}\" to video queue") }
                .onFailure { emitToast(it.message ?: "Could not add video.") }
        }
    }

    fun updateRoomVideoPlayback(
        room: RoomDoc,
        queue: List<RoomVideoEntry>? = null,
        currentIndex: Int? = null,
        playing: Boolean? = null,
        positionMs: Long? = null
    ) {
        viewModelScope.launch {
            repo.updateVideoPlaybackState(room, queue, currentIndex, playing, positionMs)
                .onFailure { emitToast(it.message ?: "Video control failed.") }
        }
    }

    fun saveUserSticker(label: String, dataBase64: String) {
        val uid = currentUserId.ifBlank { return }
        val nextSort = userStickers.value.size
        viewModelScope.launch {
            repo.saveUserSticker(uid, label, dataBase64, nextSort)
                .onSuccess { emitToast("Sticker saved to My Stickers!") }
                .onFailure { emitToast(it.message ?: "Could not save sticker.") }
        }
    }

    fun reorderUserStickers(ordered: List<UserStickerItem>) {
        val uid = currentUserId.ifBlank { return }
        viewModelScope.launch {
            repo.reorderUserStickers(uid, ordered)
                .onFailure { emitToast(it.message ?: "Could not save sticker order.") }
        }
    }

    fun deleteUserSticker(stickerId: String) {
        val uid = currentUserId.ifBlank { return }
        viewModelScope.launch {
            repo.deleteUserSticker(uid, stickerId)
                .onSuccess { emitToast("Sticker deleted") }
                .onFailure { emitToast(it.message ?: "Could not delete sticker.") }
        }
    }

    fun sendRoomPhoto(roomId: String, dataBase64: String, caption: String) {
        val acc = currentAccount() ?: return
        viewModelScope.launch {
            repo.sendRoomPhotoMessage(roomId, acc, dataBase64, caption)
                .onSuccess { emitToast("Photo sent!") }
                .onFailure { emitToast(it.message ?: "Photo upload failed.") }
        }
    }

    suspend fun loadRoomPhotoBase64(roomId: String, photoId: String): String? =
        repo.loadRoomPhotoBase64(roomId, photoId)

    fun deleteRoomMessage(room: RoomDoc, messageId: String, photoId: String? = null) {
        viewModelScope.launch {
            repo.deleteRoomMessage(room, messageId, photoId)
                .onSuccess { emitToast("Photo deleted") }
                .onFailure { emitToast(it.message ?: "Could not delete photo.") }
        }
    }

    fun reportRoomPhoto(roomId: String, messageId: String, photoId: String, reason: String) {
        viewModelScope.launch {
            repo.reportRoomPhoto(roomId, messageId, photoId, reason)
                .onSuccess { emitToast("Report sent to Owner Panel.") }
                .onFailure { emitToast(it.message ?: "Could not send report.") }
        }
    }
}
