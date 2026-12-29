package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomelandPagerTest {
    @Test fun `homeland pages lead with the living worlds`() {
        val pages = homelandPages()
        assertEquals(ThemeId.FOREST, pages.first())
        assertTrue(pages.contains(ThemeId.OCEAN))
        assertEquals(pages.size, pages.toSet().size) // no duplicates
    }

    @Test fun `living worlds come before the neutral themes and retired themes are hidden`() {
        val pages = homelandPages()
        // Ocean Light and Charcoal are retired from the picker.
        assertEquals(
            listOf(ThemeId.FOREST, ThemeId.OCEAN, ThemeId.FIRE, ThemeId.LIGHT, ThemeId.DARK_PLAIN),
            pages,
        )
        assertTrue(ThemeId.OCEAN_LIGHT !in pages)
        assertTrue(ThemeId.DARK !in pages)

        val neutral = listOf(ThemeId.LIGHT, ThemeId.DARK_PLAIN)
        val lastLivingIndex = listOf(ThemeId.FOREST, ThemeId.OCEAN, ThemeId.FIRE)
            .maxOf { pages.indexOf(it) }
        neutral.forEach { theme ->
            assertTrue(
                lastLivingIndex < pages.indexOf(theme),
                "expected $theme after the living worlds in $pages",
            )
        }
    }
}

class PassportRingTest {
    @Test fun `passport ring follows current streak over best streak`() {
        assertEquals(0f, passportRingFraction(streakDays = 0, bestStreakDays = 0))
        assertEquals(0.5f, passportRingFraction(streakDays = 3, bestStreakDays = 6))
        assertEquals(1f, passportRingFraction(streakDays = 6, bestStreakDays = 6))
    }

    @Test fun `passport ring is clamped to a full circle`() {
        assertEquals(1f, passportRingFraction(streakDays = 9, bestStreakDays = 6))
        assertEquals(0f, passportRingFraction(streakDays = -1, bestStreakDays = 6))
        assertEquals(0f, passportRingFraction(streakDays = 3, bestStreakDays = 0))
    }
}
