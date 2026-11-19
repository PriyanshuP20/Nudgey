package com.littlebridge.nudgey.core.data.profile

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.profile.CompanionRepository
import com.littlebridge.nudgey.core.domain.profile.OceanCompanion
import kotlinx.coroutines.withContext

/**
 * Stores the chosen companion in the local preference table. It survives
 * process death, is deleted with the user's data, and is not synced.
 */
class CompanionRepositoryImpl(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
) : CompanionRepository {

    override suspend fun selected(): OceanCompanion = withContext(dispatchers.io) {
        database.focusQueries.selectPreference(KEY)
            .executeAsOneOrNull()
            ?.let { value -> runCatching { OceanCompanion.valueOf(value) }.getOrNull() }
            ?: OceanCompanion.JELLYFISH
    }

    override suspend fun select(companion: OceanCompanion): Unit =
        withContext(dispatchers.io) {
            database.focusQueries.upsertPreference(KEY, companion.name)
            Unit
        }

    private companion object {
        const val KEY = "ocean_companion"
    }
}
