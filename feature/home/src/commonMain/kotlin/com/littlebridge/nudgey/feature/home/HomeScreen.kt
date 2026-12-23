package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.WideNavigationMinWidth
import com.littlebridge.nudgey.core.designsystem.intensityShowsStreakNumbers
import com.littlebridge.nudgey.core.designsystem.rememberIntensityMode

import com.littlebridge.nudgey.core.designsystem.component.NudgeyTooltip
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.component.LocalGlassSimplified
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.nudgeySpring
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.component.NudgeyDeferredArt
import com.littlebridge.nudgey.core.designsystem.component.NudgeyReadingMaxWidth
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberSpirit
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberSpiritVariant
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsScene
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSceneVariant
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.component.NudgeyLogo
import com.littlebridge.nudgey.core.designsystem.NudgeySharedKeys
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.nudgeySharedElement
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.feature.home.resources.Res as HomeRes
import com.littlebridge.nudgey.feature.home.resources.home_activity_music
import com.littlebridge.nudgey.feature.home.resources.home_activity_read
import com.littlebridge.nudgey.feature.home.resources.home_activity_stretch
import com.littlebridge.nudgey.feature.home.resources.home_activity_walk
import com.littlebridge.nudgey.feature.home.resources.home_forest_bg
import com.littlebridge.nudgey.feature.home.resources.nudgey_home_card_bg
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun HomeScreen(
    dateLabel: String,
    greeting: String,
    sessionsToday: Int = 0,
    dailyGoalSessions: Int = FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS,
    focusMinutesToday: Int = 0,
    streakDays: Int = 0,
    totalFocusSessions: Int = 0,
    focusDurationMinutes: Int = 25,
    onboardingGoal: OnboardingGoal? = null,
    sessionsThisWeek: Int = 0,
    weeklyTarget: Int = 3,
    checkInMood: DailyMood? = null,
    onCheckIn: (DailyMood) -> Unit = {},
    bestStreakDays: Int = 0,
    modifier: Modifier = Modifier,
    sharedTransition: NudgeySharedTransition? = null,
    bottomContentPadding: Dp = 0.dp,
    unreadCount: Int = 0,
    onNotificationsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onStartFocus: (Int) -> Unit = {},
    onSeeAllActivities: () -> Unit = {},
    onActivityClick: (String) -> Unit = {},
    appLimitsCount: Int = 0,
    appLimitsEnabled: Boolean = false,
    appLimitsRemainingMinutes: Int = 0,
    appLimitsTotalMinutes: Int = 0,
    appLimitsApps: List<String> = emptyList(),
    onAppLimitsClick: () -> Unit = {},
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val activities = rememberFeaturedActivities()
    val plan = remember(
        activities,
        onboardingGoal,
        checkInMood,
        sessionsToday,
        dailyGoalSessions,
        focusDurationMinutes,
    ) {
        homePlan(
            goal = onboardingGoal,
            fallbackMinutes = focusDurationMinutes,
            mood = checkInMood,
            sessionsToday = sessionsToday,
            dailyGoalSessions = dailyGoalSessions,
            activities = activities,
        )
    }
    val orderedActivities = plan.orderedActivities
    var tideResetDismissed by rememberSaveable { mutableStateOf(false) }
    val showTideReset = !tideResetDismissed &&
        FocusStatsCalculator.shouldOfferTideReset(streakDays, bestStreakDays)
    // A quiet capability hint must not stack with the timely streak-reset card.
    val showAppLimitsCard = appLimitsEnabled && (appLimitsCount > 0 || !showTideReset)

    val homeBackdrop = rememberLayerBackdrop()
    val homeScroll = rememberScrollState()
    // Glass fidelity and the ambient top art must be identical at rest and in
    // motion. Scrolling must never flatten the cards into a flat fallback (which
    // makes them read as transparent) nor fade the ambient animation out. Keep
    // live backdrop sampling and the art at full opacity for the whole screen.
    val simplifyGlass = false

    CompositionLocalProvider(LocalGlassSimplified provides simplifyGlass) {
    Box(modifier = modifier.fillMaxSize().background(theme.material.background)) {
        HomeBackdrop(
            modifier = Modifier.layerBackdrop(homeBackdrop),
        )
        Box(modifier = Modifier.fillMaxSize()) {
            NudgeyDeferredArt(modifier = Modifier.fillMaxSize()) {
                OceanWaterLighting(modifier = Modifier.fillMaxSize())
                OceanHomeAquarium(
                    totalFocusSessions = totalFocusSessions,
                    modifier = Modifier.fillMaxSize(),
                )
                ForestHomeGrove(
                    totalFocusSessions = totalFocusSessions,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        if (!theme.id.isFire) {
            // EmberlandsScene already draws the volcanic ember atmosphere.
            NudgeyAmbientField(modifier = Modifier.matchParentSize())
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wide = maxWidth > maxHeight && maxWidth >= WideNavigationMinWidth
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                        ),
                    )
                    .verticalScroll(homeScroll)
                    .padding(horizontal = NudgeySpacing.Large)
                    .padding(top = NudgeySpacing.Small, bottom = NudgeySpacing.XXLarge + bottomContentPadding)
                    .testTag("home_scroll"),
            ) {
                HomeHeader(
                    greeting = greeting,
                    sessionsThisWeek = sessionsThisWeek,
                    weeklyTarget = weeklyTarget,
                    backdrop = homeBackdrop,
                    unreadCount = unreadCount,
                    onNotificationsClick = onNotificationsClick,
                    onProfileClick = onProfileClick,
                )

                if (wide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = NudgeySpacing.Large)
                            .testTag("home_wide"),
                        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XLarge),
                    ) {
                        Column(modifier = Modifier.weight(1.1f)) {
                            HomeIntro(
                                dateLabel = dateLabel,
                                totalFocusSessions = totalFocusSessions,
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                            HomeCheckInCard(
                                mood = checkInMood,
                                plannedMinutes = plan.focusMinutes,
                                onCheckIn = onCheckIn,
                                backdrop = homeBackdrop,
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                            FocusCard(
                                onStartFocus = onStartFocus,
                                focusDurationMinutes = plan.focusMinutes,
                                sharedTransition = sharedTransition,
                            )
                            if (showAppLimitsCard) {
                                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                                HomeAppLimitsCard(
                                    count = appLimitsCount,
                                    remainingMinutes = appLimitsRemainingMinutes,
                                    totalMinutes = appLimitsTotalMinutes,
                                    apps = appLimitsApps,
                                    onClick = onAppLimitsClick,
                                    backdrop = homeBackdrop,
                                    showUsageStats = appLimitsCount > 0,
                                    checkInMood = checkInMood,
                                    sessionsToday = sessionsToday,
                                    dailyGoalSessions = dailyGoalSessions,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(0.9f)) {
                            HomeStats(
                                focusMinutesToday = focusMinutesToday,
                                streakDays = streakDays,
                                backdrop = homeBackdrop,
                            )
                            if (showTideReset) {
                                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                                TideResetCard(
                                    bestStreakDays = bestStreakDays,
                                    onStart = { onStartFocus(plan.focusMinutes) },
                                    onDismiss = { tideResetDismissed = true },
                                    backdrop = homeBackdrop,
                                )
                            }
                            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                            HomeActivities(
                                activities = orderedActivities,
                                backdrop = homeBackdrop,
                                sharedTransition = sharedTransition,
                                onSeeAll = onSeeAllActivities,
                                onActivityClick = onActivityClick,
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    HomeIntro(
                        dateLabel = dateLabel,
                        totalFocusSessions = totalFocusSessions,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    HomeCheckInCard(
                        mood = checkInMood,
                        plannedMinutes = plan.focusMinutes,
                        onCheckIn = onCheckIn,
                        backdrop = homeBackdrop,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    FocusCard(
                        onStartFocus = onStartFocus,
                        focusDurationMinutes = plan.focusMinutes,
                        sharedTransition = sharedTransition,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    HomeStats(
                        focusMinutesToday = focusMinutesToday,
                        streakDays = streakDays,
                        backdrop = homeBackdrop,
                    )
                    if (showAppLimitsCard) {
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        HomeAppLimitsCard(
                            count = appLimitsCount,
                            remainingMinutes = appLimitsRemainingMinutes,
                            totalMinutes = appLimitsTotalMinutes,
                            apps = appLimitsApps,
                            onClick = onAppLimitsClick,
                            backdrop = homeBackdrop,
                            showUsageStats = appLimitsCount > 0,
                            checkInMood = checkInMood,
                            sessionsToday = sessionsToday,
                            dailyGoalSessions = dailyGoalSessions,
                        )
                    }
                    if (showTideReset) {
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        TideResetCard(
                            bestStreakDays = bestStreakDays,
                            onStart = { onStartFocus(plan.focusMinutes) },
                            onDismiss = { tideResetDismissed = true },
                            backdrop = homeBackdrop,
                        )
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    HomeActivities(
                        activities = orderedActivities,
                        backdrop = homeBackdrop,
                        sharedTransition = sharedTransition,
                        onSeeAll = onSeeAllActivities,
                        onActivityClick = onActivityClick,
                    )
                }
            }
        }
    }
    }
}

/**
 * Emberlands companion for Home. Purely decorative growth: which spirit greets
 * the user depends on cumulative sessions, mirroring the grove/aquarium logic
 * without touching streak or XP rules.
 */
internal fun homeEmberSpiritVariant(totalFocusSessions: Int): EmberSpiritVariant = when {
    totalFocusSessions < 5 -> EmberSpiritVariant.EMBERLING
    totalFocusSessions < 20 -> EmberSpiritVariant.SOL
    totalFocusSessions < 50 -> EmberSpiritVariant.FLARE
    else -> EmberSpiritVariant.PYRA
}

/**
 * Daily arrival check-in: one tap tunes today's suggested focus length, the
 * activity order and the voice of the hero copy through the existing
 * [DailyMood] preference. Choosing again simply updates today's answer; a
 * missed day leaves no guilt behind.
 */
@Composable
private fun HomeCheckInCard(
    mood: DailyMood?,
    plannedMinutes: Int,
    onCheckIn: (DailyMood) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val hint = when (mood) {
        DailyMood.LOW -> stringResource(Res.string.home_check_in_hint_low)
        DailyMood.STEADY -> stringResource(Res.string.home_check_in_hint_steady)
        DailyMood.HIGH -> stringResource(Res.string.home_check_in_hint_high)
        null -> stringResource(Res.string.home_check_in_hint)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .homeGlassCard(
                backdrop = backdrop,
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.26f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.34f),
                blurRadius = 10.dp,
                lensHeight = 14.dp,
                lensAmount = 18.dp,
                shadowRadius = 12.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clip(shape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(palette.glassBorderTop, palette.glassBorderBottom),
                ),
                shape = shape,
            )
            .padding(horizontal = NudgeySpacing.Medium, vertical = 12.dp)
            .testTag("home_check_in"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(1.dp, palette.accent.copy(alpha = 0.30f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.SelfImprovement,
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.home_check_in_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Text(
                    text = hint,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .testTag("home_check_in_hint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
            }
            Text(
                text = stringResource(Res.string.home_chip_minutes, plannedMinutes),
                modifier = Modifier
                    .padding(start = NudgeySpacing.Small)
                    .testTag("home_check_in_plan"),
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentInk,
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {
            HomeMoodChip(
                label = stringResource(Res.string.home_mood_low),
                selected = mood == DailyMood.LOW,
                tag = "home_mood_low",
                modifier = Modifier.weight(1f),
            ) { onCheckIn(DailyMood.LOW) }
            HomeMoodChip(
                label = stringResource(Res.string.home_mood_steady),
                selected = mood == DailyMood.STEADY,
                tag = "home_mood_steady",
                modifier = Modifier.weight(1f),
            ) { onCheckIn(DailyMood.STEADY) }
            HomeMoodChip(
                label = stringResource(Res.string.home_mood_high),
                selected = mood == DailyMood.HIGH,
                tag = "home_mood_high",
                modifier = Modifier.weight(1f),
            ) { onCheckIn(DailyMood.HIGH) }
        }
    }
}

@Composable
private fun HomeMoodChip(
    label: String,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val haptics = rememberNudgeyHaptics()
    val shape = NudgeyRadius.PillShape
    val container by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.glassTintTop.copy(alpha = 0.32f),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else NudgeyMotion.Fast),
        label = "homeMoodChipContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) palette.onAccent else palette.textHigh,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else NudgeyMotion.Fast),
        label = "homeMoodChipContent",
    )
    val chipBorder by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.glassBorderTop.copy(alpha = 0.30f),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else NudgeyMotion.Fast),
        label = "homeMoodChipBorder",
    )
    Row(
        modifier = modifier
            .testTag(tag)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(container)
            .border(1.dp, chipBorder, shape)
            .nudgeyFocusRing(shape)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = {
                    haptics.perform(NudgeyHaptic.SELECTION)
                    onClick()
                },
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HomeIntro(
    dateLabel: String,
    totalFocusSessions: Int,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val showEmberCompanion = theme.id.isFire && LocalDensity.current.fontScale <= 1.3f
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dateLabel,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMid,
            letterSpacing = 1.2.sp,
        )
        if (showEmberCompanion) {
            Box(
                modifier = Modifier.testTag("home_emberlands_companion"),
                contentAlignment = Alignment.Center,
            ) {
                EmberSpirit(
                    variant = homeEmberSpiritVariant(totalFocusSessions),
                    size = 54.dp,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
        }
        LeafAccent()
    }
}

@Composable
private fun HomeStats(
    focusMinutesToday: Int,
    streakDays: Int,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val showStreakNumbers = intensityShowsStreakNumbers(rememberIntensityMode())
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium),
    ) {
        StatCard(
            backdrop = backdrop,
            icon = Icons.Outlined.Schedule,
            tint = palette.accent,
            container = palette.accentInk.copy(alpha = 0.16f),
            value = stringResource(Res.string.home_minutes_value, focusMinutesToday),
            label = stringResource(Res.string.home_focus_time_today),
            valueTag = "home_focus_time_value",
            modifier = Modifier.weight(1f),
        )
        StatCard(
            backdrop = backdrop,
            icon = Icons.Outlined.LocalFireDepartment,
            tint = WarmAmber,
            container = WarmAmber.copy(alpha = 0.18f),
            value = if (showStreakNumbers) {
                pluralStringResource(Res.plurals.home_days_value, streakDays, streakDays)
            } else {
                stringResource(Res.string.progress_calm_streak_value)
            },
            label = stringResource(Res.string.home_current_streak),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TideResetCard(
    bestStreakDays: Int,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
    backdrop: Backdrop,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.32f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.34f),
                blurRadius = 10.dp,
                lensHeight = 14.dp,
                lensAmount = 18.dp,
                shadowRadius = 12.dp,
                shadowColor = Color.Black.copy(alpha = 0.24f),
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(NudgeySpacing.Large)
            .testTag("home_tide_reset"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.WbSunny,
                contentDescription = null,
                tint = WarmAmber,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(nudgeyTheme().copy.resetTitle),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(nudgeyTheme().copy.resetBody, bestStreakDays),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(NudgeyRadius.PillShape)
                    .background(palette.accent)
                    .clickable(onClick = onStart)
                    .testTag("home_tide_reset_start")
                    .padding(horizontal = NudgeySpacing.Large, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(nudgeyTheme().copy.resetAction),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.onAccent,
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("home_tide_reset_later"),
            ) {
                Text(
                    text = stringResource(Res.string.tide_reset_later),
                    color = palette.textMid,
                )
            }
        }
    }
}

@Composable
private fun HomeActivities(
    activities: List<FeaturedActivity>,
    backdrop: Backdrop,
    sharedTransition: NudgeySharedTransition?,
    onSeeAll: () -> Unit,
    onActivityClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.home_try_instead),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(NudgeyRadius.PillShape)
                    .testTag("home_see_all_activities")
                    .clickable(onClick = onSeeAll)
                    .padding(start = NudgeySpacing.Small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.home_see_all),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentInk,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            items(activities, key = { it.id }) { activity ->
                ActivityCard(
                    backdrop = backdrop,
                    activity = activity,
                    onClick = { onActivityClick(activity.id) },
                    artModifier = Modifier.nudgeySharedElement(
                        sharedTransition,
                        "activity-art-${activity.id}",
                    ),
                    modifier = Modifier.testTag("home_activity_${activity.id}"),
                )
            }
        }
    }
}

@Composable
private fun HomeBackdrop(modifier: Modifier = Modifier) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (theme.id.isFire) {
            // The Emberlands scene replaces the Fire gradient plate. It lives
            // inside the same layer-backdrop box, so glass cards keep sampling
            // the volcanic artwork instead of a flat fill.
            EmberlandsScene(
                variant = EmberlandsSceneVariant.HOME,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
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
}

/** One weekly slot: a finished session sprouts it; the rest stay dormant seeds. */
enum class SeedState { SPROUTED, DORMANT }

/**
 * Weekly seeds in planting order. The target clamps to the shipped 1..8 range
 * and the current count clamps into it, so an empty week renders dormant seeds
 * (never a "behind" state) and an over-full week simply sprouts every slot.
 */
fun seedSlots(weeklyCurrent: Int, weeklyTarget: Int): List<SeedState> {
    val target = weeklyTarget.coerceIn(1, 8)
    val sprouted = weeklyCurrent.coerceIn(0, target)
    return List(target) { index ->
        if (index < sprouted) SeedState.SPROUTED else SeedState.DORMANT
    }
}

/** The daylight orb starts Focus only when released at or past the drag threshold. */
fun orbReleaseTriggers(dragDyPx: Float, thresholdPx: Float): Boolean = dragDyPx >= thresholdPx

private val DaylightOrbDragThreshold = 120.dp

@Composable
private fun WeeklySuccessHeader(
    greeting: String,
    sessionsThisWeek: Int,
    weeklyTarget: Int,
    modifier: Modifier = Modifier,
    showGreeting: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    val slots = seedSlots(sessionsThisWeek, weeklyTarget)
    val sproutedCount = slots.count { it == SeedState.SPROUTED }
    val complete = sproutedCount >= slots.size
    Column(modifier = modifier) {
        if (showGreeting) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
        Row(verticalAlignment = Alignment.CenterVertically) {
            slots.forEach { state ->
                Box(
                    modifier = Modifier
                        .padding(end = NudgeySpacing.XSmall)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            if (state == SeedState.SPROUTED) {
                                palette.accentInk
                            } else {
                                palette.glassBorderTop.copy(alpha = 0.18f)
                            },
                        )
                        .then(
                            if (state == SeedState.DORMANT) {
                                Modifier.border(
                                    1.dp,
                                    palette.glassBorderTop.copy(alpha = 0.45f),
                                    CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clearAndSetSemantics {},
                )
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Small))
            Text(
                text = if (complete) {
                    stringResource(Res.string.home_week_complete)
                } else {
                    stringResource(Res.string.home_week_progress, sproutedCount, slots.size)
                },
                modifier = Modifier.testTag("home_week_progress"),
                style = MaterialTheme.typography.bodySmall,
                color = if (complete) palette.accentInk else palette.textMid,
            )
        }
    }
}

@Composable
private fun HomeHeader(
    greeting: String,
    sessionsThisWeek: Int,
    weeklyTarget: Int,
    backdrop: Backdrop,
    unreadCount: Int = 0,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val fontScale = LocalDensity.current.fontScale
    if (fontScale > 1.3f) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = greeting,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                HomeHeaderActions(
                    backdrop = backdrop,
                    unreadCount = unreadCount,
                    onNotificationsClick = onNotificationsClick,
                    onProfileClick = onProfileClick,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            WeeklySuccessHeader(
                greeting = greeting,
                sessionsThisWeek = sessionsThisWeek,
                weeklyTarget = weeklyTarget,
                showGreeting = false,
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WeeklySuccessHeader(
                greeting = greeting,
                sessionsThisWeek = sessionsThisWeek,
                weeklyTarget = weeklyTarget,
                modifier = Modifier.weight(1f),
            )
            HomeHeaderActions(
                backdrop = backdrop,
                unreadCount = unreadCount,
                onNotificationsClick = onNotificationsClick,
                onProfileClick = onProfileClick,
            )
        }
    }
}

@Composable
private fun HomeHeaderActions(
    backdrop: Backdrop,
    unreadCount: Int = 0,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val notificationsLabel = stringResource(Res.string.home_notifications)
    val unreadLabel = stringResource(Res.string.nav_badge_unread, unreadCount)
    val notificationsDescription = if (unreadCount > 0) {
        "$notificationsLabel, $unreadLabel"
    } else {
        notificationsLabel
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box {
            NudgeyIconButton(
                icon = Icons.Outlined.Notifications,
                contentDescription = notificationsDescription,
                tooltip = notificationsLabel,
                onClick = onNotificationsClick,
                modifier = Modifier
                    .size(48.dp)
                    .homeGlassCircle(
                        backdrop = backdrop,
                        tintTop = palette.glassTintTop.copy(alpha = 0.34f),
                        tintBottom = palette.glassTintBottom.copy(alpha = 0.42f),
                    )
                    .clip(CircleShape)
                    .border(1.dp, palette.glassBorderTop, CircleShape),
                tint = palette.textHigh,
            )
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.danger),
                )
            }
        }
        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
        val profileLabel = stringResource(Res.string.home_profile)
        NudgeyTooltip(text = profileLabel) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .homeGlassCircle(
                        backdrop = backdrop,
                        tintTop = palette.glassTintTop.copy(alpha = 0.34f),
                        tintBottom = palette.glassTintBottom.copy(alpha = 0.42f),
                    )
                    .clip(CircleShape)
                    .border(1.dp, palette.glassBorderTop, CircleShape)
                    .nudgeyFocusRing(CircleShape)
                    .clickable(role = Role.Button, onClick = onProfileClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = profileLabel,
                    tint = palette.textHigh,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun FocusCard(
    onStartFocus: (Int) -> Unit,
    focusDurationMinutes: Int,
    sharedTransition: NudgeySharedTransition?,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    // Daylight-orb drag offset. It is read only in layout (the orb's
    // Modifier.offset lambda) and in draw scopes (the hero tint below and the
    // orb's own drawBehind), so drag frames redraw without recomposing the
    // hero copy. Reduced motion never attaches the drag detector at all.
    val orbOffset = remember { Animatable(0f) }
    val orbReturnSpec = nudgeySpring<Float>()
    FocusCardSurface(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (theme.id.isFire) {
                // The hero card is a window into Emberlands, not the old
                // generic flame plate. Static so the page keeps one scene loop.
                EmberlandsScene(
                    variant = EmberlandsSceneVariant.HOME,
                    modifier = Modifier.matchParentSize(),
                    alpha = 0.92f,
                    animate = false,
                    tag = "emberlands_home_card_scene",
                )
            } else {
                Image(
                    painter = themePainter(
                        ThemeAssetSlot.HOME_CARD,
                        HomeRes.drawable.nudgey_home_card_bg,
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.CenterEnd,
                    modifier = Modifier.matchParentSize(),
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to theme.material.background,
                            0.42f to theme.material.background.copy(alpha = 0.94f),
                            0.72f to theme.material.background.copy(alpha = 0.56f),
                            1f to Color.Transparent,
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.72f to theme.material.background.copy(alpha = 0.32f),
                            1f to theme.material.background.copy(alpha = 0.72f),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .nudgeyStaticGlass(
                        shape = RoundedCornerShape(30.dp),
                        tintTop = Color.Transparent,
                        tintBottom = Color.Transparent,
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.glassBorderTop,
                                palette.glassBorderBottom,
                            ),
                        ),
                        shadowRadius = 0.dp,
                        sheenAlpha = palette.glassSheen.alpha,
                    ),
            )
            if (!reduceMotion) {
                // Dawn-to-dusk wash over the hero artwork. The Animatable is
                // read here, inside drawBehind, so dragging the orb only
                // repaints this layer instead of recomposing the card.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .drawBehind {
                            val thresholdPx = DaylightOrbDragThreshold.toPx()
                            val progress = if (thresholdPx > 0f) {
                                (orbOffset.value / thresholdPx).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            if (progress > 0f) {
                                drawRect(
                                    color = lerp(palette.accentGlow, palette.accentSecondary, progress)
                                        .copy(alpha = 0.28f * progress),
                                )
                            }
                        },
                )
            }
            Column(modifier = Modifier.padding(NudgeySpacing.XLarge)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(Res.string.home_start_break),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentInk,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    DaylightOrb(
                        offset = orbOffset,
                        returnSpec = orbReturnSpec,
                        reduceMotion = reduceMotion,
                        onRelease = { onStartFocus(focusDurationMinutes) },
                    )
                    Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                    NudgeyLogo(
                        size = 36.dp,
                        modifier = Modifier.nudgeySharedElement(
                            sharedTransition,
                            NudgeySharedKeys.FocusMark,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Text(
                    text = stringResource(Res.string.home_hero_title, focusDurationMinutes),
                    modifier = Modifier
                        .widthIn(max = 255.dp)
                        .nudgeySharedElement(
                            sharedTransition,
                            NudgeySharedKeys.FocusTitle,
                        ),
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.home_hero_body),
                    modifier = Modifier.widthIn(max = 265.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                StartFocusButton(onClick = { onStartFocus(focusDurationMinutes) })
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                ) {
                    HeroChip(
                        icon = Icons.Outlined.Schedule,
                        text = stringResource(Res.string.home_chip_minutes, focusDurationMinutes),
                    )
                    HeroChip(
                        icon = Icons.Outlined.NotificationsOff,
                        text = stringResource(Res.string.home_chip_no_distractions),
                    )
                    HeroChip(
                        icon = Icons.Outlined.SelfImprovement,
                        text = stringResource(Res.string.home_chip_calmer),
                    )
                }
            }
        }
    }
}

/**
 * The draggable daylight orb in the hero header. Dragging it down shifts the
 * hero light from dawn toward dusk (the tint lives in [FocusCard]'s
 * drawBehind); releasing past [DaylightOrbDragThreshold] starts the planned
 * Focus session through [onRelease], the same callback as the Start button.
 * Under reduced motion the orb is a static sun glyph with no drag detector and
 * no click semantics — the Start Focus button stays the only path, as before.
 */
@Composable
private fun DaylightOrb(
    offset: Animatable<Float, AnimationVector1D>,
    returnSpec: AnimationSpec<Float>,
    reduceMotion: Boolean,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    // The pointer-input block below runs for the gesture's whole lifetime, so
    // it must read the latest callback/spec instead of first-composition ones.
    val currentOnRelease by rememberUpdatedState(onRelease)
    val currentReturnSpec by rememberUpdatedState(returnSpec)
    val currentHaptics by rememberUpdatedState(rememberNudgeyHaptics())
    val startFocusLabel = stringResource(Res.string.home_start_focus)
    Box(
        modifier = modifier
            .size(56.dp)
            .zIndex(1f)
            .offset { IntOffset(0, offset.value.roundToInt()) }
            .then(
                if (reduceMotion) {
                    Modifier
                } else {
                    Modifier
                        .semantics {
                            contentDescription = startFocusLabel
                            role = Role.Button
                            onClick(label = startFocusLabel) {
                                currentHaptics.perform(NudgeyHaptic.TIMER_START)
                                currentOnRelease()
                                true
                            }
                        }
                        .pointerInput(Unit) {
                            coroutineScope {
                                detectDragGestures(
                                    onDragStart = { launch { offset.stop() } },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val thresholdPx = DaylightOrbDragThreshold.toPx()
                                        launch {
                                            offset.snapTo(
                                                (offset.value + dragAmount.y).coerceIn(0f, thresholdPx),
                                            )
                                        }
                                    },
                                    onDragEnd = {
                                        if (orbReleaseTriggers(offset.value, DaylightOrbDragThreshold.toPx())) {
                                            currentHaptics.perform(NudgeyHaptic.TIMER_START)
                                            currentOnRelease()
                                        }
                                        launch { offset.animateTo(0f, currentReturnSpec) }
                                    },
                                    onDragCancel = {
                                        launch { offset.animateTo(0f, currentReturnSpec) }
                                    },
                                )
                            }
                        }
                },
            )
            .clip(CircleShape)
            .drawBehind {
                val thresholdPx = DaylightOrbDragThreshold.toPx()
                val progress = if (thresholdPx > 0f) {
                    (offset.value / thresholdPx).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val radius = size.minDimension / 2f
                drawCircle(
                    color = lerp(palette.accentGlow, palette.accentSecondary, progress),
                    radius = radius,
                )
                drawCircle(
                    color = palette.glassBorderTop,
                    radius = radius - 0.5.dp.toPx(),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            .testTag("home_daylight_orb"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.WbSunny,
            contentDescription = null,
            tint = palette.onAccent,
            modifier = Modifier.size(26.dp),
        )
    }
}

@Composable
private fun StartFocusButton(onClick: () -> Unit) {
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Read in the graphicsLayer lambda, not in composition, so press frames
    // redraw the layer without recomposing the labels and icons.
    val scale = animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = nudgeySpring(
            dampingRatio = NudgeyMotion.PressSpringDamping,
            stiffness = NudgeyMotion.PressSpringStiffness,
        ),
        label = "startFocusScale",
    )

    // Elevation lives in a leaf: its per-frame reads recompose only the shell,
    // while this caller's content slot stays untouched on animation frames.
    FocusButtonShell(
        pressed = pressed,
        interaction = interaction,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("home_start_focus")
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
        onClick = {
            haptics.perform(NudgeyHaptic.TIMER_START)
            onClick()
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = NudgeySpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.onAccent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Text(
                text = stringResource(Res.string.home_start_focus),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.onAccent,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.onAccent,
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.XSmall))
        }
    }
}

/**
 * Just the animated shell around the Start focus button. Keeping the elevation
 * animation here bounds per-frame recomposition to this leaf; the content slot
 * supplied by [StartFocusButton] is not re-composed when the shadow changes.
 */
@Composable
private fun FocusButtonShell(
    pressed: Boolean,
    interaction: MutableInteractionSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = nudgeyTheme().palette
    val elevation by animateDpAsState(
        targetValue = if (pressed) 2.dp else 7.dp,
        animationSpec = nudgeySpring(),
        label = "startFocusElevation",
    )
    Box(
        modifier = modifier
            .shadow(elevation = elevation, shape = NudgeyRadius.PillShape, clip = false)
            .clip(NudgeyRadius.PillShape)
            .background(Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary)))
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
private fun HeroChip(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    val palette = nudgeyTheme().palette
    // Plain inline metadata — not a glass pill, so nothing reads as tappable.
    Row(
        modifier = modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.textMid,
            modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = palette.textMid,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatCard(
    backdrop: Backdrop,
    icon: ImageVector,
    tint: Color,
    container: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueTag: String? = null,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .heightIn(min = 82.dp)
            .homeGlassCard(
                backdrop = backdrop,
                shape = RoundedCornerShape(NudgeyRadius.Large),
                tintTop = palette.glassTintTop.copy(alpha = 0.22f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.30f),
                blurRadius = 10.dp,
                lensHeight = 18.dp,
                lensAmount = 24.dp,
                shadowRadius = 10.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop,
                        palette.glassBorderBottom,
                    ),
                ),
                shape = RoundedCornerShape(NudgeyRadius.Large),
            )
            .padding(NudgeySpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = value,
                modifier = if (valueTag != null) Modifier.testTag(valueTag) else Modifier,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMid,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActivityCard(
    backdrop: Backdrop,
    activity: FeaturedActivity,
    onClick: () -> Unit,
    artModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val fontScale = LocalDensity.current.fontScale
    // Keep the card readable at large font scales instead of breaking words in
    // a fixed 84dp column; the row scrolls, so extra width is fine.
    val cardWidth = (84 * fontScale.coerceIn(1f, 1.6f)).dp
    val titleMaxLines = if (fontScale > 1.2f) 3 else 2
    Column(
        modifier = modifier
            .width(cardWidth)
            .homeGlassCard(
                backdrop = backdrop,
                shape = RoundedCornerShape(NudgeyRadius.Large),
                tintTop = palette.glassTintBottom.copy(alpha = 0.14f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.26f),
                blurRadius = 8.dp,
                lensHeight = 12.dp,
                lensAmount = 18.dp,
                shadowRadius = 8.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop,
                        palette.glassBorderBottom,
                    ),
                ),
                shape = RoundedCornerShape(NudgeyRadius.Large),
            )
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(92.dp)) {
            Image(
                painter = themePainter(activity.artSlot, activity.image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(artModifier),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.55f to palette.glassTintBottom.copy(alpha = 0.16f),
                            1f to palette.glassTintBottom.copy(alpha = 0.92f),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(NudgeySpacing.Small)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.glassTintBottom.copy(alpha = 0.9f))
                    .border(1.dp, activity.tint.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = activity.icon,
                    contentDescription = null,
                    tint = activity.tint,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            palette.glassBorderTop,
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to palette.glassSheen,
                        0.35f to Color.Transparent,
                    ),
                )
                .padding(horizontal = 9.dp, vertical = 9.dp),
        ) {
            Text(
                text = activity.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textHigh,
                maxLines = titleMaxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.heightIn(min = 30.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = activity.duration,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = palette.textFaint,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun Modifier.homeGlassCircle(
    backdrop: Backdrop,
    tintTop: Color,
    tintBottom: Color,
): Modifier = nudgeyGlassSurface(
    backdrop = backdrop,
    shape = CircleShape,
    tintTop = tintTop,
    tintBottom = tintBottom,
    blurRadius = 8.dp,
    lensHeight = 10.dp,
    lensAmount = 14.dp,
    brightness = -0.05f,
    saturation = 1.18f,
    shadowRadius = 8.dp,
    shadowColor = Color.Black.copy(alpha = 0.32f),
    innerShadowRadius = 6.dp,
    innerShadowColor = Color.Black.copy(alpha = 0.18f),
    highlightAlpha = 0.92f,
    sheenAlpha = 0f,
    veilAlpha = 0f,
)

@Composable
private fun Modifier.homeGlassCard(
    backdrop: Backdrop,
    shape: Shape,
    tintTop: Color,
    tintBottom: Color,
    blurRadius: Dp,
    lensHeight: Dp,
    lensAmount: Dp,
    shadowRadius: Dp,
    sheenAlpha: Float,
): Modifier = nudgeyGlassSurface(
    backdrop = backdrop,
    shape = shape,
    tintTop = tintTop,
    tintBottom = tintBottom,
    blurRadius = blurRadius,
    lensHeight = lensHeight,
    lensAmount = lensAmount,
    shadowRadius = shadowRadius,
    shadowColor = Color.Black.copy(alpha = 0.30f),
    innerShadowRadius = shadowRadius,
    innerShadowColor = Color.Black.copy(alpha = 0.16f),
    highlightAlpha = 0.92f,
    sheenAlpha = sheenAlpha,
    veilAlpha = 0.025f,
)

@Composable
private fun LeafAccent(modifier: Modifier = Modifier) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    Canvas(
        modifier = modifier
            .size(28.dp)
            .then(
                if (theme.id.isFire) {
                    Modifier.testTag("home_identity_accent")
                } else {
                    Modifier
                },
            ),
    ) {
        if (theme.id.isNeutral) {
            // Neutral themes: a plain ring, no leaf or wave.
            drawCircle(
                color = palette.accent.copy(alpha = 0.18f),
                radius = size.width * 0.30f,
                style = Stroke(width = 2.2.dp.toPx()),
            )
            drawCircle(
                color = palette.accent,
                radius = size.width * 0.10f,
            )
        } else if (theme.id.isOcean) {
            // A layered wave, not the old two arcs + dot that read as Wi-Fi.
            val stroke = 2.8.dp.toPx()
            val crest = Path().apply {
                moveTo(size.width * 0.04f, size.height * 0.60f)
                cubicTo(
                    size.width * 0.22f, size.height * 0.22f,
                    size.width * 0.42f, size.height * 0.24f,
                    size.width * 0.58f, size.height * 0.52f,
                )
                cubicTo(
                    size.width * 0.72f, size.height * 0.78f,
                    size.width * 0.86f, size.height * 0.76f,
                    size.width * 0.96f, size.height * 0.44f,
                )
            }
            drawPath(crest, color = palette.accent, style = Stroke(width = stroke, cap = StrokeCap.Round))
            val swell = Path().apply {
                moveTo(size.width * 0.18f, size.height * 0.84f)
                cubicTo(
                    size.width * 0.34f, size.height * 0.62f,
                    size.width * 0.50f, size.height * 0.64f,
                    size.width * 0.66f, size.height * 0.84f,
                )
            }
            drawPath(
                swell,
                color = palette.accent.copy(alpha = 0.55f),
                style = Stroke(width = stroke * 0.72f, cap = StrokeCap.Round),
            )
        } else if (theme.id.isFire) {
            // Emberlands crystal mark, not a generic flame.
            val width = size.width
            val height = size.height
            val crystal = Path().apply {
                moveTo(width * 0.50f, height * 0.03f)
                lineTo(width * 0.84f, height * 0.36f)
                lineTo(width * 0.68f, height * 0.94f)
                lineTo(width * 0.50f, height * 0.80f)
                lineTo(width * 0.32f, height * 0.94f)
                lineTo(width * 0.16f, height * 0.36f)
                close()
            }
            drawPath(crystal, color = palette.accent.copy(alpha = 0.88f))
            drawPath(
                crystal,
                color = palette.accentTertiary,
                style = Stroke(width = 1.4.dp.toPx()),
            )
            drawLine(
                color = palette.accentTertiary.copy(alpha = 0.72f),
                start = Offset(width * 0.50f, height * 0.08f),
                end = Offset(width * 0.50f, height * 0.78f),
                strokeWidth = 1.dp.toPx(),
            )
            drawCircle(
                color = palette.accentSecondary,
                radius = width * 0.07f,
                center = Offset(width * 0.50f, height * 0.46f),
            )
        } else {
            rotate(degrees = -28f) {
                drawOval(
                    color = palette.accent,
                    topLeft = Offset(size.width * 0.18f, size.height * 0.05f),
                    size = Size(size.width * 0.5f, size.height * 0.72f),
                )
            }
            drawCircle(
                color = WarmAmber,
                radius = size.width * 0.065f,
                center = Offset(size.width * 0.9f, size.height * 0.88f),
            )
        }
    }
}