package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.RoomContributionEntry
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomContributionBottomSheet(
    room: RoomDoc,
    account: UserAccount,
    initialTab: Int = 2, // 0=Online, 1=Members, 2=Contribution
    liveDpByUid: Map<String, String> = emptyMap(),
    onMemberClick: (uid: String, name: String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var periodTab by remember { mutableIntStateOf(0) } // 0=Daily, 1=Weekly, 2=Total

    val allContribs = remember(room.roomContributions) {
        ZyroCatalog.parseRoomContributions(room.roomContributions)
    }
    val seatOccupants = remember(room.seatOccupantEntries) {
        ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries).values.toList()
    }
    val onlineUids = remember(room.presenceHeartbeats, room.memberUids) {
        ZyroCatalog.activeMemberUids(room)
    }
    val memberPtsMap = remember(room.memberPointsEntries) {
        room.memberPointsEntries.mapNotNull { raw ->
            val parts = raw.split(":")
            if (parts.size >= 3) parts[0] to (parts[1] to (parts[2].toLongOrNull() ?: 0L)) else null
        }.toMap()
    }

    val rankedContribs = remember(allContribs, periodTab) {
        allContribs
            .map { e ->
                val valGold = when (periodTab) {
                    0 -> e.dailyGold
                    1 -> e.weeklyGold
                    else -> e.totalGold
                }
                e to valGold
            }
            .filter { periodTab == 2 || it.second > 0L }
            .sortedByDescending { it.second }
    }

    val myRankPair = remember(rankedContribs, account.userId) {
        val idx = rankedContribs.indexOfFirst { it.first.uid == account.userId }
        if (idx >= 0) (idx + 1) to rankedContribs[idx].second else null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF171033),
        modifier = Modifier.testTag("room_contribution_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = StarYellow)
                    Text("Room People & Ranking", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close sheet", tint = Color.White)
                }
            }

            // Full crisp non-truncated tabs!
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF23174E),
                contentColor = StarYellow,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(positions[selectedTab]), color = StarYellow)
                },
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                listOf(
                    "Online (${onlineUids.size.coerceAtLeast(1)})",
                    "Members (${room.memberUids.size})",
                    "Contribution"
                ).forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("contrib_tab_$idx")
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

            if (selectedTab == 2) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Daily", "Weekly", "Total").forEachIndexed { idx, label ->
                        val active = periodTab == idx
                        Surface(
                            color = if (active) StarYellow else Color(0xFF261A54),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { periodTab = idx }
                                .testTag("contrib_period_$label")
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color(0xFF1A1038) else Color.White.copy(0.88f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // Online users (owner + seated + active heartbeat members)
                    val onlineRows = remember(onlineUids, seatOccupants, room.ownerUid, room.ownerName, room.ownerDpUri, memberPtsMap, allContribs, liveDpByUid) {
                        val map = LinkedHashMap<String, Triple<String, String, Long>>() // uid -> (name, dp, charm)
                        if (room.ownerUid.isNotBlank()) {
                            val ownerDp = liveDpByUid[room.ownerUid]?.ifBlank { room.ownerDpUri } ?: room.ownerDpUri
                            map[room.ownerUid] = Triple(room.ownerName.ifBlank { "Host" }, ownerDp, 0L)
                        }
                        seatOccupants.forEach { occ ->
                            val liveDp = liveDpByUid[occ.uid]?.ifBlank { occ.customDpUri } ?: occ.customDpUri
                            map[occ.uid] = Triple(occ.name, liveDp, occ.charmPoints)
                        }
                        onlineUids.forEach { uid ->
                            if (uid !in map) {
                                val fallbackName = memberPtsMap[uid]?.first ?: allContribs.firstOrNull { it.uid == uid }?.name ?: "Member"
                                val fallbackDp = liveDpByUid[uid]?.ifBlank { allContribs.firstOrNull { it.uid == uid }?.customDpUri.orEmpty() }
                                    ?: allContribs.firstOrNull { it.uid == uid }?.customDpUri.orEmpty()
                                val fallbackCharm = allContribs.firstOrNull { it.uid == uid }?.chancePoints ?: 0L
                                map[uid] = Triple(fallbackName, fallbackDp, fallbackCharm)
                            }
                        }
                        map.entries.toList()
                    }
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 330.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(onlineRows, key = { _, it -> "on_${it.key}" }) { idx, entry ->
                            val uid = entry.key
                            val (name, dp, charm) = entry.value
                            val roleTag = when {
                                uid == room.ownerUid -> "OWNER"
                                uid in room.roomCoLeaderUids -> "CO-LDR"
                                uid in room.roomAdminUids -> "ADMIN"
                                else -> ""
                            }
                            CompactRoomPersonRow(
                                rank = idx + 1,
                                name = name,
                                gender = allContribs.firstOrNull { it.uid == uid }?.gender.orEmpty(),
                                dpUri = dp,
                                avatarEmoji = if (uid == room.ownerUid) "👑" else "🎧",
                                charmPoints = charm,
                                rightText = if (roleTag.isNotBlank()) roleTag else "ONLINE",
                                isGoldValue = false,
                                onClick = { onMemberClick(uid, name) }
                            )
                        }
                    }
                }
                1 -> {
                    // Members
                    val members = remember(room.memberUids, memberPtsMap, allContribs, liveDpByUid) {
                        room.memberUids.map { uid ->
                            val name = memberPtsMap[uid]?.first ?: allContribs.firstOrNull { it.uid == uid }?.name ?: "Member"
                            val pts = memberPtsMap[uid]?.second ?: 10L
                            val dp = liveDpByUid[uid]?.ifBlank { allContribs.firstOrNull { it.uid == uid }?.customDpUri.orEmpty() }
                                ?: allContribs.firstOrNull { it.uid == uid }?.customDpUri.orEmpty()
                            val charm = allContribs.firstOrNull { it.uid == uid }?.chancePoints ?: 0L
                            Triple(uid, Triple(name, dp, charm), pts)
                        }.sortedByDescending { it.third }
                    }
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 330.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (members.isEmpty()) {
                            item {
                                Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                                    Text("No joined members yet.", color = Color.White.copy(0.65f), fontSize = 12.sp)
                                }
                            }
                        } else {
                            itemsIndexed(members, key = { _, it -> "mb_${it.first}" }) { idx, row ->
                                val uid = row.first
                                val (name, dp, charm) = row.second
                                val pts = row.third
                                CompactRoomPersonRow(
                                    rank = idx + 1,
                                    name = name,
                                    gender = allContribs.firstOrNull { it.uid == uid }?.gender.orEmpty(),
                                    dpUri = dp,
                                    avatarEmoji = "⭐",
                                    charmPoints = charm,
                                    rightText = "$pts pts",
                                    isGoldValue = false,
                                    onClick = { onMemberClick(uid, name) }
                                )
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 310.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (rankedContribs.isEmpty()) {
                            item {
                                Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        when (periodTab) {
                                            0 -> "No gifts sent today yet."
                                            1 -> "No gifts sent this week yet."
                                            else -> "No room contributions yet."
                                        },
                                        color = Color.White.copy(0.68f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(rankedContribs, key = { _, it -> "cb_${it.first.uid}" }) { idx, (entry, amount) ->
                                CompactRoomPersonRow(
                                    rank = idx + 1,
                                    name = entry.name,
                                    gender = entry.gender,
                                    dpUri = liveDpByUid[entry.uid]?.ifBlank { entry.customDpUri } ?: entry.customDpUri,
                                    avatarEmoji = entry.avatarEmoji,
                                    charmPoints = entry.chancePoints,
                                    rightText = "%,d".format(amount),
                                    isGoldValue = true,
                                    onClick = { onMemberClick(entry.uid, entry.name) }
                                )
                            }
                        }
                    }
                    // Pinned My Rank Row — ONCE!
                    Surface(
                        color = Color(0xFF2E1E66),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StarYellow.copy(0.75f), RoundedCornerShape(14.dp))
                            .testTag("contrib_my_pinned_row")
                    ) {
                        CompactRoomPersonRow(
                            rank = myRankPair?.first ?: 0,
                            name = "${account.displayName} (You)",
                            gender = account.gender,
                            dpUri = account.customDpUri,
                            avatarEmoji = account.avatarEmoji,
                            charmPoints = account.chancePoints,
                            rightText = "%,d".format(myRankPair?.second ?: 0L),
                            isGoldValue = true,
                            isPinned = true,
                            onClick = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactRoomPersonRow(
    rank: Int,
    name: String,
    gender: String,
    dpUri: String,
    avatarEmoji: String,
    charmPoints: Long,
    rightText: String,
    isGoldValue: Boolean,
    isPinned: Boolean = false,
    onClick: () -> Unit
) {
    val charmLevel = remember(charmPoints) { charmLevelForPoints(charmPoints) }
    val rankColor = when (rank) {
        1 -> Color(0xFFFFD54F)
        2 -> Color(0xFFE2E8F0)
        3 -> Color(0xFFCD7F32)
        else -> Color.White.copy(0.65f)
    }
    val genderSymbol = when {
        gender.equals("Female", true) -> "♀"
        gender.equals("Male", true) -> "♂"
        else -> ""
    }
    val genderColor = if (gender.equals("Female", true)) RoseQuartz else ElectricCyan

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPinned) Color.Transparent else Color(0xFF221647))
            .clickable(enabled = !isPinned, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Rank or Crown for Top 3
        Box(modifier = Modifier.width(28.dp), contentAlignment = Alignment.Center) {
            when (rank) {
                1, 2, 3 -> Text(
                    when (rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        else -> "🥉"
                    },
                    fontSize = 18.sp
                )
                0 -> Text("—", color = Color.White.copy(0.55f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                else -> Text("$rank", color = rankColor, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }

        // DP (supports compressed Base64 data URLs across all devices)
        UserAvatarCircle(
            avatarEmoji = avatarEmoji.ifBlank { "✨" },
            customDpUri = dpUri,
            size = 38.dp,
            borderColor = if (rank in 1..3) rankColor else Color.White.copy(0.25f),
            borderWidth = 1.5.dp
        )

        // Name + Gender + SINGLE-LINE Compact Charm Level Badge (no wrapping oval!)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (genderSymbol.isNotEmpty()) {
                    Text(genderSymbol, color = genderColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CharmBadge3D(level = charmLevel, size = 18.dp)
                Surface(
                    color = Color(0xFF342269),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Lv.$charmLevel",
                        color = StarYellow,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }

        // Right-aligned Gold / Status
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (isGoldValue) {
                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
            }
            Text(
                rightText,
                color = if (isGoldValue) StarYellow else EmeraldPulse,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
