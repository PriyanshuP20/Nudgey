package com.littlebridge.samplecodebase.core.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

/** Android driver implementation. Bound by the Android app shell. */
class AndroidDatabaseDriverFactory(
    private val context: Context,
) : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver =
        AndroidSqliteDriver(PostDatabase.Schema, context, DATABASE_NAME)

    private companion object {
        const val DATABASE_NAME = "samplecodebase.db"
    }
}
