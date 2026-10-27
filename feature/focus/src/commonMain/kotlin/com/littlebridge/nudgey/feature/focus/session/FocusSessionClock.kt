package com.littlebridge.nudgey.feature.focus.session

/**
 * Time sources used by the focus session. Android binds a monotonic
 * elapsed-realtime clock; tests provide deterministic fakes.
 */
interface FocusSessionClock {
    fun elapsedRealtimeMillis(): Long
    fun epochMillis(): Long
    fun localEpochDay(): Long
}
