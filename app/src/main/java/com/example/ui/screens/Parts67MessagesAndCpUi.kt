package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FamilyDoc
import com.example.data.Parts678Repository
import com.example.data.PublicProfile
import com.example.data.RING_MIN_GUARD_POINTS
import com.example.data.ShopCatalogEntry
import com.example.data.UserAccount
import com.example.data.ZyroDomainRules
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Rendered cleanly at the top of MessagesScreen:
 * 1) Part 6 #22: Family Group Chat row with "Family" tag, unread count & mute-aware opening
 * 2) Part 7 #24: Incoming CP Ring & Mutual Divorce request cards with Accept / Reject
 * 3) Mutual Divorce trigger when user already has an active CP
 */
@Composable
fun Parts67MessagesBanner(
    account: UserAccount,
    profiles: List<PublicProfile>,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { Parts678Repository(context) }
    val db = remember(context) {
        FirebaseFirestore.getInstance(context.applicationContext.getString(com.example.R.string.firestore_database_id))
    }

    val incomingCp by repo.observeIncomingCpRequests(account.userId).collectAsState(initial = emptyList())
    val familyDoc by remember(account.familyId) {
        if (account.familyId.isBlank()) {
            kotlinx.coroutines.flow.flowOf<FamilyDoc?>(null)
        } else {
            db.collection("families").document(account.familyId).snapshots()
                .map { it.toObject(FamilyDoc::class.java) }
                .catch { emit(null) }
        }
    }.collectAsState(initial = null)
    val familyMsgs by remember(account.familyId) {
        if (account.familyId.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList())
        else repo.observeFamilyChat(account.familyId)
    }.collectAsState(initial = emptyList())

    var showFamilyChat by remember { mutableStateOf(false) }
    var familyMuted by remember { mutableStateOf(false) }
    var lastReadCount by remember { mutableStateOf(0) }
    var confirmDivorce by remember { mutableStateOf(false) }

    val unreadCount = (familyMsgs.size - lastReadCount).coerceAtLeast(0)

    if (showFamilyChat && familyDoc != null) {
        FamilyChatDialog(
            account = account,
            family = familyDoc!!,
            isMuted = familyMuted,
            onToggleMute = { familyMuted = !familyMuted },
            onToast = onToast,
            onDismiss = {
                lastReadCount = familyMsgs.size
                showFamilyChat = false
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Incoming CP / Ribbon / Divorce Requests (Part 7 #24)
        incomingCp.forEach { req ->
            val isDivorce = req.kind == "DIVORCE_REQUEST"
            val isRibbon = req.kind == "RIBBON_REQUEST"
            Surface(
                color = when {
                    isDivorce -> Color(0xFF3A1828)
                    isRibbon -> Color(0xFF1E1B4B)
                    else -> Color(0xFF2D1645)
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.2.dp,
                    when {
                        isDivorce -> RoseQuartz
                        isRibbon -> ElectricCyan
                        else -> ChampagneGold
                    }
                ),
                modifier = Modifier.fillMaxWidth().testTag("cp_request_card_${req.id}")
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserAvatarCircle(
                            req.fromAvatar,
                            req.fromDpUri,
                            size = 40.dp,
                            borderColor = when {
                                isDivorce -> RoseQuartz
                                isRibbon -> ElectricCyan
                                else -> ChampagneGold
                            }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                when {
                                    isDivorce -> "Divorce Request from ${req.fromName}"
                                    isRibbon -> "🎀 Ribbon Request from ${req.fromName}"
                                    else -> "CP Ring Request from ${req.fromName}"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            Text(
                                when {
                                    isDivorce -> "Accepting ends CP mutually. Rejecting keeps you CP."
                                    isRibbon -> "${req.ringName} • +${"%,d".format(req.ringCharm)} Charm • Guard: ${req.guardPointsAtSend}"
                                    else -> "${req.ringName} • +${"%,d".format(req.ringCharm)} Charm on accept • Guard: ${req.guardPointsAtSend}"
                                },
                                color = TextSecondary,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    repo.respondCpRingRequest(account, req, accept = false)
                                        .onSuccess { onToast(it) }
                                        .onFailure { onToast(it.message ?: "Failed") }
                                }
                            },
                            border = BorderStroke(1.dp, RoseQuartz.copy(0.7f)),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("cp_reject_btn")
                        ) { Text("Reject", color = RoseQuartz, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false) }
                        Button(
                            onClick = {
                                scope.launch {
                                    repo.respondCpRingRequest(account, req, accept = true)
                                        .onSuccess { onToast(it) }
                                        .onFailure { onToast(it.message ?: "Failed") }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ObsidianVoid),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("cp_accept_btn")
                        ) { Text("Accept", fontWeight = FontWeight.Black, fontSize = 12.sp, maxLines = 1, softWrap = false) }
                    }
                }
            }
        }

        // Active CP Bar with Mutual Divorce button
        if (account.cpPartnerZyroId.isNotBlank()) {
            Surface(
                color = Color(0xFF2B143D),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RoseQuartz.copy(0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Favorite, contentDescription = "CP Partner", tint = RoseQuartz, modifier = Modifier.size(18.dp))
                        Column {
                            Text("CP: ${account.cpPartnerName.ifBlank { account.cpPartnerZyroId }}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(account.cpRingName.ifBlank { "CP Ring" }, color = ChampagneGold, fontSize = 10.sp)
                        }
                    }
                    TextButton(onClick = { confirmDivorce = true }) {
                        Text("Divorce", color = RoseQuartz, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Family Group Chat Row with "Family" tag and unread count (Part 6 #22)
        if (familyDoc != null) {
            val fam = familyDoc!!
            val lastMsg = familyMsgs.lastOrNull()
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, EmeraldPulse.copy(0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        lastReadCount = familyMsgs.size
                        showFamilyChat = true
                    }
                    .testTag("messages_family_chat_row")
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    UserAvatarCircle(fam.crestEmoji.ifBlank { "🛡️" }, fam.photoUrl, size = 44.dp, borderColor = EmeraldPulse)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(fam.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Surface(color = EmeraldPulse.copy(0.22f), shape = RoundedCornerShape(50)) {
                                Text("Family", color = EmeraldPulse, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Text(
                            lastMsg?.let { "${it.senderName}: ${it.text}" } ?: "Members-only group chat • Tap to open",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (unreadCount > 0 && !familyMuted) {
                        Surface(color = RoseQuartz, shape = RoundedCornerShape(50)) {
                            Text("$unreadCount", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                        }
                    } else {
                        Icon(Icons.Filled.Group, contentDescription = "Family chat", tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (confirmDivorce) {
        AlertDialog(
            onDismissRequest = { confirmDivorce = false },
            containerColor = MidnightSurface,
            title = { Text("Send Divorce Request?", color = RoseQuartz, fontWeight = FontWeight.ExtraBold) },
            text = { Text("CP ends ONLY if your partner accepts your divorce request. If rejected or unanswered, you stay CP.", color = Color.White, fontSize = 12.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDivorce = false
                        val partner = profiles.firstOrNull { it.zyroId.equals(account.cpPartnerZyroId, true) }
                        if (partner == null) {
                            onToast("Partner profile not synced yet. Visit Friends first.")
                        } else {
                            scope.launch {
                                repo.sendDivorceRequest(account, partner)
                                    .onSuccess { onToast("Divorce request sent to ${partner.displayName}.") }
                                    .onFailure { onToast(it.message ?: "Failed to send request.") }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White)
                ) { Text("Send Request") }
            },
            dismissButton = { TextButton(onClick = { confirmDivorce = false }) { Text("Cancel") } }
        )
    }
}

/**
 * Part 7 #24: Shows ONLY eligible friends with >= 3,000 guard points with me!
 * Non-eligible friends are strictly hidden. Displays each eligible friend's points.
 */
@Composable
fun EligibleCpFriendsDialog(
    account: UserAccount,
    ringItem: ShopCatalogEntry,
    isRibbonMode: Boolean = false,
    onSent: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { Parts678Repository(context) }
    val db = remember(context) {
        FirebaseFirestore.getInstance(context.applicationContext.getString(com.example.R.string.firestore_database_id))
    }

    val minRequired = if (isRibbonMode) ZyroDomainRules.RIBBON_MIN_GUARD_POINTS else RING_MIN_GUARD_POINTS
    var loading by remember { mutableStateOf(true) }
    var eligibleFriends by remember { mutableStateOf<List<Pair<PublicProfile, Long>>>(emptyList()) }
    var sendingUid by remember { mutableStateOf<String?>(null) }
    var ribbonLabel by remember { mutableStateOf("BFF") }

    LaunchedEffect(account.userId, isRibbonMode) {
        loading = true
        val guardMap = repo.loadGuardPointsWithFriends(account.userId)
        val profs = runCatching {
            db.collection("publicProfiles").get().await().toObjects(PublicProfile::class.java)
        }.getOrDefault(emptyList())
        eligibleFriends = profs
            .filter { it.userId != account.userId }
            .mapNotNull { p ->
                val pts = guardMap[p.userId] ?: 0L
                if (pts >= minRequired) p to pts else null
            }
            .sortedByDescending { it.second }
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Column {
                Text("Use ${ringItem.name}", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(
                    if (isRibbonMode) "Eligible friends only (1,000+ Guard Charm)" else "Eligible friends only (3,000+ Guard points)",
                    color = ElectricCyan,
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isRibbonMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("BFF", "Brother", "Sister", "Bestie").forEach { lbl ->
                            val selected = ribbonLabel == lbl
                            Surface(
                                color = if (selected) ChampagneGold else Color(0xFF21163E),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (selected) ChampagneGold else Color.White.copy(0.25f)),
                                modifier = Modifier.clickable { ribbonLabel = lbl }
                            ) {
                                Text(
                                    lbl,
                                    color = if (selected) ObsidianVoid else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
                when {
                    loading -> Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(color = ChampagneGold, modifier = Modifier.size(28.dp))
                    }
                    eligibleFriends.isEmpty() -> Text(
                        if (isRibbonMode)
                            "No eligible friends yet. Gift a friend at least 1,000 Guard Charm before sending a Ribbon request."
                        else
                            "No eligible friends yet. You need at least 3,000 Guard points with a friend before sending a CP Ring request.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(250.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(eligibleFriends, key = { it.first.userId }) { (prof, pts) ->
                            Surface(
                                color = Color(0xFF21163E),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    UserAvatarCircle(prof.avatarEmoji, prof.customDpUri, size = 38.dp, borderColor = ChampagneGold)
                                    Column(Modifier.weight(1f)) {
                                        Text(prof.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                        Text("Guard Charm: ${"%,d".format(pts)}", color = EmeraldPulse, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        enabled = sendingUid == null,
                                        onClick = {
                                            sendingUid = prof.userId
                                            scope.launch {
                                                val res = if (isRibbonMode) {
                                                    repo.sendRibbonRequest(account, prof, ringItem, pts, ribbonLabel)
                                                } else {
                                                    repo.sendCpRingRequest(account, prof, ringItem, pts)
                                                }
                                                res.onSuccess {
                                                    onSent(
                                                        if (isRibbonMode) "Ribbon ($ribbonLabel) request sent to ${prof.displayName}!"
                                                        else "CP Request sent to ${prof.displayName}! Ring is now Pending in your bag."
                                                    )
                                                    onDismiss()
                                                }.onFailure {
                                                    sendingUid = null
                                                    onSent(it.message ?: "Failed to send request.")
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) { Text("Send", fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false) }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = ChampagneGold) } }
    )
}
