package com.simats.enhancedcyclecareai.ui.screens.guidance

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.guidance.AiAssistantEngine
import com.simats.enhancedcyclecareai.domain.guidance.AppLanguage
import com.simats.enhancedcyclecareai.domain.guidance.ChatAttachmentProcessor
import com.simats.enhancedcyclecareai.domain.guidance.LanguageCatalog
import com.simats.enhancedcyclecareai.domain.guidance.TranslationService
import com.simats.enhancedcyclecareai.domain.guidance.ValidatedAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.simats.enhancedcyclecareai.speech.SpeechRecognitionManager
import com.simats.enhancedcyclecareai.speech.SpeechRecognitionState
import com.simats.enhancedcyclecareai.speech.TextToSpeechManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface AiAssistantUiEvent {
    data object NavigateBack : AiAssistantUiEvent
    data class ShowToast(val message: String) : AiAssistantUiEvent
}

data class ChatMessage(
    val id: String,
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: String,
    val languageCode: String? = null,
    val attachment: ValidatedAttachment? = null
)

data class AiAssistantUiState(
    val subtitle: String = "INSIGHTS • AI HEALTH ASSISTANT",
    val title: String = "Ask CycleCare AI",
    val introText: String = "Ask practical recipe, spice, substitution, attachment, or menstrual-wellness questions.",
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "1",
            sender = "ai",
            text = "Hello! I am your CycleCare AI Assistant. Ask me directly about Indian recipes, spices/masalas, cooking steps, substitutions, menstrual symptoms, or attach a recipe/food file.",
            timestamp = "10:00 AM",
            languageCode = "en"
        )
    ),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val activeDishContext: String? = null,
    val pendingAttachment: ValidatedAttachment? = null,
    val attachmentError: String? = null,
    val previewImageUri: Uri? = null,
    val selectedLanguage: AppLanguage = LanguageCatalog.defaultLanguage,
    val isLanguageSelectorOpen: Boolean = false,
    val isListening: Boolean = false,
    val isProcessingSpeech: Boolean = false,
    val partialVoiceInput: String? = null,
    val speakingMessageId: String? = null,
    val speechErrorMessage: String? = null
)

class AiAssistantViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow("Insights")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<AiAssistantUiEvent>()
    val uiEvent: SharedFlow<AiAssistantUiEvent> = _uiEvent.asSharedFlow()

    private var currentContext: Context? = null
    private var lastDiscussedDish: String? = null
    private var speechManager: SpeechRecognitionManager? = null
    private var ttsManager: TextToSpeechManager? = null

    fun loadConversation(context: Context) {
        currentContext = context
        if (speechManager == null) {
            speechManager = SpeechRecognitionManager(context.applicationContext)
        }
        if (ttsManager == null) {
            ttsManager = TextToSpeechManager(context.applicationContext).apply {
                setCallback { utteranceId, isSpeaking ->
                    _uiState.value = _uiState.value.copy(
                        speakingMessageId = if (isSpeaking) utteranceId else null
                    )
                }
            }
        }

        val session = try {
            SessionManager.getInstance(context)
        } catch (_: Exception) {
            null
        }

        // Restore persisted language preference
        val savedLangCode = session?.getPreferredChatLanguage() ?: "en"
        val restoredLang = LanguageCatalog.findByCode(savedLangCode)
        if (_uiState.value.selectedLanguage.code != restoredLang.code) {
            _uiState.value = _uiState.value.copy(selectedLanguage = restoredLang)
        }

        val selectedMeal = session?.getSelectedMealTitle()
        if (!selectedMeal.isNullOrBlank()) {
            lastDiscussedDish = selectedMeal
            val currentActive = _uiState.value.activeDishContext
            val hasRecipeGreeting = _uiState.value.messages.any {
                it.sender == "ai" && it.text.contains(selectedMeal, ignoreCase = true)
            }
            if (!hasRecipeGreeting) {
                val currentMessages = _uiState.value.messages.toMutableList()
                currentMessages.add(
                    ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        sender = "ai",
                        text = "Recipe Context Active: **$selectedMeal**. Ask me directly about adding spices/masalas, skipping chillies, ingredient swaps, chutney prep, or cooking times.",
                        timestamp = formatCurrentTime(),
                        languageCode = restoredLang.code
                    )
                )
                _uiState.value = _uiState.value.copy(
                    messages = currentMessages,
                    activeDishContext = selectedMeal
                )
            } else if (currentActive != selectedMeal) {
                _uiState.value = _uiState.value.copy(activeDishContext = selectedMeal)
            }
        }
    }

    fun clearRecipeContext(context: Context) {
        lastDiscussedDish = null
        try {
            SessionManager.getInstance(context).saveSelectedMealTitle("")
        } catch (_: Exception) {}
        _uiState.value = _uiState.value.copy(activeDishContext = null)
    }

    fun attachUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(attachmentError = null)
            val result = withContext(Dispatchers.IO) {
                ChatAttachmentProcessor.inspectAndValidate(context.applicationContext, uri)
            }
            result.fold(
                onSuccess = { validated ->
                    _uiState.value = _uiState.value.copy(
                        pendingAttachment = validated,
                        attachmentError = null
                    )
                },
                onFailure = { err ->
                    val msg = err.message ?: "Unsupported or unreadable attachment."
                    _uiState.value = _uiState.value.copy(attachmentError = msg)
                    _uiEvent.emit(AiAssistantUiEvent.ShowToast(msg))
                }
            )
        }
    }

    fun clearPendingAttachment() {
        _uiState.value = _uiState.value.copy(pendingAttachment = null)
    }

    fun clearAttachmentError() {
        _uiState.value = _uiState.value.copy(attachmentError = null)
    }

    fun dismissSpeechError() {
        _uiState.value = _uiState.value.copy(speechErrorMessage = null)
    }

    fun openImagePreview(uri: Uri) {
        _uiState.value = _uiState.value.copy(previewImageUri = uri)
    }

    fun closeImagePreview() {
        _uiState.value = _uiState.value.copy(previewImageUri = null)
    }

    fun onBackClicked() {
        stopSpeaking()
        stopVoiceInput()
        viewModelScope.launch {
            _uiEvent.emit(AiAssistantUiEvent.NavigateBack)
        }
    }

    fun onInputChanged(text: String) {
        _uiState.value = _uiState.value.copy(currentInput = text)
    }

    fun onToggleLanguageSelector(open: Boolean) {
        _uiState.value = _uiState.value.copy(isLanguageSelectorOpen = open)
    }

    fun onSelectLanguage(language: AppLanguage) {
        _uiState.value = _uiState.value.copy(
            selectedLanguage = language,
            isLanguageSelectorOpen = false
        )
        currentContext?.let { ctx ->
            try {
                SessionManager.getInstance(ctx).setPreferredChatLanguage(language.code)
            } catch (_: Exception) {}
        }
    }

    fun startVoiceInput(context: Context) {
        if (speechManager == null) {
            speechManager = SpeechRecognitionManager(context.applicationContext)
        }
        val languageTag = _uiState.value.selectedLanguage.bcp47Tag

        _uiState.value = _uiState.value.copy(
            isListening = true,
            isProcessingSpeech = false,
            partialVoiceInput = null,
            speechErrorMessage = null
        )

        speechManager?.startListening(
            languageTag = languageTag,
            onPartialResult = { partialText ->
                _uiState.value = _uiState.value.copy(
                    partialVoiceInput = partialText
                )
            },
            onResult = { recognizedText ->
                val current = _uiState.value.currentInput.trim()
                val updated = if (current.isEmpty()) {
                    recognizedText
                } else {
                    "$current $recognizedText"
                }
                _uiState.value = _uiState.value.copy(
                    currentInput = updated,
                    partialVoiceInput = null,
                    isListening = false,
                    isProcessingSpeech = false,
                    speechErrorMessage = null
                )
            },
            onError = { errMsg ->
                _uiState.value = _uiState.value.copy(
                    isListening = false,
                    isProcessingSpeech = false,
                    partialVoiceInput = null,
                    speechErrorMessage = errMsg
                )
                viewModelScope.launch {
                    _uiEvent.emit(AiAssistantUiEvent.ShowToast(errMsg))
                }
            },
            onStateChanged = { state ->
                when (state) {
                    is SpeechRecognitionState.Listening -> {
                        _uiState.value = _uiState.value.copy(
                            isListening = true,
                            isProcessingSpeech = false
                        )
                    }
                    is SpeechRecognitionState.Processing -> {
                        _uiState.value = _uiState.value.copy(
                            isListening = false,
                            isProcessingSpeech = true
                        )
                    }
                    is SpeechRecognitionState.Idle -> {
                        _uiState.value = _uiState.value.copy(
                            isListening = false,
                            isProcessingSpeech = false
                        )
                    }
                    is SpeechRecognitionState.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isListening = false,
                            isProcessingSpeech = false,
                            speechErrorMessage = state.message
                        )
                    }
                    SpeechRecognitionState.Initializing -> {
                        _uiState.value = _uiState.value.copy(
                            isListening = true,
                            isProcessingSpeech = false
                        )
                    }
                }
            }
        )
    }

    fun stopVoiceInput() {
        speechManager?.stopListening()
        _uiState.value = _uiState.value.copy(
            isListening = false,
            isProcessingSpeech = true
        )
    }

    fun cancelVoiceInput() {
        speechManager?.cancelListening()
        _uiState.value = _uiState.value.copy(
            isListening = false,
            isProcessingSpeech = false,
            partialVoiceInput = null
        )
    }

    fun retryVoiceInput(context: Context) {
        cancelVoiceInput()
        startVoiceInput(context)
    }

    fun onToggleSpeakMessage(message: ChatMessage) {
        val tts = ttsManager ?: return
        val msgLang = message.languageCode ?: _uiState.value.selectedLanguage.code
        tts.speak(
            messageId = message.id,
            text = message.text,
            languageCode = msgLang,
            onUnavailable = { warning ->
                viewModelScope.launch {
                    _uiEvent.emit(AiAssistantUiEvent.ShowToast(warning))
                }
            }
        )
    }

    fun stopSpeaking() {
        ttsManager?.stop()
        _uiState.value = _uiState.value.copy(speakingMessageId = null)
    }

    fun onSendMessage() {
        val rawText = _uiState.value.currentInput.trim()
        val pendingAttach = _uiState.value.pendingAttachment
        if ((rawText.isEmpty() && pendingAttach == null) || _uiState.value.isLoading) return

        val query = rawText.ifBlank { "Please review this attached file" }

        stopSpeaking()
        if (_uiState.value.isListening) {
            stopVoiceInput()
        }

        val activeLang = _uiState.value.selectedLanguage
        val detectedScriptLang = LanguageCatalog.detectLanguage(query)
        val targetLang = detectedScriptLang ?: activeLang

        val session = try {
            currentContext?.let { SessionManager.getInstance(it) }
        } catch (_: Exception) {
            null
        }
        val activeMeal = _uiState.value.activeDishContext
            ?: session?.getSelectedMealTitle()
            ?: lastDiscussedDish
            ?: ""

        val currentMessages = _uiState.value.messages.toMutableList()
        val userTimestamp = formatCurrentTime()
        currentMessages.add(
            ChatMessage(
                id = System.currentTimeMillis().toString(),
                sender = "user",
                text = if (rawText.isNotEmpty()) rawText else "Attached: ${pendingAttach?.context?.displayName}",
                timestamp = userTimestamp,
                languageCode = targetLang.code,
                attachment = pendingAttach
            )
        )

        val conversationPairs = currentMessages.map { it.sender to it.text }

        _uiState.value = _uiState.value.copy(
            messages = currentMessages,
            currentInput = "",
            pendingAttachment = null,
            attachmentError = null,
            isLoading = true
        )

        viewModelScope.launch {
            val queryForEngine = if (targetLang.code != "en") {
                TranslationService.translateQueryToEnglish(query, targetLang.code)
            } else query

            val rawAiReply = AiAssistantEngine.generateReply(
                query = queryForEngine,
                activeMealTitle = activeMeal.ifBlank { null },
                conversationHistory = conversationPairs,
                attachmentContext = pendingAttach?.context
            )

            val localizedReply = if (targetLang.code != "en") {
                TranslationService.translate(
                    text = rawAiReply,
                    sourceLang = "en",
                    targetLang = targetLang.code
                )
            } else rawAiReply

            val updatedMessages = _uiState.value.messages.toMutableList()
            val aiTimestamp = formatCurrentTime()
            updatedMessages.add(
                ChatMessage(
                    id = (System.currentTimeMillis() + 1).toString(),
                    sender = "ai",
                    text = localizedReply,
                    timestamp = aiTimestamp,
                    languageCode = targetLang.code
                )
            )

            _uiState.value = _uiState.value.copy(
                messages = updatedMessages,
                isLoading = false
            )
        }
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }

    private fun formatCurrentTime(): String {
        return try {
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        } catch (_: Exception) {
            "Just now"
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager?.destroy()
        ttsManager?.shutdown()
    }
}
