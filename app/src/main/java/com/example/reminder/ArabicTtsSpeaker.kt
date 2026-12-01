package com.example.reminder

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale
import java.util.UUID

object ArabicTtsSpeaker {
    private const val TAG = "ArabicTtsSpeaker"

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var isInitialized = false

    @Volatile
    private var pendingRequest: SpeakRequest? = null

    private data class SpeakRequest(
        val text: String,
        val speechRate: Float,
        val pitch: Float,
        val onStart: (() -> Unit)?,
        val onComplete: (() -> Unit)?
    )

    fun speak(
        context: Context,
        text: String,
        speechRate: Float = 0.92f,
        pitch: Float = 1.0f,
        respectSilentMode: Boolean = true,
        onStart: (() -> Unit)? = null,
        onComplete: (() -> Unit)? = null
    ) {
        if (text.isBlank()) {
            onComplete?.invoke()
            return
        }

        if (respectSilentMode && isDeviceSilentOrVibrate(context)) {
            onComplete?.invoke()
            return
        }

        val appContext = context.applicationContext
        val request = SpeakRequest(
            text = text,
            speechRate = speechRate.coerceIn(0.6f, 1.4f),
            pitch = pitch.coerceIn(0.75f, 1.25f),
            onStart = onStart,
            onComplete = onComplete
        )

        synchronized(this) {
            if (tts != null && isInitialized) {
                executeSpeak(request)
                return
            }

            pendingRequest = request
            if (tts == null) {
                tts = TextToSpeech(appContext) { status ->
                    synchronized(this@ArabicTtsSpeaker) {
                        if (status == TextToSpeech.SUCCESS) {
                            configureEngine(tts)
                            isInitialized = true
                            val next = pendingRequest
                            pendingRequest = null
                            if (next != null) {
                                executeSpeak(next)
                            }
                        } else {
                            Log.w(TAG, "TextToSpeech init failed with status=$status")
                            isInitialized = false
                            val next = pendingRequest
                            pendingRequest = null
                            next?.onComplete?.invoke()
                        }
                    }
                }
            }
        }
    }

    fun stop() {
        synchronized(this) {
            pendingRequest = null
            runCatching { tts?.stop() }
        }
    }

    private fun configureEngine(engine: TextToSpeech?) {
        engine ?: return
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        engine.setAudioAttributes(audioAttributes)

        val arabicLocales = listOf(
            Locale.forLanguageTag("ar-SA"),
            Locale.forLanguageTag("ar-EG"),
            Locale.forLanguageTag("ar")
        )
        for (locale in arabicLocales) {
            val result = engine.setLanguage(locale)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                break
            }
        }
    }

    private fun executeSpeak(request: SpeakRequest) {
        val engine = tts ?: run {
            request.onComplete?.invoke()
            return
        }
        val utteranceId = UUID.randomUUID().toString()
        engine.setSpeechRate(request.speechRate)
        engine.setPitch(request.pitch)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                if (id == utteranceId) request.onStart?.invoke()
            }

            override fun onDone(id: String?) {
                if (id == utteranceId) request.onComplete?.invoke()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                if (id == utteranceId) request.onComplete?.invoke()
            }

            override fun onError(id: String?, errorCode: Int) {
                if (id == utteranceId) request.onComplete?.invoke()
            }
        })

        val res = engine.speak(request.text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (res == TextToSpeech.ERROR) {
            request.onComplete?.invoke()
        }
    }

    private fun isDeviceSilentOrVibrate(context: Context): Boolean {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL
    }
}
