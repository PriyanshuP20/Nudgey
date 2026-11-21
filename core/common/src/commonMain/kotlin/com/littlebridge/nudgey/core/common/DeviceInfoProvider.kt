package com.littlebridge.nudgey.core.common

/** Platform facts sent to the backend during device registration. */
interface DeviceInfoProvider {
    val appVersion: String

    /** User-facing version name (for example "1.0.0"). */
    val appVersionName: String get() = appVersion

    /** Monotonic build number shown in diagnostics. */
    val appVersionCode: Long get() = 0L

    val platform: String
    val locale: String
    val deviceModel: String?

    /**
     * Stable identifier for this physical device + app signing key, or null if
     * the platform cannot provide one. The backend keys device rows on it so a
     * reinstall reuses the existing row instead of adding another entry.
     */
    val stableDeviceId: String?
}
