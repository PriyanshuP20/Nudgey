package com.littlebridge.nudgey.focus.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSystemController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Handles pause/resume/end and break-dismiss actions without opening the app. */
class FocusNotificationActionReceiver : BroadcastReceiver(), KoinComponent {

    private val sessionManager: FocusSessionManager by inject()
    private val system: FocusSystemController by inject()

    override fun onReceive(context: Context, intent: Intent) {
        when (val action = intent.action) {
            FocusNotificationContract.ACTION_DISMISS_BREAK -> {
                FocusNotificationFactory(context.applicationContext).cancelBreakReminder()
            }
            FocusNotificationContract.ACTION_PAUSE,
            FocusNotificationContract.ACTION_RESUME,
            FocusNotificationContract.ACTION_END,
            -> {
                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        sessionManager.restore()
                        when (action) {
                            FocusNotificationContract.ACTION_PAUSE -> {
                                sessionManager.pause()
                                system.startFocusReminder()
                            }
                            FocusNotificationContract.ACTION_RESUME -> {
                                sessionManager.resume()
                                system.startFocusReminder()
                            }
                            FocusNotificationContract.ACTION_END -> {
                                sessionManager.cancel()
                                system.restoreNotificationSilencing()
                                system.stopFocusReminder()
                                FocusNotificationFactory(context.applicationContext).cancelOngoing()
                            }
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
