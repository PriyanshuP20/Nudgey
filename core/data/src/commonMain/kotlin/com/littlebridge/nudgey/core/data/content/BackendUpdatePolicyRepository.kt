package com.littlebridge.nudgey.core.data.content

import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Update gate parsed from `/v1/content/config.updatePolicy.android`.
 * Enforced by the app shell (blocking for < minSupportedVersion, dismissible
 * once per version for < softPromptVersion).
 */
class BackendUpdatePolicyRepository(
    private val api: NudgeyApi,
    private val featureFlags: FeatureFlags,
) : UpdatePolicyRepository {

    private val _policy = MutableStateFlow<AppUpdatePolicy?>(null)
    override val policy: StateFlow<AppUpdatePolicy?> = _policy.asStateFlow()

    override suspend fun refresh(): AppUpdatePolicy? {
        if (!featureFlags.isEnabled(Feature.CONTENT_REMOTE)) return null
        val config = runCatching { api.config() }.getOrNull() ?: return null
        val android = config.updatePolicy?.android ?: return null
        val policy = AppUpdatePolicy(
            minSupportedVersion = android.minSupportedVersion,
            softPromptVersion = android.softPromptVersion,
            latestVersion = android.latestVersion,
            storeUrl = android.storeUrl,
            releaseNotes = android.releaseNotes,
        )
        _policy.value = policy
        return policy
    }
}
