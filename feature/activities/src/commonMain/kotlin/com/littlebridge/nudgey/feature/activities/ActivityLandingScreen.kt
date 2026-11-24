package com.littlebridge.nudgey.feature.activities

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassSnackbarHost
import com.littlebridge.nudgey.core.designsystem.nudgeySharedElement
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_leaves
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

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
    val activities = remember(all, state.query, state.category, favorites, state.favoritesOnly) {
        filterActivities(
            activities = all,
            query = state.query,
            category = state.category,
            duration = ActivityDurationFilter.ALL,
            sort = ActivitySortOrder.POPULAR,
            favorites = favorites,
            favoritesOnly = state.favoritesOnly,
        )
    }
    val snackbar = remember { SnackbarHostState() }
    val favoriteError = stringResource(Res.string.activity_favorite_error)

    LaunchedEffect(state.error) {
        if (state.error == ActivityUiError.FAVORITE_FAILED) {
            snackbar.showSnackbar(favoriteError)
            viewModel.dismissError()
        }
    }

    ActivityPage(modifier = modifier.testTag("activity_landing")) {
        val isOcean = nudgeyTheme().id.isOcean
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
        LazyColumn(
            state = rememberLazyListState(),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            item {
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
            item {
                Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    Text(
                        text = stringResource(Res.string.activity_landing_title_top),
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
                    Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                    ActivitySearchField(
                        query = state.query,
                        onQueryChange = viewModel::setQuery,
                        onFilterClick = viewModel::toggleFilters,
                        filterExpanded = state.filtersVisible,
                        filterActive = state.category != null,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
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
                    ActivitySectionHeader(
                        title = stringResource(Res.string.activity_featured),
                        onSeeAll = onOpenAll,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                }
            }
            item {
                val featured = activities.firstOrNull()
                if (featured != null) {
                    FeaturedActivityCard(
                        activity = featured,
                        onClick = { onOpenActivity(featured.id) },
                        favorite = featured.id in favorites,
                        onFavoriteClick = { viewModel.toggleFavorite(featured.id) },
                        artModifier = Modifier.nudgeySharedElement(
                            sharedTransition,
                            "activity-art-${featured.id}",
                        ),
                        modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge).testTag("activity_featured"),
                    )
                } else {
                    ActivityEmptyState(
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
                        },
                        modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge),
                    )
                }
            }
            if (activities.size > 1) {
                item {
                    Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                        Spacer(modifier = Modifier.height(26.dp))
                        ActivitySectionHeader(
                            title = stringResource(Res.string.activity_quick_picks),
                            subtitle = stringResource(Res.string.activity_quick_picks_subtitle),
                            onSeeAll = onOpenAll,
                        )
                    }
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(activities.drop(1).take(5), key = { it.id }) { activity ->
                            QuickPickCard(
                                activity = activity,
                                favorite = activity.id in favorites,
                                onClick = { onOpenActivity(activity.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(activity.id) },
                                modifier = Modifier.testTag("activity_card_${activity.id}"),
                            )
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
