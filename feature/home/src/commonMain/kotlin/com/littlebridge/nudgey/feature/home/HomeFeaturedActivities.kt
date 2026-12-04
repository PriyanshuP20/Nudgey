package com.littlebridge.nudgey.feature.home

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.RemoteActivity
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.feature.home.resources.Res as HomeRes
import com.littlebridge.nudgey.feature.home.resources.home_activity_music
import com.littlebridge.nudgey.feature.home.resources.home_activity_read
import com.littlebridge.nudgey.feature.home.resources.home_activity_stretch
import com.littlebridge.nudgey.feature.home.resources.home_activity_walk
import com.littlebridge.nudgey.feature.home.resources.nudgey_home_card_bg
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.activity_minutes
import com.littlebridge.nudgey.localization.home_activity_music_duration
import com.littlebridge.nudgey.localization.home_activity_music
import com.littlebridge.nudgey.localization.home_activity_read_duration
import com.littlebridge.nudgey.localization.home_activity_read
import com.littlebridge.nudgey.localization.home_activity_stretch_duration
import com.littlebridge.nudgey.localization.home_activity_stretch
import com.littlebridge.nudgey.localization.home_activity_walk_duration
import com.littlebridge.nudgey.localization.home_activity_walk
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/**
 * Keeps the server's ordering for a neutral check-in, but puts calmer
 * activities first on a low day and movement first on a high day. Unknown
 * catalog ids keep their relative order at the end.
 */
internal fun personalizeFeaturedActivities(
    activities: List<FeaturedActivity>,
    mood: DailyMood?,
): List<FeaturedActivity> {
    val order = personalizedActivityOrder(activities.map { it.id }, mood)
    return order.mapNotNull { id -> activities.firstOrNull { it.id == id } }
}

/** Pure id ordering, kept separate so it is easy to test without Compose. */
internal fun personalizedActivityOrder(ids: List<String>, mood: DailyMood?): List<String> {
    val priority = when (mood) {
        DailyMood.LOW -> listOf(
            "listen-to-music",
            "read-a-book",
            "stretch",
            "go-for-a-walk",
        )
        DailyMood.HIGH -> listOf(
            "go-for-a-walk",
            "stretch",
            "listen-to-music",
            "read-a-book",
        )
        DailyMood.STEADY, null -> return ids
    }
    return ids.sortedBy { id ->
        priority.indexOf(id).takeIf { it >= 0 } ?: priority.size
    }
}

/** Home "Try something instead" tile backed by the server catalog. */
internal data class FeaturedActivity(
    val id: String,
    val title: String,
    val duration: String,
    val icon: ImageVector,
    val tint: Color,
    val image: DrawableResource,
    val artSlot: ThemeAssetSlot,
)

private data class FeaturedSeed(
    val id: String,
    val title: StringResource,
    val duration: StringResource,
    val icon: ImageVector,
    val image: DrawableResource,
    val artSlot: ThemeAssetSlot,
)

/**
 * Shipped fallback (also the pre-fetch rendering). Ids are real catalog ids so
 * tiles deep-link correctly; the server snapshot replaces membership/order
 * once fetched (task_12 D-10).
 */
private val seeds = listOf(
    FeaturedSeed(
        id = "go-for-a-walk",
        title = Res.string.home_activity_walk,
        duration = Res.string.home_activity_walk_duration,
        icon = Icons.Outlined.DirectionsWalk,
        image = HomeRes.drawable.home_activity_walk,
        artSlot = ThemeAssetSlot.HOME_ACTIVITY_WALK,
    ),
    FeaturedSeed(
        id = "read-a-book",
        title = Res.string.home_activity_read,
        duration = Res.string.home_activity_read_duration,
        icon = Icons.Outlined.MenuBook,
        image = HomeRes.drawable.home_activity_read,
        artSlot = ThemeAssetSlot.HOME_ACTIVITY_READ,
    ),
    FeaturedSeed(
        id = "listen-to-music",
        title = Res.string.home_activity_music,
        duration = Res.string.home_activity_music_duration,
        icon = Icons.Outlined.MusicNote,
        image = HomeRes.drawable.home_activity_music,
        artSlot = ThemeAssetSlot.HOME_ACTIVITY_MUSIC,
    ),
    FeaturedSeed(
        id = "stretch",
        title = Res.string.home_activity_stretch,
        duration = Res.string.home_activity_stretch_duration,
        icon = Icons.Outlined.SelfImprovement,
        image = HomeRes.drawable.home_activity_stretch,
        artSlot = ThemeAssetSlot.HOME_ACTIVITY_STRETCH,
    ),
)

@Composable
internal fun rememberFeaturedActivities(): List<FeaturedActivity> {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val neutral = theme.id.isNeutral
    val repository = koinInject<ActivityContentRepository>()
    val snapshot by repository.snapshot.collectAsStateWithLifecycle()
    val language by koinInject<LocaleController>().current.collectAsStateWithLifecycle()

    fun seed(id: String): FeaturedSeed? = seeds.firstOrNull { it.id == id }

    if (snapshot.revision <= 0) {
        return seeds.mapIndexed { index, value ->
            FeaturedActivity(
                id = value.id,
                title = stringResource(value.title),
                duration = stringResource(value.duration),
                icon = value.icon,
                tint = if (neutral) palette.accent else seedTint(index, palette.accent, palette.danger),
                image = value.image,
                artSlot = value.artSlot,
            )
        }
    }

    val items = snapshot.items
        .sortedByDescending { it.popularity }
        .take(4)
        .mapNotNull { remote -> remote.toFeatured(language.tag, palette.accent, palette.danger) }
    return if (neutral) items.map { it.copy(tint = palette.accent) } else items
}

private fun seedTint(index: Int, accent: Color, danger: Color): Color = when (index) {
    0 -> accent
    1 -> WarmAmber
    2 -> accent
    else -> danger
}

@Composable
private fun RemoteActivity.toFeatured(
    localeTag: String?,
    accent: Color,
    danger: Color,
): FeaturedActivity? {
    val bundled = seeds.firstOrNull { it.id == id }
    val copy = localizedCopy(localeTag)
    val title = bundled?.let { stringResource(it.title) } ?: copy?.title ?: return null
    val duration = bundled?.let { stringResource(it.duration) }
        ?: stringResource(Res.string.activity_minutes, durationMinutes)
    val tint = when {
        id == "go-for-a-walk" -> accent
        id == "read-a-book" -> WarmAmber
        id == "listen-to-music" -> accent
        id == "stretch" -> danger
        else -> accent
    }
    return FeaturedActivity(
        id = id,
        title = title,
        duration = duration,
        icon = bundled?.icon ?: categoryIcon(),
        tint = tint,
        image = artImage(),
        artSlot = artSlot(),
    )
}

private fun RemoteActivity.localizedCopy(localeTag: String?) =
    localeTag?.substringBefore('-')?.lowercase()?.let { copy[it] } ?: copy["en"] ?: copy.values.firstOrNull()

private fun RemoteActivity.categoryIcon(): ImageVector = when (category.uppercase()) {
    "MOVE" -> Icons.Outlined.DirectionsWalk
    "CREATE" -> Icons.Outlined.Palette
    "LEARN" -> Icons.Outlined.MenuBook
    "CONNECT" -> Icons.Outlined.Groups
    else -> Icons.Outlined.SelfImprovement
}

private fun RemoteActivity.artImage(): DrawableResource = when (artRef) {
    "activity_walk" -> HomeRes.drawable.home_activity_walk
    "activity_sapling_bright" -> HomeRes.drawable.home_activity_read
    "activity_sapling_dim" -> HomeRes.drawable.home_activity_music
    "activity_stones" -> HomeRes.drawable.home_activity_stretch
    else -> HomeRes.drawable.nudgey_home_card_bg
}

private fun RemoteActivity.artSlot(): ThemeAssetSlot = when (artRef) {
    "activity_walk" -> ThemeAssetSlot.HOME_ACTIVITY_WALK
    "activity_sapling_bright" -> ThemeAssetSlot.HOME_ACTIVITY_READ
    "activity_sapling_dim" -> ThemeAssetSlot.HOME_ACTIVITY_MUSIC
    "activity_stones" -> ThemeAssetSlot.HOME_ACTIVITY_STRETCH
    else -> ThemeAssetSlot.HOME_CARD
}