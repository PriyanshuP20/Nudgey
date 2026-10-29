package com.littlebridge.nudgey.feature.activities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActivityDetailUiState(
    val favoriteIds: Set<String> = emptySet(),
    val error: ActivityUiError? = null,
)

class ActivityDetailViewModel(
    private val store: ActivityStore,
    private val clock: ActivityClock,
) : ViewModel() {

    private val _state = MutableStateFlow(ActivityDetailUiState())
    val state: StateFlow<ActivityDetailUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            store.observeFavoriteIds()
                .catch { _state.update { it.copy(error = ActivityUiError.FAVORITE_FAILED) } }
                .collect { favorites ->
                    _state.update { it.copy(favoriteIds = favorites) }
                }
        }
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
