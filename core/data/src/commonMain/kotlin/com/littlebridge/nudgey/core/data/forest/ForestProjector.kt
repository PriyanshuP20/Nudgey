package com.littlebridge.nudgey.core.data.forest

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.forest.CompletedForestTree
import com.littlebridge.nudgey.core.domain.forest.ForestEngine
import com.littlebridge.nudgey.core.domain.forest.ForestEvent
import com.littlebridge.nudgey.core.domain.forest.ForestGrowthResult
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.core.domain.forest.GrowthRules
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Projects completed focus sessions into the forest ledger. The repo owns the
 * transaction and Mutex; the engine stays pure and deterministic.
 */
class ForestProjector(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
    private val clock: ActivityClock,
    private val featureFlags: FeatureFlags,
) {
    private val mutex = Mutex()

    suspend fun sync(targetSessionId: String? = null): ForestGrowthResult =
        withContext(dispatchers.io) {
            mutex.withLock {
                if (!featureFlags.isEnabled(Feature.LIVING_FOREST)) {
                    return@withLock ForestGrowthResult.empty(readStateNow())
                }
                var result: ForestGrowthResult? = null
                database.transaction {
                    result = syncLocked(targetSessionId)
                }
                result ?: ForestGrowthResult.empty(readStateNow())
            }
        }

    suspend fun currentState(): ForestState = withContext(dispatchers.io) { readStateNow() }

    private fun syncLocked(targetSessionId: String?): ForestGrowthResult {
        val account = database.forestQueries.selectForestAccount(OWNER_ID).executeAsOneOrNull()
        val treeRows = database.forestQueries.selectForestTrees(OWNER_ID).executeAsList()
        val wasBackfill = account == null || account.backfill_done == 0L
        if (account != null && account.rule_version != GrowthRules.V1.version.toLong()) {
            return ForestGrowthResult.empty(forestState(account, treeRows))
        }

        var state = forestState(account, treeRows)
        val sessions = database.forestQueries
            .selectUnprocessedCompletedSessions(OWNER_ID)
            .executeAsList()
        if (sessions.isEmpty() && account != null) {
            return ForestGrowthResult.empty(state)
        }

        var lastSeq = account?.last_applied_seq ?: 0L
        val allNewTrees = mutableListOf<CompletedForestTree>()
        var anyStageChanged = false
        var targetSeen = false
        var targetNewTrees: List<CompletedForestTree> = emptyList()
        var targetStageChanged = false

        for (session in sessions) {
            val focusedSeconds = (session.duration_ms / 1_000L)
                .coerceIn(0L, GrowthRules.MAX_EVENT_SECONDS)
            val event = runCatching {
                ForestEvent(
                    sessionId = session.id,
                    focusedSeconds = focusedSeconds,
                    completed = true,
                    endedAtEpochMs = session.completed_at_epoch_ms,
                )
            }.getOrNull() ?: continue

            val growth = ForestEngine.apply(state, event)
            state = growth.state
            lastSeq += 1
            database.forestQueries.insertForestEvent(
                owner_id = OWNER_ID,
                session_id = event.sessionId,
                focused_seconds = event.focusedSeconds,
                completed = 1L,
                ended_at_epoch_ms = event.endedAtEpochMs,
                applied_seq = lastSeq,
            )
            growth.newTrees.forEach { tree ->
                database.forestQueries.insertForestTree(
                    owner_id = OWNER_ID,
                    tree_index = tree.index.toLong(),
                    species = tree.species.id,
                    rule_version = tree.rulesVersion.toLong(),
                    planted_at_epoch_ms = tree.plantedAtEpochMs,
                    completed_at_epoch_ms = tree.completedAtEpochMs,
                    allocated_sessions = tree.allocatedSessions,
                    allocated_seconds = tree.allocatedSeconds,
                )
            }
            allNewTrees += growth.newTrees
            if (growth.stageChanged && growth.newTrees.isEmpty()) anyStageChanged = true
            if (targetSessionId != null && event.sessionId == targetSessionId) {
                targetSeen = true
                targetNewTrees = growth.newTrees
                targetStageChanged = growth.stageChanged
            }
        }

        database.forestQueries.upsertForestAccount(
            owner_id = OWNER_ID,
            rule_version = GrowthRules.V1.version.toLong(),
            session_bank = state.bankSessions,
            seconds_bank = state.bankSeconds,
            total_sessions = state.totalSessions,
            total_seconds = state.totalSeconds,
            active_index = state.completed.size.toLong(),
            planted_at_epoch_ms = state.plantedAtEpochMs,
            last_applied_seq = lastSeq,
            last_applied_at_epoch_ms = clock.epochMillis(),
            backfill_done = 1L,
        )
        database.forestQueries.insertForestRuleSnapshot(
            version = GrowthRules.V1.version.toLong(),
            payload_json = RULES_V1_JSON,
        )

        return ForestGrowthResult(
            state = state,
            newTrees = if (targetSessionId != null) targetNewTrees else allNewTrees,
            stageChanged = if (targetSessionId != null) {
                targetStageChanged
            } else {
                anyStageChanged && allNewTrees.isEmpty()
            },
            duplicate = sessions.isEmpty() || (targetSessionId != null && !targetSeen),
            isBackfill = wasBackfill && sessions.isNotEmpty(),
        )
    }

    private fun readStateNow(): ForestState = forestState(
        account = database.forestQueries.selectForestAccount(OWNER_ID).executeAsOneOrNull(),
        trees = database.forestQueries.selectForestTrees(OWNER_ID).executeAsList(),
    )

    private companion object {
        const val OWNER_ID = "local"

        /** Pinned V1 fixture; the app also embeds GrowthRules.V1 in code. */
        const val RULES_V1_JSON = """{"schemaVersion":1,"ruleVersion":1,"minCompletedSeconds":300,"speciesRotation":["oak","pine","maple","cherry","willow"],"stages":[{"id":"seed","sessions":0,"seconds":0},{"id":"sprout","sessions":2,"seconds":3000},{"id":"sapling","sessions":5,"seconds":7500},{"id":"young","sessions":10,"seconds":15000},{"id":"mature","sessions":15,"seconds":22500},{"id":"complete","sessions":20,"seconds":30000}]}"""
    }
}
