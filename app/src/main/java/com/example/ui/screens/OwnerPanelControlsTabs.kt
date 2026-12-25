package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.R
import com.example.data.FamilyDoc
import com.example.data.FamilyMemberDoc
import com.example.data.MovementPost
import com.example.data.Parts678Repository
import com.example.data.ReportItem
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.data.formatDurationRemaining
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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class OwnerConfirmAction(
    val title: String,
    val message: String,
    val confirmLabel: String,
    val isDestructive: Boolean = false,
    val onConfirm: () -> Unit
)

@Composable
private fun rememberParts678Repo(): Parts678Repository {
    val ctx = LocalContext.current
    return remember(ctx) { Parts678Repository(ctx) }
}

@Composable
private fun rememberNamedDb(): FirebaseFirestore {
    val ctx = LocalContext.current
    return remember(ctx) {
        FirebaseFirestore.getInstance(ctx.applicationContext.getString(R.string.firestore_database_id))
    }
}

@Composable
private fun OwnerConfirmDialog(pending: OwnerConfirmAction?, onDismiss: () -> Unit) {
    if (pending == null) return
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Text(
                pending.title,
                color = if (pending.isDestructive) CrimsonAlert else ChampagneGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = { Text(pending.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary) },
        confirmButton = {
            Button(
                onClick = {
                    val act = pending.onConfirm
                    onDismiss()
                    act()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (pending.isDestructive) CrimsonAlert else ChampagneGold,
                    contentColor = if (pending.isDestructive) Color.White else ObsidianVoid
                ),
                modifier = Modifier.height(48.dp).testTag("owner_confirm_dialog_ok")
            ) { Text(pending.confirmLabel, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerUsersControlTab(
    ownerZyroId: String,
    onAdjustCoins: (targetZyroId: String, deltaAmount: Long, reason: String) -> Unit,
    onGrantVipDays: (targetZyroId: String, days: Int) -> Unit,
    onSetZyroOwnerFrame: (targetZyroId: String, grant: Boolean) -> Unit,
    onSetZyroOwnerEntrance: (targetZyroId: String, grant: Boolean) -> Unit = { _, _ -> },
    onSetZyroOwnerSeat: (targetZyroId: String, grant: Boolean) -> Unit = { _, _ -> },
    onToast: (String) -> Unit
) {
    val repo = rememberParts678Repo()
    val scope = rememberCoroutineScope()

    var searchId by remember { mutableStateOf("") }
    var foundUser by remember { mutableStateOf<UserAccount?>(null) }
    var bannedUsers by remember { mutableStateOf<List<UserAccount>>(emptyList()) }
    var banReason by remember { mutableStateOf("") }
    var selectedDurationIdx by remember { mutableStateOf(1) }
    var coinDelta by remember { mutableStateOf("1000") }
    var coinReason by remember { mutableStateOf("Owner adjustment") }
    var assetKind by remember { mutableStateOf("FRAME") }
    var assetValue by remember { mutableStateOf("frame_royal_vip") }
    var assetDays by remember { mutableStateOf("7") }
    var vipDays by remember { mutableStateOf("7") }
    var confirmAction by remember { mutableStateOf<OwnerConfirmAction?>(null) }

    val durations = listOf(
        "1 Hour" to 3_600_000L,
        "1 Day" to 86_400_000L,
        "7 Days" to 7 * 86_400_000L,
        "30 Days" to 30 * 86_400_000L,
        "Permanent" to null
    )

    fun reloadBans() {
        scope.launch {
            repo.ownerLoadBannedUsers().onSuccess { bannedUsers = it }
        }
    }

    LaunchedEffect(Unit) { reloadBans() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Search & Control User by ZYRO ID", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = searchId,
                        onValueChange = { searchId = it.uppercase(Locale.US) },
                        label = { Text("ZYRO ID") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("owner_user_search_input")
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                repo.ownerSearchUserByZyroId(searchId)
                                    .onSuccess {
                                        foundUser = it
                                        if (it == null) onToast("No user found for ${searchId.trim()}")
                                    }
                                    .onFailure { onToast(it.message ?: "Lookup failed") }
                            }
                        },
                        modifier = Modifier.height(48.dp).testTag("owner_user_search_btn")
                    ) { Text("Find") }
                }

                foundUser?.let { target ->
                    val isSelfOwner = target.zyroId.equals(ownerZyroId, ignoreCase = true)
                    Surface(color = ObsidianVoid, shape = MaterialTheme.shapes.medium, border = BorderStroke(1.dp, SubtleBorder)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${target.avatarEmoji} ${target.displayName} (${target.zyroId})", color = ElectricCyan, fontWeight = FontWeight.Bold)
                            Text(
                                "Gold: ${"%,d".format(target.goldCoins)} · Ban: ${target.banStatus} · Disabled: ${target.disabled} · Title: ${target.activeTitle.ifBlank { "None" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (target.banUntilMs > 0L && target.banStatus == "TIMED") {
                                Text("Time left: ${formatDurationRemaining(target.banUntilMs)}", style = MaterialTheme.typography.labelSmall, color = RoseQuartz)
                            }
                            if (isSelfOwner) {
                                Text("Protected: App owner ID can never be banned or disabled.", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = banReason,
                        onValueChange = { if (it.length <= 280) banReason = it },
                        label = { Text("Ban / Disable reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("owner_ban_reason_input")
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        durations.forEachIndexed { idx, (label, _) ->
                            FilterChip(
                                selected = selectedDurationIdx == idx,
                                onClick = { selectedDurationIdx = idx },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonAlert.copy(alpha = 0.25f),
                                    selectedLabelColor = RoseQuartz
                                )
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (isSelfOwner) {
                                    onToast("App owner ID can never be banned.")
                                    return@Button
                                }
                                val (lbl, ms) = durations[selectedDurationIdx]
                                confirmAction = OwnerConfirmAction(
                                    title = "Confirm Ban (${target.zyroId})",
                                    message = "Ban ${target.displayName} for $lbl?\nReason: ${banReason.ifBlank { "Policy violation" }}",
                                    confirmLabel = "Ban User",
                                    isDestructive = true
                                ) {
                                    scope.launch {
                                        repo.ownerBanUser(ownerZyroId, target.zyroId, ms, banReason.ifBlank { "Policy violation" })
                                            .onSuccess {
                                                onToast("Banned ${target.zyroId} ($lbl)")
                                                repo.ownerSearchUserByZyroId(target.zyroId).onSuccess { foundUser = it }
                                                reloadBans()
                                            }
                                            .onFailure { onToast(it.message ?: "Ban failed") }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                            modifier = Modifier.height(48.dp).testTag("owner_apply_ban_btn")
                        ) { Text("Ban") }

                        OutlinedButton(
                            onClick = {
                                if (!target.disabled && isSelfOwner) {
                                    onToast("App owner ID can never be banned.")
                                    return@OutlinedButton
                                }
                                val nextDisable = !target.disabled
                                confirmAction = OwnerConfirmAction(
                                    title = if (nextDisable) "Disable ID" else "Re-enable ID",
                                    message = "${if (nextDisable) "Disable" else "Re-enable"} ${target.zyroId} (${target.displayName})?",
                                    confirmLabel = if (nextDisable) "Disable" else "Enable",
                                    isDestructive = nextDisable
                                ) {
                                    scope.launch {
                                        repo.ownerToggleDisabled(ownerZyroId, target.zyroId, nextDisable, banReason)
                                            .onSuccess {
                                                onToast("${target.zyroId} disabled=$nextDisable")
                                                repo.ownerSearchUserByZyroId(target.zyroId).onSuccess { foundUser = it }
                                                reloadBans()
                                            }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                }
                            },
                            modifier = Modifier.height(48.dp).testTag("owner_toggle_disable_btn")
                        ) { Text(if (target.disabled) "Re-enable ID" else "Disable ID") }

                        OutlinedButton(
                            onClick = {
                                confirmAction = OwnerConfirmAction(
                                    title = "Unban ${target.zyroId}",
                                    message = "Remove all bans and re-enable ${target.displayName}?",
                                    confirmLabel = "Unban"
                                ) {
                                    scope.launch {
                                        repo.ownerUnbanUser(ownerZyroId, target.zyroId)
                                            .onSuccess {
                                                onToast("Unbanned ${target.zyroId}")
                                                repo.ownerSearchUserByZyroId(target.zyroId).onSuccess { foundUser = it }
                                                reloadBans()
                                            }
                                            .onFailure { onToast(it.message ?: "Unban failed") }
                                    }
                                }
                            },
                            modifier = Modifier.height(48.dp).testTag("owner_unban_btn")
                        ) { Text("Unban", color = EmeraldPulse) }
                    }

                    HorizontalDivider(color = SubtleBorder)
                    Text("Give / Take Coins", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = coinDelta,
                            onValueChange = { coinDelta = it.filter { c -> c.isDigit() || c == '-' } },
                            label = { Text("Amount (+/-)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = coinReason,
                            onValueChange = { coinReason = it.take(80) },
                            label = { Text("Reason") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            val delta = coinDelta.toLongOrNull() ?: 0L
                            if (delta == 0L) return@Button
                            confirmAction = OwnerConfirmAction(
                                title = "Confirm Coin Adjustment",
                                message = "Apply ${if (delta > 0) "+" else ""}${"%,d".format(delta)} Gold to ${target.zyroId}?\nReason: $coinReason",
                                confirmLabel = "Apply Coins",
                                isDestructive = delta < 0L
                            ) {
                                onAdjustCoins(target.zyroId, delta, coinReason)
                                scope.launch {
                                    repo.recordOwnerAuditLog(ownerZyroId, "COIN_ADJUST", "ECONOMY", target.userId, target.zyroId, "delta=$delta ($coinReason)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_adjust_coins_btn")
                    ) { Text("Apply Coin Change", fontWeight = FontWeight.Bold) }

                    HorizontalDivider(color = SubtleBorder)
                    Text("Grant Frame / Ring / Title / VIP", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("FRAME", "RING", "TITLE").forEach { k ->
                            FilterChip(selected = assetKind == k, onClick = { assetKind = k }, label = { Text(k) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = assetValue,
                            onValueChange = { assetValue = it },
                            label = { Text(if (assetKind == "TITLE") "Title text" else "Item ID") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = assetDays,
                            onValueChange = { assetDays = it.filter(Char::isDigit) },
                            label = { Text("Days") },
                            singleLine = true,
                            modifier = Modifier.width(84.dp)
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val days = assetDays.toIntOrNull()?.coerceIn(1, 365) ?: 7
                                if (assetValue.isBlank()) return@Button
                                confirmAction = OwnerConfirmAction(
                                    title = "Grant $assetKind",
                                    message = "Grant $assetKind '$assetValue' (${days}d) to ${target.zyroId}?",
                                    confirmLabel = "Grant"
                                ) {
                                    scope.launch {
                                        repo.ownerGrantAsset(ownerZyroId, target.zyroId, assetKind, assetValue.trim(), days)
                                            .onSuccess { onToast("Granted $assetKind to ${target.zyroId}") }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Grant Asset") }

                        OutlinedButton(
                            onClick = {
                                val d = vipDays.toIntOrNull()?.coerceIn(1, 365) ?: 7
                                confirmAction = OwnerConfirmAction(
                                    title = "Grant VIP ($d days)",
                                    message = "Grant $d VIP days to ${target.zyroId}?",
                                    confirmLabel = "Grant VIP"
                                ) {
                                    onGrantVipDays(target.zyroId, d)
                                    scope.launch { repo.recordOwnerAuditLog(ownerZyroId, "GRANT_VIP", "ECONOMY", target.userId, target.zyroId, "$d days") }
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) { Text("VIP ${vipDays}d") }

                        OutlinedButton(
                            onClick = { onSetZyroOwnerFrame(target.zyroId, true) },
                            modifier = Modifier.height(48.dp)
                        ) { Text("ZYRO Frame") }
                        OutlinedButton(
                            onClick = { onSetZyroOwnerEntrance(target.zyroId, true) },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Royal Entry") }
                        OutlinedButton(
                            onClick = { onSetZyroOwnerSeat(target.zyroId, true) },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Royal Seat") }
                    }
                    OutlinedTextField(
                        value = vipDays,
                        onValueChange = { vipDays = it.filter(Char::isDigit) },
                        label = { Text("VIP duration (days)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Ban List
        Card(
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Banned / Disabled Users (${bannedUsers.size})", style = MaterialTheme.typography.titleSmall, color = RoseQuartz, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { reloadBans() }, modifier = Modifier.height(48.dp)) { Text("Refresh") }
                }
                if (bannedUsers.isEmpty()) {
                    Text("No banned or disabled users.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    bannedUsers.forEach { bu ->
                        Surface(color = VelvetSlate, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${bu.displayName} (${bu.zyroId})", fontWeight = FontWeight.Bold, color = ChampagneGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val rem = if (bu.disabled) "Disabled" else if (bu.banUntilMs > 0L) formatDurationRemaining(bu.banUntilMs) else bu.banStatus
                                    Text("$rem · ${bu.banReason.ifBlank { "No reason" }}", style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 2)
                                }
                                OutlinedButton(
                                    onClick = {
                                        confirmAction = OwnerConfirmAction(
                                            title = "Unban ${bu.zyroId}",
                                            message = "Restore access for ${bu.displayName}?",
                                            confirmLabel = "Unban"
                                        ) {
                                            scope.launch {
                                                repo.ownerUnbanUser(ownerZyroId, bu.zyroId)
                                                    .onSuccess { onToast("Unbanned ${bu.zyroId}"); reloadBans() }
                                                    .onFailure { onToast(it.message ?: "Failed") }
                                            }
                                        }
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Unban", color = EmeraldPulse) }
                            }
                        }
                    }
                }
            }
        }
    }

    OwnerConfirmDialog(confirmAction) { confirmAction = null }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerRoomsControlTab(
    ownerZyroId: String,
    rooms: List<RoomDoc>,
    onToast: (String) -> Unit
) {
    val repo = rememberParts678Repo()
    val scope = rememberCoroutineScope()
    var searchRoomId by remember { mutableStateOf("") }
    var confirmAction by remember { mutableStateOf<OwnerConfirmAction?>(null) }

    val filtered = remember(rooms, searchRoomId) {
        val q = searchRoomId.trim()
        if (q.isBlank()) rooms else rooms.filter { it.id.contains(q, true) || it.title.contains(q, true) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = searchRoomId,
            onValueChange = { searchRoomId = it },
            label = { Text("Search by Room ID or Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("owner_room_search_input")
        )
        if (filtered.isEmpty()) {
            Text("No matching rooms.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        filtered.forEach { room ->
            val blocked = room.closedByOwner || room.blockedPermanently || room.blockedUntilMs > System.currentTimeMillis()
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                border = BorderStroke(1.dp, if (blocked) CrimsonAlert else SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(room.title.ifBlank { "Untitled Room" }, fontWeight = FontWeight.Bold, color = ChampagneGold)
                    Text("ID: ${room.id} · Owner: ${room.ownerName} · Blocked: $blocked", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = {
                                confirmAction = OwnerConfirmAction(
                                    title = "Close Room Now",
                                    message = "Close '${room.title}' immediately and remove everyone?",
                                    confirmLabel = "Close Now",
                                    isDestructive = true
                                ) {
                                    scope.launch {
                                        repo.ownerBlockOrReopenRoom(ownerZyroId, room.id, false, 3_600_000L, false)
                                            .onSuccess { onToast("Closed ${room.title} (1h block)") }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                            modifier = Modifier.height(48.dp)
                        ) { Text("Close 1H") }
                        OutlinedButton(
                            onClick = {
                                confirmAction = OwnerConfirmAction(
                                    title = "Block Permanently",
                                    message = "Permanently block room '${room.title}'?",
                                    confirmLabel = "Block Perm",
                                    isDestructive = true
                                ) {
                                    scope.launch {
                                        repo.ownerBlockOrReopenRoom(ownerZyroId, room.id, true, null, false)
                                            .onSuccess { onToast("Blocked ${room.title} permanently") }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Block Perm", color = RoseQuartz) }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    repo.ownerBlockOrReopenRoom(ownerZyroId, room.id, false, null, true)
                                        .onSuccess { onToast("Reopened ${room.title}") }
                                        .onFailure { onToast(it.message ?: "Failed") }
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Reopen", color = EmeraldPulse) }
                        OutlinedButton(
                            onClick = {
                                confirmAction = OwnerConfirmAction(
                                    title = "Clear Room Data",
                                    message = "Clear name, photo, announcement, music, and chat in '${room.title}'?",
                                    confirmLabel = "Clear All",
                                    isDestructive = true
                                ) {
                                    scope.launch {
                                        repo.ownerClearRoomFields(ownerZyroId, room.id, clearChat = true)
                                            .onSuccess { onToast("Cleared room content") }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Clear Content") }
                    }
                }
            }
        }
    }
    OwnerConfirmDialog(confirmAction) { confirmAction = null }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerFamiliesControlTab(
    ownerZyroId: String,
    onToast: (String) -> Unit
) {
    val db = rememberNamedDb()
    val repo = rememberParts678Repo()
    val scope = rememberCoroutineScope()

    val families by remember(db) {
        db.collection("families").snapshots()
            .map { it.toObjects(FamilyDoc::class.java) }
            .catch { emit(emptyList()) }
    }.collectAsState(initial = emptyList())

    var searchFamilyId by remember { mutableStateOf("") }
    var leaderZyroInput by remember { mutableStateOf("") }
    var removeMemberUidInput by remember { mutableStateOf("") }
    var expandedFamilyId by remember { mutableStateOf<String?>(null) }
    var wipeStep by remember { mutableStateOf(0) }
    var confirmAction by remember { mutableStateOf<OwnerConfirmAction?>(null) }

    val filtered = remember(families, searchFamilyId) {
        val q = searchFamilyId.trim()
        if (q.isBlank()) families else families.filter { it.id.contains(q, true) || it.name.contains(q, true) || it.tag.contains(q, true) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CrimsonAlert.copy(alpha = 0.14f)),
            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Fresh Start — Delete All Families", style = MaterialTheme.typography.titleSmall, color = CrimsonAlert, fontWeight = FontWeight.Bold)
                Text(
                    "Deletes all families, members, chat, tasks, and rankings ONLY. Never touches user accounts or coins. Requires double confirmation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Button(
                    onClick = { wipeStep = 1 },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_wipe_all_families_btn")
                ) { Text("Delete All Families (Fresh Start)", fontWeight = FontWeight.Bold) }
            }
        }

        OutlinedTextField(
            value = searchFamilyId,
            onValueChange = { searchFamilyId = it },
            label = { Text("Search by Family ID, Name, or Tag") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("owner_family_search_input")
        )

        if (filtered.isEmpty()) {
            Text("No families found.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        filtered.forEach { fam ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                border = BorderStroke(1.dp, if (fam.suspended) RoseQuartz else SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${fam.crestEmoji} ${fam.name} [${fam.tag}]", fontWeight = FontWeight.Bold, color = ChampagneGold)
                    Text("ID: ${fam.id} · Leader: ${fam.leaderZyroId} · Members: ${fam.memberCount} · Suspended: ${fam.suspended}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                confirmAction = OwnerConfirmAction(
                                    title = if (fam.suspended) "Unsuspend Family" else "Suspend Family",
                                    message = "${if (fam.suspended) "Unsuspend" else "Suspend"} ${fam.name}?",
                                    confirmLabel = if (fam.suspended) "Unsuspend" else "Suspend",
                                    isDestructive = !fam.suspended
                                ) {
                                    scope.launch {
                                        repo.suspendOrDeleteFamily(fam.id, deletePermanently = false, suspend = !fam.suspended, actorZyroId = ownerZyroId)
                                            .onSuccess { onToast("Updated ${fam.name}") }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) { Text(if (fam.suspended) "Unsuspend" else "Suspend") }

                        OutlinedButton(
                            onClick = {
                                confirmAction = OwnerConfirmAction(
                                    title = "Reset Identity",
                                    message = "Reset name, photo, and announcement for ${fam.name}?",
                                    confirmLabel = "Reset",
                                    isDestructive = true
                                ) {
                                    scope.launch {
                                        repo.resetFamilyIdentity(fam.id, ownerZyroId)
                                            .onSuccess { onToast("Reset identity for ${fam.id}") }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Reset Name/Photo") }

                        Button(
                            onClick = {
                                confirmAction = OwnerConfirmAction(
                                    title = "Delete Family Permanently",
                                    message = "Delete ${fam.name} (${fam.id}), members, chat, and tasks?",
                                    confirmLabel = "Delete",
                                    isDestructive = true
                                ) {
                                    scope.launch {
                                        repo.suspendOrDeleteFamily(fam.id, deletePermanently = true, suspend = false, actorZyroId = ownerZyroId)
                                            .onSuccess { onToast("Deleted ${fam.name}") }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                            modifier = Modifier.height(48.dp)
                        ) { Text("Delete") }

                        TextButton(
                            onClick = { expandedFamilyId = if (expandedFamilyId == fam.id) null else fam.id },
                            modifier = Modifier.height(48.dp)
                        ) { Text(if (expandedFamilyId == fam.id) "Hide Controls" else "Members / Leader") }
                    }

                    if (expandedFamilyId == fam.id) {
                        val members by remember(fam.id) { repo.observeFamilyMembers(fam.id) }.collectAsState(initial = emptyList<FamilyMemberDoc>())
                        HorizontalDivider(color = SubtleBorder)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = leaderZyroInput,
                                onValueChange = { leaderZyroInput = it.uppercase(Locale.US) },
                                label = { Text("New Leader ZYRO ID") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (leaderZyroInput.isBlank()) return@Button
                                    confirmAction = OwnerConfirmAction(
                                        title = "Transfer Leader",
                                        message = "Make $leaderZyroInput the leader of ${fam.name}?",
                                        confirmLabel = "Transfer"
                                    ) {
                                        scope.launch {
                                            repo.transferFamilyLeader(fam.id, leaderZyroInput, ownerZyroId)
                                                .onSuccess { onToast("Leader changed to $leaderZyroInput"); leaderZyroInput = "" }
                                                .onFailure { onToast(it.message ?: "Failed") }
                                        }
                                    }
                                },
                                modifier = Modifier.height(48.dp)
                            ) { Text("Set Leader") }
                        }
                        if (members.isEmpty()) {
                            OutlinedTextField(
                                value = removeMemberUidInput,
                                onValueChange = { removeMemberUidInput = it },
                                label = { Text("Member UID to remove") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedButton(
                                onClick = {
                                    if (removeMemberUidInput.isBlank()) return@OutlinedButton
                                    scope.launch {
                                        repo.removeFamilyMember(fam.id, removeMemberUidInput.trim(), ownerZyroId, isOwnerPanel = true)
                                            .onSuccess { onToast("Removed member"); removeMemberUidInput = "" }
                                            .onFailure { onToast(it.message ?: "Failed") }
                                    }
                                },
                                modifier = Modifier.height(48.dp)
                            ) { Text("Remove UID") }
                        } else {
                            members.forEach { m ->
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${m.displayName.ifBlank { m.zyroId }} (${m.role})", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
                                    if (m.uid != fam.leaderUid) {
                                        TextButton(
                                            onClick = {
                                                confirmAction = OwnerConfirmAction(
                                                    title = "Remove Member",
                                                    message = "Remove ${m.displayName.ifBlank { m.zyroId }} from ${fam.name}?",
                                                    confirmLabel = "Remove",
                                                    isDestructive = true
                                                ) {
                                                    scope.launch {
                                                        repo.removeFamilyMember(fam.id, m.uid, ownerZyroId, isOwnerPanel = true)
                                                            .onSuccess { onToast("Removed member") }
                                                            .onFailure { onToast(it.message ?: "Failed") }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) { Text("Remove", color = RoseQuartz) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (wipeStep == 1) {
        AlertDialog(
            onDismissRequest = { wipeStep = 0 },
            containerColor = MidnightSurface,
            title = { Text("Step 1 of 2: Wipe All Families?", color = CrimsonAlert, fontWeight = FontWeight.Bold) },
            text = { Text("This will delete ALL ${families.size} live families, members, chats, tasks, and rankings. Accounts & coins will NOT be touched.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = { wipeStep = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                    modifier = Modifier.height(48.dp)
                ) { Text("Continue") }
            },
            dismissButton = { TextButton(onClick = { wipeStep = 0 }, modifier = Modifier.height(48.dp)) { Text("Cancel") } }
        )
    }
    if (wipeStep == 2) {
        AlertDialog(
            onDismissRequest = { wipeStep = 0 },
            containerColor = MidnightSurface,
            title = { Text("Final Confirmation", color = CrimsonAlert, fontWeight = FontWeight.Bold) },
            text = { Text("Are you 100% sure you want to permanently wipe every family for a fresh start? This cannot be undone.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        wipeStep = 0
                        scope.launch {
                            repo.wipeAllFamiliesFreshStart(ownerZyroId)
                                .onSuccess { count -> onToast("Deleted $count families (Fresh Start complete).") }
                                .onFailure { onToast(it.message ?: "Wipe failed") }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                    modifier = Modifier.height(48.dp).testTag("owner_wipe_all_confirm_final")
                ) { Text("Yes, Delete All") }
            },
            dismissButton = { TextButton(onClick = { wipeStep = 0 }, modifier = Modifier.height(48.dp)) { Text("Cancel") } }
        )
    }
    OwnerConfirmDialog(confirmAction) { confirmAction = null }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerModerationReportsTab(
    ownerZyroId: String,
    onToast: (String) -> Unit
) {
    val db = rememberNamedDb()
    val repo = rememberParts678Repo()
    val scope = rememberCoroutineScope()

    val userReports by remember(db) {
        db.collection("reports").orderBy("createdAt", Query.Direction.DESCENDING).limit(40).snapshots()
            .map { it.toObjects(ReportItem::class.java) }
            .catch { emit(emptyList()) }
    }.collectAsState(initial = emptyList())

    val roomReports by remember(repo) { repo.observeRoomReports() }.collectAsState(initial = emptyList())

    val moments by remember(db) {
        db.collection("movements").orderBy("createdAt", Query.Direction.DESCENDING).limit(20).snapshots()
            .map { it.toObjects(MovementPost::class.java) }
            .catch { emit(emptyList()) }
    }.collectAsState(initial = emptyList())

    var confirmAction by remember { mutableStateOf<OwnerConfirmAction?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Room & Photo Reports (${roomReports.size})", style = MaterialTheme.typography.titleSmall, color = RoseQuartz, fontWeight = FontWeight.Bold)
        if (roomReports.isEmpty()) {
            Text("No room or photo reports.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        roomReports.forEach { rr ->
            Card(colors = CardDefaults.cardColors(containerColor = MidnightSurface), border = BorderStroke(1.dp, if (rr.status == "OPEN") RoseQuartz else SubtleBorder)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Room: ${rr.roomId} · Target: ${rr.targetName.ifBlank { rr.targetUid }} · ${rr.status}", fontWeight = FontWeight.Bold, color = ChampagneGold)
                    Text("Reason: ${rr.reason}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (rr.photoId.isNotBlank()) {
                            Button(
                                onClick = {
                                    confirmAction = OwnerConfirmAction(
                                        title = "Delete Chat Photo",
                                        message = "Delete reported photo ${rr.photoId} from room ${rr.roomId}?",
                                        confirmLabel = "Delete Photo",
                                        isDestructive = true
                                    ) {
                                        scope.launch {
                                            repo.ownerDeleteRoomPhoto(ownerZyroId, rr.roomId, rr.photoId)
                                                .onSuccess { onToast("Deleted chat photo") }
                                                .onFailure { onToast(it.message ?: "Failed") }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                                modifier = Modifier.height(48.dp)
                            ) { Text("Delete Photo") }
                        }
                        OutlinedButton(
                            onClick = { scope.launch { repo.ownerResolveRoomReport(ownerZyroId, rr.id, "RESOLVED", "Resolved by Owner").onSuccess { onToast("Marked resolved") } } },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Resolve", color = EmeraldPulse) }
                        OutlinedButton(
                            onClick = { scope.launch { repo.ownerResolveRoomReport(ownerZyroId, rr.id, "DISMISSED", "Dismissed by Owner").onSuccess { onToast("Dismissed") } } },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Dismiss") }
                    }
                }
            }
        }

        HorizontalDivider(color = SubtleBorder)
        Text("User Reports (${userReports.size})", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
        if (userReports.isEmpty()) {
            Text("No user reports.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        userReports.forEach { ur ->
            Card(colors = CardDefaults.cardColors(containerColor = MidnightSurface), border = BorderStroke(1.dp, if (ur.status == "OPEN") RoseQuartz else SubtleBorder)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${ur.targetZyroId} · ${ur.category} · ${ur.status}", fontWeight = FontWeight.Bold, color = RoseQuartz)
                    Text(ur.evidence, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { scope.launch { repo.ownerResolveUserReport(ownerZyroId, ur.id, "RESOLVED").onSuccess { onToast("Report resolved") } } },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Resolve", color = EmeraldPulse) }
                        OutlinedButton(
                            onClick = { scope.launch { repo.ownerResolveUserReport(ownerZyroId, ur.id, "DISMISSED").onSuccess { onToast("Report dismissed") } } },
                            modifier = Modifier.height(48.dp)
                        ) { Text("Dismiss") }
                    }
                }
            }
        }

        HorizontalDivider(color = SubtleBorder)
        Text("Recent Moments (${moments.size})", style = MaterialTheme.typography.titleSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
        moments.forEach { post ->
            Surface(color = VelvetSlate, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${post.authorName} (${post.authorZyroId})", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                        Text(post.caption.ifBlank { "(no caption)" }, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    TextButton(
                        onClick = {
                            confirmAction = OwnerConfirmAction(
                                title = "Delete Moment",
                                message = "Delete moment by ${post.authorName}?",
                                confirmLabel = "Delete",
                                isDestructive = true
                            ) {
                                scope.launch {
                                    repo.ownerDeleteMoment(ownerZyroId, post.id)
                                        .onSuccess { onToast("Moment deleted") }
                                        .onFailure { onToast(it.message ?: "Failed") }
                                }
                            }
                        },
                        modifier = Modifier.height(48.dp)
                    ) { Text("Delete", color = CrimsonAlert) }
                }
            }
        }
    }
    OwnerConfirmDialog(confirmAction) { confirmAction = null }
}

@Composable
fun OwnerAuditLogTab() {
    val repo = rememberParts678Repo()
    val logs by remember(repo) { repo.observeOwnerAuditLogs() }.collectAsState(initial = emptyList())
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Immutable Owner Action Log (${logs.size})", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
        if (logs.isEmpty()) {
            Text("No owner actions recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        logs.forEach { log ->
            Surface(
                color = MidnightSurface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${log.action} · ${log.targetType}", style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        val ts = if (log.createdAtMs > 0L) fmt.format(Date(log.createdAtMs)) else "—"
                        Text(ts, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Text("Target: ${log.targetLabel.ifBlank { log.targetId }} · By: ${log.actorZyroId}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    if (log.detail.isNotBlank()) {
                        Text(log.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}
