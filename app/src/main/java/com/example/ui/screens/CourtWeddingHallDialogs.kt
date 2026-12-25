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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.PublicProfile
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
data class WeddingHallListing(
    val id: String,
    val groomName: String,
    val groomEmoji: String,
    val groomDp: String,
    val brideName: String,
    val brideEmoji: String,
    val brideDp: String,
    val ringEmoji: String,
    val timeWindow: String,
    val allowStrangers: Boolean,
    val hostsPresent: Boolean,
    val roomCode: String,
    val title: String,
    val initialHearts: Int = 145
)

/**
 * Part 7 Video (00:38 - 01:26): Court Hub (Propose / Wedding / Divorce + Today's Wedding).
 */
@Composable
fun ZyroCourtSection(
    account: UserAccount,
    profiles: List<PublicProfile>,
    onProposeClick: () -> Unit,
    onDivorceClick: () -> Unit,
    onToast: (String) -> Unit
) {
    var selectedInvitation by remember { mutableStateOf<WeddingHallListing?>(null) }
    var activeWeddingHall by remember { mutableStateOf<WeddingHallListing?>(null) }

    val listings = remember(account.userId, account.cpPartnerZyroId, profiles) {
        buildList {
            if (account.cpPartnerZyroId.isNotBlank()) {
                val partner = profiles.firstOrNull { it.zyroId == account.cpPartnerZyroId }
                add(
                    WeddingHallListing(
                        id = "wed_own",
                        groomName = account.displayName.ifBlank { "You" },
                        groomEmoji = account.avatarEmoji,
                        groomDp = account.customDpUri,
                        brideName = partner?.displayName ?: account.cpPartnerZyroId,
                        brideEmoji = partner?.avatarEmoji ?: "💖",
                        brideDp = partner?.customDpUri.orEmpty(),
                        ringEmoji = "💍",
                        timeWindow = "20:00 – 23:00",
                        allowStrangers = true,
                        hostsPresent = true,
                        roomCode = "W${account.zyroId.takeLast(5)}",
                        title = "Your Official Wedding Hall",
                        initialHearts = 188
                    )
                )
            }
            // Also list live couple showcases from real profiles when present
            val pairPool = profiles.filter { it.userId != account.userId }
            val ringIcons = listOf("💎", "💍", "🦋", "👑")
            val slots = listOf("20:00 – 00:00", "20:30 – 00:30", "21:30 – 01:30", "22:00 – 02:00")
            pairPool.chunked(2).take(3).forEachIndexed { idx, chunk ->
                val a = chunk.first()
                val b = chunk.getOrNull(1)
                add(
                    WeddingHallListing(
                        id = "wed_pair_$idx",
                        groomName = a.displayName.ifBlank { "Guest ${idx + 1}" },
                        groomEmoji = a.avatarEmoji,
                        groomDp = a.customDpUri,
                        brideName = b?.displayName ?: "Open Partner",
                        brideEmoji = b?.avatarEmoji ?: "💖",
                        brideDp = b?.customDpUri.orEmpty(),
                        ringEmoji = ringIcons[idx % ringIcons.size],
                        timeWindow = slots[idx % slots.size],
                        allowStrangers = idx == 0 || idx == 2,
                        hostsPresent = true,
                        roomCode = "W${8120 + idx * 17}",
                        title = "${a.displayName.take(10)} & ${b?.displayName?.take(10) ?: "Partner"} Wedding",
                        initialHearts = 120 + idx * 25
                    )
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 3 Action Tiles: Propose / Wedding / Divorce
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CourtActionTile(
                emoji = "💍",
                label = "Propose",
                gradient = listOf(Color(0xFFEC4899), Color(0xFFBE185D)),
                modifier = Modifier.weight(1f).testTag("court_propose_btn"),
                onClick = onProposeClick
            )
            CourtActionTile(
                emoji = "🏰",
                label = "Wedding",
                gradient = listOf(Color(0xFF8B5CF6), Color(0xFF5B21B6)),
                modifier = Modifier.weight(1f).testTag("court_wedding_btn"),
                onClick = {
                    val own = listings.firstOrNull { it.id == "wed_own" } ?: listings.firstOrNull()
                    if (own != null) selectedInvitation = own
                    else onToast("Propose and link a CP partner first to unlock your Wedding Hall!")
                }
            )
            CourtActionTile(
                emoji = "💔",
                label = "Divorce",
                gradient = listOf(Color(0xFF0EA5E9), Color(0xFF0369A1)),
                modifier = Modifier.weight(1f).testTag("court_divorce_btn"),
                onClick = onDivorceClick
            )
        }

        // Today's Wedding Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("💘", fontSize = 16.sp)
                Text("Today's Wedding", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
            Text("${listings.size} Hall(s)", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
        }

        if (listings.isEmpty()) {
            EmptyHintCard("No live weddings right now. Tap Propose to link your CP Partner and book your Wedding Hall!")
        } else {
            listings.forEach { wed ->
                Surface(
                    color = MidnightSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, RoseQuartz.copy(0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedInvitation = wed }
                        .testTag("wedding_card_${wed.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${wed.groomName} & ${wed.brideName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                                Text(wed.timeWindow, fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatarCircle(wed.groomEmoji, wed.groomDp, size = 50.dp, borderColor = ElectricCyan)
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(listOf(RoseQuartz.copy(0.35f), Color.Transparent))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(wed.ringEmoji, fontSize = 28.sp)
                            }
                            UserAvatarCircle(wed.brideEmoji, wed.brideDp, size = 50.dp, borderColor = RoseQuartz)
                        }
                    }
                }
            }
        }
    }

    selectedInvitation?.let { wed ->
        WeddingInvitationDialog(
            listing = wed,
            isHost = wed.id == "wed_own",
            onEnter = { allowAttempt ->
                if (!wed.hostsPresent && wed.id != "wed_own") {
                    onToast("Neither the bride nor the groom is in the room. Cannot enter.")
                } else if (!allowAttempt && wed.id != "wed_own") {
                    onToast("The wedding allows no strangers' presence.")
                } else {
                    selectedInvitation = null
                    activeWeddingHall = wed
                }
            },
            onDismiss = { selectedInvitation = null }
        )
    }

    activeWeddingHall?.let { wed ->
        WeddingHallRoomDialog(
            listing = wed,
            account = account,
            onToast = onToast,
            onExit = { activeWeddingHall = null }
        )
    }
}

@Composable
private fun CourtActionTile(
    emoji: String,
    label: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(gradient))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 24.sp)
            Spacer(Modifier.height(4.dp))
            Text(label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        }
    }
}

@Composable
fun WeddingInvitationDialog(
    listing: WeddingHallListing,
    isHost: Boolean,
    onEnter: (allowStrangers: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var allowStrangers by remember { mutableStateOf(listing.allowStrangers) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier.fillMaxWidth(0.9f),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = Color(0xFF281242),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, Brush.linearGradient(listOf(StarYellow, RoseQuartz, ElectricCyan))),
                modifier = Modifier.fillMaxWidth().testTag("wedding_invitation_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF5A1D56), Color(0xFF2A144D), Color(0xFF161030)))
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🎀  WEDDING INVITATION  🎀", color = StarYellow, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text(
                        "Meeting the right one at the right time is the most beautiful thing in our life.\nWe request the honor of your presence~",
                        color = Color(0xFFF3E8FF),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatarCircle(listing.groomEmoji, listing.groomDp, size = 62.dp, borderColor = ElectricCyan)
                        Text(listing.ringEmoji, fontSize = 26.sp)
                        UserAvatarCircle(listing.brideEmoji, listing.brideDp, size = 62.dp, borderColor = RoseQuartz)
                    }
                    Text(
                        "${listing.groomName}  ♥  ${listing.brideName}",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center
                    )
                    Surface(color = Color.Black.copy(0.3f), shape = RoundedCornerShape(50)) {
                        Text(
                            "Hall Time: ${listing.timeWindow} · ID ${listing.roomCode}",
                            color = StarYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    if (isHost) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Allow strangers into Hall", color = Color.White, fontSize = 12.sp)
                            Switch(checked = allowStrangers, onCheckedChange = { allowStrangers = it })
                        }
                    }
                    Button(
                        onClick = { onEnter(allowStrangers) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("wedding_invite_enter_btn")
                    ) {
                        Text(if (isHost) "Enter & Decorate Hall" else "Enter Wedding Hall", fontWeight = FontWeight.Black)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun WeddingHallRoomDialog(
    listing: WeddingHallListing,
    account: UserAccount,
    onToast: (String) -> Unit,
    onExit: () -> Unit
) {
    var hearts by remember { mutableIntStateOf(listing.initialHearts) }
    var showOnlineSheet by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = { showExitConfirm = true }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF4A184A), Color(0xFF21113B), Color(0xFF100A24)))
                )
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(14.dp)
                .testTag("wedding_hall_room")
        ) {
            // Top bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(listing.title, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Wedding · ID: ${listing.roomCode}", color = StarYellow, fontSize = 11.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = RoseQuartz.copy(0.28f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, RoseQuartz),
                        modifier = Modifier.clickable { hearts += 1 }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, contentDescription = "Send heart", tint = RoseQuartz, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("$hearts", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                    Surface(
                        color = Color.White.copy(0.14f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clickable { showOnlineSheet = true }
                    ) {
                        Text("Online 6", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                    IconButton(onClick = { showExitConfirm = true }) {
                        Icon(Icons.Filled.Close, contentDescription = "Exit hall", tint = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Bride & Groom Crown Seats
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                WeddingRoleSeat(listing.groomName, listing.groomEmoji, listing.groomDp, "Groom", Color(0xFF0EA5E9), isCrown = true)
                Text(listing.ringEmoji, fontSize = 36.sp)
                WeddingRoleSeat(listing.brideName, listing.brideEmoji, listing.brideDp, "Bride", RoseQuartz, isCrown = true)
            }

            Spacer(Modifier.height(18.dp))

            // Groomsman, Bridesmaid, MC & Guest seats
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                WeddingRoleSeat(account.displayName.take(8).ifBlank { "You" }, account.avatarEmoji, account.customDpUri, "Groomsman", ChampagneGold)
                WeddingRoleSeat("MC Host", "🎤", "", "MC", ElectricCyan)
                WeddingRoleSeat("Open", "+", "", "Bridesmaid", RoseQuartz)
                WeddingRoleSeat("Locked", "🔒", "", "VIP", TextMuted)
            }

            Spacer(Modifier.weight(1f))

            // System safety notice (matching video 01:10)
            Surface(
                color = Color.Black.copy(0.45f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StarYellow.copy(0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("✨ Welcome to ZYRO Wedding Hall", color = StarYellow, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Text(
                        "Harassment, cursing, and unsafe content are strictly prohibited. Enjoy celebrating together responsibly and report any violations via ZYRO Guard.",
                        color = Color(0xFFE5DEFF),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Bottom bar: Send Blessing / Gift
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        hearts += 10
                        onToast("Sent Wedding Blessing! +10 Hearts")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Send Blessing", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        hearts += 50
                        onToast("Shower of Confetti & Ring Gift Sent!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Wedding Gift", fontWeight = FontWeight.Black)
                }
            }
        }
    }

    if (showOnlineSheet) {
        AlertDialog(
            onDismissRequest = { showOnlineSheet = false },
            containerColor = MidnightSurface,
            title = { Text("Wedding Hall Roles", fontWeight = FontWeight.Bold, color = StarYellow) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "${listing.brideName}" to "Bride",
                        "${listing.groomName}" to "Groom",
                        account.displayName.ifBlank { "You" } to "Groomsman",
                        "MC Host" to "MC"
                    ).forEach { (name, role) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Surface(color = RoseQuartz.copy(0.22f), shape = RoundedCornerShape(50)) {
                                Text(role, color = RoseQuartz, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showOnlineSheet = false }) { Text("Close", color = StarYellow) } }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = MidnightSurface,
            title = { Text("Exit from the room?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to leave this Wedding Hall?", color = TextSecondary) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White),
                    onClick = { showExitConfirm = false; onExit() }
                ) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { showExitConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun WeddingRoleSeat(
    name: String,
    emoji: String,
    dpUri: String,
    role: String,
    accent: Color,
    isCrown: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(contentAlignment = Alignment.Center) {
            UserAvatarCircle(
                avatarEmoji = emoji,
                customDpUri = dpUri,
                size = if (isCrown) 64.dp else 52.dp,
                borderColor = accent
            )
            Surface(
                color = accent,
                shape = RoundedCornerShape(50),
                modifier = Modifier.align(Alignment.BottomCenter).offset(y = 8.dp)
            ) {
                Text(role, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(name.take(10), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
