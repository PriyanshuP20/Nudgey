package com.littlebridge.nudgey.feature.activities.session

import com.littlebridge.nudgey.core.domain.activity.ACTIVITY_SESSION_ANCHOR_NAMESPACE
import com.littlebridge.nudgey.core.domain.activity.ActiveActivitySession
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionAnchor
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionAnchorStore
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionStatus
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.domain.backup.LiveSessionRegistry
import com.littlebridge.nudgey.core.domain.backup.LiveSessionStopper
import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

/**
 * Owns the active mindful-activity session. Remaining time is derived from a
 * monotonic anchor (persisted for running sessions when an [anchorStore] is
 * available) with wall-clock timestamps as a reboot fallback, so returning from
 * background or restarting the process cannot reset, jump, or double-count it.
 */
class ActivitySessionManager(
    private val store: ActivityStore,
    private val clock: ActivityClock,
    private val anchorStore: ActivitySessionAnchorStore? = null,
) {
    private val mutex = Mutex()
    private val _active = MutableStateFlow<ActiveActivitySession?>(null)
    val active: StateFlow<ActiveActivitySession?> = _active.asStateFlow()

    @Volatile
    private var anchorElapsedMillis: Long = 0L

    @Volatile
    private var anchorRemainingMillis: Long = 0L

    init {
        LiveSessionRegistry.register(object : LiveSessionStopper {
            override val priority = 10
            override suspend fun stop() = this@ActivitySessionManager.cancel()
        })
    }

    suspend fun restore(): ActiveActivitySession? = mutex.withLock {
        val session = store.getActiveSession()
        _active.value = session
        if (session != null) {
            val remaining = when (session.status) {
                ActivitySessionStatus.PAUSED -> session.remainingWhenPausedMillis
                ActivitySessionStatus.RUNNING -> recoverRunningRemaining(session)
            }
            anchor(remaining)
        }
        session
    }

    suspend fun start(activityId: String, durationMinutes: Int): ActiveActivitySession = mutex.withLock {
        _active.value?.let { return it }
        val duration = durationMinutes.coerceAtLeast(1).toLong() * 60_000L
        val now = clock.epochMillis()
        val session = ActiveActivitySession(
            id = newSessionId(now),
            activityId = activityId,
            status = ActivitySessionStatus.RUNNING,
            durationMillis = duration,
            startedAtEpochMillis = now,
            endsAtEpochMillis = now + duration,
            remainingWhenPausedMillis = duration,
        )
        store.saveActiveSession(session)
        anchor(duration)
        persistAnchor(session, duration)
        _active.value = session
        session
    }

    suspend fun pause(): Boolean = mutex.withLock {
        val session = _active.value ?: return false
        if (session.status == ActivitySessionStatus.PAUSED) return true
        val remaining = remainingLocked(session)
        if (remaining <= 0L) return false
        val paused = session.copy(
            status = ActivitySessionStatus.PAUSED,
            endsAtEpochMillis = clock.epochMillis() + remaining,
            remainingWhenPausedMillis = remaining,
        )
        store.saveActiveSession(paused)
        anchor(remaining)
        anchorStore?.clear()
        _active.value = paused
        true
    }

    suspend fun resume(): Boolean = mutex.withLock {
        val session = _active.value ?: return false
        if (session.status == ActivitySessionStatus.RUNNING) return true
        val remaining = session.remainingWhenPausedMillis.coerceAtLeast(0L)
        if (remaining <= 0L) return false
        val resumed = session.copy(
            status = ActivitySessionStatus.RUNNING,
            endsAtEpochMillis = clock.epochMillis() + remaining,
            remainingWhenPausedMillis = remaining,
        )
        store.saveActiveSession(resumed)
        anchor(remaining)
        persistAnchor(resumed, remaining)
        _active.value = resumed
        true
    }

    suspend fun cancel(): Unit = mutex.withLock {
        _active.value = null
        anchor(0L)
        anchorStore?.clear()
        store.clearActiveSession()
    }

    /** Completes at most once; the completed row is keyed by session id. */
    suspend fun sync(): CompletedActivitySession? = mutex.withLock {
        val session = _active.value ?: return null
        if (session.status != ActivitySessionStatus.RUNNING) return null
        if (remainingLocked(session) > 0L) return null
        val completed = CompletedActivitySession(
            id = session.id,
            activityId = session.activityId,
            durationMillis = session.durationMillis,
            startedAtEpochMillis = session.startedAtEpochMillis,
            completedAtEpochMillis = clock.epochMillis(),
            completedEpochDay = clock.localEpochDay(),
        )
        store.completeSession(completed)
        _active.value = null
        anchor(0L)
        anchorStore?.clear()
        completed
    }

    fun remainingMillis(): Long {
        val session = _active.value ?: return 0L
        return when (session.status) {
            ActivitySessionStatus.PAUSED -> session.remainingWhenPausedMillis.coerceAtLeast(0L)
            ActivitySessionStatus.RUNNING -> {
                val elapsed = clock.elapsedRealtimeMillis() - anchorElapsedMillis
                (anchorRemainingMillis - elapsed).coerceIn(0L, session.durationMillis)
            }
        }
    }

    fun progress(): Float {
        val session = _active.value ?: return 0f
        if (session.durationMillis <= 0L) return 0f
        val remaining = remainingMillis().coerceIn(0L, session.durationMillis)
        return (1f - remaining.toFloat() / session.durationMillis.toFloat()).coerceIn(0f, 1f)
    }

    private fun remainingLocked(session: ActiveActivitySession): Long =
        when (session.status) {
            ActivitySessionStatus.PAUSED -> session.remainingWhenPausedMillis.coerceAtLeast(0L)
            ActivitySessionStatus.RUNNING -> {
                val elapsed = clock.elapsedRealtimeMillis() - anchorElapsedMillis
                (anchorRemainingMillis - elapsed).coerceIn(0L, session.durationMillis)
            }
        }

    private fun anchor(remainingMillis: Long) {
        anchorElapsedMillis = clock.elapsedRealtimeMillis()
        anchorRemainingMillis = remainingMillis.coerceAtLeast(0L)
    }

    /**
     * Recovery order: a same-boot anchor in our own namespace is authoritative;
     * otherwise fall back to wall-clock timestamps clamped to the session
     * duration. A backward clock jump cannot extend a session beyond its
     * duration, and a forward jump cannot complete it early while the monotonic
     * anchor is still valid.
     */
    private suspend fun recoverRunningRemaining(session: ActiveActivitySession): Long {
        val wallRemaining = (session.endsAtEpochMillis - clock.epochMillis())
            .coerceIn(0L, session.durationMillis)
        val saved = anchorStore?.load() ?: return wallRemaining
        if (saved.namespace != ACTIVITY_SESSION_ANCHOR_NAMESPACE) return wallRemaining
        if (saved.sessionId != session.id) return wallRemaining
        val bootId = clock.bootId()
        if (bootId == null || saved.bootId != bootId) return wallRemaining
        val elapsed = (clock.elapsedRealtimeMillis() - saved.savedAtElapsedRealtimeMillis)
            .coerceAtLeast(0L)
        return (saved.remainingMillisAtSave - elapsed)
            .coerceIn(0L, session.durationMillis)
    }

    private suspend fun persistAnchor(session: ActiveActivitySession, remainingMillis: Long) {
        val target = anchorStore ?: return
        target.save(
            ActivitySessionAnchor(
                sessionId = session.id,
                remainingMillisAtSave = remainingMillis.coerceAtLeast(0L),
                savedAtElapsedRealtimeMillis = clock.elapsedRealtimeMillis(),
                savedAtEpochMillis = clock.epochMillis(),
                bootId = clock.bootId(),
            ),
        )
    }

    private fun newSessionId(nowEpoch: Long): String =
        "$nowEpoch-${Random.nextLong().toULong().toString(16)}"
}
