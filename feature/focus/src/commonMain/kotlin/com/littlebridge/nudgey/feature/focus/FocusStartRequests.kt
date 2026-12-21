package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Bridges notification/home actions into the focus screen. */
class FocusStartRequests {
    private val _requests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val requests: SharedFlow<Unit> = _requests.asSharedFlow()

    private var pendingDurationMinutes: Int? = null
    private var pendingStart = false

    fun requestStart(durationMinutes: Int? = null) {
        pendingDurationMinutes = durationMinutes?.coerceIn(
            FocusPreferences.MIN_DURATION_MINUTES,
            FocusPreferences.MAX_DURATION_MINUTES,
        )
        pendingStart = true
        _requests.tryEmit(Unit)
    }

    /** True while a start request has not been consumed by the focus screen. */
    fun hasPendingStart(): Boolean = pendingStart

    /** Consumed once when a start request is applied. */
    fun consumePendingStart(): Boolean {
        val pending = pendingStart
        pendingStart = false
        return pending
    }

    /** Consumed once, before the timer starts. */
    fun consumePendingDuration(): Int? {
        val minutes = pendingDurationMinutes
        pendingDurationMinutes = null
        return minutes
    }
}
