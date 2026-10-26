package com.littlebridge.samplecodebase.core.analytics

/**
 * Telemetry backend selection. Chosen by the `samplecodebase.telemetry` flag.
 */
enum class TelemetryMode {
    /** No telemetry. All calls are no-ops. */
    NONE,

    /** Firebase Analytics + Crashlytics. Requires app/google-services.json. */
    FIREBASE,
}
