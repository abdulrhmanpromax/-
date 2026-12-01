package com.example.reminder

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.util.Log
import com.example.data.db.ReminderAudioMode
import com.example.data.prefs.UserPreferences
import java.io.File

object DhikrAudioPlayer {
    private const val TAG = "DhikrAudioPlayer"

    @Volatile
    private var mediaPlayer: MediaPlayer? = null

    @Volatile
    private var activeRingtone: Ringtone? = null

    fun playReminderAudio(
        context: Context,
        mode: ReminderAudioMode,
        customAudioPath: String?,
        dhikrText: String,
        prefs: UserPreferences,
        isExplicitUserPreview: Boolean = false,
        onComplete: (() -> Unit)? = null
    ) {
        stopAll()

        if (!isExplicitUserPreview && prefs.respectSilentMode && isDeviceSilentOrVibrate(context)) {
            onComplete?.invoke()
            return
        }

        when (mode) {
            ReminderAudioMode.SILENT_TEXT -> {
                onComplete?.invoke()
            }

            ReminderAudioMode.CUSTOM_FILE -> {
                val effectivePath = when {
                    CustomAudioManager.exists(customAudioPath) -> customAudioPath
                    CustomAudioManager.exists(prefs.defaultCustomAudioPath) -> prefs.defaultCustomAudioPath
                    else -> null
                }
                if (effectivePath != null) {
                    playLocalAudioFile(
                        context = context,
                        filePath = effectivePath,
                        isPreview = isExplicitUserPreview,
                        onComplete = onComplete
                    )
                } else {
                    // Graceful fallback to Arabic TTS if file is missing
                    ArabicTtsSpeaker.speak(
                        context = context,
                        text = dhikrText,
                        speechRate = prefs.ttsSpeechRate,
                        pitch = prefs.ttsPitch,
                        respectSilentMode = !isExplicitUserPreview && prefs.respectSilentMode,
                        onComplete = onComplete
                    )
                }
            }

            ReminderAudioMode.ARABIC_TTS -> {
                ArabicTtsSpeaker.speak(
                    context = context,
                    text = dhikrText,
                    speechRate = prefs.ttsSpeechRate,
                    pitch = prefs.ttsPitch,
                    respectSilentMode = !isExplicitUserPreview && prefs.respectSilentMode,
                    onComplete = onComplete
                )
            }

            ReminderAudioMode.GENTLE_CHIME -> {
                playGentleChime(context, onComplete)
            }
        }
    }

    fun playLocalAudioFile(
        context: Context,
        filePath: String,
        isPreview: Boolean = true,
        onComplete: (() -> Unit)? = null
    ) {
        stopAll()
        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) {
            onComplete?.invoke()
            return
        }

        runCatching {
            val player = MediaPlayer()
            val usage = if (isPreview) AudioAttributes.USAGE_MEDIA else AudioAttributes.USAGE_NOTIFICATION
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(usage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            player.setDataSource(file.absolutePath)
            player.setOnCompletionListener { mp ->
                runCatching { mp.release() }
                if (mediaPlayer === mp) mediaPlayer = null
                onComplete?.invoke()
            }
            player.setOnErrorListener { mp, what, extra ->
                Log.w(TAG, "MediaPlayer error what=$what extra=$extra")
                runCatching { mp.release() }
                if (mediaPlayer === mp) mediaPlayer = null
                onComplete?.invoke()
                true
            }
            player.prepare()
            mediaPlayer = player
            player.start()
        }.onFailure { err ->
            Log.w(TAG, "Failed playing local audio: ${err.message}")
            stopAll()
            onComplete?.invoke()
        }
    }

    private fun playGentleChime(context: Context, onComplete: (() -> Unit)?) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)
            activeRingtone = ringtone
            ringtone?.play()
        }
        onComplete?.invoke()
    }

    fun stopAll() {
        ArabicTtsSpeaker.stop()
        synchronized(this) {
            runCatching {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
            }
            mediaPlayer = null

            runCatching {
                activeRingtone?.stop()
            }
            activeRingtone = null
        }
    }

    private fun isDeviceSilentOrVibrate(context: Context): Boolean {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL
    }
}
