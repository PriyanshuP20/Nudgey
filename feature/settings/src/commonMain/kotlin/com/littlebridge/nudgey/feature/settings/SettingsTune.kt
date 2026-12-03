package com.littlebridge.nudgey.feature.settings

import androidx.compose.runtime.Immutable

/**
 * Which of the four Settings capabilities are currently tuned on. Drives the
 * "Tune your grove" progress and harmony readouts.
 */
@Immutable
data class SettingsTuneState(
    val limits: Boolean = false,
    val notifications: Boolean = false,
    val dnd: Boolean = false,
    val goal: Boolean = false,
) {
    val tunedCount: Int
        get() = (if (limits) 1 else 0) +
            (if (notifications) 1 else 0) +
            (if (dnd) 1 else 0) +
            (if (goal) 1 else 0)

    val total: Int
        get() = 4
}

internal fun settingsTuneFor(
    appLimitsEnabled: Boolean,
    notificationGranted: Boolean,
    dndGranted: Boolean,
    hasGoal: Boolean,
): SettingsTuneState = SettingsTuneState(
    limits = appLimitsEnabled,
    notifications = notificationGranted,
    dnd = dndGranted,
    goal = hasGoal,
)
