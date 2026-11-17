package com.littlebridge.nudgey.focus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Re-arms the persisted break reminder after a reboot or app update. Android
 * drops AlarmManager alarms across reboots, so without this receiver a promise
 * to remind the user after a break could silently disappear.
 */
class FocusBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> AndroidFocusSystemController(context.applicationContext).restoreScheduledReminders()
        }
    }
}
