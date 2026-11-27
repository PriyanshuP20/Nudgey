package com.littlebridge.nudgey.push

/**
 * Explicit group for App Limits notifications. The foreground monitor is posted
 * as the group summary so the collapsed status bar uses its hourglass small
 * icon instead of the launcher monogram from the system's auto-group.
 */
internal const val APP_LIMITS_NOTIFICATION_GROUP = "nudgey_app_limits_group"
