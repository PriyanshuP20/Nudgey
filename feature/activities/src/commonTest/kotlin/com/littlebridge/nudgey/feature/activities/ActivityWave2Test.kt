package com.littlebridge.nudgey.feature.activities

import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ActivityWave2Test {

    @Test
    fun `untried trail is a dormant seed`() {
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_DIM, activityTrailSaplingSlot(tried = 0, total = 4))
    }

    @Test
    fun `partially tried trail is sprouting`() {
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT, activityTrailSaplingSlot(tried = 1, total = 4))
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT, activityTrailSaplingSlot(tried = 3, total = 4))
    }

    @Test
    fun `completed trail is a glowing crest`() {
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_GLOW, activityTrailSaplingSlot(tried = 4, total = 4))
    }

    @Test
    fun `sapling mapping clamps out-of-range counts`() {
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_DIM, activityTrailSaplingSlot(tried = 0, total = 0))
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_DIM, activityTrailSaplingSlot(tried = 2, total = 0))
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_DIM, activityTrailSaplingSlot(tried = 1, total = -3))
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_DIM, activityTrailSaplingSlot(tried = -1, total = 4))
        assertEquals(ThemeAssetSlot.ACTIVITY_SAPLING_GLOW, activityTrailSaplingSlot(tried = 99, total = 4))
    }

    @Test
    fun `conditions alpha is absent outside living worlds`() {
        assertEquals(0f, activityConditionsAlpha(presence = 1f, livingWorld = false))
        assertEquals(0f, activityConditionsAlpha(presence = 0f, livingWorld = false))
    }

    @Test
    fun `conditions alpha rises with presence in living worlds`() {
        val low = activityConditionsAlpha(presence = 0f, livingWorld = true)
        val mid = activityConditionsAlpha(presence = 0.5f, livingWorld = true)
        val high = activityConditionsAlpha(presence = 1f, livingWorld = true)
        assertTrue(low < mid)
        assertTrue(mid < high)
        assertEquals(0.25f, low, absoluteTolerance = 0.001f)
        assertEquals(0.525f, mid, absoluteTolerance = 0.001f)
        assertEquals(0.8f, high, absoluteTolerance = 0.001f)
    }

    @Test
    fun `conditions alpha clamps presence`() {
        assertEquals(0.25f, activityConditionsAlpha(presence = -1f, livingWorld = true), absoluteTolerance = 0.001f)
        assertEquals(0.8f, activityConditionsAlpha(presence = 2f, livingWorld = true), absoluteTolerance = 0.001f)
    }
}
