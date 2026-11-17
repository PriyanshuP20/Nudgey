package com.littlebridge.nudgey.telemetry

import android.content.Context
import com.littlebridge.nudgey.core.analytics.TelemetryConsent

/** Consent defaults to denied and survives restarts. */
class SharedPreferencesTelemetryConsent(
    context: Context,
) : TelemetryConsent {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun isGranted(): Boolean = prefs.getBoolean(KEY_GRANTED, false)

    override fun setGranted(granted: Boolean) {
        prefs.edit().putBoolean(KEY_GRANTED, granted).apply()
    }

    private companion object {
        const val PREFS_NAME = "nudgey_telemetry"
        const val KEY_GRANTED = "consent_granted"
    }
}
