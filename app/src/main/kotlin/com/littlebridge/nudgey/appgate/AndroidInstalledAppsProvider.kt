package com.littlebridge.nudgey.appgate

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.littlebridge.nudgey.core.domain.appgate.AppGatePolicyEngine
import com.littlebridge.nudgey.feature.appgate.InstalledApp
import com.littlebridge.nudgey.feature.appgate.InstalledAppsProvider

class AndroidInstalledAppsProvider(
    context: Context,
) : InstalledAppsProvider {

    private val appContext = context.applicationContext
    private val iconCache = mutableMapOf<String, ImageBitmap?>()
    private val iconCacheLock = Any()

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
            .map { (pkg, label) ->
                InstalledApp(packageName = pkg, label = label, icon = iconFor(pm, pkg))
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun iconFor(pm: PackageManager, packageName: String): ImageBitmap? =
        synchronized(iconCacheLock) {
            if (iconCache.containsKey(packageName)) {
                iconCache[packageName]
            } else {
                val loaded = runCatching {
                    pm.getApplicationIcon(packageName).toImageBitmap(ICON_PIXELS)
                }.getOrNull()
                iconCache[packageName] = loaded
                // mutableMapOf preserves insertion order, so trimming the oldest
                // entries bounds decoded icon memory without clearing the cache
                // on every refresh.
                while (iconCache.size > MAX_CACHED_ICONS) {
                    iconCache.remove(iconCache.keys.first())
                }
                loaded
            }
        }

    private fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
        return bitmap.asImageBitmap()
    }

    private companion object {
        const val ICON_PIXELS = 96
        const val MAX_CACHED_ICONS = 256
    }
}
