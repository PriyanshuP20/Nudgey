package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileHistoryTest {

    @Test
    fun `history keeps the newest sessions with relative days`() {
        val sessions = listOf(
            session("older", minutes = 10, completedAt = 100, day = 97),
            session("yesterday", minutes = 15, completedAt = 200, day = 99),
            session("today", minutes = 25, completedAt = 300, day = 100),
            session("future", minutes = 5, completedAt = 400, day = 105),
        )

        val history = recentFocusHistory(sessions, today = 100, limit = 3)

        assertEquals(listOf("future", "today", "yesterday"), history.map { it.id })
        assertEquals(listOf(0L, 0L, 1L), history.map { it.daysAgo })
        assertEquals(listOf(5, 25, 15), history.map { it.minutes })
    }

    @Test
    fun `empty history stays empty`() {
        assertEquals(emptyList(), recentFocusHistory(emptyList(), today = 100))
    }

    private fun session(
        id: String,
        minutes: Int,
        completedAt: Long,
        day: Long,
    ) = CompletedFocusSession(
        id = id,
        durationMillis = minutes * 60_000L,
        startedAtEpochMillis = completedAt - minutes * 60_000L,
        completedAtEpochMillis = completedAt,
        completedEpochDay = day,
    )
}
