package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.BonusOfferPrefs
import com.example.data.GiftPanelItem
import com.example.data.MembershipCardSpec
import com.example.data.PublicProfile
import com.example.data.RoomDoc
import com.example.data.ShopCatalogEntry
import com.example.data.SocialCatalog
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.data.ZyroMediaPrefs
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import kotlinx.coroutines.delay

@Composable
fun ZyroShopDialog(
    account: UserAccount,
    tokenBalance: Long = 0L,
    ownedIds: Set<String> = emptySet(),
    equippedIds: Set<String> = emptySet(),
    expiryMap: Map<String, Long> = emptyMap(),
    recipientCandidates: List<PublicProfile> = emptyList(),
    onOpenBackpack: () -> Unit,
    onOpenRecharge: () -> Unit,
    onOpenMembership: () -> Unit,
    onPurchaseItem: (item: ShopCatalogEntry, duration: String, effectivePrice: Long, recipientUid: String?, recipientName: String?) -> Unit,
    onEquipItem: (ShopCatalogEntry) -> Unit,
    onUnequipItem: (ShopCatalogEntry) -> Unit = {},
    onToast: (String) -> Unit,
    onDismiss: () -> Unit,
    rooms: List<RoomDoc> = emptyList(),
    onEnterRoom: (RoomDoc) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(SocialCatalog.shopTabs.first()) }
    var previewItem by remember { mutableStateOf<ShopCatalogEntry?>(null) }
    var expandedSection by remember { mutableStateOf<String?>(null) }

    val tabItems = remember(selectedTab) {
        SocialCatalog.shopItems
            .filter { it.tab == selectedTab }
            .distinctBy { it.id }
            .distinctBy { "${it.tab}|${it.section.trim().lowercase()}|${it.name.trim().lowercase()}" }
    }
    val sections = remember(tabItems) { tabItems.groupBy { it.section } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF120B26))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("zyro_shop_screen")
        ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Shop")
                    }
                    Text("Shop", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onOpenBackpack, modifier = Modifier.testTag("shop_backpack_button")) {
                        Icon(Icons.Filled.Backpack, contentDescription = "Backpack", tint = ChampagneGold)
                    }
                }
            }

            // Dual Currency Balance Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(color = Color(0xFF1F2A56), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, ElectricCyan.copy(0.5f)), modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Diamond, contentDescription = "Tokens", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("$tokenBalance Tokens", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Surface(
                    color = Color(0xFF3E2B14),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ChampagneGold.copy(0.6f)),
                    modifier = Modifier.weight(1f).clickable { onOpenRecharge() }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${account.goldCoins} G", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Icon(Icons.Filled.Add, contentDescription = "Recharge", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Cinematic Luxury Boutique Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp)
                    .height(108.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            ) {
                val shopBannerCtx = androidx.compose.ui.platform.LocalContext.current
                coil.compose.AsyncImage(
                    model = remember(shopBannerCtx) {
                        coil.request.ImageRequest.Builder(shopBannerCtx)
                            .data(CinematicVisualAssets.shopBoutiqueBannerRes())
                            .size(900, 320)
                            .crossfade(false)
                            .build()
                    },
                    contentDescription = "ZYRO Luxury Boutique",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xD60C0820), Color(0x660C0820), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        color = ChampagneGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.8f))
                    ) {
                        Text(
                            "✦ LUXURY BOUTIQUE",
                            color = ChampagneGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        "Rings · Rides · Frames",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Budget to Legendary Collection",
                        color = Color(0xFFD8D0F5),
                        fontSize = 11.sp
                    )
                }
            }

            // Monthly / Weekly Card Banner Slider
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(SocialCatalog.membershipCards, key = { it.id }) { card ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .width(280.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (card.durationDays == 30) listOf(Color(0xFF6B21A8), Color(0xFFDB2777))
                                    else listOf(Color(0xFF0E7490), Color(0xFF2563EB))
                                )
                            )
                            .clickable { onOpenMembership() }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(card.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                Text("Rs ${card.priceRs} · ${card.discountLabel}", color = Color(0xFFFDE68A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                                Text("View", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }

            // 6 Scrollable Horizontal Tabs
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(SocialCatalog.shopTabs) { tab ->
                    val selected = tab == selectedTab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedTab = tab; expandedSection = null }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            tab,
                            color = if (selected) ChampagneGold else TextSecondary,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(3.dp)
                                .background(if (selected) ChampagneGold else Color.Transparent, RoundedCornerShape(2.dp))
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                sections.forEach { (sectionTitle, items) ->
                    item(key = "sec_$sectionTitle") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Centered decorated title
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                HorizontalDivider(modifier = Modifier.width(36.dp), color = ChampagneGold.copy(0.45f))
                                val displaySectionTitle = if (sectionTitle.equals("Token", ignoreCase = true)) "Tokens & Ribbons" else sectionTitle
                                Text(
                                    "  $displaySectionTitle  ",
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                HorizontalDivider(modifier = Modifier.width(36.dp), color = ChampagneGold.copy(0.45f))
                            }
                            val shown = if (expandedSection == sectionTitle) items else items.take(6)
                            shown.chunked(3).forEach { rowItems ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowItems.forEach { item ->
                                        val isRingOrToken = SocialCatalog.isRingItem(item) || SocialCatalog.isTokenRibbonItem(item)
                                        val isFrame = SocialCatalog.isFrameItem(item)
                                        val activeExpiry = expiryMap[item.id] ?: 0L
                                        val isOwned = !isRingOrToken && (
                                            (!isFrame && activeExpiry == Long.MAX_VALUE) ||
                                                activeExpiry > System.currentTimeMillis() ||
                                                (!isFrame && item.id in ownedIds) ||
                                                (!isFrame && expiryMap.isEmpty() && item.id in account.ownedItemIds)
                                            )
                                        val isEquipped = isOwned && (
                                            item.id in equippedIds ||
                                                item.id == account.equippedFrameId ||
                                                item.id == account.equippedBubbleId ||
                                                item.id == account.equippedEntranceId ||
                                                item.id == account.equippedSeatId
                                            )
                                        val rarityColor = CinematicVisualAssets.rarityColor(item.tag, item.price)
                                        Surface(
                                            color = Color.Transparent,
                                            shape = RoundedCornerShape(18.dp),
                                            border = BorderStroke(
                                                width = if (isEquipped || item.price >= 100_000L) 1.5.dp else 1.dp,
                                                color = when {
                                                    isEquipped -> EmeraldPulse
                                                    isOwned -> ElectricCyan.copy(0.75f)
                                                    item.price >= 25_000L -> rarityColor.copy(0.75f)
                                                    else -> SubtleBorder
                                                }
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0xFF1F163E), Color(0xFF120C29))
                                                    )
                                                )
                                                .clickable { previewItem = item }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                if (item.tag.isNotBlank()) {
                                                    Surface(
                                                        color = rarityColor.copy(alpha = 0.22f),
                                                        shape = RoundedCornerShape(50),
                                                        border = BorderStroke(0.6.dp, rarityColor.copy(alpha = 0.6f))
                                                    ) {
                                                        Text(
                                                            item.tag,
                                                            fontSize = 8.sp,
                                                            color = rarityColor,
                                                            fontWeight = FontWeight.Black,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                } else {
                                                    Spacer(Modifier.height(14.dp))
                                                }
                                                when {
                                                    SocialCatalog.isFrameItem(item) -> {
                                                        Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                                                            UserAvatarCircle(
                                                                avatarEmoji = account.avatarEmoji,
                                                                customDpUri = account.customDpUri,
                                                                size = 42.dp,
                                                                borderColor = rarityColor.copy(alpha = 0.7f),
                                                                borderWidth = 1.4.dp
                                                            )
                                                            SeatFrameOverlay(
                                                                style = resolveFrameVisualStyle(item.id, crown = false, isVip = false, isAdminOrCoLeader = false),
                                                                size = 42.dp
                                                            )
                                                        }
                                                    }
                                                    SocialCatalog.isSeatEffectItem(item) -> {
                                                        Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                                                            SeatEffectAuraCanvas(
                                                                seatId = item.id,
                                                                avatarSize = 40.dp
                                                            )
                                                            UserAvatarCircle(
                                                                avatarEmoji = account.avatarEmoji,
                                                                customDpUri = account.customDpUri,
                                                                size = 38.dp,
                                                                borderColor = rarityColor.copy(alpha = 0.7f),
                                                                borderWidth = 1.2.dp
                                                            )
                                                        }
                                                    }
                                                    item.section in listOf("Chat Bubbles", "Room Bubbles") -> {
                                                        val bStyle = remember(item.id) { resolveChatBubbleStyle(item.id) }
                                                        val bShape = RoundedCornerShape(topStart = 5.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 12.dp)
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(66.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(bShape)
                                                                    .background(bStyle.bgBrush)
                                                                    .border(1.2.dp, bStyle.borderColor, bShape)
                                                                    .padding(horizontal = 9.dp, vertical = 7.dp)
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    if (bStyle.badgeIcon.isNotBlank()) {
                                                                        Text(bStyle.badgeIcon, fontSize = 11.sp)
                                                                    }
                                                                    Text(
                                                                        "Hello!",
                                                                        color = bStyle.textColor,
                                                                        fontSize = 10.sp,
                                                                        fontWeight = FontWeight.ExtraBold,
                                                                        maxLines = 1
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                    item.section == "Entrance Effects" -> {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(66.dp)
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(Brush.radialGradient(listOf(rarityColor.copy(0.28f), Color(0xFF0E0922))))
                                                                .border(1.dp, rarityColor.copy(0.5f), RoundedCornerShape(14.dp)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                Text(item.emoji, fontSize = 24.sp)
                                                                Text("PREVIEW", fontSize = 7.sp, color = ChampagneGold, fontWeight = FontWeight.Black)
                                                            }
                                                        }
                                                    }
                                                    else -> CinematicShopItemVisual(item = item, size = 66.dp)
                                                }
                                                Text(
                                                    item.name,
                                                    fontSize = 11.sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                                Surface(
                                                    color = when {
                                                        isEquipped -> EmeraldPulse.copy(0.18f)
                                                        item.currency == "TOKEN" -> ElectricCyan.copy(0.16f)
                                                        else -> rarityColor.copy(0.14f)
                                                    },
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        when {
                                                            isEquipped -> "Equipped"
                                                            isOwned && activeExpiry > 0L -> ZyroMediaPrefs.formatRemainingLabel(activeExpiry)
                                                            isOwned -> "Owned"
                                                            else -> item.priceLabel
                                                        },
                                                        fontSize = 10.sp,
                                                        color = when {
                                                            isEquipped -> EmeraldPulse
                                                            item.currency == "TOKEN" -> ElectricCyan
                                                            else -> rarityColor
                                                        },
                                                        fontWeight = FontWeight.ExtraBold,
                                                        maxLines = 1,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                            if (items.size > 6) {
                                TextButton(
                                    onClick = { expandedSection = if (expandedSection == sectionTitle) null else sectionTitle },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(if (expandedSection == sectionTitle) "Show less" else "View more ›", color = ElectricCyan, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Virtual items in this shop are for in-app use only. Follow community rules and spend responsibly.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                }
            }
            }
            if (rooms.isNotEmpty()) {
                GlobalRedPacketBanner(
                    rooms = rooms,
                    activeRoomId = null,
                    onEnterRoom = { room ->
                        onDismiss()
                        onEnterRoom(room)
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }

    previewItem?.let { item ->
        val isRing = SocialCatalog.isRingItem(item)
        val isTokenRibbon = SocialCatalog.isTokenRibbonItem(item)
        val isPartnerGiftItem = isRing || isTokenRibbon
        val isFrameItem = SocialCatalog.isFrameItem(item)
        var duration by remember(item.id) { mutableStateOf(item.durations.firstOrNull() ?: if (isFrameItem) "7 Days" else "Forever") }
        val otherUsers = remember(recipientCandidates, account.userId) {
            recipientCandidates.filter { it.userId.isNotBlank() && it.userId != account.userId }
        }
        var selectedRecipientUid by remember(item.id) {
            mutableStateOf("")
        }
        val selectedRecipient = otherUsers.firstOrNull { it.userId == selectedRecipientUid }
        val effectivePrice = remember(item.id, duration) { SocialCatalog.priceForDuration(item, duration) }
        val effectivePriceLabel = when (item.currency) {
            "GOLD" -> "${"%,d".format(effectivePrice)} G"
            "TOKEN" -> "${"%,d".format(effectivePrice)} Tokens"
            else -> item.priceLabel
        }
        val activeExpiry = expiryMap[item.id] ?: 0L
        val isOwned = !isPartnerGiftItem && (
            (!isFrameItem && activeExpiry == Long.MAX_VALUE) ||
                activeExpiry > System.currentTimeMillis() ||
                (!isFrameItem && item.id in ownedIds)
            )
        // Strict WePlay rule: ONLY Rings & Tokens/Ribbons grant Charm/Protection/Intimacy (to RECIPIENT, NEVER buyer!).
        // ONLY Rings grant a scaled Red Packet to buyer's backpack. ZERO Gold refunded on ANY item!
        val partnerCharm = when {
            isRing && item.currency == "GOLD" -> SocialCatalog.ringCharmFor(effectivePrice)
            isTokenRibbon && item.currency == "GOLD" -> SocialCatalog.tokenCharmFor(effectivePrice)
            else -> 0L
        }
        val redPacketLabel = if (isRing && item.currency == "GOLD" && effectivePrice > 0L) {
            SocialCatalog.ringRedPacketFor(effectivePrice).second
        } else ""
        val notEnoughGold = item.currency == "GOLD" && account.goldCoins < effectivePrice
        val notEnoughTokens = item.currency == "TOKEN" && tokenBalance < effectivePrice
        val missingRecipient = false
        val rarityColor = CinematicVisualAssets.rarityColor(item.tag, effectivePrice)
        val canEquip = item.section in listOf("Frames", "Family Frame", "Chat Bubbles", "Room Bubbles", "Entrance Effects", "Seat Effects")
        AlertDialog(
            onDismissRequest = { previewItem = null },
            containerColor = Color(0xFF171033),
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.name, color = rarityColor, fontWeight = FontWeight.ExtraBold)
                    Text(item.section, fontSize = 11.sp, color = TextMuted)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(rarityColor.copy(alpha = 0.28f), Color(0xFF0E0922))
                                )
                            )
                            .border(1.dp, rarityColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.section in listOf("Chat Bubbles", "Room Bubbles")) {
                            val bStyle = remember(item.id) { resolveChatBubbleStyle(item.id) }
                            val bShape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 18.dp)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("LIVE MESSAGE PREVIEW", fontSize = 9.sp, color = Color.White.copy(0.65f), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(bShape)
                                        .background(bStyle.bgBrush)
                                        .border(1.4.dp, bStyle.borderColor, bShape)
                                        .padding(horizontal = 20.dp, vertical = 12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (bStyle.badgeIcon.isNotBlank()) Text(bStyle.badgeIcon, fontSize = 18.sp)
                                        Text(
                                            "Hello! 👋 Welcome",
                                            color = bStyle.textColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        } else if (SocialCatalog.isFrameItem(item)) {
                            var frameOnDp by remember(item.id) { mutableStateOf(true) }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    if (frameOnDp) "LIVE PREVIEW ON YOUR DP" else "TRANSPARENT FRAME ONLY",
                                    fontSize = 9.sp,
                                    color = Color.White.copy(0.75f),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Box(modifier = Modifier.size(106.dp), contentAlignment = Alignment.Center) {
                                    if (frameOnDp) {
                                        UserAvatarCircle(
                                            avatarEmoji = account.avatarEmoji,
                                            customDpUri = account.customDpUri,
                                            size = 72.dp,
                                            borderColor = rarityColor,
                                            borderWidth = 2.dp
                                        )
                                    } else {
                                        Surface(
                                            color = Color.White.copy(alpha = 0.05f),
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                            modifier = Modifier.size(72.dp)
                                        ) {}
                                    }
                                    SeatFrameOverlay(
                                        style = resolveFrameVisualStyle(item.id, crown = false, isVip = false, isAdminOrCoLeader = false),
                                        size = 72.dp
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(0.8.dp, rarityColor.copy(alpha = 0.55f)),
                                    modifier = Modifier.clickable { frameOnDp = !frameOnDp }
                                ) {
                                    Text(
                                        if (frameOnDp) "View Frame Only" else "Try On My DP",
                                        fontSize = 9.sp,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        } else if (item.section == "Entrance Effects") {
                            LiveEntrancePreviewStage(
                                entranceId = item.id,
                                userName = account.displayName.ifBlank { "You" },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (SocialCatalog.isSeatEffectItem(item)) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("LIVE SEAT PREVIEW", fontSize = 9.sp, color = Color.White.copy(0.7f), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Box(modifier = Modifier.size(108.dp), contentAlignment = Alignment.Center) {
                                    SeatEffectAuraCanvas(
                                        seatId = item.id,
                                        avatarSize = 62.dp,
                                        modifier = Modifier.offset(y = 6.dp)
                                    )
                                    UserAvatarCircle(
                                        avatarEmoji = account.avatarEmoji,
                                        customDpUri = account.customDpUri,
                                        size = 60.dp,
                                        borderColor = rarityColor,
                                        borderWidth = 2.dp
                                    )
                                }
                            }
                        } else {
                            CinematicShopItemVisual(item = item, size = 128.dp)
                        }
                    }
                    // Details Pills Row: Duration + Dynamic Price (+ Charm ONLY for Rings/Tokens!)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = EmeraldPulse.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, EmeraldPulse.copy(alpha = 0.55f))
                        ) {
                            Text(
                                if (isPartnerGiftItem) "Forever" else duration,
                                fontSize = 10.sp,
                                color = EmeraldPulse,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = ChampagneGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                effectivePriceLabel,
                                fontSize = 10.sp,
                                color = ChampagneGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (partnerCharm > 0L) {
                            Surface(
                                color = RoseQuartz.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.8.dp, RoseQuartz.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    "+${"%,d".format(partnerCharm)} Charm",
                                    fontSize = 10.sp,
                                    color = RoseQuartz,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    if (redPacketLabel.isNotBlank()) {
                        Surface(
                            color = Color(0xFF3E1826),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                "🧧 Bonus: $redPacketLabel",
                                fontSize = 10.sp,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (isRing) {
                        Surface(
                            color = Color(0xFF23174A),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, ElectricCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Stored in your Backpack upon purchase. No Charm is given yet. Tap Use in Backpack with an eligible friend (3,000+ Guard points) to send a CP request.",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    } else if (isTokenRibbon && partnerCharm > 0L) {
                        Surface(
                            color = Color(0xFF23174A),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, ElectricCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Save to your Backpack to link a Ribbon with any friend (1,000+ Guard Charm), OR pick a friend to send directly. Recipient gets +${"%,d".format(partnerCharm)} Charm, Guardian & Intimacy.",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        // Optional recipient picker — default saves directly to Backpack for Ribbon linking!
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Where to send:",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item(key = "save_to_backpack") {
                                    val bagSelected = selectedRecipientUid.isBlank()
                                    Surface(
                                        color = if (bagSelected) ElectricCyan else VelvetSlate,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, if (bagSelected) ElectricCyan else SubtleBorder),
                                        modifier = Modifier.clickable { selectedRecipientUid = "" }
                                    ) {
                                        Text(
                                            "🎒 Backpack (Use Later)",
                                            fontSize = 11.sp,
                                            color = if (bagSelected) ObsidianVoid else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                items(otherUsers.take(16), key = { it.userId }) { prof ->
                                    val selected = prof.userId == selectedRecipientUid
                                    Surface(
                                        color = if (selected) ChampagneGold else VelvetSlate,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, if (selected) ChampagneGold else SubtleBorder),
                                        modifier = Modifier.clickable { selectedRecipientUid = prof.userId }
                                    ) {
                                        Text(
                                            "${prof.avatarEmoji} ${prof.displayName.take(12)}",
                                            fontSize = 11.sp,
                                            color = if (selected) ObsidianVoid else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else if (item.currency == "GOLD" || item.currency == "TOKEN") {
                        Text(
                            "Visual/utility item only · No Charm, Gold, or Red Packet bonus.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (!isPartnerGiftItem && item.durations.size > 1 && (item.currency == "GOLD" || item.currency == "TOKEN")) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item.durations.forEach { d ->
                                val dPrice = SocialCatalog.priceForDuration(item, d)
                                Surface(
                                    color = if (duration == d) ChampagneGold else VelvetSlate,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.clickable { duration = d }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            d,
                                            fontSize = 11.sp,
                                            color = if (duration == d) ObsidianVoid else Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            if (item.currency == "TOKEN") "${"%,d".format(dPrice)} T" else "${"%,d".format(dPrice)} G",
                                            fontSize = 9.sp,
                                            color = if (duration == d) ObsidianVoid.copy(alpha = 0.8f) else ChampagneGold,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (isOwned && activeExpiry > 0L) {
                        Text(
                            "Active time remaining: ${ZyroMediaPrefs.formatRemainingLabel(activeExpiry)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPulse,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (notEnoughGold || notEnoughTokens) {
                        Text("Not enough balance. Recharge to continue.", style = MaterialTheme.typography.labelSmall, color = RoseQuartz)
                    }
                }
            },
            confirmButton = {
                val isItemEquipped = item.id in equippedIds ||
                    item.id == account.equippedFrameId ||
                    item.id == account.equippedBubbleId ||
                    item.id == account.equippedEntranceId ||
                    item.id == account.equippedSeatId
                Button(
                    enabled = !missingRecipient,
                    onClick = {
                        when {
                            item.currency == "EARNED" -> onToast("Earned via ${item.priceLabel}.")
                            item.currency == "REAL_RS" -> { previewItem = null; onOpenRecharge() }
                            isOwned && canEquip && isItemEquipped -> { onUnequipItem(item); previewItem = null }
                            isOwned && canEquip -> { onEquipItem(item); previewItem = null }
                            isOwned -> { previewItem = null }
                            notEnoughGold || notEnoughTokens -> { previewItem = null; onOpenRecharge() }
                            else -> {
                                onPurchaseItem(
                                    item,
                                    if (isPartnerGiftItem) "Forever" else duration,
                                    effectivePrice,
                                    selectedRecipient?.userId,
                                    selectedRecipient?.displayName
                                )
                                previewItem = null
                            }
                        }
                    }
                ) {
                    Text(
                        when {
                            item.currency == "EARNED" -> "OK"
                            item.currency == "REAL_RS" -> "Recharge"
                            isOwned && canEquip && isItemEquipped -> "Unequip"
                            isOwned && canEquip -> "Equip"
                            isOwned -> "Active"
                            notEnoughGold || notEnoughTokens -> "Recharge"
                            isRing -> "Buy to Backpack"
                            isTokenRibbon && selectedRecipient == null -> "Buy to Backpack"
                            isTokenRibbon -> "Buy & Send Ribbon"
                            else -> "Purchase Now"
                        }
                    )
                }
            },
            dismissButton = { TextButton(onClick = { previewItem = null }) { Text("Close") } }
        )
    }
}

@Composable
fun ZyroGiftPanelSheet(
    receiverName: String,
    receiverAvatar: String,
    goldCoins: Long,
    vipLevel: Int,
    onOpenRecharge: () -> Unit,
    onSendGift: (item: GiftPanelItem, quantity: Int, anonymous: Boolean) -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val tabs = listOf("Gift", "Special", "Member", "VIP", "LEGENDARY VIP")
    var selectedTab by remember { mutableStateOf("Gift") }
    var selectedSpec by remember { mutableStateOf(drawerMainGifts.first()) }
    var qty by remember { mutableIntStateOf(1) }
    var anonymous by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    val items = remember(selectedTab) {
        when (selectedTab) {
            "Special" -> drawerSpecialGifts
            "Member" -> drawerMemberGifts
            "VIP" -> drawerVipGifts
            "LEGENDARY VIP" -> drawerLegendaryVipGifts
            else -> drawerMainGifts
        }
    }
    val activeSpec = if (items.any { it.id == selectedSpec.id }) selectedSpec else items.first()
    val comboAllowed = ZyroCatalog.isComboAllowed(activeSpec.cost)
    val effectiveQty = if (comboAllowed) qty else 1
    val estimatedCharm = ((activeSpec.cost * effectiveQty) / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L)
    val maxReturnTotal = ZyroCatalog.maxReturnGoldFor(activeSpec.cost) * effectiveQty

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().clickable(onClick = onDismiss)) {
            Surface(
                color = Color(0xFF150E2D),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
                    .testTag("zyro_gift_panel_sheet")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Event strip
                    Surface(
                        color = Color(0xFF3E1E68),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("✨ Same Live Gifts as Rooms · Charm + Return Gold", fontSize = 11.sp, color = ChampagneGold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("Rules", fontSize = 11.sp, color = ElectricCyan, modifier = Modifier.clickable { showRules = true })
                        }
                    }

                    // Receiver + Help
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Send to $receiverAvatar $receiverName", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
                        IconButton(onClick = { showRules = true }) {
                            Icon(Icons.Filled.HelpOutline, contentDescription = "Charm rules", tint = TextSecondary)
                        }
                    }

                    // Tabs matching Voice Room Gift Drawer (scrollable for LEGENDARY VIP pill)
                    androidx.compose.foundation.lazy.LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(tabs.size) { idx ->
                            val tab = tabs[idx]
                            val active = tab == selectedTab
                            val isLegendaryTab = tab == "LEGENDARY VIP"
                            Surface(
                                color = when {
                                    active && isLegendaryTab -> Color(0xFFFFB703)
                                    active -> ChampagneGold
                                    isLegendaryTab -> Color(0xFF3D1A04)
                                    else -> VelvetSlate
                                },
                                shape = RoundedCornerShape(50),
                                border = if (isLegendaryTab) androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold) else null,
                                modifier = Modifier.clickable {
                                    selectedTab = tab
                                    selectedSpec = when (tab) {
                                        "Special" -> drawerSpecialGifts.first()
                                        "Member" -> drawerMemberGifts.first()
                                        "VIP" -> drawerVipGifts.first()
                                        "LEGENDARY VIP" -> drawerLegendaryVipGifts.first()
                                        else -> drawerMainGifts.first()
                                    }
                                }
                            ) {
                                Text(
                                    if (isLegendaryTab) "👑 LEGENDARY VIP" else tab,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) ObsidianVoid else if (isLegendaryTab) ChampagneGold else Color.White,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Effect line
                    Text(
                        buildString {
                            append("${activeSpec.name}: +$estimatedCharm Charm · ${activeSpec.cost * effectiveQty} G")
                            if (maxReturnTotal > 0L) append(" · Max return ${"%,d".format(maxReturnTotal)} G")
                            else if (!comboAllowed) append(" · Single send only")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )

                    // Scrollable 4-column photorealistic grid matching Room Gift Drawer
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items.chunked(4)) { rowItems ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rowItems.forEach { g ->
                                    val chosen = activeSpec.id == g.id
                                    Surface(
                                        color = if (chosen) Color(0xFF3A2064) else Color(0xFF1F153E),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(if (chosen) 1.5.dp else 1.dp, if (chosen) Color(0xFFEC4899) else SubtleBorder),
                                        modifier = Modifier.weight(1f).clickable { selectedSpec = g }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            if (g.badge.isNotBlank()) {
                                                Text(g.badge, fontSize = 8.sp, color = ChampagneGold, fontWeight = FontWeight.Bold, maxLines = 1)
                                            }
                                            RealisticGiftVisual(
                                                giftId = g.id,
                                                giftName = g.name,
                                                size = 44.dp,
                                                selected = chosen,
                                                accent = if (chosen) Color(0xFFEC4899) else ElectricCyan
                                            )
                                            Text(g.name, fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White, fontWeight = FontWeight.SemiBold)
                                            Text("${g.cost} G", fontSize = 9.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }

                    // Bottom bar: Balance + Anon + Quantity + Send
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = Color(0xFF3E2B14),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable { onOpenRecharge() }
                        ) {
                            Text("🪙 $goldCoins +", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                        }
                        IconButton(onClick = { anonymous = !anonymous }) {
                            Icon(
                                Icons.Filled.VisibilityOff,
                                contentDescription = "Send anonymously",
                                tint = if (anonymous) RoseQuartz else TextMuted
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                            listOf(1, 10, 66, 99).forEach { q ->
                                val enabledPill = comboAllowed || q == 1
                                val selectedPill = effectiveQty == q
                                Surface(
                                    color = when {
                                        selectedPill -> ElectricCyan
                                        enabledPill -> VelvetSlate
                                        else -> VelvetSlate.copy(alpha = 0.35f)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.clickable(enabled = enabledPill) { qty = q }
                                ) {
                                    Text(
                                        "$q",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            selectedPill -> ObsidianVoid
                                            enabledPill -> Color.White
                                            else -> Color.White.copy(alpha = 0.32f)
                                        },
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                val total = activeSpec.cost * effectiveQty
                                if (goldCoins < total) {
                                    onToast("Need $total Gold to send ${activeSpec.name}.")
                                    onOpenRecharge()
                                } else {
                                    val mapped = GiftPanelItem(
                                        id = activeSpec.id,
                                        tab = selectedTab,
                                        name = activeSpec.name,
                                        emoji = activeSpec.emoji,
                                        coinCost = activeSpec.cost,
                                        charmGain = (activeSpec.cost / ZyroCatalog.CHARM_GOLD_PER_POINT).coerceAtLeast(1L),
                                        tag = activeSpec.badge
                                    )
                                    onSendGift(mapped, effectiveQty, anonymous)
                                    onDismiss()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899), contentColor = Color.White),
                            modifier = Modifier.height(48.dp)
                        ) { Text("Send", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = MidnightSurface,
            title = { Text("Charm & Coins Rules") },
            text = {
                Text(
                    "Sending gifts adds Charm points to the receiver (5 Gold = 1 Charm base) and Family Activeness. Anonymous mode hides your name from the receiver while keeping moderation audit visibility.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            },
            confirmButton = { TextButton(onClick = { showRules = false }) { Text("Got it") } }
        )
    }
}

@Composable
fun MembershipCardPopupDialog(
    rechargeWebsiteUrl: String,
    activeZyroId: String,
    userId: String = activeZyroId,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var secondsLeft by remember { mutableLongStateOf(25 * 3600L + 14 * 60L + 38L) }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1L
        }
    }
    val hrs = secondsLeft / 3600
    val mins = (secondsLeft % 3600) / 60
    val secs = secondsLeft % 60

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier.fillMaxWidth(0.92f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = Color(0xFF1A1038),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.5.dp, ChampagneGold)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("✨ Limited-Time Offer · ${"%02d:%02d:%02d".format(hrs, mins, secs)}", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    var hasBoughtMonthlyVip by remember(userId) {
                        mutableStateOf(BonusOfferPrefs.hasPurchasedMonthlyVip(context, userId))
                    }
                    SocialCatalog.membershipCards.forEach { card ->
                        val isMonthly = card.durationDays == 30
                        val displayPriceRs = if (isMonthly && hasBoughtMonthlyVip) {
                            BonusOfferPrefs.REPEAT_VIP_PRICE_PKR
                        } else card.priceRs
                        val displayBadge = when {
                            isMonthly && !hasBoughtMonthlyVip -> "FIRST TIME · 900 Rs"
                            isMonthly -> "RENEWAL · 2,500 Rs"
                            else -> card.discountLabel
                        }
                        Surface(
                            color = VelvetSlate,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (isMonthly) ChampagneGold else ElectricCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(card.title, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Surface(color = RoseQuartz, shape = RoundedCornerShape(50)) {
                                        Text(displayBadge, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Text(
                                    if (isMonthly && hasBoughtMonthlyVip) "Rs %,d · Standard monthly renewal · 30 days".format(displayPriceRs)
                                    else "Rs %,d (was Rs %,d) · ${card.durationDays} days".format(displayPriceRs, card.originalPriceRs),
                                    color = ChampagneGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                card.benefits.forEach { b ->
                                    Text("• $b", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Button(
                                    onClick = {
                                        if (isMonthly) {
                                            BonusOfferPrefs.markMonthlyVipPurchased(context, userId)
                                            hasBoughtMonthlyVip = true
                                        }
                                        if (rechargeWebsiteUrl.startsWith("https://", ignoreCase = true)) {
                                            val url = ZyroCatalog.buildRechargeUrl(rechargeWebsiteUrl, activeZyroId)
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                        } else {
                                            onToast("${card.title} (Rs %,d) activates via Official ZYRO Recharge website.".format(displayPriceRs))
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).padding(top = 4.dp)
                                ) { Text("Activate · Rs %,d".format(displayPriceRs), fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close card popup", tint = Color.White)
            }
        }
    }
}
