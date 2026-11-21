package com.littlebridge.nudgey.feature.appgate

data class InstalledApp(
    val packageName: String,
    val label: String,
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
    fun openUsageAccessSettings()
    fun openOverlaySettings()
}

interface AppGateMonitorControl {
    fun start()
    fun stop()
}
