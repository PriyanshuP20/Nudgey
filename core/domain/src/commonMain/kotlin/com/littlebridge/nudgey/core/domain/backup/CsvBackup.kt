package com.littlebridge.nudgey.core.domain.backup

/** One focus session plus its optional local reflection. */
data class CsvBackupSession(
    val id: String,
    val durationMillis: Long,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long,
    val completedEpochDay: Long,
    val acknowledged: Boolean,
    val intention: String? = null,
    val energy: String? = null,
    val mood: String? = null,
    val tag: String? = null,
)

data class CsvImportIssue(val row: Int, val message: String)

data class CsvImportPreview(
    val sessions: Int = 0,
    val reflections: Int = 0,
    val duplicates: Int = 0,
    val invalid: Int = 0,
    val issues: List<CsvImportIssue> = emptyList(),
    val firstEpochDay: Long? = null,
    val lastEpochDay: Long? = null,
    val format: String = "CSV",
) {
    val canImport: Boolean get() = sessions > 0
}

data class CsvImportResult(
    val importedSessions: Int,
    val importedReflections: Int,
    val skippedDuplicates: Int,
    val failed: Int,
)

data class CsvParseResult(
    val rows: List<CsvBackupSession>,
    val issues: List<CsvImportIssue>,
    val invalid: Int,
)
