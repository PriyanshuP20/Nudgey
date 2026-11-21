package com.littlebridge.nudgey.navigation

import com.littlebridge.nudgey.feature.focus.FocusPhase
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackBehaviorTest {

    @Test
    fun `live focus sessions ask before leaving`() {
        assertTrue(shouldInterceptFocusBack(FocusPhase.RUNNING))
        assertTrue(shouldInterceptFocusBack(FocusPhase.PAUSED))
        assertTrue(shouldInterceptFocusBack(FocusPhase.BREAK))
    }

    @Test
    fun `idle and finished focus screens use predictive back`() {
        assertFalse(shouldInterceptFocusBack(FocusPhase.READY))
        assertFalse(shouldInterceptFocusBack(FocusPhase.COMPLETING))
        assertFalse(shouldInterceptFocusBack(FocusPhase.COMPLETED))
        assertFalse(shouldInterceptFocusBack(FocusPhase.ERROR))
    }
}
