package com.simats.enhancedcyclecareai.ui.screens.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.data.repository.LifestyleRepository
import com.simats.enhancedcyclecareai.data.repository.ProfileRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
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
import java.util.concurrent.TimeUnit

data class RecentRecord(
    val title: String,
    val subtitle: String,
    val actionText: String,
    val isPinkIcon: Boolean
)

sealed interface HomeUiEvent {
    data class NavigateToFeature(val featureName: String) : HomeUiEvent
    data class NavigateToTab(val tabName: String) : HomeUiEvent
    data object NavigateBack : HomeUiEvent
}

class HomeViewModel @JvmOverloads constructor(
    private val profileRepository: ProfileRepository = ProfileRepository(),
    private val cycleRepository: CycleRepository = CycleRepository(),
    private val lifestyleRepository: LifestyleRepository = LifestyleRepository()
) : ViewModel() {

    private val _userName = MutableStateFlow("Ananya")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _currentDateText = MutableStateFlow(getCurrentDateString())
    val currentDateText: StateFlow<String> = _currentDateText.asStateFlow()

    private val _cycleDay = MutableStateFlow(1)
    val cycleDay: StateFlow<Int> = _cycleDay.asStateFlow()

    private val _lastPeriodText = MutableStateFlow("Not recorded")
    val lastPeriodText: StateFlow<String> = _lastPeriodText.asStateFlow()

    private val _nextPeriodText = MutableStateFlow("Add records to estimate")
    val nextPeriodText: StateFlow<String> = _nextPeriodText.asStateFlow()

    private val _selectedTab = MutableStateFlow("Home")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _userExperienceType = MutableStateFlow(SessionManager.UserExperienceType.GENERAL_MENSTRUAL_HEALTH)
    val userExperienceType: StateFlow<SessionManager.UserExperienceType> = _userExperienceType.asStateFlow()

    private fun getCurrentDateString(): String {
        val sdf = SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH)
        return sdf.format(Date()).uppercase(Locale.ENGLISH)
    }

    fun loadUserData(context: Context) {
        val session = try {
            SessionManager.getInstance(context)
        } catch (_: Exception) {
            null
        }

        if (session != null) {
            _userExperienceType.value = session.getUserExperienceType()
            session.getUserFullName()?.let { if (it.isNotBlank()) _userName.value = it }

            val sessionPeriod = session.getMostRecentPeriod()
            val sessionPeriodLengthStr = session.getPeriodLength()
            val sessionCycleLengthStr = session.getTypicalCycleLength()

            val cachedPeriodLength = parseDigits(sessionPeriodLengthStr) ?: 7
            val cachedCycleLength = parseDigits(sessionCycleLengthStr) ?: 34

            // Fast display from cached session baseline
            if (!sessionPeriod.isNullOrBlank()) {
                computeAndSetCycleInfo(
                    startDateStr = sessionPeriod,
                    periodLengthDays = cachedPeriodLength,
                    cycleLengthDays = cachedCycleLength,
                    actualEndDateStr = null
                )
            }

            val symptomTitle = session.getRecentSymptomTitle()
            val symptomSubtitle = session.getRecentSymptomSubtitle()
            val localLifestyle = session.getAllLifestyleRecords().firstOrNull()
            val lifestyleTitle = if (localLifestyle != null) {
                "${localLifestyle.sleepHours} ${if (localLifestyle.sleepHours == 1) "hour" else "hours"} of sleep"
            } else {
                session.getRecentLifestyleTitle()
            }
            val lifestyleSubtitle = if (localLifestyle != null) {
                val stressLabel = when (localLifestyle.stressLevel) {
                    0 -> "very low"
                    1 -> "low"
                    2 -> "mild"
                    3 -> "moderate"
                    4 -> "high"
                    5 -> "very high"
                    else -> "moderate"
                }
                "${localLifestyle.date.substringBefore("·").trim()} · $stressLabel stress"
            } else {
                session.getRecentLifestyleSubtitle()
            }

            _recentRecords.value = listOf(
                RecentRecord(
                    title = symptomTitle,
                    subtitle = symptomSubtitle,
                    actionText = "View",
                    isPinkIcon = true
                ),
                RecentRecord(
                    title = lifestyleTitle,
                    subtitle = lifestyleSubtitle,
                    actionText = if (localLifestyle != null) "Edit" else "Log",
                    isPinkIcon = false
                )
            )

            val userId = session.getUserId()
            if (userId > 0) {
                viewModelScope.launch {
                    try {
                        val profileRes = profileRepository.fetchProfile(userId)
                        val cycleRes = cycleRepository.getCycleHistory(userId)
                        val lifestyleRes = lifestyleRepository.getLifestyleHistory(userId)
                        lifestyleRes.getOrNull()?.let { apiList ->
                            val mapped = apiList.map { LifestyleRepository.toSessionRecord(it) }
                            session.cacheSyncedLifestyleRecords(userId, mapped)
                            val newest = session.getAllLifestyleRecords().firstOrNull()
                            if (newest != null) {
                                val stressLabel = when (newest.stressLevel) {
                                    0 -> "very low"
                                    1 -> "low"
                                    2 -> "mild"
                                    3 -> "moderate"
                                    4 -> "high"
                                    5 -> "very high"
                                    else -> "moderate"
                                }
                                _recentRecords.value = listOf(
                                    _recentRecords.value.first(),
                                    RecentRecord(
                                        title = "${newest.sleepHours} ${if (newest.sleepHours == 1) "hour" else "hours"} of sleep",
                                        subtitle = "${newest.date.substringBefore("·").trim()} · $stressLabel stress",
                                        actionText = "Edit",
                                        isPinkIcon = false
                                    )
                                )
                            }
                        }

                        val profileData = profileRes.getOrNull()?.profile
                        if (profileData != null) {
                            if (!profileData.fullName.isNullOrBlank()) {
                                _userName.value = profileData.fullName
                            }
                            if (!profileData.cycleLength.isNullOrBlank()) {
                                session.saveTypicalCycleLength(profileData.cycleLength)
                            }
                            if (!profileData.periodLength.isNullOrBlank()) {
                                session.savePeriodLength(profileData.periodLength)
                            }
                            if (!profileData.mostRecentPeriod.isNullOrBlank()) {
                                session.saveMostRecentPeriod(profileData.mostRecentPeriod)
                            }
                            session.saveDietaryProfile(
                                dietaryPreference = profileData.dietaryPreference,
                                foodAllergies = profileData.foodAllergies,
                                foodRestrictions = profileData.foodRestrictions,
                                preferredMealStyle = profileData.preferredMealStyle,
                                eatingStyle = profileData.eatingStyle,
                                dislikedFoods = profileData.dislikedFoods,
                                prepTime = profileData.prepTime
                            )
                            val remoteDiagnosis = profileData.previousPcosDiagnosis?.trim()?.ifBlank { null }
                            session.savePreviousPcosDiagnosis(userId, remoteDiagnosis)
                            _userExperienceType.value = session.getUserExperienceType()
                        }

                        val cycles = cycleRes.getOrNull() ?: emptyList()
                        val todayDate = Date()
                        val validCycles = cycles.filter { record ->
                            val d = parseAnyDate(record.periodStartDate)
                            d != null && !d.after(todayDate)
                        }.sortedByDescending { it.periodStartDate }

                        val latestRecord = validCycles.firstOrNull()

                        // Calculate measured interval cycle lengths if actual cycles exist
                        val cycleLengths = mutableListOf<Int>()
                        for (i in 0 until validCycles.size - 1) {
                            val curStart = parseAnyDate(validCycles[i].periodStartDate)
                            val prevStart = parseAnyDate(validCycles[i + 1].periodStartDate)
                            if (curStart != null && prevStart != null) {
                                val diff = TimeUnit.MILLISECONDS.toDays(curStart.time - prevStart.time).toInt()
                                if (diff in 15..90) {
                                    cycleLengths.add(diff)
                                }
                            }
                        }

                        val profileCycleLen = parseDigits(profileData?.cycleLength)
                            ?: parseDigits(session.getTypicalCycleLength())
                            ?: cachedCycleLength

                        val effectiveCycleLength = if (cycleLengths.size >= 2) {
                            cycleLengths.average().toInt()
                        } else if (cycleLengths.size == 1) {
                            cycleLengths.first()
                        } else {
                            profileCycleLen
                        }

                        val effectivePeriodLength = parseDigits(profileData?.periodLength)
                            ?: parseDigits(session.getPeriodLength())
                            ?: cachedPeriodLength

                        val activeOrLatestStartDate = latestRecord?.periodStartDate
                            ?: session.getMostRecentPeriod()
                            ?: profileData?.mostRecentPeriod

                        val activeOrLatestEndDate = latestRecord?.periodEndDate

                        computeAndSetCycleInfo(
                            startDateStr = activeOrLatestStartDate,
                            periodLengthDays = effectivePeriodLength,
                            cycleLengthDays = effectiveCycleLength,
                            actualEndDateStr = activeOrLatestEndDate
                        )
                    } catch (_: Exception) {}
                }
            }
        }

        _currentDateText.value = getCurrentDateString()
    }

    fun computeAndSetCycleInfo(
        startDateStr: String?,
        periodLengthDays: Int,
        cycleLengthDays: Int,
        actualEndDateStr: String? = null,
        referenceDate: Date = Date()
    ) {
        if (startDateStr.isNullOrBlank()) return

        val startDate = parseAnyDate(startDateStr) ?: return
        val calStart = Calendar.getInstance().apply { time = startDate }

        val calEnd = if (!actualEndDateStr.isNullOrBlank()) {
            val parsedEnd = parseAnyDate(actualEndDateStr)
            if (parsedEnd != null) {
                Calendar.getInstance().apply { time = parsedEnd }
            } else {
                (calStart.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_MONTH, periodLengthDays - 1)
                }
            }
        } else {
            (calStart.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, periodLengthDays - 1)
            }
        }

        val startDay = calStart.get(Calendar.DAY_OF_MONTH)
        val endDay = calEnd.get(Calendar.DAY_OF_MONTH)
        val monthFmt = SimpleDateFormat("MMM", Locale.ENGLISH)
        val startMonth = monthFmt.format(calStart.time)
        val endMonth = monthFmt.format(calEnd.time)

        val rangeStr = if (startMonth == endMonth) {
            "$startDay-$endDay $startMonth"
        } else {
            "$startDay $startMonth - $endDay $endMonth"
        }
        _lastPeriodText.value = rangeStr

        // Normalize time components to midnight for accurate day calculations
        val calRef = Calendar.getInstance().apply {
            time = referenceDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val calStartZero = (calStart.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val diffMs = calRef.timeInMillis - calStartZero.timeInMillis
        val daysPassed = TimeUnit.MILLISECONDS.toDays(diffMs).toInt() + 1
        _cycleDay.value = if (daysPassed > 0) daysPassed else 1

        // Estimate next period start date using cycleLengthDays (e.g. 34 days)
        val calNext = (calStart.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, cycleLengthDays)
        }
        val calNextZero = (calNext.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val dayMonthFmt = SimpleDateFormat("d MMM", Locale.ENGLISH)
        val nextDateStr = dayMonthFmt.format(calNext.time)

        val diffNextMs = calNextZero.timeInMillis - calRef.timeInMillis
        val daysUntil = TimeUnit.MILLISECONDS.toDays(diffNextMs).toInt()

        val daysUntilStr = when {
            daysUntil > 1 -> "in $daysUntil days"
            daysUntil == 1 -> "tomorrow"
            daysUntil == 0 -> "today"
            daysUntil == -1 -> "1 day overdue"
            daysUntil in -60..-2 -> "${-daysUntil} days overdue"
            else -> "Estimated"
        }

        _nextPeriodText.value = if (daysUntilStr == "Estimated") {
            "$nextDateStr (Estimated)"
        } else {
            "$nextDateStr · $daysUntilStr"
        }
    }

    private fun parseDigits(str: String?): Int? {
        if (str.isNullOrBlank()) return null
        val digits = str.filter { it.isDigit() }
        return digits.toIntOrNull()
    }

    private fun parseAnyDate(dateStr: String): Date? {
        val formats = arrayOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH),
            SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("d MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH),
            SimpleDateFormat("MMMM d, yyyy", Locale.ENGLISH),
            SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH),
            SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH)
        )
        for (fmt in formats) {
            try {
                val d = fmt.parse(dateStr)
                if (d != null) return d
            } catch (_: Exception) {}
        }
        return null
    }

    private val _recentRecords = MutableStateFlow(
        listOf(
            RecentRecord(
                title = "Mild fatigue",
                subtitle = "Yesterday · 2/10 severity",
                actionText = "View",
                isPinkIcon = true
            ),
            RecentRecord(
                title = "6.5 hours of sleep",
                subtitle = "Last night · moderate stress",
                actionText = "Edit",
                isPinkIcon = false
            )
        )
    )
    val recentRecords: StateFlow<List<RecentRecord>> = _recentRecords.asStateFlow()

    private val _uiEvent = MutableSharedFlow<HomeUiEvent>()
    val uiEvent: SharedFlow<HomeUiEvent> = _uiEvent.asSharedFlow()

    fun onTabSelected(tabName: String) {
        _selectedTab.value = tabName
        viewModelScope.launch {
            _uiEvent.emit(HomeUiEvent.NavigateToTab(tabName))
        }
    }

    fun onFeatureClicked(featureName: String) {
        viewModelScope.launch {
            _uiEvent.emit(HomeUiEvent.NavigateToFeature(featureName))
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _uiEvent.emit(HomeUiEvent.NavigateBack)
        }
    }
}
