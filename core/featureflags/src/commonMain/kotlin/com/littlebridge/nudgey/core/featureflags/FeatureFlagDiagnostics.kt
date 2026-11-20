package com.littlebridge.nudgey.core.featureflags

/**
 * Debug-only health snapshot for the remote config pipeline. It intentionally
 * carries no user content beyond the anonymous rollout id exposed separately.
 */
data class FeatureFlagDiagnostics(
    val revision: Long = 0,
    val etag: String? = null,
    val source: String = "default",
    val fetchedAtEpochMillis: Long? = null,
    val lastCheckedAtEpochMillis: Long? = null,
    val lastResult: String? = null,
    val lastError: String? = null,
)
