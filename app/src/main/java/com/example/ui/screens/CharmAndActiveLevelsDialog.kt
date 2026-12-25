package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.UserAccount
import com.example.data.ZyroCatalog
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow

private val CharmGold = Color(0xFFF6E27A)
private val CharmPanelTop = Color(0xFF2D1960)
private val CharmPanelBot = Color(0xFF120B28)
private val CharmCard = Color(0xFF1E133F)
private val CharmRowAlt = Color(0xFF24174B)
private val CharmMuted = Color(0xFFC2B7E4)

@Composable
fun CharmAndActiveLevelsDialog(
    account: UserAccount,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
    onOpenTasks: (() -> Unit)? = null
) {
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    val badge = remember(account.chancePoints) { ZyroCatalog.badgeForChance(account.chancePoints) }
    val nextTier = remember(account.chancePoints) {
        ZyroCatalog.charmIconTiers.firstOrNull { account.chancePoints < it.minCharm }
    }
    val remainingCharm = remember(account.chancePoints, nextTier) {
        if (nextTier != null) (nextTier.minCharm - account.chancePoints).coerceAtLeast(0L) else 0L
    }

    // Active EXP derived from real persisted account metrics (no fake values)
    val totalExp = remember(account.goldCoins, account.chancePoints, account.loginStreak) {
        ((account.goldCoins / 50L) + (account.chancePoints / 10L) + (account.loginStreak * 25L)).coerceAtLeast(0L)
    }
    val activeLevel = remember(totalExp) {
        ((totalExp / 500L) + 1L).coerceIn(1L, 100L).toInt()
    }
    val expPerLevel = 500L
    val expInCurrentLevel = (totalExp % expPerLevel).coerceAtLeast(0L)
    val expNeeded = (expPerLevel - expInCurrentLevel).coerceAtLeast(1L)
    val expProgress = (expInCurrentLevel.toFloat() / expPerLevel.toFloat()).coerceIn(0f, 1f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 720.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    1.5.dp,
                    Brush.linearGradient(listOf(CharmGold, ElectricCyan.copy(alpha = 0.65f))),
                    RoundedCornerShape(28.dp)
                )
                .testTag("charm_active_levels_dialog"),
            color = CharmPanelBot,
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(CharmPanelTop, Color(0xFF1A1038), CharmPanelBot)))
            ) {
                // Header + Tabs matching Part 4 Video 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("charm_dialog_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Close levels",
                            tint = Color.White
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Charm Levels", "Active Levels").forEachIndexed { idx, label ->
                            val isSelected = selectedTab == idx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) Color.White.copy(alpha = 0.08f) else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 8.dp)
                                    .testTag(if (idx == 0) "tab_charm_levels" else "tab_active_levels"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) CharmGold else CharmMuted,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (isSelected) 44.dp else 0.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (isSelected) CharmGold else Color.Transparent)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { Spacer(modifier = Modifier.height(4.dp)) }

                        // Current Charm Hero Card
                        item {
                            Surface(
                                color = CharmCard,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.2.dp, CharmGold.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        UserAvatarCircle(
                                            avatarEmoji = account.avatarEmoji,
                                            customDpUri = account.customDpUri,
                                            size = 56.dp,
                                            borderColor = CharmGold
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = account.displayName.ifBlank { "ZYRO Player" },
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 15.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                CharmBadge3D(
                                                    level = charmLevelForPoints(account.chancePoints),
                                                    size = 28.dp
                                                )
                                            }
                                            Text(
                                                text = "Charm: ${formatExactNumber(account.chancePoints)}  •  ${badge.name}",
                                                color = ElectricCyan,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                    // Upgrade requirement pill
                                    Surface(
                                        color = if (nextTier != null) Color(0xFF281C54) else Color(0xFF14382E),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (nextTier != null) ElectricCyan.copy(alpha = 0.45f) else EmeraldPulse.copy(alpha = 0.6f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (nextTier != null) {
                                                "Need ${formatExactNumber(remainingCharm)} more Charm for ${nextTier.label} (5 Gold gift = 1 Charm)"
                                            } else {
                                                "Legend Emblem 21 Reached — Maximum Charm Tier!"
                                            },
                                            color = if (nextTier != null) Color.White else EmeraldPulse,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Charm Levels overview + sample icons row
                        item {
                            Surface(
                                color = CharmCard,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Charm Levels",
                                        color = CharmGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Charm represents a player's popularity. Gifts and protection from friends raise your Charm and unlock exclusive icons displayed next to your nickname in rooms.",
                                        color = CharmMuted,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(
                                            listOf(
                                                1 to "Star",
                                                4 to "Diamond",
                                                7 to "Crown",
                                                10 to "Royal",
                                                13 to "Castle",
                                                16 to "Wing",
                                                19 to "Legend"
                                            )
                                        ) { (lvl, label) ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Surface(
                                                    color = Color(0xFF2B1D56),
                                                    shape = CircleShape,
                                                    border = BorderStroke(1.dp, CharmGold.copy(alpha = 0.45f)),
                                                    modifier = Modifier.size(44.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        CharmBadge3D(level = lvl, size = 34.dp)
                                                    }
                                                }
                                                Text(label, fontSize = 9.sp, color = CharmMuted, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // How to Increase Charm rule card (5 Gold = 1 Charm)
                        item {
                            Surface(
                                color = CharmCard,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, RoseQuartz.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(RoseQuartz.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CardGiftcard,
                                            contentDescription = "Receive Gifts",
                                            tint = RoseQuartz
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "How to Increase Charm",
                                            color = CharmGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "Receive Gifts — 5 Gold's worth of gift = 1 Charm",
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Table Header
                        item {
                            Surface(
                                color = Color(0xFF2D1E5D),
                                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                                border = BorderStroke(1.dp, CharmGold.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Charm",
                                        color = CharmGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                    Text(
                                        text = "Tier / Unlock",
                                        color = CharmGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1.6f)
                                    )
                                    Text(
                                        text = "Icon",
                                        color = CharmGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                }
                            }
                        }

                        // Full 21-tier Charm Icon Table (Part 4 Video 2)
                        itemsIndexed(ZyroCatalog.charmIconTiers) { idx, tier ->
                            val reached = account.chancePoints >= tier.minCharm
                            val isCurrent = badge.minChance == tier.minCharm && reached
                            val isDiamond4 = tier.minCharm == ZyroCatalog.DIAMOND_4_CHANCE
                            val bg = when {
                                isCurrent -> Color(0xFF3A286E)
                                isDiamond4 -> Color(0xFF14314A)
                                idx % 2 == 0 -> CharmCard
                                else -> CharmRowAlt
                            }
                            Surface(
                                color = bg,
                                border = when {
                                    isCurrent -> BorderStroke(1.2.dp, CharmGold)
                                    isDiamond4 -> BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f))
                                    else -> BorderStroke(0.5.dp, Color.White.copy(alpha = 0.06f))
                                },
                                shape = if (idx == ZyroCatalog.charmIconTiers.lastIndex) {
                                    RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                                } else RoundedCornerShape(0.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tier.shortLabel,
                                        color = if (reached) CharmGold else Color.White.copy(alpha = 0.85f),
                                        fontWeight = if (isCurrent || isDiamond4) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                    Column(modifier = Modifier.weight(1.6f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = tier.label,
                                                color = if (isCurrent) CharmGold else Color.White,
                                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            )
                                            if (isCurrent) {
                                                Text(
                                                    text = "YOU",
                                                    color = ObsidianVoid,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(CharmGold)
                                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        if (isDiamond4) {
                                            Text(
                                                text = "Unlocks Family (12,800 G)",
                                                color = ElectricCyan,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.weight(0.8f),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CharmBadge3D(level = idx + 1, size = 30.dp)
                                        if (!reached && isDiamond4) {
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = "Locked",
                                                tint = CharmMuted,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        } else if (reached && isCurrent) {
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Active tier",
                                                tint = EmeraldPulse,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                } else {
                    // Tab 2: Active Levels (Part 4 Video 2)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { Spacer(modifier = Modifier.height(4.dp)) }

                        item {
                            Surface(
                                color = CharmCard,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        UserAvatarCircle(
                                            avatarEmoji = account.avatarEmoji,
                                            customDpUri = account.customDpUri,
                                            size = 56.dp,
                                            borderColor = ElectricCyan
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = account.displayName.ifBlank { "ZYRO Player" },
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    color = Color(0xFFD9480F),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = "Lv.$activeLevel",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 11.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { expProgress },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(7.dp)
                                                        .clip(RoundedCornerShape(4.dp)),
                                                    color = ElectricCyan,
                                                    trackColor = Color.White.copy(alpha = 0.14f)
                                                )
                                                Text(
                                                    text = "$expInCurrentLevel/$expPerLevel",
                                                    color = CharmMuted,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        color = Color(0xFF2B1C3D),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFFFF922B).copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Need $expNeeded EXP to Upgrade to Lv.${(activeLevel + 1).coerceAtMost(100)}",
                                            color = Color(0xFFFFC078),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                color = CharmCard,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Active Levels",
                                        color = CharmGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Active Levels signify your activeness in ZYRO. Earn EXP by completing daily/growth tasks, checking in, sitting in rooms, and playing board games like Who Is the Spy, Ludo, Jakaro, and Space Werewolf.",
                                        color = CharmMuted,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }

                        item {
                            Surface(
                                color = CharmCard,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "How to Level Up",
                                        color = CharmGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFF922B).copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.TaskAlt, contentDescription = "Complete Tasks", tint = Color(0xFFFFB266))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Complete Tasks", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(
                                                "Everyday Task, Check-In Streak (${account.loginStreak}d) & Growth Tasks",
                                                color = CharmMuted,
                                                fontSize = 11.sp
                                            )
                                        }
                                        if (onOpenTasks != null) {
                                            Button(
                                                onClick = { onDismiss(); onOpenTasks() },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFD9480F),
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Go", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldPulse.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.SportsEsports, contentDescription = "Play Board Games", tint = EmeraldPulse)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Play Board Games", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(
                                                "Play Ludo, Jakaro, Space Werewolf, Who Is the Spy & My Card",
                                                color = CharmMuted,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                color = CharmCard,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Game Levels", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        text = "Space Werewolf, Ludo, and Who Is the Spy track independent room progression. Keep joining active Game Rooms to climb weekly leaderboards!",
                                        color = CharmMuted,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

private fun formatExactNumber(value: Long): String = "%,d".format(value)
