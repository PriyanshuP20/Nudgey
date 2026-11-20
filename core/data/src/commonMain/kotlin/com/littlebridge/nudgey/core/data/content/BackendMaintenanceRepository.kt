package com.littlebridge.nudgey.core.data.content

import com.littlebridge.nudgey.core.domain.content.MaintenanceCache
import com.littlebridge.nudgey.core.domain.content.MaintenancePolicy
import com.littlebridge.nudgey.core.domain.content.MaintenanceRepository
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.network.api.nudgey.ContentConfigDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Maintenance mode parsed from `/v1/content/config.maintenance`.
 *
 * A valid config that omits maintenance clears the cached state. Fetch
 * failures keep the last-known-good policy so the shell can honour a cached
 * outage for the bounded TTL enforced by [MaintenancePolicy.isActive].
 */
class BackendMaintenanceRepository(
    private val fetchConfig: suspend () -> ContentConfigDto?,
    private val featureFlags: FeatureFlags,
    private val cache: MaintenanceCache? = null,
    private val now: () -> Long,
) : MaintenanceRepository {

    private val _policy = MutableStateFlow(cache?.load())
    override val policy: StateFlow<MaintenancePolicy?> = _policy.asStateFlow()

    override suspend fun refresh(): MaintenancePolicy? {
        val cached = _policy.value
        if (!featureFlags.isEnabled(Feature.CONTENT_REMOTE)) return cached
        val config = runCatching { fetchConfig() }.getOrNull() ?: return cached
        if (config.revision <= 0) return cached
        val maintenance = config.maintenance
        val policy = MaintenancePolicy(
            enabled = maintenance?.enabled == true,
            message = maintenance?.message.orEmpty(),
            recoveryAtEpochMillis = maintenance?.recoveryAtEpochMillis,
            retryAfterSeconds = maintenance?.retryAfterSeconds ?: 60,
            revision = config.revision,
            fetchedAtEpochMillis = now(),
        )
        _policy.value = policy
        cache?.save(policy)
        return policy
    }
}
