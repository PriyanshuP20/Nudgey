package com.littlebridge.nudgey.feature.appgate

import androidx.compose.ui.graphics.ImageBitmap

data class InstalledApp(
    val packageName: String,
    val label: String,
    /** Launcher icon scaled for list rows; null when the icon cannot be read. */
    val icon: ImageBitmap? = null,
)

/** Apps a user can pick, limited to launchable apps we are allowed to see. */
interface InstalledAppsProvider {
    suspend fun launchableApps(): List<InstalledApp>
}

/** Usage Access backed reader. Returns an empty map when access is unavailable. */
interface AppGateUsageReader {
    fun usageTodayMinutes(packageNames: Set<String>): Map<String, Int>
    fun foregroundPackage(): String?
}

interface AppGatePermissions {
    fun usageAccessGranted(): Boolean
    fun overlayGranted(): Boolean
    fun notificationsGranted(): Boolean
    fun requestNotifications()
    fun openUsageAccessSettings()
    fun openOverlaySettings()
}

interface AppGateMonitorControl {
    fun start()
    fun stop()
}
