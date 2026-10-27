package com.littlebridge.nudgey.core.data.focus

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FocusRepositoryImpl(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
) : FocusRepository, FocusPreferencesRepository {

    override suspend fun getActiveSession(): ActiveFocusSession? = withContext(dispatchers.io) {
        database.focusQueries.selectActiveSession { id, status, durationMs, startedAt, endsAt, pausedRemaining, _ ->
            ActiveFocusSession(
                id = id,
                status = if (status == FocusSessionStatus.PAUSED.name) {
                    FocusSessionStatus.PAUSED
                } else {
                    FocusSessionStatus.RUNNING
                },
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                endsAtEpochMillis = endsAt,
                remainingWhenPausedMillis = pausedRemaining,
            )
        }.executeAsOneOrNull()
    }

    override fun observeActiveSession(): Flow<ActiveFocusSession?> =
        database.focusQueries.selectActiveSession { id, status, durationMs, startedAt, endsAt, pausedRemaining, _ ->
            ActiveFocusSession(
                id = id,
                status = if (status == FocusSessionStatus.PAUSED.name) {
                    FocusSessionStatus.PAUSED
                } else {
                    FocusSessionStatus.RUNNING
                },
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                endsAtEpochMillis = endsAt,
                remainingWhenPausedMillis = pausedRemaining,
            )
        }
            .asFlow()
            .mapToOneOrNull(dispatchers.io)

    override suspend fun saveActiveSession(session: ActiveFocusSession): Unit = withContext(dispatchers.io) {
        database.focusQueries.upsertActiveSession(
            id = session.id,
            status = session.status.name,
            duration_ms = session.durationMillis,
            started_at_epoch_ms = session.startedAtEpochMillis,
            ends_at_epoch_ms = session.endsAtEpochMillis,
            remaining_when_paused_ms = session.remainingWhenPausedMillis,
            updated_at_epoch_ms = session.startedAtEpochMillis,
        )
    }

    override suspend fun clearActiveSession(): Unit = withContext(dispatchers.io) {
        database.focusQueries.deleteAllActive()
    }

    override suspend fun completeSession(session: CompletedFocusSession): FocusStats =
        withContext(dispatchers.io) {
            database.focusQueries.transaction {
                database.focusQueries.insertCompletedSession(
                    id = session.id,
                    duration_ms = session.durationMillis,
                    started_at_epoch_ms = session.startedAtEpochMillis,
                    completed_at_epoch_ms = session.completedAtEpochMillis,
                    completed_epoch_day = session.completedEpochDay,
                )
                database.focusQueries.deleteActiveSession(session.id)
            }
            statsFor(session.completedEpochDay)
        }

    override suspend fun latestUnacknowledgedCompletion(): CompletedFocusSession? =
        withContext(dispatchers.io) {
            database.focusQueries.selectLatestUnacknowledged { id, durationMs, startedAt, completedAt, epochDay, _ ->
                CompletedFocusSession(
                    id = id,
                    durationMillis = durationMs,
                    startedAtEpochMillis = startedAt,
                    completedAtEpochMillis = completedAt,
                    completedEpochDay = epochDay,
                )
            }.executeAsOneOrNull()
        }

    override suspend fun acknowledgeCompletion(id: String): Unit = withContext(dispatchers.io) {
        database.focusQueries.acknowledgeCompletedSession(id)
    }

    override fun observeCompletedSessions(): Flow<List<CompletedFocusSession>> =
        database.focusQueries.selectCompletedSessions { id, durationMs, startedAt, completedAt, epochDay, _ ->
            CompletedFocusSession(
                id = id,
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                completedAtEpochMillis = completedAt,
                completedEpochDay = epochDay,
            )
        }
            .asFlow()
            .mapToList(dispatchers.io)

    override suspend fun statsFor(epochDay: Long): FocusStats =
        withContext(dispatchers.io) { statsForDay(epochDay) }

    override suspend fun load(): FocusPreferences = withContext(dispatchers.io) {
        val duration = database.focusQueries.selectPreference(KEY_DURATION_MINUTES)
            .executeAsOneOrNull()
            ?.toIntOrNull()
            ?.coerceIn(FocusPreferences.MIN_DURATION_MINUTES, FocusPreferences.MAX_DURATION_MINUTES)
            ?: FocusPreferences.DEFAULT_DURATION_MINUTES
        val keep = database.focusQueries.selectPreference(KEY_KEEP_ME_IN_FOCUS)
            .executeAsOneOrNull()
            ?.toBooleanStrictOrNull()
            ?: false
        FocusPreferences(defaultDurationMinutes = duration, keepMeInFocus = keep)
    }

    override suspend fun setDefaultDurationMinutes(minutes: Int): Unit = withContext(dispatchers.io) {
        database.focusQueries.upsertPreference(
            KEY_DURATION_MINUTES,
            minutes.coerceIn(FocusPreferences.MIN_DURATION_MINUTES, FocusPreferences.MAX_DURATION_MINUTES).toString(),
        )
    }

    override suspend fun setKeepMeInFocus(enabled: Boolean): Unit = withContext(dispatchers.io) {
        database.focusQueries.upsertPreference(KEY_KEEP_ME_IN_FOCUS, enabled.toString())
    }

    private suspend fun statsForDay(epochDay: Long): FocusStats {
        val today = database.focusQueries.selectStatsForDay(epochDay).executeAsOne()
        val days = database.focusQueries.selectCompletedDays().executeAsList().toSet()
        var cursor = if (epochDay in days) epochDay else epochDay - 1
        var streak = 0
        while (cursor in days) {
            streak += 1
            cursor -= 1
        }
        return FocusStats(
            sessionsToday = today.session_count.toInt(),
            minutesToday = ((today.duration_ms ?: 0L) / 60_000L).toInt(),
            streakDays = streak,
        )
    }

    private companion object {
        const val KEY_DURATION_MINUTES = "default_duration_minutes"
        const val KEY_KEEP_ME_IN_FOCUS = "keep_me_in_focus"
    }
}
