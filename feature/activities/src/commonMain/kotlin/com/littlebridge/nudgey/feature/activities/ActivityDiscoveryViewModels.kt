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

enum class ActivityUiError { FAVORITE_FAILED }

data class ActivityLandingUiState(
    val query: String = "",
    val category: ActivityCategory? = null,
    val duration: ActivityDurationFilter = ActivityDurationFilter.ALL,
    val energy: ActivityEnergy? = null,
    val progress: ActivityProgress = ActivityProgress(),
    val favoritesOnly: Boolean = false,
    val favoriteIds: Set<String> = emptySet(),
    val filtersVisible: Boolean = false,
    val error: ActivityUiError? = null,
)

class ActivityLandingViewModel(
    private val store: ActivityStore,
    private val clock: ActivityClock,
) : ViewModel() {

    private val _state = MutableStateFlow(ActivityLandingUiState())
    val state: StateFlow<ActivityLandingUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            store.observeFavoriteIds()
                .catch { _state.update { it.copy(error = ActivityUiError.FAVORITE_FAILED) } }
                .collect { favorites ->
                    _state.update { it.copy(favoriteIds = favorites) }
                }
        }
        viewModelScope.launch {
            store.observeCompletedSessions()
                // A transient store failure must not erase progress the user
                // has already seen; keep the last known value rather than
                // emitting an empty list.
                .catch { }
                .collect { sessions ->
                    _state.update { it.copy(progress = activityProgressFor(sessions, clock.localEpochDay())) }
                }
        }
    }

    fun setQuery(query: String) {
        _state.update { it.copy(query = query) }
    }

    fun selectCategory(category: ActivityCategory?) {
        _state.update { it.copy(category = category) }
    }

    /** Tapping the current energy again clears the filter back to "any". */
    fun selectEnergy(energy: ActivityEnergy) {
        _state.update { it.copy(energy = if (it.energy == energy) null else energy) }
    }

    /** Tapping the current time token again clears the filter back to ALL. */
    fun selectDuration(duration: ActivityDurationFilter) {
        _state.update {
            it.copy(duration = if (it.duration == duration) ActivityDurationFilter.ALL else duration)
        }
    }

    fun setFavoritesOnly(enabled: Boolean) {
        _state.update { it.copy(favoritesOnly = enabled) }
    }

    fun toggleFilters() {
        _state.update { it.copy(filtersVisible = !it.filtersVisible) }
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

data class AllActivitiesUiState(
    val query: String = "",
    val category: ActivityCategory? = null,
    val duration: ActivityDurationFilter = ActivityDurationFilter.ALL,
    val sort: ActivitySortOrder = ActivitySortOrder.POPULAR,
    val favoriteIds: Set<String> = emptySet(),
    val filtersVisible: Boolean = false,
    val error: ActivityUiError? = null,
)

class AllActivitiesViewModel(
    private val store: ActivityStore,
    private val clock: ActivityClock,
) : ViewModel() {

    private val _state = MutableStateFlow(AllActivitiesUiState())
    val state: StateFlow<AllActivitiesUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            store.observeFavoriteIds()
                .catch { _state.update { it.copy(error = ActivityUiError.FAVORITE_FAILED) } }
                .collect { favorites ->
                    _state.update { it.copy(favoriteIds = favorites) }
                }
        }
    }

    fun setQuery(query: String) {
        _state.update { it.copy(query = query) }
    }

    fun selectCategory(category: ActivityCategory?) {
        _state.update { it.copy(category = category) }
    }

    fun selectDuration(duration: ActivityDurationFilter) {
        _state.update { it.copy(duration = duration) }
    }

    fun selectSort(sort: ActivitySortOrder) {
        _state.update { it.copy(sort = sort) }
    }

    fun toggleFilters() {
        _state.update { it.copy(filtersVisible = !it.filtersVisible) }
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
