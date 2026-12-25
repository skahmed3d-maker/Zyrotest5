package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.FriendRecord
import com.example.data.FriendRequestItem
import com.example.data.GroupChatItem
import com.example.data.PublicProfile
import com.example.data.UserAccount
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FriendsListScreen(
    account: UserAccount,
    friends: List<FriendRecord>,
    friendRequests: List<FriendRequestItem>,
    groups: List<GroupChatItem>,
    onBack: () -> Unit,
    onOpenAddFriends: () -> Unit,
    onOpenFriendProfile: (FriendRecord) -> Unit,
    onChatFriend: (FriendRecord) -> Unit,
    onSendGiftToFriend: (FriendRecord) -> Unit,
    onChangeAlias: (String, String) -> Unit,
    onDeleteFriend: (String) -> Unit,
    onAcceptRequest: (FriendRequestItem) -> Unit,
    onRejectRequest: (FriendRequestItem) -> Unit,
    onOpenGroup: (GroupChatItem) -> Unit,
    onDeleteGroup: (String) -> Unit,
    onCreateGroup: () -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler { onBack() }
    var tabIdx by remember { mutableIntStateOf(0) }
    var editMode by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showNewFriendsDialog by remember { mutableStateOf(false) }
    var aliasTarget by remember { mutableStateOf<FriendRecord?>(null) }
    var menuForUid by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val incomingCount = remember(friendRequests) { friendRequests.count { it.incoming && it.status == "PENDING" } }
    val filteredFriends = remember(friends, query) {
        val q = query.trim().lowercase()
        val list = if (q.isEmpty()) friends else friends.filter {
            it.shownName.lowercase().contains(q) || it.displayName.lowercase().contains(q) || it.zyroId.lowercase().contains(q)
        }
        list.sortedBy { it.shownName.uppercase() }
    }
    val grouped = remember(filteredFriends) {
        filteredFriends.groupBy { f ->
            val first = f.shownName.trim().firstOrNull()?.uppercaseChar()
            if (first != null && first in 'A'..'Z') first.toString() else "#"
        }.toSortedMap(compareBy { if (it == "#") "ZZZ" else it })
    }
    val sectionIndices = remember(grouped) {
        val map = mutableMapOf<String, Int>()
        var idx = 2 // search + New Friends row
        grouped.forEach { (letter, list) ->
            map[letter] = idx
            idx += 1 + list.size
        }
        map
    }
    val alphaBar = remember { ('A'..'Z').map { it.toString() } + "#" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Header
        Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("friends_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = if (tabIdx == 0) "Friends" else "Group Chat",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { editMode = !editMode }, modifier = Modifier.testTag("friends_edit_button")) {
                    Text(if (editMode) "Done" else "Edit", color = ChampagneGold, fontWeight = FontWeight.Bold)
                }
            }
        }

        TabRow(selectedTabIndex = tabIdx, containerColor = MidnightSurface, contentColor = ChampagneGold) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("Friends (${friends.size})") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("Group Chat (${groups.size})") })
        }

        if (tabIdx == 0) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 16.dp, end = 28.dp, top = 12.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Search Nickname or ID") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("friends_search_input")
                        )
                    }
                    item {
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (incomingCount > 0) RoseQuartz else SubtleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showNewFriendsDialog = true }
                                .testTag("new_friends_row")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(RoseQuartz.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = "New Friends", tint = RoseQuartz)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("New Friends", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        if (incomingCount > 0) "$incomingCount incoming friend request(s)" else "View requests & sent invites",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (incomingCount > 0) {
                                    Surface(color = RoseQuartz, shape = CircleShape) {
                                        Text(
                                            "$incomingCount",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (filteredFriends.isEmpty()) {
                        item {
                            Surface(
                                color = MidnightSurface,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("🤝", fontSize = 44.sp)
                                    Text("No friends yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Find people by their numeric ZYRO ID, QR code, or invite link.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = onOpenAddFriends,
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                        modifier = Modifier.height(48.dp).testTag("empty_add_friend_button")
                                    ) {
                                        Icon(Icons.Filled.PersonAdd, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Add Friend", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        grouped.forEach { (letter, list) ->
                            item(key = "hdr_$letter") {
                                Text(
                                    letter,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                                )
                            }
                            items(list, key = { it.userId }) { friend ->
                                Box {
                                    Surface(
                                        color = MidnightSurface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, SubtleBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .combinedClickable(
                                                onClick = { onOpenFriendProfile(friend) },
                                                onLongClick = { menuForUid = friend.userId }
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val friendFrameStyle = resolveFrameVisualStyle(
                                                frameId = friend.equippedFrameId,
                                                crown = false,
                                                isVip = friend.isVip,
                                                isAdminOrCoLeader = false
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .padding(horizontal = if (friendFrameStyle != FrameVisualStyle.NONE) 6.dp else 0.dp)
                                                    .size(46.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                UserAvatarCircle(
                                                    avatarEmoji = friend.avatarEmoji,
                                                    customDpUri = friend.customDpUri,
                                                    size = 46.dp,
                                                    borderColor = if (friend.isVip) RoseQuartz else ElectricCyan
                                                )
                                                if (friendFrameStyle != FrameVisualStyle.NONE) {
                                                    SeatFrameOverlay(style = friendFrameStyle, size = 46.dp)
                                                }
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        friend.shownName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = if (friend.isVip) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (friend.isVip) {
                                                        Surface(color = RoseQuartz.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                                            Text("VIP ${friend.vipLevel}", fontSize = 9.sp, color = RoseQuartz, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                                        }
                                                    }
                                                }
                                                Text(
                                                    "ID: ${friend.zyroId} · Lv.${friend.level}${if (friend.online) " · Online" else ""}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (friend.online) EmeraldPulse else TextMuted
                                                )
                                            }
                                            if (editMode) {
                                                IconButton(onClick = { onDeleteFriend(friend.userId) }) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Delete friend", tint = CrimsonAlert)
                                                }
                                            } else {
                                                TextButton(onClick = { onChatFriend(friend) }) {
                                                    Text("Chat", color = ElectricCyan, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                    DropdownMenu(expanded = menuForUid == friend.userId, onDismissRequest = { menuForUid = null }) {
                                        DropdownMenuItem(text = { Text("Chat") }, onClick = { menuForUid = null; onChatFriend(friend) })
                                        DropdownMenuItem(text = { Text("Send Gift") }, onClick = { menuForUid = null; onSendGiftToFriend(friend) })
                                        DropdownMenuItem(text = { Text("Change Alias") }, onClick = { menuForUid = null; aliasTarget = friend })
                                        DropdownMenuItem(text = { Text("Delete Friend", color = CrimsonAlert) }, onClick = { menuForUid = null; onDeleteFriend(friend.userId) })
                                    }
                                }
                            }
                        }
                    }
                }
                // A-Z quick scroll index
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    alphaBar.forEach { ch ->
                        val enabled = sectionIndices.containsKey(ch)
                        Text(
                            text = ch,
                            fontSize = 9.sp,
                            fontWeight = if (enabled) FontWeight.ExtraBold else FontWeight.Normal,
                            color = if (enabled) ChampagneGold else TextMuted.copy(alpha = 0.45f),
                            modifier = Modifier
                                .clickable(enabled = enabled) {
                                    sectionIndices[ch]?.let { target ->
                                        scope.launch { listState.animateScrollToItem(target) }
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Button(
                        onClick = onCreateGroup,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Create Group Chat", fontWeight = FontWeight.Bold)
                    }
                }
                if (groups.isEmpty()) {
                    item { EmptyHintCard("No group chats yet. Create one or search by group ID from the + menu.") }
                } else {
                    items(groups, key = { it.id }) { grp ->
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth().clickable { onOpenGroup(grp) }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(46.dp).clip(CircleShape).background(VelvetSlate),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(grp.avatarEmoji, fontSize = 22.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(grp.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("ID: ${grp.groupCode} · ${grp.memberCount} members", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                }
                                if (editMode) {
                                    IconButton(onClick = { onDeleteGroup(grp.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete group", tint = CrimsonAlert)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFriendsDialog) {
        NewFriendsDialog(
            requests = friendRequests,
            onAccept = onAcceptRequest,
            onReject = onRejectRequest,
            onDismiss = { showNewFriendsDialog = false }
        )
    }

    aliasTarget?.let { target ->
        var aliasText by remember(target.userId) { mutableStateOf(target.alias) }
        AlertDialog(
            onDismissRequest = { aliasTarget = null },
            containerColor = MidnightSurface,
            title = { Text("Change Alias") },
            text = {
                OutlinedTextField(
                    value = aliasText,
                    onValueChange = { if (it.length <= 24) aliasText = it },
                    label = { Text("Private nickname for ${target.displayName}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onChangeAlias(target.userId, aliasText.trim())
                    aliasTarget = null
                    onToast("Alias updated")
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { aliasTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun NewFriendsDialog(
    requests: List<FriendRequestItem>,
    onAccept: (FriendRequestItem) -> Unit,
    onReject: (FriendRequestItem) -> Unit,
    onDismiss: () -> Unit
) {
    val incoming = requests.filter { it.incoming }
    val sent = requests.filter { !it.incoming }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = { Text("New Friends") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Incoming Requests", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                if (incoming.isEmpty()) {
                    Text("No incoming friend requests.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    incoming.forEach { req ->
                        Surface(color = VelvetSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(req.fromAvatar, fontSize = 24.sp)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.fromName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(req.message.ifBlank { "ID: ${req.fromZyroId}" }, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                                }
                                if (req.status == "PENDING") {
                                    IconButton(onClick = { onAccept(req) }) {
                                        Icon(Icons.Filled.Check, contentDescription = "Accept", tint = EmeraldPulse)
                                    }
                                    IconButton(onClick = { onReject(req) }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Reject", tint = CrimsonAlert)
                                    }
                                } else {
                                    Text(req.status, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }
                Text("Sent (Pending)", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                if (sent.isEmpty()) {
                    Text("No sent requests.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    sent.forEach { req ->
                        Text("• ${req.toName} (${req.toZyroId}) — ${req.status}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun AddFriendsScreen(
    account: UserAccount,
    profiles: List<PublicProfile>,
    friends: List<FriendRecord>,
    blockedUids: Set<String>,
    onBack: () -> Unit,
    onOpenProfile: (PublicProfile) -> Unit = {},
    onSendFriendRequest: (PublicProfile, String) -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var searchId by remember { mutableStateOf("") }
    var searchSubmitted by remember { mutableStateOf(false) }
    var shortNote by remember { mutableStateOf("Hi, let's connect on ZYRO!") }
    var showMyQr by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) showScanner = true
        else onToast("Camera permission needed to scan QR codes. You can enter a ZYRO ID manually.")
    }

    val matchedProfile = remember(searchId, profiles, searchSubmitted) {
        val q = searchId.trim().uppercase()
        if (!searchSubmitted || q.isEmpty()) null
        else profiles.firstOrNull {
            it.zyroId.equals(q, ignoreCase = true) ||
                it.zyroId.filter { c -> c.isDigit() } == q.filter { c -> c.isDigit() } && q.any { c -> c.isDigit() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text("Add Friends", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchId,
                    onValueChange = { searchId = it; searchSubmitted = false },
                    placeholder = { Text("Search User ID (e.g. Z104829)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search User ID") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("add_friend_search_input")
                )
                Button(
                    onClick = {
                        searchSubmitted = true
                        val q = searchId.trim().uppercase()
                        val digits = q.filter { it.isDigit() }
                        val found = if (q.isEmpty()) null else profiles.firstOrNull {
                            it.zyroId.equals(q, ignoreCase = true) ||
                                (digits.isNotEmpty() && it.zyroId.filter { c -> c.isDigit() } == digits)
                        }
                        if (found != null) {
                            onOpenProfile(found)
                        } else if (q.isNotEmpty()) {
                            onToast("No ZYRO user found for ID '${searchId.trim()}'")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                    modifier = Modifier.height(54.dp).testTag("add_friend_search_submit_btn")
                ) { Text("Search", fontWeight = FontWeight.Bold) }
            }

            // Own ID with copy icon
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("My ZYRO ID: ${account.zyroId}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(account.zyroId))
                        onToast("Copied ID: ${account.zyroId}")
                    }
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy my ID", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                }
            }

            // 3 Round Quick Action Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(
                    Triple(Icons.Filled.QrCode2, "My QR Code") { showMyQr = true },
                    Triple(Icons.Filled.QrCodeScanner, "Scan to add") {
                        cameraLauncher.launch(android.Manifest.permission.CAMERA)
                    },
                    Triple(Icons.Filled.Share, "Invite Friends") {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Join me on ZYRO Voice Rooms! Search my ID: ${account.zyroId}")
                        }
                        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Invite to ZYRO")) }
                    }
                ).forEach { (icon, label, action) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { action() }.padding(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(ChampagneGold.copy(alpha = 0.25f), ElectricCyan.copy(alpha = 0.2f))))
                                .border(1.dp, ChampagneGold.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = label, tint = ChampagneGold, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (searchSubmitted) {
                if (matchedProfile == null) {
                    Surface(color = MidnightSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "No ZYRO user found for ID '${searchId.trim()}'. Check the digits and try again.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    val isSelf = matchedProfile.zyroId.equals(account.zyroId, ignoreCase = true) || matchedProfile.userId == account.userId
                    val isAlreadyFriend = friends.any { it.userId == matchedProfile.userId || it.zyroId == matchedProfile.zyroId }
                    val isBlocked = matchedProfile.userId in blockedUids
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UserAvatarCircle(matchedProfile.avatarEmoji, matchedProfile.customDpUri, size = 56.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(matchedProfile.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("ID: ${matchedProfile.zyroId} · ${matchedProfile.idBadge} · ${matchedProfile.country}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                }
                            }
                            if (!isSelf && !isAlreadyFriend && !isBlocked) {
                                OutlinedTextField(
                                    value = shortNote,
                                    onValueChange = { if (it.length <= 80) shortNote = it },
                                    label = { Text("Optional greeting message") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Button(
                                onClick = {
                                    when {
                                        isSelf -> onToast("You cannot add yourself.")
                                        isBlocked -> onToast("Blocked users cannot receive or send friend requests.")
                                        isAlreadyFriend -> onToast("Already in your Friends list.")
                                        else -> {
                                            onSendFriendRequest(matchedProfile, shortNote)
                                            onToast("Friend request sent to ${matchedProfile.displayName}")
                                        }
                                    }
                                },
                                enabled = !isSelf && !isAlreadyFriend && !isBlocked,
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(
                                    when {
                                        isSelf -> "This is You"
                                        isBlocked -> "Blocked User"
                                        isAlreadyFriend -> "Already Friends"
                                        else -> "Add Friend"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMyQr) {
        AlertDialog(
            onDismissRequest = { showMyQr = false },
            containerColor = MidnightSurface,
            title = { Text("My ZYRO QR Code", color = ChampagneGold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.size(180.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.QrCode2, contentDescription = "Personal ZYRO QR", tint = Color(0xFF160B30), modifier = Modifier.size(144.dp))
                        }
                    }
                    Text(account.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("ID: ${account.zyroId}", color = ElectricCyan, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Add me on ZYRO! My ID is ${account.zyroId} (zyro://user/${account.zyroId})")
                    }
                    runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share ZYRO QR")) }
                    showMyQr = false
                }) { Text("Save / Share") }
            },
            dismissButton = { TextButton(onClick = { showMyQr = false }) { Text("Close") } }
        )
    }

    if (showScanner) {
        var scannedCode by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showScanner = false },
            containerColor = MidnightSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = ElectricCyan)
                    Text("Scan ZYRO QR")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Camera preview active. Align a profile or group QR code, or paste the scanned ZYRO code below:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = scannedCode,
                        onValueChange = { scannedCode = it },
                        label = { Text("ZYRO ID or Group Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (scannedCode.isNotBlank()) {
                        searchId = scannedCode.trim().removePrefix("zyro://user/")
                        searchSubmitted = true
                    }
                    showScanner = false
                }) { Text("Lookup") }
            },
            dismissButton = { TextButton(onClick = { showScanner = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun SearchGroupDialog(
    groups: List<GroupChatItem>,
    onJoinGroup: (GroupChatItem) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query, groups) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) groups else groups.filter { it.name.lowercase().contains(q) || it.groupCode.lowercase().contains(q) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = { Text("Search Group") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Group name or ID") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (results.isEmpty()) {
                    Text("No matching groups found.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    results.take(5).forEach { grp ->
                        Surface(color = VelvetSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(grp.avatarEmoji, fontSize = 22.sp)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(grp.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${grp.groupCode} · ${grp.memberCount} members", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                }
                                TextButton(onClick = { onJoinGroup(grp); onDismiss() }) {
                                    Text("Join", color = ChampagneGold, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun CreateGroupDialog(
    friends: List<FriendRecord>,
    onCreate: (name: String, avatar: String, memberUids: List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf("🎙️") }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    val emojis = listOf("🎙️", "🔥", "👑", "🎮", "💎", "🎵")

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Create Group Chat", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ChampagneGold)
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Group Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    emojis.forEach { em ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (avatar == em) ChampagneGold.copy(alpha = 0.28f) else VelvetSlate)
                                .clickable { avatar = em },
                            contentAlignment = Alignment.Center
                        ) { Text(em, fontSize = 20.sp) }
                    }
                }
                Text("Select Friends (${selected.size})", style = MaterialTheme.typography.titleSmall)
                if (friends.isEmpty()) {
                    Text("Add friends first to invite them into the group.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        friends.take(6).forEach { f ->
                            val checked = f.userId in selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selected = if (checked) selected - f.userId else selected + f.userId
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = {
                                    selected = if (it) selected + f.userId else selected - f.userId
                                })
                                Text("${f.avatarEmoji} ${f.shownName}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            onCreate(name.trim(), avatar, selected.toList())
                            onDismiss()
                        },
                        enabled = name.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid)
                    ) { Text("Create Group", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
