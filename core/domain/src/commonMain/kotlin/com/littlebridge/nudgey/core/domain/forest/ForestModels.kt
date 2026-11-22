package com.littlebridge.nudgey.core.domain.forest

import kotlinx.coroutines.flow.Flow

/** The five trees in the deterministic V1 rotation. */
enum class ForestSpecies(val id: String) {
    OAK("oak"),
    PINE("pine"),
    MAPLE("maple"),
    CHERRY("cherry"),
    WILLOW("willow"),
}

/** Six authored silhouettes per species. Completed trees always use [COMPLETE]. */
enum class ForestStage {
    SEED,
    SPROUT,
    SAPLING,
    YOUNG,
    MATURE,
    COMPLETE,
}

data class GrowthThreshold(
    val sessions: Long,
    val seconds: Long,
)

/**
 * Versioned, pure growth rules. V1 requires both banks at every stage:
 * a session-only or time-only history cannot finish a tree.
 */
data class GrowthRules(
    val version: Int,
    val stages: List<GrowthThreshold>,
    val minCompletedSeconds: Long,
) {
    init {
        require(version > 0)
        require(stages.size == ForestStage.entries.size)
        require(stages.first() == GrowthThreshold(0, 0))
        require(minCompletedSeconds in 1..MAX_EVENT_SECONDS)
        require(stages.zipWithNext().all { (a, b) ->
            b.sessions > a.sessions && b.seconds > a.seconds
        })
        require(stages.last().sessions in 1..MAX_TREE_SESSIONS)
        require(stages.last().seconds in 1..MAX_TREE_SECONDS)
    }

    val target: GrowthThreshold get() = stages.last()

    fun stageFor(sessions: Long, seconds: Long): ForestStage {
        val index = stages.indexOfLast { sessions >= it.sessions && seconds >= it.seconds }
        return ForestStage.entries[index.coerceAtLeast(0)]
    }

    fun progress(sessions: Long, seconds: Long): Float {
        val sessionProgress = sessions.toDouble() / target.sessions.toDouble()
        val timeProgress = seconds.toDouble() / target.seconds.toDouble()
        return minOf(1.0, sessionProgress, timeProgress).toFloat()
    }

    companion object {
        const val MAX_EVENT_SECONDS = 86_400L
        const val MAX_TREE_SESSIONS = 10_000L
        const val MAX_TREE_SECONDS = 31_536_000L

        val V1 = GrowthRules(
            version = 1,
            stages = listOf(
                GrowthThreshold(0, 0),
                GrowthThreshold(2, 3_000),
                GrowthThreshold(5, 7_500),
                GrowthThreshold(10, 15_000),
                GrowthThreshold(15, 22_500),
                GrowthThreshold(20, 30_000),
            ),
            minCompletedSeconds = 300,
        )
    }
}

/** One finalized focus session. V1 only feeds completed sessions. */
data class ForestEvent(
    val sessionId: String,
    val focusedSeconds: Long,
    val completed: Boolean,
    val endedAtEpochMs: Long,
) {
    init {
        require(sessionId.matches(Regex("[A-Za-z0-9_-]{1,128}"))) { "Invalid session id" }
        require(focusedSeconds in 0..GrowthRules.MAX_EVENT_SECONDS) { "Invalid focused seconds" }
        require(endedAtEpochMs >= 0) { "Invalid end timestamp" }
    }
}

data class CompletedForestTree(
    val index: Int,
    val species: ForestSpecies,
    val plantedAtEpochMs: Long,
    val completedAtEpochMs: Long,
    val allocatedSessions: Long,
    val allocatedSeconds: Long,
    val rulesVersion: Int,
) {
    init {
        require(index >= 0)
        require(allocatedSessions > 0 && allocatedSeconds > 0)
        require(rulesVersion > 0)
    }

    val id: String get() = "tree-$index"
}

data class ActiveForestTree(
    val index: Int,
    val species: ForestSpecies,
    val sessions: Long,
    val seconds: Long,
    val plantedAtEpochMs: Long?,
    val rules: GrowthRules,
) {
    init {
        require(index >= 0)
        require(sessions >= 0 && seconds >= 0)
    }

    val id: String get() = "tree-$index"
    val progress: Float get() = rules.progress(sessions, seconds)
    val stage: ForestStage get() = rules.stageFor(sessions, seconds)
    val nextStage: ForestStage? get() = ForestStage.entries.getOrNull(stage.ordinal + 1)
    val nextThreshold: GrowthThreshold? get() = rules.stages.getOrNull(stage.ordinal + 1)
    val remainingSessions: Long get() = (rules.target.sessions - sessions).coerceAtLeast(0)
    val remainingSeconds: Long get() = (rules.target.seconds - seconds).coerceAtLeast(0)
    val nextStageRemainingSessions: Long
        get() = nextThreshold?.let { (it.sessions - sessions).coerceAtLeast(0) } ?: 0
    val nextStageRemainingSeconds: Long
        get() = nextThreshold?.let { (it.seconds - seconds).coerceAtLeast(0) } ?: 0
}

data class ForestState(
    val rules: GrowthRules = GrowthRules.V1,
    val completed: List<CompletedForestTree> = emptyList(),
    val bankSessions: Long = 0,
    val bankSeconds: Long = 0,
    val totalSessions: Long = 0,
    val totalSeconds: Long = 0,
    val plantedAtEpochMs: Long? = null,
    val lastEffectiveTime: Long = 0,
    /** Pure-replay idempotency; production also enforces the DB unique key. */
    val processed: Map<String, ForestEvent> = emptyMap(),
) {
    val active: ActiveForestTree
        get() = ActiveForestTree(
            index = completed.size,
            species = ForestSpecies.entries[completed.size % ForestSpecies.entries.size],
            sessions = bankSessions,
            seconds = bankSeconds,
            plantedAtEpochMs = plantedAtEpochMs,
            rules = rules,
        )

    val treeCount: Int get() = completed.size

    fun summary(): ForestSummary {
        val tree = active
        return ForestSummary(
            treeCount = completed.size,
            species = tree.species,
            stage = tree.stage,
            sessions = tree.sessions,
            targetSessions = rules.target.sessions,
            seconds = tree.seconds,
            targetSeconds = rules.target.seconds,
            progress = tree.progress,
            nextStage = tree.nextStage,
            nextStageRemainingSessions = tree.nextStageRemainingSessions,
            nextStageRemainingSeconds = tree.nextStageRemainingSeconds,
            remainingSessions = tree.remainingSessions,
            remainingSeconds = tree.remainingSeconds,
            totalSessions = totalSessions,
            totalSeconds = totalSeconds,
        )
    }
}

/** Small, UI-friendly projection of the active tree and totals. */
data class ForestSummary(
    val treeCount: Int,
    val species: ForestSpecies,
    val stage: ForestStage,
    val sessions: Long,
    val targetSessions: Long,
    val seconds: Long,
    val targetSeconds: Long,
    val progress: Float,
    val nextStage: ForestStage?,
    val nextStageRemainingSessions: Long,
    val nextStageRemainingSeconds: Long,
    val remainingSessions: Long,
    val remainingSeconds: Long,
    val totalSessions: Long,
    val totalSeconds: Long,
)

data class ForestGrowthResult(
    val state: ForestState,
    val newTrees: List<CompletedForestTree> = emptyList(),
    val stageChanged: Boolean = false,
    val duplicate: Boolean = false,
    val isBackfill: Boolean = false,
) {
    companion object {
        fun empty(state: ForestState, isBackfill: Boolean = false): ForestGrowthResult =
            ForestGrowthResult(state = state, duplicate = true, isBackfill = isBackfill)
    }
}

class ForestSessionConflictException(sessionId: String) :
    IllegalArgumentException("Conflicting finalized session: $sessionId")

interface ForestRepository {
    fun observeState(): Flow<ForestState>
    suspend fun state(): ForestState
    suspend fun summary(): ForestSummary
    suspend fun backfillIfNeeded(): ForestGrowthResult
    suspend fun syncFromHistory(): ForestGrowthResult
    suspend fun applyCompletedSession(sessionId: String): ForestGrowthResult
}
