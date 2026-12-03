package com.simats.enhancedcyclecareai.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.simats.enhancedcyclecareai.data.model.ActivityReminderFocus
import com.simats.enhancedcyclecareai.data.model.MealReminderSlot
import com.simats.enhancedcyclecareai.data.model.ReminderFrequency
import com.simats.enhancedcyclecareai.data.model.ReminderType
import com.simats.enhancedcyclecareai.data.repository.ReminderRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReminderBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        val typeName = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TYPE) ?: return
        val type = try {
            ReminderType.valueOf(typeName)
        } catch (_: IllegalArgumentException) {
            return
        }

        val requestCode = intent.getIntExtra(ReminderScheduler.EXTRA_REQUEST_CODE, type.requestCode)
        val slotKey = intent.getStringExtra(ReminderScheduler.EXTRA_SLOT_KEY) ?: type.name
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TITLE) ?: type.title
        val message = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_MESSAGE)
            ?: NotificationHelper.defaultMessageFor(type)
        val targetRoute = intent.getStringExtra(ReminderScheduler.EXTRA_TARGET_ROUTE) ?: type.targetRoute
        val targetFocus = intent.getStringExtra(ReminderScheduler.EXTRA_TARGET_FOCUS) ?: type.targetFocus
        val predictionDate = intent.getStringExtra(ReminderScheduler.EXTRA_PREDICTION_DATE)

        val userId = SessionManager.getInstance(context).getUserId()
        val repository = ReminderRepository.getInstance(context)
        val config = repository.getSmartReminderConfig(userId)
        val item = config.itemFor(type)

        // Never fire if the reminder or specific sub-slot was disabled
        if (!item.enabled) {
            ReminderScheduler.cancelByRequestCode(context, requestCode, type)
            return
        }

        var scheduledHour = item.hour
        var scheduledMinute = item.minute

        if (slotKey.startsWith("MEAL_")) {
            val key = slotKey.removePrefix("MEAL_")
            val slot = MealReminderSlot.entries.firstOrNull { it.key == key }
            val mealCfg = slot?.let { config.mealFor(it) }
            if (mealCfg == null || !mealCfg.enabled) {
                ReminderScheduler.cancelByRequestCode(context, requestCode, type)
                return
            }
            scheduledHour = mealCfg.hour
            scheduledMinute = mealCfg.minute
        } else if (slotKey.startsWith("ACTIVITY_")) {
            val key = slotKey.removePrefix("ACTIVITY_")
            val focus = ActivityReminderFocus.entries.firstOrNull { it.key == key }
            val actCfg = focus?.let { config.activityFor(it) }
            if (!config.useSeparateActivityTimes || actCfg == null || !actCfg.enabled) {
                ReminderScheduler.cancelByRequestCode(context, requestCode, type)
                return
            }
            scheduledHour = actCfg.hour
            scheduledMinute = actCfg.minute
        }

        val nowMillis = System.currentTimeMillis()
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date(nowMillis))
        if (!repository.canDispatchNotification(
                userId = userId,
                slotKey = slotKey,
                dateKey = dateKey,
                nowMillis = nowMillis,
                type = type,
                predictionNextDate = predictionDate
            )
        ) {
            return
        }

        NotificationHelper.sendNotification(
            context = context,
            type = type,
            customTitle = title,
            customMessage = message,
            notificationId = requestCode,
            targetRoute = targetRoute,
            targetFocus = targetFocus
        )

        repository.markNotificationDispatched(
            userId = userId,
            slotKey = slotKey,
            dateKey = dateKey,
            nowMillis = nowMillis,
            type = type,
            predictionNextDate = predictionDate
        )

        if (type == ReminderType.UPCOMING_PERIOD || item.frequency == ReminderFrequency.ONE_TIME) {
            if (item.frequency == ReminderFrequency.ONE_TIME && slotKey == type.name) {
                val updatedItems = config.items.map {
                    if (it.type == type) it.copy(enabled = false) else it
                }
                repository.saveSmartReminderConfig(config.copy(items = updatedItems))
            }
            return
        }

        val nextItem = item.copy(hour = scheduledHour, minute = scheduledMinute)
        ReminderScheduler.scheduleConfiguredReminder(
            context = context,
            item = nextItem,
            title = title,
            message = message,
            requestCode = requestCode,
            slotKey = slotKey,
            targetRoute = targetRoute,
            targetFocus = targetFocus
        )
    }
}
