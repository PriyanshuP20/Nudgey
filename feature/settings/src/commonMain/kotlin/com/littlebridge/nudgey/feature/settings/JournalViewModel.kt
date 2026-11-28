package com.littlebridge.nudgey.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.focus.FocusJournalEntry
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class JournalDateFilter { ANY, LAST_7_DAYS, LAST_30_DAYS }
enum class JournalDurationFilter { ANY, SHORT, LONG }

data class JournalFilters(
    val query: String = "",
    val date: JournalDateFilter = JournalDateFilter.ANY,
    val duration: JournalDurationFilter = JournalDurationFilter.ANY,
    val mood: FocusReflectionMood? = null,
    val tag: String? = null,
)

/** True when any filter would narrow the journal, used to pick the right empty state. */
internal fun JournalFilters.hasActiveFilters(): Boolean = this != JournalFilters()

/** Pure, testable journal filtering. */
internal fun applyJournalFilters(
    entries: List<FocusJournalEntry>,
    filters: JournalFilters,
    todayEpochDay: Long,
): List<FocusJournalEntry> {
    val query = filters.query.trim()
    return entries.filter { entry ->
        val dateMatches = when (filters.date) {
            JournalDateFilter.ANY -> true
            JournalDateFilter.LAST_7_DAYS -> entry.completedEpochDay >= todayEpochDay - 6
            JournalDateFilter.LAST_30_DAYS -> entry.completedEpochDay >= todayEpochDay - 29
        }
        val durationMatches = when (filters.duration) {
            JournalDurationFilter.ANY -> true
            JournalDurationFilter.SHORT -> entry.durationMinutes < 25
            JournalDurationFilter.LONG -> entry.durationMinutes >= 25
        }
        val moodMatches = filters.mood == null || entry.mood == filters.mood
        val tagMatches = filters.tag == null || entry.tag == filters.tag
        val queryMatches = query.isBlank() ||
            entry.intention?.contains(query, ignoreCase = true) == true ||
            entry.tag?.contains(query, ignoreCase = true) == true ||
            entry.mood?.name?.contains(query, ignoreCase = true) == true
        dateMatches && durationMatches && moodMatches && tagMatches && queryMatches
    }
}

class JournalViewModel(
    repository: FocusRepository,
    private val clock: ActivityClock,
) : ViewModel() {

    private val _loaded = MutableStateFlow(false)

    /** The repository has no explicit loading signal; the first emission ends the initial wait. */
    val isLoading: StateFlow<Boolean> = _loaded
        .map { !it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val allEntries: StateFlow<List<FocusJournalEntry>> = repository.observeJournal()
        .onEach { _loaded.value = true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _filters = MutableStateFlow(JournalFilters())
    val filters: StateFlow<JournalFilters> = _filters.asStateFlow()

    val filtered: StateFlow<List<FocusJournalEntry>> =
        combine(allEntries, _filters) { all, filters ->
            applyJournalFilters(all, filters, clock.localEpochDay())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tags: StateFlow<List<String>> = allEntries
        .map { all -> all.mapNotNull { it.tag }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(value: String) = _filters.update { it.copy(query = value) }
    fun setDate(value: JournalDateFilter) = _filters.update { it.copy(date = value) }
    fun setDuration(value: JournalDurationFilter) = _filters.update { it.copy(duration = value) }
    fun setMood(value: FocusReflectionMood?) = _filters.update { it.copy(mood = value) }
    fun setTag(value: String?) = _filters.update { it.copy(tag = value) }
    fun clearFilters() = _filters.update { JournalFilters() }
}
