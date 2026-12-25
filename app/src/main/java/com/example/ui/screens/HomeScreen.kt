package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppConfigDoc
import com.example.data.BonusOfferPrefs
import com.example.data.EventItem
import com.example.data.FamilyDoc
import com.example.data.GameCatalogItem
import com.example.data.PublicProfile
import com.example.data.RoomDoc
import com.example.data.SocialCatalog
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.data.ZyroGameCard
import com.example.ui.theme.ChampagneGold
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

private var firstRechargePopupShownThisSession = false

@Composable
fun HomeScreen(
    account: UserAccount,
    rooms: List<RoomDoc>,
    profiles: List<PublicProfile>,
    events: List<EventItem>,
    families: List<FamilyDoc> = emptyList(),
    unreadNotifs: Int,
    announcementBanner: String = "",
    maintenanceMode: Boolean = false,
    rebatePercent: Long = 20L,
    rechargeWebsiteUrl: String = "",
    appConfig: AppConfigDoc = AppConfigDoc(),
    onClaimDaily: () -> Unit,
    onClaimWeeklyBonus: (ZyroCatalog.WeeklyBonusSpec) -> Unit = {},
    onCompleteTask: (String, Long) -> Unit,
    onClaimEventMilestone: (milestoneId: String, title: String, bonusGold: Long) -> Unit = { _, t, g -> onCompleteTask("Event Milestone: $t", g) },
    onJoinRoom: (RoomDoc) -> Unit,
    onStartDirectChat: (PublicProfile) -> Unit = {},
    onOpenFriends: () -> Unit = {},
    onOpenNotifications: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenShop: () -> Unit = {},
    onReportUser: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedRankingTab by remember { mutableStateOf("Top Players") }
    val rankingTabs = listOf("Top Players", "Celebrities", "Top Rooms", "Daily Gifters")
    var selectedEvent by remember { mutableStateOf<EventItem?>(null) }
    var downloadingGame by remember { mutableStateOf<GameCatalogItem?>(null) }
    var playingGame by remember { mutableStateOf<GameCatalogItem?>(null) }
    var selectedZyroGame by remember { mutableStateOf<ZyroGameCard?>(null) }
    var optInDiscovery by remember { mutableStateOf(false) }
    var showRankingsDialog by remember { mutableStateOf(false) }
    var inspectedRankingProfile by remember { mutableStateOf<PublicProfile?>(null) }
    var showOnlineFriendsDialog by remember { mutableStateOf(false) }
    val todayKey = remember { DailyTaskPrefs.todayKey() }
    var showTasksDialog by remember { mutableStateOf(false) }
    var showEventCenterDialog by remember { mutableStateOf(false) }
    var claimedTaskIds by remember(account.userId, todayKey) {
        mutableStateOf(DailyTaskPrefs.getClaimedTaskIds(context, account.userId, todayKey))
    }
    var claimedChestIds by remember(account.userId, todayKey) {
        mutableStateOf(DailyTaskPrefs.getClaimedChestIds(context, account.userId, todayKey))
    }
    var dailyActiveness by remember(account.userId, todayKey) {
        mutableStateOf(DailyTaskPrefs.getDailyActiveness(context, account.userId, todayKey))
    }
    var familyActiveness by remember(account.userId, todayKey) {
        mutableStateOf(DailyTaskPrefs.getFamilyActiveness(context, account.userId, todayKey))
    }
    var familyCoinsBalance by remember { mutableStateOf(73) }
    var rewardPopupItems by remember { mutableStateOf<List<RewardTileItem>?>(null) }
    var rewardPopupSubtitle by remember { mutableStateOf("") }
    var recentGameIds by remember { mutableStateOf(listOf("shadow_clue", "royal_ludo")) }

    val dailyLoginDoneToday = account.lastDailyClaimDay == todayKey ||
        DailyTaskPrefs.isAutoLoginDoneToday(context, account.userId, todayKey) ||
        "d_login" in claimedTaskIds
    var hardWorkFrameActive by remember(account.userId) {
        mutableStateOf(DailyTaskPrefs.hasActiveHardWorkFrame(context, account.userId))
    }

    val badge = ZyroCatalog.badgeForChance(account.chancePoints)

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        com.example.ui.theme.AuroraTop,
                        com.example.ui.theme.AuroraMid,
                        com.example.ui.theme.AuroraBottom
                    )
                )
            ),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // WePlay-inspired Clean Header: User Avatar + ZYRO Logo + Gold Pill + Events Star
        item {
            val isVip = ZyroCatalog.isUserVipActive(account)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        UserAvatarCircle(
                            avatarEmoji = account.avatarEmoji,
                            customDpUri = account.customDpUri,
                            size = 46.dp,
                            borderColor = if (isVip) Color(0xFFE11D48) else if (hardWorkFrameActive) ElectricCyan else ChampagneGold
                        )
                        if (hardWorkFrameActive) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .border(
                                        2.5.dp,
                                        Brush.sweepGradient(listOf(com.example.ui.theme.StarYellow, ElectricCyan, RoseQuartz)),
                                        CircleShape
                                    )
                            )
                        }
                        AsyncImage(
                            model = R.drawable.zyro_logo_fg,
                            contentDescription = "ZYRO Crown",
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .border(1.dp, ChampagneGold, CircleShape)
                                .align(Alignment.BottomEnd),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .clickable { onOpenStore() }
                            .testTag("home_recharge_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = "Open recharge store", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${account.goldCoins}  +",
                                style = MaterialTheme.typography.titleSmall,
                                color = com.example.ui.theme.StarYellow,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = { showEventCenterDialog = true },
                        modifier = Modifier.testTag("home_events_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            EventsBadgeIcon3D(size = 22.dp)
                            Text("Events", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 9.sp)
                        }
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Box {
                            Icon(
                                Icons.Filled.Notifications,
                                contentDescription = "Agent notifications",
                                tint = if (unreadNotifs > 0) ElectricCyan else TextSecondary
                            )
                            if (unreadNotifs > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(RoseQuartz)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick 3D Pedestal Action Orbs: Ranking / Tasks / Shop / Friends (matching 3D luxury quality)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HomeOrbButton3D(
                    label = "Ranking",
                    gradientTop = Color(0xFF5B3B12),
                    gradientBottom = Color(0xFF1F1407),
                    glowColor = Color(0xFFFACC15),
                    onClick = { showRankingsDialog = true }
                ) { RankingCrownIcon3D(size = 38.dp) }

                HomeOrbButton3D(
                    label = "Tasks",
                    gradientTop = Color(0xFF1E3A8A),
                    gradientBottom = Color(0xFF0B1638),
                    glowColor = Color(0xFF38BDF8),
                    onClick = { showTasksDialog = true }
                ) { TasksBoardIcon3D(size = 38.dp) }

                HomeOrbButton3D(
                    label = "Shop",
                    gradientTop = Color(0xFF6B21A8),
                    gradientBottom = Color(0xFF2E1042),
                    glowColor = Color(0xFFF97316),
                    onClick = { onOpenShop() }
                ) { ShopStorefrontIcon3D(size = 40.dp) }

                HomeOrbButton3D(
                    label = "Friends",
                    gradientTop = Color(0xFF0F766E),
                    gradientBottom = Color(0xFF062C2B),
                    glowColor = Color(0xFF34D399),
                    onClick = { onOpenFriends() }
                ) { FriendsEmblemIcon3D(size = 38.dp) }
            }
        }

        if (maintenanceMode || announcementBanner.isNotBlank()) {
            item {
                Surface(
                    color = if (maintenanceMode) com.example.ui.theme.CrimsonAlert.copy(alpha = 0.16f) else GoldContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (maintenanceMode) com.example.ui.theme.CrimsonAlert else ChampagneGold
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (maintenanceMode) "⚠️ Maintenance Mode: ${announcementBanner.ifBlank { "Scheduled updates in progress." }}" else "📢 $announcementBanner",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (maintenanceMode) com.example.ui.theme.CrimsonAlert else ChampagneGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Weekly Value Packs moved inside the floating BONUS overlay per design request.

        // WePlay-Style 2-Column Games Arena Grid + Game Room shortcut
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Games", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.clickable {
                            val gr = rooms.firstOrNull { it.category == "GAME" }
                            if (gr != null) onJoinRoom(gr) else onToast("Create a Game Room in Voice Room (+)!")
                        }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.SportsEsports, contentDescription = "Game Room", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Game Room", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                // Recently played strip
                val recentGames = remember(recentGameIds) {
                    recentGameIds.mapNotNull { id -> SocialCatalog.zyroGamesCatalog.firstOrNull { it.id == id } }
                }
                if (recentGames.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Recently played :", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(recentGames, key = { it.id }) { rg ->
                                val isLiveGame = rg.id == "shadow_clue" || rg.id == "royal_ludo"
                                Surface(
                                    color = MidnightSurface,
                                    shape = RoundedCornerShape(50),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isLiveGame) EmeraldPulse.copy(0.75f) else ChampagneGold.copy(0.35f)),
                                    modifier = Modifier
                                        .clickable {
                                            if (isLiveGame) {
                                                recentGameIds = (listOf(rg.id) + recentGameIds).distinct().take(4)
                                                selectedZyroGame = rg
                                            } else {
                                                onToast("Coming Soon")
                                            }
                                        }
                                        .testTag("recent_game_${rg.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(rg.emoji, fontSize = 13.sp)
                                        Text(
                                            if (isLiveGame) rg.name else "${rg.name} · Coming Soon",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // Featured 3D VIP Live Multiplayer Game Banner: Who is the Spy
                val featuredGame = SocialCatalog.zyroGamesCatalog.first()
                FeaturedSpyHeroCard3D(
                    featuredGame = featuredGame,
                    onClick = {
                        recentGameIds = (listOf(featuredGame.id) + recentGameIds).distinct().take(4)
                        selectedZyroGame = featuredGame
                    }
                )

                // All other games rendered as full-bleed 3D VIP CGI cards with "Coming Soon" — tap shows message only
                SocialCatalog.zyroGamesCatalog.drop(1).chunked(2).forEach { pair ->
                    val isWideRow = pair.size == 1
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { gameCard ->
                            val isLive = gameCard.id == "shadow_clue" || gameCard.id == "royal_ludo"
                            VipGameCard3D(
                                gameCard = gameCard,
                                isLive = isLive,
                                isWide = isWideRow,
                                onClick = {
                                    if (isLive) {
                                        recentGameIds = (listOf(gameCard.id) + recentGameIds).distinct().take(4)
                                        selectedZyroGame = gameCard
                                    } else {
                                        onToast("Coming Soon")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Explore preview card (active user with green "In Voice Room" pill)
                val exploreProfile = profiles.firstOrNull { it.userId != account.userId && it.onlineVisible }
                    ?: profiles.firstOrNull { it.userId != account.userId }
                val liveRoomForExplore = rooms.firstOrNull { it.id == exploreProfile?.activeRoomId } ?: rooms.firstOrNull()
                Surface(
                    color = MidnightSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPulse.copy(0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (liveRoomForExplore != null) onJoinRoom(liveRoomForExplore)
                            else showOnlineFriendsDialog = true
                        }
                        .testTag("home_explore_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UserAvatarCircle(
                            avatarEmoji = exploreProfile?.avatarEmoji ?: "🎧",
                            customDpUri = exploreProfile?.customDpUri.orEmpty(),
                            size = 44.dp,
                            borderColor = EmeraldPulse
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Explore", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                            Text(
                                exploreProfile?.displayName ?: "Live Lounge Host",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(color = EmeraldPulse.copy(0.2f), shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPulse)) {
                            Text(
                                "🎙 In Voice Room",
                                color = EmeraldPulse,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Event banner shown strictly when the Owner publishes a live event in Owner Panel
        val heroEvent = events.firstOrNull { it.status.equals("PUBLISHED", ignoreCase = true) }
        if (heroEvent != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2B175A), Color(0xFF1A1F36), Color(0xFF3A1D47))
                            )
                        )
                        .border(1.dp, ChampagneGold.copy(alpha = 0.45f), MaterialTheme.shapes.extraLarge)
                        .clickable { showEventCenterDialog = true }
                        .testTag("featured_event_banner")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = EmeraldPulse.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPulse)
                        ) {
                            Text(
                                text = heroEvent.theme.uppercase().ifBlank { "LIVE EVENT" },
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPulse,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = heroEvent.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = heroEvent.rewardSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        // Daily Login Streak & Quick Tasks
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Daily Login Streak", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Day ${account.loginStreak}/7 · Day 7 unlocks a 7-day Frame",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (!dailyLoginDoneToday) {
                            Button(
                                onClick = {
                                    DailyTaskPrefs.markAutoLoginDoneToday(context, account.userId, todayKey)
                                    val updated = claimedTaskIds + "d_login"
                                    claimedTaskIds = updated
                                    DailyTaskPrefs.saveClaimedTaskIds(context, account.userId, updated, todayKey)
                                    onClaimDaily()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                                modifier = Modifier.height(48.dp).testTag("claim_daily_button")
                            ) {
                                Text("Claim", style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            Surface(
                                color = EmeraldPulse.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    "✓ Claimed Today",
                                    color = EmeraldPulse,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ZyroCatalog.dailyStreakRewards.size) { index ->
                            val day = index + 1
                            val amount = ZyroCatalog.dailyStreakRewards[index]
                            val reached = day <= account.loginStreak.toInt()
                            Surface(
                                color = if (reached) GoldContainer else VelvetSlate,
                                shape = MaterialTheme.shapes.medium,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (reached) ChampagneGold else SubtleBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("D$day", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        if (day == 7) "20/Frame" else "+$amount",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (reached) ChampagneGold else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    val quickPlayDone = "q_play" in claimedTaskIds
                    val quickVisitDone = "q_visit" in claimedTaskIds
                    if (!quickPlayDone || !quickVisitDone) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!quickPlayDone) {
                                OutlinedButton(
                                    onClick = {
                                        val updated = claimedTaskIds + "q_play"
                                        claimedTaskIds = updated
                                        DailyTaskPrefs.saveClaimedTaskIds(context, account.userId, updated, todayKey)
                                        onCompleteTask("Play a quick game", 5L)
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Filled.SportsEsports, contentDescription = "Play task", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play (+5)", maxLines = 1)
                                }
                            }
                            if (!quickVisitDone) {
                                OutlinedButton(
                                    onClick = {
                                        val updated = claimedTaskIds + "q_visit"
                                        claimedTaskIds = updated
                                        DailyTaskPrefs.saveClaimedTaskIds(context, account.userId, updated, todayKey)
                                        onCompleteTask("Check Voice Rooms", 10L)
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Mic, contentDescription = "Visit task", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Visit (+10)", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Rankings Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = "Top Creators", tint = ChampagneGold, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Top Creators & Rooms", style = MaterialTheme.typography.titleLarge)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(rankingTabs) { tab ->
                        FilterChip(
                            selected = selectedRankingTab == tab,
                            onClick = { selectedRankingTab = tab },
                            label = { Text(tab) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold.copy(alpha = 0.2f),
                                selectedLabelColor = ChampagneGold
                            )
                        )
                    }
                }

                if (selectedRankingTab == "Top Rooms") {
                    if (rooms.isEmpty()) {
                        EmptyHintCard("No active rooms yet. Open Voice Room (+) to create one!")
                    } else {
                        rooms.take(3).forEachIndexed { idx, room ->
                            Surface(
                                color = MidnightSurface,
                                shape = MaterialTheme.shapes.medium,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJoinRoom(room) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (idx < 3) {
                                        RankMedalIcon3D(rank = idx + 1, size = 30.dp)
                                    } else {
                                        Text(
                                            "#${idx + 1}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChampagneGold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            RoomLevelBadge(level = room.level.toInt())
                                            Text(
                                                room.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                        }
                                        Text("${room.points} pts · ${room.activeCount} live", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Join room", tint = ElectricCyan)
                                }
                            }
                        }
                    }
                } else {
                    val rankedProfiles = profiles.sortedByDescending { it.chancePoints }.take(4)
                    if (rankedProfiles.isEmpty()) {
                        EmptyHintCard("Rankings fill up as community members join ZYRO.")
                    } else {
                        rankedProfiles.forEachIndexed { idx, prof ->
                            Surface(
                                color = MidnightSurface,
                                shape = MaterialTheme.shapes.medium,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (idx == 0) ChampagneGold.copy(alpha = 0.55f) else SubtleBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { inspectedRankingProfile = prof }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (idx < 3) {
                                        RankMedalIcon3D(rank = idx + 1, size = 30.dp)
                                    } else {
                                        Text(
                                            "#${idx + 1}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ElectricCyan
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    UserAvatarCircle(
                                        avatarEmoji = prof.avatarEmoji,
                                        customDpUri = prof.customDpUri,
                                        size = 42.dp,
                                        borderColor = if (ZyroCatalog.isProfileVipActive(prof.vipExpiresAtMs)) Color(0xFFE11D48) else SubtleBorder
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                prof.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (ZyroCatalog.isProfileVipActive(prof.vipExpiresAtMs)) Color(0xFFE11D48) else com.example.ui.theme.TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (prof.onlineVisible) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(Modifier.size(8.dp).clip(CircleShape).background(ElectricCyan))
                                            }
                                        }
                                        Text("${prof.zyroId} · ${prof.idBadge} · ${prof.chancePoints} Charm", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Friends & Family Activity (respects Invisible/Hide Activity)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Groups, contentDescription = "Friends and Family", tint = ElectricCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Friends & Family Activity", style = MaterialTheme.typography.titleLarge)
                }
                val visibleFriends = profiles.filter { it.onlineVisible }
                if (visibleFriends.isEmpty()) {
                    EmptyHintCard("No friends visibly active right now. Invisible mode is always respected.")
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(visibleFriends.take(8)) { friend ->
                            val fVipActive = ZyroCatalog.isProfileVipActive(friend.vipExpiresAtMs)
                            val fVipLv = friend.vipLevel.toInt().coerceIn(1, 11)
                            Surface(
                                color = MidnightSurface,
                                shape = MaterialTheme.shapes.large,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (fVipActive) ChampagneGold.copy(alpha = 0.7f) else SubtleBorder
                                ),
                                modifier = Modifier.width(148.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box {
                                        UserAvatarCircle(
                                            avatarEmoji = friend.avatarEmoji,
                                            customDpUri = friend.customDpUri,
                                            size = 48.dp,
                                            borderColor = if (fVipActive) ChampagneGold else SubtleBorder,
                                            borderWidth = 1.5.dp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(ElectricCyan)
                                                .border(2.dp, MidnightSurface, CircleShape)
                                                .align(Alignment.BottomEnd)
                                        )
                                    }
                                    VipDisplayNameText(
                                        name = friend.displayName,
                                        isVipActive = fVipActive,
                                        vipLevel = fVipLv,
                                        style = MaterialTheme.typography.titleSmall,
                                        onLightBg = false
                                    )
                                    if (fVipActive) {
                                        VipLevelTagPill(isVipActive = true, vipLevel = fVipLv, compact = true)
                                    }
                                    Text(
                                        friend.zyroId.ifBlank { "Online" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Broad Games Catalogue
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.SportsEsports, contentDescription = "Games catalogue", tint = EmeraldPulse, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Games Catalogue", style = MaterialTheme.typography.titleLarge)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ZyroCatalog.gamesCatalogue) { game ->
                        val isSpyCatalog = game.id == "spy"
                        val isLudoCatalog = game.id == "ludo"
                        val isLiveCatalog = isSpyCatalog || isLudoCatalog
                        Surface(
                            color = MidnightSurface,
                            shape = MaterialTheme.shapes.large,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isLiveCatalog) EmeraldPulse.copy(0.75f) else SubtleBorder),
                            modifier = Modifier
                                .width(156.dp)
                                .clickable {
                                    when {
                                        isSpyCatalog -> selectedZyroGame = SocialCatalog.zyroGamesCatalog.firstOrNull { it.id == "shadow_clue" }
                                        isLudoCatalog -> selectedZyroGame = SocialCatalog.zyroGamesCatalog.firstOrNull { it.id == "royal_ludo" }
                                        else -> onToast("Coming Soon")
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(game.emoji, fontSize = 28.sp)
                                    Surface(
                                        color = if (isLiveCatalog) EmeraldPulse.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            if (isLiveCatalog) "LIVE" else "Coming Soon",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isLiveCatalog) EmeraldPulse else ChampagneGold,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(game.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(game.genre, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Opt-In Discover Users (never exposes precise location)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOff, contentDescription = "Opt-in discovery", tint = TextSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Discover Nearby (Opt-in)", style = MaterialTheme.typography.titleMedium)
                        }
                        TextButton(onClick = { optInDiscovery = !optInDiscovery }) {
                            Text(if (optInDiscovery) "Hide" else "Enable")
                        }
                    }
                    Text(
                        "Precise location is never exposed publicly. Block and report controls stay one tap away.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    if (optInDiscovery) {
                        profiles.filter { it.userId != account.userId }.take(3).forEach { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(p.avatarEmoji, fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text("${p.zyroId} · Location hidden", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                IconButton(onClick = { onReportUser(p.zyroId) }) {
                                    Icon(Icons.Filled.Flag, contentDescription = "Report user", tint = RoseQuartz)
                                }
                                IconButton(onClick = { onToast("Blocked ${p.displayName}") }) {
                                    Icon(Icons.Filled.Block, contentDescription = "Block user", tint = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    }

    selectedEvent?.let { ev ->
        AlertDialog(
            onDismissRequest = { selectedEvent = null },
            containerColor = MidnightSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Verified, contentDescription = "Transparent event", tint = ChampagneGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(ev.title)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ev.description, style = MaterialTheme.typography.bodyMedium)
                    Text("Milestones & Reward: ${ev.rewardSummary} (Target: ${ev.milestoneTarget})", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                    Text("Window: ${ev.startLabel} – ${ev.endLabel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("Rules: ${ev.rulesText}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("Non-cash virtual rewards only. No wagering or exploitative spend pressure.", style = MaterialTheme.typography.bodySmall, color = EmeraldPulse)
                }
            },
            confirmButton = {
                Button(onClick = { selectedEvent = null }) { Text("Got it") }
            }
        )
    }

    downloadingGame?.let { game ->
        GameResourceDownloadDialog(
            game = game,
            onReady = {
                downloadingGame = null
                playingGame = game
            },
            onDismiss = { downloadingGame = null }
        )
    }

    playingGame?.let { game ->
        PlayableMiniGameDialog(
            game = game,
            onDismiss = { playingGame = null },
            onWinReward = { rewardTitle, coins ->
                onCompleteTask(rewardTitle, coins)
            }
        )
    }

    if (showRankingsDialog) {
        CinematicRankingsDialog(
            account = account,
            profiles = profiles,
            rooms = rooms,
            families = families,
            onOpenRoom = onJoinRoom,
            onDismiss = { showRankingsDialog = false }
        )
    }

    if (showOnlineFriendsDialog) {
        OnlineFriendsDialog(
            currentUid = account.userId,
            profiles = profiles,
            rooms = rooms,
            onOpenRoom = onJoinRoom,
            onStartChat = onStartDirectChat,
            onDismiss = { showOnlineFriendsDialog = false }
        )
    }

    selectedZyroGame?.let { gameCard ->
        when (gameCard.id) {
            "shadow_clue" -> {
                SpyMultiplayerDialog(
                    account = account,
                    livekitUrl = appConfig.livekitUrl,
                    tokenServerUrl = appConfig.livekitTokenServerUrl,
                    onToast = onToast,
                    onDismiss = { selectedZyroGame = null }
                )
            }
            "royal_ludo" -> {
                RoyalLudoDialog(
                    account = account,
                    serverBaseUrl = appConfig.paymentServerUrl,
                    livekitUrl = appConfig.livekitUrl,
                    tokenServerUrl = appConfig.livekitTokenServerUrl,
                    onToast = onToast,
                    onDismiss = { selectedZyroGame = null }
                )
            }
            else -> {
                selectedZyroGame = null
                onToast("Coming Soon")
            }
        }
    }

    if (showTasksDialog) {
        TasksCenterDialog(
            account = account,
            claimedTaskIds = claimedTaskIds,
            claimedChestIds = claimedChestIds,
            dailyActiveness = dailyActiveness,
            familyActiveness = familyActiveness,
            familyCoinsBalance = familyCoinsBalance,
            familyFundLabel = "104.9k",
            onClaimTask = { task ->
                if (task.id !in claimedTaskIds) {
                    val updated = claimedTaskIds + task.id
                    claimedTaskIds = updated
                    DailyTaskPrefs.saveClaimedTaskIds(context, account.userId, updated, todayKey)
                    if (task.tab == "Family") {
                        familyActiveness = (familyActiveness + task.activenessReward).coerceAtMost(100)
                        DailyTaskPrefs.saveFamilyActiveness(context, account.userId, familyActiveness, todayKey)
                        familyCoinsBalance += task.familyCoinsReward
                    } else if (task.activenessReward > 0) {
                        dailyActiveness = (dailyActiveness + task.activenessReward).coerceAtMost(100)
                        DailyTaskPrefs.saveDailyActiveness(context, account.userId, dailyActiveness, todayKey)
                    }
                    onCompleteTask(task.title, task.goldReward)
                    rewardPopupSubtitle = task.title
                    rewardPopupItems = buildList {
                        add(RewardTileItem("🪙", "+${task.goldReward}", "Gold"))
                        if (task.expReward > 0L) add(RewardTileItem("⭐", "+${task.expReward}", "EXP"))
                        if (task.familyCoinsReward > 0) {
                            add(RewardTileItem("💠", "+${task.familyCoinsReward}", "Fam Coins"))
                        } else if (task.activenessReward > 0) {
                            add(RewardTileItem("⚡", "+${task.activenessReward}", "Activeness"))
                        }
                    }
                }
            },
            onClaimChest = { chestId, threshold, isFamily ->
                if (chestId !in claimedChestIds) {
                    val updatedChests = claimedChestIds + chestId
                    claimedChestIds = updatedChests
                    DailyTaskPrefs.saveClaimedChestIds(context, account.userId, updatedChests, todayKey)
                    val bonusGold = threshold.toLong()
                    onCompleteTask("${if (isFamily) "Family" else "Daily"} Chest $threshold", bonusGold)
                    if (isFamily) familyCoinsBalance += 25
                    rewardPopupSubtitle = "${if (isFamily) "Family" else "Daily"} Activeness $threshold Chest"
                    rewardPopupItems = buildList {
                        add(RewardTileItem("🪙", "+$bonusGold", "Gold"))
                        if (isFamily) add(RewardTileItem("🏦", "+250", "Fam Fund"))
                        add(RewardTileItem("🎁", "1", "Lucky Gift"))
                    }
                }
            },
            onClaimAll = { claimable ->
                val fresh = claimable.filter { it.id !in claimedTaskIds }
                if (fresh.isNotEmpty()) {
                    val updated = claimedTaskIds + fresh.map { it.id }
                    claimedTaskIds = updated
                    DailyTaskPrefs.saveClaimedTaskIds(context, account.userId, updated, todayKey)
                    val totalGold = fresh.sumOf { it.goldReward }
                    val totalExp = fresh.sumOf { it.expReward }
                    val totalAct = fresh.sumOf { it.activenessReward }
                    val totalFamCoins = fresh.sumOf { it.familyCoinsReward }
                    val isFam = fresh.first().tab == "Family"
                    if (isFam) {
                        familyActiveness = (familyActiveness + totalAct).coerceAtMost(100)
                        DailyTaskPrefs.saveFamilyActiveness(context, account.userId, familyActiveness, todayKey)
                        familyCoinsBalance += totalFamCoins
                    } else {
                        dailyActiveness = (dailyActiveness + totalAct).coerceAtMost(100)
                        DailyTaskPrefs.saveDailyActiveness(context, account.userId, dailyActiveness, todayKey)
                    }
                    onCompleteTask("Claimed ${fresh.size} tasks", totalGold)
                    rewardPopupSubtitle = "Claimed ${fresh.size} rewards!"
                    rewardPopupItems = listOf(
                        RewardTileItem("🪙", "+$totalGold", "Gold"),
                        RewardTileItem("⭐", "+$totalExp", "EXP"),
                        if (totalFamCoins > 0) RewardTileItem("💠", "+$totalFamCoins", "Fam Coins")
                        else RewardTileItem("⚡", "+$totalAct", "Activeness")
                    )
                }
            },
            onNavigateTarget = { target ->
                when {
                    target.startsWith("GAME_") -> {
                        val gId = target.removePrefix("GAME_").lowercase()
                        val match = SocialCatalog.zyroGamesCatalog.firstOrNull { it.id == gId }
                            ?: SocialCatalog.zyroGamesCatalog.first()
                        recentGameIds = (listOf(match.id) + recentGameIds).distinct().take(4)
                        selectedZyroGame = match
                    }
                    target == "ROOM" -> {
                        rooms.firstOrNull()?.let(onJoinRoom) ?: onToast("Open Voice Room tab to join a lounge!")
                    }
                    target == "FRIENDS" -> onOpenFriends()
                    target == "STORE" -> onOpenStore()
                    else -> onToast("Task ready — keep exploring ZYRO!")
                }
            },
            onDismiss = { showTasksDialog = false }
        )
    }

    if (showEventCenterDialog) {
        ZyroEventCenterDialog(
            account = account,
            profiles = profiles,
            rooms = rooms,
            publishedEvents = events.filter { it.status == "PUBLISHED" },
            onClaimMilestoneReward = { title, bonusGold ->
                onCompleteTask("Event Milestone: $title", bonusGold)
            },
            onClaimMilestoneWithId = onClaimEventMilestone,
            onOpenRoom = onJoinRoom,
            onOpenStore = onOpenStore,
            onDismiss = { showEventCenterDialog = false }
        )
    }

    rewardPopupItems?.let { items ->
        YouGotRewardDialog(
            rewards = items,
            subtitle = rewardPopupSubtitle,
            onDismiss = { rewardPopupItems = null }
        )
    }

    inspectedRankingProfile?.let { prof ->
        val friendRec = com.example.data.FriendRecord(
            userId = prof.userId,
            zyroId = prof.zyroId.ifBlank { prof.userId.take(8) },
            displayName = prof.displayName.ifBlank { "ZYRO Player" },
            avatarEmoji = prof.avatarEmoji.ifBlank { "✨" },
            customDpUri = prof.customDpUri,
            bio = prof.bio,
            country = prof.country,
            charmPoints = prof.chancePoints,
            level = charmLevelForPoints(prof.chancePoints).coerceAtLeast(1),
            isVip = ZyroCatalog.isProfileVipActive(prof.vipExpiresAtMs),
            online = prof.onlineVisible,
            familyName = prof.familyName,
            equippedFrameId = prof.equippedFrameId
        )
        FullPublicProfileDialog(
            viewerAccount = account,
            target = friendRec,
            isSelf = prof.userId == account.userId,
            isFriend = false,
            bffSlots = if (prof.cpPartnerName.isNotBlank()) {
                listOf(
                    com.example.data.BffSlotItem("b1", "CP", "CP", level = 1, partnerName = prof.cpPartnerName, partnerAvatar = "💖")
                )
            } else emptyList(),
            guards = emptyList(),
            ownedRooms = rooms.filter { it.ownerUid == prof.userId },
            onSendGift = {
                inspectedRankingProfile = null
                val targetRoom = rooms.firstOrNull { it.ownerUid == prof.userId } ?: rooms.firstOrNull()
                if (targetRoom != null) onJoinRoom(targetRoom)
                else onToast("Join a Voice Room to send a gift to ${prof.displayName}!")
            },
            onChat = {
                inspectedRankingProfile = null
                onStartDirectChat(prof)
            },
            onAddFriend = {
                inspectedRankingProfile = null
                onOpenFriends()
            },
            onDeleteFriend = { inspectedRankingProfile = null },
            onEditOwnProfile = { inspectedRankingProfile = null },
            onOpenGuard = { inspectedRankingProfile = null },
            onOpenBff = { inspectedRankingProfile = null },
            onOpenRoom = { r ->
                inspectedRankingProfile = null
                onJoinRoom(r)
            },
            onReport = {
                inspectedRankingProfile = null
                onReportUser(prof.zyroId)
            },
            onBlock = { inspectedRankingProfile = null },
            onChangeAlias = { inspectedRankingProfile = null },
            onToast = onToast,
            onDismiss = { inspectedRankingProfile = null }
        )
    }
}

@Composable
fun EmptyHintCard(text: String) {
    Surface(
        color = MidnightSurface,
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
