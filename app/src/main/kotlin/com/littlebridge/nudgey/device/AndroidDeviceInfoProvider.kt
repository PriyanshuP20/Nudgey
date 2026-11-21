package com.littlebridge.nudgey.device

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.littlebridge.nudgey.BuildConfig
import com.littlebridge.nudgey.core.common.DeviceInfoProvider
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID

class AndroidDeviceInfoProvider(context: Context) : DeviceInfoProvider {
    private val appContext = context.applicationContext

    // The backend validates appVersion as semver, while Android versionName is
    // often "1.0". Normalise without changing the manifest value.
    override val appVersion: String = normalizeSemver(BuildConfig.VERSION_NAME)
    override val appVersionName: String = BuildConfig.VERSION_NAME
    override val appVersionCode: Long = BuildConfig.VERSION_CODE.toLong()
    override val platform: String = "android"
    override val locale: String = Locale.getDefault().toLanguageTag()
    override val deviceModel: String? = Build.MODEL

    override val stableDeviceId: String? by lazy {
        // SSAID is scoped to the app signing key and Android user since API 26,
        // so it survives reinstall but differs for debug/release builds.
        val androidId = Settings.Secure.getString(
            appContext.contentResolver,
            Settings.Secure.ANDROID_ID,
        )
        androidId
            ?.takeIf { it.isNotBlank() && it != LEGACY_BROKEN_ANDROID_ID }
            ?.let(::stableDeviceUuid)
    }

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

/**
 * RFC 4122 UUIDv5 over the Android ID. Hashing keeps the raw platform
 * identifier on the device while giving the backend a stable device key.
 */
internal fun stableDeviceUuid(androidId: String): String {
    val namespace = UUID.fromString(DEVICE_NAMESPACE)
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(
        ByteBuffer.allocate(16)
            .putLong(namespace.mostSignificantBits)
            .putLong(namespace.leastSignificantBits)
            .array(),
    )
    digest.update(androidId.toByteArray(Charsets.UTF_8))
    val hash = digest.digest()
    hash[6] = ((hash[6].toInt() and 0x0F) or 0x50).toByte()
    hash[8] = ((hash[8].toInt() and 0x3F) or 0x80).toByte()
    return UUID(
        ByteBuffer.wrap(hash, 0, 8).long,
        ByteBuffer.wrap(hash, 8, 8).long,
    ).toString()
}

private const val DEVICE_NAMESPACE = "00a25692-9d79-5238-9aa4-393390c90cb8"

// Known-buggy constant returned by some pre-2.2 devices.
private const val LEGACY_BROKEN_ANDROID_ID = "9774d56d682e549c"
