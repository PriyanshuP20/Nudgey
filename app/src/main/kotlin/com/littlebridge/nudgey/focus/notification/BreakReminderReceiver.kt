package com.littlebridge.nudgey.focus.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Posts the mindful-break state only when no focus session is already running. */
class BreakReminderReceiver : BroadcastReceiver(), KoinComponent {

    private val repository: FocusRepository by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (repository.getActiveSession() == null) {
                    FocusNotificationFactory(context.applicationContext).showBreakReminder()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
