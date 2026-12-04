package com.littlebridge.nudgey.core.domain.activity

/**
 * Namespace for persisted activity-session anchors. It is deliberately distinct
 * from the focus-session anchor namespace so the two timers can never read or
 * overwrite each other's monotonic anchor.
 */
const val ACTIVITY_SESSION_ANCHOR_NAMESPACE = "mindful_activity_session"

/**
 * Snapshot of the monotonic anchor for a running mindful-activity session.
 *
 * Persisting both the remaining time and the elapsed-realtime reading lets a
 * process restart resume from the monotonic clock instead of trusting wall-clock
 * time, which the user (or the network) can move while the app is dead.
 *
 * `bootId` distinguishes a same-boot process restart (monotonic clock still
 * valid) from a reboot (elapsed realtime has reset).
 */
data class ActivitySessionAnchor(
    val sessionId: String,
    val remainingMillisAtSave: Long,
    val savedAtElapsedRealtimeMillis: Long,
    val savedAtEpochMillis: Long,
    val bootId: String?,
    val namespace: String = ACTIVITY_SESSION_ANCHOR_NAMESPACE,
)

/** Activity-specific anchor store; implementations may use their own storage. */
interface ActivitySessionAnchorStore {
    suspend fun load(): ActivitySessionAnchor?
    suspend fun save(anchor: ActivitySessionAnchor)
    suspend fun clear()
}
