package com.littlebridge.nudgey.device

import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class StableDeviceIdTest {

    @Test
    fun `derivation is deterministic and a valid uuid v5`() {
        val first = stableDeviceUuid("abc123")
        assertEquals(first, stableDeviceUuid("abc123"))
        assertEquals(5, UUID.fromString(first).version())
        assertEquals(2, UUID.fromString(first).variant())
    }

    @Test
    fun `different android ids map to different device ids`() {
        assertNotEquals(stableDeviceUuid("abc123"), stableDeviceUuid("abc124"))
    }
}
