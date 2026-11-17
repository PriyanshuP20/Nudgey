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
