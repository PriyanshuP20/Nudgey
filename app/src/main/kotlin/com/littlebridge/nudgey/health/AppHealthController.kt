package com.littlebridge.nudgey.health

import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.content.MaintenanceRepository
import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val REMOTE_REFRESH_MIN_INTERVAL_MS = 30_000L

/** Owns remote refresh throttling and backend health state for the app shell. */
class AppHealthController(
    private val featureFlags: FeatureFlags,
    private val contentRepository: ActivityContentRepository,
    private val updatePolicyRepository: UpdatePolicyRepository,
    private val maintenanceRepository: MaintenanceRepository,
    private val staticContentRepository: StaticContentRepository,
) {
    private val _backendDegraded = MutableStateFlow(false)
    val backendDegraded: StateFlow<Boolean> = _backendDegraded.asStateFlow()

    private var lastRemoteRefreshAt = 0L

    suspend fun refresh(force: Boolean, isOnline: Boolean) {
        val now = android.os.SystemClock.elapsedRealtime()
        if (!force && now - lastRemoteRefreshAt < REMOTE_REFRESH_MIN_INTERVAL_MS) return
        lastRemoteRefreshAt = now

        val remoteContent = featureFlags.isEnabled(Feature.CONTENT_REMOTE)
        val flagsResult = runCatching { featureFlags.refresh() }.getOrNull()
        val activityContentOk = runCatching { contentRepository.refresh() }.getOrDefault(false)
        updatePolicyRepository.refresh()
        maintenanceRepository.refresh()
        val staticContentOk = runCatching { staticContentRepository.refresh() }.getOrDefault(false)
        if (isOnline) {
            _backendDegraded.value = flagsResult == null ||
                flagsResult is ConfigRefreshResult.Failed ||
                (remoteContent && (!activityContentOk || !staticContentOk))
        }
    }
}
