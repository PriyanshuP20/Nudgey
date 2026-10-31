package com.littlebridge.nudgey.core.data.activity

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.data.sync.SyncScheduler
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.activity.ActiveActivitySession
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionStatus
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightActivityStore(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
    private val syncStore: SyncStore? = null,
    private val syncScheduler: (() -> SyncScheduler)? = null,
    private val clock: ActivityClock? = null,
) : ActivityStore {

    private val queries get() = database.activitiesQueries

    override fun observeFavoriteIds(): Flow<Set<String>> =
        queries.selectFavoriteActivityIds()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { it.toSet() }

    override suspend fun setFavorite(
        activityId: String,
        favorite: Boolean,
        nowEpochMillis: Long,
    ): Unit = withContext(dispatchers.io) {
        if (favorite) {
            queries.insertFavorite(activityId, nowEpochMillis)
        } else {
            queries.deleteFavorite(activityId)
        }
    }

    override fun observeActiveSession(): Flow<ActiveActivitySession?> =
        queries.selectActiveActivitySession { id, activityId, status, durationMs, startedAt, endsAt, pausedRemaining, _ ->
            ActiveActivitySession(
                id = id,
                activityId = activityId,
                status = if (status == ActivitySessionStatus.PAUSED.name) {
                    ActivitySessionStatus.PAUSED
                } else {
                    ActivitySessionStatus.RUNNING
                },
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                endsAtEpochMillis = endsAt,
                remainingWhenPausedMillis = pausedRemaining,
            )
        }
            .asFlow()
            .mapToOneOrNull(dispatchers.io)

    override suspend fun getActiveSession(): ActiveActivitySession? = withContext(dispatchers.io) {
        queries.selectActiveActivitySession { id, activityId, status, durationMs, startedAt, endsAt, pausedRemaining, _ ->
            ActiveActivitySession(
                id = id,
                activityId = activityId,
                status = if (status == ActivitySessionStatus.PAUSED.name) {
                    ActivitySessionStatus.PAUSED
                } else {
                    ActivitySessionStatus.RUNNING
                },
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                endsAtEpochMillis = endsAt,
                remainingWhenPausedMillis = pausedRemaining,
            )
        }.executeAsOneOrNull()
    }

    override suspend fun saveActiveSession(session: ActiveActivitySession): Unit = withContext(dispatchers.io) {
        queries.upsertActiveActivitySession(
            id = session.id,
            activity_id = session.activityId,
            status = session.status.name,
            duration_ms = session.durationMillis,
            started_at_epoch_ms = session.startedAtEpochMillis,
            ends_at_epoch_ms = session.endsAtEpochMillis,
            remaining_when_paused_ms = session.remainingWhenPausedMillis,
            updated_at_epoch_ms = session.startedAtEpochMillis,
        )
    }

    override suspend fun clearActiveSession(): Unit = withContext(dispatchers.io) {
        queries.deleteAllActiveActivitySessions()
    }

    override suspend fun completeSession(session: CompletedActivitySession): Unit = withContext(dispatchers.io) {
        database.transaction {
            queries.insertCompletedActivitySession(
                id = session.id,
                activity_id = session.activityId,
                duration_ms = session.durationMillis,
                started_at_epoch_ms = session.startedAtEpochMillis,
                completed_at_epoch_ms = session.completedAtEpochMillis,
                completed_epoch_day = session.completedEpochDay,
            )
            queries.deleteActiveActivitySession(session.id)
        }
        syncStore?.enqueueActivity(session, clock?.timeZoneId() ?: "UTC")
        syncScheduler?.invoke()?.requestSync()
        Unit
    }

    override suspend fun getCompletedSession(id: String): CompletedActivitySession? =
        withContext(dispatchers.io) {
            queries.selectCompletedActivitySessionById(id) { sessionId, activityId, durationMs, startedAt, completedAt, completedDay ->
                CompletedActivitySession(
                    id = sessionId,
                    activityId = activityId,
                    durationMillis = durationMs,
                    startedAtEpochMillis = startedAt,
                    completedAtEpochMillis = completedAt,
                    completedEpochDay = completedDay,
                )
            }.executeAsOneOrNull()
        }

    override fun observeCompletedSessions(): Flow<List<CompletedActivitySession>> =
        queries.selectCompletedActivitySessions { id, activityId, durationMs, startedAt, completedAt, completedDay ->
            CompletedActivitySession(
                id = id,
                activityId = activityId,
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                completedAtEpochMillis = completedAt,
                completedEpochDay = completedDay,
            )
        }
            .asFlow()
            .mapToList(dispatchers.io)
}
