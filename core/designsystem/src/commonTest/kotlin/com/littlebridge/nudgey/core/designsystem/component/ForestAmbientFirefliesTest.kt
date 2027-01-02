package com.littlebridge.nudgey.core.designsystem.component

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

class ForestAmbientFirefliesTest {

    @Test
    fun `firefly wander is seamless across the loop seam`() {
        val wanderPhases = listOf(0.05f, 0.12f, 0.42f, 0.66f, 0.91f)
        val amplitudes = listOf(9f, 12f, 14f, 17f)
        for (wanderPhase in wanderPhases) {
            for (amplitude in amplitudes) {
                val start = forestFireflyWanderOffset(0f, wanderPhase, amplitude)
                val end = forestFireflyWanderOffset(0.99999f, wanderPhase, amplitude)
                assertTrue(
                    abs(end.x - start.x) < 0.01f && abs(end.y - start.y) < 0.01f,
                    "wander jumped at loop seam for phase=$wanderPhase amp=$amplitude: $end -> $start",
                )
                val a = forestFireflyWanderOffset(0.3f, wanderPhase, amplitude)
                val b = forestFireflyWanderOffset(0.3f + 0.001f, wanderPhase, amplitude)
                assertTrue(
                    abs(a.x - b.x) < 0.25f && abs(a.y - b.y) < 0.25f,
                    "wander stepped too far for one tick",
                )
            }
        }
    }

    @Test
    fun `firefly twinkle is seamless and bounded`() {
        val twinklePhases = listOf(0.02f, 0.10f, 0.24f, 0.50f, 0.68f, 0.92f, 0.99f)
        for (twinklePhase in twinklePhases) {
            val start = forestFireflyTwinkle(0f, twinklePhase)
            val end = forestFireflyTwinkle(1f, twinklePhase)
            assertTrue(abs(start - end) < 1e-4f, "twinkle seam for $twinklePhase: $end -> $start")
            val near = forestFireflyTwinkle(0.9999f, twinklePhase)
            assertTrue(
                abs(near - start) < 0.01f,
                "twinkle jumped at loop seam for $twinklePhase: $near -> $start",
            )
            assertTrue(start in 0f..1f)
        }
    }
}
