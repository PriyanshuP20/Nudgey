package com.littlebridge.nudgey.core.analytics

/**
 * Provider-agnostic analytics contract. Implemented per backend (Firebase, ...)
 * and bound via DI — no expect/actual and no vendor types in callers.
 */
interface AnalyticsService {
    fun logEvent(name: String, params: Map<String, Any> = emptyMap())
    fun setUserId(userId: String?)
    fun setUserProperty(name: String, value: String?)

    /** Enables or disables collection at the provider level (consent gate). */
    fun setCollectionEnabled(enabled: Boolean) = Unit
}

/** No-op analytics used when telemetry is disabled. */
object NoOpAnalyticsService : AnalyticsService {
    override fun logEvent(name: String, params: Map<String, Any>) = Unit
    override fun setUserId(userId: String?) = Unit
    override fun setUserProperty(name: String, value: String?) = Unit
}
