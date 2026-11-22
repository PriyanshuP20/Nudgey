package com.littlebridge.nudgey.core.data.forest

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.forest.ForestGrowthResult
import com.littlebridge.nudgey.core.domain.forest.ForestRepository
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.core.domain.forest.ForestSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

class SqlDelightForestRepository(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
    private val projector: ForestProjector,
) : ForestRepository {

    override fun observeState(): Flow<ForestState> {
        val accounts = database.forestQueries.selectForestAccount(OWNER_ID)
            .asFlow()
            .mapToList(dispatchers.io)
        val trees = database.forestQueries.selectForestTrees(OWNER_ID)
            .asFlow()
            .mapToList(dispatchers.io)
        return combine(accounts, trees) { accountRows, treeRows ->
            forestState(accountRows.firstOrNull(), treeRows)
        }
    }

    override suspend fun state(): ForestState = withContext(dispatchers.io) {
        forestState(
            account = database.forestQueries.selectForestAccount(OWNER_ID).executeAsOneOrNull(),
            trees = database.forestQueries.selectForestTrees(OWNER_ID).executeAsList(),
        )
    }

    override suspend fun summary(): ForestSummary = state().summary()

    override suspend fun backfillIfNeeded(): ForestGrowthResult = projector.sync()

    override suspend fun syncFromHistory(): ForestGrowthResult = projector.sync()

    override suspend fun applyCompletedSession(sessionId: String): ForestGrowthResult =
        projector.sync(targetSessionId = sessionId)

    private companion object {
        const val OWNER_ID = "local"
    }
}
