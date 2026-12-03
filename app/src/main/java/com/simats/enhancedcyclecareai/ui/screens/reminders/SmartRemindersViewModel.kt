package com.simats.enhancedcyclecareai.ui.screens.reminders

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.ActivityReminderFocus
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.model.EstimatedPeriodPrediction
import com.simats.enhancedcyclecareai.data.model.MealReminderSlot
import com.simats.enhancedcyclecareai.data.model.ReminderFrequency
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.data.model.SmartReminderConfig
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.data.repository.ReminderRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.notifications.NotificationHelper
import com.simats.enhancedcyclecareai.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SmartRemindersUiState(
    val isLoading: Boolean = false,
    val userId: Int = 0,
    val userName: String = "",
    val config: SmartReminderConfig = SmartReminderConfig(),
    val periodPrediction: EstimatedPeriodPrediction = EstimatedPeriodPrediction.InsufficientData(0),
    val statusMessage: String? = null
) {
    val activeReminderCount: Int
        get() = config.items.count { it.enabled }

    val totalReminderCount: Int
        get() = ReminderType.entries.size
}

sealed interface SmartRemindersEvent {
    data class ShowToast(val message: String) : SmartRemindersEvent
    data object RequestNotificationPermission : SmartRemindersEvent
    data object NavigateBack : SmartRemindersEvent
}

class SmartRemindersViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager.getInstance(application)
    private val reminderRepo = ReminderRepository.getInstance(application)
    private val cycleRepo = CycleRepository()

    private val _uiState = MutableStateFlow(SmartRemindersUiState())
    val uiState: StateFlow<SmartRemindersUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SmartRemindersEvent>()
    val events: SharedFlow<SmartRemindersEvent> = _events.asSharedFlow()

    private var cachedCycles: List<CycleRecord> = emptyList()

    @Volatile
    private var hasUserEditedSinceLoad: Boolean = false

    init {
        loadData()
    }

    fun loadData() {
        val userId = sessionManager.getUserId()
        val userName = sessionManager.getUserFullName().orEmpty()
        val initialLocal = reminderRepo.getSmartReminderConfig(userId)
        hasUserEditedSinceLoad = false

        _uiState.value = _uiState.value.copy(
            userId = userId,
            userName = userName,
            config = initialLocal,
            isLoading = true
        )

        viewModelScope.launch {
            if (userId > 0) {
                val cycleRes = cycleRepo.getCycleHistory(userId)
                cachedCycles = cycleRes.getOrNull() ?: emptyList()
                reminderRepo.fetchPreferences(userId)
            }

            val effectiveConfig = if (hasUserEditedSinceLoad) {
                _uiState.value.config
            } else {
                reminderRepo.getSmartReminderConfig(userId)
            }
            val prediction = ReminderScheduler.calculateEstimatedUpcomingPeriod(cachedCycles)

            _uiState.value = _uiState.value.copy(
                config = effectiveConfig,
                periodPrediction = prediction,
                isLoading = false
            )

            // Ensure device alarms match persisted per-user config
            ReminderScheduler.scheduleSmartAll(
                context = getApplication(),
                config = effectiveConfig,
                cycles = cachedCycles
            )
        }
    }

    fun toggleReminder(type: ReminderType, enabled: Boolean) {
        val current = _uiState.value.config
        val updatedItems = current.items.map { item ->
            if (item.type == type) item.copy(enabled = enabled) else item
        }
        val updated = current.copy(items = updatedItems)
        applyConfigChange(
            updated = updated,
            feedback = if (enabled) "${type.title} enabled" else "${type.title} paused & cancelled"
        )
    }

    fun updateReminderSchedule(
        type: ReminderType,
        hour: Int,
        minute: Int,
        frequency: ReminderFrequency,
        selectedDaysOfWeek: List<Int>,
        weeklyDayOfWeek: Int
    ) {
        val current = _uiState.value.config
        val updatedItems = current.items.map { item ->
            if (item.type == type) {
                item.copy(
                    hour = hour.coerceIn(0, 23),
                    minute = minute.coerceIn(0, 59),
                    frequency = frequency,
                    selectedDaysOfWeek = selectedDaysOfWeek,
                    weeklyDayOfWeek = weeklyDayOfWeek
                ).normalized()
            } else {
                item
            }
        }
        applyConfigChange(
            updated = current.copy(items = updatedItems),
            feedback = "${type.title} schedule updated"
        )
    }

    fun toggleMealSlot(slot: MealReminderSlot, enabled: Boolean) {
        val current = _uiState.value.config
        val updatedMeals = current.mealSchedules.map { cfg ->
            if (cfg.slot == slot) cfg.copy(enabled = enabled) else cfg
        }
        applyConfigChange(
            updated = current.copy(mealSchedules = updatedMeals),
            feedback = if (enabled) "${slot.label} reminder enabled" else "${slot.label} reminder turned off"
        )
    }

    fun updateMealSlotTime(slot: MealReminderSlot, hour: Int, minute: Int) {
        val current = _uiState.value.config
        val updatedMeals = current.mealSchedules.map { cfg ->
            if (cfg.slot == slot) {
                cfg.copy(hour = hour.coerceIn(0, 23), minute = minute.coerceIn(0, 59))
            } else {
                cfg
            }
        }
        applyConfigChange(
            updated = current.copy(mealSchedules = updatedMeals),
            feedback = "${slot.label} time updated"
        )
    }

    fun toggleActivityFocus(focus: ActivityReminderFocus, enabled: Boolean) {
        val current = _uiState.value.config
        val updatedActivities = current.activityFocusSchedules.map { cfg ->
            if (cfg.focus == focus) cfg.copy(enabled = enabled) else cfg
        }
        // Keep at least one selected when turning items off only if user explicitly toggles all
        applyConfigChange(
            updated = current.copy(activityFocusSchedules = updatedActivities),
            feedback = if (enabled) "${focus.label} included in activity reminder" else "${focus.label} removed from activity reminder"
        )
    }

    fun toggleUseSeparateActivityTimes(separate: Boolean) {
        val current = _uiState.value.config
        applyConfigChange(
            updated = current.copy(useSeparateActivityTimes = separate),
            feedback = if (separate) "Separate activity reminder times enabled" else "Using single daily activity reminder time"
        )
    }

    fun updateActivityFocusTime(focus: ActivityReminderFocus, hour: Int, minute: Int) {
        val current = _uiState.value.config
        val updatedActivities = current.activityFocusSchedules.map { cfg ->
            if (cfg.focus == focus) {
                cfg.copy(hour = hour.coerceIn(0, 23), minute = minute.coerceIn(0, 59))
            } else {
                cfg
            }
        }
        applyConfigChange(
            updated = current.copy(activityFocusSchedules = updatedActivities),
            feedback = "${focus.label} reminder time updated"
        )
    }

    private fun applyConfigChange(updated: SmartReminderConfig, feedback: String) {
        hasUserEditedSinceLoad = true
        val userId = sessionManager.getUserId().takeIf { it > 0 } ?: _uiState.value.userId
        val scoped = updated.copy(userId = userId).normalized()

        _uiState.value = _uiState.value.copy(
            userId = userId,
            config = scoped,
            statusMessage = feedback
        )

        reminderRepo.saveSmartReminderConfig(scoped)
        ReminderScheduler.scheduleSmartAll(
            context = getApplication(),
            config = scoped,
            cycles = cachedCycles
        )

        viewModelScope.launch {
            reminderRepo.saveSmartAndSync(scoped)
        }
    }

    fun savePreferences() {
        val userId = sessionManager.getUserId().takeIf { it > 0 } ?: _uiState.value.userId
        val scoped = _uiState.value.config.copy(userId = userId).normalized()

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            reminderRepo.saveSmartAndSync(scoped)
            ReminderScheduler.scheduleSmartAll(
                context = getApplication(),
                config = scoped,
                cycles = cachedCycles
            )
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                config = scoped,
                statusMessage = "All reminder settings saved and scheduled for your account."
            )
            _events.emit(SmartRemindersEvent.ShowToast("Smart reminder settings saved!"))
        }
    }

    fun sendTestNotification(
        type: ReminderType,
        customTitle: String? = null,
        customMessage: String? = null,
        targetRoute: String? = null,
        targetFocus: String? = null,
        notificationId: Int? = null
    ) {
        val app = getApplication<Application>()
        if (!NotificationHelper.hasNotificationPermission(app)) {
            viewModelScope.launch {
                _events.emit(SmartRemindersEvent.RequestNotificationPermission)
            }
            return
        }

        val item = _uiState.value.config.itemFor(type)
        if (!item.enabled) {
            viewModelScope.launch {
                _events.emit(SmartRemindersEvent.ShowToast("Enable ${type.title} first to test its notification."))
            }
            return
        }

        NotificationHelper.sendNotification(
            context = app,
            type = type,
            customTitle = customTitle ?: type.title,
            customMessage = customMessage ?: NotificationHelper.defaultMessageFor(type),
            notificationId = notificationId ?: type.requestCode,
            targetRoute = targetRoute ?: type.targetRoute,
            targetFocus = targetFocus ?: type.targetFocus
        )
        viewModelScope.launch {
            _events.emit(SmartRemindersEvent.ShowToast("Notification sent for ${type.title}. Tap it to open!"))
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _events.emit(SmartRemindersEvent.NavigateBack)
        }
    }
}
