package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BffSlotItem
import com.example.data.FriendRecord
import com.example.data.GuardRecord
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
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

@Composable
fun FullPublicProfileDialog(
    viewerAccount: UserAccount,
    target: FriendRecord,
    isFriend: Boolean,
    isSelf: Boolean,
    bffSlots: List<BffSlotItem>,
    guards: List<GuardRecord>,
    giftWall: List<com.example.data.GiftWallEntry> = emptyList(),
    ownedRooms: List<RoomDoc>,
    onSendGift: () -> Unit,
    onChat: () -> Unit,
    onAddFriend: () -> Unit,
    onDeleteFriend: () -> Unit,
    onEditOwnProfile: () -> Unit,
    onOpenGuard: () -> Unit,
    onTapGuard: (GuardRecord) -> Unit = {},
    onOpenBff: () -> Unit,
    onOpenMyHome: () -> Unit = onOpenBff,
    onOpenVip: (() -> Unit)? = null,
    onOpenRoom: (RoomDoc) -> Unit,
    onReport: () -> Unit,
    onBlock: () -> Unit,
    onChangeAlias: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = LocalClipboardManager.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showGiftWallDetail by remember { mutableStateOf(false) }
    var showVipInfoDialog by remember { mutableStateOf(false) }
    var showCharmInfoDialog by remember { mutableStateOf(false) }
    var fetchedGiftWall by remember(target.userId) { mutableStateOf<List<com.example.data.GiftWallEntry>>(emptyList()) }
    var fetchedGuards by remember(target.userId) { mutableStateOf<List<GuardRecord>>(emptyList()) }
    var giftWallError by remember(target.userId) { mutableStateOf<String?>(null) }
    val effectiveGiftWall = if (giftWall.isNotEmpty() || isSelf) giftWall else fetchedGiftWall
    val effectiveGuards = if (fetchedGuards.isNotEmpty()) fetchedGuards else guards
    androidx.compose.runtime.LaunchedEffect(target.userId, isSelf) {
        if (target.userId.isNotBlank()) {
            val repo = com.example.data.ZyroRepository(context)
            try {
                repo.observeGuardList(target.userId, viewerAccount.userId).collect { list ->
                    fetchedGuards = list
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }
    androidx.compose.runtime.LaunchedEffect(target.userId, isSelf) {
        if (!isSelf && target.userId.isNotBlank()) {
            val repo = com.example.data.ZyroRepository(context)
            try {
                repo.observeGiftWall(target.userId, viewerAccount.userId).collect { list ->
                    fetchedGiftWall = list
                    giftWallError = null
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                giftWallError = e.message?.take(80) ?: "Failed to load Gift Wall"
            }
        }
    }
    val floatingShowcaseGifts = remember(effectiveGiftWall) {
        val elite = effectiveGiftWall.filter { it.unitPrice >= 100_000L }.sortedByDescending { it.unitPrice }
        val high = if (elite.size >= 3) elite else (elite + effectiveGiftWall.filter { it.unitPrice in 10_000L..99_999L }.sortedByDescending { it.unitPrice })
        high.distinctBy { it.giftId }.take(3)
    }
    val topWallGift = remember(effectiveGiftWall) {
        effectiveGiftWall.maxByOrNull { it.unitPrice }
    }
    val badgeInfo = remember(target.charmPoints) { ZyroCatalog.badgeForChance(target.charmPoints) }
    val hasStarBadge = target.charmPoints >= 1_000L
    val charmAccent = if (hasStarBadge) ChampagneGold else ElectricCyan

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = ObsidianVoid,
            modifier = Modifier
                .fillMaxSize()
                .testTag("full_public_profile_dialog")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 86.dp)
                ) {
                    // Tall edge-to-edge hero cover banner (clean white fallback ONLY when no DP photo is uploaded)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .background(
                                if (target.customDpUri.isBlank()) {
                                    Brush.linearGradient(
                                        listOf(
                                            Color.White,
                                            Color(0xFFF3F5FC),
                                            Color(0xFFEAF0FF)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF1F1340),
                                            Color(0xFF120B26),
                                            ObsidianVoid
                                        )
                                    )
                                }
                            )
                    ) {
                        val heroBitmap = remember(target.customDpUri) { decodeDataUrlBitmapCached(target.customDpUri) }
                        var heroImgFailed by remember(target.customDpUri) { mutableStateOf(false) }
                        when {
                            heroBitmap != null -> {
                                androidx.compose.foundation.Image(
                                    bitmap = heroBitmap,
                                    contentDescription = "${target.shownName} cover photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            target.customDpUri.isNotBlank() && !target.customDpUri.startsWith("data:", ignoreCase = true) && !heroImgFailed -> {
                                AsyncImage(
                                    model = Uri.parse(target.customDpUri),
                                    contentDescription = "${target.shownName} cover photo",
                                    contentScale = ContentScale.Crop,
                                    onError = { heroImgFailed = true },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier
                                        .size(164.dp)
                                        .align(Alignment.Center)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.92f))
                                        .border(
                                            width = 2.dp,
                                            color = (if (target.isVip) Color(0xFFE11D48) else Color(0xFFCBD5E1)).copy(alpha = 0.7f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(target.avatarEmoji.ifBlank { "✨" }, fontSize = 72.sp)
                                }
                            }
                        }

                        // Soft scrim at top (for icons) & smooth fade into dark royal profile card below
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            if (target.customDpUri.isNotBlank()) Color.Black.copy(alpha = 0.50f) else Color.Black.copy(alpha = 0.10f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, MidnightSurface.copy(alpha = 0.94f))
                                    )
                                )
                        )

                        // Small non-blocking floating animated gift cutouts over hero (WePlay style)
                        if (floatingShowcaseGifts.isNotEmpty()) {
                            ProfileMiniFloatingGiftsOverlay(
                                gifts = floatingShowcaseGifts,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("profile_mini_floating_gifts")
                            )
                        }

                        // Floating top bar overlay (Back & 3-dot Menu)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.38f),
                                shape = CircleShape
                            ) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("profile_back_button")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Close profile",
                                        tint = Color.White
                                    )
                                }
                            }
                            Box {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.38f),
                                    shape = CircleShape
                                ) {
                                    IconButton(
                                        onClick = { menuExpanded = true },
                                        modifier = Modifier.testTag("profile_more_button")
                                    ) {
                                        Icon(
                                            Icons.Filled.MoreVert,
                                            contentDescription = "Profile actions",
                                            tint = Color.White
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(text = { Text("Copy ID") }, onClick = {
                                        menuExpanded = false
                                        clipboard.setText(AnnotatedString(target.zyroId))
                                        onToast("Copied ID: ${target.zyroId}")
                                    })
                                    if (!isSelf) {
                                        if (isFriend) {
                                            DropdownMenuItem(text = { Text("Change Alias") }, onClick = { menuExpanded = false; onChangeAlias() })
                                        }
                                        DropdownMenuItem(text = { Text("Report") }, onClick = { menuExpanded = false; onReport() })
                                        DropdownMenuItem(text = { Text("Block") }, onClick = { menuExpanded = false; onBlock() })
                                    }
                                }
                            }
                        }

                        // Hero bottom-right Charm & Guard pill
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 36.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, charmAccent.copy(alpha = 0.75f)),
                                modifier = Modifier.clickable { onOpenGuard() }
                            ) {
                                Text(
                                    text = if (hasStarBadge) "${badgeInfo.name} · ${"%,d".format(target.charmPoints)} · 🛡️ ${effectiveGuards.size}"
                                    else "${"%,d".format(target.charmPoints)} Charm · 🛡️ ${effectiveGuards.size}",
                                    color = charmAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Sliding Rounded-Top Dark Royal Profile Card
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        border = BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.65f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-24).dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Identity Row: Avatar with VIP ring + Nickname + Level
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val profileFrameId = if (isSelf) viewerAccount.equippedFrameId.ifBlank { target.equippedFrameId } else target.equippedFrameId
                                Box(modifier = Modifier.padding(6.dp).size(72.dp), contentAlignment = Alignment.Center) {
                                    UserAvatarCircle(
                                        avatarEmoji = target.avatarEmoji.ifBlank { "✨" },
                                        customDpUri = target.customDpUri,
                                        size = 64.dp,
                                        borderColor = if (target.isVip) Color(0xFFF43F5E) else charmAccent,
                                        borderWidth = if (target.isVip) 2.5.dp else 2.dp
                                    )
                                    if (profileFrameId.isNotBlank()) {
                                        SeatFrameOverlay(
                                            style = resolveFrameVisualStyle(
                                                frameId = profileFrameId,
                                                crown = false,
                                                isVip = target.isVip,
                                                isAdminOrCoLeader = false
                                            ),
                                            size = 64.dp
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    VipDisplayNameText(
                                        name = target.shownName,
                                        isVipActive = target.isVip,
                                        vipLevel = target.vipLevel.coerceAtLeast(1),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        onLightBg = false
                                    )
                                    val resolvedLevel = charmLevelForPoints(target.charmPoints)
                                    val charmFamily = charmBadgeFamilyForLevel(resolvedLevel)
                                    val badgeAccent = when {
                                        resolvedLevel == 0 -> ElectricCyan
                                        charmFamily == CharmBadgeFamily.DIAMOND -> Color(0xFF38BDF8)
                                        charmFamily == CharmBadgeFamily.ROYAL_CROWN -> Color(0xFFC084FC)
                                        charmFamily == CharmBadgeFamily.CASTLE_CROWN -> Color(0xFFFB7185)
                                        charmFamily == CharmBadgeFamily.WING_CROWN -> EmeraldPulse
                                        charmFamily == CharmBadgeFamily.LEGEND_EMBLEM -> Color(0xFFF43F5E)
                                        else -> ChampagneGold
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = badgeAccent.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, badgeAccent.copy(alpha = 0.72f)),
                                            modifier = Modifier
                                                .clickable { showCharmInfoDialog = true }
                                                .testTag("profile_charm_badge_pill")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(start = 4.dp, end = 8.dp, top = 2.dp, bottom = 2.dp)
                                            ) {
                                                CharmBadge3D(
                                                    level = resolvedLevel,
                                                    size = 22.dp
                                                )
                                                Text(
                                                    text = if (resolvedLevel > 0) badgeInfo.name else "Lv.0",
                                                    fontSize = 11.sp,
                                                    color = badgeAccent,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                        if (target.isVip) {
                                            VipLevelTagPill(
                                                isVipActive = true,
                                                vipLevel = target.vipLevel.coerceAtLeast(1),
                                                modifier = Modifier
                                                    .clickable {
                                                        if (isSelf && onOpenVip != null) onOpenVip()
                                                        else showVipInfoDialog = true
                                                    }
                                                    .testTag("profile_vip_level_pill")
                                            )
                                        } else {
                                            Surface(
                                                color = VelvetSlate,
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, SubtleBorder),
                                                modifier = Modifier
                                                    .clickable {
                                                        if (isSelf && onOpenVip != null) onOpenVip()
                                                        else showVipInfoDialog = true
                                                    }
                                                    .testTag("profile_vip_level_pill")
                                            ) {
                                                Text(
                                                    "VIP · View",
                                                    fontSize = 10.sp,
                                                    color = TextSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }

                                    // ID + Copy button
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "ID: ${target.zyroId}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ElectricCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(target.zyroId))
                                                onToast("Copied ID: ${target.zyroId}")
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.ContentCopy,
                                                contentDescription = "Copy ID",
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        if (!target.hideLocation) {
                                            Text(
                                                "${target.countryFlag} ${target.country}",
                                                fontSize = 11.sp,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            // Pills row: Charm / Star badge (NO free Star 1 below 1000!), Gender/Age, VIP, Family
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (hasStarBadge) Color(0xFF3E2B07) else Color(0xFF0C2D48),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, if (hasStarBadge) ChampagneGold else ElectricCyan),
                                    modifier = Modifier.clickable { showCharmInfoDialog = true }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(start = 5.dp, end = 10.dp, top = 3.dp, bottom = 3.dp)
                                    ) {
                                        CharmBadge3D(level = charmLevelForPoints(target.charmPoints), size = 16.dp)
                                        Text(
                                            if (hasStarBadge) "${badgeInfo.name} · ${"%,d".format(target.charmPoints)}"
                                            else "${"%,d".format(target.charmPoints)} Charm",
                                            fontSize = 11.sp,
                                            color = if (hasStarBadge) ChampagneGold else ElectricCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(color = RoseQuartz.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        "${target.gender} · ${target.age}",
                                        fontSize = 11.sp,
                                        color = RoseQuartz,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                if (target.isVip) {
                                    Surface(
                                        color = Color(0xFF78350F),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, ChampagneGold.copy(0.7f)),
                                        modifier = Modifier.clickable {
                                            if (isSelf && onOpenVip != null) onOpenVip()
                                            else showVipInfoDialog = true
                                        }
                                    ) {
                                        Text(
                                            "👑 VIP Lv.${target.vipLevel.coerceAtLeast(1)}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (target.familyName.isNotBlank()) {
                                    Surface(
                                        color = Color(0xFF0F766E),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, EmeraldPulse.copy(0.55f))
                                    ) {
                                        Text(
                                            "🏰 ${target.familyName}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                target.equippedBadgeEmojis.take(4).forEach { b ->
                                    Surface(color = VelvetSlate, shape = CircleShape) {
                                        Text(b, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                                    }
                                }
                            }

                            // Signature
                            ProfileSectionCard("Signature") {
                                Text(
                                    target.bio.ifBlank { "This person says nothing." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            // Moments + Tappable Gift Wall (with small top-gift visual thumbnail)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = VelvetSlate,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, SubtleBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Moments 0 ›", style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                        Text("📸  🎙️  🎮  ▶", fontSize = 16.sp)
                                    }
                                }
                                Surface(
                                    color = VelvetSlate,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, RoseQuartz.copy(0.55f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { showGiftWallDetail = true }
                                        .testTag("profile_gift_wall_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (topWallGift != null) {
                                            RealisticGiftVisual(
                                                giftId = topWallGift.giftId,
                                                giftName = topWallGift.giftName,
                                                size = 34.dp,
                                                accent = ChampagneGold
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                                            Text("Gift Wall ›", style = MaterialTheme.typography.labelLarge, color = RoseQuartz, fontWeight = FontWeight.Bold)
                                            Text(
                                                if (effectiveGiftWall.isNotEmpty()) "${effectiveGiftWall.sumOf { it.totalCount }} gifts · ${effectiveGuards.size} Guards"
                                                else "${"%,d".format(target.charmPoints)} Charm · ${effectiveGuards.size} Guards",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            // Side-by-side Dual Profile CP Card (3,000+ Charm + Ring) — taps open My Home
                            val activeCp = bffSlots.firstOrNull { it.slotType == "CP" && it.partnerName.isNotBlank() }
                            if (activeCp != null) {
                                Surface(
                                    color = Color(0xFF3E1348),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.5.dp, RoseQuartz.copy(0.8f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenMyHome() }
                                        .testTag("profile_cp_my_home_card")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            UserAvatarCircle(target.avatarEmoji, target.customDpUri, size = 44.dp, borderColor = ChampagneGold)
                                            Text("💞", fontSize = 20.sp)
                                            UserAvatarCircle(activeCp.partnerAvatar.ifBlank { "💖" }, "", size = 44.dp, borderColor = RoseQuartz)
                                        }
                                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                            Text("CP · ${activeCp.partnerName}", color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("LV${activeCp.level} · ${activeCp.daysTogether} days · Tap for My Home ›", color = RoseQuartz, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }

                            // Linked Brother / Bestie Ribbons (1,000+ Charm — friendship only)
                            val linkedRibbons = bffSlots.filter { it.slotType != "CP" && it.partnerName.isNotBlank() }
                            ProfileSectionCard("Ribbons & Friends (${linkedRibbons.size})") {
                                if (linkedRibbons.isEmpty()) {
                                    Text(
                                        if (isSelf) "No ribbons linked yet · Reach 1,000 Charm to link Brother/Bestie ribbons (3,000 Charm + Ring for CP)."
                                        else "No ribbons linked yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                } else {
                                    val pastelColors = listOf(Color(0xFF4C1D48), Color(0xFF1E3A5F), Color(0xFF1E463A))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        linkedRibbons.take(3).forEachIndexed { idx, slot ->
                                            Surface(
                                                color = pastelColors[idx % pastelColors.size],
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(1.dp, Color.White.copy(0.22f)),
                                                modifier = Modifier.weight(1f).clickable { onOpenBff() }
                                            ) {
                                                Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(slot.partnerAvatar.ifBlank { "🤝" }, fontSize = 22.sp)
                                                    Text(slot.partnerName, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                                                        Text("${slot.label} · LV${slot.level}", fontSize = 8.sp, color = Color(0xFF1E1138), fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Guard row (avatars clickable to open that Guard's profile!)
                            ProfileSectionCard("Guard (${effectiveGuards.size})") {
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { onOpenGuard() },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (effectiveGuards.isEmpty()) {
                                            Text("Tap to become #1 Guard", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        } else {
                                            effectiveGuards.take(3).forEach { g ->
                                                Box(modifier = Modifier.clickable { onTapGuard(g) }) {
                                                    UserAvatarCircle(g.senderAvatar, g.senderDpUri, size = 34.dp, borderColor = ChampagneGold)
                                                }
                                            }
                                            effectiveGuards.firstOrNull()?.let { top ->
                                                Text(
                                                    "#1 ${top.senderName} · ${"%,d".format(top.totalCharm)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Text("View Ranking →", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Family & Advanced Room
                            if (target.familyName.isNotBlank()) {
                                ProfileSectionCard("Family") {
                                    Text(
                                        "🏰 ${target.familyName} [${target.familyTag.ifBlank { "ZYRO" }}] · ${target.familyRole.ifBlank { "Member" }} · Lv.${target.familyLevel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (!target.invisibleMode && ownedRooms.isNotEmpty()) {
                                ProfileSectionCard("Advanced Room (${ownedRooms.size})") {
                                    ownedRooms.take(2).forEach { rm ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable { onDismiss(); onOpenRoom(rm) }.padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "${rm.roomDpEmoji} ${rm.title}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text("Join →", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Card List (Top gifters) & Stats
                            ProfileSectionCard("Card List (Top Gifters)") {
                                if (effectiveGuards.isEmpty()) {
                                    Text("Send a gift to appear on this user's top 100 card list.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        effectiveGuards.take(5).forEachIndexed { i, g ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().clickable { onTapGuard(g) },
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    "#${i + 1}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (i == 0) ChampagneGold else TextSecondary
                                                )
                                                UserAvatarCircle(g.senderAvatar, g.senderDpUri, size = 28.dp, borderColor = if (i == 0) ChampagneGold else SubtleBorder, borderWidth = 1.dp)
                                                Text(
                                                    g.senderName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    "${"%,d".format(g.totalCharm)} Charm",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ChampagneGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            ProfileSectionCard("Stats") {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    StatMini("Charm", "${target.charmPoints}")
                                    StatMini("Guards", "${effectiveGuards.size}")
                                    StatMini("Level", "Lv.${target.level}")
                                    StatMini("Rooms", "${ownedRooms.size}")
                                }
                            }
                        }
                    }
                }

                // Bottom fixed action bar with navigationBarsPadding
                Surface(
                    color = Color(0xFF1A1236),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isSelf) {
                            Button(
                                onClick = { onDismiss(); onEditOwnProfile() },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Edit Profile", fontWeight = FontWeight.Bold) }
                        } else {
                            Button(
                                onClick = onSendGift,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899), contentColor = Color.White),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("profile_send_gift_button")
                            ) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Send Gift", maxLines = 1, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onChat,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB), contentColor = Color.White),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("profile_chat_button")
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Chat", maxLines = 1, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            if (!isFriend) {
                                OutlinedButton(
                                    onClick = onAddFriend,
                                    border = BorderStroke(1.2.dp, Color.White.copy(0.65f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("profile_add_friend_button")
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add", maxLines = 1, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onDeleteFriend,
                                    border = BorderStroke(1.2.dp, EmeraldPulse),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPulse),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) { Text("Friends", maxLines = 1, fontSize = 12.sp, color = EmeraldPulse, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }

            }
        }
    }

    if (showGiftWallDetail) {
        GiftWallDetailDialog(
            ownerName = target.shownName,
            charmPoints = target.charmPoints,
            giftWall = effectiveGiftWall,
            errorMessage = giftWallError,
            onDismiss = { showGiftWallDetail = false }
        )
    }

    if (showVipInfoDialog) {
        val displayVipLv = target.vipLevel.coerceAtLeast(1).coerceIn(1, 11)
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showVipInfoDialog = false },
            containerColor = MidnightSurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = ChampagneGold)
                    Text(
                        if (target.isVip) "VIP Level $displayVipLv" else "VIP Status",
                        color = ChampagneGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (target.isVip) "${target.shownName} is an active VIP Lv.$displayVipLv member."
                        else "${target.shownName} does not have an active VIP pass right now.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "VIP1 Red Name · VIP2+ Entry & Bubbles · VIP5+ Gold Name & Broadcast · VIP8+ Shining Name & Exclusive Title · VIP11 Custom Frame",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                if (isSelf && onOpenVip != null) {
                    Button(
                        onClick = { showVipInfoDialog = false; onOpenVip() },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid)
                    ) { Text("Open My VIP", fontWeight = FontWeight.Bold) }
                } else {
                    TextButton(onClick = { showVipInfoDialog = false }) { Text("Close", color = ChampagneGold) }
                }
            },
            dismissButton = {
                if (isSelf && onOpenVip != null) {
                    TextButton(onClick = { showVipInfoDialog = false }) { Text("Close") }
                }
            }
        )
    }

    if (showCharmInfoDialog) {
        val currentLv = charmLevelForPoints(target.charmPoints)
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCharmInfoDialog = false },
            containerColor = MidnightSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CharmBadge3D(level = currentLv, size = 30.dp)
                    Text(
                        if (currentLv > 0) badgeInfo.name else "Charm Level 0",
                        color = ChampagneGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Total Charm: ${"%,d".format(target.charmPoints)}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Star 1 (1k) → Star 2 (4k) → Star 3 (12k)\nDiamond 4 (30k) → Diamond 5 (80k) → Diamond 6 (160k)\nCrown 7 (300k) → Crown 8 (500k) → Crown 9 (1M)\nRoyal Crown 10–12 (2M–6M) → Castle 13–15 → Wing 16–18 → Legend 19–21",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showCharmInfoDialog = false }) { Text("Got it", color = ChampagneGold) }
            }
        )
    }
}

@Composable
private fun ProfileMiniFloatingGiftsOverlay(
    gifts: List<com.example.data.GiftWallEntry>,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "profile_mini_gifts")
    val bob by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val sway by infinite.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )
    val sparkleShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle"
    )

    val centerGift = gifts.getOrNull(0)
    val leftGift = gifts.getOrNull(1)
    val rightGift = gifts.getOrNull(2)

    Box(modifier = modifier) {
        // Subtle drifting golden sparkles / luxury confetti across top hero (non-blocking)
        val sparkSeeds = listOf(0.14f to 0.24f, 0.28f to 0.52f, 0.72f to 0.22f, 0.84f to 0.48f, 0.50f to 0.14f)
        sparkSeeds.forEachIndexed { idx, (fx, fy) ->
            val phase = (sparkleShift + idx * 0.2f) % 1f
            val alpha = kotlin.math.sin(phase * Math.PI).toFloat().coerceIn(0f, 1f) * 0.8f
            Text(
                text = if (idx % 2 == 0) "✨" else "✦",
                color = ChampagneGold,
                fontSize = if (idx % 2 == 0) 13.sp else 11.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = (fx * 320).dp, top = ((fy * 190) - phase * 18f).dp)
                    .alpha(alpha)
            )
        }

        // Flanking mini animated gift (left)
        if (leftGift != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, bottom = 54.dp)
                    .graphicsLayer {
                        translationY = -bob * 1.4f
                        rotationZ = sway * 1.1f
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            Brush.radialGradient(listOf(ChampagneGold.copy(alpha = 0.22f), Color.Transparent)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    RealisticGiftVisual(
                        giftId = leftGift.giftId,
                        giftName = leftGift.giftName,
                        size = 62.dp,
                        accent = ChampagneGold
                    )
                }
            }
        }

        // Flanking mini animated gift (right)
        if (rightGift != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 82.dp)
                    .graphicsLayer {
                        translationY = bob * 1.4f
                        rotationZ = -sway * 1.1f
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            Brush.radialGradient(listOf(RoseQuartz.copy(alpha = 0.22f), Color.Transparent)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    RealisticGiftVisual(
                        giftId = rightGift.giftId,
                        giftName = rightGift.giftName,
                        size = 62.dp,
                        accent = RoseQuartz
                    )
                }
            }
        }

        // Center flagship mini gift floating cleanly near bottom-center of hero banner
        if (centerGift != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 34.dp)
                    .graphicsLayer {
                        translationY = bob * 1.6f
                        rotationZ = sway * 0.55f
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(
                            Brush.radialGradient(listOf(ChampagneGold.copy(alpha = 0.30f), Color.Transparent)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    RealisticGiftVisual(
                        giftId = centerGift.giftId,
                        giftName = centerGift.giftName,
                        size = 78.dp,
                        selected = true,
                        accent = ChampagneGold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        color = VelvetSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
fun GuardScreenDialog(
    targetName: String,
    guards: List<GuardRecord>,
    onProtect: (Long) -> Unit,
    onSendGift: () -> Unit,
    onTapGuard: (GuardRecord) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sorted = remember(guards) { guards.sortedByDescending { it.totalCharm } }
    var showInsufficientGuard by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = Color(0xFF140D2A),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = ChampagneGold)
                        Text("Guard · $targetName", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ChampagneGold)
                    }
                    TextButton(onClick = onDismiss) { Text("Close") }
                }

                // My Guard Protect Card
                Surface(
                    color = MidnightSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🛡️", fontSize = 30.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("My Guard ${guards.size}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Spend 500 Gold to boost protection & gain +500 Guard points.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Button(
                            onClick = {
                                if (guards.isEmpty()) showInsufficientGuard = true
                                else onProtect(500L)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899), contentColor = Color.White),
                            modifier = Modifier.height(48.dp)
                        ) { Text("Protect", fontWeight = FontWeight.Bold) }
                    }
                }

                // WePlay-style Podium Top 3 (#2 Silver left · #1 Gold Crown center · #3 Bronze right) with real circular DPs
                if (sorted.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val order = listOf(1 to sorted.getOrNull(1), 0 to sorted.getOrNull(0), 2 to sorted.getOrNull(2))
                        order.forEach { (rankIdx, rec) ->
                            val isFirst = rankIdx == 0
                            val accent = when (rankIdx) {
                                0 -> Color(0xFFFFD54F)
                                1 -> Color(0xFF7DD3FC)
                                else -> Color(0xFFFDA4AF)
                            }
                            val cardBg = when (rankIdx) {
                                0 -> Brush.verticalGradient(listOf(Color(0xFF5A3B08), Color(0xFF281906)))
                                1 -> Brush.verticalGradient(listOf(Color(0xFF173A5C), Color(0xFF0E1B30)))
                                else -> Brush.verticalGradient(listOf(Color(0xFF4F2230), Color(0xFF24101A)))
                            }
                            val avatarSz = if (isFirst) 56.dp else 46.dp
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(if (isFirst) 2.dp else 1.4.dp, accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (isFirst) 152.dp else 132.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(cardBg)
                                    .let { mod -> if (rec != null) mod.clickable { onTapGuard(rec) } else mod }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        when (rankIdx) { 0 -> "👑 #1"; 1 -> "🥈 #2"; else -> "🥉 #3" },
                                        fontSize = if (isFirst) 12.sp else 11.sp,
                                        color = accent,
                                        fontWeight = FontWeight.Black
                                    )
                                    Box(
                                        modifier = Modifier.size(avatarSz + 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (rec != null) {
                                            UserAvatarCircle(
                                                avatarEmoji = rec.senderAvatar.ifBlank { "✨" },
                                                customDpUri = rec.senderDpUri,
                                                size = avatarSz,
                                                borderColor = accent,
                                                borderWidth = if (isFirst) 2.6.dp else 2.dp
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(avatarSz)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.08f))
                                                    .border(1.2.dp, accent.copy(alpha = 0.45f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("+", color = accent.copy(alpha = 0.7f), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            rec?.senderName ?: "Open",
                                            fontSize = 11.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            if (rec != null) "${"%,d".format(rec.totalCharm)} Guard" else "0 Guard",
                                            fontSize = 10.sp,
                                            color = accent,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Surface(color = VelvetSlate, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Guardian list is empty",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }

                // Remaining list (#4+) with real DP circles + fitted frame + Charm crown/diamond/star badge
                Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sorted.drop(3).forEachIndexed { i, g ->
                        Surface(
                            color = VelvetSlate,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth().clickable { onTapGuard(g) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "${i + 4}",
                                    color = TextMuted,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    modifier = Modifier.width(22.dp),
                                    textAlign = TextAlign.Center
                                )
                                UserAvatarCircle(
                                    avatarEmoji = g.senderAvatar.ifBlank { "✨" },
                                    customDpUri = g.senderDpUri,
                                    size = 38.dp,
                                    borderColor = ElectricCyan.copy(alpha = 0.65f),
                                    borderWidth = 1.6.dp
                                )
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        g.senderName,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (g.totalCharm >= 1_000L) {
                                        CharmBadge3D(level = charmLevelForPoints(g.totalCharm), size = 18.dp)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${"%,d".format(g.totalCharm)}", color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("Guard", color = TextMuted, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onSendGift,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899), contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Send Gift", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showInsufficientGuard) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showInsufficientGuard = false },
            containerColor = MidnightSurface,
            title = { Text("Insufficient Guard", fontWeight = FontWeight.Bold, color = Color.White) },
            text = {
                Text(
                    "Insufficient Guard, you can increase the Guard by sending gifts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showInsufficientGuard = false
                        onSendGift()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                    modifier = Modifier.testTag("insufficient_guard_send_gifts")
                ) { Text("Send Gifts", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showInsufficientGuard = false }) { Text("Cancel") }
            }
        )
    }
}
