package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusEnergy
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreset
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.core.domain.focus.FocusStats

enum class FocusPhase { READY, RUNNING, PAUSED, COMPLETING, BREAK, COMPLETED, ERROR }

enum class FocusError { START_FAILED, PAUSE_FAILED, RESUME_FAILED, COMPLETE_FAILED, SYSTEM_FAILED }

data class FocusUiState(
    val phase: FocusPhase = FocusPhase.READY,
    val durationMinutes: Int = 25,
    val focusPreset: FocusPreset = FocusPreset.CLASSIC,
    val focusSound: FocusSound = FocusSound.FOREST,
    val focusSoundVolume: Int = FocusPreferences.DEFAULT_FOCUS_SOUND_VOLUME,
    val remainingMillis: Long = 25L * 60_000L,
    val progress: Float = 0f,
    val autoStartBreak: Boolean = true,
    val ambientAnimation: Boolean = true,
    val screenStayAwake: Boolean = true,
    val shortBreakMinutes: Int = 5,
    val longBreakIntervalSessions: Int = 2,
    val breakDurationMinutes: Int = 5,
    val breakRemainingMillis: Long = 0L,
    val breakProgress: Float = 0f,
    val breakPaused: Boolean = false,
    val breakIsLong: Boolean = false,
    val endSessionDialogVisible: Boolean = false,
    val error: FocusError? = null,
    val completedSession: CompletedFocusSession? = null,
    val stats: FocusStats = FocusStats(),
    val intention: String = "",
    val energy: FocusEnergy? = null,
    val reflectionMood: FocusReflectionMood? = null,
    val reflectionTag: String? = null,
) {
    val isPaused: Boolean get() = phase == FocusPhase.PAUSED
    val isCompleted: Boolean get() = phase == FocusPhase.COMPLETED
    val isBreak: Boolean get() = phase == FocusPhase.BREAK
    val hasActiveSession: Boolean
        get() = phase == FocusPhase.RUNNING || phase == FocusPhase.PAUSED || phase == FocusPhase.COMPLETING
}

internal fun formatFocusTime(remainingMillis: Long): String {
    val totalSeconds = ((remainingMillis.coerceAtLeast(0L) + 999L) / 1_000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
