package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.media.ToneGenerator
import android.net.Uri
import android.util.Log
import androidx.annotation.RawRes
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Persists user mute preference for gift & room sound effects.
 * Never plays any sound effect when muted.
 */
object GiftSoundPrefs {
    private const val PREF_NAME = "zyro_audio_prefs"
    private const val KEY_SOUND_ENABLED = "gift_sound_enabled"
    private const val KEY_ANIMATION_ENABLED = "gift_animation_enabled"

    private val _animationEnabledFlow = kotlinx.coroutines.flow.MutableStateFlow(true)
    val animationEnabledFlow: kotlinx.coroutines.flow.StateFlow<Boolean> = _animationEnabledFlow

    @Volatile private var animationLoaded = false

    fun isSoundEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SOUND_ENABLED, true)

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SOUND_ENABLED, enabled)
            .apply()
    }

    fun isAnimationEnabled(context: Context): Boolean {
        if (!animationLoaded) {
            val loaded = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_ANIMATION_ENABLED, true)
            _animationEnabledFlow.value = loaded
            animationLoaded = true
        }
        return _animationEnabledFlow.value
    }

    fun setAnimationEnabled(context: Context, enabled: Boolean) {
        animationLoaded = true
        _animationEnabledFlow.value = enabled
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ANIMATION_ENABLED, enabled)
            .apply()
        if (!enabled) {
            GiftAudioPlayer.stopCurrent()
        }
    }
}

/**
 * Maps every gift in ZYRO to its matched bundled royalty-free MP3 in `app/src/main/res/raw/`
 * so zero gift animations are silent and every category has a distinct audio identity.
 */
object GiftSfxResolver {
    @RawRes
    fun rawResIdFor(gift: GiftCatalogItem, isZyro: Boolean = false): Int {
        if (isZyro || gift.id.equals(ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID, ignoreCase = true)) {
            return R.raw.sfx_heavy_vip_impact
        }
        val key = "${gift.id} ${gift.name}".lowercase()
        return when {
            "lamborghini" in key -> R.raw.sfx_lambo_v12
            "tiger" in key -> R.raw.sfx_tiger_roar
            "jet" in key || "plane" in key || "rocket" in key || "cruiser" in key || "aurora" in key ->
                R.raw.sfx_jet_flyby
            "firework" in key || "meteor" in key || "spark" in key || "celebrat" in key ->
                R.raw.sfx_fireworks_burst
            gift.coinCost >= 100_000L -> R.raw.sfx_heavy_vip_impact
            gift.coinCost >= 10_000L -> R.raw.sfx_imperial_fanfare
            else -> R.raw.sfx_royal_chime
        }
    }

    fun rawNameFor(gift: GiftCatalogItem): String {
        val key = "${gift.id} ${gift.name}".lowercase()
        return when {
            "lamborghini" in key -> "sfx_lambo_v12"
            "tiger" in key -> "sfx_tiger_roar"
            "jet" in key || "plane" in key || "rocket" in key || "cruiser" in key || "aurora" in key ->
                "sfx_jet_flyby"
            "firework" in key || "meteor" in key || "spark" in key || "celebrat" in key ->
                "sfx_fireworks_burst"
            gift.coinCost >= 100_000L -> "sfx_heavy_vip_impact"
            gift.coinCost >= 10_000L -> "sfx_imperial_fanfare"
            else -> "sfx_royal_chime"
        }
    }

    fun shouldDuckRoomMusic(gift: GiftCatalogItem): Boolean = gift.coinCost >= 10_000L
}

/**
 * Single active gift MediaPlayer coordinator:
 * - Guarantees two gift sounds never overlap (new gift cleanly stops previous).
 * - Fades out smoothly over the final 350ms so audio never cuts abruptly.
 * - Ducks RoomMusicService during big gifts (>= 10,000 G) and restores volume on finish/stop.
 * - Immediately stops & releases when the animation is skipped or the user exits the room.
 */
object GiftAudioPlayer {
    private val lock = Any()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activePlayer: MediaPlayer? = null
    private var activeToken: Long = 0L
    private var activeFadeJob: Job? = null
    private var activeDuckedCtx: Context? = null
    private var tokenCounter: Long = 0L

    fun play(
        context: Context,
        @RawRes rawResId: Int,
        durationMs: Long,
        shouldDuck: Boolean,
        volume: Float = 0.95f
    ): Long {
        val appCtx = context.applicationContext
        if (!GiftSoundPrefs.isSoundEnabled(appCtx)) return 0L
        stopCurrent()

        val token: Long
        synchronized(lock) {
            tokenCounter += 1L
            token = tokenCounter
            activeToken = token
        }

        if (shouldDuck) {
            RoomMusicService.duck(appCtx)
            synchronized(lock) {
                activeDuckedCtx = appCtx
            }
        }

        val clampedVol = volume.coerceIn(0f, 1f)
        val safeDurationMs = durationMs.coerceAtLeast(1_200L)

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(appCtx, Uri.parse("android.resource://${appCtx.packageName}/$rawResId"))
                isLooping = false
                setVolume(clampedVol, clampedVol)
                setOnPreparedListener { player ->
                    val stillActive = synchronized(lock) { activeToken == token && activePlayer === player }
                    if (!stillActive) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    runCatching { player.start() }
                    scheduleFadeOut(token, clampedVol, safeDurationMs, player.duration.toLong())
                }
                setOnCompletionListener { player ->
                    stopIfToken(token, player)
                }
                setOnErrorListener { player, _, _ ->
                    stopIfToken(token, player)
                    true
                }
                prepareAsync()
            }
            synchronized(lock) {
                if (activeToken == token) {
                    activePlayer = mp
                } else {
                    runCatching { mp.release() }
                }
            }
        }.onFailure {
            stopIfToken(token)
        }
        return token
    }

    private fun scheduleFadeOut(token: Long, startVol: Float, maxAnimMs: Long, trackMs: Long) {
        val fadeMs = 350L
        val effectiveEndMs = if (trackMs > 600L) minOf(maxAnimMs, trackMs) else maxAnimMs
        val waitBeforeFade = (effectiveEndMs - fadeMs).coerceAtLeast(250L)

        val job = scope.launch {
            delay(waitBeforeFade)
            val steps = 7
            val stepDelay = fadeMs / steps
            for (step in 1..steps) {
                val player = synchronized(lock) { if (activeToken == token) activePlayer else null } ?: return@launch
                val v = (startVol * (1f - step.toFloat() / steps.toFloat())).coerceAtLeast(0f)
                runCatching { player.setVolume(v, v) }
                delay(stepDelay)
            }
            stopIfToken(token)
        }
        synchronized(lock) {
            if (activeToken == token) {
                activeFadeJob?.cancel()
                activeFadeJob = job
            } else {
                job.cancel()
            }
        }
    }

    fun stopIfToken(token: Long, expectedPlayer: MediaPlayer? = null) {
        if (token == 0L) return
        val toRelease: MediaPlayer?
        val toUnduck: Context?
        val jobToCancel: Job?
        synchronized(lock) {
            if (activeToken != token) return
            if (expectedPlayer != null && activePlayer != null && activePlayer !== expectedPlayer) return
            toRelease = activePlayer
            activePlayer = null
            toUnduck = activeDuckedCtx
            activeDuckedCtx = null
            jobToCancel = activeFadeJob
            activeFadeJob = null
            activeToken = 0L
        }
        jobToCancel?.cancel()
        runCatching { toRelease?.stop() }
        runCatching { toRelease?.release() }
        if (toUnduck != null) RoomMusicService.unduck(toUnduck)
    }

    fun stopCurrent() {
        val toRelease: MediaPlayer?
        val toUnduck: Context?
        val jobToCancel: Job?
        synchronized(lock) {
            toRelease = activePlayer
            activePlayer = null
            toUnduck = activeDuckedCtx
            activeDuckedCtx = null
            jobToCancel = activeFadeJob
            activeFadeJob = null
            activeToken = 0L
        }
        jobToCancel?.cancel()
        runCatching { toRelease?.stop() }
        runCatching { toRelease?.release() }
        if (toUnduck != null) RoomMusicService.unduck(toUnduck)
    }
}

/**
 * Reusable SoundPool manager for bundled gift sound effects in `app/src/main/res/raw/`:
 * - `sfx_royal_chime.mp3`
 * - `sfx_jet_flyby.mp3`
 * - `sfx_fireworks_burst.mp3`
 * - `sfx_lambo_v12.mp3`
 * - `sfx_tiger_roar.mp3`
 * - `sfx_imperial_fanfare.mp3`
 * - `sfx_heavy_vip_impact.mp3`
 */
class GiftSoundPoolPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<String, Int>()
    private val loadedIds = mutableSetOf<Int>()
    private var released = false

    companion object {
        private const val TAG = "GiftSoundPool"
        val RAW_SOUND_NAMES = listOf(
            "sfx_royal_chime",
            "sfx_jet_flyby",
            "sfx_fireworks_burst",
            "sfx_lambo_v12",
            "sfx_tiger_roar",
            "sfx_imperial_fanfare",
            "sfx_heavy_vip_impact"
        )
    }

    init {
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(attrs)
                .build()
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) loadedIds.add(sampleId)
            }
            soundPool = pool
            RAW_SOUND_NAMES.forEach { rawName ->
                val resId = appContext.resources.getIdentifier(rawName, "raw", appContext.packageName)
                if (resId != 0) {
                    val id = pool.load(appContext, resId, 1)
                    if (id > 0) soundIds[rawName] = id
                }
            }
        }.onFailure {
            Log.w(TAG, "SoundPool init failed; using MediaPlayer/ToneGenerator fallback.", it)
        }
    }

    fun playRawOrFallback(rawName: String, volume: Float = 0.85f, enabled: Boolean): Boolean {
        if (!enabled || released || !GiftSoundPrefs.isSoundEnabled(appContext)) return false
        val id = soundIds[rawName]
        val pool = soundPool
        if (id != null && pool != null && id in loadedIds) {
            pool.play(id, volume, volume, 1, 0, 1.0f)
            return true
        }
        return false
    }

    suspend fun playForGift(
        gift: GiftCatalogItem,
        animationLevel: Int,
        soundEnabled: Boolean,
        isComboStep: Boolean
    ) {
        if (!soundEnabled || released || !GiftSoundPrefs.isSoundEnabled(appContext)) return
        val rawName = GiftSfxResolver.rawNameFor(gift)
        val vol = when {
            isComboStep -> 0.65f
            gift.coinCost >= 100_000L -> 1.0f
            gift.coinCost >= 10_000L -> 0.95f
            else -> 0.82f
        }
        if (playRawOrFallback(rawName, vol, soundEnabled)) return

        // Direct fallback via GiftAudioPlayer (plays exact bundled MP3 even before SoundPool finishes decoding)
        val rawResId = GiftSfxResolver.rawResIdFor(gift)
        if (rawResId != 0) {
            withContext(Dispatchers.Main.immediate) {
                GiftAudioPlayer.play(
                    context = appContext,
                    rawResId = rawResId,
                    durationMs = if (isComboStep) 2_000L else ZyroDomainRules.giftDurationMsFor(gift.id, gift.coinCost),
                    shouldDuck = GiftSfxResolver.shouldDuckRoomMusic(gift),
                    volume = vol
                )
            }
            return
        }

        // Last-resort tone fallback
        withContext(Dispatchers.Default) {
            runCatching {
                val toneVol = if (isComboStep) 40 else 65
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, toneVol)
                try {
                    tg.startTone(ToneGenerator.TONE_PROP_ACK, 160)
                    Thread.sleep(200)
                } finally {
                    tg.release()
                }
            }
        }
    }

    fun release() {
        if (released) return
        released = true
        runCatching { soundPool?.release() }
        soundPool = null
        soundIds.clear()
        loadedIds.clear()
    }
}
