package com.simats.enhancedcyclecareai.domain.guidance

import androidx.annotation.DrawableRes
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.data.session.SessionManager.ExerciseLogRecord
import com.simats.enhancedcyclecareai.data.session.SessionManager.LifestyleRecord
import com.simats.enhancedcyclecareai.domain.analysis.ProlongedCycleEvaluator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class PhysicalActivityCategory(
    val id: String,
    val titleEn: String,
    val titleTa: String,
    val subtitleEn: String,
    val subtitleTa: String,
    val suggestedMinutesRange: String,
    @DrawableRes val coverPhotoRes: Int,
    @DrawableRes val iconRes: Int,
    val durationOptionsMinutes: List<Int>
) {
    WALKING(
        id = "WALKING",
        titleEn = "Walking",
        titleTa = "நடைபயிற்சி",
        subtitleEn = "Gentle outdoor or indoor low-impact walks",
        subtitleTa = "மென்மையான வெளிப்புற அல்லது வீட்டு நடைபயிற்சி",
        suggestedMinutesRange = "10–25 min",
        coverPhotoRes = R.drawable.photo_ex_walking,
        iconRes = R.drawable.ic_lifestyle,
        durationOptionsMinutes = listOf(10, 15, 20, 25, 30)
    ),
    PCOS_EXERCISES(
        id = "PCOS_EXERCISES",
        titleEn = "PCOS-Supportive Exercises",
        titleTa = "PCOS ஆதரவு பயிற்சிகள்",
        subtitleEn = "Low-strain pelvic & gentle strength movements",
        subtitleTa = "குறைந்த அழுத்த இடுப்பு மற்றும் வலிமைப் பயிற்சிகள்",
        suggestedMinutesRange = "10–20 min",
        coverPhotoRes = R.drawable.photo_ex_pelvic_tilt,
        iconRes = R.drawable.ic_sparkles,
        durationOptionsMinutes = listOf(10, 15, 20, 25)
    ),
    YOGA_STRETCHING(
        id = "YOGA_STRETCHING",
        titleEn = "Yoga & Stretching",
        titleTa = "யோகா & நீட்சிப் பயிற்சிகள்",
        subtitleEn = "Calming yoga postures, hip & spine stretches",
        subtitleTa = "மன அமைதி தரும் யோகா மற்றும் உடல் நீட்சி",
        suggestedMinutesRange = "10–20 min",
        coverPhotoRes = R.drawable.photo_ex_butterfly,
        iconRes = R.drawable.ic_leaf,
        durationOptionsMinutes = listOf(10, 15, 20, 25)
    ),
    BREATHING_RELAXATION(
        id = "BREATHING_RELAXATION",
        titleEn = "Breathing & Relaxation",
        titleTa = "மூச்சு & மன அமைதிப் பயிற்சி",
        subtitleEn = "Stress-easing breathwork and progressive relaxation",
        subtitleTa = "மன அழுத்தம் குறைக்கும் சுவாச மற்றும் தளர்வுப் பயிற்சி",
        suggestedMinutesRange = "5–10 min",
        coverPhotoRes = R.drawable.photo_ex_breathing,
        iconRes = R.drawable.ic_clock,
        durationOptionsMinutes = listOf(5, 8, 10, 15)
    ),
    REST_DAY(
        id = "REST_DAY",
        titleEn = "Rest Day",
        titleTa = "ஓய்வு நாள்",
        subtitleEn = "Balanced recovery break without workout pressure",
        subtitleTa = "உடல் ஓய்வு மற்றும் மன புத்துணர்ச்சிக்கான நாள்",
        suggestedMinutesRange = "Recovery",
        coverPhotoRes = R.drawable.photo_ex_shavasana,
        iconRes = R.drawable.ic_calendar,
        durationOptionsMinutes = emptyList()
    )
}

data class SelectedActivityPlanItem(
    val exercise: GuidedExerciseItem,
    val plannedMinutes: Int
)

data class CompletedTimedActivityResult(
    val exercise: GuidedExerciseItem,
    val plannedMinutes: Int,
    val actualSeconds: Int,
    val finishedEarly: Boolean
) {
    val actualRoundedMinutes: Int
        get() = if (actualSeconds <= 0) 0 else ((actualSeconds + 59) / 60).coerceAtLeast(1)
}

data class MultiActivityTimerState(
    val queue: List<SelectedActivityPlanItem> = emptyList(),
    val currentIndex: Int = 0,
    val isRunning: Boolean = false,
    val currentElapsedSeconds: Int = 0,
    val currentRemainingSeconds: Int = 0,
    val completedItems: List<CompletedTimedActivityResult> = emptyList(),
    val isFinished: Boolean = false
) {
    val currentItem: SelectedActivityPlanItem?
        get() = queue.getOrNull(currentIndex)

    val totalPlannedSeconds: Int
        get() = queue.sumOf { it.plannedMinutes * 60 }

    val totalCompletedSeconds: Int
        get() = completedItems.sumOf { it.actualSeconds } + if (isFinished) 0 else currentElapsedSeconds
}

/**
 * Pure-Kotlin state machine for single or chained multi-activity sessions with
 * automatic start, pause/resume without reset, early finish, and actual elapsed tracking.
 */
object ActivityTimerReducer {

    fun startSession(items: List<SelectedActivityPlanItem>): MultiActivityTimerState {
        val cleanQueue = items.filter { it.plannedMinutes > 0 }
        val first = cleanQueue.firstOrNull() ?: return MultiActivityTimerState()
        return MultiActivityTimerState(
            queue = cleanQueue,
            currentIndex = 0,
            isRunning = true,
            currentElapsedSeconds = 0,
            currentRemainingSeconds = first.plannedMinutes * 60,
            completedItems = emptyList(),
            isFinished = false
        )
    }

    fun tickOneSecond(state: MultiActivityTimerState): MultiActivityTimerState {
        if (!state.isRunning || state.isFinished || state.currentItem == null) return state
        return state.copy(
            currentElapsedSeconds = state.currentElapsedSeconds + 1,
            currentRemainingSeconds = (state.currentRemainingSeconds - 1).coerceAtLeast(0)
        )
    }

    fun pause(state: MultiActivityTimerState): MultiActivityTimerState =
        if (state.isFinished) state else state.copy(isRunning = false)

    fun resume(state: MultiActivityTimerState): MultiActivityTimerState =
        if (state.isFinished || state.currentItem == null) state else state.copy(isRunning = true)

    fun finishCurrentActivity(
        state: MultiActivityTimerState,
        autoStartNext: Boolean = true
    ): MultiActivityTimerState {
        val active = state.currentItem ?: return state.copy(isRunning = false, isFinished = true)
        val finishedEarly = state.currentElapsedSeconds < active.plannedMinutes * 60
        val recordedResult = CompletedTimedActivityResult(
            exercise = active.exercise,
            plannedMinutes = active.plannedMinutes,
            actualSeconds = state.currentElapsedSeconds,
            finishedEarly = finishedEarly
        )
        val updatedCompleted = state.completedItems + recordedResult
        val nextIndex = state.currentIndex + 1
        val nextItem = state.queue.getOrNull(nextIndex)

        return if (nextItem == null) {
            state.copy(
                isRunning = false,
                completedItems = updatedCompleted,
                isFinished = true
            )
        } else {
            state.copy(
                currentIndex = nextIndex,
                isRunning = autoStartNext,
                currentElapsedSeconds = 0,
                currentRemainingSeconds = nextItem.plannedMinutes * 60,
                completedItems = updatedCompleted,
                isFinished = false
            )
        }
    }
}

object PcosPhysicalActivityHelper {

    fun categoryForExercise(item: GuidedExerciseItem): PhysicalActivityCategory = when (item.category) {
        ExerciseCategoryKey.WALKING_AEROBIC -> PhysicalActivityCategory.WALKING
        ExerciseCategoryKey.STRENGTH -> PhysicalActivityCategory.PCOS_EXERCISES
        ExerciseCategoryKey.YOGA, ExerciseCategoryKey.FLEXIBILITY -> PhysicalActivityCategory.YOGA_STRETCHING
        ExerciseCategoryKey.BREATHING, ExerciseCategoryKey.RELAXATION -> PhysicalActivityCategory.BREATHING_RELAXATION
        ExerciseCategoryKey.ALL -> PhysicalActivityCategory.PCOS_EXERCISES
    }

    fun exercisesForCategory(category: PhysicalActivityCategory): List<GuidedExerciseItem> =
        when (category) {
            PhysicalActivityCategory.REST_DAY -> emptyList()
            else -> PcosExerciseCatalog.allPcosExercises.filter { categoryForExercise(it) == category }
        }

    fun suggestedDurationForCategory(category: PhysicalActivityCategory, item: GuidedExerciseItem): Int =
        when (category) {
            PhysicalActivityCategory.WALKING -> 20
            PhysicalActivityCategory.PCOS_EXERCISES -> if (item.durationMinutes >= 15) item.durationMinutes else 15
            PhysicalActivityCategory.YOGA_STRETCHING -> if (item.durationMinutes >= 15) item.durationMinutes else 15
            PhysicalActivityCategory.BREATHING_RELAXATION -> item.durationMinutes.coerceIn(5, 10)
            PhysicalActivityCategory.REST_DAY -> 0
        }

    fun formatTimerMmSs(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format(Locale.ENGLISH, "%02d:%02d", mins, secs)
    }

    fun formatDurationReadable(durationMinutes: Int, actualSeconds: Int = 0, isRestDay: Boolean = false): String {
        if (isRestDay) return "Rest Day"
        return when {
            actualSeconds in 1..59 -> "${actualSeconds}s"
            actualSeconds >= 60 -> {
                val mins = actualSeconds / 60
                val remSecs = actualSeconds % 60
                if (remSecs == 0) "$mins min" else "${mins}m ${remSecs}s"
            }
            durationMinutes > 0 -> "$durationMinutes min"
            else -> "0 min"
        }
    }
}

/**
 * Recovers physical activity history stored in Lifestyle Tracking (`lifestyle_records` /
 * SessionManager) alongside guided PCOS Physical Activity logs without duplicating or
 * overwriting the original lifestyle entries.
 */
object ActivityHistoryMerger {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    fun mergeHistory(
        guidedLogs: List<ExerciseLogRecord>,
        lifestyleRecords: List<LifestyleRecord>
    ): List<ExerciseLogRecord> {
        val recoveredFromLifestyle = lifestyleRecords.mapNotNull { rec ->
            mapLifestyleRecordToHistory(rec)
        }

        val combined = mutableListOf<ExerciseLogRecord>()
        val seenKeys = mutableSetOf<String>()
        val linkedBackendIds = guidedLogs.mapNotNull { it.lifestyleBackendId.takeIf { id -> id > 0 } }.toSet()

        // Guided logs first (including edits/completions from PCOS Physical Activity)
        guidedLogs.forEach { log ->
            val key = buildDedupKey(log)
            if (seenKeys.add(key)) {
                combined.add(log)
            }
        }

        // Append non-duplicate recovered Lifestyle Tracking records
        recoveredFromLifestyle.forEach { rec ->
            val alreadyLinked = rec.lifestyleBackendId > 0 && rec.lifestyleBackendId in linkedBackendIds
            val key = buildDedupKey(rec)
            if (!alreadyLinked && seenKeys.add(key)) {
                combined.add(rec)
            }
        }

        return combined.sortedWith(
            compareByDescending<ExerciseLogRecord> { dateSortKey(it.date) }
                .thenByDescending { it.recordedAtMillis }
        )
    }

    fun mapLifestyleRecordToHistory(record: LifestyleRecord): ExerciseLogRecord? {
        val rawActivity = record.activity.trim()
        if (rawActivity.isBlank()) return null

        val lower = rawActivity.lowercase(Locale.ENGLISH)
        val isRestDay = lower.contains("rest") || lower.contains("sedentary") || lower == "none"

        val categoryLabel = when {
            isRestDay -> PhysicalActivityCategory.REST_DAY.titleEn
            lower.contains("walk") -> PhysicalActivityCategory.WALKING.titleEn
            lower.contains("yoga") || lower.contains("stretch") -> PhysicalActivityCategory.YOGA_STRETCHING.titleEn
            lower.contains("breath") || lower.contains("relax") || lower.contains("meditat") ->
                PhysicalActivityCategory.BREATHING_RELAXATION.titleEn
            lower.contains("workout") || lower.contains("exercise") -> PhysicalActivityCategory.PCOS_EXERCISES.titleEn
            else -> PhysicalActivityCategory.PCOS_EXERCISES.titleEn
        }

        val parsedMinutes = if (isRestDay) {
            0
        } else {
            parseActiveMinutes(record.activeMinutes) ?: 20
        }

        val cleanName = when {
            isRestDay -> "Rest Day"
            rawActivity.contains(":") -> rawActivity.substringAfter(":").trim().ifBlank { rawActivity }
            rawActivity.equals("Workout", ignoreCase = true) -> "PCOS Workout / Exercise"
            else -> rawActivity
        }

        val tamilTitle = when (categoryLabel) {
            PhysicalActivityCategory.REST_DAY.titleEn -> "ஓய்வு நாள்"
            PhysicalActivityCategory.WALKING.titleEn -> "நடைபயிற்சி"
            PhysicalActivityCategory.YOGA_STRETCHING.titleEn -> "யோகா & நீட்சிப் பயிற்சிகள்"
            PhysicalActivityCategory.BREATHING_RELAXATION.titleEn -> "மூச்சுப்பயிற்சி"
            else -> "PCOS உடற்பயிற்சி"
        }

        val normalizedDate = SessionManager.normalizeLifestyleDateKey(record.date)
        val parsedDateMillis = ProlongedCycleEvaluator.parseAnyDate(normalizedDate)?.time
            ?: record.recordedAtMillis.takeIf { it > 0L }
            ?: 0L

        val displayDate = ProlongedCycleEvaluator.parseAnyDate(normalizedDate)?.let {
            synchronized(displayFormat) { displayFormat.format(it) }
        } ?: record.date

        val stableId = if (record.backendId > 0) {
            "lifestyle_b_${record.backendId}"
        } else if (record.id.isNotBlank()) {
            "lifestyle_l_${record.id}"
        } else {
            "lifestyle_d_${normalizedDate}_${lower.hashCode()}"
        }

        val extraSummary = buildString {
            if (record.observations.isNotBlank()) append(record.observations.trim())
            if (record.sleepHours > 0 || record.stressLevel > 0) {
                if (isNotEmpty()) append(" · ")
                val parts = mutableListOf<String>()
                if (record.sleepHours > 0) parts.add("Sleep ${record.sleepHours}h")
                if (record.stressLevel > 0) parts.add("Stress ${record.stressLevel}/5")
                append(parts.joinToString(", "))
            }
        }

        return ExerciseLogRecord(
            id = stableId,
            exerciseId = if (isRestDay) "rest_day" else "lifestyle_recovered",
            exerciseName = cleanName,
            tamilName = tamilTitle,
            activityType = categoryLabel,
            durationMinutes = parsedMinutes,
            date = displayDate,
            completionStatus = if (isRestDay) "Rest Day" else "Completed",
            notes = extraSummary,
            recordedAtMillis = parsedDateMillis,
            setsReps = if (isRestDay) "Recovery day" else record.activeMinutes.trim(),
            plannedDurationMinutes = parsedMinutes,
            actualDurationSeconds = parsedMinutes * 60,
            sourceType = "LIFESTYLE_RECOVERED",
            lifestyleBackendId = record.backendId,
            lifestyleLocalId = record.id,
            sleepHours = record.sleepHours,
            stressLevel = record.stressLevel,
            hydrationGlasses = record.hydration
        )
    }

    private fun parseActiveMinutes(raw: String?): Int? {
        if (raw.isNullOrBlank()) return null
        val match = Regex("""(\d+)""").find(raw) ?: return null
        return match.groupValues[1].toIntOrNull()?.coerceIn(0, 300)
    }

    private fun buildDedupKey(record: ExerciseLogRecord): String {
        val dateIso = dateSortKey(record.date)
        val normName = record.exerciseName.trim().lowercase(Locale.ENGLISH)
        val normCat = record.activityType.trim().lowercase(Locale.ENGLISH)
        return if (record.lifestyleBackendId > 0) {
            "b_${record.lifestyleBackendId}"
        } else {
            "d_${dateIso}_${normCat}_${normName}_${record.durationMinutes}_${record.completionStatus.lowercase(Locale.ENGLISH)}"
        }
    }

    fun dateSortKey(rawDate: String): String {
        val parsed: Date? = ProlongedCycleEvaluator.parseAnyDate(rawDate)
        return if (parsed != null) {
            synchronized(isoFormat) { isoFormat.format(parsed) }
        } else {
            SessionManager.normalizeLifestyleDateKey(rawDate)
        }
    }
}
