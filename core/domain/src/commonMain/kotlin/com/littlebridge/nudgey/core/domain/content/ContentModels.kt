package com.littlebridge.nudgey.core.domain.content

import kotlinx.coroutines.flow.StateFlow

data class RemoteMissionCopy(
    val title: String,
    val description: String,
)

/** Server-defined mission (task_13). Rules for known ids stay client-side. */
data class RemoteMission(
    val id: String,
    val period: String,
    val target: Int,
    val rewardXp: Int,
    val manual: Boolean,
    val sortKey: Int,
    val copy: Map<String, RemoteMissionCopy>,
)

data class RemoteQuote(
    val id: String,
    val copy: Map<String, String>,
    val author: String?,
    val tone: String?,
    val weight: Int,
)

/** Cached server content besides activities. revision 0 = never fetched. */
data class StaticContentSnapshot(
    val missionsRevision: Int = 0,
    val missions: List<RemoteMission> = emptyList(),
    val quotesRevision: Int = 0,
    val quotes: List<RemoteQuote> = emptyList(),
)

interface StaticContentRepository {
    val snapshot: StateFlow<StaticContentSnapshot>
    suspend fun refresh(): Boolean
}

/** Platform update gate parsed from `/v1/content/config.updatePolicy`. */
data class AppUpdatePolicy(
    val minSupportedVersion: String,
    val softPromptVersion: String,
    val latestVersion: String,
    val storeUrl: String,
    val releaseNotes: List<String>,
    val minSupportedVersionCode: Int? = null,
    val softPromptVersionCode: Int? = null,
    val latestVersionCode: Int? = null,
    val latestVersionName: String? = null,
    val forceUpdateEnabled: Boolean = true,
    val softUpdateEnabled: Boolean = true,
    val title: Map<String, String> = emptyMap(),
    val message: Map<String, String> = emptyMap(),
    val fallbackUrl: String = "",
    val remindAfterHours: Int = 24,
    val maxPromptsPerVersion: Int = 3,
    val channels: List<String> = emptyList(),
    val revision: Int = 0,
)

interface UpdatePolicyRepository {
    val policy: StateFlow<AppUpdatePolicy?>
    suspend fun refresh(): AppUpdatePolicy?
}

/** Last-known-good update policy so a forced upgrade survives offline starts. */
interface UpdatePolicyCache {
    fun load(): AppUpdatePolicy?
    fun save(policy: AppUpdatePolicy)
}

/** Server maintenance policy parsed from `/v1/content/config.maintenance`. */
data class MaintenancePolicy(
    val enabled: Boolean,
    val message: Map<String, String>,
    val recoveryAtEpochMillis: Long?,
    val retryAfterSeconds: Int,
    val revision: Int,
    val fetchedAtEpochMillis: Long,
) {
    /**
     * Offline safety: a cached enabled state is honoured for a bounded window
     * and then fails open, so an offline user is never permanently blocked.
     */
    fun isActive(nowEpochMillis: Long, ttlMillis: Long = CACHE_TTL_MILLIS): Boolean =
        enabled && nowEpochMillis - fetchedAtEpochMillis <= ttlMillis

    companion object {
        const val CACHE_TTL_MILLIS: Long = 24 * 60 * 60 * 1000
    }
}

interface MaintenanceRepository {
    val policy: StateFlow<MaintenancePolicy?>
    suspend fun refresh(): MaintenancePolicy?
}

/** Last-known-good maintenance state with its fetch timestamp. */
interface MaintenanceCache {
    fun load(): MaintenancePolicy?
    fun save(policy: MaintenancePolicy)
}
