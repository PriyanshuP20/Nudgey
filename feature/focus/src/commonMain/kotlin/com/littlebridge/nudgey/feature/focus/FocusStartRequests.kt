package com.littlebridge.nudgey.feature.focus

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Bridges notification actions into an already-created focus screen. */
class FocusStartRequests {
    private val _requests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val requests: SharedFlow<Unit> = _requests.asSharedFlow()

    fun requestStart() {
        _requests.tryEmit(Unit)
    }
}
