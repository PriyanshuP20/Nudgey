package com.littlebridge.nudgey.feature.focus.session

import com.littlebridge.nudgey.core.domain.focus.ActiveBreakSession
import com.littlebridge.nudgey.core.domain.focus.BreakRepository
import com.littlebridge.nudgey.core.domain.focus.BreakType
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

/**
 * Owns a persisted short/long break. It deliberately does not touch the focus
 * completion record; the focus view model acknowledges that record only when
 * the user leaves the completed/break flow.
 */
class BreakSessionManager(
    private val repository: BreakRepository,
    private val clock: FocusSessionClock,
) {
    private val mutex = Mutex()
    private val _active = MutableStateFlow<ActiveBreakSession?>(null)
    val active: StateFlow<ActiveBreakSession?> = _active.asStateFlow()

    private var anchorElapsedMillis: Long = 0L
    private var anchorRemainingMillis: Long = 0L

    suspend fun restore(): ActiveBreakSession? = mutex.withLock {
        val session = repository.getActiveBreak()
        _active.value = session
        if (session != null) {
            val remaining = when (session.status) {
                FocusSessionStatus.PAUSED -> session.remainingWhenPausedMillis
                FocusSessionStatus.RUNNING ->
                    (session.endsAtEpochMillis - clock.epochMillis()).coerceIn(0L, session.durationMillis)
            }
            anchor(remaining)
        }
        session
    }

    suspend fun start(type: BreakType, durationMinutes: Int): ActiveBreakSession = mutex.withLock {
        _active.value?.let { return it }
        val duration = durationMinutes.coerceAtLeast(1).toLong() * 60_000L
        val now = clock.epochMillis()
        val session = ActiveBreakSession(
            id = newId(now),
            type = type,
            status = FocusSessionStatus.RUNNING,
            durationMillis = duration,
            startedAtEpochMillis = now,
            endsAtEpochMillis = now + duration,
            remainingWhenPausedMillis = duration,
        )
        repository.saveActiveBreak(session)
        anchor(duration)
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
        repository.saveActiveBreak(paused)
        anchor(remaining)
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
        repository.saveActiveBreak(resumed)
        anchor(remaining)
        _active.value = resumed
        true
    }

    suspend fun clear(): Unit = mutex.withLock {
        _active.value = null
        anchor(0L)
        repository.clearActiveBreak()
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
        return (1f - remainingMillis().toFloat() / session.durationMillis.toFloat()).coerceIn(0f, 1f)
    }

    private fun remainingLocked(session: ActiveBreakSession): Long =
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

    private fun newId(nowEpoch: Long): String =
        "$nowEpoch-${Random.nextLong().toULong().toString(16)}"
}
