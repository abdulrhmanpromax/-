package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.DhikrApplication
import com.example.data.db.BuiltInReminderKeys
import com.example.data.db.ReminderAudioMode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as DhikrApplication
        val reminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1)

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val prefs = app.preferencesRepository.getCurrentPreferences()
                val reminder = app.database.customReminderDao().getById(reminderId)

                if (reminder != null && reminder.isEnabled) {
                    val nextTrigger = app.reminderScheduler.scheduleCustomReminder(reminder)
                    app.database.customReminderDao().updateNextTrigger(reminder.id, nextTrigger)

                    if (prefs.notificationsMasterEnabled && !ReminderTimeUtils.isInQuietHours(prefs)) {
                        val mode = reminder.resolvedAudioMode
                        val targetTab = when (reminder.systemKey) {
                            BuiltInReminderKeys.MORNING,
                            BuiltInReminderKeys.EVENING,
                            BuiltInReminderKeys.SLEEP -> 1
                            BuiltInReminderKeys.SALAWAT,
                            BuiltInReminderKeys.FRIDAY -> 0
                            else -> 2
                        }

                        NotificationHelper.showDhikrNotification(
                            context = context,
                            notificationId = 10000 + reminder.id,
                            title = reminder.title.ifBlank { "ذَكِّر" },
                            dhikrText = reminder.dhikrText,
                            highPriority = reminder.highPriority && prefs.defaultHeadsUp,
                            vibrate = reminder.vibrate && prefs.defaultVibrate,
                            showQuickDone = prefs.showQuickDoneAction,
                            audioMode = mode,
                            customAudioPath = reminder.customAudioPath,
                            openTab = targetTab
                        )
                        playAndAwait(
                            context = context,
                            mode = mode,
                            customAudioPath = reminder.customAudioPath,
                            dhikrText = reminder.dhikrText,
                            prefs = prefs
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun playAndAwait(
        context: Context,
        mode: ReminderAudioMode,
        customAudioPath: String?,
        dhikrText: String,
        prefs: com.example.data.prefs.UserPreferences
    ) {
        if (mode == ReminderAudioMode.SILENT_TEXT) return
        val done = CompletableDeferred<Unit>()
        DhikrAudioPlayer.playReminderAudio(
            context = context,
            mode = mode,
            customAudioPath = customAudioPath,
            dhikrText = dhikrText,
            prefs = prefs,
            isExplicitUserPreview = false,
            onComplete = { done.complete(Unit) }
        )
        withTimeoutOrNull(18_000L) {
            done.await()
        }
    }
}

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as DhikrApplication
        val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, -1)

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    NotificationHelper.ACTION_MARK_DONE -> {
                        DhikrAudioPlayer.stopAll()
                        app.dhikrRepository.recordPeriodicCompletion()
                        if (notificationId != -1) {
                            NotificationHelper.cancelNotification(context, notificationId)
                        }
                    }

                    NotificationHelper.ACTION_STOP_AUDIO -> {
                        DhikrAudioPlayer.stopAll()
                    }

                    NotificationHelper.ACTION_SPEAK_AGAIN -> {
                        val text = intent.getStringExtra(NotificationHelper.EXTRA_DHIKR_TEXT).orEmpty()
                        val modeName = intent.getStringExtra(NotificationHelper.EXTRA_AUDIO_MODE)
                        val mode = modeName?.let { runCatching { ReminderAudioMode.valueOf(it) }.getOrNull() }
                            ?: ReminderAudioMode.ARABIC_TTS
                        val audioPath = intent.getStringExtra(NotificationHelper.EXTRA_AUDIO_PATH)
                        val prefs = app.preferencesRepository.getCurrentPreferences()

                        val done = CompletableDeferred<Unit>()
                        DhikrAudioPlayer.playReminderAudio(
                            context = context,
                            mode = mode,
                            customAudioPath = audioPath,
                            dhikrText = text,
                            prefs = prefs,
                            isExplicitUserPreview = true,
                            onComplete = { done.complete(Unit) }
                        )
                        withTimeoutOrNull(18_000L) { done.await() }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val pendingResult = goAsync()
        val app = context.applicationContext as DhikrApplication

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                app.dhikrRepository.rescheduleAllEnabledReminders()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
