package com.littlebridge.nudgey.core.domain.notification

enum class NotificationDigestFrequency { DAILY, WEEKLY }

/**
 * Device-local digest policy. Quiet hours are opt-in; the preferences UI uses
 * the fixed 22:00–07:00 window when they are enabled.
 */
data class NotificationDigestPreferences(
    val enabled: Boolean = false,
    val frequency: NotificationDigestFrequency = NotificationDigestFrequency.DAILY,
    val includeReminders: Boolean = true,
    val includeUpdates: Boolean = true,
    val includeTips: Boolean = true,
    val quietStartHour: Int = 0,
    val quietEndHour: Int = 0,
) {
    fun includes(category: NotificationCategory): Boolean = when (category) {
        NotificationCategory.REMINDER -> includeReminders
        NotificationCategory.UPDATE -> includeUpdates
        NotificationCategory.TIP -> includeTips
    }

    fun isQuietHour(hour: Int): Boolean {
        if (quietStartHour == quietEndHour) return false
        return if (quietStartHour < quietEndHour) {
            hour in quietStartHour until quietEndHour
        } else {
            hour >= quietStartHour || hour < quietEndHour
        }
    }
}

interface NotificationDigestSettings {
    fun load(): NotificationDigestPreferences
    fun save(preferences: NotificationDigestPreferences)
}

interface NotificationDigestScheduler {
    fun schedule(preferences: NotificationDigestPreferences)
    fun cancel()
}
