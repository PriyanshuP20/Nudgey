package com.littlebridge.nudgey.core.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StateMotifTest {

    @Test
    fun `each shared state maps to its world motif`() {
        assertEquals(StateMotif.MIST, stateMotifFor(StateViewKind.LOADING))
        assertEquals(StateMotif.SEED, stateMotifFor(StateViewKind.EMPTY))
        assertEquals(StateMotif.FROST, stateMotifFor(StateViewKind.ERROR))
        assertEquals(StateMotif.GATE, stateMotifFor(StateViewKind.PERMISSION_DENIED))
    }

    @Test
    fun `every view kind has a motif`() {
        // Exhaustiveness guard: no shared state may render without a motif.
        assertEquals(
            StateViewKind.entries.size,
            StateViewKind.entries.map(::stateMotifFor).distinct().size,
        )
        assertTrue(StateMotif.entries.all { it in StateViewKind.entries.map(::stateMotifFor) })
    }
}
