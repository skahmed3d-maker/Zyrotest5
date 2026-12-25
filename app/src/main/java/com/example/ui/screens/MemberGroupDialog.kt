package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MemberGroupConfigDoc
import com.example.data.MemberGroupEntryDoc
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import com.example.ui.theme.TextMuted

private data class MemberPrivilegeSpec(
    val level: Long,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val ownerOnly: Boolean = false
)

private val memberPrivilegeSpecs = listOf(
    MemberPrivilegeSpec(
        level = 3L,
        title = "Light Board Gift & Upgrade Notice",
        description = "Public-screen message reminder when upgrading and unlocks exclusive \"Light Board\" gift.",
        icon = Icons.Default.CardGiftcard
    ),
    MemberPrivilegeSpec(
        level = 5L,
        title = "Medium Member & Celebration Salute",
        description = "Medium Member badge icon and exclusive \"Celebration Salute\" room gift.",
        icon = Icons.Default.Verified
    ),
    MemberPrivilegeSpec(
        level = 9L,
        title = "Senior Member & Free Mic Access",
        description = "Senior Member badge icon and priority access to an open mic slot.",
        icon = Icons.Default.Mic
    ),
    MemberPrivilegeSpec(
        level = 10L,
        title = "Deluxe Mic Acoustic Wave (Owner Only)",
        description = "Exclusive Deluxe Mic Acoustic Wave effect. Can only be claimed by the Room Owner.",
        icon = Icons.Default.GraphicEq,
        ownerOnly = true
    )
)

private fun memberLevelFromPoints(points: Long): Int = when {
    points >= 15_000L -> 10
    points >= 10_000L -> 9
    points >= 7_000L -> 8
    points >= 4_500L -> 7
    points >= 2_500L -> 6
    points >= 1_500L -> 5
    points >= 800L -> 4
    points >= 350L -> 3
    points >= 100L -> 2
    else -> 1
}

private fun nextMemberThreshold(level: Int): Long = when (level) {
    1 -> 100L
    2 -> 350L
    3 -> 800L
    4 -> 1_500L
    5 -> 2_500L
    6 -> 4_500L
    7 -> 7_000L
    8 -> 10_000L
    9 -> 15_000L
    else -> 15_000L
}

@Composable
fun MemberGroupDialog(
    room: RoomDoc,
    account: UserAccount,
    entries: List<MemberGroupEntryDoc>,
    config: MemberGroupConfigDoc?,
    canEditConfig: Boolean,
    onClaimPrivilege: (targetLevel: Long, ownerOnly: Boolean) -> Unit,
    onSaveConfig: (groupName: String, graceDays: Long) -> Unit,
    onOpenChat: () -> Unit,
    onOpenGifts: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isRoomOwner = account.userId == room.ownerUid
    val isVip = ZyroCatalog.isUserVipActive(account)
    val effectiveConfig = config ?: MemberGroupConfigDoc(
        groupName = "${room.title.take(18).ifBlank { "Room" }} Members"
    )
    val myEntry = entries.firstOrNull { it.uid == account.userId } ?: MemberGroupEntryDoc(
        uid = account.userId,
        zyroId = account.zyroId,
        displayName = account.displayName,
        avatarEmoji = account.avatarEmoji,
        dpUri = account.customDpUri
    )
    val myPoints = myEntry.points
    val myLevel = memberLevelFromPoints(myPoints)
    val nextPts = nextMemberThreshold(myLevel).coerceAtLeast(1L)
    val progress = if (myLevel >= 10) 1f else (myPoints.toFloat() / nextPts.toFloat()).coerceIn(0f, 1f)

    val graceMs = effectiveConfig.inactivityGraceDays.coerceIn(1L, 90L) * 24L * 60L * 60L * 1000L
    val isInactiveWarning = myEntry.lastActiveAtMs > 0L && (System.currentTimeMillis() - myEntry.lastActiveAtMs) >= graceMs

    var activeTab by remember { mutableIntStateOf(0) } // 0=Tasks, 1=Privilege
    var showHelp by remember { mutableStateOf(false) }
    var showConfigEdit by remember { mutableStateOf(false) }
    var draftName by remember(effectiveConfig.groupName) { mutableStateOf(effectiveConfig.groupName) }
    var draftGraceDays by remember(effectiveConfig.inactivityGraceDays) { mutableStateOf(effectiveConfig.inactivityGraceDays.toString()) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 700.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, Brush.linearGradient(listOf(ChampagneGold.copy(0.8f), ElectricCyan.copy(0.55f))), RoundedCornerShape(24.dp))
                .testTag("member_group_dialog"),
            color = Color(0xFF160E2E),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF2E1A5C), Color(0xFF140D2B))))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            effectiveConfig.groupName,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${maxOf(entries.size, room.memberUids.size, 1)} Members · Grace ${effectiveConfig.inactivityGraceDays}d",
                            color = StarYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (canEditConfig) {
                            IconButton(onClick = { showConfigEdit = true }, modifier = Modifier.testTag("member_group_settings_btn")) {
                                Icon(Icons.Default.Settings, contentDescription = "Member Group settings", tint = ElectricCyan)
                            }
                        }
                        IconButton(onClick = { showHelp = true }, modifier = Modifier.testTag("member_group_help_btn")) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Member Group help", tint = ChampagneGold)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close Member Group", tint = Color.White)
                        }
                    }
                }

                // My Member Progress Card
                Surface(
                    color = Color(0xFF24164A),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ChampagneGold.copy(0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatarCircle(
                                avatarEmoji = account.avatarEmoji,
                                customDpUri = account.customDpUri,
                                size = 44.dp,
                                borderColor = ChampagneGold
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        account.displayName.ifBlank { "Member" },
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                                        Text(
                                            "Lv.$myLevel",
                                            color = Color(0xFF1A1038),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "Member Points: $myPoints / $nextPts" + if (isVip) " · VIP 2x Play" else "",
                                    color = Color(0xFFDCD3F5),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = ChampagneGold,
                            trackColor = Color.White.copy(0.14f),
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                // Inactivity Grace Warning Banner
                Surface(
                    color = if (isInactiveWarning) RoseQuartz.copy(0.22f) else Color(0xFF2B204A),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isInactiveWarning) RoseQuartz.copy(0.65f) else ChampagneGold.copy(0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (isInactiveWarning) RoseQuartz else ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            if (isInactiveWarning) {
                                "Inactive for ${effectiveConfig.inactivityGraceDays}+ days! Complete any room task below to re-light your Member icon."
                            } else {
                                "Activity policy: After ${effectiveConfig.inactivityGraceDays} days without room tasks, member privileges pause until reactivated."
                            },
                            color = Color.White.copy(0.92f),
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                }

                // Tabs
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color(0xFF22154A),
                    contentColor = StarYellow,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(positions[activeTab]),
                            color = StarYellow
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, modifier = Modifier.testTag("member_tab_tasks")) {
                        Text("Tasks", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
                    }
                    Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, modifier = Modifier.testTag("member_tab_privilege")) {
                        Text("Privilege", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 6.dp)
                ) {
                    if (activeTab == 0) {
                        item {
                            MemberTaskCard(
                                icon = Icons.Default.RecordVoiceOver,
                                title = "Play in the Voice Room",
                                rule = "5 pts per 5 min${if (isVip) " (VIP 2x = 10 pts!)" else " · VIP earns double"}",
                                progress = myEntry.playMinutesToday,
                                target = effectiveConfig.playTargetMinutes,
                                unit = "min",
                                actionLabel = "Stay",
                                onAction = {
                                    onToast("Stay active in this room to earn voice participation points.")
                                    onDismiss()
                                }
                            )
                        }
                        item {
                            MemberTaskCard(
                                icon = Icons.Default.ChatBubble,
                                title = "Chat on the Public Screen",
                                rule = "Message must have >5 words · 5 pts each",
                                progress = myEntry.chatMessagesToday,
                                target = effectiveConfig.chatTargetMessages,
                                unit = "msgs",
                                actionLabel = "Go",
                                onAction = {
                                    onDismiss()
                                    onOpenChat()
                                }
                            )
                        }
                        item {
                            MemberTaskCard(
                                icon = Icons.Default.CardGiftcard,
                                title = "Send Gifts in Room",
                                rule = "1 Member pt per 10 Gold (server-confirmed)",
                                progress = myEntry.giftGoldToday,
                                target = effectiveConfig.giftTargetGold,
                                unit = "G",
                                actionLabel = "Go",
                                onAction = {
                                    onDismiss()
                                    onOpenGifts()
                                }
                            )
                        }
                        item {
                            Text(
                                "Group Members (${entries.size})",
                                color = StarYellow,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        if (entries.isEmpty()) {
                            item {
                                Text(
                                    "No member activity recorded yet. Complete a task above to join the board!",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            itemsIndexed(entries, key = { _, e -> e.uid }) { idx, entry ->
                                val lvl = memberLevelFromPoints(entry.points)
                                val inactive = entry.lastActiveAtMs > 0L && (System.currentTimeMillis() - entry.lastActiveAtMs) >= graceMs
                                Surface(
                                    color = Color(0xFF211543),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            "#${idx + 1}",
                                            color = if (idx < 3) StarYellow else Color.White.copy(0.6f),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.width(24.dp)
                                        )
                                        UserAvatarCircle(entry.avatarEmoji, entry.dpUri, size = 34.dp, borderColor = if (inactive) Color.Gray else ChampagneGold)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                entry.displayName.ifBlank { "Member" },
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "Lv.$lvl · ${entry.points} pts · " + if (inactive) "Inactive" else "Active",
                                                color = if (inactive) RoseQuartz else EmeraldPulse,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(memberPrivilegeSpecs, key = { _, p -> "priv_${p.level}" }) { _, spec ->
                            val unlocked = if (spec.ownerOnly) isRoomOwner else myLevel >= spec.level
                            val claimed = if (spec.ownerOnly) myEntry.claimedOwnerOnlyWave else (spec.level in myEntry.claimedLevelRewards)
                            Surface(
                                color = if (unlocked) Color(0xFF2B1C54) else Color(0xFF1E143A),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        claimed -> EmeraldPulse.copy(0.7f)
                                        unlocked -> ChampagneGold.copy(0.75f)
                                        else -> Color.White.copy(0.12f)
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(if (unlocked) ChampagneGold.copy(0.22f) else Color.White.copy(0.08f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (unlocked) spec.icon else Icons.Default.Lock,
                                            contentDescription = spec.title,
                                            tint = if (unlocked) ChampagneGold else Color.White.copy(0.5f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                color = if (spec.ownerOnly) RoseQuartz else ChampagneGold,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    if (spec.ownerOnly) "OWNER · Lv.${spec.level}" else "Lv.${spec.level}",
                                                    color = if (spec.ownerOnly) Color.White else Color(0xFF1A1038),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                            Text(
                                                spec.title,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(spec.description, color = Color(0xFFD5CCF2), fontSize = 10.sp, lineHeight = 13.sp)
                                    }
                                    when {
                                        claimed -> {
                                            Surface(color = EmeraldPulse.copy(0.2f), shape = RoundedCornerShape(50)) {
                                                Text(
                                                    "Claimed",
                                                    color = EmeraldPulse,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                        unlocked -> {
                                            Button(
                                                onClick = { onClaimPrivilege(spec.level, spec.ownerOnly) },
                                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1038)),
                                                shape = RoundedCornerShape(50),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                modifier = Modifier.height(40.dp).testTag("claim_member_priv_${spec.level}")
                                            ) {
                                                Text("Claim", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                            }
                                        }
                                        else -> {
                                            Text(
                                                if (spec.ownerOnly) "Owner\nOnly" else "Locked",
                                                color = Color.White.copy(0.5f),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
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

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            containerColor = Color(0xFF1C1335),
            title = { Text("About Room Member Group", color = ChampagneGold, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Earn Member Points by playing in this room (5 pts / 5 min; VIP earns 2x), chatting with >5 words (5 pts / msg), and sending confirmed gifts (1 pt / 10 G).", color = Color.White, fontSize = 12.sp)
                    Text("• Reach Lv.3, Lv.5, and Lv.9 to unlock exclusive room gifts, icons, and mic access.", color = Color.White, fontSize = 12.sp)
                    Text("• Lv.10 Deluxe Mic Acoustic Wave is strictly reserved for the Room Owner.", color = Color(0xFFFFD6A5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("• Inactivity policy: After ${effectiveConfig.inactivityGraceDays} days with no tasks, member privileges pause until you complete a room task.", color = TextMuted, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) { Text("Got it", color = ChampagneGold, fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showConfigEdit) {
        AlertDialog(
            onDismissRequest = { showConfigEdit = false },
            containerColor = Color(0xFF1C1335),
            title = { Text("Member Group Settings", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { if (it.length <= 36) draftName = it },
                        label = { Text("Group Name", color = Color(0xFFD5CCF2)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draftGraceDays,
                        onValueChange = { if (it.all { ch -> ch.isDigit() } && it.length <= 2) draftGraceDays = it },
                        label = { Text("Inactivity Grace Days (1–90)", color = Color(0xFFD5CCF2)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val days = draftGraceDays.toLongOrNull()?.coerceIn(1L, 90L) ?: 7L
                        onSaveConfig(draftName.trim().ifBlank { "Room Members" }, days)
                        showConfigEdit = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1038))
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfigEdit = false }) { Text("Cancel", color = Color.White) }
            }
        )
    }
}

@Composable
private fun MemberTaskCard(
    icon: ImageVector,
    title: String,
    rule: String,
    progress: Long,
    target: Long,
    unit: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val safeTarget = target.coerceAtLeast(1L)
    val frac = (progress.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    Surface(
        color = Color(0xFF231647),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(ElectricCyan.copy(0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = ElectricCyan, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("$progress/$safeTarget $unit", color = StarYellow, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(rule, color = Color(0xFFD5CCF2), fontSize = 10.sp)
                LinearProgressIndicator(
                    progress = { frac },
                    color = if (frac >= 1f) EmeraldPulse else ElectricCyan,
                    trackColor = Color.White.copy(0.12f),
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                )
            }
            Spacer(Modifier.width(2.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = if (frac >= 1f) EmeraldPulse else ElectricCyan, contentColor = Color(0xFF0A1B2E)),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Text(if (frac >= 1f) "Done" else actionLabel, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            }
        }
    }
}
