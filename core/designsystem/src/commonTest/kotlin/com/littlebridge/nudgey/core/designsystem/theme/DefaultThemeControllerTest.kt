package com.littlebridge.nudgey.core.designsystem.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultThemeControllerTest {

    @Test
    fun freshInstallDefaultsToForest() {
        assertEquals(ThemeChoice.FOREST, DefaultThemeController(FakeStore()).choice.value)
    }

    @Test
    fun restoresStoredChoice() {
        assertEquals(ThemeChoice.WHITE, DefaultThemeController(FakeStore("WHITE")).choice.value)
        assertEquals(ThemeChoice.OCEAN, DefaultThemeController(FakeStore("OCEAN")).choice.value)
        assertEquals(ThemeChoice.DARK, DefaultThemeController(FakeStore("DARK")).choice.value)
        assertEquals(ThemeChoice.SYSTEM, DefaultThemeController(FakeStore("SYSTEM")).choice.value)
    }

    @Test
    fun legacyLightStoredMigratesToWhite() {
        assertEquals(ThemeChoice.WHITE, DefaultThemeController(FakeStore("LIGHT")).choice.value)
    }

    @Test
    fun unknownStoredChoiceFallsBackToForest() {
        assertEquals(ThemeChoice.FOREST, DefaultThemeController(FakeStore("SEPIA")).choice.value)
    }

    @Test
    fun setChoicePersistsAndUpdates() {
        val store = FakeStore()
        val controller = DefaultThemeController(store)

        controller.setChoice(ThemeChoice.DARK)

        assertEquals(ThemeChoice.DARK, controller.choice.value)
        assertEquals("DARK", store.stored)
    }

    @Test
    fun systemChoiceFollowsOsDarkMode() {
        assertEquals(ThemeId.DARK, ThemeChoice.SYSTEM.resolve(systemDark = true))
        assertEquals(ThemeId.WHITE, ThemeChoice.SYSTEM.resolve(systemDark = false))
    }

    @Test
    fun explicitChoicesIgnoreOsDarkMode() {
        assertEquals(ThemeId.FOREST, ThemeChoice.FOREST.resolve(systemDark = false))
        assertEquals(ThemeId.FOREST, ThemeChoice.FOREST.resolve(systemDark = true))
        assertEquals(ThemeId.OCEAN, ThemeChoice.OCEAN.resolve(systemDark = false))
        assertEquals(ThemeId.OCEAN, ThemeChoice.OCEAN.resolve(systemDark = true))
        assertEquals(ThemeId.DARK, ThemeChoice.DARK.resolve(systemDark = false))
        assertEquals(ThemeId.WHITE, ThemeChoice.WHITE.resolve(systemDark = true))
    }

    @Test
    fun everyThemeResolvesToABundleWithMatchingIdentity() {
        ThemeId.entries.forEach { id ->
            val bundle = NudgeyThemeBundles.of(id)
            assertEquals(id, bundle.id)
        }
        assertEquals(true, NudgeyThemeBundles.of(ThemeId.FOREST).isDark)
        assertEquals(true, NudgeyThemeBundles.of(ThemeId.OCEAN).isDark)
        assertEquals(false, NudgeyThemeBundles.of(ThemeId.WHITE).isDark)
        assertEquals(true, NudgeyThemeBundles.of(ThemeId.DARK).isDark)
    }

    @Test
    fun oceanLightSharesTheOceanIdentity() {
        assertTrue(ThemeId.OCEAN.isOcean)
        assertTrue(ThemeId.WHITE.isOcean)
        assertFalse(ThemeId.FOREST.isOcean)
        assertFalse(ThemeId.DARK.isOcean)

        val oceanLight = NudgeyThemeBundles.of(ThemeId.WHITE)
        assertEquals(OCEAN_LIGHT_PALETTE, oceanLight.palette)
        assertEquals(OCEAN_COPY, oceanLight.copy)
        assertFalse(oceanLight.isDark)
    }

    private class FakeStore(var stored: String? = null) : ThemeStore {
        override fun load(): String? = stored
        override fun save(mode: String?) { stored = mode }
    }
}
