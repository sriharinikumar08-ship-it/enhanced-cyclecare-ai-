package com.simats.enhancedcyclecareai.ui.screens.analysis

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.PatternAnalysisData
import com.simats.enhancedcyclecareai.data.repository.NutritionRepository
import com.simats.enhancedcyclecareai.data.repository.PatternAnalysisRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.theme.BadgeBackground
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SoftGreenBg
import com.simats.enhancedcyclecareai.ui.theme.TealAccent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PatternDetectionUiEvent {
    data object NavigateBack : PatternDetectionUiEvent
    data class ShowToast(val message: String) : PatternDetectionUiEvent
    data object NavigateToGuidance : PatternDetectionUiEvent
    data object NavigateToPcosPattern : PatternDetectionUiEvent
    data object NavigateToGeneralMenstrualPattern : PatternDetectionUiEvent
}

class PatternDetectionViewModel(
    private val patternRepository: PatternAnalysisRepository = PatternAnalysisRepository(),
    private val nutritionRepository: NutritionRepository = NutritionRepository()
) : ViewModel() {

    private val _lastUpdatedText = MutableStateFlow("Analyzed from your recorded entries")
    val lastUpdatedText: StateFlow<String> = _lastUpdatedText.asStateFlow()

    private val _patternCards = MutableStateFlow<List<PatternResultCardData>>(emptyList())
    val patternCards: StateFlow<List<PatternResultCardData>> = _patternCards.asStateFlow()

    private val _analysisData = MutableStateFlow<PatternAnalysisData?>(null)
    val analysisData: StateFlow<PatternAnalysisData?> = _analysisData.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _hasSufficientData = MutableStateFlow(true)
    val hasSufficientData: StateFlow<Boolean> = _hasSufficientData.asStateFlow()

    private val _insufficientReason = MutableStateFlow<String?>(null)
    val insufficientReason: StateFlow<String?> = _insufficientReason.asStateFlow()

    private val _selectedTab = MutableStateFlow("Insights")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<PatternDetectionUiEvent>()
    val uiEvent: SharedFlow<PatternDetectionUiEvent> = _uiEvent.asSharedFlow()

    fun loadPatternAnalysis(context: Context) {
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }

        if (userId <= 0) {
            _lastUpdatedText.value = "Log in to view your personalized pattern results"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = patternRepository.getPatternAnalysis(userId)
            val nutritionResult = nutritionRepository.getMealLogs(userId)
            _isLoading.value = false

            if (result.isSuccess) {
                val data = result.getOrNull()
                if (data != null) {
                    _analysisData.value = data
                    _hasSufficientData.value = data.hasSufficientData
                    _insufficientReason.value = data.insufficientDataReason

                    _lastUpdatedText.value = "Period: ${data.periodAnalyzed} · ${data.cycleCount} cycles, ${data.symptomCount} symptoms"

                    val mappedCards = data.cards.map { card ->
                        val iconRes = when (card.iconName.lowercase()) {
                            "calendar" -> R.drawable.ic_calendar
                            "symptoms" -> R.drawable.ic_symptoms
                            "sparkles" -> R.drawable.ic_sparkles
                            else -> R.drawable.ic_lifestyle
                        }

                        val (badgeBg, badgeTextColor) = when (card.badgeCategory) {
                            "Normal" -> Pair(SoftGreenBg, TealAccent)
                            "Warning" -> Pair(Color(0xFFFEF3C7), Color(0xFFB45309))
                            else -> Pair(BadgeBackground, PrimaryPurple)
                        }

                        PatternResultCardData(
                            title = card.title,
                            badgeText = card.badgeText,
                            badgeBg = badgeBg,
                            badgeTextColor = badgeTextColor,
                            description = card.description,
                            footerText = card.footerText,
                            iconRes = iconRes
                        )
                    }.toMutableList()

                    val mealLogs = nutritionResult.getOrDefault(emptyList()).distinctBy { it.id }
                    if (mealLogs.isNotEmpty()) {
                        val eatenMeals = mealLogs.filter {
                            val t = it.mealTitle.trim().lowercase(java.util.Locale.ENGLISH)
                            val n = it.notes?.lowercase(java.util.Locale.ENGLISH) ?: ""
                            t != "skipped" && t != "meal skipped" && t.isNotBlank() && !n.contains("status: skipped")
                        }
                        val skippedCount = mealLogs.size - eatenMeals.size
                        val distinctFoods = eatenMeals.map { log ->
                            val notes = log.notes ?: ""
                            val match = Regex("Actual:\\s*([^|]+)", RegexOption.IGNORE_CASE).find(notes)
                            val actual = match?.groupValues?.get(1)?.trim()
                            if (!actual.isNullOrBlank() && !actual.equals("none", ignoreCase = true) && !actual.equals("none (skipped)", ignoreCase = true)) {
                                actual
                            } else {
                                log.mealTitle.trim()
                            }
                        }.filter { it.isNotBlank() && !it.equals("skipped", ignoreCase = true) }.distinct()

                        val foodSummary = if (distinctFoods.isNotEmpty()) {
                            "Logged foods across categories: ${distinctFoods.take(4).joinToString(", ")}${if (distinctFoods.size > 4) "..." else ""}."
                        } else {
                            "All logged slots were recorded as skipped."
                        }
                        val skippedSummary = if (skippedCount > 0) " ($skippedCount meal slot(s) skipped)." else ""

                        mappedCards.add(
                            PatternResultCardData(
                                title = "Nutrition & Meal Patterns",
                                badgeText = "${mealLogs.size} Logged",
                                badgeBg = SoftGreenBg,
                                badgeTextColor = TealAccent,
                                description = "$foodSummary$skippedSummary Observational entries from both daily & historical tracking.",
                                footerText = "${mealLogs.size} meal record(s) analyzed",
                                iconRes = R.drawable.ic_bowl
                            )
                        )
                    }

                    _patternCards.value = mappedCards
                }
            } else {
                _uiEvent.emit(
                    PatternDetectionUiEvent.ShowToast(
                        result.exceptionOrNull()?.message ?: "Unable to load pattern results"
                    )
                )
            }
        }
    }

    fun onViewDetails(patternName: String) {
        viewModelScope.launch {
            if (patternName.contains("PCOS", ignoreCase = true) || patternName.contains("Awareness", ignoreCase = true)) {
                _uiEvent.emit(PatternDetectionUiEvent.NavigateToPcosPattern)
            } else {
                _uiEvent.emit(PatternDetectionUiEvent.NavigateToGeneralMenstrualPattern)
            }
        }
    }

    fun onExploreGuidanceClicked() {
        viewModelScope.launch {
            _uiEvent.emit(PatternDetectionUiEvent.ShowToast("Opening Personalized Guidance..."))
            _uiEvent.emit(PatternDetectionUiEvent.NavigateToGuidance)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(PatternDetectionUiEvent.NavigateBack)
        }
    }
}
