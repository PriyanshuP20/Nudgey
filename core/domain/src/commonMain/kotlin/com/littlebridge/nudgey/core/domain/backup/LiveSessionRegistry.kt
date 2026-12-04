package com.littlebridge.nudgey.core.domain.backup

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * A component that can still write local wellbeing data while it is alive.
 * [stop] must be idempotent and must not return until the component's in-flight
 * writes have settled.
 */
interface LiveSessionStopper {
    /** Lower values stop first, so foreground services stop before session state. */
    val priority: Int

    suspend fun stop()
}

/**
 * Lifecycle registry drained by [UserDataManager.deleteAll].
 *
 * A live focus/activity session or a foreground service can otherwise insert a
 * completed session or usage sample after the database has been wiped. Every
 * component that owns such a write registers a stopper here while it is alive;
 * the delete path stops and joins all of them before touching the database.
 */
@OptIn(ExperimentalAtomicApi::class)
object LiveSessionRegistry {
    private val stoppers = AtomicReference<List<LiveSessionStopper>>(emptyList())
    private val drainMutex = Mutex()

    fun register(stopper: LiveSessionStopper) {
        while (true) {
            val current = stoppers.load()
            if (stopper in current) return
            if (stoppers.compareAndSet(current, current + stopper)) return
        }
    }

    fun unregister(stopper: LiveSessionStopper) {
        while (true) {
            val current = stoppers.load()
            if (stopper !in current) return
            if (stoppers.compareAndSet(current, current - stopper)) return
        }
    }

    suspend fun stopAll() = drainMutex.withLock {
        stoppers.load().sortedBy { it.priority }.forEach { stopper ->
            // A failing stopper must not block a privacy-critical delete.
            runCatching { stopper.stop() }
        }
    }
}
