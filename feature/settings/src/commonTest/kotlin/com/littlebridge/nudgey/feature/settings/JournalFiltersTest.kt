package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.domain.focus.FocusJournalEntry
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import kotlin.test.Test
import kotlin.test.assertEquals

class JournalFiltersTest {

    private val entries = listOf(
        entry("a", day = 100, minutes = 50, mood = FocusReflectionMood.FOCUSED, tag = "deep-work"),
        entry("b", day = 95, minutes = 15, mood = FocusReflectionMood.DISTRACTED, tag = "reading"),
        entry("c", day = 80, minutes = 25, mood = FocusReflectionMood.OKAY, tag = "study"),
    )

    @Test
    fun `query matches intention tag and mood case-insensitively`() {
        assertEquals(listOf("a"), filtered(JournalFilters(query = "deep")).map { it.sessionId })
        assertEquals(listOf("b"), filtered(JournalFilters(query = "READ")).map { it.sessionId })
        assertEquals(listOf("c"), filtered(JournalFilters(query = "okay")).map { it.sessionId })
    }

    @Test
    fun `an empty filtered result differs from an empty journal`() {
        assertEquals(entries.size, applyJournalFilters(entries, JournalFilters(), todayEpochDay = 100).size)
        assertEquals(
            emptyList<FocusJournalEntry>(),
            applyJournalFilters(entries, JournalFilters(query = "no-such-entry"), todayEpochDay = 100),
        )
    }

    @Test
    fun `only non-default filters mark the journal as filtered`() {
        assertEquals(false, JournalFilters().hasActiveFilters())
        assertEquals(true, JournalFilters(query = "reading").hasActiveFilters())
        assertEquals(true, JournalFilters(date = JournalDateFilter.LAST_7_DAYS).hasActiveFilters())
        assertEquals(true, JournalFilters(duration = JournalDurationFilter.SHORT).hasActiveFilters())
        assertEquals(true, JournalFilters(mood = FocusReflectionMood.OKAY).hasActiveFilters())
        assertEquals(true, JournalFilters(tag = "study").hasActiveFilters())
    }

    @Test
    fun `date duration mood and tag filters compose`() {
        assertEquals(listOf("a", "b"), filtered(JournalFilters(date = JournalDateFilter.LAST_7_DAYS)).map { it.sessionId })
        assertEquals(listOf("b"), filtered(JournalFilters(duration = JournalDurationFilter.SHORT)).map { it.sessionId })
        assertEquals(
            listOf("a", "c"),
            filtered(JournalFilters(duration = JournalDurationFilter.LONG)).map { it.sessionId },
        )
        assertEquals(
            listOf("b"),
            filtered(JournalFilters(mood = FocusReflectionMood.DISTRACTED)).map { it.sessionId },
        )
        assertEquals(
            listOf("c"),
            filtered(JournalFilters(date = JournalDateFilter.LAST_30_DAYS, tag = "study")).map { it.sessionId },
        )
    }

    private fun filtered(filters: JournalFilters) =
        applyJournalFilters(entries, filters, todayEpochDay = 100)

    private fun entry(
        id: String,
        day: Long,
        minutes: Int,
        mood: FocusReflectionMood,
        tag: String,
    ) = FocusJournalEntry(
        sessionId = id,
        completedAtEpochMillis = day * 86_400_000L,
        completedEpochDay = day,
        durationMillis = minutes * 60_000L,
        intention = "Session $id",
        energy = null,
        mood = mood,
        tag = tag,
    )
}
