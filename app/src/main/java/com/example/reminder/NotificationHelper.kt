package com.example.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.db.ReminderAudioMode

object NotificationHelper {
    const val CHANNEL_HIGH_ID = "dhikr_reminders_high_v2"
    const val CHANNEL_GENTLE_ID = "dhikr_reminders_gentle_v2"

    const val ACTION_MARK_DONE = "com.example.action.MARK_DHIKR_DONE"
    const val ACTION_SPEAK_AGAIN = "com.example.action.SPEAK_DHIKR_AGAIN"
    const val ACTION_STOP_AUDIO = "com.example.action.STOP_DHIKR_AUDIO"

    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_DHIKR_TEXT = "extra_dhikr_text"
    const val EXTRA_AUDIO_MODE = "extra_audio_mode"
    const val EXTRA_AUDIO_PATH = "extra_audio_path"
    const val EXTRA_OPEN_TAB = "extra_open_tab"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val highChannel = NotificationChannel(
            CHANNEL_HIGH_ID,
            context.getString(R.string.channel_high_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_high_desc)
            setSound(null, null) // Audio handled cleanly by DhikrAudioPlayer (custom MP3 or TTS)
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 100L, 60L, 100L)
            setShowBadge(true)
        }

        val gentleChannel = NotificationChannel(
            CHANNEL_GENTLE_ID,
            context.getString(R.string.channel_gentle_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.channel_gentle_desc)
            setSound(null, null)
            enableVibration(false)
        }

        manager.createNotificationChannel(highChannel)
        manager.createNotificationChannel(gentleChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showDhikrNotification(
        context: Context,
        notificationId: Int,
        title: String,
        dhikrText: String,
        highPriority: Boolean,
        vibrate: Boolean,
        showQuickDone: Boolean,
        audioMode: ReminderAudioMode = ReminderAudioMode.ARABIC_TTS,
        customAudioPath: String? = null,
        openTab: Int = 1
    ) {
        createChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, openTab)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (highPriority) CHANNEL_HIGH_ID else CHANNEL_GENTLE_ID
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_dhikr)
            .setContentTitle(title)
            .setContentText(dhikrText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(dhikrText))
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(
                if (highPriority) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT
            )

        if (showQuickDone) {
            val doneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_MARK_DONE
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            }
            val donePending = PendingIntent.getBroadcast(
                context,
                notificationId * 10 + 1,
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                0,
                context.getString(R.string.notif_action_done),
                donePending
            )
        }

        if (audioMode != ReminderAudioMode.SILENT_TEXT) {
            val replayIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_SPEAK_AGAIN
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                putExtra(EXTRA_DHIKR_TEXT, dhikrText)
                putExtra(EXTRA_AUDIO_MODE, audioMode.name)
                putExtra(EXTRA_AUDIO_PATH, customAudioPath)
            }
            val replayPending = PendingIntent.getBroadcast(
                context,
                notificationId * 10 + 2,
                replayIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                0,
                context.getString(R.string.notif_action_speak),
                replayPending
            )

            val stopIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_STOP_AUDIO
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            }
            val stopPending = PendingIntent.getBroadcast(
                context,
                notificationId * 10 + 3,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                0,
                context.getString(R.string.notif_action_stop),
                stopPending
            )
        }

        if (vibrate) {
            triggerGentleVibration(context)
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }

    fun cancelNotification(context: Context, notificationId: Int) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(notificationId)
        }
    }

    private fun triggerGentleVibration(context: Context) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 90L, 60L, 90L), -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(120L)
            }
        }
    }
}
