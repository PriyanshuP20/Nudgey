package com.littlebridge.samplecodebase.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

/** iOS driver implementation. Bound by the iOS app shell. */
class IosDatabaseDriverFactory : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver =
        NativeSqliteDriver(PostDatabase.Schema, DATABASE_NAME)

    private companion object {
        const val DATABASE_NAME = "samplecodebase.db"
    }
}
