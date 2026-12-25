package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BonusOfferPrefs
import com.example.data.UserAccount
import kotlinx.coroutines.delay
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import com.example.ui.theme.TextSecondary

@Immutable
data class TaskItemSpec(
    val id: String,
    val tab: String, // Daily, Growth, Family
    val emoji: String,
    val title: String,
    val rewardText: String,
    val goldReward: Long,
    val expReward: Long,
    val activenessReward: Int,
    val familyCoinsReward: Int = 0,
    val familyFundReward: Int = 0,
    val progressLabel: String,
    val readyToClaim: Boolean,
    val actionTarget: String // GAME_STAR_DECK, GAME_SHADOW_CLUE, GAME_ECHO_MIC, GAME_SKY_DRAW, ROOM, PROFILE, STORE
)

@Immutable
data class RewardTileItem(
    val emoji: String,
    val amount: String,
    val label: String,
    val drawableRes: Int? = null
)

private val defaultTasksCatalog = listOf(
    // Daily
    TaskItemSpec("d_login", "Daily", "📅", "Daily Login", "+20 Gold · Weekly Reset", 20L, 0L, 0, progressLabel = "1/1", readyToClaim = true, actionTarget = "CLAIM_ONLY"),
    TaskItemSpec("d_star", "Daily", "🃏", "Play Star Deck", "+30 Gold · +15 Activeness", 30L, 20L, 15, progressLabel = "1/1", readyToClaim = true, actionTarget = "GAME_STAR_DECK"),
    TaskItemSpec("d_shadow", "Daily", "🕵️", "Play Shadow Clue", "+25 Gold · +15 Activeness", 25L, 20L, 15, progressLabel = "0/1", readyToClaim = false, actionTarget = "GAME_SHADOW_CLUE"),
    TaskItemSpec("d_echo", "Daily", "🎤", "Play Echo Mic", "+25 Gold · +15 Activeness", 25L, 20L, 15, progressLabel = "0/1", readyToClaim = false, actionTarget = "GAME_ECHO_MIC"),
    TaskItemSpec("d_draw", "Daily", "🎨", "Play Sky Draw", "+25 Gold · +15 Activeness", 25L, 20L, 15, progressLabel = "0/1", readyToClaim = false, actionTarget = "GAME_SKY_DRAW"),
    TaskItemSpec("d_room", "Daily", "🎙️", "Join Voice Room", "+40 Gold · +30 Activeness", 40L, 25L, 30, progressLabel = "0/1", readyToClaim = false, actionTarget = "ROOM"),
    // Growth
    TaskItemSpec("g_profile", "Growth", "✨", "Complete Profile", "+50 Gold · +50 EXP", 50L, 50L, 10, progressLabel = "1/1", readyToClaim = true, actionTarget = "PROFILE"),
    TaskItemSpec("g_friend", "Growth", "💚", "Add a Friend", "+60 Gold · +60 EXP", 60L, 60L, 15, progressLabel = "0/1", readyToClaim = false, actionTarget = "FRIENDS"),
    TaskItemSpec("g_room", "Growth", "👑", "Visit an Advanced Room", "+50 Gold · +40 EXP", 50L, 40L, 15, progressLabel = "0/1", readyToClaim = false, actionTarget = "ROOM"),
    TaskItemSpec("g_match", "Growth", "🏆", "Win a Card Match", "+100 Gold · +80 EXP", 100L, 80L, 20, progressLabel = "0/1", readyToClaim = false, actionTarget = "GAME_STAR_DECK"),
    // Family
    TaskItemSpec("f_luck", "Family", "🍀", "Got Luck", "+20 Coins · +100 Fund", 20L, 15L, 20, familyCoinsReward = 20, familyFundReward = 100, progressLabel = "1/1", readyToClaim = true, actionTarget = "ROOM"),
    TaskItemSpec("f_gacha", "Family", "🎁", "Gacha Expert", "+35 Coins · +250 Fund", 15L, 20L, 20, familyCoinsReward = 35, familyFundReward = 250, progressLabel = "1/10", readyToClaim = false, actionTarget = "STORE"),
    TaskItemSpec("f_love", "Family", "💖", "Love Family", "+50 Coins · +500 Fund", 30L, 30L, 20, familyCoinsReward = 50, familyFundReward = 500, progressLabel = "0/100000", readyToClaim = false, actionTarget = "STORE"),
    TaskItemSpec("f_gift", "Family", "🎀", "Send gift to family's new member", "+25 Coins · +150 Fund", 15L, 15L, 15, familyCoinsReward = 25, familyFundReward = 150, progressLabel = "0/1", readyToClaim = false, actionTarget = "ROOM"),
    TaskItemSpec("f_play1", "Family", "🎲", "Play round with family members", "+20 Coins · +120 Fund", 15L, 15L, 15, familyCoinsReward = 20, familyFundReward = 120, progressLabel = "0/1", readyToClaim = false, actionTarget = "GAME_STAR_DECK"),
    TaskItemSpec("f_play3", "Family", "🔥", "Play 3 rounds with family members", "+45 Coins · +300 Fund", 25L, 30L, 25, familyCoinsReward = 45, familyFundReward = 300, progressLabel = "0/3", readyToClaim = false, actionTarget = "GAME_STAR_DECK"),
    TaskItemSpec("f_voice", "Family", "🎧", "Play in Voice Room 10 min", "+30 Coins · +200 Fund", 20L, 25L, 20, familyCoinsReward = 30, familyFundReward = 200, progressLabel = "0/10", readyToClaim = false, actionTarget = "ROOM")
)

/**
 * Part 5: Persistent daily task state keyed by (uid, yyyy-MM-dd).
 * Once claimed, Daily tasks vanish for the rest of the day and automatically reset tomorrow.
 */
object DailyTaskPrefs {
    private const val PREF_NAME = "zyro_daily_tasks"

    fun todayKey(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())

    private fun keyPrefix(uid: String, day: String) = "${uid.ifBlank { "guest" }}_$day"

    fun getClaimedTaskIds(context: Context, uid: String, day: String = todayKey()): Set<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val todaySet = prefs.getStringSet("tasks_${keyPrefix(uid, day)}", emptySet())?.toSet() ?: emptySet()
        val growthSet = prefs.getStringSet("growth_${uid.ifBlank { "guest" }}", emptySet())?.toSet() ?: emptySet()
        return todaySet + growthSet
    }

    fun saveClaimedTaskIds(context: Context, uid: String, ids: Set<String>, day: String = todayKey()) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val dailyAndFam = ids.filterNot { it.startsWith("g_") }.toSet()
        val growth = ids.filter { it.startsWith("g_") }.toSet()
        prefs.edit()
            .putStringSet("tasks_${keyPrefix(uid, day)}", dailyAndFam)
            .putStringSet("growth_${uid.ifBlank { "guest" }}", growth)
            .apply()
    }

    fun getClaimedChestIds(context: Context, uid: String, day: String = todayKey()): Set<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet("chests_${keyPrefix(uid, day)}", emptySet())?.toSet() ?: emptySet()
    }

    fun saveClaimedChestIds(context: Context, uid: String, ids: Set<String>, day: String = todayKey()) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putStringSet("chests_${keyPrefix(uid, day)}", ids).apply()
    }

    fun getDailyActiveness(context: Context, uid: String, day: String = todayKey()): Int =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt("act_${keyPrefix(uid, day)}", 0)

    fun saveDailyActiveness(context: Context, uid: String, value: Int, day: String = todayKey()) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putInt("act_${keyPrefix(uid, day)}", value).apply()
    }

    fun getFamilyActiveness(context: Context, uid: String, day: String = todayKey()): Int =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt("fam_act_${keyPrefix(uid, day)}", 0)

    fun saveFamilyActiveness(context: Context, uid: String, value: Int, day: String = todayKey()) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putInt("fam_act_${keyPrefix(uid, day)}", value).apply()
    }

    fun isAutoLoginDoneToday(context: Context, uid: String, day: String = todayKey()): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString("auto_login_day_${uid.ifBlank { "guest" }}", "") == day

    fun markAutoLoginDoneToday(context: Context, uid: String, day: String = todayKey()) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString("auto_login_day_${uid.ifBlank { "guest" }}", day).apply()
    }

    fun grantHardWorkFrame(context: Context, uid: String) {
        val expiresAt = System.currentTimeMillis() + (7L * 24L * 60L * 60L * 1000L)
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putLong("hard_work_frame_exp_${uid.ifBlank { "guest" }}", expiresAt).apply()
    }

    fun hasActiveHardWorkFrame(context: Context, uid: String): Boolean {
        val exp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getLong("hard_work_frame_exp_${uid.ifBlank { "guest" }}", 0L)
        return exp > System.currentTimeMillis()
    }
}

/**
 * Part 1 Video (00:04): First Recharge Benefits popup shown once per session on Home.
 */
@Composable
fun FirstRechargeBenefitsDialog(
    onCheckIt: () -> Unit,
    onDismiss: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }
    val rotation = remember(nowMs / BonusOfferPrefs.WEEK_MS) {
        BonusOfferPrefs.firstRechargeRotation(nowMs)
    }
    val rotationCountdown = BonusOfferPrefs.formatRotationCountdown(nowMs)
    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    BackHandler(onBack = onDismiss)

    // In-window overlay prevents dual-Dialog focus deadlock on Android / streaming emulators
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(interactionSource = scrimInteraction, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(top = 12.dp)
                .clickable(interactionSource = cardInteraction, indication = null) {},
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = Color(0xFF1E1138),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, Brush.linearGradient(listOf(StarYellow, RoseQuartz, ChampagneGold))),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("first_recharge_benefits_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF4C1D6E), Color(0xFF231144), Color(0xFF150C2B))
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = RoseQuartz,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, StarYellow)
                        ) {
                            Text(
                                "FIRST RECHARGE · 1×/DAY",
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ElectricCyan.copy(0.6f))
                        ) {
                            Text(
                                "↻ $rotationCountdown",
                                color = ElectricCyan,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "First Recharge Benefits",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 21.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Worth 1,400 Gold!",
                            color = StarYellow,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            "Rewards rotate every 7 days · Gold stays 600+",
                            color = Color(0xFFD6CEEE),
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    // 2x2 rotating rewards grid
                    val rewards = listOf(
                        Triple("🪙", "×${rotation.goldCoins}", "Gold Coins"),
                        Triple("🎁", "HOT", rotation.giftLabel),
                        Triple("🚀", "7d", rotation.entranceLabel.replace(" (7d)", "")),
                        Triple("💬", "3d", rotation.bubbleLabel.replace(" (3d)", ""))
                    )
                    rewards.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { (emoji, qty, title) ->
                                Surface(
                                    color = Color(0xFF2D1956),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, StarYellow.copy(0.45f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.TopEnd) {
                                            Text(emoji, fontSize = 30.sp, modifier = Modifier.padding(end = 10.dp))
                                            Surface(color = RoseQuartz, shape = RoundedCornerShape(50)) {
                                                Text(
                                                    qty,
                                                    color = Color.White,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onCheckIt()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color(0xFF241200)
                        ),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFA726))))
                            .testTag("first_recharge_check_it_btn")
                    ) {
                        Text(
                            "CHECK IT",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .testTag("close_first_recharge_btn")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close benefits popup", tint = Color.White)
            }
        }
    }
}

/**
 * Part 1 Video (00:08 - 00:13): Full Tasks Center screen with Daily / Growth / Family tabs,
 * milestone chest progress bar, Claim / Go rows, persistent claimed state, and Claim All.
 */
@Composable
fun TasksCenterDialog(
    account: UserAccount,
    claimedTaskIds: Set<String>,
    claimedChestIds: Set<String>,
    dailyActiveness: Int,
    familyActiveness: Int,
    familyCoinsBalance: Int,
    familyFundLabel: String,
    onClaimTask: (TaskItemSpec) -> Unit,
    onClaimChest: (chestId: String, threshold: Int, isFamily: Boolean) -> Unit,
    onClaimAll: (List<TaskItemSpec>) -> Unit,
    onNavigateTarget: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Daily") }
    val tabs = listOf("Daily", "Growth", "Family")
    val allInTab = remember(selectedTab) {
        defaultTasksCatalog.filter { it.tab == selectedTab }
    }
    // Part 5: Claimed Daily tasks disappear immediately and stay hidden until tomorrow!
    val visibleTasks = remember(selectedTab, claimedTaskIds) {
        if (selectedTab == "Daily") allInTab.filter { it.id !in claimedTaskIds }
        else allInTab
    }
    val completedDailyCount = remember(selectedTab, claimedTaskIds) {
        if (selectedTab == "Daily") allInTab.count { it.id in claimedTaskIds } else 0
    }
    val claimableInTab = visibleTasks.filter { it.readyToClaim && it.id !in claimedTaskIds }
    val isFamilyTab = selectedTab == "Family"
    val currentActiveness = if (isFamilyTab) familyActiveness else dailyActiveness
    val milestones = if (isFamilyTab) listOf(20, 60, 100) else listOf(10, 40, 70, 100)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF130B29),
            modifier = Modifier
                .fillMaxSize()
                .testTag("tasks_center_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF281657), Color(0xFF150D30), Color(0xFF0E0820))))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("tasks_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close tasks", tint = Color.White)
                    }
                    Text(
                        "Tasks Center",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 19.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(color = Color.Black.copy(0.35f), shape = RoundedCornerShape(50)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = StarYellow, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${account.goldCoins}", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // 3 Tabs: Daily / Growth / Family
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color(0xFF22134A), RoundedCornerShape(50))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEach { tab ->
                        val active = selectedTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) Brush.horizontalGradient(listOf(ChampagneGold, Color(0xFFF59E0B)))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable { selectedTab = tab }
                                .padding(vertical = 10.dp)
                                .testTag("tasks_tab_${tab.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                tab,
                                color = if (active) Color(0xFF1A102E) else Color.White.copy(0.75f),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Top Activity / Chest Meter Card
                Surface(
                    color = Color(0xFF1F1342),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, ChampagneGold.copy(0.45f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isFamilyTab) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(color = Color(0xFF2D1C5E), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("🏦", fontSize = 20.sp)
                                        Column {
                                            Text("Family Fund", color = Color(0xFFC5B9E8), fontSize = 10.sp)
                                            Text(familyFundLabel, color = StarYellow, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                        }
                                    }
                                }
                                Surface(color = Color(0xFF2D1C5E), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("🪙", fontSize = 20.sp)
                                        Column {
                                            Text("Family Coin", color = Color(0xFFC5B9E8), fontSize = 10.sp)
                                            Text("$familyCoinsBalance", color = ElectricCyan, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isFamilyTab) "Activity Today: $currentActiveness" else "Today's Activeness $currentActiveness",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                "Refresh at 00:00 (GMT+5)",
                                color = Color(0xFFB3A6D6),
                                fontSize = 10.sp
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (currentActiveness / 100f).coerceIn(0f, 1f) },
                            color = StarYellow,
                            trackColor = Color(0xFF100A24),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            milestones.forEach { threshold ->
                                val chestId = "${if (isFamilyTab) "fam" else "day"}_chest_$threshold"
                                val claimed = chestId in claimedChestIds
                                val unlocked = currentActiveness >= threshold && !claimed
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = unlocked) {
                                            onClaimChest(chestId, threshold, isFamilyTab)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("task_chest_$chestId")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    claimed -> EmeraldPulse.copy(0.2f)
                                                    unlocked -> StarYellow.copy(0.25f)
                                                    else -> Color.White.copy(0.08f)
                                                }
                                            )
                                            .border(
                                                1.5.dp,
                                                when {
                                                    claimed -> EmeraldPulse
                                                    unlocked -> StarYellow
                                                    else -> Color.White.copy(0.18f)
                                                },
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            when {
                                                claimed -> "✅"
                                                unlocked -> "🎁"
                                                else -> "🧰"
                                            },
                                            fontSize = 18.sp
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        "$threshold",
                                        color = if (unlocked) StarYellow else Color(0xFFC5B9E8),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Task Rows
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedTab == "Daily" && visibleTasks.isEmpty()) {
                        item {
                            Surface(
                                color = Color(0xFF1F1440),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, EmeraldPulse.copy(0.55f)),
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("✅", fontSize = 32.sp)
                                    Text(
                                        "All Daily Tasks Completed!",
                                        color = EmeraldPulse,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        "Claimed tasks reset tomorrow at 00:00.",
                                        color = Color(0xFFC5B9E8),
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    if (selectedTab == "Daily" && completedDailyCount > 0 && visibleTasks.isNotEmpty()) {
                        item(key = "daily_done_banner") {
                            Surface(
                                color = EmeraldPulse.copy(0.14f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, EmeraldPulse.copy(0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(16.dp))
                                    Text(
                                        "$completedDailyCount daily task(s) already claimed today — returns tomorrow",
                                        color = EmeraldPulse,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                    items(visibleTasks, key = { it.id }) { task ->
                        val isClaimed = task.id in claimedTaskIds
                        val canClaim = task.readyToClaim && !isClaimed
                        Surface(
                            color = Color(0xFF1F1440),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (canClaim) StarYellow.copy(0.65f) else Color.White.copy(0.10f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF2E1E60)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(task.emoji, fontSize = 22.sp)
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "${task.title} (${task.progressLabel})",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        task.rewardText,
                                        color = StarYellow,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                when {
                                    isClaimed -> {
                                        Surface(
                                            color = EmeraldPulse.copy(0.2f),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.height(40.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = "Claimed", tint = EmeraldPulse, modifier = Modifier.size(15.dp))
                                                Text("Done", color = EmeraldPulse, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    canClaim -> {
                                        Button(
                                            onClick = { onClaimTask(task) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFFF9800),
                                                contentColor = Color(0xFF1A0F00)
                                            ),
                                            shape = RoundedCornerShape(50),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                            modifier = Modifier.height(48.dp).testTag("claim_task_${task.id}")
                                        ) {
                                            Text("Claim", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                        }
                                    }
                                    else -> {
                                        Button(
                                            onClick = {
                                                onDismiss()
                                                onNavigateTarget(task.actionTarget)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF0EA5E9),
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(50),
                                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                                            modifier = Modifier.height(48.dp).testTag("go_task_${task.id}")
                                        ) {
                                            Text("Go", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom sticky Claim All bar
                Surface(
                    color = Color(0xFF191036),
                    border = BorderStroke(1.dp, Color.White.copy(0.10f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Button(
                            onClick = { onClaimAll(claimableInTab) },
                            enabled = claimableInTab.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = Color(0xFF33265A),
                                disabledContentColor = Color.White.copy(0.45f)
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tasks_claim_all_btn")
                        ) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (claimableInTab.isNotEmpty()) "Claim All (${claimableInTab.size})" else "All Available Rewards Claimed",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Part 1 Video (00:10 & 00:13): "You got" orange-ribbon reward popup.
 */
@Composable
fun YouGotRewardDialog(
    rewards: List<RewardTileItem>,
    subtitle: String = "",
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF1D123A),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(2.dp, StarYellow),
            modifier = Modifier.fillMaxWidth().testTag("you_got_reward_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF8F00), Color(0xFFFFCA28), Color(0xFFFF8F00))))
                ) {
                    Text(
                        "You got",
                        color = Color(0xFF281200),
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 6.dp)
                    )
                }
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    rewards.forEach { tile ->
                        Surface(
                            color = Color(0xFF2D1B5E),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, StarYellow.copy(0.55f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (tile.drawableRes != null) {
                                    Image(
                                        painter = painterResource(tile.drawableRes),
                                        contentDescription = tile.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))
                                    )
                                } else {
                                    Text(tile.emoji, fontSize = 28.sp)
                                }
                                Text(tile.amount, color = StarYellow, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                Text(tile.label, color = Color.White.copy(0.85f), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA726), contentColor = Color(0xFF1F1000)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth(0.65f).height(48.dp).testTag("you_got_ok_btn")
                ) {
                    Text("OK", fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
            }
        }
    }
}

/**
 * Part 6: Daily Login Check-In popup shown once per new day when opening ZYRO.
 * Day 1..6: 15, 20, 25, 30, 35, 40 Gold.
 * Day 7: Player chooses either the stylish "Hard Work" Avatar Frame (7d) OR 50 Gold Coins.
 * Once claimed today, it disappears completely until tomorrow.
 */
@Composable
fun DailyLoginCheckInDialog(
    streakDay: Int, // 1..7
    onClaimCoins: (day: Int, coins: Long) -> Unit,
    onClaimHardWorkFrame: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeDay = streakDay.coerceIn(1, 7)
    val dayRewards = listOf(15L, 15L, 16L, 17L, 18L, 19L, 20L)
    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(interactionSource = scrimInteraction, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xFF1B1037),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.dp, Brush.linearGradient(listOf(StarYellow, ElectricCyan, RoseQuartz))),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clickable(interactionSource = cardInteraction, indication = null) {}
                .testTag("daily_login_checkin_dialog")
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF3E1F72), Color(0xFF1D103D), Color(0xFF120926)))
                    )
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(color = ChampagneGold, shape = RoundedCornerShape(50)) {
                    Text(
                        "DAILY LOGIN · DAY $activeDay / 7",
                        color = ObsidianVoid,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(
                    if (activeDay == 7) "Day 7 Grand Reward!" else "Claim Today's Login Bonus",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Coins only (15–20 Gold/day, no Activeness) · Resets every week.",
                    color = Color(0xFFC9BFE6),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                // Days 1..6 grid (3x2)
                dayRewards.take(6).chunked(3).forEachIndexed { rowIdx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEachIndexed { colIdx, coins ->
                            val d = rowIdx * 3 + colIdx + 1
                            val isToday = d == activeDay
                            val isPast = d < activeDay
                            Surface(
                                color = when {
                                    isToday -> StarYellow.copy(0.22f)
                                    isPast -> EmeraldPulse.copy(0.14f)
                                    else -> Color(0xFF281952)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    if (isToday) 1.8.dp else 1.dp,
                                    when {
                                        isToday -> StarYellow
                                        isPast -> EmeraldPulse.copy(0.6f)
                                        else -> Color.White.copy(0.12f)
                                    }
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text("Day $d", color = Color(0xFFD6CEEE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(if (isPast) "✅" else "🪙", fontSize = 20.sp)
                                    Text(
                                        if (isPast) "Done" else "+$coins G",
                                        color = if (isToday) StarYellow else if (isPast) EmeraldPulse else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Day 7 Special Banner ("Hard Work" Frame 7d OR 50 Gold)
                Surface(
                    color = if (activeDay == 7) Color(0xFF3E225D) else Color(0xFF25164B),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        if (activeDay == 7) 2.dp else 1.dp,
                        if (activeDay == 7) StarYellow else ChampagneGold.copy(0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, Brush.sweepGradient(listOf(StarYellow, ElectricCyan, RoseQuartz)), CircleShape)
                                .background(Color(0xFF191036)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏅", fontSize = 22.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Day 7 Choice Reward", color = StarYellow, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            Text("Hard Work Frame (7d) OR 20 Gold", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Frame displays right on top of your DP", color = Color(0xFFC9BFE6), fontSize = 10.sp)
                        }
                    }
                }

                if (activeDay == 7) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onClaimHardWorkFrame,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("claim_day7_frame_btn")
                        ) {
                            Text("Hard Work Frame", fontWeight = FontWeight.Black, fontSize = 11.sp, maxLines = 1)
                        }
                        Button(
                            onClick = { onClaimCoins(7, 20L) },
                            colors = ButtonDefaults.buttonColors(containerColor = StarYellow, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("claim_day7_gold_btn")
                        ) {
                            Text("+20 Gold", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                } else {
                    val todayCoins = dayRewards[(activeDay - 1).coerceIn(0, 5)]
                    Button(
                        onClick = { onClaimCoins(activeDay, todayCoins) },
                        colors = ButtonDefaults.buttonColors(containerColor = StarYellow, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("claim_daily_popup_btn")
                    ) {
                        Text("Claim Day $activeDay (+$todayCoins Gold)", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
