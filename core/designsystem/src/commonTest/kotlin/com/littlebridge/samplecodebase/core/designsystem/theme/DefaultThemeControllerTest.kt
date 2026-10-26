package com.littlebridge.samplecodebase.core.designsystem.theme

import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultThemeControllerTest {

    @Test
    fun defaultsToSystem() {
        assertEquals(ThemeMode.SYSTEM, DefaultThemeController(FakeStore()).mode.value)
    }

    @Test
    fun restoresStoredMode() {
        assertEquals(ThemeMode.DARK, DefaultThemeController(FakeStore("DARK")).mode.value)
    }

    @Test
    fun unknownStoredModeFallsBackToSystem() {
        assertEquals(ThemeMode.SYSTEM, DefaultThemeController(FakeStore("SEPIA")).mode.value)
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
