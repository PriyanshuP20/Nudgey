package com.littlebridge.nudgey.feature.activities

import kotlin.test.Test
import kotlin.test.assertEquals

class ActivityFiltersEnergyTest {

    private fun resolved(id: String, energy: ActivityEnergy): ResolvedActivity {
        val activity = ActivityCatalog.activities.first().copy(id = id, energy = energy)
        return ResolvedActivity(
            activity = activity,
            title = id,
            shortDescription = "A mindful activity",
            categoryLabel = "move",
            categoryIcon = activity.category.icon,
            activityIcon = activity.icon,
            image = activity.image,
            durationLabel = "${activity.durationMinutes} min",
        )
    }

    @Test
    fun `energy filter keeps only matching activities`() {
        val activities = listOf(
            resolved("low", energy = ActivityEnergy.LOW),
            resolved("med", energy = ActivityEnergy.MEDIUM),
            resolved("high", energy = ActivityEnergy.HIGH),
        )
        assertEquals(
            listOf("med"),
            filterActivities(activities, "", null, ActivityDurationFilter.ALL, ActivitySortOrder.POPULAR, emptySet(), energy = ActivityEnergy.MEDIUM).map { it.id },
        )
        assertEquals(
            listOf("low"),
            filterActivities(activities, "", null, ActivityDurationFilter.ALL, ActivitySortOrder.POPULAR, emptySet(), energy = ActivityEnergy.LOW).map { it.id },
        )
        assertEquals(
            3,
            filterActivities(activities, "", null, ActivityDurationFilter.ALL, ActivitySortOrder.POPULAR, emptySet(), energy = null).size,
        )
    }
}
