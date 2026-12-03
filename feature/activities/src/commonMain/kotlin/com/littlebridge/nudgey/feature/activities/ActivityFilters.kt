package com.littlebridge.nudgey.feature.activities

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

enum class ActivityDurationFilter(val label: StringResource) {
    ALL(Res.string.activity_duration_all),
    FIVE(Res.string.activity_duration_5),
    TEN(Res.string.activity_duration_10),
    FIFTEEN_PLUS(Res.string.activity_duration_15),
    THIRTY_PLUS(Res.string.activity_duration_30),
}

enum class ActivitySortOrder(val label: StringResource) {
    POPULAR(Res.string.activity_sort_popular),
    SHORTEST(Res.string.activity_sort_shortest),
    LONGEST(Res.string.activity_sort_longest),
    RECENT(Res.string.activity_sort_recent),
    ALPHABETICAL(Res.string.activity_sort_alpha),
}

data class ResolvedActivity(
    val activity: Activity,
    val title: String,
    val shortDescription: String,
    val categoryLabel: String,
    val categoryIcon: ImageVector,
    val activityIcon: ImageVector,
    val image: DrawableResource,
    val artSlot: ThemeAssetSlot = ThemeAssetSlot.ACTIVITY_FOREST,
    val durationLabel: String,
) {
    val id: String get() = activity.id
    val durationMinutes: Int get() = activity.durationMinutes
}

@Composable
fun rememberResolvedActivities(): List<ResolvedActivity> =
    rememberActivityCatalog().map { activity ->
        ResolvedActivity(
            activity = activity,
            title = activity.title.resolve(),
            shortDescription = activity.shortDescription.resolve(),
            categoryLabel = stringResource(activity.category.label),
            categoryIcon = activity.category.icon,
            activityIcon = activity.icon,
            image = activity.image,
            artSlot = activity.artSlot,
            durationLabel = stringResource(Res.string.activity_minutes, activity.durationMinutes),
        )
    }

fun filterActivities(
    activities: List<ResolvedActivity>,
    query: String,
    category: ActivityCategory?,
    duration: ActivityDurationFilter,
    sort: ActivitySortOrder,
    favorites: Set<String>,
    favoritesOnly: Boolean = false,
    energy: ActivityEnergy? = null,
): List<ResolvedActivity> {
    val normalizedQuery = query.trim()
    return activities
        .asSequence()
        .filter { activity ->
            normalizedQuery.isEmpty() ||
                activity.title.contains(normalizedQuery, ignoreCase = true) ||
                activity.shortDescription.contains(normalizedQuery, ignoreCase = true) ||
                activity.categoryLabel.contains(normalizedQuery, ignoreCase = true)
        }
        .filter { activity -> category == null || activity.activity.category == category }
        .filter { activity -> duration.matches(activity.activity.durationMinutes) }
        .filter { activity -> energy == null || activity.activity.energy == energy }
        .filter { activity -> !favoritesOnly || activity.id in favorites }
        .sortedWith(sort.comparator())
        .toList()
}

private fun ActivityDurationFilter.matches(minutes: Int): Boolean = when (this) {
    ActivityDurationFilter.ALL -> true
    ActivityDurationFilter.FIVE -> minutes == 5
    ActivityDurationFilter.TEN -> minutes == 10
    ActivityDurationFilter.FIFTEEN_PLUS -> minutes >= 15
    ActivityDurationFilter.THIRTY_PLUS -> minutes >= 30
}

private fun ActivitySortOrder.comparator(): Comparator<ResolvedActivity> = when (this) {
    ActivitySortOrder.POPULAR -> compareByDescending { it.activity.popularity }
    ActivitySortOrder.SHORTEST -> compareBy<ResolvedActivity> { it.durationMinutes }
        .thenByDescending { it.activity.popularity }
    ActivitySortOrder.LONGEST -> compareByDescending<ResolvedActivity> { it.durationMinutes }
        .thenByDescending { it.activity.popularity }
    ActivitySortOrder.RECENT -> compareByDescending { it.activity.addedOrder }
    ActivitySortOrder.ALPHABETICAL -> compareBy { it.title.lowercase() }
}
