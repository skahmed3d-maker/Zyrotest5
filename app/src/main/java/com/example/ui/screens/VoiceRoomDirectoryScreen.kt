package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceRoomDirectoryScreen(
    account: UserAccount,
    rooms: List<RoomDoc>,
    relatedRoomIds: Set<String>,
    followedRoomIds: Set<String>,
    onJoinRoom: (RoomDoc) -> Unit,
    onToggleFollow: (String) -> Unit,
    onCreateRoom: (title: String, announcement: String, category: String, permanent: Boolean) -> Unit,
    isAppOwner: Boolean = false
) {
    var topTab by remember { mutableStateOf("All") } // Related, All
    var relatedSubTab by remember { mutableStateOf("Recents") } // Recents, I joined, Following
    var selectedCategoryChip by remember { mutableStateOf("All") } // All, Friends, Music, Video, Auction
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateChoiceDialog by remember { mutableStateOf(false) }
    var createPermanentMode by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var offlineRoomPrompt by remember { mutableStateOf<RoomDoc?>(null) }
    var passwordPromptRoom by remember { mutableStateOf<RoomDoc?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val relatedSubTabs = listOf("Recents", "I joined", "Following")
    val categoryChips = listOf("All", "Friends", "Music", "Video", "Auction")
    val myAdvancedRoom = remember(rooms, account.userId) {
        rooms.firstOrNull { it.ownerUid == account.userId && it.permanent }
    }
    val hasExistingAdvanceRoom = myAdvancedRoom != null
    val liveOtherRooms = remember(rooms) {
        rooms.filter { r -> ZyroCatalog.isRoomLive(r) }
    }

    val filteredRooms = remember(topTab, relatedSubTab, selectedCategoryChip, searchQuery, rooms, relatedRoomIds, followedRoomIds, account.userId) {
        // Permanent Advanced Rooms remain visible even when offline; Temporary rooms disappear when owner leaves.
        val visibleRooms = rooms.filter { it.permanent || ZyroCatalog.isRoomLive(it) }
        val base = if (topTab == "Related") {
            when (relatedSubTab) {
                "Following" -> visibleRooms.filter { it.permanent && it.id in followedRoomIds }
                "I joined" -> visibleRooms.filter { it.id in relatedRoomIds || it.ownerUid == account.userId }
                else -> visibleRooms.filter { it.id in relatedRoomIds }
            }
        } else {
            visibleRooms
        }
        val byCategory = when (selectedCategoryChip) {
            "Friends" -> base.filter { it.category == "VOICE" }
            "Music" -> base.filter { it.category == "VOICE" || it.musicPlaying }
            "Video" -> base.filter { it.category == "VIDEO" }
            "Auction" -> base.filter { it.category == "ACTION" }
            else -> base
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) byCategory
        else byCategory.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = ObsidianVoid,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateChoiceDialog = true },
                containerColor = ChampagneGold,
                contentColor = ObsidianVoid,
                modifier = Modifier
                    .padding(bottom = 84.dp)
                    .testTag("create_room_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create or enter room")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf("Related", "All").forEach { tab ->
                                val active = topTab == tab
                                Column(
                                    modifier = Modifier
                                        .clickable { topTab = tab }
                                        .padding(vertical = 4.dp)
                                        .testTag("room_top_tab_${tab.lowercase()}"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        tab,
                                        style = if (active) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                                        color = if (active) ChampagneGold else TextSecondary,
                                        fontWeight = if (active) FontWeight.Black else FontWeight.Medium
                                    )
                                    if (active) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .width(24.dp)
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(ChampagneGold)
                                        )
                                    }
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showSearch = !showSearch },
                                modifier = Modifier.testTag("room_directory_search_btn")
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = "Search rooms", tint = TextPrimary)
                            }
                            IconButton(
                                onClick = { showCreateChoiceDialog = true },
                                modifier = Modifier.testTag("room_directory_header_add_btn")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Create or enter room", tint = ChampagneGold)
                            }
                        }
                    }
                    if (showSearch) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search room title or ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("room_directory_search_input")
                        )
                    }
                }
            }

            // Prominent Your Advanced Room card (shown even when offline so owner can re-enter anytime)
            if (myAdvancedRoom != null) {
                item {
                    val myRoomLive = ZyroCatalog.isRoomLive(myAdvancedRoom)
                    val myDpUri = myAdvancedRoom.roomDpUri.ifBlank { myAdvancedRoom.ownerDpUri }
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.5.dp,
                                Brush.linearGradient(listOf(ChampagneGold, ElectricCyan)),
                                MaterialTheme.shapes.extraLarge
                            )
                            .clip(MaterialTheme.shapes.extraLarge)
                            .background(Brush.linearGradient(listOf(GoldContainer, MidnightSurface)))
                            .clickable { onJoinRoom(myAdvancedRoom) }
                            .testTag("my_advanced_room_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.5.dp, ChampagneGold, RoundedCornerShape(16.dp))
                                    .background(MidnightSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    myDpUri.isNotBlank() -> AsyncImage(
                                        model = myDpUri,
                                        contentDescription = "${myAdvancedRoom.title} DP",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    myAdvancedRoom.roomDpEmoji.isNotBlank() -> Text(
                                        myAdvancedRoom.roomDpEmoji,
                                        fontSize = 26.sp
                                    )
                                    else -> Icon(
                                        Icons.Filled.Star,
                                        contentDescription = "Your Advanced Room",
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "MY ADVANCED ROOM · LV.${myAdvancedRoom.level}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (myRoomLive) EmeraldPulse else TextSecondary)
                                    )
                                }
                                Text(
                                    myAdvancedRoom.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Permanent · ${myAdvancedRoom.points} pts · ${if (myRoomLive) "LIVE" else "Offline — tap to open"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (myRoomLive) EmeraldPulse else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = ElectricCyan.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    "Enter",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Related Sub-tabs (Recents / I joined / Following)
            if (topTab == "Related") {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(relatedSubTabs) { sub ->
                            FilterChip(
                                selected = relatedSubTab == sub,
                                onClick = { relatedSubTab = sub },
                                label = { Text(sub) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold.copy(alpha = 0.22f),
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }
                }
            }

            // Category Filter Chips (All / Friends / Music / Video / Auction)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categoryChips) { chip ->
                        FilterChip(
                            selected = selectedCategoryChip == chip,
                            onClick = { selectedCategoryChip = chip },
                            label = { Text(chip) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan
                            )
                        )
                    }
                }
            }

            if (filteredRooms.isEmpty()) {
                item {
                    EmptyHintCard(
                        when {
                            searchQuery.isNotBlank() -> "No rooms match \"$searchQuery\"."
                            topTab == "Related" && relatedSubTab == "Following" -> "You haven't followed any rooms yet. Tap the heart on a room card."
                            topTab == "Related" -> "Rooms you visit appear here automatically."
                            else -> "No live rooms in $selectedCategoryChip yet. Tap + to launch a room."
                        }
                    )
                }
            } else {
                items(filteredRooms, key = { it.id }) { room ->
                    val isOffline = !ZyroCatalog.isRoomLive(room)
                    RoomDirectoryCard(
                        room = room,
                        isOffline = isOffline,
                        isFollowing = room.id in followedRoomIds,
                        onJoin = {
                            val isOwnerOrAdmin = isAppOwner || ZyroCatalog.isRoomModerator(room, account.userId)
                            if (room.passwordEnabled && room.passwordPin.length == 4 && !isOwnerOrAdmin) {
                                passwordError = null
                                passwordPromptRoom = room
                            } else if (isOffline && !isOwnerOrAdmin) {
                                offlineRoomPrompt = room
                            } else {
                                onJoinRoom(room)
                            }
                        },
                        onToggleFollow = { onToggleFollow(room.id) }
                    )
                }
                item {
                    Text(
                        "No more~",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }

    if (showCreateChoiceDialog) {
        AlertDialog(
            onDismissRequest = { showCreateChoiceDialog = false },
            containerColor = MidnightSurface,
            title = {
                Text(
                    "Voice Room",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = GoldContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showCreateChoiceDialog = false
                                if (myAdvancedRoom != null) {
                                    onJoinRoom(myAdvancedRoom)
                                } else {
                                    createPermanentMode = true
                                    showCreateDialog = true
                                }
                            }
                            .testTag("choice_advanced_room_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ChampagneGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = "Advanced Room",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    if (myAdvancedRoom != null) "Enter Advanced Room" else "Create Advanced Room",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    if (myAdvancedRoom != null) {
                                        "${myAdvancedRoom.title} · Lv.${myAdvancedRoom.level} · Permanent"
                                    } else {
                                        "Permanent · ${ZyroCatalog.ADVANCED_ROOM_COST} Gold · Levels, Admins, Co-Leader, Guest Seats & Follow"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Surface(
                        color = VelvetSlate,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showCreateChoiceDialog = false
                                createPermanentMode = false
                                showCreateDialog = true
                            }
                            .testTag("choice_temporary_room_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElectricCyan.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Mic,
                                    contentDescription = "Temporary Room",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "Create Temporary Room",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    "Free · Owner only · No levels, admins or follow · Deletes when owner leaves",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCreateChoiceDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showCreateDialog) {
        var title by remember(showCreateDialog) { mutableStateOf("") }
        var announcement by remember(showCreateDialog) { mutableStateOf("") }
        var category by remember(showCreateDialog) { mutableStateOf("VOICE") }
        var permanent by remember(showCreateDialog, createPermanentMode, hasExistingAdvanceRoom) {
            mutableStateOf(createPermanentMode && !hasExistingAdvanceRoom)
        }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = MidnightSurface,
            title = {
                Text(
                    if (permanent && !hasExistingAdvanceRoom) "Create Advanced Room" else "Create Temporary Room",
                    color = if (permanent && !hasExistingAdvanceRoom) ChampagneGold else ElectricCyan,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 60) title = it },
                        label = { Text("Room Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("create_room_title_input")
                    )
                    OutlinedTextField(
                        value = announcement,
                        onValueChange = { if (it.length <= 240) announcement = it },
                        label = { Text("Activity / Announcement") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Room Layout", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("VOICE" to "Standard", "ACTION" to "Action", "VIDEO" to "Video", "GAME" to "Game").forEach { (key, label) ->
                            FilterChip(
                                selected = category == key,
                                onClick = { category = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    if (!hasExistingAdvanceRoom) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (permanent) "Permanent Advanced Room" else "Temporary Room",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (permanent) ChampagneGold else ElectricCyan
                                )
                                Text(
                                    if (permanent) "Stays saved forever · ${ZyroCatalog.ADVANCED_ROOM_COST} Gold · Levels, Admins, Co-Leader & Guest Seats"
                                    else "Free · Owner only · Auto-closes & disappears when owner leaves",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(checked = permanent, onCheckedChange = { permanent = it })
                        }
                    } else {
                        Text(
                            "Temporary Room · Free · Owner only · Auto-deletes when owner leaves",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreateDialog = false
                        val createAdvance = permanent && !hasExistingAdvanceRoom
                        onCreateRoom(title, announcement, category, createAdvance)
                    },
                    enabled = title.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (permanent && !hasExistingAdvanceRoom) ChampagneGold else ElectricCyan,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier.testTag("confirm_create_room_button")
                ) {
                    Text(if (permanent && !hasExistingAdvanceRoom) "Create (${ZyroCatalog.ADVANCED_ROOM_COST})" else "Launch Free")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
    offlineRoomPrompt?.let { offRoom ->
        val suggestions = liveOtherRooms.filter { it.id != offRoom.id }.take(3)
        AlertDialog(
            onDismissRequest = { offlineRoomPrompt = null },
            containerColor = MidnightSurface,
            title = { Text("Room is OFF (Offline)", color = RoseQuartz, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (suggestions.isEmpty()) {
                        Surface(
                            color = VelvetSlate,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("😴", fontSize = 32.sp)
                                Text(
                                    "No Rooms Online Right Now",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "\"${offRoom.title}\" is OFF (Owner & Admin away), and no other room is live yet. Please go back or check again later!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Text(
                            "\"${offRoom.title}\" is currently OFF because neither the Owner nor any Admin is inside. Join one of these live rooms instead:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        suggestions.forEach { live ->
                            Surface(
                                color = VelvetSlate,
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        offlineRoomPrompt = null
                                        if (live.passwordEnabled && live.passwordPin.length == 4 && !isAppOwner && !ZyroCatalog.isRoomModerator(live, account.userId)) {
                                            passwordError = null
                                            passwordPromptRoom = live
                                        } else {
                                            onJoinRoom(live)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${if (live.passwordEnabled) "🔒 " else ""}${live.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text("LIVE · ${ZyroCatalog.activeMemberUids(live).size.coerceAtLeast(1)} online", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse)
                                    }
                                    Text("Join ›", color = ElectricCyan, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (suggestions.isNotEmpty()) {
                    Button(
                        onClick = {
                            val next = suggestions.first()
                            offlineRoomPrompt = null
                            if (next.passwordEnabled && next.passwordPin.length == 4 && !isAppOwner && !ZyroCatalog.isRoomModerator(next, account.userId)) {
                                passwordError = null
                                passwordPromptRoom = next
                            } else {
                                onJoinRoom(next)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid)
                    ) {
                        Text("Go to Live Room", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { offlineRoomPrompt = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid)
                    ) {
                        Text("Go Back", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                if (suggestions.isNotEmpty()) {
                    TextButton(onClick = { offlineRoomPrompt = null }) {
                        Text("Go Back", color = TextSecondary)
                    }
                }
            }
        )
    }

    passwordPromptRoom?.let { lockedRoom ->
        RoomPinPadDialog(
            title = "🔒 Password Locked",
            subtitle = "Enter 4-digit password for \"${lockedRoom.title}\"",
            errorText = passwordError,
            onConfirmPin = { entered ->
                if (entered == lockedRoom.passwordPin) {
                    passwordPromptRoom = null
                    passwordError = null
                    onJoinRoom(lockedRoom)
                } else {
                    passwordError = "Wrong password! Try again."
                }
            },
            onDismiss = {
                passwordPromptRoom = null
                passwordError = null
            }
        )
    }
}

@Composable
private fun RoomDirectoryCard(
    room: RoomDoc,
    isOffline: Boolean = false,
    isFollowing: Boolean,
    onJoin: () -> Unit,
    onToggleFollow: () -> Unit
) {
    val accent = if (isOffline) TextSecondary else when (room.category) {
        "ACTION" -> RoseQuartz
        "VIDEO" -> ElectricCyan
        "GAME" -> EmeraldPulse
        else -> ChampagneGold
    }
    val typeIcon = when (room.category) {
        "ACTION" -> Icons.Filled.MusicNote
        "VIDEO" -> Icons.Filled.PlayCircle
        "GAME" -> Icons.Filled.SportsEsports
        else -> Icons.Filled.Mic
    }

    Surface(
        color = if (isOffline) MidnightSurface.copy(alpha = 0.72f) else MidnightSurface,
        shape = MaterialTheme.shapes.large,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isOffline) RoseQuartz.copy(alpha = 0.45f) else SubtleBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onJoin)
            .testTag("room_card_${room.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        1.5.dp,
                        accent.copy(alpha = if (isOffline) 0.35f else 0.7f),
                        RoundedCornerShape(16.dp)
                    )
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                val cardDpUri = room.roomDpUri.ifBlank { room.ownerDpUri }
                when {
                    cardDpUri.isNotBlank() -> AsyncImage(
                        model = cardDpUri,
                        contentDescription = "${room.title} room DP",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    room.roomDpEmoji.isNotBlank() -> Text(
                        room.roomDpEmoji,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    else -> Icon(typeIcon, contentDescription = room.category, tint = accent, modifier = Modifier.size(28.dp))
                }
                if (isOffline) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.56f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("OFF", color = RoseQuartz, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isOffline) {
                        Surface(
                            color = RoseQuartz.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (room.permanent) "OFF · LV.${room.level}" else "OFF · Owner Left",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoseQuartz,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Surface(
                            color = accent.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (room.permanent) "${room.category} · LV.${room.level}" else "${room.category} · TEMP",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        if (room.permanent && room.highQualityAudio) {
                            Text("HQ", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RoomLevelBadge(level = room.level.toInt())
                    Text(
                        room.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Text(
                    if (isOffline) "Permanent room · offline until Owner or Admin joins" else room.announcement,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isOffline) RoseQuartz.copy(alpha = 0.85f) else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.People, contentDescription = "Participants", tint = TextSecondary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("${room.activeCount}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.GraphicEq,
                            contentDescription = if (isOffline) "Offline" else "Live activity",
                            tint = if (isOffline) TextSecondary else EmeraldPulse,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            when {
                                isOffline -> "Offline"
                                room.permanent -> "${room.points} pts"
                                else -> "Temporary"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOffline) TextSecondary else EmeraldPulse
                        )
                    }
                }
            }
            if (room.permanent) {
                IconButton(onClick = onToggleFollow) {
                    Icon(
                        imageVector = if (isFollowing) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFollowing) "Unfollow room" else "Follow room",
                        tint = if (isFollowing) RoseQuartz else TextSecondary
                    )
                }
            }
        }
    }
}
