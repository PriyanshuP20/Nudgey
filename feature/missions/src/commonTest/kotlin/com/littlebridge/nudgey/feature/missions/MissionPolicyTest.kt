package com.littlebridge.nudgey.feature.missions

import kotlin.test.Test
import kotlin.test.assertEquals

class MissionPolicyTest {

    @Test
    fun `weekly sessions are capped at three`() {
        assertEquals(3, effectiveMissionTarget(MissionId.WEEKLY_SESSIONS, 5))
        assertEquals(3, effectiveMissionTarget(MissionId.WEEKLY_SESSIONS, 2))
        assertEquals(3, MissionCatalog.WEEKLY_SESSION_TARGET)
    }

    @Test
    fun `manual missions have no xp`() {
        assertEquals(0, effectiveMissionRewardXp(manual = true, remoteRewardXp = 30))
        assertEquals(50, effectiveMissionRewardXp(manual = false, remoteRewardXp = 50))
        assertEquals(0, MissionCatalog.bundled.first { it.id == "SOCIAL_FREE" }.rewardXp)
        assertEquals(0, MissionCatalog.bundled.first { it.id == "SHORT_BREAK" }.rewardXp)
    }
}
