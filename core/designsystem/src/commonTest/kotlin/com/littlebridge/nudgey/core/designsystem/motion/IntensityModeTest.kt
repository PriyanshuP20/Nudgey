package com.littlebridge.nudgey.core.designsystem.motion

import com.littlebridge.nudgey.core.designsystem.IntensityMode
import com.littlebridge.nudgey.core.designsystem.intensityShowsStreakNumbers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IntensityModeTest {

    @Test fun `calm hides numeric streak intensity`() {
        assertFalse(intensityShowsStreakNumbers(IntensityMode.CALM))
        assertTrue(intensityShowsStreakNumbers(IntensityMode.INTENSE))
    }

    @Test fun `unknown or missing stored value defaults to intense`() {
        assertEquals(IntensityMode.INTENSE, IntensityMode.fromStored(null))
        assertEquals(IntensityMode.INTENSE, IntensityMode.fromStored("INTENSE"))
        assertEquals(IntensityMode.INTENSE, IntensityMode.fromStored("bogus"))
        assertEquals(IntensityMode.CALM, IntensityMode.fromStored("CALM"))
    }
}
