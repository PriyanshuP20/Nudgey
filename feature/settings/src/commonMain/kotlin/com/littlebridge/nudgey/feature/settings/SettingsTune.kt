package com.littlebridge.nudgey.feature.settings

import androidx.compose.runtime.Immutable

/**
 * Which of the Settings capabilities are currently tuned on. Drives the
 * "Tune your grove" progress and harmony readouts.
 *
 * [limitsAvailable] separates feature availability from configuration: when the
 * app-limits feature is off the capability does not exist for this user, so it
 * is excluded from [total] and can never count towards [tunedCount]. A stale
 * configured limit must not inflate the harmony of a build without the feature.
 */
@Immutable
data class SettingsTuneState(
    val limitsAvailable: Boolean = true,
    val limits: Boolean = false,
    val notifications: Boolean = false,
    val dnd: Boolean = false,
    val goal: Boolean = false,
) {
    val tunedCount: Int
        get() = (if (limits && limitsAvailable) 1 else 0) +
            (if (notifications) 1 else 0) +
            (if (dnd) 1 else 0) +
            (if (goal) 1 else 0)

    val total: Int
        get() = if (limitsAvailable) 4 else 3

    /** Every available capability is tuned: the whole tune track is done. */
    val isComplete: Boolean
        get() = tunedCount >= total
}

internal fun settingsTuneFor(
    limitsAvailable: Boolean,
    limitsConfigured: Boolean,
    notificationGranted: Boolean,
    dndGranted: Boolean,
    hasGoal: Boolean,
): SettingsTuneState = SettingsTuneState(
    limitsAvailable = limitsAvailable,
    limits = limitsConfigured,
    notifications = notificationGranted,
    dnd = dndGranted,
    goal = hasGoal,
)
