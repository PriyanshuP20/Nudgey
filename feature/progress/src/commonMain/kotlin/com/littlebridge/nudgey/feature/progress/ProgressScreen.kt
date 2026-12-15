package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.progress.EcosystemCelebrationStore
import com.littlebridge.nudgey.core.domain.progress.PendingGrowthStore
import com.littlebridge.nudgey.core.domain.progress.shouldPlayArrival
import com.littlebridge.nudgey.localization.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

/** Destination requested by a route-aware deep link (launcher shortcut). */
enum class ProgressDeepLink { STREAK, GARDEN }

private val STREAK_MILESTONE_DAYS = setOf(3, 7, 14, 30, 60)

@Composable
fun ProgressScreen(
    contentBottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
    onOpenProfile: (() -> Unit)? = null,
    onShareReport: (String, String) -> Unit = { _, _ -> },
    onStartFocus: () -> Unit = {},
    deepLinkDestination: ProgressDeepLink? = null,
    onDeepLinkHandled: () -> Unit = {},
) {
    val viewModel: ProgressViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberNudgeyHaptics()
    var lastLongestStreak by rememberSaveable { mutableIntStateOf(-1) }
    var milestoneBannerDays by rememberSaveable { mutableIntStateOf(0) }
    var overlay by remember { mutableStateOf<ProgressOverlay?>(null) }
    val tabScrollStates = ProgressTab.entries.associateWith { tab ->
        rememberSaveable(tab.name, saver = ScrollState.Saver) { ScrollState(0) }
    }
    val variant = ecosystemVariantFor(nudgeyTheme().id)
    // The living ecosystem keeps one scroll position across Field Notes tabs:
    // the world, hero and week stay in place while the analytics below change.
    val ecosystemScrollState = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val celebrationStore = koinInject<EcosystemCelebrationStore>()
    val pendingGrowthStore = koinInject<PendingGrowthStore>()
    var showFieldNotes by rememberSaveable { mutableStateOf(false) }
    var celebrationStage by rememberSaveable { mutableStateOf<Int?>(null) }
    // True predecessor of celebrationStage (the last celebrated stage when
    // the stage-up was earned), so a multi-stage jump announces its real
    // span instead of assuming the previous stage is current - 1.
    var celebrationPreviousStage by rememberSaveable { mutableStateOf<Int?>(null) }
    // Stage shown by the session-arrival moment (a landing with no stage-up).
    // Kept apart from celebrationStage so arrival copy never borrows the
    // stage-up transformation copy above.
    var arrivalStage by rememberSaveable { mutableStateOf<Int?>(null) }
    // Session whose pending arrival already played on this screen, so a
    // re-marked or re-entered session cannot replay the arrival here.
    var arrivalCelebratedSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val ecosystemAnimate = variant != null &&
        lifecycleState.isAtLeast(Lifecycle.State.RESUMED) &&
        !reduceMotion &&
        !lowRam
    val ecosystemPhase: State<Float> = if (ecosystemAnimate) {
        rememberInfiniteTransition(label = "progressEcosystem").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.SlowDrift,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "progressEcosystemPhase",
        )
    } else {
        rememberUpdatedState(0.32f)
    }

    LaunchedEffect(Unit) { viewModel.refresh() }
    LaunchedEffect(state.loaded, state.overview.treeStage, variant) {
        if (!state.loaded) return@LaunchedEffect
        // Consume a Focus completion planted since the last visit before any
        // variant gate: plain themes have no celebration dialog, but the
        // pending flag must still clear on this visit instead of lingering
        // (and firing stale if the theme later changes). Consumption is
        // silent here; whether it plays is decided below/next to the stage
        // celebration so the existing adoption and reset guards still apply.
        val pendingSessionId = pendingGrowthStore.consumePending()
        val playArrival = shouldPlayArrival(pendingSessionId, arrivalCelebratedSessionId)
        if (playArrival) {
            arrivalCelebratedSessionId = pendingSessionId
        }
        if (variant == null) return@LaunchedEffect
        val currentStage = state.overview.treeStage.ordinal
        val lastCelebrated = celebrationStore.lastCelebratedStage()
        if (lastCelebrated == null) {
            // Existing users adopting this screen must not be celebrated
            // retroactively; new users start at stage zero. A pending arrival
            // is consumed above but stays silent under this same guard.
            celebrationStore.setLastCelebratedStage(currentStage)
        } else {
            val earned = newlyEarnedEcosystemStage(lastCelebrated, currentStage)
            val moment = growthMoment(earnedStageUp = earned != null, pendingArrival = playArrival)
            if (earned != null) {
                celebrationStore.setLastCelebratedStage(earned)
                celebrationPreviousStage = lastCelebrated
                celebrationStage = earned
                arrivalStage = null
            } else if (currentStage < lastCelebrated) {
                // The history was wiped or reset; re-earning this stage later
                // must be allowed to celebrate again.
                celebrationStore.setLastCelebratedStage(currentStage)
            } else if (moment == GrowthMoment.SESSION_ARRIVAL) {
                // A Focus session completed since the last visit, with no
                // stage change: it lands through the separate arrival moment
                // below, which makes no transformation claim. Recording the
                // current stage (unchanged) keeps a later visit from treating
                // this stage as newly earned.
                celebrationStore.setLastCelebratedStage(currentStage)
                arrivalStage = currentStage
            }
        }
    }
    LaunchedEffect(state.loaded, state.streak.longestStreak) {
        if (!state.loaded) return@LaunchedEffect
        val longest = state.streak.longestStreak
        if (lastLongestStreak == -1) {
            lastLongestStreak = longest
            return@LaunchedEffect
        }
        if (longest > lastLongestStreak && longest in STREAK_MILESTONE_DAYS) {
            haptics.perform(NudgeyHaptic.STREAK_MILESTONE)
            milestoneBannerDays = longest
        }
        lastLongestStreak = longest
    }
    LaunchedEffect(milestoneBannerDays) {
        if (milestoneBannerDays > 0) {
            delay(6_000)
            milestoneBannerDays = 0
        }
    }
    LaunchedEffect(deepLinkDestination, state.loaded) {
        val destination = deepLinkDestination ?: return@LaunchedEffect
        if (!state.loaded) return@LaunchedEffect
        when (destination) {
            ProgressDeepLink.STREAK -> {
                viewModel.selectTab(ProgressTab.STREAK)
                showFieldNotes = true
            }
            ProgressDeepLink.GARDEN -> overlay = ProgressOverlay.Garden
        }
        onDeepLinkHandled()
    }

    when {
        state.error -> ProgressError(
            bottomPadding = contentBottomPadding,
            onRetry = viewModel::retry,
        )
        !state.loaded -> ProgressLoading(bottomPadding = contentBottomPadding)
        else -> ProgressPage(
            bottomPadding = contentBottomPadding,
            scrollState = if (variant != null) {
                ecosystemScrollState
            } else {
                tabScrollStates.getValue(state.selectedTab)
            },
            isRefreshing = state.refreshing,
            onRefresh = viewModel::refreshFromPull,
            modifier = modifier,
        ) {
            if (variant != null) {
                ProgressEcosystemContent(
                    state = state,
                    variant = variant,
                    phase = ecosystemPhase,
                    showFieldNotes = showFieldNotes,
                    onShowFieldNotes = { showFieldNotes = it },
                    rangeLabel = progressRangeLabel(state.dateRange),
                    onRangeClick = { overlay = ProgressOverlay.DateRange },
                    onSelectTab = viewModel::selectTab,
                    analytics = ProgressAnalyticsActions(
                        onOverviewChartMode = viewModel::setOverviewChartMode,
                        onFocusChartMode = viewModel::setFocusChartMode,
                        onPreviousMonth = viewModel::previousCalendarMonth,
                        onNextMonth = viewModel::nextCalendarMonth,
                        onMilestones = { overlay = ProgressOverlay.Milestones },
                        onCurrentMonth = viewModel::showCurrentMonth,
                        onMonthClick = { overlay = ProgressOverlay.MonthPicker },
                        onManageGoals = { overlay = ProgressOverlay.ManageGoals },
                        onGoalClick = { item -> overlay = ProgressOverlay.GoalDetails(item) },
                        onGoalListRange = viewModel::setGoalListRange,
                    ),
                    onOpenGarden = { overlay = ProgressOverlay.Garden },
                    onShareReport = onShareReport,
                    onOpenProfile = onOpenProfile,
                    onInfo = { title, body -> overlay = ProgressOverlay.Info(title, body) },
                    onStartFocus = onStartFocus,
                    milestoneBannerDays = milestoneBannerDays,
                )
            } else {
                val wide = LocalWideContent.current
                ProgressCanopyHeader(
                    rangeLabel = progressRangeLabel(state.dateRange),
                    onRangeClick = { overlay = ProgressOverlay.DateRange },
                    treeLevel = state.overview.treeLevel,
                    treeStage = state.overview.treeStage,
                    treeSessions = state.overview.treeSessions,
                    treeTargetSessions = state.overview.treeTargetSessions,
                )
                WeeklyQuestStrip(
                    streakDays = state.streak.currentStreak,
                    weeklyCurrent = state.goals.weeklyCurrent,
                    weeklyTarget = state.goals.weeklyTarget,
                    modifier = Modifier.padding(
                        start = NudgeySpacing.Large,
                        end = NudgeySpacing.Large,
                        bottom = NudgeySpacing.Medium,
                    ),
                )
                if (milestoneBannerDays > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(NudgeyRadius.Medium))
                            .background(nudgeySemanticColors().lime.copy(alpha = 0.12f))
                            .border(
                                1.dp,
                                nudgeySemanticColors().lime.copy(alpha = 0.38f),
                                RoundedCornerShape(NudgeyRadius.Medium),
                            )
                            .padding(NudgeySpacing.Large),
                    ) {
                        Text(
                            text = stringResource(Res.string.streak_milestone_banner, milestoneBannerDays),
                            style = MaterialTheme.typography.bodyMedium,
                            color = nudgeySemanticColors().text,
                        )
                    }
                    Spacer(modifier = Modifier.padding(top = NudgeySpacing.Medium))
                }
                Column(modifier = Modifier.padding(horizontal = NudgeySpacing.Large)) {
                    ProgressTabs(
                        selected = state.selectedTab,
                        onSelect = viewModel::selectTab,
                    )
                    Spacer(modifier = Modifier.padding(top = NudgeySpacing.Large))
                    when (state.selectedTab) {
                        ProgressTab.OVERVIEW -> ProgressOverviewTab(
                            state = state,
                            onChartMode = viewModel::setOverviewChartMode,
                            onSelectTab = viewModel::selectTab,
                            onOpenProfile = onOpenProfile,
                            onShareReport = onShareReport,
                            onOpenGarden = { overlay = ProgressOverlay.Garden },
                            onInfo = { title, body -> overlay = ProgressOverlay.Info(title, body) },
                            onStartFocus = onStartFocus,
                            wide = wide,
                        )
                        ProgressTab.FOCUS_TIME -> ProgressFocusTab(
                            state = state,
                            onChartMode = viewModel::setFocusChartMode,
                            onInfo = { title, body -> overlay = ProgressOverlay.Info(title, body) },
                            wide = wide,
                        )
                        ProgressTab.STREAK -> ProgressStreakTab(
                            state = state,
                            onPreviousMonth = viewModel::previousCalendarMonth,
                            onNextMonth = viewModel::nextCalendarMonth,
                            onInfo = { title, body -> overlay = ProgressOverlay.Info(title, body) },
                            onMilestones = { overlay = ProgressOverlay.Milestones },
                            onStartFocus = onStartFocus,
                            onCurrentMonth = viewModel::showCurrentMonth,
                            onMonthClick = { overlay = ProgressOverlay.MonthPicker },
                            wide = wide,
                        )
                        ProgressTab.GOALS -> ProgressGoalsTab(
                            state = state,
                            onGoalListRange = viewModel::setGoalListRange,
                            onManageGoals = { overlay = ProgressOverlay.ManageGoals },
                            onGoalClick = { item -> overlay = ProgressOverlay.GoalDetails(item) },
                            wide = wide,
                        )
                    }
                    Spacer(modifier = Modifier.padding(top = NudgeySpacing.XXLarge))
                }
            }
        }
    }

    when (val current = overlay) {
        ProgressOverlay.DateRange -> DateRangeDialog(
            selected = state.dateRange,
            onSelect = {
                viewModel.selectDateRange(it)
                overlay = null
            },
            onDismiss = { overlay = null },
        )
        ProgressOverlay.ManageGoals -> ManageGoalsDialog(
            currentGoal = state.dailyGoalSessions,
            onSave = { goal ->
                viewModel.setDailyGoal(goal)
                overlay = null
            },
            onDismiss = { overlay = null },
        )
        ProgressOverlay.MonthPicker -> MonthPickerDialog(
            currentMonth = state.currentMonth,
            selected = state.calendarMonth,
            onSelect = {
                viewModel.selectCalendarMonth(it)
                overlay = null
            },
            onDismiss = { overlay = null },
        )
        ProgressOverlay.Milestones -> MilestonesDialog(
            milestones = state.streak.milestones,
            onDismiss = { overlay = null },
        )
        is ProgressOverlay.Info -> InfoDialog(
            title = current.title,
            body = current.body,
            onDismiss = { overlay = null },
        )
        is ProgressOverlay.GoalDetails -> GoalDetailsDialog(
            item = current.item,
            onDismiss = { overlay = null },
        )
        ProgressOverlay.Garden -> TideGardenDialog(
            overview = state.overview,
            onDismiss = { overlay = null },
            onStartFocus = {
                overlay = null
                onStartFocus()
            },
        )
        null -> Unit
    }

    // Growth-moment text twin: announced politely while the celebration dialog
    // below (the visible twin) is on screen. Screen-reader-only (alpha 0) —
    // the dialog already presents the moment visually, so a visible duplicate
    // behind its scrim would be noise. Keep this announcement self-contained.
    val celebrateStage = celebrationStage
    val ecosystem = variant
    if (celebrateStage != null && ecosystem != null) {
        Text(
            text = growthAnnouncement(
                stageOrdinal = celebrateStage,
                previousStageOrdinal = celebrationPreviousStage,
                sessionsThisWeek = state.goals.weeklyCurrent,
                weeklyTarget = state.goals.weeklyTarget,
            ),
            modifier = Modifier
                .testTag("progress_growth_announcement")
                .alpha(0f)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
        EcosystemStageCelebration(
            variant = ecosystem,
            stageOrdinal = celebrateStage,
            onDismiss = {
                celebrationStage = null
                celebrationPreviousStage = null
            },
        )
    }

    // Session-arrival text twin: a completed session landed with no stage
    // change, so this announces the landing only — no previous→current
    // transition. Screen-reader-only (alpha 0) like the stage announcement
    // above; the arrival dialog below is the visible twin. A real stage-up
    // never reaches here: it takes the celebration block above instead.
    val arrivalStageOrdinal = arrivalStage
    if (arrivalStageOrdinal != null && ecosystem != null) {
        Text(
            text = stringResource(Res.string.progress_arrival_announcement),
            modifier = Modifier
                .testTag("progress_arrival_announcement")
                .alpha(0f)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
        EcosystemArrivalCelebration(
            variant = ecosystem,
            stageOrdinal = arrivalStageOrdinal,
            onDismiss = { arrivalStage = null },
        )
    }
}

private sealed interface ProgressOverlay {
    data object DateRange : ProgressOverlay
    data object ManageGoals : ProgressOverlay
    data object Milestones : ProgressOverlay
    data object MonthPicker : ProgressOverlay
    data object Garden : ProgressOverlay
    data class Info(val title: String, val body: String) : ProgressOverlay
    data class GoalDetails(val item: GoalItemData) : ProgressOverlay
}

@Composable
private fun DateRangeDialog(
    selected: ProgressDateRange,
    onSelect: (ProgressDateRange) -> Unit,
    onDismiss: () -> Unit,
) {
    ProgressDialog(
        title = stringResource(Res.string.progress_range_dialog_title),
        onDismiss = onDismiss,
    ) {
        ProgressDateRange.entries.forEach { range ->
            ProgressOptionRow(
                label = progressRangeLabel(range),
                selected = range == selected,
                onClick = { onSelect(range) },
            )
            Spacer(modifier = Modifier.padding(top = 7.dp))
        }
    }
}

@Composable
private fun ManageGoalsDialog(
    currentGoal: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var goal by remember(currentGoal) {
        mutableIntStateOf(
            currentGoal.coerceIn(
                FocusPreferences.MIN_DAILY_GOAL_SESSIONS,
                FocusPreferences.MAX_DAILY_GOAL_SESSIONS,
            ),
        )
    }
    ProgressDialog(
        title = stringResource(Res.string.progress_goal_dialog_title),
        onDismiss = onDismiss,
    ) {
        ProgressDialogBody(stringResource(Res.string.progress_goal_dialog_body))
        Spacer(modifier = Modifier.padding(top = NudgeySpacing.XLarge))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GoalStepperButton(
                icon = Icons.Filled.Remove,
                contentLabel = stringResource(Res.string.progress_goal_decrease),
                enabled = goal > FocusPreferences.MIN_DAILY_GOAL_SESSIONS,
                onClick = { goal -= 1 },
            )
            Text(
                text = goal.toString(),
                modifier = Modifier.padding(horizontal = 28.dp),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = nudgeySemanticColors().text,
            )
            GoalStepperButton(
                icon = Icons.Filled.Add,
                contentLabel = stringResource(Res.string.progress_goal_increase),
                enabled = goal < FocusPreferences.MAX_DAILY_GOAL_SESSIONS,
                onClick = { goal += 1 },
            )
        }
        Text(
            text = stringResource(Res.string.progress_goal_dialog_sessions, goal),
            modifier = Modifier.fillMaxWidth().padding(top = NudgeySpacing.XSmall),
            style = MaterialTheme.typography.labelMedium,
            color = nudgeySemanticColors().textMuted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.padding(top = NudgeySpacing.XLarge))
        ProgressDialogAction(
            label = stringResource(Res.string.progress_goal_save),
            onClick = { onSave(goal) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun GoalStepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentLabel: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(48.dp)
            .testTag("goal_stepper")
            .nudgeyStaticGlass(
                shape = CircleShape,
                tintTop = if (enabled) palette.accent.copy(alpha = 0.18f) else palette.glassBorderTop.copy(alpha = 0.04f),
                tintBottom = if (enabled) palette.accent.copy(alpha = 0.08f) else palette.glassBorderBottom.copy(alpha = 0.02f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = if (enabled) 1f else 0.08f),
                        if (enabled) palette.accent.copy(alpha = 0.40f) else palette.glassBorderBottom,
                    ),
                ),
                shadowRadius = if (enabled) 6.dp else 0.dp,
                sheenAlpha = if (enabled) palette.glassSheen.alpha else 0f,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = contentLabel },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) nudgeySemanticColors().lime else nudgeySemanticColors().textFaint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun MonthPickerDialog(
    currentMonth: YearMonth,
    selected: YearMonth,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit,
) {
    ProgressDialog(
        title = stringResource(Res.string.progress_calendar_month_picker),
        onDismiss = onDismiss,
    ) {
        repeat(12) { offset ->
            val month = ProgressDates.shiftMonth(currentMonth, -offset)
            ProgressOptionRow(
                label = progressMonthYear(month.year, month.month),
                selected = month == selected,
                onClick = { onSelect(month) },
            )
            Spacer(modifier = Modifier.padding(top = 7.dp))
        }
    }
}

@Composable
private fun MilestonesDialog(
    milestones: List<StreakMilestoneData>,
    onDismiss: () -> Unit,
) {
    ProgressDialog(
        title = stringResource(Res.string.progress_milestone_dialog_title),
        onDismiss = onDismiss,
    ) {
        milestones.forEach { milestone ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(NudgeyRadius.Medium))
                    .background(if (milestone.unlocked) nudgeySemanticColors().lime.copy(alpha = 0.08f) else nudgeySemanticColors().glassSoft.copy(alpha = 0.025f))
                    .border(
                        1.dp,
                        if (milestone.unlocked) nudgeySemanticColors().lime.copy(alpha = 0.24f) else nudgeySemanticColors().borderSoft,
                        RoundedCornerShape(NudgeyRadius.Medium),
                    )
                    .padding(NudgeySpacing.Medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (milestone.unlocked) nudgeySemanticColors().lime.copy(alpha = 0.15f) else nudgeySemanticColors().glassSoft.copy(alpha = 0.04f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (milestone.unlocked) themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves) else Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = if (milestone.unlocked) nudgeySemanticColors().lime else nudgeySemanticColors().textFaint,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(
                        text = progressMilestoneName(milestone.milestone),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = nudgeySemanticColors().text,
                    )
                    Text(
                        text = progressDayCount(milestone.days),
                        style = MaterialTheme.typography.labelSmall,
                        color = nudgeySemanticColors().textMuted,
                    )
                }
                if (milestone.unlocked) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = nudgeySemanticColors().lime,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.padding(top = 7.dp))
        }
    }
}

@Composable
private fun GoalDetailsDialog(
    item: GoalItemData,
    onDismiss: () -> Unit,
) {
    val percent = if (item.target <= 0) 0 else ((item.current.toFloat() / item.target) * 100).toInt().coerceIn(0, 100)
    val complete = item.current >= item.target
    ProgressDialog(
        title = progressGoalTitle(item),
        onDismiss = onDismiss,
    ) {
        ProgressDialogBody(progressGoalDescription(item))
        Spacer(modifier = Modifier.padding(top = NudgeySpacing.Large))
        GoalDetailLine(
            label = stringResource(Res.string.progress_goal_detail_current),
            value = progressGoalValue(item),
        )
        GoalDetailLine(
            label = stringResource(Res.string.progress_goal_detail_target),
            value = progressGoalTarget(item),
        )
        GoalDetailLine(
            label = stringResource(Res.string.progress_goal_detail_status),
            value = if (complete) {
                stringResource(Res.string.progress_goal_status_complete)
            } else {
                stringResource(Res.string.progress_goal_status_in_progress)
            },
        )
        Spacer(modifier = Modifier.padding(top = 10.dp))
        ProgressTrackBar(fraction = percent / 100f, height = 7.dp)
        Text(
            text = progressPercent(percent),
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (complete) nudgeySemanticColors().lime else nudgeySemanticColors().textMuted,
        )
        Spacer(modifier = Modifier.padding(top = NudgeySpacing.XLarge))
        ProgressDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun GoalDetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = nudgeySemanticColors().textMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = nudgeySemanticColors().text,
        )
    }
}

@Composable
private fun InfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    ProgressDialog(
        title = stringResource(Res.string.progress_insight_dialog_title),
        onDismiss = onDismiss,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = nudgeySemanticColors().text,
        )
        Spacer(modifier = Modifier.padding(top = 6.dp))
        ProgressDialogBody(body)
        Spacer(modifier = Modifier.padding(top = NudgeySpacing.XLarge))
        ProgressDialogAction(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}