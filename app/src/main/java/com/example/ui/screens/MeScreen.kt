package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.example.data.BffSlotItem
import com.example.data.CoinLedgerEntry
import com.example.data.FamilyDoc
import com.example.data.FriendRecord
import com.example.data.GuardRecord
import com.example.data.NotificationItem
import com.example.data.PublicProfile
import com.example.data.RoomDoc
import com.example.data.ShopCatalogEntry
import com.example.data.SocialCatalog
import com.example.data.TopupOrderDoc
import com.example.data.UserAccount
import com.example.data.VisitorEntry
import com.example.data.ZyroCatalog
import com.example.data.ZyroMediaPrefs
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
fun MeScreen(
    account: UserAccount,
    isVerifiedOwner: Boolean,
    isAdmin: Boolean,
    ownerZyroId: String = "",
    rechargeWebsiteUrl: String = "",
    ledger: List<CoinLedgerEntry>,
    notifications: List<NotificationItem>,
    guards: List<GuardRecord> = emptyList(),
    giftWall: List<com.example.data.GiftWallEntry> = emptyList(),
    topupOrders: List<TopupOrderDoc> = emptyList(),
    rooms: List<RoomDoc> = emptyList(),
    families: List<FamilyDoc> = emptyList(),
    profiles: List<PublicProfile> = emptyList(),
    aiBusy: Boolean,
    aiError: String?,
    onSaveProfile: (String, String, String, String, String, String, String) -> Unit,
    onUpdatePrivacy: (Boolean, Boolean) -> Unit,
    onRunJudgeAgent: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenRoom: (RoomDoc) -> Unit = {},
    onOpenReportDialog: () -> Unit,
    onOpenOwnerPanel: () -> Unit,
    onOpenBindOwnerId: () -> Unit = {},
    onOpenAdminPanel: () -> Unit,
    onPurchaseCatalogItem: (ShopCatalogEntry, String, Long, String?, String?, (ShopCatalogEntry, String) -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onEquipCatalogItem: (ShopCatalogEntry) -> Unit = {},
    onEquipFrame: (String) -> Unit = {},
    onUnequipFrame: () -> Unit = {},
    onUnequipBubble: () -> Unit = {},
    onUnequipEntrance: () -> Unit = {},
    onUnequipSeat: () -> Unit = {},
    onClearExpiredFrame: (String) -> Unit = {},
    onRestoreVipMembership: ((String) -> Unit) -> Unit = {},
    onToast: (String) -> Unit = {},
    openShopSignal: Int = 0,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showBackpackDialog by remember { mutableStateOf(false) }
    var showGiftWallDetail by remember { mutableStateOf(false) }
    var showWebsitePayDialog by remember { mutableStateOf(false) }
    var showGuardDialog by remember { mutableStateOf(false) }
    var viewedGuardProfile by remember { mutableStateOf<FriendRecord?>(null) }
    var showProfileShowcase by remember { mutableStateOf(false) }
    var showMyFullProfile by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showCharmLevels by remember { mutableStateOf(false) }
    var showShopDialog by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(openShopSignal) {
        if (openShopSignal > 0) showShopDialog = true
    }
    var showBadgesDialog by remember { mutableStateOf(false) }
    var showMyHomeDialog by remember { mutableStateOf(false) }
    var showVisitorsDialog by remember { mutableStateOf(false) }
    var showMembershipPopup by remember { mutableStateOf(false) }
    var showVipPrivileges by remember { mutableStateOf(false) }
    var showBffDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var languageMode by remember { mutableStateOf(SocialCatalog.languages.first()) }
    var wornBadgeIds by remember { mutableStateOf(setOf("ach_first", "gr_pop")) }
    var shopExpiryMap by remember(account.userId) {
        mutableStateOf(ZyroMediaPrefs.getShopExpiryMap(context, account.userId))
    }
    var shopOwnedIds by remember(shopExpiryMap) { mutableStateOf(shopExpiryMap.keys) }
    var shopEquippedIds by remember { mutableStateOf(setOf<String>()) }
    var tokenBalance by remember { mutableLongStateOf(0L) }
    var blessingCount by remember { mutableLongStateOf(0L) }
    var bffSlots by remember {
        mutableStateOf(
            listOf(
                BffSlotItem("cp_1", "CP", "CP Partner", level = 0, intimacy = 0L, nextLevelIntimacy = 1000L, daysTogether = 0),
                BffSlotItem("bro_1", "BRO", "Brother", level = 0, intimacy = 0L, nextLevelIntimacy = 1000L),
                BffSlotItem("sis_1", "SIS", "Sister", level = 0, intimacy = 0L, nextLevelIntimacy = 1000L),
                BffSlotItem("best_1", "BESTIE", "Bestie", level = 0, intimacy = 0L, nextLevelIntimacy = 1000L),
                BffSlotItem("conf_1", "CONFIDANT", "Confidant", level = 0, intimacy = 0L, nextLevelIntimacy = 1000L, locked = true)
            )
        )
    }
    var equippedBgId by remember { mutableStateOf("bg_rose") }
    var equippedMicLinkId by remember { mutableStateOf("mc_pulse") }
    var equippedRingId by remember { mutableStateOf("rg_silver") }
    var widgetOffsetX by remember { mutableFloatStateOf(0f) }
    var widgetOffsetY by remember { mutableFloatStateOf(0f) }
    val sampleVisitors = remember { emptyList<VisitorEntry>() }
    val bagCount = remember(account.backpackEntries) { ZyroCatalog.parseBackpack(account.backpackEntries).values.sum() }

    val serverFrameExpiries = remember(account.backpackEntries) {
        com.example.data.ZyroDomainRules.parseFrameExpiries(account.backpackEntries)
    }
    val ownerFrameId = com.example.data.ZyroDomainRules.ZYRO_OWNER_FRAME_ID
    val equippedIsOwnerFrame = account.equippedFrameId == ownerFrameId &&
        (isVerifiedOwner || ownerFrameId in account.ownedItemIds)
    val equippedExpiry = serverFrameExpiries[account.equippedFrameId] ?: shopExpiryMap[account.equippedFrameId] ?: 0L
    val equippedFrameExpired = account.equippedFrameId.isNotBlank() &&
        !com.example.data.ZyroDomainRules.isPermanentOwnerFrame(account.equippedFrameId) &&
        equippedExpiry > 0L && equippedExpiry != Long.MAX_VALUE &&
        equippedExpiry <= System.currentTimeMillis()

    // Safe top-level expiry cleanup (never inside LazyColumn, never clears owner VIP frame!)
    androidx.compose.runtime.LaunchedEffect(account.equippedFrameId, equippedFrameExpired) {
        if (equippedFrameExpired && account.equippedFrameId.isNotBlank()) {
            onClearExpiredFrame(account.equippedFrameId)
        }
    }

    val badge = ZyroCatalog.badgeForChance(account.chancePoints)
    val nextChance = badge.nextChance ?: account.chancePoints.coerceAtLeast(1L)
    val progress = if (badge.nextChance == null) 1f
    else ((account.chancePoints - badge.minChance).toFloat() / (nextChance - badge.minChance).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        ObsidianVoid,
                        Color(0xFF140D2A),
                        Color(0xFF0E0A1D)
                    )
                )
            ),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card
        item {
            val isVipCard = ZyroCatalog.isUserVipActive(account)
            Surface(
                color = MidnightSurface,
                shape = MaterialTheme.shapes.extraLarge,
                border = androidx.compose.foundation.BorderStroke(
                    1.2.dp,
                    if (isVipCard) ChampagneGold.copy(alpha = 0.78f) else SubtleBorder
                ),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val isVip = ZyroCatalog.isUserVipActive(account)
                        val activeFrameEntry = remember(account.equippedFrameId, shopExpiryMap, serverFrameExpiries, equippedFrameExpired, equippedIsOwnerFrame, account.ownedItemIds) {
                            val id = account.equippedFrameId
                            if (id.isBlank() || equippedFrameExpired || equippedIsOwnerFrame) null
                            else {
                                val exp = serverFrameExpiries[id] ?: shopExpiryMap[id] ?: 0L
                                val isActive = exp > System.currentTimeMillis() && exp != Long.MAX_VALUE
                                if (isActive) SocialCatalog.shopItems.firstOrNull { it.id == id } else null
                            }
                        }
                        val activeFrameRemaining = when {
                            equippedIsOwnerFrame -> "Permanent"
                            activeFrameEntry != null -> (serverFrameExpiries[activeFrameEntry.id] ?: shopExpiryMap[activeFrameEntry.id])
                                ?.let { ZyroMediaPrefs.formatRemainingLabel(it) }.orEmpty()
                            else -> ""
                        }
                        val avatarBorderColor = when {
                            equippedIsOwnerFrame -> ChampagneGold
                            activeFrameEntry != null -> CinematicVisualAssets.rarityColor(activeFrameEntry.tag, activeFrameEntry.price)
                            isVip -> androidx.compose.ui.graphics.Color(0xFFE11D48)
                            else -> ChampagneGold
                        }
                        Box(modifier = Modifier.padding(6.dp).size(66.dp), contentAlignment = Alignment.Center) {
                            UserAvatarCircle(
                                avatarEmoji = account.avatarEmoji,
                                customDpUri = account.customDpUri,
                                size = 60.dp,
                                borderColor = avatarBorderColor,
                                borderWidth = if (activeFrameEntry != null) 3.dp else 2.dp,
                                modifier = Modifier
                                    .clickable { showMyFullProfile = true }
                                    .testTag("me_avatar_open_profile")
                            )
                            val ornateStyle = resolveFrameVisualStyle(
                                frameId = if (equippedIsOwnerFrame) ownerFrameId else activeFrameEntry?.id.orEmpty(),
                                crown = false,
                                isVip = isVip,
                                isAdminOrCoLeader = false
                            )
                            if (ornateStyle != FrameVisualStyle.NONE) {
                                SeatFrameOverlay(
                                    style = ornateStyle,
                                    size = 60.dp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showEditDialog = true }
                                .testTag("me_name_open_edit_profile"),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            val myVipLv = maxOf(account.vipLevel.toInt(), ZyroCatalog.vipLevelForPoints(account.vipPoints)).coerceIn(1, 11)
                            VipDisplayNameText(
                                name = ZyroCatalog.formatStyledName(account.displayName, account.styledNameStyle),
                                isVipActive = isVip,
                                vipLevel = myVipLv,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                onLightBg = false
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StarBadgePill(
                                    chancePoints = account.chancePoints,
                                    showCharmPoints = true,
                                    modifier = Modifier
                                        .clickable { showCharmLevels = true }
                                        .testTag("me_charm_badge_button")
                                )
                                if (isVip) {
                                    VipLevelTagPill(
                                        isVipActive = true,
                                        vipLevel = myVipLv,
                                        modifier = Modifier.clickable { showVipPrivileges = true }
                                    )
                                    Surface(
                                        color = Color(0xFF3E2B07),
                                        shape = RoundedCornerShape(50),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
                                        modifier = Modifier.clickable { showVipPrivileges = true }
                                    ) {
                                        Text(
                                            ZyroCatalog.vipRemainingText(account.vipExpiresAtMs),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        color = VelvetSlate,
                                        shape = RoundedCornerShape(50),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                                        modifier = Modifier.clickable { showVipPrivileges = true }
                                    ) {
                                        Text(
                                            "VIP · View Levels",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    "ID: ${account.zyroId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    color = ElectricCyan.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            clipboard.setText(androidx.compose.ui.text.AnnotatedString(account.zyroId))
                                            onToast("ZYRO ID Copied Successfully")
                                        }
                                        .testTag("me_copy_zyro_id_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = "Copy ZYRO ID",
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            "Copy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricCyan,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            Text(
                                "${account.gender} · ${account.country}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(account.bio.ifBlank { "No bio yet" }, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("edit_profile_button")) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = ChampagneGold)
                            }
                            IconButton(onClick = { showSettingsDialog = true }, modifier = Modifier.testTag("me_settings_button")) {
                                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = ElectricCyan)
                            }
                        }
                    }

                    // ZYRO 5-Tile Hub Row: Realistic 3D generated icons (VIP / Shop / Backpack / Play Show / My Home)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Triple(com.example.R.drawable.me_vip_crown_icon, "VIP", { showVipPrivileges = true }),
                            Triple(com.example.R.drawable.me_shop_luxury_icon, "Shop", { showShopDialog = true }),
                            Triple(com.example.R.drawable.me_backpack_vip_icon, "Backpack", { showBackpackDialog = true }),
                            Triple(com.example.R.drawable.me_playshow_icon, "Play Show", { showProfileShowcase = true }),
                            Triple(com.example.R.drawable.me_myhome_icon, "My Home", { showMyHomeDialog = true })
                        ).forEach { (iconRes, label, action) ->
                            val isBackpack = label == "Backpack"
                            Box(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = if (isBackpack) Color(0xFF2E2208) else VelvetSlate,
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        if (isBackpack) 1.4.dp else 1.dp,
                                        if (isBackpack) ChampagneGold else SubtleBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { action() }
                                        .testTag("me_hub_${label.lowercase().replace(" ", "_")}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (label == "Shop") {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(Color(0xFF2B1C4E), Color(0xFF160E2B))
                                                        )
                                                    )
                                                    .border(1.dp, ChampagneGold.copy(alpha = 0.65f), RoundedCornerShape(11.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                ShopStorefrontIcon3D(size = 34.dp)
                                            }
                                        } else {
                                            androidx.compose.foundation.Image(
                                                painter = androidx.compose.ui.res.painterResource(id = iconRes),
                                                contentDescription = label,
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .border(1.dp, ChampagneGold.copy(alpha = if (isBackpack) 0.9f else 0.45f), RoundedCornerShape(11.dp))
                                            )
                                        }
                                        Text(
                                            label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isBackpack) ChampagneGold else Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (isBackpack && bagCount > 0) {
                                    Surface(
                                        color = RoseQuartz,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp)
                                    ) {
                                        Text(
                                            if (bagCount > 99) "99+" else "$bagCount",
                                            color = Color.White,
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                } else if (label == "Play Show") {
                                    Surface(
                                        color = Color(0xFFEC4899),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp)
                                    ) {
                                        Text("NEW", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                    }
                                }
                            }
                        }
                    }

                    // ID Level & Chance Progression
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showCharmLevels = true }
                            .padding(vertical = 4.dp)
                            .testTag("me_charm_progress_card")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${badge.emoji} ${badge.name}", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                            Text(
                                if (badge.nextChance == null) "${account.chancePoints} Charm (MAX)"
                                else "${account.chancePoints} / ${badge.nextChance} Charm",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = ChampagneGold,
                            trackColor = VelvetSlate
                        )
                        Text(
                            if (account.chancePoints >= ZyroCatalog.DIAMOND_4_CHANCE)
                                "💎 Diamond 4 reached! You can create a Family in Discover → Family (12,800 G)."
                            else
                                "Reach Diamond 4 (30,000 Charm) to unlock Family Leader creation (12,800 G).",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (account.chancePoints >= ZyroCatalog.DIAMOND_4_CHANCE) EmeraldPulse else ElectricCyan
                        )
                    }
                }
            }
        }

        // Coin Wallet: Demo In-App Recharge (Play Store / Card) + Official Website QR
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = "Coins", tint = ChampagneGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${account.goldCoins} Gold", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                        }
                        Surface(color = VelvetSlate, shape = RoundedCornerShape(50)) {
                            Text(
                                "${account.familyCoins} FC",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPulse,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenStore,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("me_recharge_button")
                        ) {
                            Text("Coin Store", maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showWebsitePayDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = "Official website QR", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Website QR", maxLines = 1)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Verified Ledger", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse)
                                Text("${account.paidCoinsLedgerTotal} Gold", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        Surface(color = GoldContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Official Grant Ledger", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                Text("${account.grantCoinsLedgerTotal} Gold", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                    Text(
                        "Top up real Gold via Official Website (EasyPaisa, JazzCash & Bank Transfer) or purchase Red Packet packs inside the Coin Store.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    if (topupOrders.isNotEmpty()) {
                        Surface(color = GoldContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Website Auto-TopUp Orders (${topupOrders.size})", style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                topupOrders.take(3).forEach { ord ->
                                    Text(
                                        "• ${ord.provider}: ${ord.amountRs} Rs → +${ord.goldAmount} G (${ord.status})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (ord.status == "CREDITED") EmeraldPulse else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    if (ledger.isNotEmpty()) {
                        ledger.take(4).forEach { entry ->
                            Text(
                                "• ${entry.sourceType}: ${if (entry.amount > 0) "+" else ""}${entry.amount} G — ${entry.reason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (entry.sourceType == "GIFT_REBATE") EmeraldPulse else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Me Hub Menu List: Moments, Stats, Visitors, Invite Friends, Badge, Contributions, Language, Bag
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    data class MeRowItem(
                        val icon: androidx.compose.ui.graphics.vector.ImageVector,
                        val tint: Color,
                        val title: String,
                        val subtitle: String,
                        val action: () -> Unit
                    )
                    listOf(
                        MeRowItem(Icons.Filled.AutoAwesome, Color(0xFFE879F9), "Moments", "View your posts & memories") { showProfileShowcase = true },
                        MeRowItem(Icons.Filled.MonetizationOn, ChampagneGold, "Stats", "Charm ${account.chancePoints} · Lv.${(account.chancePoints / 1000L + 1).coerceAtLeast(1)}") { showCharmLevels = true },
                        MeRowItem(Icons.Filled.Notifications, RoseQuartz, "Visitors", "${sampleVisitors.size} New Visitors") { showVisitorsDialog = true },
                        MeRowItem(Icons.Filled.OpenInBrowser, ElectricCyan, "Invite Friends", "Share ZYRO ID: ${account.zyroId}") {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Join me on ZYRO Voice Rooms & Games! My ZYRO ID: ${account.zyroId}")
                            }
                            runCatching { context.startActivity(Intent.createChooser(sendIntent, "Invite Friends")) }
                        },
                        MeRowItem(Icons.Filled.Shield, Color(0xFFFBBF24), "Badge", "${wornBadgeIds.size}/4 wearing · Tap to customize") { showBadgesDialog = true },
                        MeRowItem(Icons.Filled.AdminPanelSettings, EmeraldPulse, "Contributions", "Family & Room support ledger") { showBffDialog = true },
                        MeRowItem(Icons.Filled.Security, ChampagneGold, "Backpack", "$bagCount items · Frames, Rings & Gifts") { showBackpackDialog = true },
                        MeRowItem(Icons.Filled.Language, ElectricCyan, "Language", languageMode) { showLanguageDialog = true }
                    ).forEach { rowItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { rowItem.action() }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("me_menu_${rowItem.title.lowercase().replace(" ", "_")}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(rowItem.tint.copy(alpha = 0.16f))
                                    .border(1.dp, rowItem.tint.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = rowItem.icon,
                                    contentDescription = rowItem.title,
                                    tint = rowItem.tint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(rowItem.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(
                                rowItem.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (rowItem.title == "Visitors") RoseQuartz else TextSecondary,
                                fontWeight = if (rowItem.title == "Visitors") FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("›", fontSize = 18.sp, color = TextMuted)
                        }
                    }
                }
            }
        }

        // Social Profile Showcase: Gift Wall, Card List (Protect +30), Ribbons (Lv.10), Visitor Book & Language
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showGiftWallDetail = true }
                            .testTag("me_gift_wall_header"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (languageMode == "Roman Urdu") "Gift Wall & Ribbons" else "Gift Wall & Ribbons",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                        Text(
                            "${giftWall.sumOf { it.totalCount }} Received ›",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (giftWall.isEmpty()) {
                        Surface(
                            color = VelvetSlate,
                            shape = MaterialTheme.shapes.medium,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth().clickable { showGiftWallDetail = true }
                        ) {
                            Text(
                                "No gifts on your Gift Wall yet · Every gift sent to your ID (ZYRO, Lamborghini, Tiger, etc.) appears here live!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            giftWall.take(8).forEach { entry ->
                                Surface(
                                    color = VelvetSlate,
                                    shape = MaterialTheme.shapes.medium,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.clickable { showGiftWallDetail = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        RealisticGiftVisual(
                                            giftId = entry.giftId,
                                            giftName = entry.giftName,
                                            size = 24.dp,
                                            accent = ChampagneGold
                                        )
                                        Column {
                                            Text(
                                                "${entry.giftName} ×${entry.totalCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            val shortSender = entry.lastSenderZyroId.ifBlank { entry.lastSenderUid.take(7) }
                                            if (shortSender.isNotBlank()) {
                                                Text(
                                                    "ID: $shortSender",
                                                    fontSize = 9.sp,
                                                    color = ElectricCyan,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    val linkedRibbons = bffSlots.filter { it.partnerName.isNotBlank() }
                    if (linkedRibbons.isEmpty()) {
                        Surface(
                            color = VelvetSlate,
                            shape = MaterialTheme.shapes.medium,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth().clickable { showShopDialog = true }
                        ) {
                            Text(
                                "No ribbons linked yet · Reach 1,000 Charm & buy from Shop to link Brother, Sister, Bestie or CP.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            linkedRibbons.forEach { rib ->
                                Surface(
                                    color = GoldContainer,
                                    shape = MaterialTheme.shapes.medium,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.weight(1f).clickable { showBffDialog = true }
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(rib.partnerAvatar.ifBlank { "💖" }, fontSize = 18.sp)
                                        Text(rib.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                        Text("Lv.${rib.level}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                    }
                                }
                            }
                        }
                    }
                    // Real Top 100 Guard List (Strictly NO self-protect — only other users protect you!)
                    Surface(
                        color = VelvetSlate,
                        shape = MaterialTheme.shapes.medium,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showGuardDialog = true }
                            .testTag("me_guard_list_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("🛡️ Guard List · Top 100 Supporters", style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                Text(
                                    if (guards.isEmpty()) "No guards yet · Gifts & protection from friends rank here"
                                    else "${guards.size} Guards · #1 ${guards.first().senderName} (${guards.first().totalCharm} Charm)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Text("View →", style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    // Visitor Book (3 free slots + VIP note)
                    Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Visitor Book (3 Free Slots)", style = MaterialTheme.typography.labelLarge, color = RoseQuartz)
                            Text("Recent slots: 1. Open  2. Open  3. Open · VIP expands visitor history.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    // Language Toggle (English / Roman Urdu)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Language, contentDescription = "Language", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Language", style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("English", "Roman Urdu").forEach { lang ->
                                FilterChip(
                                    selected = languageMode == lang,
                                    onClick = {
                                        languageMode = lang
                                        onToast("Language preference: $lang")
                                    },
                                    label = { Text(lang) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Privacy & Presence Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VisibilityOff, contentDescription = "Privacy", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Privacy & Presence", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hide Location", style = MaterialTheme.typography.bodyMedium)
                            Text("Never expose precise location publicly", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Switch(checked = account.hideLocation, onCheckedChange = { onUpdatePrivacy(it, account.invisibleMode) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Invisible / Hide Activity", style = MaterialTheme.typography.bodyMedium)
                            Text("Appear offline across Home, Friends, Discover & rooms", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Switch(checked = account.invisibleMode, onCheckedChange = { onUpdatePrivacy(account.hideLocation, it) })
                    }
                    val soundCtx = androidx.compose.ui.platform.LocalContext.current
                    var giftSfxEnabled by remember { mutableStateOf(com.example.data.GiftSoundPrefs.isSoundEnabled(soundCtx)) }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gift Sound Effects", style = MaterialTheme.typography.bodyMedium)
                            Text("Play SoundPool chimes, bangs & Tiger roar during gifts", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Switch(
                            checked = giftSfxEnabled,
                            onCheckedChange = { enabled ->
                                giftSfxEnabled = enabled
                                com.example.data.GiftSoundPrefs.setSoundEnabled(soundCtx, enabled)
                            },
                            modifier = Modifier.testTag("gift_sound_toggle_switch")
                        )
                    }
                }
            }
        }

        // AI Agents Center (Judge, Reporter, Room Invitation)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "AI agents", tint = ElectricCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ZYRO Agents Inbox", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onRunJudgeAgent,
                            enabled = !aiBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("run_judge_agent_button")
                        ) {
                            Text(if (aiBusy) "Working..." else "Judge Award", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenReportDialog,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("open_reporter_agent_button")
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoseQuartz)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reporter", maxLines = 1)
                        }
                    }
                    if (aiError != null) {
                        Text(aiError, style = MaterialTheme.typography.bodySmall, color = CrimsonAlert)
                    }
                    if (notifications.isEmpty()) {
                        Text("No agent notifications yet. Run Judge Agent for your achievement review.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    } else {
                        notifications.take(4).forEach { n ->
                            Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Filled.Notifications, contentDescription = n.agentType, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("${n.agentType} · ${n.title}", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                                        Text(n.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Role-Gated Owner Panel & Admin Panel (invisible to normal users!)
        if (isVerifiedOwner) {
            item {
                Surface(
                    color = GoldContainer,
                    shape = MaterialTheme.shapes.large,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ChampagneGold),
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenOwnerPanel).testTag("owner_panel_entry")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Security, contentDescription = "Owner Panel", tint = ChampagneGold, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Owner Panel", style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                Text(
                                    "Bound ID: ${ownerZyroId.ifBlank { "Tap to bind" }} · Site URL · Shop · Admins",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (ownerZyroId.isBlank()) {
                            TextButton(onClick = onOpenBindOwnerId) {
                                Text("Bind Your Owner ZYRO ID Now →", color = ElectricCyan)
                            }
                        }
                    }
                }
            }
        }
        if (isAdmin) {
            item {
                Surface(
                    color = MidnightSurface,
                    shape = MaterialTheme.shapes.large,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan),
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenAdminPanel).testTag("admin_panel_entry")
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Admin Panel", tint = ElectricCyan, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Panel", style = MaterialTheme.typography.titleMedium, color = ElectricCyan, fontWeight = FontWeight.Bold)
                            Text("Reporter Agent Queue · Bans · Event Moderation", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        // Sign Out via Settings confirm dialog
        item {
            OutlinedButton(
                onClick = { showSettingsDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Settings & Sign out", tint = CrimsonAlert)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Settings & Log Out", color = CrimsonAlert)
            }
        }
    }

    // Draggable Floating Timed Gift-Pack / Monthly Card Widget
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 8.dp,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 12.dp, bottom = 104.dp)
            .offset { IntOffset(widgetOffsetX.roundToInt(), widgetOffsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    widgetOffsetX += dragAmount.x
                    widgetOffsetY += dragAmount.y
                }
            }
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFEC4899), ChampagneGold)))
            .border(1.5.dp, Color.White, RoundedCornerShape(18.dp))
            .clickable { showMembershipPopup = true }
            .testTag("me_floating_card_widget")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("👑", fontSize = 20.sp)
            Text("70% OFF", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("CARD", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF8E1))
        }
    }
    }

    if (showEditDialog) {
        EditProfileDialog(
            account = account,
            onDismiss = { showEditDialog = false },
            onSave = onSaveProfile
        )
    }

    if (showBackpackDialog) {
        BackpackDialog(
            account = account,
            room = null,
            isVerifiedOwner = isVerifiedOwner,
            onDismiss = { showBackpackDialog = false },
            onEquipFrame = onEquipFrame,
            onUnequipFrame = onUnequipFrame,
            onEquipEntrance = { eid ->
                val item = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == eid }
                    ?: if (eid == com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_ID) {
                        com.example.data.ShopCatalogEntry(
                            id = eid,
                            tab = "Voice Room",
                            section = "Entrance Effects",
                            name = com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_NAME,
                            emoji = "👑",
                            description = "Permanent exclusive Owner Royal Entrance",
                            currency = "EARNED",
                            price = 0L,
                            priceLabel = "Permanent"
                        )
                    } else null
                item?.let { onEquipCatalogItem(it) }
            },
            onUnequipEntrance = onUnequipEntrance,
            onEquipSeat = { sid ->
                val item = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == sid }
                    ?: if (sid == com.example.data.ZyroDomainRules.ZYRO_OWNER_SEAT_ID) {
                        com.example.data.ShopCatalogEntry(
                            id = sid,
                            tab = "Voice Room",
                            section = "Seat Effects",
                            name = com.example.data.ZyroDomainRules.ZYRO_OWNER_SEAT_NAME,
                            emoji = "👑",
                            description = "Permanent exclusive Owner Royal Throne",
                            currency = "EARNED",
                            price = 0L,
                            priceLabel = "Permanent"
                        )
                    } else null
                item?.let { onEquipCatalogItem(it) }
            },
            onUnequipSeat = onUnequipSeat,
            onEquipBubble = { bid ->
                com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == bid }?.let { onEquipCatalogItem(it) }
            },
            onUnequipBubble = onUnequipBubble,
            onOpenStore = onOpenStore
        )
    }

    if (showWebsitePayDialog) {
        AlertDialog(
            onDismissRequest = { showWebsitePayDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Official Website Top-Up") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Per ZYRO policy, normal users and Admins cannot purchase coins inside the app.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text("Supported Official Website Methods:", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    Text("• EasyPaisa\n• JazzCash\n• Bank QR Payment", style = MaterialTheme.typography.bodyMedium, color = EmeraldPulse)
                    Text(
                        "Your ZYRO ID (${account.zyroId}) is validated on the website and verified orders credit separately in the ledger.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (rechargeWebsiteUrl.startsWith("https://", ignoreCase = true)) {
                        Button(
                            onClick = {
                                val url = ZyroCatalog.buildRechargeUrl(rechargeWebsiteUrl, account.zyroId)
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }.onFailure { onToast("Unable to open browser.") }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open ZYRO Recharge Website")
                        }
                    } else {
                        Text(
                            "Official website top-up link is currently being updated. Please check back shortly.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                    }
                }
            },
            confirmButton = { Button(onClick = { showWebsitePayDialog = false }) { Text("Close") } }
        )
    }

    if (showGuardDialog) {
        GuardLeaderboardDialog(
            targetName = account.displayName,
            targetUid = account.userId,
            isSelf = true,
            guards = guards,
            onProtect = {},
            onTapGuard = { g ->
                showGuardDialog = false
                val matched = profiles.firstOrNull { it.userId == g.senderUid }
                viewedGuardProfile = FriendRecord(
                    userId = g.senderUid,
                    zyroId = matched?.zyroId.orEmpty(),
                    displayName = matched?.displayName?.ifBlank { g.senderName } ?: g.senderName,
                    avatarEmoji = matched?.avatarEmoji?.ifBlank { g.senderAvatar } ?: g.senderAvatar,
                    customDpUri = matched?.customDpUri?.ifBlank { g.senderDpUri } ?: g.senderDpUri,
                    gender = matched?.gender.orEmpty().ifBlank { "Unspecified" },
                    country = matched?.country.orEmpty().ifBlank { "Pakistan" },
                    level = charmLevelForPoints(matched?.chancePoints ?: g.totalCharm),
                    charmPoints = matched?.chancePoints ?: g.totalCharm,
                    vipLevel = matched?.vipLevel?.toInt() ?: 0,
                    isVip = matched?.let { ZyroCatalog.isProfileVipActive(it.vipExpiresAtMs) } == true,
                    bio = matched?.bio.orEmpty(),
                    equippedFrameId = matched?.equippedFrameId.orEmpty()
                )
            },
            onDismiss = { showGuardDialog = false }
        )
    }

    if (showProfileShowcase) {
        FullProfileShowcaseDialog(
            account = account,
            rooms = rooms,
            families = families,
            guards = guards,
            onOpenGuards = { showGuardDialog = true },
            onOpenRoom = onOpenRoom,
            onEditProfile = { showEditDialog = true },
            onDismiss = { showProfileShowcase = false }
        )
    }

    if (showSettingsDialog) {
        ZyroSettingsDialog(
            account = account,
            onUpdatePrivacy = onUpdatePrivacy,
            onToast = onToast,
            onSignOut = onSignOut,
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showCharmLevels) {
        CharmAndActiveLevelsDialog(
            account = account,
            onDismiss = { showCharmLevels = false }
        )
    }

    if (showShopDialog) {
        ZyroShopDialog(
            account = account,
            tokenBalance = tokenBalance,
            ownedIds = shopOwnedIds,
            equippedIds = shopEquippedIds,
            expiryMap = shopExpiryMap,
            recipientCandidates = profiles,
            onOpenBackpack = {
                showShopDialog = false
                showBackpackDialog = true
            },
            onOpenRecharge = {
                showShopDialog = false
                onOpenStore()
            },
            onOpenMembership = {
                showShopDialog = false
                showMembershipPopup = true
            },
            onPurchaseItem = { item, duration, effectivePrice, recipientUid, recipientName ->
                onPurchaseCatalogItem(item, duration, effectivePrice, recipientUid, recipientName) { purchasedItem, chosenDuration ->
                    val rawDurMs = SocialCatalog.durationMillis(chosenDuration)
                    val isFrame = SocialCatalog.isFrameItem(purchasedItem)
                    val expiresAt = when {
                        isFrame && rawDurMs <= 0L -> System.currentTimeMillis() + (7L * 24L * 60L * 60L * 1000L)
                        rawDurMs < 0L -> Long.MAX_VALUE
                        else -> System.currentTimeMillis() + rawDurMs
                    }
                    ZyroMediaPrefs.saveShopItemExpiry(context, account.userId, purchasedItem.id, expiresAt)
                    shopExpiryMap = ZyroMediaPrefs.getShopExpiryMap(context, account.userId)
                    shopOwnedIds = shopExpiryMap.keys
                }
            },
            onEquipItem = { item ->
                val serverExp = serverFrameExpiries[item.id] ?: 0L
                val localExp = shopExpiryMap[item.id] ?: 0L
                val bestExp = maxOf(serverExp, localExp)
                val ownedInServer = item.id in account.ownedItemIds
                val active = bestExp == Long.MAX_VALUE || bestExp > System.currentTimeMillis() ||
                    (ownedInServer && bestExp == 0L)
                if (!active) {
                    onToast("${item.name} has expired. Purchase again to wear it.")
                } else {
                    shopEquippedIds = shopEquippedIds + item.id
                    if (SocialCatalog.isFrameItem(item)) onEquipFrame(item.id)
                    else onEquipCatalogItem(item)
                }
            },
            onUnequipItem = { item ->
                shopEquippedIds = shopEquippedIds - item.id
                when {
                    SocialCatalog.isFrameItem(item) -> onUnequipFrame()
                    item.section in listOf("Chat Bubbles", "Room Bubbles") -> onUnequipBubble()
                    item.section in listOf("Room Entrance", "Entrance Effects", "Mounts & Entries") -> onUnequipEntrance()
                    SocialCatalog.isSeatEffectItem(item) -> onUnequipSeat()
                    else -> onToast("Unequipped ${item.name}")
                }
            },
            onToast = onToast,
            onDismiss = { showShopDialog = false },
            rooms = rooms,
            onEnterRoom = { room ->
                showShopDialog = false
                onOpenRoom(room)
            }
        )
    }

    if (showBadgesDialog) {
        BadgesScreenDialog(
            account = account,
            wornBadgeIds = wornBadgeIds,
            onToggleWear = { id ->
                wornBadgeIds = if (id in wornBadgeIds) wornBadgeIds - id
                else if (wornBadgeIds.size < 4) wornBadgeIds + id
                else {
                    onToast("You can wear up to 4 badges at once.")
                    wornBadgeIds
                }
            },
            onToast = onToast,
            onDismiss = { showBadgesDialog = false }
        )
    }

    if (showMyHomeDialog) {
        val cp = bffSlots.firstOrNull { it.slotType == "CP" }
        MyHomeCoupleDialog(
            account = account,
            partnerName = cp?.partnerName.orEmpty(),
            partnerAvatar = cp?.partnerAvatar.orEmpty(),
            blessingCount = blessingCount,
            marriedDays = cp?.daysTogether ?: 0,
            onSendBlessing = { blessingCount += 1L },
            onOpenBff = {
                showMyHomeDialog = false
                showBffDialog = true
            },
            onSendGift = {
                showMyHomeDialog = false
                onOpenStore()
            },
            onToast = onToast,
            onDismiss = { showMyHomeDialog = false }
        )
    }

    if (showBffDialog) {
        MyBffAndIntimateSpaceDialog(
            account = account,
            slots = bffSlots,
            equippedBgId = equippedBgId,
            equippedMicLinkId = equippedMicLinkId,
            equippedRingId = equippedRingId,
            onUpdateDeclaration = { decl ->
                bffSlots = bffSlots.map {
                    if (it.slotType == "CP") it.copy(declaration = decl) else it
                }
                onToast("Intimate declaration updated!")
            },
            onEquipOutfit = { category, itemId ->
                when (category) {
                    "BACKGROUND" -> equippedBgId = itemId
                    "MIC_LINK" -> equippedMicLinkId = itemId
                    "RING" -> equippedRingId = itemId
                }
                onToast("BFF outfit updated!")
            },
            onInviteSlot = { slot ->
                onToast("Invite sent for ${slot.label} slot!")
            },
            onToast = onToast,
            onDismiss = { showBffDialog = false }
        )
    }

    if (showVisitorsDialog) {
        VisitorsLogDialog(
            visitors = sampleVisitors,
            unlocked = "itm_logbook" in shopOwnedIds || ZyroCatalog.isUserVipActive(account),
            onUnlockShop = { showShopDialog = true },
            onOpenVisitor = { v -> onToast("Visited by ${v.displayName} (${v.zyroId})") },
            onDismiss = { showVisitorsDialog = false }
        )
    }

    if (showVipPrivileges) {
        VipPrivilegesDialog(
            account = account,
            onRenewClick = {
                showVipPrivileges = false
                showMembershipPopup = true
            },
            onSendToFriend = {
                onToast("Pick a friend in Message tab to gift VIP!")
            },
            onRestoreMembership = onRestoreVipMembership,
            onDismiss = { showVipPrivileges = false }
        )
    }

    if (showMembershipPopup) {
        MembershipCardPopupDialog(
            rechargeWebsiteUrl = rechargeWebsiteUrl,
            activeZyroId = account.zyroId,
            userId = account.userId,
            onToast = onToast,
            onDismiss = { showMembershipPopup = false }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Select Language") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SocialCatalog.languages.forEach { lang ->
                        Surface(
                            color = if (languageMode == lang) GoldContainer else VelvetSlate,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (languageMode == lang) ChampagneGold else SubtleBorder),
                            modifier = Modifier.fillMaxWidth().clickable {
                                languageMode = lang
                                showLanguageDialog = false
                                onToast("Language switched to $lang")
                            }
                        ) {
                            Text(
                                lang,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (languageMode == lang) ChampagneGold else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text("Close") } }
        )
    }

    if (showMyFullProfile) {
        val myOwnedRooms = remember(rooms, account.userId) { rooms.filter { it.ownerUid == account.userId } }
        val myFamily = remember(families, account.familyId) { families.firstOrNull { it.id == account.familyId } }
        val selfRecord = remember(account, myFamily) {
            FriendRecord(
                userId = account.userId,
                zyroId = account.zyroId,
                displayName = ZyroCatalog.formatStyledName(account.displayName, account.styledNameStyle),
                avatarEmoji = account.avatarEmoji,
                customDpUri = account.customDpUri,
                gender = account.gender.ifBlank { "Unspecified" },
                country = account.country.ifBlank { "Pakistan" },
                level = charmLevelForPoints(account.chancePoints),
                charmPoints = account.chancePoints,
                vipLevel = account.vipLevel.toInt(),
                isVip = ZyroCatalog.isUserVipActive(account),
                bio = account.bio,
                hideLocation = account.hideLocation,
                invisibleMode = account.invisibleMode,
                familyName = myFamily?.name.orEmpty(),
                familyTag = myFamily?.tag.orEmpty(),
                familyLevel = myFamily?.level?.toInt() ?: 1,
                equippedBadgeEmojis = emptyList(),
                equippedFrameId = account.equippedFrameId
            )
        }
        FullPublicProfileDialog(
            viewerAccount = account,
            target = selfRecord,
            isFriend = false,
            isSelf = true,
            bffSlots = bffSlots,
            guards = guards,
            giftWall = giftWall,
            ownedRooms = myOwnedRooms,
            onSendGift = {},
            onChat = {},
            onAddFriend = {},
            onDeleteFriend = {},
            onEditOwnProfile = { showMyFullProfile = false; showEditDialog = true },
            onOpenGuard = { showMyFullProfile = false; showGuardDialog = true },
            onTapGuard = { g ->
                showMyFullProfile = false
                val matched = profiles.firstOrNull { it.userId == g.senderUid }
                viewedGuardProfile = FriendRecord(
                    userId = g.senderUid,
                    zyroId = matched?.zyroId.orEmpty(),
                    displayName = matched?.displayName?.ifBlank { g.senderName } ?: g.senderName,
                    avatarEmoji = matched?.avatarEmoji?.ifBlank { g.senderAvatar } ?: g.senderAvatar,
                    customDpUri = matched?.customDpUri?.ifBlank { g.senderDpUri } ?: g.senderDpUri,
                    gender = matched?.gender.orEmpty().ifBlank { "Unspecified" },
                    country = matched?.country.orEmpty().ifBlank { "Pakistan" },
                    level = charmLevelForPoints(matched?.chancePoints ?: g.totalCharm),
                    charmPoints = matched?.chancePoints ?: g.totalCharm,
                    vipLevel = matched?.vipLevel?.toInt() ?: 0,
                    isVip = matched?.let { ZyroCatalog.isProfileVipActive(it.vipExpiresAtMs) } == true,
                    bio = matched?.bio.orEmpty(),
                    equippedFrameId = matched?.equippedFrameId.orEmpty()
                )
            },
            onOpenBff = { showMyFullProfile = false; showBffDialog = true },
            onOpenMyHome = { showMyFullProfile = false; showMyHomeDialog = true },
            onOpenVip = { showMyFullProfile = false; showVipPrivileges = true },
            onOpenRoom = { rm -> showMyFullProfile = false; onOpenRoom(rm) },
            onReport = {},
            onBlock = {},
            onChangeAlias = {},
            onToast = onToast,
            onDismiss = { showMyFullProfile = false }
        )
    }

    viewedGuardProfile?.let { guardTarget ->
        FullPublicProfileDialog(
            viewerAccount = account,
            target = guardTarget,
            isFriend = false,
            isSelf = guardTarget.userId == account.userId,
            bffSlots = emptyList(),
            guards = emptyList(),
            ownedRooms = rooms.filter { it.ownerUid == guardTarget.userId },
            onSendGift = { onToast("Join their room to send a gift!") },
            onChat = { onToast("Open Messages to chat with ${guardTarget.displayName}") },
            onAddFriend = { onToast("Friend request ready for ${guardTarget.displayName}") },
            onDeleteFriend = {},
            onEditOwnProfile = { viewedGuardProfile = null; showEditDialog = true },
            onOpenGuard = { viewedGuardProfile = null; showGuardDialog = true },
            onOpenBff = { viewedGuardProfile = null; showBffDialog = true },
            onOpenMyHome = { viewedGuardProfile = null; showMyHomeDialog = true },
            onOpenRoom = { rm -> viewedGuardProfile = null; onOpenRoom(rm) },
            onReport = { onOpenReportDialog() },
            onBlock = { onToast("Blocked ${guardTarget.displayName}") },
            onChangeAlias = {},
            onToast = onToast,
            onDismiss = { viewedGuardProfile = null }
        )
    }

    if (showGiftWallDetail) {
        GiftWallDetailDialog(
            ownerName = account.displayName,
            charmPoints = account.chancePoints,
            giftWall = giftWall,
            onDismiss = { showGiftWallDetail = false }
        )
    }
}
