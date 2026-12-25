package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import coil.compose.AsyncImage
import com.example.data.RoomPhotoEncoder
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import com.example.ui.theme.StarYellowContainer
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate

/**
 * Bright yellow Star badge (⭐ Star 1, 🌟 Star 2, 💫 Star 3, 💎 Diamond 4...) shown next to profile name & Charm points.
 */
@Composable
fun StarBadgePill(
    chancePoints: Long,
    showCharmPoints: Boolean = true,
    modifier: Modifier = Modifier
) {
    val hasStar = chancePoints >= 1_000L
    val badge = ZyroCatalog.badgeForChance(chancePoints)
    val charmLv = charmLevelForPoints(chancePoints)
    val family = charmBadgeFamilyForLevel(charmLv)
    val borderTint = when {
        !hasStar -> Color(0xFF38BDF8).copy(alpha = 0.65f)
        family == CharmBadgeFamily.DIAMOND -> Color(0xFF0284C7)
        family == CharmBadgeFamily.ROYAL_CROWN -> Color(0xFF9333EA)
        family == CharmBadgeFamily.CASTLE_CROWN -> Color(0xFFDC2626)
        family == CharmBadgeFamily.WING_CROWN -> Color(0xFF059669)
        family == CharmBadgeFamily.LEGEND_EMBLEM -> Color(0xFFE11D48)
        else -> StarYellow
    }
    val bgTint = when {
        !hasStar -> Color(0xFF0C2D48)
        family == CharmBadgeFamily.DIAMOND -> Color(0xFF0C2D48)
        family == CharmBadgeFamily.ROYAL_CROWN -> Color(0xFF2E1065)
        family == CharmBadgeFamily.CASTLE_CROWN -> Color(0xFF450A0A)
        family == CharmBadgeFamily.WING_CROWN -> Color(0xFF064E3B)
        family == CharmBadgeFamily.LEGEND_EMBLEM -> Color(0xFF4C0519)
        else -> Color(0xFF3E2B07)
    }
    val labelTint = when {
        !hasStar -> Color(0xFF7DD3FC)
        family == CharmBadgeFamily.DIAMOND -> Color(0xFF7DD3FC)
        family == CharmBadgeFamily.ROYAL_CROWN -> Color(0xFFD8B4FE)
        family == CharmBadgeFamily.CASTLE_CROWN -> Color(0xFFFCA5A5)
        family == CharmBadgeFamily.WING_CROWN -> Color(0xFF6EE7B7)
        family == CharmBadgeFamily.LEGEND_EMBLEM -> Color(0xFFFDA4AF)
        else -> Color(0xFFFDE68A)
    }
    Surface(
        color = bgTint,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.2.dp, borderTint),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            CharmBadge3D(
                level = charmLv,
                size = 20.dp
            )
            if (hasStar) {
                Text(
                    text = badge.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelTint,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            if (showCharmPoints) {
                Text(
                    text = if (hasStar) "· ${"%,d".format(chancePoints)}" else "${"%,d".format(chancePoints)} Charm",
                    style = MaterialTheme.typography.labelSmall,
                    color = labelTint.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

private val dpBitmapLruCache = android.util.LruCache<String, androidx.compose.ui.graphics.ImageBitmap>(48)

internal fun decodeDataUrlBitmapCached(dataUrl: String): androidx.compose.ui.graphics.ImageBitmap? {
    if (!dataUrl.startsWith("data:image", ignoreCase = true)) return null
    val cacheKey = if (dataUrl.length <= 256) dataUrl else "${dataUrl.length}:${dataUrl.hashCode()}:${dataUrl.takeLast(32)}"
    dpBitmapLruCache.get(cacheKey)?.let { return it }
    val commaIdx = dataUrl.indexOf(',')
    val b64 = if (commaIdx >= 0) dataUrl.substring(commaIdx + 1) else ""
    if (b64.isBlank()) return null
    val bmp = RoomPhotoEncoder.decodeBase64ToBitmap(b64)?.asImageBitmap() ?: return null
    dpBitmapLruCache.put(cacheKey, bmp)
    return bmp
}

/**
 * Reusable circular avatar rendering either a selected Photo Picker DP URI, compressed Base64 data URI, or the emoji avatar.
 */
@Composable
fun UserAvatarCircle(
    avatarEmoji: String,
    customDpUri: String,
    size: Dp = 64.dp,
    borderColor: Color = ChampagneGold,
    borderWidth: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    val decodedDataBitmap = remember(customDpUri) {
        decodeDataUrlBitmapCached(customDpUri)
    }
    var asyncLoadFailed by remember(customDpUri) { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(VipStyleSystem.LightSurfacePearl)
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            decodedDataBitmap != null -> {
                Image(
                    bitmap = decodedDataBitmap,
                    contentDescription = "User profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            customDpUri.isNotBlank() && !customDpUri.startsWith("data:", ignoreCase = true) && !asyncLoadFailed -> {
                AsyncImage(
                    model = Uri.parse(customDpUri),
                    contentDescription = "User profile photo",
                    contentScale = ContentScale.Crop,
                    onError = { asyncLoadFailed = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Text(avatarEmoji.ifBlank { "✨" }, fontSize = (size.value * 0.48f).sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileDialog(
    account: UserAccount,
    onDismiss: () -> Unit,
    onSave: (name: String, style: String, avatar: String, bio: String, gender: String, country: String, customDpUri: String) -> Unit
) {
    var name by remember { mutableStateOf(account.displayName) }
    var bio by remember { mutableStateOf(account.bio) }
    var style by remember { mutableStateOf(account.styledNameStyle) }
    var avatar by remember { mutableStateOf(account.avatarEmoji) }
    var gender by remember { mutableStateOf(account.gender.ifBlank { "Unspecified" }) }
    var country by remember { mutableStateOf(account.country.ifBlank { "Pakistan" }) }
    var customDpUri by remember { mutableStateOf(account.customDpUri) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }

    pendingCropUri?.let { cropUri ->
        CropDpDialog(
            sourceUri = cropUri,
            onCancel = { pendingCropUri = null },
            onConfirmDataUrl = { dataUrl ->
                pendingCropUri = null
                com.example.data.ZyroMediaPrefs.savePermanentProfileDp(context, account.userId, dataUrl)
                customDpUri = dataUrl
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Customize Profile", color = TextPrimary, fontWeight = FontWeight.Bold)
                StarBadgePill(account.chancePoints, showCharmPoints = false)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatarCircle(avatarEmoji = avatar, customDpUri = customDpUri, size = 64.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.height(48.dp).testTag("pick_profile_photo_button")
                        ) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = "Pick DP photo", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose DP Photo")
                        }
                        if (customDpUri.isNotBlank()) {
                            TextButton(onClick = {
                                customDpUri = ""
                                com.example.data.ZyroMediaPrefs.savePermanentProfileDp(context, account.userId, "")
                            }) {
                                Text("Use Emoji Avatar Instead", color = RoseQuartz)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                )

                Text("Gender", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ZyroCatalog.genderChoices.forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                    }
                }

                Text("Region", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ZyroCatalog.countryChoices.forEach { c ->
                        FilterChip(selected = country == c, onClick = { country = c }, label = { Text(c) })
                    }
                }

                Text("Avatar Emoji", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ZyroCatalog.avatarChoices.forEach { em ->
                        val active = avatar == em && customDpUri.isBlank()
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (active) GoldContainer else VelvetSlate)
                                .border(if (active) 2.dp else 1.dp, if (active) ChampagneGold else SubtleBorder, CircleShape)
                                .clickable {
                                    avatar = em
                                    customDpUri = ""
                                },
                            contentAlignment = Alignment.Center
                        ) { Text(em, fontSize = 22.sp) }
                    }
                }

                Text("Stylish Name Format", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ZyroCatalog.stylishNameStyles.forEach { (key, label) ->
                        FilterChip(selected = style == key, onClick = { style = key }, label = { Text(label) })
                    }
                }

                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 240) bio = it },
                    label = { Text("Bio") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name.trim().ifBlank { account.displayName }, style, avatar, bio, gender, country, customDpUri)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
                modifier = Modifier.testTag("save_profile_button")
            ) { Text("Save Profile") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun BackpackDialog(
    account: UserAccount,
    room: RoomDoc? = null,
    isVerifiedOwner: Boolean = false,
    onDismiss: () -> Unit,
    onUseRedPacket: (String, Int) -> Unit = { _, _ -> },
    onUseFreeGift: (String) -> Unit = {},
    onUseDoubleCard: () -> Unit = {},
    onEquipFrame: (String) -> Unit = {},
    onUnequipFrame: () -> Unit = {},
    onEquipEntrance: (String) -> Unit = {},
    onUnequipEntrance: () -> Unit = {},
    onEquipSeat: (String) -> Unit = {},
    onUnequipSeat: () -> Unit = {},
    onEquipBubble: (String) -> Unit = {},
    onUnequipBubble: () -> Unit = {},
    onOpenStore: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val nowMs = System.currentTimeMillis()
    val bag = remember(account.backpackEntries) { ZyroCatalog.parseBackpack(account.backpackEntries) }
    val freeBag = remember(account.freeGiftEntries) { ZyroCatalog.parseBackpack(account.freeGiftEntries) }
    val serverFrameExpiries = remember(account.backpackEntries) {
        com.example.data.ZyroDomainRules.parseFrameExpiries(account.backpackEntries)
    }
    val localExpiryMap = remember(account.userId, account.ownedItemIds, account.backpackEntries) {
        com.example.data.ZyroMediaPrefs.getShopExpiryMap(context, account.userId, nowMs)
    }

    // Active (non-expired) frames: Permanent ZYRO Owner VIP frame + unexpired timed shop frames
    data class BagFrameEntry(val id: String, val name: String, val expiresAtMs: Long, val isOwnerExclusive: Boolean)
    val ownedActiveFrames = remember(account.ownedItemIds, serverFrameExpiries, localExpiryMap, isVerifiedOwner) {
        val list = mutableListOf<BagFrameEntry>()
        val ownerFrameId = com.example.data.ZyroDomainRules.ZYRO_OWNER_FRAME_ID
        if (isVerifiedOwner || ownerFrameId in account.ownedItemIds) {
            list.add(
                BagFrameEntry(
                    id = ownerFrameId,
                    name = com.example.data.ZyroDomainRules.ZYRO_OWNER_FRAME_NAME,
                    expiresAtMs = Long.MAX_VALUE,
                    isOwnerExclusive = true
                )
            )
        }
        val frameIds = (account.ownedItemIds + serverFrameExpiries.keys + localExpiryMap.keys)
            .distinct()
            .filter { it != ownerFrameId && (it.startsWith("frm_") || it.startsWith("ff_") || it.startsWith("zw_frame_")) }
        frameIds.forEach { fid ->
            val exp = serverFrameExpiries[fid] ?: localExpiryMap[fid] ?: 0L
            // Auto-hide strictly once expired; legacy un-timed non-owner frames show default timed label until equipped
            if (exp == 0L || (exp > nowMs && exp != Long.MAX_VALUE)) {
                val shopName = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == fid }?.name
                    ?: ZyroCatalog.backpackCatalog[fid]?.name
                    ?: fid.replace('_', ' ').uppercase()
                val displayExp = if (exp <= 0L || exp == Long.MAX_VALUE) {
                    nowMs + com.example.data.ZyroDomainRules.DEFAULT_TIMED_FRAME_DAYS * 24L * 60L * 60L * 1000L
                } else exp
                list.add(BagFrameEntry(fid, shopName, displayExp, false))
            }
        }
        list
    }

    // Owned entrance effects (PDF Section 25C + Permanent Owner Royal Entrance)
    data class BagEntranceEntry(val id: String, val name: String, val emoji: String, val sourceLabel: String, val description: String, val expiresAtMs: Long)
    val ownedEntrances = remember(account.ownedItemIds, serverFrameExpiries, localExpiryMap, account.equippedEntranceId, isVerifiedOwner) {
        val ownerEntId = com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_ID
        val list = mutableListOf<BagEntranceEntry>()
        if (isVerifiedOwner || ownerEntId in account.ownedItemIds) {
            list.add(
                BagEntranceEntry(
                    id = ownerEntId,
                    name = com.example.data.ZyroDomainRules.ZYRO_OWNER_ENTRANCE_NAME,
                    emoji = "👑",
                    sourceLabel = "Owner Exclusive · Permanent",
                    description = "Massive full-screen Private Jet & Crown VIP room arrival animation.",
                    expiresAtMs = Long.MAX_VALUE
                )
            )
        }
        val ids = (account.ownedItemIds + listOfNotNull(account.equippedEntranceId.takeIf { it.isNotBlank() }))
            .distinct()
            .filter { it != ownerEntId && it.startsWith("ent_") }
        ids.forEach { eid ->
            val exp = serverFrameExpiries[eid] ?: localExpiryMap[eid] ?: 0L
            if (exp != 0L && exp != Long.MAX_VALUE && exp <= nowMs) return@forEach
            val shopEntry = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == eid }
            list.add(
                BagEntranceEntry(
                    id = eid,
                    name = shopEntry?.name ?: eid.replace('_', ' ').uppercase(),
                    emoji = shopEntry?.emoji ?: "✨",
                    sourceLabel = shopEntry?.priceLabel ?: "Owned",
                    description = shopEntry?.description ?: "Room entrance arrival effect.",
                    expiresAtMs = if (exp <= 0L) Long.MAX_VALUE else exp
                )
            )
        }
        list
    }

    // Owned seat effects (+ Permanent Owner Royal Throne)
    val ownedSeats = remember(account.ownedItemIds, serverFrameExpiries, localExpiryMap, account.equippedSeatId, isVerifiedOwner) {
        val ownerSeatId = com.example.data.ZyroDomainRules.ZYRO_OWNER_SEAT_ID
        val list = mutableListOf<BagEntranceEntry>()
        if (isVerifiedOwner || ownerSeatId in account.ownedItemIds) {
            list.add(
                BagEntranceEntry(
                    id = ownerSeatId,
                    name = com.example.data.ZyroDomainRules.ZYRO_OWNER_SEAT_NAME,
                    emoji = "👑",
                    sourceLabel = "Owner Exclusive · Permanent",
                    description = "Sovereign crimson-gold throne & glowing halo beneath your voice mic seat.",
                    expiresAtMs = Long.MAX_VALUE
                )
            )
        }
        val ids = (account.ownedItemIds + listOfNotNull(account.equippedSeatId.takeIf { it.isNotBlank() }))
            .distinct()
            .filter { it != ownerSeatId && it.startsWith("seat_") }
        ids.forEach { sid ->
            val exp = serverFrameExpiries[sid] ?: localExpiryMap[sid] ?: 0L
            if (exp != 0L && exp != Long.MAX_VALUE && exp <= nowMs) return@forEach
            val shopEntry = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == sid }
            list.add(
                BagEntranceEntry(
                    id = sid,
                    name = shopEntry?.name ?: sid.replace('_', ' ').uppercase(),
                    emoji = shopEntry?.emoji ?: "✨",
                    sourceLabel = shopEntry?.priceLabel ?: "Owned",
                    description = shopEntry?.description ?: "Voice seat visual effect.",
                    expiresAtMs = if (exp <= 0L) Long.MAX_VALUE else exp
                )
            )
        }
        list
    }

    // Owned chat bubbles (DM & Room) — users can equip or turn off anytime
    val ownedBubbles = remember(account.ownedItemIds, serverFrameExpiries, localExpiryMap, account.equippedBubbleId) {
        val list = mutableListOf<BagEntranceEntry>()
        val ids = (account.ownedItemIds + listOfNotNull(account.equippedBubbleId.takeIf { it.isNotBlank() }))
            .distinct()
            .filter { it.startsWith("bub_") || it.startsWith("rb_") || it.startsWith("vip_bub_") }
        ids.forEach { bid ->
            val exp = serverFrameExpiries[bid] ?: localExpiryMap[bid] ?: 0L
            if (exp != 0L && exp != Long.MAX_VALUE && exp <= nowMs) return@forEach
            val shopEntry = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == bid }
            val bStyle = resolveChatBubbleStyle(bid)
            list.add(
                BagEntranceEntry(
                    id = bid,
                    name = shopEntry?.name ?: bStyle.label.ifBlank { bid.replace('_', ' ').uppercase() },
                    emoji = shopEntry?.emoji ?: bStyle.badgeIcon.ifBlank { "💬" },
                    sourceLabel = shopEntry?.section ?: "Chat Bubble",
                    description = shopEntry?.description ?: "Styled chat bubble shown on your DM messages.",
                    expiresAtMs = if (exp <= 0L) Long.MAX_VALUE else exp
                )
            )
        }
        list
    }

    // Purchased rings stored in backpack + outgoing pending CP requests (Part 7 #24)
    val cpRepo = remember(context) { com.example.data.Parts678Repository(context) }
    val outgoingCpRequests by cpRepo.observeOutgoingCpRequests(account.userId).collectAsState(initial = emptyList())
    val pendingRingIds = remember(outgoingCpRequests) {
        outgoingCpRequests.filter { it.kind == "CP_REQUEST" && it.status == "PENDING" }.map { it.ringItemId }.toSet()
    }
    var ringToSend by remember { mutableStateOf<com.example.data.ShopCatalogEntry?>(null) }
    var tokenToSend by remember { mutableStateOf<com.example.data.ShopCatalogEntry?>(null) }

    val ownedRings = remember(bag) {
        bag.entries.mapNotNull { (k, qty) ->
            if (k.startsWith(com.example.data.ZyroDomainRules.SHOP_RING_PREFIX)) {
                val rid = k.removePrefix(com.example.data.ZyroDomainRules.SHOP_RING_PREFIX)
                val item = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == rid }
                item?.let { it to qty }
            } else null
        }
    }

    val ownedTokens = remember(bag) {
        bag.entries.mapNotNull { (k, qty) ->
            if (k.startsWith(com.example.data.ZyroDomainRules.SHOP_TOKEN_PREFIX)) {
                val tid = k.removePrefix(com.example.data.ZyroDomainRules.SHOP_TOKEN_PREFIX)
                val item = com.example.data.SocialCatalog.shopItems.firstOrNull { it.id == tid }
                item?.let { it to qty }
            } else null
        }
    }

    val consumableEntries = remember(bag) {
        bag.filterKeys {
            it in ZyroCatalog.backpackCatalog.keys && !it.startsWith(com.example.data.ZyroDomainRules.FRAME_EXPIRY_PREFIX)
        }
    }

    var bagTab by remember {
        mutableStateOf(
            when {
                ownedTokens.isNotEmpty() && consumableEntries.isEmpty() -> "RIBBONS"
                ownedActiveFrames.isNotEmpty() && consumableEntries.isEmpty() -> "FRAMES"
                else -> "ITEMS"
            }
        )
    }
    var pendingGlobalPacketId by remember { mutableStateOf<String?>(null) }
    var selectedTimerSec by remember { mutableStateOf(60) }
    var sheetEntered by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { sheetEntered = true }

    data class BagDetailModel(
        val id: String,
        val kind: String, // FRAME, RING, FREE_GIFT, RED_PACKET, BOOST_CARD, OTHER
        val name: String,
        val description: String,
        val qty: Int,
        val remainingLabel: String,
        val isOwnerExclusive: Boolean = false,
        val isEquipped: Boolean = false,
        val ringEntry: com.example.data.ShopCatalogEntry? = null,
        val redPacketValue: Long = 0L
    )
    var selectedDetail by remember { mutableStateOf<BagDetailModel?>(null) }

    val boostRemainingMin = remember(account.doublePointsUntilMs) {
        val diff = account.doublePointsUntilMs - System.currentTimeMillis()
        if (diff > 0L) (diff / 60_000L) + 1L else 0L
    }

    val totalBadgeCount = ownedActiveFrames.size + ownedEntrances.size + ownedSeats.size + ownedBubbles.size + ownedRings.size + ownedTokens.size + freeBag.values.sum() + consumableEntries.values.sum()

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        androidx.activity.compose.BackHandler(onBack = onDismiss)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = sheetEntered,
                enter = androidx.compose.animation.slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = androidx.compose.animation.core.spring(
                        dampingRatio = 0.84f,
                        stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                    )
                ) + androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { it }) + androidx.compose.animation.fadeOut()
            ) {
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(540.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(Color(0xFF231343), Color(0xFF130B29), Color(0xFF0A0618))
                            )
                        )
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .testTag("vip_backpack_bottom_sheet")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(44.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(ChampagneGold.copy(alpha = 0.6f))
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.me_backpack_vip_icon),
                                contentDescription = "VIP Backpack",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.2.dp, ChampagneGold, RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "VIP Backpack",
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp
                                )
                                Text(
                                    if (totalBadgeCount == 0) "Backpack khali hai"
                                    else "$totalBadgeCount Items · Tap any item for detail & Equip/Use",
                                    color = Color(0xFFCBBCE8),
                                    fontSize = 11.sp
                                )
                            }
                            Surface(
                                color = Color(0xFF2B1854),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { onDismiss() }
                                    .testTag("vip_backpack_close_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("✕", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .background(Color(0xFF1A0F36), RoundedCornerShape(50))
                                .border(1.dp, ChampagneGold.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                "ITEMS" to "Items",
                                "FRAMES" to "Frames",
                                "BUBBLES" to "Bubbles",
                                "ENTRANCES" to "Entries",
                                "RINGS" to "Rings",
                                "RIBBONS" to "Ribbons",
                                "GIFTS" to "Gifts"
                            ).forEach { (key, label) ->
                                val count = when (key) {
                                    "FRAMES" -> ownedActiveFrames.size
                                    "BUBBLES" -> ownedBubbles.size
                                    "ENTRANCES" -> ownedEntrances.size
                                    "RINGS" -> ownedRings.size
                                    "RIBBONS" -> ownedTokens.size
                                    "GIFTS" -> freeBag.values.sum()
                                    else -> consumableEntries.values.sum()
                                }
                                val active = bagTab == key
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (active) androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                listOf(Color(0xFFF59E0B), ChampagneGold)
                                            ) else androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                listOf(Color.Transparent, Color.Transparent)
                                            )
                                        )
                                        .clickable { bagTab = key }
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                        .testTag("backpack_tab_${key.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        if (count > 0) "$label ($count)" else label,
                                        color = if (active) Color(0xFF190E30) else Color.White.copy(alpha = 0.78f),
                                        fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (boostRemainingMin > 0L && bagTab == "ITEMS") {
                                Surface(
                                    color = GoldContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ChampagneGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "⚡ 2× Room Points Active! ($boostRemainingMin min remaining)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampagneGold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            val emptyTabBox: @Composable (String) -> Unit = { hint ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp, horizontal = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        androidx.compose.foundation.Image(
                                            painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.me_backpack_vip_icon),
                                            contentDescription = "Empty Backpack",
                                            contentScale = ContentScale.Crop,
                                            alpha = 0.55f,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                        )
                                        Text(
                                            "Backpack khali hai",
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            hint,
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }

                            when (bagTab) {
                                "FRAMES" -> {
                                    if (ownedActiveFrames.isEmpty()) {
                                        emptyTabBox("Shop se koi frame kharidein ya Owner se VIP frame hasil karein.")
                                    } else {
                                        ownedActiveFrames.chunked(2).forEach { rowFrames ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowFrames.forEach { frame ->
                                                    val equipped = account.equippedFrameId == frame.id
                                                    val remainingLabel = if (frame.isOwnerExclusive) "Permanent"
                                                        else com.example.data.ZyroMediaPrefs.formatRemainingLabel(frame.expiresAtMs, nowMs)
                                                    val accent = when {
                                                        frame.isOwnerExclusive -> ChampagneGold
                                                        equipped -> EmeraldPulse
                                                        else -> ElectricCyan
                                                    }
                                                    Surface(
                                                        color = Color.Transparent,
                                                        shape = RoundedCornerShape(20.dp),
                                                        border = BorderStroke(
                                                            if (frame.isOwnerExclusive || equipped) 1.6.dp else 1.dp,
                                                            accent.copy(alpha = 0.8f)
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(20.dp))
                                                            .background(
                                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                                    if (frame.isOwnerExclusive) listOf(Color(0xFF3E260A), Color(0xFF1A1026))
                                                                    else listOf(Color(0xFF24164A), Color(0xFF120A28))
                                                                )
                                                            )
                                                            .clickable {
                                                                selectedDetail = BagDetailModel(
                                                                    id = frame.id,
                                                                    kind = "FRAME",
                                                                    name = frame.name,
                                                                    description = if (frame.isOwnerExclusive)
                                                                        "Exclusive permanent VIP frame for Owner ID. Visible on Profile, Room Seats, and Room Chat."
                                                                    else "Equipped avatar frame visible on your Profile, Room Seats, and Room Chat.",
                                                                    qty = 1,
                                                                    remainingLabel = remainingLabel,
                                                                    isOwnerExclusive = frame.isOwnerExclusive,
                                                                    isEquipped = equipped
                                                                )
                                                            }
                                                            .testTag("backpack_frame_${frame.id}")
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Surface(
                                                                    color = accent.copy(alpha = 0.2f),
                                                                    shape = RoundedCornerShape(50),
                                                                    border = BorderStroke(0.6.dp, accent.copy(alpha = 0.65f))
                                                                ) {
                                                                    Text(
                                                                        if (frame.isOwnerExclusive) "OWNER VIP" else if (equipped) "WORN" else "FRAME",
                                                                        color = accent,
                                                                        fontSize = 8.sp,
                                                                        fontWeight = FontWeight.Black,
                                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                    )
                                                                }
                                                                Text("×1", color = ChampagneGold, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                                            }
                                                            Box(
                                                                modifier = Modifier.size(80.dp),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                UserAvatarCircle(
                                                                    avatarEmoji = account.avatarEmoji,
                                                                    customDpUri = account.customDpUri,
                                                                    size = 42.dp,
                                                                    borderColor = accent,
                                                                    borderWidth = 1.5.dp
                                                                )
                                                                SeatFrameOverlay(
                                                                    style = resolveFrameVisualStyle(frame.id, crown = false, isVip = false, isAdminOrCoLeader = false),
                                                                    size = 42.dp
                                                                )
                                                            }
                                                            Text(
                                                                frame.name,
                                                                color = if (frame.isOwnerExclusive) ChampagneGold else Color.White,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 11.5.sp,
                                                                maxLines = 1,
                                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                remainingLabel,
                                                                color = if (frame.isOwnerExclusive) ChampagneGold else ElectricCyan,
                                                                fontSize = 9.5.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                }
                                                if (rowFrames.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                "ENTRANCES" -> {
                                    if (ownedEntrances.isEmpty()) {
                                        emptyTabBox("Shop → Voice Room ya Events/Family se jo Entrance Effects milein wo yahan equip honge.")
                                    } else {
                                        ownedEntrances.chunked(2).forEach { rowEntries ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowEntries.forEach { ent ->
                                                    val equipped = account.equippedEntranceId == ent.id
                                                    val remainingLabel = if (ent.expiresAtMs == Long.MAX_VALUE) "Owned" else com.example.data.ZyroMediaPrefs.formatRemainingLabel(ent.expiresAtMs, nowMs)
                                                    val accent = if (equipped) EmeraldPulse else ElectricCyan
                                                    Surface(
                                                        color = Color.Transparent,
                                                        shape = RoundedCornerShape(20.dp),
                                                        border = BorderStroke(if (equipped) 1.6.dp else 1.dp, accent.copy(alpha = if (equipped) 0.95f else 0.55f)),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(20.dp))
                                                            .background(
                                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                                    listOf(Color(0xFF281648), Color(0xFF120B26))
                                                                )
                                                            )
                                                            .clickable {
                                                                selectedDetail = BagDetailModel(
                                                                    id = ent.id,
                                                                    kind = "ENTRANCE",
                                                                    name = ent.name,
                                                                    description = "${ent.description}\nSource: ${ent.sourceLabel}",
                                                                    qty = 1,
                                                                    remainingLabel = remainingLabel,
                                                                    isEquipped = equipped
                                                                )
                                                            }
                                                            .testTag("backpack_entrance_${ent.id}")
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Surface(
                                                                    color = accent.copy(alpha = 0.2f),
                                                                    shape = RoundedCornerShape(50),
                                                                    border = BorderStroke(0.6.dp, accent.copy(alpha = 0.65f))
                                                                ) {
                                                                    Text(
                                                                        if (equipped) "ACTIVE" else "ENTRY FX",
                                                                        color = accent,
                                                                        fontSize = 8.sp,
                                                                        fontWeight = FontWeight.Black,
                                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                    )
                                                                }
                                                                Text("×1", color = ChampagneGold, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                                            }
                                                            Text(ent.emoji, fontSize = 34.sp)
                                                            Text(
                                                                ent.name,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 11.sp,
                                                                maxLines = 1,
                                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                            )
                                                            Text(remainingLabel, color = accent, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                                if (rowEntries.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                    if (ownedSeats.isNotEmpty()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            "Seat Effects & Thrones (${ownedSeats.size})",
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp
                                        )
                                        ownedSeats.chunked(2).forEach { rowSeats ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowSeats.forEach { st ->
                                                    val equipped = account.equippedSeatId == st.id
                                                    val remainingLabel = if (st.expiresAtMs == Long.MAX_VALUE) "Permanent" else com.example.data.ZyroMediaPrefs.formatRemainingLabel(st.expiresAtMs, nowMs)
                                                    val accent = if (equipped) EmeraldPulse else ChampagneGold
                                                    Surface(
                                                        color = Color.Transparent,
                                                        shape = RoundedCornerShape(20.dp),
                                                        border = BorderStroke(if (equipped) 1.6.dp else 1.dp, accent.copy(alpha = if (equipped) 0.95f else 0.55f)),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(20.dp))
                                                            .background(
                                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                                    listOf(Color(0xFF331B4D), Color(0xFF120B26))
                                                                )
                                                            )
                                                            .clickable {
                                                                selectedDetail = BagDetailModel(
                                                                    id = st.id,
                                                                    kind = "SEAT",
                                                                    name = st.name,
                                                                    description = "${st.description}\nSource: ${st.sourceLabel}",
                                                                    qty = 1,
                                                                    remainingLabel = remainingLabel,
                                                                    isEquipped = equipped,
                                                                    isOwnerExclusive = st.id == com.example.data.ZyroDomainRules.ZYRO_OWNER_SEAT_ID
                                                                )
                                                            }
                                                            .testTag("backpack_seat_${st.id}")
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Box(modifier = Modifier.size(60.dp), contentAlignment = Alignment.Center) {
                                                                SeatEffectAuraCanvas(seatId = st.id, avatarSize = 36.dp)
                                                                UserAvatarCircle(
                                                                    avatarEmoji = account.avatarEmoji,
                                                                    customDpUri = account.customDpUri,
                                                                    size = 34.dp,
                                                                    borderColor = accent,
                                                                    borderWidth = 1.2.dp
                                                                )
                                                            }
                                                            Text(
                                                                st.name,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 11.sp,
                                                                maxLines = 1,
                                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                            )
                                                            Text(if (equipped) "ACTIVE · $remainingLabel" else remainingLabel, color = accent, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                                if (rowSeats.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                "BUBBLES" -> {
                                    if (ownedBubbles.isEmpty()) {
                                        emptyTabBox("Shop → Chat Bubbles se koi bubble kharidein. Purchase par auto-equip ho jata hai aur yahan se off bhi kar sakte hain.")
                                    } else {
                                        ownedBubbles.chunked(2).forEach { rowBubbles ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowBubbles.forEach { bub ->
                                                    val equipped = account.equippedBubbleId == bub.id
                                                    val bStyle = remember(bub.id) { resolveChatBubbleStyle(bub.id) }
                                                    val bShape = RoundedCornerShape(topStart = 5.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 14.dp)
                                                    val accent = if (equipped) EmeraldPulse else ElectricCyan
                                                    Surface(
                                                        color = Color.Transparent,
                                                        shape = RoundedCornerShape(20.dp),
                                                        border = BorderStroke(if (equipped) 1.6.dp else 1.dp, accent.copy(alpha = 0.8f)),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(20.dp))
                                                            .background(
                                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                                    listOf(Color(0xFF24164A), Color(0xFF120A28))
                                                                )
                                                            )
                                                            .clickable {
                                                                selectedDetail = BagDetailModel(
                                                                    id = bub.id,
                                                                    kind = "BUBBLE",
                                                                    name = bub.name,
                                                                    description = bub.description,
                                                                    qty = 1,
                                                                    remainingLabel = if (equipped) "Active" else "Owned",
                                                                    isEquipped = equipped
                                                                )
                                                            }
                                                            .testTag("backpack_bubble_${bub.id}")
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(bShape)
                                                                    .background(bStyle.bgBrush)
                                                                    .border(1.2.dp, bStyle.borderColor, bShape)
                                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    if (bStyle.badgeIcon.isNotBlank()) Text(bStyle.badgeIcon, fontSize = 11.sp)
                                                                    Text("Hello!", color = bStyle.textColor, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                                                }
                                                            }
                                                            Text(
                                                                bub.name,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 11.sp,
                                                                maxLines = 1,
                                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                            )
                                                            Button(
                                                                onClick = {
                                                                    if (equipped) onUnequipBubble() else onEquipBubble(bub.id)
                                                                },
                                                                colors = ButtonDefaults.buttonColors(
                                                                    containerColor = if (equipped) RoseQuartz else ChampagneGold,
                                                                    contentColor = if (equipped) Color.White else Color(0xFF140D24)
                                                                ),
                                                                shape = RoundedCornerShape(50),
                                                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                                                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("backpack_bubble_toggle_${bub.id}")
                                                            ) {
                                                                Text(if (equipped) "Turn Off" else "Equip", fontSize = 10.5.sp, fontWeight = FontWeight.Black)
                                                            }
                                                        }
                                                    }
                                                }
                                                if (rowBubbles.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                "RINGS", "RIBBONS" -> {
                                    val isRibbonTab = bagTab == "RIBBONS"
                                    val shownEntries = (if (isRibbonTab) ownedTokens.map { Triple("RIBBON", it.first, it.second) }
                                    else ownedRings.map { Triple("RING", it.first, it.second) }).distinctBy { it.second.id }
                                    if (shownEntries.isEmpty()) {
                                        emptyTabBox(
                                            if (isRibbonTab) "Shop → Relationship → Tokens & Ribbons se jo Ribbon kharidein wo yahan dikhegi."
                                            else "Shop → Relationship → Wedding / Single's Ring se jo Ring kharidein wo yahan dikhegi."
                                        )
                                    } else {
                                        shownEntries.chunked(2).forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowItems.forEach { (itemKind, entry, qty) ->
                                                    val isRibbon = itemKind == "RIBBON"
                                                    val isPendingRing = !isRibbon && entry.id in pendingRingIds
                                                    Surface(
                                                        color = Color.Transparent,
                                                        shape = RoundedCornerShape(20.dp),
                                                        border = BorderStroke(
                                                            1.dp,
                                                            when {
                                                                isPendingRing -> ChampagneGold
                                                                isRibbon -> ElectricCyan.copy(alpha = 0.75f)
                                                                else -> RoseQuartz.copy(alpha = 0.7f)
                                                            }
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(20.dp))
                                                            .background(
                                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                                    listOf(if (isRibbon) Color(0xFF1A2454) else Color(0xFF35143D), Color(0xFF130B28))
                                                                )
                                                            )
                                                            .clickable {
                                                                selectedDetail = BagDetailModel(
                                                                    id = entry.id,
                                                                    kind = itemKind,
                                                                    name = entry.name,
                                                                    description = when {
                                                                        isRibbon -> "Tap Use to select any friend with 1,000+ Guard Charm and send a Ribbon request!"
                                                                        isPendingRing -> "Pending — waiting for partner to Accept or Reject. Cannot be sent to anyone else right now."
                                                                        else -> entry.description.ifBlank { "Tap Use to send a CP request to an eligible friend (3,000+ Guard points)." }
                                                                    },
                                                                    qty = qty,
                                                                    remainingLabel = if (isPendingRing) "Pending" else "Permanent",
                                                                    ringEntry = entry
                                                                )
                                                            }
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            CinematicShopItemVisual(item = entry, size = 68.dp)
                                                            Text(
                                                                entry.name,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 12.sp,
                                                                maxLines = 1,
                                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                when {
                                                                    isPendingRing -> "Pending"
                                                                    isRibbon -> "🎀 ×$qty · Ribbon"
                                                                    else -> "×$qty · Ready"
                                                                },
                                                                color = when {
                                                                    isPendingRing -> ChampagneGold
                                                                    isRibbon -> ElectricCyan
                                                                    else -> EmeraldPulse
                                                                },
                                                                fontSize = 9.5.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                            Button(
                                                                enabled = !isPendingRing,
                                                                onClick = {
                                                                    if (isRibbon) tokenToSend = entry else ringToSend = entry
                                                                },
                                                                colors = ButtonDefaults.buttonColors(
                                                                    containerColor = if (isRibbon) ElectricCyan else ChampagneGold,
                                                                    contentColor = Color(0xFF0A1426)
                                                                ),
                                                                shape = RoundedCornerShape(50),
                                                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                                                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("backpack_quick_use_${entry.id}")
                                                            ) {
                                                                Text(
                                                                    when {
                                                                        isPendingRing -> "Pending"
                                                                        isRibbon -> "Use Ribbon"
                                                                        else -> "Use Ring"
                                                                    },
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.Black,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                "GIFTS" -> {
                                    if (freeBag.isEmpty()) {
                                        emptyTabBox("Events ya rewards se jeete hue free gifts yahan dikhein ge.")
                                    } else {
                                        freeBag.entries.toList().chunked(2).forEach { rowGifts ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowGifts.forEach { (gid, qty) ->
                                                    val gift = ZyroCatalog.freeGiftCatalog.firstOrNull { it.id == gid }
                                                        ?: ZyroCatalog.resolveGiftById(gid)
                                                    if (gift != null) {
                                                        Surface(
                                                            color = Color.Transparent,
                                                            shape = RoundedCornerShape(20.dp),
                                                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(20.dp))
                                                                .background(
                                                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                                                        listOf(Color(0xFF281748), Color(0xFF110A26))
                                                                    )
                                                                )
                                                                .clickable {
                                                                    selectedDetail = BagDetailModel(
                                                                        id = gift.id,
                                                                        kind = "FREE_GIFT",
                                                                        name = gift.name,
                                                                        description = "Gift received/won in your bag. Open any Voice Room to send it free!",
                                                                        qty = qty,
                                                                        remainingLabel = "Permanent"
                                                                    )
                                                                }
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.padding(10.dp),
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Box(contentAlignment = Alignment.TopEnd) {
                                                                    RealisticGiftVisual(giftId = gift.id, giftName = gift.name, size = 68.dp, accent = ChampagneGold)
                                                                    Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                                                                        Text(
                                                                            "×$qty",
                                                                            color = Color(0xFF1A102E),
                                                                            fontSize = 9.sp,
                                                                            fontWeight = FontWeight.Black,
                                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                                        )
                                                                    }
                                                                }
                                                                Text(
                                                                    gift.name,
                                                                    color = Color.White,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 12.sp,
                                                                    maxLines = 1,
                                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                                )
                                                                Text("Permanent", color = ElectricCyan, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
                                                            }
                                                        }
                                                    } else {
                                                        Spacer(Modifier.weight(1f))
                                                    }
                                                }
                                                if (rowGifts.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    if (consumableEntries.isEmpty()) {
                                        emptyTabBox("Jo items aap kharidein, jeetein ya gift mein payein sirf wohi yahan dikhein ge.")
                                    } else {
                                        consumableEntries.entries.toList().chunked(2).forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rowItems.forEach { (itemId, qty) ->
                                                    val def = ZyroCatalog.backpackCatalog[itemId]
                                                    if (def != null) {
                                                        val timeText = if (def.kind == "BOOST_CARD") "1 Hour Card" else "Permanent"
                                                        Surface(
                                                            color = Color.Transparent,
                                                            shape = RoundedCornerShape(20.dp),
                                                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(20.dp))
                                                                .background(
                                                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                                                        listOf(Color(0xFF281648), Color(0xFF140C2E))
                                                                    )
                                                                )
                                                                .clickable {
                                                                    selectedDetail = BagDetailModel(
                                                                        id = itemId,
                                                                        kind = def.kind,
                                                                        name = def.name,
                                                                        description = def.description,
                                                                        qty = qty,
                                                                        remainingLabel = timeText,
                                                                        redPacketValue = def.valueLong
                                                                    )
                                                                }
                                                                .testTag("backpack_item_$itemId")
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.padding(10.dp),
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                                            ) {
                                                                Box(contentAlignment = Alignment.TopEnd) {
                                                                    RealisticShopItemDocVisual(
                                                                        itemId = def.id,
                                                                        name = def.name,
                                                                        size = 66.dp,
                                                                        accent = ChampagneGold
                                                                    )
                                                                    Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                                                                        Text(
                                                                            "×$qty",
                                                                            color = Color(0xFF1A102E),
                                                                            fontSize = 9.sp,
                                                                            fontWeight = FontWeight.Black,
                                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                                        )
                                                                    }
                                                                }
                                                                Text(
                                                                    def.name,
                                                                    color = Color.White,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    fontSize = 11.5.sp,
                                                                    maxLines = 1,
                                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                                )
                                                                Text(
                                                                    timeText,
                                                                    color = ElectricCyan,
                                                                    fontSize = 9.5.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                    } else {
                                                        Spacer(Modifier.weight(1f))
                                                    }
                                                }
                                                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Close", color = Color.White)
                            }
                            Button(
                                onClick = { onDismiss(); onOpenStore() },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF160E2B)),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Open Store / Recharge", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDetail?.let { detail ->
        AlertDialog(
            onDismissRequest = { selectedDetail = null },
            containerColor = MidnightSurface,
            title = {
                Text(detail.name, color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 17.sp)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (detail.kind) {
                        "FRAME" -> {
                            var frameOnDp by remember(detail.id) { mutableStateOf(true) }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                                    if (frameOnDp) {
                                        UserAvatarCircle(
                                            avatarEmoji = account.avatarEmoji,
                                            customDpUri = account.customDpUri,
                                            size = 74.dp,
                                            borderColor = ChampagneGold,
                                            borderWidth = 1.8.dp
                                        )
                                    } else {
                                        Surface(
                                            color = Color.White.copy(alpha = 0.05f),
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                            modifier = Modifier.size(74.dp)
                                        ) {}
                                    }
                                    SeatFrameOverlay(
                                        style = resolveFrameVisualStyle(detail.id, crown = false, isVip = false, isAdminOrCoLeader = false),
                                        size = 74.dp
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.5f)),
                                    modifier = Modifier.clickable { frameOnDp = !frameOnDp }
                                ) {
                                    Text(
                                        if (frameOnDp) "View Frame Only" else "Preview On My DP",
                                        fontSize = 10.sp,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        "ENTRANCE" -> Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(142.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            LiveEntrancePreviewStage(
                                entranceId = detail.id,
                                userName = account.displayName.ifBlank { "You" },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        "SEAT" -> Box(modifier = Modifier.size(108.dp), contentAlignment = Alignment.Center) {
                            SeatEffectAuraCanvas(
                                seatId = detail.id,
                                avatarSize = 58.dp,
                                modifier = Modifier.offset(y = 6.dp)
                            )
                            UserAvatarCircle(
                                avatarEmoji = account.avatarEmoji,
                                customDpUri = account.customDpUri,
                                size = 56.dp,
                                borderColor = ChampagneGold,
                                borderWidth = 1.8.dp
                            )
                        }
                        "BUBBLE" -> {
                            val bStyle = remember(detail.id) { resolveChatBubbleStyle(detail.id) }
                            val bShape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 18.dp)
                            Box(
                                modifier = Modifier
                                    .clip(bShape)
                                    .background(bStyle.bgBrush)
                                    .border(1.4.dp, bStyle.borderColor, bShape)
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (bStyle.badgeIcon.isNotBlank()) Text(bStyle.badgeIcon, fontSize = 18.sp)
                                    Text("Hello! 👋 Welcome", color = bStyle.textColor, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                }
                            }
                        }
                        "RING", "RIBBON" -> detail.ringEntry?.let { CinematicShopItemVisual(item = it, size = 84.dp) }
                        "FREE_GIFT" -> RealisticGiftVisual(giftId = detail.id, giftName = detail.name, size = 84.dp, accent = ChampagneGold)
                        else -> RealisticShopItemDocVisual(itemId = detail.id, name = detail.name, size = 80.dp, accent = ChampagneGold)
                    }
                    Text(
                        detail.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Surface(
                        color = Color(0xFF1E133B),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Count: ×${detail.qty}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(detail.remainingLabel, color = if (detail.isOwnerExclusive) ChampagneGold else ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                when {
                    detail.kind == "FRAME" && detail.isEquipped -> Button(
                        onClick = { onUnequipFrame(); selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                        modifier = Modifier.testTag("backpack_detail_unequip_button")
                    ) { Text("Unequip", fontWeight = FontWeight.Bold) }
                    detail.kind == "FRAME" -> Button(
                        onClick = { onEquipFrame(detail.id); selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF140D24)),
                        modifier = Modifier.testTag("backpack_detail_equip_button")
                    ) { Text("Equip", fontWeight = FontWeight.Black) }
                    detail.kind == "ENTRANCE" && detail.isEquipped -> Button(
                        onClick = { onUnequipEntrance(); selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                        modifier = Modifier.testTag("backpack_entrance_unequip_button")
                    ) { Text("Unequip", fontWeight = FontWeight.Bold) }
                    detail.kind == "ENTRANCE" -> Button(
                        onClick = { onEquipEntrance(detail.id); selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF140D24)),
                        modifier = Modifier.testTag("backpack_entrance_equip_button")
                    ) { Text("Equip", fontWeight = FontWeight.Black) }
                    detail.kind == "SEAT" && detail.isEquipped -> Button(
                        onClick = { onUnequipSeat(); selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                        modifier = Modifier.testTag("backpack_seat_unequip_button")
                    ) { Text("Unequip", fontWeight = FontWeight.Bold) }
                    detail.kind == "SEAT" -> Button(
                        onClick = { onEquipSeat(detail.id); selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF140D24)),
                        modifier = Modifier.testTag("backpack_seat_equip_button")
                    ) { Text("Equip", fontWeight = FontWeight.Black) }
                    detail.kind == "BUBBLE" && detail.isEquipped -> Button(
                        onClick = { onUnequipBubble(); selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                        modifier = Modifier.testTag("backpack_bubble_unequip_button")
                    ) { Text("Turn Off", fontWeight = FontWeight.Bold) }
                    detail.kind == "BUBBLE" -> Button(
                        onClick = { onEquipBubble(detail.id); selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF140D24)),
                        modifier = Modifier.testTag("backpack_bubble_equip_button")
                    ) { Text("Equip", fontWeight = FontWeight.Black) }
                    detail.kind == "RED_PACKET" && room != null -> Button(
                        enabled = !room.redPacketsDisabled,
                        onClick = {
                            selectedDetail = null
                            if (ZyroCatalog.isGlobalRedPacket(detail.redPacketValue)) {
                                pendingGlobalPacketId = detail.id
                            } else {
                                onUseRedPacket(detail.id, 0)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White)
                    ) { Text("Use", fontWeight = FontWeight.Bold) }
                    detail.kind == "FREE_GIFT" && room != null -> Button(
                        onClick = {
                            selectedDetail = null
                            onUseFreeGift(room.ownerName.ifBlank { "Host" })
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1A102E))
                    ) { Text("Send", fontWeight = FontWeight.Bold) }
                    detail.kind == "BOOST_CARD" && room != null -> Button(
                        onClick = {
                            selectedDetail = null
                            onUseDoubleCard()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF10172B))
                    ) { Text("Use", fontWeight = FontWeight.Bold) }
                    detail.kind == "RING" && detail.ringEntry != null -> {
                        val isPendingRing = detail.id in pendingRingIds
                        Button(
                            enabled = !isPendingRing,
                            onClick = {
                                ringToSend = detail.ringEntry
                                selectedDetail = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF140D24)),
                            modifier = Modifier.testTag("backpack_ring_use_btn")
                        ) { Text(if (isPendingRing) "Pending" else "Use", fontWeight = FontWeight.Black) }
                    }
                    detail.kind == "RIBBON" && detail.ringEntry != null -> {
                        Button(
                            onClick = {
                                tokenToSend = detail.ringEntry
                                selectedDetail = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0A1628)),
                            modifier = Modifier.testTag("backpack_ribbon_use_btn")
                        ) { Text("Use", fontWeight = FontWeight.Black) }
                    }
                    else -> Button(
                        onClick = { selectedDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF140D24))
                    ) { Text("OK", fontWeight = FontWeight.Bold) }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDetail = null }) { Text("Close") }
            }
        )
    }

    ringToSend?.let { ringEntry ->
        EligibleCpFriendsDialog(
            account = account,
            ringItem = ringEntry,
            isRibbonMode = false,
            onSent = { msg -> android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show() },
            onDismiss = { ringToSend = null }
        )
    }

    tokenToSend?.let { tokenEntry ->
        EligibleCpFriendsDialog(
            account = account,
            ringItem = tokenEntry,
            isRibbonMode = true,
            onSent = { msg -> android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show() },
            onDismiss = { tokenToSend = null }
        )
    }

    pendingGlobalPacketId?.let { packetId ->
        val def = ZyroCatalog.backpackCatalog[packetId]
        AlertDialog(
            onDismissRequest = { pendingGlobalPacketId = null },
            containerColor = MidnightSurface,
            title = { Text("⏱ Set Red Packet Timer", color = ChampagneGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "${def?.name ?: "Global Red Packet"} broadcasts a top banner notification across the whole game with this room's ID!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ZyroCatalog.redPacketTimerOptionsSec.forEach { sec ->
                            androidx.compose.material3.FilterChip(
                                selected = selectedTimerSec == sec,
                                onClick = { selectedTimerSec = sec },
                                label = { Text(if (sec < 60) "${sec}s" else "${sec / 60} min") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingGlobalPacketId = null
                        onUseRedPacket(packetId, selectedTimerSec)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White)
                ) {
                    Text("Launch")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingGlobalPacketId = null }) { Text("Cancel") }
            }
        )
    }
}


@Composable
fun KickMemberDialog(
    targetName: String,
    targetId: String,
    onDismiss: () -> Unit,
    onConfirmKick: (permanentBlock: Boolean) -> Unit
) {
    var blockPermanently by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Block, contentDescription = "Kick member", tint = CrimsonAlert)
                Text("Kick $targetName", color = CrimsonAlert, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Target ID: $targetId\nDefault kick removes the user for 10 minutes. Turn ON permanent block to add them to the Room Block List until you unblock them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Surface(color = VelvetSlate, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Block Permanently", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                if (blockPermanently) "Cannot re-enter until unblocked" else "10-minute kick only",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (blockPermanently) CrimsonAlert else EmeraldPulse
                            )
                        }
                        Switch(checked = blockPermanently, onCheckedChange = { blockPermanently = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmKick(blockPermanently); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_kick_member_button")
            ) {
                Text(if (blockPermanently) "Kick & Block" else "Kick (10 Min)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
