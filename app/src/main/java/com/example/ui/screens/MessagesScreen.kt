package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import com.example.data.ZyroCatalog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BffSlotItem
import com.example.data.BonusOfferPrefs
import com.example.data.ChatSettingsState
import com.example.data.ConversationDoc
import com.example.data.ConversationMessage
import com.example.data.FriendRecord
import com.example.data.FriendRequestItem
import com.example.data.GroupChatItem
import com.example.data.NotificationItem
import com.example.data.PublicProfile
import com.example.data.RoomDoc
import com.example.data.SocialCatalog
import com.example.data.UserAccount
import com.example.ui.theme.AuroraBottom
import com.example.ui.theme.AuroraMid
import com.example.ui.theme.AuroraTop
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessagesScreen(
    account: UserAccount,
    conversations: List<ConversationDoc>,
    profiles: List<PublicProfile>,
    notifications: List<NotificationItem> = emptyList(),
    rooms: List<RoomDoc> = emptyList(),
    events: List<com.example.data.EventItem> = emptyList(),
    activeConvId: String?,
    activeMessages: List<ConversationMessage>,
    rechargeWebsiteUrl: String = "",
    onOpenConv: (String?) -> Unit,
    onStartConv: (title: String, kind: String, extraUid: String?) -> Unit,
    onAddFriend: (targetUid: String, targetName: String, note: String) -> Unit = { u, n, _ -> onStartConv(n, "DIRECT", u) },
    onSendMessage: (ConversationDoc, String, String) -> Unit,
    onAcceptChat: (ConversationDoc) -> Unit = {},
    onToggleFlags: (ConversationDoc, Boolean, Boolean) -> Unit,
    onDeleteConv: (String) -> Unit,
    onReportZyroId: (String) -> Unit,
    onJoinRoom: (RoomDoc) -> Unit = {},
    onOpenStore: () -> Unit = {},
    onOpenShop: () -> Unit = {},
    onClaimEventMilestone: ((milestoneId: String, title: String, bonusGold: Long) -> Unit)? = null,
    onSendDirectGift: ((conv: ConversationDoc, targetUid: String, targetName: String, giftId: String, giftName: String, coinCost: Long, qty: Int, anonymous: Boolean) -> Unit)? = null,
    onToast: (String) -> Unit
) {
    // Sub-screen navigation state
    var activeSubScreen by remember { mutableStateOf<String?>(null) } // FRIENDS, ADD_FRIENDS
    var plusMenuExpanded by remember { mutableStateOf(false) }
    var showSearchGroup by remember { mutableStateOf(false) }
    var showCreateGroup by remember { mutableStateOf(false) }
    var showOfficialFeed by remember { mutableStateOf(false) }
    var showMembershipPopup by remember { mutableStateOf(false) }
    var selectedAssistant by remember { mutableStateOf<ZyroAssistantSpec?>(null) }
    var showEventCenter by remember { mutableStateOf(false) }
    var cornerBadgeIdx by remember { mutableIntStateOf(0) }
    var selectedProfile by remember { mutableStateOf<FriendRecord?>(null) }
    var showGuardFor by remember { mutableStateOf<FriendRecord?>(null) }
    var showBffDialog by remember { mutableStateOf(false) }
    var giftTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showChatSettings by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(4000L)
            cornerBadgeIdx = (cornerBadgeIdx + 1) % 3
        }
    }

    // Separate ALL directory users (for ID search/lookup) from REAL accepted mutual friends
    val allDirectoryUsers = remember(profiles, rooms) {
        profiles.filter { it.userId != account.userId }.map { p ->
            FriendRecord(
                userId = p.userId.ifBlank { p.zyroId },
                zyroId = p.zyroId,
                displayName = p.displayName.ifBlank { p.zyroId },
                avatarEmoji = p.avatarEmoji,
                customDpUri = p.customDpUri,
                gender = p.gender,
                country = p.country,
                level = charmLevelForPoints(p.chancePoints),
                charmPoints = p.chancePoints,
                vipLevel = p.vipLevel.toInt(),
                isVip = p.vipExpiresAtMs > System.currentTimeMillis(),
                online = p.onlineVisible,
                activeRoomId = p.activeRoomId,
                activeRoomName = rooms.firstOrNull { it.id == p.activeRoomId }?.title.orEmpty(),
                bio = p.bio,
                familyName = p.familyName
            )
        }
    }
    var customFriends by remember { mutableStateOf<List<FriendRecord>>(emptyList()) }
    var removedFriendUids by remember { mutableStateOf<Set<String>>(emptySet()) }
    val mutualFriendUids = remember(conversations, account.userId) {
        conversations.filter { it.kind == "DIRECT" && it.recipientReplied }
            .flatMap { it.memberUids }
            .filter { it != account.userId }
            .toSet()
    }
    val allFriends = remember(allDirectoryUsers, customFriends, mutualFriendUids, removedFriendUids) {
        val fromConvs = allDirectoryUsers.filter { it.userId in mutualFriendUids }
        (customFriends + fromConvs)
            .distinctBy { it.userId }
            .filterNot { it.userId in removedFriendUids }
    }
    var friendRequests by remember { mutableStateOf<List<FriendRequestItem>>(emptyList()) }
    var groups by remember {
        mutableStateOf(
            listOf(
                GroupChatItem("grp_zyro_lounge", "G1001", "ZYRO Night Lounge", "🎙️", account.userId, emptyList(), listOf(account.userId), 24),
                GroupChatItem("grp_arena_crew", "G2048", "Star Deck Crew", "🃏", account.userId, emptyList(), listOf(account.userId), 12)
            )
        )
    }
    var pinnedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var unreadIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val chatSettingsMap = remember { mutableStateMapOf<String, ChatSettingsState>() }
    var blockedUids by remember { mutableStateOf<Set<String>>(emptySet()) }
    var bffSlots by remember {
        mutableStateOf(
            listOf(
                BffSlotItem("slot_cp", "CP", "Couple", 0, 0L, 1000L, daysTogether = 0, declaration = ""),
                BffSlotItem("slot_bro", "BRO", "Bro", 0, 0L, 1000L),
                BffSlotItem("slot_sis", "SIS", "Sis", 0, 0L, 1000L),
                BffSlotItem("slot_bestie", "BESTIE", "Besties", 0, 0L, 1000L, locked = true)
            )
        )
    }
    var equippedBg by remember { mutableStateOf("bg_rose") }
    var equippedMic by remember { mutableStateOf("mc_pulse") }
    var equippedRing by remember { mutableStateOf("rg_silver") }
    var privateGiftEvent by remember { mutableStateOf<com.example.data.GiftAnimationEvent?>(null) }

    // Sub-screen routing
    if (activeSubScreen == "FRIENDS") {
        FriendsListScreen(
            account = account,
            friends = allFriends,
            friendRequests = friendRequests,
            groups = groups,
            onBack = { activeSubScreen = null },
            onOpenAddFriends = { activeSubScreen = "ADD_FRIENDS" },
            onOpenFriendProfile = { selectedProfile = it },
            onChatFriend = { f ->
                activeSubScreen = null
                onStartConv(f.shownName, "DIRECT", f.userId)
            },
            onSendGiftToFriend = { f -> giftTarget = f.shownName to f.avatarEmoji },
            onChangeAlias = { uid, alias ->
                customFriends = allFriends.map { if (it.userId == uid) it.copy(alias = alias) else it }
            },
            onDeleteFriend = { uid ->
                customFriends = customFriends.filterNot { it.userId == uid }
                removedFriendUids = removedFriendUids + uid
                onToast("Removed from Friends")
            },
            onAcceptRequest = { req ->
                friendRequests = friendRequests.map { if (it.id == req.id) it.copy(status = "ACCEPTED") else it }
                customFriends = customFriends + FriendRecord(req.fromUid, req.fromZyroId, req.fromName, req.fromAvatar)
                onStartConv(req.fromName, "DIRECT", req.fromUid)
                onToast("Accepted ${req.fromName}! Chat opened.")
            },
            onRejectRequest = { req ->
                friendRequests = friendRequests.map { if (it.id == req.id) it.copy(status = "REJECTED") else it }
            },
            onOpenGroup = { grp ->
                activeSubScreen = null
                onStartConv(grp.name, "GROUP", null)
            },
            onDeleteGroup = { gid ->
                groups = groups.filterNot { it.id == gid }
                onToast("Group removed")
            },
            onCreateGroup = { showCreateGroup = true },
            onToast = onToast
        )
    } else if (activeSubScreen == "ADD_FRIENDS") {
        AddFriendsScreen(
            account = account,
            profiles = profiles,
            friends = allFriends,
            blockedUids = blockedUids,
            onBack = { activeSubScreen = "FRIENDS" },
            onOpenProfile = { p ->
                val matched = allDirectoryUsers.firstOrNull { it.userId == p.userId || it.zyroId.equals(p.zyroId, ignoreCase = true) }
                    ?: FriendRecord(
                        userId = p.userId.ifBlank { p.zyroId },
                        zyroId = p.zyroId,
                        displayName = p.displayName.ifBlank { p.zyroId },
                        avatarEmoji = p.avatarEmoji,
                        customDpUri = p.customDpUri,
                        gender = p.gender,
                        country = p.country,
                        level = charmLevelForPoints(p.chancePoints),
                        charmPoints = p.chancePoints,
                        vipLevel = p.vipLevel.toInt(),
                        isVip = p.vipExpiresAtMs > System.currentTimeMillis(),
                        bio = p.bio,
                        familyName = p.familyName
                    )
                selectedProfile = matched
            },
            onSendFriendRequest = { p, note ->
                val req = FriendRequestItem(
                    id = "req_${System.currentTimeMillis()}",
                    fromUid = account.userId,
                    fromZyroId = account.zyroId,
                    fromName = account.displayName,
                    fromAvatar = account.avatarEmoji,
                    toUid = p.userId,
                    toZyroId = p.zyroId,
                    toName = p.displayName,
                    toAvatar = p.avatarEmoji,
                    message = note,
                    status = "PENDING",
                    incoming = false
                )
                friendRequests = listOf(req) + friendRequests
                removedFriendUids = removedFriendUids - p.userId
                activeSubScreen = null
                onAddFriend(p.userId, p.displayName.ifBlank { p.zyroId }, note)
            },
            onToast = onToast
        )
    } else {
        // Active conversation detail view
        val activeConv = conversations.firstOrNull { it.id == activeConvId }
        if (activeConv != null) {
            BackHandler { onOpenConv(null) }
            val convSettings = chatSettingsMap.getOrPut(activeConv.id) { ChatSettingsState(activeConv.id) }
            val targetFriend = allDirectoryUsers.firstOrNull { it.userId in activeConv.memberUids && it.userId != account.userId }
                ?: allFriends.firstOrNull { it.userId in activeConv.memberUids && it.userId != account.userId }
            WhatsAppChatPane(
                account = account,
                conv = activeConv,
                targetFriend = targetFriend,
                profiles = profiles,
                settings = convSettings,
                messages = activeMessages,
                rooms = rooms,
                onBack = { onOpenConv(null) },
                onOpenProfile = { targetFriend?.let { selectedProfile = it } },
                onOpenSettings = { showChatSettings = true },
                onOpenGift = { giftTarget = (targetFriend?.shownName ?: activeConv.title) to (targetFriend?.avatarEmoji ?: "✨") },
                onOpenShop = onOpenShop,
                onJoinRoom = onJoinRoom,
                onSend = { text, type -> onSendMessage(activeConv, text, type) },
                onAcceptChat = { onAcceptChat(activeConv) },
                onReport = { onReportZyroId(activeConv.title) },
                onToast = onToast
            )
            if (showChatSettings) {
                if (activeConv.kind == "GROUP" || activeConv.kind == "FAMILY") {
                    GroupChatSettingsAndLevelDialog(
                        conv = activeConv,
                        memberCount = activeConv.memberUids.size.coerceAtLeast(1),
                        messageCount = activeMessages.size,
                        isMuted = convSettings.muted,
                        onToggleMute = {
                            val updated = convSettings.copy(muted = !convSettings.muted)
                            chatSettingsMap[activeConv.id] = updated
                            onToggleFlags(activeConv, updated.blocked, updated.muted)
                        },
                        onReport = { onReportZyroId("Group: ${activeConv.title}") },
                        onToast = onToast,
                        onDismiss = { showChatSettings = false }
                    )
                } else {
                    ZyroChatSettingsDialog(
                        target = targetFriend,
                        displayTitle = activeConv.title,
                        settings = convSettings,
                        onUpdateSettings = { updated ->
                            chatSettingsMap[activeConv.id] = updated
                            onToggleFlags(activeConv, updated.blocked, updated.muted)
                            if (updated.blocked && targetFriend != null) blockedUids = blockedUids + targetFriend.userId
                            else if (!updated.blocked && targetFriend != null) blockedUids = blockedUids - targetFriend.userId
                        },
                        onOpenProfile = { showChatSettings = false; targetFriend?.let { selectedProfile = it } },
                        onCreateGroupWithFriend = { showChatSettings = false; showCreateGroup = true },
                        onReportSubmit = { reason, details, _ ->
                            onReportZyroId("${activeConv.title} [$reason]: $details")
                        },
                        onClearHistory = { onToast("Chat history cleared locally") },
                        onDeleteFriend = {
                            targetFriend?.let { f -> customFriends = customFriends.filterNot { it.userId == f.userId } }
                            onDeleteConv(activeConv.id)
                        },
                        onToast = onToast,
                        onDismiss = { showChatSettings = false }
                    )
                }
            }
        } else {
            // Main Messages Tab List
            var searchQuery by remember { mutableStateOf("") }
            var convMenuId by remember { mutableStateOf<String?>(null) }
            var floatX by remember { mutableFloatStateOf(0f) }
            var floatY by remember { mutableFloatStateOf(0f) }
            val incomingCount = remember(friendRequests) { friendRequests.count { it.incoming && it.status == "PENDING" } }
            val sortedConvs = remember(conversations, pinnedIds, searchQuery) {
                val q = searchQuery.trim().lowercase()
                val filtered = if (q.isEmpty()) conversations else conversations.filter {
                    it.title.lowercase().contains(q) || it.lastMessage.lowercase().contains(q)
                }
                filtered.sortedByDescending { if (it.id in pinnedIds) 1 else 0 }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(AuroraTop, AuroraMid, AuroraBottom)))
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 4.1 Header: Message + connection dot + Friends icon + menu
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.extraLarge,
                            color = MidnightSurface.copy(alpha = 0.01f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.extraLarge)
                                .background(Brush.linearGradient(listOf(RoyalViolet, RoseQuartz, ChampagneGold)))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            "Message",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Icon(
                                            Icons.Filled.Wifi,
                                            contentDescription = "Online",
                                            tint = EmeraldPulse,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        "VIP DMs · Friends · Family · Official",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(0.88f)
                                    )
                                }
                                // Friends Icon with badge
                                IconButton(
                                    onClick = { activeSubScreen = "FRIENDS" },
                                    modifier = Modifier.testTag("messages_friends_button")
                                ) {
                                    Box {
                                        Icon(Icons.Filled.People, contentDescription = "Friends list", tint = Color.White)
                                        if (incomingCount > 0) {
                                            Box(
                                                modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFFF1744)).align(Alignment.TopEnd)
                                            )
                                        }
                                    }
                                }
                                // + Menu (Add Friend, Search Group, Create Group, Scan)
                                Box {
                                    IconButton(
                                        onClick = { plusMenuExpanded = true },
                                        modifier = Modifier.testTag("new_chat_button")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Open + menu", tint = Color.White)
                                    }
                                    DropdownMenu(expanded = plusMenuExpanded, onDismissRequest = { plusMenuExpanded = false }) {
                                        DropdownMenuItem(
                                            text = { Text("Add Friend") },
                                            leadingIcon = { Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = ChampagneGold) },
                                            onClick = { plusMenuExpanded = false; activeSubScreen = "ADD_FRIENDS" }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Search Group") },
                                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCyan) },
                                            onClick = { plusMenuExpanded = false; showSearchGroup = true }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Create Group") },
                                            leadingIcon = { Icon(Icons.Filled.Group, contentDescription = null, tint = EmeraldPulse) },
                                            onClick = { plusMenuExpanded = false; showCreateGroup = true }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Scan") },
                                            leadingIcon = { Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = RoseQuartz) },
                                            onClick = { plusMenuExpanded = false; activeSubScreen = "ADD_FRIENDS" }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Search bar with direct ZYRO ID lookup -> opens profile directly
                    item {
                        val runIdLookup = {
                            val q = searchQuery.trim().uppercase()
                            val digits = q.filter { it.isDigit() }
                            val hit = if (q.isEmpty()) null else allDirectoryUsers.firstOrNull {
                                it.zyroId.equals(q, ignoreCase = true) ||
                                    (digits.isNotEmpty() && it.zyroId.filter { c -> c.isDigit() } == digits) ||
                                    it.displayName.equals(q, ignoreCase = true)
                            }
                            if (hit != null) {
                                selectedProfile = hit
                            } else if (q.isNotEmpty()) {
                                val isSelf = account.zyroId.equals(q, ignoreCase = true) ||
                                    (digits.isNotEmpty() && account.zyroId.filter { c -> c.isDigit() } == digits)
                                if (isSelf) onToast("That is your own ZYRO ID (${account.zyroId}).")
                                else onToast("No user found for ZYRO ID '${searchQuery.trim()}'.")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search chats or ZYRO ID") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).testTag("search_zyro_id_input")
                            )
                            Button(
                                onClick = runIdLookup,
                                enabled = searchQuery.trim().isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ObsidianVoid
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(52.dp).testTag("search_zyro_id_submit_btn")
                            ) {
                                Text("Search", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Part 6 #22 & Part 7 #24: Family Group Chat row + Incoming CP / Divorce Requests
                    item {
                        Parts67MessagesBanner(
                            account = account,
                            profiles = profiles,
                            onToast = onToast
                        )
                    }

                    // Official ZYRO Account Row
                    item {
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(0.55f)),
                            modifier = Modifier.fillMaxWidth().clickable { showOfficialFeed = true }.testTag("zyro_official_row")
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(46.dp).clip(CircleShape).background(ChampagneGold.copy(0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Campaign, contentDescription = "ZYRO Official", tint = ChampagneGold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("ZYRO Official", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                        Surface(color = EmeraldPulse.copy(0.2f), shape = RoundedCornerShape(50)) {
                                            Text("Official", fontSize = 9.sp, color = EmeraldPulse, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    Text("Winter Starlight Carnival · Rewards · Help", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("Today", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }

                    // Part 6 Video (00:26-01:42): All 6 Official ZYRO System Assistants / Bots
                    items(zyroOfficialAssistants, key = { it.id }) { bot ->
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, bot.accent.copy(0.38f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedAssistant = bot }
                                .testTag("official_row_${bot.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(bot.accent.copy(0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(bot.emoji, fontSize = 21.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            bot.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            color = ElectricCyan.copy(0.18f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                "Official",
                                                fontSize = 9.sp,
                                                color = ElectricCyan,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        bot.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(bot.timeLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }

                    if (sortedConvs.isEmpty()) {
                        item { EmptyHintCard("No conversations yet. Tap Friends or + to add friends, search groups, or start chatting.") }
                    } else {
                        items(sortedConvs, key = { it.id }) { conv ->
                            val isPinned = conv.id in pinnedIds
                            val isMuted = account.userId in conv.mutedByUids
                            val isUnread = conv.id in unreadIds
                            val otherFriend = allDirectoryUsers.firstOrNull { it.userId in conv.memberUids && it.userId != account.userId }
                                ?: allFriends.firstOrNull { it.userId in conv.memberUids && it.userId != account.userId }
                            val inRoom = otherFriend?.activeRoomId?.isNotBlank() == true
                            Box {
                                Surface(
                                    color = if (isPinned) GoldContainer.copy(0.65f) else MidnightSurface,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, if (isPinned) ChampagneGold.copy(0.6f) else SubtleBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = {
                                                unreadIds = unreadIds - conv.id
                                                onOpenConv(conv.id)
                                            },
                                            onLongClick = { convMenuId = conv.id }
                                        )
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        UserAvatarCircle(
                                            avatarEmoji = otherFriend?.avatarEmoji ?: if (conv.kind == "FAMILY") "🏰" else "💬",
                                            customDpUri = otherFriend?.customDpUri.orEmpty(),
                                            size = 46.dp,
                                            borderColor = if (conv.kind == "FAMILY") ChampagneGold else ElectricCyan,
                                            modifier = Modifier.clickable { otherFriend?.let { selectedProfile = it } }
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                if (isPinned) Icon(Icons.Filled.PushPin, contentDescription = "Pinned", tint = ChampagneGold, modifier = Modifier.size(13.dp))
                                                Text(
                                                    otherFriend?.shownName ?: conv.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (otherFriend?.isVip == true) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (conv.kind == "FAMILY") {
                                                    Surface(color = ChampagneGold.copy(0.22f), shape = RoundedCornerShape(50)) {
                                                        Text("Family", fontSize = 9.sp, color = ChampagneGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                                    }
                                                }
                                                if (inRoom) {
                                                    Surface(
                                                        color = EmeraldPulse.copy(0.22f),
                                                        shape = RoundedCornerShape(50),
                                                        modifier = Modifier.clickable {
                                                            rooms.firstOrNull { it.id == otherFriend?.activeRoomId }?.let(onJoinRoom)
                                                        }
                                                    ) {
                                                        Text("In Voice Room", fontSize = 9.sp, color = EmeraldPulse, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                                    }
                                                }
                                                if (isMuted) {
                                                    Icon(Icons.Filled.NotificationsOff, contentDescription = "Muted", tint = TextMuted, modifier = Modifier.size(13.dp))
                                                }
                                            }
                                            Text(
                                                conv.lastMessage.ifBlank { "Tap to chat" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(formatSmartTime(conv.updatedAt?.toDate()?.time), fontSize = 10.sp, color = TextMuted)
                                            if (isUnread) {
                                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(RoseQuartz))
                                            }
                                        }
                                    }
                                }
                                DropdownMenu(expanded = convMenuId == conv.id, onDismissRequest = { convMenuId = null }) {
                                    DropdownMenuItem(text = { Text(if (isPinned) "Unpin" else "Pin to top") }, onClick = {
                                        pinnedIds = if (isPinned) pinnedIds - conv.id else pinnedIds + conv.id
                                        convMenuId = null
                                    })
                                    DropdownMenuItem(text = { Text(if (isUnread) "Mark as read" else "Mark as unread") }, onClick = {
                                        unreadIds = if (isUnread) unreadIds - conv.id else unreadIds + conv.id
                                        convMenuId = null
                                    })
                                    DropdownMenuItem(text = { Text(if (isMuted) "Unmute" else "Mute") }, onClick = {
                                        onToggleFlags(conv, account.userId in conv.blockedByUids, !isMuted)
                                        convMenuId = null
                                    })
                                    DropdownMenuItem(text = { Text("Delete conversation", color = CrimsonAlert) }, onClick = {
                                        onDeleteConv(conv.id)
                                        convMenuId = null
                                    })
                                }
                            }
                        }
                    }
                }

                // Draggable floating timed gift-pack / Monthly Card widget
                val (badgeEmoji, badgeLabel, badgeBg) = when (cornerBadgeIdx) {
                    0 -> Triple("🎁", "Gift Pack", Color(0xFF9333EA))
                    1 -> Triple("7️⃣", "Weekly Card", Color(0xFF0284C7))
                    else -> Triple("👑", "Monthly", Color(0xFFD97706))
                }
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, ChampagneGold),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 92.dp)
                        .offset { IntOffset(floatX.roundToInt(), floatY.roundToInt()) }
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                floatX += dragAmount.x
                                floatY += dragAmount.y
                            }
                        }
                        .clickable { showMembershipPopup = true }
                        .testTag("messages_floating_event_widget")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(badgeEmoji, fontSize = 18.sp)
                        Text(badgeLabel, fontSize = 9.sp, color = ChampagneGold, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }

    // Shared dialogs
    if (showSearchGroup) {
        SearchGroupDialog(
            groups = groups,
            onJoinGroup = { grp ->
                onStartConv(grp.name, "GROUP", null)
                onToast("Joined ${grp.name}")
            },
            onDismiss = { showSearchGroup = false }
        )
    }
    if (showCreateGroup) {
        CreateGroupDialog(
            friends = allFriends,
            onCreate = { name, avatar, memberUids ->
                val newGrp = GroupChatItem("grp_${System.currentTimeMillis()}", "G${(1000..9999).random()}", name, avatar, account.userId, emptyList(), memberUids + account.userId, memberUids.size + 1)
                groups = listOf(newGrp) + groups
                onStartConv(name, "GROUP", null)
                onToast("Created group $name")
            },
            onDismiss = { showCreateGroup = false }
        )
    }
    if (showOfficialFeed) {
        OfficialZyroFeedDialog(
            cards = SocialCatalog.defaultOfficialFeed,
            rechargeWebsiteUrl = rechargeWebsiteUrl,
            onOpenSupport = { showOfficialFeed = false; onToast("Connected to ZYRO Support desk") },
            onToast = onToast,
            onDismiss = { showOfficialFeed = false }
        )
    }
    if (showMembershipPopup) {
        MembershipCardPopupDialog(
            rechargeWebsiteUrl = rechargeWebsiteUrl,
            activeZyroId = account.zyroId,
            userId = account.userId,
            onToast = onToast,
            onDismiss = { showMembershipPopup = false }
        )
    }
    selectedAssistant?.let { bot ->
        ZyroAssistantThreadDialog(
            bot = bot,
            account = account,
            rooms = rooms,
            notifications = notifications,
            rechargeWebsiteUrl = rechargeWebsiteUrl,
            onJoinRoom = onJoinRoom,
            onOpenStore = onOpenStore,
            onOpenEvents = { showEventCenter = true },
            onToast = onToast,
            onDismiss = { selectedAssistant = null }
        )
    }
    if (showEventCenter) {
        ZyroEventCenterDialog(
            account = account,
            profiles = profiles,
            rooms = rooms,
            publishedEvents = events.filter { it.status.equals("PUBLISHED", ignoreCase = true) },
            onClaimMilestoneReward = { title, bonus -> onToast("Claimed $title (+$bonus Gold)") },
            onClaimMilestoneWithId = onClaimEventMilestone,
            onOpenRoom = onJoinRoom,
            onOpenStore = onOpenStore,
            onDismiss = { showEventCenter = false }
        )
    }
    selectedProfile?.let { target ->
        val isFriend = allFriends.any { it.userId == target.userId }
        FullPublicProfileDialog(
            viewerAccount = account,
            target = target,
            isFriend = isFriend,
            isSelf = target.userId == account.userId,
            bffSlots = bffSlots,
            guards = emptyList(),
            ownedRooms = rooms.filter { it.ownerUid == target.userId },
            onSendGift = { giftTarget = target.shownName to target.avatarEmoji },
            onChat = {
                selectedProfile = null
                onStartConv(target.shownName, "DIRECT", target.userId)
            },
            onAddFriend = {
                removedFriendUids = removedFriendUids - target.userId
                selectedProfile = null
                activeSubScreen = null
                onAddFriend(target.userId, target.displayName.ifBlank { target.zyroId }, "")
            },
            onDeleteFriend = {
                customFriends = customFriends.filterNot { it.userId == target.userId }
                removedFriendUids = removedFriendUids + target.userId
                onToast("Removed friend")
            },
            onEditOwnProfile = { onToast("Open Me tab to edit your profile.") },
            onOpenGuard = { showGuardFor = target },
            onTapGuard = { g ->
                val prof = profiles.firstOrNull { it.userId == g.senderUid }
                selectedProfile = FriendRecord(
                    userId = g.senderUid,
                    zyroId = prof?.zyroId?.ifBlank { g.senderUid.take(8) } ?: g.senderUid.take(8),
                    displayName = prof?.displayName?.ifBlank { g.senderName } ?: g.senderName,
                    avatarEmoji = prof?.avatarEmoji?.ifBlank { g.senderAvatar } ?: g.senderAvatar,
                    customDpUri = prof?.customDpUri?.ifBlank { g.senderDpUri } ?: g.senderDpUri,
                    country = prof?.country.orEmpty(),
                    level = charmLevelForPoints(prof?.chancePoints ?: g.totalCharm),
                    charmPoints = prof?.chancePoints ?: g.totalCharm,
                    vipLevel = prof?.vipLevel?.toInt() ?: 1,
                    isVip = ZyroCatalog.isProfileVipActive(prof?.vipExpiresAtMs ?: 0L),
                    online = prof?.onlineVisible ?: false,
                    familyName = prof?.familyName.orEmpty()
                )
            },
            onOpenBff = { showBffDialog = true },
            onOpenRoom = onJoinRoom,
            onReport = { onReportZyroId(target.zyroId) },
            onBlock = { blockedUids = blockedUids + target.userId; onToast("Blocked ${target.displayName}") },
            onChangeAlias = { onToast("Open Chat Settings to change alias.") },
            onToast = onToast,
            onDismiss = { selectedProfile = null }
        )
    }
    showGuardFor?.let { target ->
        GuardScreenDialog(
            targetName = target.shownName,
            guards = emptyList(),
            onProtect = { amt -> onToast("Spent $amt G to protect ${target.shownName}!") },
            onSendGift = { giftTarget = target.shownName to target.avatarEmoji },
            onTapGuard = { g ->
                showGuardFor = null
                val prof = profiles.firstOrNull { it.userId == g.senderUid }
                selectedProfile = FriendRecord(
                    userId = g.senderUid,
                    zyroId = prof?.zyroId?.ifBlank { g.senderUid.take(8) } ?: g.senderUid.take(8),
                    displayName = prof?.displayName?.ifBlank { g.senderName } ?: g.senderName,
                    avatarEmoji = prof?.avatarEmoji?.ifBlank { g.senderAvatar } ?: g.senderAvatar,
                    customDpUri = prof?.customDpUri?.ifBlank { g.senderDpUri } ?: g.senderDpUri,
                    country = prof?.country.orEmpty(),
                    level = charmLevelForPoints(prof?.chancePoints ?: g.totalCharm),
                    charmPoints = prof?.chancePoints ?: g.totalCharm,
                    vipLevel = prof?.vipLevel?.toInt() ?: 1,
                    isVip = ZyroCatalog.isProfileVipActive(prof?.vipExpiresAtMs ?: 0L),
                    online = prof?.onlineVisible ?: false,
                    familyName = prof?.familyName.orEmpty()
                )
            },
            onDismiss = { showGuardFor = null }
        )
    }
    if (showBffDialog) {
        MyBffAndIntimateSpaceDialog(
            account = account,
            slots = bffSlots,
            equippedBgId = equippedBg,
            equippedMicLinkId = equippedMic,
            equippedRingId = equippedRing,
            onUpdateDeclaration = { decl ->
                bffSlots = bffSlots.map { if (it.slotType == "CP") it.copy(declaration = decl) else it }
                onToast("Declaration updated")
            },
            onEquipOutfit = { cat, id ->
                when (cat) {
                    "BACKGROUND" -> equippedBg = id
                    "MIC_LINK" -> equippedMic = id
                    else -> equippedRing = id
                }
                onToast("BFF Outfit updated")
            },
            onInviteSlot = { slot -> onToast("Invite sent for ${slot.label} slot") },
            onToast = onToast,
            onDismiss = { showBffDialog = false }
        )
    }
    giftTarget?.let { (name, avatar) ->
        ZyroGiftPanelSheet(
            receiverName = name,
            receiverAvatar = avatar,
            goldCoins = account.goldCoins,
            vipLevel = account.vipLevel.toInt(),
            onOpenRecharge = onOpenStore,
            onSendGift = { g, qty, anon ->
                val conv = conversations.firstOrNull { it.id == activeConvId }
                val targetUid = conv?.memberUids?.firstOrNull { it != account.userId }
                    ?: profiles.firstOrNull { it.displayName == name }?.userId
                    ?: ""
                if (conv != null && onSendDirectGift != null) {
                    onSendDirectGift(conv, targetUid, name, g.id, g.name, g.coinCost, qty, anon)
                } else {
                    onToast("Sent ${g.name} ×$qty to $name (+${g.charmGain * qty} Charm)!")
                }
                val isTiger = g.id.equals("g_royal_tiger", ignoreCase = true)
                privateGiftEvent = com.example.data.GiftAnimationEvent(
                    id = System.currentTimeMillis(),
                    eventId = "dm_${System.currentTimeMillis()}",
                    senderName = if (anon) "Secret Admirer" else account.displayName.ifBlank { "You" },
                    senderDpUri = if (anon) "" else account.customDpUri,
                    senderAvatar = if (anon) "🎭" else account.avatarEmoji.ifBlank { "✨" },
                    recipientName = name,
                    recipientUid = targetUid,
                    gift = com.example.data.GiftCatalogItem(
                        id = g.id,
                        name = g.name,
                        emoji = g.emoji,
                        coinCost = g.coinCost,
                        tier = if (isTiger || g.coinCost >= 10_000L) com.example.data.GiftTier.MYTHIC else com.example.data.GiftTier.LUXURY
                    ),
                    comboCount = qty,
                    rebateCoins = 0L,
                    roomPointsAdded = 0L,
                    charmAdded = g.charmGain * qty,
                    animationLevel = if (g.coinCost >= 10_000L) 4 else 3,
                    durationMs = if (isTiger) 8000L else 4200L
                )
            },
            onToast = onToast,
            onDismiss = { giftTarget = null }
        )
    }
    if (privateGiftEvent != null) {
        val dmCtx = androidx.compose.ui.platform.LocalContext.current
        PrivateChatGiftOverlay(
            event = privateGiftEvent,
            soundEnabled = com.example.data.GiftSoundPrefs.isSoundEnabled(dmCtx),
            onFinished = { privateGiftEvent = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WhatsAppChatPane(
    account: UserAccount,
    conv: ConversationDoc,
    targetFriend: FriendRecord?,
    profiles: List<PublicProfile>,
    settings: ChatSettingsState,
    messages: List<ConversationMessage>,
    rooms: List<RoomDoc>,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGift: () -> Unit,
    onOpenShop: () -> Unit,
    onJoinRoom: (RoomDoc) -> Unit,
    onSend: (String, String) -> Unit,
    onAcceptChat: () -> Unit,
    onReport: () -> Unit,
    onToast: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var draft by remember { mutableStateOf("") }
    var voiceMode by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }
    var showPlusPanel by remember { mutableStateOf(false) }
    var showBanner by remember { mutableStateOf(true) }
    var replyText by remember { mutableStateOf<String?>(null) }
    var recalledIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var msgMenuId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordSeconds = 0
            while (isRecording && recordSeconds < 60) {
                delay(1000L)
                recordSeconds += 1
            }
            if (isRecording && recordSeconds >= 60) {
                isRecording = false
                onSend("60\" ((•", "VOICE")
                onToast("Max 60s voice note sent!")
            }
        }
    }

    val bgColor = remember(settings.wallpaperId) {
        SocialCatalog.chatWallpapers.firstOrNull { it.first == settings.wallpaperId }?.third?.let { Color(it) } ?: ObsidianVoid
    }
    val bubbleContext = LocalContext.current
    val activeBubbleId = remember(account.equippedBubbleId, account.userId) {
        account.equippedBubbleId.ifBlank { BonusOfferPrefs.getActiveBubbleId(bubbleContext, account.userId) }
    }
    val bubbleStyle = remember(activeBubbleId) { resolveChatBubbleStyle(activeBubbleId) }
    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onSend("[Image shared]", "PHOTO")
    }

    val isBlocked = settings.blocked || conv.blockedByUids.isNotEmpty()
    val unrepliedDirect = conv.kind == "DIRECT" && !conv.recipientReplied && conv.initiatorUid == account.userId
    val incomingRequest = conv.kind == "DIRECT" && !conv.recipientReplied && conv.initiatorUid != account.userId
    val remaining = (3L - conv.firstContactCount).coerceAtLeast(0L)
    val lockedByLimit = unrepliedDirect && remaining == 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(bottom = 80.dp)
    ) {
        // Header
        Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Row(modifier = Modifier.weight(1f).clickable { onOpenProfile() }, verticalAlignment = Alignment.CenterVertically) {
                    UserAvatarCircle(targetFriend?.avatarEmoji ?: "💬", targetFriend?.customDpUri.orEmpty(), size = 38.dp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            settings.alias.ifBlank { if (conv.kind == "FAMILY") "${conv.title} (${conv.memberUids.size.coerceAtLeast(1)})" else conv.title },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            when {
                                isBlocked -> "Blocked — neither user can send messages"
                                lockedByLimit -> "Waiting for reply (3/3 limit)"
                                targetFriend?.activeRoomId?.isNotBlank() == true -> "In Voice Room · Tap to join"
                                else -> "Online · Ready"
                            },
                            fontSize = 10.sp,
                            color = if (isBlocked) CrimsonAlert else EmeraldPulse
                        )
                    }
                }
                IconButton(onClick = onOpenShop, modifier = Modifier.testTag("chat_bubbles_shop_button")) {
                    Icon(Icons.Filled.ChatBubble, contentDescription = "DM Bubbles Shop", tint = ChampagneGold, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("chat_settings_button")) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Chat Settings")
                }
            }
        }

        // Slim dismissible live battle banner
        if (showBanner && rooms.isNotEmpty()) {
            Surface(color = Color(0xFF3E1E68), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🔥 Live Room Battle · Come watch!", fontSize = 11.sp, color = ChampagneGold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { onJoinRoom(rooms.first()) }) { Text("Enter", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    IconButton(onClick = { showBanner = false }) { Icon(Icons.Filled.Close, contentDescription = "Dismiss banner", tint = Color.White, modifier = Modifier.size(16.dp)) }
                }
            }
        }

        if (incomingRequest && !isBlocked) {
            Surface(color = GoldContainer, modifier = Modifier.fillMaxWidth().padding(8.dp), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Add back to unlock unlimited chat.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Button(onClick = onAcceptChat, modifier = Modifier.height(48.dp)) { Text("Add Back") }
                }
            }
        }

        if (lockedByLimit && !isBlocked) {
            Surface(color = VelvetSlate, modifier = Modifier.fillMaxWidth().padding(8.dp), shape = RoundedCornerShape(12.dp)) {
                Text("3/3 messages sent to a non-friend. Wait until they add you back.", color = RoseQuartz, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item { EmptyHintCard("Say salam! Supports text, voice notes, stickers, gifts, room & game invites.") }
            }
            items(messages, key = { it.id }) { msg ->
                val mine = msg.senderUid == account.userId
                val recalled = msg.id in recalledIds
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start, verticalAlignment = Alignment.Bottom) {
                    if (!mine) {
                        UserAvatarCircle(targetFriend?.avatarEmoji ?: "✨", targetFriend?.customDpUri.orEmpty(), size = 28.dp, modifier = Modifier.clickable { onOpenProfile() })
                        Spacer(Modifier.width(6.dp))
                    }
                    Box {
                        val isGift = msg.mediaType == "GIFT"
                        val senderEquippedBubbleId = if (mine) {
                            activeBubbleId
                        } else {
                            profiles.firstOrNull { it.userId == msg.senderUid }?.equippedBubbleId.orEmpty()
                        }
                        val activeMsgBubbleStyle = remember(senderEquippedBubbleId) {
                            if (mine) bubbleStyle else resolveChatBubbleStyle(senderEquippedBubbleId)
                        }
                        val useStylishBubble = !isGift && activeMsgBubbleStyle.isStylish
                        val bubbleShape = when {
                            isGift -> RoundedCornerShape(16.dp)
                            mine -> activeMsgBubbleStyle.outgoingShape
                            else -> activeMsgBubbleStyle.incomingShape
                        }
                        val bubbleModifier = Modifier
                            .widthIn(max = 268.dp)
                            .clip(bubbleShape)
                            .let { mod ->
                                if (useStylishBubble) mod.background(activeMsgBubbleStyle.bgBrush, bubbleShape)
                                else mod
                            }
                            .combinedClickable(onClick = {}, onLongClick = { msgMenuId = msg.id })
                        Surface(
                            color = when {
                                isGift -> Color(0xFF3A1B59)
                                useStylishBubble -> Color.Transparent
                                mine -> Color(0xFF2563EB)
                                else -> Color(0xFF2B2248)
                            },
                            shape = bubbleShape,
                            border = when {
                                isGift -> BorderStroke(1.dp, ChampagneGold.copy(0.65f))
                                useStylishBubble -> BorderStroke(1.4.dp, activeMsgBubbleStyle.borderColor)
                                else -> null
                            },
                            modifier = bubbleModifier
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (!mine && conv.kind != "DIRECT") {
                                    Text(msg.senderName, fontSize = 10.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                }
                                if (useStylishBubble && activeMsgBubbleStyle.badgeIcon.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(activeMsgBubbleStyle.badgeIcon, fontSize = 10.sp)
                                        Text(
                                            activeMsgBubbleStyle.label,
                                            fontSize = 9.sp,
                                            color = activeMsgBubbleStyle.tickColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                when {
                                    recalled -> Text("Message recalled", fontSize = 12.sp, color = Color.White.copy(0.6f))
                                    msg.mediaType == "VOICE" -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play voice note", tint = Color.White, modifier = Modifier.size(18.dp))
                                        Text(msg.text.ifBlank { "7\" ((•" }, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    msg.mediaType == "GIFT" -> {
                                        val giftIdMatch = Regex("^\\[([^\\]]+)]\\s*").find(msg.text)
                                        val giftIdParsed = giftIdMatch?.groupValues?.getOrNull(1).orEmpty()
                                        val displayText = if (giftIdMatch != null) msg.text.removeRange(giftIdMatch.range) else msg.text
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            RealisticGiftVisual(
                                                giftId = giftIdParsed.ifBlank { "g_love_kettle" },
                                                giftName = displayText,
                                                size = 44.dp,
                                                selected = true,
                                                accent = ChampagneGold
                                            )
                                            Text(displayText, color = ChampagneGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    msg.text.startsWith("↪ ") && msg.text.contains("\n") -> {
                                        val parts = msg.text.split("\n", limit = 2)
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.24f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
                                        ) {
                                            Text(
                                                parts[0].removePrefix("↪ ").trim(),
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.78f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(parts.getOrElse(1) { "" }, color = if (useStylishBubble) activeMsgBubbleStyle.textColor else Color.White, fontSize = 14.sp)
                                    }
                                    else -> Text(msg.text, color = if (useStylishBubble) activeMsgBubbleStyle.textColor else Color.White, fontSize = 14.sp)
                                }
                                if (mine && !recalled) {
                                    Text("✓✓", fontSize = 9.sp, color = if (useStylishBubble) activeMsgBubbleStyle.tickColor else Color(0xFF93C5FD), modifier = Modifier.align(Alignment.End))
                                }
                            }
                        }
                        DropdownMenu(expanded = msgMenuId == msg.id, onDismissRequest = { msgMenuId = null }) {
                            DropdownMenuItem(text = { Text("Copy") }, onClick = { clipboard.setText(AnnotatedString(msg.text)); msgMenuId = null; onToast("Copied") })
                            DropdownMenuItem(text = { Text("Reply") }, onClick = { replyText = msg.text; msgMenuId = null })
                            DropdownMenuItem(text = { Text("Forward") }, onClick = { msgMenuId = null; onToast("Select a chat to forward") })
                            if (mine) {
                                DropdownMenuItem(text = { Text("Recall (2m)") }, onClick = { recalledIds = recalledIds + msg.id; msgMenuId = null })
                            }
                        }
                    }
                    if (mine) {
                        Spacer(Modifier.width(6.dp))
                        UserAvatarCircle(account.avatarEmoji, account.customDpUri, size = 28.dp)
                    }
                }
            }
        }

        // Reply indicator
        replyText?.let { r ->
            Surface(color = VelvetSlate, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Replying to: $r", fontSize = 11.sp, color = ElectricCyan, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    IconButton(onClick = { replyText = null }) { Icon(Icons.Filled.Close, contentDescription = "Cancel reply", modifier = Modifier.size(16.dp)) }
                }
            }
        }

        // 7-Tool + Attachment Panel (Video Part 3: Album, Camera, Private Photos, Games, Red Packet, Contact Card, Voice Chat)
        if (showPlusPanel) {
            val plusTools = listOf(
                Triple("🖼️", "Album") {
                    mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    showPlusPanel = false
                },
                Triple("📷", "Camera") {
                    onSend("[Photo captured]", "PHOTO")
                    showPlusPanel = false
                },
                Triple("🎭", "Private Photos") {
                    onSend("[Private Photo · View once]", "PHOTO")
                    showPlusPanel = false
                },
                Triple("🎮", "Games") {
                    if (settings.blockGameInvites) onToast("Game invites are blocked for this chat.")
                    else onSend("[Game Invite] Challenge me in Star Deck!", "SYSTEM")
                    showPlusPanel = false
                },
                Triple("🧧", "Red Packet") {
                    onToast("Open any Voice Room and tap the Red Packet button to send real Gold Red Packets!")
                    showPlusPanel = false
                },
                Triple("🪪", "Contact Card") {
                    onSend("[Contact Card] ${account.displayName} · ID: ${account.zyroId}", "SYSTEM")
                    showPlusPanel = false
                },
                Triple("🎙️", "Voice Chat") {
                    val r = rooms.firstOrNull()
                    onSend(if (r != null) "[Voice Room] Join me in ${r.title} (${r.id.take(6)})" else "[Voice Room] Come join Voice Chat!", "SYSTEM")
                    showPlusPanel = false
                }
            )
            Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    plusTools.chunked(4).forEach { rowTools ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowTools.forEach { (emoji, lbl, act) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { act() }
                                        .padding(vertical = 4.dp)
                                        .testTag("chat_plus_${lbl.lowercase().replace(" ", "_")}")
                                ) {
                                    Box(
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(VelvetSlate),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 22.sp)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(lbl, fontSize = 10.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            repeat(4 - rowTools.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        // Bottom input bar
        Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { voiceMode = !voiceMode; isRecording = false }, enabled = !isBlocked) {
                    Icon(if (voiceMode) Icons.Filled.ChatBubble else Icons.Filled.Mic, contentDescription = "Toggle voice mode", tint = ElectricCyan)
                }
                if (voiceMode) {
                    Surface(
                        color = if (isRecording) RoseQuartz else VelvetSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isRecording) Color.White else ElectricCyan.copy(0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .pointerInput(isBlocked, lockedByLimit) {
                                if (!isBlocked && !lockedByLimit) {
                                    detectTapGestures(
                                        onPress = {
                                            isRecording = true
                                            val startMs = System.currentTimeMillis()
                                            tryAwaitRelease()
                                            if (isRecording) {
                                                isRecording = false
                                                val secs = (((System.currentTimeMillis() - startMs) / 1000L).toInt()).coerceIn(1, 60)
                                                onSend("$secs\" ((•", "VOICE")
                                            }
                                        }
                                    )
                                }
                            }
                            .testTag("hold_to_speak_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text(
                                if (isRecording) "RECORDING ${"%02d".format(recordSeconds)}s / 60s · RELEASE TO SEND"
                                else if (isBlocked) "Blocked"
                                else "HOLD TO SPEAK (MAX 60s)",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text(if (isBlocked) "Blocked — cannot send" else if (lockedByLimit) "Waiting for reply..." else "Message...") },
                        singleLine = true,
                        enabled = !isBlocked && !lockedByLimit,
                        modifier = Modifier.weight(1f)
                    )
                }
                IconButton(onClick = onOpenGift, enabled = !isBlocked) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = "Send gift", tint = Color(0xFFEC4899))
                }
                if (draft.isBlank() || voiceMode) {
                    IconButton(onClick = { showPlusPanel = !showPlusPanel }, enabled = !isBlocked) {
                        Icon(Icons.Filled.Add, contentDescription = "More attachments", tint = ChampagneGold)
                    }
                } else {
                    IconButton(onClick = {
                        val payload = if (replyText != null) "↪ ${replyText}\n$draft" else draft
                        onSend(payload, "TEXT")
                        draft = ""
                        replyText = null
                    }, enabled = !isBlocked && !lockedByLimit) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = ChampagneGold)
                    }
                }
            }
        }
    }
}

private fun formatSmartTime(ms: Long?): String {
    if (ms == null) return "Now"
    val now = System.currentTimeMillis()
    val diff = now - ms
    return when {
        diff < 24 * 3600_000L -> SimpleDateFormat("HH:mm", Locale.US).format(Date(ms))
        diff < 48 * 3600_000L -> "Yesterday"
        diff < 7 * 24 * 3600_000L -> SimpleDateFormat("EEE", Locale.US).format(Date(ms))
        else -> SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(ms))
    }
}
