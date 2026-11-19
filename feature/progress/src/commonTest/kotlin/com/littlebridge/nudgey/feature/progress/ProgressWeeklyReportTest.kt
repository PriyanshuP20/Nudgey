package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProgressWeeklyReportTest {

    @Test
    fun `the most frequently completed activity wins`() {
        val sessions = listOf(
            activity("walk"),
            activity("walk"),
            activity("read"),
        )

        assertEquals("walk", topActivityId(sessions, DateSpan(10, 16)))
    }

    @Test
    fun `activities outside the week are ignored`() {
        val sessions = listOf(
            activity("walk", epochDay = 9),
            activity("read", epochDay = 11),
            activity("music", epochDay = 17),
        )

        assertEquals("read", topActivityId(sessions, DateSpan(10, 16)))
    }

    @Test
    fun `no activities in the week returns null`() {
        assertNull(topActivityId(emptyList(), DateSpan(10, 16)))
        assertNull(topActivityId(listOf(activity("walk", epochDay = 9)), DateSpan(10, 16)))
    }

    private fun activity(id: String, epochDay: Long = 12) = CompletedActivitySession(
        id = "session-$id-$epochDay",
        activityId = id,
        durationMillis = 5 * 60_000L,
        startedAtEpochMillis = 0L,
        completedAtEpochMillis = 0L,
        completedEpochDay = epochDay,
    )
}
