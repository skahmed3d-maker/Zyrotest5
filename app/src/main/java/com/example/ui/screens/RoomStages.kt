package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.ZyroCatalog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomDoc
import com.example.data.UserAccount
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate
import kotlin.random.Random

val LocalSeatEmojiMap = androidx.compose.runtime.compositionLocalOf<Map<String, LiveEmojiBurst>> { emptyMap() }
val LocalUserFrameMap = androidx.compose.runtime.compositionLocalOf<Map<String, String>> { emptyMap() }
val LocalUserSeatMap = androidx.compose.runtime.compositionLocalOf<Map<String, String>> { emptyMap() }
val LocalUserDpMap = androidx.compose.runtime.compositionLocalOf<Map<String, String>> { emptyMap() }

enum class FrameVisualStyle {
    NONE,
    GOLDEN_PALACE,
    FIRE_FLAME,
    ELECTRIC_BLUE,
    PURPLE_PHOENIX,
    GOLDEN_WINGS,
    ZYRO_OWNER_VIP,
    FIRE_RING,
    FIRE_DRAGON,
    ROYAL_SQUARE_GOLD,
    BLUE_CRYSTAL,
    FLORAL_BLOSSOM,
    PURPLE_NEON,
    GOLDEN_STARS,
    CROWN_CARD,
    RANK_TOP_1,
    RANK_TOP_2,
    RANK_TOP_3,
    NEON_LOTUS,
    EMERALD_EMPEROR,
    STARLIGHT_HALO,
    RUBY_PHOENIX,
    GALAXY_SWIRL,
    DIAMOND_TIARA
}

fun resolveFrameVisualStyle(
    frameId: String,
    crown: Boolean,
    isVip: Boolean,
    isAdminOrCoLeader: Boolean
): FrameVisualStyle = when {
    frameId == com.example.data.ZyroDomainRules.ZYRO_OWNER_FRAME_ID -> FrameVisualStyle.ZYRO_OWNER_VIP
    frameId == "frm_rank_top1" -> FrameVisualStyle.RANK_TOP_1
    frameId == "frm_rank_top2" -> FrameVisualStyle.RANK_TOP_2
    frameId == "frm_rank_top3" -> FrameVisualStyle.RANK_TOP_3
    frameId == "frm_fire_ring" -> FrameVisualStyle.FIRE_RING
    frameId == "frm_fire_dragon" -> FrameVisualStyle.FIRE_DRAGON
    frameId == "frm_royal_square_gold" -> FrameVisualStyle.ROYAL_SQUARE_GOLD
    frameId == "frm_blue_crystal" -> FrameVisualStyle.BLUE_CRYSTAL
    frameId == "frm_floral_blossom" -> FrameVisualStyle.FLORAL_BLOSSOM
    frameId == "frm_purple_neon" -> FrameVisualStyle.PURPLE_NEON
    frameId == "frm_golden_stars" -> FrameVisualStyle.GOLDEN_STARS
    frameId == "frm_crown_card" -> FrameVisualStyle.CROWN_CARD
    frameId == "frm_neon_lotus" -> FrameVisualStyle.NEON_LOTUS
    frameId == "frm_emerald_emperor" -> FrameVisualStyle.EMERALD_EMPEROR
    frameId == "frm_starlight_halo" -> FrameVisualStyle.STARLIGHT_HALO
    frameId == "frm_ruby_phoenix" || frameId == "frm_sunset_phoenix" -> FrameVisualStyle.RUBY_PHOENIX
    frameId == "frm_galaxy_swirl" || frameId == "frm_galaxy_orbit" -> FrameVisualStyle.GALAXY_SWIRL
    frameId == "frm_diamond_tiara" -> FrameVisualStyle.DIAMOND_TIARA
    frameId == "frm_emerald_lotus" -> FrameVisualStyle.EMERALD_EMPEROR
    frameId == "frm_ice_diamond" -> FrameVisualStyle.BLUE_CRYSTAL
    frameId == "frm_neon_comet" -> FrameVisualStyle.NEON_LOTUS
    frameId == "frm_royal_amethyst" -> FrameVisualStyle.PURPLE_NEON
    frameId == "frm_golden_palace" || frameId == "frm_aurora_crown" -> FrameVisualStyle.ROYAL_SQUARE_GOLD
    frameId == "frm_fire_flame" || frameId == "frm_ruby_imp" -> FrameVisualStyle.FIRE_RING
    frameId == "frm_tiger" -> FrameVisualStyle.FIRE_DRAGON
    frameId == "frm_rose_diamond" -> FrameVisualStyle.FLORAL_BLOSSOM
    frameId == "frm_electric_blue" || frameId == "frm_sapphire" || frameId == "frm_cyber_phoenix" -> FrameVisualStyle.BLUE_CRYSTAL
    frameId == "frm_purple_phoenix" || frameId == "frm_obsidian" -> FrameVisualStyle.PURPLE_NEON
    frameId == "frm_dragon" -> FrameVisualStyle.FIRE_DRAGON
    frameId == "frm_golden_wings" || frameId == "frm_emerald_crest" -> FrameVisualStyle.GOLDEN_STARS
    frameId == "frm_crown" -> FrameVisualStyle.CROWN_CARD
    else -> FrameVisualStyle.NONE
}

/**
 * Ornate animated glowing avatar frames inspired by WePlay VIP / Palace / Flame / Phoenix rings,
 * plus the ultra-exclusive permanent ZYRO Sovereign VIP Owner Frame PNG artwork.
 */
@Composable
fun SeatFrameOverlay(
    style: FrameVisualStyle,
    size: Dp,
    modifier: Modifier = Modifier
) {
    if (style == FrameVisualStyle.NONE) return
    if (style == FrameVisualStyle.ZYRO_OWNER_VIP) {
        val transition = rememberInfiniteTransition(label = "ownerFrameAnim")
        val sweepDeg by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(4200, easing = androidx.compose.animation.core.LinearEasing)),
            label = "sweepDeg"
        )
        val glowPulse by transition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
            label = "glowPulse"
        )
        val wingBreath by transition.animateFloat(
            initialValue = 0.99f,
            targetValue = 1.032f,
            animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
            label = "wingBreath"
        )
        // Inner hole in frame_zyro_owner_vip.png is ~46.4% of PNG width.
        // SeatNode scales the inner DP circle to size * 0.72f for ZYRO_OWNER_VIP, so
        // ownerOuter = size * 1.56f keeps the inner gold rim hugged right around the DP
        // while keeping the crown & wings compact (never covering tabs, Partner, or name)!
        val ownerOuter = size * 1.56f
        Box(
            modifier = modifier.requiredSize(ownerOuter),
            contentAlignment = Alignment.Center
        ) {
            // Soft pulsing golden & ruby royal aura behind the wings & crown
            Canvas(modifier = Modifier.requiredSize(ownerOuter)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFFD54F).copy(alpha = 0.44f * glowPulse),
                            Color(0xFFDC2626).copy(alpha = 0.22f * glowPulse),
                            Color.Transparent
                        ),
                        radius = this.size.minDimension * 0.50f
                    )
                )
            }
            // Original PNG frame (jewelled ruby crown, thick gold ring, wings, ZYRO ribbon)
            // with gentle wing breathing pulse — centered cleanly over the transparent hole
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.frame_zyro_owner_vip),
                contentDescription = "ZYRO Sovereign VIP Owner Frame",
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier
                    .requiredSize(ownerOuter)
                    .graphicsLayer {
                        scaleX = wingBreath
                        translationY = -size.toPx() * 0.015f
                    }
            )
            // Live sweeping golden glint arc + twinkling sparkles around the outer ring & crown
            Canvas(modifier = Modifier.requiredSize(ownerOuter)) {
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val ringR = size.toPx() * 0.56f
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.85f * glowPulse),
                            Color(0xFFFEF08A).copy(alpha = 0.90f * glowPulse),
                            Color.Transparent,
                            Color.Transparent
                        ),
                        center = androidx.compose.ui.geometry.Offset(cx, cy)
                    ),
                    startAngle = sweepDeg,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(cx - ringR, cy - ringR),
                    size = androidx.compose.ui.geometry.Size(ringR * 2f, ringR * 2f),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
                // 6 twinkling 4-point sparkles positioned strictly outside the compact frame rim
                val sparkleSpots = listOf(
                    Triple(cx, cy - size.toPx() * 0.68f, 0.90f),
                    Triple(cx - size.toPx() * 0.60f, cy - size.toPx() * 0.14f, 0.76f),
                    Triple(cx + size.toPx() * 0.60f, cy - size.toPx() * 0.14f, 0.76f),
                    Triple(cx - size.toPx() * 0.48f, cy + size.toPx() * 0.42f, 0.64f),
                    Triple(cx + size.toPx() * 0.48f, cy + size.toPx() * 0.42f, 0.64f),
                    Triple(cx, cy + size.toPx() * 0.66f, 0.72f)
                )
                sparkleSpots.forEachIndexed { i, (sx, sy, scale) ->
                    val tw = ((kotlin.math.sin((sweepDeg * 0.035f) + i * 1.3f) + 1f) * 0.5f).coerceIn(0.25f, 1f)
                    val sr = 4.2.dp.toPx() * scale * tw
                    val star = Path().apply {
                        moveTo(sx, sy - sr)
                        lineTo(sx + sr * 0.30f, sy - sr * 0.30f)
                        lineTo(sx + sr, sy)
                        lineTo(sx + sr * 0.30f, sy + sr * 0.30f)
                        lineTo(sx, sy + sr)
                        lineTo(sx - sr * 0.30f, sy + sr * 0.30f)
                        lineTo(sx - sr, sy)
                        lineTo(sx - sr * 0.30f, sy - sr * 0.30f)
                        close()
                    }
                    drawPath(star, color = if (i % 2 == 0) Color.White else Color(0xFFFEF08A).copy(alpha = tw))
                }
            }
        }
        return
    }
    PremiumFrameCanvas(
        style = style,
        avatarSize = size,
        modifier = modifier
    )
}

@Composable
fun SeatNode(
    label: String,
    emoji: String?,
    accent: Color,
    size: Dp = 54.dp,
    burst: String? = null,
    speaking: Boolean = false,
    showLabel: Boolean = true,
    crown: Boolean = false,
    locked: Boolean = false,
    muted: Boolean = false,
    customDpUri: String = "",
    isVip: Boolean = false,
    showFrame: Boolean = isVip || crown,
    frameId: String = "",
    roleBadge: String = "",
    isAdminOrCoLeader: Boolean = false,
    isGuestEmptyRing: Boolean = false,
    seatChairLabel: String = "",
    statusBadge: String = "",
    occupantUid: String = "",
    pkTeamColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val liveEmoji = LocalSeatEmojiMap.current[occupantUid]?.takeIf { occupantUid.isNotBlank() }
    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulseAlpha"
    )
    val burstScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse),
        label = "burstScale"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick != null) {
            Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clickable(onClick = onClick)
        } else {
            Modifier
        }
    ) {
        // Resolve frame upfront so we know whether to seat the Royal VIP Chair behind the DP
        val publicFrameId = LocalUserFrameMap.current[occupantUid].orEmpty().takeIf { occupantUid.isNotBlank() }.orEmpty()
        val effectiveFrameId = publicFrameId.ifBlank { frameId }
        val publicDpUri = LocalUserDpMap.current[occupantUid].orEmpty().takeIf { occupantUid.isNotBlank() }.orEmpty()
        val effectiveDpUri = publicDpUri.ifBlank { customDpUri }
        val decodedSeatBitmap = androidx.compose.runtime.remember(effectiveDpUri) {
            decodeDataUrlBitmapCached(effectiveDpUri)
        }
        val publicSeatId = LocalUserSeatMap.current[occupantUid].orEmpty().takeIf { occupantUid.isNotBlank() }.orEmpty()
        val resolvedFrame = resolveFrameVisualStyle(
            frameId = effectiveFrameId,
            crown = crown,
            isVip = isVip,
            isAdminOrCoLeader = isAdminOrCoLeader
        )
        val showRoyalChair = emoji != null && publicSeatId.isBlank() && (
            isVip ||
                crown ||
                resolvedFrame == FrameVisualStyle.ZYRO_OWNER_VIP ||
                resolvedFrame == FrameVisualStyle.RANK_TOP_1
            )
        val innerDpSize = if (emoji != null && resolvedFrame == FrameVisualStyle.ZYRO_OWNER_VIP) size * 0.72f else size
        var seatImgFailed by androidx.compose.runtime.remember(effectiveDpUri) { androidx.compose.runtime.mutableStateOf(false) }
        // Lock Box strictly to DP `size` so frames & VIP chair draw cleanly around the DP
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            // Back Layer (z=0): Equipped Seat Effect or Royal VIP Throne Chair behind and below DP
            if (emoji != null && publicSeatId.isNotBlank()) {
                SeatEffectAuraCanvas(
                    seatId = publicSeatId,
                    avatarSize = innerDpSize,
                    modifier = Modifier.offset(y = size * 0.12f)
                )
            } else if (showRoyalChair) {
                VipRoyalChairCanvas(
                    avatarSize = innerDpSize,
                    isOwnerVip = resolvedFrame == FrameVisualStyle.ZYRO_OWNER_VIP || crown,
                    modifier = Modifier.offset(y = size * 0.12f)
                )
            }
            if (emoji != null && speaking) {
                val waveOuter = innerDpSize + (10.dp + (6.dp * pulseAlpha))
                Box(
                    modifier = Modifier
                        .requiredSize(waveOuter)
                        .clip(CircleShape)
                        .border(1.4.dp, accent.copy(alpha = (1.1f - pulseAlpha).coerceIn(0.1f, 0.55f)), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .requiredSize(innerDpSize + 8.dp)
                        .clip(CircleShape)
                        .border(2.dp, accent.copy(alpha = pulseAlpha), CircleShape)
                )
            }
            Box(
                modifier = Modifier
                    .size(innerDpSize)
                    .clip(CircleShape)
                    .background(
                        when {
                            emoji != null -> Color(0xFF282040).copy(alpha = 0.86f)
                            isGuestEmptyRing -> Color(0xFF1A0E12).copy(alpha = 0.42f)
                            else -> Color.White.copy(alpha = 0.16f)
                        }
                    )
                    .border(
                        width = when {
                            pkTeamColor != null -> 2.5.dp
                            emoji != null -> 2.2.dp
                            isGuestEmptyRing -> 1.1.dp
                            else -> 1.3.dp
                        },
                        color = when {
                            pkTeamColor != null -> pkTeamColor
                            isGuestEmptyRing -> Color(0xFFE7C78D).copy(alpha = 0.72f)
                            else -> accent.copy(alpha = if (emoji != null) 0.98f else 0.78f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (decodedSeatBitmap != null && emoji != null) {
                    Image(
                        bitmap = decodedSeatBitmap,
                        contentDescription = label,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.size(innerDpSize).clip(CircleShape)
                    )
                } else if (effectiveDpUri.isNotBlank() && !effectiveDpUri.startsWith("data:", ignoreCase = true) && emoji != null && !seatImgFailed) {
                    coil.compose.AsyncImage(
                        model = android.net.Uri.parse(effectiveDpUri),
                        contentDescription = label,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        onError = { seatImgFailed = true },
                        modifier = Modifier.size(innerDpSize).clip(CircleShape)
                    )
                } else if (emoji == null && locked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked seat",
                        tint = Color(0xFFFFE082).copy(alpha = 0.88f),
                        modifier = Modifier.size((innerDpSize * 0.36f).coerceIn(14.dp, 24.dp))
                    )
                } else {
                    Text(
                        text = emoji ?: "+",
                        fontSize = when {
                            isGuestEmptyRing && emoji == null -> 18.sp
                            innerDpSize >= 60.dp -> 24.sp
                            innerDpSize >= 46.dp -> 19.sp
                            else -> 15.sp
                        },
                        fontWeight = if (emoji == null) FontWeight.Light else FontWeight.Normal,
                        color = if (emoji != null) Color.White else Color.White.copy(alpha = 0.88f)
                    )
                }
            }
            // Front Layer (z=2): Ornate frame strictly OUTSIDE the full uncut DP circle (never clips or shrinks DP!)
            if (emoji != null && (showFrame || resolvedFrame != FrameVisualStyle.NONE)) {
                SeatFrameOverlay(
                    style = if (resolvedFrame != FrameVisualStyle.NONE) resolvedFrame else FrameVisualStyle.GOLDEN_WINGS,
                    size = size
                )
            }
            // Top Layer (z=3): Original ZYRO Cute VIP Animated Live Emoji Overlay (strictly over sender's DP, unclipped!)
            if (liveEmoji != null) {
                SeatLiveEmojiOverlay(
                    burst = liveEmoji,
                    modifier = Modifier.requiredSize(92.dp)
                )
            } else if (burst != null) {
                val def = ZyroLiveEmojis.byEmojiChar(burst) ?: ZyroLiveEmojis.byId(burst)
                if (def != null) {
                    SeatLiveEmojiOverlay(
                        burst = LiveEmojiBurst(
                            eventId = "local_${def.id}_$burst",
                            senderUid = occupantUid,
                            seatIndex = -1,
                            emojiDef = def,
                            createdAtMs = 0L
                        ),
                        modifier = Modifier.requiredSize(92.dp)
                    )
                } else {
                    SeatLiveEmojiOverlay(
                        burst = ZyroLiveEmojis.makeRawBurst(
                            eventId = "local_raw_$burst",
                            rawEmoji = burst,
                            senderUid = occupantUid,
                            seatIndex = -1
                        ),
                        modifier = Modifier.requiredSize(92.dp)
                    )
                }
            }
            if (roleBadge.isNotBlank() && emoji != null) {
                Surface(
                    color = if (roleBadge.equals("Co-Leader", ignoreCase = true)) Color(0xFF9333EA) else Color(0xFF22C55E),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 10.dp)
                ) {
                    Text(
                        text = roleBadge,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            if (crown && resolvedFrame != FrameVisualStyle.GOLDEN_PALACE && resolvedFrame != FrameVisualStyle.PURPLE_PHOENIX) {
                Text(
                    text = "👑",
                    fontSize = 15.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-4).dp, y = (-6).dp)
                )
            }
            if (statusBadge.isNotBlank()) {
                Surface(
                    color = Color(0xFFE11D48),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-6).dp)
                ) {
                    Text(
                        text = statusBadge,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            // PK team pill badge under seat when PK is active
            if (pkTeamColor != null) {
                Surface(
                    color = pkTeamColor,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 7.dp)
                ) {
                    Text(
                        text = "⚡ PK",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            } else if (emoji != null && seatChairLabel.isNotBlank()) {
                Surface(
                    color = if (crown) Color(0xFFFF9800) else Color(0xFF0EA5E9),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 7.dp)
                ) {
                    Text(
                        text = seatChairLabel,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            if (muted) {
                Surface(
                    color = Color(0xFFE11D48),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 3.dp, y = 2.dp)
                ) {
                    Text("🔇", fontSize = 10.sp, modifier = Modifier.padding(2.dp))
                }
            } else if (locked && emoji != null) {
                Surface(
                    color = Color(0xFF1A1F36).copy(alpha = 0.85f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-3).dp)
                ) {
                    Text("🔒", fontSize = 10.sp, modifier = Modifier.padding(2.dp))
                }
            }
        }
        if (showLabel && label.isNotBlank()) {
            val labelGap = when {
                resolvedFrame == FrameVisualStyle.ZYRO_OWNER_VIP && emoji != null -> 18.dp
                pkTeamColor != null || (emoji != null && seatChairLabel.isNotBlank()) -> 10.dp
                else -> 4.dp
            }
            Spacer(modifier = Modifier.height(labelGap))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (isVip && emoji != null) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = "VIP",
                        tint = ChampagneGold,
                        modifier = Modifier.size(11.dp)
                    )
                }
                val isShiningName = emoji != null && (isVip || crown || resolvedFrame == FrameVisualStyle.ZYRO_OWNER_VIP)
                if (isShiningName) {
                    val shimmerShift by infiniteTransition.animateFloat(
                        initialValue = -60f,
                        targetValue = 220f,
                        animationSpec = infiniteRepeatable(tween(2200, easing = androidx.compose.animation.core.LinearEasing), RepeatMode.Restart),
                        label = "nameShimmer"
                    )
                    val shineBrush = Brush.linearGradient(
                        colors = if (isVip) listOf(Color(0xFFFF5C8A), Color(0xFFFFF3C4), Color(0xFFFFD54F), Color(0xFFFF5C8A))
                        else listOf(Color(0xFFFFD54F), Color.White, Color(0xFFFFA726), Color(0xFFFFD54F)),
                        start = androidx.compose.ui.geometry.Offset(shimmerShift - 60f, 0f),
                        end = androidx.compose.ui.geometry.Offset(shimmerShift + 60f, 0f)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            brush = shineBrush,
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.85f),
                                offset = androidx.compose.ui.geometry.Offset(0f, 1.5f),
                                blurRadius = 4f
                            )
                        ),
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isVip -> Color(0xFFFF5C8A)
                            emoji != null -> Color(0xFFFFE066)
                            else -> Color.White.copy(alpha = 0.92f)
                        },
                        fontWeight = if (emoji != null || isVip) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Lightweight animated bokeh/stardust overlay for Lv.6/7/8 Live Room Wallpapers.
 */
@Composable
fun LiveRoomParticlesOverlay(
    tint: Color = Color(0xFFFFF3C4),
    emberMode: Boolean = false,
    accentSecondary: Color = Color(0xFF7DD3FC),
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "liveRoomParticles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (emberMode) 7000 else 10000, easing = androidx.compose.animation.core.LinearEasing), RepeatMode.Restart),
        label = "particlePhase"
    )
    val beamPhase by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6500, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse),
        label = "beamPhase"
    )
    val seeds = remember(emberMode) {
        List(if (emberMode) 34 else 28) { i ->
            Triple(
                ((i * 53 + 17) % 100) / 100f,
                ((i * 37 + 11) % 100) / 100f,
                if (emberMode) 1.8f + (i % 4) * 1.4f else 2.2f + (i % 5) * 1.7f
            )
        }
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val twoPi = 6.28318f

        // 1. Sweeping diagonal volumetric aurora / palace light rays
        val rayShift = beamPhase * w * 0.28f
        drawLine(
            brush = Brush.verticalGradient(
                listOf(tint.copy(alpha = if (emberMode) 0.14f else 0.18f), Color.Transparent)
            ),
            start = androidx.compose.ui.geometry.Offset(w * 0.18f + rayShift, 0f),
            end = androidx.compose.ui.geometry.Offset(w * 0.62f - rayShift, h * 0.78f),
            strokeWidth = w * 0.26f,
            cap = StrokeCap.Round
        )
        drawLine(
            brush = Brush.verticalGradient(
                listOf(accentSecondary.copy(alpha = 0.14f), Color.Transparent)
            ),
            start = androidx.compose.ui.geometry.Offset(w * 0.85f - rayShift, 0f),
            end = androidx.compose.ui.geometry.Offset(w * 0.38f + rayShift, h * 0.72f),
            strokeWidth = w * 0.22f,
            cap = StrokeCap.Round
        )

        // 2. Soft breathing atmospheric halo behind the room stage
        val pulseR = size.minDimension * (0.48f + 0.08f * kotlin.math.abs(beamPhase))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(tint.copy(alpha = 0.12f), Color.Transparent),
                center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.32f),
                radius = pulseR
            ),
            radius = pulseR,
            center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.32f)
        )

        // 3. Multi-depth rising bokeh / embers / twinkling stardust
        seeds.forEachIndexed { idx, (bx, by, radiusDp) ->
            val speed = (0.65f + (idx % 4) * 0.22f)
            val driftY = (by - phase * speed + 2f) % 1f
            val driftX = (bx + kotlin.math.sin((phase * twoPi) + idx) * if (emberMode) 0.06f else 0.045f).coerceIn(0f, 1f)
            val alpha = 0.22f + 0.52f * kotlin.math.abs(kotlin.math.sin((phase * twoPi) + idx * 0.73f))
            val center = androidx.compose.ui.geometry.Offset(driftX * w, driftY * h)
            val rPx = radiusDp.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    listOf((if (idx % 3 == 0) accentSecondary else tint).copy(alpha = alpha * 0.48f), Color.Transparent),
                    center = center,
                    radius = rPx * 3.2f
                ),
                radius = rPx * 3.2f,
                center = center
            )
            drawCircle(
                color = (if (emberMode && idx % 3 == 0) Color(0xFFFFE082) else if (idx % 4 == 0) Color.White else tint).copy(alpha = alpha),
                radius = rPx * 0.85f,
                center = center
            )
        }
    }
}

/**
 * Live Red vs Blue PK Battle progress bar + countdown timer under Room header.
 */
@Composable
fun PkBattleBar(
    room: RoomDoc,
    currentUserId: String = "",
    isModerator: Boolean,
    onStartPkTimer: () -> Unit = {},
    onCastPkVote: (String) -> Unit = {},
    onEndPk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLive = room.pkStatus == "LIVE" || (room.pkStatus.isBlank() && room.pkEndMs > System.currentTimeMillis())
    var showCloseConfirm by remember { mutableStateOf(false) }
    var autoEnded by remember(room.pkEndMs, isLive) { mutableStateOf(false) }
    var remainingMs by androidx.compose.runtime.remember(room.pkEndMs, isLive) {
        androidx.compose.runtime.mutableLongStateOf(
            if (isLive) (room.pkEndMs - System.currentTimeMillis()).coerceAtLeast(0L)
            else room.pkDurationMinutes.coerceAtLeast(1) * 60_000L
        )
    }
    androidx.compose.runtime.LaunchedEffect(room.pkEndMs, room.pkActive, isLive) {
        while (room.pkActive && isLive) {
            val left = (room.pkEndMs - System.currentTimeMillis()).coerceAtLeast(0L)
            remainingMs = left
            if (left == 0L) {
                if (isModerator && !autoEnded) {
                    autoEnded = true
                    onEndPk()
                }
                break
            }
            kotlinx.coroutines.delay(1000L)
        }
    }
    val total = (room.pkRedScore + room.pkBlueScore).coerceAtLeast(1L).toFloat()
    val redFrac = if (room.pkRedScore == 0L && room.pkBlueScore == 0L) 0.5f else (room.pkRedScore / total).coerceIn(0.12f, 0.88f)
    val mins = remainingMs / 60_000L
    val secs = (remainingMs % 60_000L) / 1000L
    val timeStr = String.format("%02d:%02d", mins, secs)
    val myVoteTeam = remember(room.pkVoteEntries, currentUserId) {
        room.pkVoteEntries.firstOrNull { it.startsWith("$currentUserId:") }?.substringAfter(":")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Split Red vs Blue glowing battle bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
                    .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
            ) {
                Box(
                    modifier = Modifier
                        .weight(redFrac)
                        .height(26.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF3366), Color(0xFFFF6B9D))))
                        .padding(start = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        "${room.pkRedScore}",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f - redFrac)
                        .height(26.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))))
                        .padding(end = 10.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        "${room.pkBlueScore}",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }

            // Center control: "Start" pill when READY, live countdown when LIVE
            Surface(
                color = if (isLive) Color(0xEE14182D) else Color.White,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, if (isLive) ChampagneGold else ElectricCyan),
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable(enabled = !isLive && isModerator) { onStartPkTimer() }
                    .testTag(if (isLive) "pk_timer_pill" else "pk_start_button")
            ) {
                Text(
                    text = if (isLive) "⚡ $timeStr" else "Start",
                    color = if (isLive) ChampagneGold else Color(0xFF0F172A),
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLive && room.pkRule == "VOTES") {
                Surface(
                    color = if (myVoteTeam == "RED") Color(0xFFE11D48) else Color(0x99E11D48),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .clickable { onCastPkVote("RED") }
                        .testTag("pk_vote_red_btn")
                ) {
                    Text(
                        if (myVoteTeam == "RED") "✓ Voted Red" else "+ Vote Red",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
            if (isModerator) {
                Surface(
                    color = Color(0xCC1E1442),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .clickable { showCloseConfirm = true }
                        .testTag("pk_close_widget_button")
                ) {
                    Text(
                        "⏻",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            } else if (!isLive) {
                Text(
                    if (room.pkMode == "1V1") "Seat #5 (Red) & #8 (Blue) to Start" else "Squad PK (8 seats) · Tap Start anytime",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (isLive && room.pkRule == "VOTES") {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = if (myVoteTeam == "BLUE") Color(0xFF0284C7) else Color(0x990284C7),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .clickable { onCastPkVote("BLUE") }
                        .testTag("pk_vote_blue_btn")
                ) {
                    Text(
                        if (myVoteTeam == "BLUE") "✓ Voted Blue" else "+ Vote Blue",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }

    if (showCloseConfirm) {
        AlertDialog(
            onDismissRequest = { showCloseConfirm = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Are you sure to close the PK widget?",
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCloseConfirm = false
                        onEndPk()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4D8), contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("pk_confirm_close_button")
                ) {
                    Text("Confirm", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCloseConfirm = false },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Text("Cancel", color = Color(0xFF475569), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PulseConnector(
    color: Color = Color.White.copy(alpha = 0.88f),
    width: Dp = 26.dp,
    animated: Boolean = false,
    ribbonLabel: String = ""
) {
    if (ribbonLabel.isNotBlank()) {
        val transition = rememberInfiniteTransition(label = "ribbonGlow")
        val pulse by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
            label = "ribbonPulse"
        )
        val isCp = ribbonLabel.equals("CP", ignoreCase = true)
        Box(
            modifier = Modifier.width(maxOf(width, 38.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            if (isCp) listOf(Color(0xFFFF4D8D).copy(0.25f), Color(0xFFFFD54F), Color(0xFFFF4D8D).copy(0.25f))
                            else listOf(Color(0xFF38BDF8).copy(0.25f), Color(0xFFFFD54F), Color(0xFF38BDF8).copy(0.25f))
                        )
                    )
            )
            Surface(
                color = if (isCp) Color(0xFFE11D48) else Color(0xFF7C3AED),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, ChampagneGold),
                modifier = Modifier.graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
            ) {
                Text(
                    text = if (isCp) "💖 CP" else "🎀 $ribbonLabel",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        return
    }

    val phase = if (animated) {
        val transition = rememberInfiniteTransition(label = "voiceWaveLink")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 6.28318f,
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Restart),
            label = "wavePhase"
        )
        p
    } else 0f

    Canvas(
        modifier = Modifier
            .width(width)
            .height(22.dp)
    ) {
        val w = size.width
        val h = size.height
        val mid = h / 2f
        val path = if (animated) {
            Path().apply {
                moveTo(0f, mid)
                val steps = 16
                for (i in 1..steps) {
                    val t = i.toFloat() / steps.toFloat()
                    val env = kotlin.math.sin(t * kotlin.math.PI).toFloat()
                    val y = mid + kotlin.math.sin((t * 10f) - phase) * (h * 0.36f * env)
                    lineTo(w * t, y)
                }
            }
        } else {
            Path().apply {
                moveTo(0f, mid)
                lineTo(w * 0.24f, mid)
                lineTo(w * 0.36f, mid - h * 0.34f)
                lineTo(w * 0.50f, mid + h * 0.40f)
                lineTo(w * 0.64f, mid - h * 0.24f)
                lineTo(w * 0.75f, mid)
                lineTo(w, mid)
            }
        }
        drawPath(
            path = path,
            color = color.copy(alpha = if (animated) 0.42f else 0.30f),
            style = Stroke(width = if (animated) 5.dp.toPx() else 4.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.94f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

internal fun resolveSeatPairRibbonLabel(
    account: UserAccount,
    leftUid: String,
    leftName: String,
    rightUid: String,
    rightName: String
): String {
    if (leftUid.isBlank() || rightUid.isBlank()) return ""
    // 1. Check active CP partner link with viewer
    if (account.cpPartnerZyroId.isNotBlank() && account.cpPartnerName.isNotBlank()) {
        val partnerMatches = (leftUid == account.userId && rightName.equals(account.cpPartnerName, true)) ||
            (rightUid == account.userId && leftName.equals(account.cpPartnerName, true))
        if (partnerMatches) return "CP"
    }
    // 2. Check accepted Ribbon links stored in backpackEntries (`rib_<partnerUid>=<label>`)
    for (entry in account.backpackEntries) {
        if (!entry.startsWith("rib_")) continue
        val body = entry.removePrefix("rib_")
        val eq = body.indexOf('=')
        if (eq <= 0) continue
        val linkedUid = body.substring(0, eq)
        val label = body.substring(eq + 1).ifBlank { "BFF" }.take(8)
        val pairMatches = (leftUid == account.userId && rightUid == linkedUid) ||
            (rightUid == account.userId && leftUid == linkedUid)
        if (pairMatches) return label
    }
    return ""
}

@Composable
private fun SeatPair(
    leftLabel: String,
    leftEmoji: String?,
    rightLabel: String,
    rightEmoji: String?,
    seatSize: Dp,
    accent: Color,
    connectorWidth: Dp = 20.dp,
    leftSpeaking: Boolean = false,
    leftCrown: Boolean = false,
    leftLocked: Boolean = false,
    leftMuted: Boolean = false,
    rightLocked: Boolean = false,
    rightMuted: Boolean = false,
    leftCustomDpUri: String = "",
    rightCustomDpUri: String = "",
    leftIsVip: Boolean = false,
    rightIsVip: Boolean = false,
    leftUid: String = "",
    rightUid: String = "",
    leftFrameId: String = "",
    rightFrameId: String = "",
    leftRoleBadge: String = "",
    rightRoleBadge: String = "",
    leftIsAdminOrCoLeader: Boolean = false,
    rightIsAdminOrCoLeader: Boolean = false,
    leftStatusBadge: String = "",
    leftPkColor: Color? = null,
    rightPkColor: Color? = null,
    ribbonLabel: String = "",
    onLeftClick: (() -> Unit)? = null,
    onRightClick: (() -> Unit)? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SeatNode(
            label = leftLabel,
            emoji = leftEmoji,
            accent = if (leftIsVip) Color(0xFFE11D48) else accent,
            size = seatSize,
            speaking = leftSpeaking,
            showLabel = leftLabel.isNotBlank(),
            crown = leftCrown,
            locked = leftLocked,
            muted = leftMuted,
            customDpUri = leftCustomDpUri,
            isVip = leftIsVip,
            frameId = leftFrameId,
            roleBadge = leftRoleBadge,
            isAdminOrCoLeader = leftIsAdminOrCoLeader,
            statusBadge = leftStatusBadge,
            occupantUid = leftUid,
            pkTeamColor = leftPkColor,
            onClick = onLeftClick
        )
        Box(
            modifier = Modifier.padding(bottom = if (leftLabel.isNotBlank() || rightLabel.isNotBlank()) 14.dp else 0.dp)
        ) {
            PulseConnector(
                color = accent.copy(alpha = 0.78f),
                width = connectorWidth,
                ribbonLabel = ribbonLabel
            )
        }
        SeatNode(
            label = rightLabel,
            emoji = rightEmoji,
            accent = if (rightIsVip) Color(0xFFE11D48) else accent,
            size = seatSize,
            showLabel = rightLabel.isNotBlank(),
            locked = rightLocked,
            muted = rightMuted,
            customDpUri = rightCustomDpUri,
            isVip = rightIsVip,
            frameId = rightFrameId,
            roleBadge = rightRoleBadge,
            isAdminOrCoLeader = rightIsAdminOrCoLeader,
            occupantUid = rightUid,
            pkTeamColor = rightPkColor,
            onClick = onRightClick
        )
    }
}

/**
 * 1. Normal / Music Room — exact 2-top + 2x2 paired grid:
 *    [Owner] —pulse— [Partner]           [Music]
 *    [1]—pulse—[2]       [3]—pulse—[4]
 *    [5]—pulse—[6]       [7]—pulse—[8]
 */
@Composable
fun StandardAdvancedRoomStage(
    account: UserAccount,
    room: RoomDoc,
    emojiBurst: String?,
    micOn: Boolean,
    onToggleMusic: (Boolean, String) -> Unit,
    onTapOwnerSeat: () -> Unit = {},
    onTapSeat: (Int) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val selfActiveFrameId = remember(account.userId, account.equippedFrameId, account.backpackEntries, account.ownedItemIds) {
        val fid = account.equippedFrameId
        if (fid.isBlank()) ""
        else if (com.example.data.ZyroDomainRules.isPermanentOwnerFrame(fid)) fid
        else {
            val serverExps = com.example.data.ZyroDomainRules.parseFrameExpiries(account.backpackEntries)
            val exp = serverExps[fid] ?: com.example.data.ZyroMediaPrefs.getShopItemExpiry(context, account.userId, fid)
            val active = exp > System.currentTimeMillis() && exp != Long.MAX_VALUE
            if (active) fid else ""
        }
    }
    val occupants = remember(room.seatOccupantEntries) {
        com.example.data.ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)
    }
    val isSelfOwner = room.ownerUid == account.userId
    val ownerDisplayName = if (isSelfOwner) account.displayName.take(12).ifBlank { "Owner" } else room.ownerName.take(12).ifBlank { "Owner" }
    val ownerDp = if (isSelfOwner) account.customDpUri else room.ownerDpUri
    val ownerEmoji = if (isSelfOwner) account.avatarEmoji else "👑"
    val ownerVip = isSelfOwner && com.example.data.ZyroCatalog.isUserVipActive(account)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top row: Owner + Ribbon/pulse + Partner, with docked Music pill on right
        Box(modifier = Modifier.fillMaxWidth()) {
            val partnerOcc = occupants[9]
            val topPairRibbon = remember(account.cpPartnerZyroId, account.cpPartnerName, account.backpackEntries, room.ownerUid, partnerOcc?.uid, partnerOcc?.name) {
                resolveSeatPairRibbonLabel(
                    account = account,
                    leftUid = room.ownerUid,
                    leftName = room.ownerName,
                    rightUid = partnerOcc?.uid.orEmpty(),
                    rightName = partnerOcc?.name.orEmpty()
                )
            }
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeatNode(
                    label = ownerDisplayName,
                    emoji = ownerEmoji,
                    accent = if (!ZyroCatalog.isOwnerCurrentlyPresent(room) && !isSelfOwner) Color(0xFF94A3B8) else if (ownerVip) Color(0xFFE11D48) else Color(0xFFFFD54F),
                    size = 70.dp,
                    speaking = ZyroCatalog.isOwnerCurrentlyPresent(room) || isSelfOwner,
                    crown = true,
                    customDpUri = ownerDp,
                    isVip = ownerVip,
                    showFrame = true,
                    frameId = if (isSelfOwner && selfActiveFrameId.isNotBlank()) selfActiveFrameId else "frm_royal_square_gold",
                    seatChairLabel = if (!ZyroCatalog.isOwnerCurrentlyPresent(room) && !isSelfOwner) "Leave" else if (ownerVip) "VIP Owner" else "Owner",
                    statusBadge = if (!ZyroCatalog.isOwnerCurrentlyPresent(room) && !isSelfOwner) "LEAVE" else "",
                    occupantUid = room.ownerUid,
                    onClick = onTapOwnerSeat
                )
                if (room.partnerSeatEnabled) {
                    Box(modifier = Modifier.padding(bottom = 18.dp, start = 8.dp, end = 8.dp)) {
                        PulseConnector(
                            color = Color(0xFFFFD54F).copy(alpha = 0.90f),
                            width = 46.dp,
                            animated = true,
                            ribbonLabel = topPairRibbon
                        )
                    }
                    val partnerIsCoLeader = partnerOcc?.uid?.let { it in room.roomCoLeaderUids } == true
                    val partnerIsAdmin = partnerOcc?.uid?.let { it in room.roomAdminUids } == true
                    val partnerFrame = when {
                        partnerOcc?.uid == account.userId && selfActiveFrameId.isNotBlank() -> selfActiveFrameId
                        partnerIsCoLeader || partnerIsAdmin -> "frm_purple_neon"
                        partnerOcc?.isVip == true -> "frm_golden_stars"
                        else -> ""
                    }
                    SeatNode(
                        label = partnerOcc?.name ?: "Partner",
                        emoji = partnerOcc?.avatarEmoji,
                        accent = if (partnerOcc?.isVip == true) Color(0xFFE11D48) else Color(0xFFFFD54F),
                        size = 66.dp,
                        speaking = micOn && partnerOcc?.uid == account.userId,
                        locked = 9L in room.lockedSeatIndices,
                        muted = 9L in room.mutedSeatIndices,
                        customDpUri = partnerOcc?.customDpUri.orEmpty(),
                        isVip = partnerOcc?.isVip == true,
                        frameId = partnerFrame,
                        roleBadge = when {
                            partnerIsCoLeader -> "Co-Leader"
                            partnerIsAdmin -> "Admin"
                            else -> ""
                        },
                        isAdminOrCoLeader = partnerIsCoLeader || partnerIsAdmin,
                        seatChairLabel = if (partnerOcc?.isVip == true) "Partner" else "",
                        occupantUid = partnerOcc?.uid.orEmpty(),
                        onClick = { onTapSeat(9) }
                    )
                }
            }
            // Music button on right edge (like WePlay "No Songs") with 48.dp touch target
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .clickable { onToggleMusic(!room.musicPlaying, room.musicTitle) },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = Color(0xFF1A1F36).copy(alpha = 0.50f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (room.musicPlaying) EmeraldPulse else Color.White.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.MusicNote,
                            contentDescription = "Room music",
                            tint = if (room.musicPlaying) EmeraldPulse else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            if (room.musicPlaying) "ON" else "Songs",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Seat rows with live PK Team Panels & Glowing PK badges (1V1 / Multiplayer PK / Fun Clash)
        val pkRedColor = Color(0xFFFF3366)
        val pkBlueColor = Color(0xFF0EA5E9)
        fun pkColorForSeat(idx: Int): Color? {
            if (!room.pkActive) return null
            return if (room.pkMode == "1V1") {
                when (idx) {
                    5 -> pkRedColor
                    8 -> pkBlueColor
                    else -> null
                }
            } else {
                when (idx) {
                    1, 2, 5, 6 -> pkRedColor
                    3, 4, 7, 8 -> pkBlueColor
                    else -> null
                }
            }
        }

        @Composable
        fun pairFor(a: Int, b: Int) {
            val oa = occupants[a]
            val ob = occupants[b]
            val aCoLeader = oa?.uid?.let { it in room.roomCoLeaderUids } == true
            val bCoLeader = ob?.uid?.let { it in room.roomCoLeaderUids } == true
            val aAdmin = oa?.uid?.let { it in room.roomAdminUids } == true
            val bAdmin = ob?.uid?.let { it in room.roomAdminUids } == true
            val aFrame = when {
                oa?.uid == account.userId && selfActiveFrameId.isNotBlank() -> selfActiveFrameId
                aCoLeader || aAdmin -> "frm_purple_phoenix"
                oa?.isVip == true -> if (a % 2 == 0) "frm_electric_blue" else "frm_fire_flame"
                else -> ""
            }
            val bFrame = when {
                ob?.uid == account.userId && selfActiveFrameId.isNotBlank() -> selfActiveFrameId
                bCoLeader || bAdmin -> "frm_purple_phoenix"
                ob?.isVip == true -> if (b % 2 == 0) "frm_electric_blue" else "frm_fire_flame"
                else -> ""
            }
            val pairRibbon = remember(account.cpPartnerZyroId, account.cpPartnerName, account.backpackEntries, oa?.uid, oa?.name, ob?.uid, ob?.name) {
                resolveSeatPairRibbonLabel(
                    account = account,
                    leftUid = oa?.uid.orEmpty(),
                    leftName = oa?.name.orEmpty(),
                    rightUid = ob?.uid.orEmpty(),
                    rightName = ob?.name.orEmpty()
                )
            }
            SeatPair(
                leftLabel = oa?.name ?: "$a",
                leftEmoji = oa?.avatarEmoji,
                rightLabel = ob?.name ?: "$b",
                rightEmoji = ob?.avatarEmoji,
                seatSize = 52.dp,
                accent = ChampagneGold,
                connectorWidth = 18.dp,
                leftLocked = a.toLong() in room.lockedSeatIndices,
                leftMuted = a.toLong() in room.mutedSeatIndices,
                rightLocked = b.toLong() in room.lockedSeatIndices,
                rightMuted = b.toLong() in room.mutedSeatIndices,
                leftCustomDpUri = oa?.customDpUri.orEmpty(),
                rightCustomDpUri = ob?.customDpUri.orEmpty(),
                leftIsVip = oa?.isVip == true,
                rightIsVip = ob?.isVip == true,
                leftUid = oa?.uid.orEmpty(),
                rightUid = ob?.uid.orEmpty(),
                leftFrameId = aFrame,
                rightFrameId = bFrame,
                leftRoleBadge = when {
                    aCoLeader -> "Co-Leader"
                    aAdmin -> "Admin"
                    else -> ""
                },
                rightRoleBadge = when {
                    bCoLeader -> "Co-Leader"
                    bAdmin -> "Admin"
                    else -> ""
                },
                leftIsAdminOrCoLeader = aCoLeader || aAdmin,
                rightIsAdminOrCoLeader = bCoLeader || bAdmin,
                leftPkColor = pkColorForSeat(a),
                rightPkColor = pkColorForSeat(b),
                ribbonLabel = pairRibbon,
                onLeftClick = { onTapSeat(a) },
                onRightClick = { onTapSeat(b) }
            )
        }

        if (room.pkActive && room.pkMode != "1V1") {
            // Multiplayer PK & Fun Clash: Red Team Left Panel vs Blue Team Right Panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = pkRedColor.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, pkRedColor.copy(alpha = 0.65f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pairFor(1, 2)
                        pairFor(5, 6)
                        Surface(
                            color = pkRedColor.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                "${room.pkRedLabel} · ${room.pkRedScore}",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Surface(
                    color = pkBlueColor.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, pkBlueColor.copy(alpha = 0.65f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pairFor(3, 4)
                        pairFor(7, 8)
                        Surface(
                            color = pkBlueColor.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                "${room.pkBlueLabel} · ${room.pkBlueScore}",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        } else {
            // Normal / 1V1 PK Layout — crisp 2 rows of 4 balanced seats (Seats 1-4 and 5-8)
            @Composable
            fun singleSeatCell(seatIdx: Int) {
                val occ = occupants[seatIdx]
                val isCoLeader = occ?.uid?.let { it in room.roomCoLeaderUids } == true
                val isAdmin = occ?.uid?.let { it in room.roomAdminUids } == true
                val frame = when {
                    occ?.uid == account.userId && selfActiveFrameId.isNotBlank() -> selfActiveFrameId
                    isCoLeader || isAdmin -> "frm_purple_neon"
                    occ?.isVip == true -> when (seatIdx % 4) {
                        1 -> "frm_fire_ring"
                        2 -> "frm_blue_crystal"
                        3 -> "frm_floral_blossom"
                        else -> "frm_golden_stars"
                    }
                    else -> ""
                }
                Box(modifier = Modifier.padding(horizontal = 2.dp), contentAlignment = Alignment.Center) {
                    SeatNode(
                        label = occ?.name ?: "$seatIdx",
                        emoji = occ?.avatarEmoji,
                        accent = if (occ?.isVip == true) Color(0xFFE11D48) else ChampagneGold,
                        size = 54.dp,
                        speaking = micOn && occ?.uid == account.userId,
                        locked = seatIdx.toLong() in room.lockedSeatIndices,
                        muted = seatIdx.toLong() in room.mutedSeatIndices,
                        customDpUri = occ?.customDpUri.orEmpty(),
                        isVip = occ?.isVip == true,
                        frameId = frame,
                        roleBadge = when {
                            isCoLeader -> "Co-Leader"
                            isAdmin -> "Admin"
                            else -> ""
                        },
                        isAdminOrCoLeader = isCoLeader || isAdmin,
                        occupantUid = occ?.uid.orEmpty(),
                        pkTeamColor = pkColorForSeat(seatIdx),
                        onClick = { onTapSeat(seatIdx) }
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (seatIdx in 1..4) singleSeatCell(seatIdx)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (seatIdx in 5..8) singleSeatCell(seatIdx)
            }
        }

        // Extra small guest seats unlocked by Room Level below seats 5-6 / 7-8 (NO Family Room layout):
        // Lv.6 -> +2 small guest seats (10, 11)
        // Lv.7 -> +2 more (12, 13 -> 4 total)
        // Lv.8+ -> +2 more (14, 15 -> 6 total)
        val extraGuestSeatsCount = if (room.permanent && room.guestSeatsEnabled) {
            ZyroCatalog.extraGuestSeatsForLevel(room.level.toInt())
        } else {
            0
        }
        if (extraGuestSeatsCount > 0) {
            val guestPairs = (10 until (10 + extraGuestSeatsCount)).chunked(2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, start = 4.dp, end = 4.dp)
                    .testTag("room_extra_guest_seats_row"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    guestPairs.forEach { pair ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            pair.forEachIndexed { idxInPair, seatIdx ->
                                val occ = occupants[seatIdx]
                                val gCoLeader = occ?.uid?.let { it in room.roomCoLeaderUids } == true
                                val gAdmin = occ?.uid?.let { it in room.roomAdminUids } == true
                                val gFrame = when {
                                    occ?.uid == account.userId && selfActiveFrameId.isNotBlank() -> selfActiveFrameId
                                    gCoLeader || gAdmin -> "frm_purple_phoenix"
                                    occ?.isVip == true -> "frm_golden_wings"
                                    else -> ""
                                }
                                SeatNode(
                                    label = occ?.name?.take(6).orEmpty(),
                                    emoji = occ?.avatarEmoji,
                                    accent = if (occ?.isVip == true) Color(0xFFE11D48) else Color(0xFFE7C78D),
                                    size = 38.dp,
                                    showLabel = occ != null,
                                    locked = seatIdx.toLong() in room.lockedSeatIndices,
                                    muted = seatIdx.toLong() in room.mutedSeatIndices,
                                    customDpUri = occ?.customDpUri.orEmpty(),
                                    isVip = occ?.isVip == true,
                                    frameId = gFrame,
                                    isAdminOrCoLeader = gCoLeader || gAdmin,
                                    isGuestEmptyRing = occ == null,
                                    occupantUid = occ?.uid.orEmpty(),
                                    onClick = { onTapSeat(seatIdx) }
                                )
                                if (idxInPair == 0 && pair.size > 1) {
                                    PulseConnector(color = Color.White.copy(alpha = 0.78f), width = 16.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2. Video Room — YouTube shared screen card + 12 seats in 2 rows of 6 (3 pairs per row with heartbeat links)
 */
@Composable
fun VideoRoomStage(
    account: UserAccount,
    room: RoomDoc,
    onToast: (String) -> Unit,
    onTapOwnerSeat: () -> Unit = {},
    onTapSeat: (Int) -> Unit = {},
    canControlVideo: Boolean = false,
    onAddVideo: (title: String, url: String) -> Unit = { _, _ -> },
    onUpdateVideoPlayback: (
        queue: List<com.example.data.RoomVideoEntry>?,
        currentIndex: Int?,
        playing: Boolean?,
        positionMs: Long?
    ) -> Unit = { _, _, _, _ -> }
) {
    val occupants = remember(room.seatOccupantEntries) {
        com.example.data.ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        VideoRoomPlayerPanel(
            room = room,
            canControlVideo = canControlVideo,
            onAddVideo = onAddVideo,
            onUpdatePlayback = onUpdateVideoPlayback,
            onToast = onToast
        )

        // Row 1: 6 seats in 3 pairs (Owner + 2, 3 + 4, 5 + 6)
        @Composable
        fun vPair(a: Int, b: Int) {
            val oa = occupants[a]
            val ob = occupants[b]
            SeatPair(
                leftLabel = oa?.name?.take(6) ?: "",
                leftEmoji = oa?.avatarEmoji,
                rightLabel = ob?.name?.take(6) ?: "",
                rightEmoji = ob?.avatarEmoji,
                seatSize = 42.dp,
                accent = ChampagneGold,
                connectorWidth = 12.dp,
                leftLocked = a.toLong() in room.lockedSeatIndices,
                leftMuted = a.toLong() in room.mutedSeatIndices,
                rightLocked = b.toLong() in room.lockedSeatIndices,
                rightMuted = b.toLong() in room.mutedSeatIndices,
                leftCustomDpUri = oa?.customDpUri.orEmpty(),
                rightCustomDpUri = ob?.customDpUri.orEmpty(),
                leftIsVip = oa?.isVip == true,
                rightIsVip = ob?.isVip == true,
                leftUid = oa?.uid.orEmpty(),
                rightUid = ob?.uid.orEmpty(),
                onLeftClick = { onTapSeat(a) },
                onRightClick = { onTapSeat(b) }
            )
        }

        val isSelfOwner = room.ownerUid == account.userId
        val ownerDp = if (isSelfOwner) account.customDpUri else room.ownerDpUri
        val ownerVip = isSelfOwner && com.example.data.ZyroCatalog.isUserVipActive(account)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val o2 = occupants[1]
            SeatPair(
                leftLabel = if (isSelfOwner) account.displayName.take(7).ifBlank { "Owner" } else room.ownerName.take(7).ifBlank { "Owner" },
                leftEmoji = if (isSelfOwner) account.avatarEmoji else "👑",
                rightLabel = o2?.name?.take(6) ?: "",
                rightEmoji = o2?.avatarEmoji,
                seatSize = 42.dp,
                accent = ChampagneGold,
                connectorWidth = 12.dp,
                leftSpeaking = ZyroCatalog.isOwnerCurrentlyPresent(room) || isSelfOwner,
                leftCrown = true,
                leftCustomDpUri = ownerDp,
                rightCustomDpUri = o2?.customDpUri.orEmpty(),
                leftIsVip = ownerVip,
                rightIsVip = o2?.isVip == true,
                rightLocked = 1L in room.lockedSeatIndices,
                rightMuted = 1L in room.mutedSeatIndices,
                leftUid = room.ownerUid,
                rightUid = o2?.uid.orEmpty(),
                leftStatusBadge = if (!ZyroCatalog.isOwnerCurrentlyPresent(room) && !isSelfOwner) "LEAVE" else "",
                onLeftClick = onTapOwnerSeat,
                onRightClick = { onTapSeat(1) }
            )
            vPair(2, 3)
            vPair(4, 5)
        }

        // Row 2: 6 seats in 3 pairs (6 + 7, 8 + 9, 10 + 11)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            vPair(6, 7)
            vPair(8, 9)
            vPair(10, 11)
        }
    }
}

/**
 * 3. Action / Auction Room — exact WePlay Auction layout:
 *    Owner (left) | Bidding / Relationship Advancement pills | TOP badge (right)
 *    [Relationship Box]      [Empty Center Seat]      [Price Box]   [Music]
 *    [═══════════════ 👑 VIP (3 seats inside rounded box) ═══════════════]
 *    [1]   [2]   [3]   [4]   [5]   [6]
 */
@Composable
fun ActionRoomStage(
    account: UserAccount,
    room: RoomDoc,
    emojiBurst: String?,
    micOn: Boolean,
    onToggleMusic: (Boolean, String) -> Unit,
    onTapOwnerSeat: () -> Unit = {},
    onTapSeat: (Int) -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    val occupants = remember(room.seatOccupantEntries) {
        com.example.data.ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)
    }
    var auctionMode by remember { mutableStateOf("Bidding") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val isSelfOwner = room.ownerUid == account.userId
        val ownerDp = if (isSelfOwner) account.customDpUri else room.ownerDpUri
        val ownerVip = isSelfOwner && com.example.data.ZyroCatalog.isUserVipActive(account)
        // Top row: Owner left, Bidding / Relationship pills center, TOP badge right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SeatNode(
                label = if (isSelfOwner) account.displayName.take(10).ifBlank { "Owner" } else room.ownerName.take(10).ifBlank { "Owner" },
                emoji = if (isSelfOwner) account.avatarEmoji else "👑",
                accent = if (!ZyroCatalog.isOwnerCurrentlyPresent(room) && !isSelfOwner) Color(0xFF94A3B8) else if (ownerVip) Color(0xFFE11D48) else ChampagneGold,
                size = 50.dp,
                speaking = ZyroCatalog.isOwnerCurrentlyPresent(room) || isSelfOwner,
                crown = true,
                customDpUri = ownerDp,
                isVip = ownerVip,
                statusBadge = if (!ZyroCatalog.isOwnerCurrentlyPresent(room) && !isSelfOwner) "LEAVE" else "",
                occupantUid = room.ownerUid,
                onClick = onTapOwnerSeat
            )
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Choose auction mode",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    listOf("Bidding", "Relationship").forEach { mode ->
                        val active = auctionMode == mode
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { auctionMode = mode },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = if (active) Color(0xFF536DFE) else Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    mode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
            // TOP Badge
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = GoldContainer,
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, ChampagneGold),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("TOP", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Center stage: [No relationship set] [Empty spotlight seat] [No price set] [Music]
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onToast("Auction Relationship slot — tap the Empty seat to step up!")
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                            .border(1.2.dp, ChampagneGold.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💞", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text("No relationship set", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)
                }

                val spotOcc = occupants[10]
                SeatNode(
                    label = spotOcc?.name ?: "Empty",
                    emoji = spotOcc?.avatarEmoji,
                    accent = if (spotOcc?.isVip == true) Color(0xFFE11D48) else ChampagneGold,
                    size = 64.dp,
                    locked = 10L in room.lockedSeatIndices,
                    muted = 10L in room.mutedSeatIndices,
                    customDpUri = spotOcc?.customDpUri.orEmpty(),
                    isVip = spotOcc?.isVip == true,
                    occupantUid = spotOcc?.uid.orEmpty(),
                    onClick = { onTapSeat(10) }
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onToast("Auction Price slot — tap the Empty seat to join the auction!")
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                            .border(1.2.dp, ChampagneGold.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🪙", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text("No price set", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)
                }
            }

            IconButton(
                onClick = { onToggleMusic(!room.musicPlaying, room.musicTitle) },
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Surface(
                    color = Color(0xFF1A1F36).copy(alpha = 0.50f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (room.musicPlaying) EmeraldPulse else Color.White.copy(alpha = 0.3f))
                ) {
                    Icon(
                        Icons.Filled.MusicNote,
                        contentDescription = "Action room music",
                        tint = if (room.musicPlaying) EmeraldPulse else Color.White,
                        modifier = Modifier.padding(8.dp).size(16.dp)
                    )
                }
            }
        }

        // VIP Framed Box with 👑 VIP badge centered on top edge + 3 seats inside
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(42.dp))
                    .background(Color(0xFF280D4F).copy(alpha = 0.72f))
                    .border(
                        width = 1.5.dp,
                        color = ChampagneGold.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(42.dp)
                    )
                    .padding(vertical = 14.dp, horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (7..9).forEach { idx ->
                        val occ = occupants[idx]
                        SeatNode(
                            label = occ?.name ?: "",
                            emoji = occ?.avatarEmoji,
                            accent = if (occ?.isVip == true) Color(0xFFE11D48) else ChampagneGold,
                            size = 50.dp,
                            showLabel = false,
                            locked = idx.toLong() in room.lockedSeatIndices,
                            muted = idx.toLong() in room.mutedSeatIndices,
                            customDpUri = occ?.customDpUri.orEmpty(),
                            isVip = occ?.isVip == true,
                            occupantUid = occ?.uid.orEmpty(),
                            onClick = { onTapSeat(idx) }
                        )
                    }
                }
            }
            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, ChampagneGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = "VIP", tint = ChampagneGold, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("VIP", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Bottom row: 6 regular circular seats across the width
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            (1..6).forEach { idx ->
                val occ = occupants[idx]
                SeatNode(
                    label = occ?.name ?: "",
                    emoji = occ?.avatarEmoji,
                    accent = if (occ?.isVip == true) Color(0xFFE11D48) else ChampagneGold,
                    size = 44.dp,
                    showLabel = false,
                    locked = idx.toLong() in room.lockedSeatIndices,
                    muted = idx.toLong() in room.mutedSeatIndices,
                    customDpUri = occ?.customDpUri.orEmpty(),
                    isVip = occ?.isVip == true,
                    occupantUid = occ?.uid.orEmpty(),
                    onClick = { onTapSeat(idx) }
                )
            }
        }
    }
}

/**
 * 4. Game Room — exact WePlay Game Room layout:
 *    [Owner] [+] [+] [+] [+] [+] [+] [+]    (8 seats in 1 horizontal row)
 *    [Icon] Jackaroo (⇄)                          [?]
 *           Basic | Junior 10 Gold
 *    [ Spacy central game arena ]
 */
@Composable
fun GameRoomStage(
    account: UserAccount,
    room: RoomDoc,
    onSelectGame: (String, String) -> Unit,
    onToast: (String) -> Unit,
    onTapOwnerSeat: () -> Unit = {},
    onTapSeat: (Int) -> Unit = {}
) {
    val occupants = remember(room.seatOccupantEntries) {
        com.example.data.ZyroCatalog.parseSeatOccupants(room.seatOccupantEntries)
    }
    val games = listOf("Jakaro", "Ludo", "My Card")
    var diceResult by remember { mutableIntStateOf(6) }
    var playerPos by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val isSelfOwner = room.ownerUid == account.userId
        val ownerDp = if (isSelfOwner) account.customDpUri else room.ownerDpUri
        val ownerVip = isSelfOwner && com.example.data.ZyroCatalog.isUserVipActive(account)
        // 8 compact circular seats in 1 horizontal row (Owner + 7 interactive seats)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeatNode(
                label = "",
                emoji = if (isSelfOwner) account.avatarEmoji else "👑",
                accent = if (!ZyroCatalog.isOwnerCurrentlyPresent(room) && !isSelfOwner) Color(0xFF94A3B8) else if (ownerVip) Color(0xFFE11D48) else ElectricCyan,
                size = 38.dp,
                speaking = ZyroCatalog.isOwnerCurrentlyPresent(room) || isSelfOwner,
                showLabel = false,
                crown = true,
                customDpUri = ownerDp,
                isVip = ownerVip,
                statusBadge = if (!ZyroCatalog.isOwnerCurrentlyPresent(room) && !isSelfOwner) "LEAVE" else "",
                occupantUid = room.ownerUid,
                onClick = onTapOwnerSeat
            )
            (1..7).forEach { idx ->
                val occ = occupants[idx]
                SeatNode(
                    label = occ?.name ?: "",
                    emoji = occ?.avatarEmoji,
                    accent = if (occ?.isVip == true) Color(0xFFE11D48) else ChampagneGold,
                    size = 38.dp,
                    showLabel = false,
                    locked = idx.toLong() in room.lockedSeatIndices,
                    muted = idx.toLong() in room.mutedSeatIndices,
                    customDpUri = occ?.customDpUri.orEmpty(),
                    isVip = occ?.isVip == true,
                    occupantUid = occ?.uid.orEmpty(),
                    onClick = { onTapSeat(idx) }
                )
            }
        }

        // Game bar matching screenshot: Square icon + Title + Switch button + Help (?)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ChampagneGold),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        when (room.selectedGame) {
                            "Jakaro" -> "🃏"
                            "My Card" -> "♠️"
                            else -> "🎲"
                        },
                        fontSize = 22.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(room.selectedGame, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(CircleShape)
                            .clickable {
                                val nextIdx = (games.indexOf(room.selectedGame) + 1) % games.size
                                onSelectGame(games[nextIdx], room.gameMode)
                            }
                            .testTag("switch_game_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = ElectricCyan,
                            shape = CircleShape,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch game", tint = ObsidianVoid, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
                Text(
                    if (room.gameMode == "FREE") "Basic | Free Practice Mode" else "Basic | Junior 10 Gold (No Cash-Out)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            IconButton(
                onClick = { onToast("${room.selectedGame} rules: Play fair with voice chat. Virtual points only.") }
            ) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Game rules", tint = ChampagneGold)
            }
        }

        // Cinematic Green-Felt 4-Seat VS Table (Part 3 Video 01:17 - 01:30)
        var seated by remember { mutableStateOf(false) }
        Surface(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF4CAF50), Color(0xFF2E7D32), Color(0xFF1B5E20))
                        )
                    )
                    .padding(14.dp)
            ) {
                // 4 Corners Table Seats (VS)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeatNode(
                            label = if (seated) account.displayName.take(7) else "Empty",
                            emoji = if (seated) account.avatarEmoji else null,
                            accent = if (seated) ChampagneGold else Color(0xFFFFB74D),
                            size = 46.dp,
                            customDpUri = if (seated) account.customDpUri else "",
                            occupantUid = if (seated) account.userId else "",
                            onClick = { seated = !seated }
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.35f),
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f)),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("VS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            }
                        }
                        SeatNode(
                            label = occupants[1]?.name?.take(7) ?: "Empty",
                            emoji = occupants[1]?.avatarEmoji,
                            accent = Color(0xFFFFB74D),
                            size = 46.dp,
                            customDpUri = occupants[1]?.customDpUri.orEmpty(),
                            occupantUid = occupants[1]?.uid.orEmpty(),
                            onClick = { onTapSeat(1) }
                        )
                    }

                    Text(
                        when (room.selectedGame) {
                            "Jakaro" -> "🃏 Marble #$playerPos · Card Roll: $diceResult"
                            "My Card" -> "♠️ Trick Score: $playerPos · Drawn: $diceResult"
                            else -> "🎲 Tile: $playerPos / 40 · Dice: $diceResult"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (!seated) {
                                    seated = true
                                    onToast("Seated at ${room.selectedGame} table!")
                                } else {
                                    val roll = Random.nextInt(1, 7)
                                    diceResult = roll
                                    playerPos = ((playerPos + roll - 1) % 40) + 1
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color(0xFF1E1400)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                if (!seated) "Sit Down" else if (room.selectedGame == "My Card") "Draw Card" else "Roll Dice",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Button(
                            onClick = {
                                if (seated) seated = false
                                else onToast("Share Room ID ${room.id.takeLast(6).uppercase()} to invite friends!")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF0A1D2B)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (seated) "Cancel" else "Invite Friends", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}
