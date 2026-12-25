package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FamilyDoc
import com.example.data.FamilyTaskSpec
import com.example.data.ShopItemDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldContainer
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

fun LazyListScope.shopTabItems(
    account: UserAccount,
    shopItems: List<ShopItemDoc>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onBuyItem: (ShopItemDoc) -> Unit,
    onEquipItem: (ShopItemDoc) -> Unit,
    onOpenStore: () -> Unit
) {
    // Separate Gold & Family Coins wallet header
    item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = GoldContainer,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                modifier = Modifier.weight(1f).clickable { onOpenStore() }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Gold Coins +", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Text("${account.goldCoins} G", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }
            Surface(
                color = EmeraldContainer,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.55f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Family Coins (Separate)", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse)
                    Text("${account.familyCoins} FC", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    item {
        val categories = listOf("All", "FRAMES", "ENTRANCES", "BACKGROUNDS", "BUBBLES", "RINGS", "CHESTS", "FAMILY_SHOP")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(if (cat == "FAMILY_SHOP") "Family Shop" else cat.lowercase().replaceFirstChar { it.uppercase() }) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (cat == "FAMILY_SHOP") EmeraldPulse.copy(alpha = 0.22f) else ChampagneGold.copy(alpha = 0.22f),
                        selectedLabelColor = if (cat == "FAMILY_SHOP") EmeraldPulse else ChampagneGold
                    )
                )
            }
        }
    }

    val filtered = (if (selectedCategory == "All") shopItems else shopItems.filter { it.category == selectedCategory })
        .distinctBy { it.id }
        .distinctBy { "${it.category.trim().lowercase()}|${it.name.trim().lowercase()}" }
    if (filtered.isEmpty()) {
        item { EmptyHintCard("No shop items in this category yet. Check back soon for new drops!") }
    } else {
        items(filtered, key = { it.id }) { item ->
            val owned = item.id in account.ownedItemIds
            val equipped = item.id == account.equippedFrameId ||
                item.id == account.equippedBubbleId ||
                item.id == account.equippedEntranceId
            val isFamilyCoin = item.currency == "FAMILY_COIN"
            val canEquip = item.category in listOf("FRAMES", "BUBBLES", "ENTRANCES", "FAMILY_SHOP")
            DiscoverShopItemCard(
                account = account,
                item = item,
                owned = owned,
                equipped = equipped,
                isFamilyCoin = isFamilyCoin,
                canEquip = canEquip,
                onBuyItem = onBuyItem,
                onEquipItem = onEquipItem
            )
        }
    }
}

@Composable
private fun DiscoverShopItemCard(
    account: UserAccount,
    item: ShopItemDoc,
    owned: Boolean,
    equipped: Boolean,
    isFamilyCoin: Boolean,
    canEquip: Boolean,
    onBuyItem: (ShopItemDoc) -> Unit,
    onEquipItem: (ShopItemDoc) -> Unit
) {
    var showFramePreview by remember { mutableStateOf(false) }
    var showOnMyDp by remember { mutableStateOf(true) }
    val isFrameItem = item.category.equals("FRAMES", ignoreCase = true) || item.id.startsWith("frame_", ignoreCase = true) || item.id.startsWith("frm_", ignoreCase = true)

    Surface(
        color = MidnightSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            1.dp,
            when {
                equipped -> EmeraldPulse
                isFamilyCoin -> EmeraldPulse.copy(alpha = 0.45f)
                else -> SubtleBorder
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isFrameItem) { showFramePreview = true }
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (isFrameItem) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    UserAvatarCircle(
                        avatarEmoji = account.avatarEmoji,
                        customDpUri = account.customDpUri,
                        size = 40.dp,
                        borderColor = if (isFamilyCoin) EmeraldPulse else ChampagneGold,
                        borderWidth = 1.4.dp
                    )
                    SeatFrameOverlay(
                        style = resolveFrameVisualStyle(item.id, crown = false, isVip = false, isAdminOrCoLeader = false),
                        size = 40.dp
                    )
                }
            } else {
                RealisticShopItemDocVisual(
                    itemId = item.id,
                    name = item.name,
                    size = 56.dp,
                    accent = if (isFamilyCoin) EmeraldPulse else ChampagneGold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                    if (isFrameItem) "${item.description} · Tap to preview on your DP" else item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2
                )
                Text(
                    "${item.price} ${if (isFamilyCoin) "Family Coins" else "Gold"} · ${item.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFamilyCoin) EmeraldPulse else ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            when {
                equipped -> Text("EQUIPPED", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse, fontWeight = FontWeight.Bold)
                owned && canEquip -> OutlinedButton(
                    onClick = { onEquipItem(item) },
                    modifier = Modifier.height(48.dp)
                ) { Text("Equip") }
                owned -> Icon(Icons.Filled.CheckCircle, contentDescription = "Owned", tint = EmeraldPulse)
                else -> Button(
                    onClick = { onBuyItem(item) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFamilyCoin) EmeraldPulse else ChampagneGold,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier.height(48.dp).testTag("shop_buy_${item.id}")
                ) { Text("Buy") }
            }
        }
    }

    if (showFramePreview) {
        AlertDialog(
            onDismissRequest = { showFramePreview = false },
            containerColor = Color(0xFF171033),
            title = {
                Text(item.name, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        if (showOnMyDp) "Live preview on your ID photo" else "Transparent frame overlay only",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.size(136.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (showOnMyDp) {
                            UserAvatarCircle(
                                avatarEmoji = account.avatarEmoji,
                                customDpUri = account.customDpUri,
                                size = 84.dp,
                                borderColor = ChampagneGold.copy(alpha = 0.8f),
                                borderWidth = 2.dp
                            )
                        } else {
                            Surface(
                                color = Color.White.copy(alpha = 0.06f),
                                shape = androidx.compose.foundation.shape.CircleShape,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier.size(84.dp)
                            ) {}
                        }
                        SeatFrameOverlay(
                            style = resolveFrameVisualStyle(item.id, crown = false, isVip = false, isAdminOrCoLeader = false),
                            size = 84.dp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = showOnMyDp,
                            onClick = { showOnMyDp = true },
                            label = { Text("On My DP") }
                        )
                        FilterChip(
                            selected = !showOnMyDp,
                            onClick = { showOnMyDp = false },
                            label = { Text("Frame Only") }
                        )
                    }
                    Text(
                        "${item.price} ${if (isFamilyCoin) "Family Coins" else "Gold"}",
                        color = if (isFamilyCoin) EmeraldPulse else ChampagneGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            confirmButton = {
                when {
                    equipped -> TextButton(onClick = { showFramePreview = false }) { Text("Equipped", color = EmeraldPulse) }
                    owned && canEquip -> Button(onClick = { showFramePreview = false; onEquipItem(item) }) { Text("Equip Frame") }
                    owned -> TextButton(onClick = { showFramePreview = false }) { Text("Owned", color = EmeraldPulse) }
                    else -> Button(
                        onClick = { showFramePreview = false; onBuyItem(item) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid)
                    ) { Text("Buy (${item.price})") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showFramePreview = false }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyHubExpandedCard(
    account: UserAccount,
    family: FamilyDoc,
    allFamilies: List<FamilyDoc>,
    onOpenFamilyChat: (String) -> Unit,
    onCompleteTask: (FamilyDoc, FamilyTaskSpec) -> Unit,
    onDonateFund: (FamilyDoc, Long) -> Unit,
    onRunGacha: (FamilyDoc) -> Unit,
    onUpdateIdentity: (FamilyDoc, String?, String?, String?, Long) -> Unit
) {
    var hubTab by remember { mutableStateOf("Profile") }
    var memberMetric by remember { mutableStateOf("Gold Donation") }
    var memberWindow by remember { mutableStateOf("Weekly") }
    var newsFilter by remember { mutableStateOf("Family News") }
    var acceptApplications by remember { mutableStateOf(true) }
    var freeToJoin by remember { mutableStateOf(false) }
    var accessToSteal by remember { mutableStateOf(true) }
    var showEditIdentity by remember { mutableStateOf(false) }
    var showCheerDialog by remember { mutableStateOf(false) }
    var showFamilyRanking by remember { mutableStateOf(false) }
    var rewardChestPopup by remember { mutableStateOf<Pair<String, String>?>(null) }
    val isLeader = family.leaderUid == account.userId

    val cappedLevel = family.level.toInt().coerceIn(1, ZyroCatalog.FAMILY_MAX_LEVEL)
    val isMaxLevel = cappedLevel >= ZyroCatalog.FAMILY_MAX_LEVEL
    val activityGoal = ZyroCatalog.nextFamilyActivenessGoal(cappedLevel)
    val activityProgress = if (isMaxLevel) 1f
    else (family.activityPoints.toFloat() / activityGoal.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
    val fundProgress = (family.familyFund.toFloat() / 24000f).coerceIn(0f, 1f)
    val shieldActive = family.familyFund >= 8000L

    Surface(
        color = GoldContainer.copy(alpha = 0.72f),
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.2.dp, ChampagneGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Family Header Banner
            Row(verticalAlignment = Alignment.CenterVertically) {
                RealisticFamilyCrestImage(
                    size = 56.dp,
                    accent = ChampagneGold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(family.name, style = MaterialTheme.typography.titleLarge, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                        Surface(color = VelvetSlate, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))) {
                            Text(
                                "[${family.tag.ifBlank { "ZYRO" }}] Lv.$cappedLevel${if (isMaxLevel) " MAX" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isMaxLevel) ChampagneGold else ElectricCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        "Leader: ${family.leaderZyroId} · ${family.memberCount} members · ${account.familyCoins} FC",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
                Surface(
                    color = VelvetSlate,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ChampagneGold.copy(0.6f)),
                    modifier = Modifier
                        .clickable { showFamilyRanking = true }
                        .testTag("family_weekly_rank_pill")
                ) {
                    Text(
                        "Rank ›",
                        fontSize = 11.sp,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Part 4 Video 1 Tabs: Profile | Tasks | Members | News | Manage
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("Profile", "Tasks", "Members", "News", "Manage")) { tab ->
                    FilterChip(
                        selected = hubTab == tab,
                        onClick = { hubTab = tab },
                        label = { Text(tab) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold.copy(alpha = 0.28f),
                            selectedLabelColor = ChampagneGold
                        ),
                        modifier = Modifier.testTag("family_tab_${tab.lowercase()}")
                    )
                }
            }

            when (hubTab) {
                "Profile" -> {
                    Text(
                        family.tagline.ifBlank { "Build together through daily tasks, gifting & activeness." },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    // Activeness Bar (Strict Lv.8 MAX)
                    Surface(color = MidnightSurface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Activeness (10G = 1 pt)", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isMaxLevel) "${family.activityPoints} (MAX Lv.8)"
                                    else "${family.activityPoints} / $activityGoal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMaxLevel) ChampagneGold else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { activityProgress },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (isMaxLevel) ChampagneGold else ElectricCyan,
                                trackColor = VelvetSlate
                            )
                            Text(
                                "Weekly reset every Monday 00:00 UTC · Family Lv.8 MAX.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }

                    // Weekly Activeness Milestone Chests (8.0K | 24.0K | 60.0K | 120.0K)
                    Surface(color = MidnightSurface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Weekly Activeness Chests", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                Text("${family.activityPoints} pts", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    Triple("8.0K", 8_000L, "Normal Chest"),
                                    Triple("24.0K", 24_000L, "Advanced Chest"),
                                    Triple("60.0K", 60_000L, "Rare Chest"),
                                    Triple("120.0K", 120_000L, "Supreme Chest")
                                ).forEach { (label, goal, chestName) ->
                                    val unlocked = family.activityPoints >= goal
                                    val itemKey = when (goal) {
                                        8_000L -> "g_tbox"
                                        24_000L -> "sp_star_box"
                                        60_000L -> "ring_diamond"
                                        else -> "fam_crest_gift"
                                    }
                                    Surface(
                                        color = if (unlocked) EmeraldContainer else VelvetSlate,
                                        shape = MaterialTheme.shapes.medium,
                                        border = BorderStroke(1.dp, if (unlocked) EmeraldPulse else SubtleBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                rewardChestPopup = chestName to "Weekly Activity reach $label to claim"
                                            }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            RealisticShopItemDocVisual(
                                                itemId = itemKey,
                                                name = chestName,
                                                size = 34.dp,
                                                accent = if (unlocked) EmeraldPulse else ChampagneGold
                                            )
                                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (unlocked) EmeraldPulse else TextPrimary, fontWeight = FontWeight.Bold)
                                            Text(if (unlocked) "Open" else "Lock", style = MaterialTheme.typography.labelSmall, color = if (unlocked) EmeraldPulse else TextMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Treasury (Shield / Barrier, Family Coins, To Unlock)
                    Surface(
                        color = MidnightSurface,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Shield, contentDescription = "Treasury shield", tint = if (shieldActive) EmeraldPulse else TextMuted, modifier = Modifier.size(18.dp))
                                    Text("Family Treasury", style = MaterialTheme.typography.titleSmall, color = EmeraldPulse, fontWeight = FontWeight.Bold)
                                }
                                Surface(color = if (shieldActive) EmeraldContainer else VelvetSlate, shape = RoundedCornerShape(50)) {
                                    Text(
                                        if (shieldActive) "Barrier Active" else "To Unlock",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (shieldActive) EmeraldPulse else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(color = VelvetSlate, shape = MaterialTheme.shapes.small, modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${family.familyFund}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                        Text("Family Fund", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                                Surface(color = VelvetSlate, shape = MaterialTheme.shapes.small, modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${account.familyCoins} FC", style = MaterialTheme.typography.labelLarge, color = EmeraldPulse, fontWeight = FontWeight.Bold)
                                        Text("Your Coins", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                                Surface(color = VelvetSlate, shape = MaterialTheme.shapes.small, modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(if (shieldActive) "ON" else "${(8000L - family.familyFund).coerceAtLeast(0L)}", style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                        Text(if (shieldActive) "Shield" else "To Unlock", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { fundProgress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = EmeraldPulse,
                                trackColor = VelvetSlate
                            )
                            Text("Donate Gold to Treasury:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(100L, 500L, 1000L).forEach { amt ->
                                    OutlinedButton(
                                        onClick = { onDonateFund(family, amt) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.VolunteerActivism, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("$amt G", maxLines = 1, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    // 4 Quick Action Buttons (Donate / Cheer / Steal (26) / Family Shop)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple(Icons.Filled.VolunteerActivism, "Donate", { onDonateFund(family, 500L) }),
                            Triple(Icons.Filled.Campaign, "Cheer", { showCheerDialog = true }),
                            Triple(Icons.Filled.Shield, "Steal (26)", {
                                if (!accessToSteal) rewardChestPopup = "Steal Disabled" to "All family members are prohibited from using stealing."
                                else rewardChestPopup = "Family Steal" to "Visit rival families to raid their unlocked treasury chests!"
                            }),
                            Triple(Icons.Filled.Storefront, "Shop", { onOpenFamilyChat(family.name) })
                        ).forEach { (vecIcon, lbl, act) ->
                            Surface(
                                color = MidnightSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(0.35f)),
                                modifier = Modifier.weight(1f).clickable { act() }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(vecIcon, contentDescription = lbl, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                                    Text(lbl, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onOpenFamilyChat(family.name) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("discover_family_chat_button")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = "Family chat", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open ${family.name} Chat", fontWeight = FontWeight.Bold)
                    }
                }

                "Tasks" -> {
                    Surface(color = MidnightSurface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Family Fund: ${family.familyFund}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                Text("Family Coin: ${account.familyCoins}", style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
                            }
                            Text("Activity Today · Reset at 00:00 UTC", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            LinearProgressIndicator(
                                progress = { ((family.activityPoints % 100L) / 100f).coerceIn(0.15f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = ChampagneGold,
                                trackColor = VelvetSlate
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                listOf("20", "60", "100").forEach { lbl ->
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                                        Text(lbl, fontSize = 11.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    ZyroCatalog.familyTasks.forEach { task ->
                        Surface(color = MidnightSurface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        "${task.subtitle} · +${task.activityReward} Activeness · +${task.familyCoinReward} FC",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPulse
                                    )
                                }
                                Button(
                                    onClick = { onCompleteTask(family, task) },
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Claim") }
                            }
                        }
                    }
                    Surface(
                        color = MidnightSurface,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = RoseQuartz, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Daily Family Gacha (600 Fund)", style = MaterialTheme.typography.titleSmall, color = RoseQuartz)
                            }
                            Text(
                                "Non-cash virtual rewards with disclosed odds: 50% Shard+50FC · 30% Box+90FC · 15% Frame+150FC · 5% Royal Badge+300FC.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Button(
                                onClick = { onRunGacha(family) },
                                enabled = family.familyFund >= ZyroCatalog.FAMILY_GACHA_FUND_COST,
                                colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = ObsidianVoid),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Open Daily Gacha (600 Fund)")
                            }
                        }
                    }
                }

                "Members" -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Gold Donation", "Activity Donation").forEach { metric ->
                            FilterChip(
                                selected = memberMetric == metric,
                                onClick = { memberMetric = metric },
                                label = { Text(metric, maxLines = 1, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = ElectricCyan
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Weekly", "Total").forEach { win ->
                            FilterChip(
                                selected = memberWindow == win,
                                onClick = { memberWindow = win },
                                label = { Text(win, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold.copy(alpha = 0.22f),
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }
                    Surface(color = MidnightSurface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("👑", fontSize = 20.sp)
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                if (isLeader) account.displayName.ifBlank { "Leader" } else "Family Leader",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ChampagneGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(color = GoldContainer, shape = RoundedCornerShape(6.dp)) {
                                                Text(
                                                    "Leader",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ChampagneGold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Text("ID: ${family.leaderZyroId}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                }
                                Text(
                                    text = if (memberMetric == "Gold Donation") {
                                        "${family.familyFund} G"
                                    } else {
                                        "${family.activityPoints} pts"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (memberMetric == "Gold Donation") ChampagneGold else ElectricCyan,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            HorizontalDivider(color = SubtleBorder)
                            Text(
                                "Showing $memberWindow $memberMetric summary · ${family.memberCount} active member(s). Role badges: Leader · Deputy · Admin.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                "News" -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Family News", "World News").forEach { kind ->
                            FilterChip(
                                selected = newsFilter == kind,
                                onClick = { newsFilter = kind },
                                label = { Text(kind, maxLines = 1) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (kind == "World News") ElectricCyan.copy(alpha = 0.22f) else ChampagneGold.copy(alpha = 0.22f),
                                    selectedLabelColor = if (kind == "World News") ElectricCyan else ChampagneGold
                                )
                            )
                        }
                    }
                    if (newsFilter == "Family News") {
                        Surface(color = MidnightSurface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Family News", style = MaterialTheme.typography.labelLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                Text("• ${family.name} is Lv.$cappedLevel${if (isMaxLevel) " MAX" else ""} with ${family.activityPoints} Activeness & ${family.familyFund} Fund.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("• Weekly activeness chests unlock at 8K, 24K, 60K, and 120K.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("• Complete daily tasks to earn Family Coins for the separate Family Shop!", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    } else {
                        Surface(color = MidnightSurface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("World Family News", style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                val top = allFamilies.firstOrNull()
                                Text(
                                    if (top != null) "• Leading Family: ${top.crestEmoji} ${top.name} (Lv.${top.level.coerceAtMost(ZyroCatalog.FAMILY_MAX_LEVEL.toLong())} · ${top.totalPoints} pts)."
                                    else "• Founders board is open — Diamond 4 unlocks leadership!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text("• Family cap is strictly Lv.8 MAX across all ZYRO regions.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                    }
                }

                "Manage" -> {
                    Surface(color = MidnightSurface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Family Management", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                if (!isLeader) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Filled.Lock, contentDescription = "Read only", tint = TextMuted, modifier = Modifier.size(14.dp))
                                        Text("Leader Only", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                }
                            }
                            ManageInfoRow("Icon / Decor", "${family.crestEmoji} Crest")
                            ManageInfoRow("Title", family.name)
                            ManageInfoRow("Introduction", family.tagline.ifBlank { "—" })
                            ManageInfoRow("Family Sign", "[${family.tag.ifBlank { "ZYRO" }}]")
                            ManageInfoRow("Required Charm", "Diamond 4+ (30,000)")
                            HorizontalDivider(color = SubtleBorder)
                            ManageToggleRow("Accept applications", acceptApplications, enabled = isLeader) { acceptApplications = it }
                            ManageToggleRow("Free to join", freeToJoin, enabled = isLeader) { freeToJoin = it }
                            ManageToggleRow("Access to steal", accessToSteal, enabled = isLeader) { accessToSteal = it }
                            if (!accessToSteal) {
                                Text(
                                    "All family members are prohibited from using stealing.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoseQuartz
                                )
                            }
                            if (isLeader) {
                                OutlinedButton(
                                    onClick = { showEditIdentity = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit Identity (DP 1k · Name 1.5k · Tag 2k G)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditIdentity) {
        var newName by remember { mutableStateOf(family.name) }
        var newTag by remember { mutableStateOf(family.tag.ifBlank { "ZYRO" }) }
        var newCrest by remember { mutableStateOf(family.crestEmoji) }
        AlertDialog(
            onDismissRequest = { showEditIdentity = false },
            containerColor = MidnightSurface,
            title = { Text("Leader Identity Edits", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { if (it.length <= 40) newName = it }, label = { Text("Name (1,500 G)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newTag, onValueChange = { if (it.length <= 6) newTag = it.uppercase() }, label = { Text("Tag (2,000 G)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ZyroCatalog.familyCrestChoices.forEach { em ->
                            FilterChip(selected = newCrest == em, onClick = { newCrest = em }, label = { Text(em) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onUpdateIdentity(family, null, null, newCrest, ZyroCatalog.FAMILY_DP_CHANGE_COST); showEditIdentity = false }, modifier = Modifier.weight(1f)) {
                            Text("DP 1k")
                        }
                        OutlinedButton(onClick = { onUpdateIdentity(family, newName, null, null, ZyroCatalog.FAMILY_NAME_CHANGE_COST); showEditIdentity = false }, modifier = Modifier.weight(1f)) {
                            Text("Name 1.5k")
                        }
                        OutlinedButton(onClick = { onUpdateIdentity(family, null, newTag, null, ZyroCatalog.FAMILY_TAG_CHANGE_COST); showEditIdentity = false }, modifier = Modifier.weight(1f)) {
                            Text("Tag 2k")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showEditIdentity = false }) { Text("Close") } }
        )
    }

    rewardChestPopup?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { rewardChestPopup = null },
            containerColor = MidnightSurface,
            title = { Text("Weekly Family Activity Reward", color = ChampagneGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("🎁", fontSize = 36.sp)
                    Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            },
            confirmButton = { TextButton(onClick = { rewardChestPopup = null }) { Text("OK", color = ChampagneGold) } }
        )
    }

    if (showCheerDialog) {
        AlertDialog(
            onDismissRequest = { showCheerDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Cheer for the family", color = ChampagneGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Increase Family & Personal Activity (Lv.8 MAX):", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple("Cheer x1", 500L, "+50 Act"),
                            Triple("Cheer x10", 5_000L, "+500 Act"),
                            Triple("Cheer x100", 50_000L, "+5000 Act")
                        ).forEach { (lbl, cost, bonus) ->
                            Surface(
                                color = VelvetSlate,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onDonateFund(family, cost)
                                        showCheerDialog = false
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text("📣", fontSize = 20.sp)
                                    Text(lbl, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(bonus, fontSize = 9.sp, color = ElectricCyan)
                                    Text("${cost}G", fontSize = 10.sp, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCheerDialog = false }) { Text("Close") } }
        )
    }

    if (showFamilyRanking) {
        val ranked = remember(allFamilies) { allFamilies.sortedByDescending { it.activityPoints } }
        AlertDialog(
            onDismissRequest = { showFamilyRanking = false },
            containerColor = MidnightSurface,
            title = { Text("Family Ranking · Weekly", color = ChampagneGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (ranked.isEmpty()) {
                        Text("No families ranked yet. Complete tasks & cheer to climb!", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    } else {
                        ranked.take(8).forEachIndexed { idx, f ->
                            val rank = idx + 1
                            Surface(
                                color = if (f.id == family.id) GoldContainer else VelvetSlate,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("#$rank  ${f.crestEmoji} ${f.name} (Lv.${f.level.coerceAtMost(8)})", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("${f.activityPoints}", fontSize = 11.sp, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFamilyRanking = false }) { Text("Close", color = ChampagneGold) } }
        )
    }
}

@Composable
private fun ManageInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ManageToggleRow(label: String, checked: Boolean, enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = if (enabled) TextPrimary else TextSecondary)
        Switch(checked = checked, onCheckedChange = { if (enabled) onToggle(it) }, enabled = enabled)
    }
}
