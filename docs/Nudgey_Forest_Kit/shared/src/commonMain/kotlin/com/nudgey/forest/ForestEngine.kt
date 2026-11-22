package com.nudgey.forest

/** This engine does not know about clocks, Android, timers, or network. */
enum class Species(val assetId: String, val title: String) {
    OAK("oak", "Oak"), PINE("pine", "Pine"), MAPLE("maple", "Maple"),
    CHERRY("cherry", "Cherry blossom"), WILLOW("willow", "Willow")
}
enum class GrowthStage(val title: String) {
    SEED("Seed"), SPROUT("Sprout"), SAPLING("Sapling"), YOUNG("Young tree"),
    MATURE("Mature tree"), COMPLETE("Fully grown")
}
data class Threshold(val sessions: Long, val seconds: Long)
data class GrowthRules(val version: Int, val stages: List<Threshold>, val minCompletedSeconds: Long) {
    init {
        require(version > 0 && stages.size == GrowthStage.entries.size)
        require(stages.first() == Threshold(0, 0))
        require(minCompletedSeconds in 1..86_400)
        require(stages.zipWithNext().all { (a,b) -> b.sessions > a.sessions && b.seconds > a.seconds })
        require(stages.last().sessions <= 10_000 && stages.last().seconds <= 31_536_000)
    }
    val target: Threshold get() = stages.last()
    companion object {
        val V1 = GrowthRules(1, listOf(0L,2L,5L,10L,15L,20L).map { Threshold(it,it*1500L) },300)
    }
}
/** Send exactly one FINALIZED event per real focus session, including abandoned sessions. */
data class FocusEvent(val sessionId: String, val focusedSeconds: Long, val completed: Boolean, val endedAtEpochMs: Long) {
    init {
        require(sessionId.matches(Regex("[A-Za-z0-9_-]{1,128}"))) { "Invalid session ID" }
        require(focusedSeconds in 0..86_400) { "Invalid focused seconds" }
        require(endedAtEpochMs >= 0)
    }
}
data class CompletedTree(val index: Int, val species: Species, val plantedAtEpochMs: Long?, val completedAtEpochMs: Long,
    val sessions: Long, val seconds: Long, val rulesVersion: Int) {
    val id: String get() = "tree-$index"
}
data class ActiveTree(val index: Int, val species: Species, val sessions: Long, val seconds: Long,
    val plantedAtEpochMs: Long?, val rules: GrowthRules) {
    val id: String get() = "tree-$index"
    val progress: Float get() = minOf(1.0, sessions.toDouble()/rules.target.sessions, seconds.toDouble()/rules.target.seconds).toFloat()
    val stage: GrowthStage get() = GrowthStage.entries[rules.stages.indexOfLast { sessions >= it.sessions && seconds >= it.seconds }]
    val nextThreshold: Threshold? get() = rules.stages.getOrNull(stage.ordinal+1)
    val remainingSessions: Long get() = (rules.target.sessions-sessions).coerceAtLeast(0)
    val remainingSeconds: Long get() = (rules.target.seconds-seconds).coerceAtLeast(0)
}
data class ForestState(val rules: GrowthRules = GrowthRules.V1, val completed: List<CompletedTree> = emptyList(),
    val bankSessions: Long = 0, val bankSeconds: Long = 0, val totalSessions: Long = 0, val totalSeconds: Long = 0,
    val plantedAtEpochMs: Long? = null, val lastEffectiveTime: Long = 0,
    val processed: Map<String, FocusEvent> = emptyMap()) {
    val active: ActiveTree get() = ActiveTree(completed.size, Species.entries[completed.size % Species.entries.size],
        bankSessions,bankSeconds,plantedAtEpochMs,rules)
}
data class GrowthResult(val state: ForestState, val newTrees: List<CompletedTree>, val duplicate: Boolean)
class SessionConflictException(id: String): IllegalArgumentException("Conflicting finalized session: $id")
object ForestEngine {
    /** Credits are independent banks. A tree consumes exactly its two target amounts. */
    fun apply(state: ForestState, event: FocusEvent): GrowthResult {
        state.processed[event.sessionId]?.let {
            if (it != event) throw SessionConflictException(event.sessionId)
            return GrowthResult(state,emptyList(),true)
        }
        val sessionCredit = if(event.completed && event.focusedSeconds >= state.rules.minCompletedSeconds) 1L else 0L
        var sessions=state.bankSessions+sessionCredit
        var seconds=state.bankSeconds+event.focusedSeconds
        val time=maxOf(state.lastEffectiveTime,event.endedAtEpochMs)
        var planted=state.plantedAtEpochMs ?: time
        val added=mutableListOf<CompletedTree>()
        val target=state.rules.target
        while(sessions>=target.sessions && seconds>=target.seconds) {
            val index=state.completed.size+added.size
            added += CompletedTree(index,Species.entries[index%Species.entries.size],planted,time,target.sessions,target.seconds,state.rules.version)
            sessions-=target.sessions; seconds-=target.seconds; planted=time
        }
        val next=state.copy(completed=if(added.isEmpty()) state.completed else state.completed+added,
            bankSessions=sessions,bankSeconds=seconds,totalSessions=state.totalSessions+sessionCredit,
            totalSeconds=state.totalSeconds+event.focusedSeconds,plantedAtEpochMs=planted,lastEffectiveTime=time,
            processed=state.processed+(event.sessionId to event))
        return GrowthResult(next,added,false)
    }
    fun replay(events: List<FocusEvent>, rules: GrowthRules = GrowthRules.V1): ForestState =
        events.fold(ForestState(rules)) { state,event -> apply(state,event).state }
}
