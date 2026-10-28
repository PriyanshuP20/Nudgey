package com.littlebridge.nudgey.focus.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.focus.AndroidFocusSystemController
import java.time.LocalDate

/** Debug-only hook used to inspect all four notification states from adb. */
class FocusNotificationPreviewReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val factory = FocusNotificationFactory(context.applicationContext)
        val state = intent.getStringExtra(EXTRA_STATE) ?: "active"
        Log.d("FocusNotificationPreview", "Showing $state")
        when (state) {
            "active" -> {
                val now = System.currentTimeMillis()
                val session = ActiveFocusSession(
                    id = "preview-active",
                    status = FocusSessionStatus.RUNNING,
                    durationMillis = 25L * 60_000L,
                    startedAtEpochMillis = now - 6L * 60_000L - 36_000L,
                    endsAtEpochMillis = now + 18L * 60_000L + 24_000L,
                    remainingWhenPausedMillis = 25L * 60_000L,
                )
                factory.notifySafely(
                    FocusNotificationContract.ONGOING_NOTIFICATION_ID,
                    factory.buildActive(session, 18L * 60_000L + 24_000L),
                )
            }
            "paused" -> {
                val now = System.currentTimeMillis()
                val session = ActiveFocusSession(
                    id = "preview-paused",
                    status = FocusSessionStatus.PAUSED,
                    durationMillis = 25L * 60_000L,
                    startedAtEpochMillis = now - 6L * 60_000L - 36_000L,
                    endsAtEpochMillis = now + 18L * 60_000L + 24_000L,
                    remainingWhenPausedMillis = 18L * 60_000L + 24_000L,
                )
                factory.notifySafely(
                    FocusNotificationContract.ONGOING_NOTIFICATION_ID,
                    factory.buildActive(session, session.remainingWhenPausedMillis),
                )
            }
            "completed" -> {
                val now = System.currentTimeMillis()
                val session = CompletedFocusSession(
                    id = "preview-completed",
                    durationMillis = 25L * 60_000L,
                    startedAtEpochMillis = now - 25L * 60_000L,
                    completedAtEpochMillis = now,
                    completedEpochDay = LocalDate.now().toEpochDay(),
                )
                factory.postCompletion(session, FocusStats(sessionsToday = 3, minutesToday = 75, streakDays = 1))
            }
            "break" -> factory.showBreakReminder()
            "clear" -> {
                NotificationManagerCompat.from(context).cancelAll()
                AndroidFocusSystemController(context.applicationContext).cancelBreakReminder()
            }
        }
    }

    private companion object {
        const val EXTRA_STATE = "state"
    }
}
