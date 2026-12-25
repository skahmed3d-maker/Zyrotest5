package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DestinyChosenConfigDoc
import com.example.data.DestinyChosenParser
import com.example.data.DestinyChosenRepository
import com.example.data.DestinyLotteryGift
import com.example.data.DestinyRewardTier
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

/**
 * Part 9: Owner Panel section for Destiny Chosen weekly lottery event.
 * Default is strictly OFF. Secret mystery number lives in `eventSecrets/destinyChosen`
 * and is readable/writable ONLY by the verified Owner ID / Server Admin SDK.
 */
@Composable
fun DestinyChosenOwnerSection(
    onToast: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val repo = remember(context) { DestinyChosenRepository(context) }

    var enabled by remember { mutableStateOf(false) }
    var roundId by remember { mutableStateOf("round_1") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var mysteryMin by remember { mutableStateOf("1") }
    var mysteryMax by remember { mutableStateOf("999") }
    var poolPct by remember { mutableStateOf("15") }
    var rebatePct by remember { mutableStateOf("20") }
    var rank1 by remember { mutableStateOf("Sovereign Destiny Title + Royal Seat Effect") }
    var rank23 by remember { mutableStateOf("Starlight Destiny Title + Glow Seat Effect") }
    var rank410 by remember { mutableStateOf("Lucky Challenger Title") }
    var lastSecretPreview by remember { mutableStateOf<Long?>(null) }

    val gifts = remember { mutableStateListOf<DestinyLotteryGift>() }
    val rewards = remember { mutableStateListOf<DestinyRewardTier>() }

    var newGiftName by remember { mutableStateOf("") }
    var newGiftPrice by remember { mutableStateOf("200") }
    var newGiftTier by remember { mutableStateOf("NORMAL") }

    var newRewTab by remember { mutableStateOf("LUCKY") }
    var newRewNum by remember { mutableStateOf("10") }
    var newRewTitle by remember { mutableStateOf("") }
    var newRewCoins by remember { mutableStateOf("500") }

    LaunchedEffect(Unit) {
        val loaded = repo.observeConfig().firstOrNull() ?: DestinyChosenConfigDoc()
        enabled = loaded.enabled
        roundId = loaded.roundId
        startDate = loaded.startDate
        endDate = loaded.endDate
        mysteryMin = loaded.mysteryMin.toString()
        mysteryMax = loaded.mysteryMax.toString()
        poolPct = loaded.poolContributionPct.toString()
        rebatePct = loaded.goldRebateChancePct.toString()
        rank1 = loaded.rankRewardTop1
        rank23 = loaded.rankRewardTop2to3
        rank410 = loaded.rankRewardTop4to10
        gifts.clear(); gifts.addAll(DestinyChosenParser.parseGifts(loaded.lotteryGiftEntries))
        rewards.clear(); rewards.addAll(DestinyChosenParser.parseRewards(loaded.rewardEntries))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, if (enabled) EmeraldPulse else ChampagneGold.copy(0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("owner_destiny_card")
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Casino, contentDescription = null, tint = ChampagneGold)
                        Column {
                            Text("Destiny Chosen (Weekly Lottery)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
                            Text(if (enabled) "LIVE — Visible in Events & Gift Panel" else "OFF (Hidden everywhere)", fontSize = 11.sp, color = if (enabled) EmeraldPulse else TextMuted)
                        }
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it }, modifier = Modifier.testTag("owner_destiny_toggle"))
                }
                OutlinedTextField(value = roundId, onValueChange = { roundId = it }, label = { Text("Round ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start Date") }, placeholder = { Text("2026-12-22") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("End Date") }, placeholder = { Text("2026-12-29") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mysteryMin, onValueChange = { mysteryMin = it.filter(Char::isDigit) }, label = { Text("Mystery Min") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = mysteryMax, onValueChange = { mysteryMax = it.filter(Char::isDigit) }, label = { Text("Mystery Max") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = poolPct, onValueChange = { poolPct = it.filter(Char::isDigit) }, label = { Text("Pool % from Gift") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rebatePct, onValueChange = { rebatePct = it.filter(Char::isDigit) }, label = { Text("Rebate % (10th Prem)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = rank1, onValueChange = { rank1 = it }, label = { Text("Top 1 Reward") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = rank23, onValueChange = { rank23 = it }, label = { Text("Top 2–3 Reward") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = rank410, onValueChange = { rank410 = it }, label = { Text("Top 4–10 Reward") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        // Lottery Gifts Manager
        Surface(color = MidnightSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Lottery Gifts (NORMAL / PREMIUM)", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                gifts.forEach { g ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${g.name} • ${g.priceCoins} G • ${g.tier}", color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { gifts.remove(g) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete gift", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = newGiftName, onValueChange = { newGiftName = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = newGiftPrice, onValueChange = { newGiftPrice = it.filter(Char::isDigit) }, label = { Text("Coins") }, singleLine = true, modifier = Modifier.weight(0.8f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { newGiftTier = if (newGiftTier == "NORMAL") "PREMIUM" else "NORMAL" },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Tier: $newGiftTier", fontSize = 11.sp) }
                    Button(
                        onClick = {
                            if (newGiftName.isNotBlank()) {
                                gifts.add(
                                    DestinyLotteryGift(
                                        id = "dc_${System.currentTimeMillis()}",
                                        name = newGiftName.trim(),
                                        priceCoins = newGiftPrice.toLongOrNull() ?: 200L,
                                        tier = newGiftTier,
                                        emoji = if (newGiftTier == "PREMIUM") "👑" else "🏮"
                                    )
                                )
                                newGiftName = ""
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Add Gift") }
                }
            }
        }

        // Lucky / Premium / Mystery Numbers & Rewards Manager
        Surface(color = MidnightSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Lucky / Premium / Mystery Rewards", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                rewards.forEach { r ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("[${r.tab}] #${r.targetNumber}: ${r.title} (${r.rewardCoins} G)", color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { rewards.remove(r) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete reward", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = newRewTitle, onValueChange = { newRewTitle = it }, label = { Text("Reward Title") }, singleLine = true, modifier = Modifier.weight(1.3f))
                    OutlinedTextField(value = newRewNum, onValueChange = { newRewNum = it.filter(Char::isDigit) }, label = { Text("#") }, singleLine = true, modifier = Modifier.weight(0.6f))
                    OutlinedTextField(value = newRewCoins, onValueChange = { newRewCoins = it.filter(Char::isDigit) }, label = { Text("Gold") }, singleLine = true, modifier = Modifier.weight(0.7f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            newRewTab = when (newRewTab) {
                                "PREMIUM" -> "LUCKY"
                                "LUCKY" -> "MYSTERY"
                                else -> "PREMIUM"
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Tab: $newRewTab", fontSize = 11.sp) }
                    Button(
                        onClick = {
                            if (newRewTitle.isNotBlank()) {
                                rewards.add(
                                    DestinyRewardTier(
                                        tab = newRewTab,
                                        targetNumber = newRewNum.toLongOrNull() ?: 1L,
                                        title = newRewTitle.trim(),
                                        rewardCoins = newRewCoins.toLongOrNull() ?: 0L
                                    )
                                )
                                newRewTitle = ""
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Add Reward") }
                }
            }
        }

        // Save Config + Generate Private Server Secret Number
        Button(
            onClick = {
                scope.launch {
                    val doc = DestinyChosenConfigDoc(
                        enabled = enabled,
                        roundId = roundId.ifBlank { "round_1" },
                        startDate = startDate.trim(),
                        endDate = endDate.trim(),
                        mysteryMin = mysteryMin.toLongOrNull()?.coerceAtLeast(1L) ?: 1L,
                        mysteryMax = mysteryMax.toLongOrNull()?.coerceAtLeast(2L) ?: 999L,
                        poolContributionPct = poolPct.toLongOrNull()?.coerceIn(1L, 90L) ?: 15L,
                        goldRebateChancePct = rebatePct.toLongOrNull()?.coerceIn(0L, 100L) ?: 20L,
                        rankRewardTop1 = rank1.trim(),
                        rankRewardTop2to3 = rank23.trim(),
                        rankRewardTop4to10 = rank410.trim(),
                        lotteryGiftEntries = gifts.map { DestinyChosenParser.encodeGift(it) },
                        rewardEntries = rewards.map { DestinyChosenParser.encodeReward(it) }
                    )
                    repo.saveConfig(doc).onSuccess {
                        onToast("Destiny Chosen saved (${if (enabled) "ON" else "OFF"})")
                    }.onFailure {
                        onToast("Failed: ${it.message}")
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_destiny_save_btn")
        ) {
            Text("Save Destiny Chosen Config", fontWeight = FontWeight.ExtraBold)
        }

        OutlinedButton(
            onClick = {
                scope.launch {
                    val minV = mysteryMin.toLongOrNull() ?: 1L
                    val maxV = mysteryMax.toLongOrNull() ?: 999L
                    repo.resetSecretNumber(roundId.ifBlank { "round_1" }, minV, maxV)
                        .onSuccess { secret ->
                            lastSecretPreview = secret
                            onToast("Secret Mystery Number rotated (owner/server only).")
                        }
                        .onFailure { onToast("Secret rotation failed: ${it.message}") }
                }
            },
            border = BorderStroke(1.dp, EmeraldPulse.copy(0.6f)),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_destiny_rotate_secret_btn")
        ) {
            Icon(Icons.Filled.Security, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(
                if (lastSecretPreview != null) "Secret Rotated (#$lastSecretPreview — Hidden from Users)"
                else "Generate New Secret Mystery Number (Server Only)",
                color = EmeraldPulse,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
        Text(
            "Users cannot read or modify `eventSecrets/destinyChosen`. Coins are strictly non-cash.",
            color = TextSecondary,
            fontSize = 10.sp
        )
    }
}
