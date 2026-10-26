package com.littlebridge.samplecodebase.core.analytics

/**
 * Provider-agnostic analytics contract. Implemented per backend (Firebase, ...)
 * and bound via DI — no expect/actual and no vendor types in callers.
 */
interface AnalyticsService {
    fun logEvent(name: String, params: Map<String, Any> = emptyMap())
    fun setUserId(userId: String?)
    fun setUserProperty(name: String, value: String?)
}

/** No-op analytics used when telemetry is disabled. */
object NoOpAnalyticsService : AnalyticsService {
    override fun logEvent(name: String, params: Map<String, Any>) = Unit
    override fun setUserId(userId: String?) = Unit
    override fun setUserProperty(name: String, value: String?) = Unit
}
