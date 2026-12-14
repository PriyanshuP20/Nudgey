package com.littlebridge.nudgey.world

import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldStateProducerTest {

    @Test
    fun `worldStateFor clamps negatives and passes values through`() {
        val s = worldStateFor(
            sessionsToday = -1,
            sessionsThisWeek = 2,
            streakDays = 7,
            stageOrdinal = 3,
            themeId = ThemeId.FOREST,
        )
        assertEquals(0, s.sessionsToday)
        assertEquals(2, s.sessionsThisWeek)
        assertEquals(7, s.streakDays)
        assertEquals(3, s.stageOrdinal)
        assertEquals(ThemeId.FOREST, s.themeId)
        assertTrue(s.presence > 0f)
    }

    @Test
    fun `worldStateFor with all-zero inputs is the empty world`() {
        assertEquals(0f, worldStateFor(0, 0, 0, null, null).presence)
    }

    @Test
    fun `worldStateFor clamps every negative counter to zero`() {
        val s = worldStateFor(
            sessionsToday = -1,
            sessionsThisWeek = -3,
            streakDays = -2,
            stageOrdinal = -1,
            themeId = null,
        )
        assertEquals(0, s.sessionsToday)
        assertEquals(0, s.sessionsThisWeek)
        assertEquals(0, s.streakDays)
        assertEquals(0, s.stageOrdinal)
        assertNull(s.themeId)
        assertEquals(0f, s.presence)
    }

    @Test
    fun `ecosystemStageOrdinal follows the Progress twenty-session levels`() {
        // Mirrors ProgressViewModel: 20 sessions per level, a completed level
        // stays on screen at 20/20 until the next session, levels map
        // <=1 SEEDLING, 2 GROWING, 3 FLOURISHING, 4 BLOOMING, >=5 ROOTED.
        assertEquals(0, ecosystemStageOrdinal(0))
        assertEquals(0, ecosystemStageOrdinal(1))
        assertEquals(0, ecosystemStageOrdinal(20))
        assertEquals(1, ecosystemStageOrdinal(21))
        assertEquals(1, ecosystemStageOrdinal(40))
        assertEquals(2, ecosystemStageOrdinal(41))
        assertEquals(2, ecosystemStageOrdinal(60))
        assertEquals(3, ecosystemStageOrdinal(61))
        assertEquals(3, ecosystemStageOrdinal(80))
        assertEquals(4, ecosystemStageOrdinal(81))
        assertEquals(4, ecosystemStageOrdinal(500))
        assertEquals(0, ecosystemStageOrdinal(-5))
    }
}
