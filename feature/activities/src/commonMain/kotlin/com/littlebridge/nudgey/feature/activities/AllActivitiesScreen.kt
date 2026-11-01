package com.littlebridge.nudgey.feature.activities

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassSnackbarHost
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllActivitiesScreen(
    onBack: () -> Unit,
    onOpenActivity: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AllActivitiesViewModel = koinViewModel(),
) {
    val palette = nudgeyTheme().palette
    val state by viewModel.state.collectAsStateWithLifecycle()
    val all = rememberResolvedActivities()
    val favorites = state.favoriteIds
    val activities = remember(all, state.query, state.category, state.duration, state.sort, favorites) {
        filterActivities(
            activities = all,
            query = state.query,
            category = state.category,
            duration = state.duration,
            sort = state.sort,
            favorites = favorites,
        )
    }
    val snackbar = remember { SnackbarHostState() }
    var showFilterSheet by remember { mutableStateOf(false) }
    val favoriteError = stringResource(Res.string.activity_favorite_error)

    LaunchedEffect(state.error) {
        if (state.error == ActivityUiError.FAVORITE_FAILED) {
            snackbar.showSnackbar(favoriteError)
            viewModel.dismissError()
        }
    }

    val gridState = rememberLazyGridState()
    ActivityPage(modifier = modifier) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ActivityTopBar(onBack = onBack)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = buildAnnotatedString {
                            append(stringResource(Res.string.activity_all_title_top))
                            append(" ")
                            withStyle(SpanStyle(color = palette.accentInk)) {
                                append(stringResource(Res.string.activity_all_title_highlight))
                            }
                        },
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            lineHeight = 40.sp,
                        ),
                        color = palette.textHigh,
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = stringResource(Res.string.activity_all_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textMid,
                    )
                    Spacer(modifier = Modifier.height(17.dp))
                    ActivitySearchField(
                        query = state.query,
                        onQueryChange = viewModel::setQuery,
                        onFilterClick = { showFilterSheet = true },
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    DurationRail(
                        selected = state.duration,
                        onSelect = viewModel::selectDuration,
                    )
                    Spacer(modifier = Modifier.height(13.dp))
                    ActivityCategoryRail(
                        selected = state.category,
                        onSelect = viewModel::selectCategory,
                        compact = true,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pluralStringResource(
                                Res.plurals.activity_result_count,
                                activities.size,
                                activities.size,
                            ),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textHigh,
                        )
                        SortMenu(
                            selected = state.sort,
                            onSelect = viewModel::selectSort,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
            if (activities.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val queryEmpty = state.query.isNotBlank()
                    ActivityEmptyState(
                        title = stringResource(
                            if (queryEmpty) Res.string.activity_empty_search_title else Res.string.activity_empty_filter_title,
                        ),
                        body = stringResource(
                            if (queryEmpty) Res.string.activity_empty_search_body else Res.string.activity_empty_filter_body,
                        ),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            } else {
                items(activities, key = { it.id }) { activity ->
                    GridActivityCard(
                        activity = activity,
                        favorite = activity.id in favorites,
                        onClick = { onOpenActivity(activity.id) },
                        onFavoriteClick = { viewModel.toggleFavorite(activity.id) },
                    )
                }
            }
        }
        NudgeyGlassSnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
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
                Spacer(modifier = Modifier.height(16.dp))
                DurationRail(
                    selected = state.duration,
                    onSelect = viewModel::selectDuration,
                )
                Spacer(modifier = Modifier.height(14.dp))
                ActivityCategoryRail(
                    selected = state.category,
                    onSelect = viewModel::selectCategory,
                    compact = true,
                )
                Spacer(modifier = Modifier.height(20.dp))
                ActivityPrimaryButton(
                    label = stringResource(Res.string.activity_filter_apply),
                    onClick = { showFilterSheet = false },
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DurationRail(
    selected: ActivityDurationFilter,
    onSelect: (ActivityDurationFilter) -> Unit,
) {
    val palette = nudgeyTheme().palette
    LazyRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(ActivityDurationFilter.entries) { filter ->
            val isSelected = filter == selected
            val shape = RoundedCornerShape(50)
            Row(
                modifier = Modifier
                    .then(
                        if (!isSelected) {
                            Modifier.nudgeyStaticGlass(
                                shape = shape,
                                tintTop = palette.glassTintTop.copy(alpha = 0.58f),
                                tintBottom = palette.glassTintBottom.copy(alpha = 0.48f),
                                borderBrush = Brush.verticalGradient(
                                    listOf(
                                        palette.glassBorderTop.copy(alpha = 0.14f),
                                        palette.accent.copy(alpha = 0.28f * 0.55f),
                                    ),
                                ),
                                shadowRadius = 6.dp,
                                sheenAlpha = palette.glassSheen.alpha,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(shape)
                    .background(if (isSelected) palette.accent else Color.Transparent)
                    .border(
                        1.dp,
                        if (isSelected) palette.accent else palette.accent.copy(alpha = 0.28f * 0.55f),
                        shape,
                    )
                    .heightIn(min = 48.dp)
                    .selectable(selected = isSelected, onClick = { onSelect(filter) }, role = Role.Tab)
                    .padding(horizontal = 17.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(filter.label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (isSelected) palette.onAccent else palette.textMid,
                )
            }
        }
    }
}

@Composable
private fun SortMenu(
    selected: ActivitySortOrder,
    onSelect: (ActivitySortOrder) -> Unit,
) {
    val palette = nudgeyTheme().palette
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(50))
                .clickable { expanded = true }
                .padding(start = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(selected.label),
                style = MaterialTheme.typography.labelMedium,
                color = palette.accentInk,
            )
            Spacer(modifier = Modifier.width(2.dp))
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = stringResource(Res.string.activity_sort),
                tint = palette.accentInk,
                modifier = Modifier.height(20.dp),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.nudgeyStaticGlass(
                shape = RoundedCornerShape(18.dp),
                tintTop = palette.glassTintTop.copy(alpha = 0.96f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.98f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.18f),
                        palette.accent.copy(alpha = 0.28f * 0.55f),
                    ),
                ),
                shadowRadius = 18.dp,
                sheenAlpha = palette.glassSheen.alpha,
            ),
        ) {
            ActivitySortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(order.label),
                            color = if (order == selected) palette.accentInk else palette.textHigh,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    onClick = {
                        onSelect(order)
                        expanded = false
                    },
                    trailingIcon = if (order == selected) {
                        {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = palette.accentInk,
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}
