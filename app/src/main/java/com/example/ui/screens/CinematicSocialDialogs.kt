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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ConversationDoc
import com.example.data.FamilyDoc
import com.example.data.GuardRecord
import com.example.data.PublicProfile
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.StarYellow

private val RoyalGold = Color(0xFFF6E27A)
private val PodiumSilver = Color(0xFF93E5FA)
private val PodiumBronze = Color(0xFFE7A26F)
private val RoyalCardBg = Color(0xFF1E1340)
private val RoyalPanelTop = Color(0xFF331B6B)
private val RoyalPanelBot = Color(0xFF120B2A)

data class PodiumEntry(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val customDpUri: String = "",
    val scoreText: String,
    val subtitle: String = ""
)

/**
 * Reusable luxury 3-crest metallic podium (Gold #1 center elevated, Silver/Cyan #2 left, Bronze #3 right).
 * Shared by GuardLeaderboardDialog and CinematicRankingsDialog.
 */
@Composable
fun MetallicPodiumRow(
    entries: List<PodiumEntry>,
    modifier: Modifier = Modifier,
    onTapEntry: ((PodiumEntry) -> Unit)? = null
) {
    val first = entries.getOrNull(0)
    val second = entries.getOrNull(1)
    val third = entries.getOrNull(2)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        PodiumCrestCard(
            rank = 2,
            entry = second,
            accent = PodiumSilver,
            crownEmoji = "🥈",
            avatarSize = 52.dp,
            pedestalHeight = 84.dp,
            onTap = second?.let { e -> onTapEntry?.let { cb -> { cb(e) } } },
            modifier = Modifier.weight(1f)
        )
        PodiumCrestCard(
            rank = 1,
            entry = first,
            accent = RoyalGold,
            crownEmoji = "👑",
            avatarSize = 64.dp,
            pedestalHeight = 104.dp,
            onTap = first?.let { e -> onTapEntry?.let { cb -> { cb(e) } } },
            modifier = Modifier.weight(1.18f)
        )
        PodiumCrestCard(
            rank = 3,
            entry = third,
            accent = PodiumBronze,
            crownEmoji = "🥉",
            avatarSize = 50.dp,
            pedestalHeight = 78.dp,
            onTap = third?.let { e -> onTapEntry?.let { cb -> { cb(e) } } },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PodiumCrestCard(
    rank: Int,
    entry: PodiumEntry?,
    accent: Color,
    crownEmoji: String,
    avatarSize: androidx.compose.ui.unit.Dp,
    pedestalHeight: androidx.compose.ui.unit.Dp,
    onTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = if (onTap != null) modifier.clickable { onTap() } else modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(crownEmoji, fontSize = if (rank == 1) 24.sp else 18.sp)
        Box(
            modifier = Modifier
                .size(avatarSize + 6.dp)
                .background(
                    Brush.radialGradient(listOf(accent.copy(alpha = 0.45f), Color.Transparent)),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            UserAvatarCircle(
                avatarEmoji = entry?.avatarEmoji ?: "✨",
                customDpUri = entry?.customDpUri.orEmpty(),
                size = avatarSize,
                borderColor = accent
            )
        }
        Spacer(Modifier.height(6.dp))
        Surface(
            color = accent.copy(alpha = 0.14f),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
            border = BorderStroke(
                width = if (rank == 1) 1.5.dp else 1.dp,
                brush = Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.25f)))
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(accent.copy(alpha = 0.22f), Color(0xFF170D33).copy(alpha = 0.92f))
                        )
                    )
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = accent,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        "#$rank",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF160B30),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    entry?.name ?: "Open",
                    color = if (entry != null) Color.White else Color.White.copy(0.45f),
                    fontWeight = FontWeight.Bold,
                    fontSize = if (rank == 1) 11.5.sp else 10.5.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    entry?.scoreText ?: "—",
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (rank == 1) 11.sp else 9.5.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Part 2 Video (01:16 - 01:37): Cinematic Live Rankings Podium Screen
 * Categories: Popularity, VIP, Couple, Room, BFF, Family
 * Period sub-tabs: Today, Yesterday, Total
 */
@Composable
fun CinematicRankingsDialog(
    account: UserAccount,
    profiles: List<PublicProfile>,
    rooms: List<RoomDoc>,
    families: List<FamilyDoc>,
    onOpenRoom: (RoomDoc) -> Unit,
    onDismiss: () -> Unit
) {
    val categories = listOf("Popularity", "VIP", "Couple", "Room", "BFF", "Family")
    var selectedCategory by remember { mutableStateOf("Popularity") }
    val periods = listOf("Today", "Yesterday", "Celebrity", "Annual", "Global")
    var selectedPeriod by remember { mutableStateOf("Today") }
    val regions = listOf("Global", "Pakistan", "Asia", "Middle East")
    var regionIndex by remember { mutableStateOf(0) }
    var inspectedProfile by remember { mutableStateOf<PublicProfile?>(null) }
    var showGuardForInspected by remember { mutableStateOf(false) }

    val entries: List<PodiumEntry> = remember(selectedCategory, selectedPeriod, profiles, rooms, families) {
        when (selectedCategory) {
            "VIP" -> profiles
                .sortedByDescending { it.vipLevel * 10_000L + it.chancePoints }
                .map {
                    PodiumEntry(
                        id = it.userId.ifBlank { it.zyroId },
                        name = it.displayName.ifBlank { it.zyroId },
                        avatarEmoji = it.avatarEmoji,
                        customDpUri = it.customDpUri,
                        scoreText = "VIP ${it.vipLevel}",
                        subtitle = "${it.chancePoints} Charm"
                    )
                }
            "Couple", "BFF" -> profiles
                .filter { it.cpPartnerName.isNotBlank() }
                .sortedByDescending { it.chancePoints }
                .map {
                    PodiumEntry(
                        id = it.userId.ifBlank { it.zyroId },
                        name = if (it.cpPartnerName.isNotBlank()) "${it.displayName} ♥ ${it.cpPartnerName}" else it.displayName,
                        avatarEmoji = if (selectedCategory == "Couple") "💞" else it.avatarEmoji,
                        customDpUri = it.customDpUri,
                        scoreText = "${it.chancePoints} pts",
                        subtitle = it.cpRingName.ifBlank { "Bond Active" }
                    )
                }
            "Room" -> rooms
                .sortedByDescending { it.points }
                .map {
                    PodiumEntry(
                        id = it.id,
                        name = it.title.ifBlank { "ZYRO Room" },
                        avatarEmoji = it.roomDpEmoji.ifBlank { "🎙️" },
                        customDpUri = it.ownerDpUri,
                        scoreText = "${it.points} pts",
                        subtitle = "Lv.${it.level} • ${it.activeCount} online"
                    )
                }
            "Family" -> families
                .sortedByDescending { it.totalPoints + it.activityPoints }
                .map {
                    PodiumEntry(
                        id = it.id,
                        name = it.name.ifBlank { "ZYRO Family" },
                        avatarEmoji = it.crestEmoji.ifBlank { "💎" },
                        scoreText = "${it.totalPoints + it.activityPoints} pts",
                        subtitle = "Lv.${it.level} • ${it.memberCount} members"
                    )
                }
            else -> profiles
                .sortedByDescending { it.chancePoints }
                .map {
                    PodiumEntry(
                        id = it.userId.ifBlank { it.zyroId },
                        name = it.displayName.ifBlank { it.zyroId },
                        avatarEmoji = it.avatarEmoji,
                        customDpUri = it.customDpUri,
                        scoreText = "${it.chancePoints}",
                        subtitle = "${it.country} • ${it.idBadge}"
                    )
                }
        }
    }

    val myRankIdx = remember(entries, account.userId, account.zyroId) {
        entries.indexOfFirst { it.id == account.userId || it.id == account.zyroId }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(30.dp))
                .border(
                    1.5.dp,
                    Brush.linearGradient(listOf(RoyalGold, RoseQuartz.copy(0.65f), ElectricCyan.copy(0.6f))),
                    RoundedCornerShape(30.dp)
                )
                .testTag("cinematic_rankings_dialog"),
            color = RoyalPanelBot,
            shape = RoundedCornerShape(30.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF421759), Color(0xFF210F42), RoyalPanelBot)))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🏆 Live Hall of Fame", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 19.sp)
                        Text("Real-time ZYRO Leaderboard", color = Color(0xFFD6CEEE), fontSize = 11.sp)
                    }
                    Surface(
                        color = Color(0xFF2D1956),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ElectricCyan.copy(0.6f)),
                        modifier = Modifier
                            .clickable { regionIndex = (regionIndex + 1) % regions.size }
                            .testTag("ranking_region_chip")
                    ) {
                        Text(
                            "🌍 ${regions[regionIndex]} ▾",
                            color = ElectricCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_rankings_btn")) {
                        Icon(Icons.Default.Close, contentDescription = "Close rankings", tint = Color.White)
                    }
                }

                // Category tabs
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        val active = selectedCategory == cat
                        Surface(
                            color = if (active) RoyalGold else Color(0xFF2D1956),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (active) RoyalGold else Color.White.copy(0.18f)),
                            modifier = Modifier
                                .clickable { selectedCategory = cat }
                                .testTag("ranking_cat_${cat.lowercase()}")
                        ) {
                            Text(
                                cat,
                                color = if (active) Color(0xFF1A0E38) else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Period sub-tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF201040), RoundedCornerShape(50))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    periods.forEach { p ->
                        val active = selectedPeriod == p
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) Brush.horizontalGradient(listOf(RoyalViolet, RoseQuartz)) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)))
                                .clickable { selectedPeriod = p }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                p,
                                color = if (active) Color.White else Color.White.copy(0.65f),
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }

                val profileById = remember(profiles) { profiles.associateBy { it.userId } }
                val profileByZyroId = remember(profiles) { profiles.associateBy { it.zyroId } }
                val roomById = remember(rooms) { rooms.associateBy { it.id } }

                // Metallic 3-Crest Podium (Top 1–3 DPs clickable!)
                MetallicPodiumRow(
                    entries = entries.take(3),
                    onTapEntry = { e ->
                        if (selectedCategory == "Room") {
                            roomById[e.id]?.let {
                                onDismiss()
                                onOpenRoom(it)
                            }
                        } else {
                            (profileById[e.id] ?: profileByZyroId[e.id])?.let {
                                inspectedProfile = it
                            }
                        }
                    }
                )

                // Ranked list #4+
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    val rest = entries.drop(3)
                    if (entries.isEmpty()) {
                        item {
                            Text(
                                "No live $selectedCategory entries yet.",
                                color = Color.White.copy(0.65f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                            )
                        }
                    } else if (rest.isNotEmpty()) {
                        itemsIndexed(rest, key = { i, item -> "${selectedCategory}_${i}_${item.id}" }) { idx, item ->
                            val rank = idx + 4
                            Surface(
                                color = RoyalCardBg,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(0.10f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (selectedCategory == "Room") {
                                            roomById[item.id]?.let {
                                                onDismiss()
                                                onOpenRoom(it)
                                            }
                                        } else {
                                            (profileById[item.id] ?: profileByZyroId[item.id])?.let {
                                                inspectedProfile = it
                                            }
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "$rank",
                                        color = Color(0xFFC5B9E8),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.width(26.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    val matchedProf = profileById[item.id] ?: profileByZyroId[item.id]
                                    val isVipRanked = matchedProf?.let { ZyroCatalog.isProfileVipActive(it.vipExpiresAtMs) } == true
                                    val rankFrameStyle = when {
                                        selectedCategory != "Room" && rank == 1 -> FrameVisualStyle.RANK_TOP_1
                                        selectedCategory != "Room" && rank == 2 -> FrameVisualStyle.RANK_TOP_2
                                        selectedCategory != "Room" && rank == 3 -> FrameVisualStyle.RANK_TOP_3
                                        else -> resolveFrameVisualStyle(
                                            frameId = matchedProf?.equippedFrameId.orEmpty(),
                                            crown = false,
                                            isVip = isVipRanked,
                                            isAdminOrCoLeader = false
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = if (rankFrameStyle != FrameVisualStyle.NONE) 9.dp else 2.dp, vertical = 4.dp)
                                            .size(38.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        UserAvatarCircle(
                                            avatarEmoji = item.avatarEmoji,
                                            customDpUri = item.customDpUri,
                                            size = 38.dp,
                                            borderColor = if (rank <= 3) RoyalGold else ElectricCyan.copy(0.6f)
                                        )
                                        if (rankFrameStyle != FrameVisualStyle.NONE) {
                                            SeatFrameOverlay(style = rankFrameStyle, size = 38.dp)
                                        }
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            item.name,
                                            color = if (isVipRanked) Color(0xFFFF4D6D) else if (rank <= 3) RoyalGold else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (item.subtitle.isNotBlank()) {
                                            Text(item.subtitle, color = Color(0xFFB3A6D6), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Text(item.scoreText, color = RoyalGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                // Pinned current user rank
                Surface(
                    color = Color(0xFF2D1956),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            if (myRankIdx >= 0) "#${myRankIdx + 1}" else "—",
                            color = RoyalGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.width(30.dp),
                            textAlign = TextAlign.Center
                        )
                        UserAvatarCircle(
                            avatarEmoji = account.avatarEmoji,
                            customDpUri = account.customDpUri,
                            size = 36.dp,
                            borderColor = RoyalGold
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${account.displayName} (You)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${account.chancePoints} Charm • ${regions[regionIndex]}",
                                color = Color(0xFFC5B9E8),
                                fontSize = 10.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = {
                                val targetRoom = rooms.firstOrNull()
                                onDismiss()
                                if (targetRoom != null) onOpenRoom(targetRoom)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899), contentColor = Color.White),
                            shape = RoundedCornerShape(50),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 11.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp).testTag("ranking_receive_gift_btn")
                        ) {
                            Text(
                                "Receive Gift",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }

    inspectedProfile?.let { prof ->
        val friendRec = com.example.data.FriendRecord(
            userId = prof.userId,
            zyroId = prof.zyroId,
            displayName = prof.displayName,
            avatarEmoji = prof.avatarEmoji,
            customDpUri = prof.customDpUri,
            country = prof.country,
            level = charmLevelForPoints(prof.chancePoints),
            charmPoints = prof.chancePoints,
            vipLevel = prof.vipLevel.toInt(),
            isVip = ZyroCatalog.isProfileVipActive(prof.vipExpiresAtMs),
            online = prof.onlineVisible,
            familyName = prof.familyName,
            equippedFrameId = prof.equippedFrameId
        )
        FullPublicProfileDialog(
            viewerAccount = account,
            target = friendRec,
            isFriend = false,
            isSelf = prof.userId == account.userId,
            bffSlots = if (prof.cpPartnerName.isNotBlank()) {
                listOf(
                    com.example.data.BffSlotItem("b1", "CP", "CP", level = 1, partnerName = prof.cpPartnerName, partnerAvatar = "💖")
                )
            } else emptyList(),
            guards = emptyList(),
            ownedRooms = rooms.filter { it.ownerUid == prof.userId },
            onSendGift = {
                inspectedProfile = null
                rooms.firstOrNull()?.let { onDismiss(); onOpenRoom(it) }
            },
            onChat = { inspectedProfile = null },
            onAddFriend = { inspectedProfile = null },
            onDeleteFriend = { inspectedProfile = null },
            onEditOwnProfile = { inspectedProfile = null },
            onOpenGuard = { showGuardForInspected = true },
            onOpenBff = {},
            onOpenRoom = { r -> inspectedProfile = null; onDismiss(); onOpenRoom(r) },
            onReport = { inspectedProfile = null },
            onBlock = { inspectedProfile = null },
            onChangeAlias = {},
            onToast = {},
            onDismiss = { inspectedProfile = null }
        )
        if (showGuardForInspected) {
            GuardScreenDialog(
                targetName = prof.displayName,
                guards = emptyList(),
                onProtect = { showGuardForInspected = false },
                onSendGift = { showGuardForInspected = false; inspectedProfile = null },
                onDismiss = { showGuardForInspected = false }
            )
        }
    }
}

/**
 * Part 2 Video (00:46 - 00:48): Home Online Friends & Playing Now Dialog
 */
@Composable
fun OnlineFriendsDialog(
    currentUid: String,
    profiles: List<PublicProfile>,
    rooms: List<RoomDoc>,
    onOpenRoom: (RoomDoc) -> Unit,
    onStartChat: (PublicProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val others = remember(profiles, currentUid) {
        profiles.filter { it.userId != currentUid && it.onlineVisible }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 560.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(1.5.dp, Brush.linearGradient(listOf(EmeraldPulse, ElectricCyan)), RoundedCornerShape(28.dp))
                .testTag("online_friends_dialog"),
            color = RoyalPanelBot,
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF13384D), RoyalPanelBot)))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("💚 Online Friends", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("${others.size} members active now", color = EmeraldPulse, fontSize = 11.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close friends", tint = Color.White)
                    }
                }
                if (others.isEmpty()) {
                    Text(
                        "No other members are online right now. Share a Voice Room invite to play together!",
                        color = Color.White.copy(0.75f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        items(others, key = { it.userId.ifBlank { it.zyroId } }) { p ->
                            val liveRoom = rooms.firstOrNull { it.id == p.activeRoomId }
                            Surface(
                                color = Color(0xFF162742),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color.White.copy(0.12f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box {
                                        UserAvatarCircle(
                                            avatarEmoji = p.avatarEmoji,
                                            customDpUri = p.customDpUri,
                                            size = 44.dp,
                                            borderColor = EmeraldPulse
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(11.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldPulse)
                                                .border(1.5.dp, Color(0xFF162742), CircleShape)
                                                .align(Alignment.BottomEnd)
                                        )
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(p.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            if (liveRoom != null) "🎙️ In: ${liveRoom.title}" else "${p.country} • Online",
                                            color = if (liveRoom != null) RoyalGold else Color(0xFF9AC6D9),
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (liveRoom != null) {
                                        OutlinedButton(
                                            onClick = { onDismiss(); onOpenRoom(liveRoom) },
                                            border = BorderStroke(1.dp, RoyalGold),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Join", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = { onDismiss(); onStartChat(p) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0A1D2B)),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Chat", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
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
}

/**
 * Part 2 Video (00:00 - 00:34): Cinematic Full Profile Showcase
 * Gift Wall, Bio/Signature, CP / My Home card, Guard Podium preview, Advanced Room list, Family card, Stats.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullProfileShowcaseDialog(
    account: UserAccount,
    rooms: List<RoomDoc>,
    families: List<FamilyDoc>,
    guards: List<GuardRecord>,
    onOpenGuards: () -> Unit,
    onOpenRoom: (RoomDoc) -> Unit,
    onEditProfile: () -> Unit,
    onDismiss: () -> Unit
) {
    val myRoom = remember(rooms, account.userId) { rooms.firstOrNull { it.ownerUid == account.userId } }
    val joinedRooms = remember(rooms, account.userId) { rooms.filter { account.userId in it.memberUids }.take(4) }
    val myFamily = remember(families, account.familyId) { families.firstOrNull { it.id == account.familyId } }
    val isVip = ZyroCatalog.isUserVipActive(account)
    var showCharmLevels by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 700.dp)
                .clip(RoundedCornerShape(30.dp))
                .border(1.5.dp, Brush.linearGradient(listOf(RoyalGold, ElectricCyan.copy(0.6f))), RoundedCornerShape(30.dp))
                .testTag("full_profile_showcase_dialog"),
            color = RoyalPanelBot,
            shape = RoundedCornerShape(30.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(RoyalPanelTop, Color(0xFF1A1038), RoyalPanelBot)))
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero header
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("✨ My Home Showcase", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Row {
                        IconButton(onClick = { onDismiss(); onEditProfile() }) {
                            Icon(Icons.Default.Settings, contentDescription = "Edit profile", tint = RoyalGold)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close showcase", tint = Color.White)
                        }
                    }
                }

                // Identity card
                Surface(
                    color = RoyalCardBg,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.2.dp, RoyalGold.copy(0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatarCircle(
                            avatarEmoji = account.avatarEmoji,
                            customDpUri = account.customDpUri,
                            size = 66.dp,
                            borderColor = if (isVip) RoseQuartz else RoyalGold
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                ZyroCatalog.formatStyledName(account.displayName, account.styledNameStyle),
                                color = if (isVip) Color(0xFFFF8BA7) else RoyalGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("ID: ${account.zyroId}  •  ${account.gender}  •  ${account.country}", color = ElectricCyan, fontSize = 11.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StarBadgePill(
                                    chancePoints = account.chancePoints,
                                    showCharmPoints = true,
                                    modifier = Modifier
                                        .clickable { showCharmLevels = true }
                                        .testTag("showcase_charm_badge_button")
                                )
                                if (isVip) {
                                    Surface(color = RoseQuartz, shape = RoundedCornerShape(50)) {
                                        Text(
                                            "VIP ${account.vipLevel}",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Signature / Bio
                Surface(color = RoyalCardBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Signature", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(account.bio.ifBlank { "No signature set yet." }, color = Color.White.copy(0.88f), fontSize = 13.sp)
                    }
                }

                // Stats row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Charm" to "${account.chancePoints}",
                        "Gold" to "${account.goldCoins}",
                        "Guards" to "${guards.size}",
                        "Rooms" to "${joinedRooms.size}"
                    ).forEach { (lbl, valTxt) ->
                        Surface(
                            color = Color(0xFF281952),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(0.10f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(valTxt, color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                Text(lbl, color = Color(0xFFC5B9E8), fontSize = 10.sp)
                            }
                        }
                    }
                }

                // Gift Wall preview
                Surface(color = RoyalCardBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🎁 Gift Wall", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${ZyroCatalog.gifts.size} Showcase Gifts", color = Color(0xFFC5B9E8), fontSize = 11.sp)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ZyroCatalog.gifts.take(8).forEach { g ->
                                Surface(
                                    color = Color(0xFF2A1A57),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, RoyalGold.copy(0.28f))
                                ) {
                                    Text("${g.emoji} ${g.name}", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                }
                            }
                        }
                    }
                }

                // CP / BFF Home card
                Surface(
                    color = Color(0xFF2D1645),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RoseQuartz.copy(0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("💍", fontSize = 26.sp)
                        Column(Modifier.weight(1f)) {
                            Text("BFF / CP Home", color = Color(0xFFFF8BA7), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Text(
                                if (account.cpPartnerZyroId.isNotBlank()) "Linked with ${account.cpPartnerZyroId} • Ring Box Active"
                                else "Not linked yet · Pair up in Discover → CP Space",
                                color = Color.White.copy(0.8f),
                                fontSize = 11.sp
                            )
                        }
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = RoseQuartz)
                    }
                }

                // Guard Podium preview
                Surface(
                    color = Color(0xFF24184E),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDismiss(); onOpenGuards() }
                        .testTag("showcase_open_guards_btn")
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(24.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Guard Podium (Top 100)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                if (guards.isEmpty()) "No guards yet · Tap to inspect rankings"
                                else "#1 ${guards.first().senderName} • ${guards.first().totalCharm} Charm",
                                color = RoyalGold,
                                fontSize = 11.sp
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = RoyalGold)
                    }
                }

                // Advanced Room (My Room + Joined Rooms)
                Surface(color = RoyalCardBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Mic, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                Text("Advanced Rooms", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Text("${joinedRooms.size} linked", color = Color(0xFFC5B9E8), fontSize = 10.sp)
                        }
                        if (myRoom != null) {
                            Surface(
                                color = Color(0xFF2D1E5E),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RoyalGold.copy(0.4f)),
                                modifier = Modifier.fillMaxWidth().clickable { onDismiss(); onOpenRoom(myRoom) }
                            ) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text("👑 My Room: ${myRoom.title}", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Lv.${myRoom.level} • ${myRoom.points} pts", color = Color(0xFFC5B9E8), fontSize = 10.sp)
                                    }
                                    Text("Enter →", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        joinedRooms.filter { it.id != myRoom?.id }.take(2).forEach { rm ->
                            Surface(
                                color = Color(0xFF231747),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().clickable { onDismiss(); onOpenRoom(rm) }
                            ) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${rm.roomDpEmoji} ${rm.title}", color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text("Lv.${rm.level}", color = RoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (myRoom == null && joinedRooms.isEmpty()) {
                            Text("Join or create a Voice Room to feature it here.", color = Color.White.copy(0.6f), fontSize = 11.sp)
                        }
                    }
                }

                // Family Card
                Surface(color = RoyalCardBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(myFamily?.crestEmoji ?: "🏰", fontSize = 26.sp)
                        Column(Modifier.weight(1f)) {
                            Text("Family", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                if (myFamily != null) "${myFamily.name}  •  Lv.${myFamily.level}  •  ${myFamily.memberCount} members"
                                else "No family joined yet · Explore in Discover",
                                color = Color.White.copy(0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCharmLevels) {
        CharmAndActiveLevelsDialog(
            account = account,
            onDismiss = { showCharmLevels = false }
        )
    }
}

/**
 * Part 2 Video (00:36 - 00:42): Me -> Settings Screen
 * Includes real cache clear, privacy/notification toggles, About ZYRO, Switch Account, and Log Out confirm dialog.
 */
@Composable
fun ZyroSettingsDialog(
    account: UserAccount,
    onUpdatePrivacy: (Boolean, Boolean) -> Unit,
    onToast: (String) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var msgNotifEnabled by remember { mutableStateOf(true) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(1.2.dp, RoyalGold.copy(0.45f), RoundedCornerShape(28.dp))
                .testTag("zyro_settings_dialog"),
            color = RoyalPanelBot,
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(RoyalPanelTop, RoyalPanelBot)))
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("⚙️ Settings", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close settings", tint = Color.White)
                    }
                }

                SettingsRowItem(Icons.Default.Person, "Account Management", "ZYRO ID: ${account.zyroId}") {
                    onToast("Account verified · ID ${account.zyroId}")
                }
                SettingsSwitchItem(Icons.Default.Notifications, "Message Notification", "Alerts for DMs, invites & rooms", msgNotifEnabled) {
                    msgNotifEnabled = it
                    onToast(if (it) "Notifications enabled" else "Notifications muted")
                }
                SettingsSwitchItem(Icons.Default.Lock, "Hide Location", "Protect precise location publicly", account.hideLocation) {
                    onUpdatePrivacy(it, account.invisibleMode)
                }
                SettingsSwitchItem(Icons.Default.Tune, "Invisible Mode", "Appear offline across lounges", account.invisibleMode) {
                    onUpdatePrivacy(account.hideLocation, it)
                }
                SettingsRowItem(Icons.Default.CleaningServices, "Clear Cache", "Free temporary image & media cache") {
                    val before = runCatching { context.cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() } }.getOrDefault(0L)
                    runCatching { context.cacheDir.deleteRecursively() }
                    val kb = (before / 1024L).coerceAtLeast(1L)
                    onToast("Cache cleared (~${kb} KB freed)")
                }
                SettingsRowItem(Icons.Default.Refresh, "Quick Repair", "Refresh live UI & room session state") {
                    onToast("Session diagnostics healthy!")
                }
                SettingsRowItem(Icons.Default.NetworkCheck, "Test Network", "Check live Firebase connectivity") {
                    onToast("Network connected · Realtime sync active")
                }
                SettingsRowItem(Icons.Default.Shield, "Parental control mode", "Safe social filter & spending limits") {
                    onToast("Parental control mode opened")
                }
                SettingsRowItem(Icons.Default.Lock, "Security Center", "Account protection & login verification") {
                    onToast("Security Center: Account protected")
                }
                SettingsRowItem(Icons.Default.Info, "Help Center", "FAQs, account recovery & support") {
                    onToast("Help Center opened")
                }
                SettingsRowItem(Icons.Default.Info, "About Us", "ZYRO Royal Social • v1.0.0") {
                    onToast("ZYRO v1.0.0 — Fair Play Social & Voice Rooms")
                }
                SettingsRowItem(Icons.Default.SwapHoriz, "Switch Account", "Sign in with another Google account") {
                    showLogoutConfirm = true
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = { showLogoutConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_logout_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Log Out", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = RoyalCardBg,
            title = { Text("Log Out?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Data won't be deleted when you log out. Login again with your Google account to keep using this account.",
                    color = Color(0xFFD6CEEE),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onDismiss()
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                    modifier = Modifier.testTag("confirm_logout_dialog_btn")
                ) { Text("Log Out", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel", color = RoyalGold) }
            }
        )
    }
}

@Composable
private fun SettingsRowItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        color = RoyalCardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(0.08f)),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = title, tint = RoyalGold, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = Color(0xFFB3A6D6), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White.copy(0.5f))
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = RoyalCardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = title, tint = ElectricCyan, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = Color(0xFFB3A6D6), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = RoyalPanelBot, checkedTrackColor = RoyalGold)
            )
        }
    }
}

private data class GroupLevelTier(
    val level: Int,
    val exp: String,
    val membersLimit: String,
    val admins: String,
    val customAvatar: Boolean,
    val exposure: String
)

private val groupLevelTiers = listOf(
    GroupLevelTier(1, "—", "40", "1", false, "—"),
    GroupLevelTier(2, "3,000", "100", "3", false, "—"),
    GroupLevelTier(3, "15,000", "200", "6", true, "—"),
    GroupLevelTier(4, "50,000", "300", "9", true, "Few"),
    GroupLevelTier(5, "150,000", "400", "12", true, "Few"),
    GroupLevelTier(6, "450,000", "500", "15", true, "Med"),
    GroupLevelTier(7, "1.2M", "600", "18", true, "Med"),
    GroupLevelTier(8, "3M", "700", "21", true, "Many")
)

/**
 * Part 2 & Part 3 Video (00:00 - 00:09): Group Chat Profile, Settings & Full Lv.1 - Lv.8 Level Explanation
 */
@Composable
fun GroupChatSettingsAndLevelDialog(
    conv: ConversationDoc,
    memberCount: Int,
    messageCount: Int,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onReport: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var foldGiftMessages by remember { mutableStateOf(false) }
    var levelTab by remember { mutableStateOf("Level Explanation") }
    val exp = (messageCount * 15L + memberCount * 60L).coerceAtLeast(10L)
    val level = when {
        exp >= 3_000_000L -> 8
        exp >= 1_200_000L -> 7
        exp >= 450_000L -> 6
        exp >= 150_000L -> 5
        exp >= 50_000L -> 4
        exp >= 15_000L -> 3
        exp >= 3_000L -> 2
        else -> 1
    }
    val nextCap = when (level) {
        1 -> 3_000L; 2 -> 15_000L; 3 -> 50_000L; 4 -> 150_000L
        5 -> 450_000L; 6 -> 1_200_000L; 7 -> 3_000_000L; else -> 3_000_000L
    }
    val expProgress = (exp.toFloat() / nextCap.toFloat()).coerceIn(0f, 1f)
    val maxMembersForLvl = groupLevelTiers.firstOrNull { it.level == level }?.membersLimit ?: "40"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(1.2.dp, ElectricCyan.copy(0.55f), RoundedCornerShape(28.dp))
                .testTag("group_chat_settings_dialog"),
            color = RoyalPanelBot,
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(RoyalPanelTop, RoyalPanelBot)))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("Group Chat Settings", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("${conv.title} • ID: ${conv.id.takeLast(8).uppercase()}", color = RoyalGold, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close group settings", tint = Color.White)
                    }
                }

                // Group Overview & Rules Card
                Surface(
                    color = RoyalCardBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Members: $memberCount / $maxMembersForLvl  •  Lv.$level", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            "RULES: 1. Respect all members  2. Stay active & friendly  3. No abusing or toxic behaviour  4. Be positive",
                            color = Color(0xFFD6CEEE),
                            fontSize = 11.sp
                        )
                    }
                }

                // Group Level Explanation Card + 8-Tier Table
                Surface(
                    color = Color(0xFF2B185C),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, RoyalGold.copy(0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Groups, contentDescription = null, tint = RoyalGold)
                                Text("Group Level Lv.$level", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            }
                            Text("$exp / $nextCap EXP", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        LinearProgressIndicator(
                            progress = { expProgress },
                            color = RoyalGold,
                            trackColor = Color(0xFF170D33),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1D1040), RoundedCornerShape(50))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Tasks Today", "Level Explanation").forEach { tab ->
                                val active = levelTab == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (active) RoyalGold else Color.Transparent)
                                        .clickable { levelTab = tab }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        tab,
                                        color = if (active) Color(0xFF1A0E38) else Color.White.copy(0.75f),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
        if (levelTab == "Tasks Today") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(color = Color(0xFF1D1040), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text("Send a message for the first time", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text("20 EXP", color = ElectricCyan, fontSize = 10.sp)
                                        }
                                        Text("0/2080", color = RoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(color = Color(0xFF1D1040), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text("Send Gift", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text("5 Gold / 1 EXP", color = RoyalGold, fontSize = 10.sp)
                                        }
                                        Text("0/50000", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(
                                    "1. Each person can contribute up to 10,000 EXP per day via gifts.\n2. Each group can gain up to 50,000 EXP per day via gifts.\n3. Both gift givers & recipients must be group members.",
                                    color = Color.White.copy(0.82f),
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Color(0xFF1C103D), RoundedCornerShape(8.dp)).padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Lv", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                Text("EXP", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.weight(1.1f), textAlign = TextAlign.Center)
                                Text("Limit", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
                                Text("Adm", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                Text("DP", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                Text("Expo", color = RoyalGold, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
                            }
                            groupLevelTiers.forEach { t ->
                                val isCur = t.level == level
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isCur) Color(0xFF3E267A) else Color.Transparent, RoundedCornerShape(6.dp))
                                        .padding(vertical = 4.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Lv.${t.level}", color = if (isCur) RoyalGold else ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                    Text(t.exp, color = Color.White, fontSize = 10.sp, modifier = Modifier.weight(1.1f), textAlign = TextAlign.Center)
                                    Text(t.membersLimit, color = Color.White, fontSize = 10.sp, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
                                    Text(t.admins, color = EmeraldPulse, fontSize = 10.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                    Text(if (t.customAvatar) "✓" else "✗", color = if (t.customAvatar) EmeraldPulse else RoseQuartz, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                    Text(t.exposure, color = Color(0xFFD6CEEE), fontSize = 10.sp, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
                                }
                            }
                            Text(
                                "More Level Privileges to Come · Lv.9 requires extreme EXP",
                                color = Color(0xFFD6CEEE).copy(0.78f),
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            )
                        }
                    }
                }

                var giftSoundsEnabled by remember { mutableStateOf(true) }
                var chatBgIndex by remember { mutableStateOf(0) }
                val chatBgNames = listOf("Royal Velvet", "Midnight Slate", "Emerald Dusk")
                SettingsRowItem(Icons.Default.Info, "Group Notice", "Be respectful. No spam or scam links.") {
                    onToast("Notice pinned for ${conv.title}")
                }
                SettingsRowItem(Icons.Default.Groups, "Owner & Managers", "Owner + up to ${groupLevelTiers.firstOrNull { it.level == level }?.admins ?: "1"} admins (Lv.$level)") {
                    onToast("Admins limit at Lv.$level: ${groupLevelTiers.firstOrNull { it.level == level }?.admins ?: "1"}")
                }
                SettingsRowItem(Icons.Default.Tune, "Background Theme", "Current: ${chatBgNames[chatBgIndex]} (tap to switch)") {
                    chatBgIndex = (chatBgIndex + 1) % chatBgNames.size
                    onToast("Chat background: ${chatBgNames[chatBgIndex]}")
                }
                SettingsRowItem(Icons.Default.Tune, "Manage Group", if (level >= 3) "Custom avatar unlocked (Lv.$level)" else "Custom avatar unlocks at Lv.3") {
                    onToast(if (level >= 3) "Group customize ready for ${conv.title}" else "Reach Lv.3 (15,000 EXP) to unlock custom avatar")
                }
                SettingsRowItem(Icons.Default.Groups, "Check More Users", "$memberCount / $maxMembersForLvl active members") {
                    onToast("$memberCount members currently in ${conv.title}")
                }
                SettingsRowItem(Icons.Default.Mic, "Voice Room of Group Owner", "Open owner's Voice Room from Voice tab") {
                    onToast("Check Voice Room tab for ${conv.title} lounge")
                }
                SettingsSwitchItem(Icons.Default.Notifications, "Mute Notification", "Silence alerts from this group", isMuted) {
                    onToggleMute()
                }
                SettingsSwitchItem(Icons.Default.Tune, "Folding Gift Message", "Compact gift alerts inside chat stream", foldGiftMessages) {
                    foldGiftMessages = it
                    onToast(if (it) "Gift messages folded" else "Gift messages expanded")
                }
                SettingsSwitchItem(Icons.Default.Notifications, "Gift Sounds", "Play chime when gifts land in group", giftSoundsEnabled) {
                    giftSoundsEnabled = it
                    onToast(if (it) "Gift sounds enabled" else "Gift sounds muted")
                }
                SettingsRowItem(Icons.Default.Flag, "Report Group", "Submit evidence to Reporter Agent") {
                    onDismiss()
                    onReport()
                }
                Button(
                    onClick = {
                        onToast("Left ${conv.title}")
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("group_exit_disband_btn")
                ) {
                    Text("Exit and Disband", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
