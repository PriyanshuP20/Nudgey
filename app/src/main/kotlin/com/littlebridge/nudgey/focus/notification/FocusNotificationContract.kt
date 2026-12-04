package com.littlebridge.nudgey.focus.notification

object FocusNotificationContract {
    const val ACTION_PAUSE = "com.littlebridge.nudgey.notification.PAUSE"
    const val ACTION_RESUME = "com.littlebridge.nudgey.notification.RESUME"
    const val ACTION_END = "com.littlebridge.nudgey.notification.END"
    const val ACTION_DISMISS_BREAK = "com.littlebridge.nudgey.notification.DISMISS_BREAK"
    const val ACTION_START_ANOTHER = "com.littlebridge.nudgey.notification.START_ANOTHER"
    const val ACTION_START_FOCUS = "com.littlebridge.nudgey.notification.START_FOCUS"

    const val EXTRA_COMPLETED_ID = "com.littlebridge.nudgey.notification.EXTRA_COMPLETED_ID"

    const val ONGOING_NOTIFICATION_ID = 3101
    const val COMPLETION_NOTIFICATION_ID = 3102
    const val BREAK_NOTIFICATION_ID = 3103

    const val CHANNEL_FOCUS = "nudgey_focus"
    const val CHANNEL_UPDATES = "nudgey_focus_updates"
    const val CHANNEL_BREAKS = "nudgey_breaks"

    const val DEEP_LINK_FOCUS = "nudgey://focus"
    const val DEEP_LINK_HOME = "nudgey://home"
    const val DEEP_LINK_PROGRESS = "nudgey://progress"
}
