package com.littlebridge.nudgey.appgate

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.provider.Settings
import com.littlebridge.nudgey.core.notification.NotificationPermissionController
import com.littlebridge.nudgey.feature.appgate.AppGatePermissions

class AndroidAppGatePermissions(
    context: Context,
    private val notificationPermissionController: NotificationPermissionController,
) : AppGatePermissions {

    private val appContext = context.applicationContext
    private val usageReader = AndroidAppGateUsageReader(appContext)

    override fun usageAccessGranted(): Boolean = usageReader.hasUsageAccess()

    override fun overlayGranted(): Boolean {
        // Settings.canDrawOverlays() also returns true when the install-time
        // SYSTEM_ALERT_WINDOW permission is granted while the AppOps row is
        // still "default". Android blocks background activity launches in that
        // state, so the gate silently did nothing. Read the op the system
        // actually enforces.
        val appOps = appContext.getSystemService(AppOpsManager::class.java)
        val mode = appOps?.let {
            runCatching {
                it.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW,
                    Process.myUid(),
                    appContext.packageName,
                )
            }.getOrNull()
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override fun notificationsGranted(): Boolean = notificationPermissionController.isGranted()

    override fun requestNotifications() {
        runCatching { notificationPermissionController.requestPermission() }
    }

    override fun openUsageAccessSettings() {
        val base = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // AOSP ignores the package filter; several OEMs jump straight to this
        // app's toggle, which is what the user needs after a reset grant.
        val scoped = Intent(base)
            .setData(Uri.parse("package:${appContext.packageName}"))
        val intent = if (scoped.resolveActivity(appContext.packageManager) != null) scoped else base
        runCatching { appContext.startActivity(intent) }
    }

    override fun openOverlaySettings() {
        runCatching {
            appContext.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${appContext.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
