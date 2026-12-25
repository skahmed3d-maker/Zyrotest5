package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.FamilyDoc
import com.example.data.FamilySystemSpecs
import com.example.data.Parts678Repository
import com.example.data.UserAccount
import com.example.data.computeFamilyMilestone
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Part 6 #21 & #22: THE ONE unified full-screen Family page.
 * Primary tabs: Profile, Tasks, Members, News, Manage.
 * Fixes: activeness shows TRUE next milestone (never "3123323 / 8000"),
 * and "Donate"/"Upgrade" stay strictly single-line (maxLines = 1, softWrap = false).
 */
@Composable
fun FamilyHubDialog(
    account: UserAccount,
    family: FamilyDoc,
    allFamilies: List<FamilyDoc>,
    onDonate: (FamilyDoc, Long) -> Unit,
    onRunGacha: (FamilyDoc) -> Unit,
    onUpgrade: (FamilyDoc) -> Unit,
    onSteal: (FamilyDoc) -> Unit,
    onOpenFamilyShop: () -> Unit = {},
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p678Repo = remember(context) { Parts678Repository(context) }

    val primaryTabs = listOf("Profile", "Tasks", "Members", "News", "Manage")
    var activeTab by remember { mutableStateOf("Profile") }
    var showRankingModal by remember { mutableStateOf(false) }
    var showFamilyChat by remember { mutableStateOf(false) }
    var chatMuted by remember { mutableStateOf(false) }

    val milestone = remember(family.activityPoints, family.level) {
        computeFamilyMilestone(family.activityPoints, family.level.toInt())
    }
    val memberLimit = remember(milestone.effectiveLevel) {
        FamilySystemSpecs.memberLimitForLevel(milestone.effectiveLevel)
    }
    val isLeader = family.leaderUid == account.userId
    val canManage = isLeader || account.userId in family.deputyUids || account.userId in family.adminUids

    val liveMembers by p678Repo.observeFamilyMembers(family.id).collectAsState(initial = emptyList())
    val liveNews by p678Repo.observeFamilyNews(family.id).collectAsState(initial = emptyList())

    // Filters & Manage state
    var memberQuery by remember { mutableStateOf("") }
    var memberMetric by remember { mutableStateOf("Gold donation") }
    var memberPeriod by remember { mutableStateOf("Weekly") }
    var newsScope by remember { mutableStateOf("FAMILY") }
    var manageName by remember(family.name) { mutableStateOf(family.name) }
    var manageTitle by remember(family.title) { mutableStateOf(family.title) }
    var manageIntro by remember(family.tagline) { mutableStateOf(family.tagline) }
    var manageAnnouncement by remember(family.announcement) { mutableStateOf(family.announcement) }
    var manageSign by remember(family.tag) { mutableStateOf(family.tag.ifBlank { family.name.take(4).uppercase() }) }
    var manageCrest by remember(family.crestEmoji) { mutableStateOf(family.crestEmoji) }
    var manageFrame by remember(family.frameId) { mutableStateOf(family.frameId) }
    var manageAcceptApps by remember(family.applicationsOpen) { mutableStateOf(family.applicationsOpen) }
    var manageVerify by remember(family.verifyRequired) { mutableStateOf(family.verifyRequired) }
    var manageReqCharm by remember(family.requiredCharm) { mutableStateOf(family.requiredCharm.toString()) }
    var manageAllowSteal by remember(family.allowSteal) { mutableStateOf(family.allowSteal) }

    val claimedBoxes = remember { mutableStateMapOf<Long, Boolean>() }
    val claimedTasks = remember { mutableStateMapOf<String, Boolean>() }
    var dailyActiveness by remember { mutableLongStateOf((family.activityPoints % 120L).coerceAtLeast(0L)) }

    if (showFamilyChat) {
        FamilyChatDialog(
            account = account,
            family = family,
            isMuted = chatMuted,
            onToggleMute = {
                chatMuted = !chatMuted
                onToast(if (chatMuted) "Family chat muted" else "Family chat unmuted")
            },
            onToast = onToast,
            onDismiss = { showFamilyChat = false }
        )
    }

    if (showRankingModal) {
        FamilyRankingModal(
            myFamily = family,
            allFamilies = allFamilies,
            onDismiss = { showRankingModal = false }
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF21143F), Color(0xFF120B26), ObsidianVoid)))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("family_hub_dialog")
        ) {
            Column(Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Family", tint = Color.White)
                    }
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                family.name.ifBlank { "ZYRO Family" },
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(color = ElectricCyan.copy(0.2f), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    "Lv.${milestone.effectiveLevel}",
                                    color = ElectricCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            if (family.suspended) {
                                Surface(color = RoseQuartz.copy(0.25f), shape = RoundedCornerShape(6.dp)) {
                                    Text("SUSPENDED", color = RoseQuartz, fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                            }
                        }
                        Text(
                            "ID: ${family.id.takeLast(8).uppercase()} • ${family.memberCount}/$memberLimit • Fund: ${family.familyFund}",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { showRankingModal = true }, modifier = Modifier.testTag("family_open_ranking_btn")) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = "Family Ranking", tint = ChampagneGold)
                    }
                }

                // Exact 5 primary tabs: Profile, Tasks, Members, News, Manage
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    primaryTabs.forEach { tab ->
                        val selected = activeTab == tab
                        Surface(
                            color = if (selected) ChampagneGold.copy(0.24f) else Color.White.copy(0.06f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (selected) ChampagneGold else Color.White.copy(0.12f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { activeTab = tab }
                                .testTag("family_tab_${tab.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    tab,
                                    color = if (selected) ChampagneGold else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(0.08f))

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (activeTab) {
                        "Profile" -> {
                            item {
                                val weeklyRank = (allFamilies.sortedByDescending { it.activityPoints }
                                    .indexOfFirst { it.id == family.id } + 1).takeIf { it > 0 } ?: 1
                                Surface(
                                    color = MidnightSurface,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.2.dp, ChampagneGold.copy(0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            UserAvatarCircle(
                                                avatarEmoji = family.crestEmoji.ifBlank { "🛡️" },
                                                customDpUri = family.photoUrl,
                                                size = 62.dp,
                                                borderColor = ChampagneGold
                                            )
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(family.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("Badge: [${family.tag.ifBlank { "ZYRO" }}] • Lv.${milestone.effectiveLevel} • Weekly #$weeklyRank", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                if (family.title.isNotBlank()) {
                                                    Text(family.title, color = ChampagneGold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                                Text("ID: ${family.id.takeLast(8).uppercase()}", color = TextMuted, fontSize = 10.sp)
                                            }
                                        }
                                        // Activeness bar with FIXED next milestone calculation!
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Activeness Bar", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Text(
                                                    if (milestone.isMaxLevel) "${milestone.currentPoints} (MAX)" else "${milestone.currentPoints} / ${milestone.nextMilestone}",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { milestone.progressFraction },
                                                color = ChampagneGold,
                                                trackColor = Color.White.copy(0.14f),
                                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                                            )
                                            // Weekly reward chests strip
                                            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                FamilySystemSpecs.weeklyChests.forEach { chest ->
                                                    val reached = milestone.currentPoints >= chest.targetActiveness
                                                    Surface(
                                                        color = if (reached) Color(0xFF33235C) else Color(0xFF1A1330),
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(1.dp, if (reached) ChampagneGold else Color.White.copy(0.1f)),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Icon(
                                                                if (reached) Icons.Filled.CardGiftcard else Icons.Filled.Lock,
                                                                contentDescription = chest.label,
                                                                tint = if (reached) ChampagneGold else TextMuted,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Text("${chest.targetActiveness / 1000}k", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        // Treasury
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TreasuryTile("Treasury Fund", "${family.familyFund}", ChampagneGold, Modifier.weight(1f))
                                            TreasuryTile("Barriers", "${family.barriersCount}", EmeraldPulse, Modifier.weight(1f))
                                            TreasuryTile("Chests", "${family.chestCount}", ElectricCyan, Modifier.weight(1f))
                                        }
                                        // Announcement
                                        Surface(color = Color(0xFF1C1436), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                "📢 ${family.announcement.ifBlank { "No announcement posted yet." }}",
                                                color = TextSecondary,
                                                fontSize = 11.5.sp,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                        // Single-line Upgrade + Donate row (no wrapping!)
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onDonate(family, 500L) },
                                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Icon(Icons.Filled.VolunteerActivism, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Donate", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                            }
                                            OutlinedButton(
                                                onClick = { onUpgrade(family) },
                                                border = BorderStroke(1.dp, EmeraldPulse.copy(0.65f)),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Text("Upgrade", color = EmeraldPulse, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                            }
                                            OutlinedButton(
                                                onClick = { showRankingModal = true },
                                                border = BorderStroke(1.dp, ElectricCyan.copy(0.65f)),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Text("Ranking", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "Tasks" -> {
                            item {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TreasuryTile("Family Fund", "${family.familyFund}", ChampagneGold, Modifier.weight(1f))
                                    TreasuryTile("Family Coins", "${account.familyCoins}", EmeraldPulse, Modifier.weight(1f))
                                }
                            }
                            item {
                                Surface(
                                    color = MidnightSurface,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, ElectricCyan.copy(0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text("Daily Activity Boxes", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                                Text("Progress: $dailyActiveness / 100 • Reset 00:00 PKT", color = TextMuted, fontSize = 10.sp)
                                            }
                                            Button(
                                                onClick = {
                                                    var claimed = 0
                                                    FamilySystemSpecs.dailyBoxes.forEach { (req, _) ->
                                                        if (dailyActiveness >= req && claimedBoxes[req] != true) {
                                                            claimedBoxes[req] = true
                                                            claimed++
                                                        }
                                                    }
                                                    onToast(if (claimed > 0) "Claimed $claimed daily box(es)!" else "Reach 20/60/100 activity to unlock boxes.")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ObsidianVoid),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) { Text("Claim All", fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false) }
                                        }
                                        LinearProgressIndicator(
                                            progress = { (dailyActiveness / 100f).coerceIn(0f, 1f) },
                                            color = EmeraldPulse,
                                            trackColor = Color.White.copy(0.12f),
                                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                                        )
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FamilySystemSpecs.dailyBoxes.forEach { (req, label) ->
                                                val unlocked = dailyActiveness >= req
                                                val claimed = claimedBoxes[req] == true
                                                Surface(
                                                    color = if (claimed) Color(0xFF143B2E) else if (unlocked) Color(0xFF3A2960) else Color(0xFF1D1635),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, if (unlocked) ChampagneGold else Color.White.copy(0.14f)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable(enabled = unlocked && !claimed) {
                                                            claimedBoxes[req] = true
                                                            onToast("$label claimed!")
                                                        }
                                                ) {
                                                    Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Icon(
                                                            if (claimed) Icons.Filled.CheckCircle else if (unlocked) Icons.Filled.CardGiftcard else Icons.Filled.Lock,
                                                            contentDescription = label,
                                                            tint = if (claimed) EmeraldPulse else if (unlocked) ChampagneGold else TextMuted,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text("$req pts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            items(FamilySystemSpecs.dailyTasks, key = { it.id }) { task ->
                                val claimed = claimedTasks[task.id] == true
                                Surface(color = MidnightSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Column(Modifier.weight(1f)) {
                                            Text(task.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(task.detail, color = TextSecondary, fontSize = 10.5.sp)
                                            Text(
                                                "+${task.rewardAmount} Coin • +${task.rewardAmount} Fund • +${task.rewardAmount} Activity",
                                                color = EmeraldPulse,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        if (claimed) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = "Claimed", tint = EmeraldPulse)
                                        } else {
                                            OutlinedButton(
                                                onClick = {
                                                    claimedTasks[task.id] = true
                                                    dailyActiveness = (dailyActiveness + task.rewardAmount).coerceAtMost(100L)
                                                    onToast("Completed '${task.title}'!")
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) { Text("Go", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
                                        }
                                    }
                                }
                            }
                        }

                        "Members" -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Members: ${family.memberCount} / $memberLimit", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf("Weekly", "Total").forEach { p ->
                                                FilterChip(selected = memberPeriod == p, onClick = { memberPeriod = p }, label = { Text(p, fontSize = 10.sp) })
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("Gold donation", "Activity donation").forEach { m ->
                                            FilterChip(selected = memberMetric == m, onClick = { memberMetric = m }, label = { Text(m, fontSize = 10.sp) })
                                        }
                                    }
                                    OutlinedTextField(
                                        value = memberQuery,
                                        onValueChange = { memberQuery = it },
                                        label = { Text("Search member name or ZYRO ID") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            val fallbackList = (family.memberUids + listOfNotNull(family.leaderUid.ifBlank { null }, account.userId)).distinct()
                            val displayRows = if (liveMembers.isNotEmpty()) {
                                liveMembers.filter {
                                    memberQuery.isBlank() || it.displayName.contains(memberQuery, true) || it.zyroId.contains(memberQuery, true)
                                }.map { Triple(it.uid, it.displayName.ifBlank { it.zyroId }, it.role) }
                            } else {
                                fallbackList.filter { memberQuery.isBlank() || it.contains(memberQuery, true) }.map { uid ->
                                    val role = when {
                                        uid == family.leaderUid -> "Leader"
                                        uid in family.deputyUids -> "Deputy"
                                        uid in family.adminUids -> "Admin"
                                        else -> "Member"
                                    }
                                    Triple(uid, if (uid == account.userId) "${account.displayName} (You)" else "UID: ${uid.takeLast(8)}", role)
                                }
                            }
                            items(displayRows, key = { it.first }) { (_, label, role) ->
                                Surface(color = MidnightSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(Modifier.weight(1f)) {
                                            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("$memberPeriod · $memberMetric", color = TextSecondary, fontSize = 10.sp)
                                        }
                                        val rColor = if (role.equals("OWNER", true) || role.equals("Leader", true)) ChampagneGold else ElectricCyan
                                        Surface(color = rColor.copy(0.2f), shape = RoundedCornerShape(8.dp)) {
                                            Text(role.replaceFirstChar { it.uppercase() }, color = rColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                    }
                                }
                            }
                        }

                        "News" -> {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("FAMILY" to "Family News", "WORLD" to "World News").forEach { (key, lbl) ->
                                        FilterChip(selected = newsScope == key, onClick = { newsScope = key }, label = { Text(lbl, fontWeight = FontWeight.Bold, fontSize = 11.sp) })
                                    }
                                }
                            }
                            val filteredNews = liveNews.filter { it.scope == newsScope }
                            if (filteredNews.isEmpty()) {
                                item {
                                    Text("No $newsScope news yet. Joins, chests, upgrades & gacha hits appear here automatically.", color = TextSecondary, fontSize = 12.sp)
                                }
                            } else {
                                items(filteredNews, key = { it.id }) { n ->
                                    Surface(color = MidnightSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("${n.kind} • ${n.familyName.ifBlank { family.name }}", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text(n.text, color = Color.White, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        "Manage" -> {
                            item {
                                Surface(color = MidnightSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Filled.Security, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                            Text(
                                                if (canManage) "Family Settings (Role Authorized)" else "Read-Only (Leader / Deputy / Admin only)",
                                                color = if (canManage) EmeraldPulse else TextMuted,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                        OutlinedTextField(value = manageName, onValueChange = { manageName = it }, enabled = canManage, label = { Text("Family Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(value = manageCrest, onValueChange = { manageCrest = it }, enabled = canManage, label = { Text("Icon/Emoji") }, singleLine = true, modifier = Modifier.weight(0.9f))
                                            OutlinedTextField(value = manageSign, onValueChange = { manageSign = it.take(6).uppercase() }, enabled = canManage, label = { Text("Family Sign") }, singleLine = true, modifier = Modifier.weight(1.1f))
                                        }
                                        OutlinedTextField(value = manageTitle, onValueChange = { manageTitle = it }, enabled = canManage, label = { Text("Family Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = manageFrame, onValueChange = { manageFrame = it }, enabled = canManage, label = { Text("Family Frame ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = manageIntro, onValueChange = { manageIntro = it }, enabled = canManage, label = { Text("Introduction") }, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = manageAnnouncement, onValueChange = { manageAnnouncement = it }, enabled = canManage, label = { Text("Announcement") }, modifier = Modifier.fillMaxWidth())
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Accept Applications", color = Color.White, fontSize = 12.sp)
                                            Switch(checked = manageAcceptApps, onCheckedChange = { manageAcceptApps = it }, enabled = canManage)
                                        }
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Verification Required", color = Color.White, fontSize = 12.sp)
                                            Switch(checked = manageVerify, onCheckedChange = { manageVerify = it }, enabled = canManage)
                                        }
                                        OutlinedTextField(value = manageReqCharm, onValueChange = { manageReqCharm = it.filter(Char::isDigit) }, enabled = canManage, label = { Text("Required Charm to Apply") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Allow Chest Steal", color = Color.White, fontSize = 12.sp)
                                            Switch(checked = manageAllowSteal, onCheckedChange = { manageAllowSteal = it }, enabled = canManage)
                                        }
                                        if (canManage) {
                                            Button(
                                                onClick = {
                                                    scope.launch {
                                                        p678Repo.updateFamilySettings(
                                                            familyId = family.id,
                                                            name = manageName,
                                                            title = manageTitle,
                                                            tagline = manageIntro,
                                                            announcement = manageAnnouncement,
                                                            tag = manageSign,
                                                            crestEmoji = manageCrest,
                                                            frameId = manageFrame,
                                                            applicationsOpen = manageAcceptApps,
                                                            verifyRequired = manageVerify,
                                                            requiredCharm = manageReqCharm.toLongOrNull() ?: 0L,
                                                            allowSteal = manageAllowSteal
                                                        ).onSuccess { onToast("Family settings saved!") }
                                                            .onFailure { onToast("Save failed: ${it.message}") }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) { Text("Save Settings", fontWeight = FontWeight.Black, maxLines = 1, softWrap = false) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom action bar required by Point 21: Chat, Gacha, Donate, Cheer, Steal, Family Shop
                HorizontalDivider(color = Color.White.copy(0.08f))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF140D28))
                ) {
                    item {
                        FamilyBottomBtn("Chat", Icons.Filled.Chat, ElectricCyan) { showFamilyChat = true }
                    }
                    item {
                        FamilyBottomBtn("Gacha", Icons.Filled.Casino, ChampagneGold) { onRunGacha(family) }
                    }
                    item {
                        FamilyBottomBtn("Donate", Icons.Filled.VolunteerActivism, EmeraldPulse) { onDonate(family, 500L) }
                    }
                    item {
                        FamilyBottomBtn("Cheer", Icons.Filled.CardGiftcard, RoseQuartz) {
                            onToast("Cheered ${family.name}!")
                        }
                    }
                    item {
                        FamilyBottomBtn("Steal", Icons.Filled.Lock, Color(0xFFFFA726)) { onSteal(family) }
                    }
                    item {
                        FamilyBottomBtn("Family Shop", Icons.Filled.Storefront, ElectricCyan) { onOpenFamilyShop() }
                    }
                }
            }
        }
    }
}

@Composable
private fun TreasuryTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(color = Color(0xFF281D4B), shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = TextMuted, fontSize = 10.sp, maxLines = 1, softWrap = false)
            Text(value, color = color, fontWeight = FontWeight.Black, fontSize = 15.sp, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun FamilyBottomBtn(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, onClick: () -> Unit) {
    Surface(
        color = tint.copy(0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, tint.copy(0.45f)),
        modifier = Modifier.height(48.dp).clip(RoundedCornerShape(14.dp)).clickable { onClick() }
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun FamilyRankingModal(
    myFamily: FamilyDoc,
    allFamilies: List<FamilyDoc>,
    onDismiss: () -> Unit
) {
    var period by remember { mutableStateOf("Weekly") }
    val sorted = remember(allFamilies, period) {
        if (period == "Weekly") allFamilies.sortedByDescending { it.activityPoints }
        else allFamilies.sortedByDescending { it.totalPoints }
    }
    val myRank = (sorted.indexOfFirst { it.id == myFamily.id } + 1).takeIf { it > 0 }
    val pulse by rememberInfiniteTransition(label = "podium").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "podium_scale"
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF28164F), Color(0xFF120B26), ObsidianVoid)))
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) }
                Text("Family Ranking", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Spacer(Modifier.size(48.dp))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Weekly", "Total").forEach { p ->
                    FilterChip(
                        selected = period == p,
                        onClick = { period = p },
                        label = { Text(p, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChampagneGold.copy(0.24f), selectedLabelColor = ChampagneGold),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (sorted.isNotEmpty()) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            listOf(1, 0, 2).forEach { pos ->
                                val f = sorted.getOrNull(pos)
                                val medalColor = when (pos) { 0 -> ChampagneGold; 1 -> Color(0xFFD0D7DE); else -> Color(0xFFCD7F32) }
                                Surface(
                                    color = medalColor.copy(0.16f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.4.dp, medalColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .graphicsLayer { if (pos == 0) { scaleX = pulse; scaleY = pulse } }
                                ) {
                                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("#${pos + 1}", color = medalColor, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                        if (f != null) {
                                            UserAvatarCircle(f.crestEmoji.ifBlank { "🛡️" }, f.photoUrl, size = if (pos == 0) 52.dp else 42.dp, borderColor = medalColor)
                                            Text(f.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(if (period == "Weekly") "${f.activityPoints}" else "${f.totalPoints}", color = medalColor, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                        } else {
                                            Text("—", color = TextMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    itemsIndexed(sorted.drop(3), key = { _, f -> f.id }) { idx, f ->
                        Surface(color = MidnightSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("#${idx + 4}", color = ElectricCyan, fontWeight = FontWeight.Black)
                                UserAvatarCircle(f.crestEmoji.ifBlank { "🛡️" }, f.photoUrl, size = 34.dp, borderColor = ChampagneGold)
                                Text(f.name, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(if (period == "Weekly") "${f.activityPoints} act" else "${f.totalPoints} pts", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            // Pinned My Family row at bottom
            Surface(color = Color(0xFF281A4E), border = BorderStroke(1.dp, ChampagneGold), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (myRank != null) "#$myRank" else "—", color = ChampagneGold, fontWeight = FontWeight.Black)
                    UserAvatarCircle(myFamily.crestEmoji.ifBlank { "🛡️" }, myFamily.photoUrl, size = 36.dp, borderColor = ChampagneGold)
                    Column(Modifier.weight(1f)) {
                        Text("${myFamily.name} (My Family)", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Text("Lv.${myFamily.level}", color = ElectricCyan, fontSize = 10.sp)
                    }
                    Text(if (period == "Weekly") "${myFamily.activityPoints} act" else "${myFamily.totalPoints} pts", color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
    }
}
