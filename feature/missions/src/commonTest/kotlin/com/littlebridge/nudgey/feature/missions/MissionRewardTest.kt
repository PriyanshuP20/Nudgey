package com.littlebridge.nudgey.feature.missions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MissionRewardTest {
    private fun mission(id: String, xp: Int): MissionProgress = MissionProgress(
        definition = MissionDefinition(
            id = id,
            rule = null,
            period = MissionPeriod.DAILY,
            target = 1,
            rewardXp = xp,
            manual = false,
            sortKey = 0,
        ),
        current = 1,
        completed = true,
        canConfirm = false,
    )

    @Test
    fun `no newly completed missions means no reward`() {
        assertNull(missionRewardFor(emptyList(), previousLevel = 1, currentLevel = 1))
    }

    @Test
    fun `one emission sums all newly completed rewards`() {
        val reward = missionRewardFor(listOf(mission("a", 50), mission("b", 20)), 1, 1)
        assertEquals(70, reward?.xp)
        assertNull(reward?.levelUp)
    }

    @Test
    fun `zero xp completion emits no reward`() {
        assertNull(missionRewardFor(listOf(mission("manual", 0)), previousLevel = 1, currentLevel = 1))
    }

    @Test
    fun `level up is carried with the summed xp`() {
        val reward = missionRewardFor(listOf(mission("a", 50)), previousLevel = 1, currentLevel = 2)
        assertEquals(50, reward?.xp)
        assertEquals(2, reward?.levelUp)
    }
}
