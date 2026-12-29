package com.littlebridge.nudgey.focus

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.PowerManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.focus.notification.BreakReminderReceiver
import com.littlebridge.nudgey.focus.notification.FocusNotificationFactory
import com.littlebridge.nudgey.feature.focus.session.BreakReminderPolicy
import com.littlebridge.nudgey.feature.focus.session.FocusSystemController

/**
 * Platform integration for the optional focus controls. Do Not Disturb access
 * is always user-granted; the previous interruption filter is restored when the
 * session ends so Nudgey never leaves the device silenced.
 */
class AndroidFocusSystemController(
    private val context: Context,
) : FocusSystemController {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val breakSchedule = BreakReminderScheduleStore(context)
    private var screenWakeLock: PowerManager.WakeLock? = null

    override fun notificationsPermissionGranted(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    override fun canSilenceNotifications(): Boolean =
        context.getSystemService(NotificationManager::class.java)
            ?.isNotificationPolicyAccessGranted
            ?: false

    override fun isNotificationSilencingActive(): Boolean {
        if (!prefs.getBoolean(KEY_ACTIVE, false)) return false
        val manager = context.getSystemService(NotificationManager::class.java) ?: return false
        if (manager.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL) {
            prefs.edit().remove(KEY_ACTIVE).remove(KEY_PREVIOUS_FILTER).apply()
            return false
        }
        return true
    }

    override fun silenceNotifications(): Boolean {
        if (!canSilenceNotifications()) return false
        val manager = context.getSystemService(NotificationManager::class.java) ?: return false
        if (!prefs.getBoolean(KEY_ACTIVE, false)) {
            prefs.edit()
                .putInt(KEY_PREVIOUS_FILTER, manager.currentInterruptionFilter)
                .putBoolean(KEY_ACTIVE, true)
                .apply()
        }
        return try {
            manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            true
        } catch (_: SecurityException) {
            prefs.edit().remove(KEY_ACTIVE).remove(KEY_PREVIOUS_FILTER).apply()
            false
        }
    }

    override fun restoreNotificationSilencing() {
        val wasActive = prefs.getBoolean(KEY_ACTIVE, false)
        if (!wasActive) return
        val previous = prefs.getInt(KEY_PREVIOUS_FILTER, NotificationManager.INTERRUPTION_FILTER_ALL)
        if (canSilenceNotifications()) {
            context.getSystemService(NotificationManager::class.java)
                ?.setInterruptionFilter(previous)
        }
        prefs.edit()
            .remove(KEY_ACTIVE)
            .remove(KEY_PREVIOUS_FILTER)
            .apply()
    }

    override fun openNotificationSilenceSettings() {
        launchSettings(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
    }

    override fun openNotificationSettings() {
        launchSettings(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
        )
    }

    override fun startFocusReminder(): Boolean = try {
        ContextCompat.startForegroundService(
            context,
            Intent(context, FocusSessionService::class.java),
        )
        true
    } catch (_: Throwable) {
        false
    }

    override fun stopFocusReminder() {
        context.stopService(Intent(context, FocusSessionService::class.java))
        releaseScreenWakeLock()
    }

    @Suppress("DEPRECATION")
    override fun setScreenStayAwake(enabled: Boolean) {
        if (enabled) {
            val powerManager = context.getSystemService(PowerManager::class.java) ?: return
            val wakeLock = screenWakeLock ?: powerManager.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK,
                "Nudgey:FocusScreen",
            ).apply { setReferenceCounted(false) }.also { screenWakeLock = it }
            if (!wakeLock.isHeld) {
                try {
                    // Bounded so a crashed or abandoned session can never hold
                    // the screen awake indefinitely.
                    wakeLock.acquire(MAX_WAKE_LOCK_MILLIS)
                } catch (_: Throwable) {
                    screenWakeLock = null
                }
            }
        } else {
            releaseScreenWakeLock()
        }
    }

    private fun releaseScreenWakeLock() {
        screenWakeLock?.let { runCatching { if (it.isHeld) it.release() } }
        screenWakeLock = null
    }

    override fun scheduleBreakReminder(
        minutes: Int,
        completedAtEpochMillis: Long,
        completionId: String?,
    ) {
        val now = System.currentTimeMillis()
        if (!BreakReminderPolicy.isCompletionEligible(now, completedAtEpochMillis)) {
            // Recovering a completion from days ago must not schedule a late
            // "take a break" nudge for a session the user has already left.
            return
        }
        if (!BreakReminderPolicy.isNewCompletion(completionId, breakSchedule.lastCompletionId())) {
            // The same completion reached this path again after its reminder
            // fired. Do not resurrect a promise the user already received.
            return
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val requestedDueAt = now + minutes.coerceAtLeast(1) * 60_000L
        // Several completion paths can arm the same reminder. Keep the
        // earliest live promise instead of postponing it on every pass.
        val dueAt = BreakReminderPolicy.nextDueAt(
            nowEpochMillis = now,
            requestedDueAt = requestedDueAt,
            existingDueAt = breakSchedule.dueAt(),
        )
        breakSchedule.save(dueAt, completionId)
        scheduleBreakAlarm(alarmManager, dueAt)
    }

    /**
     * Re-arms a persisted break reminder after a reboot or app update. A
     * reminder that is already overdue is discarded rather than firing late
     * for a session the user has long left.
     */
    fun restoreScheduledReminders() {
        val dueAt = breakSchedule.dueAt()
        if (dueAt <= 0L) return
        if (dueAt <= System.currentTimeMillis()) {
            breakSchedule.clear()
            return
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        scheduleBreakAlarm(alarmManager, dueAt)
    }

    private fun scheduleBreakAlarm(alarmManager: AlarmManager, dueAtEpochMillis: Long) {
        val intent = Intent(context, BreakReminderReceiver::class.java)
            .putExtra(BreakReminderScheduleStore.EXTRA_DUE_AT, dueAtEpochMillis)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            BreakReminderScheduleStore.REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            dueAtEpochMillis,
            pendingIntent,
        )
    }

    override fun cancelBreakReminder() {
        breakSchedule.clear()
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, BreakReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            BreakReminderScheduleStore.REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(pendingIntent)
        FocusNotificationFactory(context).cancelBreakReminder()
    }

    override fun showCompletionNotification(
        session: CompletedFocusSession,
        stats: FocusStats,
    ) {
        FocusNotificationFactory(context).postCompletion(session, stats)
    }

    private fun launchSettings(intent: Intent) {
        runCatching {
            context.startActivity(
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    private companion object {
        const val PREFS_NAME = BreakReminderScheduleStore.PREFS_NAME
        const val KEY_ACTIVE = "silencing_active"
        const val KEY_PREVIOUS_FILTER = "previous_filter"
        const val MAX_WAKE_LOCK_MILLIS = 4L * 60L * 60L * 1_000L
    }
}
