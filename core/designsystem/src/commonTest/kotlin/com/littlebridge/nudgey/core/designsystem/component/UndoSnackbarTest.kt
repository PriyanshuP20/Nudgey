package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.material3.SnackbarDuration
import kotlin.test.Test
import kotlin.test.assertEquals

class UndoSnackbarTest {

    @Test
    fun `standard undo uses the single long timeout`() {
        assertEquals(SnackbarDuration.Long, nudgeyUndoDuration(screenReaderActive = false))
    }

    @Test
    fun `screen reader pauses the timeout until dismissed`() {
        assertEquals(SnackbarDuration.Indefinite, nudgeyUndoDuration(screenReaderActive = true))
    }
}
