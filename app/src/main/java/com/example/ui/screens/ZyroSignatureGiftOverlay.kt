package com.example.ui.screens

import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GiftAnimationEvent
import com.example.data.GiftAudioPlayer
import com.example.data.GiftSoundPrefs
import com.example.data.RoomMusicService
import com.example.data.ZyroDomainRules
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exclusive 6-second full-screen "ZYRO" Legendary Signature VIP elimination overlay.
 * - Uses hardware-accelerated TextureView + MediaPlayer on `res/raw/zyro_signature_gift.mp4`
 *   (no SurfaceView z-order issues inside Compose).
 * - Includes synchronized royal orchestral/chime soundtrack (muted when Sound Effects are OFF).
 * - Displays the exact "ZYRO" title prominently ABOVE the elimination video.
 * - Shows sender avatar/name, receiver avatar/name, ZYRO gift name, combo badge & rewards.
 * - Transparent outer scrim with zero blocking click handlers so microphone, chat, and room
 *   controls stay 100% interactive throughout playback.
 * - Automatic graceful fallback to the extracted throne portrait (`gift_zyro_legendary`) with
 *   golden rays and floating embers if video playback fails on any device.
 */
@Composable
fun ZyroSignatureVideoOverlay(
    event: GiftAnimationEvent,
    soundEnabled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val effectiveSound = soundEnabled && GiftSoundPrefs.isSoundEnabled(context)
    val progress = remember(event.id, event.comboCount) { Animatable(0f) }
    var videoFailed by remember(event.id) { mutableStateOf(false) }
    var videoReady by remember(event.id) { mutableStateOf(false) }

    val currentSoundEnabled by rememberUpdatedState(effectiveSound)
    val mediaPlayerRef = remember(event.id) { arrayOfNulls<MediaPlayer>(1) }
    val surfaceRef = remember(event.id) { arrayOfNulls<Surface>(1) }
    var finishedTriggered by remember(event.id) { mutableStateOf(false) }

    DisposableEffect(event.id) {
        GiftAudioPlayer.stopCurrent()
        RoomMusicService.duck(context)
        onDispose {
            runCatching { mediaPlayerRef[0]?.stop() }
            runCatching { mediaPlayerRef[0]?.release() }
            mediaPlayerRef[0] = null
            runCatching { surfaceRef[0]?.release() }
            surfaceRef[0] = null
            RoomMusicService.unduck(context)
        }
    }

    LaunchedEffect(event.id, effectiveSound) {
        val vol = if (effectiveSound) 1f else 0f
        runCatching { mediaPlayerRef[0]?.setVolume(vol, vol) }
    }

    LaunchedEffect(event.id, event.comboCount) {
        // Full original uploaded video is 7.49s — let onCompletionListener finish first, safety cap at 9.2s
        val durationMs = ZyroDomainRules.ZYRO_LEGENDARY_DURATION_MS
        progress.animateTo(1f, tween(durationMs.toInt(), easing = LinearEasing))
        delay(1350L)
        if (!finishedTriggered && currentSoundEnabled) {
            val fadeSteps = 7
            for (step in 1..fadeSteps) {
                val v = (1f - step.toFloat() / fadeSteps.toFloat()).coerceAtLeast(0f)
                runCatching { mediaPlayerRef[0]?.setVolume(v, v) }
                delay(50L)
            }
        } else {
            delay(350L)
        }
        if (!finishedTriggered) {
            finishedTriggered = true
            onFinished()
        }
    }

    val p = progress.value
    val overallAlpha = when {
        p < 0.04f -> (p / 0.04f).coerceIn(0f, 1f)
        finishedTriggered -> 0f
        else -> 1f
    }

    val shimmer by rememberInfiniteTransition(label = "zyro_sig_shimmer").animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
        label = "zyro_sig_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overallAlpha)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0x993B1D03),
                        Color(0x70140A24),
                        Color(0x4505030C)
                    )
                )
            )
            .testTag("zyro_signature_video_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Golden ambient spotlights & floating royal embers around the video frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.46f
            val minDim = size.minDimension
            for (i in 0 until 12) {
                val angle = (i.toDouble() / 12.0) * 2.0 * PI + p * 0.9
                val ex = cx + (cos(angle) * minDim * 0.75f).toFloat()
                val ey = cy + (sin(angle) * minDim * 0.75f).toFloat()
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(ChampagneGold.copy(alpha = 0.24f), Color.Transparent),
                        start = Offset(cx, cy),
                        end = Offset(ex, ey)
                    ),
                    start = Offset(cx, cy),
                    end = Offset(ex, ey),
                    strokeWidth = if (i % 2 == 0) 18f else 8f,
                    cap = StrokeCap.Round
                )
            }
            for (e in 0 until 32) {
                val ex = (size.width * ((e * 0.089f + sin(p * 5f + e) * 0.03f) % 1f)).coerceIn(0f, size.width)
                val ey = size.height * (1.02f - (((e * 0.077f) + p * (0.7f + (e % 3) * 0.2f)) % 1.08f))
                val tw = 0.4f + 0.6f * ((sin(p * 16f + e * 2.1f) + 1f) * 0.5f)
                drawCircle(
                    color = (if (e % 3 == 0) Color.White else ChampagneGold).copy(alpha = tw * 0.8f),
                    radius = 2.5f + (e % 3) * 2f,
                    center = Offset(ex, ey)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Exact prominent ZYRO Title ABOVE the elimination video
            Surface(
                color = Color(0xD91A0D02),
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(
                    width = 1.6.dp,
                    brush = Brush.horizontalGradient(
                        listOf(ChampagneGold.copy(alpha = shimmer), Color.White, ChampagneGold.copy(alpha = shimmer))
                    )
                ),
                modifier = Modifier.testTag("zyro_signature_title_badge")
            ) {
                Text(
                    text = "👑 LEGENDARY VIP SIGNATURE 👑",
                    color = ChampagneGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "ZYRO",
                color = ChampagneGold,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 8.sp,
                modifier = Modifier
                    .shadow(16.dp, ambientColor = ChampagneGold, spotColor = Color(0xFFFFB703))
                    .testTag("zyro_signature_title")
            )
            Spacer(Modifier.height(8.dp))

            // Prominent full-height elimination video container (720x1244 aspect ratio, non-blocking)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .widthIn(max = 365.dp)
                    .aspectRatio(720f / 1244f)
                    .shadow(26.dp, RoundedCornerShape(22.dp), ambientColor = ChampagneGold, spotColor = ChampagneGold)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 2.6.dp,
                        brush = Brush.sweepGradient(
                            listOf(ChampagneGold, Color(0xFFFF6B00), Color.White, Color(0xFFA855F7), ChampagneGold)
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .background(Color(0xFF0A0515)),
                contentAlignment = Alignment.Center
            ) {
                // High-res extracted throne fallback rendered underneath until first video frame shows
                Image(
                    painter = painterResource(id = R.drawable.gift_zyro_legendary),
                    contentDescription = "ZYRO Legendary VIP Throne Gift",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (!videoFailed) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (videoReady) 1f else 0f),
                        factory = { ctx ->
                            TextureView(ctx).apply {
                                isOpaque = false
                                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                                        runCatching {
                                            val mp = MediaPlayer()
                                            mediaPlayerRef[0] = mp
                                            mp.setAudioAttributes(
                                                AudioAttributes.Builder()
                                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                                    .build()
                                            )
                                            val uri = Uri.parse("android.resource://${ctx.packageName}/${R.raw.zyro_signature_gift}")
                                            mp.setDataSource(ctx, uri)
                                            val surf = Surface(st)
                                            surfaceRef[0] = surf
                                            mp.setSurface(surf)
                                            mp.isLooping = false
                                            val vol = if (currentSoundEnabled) 1f else 0f
                                            mp.setVolume(vol, vol)
                                            mp.setOnPreparedListener { player ->
                                                val v = if (currentSoundEnabled) 1f else 0f
                                                player.setVolume(v, v)
                                                videoReady = true
                                                player.start()
                                            }
                                            mp.setOnCompletionListener {
                                                if (!finishedTriggered) {
                                                    finishedTriggered = true
                                                    onFinished()
                                                }
                                            }
                                            mp.setOnErrorListener { _, _, _ ->
                                                videoFailed = true
                                                true
                                            }
                                            mp.prepareAsync()
                                        }.onFailure {
                                            videoFailed = true
                                        }
                                    }

                                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) = Unit
                                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                        runCatching { mediaPlayerRef[0]?.stop() }
                                        runCatching { mediaPlayerRef[0]?.release() }
                                        mediaPlayerRef[0] = null
                                        runCatching { surfaceRef[0]?.release() }
                                        surfaceRef[0] = null
                                        return true
                                    }

                                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                                }
                            }
                        }
                    )
                }

                // Subtle bottom royal vignette inside the frame for polish
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(54.dp)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC0C0518)))
                        )
                )
            }

            Spacer(Modifier.height(10.dp))

            // Sender → Receiver + ZYRO name + Combo + Charm/Return card
            Surface(
                color = Color(0xE8160A24),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.4.dp, ChampagneGold.copy(alpha = 0.85f)),
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ZyroSigAvatar(event.senderDpUri, event.senderAvatar, ChampagneGold, "Sender avatar")
                    Column(modifier = Modifier.widthIn(max = 175.dp)) {
                        Text(
                            text = "${event.senderName} → ${event.recipientName}",
                            color = ChampagneGold,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append("ZYRO")
                                if (event.comboCount > 1) append(" ×${event.comboCount}")
                                append(" · ")
                                append("%,d".format(event.gift.coinCost))
                                append(" G")
                            },
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (event.charmAdded > 0L || event.rebateCoins > 0L) {
                            Text(
                                text = buildString {
                                    if (event.charmAdded > 0L) append("+${"%,d".format(event.charmAdded)} Charm")
                                    if (event.rebateCoins > 0L) append(" · +${"%,d".format(event.rebateCoins)}G Return")
                                },
                                color = ElectricCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                    ZyroSigAvatar(event.recipientDpUri, "👑", EmeraldPulse, "Receiver avatar")
                    if (event.comboCount > 1) {
                        Surface(color = ChampagneGold, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "×${event.comboCount}",
                                color = Color(0xFF1F0E02),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZyroSigAvatar(dpUri: String, emoji: String, ringColor: Color, desc: String) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(ringColor.copy(alpha = 0.22f))
            .border(1.6.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (dpUri.isNotBlank()) {
            AsyncImage(
                model = dpUri,
                contentDescription = desc,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        } else {
            Text(emoji.ifBlank { "👑" }, fontSize = 17.sp)
        }
    }
}
