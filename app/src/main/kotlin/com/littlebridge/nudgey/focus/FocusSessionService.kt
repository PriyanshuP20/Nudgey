package com.littlebridge.nudgey.focus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import com.littlebridge.nudgey.MainActivity
import com.littlebridge.nudgey.R
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.feature.focus.session.FocusSystemController
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Keeps an active focus session visible and completes it even when the app is
 * backgrounded. The timer itself is timestamp-based; this service only ensures
 * the process stays alive and the user can return to the session.
 */
class FocusSessionService : Service(), KoinComponent {

    private val repository: FocusRepository by inject()
    private val systemController: FocusSystemController by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundSafely(buildNotification(null, remainingMillis = 0L))
        if (monitorJob?.isActive != true) {
            monitorJob = scope.launch { monitorSession() }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun monitorSession() {
        while (scope.isActive) {
            val session = withContext(Dispatchers.IO) { repository.getActiveSession() }
            if (session == null) {
                finishService()
                return
            }
            if (session.status == FocusSessionStatus.PAUSED) {
                notify(buildNotification(session, session.remainingWhenPausedMillis))
                delay(2_000L)
                continue
            }

            val remaining = (session.endsAtEpochMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            if (remaining <= 0L) {
                completeSession(session)
                return
            }
            notify(buildNotification(session, remaining))
            delay(1_000L)
        }
    }

    private suspend fun completeSession(session: ActiveFocusSession) {
        val completedAt = System.currentTimeMillis()
        val completed = CompletedFocusSession(
            id = session.id,
            durationMillis = session.durationMillis,
            startedAtEpochMillis = session.startedAtEpochMillis,
            completedAtEpochMillis = completedAt,
            completedEpochDay = LocalDate.now().toEpochDay(),
        )
        val stats = runCatching {
            withContext(Dispatchers.IO) { repository.completeSession(completed) }
        }.getOrNull()
        systemController.restoreNotificationSilencing()
        showCompletionNotification(completed, stats?.sessionsToday ?: 0)
        finishService()
    }

    private fun finishService() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun notify(notification: Notification) {
        runCatching {
            NotificationManagerCompat.from(this).notify(ONGOING_NOTIFICATION_ID, notification)
        }
    }

    private fun showCompletionNotification(
        session: CompletedFocusSession,
        sessionsToday: Int,
    ) {
        val minutes = (session.durationMillis / 60_000L).toInt()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_focus_notification)
            .setContentTitle(getString(R.string.focus_notification_complete_title))
            .setContentText(
                resources.getQuantityString(
                    R.plurals.focus_notification_complete_text,
                    minutes,
                    minutes,
                ),
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(COMPLETION_NOTIFICATION_ID))
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    resources.getQuantityString(
                        R.plurals.focus_notification_complete_text,
                        minutes,
                        minutes,
                    ) + " " + resources.getQuantityString(
                        R.plurals.focus_notification_total_today,
                        sessionsToday,
                        sessionsToday,
                    ),
                ),
            )
            .build()
        runCatching {
            NotificationManagerCompat.from(this).notify(COMPLETION_NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(session: ActiveFocusSession?, remainingMillis: Long): Notification {
        val paused = session?.status == FocusSessionStatus.PAUSED
        val title = if (paused) {
            getString(R.string.focus_notification_paused_title)
        } else {
            getString(R.string.focus_notification_active_title)
        }
        val text = if (paused) {
            getString(R.string.focus_notification_paused_text)
        } else {
            getString(
                R.string.focus_notification_remaining,
                formatRemaining(if (session != null) remainingMillis else 0L),
            )
        }
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_focus_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(openAppIntent(ONGOING_NOTIFICATION_ID))
        if (!paused && session != null) {
            builder
                .setWhen(System.currentTimeMillis() + remainingMillis)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setShowWhen(true)
                .setProgress(
                    100,
                    (
                        100f - (
                            remainingMillis.toFloat() /
                                session.durationMillis.coerceAtLeast(1L).toFloat() * 100f
                            )
                        ).toInt().coerceIn(0, 100),
                    false,
                )
        } else {
            builder.setShowWhen(false).setUsesChronometer(false)
        }
        return builder.build()
    }

    private fun openAppIntent(requestCode: Int): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("nudgey://focus")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun startForegroundSafely(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                ONGOING_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(ONGOING_NOTIFICATION_ID, notification)
        }
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.focus_notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.focus_notification_channel_description)
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    private fun formatRemaining(remainingMillis: Long): String {
        val totalSeconds = (remainingMillis.coerceAtLeast(0L) + 999L) / 1_000L
        return "${(totalSeconds / 60L).toString().padStart(2, '0')}:${
            (totalSeconds % 60L).toString().padStart(2, '0')
        }"
    }

    private companion object {
        const val CHANNEL_ID = "nudgey_focus"
        const val ONGOING_NOTIFICATION_ID = 3101
        const val COMPLETION_NOTIFICATION_ID = 3102
    }
}
