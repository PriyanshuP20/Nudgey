package com.littlebridge.nudgey.core.domain.backup

/** A compact view of the progress currently stored on this device. */
data class LocalProgressSummary(
    val focusSessions: Int = 0,
    val focusMinutes: Int = 0,
    val currentStreakDays: Int = 0,
    val activities: Int = 0,
)

/**
 * Local-first data ownership seam. Export is a portable JSON document; delete
 * removes Nudgey's local wellbeing data, including preferences and history.
 */
interface UserDataManager {
    suspend fun exportJson(): String

    /** RFC 4180 CSV with one focus session + reflection per row. */
    suspend fun exportCsv(): String

    /** Parses CSV or Nudgey JSON and reports counts before anything is written. */
    suspend fun previewImport(content: String): CsvImportPreview

    /** Imports valid rows idempotently. Never deletes or replaces existing data. */
    suspend fun importData(content: String): CsvImportResult

    suspend fun deleteAll()

    /** Summary used to explain what a guest would bring into an account. */
    suspend fun progressSummary(): LocalProgressSummary
}
