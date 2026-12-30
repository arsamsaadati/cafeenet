package com.example.core

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class PersianTtsHelper(
    context: Context,
    private val onReadyChanged: (Boolean) -> Unit = {},
) {
    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var hasPersianVoice: Boolean = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("fa", "IR"))
                hasPersianVoice = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                if (!hasPersianVoice) {
                    tts?.setLanguage(Locale.getDefault())
                }
                tts?.setSpeechRate(0.92f)
                isReady = true
                onReadyChanged(true)
            } else {
                isReady = false
                onReadyChanged(false)
            }
        }
    }

    fun speak(text: String): Boolean {
        val engine = tts ?: return false
        if (!isReady) return false
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "arsam_tts_${System.currentTimeMillis()}")
        return true
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isReady = false
    }

    fun isPersianSupported(): Boolean = hasPersianVoice
}
