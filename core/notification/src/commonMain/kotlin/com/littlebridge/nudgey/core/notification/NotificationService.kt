package com.littlebridge.nudgey.core.notification

/** Visual family for a notification's small icon. */
enum class NotificationKind {
    GENERAL,
    APP_LIMITS,
}

/**
 * Platform notification abstraction. Interface + DI implementations — no
 * expect/actual. The Android app binds [com.littlebridge.nudgey.core.notification.AndroidNotificationService];
 * the iOS shell binds its own implementation.
 */
interface NotificationService {

    /** Creates/updates the channel where the platform requires it (no-op elsewhere). */
    fun ensureChannel()

    /**
     * Shows a notification. When [deepLink] is provided it is opened (and routed
     * through the gated deep-link navigator) if the user taps the notification.
     */
    fun notify(
        id: Int,
        title: String,
        body: String,
        deepLink: String? = null,
        kind: NotificationKind = NotificationKind.GENERAL,
    )

    /** Whether the user currently allows notifications to be posted. */
    fun areNotificationsEnabled(): Boolean
}
