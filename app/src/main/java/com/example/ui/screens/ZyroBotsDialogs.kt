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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.NotificationItem
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Immutable
data class ZyroAssistantSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val emoji: String,
    val accent: Color,
    val timeLabel: String
)

@Immutable
private data class BotFeedCard(
    val time: String,
    val title: String,
    val body: String,
    val actionLabel: String = "",
    val badge: String = "",
    val accent: Color = ElectricCyan,
    val actionKind: String = "NONE" // ROOM, EVENTS, STORE, SUPPORT, WEBSITE
)

val zyroOfficialAssistants = listOf(
    ZyroAssistantSpec(
        id = "bot_concierge",
        name = "ZYRO Concierge",
        subtitle = "Recharge offers · Refunds · Frame alerts",
        emoji = "🤖",
        accent = ChampagneGold,
        timeLabel = "Now"
    ),
    ZyroAssistantSpec(
        id = "bot_invite",
        name = "ZYRO Invite Bot",
        subtitle = "Voice Room invites from players you follow",
        emoji = "🎙️",
        accent = ElectricCyan,
        timeLabel = "15m"
    ),
    ZyroAssistantSpec(
        id = "bot_guard",
        name = "ZYRO Guard",
        subtitle = "Safety reports · Moderation & rule notices",
        emoji = "🛡️",
        accent = EmeraldPulse,
        timeLabel = "1h"
    ),
    ZyroAssistantSpec(
        id = "bot_knot",
        name = "ZYRO Knot Bot",
        subtitle = "CP proposals · Wedding alerts · CP Show",
        emoji = "💍",
        accent = RoseQuartz,
        timeLabel = "Today"
    ),
    ZyroAssistantSpec(
        id = "bot_bff",
        name = "ZYRO BFF Bot",
        subtitle = "Besties invites · Close friend updates",
        emoji = "🤝",
        accent = Color(0xFFA78BFA),
        timeLabel = "Today"
    ),
    ZyroAssistantSpec(
        id = "bot_events",
        name = "ZYRO Events Bot",
        subtitle = "Event Center is LIVE! Host & win rewards",
        emoji = "🎉",
        accent = StarYellow,
        timeLabel = "Live"
    )
)

/**
 * Part 6 Video (00:26 - 01:42): Full chat-style thread screen for each of the
 * 6 Official ZYRO System Assistants (Concierge, Invite, Guard, Knot, BFF, Events).
 */
@Composable
fun ZyroAssistantThreadDialog(
    bot: ZyroAssistantSpec,
    account: UserAccount,
    rooms: List<RoomDoc>,
    notifications: List<NotificationItem>,
    rechargeWebsiteUrl: String,
    onJoinRoom: (RoomDoc) -> Unit,
    onOpenStore: () -> Unit,
    onOpenEvents: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val firstRoom = rooms.firstOrNull()
    val secondRoom = rooms.drop(1).firstOrNull() ?: firstRoom

    val cards = when (bot.id) {
        "bot_concierge" -> listOf(
            BotFeedCard(
                time = "Today",
                badge = "REWARD",
                title = "Zyro of the World & Recharge Info",
                body = "Having trouble recharging? Use EasyPaisa, JazzCash, or Bank transfer via the Official Website. Send gifts in rooms to unlock Zyro of the World milestones from 1,500G up to 75,000G!",
                actionLabel = "Check Event",
                accent = ChampagneGold,
                actionKind = "EVENTS"
            ),
            BotFeedCard(
                time = "Yesterday",
                badge = "REFUND",
                title = "Game Registration Refund Notice",
                body = "If a host closes a board game lobby before it starts, your registration Gold is automatically refunded to your ZYRO wallet.",
                accent = ElectricCyan
            ),
            BotFeedCard(
                time = "Frame Alert",
                badge = "FRAME",
                title = "Avatar Frame: Hard Work (7 Days)",
                body = "Remember! Reaching Day 7 on the Daily Login calendar lets you unlock the stylish 'Hard Work' Avatar Frame (7d) displayed around your DP — or claim 50 Gold instead.",
                actionLabel = "Open Store",
                accent = RoseQuartz,
                actionKind = "STORE"
            )
        ) + notifications.take(3).map {
            BotFeedCard(
                time = "Notice",
                badge = it.agentType,
                title = it.title,
                body = it.body,
                accent = EmeraldPulse
            )
        }

        "bot_invite" -> if (rooms.isNotEmpty()) {
            rooms.take(5).mapIndexed { idx, room ->
                BotFeedCard(
                    time = if (idx == 0) "Just now" else "${idx * 12}m ago",
                    badge = "VOICE ROOM",
                    title = "${room.ownerName.ifBlank { "ZYRO Host" }} invited you to a Voice Room",
                    body = "${room.title}\nRoom ID: ${room.id.take(8).uppercase()} · ${room.category} · Lv.${room.level}",
                    actionLabel = "Tap to Join",
                    accent = ElectricCyan,
                    actionKind = "ROOM_${room.id}"
                )
            }
        } else {
            listOf(
                BotFeedCard(
                    time = "Live",
                    badge = "INVITES",
                    title = "No active room invites right now",
                    body = "Follow players and rooms you enjoy. Whenever a followed host opens a room or sends a rally invite, it will appear right here!",
                    actionLabel = "Open Store",
                    accent = ElectricCyan,
                    actionKind = "STORE"
                )
            )
        }

        "bot_guard" -> listOf(
            BotFeedCard(
                time = "Safety Center",
                badge = "GUIDELINES",
                title = "Community Safety Reminder",
                body = "To keep ZYRO friendly and welcoming for everyone, personal attacks, harassment, explicit content, or scams are strictly prohibited. Violating accounts may be restricted.",
                accent = EmeraldPulse
            ),
            BotFeedCard(
                time = "Report Log",
                badge = "PROTECTED",
                title = "Automated Report Status",
                body = "Whenever you report a player or room, ZYRO Guard logs your submission right here and notifies you once our moderation team takes action.",
                accent = ElectricCyan
            )
        ) + notifications.filter { it.agentType.contains("REPORTER", true) || it.agentType.contains("MOD", true) }.map {
            BotFeedCard(
                time = "Update",
                badge = "ACTION",
                title = it.title,
                body = it.body,
                accent = RoseQuartz
            )
        }

        "bot_knot" -> listOf(
            BotFeedCard(
                time = "CP System",
                badge = "MARRIAGE",
                title = if (account.cpPartnerZyroId.isNotBlank()) "CP Partner Linked: ${account.cpPartnerZyroId}" else "CP Proposal & Wedding Alerts",
                body = "When someone accepts your CP proposal, ZYRO Knot Bot announces your wedding schedule here, sends a 1-hour reminder before the ceremony, and links you straight to your CP Show!",
                actionLabel = if (firstRoom != null) "Open Voice Room" else "",
                accent = RoseQuartz,
                actionKind = if (firstRoom != null) "ROOM_${firstRoom.id}" else "NONE"
            ),
            BotFeedCard(
                time = "Reminder",
                badge = "TIP",
                title = "Unlock CP Ring & Wedding Room",
                body = "Reach 3,000 Charm (15,000 Gold in gifts) with your partner to activate an official CP Ring and display your bond card on your profile.",
                accent = ChampagneGold
            )
        )

        "bot_bff" -> listOf(
            BotFeedCard(
                time = "BFF Hub",
                badge = "BESTIES",
                title = "Close Friend & Besties Updates",
                body = "All friend relationship invites — Bro, Sis, Bestie, and Confidant — plus accept/reject updates and relationship termination notices are delivered privately here.",
                accent = Color(0xFFA78BFA)
            ),
            BotFeedCard(
                time = "Bond Tier",
                badge = "RIBBON",
                title = "Upgrade Your BFF Ribbon",
                body = "Gift 5,000 Gold (1,000 Charm) with your Bestie to unlock your glowing BFF Ribbon badge displayed on profiles and room cards!",
                accent = ElectricCyan
            )
        )

        else -> listOf(
            BotFeedCard(
                time = "LIVE NOW",
                badge = "EVENT CENTER",
                title = "Event Center is LIVE!",
                body = "Host your own talk show, singing night, birthday bash, or PK battle! Join Zyro of the World (1,500G → 75,000G Gift Cards, Entries, Room BGs & Frames sent to your Bag) or compete in Weekly PK King vs Queen for a Seat Chair!",
                actionLabel = "Open Event Center",
                accent = StarYellow,
                actionKind = "EVENTS"
            ),
            BotFeedCard(
                time = "Rewards",
                badge = "HIGHLIGHTS",
                title = "Frames, Chairs & Lucky Pool",
                body = "• Stylish Avatar Frames display ON TOP of / around your DP.\n• PK Chairs & Thrones display UNDER your DP while seated in rooms.\n• Send Lottery gifts for a Lucky Number in the weekly Gold Pool!",
                actionLabel = if (secondRoom != null) "Visit Live Room" else "Open Store",
                accent = ChampagneGold,
                actionKind = if (secondRoom != null) "ROOM_${secondRoom.id}" else "STORE"
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF1F163B), ObsidianVoid))
                )
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("assistant_thread_${bot.id}")
        ) {
            // Top bar
            Surface(color = MidnightSurface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("assistant_back_btn")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to messages",
                            tint = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(bot.accent.copy(0.22f))
                            .border(1.2.dp, bot.accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(bot.emoji, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                bot.name,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                color = ElectricCyan.copy(0.2f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    "Official",
                                    color = ElectricCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            bot.subtitle,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Messages list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cards) { card ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            card.time,
                            color = TextMuted,
                            fontSize = 10.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, card.accent.copy(0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (card.badge.isNotBlank()) {
                                        Surface(
                                            color = card.accent.copy(0.18f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                card.badge,
                                                color = card.accent,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        card.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    card.body,
                                    color = Color(0xFFD7D0EB),
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                                if (card.actionLabel.isNotBlank() && card.actionKind != "NONE") {
                                    HorizontalDivider(color = Color.White.copy(0.08f))
                                    TextButton(
                                        onClick = {
                                            when {
                                                card.actionKind.startsWith("ROOM_") -> {
                                                    val rId = card.actionKind.removePrefix("ROOM_")
                                                    val target = rooms.firstOrNull { it.id == rId } ?: rooms.firstOrNull()
                                                    if (target != null) {
                                                        onDismiss()
                                                        onJoinRoom(target)
                                                    } else onToast("No live room available yet.")
                                                }
                                                card.actionKind == "EVENTS" -> {
                                                    onDismiss()
                                                    onOpenEvents()
                                                }
                                                card.actionKind == "STORE" -> {
                                                    onDismiss()
                                                    onOpenStore()
                                                }
                                            }
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(
                                            "${card.actionLabel} ›",
                                            color = card.accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom quick links bar for ZYRO Concierge (matching video Official Website / Help Center / Contact Us)
            if (bot.id == "bot_concierge") {
                Surface(
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (rechargeWebsiteUrl.startsWith("https://", true)) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rechargeWebsiteUrl)))
                                    }.onFailure { onToast("Unable to open website.") }
                                } else onToast("Website link can be set in Owner Panel.")
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) { Text("Website", fontSize = 11.sp, maxLines = 1) }
                        OutlinedButton(
                            onClick = { onToast("Help Center: Report issues via ZYRO Guard anytime.") },
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) { Text("Help Center", fontSize = 11.sp, maxLines = 1) }
                        Button(
                            onClick = { onDismiss(); onOpenStore() },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) { Text("Recharge", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
                    }
                }
            }
        }
    }
}
