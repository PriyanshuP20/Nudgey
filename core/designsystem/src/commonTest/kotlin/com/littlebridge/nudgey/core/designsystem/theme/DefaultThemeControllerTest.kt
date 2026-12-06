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
        assertEquals(ThemeChoice.OCEAN_LIGHT, DefaultThemeController(FakeStore("OCEAN_LIGHT")).choice.value)
        assertEquals(ThemeChoice.OCEAN_LIGHT, DefaultThemeController(FakeStore("WHITE")).choice.value)
        assertEquals(ThemeChoice.LIGHT, DefaultThemeController(FakeStore("LIGHT")).choice.value)
        assertEquals(ThemeChoice.OCEAN, DefaultThemeController(FakeStore("OCEAN")).choice.value)
        assertEquals(ThemeChoice.DARK, DefaultThemeController(FakeStore("DARK")).choice.value)
        assertEquals(ThemeChoice.DARK_PLAIN, DefaultThemeController(FakeStore("DARK_PLAIN")).choice.value)
        assertEquals(ThemeChoice.SYSTEM, DefaultThemeController(FakeStore("SYSTEM")).choice.value)
    }

    @Test
    fun legacyLightStoredMigratesToSimpleLight() {
        assertEquals(ThemeChoice.LIGHT, DefaultThemeController(FakeStore("LIGHT")).choice.value)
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
        assertEquals(ThemeId.DARK_PLAIN, ThemeChoice.SYSTEM.resolve(systemDark = true))
        assertEquals(ThemeId.LIGHT, ThemeChoice.SYSTEM.resolve(systemDark = false))
    }

    @Test
    fun explicitChoicesIgnoreOsDarkMode() {
        assertEquals(ThemeId.FOREST, ThemeChoice.FOREST.resolve(systemDark = false))
        assertEquals(ThemeId.FOREST, ThemeChoice.FOREST.resolve(systemDark = true))
        assertEquals(ThemeId.OCEAN, ThemeChoice.OCEAN.resolve(systemDark = false))
        assertEquals(ThemeId.OCEAN, ThemeChoice.OCEAN.resolve(systemDark = true))
        assertEquals(ThemeId.OCEAN_LIGHT, ThemeChoice.OCEAN_LIGHT.resolve(systemDark = false))
        assertEquals(ThemeId.OCEAN_LIGHT, ThemeChoice.OCEAN_LIGHT.resolve(systemDark = true))
        assertEquals(ThemeId.LIGHT, ThemeChoice.LIGHT.resolve(systemDark = false))
        assertEquals(ThemeId.LIGHT, ThemeChoice.LIGHT.resolve(systemDark = true))
        assertEquals(ThemeId.DARK, ThemeChoice.DARK.resolve(systemDark = false))
        assertEquals(ThemeId.DARK_PLAIN, ThemeChoice.DARK_PLAIN.resolve(systemDark = false))
        assertEquals(ThemeId.DARK_PLAIN, ThemeChoice.DARK_PLAIN.resolve(systemDark = true))
    }

    @Test
    fun everyThemeResolvesToABundleWithMatchingIdentity() {
        ThemeId.entries.forEach { id ->
            val bundle = NudgeyThemeBundles.of(id)
            assertEquals(id, bundle.id)
        }
        assertEquals(true, NudgeyThemeBundles.of(ThemeId.FOREST).isDark)
        assertEquals(true, NudgeyThemeBundles.of(ThemeId.FIRE).isDark)
        assertEquals(true, NudgeyThemeBundles.of(ThemeId.OCEAN).isDark)
        assertEquals(false, NudgeyThemeBundles.of(ThemeId.OCEAN_LIGHT).isDark)
        assertEquals(false, NudgeyThemeBundles.of(ThemeId.LIGHT).isDark)
        assertEquals(true, NudgeyThemeBundles.of(ThemeId.DARK).isDark)
        assertEquals(true, NudgeyThemeBundles.of(ThemeId.DARK_PLAIN).isDark)
    }

    @Test
    fun fireRestoresFromStorage() {
        assertEquals(ThemeChoice.FIRE, DefaultThemeController(FakeStore("FIRE")).choice.value)
        assertEquals(ThemeChoice.FIRE, DefaultThemeController(FakeStore("EMBER")).choice.value)
    }

    @Test
    fun fireResolvesToFireBundle() {
        assertEquals(ThemeId.FIRE, ThemeChoice.FIRE.resolve(systemDark = false))
        assertEquals(ThemeId.FIRE, ThemeChoice.FIRE.resolve(systemDark = true))

        val fire = NudgeyThemeBundles.of(ThemeId.FIRE)
        assertEquals(ThemeId.FIRE, fire.id)
        assertEquals(true, fire.isDark)
        assertEquals(FIRE_PALETTE, fire.palette)
        assertEquals(FIRE_COPY, fire.copy)
    }

    @Test
    fun fireIsIdentityNotOceanOrNeutral() {
        assertTrue(ThemeId.FIRE.isFire)
        assertFalse(ThemeId.FIRE.isOcean)
        assertFalse(ThemeId.FIRE.isNeutral)
        assertFalse(ThemeId.FIRE.isForest)
        assertFalse(ThemeId.FOREST.isFire)
        assertFalse(ThemeId.OCEAN.isFire)
        assertFalse(ThemeId.LIGHT.isFire)
    }

    @Test
    fun oceanLightSharesTheOceanIdentity() {
        assertTrue(ThemeId.OCEAN.isOcean)
        assertTrue(ThemeId.OCEAN_LIGHT.isOcean)
        assertFalse(ThemeId.LIGHT.isOcean)
        assertFalse(ThemeId.FOREST.isOcean)
        assertFalse(ThemeId.DARK.isOcean)
        assertFalse(ThemeId.DARK_PLAIN.isOcean)

        val oceanLight = NudgeyThemeBundles.of(ThemeId.OCEAN_LIGHT)
        assertEquals(OCEAN_LIGHT_PALETTE, oceanLight.palette)
        assertEquals(OCEAN_COPY, oceanLight.copy)
        assertFalse(oceanLight.isDark)

        val light = NudgeyThemeBundles.of(ThemeId.LIGHT)
        assertEquals(LIGHT_PALETTE, light.palette)
        assertEquals(NEUTRAL_COPY, light.copy)
        assertFalse(light.isDark)
    }

    @Test
    fun neutralThemesShareTheNeutralCopyAndArtworkFamily() {
        assertTrue(ThemeId.LIGHT.isNeutral)
        assertTrue(ThemeId.DARK_PLAIN.isNeutral)
        assertFalse(ThemeId.FOREST.isNeutral)
        assertFalse(ThemeId.OCEAN_LIGHT.isNeutral)
        assertFalse(ThemeId.DARK.isNeutral)

        val plainDark = NudgeyThemeBundles.of(ThemeId.DARK_PLAIN)
        assertEquals(DARK_PLAIN_PALETTE, plainDark.palette)
        assertEquals(NEUTRAL_COPY, plainDark.copy)
        assertTrue(plainDark.isDark)
    }

    private class FakeStore(var stored: String? = null) : ThemeStore {
        override fun load(): String? = stored
        override fun save(mode: String?) { stored = mode }
    }
}
