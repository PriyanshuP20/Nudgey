package com.littlebridge.nudgey.feature.notifications

import androidx.compose.runtime.Immutable
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory

/** Button intents the feed can render for a notification. */
enum class NotificationPrimaryAction {
    OPEN_ACTIVITY,
    START_ACTIVITY,
    START_FOCUS,
    VIEW_PROGRESS,
    VIEW_DETAIL,
    DISMISS,
}

enum class NotificationStaleReason {
    PERMISSION_REVOKED,
    DESTINATION_UNAVAILABLE,
}

@Immutable
data class ResolvedNotificationActions(
    val primary: NotificationPrimaryAction?,
    val secondary: NotificationPrimaryAction? = null,
    val staleReason: NotificationStaleReason? = null,
) {
    val isStale: Boolean get() = staleReason != null
}

/**
 * Single source of truth for what a notification may offer right now. A
 * reminder whose permission or destination has gone away falls back to a
 * truthful View / Dismiss pair instead of a primary action that cannot work.
 */
fun resolveNotificationActions(
    notification: AppNotification,
    permissionGranted: Boolean,
    actionAvailable: Boolean = true,
): ResolvedNotificationActions {
    if (notification.action == NotificationAction.None) {
        return ResolvedNotificationActions(primary = null)
    }
    if (!permissionGranted && notification.category == NotificationCategory.REMINDER) {
        return ResolvedNotificationActions(
            primary = NotificationPrimaryAction.VIEW_DETAIL,
            secondary = NotificationPrimaryAction.DISMISS,
            staleReason = NotificationStaleReason.PERMISSION_REVOKED,
        )
    }
    if (!actionAvailable) {
        return ResolvedNotificationActions(
            primary = NotificationPrimaryAction.VIEW_DETAIL,
            secondary = NotificationPrimaryAction.DISMISS,
            staleReason = NotificationStaleReason.DESTINATION_UNAVAILABLE,
        )
    }
    return ResolvedNotificationActions(
        primary = when (notification.action) {
            // "Start now" belongs on a timely reminder, not on an update that
            // merely points at the activity landing.
            NotificationAction.OpenActivityLanding -> if (
                notification.category == NotificationCategory.REMINDER
            ) {
                NotificationPrimaryAction.START_ACTIVITY
            } else {
                NotificationPrimaryAction.OPEN_ACTIVITY
            }
            NotificationAction.OpenFocus -> NotificationPrimaryAction.START_FOCUS
            NotificationAction.OpenProgress -> NotificationPrimaryAction.VIEW_PROGRESS
            is NotificationAction.OpenActivity -> NotificationPrimaryAction.OPEN_ACTIVITY
            NotificationAction.None -> null
        },
    )
}
