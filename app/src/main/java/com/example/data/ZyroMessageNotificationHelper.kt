package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class InAppDmAlert(
    val convId: String,
    val senderUid: String,
    val senderName: String,
    val senderEmoji: String,
    val senderDpUri: String,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis()
)

object ZyroMessageNotificationHelper {
    const val CHANNEL_ID = "zyro_dm_messages"
    const val CHANNEL_NAME = "ZYRO Messages"
    const val EXTRA_OPEN_CONV_ID = "zyro_extra_open_conv_id"

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Direct message notifications from friends in ZYRO"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
                setSound(soundUri, audioAttrs)
            }
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Posts a clean WePlay/WhatsApp-style Android notification when the app is backgrounded.
     * Tapping opens MainActivity straight to the sender's conversation.
     */
    fun showBackgroundDmNotification(
        context: Context,
        convId: String,
        senderName: String,
        messageText: String
    ) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_CONV_ID, convId)
        }
        val notifId = (convId.hashCode() and 0x7FFFFFFF).coerceAtLeast(1001)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val cleanName = senderName.ifBlank { "ZYRO Friend" }
        val cleanBody = messageText.ifBlank { "Sent you a message" }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(cleanName)
            .setContentText(cleanBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE or NotificationCompat.DEFAULT_LIGHTS)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    /**
     * Plays a crisp, louder double-chime notification sound when a DM arrives while the user is
     * active inside the app (e.g., sitting inside a Voice Room).
     */
    fun playLoudInAppDmChime(context: Context) {
        CoroutineScope(Dispatchers.Default).launch {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 92)
                try {
                    tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 170)
                    delay(180L)
                    tone.startTone(ToneGenerator.TONE_PROP_ACK, 210)
                    delay(260L)
                } finally {
                    tone.release()
                }
            }.onFailure {
                runCatching {
                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    RingtoneManager.getRingtone(context.applicationContext, uri)?.play()
                }
            }
        }
    }
}
