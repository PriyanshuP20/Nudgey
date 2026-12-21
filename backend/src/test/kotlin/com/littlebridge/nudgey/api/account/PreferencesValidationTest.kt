package com.littlebridge.nudgey.api.account

import com.littlebridge.nudgey.api.http.ApiException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PreferencesValidationTest {

    @Test
    fun `focus sound accepts every bundled cue`() {
        listOf("FOREST", "RAIN", "OCEAN", "EMBERS", "MUSIC", "TICK_TOCK", "WHITE_NOISE", "VIBRATION", "NONE")
            .forEach { sound ->
                Preferences(focusSound = sound).validate()
            }
    }

    @Test
    fun `focus sound rejects unknown cues`() {
        val failure = assertFailsWith<ApiException> {
            Preferences(focusSound = "CAFE").validate()
        }
        assertEquals("focusSound is invalid", failure.detail)
    }
}
