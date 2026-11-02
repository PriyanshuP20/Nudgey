package com.littlebridge.nudgey.core.domain.activity

import kotlinx.coroutines.flow.StateFlow

/** Localized copy for one server-driven activity. */
data class RemoteActivityCopy(
    val title: String,
    val shortDescription: String,
    val whyItHelps: String,
    val steps: List<RemoteActivityStep> = emptyList(),
    val tips: List<String> = emptyList(),
)

data class RemoteActivityStep(
    val title: String,
    val body: String,
)

/**
 * A server-driven activity item. Plain data — no Compose resource types — so
 * it can live in the domain layer and be cached as JSON. The feature layer
 * maps it onto the UI model (`Activity`) and prefers bundled localized copy
 * for ids it already ships (task_12 D-02).
 */
data class RemoteActivity(
    val id: String,
    val category: String,
    val energy: String,
    val bestTime: String,
    val durationMinutes: Int,
    val popularity: Int,
    val addedOrder: Int,
    val artRef: String?,
    /** locale tag -> copy, e.g. "en" -> …; chain falls back to "en". */
    val copy: Map<String, RemoteActivityCopy>,
)

enum class ActivityContentSource { BUNDLED, CACHE, REMOTE }

/**
 * Snapshot of the server content. `revision == 0` means "no snapshot ever
 * fetched" (bundled catalog applies). A snapshot with zero items is a valid
 * authoritative state — removals must stick (D-04).
 */
data class ActivityContentSnapshot(
    val revision: Int = 0,
    val items: List<RemoteActivity> = emptyList(),
    val source: ActivityContentSource = ActivityContentSource.BUNDLED,
)

interface ActivityContentRepository {
    val snapshot: StateFlow<ActivityContentSnapshot>

    /**
     * Loads the cached snapshot (first call) and refreshes from the server.
     * Failure is silent; the last snapshot/bundled catalog keeps rendering.
     * @return true when a remote snapshot was applied.
     */
    suspend fun refresh(): Boolean
}
