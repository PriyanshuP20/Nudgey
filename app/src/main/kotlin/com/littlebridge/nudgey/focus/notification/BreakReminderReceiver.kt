package com.littlebridge.nudgey.focus.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.feature.focus.session.BreakReminderPolicy
import com.littlebridge.nudgey.focus.BreakReminderScheduleStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Posts the mindful-break state only when the delivered alarm still matches the
 * single persisted reminder and no focus session is already running. A fired or
 * superseded alarm therefore cannot post late.
 */
class BreakReminderReceiver : BroadcastReceiver(), KoinComponent {

    private val repository: FocusRepository by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val scheduledDueAt = intent.getLongExtra(BreakReminderScheduleStore.EXTRA_DUE_AT, 0L)
        val schedule = BreakReminderScheduleStore(context.applicationContext)
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val activeSession = repository.getActiveSession() != null
                if (activeSession) {
                    // A new session supersedes the reminder entirely.
                    schedule.clear()
                    return@launch
                }
                if (!BreakReminderPolicy.isDeliveryCurrent(
                        scheduledDueAt = scheduledDueAt,
                        persistedDueAt = schedule.dueAt(),
                        hasActiveSession = false,
                    )
                ) {
                    return@launch
                }
                // Clear before posting so a reboot cannot replay a fired alarm.
                schedule.clear()
                FocusNotificationFactory(context.applicationContext).showBreakReminder()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
