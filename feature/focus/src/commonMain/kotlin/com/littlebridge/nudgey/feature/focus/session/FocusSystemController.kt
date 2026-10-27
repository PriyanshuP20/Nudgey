package com.littlebridge.nudgey.feature.focus.session

/**
 * Platform integration for optional focus features. Implementations must only
 * report active states after the underlying system operation succeeded.
 */
interface FocusSystemController {
    fun notificationsPermissionGranted(): Boolean
    fun canSilenceNotifications(): Boolean
    fun isNotificationSilencingActive(): Boolean
    fun silenceNotifications(): Boolean
    fun restoreNotificationSilencing()
    fun openNotificationSilenceSettings()
    fun openNotificationSettings()
    fun startFocusReminder(): Boolean
    fun stopFocusReminder()
}
