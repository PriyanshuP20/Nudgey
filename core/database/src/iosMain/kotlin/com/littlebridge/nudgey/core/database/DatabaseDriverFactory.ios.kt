package com.littlebridge.nudgey.core.database

import app.cash.sqldelight.db.SqlDriver
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import app.cash.sqldelight.driver.native.NativeSqliteDriver

/** iOS driver implementation. Bound by the iOS app shell. */
class IosDatabaseDriverFactory : DatabaseDriverFactory {
    override fun createFocusDriver(): SqlDriver =
        NativeSqliteDriver(FocusDatabase.Schema, FOCUS_DATABASE_NAME)

    private companion object {
        const val FOCUS_DATABASE_NAME = "nudgey_focus.db"
    }
}
