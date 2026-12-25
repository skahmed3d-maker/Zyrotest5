package com.example.data

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground Service keeping the ZYRO Voice Room live when minimized,
 * when switching to other apps, or when the device screen is locked.
 *
 * Displays a persistent notification with the room name plus
 * Mic On/Off and Leave controls. Tapping the notification reopens the room.
 */
class VoiceRoomForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val manager = ZyroLiveKitManager.getInstance(this)
        when (intent?.action) {
            ACTION_TOGGLE_MIC -> {
                val hasMicPerm = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                val nextMic = if (hasMicPerm) !manager.micEnabled.value else false
                serviceScope.launch {
                    manager.setMicrophoneEnabled(nextMic)
                    updateNotification(manager)
                }
                return START_NOT_STICKY
            }
            ACTION_LEAVE -> {
                manager.requestLeaveFromNotification()
                manager.disconnect()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_REFRESH -> {
                updateNotification(manager)
                return START_NOT_STICKY
            }
            ACTION_STOP -> {
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val roomTitle = intent?.getStringExtra(EXTRA_ROOM_TITLE).orEmpty()
        if (roomTitle.isNotBlank()) {
            manager.updateRoomTitle(roomTitle)
        }
        val notification = buildNotification(manager)
        val started = startForegroundSafely(notification)
        if (!started) {
            stopSelf()
            return START_NOT_STICKY
        }
        isRunning = true
        return START_NOT_STICKY
    }

    private fun startForegroundSafely(notification: Notification): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val hasMicPerm = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && hasMicPerm) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE or ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                } else {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                }
                startForeground(NOTIFICATION_ID, notification, fgsType)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            true
        } catch (_: SecurityException) {
            // Fallback to mediaPlayback only if microphone FGS is denied by OS state
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                    true
                } else {
                    false
                }
            } catch (_: Exception) {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun updateNotification(manager: ZyroLiveKitManager) {
        if (!isRunning) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { nm.notify(NOTIFICATION_ID, buildNotification(manager)) }
    }

    private fun buildNotification(manager: ZyroLiveKitManager): Notification {
        val roomTitle = manager.currentRoomTitle().ifBlank { "ZYRO Voice Room" }
        val micOn = manager.micEnabled.value
        val hqLabel = if (manager.highQualityAudio.value) " · HQ Media" else ""
        val statusText = if (micOn) "Mic ON$hqLabel · Tap to return to room" else "Muted$hqLabel · Tap to return to room"

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_REOPEN_ROOM, true)
        }
        val openPending = PendingIntent.getActivity(
            this,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleMicIntent = Intent(this, VoiceRoomForegroundService::class.java).apply {
            action = ACTION_TOGGLE_MIC
        }
        val toggleMicPending = PendingIntent.getService(
            this,
            101,
            toggleMicIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val leaveIntent = Intent(this, VoiceRoomForegroundService::class.java).apply {
            action = ACTION_LEAVE
        }
        val leavePending = PendingIntent.getService(
            this,
            102,
            leaveIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val micActionLabel = if (micOn) "Mic Off" else "Mic On"
        val micIcon = if (micOn) android.R.drawable.ic_btn_speak_now else android.R.drawable.ic_lock_silent_mode

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(roomTitle)
            .setContentText(statusText)
            .setContentIntent(openPending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(micIcon, micActionLabel, toggleMicPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Leave", leavePending)
            .build()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "ZYRO Voice Room",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps your voice room running in the background with Mic and Leave controls."
                    setShowBadge(false)
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        RoomMusicService.stop(this)
        val manager = ZyroLiveKitManager.getInstance(this)
        manager.requestLeaveFromNotification()
        manager.disconnect()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching { nm?.cancel(NOTIFICATION_ID) }
        stopForegroundCompat()
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        isRunning = false
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching { nm?.cancel(NOTIFICATION_ID) }
        stopForegroundCompat()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "zyro_voice_room_channel"
        private const val NOTIFICATION_ID = 4088
        const val EXTRA_ROOM_TITLE = "extra_room_title"
        const val EXTRA_REOPEN_ROOM = "extra_reopen_room"

        private const val ACTION_START = "com.example.voice.ACTION_START"
        private const val ACTION_TOGGLE_MIC = "com.example.voice.ACTION_TOGGLE_MIC"
        private const val ACTION_LEAVE = "com.example.voice.ACTION_LEAVE"
        private const val ACTION_REFRESH = "com.example.voice.ACTION_REFRESH"
        private const val ACTION_STOP = "com.example.voice.ACTION_STOP"

        @Volatile
        private var isRunning: Boolean = false

        fun start(context: Context, roomTitle: String) {
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, VoiceRoomForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_ROOM_TITLE, roomTitle)
            }
            runCatching {
                ContextCompat.startForegroundService(appCtx, intent)
            }
        }

        fun refreshNotificationIfRunning(context: Context) {
            if (!isRunning) return
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, VoiceRoomForegroundService::class.java).apply {
                action = ACTION_REFRESH
            }
            runCatching { appCtx.startService(intent) }
        }

        fun stop(context: Context) {
            if (!isRunning) return
            val appCtx = context.applicationContext
            isRunning = false
            runCatching {
                appCtx.stopService(Intent(appCtx, VoiceRoomForegroundService::class.java))
            }
        }
    }
}
