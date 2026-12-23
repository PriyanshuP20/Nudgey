package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusReflection
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProgressTideTest {

    @Test
    fun `scrub index clamps to chart bounds`() {
        assertEquals(0, scrubIndexFor(-50f, 700f, 7))
        assertEquals(3, scrubIndexFor(350f, 700f, 7))
        assertEquals(6, scrubIndexFor(9999f, 700f, 7))
        assertEquals(0, scrubIndexFor(100f, 700f, 0))
    }

    @Test
    fun `scrub index is zero for a degenerate chart width`() {
        assertEquals(0, scrubIndexFor(100f, 0f, 7))
        assertEquals(0, scrubIndexFor(100f, -10f, 7))
        assertEquals(0, scrubIndexFor(100f, 700f, -1))
    }

    @Test
    fun `tide columns scroll horizontally above the threshold`() {
        assertFalse(tideNeedsHorizontalScroll(0))
        assertFalse(tideNeedsHorizontalScroll(1))
        assertFalse(tideNeedsHorizontalScroll(7))
        assertFalse(tideNeedsHorizontalScroll(8))
        assertEquals(8, TIDE_SCROLL_COLUMN_THRESHOLD)
        assertTrue(tideNeedsHorizontalScroll(9))
        assertTrue(tideNeedsHorizontalScroll(31))
    }

    @Test
    fun `stone summary aggregates one day`() {
        val s = stoneSummary(
            day = 10L,
            sessions = listOf(session(minutes = 10), session(minutes = 15)),
            mood = DailyMood.STEADY,
            reflections = emptyList(),
        )
        assertEquals(2, s.sessions)
        assertEquals(25, s.minutes)
        assertEquals(DailyMood.STEADY, s.mood)
    }

    @Test
    fun `stone summary ignores sessions from other days`() {
        val s = stoneSummary(
            day = 10L,
            sessions = listOf(
                session(day = 10L, minutes = 10),
                session(day = 11L, minutes = 40),
                session(day = 9L, minutes = 5),
            ),
            mood = null,
            reflections = emptyList(),
        )
        assertEquals(1, s.sessions)
        assertEquals(10, s.minutes)
        assertNull(s.reflection)
    }

    @Test
    fun `stone summary picks the latest reflection text from that day`() {
        val morning = session(id = "morning", day = 10L, minutes = 10, completedAt = 1_000L)
        val evening = session(id = "evening", day = 10L, minutes = 15, completedAt = 2_000L)
        val otherDay = session(id = "other", day = 11L, minutes = 15, completedAt = 3_000L)
        val s = stoneSummary(
            day = 10L,
            sessions = listOf(otherDay, evening, morning),
            mood = null,
            reflections = listOf(
                FocusReflection(sessionId = "morning", intention = "Start gently"),
                FocusReflection(sessionId = "other", intention = "Another day"),
                FocusReflection(sessionId = "evening", intention = "Ship the draft"),
            ),
        )
        assertEquals("Ship the draft", s.reflection)
    }

    @Test
    fun `stone summary falls back to the reflection tag when there is no intention`() {
        val s = stoneSummary(
            day = 10L,
            sessions = listOf(session(id = "a", day = 10L, minutes = 10)),
            mood = null,
            reflections = listOf(FocusReflection(sessionId = "a", tag = "Reading")),
        )
        assertEquals("Reading", s.reflection)
    }

    @Test
    fun `stone summary uses caller-filtered reflections when no sessions match`() {
        val s = stoneSummary(
            day = 10L,
            sessions = emptyList(),
            mood = null,
            reflections = listOf(
                FocusReflection(sessionId = "x", intention = "First"),
                FocusReflection(sessionId = "y", intention = "Latest"),
            ),
        )
        assertEquals("Latest", s.reflection)
    }

    @Test
    fun `milestone stone is a stage-up or streak-milestone day`() {
        val stageUps = setOf(5L, 20L)
        val streakMilestones = setOf(7L)
        assertTrue(isMilestoneStone(5L, stageUps, streakMilestones))
        assertTrue(isMilestoneStone(7L, stageUps, streakMilestones))
        assertFalse(isMilestoneStone(6L, stageUps, streakMilestones))
        assertFalse(isMilestoneStone(5L, emptySet(), emptySet()))
    }

    @Test
    fun `stage-up days are the days the garden level increased`() {
        // Twenty sessions stay at level 1 (the level completes at 20 and the
        // next session starts level 2), so only the 21st session's day counts.
        val sessions = (1..21).map { index ->
            session(
                id = "s$index",
                day = if (index == 21) 12L else 10L,
                minutes = 10,
                completedAt = index.toLong(),
            )
        }
        assertEquals(setOf(12L), stageUpDays(sessions))
        assertTrue(isMilestoneStone(12L, stageUpDays(sessions), emptySet()))
    }

    @Test
    fun `streak milestone days are the days a run reached a threshold`() {
        val days = setOf(1L, 2L, 3L, 5L, 6L, 7L, 9L)
        assertEquals(setOf(3L, 7L), streakMilestoneDays(days, setOf(3, 7, 14)))
    }

    private fun session(
        id: String? = null,
        day: Long = 10L,
        minutes: Int,
        completedAt: Long = 0L,
    ) = CompletedFocusSession(
        id = id ?: "s-$day-$minutes-$completedAt",
        durationMillis = minutes * 60_000L,
        startedAtEpochMillis = completedAt,
        completedAtEpochMillis = completedAt,
        completedEpochDay = day,
    )
}
