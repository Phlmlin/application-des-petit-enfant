package com.example.game

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import java.util.Locale

class SoundAndSpeechManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 65)
    } catch (_: Exception) {
        null
    }

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.language = Locale.FRENCH
                    tts?.setSpeechRate(0.92f)
                    tts?.setPitch(1.06f)
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun playFeedback(kind: String, enabled: Boolean) {
        if (!enabled) return
        try {
            when (kind) {
                "ok" -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
                "no" -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 180)
                else -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
            }
        } catch (_: Exception) {
            // Safe ignore on headless/silent audio outputs
        }
    }

    fun speak(text: String?, bcpLang: String = "fr-FR", enabled: Boolean) {
        if (!enabled || !ttsReady || text.isNullOrBlank()) return
        try {
            val locale = when (bcpLang) {
                "en-US" -> Locale.US
                "es-ES" -> Locale("es", "ES")
                "de-DE" -> Locale.GERMANY
                else -> Locale.FRENCH
            }
            tts?.language = locale
            tts?.stop()
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "academy_prompt")
        } catch (_: Exception) {
            // Safe ignore if TTS engine unavailable
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            toneGenerator?.release()
        } catch (_: Exception) {
        } finally {
            tts = null
            toneGenerator = null
        }
    }
}
