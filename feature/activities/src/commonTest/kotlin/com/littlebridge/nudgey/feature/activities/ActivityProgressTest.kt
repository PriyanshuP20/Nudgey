package com.littlebridge.nudgey.feature.activities

import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import kotlin.test.Test
import kotlin.test.assertEquals

class ActivityProgressTest {

    private fun session(activityId: String, day: Long, minutes: Int): CompletedActivitySession =
        CompletedActivitySession(
            id = "$activityId-$day",
            activityId = activityId,
            durationMillis = minutes * 60_000L,
            startedAtEpochMillis = 0,
            completedAtEpochMillis = 0,
            completedEpochDay = day,
        )

    @Test
    fun `empty sessions are zero progress`() {
        assertEquals(ActivityProgress(), activityProgressFor(emptyList(), 100))
    }

    @Test
    fun `distinct tried ids and minutes are counted`() {
        val p = activityProgressFor(
            listOf(session("go-for-a-walk", day = 100, minutes = 5), session("go-for-a-walk", day = 99, minutes = 5), session("journal", day = 100, minutes = 10)),
            100,
        )
        assertEquals(setOf("go-for-a-walk", "journal"), p.triedIds)
        assertEquals(2, p.triedCount)
        assertEquals(20, p.totalMinutes)
    }

    @Test
    fun `today and streak use completed days`() {
        val p = activityProgressFor(
            listOf(session("a", 100, 5), session("b", 99, 5), session("c", 98, 5)),
            100,
        )
        assertEquals(1, p.completedToday)
        assertEquals(3, p.streakDays)
    }

}
