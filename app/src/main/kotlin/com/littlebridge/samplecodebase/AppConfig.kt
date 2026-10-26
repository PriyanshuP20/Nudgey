package com.littlebridge.samplecodebase

import com.littlebridge.samplecodebase.core.analytics.TelemetryMode
import com.littlebridge.samplecodebase.core.auth.AuthMode

/**
 * Central app configuration flags.
 *
 * Switch authentication behavior without touching feature code by changing the
 * `samplecodebase.authMode` Gradle property (see gradle.properties or
 * `-Psamplecodebase.authMode=on_device`):
 *
 *   open       → open application (no login)
 *   on_device  → local, on-device account (offline)
 *   provider   → remote AuthProvider (Firebase/Cognito/Supabase/custom)
 *
 * Switch telemetry with `samplecodebase.telemetry`:
 *
 *   none       → no analytics / crash reporting (NoOp)
 *   firebase   → Firebase Analytics + Crashlytics (requires app/google-services.json)
 */
object AppConfig {
    val authMode: AuthMode =
        AuthMode.entries.firstOrNull { it.name.equals(BuildConfig.AUTH_MODE, ignoreCase = true) }
            ?: AuthMode.OPEN

    val telemetryMode: TelemetryMode =
        TelemetryMode.entries.firstOrNull { it.name.equals(BuildConfig.TELEMETRY, ignoreCase = true) }
            ?: TelemetryMode.NONE

    /** Base URL for the API, configured per build type (see app/build.gradle.kts). */
    val apiBaseUrl: String = BuildConfig.API_BASE_URL
}
