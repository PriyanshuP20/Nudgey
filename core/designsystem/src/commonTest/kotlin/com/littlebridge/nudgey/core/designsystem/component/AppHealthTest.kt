package com.littlebridge.nudgey.core.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppHealthTest {

    @Test
    fun `offline outranks the sync warning`() {
        val health = NudgeyAppHealth(
            offline = true,
            syncError = true,
        )

        assertEquals(NudgeyStatusKind.OFFLINE, health.kind)
    }

    @Test
    fun `sync failure shows the sync banner`() {
        assertEquals(
            NudgeyStatusKind.SYNC,
            NudgeyAppHealth(syncError = true).kind,
        )
    }

    @Test
    fun `pending background refreshes raise no banner`() {
        assertNull(NudgeyAppHealth(pendingOperations = 3).kind)
    }

    @Test
    fun `healthy app renders no banner`() {
        assertNull(NudgeyAppHealth().kind)
    }
}
