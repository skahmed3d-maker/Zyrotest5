package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppConfigDoc
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Unified Master Controls tab for the Owner Panel.
 * Allows live remote configuration of every core ZYRO game subsystem:
 * feature switches, economy/return caps, room daily XP, music queue,
 * Member Group defaults, VIP policy, Royal Ludo, and animated gift FX mode.
 */
@Composable
fun OwnerMasterControlsCard(
    appConfig: AppConfigDoc,
    onSaveMasterConfig: (
        giftsEnabled: Boolean,
        redPacketsEnabled: Boolean,
        pkBattlesEnabled: Boolean,
        videoRoomsEnabled: Boolean,
        familyCreationEnabled: Boolean,
        realisticVectorGiftFxEnabled: Boolean,
        minGiftReturnPct: Long,
        maxGiftReturnPct: Long,
        musicMaxQueueSize: Long,
        musicDefaultMode: String,
        roomDailyXpCap: Long,
        roomPlayXpCap: Long,
        roomGiftXpCap: Long,
        memberGroupGraceDays: Long,
        memberGroupPlayTargetMin: Long,
        memberGroupChatTarget: Long,
        memberGroupGiftTargetGold: Long,
        memberGroupVipMultiplier: Long,
        vipRelegationEnabled: Boolean,
        vipPointsPer100Gold: Long,
        ludoEnabled: Boolean,
        ludoServerUrl: String,
        ludoTurnSeconds: Long,
        ludoReconnectSec: Long
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var giftsEnabled by remember(appConfig.giftsEnabled) { mutableStateOf(appConfig.giftsEnabled) }
    var redPacketsEnabled by remember(appConfig.redPacketsEnabled) { mutableStateOf(appConfig.redPacketsEnabled) }
    var pkBattlesEnabled by remember(appConfig.pkBattlesEnabled) { mutableStateOf(appConfig.pkBattlesEnabled) }
    var videoRoomsEnabled by remember(appConfig.videoRoomsEnabled) { mutableStateOf(appConfig.videoRoomsEnabled) }
    var familyCreationEnabled by remember(appConfig.familyCreationEnabled) { mutableStateOf(appConfig.familyCreationEnabled) }
    var realisticVectorFx by remember(appConfig.realisticVectorGiftFxEnabled) { mutableStateOf(appConfig.realisticVectorGiftFxEnabled) }

    var minReturnText by remember(appConfig.minGiftReturnPct) { mutableStateOf(appConfig.minGiftReturnPct.toString()) }
    var maxReturnText by remember(appConfig.maxGiftReturnPct) { mutableStateOf(appConfig.maxGiftReturnPct.toString()) }

    var musicMaxText by remember(appConfig.musicMaxQueueSize) { mutableStateOf(appConfig.musicMaxQueueSize.toString()) }
    var musicDefaultMode by remember(appConfig.musicDefaultMode) {
        mutableStateOf(if (appConfig.musicDefaultMode == "MANUAL") "MANUAL" else "AUTO")
    }

    var dailyXpText by remember(appConfig.roomDailyXpCap) { mutableStateOf(appConfig.roomDailyXpCap.toString()) }
    var playXpText by remember(appConfig.roomPlayXpCap) { mutableStateOf(appConfig.roomPlayXpCap.toString()) }
    var giftXpText by remember(appConfig.roomGiftXpCap) { mutableStateOf(appConfig.roomGiftXpCap.toString()) }

    var graceDaysText by remember(appConfig.memberGroupGraceDays) { mutableStateOf(appConfig.memberGroupGraceDays.toString()) }
    var playTargetText by remember(appConfig.memberGroupPlayTargetMin) { mutableStateOf(appConfig.memberGroupPlayTargetMin.toString()) }
    var chatTargetText by remember(appConfig.memberGroupChatTarget) { mutableStateOf(appConfig.memberGroupChatTarget.toString()) }
    var giftTargetText by remember(appConfig.memberGroupGiftTargetGold) { mutableStateOf(appConfig.memberGroupGiftTargetGold.toString()) }
    var vipMultText by remember(appConfig.memberGroupVipMultiplier) { mutableStateOf(appConfig.memberGroupVipMultiplier.toString()) }

    var vipRelegationEnabled by remember(appConfig.vipRelegationEnabled) { mutableStateOf(appConfig.vipRelegationEnabled) }
    var vipPtsPer100Text by remember(appConfig.vipPointsPer100Gold) { mutableStateOf(appConfig.vipPointsPer100Gold.toString()) }

    var ludoEnabled by remember(appConfig.ludoEnabled) { mutableStateOf(appConfig.ludoEnabled) }
    var ludoUrlText by remember(appConfig.ludoServerUrl) { mutableStateOf(appConfig.ludoServerUrl) }
    var ludoTurnText by remember(appConfig.ludoTurnSeconds) { mutableStateOf(appConfig.ludoTurnSeconds.toString()) }
    var ludoReconnectText by remember(appConfig.ludoReconnectSec) { mutableStateOf(appConfig.ludoReconnectSec.toString()) }

    val uniqueCatalogCount = remember {
        (ZyroCatalog.gifts + ZyroCatalog.extraDrawerGifts).distinctBy { it.name.lowercase().trim() }.size
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Overview banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "ZYRO Master Controls",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "Modify every live game system from one screen. Changes sync instantly to all users via Firestore appConfig/owner.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    "Unique gifts: $uniqueCatalogCount (duplicates removed) · Owner immunity: LOCKED ON",
                    fontSize = 11.sp,
                    color = EmeraldPulse,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 1. Global Feature Switches
        MasterSectionCard("Global Feature Switches", ElectricCyan) {
            MasterToggleRow("Room Gifts", "Allow sending gifts in rooms & chats", giftsEnabled) { giftsEnabled = it }
            MasterToggleRow("Realistic Animated Gift Objects", "Live moving bike/car/jet/beast FX instead of photos", realisticVectorFx) { realisticVectorFx = it }
            MasterToggleRow("Red Packets", "Allow dropping & claiming red packets", redPacketsEnabled) { redPacketsEnabled = it }
            MasterToggleRow("PK Battles", "Enable live room PK battles", pkBattlesEnabled) { pkBattlesEnabled = it }
            MasterToggleRow("Video Rooms", "Allow video theater mode in rooms", videoRoomsEnabled) { videoRoomsEnabled = it }
            MasterToggleRow("Family Creation", "Allow eligible users to create families", familyCreationEnabled) { familyCreationEnabled = it }
            MasterToggleRow("Royal Ludo Multiplayer", "Enable real multiplayer Royal Ludo", ludoEnabled) { ludoEnabled = it }
        }

        // 2. Economy & Gift Return Bounds
        MasterSectionCard("Economy & Gift Return Bounds", ChampagneGold) {
            Text(
                "Owner rule: Gift Gold return is random and strictly less than gift price (0–95%).",
                fontSize = 11.sp,
                color = TextSecondary
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MasterNumberField("Min Return %", minReturnText, { minReturnText = it }, Modifier.weight(1f))
                MasterNumberField("Max Return %", maxReturnText, { maxReturnText = it }, Modifier.weight(1f))
            }
        }

        // 3. Room Daily XP & Tasks
        MasterSectionCard("Room Daily XP & Task Caps", EmeraldPulse) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MasterNumberField("Daily XP Cap", dailyXpText, { dailyXpText = it }, Modifier.weight(1f))
                MasterNumberField("Play XP Cap", playXpText, { playXpText = it }, Modifier.weight(1f))
            }
            MasterNumberField("Gift / RP XP Cap", giftXpText, { giftXpText = it }, Modifier.fillMaxWidth())
        }

        // 4. Shared Room Music Queue
        MasterSectionCard("Shared Room Music Queue", ElectricCyan) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MasterNumberField("Max Queue (10–50)", musicMaxText, { musicMaxText = it }, Modifier.weight(1f))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Default Mode", fontSize = 11.sp, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("AUTO", "MANUAL").forEach { mode ->
                            FilterChip(
                                selected = musicDefaultMode == mode,
                                onClick = { musicDefaultMode = mode },
                                label = { Text(mode, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold.copy(alpha = 0.25f),
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }
                }
            }
        }

        // 5. Member Group Defaults
        MasterSectionCard("Member Group Defaults", ChampagneGold) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MasterNumberField("Grace Days", graceDaysText, { graceDaysText = it }, Modifier.weight(1f))
                MasterNumberField("VIP Multiplier", vipMultText, { vipMultText = it }, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MasterNumberField("Play Target (min)", playTargetText, { playTargetText = it }, Modifier.weight(1f))
                MasterNumberField("Chat Target (>5w)", chatTargetText, { chatTargetText = it }, Modifier.weight(1f))
            }
            MasterNumberField("Gift Target (Gold)", giftTargetText, { giftTargetText = it }, Modifier.fillMaxWidth())
        }

        // 6. VIP Policy Controls
        MasterSectionCard("VIP Membership Policy (VIP1–11)", EmeraldPulse) {
            MasterToggleRow("Enable Relegation / Decay", "Deduct growth pts when maintenance target is missed", vipRelegationEnabled) { vipRelegationEnabled = it }
            MasterNumberField("Growth pts per 100G spent", vipPtsPer100Text, { vipPtsPer100Text = it }, Modifier.fillMaxWidth())
        }

        // 7. Royal Ludo Controls
        MasterSectionCard("Royal Ludo Server Settings", ElectricCyan) {
            OutlinedTextField(
                value = ludoUrlText,
                onValueChange = { if (it.length <= 250) ludoUrlText = it },
                label = { Text("Ludo Server URL (optional https:// override)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("master_ludo_url_input")
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MasterNumberField("Turn Seconds", ludoTurnText, { ludoTurnText = it }, Modifier.weight(1f))
                MasterNumberField("Reconnect Sec", ludoReconnectText, { ludoReconnectText = it }, Modifier.weight(1f))
            }
        }

        Button(
            onClick = {
                onSaveMasterConfig(
                    giftsEnabled,
                    redPacketsEnabled,
                    pkBattlesEnabled,
                    videoRoomsEnabled,
                    familyCreationEnabled,
                    realisticVectorFx,
                    minReturnText.toLongOrNull() ?: 5L,
                    maxReturnText.toLongOrNull() ?: 85L,
                    musicMaxText.toLongOrNull() ?: 50L,
                    musicDefaultMode,
                    dailyXpText.toLongOrNull() ?: 55000L,
                    playXpText.toLongOrNull() ?: 5000L,
                    giftXpText.toLongOrNull() ?: 50000L,
                    graceDaysText.toLongOrNull() ?: 7L,
                    playTargetText.toLongOrNull() ?: 120L,
                    chatTargetText.toLongOrNull() ?: 60L,
                    giftTargetText.toLongOrNull() ?: 15000L,
                    vipMultText.toLongOrNull() ?: 2L,
                    vipRelegationEnabled,
                    vipPtsPer100Text.toLongOrNull() ?: 1L,
                    ludoEnabled,
                    ludoUrlText.trim(),
                    ludoTurnText.toLongOrNull() ?: 15L,
                    ludoReconnectText.toLongOrNull() ?: 60L
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF190E30)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_master_controls_button")
        ) {
            Text("Save All Master Settings", fontWeight = FontWeight.Black, fontSize = 14.sp)
        }
    }
}

@Composable
private fun MasterSectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MidnightSurface),
        border = BorderStroke(1.dp, SubtleBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun MasterToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextSecondary, fontSize = 10.5.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF1A0F30),
                checkedTrackColor = ChampagneGold
            )
        )
    }
}

@Composable
private fun MasterNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { next -> if (next.length <= 8 && next.all { it.isDigit() }) onValueChange(next) },
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}
