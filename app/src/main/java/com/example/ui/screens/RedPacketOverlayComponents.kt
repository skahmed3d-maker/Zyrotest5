package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RedPacketClaimDoc
import com.example.data.RedPacketEventDoc
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.mutableStateOf
import kotlin.math.hypot

/**
 * Compact bottom-corner countdown badge shown inside the voice room while a
 * 10K / 50K / 100K Red Packet counts down to 0 before the rain begins.
 * Timer-only card (no Join / Join Ad button).
 */
@Composable
fun RedPacketInRoomAlertBanner(
    senderName: String,
    amount: Long,
    dropAtMs: Long,
    participantCount: Int,
    alreadyJoined: Boolean,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMs by remember(dropAtMs) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(dropAtMs) {
        while (System.currentTimeMillis() < dropAtMs) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
        nowMs = System.currentTimeMillis()
    }
    val secsLeft = ((dropAtMs - nowMs) / 1000L).coerceAtLeast(0L)
    if (secsLeft <= 0L) return

    val pulseTransition = rememberInfiniteTransition(label = "rp_corner_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse),
        label = "rp_corner_scale"
    )
    val shortAmount = when {
        amount >= 1_000L && amount % 1_000L == 0L -> "${amount / 1_000L}K"
        else -> "%,d".format(amount)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.6.dp, ChampagneGold),
        color = Color.Transparent,
        shadowElevation = 10.dp,
        modifier = modifier
            .scale(pulseScale)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xF5991B1B), Color(0xF5450A0A)))
            )
            .testTag("in_room_red_packet_alert")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            RealisticRedPacketEmblem(size = 44.dp)
            Text(
                text = "%02d:%02d".format(secsLeft / 60L, secsLeft % 60L),
                color = ChampagneGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "$shortAmount G",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

private data class BlastBurst(
    val id: Long,
    val xPx: Float,
    val yPx: Float,
    val label: String = "+BLAST!"
)

private data class EnvelopePos(
    val index: Int,
    val centerX: Float,
    val centerY: Float
)

/**
 * Isolated Red Packet Rain overlay with smooth falling glossy envelopes and
 * instant pointer-down hit registration so rapid taps ALWAYS register blasts
 * and never get cancelled by moving 40ms recompositions or stale layout sizes.
 */
@Composable
fun RedPacketRainOverlay(
    dropAtMs: Long,
    tapCount: Int,
    onTapPacket: () -> Unit,
    modifier: Modifier = Modifier,
    burstLabel: String = "+BLAST!",
    statusBanner: String? = null
) {
    val rainEndMs = dropAtMs + ZyroCatalog.RED_PACKET_RAIN_DURATION_MS
    var nowMs by remember(dropAtMs) { mutableLongStateOf(System.currentTimeMillis()) }
    var nextBurstId by remember(dropAtMs) { mutableLongStateOf(1L) }
    val activeBursts = remember(dropAtMs) { mutableStateListOf<BlastBurst>() }
    var containerSize by remember(dropAtMs) { mutableStateOf(IntSize.Zero) }
    val latestOnTap by rememberUpdatedState(onTapPacket)
    val latestBurstLabel by rememberUpdatedState(burstLabel)

    LaunchedEffect(dropAtMs) {
        while (System.currentTimeMillis() < rainEndMs) {
            nowMs = System.currentTimeMillis()
            delay(40L)
        }
        nowMs = System.currentTimeMillis()
    }
    val rainProgress = ((nowMs - dropAtMs).toFloat() / ZyroCatalog.RED_PACKET_RAIN_DURATION_MS.toFloat()).coerceIn(0f, 1f)
    val secsRainLeft = ((rainEndMs - nowMs) / 1000L).coerceAtLeast(0L)

    // Single top-to-bottom drop wave (NEVER respawns or loops infinitely!)
    data class RainEnvelopeSlot(
        val id: Int,
        val laneXFrac: Float,
        val startDelayFrac: Float,
        val travelFrac: Float
    )
    val slots = remember(dropAtMs) {
        listOf(
            RainEnvelopeSlot(0, 0.08f, 0.00f, 0.72f),
            RainEnvelopeSlot(1, 0.23f, 0.10f, 0.70f),
            RainEnvelopeSlot(2, 0.39f, 0.04f, 0.74f),
            RainEnvelopeSlot(3, 0.55f, 0.16f, 0.68f),
            RainEnvelopeSlot(4, 0.70f, 0.08f, 0.72f),
            RainEnvelopeSlot(5, 0.83f, 0.14f, 0.70f),
            RainEnvelopeSlot(6, 0.16f, 0.24f, 0.70f),
            RainEnvelopeSlot(7, 0.47f, 0.28f, 0.68f),
            RainEnvelopeSlot(8, 0.64f, 0.22f, 0.72f),
            RainEnvelopeSlot(9, 0.31f, 0.32f, 0.66f)
        )
    }
    // Permanently blasted envelopes for this single rain event (false = alive, true = blasted & gone)
    val blastedFlags = remember(dropAtMs) {
        mutableStateListOf(false, false, false, false, false, false, false, false, false, false)
    }

    val envelopeFractions = slots.map { slot ->
        val localP = ((rainProgress - slot.startDelayFrac) / slot.travelFrac)
        val onScreen = !blastedFlags[slot.id] && localP in 0f..1.06f
        val xFrac = (slot.laneXFrac + sin(localP.coerceIn(0f, 1f) * 2.0 * PI + slot.id).toFloat() * 0.025f).coerceIn(0.05f, 0.84f)
        val yFrac = -0.12f + localP.coerceIn(0f, 1.15f) * 1.18f
        Triple(slot.id, Pair(xFrac, yFrac), onScreen)
    }
    val latestEnvelopes by rememberUpdatedState(envelopeFractions)
    val latestSize by rememberUpdatedState(containerSize)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.22f))
            .testTag("red_packet_rain_overlay")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { containerSize = it }
                .pointerInput(dropAtMs) {
                    val halfPacketPx = 32.dp.toPx()
                    val hitRadiusPx = 82.dp.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val tapPos = down.position
                        val wPx = latestSize.width.toFloat().coerceAtLeast(size.width.toFloat()).coerceAtLeast(1f)
                        val hPx = latestSize.height.toFloat().coerceAtLeast(size.height.toFloat()).coerceAtLeast(1f)

                        // Strict per-envelope hit detection using live measured container size
                        val livePositions = latestEnvelopes
                            .filter { it.third }
                            .map { (idx, xy, _) ->
                                EnvelopePos(idx, xy.first * wPx + halfPacketPx, xy.second * hPx + halfPacketPx)
                            }
                        val nearest = livePositions.minByOrNull { hypot(it.centerX - tapPos.x, it.centerY - tapPos.y) }
                        val hitDist = nearest?.let { hypot(it.centerX - tapPos.x, it.centerY - tapPos.y) } ?: Float.MAX_VALUE

                        if (nearest != null && hitDist <= hitRadiusPx) {
                            down.consume()
                            val hitIdx = nearest.index
                            if (!blastedFlags[hitIdx]) {
                                blastedFlags[hitIdx] = true
                                latestOnTap()
                                val bid = nextBurstId++
                                activeBursts.add(BlastBurst(bid, nearest.centerX, nearest.centerY, latestBurstLabel))
                                if (activeBursts.size > 12) activeBursts.removeAt(0)
                            }
                        }
                    }
                }
        ) {
            val maxW = maxWidth
            val maxH = maxHeight

            // Render only live (non-blasted) envelopes so each tapped packet visually vanishes on blast
            envelopeFractions.forEach { (i, xy, alive) ->
                if (alive) {
                    val xOff = maxW * xy.first
                    val yOff = maxH * xy.second
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (xOff.toPx()).roundToInt(),
                                    y = (yOff.toPx()).roundToInt()
                                )
                            }
                            .size(64.dp)
                            .testTag("rain_packet_$i"),
                        contentAlignment = Alignment.Center
                    ) {
                        RealisticRedPacketEmblem(size = 60.dp)
                    }
                }
            }

            // Active golden blast explosions right at each blasted envelope's center
            activeBursts.toList().forEach { burst ->
                RedPacketBlastEffect(
                    centerX = burst.xPx,
                    centerY = burst.yPx,
                    label = burst.label,
                    onComplete = { activeBursts.removeAll { it.id == burst.id } },
                    keyId = burst.id
                )
            }
        }

        // Top live counter pill (drawn cleanly over rain without blocking hits)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = Color(0xEE7F1D1D),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, ChampagneGold),
                shadowElevation = 8.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    RealisticRedPacketEmblem(size = 24.dp)
                    Text(
                        "TAP TO BLAST! ${secsRainLeft}s · Hits: $tapCount",
                        color = ChampagneGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
            if (!statusBanner.isNullOrBlank()) {
                Surface(
                    color = Color(0xE8160B2D),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EmeraldPulse)
                ) {
                    Text(
                        text = statusBanner,
                        color = EmeraldPulse,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RedPacketBlastEffect(
    centerX: Float,
    centerY: Float,
    label: String = "+BLAST!",
    onComplete: () -> Unit,
    keyId: Long
) {
    val progress = remember(keyId) { Animatable(0f) }
    LaunchedEffect(keyId) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 480, easing = LinearEasing))
        onComplete()
    }
    val p = progress.value
    val alpha = (1f - p).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = 24f + p * 115f
            drawCircle(
                color = ChampagneGold.copy(alpha = alpha * 0.9f),
                radius = radius,
                center = Offset(centerX, centerY),
                style = Stroke(width = (10f * (1f - p)).coerceAtLeast(1.5f))
            )
            for (k in 0 until 8) {
                val angle = (k * 2.0 * PI / 8.0)
                val dist = 16f + p * 130f
                val sx = centerX + (cos(angle) * dist).toFloat()
                val sy = centerY + (sin(angle) * dist).toFloat()
                drawCircle(
                    color = (if (k % 2 == 0) Color(0xFFFFD166) else Color(0xFFFF5252)).copy(alpha = alpha),
                    radius = (11f * (1f - p * 0.7f)).coerceAtLeast(2f),
                    center = Offset(sx, sy)
                )
            }
        }
        Text(
            text = label,
            color = ChampagneGold.copy(alpha = alpha),
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.offset {
                IntOffset(
                    x = (centerX - 42f).roundToInt(),
                    y = (centerY - 36f - p * 64f).roundToInt()
                )
            }
        )
    }
}

/**
 * Post-event summary showing a brief Calculating state, then exact Gold earned by every
 * participant who tapped (full pool split among actual tappers; 1 tapper wins 100%).
 */
@Composable
fun RedPacketResultsDialog(
    event: RedPacketEventDoc?,
    claims: List<RedPacketClaimDoc>,
    myUid: String,
    fallbackAmount: Long,
    fallbackSender: String,
    calculating: Boolean = false,
    onDismiss: () -> Unit
) {
    val totalPool = event?.totalAmount ?: fallbackAmount
    val sender = event?.senderName?.ifBlank { fallbackSender } ?: fallbackSender
    val myClaim = claims.firstOrNull { it.uid == myUid }
    val expiredGold = event?.unclaimedExpiredGold ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RealisticRedPacketEmblem(size = 38.dp)
                Column {
                    Text(
                        if (calculating) "Calculating Rewards..." else "Red Packet Results",
                        color = ChampagneGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                    Text("%,d Gold Pool · By $sender".format(totalPool), color = TextSecondary, fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (calculating) {
                    Surface(
                        color = Color(0xFF1E1438),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = ChampagneGold, modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
                            Text(
                                "Splitting %,d Gold among everyone who tapped...".format(totalPool),
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    if (myClaim != null) {
                        Surface(
                            color = EmeraldPulse.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "You received +%,d Gold (%d blasts)!".format(myClaim.rewardGold, myClaim.tappedCount),
                                color = EmeraldPulse,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (claims.isEmpty()) {
                        Text(
                            text = if (expiredGold > 0L) "No participants claimed before expiry." else "Finalizing reward distribution...",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(claims, key = { _, c -> c.uid }) { idx, claim ->
                                val isMe = claim.uid == myUid
                                Surface(
                                    color = if (isMe) ElectricCyan.copy(alpha = 0.16f) else Color(0xFF1E1438),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isMe) ElectricCyan else Color(0xFF312456)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF312456)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (idx == 0) "#1" else "${idx + 1}",
                                                color = ChampagneGold,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = claim.userName.ifBlank { "Member" } + if (isMe) " (You)" else "",
                                                color = Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${claim.tappedCount} blasts",
                                                color = TextSecondary,
                                                fontSize = 10.5.sp
                                            )
                                        }
                                        Text(
                                            text = "+%,d G".format(claim.rewardGold),
                                            color = ChampagneGold,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (expiredGold > 0L) {
                        Text(
                            text = "Expired unclaimed Gold: %,d G".format(expiredGold),
                            color = Color(0xFFFCA5A5),
                            fontSize = 11.sp
                        )
                    } else if ((event?.remainingAmount ?: 0L) > 0L) {
                        Text(
                            text = "Remaining pool: %,d G".format(event?.remainingAmount ?: 0L),
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Close", color = ElectricCyan, fontWeight = FontWeight.Bold)
            }
        }
    )
}
