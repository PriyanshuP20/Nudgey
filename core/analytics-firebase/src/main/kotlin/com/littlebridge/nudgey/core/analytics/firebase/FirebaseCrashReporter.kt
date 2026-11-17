package com.littlebridge.nudgey.core.analytics.firebase

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.littlebridge.nudgey.core.analytics.CrashReporter

/**
 * Firebase Crashlytics implementation. If Firebase is not initialised (no
 * google-services.json / telemetry disabled), it safely degrades to a no-op.
 */
class FirebaseCrashReporter : CrashReporter {

    private val crashlytics: FirebaseCrashlytics? =
        runCatching { FirebaseCrashlytics.getInstance() }.getOrNull()

    init {
        // The app enables collection only after the user opts in.
        crashlytics?.setCrashlyticsCollectionEnabled(false)
    }

    override fun log(message: String) {
        crashlytics?.log(message)
    }

    override fun recordException(error: Throwable, context: Map<String, String>) {
        val reporter = crashlytics ?: return
        context.forEach { (key, value) -> reporter.setCustomKey(key, value) }
        reporter.recordException(error)
    }

    override fun setUserId(userId: String?) {
        crashlytics?.setUserId(userId ?: "")
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        crashlytics?.setCrashlyticsCollectionEnabled(enabled)
    }
}
