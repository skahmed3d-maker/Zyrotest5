package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GiftAnimationEvent
import com.example.data.GiftAudioPlayer
import com.example.data.GiftSfxResolver
import com.example.data.GiftSoundPoolPlayer
import com.example.data.GlobalGiftBroadcastDoc
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compact left-side "Sender Pill" shown while ANY gift animation plays (small, medium, or big).
 * Displays sender avatar, name, small gift artwork, and a BIG animated combo counter (x1, x3, x5...).
 * Pops energetically every time the combo increments within the 3-second window.
 */
@Composable
fun GiftSenderComboPill(
    event: GiftAnimationEvent,
    modifier: Modifier = Modifier
) {
    val popScale = remember(event.gift.id, event.senderName) { Animatable(0.75f) }
    LaunchedEffect(event.comboCount, event.id) {
        popScale.snapTo(1.42f)
        popScale.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val tierAccent = when {
        event.gift.coinCost >= 10_000L -> ChampagneGold
        event.gift.coinCost >= 1_000L -> Color(0xFFFF6B9D)
        else -> ElectricCyan
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xE8160B2D), Color(0xCC2A1148), Color(0x990D071B))
                )
            )
            .border(1.2.dp, tierAccent.copy(alpha = 0.78f), RoundedCornerShape(50))
            .padding(start = 5.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
            .testTag("gift_sender_combo_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (event.senderDpUri.isNotBlank()) {
            AsyncImage(
                model = event.senderDpUri,
                contentDescription = event.senderName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, tierAccent, CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF332059))
                    .border(1.5.dp, tierAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(event.senderAvatar.ifBlank { "✨" }, fontSize = 16.sp)
            }
        }
        Column(modifier = Modifier.widthIn(max = 112.dp)) {
            Text(
                text = event.senderName,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "sent ${event.gift.name}",
                color = tierAccent,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        RealisticGiftVisual(
            giftId = event.gift.id,
            giftName = event.gift.name,
            size = 30.dp,
            selected = true,
            accent = tierAccent
        )
        Text(
            text = "×${event.comboCount}",
            color = ChampagneGold,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.scale(popScale.value)
        )
    }
}

/**
 * Sliding top banner inside the voice room for medium (>= 1,000 G) and big (>= 10,000 G) gifts.
 * Format: "<sender> sent <gift> to <receiver>".
 */
@Composable
fun RoomGiftTopBanner(
    event: GiftAnimationEvent,
    modifier: Modifier = Modifier
) {
    val accent = if (event.gift.coinCost >= 10_000L) ChampagneGold else Color(0xFFFF6B9D)
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.3.dp, accent.copy(alpha = 0.85f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xE83B0764), Color(0xE87E22CE), Color(0xE8B45309))
                )
            )
            .testTag("room_gift_top_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RealisticGiftVisual(
                giftId = event.gift.id,
                giftName = event.gift.name,
                size = 28.dp,
                selected = true,
                accent = accent
            )
            Text(
                text = "${event.senderName} sent ${event.gift.name} to ${event.recipientName}" +
                    if (event.rebateCoins > 0L) " (+${"%,d".format(event.rebateCoins)}G)" else "",
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .basicMarquee(iterations = Int.MAX_VALUE)
            )
        }
    }
}

/**
 * Global broadcast banner shown in ALL rooms (and app tabs) whenever ANY user sends an expensive
 * gift (>= 10,000 G or Royal Tiger 50,000 G). Modeled directly on [GlobalRedPacketBanner].
 * Tapping jumps straight into that room.
 */
@Composable
fun GlobalGiftBanner(
    broadcasts: List<GlobalGiftBroadcastDoc>,
    activeRoomId: String?,
    onJoinRoomById: (String) -> Unit,
    modifier: Modifier = Modifier,
    applyInsets: Boolean = false
) {
    var dismissedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var visibleDoc by remember { mutableStateOf<GlobalGiftBroadcastDoc?>(null) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val candidate = remember(broadcasts, activeRoomId, dismissedIds, nowMs) {
        broadcasts
            .filter { doc ->
                doc.roomId.isNotBlank() &&
                    doc.roomId != activeRoomId &&
                    doc.eventId !in dismissedIds &&
                    (nowMs - doc.createdAtMs) <= 45_000L
            }
            .maxByOrNull { it.createdAtMs }
    }

    LaunchedEffect(candidate?.eventId) {
        if (candidate != null) {
            visibleDoc = candidate
            delay(5500L)
            dismissedIds = dismissedIds + candidate.eventId
            if (visibleDoc?.eventId == candidate.eventId) visibleDoc = null
        } else {
            visibleDoc = null
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(4000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val doc = visibleDoc ?: return
    val shimmer by rememberInfiniteTransition(label = "gg_shimmer").animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse),
        label = "gg_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .let { if (applyInsets) it.windowInsetsPadding(WindowInsets.safeDrawing) else it }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = visibleDoc != null,
            enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(420)) + fadeIn(tween(240)),
            exit = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(420)) + fadeOut(tween(240))
        ) {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.8.dp, ChampagneGold.copy(alpha = shimmer)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xF53B1406), Color(0xF5852D04), Color(0xF5CA8A04))
                        )
                    )
                    .clickable {
                        dismissedIds = dismissedIds + doc.eventId
                        visibleDoc = null
                        onJoinRoomById(doc.roomId)
                    }
                    .testTag("global_gift_banner")
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RealisticGiftVisual(
                        giftId = doc.giftId,
                        giftName = doc.giftName,
                        size = 42.dp,
                        selected = true,
                        accent = ChampagneGold
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "👑 GLOBAL GIFT · ${"%,d".format(doc.coinCost)} G",
                            color = ChampagneGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "${doc.senderName} sent ${doc.comboCount}× ${doc.giftName} to ${doc.recipientName} in ${doc.roomTitle.ifBlank { "Voice Room" }}",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                        )
                    }
                    Surface(
                        color = ChampagneGold,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clickable {
                            dismissedIds = dismissedIds + doc.eventId
                            visibleDoc = null
                            onJoinRoomById(doc.roomId)
                        }
                    ) {
                        Text(
                            "Join",
                            color = Color(0xFF3A1602),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            dismissedIds = dismissedIds + doc.eventId
                            visibleDoc = null
                        }
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Dismiss gift banner", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/**
 * Epic 8-second full-screen "Royal Tiger" (50,000 G) entrance showcase.
 * Transparent backdrop keeps the room seats and chat visible behind, and touches pass through.
 * Automatically checks [GiftAssetLoader] for `res/raw/gift_royal_tiger.webm/.webp/.json` or
 * `assets/gifts/g_royal_tiger.*` — uses the custom generated roaring Royal Tiger artwork +
 * volumetric golden light rays, shockwave rings, fierce eye flash, and ember storm fallback.
 */
@Composable
fun RoyalTigerFullScreenOverlay(
    event: GiftAnimationEvent,
    soundEnabled: Boolean,
    soundPoolPlayer: GiftSoundPoolPlayer? = null,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(event.id, event.comboCount) { Animatable(0f) }

    val context = LocalContext.current
    val showMs = if (event.isComboStep) 4800L else 8000L
    DisposableEffect(event.id, soundEnabled, showMs) {
        if (!soundEnabled) return@DisposableEffect onDispose {}
        val token = GiftAudioPlayer.play(
            context = context,
            rawResId = R.raw.sfx_tiger_roar,
            durationMs = showMs,
            shouldDuck = true,
            volume = 1.0f
        )
        onDispose {
            GiftAudioPlayer.stopIfToken(token)
        }
    }

    LaunchedEffect(event.id, event.comboCount) {
        progress.animateTo(1f, tween(showMs.toInt(), easing = LinearEasing))
        delay(80L)
        onFinished()
    }

    val p = progress.value
    val overallAlpha = when {
        p < 0.06f -> (p / 0.06f).coerceIn(0f, 1f)
        p > 0.88f -> ((1f - p) / 0.12f).coerceIn(0f, 1f)
        else -> 1f
    }
    val tigerScale = when {
        p < 0.18f -> 0.35f + (p / 0.18f) * 0.78f
        p < 0.75f -> 1.05f + sin(p * 14f) * 0.045f
        else -> 1.05f + ((p - 0.75f) / 0.25f) * 0.22f
    }
    val roarFlash = if (p in 0.16f..0.28f) sin(((p - 0.16f) / 0.12f) * PI).toFloat() else 0f

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overallAlpha)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xA64A1E03),
                        Color(0x88140802),
                        Color(0x40050308)
                    )
                )
            )
            .testTag("royal_tiger_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Volumetric golden light rays, shockwaves, and ember storm
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.44f
            val minDim = size.minDimension

            if (roarFlash > 0f) {
                drawRect(color = Color(0xFFFFD166).copy(alpha = roarFlash * 0.32f))
            }

            // Rotating sun-god golden rays
            val rayCount = 16
            for (i in 0 until rayCount) {
                val angle = (i.toDouble() / rayCount) * 2.0 * PI + p * 1.4
                val endX = cx + (cos(angle) * minDim * 0.92f).toFloat()
                val endY = cy + (sin(angle) * minDim * 0.92f).toFloat()
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFFB703).copy(alpha = 0.36f), Color.Transparent),
                        start = Offset(cx, cy),
                        end = Offset(endX, endY)
                    ),
                    start = Offset(cx, cy),
                    end = Offset(endX, endY),
                    strokeWidth = if (i % 2 == 0) 24f else 10f,
                    cap = StrokeCap.Round
                )
            }

            // Expanding golden shockwave rings
            for (r in 0 until 4) {
                val rp = ((p * 2.2f) - r * 0.22f).coerceIn(0f, 1f)
                if (rp > 0f && rp < 1f) {
                    drawCircle(
                        color = (if (r % 2 == 0) ChampagneGold else Color(0xFFFF6B00)).copy(alpha = (1f - rp) * 0.72f),
                        radius = minDim * (0.12f + rp * 0.68f),
                        center = Offset(cx, cy),
                        style = Stroke(width = (12f * (1f - rp)).coerceAtLeast(2f))
                    )
                }
            }

            // Rising fiery gold ember storm
            for (e in 0 until 48) {
                val ex = (size.width * ((e * 0.073f + sin(p * 6f + e) * 0.04f) % 1f)).coerceIn(0f, size.width)
                val ey = size.height * (1.02f - (((e * 0.09f) + p * (0.9f + (e % 4) * 0.2f)) % 1.1f))
                val tw = 0.4f + 0.6f * ((sin(p * 20f + e * 1.7f) + 1f) * 0.5f)
                drawCircle(
                    color = (if (e % 3 == 0) Color.White else if (e % 2 == 0) ChampagneGold else Color(0xFFFF6B00))
                        .copy(alpha = tw * 0.85f),
                    radius = 2.5f + (e % 4) * 2.0f,
                    center = Offset(ex, ey)
                )
            }
        }

        // Floating roaring Royal Tiger hero artwork
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(280.dp)
                    .graphicsLayer {
                        scaleX = tigerScale
                        scaleY = tigerScale
                        translationY = sin(p * PI * 3.0).toFloat() * 10f
                    }
            ) {
                RealisticAnimatedGiftObject(
                    giftId = event.gift.id,
                    giftName = event.gift.name,
                    progress = p,
                    primaryColor = ChampagneGold,
                    secondaryColor = Color(0xFFFF6B00),
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(14.dp))
            Surface(
                color = Color(0xE01A0B02),
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.5.dp, ChampagneGold)
            ) {
                Text(
                    text = "🐯 ROYAL TIGER · 50,000 G" + if (event.comboCount > 1) " ×${event.comboCount}" else "",
                    color = ChampagneGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .background(Color(0xD90E0703), RoundedCornerShape(22.dp))
                    .border(1.2.dp, ChampagneGold.copy(alpha = 0.72f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (event.senderDpUri.isNotBlank()) {
                    AsyncImage(
                        model = event.senderDpUri,
                        contentDescription = event.senderName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, EmeraldPulse, CircleShape)
                    )
                }
                Column {
                    Text(
                        "${event.senderName} → ${event.recipientName}",
                        color = ChampagneGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        buildString {
                            if (event.charmAdded > 0L) append("+${"%,d".format(event.charmAdded)} Charm")
                            if (event.rebateCoins > 0L) append(" · +${"%,d".format(event.rebateCoins)} G Return")
                        }.ifBlank { "Global Legendary Showcase" },
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

/**
 * Full-screen VIP-style gift celebration played inside private 1:1 chats when a gift is sent.
 * Keeps the chat fully readable behind and usable immediately after.
 */
@Composable
fun PrivateChatGiftOverlay(
    event: GiftAnimationEvent?,
    soundEnabled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (event == null) return
    if (event.gift.id.equals(com.example.data.ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID, ignoreCase = true)) {
        ZyroSignatureVideoOverlay(
            event = event,
            soundEnabled = soundEnabled,
            onFinished = onFinished,
            modifier = modifier
        )
        return
    }
    val liveStyle = remember(event.gift.id, event.gift.coinCost) {
        resolveLiveEliminationStyle(event.gift.id, event.gift.coinCost)
    }
    if (liveStyle != null) {
        LuxuryLiveEliminationOverlay(
            event = event,
            style = liveStyle,
            soundEnabled = soundEnabled,
            onFinished = onFinished,
            modifier = modifier
        )
        return
    }
    val progress = remember(event.id) { Animatable(0f) }
    val context = LocalContext.current
    val dur = if (event.gift.coinCost >= 10_000L) 5200L else 3600L
    DisposableEffect(event.id, soundEnabled, dur) {
        if (!soundEnabled) return@DisposableEffect onDispose {}
        val token = GiftAudioPlayer.play(
            context = context,
            rawResId = GiftSfxResolver.rawResIdFor(event.gift),
            durationMs = dur,
            shouldDuck = GiftSfxResolver.shouldDuckRoomMusic(event.gift),
            volume = 0.90f
        )
        onDispose {
            GiftAudioPlayer.stopIfToken(token)
        }
    }
    LaunchedEffect(event.id) {
        progress.animateTo(1f, tween(dur.toInt(), easing = LinearEasing))
        delay(60L)
        onFinished()
    }
    val p = progress.value
    val alpha = when {
        p < 0.08f -> (p / 0.08f).coerceIn(0f, 1f)
        p > 0.85f -> ((1f - p) / 0.15f).coerceIn(0f, 1f)
        else -> 1f
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(alpha)
            .background(Color(0x88080414))
            .testTag("private_chat_gift_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                RealisticAnimatedGiftObject(
                    giftId = event.gift.id,
                    giftName = event.gift.name,
                    progress = p,
                    primaryColor = ChampagneGold,
                    secondaryColor = ElectricCyan,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Surface(
                color = Color(0xE01B1036),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, ChampagneGold)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "${event.senderName} → ${event.recipientName}",
                        color = ChampagneGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "${event.comboCount}× ${event.gift.name} · +${"%,d".format(event.charmAdded)} Charm" +
                            if (event.rebateCoins > 0L) " · +${"%,d".format(event.rebateCoins)}G Return" else "",
                        color = Color.White,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}
