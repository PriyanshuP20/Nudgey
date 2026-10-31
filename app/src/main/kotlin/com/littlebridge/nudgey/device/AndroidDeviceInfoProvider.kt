package com.littlebridge.nudgey.device

import android.os.Build
import com.littlebridge.nudgey.BuildConfig
import com.littlebridge.nudgey.core.common.DeviceInfoProvider
import java.util.Locale

class AndroidDeviceInfoProvider : DeviceInfoProvider {
    // The backend validates appVersion as semver, while Android versionName is
    // often "1.0". Normalise without changing the manifest value.
    override val appVersion: String = normalizeSemver(BuildConfig.VERSION_NAME)
    override val platform: String = "android"
    override val locale: String = Locale.getDefault().toLanguageTag()
    override val deviceModel: String? = Build.MODEL

    private fun normalizeSemver(value: String): String {
        val core = value.substringBefore('-').substringBefore('+')
        val parts = core.split('.')
        val numeric = parts.take(3).map { it.toIntOrNull() ?: 0 }
        return when (numeric.size) {
            1 -> "${numeric[0]}.0.0"
            2 -> "${numeric[0]}.${numeric[1]}.0"
            else -> "${numeric[0]}.${numeric[1]}.${numeric[2]}"
        }
    }
}
