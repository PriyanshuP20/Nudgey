package com.littlebridge.nudgey.feature.focus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FocusLeafTrailTest {

    @Test
    fun `trail grows as the timer advances`() {
        assertEquals(1, focusLeafTrail(0f).size)
        assertEquals(1, focusLeafTrail(0.054f).size)
        assertEquals(2, focusLeafTrail(0.055f).size)
        assertEquals(2, focusLeafTrail(0.109f).size)
        assertEquals(3, focusLeafTrail(0.110f).size)
        assertEquals(3, focusLeafTrail(0.164f).size)
        assertEquals(4, focusLeafTrail(0.165f).size)
        assertEquals(4, focusLeafTrail(1f).size)
    }

    @Test
    fun `leaves trail the lead and remain on the arc`() {
        val trail = focusLeafTrail(0.5f)

        assertEquals(4, trail.size)
        assertEquals(0.5f, trail.first().progress, 0.0001f)
        assertTrue(
            trail.zipWithNext().all { (lead, follower) -> lead.progress > follower.progress },
        )
        assertTrue(trail.all { it.progress in 0f..1f })
        assertTrue(trail.all { it.sizeFraction > 0f })
    }

    @Test
    fun `each new leaf fades in after its sprout point`() {
        val justSprouted = focusLeafTrail(0.055f)
        assertEquals(0f, justSprouted[1].alpha, 0.0001f)

        val visible = focusLeafTrail(0.075f)
        assertEquals(1f, visible[1].alpha, 0.0001f)
        assertEquals(1f, visible.first().alpha, 0.0001f)
    }

    @Test
    fun `progress outside the timer range is clamped`() {
        assertEquals(0f, focusLeafTrail(-2f).first().progress)
        assertEquals(1f, focusLeafTrail(2f).first().progress)
    }
}
