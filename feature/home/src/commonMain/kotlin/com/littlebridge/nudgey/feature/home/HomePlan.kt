package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal

internal data class HomePlan(
    val focusMinutes: Int,
    val orderedActivities: List<FeaturedActivity>,
)

fun plannedFocusMinutes(goal: OnboardingGoal?, fallbackMinutes: Int): Int =
    goal?.let(::firstSessionMinutes) ?: fallbackMinutes

internal fun homePlan(
    goal: OnboardingGoal?,
    fallbackMinutes: Int,
    mood: DailyMood?,
    sessionsToday: Int,
    dailyGoalSessions: Int,
    activities: List<FeaturedActivity>,
): HomePlan {
    if (goal == null) {
        val ordered = if (mood == null) activities else personalizeFeaturedActivities(activities, mood)
        return HomePlan(focusMinutes = fallbackMinutes, orderedActivities = ordered)
    }
    val recommended = recommendToday(
        goal = goal,
        mood = mood,
        sessionsToday = sessionsToday,
        dailyGoalSessions = dailyGoalSessions,
        activities = activities,
    )
    val preferred = recommended.activity
    val base = if (mood == null) activities else personalizeFeaturedActivities(activities, mood)
    val ordered = if (preferred == null) {
        base
    } else {
        listOf(preferred) + base.filterNot { it.id == preferred.id }
    }
    return HomePlan(
        focusMinutes = goalPlanFocusMinutes(goal, mood)
            ?: plannedFocusMinutes(goal, fallbackMinutes),
        orderedActivities = ordered,
    )
}
