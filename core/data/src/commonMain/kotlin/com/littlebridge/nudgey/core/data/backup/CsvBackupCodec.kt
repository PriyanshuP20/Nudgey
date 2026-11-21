package com.littlebridge.nudgey.core.data.backup

import com.littlebridge.nudgey.core.domain.backup.CsvBackupSession
import com.littlebridge.nudgey.core.domain.backup.CsvImportIssue
import com.littlebridge.nudgey.core.domain.focus.FocusEnergy
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.backup.CsvParseResult

/**
 * RFC 4180 codec for Nudgey's portable session journal. One row is one focus
 * session; reflection fields are optional. The schema version is checked before
 * any row is trusted.
 */
object CsvBackupCodec {
    const val SCHEMA_VERSION = 1
    const val RECORD_TYPE = "focus_session"
    const val MAX_BYTES = 5 * 1024 * 1024
    const val MAX_ROWS = 100_000
    private val header = listOf(
        "schema_version",
        "record_type",
        "session_id",
        "duration_ms",
        "started_at_epoch_ms",
        "completed_at_epoch_ms",
        "completed_epoch_day",
        "acknowledged",
        "intention",
        "energy",
        "mood",
        "tag",
    )

    fun encode(sessions: List<CsvBackupSession>): String = buildString {
        append(header.joinToString(","))
        append("\r\n")
        sessions.forEach { session ->
            append(
                listOf(
                    SCHEMA_VERSION.toString(),
                    RECORD_TYPE,
                    session.id,
                    session.durationMillis.toString(),
                    session.startedAtEpochMillis.toString(),
                    session.completedAtEpochMillis.toString(),
                    session.completedEpochDay.toString(),
                    if (session.acknowledged) "1" else "0",
                    session.intention.orEmpty(),
                    session.energy.orEmpty(),
                    session.mood.orEmpty(),
                    session.tag.orEmpty(),
                ).joinToString(",") { it.csvField() },
            )
            append("\r\n")
        }
    }

    fun parse(csv: String): CsvParseResult {
        if (csv.toByteArray().size > MAX_BYTES) {
            return CsvParseResult(
                rows = emptyList(),
                issues = listOf(CsvImportIssue(0, "File is larger than 5 MB.")),
                invalid = 1,
            )
        }
        val clean = csv.removePrefix("\uFEFF")
        val parsed = parseRows(clean)
        if (parsed.isEmpty()) {
            return CsvParseResult(emptyList(), listOf(CsvImportIssue(0, "The file is empty.")), 1)
        }
        val actualHeader = parsed.first().map { it.trim().lowercase() }
        if (actualHeader != header) {
            return CsvParseResult(
                emptyList(),
                listOf(CsvImportIssue(1, "Unrecognised CSV header.")),
                1,
            )
        }
        val issues = mutableListOf<CsvImportIssue>()
        val rows = mutableListOf<CsvBackupSession>()
        var invalid = 0
        parsed.drop(1).take(MAX_ROWS).forEachIndexed { index, fields ->
            val rowNumber = index + 2
            if (fields.all { it.isBlank() }) return@forEachIndexed
            val issue = validateRow(fields)
            if (issue != null) {
                invalid += 1
                if (issues.size < 50) issues += CsvImportIssue(rowNumber, issue)
            } else {
                rows += fields.toSession()
            }
        }
        if (parsed.size - 1 > MAX_ROWS) {
            issues += CsvImportIssue(0, "Only the first $MAX_ROWS rows are checked.")
        }
        return CsvParseResult(rows, issues, invalid)
    }

    private fun validateRow(fields: List<String>): String? {
        if (fields.size != header.size) return "Expected ${header.size} columns, found ${fields.size}."
        if (fields[0].trim() != SCHEMA_VERSION.toString()) return "Unsupported schema version."
        if (fields[1].trim() != RECORD_TYPE) return "Unsupported record type."
        if (fields[2].isBlank()) return "Session id is missing."
        val duration = fields[3].toLongOrNull() ?: return "Duration is not a number."
        if (duration <= 0L) return "Duration must be positive."
        val started = fields[4].toLongOrNull() ?: return "Start time is not a number."
        val completed = fields[5].toLongOrNull() ?: return "Completion time is not a number."
        if (started < 0L || completed < 0L || completed < started) return "Timestamps are invalid."
        val day = fields[6].toLongOrNull() ?: return "Epoch day is not a number."
        if (day < 0L) return "Epoch day must be non-negative."
        if (fields[7].trim() !in setOf("0", "1", "true", "false")) {
            return "Acknowledged must be 0 or 1."
        }
        if (fields[9].isNotBlank() && FocusEnergy.entries.none { it.name.equals(fields[9].trim(), true) }) {
            return "Unknown energy value."
        }
        if (fields[10].isNotBlank() && FocusReflectionMood.entries.none { it.name.equals(fields[10].trim(), true) }) {
            return "Unknown mood value."
        }
        return null
    }

    private fun List<String>.toSession(): CsvBackupSession = CsvBackupSession(
        id = this[2].trim(),
        durationMillis = this[3].trim().toLong(),
        startedAtEpochMillis = this[4].trim().toLong(),
        completedAtEpochMillis = this[5].trim().toLong(),
        completedEpochDay = this[6].trim().toLong(),
        acknowledged = this[7].trim() == "1" || this[7].trim().equals("true", true),
        intention = this[8].takeIf { it.isNotBlank() },
        energy = this[9].trim().takeIf { it.isNotBlank() }
            ?.let { value -> FocusEnergy.entries.firstOrNull { it.name.equals(value, true) }?.name },
        mood = this[10].trim().takeIf { it.isNotBlank() }
            ?.let { value -> FocusReflectionMood.entries.firstOrNull { it.name.equals(value, true) }?.name },
        tag = this[11].trim().takeIf { it.isNotBlank() },
    )

    /** Minimal RFC 4180 scanner that keeps commas/newlines inside quotes. */
    private fun parseRows(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var fields = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var index = 0
        while (index < input.length) {
            val char = input[index]
            when {
                quoted && char == '"' && index + 1 < input.length && input[index + 1] == '"' -> {
                    field.append('"')
                    index += 1
                }
                char == '"' -> quoted = !quoted
                char == ',' && !quoted -> {
                    fields += field.toString()
                    field.clear()
                }
                (char == '\n' || char == '\r') && !quoted -> {
                    if (char == '\r' && index + 1 < input.length && input[index + 1] == '\n') {
                        index += 1
                    }
                    fields += field.toString()
                    field.clear()
                    if (fields.any { it.isNotEmpty() }) rows += fields
                    fields = mutableListOf()
                }
                else -> field.append(char)
            }
            index += 1
        }
        if (field.isNotEmpty() || fields.isNotEmpty()) {
            fields += field.toString()
            if (fields.any { it.isNotEmpty() }) rows += fields
        }
        return rows
    }

    private fun String.csvField(): String {
        val needsQuotes = any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        if (!needsQuotes) return this
        return buildString {
            append('"')
            this@csvField.forEach { char ->
                if (char == '"') append("\"\"") else append(char)
            }
            append('"')
        }
    }
}
