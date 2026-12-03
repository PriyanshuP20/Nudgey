package com.littlebridge.nudgey.feature.missions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** String-backed saver so tab selection survives rotation on every KMP target. */
private val MissionTabSaver = Saver<MissionTab, String>(
    save = { it.name },
    restore = { name -> MissionTab.entries.firstOrNull { it.name == name } ?: MissionTab.DAILY },
)

@Composable
fun MissionsScreen(
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    onBack: () -> Unit = {},
    onMissionClick: (String) -> Unit = {},
    viewModel: MissionsViewModel = koinViewModel(),
) {
    val palette = nudgeyTheme().palette
    val state by viewModel.state.collectAsStateWithLifecycle()
    // UI-only selections survive rotation, while mission data stays in the ViewModel.
    var selectedTab by rememberSaveable(stateSaver = MissionTabSaver) {
        mutableStateOf(MissionTab.DAILY)
    }
    var showHelp by rememberSaveable { mutableStateOf(false) }
    var showLevel by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refresh() }

    val dailyCompleted = state.dailyMissions.count { it.completed }
    val chapterCounts = mapOf(
        MissionTab.DAILY to state.dailyMissions.size,
        MissionTab.WEEKLY to state.weeklyMissions.size,
        MissionTab.SPECIAL to state.specialMissions.size,
        MissionTab.COMPLETED to state.completedHistory.size + state.expiredHistory.size,
    )

    // Reward beats are derived from state transitions only. The baseline lives
    // only while this composition is alive: a restored tab or a return from the
    // detail screen re-primes from the current state, so nothing fires falsely.
    var primed by remember { mutableStateOf(false) }
    var lastLevel by remember { mutableStateOf(0) }
    var lastCompletedIds by remember { mutableStateOf(emptyList<String>()) }
    var reward by remember { mutableStateOf<MissionReward?>(null) }
    var lastReward by remember { mutableStateOf<MissionReward?>(null) }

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
        }
    }
    // Clearing lives in its own effect so a second state emission cannot cancel it.
    LaunchedEffect(reward) {
        val active = reward ?: return@LaunchedEffect
        delay(2_600)
        if (reward === active) reward = null
    }

    MissionsPage(modifier = modifier, bottomContentPadding = bottomContentPadding) {
        Box(modifier = Modifier.fillMaxWidth()) {
            MissionsHero(
                level = state.level,
                levelStage = state.levelStage,
                levelXp = state.levelXp,
                levelXpSpan = state.levelXpSpan,
                xpFraction = state.experienceProgress,
                sessionsToday = state.sessionsToday,
                onBack = onBack,
                onHelp = { showHelp = true },
                onLevel = { showLevel = true },
            )
            val reduceMotion = rememberReduceMotion()
            androidx.compose.animation.AnimatedVisibility(
                visible = reward != null,
                enter = if (reduceMotion) {
                    EnterTransition.None
                } else {
                    fadeIn(tween(NudgeyMotion.Standard)) +
                        slideInVertically(tween(NudgeyMotion.Standard)) { -it / 3 }
                },
                exit = if (reduceMotion) {
                    ExitTransition.None
                } else {
                    fadeOut(tween(NudgeyMotion.Standard))
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 72.dp),
            ) {
                lastReward?.let { active ->
                    MissionRewardChip(
                        reward = active,
                        stageLabel = missionLevelStageLabel(state.levelStage),
                    )
                }
            }
        }

        val wide = LocalWideContent.current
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
                        .weight(0.82f)
                        .testTag("missions_controls_pane"),
                ) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    MissionDailyMeter(completed = dailyCompleted, total = state.dailyMissions.size)
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    MissionChapterTabs(
                        selected = selectedTab,
                        counts = chapterCounts,
                        onSelect = { selectedTab = it },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                }
                Column(
                    modifier = Modifier
                        .weight(1.18f)
                        .testTag("missions_content_pane"),
                ) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    MissionsChapterContent(
                        state = state,
                        selectedTab = selectedTab,
                        onMissionClick = onMissionClick,
                        onViewAllSpecial = { selectedTab = MissionTab.SPECIAL },
                        onBrowseActive = { selectedTab = MissionTab.DAILY },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                }
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                MissionDailyMeter(completed = dailyCompleted, total = state.dailyMissions.size)
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                MissionChapterTabs(
                    selected = selectedTab,
                    counts = chapterCounts,
                    onSelect = { selectedTab = it },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                MissionsChapterContent(
                    state = state,
                    selectedTab = selectedTab,
                    onMissionClick = onMissionClick,
                    onViewAllSpecial = { selectedTab = MissionTab.SPECIAL },
                    onBrowseActive = { selectedTab = MissionTab.DAILY },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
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
        MissionDialog(
            title = stringResource(Res.string.missions_level_dialog_title),
            onDismiss = { showLevel = false },
        ) {
            Text(
                text = stringResource(
                    Res.string.missions_level_format,
                    state.level,
                    missionLevelStageLabel(state.levelStage),
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
                onClick = { showLevel = false },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun MissionsChapterContent(
    state: MissionsUiState,
    selectedTab: MissionTab,
    onMissionClick: (String) -> Unit,
    onViewAllSpecial: () -> Unit,
    onBrowseActive: () -> Unit,
) {
    when (selectedTab) {
        MissionTab.DAILY -> {
            MissionQuestTrail(
                missions = state.dailyMissions,
                onMissionClick = onMissionClick,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
            MissionWeeklyBoard(
                missions = state.weeklyMissions,
                onMissionClick = onMissionClick,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
            SpecialSection(
                state = state,
                onMissionClick = onMissionClick,
                onViewAll = onViewAllSpecial,
            )
        }

        MissionTab.WEEKLY -> MissionWeeklyBoard(
            missions = state.weeklyMissions,
            onMissionClick = onMissionClick,
        )

        MissionTab.SPECIAL -> SpecialSection(
            state = state,
            onMissionClick = onMissionClick,
            onViewAll = null,
        )

        MissionTab.COMPLETED -> MissionCompletedShelf(
            completed = state.completedHistory,
            expired = state.expiredHistory,
            onBrowseActive = onBrowseActive,
        )
    }
}

@Composable
private fun SpecialSection(
    state: MissionsUiState,
    onMissionClick: (String) -> Unit,
    onViewAll: (() -> Unit)?,
) {
    MissionSectionHeader(
        title = stringResource(Res.string.missions_special_section),
        trailingLabel = if (onViewAll != null) stringResource(Res.string.missions_view_all) else null,
        onTrailingClick = onViewAll,
        modifier = Modifier.testTag("missions_special_section"),
    )
    Spacer(modifier = Modifier.height(10.dp))
    state.specialMissions.forEachIndexed { index, mission ->
        MissionExpeditionCard(
            mission = mission,
            onMissionClick = onMissionClick,
            allowSheen = index == 0,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
    }
}

@Composable
private fun MissionsHero(
    level: Int,
    levelStage: MissionLevelStage,
    levelXp: Int,
    levelXpSpan: Int,
    xpFraction: Float,
    sessionsToday: Int,
    onBack: () -> Unit,
    onHelp: () -> Unit,
    onLevel: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val fontScale = LocalDensity.current.fontScale
    val largeText = fontScale > 1.3f
    // Large text drops the medallion and stacks the crest under the title: the
    // level action must never be clipped or covered by the next card.
    val heroHeight = (326f + (fontScale.coerceIn(1f, 2f) - 1f) * if (largeText) 96f else 72f).dp
    val stageLabel = missionLevelStageLabel(levelStage)
    Box(modifier = Modifier.fillMaxWidth().height(heroHeight)) {
        // Scrims sit under the scene so the crest stays vivid above the soil.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to MaterialTheme.colorScheme.background.copy(alpha = 0.82f),
                        0.56f to MaterialTheme.colorScheme.background.copy(alpha = 0.22f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (largeText) 260.dp else 196.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                        1f to MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                    ),
                ),
        )
        MissionsHeroScene(
            levelStage = levelStage,
            xpFraction = xpFraction,
            sessionsToday = sessionsToday,
            showMedallion = !largeText,
            modifier = Modifier.matchParentSize(),
        )
        MissionsBackButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = NudgeySpacing.XLarge, top = NudgeySpacing.Large)
                .align(Alignment.TopStart),
        )
        MissionsHelpButton(
            onClick = onHelp,
            modifier = Modifier
                .statusBarsPadding()
                .padding(end = NudgeySpacing.XLarge, top = NudgeySpacing.Large)
                .testTag("missions_help")
                .align(Alignment.TopEnd),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    start = NudgeySpacing.XXLarge,
                    end = NudgeySpacing.XXLarge,
                    bottom = NudgeySpacing.XXLarge,
                ),
        ) {
            Text(
                text = stringResource(Res.string.missions_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                ),
                color = palette.textHigh,
            )
            Text(
                text = stringResource(Res.string.missions_subtitle),
                modifier = Modifier.padding(top = 5.dp),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = palette.textMid,
            )
            if (largeText) {
                LevelCrest(
                    level = level,
                    stageLabel = stageLabel,
                    levelXp = levelXp,
                    levelXpSpan = levelXpSpan,
                    onClick = onLevel,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
        if (!largeText) {
            LevelCrest(
                level = level,
                stageLabel = stageLabel,
                levelXp = levelXp,
                levelXpSpan = levelXpSpan,
                onClick = onLevel,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp)
                    .widthIn(max = 190.dp),
            )
        }
    }
}

/**
 * The level crest: a filled level/stage pill (48dp touch) plus within-level XP.
 * At max level the XP span is zero, so only the pill is shown.
 */
@Composable
private fun LevelCrest(
    level: Int,
    stageLabel: String,
    levelXp: Int,
    levelXpSpan: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val pillShape = RoundedCornerShape(50)
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(Res.string.missions_level_details_cta),
                onClick = onClick,
            )
            .testTag("missions_level_badge"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(pillShape)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.missions_level_format, level, stageLabel),
                modifier = Modifier
                    .clip(pillShape)
                    .background(palette.accent)
                    .border(1.dp, palette.accentGlow.copy(alpha = 0.55f), pillShape)
                    .padding(horizontal = 11.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                ),
                color = palette.onAccent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (levelXpSpan > 0) {
            Text(
                text = stringResource(Res.string.missions_xp_format, levelXp, levelXpSpan),
                modifier = Modifier
                    .padding(top = 3.dp)
                    .clip(pillShape)
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    textAlign = TextAlign.Center,
                ),
                color = palette.textMid,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
