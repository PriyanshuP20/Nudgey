package com.littlebridge.nudgey.feature.missions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MissionWave2Test {

    @Test
    fun `completed stone is lit`() {
        assertEquals(MissionStoneState.LIT, missionStoneState(completed = true, isNext = false))
    }

    @Test
    fun `first incomplete stone is next`() {
        assertEquals(MissionStoneState.NEXT, missionStoneState(completed = false, isNext = true))
    }

    @Test
    fun `locked stone ahead is dormant`() {
        assertEquals(MissionStoneState.DORMANT, missionStoneState(completed = false, isNext = false))
    }

    @Test
    fun `completed wins over next`() {
        // A claimed stone can never also be the pulsing "next" stone.
        assertEquals(MissionStoneState.LIT, missionStoneState(completed = true, isNext = true))
    }

    @Test
    fun `ambient alpha is absent outside living worlds`() {
        assertEquals(0f, missionAmbientAlpha(presence = 1f, livingWorld = false))
        assertEquals(0f, missionAmbientAlpha(presence = 0f, livingWorld = false))
    }

    @Test
    fun `ambient alpha rises with presence in living worlds`() {
        val low = missionAmbientAlpha(presence = 0f, livingWorld = true)
        val mid = missionAmbientAlpha(presence = 0.5f, livingWorld = true)
        val high = missionAmbientAlpha(presence = 1f, livingWorld = true)
        assertTrue(low < mid)
        assertTrue(mid < high)
        assertEquals(0.25f, low, absoluteTolerance = 0.001f)
        assertEquals(0.525f, mid, absoluteTolerance = 0.001f)
        assertEquals(0.8f, high, absoluteTolerance = 0.001f)
    }

    @Test
    fun `ambient alpha clamps presence`() {
        assertEquals(0.25f, missionAmbientAlpha(presence = -1f, livingWorld = true), absoluteTolerance = 0.001f)
        assertEquals(0.8f, missionAmbientAlpha(presence = 2f, livingWorld = true), absoluteTolerance = 0.001f)
    }
}
