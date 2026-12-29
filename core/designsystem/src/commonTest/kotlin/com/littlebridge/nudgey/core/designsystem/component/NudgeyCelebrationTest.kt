package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import com.littlebridge.nudgey.core.designsystem.motion.worldPresence
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NudgeyCelebrationTest {

    @Test
    fun `every kind has a distinct choreography`() {
        val all = NudgeyCelebrationKind.entries.map(::choreographyFor)
        assertTrue(all.all { it.durationMillis > 0 && it.emberCount > 0 && it.ringGrowth > 0f })
        assertEquals(
            NudgeyCelebrationKind.entries.size,
            all.map { it.durationMillis to it.emberCount }.distinct().size,
        )
    }

    @Test
    fun `focus completion is the most expressive short beat`() {
        val focus = choreographyFor(NudgeyCelebrationKind.FOCUS_COMPLETED)
        val activity = choreographyFor(NudgeyCelebrationKind.ACTIVITY_COMPLETED)
        assertTrue(focus.bloomFraction > activity.bloomFraction)
        assertTrue(focus.emberCount > activity.emberCount)
    }

    @Test
    fun `events are delivered exactly once`() {
        val state = NudgeyCelebrationState(mutableStateOf(null), mutableStateListOf())
        val event = NudgeyCelebrationEvent("focus-session-1", NudgeyCelebrationKind.FOCUS_COMPLETED)
        state.trigger(event)
        assertEquals(event, state.current)
        state.consume(event.id)
        assertNull(state.current)

        state.trigger(event)
        assertNull(state.current)
        assertTrue(state.hasConsumed(event.id))
    }

    @Test
    fun `different events are not collapsed`() {
        val state = NudgeyCelebrationState(mutableStateOf(null), mutableStateListOf())
        val first = NudgeyCelebrationEvent("mission-a", NudgeyCelebrationKind.MISSION_REWARD)
        val second = NudgeyCelebrationEvent("mission-b", NudgeyCelebrationKind.MISSION_REWARD)
        state.trigger(first)
        state.consume(first.id)
        state.trigger(second)
        assertEquals(second, state.current)
    }

    @Test
    fun `consuming a stale id does not clear a newer event`() {
        val state = NudgeyCelebrationState(mutableStateOf(null), mutableStateListOf())
        val first = NudgeyCelebrationEvent("a", NudgeyCelebrationKind.ACTIVITY_COMPLETED)
        val second = NudgeyCelebrationEvent("b", NudgeyCelebrationKind.ACTIVITY_COMPLETED)
        state.trigger(first)
        state.consume(first.id)
        state.trigger(second)
        state.consume(first.id)
        assertEquals(second, state.current)
    }

    @Test
    fun `reward choreography never carries reward mutation`() {
        // The choreography is pure presentation data: no reward amount, XP or
        // level field exists that animation code could write back.
        val choreography = choreographyFor(NudgeyCelebrationKind.MISSION_REWARD)
        assertEquals(NudgeyCelebrationChoreography::class, choreography::class)
        assertFalse(choreography.toString().contains("xp="))
    }

    @Test
    fun `world presence is bounded and grows with real progress`() {
        assertEquals(0f, worldPresence(0, 0, null))
        val mid = worldPresence(sessionsToday = 2, streakDays = 7, stageOrdinal = 2)
        val full = worldPresence(sessionsToday = 3, streakDays = 30, stageOrdinal = 5)
        assertTrue(mid in 0f..1f && full in 0f..1f)
        assertTrue(mid < full)
        assertEquals(1f, full)
        assertEquals(full, worldPresence(sessionsToday = 99, streakDays = 999, stageOrdinal = 99))
    }
}
