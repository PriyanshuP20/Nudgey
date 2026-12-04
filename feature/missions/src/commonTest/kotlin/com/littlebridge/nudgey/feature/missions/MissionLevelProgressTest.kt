package com.littlebridge.nudgey.feature.missions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MissionLevelProgressTest {
    @Test
    fun `level one progress starts at zero`() {
        val state = MissionsUiState(totalXp = 50, levelStartXp = 0, nextLevelXp = 100)
        assertEquals(50, state.levelXp)
        assertEquals(100, state.levelXpSpan)
        assertEquals(0.5f, state.experienceProgress, 0.0001f)
    }

    @Test
    fun `level two uses the within-level span`() {
        val state = MissionsUiState(totalXp = 120, levelStartXp = 100, nextLevelXp = 250)
        assertEquals(20, state.levelXp)
        assertEquals(150, state.levelXpSpan)
        assertEquals(20f / 150f, state.experienceProgress, 0.0001f)
    }

    @Test
    fun `max level is a full ring`() {
        val state = MissionsUiState(totalXp = 2500, levelStartXp = 2000, nextLevelXp = 2000)
        assertTrue(state.isMaxLevel)
        assertEquals(1f, state.experienceProgress, 0.0001f)
    }

    @Test
    fun `xp below the level start clamps to zero`() {
        val state = MissionsUiState(totalXp = 90, levelStartXp = 100, nextLevelXp = 250)
        assertEquals(0, state.levelXp)
        assertEquals(0f, state.experienceProgress, 0.0001f)
    }
}
