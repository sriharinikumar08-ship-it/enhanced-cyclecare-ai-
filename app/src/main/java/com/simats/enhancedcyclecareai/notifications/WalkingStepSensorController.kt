package com.simats.enhancedcyclecareai.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.data.repository.WalkingStepRepository
import com.simats.enhancedcyclecareai.domain.guidance.ActivityPermissionStatus
import com.simats.enhancedcyclecareai.domain.guidance.StepSensorAvailability
import com.simats.enhancedcyclecareai.domain.guidance.WalkingCompletionStatus
import com.simats.enhancedcyclecareai.domain.guidance.WalkingDailyState
import com.simats.enhancedcyclecareai.domain.guidance.WalkingStepCounterReducer

class WalkingStepSensorController(
    context: Context,
    private val onStateChanged: (WalkingDailyState) -> Unit
) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val repository = WalkingStepRepository.getInstance(appContext)

    private val stepCounterSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val stepDetectorSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    private var isListening = false

    fun getSensorAvailability(): StepSensorAvailability {
        return when {
            stepCounterSensor != null -> StepSensorAvailability.AVAILABLE_STEP_COUNTER
            stepDetectorSensor != null -> StepSensorAvailability.AVAILABLE_STEP_DETECTOR
            else -> StepSensorAvailability.UNAVAILABLE
        }
    }

    fun getPermissionStatus(): ActivityPermissionStatus {
        return if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            ActivityPermissionStatus.NOT_REQUIRED
        } else {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) ActivityPermissionStatus.GRANTED else ActivityPermissionStatus.DENIED
        }
    }

    fun startListening(): Boolean {
        val permission = getPermissionStatus()
        if (permission == ActivityPermissionStatus.DENIED) {
            return false
        }
        val activeSensor = stepCounterSensor ?: stepDetectorSensor ?: return false
        if (!isListening) {
            isListening = sensorManager?.registerListener(
                this,
                activeSensor,
                SensorManager.SENSOR_DELAY_UI
            ) == true
        }
        return isListening
    }

    fun stopListening() {
        if (isListening) {
            sensorManager?.unregisterListener(this)
            isListening = false
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val sensorEvent = event ?: return
        val outcome = when (sensorEvent.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val raw = sensorEvent.values.firstOrNull()?.toLong() ?: return
                repository.recordStepCounterReading(rawTotalSteps = raw)
            }
            Sensor.TYPE_STEP_DETECTOR -> {
                val count = sensorEvent.values.size.coerceAtLeast(1)
                repository.recordStepDetectorEvent(detectedSteps = count)
            }
            else -> return
        }

        if (outcome.shouldNotifyGoalReached) {
            dispatchGoalNotification(outcome.updatedState)
        }
        onStateChanged(outcome.updatedState)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun dispatchGoalNotification(state: WalkingDailyState) {
        val formattedSteps = WalkingStepCounterReducer.formatStepCount(state.todayTotalSteps)
        val formattedGoal = WalkingStepCounterReducer.formatStepCount(state.dailyGoalSteps)
        val title = when (state.completionStatus) {
            WalkingCompletionStatus.EXCEEDED -> "Daily Walking Goal Exceeded!"
            WalkingCompletionStatus.REACHED -> "Walking Goal Reached!"
            WalkingCompletionStatus.IN_PROGRESS -> "Walking Update"
        }
        val body = when (state.completionStatus) {
            WalkingCompletionStatus.EXCEEDED ->
                "Great job! You reached $formattedSteps steps and exceeded your $formattedGoal-step daily goal."
            else ->
                "Congratulations! You reached your daily walking goal of $formattedGoal steps ($formattedSteps steps)."
        }

        NotificationHelper.sendNotification(
            context = appContext,
            type = ReminderType.PCOS_PHYSICAL_ACTIVITY,
            customTitle = title,
            customMessage = body,
            notificationId = WALKING_GOAL_NOTIFICATION_ID,
            targetRoute = "ExerciseGuidance",
            targetFocus = "WALKING"
        )
    }

    companion object {
        const val WALKING_GOAL_NOTIFICATION_ID = 1011
    }
}
