package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class ProgressEcosystemTest {

    @Test
    fun `next stage follows the existing five-stage order`() {
        assertEquals(ProgressTreeStage.GROWING, nextEcosystemStage(ProgressTreeStage.SEEDLING))
        assertEquals(ProgressTreeStage.FLOURISHING, nextEcosystemStage(ProgressTreeStage.GROWING))
        assertEquals(ProgressTreeStage.BLOOMING, nextEcosystemStage(ProgressTreeStage.FLOURISHING))
        assertEquals(ProgressTreeStage.ROOTED, nextEcosystemStage(ProgressTreeStage.BLOOMING))
        assertNull(nextEcosystemStage(ProgressTreeStage.ROOTED))
    }

    @Test
    fun `remaining sessions never goes negative`() {
        assertEquals(5, sessionsUntilNextStage(sessions = 15, target = 20))
        assertEquals(0, sessionsUntilNextStage(sessions = 20, target = 20))
        assertEquals(0, sessionsUntilNextStage(sessions = 24, target = 20))
    }

    @Test
    fun `only a genuinely higher stage is celebrated`() {
        assertNull(newlyEarnedEcosystemStage(lastCelebrated = null, current = 3))
        assertNull(newlyEarnedEcosystemStage(lastCelebrated = 2, current = 2))
        assertNull(newlyEarnedEcosystemStage(lastCelebrated = 3, current = 2))
        assertEquals(3, newlyEarnedEcosystemStage(lastCelebrated = 2, current = 3))
        assertEquals(4, newlyEarnedEcosystemStage(lastCelebrated = 1, current = 4))
    }

    @Test
    fun `the ocean final stage is distinct from the turtle stage`() {
        assertNotEquals(
            ecosystemStageDescriptionRes(EcosystemVariant.REEF, ProgressTreeStage.BLOOMING),
            ecosystemStageDescriptionRes(EcosystemVariant.REEF, ProgressTreeStage.ROOTED),
        )
    }

    @Test
    fun `weekly reflection uses real sessions, days and minutes`() {
        val current = listOf(session(100, 25), session(101, 15), session(101, 10))
        val previous = listOf(session(93, 20), session(94, 20))
        val reflection = weeklyReflectionFor(current, previous)
        assertEquals(3, reflection?.sessions)
        assertEquals(2, reflection?.activeDays)
        assertEquals(50, reflection?.focusMinutes)
        assertEquals(2, reflection?.previousSessions)
    }

    @Test
    fun `weekly reflection is absent for a new week with no sessions`() {
        assertNull(weeklyReflectionFor(emptyList(), emptyList()))
    }

    @Test
    fun `only forest and ocean opt into the living ecosystem`() {
        assertEquals(EcosystemVariant.GROVE, ecosystemVariantFor(ThemeId.FOREST))
        assertEquals(EcosystemVariant.REEF, ecosystemVariantFor(ThemeId.OCEAN))
        assertEquals(EcosystemVariant.REEF, ecosystemVariantFor(ThemeId.OCEAN_LIGHT))
        assertNull(ecosystemVariantFor(ThemeId.FIRE))
        assertNull(ecosystemVariantFor(ThemeId.LIGHT))
    }

    private fun session(day: Long, minutes: Int) = CompletedFocusSession(
        id = "s-$day-$minutes",
        durationMillis = minutes * 60_000L,
        startedAtEpochMillis = 0,
        completedAtEpochMillis = 0,
        completedEpochDay = day,
    )
}
