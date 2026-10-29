package com.littlebridge.nudgey.feature.activities

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassSnackbarHost
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ActivityDetailScreen(
    activityId: String?,
    onBack: () -> Unit,
    onStartActivity: (String) -> Unit,
    onShare: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActivityDetailViewModel = koinViewModel(),
) {
    val activity = ActivityCatalog.find(activityId)
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val favoriteError = stringResource(Res.string.activity_favorite_error)

    LaunchedEffect(state.error) {
        if (state.error == ActivityUiError.FAVORITE_FAILED) {
            snackbar.showSnackbar(favoriteError)
            viewModel.dismissError()
        }
    }

    ActivityPage(modifier = modifier) {
        if (activity == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(18.dp),
            ) {
                ActivityTopBar(onBack = onBack)
                Spacer(modifier = Modifier.height(24.dp))
                ActivityEmptyState(
                    title = stringResource(Res.string.activity_not_found),
                    body = stringResource(Res.string.activity_not_found_body),
                )
            }
            return@ActivityPage
        }

        val title = stringResource(activity.title)
        val shortDescription = stringResource(activity.shortDescription)
        val duration = stringResource(Res.string.activity_minutes, activity.durationMinutes)
        val shareText = stringResource(
            Res.string.activity_share_message,
            title,
            shortDescription,
        )
        var starting by remember(activity.id) { mutableStateOf(false) }
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { starting = false }
        val listState = rememberLazyListState()
        val scrolled by remember {
            derivedStateOf {
                listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 120
            }
        }
        val topBarColor by animateColorAsState(
            targetValue = if (scrolled) ActivityColors.Background else Color.Transparent,
            label = "detailTopBar",
        )
        val detailBackdrop = LocalActivityGlassBackdrop.current
        val topBarBacking = if (scrolled) {
            Modifier.background(ActivityColors.Background.copy(alpha = 0.98f))
        } else {
            Modifier
        }
        val topBarSurface = if (scrolled && detailBackdrop != null) {
            Modifier.nudgeyGlassSurface(
                backdrop = detailBackdrop,
                shape = RoundedCornerShape(0.dp),
                tintTop = ActivityColors.Background.copy(alpha = 0.96f),
                tintBottom = ActivityColors.Background.copy(alpha = 1f),
                blurRadius = 12.dp,
                lensHeight = 12.dp,
                lensAmount = 16.dp,
                shadowRadius = 10.dp,
                shadowColor = Color.Black.copy(alpha = 0.28f),
                sheenAlpha = 0.06f,
                veilAlpha = 0f,
            )
        } else {
            Modifier.background(topBarColor)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(328.dp)) {
                    ActivityImage(
                        resource = activity.image,
                        modifier = Modifier.fillMaxSize(),
                        overlay = false,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color(0x6603130F),
                                    0.46f to Color.Transparent,
                                    0.78f to ActivityColors.Background.copy(alpha = 0.74f),
                                    1f to ActivityColors.Background,
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ActivityColors.Lime),
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = activity.icon,
                                contentDescription = null,
                                tint = ActivityColors.Background,
                                modifier = Modifier.size(25.dp),
                            )
                        }
                        ActivityPill(
                            text = duration,
                            icon = Icons.Outlined.Schedule,
                        )
                    }
                }
            }
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 38.sp,
                            lineHeight = 42.sp,
                        ),
                        color = ActivityColors.Text,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = shortDescription,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                        color = ActivityColors.TextMuted,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    ActivityMetrics(
                        duration = duration,
                        energy = stringResource(activity.energy.label),
                        bestTime = stringResource(activity.bestTime.label),
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = stringResource(Res.string.activity_why),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        ),
                        color = ActivityColors.Text,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(activity.whyItHelps),
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                        color = ActivityColors.TextMuted,
                    )
                    Spacer(modifier = Modifier.height(26.dp))
                    Text(
                        text = stringResource(Res.string.activity_steps),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        ),
                        color = ActivityColors.Text,
                    )
                    Spacer(modifier = Modifier.height(15.dp))
                }
            }
            itemsIndexed(activity.steps) { index, step ->
                ActivityStepRow(
                    number = index + 1,
                    title = stringResource(step.title),
                    body = stringResource(step.body),
                    isLast = index == activity.steps.lastIndex,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            }
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = ActivityColors.Lime,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.activity_tips),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                            ),
                            color = ActivityColors.Text,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    activity.tips.forEach { tip ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = stringResource(Res.string.activity_tip_bullet),
                                style = MaterialTheme.typography.bodyLarge,
                                color = ActivityColors.Lime,
                            )
                            Spacer(modifier = Modifier.width(9.dp))
                            Text(
                                text = stringResource(tip),
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                                color = ActivityColors.TextMuted,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .then(topBarBacking)
                .then(topBarSurface)
                .statusBarsPadding()
                .padding(top = 10.dp),
        ) {
            ActivityTopBar(
                onBack = onBack,
                title = if (scrolled) title else null,
                favoriteSelected = activity.id in state.favoriteIds,
                onFavoriteClick = { viewModel.toggleFavorite(activity.id) },
                onShareClick = { onShare(title, shareText) },
            )
        }

        val dockBackdrop = LocalActivityGlassBackdrop.current
        val dockShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        val dockSurface = if (dockBackdrop != null) {
            Modifier.nudgeyGlassSurface(
                backdrop = dockBackdrop,
                shape = dockShape,
                tintTop = ActivityColors.Background.copy(alpha = 0.52f),
                tintBottom = ActivityColors.Background.copy(alpha = 0.78f),
                blurRadius = 14.dp,
                lensHeight = 16.dp,
                lensAmount = 20.dp,
                shadowRadius = 14.dp,
                shadowColor = Color.Black.copy(alpha = 0.32f),
                sheenAlpha = 0.06f,
                veilAlpha = 0f,
            )
        } else {
            Modifier.background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, ActivityColors.Background.copy(alpha = 0.96f), ActivityColors.Background),
                ),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .then(dockSurface)
                .clip(dockShape)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            ActivityPrimaryButton(
                label = stringResource(Res.string.activity_start),
                icon = Icons.Filled.PlayArrow,
                enabled = !starting,
                onClick = {
                    if (!starting) {
                        starting = true
                        onStartActivity(activity.id)
                    }
                },
            )
        }
        NudgeyGlassSnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp, start = 16.dp, end = 16.dp),
        )
    }
}

@Composable
private fun ActivityMetrics(
    duration: String,
    energy: String,
    bestTime: String,
) {
    val backdrop = LocalActivityGlassBackdrop.current
    val shape = RoundedCornerShape(22.dp)
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = ActivityColors.Surface.copy(alpha = 0.30f),
            tintBottom = ActivityColors.Background.copy(alpha = 0.38f),
            blurRadius = 10.dp,
            lensHeight = 12.dp,
            lensAmount = 18.dp,
            shadowRadius = 12.dp,
            shadowColor = Color.Black.copy(alpha = 0.28f),
        )
    } else {
        Modifier
            .clip(shape)
            .background(ActivityColors.Surface.copy(alpha = 0.9f))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(surface)
            .clip(shape)
            .border(1.dp, ActivityColors.Border.copy(alpha = 0.55f), shape)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        Metric(Icons.Outlined.Schedule, duration, stringResource(Res.string.activity_details_duration))
        Divider()
        Metric(Icons.Outlined.Bolt, energy, stringResource(Res.string.activity_details_energy))
        Divider()
        Metric(Icons.Outlined.WbSunny, bestTime, stringResource(Res.string.activity_details_best_time))
    }
}

@Composable
private fun Metric(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ActivityColors.Lime,
            modifier = Modifier.size(23.dp),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = ActivityColors.Text,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ActivityColors.TextFaint,
        )
    }
}

@Composable
private fun Divider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(48.dp)
            .background(ActivityColors.Border.copy(alpha = 0.45f)),
    )
}

@Composable
private fun ActivityStepRow(
    number: Int,
    title: String,
    body: String,
    isLast: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(37.dp)
                    .nudgeyStaticGlass(
                        shape = CircleShape,
                        tintTop = if (isLast) ActivityColors.LimeBright.copy(alpha = 0.92f) else ActivityColors.Lime.copy(alpha = 0.92f),
                        tintBottom = ActivityColors.Lime.copy(alpha = 0.78f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.34f),
                                ActivityColors.Lime.copy(alpha = 0.55f),
                            ),
                        ),
                        shadowRadius = 6.dp,
                        sheenAlpha = 0.12f,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ActivityColors.Background,
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(58.dp)
                        .background(ActivityColors.Border.copy(alpha = 0.75f)),
                )
            }
        }
        Spacer(modifier = Modifier.width(15.dp))
        Column(modifier = Modifier.padding(top = 4.dp, bottom = if (isLast) 0.dp else 14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                ),
                color = ActivityColors.Text,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                color = ActivityColors.TextMuted,
            )
        }
    }
}
