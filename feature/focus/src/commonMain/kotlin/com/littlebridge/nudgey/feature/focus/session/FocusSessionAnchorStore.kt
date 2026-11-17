package com.littlebridge.nudgey.feature.focus.session

/**
 * Snapshot of the monotonic anchor for a running session. Persisting both the
 * remaining time and the elapsed-realtime reading lets a process restart resume
 * from the monotonic clock instead of trusting wall-clock time, which the user
 * (or the network) can move while the app is dead.
 *
 * `bootId` distinguishes a same-boot process restart (monotonic clock still
 * valid) from a reboot (elapsed realtime has reset).
 */
data class FocusSessionAnchor(
    val sessionId: String,
    val remainingMillisAtSave: Long,
    val savedAtElapsedRealtimeMillis: Long,
    val savedAtEpochMillis: Long,
    val bootId: String?,
)

interface FocusSessionAnchorStore {
    suspend fun load(): FocusSessionAnchor?
    suspend fun save(anchor: FocusSessionAnchor)
    suspend fun clear()
}
