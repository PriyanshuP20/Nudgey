package com.littlebridge.nudgey.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.LocalGlassSimplified
import com.littlebridge.nudgey.core.designsystem.component.NudgeyDeferredArt
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.nudgeySpring
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.feature.home.resources.Res as HomeRes
import com.littlebridge.nudgey.feature.home.resources.home_forest_bg
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TodayScreen(
    goal: OnboardingGoal,
    mood: DailyMood?,
    sessionsToday: Int,
    dailyGoalSessions: Int,
    streakDays: Int,
    dateLabel: String,
    missionTitle: String?,
    missionDescription: String?,
    onStartFocus: (Int) -> Unit,
    onOpenActivity: (String) -> Unit,
    onOpenMission: () -> Unit,
    onDismiss: () -> Unit,
    onCheckIn: (DailyMood) -> Unit = {},
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val activities = rememberFeaturedActivities()
    val plan = remember(goal, mood, sessionsToday, dailyGoalSessions, activities) {
        recommendToday(goal, mood, sessionsToday, dailyGoalSessions, activities)
    }
    val reduceMotion = rememberReduceMotion()
    val todayBackdrop = rememberLayerBackdrop()
    val todayScroll = rememberScrollState()
    // Mirror Home: sample the live backdrop at rest, but flatten the glass into
    // an opaque tint while the column drags. Ambient art only fades; it stays
    // mounted so the composition cost is paid once.
    val scrolling by remember { derivedStateOf { todayScroll.isScrollInProgress } }
    val simplifyGlass = scrolling
    val ambientAlpha by animateFloatAsState(
        targetValue = if (scrolling) 0f else 1f,
        animationSpec = tween(motionDuration(NudgeyMotion.Fast, reduceMotion)),
        label = "todayAmbientAlpha",
    )
    val planRim = when (mood) {
        DailyMood.LOW -> palette.accentSecondary
        DailyMood.HIGH -> palette.accent
        DailyMood.STEADY, null -> palette.accentInk
    }

    Box(modifier = modifier.fillMaxSize().background(theme.material.background)) {
        TodayBackdrop(
            modifier = if (simplifyGlass) Modifier else Modifier.layerBackdrop(todayBackdrop),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = ambientAlpha },
        ) {
            NudgeyDeferredArt(modifier = Modifier.fillMaxSize()) {
                OceanWaterLighting(modifier = Modifier.fillMaxSize())
                OceanHomeAquarium(totalFocusSessions = 0, modifier = Modifier.fillMaxSize())
                ForestHomeGrove(totalFocusSessions = 0, modifier = Modifier.fillMaxSize())
            }
        }

        CompositionLocalProvider(LocalGlassSimplified provides simplifyGlass) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(todayScroll)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = NudgeySpacing.XLarge)
                    .padding(top = NudgeySpacing.XXLarge, bottom = NudgeySpacing.XXLarge + bottomContentPadding),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.today_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = palette.textHigh,
                        )
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textMid,
                        )
                    }
                    NudgeyIconButton(
                        icon = Icons.Outlined.Close,
                        contentDescription = stringResource(Res.string.today_dismiss),
                        onClick = onDismiss,
                        modifier = Modifier.testTag("today_dismiss"),
                        tint = palette.textMid,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Text(
                    text = stringResource(goal.labelRes()),
                    modifier = Modifier
                        .clip(NudgeyRadius.PillShape)
                        .background(palette.accent.copy(alpha = 0.14f))
                        .border(1.dp, palette.accent.copy(alpha = 0.32f), NudgeyRadius.PillShape)
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentInk,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))

                TodayEntrance(index = 0) {
                    TodayCheckInRow(
                        mood = mood,
                        backdrop = todayBackdrop,
                        onCheckIn = onCheckIn,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))

                TodayEntrance(index = 1) {
                    TodayCard(
                        title = stringResource(Res.string.today_focus_title),
                        icon = Icons.Outlined.Timer,
                        accent = palette.accent,
                        backdrop = todayBackdrop,
                        rim = planRim,
                        halo = true,
                    ) {
                        Text(
                            text = stringResource(Res.string.today_focus_minutes, plan.focusMinutes),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textHigh,
                        )
                        Text(
                            text = stringResource(plan.reason.reasonRes()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMid,
                        )
                        if (streakDays > 0) {
                            Text(
                                text = stringResource(Res.string.today_streak, streakDays),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentInk,
                            )
                        }
                        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                        TodayAction(
                            label = stringResource(Res.string.today_start_focus),
                            onClick = { onStartFocus(plan.focusMinutes) },
                            testTag = "today_focus_start",
                        )
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))

                plan.activity?.let { activity ->
                    TodayEntrance(index = 2) {
                        TodayCard(
                            title = stringResource(Res.string.today_activity_title),
                            icon = activity.icon,
                            accent = activity.tint,
                            backdrop = todayBackdrop,
                        ) {
                            Text(
                                text = activity.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textHigh,
                            )
                            Text(
                                text = activity.duration,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMid,
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                            TodayAction(
                                label = stringResource(Res.string.today_try_activity),
                                onClick = { onOpenActivity(activity.id) },
                                testTag = "today_activity_start",
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                }

                TodayEntrance(index = 3) {
                    TodayCard(
                        title = stringResource(Res.string.today_mission_title),
                        icon = Icons.Outlined.TrackChanges,
                        accent = palette.accentSecondary,
                        backdrop = todayBackdrop,
                    ) {
                        if (missionTitle != null) {
                            Text(
                                text = missionTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textHigh,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!missionDescription.isNullOrBlank()) {
                                Text(
                                    text = missionDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMid,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                            TodayAction(
                                label = stringResource(Res.string.today_view_mission),
                                onClick = onOpenMission,
                                testTag = "today_mission_open",
                            )
                        } else {
                            Text(
                                text = stringResource(Res.string.today_all_missions_done),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textMid,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Staggered first appearance. The flag is saved so rotation and process
 * restoration do not replay the choreography, and every delay collapses when
 * reduced motion is active.
 */
@Composable
private fun TodayEntrance(index: Int, content: @Composable () -> Unit) {
    val reduceMotion = rememberReduceMotion()
    var entered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val enterDelay = motionDuration(index * NudgeyMotion.Fast, reduceMotion)
    val fadeSpec = nudgeyTween<Float>(NudgeyMotion.Standard, delayMillis = enterDelay)
    val offsetSpec = nudgeyTween<IntOffset>(NudgeyMotion.Standard, delayMillis = enterDelay)
    AnimatedVisibility(
        visible = entered,
        enter = fadeIn(animationSpec = fadeSpec) +
            slideInVertically(animationSpec = offsetSpec, initialOffsetY = { (it * 0.06f).toInt() }),
    ) {
        content()
    }
}

@Composable
private fun TodayBackdrop(modifier: Modifier = Modifier) {
    val palette = nudgeyTheme().palette
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (
            val backdrop = themedBackdrop(
                BackdropSlot.HOME,
                painterResource(HomeRes.drawable.home_forest_bg),
            )
        ) {
            is ThemedBackdrop.Artwork -> {
                Image(
                    painter = backdrop.painter,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to palette.screenOverlayTop,
                                0.5f to palette.screenOverlayMid,
                                1f to palette.screenOverlayBottom,
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    palette.screenOverlayTop,
                                    Color.Transparent,
                                    palette.screenOverlayTop,
                                ),
                            ),
                        ),
                )
            }
            is ThemedBackdrop.Gradient -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(backdrop.colors)),
            )
        }
    }
}

@Composable
private fun TodayCheckInRow(
    mood: DailyMood?,
    backdrop: Backdrop,
    onCheckIn: (DailyMood) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val hint = when (mood) {
        DailyMood.LOW -> stringResource(Res.string.home_check_in_hint_low)
        DailyMood.STEADY -> stringResource(Res.string.home_check_in_hint_steady)
        DailyMood.HIGH -> stringResource(Res.string.home_check_in_hint_high)
        null -> stringResource(Res.string.home_check_in_hint)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyGlassPill(
                backdrop = backdrop,
                shape = RoundedCornerShape(NudgeyRadius.Large),
                tintTop = palette.glassTintTop.copy(alpha = 0.30f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
                shadowRadius = 10.dp,
            )
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium)
            .testTag("home_check_in"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.WbSunny,
                contentDescription = null,
                tint = palette.accentInk,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Small))
            Text(
                text = stringResource(Res.string.home_check_in_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
        }
        Crossfade(
            targetState = hint,
            animationSpec = nudgeyTween(NudgeyMotion.Fast),
            label = "todayCheckInHint",
        ) { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
                modifier = Modifier.testTag("home_check_in_hint"),
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Row(horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small)) {
            TodayMoodChip(
                label = stringResource(Res.string.home_mood_low),
                selected = mood == DailyMood.LOW,
                tag = "home_mood_low",
            ) { onCheckIn(DailyMood.LOW) }
            TodayMoodChip(
                label = stringResource(Res.string.home_mood_steady),
                selected = mood == DailyMood.STEADY,
                tag = "home_mood_steady",
            ) { onCheckIn(DailyMood.STEADY) }
            TodayMoodChip(
                label = stringResource(Res.string.home_mood_high),
                selected = mood == DailyMood.HIGH,
                tag = "home_mood_high",
            ) { onCheckIn(DailyMood.HIGH) }
        }
    }
}

@Composable
private fun TodayMoodChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    val shape = NudgeyRadius.PillShape
    val selection by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = nudgeySpring(),
        label = "todayMoodSelection",
    )
    val fill by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.glassTintTop.copy(alpha = 0.45f),
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "todayMoodFill",
    )
    val scale = 1f + 0.04f * selection
    Box(
        modifier = Modifier
            .testTag(tag)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(fill)
            .border(
                width = 1.dp,
                color = if (selected) palette.accent else palette.glassBorderTop.copy(alpha = 0.24f),
                shape = shape,
            )
            .selectable(selected = selected, role = Role.RadioButton) {
                haptics.perform(NudgeyHaptic.SELECTION)
                onClick()
            }
            .padding(horizontal = 13.dp, vertical = NudgeySpacing.Small),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) palette.onAccent else palette.textHigh,
            maxLines = 1,
        )
    }
}

@Composable
private fun TodayCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    backdrop: Backdrop,
    rim: Color? = null,
    halo: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val haloAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = nudgeyTween(NudgeyMotion.Emphasized),
        label = "todayFocusHalo",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (halo) {
                    Modifier.drawBehind {
                        val radius = size.maxDimension * 0.72f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    palette.accentGlow.copy(alpha = 0.20f * haloAlpha),
                                    Color.Transparent,
                                ),
                                radius = radius,
                            ),
                            radius = radius,
                        )
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyGlassSurface(
                    backdrop = backdrop,
                    shape = shape,
                    tintTop = palette.glassTintTop.copy(alpha = 0.40f),
                    tintBottom = palette.glassTintBottom.copy(alpha = 0.52f),
                    shadowRadius = 14.dp,
                    shadowColor = Color.Black.copy(alpha = 0.22f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        rim ?: palette.glassBorderTop.copy(alpha = 0.22f),
                    ),
                )
                .padding(NudgeySpacing.Large),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.size(NudgeySpacing.Small))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMid,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            content()
        }
    }
}

@Composable
private fun TodayAction(label: String, onClick: () -> Unit, testTag: String) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(NudgeyRadius.PillShape)
            .background(palette.accent)
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = NudgeySpacing.XLarge)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccent,
        )
    }
}

private fun OnboardingGoal.labelRes(): org.jetbrains.compose.resources.StringResource = when (this) {
    OnboardingGoal.LESS_FOCUS -> Res.string.onboarding_goal_less_focus
    OnboardingGoal.BUILD_HABIT -> Res.string.onboarding_goal_build_habit
    OnboardingGoal.SLEEP_BETTER -> Res.string.onboarding_goal_sleep_better
    OnboardingGoal.REDUCE_SCROLLING -> Res.string.onboarding_goal_reduce_scrolling
}

private fun TodayReason.reasonRes(): org.jetbrains.compose.resources.StringResource = when (this) {
    TodayReason.RECOVER -> Res.string.today_reason_recover
    TodayReason.HABIT -> Res.string.today_reason_habit
    TodayReason.WIND_DOWN -> Res.string.today_reason_wind_down
    TodayReason.RESET -> Res.string.today_reason_reset
    TodayReason.GOAL_MET -> Res.string.today_reason_goal_met
}
