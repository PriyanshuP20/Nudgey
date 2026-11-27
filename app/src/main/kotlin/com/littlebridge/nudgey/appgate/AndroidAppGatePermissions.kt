package com.littlebridge.nudgey.appgate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.littlebridge.nudgey.feature.appgate.AppGatePermissions

class AndroidAppGatePermissions(
    context: Context,
) : AppGatePermissions {

    private val appContext = context.applicationContext
    private val usageReader = AndroidAppGateUsageReader(appContext)

    override fun usageAccessGranted(): Boolean = usageReader.hasUsageAccess()

    override fun overlayGranted(): Boolean = Settings.canDrawOverlays(appContext)

    override fun openUsageAccessSettings() {
        appContext.startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    override fun openOverlaySettings() {
        appContext.startActivity(
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${appContext.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
