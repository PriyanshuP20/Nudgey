package com.littlebridge.nudgey.focus

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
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
    }

    private fun launchSettings(intent: Intent) {
        runCatching {
            context.startActivity(
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    private companion object {
        const val PREFS_NAME = "nudgey_focus_system"
        const val KEY_ACTIVE = "silencing_active"
        const val KEY_PREVIOUS_FILTER = "previous_filter"
    }
}
