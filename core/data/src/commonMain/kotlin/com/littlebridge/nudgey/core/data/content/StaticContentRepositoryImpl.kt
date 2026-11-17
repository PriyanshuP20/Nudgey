package com.littlebridge.nudgey.core.data.content

import com.littlebridge.nudgey.core.common.AppLog
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.content.RemoteMission
import com.littlebridge.nudgey.core.domain.content.RemoteMissionCopy
import com.littlebridge.nudgey.core.domain.content.RemoteQuote
import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.content.StaticContentSnapshot
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.network.api.nudgey.ContentMissionsDto
import com.littlebridge.nudgey.core.network.api.nudgey.ContentQuotesDto
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * Server-driven mission definitions and quotes (task_13). Same lifecycle as
 * the activity catalog: bundled fallback → cache → remote; failures keep the
 * previous snapshot. A successful snapshot is authoritative even when empty.
 */
class SqlDelightStaticContentRepository(
    private val api: NudgeyApi,
    private val database: FocusDatabase,
    private val featureFlags: FeatureFlags,
    private val json: Json = Json { ignoreUnknownKeys = true; isLenient = true },
) : StaticContentRepository {

    private val _snapshot = MutableStateFlow(StaticContentSnapshot())
    override val snapshot: StateFlow<StaticContentSnapshot> = _snapshot.asStateFlow()

    private val mutex = Mutex()
    private var cacheLoaded = false

    override suspend fun refresh(): Boolean = mutex.withLock {
        if (!featureFlags.isEnabled(Feature.CONTENT_REMOTE)) return false

        if (!cacheLoaded) {
            loadCache()
            cacheLoaded = true
        }

        var refreshed = false

        runCatching { api.contentMissions() }.onSuccess { dto ->
            val missions = dto.items.mapNotNull { item ->
                if (item.id.isBlank()) return@mapNotNull null
                RemoteMission(
                    id = item.id,
                    period = item.period.uppercase(),
                    target = item.target.coerceAtLeast(1),
                    rewardXp = item.rewardXp.coerceAtLeast(0),
                    manual = item.manual,
                    sortKey = item.sortKey,
                    copy = item.copy.mapValues { (_, copy) ->
                        RemoteMissionCopy(copy.title, copy.description)
                    },
                )
            }
            if (dto.items.isEmpty() || missions.isNotEmpty()) {
                save("missions", dto.revision, json.encodeToString(ContentMissionsDto.serializer(), dto))
                _snapshot.value = _snapshot.value.copy(
                    missionsRevision = dto.revision,
                    missions = missions,
                )
                refreshed = true
                AppLog.debug("NudgeyContent: missions revision=${dto.revision} items=${missions.size}")
            }
        }

        runCatching { api.contentQuotes() }.onSuccess { dto ->
            val quotes = dto.items.mapNotNull { item ->
                if (item.id.isBlank()) return@mapNotNull null
                RemoteQuote(
                    id = item.id,
                    copy = item.copy,
                    author = item.author,
                    tone = item.tone,
                    weight = item.weight,
                )
            }
            if (dto.items.isEmpty() || quotes.isNotEmpty()) {
                save("quotes", dto.revision, json.encodeToString(ContentQuotesDto.serializer(), dto))
                _snapshot.value = _snapshot.value.copy(
                    quotesRevision = dto.revision,
                    quotes = quotes,
                )
                refreshed = true
                AppLog.debug("NudgeyContent: quotes revision=${dto.revision} items=${quotes.size}")
            }
        }

        refreshed
    }

    private fun loadCache() {
        load<ContentMissionsDto>("missions")?.let { dto ->
            _snapshot.value = _snapshot.value.copy(
                missionsRevision = dto.revision,
                missions = dto.items.mapNotNull { item ->
                    if (item.id.isBlank()) return@mapNotNull null
                    RemoteMission(
                        id = item.id,
                        period = item.period.uppercase(),
                        target = item.target.coerceAtLeast(1),
                        rewardXp = item.rewardXp.coerceAtLeast(0),
                        manual = item.manual,
                        sortKey = item.sortKey,
                        copy = item.copy.mapValues { (_, copy) -> RemoteMissionCopy(copy.title, copy.description) },
                    )
                },
            )
        }
        load<ContentQuotesDto>("quotes")?.let { dto ->
            _snapshot.value = _snapshot.value.copy(
                quotesRevision = dto.revision,
                quotes = dto.items.mapNotNull { item ->
                    if (item.id.isBlank()) return@mapNotNull null
                    RemoteQuote(item.id, item.copy, item.author, item.tone, item.weight)
                },
            )
        }
    }

    private inline fun <reified T> load(kind: String): T? {
        val row = runCatching { database.contentQueries.getContent(kind).executeAsOneOrNull() }.getOrNull()
            ?: return null
        return runCatching { json.decodeFromString<T>(row.payload) }.getOrNull()
    }

    private fun save(kind: String, revision: Int, payload: String) {
        runCatching {
            database.contentQueries.upsertContent(
                kind = kind,
                revision = revision.toLong(),
                etag = null,
                payload = payload,
            )
        }
    }
}
