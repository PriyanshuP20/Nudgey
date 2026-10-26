package com.littlebridge.samplecodebase.core.analytics.firebase

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.littlebridge.samplecodebase.core.analytics.AnalyticsService

/**
 * Firebase Analytics implementation. If Firebase is not initialised (no
 * google-services.json / telemetry disabled), it safely degrades to a no-op.
 */
class FirebaseAnalyticsService(context: Context) : AnalyticsService {

    private val analytics: FirebaseAnalytics? =
        runCatching { FirebaseAnalytics.getInstance(context.applicationContext) }.getOrNull()

    override fun logEvent(name: String, params: Map<String, Any>) {
        analytics?.logEvent(name, params.toBundle())
    }

    override fun setUserId(userId: String?) {
        analytics?.setUserId(userId ?: "")
    }

    override fun setUserProperty(name: String, value: String?) {
        analytics?.setUserProperty(name, value)
    }

    private fun Map<String, Any>.toBundle(): Bundle = Bundle().apply {
        forEach { (key, value) ->
            when (value) {
                is Int -> putInt(key, value)
                is Long -> putLong(key, value)
                is Float -> putFloat(key, value)
                is Double -> putDouble(key, value)
                is Boolean -> putBoolean(key, value)
                is String -> putString(key, value)
                else -> putString(key, value.toString())
            }
        }
    }
}
