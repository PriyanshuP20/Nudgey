package com.littlebridge.nudgey.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateGateTest {
    @Test
    fun `pads missing segments with zero`() {
        assertEquals(0, compareVersions("1.0", "1.0.0"))
        assertEquals(0, compareVersions("1.0.0", "1.0"))
        assertTrue(compareVersions("1.0", "1.0.1") < 0)
        assertTrue(compareVersions("1.2", "1.10") < 0)
    }

    @Test
    fun `non-numeric segments are treated as zero`() {
        assertEquals(0, compareVersions("1.x.0", "1.0.0"))
    }

    @Test
    fun `newer versions compare greater`() {
        assertTrue(compareVersions("2.0.0", "1.9.9") > 0)
        assertTrue(compareVersions("1.0.10", "1.0.9") > 0)
    }
}
