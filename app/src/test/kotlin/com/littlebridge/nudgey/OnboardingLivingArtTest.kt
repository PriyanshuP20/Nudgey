package com.littlebridge.nudgey

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingLivingArtTest {

    @Test
    fun `ambient alpha is absent outside living worlds`() {
        assertEquals(0f, onboardingAmbientAlpha(presence = 1f, livingWorld = false), 0.001f)
        assertEquals(0f, onboardingAmbientAlpha(presence = 0f, livingWorld = false), 0.001f)
    }

    @Test
    fun `first-run floor applies at zero presence`() {
        // Onboarding reads the empty default world, so presence is 0 and the
        // floor keeps the postcard subtly alive without inventing progress.
        assertEquals(0.25f, onboardingAmbientAlpha(presence = 0f, livingWorld = true), 0.001f)
    }

    @Test
    fun `ambient alpha rises with presence in living worlds`() {
        val low = onboardingAmbientAlpha(presence = 0f, livingWorld = true)
        val mid = onboardingAmbientAlpha(presence = 0.5f, livingWorld = true)
        val high = onboardingAmbientAlpha(presence = 1f, livingWorld = true)
        assertTrue(low < mid)
        assertTrue(mid < high)
        assertEquals(0.525f, mid, 0.001f)
        assertEquals(0.8f, high, 0.001f)
    }

    @Test
    fun `ambient alpha clamps presence`() {
        assertEquals(0.25f, onboardingAmbientAlpha(presence = -1f, livingWorld = true), 0.001f)
        assertEquals(0.8f, onboardingAmbientAlpha(presence = 2f, livingWorld = true), 0.001f)
    }
}
