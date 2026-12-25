package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.EventItem
import com.example.data.PublicProfile
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.StarYellow
import com.example.ui.theme.TextSecondary

/**
 * Legacy helper retained solely to avoid breaking callers; no hardcoded event bonuses are awarded.
 */
object ZyroEventPrefs {
    private const val PREF_NAME = "zyro_event_prefs"

    fun addEventGiftSpend(context: Context, uid: String, amountGold: Long) {
        if (amountGold <= 0L) return
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val current = prefs.getLong("gift_spend_$uid", 0L)
        prefs.edit().putLong("gift_spend_$uid", current + amountGold).apply()
    }
}

/**
 * Events Center — displays ONLY live events created and turned ON (status == "PUBLISHED")
 * by the Owner from Owner Panel. When no Owner-published event is active, displays strictly
 * "No Event" with zero bonuses, fake milestones, or promotional banners.
 */
@Composable
fun ZyroEventCenterDialog(
    account: UserAccount,
    profiles: List<PublicProfile>,
    rooms: List<RoomDoc>,
    publishedEvents: List<EventItem> = emptyList(),
    onClaimMilestoneReward: (title: String, bonusGold: Long) -> Unit = { _, _ -> },
    onClaimMilestoneWithId: ((milestoneId: String, title: String, bonusGold: Long) -> Unit)? = null,
    onOpenRoom: (RoomDoc) -> Unit = {},
    onOpenStore: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val activeOwnerEvents = remember(publishedEvents) {
        publishedEvents.filter { it.status.equals("PUBLISHED", ignoreCase = true) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            color = Color(0xFF130B29),
            modifier = Modifier
                .fillMaxSize()
                .testTag("zyro_event_center_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF261452), Color(0xFF150B30), Color(0xFF0C071B))
                        )
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("events_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Close events",
                            tint = Color.White
                        )
                    }
                    EventsBadgeIcon3D(size = 24.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Events",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 19.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                val destinyContext = androidx.compose.ui.platform.LocalContext.current
                val destinyRepo = remember(destinyContext) { com.example.data.DestinyChosenRepository(destinyContext) }
                val destinyConfig by destinyRepo.observeConfig().collectAsState(
                    initial = com.example.data.DestinyChosenConfigDoc(enabled = false)
                )
                var showDestinyEvent by remember { mutableStateOf(false) }

                if (showDestinyEvent && destinyConfig.enabled) {
                    DestinyChosenEventDialog(
                        account = account,
                        config = destinyConfig,
                        onToast = {},
                        onDismiss = { showDestinyEvent = false }
                    )
                }

                if (activeOwnerEvents.isEmpty() && !destinyConfig.enabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                            .testTag("no_event_state"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.EventBusy,
                                    contentDescription = "No event",
                                    tint = ChampagneGold.copy(alpha = 0.85f),
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Text(
                                text = "No Event",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (destinyConfig.enabled) {
                            item {
                                Surface(
                                    color = Color(0xFF2D1658),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.5.dp, ChampagneGold),
                                    onClick = { showDestinyEvent = true },
                                    modifier = Modifier.fillMaxWidth().testTag("event_center_destiny_card")
                                ) {
                                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Destiny Chosen", color = ChampagneGold, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                            Surface(color = EmeraldPulse.copy(0.2f), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, EmeraldPulse)) {
                                                Text("LIVE", color = EmeraldPulse, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        }
                                        Text("Weekly Lottery • Live Pool: ${destinyConfig.prizePoolCoins} Gold", color = Color.White, fontSize = 12.sp)
                                        Text("Tap to open rules, Mystery Range, 3 Reward Tabs & Gift Rank", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                        items(activeOwnerEvents, key = { it.id }) { event ->
                            Surface(
                                color = Color(0xFF1F1442),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("owner_event_card_${event.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(
                                            color = EmeraldPulse.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, EmeraldPulse)
                                        ) {
                                            Text(
                                                text = "LIVE",
                                                color = EmeraldPulse,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (event.theme.isNotBlank()) {
                                            Text(
                                                text = event.theme,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ChampagneGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = event.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    if (event.description.isNotBlank()) {
                                        Text(
                                            text = event.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    if (event.rewardSummary.isNotBlank()) {
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.28f),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                EventsBadgeIcon3D(size = 20.dp)
                                                Text(
                                                    text = event.rewardSummary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = StarYellow,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    if (event.rulesText.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Info,
                                                contentDescription = "Event rules",
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = event.rulesText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    if (event.startLabel.isNotBlank() || event.endLabel.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.CalendarMonth,
                                                contentDescription = "Schedule",
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = listOf(event.startLabel, event.endLabel)
                                                    .filter { it.isNotBlank() }
                                                    .joinToString(" → "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
