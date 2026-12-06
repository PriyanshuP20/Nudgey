package com.littlebridge.nudgey.feature.missions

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
