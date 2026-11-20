package com.littlebridge.nudgey.config

import android.content.Context
import android.os.Build
import com.littlebridge.nudgey.BuildConfig
import com.littlebridge.nudgey.core.featureflags.FeatureContext
import com.littlebridge.nudgey.core.featureflags.FeatureContextProvider
import com.littlebridge.nudgey.core.featureflags.FeatureFlagLocalStore

/**
 * Supplies the app version/platform/install channel used by remote targeting
 * rules. The anonymous id comes from the flag store (never PII).
 */
class AndroidFeatureContextProvider(
    private val store: FeatureFlagLocalStore,
    private val context: Context,
) : FeatureContextProvider {

    override fun current(): FeatureContext = FeatureContext(
        anonymousId = store.anonymousId(),
        versionCode = BuildConfig.VERSION_CODE,
        versionName = BuildConfig.VERSION_NAME,
        platform = "android",
        channel = installChannel(),
    )

    private fun installChannel(): String {
        val installer = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(context.packageName)
            }
        }.getOrNull()
        return when {
            installer == "com.android.vending" -> "play"
            installer == null -> "sideload"
            else -> "other"
        }
    }
}
