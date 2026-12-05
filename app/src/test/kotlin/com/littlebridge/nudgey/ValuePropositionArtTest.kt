package com.littlebridge.nudgey

import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ValuePropositionArtTest {

    @Test
    fun `ocean family uses the ocean pages`() {
        assertEquals(OceanValuePropositionArt, valuePropositionArt(ThemeId.OCEAN))
        assertEquals(OceanValuePropositionArt, valuePropositionArt(ThemeId.OCEAN_LIGHT))
    }

    @Test
    fun `fire uses the ember pages`() {
        assertEquals(FireValuePropositionArt, valuePropositionArt(ThemeId.FIRE))
        assertNotEquals(ForestValuePropositionArt, valuePropositionArt(ThemeId.FIRE))
    }

    @Test
    fun `every other theme keeps the forest pages`() {
        listOf(ThemeId.FOREST, ThemeId.LIGHT, ThemeId.DARK, ThemeId.DARK_PLAIN).forEach { theme ->
            assertEquals(theme.name, ForestValuePropositionArt, valuePropositionArt(theme))
        }
    }

    @Test
    fun `both packs have three distinct pages in page order`() {
        assertEquals(3, ForestValuePropositionArt.size)
        assertEquals(3, OceanValuePropositionArt.size)
        assertEquals(3, FireValuePropositionArt.size)
        assertEquals(ForestValuePropositionArt.size, OceanValuePropositionArt.size)
        assertNotEquals(ForestValuePropositionArt, OceanValuePropositionArt)
        assertNotEquals(ForestValuePropositionArt, FireValuePropositionArt)
        assertNotEquals(OceanValuePropositionArt, FireValuePropositionArt)
        assertEquals(3, ForestValuePropositionArt.toSet().size)
        assertEquals(3, OceanValuePropositionArt.toSet().size)
        assertEquals(3, FireValuePropositionArt.toSet().size)
    }
}
