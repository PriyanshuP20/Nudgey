package com.littlebridge.nudgey.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.littlebridge.nudgey.core.common.LauncherIcon
import com.littlebridge.nudgey.core.common.LauncherIconController

/**
 * Switches between the manifest activity aliases that carry the classic and
 * Ocean launcher icons. Disabling the other alias keeps exactly one entry in
 * the launcher.
 */
class AndroidLauncherIconController(context: Context) : LauncherIconController {

    private val appContext = context.applicationContext
    private val packageManager: PackageManager = appContext.packageManager
    private val classicAlias = ComponentName(appContext, "${appContext.packageName}.LauncherClassic")
    private val oceanAlias = ComponentName(appContext, "${appContext.packageName}.LauncherOcean")

    override fun current(): LauncherIcon {
        val state = packageManager.getComponentEnabledSetting(oceanAlias)
        return if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
            LauncherIcon.OCEAN
        } else {
            LauncherIcon.CLASSIC
        }
    }

    override fun set(icon: LauncherIcon): Boolean {
        val enable = if (icon == LauncherIcon.OCEAN) oceanAlias else classicAlias
        val disable = if (icon == LauncherIcon.OCEAN) classicAlias else oceanAlias
        return runCatching {
            packageManager.setComponentEnabledSetting(
                enable,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            packageManager.setComponentEnabledSetting(
                disable,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
            // Read back the platform state instead of assuming the writes worked.
            current() == icon
        }.getOrDefault(false)
    }
}
