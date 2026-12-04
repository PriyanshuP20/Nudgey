package com.littlebridge.nudgey.feature.focus.session

import com.littlebridge.nudgey.core.domain.backup.LiveSessionRegistry
import com.littlebridge.nudgey.core.domain.backup.LiveSessionStopper
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.Volatile
import kotlin.random.Random

data class FocusCompletion(
    val session: CompletedFocusSession,
    val stats: FocusStats,
)

/**
 * Owns the active focus session. Remaining time is derived from a monotonic
 * in-process anchor and persisted wall-clock timestamps, so recomposition,
 * backgrounding, and process recreation cannot drift the countdown.
 */
class FocusSessionManager(
    private val repository: FocusRepository,
    private val clock: FocusSessionClock,
    private val anchorStore: FocusSessionAnchorStore? = null,
) {
    private val mutex = Mutex()
    private val _active = MutableStateFlow<ActiveFocusSession?>(null)
    val active: StateFlow<ActiveFocusSession?> = _active.asStateFlow()

    @Volatile
    private var anchorElapsedMillis: Long = 0L

    @Volatile
    private var anchorRemainingMillis: Long = 0L

    init {
        LiveSessionRegistry.register(object : LiveSessionStopper {
            override val priority = 10
            override suspend fun stop() = this@FocusSessionManager.cancel()
        })
    }

    suspend fun restore(): ActiveFocusSession? = mutex.withLock {
        val session = repository.getActiveSession()
        _active.value = session
        if (session != null) {
            val remaining = when (session.status) {
                FocusSessionStatus.PAUSED -> session.remainingWhenPausedMillis
                FocusSessionStatus.RUNNING -> recoverRunningRemaining(session)
            }
            anchor(remaining)
        }
        session
    }

    suspend fun start(durationMinutes: Int): ActiveFocusSession = mutex.withLock {
        _active.value?.let { return it }
        val duration = durationMinutes
            .coerceIn(FocusPreferences.MIN_DURATION_MINUTES, FocusPreferences.MAX_DURATION_MINUTES)
            .toLong() * 60_000L
        val nowEpoch = clock.epochMillis()
        val session = ActiveFocusSession(
            id = newSessionId(nowEpoch),
            status = FocusSessionStatus.RUNNING,
            durationMillis = duration,
            startedAtEpochMillis = nowEpoch,
            endsAtEpochMillis = nowEpoch + duration,
            remainingWhenPausedMillis = duration,
        )
        repository.saveActiveSession(session)
        anchor(duration)
        persistAnchor(session, duration)
        _active.value = session
        session
    }

    suspend fun pause(): Boolean = mutex.withLock {
        val session = _active.value ?: return false
        if (session.status == FocusSessionStatus.PAUSED) return true
        val remaining = remainingLocked(session)
        if (remaining <= 0L) return false
        val paused = session.copy(
            status = FocusSessionStatus.PAUSED,
            endsAtEpochMillis = clock.epochMillis() + remaining,
            remainingWhenPausedMillis = remaining,
        )
        repository.saveActiveSession(paused)
        anchor(remaining)
        anchorStore?.clear()
        _active.value = paused
        true
    }

    suspend fun resume(): Boolean = mutex.withLock {
        val session = _active.value ?: return false
        if (session.status == FocusSessionStatus.RUNNING) return true
        val remaining = session.remainingWhenPausedMillis.coerceAtLeast(0L)
        if (remaining <= 0L) return false
        val resumed = session.copy(
            status = FocusSessionStatus.RUNNING,
            endsAtEpochMillis = clock.epochMillis() + remaining,
            remainingWhenPausedMillis = remaining,
        )
        repository.saveActiveSession(resumed)
        anchor(remaining)
        persistAnchor(resumed, remaining)
        _active.value = resumed
        true
    }

    suspend fun cancel() = mutex.withLock {
        _active.value = null
        anchor(0L)
        anchorStore?.clear()
        repository.clearActiveSession()
    }

    /**
     * Completes the session exactly once when it is due. The insert is keyed by
     * the session id, so a concurrent completion from the foreground service is
     * idempotent.
     */
    suspend fun sync(): FocusCompletion? = mutex.withLock {
        val session = _active.value ?: return null
        if (session.status != FocusSessionStatus.RUNNING) return null
        if (remainingLocked(session) > 0L) return null

        val completed = CompletedFocusSession(
            id = session.id,
            durationMillis = session.durationMillis,
            startedAtEpochMillis = session.startedAtEpochMillis,
            completedAtEpochMillis = clock.epochMillis(),
            completedEpochDay = clock.localEpochDay(),
        )
        val stats = repository.completeSession(completed)
        _active.value = null
        anchor(0L)
        anchorStore?.clear()
        FocusCompletion(completed, stats)
    }

    fun remainingMillis(): Long {
        val session = _active.value ?: return 0L
        return when (session.status) {
            FocusSessionStatus.PAUSED -> session.remainingWhenPausedMillis.coerceAtLeast(0L)
            FocusSessionStatus.RUNNING -> {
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

    private fun remainingLocked(session: ActiveFocusSession): Long =
        when (session.status) {
            FocusSessionStatus.PAUSED -> session.remainingWhenPausedMillis.coerceAtLeast(0L)
            FocusSessionStatus.RUNNING -> {
                val elapsed = clock.elapsedRealtimeMillis() - anchorElapsedMillis
                (anchorRemainingMillis - elapsed).coerceIn(0L, session.durationMillis)
            }
        }

    private fun anchor(remainingMillis: Long) {
        anchorElapsedMillis = clock.elapsedRealtimeMillis()
        anchorRemainingMillis = remainingMillis.coerceAtLeast(0L)
    }

    /**
     * Recovery order: if the saved monotonic anchor belongs to the same boot,
     * it is authoritative; otherwise fall back to wall-clock timestamps clamped
     * to the session duration. A backward clock jump therefore cannot extend a
     * session beyond its duration, and a forward jump cannot complete it early
     * while the monotonic anchor is still valid.
     */
    private suspend fun recoverRunningRemaining(session: ActiveFocusSession): Long {
        val wallRemaining = (session.endsAtEpochMillis - clock.epochMillis())
            .coerceIn(0L, session.durationMillis)
        val savedAnchor = anchorStore?.load() ?: return wallRemaining
        if (savedAnchor.sessionId != session.id) return wallRemaining
        val bootId = clock.bootId()
        if (bootId == null || savedAnchor.bootId != bootId) return wallRemaining
        val elapsed = (clock.elapsedRealtimeMillis() - savedAnchor.savedAtElapsedRealtimeMillis)
            .coerceAtLeast(0L)
        return (savedAnchor.remainingMillisAtSave - elapsed)
            .coerceIn(0L, session.durationMillis)
    }

    private suspend fun persistAnchor(session: ActiveFocusSession, remainingMillis: Long) {
        val store = anchorStore ?: return
        store.save(
            FocusSessionAnchor(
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
