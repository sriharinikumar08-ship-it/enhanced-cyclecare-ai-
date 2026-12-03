package com.simats.enhancedcyclecareai.speech

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

sealed interface SpeechRecognitionState {
    data object Idle : SpeechRecognitionState
    data object Initializing : SpeechRecognitionState
    data class Listening(val languageTag: String) : SpeechRecognitionState
    data object Processing : SpeechRecognitionState
    data class Error(val message: String, val errorCode: Int) : SpeechRecognitionState
}

/**
 * Robust, high-accuracy multilingual speech recognition manager.
 *
 * Accuracy & Lifecycle Enhancements:
 * 1. Enables real-time partial results streaming for live visual feedback.
 * 2. Extended silence thresholds (3.0s complete, 2.5s possibly complete) to prevent premature cutoffs during natural pauses.
 * 3. Multi-candidate hypothesis evaluation (requesting 5 candidates) with confidence scoring.
 * 4. Distinct 'Processing' state onEndOfSpeech() so recognition is not cancelled before final hypotheses arrive.
 * 5. Partial result fallback: If a session ends abruptly, rescues the latest partial hypothesis so spoken sentences are never lost.
 * 6. Explicit component resolution prioritizing Google Speech Services over low-fidelity OEM fallbacks.
 * 7. Clean capitalization and Unicode punctuation preservation.
 */
class SpeechRecognitionManager(private val context: Context) {

    private var speechRecognizer: SpeechRecognizer? = null
    var currentState: SpeechRecognitionState = SpeechRecognitionState.Idle
        private set

    private var lastPartialHypothesis: String = ""
    private var isSessionActive = false

    fun isAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    /**
     * Checks if on-device speech recognition is available (Android 12+ / API 31+).
     */
    fun isOnDeviceAvailable(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
    }

    /**
     * Resolves Google Speech Services component if available on the device for highest accuracy.
     */
    private fun getPreferredGoogleComponent(): ComponentName? {
        val googlePkg = "com.google.android.apps.speechservices"
        val pm = context.packageManager
        val intent = Intent("android.speech.RecognitionService")
        val services = pm.queryIntentServices(intent, 0)
        for (info in services) {
            if (info.serviceInfo.packageName == googlePkg) {
                return ComponentName(info.serviceInfo.packageName, info.serviceInfo.name)
            }
        }
        return null
    }

    fun startListening(
        languageTag: String,
        onPartialResult: (String) -> Unit = {},
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
        onStateChanged: (SpeechRecognitionState) -> Unit
    ) {
        cancelListening()

        if (!isAvailable()) {
            val err = "Speech recognition is not available on this device."
            currentState = SpeechRecognitionState.Error(err, -1)
            onStateChanged(currentState)
            onError(err)
            return
        }

        lastPartialHypothesis = ""
        isSessionActive = true
        currentState = SpeechRecognitionState.Initializing
        onStateChanged(currentState)

        try {
            val googleComponent = getPreferredGoogleComponent()
            speechRecognizer = if (googleComponent != null) {
                SpeechRecognizer.createSpeechRecognizer(context, googleComponent)
            } else {
                SpeechRecognizer.createSpeechRecognizer(context)
            }

            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (!isSessionActive) return
                    currentState = SpeechRecognitionState.Listening(languageTag)
                    onStateChanged(currentState)
                }

                override fun onBeginningOfSpeech() {
                    if (!isSessionActive) return
                    currentState = SpeechRecognitionState.Listening(languageTag)
                    onStateChanged(currentState)
                }

                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    // Transition to Processing state; do NOT reset to Idle yet!
                    // The speech engine is still running acoustic decoding on audio buffers.
                    if (!isSessionActive) return
                    currentState = SpeechRecognitionState.Processing
                    onStateChanged(currentState)
                }

                override fun onError(error: Int) {
                    if (!isSessionActive) return
                    isSessionActive = false

                    // If speech timed out or no match was returned but we have a valid partial hypothesis, rescue it!
                    if ((error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
                        && lastPartialHypothesis.isNotBlank()
                    ) {
                        currentState = SpeechRecognitionState.Idle
                        onStateChanged(currentState)
                        onResult(cleanTranscription(lastPartialHypothesis))
                        cleanupRecognizer()
                        return
                    }

                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Please check your microphone."
                        SpeechRecognizer.ERROR_CLIENT -> "Speech recognition client error. Please try again."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required for voice input."
                        SpeechRecognizer.ERROR_NETWORK -> "Network connection required for high-accuracy speech recognition."
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech recognition connection timed out. Please try again."
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Please speak clearly into the microphone."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service is busy. Please try again in a moment."
                        SpeechRecognizer.ERROR_SERVER -> "Speech recognition server error. Please retry."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Please tap the microphone and speak."
                        else -> "Speech recognition error ($error)."
                    }

                    currentState = SpeechRecognitionState.Error(message, error)
                    onStateChanged(currentState)
                    onError(message)
                    cleanupRecognizer()
                }

                override fun onResults(results: Bundle?) {
                    if (!isSessionActive) return
                    isSessionActive = false
                    currentState = SpeechRecognitionState.Idle
                    onStateChanged(currentState)

                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val scores = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)

                    val chosen = selectBestTranscription(matches, scores) ?: lastPartialHypothesis
                    if (chosen.isNotBlank()) {
                        onResult(cleanTranscription(chosen))
                    } else {
                        onError("No clear speech detected. Please try speaking again.")
                    }
                    cleanupRecognizer()
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    if (!isSessionActive) return
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val topPartial = matches?.firstOrNull()?.trim() ?: ""
                    if (topPartial.isNotBlank()) {
                        lastPartialHypothesis = topPartial
                        onPartialResult(topPartial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                // Free-form conversational speech model
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                // Specific BCP-47 language tag (e.g., "ta-IN", "hi-IN", "en-IN")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, languageTag)
                // Stream live partial hypotheses
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                // Request up to 5 hypothesis candidates
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                // Caller identity for Google acoustic model context
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                // Extended silence lengths to allow natural pauses without premature cutoff
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 2000L)
                // Dictation mode
                putExtra("android.speech.extra.DICTATION_MODE", true)
            }

            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            isSessionActive = false
            val err = "Failed to start speech recognizer: ${e.message}"
            currentState = SpeechRecognitionState.Error(err, -1)
            onStateChanged(currentState)
            onError(err)
            cleanupRecognizer()
        }
    }

    /**
     * Gracefully stops listening and lets the recognizer finish transcribing what has been spoken so far.
     */
    fun stopListening() {
        if (!isSessionActive) return
        try {
            currentState = SpeechRecognitionState.Processing
            speechRecognizer?.stopListening()
        } catch (_: Exception) {}
    }

    /**
     * Abruptly cancels current session and discards audio.
     */
    fun cancelListening() {
        isSessionActive = false
        try {
            speechRecognizer?.cancel()
        } catch (_: Exception) {}
        cleanupRecognizer()
        currentState = SpeechRecognitionState.Idle
    }

    private fun cleanupRecognizer() {
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = null
    }

    fun destroy() {
        cancelListening()
    }

    private fun selectBestTranscription(matches: List<String>?, scores: FloatArray?): String? {
        if (matches.isNullOrEmpty()) return null
        if (scores != null && scores.size == matches.size) {
            var bestIdx = 0
            var highestScore = -1f
            for (i in scores.indices) {
                if (scores[i] > highestScore && matches[i].isNotBlank()) {
                    highestScore = scores[i]
                    bestIdx = i
                }
            }
            if (highestScore > 0f) {
                return matches[bestIdx]
            }
        }
        return matches.firstOrNull { it.isNotBlank() }
    }

    private fun cleanTranscription(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.first().isLetter()) {
            trimmed.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        } else {
            trimmed
        }
    }
}
