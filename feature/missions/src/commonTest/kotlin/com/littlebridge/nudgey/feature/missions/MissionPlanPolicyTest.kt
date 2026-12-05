package com.littlebridge.nudgey.feature.missions

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MissionPlanPolicyTest {

    @Test
    fun `daily plan requires the planned minutes`() {
        assertTrue(qualifiesForDailyPlan(sessionMinutes = 10, planMinutes = 10))
        assertTrue(qualifiesForDailyPlan(sessionMinutes = 25, planMinutes = 15))
        assertFalse(qualifiesForDailyPlan(sessionMinutes = 10, planMinutes = 25))
    }

    @Test
    fun `zero plan falls back to one minute`() {
        assertTrue(qualifiesForDailyPlan(sessionMinutes = 1, planMinutes = 0))
    }

    @Test
    fun `a claimed focus mission is only complete when the current plan is met`() {
        assertTrue(isDailyPlanMissionComplete(claimed = true, hasPlanSession = true))
        assertFalse(isDailyPlanMissionComplete(claimed = true, hasPlanSession = false))
        assertFalse(isDailyPlanMissionComplete(claimed = false, hasPlanSession = true))
    }
}
