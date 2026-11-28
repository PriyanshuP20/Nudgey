package com.littlebridge.nudgey.feature.appgate

import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags

/**
 * Single source for app-gate eligibility: kill switch, runtime permissions and
 * at least one enabled rule. Callers keep their own error handling so the
 * repository is never queried implicitly behind a `runCatching` boundary.
 */
class AppGateEligibility(
    private val featureFlags: FeatureFlags,
    private val permissions: AppGatePermissions,
    private val repository: AppGateRepository,
) {
    fun isFeatureEnabled(): Boolean = featureFlags.isEnabled(Feature.APP_GATE)

    fun isHardModeEnabled(): Boolean = featureFlags.isEnabled(Feature.APP_GATE_HARD)

    fun hasPermissions(): Boolean =
        permissions.usageAccessGranted() && permissions.overlayGranted()

    /** Eligibility for callers that already loaded the rules. */
    fun canMonitor(rules: List<AppLimitRule>): Boolean =
        isFeatureEnabled() && hasPermissions() && rules.any { it.enabled }

    /** Eligibility for entry points that must load the rules themselves. */
    suspend fun canMonitor(): Boolean =
        isFeatureEnabled() && hasPermissions() && repository.enabledRules().isNotEmpty()
}
