package com.littlebridge.nudgey.core.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

/** Android driver implementation. Bound by the Android app shell. */
class AndroidDatabaseDriverFactory(
    private val context: Context,
) : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver =
        AndroidSqliteDriver(PostDatabase.Schema, context, DATABASE_NAME)

    override fun createFocusDriver(): SqlDriver =
        AndroidSqliteDriver(FocusDatabase.Schema, context, FOCUS_DATABASE_NAME)

    private companion object {
        const val DATABASE_NAME = "nudgey.db"
        const val FOCUS_DATABASE_NAME = "nudgey_focus.db"
    }
}
