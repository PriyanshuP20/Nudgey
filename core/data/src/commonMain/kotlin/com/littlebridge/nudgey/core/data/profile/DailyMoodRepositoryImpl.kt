package com.littlebridge.nudgey.core.data.profile

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.DailyMoodRepository
import kotlinx.coroutines.withContext

/**
 * Stores the daily check-in in the existing local preference table so it
 * survives process death without a schema migration. It is deleted with the
 * rest of the user's local data and is intentionally not synced yet.
 */
class DailyMoodRepositoryImpl(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
) : DailyMoodRepository {

    override suspend fun mood(epochDay: Long): DailyMood? = withContext(dispatchers.io) {
        database.focusQueries.selectPreference(key(epochDay))
            .executeAsOneOrNull()
            ?.let { value -> runCatching { DailyMood.valueOf(value) }.getOrNull() }
    }

    override suspend fun save(epochDay: Long, mood: DailyMood): Unit =
        withContext(dispatchers.io) {
            database.focusQueries.upsertPreference(key(epochDay), mood.name)
            Unit
        }

    private fun key(epochDay: Long): String = "$KEY_PREFIX$epochDay"

    private companion object {
        const val KEY_PREFIX = "daily_mood_"
    }
}
