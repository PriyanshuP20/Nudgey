package com.nudgey.forest

/** Small local-demo ledger format. Production may replace it with Room/SQLDelight. */
object ForestCodec {
    private const val HEADER="nudgey-forest-ledger\t1\trules-v1"
    fun encode(events: Collection<FocusEvent>): String = buildString {
        appendLine(HEADER)
        events.forEach { appendLine("${it.sessionId}\t${it.focusedSeconds}\t${if(it.completed) 1 else 0}\t${it.endedAtEpochMs}") }
    }
    fun decode(text: String): List<FocusEvent> {
        val lines=text.lineSequence().toList()
        require(lines.firstOrNull()==HEADER) { "Unsupported or corrupted ledger; do not reset" }
        val events=lines.drop(1).dropLastWhile { it.isEmpty() }.map { line ->
            val f=line.split('\t'); require(f.size==4 && f[2] in setOf("0","1")) { "Malformed event" }
            FocusEvent(f[0],f[1].toLong(),f[2]=="1",f[3].toLong())
        }
        require(events.map { it.sessionId }.toSet().size==events.size) { "Duplicate ledger event" }
        return events
    }
}
/** Minimal Obj-C/Swift-friendly read-only facade for the iOS stub. */
class ForestSummary(val treeCount: Int,val growingSpecies: String,val growthStage: String,val progressPercent: Int,
                    val sessions: Long,val seconds: Long)
class ForestBridge {
    fun emptySummary(): ForestSummary = summarize(ForestState())
    fun summaryFromLedger(ledger: String): ForestSummary = summarize(ForestEngine.replay(ForestCodec.decode(ledger)))
    fun trySummaryFromLedger(ledger: String): ForestSummary? = runCatching { summaryFromLedger(ledger) }.getOrNull()
    private fun summarize(state: ForestState)=ForestSummary(state.completed.size,state.active.species.title,state.active.stage.title,
        (state.active.progress*100).toInt(),state.totalSessions,state.totalSeconds)
}
