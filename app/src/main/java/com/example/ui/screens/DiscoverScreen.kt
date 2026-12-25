package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FamilyDoc
import com.example.data.FamilyTaskSpec
import com.example.data.MovementPost
import com.example.data.PublicProfile
import com.example.data.RingSpec
import com.example.data.ShopItemDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate

@Composable
fun DiscoverScreen(
    account: UserAccount,
    movements: List<MovementPost>,
    profiles: List<PublicProfile>,
    families: List<FamilyDoc>,
    shopItems: List<ShopItemDoc>,
    onPublishMovement: (caption: String, tag: String, visibility: String) -> Unit,
    onLikeMovement: (MovementPost) -> Unit,
    onLinkCp: (partnerZyroId: String, ring: RingSpec) -> Unit,
    onUnlinkCp: () -> Unit,
    onCreateFamily: (name: String, crestEmoji: String, tagline: String) -> Unit,
    onJoinFamily: (FamilyDoc) -> Unit,
    onCompleteFamilyTask: (FamilyDoc, FamilyTaskSpec) -> Unit,
    onDonateFamilyFund: (FamilyDoc, Long) -> Unit,
    onRunFamilyGacha: (FamilyDoc) -> Unit,
    onUpdateFamilyIdentity: (FamilyDoc, String?, String?, String?, Long) -> Unit,
    onBuyShopItem: (ShopItemDoc) -> Unit,
    onEquipShopItem: (ShopItemDoc) -> Unit,
    onOpenStore: () -> Unit,
    onOpenFamilyChat: (String) -> Unit,
    onReportZyroId: (String) -> Unit,
    onToast: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf("Movements") }
    var shopCategory by remember { mutableStateOf("All") }
    var showPostDialog by remember { mutableStateOf(false) }
    var showCpDialog by remember { mutableStateOf(false) }
    var showCreateFamilyDialog by remember { mutableStateOf(false) }
    var showNearbyTipDialog by remember { mutableStateOf(false) }
    var nearbyConsentGranted by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianVoid,
        floatingActionButton = {
            if (selectedTab == "Movements") {
                FloatingActionButton(
                    onClick = { showPostDialog = true },
                    containerColor = RoseQuartz,
                    contentColor = ObsidianVoid,
                    modifier = Modifier.padding(bottom = 84.dp).testTag("post_movement_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Post movement")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text("Discover", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                    Text("Movements, Shop, CP Ceremony Hall & Family", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Movements", "Court", "Family", "Nearby", "Shop", "CP & Rings")) { tab ->
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = {
                                if (tab == "Nearby" && !nearbyConsentGranted) {
                                    showNearbyTipDialog = true
                                } else {
                                    selectedTab = tab
                                }
                            },
                            label = { Text(tab) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (tab == "Shop") ChampagneGold.copy(alpha = 0.22f) else RoseQuartz.copy(alpha = 0.22f),
                                selectedLabelColor = if (tab == "Shop") ChampagneGold else RoseQuartz
                            )
                        )
                    }
                }
            }

            when (selectedTab) {
                "Movements" -> {
                    if (movements.isEmpty()) {
                        item { EmptyHintCard("Share your first Movement using the + button with audience privacy controls.") }
                    } else {
                        items(movements, key = { it.id }) { post ->
                            Surface(
                                color = MidnightSurface,
                                shape = MaterialTheme.shapes.large,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Column {
                                            Text(post.authorName, style = MaterialTheme.typography.titleMedium)
                                            Text("${post.authorZyroId} · ${post.visibility} · #${post.tag}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                        }
                                        IconButton(onClick = { onReportZyroId(post.authorZyroId) }) {
                                            Icon(Icons.Filled.Flag, contentDescription = "Report post", tint = TextMuted)
                                        }
                                    }
                                    Text(post.caption, style = MaterialTheme.typography.bodyMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { onLikeMovement(post) }) {
                                            Icon(Icons.Filled.Favorite, contentDescription = "Like", tint = RoseQuartz, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("${post.likesCount}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Court" -> {
                    item {
                        ZyroCourtSection(
                            account = account,
                            profiles = profiles,
                            onProposeClick = { showCpDialog = true },
                            onDivorceClick = {
                                if (account.cpPartnerZyroId.isNotBlank()) onUnlinkCp()
                                else onToast("You don't have an active CP bond right now.")
                            },
                            onToast = onToast
                        )
                    }
                }

                "Nearby" -> {
                    val nearbyPlayers = profiles.filter { it.userId != account.userId && it.country.equals(account.country, ignoreCase = true) }
                    if (nearbyPlayers.isEmpty()) {
                        item { EmptyHintCard("No nearby players visible right now. Location stays private in Settings → Privacy.") }
                    } else {
                        items(nearbyPlayers, key = { it.id }) { p ->
                            Surface(
                                color = MidnightSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    UserAvatarCircle(p.avatarEmoji, p.customDpUri, size = 48.dp, borderColor = EmeraldPulse)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.displayName.ifBlank { p.zyroId }, style = MaterialTheme.typography.titleSmall)
                                        Text("${p.country} · Charm ${p.chancePoints}", style = MaterialTheme.typography.bodySmall, color = ElectricCyan)
                                    }
                                    Surface(color = EmeraldPulse.copy(0.18f), shape = RoundedCornerShape(50)) {
                                        Text("Nearby", color = EmeraldPulse, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            "That's all!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                "Shop" -> {
                    shopTabItems(
                        account = account,
                        shopItems = shopItems,
                        selectedCategory = shopCategory,
                        onSelectCategory = { shopCategory = it },
                        onBuyItem = onBuyShopItem,
                        onEquipItem = onEquipShopItem,
                        onOpenStore = onOpenStore
                    )
                }

                "CP & Rings" -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.extraLarge)
                                .border(1.dp, RoseQuartz.copy(alpha = 0.5f), MaterialTheme.shapes.extraLarge)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_cp_hall,
                                contentDescription = "Virtual CP ceremony hall",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF1A1F36).copy(alpha = 0.84f))))
                            )
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                            ) {
                                Text("CP Virtual Ceremony Hall", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                Text(
                                    "Fictional in-app social bond · 3-hour ceremony session · Mutual consent & safe unlink",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoseQuartz
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            color = MidnightSurface,
                            shape = MaterialTheme.shapes.large,
                            border = androidx.compose.foundation.BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (account.cpPartnerZyroId.isNotBlank()) {
                                    Text("💍 Mutually Linked Partner", style = MaterialTheme.typography.labelSmall, color = RoseQuartz)
                                    Text("Partner ZYRO ID: ${account.cpPartnerZyroId}", style = MaterialTheme.typography.titleMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onToast("Scheduled 3-hour Virtual Ceremony Hall session!") },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = ObsidianVoid),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Schedule Hall")
                                        }
                                        OutlinedButton(
                                            onClick = onUnlinkCp,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.LinkOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Unlink")
                                        }
                                    }
                                } else {
                                    Text("Create a Mutual Ring Link", style = MaterialTheme.typography.titleMedium)
                                    Text("Rings start at 5,200 Gold. Both participants consent and can unlink anytime.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Button(
                                        onClick = { showCpDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = ObsidianVoid),
                                        modifier = Modifier.height(48.dp)
                                    ) { Text("Browse Rings & Link") }
                                }
                            }
                        }
                    }

                    val linked = profiles.filter { it.cpPartnerName.isNotBlank() }
                    if (linked.isNotEmpty()) {
                        items(linked, key = { it.id }) { p ->
                            Surface(color = RoseContainer.copy(alpha = 0.45f), shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("💍", fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("${p.displayName} & ${p.cpPartnerName}", style = MaterialTheme.typography.titleSmall)
                                        Text(p.cpRingName, style = MaterialTheme.typography.bodySmall, color = RoseQuartz)
                                    }
                                }
                            }
                        }
                    }
                }

                "Family" -> {
                    val hasDiamond4 = account.chancePoints >= ZyroCatalog.DIAMOND_4_CHANCE
                    val canAffordFamily = account.goldCoins >= ZyroCatalog.FAMILY_CREATE_COST
                    val d4Progress = (account.chancePoints.toFloat() / ZyroCatalog.DIAMOND_4_CHANCE.toFloat()).coerceIn(0f, 1f)
                    val myFamily = families.firstOrNull { it.id == account.familyId }

                    // Diamond 4 Gate & Family Leader Creation Card
                    item {
                        Surface(
                            color = MidnightSurface,
                            shape = MaterialTheme.shapes.extraLarge,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (hasDiamond4) ChampagneGold else ElectricCyan.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(if (hasDiamond4) ChampagneGold.copy(alpha = 0.2f) else VelvetSlate),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (hasDiamond4) Icons.Filled.Groups else Icons.Filled.Lock,
                                            contentDescription = if (hasDiamond4) "Family unlocked" else "Diamond 4 required",
                                            tint = if (hasDiamond4) ChampagneGold else ElectricCyan
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            if (hasDiamond4) "💎 Diamond 4 Unlocked!" else "Create a Family (Locked)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (hasDiamond4) ChampagneGold else TextPrimary
                                        )
                                        Text(
                                            "Requires 30,000 Charm (Diamond 4) + 12,800 Gold",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { d4Progress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = if (hasDiamond4) EmeraldPulse else ElectricCyan,
                                    trackColor = VelvetSlate
                                )
                                Text(
                                    "${account.chancePoints} / ${ZyroCatalog.DIAMOND_4_CHANCE} Charm · Wallet: ${account.goldCoins} / ${ZyroCatalog.FAMILY_CREATE_COST} Gold",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasDiamond4) EmeraldPulse else TextSecondary
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { showCreateFamilyDialog = true },
                                        enabled = hasDiamond4 && canAffordFamily,
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("create_family_button")
                                    ) {
                                        Text(
                                            when {
                                                !hasDiamond4 -> "Need Diamond 4"
                                                !canAffordFamily -> "Need 12,800 G"
                                                else -> "Create Family"
                                            },
                                            maxLines = 1
                                        )
                                    }
                                    if (!hasDiamond4 || !canAffordFamily) {
                                        OutlinedButton(
                                            onClick = onOpenStore,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Store", maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Single unified Family entry (duplicate FamilyHubExpandedCard removed per Part 6 #21)
                    if (myFamily != null) {
                        item {
                            var showFullFamilyHub by remember { mutableStateOf(false) }
                            val fm = remember(myFamily.activityPoints, myFamily.level) {
                                com.example.data.computeFamilyMilestone(myFamily.activityPoints, myFamily.level.toInt())
                            }
                            Surface(
                                color = MidnightSurface,
                                shape = MaterialTheme.shapes.large,
                                border = androidx.compose.foundation.BorderStroke(1.2.dp, ChampagneGold.copy(0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    UserAvatarCircle(myFamily.crestEmoji.ifBlank { "🛡️" }, myFamily.photoUrl, size = 48.dp, borderColor = ChampagneGold)
                                    Column(Modifier.weight(1f)) {
                                        Text(myFamily.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1)
                                        Text("Lv.${fm.effectiveLevel} • ${fm.currentPoints} / ${fm.nextMilestone}", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { showFullFamilyHub = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                        modifier = Modifier.height(48.dp).testTag("open_full_family_hub_btn")
                                    ) {
                                        Text("Open", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                            if (showFullFamilyHub) {
                                FamilyHubDialog(
                                    account = account,
                                    family = myFamily,
                                    allFamilies = families,
                                    onDonate = { fam, amt -> onDonateFamilyFund(fam, amt) },
                                    onRunGacha = onRunFamilyGacha,
                                    onUpgrade = { fam -> onDonateFamilyFund(fam, 1_000L) },
                                    onSteal = { fam -> onDonateFamilyFund(fam, 0L) },
                                    onOpenFamilyShop = { showFullFamilyHub = false; onOpenStore() },
                                    onToast = onToast,
                                    onDismiss = { showFullFamilyHub = false }
                                )
                            }
                        }
                    }

                    item {
                        Text("Top Families Leaderboard", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    }
                    if (families.isEmpty()) {
                        item {
                            EmptyHintCard("No Families created yet. Be the first Diamond 4 (30,000 Charm) player to found a Family for 12,800 Gold!")
                        }
                    } else {
                        items(families, key = { it.id }) { fam ->
                            val isOwner = fam.leaderUid == account.userId
                            val isMine = fam.id == account.familyId || isOwner
                            Surface(
                                color = MidnightSurface,
                                shape = MaterialTheme.shapes.large,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isMine) ChampagneGold else SubtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(fam.crestEmoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fam.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text("${fam.memberCount} members · ${fam.totalPoints} pts", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    when {
                                        isOwner -> Text("OWNER", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, fontWeight = FontWeight.Black)
                                        isMine -> Text("JOINED", style = MaterialTheme.typography.labelSmall, color = EmeraldPulse, fontWeight = FontWeight.Bold)
                                        account.familyId.isNotBlank() -> Text("MEMBER", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        else -> OutlinedButton(
                                            onClick = { onJoinFamily(fam) },
                                            modifier = Modifier.height(48.dp)
                                        ) { Text("Join") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPostDialog) {
        var caption by remember { mutableStateOf("") }
        var tag by remember { mutableStateOf("Lounge") }
        var visibility by remember { mutableStateOf("PUBLIC") }
        AlertDialog(
            onDismissRequest = { showPostDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Share Movement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { if (it.length <= 500) caption = it },
                        label = { Text("What's happening in ZYRO?") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PUBLIC", "FRIENDS", "FAMILY").forEach { v ->
                            FilterChip(selected = visibility == v, onClick = { visibility = v }, label = { Text(v) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPostDialog = false
                    onPublishMovement(caption, tag, visibility)
                }, enabled = caption.isNotBlank()) { Text("Post") }
            },
            dismissButton = { TextButton(onClick = { showPostDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCpDialog) {
        var partnerId by remember { mutableStateOf("") }
        var selectedRing by remember { mutableStateOf(ZyroCatalog.rings.first()) }
        AlertDialog(
            onDismissRequest = { showCpDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Select Ring & Partner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = partnerId,
                        onValueChange = { partnerId = it },
                        label = { Text("Partner ZYRO ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ZyroCatalog.rings.forEach { ring ->
                        Surface(
                            color = if (selectedRing.id == ring.id) RoseContainer else VelvetSlate,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth().clickable { selectedRing = ring }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${ring.emoji} ${ring.name}", style = MaterialTheme.typography.titleSmall)
                                Text("${ring.goldPrice} Gold", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCpDialog = false
                        onLinkCp(partnerId, selectedRing)
                    },
                    enabled = partnerId.trim().length >= 3,
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = ObsidianVoid)
                ) { Text("Link (${selectedRing.goldPrice} G)") }
            },
            dismissButton = { TextButton(onClick = { showCpDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCreateFamilyDialog) {
        var famName by remember { mutableStateOf("") }
        var tagline by remember { mutableStateOf("") }
        var crest by remember { mutableStateOf(ZyroCatalog.familyCrestChoices.first()) }
        AlertDialog(
            onDismissRequest = { showCreateFamilyDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Create Official Family (12,800 G)", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "💎 Diamond 4 verified! Creating a Family makes you the permanent Family Leader.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldPulse
                    )
                    OutlinedTextField(
                        value = famName,
                        onValueChange = { if (it.length <= 40) famName = it },
                        label = { Text("Family Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tagline,
                        onValueChange = { if (it.length <= 160) tagline = it },
                        label = { Text("Family Motto / Tagline") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ZyroCatalog.familyCrestChoices) { em ->
                            FilterChip(
                                selected = crest == em,
                                onClick = { crest = em },
                                label = { Text(em, fontSize = 18.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreateFamilyDialog = false
                        onCreateFamily(famName, crest, tagline)
                    },
                    enabled = famName.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid)
                ) { Text("Found (12,800 G)") }
            },
            dismissButton = { TextButton(onClick = { showCreateFamilyDialog = false }) { Text("Cancel") } }
        )
    }

    if (showNearbyTipDialog) {
        AlertDialog(
            onDismissRequest = { showNearbyTipDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Tip", color = ChampagneGold) },
            text = {
                Text(
                    "The Nearby feature will acquire your location and save it for a while. You can delete the location data manually in My Profile → Settings → Privacy at any time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                    onClick = {
                        nearbyConsentGranted = true
                        showNearbyTipDialog = false
                        selectedTab = "Nearby"
                    }
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showNearbyTipDialog = false }) { Text("Cancel") }
            }
        )
    }
}
