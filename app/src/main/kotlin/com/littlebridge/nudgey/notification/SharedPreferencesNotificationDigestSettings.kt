package com.littlebridge.nudgey.notification

import android.content.Context
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings

class SharedPreferencesNotificationDigestSettings(context: Context) : NotificationDigestSettings {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): NotificationDigestPreferences = NotificationDigestPreferences(
        enabled = prefs.getBoolean(KEY_ENABLED, false),
        frequency = prefs.getString(KEY_FREQUENCY, null)
            ?.let { stored -> NotificationDigestFrequency.entries.firstOrNull { it.name == stored } }
            ?: NotificationDigestFrequency.DAILY,
        includeReminders = prefs.getBoolean(KEY_REMINDERS, true),
        includeUpdates = prefs.getBoolean(KEY_UPDATES, true),
        includeTips = prefs.getBoolean(KEY_TIPS, true),
        quietStartHour = prefs.getInt(KEY_QUIET_START, 22),
        quietEndHour = prefs.getInt(KEY_QUIET_END, 7),
    )

    override fun save(preferences: NotificationDigestPreferences) {
        prefs.edit()
            .putBoolean(KEY_ENABLED, preferences.enabled)
            .putString(KEY_FREQUENCY, preferences.frequency.name)
            .putBoolean(KEY_REMINDERS, preferences.includeReminders)
            .putBoolean(KEY_UPDATES, preferences.includeUpdates)
            .putBoolean(KEY_TIPS, preferences.includeTips)
            .putInt(KEY_QUIET_START, preferences.quietStartHour)
            .putInt(KEY_QUIET_END, preferences.quietEndHour)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "nudgey_notification_digest"
        const val KEY_ENABLED = "enabled"
        const val KEY_FREQUENCY = "frequency"
        const val KEY_REMINDERS = "reminders"
        const val KEY_UPDATES = "updates"
        const val KEY_TIPS = "tips"
        const val KEY_QUIET_START = "quiet_start_hour"
        const val KEY_QUIET_END = "quiet_end_hour"
    }
}
