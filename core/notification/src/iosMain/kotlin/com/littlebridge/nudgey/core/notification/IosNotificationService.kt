package com.littlebridge.nudgey.core.notification

/**
 * iOS implementation. The full UNUserNotificationCenter bridge lives in the iOS
 * app shell; this common-visible implementation keeps the shared graph compilable
 * and can be replaced by binding a different [NotificationService] on iOS.
 */
class IosNotificationService : NotificationService {
    override fun ensureChannel() = Unit

    override fun notify(
        id: Int,
        title: String,
        body: String,
        deepLink: String?,
        kind: NotificationKind,
    ) = Unit

    override fun areNotificationsEnabled(): Boolean = false
}
