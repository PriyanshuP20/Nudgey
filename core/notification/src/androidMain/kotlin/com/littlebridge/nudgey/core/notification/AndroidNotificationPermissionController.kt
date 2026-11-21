package com.littlebridge.nudgey.core.notification

import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class AndroidNotificationPermissionController(
    private val context: Context,
) : NotificationPermissionController {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var currentActivity: Activity? = null

    init {
        val application = context.applicationContext as? Application
        application?.registerActivityLifecycleCallbacks(
            object : Application.ActivityLifecycleCallbacks {
                override fun onActivityResumed(activity: Activity) {
                    currentActivity = activity
                }

                override fun onActivityPaused(activity: Activity) {
                    if (currentActivity === activity) currentActivity = null
                }

                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
                override fun onActivityStarted(activity: Activity) = Unit
                override fun onActivityStopped(activity: Activity) = Unit
                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
                override fun onActivityDestroyed(activity: Activity) {
                    if (currentActivity === activity) currentActivity = null
                }
            },
        )
    }

    /** MainActivity supplies its live Activity for the system permission request. */
    fun attachActivity(activity: Activity) {
        currentActivity = activity
    }

    override fun isGranted(): Boolean {
        val permissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return permissionGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    override fun canRequestPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        if (isGranted()) return false
        val activity = currentActivity ?: return false
        if (!prefs.getBoolean(KEY_REQUESTED, false)) return true
        return ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.POST_NOTIFICATIONS,
        )
    }

    override fun requestPermission() {
        if (canRequestPermission()) {
            val activity = currentActivity
            if (activity != null) {
                prefs.edit().putBoolean(KEY_REQUESTED, true).apply()
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_CODE,
                )
                return
            }
        }
        if (!isGranted()) openNotificationSettings()
    }

    override fun wasRequested(): Boolean = prefs.getBoolean(KEY_REQUESTED, false)

    override fun isPromptDismissed(): Boolean = prefs.getBoolean(KEY_PROMPT_DISMISSED, false)

    override fun setPromptDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_PROMPT_DISMISSED, dismissed).apply()
    }

    override fun openNotificationSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private companion object {
        const val PREFS_NAME = "nudgey_notification_permission"
        const val KEY_REQUESTED = "requested"
        const val KEY_PROMPT_DISMISSED = "prompt_dismissed"
        const val REQUEST_CODE = 4701
    }
}
