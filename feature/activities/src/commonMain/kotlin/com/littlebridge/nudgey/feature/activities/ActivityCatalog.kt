package com.littlebridge.nudgey.feature.activities

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.ui.graphics.vector.ImageVector
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_forest
import com.littlebridge.nudgey.feature.activities.resources.activity_leaves
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_bright
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_dim
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_glow
import com.littlebridge.nudgey.feature.activities.resources.activity_stones
import com.littlebridge.nudgey.feature.activities.resources.activity_walk
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class ActivityCategory(
    val label: StringResource,
    val icon: ImageVector,
) {
    MOVE(Res.string.activity_category_move, Icons.Outlined.DirectionsWalk),
    CREATE(Res.string.activity_category_create, Icons.Outlined.Palette),
    UNWIND(Res.string.activity_category_unwind, Icons.Outlined.SelfImprovement),
    LEARN(Res.string.activity_category_learn, Icons.Outlined.MenuBook),
    CONNECT(Res.string.activity_category_connect, Icons.Outlined.Groups),
}

enum class ActivityEnergy(val label: StringResource) {
    LOW(Res.string.activity_energy_low),
    MEDIUM(Res.string.activity_energy_medium),
    HIGH(Res.string.activity_energy_high),
}

enum class ActivityBestTime(val label: StringResource) {
    ANY_TIME(Res.string.activity_best_time_anytime),
    MORNING(Res.string.activity_best_time_morning),
    EVENING(Res.string.activity_best_time_evening),
}

data class ActivityStep(
    val title: ActivityText,
    val body: ActivityText,
)

data class Activity(
    val id: String,
    val title: ActivityText,
    val shortDescription: ActivityText,
    val whyItHelps: ActivityText,
    val category: ActivityCategory,
    val durationMinutes: Int,
    val energy: ActivityEnergy,
    val bestTime: ActivityBestTime,
    val image: DrawableResource,
    val icon: ImageVector,
    val steps: List<ActivityStep>,
    val tips: List<ActivityText>,
    val popularity: Int,
    val addedOrder: Int,
    val artSlot: ThemeAssetSlot = ThemeAssetSlot.ACTIVITY_FOREST,
)

/**
 * Bundled activity library. Content stays close to the feature while all
 * user-facing copy is resolved from the shared localization catalog.
 */
object ActivityCatalog {

    private val walkSteps = listOf(
        ActivityStep(ActivityText.Bundled(Res.string.activity_walk_step_1_title), ActivityText.Bundled(Res.string.activity_walk_step_1_body)),
        ActivityStep(ActivityText.Bundled(Res.string.activity_walk_step_2_title), ActivityText.Bundled(Res.string.activity_walk_step_2_body)),
        ActivityStep(ActivityText.Bundled(Res.string.activity_walk_step_3_title), ActivityText.Bundled(Res.string.activity_walk_step_3_body)),
        ActivityStep(ActivityText.Bundled(Res.string.activity_walk_step_4_title), ActivityText.Bundled(Res.string.activity_walk_step_4_body)),
        ActivityStep(ActivityText.Bundled(Res.string.activity_walk_step_5_title), ActivityText.Bundled(Res.string.activity_walk_step_5_body)),
    )

    private val walkTips = listOf(
        ActivityText.Bundled(Res.string.activity_walk_tip_1),
        ActivityText.Bundled(Res.string.activity_walk_tip_2),
        ActivityText.Bundled(Res.string.activity_walk_tip_3),
        ActivityText.Bundled(Res.string.activity_walk_tip_4),
    )

    private val categoryGuides = mapOf(
        ActivityCategory.MOVE to CategoryGuide(
            steps = listOf(
                ActivityStep(ActivityText.Bundled(Res.string.activity_move_step_1_title), ActivityText.Bundled(Res.string.activity_move_step_1_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_move_step_2_title), ActivityText.Bundled(Res.string.activity_move_step_2_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_move_step_3_title), ActivityText.Bundled(Res.string.activity_move_step_3_body)),
            ),
            tips = listOf(ActivityText.Bundled(Res.string.activity_move_tip_1), ActivityText.Bundled(Res.string.activity_move_tip_2)),
        ),
        ActivityCategory.CREATE to CategoryGuide(
            steps = listOf(
                ActivityStep(ActivityText.Bundled(Res.string.activity_create_step_1_title), ActivityText.Bundled(Res.string.activity_create_step_1_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_create_step_2_title), ActivityText.Bundled(Res.string.activity_create_step_2_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_create_step_3_title), ActivityText.Bundled(Res.string.activity_create_step_3_body)),
            ),
            tips = listOf(ActivityText.Bundled(Res.string.activity_create_tip_1), ActivityText.Bundled(Res.string.activity_create_tip_2)),
        ),
        ActivityCategory.UNWIND to CategoryGuide(
            steps = listOf(
                ActivityStep(ActivityText.Bundled(Res.string.activity_unwind_step_1_title), ActivityText.Bundled(Res.string.activity_unwind_step_1_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_unwind_step_2_title), ActivityText.Bundled(Res.string.activity_unwind_step_2_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_unwind_step_3_title), ActivityText.Bundled(Res.string.activity_unwind_step_3_body)),
            ),
            tips = listOf(ActivityText.Bundled(Res.string.activity_unwind_tip_1), ActivityText.Bundled(Res.string.activity_unwind_tip_2)),
        ),
        ActivityCategory.LEARN to CategoryGuide(
            steps = listOf(
                ActivityStep(ActivityText.Bundled(Res.string.activity_learn_step_1_title), ActivityText.Bundled(Res.string.activity_learn_step_1_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_learn_step_2_title), ActivityText.Bundled(Res.string.activity_learn_step_2_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_learn_step_3_title), ActivityText.Bundled(Res.string.activity_learn_step_3_body)),
            ),
            tips = listOf(ActivityText.Bundled(Res.string.activity_learn_tip_1), ActivityText.Bundled(Res.string.activity_learn_tip_2)),
        ),
        ActivityCategory.CONNECT to CategoryGuide(
            steps = listOf(
                ActivityStep(ActivityText.Bundled(Res.string.activity_connect_step_1_title), ActivityText.Bundled(Res.string.activity_connect_step_1_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_connect_step_2_title), ActivityText.Bundled(Res.string.activity_connect_step_2_body)),
                ActivityStep(ActivityText.Bundled(Res.string.activity_connect_step_3_title), ActivityText.Bundled(Res.string.activity_connect_step_3_body)),
            ),
            tips = listOf(ActivityText.Bundled(Res.string.activity_connect_tip_1), ActivityText.Bundled(Res.string.activity_connect_tip_2)),
        ),
    )

    private fun activity(
        id: String,
        title: ActivityText,
        shortDescription: ActivityText,
        whyItHelps: ActivityText,
        category: ActivityCategory,
        durationMinutes: Int,
        energy: ActivityEnergy,
        bestTime: ActivityBestTime,
        image: DrawableResource,
        artSlot: ThemeAssetSlot,
        icon: ImageVector,
        popularity: Int,
        addedOrder: Int,
        steps: List<ActivityStep>? = null,
        tips: List<ActivityText>? = null,
    ): Activity {
        val guide = categoryGuides.getValue(category)
        return Activity(
            id = id,
            title = title,
            shortDescription = shortDescription,
            whyItHelps = whyItHelps,
            category = category,
            durationMinutes = durationMinutes,
            energy = energy,
            bestTime = bestTime,
            image = image,
            icon = icon,
            artSlot = artSlot,
            steps = steps ?: guide.steps,
            tips = tips ?: guide.tips,
            popularity = popularity,
            addedOrder = addedOrder,
        )
    }

    val activities: List<Activity> = listOf(
        activity(
            id = "go-for-a-walk",
            title = ActivityText.Bundled(Res.string.activity_walk_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_walk_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_walk_why),
            category = ActivityCategory.MOVE,
            durationMinutes = 5,
            energy = ActivityEnergy.LOW,
            bestTime = ActivityBestTime.ANY_TIME,
            image = ActivitiesRes.drawable.activity_walk,
            artSlot = ThemeAssetSlot.ACTIVITY_WALK,
            icon = Icons.Outlined.DirectionsWalk,
            popularity = 100,
            addedOrder = 10,
            steps = walkSteps,
            tips = walkTips,
        ),
        activity(
            id = "listen-to-music",
            title = ActivityText.Bundled(Res.string.activity_music_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_music_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_music_why),
            category = ActivityCategory.CREATE,
            durationMinutes = 10,
            energy = ActivityEnergy.LOW,
            bestTime = ActivityBestTime.ANY_TIME,
            image = ActivitiesRes.drawable.activity_sapling_dim,
            artSlot = ThemeAssetSlot.ACTIVITY_SAPLING_DIM,
            icon = Icons.Outlined.MusicNote,
            popularity = 94,
            addedOrder = 9,
        ),
        activity(
            id = "stretch",
            title = ActivityText.Bundled(Res.string.activity_stretch_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_stretch_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_stretch_why),
            category = ActivityCategory.UNWIND,
            durationMinutes = 5,
            energy = ActivityEnergy.LOW,
            bestTime = ActivityBestTime.ANY_TIME,
            image = ActivitiesRes.drawable.activity_stones,
            artSlot = ThemeAssetSlot.ACTIVITY_STONES,
            icon = Icons.Outlined.SelfImprovement,
            popularity = 90,
            addedOrder = 8,
        ),
        activity(
            id = "journal",
            title = ActivityText.Bundled(Res.string.activity_journal_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_journal_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_journal_why),
            category = ActivityCategory.CREATE,
            durationMinutes = 10,
            energy = ActivityEnergy.LOW,
            bestTime = ActivityBestTime.EVENING,
            image = ActivitiesRes.drawable.activity_leaves,
            artSlot = ThemeAssetSlot.ACTIVITY_LEAVES,
            icon = Icons.Outlined.Edit,
            popularity = 86,
            addedOrder = 7,
        ),
        activity(
            id = "read-a-book",
            title = ActivityText.Bundled(Res.string.activity_read_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_read_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_read_why),
            category = ActivityCategory.LEARN,
            durationMinutes = 15,
            energy = ActivityEnergy.MEDIUM,
            bestTime = ActivityBestTime.ANY_TIME,
            image = ActivitiesRes.drawable.activity_sapling_bright,
            artSlot = ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT,
            icon = Icons.Outlined.MenuBook,
            popularity = 82,
            addedOrder = 6,
        ),
        activity(
            id = "cook-something-simple",
            title = ActivityText.Bundled(Res.string.activity_cook_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_cook_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_cook_why),
            category = ActivityCategory.CREATE,
            durationMinutes = 15,
            energy = ActivityEnergy.MEDIUM,
            bestTime = ActivityBestTime.EVENING,
            image = ActivitiesRes.drawable.activity_sapling_glow,
            artSlot = ThemeAssetSlot.ACTIVITY_SAPLING_GLOW,
            icon = Icons.Outlined.Restaurant,
            popularity = 78,
            addedOrder = 5,
        ),
        activity(
            id = "tidy-your-space",
            title = ActivityText.Bundled(Res.string.activity_tidy_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_tidy_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_tidy_why),
            category = ActivityCategory.MOVE,
            durationMinutes = 10,
            energy = ActivityEnergy.MEDIUM,
            bestTime = ActivityBestTime.MORNING,
            image = ActivitiesRes.drawable.activity_forest,
            artSlot = ThemeAssetSlot.ACTIVITY_FOREST,
            icon = Icons.Outlined.CleaningServices,
            popularity = 74,
            addedOrder = 4,
        ),
        activity(
            id = "do-something-creative",
            title = ActivityText.Bundled(Res.string.activity_creative_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_creative_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_creative_why),
            category = ActivityCategory.CREATE,
            durationMinutes = 15,
            energy = ActivityEnergy.MEDIUM,
            bestTime = ActivityBestTime.ANY_TIME,
            image = ActivitiesRes.drawable.activity_sapling,
            artSlot = ThemeAssetSlot.ACTIVITY_SAPLING,
            icon = Icons.Outlined.Brush,
            popularity = 70,
            addedOrder = 3,
        ),
        activity(
            id = "call-someone",
            title = ActivityText.Bundled(Res.string.activity_connect_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_connect_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_connect_why),
            category = ActivityCategory.CONNECT,
            durationMinutes = 10,
            energy = ActivityEnergy.LOW,
            bestTime = ActivityBestTime.EVENING,
            image = ActivitiesRes.drawable.activity_leaves,
            artSlot = ThemeAssetSlot.ACTIVITY_LEAVES,
            icon = Icons.Outlined.Call,
            popularity = 66,
            addedOrder = 2,
        ),
        activity(
            id = "longer-walk",
            title = ActivityText.Bundled(Res.string.activity_long_walk_title),
            shortDescription = ActivityText.Bundled(Res.string.activity_long_walk_short),
            whyItHelps = ActivityText.Bundled(Res.string.activity_long_walk_why),
            category = ActivityCategory.MOVE,
            durationMinutes = 30,
            energy = ActivityEnergy.MEDIUM,
            bestTime = ActivityBestTime.MORNING,
            image = ActivitiesRes.drawable.activity_walk,
            artSlot = ThemeAssetSlot.ACTIVITY_WALK,
            icon = Icons.Outlined.DirectionsWalk,
            popularity = 62,
            addedOrder = 1,
            steps = walkSteps,
            tips = walkTips,
        ),
    )

    fun find(id: String?): Activity? = activities.firstOrNull { it.id == id }

    fun featured(): Activity = activities.maxBy { it.popularity }

    private data class CategoryGuide(
        val steps: List<ActivityStep>,
        val tips: List<ActivityText>,
    )
}
