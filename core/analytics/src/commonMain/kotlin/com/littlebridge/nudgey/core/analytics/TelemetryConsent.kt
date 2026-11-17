package com.littlebridge.nudgey.core.analytics

/**
 * User decision about analytics and crash reporting. Collection stays off until
 * the user explicitly opts in; the provider-level collection flag is toggled at
 * the same time so Firebase cannot auto-collect session or advertising data.
 */
interface TelemetryConsent {
    fun isGranted(): Boolean
    fun setGranted(granted: Boolean)
}
