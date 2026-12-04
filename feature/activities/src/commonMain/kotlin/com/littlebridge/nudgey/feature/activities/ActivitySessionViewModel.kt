package com.littlebridge.nudgey.feature.activities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionStatus
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.feature.activities.session.ActivitySessionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.activity_completed_title
import com.littlebridge.nudgey.localization.notifications_activity_body
import com.littlebridge.nudgey.localization.notifications_activity_title
import org.jetbrains.compose.resources.getString

enum class ActivitySessionError {
    MISSING_ACTIVITY,
    ACTIVE_SESSION_IN_PROGRESS,
    START_FAILED,
    PAUSE_FAILED,
    RESUME_FAILED,
    COMPLETE_FAILED,
    END_FAILED,
}

data class ActivitySessionUiState(
    val loaded: Boolean = false,
    val activity: Activity? = null,
    val remainingMillis: Long = 0L,
    val progress: Float = 0f,
    val paused: Boolean = false,
    val showEndDialog: Boolean = false,
    val completedSessionId: String? = null,
    val error: ActivitySessionError? = null,
)

sealed interface ActivitySessionEvent {
    data class Completed(val sessionId: String) : ActivitySessionEvent
    data object Ended : ActivitySessionEvent
}

class ActivitySessionViewModel(
    private val manager: ActivitySessionManager,
    private val startOptions: ActivityStartOptions,
    private val notificationHistory: NotificationHistoryRepository,
    private val contentRepository: ActivityContentRepository,
    private val localeController: LocaleController,
) : ViewModel() {

    private val _state = MutableStateFlow(ActivitySessionUiState())
    val state: StateFlow<ActivitySessionUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<ActivitySessionEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ActivitySessionEvent> = _events.asSharedFlow()

    private var started = false
    private var tickerJob: Job? = null

    private fun findActivity(id: String?): Activity? = ActivityContentAssembler.find(
        contentRepository.snapshot.value,
        id,
        localeController.current.value.tag,
    )

    fun start(activityId: String) {
        if (started) return
        started = true
        viewModelScope.launch {
            val activity = findActivity(activityId)
            if (activity == null) {
                _state.update { it.copy(loaded = true, error = ActivitySessionError.MISSING_ACTIVITY) }
                return@launch
            }
            runCatching {
                val restored = manager.restore()
                val active = when {
                    restored == null -> manager.start(
                        activityId,
                        startOptions.consume() ?: activity.durationMinutes,
                    )

                    restored.activityId == activityId -> restored

                    else -> {
                        // Ending the in-flight session would throw away the user's
                        // progress, so keep it and show that session explicitly. The
                        // mismatch is surfaced with the existing error copy rather
                        // than silently timing activity B as activity A.
                        _state.update {
                            it.copy(error = ActivitySessionError.ACTIVE_SESSION_IN_PROGRESS)
                        }
                        restored
                    }
                }
                val sessionActivity = findActivity(active.activityId)
                if (sessionActivity == null) {
                    _state.update { it.copy(error = ActivitySessionError.MISSING_ACTIVITY) }
                }
                applyActive(active.status == ActivitySessionStatus.PAUSED, sessionActivity)
                if (manager.remainingMillis() <= 0L && active.status == ActivitySessionStatus.RUNNING) {
                    completeIfDue()
                } else {
                    startTicker()
                }
            }.onFailure {
                _state.update { it.copy(loaded = true, error = ActivitySessionError.START_FAILED) }
            }
        }
    }

    fun pauseOrResume() {
        val active = manager.active.value ?: return
        viewModelScope.launch {
            runCatching {
                if (active.status == ActivitySessionStatus.RUNNING) {
                    manager.pause()
                } else {
                    manager.resume()
                }
                applyActive(manager.active.value?.status == ActivitySessionStatus.PAUSED)
            }.onFailure {
                _state.update {
                    it.copy(
                        error = if (active.status == ActivitySessionStatus.RUNNING) {
                            ActivitySessionError.PAUSE_FAILED
                        } else {
                            ActivitySessionError.RESUME_FAILED
                        },
                    )
                }
            }
        }
    }

    fun requestEnd() {
        val state = _state.value
        if (state.completedSessionId != null) return
        if (state.progress > 0.02f) {
            _state.update { it.copy(showEndDialog = true) }
        } else {
            confirmEnd()
        }
    }

    fun dismissEndDialog() {
        _state.update { it.copy(showEndDialog = false) }
    }

    fun confirmEnd() {
        _state.update { it.copy(showEndDialog = false) }
        viewModelScope.launch {
            tickerJob?.cancel()
            runCatching { manager.cancel() }
                .onSuccess { _events.emit(ActivitySessionEvent.Ended) }
                .onFailure { _state.update { it.copy(error = ActivitySessionError.END_FAILED) } }
        }
    }

    fun dismissError() {
        _state.update { it.copy(error = null) }
    }

    private fun applyActive(paused: Boolean, activity: Activity? = _state.value.activity) {
        _state.update {
            it.copy(
                loaded = true,
                activity = activity,
                paused = paused,
                remainingMillis = manager.remainingMillis(),
                progress = manager.progress(),
            )
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val active = manager.active.value ?: break
                if (active.status == ActivitySessionStatus.RUNNING && manager.remainingMillis() <= 0L) {
                    completeIfDue()
                    break
                }
                applyActive(active.status == ActivitySessionStatus.PAUSED)
                delay(TICK_MILLIS)
            }
        }
    }

    private suspend fun completeIfDue() {
        val completed = runCatching { manager.sync() }.getOrElse {
            _state.update { state -> state.copy(error = ActivitySessionError.COMPLETE_FAILED) }
            null
        } ?: return
        runCatching {
            val activity = findActivity(completed.activityId)
            notificationHistory.add(
                AppNotification(
                    id = "activity-${completed.id}",
                    category = NotificationCategory.TIP,
                    title = getString(Res.string.notifications_activity_title),
                    description = getString(
                        Res.string.notifications_activity_body,
                        activity?.title?.resolveText() ?: "",
                    ),
                    createdAtEpochMillis = completed.completedAtEpochMillis,
                    createdEpochDay = completed.completedEpochDay,
                    read = false,
                    action = NotificationAction.OpenActivity(completed.activityId),
                ),
            )
        }
        _state.update {
            it.copy(
                loaded = true,
                remainingMillis = 0L,
                progress = 1f,
                completedSessionId = completed.id,
                paused = false,
            )
        }
        _events.emit(ActivitySessionEvent.Completed(completed.id))
    }

    private companion object {
        const val TICK_MILLIS = 500L
    }
}
