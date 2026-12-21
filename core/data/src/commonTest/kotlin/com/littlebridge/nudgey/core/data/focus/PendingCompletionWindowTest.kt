package com.littlebridge.nudgey.core.data.focus

import kotlin.test.Test
import kotlin.test.assertEquals

class PendingCompletionWindowTest {

    @Test
    fun `cutoff is 24 hours before now`() {
        val now = 1_700_000_000_000L
        assertEquals(now - 86_400_000L, pendingCompletionCutoff(now))
    }

    @Test
    fun `no clock keeps all rows eligible`() {
        assertEquals(Long.MIN_VALUE, pendingCompletionCutoff(null))
    }

    @Test
    fun `window excludes old synced history`() {
        val now = 1_786_000_000_000L
        val cutoff = pendingCompletionCutoff(now)
        // A completion from 18 days ago (a synced historical row) is outside.
        val historical = now - 18L * 86_400_000L
        assertEquals(false, historical >= cutoff)
        // A completion from two minutes ago is still a pending completion.
        val justNow = now - 2L * 60_000L
        assertEquals(true, justNow >= cutoff)
    }
}
