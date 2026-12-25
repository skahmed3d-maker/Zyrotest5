package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TimedBoxSpec
import com.example.data.ZyroCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Persistent daily Voice Room watch-time, completed task IDs, and claimed Treasure Box tracker.
 * Scoped per user UID + UTC day key so progress survives closing the dialog or switching rooms
 * and resets cleanly at 00:00 UTC every day.
 */
object DailyTreasureBoxStore {
    private const val PREFS = "zyro_daily_treasure_boxes_v1"

    private fun keyPrefix(uid: String): String {
        val day = ZyroCatalog.currentUtcDayKey()
        val safeUid = uid.ifBlank { "guest" }
        return "${safeUid}_$day"
    }

    fun loadWatchSeconds(ctx: Context, uid: String): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt("${keyPrefix(uid)}_watch_sec", 0)
            .coerceAtLeast(0)

    fun saveWatchSeconds(ctx: Context, uid: String, seconds: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt("${keyPrefix(uid)}_watch_sec", seconds.coerceAtLeast(0))
            .apply()
    }

    fun loadClaimedBoxes(ctx: Context, uid: String): Set<Int> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("${keyPrefix(uid)}_claimed", "")
            .orEmpty()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun markBoxClaimed(ctx: Context, uid: String, boxIndex: Int): Set<Int> {
        val next = loadClaimedBoxes(ctx, uid) + boxIndex
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("${keyPrefix(uid)}_claimed", next.sorted().joinToString(","))
            .apply()
        return next
    }

    fun loadCompletedTasks(ctx: Context, uid: String): Set<String> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("${keyPrefix(uid)}_tasks", "")
            .orEmpty()
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }

    fun markTaskCompleted(ctx: Context, uid: String, taskId: String): Set<String> {
        val next = loadCompletedTasks(ctx, uid) + taskId
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("${keyPrefix(uid)}_tasks", next.sorted().joinToString(","))
            .apply()
        return next
    }

    fun effectiveWatchSeconds(rawWatchSeconds: Int, completedTaskIds: Set<String>): Int =
        rawWatchSeconds + (completedTaskIds.size * 60)

    fun countReadyBoxes(
        effectiveSeconds: Int,
        claimedBoxes: Set<Int>,
        vipActive: Boolean
    ): Int {
        val boxes = ZyroCatalog.timedBoxes
        val free3Unlocked = effectiveSeconds >= (boxes.firstOrNull { it.index == 3 }?.unlockMinutes ?: 25) * 60
        val free6Unlocked = effectiveSeconds >= (boxes.firstOrNull { it.index == 6 }?.unlockMinutes ?: 60) * 60
        var count = 0
        for (box in boxes) {
            if (box.index in claimedBoxes) continue
            if (!box.vipOnly) {
                if (effectiveSeconds >= box.unlockMinutes * 60) count++
            } else if (vipActive) {
                val pairedUnlocked = if (box.index == 7) free3Unlocked else free6Unlocked
                if (pairedUnlocked) count++
            }
        }
        return count
    }
}

private enum class ChestState { CLAIMED, READY, COUNTDOWN, PREPARING, VIP_ONLY }

private fun formatCountdownMmSs(remainingSeconds: Int): String {
    val safe = remainingSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

/**
 * Custom 3D-style glossy Treasure Chest Canvas artwork matching the WePlay Daily Task sheet:
 * - Blue/Gold star chest for normal boxes (dimmed open-lid when Claimed)
 * - Pink/Gold "VIP" ribbon chest for VIP companion boxes
 */
@Composable
private fun TreasureChestIcon(
    isVip: Boolean,
    state: ChestState,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val pulse = if (state == ChestState.READY) {
        val inf = rememberInfiniteTransition(label = "chest_pulse")
        inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "chest_scale"
        ).value
    } else 1f

    val alpha = if (state == ChestState.CLAIMED) 0.48f else 1f

    Box(
        modifier = modifier
            .size(size)
            .scale(pulse)
            .alpha(alpha),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f

            // Glow halo behind ready or VIP chests
            if (state == ChestState.READY || (isVip && state != ChestState.CLAIMED)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (isVip) Color(0xFFF472B6).copy(alpha = 0.42f) else Color(0xFFFDE047).copy(alpha = 0.36f),
                            Color.Transparent
                        ),
                        center = Offset(cx, h * 0.52f),
                        radius = w * 0.55f
                    ),
                    radius = w * 0.55f,
                    center = Offset(cx, h * 0.52f)
                )
            }

            val bodyTop = h * 0.48f
            val bodyH = h * 0.38f
            val boxW = w * 0.72f
            val left = cx - boxW / 2f

            // Colors
            val bodyColors = when {
                state == ChestState.CLAIMED -> listOf(Color(0xFF64748B), Color(0xFF334155))
                isVip -> listOf(Color(0xFFF472B6), Color(0xFFDB2777))
                else -> listOf(Color(0xFF38BDF8), Color(0xFF0284C7))
            }
            val trimColors = when {
                state == ChestState.CLAIMED -> listOf(Color(0xFF94A3B8), Color(0xFF475569))
                else -> listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))
            }

            // Lid (flipped open when Claimed!)
            if (state == ChestState.CLAIMED) {
                drawRoundRect(
                    brush = Brush.verticalGradient(bodyColors),
                    topLeft = Offset(left + w * 0.02f, h * 0.14f),
                    size = Size(boxW - w * 0.04f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.08f)
                )
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(left + w * 0.06f, h * 0.34f),
                    size = Size(boxW - w * 0.12f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.04f)
                )
            } else {
                val lidH = h * 0.28f
                val lidTop = h * 0.23f
                // Rounded dome lid
                drawRoundRect(
                    brush = Brush.verticalGradient(if (isVip) listOf(Color(0xFFFDE047), Color(0xFFF97316)) else listOf(Color(0xFF7DD3FC), Color(0xFF0EA5E9))),
                    topLeft = Offset(left - w * 0.02f, lidTop),
                    size = Size(boxW + w * 0.04f, lidH),
                    cornerRadius = CornerRadius(w * 0.14f)
                )
                // Gold vertical straps on lid
                drawRoundRect(
                    brush = Brush.verticalGradient(trimColors),
                    topLeft = Offset(left + boxW * 0.10f, lidTop),
                    size = Size(w * 0.085f, lidH + bodyH * 0.12f),
                    cornerRadius = CornerRadius(w * 0.02f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(trimColors),
                    topLeft = Offset(left + boxW * 0.78f, lidTop),
                    size = Size(w * 0.085f, lidH + bodyH * 0.12f),
                    cornerRadius = CornerRadius(w * 0.02f)
                )
                // Glossy top rim highlight
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.45f),
                    topLeft = Offset(left + w * 0.10f, lidTop + h * 0.04f),
                    size = Size(boxW * 0.46f, h * 0.055f),
                    cornerRadius = CornerRadius(w * 0.03f)
                )
            }

            // Main chest body
            drawRoundRect(
                brush = Brush.verticalGradient(bodyColors),
                topLeft = Offset(left, bodyTop),
                size = Size(boxW, bodyH),
                cornerRadius = CornerRadius(w * 0.08f)
            )
            // Gold rim & vertical side bands
            drawRoundRect(
                brush = Brush.verticalGradient(trimColors),
                topLeft = Offset(left - w * 0.025f, bodyTop - h * 0.02f),
                size = Size(boxW + w * 0.05f, h * 0.085f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(trimColors),
                topLeft = Offset(left + boxW * 0.10f, bodyTop),
                size = Size(w * 0.085f, bodyH),
                cornerRadius = CornerRadius(w * 0.02f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(trimColors),
                topLeft = Offset(left + boxW * 0.78f, bodyTop),
                size = Size(w * 0.085f, bodyH),
                cornerRadius = CornerRadius(w * 0.02f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(trimColors),
                topLeft = Offset(left, bodyTop),
                size = Size(boxW, bodyH),
                cornerRadius = CornerRadius(w * 0.08f),
                style = Stroke(width = (w * 0.03f).coerceAtLeast(1.4f))
            )

            // Center clasp: Gold Star on Normal Chest, Gold Plate on VIP Chest
            if (isVip) {
                drawRoundRect(
                    brush = Brush.verticalGradient(trimColors),
                    topLeft = Offset(cx - w * 0.21f, bodyTop - h * 0.08f),
                    size = Size(w * 0.42f, h * 0.22f),
                    cornerRadius = CornerRadius(w * 0.05f)
                )
            } else {
                val starR = w * 0.145f
                val starCy = bodyTop + h * 0.03f
                val starPath = Path()
                for (i in 0 until 10) {
                    val ang = -PI / 2.0 + i * PI / 5.0
                    val rad = if (i % 2 == 0) starR else starR * 0.46f
                    val sx = cx + (cos(ang) * rad).toFloat()
                    val sy = starCy + (sin(ang) * rad).toFloat()
                    if (i == 0) starPath.moveTo(sx, sy) else starPath.lineTo(sx, sy)
                }
                starPath.close()
                drawPath(starPath, Brush.verticalGradient(trimColors))
                drawPath(starPath, Color.White.copy(alpha = 0.65f), style = Stroke(1.2f))
            }

            // Little sparkles on VIP chests
            if (isVip && state != ChestState.CLAIMED) {
                drawCircle(Color(0xFFFFFBEB), w * 0.032f, Offset(w * 0.15f, h * 0.28f))
                drawCircle(Color(0xFFFDE047), w * 0.036f, Offset(w * 0.87f, h * 0.22f))
            }
        }
        if (isVip) {
            Text(
                text = "VIP",
                color = if (state == ChestState.CLAIMED) Color(0xFF475569) else Color(0xFF9A3412),
                fontSize = (size.value * 0.155f).sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(top = size * 0.06f)
            )
        }
    }
}

@Composable
fun DailyTaskTreasureBoxSheet(
    vipActive: Boolean,
    rawWatchSeconds: Int,
    claimedBoxes: Set<Int>,
    completedTaskIds: Set<String>,
    onClaimBox: (TimedBoxSpec) -> Unit,
    onTaskAction: (taskId: String) -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val boxes = ZyroCatalog.timedBoxes
    val box1 = boxes.first { it.index == 1 } // 5m
    val box2 = boxes.first { it.index == 2 } // 15m
    val box3 = boxes.first { it.index == 3 } // 25m
    val box4 = boxes.first { it.index == 4 } // 30m
    val box5 = boxes.first { it.index == 5 } // 45m
    val box6 = boxes.first { it.index == 6 } // 60m (1 hour)
    val vip1 = boxes.first { it.index == 7 } // Paired with Box 3 (no separate timer!)
    val vip2 = boxes.first { it.index == 8 } // Paired with Box 6 (no separate timer!)

    val effectiveSeconds = remember(rawWatchSeconds, completedTaskIds) {
        DailyTreasureBoxStore.effectiveWatchSeconds(rawWatchSeconds, completedTaskIds)
    }

    // Sequential countdown logic: ONLY the first unclaimed free box still waiting shows live MM:SS!
    val freeBoxesOrdered = listOf(box1, box2, box3, box4, box5, box6)
    val activeCountdownBoxIndex = remember(effectiveSeconds, claimedBoxes) {
        freeBoxesOrdered.firstOrNull { box ->
            box.index !in claimedBoxes && effectiveSeconds < box.unlockMinutes * 60
        }?.index
    }

    fun freeBoxState(box: TimedBoxSpec): ChestState = when {
        box.index in claimedBoxes -> ChestState.CLAIMED
        effectiveSeconds >= box.unlockMinutes * 60 -> ChestState.READY
        box.index == activeCountdownBoxIndex -> ChestState.COUNTDOWN
        else -> ChestState.PREPARING
    }

    fun freeBoxLabel(box: TimedBoxSpec, state: ChestState): String = when (state) {
        ChestState.CLAIMED -> "Claimed"
        ChestState.READY -> "Claim"
        ChestState.COUNTDOWN -> formatCountdownMmSs((box.unlockMinutes * 60) - effectiveSeconds)
        ChestState.PREPARING -> "Preparing"
        ChestState.VIP_ONLY -> "VIP Only"
    }

    // VIP companion boxes share the exact unlock state of their paired free box (no separate timer!)
    fun vipBoxState(vipBox: TimedBoxSpec, pairedFree: TimedBoxSpec): ChestState = when {
        vipBox.index in claimedBoxes -> ChestState.CLAIMED
        !vipActive -> ChestState.VIP_ONLY
        effectiveSeconds >= pairedFree.unlockMinutes * 60 -> ChestState.READY
        else -> ChestState.PREPARING
    }

    fun vipBoxLabel(state: ChestState): String = when (state) {
        ChestState.CLAIMED -> "Claimed"
        ChestState.READY -> "Claim"
        ChestState.VIP_ONLY -> "VIP Only"
        else -> "Preparing"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                color = Color(0xFF1A1B2E),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clickable(enabled = false) {}
                    .testTag("daily_task_treasure_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header
                    Text(
                        text = "Daily Task",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Watching for some time in the Voice Room to open corresponding Treasure Box~",
                        color = Color(0xFFB4B6C9),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(18.dp))

                    // Row 1: Box 1 (5m), Box 2 (15m), Paired [Box 3 (25m) | VIP Box 1]
                    ChestRow(
                        leftBox = box1,
                        leftState = freeBoxState(box1),
                        leftLabel = freeBoxLabel(box1, freeBoxState(box1)),
                        midBox = box2,
                        midState = freeBoxState(box2),
                        midLabel = freeBoxLabel(box2, freeBoxState(box2)),
                        pairedFree = box3,
                        pairedFreeState = freeBoxState(box3),
                        pairedFreeLabel = freeBoxLabel(box3, freeBoxState(box3)),
                        vipBox = vip1,
                        vipState = vipBoxState(vip1, box3),
                        vipLabel = vipBoxLabel(vipBoxState(vip1, box3)),
                        onClickBox = { spec, state ->
                            when (state) {
                                ChestState.READY -> onClaimBox(spec)
                                ChestState.CLAIMED -> onToast("Already claimed today!")
                                ChestState.VIP_ONLY -> onToast("Activate VIP membership to claim this VIP Treasure Box!")
                                ChestState.COUNTDOWN -> onToast("Keep staying in the room: ${formatCountdownMmSs((spec.unlockMinutes * 60) - effectiveSeconds)} left.")
                                ChestState.PREPARING -> {
                                    if (spec.vipOnly) {
                                        onToast("Unlocks automatically with Box 3 (${box3.unlockMinutes} min)!")
                                    } else {
                                        onToast("Opens after ${spec.unlockMinutes} minutes in the Voice Room.")
                                    }
                                }
                            }
                        }
                    )

                    Spacer(Modifier.height(14.dp))

                    // Row 2: Box 4 (30m), Box 5 (45m), Paired [Box 6 (60m / 1h) | VIP Box 2]
                    ChestRow(
                        leftBox = box4,
                        leftState = freeBoxState(box4),
                        leftLabel = freeBoxLabel(box4, freeBoxState(box4)),
                        midBox = box5,
                        midState = freeBoxState(box5),
                        midLabel = freeBoxLabel(box5, freeBoxState(box5)),
                        pairedFree = box6,
                        pairedFreeState = freeBoxState(box6),
                        pairedFreeLabel = freeBoxLabel(box6, freeBoxState(box6)),
                        vipBox = vip2,
                        vipState = vipBoxState(vip2, box6),
                        vipLabel = vipBoxLabel(vipBoxState(vip2, box6)),
                        onClickBox = { spec, state ->
                            when (state) {
                                ChestState.READY -> onClaimBox(spec)
                                ChestState.CLAIMED -> onToast("Already claimed today!")
                                ChestState.VIP_ONLY -> onToast("Activate VIP membership to claim this VIP Treasure Box!")
                                ChestState.COUNTDOWN -> onToast("Keep staying in the room: ${formatCountdownMmSs((spec.unlockMinutes * 60) - effectiveSeconds)} left.")
                                ChestState.PREPARING -> {
                                    if (spec.vipOnly) {
                                        onToast("Unlocks automatically with Box 6 (1 hour)!")
                                    } else {
                                        onToast("Opens after ${spec.unlockMinutes} minutes in the Voice Room.")
                                    }
                                }
                            }
                        }
                    )

                    Spacer(Modifier.height(18.dp))

                    // Task time-reduction hint matching WePlay screenshot
                    Text(
                        text = "Every task you completed will decrease the countdown of treasure box opening for 1 minute",
                        color = Color(0xFFD5D7EA),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(14.dp))

                    // 3 Daily Task rows matching screenshot
                    val tasks = listOf(
                        Triple("follow", "Follow a Voice Room", "🏠"),
                        Triple("gift", "Send Gift for One Time", "🎁"),
                        Triple("msg", "Send Message for One Time", "💬")
                    )
                    tasks.forEachIndexed { idx, (taskId, title, emoji) ->
                        val isDone = taskId in completedTaskIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 16.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(
                                    width = 1.4.dp,
                                    color = if (isDone) Color.White.copy(alpha = 0.25f) else Color(0xFF22D3EE)
                                ),
                                modifier = Modifier
                                    .widthIn(min = 84.dp)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = !isDone) { onTaskAction(taskId) }
                                    .testTag("daily_task_btn_$taskId")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (isDone) "Done" else "Go",
                                        color = if (isDone) Color(0xFF8B8EA8) else Color(0xFF22D3EE),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        if (idx < tasks.lastIndex) {
                            Spacer(Modifier.height(2.dp))
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Today's Room Time: ${formatCountdownMmSs(rawWatchSeconds)}" +
                            if (completedTaskIds.isNotEmpty()) " (+${completedTaskIds.size} min task bonus)" else "",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ChestRow(
    leftBox: TimedBoxSpec,
    leftState: ChestState,
    leftLabel: String,
    midBox: TimedBoxSpec,
    midState: ChestState,
    midLabel: String,
    pairedFree: TimedBoxSpec,
    pairedFreeState: ChestState,
    pairedFreeLabel: String,
    vipBox: TimedBoxSpec,
    vipState: ChestState,
    vipLabel: String,
    onClickBox: (TimedBoxSpec, ChestState) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ChestSlot(
            spec = leftBox,
            state = leftState,
            label = leftLabel,
            onClick = { onClickBox(leftBox, leftState) },
            modifier = Modifier.weight(1f)
        )
        ChestSlot(
            spec = midBox,
            state = midState,
            label = midLabel,
            onClick = { onClickBox(midBox, midState) },
            modifier = Modifier.weight(1f)
        )
        // Soft purple-slate paired container linking Free Box + VIP companion box (NO separate VIP timer!)
        Surface(
            color = Color(0xFF282742),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(2.05f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChestSlot(
                    spec = pairedFree,
                    state = pairedFreeState,
                    label = pairedFreeLabel,
                    onClick = { onClickBox(pairedFree, pairedFreeState) },
                    modifier = Modifier.weight(1f)
                )
                ChestSlot(
                    spec = vipBox,
                    state = vipState,
                    label = vipLabel,
                    onClick = { onClickBox(vipBox, vipState) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ChestSlot(
    spec: TimedBoxSpec,
    state: ChestState,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelColor = when (state) {
        ChestState.CLAIMED -> Color(0xFF7B7E98)
        ChestState.READY -> Color(0xFFFDE047)
        ChestState.COUNTDOWN -> Color.White
        ChestState.VIP_ONLY -> Color(0xFFB8BACC)
        ChestState.PREPARING -> Color(0xFFB8BACC)
    }
    Column(
        modifier = modifier
            .heightIn(min = 88.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("open_blind_box_${spec.index}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TreasureChestIcon(
            isVip = spec.vipOnly,
            state = state,
            size = 54.dp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = labelColor,
            fontSize = 11.5.sp,
            fontWeight = if (state == ChestState.READY || state == ChestState.COUNTDOWN) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
