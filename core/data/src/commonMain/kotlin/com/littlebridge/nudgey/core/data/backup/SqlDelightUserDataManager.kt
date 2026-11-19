package com.littlebridge.nudgey.core.data.backup

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import kotlinx.coroutines.withContext

class SqlDelightUserDataManager(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
    private val clock: ActivityClock,
) : UserDataManager {

    override suspend fun exportJson(): String = withContext(dispatchers.io) {
        val focus = database.focusQueries.selectCompletedSessions().executeAsList()
        val activeFocus = database.focusQueries.selectActiveSession().executeAsOneOrNull()
        val breaks = database.breaksQueries.selectActiveBreakSession().executeAsOneOrNull()
        val activityCompleted = database.activitiesQueries.selectCompletedActivitySessions().executeAsList()
        val activityActive = database.activitiesQueries.selectActiveActivitySession().executeAsOneOrNull()
        val favorites = database.activitiesQueries.selectFavoriteActivityIds().executeAsList()
        val notifications = database.notificationsQueries.selectAppNotifications().executeAsList()
        val preferences = database.focusQueries.selectPreferencesByPrefix("").executeAsList()

        buildString {
            append("{\n")
            append("\"exportedAtEpochMillis\":${clock.epochMillis()},\n")
            append("\"focusCompleted\":[")
            focus.forEachIndexed { index, item ->
                if (index > 0) append(',')
                append("{\"id\":${item.id.json()},\"durationMillis\":${item.duration_ms},")
                append("\"startedAtEpochMillis\":${item.started_at_epoch_ms},")
                append("\"completedAtEpochMillis\":${item.completed_at_epoch_ms},")
                append("\"completedEpochDay\":${item.completed_epoch_day}}")
            }
            append("],\n\"focusActive\":")
            append(
                activeFocus?.let {
                    "{\"id\":${it.id.json()},\"status\":${it.status.json()},\"durationMillis\":${it.duration_ms}," +
                        "\"startedAtEpochMillis\":${it.started_at_epoch_ms},\"endsAtEpochMillis\":${it.ends_at_epoch_ms}}"
                } ?: "null",
            )
            append(",\n\"breakActive\":")
            append(
                breaks?.let {
                    "{\"id\":${it.id.json()},\"type\":${it.type.json()},\"status\":${it.status.json()}," +
                        "\"durationMillis\":${it.duration_ms},\"endsAtEpochMillis\":${it.ends_at_epoch_ms}}"
                } ?: "null",
            )
            append(",\n\"activityCompleted\":[")
            activityCompleted.forEachIndexed { index, item ->
                if (index > 0) append(',')
                append("{\"id\":${item.id.json()},\"activityId\":${item.activity_id.json()},")
                append("\"durationMillis\":${item.duration_ms},")
                append("\"startedAtEpochMillis\":${item.started_at_epoch_ms},")
                append("\"completedAtEpochMillis\":${item.completed_at_epoch_ms},")
                append("\"completedEpochDay\":${item.completed_epoch_day}}")
            }
            append("],\n\"activityActive\":")
            append(
                activityActive?.let {
                    "{\"id\":${it.id.json()},\"activityId\":${it.activity_id.json()},\"status\":${it.status.json()}," +
                        "\"durationMillis\":${it.duration_ms},\"endsAtEpochMillis\":${it.ends_at_epoch_ms}}"
                } ?: "null",
            )
            append(",\n\"activityFavorites\":[")
            favorites.forEachIndexed { index, id ->
                if (index > 0) append(',')
                append(id.json())
            }
            append("],\n\"notifications\":[")
            notifications.forEachIndexed { index, item ->
                if (index > 0) append(',')
                append("{\"id\":${item.id.json()},\"category\":${item.category.json()},")
                append("\"title\":${item.title.json()},\"description\":${item.description.json()},")
                append("\"createdAtEpochMillis\":${item.created_at_epoch_ms},")
                append("\"createdEpochDay\":${item.created_epoch_day},\"read\":${item.is_read != 0L},")
                append("\"actionType\":${item.action_type.json()},")
                append("\"actionTarget\":${item.action_target?.json() ?: "null"}}")
            }
            append("],\n\"preferences\":{")
            preferences.forEachIndexed { index, item ->
                if (index > 0) append(',')
                append("${item.key.json()}:${item.value_.json()}")
            }
            append("}\n}")
        }
    }

    override suspend fun deleteAll(): Unit = withContext(dispatchers.io) {
        database.transaction {
            database.focusQueries.deleteAllActive()
            database.focusQueries.deleteAllCompleted()
            database.focusQueries.deleteAllPreferences()
            database.reflectionsQueries.deleteAllReflections()
            database.breaksQueries.deleteAllActiveBreakSessions()
            database.activitiesQueries.deleteAllActiveActivitySessions()
            database.activitiesQueries.deleteAllCompletedActivitySessions()
            database.activitiesQueries.deleteAllFavorites()
            database.notificationsQueries.deleteAllAppNotifications()
            database.syncQueries.deleteAllOutboxOperations()
            database.syncQueries.deleteAllSyncState()
        }
    }

    override suspend fun progressSummary(): LocalProgressSummary = withContext(dispatchers.io) {
        val focusRows = database.focusQueries.selectCompletedSessions().executeAsList()
        val activityRows = database.activitiesQueries.selectCompletedActivitySessions().executeAsList()
        val focusSessions = focusRows.map { row ->
            CompletedFocusSession(
                id = row.id,
                durationMillis = row.duration_ms,
                startedAtEpochMillis = row.started_at_epoch_ms,
                completedAtEpochMillis = row.completed_at_epoch_ms,
                completedEpochDay = row.completed_epoch_day,
            )
        }
        LocalProgressSummary(
            focusSessions = focusSessions.size,
            focusMinutes = (focusSessions.sumOf { it.durationMillis } / 60_000L).toInt(),
            currentStreakDays = FocusStatsCalculator
                .calculate(focusSessions, clock.localEpochDay())
                .streakDays,
            activities = activityRows.size,
        )
    }

    private fun String.json(): String = buildString {
        append('"')
        this@json.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(char)
            }
        }
        append('"')
    }
}
