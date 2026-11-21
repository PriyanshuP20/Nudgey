package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Bridges notification actions into an already-created focus screen. */
class FocusStartRequests {
    private val _requests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val requests: SharedFlow<Unit> = _requests.asSharedFlow()

    private var pendingDurationMinutes: Int? = null

    fun requestStart(durationMinutes: Int? = null) {
        pendingDurationMinutes = durationMinutes?.coerceIn(
            FocusPreferences.MIN_DURATION_MINUTES,
            FocusPreferences.MAX_DURATION_MINUTES,
        )
        _requests.tryEmit(Unit)
    }

    /** Consumed by the focus screen once, before the timer starts. */
    fun consumePendingDuration(): Int? {
        val minutes = pendingDurationMinutes
        pendingDurationMinutes = null
        return minutes
    }
}
