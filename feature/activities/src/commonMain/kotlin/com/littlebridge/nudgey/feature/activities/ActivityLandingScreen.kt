package com.littlebridge.nudgey.feature.activities

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassSnackbarHost
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_leaves
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityLandingScreen(
    onBack: () -> Unit,
    onOpenAll: () -> Unit,
    onOpenActivity: (String) -> Unit,
    modifier: Modifier = Modifier,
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

    ActivityPage(modifier = modifier) {
        Image(
            painter = painterResource(ActivitiesRes.drawable.activity_leaves),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(280.dp)
                .alpha(0.72f),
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
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    Spacer(modifier = Modifier.height(12.dp))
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
                    Spacer(modifier = Modifier.height(18.dp))
                    ActivitySearchField(
                        query = state.query,
                        onQueryChange = viewModel::setQuery,
                        onFilterClick = { viewModel.showFilters(true) },
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    ActivityCategoryRail(
                        selected = state.category,
                        onSelect = viewModel::selectCategory,
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    ActivitySectionHeader(
                        title = stringResource(Res.string.activity_featured),
                        onSeeAll = onOpenAll,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            item {
                val featured = activities.firstOrNull()
                if (featured != null) {
                    FeaturedActivityCard(
                        activity = featured,
                        onClick = { onOpenActivity(featured.id) },
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                } else {
                    ActivityEmptyState(
                        title = stringResource(
                            if (state.favoritesOnly) Res.string.activity_empty_saved_title else Res.string.activity_empty_search_title,
                        ),
                        body = stringResource(
                            if (state.favoritesOnly) Res.string.activity_empty_saved_body else Res.string.activity_empty_search_body,
                        ),
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
            }
            if (activities.size > 1) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 18.dp)) {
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
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(activities.drop(1).take(5), key = { it.id }) { activity ->
                            QuickPickCard(
                                activity = activity,
                                favorite = activity.id in favorites,
                                onClick = { onOpenActivity(activity.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(activity.id) },
                            )
                        }
                    }
                }
            }
        }
        NudgeyGlassSnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }

    if (state.filterSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.showFilters(false) },
            containerColor = Color.Transparent,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .nudgeyStaticGlass(
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        tintTop = palette.glassTintTop.copy(alpha = 0.96f),
                        tintBottom = palette.glassTintBottom.copy(alpha = 0.98f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.glassBorderTop.copy(alpha = 0.16f),
                                palette.accent.copy(alpha = 0.28f * 0.55f),
                            ),
                        ),
                        shadowRadius = 0.dp,
                        sheenAlpha = palette.glassSheen.alpha,
                    )
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.activity_filter_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(18.dp))
                ActivityCategoryRail(
                    selected = state.category,
                    onSelect = {
                        viewModel.selectCategory(it)
                        viewModel.showFilters(false)
                    },
                    compact = true,
                )
                Spacer(modifier = Modifier.height(20.dp))
                ActivityPrimaryButton(
                    label = stringResource(Res.string.activity_filter_apply),
                    onClick = { viewModel.showFilters(false) },
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
