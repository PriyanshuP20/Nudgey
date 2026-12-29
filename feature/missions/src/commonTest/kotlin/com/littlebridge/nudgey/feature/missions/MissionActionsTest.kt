package com.littlebridge.nudgey.feature.missions

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MissionActionsTest {

    @Test
    fun focusIsFeaturedBeforeResetHabits() {
        val focus = mission(MissionId.FOCUS_25, sortKey = 1)
        val breakHabit = mission(MissionId.SHORT_BREAK, sortKey = 2, manual = true)
        assertEquals(focus.id, featuredDailyMission(listOf(breakHabit, focus))?.id)
    }

    @Test
    fun confirmableHabitIsFeaturedFirst() {
        val focus = mission(MissionId.FOCUS_25, sortKey = 1)
        val breakHabit = mission(MissionId.SHORT_BREAK, sortKey = 2, manual = true, canConfirm = true)
        assertEquals(breakHabit.id, featuredDailyMission(listOf(focus, breakHabit))?.id)
    }

    @Test
    fun completedMissionIsNeverFeatured() {
        val completed = mission(MissionId.FOCUS_25, sortKey = 1, completed = true)
        val pending = mission(MissionId.SOCIAL_FREE, sortKey = 3, manual = true)
        assertEquals(pending.id, featuredDailyMission(listOf(completed, pending))?.id)
    }

    @Test
    fun allCompletedHasNoFeaturedMission() {
        val missions = listOf(
            mission(MissionId.FOCUS_25, sortKey = 1, completed = true),
            mission(MissionId.SHORT_BREAK, sortKey = 2, manual = true, completed = true),
        )
        assertNull(featuredDailyMission(missions))
    }

    @Test
    fun remainingRowsExcludeTheFeaturedMission() {
        val focus = mission(MissionId.FOCUS_25, sortKey = 1)
        val breakHabit = mission(MissionId.SHORT_BREAK, sortKey = 2, manual = true)
        val remaining = remainingDailyMissions(listOf(focus, breakHabit), focus)
        assertEquals(listOf(breakHabit.id), remaining.map { it.id })
    }

    @Test
    fun knownMissionTypesResolveToTheirRealAction() {
        assertIs<MissionAction.StartFocus>(
            missionActionSet(mission(MissionId.FOCUS_25)).primary,
        )
        assertIs<MissionAction.StartBreak>(
            missionActionSet(mission(MissionId.SHORT_BREAK, manual = true)).primary,
        )
        assertIs<MissionAction.OpenAppLimits>(
            missionActionSet(mission(MissionId.SOCIAL_FREE, manual = true)).primary,
        )
        assertIs<MissionAction.StartFocus>(
            missionActionSet(mission(MissionId.WEEKLY_FOCUS_TIME)).primary,
        )
        assertIs<MissionAction.StartFocus>(
            missionActionSet(mission(MissionId.SEVEN_DAY_CHALLENGE)).primary,
        )
    }

    @Test
    fun manualHabitOnlyShowsConfirmWhenEligible() {
        val ineligible = missionActionSet(
            mission(MissionId.SHORT_BREAK, manual = true, canConfirm = false),
        )
        assertNull(ineligible.confirm)

        val eligible = missionActionSet(
            mission(MissionId.SHORT_BREAK, manual = true, canConfirm = true),
        )
        assertIs<MissionAction.Confirm>(eligible.confirm)
        assertIs<MissionAction.StartBreak>(eligible.primary)
    }

    @Test
    fun serverOnlyManualMissionConfirmsInsteadOfStartingFocus() {
        val action = missionActionSet(
            MissionDefinition(
                id = "DRINK_WATER",
                rule = null,
                period = MissionPeriod.DAILY,
                target = 1,
                rewardXp = 0,
                manual = true,
                sortKey = 9,
            ).progress(canConfirm = true),
        )
        assertIs<MissionAction.Confirm>(action.primary)
    }

    @Test
    fun ineligibleServerOnlyManualMissionIsUnavailable() {
        val action = missionActionSet(
            MissionDefinition(
                id = "CHECK_IN",
                rule = null,
                period = MissionPeriod.DAILY,
                target = 1,
                rewardXp = 0,
                manual = true,
                sortKey = 10,
            ).progress(canConfirm = false),
        )
        assertIs<MissionAction.Unavailable>(action.primary)
    }

    @Test
    fun completedMissionHasNoAction() {
        val action = missionActionSet(mission(MissionId.FOCUS_25, completed = true))
        assertIs<MissionAction.Completed>(action.primary)
        assertNull(action.confirm)
    }

    @Test
    fun weeklyFocusPresenceUsesRealCompletedDays() {
        val sessions = listOf(
            CompletedFocusSession(
                id = "mon",
                durationMillis = 25 * 60_000L,
                startedAtEpochMillis = 0,
                completedAtEpochMillis = 0,
                completedEpochDay = 100,
            ),
            CompletedFocusSession(
                id = "sun",
                durationMillis = 25 * 60_000L,
                startedAtEpochMillis = 0,
                completedAtEpochMillis = 0,
                completedEpochDay = 106,
            ),
            CompletedFocusSession(
                id = "next-week",
                durationMillis = 25 * 60_000L,
                startedAtEpochMillis = 0,
                completedAtEpochMillis = 0,
                completedEpochDay = 107,
            ),
        )
        val days = weeklyFocusDayPresence(sessions, weekStartEpochDay = 100)
        assertEquals(listOf(true, false, false, false, false, false, true), days)
    }

    @Test
    fun nextWeeklyMissionIsTheClosestIncompleteOne() {
        val sessions = MissionProgress(
            definition = MissionCatalog.bundled.first { it.rule == MissionId.WEEKLY_SESSIONS },
            current = 1,
            completed = false,
            canConfirm = false,
        )
        val streak = MissionProgress(
            definition = MissionCatalog.bundled.first { it.rule == MissionId.WEEKLY_STREAK },
            current = 2,
            completed = false,
            canConfirm = false,
        )
        assertEquals(streak.id, nextWeeklyMission(listOf(sessions, streak))?.id)
        assertNull(nextWeeklyMission(listOf(streak.copy(completed = true))))
    }

    @Test
    fun dailyXpUsesActualCompletedRewards() {
        val missions = listOf(
            mission(MissionId.FOCUS_25, sortKey = 1, completed = true),
            mission(MissionId.SHORT_BREAK, sortKey = 2, manual = true, completed = true),
            mission(MissionId.SOCIAL_FREE, sortKey = 3, manual = true),
        )
        assertEquals(50, dailyMissionXp(missions))
    }

    @Test
    fun featuredIsStableForEqualPriorityMissions() {
        val first = mission(MissionId.SHORT_BREAK, sortKey = 2, manual = true)
        val second = mission(MissionId.SOCIAL_FREE, sortKey = 3, manual = true)
        val featured = featuredDailyMission(listOf(second, first))
        assertTrue(featured?.id == first.id)
    }

    private fun mission(
        rule: MissionId,
        sortKey: Int = rule.ordinal + 1,
        manual: Boolean = rule.manual,
        completed: Boolean = false,
        canConfirm: Boolean = false,
    ): MissionProgress = MissionDefinition(
        id = rule.name,
        rule = rule,
        period = rule.period,
        target = rule.target,
        rewardXp = rule.rewardXp,
        manual = manual,
        sortKey = sortKey,
    ).progress(completed = completed, canConfirm = canConfirm)

    private fun MissionDefinition.progress(
        completed: Boolean = false,
        canConfirm: Boolean = false,
    ): MissionProgress = MissionProgress(
        definition = this,
        current = if (completed) target else 0,
        completed = completed,
        canConfirm = canConfirm,
    )
}
