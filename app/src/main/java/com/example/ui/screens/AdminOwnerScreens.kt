package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminRecord
import com.example.data.AppConfigDoc
import com.example.data.AuditLogEntry
import com.example.data.EventItem
import com.example.data.GiftAnimationEvent
import com.example.data.GiftCatalogItem
import com.example.data.PublicProfile
import com.example.data.ReportItem
import com.example.data.RoomDoc
import com.example.data.ShopItemDoc
import com.example.data.TopupOrderDoc
import com.example.data.ZyroCatalog
import com.google.firebase.FirebaseApp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerPanelScreen(
    ownerFallbackZyroId: String,
    appConfig: AppConfigDoc,
    roomsCount: Int,
    rooms: List<RoomDoc> = emptyList(),
    profiles: List<PublicProfile> = emptyList(),
    profilesCount: Int,
    openReportsCount: Int,
    events: List<EventItem>,
    shopItems: List<ShopItemDoc>,
    admins: List<AdminRecord>,
    auditLogs: List<AuditLogEntry>,
    topupOrders: List<TopupOrderDoc> = emptyList(),
    previewGiftEvent: GiftAnimationEvent? = null,
    onBack: () -> Unit,
    onUpdateConfig: (
        ownerZyroId: String?,
        rechargeWebsiteUrl: String?,
        livekitUrl: String?,
        announcementBanner: String?,
        maintenanceMode: Boolean?,
        roomLevel2Threshold: Long?,
        giftPointMultiplier: Long?,
        rebatePercent: Long?,
        roomGrowthRatePct: Long?,
        bonusMultiplierPct: Long?,
        redPacketFeePct: Long?
    ) -> Unit,
    onCreateEvent: (title: String, theme: String, desc: String, rules: String, target: Long, reward: String, start: String, end: String) -> Unit,
    onUpdateEventStatus: (String, String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onUpsertShopItem: (ShopItemDoc) -> Unit,
    onDeleteShopItem: (String) -> Unit,
    onGrantCoins: (targetZyroId: String, amount: Long, reason: String) -> Unit,
    onAdjustCoins: (targetZyroId: String, deltaAmount: Long, reason: String) -> Unit = { id, amt, r -> onGrantCoins(id, amt, r) },
    onGrantVipDays: (targetZyroId: String, days: Int) -> Unit = { _, _ -> },
    onSetZyroOwnerFrame: (targetZyroId: String, grant: Boolean) -> Unit = { _, _ -> },
    onSetZyroOwnerEntrance: (targetZyroId: String, grant: Boolean) -> Unit = { _, _ -> },
    onSetZyroOwnerSeat: (targetZyroId: String, grant: Boolean) -> Unit = { _, _ -> },
    onAdjustRoomPoints: (roomId: String, deltaPoints: Long) -> Unit = { _, _ -> },
    onCloseRoom: (roomId: String, roomTitle: String) -> Unit = { _, _ -> },
    onSetAdmin: (targetZyroId: String, grant: Boolean, permissions: List<String>) -> Unit,
    onUpdateWeeklyPacks: (
        w1Title: String,
        w1PriceRs: Long,
        w1Gold: Long,
        w1FreeGifts: Long,
        w1Entrance: String,
        w2Title: String,
        w2PriceRs: Long,
        w2Gold: Long,
        w2FreeGifts: Long,
        w2Entrance: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onUpdatePaymentServerUrl: (String) -> Unit = {},
    onUpdateLivekitTokenUrl: (String) -> Unit = {},
    onUpdatePart3Config: (defaultFrameDays: Long?, maxGiftReturnPct: Long?) -> Unit = { _, _ -> },
    onUpdateFxConfig: (
        grandEnabled: Boolean,
        soundEnabled: Boolean,
        reduceEffects: Boolean,
        comboEnabled: Boolean,
        comboTimeoutSec: Long,
        giftDurationMs: Long,
        overrides: List<String>
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onPreviewGift: (GiftCatalogItem, Int) -> Unit = { _, _ -> },
    onClearPreviewGift: () -> Unit = {},
    onSaveMasterConfig: (
        giftsEnabled: Boolean,
        redPacketsEnabled: Boolean,
        pkBattlesEnabled: Boolean,
        videoRoomsEnabled: Boolean,
        familyCreationEnabled: Boolean,
        realisticVectorGiftFxEnabled: Boolean,
        minGiftReturnPct: Long,
        maxGiftReturnPct: Long,
        musicMaxQueueSize: Long,
        musicDefaultMode: String,
        roomDailyXpCap: Long,
        roomPlayXpCap: Long,
        roomGiftXpCap: Long,
        memberGroupGraceDays: Long,
        memberGroupPlayTargetMin: Long,
        memberGroupChatTarget: Long,
        memberGroupGiftTargetGold: Long,
        memberGroupVipMultiplier: Long,
        vipRelegationEnabled: Boolean,
        vipPointsPer100Gold: Long,
        ludoEnabled: Boolean,
        ludoServerUrl: String,
        ludoTurnSeconds: Long,
        ludoReconnectSec: Long
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onMarkOrderPaid: (String, String) -> Unit = { _, _ -> },
    onUpdateOrderNote: (String, String) -> Unit = { _, _ -> },
    onUpdateCoinPackRates: (List<String>) -> Unit = {},
    onBackfillPublicIds: () -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    BackHandler { onBack() }
    val clipboard = LocalClipboardManager.current

    var section by remember { mutableStateOf("Dashboard") }
    var showWebConnectorPreview by remember { mutableStateOf(false) }

    // Config state synced on initial load
    var ownerIdInput by remember(appConfig.ownerZyroId) {
        mutableStateOf(appConfig.ownerZyroId.ifBlank { ownerFallbackZyroId })
    }
    var websiteUrlInput by remember(appConfig.rechargeWebsiteUrl) {
        mutableStateOf(appConfig.rechargeWebsiteUrl)
    }
    var livekitUrlInput by remember(appConfig.livekitUrl) {
        mutableStateOf(appConfig.livekitUrl)
    }
    var livekitTokenUrlInput by remember(appConfig.livekitTokenServerUrl) {
        mutableStateOf(appConfig.livekitTokenServerUrl)
    }
    var paymentServerUrlInput by remember(appConfig.paymentServerUrl) {
        mutableStateOf(appConfig.paymentServerUrl)
    }
    var bannerInput by remember(appConfig.announcementBanner) {
        mutableStateOf(appConfig.announcementBanner)
    }
    var maintToggle by remember(appConfig.maintenanceMode) {
        mutableStateOf(appConfig.maintenanceMode)
    }
    var lvl2Input by remember(appConfig.roomLevel2Threshold) {
        mutableStateOf(appConfig.roomLevel2Threshold.toString())
    }
    var multSlider by remember(appConfig.giftPointMultiplier) {
        mutableStateOf(appConfig.giftPointMultiplier.coerceIn(1L, 100L).toFloat())
    }
    var rebateSlider by remember(appConfig.rebatePercent) {
        mutableStateOf(appConfig.rebatePercent.coerceIn(1L, 95L).toFloat())
    }
    var frameDurationSlider by remember(appConfig.defaultFrameDurationDays) {
        mutableStateOf(appConfig.defaultFrameDurationDays.coerceIn(1L, 90L).toFloat())
    }
    var maxGiftReturnSlider by remember(appConfig.maxGiftReturnPct) {
        mutableStateOf(appConfig.maxGiftReturnPct.coerceIn(10L, 95L).toFloat())
    }
    var roomGrowthSlider by remember(appConfig.roomGrowthRatePct) {
        mutableStateOf(appConfig.roomGrowthRatePct.coerceIn(1L, 100L).toFloat())
    }
    var bonusSlider by remember(appConfig.bonusMultiplierPct) {
        mutableStateOf(appConfig.bonusMultiplierPct.coerceIn(1L, 100L).toFloat())
    }
    var rpFeeSlider by remember(appConfig.redPacketFeePct) {
        mutableStateOf(appConfig.redPacketFeePct.coerceIn(0L, 50L).toFloat())
    }

    // Editable Weekly Bonus Packs state (900 Rs / 1,800 Rs)
    var w1Title by remember(appConfig.weekly1Title) { mutableStateOf(appConfig.weekly1Title) }
    var w1Price by remember(appConfig.weekly1PriceRs) { mutableStateOf(appConfig.weekly1PriceRs.toString()) }
    var w1Gold by remember(appConfig.weekly1Gold) { mutableStateOf(appConfig.weekly1Gold.toString()) }
    var w1Gifts by remember(appConfig.weekly1FreeGifts) { mutableStateOf(appConfig.weekly1FreeGifts.toString()) }
    var w1Entrance by remember(appConfig.weekly1Entrance) { mutableStateOf(appConfig.weekly1Entrance) }

    var w2Title by remember(appConfig.weekly2Title) { mutableStateOf(appConfig.weekly2Title) }
    var w2Price by remember(appConfig.weekly2PriceRs) { mutableStateOf(appConfig.weekly2PriceRs.toString()) }
    var w2Gold by remember(appConfig.weekly2Gold) { mutableStateOf(appConfig.weekly2Gold.toString()) }
    var w2Gifts by remember(appConfig.weekly2FreeGifts) { mutableStateOf(appConfig.weekly2FreeGifts.toString()) }
    var w2Entrance by remember(appConfig.weekly2Entrance) { mutableStateOf(appConfig.weekly2Entrance) }

    // Events state
    var evTitle by remember { mutableStateOf("Royal Crown Gala") }
    var evTheme by remember { mutableStateOf("Crown") }
    var evReward by remember { mutableStateOf("7-day Sovereign Frame + Entrance FX") }
    var evTarget by remember { mutableStateOf("5000") }

    // Shop item creator state
    var itemName by remember { mutableStateOf("") }
    var itemEmoji by remember { mutableStateOf("👑") }
    var itemPrice by remember { mutableStateOf("1200") }
    var itemCategory by remember { mutableStateOf("FRAMES") }
    var itemCurrency by remember { mutableStateOf("GOLD") }
    var itemDesc by remember { mutableStateOf("Limited live-ops cosmetic item.") }

    // Coin Adjust, VIP Grant, Room Points & Admin state
    var grantId by remember(ownerFallbackZyroId) { mutableStateOf(ownerFallbackZyroId) }
    var grantAmount by remember { mutableStateOf("10000") }
    var grantReason by remember { mutableStateOf("Official Owner adjustment") }
    var vipTargetId by remember { mutableStateOf("") }
    var ownerFrameTargetId by remember { mutableStateOf("") }
    var ownerEntranceTargetId by remember { mutableStateOf("") }
    var ownerSeatTargetId by remember { mutableStateOf("") }
    var selectedRoomId by remember(rooms) { mutableStateOf(rooms.firstOrNull()?.id.orEmpty()) }
    var roomDeltaInput by remember { mutableStateOf("10000") }

    var adminZyroId by remember { mutableStateOf("") }
    var selectedPerms by remember { mutableStateOf(setOf("COINS", "BANS", "ROOMS", "REPORTS")) }

    // Orders tab state
    var orderStatusFilter by remember { mutableStateOf("ALL") }
    var orderSearchId by remember { mutableStateOf("") }
    var editingOrderNoteTarget by remember { mutableStateOf<TopupOrderDoc?>(null) }
    var editingOrderNoteText by remember { mutableStateOf("") }

    // FX & Combo tab state
    var fxGrandEnabled by remember(appConfig.grandAnimationsEnabled) { mutableStateOf(appConfig.grandAnimationsEnabled) }
    var fxSoundEnabled by remember(appConfig.giftSoundEnabled) { mutableStateOf(appConfig.giftSoundEnabled) }
    var fxReduceEffects by remember(appConfig.reduceEffectsEnabled) { mutableStateOf(appConfig.reduceEffectsEnabled) }
    var fxComboEnabled by remember(appConfig.comboEnabled) { mutableStateOf(appConfig.comboEnabled) }
    var fxComboTimeout by remember(appConfig.comboTimeoutSec) { mutableStateOf(appConfig.comboTimeoutSec.coerceIn(5L, 7L).toFloat()) }
    var fxDurationMs by remember(appConfig.giftDurationMs) { mutableStateOf(appConfig.giftDurationMs.coerceIn(2000L, 7000L).toFloat()) }
    var fxOverrides by remember(appConfig.giftLevelOverrides) {
        mutableStateOf(
            appConfig.giftLevelOverrides.mapNotNull { raw ->
                val p = raw.split(":")
                if (p.size == 2) p[0] to (p[1].toIntOrNull()?.coerceIn(1, 4) ?: 2) else null
            }.toMap()
        )
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val activeProjectId = remember(context) {
        runCatching { FirebaseApp.getInstance().options.projectId.orEmpty() }.getOrDefault("").ifBlank { "unconfigured" }
    }
    val activeDatabaseId = remember(context) {
        runCatching {
            val resId = context.resources.getIdentifier("firestore_database_id", "string", context.packageName)
            if (resId != 0) context.getString(resId) else "(default)"
        }.getOrDefault("(default)")
    }

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(color = GoldContainer, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Owner Live-Ops Panel", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                    Text(
                        "ID: ${appConfig.ownerZyroId.ifBlank { "Unbound" }} · Verified Owner Only",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Icon(Icons.Filled.Security, contentDescription = "Server verified", tint = ChampagneGold)
                Spacer(modifier = Modifier.width(8.dp))
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("Dashboard", "Master Controls", "Site & Config", "Orders", "FX & Combo", "Events", "Destiny", "Shop", "Staff & Coins", "Users", "Rooms", "Families", "Reports", "Audit Log")) { tab ->
                FilterChip(
                    selected = section == tab,
                    onClick = { section = tab },
                    label = { Text(tab) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold.copy(alpha = 0.22f),
                        selectedLabelColor = ChampagneGold
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                "Master Controls" -> {
                    item {
                        OwnerMasterControlsCard(
                            appConfig = appConfig,
                            onSaveMasterConfig = onSaveMasterConfig
                        )
                    }
                }
                "Dashboard" -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KpiCard("Rooms", "$roomsCount", ElectricCyan, Modifier.weight(1f))
                            KpiCard("Profiles", "$profilesCount", EmeraldPulse, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KpiCard("Events", "${events.size}", ChampagneGold, Modifier.weight(1f))
                            KpiCard("Open Reports", "$openReportsCount", RoseQuartz, Modifier.weight(1f))
                        }
                    }
                    item {
                        Surface(
                            color = MidnightSurface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Live Status Snapshot", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                                Text(
                                    "Owner ZYRO ID: ${appConfig.ownerZyroId.ifBlank { "Tap 'Site & Config' to bind" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElectricCyan
                                )
                                Text(
                                    "Recharge Website: ${appConfig.rechargeWebsiteUrl.ifBlank { "Not configured yet" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Gift Mult: ${appConfig.giftPointMultiplier}% · Rebate: ${appConfig.rebatePercent}% · Room Growth: ${appConfig.roomGrowthRatePct}% · Bonus: ${appConfig.bonusMultiplierPct}% · RP Fee: ${appConfig.redPacketFeePct}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (appConfig.maintenanceMode) CrimsonAlert else EmeraldPulse
                                )
                            }
                        }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Live Remote Control Center",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        color = if (appConfig.maintenanceMode) CrimsonAlert.copy(alpha = 0.2f) else EmeraldPulse.copy(alpha = 0.2f),
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = if (appConfig.maintenanceMode) "MAINT" else "LIVE",
                                            color = if (appConfig.maintenanceMode) CrimsonAlert else EmeraldPulse,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "Instant post-launch toggles synced live to all installed APKs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Maintenance Mode", style = MaterialTheme.typography.bodyMedium)
                                        Text("Show alert banner to all users", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                    Switch(
                                        checked = maintToggle,
                                        onCheckedChange = { enabled ->
                                            maintToggle = enabled
                                            onUpdateConfig(null, null, null, null, enabled, null, null, null, null, null, null)
                                            onToast(if (enabled) "Maintenance Mode ON" else "Maintenance Mode OFF")
                                        },
                                        modifier = Modifier.testTag("owner_quick_maint_switch")
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Grand Gift Animations", style = MaterialTheme.typography.bodyMedium)
                                        Text("Full-screen Level 3–4 showcase FX", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                    Switch(
                                        checked = fxGrandEnabled,
                                        onCheckedChange = { enabled ->
                                            fxGrandEnabled = enabled
                                            onUpdateFxConfig(
                                                enabled,
                                                fxSoundEnabled,
                                                fxReduceEffects,
                                                fxComboEnabled,
                                                fxComboTimeout.toLong(),
                                                fxDurationMs.toLong(),
                                                fxOverrides.entries.map { "${it.key}:${it.value}" }
                                            )
                                            onToast(if (enabled) "Grand FX Enabled" else "Grand FX Paused")
                                        },
                                        modifier = Modifier.testTag("owner_quick_grand_fx_switch")
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Gift Combo System", style = MaterialTheme.typography.bodyMedium)
                                        Text("Allow rapid combo sends (>50 G gifts)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                    Switch(
                                        checked = fxComboEnabled,
                                        onCheckedChange = { enabled ->
                                            fxComboEnabled = enabled
                                            onUpdateFxConfig(
                                                fxGrandEnabled,
                                                fxSoundEnabled,
                                                fxReduceEffects,
                                                enabled,
                                                fxComboTimeout.toLong(),
                                                fxDurationMs.toLong(),
                                                fxOverrides.entries.map { "${it.key}:${it.value}" }
                                            )
                                            onToast(if (enabled) "Combo Enabled" else "Combo Disabled")
                                        },
                                        modifier = Modifier.testTag("owner_quick_combo_switch")
                                    )
                                }
                                Text("Quick Gift Points Multiplier", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(1L, 2L, 5L, 10L).forEach { mult ->
                                        val isSelected = appConfig.giftPointMultiplier == mult
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                multSlider = mult.toFloat()
                                                onUpdateConfig(null, null, null, null, null, null, mult, null, null, null, null)
                                                onToast("Gift Multiplier set to ${mult}×")
                                            },
                                            label = { Text("${mult}×") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ElectricCyan.copy(alpha = 0.24f),
                                                selectedLabelColor = ElectricCyan
                                            )
                                        )
                                    }
                                }
                                val activeEvents = events.filter {
                                    it.status.equals("PUBLISHED", ignoreCase = true) ||
                                        it.status.equals("ACTIVE", ignoreCase = true) ||
                                        it.status.equals("LIVE", ignoreCase = true)
                                }
                                if (activeEvents.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = {
                                            activeEvents.forEach { ev -> onUpdateEventStatus(ev.id, "PAUSED") }
                                            onToast("Paused ${activeEvents.size} live event(s)")
                                        },
                                        border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.7f)),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Pause, contentDescription = null, tint = RoseQuartz)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Pause All Live Events (${activeEvents.size})", color = RoseQuartz)
                                    }
                                }
                                if (appConfig.announcementBanner.isNotBlank()) {
                                    Surface(
                                        color = VelvetSlate,
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Live Ticker: ${appConfig.announcementBanner}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                                Text("Quick Jump Controls", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("Site & Config", "Events", "Shop", "FX & Combo", "Staff & Coins").forEach { target ->
                                        OutlinedButton(
                                            onClick = { section = target },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(target, style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text("Recent Audit Logs (${auditLogs.size})", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                    }
                    items(auditLogs.take(15), key = { it.id }) { log ->
                        Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("[${log.action}] ${log.targetId}", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                                Text(log.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }

                "Site & Config" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Link, contentDescription = null, tint = ChampagneGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Owner ID & Recharge Website", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                }
                                Surface(
                                    color = EmeraldPulse.copy(alpha = 0.14f),
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "🟢 ONLINE · Live Multi-Phone Sync Active",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldPulse,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            "Real-time rooms, chat, PK, gifts & Red Packets sync live across installed APKs via Firebase.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = ownerIdInput,
                                    onValueChange = { ownerIdInput = it.uppercase() },
                                    label = { Text("Bound Owner ZYRO ID") },
                                    supportingText = { Text("Only your verified Google email can unlock Owner Panel.") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_id_bind_input")
                                )
                                OutlinedTextField(
                                    value = websiteUrlInput,
                                    onValueChange = { websiteUrlInput = it },
                                    label = { Text("Recharge Website URL (https://...)") },
                                    placeholder = { Text("https://skahmed3d-maker.github.io/zyrorecharge/") },
                                    supportingText = { Text("Pre-filled with your GitHub Pages link. Enable Pages on skahmed3d-maker/zyrorecharge or edit anytime.") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_website_url_input")
                                )
                                OutlinedTextField(
                                    value = paymentServerUrlInput,
                                    onValueChange = { paymentServerUrlInput = it },
                                    label = { Text("Payment Server URL (https://...)") },
                                    placeholder = { Text("https://asia-south1-gen-lang-client-0095983112.cloudfunctions.net/api") },
                                    supportingText = { Text("Pre-filled for your Firebase Functions (asia-south1). Deploy functions when ready for auto top-ups.") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_payment_server_url_input")
                                )
                                OutlinedTextField(
                                    value = livekitUrlInput,
                                    onValueChange = { livekitUrlInput = it },
                                    label = { Text("LiveKit Voice Server URL (wss://...)") },
                                    placeholder = { Text("wss://your-project.livekit.cloud") },
                                    supportingText = { Text("Paste your LiveKit Cloud WebSocket URL (wss://...). Used live by voice rooms.") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_livekit_url_input")
                                )
                                OutlinedTextField(
                                    value = livekitTokenUrlInput,
                                    onValueChange = { livekitTokenUrlInput = it },
                                    label = { Text("LiveKit Token Server URL (https://...)") },
                                    placeholder = { Text("https://zyro-token.your-domain.workers.dev") },
                                    supportingText = { Text("Paste your Cloudflare Worker / Token endpoint (https://...). Required for real mic audio.") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_livekit_token_url_input")
                                )
                                OutlinedTextField(
                                    value = bannerInput,
                                    onValueChange = { if (it.length <= 240) bannerInput = it },
                                    label = { Text("Global Announcement Banner") },
                                    maxLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Maintenance Mode Notice", style = MaterialTheme.typography.bodyMedium)
                                        Text("Shows a maintenance alert banner on Home.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    }
                                    Switch(checked = maintToggle, onCheckedChange = { maintToggle = it })
                                }
                                OutlinedTextField(
                                    value = lvl2Input,
                                    onValueChange = { lvl2Input = it.filter(Char::isDigit) },
                                    label = { Text("Room Lv.2 Threshold Points") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("Live Economy Sliders (Gift Return strictly < 100%)", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                                OwnerSliderRow("Gift Points Multiplier", multSlider, 1f..100f, "x/${multSlider.toInt()}") { multSlider = it }
                                OwnerSliderRow("Gift Rebate % (max 95%)", rebateSlider, 1f..95f, "${rebateSlider.toInt()}%") { rebateSlider = it }
                                OwnerSliderRow("Max Gift Return Cap % (< price)", maxGiftReturnSlider, 10f..95f, "${maxGiftReturnSlider.toInt()}%") { maxGiftReturnSlider = it }
                                OwnerSliderRow("Timed Frame Default Days", frameDurationSlider, 1f..90f, "${frameDurationSlider.toInt()}d") { frameDurationSlider = it }
                                OwnerSliderRow("Room Growth Speed %", roomGrowthSlider, 1f..100f, "${roomGrowthSlider.toInt()}%") { roomGrowthSlider = it }
                                OwnerSliderRow("Bonus Multiplier %", bonusSlider, 1f..100f, "${bonusSlider.toInt()}%") { bonusSlider = it }
                                OwnerSliderRow("Red Packet Fee %", rpFeeSlider, 0f..50f, "${rpFeeSlider.toInt()}%") { rpFeeSlider = it }
                                Button(
                                    onClick = {
                                        onUpdateConfig(
                                            ownerIdInput.trim(),
                                            websiteUrlInput.trim(),
                                            livekitUrlInput.trim(),
                                            bannerInput.trim(),
                                            maintToggle,
                                            lvl2Input.toLongOrNull() ?: 8000L,
                                            multSlider.toLong().coerceIn(1L, 100L),
                                            rebateSlider.toLong().coerceIn(1L, 95L),
                                            roomGrowthSlider.toLong().coerceIn(1L, 100L),
                                            bonusSlider.toLong().coerceIn(1L, 100L),
                                            rpFeeSlider.toLong().coerceIn(0L, 50L)
                                        )
                                        onUpdatePart3Config(
                                            frameDurationSlider.toLong().coerceIn(1L, 365L),
                                            maxGiftReturnSlider.toLong().coerceIn(10L, 95L)
                                        )
                                        onUpdatePaymentServerUrl(paymentServerUrlInput.trim())
                                        onUpdateLivekitTokenUrl(livekitTokenUrlInput.trim())
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_save_config_button")
                                ) {
                                    Text("Save Live Site & Config", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Editable Weekly Bonus Packs Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "Weekly Bonus Packs Editor (Editable Every Week)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                                Text(
                                    "Updates both 900 Rs & 1,800 Rs packs inside the Home floating Weekly Bonus popup immediately.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )

                                Text("Pack 1 (Starter Weekly)", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                                OutlinedTextField(value = w1Title, onValueChange = { if (it.length <= 48) w1Title = it }, label = { Text("Pack 1 Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = w1Price, onValueChange = { w1Price = it.filter(Char::isDigit) }, label = { Text("Price (Rs)") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = w1Gold, onValueChange = { w1Gold = it.filter(Char::isDigit) }, label = { Text("Gold") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = w1Gifts, onValueChange = { w1Gifts = it.filter(Char::isDigit) }, label = { Text("Free Gifts") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                OutlinedTextField(value = w1Entrance, onValueChange = { if (it.length <= 64) w1Entrance = it }, label = { Text("Pack 1 Entrance Effect") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                                Text("Pack 2 (VIP Weekly)", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                                OutlinedTextField(value = w2Title, onValueChange = { if (it.length <= 48) w2Title = it }, label = { Text("Pack 2 Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = w2Price, onValueChange = { w2Price = it.filter(Char::isDigit) }, label = { Text("Price (Rs)") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = w2Gold, onValueChange = { w2Gold = it.filter(Char::isDigit) }, label = { Text("Gold") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = w2Gifts, onValueChange = { w2Gifts = it.filter(Char::isDigit) }, label = { Text("Free Gifts") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                OutlinedTextField(value = w2Entrance, onValueChange = { if (it.length <= 64) w2Entrance = it }, label = { Text("Pack 2 Entrance Effect") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                                Button(
                                    onClick = {
                                        onUpdateWeeklyPacks(
                                            w1Title.trim().ifBlank { "900 Rs Weekly Pack" },
                                            w1Price.toLongOrNull()?.coerceAtLeast(1L) ?: 900L,
                                            w1Gold.toLongOrNull()?.coerceAtLeast(1L) ?: 1800L,
                                            w1Gifts.toLongOrNull()?.coerceIn(0L, 50L) ?: 2L,
                                            w1Entrance.trim().ifBlank { "Royal Entrance Effect" },
                                            w2Title.trim().ifBlank { "1,800 Rs Weekly Pack" },
                                            w2Price.toLongOrNull()?.coerceAtLeast(1L) ?: 1800L,
                                            w2Gold.toLongOrNull()?.coerceAtLeast(1L) ?: 3800L,
                                            w2Gifts.toLongOrNull()?.coerceIn(0L, 50L) ?: 4L,
                                            w2Entrance.trim().ifBlank { "VIP Crown Entrance Effect" }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = androidx.compose.ui.graphics.Color.White),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_save_weekly_packs_button")
                                ) {
                                    Text("Save Weekly Bonus Packs", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Editable Gold Coin Pack Rates (PKR / Gold / Bonus) — synced live to Recharge Store!
                    item {
                        val defaultRates = listOf(
                            "150|300|60",
                            "300|600|120",
                            "900|1800|360",
                            "1500|3000|600",
                            "4000|10000|2000",
                            "17900|50000|10000",
                            "35800|100000|20000"
                        )
                        var rateRowsText by remember(appConfig.coinPackRates) {
                            mutableStateOf(
                                (appConfig.coinPackRates.ifEmpty { defaultRates }).joinToString("\n")
                            )
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "Gold Coin Pack Rates (PKR | Gold | Bonus)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "One pack per line in format: PricePKR|Gold|BonusGold (e.g., 150|300|60). Updates Recharge Store live for all users.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                OutlinedTextField(
                                    value = rateRowsText,
                                    onValueChange = { rateRowsText = it },
                                    label = { Text("Coin Packs (PKR|Gold|Bonus)") },
                                    minLines = 5,
                                    maxLines = 10,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_coin_pack_rates_input")
                                )
                                Button(
                                    onClick = {
                                        val parsed = rateRowsText.lines()
                                            .map { it.trim() }
                                            .filter { line ->
                                                val p = line.split("|")
                                                p.size >= 2 && (p[0].toLongOrNull() ?: 0L) > 0L && (p[1].toLongOrNull() ?: 0L) > 0L
                                            }
                                            .take(20)
                                        if (parsed.isEmpty()) {
                                            onToast("Enter at least one valid line like 150|300|60")
                                        } else {
                                            onUpdateCoinPackRates(parsed)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_save_coin_rates_button")
                                ) {
                                    Text("Save Gold Coin Rates", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Website Auto-TopUp Webhook & ID Lookup Connector Card
                    item {
                        val payloadSpec = remember(appConfig.rechargeWebsiteUrl) {
                            """
                            // 1) ID Lookup (read DP & Display Name for player confirmation):
                            //    Query collection "publicProfiles" where zyroId == "<ENTERED_ID>"
                            //    Fields returned: userId, zyroId, displayName, avatarEmoji, customDpUri, idBadge
                            //
                            // 2) Connected URL Format (app auto-appends ?zyroId=<ID>):
                            //    ${appConfig.rechargeWebsiteUrl.ifBlank { "https://your-site.com/recharge" }}?zyroId=Z123456
                            //
                            // 3) After EasyPaisa / JazzCash / Bank IPN verification, write via Admin SDK:
                            {
                              "targetUid": "<USER_FIREBASE_UID>",
                              "targetZyroId": "Z123456",
                              "amountRs": 900,
                              "goldAmount": 1800,
                              "provider": "EASYPAISA",
                              "referenceId": "EP-20261219-001",
                              "status": "CREDITED",
                              "createdAt": "<SERVER_TIMESTAMP>",
                              "updatedAt": "<SERVER_TIMESTAMP>"
                            }
                            """.trimIndent()
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GoldContainer),
                            border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.7f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "Website Auto-TopUp & ID Lookup Connector",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Any HTTPS website URL saved above connects directly across ZYRO. When players open it, they enter their ZYRO ID, confirm their DP & Name, pick live Weekly (900/1800 Rs) or Red Packet (300–17,900 Rs) offers, pay via EasyPaisa/JazzCash, and your backend auto-credits their ID.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Surface(color = ObsidianVoid, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("Active Project ID: $activeProjectId", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = ElectricCyan)
                                        Text("Active Database ID: $activeDatabaseId", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = ElectricCyan)
                                        Text("Lookup: publicProfiles (unauth limit 1 by zyroId) · Orders: topupOrders", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = ChampagneGold)
                                    }
                                }
                                Button(
                                    onClick = { showWebConnectorPreview = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_test_web_lookup_button")
                                ) {
                                    Text("Test ID Lookup & Website Checkout Flow", fontWeight = FontWeight.Bold)
                                }
                                Surface(color = ObsidianVoid, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        payloadSpec,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Button(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(payloadSpec))
                                        onToast("Copied ID lookup & topupOrders webhook spec!")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_copy_webhook_spec_button")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy webhook JSON")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Copy Lookup & Webhook Spec", fontWeight = FontWeight.Bold)
                                }
                                if (showWebConnectorPreview) {
                                    WebsiteRechargeConnectorPreviewDialog(
                                        appConfig = appConfig.copy(rechargeWebsiteUrl = websiteUrlInput.trim().ifBlank { appConfig.rechargeWebsiteUrl }),
                                        profiles = profiles,
                                        initialZyroId = ownerIdInput,
                                        onToast = onToast,
                                        onDismiss = { showWebConnectorPreview = false }
                                    )
                                }
                                Text(
                                    "Server Flow: Verify EasyPaisa/JazzCash IPN → Atomically increment users/{targetUid}.goldCoins & paidCoinsLedgerTotal → Write coinLedger entry → Write topupOrders doc with status CREDITED. Clients can NEVER self-credit coins.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }

                "Events" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Create Live Event", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                OutlinedTextField(value = evTitle, onValueChange = { evTitle = it }, label = { Text("Event Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = evTheme, onValueChange = { evTheme = it }, label = { Text("Theme") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = evTarget, onValueChange = { evTarget = it.filter(Char::isDigit) }, label = { Text("Milestone") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                OutlinedTextField(value = evReward, onValueChange = { evReward = it }, label = { Text("Guaranteed Reward (Non-Wagering)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onCreateEvent(
                                            evTitle,
                                            evTheme,
                                            "Transparent community milestone event with guaranteed non-cash rewards.",
                                            "Free-entry or guaranteed milestone rewards only. Anti-fraud & no wagering enforced.",
                                            evTarget.toLongOrNull() ?: 5000L,
                                            evReward,
                                            "Today",
                                            "14 Days"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_publish_event_button")
                                ) { Text("Publish Event") }
                            }
                        }
                    }
                    items(events, key = { it.id }) { ev ->
                        Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${ev.status} · ${ev.rewardSummary}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                IconButton(onClick = {
                                    onUpdateEventStatus(ev.id, if (ev.status == "PUBLISHED") "PAUSED" else "PUBLISHED")
                                }) {
                                    Icon(
                                        if (ev.status == "PUBLISHED") Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "Toggle status",
                                        tint = ChampagneGold
                                    )
                                }
                                IconButton(onClick = { onDeleteEvent(ev.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete event", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }

                "Destiny" -> {
                    item {
                        DestinyChosenOwnerSection(onToast = onToast)
                    }
                }

                "Shop" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Storefront, contentDescription = null, tint = ElectricCyan)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add Live Shop Item", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = itemEmoji, onValueChange = { if (it.length <= 4) itemEmoji = it }, label = { Text("Icon") }, singleLine = true, modifier = Modifier.width(72.dp))
                                    OutlinedTextField(value = itemName, onValueChange = { itemName = it }, label = { Text("Item Name") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = itemPrice, onValueChange = { itemPrice = it.filter(Char::isDigit) }, label = { Text("Price") }, singleLine = true, modifier = Modifier.weight(1f))
                                    FilterChip(
                                        selected = itemCurrency == "GOLD",
                                        onClick = { itemCurrency = "GOLD" },
                                        label = { Text("Gold") }
                                    )
                                    FilterChip(
                                        selected = itemCurrency == "FAMILY_COIN",
                                        onClick = { itemCurrency = "FAMILY_COIN" },
                                        label = { Text("Fam Coin") }
                                    )
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("FRAMES", "ENTRANCES", "BACKGROUNDS", "BUBBLES", "RINGS", "CHESTS", "FAMILY_SHOP").forEach { cat ->
                                        FilterChip(
                                            selected = itemCategory == cat,
                                            onClick = {
                                                itemCategory = cat
                                                if (cat == "FAMILY_SHOP") itemCurrency = "FAMILY_COIN"
                                            },
                                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                OutlinedTextField(value = itemDesc, onValueChange = { itemDesc = it }, label = { Text("Description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        val p = itemPrice.toLongOrNull() ?: 500L
                                        if (itemName.isNotBlank()) {
                                            onUpsertShopItem(
                                                ShopItemDoc(
                                                    id = "live_${System.currentTimeMillis()}",
                                                    name = itemName.trim(),
                                                    category = itemCategory,
                                                    emoji = itemEmoji.ifBlank { "✨" },
                                                    description = itemDesc.trim(),
                                                    currency = itemCurrency,
                                                    price = p,
                                                    active = true
                                                )
                                            )
                                            itemName = ""
                                        }
                                    },
                                    enabled = itemName.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_add_shop_item_button")
                                ) {
                                    Text("Publish Shop Item", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    items(shopItems, key = { it.id }) { item ->
                        Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                RealisticShopItemDocVisual(itemId = item.id, name = item.name, size = 44.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${item.category} · ${item.price} ${item.currency}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                if (item.id.startsWith("live_")) {
                                    IconButton(onClick = { onDeleteShopItem(item.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete item", tint = CrimsonAlert)
                                    }
                                }
                            }
                        }
                    }
                }

                "Staff & Coins" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GoldContainer),
                            border = BorderStroke(1.5.dp, ChampagneGold)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Free Real Coins for My Owner ID ($ownerFallbackZyroId)", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                Text("Instant real Gold credited directly to your Owner wallet (logged in server ledger).", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(10_000L to "+10K", 100_000L to "+100K", 1_000_000L to "+1M", 10_000_000L to "+10M").forEach { (amt, lbl) ->
                                        Button(
                                            onClick = { onAdjustCoins(ownerFallbackZyroId, amt, "Owner instant real coins") },
                                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                            modifier = Modifier.height(48.dp)
                                        ) { Text(lbl, fontWeight = FontWeight.Bold) }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Owner Coin Add / Subtract (+/-)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                OutlinedTextField(value = grantId, onValueChange = { grantId = it.uppercase() }, label = { Text("Target ZYRO ID (e.g. Z104829)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("owner_coin_target_input"))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = grantAmount,
                                        onValueChange = { raw -> grantAmount = raw.filter { it.isDigit() || it == '-' } },
                                        label = { Text("Delta (+/-)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(value = grantReason, onValueChange = { grantReason = it }, label = { Text("Reason") }, singleLine = true, modifier = Modifier.weight(1.4f))
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(5000L to "+5k", 50000L to "+50k", -1000L to "-1k", -5000L to "-5k").forEach { (d, lbl) ->
                                        FilterChip(
                                            selected = grantAmount == d.toString(),
                                            onClick = { grantAmount = d.toString() },
                                            label = { Text(lbl) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        val delta = grantAmount.toLongOrNull() ?: 0L
                                        if (grantId.isNotBlank() && delta != 0L) onAdjustCoins(grantId.trim(), delta, grantReason)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_grant_coins_button")
                                ) { Text("Apply Real Coin Adjustment & Log") }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("👑 Grant 1-Month VIP Pass", style = MaterialTheme.typography.titleMedium, color = RoseQuartz)
                                OutlinedTextField(
                                    value = vipTargetId,
                                    onValueChange = { vipTargetId = it.uppercase() },
                                    label = { Text("Target ZYRO ID for 30-Day VIP") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_vip_target_input")
                                )
                                Button(
                                    onClick = {
                                        if (vipTargetId.isNotBlank()) onGrantVipDays(vipTargetId.trim(), 30)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = androidx.compose.ui.graphics.Color.White),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_grant_vip_button")
                                ) { Text("Activate VIP (+30 Days)") }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GoldContainer),
                            border = BorderStroke(1.8.dp, ChampagneGold)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    androidx.compose.foundation.Image(
                                        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.frame_zyro_owner_vip),
                                        contentDescription = "ZYRO Sovereign VIP Frame",
                                        modifier = Modifier.size(60.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Exclusive ZYRO Owner Frame",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            "Permanent · NEVER sold in Shop. Only you (Owner) & users you grant here own it.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = ownerFrameTargetId,
                                    onValueChange = { ownerFrameTargetId = it.uppercase() },
                                    label = { Text("Target ZYRO ID (e.g. Z104829)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_vip_frame_target_input")
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (ownerFrameTargetId.isNotBlank()) onSetZyroOwnerFrame(ownerFrameTargetId.trim(), true)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("owner_grant_frame_button")
                                    ) { Text("Grant Permanent", fontWeight = FontWeight.Bold, maxLines = 1) }
                                    OutlinedButton(
                                        onClick = {
                                            if (ownerFrameTargetId.isNotBlank()) onSetZyroOwnerFrame(ownerFrameTargetId.trim(), false)
                                        },
                                        modifier = Modifier.weight(0.75f).height(48.dp).testTag("owner_revoke_frame_button")
                                    ) { Text("Revoke", color = CrimsonAlert, maxLines = 1) }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GoldContainer),
                            border = BorderStroke(1.8.dp, ChampagneGold)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "Exclusive Owner Royal Entrance",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    "Permanent · Full-screen Private Jet & Crown VIP entry animation. NEVER sold in Shop.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                OutlinedTextField(
                                    value = ownerEntranceTargetId,
                                    onValueChange = { ownerEntranceTargetId = it.uppercase() },
                                    label = { Text("Target ZYRO ID (e.g. Z104829)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_royal_entrance_target_input")
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (ownerEntranceTargetId.isNotBlank()) onSetZyroOwnerEntrance(ownerEntranceTargetId.trim(), true)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("owner_grant_entrance_button")
                                    ) { Text("Grant Permanent", fontWeight = FontWeight.Bold, maxLines = 1) }
                                    OutlinedButton(
                                        onClick = {
                                            if (ownerEntranceTargetId.isNotBlank()) onSetZyroOwnerEntrance(ownerEntranceTargetId.trim(), false)
                                        },
                                        modifier = Modifier.weight(0.75f).height(48.dp).testTag("owner_revoke_entrance_button")
                                    ) { Text("Revoke", color = CrimsonAlert, maxLines = 1) }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GoldContainer),
                            border = BorderStroke(1.8.dp, ChampagneGold)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "Exclusive Owner Royal Seat",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    "Permanent · Sovereign crimson-gold throne & halo under your mic seat. NEVER sold in Shop.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                OutlinedTextField(
                                    value = ownerSeatTargetId,
                                    onValueChange = { ownerSeatTargetId = it.uppercase() },
                                    label = { Text("Target ZYRO ID (e.g. Z104829)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_royal_seat_target_input")
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (ownerSeatTargetId.isNotBlank()) onSetZyroOwnerSeat(ownerSeatTargetId.trim(), true)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("owner_grant_seat_button")
                                    ) { Text("Grant Permanent", fontWeight = FontWeight.Bold, maxLines = 1) }
                                    OutlinedButton(
                                        onClick = {
                                            if (ownerSeatTargetId.isNotBlank()) onSetZyroOwnerSeat(ownerSeatTargetId.trim(), false)
                                        },
                                        modifier = Modifier.weight(0.75f).height(48.dp).testTag("owner_revoke_seat_button")
                                    ) { Text("Revoke", color = CrimsonAlert, maxLines = 1) }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Room Points / Level Adjuster (+/-)", style = MaterialTheme.typography.titleMedium, color = EmeraldPulse)
                                if (rooms.isNotEmpty()) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        rooms.take(6).forEach { rm ->
                                            FilterChip(
                                                selected = selectedRoomId == rm.id,
                                                onClick = { selectedRoomId = rm.id },
                                                label = { Text("${rm.title.take(12)} (Lv.${rm.level})") }
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = selectedRoomId,
                                    onValueChange = { selectedRoomId = it },
                                    label = { Text("Room ID") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = roomDeltaInput,
                                    onValueChange = { raw -> roomDeltaInput = raw.filter { it.isDigit() || it == '-' } },
                                    label = { Text("Points Delta (e.g. +750000 for Lv.6)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(10000L to "+10k", 750000L to "+750k (Lv.6)", -5000L to "-5k").forEach { (d, lbl) ->
                                        FilterChip(
                                            selected = roomDeltaInput == d.toString(),
                                            onClick = { roomDeltaInput = d.toString() },
                                            label = { Text(lbl) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        val delta = roomDeltaInput.toLongOrNull() ?: 0L
                                        if (selectedRoomId.isNotBlank() && delta != 0L) onAdjustRoomPoints(selectedRoomId.trim(), delta)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = androidx.compose.ui.graphics.Color.White),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_adjust_room_pts_button")
                                ) { Text("Adjust Room Points & Level") }
                                if (rooms.isNotEmpty()) {
                                    Text("Active Rooms (Force Close)", style = MaterialTheme.typography.labelLarge, color = CrimsonAlert)
                                    rooms.take(10).forEach { rm ->
                                        Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(rm.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text("Lv.${rm.level} · Owner: ${rm.ownerName}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                                }
                                                IconButton(onClick = { onCloseRoom(rm.id, rm.title) }) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Force close room", tint = CrimsonAlert)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Admin Panel Access (By ZYRO ID)", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                                OutlinedTextField(value = adminZyroId, onValueChange = { adminZyroId = it.uppercase() }, label = { Text("User ZYRO ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Text("Granular Permissions:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ZyroCatalog.adminPermissionOptions.forEach { perm ->
                                        val active = perm in selectedPerms
                                        FilterChip(
                                            selected = active,
                                            onClick = {
                                                selectedPerms = if (active) selectedPerms - perm else selectedPerms + perm
                                            },
                                            label = { Text(perm, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (adminZyroId.isNotBlank()) onSetAdmin(adminZyroId, true, selectedPerms.toList())
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Assign Admin") }
                                    OutlinedButton(
                                        onClick = {
                                            if (adminZyroId.isNotBlank()) onSetAdmin(adminZyroId, false, emptyList())
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Revoke", color = CrimsonAlert) }
                                }
                                if (admins.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Active Admins:", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                                    admins.forEach { adm ->
                                        Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(adm.zyroId, style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                                                    Text(adm.permissions.joinToString(", ").ifBlank { "VIEWER" }, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                                }
                                                androidx.compose.material3.TextButton(onClick = { onSetAdmin(adm.zyroId, false, emptyList()) }) {
                                                    Text("Revoke", color = CrimsonAlert)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Orders" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Recharge Orders (${topupOrders.size})", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                    OutlinedButton(
                                        onClick = onBackfillPublicIds,
                                        modifier = Modifier.height(48.dp).testTag("owner_backfill_public_ids_button")
                                    ) {
                                        Text("Backfill Public IDs", color = ElectricCyan)
                                    }
                                }
                                OutlinedTextField(
                                    value = orderSearchId,
                                    onValueChange = { orderSearchId = it.uppercase() },
                                    label = { Text("Search by ZYRO ID") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("owner_orders_search_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("ALL", "CREATED", "CREDITED", "EXPIRED").forEach { st ->
                                        FilterChip(
                                            selected = orderStatusFilter == st,
                                            onClick = { orderStatusFilter = st },
                                            label = { Text(st) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val filteredOrders = topupOrders.filter { ord ->
                        (orderStatusFilter == "ALL" || ord.status.equals(orderStatusFilter, ignoreCase = true)) &&
                            (orderSearchId.isBlank() || ord.targetZyroId.contains(orderSearchId.trim(), ignoreCase = true))
                    }
                    if (filteredOrders.isEmpty()) {
                        item {
                            Text(
                                "No orders match this filter yet.",
                                color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                            )
                        }
                    } else {
                        items(filteredOrders, key = { it.id }) { ord ->
                            Card(colors = CardDefaults.cardColors(containerColor = VelvetSlate)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            "${ord.orderCode.ifBlank { ord.id.take(8) }} · ${ord.targetZyroId}",
                                            color = ElectricCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            ord.status,
                                            color = when (ord.status) {
                                                "CREDITED" -> EmeraldPulse
                                                "EXPIRED", "FAILED" -> CrimsonAlert
                                                else -> ChampagneGold
                                            },
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        "${ord.itemTitle.ifBlank { ord.productType }} · Rs ${ord.amountRs} · +${ord.goldAmount} G · ${ord.provider}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    if (ord.refundNote.isNotBlank()) {
                                        Text("Note: ${ord.refundNote}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (ord.status != "CREDITED") {
                                            Button(
                                                onClick = { onMarkOrderPaid(ord.id, "Manual owner approval") },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ObsidianVoid),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Mark as paid", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                editingOrderNoteTarget = ord
                                                editingOrderNoteText = ord.refundNote
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) { Text("Refund / Note") }
                                    }
                                }
                            }
                        }
                    }
                }

                "FX & Combo" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Cinematic Gift FX & Combo Controls", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Enable Grand Animations (Lv 3-4)", style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = fxGrandEnabled, onCheckedChange = { fxGrandEnabled = it })
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Enable Gift Sound Cues", style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = fxSoundEnabled, onCheckedChange = { fxSoundEnabled = it })
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Reduce Effects (Low-End Mode)", style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = fxReduceEffects, onCheckedChange = { fxReduceEffects = it })
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Enable Live Gift Combo", style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = fxComboEnabled, onCheckedChange = { fxComboEnabled = it })
                                }
                                OwnerSliderRow("Combo Timeout", fxComboTimeout, 5f..7f, "${fxComboTimeout.toInt()}s") { fxComboTimeout = it }
                                OwnerSliderRow("Grand Duration", fxDurationMs, 2000f..7000f, "${(fxDurationMs / 1000f).format1()}s") { fxDurationMs = it }
                                Button(
                                    onClick = {
                                        onUpdateFxConfig(
                                            fxGrandEnabled,
                                            fxSoundEnabled,
                                            fxReduceEffects,
                                            fxComboEnabled,
                                            fxComboTimeout.toLong().coerceIn(5L, 7L),
                                            fxDurationMs.toLong().coerceIn(2000L, 7000L),
                                            fxOverrides.map { "${it.key}:${it.value}" }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_save_fx_config_button")
                                ) {
                                    Text("Save FX & Combo Config", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    items(ZyroCatalog.gifts.take(16), key = { it.id }) { gift ->
                        val curLvl = fxOverrides[gift.id] ?: CinematicGiftEngine.resolveLevel(gift, appConfig)
                        Card(colors = CardDefaults.cardColors(containerColor = VelvetSlate)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RealisticGiftVisual(
                                    giftId = gift.id,
                                    giftName = gift.name,
                                    size = 44.dp,
                                    accent = ChampagneGold
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(gift.name, fontWeight = FontWeight.Bold, color = ChampagneGold)
                                    Text("${gift.coinCost} G · Lv.$curLvl", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        (1..4).forEach { lvl ->
                                            FilterChip(
                                                selected = curLvl == lvl,
                                                onClick = { fxOverrides = fxOverrides + (gift.id to lvl) },
                                                label = { Text("L$lvl") }
                                            )
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onPreviewGift(gift, curLvl) },
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Preview") }
                            }
                        }
                    }
                }
                "Users" -> {
                    item {
                        OwnerUsersControlTab(
                            ownerZyroId = appConfig.ownerZyroId.ifBlank { ownerFallbackZyroId },
                            onAdjustCoins = onAdjustCoins,
                            onGrantVipDays = onGrantVipDays,
                            onSetZyroOwnerFrame = onSetZyroOwnerFrame,
                            onSetZyroOwnerEntrance = onSetZyroOwnerEntrance,
                            onSetZyroOwnerSeat = onSetZyroOwnerSeat,
                            onToast = onToast
                        )
                    }
                }
                "Rooms" -> {
                    item {
                        OwnerRoomsControlTab(
                            ownerZyroId = appConfig.ownerZyroId.ifBlank { ownerFallbackZyroId },
                            rooms = rooms,
                            onToast = onToast
                        )
                    }
                }
                "Families" -> {
                    item {
                        OwnerFamiliesControlTab(
                            ownerZyroId = appConfig.ownerZyroId.ifBlank { ownerFallbackZyroId },
                            onToast = onToast
                        )
                    }
                }
                "Reports" -> {
                    item {
                        OwnerModerationReportsTab(
                            ownerZyroId = appConfig.ownerZyroId.ifBlank { ownerFallbackZyroId },
                            onToast = onToast
                        )
                    }
                }
                "Audit Log" -> {
                    item { OwnerAuditLogTab() }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Live FX Preview overlay inside Owner Panel
    VipGiftOverlay(
        event = previewGiftEvent,
        soundEnabled = fxSoundEnabled,
        reduceEffects = fxReduceEffects,
        onFinished = onClearPreviewGift,
        modifier = Modifier.fillMaxSize()
    )

    editingOrderNoteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { editingOrderNoteTarget = null },
            containerColor = MidnightSurface,
            title = { Text("Refund / Note (${target.orderCode.ifBlank { target.id.take(8) }})") },
            text = {
                OutlinedTextField(
                    value = editingOrderNoteText,
                    onValueChange = { if (it.length <= 280) editingOrderNoteText = it },
                    label = { Text("Order / refund note") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateOrderNote(target.id, editingOrderNoteText)
                    editingOrderNoteTarget = null
                }) { Text("Save Note") }
            },
            dismissButton = {
                TextButton(onClick = { editingOrderNoteTarget = null }) { Text("Cancel") }
            }
        )
    }
    }
}

private fun Float.format1(): String = String.format(java.util.Locale.US, "%.1f", this)

@Composable
private fun OwnerSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    badge: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(badge, style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = ChampagneGold,
                activeTrackColor = ChampagneGold
            )
        )
    }
}

@Composable
private fun KpiCard(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        color = MidnightSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    reports: List<ReportItem>,
    auditLogs: List<AuditLogEntry>,
    rooms: List<RoomDoc> = emptyList(),
    onBack: () -> Unit,
    onResolveReport: (reportId: String, action: String, verdict: String) -> Unit,
    onAdjustCoins: (targetZyroId: String, deltaAmount: Long, reason: String) -> Unit = { _, _, _ -> },
    onBanUser: (targetZyroId: String, banStatus: String) -> Unit = { _, _ -> },
    onCloseRoom: (roomId: String, roomTitle: String) -> Unit = { _, _ -> }
) {
    BackHandler { onBack() }

    var adminTab by remember { mutableStateOf("Reports") }
    var coinTarget by remember { mutableStateOf("") }
    var coinDelta by remember { mutableStateOf("1000") }
    var coinReason by remember { mutableStateOf("Admin adjustment") }
    var banTarget by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ElectricCyan) }
                Column {
                    Text("Admin Moderation Panel", style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                    Text("Coins · Bans · Rooms · Reports", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("Reports", "Coins", "Bans", "Rooms")) { tab ->
                FilterChip(
                    selected = adminTab == tab,
                    onClick = { adminTab = tab },
                    label = { Text(tab) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                        selectedLabelColor = ElectricCyan
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (adminTab) {
                "Coins" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Transfer / Adjust User Coins", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                OutlinedTextField(
                                    value = coinTarget,
                                    onValueChange = { coinTarget = it.uppercase() },
                                    label = { Text("User ZYRO ID") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_coin_target_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = coinDelta,
                                        onValueChange = { raw -> coinDelta = raw.filter { it.isDigit() || it == '-' } },
                                        label = { Text("Amount (+/-)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = coinReason,
                                        onValueChange = { coinReason = it },
                                        label = { Text("Reason") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(1000L to "+1k", 5000L to "+5k", -1000L to "-1k", -5000L to "-5k").forEach { (d, lbl) ->
                                        FilterChip(
                                            selected = coinDelta == d.toString(),
                                            onClick = { coinDelta = d.toString() },
                                            label = { Text(lbl) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        val delta = coinDelta.toLongOrNull() ?: 0L
                                        if (coinTarget.isNotBlank() && delta != 0L) onAdjustCoins(coinTarget.trim(), delta, coinReason)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_adjust_coins_button")
                                ) { Text("Apply Coin Change", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
                "Bans" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Ban / Unban User by ZYRO ID", style = MaterialTheme.typography.titleMedium, color = RoseQuartz)
                                OutlinedTextField(
                                    value = banTarget,
                                    onValueChange = { banTarget = it.uppercase() },
                                    label = { Text("Target ZYRO ID") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_ban_target_input")
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(
                                        "CHAT_BAN" to "Chat Ban",
                                        "BAN_1D" to "Ban 1D",
                                        "BAN_7D" to "Ban 7D",
                                        "PERMANENT" to "Perm Ban",
                                        "NONE" to "Unban"
                                    ).forEach { (status, lbl) ->
                                        Button(
                                            onClick = {
                                                if (banTarget.isNotBlank()) onBanUser(banTarget.trim(), status)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (status == "NONE") EmeraldPulse else if (status == "PERMANENT") CrimsonAlert else VelvetSlate,
                                                contentColor = if (status == "NONE" || status == "PERMANENT") androidx.compose.ui.graphics.Color.White else ChampagneGold
                                            ),
                                            modifier = Modifier.height(48.dp)
                                        ) { Text(lbl) }
                                    }
                                }
                            }
                        }
                    }
                }
                "Rooms" -> {
                    if (rooms.isEmpty()) {
                        item { EmptyHintCard("No active rooms to moderate right now.") }
                    }
                    items(rooms, key = { it.id }) { rm ->
                        Surface(
                            color = MidnightSurface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rm.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${rm.category} · Lv.${rm.level} · Owner: ${rm.ownerName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Button(
                                    onClick = { onCloseRoom(rm.id, rm.title) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = androidx.compose.ui.graphics.Color.White),
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Close") }
                            }
                        }
                    }
                }
                else -> {
                    if (reports.isEmpty()) {
                        item { EmptyHintCard("No reports in the Reporter Agent queue.") }
                    }
                    items(reports, key = { it.id }) { rep ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                            border = BorderStroke(1.dp, if (rep.status == "OPEN") RoseQuartz else SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Target: ${rep.targetZyroId} · ${rep.category}", style = MaterialTheme.typography.titleSmall, color = RoseQuartz)
                                    Text(rep.status, style = MaterialTheme.typography.labelSmall, color = if (rep.status == "RESOLVED") EmeraldPulse else ChampagneGold)
                                }
                                Text("Evidence: ${rep.evidence}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("AI Reporter Verdict: ${rep.aiVerdict}", style = MaterialTheme.typography.bodySmall, color = ElectricCyan)
                                if (rep.status != "RESOLVED") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        listOf("CHAT_BAN", "BAN_1D", "BAN_7D", "PERMANENT").forEach { action ->
                                            OutlinedButton(
                                                onClick = { onResolveReport(rep.id, action, rep.aiVerdict) },
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    when (action) {
                                                        "CHAT_BAN" -> "Chat"
                                                        "BAN_1D" -> "1D"
                                                        "BAN_7D" -> "7D"
                                                        else -> "Perm"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (action == "PERMANENT") CrimsonAlert else ChampagneGold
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
            item { Spacer(modifier = Modifier.height(8.dp)) }
            item { Text("Moderation Audit Trail", style = MaterialTheme.typography.titleSmall, color = TextSecondary) }
            items(auditLogs.take(8), key = { it.id }) { log ->
                Text("• ${log.action} (${log.targetId}): ${log.detail}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
    }
}

@Composable
private fun WebsiteRechargeConnectorPreviewDialog(
    appConfig: AppConfigDoc,
    profiles: List<PublicProfile>,
    initialZyroId: String,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var queryId by remember(initialZyroId) { mutableStateOf(initialZyroId.trim().uppercase()) }
    val matched = remember(queryId, profiles) {
        profiles.firstOrNull { it.zyroId.equals(queryId.trim(), ignoreCase = true) }
    }
    val previewUrl = remember(appConfig.rechargeWebsiteUrl, queryId) {
        ZyroCatalog.buildRechargeUrl(appConfig.rechargeWebsiteUrl, queryId)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = { Text("ID Lookup & Checkout Preview", color = ChampagneGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = queryId,
                    onValueChange = { queryId = it.uppercase() },
                    label = { Text("Test ZYRO ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (matched != null) {
                    Surface(color = ObsidianVoid, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${matched.avatarEmoji} ${matched.displayName}", color = ElectricCyan, fontWeight = FontWeight.Bold)
                            Text("ZYRO ID: ${matched.zyroId} · UID: ${matched.userId.take(12)}...", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                } else {
                    Text(
                        "No loaded profile matches '$queryId'.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                if (previewUrl.isNotBlank()) {
                    Text("Connected URL:", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Text(previewUrl, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = TextSecondary)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onToast(if (matched != null) "Verified lookup for ${matched.displayName}" else "Preview closed")
                onDismiss()
            }) { Text("Done") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

