package com.littlebridge.nudgey.core.data.mission

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.mission.MissionStore
import kotlinx.coroutines.withContext

class SqlDelightMissionStore(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
) : MissionStore {
    override suspend fun read(key: String): String? = withContext(dispatchers.io) {
        database.focusQueries.selectPreference(key).executeAsOneOrNull()
    }

    override suspend fun write(key: String, value: String): Unit = withContext(dispatchers.io) {
        database.focusQueries.upsertPreference(key, value)
    }

    override suspend fun entries(prefix: String): Map<String, String> = withContext(dispatchers.io) {
        database.focusQueries
            .selectPreferencesByPrefix(prefix)
            .executeAsList()
            .associate { it.key to it.value_ }
    }
}
