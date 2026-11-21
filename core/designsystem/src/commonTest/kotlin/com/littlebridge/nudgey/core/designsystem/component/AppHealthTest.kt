package com.littlebridge.nudgey.core.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppHealthTest {

    @Test
    fun `offline outranks sync and degraded warnings`() {
        val health = NudgeyAppHealth(
            offline = true,
            syncError = true,
            degraded = true,
        )

        assertEquals(NudgeyStatusKind.OFFLINE, health.kind)
    }

    @Test
    fun `sync failure outranks a degraded backend`() {
        val health = NudgeyAppHealth(
            offline = false,
            syncError = true,
            degraded = true,
        )

        assertEquals(NudgeyStatusKind.SYNC, health.kind)
    }

    @Test
    fun `degraded backend shows only after offline and sync clear`() {
        assertEquals(
            NudgeyStatusKind.DEGRADED,
            NudgeyAppHealth(degraded = true).kind,
        )
    }

    @Test
    fun `healthy app renders no banner`() {
        assertNull(NudgeyAppHealth().kind)
    }
}
