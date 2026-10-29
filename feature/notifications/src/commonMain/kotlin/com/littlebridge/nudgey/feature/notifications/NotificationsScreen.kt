package com.littlebridge.nudgey.feature.notifications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassCircle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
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

private object NotificationColors {
    val Background = Color(0xFF03130F)
    val Surface = Color(0xFF071D16)
    val Elevated = Color(0xFF0B291E)
    val Border = Color(0xFF126B43)
    val Lime = Color(0xFFA3F75A)
    val Text = Color(0xFFF4F8F4)
    val Muted = Color(0xFFB8C7BD)
    val Faint = Color(0xFF84978C)
    val Error = Color(0xFFFF6B75)
}

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onAction: (NotificationAction) -> Unit,
    onOpenRecommendation: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotificationsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(viewModel) {
        viewModel.actions.collect(onAction)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermission()
    }

    val glassBackdrop = rememberLayerBackdrop()
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(NotificationColors.Background, Color(0xFF071B14), NotificationColors.Background),
                    ),
                )
                .layerBackdrop(glassBackdrop),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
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

            val showFilters = state.permissionGranted || state.hasNotifications
            if (showFilters) {
                NotificationFilters(
                    selected = state.selectedCategory,
                    onSelect = viewModel::selectCategory,
                    backdrop = glassBackdrop,
                )
            }

            when {
                !state.loaded -> NotificationsLoading()
                state.failed && !state.hasNotifications -> NotificationsError(onRetry = viewModel::retry)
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
                        listState = listState,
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
                        listState = listState,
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

    if (state.clearAllDialogVisible) {
        NudgeyGlassDialog(
            title = stringResource(Res.string.notifications_clear_all_title),
            onDismiss = viewModel::dismissClearAll,
            closeContentDescription = stringResource(Res.string.notifications_cancel),
            closeIcon = Icons.Outlined.Close,
            backdrop = glassBackdrop,
            tintTop = NotificationColors.Elevated.copy(alpha = 0.97f),
            tintBottom = NotificationColors.Background.copy(alpha = 0.99f),
            fallbackTop = NotificationColors.Elevated,
            fallbackBottom = NotificationColors.Background,
            borderBrush = Brush.verticalGradient(
                listOf(
                    NotificationColors.Lime.copy(alpha = 0.35f),
                    NotificationColors.Border.copy(alpha = 0.50f),
                ),
            ),
            titleColor = NotificationColors.Text,
            closeTint = NotificationColors.Muted,
        ) {
            Text(
                text = stringResource(Res.string.notifications_clear_all_body),
                style = MaterialTheme.typography.bodyMedium,
                color = NotificationColors.Muted,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = viewModel::dismissClearAll) {
                    Text(
                        text = stringResource(Res.string.notifications_cancel),
                        color = NotificationColors.Lime,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = viewModel::confirmClearAll) {
                    Text(
                        text = stringResource(Res.string.notifications_clear),
                        color = NotificationColors.Error,
                    )
                }
            }
        }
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
    var menuExpanded by remember { mutableStateOf(false) }
    val backSurface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = NotificationColors.Surface.copy(alpha = 0.30f),
            tintBottom = NotificationColors.Background.copy(alpha = 0.38f),
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(NotificationColors.Surface.copy(alpha = 0.9f))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .then(backSurface)
                .clip(CircleShape)
                .border(1.dp, NotificationColors.Border.copy(alpha = 0.75f), CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowBack,
                contentDescription = stringResource(Res.string.notifications_back),
                tint = NotificationColors.Text,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(Res.string.notifications_title),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Text,
        )
        if (showOverflow) {
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .nudgeyStaticGlass(
                            shape = CircleShape,
                            tintTop = NotificationColors.Surface.copy(alpha = 0.22f),
                            tintBottom = NotificationColors.Background.copy(alpha = 0.30f),
                            shadowRadius = 4.dp,
                            sheenAlpha = 0.04f,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = stringResource(Res.string.notifications_options),
                        tint = NotificationColors.Text,
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.nudgeyStaticGlass(
                        shape = RoundedCornerShape(18.dp),
                        tintTop = NotificationColors.Elevated.copy(alpha = 0.96f),
                        tintBottom = NotificationColors.Background.copy(alpha = 0.98f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.16f),
                                NotificationColors.Border.copy(alpha = 0.50f),
                            ),
                        ),
                        shadowRadius = 18.dp,
                        sheenAlpha = 0.05f,
                    ),
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.notifications_mark_all_read), color = NotificationColors.Text) },
                        onClick = {
                            onMarkAllRead()
                            menuExpanded = false
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.notifications_clear_all), color = NotificationColors.Error) },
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
    val filters = listOf<Pair<NotificationCategory?, StringResource>>(
        null to Res.string.notifications_filter_all,
        NotificationCategory.REMINDER to Res.string.notifications_filter_reminders,
        NotificationCategory.UPDATE to Res.string.notifications_filter_updates,
        NotificationCategory.TIP to Res.string.notifications_filter_tips,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(horizontal = 18.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filters.forEach { (category, label) ->
            val isSelected = selected == category
            val container by animateColorAsState(
                targetValue = if (isSelected) NotificationColors.Lime else NotificationColors.Surface,
                animationSpec = tween(180),
                label = "notificationFilterFill",
            )
            val content by animateColorAsState(
                targetValue = if (isSelected) NotificationColors.Background else NotificationColors.Muted,
                animationSpec = tween(180),
                label = "notificationFilterContent",
            )
            val shape = RoundedCornerShape(50)
            val chipSurface = if (!isSelected && backdrop != null) {
                Modifier.nudgeyGlassPill(
                    backdrop = backdrop,
                    shape = shape,
                    tintTop = NotificationColors.Surface.copy(alpha = 0.30f),
                    tintBottom = NotificationColors.Background.copy(alpha = 0.38f),
                    shadowRadius = 6.dp,
                )
            } else {
                Modifier.background(container)
            }
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .then(chipSurface)
                    .clip(shape)
                    .border(
                        1.dp,
                        if (isSelected) NotificationColors.Lime else NotificationColors.Border.copy(alpha = 0.55f),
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
}

@Composable
private fun PermissionFeed(
    state: NotificationsUiState,
    listState: androidx.compose.foundation.lazy.LazyListState,
    backdrop: Backdrop?,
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
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
    ) {
        item {
            AnimatedVisibility(
                visible = !state.permissionPromptDismissed,
                enter = fadeIn() + slideInVertically { -it / 4 },
                exit = fadeOut() + slideOutVertically { -it / 4 },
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
            notificationGroups(state) { group, notifications ->
                item(key = "header-${group.kind}") {
                    GroupHeader(group)
                }
                items(notifications, key = { it.id }) { notification ->
                    NotificationCard(
                        notification = notification,
                        nowEpochMillis = state.nowEpochMillis,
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
    val shape = RoundedCornerShape(20.dp)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = NotificationColors.Elevated.copy(alpha = 0.30f),
            tintBottom = NotificationColors.Surface.copy(alpha = 0.38f),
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
                    listOf(NotificationColors.Elevated, NotificationColors.Surface),
                ),
            )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .then(surface)
            .clip(shape)
            .border(1.dp, NotificationColors.Lime.copy(alpha = 0.35f), shape)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(NotificationColors.Lime.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = NotificationColors.Lime,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.notifications_permission_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = NotificationColors.Text,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(
                        if (canRequest) Res.string.notifications_permission_body
                        else Res.string.notifications_permission_blocked,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = NotificationColors.Muted,
                )
                Spacer(modifier = Modifier.height(10.dp))
                NotificationActionButton(
                    label = stringResource(
                        if (canRequest) Res.string.notifications_enable else Res.string.notifications_open_settings,
                    ),
                    onClick = if (canRequest) onEnable else onOpenSettings,
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(Res.string.notifications_dismiss),
                    tint = NotificationColors.Muted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun NotificationFeed(
    state: NotificationsUiState,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onOpen: (AppNotification) -> Unit,
    onAction: (AppNotification) -> Unit,
    onDismissAction: (AppNotification) -> Unit,
    onSetRead: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
    ) {
        notificationGroups(state) { group, notifications ->
            item(key = "header-${group.kind}") {
                GroupHeader(group)
            }
            items(notifications, key = { it.id }) { notification ->
                NotificationCard(
                    notification = notification,
                    nowEpochMillis = state.nowEpochMillis,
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(NotificationColors.Lime),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(group.label),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Text,
        )
    }
}

@Composable
private fun NotificationCard(
    notification: AppNotification,
    nowEpochMillis: Long,
    onOpen: () -> Unit,
    onAction: () -> Unit,
    onDismissAction: () -> Unit,
    onSetRead: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val actionLabel = notification.action.actionLabel()
    val unreadDescription = stringResource(Res.string.notifications_unread)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (notification.read) {
                    Brush.verticalGradient(
                        listOf(
                            NotificationColors.Surface.copy(alpha = 0.70f),
                            NotificationColors.Surface.copy(alpha = 0.70f),
                        ),
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xFF113326), NotificationColors.Elevated),
                    )
                },
            )
            .border(
                1.dp,
                if (notification.read) NotificationColors.Border.copy(alpha = 0.4f)
                else NotificationColors.Lime.copy(alpha = 0.40f),
                RoundedCornerShape(20.dp),
            )
            .clickable(onClick = onOpen)
            .padding(13.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(43.dp)
                    .clip(CircleShape)
                    .background(NotificationColors.Lime.copy(alpha = 0.12f)),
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
                        Text(
                            text = stringResource(notification.category.label()),
                            style = MaterialTheme.typography.labelSmall,
                            color = categoryAccent(notification.category),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NotificationColors.Text,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = relativeTime(notification.createdAtEpochMillis, nowEpochMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = NotificationColors.Faint,
                    )
                    if (!notification.read) {
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp, top = 3.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(NotificationColors.Lime)
                                .semantics { contentDescription = unreadDescription },
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = stringResource(Res.string.notifications_options),
                                tint = NotificationColors.Faint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.nudgeyStaticGlass(
                        shape = RoundedCornerShape(18.dp),
                        tintTop = NotificationColors.Elevated.copy(alpha = 0.96f),
                        tintBottom = NotificationColors.Background.copy(alpha = 0.98f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.16f),
                                NotificationColors.Border.copy(alpha = 0.50f),
                            ),
                        ),
                        shadowRadius = 18.dp,
                        sheenAlpha = 0.05f,
                    ),
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(
                                            if (notification.read) Res.string.notifications_mark_unread
                                            else Res.string.notifications_mark_read,
                                        ),
                                        color = NotificationColors.Text,
                                    )
                                },
                                onClick = {
                                    onSetRead(!notification.read)
                                    menuExpanded = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.notifications_delete), color = NotificationColors.Error) },
                                onClick = {
                                    onDelete()
                                    menuExpanded = false
                                },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notification.description,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = NotificationColors.Muted,
                )
                if (actionLabel != null) {
                    Spacer(modifier = Modifier.height(9.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                color = NotificationColors.Muted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationActionButton(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(50))
            .background(NotificationColors.Lime)
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Background,
        )
    }
}

@Composable
private fun PermissionEmptyState(
    canRequest: Boolean,
    onEnable: () -> Unit,
    onOpenSettings: () -> Unit,
    onMaybeLater: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(NotificationsRes.drawable.notifications_bell),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(190.dp),
        )
        Text(
            text = stringResource(Res.string.notifications_stay_loop_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Text,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(
                if (canRequest) Res.string.notifications_stay_loop_body
                else Res.string.notifications_permission_blocked,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = NotificationColors.Muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        BenefitCard()
        Spacer(modifier = Modifier.height(18.dp))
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
                color = NotificationColors.Muted,
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun BenefitCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(20.dp),
                tintTop = NotificationColors.Surface.copy(alpha = 0.84f),
                tintBottom = NotificationColors.Background.copy(alpha = 0.76f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.16f),
                        NotificationColors.Border.copy(alpha = 0.55f),
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = 0.05f,
            )
            .padding(16.dp),
    ) {
        BenefitRow(
            icon = Icons.Outlined.NotificationsActive,
            title = stringResource(Res.string.notifications_benefit_reminders_title),
            body = stringResource(Res.string.notifications_benefit_reminders_body),
        )
        Spacer(modifier = Modifier.height(14.dp))
        BenefitRow(
            icon = Icons.Outlined.Eco,
            title = stringResource(Res.string.notifications_benefit_suggestions_title),
            body = stringResource(Res.string.notifications_benefit_suggestions_body),
        )
        Spacer(modifier = Modifier.height(14.dp))
        BenefitRow(
            icon = Icons.Outlined.BarChart,
            title = stringResource(Res.string.notifications_benefit_progress_title),
            body = stringResource(Res.string.notifications_benefit_progress_body),
        )
    }
}

@Composable
private fun BenefitRow(icon: ImageVector, title: String, body: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(NotificationColors.Lime.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NotificationColors.Lime,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = NotificationColors.Text,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = NotificationColors.Muted,
            )
        }
    }
}

@Composable
private fun AllCaughtUpState(onOpenRecommendation: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(NotificationsRes.drawable.notifications_all_caught_up),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(190.dp)
                .clip(RoundedCornerShape(28.dp)),
        )
        Text(
            text = stringResource(Res.string.notifications_all_caught_up_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Text,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.notifications_all_caught_up_body),
            style = MaterialTheme.typography.bodyMedium,
            color = NotificationColors.Muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(20.dp),
                    tintTop = NotificationColors.Surface.copy(alpha = 0.84f),
                    tintBottom = NotificationColors.Background.copy(alpha = 0.76f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.16f),
                            NotificationColors.Border.copy(alpha = 0.55f),
                        ),
                    ),
                    shadowRadius = 10.dp,
                    sheenAlpha = 0.05f,
                )
                .padding(15.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(Res.string.notifications_explore_title),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = NotificationColors.Text,
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = NotificationColors.Lime,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.notifications_explore_body),
                style = MaterialTheme.typography.bodySmall,
                color = NotificationColors.Muted,
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                items(notificationRecommendations, key = { it.activityId }) { recommendation ->
                    RecommendationCard(
                        recommendation = recommendation,
                        onClick = { onOpenRecommendation(recommendation.activityId) },
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun RecommendationCard(
    recommendation: NotificationRecommendation,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(122.dp)
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(16.dp),
                tintTop = NotificationColors.Elevated.copy(alpha = 0.92f),
                tintBottom = NotificationColors.Background.copy(alpha = 0.94f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.18f),
                        NotificationColors.Border.copy(alpha = 0.50f),
                    ),
                ),
                shadowRadius = 8.dp,
                sheenAlpha = 0.05f,
            )
            .clickable(onClick = onClick),
    ) {
        Image(
            painter = painterResource(recommendation.image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(74.dp),
        )
        Column(modifier = Modifier.padding(9.dp)) {
            Text(
                text = stringResource(recommendation.title),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = NotificationColors.Text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(Res.string.activity_minutes, recommendation.durationMinutes),
                style = MaterialTheme.typography.labelSmall,
                color = NotificationColors.Lime,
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(24.dp),
                    tintTop = NotificationColors.Surface.copy(alpha = 0.84f),
                    tintBottom = NotificationColors.Background.copy(alpha = 0.78f),
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.16f),
                            NotificationColors.Border.copy(alpha = 0.50f),
                        ),
                    ),
                    shadowRadius = 12.dp,
                    sheenAlpha = 0.05f,
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
            imageVector = Icons.Outlined.NotificationsOff,
            contentDescription = null,
            tint = NotificationColors.Lime,
            modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(Res.string.notifications_off_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Text,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.notifications_off_body),
            style = MaterialTheme.typography.bodyMedium,
            color = NotificationColors.Muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(18.dp))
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 20.dp)
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(20.dp),
                tintTop = NotificationColors.Surface.copy(alpha = 0.82f),
                tintBottom = NotificationColors.Background.copy(alpha = 0.78f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.14f),
                        NotificationColors.Border.copy(alpha = 0.50f),
                    ),
                ),
                shadowRadius = 10.dp,
                sheenAlpha = 0.05f,
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Outlined.NotificationsOff,
            contentDescription = null,
            tint = NotificationColors.Lime,
            modifier = Modifier.size(30.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(
                Res.string.notifications_empty_category_title,
                category?.let { stringResource(it.label()) } ?: "",
            ),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Text,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = stringResource(Res.string.notifications_empty_category_body),
            style = MaterialTheme.typography.bodySmall,
            color = NotificationColors.Muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        TextButton(onClick = onViewAll) {
            Text(
                text = stringResource(Res.string.notifications_view_all),
                color = NotificationColors.Lime,
            )
        }
    }
}

@Composable
private fun NotificationsLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = NotificationColors.Lime)
    }
}

@Composable
private fun NotificationsError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.NotificationsOff,
            contentDescription = null,
            tint = NotificationColors.Error,
            modifier = Modifier.size(40.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.notifications_error_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Text,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = stringResource(Res.string.notifications_error_body),
            style = MaterialTheme.typography.bodyMedium,
            color = NotificationColors.Muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(14.dp))
        TextButton(onClick = onRetry) {
            Text(stringResource(Res.string.retry), color = NotificationColors.Lime)
        }
    }
}

@Composable
private fun NotificationPrimaryButton(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(50))
            .background(NotificationColors.Lime)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = NotificationColors.Background,
        )
    }
}

private data class NotificationGroup(
    val kind: Int,
    val label: StringResource,
    val notifications: List<AppNotification>,
)

private fun androidx.compose.foundation.lazy.LazyListScope.notificationGroups(
    state: NotificationsUiState,
    block: androidx.compose.foundation.lazy.LazyListScope.(NotificationGroup, List<AppNotification>) -> Unit,
) {
    val groups = state.visibleNotifications.groupBy { notification ->
        when (notification.createdEpochDay) {
            state.todayEpochDay -> 0
            state.todayEpochDay - 1 -> 1
            else -> 2
        }
    }.entries.sortedBy { it.key }
    groups.forEach { (kind, notifications) ->
        val label = when (kind) {
            0 -> Res.string.notifications_group_today
            1 -> Res.string.notifications_group_yesterday
            else -> Res.string.notifications_group_earlier
        }
        block(NotificationGroup(kind, label, notifications), notifications)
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

private fun categoryAccent(category: NotificationCategory): Color = when (category) {
    NotificationCategory.REMINDER -> NotificationColors.Lime
    NotificationCategory.UPDATE -> Color(0xFFFFC15E)
    NotificationCategory.TIP -> Color(0xFF8BE0B0)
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
