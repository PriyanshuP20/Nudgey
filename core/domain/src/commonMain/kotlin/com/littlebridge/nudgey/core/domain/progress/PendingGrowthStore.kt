package com.littlebridge.nudgey.core.domain.progress

/**
 * Local-only handoff from a completed Focus session to the next Progress
 * visit. Focus marks the completed session pending; Progress consumes it
 * exactly once on entry, so the arrival plays only when Progress is visited
 * and never replays from the pending flag itself. Nothing is synced and no
 * navigation is implied: the user reaches Progress by their own tap.
 */
interface PendingGrowthStore {
    fun markPending(sessionId: String)
    fun consumePending(): String?
    fun hasPending(): Boolean
}

/**
 * Whether a consumed pending session should play its arrival on Progress:
 * exactly once per pending session, and only for a session that has not
 * already been celebrated there.
 */
fun shouldPlayArrival(
    pendingSessionId: String?,
    alreadyCelebratedSessionId: String?,
): Boolean = pendingSessionId != null && pendingSessionId != alreadyCelebratedSessionId
