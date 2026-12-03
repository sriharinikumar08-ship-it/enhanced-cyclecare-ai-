package com.simats.enhancedcyclecareai.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.data.repository.ReminderRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        NotificationHelper.createNotificationChannel(context)

        val reminderRepo = ReminderRepository.getInstance(context)
        val cycleRepo = CycleRepository()
        val sessionManager = SessionManager.getInstance(context)
        val userId = sessionManager.getUserId()

        val smartConfig = reminderRepo.getSmartReminderConfig(userId)

        CoroutineScope(Dispatchers.IO).launch {
            val cycles = if (userId > 0) {
                cycleRepo.getCycleHistory(userId).getOrNull() ?: emptyList()
            } else {
                emptyList()
            }
            ReminderScheduler.scheduleSmartAll(context, smartConfig, cycles)
        }
    }
}
