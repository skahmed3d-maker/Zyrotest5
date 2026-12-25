package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BonusOfferPrefs
import com.example.data.PublicProfile
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.AuroraBottom
import com.example.ui.theme.AuroraMid
import com.example.ui.theme.AuroraTop
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import kotlinx.coroutines.delay

@Immutable
private data class CheckoutProduct(
    val id: String,
    val title: String,
    val subtitle: String,
    val pricePkr: Long,
    val emoji: String
)

@Immutable
private data class RechargeTierRow(
    val id: String,
    val label: String,
    val bonusLabel: String,
    val pricePkr: Long,
    val emoji: String
)

private val part8GoldPacks = listOf(
    RechargeTierRow("g_300", "300 Gold", "+60", 150L, "🪙"),
    RechargeTierRow("g_600", "600 Gold", "+120", 300L, "🪙"),
    RechargeTierRow("g_1800", "1,800 Gold", "+360", 900L, "💰"),
    RechargeTierRow("g_3000", "3,000 Gold", "+600", 1500L, "💰"),
    RechargeTierRow("g_10000", "10,000 Gold", "+2,000", 4000L, "👑"),
    RechargeTierRow("g_50000", "50,000 Gold", "+10,000", 17900L, "🏆"),
    RechargeTierRow("g_100000", "100K Gold", "+20,000", 35800L, "💎")
)

private fun dynamicVipPlans(monthlyPricePkr: Long, isFirstTime: Boolean) = listOf(
    RechargeTierRow(
        "vip_1m",
        "1-Month VIP",
        if (isFirstTime) "FIRST TIME · 900 Rs" else "Renewal · RED Name",
        monthlyPricePkr,
        "👑"
    ),
    RechargeTierRow("vip_3m", "3-Month VIP", "Save 8% · Best Seller", 6900L, "🔥"),
    RechargeTierRow("vip_12m", "12-Month VIP", "Save 20% · Royal", 27900L, "💎")
)

private val part8RedPacketPacks = listOf(
    RechargeTierRow("rp_600", "600 Gold Red Packet", "Room Drop", 300L, "🧧"),
    RechargeTierRow("rp_3000", "3,000 Gold Red Packet", "Popular Drop", 1500L, "🧧"),
    RechargeTierRow("rp_10000", "10K Gold Red Packet", "Global Ticker", 4000L, "🧧"),
    RechargeTierRow("rp_50000", "50K Gold Red Packet", "Mega Shower", 17900L, "🧧")
)

private val paymentMethodOptions = listOf(
    "EasyPaisa",
    "JazzCash",
    "VISA",
    "Mastercard",
    "Discover",
    "Diners",
    "AMEX"
)

/**
 * Part 8: Full VIP Luxury ZYRO Recharge Portal with:
 * - User header + ZYRO ID switcher
 * - "GET 20% AS A BONUS" banner
 * - 3 Tabs: Recharge (7 Gold tiers), VIP (1/3/12-Month), Red Packet (4 drops + wallet voucher buy)
 * - Floating "Gift Pack" countdown badge opening the "70% OFF LUCKY BAG" popup
 * - Select Recharge Method sheet (EasyPaisa, JazzCash, VISA, Mastercard, Discover, Diners, AMEX)
 * - Honest pending checkout summary + real Official Website handoff (never fakes payments or hardcodes numbers)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RechargeStoreDialog(
    account: UserAccount,
    rechargeWebsiteUrl: String = "",
    appConfig: com.example.data.AppConfigDoc = com.example.data.AppConfigDoc(),
    lookupProfile: PublicProfile? = null,
    lookupBusy: Boolean = false,
    lookupError: String? = null,
    onLookupId: (String) -> Unit = {},
    onClearLookup: () -> Unit = {},
    onDismiss: () -> Unit,
    onBuyRedPacketPack: (itemId: String, costGold: Long) -> Unit = { _, _ -> },
    onToast: (String) -> Unit = {},
    rooms: List<RoomDoc> = emptyList(),
    onEnterRoom: (RoomDoc) -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Recharge, 1=VIP, 2=Red Packet
    var targetIdInput by remember { mutableStateOf(account.zyroId) }
    var targetName by remember { mutableStateOf(account.displayName.ifBlank { "ZYRO Player" }) }
    var targetAvatar by remember { mutableStateOf(account.avatarEmoji) }
    var targetDp by remember { mutableStateOf(account.customDpUri) }
    var showSwitchIdDialog by remember { mutableStateOf(false) }

    var showLuckyBagPopup by remember { mutableStateOf(false) }
    var checkoutProduct by remember { mutableStateOf<CheckoutProduct?>(null) }
    var orderSummary by remember { mutableStateOf<Pair<CheckoutProduct, String>?>(null) } // product, method

    val todayKey = remember { BonusOfferPrefs.todayKey() }
    var purchasedBonusesToday by remember(account.userId, todayKey) {
        mutableStateOf(BonusOfferPrefs.getPurchasedBonusIdsToday(context, account.userId, todayKey))
    }
    var hasBoughtMonthlyVip by remember(account.userId) {
        mutableStateOf(BonusOfferPrefs.hasPurchasedMonthlyVip(context, account.userId))
    }
    val vipMonthlyPrice = if (hasBoughtMonthlyVip) BonusOfferPrefs.REPEAT_VIP_PRICE_PKR else BonusOfferPrefs.FIRST_TIME_VIP_PRICE_PKR
    val vipPlans = remember(vipMonthlyPrice, hasBoughtMonthlyVip) {
        dynamicVipPlans(vipMonthlyPrice, !hasBoughtMonthlyVip)
    }

    // Live 7-day rotating bonus cycle timer
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }
    val rotatingBonusPacks = remember(nowMs / BonusOfferPrefs.WEEK_MS) {
        BonusOfferPrefs.rotatingBonusPacks(nowMs)
    }
    val availableBonusPacks = remember(rotatingBonusPacks, purchasedBonusesToday) {
        rotatingBonusPacks.filter { it.id !in purchasedBonusesToday }
    }
    val luckyBagPurchasedToday = "lucky_bag_70" in purchasedBonusesToday
    val promoTimerStr = BonusOfferPrefs.formatRotationCountdown(nowMs)
    val displayGoldPacks = remember(appConfig.coinPackRates) {
        val parsed = appConfig.coinPackRates.mapIndexedNotNull { idx, raw ->
            val parts = raw.split("|")
            val price = parts.getOrNull(0)?.trim()?.toLongOrNull() ?: return@mapIndexedNotNull null
            val gold = parts.getOrNull(1)?.trim()?.toLongOrNull() ?: return@mapIndexedNotNull null
            val bonus = parts.getOrNull(2)?.trim()?.toLongOrNull() ?: 0L
            if (price <= 0L || gold <= 0L) return@mapIndexedNotNull null
            val emoji = when {
                gold >= 100_000L -> "💎"
                gold >= 50_000L -> "🏆"
                gold >= 10_000L -> "👑"
                gold >= 1_800L -> "💰"
                else -> "🪙"
            }
            RechargeTierRow(
                id = "cfg_${idx}_${price}_$gold",
                label = "%,d Gold".format(gold),
                bonusLabel = if (bonus > 0L) "+%,d".format(bonus) else "Standard",
                pricePkr = price,
                emoji = emoji
            )
        }
        if (parsed.isNotEmpty()) parsed else part8GoldPacks
    }

    val walletRpPacks = remember {
        listOf(
            Triple("rp_600", "600 G Pack", 600L),
            Triple("rp_1200", "1,200 G Pack", 1200L)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(AuroraTop, AuroraMid, AuroraBottom)))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("official_recharge_store_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("recharge_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close store", tint = Color.White)
                        }
                        Text(
                            "ZYRO Recharge",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ChampagneGold.copy(0.6f)),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                "🪙 ${account.goldCoins}",
                                color = StarYellow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // User Identity Row + Switch Recipient ID button (⇄)
                    item {
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatarCircle(targetAvatar, targetDp, size = 46.dp, borderColor = ChampagneGold)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        targetName,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "ID: $targetIdInput · Charm ${account.chancePoints}",
                                        color = ElectricCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                IconButton(
                                    onClick = { showSwitchIdDialog = true },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(ElectricCyan.copy(0.18f))
                                        .testTag("recharge_switch_id_btn")
                                ) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch ZYRO ID", tint = ElectricCyan)
                                }
                            }
                        }
                    }

                    // 20% BONUS Banner (matching Part 8 video)
                    item {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, ChampagneGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF4A2504), Color(0xFF2B123F), Color(0xFF5D2E05))
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    "Recharge any amount of Golds and",
                                    color = Color(0xFFFFE7B0),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "GET 20% AS A BONUS",
                                    color = StarYellow,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    "Each bonus 1×/day · Gifts rotate in $promoTimerStr",
                                    color = ElectricCyan,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // 3 Tabs: Recharge | VIP | Red Packet
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1F1445), RoundedCornerShape(50))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Recharge", "VIP", "Red Packet").forEachIndexed { idx, label ->
                                val active = selectedTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (active) Brush.horizontalGradient(listOf(ChampagneGold, Color(0xFFF59E0B)))
                                            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                        )
                                        .clickable { selectedTab = idx }
                                        .testTag("recharge_tab_${label.lowercase().replace(" ", "_")}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        label,
                                        color = if (active) ObsidianVoid else TextSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    when (selectedTab) {
                        0 -> {
                            if (availableBonusPacks.isNotEmpty()) {
                                item(key = "rotating_bonus_header") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "🎁 Daily Bonus Packs (1×/Day)",
                                            color = StarYellow,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            "↻ $promoTimerStr",
                                            color = ElectricCyan,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                items(availableBonusPacks, key = { it.id }) { bPack ->
                                    Surface(
                                        color = Color(0xFF281548),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.3.dp, ChampagneGold.copy(0.7f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                checkoutProduct = CheckoutProduct(
                                                    id = bPack.id,
                                                    title = bPack.title,
                                                    subtitle = "${"%,d".format(bPack.goldCoins)} G + ${bPack.giftLabel} + ${bPack.entranceLabel} + ${bPack.bubbleLabel}",
                                                    pricePkr = bPack.pricePkr,
                                                    emoji = bPack.emoji
                                                )
                                            }
                                            .testTag("bonus_pack_${bPack.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(RoseQuartz.copy(0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) { Text(bPack.emoji, fontSize = 24.sp) }
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(bPack.title, color = StarYellow, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                                Text("${"%,d".format(bPack.goldCoins)} Gold + ${bPack.giftLabel}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                Text("${bPack.entranceLabel} · ${bPack.bubbleLabel}", color = ElectricCyan, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Surface(
                                                color = RoseQuartz,
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, StarYellow.copy(0.7f))
                                            ) {
                                                Text(
                                                    "Rs %,d".format(bPack.pricePkr),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                item(key = "all_bonuses_claimed") {
                                    Surface(
                                        color = EmeraldContainer.copy(0.55f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, EmeraldPulse.copy(0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "✓ All bonus packs bought today! They return tomorrow (gifts rotate in $promoTimerStr).",
                                            color = EmeraldPulse,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                            items(displayGoldPacks, key = { it.id }) { pack ->
                                RechargePackRowCard(
                                    row = pack,
                                    accent = StarYellow,
                                    badgeBg = RoseQuartz,
                                    onClick = {
                                        checkoutProduct = CheckoutProduct(
                                            id = pack.id,
                                            title = pack.label,
                                            subtitle = "${pack.bonusLabel} Bonus Gold included on verified top-up",
                                            pricePkr = pack.pricePkr,
                                            emoji = pack.emoji
                                        )
                                    }
                                )
                            }
                        }

                        1 -> {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    vipPlans.forEach { plan ->
                                        Surface(
                                            color = MidnightSurface,
                                            shape = RoundedCornerShape(18.dp),
                                            border = BorderStroke(1.3.dp, if (plan.id == "vip_12m") StarYellow else ChampagneGold.copy(0.5f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    checkoutProduct = CheckoutProduct(
                                                        id = plan.id,
                                                        title = plan.label,
                                                        subtitle = plan.bonusLabel,
                                                        pricePkr = plan.pricePkr,
                                                        emoji = plan.emoji
                                                    )
                                                }
                                                .testTag("recharge_vip_${plan.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(plan.emoji, fontSize = 26.sp)
                                                Text(
                                                    plan.label,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.sp,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    "Rs %,d".format(plan.pricePkr),
                                                    color = StarYellow,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 15.sp
                                                )
                                                Text(
                                                    plan.bonusLabel,
                                                    color = ElectricCyan,
                                                    fontSize = 9.sp,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                Surface(
                                    color = MidnightSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, SubtleBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Info, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                        Text(
                                            "If you want to know all VIP V1–V11 privileges (24 perks, RED nickname, Seat Chair & daily bonus), open Me → VIP Center inside ZYRO.",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            items(part8RedPacketPacks, key = { it.id }) { rp ->
                                RechargePackRowCard(
                                    row = rp,
                                    accent = RoseQuartz,
                                    badgeBg = Color(0xFFB91C1C),
                                    onClick = {
                                        checkoutProduct = CheckoutProduct(
                                            id = rp.id,
                                            title = rp.label,
                                            subtitle = "Stored in your Backpack to drop in any ZYRO Voice Room",
                                            pricePkr = rp.pricePkr,
                                            emoji = rp.emoji
                                        )
                                    }
                                )
                            }
                            item {
                                Text(
                                    "The Red Packet you purchase will be stored in your inventory and you can use it inside any ZYRO Voice Room.",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                            // Quick wallet Gold Red Packet voucher purchase (live balance)
                            item {
                                Surface(
                                    color = MidnightSurface,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, RoseQuartz.copy(0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Buy with Wallet Gold", color = RoseQuartz, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            walletRpPacks.forEach { (itemId, lbl, cost) ->
                                                Button(
                                                    onClick = { onBuyRedPacketPack(itemId, cost) },
                                                    enabled = account.goldCoins >= cost,
                                                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                                                    modifier = Modifier.weight(1f).height(48.dp)
                                                ) {
                                                    Text("$lbl ($cost G)", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Honest verification disclaimer
                    item {
                        Surface(
                            color = EmeraldContainer.copy(0.55f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldPulse.copy(0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                                Text(
                                    "Safe & Verified: Gold coins credit to your ZYRO ID only after server verification on your Official Recharge Website.",
                                    color = TextPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Floating Corner "Gift Pack" Countdown Badge -> Hides for the day once purchased!
            if (!luckyBagPurchasedToday) {
                Surface(
                    color = Color(0xFF7C1D3A),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, StarYellow),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 20.dp)
                        .clickable { showLuckyBagPopup = true }
                        .testTag("recharge_lucky_bag_fab")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎁", fontSize = 20.sp)
                        Text("Gift Pack", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        Text(promoTimerStr, color = StarYellow, fontSize = 8.sp, fontWeight = FontWeight.Bold)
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

    // Recipient ZYRO ID Switcher Dialog
    if (showSwitchIdDialog) {
        var draftId by remember { mutableStateOf(targetIdInput) }
        AlertDialog(
            onDismissRequest = { showSwitchIdDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Switch Recipient ZYRO ID", color = ChampagneGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draftId,
                        onValueChange = {
                            draftId = it.uppercase()
                            onClearLookup()
                        },
                        label = { Text("ZYRO ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onLookupId(draftId) },
                        enabled = !lookupBusy && draftId.length >= 3,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text(if (lookupBusy) "Checking..." else "Verify Account") }
                    if (lookupError != null) Text(lookupError, color = CrimsonAlert, fontSize = 12.sp)
                    if (lookupProfile != null) {
                        Surface(color = EmeraldContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                UserAvatarCircle(lookupProfile.avatarEmoji, lookupProfile.customDpUri, size = 36.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lookupProfile.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("${lookupProfile.zyroId} · Verified", color = EmeraldPulse, fontSize = 11.sp)
                                }
                                TextButton(onClick = {
                                    targetIdInput = lookupProfile.zyroId
                                    targetName = lookupProfile.displayName
                                    targetAvatar = lookupProfile.avatarEmoji
                                    targetDp = lookupProfile.customDpUri
                                    showSwitchIdDialog = false
                                }) { Text("Use", color = EmeraldPulse, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    targetIdInput = account.zyroId
                    targetName = account.displayName.ifBlank { "ZYRO Player" }
                    targetAvatar = account.avatarEmoji
                    targetDp = account.customDpUri
                    showSwitchIdDialog = false
                }) { Text("Reset to Me", color = ElectricCyan) }
            },
            dismissButton = { TextButton(onClick = { showSwitchIdDialog = false }) { Text("Close") } }
        )
    }

    // 70% OFF LUCKY BAG Popup (hidden automatically once bought today)
    if (showLuckyBagPopup && !luckyBagPurchasedToday) {
        Dialog(onDismissRequest = { showLuckyBagPopup = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(modifier = Modifier.fillMaxWidth(0.9f), contentAlignment = Alignment.Center) {
                Surface(
                    color = Color(0xFF311022),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(2.dp, Brush.linearGradient(listOf(StarYellow, RoseQuartz, ChampagneGold))),
                    modifier = Modifier.fillMaxWidth().testTag("lucky_bag_70_dialog")
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(Color(0xFF6B1424), Color(0xFF361224), Color(0xFF1A0B1B))))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(color = Color.Black.copy(0.38f), shape = RoundedCornerShape(50)) {
                            Text(
                                "Ends in  $promoTimerStr",
                                color = StarYellow,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            "70% OFF LUCKY BAG",
                            color = StarYellow,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Text("Get immediately after verified purchase", color = Color(0xFFF3E2E8), fontSize = 12.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                color = Color(0xFF471B2C),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, StarYellow.copy(0.55f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🎫", fontSize = 30.sp)
                                    Text("×3 Drawing Chances", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                                    Text("Win 10K Gift Card", color = StarYellow, fontSize = 10.sp)
                                }
                            }
                            Surface(
                                color = Color(0xFF471B2C),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, StarYellow.copy(0.55f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🪙", fontSize = 30.sp)
                                    Text("600 Gold", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Instant Wallet Credit", color = EmeraldPulse, fontSize = 10.sp)
                                }
                            }
                        }
                        Text(
                            "Original Price: Rs 1,000",
                            color = TextMuted,
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.LineThrough
                        )
                        Button(
                            onClick = {
                                showLuckyBagPopup = false
                                checkoutProduct = CheckoutProduct(
                                    id = "lucky_bag_70",
                                    title = "70% Off Lucky Bag",
                                    subtitle = "×3 Drawing Chances + 600 Gold",
                                    pricePkr = 300L,
                                    emoji = "🎁"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StarYellow, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("buy_lucky_bag_300_btn")
                        ) {
                            Text("RS 300", fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                        IconButton(onClick = { showLuckyBagPopup = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close lucky bag", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Select Recharge Method Dialog (EasyPaisa / JazzCash / VISA / Mastercard / Discover / Diners / AMEX)
    checkoutProduct?.let { prod ->
        var pickedMethod by remember { mutableStateOf(paymentMethodOptions.first()) }
        var billingEmail by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { checkoutProduct = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, ChampagneGold.copy(0.65f)),
                modifier = Modifier.fillMaxWidth(0.92f).testTag("payment_method_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Select the recharge method", color = TextSecondary, fontSize = 12.sp)
                        IconButton(onClick = { checkoutProduct = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close payment sheet", tint = Color.White)
                        }
                    }
                    Text(
                        "Rs %,d.00".format(prod.pricePkr),
                        color = StarYellow,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Text(
                        "${prod.emoji} ${prod.title} · ${prod.subtitle}",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        paymentMethodOptions.forEach { method ->
                            val active = pickedMethod == method
                            Surface(
                                color = if (active) ElectricCyan.copy(0.2f) else VelvetSlate,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) ElectricCyan else SubtleBorder),
                                modifier = Modifier
                                    .clickable { pickedMethod = method }
                                    .testTag("pay_method_${method.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        if (method == "EasyPaisa" || method == "JazzCash") Icons.Filled.AccountBalanceWallet else Icons.Filled.CreditCard,
                                        contentDescription = null,
                                        tint = if (active) ElectricCyan else ChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(method, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = billingEmail,
                        onValueChange = { if (it.length <= 80) billingEmail = it },
                        label = { Text("Billing Email (Optional)") },
                        placeholder = { Text("Receipt sent for verified orders") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val selected = prod to pickedMethod
                            checkoutProduct = null
                            orderSummary = selected
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("payment_method_next_btn")
                    ) {
                        Text("Next", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                }
            }
        }
    }

    // Order Summary & Official Website Handoff Dialog (Honest — no fake QR / no hardcoded numbers!)
    orderSummary?.let { (prod, method) ->
        val orderRef = remember(prod.id) { "ZY-${System.currentTimeMillis().toString().takeLast(6)}" }
        var orderSeconds by remember(orderRef) { mutableLongStateOf(420L) } // 07:00 countdown
        LaunchedEffect(orderRef) {
            while (orderSeconds > 0L) {
                delay(1000L)
                orderSeconds--
            }
        }
        val orderTimeStr = String.format("%02d:%02d", orderSeconds / 60L, orderSeconds % 60L)

        AlertDialog(
            onDismissRequest = { orderSummary = null },
            containerColor = MidnightSurface,
            title = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Order Ready · $method", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Surface(color = RoseQuartz.copy(0.22f), shape = RoundedCornerShape(50)) {
                        Text("⏱ $orderTimeStr", color = RoseQuartz, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = VelvetSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Amount to Pay: PKR %,d".format(prod.pricePkr), color = StarYellow, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            Text("Item: ${prod.title}", color = Color.White, fontSize = 12.sp)
                            Text("Recipient ZYRO ID: $targetIdInput", color = ElectricCyan, fontSize = 12.sp)
                            Text("Order Ref: $orderRef", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    Text(
                        "Payment Notes:\n1. One order, one payment — complete on the Official ZYRO Website.\n2. Pay the exact PKR amount using $method.\n3. Gold credits only after server verification (Pending status until verified).",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString("ZYRO ID: $targetIdInput | Order: $orderRef | PKR ${prod.pricePkr}"))
                            onToast("Copied ZYRO ID & Order Reference")
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy ID & Order Ref")
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                    onClick = {
                        // Lock one-time bonus for the rest of the day & switch Monthly VIP to Rs 2,500 after first purchase
                        if (prod.id.startsWith("bonus_") || prod.id == "lucky_bag_70" || prod.id == "first_recharge") {
                            BonusOfferPrefs.markBonusPurchasedToday(context, account.userId, prod.id, todayKey)
                            BonusOfferPrefs.markBonusPurchasedToday(context, account.userId, "first_recharge", todayKey)
                            purchasedBonusesToday = BonusOfferPrefs.getPurchasedBonusIdsToday(context, account.userId, todayKey)
                            val matchingPack = rotatingBonusPacks.firstOrNull { it.id == prod.id }
                            if (matchingPack != null) {
                                val days = when (matchingPack.id) {
                                    "bonus_900" -> 3
                                    "bonus_1800" -> 7
                                    else -> 15
                                }
                                BonusOfferPrefs.grantTimedChatBubble(context, account.userId, matchingPack.bubbleId, days)
                            }
                            onToast("${prod.title} locked for today (returns tomorrow)!")
                        }
                        if (prod.id == "vip_1m") {
                            BonusOfferPrefs.markMonthlyVipPurchased(context, account.userId)
                            hasBoughtMonthlyVip = true
                            onToast("First-time Monthly VIP used — next renewal will be Rs 2,500.")
                        }
                        if (rechargeWebsiteUrl.startsWith("https://", ignoreCase = true)) {
                            val base = ZyroCatalog.buildRechargeUrl(rechargeWebsiteUrl, targetIdInput)
                            val sep = if ('?' in base) "&" else "?"
                            val fullUrl = "$base${sep}pack=${Uri.encode(prod.id)}&method=${Uri.encode(method)}&ref=${Uri.encode(orderRef)}"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl)))
                            }.onFailure {
                                onToast("Could not open browser for website checkout.")
                            }
                        } else {
                            onToast("Set your Official Website URL in Owner Panel to launch live $method checkout.")
                        }
                        orderSummary = null
                    },
                    modifier = Modifier.testTag("launch_checkout_website_btn")
                ) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pay on Official Website", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { orderSummary = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun RechargePackRowCard(
    row: RechargeTierRow,
    accent: Color,
    badgeBg: Color,
    onClick: () -> Unit
) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("recharge_row_${row.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(row.emoji, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(row.label, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
                    Text(
                        row.bonusLabel,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, ChampagneGold.copy(0.75f))
            ) {
                Text(
                    "Rs %,d".format(row.pricePkr),
                    color = StarYellow,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}
