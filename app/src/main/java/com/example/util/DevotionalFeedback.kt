package com.example.util

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class DevotionalFeedback(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRate = 0.9f

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeUtteranceTag = MutableStateFlow<String?>(null)
    val activeUtteranceTag: StateFlow<String?> = _activeUtteranceTag.asStateFlow()

    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 55)
    } catch (_: Exception) {
        null
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                tts?.setSpeechRate(speechRate)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _activeUtteranceTag.value = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _activeUtteranceTag.value = null
                    }
                })
            }
        }
    }

    fun updateSpeechRate(rate: Float) {
        speechRate = rate.coerceIn(0.6f, 1.4f)
        tts?.setSpeechRate(speechRate)
    }

    fun speak(text: String, tag: String = "default", preferHindi: Boolean = false) {
        if (!ttsReady) return
        if (_isSpeaking.value && _activeUtteranceTag.value == tag) {
            stopSpeaking()
            return
        }
        val locale = if (preferHindi) Locale("hi", "IN") else Locale("en", "IN")
        val availability = tts?.isLanguageAvailable(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (availability >= TextToSpeech.LANG_AVAILABLE) {
            tts?.language = locale
        } else {
            tts?.language = Locale.US
        }
        tts?.setSpeechRate(speechRate)
        _activeUtteranceTag.value = tag
        _isSpeaking.value = true
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
        _activeUtteranceTag.value = null
    }

    fun playBeadTick(isMalaComplete: Boolean = false) {
        try {
            if (isMalaComplete) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 220)
            } else {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 45)
            }
        } catch (_: Exception) {
            // Audio device unavailable in headless environment
        }
    }

    fun vibrateBead(isMalaComplete: Boolean = false) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            val duration = if (isMalaComplete) 140L else 28L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = if (isMalaComplete) 210 else 110
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amp))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        } catch (_: Exception) {
            // Vibrator unavailable
        }
    }

    fun shareText(title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            toneGenerator?.release()
        } catch (_: Exception) {
            // Ignore release errors
        }
    }
}
