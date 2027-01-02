package com.littlebridge.nudgey.focus

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import com.littlebridge.nudgey.audio.FocusVibrationCue
import com.littlebridge.nudgey.audio.SoundscapePlayer
import com.littlebridge.nudgey.core.domain.backup.LiveSessionRegistry
import com.littlebridge.nudgey.core.domain.backup.LiveSessionStopper
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.core.domain.focus.FocusVibrationCues
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import com.littlebridge.nudgey.core.domain.focus.FocusSystemController
import com.littlebridge.nudgey.focus.notification.FocusNotificationContract
import com.littlebridge.nudgey.focus.notification.FocusNotificationFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.concurrent.Volatile
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Keeps an active focus session visible and completes it even when the app is
 * backgrounded. Timing is owned by [FocusSessionManager]; this service keeps the
 * process alive, renders the custom notification, and posts the completion state.
 */
class FocusSessionService : Service(), KoinComponent {

    private val repository: FocusRepository by inject()
    private val preferences: FocusPreferencesRepository by inject()
    private val sessionManager: FocusSessionManager by inject()
    private val systemController: FocusSystemController by inject()
    private val soundscapePlayer: SoundscapePlayer by inject()
    private val vibrationCue: FocusVibrationCue by inject()
    private val notificationFactory by lazy { FocusNotificationFactory(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var monitorJob: Job? = null

    /** Wakes the monitor so a sound change applies without waiting for the next tick. */
    private val refreshSignal = Channel<Unit>(Channel.CONFLATED)

    private val deletionStopper = object : LiveSessionStopper {
        override val priority = 0

        override suspend fun stop() {
            // Stop first: an in-flight monitor iteration that has already seen
            // a due session must finish before the local data is wiped.
            systemController.stopFocusReminder()
            systemController.restoreNotificationSilencing()
            monitorJob?.cancelAndJoin()
            ServiceCompat.stopForeground(
                this@FocusSessionService,
                ServiceCompat.STOP_FOREGROUND_REMOVE,
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        LiveSessionRegistry.register(deletionStopper)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return try {
            if (!startForegroundSafely(notificationForCurrentState())) {
                Log.e(TAG, "Foreground service start was rejected; stopping service")
                stopSelf()
                return START_NOT_STICKY
            }
            if (monitorJob?.isActive != true) {
                monitorJob = scope.launch { monitorSession() }
            } else {
                // A repeat start request (pause/resume, sound or volume change)
                // reloads preferences immediately.
                refreshSignal.trySend(Unit)
            }
            START_STICKY
        } catch (t: Throwable) {
            Log.e(TAG, "Foreground service failed to start; the in-app timer continues", t)
            stopSelf()
            START_NOT_STICKY
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        LiveSessionRegistry.unregister(deletionStopper)
        soundscapePlayer.release()
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun monitorSession() {
        var lastVibrationMark: Int? = null
        while (scope.isActive) {
            if (sessionManager.active.value == null) {
                val restored = sessionManager.restore()
                if (restored == null) {
                    finishService()
                    return
                }
            }

            val session = sessionManager.active.value
            if (session == null) {
                finishService()
                return
            }

            if (session.status == FocusSessionStatus.PAUSED) {
                soundscapePlayer.stop()
                lastVibrationMark = null
                notificationFactory.updateOngoing(
                    notificationFactory.buildActive(
                        session,
                        session.remainingWhenPausedMillis,
                    ),
                )
                awaitRefresh(PAUSED_REFRESH_MILLIS)
                continue
            }

            val remaining = sessionManager.remainingMillis()
            if (remaining <= 0L) {
                completeDueSession()
                finishService()
                return
            }

            val soundPreferences = preferences.load()
            if (soundPreferences.focusSound == FocusSound.VIBRATION) {
                if (FocusVibrationCues.shouldPulse(lastVibrationMark, remaining)) {
                    vibrationCue.pulse()
                }
                lastVibrationMark = FocusVibrationCues.minuteMark(remaining)
            } else {
                lastVibrationMark = null
            }
            soundscapePlayer.update(
                sound = soundPreferences.focusSound,
                volume = soundPreferences.focusSoundVolume / 100f,
            )
            notificationFactory.updateOngoing(
                notificationFactory.buildActive(session, remaining),
            )
            awaitRefresh(ACTIVE_REFRESH_MILLIS)
        }
    }

    private suspend fun awaitRefresh(timeoutMillis: Long) {
        withTimeoutOrNull(timeoutMillis) { refreshSignal.receive() }
    }

    private suspend fun completeDueSession() {
        val completion = runCatching { sessionManager.sync() }.getOrNull()
        val prefs = runCatching { preferences.load() }.getOrNull()
        // The app may have completed the same session first. Surface that
        // pending completion instead of dropping the notification state.
        val pending = completion?.session
            ?: runCatching { repository.latestUnacknowledgedCompletion() }.getOrNull()
        // Match the in-app completion path: a background completion must also
        // tear down the reminder and clear the persisted "keep in focus" opt-in,
        // otherwise the toggle stays stale after the session ends.
        systemController.stopFocusReminder()
        systemController.restoreNotificationSilencing()
        if (prefs != null && !prefs.autoStartBreak && pending != null) {
            systemController.scheduleBreakReminder(
                minutes = prefs.shortBreakMinutes,
                completedAtEpochMillis = pending.completedAtEpochMillis,
                completionId = pending.id,
            )
        }
        resetKeepMeInFocus(prefs)
        if (completion != null) {
            notificationFactory.postCompletion(completion.session, completion.stats)
            return
        }
        if (pending == null) return
        val stats = runCatching { repository.statsFor(pending.completedEpochDay) }
            .getOrDefault(FocusStats())
        notificationFactory.postCompletion(pending, stats)
    }

    /**
     * Clears the persisted opt-in through [FocusPreferencesRepository.save],
     * which enqueues the change for sync. [FocusPreferencesRepository.setKeepMeInFocus]
     * writes locally only, so it is used just as a fallback when a fresh
     * preferences snapshot is unavailable.
     */
    private suspend fun resetKeepMeInFocus(prefs: FocusPreferences?) {
        if (prefs != null && prefs.keepMeInFocus) {
            val saved = runCatching { preferences.save(prefs.copy(keepMeInFocus = false)) }
            if (saved.isSuccess) return
        }
        runCatching { preferences.setKeepMeInFocus(false) }
    }

    private fun notificationForCurrentState(): Notification {
        val session = sessionManager.active.value
        return if (session != null) {
            notificationFactory.buildActive(session, sessionManager.remainingMillis())
        } else {
            notificationFactory.buildPreparing()
        }
    }

    private fun finishService() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startForegroundSafely(notification: Notification): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                FocusNotificationContract.ONGOING_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(FocusNotificationContract.ONGOING_NOTIFICATION_ID, notification)
        }
        true
    } catch (t: Throwable) {
        Log.e(TAG, "startForeground rejected", t)
        false
    }

    private companion object {
        const val TAG = "FocusSessionService"
        const val ACTIVE_REFRESH_MILLIS = 5_000L
        const val PAUSED_REFRESH_MILLIS = 10_000L
    }
}
