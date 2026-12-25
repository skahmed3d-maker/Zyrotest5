package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomDoc
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import kotlinx.coroutines.delay

/**
 * Global floating horizontal marquee banner broadcast across the ENTIRE app (Home, Messages,
 * Shop, Recharge, Discover, Profile, and inside other rooms) whenever ANY room launches a
 * 10K / 50K / 100K Red Packet.
 * - Slides horizontally across the very top edge from right to left for 5 seconds.
 * - Displays Sender, Pool Gold, Room Name, Room ID, & Enter button.
 */
@Composable
fun GlobalRedPacketBanner(
    rooms: List<RoomDoc>,
    activeRoomId: String?,
    onEnterRoom: (RoomDoc) -> Unit,
    modifier: Modifier = Modifier,
    applyInsets: Boolean = false
) {
    var dismissedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var visibleRoom by remember { mutableStateOf<RoomDoc?>(null) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val candidate = remember(rooms, activeRoomId, dismissedIds, nowMs) {
        rooms
            .filter { r ->
                r.activeRedPacketId.isNotBlank() &&
                    r.activeRedPacketId !in dismissedIds &&
                    r.activeRedPacketAmount > 0L &&
                    ZyroCatalog.isGlobalRedPacket(r.activeRedPacketAmount) &&
                    nowMs < (r.activeRedPacketDropAtMs + ZyroCatalog.RED_PACKET_RAIN_DURATION_MS + 5_000L)
            }
            .maxByOrNull { it.activeRedPacketStartMs }
    }

    LaunchedEffect(candidate?.activeRedPacketId) {
        if (candidate != null) {
            visibleRoom = candidate
            val targetId = candidate.activeRedPacketId
            // Display globally across the app and inside rooms for 5 seconds, updating countdown every second
            repeat(5) {
                nowMs = System.currentTimeMillis()
                delay(1000L)
            }
            dismissedIds = dismissedIds + targetId
            if (visibleRoom?.activeRedPacketId == targetId) {
                visibleRoom = null
            }
        } else {
            visibleRoom = null
        }
    }

    // Periodically refresh nowMs so expired packets don't stay eligible
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val activeBannerRoom = visibleRoom ?: return
    val isInTargetRoom = activeRoomId == activeBannerRoom.id
    Box(
        modifier = modifier
            .fillMaxWidth()
            .let { if (applyInsets) it.windowInsetsPadding(WindowInsets.safeDrawing) else it }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = visibleRoom != null,
            enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(420, easing = LinearEasing)) + fadeIn(tween(240)),
            exit = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(420, easing = LinearEasing)) + fadeOut(tween(240))
        ) {
            val room = activeBannerRoom
            val shimmerTransition = rememberInfiniteTransition(label = "rp_global_shimmer")
            val shimmerAlpha by shimmerTransition.animateFloat(
                initialValue = 0.65f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Reverse),
                label = "rp_global_alpha"
            )
            val secsLeft = ((room.activeRedPacketDropAtMs - nowMs) / 1000L).coerceAtLeast(0L)
            val statusText = if (secsLeft > 0L) {
                "Starts in ${secsLeft}s"
            } else {
                "RAINING NOW!"
            }
            val formattedGold = when {
                room.activeRedPacketAmount >= 1_000L && room.activeRedPacketAmount % 1_000L == 0L ->
                    "${room.activeRedPacketAmount / 1_000L}K"
                else -> "%,d".format(room.activeRedPacketAmount)
            }
            val shortRoomId = room.id.take(8).uppercase()
            val senderLabel = room.activeRedPacketSenderName.ifBlank { "Host" }

            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.8.dp, ChampagneGold.copy(alpha = shimmerAlpha)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xF57F1D1D), Color(0xF5B91C1C), Color(0xF5D97706))
                        )
                    )
                    .clickable {
                        dismissedIds = dismissedIds + room.activeRedPacketId
                        visibleRoom = null
                        if (!isInTargetRoom) onEnterRoom(room)
                    }
                    .testTag("global_red_packet_banner")
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealisticRedPacketEmblem(size = 44.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                "$senderLabel · $formattedGold Gold Red Packet",
                                style = MaterialTheme.typography.titleSmall,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${room.title} · Room ID: $shortRoomId · $statusText",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        if (!isInTargetRoom) {
                            Surface(
                                color = ChampagneGold,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clickable {
                                        dismissedIds = dismissedIds + room.activeRedPacketId
                                        visibleRoom = null
                                        onEnterRoom(room)
                                    }
                                    .testTag("global_red_packet_enter_btn")
                            ) {
                                Text(
                                    "Enter",
                                    color = Color(0xFF450A0A),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            Surface(
                                color = Color(0x44FFFFFF),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    if (secsLeft > 0L) "${secsLeft}s" else "LIVE",
                                    color = ChampagneGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                dismissedIds = dismissedIds + room.activeRedPacketId
                                visibleRoom = null
                            },
                            modifier = Modifier.testTag("global_red_packet_dismiss_btn")
                        ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Dismiss Red Packet alert",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    // Thin golden glow accent line across the bottom
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, ChampagneGold.copy(alpha = shimmerAlpha), Color.Transparent)
                                )
                            )
                    )
                }
            }
        }
    }
}
