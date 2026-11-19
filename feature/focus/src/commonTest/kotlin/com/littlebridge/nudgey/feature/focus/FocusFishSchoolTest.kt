package com.littlebridge.nudgey.feature.focus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FocusFishSchoolTest {

    @Test
    fun `school grows as the timer advances`() {
        assertEquals(1, focusFishSchool(0f).size)
        assertEquals(1, focusFishSchool(0.054f).size)
        assertEquals(2, focusFishSchool(0.055f).size)
        assertEquals(2, focusFishSchool(0.109f).size)
        assertEquals(3, focusFishSchool(0.110f).size)
        assertEquals(3, focusFishSchool(0.164f).size)
        assertEquals(4, focusFishSchool(0.165f).size)
        assertEquals(4, focusFishSchool(1f).size)
    }

    @Test
    fun `followers trail the lead and remain on the arc`() {
        val school = focusFishSchool(0.5f)

        assertEquals(4, school.size)
        assertEquals(0.5f, school.first().progress, 0.0001f)
        assertTrue(
            school.zipWithNext().all { (lead, follower) -> lead.progress > follower.progress },
        )
        assertTrue(school.all { it.progress in 0f..1f })
        assertTrue(school.all { it.lengthFraction > 0f })
    }

    @Test
    fun `each new fish fades in after its launch point`() {
        val justLaunched = focusFishSchool(0.055f)
        assertEquals(0f, justLaunched[1].alpha, 0.0001f)

        val visible = focusFishSchool(0.075f)
        assertEquals(1f, visible[1].alpha, 0.0001f)
        assertEquals(1f, visible.first().alpha, 0.0001f)
    }

    @Test
    fun `progress outside the timer range is clamped`() {
        assertEquals(0f, focusFishSchool(-2f).first().progress)
        assertEquals(1f, focusFishSchool(2f).first().progress)
    }
}
