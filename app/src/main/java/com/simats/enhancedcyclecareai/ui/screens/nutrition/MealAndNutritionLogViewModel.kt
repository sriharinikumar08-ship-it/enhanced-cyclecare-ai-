package com.simats.enhancedcyclecareai.ui.screens.nutrition

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.MealLogItem
import com.simats.enhancedcyclecareai.data.repository.NutritionRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface MealAndNutritionLogUiEvent {
    data object NavigateBack : MealAndNutritionLogUiEvent
    data class ShowToast(val message: String) : MealAndNutritionLogUiEvent
}

enum class MealEntryMode {
    DAILY,
    HISTORICAL
}

data class DayItem(
    val dayLetter: String,
    val dayNumber: Int,
    val dateString: String,
    val isSelected: Boolean
)

data class LoggedMealItem(
    val id: Int = 0,
    val category: String,
    val categoryTime: String,
    val title: String,
    val statusTag: String, // Followed, Not Followed, Skipped, Replaced, Logged, Manual Entry
    val isHistorical: Boolean = false,
    val subtitle: String? = null,
    val date: String,
    val aiRecommendedMeal: String? = null,
    val actualFoodEaten: String? = null,
    val isManualEntry: Boolean = false,
    val portion: String? = null
)

data class TodayMealSlotItem(
    val category: String, // Breakfast, Lunch, Snacks, Dinner
    val recommendedMealTitle: String,
    val foodImageRes: Int,
    val currentStatus: String? = null, // "Followed", "Not Followed", "Skipped", "Replaced", or null
    val actualFoodEaten: String = "",
    val existingLogId: Int? = null,
    val isSaved: Boolean = false
)

data class MealCategorySection(
    val categoryName: String, // Breakfast, Lunch, Snacks, Dinner
    val meals: List<LoggedMealItem>,
    val emptyMessage: String
)

data class DailyMealHistory(
    val dateString: String,
    val displayDate: String,
    val totalMeals: Int,
    val breakfastMeals: List<LoggedMealItem>,
    val lunchMeals: List<LoggedMealItem>,
    val snacksMeals: List<LoggedMealItem>,
    val dinnerMeals: List<LoggedMealItem>,
    val allMeals: List<LoggedMealItem>,
    val hasHistoricalEntries: Boolean = false
)

data class MealAndNutritionLogUiState(
    val subtitle: String = "DAILY MEAL TRACKING • CYCLECARE AI",
    val title: String = "Log Today's Meals",
    val todayDateFormatted: String = "",
    val todayMealSlots: List<TodayMealSlotItem> = emptyList(),
    val isTodaySelected: Boolean = true,
    val dateRangeHeader: String = "",
    val days: List<DayItem> = emptyList(),
    val selectedDateString: String = "",
    val loggedSlotsValue: String = "0 logged",
    val loggedSlotsLabel: String = "Meal slots logged",
    val loggedSlotsSub: String = "Track your daily meals",
    val followedValue: String = "0",
    val followedLabel: String = "Followed as planned",
    val followedSub: String = "0 replaced · 0 skipped",
    val categories: List<String> = listOf("All", "Breakfast", "Lunch", "Snacks", "Dinner"),
    val selectedCategory: String = "All",
    val categorySections: List<MealCategorySection> = emptyList(),
    val mealHistories: List<DailyMealHistory> = emptyList(),
    val entryMode: MealEntryMode = MealEntryMode.DAILY,
    val prefilledDate: String = "",
    val isEditMealDialogVisible: Boolean = false,
    val editingMeal: LoggedMealItem? = null,
    val nutritionActivityTitle: String = "Nutrition activity",
    val nutritionActivityText: String = "Track your daily meals to balance hormones, stabilize energy, and identify dietary patterns that affect your menstrual cycle.",
    val footerDisclaimer: String = "Food amounts are self-reported. Log completion is not a measure of dietary quality or health.",
    val isAddMealDialogVisible: Boolean = false,
    val prefilledCategory: String = "Breakfast",
    val isSavingMeal: Boolean = false
)

class MealAndNutritionLogViewModel(
    private val repository: NutritionRepository = NutritionRepository()
) : ViewModel() {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayRangeFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
    private val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())

    // Tracks the base calendar for the currently viewed week
    private val currentCalendar: Calendar = Calendar.getInstance()

    private val _uiState = MutableStateFlow(MealAndNutritionLogUiState())
    val uiState: StateFlow<MealAndNutritionLogUiState> = _uiState.asStateFlow()

    private val _allLogs = MutableStateFlow<List<LoggedMealItem>>(emptyList())

    private val _selectedTab = MutableStateFlow("Nutrition")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _uiEvent = MutableSharedFlow<MealAndNutritionLogUiEvent>(replay = 0, extraBufferCapacity = 64)
    val uiEvent: SharedFlow<MealAndNutritionLogUiEvent> = _uiEvent.asSharedFlow()

    private var localIdCounter = 1

    private fun generateUniqueLocalId(): Int {
        return (System.currentTimeMillis().toInt() and 0x3FFFFFFF) + (localIdCounter++)
    }

    init {
        val todayStr = apiDateFormat.format(Date())
        computeWeekDays(todayStr)
    }

    private fun computeWeekDays(selectedDate: String) {
        val cal = currentCalendar.clone() as Calendar
        // Move to Monday of current week
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        val daysList = mutableListOf<DayItem>()
        val startRange = displayRangeFormat.format(cal.time)

        for (i in 0 until 7) {
            val dateStr = apiDateFormat.format(cal.time)
            val dayNum = cal.get(Calendar.DAY_OF_MONTH)
            val dayLetter = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "M"
                Calendar.TUESDAY -> "T"
                Calendar.WEDNESDAY -> "W"
                Calendar.THURSDAY -> "T"
                Calendar.FRIDAY -> "F"
                Calendar.SATURDAY -> "S"
                Calendar.SUNDAY -> "S"
                else -> "D"
            }
            daysList.add(
                DayItem(
                    dayLetter = dayLetter,
                    dayNumber = dayNum,
                    dateString = dateStr,
                    isSelected = dateStr == selectedDate
                )
            )
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        cal.add(Calendar.DAY_OF_MONTH, -1)
        val endRange = "${displayRangeFormat.format(cal.time)} ${yearFormat.format(cal.time)}"
        val rangeHeader = "$startRange – $endRange"
        val todayStr = apiDateFormat.format(Date())
        val todayFormatted = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).format(Date())
        val isToday = selectedDate == todayStr

        _uiState.value = _uiState.value.copy(
            dateRangeHeader = rangeHeader,
            days = daysList,
            selectedDateString = selectedDate,
            todayDateFormatted = todayFormatted,
            isTodaySelected = isToday
        )

        updateCategorySections()
        refreshTodayMealSlots(currentContext)
    }

    private var currentContext: Context? = null

    fun loadUserMealLogs(context: Context) {
        currentContext = context
        val userId = try {
            SessionManager.getInstance(context).getUserId()
        } catch (_: Exception) {
            -1
        }
        if (userId <= 0) return

        val session = SessionManager.getInstance(context)
        val deletedIds = try {
            session.getDeletedMealIds(userId)
        } catch (_: Exception) {
            emptySet()
        }

        // 1. Immediately populate from local cache if available (instant 0ms display)
        try {
            val cached = session.getCachedMealLogs(userId)
            if (cached.isNotEmpty()) {
                val mappedCached = cached
                    .filter { !deletedIds.contains(it.id) }
                    .map { log ->
                        val status = extractStatusFromNotes(log.notes)
                        val isManual = status == "Manual Entry" || status.equals("Historical", ignoreCase = true) ||
                                (log.notes?.contains("Historical", ignoreCase = true) == true) ||
                                (log.notes?.contains("Manual", ignoreCase = true) == true)
                        val recMeal = if (!isManual) extractAiRecommendedFromNotes(log.notes, log.mealTitle, status) else null
                        val actualFood = extractActualFoodFromNotes(log.notes, log.mealTitle, status)
                        val portion = extractPortionFromNotes(log.notes)
                        val userNotes = extractUserNotesFromNotes(log.notes)
                        LoggedMealItem(
                            id = log.id,
                            category = normalizeCategory(log.mealCategory),
                            categoryTime = "${normalizeCategory(log.mealCategory)} · ${log.loggedDate}",
                            title = log.mealTitle,
                            statusTag = if (isManual) "Manual Entry" else status,
                            isHistorical = isManual,
                            subtitle = userNotes,
                            date = log.loggedDate,
                            aiRecommendedMeal = recMeal,
                            actualFoodEaten = actualFood,
                            isManualEntry = isManual,
                            portion = portion
                        )
                    }
                if (_allLogs.value.isEmpty()) {
                    _allLogs.value = mappedCached
                    updateCategorySections()
                    updateMealHistories()
                    refreshTodayMealSlots(context)
                }
            }
        } catch (_: Exception) {}

        // 2. Fetch latest live records from MySQL backend and cache them
        viewModelScope.launch {
            val result = repository.getMealLogs(userId)
            if (result.isSuccess) {
                val remoteLogs = result.getOrNull() ?: emptyList()
                session.saveCachedMealLogs(userId, remoteLogs)
                val mapped = remoteLogs
                    .filter { !deletedIds.contains(it.id) }
                    .map { log ->
                        val status = extractStatusFromNotes(log.notes)
                        val isManual = status == "Manual Entry" || status.equals("Historical", ignoreCase = true) ||
                                (log.notes?.contains("Historical", ignoreCase = true) == true) ||
                                (log.notes?.contains("Manual", ignoreCase = true) == true)
                        val recMeal = if (!isManual) extractAiRecommendedFromNotes(log.notes, log.mealTitle, status) else null
                        val actualFood = extractActualFoodFromNotes(log.notes, log.mealTitle, status)
                        val portion = extractPortionFromNotes(log.notes)
                        val userNotes = extractUserNotesFromNotes(log.notes)
                        LoggedMealItem(
                            id = log.id,
                            category = normalizeCategory(log.mealCategory),
                            categoryTime = "${normalizeCategory(log.mealCategory)} · ${log.loggedDate}",
                            title = log.mealTitle,
                            statusTag = if (isManual) "Manual Entry" else status,
                            isHistorical = isManual,
                            subtitle = userNotes,
                            date = log.loggedDate,
                            aiRecommendedMeal = recMeal,
                            actualFoodEaten = actualFood,
                            isManualEntry = isManual,
                            portion = portion
                        )
                    }
                _allLogs.value = mapped
                updateCategorySections()
                updateMealHistories()
                refreshTodayMealSlots(context)
            }
        }
    }

    private fun normalizeCategory(category: String): String {
        return when {
            category.contains("break", ignoreCase = true) -> "Breakfast"
            category.contains("lunch", ignoreCase = true) -> "Lunch"
            category.contains("snack", ignoreCase = true) -> "Snacks"
            category.contains("din", ignoreCase = true) -> "Dinner"
            else -> category.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
    }

    private fun extractStatusFromNotes(notes: String?): String {
        if (notes.isNullOrBlank()) return "Followed"
        return when {
            notes.contains("Manual Entry", ignoreCase = true) || notes.contains("Manual", ignoreCase = true) -> "Manual Entry"
            notes.contains("Historical", ignoreCase = true) -> "Manual Entry"
            notes.contains("Skipped", ignoreCase = true) -> "Skipped"
            notes.contains("Not Followed", ignoreCase = true) -> "Not Followed"
            notes.contains("Replaced", ignoreCase = true) -> "Replaced"
            notes.contains("Followed", ignoreCase = true) -> "Followed"
            else -> "Logged"
        }
    }

    private fun extractPortionFromNotes(notes: String?): String? {
        if (notes.isNullOrBlank()) return null
        val match = Regex("Portion:\\s*([^|]+)", RegexOption.IGNORE_CASE).find(notes)
        return match?.groupValues?.get(1)?.trim()?.ifBlank { null }
    }

    private fun extractUserNotesFromNotes(notes: String?): String? {
        if (notes.isNullOrBlank()) return null
        val match = Regex("Notes:\\s*(.+)", RegexOption.IGNORE_CASE).find(notes)
        val extracted = match?.groupValues?.get(1)?.trim()
        if (!extracted.isNullOrBlank()) return extracted
        return cleanNotes(notes)
    }

    private fun extractAiRecommendedFromNotes(notes: String?, fallbackTitle: String, status: String): String? {
        if (notes.isNullOrBlank()) {
            return if (status.equals("Followed", ignoreCase = true)) fallbackTitle else null
        }
        val match = Regex("Recommended:\\s*([^|]+)", RegexOption.IGNORE_CASE).find(notes)
        val extracted = match?.groupValues?.get(1)?.trim()
        return if (!extracted.isNullOrBlank()) extracted else if (status.equals("Followed", ignoreCase = true)) fallbackTitle else null
    }

    private fun extractActualFoodFromNotes(notes: String?, fallbackTitle: String, status: String): String {
        if (status.equals("Skipped", ignoreCase = true)) return "None (Skipped)"
        if (notes.isNullOrBlank()) return fallbackTitle
        val match = Regex("Actual:\\s*([^|]+)", RegexOption.IGNORE_CASE).find(notes)
        val extracted = match?.groupValues?.get(1)?.trim()
        return if (!extracted.isNullOrBlank()) extracted else fallbackTitle
    }

    fun refreshTodayMealSlots(context: Context? = currentContext) {
        val session = try {
            if (context != null) SessionManager.getInstance(context) else null
        } catch (_: Exception) {
            null
        }

        val preferredStyle = session?.getPreferredMealStyle() ?: "Indian · Home-style"
        val dietaryPref = session?.getDietaryPreference() ?: "Vegetarian"
        val isVeg = dietaryPref.contains("Vegetarian", ignoreCase = true)
        val allergies = (session?.getFoodAllergies() ?: "Peanuts").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val restrictions = (session?.getFoodRestrictions() ?: "No eggs").split(",").map { it.trim() }.filter { it.isNotBlank() }
        val disliked = (session?.getDislikedFoods() ?: "Mushrooms").split(",").map { it.trim() }.filter { it.isNotBlank() }

        val rawDiagnosis = session?.getPreviousPcosDiagnosis()
        val scenario = if (com.simats.enhancedcyclecareai.domain.nutrition.UserScenarioClassifier.isConfirmedPcosDiagnosis(rawDiagnosis)) {
            com.simats.enhancedcyclecareai.domain.nutrition.MenstrualHealthScenario.SCENARIO_C_DIAGNOSED_PCOS
        } else {
            com.simats.enhancedcyclecareai.domain.nutrition.MenstrualHealthScenario.SCENARIO_A_GENERAL
        }

        val catalogMeals = CuisineMealCatalog.getRecommendedMeals(
            scenario = scenario,
            cuisine = preferredStyle,
            isVegetarian = isVeg,
            allergies = allergies,
            restrictions = restrictions,
            disliked = disliked
        )

        val todayStr = apiDateFormat.format(Date())
        val logsToday = _allLogs.value.filter { it.date == todayStr }

        val categories = listOf("Breakfast", "Lunch", "Snacks", "Dinner")
        val slots = categories.map { cat ->
            val sessionKey = when {
                cat.contains("break", ignoreCase = true) -> "BREAKFAST"
                cat.contains("lunch", ignoreCase = true) -> "LUNCH"
                cat.contains("snack", ignoreCase = true) -> "SNACK"
                cat.contains("din", ignoreCase = true) -> "DINNER"
                else -> cat.uppercase(Locale.ENGLISH)
            }

            val activeTitle = session?.getActiveMealSlot(sessionKey)
                ?: session?.getMealSlotPreference(sessionKey)
                ?: catalogMeals.firstOrNull { it.category.equals(sessionKey, ignoreCase = true) }?.title
                ?: when (sessionKey) {
                    "BREAKFAST" -> "Idli with Sambar & Vegetable Side"
                    "LUNCH" -> "Steamed Rice with Dal Tadka & Beans Poriyal"
                    "SNACK" -> "Spiced Chickpea & Moong Sundal"
                    else -> "Vegetable Moong Dal Khichdi with Curd"
                }

            val iconRes = CuisineMealCatalog.getFoodImageRes(activeTitle)
            val existingLog = logsToday.firstOrNull { it.category.equals(cat, ignoreCase = true) }

            if (existingLog != null) {
                TodayMealSlotItem(
                    category = cat,
                    recommendedMealTitle = existingLog.aiRecommendedMeal ?: activeTitle,
                    foodImageRes = iconRes,
                    currentStatus = existingLog.statusTag,
                    actualFoodEaten = if (existingLog.statusTag.equals("Skipped", ignoreCase = true)) "" else (existingLog.actualFoodEaten ?: existingLog.title),
                    existingLogId = existingLog.id,
                    isSaved = true
                )
            } else {
                TodayMealSlotItem(
                    category = cat,
                    recommendedMealTitle = activeTitle,
                    foodImageRes = iconRes,
                    currentStatus = null,
                    actualFoodEaten = "",
                    existingLogId = null,
                    isSaved = false
                )
            }
        }

        _uiState.value = _uiState.value.copy(todayMealSlots = slots)
    }

    fun onSaveDailyMealSlot(
        context: Context? = null,
        category: String,
        status: String,
        actualFoodInput: String
    ) {
        val todayStr = apiDateFormat.format(Date())
        val slot = _uiState.value.todayMealSlots.firstOrNull { it.category.equals(category, ignoreCase = true) }
        val recommendedTitle = slot?.recommendedMealTitle ?: "Recommended Meal"

        val finalActualFood = when (status) {
            "Followed" -> recommendedTitle
            "Skipped" -> "Skipped"
            else -> actualFoodInput.trim()
        }

        if ((status == "Not Followed" || status == "Replaced") && finalActualFood.isBlank()) {
            _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast("Please enter the food you actually ate"))
            return
        }

        val userId = if (context != null) {
            try {
                SessionManager.getInstance(context).getUserId()
            } catch (_: Exception) {
                -1
            }
        } else {
            -1
        }

        val combinedNotes = buildString {
            append("Status: ").append(status)
            append(" | Recommended: ").append(recommendedTitle)
            append(" | Actual: ").append(if (status == "Skipped") "None (Skipped)" else finalActualFood)
        }

        // Check if there is an existing log for today and this category
        val existingItem = _allLogs.value.firstOrNull {
            it.date == todayStr && it.category.equals(category, ignoreCase = true)
        }

        val newId = existingItem?.id ?: generateUniqueLocalId()
        val localItem = LoggedMealItem(
            id = newId,
            category = normalizeCategory(category),
            categoryTime = "${normalizeCategory(category)} · $todayStr",
            title = if (status == "Skipped") "Skipped" else finalActualFood,
            statusTag = status,
            isHistorical = false,
            subtitle = "Recommended: $recommendedTitle",
            date = todayStr,
            aiRecommendedMeal = recommendedTitle,
            actualFoodEaten = if (status == "Skipped") "None (Skipped)" else finalActualFood
        )

        // Update _allLogs immediately: replace if existing, prepend if new
        _allLogs.value = if (existingItem != null) {
            _allLogs.value.map { if (it.id == existingItem.id) localItem else it }
        } else {
            listOf(localItem) + _allLogs.value
        }

        updateCategorySections()
        updateMealHistories()
        refreshTodayMealSlots(context)

        if (userId > 0) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isSavingMeal = true)

                // If existing item had a server ID, mark it deleted locally so duplicate isn't shown
                if (existingItem != null && existingItem.id > 0 && context != null) {
                    try {
                        SessionManager.getInstance(context).markMealDeleted(userId, existingItem.id)
                    } catch (_: Exception) {}
                }

                val result = repository.logMeal(
                    userId = userId,
                    title = if (status == "Skipped") "Skipped" else finalActualFood,
                    category = category,
                    date = todayStr,
                    notes = combinedNotes
                )

                if (result.isSuccess) {
                    val serverId = result.getOrNull()?.id
                    if (serverId != null && serverId > 0) {
                        _allLogs.value = _allLogs.value.map {
                            if (it.id == localItem.id) it.copy(id = serverId) else it
                        }
                        updateCategorySections()
                        updateMealHistories()
                        refreshTodayMealSlots(context)
                    }
                    _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast("$category recorded as $status!"))
                } else {
                    _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast("Recorded locally. Syncing will occur when online."))
                }

                _uiState.value = _uiState.value.copy(isSavingMeal = false)
            }
        } else {
            _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast("$category recorded as $status!"))
        }
    }

    private fun cleanNotes(notes: String?): String? {
        if (notes.isNullOrBlank()) return null
        return notes
            .replace(Regex("Status:\\s*(Manual Entry|Historical|Not Followed|Followed|Skipped|Replaced|Logged)\\.?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("Type:\\s*Manual Entry(\\|)?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("Portion:\\s*[^|]+(\\|)?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("Recommended:\\s*[^|]+(\\|)?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("Actual:\\s*[^|]+(\\|)?", RegexOption.IGNORE_CASE), "")
            .trim()
            .ifBlank { null }
    }

    private fun updateCategorySections() {
        val selectedDate = _uiState.value.selectedDateString
        val selectedCat = _uiState.value.selectedCategory
        val logsForDate = _allLogs.value.filter { it.date == selectedDate }

        val categoriesToDisplay = if (selectedCat == "All") {
            listOf("Breakfast", "Lunch", "Snacks", "Dinner")
        } else {
            listOf(selectedCat)
        }

        val sections = categoriesToDisplay.map { cat ->
            val mealsInCat = logsForDate.filter { it.category.equals(cat, ignoreCase = true) }
            MealCategorySection(
                categoryName = cat,
                meals = mealsInCat,
                emptyMessage = "No $cat logged for this day."
            )
        }

        val totalLogged = logsForDate.size
        val followedCount = logsForDate.count { it.statusTag.equals("Followed", ignoreCase = true) }
        val replacedCount = logsForDate.count { it.statusTag.equals("Replaced", ignoreCase = true) }
        val skippedCount = logsForDate.count { it.statusTag.equals("Skipped", ignoreCase = true) }

        _uiState.value = _uiState.value.copy(
            categorySections = sections,
            loggedSlotsValue = "$totalLogged logged",
            loggedSlotsSub = "For selected date",
            followedValue = "$followedCount",
            followedSub = "$replacedCount replaced Â· $skippedCount skipped"
        )
    }

    private fun updateMealHistories() {
        val displayDateFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)
        val apiFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

        val grouped = _allLogs.value.groupBy { it.date }
        val sortedDates = grouped.keys.sortedDescending()

        val histories = sortedDates.map { dateStr ->
            val meals = grouped[dateStr] ?: emptyList()
            val formattedDate = try {
                val parsed = apiFormat.parse(dateStr)
                if (parsed != null) displayDateFormat.format(parsed) else dateStr
            } catch (_: Exception) {
                dateStr
            }
            DailyMealHistory(
                dateString = dateStr,
                displayDate = formattedDate,
                totalMeals = meals.size,
                breakfastMeals = meals.filter { it.category.equals("Breakfast", ignoreCase = true) },
                lunchMeals = meals.filter { it.category.equals("Lunch", ignoreCase = true) },
                snacksMeals = meals.filter { it.category.equals("Snacks", ignoreCase = true) },
                dinnerMeals = meals.filter { it.category.equals("Dinner", ignoreCase = true) },
                allMeals = meals,
                hasHistoricalEntries = meals.any { it.isHistorical }
            )
        }

        _uiState.value = _uiState.value.copy(mealHistories = histories)
    }

    fun onCategorySelected(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        updateCategorySections()
    }

    fun onDaySelected(dateString: String) {
        val updatedDays = _uiState.value.days.map { it.copy(isSelected = it.dateString == dateString) }
        _uiState.value = _uiState.value.copy(
            days = updatedDays,
            selectedDateString = dateString
        )
        updateCategorySections()
    }

    fun previousWeek() {
        currentCalendar.add(Calendar.WEEK_OF_YEAR, -1)
        computeWeekDays(_uiState.value.selectedDateString)
    }

    fun nextWeek() {
        currentCalendar.add(Calendar.WEEK_OF_YEAR, 1)
        computeWeekDays(_uiState.value.selectedDateString)
    }

    fun onDateSelectedFromCalendar(dateString: String) {
        try {
            val parsed = apiDateFormat.parse(dateString)
            if (parsed != null) {
                currentCalendar.time = parsed
                computeWeekDays(dateString)
            }
        } catch (_: Exception) {}
    }

    fun onOpenAddMealDialog(
        category: String = "Breakfast",
        mode: MealEntryMode = MealEntryMode.DAILY,
        date: String? = null
    ) {
        _uiState.value = _uiState.value.copy(
            isAddMealDialogVisible = true,
            prefilledCategory = category,
            entryMode = mode,
            prefilledDate = date ?: _uiState.value.selectedDateString.ifBlank { apiDateFormat.format(Date()) }
        )
    }

    fun setEntryMode(mode: MealEntryMode) {
        _uiState.value = _uiState.value.copy(entryMode = mode)
    }

    fun onCloseAddMealDialog() {
        _uiState.value = _uiState.value.copy(isAddMealDialogVisible = false)
    }

    fun onSaveMeal(
        context: Context? = null,
        mealTitle: String,
        mealCategory: String,
        status: String,
        notes: String,
        date: String? = null,
        isHistorical: Boolean = false,
        portion: String = ""
    ) {
        val isManual = isHistorical || status.equals("Manual Entry", ignoreCase = true)
        val isSkipped = !isManual && status.equals("Skipped", ignoreCase = true)
        val finalTitle = if (isSkipped) {
            if (mealTitle.isBlank()) "Skipped" else mealTitle.trim()
        } else {
            mealTitle.trim()
        }

        if (!isSkipped && finalTitle.isBlank()) {
            _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast("Please enter food or meal name"))
            return
        }

        val userId = if (context != null) {
            try {
                SessionManager.getInstance(context).getUserId()
            } catch (_: Exception) {
                -1
            }
        } else {
            -1
        }

        val effectiveDate = if (!date.isNullOrBlank()) {
            date
        } else {
            _uiState.value.selectedDateString.ifBlank { apiDateFormat.format(Date()) }
        }

        val effectiveStatus = if (isManual) "Manual Entry" else status
        val combinedNotes = buildString {
            append("Status: ").append(effectiveStatus)
            if (portion.isNotBlank()) {
                append(" | Portion: ").append(portion.trim())
            }
            if (notes.isNotBlank()) {
                append(" | Notes: ").append(notes.trim())
            }
        }

        val localItem = LoggedMealItem(
            id = generateUniqueLocalId(),
            category = normalizeCategory(mealCategory),
            categoryTime = "${normalizeCategory(mealCategory)} · $effectiveDate",
            title = finalTitle,
            statusTag = effectiveStatus,
            isHistorical = isManual,
            isManualEntry = isManual,
            subtitle = if (notes.isNotBlank()) notes.trim() else null,
            date = effectiveDate,
            aiRecommendedMeal = if (!isManual && status.equals("Followed", ignoreCase = true)) finalTitle else null,
            actualFoodEaten = if (isSkipped) "None (Skipped)" else finalTitle,
            portion = portion.trim().ifBlank { null }
        )

        // Optimistically add to list synchronously
        _allLogs.value = listOf(localItem) + _allLogs.value
        updateCategorySections()
        updateMealHistories()
        refreshTodayMealSlots(context)

        _uiState.value = _uiState.value.copy(
            isSavingMeal = false,
            isAddMealDialogVisible = false
        )

        if (userId > 0) {
            viewModelScope.launch {
                val result = repository.logMeal(
                    userId = userId,
                    title = finalTitle,
                    category = mealCategory,
                    date = effectiveDate,
                    notes = combinedNotes
                )
                if (result.isSuccess) {
                    val serverId = result.getOrNull()?.id
                    if (serverId != null && serverId > 0) {
                        _allLogs.value = _allLogs.value.map {
                            if (it.id == localItem.id) it.copy(id = serverId) else it
                        }
                        updateCategorySections()
                        updateMealHistories()
                    }
                    _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast(
                        if (isManual) "Manual historical meal recorded!" else if (isSkipped) "Meal marked as skipped." else "Meal logged successfully!"
                    ))
                } else {
                    _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast("Logged locally. Syncing will occur when online."))
                }
            }
        } else {
            _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast(
                if (isManual) "Manual historical meal recorded!" else "Meal recorded!"
            ))
        }
    }

    fun onOpenEditMealDialog(meal: LoggedMealItem) {
        _uiState.value = _uiState.value.copy(
            isEditMealDialogVisible = true,
            editingMeal = meal
        )
    }

    fun onCloseEditMealDialog() {
        _uiState.value = _uiState.value.copy(
            isEditMealDialogVisible = false,
            editingMeal = null
        )
    }

    fun onUpdateMeal(
        context: Context? = null,
        mealId: Int,
        newTitle: String,
        newCategory: String,
        newStatus: String,
        newNotes: String,
        newDate: String,
        isHistorical: Boolean = false,
        newPortion: String = ""
    ) {
        val isManual = isHistorical || newStatus.equals("Manual Entry", ignoreCase = true)
        val isSkipped = !isManual && newStatus.equals("Skipped", ignoreCase = true)
        val finalTitle = if (isSkipped) {
            if (newTitle.isBlank()) "Skipped" else newTitle.trim()
        } else {
            newTitle.trim()
        }

        if (!isSkipped && finalTitle.isBlank()) {
            _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast("Please enter food or meal name"))
            return
        }

        val cleanCat = normalizeCategory(newCategory)
        val effectiveStatus = if (isManual) "Manual Entry" else newStatus
        val updatedLogs = _allLogs.value.map { item ->
            if (item.id == mealId) {
                item.copy(
                    title = finalTitle,
                    category = cleanCat,
                    categoryTime = "$cleanCat · $newDate",
                    statusTag = effectiveStatus,
                    isHistorical = isManual || item.isHistorical,
                    isManualEntry = isManual || item.isManualEntry,
                    subtitle = newNotes.trim().ifBlank { null },
                    date = newDate,
                    actualFoodEaten = if (isSkipped) "None (Skipped)" else finalTitle,
                    portion = newPortion.trim().ifBlank { null },
                    aiRecommendedMeal = if (isManual || item.isManualEntry) null else item.aiRecommendedMeal
                )
            } else {
                item
            }
        }
        _allLogs.value = updatedLogs
        updateCategorySections()
        updateMealHistories()
        refreshTodayMealSlots(context)

        _uiState.value = _uiState.value.copy(
            isEditMealDialogVisible = false,
            editingMeal = null
        )

        val userId = if (context != null) {
            try {
                SessionManager.getInstance(context).getUserId()
            } catch (_: Exception) {
                -1
            }
        } else {
            -1
        }

        if (userId > 0) {
            viewModelScope.launch {
                val combinedNotes = buildString {
                    append("Status: ").append(effectiveStatus)
                    if (newPortion.isNotBlank()) {
                        append(" | Portion: ").append(newPortion.trim())
                    }
                    if (newNotes.isNotBlank()) {
                        append(" | Notes: ").append(newNotes.trim())
                    }
                }
                repository.logMeal(
                    userId = userId,
                    title = finalTitle,
                    category = newCategory,
                    date = newDate,
                    notes = combinedNotes
                )
            }
        }

        _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast(
            if (isManual) "Manual meal entry updated!" else "Meal updated successfully!"
        ))
    }

    fun onDeleteMeal(context: Context? = null, mealId: Int) {
        val userId = if (context != null) {
            try {
                SessionManager.getInstance(context).getUserId()
            } catch (_: Exception) {
                -1
            }
        } else {
            -1
        }
        if (userId > 0 && context != null) {
            try {
                SessionManager.getInstance(context).markMealDeleted(userId, mealId)
            } catch (_: Exception) {}
        }
        _allLogs.value = _allLogs.value.filter { it.id != mealId }
        updateCategorySections()
        updateMealHistories()
        refreshTodayMealSlots(context)
        _uiEvent.tryEmit(MealAndNutritionLogUiEvent.ShowToast("Meal deleted."))
    }

    fun onSelectDateFromHistory(dateString: String) {
        onDateSelectedFromCalendar(dateString)
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(MealAndNutritionLogUiEvent.NavigateBack)
        }
    }

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
}
