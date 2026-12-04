package com.littlebridge.nudgey.feature.activities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.ActivityStats
import com.littlebridge.nudgey.core.domain.activity.ActivityStatsCalculator
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.localization.LocaleController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActivityCompletionUiState(
    val loaded: Boolean = false,
    val loadFailed: Boolean = false,
    val activity: Activity? = null,
    val session: CompletedActivitySession? = null,
    val stats: ActivityStats = ActivityStats(),
    val favoriteIds: Set<String> = emptySet(),
    val error: ActivityUiError? = null,
)

class ActivityCompletionViewModel(
    private val store: ActivityStore,
    private val clock: ActivityClock,
    private val contentRepository: ActivityContentRepository,
    private val localeController: LocaleController,
) : ViewModel() {

    private val _state = MutableStateFlow(ActivityCompletionUiState())
    val state: StateFlow<ActivityCompletionUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            store.observeFavoriteIds()
                .catch { _state.update { it.copy(error = ActivityUiError.FAVORITE_FAILED) } }
                .collect { favorites -> _state.update { it.copy(favoriteIds = favorites) } }
        }
    }

    fun load(activityId: String, sessionId: String) {
        if (_state.value.loaded) return
        _state.update { it.copy(loadFailed = false) }
        viewModelScope.launch {
            val sessionResult = runCatching { store.getCompletedSession(sessionId) }
            if (sessionResult.isFailure) {
                markLoadFailed()
                return@launch
            }
            val session = sessionResult.getOrThrow()
            val activity = ActivityContentAssembler.find(
                contentRepository.snapshot.value,
                session?.activityId ?: activityId,
                localeController.current.value.tag,
            )
            val statsResult = runCatching {
                val today = clock.localEpochDay()
                ActivityStatsCalculator.calculate(store.observeCompletedSessions().first(), today)
            }
            if (statsResult.isFailure) {
                markLoadFailed()
                return@launch
            }
            _state.update {
                it.copy(
                    loaded = true,
                    activity = activity,
                    session = session,
                    stats = statsResult.getOrThrow(),
                )
            }
        }
    }

    private fun markLoadFailed() {
        _state.update { it.copy(loaded = false, loadFailed = true) }
    }

    fun toggleFavorite(activityId: String) {
        val favorite = activityId !in _state.value.favoriteIds
        viewModelScope.launch {
            runCatching { store.setFavorite(activityId, favorite, clock.epochMillis()) }
                .onFailure { _state.update { it.copy(error = ActivityUiError.FAVORITE_FAILED) } }
        }
    }

    fun dismissError() {
        _state.update { it.copy(error = null) }
    }
}
