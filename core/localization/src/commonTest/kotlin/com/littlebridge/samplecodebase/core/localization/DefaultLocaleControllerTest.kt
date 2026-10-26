package com.littlebridge.samplecodebase.core.localization

import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultLocaleControllerTest {

    @Test
    fun defaultsToSystemWhenNothingIsStored() {
        val controller = DefaultLocaleController(FakeStore())
        assertEquals(null, controller.current.value.tag)
    }

    @Test
    fun restoresStoredLanguage() {
        val controller = DefaultLocaleController(FakeStore(stored = "hi"))
        assertEquals("hi", controller.current.value.tag)
    }

    @Test
    fun fallsBackToSystemForUnknownStoredTag() {
        val controller = DefaultLocaleController(FakeStore(stored = "xx"))
        assertEquals(null, controller.current.value.tag)
    }

    @Test
    fun selectingALanguagePersistsAndUpdatesState() {
        val store = FakeStore()
        val controller = DefaultLocaleController(store)
        val hindi = supportedLanguages.first { it.tag == "hi" }

        controller.setLanguage(hindi)

        assertEquals("hi", controller.current.value.tag)
        assertEquals("hi", store.stored)
    }

    @Test
    fun selectingSystemClearsStoredLanguage() {
        val store = FakeStore(stored = "es")
        val controller = DefaultLocaleController(store)
        val system = supportedLanguages.first { it.tag == null }

        controller.setLanguage(system)

        assertEquals(null, controller.current.value.tag)
        assertEquals(null, store.stored)
    }

    private class FakeStore(var stored: String? = null) : LanguageStore {
        override fun load(): String? = stored
        override fun save(tag: String?) { stored = tag }
    }
}
