package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RoomDailyExpDoc
import com.example.data.RoomDoc
import com.example.data.RoomUserDailyExpDoc
import com.example.data.ZyroCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AdvancedRoomLevelRow(
    val level: Int,
    val expLabel: String,
    val members: String,
    val admins: String,
    val coOwners: String,
    val recCards: String,
    val background: String,
    val guestSeatLabel: String,
    val guestSeatUnlocked: Boolean
)

private val advancedRoomLevelRows = listOf(
    AdvancedRoomLevelRow(1, "-", "1k", "3", "-", "2", "-", "✗", false),
    AdvancedRoomLevelRow(2, "8k", "2k", "4", "-", "2", "Club", "✗", false),
    AdvancedRoomLevelRow(3, "30k", "3k", "5", "-", "2", "-", "✗", false),
    AdvancedRoomLevelRow(4, "100k", "5k", "6", "-", "2", "Secret Kingdom", "✗", false),
    AdvancedRoomLevelRow(5, "300k", "7k", "7", "1", "3", "-", "✗", false),
    AdvancedRoomLevelRow(6, "800k", "10k", "8", "1", "3", "Stars of a different world", "+2", true),
    AdvancedRoomLevelRow(7, "2000k", "20k", "9", "1", "4", "-", "+4", true),
    AdvancedRoomLevelRow(8, "4800k", "30k", "10", "2", "4", "Future City", "✓ +6", true),
    AdvancedRoomLevelRow(9, "11000k", "40k", "12", "2", "5", "-", "✓ +6", true),
    AdvancedRoomLevelRow(10, "24000k", "50k", "15", "2", "5", "Custom background", "✓ +6", true)
)

private fun levelBadgeColors(level: Int): Triple<Color, Color, Color> {
    val palette = roomLevelPalette(level)
    return Triple(palette.highlight, palette.primary, palette.deep)
}

@Composable
fun AdvancedLevelGemBadge(
    level: Int,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val (light, mid, deep) = remember(level) { levelBadgeColors(level) }
    val sides = when {
        level <= 4 -> 4 // crisp faceted diamond
        level <= 6 -> 5 // royal pentagon shield
        else -> 6       // mythic hexagon crest
    }
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerR = w * 0.45f
            val innerR = w * 0.34f

            // Soft radial glow behind gem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(mid.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = Offset(cx, cy)
            )

            // Side ribbon wings for higher levels (Lv.3+)
            if (level >= 3) {
                val wingL = Path().apply {
                    moveTo(cx - outerR * 0.5f, cy - outerR * 0.14f)
                    lineTo(cx - outerR * 1.05f, cy - outerR * 0.26f)
                    lineTo(cx - outerR * 0.88f, cy + outerR * 0.12f)
                    lineTo(cx - outerR * 0.55f, cy + outerR * 0.24f)
                    close()
                }
                val wingR = Path().apply {
                    moveTo(cx + outerR * 0.5f, cy - outerR * 0.14f)
                    lineTo(cx + outerR * 1.05f, cy - outerR * 0.26f)
                    lineTo(cx + outerR * 0.88f, cy + outerR * 0.12f)
                    lineTo(cx + outerR * 0.55f, cy + outerR * 0.24f)
                    close()
                }
                drawPath(wingL, brush = Brush.linearGradient(listOf(light, mid)))
                drawPath(wingR, brush = Brush.linearGradient(listOf(light, mid)))
            }

            // Bottom tail ribbons for Lv.4+
            if (level >= 4) {
                val tailL = Path().apply {
                    moveTo(cx - outerR * 0.25f, cy + outerR * 0.55f)
                    lineTo(cx - outerR * 0.58f, cy + outerR * 1.02f)
                    lineTo(cx - outerR * 0.16f, cy + outerR * 0.88f)
                    close()
                }
                val tailR = Path().apply {
                    moveTo(cx + outerR * 0.25f, cy + outerR * 0.55f)
                    lineTo(cx + outerR * 0.58f, cy + outerR * 1.02f)
                    lineTo(cx + outerR * 0.16f, cy + outerR * 0.88f)
                    close()
                }
                drawPath(tailL, color = mid)
                drawPath(tailR, color = deep)
            }

            // Outer faceted polygon
            val outerPath = Path()
            val innerPath = Path()
            val startAngle = -PI / 2.0
            for (i in 0 until sides) {
                val a = startAngle + (i * 2.0 * PI / sides)
                val ox = cx + (cos(a) * outerR).toFloat()
                val oy = cy + (sin(a) * outerR).toFloat()
                val ix = cx + (cos(a) * innerR).toFloat()
                val iy = cy + (sin(a) * innerR).toFloat()
                if (i == 0) {
                    outerPath.moveTo(ox, oy)
                    innerPath.moveTo(ix, iy)
                } else {
                    outerPath.lineTo(ox, oy)
                    innerPath.lineTo(ix, iy)
                }
            }
            outerPath.close()
            innerPath.close()

            drawPath(
                path = outerPath,
                brush = Brush.verticalGradient(listOf(light, mid, deep))
            )
            drawPath(
                path = outerPath,
                color = Color.White.copy(alpha = 0.82f),
                style = Stroke(width = (w * 0.03f).coerceAtLeast(1.5f))
            )
            drawPath(
                path = innerPath,
                brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), mid, deep.copy(alpha = 0.9f)))
            )
        }
        Text(
            text = level.coerceIn(1, 10).toString(),
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = (size.value * 0.34f).sp
        )
    }
}

@Composable
fun LevelsOfAdvancedVoiceRoomScreen(
    room: RoomDoc,
    dailyExp: RoomDailyExpDoc? = null,
    myDailyExp: RoomUserDailyExpDoc? = null,
    isVip: Boolean = false,
    onPreviewBackground: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val currentLvl = room.level.toInt().coerceIn(1, 10)
    val prevThreshold = ZyroCatalog.roomLevelThresholds.getOrNull((currentLvl - 1).coerceAtLeast(0)) ?: 0L
    val nextThreshold = ZyroCatalog.roomLevelThresholds.getOrNull(currentLvl)
    val targetTotal = nextThreshold ?: ZyroCatalog.roomLevelThresholds.last()
    val rawProgress = if (nextThreshold == null) {
        1f
    } else {
        ((room.points - prevThreshold).toFloat() / (nextThreshold - prevThreshold).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    }
    val animProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(600),
        label = "room_lvl_progress"
    )

    val playTotal = (dailyExp?.playExpTotal ?: 0L).coerceIn(0L, ZyroCatalog.ROOM_DAILY_PLAY_EXP_CAP)
    val giftTotal = (dailyExp?.giftExpTotal ?: 0L).coerceIn(0L, ZyroCatalog.ROOM_DAILY_GIFT_EXP_CAP)
    val dayTotal = (dailyExp?.totalExp ?: (playTotal + giftTotal)).coerceIn(0L, ZyroCatalog.ROOM_DAILY_TOTAL_EXP_CAP)
    val remainingDaily = (ZyroCatalog.ROOM_DAILY_TOTAL_EXP_CAP - dayTotal).coerceAtLeast(0L)
    val myPlay = (myDailyExp?.playExp ?: 0L).coerceAtLeast(0L)
    val myGift = (myDailyExp?.giftExp ?: 0L).coerceAtLeast(0L)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Tasks Today, 1 = Level Explanation
    var showRuleTip by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            color = Color.White,
            modifier = Modifier
                .fillMaxSize()
                .testTag("levels_advanced_room_screen")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
            ) {
                // Clean white top navigation bar matching WePlay reference
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("levels_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF334155)
                        )
                    }
                    Text(
                        text = "Levels of Advanced Voice Room",
                        color = Color(0xFF1E293B),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { showRuleTip = !showRuleTip },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("levels_info_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "System info",
                            tint = Color(0xFF334155)
                        )
                    }
                }

                if (showRuleTip) {
                    Surface(
                        color = Color(0xFFF0F9FF),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Room EXP syncs transactionally and refreshes daily at 00:00 UTC. Remaining today: ${"%,d".format(remainingDaily)} / 55,000 EXP.",
                            color = Color(0xFF0369A1),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Light Cyan Hero Level Progress Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFE8F8FC), Color(0xFFD9F3FA))
                            )
                        )
                        .border(1.dp, Color(0xFFC7EEF8), RoundedCornerShape(18.dp))
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AdvancedLevelGemBadge(level = currentLvl, size = 94.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = room.title.ifBlank { "Advanced Voice Room" },
                            color = Color(0xFF0F172A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(14.dp))

                        // Progress Track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.85f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animProgress.coerceIn(0.02f, 1f))
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF38BDF8), Color(0xFF06B6D4))
                                        )
                                    )
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lv$currentLvl",
                                color = Color(0xFF0F172A),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (nextThreshold == null) {
                                    "${"%,d".format(room.points)} (MAX)"
                                } else {
                                    "${room.points}/${targetTotal}"
                                },
                                color = Color(0xFF0891B2),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (currentLvl >= 10) "MAX" else "Lv${currentLvl + 1}",
                                color = Color(0xFF0F172A),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Rounded Pill Tabs: Tasks Today | Level Explanation
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFF3F4F6))
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Tasks Today", "Level Explanation").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            color = if (active) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(50),
                            shadowElevation = if (active) 2.dp else 0.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedTab = idx }
                                .testTag(if (idx == 0) "levels_tab_tasks" else "levels_tab_explanation")
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color(0xFF0F172A) else Color(0xFF64748B),
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (selectedTab == 0) {
                    TasksTodayContent(
                        room = room,
                        playTotal = playTotal,
                        giftTotal = giftTotal,
                        dayTotal = dayTotal,
                        remainingDaily = remainingDaily,
                        myPlay = myPlay,
                        myGift = myGift,
                        isVip = isVip
                    )
                } else {
                    LevelExplanationTable(
                        currentLevel = currentLvl,
                        onPreviewBackground = onPreviewBackground
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TasksTodayContent(
    room: RoomDoc,
    playTotal: Long,
    giftTotal: Long,
    dayTotal: Long,
    remainingDaily: Long,
    myPlay: Long,
    myGift: Long,
    isVip: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily Allowance Summary Banner
        Surface(
            color = Color(0xFFF0FDFA),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFF99F6E4)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Daily Room EXP Cap",
                        color = Color(0xFF0F766E),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${"%,d".format(dayTotal)} / 55,000",
                        color = Color(0xFF0D9488),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFCCFBF1))
                ) {
                    val ratio = (dayTotal.toFloat() / ZyroCatalog.ROOM_DAILY_TOTAL_EXP_CAP.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(ratio.coerceAtLeast(if (dayTotal > 0L) 0.02f else 0f))
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF14B8A6))
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Remaining Allowance Today: ${"%,d".format(remainingDaily)} EXP" +
                        if (room.passwordEnabled) " · Room is LOCKED (Red Packet EXP paused)" else "",
                    color = if (room.passwordEnabled) Color(0xFFDC2626) else Color(0xFF475569),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Task 1: Play Voice Room
        DailyTaskCard(
            iconBg = Color(0xFFE0F2FE),
            iconTint = Color(0xFF0284C7),
            icon = { Icon(Icons.Default.Mic, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(22.dp)) },
            title = "Play Voice Room",
            ruleText = "5 Minutes / 5 EXP (Double for VIP)" + if (isVip) " · VIP Active (10 EXP)" else "",
            myContribution = myPlay,
            current = playTotal,
            cap = ZyroCatalog.ROOM_DAILY_PLAY_EXP_CAP,
            barColor = Color(0xFF0EA5E9)
        )

        // Task 2: Send Gifts or Red Packets
        DailyTaskCard(
            iconBg = Color(0xFFFFF1F2),
            iconTint = Color(0xFFE11D48),
            icon = { Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color(0xFFE11D48), modifier = Modifier.size(22.dp)) },
            title = "Send Gifts or Red Packets",
            ruleText = "10 Gold / 1 EXP (Only 10K & 50K Red Packets qualify)",
            myContribution = myGift,
            current = giftTotal,
            cap = ZyroCatalog.ROOM_DAILY_GIFT_EXP_CAP,
            barColor = Color(0xFFF43F5E)
        )

        // Important System Rules
        Surface(
            color = Color(0xFFF8FAFC),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF0284C7),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        "Important System Rules",
                        color = Color(0xFF0F172A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                val rules = listOf(
                    "1. EXP updates are reconciled transactionally and calculated on an hourly/UTC daily reset schedule.",
                    "2. Only 10,000 Gold and 50,000 Gold Red Packets count toward room EXP. 600, 1,800, 3,000, and 100,000 Gold packets do not grant EXP.",
                    "3. Password-locked rooms cannot earn Red Packet EXP while the room lock is enabled.",
                    "4. Room-wide daily EXP limit is strictly 55,000 EXP (5,000 Play Voice Room + 50,000 Gifts & eligible Red Packets).",
                    "5. VIP members earn Double EXP (10 EXP per 5 min) for Play Voice Room sitting time only.",
                    "6. Every sitting interval, gift, and Red Packet transaction is duplicate-protected by Firestore transaction IDs.",
                    "7. Remaining daily EXP allowance resets at 00:00 UTC: ${"%,d".format(remainingDaily)} EXP left today."
                )
                rules.forEach { rule ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(13.dp)
                        )
                        Text(
                            text = rule,
                            color = Color(0xFF475569),
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyTaskCard(
    iconBg: Color,
    iconTint: Color,
    icon: @Composable () -> Unit,
    title: String,
    ruleText: String,
    myContribution: Long,
    current: Long,
    cap: Long,
    barColor: Color
) {
    val ratio = (current.toFloat() / cap.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = Color(0xFF0F172A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(ruleText, color = Color(0xFF64748B), fontSize = 11.5.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "My Contribution: ${"%,d".format(myContribution)}",
                    color = iconTint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Progress: ${"%,d".format(current)}/${"%,d".format(cap)}",
                    color = Color(0xFF334155),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFF1F5F9))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(ratio.coerceAtLeast(if (current > 0L) 0.02f else 0f))
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun LevelExplanationTable(
    currentLevel: Int,
    onPreviewBackground: (String) -> Unit
) {
    val hScroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.horizontalScroll(hScroll)) {
                Column {
                    // Header row
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF8FAFC))
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableHeaderCell("Levels", 68.dp)
                        TableHeaderCell("EXP", 76.dp)
                        TableHeaderCell("Members", 72.dp)
                        TableHeaderCell("Admins", 64.dp)
                        TableHeaderCell("Number of\nCo-Owners", 88.dp)
                        TableHeaderCell("Recommendation\nCard", 112.dp)
                        TableHeaderCell("Voice Room\nBackground", 128.dp)
                        TableHeaderCell("Guest seat", 84.dp)
                    }
                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    advancedRoomLevelRows.forEachIndexed { idx, row ->
                        val isCurrent = row.level == currentLevel
                        Row(
                            modifier = Modifier
                                .background(
                                    when {
                                        isCurrent -> Color(0xFFE8F8FC)
                                        idx % 2 == 1 -> Color(0xFFFCFDFF)
                                        else -> Color.White
                                    }
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.width(68.dp), contentAlignment = Alignment.Center) {
                                AdvancedLevelGemBadge(level = row.level, size = 34.dp)
                            }
                            TableDataCell(row.expLabel, 76.dp, bold = isCurrent)
                            TableDataCell(row.members, 72.dp)
                            TableDataCell(row.admins, 64.dp)
                            TableDataCell(row.coOwners, 88.dp)
                            TableDataCell(row.recCards, 112.dp)
                            Box(
                                modifier = Modifier
                                    .width(128.dp)
                                    .clickable(enabled = row.background != "-") {
                                        onPreviewBackground(row.background)
                                    }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = row.background,
                                        color = Color(0xFF1E293B),
                                        fontSize = 11.5.sp,
                                        fontWeight = if (row.background != "-") FontWeight.SemiBold else FontWeight.Normal,
                                        textAlign = TextAlign.Center
                                    )
                                    if (row.background != "-" && row.level < 10) {
                                        Text(
                                            text = "(Clicking preview)",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 9.5.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.width(84.dp), contentAlignment = Alignment.Center) {
                                if (!row.guestSeatUnlocked) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF87171)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Locked",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF4ADE80)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = "Unlocked",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            text = row.guestSeatLabel.replace("✓ ", ""),
                                            color = Color(0xFF15803D),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        if (idx < advancedRoomLevelRows.lastIndex) {
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Co-owner is not available in family rooms (More Level Privileges to Come)",
            color = Color(0xFF64748B),
            fontSize = 11.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TableHeaderCell(text: String, width: Dp) {
    Box(modifier = Modifier.width(width), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = Color(0xFF64748B),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
    }
}

@Composable
private fun TableDataCell(text: String, width: Dp, bold: Boolean = false) {
    Box(modifier = Modifier.width(width), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = Color(0xFF1E293B),
            fontSize = 12.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}
