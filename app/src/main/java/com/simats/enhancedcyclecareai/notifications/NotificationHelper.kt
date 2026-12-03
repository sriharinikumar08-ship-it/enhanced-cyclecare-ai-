package com.simats.enhancedcyclecareai.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.simats.enhancedcyclecareai.MainActivity
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.model.ReminderType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NotificationDeepLink(
    val route: String,
    val focus: String? = null,
    val eventId: Long = System.currentTimeMillis()
)

object NotificationDeepLinkRouter {
    private val _pendingLink = MutableStateFlow<NotificationDeepLink?>(null)
    val pendingLink: StateFlow<NotificationDeepLink?> = _pendingLink.asStateFlow()

    fun emitFromIntent(intent: Intent?) {
        val route = intent?.getStringExtra(NotificationHelper.EXTRA_NAVIGATE_TO) ?: return
        if (route.isBlank()) return
        val focus = intent.getStringExtra(NotificationHelper.EXTRA_NAVIGATE_FOCUS)
        _pendingLink.value = NotificationDeepLink(route = route, focus = focus)
        intent.removeExtra(NotificationHelper.EXTRA_NAVIGATE_TO)
        intent.removeExtra(NotificationHelper.EXTRA_NAVIGATE_FOCUS)
    }

    fun consume() {
        _pendingLink.value = null
    }
}

object NotificationHelper {

    const val CHANNEL_ID = "cyclecare_smart_reminders_v3"
    const val CHANNEL_NAME = "CycleCare Smart Reminders"
    const val CHANNEL_DESC = "Notifications for menstrual tracking, PCOS care, meals, wellness, and weekly progress"
    const val EXTRA_NAVIGATE_TO = "navigate_to"
    const val EXTRA_NAVIGATE_FOCUS = "navigate_focus"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED &&
                NotificationManagerCompat.from(context).areNotificationsEnabled()
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.fromParts("package", context.packageName, null)
            }
        }.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun defaultMessageFor(type: ReminderType): String = when (type) {
        ReminderType.PERIOD_TRACKING -> "Log today's menstrual flow, cycle day, or calendar update."
        ReminderType.UPCOMING_PERIOD -> "Your next cycle is estimated to start in ~2 days (estimate only, not a guarantee)."
        ReminderType.SYMPTOM_LOGGING -> "How are you feeling today? Tap to record symptoms or mood."
        ReminderType.DAILY_WELLNESS -> "Take a gentle wellness check-in: posture check, fresh air, and steady rest."
        ReminderType.HYDRATION -> "Time for a glass of water to stay gently hydrated."
        ReminderType.SLEEP_SCHEDULE -> "Winding down for bed helps keep a consistent sleep routine."
        ReminderType.PCOS_PHYSICAL_ACTIVITY -> "Ready for your gentle walking, movement, yoga, or breathing routine?"
        ReminderType.NUTRITION_MEAL -> "Time for a balanced, mindful meal or snack check-in."
        ReminderType.STRESS_RELIEF -> "Pause for a calm breathing, meditation, or relaxation break."
        ReminderType.WEEKLY_PROGRESS -> "Take 2 minutes to review your cycles, symptoms, lifestyle, nutrition & activity."
    }

    fun sendNotification(
        context: Context,
        type: ReminderType,
        customTitle: String? = null,
        customMessage: String? = null,
        notificationId: Int = type.requestCode,
        targetRoute: String = type.targetRoute,
        targetFocus: String? = type.targetFocus
    ) {
        if (!hasNotificationPermission(context)) {
            return
        }

        createNotificationChannel(context)

        val title = customTitle ?: type.title
        val message = customMessage ?: defaultMessageFor(type)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_NAVIGATE_TO, targetRoute)
            if (!targetFocus.isNullOrBlank()) {
                putExtra(EXTRA_NAVIGATE_FOCUS, targetFocus)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val iconRes = when (type) {
            ReminderType.HYDRATION -> R.drawable.ic_water_drop
            ReminderType.NUTRITION_MEAL -> R.drawable.ic_bowl
            ReminderType.PCOS_PHYSICAL_ACTIVITY, ReminderType.STRESS_RELIEF -> R.drawable.ic_sparkles
            ReminderType.WEEKLY_PROGRESS -> R.drawable.ic_progress_tab
            ReminderType.PERIOD_TRACKING, ReminderType.UPCOMING_PERIOD -> R.drawable.ic_calendar
            else -> R.drawable.ic_bell
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
