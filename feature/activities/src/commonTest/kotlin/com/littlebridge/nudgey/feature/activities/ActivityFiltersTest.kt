package com.littlebridge.nudgey.feature.activities

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ActivityFiltersTest {

    private val resolved = ActivityCatalog.activities.map { activity ->
        ResolvedActivity(
            activity = activity,
            title = when (activity.id) {
                "go-for-a-walk" -> "Go for a walk"
                "listen-to-music" -> "Listen to music"
                "stretch" -> "Stretch"
                "journal" -> "Journal"
                "read-a-book" -> "Read a book"
                "cook-something-simple" -> "Cook something simple"
                "tidy-your-space" -> "Tidy your space"
                "do-something-creative" -> "Do a creative activity"
                "call-someone" -> "Call someone you miss"
                else -> "Take a longer walk"
            },
            shortDescription = "A mindful activity",
            categoryLabel = activity.category.name.lowercase(),
            categoryIcon = activity.category.icon,
            activityIcon = activity.icon,
            image = activity.image,
            durationLabel = "${activity.durationMinutes} min",
        )
    }

    @Test
    fun searchMatchesTitle() {
        val result = filterActivities(resolved, "music", null, ActivityDurationFilter.ALL, ActivitySortOrder.POPULAR, emptySet())
        assertEquals(listOf("listen-to-music"), result.map { it.id })
    }

    @Test
    fun categoryAndDurationFiltersCombine() {
        val result = filterActivities(
            resolved,
            "",
            ActivityCategory.MOVE,
            ActivityDurationFilter.FIVE,
            ActivitySortOrder.POPULAR,
            emptySet(),
        )
        assertEquals(listOf("go-for-a-walk"), result.map { it.id })
    }

    @Test
    fun durationFiltersUseInclusiveThresholds() {
        assertEquals(
            listOf("read-a-book", "cook-something-simple", "do-something-creative", "longer-walk"),
            filterActivities(
                resolved,
                "",
                null,
                ActivityDurationFilter.FIFTEEN_PLUS,
                ActivitySortOrder.SHORTEST,
                emptySet(),
            ).map { it.id },
        )
        assertEquals(
            listOf("longer-walk"),
            filterActivities(
                resolved,
                "",
                null,
                ActivityDurationFilter.THIRTY_PLUS,
                ActivitySortOrder.POPULAR,
                emptySet(),
            ).map { it.id },
        )
    }

    @Test
    fun sortOrdersChangeResults() {
        val popular = filterActivities(resolved, "", null, ActivityDurationFilter.ALL, ActivitySortOrder.POPULAR, emptySet())
        val shortest = filterActivities(resolved, "", null, ActivityDurationFilter.ALL, ActivitySortOrder.SHORTEST, emptySet())
        val alphabetical = filterActivities(resolved, "", null, ActivityDurationFilter.ALL, ActivitySortOrder.ALPHABETICAL, emptySet())
        assertEquals("go-for-a-walk", popular.first().id)
        assertTrue(shortest.first().durationMinutes <= shortest.last().durationMinutes)
        assertTrue(alphabetical.map { it.title }.zipWithNext().all { (a, b) -> a.lowercase() <= b.lowercase() })
    }

    @Test
    fun favoritesOnlyFiltersSavedItems() {
        val result = filterActivities(
            resolved,
            "",
            null,
            ActivityDurationFilter.ALL,
            ActivitySortOrder.POPULAR,
            setOf("stretch"),
            favoritesOnly = true,
        )
        assertEquals(listOf("stretch"), result.map { it.id })
    }
}
