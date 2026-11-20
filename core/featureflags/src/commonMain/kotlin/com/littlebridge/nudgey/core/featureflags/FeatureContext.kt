package com.littlebridge.nudgey.core.featureflags

/**
 * Device/account facts used to evaluate targeting rules. Only the anonymous id
 * is required; version/platform/channel are optional so older builds keep
 * evaluating permissively.
 */
data class FeatureContext(
    val anonymousId: String,
    val userIdHash: String? = null,
    val versionCode: Int? = null,
    val versionName: String? = null,
    val platform: String = "android",
    val channel: String? = null,
)

/** Supplies the current context; bound by the app shell (BuildConfig/install source). */
fun interface FeatureContextProvider {
    fun current(): FeatureContext
}
