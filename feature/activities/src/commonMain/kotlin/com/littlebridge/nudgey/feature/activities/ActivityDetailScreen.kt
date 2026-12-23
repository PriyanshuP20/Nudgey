package com.littlebridge.nudgey.feature.activities
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.common.AppLinks
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassSnackbarHost
import com.littlebridge.nudgey.core.designsystem.component.nudgeyCardGlass
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.nudgeySharedElement
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun ActivityDetailScreen(
    activityId: String?,
    onBack: () -> Unit,
    onStartActivity: (String) -> Unit,
    onShare: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    sharedTransition: NudgeySharedTransition? = null,
    viewModel: ActivityDetailViewModel = koinViewModel(),
) {
    val palette = nudgeyTheme().palette
    val activity = rememberActivityById(activityId)
    val startOptions = koinInject<ActivityStartOptions>()
    var selectedDuration by rememberSaveable(activity?.id) {
        mutableIntStateOf(activity?.durationMinutes ?: 5)
    }
    val durationOptions = remember(activity?.durationMinutes) {
        (listOf(5, 10, 15, 20, 30) + (activity?.durationMinutes ?: 5))
            .distinct()
            .sorted()
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val favoriteError = stringResource(Res.string.activity_favorite_error)

    LaunchedEffect(state.error) {
        if (state.error == ActivityUiError.FAVORITE_FAILED) {
            snackbar.showSnackbar(favoriteError)
            viewModel.dismissError()
        }
    }

    ActivityPage(modifier = modifier.testTag("activity_detail")) {
        if (activity == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(NudgeySpacing.XLarge),
            ) {
                ActivityTopBar(onBack = onBack)
                Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                ActivityEmptyState(
                    dormant = true,
                    title = stringResource(Res.string.activity_not_found),
                    body = stringResource(Res.string.activity_not_found_body),
                    actionLabel = stringResource(Res.string.activity_back_to_list),
                    onAction = onBack,
                )
            }
            return@ActivityPage
        }

        val title = activity.title.resolve()
        val shortDescription = activity.shortDescription.resolve()
        val shareText = stringResource(
            Res.string.activity_share_message,
            title,
            shortDescription,
            AppLinks.PLAY_STORE,
        )
        var starting by remember(activity.id) { mutableStateOf(false) }
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { starting = false }
        val listState = rememberLazyListState()
        val scrolled by remember {
            derivedStateOf {
                listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 120
            }
        }
        val topBarBackground = MaterialTheme.colorScheme.background
        val topBarColor = animateColorAsState(
            targetValue = if (scrolled) topBarBackground else Color.Transparent,
            animationSpec = nudgeyTween(NudgeyMotion.Fast),
            label = "detailTopBar",
        )
        val detailBackdrop = LocalActivityGlassBackdrop.current
        // Follow the animated colour's alpha instead of popping the backing in
        // at the scroll threshold. Reading it in drawBehind keeps the fade off
        // the composition path.
        val topBarBacking = Modifier.drawBehind {
            drawRect(
                color = topBarBackground,
                alpha = topBarColor.value.alpha * 0.98f,
            )
        }
        val topBarSurface = if (scrolled && detailBackdrop != null) {
            Modifier.nudgeyGlassSurface(
                backdrop = detailBackdrop,
                shape = RoundedCornerShape(0.dp),
                tintTop = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                tintBottom = MaterialTheme.colorScheme.background.copy(alpha = 1f),
                blurRadius = 12.dp,
                lensHeight = 12.dp,
                lensAmount = 16.dp,
                shadowRadius = 10.dp,
                shadowColor = Color.Black.copy(alpha = 0.28f),
                sheenAlpha = palette.glassSheen.alpha,
                veilAlpha = 0f,
            )
        } else {
            Modifier
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            item {
                val oceanArt = oceanActivityArt(activity.id, OceanActivityArtRole.BANNER)
                    ?: oceanActivityArt(activity.id, OceanActivityArtRole.CARD)
                Box(modifier = Modifier.fillMaxWidth().height(328.dp)) {
                    // Keeps the hero populated while the shared element travels
                    // back to its card during a predictive-back gesture.
                    ActivityImage(
                        resource = activity.image,
                        slot = activity.artSlot,
                        oceanArt = oceanArt,
                        modifier = Modifier.fillMaxSize(),
                        overlay = false,
                    )
                    ActivityImage(
                        resource = activity.image,
                        slot = activity.artSlot,
                        oceanArt = oceanArt,
                        modifier = Modifier
                            .fillMaxSize()
                            .nudgeySharedElement(sharedTransition, "activity-art-${activity.id}"),
                        overlay = false,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to MaterialTheme.colorScheme.background.copy(
                                        alpha = if (oceanArt != null) 0.16f else 0.40f,
                                    ),
                                    0.46f to Color.Transparent,
                                    0.78f to MaterialTheme.colorScheme.background.copy(
                                        alpha = if (oceanArt != null) 0.46f else 0.74f,
                                    ),
                                    1f to MaterialTheme.colorScheme.background,
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Large),
                        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(palette.accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = activity.icon,
                                contentDescription = null,
                                tint = palette.onAccent,
                                modifier = Modifier.size(25.dp),
                            )
                        }
                        ActivityPill(
                            text = stringResource(Res.string.activity_minutes, selectedDuration),
                            icon = Icons.Outlined.Schedule,
                        )
                    }
                }
            }
            item {
                Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 38.sp,
                            lineHeight = 42.sp,
                        ),
                        color = palette.textHigh,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    Text(
                        text = shortDescription,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                        color = palette.textMid,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                    ActivityMetrics(
                        duration = stringResource(Res.string.activity_minutes, selectedDuration),
                        energy = stringResource(activity.energy.label),
                        bestTime = stringResource(activity.bestTime.label),
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                    Text(
                        text = stringResource(Res.string.activity_choose_duration),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textHigh,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                    ) {
                        durationOptions.forEach { minutes ->
                            DurationChoice(
                                minutes = minutes,
                                selected = selectedDuration == minutes,
                                onClick = { selectedDuration = minutes },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                    Text(
                        text = stringResource(Res.string.activity_why),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        ),
                        color = palette.textHigh,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    Text(
                        text = activity.whyItHelps.resolve(),
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                        color = palette.textMid,
                    )
                    Spacer(modifier = Modifier.height(26.dp))
                    Text(
                        text = stringResource(Res.string.activity_steps),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        ),
                        color = palette.textHigh,
                    )
                    Spacer(modifier = Modifier.height(15.dp))
                }
            }
            itemsIndexed(activity.steps, key = { _, step -> step.title.hashCode() }) { index, step ->
                ActivityStepRow(
                    number = index + 1,
                    title = step.title.resolve(),
                    body = step.body.resolve(),
                    isLast = index == activity.steps.lastIndex,
                    modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge),
                )
            }
            item {
                Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = palette.accentInk,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                        Text(
                            text = stringResource(Res.string.activity_tips),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                            ),
                            color = palette.textHigh,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    activity.tips.forEach { tip ->
                        Row(
                            modifier = Modifier.padding(vertical = NudgeySpacing.XSmall),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = stringResource(Res.string.activity_tip_bullet),
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.accentInk,
                            )
                            Spacer(modifier = Modifier.width(9.dp))
                            Text(
                                text = tip.resolve(),
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                                color = palette.textMid,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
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
        val dockShape = RoundedCornerShape(topStart = NudgeyRadius.XLarge, topEnd = NudgeyRadius.XLarge)
        val dockSurface = if (dockBackdrop != null) {
            Modifier.nudgeyGlassSurface(
                backdrop = dockBackdrop,
                shape = dockShape,
                tintTop = MaterialTheme.colorScheme.background.copy(alpha = 0.52f),
                tintBottom = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                blurRadius = 14.dp,
                lensHeight = 16.dp,
                lensAmount = 20.dp,
                shadowRadius = 14.dp,
                shadowColor = Color.Black.copy(alpha = 0.32f),
                sheenAlpha = palette.glassSheen.alpha,
                veilAlpha = 0f,
            )
        } else {
            Modifier.background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.96f), MaterialTheme.colorScheme.background),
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
                .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Large),
        ) {
            ActivityPrimaryButton(
                label = stringResource(Res.string.activity_start),
                icon = Icons.Filled.PlayArrow,
                enabled = !starting,
                modifier = Modifier.testTag("activity_start"),
                onClick = {
                    if (!starting) {
                        starting = true
                        startOptions.set(selectedDuration)
                        onStartActivity(activity.id)
                    }
                },
            )
        }
        NudgeyGlassSnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp, start = NudgeySpacing.Large, end = NudgeySpacing.Large),
        )
    }
}

@Composable
private fun DurationChoice(
    minutes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val shape = NudgeyRadius.PillShape
    Box(
        modifier = Modifier
            .testTag("activity_duration_$minutes")
            .clip(shape)
            .background(if (selected) palette.accent else palette.glassTintTop.copy(alpha = 0.45f))
            .border(
                width = 1.dp,
                color = if (selected) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f),
                shape = shape,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp, vertical = NudgeySpacing.Small),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.activity_minutes, minutes),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) palette.onAccent else palette.textHigh,
            maxLines = 1,
        )
    }
}

@Composable
private fun ActivityMetrics(
    duration: String,
    energy: String,
    bestTime: String,
) {
    val palette = nudgeyTheme().palette
    val backdrop = LocalActivityGlassBackdrop.current
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val surface = Modifier.nudgeyCardGlass(
        backdrop = backdrop,
        shape = shape,
        tintTop = palette.glassTintTop.copy(alpha = 0.30f),
        tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(surface)
            .clip(shape)
            .border(1.dp, palette.accent.copy(alpha = 0.28f * 0.55f), shape)
            .padding(vertical = NudgeySpacing.Large),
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
    val palette = nudgeyTheme().palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(23.dp),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textLow,
        )
    }
}

@Composable
private fun Divider() {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(48.dp)
            .background(palette.accent.copy(alpha = 0.28f * 0.45f)),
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
    val palette = nudgeyTheme().palette
    Row(modifier = modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(37.dp)
                    .nudgeyStaticGlass(
                        shape = CircleShape,
                        tintTop = palette.accent.copy(alpha = 0.92f),
                        tintBottom = palette.accent.copy(alpha = 0.78f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.glassBorderTop.copy(alpha = 0.34f),
                                palette.accent.copy(alpha = 0.55f),
                            ),
                        ),
                        shadowRadius = 6.dp,
                        sheenAlpha = palette.glassSheen.alpha,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.onAccent,
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(58.dp)
                        .background(palette.accent.copy(alpha = 0.28f * 0.75f)),
                )
            }
        }
        Spacer(modifier = Modifier.width(15.dp))
        Column(modifier = Modifier.padding(top = NudgeySpacing.XSmall, bottom = if (isLast) 0.dp else 14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                ),
                color = palette.textHigh,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                color = palette.textMid,
            )
        }
    }
}
