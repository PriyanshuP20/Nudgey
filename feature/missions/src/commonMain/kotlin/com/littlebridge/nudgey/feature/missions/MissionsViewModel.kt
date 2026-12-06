package com.littlebridge.nudgey.feature.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** UI-only state for the authoritative manual confirmation call. */
data class MissionConfirmState(
    val missionId: String? = null,
    val pending: Boolean = false,
    val failed: Boolean = false,
)

class MissionsViewModel(
    private val center: MissionCenter,
) : ViewModel() {
    val state: StateFlow<MissionsUiState> = center.state
    private val _confirmState = MutableStateFlow(MissionConfirmState())
    val confirmState: StateFlow<MissionConfirmState> = _confirmState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch { center.refresh() }
    }

    fun confirmHabit(id: String) {
        if (_confirmState.value.pending) return
        _confirmState.value = MissionConfirmState(missionId = id, pending = true)
        viewModelScope.launch {
            try {
                val confirmed = center.confirmHabit(id)
                _confirmState.value = if (confirmed) {
                    MissionConfirmState()
                } else {
                    MissionConfirmState(missionId = id, failed = true)
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                _confirmState.value = MissionConfirmState(missionId = id, failed = true)
            }
        }
    }
}

class MissionDetailViewModel(
    private val center: MissionCenter,
) : ViewModel() {
    val state: StateFlow<MissionsUiState> = center.state
    private val _confirmState = MutableStateFlow(MissionConfirmState())
    val confirmState: StateFlow<MissionConfirmState> = _confirmState.asStateFlow()

    init {
        viewModelScope.launch { center.refresh() }
    }

    fun refresh() {
        viewModelScope.launch { center.refresh() }
    }

    fun confirmHabit(id: String) {
        if (_confirmState.value.pending) return
        _confirmState.value = MissionConfirmState(missionId = id, pending = true)
        viewModelScope.launch {
            try {
                val confirmed = center.confirmHabit(id)
                _confirmState.value = if (confirmed) {
                    MissionConfirmState()
                } else {
                    MissionConfirmState(missionId = id, failed = true)
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                _confirmState.value = MissionConfirmState(missionId = id, failed = true)
            }
        }
    }
}
