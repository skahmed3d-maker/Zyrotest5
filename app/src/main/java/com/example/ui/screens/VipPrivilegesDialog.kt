package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FilterFrames
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldPulse
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class VipPrivilegeItem(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val minLevel: Int
)

private val vipPrivilegeCatalog = listOf(
    VipPrivilegeItem(Icons.Filled.CardGiftcard, "Sign-in Reward", "Up to 3,000 G first month", 1),
    VipPrivilegeItem(Icons.Filled.ChatBubble, "Chat Bubble", "VIP exclusive bubbles", 1),
    VipPrivilegeItem(Icons.Filled.Badge, "VIP Badge", "Special badge on profile", 1),
    VipPrivilegeItem(Icons.Filled.ColorLens, "Nickname Color", "Colored name while active", 1),
    VipPrivilegeItem(Icons.Filled.CloudSync, "Chat Roaming", "Cloud sync chat messages", 1),
    VipPrivilegeItem(Icons.Filled.AutoAwesome, "Entrance Effect", "Unlocks at VIP2", 2),
    VipPrivilegeItem(Icons.Filled.ChatBubble, "Room Bubble", "Unlocks at VIP2", 2),
    VipPrivilegeItem(Icons.Filled.Style, "Moments Card", "Unlocks at VIP2", 2),
    VipPrivilegeItem(Icons.Filled.Groups, "More Friends", "Unlocks at VIP2", 2),
    VipPrivilegeItem(Icons.Filled.CardGiftcard, "VIP Gifts", "Unlocks at VIP3", 3),
    VipPrivilegeItem(Icons.Filled.Groups, "Better Friends", "Unlocks at VIP4", 4),
    VipPrivilegeItem(Icons.Filled.NotificationsActive, "Server Notice", "Unlocks at VIP5", 5),
    VipPrivilegeItem(Icons.Filled.Campaign, "Broadcast", "Unlocks at VIP5", 5),
    VipPrivilegeItem(Icons.AutoMirrored.Filled.Undo, "Regret", "Unlocks at VIP5", 5),
    VipPrivilegeItem(Icons.Filled.VisibilityOff, "Incognito Visit", "Unlocks at VIP6", 6),
    VipPrivilegeItem(Icons.Filled.FilterFrames, "Advanced Frame", "Unlocks at VIP7", 7),
    VipPrivilegeItem(Icons.Filled.VisibilityOff, "Hide Recent Gifts", "Unlocks at VIP7", 7),
    VipPrivilegeItem(Icons.Filled.WorkspacePremium, "Exclusive Title", "Unlocks at VIP8", 8),
    VipPrivilegeItem(Icons.Filled.Shield, "Hide Guardian", "Unlocks at VIP8", 8),
    VipPrivilegeItem(Icons.Filled.Subtitles, "Bullet Screen", "Unlocks at VIP9", 9),
    VipPrivilegeItem(Icons.Filled.Redeem, "Custom Red Packet", "Custom cover at VIP9", 9),
    VipPrivilegeItem(Icons.Filled.Diamond, "Custom Gift", "Unlocks at VIP10", 10),
    VipPrivilegeItem(Icons.Filled.FilterFrames, "Custom Frame", "Unlocks at VIP11", 11),
    VipPrivilegeItem(Icons.Filled.Security, "Anti Kick / Mic", "Anti kick/leave at VIP11", 11)
)

@Composable
fun VipPrivilegesDialog(
    account: UserAccount,
    onRenewClick: () -> Unit,
    onSendToFriend: () -> Unit,
    onRestoreMembership: (((String) -> Unit) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var showAboutVip by remember { mutableStateOf(false) }
    var restoreMessage by remember { mutableStateOf<String?>(null) }
    var restoring by remember { mutableStateOf(false) }
    val vipActive = ZyroCatalog.isUserVipActive(account)
    val level = ZyroCatalog.vipLevelForPoints(account.vipPoints).coerceIn(1, 11)
    val nextLevel = (level + 1).coerceAtMost(11)
    val currentFloor = ZyroCatalog.vipThresholdForLevel(level)
    val nextTarget = ZyroCatalog.vipThresholdForLevel(nextLevel).coerceAtLeast(currentFloor + 1L)
    val progress = if (level >= 11) 1f else {
        ((account.vipPoints - currentFloor).toFloat() / (nextTarget - currentFloor).toFloat()).coerceIn(0f, 1f)
    }
    val expiryStr = remember(account.vipExpiresAtMs) {
        if (account.vipExpiresAtMs > 0L) {
            SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(account.vipExpiresAtMs))
        } else "Not subscribed"
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF1F162B), Color(0xFF130E1D), Color(0xFF0B0812))))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("vip_privileges_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(
                        "My Membership",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = { showAboutVip = true },
                        modifier = Modifier.testTag("vip_about_button")
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = "About VIP", tint = ChampagneGold)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Notice Banner when inactive
                    if (!vipActive) {
                        item {
                            Surface(
                                color = Color(0xFF3E3219),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "This privilege is unavailable to you. Renew your subscription to reclaim the privileges for your current level.",
                                    fontSize = 12.sp,
                                    color = Color(0xFFFFE7A8),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // VIP Card
                    item {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.linearGradient(
                                        if (vipActive) listOf(Color(0xFF4B2B14), Color(0xFF7A4E16), Color(0xFF2B1A0D))
                                        else listOf(Color(0xFF3B3532), Color(0xFF524B47), Color(0xFF252120))
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    UserAvatarCircle(
                                        avatarEmoji = account.avatarEmoji,
                                        customDpUri = account.customDpUri,
                                        size = 56.dp,
                                        borderColor = if (vipActive) ChampagneGold else Color.White.copy(0.4f)
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            VipDisplayNameText(
                                                name = ZyroCatalog.formatStyledName(account.displayName, account.styledNameStyle),
                                                isVipActive = vipActive,
                                                vipLevel = level,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                onLightBg = false,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            VipLevelTagPill(
                                                isVipActive = vipActive,
                                                vipLevel = level,
                                                compact = true
                                            )
                                        }
                                        Text(
                                            if (vipActive) "Active until $expiryStr" else "Last status: $expiryStr",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(0.78f)
                                        )
                                        Text(
                                            "V1 Red · V2+ Entry & Bubble · V5+ Gold · V8+ Shining",
                                            fontSize = 9.5.sp,
                                            color = ChampagneGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        color = if (vipActive) ChampagneGold else Color.White.copy(0.18f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(0.4f))
                                    ) {
                                        Text(
                                            "V$level",
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (vipActive) Color(0xFF2B1805) else Color.White,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Growth ${account.vipPoints}/$nextTarget", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(
                                            if (vipActive) when {
                                                level >= 8 -> "Active · Shining Name & V$level Entry"
                                                level >= 5 -> "Active · Golden Name & V$level Entry"
                                                level >= 3 -> "Active · Ruby Name & V$level Entry"
                                                level == 2 -> "Active · Red Name & V2 Entry"
                                                else -> "Active · Red Name ON"
                                            } else "Expired · VIP Perks Hidden",
                                            fontSize = 10.sp,
                                            color = if (vipActive) EmeraldPulse else Color(0xFFFDE68A)
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = ChampagneGold,
                                        trackColor = Color.White.copy(0.16f),
                                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("V$level", fontSize = 10.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                        Text(if (level >= 11) "MAX" else "V$nextLevel", fontSize = 10.sp, color = Color.White.copy(0.7f))
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            if (onRestoreMembership != null && !restoring) {
                                                restoring = true
                                                onRestoreMembership { msg ->
                                                    restoreMessage = msg
                                                    restoring = false
                                                }
                                            }
                                        },
                                        enabled = onRestoreMembership != null && !restoring,
                                        border = BorderStroke(1.dp, ChampagneGold.copy(0.6f)),
                                        shape = RoundedCornerShape(50),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(40.dp).testTag("vip_restore_membership_btn")
                                    ) {
                                        Text(
                                            if (restoring) "Checking..." else "Restore Membership",
                                            color = ChampagneGold,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    TextButton(onClick = { showAboutVip = true }) {
                                        Text("FAQ & Rules ›", color = Color(0xFFFFE7A8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                restoreMessage?.let { msg ->
                                    Text(msg, color = EmeraldPulse, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Title Header
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("══  VIP Privileges  ══", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text(
                                "The higher your VIP level is, the more privileges you get.",
                                color = Color.White.copy(0.72f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // 3-Column Privileges Grid (VIP1 – VIP11)
                    val rows = vipPrivilegeCatalog.chunked(3)
                    items(rows.size) { rowIndex ->
                        val rowItems = rows[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { priv ->
                                val unlocked = vipActive && level >= priv.minLevel
                                Surface(
                                    color = if (unlocked) Color(0xFF332312) else Color(0xFF1F192B),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (unlocked) ChampagneGold.copy(0.65f) else Color.White.copy(0.08f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (unlocked) 1f else 0.72f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (unlocked) ChampagneGold.copy(0.24f) else Color.White.copy(0.08f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (unlocked) ChampagneGold.copy(0.6f) else Color.White.copy(0.14f),
                                                    CircleShape
                                                )
                                        ) {
                                            Icon(
                                                imageVector = priv.icon,
                                                contentDescription = priv.title,
                                                tint = if (unlocked) ChampagneGold else Color.White.copy(0.65f),
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Text(
                                            priv.title,
                                            fontSize = 11.sp,
                                            color = if (unlocked) Color(0xFFFFE7A8) else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            priv.subtitle,
                                            fontSize = 9.sp,
                                            color = if (unlocked) Color(0xFFEBD39D) else TextMuted,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            lineHeight = 11.sp
                                        )
                                    }
                                }
                            }
                            repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }

            // Sticky Bottom Bar: Send to Friend + Golden Renew Now
            Surface(
                color = Color(0xFF171124),
                border = BorderStroke(1.dp, ChampagneGold.copy(0.25f)),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onSendToFriend,
                        border = BorderStroke(1.dp, ChampagneGold.copy(0.65f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("vip_send_to_friend_btn")
                    ) {
                        Text("Send to Friend", color = ChampagneGold, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Button(
                        onClick = onRenewClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1.2f).height(48.dp).testTag("vip_renew_now_btn")
                    ) {
                        Text(if (vipActive) "Upgrade / Renew" else "Renew Now", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            }
        }
    }

    if (showAboutVip) {
        val faqItems = listOf(
            "What is VIP?" to "ZYRO VIP unlocks profile nameplates, nickname colors, chat bubbles, room entrance effects, friend limit boosts, and higher-tier room privileges.",
            "What is the membership period?" to "VIP runs for the duration of your verified package (weekly/monthly/seasonal) until the expiry date shown on your VIP card.",
            "How do I upgrade VIP?" to "While VIP is active, every 100 Gold spent adds 1 VIP Growth point. Reaching a tier threshold upgrades your level automatically.",
            "How do I maintain VIP level?" to "Keep VIP active and meet the owner-configured maintenance target before your period ends. If missed, growth points may be adjusted per policy.",
            "What if my VIP was not credited?" to "Tap Restore Membership on your VIP card to re-check verified orders on the server and get your order reference code for support.",
            "Auto-renewal & cancellation" to "ZYRO on Android only enables auto-renewal if your payment method supports it and you explicitly opt in. You can cancel before renewal; there are no silent charges."
        )
        val growthRows = listOf(
            "VIP1" to "Initial",
            "VIP2" to "1,000",
            "VIP3" to "5,000",
            "VIP4" to "25,000",
            "VIP5" to "60,000",
            "VIP6" to "140,000",
            "VIP7" to "300,000",
            "VIP8" to "600,000",
            "VIP9" to "1,080,000",
            "VIP10" to "2,000,000",
            "VIP11" to "4,800,000"
        )
        val relegationRows = listOf(
            "VIP2" to "30d · Target 30 · Deduct 1,000",
            "VIP3" to "30d · Target 100 · Deduct 4,000",
            "VIP4" to "45d · Target 500 · Deduct 20,000",
            "VIP10" to "90d · Target 30,000 · Deduct 920,000",
            "VIP11" to "105d · Target 100,000 · Deduct 2,800,000"
        )
        AlertDialog(
            onDismissRequest = { showAboutVip = false },
            containerColor = Color(0xFF1C1330),
            title = { Text("About VIP, FAQ & Growth Table", color = ChampagneGold, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    faqItems.forEach { (q, a) ->
                        var expanded by remember(q) { mutableStateOf(q == "What is VIP?") }
                        Surface(
                            color = Color(0xFF281C44),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    (if (expanded) "▾ " else "▸ ") + q,
                                    color = ChampagneGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (expanded) {
                                    Text(a, color = Color.White.copy(0.9f), fontSize = 11.sp, lineHeight = 15.sp)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = Color.White.copy(0.14f))
                    Text("VIP1 – VIP11 Growth Thresholds", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Text("Reference values (owner-configurable remotely):", color = TextMuted, fontSize = 10.sp)
                    growthRows.forEach { (tier, pts) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tier, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(pts, color = Color(0xFFFFE7A8), fontSize = 11.sp)
                        }
                    }
                    HorizontalDivider(color = Color.White.copy(0.14f))
                    Text("Maintenance / Relegation Policy", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Text("Reference only — owner configures whether relegation is active:", color = TextMuted, fontSize = 10.sp)
                    relegationRows.forEach { (tier, rule) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tier, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(rule, color = Color(0xFFEBD39D), fontSize = 10.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutVip = false }) {
                    Text("Got it", color = ChampagneGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
