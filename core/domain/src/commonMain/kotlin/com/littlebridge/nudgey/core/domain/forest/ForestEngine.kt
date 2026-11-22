package com.littlebridge.nudgey.core.domain.forest

/**
 * Pure forest reducer. It knows nothing about Android, clocks, timers or the
 * database. Callers must feed finalized sessions in deterministic order and
 * persist the returned state atomically.
 */
object ForestEngine {

    fun apply(state: ForestState, event: ForestEvent): ForestGrowthResult {
        state.processed[event.sessionId]?.let { previous ->
            if (previous == event) {
                return ForestGrowthResult(state = state, duplicate = true)
            }
            throw ForestSessionConflictException(event.sessionId)
        }

        val stageBefore = state.active.stage
        val sessionCredit = if (
            event.completed && event.focusedSeconds >= state.rules.minCompletedSeconds
        ) {
            1L
        } else {
            0L
        }

        var sessions = state.bankSessions + sessionCredit
        var seconds = state.bankSeconds + event.focusedSeconds
        val effectiveTime = maxOf(state.lastEffectiveTime, event.endedAtEpochMs)
        var planted = state.plantedAtEpochMs ?: effectiveTime
        val added = mutableListOf<CompletedForestTree>()
        val target = state.rules.target

        while (sessions >= target.sessions && seconds >= target.seconds) {
            val index = state.completed.size + added.size
            added += CompletedForestTree(
                index = index,
                species = ForestSpecies.entries[index % ForestSpecies.entries.size],
                plantedAtEpochMs = planted,
                completedAtEpochMs = effectiveTime,
                allocatedSessions = target.sessions,
                allocatedSeconds = target.seconds,
                rulesVersion = state.rules.version,
            )
            sessions -= target.sessions
            seconds -= target.seconds
            planted = effectiveTime
        }

        val next = state.copy(
            completed = if (added.isEmpty()) state.completed else state.completed + added,
            bankSessions = sessions,
            bankSeconds = seconds,
            totalSessions = state.totalSessions + sessionCredit,
            totalSeconds = state.totalSeconds + event.focusedSeconds,
            plantedAtEpochMs = planted,
            lastEffectiveTime = effectiveTime,
            processed = state.processed + (event.sessionId to event),
        )
        val stageChanged = added.isEmpty() && next.active.stage != stageBefore
        return ForestGrowthResult(
            state = next,
            newTrees = added,
            stageChanged = stageChanged,
        )
    }

    /** Replays canonical events in caller-provided order. */
    fun replay(events: List<ForestEvent>, rules: GrowthRules = GrowthRules.V1): ForestState =
        events.fold(ForestState(rules = rules)) { state, event -> apply(state, event).state }
}
