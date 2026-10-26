package com.littlebridge.samplecodebase.core.analytics.firebase

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.littlebridge.samplecodebase.core.analytics.CrashReporter

/**
 * Firebase Crashlytics implementation. If Firebase is not initialised (no
 * google-services.json / telemetry disabled), it safely degrades to a no-op.
 */
class FirebaseCrashReporter : CrashReporter {

    private val crashlytics: FirebaseCrashlytics? =
        runCatching { FirebaseCrashlytics.getInstance() }.getOrNull()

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
}
