package com.littlebridge.samplecodebase.core.database

import app.cash.sqldelight.db.SqlDriver

/**
 * Creates a platform-specific SQLDelight [SqlDriver]. Implementations are
 * provided per platform via DI — no expect/actual.
 */
interface DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}
