package com.littlebridge.samplecodebase.telemetry

import com.littlebridge.samplecodebase.core.analytics.AnalyticsService
import com.littlebridge.samplecodebase.core.analytics.CrashReporter
import com.littlebridge.samplecodebase.core.featureflags.Feature
import com.littlebridge.samplecodebase.core.featureflags.FeatureFlags

/**
 * Runtime kill-switch around analytics. When `Feature.TELEMETRY` is disabled the
 * whole app stops sending events/user ids without changing call sites.
 */
class GatedAnalyticsService(
    private val delegate: AnalyticsService,
    private val featureFlags: FeatureFlags,
) : AnalyticsService {

    override fun logEvent(name: String, params: Map<String, Any>) {
        if (featureFlags.isEnabled(Feature.TELEMETRY)) delegate.logEvent(name, params)
    }

    override fun setUserId(userId: String?) {
        if (featureFlags.isEnabled(Feature.TELEMETRY)) delegate.setUserId(userId)
    }

    override fun setUserProperty(name: String, value: String?) {
        if (featureFlags.isEnabled(Feature.TELEMETRY)) delegate.setUserProperty(name, value)
    }
}

/** Runtime kill-switch around crash reporting. */
class GatedCrashReporter(
    private val delegate: CrashReporter,
    private val featureFlags: FeatureFlags,
) : CrashReporter {

    override fun log(message: String) {
        if (featureFlags.isEnabled(Feature.TELEMETRY)) delegate.log(message)
    }

    override fun recordException(error: Throwable, context: Map<String, String>) {
        if (featureFlags.isEnabled(Feature.TELEMETRY)) delegate.recordException(error, context)
    }

    override fun setUserId(userId: String?) {
        if (featureFlags.isEnabled(Feature.TELEMETRY)) delegate.setUserId(userId)
    }
}
