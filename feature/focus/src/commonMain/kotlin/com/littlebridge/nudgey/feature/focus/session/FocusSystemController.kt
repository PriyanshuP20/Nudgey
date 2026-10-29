package com.littlebridge.nudgey.feature.focus.session

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusStats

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
    fun scheduleBreakReminder(minutes: Int)

    /** Applies the user's screen-stay-awake preference while the focus surface is visible. */
    fun setScreenStayAwake(enabled: Boolean)
    fun cancelBreakReminder()
    fun showCompletionNotification(session: CompletedFocusSession, stats: FocusStats)
}
