package com.littlebridge.nudgey.core.designsystem.theme

import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultThemeControllerTest {

    @Test
    fun defaultsToLight() {
        assertEquals(ThemeMode.LIGHT, DefaultThemeController(FakeStore()).mode.value)
    }

    @Test
    fun restoresStoredMode() {
        assertEquals(ThemeMode.DARK, DefaultThemeController(FakeStore("DARK")).mode.value)
    }

    @Test
    fun unknownStoredModeFallsBackToLight() {
        assertEquals(ThemeMode.LIGHT, DefaultThemeController(FakeStore("SEPIA")).mode.value)
    }

    @Test
    fun setModePersistsAndUpdates() {
        val store = FakeStore()
        val controller = DefaultThemeController(store)

        controller.setMode(ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, controller.mode.value)
        assertEquals("LIGHT", store.stored)
    }

    private class FakeStore(var stored: String? = null) : ThemeStore {
        override fun load(): String? = stored
        override fun save(mode: String?) { stored = mode }
    }
}
