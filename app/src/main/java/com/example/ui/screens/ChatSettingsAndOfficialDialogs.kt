package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ChatSettingsState
import com.example.data.FriendRecord
import com.example.data.OfficialFeedCard
import com.example.data.SocialCatalog
import com.example.data.VisitorEntry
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

@Composable
fun ZyroChatSettingsDialog(
    target: FriendRecord?,
    displayTitle: String,
    settings: ChatSettingsState,
    onUpdateSettings: (ChatSettingsState) -> Unit,
    onOpenProfile: () -> Unit,
    onCreateGroupWithFriend: () -> Unit,
    onReportSubmit: (reason: String, details: String, proofUri: String) -> Unit,
    onClearHistory: () -> Unit,
    onDeleteFriend: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showAliasDialog by remember { mutableStateOf(false) }
    var showWallpaperDialog by remember { mutableStateOf(false) }
    var showBlockConfirm by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onUpdateSettings(settings.copy(customWallpaperUri = uri.toString(), wallpaperId = "custom"))
            onToast("Custom chat wallpaper applied")
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("chat_settings_screen")
        ) {
            Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Text("Chat Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }

            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 1. User card at top
                item {
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenProfile() }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            UserAvatarCircle(target?.avatarEmoji ?: "💬", target?.customDpUri.orEmpty(), size = 54.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(settings.alias.ifBlank { displayTitle }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    if (target != null) "${target.gender} · ${target.countryFlag} ${target.country}"
                                    else "Conversation participant",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElectricCyan
                                )
                            }
                            Text("Profile ›", color = ChampagneGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                // 2. Change Alias
                item {
                    ChatSettingRow(Icons.Filled.Edit, "Change Alias", settings.alias.ifBlank { "Set a private nickname" }) {
                        showAliasDialog = true
                    }
                }
                // 3. Group Chat
                item {
                    ChatSettingRow(Icons.Filled.Group, "Group Chat", "Create a group with this friend or view common groups") {
                        onCreateGroupWithFriend()
                    }
                }
                // 4. Choose the background
                item {
                    ChatSettingRow(Icons.Filled.Image, "Choose the background", "ZYRO wallpapers or phone gallery") {
                        showWallpaperDialog = true
                    }
                }
                // 5. Mute Notification
                item {
                    ChatSettingSwitch(Icons.Filled.NotificationsOff, "Mute Notification", "Silence alerts and sound for this chat", settings.muted) {
                        onUpdateSettings(settings.copy(muted = it))
                    }
                }
                // 6. Block gaming invitation
                item {
                    ChatSettingSwitch(Icons.Filled.SportsEsports, "Block his/her gaming invitation", "Silently hide game and room invites", settings.blockGameInvites) {
                        onUpdateSettings(settings.copy(blockGameInvites = it))
                    }
                }
                // 7. Block
                item {
                    ChatSettingSwitch(Icons.Filled.Block, "Block", "Prevent messages, calls, invites & requests", settings.blocked) { wantBlock ->
                        if (wantBlock) showBlockConfirm = true
                        else onUpdateSettings(settings.copy(blocked = false))
                    }
                }
                // 8. Report this user
                item {
                    ChatSettingRow(Icons.Filled.Flag, "Report this user", "Submit reason & optional proof screenshot") {
                        showReportDialog = true
                    }
                }
                // 9. Clear chat history & Delete friend
                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onClearHistory(); onToast("Chat history cleared") },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Clear History") }
                        Button(
                            onClick = { onDeleteFriend(); onDismiss() },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Delete Friend")
                        }
                    }
                }
            }
        }
    }

    if (showAliasDialog) {
        var draft by remember { mutableStateOf(settings.alias) }
        AlertDialog(
            onDismissRequest = { showAliasDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Change Alias") },
            text = { OutlinedTextField(value = draft, onValueChange = { if (it.length <= 24) draft = it }, label = { Text("Private nickname") }, singleLine = true) },
            confirmButton = {
                Button(onClick = {
                    onUpdateSettings(settings.copy(alias = draft.trim()))
                    showAliasDialog = false
                    onToast("Alias saved")
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAliasDialog = false }) { Text("Cancel") } }
        )
    }

    if (showWallpaperDialog) {
        AlertDialog(
            onDismissRequest = { showWallpaperDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Choose Chat Wallpaper") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SocialCatalog.chatWallpapers, key = { it.first }) { (id, label, colorHex) ->
                            val selected = settings.wallpaperId == id
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                                onUpdateSettings(settings.copy(wallpaperId = id, customWallpaperUri = ""))
                                showWallpaperDialog = false
                                onToast("Wallpaper set to $label")
                            }) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(colorHex))
                                        .border(if (selected) 2.dp else 1.dp, if (selected) ChampagneGold else SubtleBorder, RoundedCornerShape(12.dp))
                                )
                                Text(label, fontSize = 10.sp, color = TextSecondary)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            showWallpaperDialog = false
                            wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Choose from Phone Gallery") }
                }
            },
            confirmButton = { TextButton(onClick = { showWallpaperDialog = false }) { Text("Close") } }
        )
    }

    if (showBlockConfirm) {
        AlertDialog(
            onDismissRequest = { showBlockConfirm = false },
            containerColor = MidnightSurface,
            title = { Text("Block $displayTitle?") },
            text = { Text("They will no longer be able to message, invite, or send friend requests to you. You can unblock anytime.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                    onClick = {
                        onUpdateSettings(settings.copy(blocked = true))
                        showBlockConfirm = false
                        onToast("User blocked")
                    }
                ) { Text("Block") }
            },
            dismissButton = { TextButton(onClick = { showBlockConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showReportDialog) {
        ZyroReportDmDialog(
            displayTitle = displayTitle,
            alreadyBlocked = settings.blocked,
            onBlacklist = {
                onUpdateSettings(settings.copy(blocked = true))
                showReportDialog = false
                onToast("$displayTitle added to blacklist.")
            },
            onSubmitReport = { reason, details, proofUri, blockToo ->
                if (blockToo) onUpdateSettings(settings.copy(blocked = true))
                onReportSubmit(reason, details, proofUri)
                showReportDialog = false
                onToast("Report received! Check ZYRO Guard for status updates.")
            },
            onDismiss = { showReportDialog = false }
        )
    }
}

@Composable
private fun ZyroReportDmDialog(
    displayTitle: String,
    alreadyBlocked: Boolean,
    onBlacklist: () -> Unit,
    onSubmitReport: (reason: String, details: String, proofUri: String, blockToo: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var step by remember { mutableStateOf(0) } // 0 = deal choice, 1 = full official report form
    val reportReasons = remember {
        listOf(
            "Pornographic",
            "Illegal or Violence",
            "Politically Sensitive",
            "Verbal Abuse",
            "Harmful to Minors",
            "Bullying",
            "Scam",
            "Violation of Rights",
            "Others"
        )
    }
    var selectedReason by remember { mutableStateOf(reportReasons[3]) }
    var blockPlayer by remember { mutableStateOf(true) }
    var includeChatEvidence by remember { mutableStateOf(true) }
    var details by remember { mutableStateOf("") }
    var proofUris by remember { mutableStateOf<List<String>>(emptyList()) }
    val proofPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            proofUris = (proofUris + uris.map { it.toString() }).distinct().take(4)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("report_dm_dialog")
        ) {
            Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (step == 1) step = 0 else onDismiss() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        "Report DM · $displayTitle",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (step == 0) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "How would you like to deal with this?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    ChatSettingRow(
                        icon = Icons.Filled.Flag,
                        title = "Submit an official report",
                        subtitle = "Send reason & evidence to Admin & ZYRO Guard"
                    ) { step = 1 }
                    ChatSettingRow(
                        icon = Icons.Filled.Block,
                        title = "Add account to blacklist",
                        subtitle = if (alreadyBlocked) "Already blocked" else "They will no longer be able to send you messages."
                    ) { onBlacklist() }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            "Please select the reason",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(reportReasons) { reason ->
                        val active = selectedReason == reason
                        Surface(
                            color = if (active) RoseQuartz.copy(0.14f) else MidnightSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (active) RoseQuartz else SubtleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReason = reason }
                                .testTag("report_reason_${reason.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(reason, style = MaterialTheme.typography.bodyMedium, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
                                RadioButton(
                                    selected = active,
                                    onClick = { selectedReason = reason },
                                    colors = RadioButtonDefaults.colors(selectedColor = RoseQuartz)
                                )
                            }
                        }
                    }
                    item {
                        ChatSettingSwitch(
                            icon = Icons.Filled.Block,
                            title = "Block this player",
                            subtitle = "Stop messages, invites, and friend requests",
                            checked = blockPlayer,
                            onCheckedChange = { blockPlayer = it }
                        )
                    }
                    item {
                        ChatSettingSwitch(
                            icon = Icons.Filled.Verified,
                            title = "Attach recent chat evidence",
                            subtitle = "Improves report review accuracy & speed",
                            checked = includeChatEvidence,
                            onCheckedChange = { includeChatEvidence = it }
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = details,
                            onValueChange = { if (it.length <= 400) details = it },
                            label = { Text("Enter report details") },
                            placeholder = { Text("Please provide as much details as possible so we can help you resolve the issue...") },
                            minLines = 3,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("report_details_input")
                        )
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Upload pictures or videos as evidence", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text("${proofUris.size}/4", color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                proofUris.forEachIndexed { idx, _ ->
                                    Surface(
                                        color = EmeraldPulse.copy(0.2f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, EmeraldPulse),
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("✓ #${idx + 1}", color = EmeraldPulse, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                if (proofUris.size < 4) {
                                    Surface(
                                        color = VelvetSlate,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, SubtleBorder),
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clickable {
                                                proofPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                                )
                                            }
                                            .testTag("report_add_evidence_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Add, contentDescription = "Add evidence media", tint = ElectricCyan)
                                        }
                                    }
                                }
                            }
                            Text(
                                "Your game, voice, and chat records may be used as evidence for processing reported content.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
                Surface(color = MidnightSurface, border = BorderStroke(1.dp, SubtleBorder), modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        Button(
                            onClick = {
                                val enrichedDetails = buildString {
                                    if (includeChatEvidence) append("[Chat Evidence Attached] ")
                                    append(details.trim())
                                }
                                onSubmitReport(
                                    selectedReason,
                                    enrichedDetails,
                                    proofUris.joinToString(","),
                                    blockPlayer
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("report_submit_official_btn")
                        ) {
                            Text("Submit Official Report", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatSettingRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = ChampagneGold)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Text("›", fontSize = 18.sp, color = TextMuted)
        }
    }
}

@Composable
private fun ChatSettingSwitch(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = ElectricCyan)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun OfficialZyroFeedDialog(
    cards: List<OfficialFeedCard>,
    rechargeWebsiteUrl: String,
    onOpenSupport: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Icon(Icons.Filled.Verified, contentDescription = "Official", tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ZYRO Official", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
            LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(cards, key = { it.id }) { card ->
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(card.kind.replace("_", " "), fontSize = 10.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                if (card.dateRange.isNotBlank()) Text(card.dateRange, fontSize = 10.sp, color = TextMuted)
                            }
                            Text(card.title, style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                            Text(card.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            TextButton(onClick = { onToast("${card.title} opened") }) {
                                Text(card.actionLabel, color = ElectricCyan, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (rechargeWebsiteUrl.startsWith("https://", ignoreCase = true)) {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rechargeWebsiteUrl))) }
                            } else onToast("Official website URL can be set in Owner Panel.")
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Website", fontSize = 12.sp) }
                    OutlinedButton(onClick = { onToast("Help Center opened") }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Help Center", fontSize = 12.sp)
                    }
                    Button(onClick = onOpenSupport, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Contact", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun VisitorsLogDialog(
    visitors: List<VisitorEntry>,
    unlocked: Boolean,
    onUnlockShop: () -> Unit,
    onOpenVisitor: (VisitorEntry) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = Color(0xFF140D2A),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(0.92f).testTag("visitors_log_dialog")
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(Color(0xFF332061), Color(0xFF180F33), Color(0xFF120B26))))
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Visitors", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Black)
                    TextButton(onClick = onDismiss) { Text("Close", color = ChampagneGold) }
                }

                // 3 Overlapping Circular Visitor Avatars
                Row(horizontalArrangement = Arrangement.spacedBy((-14).dp), verticalAlignment = Alignment.CenterVertically) {
                    val previewList = visitors.take(3)
                    if (previewList.isEmpty()) {
                        listOf("🦋", "🎮", "👑").forEach { em ->
                            Box(
                                modifier = Modifier.size(60.dp).clip(CircleShape).background(Color(0xFF2E1E60)).border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) { Text(em, fontSize = 26.sp) }
                        }
                    } else {
                        previewList.forEach { v ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2E1E60))
                                    .border(2.dp, if (v.isVip) RoseQuartz else Color.White, CircleShape)
                                    .clickable(enabled = unlocked) { onOpenVisitor(v) },
                                contentAlignment = Alignment.Center
                            ) { Text(v.avatarEmoji, fontSize = 26.sp) }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "You have ${if (unlocked) visitors.size else 9138} visitors",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "${visitors.size.coerceAtLeast(3)} visited recently · 5 active friends",
                        color = Color(0xFFD6CEEE),
                        fontSize = 12.sp
                    )
                }

                if (!unlocked) {
                    Button(
                        onClick = {
                            onDismiss()
                            onUnlockShop()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9), contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("buy_visitor_notebook_btn")
                    ) {
                        Text("Buy a Visitor Notebook to get visitor info", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        visitors.forEach { v ->
                            Surface(
                                color = VelvetSlate,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().clickable { onOpenVisitor(v) }
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(v.avatarEmoji, fontSize = 22.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(v.displayName, fontWeight = FontWeight.Bold, color = if (v.isVip) RoseQuartz else MaterialTheme.colorScheme.onSurface)
                                        Text("ID: ${v.zyroId} · ${v.timeLabel}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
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
