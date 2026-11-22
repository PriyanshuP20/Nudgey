package com.littlebridge.nudgey.core.data.backup

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.backup.CsvBackupSession
import com.littlebridge.nudgey.core.domain.backup.CsvImportIssue
import com.littlebridge.nudgey.core.domain.backup.CsvImportPreview
import com.littlebridge.nudgey.core.domain.backup.CsvImportResult
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull

class SqlDelightUserDataManager(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
    private val clock: ActivityClock,
) : UserDataManager {

    override suspend fun exportJson(): String = withContext(dispatchers.io) {
        val focus = database.focusQueries.selectCompletedSessions().executeAsList()
        val reflections = database.reflectionsQueries.selectAllReflections().executeAsList()
        val activeFocus = database.focusQueries.selectActiveSession().executeAsOneOrNull()
        val breaks = database.breaksQueries.selectActiveBreakSession().executeAsOneOrNull()
        val activityCompleted = database.activitiesQueries.selectCompletedActivitySessions().executeAsList()
        val activityActive = database.activitiesQueries.selectActiveActivitySession().executeAsOneOrNull()
        val favorites = database.activitiesQueries.selectFavoriteActivityIds().executeAsList()
        val notifications = database.notificationsQueries.selectAppNotifications().executeAsList()
        val preferences = database.focusQueries.selectPreferencesByPrefix("").executeAsList()
        val forestAccount = database.forestQueries.selectForestAccount("local").executeAsOneOrNull()
        val forestTrees = database.forestQueries.selectForestTrees("local").executeAsList()
        val forestEvents = database.forestQueries.selectForestEvents("local").executeAsList()
        val forestRules = database.forestQueries.selectForestRuleSnapshots().executeAsList()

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
            append("],\n\"focusReflections\":[")
            reflections.forEachIndexed { index, item ->
                if (index > 0) append(',')
                append("{\"sessionId\":${item.session_id.json()},\"intention\":")
                append(item.intention?.json() ?: "null")
                append(",\"energy\":")
                append(item.energy?.json() ?: "null")
                append(",\"mood\":")
                append(item.mood?.json() ?: "null")
                append(",\"tag\":")
                append(item.tag?.json() ?: "null")
                append("}")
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
            append("},\n\"forestAccount\":")
            append(
                forestAccount?.let { account ->
                    "{\"ownerId\":${account.owner_id.json()}," +
                        "\"ruleVersion\":${account.rule_version}," +
                        "\"sessionBank\":${account.session_bank}," +
                        "\"secondsBank\":${account.seconds_bank}," +
                        "\"totalSessions\":${account.total_sessions}," +
                        "\"totalSeconds\":${account.total_seconds}," +
                        "\"activeIndex\":${account.active_index}," +
                        "\"plantedAtEpochMillis\":${account.planted_at_epoch_ms?.toString() ?: "null"}," +
                        "\"lastAppliedSeq\":${account.last_applied_seq}," +
                        "\"lastAppliedAtEpochMillis\":${account.last_applied_at_epoch_ms}," +
                        "\"backfillDone\":${account.backfill_done != 0L}}"
                } ?: "null",
            )
            append(",\n\"forestTrees\":[")
            forestTrees.forEachIndexed { index, item ->
                if (index > 0) append(',')
                append("{\"ownerId\":${item.owner_id.json()},")
                append("\"treeIndex\":${item.tree_index},\"species\":${item.species.json()},")
                append("\"ruleVersion\":${item.rule_version},")
                append("\"plantedAtEpochMillis\":${item.planted_at_epoch_ms?.toString() ?: "null"},")
                append("\"completedAtEpochMillis\":${item.completed_at_epoch_ms},")
                append("\"allocatedSessions\":${item.allocated_sessions},")
                append("\"allocatedSeconds\":${item.allocated_seconds}}")
            }
            append("],\n\"forestEvents\":[")
            forestEvents.forEachIndexed { index, item ->
                if (index > 0) append(',')
                append("{\"ownerId\":${item.owner_id.json()},")
                append("\"sessionId\":${item.session_id.json()},")
                append("\"focusedSeconds\":${item.focused_seconds},")
                append("\"completed\":${item.completed != 0L},")
                append("\"endedAtEpochMillis\":${item.ended_at_epoch_ms},")
                append("\"appliedSeq\":${item.applied_seq}}")
            }
            append("],\n\"forestRules\":[")
            forestRules.forEachIndexed { index, item ->
                if (index > 0) append(',')
                append("{\"version\":${item.version},")
                append("\"payloadJson\":${item.payload_json.json()}}")
            }
            append("]\n}")
        }
    }

    override suspend fun exportCsv(): String = withContext(dispatchers.io) {
        val sessions = database.focusQueries.selectCompletedSessions().executeAsList()
        val reflections = database.reflectionsQueries.selectAllReflections()
            .executeAsList()
            .associateBy { it.session_id }
        CsvBackupCodec.encode(
            sessions.map { session ->
                val reflection = reflections[session.id]
                CsvBackupSession(
                    id = session.id,
                    durationMillis = session.duration_ms,
                    startedAtEpochMillis = session.started_at_epoch_ms,
                    completedAtEpochMillis = session.completed_at_epoch_ms,
                    completedEpochDay = session.completed_epoch_day,
                    acknowledged = session.acknowledged != 0L,
                    intention = reflection?.intention,
                    energy = reflection?.energy,
                    mood = reflection?.mood,
                    tag = reflection?.tag,
                )
            },
        )
    }

    override suspend fun previewImport(content: String): CsvImportPreview =
        withContext(dispatchers.io) {
            val parsed = parseImport(content)
            val existing = database.focusQueries.selectCompletedSessions()
                .executeAsList()
                .mapTo(mutableSetOf()) { it.id }
            val duplicates = parsed.rows.count { it.id in existing }
            val accepted = parsed.rows.filter { it.id !in existing }
            CsvImportPreview(
                sessions = accepted.size,
                reflections = accepted.count { it.hasReflection() },
                duplicates = duplicates,
                invalid = parsed.invalid,
                issues = parsed.issues,
                firstEpochDay = accepted.minOfOrNull { it.completedEpochDay },
                lastEpochDay = accepted.maxOfOrNull { it.completedEpochDay },
                format = parsed.format,
            )
        }

    override suspend fun importData(content: String): CsvImportResult =
        withContext(dispatchers.io) {
            val parsed = parseImport(content)
            val existing = database.focusQueries.selectCompletedSessions()
                .executeAsList()
                .mapTo(mutableSetOf()) { it.id }
            var importedSessions = 0
            var importedReflections = 0
            var skipped = 0
            val now = clock.epochMillis()
            database.transaction {
                parsed.rows.forEach { row ->
                    if (row.id in existing) {
                        skipped += 1
                        return@forEach
                    }
                    database.focusQueries.importCompletedSession(
                        id = row.id,
                        duration_ms = row.durationMillis,
                        started_at_epoch_ms = row.startedAtEpochMillis,
                        completed_at_epoch_ms = row.completedAtEpochMillis,
                        completed_epoch_day = row.completedEpochDay,
                        acknowledged = if (row.acknowledged) 1L else 0L,
                    )
                    existing += row.id
                    importedSessions += 1
                    if (row.hasReflection()) {
                        database.reflectionsQueries.upsertReflection(
                            session_id = row.id,
                            intention = row.intention,
                            energy = row.energy,
                            mood = row.mood,
                            tag = row.tag,
                            updated_at_epoch_ms = now,
                        )
                        importedReflections += 1
                    }
                }
            }
            CsvImportResult(
                importedSessions = importedSessions,
                importedReflections = importedReflections,
                skippedDuplicates = skipped,
                failed = parsed.invalid,
            )
        }

    override suspend fun deleteAll(): Unit = withContext(dispatchers.io) {
        database.transaction {
            database.focusQueries.deleteAllActive()
            database.focusQueries.deleteAllCompleted()
            database.focusQueries.deleteAllPreferences()
            database.reflectionsQueries.deleteAllReflections()
            database.appGateQueries.deleteAllAppGateRules()
            database.appGateQueries.deleteAllAppGateUsage()
            database.appGateQueries.deleteAllAppGateEvents()
            database.forestQueries.deleteAllForestAccount()
            database.forestQueries.deleteAllForestEvents()
            database.forestQueries.deleteAllForestTrees()
            database.forestQueries.deleteAllForestRules()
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

    private data class ImportParse(
        val rows: List<CsvBackupSession>,
        val issues: List<CsvImportIssue>,
        val invalid: Int,
        val format: String,
    )

    private fun parseImport(content: String): ImportParse {
        val trimmed = content.trimStart()
        return if (trimmed.startsWith("{")) parseJsonImport(content) else {
            val parsed = CsvBackupCodec.parse(content)
            ImportParse(parsed.rows, parsed.issues, parsed.invalid, "CSV")
        }
    }

    private fun parseJsonImport(content: String): ImportParse {
        val root = runCatching { Json.parseToJsonElement(content) as? JsonObject }.getOrNull()
            ?: return ImportParse(
                emptyList(),
                listOf(CsvImportIssue(0, "The JSON file could not be read.")),
                1,
                "JSON",
            )
        val device = (root["device"] as? JsonObject) ?: root
        val sessions = (device["focusCompleted"] as? JsonArray).orEmpty()
        val reflections = (device["focusReflections"] as? JsonArray).orEmpty()
            .mapNotNull { it as? JsonObject }
            .associateBy { it["sessionId"].jsonString() }
        val issues = mutableListOf<CsvImportIssue>()
        val rows = mutableListOf<CsvBackupSession>()
        var invalid = 0
        sessions.forEachIndexed { index, element ->
            val item = element as? JsonObject
            val id = item?.get("id").jsonString()
            val duration = item?.get("durationMillis").jsonLong()
            val started = item?.get("startedAtEpochMillis").jsonLong()
            val completed = item?.get("completedAtEpochMillis").jsonLong()
            val day = item?.get("completedEpochDay").jsonLong()
            if (id.isNullOrBlank() || duration == null || duration <= 0L ||
                started == null || completed == null || completed < started || day == null || day < 0L
            ) {
                invalid += 1
                if (issues.size < 50) {
                    issues += CsvImportIssue(index + 1, "Session is missing or has invalid fields.")
                }
            } else {
                val reflection = reflections[id]
                rows += CsvBackupSession(
                    id = id,
                    durationMillis = duration,
                    startedAtEpochMillis = started,
                    completedAtEpochMillis = completed,
                    completedEpochDay = day,
                    acknowledged = item?.get("acknowledged").jsonBoolean() ?: true,
                    intention = reflection?.get("intention").jsonString(),
                    energy = reflection?.get("energy").jsonString(),
                    mood = reflection?.get("mood").jsonString(),
                    tag = reflection?.get("tag").jsonString(),
                )
            }
        }
        return ImportParse(rows, issues, invalid, "JSON")
    }

    private fun kotlinx.serialization.json.JsonElement?.jsonString(): String? =
        (this as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull

    private fun kotlinx.serialization.json.JsonElement?.jsonLong(): Long? =
        (this as? kotlinx.serialization.json.JsonPrimitive)?.longOrNull

    private fun kotlinx.serialization.json.JsonElement?.jsonBoolean(): Boolean? =
        (this as? kotlinx.serialization.json.JsonPrimitive)?.booleanOrNull

    private fun CsvBackupSession.hasReflection(): Boolean =
        !intention.isNullOrBlank() || !energy.isNullOrBlank() ||
            !mood.isNullOrBlank() || !tag.isNullOrBlank()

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
