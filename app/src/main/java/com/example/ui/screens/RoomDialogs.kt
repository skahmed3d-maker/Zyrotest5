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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AuditLogEntry
import com.example.data.GiftCatalogItem
import com.example.data.PublicProfile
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import kotlin.random.Random

internal data class DrawerGiftSpec(
    val id: String,
    val name: String,
    val emoji: String,
    val cost: Long,
    val badge: String = "",
    val badgeColor: Color = Color(0xFFFF4D8D)
) {
    fun toCatalogItem(): GiftCatalogItem {
        val tier = when {
            cost >= 10_000L -> com.example.data.GiftTier.MYTHIC
            cost >= 999L -> com.example.data.GiftTier.LUXURY
            else -> com.example.data.GiftTier.STANDARD
        }
        return GiftCatalogItem(id = id, name = name, emoji = emoji, coinCost = cost, tier = tier)
    }
}

internal val drawerMainGifts = listOf(
    DrawerGiftSpec("g_love_kettle", "Love Kettle", "🫖", 280L, "HOT", Color(0xFFEF4444)),
    DrawerGiftSpec("g_sphinx", "Golden Sphinx", "🦁", 200L, "Lottery", Color(0xFFF59E0B)),
    DrawerGiftSpec("g_scarf_d", "Desert Scarf", "🧣", 100L, "Lottery", Color(0xFFF59E0B)),
    DrawerGiftSpec("g_boots", "Ranger Boots", "🥾", 200L, "Event", Color(0xFF8B5CF6)),
    DrawerGiftSpec("g_helm", "Lion Helm", "⛑️", 300L, "Event", Color(0xFF8B5CF6)),
    DrawerGiftSpec("g_tbox", "Treasure Box", "🧰", 600L, "Fortnight", Color(0xFF06B6D4)),
    DrawerGiftSpec("g_outlaw", "Outlaw Crest", "🏴‍☠️", 9999L, "Exclusive", Color(0xFFE11D48)),
    DrawerGiftSpec("g_crystal_egg", "Crystal Egg", "🥚", 9999L, "Endorse", Color(0xFFEC4899)),
    DrawerGiftSpec("g_fate_orb", "Fate Orb", "🔮", 100L, "HOT", Color(0xFFEF4444)),
    DrawerGiftSpec("g_sky_mirage", "Sky Mirage", "🛸", 69999L, "NEW", Color(0xFF10B981)),
    DrawerGiftSpec("g_rose_halo", "Rose Halo", "🌹", 999L, "HOT", Color(0xFFEF4444)),
    DrawerGiftSpec("g_flame_wolf", "Flame Wolf", "🐺", 999L, "Family", Color(0xFF3B82F6)),
    DrawerGiftSpec("g_warm_scarf", "Warm Scarf", "🧣", 200L, "", Color.Transparent),
    DrawerGiftSpec("g_wing_watch", "Winged Watch", "⌚", 200L, "NEW", Color(0xFF10B981)),
    DrawerGiftSpec("g_private_jet", "Private Jet", "🛩️", 52013L, "Exclusive", Color(0xFFE11D48)),
    DrawerGiftSpec("g_fireworks", "Fireworks", "🎆", 2000L, "Event", Color(0xFF8B5CF6)),
    DrawerGiftSpec("g_hyper_car", "Hyper Car", "🏎️", 9999L, "HOT", Color(0xFFEF4444)),
    DrawerGiftSpec("g_sakura_kiss", "Sakura Kiss", "🌸", 19999L, "Endorse", Color(0xFFEC4899)),
    DrawerGiftSpec("g_prism_ferry", "Prism Ferry", "⛴️", 9999L, "NEW", Color(0xFF10B981)),
    DrawerGiftSpec("g_calli_fan", "Calligraphy Fan", "🪭", 150L, "Activity", Color(0xFFF97316)),
    DrawerGiftSpec("g_falcon", "Golden Falcon", "🦅", 600L, "Family", Color(0xFF3B82F6)),
    DrawerGiftSpec("g_sky_castle", "Sky Castle", "🏰", 131420L, "Exclusive", Color(0xFFE11D48)),
    DrawerGiftSpec("g_rose_villa", "Rose Villa", "🏡", 39999L, "HOT", Color(0xFFEF4444)),
    DrawerGiftSpec("g_star_kiss", "Star Kiss", "💋", 1200L, "", Color.Transparent),
    DrawerGiftSpec("g_glow_potion", "Glow Potion", "🧪", 1000L, "Event", Color(0xFF8B5CF6)),
    DrawerGiftSpec("g_love_u", "Love U", "💖", 30L, "", Color.Transparent),
    DrawerGiftSpec("g_heart", "Heart", "❤️", 520L, "HOT", Color(0xFFEF4444)),
    DrawerGiftSpec("g_moon_boat", "Moon Boat", "🌙", 18888L, "Endorse", Color(0xFFEC4899)),
    DrawerGiftSpec("g_balloons", "Balloons", "🎈", 5200L, "Activity", Color(0xFFF97316)),
    DrawerGiftSpec("g_love_letter", "Love Letter", "💌", 200L, "", Color.Transparent),
    DrawerGiftSpec("g_lipstick", "Lipstick", "💄", 180L, "", Color.Transparent),
    DrawerGiftSpec("g_lemon_fizz", "Lemon Fizz", "🍋", 188L, "", Color.Transparent),
    DrawerGiftSpec("g_lollipop", "Lollipop", "🍭", 20L, "", Color.Transparent),
    DrawerGiftSpec("g_finger_heart", "Finger Heart", "🫰", 90L, "", Color.Transparent),
    DrawerGiftSpec("g_moon_pillow", "Moon Pillow", "🛏️", 120L, "", Color.Transparent),
    DrawerGiftSpec("g_cricket_bat", "Cricket Bat", "🏏", 200L, "Event", Color(0xFF8B5CF6)),
    DrawerGiftSpec("g_watermelon", "Watermelon", "🍉", 150L, "", Color.Transparent),
    DrawerGiftSpec("g_lemons", "Lemons", "🍋", 192L, "", Color.Transparent),
    DrawerGiftSpec("g_vip_invite", "VIP Invite", "🎟️", 300L, "Fortnight", Color(0xFF06B6D4)),
    DrawerGiftSpec("g_gold_heart", "Golden Heart", "💛", 131420L, "Exclusive", Color(0xFFE11D48))
)

internal val drawerSpecialGifts = listOf(
    DrawerGiftSpec("sp_star_box", "Star Box", "🌟", 220L, "Random", Color(0xFF06B6D4)),
    DrawerGiftSpec("sp_lucky_box", "Lucky Box", "🎁", 88L, "HOT", Color(0xFFEF4444)),
    DrawerGiftSpec("sp_galaxy_rocket", "Galaxy Rocket", "🚀", 99999L, "Exclusive", Color(0xFFE11D48))
)

internal val drawerMemberGifts = listOf(
    DrawerGiftSpec("mb_thumbs_up", "Thumbs Up", "👍", 120L, "Member", Color(0xFF3B82F6)),
    DrawerGiftSpec("mb_light_board", "Light Board", "🪧", 200L, "Member", Color(0xFF3B82F6)),
    DrawerGiftSpec("mb_celebration", "Celebration", "🎉", 2500L, "HOT", Color(0xFFEF4444)),
    DrawerGiftSpec("mb_superstar", "Superstar Aura", "✨", 9999L, "NEW", Color(0xFF10B981))
)

internal val drawerVipGifts = listOf(
    DrawerGiftSpec("g_neon_superbike", "Neon Superbike", "🏍️", 120000L, "LIVE FX", Color(0xFF06B6D4)),
    DrawerGiftSpec("vp_vr_visor", "VR Visor", "🥽", 150L, "VIP", Color(0xFFF59E0B)),
    DrawerGiftSpec("vp_star_orb", "Star Orb", "🪩", 520L, "VIP", Color(0xFFF59E0B)),
    DrawerGiftSpec("vp_magic_lamp", "Magic Lamp", "🪔", 2000L, "VIP", Color(0xFFF59E0B)),
    DrawerGiftSpec("vp_music_box", "Music Box", "🎶", 5200L, "VIP", Color(0xFFF59E0B)),
    DrawerGiftSpec("vp_superbike", "Superbike", "🏍️", 8888L, "Exclusive", Color(0xFFE11D48)),
    DrawerGiftSpec("vp_vip_card", "VIP Card", "💳", 300L, "VIP", Color(0xFFEC4899))
)

internal val drawerLegendaryVipGifts = listOf(
    DrawerGiftSpec("g_zyro_legendary", "ZYRO", "👑", 1305200L, "13L+ VIDEO", Color(0xFFFFB703)),
    DrawerGiftSpec("g_imperial_private_jet", "Imperial Private Jet", "🛩️", 1300000L, "13L JET FX", Color(0xFF0EA5E9)),
    DrawerGiftSpec("g_sovereign_crown", "Royal Sovereign Crown", "👑", 1300000L, "13L CROWN", Color(0xFFE11D48)),
    DrawerGiftSpec("g_celestial_palace", "Celestial Sky Palace", "🏰", 1300000L, "13L PALACE", Color(0xFF8B5CF6)),
    DrawerGiftSpec("g_golden_phoenix", "Golden Phoenix Throne", "🦅", 880000L, "PHOENIX", Color(0xFFF97316)),
    DrawerGiftSpec("g_imperial_dragon", "Imperial Dragon King", "🐉", 650000L, "DRAGON", Color(0xFFEF4444)),
    DrawerGiftSpec("g_rainbow_lamborghini", "Rainbow Lamborghini", "🌈", 480000L, "RAINBOW", Color(0xFFEC4899)),
    DrawerGiftSpec("g_royal_yacht", "Royal Super Yacht", "🛥️", 380000L, "YACHT FX", Color(0xFF06B6D4)),
    DrawerGiftSpec("g_sky_cruiser", "Sky Mirage Cruiser", "🛸", 300000L, "COSMIC", Color(0xFF3B82F6)),
    DrawerGiftSpec("g_diamond_jet", "Diamond Private Jet", "🛩️", 240000L, "JET FX", Color(0xFF0EA5E9)),
    DrawerGiftSpec("g_lamborghini", "Lamborghini", "🏎️", 180000L, "V12 FX", Color(0xFFFFB703)),
    DrawerGiftSpec("g_royal_tiger", "Royal Tiger", "🐯", 50000L, "ROAR FX", Color(0xFFFFB703))
)

@Composable
fun GiftDrawerDialog(
    account: UserAccount,
    room: RoomDoc,
    initialRecipient: String? = null,
    onDismiss: () -> Unit,
    onOpenStore: () -> Unit,
    onSendGift: (GiftCatalogItem, String, Int, String?) -> Unit,
    onSendFreeGift: (giftId: String, recipientName: String) -> Unit = { _, _ -> }
) {
    val occupants = remember(room.seatOccupantEntries) {
        ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries).values.sortedBy { it.seatIndex }
    }
    data class RecipientChip(val label: String, val emoji: String, val dpUri: String, val isVip: Boolean)
    val recipientChips = remember(room, account, occupants) {
        buildList {
            add(RecipientChip(room.ownerName.ifBlank { "Owner" }, "👑", room.ownerDpUri, false))
            occupants.forEach { occ ->
                if (occ.name != room.ownerName) {
                    add(RecipientChip(occ.name, occ.avatarEmoji, occ.customDpUri, occ.isVip))
                }
            }
            if (account.displayName.isNotBlank() && account.displayName != room.ownerName) {
                add(RecipientChip(account.displayName, account.avatarEmoji, account.customDpUri, ZyroCatalog.isUserVipActive(account)))
            }
        }.distinctBy { it.label }
    }
    val freeBagCounts = remember(account.freeGiftEntries) {
        account.freeGiftEntries.mapNotNull { raw ->
            val p = raw.split(":")
            if (p.size == 2) p[0] to (p[1].toIntOrNull() ?: 0) else null
        }.filter { it.second > 0 }.toMap()
    }

    val tabNames = remember { listOf("Package", "Gift", "Special", "Member", "VIP", "LEGENDARY VIP") }
    var activeTab by remember { mutableIntStateOf(1) } // 0=Package, 1=Gift, 2=Special, 3=Member, 4=VIP, 5=LEGENDARY VIP
    var recipient by remember(initialRecipient, room.id) {
        mutableStateOf(initialRecipient?.takeIf { it.isNotBlank() } ?: room.ownerName.ifBlank { "Owner" })
    }
    LaunchedEffect(initialRecipient) {
        if (!initialRecipient.isNullOrBlank()) {
            recipient = initialRecipient
        }
    }
    var selectedSpec by remember { mutableStateOf(drawerMainGifts.first()) }
    var selectedFreeGiftId by remember { mutableStateOf(freeBagCounts.keys.firstOrNull() ?: ZyroCatalog.freeGiftCatalog.first().id) }
    var comboCount by remember { mutableIntStateOf(1) }
    val giftAnimCtx = androidx.compose.ui.platform.LocalContext.current
    var animationEnabled by remember {
        mutableStateOf(com.example.data.GiftSoundPrefs.isAnimationEnabled(giftAnimCtx))
    }
    var showSpecialDetails by remember { mutableStateOf(false) }
    val isNormalRoomForPk = room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)
    val pkActiveNow = isNormalRoomForPk && room.pkActive && (room.pkStatus == "LIVE" || room.pkStatus.isBlank()) && room.pkRule != "VOTES" && System.currentTimeMillis() < room.pkEndMs
    var selectedPkTeam by remember(recipient) { mutableStateOf<String?>(null) }

    val currentGiftList = when (activeTab) {
        2 -> drawerSpecialGifts
        3 -> drawerMemberGifts
        4 -> drawerVipGifts
        5 -> drawerLegendaryVipGifts
        else -> drawerMainGifts
    }
    val activeSelectedSpec = if (currentGiftList.any { it.id == selectedSpec.id }) selectedSpec else currentGiftList.first()
    val comboAllowed = ZyroCatalog.isComboAllowed(activeSelectedSpec.cost)
    val effectiveComboCount = if (comboAllowed) comboCount else 1
    val isAllSeatsSelected = recipient == "ALL_SEATS"
    val allSeatsCount = remember(room.ownerName, occupants) {
        buildSet {
            if (room.ownerName.isNotBlank()) add(room.ownerName.lowercase())
            occupants.forEach { add(it.name.lowercase()) }
        }.size.coerceAtLeast(1)
    }
    val effectiveRecipientMult = if (isAllSeatsSelected) allSeatsCount else 1
    val totalCost = activeSelectedSpec.cost * effectiveComboCount * effectiveRecipientMult
    val unitCharm = (activeSelectedSpec.cost / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L)
    val totalPreviewCharm = unitCharm * effectiveComboCount * effectiveRecipientMult
    val maxReturnUnit = ZyroCatalog.maxReturnGoldFor(activeSelectedSpec.cost)
    val maxReturnTotal = maxReturnUnit * effectiveComboCount * effectiveRecipientMult
    val dynamicStatsLine = buildString {
        append("${activeSelectedSpec.name}: +$totalPreviewCharm Charm")
        if (maxReturnTotal > 0L) {
            append(" · Max return up to ${"%,d".format(maxReturnTotal)} Gold")
        } else if (!comboAllowed) {
            append(" · Single send only (No combo 5–50 G)")
        } else {
            append(" · No return under 100 G")
        }
    }
    val pinkSendColor = Color(0xFFFF4D8D)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f))
                .clickable(onClick = onDismiss)
        )
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            shadowElevation = 18.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF281747), Color(0xFF1A102E), Color(0xFF110A1F))
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = ChampagneGold.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                val destinyContext = androidx.compose.ui.platform.LocalContext.current
                val destinyRepo = remember(destinyContext) { com.example.data.DestinyChosenRepository(destinyContext) }
                val destinyConfig by androidx.compose.runtime.produceState(
                    initialValue = com.example.data.DestinyChosenConfigDoc(enabled = false)
                ) {
                    destinyRepo.observeConfig().collect { value = it }
                }
                val destinyProg by androidx.compose.runtime.produceState<com.example.data.DestinyChosenProgressDoc?>(
                    initialValue = null,
                    key1 = account.userId
                ) {
                    destinyRepo.observeProgress(account.userId).collect { value = it }
                }
                var showDestinyFromGift by remember { mutableStateOf(false) }
                if (destinyConfig.enabled) {
                    DestinyChosenGiftBanner(
                        config = destinyConfig,
                        progress = destinyProg,
                        onOpenDetails = { showDestinyFromGift = true }
                    )
                }
                if (showDestinyFromGift && destinyConfig.enabled) {
                    DestinyChosenEventDialog(
                        account = account,
                        config = destinyConfig,
                        onToast = {},
                        onDismiss = { showDestinyFromGift = false }
                    )
                }
                // Header: 5 Tabs + Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(tabNames.indices.toList()) { idx ->
                            val selected = activeTab == idx
                            val isLegendaryTab = idx == 5
                            val label = if (idx == 0) "Package(${freeBagCounts.values.sum()})" else tabNames[idx]
                            Surface(
                                color = when {
                                    isLegendaryTab && selected -> Color(0xFFFFB703)
                                    isLegendaryTab -> Color(0xFF3E2705)
                                    selected -> pinkSendColor
                                    else -> Color.White.copy(alpha = 0.08f)
                                },
                                shape = RoundedCornerShape(50),
                                border = if (isLegendaryTab) BorderStroke(1.2.dp, ChampagneGold.copy(alpha = if (selected) 1f else 0.78f)) else null,
                                modifier = Modifier
                                    .height(34.dp)
                                    .clickable {
                                        activeTab = idx
                                        if (idx in 1..5) {
                                            selectedSpec = when (idx) {
                                                2 -> drawerSpecialGifts.first()
                                                3 -> drawerMemberGifts.first()
                                                4 -> drawerVipGifts.first()
                                                5 -> drawerLegendaryVipGifts.first()
                                                else -> drawerMainGifts.first()
                                            }
                                        }
                                    }
                                    .testTag("gift_tab_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 11.dp)) {
                                    Text(
                                        if (isLegendaryTab) "👑 $label" else label,
                                        fontSize = if (isLegendaryTab) 11.sp else 12.sp,
                                        color = if (isLegendaryTab && selected) Color(0xFF1A0D02) else if (isLegendaryTab) ChampagneGold else Color.White,
                                        fontWeight = if (selected || isLegendaryTab) FontWeight.ExtraBold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Text("✕", color = Color.White.copy(alpha = 0.85f), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                // Recipient Strip + PK team picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("To:", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            val chosenAll = recipient == "ALL_SEATS"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (chosenAll) ChampagneGold.copy(alpha = 0.28f) else Color(0xFF312154))
                                    .border(
                                        if (chosenAll) 1.5.dp else 1.dp,
                                        if (chosenAll) ChampagneGold else ElectricCyan.copy(alpha = 0.45f),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { recipient = "ALL_SEATS" }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                                    .testTag("gift_recipient_all_seats")
                            ) {
                                Text("ALL", fontSize = 10.sp, color = if (chosenAll) ChampagneGold else ElectricCyan, fontWeight = FontWeight.Black)
                                Text(
                                    "All ($allSeatsCount)",
                                    fontSize = 11.sp,
                                    color = if (chosenAll) Color(0xFFFFE082) else Color.White,
                                    fontWeight = if (chosenAll) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                        items(recipientChips) { chip ->
                            val chosen = recipient == chip.label
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (chosen) Color(0xFFFFF7ED) else Color.White.copy(alpha = 0.92f))
                                    .border(
                                        if (chosen) 1.5.dp else 1.dp,
                                        if (chosen) ChampagneGold else Color(0xFFCBD5E1),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { recipient = chip.label }
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                UserAvatarCircle(
                                    avatarEmoji = chip.emoji,
                                    customDpUri = chip.dpUri,
                                    size = 22.dp,
                                    borderColor = if (chip.isVip) Color(0xFFE11D48) else if (chosen) ChampagneGold else Color(0xFFE2E8F0)
                                )
                                Text(
                                    chip.label.take(7),
                                    fontSize = 11.sp,
                                    color = VipStyleSystem.nameColor(isVipActive = chip.isVip, vipLevel = if (chip.isVip) 3 else 0, onLightBg = true),
                                    fontWeight = if (chosen || chip.isVip) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (pkActiveNow && activeTab != 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("RED" to "🔴", "BLUE" to "🔵").forEach { (team, dot) ->
                                val activeTeam = selectedPkTeam == team
                                Surface(
                                    color = if (activeTeam) ChampagneGold.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f),
                                    shape = CircleShape,
                                    modifier = Modifier.clickable { selectedPkTeam = team }.padding(2.dp)
                                ) {
                                    Text(dot, fontSize = 13.sp, modifier = Modifier.padding(4.dp))
                                }
                            }
                        }
                    }
                }

                // Tab-specific Featured Banner & Subtitle
                when (activeTab) {
                    0 -> {
                        Text(
                            "Receiver's Charm +1 · Expired gifts cannot be sent",
                            fontSize = 11.sp,
                            color = Color(0xFF9EEAF9)
                        )
                    }
                    1 -> {
                        Text(
                            dynamicStatsLine,
                            fontSize = 11.sp,
                            color = Color(0xFFFFE082),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    2 -> {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF0E7490), Color(0xFF2563EB))))
                                .border(1.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Open a random gift", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Surprise drops in every Star & Lucky Box", fontSize = 10.sp, color = Color.White.copy(0.85f))
                                }
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.clickable { showSpecialDetails = true }
                                ) {
                                    Text(
                                        "Details",
                                        fontSize = 10.sp,
                                        color = Color(0xFF0E7490),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        Text(dynamicStatsLine, fontSize = 11.sp, color = Color(0xFF9EEAF9), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    3 -> {
                        Text(
                            dynamicStatsLine,
                            fontSize = 11.sp,
                            color = Color(0xFF93C5FD),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    4 -> {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF78350F), Color(0xFFB45309))))
                                .border(1.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                Text("👑 VIP Privileges", fontSize = 12.sp, color = Color(0xFFFFE082), fontWeight = FontWeight.ExtraBold)
                                Text(
                                    "VIP Gift bonuses · Frame, Entry FX & Lucky Gold Return",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(0.92f)
                                )
                            }
                        }
                        Text(dynamicStatsLine, fontSize = 11.sp, color = Color(0xFFFFE082), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                // Grid Content
                if (activeTab == 0) {
                    val bagGiftItems = remember(freeBagCounts) {
                        val baseIds = ZyroCatalog.freeGiftCatalog.map { it.id }.toSet()
                        val extraOwned = freeBagCounts.keys
                            .filter { it !in baseIds && (freeBagCounts[it] ?: 0) > 0 }
                            .mapNotNull { ZyroCatalog.resolveGiftById(it) }
                        extraOwned + ZyroCatalog.freeGiftCatalog
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(215.dp)
                    ) {
                        gridItems(bagGiftItems, key = { it.id }) { fg ->
                            val qty = freeBagCounts[fg.id] ?: 0
                            val active = selectedFreeGiftId == fg.id
                            val isOwnedPremium = ZyroCatalog.freeGiftCatalog.none { it.id == fg.id }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) EmeraldPulse.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.07f))
                                    .border(
                                        if (active) 1.5.dp else 1.dp,
                                        if (active) EmeraldPulse else if (isOwnedPremium) ChampagneGold.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.12f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedFreeGiftId = fg.id }
                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        if (isOwnedPremium) "BAG VIP" else if (qty > 0) "READY" else "0 LEFT",
                                        fontSize = 8.sp,
                                        color = if (isOwnedPremium) ChampagneGold else if (qty > 0) Color(0xFF69F0AE) else Color(0xFFFCA5A5),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    RealisticGiftVisual(
                                        giftId = fg.id,
                                        giftName = fg.name,
                                        size = 42.dp,
                                        selected = selectedFreeGiftId == fg.id,
                                        accent = ChampagneGold
                                    )
                                    Text(fg.name, fontSize = 10.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "×$qty",
                                        fontSize = 10.sp,
                                        color = if (qty > 0) Color(0xFF69F0AE) else Color.White.copy(alpha = 0.45f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("0 Gold · Free Bag Gift", fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))
                        val qty = freeBagCounts[selectedFreeGiftId] ?: 0
                        Button(
                            onClick = {
                                onSendFreeGift(selectedFreeGiftId, recipient.ifBlank { "Owner" })
                                onDismiss()
                            },
                            enabled = qty > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = pinkSendColor, contentColor = Color.White),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(48.dp).testTag("send_free_gift_confirm")
                        ) {
                            Text(if (qty > 0) "Send" else "Bag Empty", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                    ) {
                        gridItems(currentGiftList, key = { it.id }) { spec ->
                            val active = activeSelectedSpec.id == spec.id
                            val isZyroSignature = spec.id == "g_zyro_legendary"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isZyroSignature -> Brush.verticalGradient(listOf(Color(0xFF3E2604), Color(0xFF1D0E2B)))
                                            active -> Brush.verticalGradient(listOf(pinkSendColor.copy(alpha = 0.28f), pinkSendColor.copy(alpha = 0.16f)))
                                            else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.05f)))
                                        }
                                    )
                                    .border(
                                        width = when {
                                            isZyroSignature && active -> 2.4.dp
                                            isZyroSignature -> 1.8.dp
                                            active -> 1.5.dp
                                            else -> 1.dp
                                        },
                                        color = when {
                                            isZyroSignature -> ChampagneGold
                                            active -> pinkSendColor
                                            else -> Color.White.copy(alpha = 0.12f)
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedSpec = spec }
                                    .padding(horizontal = 3.dp, vertical = 6.dp)
                                    .testTag(if (isZyroSignature) "gift_tile_zyro_legendary" else "gift_tile_${spec.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (spec.badge.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (isZyroSignature) Color(0xFFFFB703) else spec.badgeColor)
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                spec.badge,
                                                fontSize = if (isZyroSignature) 6.5.sp else 7.sp,
                                                color = if (isZyroSignature) Color(0xFF1C0E02) else Color.White,
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                    RealisticGiftVisual(
                                        giftId = spec.id,
                                        giftName = spec.name,
                                        size = if (isZyroSignature) 50.dp else 46.dp,
                                        selected = active || isZyroSignature,
                                        accent = if (isZyroSignature) ChampagneGold else pinkSendColor
                                    )
                                    Text(
                                        spec.name,
                                        fontSize = if (isZyroSignature) 10.5.sp else 9.5.sp,
                                        color = if (isZyroSignature) ChampagneGold else Color.White,
                                        fontWeight = if (isZyroSignature) FontWeight.Black else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "🪙 ${"%,d".format(spec.cost)}",
                                        fontSize = 9.5.sp,
                                        color = Color(0xFFFFE082),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    if (spec.cost >= 10_000L) {
                                        Surface(
                                            color = (if (isZyroSignature) ChampagneGold else ElectricCyan).copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                "GLOBAL",
                                                fontSize = 6.5.sp,
                                                color = if (isZyroSignature) ChampagneGold else ElectricCyan,
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom bar: Gold balance (+), Animation toggle, Qty chips (1,5,10,99), pink Send
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                color = ChampagneGold.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .border(1.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                                    .clickable {
                                        onDismiss()
                                        onOpenStore()
                                    }
                                    .testTag("gift_drawer_recharge_pill")
                            ) {
                                Text(
                                    "🪙 ${account.goldCoins}  +",
                                    fontSize = 11.sp,
                                    color = Color(0xFFFFE082),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Animation", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.8f))
                                Switch(
                                    checked = animationEnabled,
                                    onCheckedChange = {
                                        animationEnabled = it
                                        com.example.data.GiftSoundPrefs.setAnimationEnabled(giftAnimCtx, it)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = pinkSendColor
                                    )
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(1, 5, 10, 99).forEach { count ->
                                    val enabledPill = comboAllowed || count == 1
                                    val activeCombo = effectiveComboCount == count
                                    Surface(
                                        color = when {
                                            activeCombo -> ChampagneGold
                                            enabledPill -> Color.White.copy(alpha = 0.12f)
                                            else -> Color.White.copy(alpha = 0.04f)
                                        },
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .clickable(enabled = enabledPill) { comboCount = count }
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                            Text(
                                                "×$count",
                                                fontSize = 11.sp,
                                                color = when {
                                                    activeCombo -> Color(0xFF1A102E)
                                                    enabledPill -> Color.White
                                                    else -> Color.White.copy(alpha = 0.30f)
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    onSendGift(activeSelectedSpec.toCatalogItem(), recipient.ifBlank { "Owner" }, effectiveComboCount, selectedPkTeam)
                                    if (account.goldCoins >= totalCost) {
                                        onDismiss()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = pinkSendColor, contentColor = Color.White),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("send_vip_gift_confirm")
                            ) {
                                Text(
                                    "Send ($totalCost G)",
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSpecialDetails) {
        AlertDialog(
            onDismissRequest = { showSpecialDetails = false },
            containerColor = MidnightSurface,
            title = { Text("Random Gift Odds", fontWeight = FontWeight.Bold, color = ElectricCyan) },
            text = {
                Text(
                    "Opening a Star Box or Lucky Box awards one random gift directly into your recipient's Charm wall:\n• Common Gift: 65%\n• Rare Frame / Effect: 25%\n• Mythic Jackpot Gift: 10%\nReceiver always gains at least +10 Charm.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE5DEFF)
                )
            },
            confirmButton = { TextButton(onClick = { showSpecialDetails = false }) { Text("Close", color = ElectricCyan) } }
        )
    }
}

@Composable
fun EmojiStickerDialog(
    onDismiss: () -> Unit,
    onSendEmoji: (String) -> Unit,
    onSendSticker: (String) -> Unit
) {
    val quickActions = remember {
        listOf(
            "🎰" to "Lottery",
            "✌️" to "RPS",
            "🎲" to "Dice",
            "⚡" to "Burst",
            "🪙" to "Coin",
            "👋" to "Wave"
        )
    }
    val normalEmojis = remember {
        listOf(
            "😀", "😂", "🤣", "😍", "🥰",
            "😘", "😎", "🤩", "🥳", "😭",
            "🙏", "❤️", "💖", "🔥", "🎉",
            "👏", "💯", "🌹", "👑", "✨",
            "🎶", "🎧", "💃", "🕺", "🤝",
            "🫶", "😉", "😜", "😇", "🥺",
            "🤗", "🤭", "🤔", "😴", "😱",
            "🤯", "💪", "👍", "✌️", "🫡"
        )
    }
    val reactionRow = remember {
        listOf(
            "🙏" to "Thanks",
            "😂" to "Tears of Joy",
            "🎉" to "Cheer Up",
            "😘" to "Kiss",
            "❤️" to "Love You",
            "🎧" to "DJ"
        )
    }
    // 0 = Normal Emojis, 1 = ZYRO Emojis (60 animated blue stickers + saved stickers)
    var activeTab by remember { mutableIntStateOf(0) }
    var selectedEmojiCat by remember { mutableStateOf(ZyroEmojiCategory.MOODS) }
    val slideProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        slideProgress.animateTo(1f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
    }
    val pinkAccent = Color(0xFFFF4D8D)
    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle dim scrim — tap outside to dismiss while keeping room stage visible behind
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f * slideProgress.value))
                    .clickable(onClick = onDismiss)
            )
            // Compact bottom-to-top Emoji Sheet matching GiftDrawerDialog aesthetic
            Surface(
                color = Color.Transparent,
                shape = sheetShape,
                shadowElevation = 18.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .graphicsLayer {
                        translationY = (1f - slideProgress.value) * 320f
                        alpha = slideProgress.value.coerceIn(0f, 1f)
                    }
                    .testTag("emoji_bottom_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF281747), Color(0xFF1A102E), Color(0xFF110A1F))
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = ChampagneGold.copy(alpha = 0.42f),
                            shape = sheetShape
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Drag handle pill for tactile bottom-sheet feel
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(38.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.28f))
                    )

                    // Header: Normal Emojis / ZYRO Emojis tabs + Close button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val tabs = listOf("Normal Emojis", "ZYRO Emojis")
                        tabs.forEachIndexed { idx, label ->
                            val selected = activeTab == idx
                            Surface(
                                color = when {
                                    selected && idx == 0 -> pinkAccent
                                    selected && idx == 1 -> Color(0xFF0284C7)
                                    else -> Color.White.copy(alpha = 0.08f)
                                },
                                shape = RoundedCornerShape(50),
                                border = if (selected) BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)) else null,
                                modifier = Modifier
                                    .height(40.dp)
                                    .clickable { activeTab = idx }
                                    .testTag(if (idx == 0) "emoji_tab_normal" else "emoji_tab_zyro")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = if (idx == 0) "😀 $label" else "⚡ $label",
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp).testTag("emoji_sheet_close")
                        ) {
                            Text(
                                "✕",
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    if (activeTab == 0) {
                        // Compact quick game-action strip (Dice, Coin, RPS, Lottery, Burst, Wave)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(quickActions) { (icon, label) ->
                                Surface(
                                    color = Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable {
                                            val resultText = when (label) {
                                                "Dice" -> "🎲 Rolled ${Random.nextInt(1, 7)}"
                                                "Coin" -> "🪙 ${if (Random.nextBoolean()) "Heads" else "Tails"}"
                                                "RPS" -> "✌️ ${listOf("Rock", "Paper", "Scissors").random()}"
                                                "Lottery" -> "🎰 Drew #${Random.nextInt(1, 100)}"
                                                "Burst" -> "⚡ Light Burst"
                                                else -> "$icon $label"
                                            }
                                            onSendSticker(resultText)
                                            onDismiss()
                                        }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Text(icon, fontSize = 18.sp)
                                        Text(label, fontSize = 11.sp, color = Color(0xFFFFE082), fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                            }
                        }

                        // Compact 5-column Normal Emojis grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(5),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp)
                        ) {
                            gridItems(normalEmojis) { emoji ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.07f))
                                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                                        .clickable {
                                            onSendEmoji(emoji)
                                            onDismiss()
                                        }
                                        .testTag("normal_emoji_$emoji")
                                ) {
                                    Text(emoji, fontSize = 24.sp)
                                }
                            }
                        }

                        // Classic quick reactions strip
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(reactionRow) { (emoji, label) ->
                                Surface(
                                    color = RoseQuartz.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clickable {
                                            onSendSticker("$emoji $label")
                                            onDismiss()
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                        Text("$emoji $label", fontSize = 11.sp, color = Color.White, maxLines = 1)
                                    }
                                }
                            }
                        }
                    } else {
                        // Category filter pills for ZYRO Cute VIP Live Emojis
                        val pickerClock = rememberZyroEmojiClock()
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(ZyroEmojiCategory.entries) { cat ->
                                val selected = selectedEmojiCat == cat
                                val catTint = when (cat) {
                                    ZyroEmojiCategory.LOVE -> Color(0xFFFB4B7C)
                                    ZyroEmojiCategory.ACTIONS -> Color(0xFF10B981)
                                    ZyroEmojiCategory.MOODS -> Color(0xFFF59E0B)
                                    ZyroEmojiCategory.CELEBRATE -> Color(0xFFFB923C)
                                    ZyroEmojiCategory.VIBE -> Color(0xFFA855F7)
                                    ZyroEmojiCategory.CHAT -> Color(0xFFF472B6)
                                }
                                Surface(
                                    color = if (selected) catTint else Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(50),
                                    border = if (selected) BorderStroke(1.dp, Color(0xFFFFE066)) else null,
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clickable { selectedEmojiCat = cat }
                                        .testTag("zyro_emoji_cat_${cat.name}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            cat.label,
                                            fontSize = 11.sp,
                                            color = Color.White,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Compact 4-column ZYRO cute live animated emojis grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        ) {
                            val filtered = ZyroLiveEmojis.catalog.filter { it.category == selectedEmojiCat }
                            gridItems(filtered, key = { it.id }) { def ->
                                val accent = Color(def.accentHex)
                                Surface(
                                    color = Color(0xFF24153F),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.72f)),
                                    modifier = Modifier
                                        .clickable {
                                            onSendEmoji(def.id)
                                            onDismiss()
                                        }
                                        .testTag("zyro_emoji_pick_${def.id}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                    ) {
                                        ZyroCuteVectorEmoji(
                                            def = def,
                                            t = (pickerClock + (def.id.hashCode().and(7) / 8f)) % 1f,
                                            size = 44.dp
                                        )
                                        Text(
                                            def.label,
                                            fontSize = 9.sp,
                                            color = Color(0xFFFFF3E0),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // Compact horizontal Saved Room Stickers row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(ZyroCatalog.stickers) { sticker ->
                                Surface(
                                    color = ChampagneGold.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.42f)),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clickable {
                                            onSendSticker(sticker)
                                            onDismiss()
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                        Text(sticker, fontSize = 11.sp, color = Color(0xFFFFE082), fontWeight = FontWeight.SemiBold, maxLines = 1)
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

@Composable
fun TimedGiftBoxesDialog(
    vipActive: Boolean,
    onDismiss: () -> Unit,
    onOpenBlindBox: (Int) -> Unit
) {
    var claimedBoxes by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var rewardPopupLabel by remember { mutableStateOf<String?>(null) }
    var completedTasks by remember { mutableStateOf<Set<String>>(setOf("msg")) }
    val boxes = ZyroCatalog.timedBoxes

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF17112B),
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Daily Task", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
                Text(
                    "Watching for some time in the Voice Room to open corresponding Treasure Box~",
                    fontSize = 11.sp,
                    color = Color(0xFFC8BEE8),
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 4x2 Treasure Box Grid (6 Free + 2 VIP Only on right column)
                boxes.chunked(4).forEachIndexed { rowIdx, rowBoxes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowBoxes.forEachIndexed { colIdx, box ->
                            val isClaimed = box.index in claimedBoxes
                            val isVipLocked = box.vipOnly && !vipActive
                            val readyNow = !box.vipOnly && (rowIdx == 0 && colIdx <= 1) && !isClaimed
                            val statusText = when {
                                isClaimed -> "Claimed"
                                isVipLocked -> "VIP Only"
                                readyNow -> "Claim"
                                colIdx == 2 && rowIdx == 0 -> "06:08"
                                else -> "Preparing"
                            }
                            Surface(
                                color = if (box.vipOnly) Color(0xFF2B1C3D) else Color(0xFF211A3A),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    when {
                                        box.vipOnly -> ChampagneGold.copy(0.75f)
                                        readyNow -> Color(0xFFFF8A3D)
                                        else -> Color.White.copy(0.14f)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        when {
                                            isClaimed -> Unit
                                            isVipLocked -> Unit
                                            else -> {
                                                onOpenBlindBox(box.index)
                                                claimedBoxes = claimedBoxes + box.index
                                                rewardPopupLabel = "Roses Gift Card ×1"
                                            }
                                        }
                                    }
                                    .testTag("open_blind_box_${box.index}")
                            ) {
                                Box(modifier = Modifier.padding(vertical = 8.dp, horizontal = 3.dp)) {
                                    if (box.vipOnly) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .clip(RoundedCornerShape(50))
                                                .background(ChampagneGold)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("VIP", fontSize = 7.sp, color = ObsidianVoid, fontWeight = FontWeight.Black)
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            if (isClaimed) "📭" else if (box.vipOnly) "👑" else if (readyNow) "🎁" else "🧰",
                                            fontSize = 22.sp
                                        )
                                        Text(
                                            statusText,
                                            fontSize = 9.sp,
                                            color = when {
                                                isClaimed -> TextMuted
                                                isVipLocked -> ChampagneGold
                                                readyNow -> Color(0xFFFFB74D)
                                                else -> Color(0xFFD6CEEE)
                                            },
                                            fontWeight = if (readyNow || box.vipOnly) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    "Every task you completed will decrease the countdown of treasure box opening for 1 minute",
                    fontSize = 10.sp,
                    color = ElectricCyan,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // 3 Quick Task Rows
                listOf(
                    Triple("follow", "➕ Follow a Voice Room", "Go"),
                    Triple("gift", "🎁 Send Gift for One Time", "Go"),
                    Triple("msg", "💬 Send Message for One Time", "Done")
                ).forEach { (id, title, actionLabel) ->
                    val done = id in completedTasks
                    Surface(
                        color = VelvetSlate,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(title, fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1f))
                            Surface(
                                color = if (done) Color.White.copy(0.14f) else ElectricCyan,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clickable(enabled = !done) {
                                        completedTasks = completedTasks + id
                                    }
                            ) {
                                Text(
                                    if (done) "Done" else actionLabel,
                                    fontSize = 11.sp,
                                    color = if (done) TextSecondary else ObsidianVoid,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = ChampagneGold) } }
    )

    rewardPopupLabel?.let { lbl ->
        YouGotRewardDialog(
            rewards = listOf(RewardTileItem("🌹", "×1", lbl)),
            subtitle = "You can find it at [Gift] - [Package]",
            onDismiss = { rewardPopupLabel = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomToolsDialog(
    room: RoomDoc,
    isVideoRoom: Boolean,
    onDismiss: () -> Unit,
    onToggleMusic: (Boolean, String) -> Unit,
    onLogToolAction: (String, String) -> Unit,
    onTriggerInviteAgent: () -> Unit,
    onOpenPk: () -> Unit = {},
    onOpenRedPacket: () -> Unit = {}
) {
    var luckyNumber by remember { mutableIntStateOf(7) }
    var seatScore by remember { mutableIntStateOf(0) }
    var trackInput by remember { mutableStateOf(room.musicTitle) }
    var micOrderEnabled by remember { mutableStateOf(false) }
    var showWaitingQueue by remember { mutableStateOf(false) }
    var soundEffectActive by remember { mutableStateOf(false) }

    val gameTools = remember {
        listOf(
            "🧧" to "Red Packets",
            "🎨" to "Draw",
            "🏆" to "Big Winner",
            "🔢" to "Lucky Number",
            "🎒" to "Inventory"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = { Text("Room Tools & Games", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Section 1: Game Entertainment
                Text("Game Entertainment", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    gameTools.forEach { (emoji, label) ->
                        Surface(
                            color = VelvetSlate,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .width(86.dp)
                                .clickable {
                                    when (label) {
                                        "Red Packets" -> {
                                            onDismiss()
                                            onOpenRedPacket()
                                        }
                                        "Lucky Number" -> {
                                            luckyNumber = Random.nextInt(1, 100)
                                            onLogToolAction("GAME_ENT", "Lucky Number rolled: $luckyNumber")
                                        }
                                        else -> onLogToolAction("GAME_ENT", "Opened $label in room")
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(emoji, fontSize = 22.sp)
                                Text(label, fontSize = 10.sp, color = Color.White, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // Section 2: Room Tools
                Text("Room Tools", style = MaterialTheme.typography.titleSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                val orderLabel = if (micOrderEnabled) "Close Order" else "Order"
                val roomToolItems = listOf(
                    "🎰" to "Lottery",
                    "⚔️" to "PK",
                    "🎵" to "Music",
                    "🔊" to "Sound Effect",
                    "🎙️" to orderLabel,
                    "📊" to "Scoreboard"
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    roomToolItems.forEach { (emoji, label) ->
                        val isOrderActive = (label == "Close Order") || (label == "Sound Effect" && soundEffectActive)
                        Surface(
                            color = if (isOrderActive) ElectricCyan.copy(alpha = 0.22f) else VelvetSlate,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isOrderActive) ElectricCyan else SubtleBorder
                            ),
                            modifier = Modifier
                                .width(86.dp)
                                .clickable {
                                    when (label) {
                                        "PK" -> {
                                            onDismiss()
                                            onOpenPk()
                                        }
                                        "Order", "Close Order" -> {
                                            micOrderEnabled = !micOrderEnabled
                                            val msg = if (micOrderEnabled) {
                                                "System: Owner enabled Mic Request"
                                            } else {
                                                "System: Owner disabled Mic Request"
                                            }
                                            onLogToolAction("MIC_ORDER", msg)
                                            showWaitingQueue = true
                                        }
                                        "Sound Effect" -> {
                                            soundEffectActive = !soundEffectActive
                                            onLogToolAction("SOUND_FX", "Sound effects ${if (soundEffectActive) "ON" else "OFF"}")
                                        }
                                        "Scoreboard" -> {
                                            seatScore += 10
                                            onLogToolAction("SCOREBOARD", "Updated room scoreboard ($seatScore pts)")
                                        }
                                        "Music" -> onToggleMusic(!room.musicPlaying, trackInput.ifBlank { "Lo-Fi Starlight" })
                                        else -> onLogToolAction("ROOM_TOOL", "Launched $label")
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                                .testTag("room_tool_${label.lowercase().replace(" ", "_")}")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(emoji, fontSize = 22.sp)
                                Text(
                                    label,
                                    fontSize = 10.sp,
                                    color = if (isOrderActive) ElectricCyan else Color.White,
                                    fontWeight = if (isOrderActive) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Quick Waiting Queue Card
                Surface(
                    color = VelvetSlate,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showWaitingQueue = true }
                        .testTag("open_mic_queue_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Mic Queue · Waiting (0 pp)", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                if (micOrderEnabled) "Mic Request is ON · Tap to view queue" else "Mic Request is OFF · Tap Order to enable",
                                fontSize = 11.sp,
                                color = if (micOrderEnabled) EmeraldPulse else TextSecondary
                            )
                        }
                        Text("View ›", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                if (!isVideoRoom) {
                    Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MusicNote, contentDescription = "Music", tint = ElectricCyan)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Room Music", style = MaterialTheme.typography.titleSmall)
                            }
                            OutlinedTextField(
                                value = trackInput,
                                onValueChange = { trackInput = it },
                                label = { Text("Track / Authorized Stream") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onToggleMusic(!room.musicPlaying, trackInput.ifBlank { "Lo-Fi Starlight" }) },
                                    modifier = Modifier.weight(1f)
                                ) { Text(if (room.musicPlaying) "Pause" else "Play") }
                            }
                            Text(
                                "Note: Local phone audio stays local unless streamed via an authorized shared source.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Casino, contentDescription = "Lucky number", tint = EmeraldPulse)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Free Lucky Number & Scoring", style = MaterialTheme.typography.titleSmall)
                        }
                        Text("Lucky Draw (Free, No Wagering): $luckyNumber", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { luckyNumber = Random.nextInt(1, 100) }) { Text("Draw 1-99") }
                            TextButton(onClick = { seatScore += 10 }) { Text("Score +10 ($seatScore)") }
                        }
                    }
                }

                Button(
                    onClick = {
                        onTriggerInviteAgent()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = "Invite followers", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Room Invitation Agent")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )

    if (showWaitingQueue) {
        AlertDialog(
            onDismissRequest = { showWaitingQueue = false },
            containerColor = MidnightSurface,
            title = {
                Text(
                    "Waiting (0 pp)",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🎙️", fontSize = 36.sp)
                    Text(
                        "No one is queuing for the mic",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        if (micOrderEnabled) "System: Owner enabled Mic Request" else "System: Owner disabled Mic Request",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (micOrderEnabled) EmeraldPulse else TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        micOrderEnabled = !micOrderEnabled
                        onLogToolAction(
                            "MIC_ORDER",
                            if (micOrderEnabled) "System: Owner enabled Mic Request" else "System: Owner disabled Mic Request"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (micOrderEnabled) RoseQuartz else ElectricCyan,
                        contentColor = if (micOrderEnabled) Color.White else ObsidianVoid
                    )
                ) {
                    Text(if (micOrderEnabled) "Close Order" else "Enable Order", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWaitingQueue = false }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomSettingsAndInfoDialog(
    account: UserAccount,
    room: RoomDoc,
    profiles: List<PublicProfile> = emptyList(),
    isOwner: Boolean,
    isCoLeader: Boolean = false,
    auditLogs: List<AuditLogEntry>,
    dailyExp: com.example.data.RoomDailyExpDoc? = null,
    onDismiss: () -> Unit,
    onOpenLevels: () -> Unit = {},
    onOpenMemberGroup: () -> Unit = {},
    onToggleFollowJoin: () -> Unit = {},
    onKickMemberRequest: (targetId: String, targetName: String) -> Unit = { _, _ -> },
    onUnblockMember: (targetId: String) -> Unit = {},
    onToggleRoomAdmin: (targetUid: String, targetName: String) -> Unit = { _, _ -> },
    onToggleRoomCoLeader: (targetUid: String, targetName: String) -> Unit = { _, _ -> },
    onBatchSeatControl: (action: String) -> Unit = {},
    onSetRoomPassword: (enabled: Boolean, pin: String) -> Unit = { _, _ -> },
    onSave: (title: String, announcement: String, partnerSeat: Boolean, guestSeats: Boolean, hqAudio: Boolean, chatRestrict: Boolean, noRedPackets: Boolean, bgStyle: String, roomDpEmoji: String, roomDpUri: String) -> Unit
) {
    val canManageRoom = isOwner || (room.permanent && isCoLeader)
    val profileByUid = remember(profiles) { profiles.associateBy { it.userId } }
    val effectiveRoomBg = ZyroCatalog.effectiveBgStyleForLevel(room.bgStyle, room.level.toInt())
    var activeTab by remember { mutableStateOf("Info") }
    var title by remember { mutableStateOf(room.title) }
    var announcement by remember { mutableStateOf(room.announcement) }
    var partnerSeat by remember { mutableStateOf(room.partnerSeatEnabled) }
    var guestSeats by remember { mutableStateOf(room.guestSeatsEnabled) }
    var hqAudio by remember { mutableStateOf(room.highQualityAudio) }
    var chatRestrict by remember { mutableStateOf(room.chatRestricted) }
    var noRedPackets by remember { mutableStateOf(room.redPacketsDisabled) }
    var banPhotoChat by remember { mutableStateOf(false) }
    var manageEventEnabled by remember { mutableStateOf(false) }
    var passwordOn by remember(room.passwordEnabled) { mutableStateOf(room.passwordEnabled) }
    var passwordPin by remember(room.passwordPin) { mutableStateOf(room.passwordPin) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var bgStyle by remember { mutableStateOf(effectiveRoomBg) }
    var roomDpEmoji by remember { mutableStateOf(room.roomDpEmoji.ifBlank { "🎙️" }) }
    var roomDpUri by remember { mutableStateOf(room.roomDpUri) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val roomDpScope = rememberCoroutineScope()
    val roomDpPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            roomDpScope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    com.example.data.RoomPhotoEncoder.encodeUriToBase64Jpeg(
                        context = context,
                        uri = uri,
                        maxDimension = 300,
                        maxBytes = 40_000
                    )
                }
                encoded.onSuccess { b64 ->
                    val dataUrl = "data:image/jpeg;base64,$b64"
                    if (dataUrl.length <= 65_500) {
                        roomDpUri = dataUrl
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            "Photo too large. Choose a smaller Room DP.",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                }.onFailure { err ->
                    android.widget.Toast.makeText(
                        context,
                        err.message ?: "Could not load Room DP image.",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    var manualKickInput by remember { mutableStateOf("") }
    var showAdminsManageDialog by remember { mutableStateOf(false) }
    var showCoLeadersManageDialog by remember { mutableStateOf(false) }

    val isMember = account.userId in room.memberUids
    val nextThreshold = ZyroCatalog.roomLevelThresholds.getOrNull(room.level.toInt()) ?: 24_000_000L
    val prevThreshold = ZyroCatalog.roomLevelThresholds.getOrNull((room.level - 1).toInt().coerceAtLeast(0)) ?: 0L
    val progress = ((room.points - prevThreshold).toFloat() / (nextThreshold - prevThreshold).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val boostMin = ((room.doublePointsUntilMs - System.currentTimeMillis()) / 60_000L).coerceAtLeast(0L)
    val activeBgLabel = ZyroCatalog.roomBgStyles.firstOrNull { it.first == effectiveRoomBg }?.second ?: "Coral Sunset (Lv.1)"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1D133D),
        titleContentColor = Color.White,
        textContentColor = Color.White.copy(alpha = 0.92f),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserAvatarCircle(avatarEmoji = roomDpEmoji, customDpUri = roomDpUri, size = 40.dp, borderColor = ChampagneGold)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RoomLevelBadge(level = room.level.toInt())
                        Text(
                            room.title.ifBlank { "ZYRO Voice Room" },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Text(
                        if (room.permanent) {
                            "${room.category.replace("VOICE", "Music")} · Lv.${room.level} · ID: ${room.id.takeLast(6).uppercase()}"
                        } else {
                            "Temporary Room · ID: ${room.id.takeLast(6).uppercase()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = com.example.ui.theme.StarYellow
                    )
                }
                if (canManageRoom) {
                    IconButton(
                        onClick = { activeTab = "Settings" },
                        modifier = Modifier.testTag("room_info_gear_settings_btn")
                    ) {
                        Text("⚙️", fontSize = 20.sp)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val availableTabs = if (room.permanent) listOf("Info", "Members", "Settings", "Records") else listOf("Info", "Settings")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    availableTabs.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = {
                                Text(
                                    tab,
                                    color = if (activeTab == tab) com.example.ui.theme.StarYellow else Color(0xFFE5DEFF)
                                )
                            }
                        )
                    }
                }

                // Level Progress & Active Locked Background Banner (Advanced Permanent Rooms ONLY!)
                if (room.permanent) {
                    Surface(
                        color = GoldContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth().clickable { onOpenLevels() }.testTag("room_info_levels_card")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Lv.${room.level} · Pts: ${room.points} / $nextThreshold",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                                val dailyCap = com.example.data.ZyroCatalog.ROOM_DAILY_TOTAL_EXP_CAP
                                val todayExpTotal = (dailyExp?.totalExp ?: 0L).coerceIn(0L, dailyCap)
                                Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                                    Text(
                                        "Exp Today ${"%,d".format(todayExpTotal)} / ${"%,d".format(dailyCap)} ›",
                                        fontSize = 9.sp,
                                        color = Color(0xFF1A1238),
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                color = ChampagneGold,
                                trackColor = VelvetSlate
                            )
                            if (boostMin > 0L) {
                                Text("⚡ 2× Points Redeem Card Active (${boostMin + 1} min left)", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse, fontWeight = FontWeight.Bold)
                            } else {
                                Text("Locked wallpapers automatically unlock when your room levels up!", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }

                if (activeTab == "Info") {
                    if (room.permanent) {
                        // Owner + Admins Showcase Strip (Advanced Permanent Rooms ONLY)
                        val maxAdmins = ZyroCatalog.adminSlotsForLevel(room.level.toInt())
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAdminsManageDialog = true }
                                .testTag("room_info_admins_strip"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👑 Owner & Room Admins (${room.roomAdminUids.size}/$maxAdmins)", style = MaterialTheme.typography.titleSmall, color = com.example.ui.theme.StarYellow)
                            Text("Manage ›", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        }
                        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(62.dp)) {
                                    UserAvatarCircle("👑", room.ownerDpUri, size = 46.dp, borderColor = ChampagneGold)
                                    Text(room.ownerName.ifBlank { "Owner" }, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Surface(color = ChampagneGold, shape = RoundedCornerShape(4.dp)) {
                                        Text("Owner", fontSize = 8.sp, color = Color(0xFF1A1238), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                    }
                                }
                            }
                            items(room.roomAdminUids.take(8)) { adminUid ->
                                val prof = profileByUid[adminUid]
                                val adminName = prof?.displayName ?: room.memberPointsEntries.firstOrNull { it.startsWith("$adminUid:") }?.split(":")?.getOrNull(1) ?: "Admin"
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(62.dp)) {
                                    UserAvatarCircle(prof?.avatarEmoji ?: "🛡️", prof?.customDpUri.orEmpty(), size = 46.dp, borderColor = ElectricCyan)
                                    Text(adminName, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Surface(color = ElectricCyan, shape = RoundedCornerShape(4.dp)) {
                                        Text("Admin", fontSize = 8.sp, color = Color(0xFF0E162B), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                    }
                                }
                            }
                        }

                        // Two big Online & Members Stat Cards
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = Color(0xFF281B59),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPulse.copy(0.55f)),
                                modifier = Modifier.weight(1f).clickable { activeTab = "Members" }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Online", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse)
                                    Text("${room.activeCount.coerceAtLeast(1)}", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Surface(
                                color = Color(0xFF281B59),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(0.55f)),
                                modifier = Modifier.weight(1f).clickable { activeTab = "Members" }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Members", style = MaterialTheme.typography.labelSmall, color = com.example.ui.theme.StarYellow)
                                    Text("${room.memberUids.size.coerceAtLeast(1)}", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        Surface(color = Color(0xFF281B59), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Fans", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5CCF2))
                                    Text("${room.followersCount}", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Region", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5CCF2))
                                    Text(room.region.ifBlank { account.country.ifBlank { "Pakistan" } }, style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Announcement", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5CCF2))
                                    Text(room.announcement.ifBlank { "Welcome!" }, style = MaterialTheme.typography.labelSmall, color = com.example.ui.theme.StarYellow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        if (!isOwner) {
                            Button(
                                onClick = onToggleFollowJoin,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMember) Color(0xFF3A296F) else ChampagneGold,
                                    contentColor = if (isMember) Color.White else Color(0xFF1A1238)
                                ),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(if (isMember) "✓ Joined · Tap to Unfollow" else "+ Follow & Join Room", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { activeTab = "Settings" },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1238)),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("⚙️ Open Room Settings (Title, BG, Mic)", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    } else {
                        // Temporary / Normal Room: clean Owner + Online + Announcement only (NO levels, NO admins, NO members, NO follow/join!)
                        Surface(
                            color = Color(0xFF281B59),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatarCircle("👑", room.ownerDpUri, size = 44.dp, borderColor = ChampagneGold)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(room.ownerName.ifBlank { "Owner" }, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Temporary Room Owner · Auto-closes when owner leaves", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Surface(color = ChampagneGold, shape = RoundedCornerShape(6.dp)) {
                                    Text("Owner", fontSize = 9.sp, color = Color(0xFF1A1238), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Surface(
                            color = Color(0xFF281B59),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPulse.copy(0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Online", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse)
                                Text("${room.activeCount.coerceAtLeast(1)}", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Surface(color = Color(0xFF281B59), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Announcement", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD5CCF2))
                                Text(room.announcement.ifBlank { "Welcome! Sit and enjoy." }, style = MaterialTheme.typography.bodySmall, color = com.example.ui.theme.StarYellow)
                            }
                        }
                        if (isOwner) {
                            Button(
                                onClick = { activeTab = "Settings" },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1238)),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("⚙️ Open Room Settings", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                when (activeTab) {
                    "Members" -> {
                        if (!isOwner) {
                            Button(
                                onClick = onToggleFollowJoin,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMember) VelvetSlate else ChampagneGold,
                                    contentColor = if (isMember) com.example.ui.theme.TextPrimary else androidx.compose.ui.graphics.Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("room_follow_join_button")
                            ) {
                                Text(if (isMember) "✓ Joined · Tap to Unfollow" else "+ Follow & Join Room (Get Member Lv.1)")
                            }
                        }
                        // Owner & Room Admins Showcase Profiles (visible to everyone!)
                        val maxAdmins = ZyroCatalog.adminSlotsForLevel(room.level.toInt())
                        Text("👑 Owner & Room Admins (${1 + room.roomAdminUids.size} / ${1 + maxAdmins})", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                        Surface(
                            color = GoldContainer,
                            shape = MaterialTheme.shapes.medium,
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, ChampagneGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatarCircle("👑", room.ownerDpUri, size = 40.dp, borderColor = ChampagneGold)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(room.ownerName.ifBlank { "Room Owner" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("ID: ${room.ownerZyroId.ifBlank { profileByUid[room.ownerUid]?.zyroId ?: room.ownerUid.take(8) }}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                                    Text("OWNER", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                            }
                        }
                        // Co-Leaders section (Owner-equivalent powers except acting against the Owner)
                        val maxCoLeaders = ZyroCatalog.coLeaderSlotsForLevel(room.level.toInt())
                        Text(
                            if (maxCoLeaders == 0) "Co-Leaders (Locked · Unlocks at Room Lv.5)"
                            else "Co-Leaders (${room.roomCoLeaderUids.size} / $maxCoLeaders)",
                            style = MaterialTheme.typography.titleSmall,
                            color = ChampagneGold
                        )
                        if (maxCoLeaders == 0) {
                            Text("Reach Room Level 5 to unlock 1 Co-Leader slot (Lv.6 unlocks 2, Lv.7 unlocks 3, Lv.8+ unlocks 4).", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCFC6EA))
                        } else if (room.roomCoLeaderUids.isEmpty()) {
                            Text("No Co-Leader assigned yet. Owner can promote any joined member below — Co-Leaders get all Owner room controls except acting against the Owner.", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCFC6EA))
                        } else {
                            room.roomCoLeaderUids.forEach { clUid ->
                                val prof = profileByUid[clUid]
                                val matchName = prof?.displayName ?: clUid.take(10)
                                val zyroTag = prof?.zyroId ?: clUid.take(8)
                                Surface(
                                    color = VelvetSlate,
                                    shape = MaterialTheme.shapes.medium,
                                    border = androidx.compose.foundation.BorderStroke(1.2.dp, ChampagneGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        UserAvatarCircle(prof?.avatarEmoji ?: "⭐", prof?.customDpUri.orEmpty(), size = 36.dp, borderColor = ChampagneGold)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(matchName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text("ID: $zyroTag · Full Owner Controls", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                        }
                                        Surface(color = ChampagneGold.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                                            Text("CO-LEADER", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                        if (isOwner) {
                                            TextButton(onClick = { onToggleRoomCoLeader(clUid, matchName) }) {
                                                Text("Remove", color = RoseQuartz)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        val adminEntries = room.memberPointsEntries.filter { raw ->
                            val uid = raw.split(":").getOrNull(0).orEmpty()
                            uid in room.roomAdminUids
                        }
                        if (room.roomAdminUids.isEmpty()) {
                            Text("No Room Admins assigned yet. Owner or Co-Leader can promote any joined member below!", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCFC6EA))
                        } else {
                            room.roomAdminUids.forEach { adminUid ->
                                val prof = profileByUid[adminUid]
                                val matchName = prof?.displayName ?: adminEntries.firstOrNull { it.startsWith("$adminUid:") }?.split(":")?.getOrNull(1) ?: adminUid.take(10)
                                val zyroTag = prof?.zyroId ?: adminUid.take(8)
                                Surface(
                                    color = VelvetSlate,
                                    shape = MaterialTheme.shapes.medium,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        UserAvatarCircle(prof?.avatarEmoji ?: "🛡️", prof?.customDpUri.orEmpty(), size = 36.dp, borderColor = ElectricCyan)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(matchName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text("ID: $zyroTag · Seat Lock, Mute & Kick", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                        }
                                        Surface(color = ElectricCyan.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                            Text("ADMIN", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                        if (canManageRoom) {
                                            TextButton(onClick = { onToggleRoomAdmin(adminUid, matchName) }) {
                                                Text("Remove", color = RoseQuartz)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Quick All-Seat Control Bar for Owner, Co-Leaders & Room Admins
                        val isRoomAdmin = canManageRoom || account.userId in room.roomAdminUids
                        if (isRoomAdmin) {
                            Text("Stage Controls (Owner, Co-Leader & Admins)", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilterChip(selected = false, onClick = { onBatchSeatControl("MUTE_ALL") }, label = { Text("🔇 Mute All", color = Color(0xFFE5DEFF)) })
                                FilterChip(selected = false, onClick = { onBatchSeatControl("UNMUTE_ALL") }, label = { Text("🎙️ Unmute All", color = Color(0xFFE5DEFF)) })
                                FilterChip(selected = false, onClick = { onBatchSeatControl("LOCK_ALL") }, label = { Text("🔒 Lock All", color = Color(0xFFE5DEFF)) })
                                FilterChip(selected = false, onClick = { onBatchSeatControl("UNLOCK_ALL") }, label = { Text("🔓 Unlock All", color = Color(0xFFE5DEFF)) })
                            }
                        }

                        // ONLY truly joined members (present in room.memberUids)
                        val joinedMemberEntries = room.memberPointsEntries.filter { raw ->
                            val uid = raw.split(":").getOrNull(0).orEmpty()
                            uid in room.memberUids || uid == room.ownerUid
                        }
                        Text("Joined Members Only (${room.memberUids.size.coerceAtLeast(1)})", style = MaterialTheme.typography.titleSmall, color = Color.White)
                        if (joinedMemberEntries.isEmpty() && room.memberUids.isEmpty()) {
                            Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    UserAvatarCircle("👑", room.ownerDpUri, size = 34.dp, borderColor = ChampagneGold)
                                    Text("${room.ownerName.ifBlank { "Owner" }} · Owner · Member Lv.1", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        } else {
                            val memberUidsToShow = (listOf(room.ownerUid) + room.memberUids).distinct()
                            val pointsByUid = joinedMemberEntries.associate { raw ->
                                val parts = raw.split(":")
                                parts.getOrNull(0).orEmpty() to (parts.getOrNull(1).orEmpty() to (parts.getOrNull(2)?.toLongOrNull() ?: 0L))
                            }
                            memberUidsToShow.take(24).forEach { mUid ->
                                val prof = profileByUid[mUid]
                                val fallback = pointsByUid[mUid]
                                val mName = prof?.displayName ?: fallback?.first?.ifBlank { null } ?: if (mUid == room.ownerUid) room.ownerName.ifBlank { "Owner" } else "Member"
                                val mPts = fallback?.second ?: 0L
                                val mLvl = ZyroCatalog.memberLevelForPoints(mPts)
                                val mIsCoLeader = mUid in room.roomCoLeaderUids
                                val mIsAdmin = mUid in room.roomAdminUids
                                val mZyro = prof?.zyroId ?: if (mUid == room.ownerUid) room.ownerZyroId.ifBlank { mUid.take(8) } else mUid.take(8)
                                Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            UserAvatarCircle(
                                                avatarEmoji = prof?.avatarEmoji ?: if (mUid == room.ownerUid) "👑" else if (mIsCoLeader) "⭐" else "🙂",
                                                customDpUri = prof?.customDpUri ?: if (mUid == room.ownerUid) room.ownerDpUri else "",
                                                size = 36.dp,
                                                borderColor = if (mUid == room.ownerUid || mIsCoLeader) ChampagneGold else if (mIsAdmin) ElectricCyan else SubtleBorder
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "${if (mUid == room.ownerUid) "👑 " else if (mIsCoLeader) "⭐ " else if (mIsAdmin) "🛡️ " else ""}$mName",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    buildString {
                                                        append("ID: $mZyro · Lv.$mLvl · $mPts pts")
                                                        if (mUid == room.ownerUid) append(" · OWNER")
                                                        else if (mIsCoLeader) append(" · CO-LEADER")
                                                        else if (mIsAdmin) append(" · ADMIN")
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (mIsCoLeader) ChampagneGold else ElectricCyan
                                                )
                                            }
                                        }
                                        if (mUid != room.ownerUid && (isOwner || (isRoomAdmin && !mIsCoLeader))) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                if (isOwner) {
                                                    TextButton(onClick = { onToggleRoomCoLeader(mUid, mName) }) {
                                                        Text(if (mIsCoLeader) "Remove Co-Leader" else "Make Co-Leader", color = ChampagneGold)
                                                    }
                                                }
                                                if (canManageRoom && !mIsCoLeader) {
                                                    TextButton(onClick = { onToggleRoomAdmin(mUid, mName) }) {
                                                        Text(if (mIsAdmin) "Demote Admin" else "Make Admin", color = ElectricCyan)
                                                    }
                                                }
                                                if (isRoomAdmin && (isOwner || !mIsCoLeader)) {
                                                    TextButton(onClick = { onKickMemberRequest(mUid, mName) }) {
                                                        Text("Kick", color = RoseQuartz)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (isRoomAdmin) {
                            OutlinedTextField(
                                value = manualKickInput,
                                onValueChange = { manualKickInput = it },
                                label = { Text("Quick Kick / Block by ZYRO ID", color = Color(0xFFD5CCF2)) },
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = ChampagneGold,
                                    unfocusedBorderColor = Color(0xFF6B5B9A),
                                    cursorColor = ChampagneGold
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (manualKickInput.isNotBlank()) {
                                        onKickMemberRequest(manualKickInput.trim().uppercase(), manualKickInput.trim().uppercase())
                                        manualKickInput = ""
                                    }
                                },
                                enabled = manualKickInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = androidx.compose.ui.graphics.Color.White),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Kick / Block User") }
                        }
                    }

                    "Settings" -> {
                        if (canManageRoom) {
                            val darkFieldColors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = ChampagneGold,
                                unfocusedBorderColor = Color(0xFF6B5B9A),
                                cursorColor = ChampagneGold
                            )
                            OutlinedTextField(value = title, onValueChange = { if (it.length <= 60) title = it }, label = { Text("Room Name", color = Color(0xFFD5CCF2)) }, colors = darkFieldColors, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = announcement, onValueChange = { if (it.length <= 240) announcement = it }, label = { Text("Announcement", color = Color(0xFFD5CCF2)) }, colors = darkFieldColors, maxLines = 2, modifier = Modifier.fillMaxWidth())

                            Text("Room DP Photo or Icon", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatarCircle(avatarEmoji = roomDpEmoji, customDpUri = roomDpUri, size = 56.dp, borderColor = ChampagneGold)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            roomDpPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("room_dp_upload_button")
                                    ) {
                                        Text(if (roomDpUri.isBlank()) "Upload Room DP Photo" else "Change Room DP Photo", color = ChampagneGold, fontWeight = FontWeight.Bold)
                                    }
                                    if (roomDpUri.isNotBlank()) {
                                        TextButton(onClick = { roomDpUri = "" }) {
                                            Text("Reset to Icon", color = Color(0xFFD5CCF2))
                                        }
                                    }
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ZyroCatalog.roomDpChoices.forEach { em ->
                                    val chosen = roomDpEmoji == em && roomDpUri.isBlank()
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (chosen) GoldContainer else VelvetSlate)
                                            .border(if (chosen) 2.dp else 1.dp, if (chosen) ChampagneGold else SubtleBorder, RoundedCornerShape(12.dp))
                                            .clickable {
                                                roomDpEmoji = em
                                                roomDpUri = ""
                                            },
                                        contentAlignment = Alignment.Center
                                    ) { Text(em, fontSize = 22.sp) }
                                }
                            }

                            val isThisRoomOwner = room.ownerUid == account.userId
                            val nowMsBg = System.currentTimeMillis()
                            val localExpiryMap = remember(account.userId) {
                                com.example.data.ZyroMediaPrefs.getShopExpiryMap(context, account.userId)
                            }
                            Text(
                                "Select Background",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            val ownedLevelBgs = ZyroCatalog.roomBgStyles.filter { (key, _) ->
                                !room.permanent || room.level.toInt() >= ZyroCatalog.requiredLevelForBg(key)
                            }
                            val lockedLevelBgs = ZyroCatalog.roomBgStyles.filter { (key, _) ->
                                room.permanent && room.level.toInt() < ZyroCatalog.requiredLevelForBg(key)
                            }
                            val ownedTimedBgs = ZyroCatalog.timedShopBgMap.entries.filter { (shopId, _) ->
                                val expMs = localExpiryMap[shopId] ?: 0L
                                isThisRoomOwner && ((expMs > nowMsBg) || (shopId in account.ownedItemIds && (expMs == 0L || expMs > nowMsBg)))
                            }
                            val lockedTimedBgs = ZyroCatalog.timedShopBgMap.entries.filterNot { (shopId, _) ->
                                val expMs = localExpiryMap[shopId] ?: 0L
                                isThisRoomOwner && ((expMs > nowMsBg) || (shopId in account.ownedItemIds && (expMs == 0L || expMs > nowMsBg)))
                            }
                            Text("Owned / Unlocked", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse, fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ownedLevelBgs.forEach { (key, label) ->
                                    val selected = bgStyle == key
                                    Surface(
                                        color = if (selected) ChampagneGold.copy(0.24f) else Color(0xFF281B59),
                                        shape = RoundedCornerShape(10.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            if (selected) 2.dp else 1.dp,
                                            if (selected) ChampagneGold else EmeraldPulse.copy(0.45f)
                                        ),
                                        modifier = Modifier.clickable { bgStyle = key }.testTag("bg_owned_$key")
                                    ) {
                                        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                            Text(label.substringBefore(" ("), fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            Text(
                                                if (room.permanent) "Room Level Reward · Lv.${ZyroCatalog.requiredLevelForBg(key)}" else "Default",
                                                fontSize = 9.sp,
                                                color = EmeraldPulse
                                            )
                                        }
                                    }
                                }
                                ownedTimedBgs.forEach { (shopId, bgKey) ->
                                    val bgLabel = ZyroCatalog.timedShopBgLabels[bgKey] ?: bgKey
                                    val selected = bgStyle == bgKey
                                    Surface(
                                        color = if (selected) ChampagneGold.copy(0.24f) else Color(0xFF281B59),
                                        shape = RoundedCornerShape(10.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            if (selected) 2.dp else 1.dp,
                                            ChampagneGold
                                        ),
                                        modifier = Modifier.clickable { bgStyle = bgKey }.testTag("bg_owned_timed_$shopId")
                                    ) {
                                        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                            Text("✨ $bgLabel", fontSize = 11.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                            Text("Shop / Event · Owner", fontSize = 9.sp, color = Color(0xFFE5DEFF))
                                        }
                                    }
                                }
                            }
                            if (lockedLevelBgs.isNotEmpty() || lockedTimedBgs.isNotEmpty()) {
                                Text("Locked (Unlock Requirements)", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.65f), fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    lockedLevelBgs.forEach { (key, label) ->
                                        val reqLvl = ZyroCatalog.requiredLevelForBg(key)
                                        Surface(
                                            color = Color(0xFF1A1233),
                                            shape = RoundedCornerShape(10.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(0.14f))
                                        ) {
                                            Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                                Text("🔒 ${label.substringBefore(" (")}", fontSize = 10.sp, color = Color.White.copy(0.6f))
                                                Text("Requires Room Lv.$reqLvl", fontSize = 9.sp, color = Color.White.copy(0.45f))
                                            }
                                        }
                                    }
                                    lockedTimedBgs.forEach { (_, bgKey) ->
                                        val bgLabel = ZyroCatalog.timedShopBgLabels[bgKey] ?: bgKey
                                        Surface(
                                            color = Color(0xFF1A1233),
                                            shape = RoundedCornerShape(10.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(0.14f))
                                        ) {
                                            Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                                Text("🔒 $bgLabel", fontSize = 10.sp, color = Color.White.copy(0.6f))
                                                Text(if (isThisRoomOwner) "Shop / Event Item" else "Room Owner Only", fontSize = 9.sp, color = Color.White.copy(0.45f))
                                            }
                                        }
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Owner Partner Seat (Default OFF)", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Switch(
                                    checked = partnerSeat,
                                    onCheckedChange = { partnerSeat = it },
                                    modifier = Modifier.testTag("room_partner_seat_switch")
                                )
                            }
                            val isNormalMode = room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)
                            if (room.permanent && isNormalMode) {
                                val unlockedGuestCount = ZyroCatalog.extraGuestSeatsForLevel(room.level.toInt())
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            if (unlockedGuestCount > 0) "Guest Seats ($unlockedGuestCount seats · Lv.${room.level})"
                                            else "Guest Seats (Unlocks at Lv.6)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (unlockedGuestCount > 0) ChampagneGold else Color.White.copy(alpha = 0.65f)
                                        )
                                        Text(
                                            when {
                                                unlockedGuestCount >= 6 -> "ON shows 6 small guest seats underneath (Lv.8+)"
                                                unlockedGuestCount == 4 -> "ON shows 4 small guest seats underneath (Lv.7)"
                                                unlockedGuestCount == 2 -> "ON shows 2 small guest seats underneath (Lv.6)"
                                                else -> "Lv.6: 2 seats · Lv.7: 4 seats · Lv.8+: 6 seats"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFD5CCF2)
                                        )
                                    }
                                    Switch(
                                        checked = guestSeats,
                                        onCheckedChange = { guestSeats = it },
                                        modifier = Modifier.testTag("room_guest_seats_switch")
                                    )
                                }
                            } else if (room.category.equals("ACTION", ignoreCase = true) || room.category.equals("VIDEO", ignoreCase = true)) {
                                Text(
                                    "All built-in ${room.category.lowercase().replaceFirstChar { it.uppercase() }} Room seats are always open for everyone at any level (no guest seats).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan.copy(alpha = 0.85f)
                                )
                            }
                            if (room.permanent) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text("High Quality Audio Mode", style = MaterialTheme.typography.bodyMedium, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                        Text(
                                            if (hqAudio) "ON: Media volume · Crystal-clear sweet voice"
                                            else "OFF: Call mic mode · Adjusts call volume",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFD5CCF2)
                                        )
                                    }
                                    Switch(
                                        checked = hqAudio,
                                        onCheckedChange = { hqAudio = it },
                                        modifier = Modifier.testTag("room_hq_audio_switch")
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Ban Text Chat", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Switch(checked = chatRestrict, onCheckedChange = { chatRestrict = it })
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Ban Red Packets", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Switch(checked = noRedPackets, onCheckedChange = { noRedPackets = it })
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Ban Photo Chatting", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Switch(checked = banPhotoChat, onCheckedChange = { banPhotoChat = it })
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Manage Event (Admins can post)", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Switch(checked = manageEventEnabled, onCheckedChange = { manageEventEnabled = it })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Password", style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Switch(
                                    checked = passwordOn,
                                    onCheckedChange = { wantOn ->
                                        if (wantOn) {
                                            showPinSetupDialog = true
                                        } else {
                                            passwordOn = false
                                            passwordPin = ""
                                            onSetRoomPassword(false, "")
                                        }
                                    },
                                    modifier = Modifier.testTag("room_password_switch")
                                )
                            }
                            if (passwordOn && passwordPin.length == 4) {
                                Surface(
                                    color = Color(0xFF281B59),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showPinSetupDialog = true }
                                        .testTag("room_password_pin_row")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Password", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                        Text("$passwordPin ›", style = MaterialTheme.typography.labelLarge, color = com.example.ui.theme.StarYellow, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                            Surface(color = Color(0xFF281B59), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    val infoRows = if (room.permanent) {
                                        val maxAdminsRow = ZyroCatalog.adminSlotsForLevel(room.level.toInt())
                                        val maxClRow = ZyroCatalog.coLeaderSlotsForLevel(room.level.toInt())
                                        listOf(
                                            Triple("Membership Fees", "Free") { },
                                            Triple("Admin", "${room.roomAdminUids.size}/$maxAdminsRow ›") { showAdminsManageDialog = true },
                                            Triple("Co-Leaders", if (maxClRow == 0) "Lv.5 Lock ›" else "${room.roomCoLeaderUids.size}/$maxClRow ›") { showCoLeadersManageDialog = true },
                                            Triple("Blocklist", "${room.blockedUids.size} ›") { activeTab = "Records" },
                                            Triple("Operation Record", "${auditLogs.size} ›") { activeTab = "Records" },
                                            Triple("Associated Groups", "Member Group ›") {
                                                onDismiss()
                                                onOpenMemberGroup()
                                            },
                                            Triple("Room ID", room.id.takeLast(6).uppercase()) { }
                                        )
                                    } else {
                                        listOf(
                                            Triple("Room Type", "Temporary (Auto-closes)") { },
                                            Triple("Room ID", room.id.takeLast(6).uppercase()) { }
                                        )
                                    }
                                    infoRows.forEach { (label, value, action) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { action() }
                                                .padding(vertical = 7.dp, horizontal = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                                            Text(value, style = MaterialTheme.typography.labelSmall, color = com.example.ui.theme.StarYellow, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            Text("Only the Room Owner or Co-Leader can change room settings, DP, announcement, and backgrounds.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5CCF2))
                        }
                    }

                    "Records" -> {
                        Text("Room Block List (${room.blockedUids.size})", style = MaterialTheme.typography.titleSmall, color = RoseQuartz)
                        if (room.blockedUids.isEmpty()) {
                            Text("No permanently blocked users.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCFC6EA))
                        } else {
                            room.blockedUids.forEach { blockedId ->
                                Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Blocked: $blockedId", style = MaterialTheme.typography.bodySmall)
                                        if (canManageRoom) {
                                            TextButton(onClick = { onUnblockMember(blockedId) }) { Text("Unblock") }
                                        }
                                    }
                                }
                            }
                        }

                        Text("Operation Audit Record (Kicks, Mutes, Left/Up)", style = MaterialTheme.typography.titleSmall, color = Color.White)
                        if (auditLogs.isEmpty()) {
                            Text("No moderation or settings changes logged yet.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCFC6EA))
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 150.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(auditLogs.take(15), key = { it.id }) { log ->
                                    Text("• ${log.action}: ${log.detail}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE5DEFF))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (canManageRoom && activeTab == "Settings") {
                Button(
                    onClick = {
                        val isNormalSave = room.category.isBlank() || room.category.equals("VOICE", ignoreCase = true)
                        onSave(title, announcement, partnerSeat, if (room.permanent && isNormalSave) guestSeats else false, hqAudio, chatRestrict, noRedPackets, bgStyle, roomDpEmoji, roomDpUri)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1238))
                ) { Text("Save Settings", fontWeight = FontWeight.Bold) }
            } else {
                TextButton(onClick = onDismiss) { Text("Close", color = com.example.ui.theme.StarYellow) }
            }
        },
        dismissButton = {
            if (canManageRoom && activeTab == "Settings") TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFFD5CCF2)) }
        }
    )

    if (showPinSetupDialog) {
        RoomPinPadDialog(
            title = "Set New Password",
            subtitle = "Enter Password (4 digits)",
            onConfirmPin = { pin ->
                passwordOn = true
                passwordPin = pin
                showPinSetupDialog = false
                onSetRoomPassword(true, pin)
            },
            onDismiss = { showPinSetupDialog = false }
        )
    }

    if (showAdminsManageDialog) {
        val maxAdmins = ZyroCatalog.adminSlotsForLevel(room.level.toInt())
        val eligibleMembers = room.memberUids.filter {
            it != room.ownerUid && it !in room.roomAdminUids && it !in room.roomCoLeaderUids
        }.distinct()
        AlertDialog(
            onDismissRequest = { showAdminsManageDialog = false },
            containerColor = Color(0xFF1D133D),
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Room Admins (${room.roomAdminUids.size}/$maxAdmins)", color = Color.White, fontWeight = FontWeight.Black)
                    Text("Select any joined room member to Add or Remove Admin.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())
                ) {
                    Text("Current Admins", style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
                    if (room.roomAdminUids.isEmpty()) {
                        Text("No admins yet.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5CCF2))
                    } else {
                        room.roomAdminUids.forEach { aUid ->
                            val prof = profileByUid[aUid]
                            val aName = prof?.displayName ?: aUid.take(10)
                            Surface(color = Color(0xFF2B1E5C), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    UserAvatarCircle(prof?.avatarEmoji ?: "A", prof?.customDpUri.orEmpty(), size = 36.dp, borderColor = ElectricCyan)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(aName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Admin · Mute, Seat & Kick", color = ElectricCyan, fontSize = 10.sp)
                                    }
                                    if (canManageRoom) {
                                        TextButton(
                                            onClick = { onToggleRoomAdmin(aUid, aName) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Remove", color = RoseQuartz, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (canManageRoom) {
                        Spacer(Modifier.height(4.dp))
                        Text("Add Admin From Room Members", style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
                        if (room.roomAdminUids.size >= maxAdmins) {
                            Text("All $maxAdmins Admin slots are full at Room Lv.${room.level}.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFCA5A5))
                        } else if (eligibleMembers.isEmpty()) {
                            Text("No more joined room members available to promote.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5CCF2))
                        } else {
                            eligibleMembers.forEach { mUid ->
                                val prof = profileByUid[mUid]
                                val mName = prof?.displayName ?: room.memberPointsEntries
                                    .firstOrNull { it.startsWith("$mUid:") }?.split(":")?.getOrNull(1) ?: "Member ${mUid.take(6)}"
                                Surface(color = Color(0xFF24184E), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        UserAvatarCircle(prof?.avatarEmoji ?: "M", prof?.customDpUri.orEmpty(), size = 34.dp, borderColor = SubtleBorder)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(mName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("ID: ${prof?.zyroId ?: mUid.take(8)}", color = TextSecondary, fontSize = 10.sp)
                                        }
                                        Button(
                                            onClick = { onToggleRoomAdmin(mUid, mName) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1238)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            modifier = Modifier.height(40.dp).testTag("room_admin_add_$mUid")
                                        ) { Text("Add", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp) }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAdminsManageDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Done", color = ChampagneGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showCoLeadersManageDialog) {
        val roomLvl = room.level.toInt()
        val maxCoLeaders = ZyroCatalog.coLeaderSlotsForLevel(roomLvl)
        val eligibleForCl = room.memberUids.filter {
            it != room.ownerUid && it !in room.roomCoLeaderUids
        }.distinct()
        AlertDialog(
            onDismissRequest = { showCoLeadersManageDialog = false },
            containerColor = Color(0xFF1D133D),
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (maxCoLeaders == 0) "Co-Leaders (Locked)"
                        else "Co-Leaders (${room.roomCoLeaderUids.size}/$maxCoLeaders)",
                        color = ChampagneGold,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "Room Lv.<5: 0 · Lv.5: 1 · Lv.6: 2 · Lv.7: 3 · Lv.8+: 4",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())
                ) {
                    if (maxCoLeaders == 0) {
                        Surface(
                            color = Color(0xFF2B1E5C),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Unlocks at Room Level 5! Your room is currently Level $roomLvl.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Text("Current Co-Leaders", style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
                    if (room.roomCoLeaderUids.isEmpty()) {
                        Text("No Co-Leaders assigned yet.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5CCF2))
                    } else {
                        room.roomCoLeaderUids.forEach { clUid ->
                            val prof = profileByUid[clUid]
                            val clName = prof?.displayName ?: clUid.take(10)
                            Surface(color = Color(0xFF2B1E5C), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    UserAvatarCircle(prof?.avatarEmoji ?: "C", prof?.customDpUri.orEmpty(), size = 36.dp, borderColor = ChampagneGold)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(clName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Co-Leader · Full Owner Controls", color = ChampagneGold, fontSize = 10.sp)
                                    }
                                    if (isOwner) {
                                        TextButton(
                                            onClick = { onToggleRoomCoLeader(clUid, clName) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Remove", color = RoseQuartz, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isOwner && maxCoLeaders > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text("Add Co-Leader From Room Members", style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        if (room.roomCoLeaderUids.size >= maxCoLeaders) {
                            Text("All $maxCoLeaders Co-Leader slots are full at Room Lv.$roomLvl.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFCA5A5))
                        } else if (eligibleForCl.isEmpty()) {
                            Text("No joined room members available to promote.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5CCF2))
                        } else {
                            eligibleForCl.forEach { mUid ->
                                val prof = profileByUid[mUid]
                                val mName = prof?.displayName ?: room.memberPointsEntries
                                    .firstOrNull { it.startsWith("$mUid:") }?.split(":")?.getOrNull(1) ?: "Member ${mUid.take(6)}"
                                Surface(color = Color(0xFF24184E), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        UserAvatarCircle(prof?.avatarEmoji ?: "M", prof?.customDpUri.orEmpty(), size = 34.dp, borderColor = SubtleBorder)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(mName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                if (mUid in room.roomAdminUids) "Current Admin · Upgrade to Co-Leader"
                                                else "ID: ${prof?.zyroId ?: mUid.take(8)}",
                                                color = if (mUid in room.roomAdminUids) ElectricCyan else TextSecondary,
                                                fontSize = 10.sp
                                            )
                                        }
                                        Button(
                                            onClick = { onToggleRoomCoLeader(mUid, mName) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1238)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            modifier = Modifier.height(40.dp).testTag("room_coleader_add_$mUid")
                                        ) { Text("Add", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp) }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCoLeadersManageDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Done", color = ChampagneGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RedPacketDialog(
    account: UserAccount,
    room: RoomDoc,
    onDismiss: () -> Unit,
    onLaunch: (amount: Long, count: Int, timerSeconds: Int) -> Unit,
    onUseBackpack: (itemId: String, timerSeconds: Int) -> Unit = { _, _ -> }
) {
    val ownedRedPackets = remember(account.backpackEntries) {
        ZyroCatalog.parseBackpack(account.backpackEntries)
            .entries
            .mapNotNull { (id, qty) ->
                val def = ZyroCatalog.backpackCatalog[id]
                if (def != null && def.kind == "RED_PACKET" && qty > 0) Triple(id, def, qty) else null
            }
            .sortedBy { it.second.valueLong }
    }
    var activeTab by remember(ownedRedPackets.isNotEmpty()) {
        mutableStateOf(if (ownedRedPackets.isNotEmpty()) "BAG" else "GOLD")
    }
    var selectedBagItemId by remember(ownedRedPackets) {
        mutableStateOf(ownedRedPackets.firstOrNull()?.first)
    }
    var selectedAmount by remember { mutableStateOf(ZyroCatalog.redPacketNormalDenominations.first()) }
    var selectedTimerSec by remember { mutableIntStateOf(60) }

    val activeBagEntry = ownedRedPackets.firstOrNull { it.first == selectedBagItemId }
    val activeAmount = if (activeTab == "BAG" && activeBagEntry != null) {
        activeBagEntry.second.valueLong
    } else {
        selectedAmount
    }
    val isGlobalTier = ZyroCatalog.isGlobalRedPacket(activeAmount)
    val formatTimerLabel: (Int) -> String = { sec ->
        if (sec < 60) "${sec}s" else "${sec / 60} min"
    }
    val formatGoldShort: (Long) -> String = { amt ->
        when {
            amt >= 1_000L && amt % 1_000L == 0L -> "${amt / 1_000L}K"
            else -> "%,d".format(amt)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🧧", fontSize = 22.sp)
                Text("Red Packets", color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "BAG" to "My Backpack (${ownedRedPackets.sumOf { it.third }})",
                        "GOLD" to "Send with Gold"
                    ).forEach { (key, label) ->
                        val selected = activeTab == key
                        Surface(
                            color = if (selected) ChampagneGold else VelvetSlate,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (selected) ChampagneGold else SubtleBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { activeTab = key }
                                .testTag("red_packet_tab_${key.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    label,
                                    color = if (selected) ObsidianVoid else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (activeTab == "BAG") {
                    if (ownedRedPackets.isEmpty()) {
                        Surface(
                            color = VelvetSlate,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    "No Red Packets in Backpack",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Red Packets bought from the website or earned from Rings appear here automatically. Tap \"Send with Gold\" to launch right now.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        ownedRedPackets.forEach { (itemId, def, qty) ->
                            val selected = selectedBagItemId == itemId
                            val itemGlobal = ZyroCatalog.isGlobalRedPacket(def.valueLong)
                            Surface(
                                color = if (selected) Color(0xFF451A1A) else VelvetSlate,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) ChampagneGold else SubtleBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedBagItemId = itemId }
                                    .testTag("rp_bag_item_$itemId")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("🧧", fontSize = 26.sp)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "${def.name} ×$qty",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            if (itemGlobal) "Global Banner + Timer · Random loot pool"
                                            else "Instant rain · No timer · No global alert",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (itemGlobal) ChampagneGold else EmeraldPulse
                                        )
                                    }
                                    Surface(
                                        color = if (itemGlobal) Color(0xFFB91C1C) else EmeraldPulse.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            if (itemGlobal) "GLOBAL" else "INSTANT",
                                            color = if (itemGlobal) Color.White else EmeraldPulse,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        "Normal (Instant Rain · Room Only)",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPulse,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ZyroCatalog.redPacketNormalDenominations.forEach { amt ->
                            FilterChip(
                                selected = selectedAmount == amt,
                                onClick = { selectedAmount = amt },
                                label = { Text("${formatGoldShort(amt)} G") },
                                modifier = Modifier.testTag("rp_amt_$amt")
                            )
                        }
                    }
                    Text(
                        "Global (Timer + All-Game Top Banner)",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ZyroCatalog.redPacketGlobalDenominations.forEach { amt ->
                            FilterChip(
                                selected = selectedAmount == amt,
                                onClick = { selectedAmount = amt },
                                label = { Text("${formatGoldShort(amt)} G 🌐") },
                                modifier = Modifier.testTag("rp_amt_$amt")
                            )
                        }
                    }
                    Text(
                        "Wallet: %,d Gold".format(account.goldCoins),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (account.goldCoins >= selectedAmount) EmeraldPulse else RoseQuartz,
                        fontWeight = FontWeight.Bold
                    )
                    if (account.goldCoins < selectedAmount) {
                        Text(
                            "Insufficient Gold — need %,d more G to launch this Red Packet.".format(selectedAmount - account.goldCoins),
                            style = MaterialTheme.typography.labelSmall,
                            color = RoseQuartz,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Timer picker ONLY for 10K / 50K / 100K (or >= 10K backpack) Red Packets!
                if (isGlobalTier && (activeTab == "GOLD" || activeBagEntry != null)) {
                    Surface(
                        color = Color(0xFF3A1212),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "⏱ Countdown Timer before Rain",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ZyroCatalog.redPacketTimerOptionsSec.forEach { sec ->
                                    FilterChip(
                                        selected = selectedTimerSec == sec,
                                        onClick = { selectedTimerSec = sec },
                                        label = { Text(formatTimerLabel(sec)) },
                                        modifier = Modifier.testTag("rp_timer_$sec")
                                    )
                                }
                            }
                            Text(
                                "Sends a top notification across the entire game with Room Name, ID & Enter button!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                } else if (activeTab == "GOLD" || activeBagEntry != null) {
                    Surface(
                        color = VelvetSlate,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Instant rain right inside this room! No timer, no global notification. Random coins from the pool (1 collector takes all).",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldPulse,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (room.redPacketsDisabled) {
                    Text(
                        "Red Packets are disabled by the Room Owner.",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseQuartz
                    )
                }
            }
        },
        confirmButton = {
            if (activeTab == "BAG") {
                Button(
                    onClick = {
                        val itemId = activeBagEntry?.first ?: return@Button
                        val tSec = if (isGlobalTier) selectedTimerSec else 0
                        onUseBackpack(itemId, tSec)
                        onDismiss()
                    },
                    enabled = !room.redPacketsDisabled && activeBagEntry != null,
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                    modifier = Modifier.testTag("launch_bag_red_packet_button")
                ) {
                    Text(
                        if (isGlobalTier) "Launch (${formatTimerLabel(selectedTimerSec)})"
                        else "Use Now"
                    )
                }
            } else {
                Button(
                    onClick = {
                        val shares = ZyroCatalog.activeMemberUids(room).size.coerceAtLeast(if (isGlobalTier) 6 else 1)
                        val tSec = if (isGlobalTier) selectedTimerSec else 0
                        onLaunch(selectedAmount, shares, tSec)
                        onDismiss()
                    },
                    enabled = !room.redPacketsDisabled && account.goldCoins >= selectedAmount,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                    modifier = Modifier.testTag("launch_red_packet_button")
                ) {
                    Text(
                        if (isGlobalTier) "Launch ${formatGoldShort(selectedAmount)} G (${formatTimerLabel(selectedTimerSec)})"
                        else "Drop ${formatGoldShort(selectedAmount)} G Now"
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

/**
 * WePlay / Xena / Sugo Seat Action Sheet shown when tapping ANY non-owner seat.
 * - Owner: CANNOT change their own seat, CAN Lock/Unlock, Mute/Unmute, Stand Up / Clear, Kick/Block occupants!
 * - Room Admin: CAN Sit Here / Stand Up themselves, AND Lock/Unlock, Mute/Unmute, Kick/Block occupants!
 * - Guest: CAN Sit on empty unlocked seat or Stand Up from their own seat.
 */
@Composable
fun SeatControlActionDialog(
    account: UserAccount,
    room: RoomDoc,
    seatIndex: Int,
    occupant: com.example.data.SeatOccupant?,
    isOwner: Boolean,
    isRoomAdmin: Boolean,
    onDismiss: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleMute: () -> Unit,
    onSitHere: () -> Unit,
    onStandUp: () -> Unit,
    onViewOccupantProfile: (com.example.data.SeatOccupant) -> Unit = {},
    onSendGiftToOccupant: (String) -> Unit,
    onKickOccupant: (uid: String, name: String) -> Unit
) {
    val isLocked = seatIndex.toLong() in room.lockedSeatIndices
    val isMuted = seatIndex.toLong() in room.mutedSeatIndices
    val isMeOnSeat = occupant?.uid == account.userId
    val canModerate = isOwner || isRoomAdmin

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (occupant != null) {
                    UserAvatarCircle(
                        avatarEmoji = occupant.avatarEmoji,
                        customDpUri = occupant.customDpUri,
                        size = 44.dp,
                        borderColor = if (occupant.isVip) androidx.compose.ui.graphics.Color(0xFFE11D48) else ChampagneGold
                    )
                } else {
                    Text(if (isLocked) "🔒" else "💺", fontSize = 24.sp)
                }
                Column {
                    Text(
                        if (occupant != null) "${occupant.name} (Seat #$seatIndex)" else "Seat #$seatIndex Controls",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (occupant?.isVip == true) androidx.compose.ui.graphics.Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        buildString {
                            append(if (isLocked) "🔒 Locked" else "🔓 Open")
                            append(" · ")
                            append(if (isMuted) "🔇 Muted" else "🎙️ Mic Live")
                            if (isOwner) append(" · Owner Throne Fixed")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (occupant != null) {
                    Surface(
                        color = GoldContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth().clickable {
                            onDismiss()
                            onViewOccupantProfile(occupant)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StarBadgePill(occupant.charmPoints, showCharmPoints = true)
                                Text("Seat #$seatIndex · Tap to view Profile", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Text("Profile →", style = MaterialTheme.typography.labelMedium, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { onDismiss(); onSendGiftToOccupant(occupant.name) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = androidx.compose.ui.graphics.Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("🎁 Send VIP Gift to ${occupant.name}") }
                }

                // Sitting / Leaving Rules: Owner CANNOT leave Seat 0 or sit on guest seats!
                if (isOwner && occupant == null) {
                    Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "👑 Room Owner stays on the main throne seat and cannot move to guest seats.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (occupant == null && !isOwner) {
                    Button(
                        onClick = { onSitHere(); onDismiss() },
                        enabled = !isLocked || isRoomAdmin,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = androidx.compose.ui.graphics.Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("seat_sit_here_button")
                    ) { Text(if (isLocked && !isRoomAdmin) "🔒 Seat Locked" else "💺 Sit on Seat #$seatIndex") }
                } else if (isMeOnSeat) {
                    Button(
                        onClick = { onStandUp(); onDismiss() },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = androidx.compose.ui.graphics.Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("🚶 Stand Up / Leave Seat") }
                }

                // Owner & Room Admin full moderation options
                if (canModerate) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onToggleLock(); onDismiss() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLocked) EmeraldPulse else VelvetSlate,
                                contentColor = if (isLocked) androidx.compose.ui.graphics.Color.White else com.example.ui.theme.TextPrimary
                            ),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("seat_lock_button")
                        ) { Text(if (isLocked) "🔓 Unlock" else "🔒 Lock", maxLines = 1) }

                        Button(
                            onClick = { onToggleMute(); onDismiss() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMuted) ElectricCyan else VelvetSlate,
                                contentColor = if (isMuted) androidx.compose.ui.graphics.Color.White else com.example.ui.theme.TextPrimary
                            ),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("seat_mute_button")
                        ) { Text(if (isMuted) "🎙️ Unmute" else "🔇 Mute", maxLines = 1) }
                    }

                    if (occupant != null && !isMeOnSeat && occupant.uid != room.ownerUid) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onStandUp(); onDismiss() },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = androidx.compose.ui.graphics.Color.White),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("seat_stand_up_button")
                            ) { Text("⬇️ Stand Up", maxLines = 1) }

                            Button(
                                onClick = { onDismiss(); onKickOccupant(occupant.uid, occupant.name) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = androidx.compose.ui.graphics.Color.White),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("seat_kick_button")
                            ) { Text("🚫 Kick / Block", maxLines = 1) }
                        }
                    } else if (occupant == null) {
                        Text(
                            "Tip: Lock seats for VIP guests or mute mics anytime. All actions are saved in Room Records.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

/**
 * Room Contribution Bottom Sheet / Dialog matching WePlay Screenshot 1:
 * Tabs: Online | Members | Contribution (Daily / Weekly / Total pills, #1-#3 crowns, DPs, RED VIP names, pinned My Rank).
 */
@Composable
fun RoomContributionDialog(
    account: UserAccount,
    room: RoomDoc,
    onDismiss: () -> Unit,
    onTapUser: (uid: String, name: String, avatar: String, dpUri: String, charm: Long, isVip: Boolean) -> Unit
) {
    val contributions = remember(room.roomContributions) {
        ZyroCatalog.parseRoomContributions(room.roomContributions)
    }
    val occupants = remember(room.seatOccupantEntries) {
        ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries).values.sortedBy { it.seatIndex }
    }
    var activeTab by remember { mutableIntStateOf(2) } // Default to Contribution tab
    var period by remember { mutableStateOf("Total") }
    var searchQuery by remember { mutableStateOf("") }

    val q = searchQuery.trim().lowercase()
    val filteredOccupants = remember(occupants, q) {
        if (q.isBlank()) occupants else occupants.filter { it.name.lowercase().contains(q) || it.uid.lowercase().contains(q) }
    }
    val filteredMembers = remember(room.memberPointsEntries, q) {
        if (q.isBlank()) room.memberPointsEntries else room.memberPointsEntries.filter { it.lowercase().contains(q) }
    }

    val now = System.currentTimeMillis()
    val filtered = remember(contributions, period, now, q) {
        val byPeriod = when (period) {
            "Daily" -> contributions.filter { (now - it.lastUpdatedMs) <= 24L * 60L * 60L * 1000L }
            "Weekly" -> contributions.filter { (now - it.lastUpdatedMs) <= 7L * 24L * 60L * 60L * 1000L }
            else -> contributions
        }.sortedByDescending { it.totalGold }
        if (q.isBlank()) byPeriod else byPeriod.filter { it.name.lowercase().contains(q) || it.uid.lowercase().contains(q) }
    }
    val myRankIndex = filtered.indexOfFirst { it.uid == account.userId }
    val myEntry = if (myRankIndex >= 0) filtered[myRankIndex] else null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1D133D),
        titleContentColor = Color.White,
        textContentColor = Color.White.copy(alpha = 0.92f),
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Online ${occupants.size + 1}", "Members ${room.memberUids.size.coerceAtLeast(1)}", "Contribution").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        label = { Text(label, maxLines = 1, color = if (activeTab == idx) com.example.ui.theme.StarYellow else Color.White.copy(0.8f)) },
                        modifier = Modifier.testTag("contrib_tab_$idx")
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Nickname or ID", color = Color(0xFFC5B9E8)) },
                    singleLine = true,
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = Color(0xFF6B5B9A),
                        cursorColor = ChampagneGold
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("contrib_search_input")
                )
                when (activeTab) {
                    0 -> {
                        // Online users (Owner + seated occupants)
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (q.isBlank() || room.ownerName.lowercase().contains(q) || room.ownerZyroId.lowercase().contains(q)) {
                                item {
                                    Surface(
                                        color = GoldContainer,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            onTapUser(room.ownerUid, room.ownerName.ifBlank { "Owner" }, "👑", room.ownerDpUri, 0L, false)
                                        }
                                    ) {
                                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            UserAvatarCircle("👑", room.ownerDpUri, size = 44.dp, borderColor = ChampagneGold)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(room.ownerName.ifBlank { "Room Owner" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text("Room Owner · Throne Seat", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                            }
                                            Text("LIVE", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            items(filteredOccupants, key = { it.uid + it.seatIndex }) { occ ->
                                Surface(
                                    color = VelvetSlate,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        onTapUser(occ.uid, occ.name, occ.avatarEmoji, occ.customDpUri, occ.charmPoints, occ.isVip)
                                    }
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        UserAvatarCircle(occ.avatarEmoji, occ.customDpUri, size = 42.dp, borderColor = if (occ.isVip) androidx.compose.ui.graphics.Color(0xFFE11D48) else ElectricCyan)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                occ.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (occ.isVip) androidx.compose.ui.graphics.Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text("Seat #${occ.seatIndex}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        }
                                        StarBadgePill(occ.charmPoints, showCharmPoints = false)
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (filteredMembers.isEmpty()) {
                                item { Text(if (q.isBlank()) "👑 ${room.ownerName.ifBlank { "Owner" }} · Member Lv.1" else "No matching member found.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE5DEFF)) }
                            } else {
                                items(filteredMembers) { raw ->
                                    val p = raw.split(":")
                                    val mUid = p.getOrNull(0).orEmpty()
                                    val mName = p.getOrNull(1).orEmpty().ifBlank { "Member" }
                                    val mPts = p.getOrNull(2)?.toLongOrNull() ?: 0L
                                    Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("${if (mUid == room.ownerUid) "👑 " else if (mUid in room.roomCoLeaderUids) "⭐ " else if (mUid in room.roomAdminUids) "🛡️ " else ""}$mName", style = MaterialTheme.typography.labelLarge)
                                            Text("Lv.${ZyroCatalog.memberLevelForPoints(mPts)} · $mPts pts", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // Daily / Weekly / Total pills
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Daily", "Weekly", "Total").forEach { p ->
                                FilterChip(
                                    selected = period == p,
                                    onClick = { period = p },
                                    label = { Text(p, color = if (period == p) com.example.ui.theme.StarYellow else Color(0xFFE5DEFF)) }
                                )
                            }
                        }
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (filtered.isEmpty()) {
                                item {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            "No one is here",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "No gifts recorded for $period yet. Send a gift to claim the #1 Crown!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFD5CCF2),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                items(filtered.withIndex().toList(), key = { it.value.uid }) { (idx, entry) ->
                                    val rank = idx + 1
                                    val crownText = when (rank) {
                                        1 -> "👑1"
                                        2 -> "🥈2"
                                        3 -> "🥉3"
                                        else -> "$rank"
                                    }
                                    Surface(
                                        color = if (rank == 1) GoldContainer else VelvetSlate,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            onTapUser(entry.uid, entry.name, entry.avatarEmoji, entry.customDpUri, entry.chancePoints, entry.isVip)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                crownText,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = when (rank) {
                                                    1 -> ChampagneGold
                                                    2 -> androidx.compose.ui.graphics.Color(0xFF94A3B8)
                                                    3 -> androidx.compose.ui.graphics.Color(0xFFD97706)
                                                    else -> TextSecondary
                                                },
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.width(34.dp)
                                            )
                                            UserAvatarCircle(
                                                avatarEmoji = entry.avatarEmoji,
                                                customDpUri = entry.customDpUri,
                                                size = 40.dp,
                                                borderColor = if (entry.isVip) androidx.compose.ui.graphics.Color(0xFFE11D48) else ChampagneGold
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    entry.name,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (entry.isVip) androidx.compose.ui.graphics.Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        when (entry.gender) {
                                                            "Male" -> "♂"
                                                            "Female" -> "♀"
                                                            else -> "✦"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (entry.gender == "Female") RoseQuartz else ElectricCyan
                                                    )
                                                    StarBadgePill(entry.chancePoints, showCharmPoints = false)
                                                }
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("${entry.totalGold}", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                                                Text("Gold", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        // Pinned My Rank row at bottom
                        Surface(
                            color = GoldContainer,
                            shape = MaterialTheme.shapes.medium,
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, ChampagneGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    if (myRankIndex >= 0) "#${myRankIndex + 1}" else "—",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.width(34.dp)
                                )
                                UserAvatarCircle(
                                    avatarEmoji = account.avatarEmoji,
                                    customDpUri = account.customDpUri,
                                    size = 38.dp,
                                    borderColor = if (ZyroCatalog.isUserVipActive(account)) androidx.compose.ui.graphics.Color(0xFFE11D48) else ChampagneGold
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${account.displayName} (You)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (ZyroCatalog.isUserVipActive(account)) androidx.compose.ui.graphics.Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StarBadgePill(account.chancePoints, showCharmPoints = false)
                                }
                                Text("${myEntry?.totalGold ?: 0} G", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

/**
 * Two-stage Mini Profile → Full Profile popup inside Room.
 */
@Composable
fun MiniToFullProfileDialog(
    name: String,
    zyroId: String,
    avatarEmoji: String,
    customDpUri: String,
    chancePoints: Long,
    isVip: Boolean,
    isSelf: Boolean = false,
    isFriend: Boolean = false,
    bio: String = "",
    onDismiss: () -> Unit,
    onAddFriend: () -> Unit = {},
    onSendGift: () -> Unit,
    onMessageUser: () -> Unit,
    onProtectUser: () -> Unit = {},
    onViewGuards: () -> Unit = {},
    onOpenFullProfile: (() -> Unit)? = null
) {
    var expandedFull by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1F1442),
        titleContentColor = Color.White,
        textContentColor = Color.White.copy(0.92f),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(if (expandedFull) "Full Profile" else "Profile Card", fontWeight = FontWeight.Bold, color = Color.White)
                if (isVip) {
                    Surface(color = androidx.compose.ui.graphics.Color(0xFFE11D48), shape = RoundedCornerShape(50)) {
                        Text("👑 VIP", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                UserAvatarCircle(
                    avatarEmoji = avatarEmoji,
                    customDpUri = customDpUri,
                    size = if (expandedFull) 92.dp else 68.dp,
                    borderColor = if (isVip) androidx.compose.ui.graphics.Color(0xFFE11D48) else ChampagneGold,
                    modifier = Modifier.clickable { expandedFull = true }
                )
                Text(
                    name,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isVip) androidx.compose.ui.graphics.Color(0xFFE11D48) else ChampagneGold,
                    fontWeight = FontWeight.ExtraBold
                )
                StarBadgePill(chancePoints, showCharmPoints = expandedFull)
                Text("ZYRO ID: ${zyroId.ifBlank { "Member" }}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                if (!expandedFull) {
                    Text("Tap photo to expand full profile", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCFC6EA))
                } else {
                    Text(
                        bio.ifBlank { "ZYRO VIP Community Member" },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE5DEFF)
                    )
                    Surface(color = GoldContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Charm Points: $chancePoints · ${if (isVip) "Active VIP (RED Name)" else "Standard Member"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!isSelf) {
                        if (isFriend) {
                            OutlinedButton(
                                onClick = { onDismiss(); onMessageUser() },
                                border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.7f)),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("profile_already_friends_button")
                            ) {
                                Text("Friends", maxLines = 1, fontWeight = FontWeight.Bold, color = EmeraldPulse)
                            }
                        } else {
                            Button(
                                onClick = { onDismiss(); onAddFriend() },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A1238)),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("profile_add_friend_button")
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add", maxLines = 1, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Button(
                        onClick = { onDismiss(); onSendGift() },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = androidx.compose.ui.graphics.Color.White),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("profile_send_gift_button")
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gift", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onDismiss(); onMessageUser() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0E162B)),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("profile_chat_button")
                    ) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Chat", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!isSelf) {
                        Button(
                            onClick = { onProtectUser() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6236FF), contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("profile_protect_user_button")
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Protect +30", maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { onDismiss(); onViewGuards() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF332066), contentColor = com.example.ui.theme.StarYellow),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("profile_view_guards_button")
                    ) { Text("Guards (Top 100)", maxLines = 1, fontWeight = FontWeight.Bold) }
                }
            }
        },
        confirmButton = {
            if (!expandedFull) {
                TextButton(
                    onClick = {
                        if (onOpenFullProfile != null) {
                            onDismiss()
                            onOpenFullProfile()
                        } else {
                            expandedFull = true
                        }
                    },
                    modifier = Modifier.testTag("room_open_full_profile_button")
                ) {
                    Text("Full Profile", color = com.example.ui.theme.StarYellow, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = Color(0xFFD5CCF2)) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StartPkBattleDialog(
    onDismiss: () -> Unit,
    onStart: (durationMinutes: Int, redLabel: String, blueLabel: String) -> Unit,
    onInitiatePk: ((mode: String, rule: String, durationMinutes: Int, redLabel: String, blueLabel: String) -> Unit)? = null
) {
    var selectedMode by remember { mutableStateOf("1V1") } // 1V1, MULTI, FUN_CLASH
    var selectedRule by remember { mutableStateOf("GIFTS") } // GIFTS, VOTES
    var selectedMinutes by remember { mutableIntStateOf(3) }
    var showHelp by remember { mutableStateOf(false) }

    val effectiveRule = if (selectedMode == "FUN_CLASH") "GIFTS" else selectedRule

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .testTag("create_pvp_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(36.dp))
                    Text(
                        "Create PvP",
                        color = Color(0xFF1E293B),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { showHelp = !showHelp }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("?", color = Color(0xFF475569), fontWeight = FontWeight.Black, fontSize = 15.sp)
                        }
                    }
                }

                if (showHelp) {
                    Surface(
                        color = Color(0xFFE0F2FE),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "• 1V1: Bottom-left Red seat vs bottom-right Blue seat.\n• Multiplayer PK / Fun Clash: Left 4 seats (Red) vs Right 4 seats (Blue).\n• Tap Start on the PK bar once players sit on PK seats!",
                            color = Color(0xFF0C4A6E),
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Text("Select PK Mode", color = Color(0xFF0F172A), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Triple("1V1", "1V1", "⚔️"),
                        Triple("MULTI", "Multiplayer PK", "🏆")
                    ).forEach { (key, label, icon) ->
                        val active = selectedMode == key
                        Surface(
                            color = if (active) Color(0xFFECF8FF) else Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                if (active) 2.dp else 1.dp,
                                if (active) Color(0xFF00B4D8) else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(92.dp)
                                .clickable { selectedMode = key }
                                .testTag("pk_mode_${key.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(icon, fontSize = 26.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    label,
                                    color = if (active) Color(0xFF0284C7) else Color(0xFF334155),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
                val funActive = selectedMode == "FUN_CLASH"
                Surface(
                    color = if (funActive) Color(0xFFECF8FF) else Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (funActive) 2.dp else 1.dp,
                        if (funActive) Color(0xFF00B4D8) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clickable {
                            selectedMode = "FUN_CLASH"
                            selectedRule = "GIFTS"
                        }
                        .testTag("pk_mode_fun_clash")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("🎉", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Fun Clash",
                            color = if (funActive) Color(0xFF0284C7) else Color(0xFF334155),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Select PK Rules", color = Color(0xFF0F172A), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text(
                        if (effectiveRule == "VOTES") "Each viewer in the room can cast 1 live vote for Red or Blue."
                        else "Scoring based on Charm from Gifts: 1 Charm = 1 Score",
                        color = Color(0xFF64748B),
                        fontSize = 11.5.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val giftActive = effectiveRule == "GIFTS"
                    Surface(
                        color = if (giftActive) Color(0xFFECF8FF) else Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            if (giftActive) 1.8.dp else 1.dp,
                            if (giftActive) Color(0xFF00B4D8) else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { selectedRule = "GIFTS" }
                            .testTag("pk_rule_gifts")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "Based on gifts",
                                color = if (giftActive) Color(0xFF0284C7) else Color(0xFF475569),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    if (selectedMode != "FUN_CLASH") {
                        val voteActive = effectiveRule == "VOTES"
                        Surface(
                            color = if (voteActive) Color(0xFFECF8FF) else Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                if (voteActive) 1.8.dp else 1.dp,
                                if (voteActive) Color(0xFF00B4D8) else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { selectedRule = "VOTES" }
                                .testTag("pk_rule_votes")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "Based on votes",
                                    color = if (voteActive) Color(0xFF0284C7) else Color(0xFF475569),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Text("Select PK Duration", color = Color(0xFF0F172A), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                val durations = listOf(3, 5, 10, 15, 30, 60)
                durations.chunked(3).forEach { rowMins ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowMins.forEach { mins ->
                            val active = selectedMinutes == mins
                            Surface(
                                color = if (active) Color(0xFFECF8FF) else Color(0xFFF8FAFC),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    if (active) 1.8.dp else 1.dp,
                                    if (active) Color(0xFF00B4D8) else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable { selectedMinutes = mins }
                                    .testTag("pk_duration_${mins}m")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "$mins minutes",
                                        color = if (active) Color(0xFF0284C7) else Color(0xFF475569),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = {
                        if (onInitiatePk != null) {
                            onInitiatePk(selectedMode, effectiveRule, selectedMinutes, "Red Team", "Blue Team")
                        } else {
                            onStart(selectedMinutes, "Red Team", "Blue Team")
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4D8), contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_start_pk_button")
                ) {
                    Text("Initiate PvP", fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun RoomPinPadDialog(
    title: String,
    subtitle: String,
    errorText: String? = null,
    onConfirmPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    val displayError = localError ?: errorText

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF1A1236),
            shape = RoundedCornerShape(26.dp),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .testTag("room_pin_pad_dialog")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = ElectricCyan.copy(alpha = 0.16f),
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🔒", fontSize = 24.sp)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                // 4 rounded digit boxes
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    for (i in 0 until 4) {
                        val char = pin.getOrNull(i)?.toString() ?: ""
                        val isActive = i == pin.length
                        val boxBorder = when {
                            displayError != null -> RoseQuartz
                            isActive -> ElectricCyan
                            char.isNotEmpty() -> ChampagneGold
                            else -> SubtleBorder
                        }
                        Surface(
                            color = VelvetSlate,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isActive || char.isNotEmpty()) 2.dp else 1.2.dp,
                                color = boxBorder
                            ),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = char,
                                    color = ChampagneGold,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                if (!displayError.isNullOrBlank()) {
                    Text(
                        text = displayError,
                        color = RoseQuartz,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // Numeric keypad 1-9, C, 0, Backspace
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "⌫")
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { key ->
                                val isSpecial = key == "C" || key == "⌫"
                                Surface(
                                    color = if (isSpecial) Color(0xFF2B1E52) else VelvetSlate,
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .clickable {
                                            localError = null
                                            when (key) {
                                                "C" -> pin = ""
                                                "⌫" -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                                else -> if (pin.length < 4) pin += key
                                            }
                                        }
                                        .testTag("room_pin_key_$key")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            color = if (key == "C") RoseQuartz else Color.White,
                                            fontSize = if (isSpecial) 18.sp else 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Cancel", color = TextSecondary, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (pin.length == 4) {
                                onConfirmPin(pin)
                            } else {
                                localError = "Please enter 4 digits"
                            }
                        },
                        enabled = pin.length == 4,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = VelvetSlate,
                            disabledContentColor = TextMuted
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("room_pin_confirm_btn")
                    ) {
                        Text("Confirm", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}



