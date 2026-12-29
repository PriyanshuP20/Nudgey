package com.littlebridge.nudgey.feature.missions

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.LoadingState
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationBloom
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationEvent
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationKind
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MissionsScreen(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    selectedChapter: MissionTab? = null,
    onChapterChange: (MissionTab?) -> Unit = {},
    onMissionClick: (String) -> Unit = {},
    onStartFocus: () -> Unit = {},
    onStartBreak: () -> Unit = {},
    onOpenAppLimits: () -> Unit = {},
    viewModel: MissionsViewModel = koinViewModel(),
) {
    val haptics = rememberNudgeyHaptics()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val confirmState by viewModel.confirmState.collectAsStateWithLifecycle()
    val landingScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val chapterScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val scrollState = if (selectedChapter == null) landingScroll else chapterScroll
    var showHelp by rememberSaveable { mutableStateOf(false) }
    var showLevel by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refresh() }
    // Reset only when the user actually switches chapter. A restored chapter
    // after returning from detail (or a configuration change) keeps its scroll.
    var lastChapter by remember { mutableStateOf(selectedChapter) }
    LaunchedEffect(selectedChapter) {
        if (selectedChapter != null && selectedChapter != lastChapter) {
            chapterScroll.scrollTo(0)
        }
        lastChapter = selectedChapter
    }
    val chapter = selectedChapter

    val hasCachedContent = state.dailyMissions.isNotEmpty() ||
        state.weeklyMissions.isNotEmpty() ||
        state.specialMissions.isNotEmpty() ||
        state.completedHistory.isNotEmpty() ||
        state.expiredHistory.isNotEmpty()
    val featured = featuredDailyMission(state.dailyMissions)
    // When every daily mission is complete the summary card is the whole
    // daily story; do not repeat the same completed rows underneath it.
    val remaining = if (featured == null) {
        emptyList()
    } else {
        remainingDailyMissions(state.dailyMissions, featured)
    }

    // Reward beats are derived from real state transitions. Reopening the
    // screen or recomposing never replays a completion beat.
    var primed by remember { mutableStateOf(false) }
    var lastLevel by remember { mutableStateOf(0) }
    var lastCompletedIds by remember { mutableStateOf(emptyList<String>()) }
    var reward by remember { mutableStateOf<MissionReward?>(null) }
    var lastReward by remember { mutableStateOf<MissionReward?>(null) }
    var completionNotice by remember { mutableStateOf(false) }
    var levelUpMoment by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(
        state.loaded,
        state.level,
        state.dailyMissions,
        state.weeklyMissions,
        state.specialMissions,
    ) {
        if (!state.loaded) return@LaunchedEffect
        val all = state.dailyMissions + state.weeklyMissions + state.specialMissions
        val completedIds = all.filter { it.completed }.map { it.id }
        if (!primed) {
            primed = true
            lastLevel = state.level
            lastCompletedIds = completedIds
            return@LaunchedEffect
        }
        val newlyCompleted = all.filter { it.completed && it.id !in lastCompletedIds }
        val nextReward = missionRewardFor(newlyCompleted, lastLevel, state.level)
        lastLevel = state.level
        lastCompletedIds = completedIds
        if (nextReward != null) {
            reward = nextReward
            lastReward = nextReward
            if (nextReward.levelUp != null) levelUpMoment = nextReward.levelUp
        } else if (newlyCompleted.isNotEmpty()) {
            // Zero-XP self-check missions still deserve a completion beat and
            // a TalkBack announcement.
            completionNotice = true
        }
    }
    LaunchedEffect(reward) {
        val active = reward ?: return@LaunchedEffect
        delay(2_600)
        if (reward === active) reward = null
    }
    LaunchedEffect(completionNotice) {
        if (completionNotice) {
            delay(2_600)
            completionNotice = false
        }
    }

    val performAction: (MissionAction) -> Unit = { action ->
        when (action.kind) {
            MissionActionKind.START_FOCUS -> onStartFocus()
            MissionActionKind.START_BREAK -> onStartBreak()
            MissionActionKind.OPEN_APP_LIMITS -> onOpenAppLimits()
            MissionActionKind.CONFIRM -> {
                haptics.perform(NudgeyHaptic.MISSION_CLAIM)
                viewModel.confirmHabit(action.missionId)
            }
            MissionActionKind.COMPLETED,
            MissionActionKind.UNAVAILABLE,
            -> Unit
        }
    }
    val confirmMission: (String) -> Unit = { id ->
        haptics.perform(NudgeyHaptic.MISSION_CLAIM)
        viewModel.confirmHabit(id)
    }

    MissionsPage(
        modifier = modifier,
        bottomContentPadding = bottomContentPadding,
        scrollState = scrollState,
        isRefreshing = state.refreshing,
        onRefresh = viewModel::refresh,
    ) {
        when {
            !state.loaded -> {
                Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                    LoadingState()
                }
            }

            state.error && !hasCachedContent -> {
                MissionsEmpty(
                    title = stringResource(Res.string.missions_error_title),
                    body = stringResource(Res.string.missions_error_body),
                    actionLabel = stringResource(Res.string.missions_retry),
                    onAction = viewModel::refresh,
                    modifier = Modifier.padding(NudgeySpacing.XLarge),
                )
            }

            chapter != null -> {
                MissionChapter(
                    state = state,
                    chapter = chapter,
                    onBack = { onChapterChange(null) },
                    onHelp = { showHelp = true },
                    onMissionClick = onMissionClick,
                )
            }

            else -> {
                val wide = LocalWideContent.current &&
                    LocalDensity.current.fontScale <= 1.3f
                MissionLevelHeader(
                    state = state,
                    onHelp = { showHelp = true },
                    onLevel = { showLevel = true },
                )
                if (state.error) {
                    Box(
                        modifier = Modifier.padding(
                            start = NudgeySpacing.XLarge,
                            end = NudgeySpacing.XLarge,
                            bottom = NudgeySpacing.Small,
                        ),
                    ) {
                        MissionsErrorBanner(onRetry = viewModel::refresh)
                    }
                }
                AnimatedVisibility(
                    visible = reward != null,
                    enter = rewardEnter(reduceMotion = rememberReduceMotion()),
                    exit = rewardExit(reduceMotion = rememberReduceMotion()),
                ) {
                    lastReward?.let { active ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small),
                            contentAlignment = Alignment.Center,
                        ) {
                            NudgeyCelebrationBloom(
                                event = NudgeyCelebrationEvent(
                                    id = "mission-reward-${active.xp}-${active.levelUp ?: 0}",
                                    kind = NudgeyCelebrationKind.MISSION_REWARD,
                                ),
                                modifier = Modifier.matchParentSize(),
                            )
                            MissionRewardChip(
                                reward = active,
                                stageLabel = missionLevelStageLabel(state.levelStage),
                            )
                        }
                    }
                }
                if (completionNotice) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small),
                        contentAlignment = Alignment.Center,
                    ) {
                        MissionCompletionNotice()
                    }
                }
                DailyMissionProgress(missions = state.dailyMissions)
                if (wide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = NudgeySpacing.XLarge)
                            .testTag("missions_wide"),
                        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XLarge),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("missions_controls_pane"),
                        ) {
                            DailyLandingPrimary(
                                state = state,
                                featured = featured,
                                actionsEnabled = confirmState,
                                onAction = performAction,
                                onConfirm = confirmMission,
                                onViewWeekly = { onChapterChange(MissionTab.WEEKLY) },
                                onViewSpecial = { onChapterChange(MissionTab.SPECIAL) },
                                onMissionClick = onMissionClick,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("missions_content_pane"),
                        ) {
                            DailyLandingSecondary(
                                state = state,
                                remaining = remaining,
                                onMissionClick = onMissionClick,
                                onAction = performAction,
                                onConfirm = confirmMission,
                                onViewWeekly = { onChapterChange(MissionTab.WEEKLY) },
                                onViewSpecial = { onChapterChange(MissionTab.SPECIAL) },
                                onViewHistory = { onChapterChange(MissionTab.COMPLETED) },
                                confirmState = confirmState,
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                            DailyLandingPrimary(
                                state = state,
                                featured = featured,
                                actionsEnabled = confirmState,
                                onAction = performAction,
                                onConfirm = confirmMission,
                                onViewWeekly = { onChapterChange(MissionTab.WEEKLY) },
                                onViewSpecial = { onChapterChange(MissionTab.SPECIAL) },
                                onMissionClick = onMissionClick,
                            )
                        }
                        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                        Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                            if (remaining.isNotEmpty()) {
                                DailyMissionList(
                                    missions = remaining,
                                    confirmingId = confirmState.missionId.takeIf { confirmState.pending },
                                    failedId = confirmState.missionId.takeIf { confirmState.failed },
                                    onMissionClick = onMissionClick,
                                    onAction = performAction,
                                    onConfirm = confirmMission,
                                )
                                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                            }
                            WeeklyMissionPreview(
                                missions = state.weeklyMissions,
                                focusDays = state.weeklyFocusDays,
                                todayWeekIndex = state.todayWeekIndex,
                                onMissionClick = onMissionClick,
                                onViewAll = { onChapterChange(MissionTab.WEEKLY) },
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                            SpecialMissionPreview(
                                missions = state.specialMissions,
                                onMissionClick = onMissionClick,
                                onViewAll = { onChapterChange(MissionTab.SPECIAL) },
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                            MissionHistoryLink(
                                count = state.completedHistory.size + state.expiredHistory.size,
                                onClick = { onChapterChange(MissionTab.COMPLETED) },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.padding(bottom = NudgeySpacing.XXLarge))
            }
        }
    }

    if (showHelp) {
        MissionDialog(
            title = stringResource(Res.string.missions_help_title),
            onDismiss = { showHelp = false },
        ) {
            MissionDialogBody(stringResource(Res.string.missions_help_body))
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            MissionDialogButton(
                label = stringResource(Res.string.settings_close),
                onClick = { showHelp = false },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showLevel) {
        LevelDialog(
            state = state,
            onDismiss = { showLevel = false },
        )
    }

    val newLevel = levelUpMoment
    if (newLevel != null) {
        LevelUpDialog(
            level = newLevel,
            state = state,
            onDismiss = { levelUpMoment = null },
        )
    }
}

@Composable
private fun LevelUpDialog(
    level: Int,
    state: MissionsUiState,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val stage = missionLevelStageLabel(state.levelStage)
    MissionDialog(
        title = stringResource(Res.string.missions_level_up_title),
        onDismiss = onDismiss,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(com.littlebridge.nudgey.core.designsystem.NudgeyRadius.Large)),
        ) {
            MissionsHeroScene(
                levelStage = state.levelStage,
                xpFraction = state.experienceProgress,
                sessionsToday = state.sessionsToday,
                showMedallion = true,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = stringResource(Res.string.missions_level_format, level, stage),
            modifier = Modifier
                .padding(top = NudgeySpacing.Medium)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            ),
            color = palette.textHigh,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        MissionDialogBody(
            stringResource(Res.string.missions_level_up_body, level, stage),
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        MissionDialogButton(
            label = stringResource(Res.string.missions_continue),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun DailyLandingPrimary(
    state: MissionsUiState,
    featured: MissionProgress?,
    actionsEnabled: MissionConfirmState,
    onAction: (MissionAction) -> Unit,
    onConfirm: (String) -> Unit,
    onViewWeekly: () -> Unit,
    onViewSpecial: () -> Unit,
    onMissionClick: (String) -> Unit,
) {
    if (state.dailyMissions.isEmpty()) {
        MissionsEmpty(
            title = stringResource(Res.string.missions_no_daily_title),
            body = stringResource(Res.string.missions_no_daily_body),
            actionLabel = stringResource(Res.string.missions_tab_weekly),
            onAction = onViewWeekly,
        )
        return
    }
    val current = featured
    if (current == null) {
        AllDailyMissionsComplete(
            completed = state.dailyMissions.count { it.completed },
            total = state.dailyMissions.size,
            xp = dailyMissionXp(state.dailyMissions),
            onViewWeekly = onViewWeekly,
            onViewSpecial = onViewSpecial,
        )
        return
    }
    val reduceMotion = rememberReduceMotion()
    AnimatedContent(
        targetState = current,
        contentKey = { it.id },
        transitionSpec = {
            if (reduceMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                (
                    fadeIn(tween(NudgeyMotion.Standard)) +
                        slideInVertically(tween(NudgeyMotion.Standard)) { it / 5 }
                    ) togetherWith (
                    fadeOut(tween(NudgeyMotion.Standard)) +
                        slideOutVertically(tween(NudgeyMotion.Standard)) { -it / 5 }
                    )
            }
        },
        label = "featuredMission",
    ) { mission ->
        FeaturedMissionCard(
            mission = mission,
            actions = missionActionSet(mission),
            confirming = actionsEnabled.pending && actionsEnabled.missionId == mission.id,
            confirmFailed = actionsEnabled.failed && actionsEnabled.missionId == mission.id,
            onAction = onAction,
            onConfirm = onConfirm,
            onClick = { onMissionClick(mission.id) },
        )
    }
}

@Composable
private fun DailyLandingSecondary(
    state: MissionsUiState,
    remaining: List<MissionProgress>,
    onMissionClick: (String) -> Unit,
    onAction: (MissionAction) -> Unit,
    onConfirm: (String) -> Unit,
    onViewWeekly: () -> Unit,
    onViewSpecial: () -> Unit,
    onViewHistory: () -> Unit,
    confirmState: MissionConfirmState,
) {
    if (remaining.isNotEmpty()) {
        DailyMissionList(
            missions = remaining,
            confirmingId = confirmState.missionId.takeIf { confirmState.pending },
            failedId = confirmState.missionId.takeIf { confirmState.failed },
            onMissionClick = onMissionClick,
            onAction = onAction,
            onConfirm = onConfirm,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
    }
    WeeklyMissionPreview(
        missions = state.weeklyMissions,
        focusDays = state.weeklyFocusDays,
        todayWeekIndex = state.todayWeekIndex,
        onMissionClick = onMissionClick,
        onViewAll = onViewWeekly,
    )
    Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
    SpecialMissionPreview(
        missions = state.specialMissions,
        onMissionClick = onMissionClick,
        onViewAll = onViewSpecial,
    )
    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
    MissionHistoryLink(
        count = state.completedHistory.size + state.expiredHistory.size,
        onClick = onViewHistory,
    )
}

@Composable
private fun MissionChapter(
    state: MissionsUiState,
    chapter: MissionTab,
    onBack: () -> Unit,
    onHelp: () -> Unit,
    onMissionClick: (String) -> Unit,
) {
    Column(modifier = Modifier.statusBarsPadding()) {
        when (chapter) {
            MissionTab.WEEKLY -> {
                MissionChapterHeader(
                    title = stringResource(Res.string.missions_weekly_section),
                    subtitle = stringResource(Res.string.missions_resets_weekly),
                    onBack = onBack,
                    onHelp = onHelp,
                )
                Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    if (state.weeklyMissions.isEmpty()) {
                        MissionsEmpty(
                            title = stringResource(Res.string.missions_empty_title),
                            body = stringResource(Res.string.missions_weekly_empty),
                            actionLabel = null,
                            onAction = null,
                        )
                    } else {
                        MissionWeeklyBoard(
                            missions = state.weeklyMissions,
                            onMissionClick = onMissionClick,
                            showHeader = false,
                        )
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                }
            }

            MissionTab.SPECIAL -> {
                MissionChapterHeader(
                    title = stringResource(Res.string.missions_special_section),
                    subtitle = null,
                    onBack = onBack,
                    onHelp = onHelp,
                )
                Column(
                    modifier = Modifier
                        .padding(horizontal = NudgeySpacing.XLarge)
                        .testTag("missions_special_list"),
                ) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    if (state.specialMissions.isEmpty()) {
                        MissionsEmpty(
                            title = stringResource(Res.string.missions_empty_title),
                            body = stringResource(Res.string.missions_special_empty),
                            actionLabel = null,
                            onAction = null,
                        )
                    } else {
                        state.specialMissions.forEachIndexed { index, mission ->
                            MissionExpeditionCard(
                                mission = mission,
                                onMissionClick = onMissionClick,
                                allowSheen = index == 0,
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                        }
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                }
            }

            MissionTab.COMPLETED -> {
                MissionChapterHeader(
                    title = stringResource(Res.string.missions_view_history),
                    subtitle = null,
                    onBack = onBack,
                    onHelp = onHelp,
                )
                Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    MissionCompletedShelf(
                        completed = state.completedHistory,
                        expired = state.expiredHistory,
                        onBrowseActive = onBack,
                    )
                }
            }

            MissionTab.DAILY -> Unit
        }
    }
}

@Composable
private fun LevelDialog(
    state: MissionsUiState,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    MissionDialog(
        title = stringResource(Res.string.missions_level_dialog_title),
        onDismiss = onDismiss,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(bottom = NudgeySpacing.Small)
                .clip(RoundedCornerShape(com.littlebridge.nudgey.core.designsystem.NudgeyRadius.Large)),
        ) {
            MissionsHeroScene(
                levelStage = state.levelStage,
                xpFraction = state.experienceProgress,
                sessionsToday = state.sessionsToday,
                showMedallion = true,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = stringResource(
                Res.string.missions_level_format,
                state.level,
                missionLevelStageLabel(state.levelStage),
            ),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
            color = palette.textHigh,
        )
        if (!state.isMaxLevel) {
            Text(
                text = stringResource(
                    Res.string.missions_xp_format,
                    state.levelXp,
                    state.levelXpSpan,
                ),
                modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        MissionProgressBar(fraction = state.experienceProgress)
        if (!state.isMaxLevel) {
            Text(
                text = stringResource(
                    Res.string.missions_level_next_remaining,
                    (state.levelXpSpan - state.levelXp).coerceAtLeast(0),
                ),
                modifier = Modifier.padding(top = NudgeySpacing.Small),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMid,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        MissionDialogBody(stringResource(Res.string.missions_level_dialog_body))
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        MissionDialogButton(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun rewardEnter(reduceMotion: Boolean): EnterTransition = if (reduceMotion) {
    EnterTransition.None
} else {
    fadeIn(tween(NudgeyMotion.Standard)) +
        slideInVertically(tween(NudgeyMotion.Standard)) { -it / 3 }
}

@Composable
private fun rewardExit(reduceMotion: Boolean): ExitTransition = if (reduceMotion) {
    ExitTransition.None
} else {
    fadeOut(tween(NudgeyMotion.Standard))
}
