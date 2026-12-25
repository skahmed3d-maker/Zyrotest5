package com.example.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

/**
 * Foreground media playback service so Voice Room music keeps playing when
 * the room is minimized OR when switching to another app.
 *
 * Uses START_NOT_STICKY and implements onTaskRemoved() so swiping the app away
 * from Recents immediately stops music, releases the MediaPlayer, removes the
 * notification, and never restarts automatically.
 */
class RoomMusicService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var currentTitle: String = "ZYRO Voice Room"
    private var currentVolume: Float = currentVolumeSetting

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_LOCAL -> {
                val uriStr = intent.getStringExtra(EXTRA_URI).orEmpty()
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Room Music" }
                currentTitle = title
                if (uriStr.isNotBlank()) {
                    startForegroundSafely(buildNotification(title, isPlaying = true))
                    playLocalInternal(Uri.parse(uriStr))
                }
            }
            ACTION_PLAY_STREAM -> {
                val url = intent.getStringExtra(EXTRA_URL).orEmpty()
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Live Stream" }
                currentTitle = title
                if (url.isNotBlank()) {
                    startForegroundSafely(buildNotification(title, isPlaying = true))
                    playStreamInternal(url)
                }
            }
            ACTION_SET_VOLUME -> {
                val vol = intent.getFloatExtra(EXTRA_VOLUME, currentVolumeSetting).coerceIn(0f, 1f)
                currentVolume = vol
                currentVolumeSetting = vol
                applyEffectiveVolume()
            }
            ACTION_DUCK -> {
                val target = if (duckDepth > 0) (currentVolume * DUCK_FACTOR) else currentVolume
                runCatching { mediaPlayer?.setVolume(target, target) }
            }
            ACTION_UNDUCK -> {
                applyEffectiveVolume()
            }
            ACTION_PAUSE -> {
                runCatching { if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause() }
                isPlayingState = false
                updateNotification(currentTitle, isPlaying = false)
            }
            ACTION_RESUME -> {
                runCatching { mediaPlayer?.start() }
                isPlayingState = mediaPlayer?.isPlaying == true
                updateNotification(currentTitle, isPlaying = isPlayingState)
            }
            ACTION_STOP -> {
                stopPlaybackAndService()
            }
        }
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        stopPlaybackAndService()
        super.onTaskRemoved(rootIntent)
    }

    private fun startForegroundSafely(notification: Notification) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIF_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIF_ID, notification)
            }
            isRunning = true
        }
    }

    private fun playLocalInternal(uri: Uri) {
        releasePlayer()
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(this@RoomMusicService, uri)
                isLooping = !autoAdvanceEnabled
                setOnCompletionListener {
                    isPlayingState = false
                    if (autoAdvanceEnabled) {
                        onTrackCompleted?.invoke()
                    }
                }
                setOnPreparedListener {
                    applyEffectiveVolume(it)
                    it.start()
                    isPlayingState = true
                    updateNotification(currentTitle, isPlaying = true)
                }
                setOnErrorListener { _, _, _ ->
                    isPlayingState = false
                    updateNotification("Audio error — tap to reopen", isPlaying = false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            activeUriOrUrl = uri.toString()
            activeTitle = currentTitle
            isLocalPlayback = true
        }.onFailure {
            isPlayingState = false
        }
    }

    private fun playStreamInternal(url: String) {
        // Avoid restarting the exact same active stream unnecessarily
        if (activeUriOrUrl == url && mediaPlayer != null) {
            runCatching {
                applyEffectiveVolume()
                if (mediaPlayer?.isPlaying == false) {
                    mediaPlayer?.start()
                }
                isPlayingState = true
                updateNotification(currentTitle, isPlaying = true)
            }
            return
        }
        releasePlayer()
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                isLooping = !autoAdvanceEnabled
                setOnCompletionListener {
                    isPlayingState = false
                    if (autoAdvanceEnabled) {
                        onTrackCompleted?.invoke()
                    }
                }
                setOnPreparedListener {
                    applyEffectiveVolume(it)
                    it.start()
                    isPlayingState = true
                    updateNotification(currentTitle, isPlaying = true)
                }
                setOnErrorListener { _, _, _ ->
                    isPlayingState = false
                    updateNotification("Stream unavailable", isPlaying = false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            activeUriOrUrl = url
            activeTitle = currentTitle
            isLocalPlayback = false
        }.onFailure {
            isPlayingState = false
        }
    }

    private fun applyEffectiveVolume(player: MediaPlayer? = mediaPlayer) {
        val factor = if (duckDepth > 0) DUCK_FACTOR else 1f
        val target = (currentVolume * factor).coerceIn(0f, 1f)
        runCatching { player?.setVolume(target, target) }
    }

    private fun releasePlayer() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun stopPlaybackAndService() {
        releasePlayer()
        isPlayingState = false
        isLocalPlayback = false
        isRunning = false
        activeUriOrUrl = ""
        activeTitle = ""
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching { nm?.cancel(NOTIF_ID) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "ZYRO Voice Room Audio",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps voice room music active while minimized or in background."
                    setShowBadge(false)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun updateNotification(title: String, isPlaying: Boolean) {
        if (!isRunning) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { nm.notify(NOTIF_ID, buildNotification(title, isPlaying)) }
    }

    private fun buildNotification(title: String, isPlaying: Boolean): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(VoiceRoomForegroundService.EXTRA_REOPEN_ROOM, true)
        }
        val contentPi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, RoomMusicService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("In Voice Room · ${if (isPlaying) "Playing" else "Paused"}")
            .setContentText(title)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPi)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopPi)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    override fun onDestroy() {
        releasePlayer()
        isPlayingState = false
        isLocalPlayback = false
        isRunning = false
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching { nm?.cancel(NOTIF_ID) }
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "zyro_room_music_channel"
        private const val NOTIF_ID = 4207

        const val ACTION_PLAY_LOCAL = "com.aistudio.zyro.ACTION_PLAY_LOCAL"
        const val ACTION_PLAY_STREAM = "com.aistudio.zyro.ACTION_PLAY_STREAM"
        const val ACTION_SET_VOLUME = "com.aistudio.zyro.ACTION_SET_VOLUME"
        const val ACTION_DUCK = "com.aistudio.zyro.ACTION_DUCK"
        const val ACTION_UNDUCK = "com.aistudio.zyro.ACTION_UNDUCK"
        const val ACTION_PAUSE = "com.aistudio.zyro.ACTION_PAUSE"
        const val ACTION_RESUME = "com.aistudio.zyro.ACTION_RESUME"
        const val ACTION_STOP = "com.aistudio.zyro.ACTION_STOP"
        private const val DUCK_FACTOR = 0.22f

        const val EXTRA_URI = "extra_uri"
        const val EXTRA_URL = "extra_url"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_VOLUME = "extra_volume"

        @Volatile var isPlayingState: Boolean = false
        @Volatile var isLocalPlayback: Boolean = false
        @Volatile var isRunning: Boolean = false
        @Volatile var activeTitle: String = ""
        @Volatile var activeUriOrUrl: String = ""
        @Volatile var currentVolumeSetting: Float = 0.85f
        @Volatile var autoAdvanceEnabled: Boolean = true
        @Volatile var onTrackCompleted: (() -> Unit)? = null
        @Volatile private var duckDepth: Int = 0

        fun playLocal(context: Context, uri: Uri, title: String) {
            val intent = Intent(context.applicationContext, RoomMusicService::class.java).apply {
                action = ACTION_PLAY_LOCAL
                putExtra(EXTRA_URI, uri.toString())
                putExtra(EXTRA_TITLE, title)
            }
            startServiceCompat(context.applicationContext, intent)
        }

        fun playStream(context: Context, url: String, title: String) {
            val intent = Intent(context.applicationContext, RoomMusicService::class.java).apply {
                action = ACTION_PLAY_STREAM
                putExtra(EXTRA_URL, url)
                putExtra(EXTRA_TITLE, title)
            }
            startServiceCompat(context.applicationContext, intent)
        }

        fun setVolume(context: Context, volume: Float) {
            val clamped = volume.coerceIn(0f, 1f)
            currentVolumeSetting = clamped
            if (!isRunning) return
            runCatching {
                context.applicationContext.startService(
                    Intent(context.applicationContext, RoomMusicService::class.java).apply {
                        action = ACTION_SET_VOLUME
                        putExtra(EXTRA_VOLUME, clamped)
                    }
                )
            }
        }

        fun duck(context: Context) {
            synchronized(this) {
                duckDepth += 1
            }
            if (!isRunning) return
            runCatching {
                context.applicationContext.startService(
                    Intent(context.applicationContext, RoomMusicService::class.java).apply {
                        action = ACTION_DUCK
                    }
                )
            }
        }

        fun unduck(context: Context) {
            synchronized(this) {
                duckDepth = (duckDepth - 1).coerceAtLeast(0)
            }
            if (!isRunning) return
            runCatching {
                context.applicationContext.startService(
                    Intent(context.applicationContext, RoomMusicService::class.java).apply {
                        action = ACTION_UNDUCK
                    }
                )
            }
        }

        fun pause(context: Context) {
            if (!isRunning) return
            runCatching {
                context.applicationContext.startService(
                    Intent(context.applicationContext, RoomMusicService::class.java).apply { action = ACTION_PAUSE }
                )
            }
        }

        fun resume(context: Context) {
            if (!isRunning) return
            runCatching {
                context.applicationContext.startService(
                    Intent(context.applicationContext, RoomMusicService::class.java).apply { action = ACTION_RESUME }
                )
            }
        }

        fun stop(context: Context) {
            val appCtx = context.applicationContext
            isPlayingState = false
            isLocalPlayback = false
            activeUriOrUrl = ""
            activeTitle = ""
            synchronized(this) { duckDepth = 0 }
            val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            runCatching { nm?.cancel(NOTIF_ID) }
            if (isRunning) {
                isRunning = false
                runCatching {
                    appCtx.stopService(Intent(appCtx, RoomMusicService::class.java))
                }
            }
        }

        private fun startServiceCompat(context: Context, intent: Intent) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }
    }
}
