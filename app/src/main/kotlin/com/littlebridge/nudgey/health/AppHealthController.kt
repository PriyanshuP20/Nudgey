package com.littlebridge.nudgey.health

import android.os.SystemClock
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.content.MaintenanceRepository
import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val REMOTE_REFRESH_MIN_INTERVAL_MS = 30_000L

/** How long the shell waits before re-checking a degraded backend. */
private const val DEGRADED_RECHECK_INTERVAL_MS = 20_000L

/** Owns remote refresh throttling and backend health state for the app shell. */
class AppHealthController(
    private val featureFlags: FeatureFlags,
    private val contentRepository: ActivityContentRepository,
    private val updatePolicyRepository: UpdatePolicyRepository,
    private val maintenanceRepository: MaintenanceRepository,
    private val staticContentRepository: StaticContentRepository,
    private val elapsedRealtime: () -> Long = { SystemClock.elapsedRealtime() },
) {
    private val _backendDegraded = MutableStateFlow(false)
    val backendDegraded: StateFlow<Boolean> = _backendDegraded.asStateFlow()

    private var lastRemoteRefreshAt = 0L
    private val refreshMutex = Mutex()

    suspend fun refresh(force: Boolean, isOnline: Boolean) {
        refreshMutex.withLock {
            val now = elapsedRealtime()
            if (!force && now - lastRemoteRefreshAt < REMOTE_REFRESH_MIN_INTERVAL_MS) return@withLock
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

    /**
     * Re-checks backend health while it is degraded so a cold backend or one
     * transient timeout cannot leave the shell banner up for the whole session.
     * Returns when the backend recovers or the device goes offline; the caller
     * restarts it when connectivity returns.
     */
    suspend fun recheckWhileDegraded(online: () -> Boolean) {
        while (_backendDegraded.value) {
            delay(DEGRADED_RECHECK_INTERVAL_MS)
            if (!online()) return
            refresh(force = true, isOnline = true)
        }
    }
}
