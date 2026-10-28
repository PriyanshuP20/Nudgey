package com.littlebridge.nudgey.feature.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MissionsViewModel(
    private val center: MissionCenter,
) : ViewModel() {
    val state: StateFlow<MissionsUiState> = center.state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch { center.refresh() }
    }
}

class MissionDetailViewModel(
    private val center: MissionCenter,
) : ViewModel() {
    val state: StateFlow<MissionsUiState> = center.state

    init {
        viewModelScope.launch { center.refresh() }
    }

    fun confirmHabit(id: MissionId) {
        viewModelScope.launch { center.confirmDailyHabit(id) }
    }
}
