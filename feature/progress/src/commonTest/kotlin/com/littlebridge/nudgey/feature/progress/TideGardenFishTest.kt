package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TideGardenFishTest {

    @Test
    fun `the school has both directions and staggered lanes`() {
        val school = tideGardenFishSchool

        assertTrue(school.size >= 5)
        assertTrue(school.any { it.movesRight })
        assertTrue(school.any { !it.movesRight })
        assertEquals(school.size, school.map { it.phase }.distinct().size)
        assertTrue(school.all { it.lane in 0.05f..0.85f })
        assertTrue(school.all { it.lengthFraction > 0f })
        assertTrue(school.all { it.alpha > 0f })
    }

    @Test
    fun `a rightward fish enters from the left and exits on the right`() {
        val fish = fish(movesRight = true)

        assertEquals(-0.10f, tideGardenFishX(fish, 0f), 0.0001f)
        assertEquals(0.50f, tideGardenFishX(fish, 0.5f), 0.0001f)
        assertTrue(tideGardenFishX(fish, 0.999f) > 1.0f)
        assertEquals(-0.10f, tideGardenFishX(fish, 1f), 0.0001f)
    }

    @Test
    fun `a leftward fish enters from the right and exits on the left`() {
        val fish = fish(movesRight = false)

        assertEquals(1.10f, tideGardenFishX(fish, 0f), 0.0001f)
        assertEquals(0.50f, tideGardenFishX(fish, 0.5f), 0.0001f)
        assertTrue(tideGardenFishX(fish, 0.999f) < 0f)
        assertEquals(1.10f, tideGardenFishX(fish, 1f), 0.0001f)
    }

    @Test
    fun `x stays on the card during a full cycle`() {
        tideGardenFishSchool.forEach { fish ->
            listOf(0f, 0.15f, 0.5f, 0.85f, 0.99f).forEach { phase ->
                val x = tideGardenFishX(fish, phase)
                assertTrue(
                    x in -0.11f..1.11f,
                    "${fish.color} left the card at phase $phase: $x",
                )
            }
        }
    }

    private fun fish(movesRight: Boolean) = TideGardenFish(
        lane = 0.2f,
        phase = 0f,
        speed = 1f,
        movesRight = movesRight,
        lengthFraction = 0.05f,
        color = TideGardenFishColor.CORAL,
        alpha = 1f,
    )
}
