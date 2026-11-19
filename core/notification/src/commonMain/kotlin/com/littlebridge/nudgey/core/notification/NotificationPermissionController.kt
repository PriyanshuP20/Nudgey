package com.littlebridge.nudgey.core.notification

/**
 * Source of truth for Android notification permission and the user-initiated
 * permission/settings flow. Permission must never be inferred from a local flag.
 */
interface NotificationPermissionController {
    fun isGranted(): Boolean

    /** True only while Android can still show the runtime permission dialog. */
    fun canRequestPermission(): Boolean

    /** Starts the system permission flow, or Settings when it is permanently denied. */
    fun requestPermission()

    fun openNotificationSettings()

    /** Persisted "Not now" choice for the permission prompt. */
    fun isPromptDismissed(): Boolean
    fun setPromptDismissed(dismissed: Boolean)
}
