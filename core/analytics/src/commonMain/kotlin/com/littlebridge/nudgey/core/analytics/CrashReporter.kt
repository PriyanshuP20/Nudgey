package com.littlebridge.nudgey.core.analytics

/**
 * Provider-agnostic crash reporting contract. Implemented per backend
 * (Firebase Crashlytics, ...) and bound via DI.
 */
interface CrashReporter {
    fun log(message: String)
    fun recordException(error: Throwable, context: Map<String, String> = emptyMap())
    fun setUserId(userId: String?)

    /** Enables or disables collection at the provider level (consent gate). */
    fun setCollectionEnabled(enabled: Boolean) = Unit
}

/** No-op crash reporter used when telemetry is disabled. */
object NoOpCrashReporter : CrashReporter {
    override fun log(message: String) = Unit
    override fun recordException(error: Throwable, context: Map<String, String>) = Unit
    override fun setUserId(userId: String?) = Unit
}
