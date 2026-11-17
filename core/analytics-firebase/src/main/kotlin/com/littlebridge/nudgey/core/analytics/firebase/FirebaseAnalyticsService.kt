package com.littlebridge.nudgey.core.analytics.firebase

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.littlebridge.nudgey.core.analytics.AnalyticsService

/**
 * Firebase Analytics implementation. If Firebase is not initialised (no
 * google-services.json / telemetry disabled), it safely degrades to a no-op.
 */
class FirebaseAnalyticsService(context: Context) : AnalyticsService {

    private val analytics: FirebaseAnalytics? =
        runCatching { FirebaseAnalytics.getInstance(context.applicationContext) }.getOrNull()

    init {
        // The app enables collection only after the user opts in.
        analytics?.setAnalyticsCollectionEnabled(false)
    }

    override fun logEvent(name: String, params: Map<String, Any>) {
        analytics?.logEvent(name, params.toBundle())
    }

    override fun setUserId(userId: String?) {
        analytics?.setUserId(userId ?: "")
    }

    override fun setUserProperty(name: String, value: String?) {
        analytics?.setUserProperty(name, value)
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        analytics?.setAnalyticsCollectionEnabled(enabled)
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
