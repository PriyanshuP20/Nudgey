package com.littlebridge.nudgey.feature.notifications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalGlassSimplified
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.component.NudgeyTooltip
import com.littlebridge.nudgey.core.designsystem.component.NudgeyReadingMaxWidth
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.NudgeyUndoHost
import com.littlebridge.nudgey.core.designsystem.component.rememberNudgeyUndoController
import com.littlebridge.nudgey.core.designsystem.component.NudgeyStatusBanner
import com.littlebridge.nudgey.core.designsystem.component.NudgeyStatusKind
import com.littlebridge.nudgey.core.designsystem.component.NudgeyPullToRefresh
import com.littlebridge.nudgey.core.designsystem.component.WideContentMaxWidth
import com.littlebridge.nudgey.core.designsystem.component.WideContentMinWidth
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyCircularLoader
import com.littlebridge.nudgey.core.designsystem.component.loader.NudgeyGlassPulse
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassCircle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.GrowthGreen
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.feature.notifications.resources.Res as NotificationsRes
import com.littlebridge.nudgey.feature.notifications.resources.notifications_all_caught_up
import com.littlebridge.nudgey.feature.notifications.resources.notifications_bell
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onAction: (NotificationAction) -> Unit,
    onOpenRecommendation: (String) -> Unit,
    selectedNotificationId: String?,
    onSelectedNotificationChange: (String?) -> Unit,
    onTwoPaneChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    viewModel: NotificationsViewModel = koinViewModel(),
) {
    val palette = nudgeyTheme().palette
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    // Do not flatten the glass while the list is dragged: the switch was
    // visible as cards changing appearance mid-scroll. Keep the full glass
    // treatment; only genuinely low-RAM devices use the static fallback.
    val simplifyGlass = LocalNudgeyLowRam.current
    val snackbar = remember { SnackbarHostState() }
    // Grouping scans + sorts the visible feed. Keep it keyed to the inputs so
    // LazyColumn recomposition never repeats that work.
    val groupedNotifications = remember(
        state.notifications,
        state.selectedCategory,
        state.todayEpochDay,
    ) {
        state.visibleNotifications.groupBy { notification ->
            when (notification.createdEpochDay) {
                state.todayEpochDay -> 0
                state.todayEpochDay - 1 -> 1
                else -> 2
            }
        }.entries.sortedBy { it.key }.map { (kind, notifications) ->
            NotificationGroup(
                kind = kind,
                label = when (kind) {
                    0 -> Res.string.notifications_group_today
                    1 -> Res.string.notifications_group_yesterday
                    else -> Res.string.notifications_group_earlier
                },
                notifications = notifications,
            )
        }
    }
    val undoController = rememberNudgeyUndoController(snackbar)
    val clearedMessage = stringResource(Res.string.notifications_cleared)
    val deletedMessage = stringResource(Res.string.notifications_deleted)

    LaunchedEffect(viewModel) {
        viewModel.actions.collect(onAction)
    }
    LaunchedEffect(viewModel, undoController) {
        viewModel.undoEvents.collect { removed ->
            undoController.show(
                message = if (removed.size == 1) deletedMessage else clearedMessage,
            ) {
                viewModel.restoreCleared(removed)
            }
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermission()
    }

    val glassBackdrop = rememberLayerBackdrop()
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("notifications_screen"),
    ) {
        val wide = maxWidth >= WideContentMinWidth
        // The list/detail split needs a wide window and a feed. Onboarding,
        // empty, and error states have no second pane, so they stay full width.
        val twoPane = wide && state.loaded && state.hasNotifications
        LaunchedEffect(twoPane) { onTwoPaneChange(twoPane) }
        LaunchedEffect(state.loaded, state.notifications, selectedNotificationId) {
            if (state.loaded && selectedNotificationId != null &&
                state.notifications.none { it.id == selectedNotificationId }
            ) {
                onSelectedNotificationChange(null)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(palette.backdropGradient))
                .layerBackdrop(glassBackdrop),
        )
        NudgeyAmbientField(modifier = Modifier.matchParentSize())
        CompositionLocalProvider(LocalGlassSimplified provides simplifyGlass) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = WideContentMaxWidth)
                .fillMaxWidth()
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            NotificationTopBar(
                onBack = onBack,
                showOverflow = state.hasNotifications,
                onMarkAllRead = viewModel::markAllRead,
                onClearAll = viewModel::requestClearAll,
                backdrop = glassBackdrop,
            )
            if (twoPane) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("notifications_wide"),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                                .testTag("notifications_list_pane"),
                        ) {
                            NotificationFilters(
                                selected = state.selectedCategory,
                                onSelect = viewModel::selectCategory,
                                backdrop = glassBackdrop,
                            )
                            NudgeyPullToRefresh(
                                isRefreshing = state.refreshing,
                                onRefresh = viewModel::refreshFromPull,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    if (state.failed && state.hasNotifications) {
                                        NotificationsErrorBanner(
                                            onRetry = viewModel::retry,
                                            isRetrying = state.refreshing,
                                            modifier = Modifier.padding(
                                                horizontal = NudgeySpacing.XLarge,
                                                vertical = NudgeySpacing.XSmall,
                                            ),
                                        )
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (!state.permissionGranted) {
                                            PermissionFeed(
                                                state = state,
                                                groups = groupedNotifications,
                                                listState = listState,
                                                bottomContentPadding = bottomContentPadding,
                                                backdrop = glassBackdrop,
                                                onDismissBanner = viewModel::dismissPermissionBanner,
                                                onEnable = viewModel::enableNotifications,
                                                onOpenSettings = viewModel::openNotificationSettings,
                                                onOpen = { notification ->
                                                    onSelectedNotificationChange(notification.id)
                                                    viewModel.setRead(notification.id, true)
                                                },
                                                onAction = viewModel::performAction,
                                                onDismissAction = viewModel::dismissAction,
                                                onSetRead = viewModel::setRead,
                                                onDelete = { id ->
                                                    viewModel.delete(id)
                                                    if (id == selectedNotificationId) {
                                                        onSelectedNotificationChange(null)
                                                    }
                                                },
                                                onViewAll = { viewModel.selectCategory(null) },
                                            )
                                        } else if (state.visibleNotifications.isEmpty()) {
                                            CategoryEmptyState(
                                                category = state.selectedCategory,
                                                onViewAll = { viewModel.selectCategory(null) },
                                            )
                                        } else {
                                            NotificationFeed(
                                                state = state,
                                                groups = groupedNotifications,
                                                listState = listState,
                                                bottomContentPadding = bottomContentPadding,
                                                selectedId = selectedNotificationId,
                                                backdrop = glassBackdrop,
                                                onOpen = { notification ->
                                                    onSelectedNotificationChange(notification.id)
                                                    viewModel.setRead(notification.id, true)
                                                },
                                                onAction = viewModel::performAction,
                                                onDismissAction = viewModel::dismissAction,
                                                onSetRead = viewModel::setRead,
                                                onDelete = { id ->
                                                    viewModel.delete(id)
                                                    if (id == selectedNotificationId) {
                                                        onSelectedNotificationChange(null)
                                                    }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        NotificationDetailPane(
                            notification = state.notifications.firstOrNull {
                                it.id == selectedNotificationId
                            },
                            nowEpochMillis = state.nowEpochMillis,
                            onClose = { onSelectedNotificationChange(null) },
                            onAction = viewModel::performAction,
                            onDismissAction = viewModel::dismissAction,
                            onSetRead = viewModel::setRead,
                            onDelete = { notification ->
                                viewModel.delete(notification.id)
                                onSelectedNotificationChange(null)
                            },
                            modifier = Modifier
                                .weight(1.05f)
                                .fillMaxHeight()
                                .testTag("notifications_detail_pane"),
                        )
                    }
                }
            } else {
                val showFilters = state.permissionGranted || state.hasNotifications
                if (showFilters) {
                    NotificationFilters(
                        selected = state.selectedCategory,
                        onSelect = viewModel::selectCategory,
                        backdrop = glassBackdrop,
                    )
                }

                NudgeyPullToRefresh(
                    isRefreshing = state.refreshing,
                    onRefresh = viewModel::refreshFromPull,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (state.failed && state.hasNotifications) {
                            NotificationsErrorBanner(
                                onRetry = viewModel::retry,
                                isRetrying = state.refreshing,
                                modifier = Modifier.padding(
                                    horizontal = NudgeySpacing.XLarge,
                                    vertical = NudgeySpacing.XSmall,
                                ),
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            when {
                                !state.loaded -> NotificationsLoading()
                                state.failed && !state.hasNotifications ->
                                    NotificationsError(onRetry = viewModel::retry)
                                !state.permissionGranted && !state.hasNotifications -> {
                                    if (state.permissionPromptDismissed) {
                                        NotificationsOffState(
                                            canRequest = state.canRequestPermission,
                                            onEnable = viewModel::enableNotifications,
                                            onOpenSettings = viewModel::openNotificationSettings,
                                        )
                                    } else {
                                        PermissionEmptyState(
                                            canRequest = state.canRequestPermission,
                                            onEnable = viewModel::enableNotifications,
                                            onOpenSettings = viewModel::openNotificationSettings,
                                            onMaybeLater = viewModel::maybeLater,
                                        )
                                    }
                                }
                                !state.permissionGranted -> {
                                    PermissionFeed(
                                        state = state,
                                        groups = groupedNotifications,
                                        listState = listState,
                                                bottomContentPadding = bottomContentPadding,
                                        backdrop = glassBackdrop,
                                        onDismissBanner = viewModel::dismissPermissionBanner,
                                        onEnable = viewModel::enableNotifications,
                                        onOpenSettings = viewModel::openNotificationSettings,
                                        onOpen = viewModel::openNotification,
                                        onAction = viewModel::performAction,
                                        onDismissAction = viewModel::dismissAction,
                                        onSetRead = viewModel::setRead,
                                        onDelete = viewModel::delete,
                                        onViewAll = { viewModel.selectCategory(null) },
                                    )
                                }
                                state.visibleNotifications.isEmpty() -> {
                                    if (state.notifications.isEmpty()) {
                                        AllCaughtUpState(
                                            onOpenRecommendation = onOpenRecommendation,
                                        )
                                    } else {
                                        CategoryEmptyState(
                                            category = state.selectedCategory,
                                            onViewAll = { viewModel.selectCategory(null) },
                                        )
                                    }
                                }
                                else -> {
                                    NotificationFeed(
                                        state = state,
                                        groups = groupedNotifications,
                                        listState = listState,
                                                bottomContentPadding = bottomContentPadding,
                                        selectedId = null,
                                        backdrop = glassBackdrop,
                                        onOpen = viewModel::openNotification,
                                        onAction = viewModel::performAction,
                                        onDismissAction = viewModel::dismissAction,
                                        onSetRead = viewModel::setRead,
                                        onDelete = viewModel::delete,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
        NudgeyUndoHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = NudgeySpacing.Large),
        )
    }
}

@Composable
private fun NotificationTopBar(
    onBack: () -> Unit,
    showOverflow: Boolean,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    backdrop: Backdrop?,
) {
    val palette = nudgeyTheme().palette
    var menuExpanded by remember { mutableStateOf(false) }
    val backSurface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = palette.glassTintTop.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(palette.glassTintTop.copy(alpha = 0.9f))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .then(backSurface)
                .clip(CircleShape)
                .border(1.dp, palette.accent.copy(alpha = 0.28f * 0.75f), CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(Res.string.notifications_back),
                tint = palette.textHigh,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Text(
            text = stringResource(Res.string.notifications_title),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
        )
        if (showOverflow) {
            Box {
                NudgeyTooltip(text = stringResource(Res.string.notifications_options)) {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("notifications_overflow")
                        .nudgeyStaticGlass(
                            shape = CircleShape,
                            tintTop = palette.glassTintTop.copy(alpha = 0.22f),
                            tintBottom = palette.glassTintBottom.copy(alpha = 0.30f),
                            shadowRadius = 4.dp,
                            sheenAlpha = palette.glassSheen.alpha,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = stringResource(Res.string.notifications_options),
                        tint = palette.textHigh,
                    )
                }
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.nudgeyStaticGlass(
                        shape = RoundedCornerShape(NudgeyRadius.Large),
                        tintTop = palette.glassTintTop.copy(alpha = 0.96f),
                        tintBottom = palette.glassTintBottom.copy(alpha = 0.98f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.glassBorderTop.copy(alpha = 0.16f),
                                palette.accent.copy(alpha = 0.28f * 0.50f),
                            ),
                        ),
                        shadowRadius = 18.dp,
                        sheenAlpha = palette.glassSheen.alpha,
                    ),
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.notifications_mark_all_read), color = palette.textHigh) },
                        onClick = {
                            onMarkAllRead()
                            menuExpanded = false
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.notifications_clear_all), color = palette.danger) },
                        modifier = Modifier.testTag("notifications_clear_all"),
                        onClick = {
                            onClearAll()
                            menuExpanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationFilters(
    selected: NotificationCategory?,
    onSelect: (NotificationCategory?) -> Unit,
    backdrop: Backdrop?,
) {
    val palette = nudgeyTheme().palette
    val filters = listOf<Pair<NotificationCategory?, StringResource>>(
        null to Res.string.notifications_filter_all,
        NotificationCategory.REMINDER to Res.string.notifications_filter_reminders,
        NotificationCategory.UPDATE to Res.string.notifications_filter_updates,
        NotificationCategory.TIP to Res.string.notifications_filter_tips,
    )
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .selectableGroup()
                .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.XSmall),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {        filters.forEach { (category, label) ->
            val isSelected = selected == category
            val container by animateColorAsState(
                targetValue = if (isSelected) palette.accent else palette.glassTintTop,
                animationSpec = nudgeyTween(NudgeyMotion.Fast),
                label = "notificationFilterFill",
            )
            val content by animateColorAsState(
                targetValue = if (isSelected) palette.onAccent else palette.textMid,
                animationSpec = nudgeyTween(NudgeyMotion.Fast),
                label = "notificationFilterContent",
            )
            val shape = NudgeyRadius.PillShape
            // The fill must carry the shape itself: drawing a plain background
            // before .clip() keeps it rectangular (the square selected chip).
            val chipSurface = when {
                isSelected -> Modifier
                    .shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = palette.accent,
                        spotColor = palette.accent,
                    )
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.accent,
                                palette.accentSecondary,
                            ),
                        ),
                        shape,
                    )
                backdrop != null -> Modifier.nudgeyGlassPill(
                    backdrop = backdrop,
                    shape = shape,
                    tintTop = palette.glassTintTop.copy(alpha = 0.30f),
                    tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
                    shadowRadius = 6.dp,
                )
                else -> Modifier.background(container, shape)
            }
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .then(chipSurface)
                    .clip(shape)
                    .border(
                        1.dp,
                        if (isSelected) palette.accent else palette.accent.copy(alpha = 0.28f * 0.55f),
                        shape,
                    )
                    .selectable(selected = isSelected, role = Role.Tab) { onSelect(category) }
                    .padding(horizontal = 17.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = content,
                )
            }
        }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NudgeySpacing.XLarge)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            palette.accent.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PermissionFeed(
    state: NotificationsUiState,
    groups: List<NotificationGroup>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    bottomContentPadding: Dp,
    backdrop: Backdrop,
    onDismissBanner: () -> Unit,
    onEnable: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpen: (AppNotification) -> Unit,
    onAction: (AppNotification) -> Unit,
    onDismissAction: (AppNotification) -> Unit,
    onSetRead: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
    onViewAll: () -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            bottom = bottomContentPadding + NudgeySpacing.XXLarge,
        ),
    ) {
        item {
            AnimatedVisibility(
                visible = !state.permissionPromptDismissed,
                enter = fadeIn(nudgeyTween()) + slideInVertically(nudgeyTween()) { -it / 4 },
                exit = fadeOut(nudgeyTween()) + slideOutVertically(nudgeyTween()) { -it / 4 },
            ) {
                PermissionBanner(
                    canRequest = state.canRequestPermission,
                    onEnable = onEnable,
                    onOpenSettings = onOpenSettings,
                    onDismiss = onDismissBanner,
                    backdrop = backdrop,
                )
            }
        }
        if (state.visibleNotifications.isEmpty()) {
            item {
                CategoryEmptyState(
                    category = state.selectedCategory,
                    onViewAll = onViewAll,
                )
            }
        } else {
            notificationGroups(groups) { group, notifications ->
                stickyHeader(key = "header-${group.kind}") {
                    GroupHeader(group)
                }
                items(notifications, key = { it.id }) { notification ->
                    NotificationCard(
                        notification = notification,
                        nowEpochMillis = state.nowEpochMillis,
                        backdrop = backdrop,
                        modifier = Modifier.animateItem(),
                        onOpen = { onOpen(notification) },
                        onAction = { onAction(notification) },
                        onDismissAction = { onDismissAction(notification) },
                        onSetRead = { read -> onSetRead(notification.id, read) },
                        onDelete = { onDelete(notification.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionBanner(
    canRequest: Boolean,
    onEnable: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    backdrop: Backdrop?,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
            blurRadius = 10.dp,
            lensHeight = 12.dp,
            lensAmount = 18.dp,
            shadowRadius = 12.dp,
            shadowColor = Color.Black.copy(alpha = 0.28f),
        )
    } else {
        Modifier
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(palette.glassTintTop, palette.glassTintBottom),
                ),
            )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small)
            .then(surface)
            .clip(shape)
            .border(1.dp, palette.accent.copy(alpha = 0.35f), shape)
            .padding(NudgeySpacing.Large),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.notifications_permission_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(
                        if (canRequest) Res.string.notifications_permission_body
                        else Res.string.notifications_permission_blocked,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.height(10.dp))
                NotificationActionButton(
                    label = stringResource(
                        if (canRequest) Res.string.notifications_enable else Res.string.notifications_open_settings,
                    ),
                    onClick = if (canRequest) onEnable else onOpenSettings,
                )
            }
            NudgeyIconButton(
                icon = Icons.Outlined.Close,
                contentDescription = stringResource(Res.string.notifications_dismiss),
                onClick = onDismiss,
                modifier = Modifier.size(48.dp),
                tint = palette.textMid,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotificationFeed(
    state: NotificationsUiState,
    groups: List<NotificationGroup>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    selectedId: String?,
    bottomContentPadding: Dp,
    backdrop: Backdrop,
    onOpen: (AppNotification) -> Unit,
    onAction: (AppNotification) -> Unit,
    onDismissAction: (AppNotification) -> Unit,
    onSetRead: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            bottom = bottomContentPadding + NudgeySpacing.XXLarge,
        ),
    ) {
        notificationGroups(groups) { group, notifications ->
            stickyHeader(key = "header-${group.kind}") {
                GroupHeader(group)
            }
            items(notifications, key = { it.id }) { notification ->
                NotificationCard(
                    notification = notification,
                    nowEpochMillis = state.nowEpochMillis,
                    backdrop = backdrop,
                    modifier = Modifier.animateItem(),
                    onOpen = { onOpen(notification) },
                    onAction = { onAction(notification) },
                    onDismissAction = { onDismissAction(notification) },
                    onSetRead = { read -> onSetRead(notification.id, read) },
                    onDelete = { onDelete(notification.id) },
                )
            }
        }
    }
}

@Composable
private fun GroupHeader(group: NotificationGroup) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // A flat light band read as a hard rectangle in the two-pane
            // landscape layout. Use the screen background fading to transparent
            // instead: no visible band at rest, still legible while sticky.
            .background(
                Brush.verticalGradient(
                    0f to nudgeySemanticColors().background,
                    0.82f to nudgeySemanticColors().background,
                    1f to Color.Transparent,
                ),
            )
            .padding(start = NudgeySpacing.XLarge, end = NudgeySpacing.XLarge, top = NudgeySpacing.XLarge, bottom = NudgeySpacing.Small)
            .testTag("notifications_sticky_header"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(palette.accent),
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
        Text(
            text = stringResource(group.label),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
        )
    }
}

@Composable
private fun NotificationCard(
    notification: AppNotification,
    nowEpochMillis: Long,
    backdrop: Backdrop,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
    onAction: () -> Unit,
    onDismissAction: () -> Unit,
    onSetRead: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    var menuExpanded by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(NudgeyRadius.Large)
    val cardRim = when {
        selected -> palette.accent.copy(alpha = 0.72f)
        notification.read -> palette.accent.copy(alpha = 0.28f * 0.4f)
        else -> palette.accent.copy(alpha = 0.40f)
    }
    val actionLabel = notification.action.actionLabel()
    val unreadDescription = stringResource(Res.string.notifications_unread)
    val markLabel = stringResource(
        if (notification.read) Res.string.notifications_mark_unread else Res.string.notifications_mark_read,
    )
    val deleteLabel = stringResource(Res.string.notifications_delete)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { target ->
            when (target) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptics.perform(NudgeyHaptic.SELECTION)
                    onSetRead(!notification.read)
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptics.perform(NudgeyHaptic.SELECTION)
                    onDelete()
                    true
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        },
        positionalThreshold = { distance -> distance * 0.35f },
    )
    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = NudgeySpacing.XLarge, vertical = 5.dp)
            .testTag("notification_card_${notification.id}")
            .semantics {
                if (selected) this.selected = true
                customActions = listOf(
                    CustomAccessibilityAction(markLabel) {
                        onSetRead(!notification.read)
                        true
                    },
                    CustomAccessibilityAction(deleteLabel) {
                        onDelete()
                        true
                    },
                )
            },
        backgroundContent = {
            val direction = dismissState.dismissDirection
            if (direction != SwipeToDismissBoxValue.Settled) {
                val delete = direction == SwipeToDismissBoxValue.EndToStart
                val background = if (delete) {
                    palette.danger.copy(alpha = 0.24f)
                } else {
                    palette.accent.copy(alpha = 0.20f)
                }
                val contentColor = if (delete) palette.danger else palette.accentInk
                val label = if (delete) deleteLabel else markLabel
                val icon = when {
                    delete -> Icons.Outlined.Delete
                    notification.read -> Icons.Outlined.MarkEmailUnread
                    else -> Icons.Outlined.MarkEmailRead
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(NudgeyRadius.Large))
                        .background(background)
                        .padding(horizontal = NudgeySpacing.XLarge),
                    horizontalArrangement = if (delete) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = contentColor,
                    )
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyGlassSurface(
                    backdrop = backdrop,
                    shape = cardShape,
                    tintTop = when {
                        selected -> palette.accent.copy(alpha = 0.22f)
                        notification.read -> palette.glassTintTop.copy(alpha = 0.84f)
                        else -> palette.glassTintTop.copy(alpha = 0.94f)
                    },
                    tintBottom = when {
                        selected -> palette.glassTintBottom.copy(alpha = 0.92f)
                        notification.read -> palette.glassTintBottom.copy(alpha = 0.84f)
                        else -> palette.glassTintBottom.copy(alpha = 0.96f)
                    },
                    shadowRadius = 12.dp,
                    shadowColor = Color.Black.copy(alpha = 0.20f),
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, cardRim),
                )
                .clickable(onClick = onOpen)
                .padding(13.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(43.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = notification.category.icon(),
                    contentDescription = null,
                    tint = categoryAccent(notification.category),
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        val categoryTint = categoryAccent(notification.category)
                        Box(
                            modifier = Modifier
                                .clip(NudgeyRadius.PillShape)
                                .background(categoryTint.copy(alpha = 0.14f))
                                .border(
                                    1.dp,
                                    categoryTint.copy(alpha = 0.26f),
                                    NudgeyRadius.PillShape,
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = stringResource(notification.category.label()),
                                style = MaterialTheme.typography.labelSmall,
                                color = categoryTint,
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textHigh,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = relativeTime(notification.createdAtEpochMillis, nowEpochMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textLow,
                    )
                    if (!notification.read) {
                        // Shared breathing accent: reduced motion freezes it as a
                        // still dot while unread semantics stay identical.
                        NudgeyGlassPulse(
                            modifier = Modifier
                                .padding(start = 6.dp, top = 3.dp)
                                .semantics { contentDescription = unreadDescription },
                            size = 8.dp,
                        )
                    }
                    Box {
                        NudgeyTooltip(text = stringResource(Res.string.notifications_options)) {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier
                                .size(48.dp)
                                .nudgeyFocusRing(CircleShape)
                                .testTag("notification_options_${notification.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = stringResource(Res.string.notifications_options),
                                tint = palette.textLow,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.nudgeyStaticGlass(
                        shape = RoundedCornerShape(NudgeyRadius.Large),
                        tintTop = palette.glassTintTop.copy(alpha = 0.96f),
                        tintBottom = palette.glassTintBottom.copy(alpha = 0.98f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.glassBorderTop.copy(alpha = 0.16f),
                                palette.accent.copy(alpha = 0.28f * 0.50f),
                            ),
                        ),
                        shadowRadius = 18.dp,
                        sheenAlpha = palette.glassSheen.alpha,
                    ),
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(
                                            if (notification.read) Res.string.notifications_mark_unread
                                            else Res.string.notifications_mark_read,
                                        ),
                                        color = palette.textHigh,
                                    )
                                },
                                onClick = {
                                    onSetRead(!notification.read)
                                    menuExpanded = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.notifications_delete), color = palette.danger) },
                                onClick = {
                                    onDelete()
                                    menuExpanded = false
                                },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
                Text(
                    text = notification.description,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = palette.textMid,
                )
                if (actionLabel != null) {
                    Spacer(modifier = Modifier.height(9.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NotificationActionButton(
                            label = stringResource(actionLabel),
                            onClick = onAction,
                        )
                        TextButton(
                            onClick = onDismissAction,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.notifications_not_now),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMid,
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun NotificationDetailPane(
    notification: AppNotification?,
    nowEpochMillis: Long,
    onClose: () -> Unit,
    onAction: (AppNotification) -> Unit,
    onDismissAction: (AppNotification) -> Unit,
    onSetRead: (String, Boolean) -> Unit,
    onDelete: (AppNotification) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    if (notification == null) {
        Column(
            modifier = modifier.padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            Text(
                text = stringResource(Res.string.notifications_select_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
            Text(
                text = stringResource(Res.string.notifications_select_body),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        return
    }

    val actionLabel = notification.action.actionLabel()
    Column(
        modifier = modifier
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium)
            .verticalScroll(rememberScrollState()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.XLarge),
                    tintTop = palette.glassTintTop.copy(alpha = 0.92f),
                    tintBottom = palette.glassTintBottom.copy(alpha = 0.90f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.glassBorderTop.copy(alpha = 0.24f),
                            palette.accent.copy(alpha = 0.30f),
                        ),
                    ),
                    shadowRadius = 18.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .padding(NudgeySpacing.XLarge)
                .testTag("notification_detail"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = notification.category.icon(),
                        contentDescription = null,
                        tint = categoryAccent(notification.category),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(notification.category.label()),
                        style = MaterialTheme.typography.labelMedium,
                        color = categoryAccent(notification.category),
                    )
                    Text(
                        text = relativeTime(notification.createdAtEpochMillis, nowEpochMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textLow,
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .nudgeyFocusRing(CircleShape)
                        .testTag("notification_detail_close"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(Res.string.notifications_back_to_list),
                        tint = palette.textMid,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            Text(
                text = notification.title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 32.sp,
                ),
                color = palette.textHigh,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = notification.description,
                modifier = Modifier.widthIn(max = NudgeyReadingMaxWidth),
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                color = palette.textMid,
            )
            if (actionLabel != null) {
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NotificationActionButton(
                        label = stringResource(actionLabel),
                        onClick = { onAction(notification) },
                    )
                    TextButton(
                        onClick = { onDismissAction(notification) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.notifications_not_now),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textMid,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { onSetRead(notification.id, !notification.read) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (notification.read) Res.string.notifications_mark_unread
                            else Res.string.notifications_mark_read,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textMid,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = { onDelete(notification) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.notifications_delete),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.danger,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
    }
}

@Composable
private fun NotificationActionButton(label: String, onClick: () -> Unit) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(NudgeyRadius.PillShape)
            .background(palette.accent)
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccent,
        )
    }
}

@Composable
private fun PermissionRationaleState(
    onOpenSettings: () -> Unit,
    onNotNow: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = themePainter(ThemeAssetSlot.NOTIFICATION_BELL, NotificationsRes.drawable.notifications_bell),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(NudgeyArtSize.Standard),
        )
        Text(
            text = stringResource(Res.string.notifications_denied_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Text(
            text = stringResource(Res.string.notifications_denied_body),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMid,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        NotificationPrimaryButton(
            label = stringResource(Res.string.notifications_open_settings),
            onClick = onOpenSettings,
        )
        TextButton(onClick = onNotNow) {
            Text(
                text = stringResource(Res.string.notifications_maybe_later),
                color = palette.textMid,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
    }
}

@Composable
private fun PermissionEmptyState(
    canRequest: Boolean,
    onEnable: () -> Unit,
    onOpenSettings: () -> Unit,
    onMaybeLater: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = themePainter(ThemeAssetSlot.NOTIFICATION_BELL, NotificationsRes.drawable.notifications_bell),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(NudgeyArtSize.Standard),
        )
        Text(
            text = stringResource(Res.string.notifications_stay_loop_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Text(
            text = stringResource(
                if (canRequest) Res.string.notifications_stay_loop_body
                else Res.string.notifications_permission_blocked,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMid,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        BenefitCard()
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        NotificationPrimaryButton(
            label = stringResource(
                if (canRequest) Res.string.notifications_enable_notifications
                else Res.string.notifications_open_settings,
            ),
            onClick = if (canRequest) onEnable else onOpenSettings,
        )
        TextButton(onClick = onMaybeLater) {
            Text(
                text = stringResource(Res.string.notifications_maybe_later),
                color = palette.textMid,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
    }
}

@Composable
private fun BenefitCard() {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.Large),
                tintTop = palette.glassTintTop.copy(alpha = 0.84f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.76f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.16f),
                        palette.accent.copy(alpha = 0.28f * 0.55f),
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(NudgeySpacing.Large),
    ) {
        BenefitRow(
            icon = Icons.Outlined.NotificationsActive,
            title = stringResource(Res.string.notifications_benefit_reminders_title),
            body = stringResource(Res.string.notifications_benefit_reminders_body),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        BenefitRow(
            icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
            title = stringResource(Res.string.notifications_benefit_suggestions_title),
            body = stringResource(Res.string.notifications_benefit_suggestions_body),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        BenefitRow(
            icon = Icons.Outlined.BarChart,
            title = stringResource(Res.string.notifications_benefit_progress_title),
            body = stringResource(Res.string.notifications_benefit_progress_body),
        )
    }
}

@Composable
private fun BenefitRow(icon: ImageVector, title: String, body: String) {
    val palette = nudgeyTheme().palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(palette.accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accentInk,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun AllCaughtUpState(onOpenRecommendation: (String) -> Unit) {
    val recommendations = rememberNotificationRecommendations()
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = NudgeySpacing.Medium),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NudgeyEmptyState(
            title = stringResource(Res.string.notifications_all_caught_up_title),
            body = stringResource(Res.string.notifications_all_caught_up_body),
            slot = ThemeAssetSlot.ALL_CAUGHT_UP,
            fallbackArt = NotificationsRes.drawable.notifications_all_caught_up,
            surface = false,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NudgeySpacing.XLarge)
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.Large),
                    tintTop = palette.glassTintTop.copy(alpha = 0.84f),
                    tintBottom = palette.glassTintBottom.copy(alpha = 0.76f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.glassBorderTop.copy(alpha = 0.16f),
                            palette.accent.copy(alpha = 0.28f * 0.55f),
                        ),
                    ),
                    shadowRadius = 10.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .padding(15.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(Res.string.notifications_explore_title),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.accentInk,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
            Text(
                text = stringResource(Res.string.notifications_explore_body),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                items(recommendations, key = { it.activityId }) { recommendation ->
                    RecommendationCard(
                        recommendation = recommendation,
                        onClick = { onOpenRecommendation(recommendation.activityId) },
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
    }
}

@Composable
private fun RecommendationCard(
    recommendation: NotificationRecommendation,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .width(122.dp)
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.Medium),
                tintTop = palette.glassTintTop.copy(alpha = 0.92f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.94f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.18f),
                        palette.accent.copy(alpha = 0.28f * 0.50f),
                    ),
                ),
                shadowRadius = 8.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clickable(onClick = onClick),
    ) {
        Image(
            painter = themePainter(recommendation.artSlot, recommendation.image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(74.dp),
        )
        Column(modifier = Modifier.padding(9.dp)) {
            Text(
                text = recommendation.title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(Res.string.activity_minutes, recommendation.durationMinutes),
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentInk,
            )
        }
    }
}

@Composable
private fun NotificationsOffState(
    canRequest: Boolean,
    onEnable: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = NudgeySpacing.XXLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.XLarge),
                    tintTop = palette.glassTintTop.copy(alpha = 0.84f),
                    tintBottom = palette.glassTintBottom.copy(alpha = 0.78f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.glassBorderTop.copy(alpha = 0.16f),
                            palette.accent.copy(alpha = 0.28f * 0.50f),
                        ),
                    ),
                    shadowRadius = 12.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .padding(NudgeySpacing.XXLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
            imageVector = Icons.Outlined.NotificationsOff,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Text(
            text = stringResource(Res.string.notifications_off_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Text(
            text = stringResource(Res.string.notifications_off_body),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMid,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        NotificationPrimaryButton(
            label = stringResource(
                if (canRequest) Res.string.notifications_enable_notifications
                else Res.string.notifications_open_settings,
            ),
            onClick = if (canRequest) onEnable else onOpenSettings,
        )
        }
    }
}

@Composable
private fun CategoryEmptyState(category: NotificationCategory?, onViewAll: () -> Unit) {
    NudgeyEmptyState(
        title = stringResource(
            Res.string.notifications_empty_category_title,
            category?.let { stringResource(it.label()) } ?: "",
        ),
        body = stringResource(Res.string.notifications_empty_category_body),
        slot = ThemeAssetSlot.ALL_CAUGHT_UP,
        fallbackArt = NotificationsRes.drawable.notifications_all_caught_up,
        actionLabel = stringResource(Res.string.notifications_view_all),
        onAction = onViewAll,
        compact = true,
        modifier = Modifier.padding(
            horizontal = NudgeySpacing.XLarge,
            vertical = NudgeySpacing.XLarge,
        ),
    )
}
@Composable
private fun NotificationsLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        NudgeyCircularLoader(size = 40.dp)
    }
}

@Composable
private fun NotificationsError(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(NudgeySpacing.XXLarge),
        contentAlignment = Alignment.Center,
    ) {
        NotificationsErrorBanner(
            onRetry = onRetry,
            modifier = Modifier.widthIn(max = 460.dp),
        )
    }
}

@Composable
private fun NotificationsErrorBanner(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    isRetrying: Boolean = false,
) {
    NudgeyStatusBanner(
        kind = NudgeyStatusKind.ERROR,
        title = stringResource(Res.string.notifications_error_title),
        message = stringResource(Res.string.notifications_error_body),
        onAction = onRetry,
        isRetrying = isRetrying,
        modifier = modifier,
    )
}

@Composable
private fun NotificationPrimaryButton(label: String, onClick: () -> Unit) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(NudgeyRadius.PillShape)
            .background(palette.accent)
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = NudgeySpacing.XXLarge, vertical = NudgeySpacing.Large),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccent,
        )
    }
}

private data class NotificationGroup(
    val kind: Int,
    val label: StringResource,
    val notifications: List<AppNotification>,
)

private fun androidx.compose.foundation.lazy.LazyListScope.notificationGroups(
    groups: List<NotificationGroup>,
    block: androidx.compose.foundation.lazy.LazyListScope.(NotificationGroup, List<AppNotification>) -> Unit,
) {
    groups.forEach { group ->
        block(group, group.notifications)
    }
}

private fun NotificationCategory.label(): StringResource = when (this) {
    NotificationCategory.REMINDER -> Res.string.notifications_filter_reminders
    NotificationCategory.UPDATE -> Res.string.notifications_filter_updates
    NotificationCategory.TIP -> Res.string.notifications_filter_tips
}

private fun NotificationCategory.icon(): ImageVector = when (this) {
    NotificationCategory.REMINDER -> Icons.Outlined.NotificationsActive
    NotificationCategory.UPDATE -> Icons.Outlined.BarChart
    NotificationCategory.TIP -> Icons.Outlined.Lightbulb
}

@Composable
private fun categoryAccent(category: NotificationCategory): Color {
    val palette = nudgeyTheme().palette
    return when (category) {
        NotificationCategory.REMINDER -> palette.accentInk
        NotificationCategory.UPDATE -> WarmAmber
        NotificationCategory.TIP -> if (nudgeyTheme().id.isFire) {
            palette.success
        } else {
            GrowthGreen
        }
    }
}

private fun NotificationAction.actionLabel(): StringResource? = when (this) {
    NotificationAction.None -> null
    is NotificationAction.OpenActivity -> Res.string.notifications_action_open
    NotificationAction.OpenActivityLanding -> Res.string.notifications_action_start
    NotificationAction.OpenFocus -> Res.string.notifications_action_start_focus
    NotificationAction.OpenProgress -> Res.string.notifications_action_view_progress
}

@Composable
private fun relativeTime(createdAtEpochMillis: Long, nowEpochMillis: Long): String {
    val delta = (nowEpochMillis - createdAtEpochMillis).coerceAtLeast(0L)
    return when {
        delta < 60_000L -> stringResource(Res.string.notifications_just_now)
        delta < 3_600_000L -> stringResource(
            Res.string.notifications_minutes_ago,
            (delta / 60_000L).toInt(),
        )
        delta < 86_400_000L -> stringResource(
            Res.string.notifications_hours_ago,
            (delta / 3_600_000L).toInt(),
        )
        else -> stringResource(
            Res.string.notifications_days_ago,
            (delta / 86_400_000L).toInt(),
        )
    }
}
