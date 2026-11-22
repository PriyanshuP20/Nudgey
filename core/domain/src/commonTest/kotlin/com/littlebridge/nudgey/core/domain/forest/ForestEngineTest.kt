package com.littlebridge.nudgey.core.domain.forest

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ForestEngineTest {

    @Test
    fun `dual thresholds advance stages and require both gates`() {
        var state = ForestState()
        state = apply(state, event("s1", minutes = 25))
        state = apply(state, event("s2", minutes = 25))
        assertEquals(ForestStage.SPROUT, state.active.stage)
        assertEquals(2, state.bankSessions)
        assertEquals(3_000, state.bankSeconds)

        state = apply(state, event("s3", minutes = 25))
        state = apply(state, event("s4", minutes = 25))
        state = apply(state, event("s5", minutes = 25))
        assertEquals(ForestStage.SAPLING, state.active.stage)

        // Ten sessions of five minutes reach the session gate but only 50 min.
        var short = ForestState()
        repeat(10) { index -> short = apply(short, event("short-$index", minutes = 5)) }
        assertEquals(10, short.bankSessions)
        assertEquals(3_000, short.bankSeconds)
        assertEquals(ForestStage.SPROUT, short.active.stage)
    }

    @Test
    fun `one long session cannot skip the session gate`() {
        val state = apply(ForestState(), event("long", minutes = 480))
        assertEquals(1, state.bankSessions)
        assertEquals(28_800, state.bankSeconds)
        assertEquals(ForestStage.SEED, state.active.stage)
        assertEquals(0, state.treeCount)
    }

    @Test
    fun `completed tree is archived and the next species starts`() {
        var state = ForestState()
        repeat(20) { index -> state = apply(state, event("session-$index", minutes = 30)) }
        assertEquals(1, state.treeCount)
        assertEquals(ForestSpecies.OAK, state.completed.single().species)
        assertEquals(0, state.bankSessions)
        assertEquals(6_000, state.bankSeconds)
        assertEquals(ForestSpecies.PINE, state.active.species)
        assertEquals(1, state.active.index)
        assertEquals(0, state.active.sessions)
        assertEquals(6_000, state.active.seconds)
    }

    @Test
    fun `surplus credits carry into the next tree`() {
        var state = ForestState()
        repeat(20) { index -> state = apply(state, event("a-$index", minutes = 30)) }
        repeat(20) { index -> state = apply(state, event("b-$index", minutes = 25)) }
        assertEquals(2, state.treeCount)
        assertEquals(0, state.bankSessions)
        assertEquals(6_000, state.bankSeconds)
        assertEquals(40, state.totalSessions)
    }

    @Test
    fun `a large event still needs session credits`() {
        // Build 20 sessions / 500 min of surplus first, then add a large time
        // event; the session bank alone cannot complete two trees.
        var state = ForestState()
        repeat(20) { index -> state = apply(state, event("a-$index", minutes = 5)) }
        state = apply(state, event("big", minutes = 480))
        // 100 min from short sessions + 480 min = 580 min, 21 sessions.
        assertEquals(1, state.treeCount)
        assertEquals(1, state.bankSessions)
        assertEquals(4_800, state.bankSeconds)
    }

    @Test
    fun `100 short sessions complete one tree and retain session credits`() {
        var state = ForestState()
        repeat(100) { index -> state = apply(state, event("s-$index", minutes = 5)) }
        assertEquals(1, state.treeCount)
        assertEquals(ForestSpecies.OAK, state.completed.single().species)
        assertEquals(80, state.bankSessions)
        assertEquals(0, state.bankSeconds)
        assertEquals(ForestStage.SEED, state.active.stage)
        assertEquals(100, state.totalSessions)
    }

    @Test
    fun `sixth tree rotates back to oak`() {
        var state = ForestState()
        repeat(6) { tree ->
            repeat(20) { index -> state = apply(state, event("t$tree-$index", minutes = 25)) }
        }
        assertEquals(6, state.treeCount)
        assertEquals(ForestSpecies.OAK, state.completed[0].species)
        assertEquals(ForestSpecies.OAK, state.completed[5].species)
        assertEquals(ForestSpecies.PINE, state.active.species)
    }

    @Test
    fun `duplicate event is a no-op and conflicting payload is rejected`() {
        val event = event("same", minutes = 25)
        val first = ForestEngine.apply(ForestState(), event)
        val duplicate = ForestEngine.apply(first.state, event)
        assertTrue(duplicate.duplicate)
        assertEquals(first.state, duplicate.state)
        assertFailsWith<ForestSessionConflictException> {
            ForestEngine.apply(first.state, event.copy(focusedSeconds = 60))
        }
    }

    @Test
    fun `short completed sessions add time but no session credit`() {
        val state = apply(ForestState(), event("short", minutes = 4))
        assertEquals(0, state.bankSessions)
        assertEquals(240, state.bankSeconds)
        assertEquals(ForestStage.SEED, state.active.stage)
        assertEquals(0, state.totalSessions)
        assertEquals(240, state.totalSeconds)
    }

    @Test
    fun `rules reject invalid thresholds`() {
        assertFailsWith<IllegalArgumentException> {
            GrowthRules(
                version = 1,
                stages = GrowthRules.V1.stages.dropLast(1),
                minCompletedSeconds = 300,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            GrowthRules(
                version = 1,
                stages = GrowthRules.V1.stages.mapIndexed { index, threshold ->
                    if (index == 2) threshold.copy(seconds = 1) else threshold
                },
                minCompletedSeconds = 300,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            GrowthRules(version = 1, stages = GrowthRules.V1.stages, minCompletedSeconds = 0)
        }
    }

    @Test
    fun `summary exposes the limiting dimension`() {
        val state = apply(ForestState(), event("short", minutes = 5))
        val summary = state.summary()
        assertEquals(1, summary.sessions)
        assertEquals(20, summary.targetSessions)
        assertEquals(300, summary.seconds)
        assertEquals(30_000, summary.targetSeconds)
        assertEquals(0.01f, summary.progress) // time is the limiter at 1/100
        assertEquals(ForestStage.SEED, summary.stage)
        assertEquals(19, summary.remainingSessions)
        assertEquals(29_700, summary.remainingSeconds)
    }

    @Test
    fun `layout positions are stable and unique`() {
        val positions = (0 until 10_000).map { ForestLayout.position(it) }
        assertEquals(10_000, positions.toSet().size)
        assertEquals(positions[42], ForestLayout.position(42))
    }

    @Test
    fun `spatial index matches a brute force query`() {
        val items = (0 until 200).map { ForestLayout.position(it) }
        val index = SpatialIndex(items, point = { it })
        val expected = items.filter { it.x in -500f..800f && it.y in -200f..900f }
        val actual = index.query(-500f, -200f, 800f, 900f)
        assertEquals(expected.toSet(), actual.toSet())
    }

    private fun apply(state: ForestState, event: ForestEvent): ForestState =
        ForestEngine.apply(state, event).state

    private fun event(id: String, minutes: Long, completed: Boolean = true): ForestEvent =
        ForestEvent(
            sessionId = id,
            focusedSeconds = minutes * 60,
            completed = completed,
            endedAtEpochMs = 1_000L + id.hashCode().toLong().let { if (it < 0) -it else it },
        )
}
