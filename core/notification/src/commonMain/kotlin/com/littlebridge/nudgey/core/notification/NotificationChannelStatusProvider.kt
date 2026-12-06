package com.littlebridge.nudgey.core.notification

/** Current state of one Android notification channel. */
data class NotificationChannelStatus(
    val id: String,
    val name: String,
    val enabled: Boolean,
    val importance: Int,
)

/**
 * Platform seam for showing the app's channels and opening a single channel's
 * settings. The preferences screen uses this instead of guessing whether the
 * user muted a channel in Android Settings.
 */
interface NotificationChannelStatusProvider {
    fun channels(): List<NotificationChannelStatus>
    fun openChannelSettings(channelId: String)
}
