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
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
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
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onAction: (NotificationAction) -> Unit,
    onOpenRecommendation: (String) -> Unit,
    selectedNotificationId: String?,
    onSelectedNotificationChange: (String?) -> Unit,
    onTwoPaneChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    isActionAvailable: (NotificationAction) -> Boolean = { true },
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
    // Building the feed scans + sorts the visible history. Keep it keyed to the
    // inputs so LazyColumn recomposition never repeats that work.
    val feed = remember(
        state.notifications,
        state.selectedCategory,
        state.todayEpochDay,
    ) {
        buildNotificationFeed(
            notifications = state.notifications,
            selectedCategory = state.selectedCategory,
            todayEpochDay = state.todayEpochDay,
        )
    }
    // Expansion is transient: the underlying rows and their actions remain the
    // source of truth, and a recomposition never rewrites their state.
    // Compact mode has no detail pane, so a truthful "View" opens this dialog.
    var detailNotificationId by remember { mutableStateOf<String?>(null) }
    val undoController = rememberNudgeyUndoController(snackbar)
    val clearedMessage = stringResource(Res.string.notifications_cleared)
    val deletedMessage = stringResource(Res.string.notifications_deleted)
    val markedAllReadMessage = stringResource(Res.string.notifications_all_marked_read)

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
    LaunchedEffect(viewModel, undoController) {
        viewModel.markAllReadEvents.collect { unreadIds ->
            undoController.show(message = markedAllReadMessage) {
                viewModel.restoreUnread(unreadIds)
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
        LaunchedEffect(state.loaded, state.notifications, feed, selectedNotificationId) {
            if (state.loaded && selectedNotificationId != null) {
                val exists = state.notifications.any { it.id == selectedNotificationId }
                if (!exists || !feed.contains(selectedNotificationId)) {
                    onSelectedNotificationChange(null)
                }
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
                unreadCount = feed.unreadCount,
                showOverflow = state.hasNotifications,
                onMarkAllRead = viewModel::markAllRead,
                onOpenSettings = onOpenSettings,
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
                                counts = feed.filterCounts,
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
                                        NotificationFeed(
                                            state = state,
                                            feed = feed,
                                            selectedCategory = state.selectedCategory,
                                            listState = listState,
                                            bottomContentPadding = bottomContentPadding,
                                            selectedId = selectedNotificationId,
                                            backdrop = glassBackdrop,
                                            permissionBanner = if (!state.permissionGranted) {
                                                {
                                                    PermissionBanner(
                                                        canRequest = state.canRequestPermission,
                                                        onEnable = viewModel::enableNotifications,
                                                        onOpenSettings = viewModel::openNotificationSettings,
                                                        onDismiss = viewModel::dismissPermissionBanner,
                                                        backdrop = glassBackdrop,
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                            isActionAvailable = isActionAvailable,
                                            // In the two-pane layout the arrow only
                                            // selects the detail pane, like the card.
                                            arrowOpensDestination = false,
                                            onOpen = { notification ->
                                                onSelectedNotificationChange(notification.id)
                                                viewModel.setRead(notification.id, true)
                                            },
                                            onViewDetail = { notification ->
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
                                    }
                                }
                            }
                        }
                        NotificationDetailPane(
                            notification = state.notifications.firstOrNull {
                                it.id == selectedNotificationId
                            },
                            nowEpochMillis = state.nowEpochMillis,
                            permissionGranted = state.permissionGranted,
                            isActionAvailable = isActionAvailable,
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
                        counts = feed.filterCounts,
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
                                state.notifications.isEmpty() -> {
                                    AllCaughtUpState(
                                        onOpenRecommendation = onOpenRecommendation,
                                    )
                                }
                                else -> {
                                    NotificationFeed(
                                        state = state,
                                        feed = feed,
                                        selectedCategory = state.selectedCategory,
                                        listState = listState,
                                        bottomContentPadding = bottomContentPadding,
                                        selectedId = null,
                                        backdrop = glassBackdrop,
                                        permissionBanner = if (!state.permissionGranted) {
                                            {
                                                PermissionBanner(
                                                    canRequest = state.canRequestPermission,
                                                    onEnable = viewModel::enableNotifications,
                                                    onOpenSettings = viewModel::openNotificationSettings,
                                                    onDismiss = viewModel::dismissPermissionBanner,
                                                    backdrop = glassBackdrop,
                                                )
                                            }
                                        } else {
                                            null
                                        },
                                        isActionAvailable = isActionAvailable,
                                        arrowOpensDestination = true,
                                        onOpen = viewModel::openNotification,
                                        // A stale reminder must not execute its
                                        // old destination when the user taps View.
                                        // Opening the detail marks the item read,
                                        // matching the wide two-pane selection.
                                        onViewDetail = { notification ->
                                            detailNotificationId = notification.id
                                            viewModel.setRead(notification.id, true)
                                        },
                                        onAction = viewModel::performAction,
                                        onDismissAction = viewModel::dismissAction,
                                        onSetRead = viewModel::setRead,
                                        onDelete = viewModel::delete,
                                        onViewAll = { viewModel.selectCategory(null) },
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

    detailNotificationId?.let { id ->
        val notification = state.notifications.firstOrNull { it.id == id }
        if (notification == null) {
            LaunchedEffect(id) { detailNotificationId = null }
        } else {
            NotificationDetailDialog(
                notification = notification,
                nowEpochMillis = state.nowEpochMillis,
                permissionGranted = state.permissionGranted,
                isActionAvailable = isActionAvailable,
                backdrop = glassBackdrop,
                onClose = { detailNotificationId = null },
                onAction = { selected ->
                    viewModel.performAction(selected)
                    detailNotificationId = null
                },
                onDismissAction = { selected ->
                    viewModel.dismissAction(selected)
                    detailNotificationId = null
                },
                onSetRead = { notificationId, read ->
                    viewModel.setRead(notificationId, read)
                    detailNotificationId = null
                },
                onDelete = { selected ->
                    viewModel.delete(selected.id)
                    detailNotificationId = null
                },
            )
        }
    }
}

@Composable
private fun NotificationTopBar(
    onBack: () -> Unit,
    unreadCount: Int,
    showOverflow: Boolean,
    onMarkAllRead: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearAll: () -> Unit,
    backdrop: Backdrop?,
) {
    val largeText = LocalDensity.current.fontScale > 1.3f
    if (largeText) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NotificationBackButton(onBack = onBack, backdrop = backdrop)
                Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                NotificationTitle(
                    unreadCount = unreadCount,
                    maxLines = 2,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                NotificationTopBarActions(
                    unreadCount = unreadCount,
                    showOverflow = showOverflow,
                    onMarkAllRead = onMarkAllRead,
                    onOpenSettings = onOpenSettings,
                    onClearAll = onClearAll,
                    backdrop = backdrop,
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NotificationBackButton(onBack = onBack, backdrop = backdrop)
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            NotificationTitle(
                unreadCount = unreadCount,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            NotificationTopBarActions(
                unreadCount = unreadCount,
                showOverflow = showOverflow,
                onMarkAllRead = onMarkAllRead,
                onOpenSettings = onOpenSettings,
                onClearAll = onClearAll,
                backdrop = backdrop,
            )
        }
    }
}

@Composable
private fun NotificationBackButton(onBack: () -> Unit, backdrop: Backdrop?) {
    val palette = nudgeyTheme().palette
    val surface = if (backdrop != null) {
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
    Box(
        modifier = Modifier
            .size(48.dp)
            .then(surface)
            .clip(CircleShape)
            .border(1.dp, palette.accent.copy(alpha = 0.28f * 0.75f), CircleShape)
            .nudgeyFocusRing(CircleShape)
            .clickable(role = Role.Button, onClick = onBack),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(Res.string.notifications_back),
            tint = palette.textHigh,
            modifier = Modifier.size(23.dp),
        )
    }
}

@Composable
private fun NotificationTitle(
    unreadCount: Int,
    maxLines: Int,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(modifier = modifier) {
        Text(
            text = stringResource(Res.string.notifications_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (unreadCount > 0) {
            Text(
                text = pluralStringResource(
                    Res.plurals.notifications_unread_count,
                    unreadCount,
                    unreadCount,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentInk,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NotificationTopBarActions(
    unreadCount: Int,
    showOverflow: Boolean,
    onMarkAllRead: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearAll: () -> Unit,
    backdrop: Backdrop?,
) {
    val palette = nudgeyTheme().palette
    var menuExpanded by remember { mutableStateOf(false) }
    NotificationHeaderAction(
        icon = Icons.Outlined.DoneAll,
        contentDescription = stringResource(Res.string.notifications_mark_all_read),
        testTag = "notifications_mark_all_read",
        onClick = onMarkAllRead,
        backdrop = backdrop,
        enabled = unreadCount > 0,
    )
    NotificationHeaderAction(
        icon = Icons.Outlined.Settings,
        contentDescription = stringResource(Res.string.notifications_settings),
        testTag = "notifications_settings_button",
        onClick = onOpenSettings,
        backdrop = backdrop,
    )
    if (showOverflow) {
        Box {
            NotificationHeaderAction(
                icon = Icons.Outlined.MoreVert,
                contentDescription = stringResource(Res.string.notifications_options),
                testTag = "notifications_overflow",
                onClick = { menuExpanded = true },
                backdrop = backdrop,
            )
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
                            stringResource(Res.string.notifications_clear_all),
                            color = palette.danger,
                        )
                    },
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

@Composable
private fun NotificationHeaderAction(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    backdrop: Backdrop?,
    enabled: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = palette.glassTintTop.copy(alpha = 0.22f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.30f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(palette.glassTintTop.copy(alpha = 0.22f))
    }
    NudgeyTooltip(text = contentDescription) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(48.dp)
                .testTag(testTag)
                .then(surface)
                .clip(CircleShape)
                .nudgeyFocusRing(CircleShape),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) palette.textHigh else palette.textLow.copy(alpha = 0.45f),
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
private fun NotificationFilters(
    selected: NotificationCategory?,
    counts: NotificationFilterCounts,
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
                    .nudgeyFocusRing(shape)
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
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = counts.countFor(category).toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (isSelected) palette.onAccent else palette.textLow,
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
private fun NotificationFeed(
    state: NotificationsUiState,
    feed: NotificationFeed,
    selectedCategory: NotificationCategory?,
    listState: androidx.compose.foundation.lazy.LazyListState,
    selectedId: String?,
    bottomContentPadding: Dp,
    backdrop: Backdrop,
    permissionBanner: (@Composable () -> Unit)?,
    isActionAvailable: (NotificationAction) -> Boolean,
    arrowOpensDestination: Boolean,
    onOpen: (AppNotification) -> Unit,
    onViewDetail: (AppNotification) -> Unit,
    onAction: (AppNotification) -> Unit,
    onDismissAction: (AppNotification) -> Unit,
    onSetRead: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
    onViewAll: () -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("notifications_feed"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            bottom = bottomContentPadding + NudgeySpacing.XXLarge,
        ),
    ) {
        if (permissionBanner != null) {
            item(key = "permission-banner") {
                AnimatedVisibility(
                    visible = !state.permissionPromptDismissed,
                    enter = fadeIn(nudgeyTween()) + slideInVertically(nudgeyTween()) { -it / 4 },
                    exit = fadeOut(nudgeyTween()) + slideOutVertically(nudgeyTween()) { -it / 4 },
                ) {
                    permissionBanner()
                }
            }
        }
        if (state.notifications.isNotEmpty() && !feed.isEmpty) {
            item(key = "attention-summary") {
                AttentionSummary(feed)
            }
        }
        if (feed.isEmpty) {
            item(key = "empty-category") {
                CategoryEmptyState(
                    category = selectedCategory,
                    onViewAll = onViewAll,
                )
            }
            return@LazyColumn
        }
        feed.sections.forEach { section ->
            stickyHeader(key = "section-${section.section.name}") {
                NotificationSectionHeader(section, sleeping = state.quietHoursActive)
            }
            if (section.section == NotificationSection.EARLIER) {
                section.dayGroups.forEach { dayGroup ->
                    item(key = "day-${dayGroup.bucket.name}") {
                        NotificationDayHeader(dayGroup.bucket, sleeping = state.quietHoursActive)
                    }
                    dayGroup.clusters.forEach { cluster ->
                        notificationCluster(
                            cluster = cluster,
                            severity = notificationSeverity(section.section),
                            sleeping = state.quietHoursActive,
                            state = state,
                            backdrop = backdrop,
                            selectedId = selectedId,
                            isActionAvailable = isActionAvailable,
                            arrowOpensDestination = arrowOpensDestination,
                            onOpen = onOpen,
                            onViewDetail = onViewDetail,
                            onAction = onAction,
                            onDismissAction = onDismissAction,
                            onSetRead = onSetRead,
                            onDelete = onDelete,
                        )
                    }
                }
            } else {
                section.clusters.forEach { cluster ->
                    notificationCluster(
                        cluster = cluster,
                        severity = notificationSeverity(section.section),
                        sleeping = state.quietHoursActive,
                        state = state,
                        backdrop = backdrop,
                        selectedId = selectedId,
                        isActionAvailable = isActionAvailable,
                        arrowOpensDestination = arrowOpensDestination,
                        onOpen = onOpen,
                        onViewDetail = onViewDetail,
                        onAction = onAction,
                        onDismissAction = onDismissAction,
                        onSetRead = onSetRead,
                        onDelete = onDelete,
                    )
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.notificationCluster(
    cluster: NotificationCluster,
    severity: NotificationSeverity,
    sleeping: Boolean,
    state: NotificationsUiState,
    backdrop: Backdrop,
    selectedId: String?,
    isActionAvailable: (NotificationAction) -> Boolean,
    arrowOpensDestination: Boolean,
    onOpen: (AppNotification) -> Unit,
    onViewDetail: (AppNotification) -> Unit,
    onAction: (AppNotification) -> Unit,
    onDismissAction: (AppNotification) -> Unit,
    onSetRead: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
) {
    items(cluster.notifications, key = { it.id }) { notification ->
        NotificationCard(
            notification = notification,
            severity = severity,
            quietHoursActive = sleeping,
            nowEpochMillis = state.nowEpochMillis,
            backdrop = backdrop,
            selected = notification.id == selectedId,
            permissionGranted = state.permissionGranted,
            actionAvailable = isActionAvailable(notification.action),
            arrowOpensDestination = arrowOpensDestination,
            modifier = Modifier.animateItem(),
            onOpen = { onOpen(notification) },
            onViewDetail = { onViewDetail(notification) },
            onAction = { onAction(notification) },
            onDismissAction = { onDismissAction(notification) },
            onSetRead = { read -> onSetRead(notification.id, read) },
            onDelete = { onDelete(notification.id) },
        )
    }
}

@Composable
private fun NotificationSectionHeader(
    section: NotificationFeedSection,
    sleeping: Boolean = false,
) {
    val palette = nudgeyTheme().palette
    val vineLineAlpha = notificationVineEdgeAlpha(sleeping)
    val itemCount = if (section.section == NotificationSection.EARLIER) {
        section.dayGroups.sumOf { group -> group.clusters.sumOf { it.count } }
    } else {
        section.clusters.sumOf { it.count }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            // A solid band keeps scrolling leaves from bleeding through the
            // pinned header; the spine is redrawn on top of it below.
            .background(nudgeySemanticColors().background)
            .drawBehind {
                // The spine crosses the full header, including its padding, so
                // it meets the cards above and below without a seam.
                val x = NudgeySpacing.XLarge.toPx() + NotificationVineNodeWidth.toPx() / 2f
                drawLine(
                    color = palette.accent.copy(alpha = vineLineAlpha),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.4.dp.toPx(),
                )
            }
            .padding(
                start = NudgeySpacing.XLarge,
                end = NudgeySpacing.XLarge,
                top = NudgeySpacing.Large,
                bottom = NudgeySpacing.XSmall,
            )
            .testTag("notifications_sticky_header"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The vine continues through the band header, with the living marker
        // sitting exactly on the same spine as every leaf card.
        Box(
            modifier = Modifier.width(NotificationVineNodeWidth).fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            NotificationLivingMarker()
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = stringResource(
                when (section.section) {
                    NotificationSection.NEEDS_ATTENTION -> Res.string.notifications_section_needs_attention
                    NotificationSection.WORTH_KNOWING -> Res.string.notifications_section_worth_knowing
                    NotificationSection.EARLIER -> Res.string.notifications_section_earlier
                },
            ),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
        Text(
            text = itemCount.toString(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textLow,
        )
    }
}

@Composable
private fun NotificationDayHeader(bucket: NotificationDayBucket, sleeping: Boolean = false) {
    val palette = nudgeyTheme().palette
    val vineLineAlpha = notificationVineEdgeAlpha(sleeping)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .drawBehind {
                // Carry the spine through the day label instead of breaking it
                // between the section band and the first leaf.
                val x = NudgeySpacing.XLarge.toPx() + NotificationVineNodeWidth.toPx() / 2f
                drawLine(
                    color = palette.accent.copy(alpha = vineLineAlpha),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.4.dp.toPx(),
                )
            }
            .padding(
                start = NudgeySpacing.XLarge,
                end = NudgeySpacing.XLarge,
                top = NudgeySpacing.Medium,
                bottom = NudgeySpacing.XSmall,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.width(NotificationVineNodeWidth))
        Text(
            text = stringResource(
                when (bucket) {
                    NotificationDayBucket.TODAY -> Res.string.notifications_group_today
                    NotificationDayBucket.YESTERDAY -> Res.string.notifications_group_yesterday
                    NotificationDayBucket.OLDER -> Res.string.notifications_group_older
                },
            ),
            modifier = Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textMid,
        )
    }
}

@Composable
private fun AttentionSummary(feed: NotificationFeed) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val visibleUnread = feed.needsAttentionCount + feed.worthKnowingCount
    val hasUnread = visibleUnread > 0
    val title = when {
        !hasUnread -> stringResource(Res.string.notifications_attention_none_title)
        feed.needsAttentionCount > 0 -> pluralStringResource(
            Res.plurals.notifications_attention_title,
            feed.needsAttentionCount,
            feed.needsAttentionCount,
        )
        else -> pluralStringResource(
            Res.plurals.notifications_new_updates,
            feed.worthKnowingCount,
            feed.worthKnowingCount,
        )
    }
    val body = when {
        !hasUnread -> stringResource(Res.string.notifications_attention_none_body)
        feed.needsAttentionCount > 0 -> stringResource(
            Res.string.notifications_attention_body,
            feed.worthKnowingCount,
            visibleUnread,
        )
        else -> pluralStringResource(
            Res.plurals.notifications_unread_count,
            visibleUnread,
            visibleUnread,
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.XSmall)
            .nudgeyStaticGlass(
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.70f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.62f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.14f),
                        palette.accent.copy(alpha = 0.24f),
                    ),
                ),
                shadowRadius = 8.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium)
            .testTag("notifications_attention_summary"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NotificationAttentionPond(
            category = com.littlebridge.nudgey.core.domain.notification.NotificationCategory.REMINDER,
            active = hasUnread,
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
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

/** Horizontal tug distance that earns the card's action on release. */
private val NotificationTugThreshold = 120.dp

/** The tug triggers its action only when released at or past the threshold. */
fun tugReleaseTriggers(dragDxPx: Float, thresholdPx: Float): Boolean = dragDxPx >= thresholdPx

@Composable
private fun NotificationCard(
    notification: AppNotification,
    severity: NotificationSeverity = NotificationSeverity.LEAF,
    quietHoursActive: Boolean = false,
    nowEpochMillis: Long,
    backdrop: Backdrop,
    selected: Boolean = false,
    permissionGranted: Boolean,
    actionAvailable: Boolean,
    arrowOpensDestination: Boolean,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
    onViewDetail: () -> Unit,
    onAction: () -> Unit,
    onDismissAction: () -> Unit,
    onSetRead: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    var menuExpanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "notificationPress",
    )
    // Organic silhouettes: Forest leans like a leaf, Ocean swells like a drop.
    val cardShape = if (nudgeyTheme().id.isForest) {
        RoundedCornerShape(topStart = 10.dp, topEnd = 28.dp, bottomEnd = 10.dp, bottomStart = 28.dp)
    } else {
        RoundedCornerShape(topStart = 28.dp, topEnd = 10.dp, bottomEnd = 28.dp, bottomStart = 10.dp)
    }
    val cardRim = when {
        selected -> palette.accent.copy(alpha = 0.72f)
        severity == NotificationSeverity.BUD -> palette.accent.copy(alpha = 0.72f)
        notification.read -> palette.accent.copy(alpha = 0.18f)
        else -> palette.accent.copy(alpha = 0.55f)
    }
    val resolved = remember(notification, permissionGranted, actionAvailable) {
        resolveNotificationActions(notification, permissionGranted, actionAvailable)
    }
    val unreadDescription = stringResource(Res.string.notifications_unread)
    val markLabel = stringResource(
        if (notification.read) Res.string.notifications_mark_unread else Res.string.notifications_mark_read,
    )
    val deleteLabel = stringResource(Res.string.notifications_delete)
    val viewDetailsLabel = stringResource(
        Res.string.notifications_action_for,
        stringResource(Res.string.notifications_view_details),
        notification.title,
    )
    // The arrow only earns its "Open" label when it really runs the
    // destination (compact layout); in the wide two-pane layout it merely
    // selects the detail pane, exactly like the card, so it is labelled
    // "View details" there. Stale reminders never open either way.
    val cardActionLabel = if (resolved.isStale || !arrowOpensDestination) {
        viewDetailsLabel
    } else {
        stringResource(Res.string.notifications_card_action, notification.title)
    }
    // Tug-the-Vine: a long-press drag pulls the leaf outward from its vine.
    // The plain swipe still belongs to SwipeToDismissBox below, and the card
    // tap / arrow keep their HF-130-1 meanings; releasing past the threshold
    // runs the same action as the arrow. Reduced motion gets no tug at all —
    // the trailing buttons are the whole gesture there, as shipped.
    val reduceMotion = rememberReduceMotion()
    var tugOffsetPx by remember(notification.id) { mutableFloatStateOf(0f) }
    val tugThresholdPx = with(LocalDensity.current) { NotificationTugThreshold.toPx() }
    val bowFraction = if (tugThresholdPx > 0f) {
        (tugOffsetPx / tugThresholdPx).coerceIn(0f, 1f)
    } else {
        0f
    }
    val currentOpenTugAction by rememberUpdatedState {
        if (resolved.isStale || !arrowOpensDestination) onViewDetail() else onOpen()
    }
    val tugModifier = if (reduceMotion) {
        Modifier
    } else {
        Modifier.pointerInput(notification.id) {
            detectDragGesturesAfterLongPress(
                onDragStart = { tugOffsetPx = 0f },
                onDrag = { change, dragAmount ->
                    change.consume()
                    tugOffsetPx = (tugOffsetPx + dragAmount.x)
                        .coerceIn(0f, NotificationTugThreshold.toPx())
                },
                onDragEnd = {
                    val triggered = tugReleaseTriggers(
                        dragDxPx = tugOffsetPx,
                        thresholdPx = NotificationTugThreshold.toPx(),
                    )
                    tugOffsetPx = 0f
                    if (triggered) {
                        haptics.perform(NudgeyHaptic.SELECTION)
                        currentOpenTugAction()
                    }
                },
                onDragCancel = { tugOffsetPx = 0f },
            )
        }
    }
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
            .padding(horizontal = NudgeySpacing.XLarge)
            .testTag("notification_card_${notification.id}"),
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
                        .clip(cardShape)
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // The vine is the spine of the whole feed; every card is a leaf
            // hanging from it. Consecutive rows join because the node spans
            // the full item height with no outer vertical gap.
            NotificationVineNode(
                category = notification.category,
                read = notification.read,
                severity = severity,
                sleeping = quietHoursActive,
                bowFraction = bowFraction,
                modifier = Modifier.fillMaxHeight(),
            )
            // The outer column carries the leaf card plus, while a tug is
            // held, the revealed action row underneath it.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp),
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .nudgeyGlassSurface(
                        backdrop = backdrop,
                        shape = cardShape,
                        // FADED recedes the surface only; every text colour
                        // below keeps its full-contrast palette value.
                        tintTop = when {
                            selected -> palette.accent.copy(alpha = 0.20f)
                            severity == NotificationSeverity.FADED -> palette.glassTintTop.copy(alpha = 0.54f)
                            notification.read -> palette.glassTintTop.copy(alpha = 0.72f)
                            else -> lerp(palette.glassTintTop, palette.accent, 0.10f)
                        },
                        tintBottom = when {
                            selected -> palette.accent.copy(alpha = 0.14f)
                            severity == NotificationSeverity.FADED -> palette.glassTintBottom.copy(alpha = 0.50f)
                            notification.read -> palette.glassTintBottom.copy(alpha = 0.68f)
                            else -> lerp(palette.glassTintBottom, palette.accent, 0.06f)
                        },
                        shadowRadius = when {
                            selected -> 12.dp
                            severity == NotificationSeverity.FADED -> 3.dp
                            notification.read -> 6.dp
                            else -> 10.dp
                        },
                        shadowColor = Color.Black.copy(alpha = 0.16f),
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, cardRim),
                    )
                    // Tapping the card opens its detail (the wide detail pane,
                    // or the compact detail dialog); only the trailing arrow
                    // is the explicit "open" that runs the destination. This
                    // matches the two-pane model instead of navigating away
                    // the moment a row is tapped.
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClickLabel = viewDetailsLabel,
                        onClick = onViewDetail,
                    )
                    .nudgeyFocusRing(cardShape)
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
                    }
                    // Long-press tug only; a plain press still taps through
                    // to the clickable above and a plain swipe still belongs
                    // to the SwipeToDismissBox.
                    .then(tugModifier)
                    .padding(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = notification.title,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textHigh,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = relativeTime(notification.createdAtEpochMillis, nowEpochMillis),
                                modifier = Modifier.padding(top = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textLow,
                            )
                            if (!notification.read) {
                                // Reduced motion freezes this as a still dot while
                                // the unread semantics remain identical.
                                NudgeyGlassPulse(
                                    modifier = Modifier
                                        .padding(start = 6.dp, top = 8.dp)
                                        .semantics { contentDescription = unreadDescription },
                                    size = 7.dp,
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
                                        // Keep the 48 dp touch target but place
                                        // the visual glyph on the same optical
                                        // line as the timestamp.
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.TopCenter,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.MoreVert,
                                                contentDescription = stringResource(
                                                    Res.string.notifications_options_for,
                                                    notification.title,
                                                ),
                                                tint = palette.textLow,
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(18.dp),
                                            )
                                        }
                                    }
                                }
                                NotificationOptionsMenu(
                                    expanded = menuExpanded,
                                    notification = notification,
                                    showDismiss = notification.action != NotificationAction.None,
                                    onDismissRequest = { menuExpanded = false },
                                    onViewDetail = onViewDetail,
                                    onSetRead = onSetRead,
                                    onDismissAction = onDismissAction,
                                    onDelete = onDelete,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = notification.description,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = palette.textMid,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    // The arrow is the explicit open in the compact layout; in
                    // the wide two-pane layout it selects the detail pane,
                    // like the card. Vertically centred against the text
                    // block, it adds no empty row.
                    IconButton(
                        onClick = if (resolved.isStale || !arrowOpensDestination) onViewDetail else onOpen,
                        modifier = Modifier
                            .size(40.dp)
                            .nudgeyFocusRing(CircleShape)
                            .testTag("notification_arrow_${notification.id}"),
                    ) {
                        // A quiet, theme-tinted disc gives the arrow a visible
                        // relationship with the leaf without adding a row.
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (notification.read) {
                                        palette.accent.copy(alpha = 0.06f)
                                    } else {
                                        palette.accent.copy(alpha = 0.14f)
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = cardActionLabel,
                                tint = if (notification.read) palette.textMid else palette.accentInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                // A bud always shows its actions; leaves and faded items
                // keep theirs in the detail view and the options menu.
                if (severity == NotificationSeverity.BUD) {
                    NotificationResolvedActions(
                        resolved = resolved,
                        notificationTitle = notification.title,
                        onViewDetail = onViewDetail,
                        onAction = onAction,
                        onDismissAction = onDismissAction,
                    )
                }
            }
            // While the vine is tugged, its actions surface under the leaf.
            // The secondary button is the existing dismiss (mark read): no
            // snooze/remind-later backend exists for history items, so the
            // label stays truthful instead of promising a wake-up.
            if (!reduceMotion && tugOffsetPx > 0f) {
                val tugOpenLabel = stringResource(
                    if (resolved.isStale || !arrowOpensDestination) {
                        Res.string.notifications_view_details
                    } else {
                        Res.string.notifications_action_open
                    },
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.testTag("notification_tug_open_${notification.id}")) {
                        NotificationActionButton(
                            label = tugOpenLabel,
                            contentDescription = stringResource(
                                Res.string.notifications_action_for,
                                tugOpenLabel,
                                notification.title,
                            ),
                            onClick = currentOpenTugAction,
                        )
                    }
                    val tugDismissLabel = stringResource(Res.string.notifications_dismiss)
                    val tugDismissDescription = stringResource(
                        Res.string.notifications_action_for,
                        tugDismissLabel,
                        notification.title,
                    )
                    TextButton(
                        onClick = onDismissAction,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("notification_tug_dismiss_${notification.id}")
                            .semantics { contentDescription = tugDismissDescription },
                    ) {
                        Text(
                            text = tugDismissLabel,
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

@Composable
private fun NotificationResolvedActions(
    resolved: ResolvedNotificationActions,
    notificationTitle: String,
    onViewDetail: () -> Unit,
    onAction: () -> Unit,
    onDismissAction: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val primary = resolved.primary ?: return
    val primaryLabel = stringResource(primary.label())
    Row(
        modifier = Modifier.padding(top = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NotificationActionButton(
            label = primaryLabel,
            contentDescription = stringResource(
                Res.string.notifications_action_for,
                primaryLabel,
                notificationTitle,
            ),
            onClick = if (primary == NotificationPrimaryAction.VIEW_DETAIL) onViewDetail else onAction,
        )
        val secondary = resolved.secondary
        if (secondary == NotificationPrimaryAction.DISMISS) {
            val dismissLabel = stringResource(Res.string.notifications_dismiss)
            val dismissDescription = stringResource(
                Res.string.notifications_action_for,
                dismissLabel,
                notificationTitle,
            )
            TextButton(
                onClick = onDismissAction,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = dismissDescription },
            ) {
                Text(
                    text = dismissLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
            }
        }
    }
    resolved.staleReason?.let { reason ->
        Text(
            text = stringResource(
                when (reason) {
                    NotificationStaleReason.PERMISSION_REVOKED ->
                        Res.string.notifications_stale_permission
                    NotificationStaleReason.DESTINATION_UNAVAILABLE ->
                        Res.string.notifications_stale_destination
                },
            ),
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textLow,
        )
    }
}

@Composable
private fun NotificationOptionsMenu(
    expanded: Boolean,
    notification: AppNotification,
    showDismiss: Boolean,
    onDismissRequest: () -> Unit,
    onViewDetail: () -> Unit,
    onSetRead: (Boolean) -> Unit,
    onDismissAction: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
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
                    text = stringResource(Res.string.notifications_view_details),
                    color = palette.textHigh,
                )
            },
            modifier = Modifier.testTag("notification_view_details_${notification.id}"),
            onClick = {
                onViewDetail()
                onDismissRequest()
            },
        )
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
                onDismissRequest()
            },
        )
        if (showDismiss) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.notifications_dismiss), color = palette.textHigh) },
                onClick = {
                    onDismissAction()
                    onDismissRequest()
                },
            )
        }
        DropdownMenuItem(
            text = { Text(stringResource(Res.string.notifications_delete), color = palette.danger) },
            onClick = {
                onDelete()
                onDismissRequest()
            },
        )
    }
}

@Composable
private fun NotificationCategoryTile(
    category: NotificationCategory,
    size: Dp,
    contentDescription: String? = null,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.accent.copy(alpha = 0.11f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = category.icon(),
            contentDescription = contentDescription,
            tint = categoryAccent(category),
            modifier = Modifier.size(size * 0.50f),
        )
    }
}

@Composable
private fun NotificationCountPill(count: Int) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .clip(NudgeyRadius.PillShape)
            .background(palette.accent.copy(alpha = 0.13f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = pluralStringResource(
                Res.plurals.notifications_cluster_count,
                count,
                count,
            ),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.accentInk,
        )
    }
}

@Composable
private fun NotificationDetailDialog(
    notification: AppNotification,
    nowEpochMillis: Long,
    permissionGranted: Boolean,
    isActionAvailable: (NotificationAction) -> Boolean,
    backdrop: Backdrop,
    onClose: () -> Unit,
    onAction: (AppNotification) -> Unit,
    onDismissAction: (AppNotification) -> Unit,
    onSetRead: (String, Boolean) -> Unit,
    onDelete: (AppNotification) -> Unit,
) {
    val palette = nudgeyTheme().palette
    val resolved = remember(notification, permissionGranted, isActionAvailable) {
        resolveNotificationActions(
            notification = notification,
            permissionGranted = permissionGranted,
            actionAvailable = isActionAvailable(notification.action),
        )
    }
    NudgeyGlassDialog(
        title = notification.title,
        onDismiss = onClose,
        closeContentDescription = stringResource(Res.string.notifications_back_to_list),
        closeIcon = Icons.Outlined.Close,
        backdrop = backdrop,
        modifier = Modifier.testTag("notification_detail_dialog"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NotificationCategoryTile(category = notification.category, size = 38.dp)
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column {
                Text(
                    text = stringResource(notification.category.label()),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMid,
                )
                Text(
                    text = relativeTime(notification.createdAtEpochMillis, nowEpochMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textLow,
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Text(
            text = notification.description,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
            color = palette.textMid,
        )
        resolved.staleReason?.let { reason ->
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(
                    when (reason) {
                        NotificationStaleReason.PERMISSION_REVOKED ->
                            Res.string.notifications_stale_permission
                        NotificationStaleReason.DESTINATION_UNAVAILABLE ->
                            Res.string.notifications_stale_destination
                    },
                ),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textLow,
            )
        }
        val primary = resolved.primary
        when {
            primary != null && primary != NotificationPrimaryAction.VIEW_DETAIL -> {
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val primaryLabel = stringResource(primary.label())
                    NotificationActionButton(
                        label = primaryLabel,
                        contentDescription = stringResource(
                            Res.string.notifications_action_for,
                            primaryLabel,
                            notification.title,
                        ),
                        onClick = { onAction(notification) },
                    )
                    if (resolved.secondary == NotificationPrimaryAction.DISMISS) {
                        val dismissLabel = stringResource(Res.string.notifications_dismiss)
                        val dismissDescription = stringResource(
                            Res.string.notifications_action_for,
                            dismissLabel,
                            notification.title,
                        )
                        TextButton(
                            onClick = { onDismissAction(notification) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = dismissDescription },
                        ) {
                            Text(
                                text = dismissLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textMid,
                            )
                        }
                    }
                }
            }
            resolved.staleReason != null -> {
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                val dismissLabel = stringResource(Res.string.notifications_dismiss)
                NotificationActionButton(
                    label = dismissLabel,
                    contentDescription = stringResource(
                        Res.string.notifications_action_for,
                        dismissLabel,
                        notification.title,
                    ),
                    onClick = { onDismissAction(notification) },
                )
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
}

@Composable
private fun NotificationDetailPane(
    notification: AppNotification?,
    nowEpochMillis: Long,
    permissionGranted: Boolean,
    isActionAvailable: (NotificationAction) -> Boolean,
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

    val resolved = remember(notification, permissionGranted, isActionAvailable) {
        resolveNotificationActions(
            notification = notification,
            permissionGranted = permissionGranted,
            actionAvailable = isActionAvailable(notification.action),
        )
    }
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
                        color = palette.textMid,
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
            val primary = resolved.primary
            if (primary != null && primary != NotificationPrimaryAction.VIEW_DETAIL) {
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val primaryLabel = stringResource(primary.label())
                    NotificationActionButton(
                        label = primaryLabel,
                        contentDescription = stringResource(
                            Res.string.notifications_action_for,
                            primaryLabel,
                            notification.title,
                        ),
                        onClick = { onAction(notification) },
                    )
                    if (resolved.secondary == NotificationPrimaryAction.DISMISS) {
                        val dismissLabel = stringResource(Res.string.notifications_dismiss)
                        val dismissDescription = stringResource(
                            Res.string.notifications_action_for,
                            dismissLabel,
                            notification.title,
                        )
                        TextButton(
                            onClick = { onDismissAction(notification) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = dismissDescription },
                        ) {
                            Text(
                                text = dismissLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textMid,
                            )
                        }
                    }
                }
            } else if (resolved.secondary == NotificationPrimaryAction.DISMISS) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                val dismissLabel = stringResource(Res.string.notifications_dismiss)
                NotificationActionButton(
                    label = dismissLabel,
                    contentDescription = stringResource(
                        Res.string.notifications_action_for,
                        dismissLabel,
                        notification.title,
                    ),
                    onClick = { onDismissAction(notification) },
                )
            }
            resolved.staleReason?.let { reason ->
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Text(
                    text = stringResource(
                        when (reason) {
                            NotificationStaleReason.PERMISSION_REVOKED ->
                                Res.string.notifications_stale_permission
                            NotificationStaleReason.DESTINATION_UNAVAILABLE ->
                                Res.string.notifications_stale_destination
                        },
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textLow,
                )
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
private fun NotificationActionButton(
    label: String,
    onClick: () -> Unit,
    contentDescription: String? = null,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(NudgeyRadius.PillShape)
            .background(palette.accent)
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .semantics {
                if (contentDescription != null) this.contentDescription = contentDescription
            }
            .clickable(role = Role.Button, onClick = onClick)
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
            .clickable(role = Role.Button, onClick = onClick)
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

private fun NotificationPrimaryAction.label(): StringResource = when (this) {
    NotificationPrimaryAction.OPEN_ACTIVITY -> Res.string.notifications_action_open
    NotificationPrimaryAction.START_ACTIVITY -> Res.string.notifications_action_start
    NotificationPrimaryAction.START_FOCUS -> Res.string.notifications_action_start_focus
    NotificationPrimaryAction.VIEW_PROGRESS -> Res.string.notifications_action_view_progress
    NotificationPrimaryAction.VIEW_DETAIL -> Res.string.notifications_view
    NotificationPrimaryAction.DISMISS -> Res.string.notifications_dismiss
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
