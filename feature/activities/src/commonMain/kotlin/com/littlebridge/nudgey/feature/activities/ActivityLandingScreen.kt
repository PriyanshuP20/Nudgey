package com.littlebridge.nudgey.feature.activities

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassSnackbarHost
import com.littlebridge.nudgey.core.designsystem.component.WideContentMinWidth
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberSpirit
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberSpiritVariant
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsScene
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSceneVariant
import com.littlebridge.nudgey.core.designsystem.nudgeySharedElement
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_leaves
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

/** Comfortable reading measure for the clearing when the window is wider than a phone. */
private val ClearingContentMaxWidth = 760.dp

@Composable
fun ActivityLandingScreen(
    onBack: () -> Unit,
    onOpenAll: () -> Unit,
    onOpenActivity: (String) -> Unit,
    modifier: Modifier = Modifier,
    sharedTransition: NudgeySharedTransition? = null,
    viewModel: ActivityLandingViewModel = koinViewModel(),
) {
    val palette = nudgeyTheme().palette
    val state by viewModel.state.collectAsStateWithLifecycle()
    val all = rememberResolvedActivities()
    val favorites = state.favoriteIds
    val activities = remember(
        all,
        state.query,
        state.category,
        state.duration,
        state.energy,
        favorites,
        state.favoritesOnly,
    ) {
        filterActivities(
            activities = all,
            query = state.query,
            category = state.category,
            duration = state.duration,
            sort = ActivitySortOrder.POPULAR,
            favorites = favorites,
            favoritesOnly = state.favoritesOnly,
            energy = state.energy,
        )
    }
    // Progress arrives from completed sessions, which may include IDs from a
    // newer catalogue. Only count what this build can actually show so the
    // crest/trail denominators stay honest.
    val catalogueIds = remember(all) { all.mapTo(mutableSetOf()) { it.id } }
    val localTried = remember(state.progress.triedIds, catalogueIds) {
        state.progress.triedIds intersect catalogueIds
    }
    val trails = remember(state.progress, localTried, all) {
        trailProgressFor(
            progress = state.progress.copy(triedIds = localTried),
            activities = all.map { it.id to it.activity.category },
        )
    }
    val availableEnergies = remember(all) {
        ActivityEnergy.entries.filter { energy -> all.any { it.activity.energy == energy } }
    }
    val categories = remember(all) {
        ActivityCategory.entries.filter { category -> all.any { it.activity.category == category } }
    }
    val resultCount = pluralStringResource(
        Res.plurals.activity_result_count,
        activities.size,
        activities.size,
    )
    val snackbar = remember { SnackbarHostState() }
    val favoriteError = stringResource(Res.string.activity_favorite_error)

    LaunchedEffect(state.error) {
        if (state.error == ActivityUiError.FAVORITE_FAILED) {
            snackbar.showSnackbar(favoriteError)
            viewModel.dismissError()
        }
    }

    ActivityPage(modifier = modifier.testTag("activity_landing")) {
        val theme = nudgeyTheme()
        val isOcean = theme.id.isOcean
        val isFire = theme.id.isFire
        if (isFire) {
            // Fire swaps the leaf hero for the Emberlands discovery clearing:
            // a volcanic valley behind the crest and a floating Sol companion
            // that recommends exploring the trails below.
            ActivityEmberlandsDiscovery()
        } else {
            Image(
                painter = themePainter(ThemeAssetSlot.ACTIVITY_LEAVES, ActivitiesRes.drawable.activity_leaves),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(280.dp)
                    .alpha(if (isOcean) 0.38f else 0.72f)
                    .then(
                        if (isOcean) {
                            Modifier.drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color.Black, Color.Black),
                                    ),
                                    blendMode = BlendMode.DstIn,
                                )
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(Color.Black, Color.Black, Color.Transparent),
                                    ),
                                    blendMode = BlendMode.DstIn,
                                )
                            }
                        } else {
                            Modifier
                        },
                    ),
            )
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wide = maxWidth >= WideContentMinWidth
            LazyColumn(
                state = rememberLazyListState(),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("activity_landing_list")
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
                contentPadding = PaddingValues(bottom = 28.dp),
            ) {
                item(key = "top_bar") {
                    ClearingItem {
                        ActivityTopBar(
                            onBack = onBack,
                            favoriteSelected = state.favoritesOnly,
                            onFavoriteClick = { viewModel.setFavoritesOnly(!state.favoritesOnly) },
                            favoriteContentDescription = stringResource(
                                if (state.favoritesOnly) Res.string.activity_show_all else Res.string.activity_show_saved,
                            ),
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                }
                item(key = "hero") {
                    ClearingItem {
                        Box(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                            // Fire's Sol companion is part of the hero, not a
                            // screen-fixed overlay: it floats over the scene and
                            // scrolls away with the header instead of covering the
                            // trails, filters or "See all" actions below.
                            if (isFire) {
                                EmberSpiritRecommendation(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 20.dp)
                                        .offset(x = 22.dp)
                                        .testTag("activity_ember_spirit_recommendation"),
                                )
                            }
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                                Text(
                                    text = stringResource(Res.string.activity_landing_title_top),
                                    modifier = Modifier.semantics { heading() },
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 36.sp,
                                        lineHeight = 40.sp,
                                    ),
                                    color = palette.textHigh,
                                )
                                Text(
                                    text = stringResource(Res.string.activity_landing_title_highlight),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 36.sp,
                                        lineHeight = 40.sp,
                                    ),
                                    color = palette.accentInk,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stringResource(Res.string.activity_landing_subtitle),
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                                    color = palette.textMid,
                                    modifier = Modifier.fillMaxWidth(0.78f),
                                )
                                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                                ActivityExplorerCrest(
                                    tried = localTried.size,
                                    total = all.size,
                                    completedToday = state.progress.completedToday,
                                    streakDays = state.progress.streakDays,
                                )
                                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                                ActivitySearchField(
                                    query = state.query,
                                    onQueryChange = viewModel::setQuery,
                                    onFilterClick = viewModel::toggleFilters,
                                    filterExpanded = state.filtersVisible,
                                    filterActive = state.category != null,
                                )
                                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                                AnimatedVisibility(
                                    visible = state.filtersVisible,
                                    enter = fadeIn(nudgeyTween()) + expandVertically(nudgeyTween<IntSize>()),
                                    exit = fadeOut(nudgeyTween()) + shrinkVertically(nudgeyTween<IntSize>()),
                                ) {
                                    Column {
                                        ActivityCategoryRail(
                                            selected = state.category,
                                            onSelect = viewModel::selectCategory,
                                        )
                                        Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                                    }
                                }
                                if (availableEnergies.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                                    Text(
                                        text = stringResource(Res.string.activity_energy_prompt),
                                        modifier = Modifier.semantics { heading() },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = palette.textHigh,
                                    )
                                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                                    ActivityMoodDial(
                                        selected = state.energy,
                                        available = availableEnergies,
                                        onSelect = viewModel::selectEnergy,
                                    )
                                }
                                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                                Text(
                                    text = stringResource(Res.string.activity_time_prompt),
                                    modifier = Modifier.semantics { heading() },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = palette.textHigh,
                                )
                                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                                ActivityTimeTokens(
                                    selected = state.duration,
                                    onSelect = viewModel::selectDuration,
                                )
                                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                                Text(
                                    text = resultCount,
                                    modifier = Modifier
                                        .testTag("activity_result_count")
                                        // Announce chip/trail changes, not every
                                        // keystroke while the user is typing. This
                                        // Compose version has no "None" live-region
                                        // value, so omit the property while typing.
                                        .semantics {
                                            if (state.query.isBlank()) {
                                                liveRegion = LiveRegionMode.Polite
                                            }
                                        },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = palette.textHigh,
                                )
                                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                            }
                        }
                    }
                }
                item(key = "trails") {
                    ClearingItem {
                        Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                            ActivitySectionHeader(
                                title = stringResource(Res.string.activity_trails_title),
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                            ActivityTrails(
                                categories = categories,
                                progress = trails,
                                selected = state.category,
                                wide = wide,
                                onSelect = { category ->
                                    viewModel.selectCategory(
                                        if (state.category == category) null else category,
                                    )
                                },
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                        }
                    }
                }
                item(key = "featured_header") {
                    ClearingItem {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = NudgeySpacing.XLarge)
                                .testTag("activity_featured_header"),
                        ) {
                            // Always visible so All Activities stays reachable
                            // when the filtered list has zero or one result.
                            ActivitySectionHeader(
                                title = stringResource(Res.string.activity_featured),
                                onSeeAll = onOpenAll,
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                        }
                    }
                }
                item(key = "featured") {
                    ClearingItem {
                        val featured = activities.firstOrNull()
                        if (featured != null) {
                            FeaturedActivityCard(
                                activity = featured,
                                onClick = { onOpenActivity(featured.id) },
                                energyLabel = stringResource(featured.activity.energy.label),
                                tried = featured.id in localTried,
                                artModifier = Modifier.nudgeySharedElement(
                                    sharedTransition,
                                    "activity-art-${featured.id}",
                                ),
                                modifier = Modifier
                                    .padding(horizontal = NudgeySpacing.XLarge)
                                    .testTag("activity_featured"),
                            )
                        } else {
                            ActivityEmptyState(
                                dormant = true,
                                title = stringResource(
                                    if (state.favoritesOnly) Res.string.activity_empty_saved_title else Res.string.activity_empty_search_title,
                                ),
                                body = stringResource(
                                    if (state.favoritesOnly) Res.string.activity_empty_saved_body else Res.string.activity_empty_search_body,
                                ),
                                actionLabel = stringResource(
                                    when {
                                        state.favoritesOnly -> Res.string.activity_show_all
                                        state.query.isNotBlank() -> Res.string.activity_clear_search
                                        else -> Res.string.activity_clear_filters
                                    },
                                ),
                                onAction = {
                                    if (state.favoritesOnly) {
                                        viewModel.setFavoritesOnly(false)
                                    }
                                    viewModel.setQuery("")
                                    viewModel.selectCategory(null)
                                    state.energy?.let(viewModel::selectEnergy)
                                    if (state.duration != ActivityDurationFilter.ALL) {
                                        viewModel.selectDuration(state.duration)
                                    }
                                },
                                modifier = Modifier
                                    .padding(horizontal = NudgeySpacing.XLarge)
                                    // Zero results are a state change worth
                                    // announcing once.
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }
                }
                if (activities.size > 1) {
                    item(key = "quick_picks_header") {
                        ClearingItem {
                            Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                                Spacer(modifier = Modifier.height(26.dp))
                                ActivitySectionHeader(
                                    title = stringResource(Res.string.activity_quick_picks),
                                    subtitle = stringResource(Res.string.activity_quick_picks_subtitle),
                                    onSeeAll = onOpenAll,
                                )
                            }
                        }
                    }
                    item(key = "quick_picks") {
                        ClearingItem {
                            LazyRow(
                                contentPadding = PaddingValues(
                                    horizontal = NudgeySpacing.XLarge,
                                    vertical = NudgeySpacing.Medium,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(activities.drop(1).take(5), key = { it.id }) { activity ->
                                    QuickPickCard(
                                        activity = activity,
                                        favorite = activity.id in favorites,
                                        onClick = { onOpenActivity(activity.id) },
                                        onFavoriteClick = { viewModel.toggleFavorite(activity.id) },
                                        energyLabel = stringResource(activity.activity.energy.label),
                                        tried = activity.id in localTried,
                                        modifier = Modifier.testTag("activity_card_${activity.id}"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        NudgeyGlassSnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(NudgeySpacing.Large),
        )
    }
}

/**
 * Fire discovery environment: the Emberlands valley replaces the top-right
 * leaf illustration and fades into the clearing gradient before the search
 * field.
 *
 * The layer is purely decorative and sits behind the scrolling list, so the
 * top bar, filters and cards keep their existing touch targets and contrast.
 */
@Composable
private fun BoxScope.ActivityEmberlandsDiscovery() {
    Box(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .fillMaxWidth()
            .height(420.dp)
            .testTag("activity_emberlands_scene")
            .drawWithContent {
                drawContent()
                // Fade the scene into the clearing gradient so the horizon and
                // lava river never end on a hard edge behind the search field.
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black,
                        0.62f to Color.Black,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    ) {
        EmberlandsScene(
            variant = EmberlandsSceneVariant.ACTIVITIES,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/**
 * Fire's cheerful Sol spirit recommending the hero's discovery choices. It is
 * part of the hero content so it scrolls away instead of covering controls,
 * and it sits behind the title/subtitle glyphs.
 */
@Composable
private fun EmberSpiritRecommendation(modifier: Modifier = Modifier) {
    val accent = nudgeyTheme().palette.accent
    Box(
        modifier = modifier
            .size(100.dp)
            .background(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.14f), Color.Transparent),
                ),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        EmberSpirit(
            variant = EmberSpiritVariant.SOL,
            size = 88.dp,
        )
    }
}

/**
 * Centres a clearing row inside a capped column so the leaf backdrop can stay
 * edge-to-edge while the reading measure stays comfortable on tablets and
 * landscape phones.
 */
@Composable
private fun ClearingItem(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                // widthIn must precede fillMaxWidth so the cap is respected.
                .widthIn(max = ClearingContentMaxWidth)
                .fillMaxWidth(),
        ) {
            content()
        }
    }
}

/**
 * Two columns on narrow screens (2 + 2 + 1) and all five across once the
 * window is wide. Nothing is hidden behind a horizontal scroll.
 */
@Composable
private fun ActivityTrails(
    categories: List<ActivityCategory>,
    progress: Map<ActivityCategory, TrailProgress>,
    selected: ActivityCategory?,
    wide: Boolean,
    onSelect: (ActivityCategory) -> Unit,
) {
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    if (wide && !largeFont) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            categories.forEach { category ->
                TrailCard(
                    category = category,
                    progress = progress[category],
                    selected = selected == category,
                    onSelect = onSelect,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    } else {
        // Large font scales need the full width for the category label and the
        // "Trail complete" badge, so the grid becomes a single column.
        val columns = if (largeFont) 1 else 2
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            categories.chunked(columns).forEach { rowCategories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowCategories.forEach { category ->
                        TrailCard(
                            category = category,
                            progress = progress[category],
                            selected = selected == category,
                            onSelect = onSelect,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // Keep a lone card at the same width as a full row (only
                    // possible in the two-column grid).
                    repeat(columns - rowCategories.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TrailCard(
    category: ActivityCategory,
    progress: TrailProgress?,
    selected: Boolean,
    onSelect: (ActivityCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    ActivityTrailCard(
        category = category,
        tried = progress?.tried ?: 0,
        total = progress?.total ?: 0,
        selected = selected,
        onClick = { onSelect(category) },
        modifier = modifier,
    )
}
