package com.simats.enhancedcyclecareai.ui.screens.reports

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.HealthReportData
import com.simats.enhancedcyclecareai.data.repository.ReportRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.reports.HealthReportGenerator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HealthReportUiEvent {
    data object NavigateBack : HealthReportUiEvent
    data class ShowToast(val message: String) : HealthReportUiEvent
}

enum class ColorType {
    PURPLE, ORANGE, GREEN
}

data class HealthReportUiState(
    val brandTitle: String = "CycleCare AI",
    val reportHeader: String = "PCOS-AWARE • HEALTH REPORT",
    val patientName: String = "User",
    val patientAge: String = "Adult (Self-reported)",
    val preparedDate: String = "Today",
    val dataSummary: String = "Self-reported entries",
    val cycleContext: String = "Recorded cycles analyzed",
    val encryptionTag: String = "Self-reported data · confidentially stored",
    val cycleHistoryItems: List<Pair<String, String>> = emptyList(),
    val symptomLifestyleItems: List<Pair<String, String>> = emptyList(),
    val symptomLifestyleFooter: String = "These are recorded observations, not clinical measurements.",
    val riskPatterns: List<Triple<String, String, ColorType>> = emptyList(),
    val riskPatternFooter: String = "Categories summarize your recorded cycle trends and symptoms for informational awareness. They do not confirm, exclude, or diagnose a medical condition.",
    val nutritionItems: List<Pair<String, String>> = listOf(
        Pair("Preferences", "Balanced meals · complex grains, protein, hydration."),
        Pair("Guidance", "Supports daily energy and vitality during cycle phases.")
    ),
    val nutritionFooter: String = "This guidance is not intended to treat or cure disease.",
    val progressItems: List<Pair<String, String>> = emptyList(),
    val progressRecommendation: String = "Continue logging cycle dates and symptom severity. Discuss persistent or concerning symptoms with a qualified healthcare professional.",
    val privacyNotice: String = "This report includes personal health information · review it and choose who to share it with.",
    val finalDisclaimer: String = "For health awareness and monitoring, not a medical diagnosis."
)

class HealthReportViewModel(
    private val reportRepository: ReportRepository = ReportRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthReportUiState())
    val uiState: StateFlow<HealthReportUiState> = _uiState.asStateFlow()

    private val _reportData = MutableStateFlow<HealthReportData?>(null)
    val reportData: StateFlow<HealthReportData?> = _reportData.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedTab = MutableStateFlow("Progress")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<HealthReportUiEvent>()
    val uiEvent: SharedFlow<HealthReportUiEvent> = _uiEvent.asSharedFlow()

    fun loadReport(context: Context) {
        val session = try {
            SessionManager.getInstance(context)
        } catch (_: Exception) {
            null
        }

        val userId = session?.getUserId() ?: -1
        val fullName = session?.getUserFullName() ?: "User"

        viewModelScope.launch {
            _isLoading.value = true
            val result = reportRepository.getHealthReport(userId, fullName)
            _isLoading.value = false

            if (result.isSuccess) {
                val data = result.getOrNull()
                if (data != null) {
                    _reportData.value = data

                    val isPcosExp = session?.getUserExperienceType() == SessionManager.UserExperienceType.PCOS_SUPPORTIVE_CARE
                    val mappedRiskPatterns = data.riskPatterns.map {
                        val color = try {
                            ColorType.valueOf(it.colorType.uppercase())
                        } catch (_: Exception) {
                            ColorType.PURPLE
                        }
                        val sanitizedCategory = if (!isPcosExp && it.category.contains("PCOS", ignoreCase = true)) {
                            "Cycle Variation Awareness"
                        } else {
                            it.category
                        }
                        Triple(sanitizedCategory, it.status, color)
                    }

                    _uiState.value = _uiState.value.copy(
                        reportHeader = if (isPcosExp) "PCOS SUPPORTIVE CARE • HEALTH REPORT" else "GENERAL MENSTRUAL HEALTH • HEALTH REPORT",
                        patientName = data.patientName,
                        patientAge = data.patientAge,
                        preparedDate = data.preparedDate,
                        dataSummary = data.dataSummary,
                        cycleContext = data.cycleContext,
                        cycleHistoryItems = data.cycleHistoryItems.map { Pair(it.key, it.value) },
                        symptomLifestyleItems = data.symptomLifestyleItems.map { Pair(it.key, it.value) },
                        riskPatterns = mappedRiskPatterns,
                        progressItems = data.progressItems.map { Pair(it.key, it.value) },
                        progressRecommendation = data.progressRecommendation
                    )
                }
            } else {
                _uiEvent.emit(
                    HealthReportUiEvent.ShowToast(
                        result.exceptionOrNull()?.message ?: "Unable to load health report"
                    )
                )
            }
        }
    }

    fun onExportPdfClicked(context: Context) {
        val data = _reportData.value
        if (data == null) {
            viewModelScope.launch {
                _uiEvent.emit(HealthReportUiEvent.ShowToast("Report data is still loading..."))
            }
            return
        }

        viewModelScope.launch {
            try {
                val file = HealthReportGenerator.generatePdf(context, data)
                _uiEvent.emit(HealthReportUiEvent.ShowToast("PDF exported to ${file.name}"))
            } catch (e: Exception) {
                _uiEvent.emit(HealthReportUiEvent.ShowToast("Failed to export PDF: ${e.localizedMessage}"))
            }
        }
    }

    fun onShareReportClicked(context: Context) {
        val data = _reportData.value
        if (data == null) {
            viewModelScope.launch {
                _uiEvent.emit(HealthReportUiEvent.ShowToast("Report data is still loading..."))
            }
            return
        }

        viewModelScope.launch {
            try {
                val file = HealthReportGenerator.generatePdf(context, data)
                val shareIntent = HealthReportGenerator.createShareIntent(context, file)
                val chooser = Intent.createChooser(shareIntent, "Share Health Report")
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
            } catch (e: Exception) {
                _uiEvent.emit(HealthReportUiEvent.ShowToast("Failed to share report: ${e.localizedMessage}"))
            }
        }
    }

    fun onPrintSaveClicked(context: Context) {
        onExportPdfClicked(context)
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(HealthReportUiEvent.NavigateBack)
        }
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
