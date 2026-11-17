package com.littlebridge.nudgey.core.data.content

import com.littlebridge.nudgey.core.common.AppLog
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.ActivityContentSnapshot
import com.littlebridge.nudgey.core.domain.activity.ActivityContentSource
import com.littlebridge.nudgey.core.domain.activity.RemoteActivity
import com.littlebridge.nudgey.core.domain.activity.RemoteActivityCopy
import com.littlebridge.nudgey.core.domain.activity.RemoteActivityStep
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.network.api.nudgey.ActivityContentDto
import com.littlebridge.nudgey.core.network.api.nudgey.ContentActivitiesDto
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * Server-driven activity catalog (task_12).
 *
 * Snapshot lifecycle: bundled (revision 0) → cache (last payload from disk) →
 * remote (fresh fetch). Failure at any step keeps the previous state; a
 * successful fetch with zero items is authoritative (removals stick).
 */
class SqlDelightActivityContentRepository(
    private val api: NudgeyApi,
    private val database: FocusDatabase,
    private val featureFlags: FeatureFlags,
    private val json: Json = Json { ignoreUnknownKeys = true; isLenient = true },
) : ActivityContentRepository {

    private val _snapshot = MutableStateFlow(ActivityContentSnapshot())
    override val snapshot: StateFlow<ActivityContentSnapshot> = _snapshot.asStateFlow()

    private val refreshMutex = Mutex()
    private var cacheLoaded = false

    override suspend fun refresh(): Boolean = refreshMutex.withLock {
        if (!featureFlags.isEnabled(Feature.CONTENT_REMOTE)) return false

        if (!cacheLoaded) {
            loadCacheIntoSnapshot()
            cacheLoaded = true
        }

        val remote = runCatching { api.contentActivities() }.getOrNull() ?: return false
        val items = remote.items.mapNotNull { it.toDomain() }
        // Guard against schema drift wiping the catalog: a non-empty payload
        // that maps to nothing means the contract changed under us.
        if (remote.items.isNotEmpty() && items.isEmpty()) return false

        val payload = runCatching {
            json.encodeToString(ContentActivitiesDto.serializer(), remote)
        }.getOrNull()
        if (payload != null) {
            runCatching {
                database.contentQueries.upsertContent(
                    kind = KIND,
                    revision = remote.revision.toLong(),
                    etag = null,
                    payload = payload,
                )
            }
        }
        _snapshot.value = ActivityContentSnapshot(
            revision = remote.revision,
            items = items,
            source = ActivityContentSource.REMOTE,
        )
        AppLog.debug("NudgeyContent: revision=${remote.revision} items=${items.size}")
        true
    }

    private fun loadCacheIntoSnapshot() {
        val row = runCatching {
            database.contentQueries.getContent(KIND).executeAsOneOrNull()
        }.getOrNull() ?: return
        val decoded = runCatching {
            json.decodeFromString(ContentActivitiesDto.serializer(), row.payload)
        }.getOrNull() ?: return
        val items = decoded.items.mapNotNull { it.toDomain() }
        _snapshot.value = ActivityContentSnapshot(
            revision = decoded.revision,
            items = items,
            source = ActivityContentSource.CACHE,
        )
        AppLog.debug("NudgeyContent: cache revision=${decoded.revision} items=${items.size}")
    }

    private fun ActivityContentDto.toDomain(): RemoteActivity? {
        if (id.isBlank()) return null
        return RemoteActivity(
            id = id,
            category = category.uppercase(),
            energy = energy.uppercase(),
            bestTime = bestTime.uppercase(),
            durationMinutes = durationMinutes.coerceIn(1, 120),
            popularity = popularity,
            addedOrder = addedOrder,
            artRef = art?.ref,
            copy = copy.mapValues { (_, value) ->
                RemoteActivityCopy(
                    title = value.title,
                    shortDescription = value.shortDescription,
                    whyItHelps = value.whyItHelps,
                    steps = value.steps.map { RemoteActivityStep(it.title, it.body) },
                    tips = value.tips,
                )
            },
        )
    }

    private companion object {
        const val KIND = "activities"
    }
}
