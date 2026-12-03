package com.simats.enhancedcyclecareai.speech

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.simats.enhancedcyclecareai.domain.guidance.LanguageCatalog
import java.util.Locale

class TextToSpeechManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var currentlySpeakingMessageId: String? = null
    private var stateChangeCallback: ((String?, Boolean) -> Unit)? = null

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        currentlySpeakingMessageId = utteranceId
                        stateChangeCallback?.invoke(utteranceId, true)
                    }

                    override fun onDone(utteranceId: String?) {
                        if (currentlySpeakingMessageId == utteranceId) {
                            currentlySpeakingMessageId = null
                        }
                        stateChangeCallback?.invoke(utteranceId, false)
                    }

                    override fun onError(utteranceId: String?) {
                        if (currentlySpeakingMessageId == utteranceId) {
                            currentlySpeakingMessageId = null
                        }
                        stateChangeCallback?.invoke(utteranceId, false)
                    }
                })
            }
        }
    }

    fun isSpeakingMessage(messageId: String): Boolean {
        return currentlySpeakingMessageId == messageId && (tts?.isSpeaking == true)
    }

    fun getCurrentlySpeakingId(): String? = currentlySpeakingMessageId

    fun setCallback(callback: (String?, Boolean) -> Unit) {
        stateChangeCallback = callback
    }

    fun speak(
        messageId: String,
        text: String,
        languageCode: String,
        onUnavailable: (String) -> Unit = {}
    ) {
        // If clicking the same message that is already speaking, toggle stop
        if (currentlySpeakingMessageId == messageId && tts?.isSpeaking == true) {
            stop()
            return
        }

        stop()

        if (!isInitialized || tts == null) {
            onUnavailable("Speech synthesizer is initializing. Please tap again in a moment.")
            return
        }

        val appLanguage = LanguageCatalog.findByCode(languageCode)
        val locale = appLanguage.locale

        val availability = tts?.isLanguageAvailable(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (availability == TextToSpeech.LANG_NOT_SUPPORTED || availability == TextToSpeech.LANG_MISSING_DATA) {
            // Fallback to English or report
            val defaultAvail = tts?.isLanguageAvailable(Locale.US)
            if (defaultAvail != TextToSpeech.LANG_NOT_SUPPORTED && defaultAvail != TextToSpeech.LANG_MISSING_DATA) {
                tts?.language = Locale.US
            } else {
                onUnavailable("Voice output for ${appLanguage.displayName} is not installed on this device.")
                return
            }
        } else {
            tts?.language = locale
        }

        // Clean markdown symbols (** and # and bullets) for smooth speech playback
        val cleanSpeechText = cleanTextForSpeech(text)

        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, messageId)
        }

        currentlySpeakingMessageId = messageId
        tts?.speak(cleanSpeechText, TextToSpeech.QUEUE_FLUSH, params, messageId)
    }

    fun stop() {
        try {
            if (tts?.isSpeaking == true) {
                tts?.stop()
            }
        } catch (_: Exception) {}
        val previousId = currentlySpeakingMessageId
        currentlySpeakingMessageId = null
        if (previousId != null) {
            stateChangeCallback?.invoke(previousId, false)
        }
    }

    fun shutdown() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
        isInitialized = false
    }

    private fun cleanTextForSpeech(input: String): String {
        return input
            .replace("**", "")
            .replace("•", "")
            .replace(Regex("[🍲⏱🥗👩‍🍳✨🌸🌿🌺⚡💧🌙📝🔄💡🔍🌱🧘‍♀️]"), "")
            .replace("\n\n", ". ")
            .replace("\n", ". ")
            .trim()
    }
}
