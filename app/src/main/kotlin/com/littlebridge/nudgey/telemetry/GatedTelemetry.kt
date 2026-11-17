package com.littlebridge.nudgey.telemetry

import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.analytics.CrashReporter
import com.littlebridge.nudgey.core.analytics.TelemetryConsent
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags

/**
 * Runtime kill-switch around analytics. Events flow only when the remote
 * `Feature.TELEMETRY` flag is enabled and the user has opted in.
 */
class GatedAnalyticsService(
    private val delegate: AnalyticsService,
    private val featureFlags: FeatureFlags,
    private val consent: TelemetryConsent,
) : AnalyticsService {

    private fun allowed(): Boolean =
        consent.isGranted() && featureFlags.isEnabled(Feature.TELEMETRY)

    override fun logEvent(name: String, params: Map<String, Any>) {
        if (allowed()) delegate.logEvent(name, params)
    }

    override fun setUserId(userId: String?) {
        if (allowed()) delegate.setUserId(userId)
    }

    override fun setUserProperty(name: String, value: String?) {
        if (allowed()) delegate.setUserProperty(name, value)
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        delegate.setCollectionEnabled(enabled && allowed())
    }
}

/** Runtime kill-switch around crash reporting. */
class GatedCrashReporter(
    private val delegate: CrashReporter,
    private val featureFlags: FeatureFlags,
    private val consent: TelemetryConsent,
) : CrashReporter {

    private fun allowed(): Boolean =
        consent.isGranted() && featureFlags.isEnabled(Feature.TELEMETRY)

    override fun log(message: String) {
        if (allowed()) delegate.log(message)
    }

    override fun recordException(error: Throwable, context: Map<String, String>) {
        if (allowed()) delegate.recordException(error, context)
    }

    override fun setUserId(userId: String?) {
        if (allowed()) delegate.setUserId(userId)
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        delegate.setCollectionEnabled(enabled && allowed())
    }
}
