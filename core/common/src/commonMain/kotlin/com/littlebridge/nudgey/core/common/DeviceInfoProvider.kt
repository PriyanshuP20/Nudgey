package com.littlebridge.nudgey.core.common

/** Platform facts sent to the backend during device registration. */
interface DeviceInfoProvider {
    val appVersion: String
    val platform: String
    val locale: String
    val deviceModel: String?
}
