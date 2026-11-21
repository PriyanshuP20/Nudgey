package com.littlebridge.nudgey.appgate

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.littlebridge.nudgey.core.domain.appgate.AppGatePolicyEngine
import com.littlebridge.nudgey.feature.appgate.InstalledApp
import com.littlebridge.nudgey.feature.appgate.InstalledAppsProvider

class AndroidInstalledAppsProvider(
    context: Context,
) : InstalledAppsProvider {

    private val appContext = context.applicationContext

    override suspend fun launchableApps(): List<InstalledApp> {
        val pm = appContext.packageManager
        val launcherPackages = runCatching {
            pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                PackageManager.MATCH_DEFAULT_ONLY,
            ).mapTo(mutableSetOf()) { it.activityInfo.packageName }
        }.getOrDefault(emptySet())
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        val resolved = pm.queryIntentActivities(intent, 0)
        return resolved
            .asSequence()
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .filter { (pkg, _) ->
                pkg != appContext.packageName &&
                    pkg !in launcherPackages &&
                    !AppGatePolicyEngine.isAllowlisted(pkg)
            }
            .distinctBy { it.first }
            .map { (pkg, label) -> InstalledApp(packageName = pkg, label = label) }
            .sortedBy { it.label.lowercase() }
            .toList()
    }
}
