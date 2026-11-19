package com.littlebridge.nudgey.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.DailyMoodRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One-tap daily mood state for Home. The latest answer wins for the day. */
class HomeCheckInViewModel(
    private val repository: DailyMoodRepository,
    private val dayProvider: CurrentDayProvider,
) : ViewModel() {

    data class State(
        val epochDay: Long = 0L,
        val mood: DailyMood? = null,
    )

    private val _state = MutableStateFlow(State(dayProvider.currentEpochDay()))
    val state: StateFlow<State> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val day = dayProvider.currentEpochDay()
            val mood = runCatching { repository.mood(day) }.getOrNull()
            _state.update { it.copy(epochDay = day, mood = mood) }
        }
    }

    fun checkIn(mood: DailyMood) {
        val day = dayProvider.currentEpochDay()
        _state.update { it.copy(epochDay = day, mood = mood) }
        viewModelScope.launch {
            runCatching { repository.save(day, mood) }
        }
    }
}
