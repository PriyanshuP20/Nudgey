package com.littlebridge.nudgey.core.domain.progress

/**
 * Local-only record of the last Progress visit that cleared the leaf badge,
 * keyed by the earn it cleared: the total completed-session count and the
 * Monday week-start (epoch day) at visit time. Persisting it lets the leaf
 * stay cleared for that same earn across app restarts (including swipe-kill
 * and force-stop, where saved-instance state is gone), while a new earn —
 * a higher session count or a new week — no longer matches and sprouts again.
 * Nothing is synced.
 */
data class LeafVisitMarker(
    val completedSessions: Int,
    val weekStartEpochDay: Long,
)

/** Persists the [LeafVisitMarker] for the Progress leaf badge. */
interface LeafBadgeVisitStore {
    fun markVisited(completedSessions: Int, weekStartEpochDay: Long)

    /** The last persisted visit marker, or null if Progress was never visited. */
    fun visitedMarker(): LeafVisitMarker?
}
