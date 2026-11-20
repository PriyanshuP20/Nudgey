package com.littlebridge.nudgey.core.data.content

import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyCache
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.network.api.nudgey.ContentConfigDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Update gate parsed from `/v1/content/config.updatePolicy.android`.
 * Enforced by the app shell (blocking for < minSupportedVersion, dismissible
 * once per version for < softPromptVersion).
 *
 * The last successfully parsed policy is cached so a mandatory upgrade cannot
 * be bypassed by starting the app offline.
 */
class BackendUpdatePolicyRepository(
    private val fetchConfig: suspend () -> ContentConfigDto?,
    private val featureFlags: FeatureFlags,
    private val cache: UpdatePolicyCache? = null,
) : UpdatePolicyRepository {

    private val _policy = MutableStateFlow(cache?.load())
    override val policy: StateFlow<AppUpdatePolicy?> = _policy.asStateFlow()

    override suspend fun refresh(): AppUpdatePolicy? {
        val cached = _policy.value
        if (!featureFlags.isEnabled(Feature.CONTENT_REMOTE)) return cached
        val config = runCatching { fetchConfig() }.getOrNull() ?: return cached
        val android = config.updatePolicy?.android ?: return cached
        val policy = AppUpdatePolicy(
            minSupportedVersion = android.minSupportedVersion,
            softPromptVersion = android.softPromptVersion,
            latestVersion = android.latestVersion,
            storeUrl = android.storeUrl,
            releaseNotes = android.releaseNotes,
            minSupportedVersionCode = android.minSupportedVersionCode,
            softPromptVersionCode = android.softPromptVersionCode,
            latestVersionCode = android.latestVersionCode,
            latestVersionName = android.latestVersionName,
            forceUpdateEnabled = android.forceUpdateEnabled,
            softUpdateEnabled = android.softUpdateEnabled,
            title = android.title,
            message = android.message,
            fallbackUrl = android.fallbackUrl,
            remindAfterHours = android.remindAfterHours,
            maxPromptsPerVersion = android.maxPromptsPerVersion,
            channels = android.channels,
            revision = config.revision,
        )
        _policy.value = policy
        cache?.save(policy)
        return policy
    }
}
