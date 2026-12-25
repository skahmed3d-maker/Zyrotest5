package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DestinyChosenConfigDoc
import com.example.data.DestinyChosenParser
import com.example.data.DestinyChosenProgressDoc
import com.example.data.DestinyChosenRepository
import com.example.data.UserAccount
import com.example.data.formatDurationRemaining
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Part 7 #23: Compact bar inside the Gift Panel showing:
 * - My mysterious number / range
 * - Current prize pool
 * - Current rewards with their numbers
 * - Details button
 */
@Composable
fun DestinyChosenGiftBanner(
    config: DestinyChosenConfigDoc,
    progress: DestinyChosenProgressDoc?,
    onOpenDetails: () -> Unit
) {
    if (!config.enabled) return
    val minR = (progress?.currentMin ?: config.mysteryMin).coerceAtLeast(config.mysteryMin)
    val maxR = (progress?.currentMax ?: config.mysteryMax).coerceAtMost(config.mysteryMax)
    val topRewards = remember(config.rewardEntries) {
        DestinyChosenParser.parseRewards(config.rewardEntries).take(2).joinToString(" • ") { "#${it.targetNumber} ${it.rewardCoins}G" }
    }
    Surface(
        color = Color(0xFF331B5C),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ChampagneGold.copy(0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetails() }
            .testTag("destiny_gift_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Destiny #${progress?.lastDrawnNumber?.takeIf { it > 0 } ?: "$minR–$maxR"} • Pool: ${config.prizePoolCoins} G",
                    color = ChampagneGold,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    topRewards.ifBlank { "Mystery: $minR–$maxR • Every 10th Prem: ${config.goldRebateChancePct}% rebate" },
                    color = Color.White.copy(0.85f),
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                Text(
                    "Details",
                    color = ObsidianVoid,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/**
 * Part 7 #23: Upgraded Destiny Chosen Details Sheet:
 * - Animated golden banner, event dates, prize pool
 * - Tabs: Premium Number, Lucky Number, Mysterious Number
 * - Gift card rewards with fortunate numbers, times won & Claim buttons
 * - Hundred-rebate section & record list
 * - Gift Rank: This Week / Last Week, live countdown timer, top 1/2-3/4-10 timed titles
 * - My own rank pinned at the bottom!
 * - Server-only draws (never computed on phone!)
 */
@Composable
fun DestinyChosenEventDialog(
    account: UserAccount,
    config: DestinyChosenConfigDoc,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val repo = remember(context) { DestinyChosenRepository(context) }
    val progress by repo.observeProgress(account.userId).collectAsState(initial = DestinyChosenProgressDoc(uid = account.userId))
    var rewardTab by remember { mutableStateOf("PREMIUM") }
    var rankWeek by remember { mutableStateOf("this_week") }
    val rankings by repo.observeRankings(rankWeek).collectAsState(initial = emptyList())
    var showRules by remember { mutableStateOf(false) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            nowMs = System.currentTimeMillis()
        }
    }
    val glow by rememberInfiniteTransition(label = "dc_banner").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "dc_glow"
    )

    val allRewards = remember(config.rewardEntries) { DestinyChosenParser.parseRewards(config.rewardEntries) }
    val tabRewards = remember(allRewards, rewardTab) { allRewards.filter { it.tab == rewardTab }.take(6) }
    val lotteryGifts = remember(config.lotteryGiftEntries) { DestinyChosenParser.parseGifts(config.lotteryGiftEntries) }
    val myRankIdx = remember(rankings, account.userId) { rankings.indexOfFirst { it.uid == account.userId } }
    val myRankEntry = myRankIdx.takeIf { it >= 0 }?.let { rankings[it] }

    val countdownText = remember(config.endTimeMs, nowMs) {
        if (config.endTimeMs > nowMs) formatDurationRemaining(config.endTimeMs, nowMs)
        else config.endDate.ifBlank { "Weekly Reset" }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF331561), Color(0xFF170B30), Color(0xFF0A0614))))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("destiny_chosen_event_dialog")
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("Destiny Chosen", style = MaterialTheme.typography.titleLarge, color = ChampagneGold, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    IconButton(onClick = { showRules = true }) {
                        Icon(Icons.Filled.Info, contentDescription = "Rules and odds", tint = ElectricCyan)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Animated golden banner
                    item {
                        Surface(
                            color = Color(0xFF2E1757),
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.6.dp, ChampagneGold),
                            modifier = Modifier.fillMaxWidth().graphicsLayer { scaleX = glow; scaleY = glow }
                        ) {
                            Column(
                                Modifier
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF3D1D6B), Color(0xFF5A3714), Color(0xFF3D1D6B))))
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Filled.Casino, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(30.dp))
                                Text("LIVE PRIZE POOL", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${"%,d".format(config.prizePoolCoins)} Gold", color = ChampagneGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
                                Text(
                                    "${config.startDate.ifBlank { "Now" }} → ${config.endDate.ifBlank { "Weekly" }}  •  $countdownText",
                                    color = Color.White.copy(0.88f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    "Your Mystery Range: ${progress.currentMin.coerceAtLeast(config.mysteryMin)} – ${progress.currentMax.coerceAtMost(config.mysteryMax)}",
                                    color = RoseQuartz,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                if (progress.lastDrawnNumber > 0L) {
                                    Text("Last Server Draw: #${progress.lastDrawnNumber}", color = EmeraldPulse, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Lottery gifts strip
                    item {
                        Text("Lottery Gifts", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            lotteryGifts.forEach { g ->
                                Surface(
                                    color = MidnightSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (g.tier == "PREMIUM") ChampagneGold else ElectricCyan),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Surface(color = if (g.tier == "PREMIUM") ChampagneGold else ElectricCyan, shape = RoundedCornerShape(50)) {
                                            Text("Lottery · ${g.tier}", color = ObsidianVoid, fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(g.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                        Text("${g.priceCoins} G (+${config.poolContributionPct}% pool)", color = ChampagneGold, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Exact 3 tabs: Premium Number, Lucky Number, Mysterious Number
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("PREMIUM" to "Premium Number", "LUCKY" to "Lucky Number", "MYSTERY" to "Mysterious Number").forEach { (key, lbl) ->
                                FilterChip(
                                    selected = rewardTab == key,
                                    onClick = { rewardTab = key },
                                    label = { Text(lbl, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    items(tabRewards, key = { it.claimKey }) { r ->
                        val claimed = r.claimKey in progress.claimedRewardKeys
                        val count = if (r.tab == "PREMIUM") progress.premiumGiftsSent else progress.totalLotteryGiftsSent
                        val eligible = count >= r.targetNumber && !claimed
                        val timesWon = if (count >= r.targetNumber) (count / r.targetNumber).coerceAtLeast(1L) else 0L
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (eligible) EmeraldPulse else Color.White.copy(0.1f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text("Fortunate #${r.targetNumber} • ${r.title}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                    Text("Reward: ${r.rewardCoins} G • Times won: $timesWon", color = ChampagneGold, fontSize = 10.sp)
                                }
                                if (claimed) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Claimed", tint = EmeraldPulse)
                                } else {
                                    Button(
                                        onClick = {
                                            if (!eligible) onToast("Send ${r.targetNumber} lottery gifts first (current: $count).")
                                            else scope.launch {
                                                repo.claimReward(account.userId, config.roundId, r)
                                                    .onSuccess { onToast("Claimed ${r.title}! Sent to Backpack.") }
                                                    .onFailure { onToast("Claim failed: ${it.message}") }
                                            }
                                        },
                                        enabled = eligible,
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ObsidianVoid),
                                        modifier = Modifier.height(38.dp)
                                    ) { Text("Claim", fontWeight = FontWeight.Black, fontSize = 11.sp, maxLines = 1, softWrap = false) }
                                }
                            }
                        }
                    }

                    // Hundred-Rebate Section + Recent Record List
                    item {
                        Surface(
                            color = Color(0xFF281948),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Hundred-Rebate Bonus", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Text(
                                    "Every 10th Premium gift gives a ${config.goldRebateChancePct}% rebate chance (calculated strictly on the server). Current Premium gifts: ${progress.premiumGiftsSent}",
                                    color = Color.White.copy(0.86f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    "Your Draw Record: ${progress.totalLotteryGiftsSent} draws • Last #: ${if (progress.lastDrawnNumber > 0) progress.lastDrawnNumber else "—"} • Claimed: ${progress.claimedRewardKeys.size}",
                                    color = ElectricCyan,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Gift Rank (This Week / Last Week)
                    item {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                Text("Gift Rank", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(selected = rankWeek == "this_week", onClick = { rankWeek = "this_week" }, label = { Text("This Week", fontSize = 10.sp) })
                                FilterChip(selected = rankWeek == "last_week", onClick = { rankWeek = "last_week" }, label = { Text("Last Week", fontSize = 10.sp) })
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Timer: $countdownText • Top 1: ${config.rankRewardTop1} • 2–3: ${config.rankRewardTop2to3} • 4–10: ${config.rankRewardTop4to10}",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                    if (rankings.isEmpty()) {
                        item {
                            Text("No lottery gift rankings recorded for this period yet.", color = TextSecondary, fontSize = 12.sp)
                        }
                    } else {
                        itemsIndexed(rankings, key = { _, e -> e.uid }) { idx, e ->
                            Surface(color = MidnightSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("#${idx + 1}", color = if (idx < 3) ChampagneGold else ElectricCyan, fontWeight = FontWeight.Black)
                                    UserAvatarCircle(e.avatarEmoji, e.customDpUri, size = 32.dp, borderColor = ChampagneGold)
                                    Text(e.displayName, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("${e.totalSpentCoins} G", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // My own rank pinned at bottom
                Surface(color = Color(0xFF281A4E), border = BorderStroke(1.dp, ChampagneGold), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (myRankIdx >= 0) "#${myRankIdx + 1}" else "—", color = ChampagneGold, fontWeight = FontWeight.Black)
                        UserAvatarCircle(account.avatarEmoji, account.customDpUri, size = 34.dp, borderColor = ChampagneGold)
                        Column(Modifier.weight(1f)) {
                            Text("${account.displayName} (My Rank)", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
                            Text("Round draws: ${progress.totalLotteryGiftsSent}", color = ElectricCyan, fontSize = 10.sp)
                        }
                        Text("${myRankEntry?.totalSpentCoins ?: 0L} G", color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = Color(0xFF1E1338),
            title = { Text("Destiny Chosen Rules & Server Draws", color = ChampagneGold, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Secret mystery number (${config.mysteryMin}–${config.mysteryMax}) and all draws run strictly on the server, never on the phone.", color = Color.White, fontSize = 12.sp)
                    Text("• Pool contribution: ${config.poolContributionPct}% of each lottery gift enters the live prize pool.", color = Color.White, fontSize = 12.sp)
                    Text("• Every 10th Premium gift gives a ${config.goldRebateChancePct}% chance for a hundred-rebate bonus.", color = Color.White, fontSize = 12.sp)
                    Text("• Top 1, 2–3, and 4–10 win timed titles from the Owner Panel.", color = Color.White, fontSize = 12.sp)
                    Text("• Virtual coins & rewards only — cannot be withdrawn as cash.", color = RoseQuartz, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { showRules = false }) { Text("Close", color = ChampagneGold, fontWeight = FontWeight.Bold) }
            }
        )
    }
}
