package com.littlebridge.nudgey.feature.missions

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.missions.resources.Res as MissionsRes
import com.littlebridge.nudgey.feature.missions.resources.missions_sapling
import com.littlebridge.nudgey.localization.*
import kotlin.math.sin
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeyRingWeight
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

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

    MissionsPage(modifier = modifier, bottomContentPadding = bottomContentPadding) {
        MissionsHero(onBack = onBack, onHelp = { showHelp = true })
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
                    MissionLevelCard(
                        level = state.level,
                        stageLabel = missionLevelStageLabel(state.levelStage),
                        xp = state.totalXp,
                        nextLevelXp = state.nextLevelXp,
                        fraction = state.experienceProgress,
                        onClick = { showLevel = true },
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    MissionTabRow(
                        selected = selectedTab,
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
                    when (selectedTab) {
                        MissionTab.DAILY -> {
                            DailySection(state, onMissionClick)
                            Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                            WeeklySection(state, onMissionClick)
                            Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                            SpecialSection(
                                state = state,
                                onMissionClick = onMissionClick,
                                onViewAll = { selectedTab = MissionTab.SPECIAL },
                            )
                        }
                        MissionTab.WEEKLY -> WeeklySection(state, onMissionClick)
                        MissionTab.SPECIAL -> SpecialSection(
                            state = state,
                            onMissionClick = onMissionClick,
                            onViewAll = null,
                        )
                        MissionTab.COMPLETED -> CompletedSection(
                            state = state,
                            onBrowseActive = { selectedTab = MissionTab.DAILY },
                        )
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                }
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = NudgeySpacing.XLarge)) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                MissionLevelCard(
                    level = state.level,
                    stageLabel = missionLevelStageLabel(state.levelStage),
                    xp = state.totalXp,
                    nextLevelXp = state.nextLevelXp,
                    fraction = state.experienceProgress,
                    onClick = { showLevel = true },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                MissionTabRow(
                    selected = selectedTab,
                    onSelect = { selectedTab = it },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                when (selectedTab) {
                    MissionTab.DAILY -> {
                        DailySection(state, onMissionClick)
                        Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                        WeeklySection(state, onMissionClick)
                        Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                        SpecialSection(
                            state = state,
                            onMissionClick = onMissionClick,
                            onViewAll = { selectedTab = MissionTab.SPECIAL },
                        )
                    }
                    MissionTab.WEEKLY -> WeeklySection(state, onMissionClick)
                    MissionTab.SPECIAL -> SpecialSection(
                        state = state,
                        onMissionClick = onMissionClick,
                        onViewAll = null,
                    )
                    MissionTab.COMPLETED -> CompletedSection(
                        state = state,
                        onBrowseActive = { selectedTab = MissionTab.DAILY },
                    )
                }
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
            Text(
                text = stringResource(Res.string.missions_xp_format, state.totalXp, state.nextLevelXp),
                modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
            Spacer(modifier = Modifier.height(10.dp))
            MissionProgressBar(fraction = state.experienceProgress)
            Text(
                text = stringResource(Res.string.missions_level_next, state.nextLevelXp),
                modifier = Modifier.padding(top = NudgeySpacing.Small),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textLow,
            )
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
private fun MissionsHero(
    onBack: () -> Unit,
    onHelp: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val isOcean = nudgeyTheme().id.isOcean
    val reduceMotion = rememberReduceMotion()
    val swimTransition = rememberInfiniteTransition(label = "missionsTurtle")
    // Keep the swim phase as State; derive drift/bob inside graphicsLayer so the
    // loop invalidates only the layer, and never register it outside Ocean.
    val swim = if (isOcean && !reduceMotion) {
        swimTransition.animateFloat(
            initialValue = 0f,
            targetValue = 6.2832f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.LongLoop,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "missionsTurtleSwim",
        )
    } else {
        null
    }
    Box(modifier = Modifier.fillMaxWidth().height(326.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 72.dp)
                .width(NudgeyArtSize.Large)
                .height(NudgeyArtSize.Large)
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.accent.copy(alpha = 0.20f),
                            palette.accentSecondary.copy(alpha = 0.05f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 72.dp, end = NudgeySpacing.Large)
                .width(NudgeyArtSize.Standard)
                .height(224.dp)
                .testTag("missions_medallion"),
            contentAlignment = Alignment.Center,
        ) {
            if (isOcean) {
                Box(
                    modifier = Modifier
                        .size(NudgeyArtSize.Standard)
                        .clip(CircleShape)
                        .border(
                            width = NudgeyRingWeight.Standard,
                            color = palette.accent.copy(alpha = 0.55f),
                            shape = CircleShape,
                        ),
                ) {
                    Image(
                        painter = themePainter(
                            ThemeAssetSlot.MISSIONS_SAPLING,
                            MissionsRes.drawable.missions_sapling,
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val phase = swim?.value ?: 0.9f
                                val drift = sin(phase)
                                val bob = sin(phase * 2f + 0.9f)
                                // Crop the baked-in ring outside the porthole and
                                // let the turtle glide inside its circular frame.
                                val zoom = 1.07f + 0.010f * sin(phase * 0.5f)
                                scaleX = zoom
                                scaleY = zoom
                                translationX = drift * 4.dp.toPx()
                                translationY = bob * 3.dp.toPx()
                                rotationZ = drift * 0.9f
                            },
                    )
                }
            } else {
                Image(
                    painter = themePainter(
                        ThemeAssetSlot.MISSIONS_SAPLING,
                        MissionsRes.drawable.missions_sapling,
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.TopEnd,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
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
                .height(140.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.94f)),
                    ),
                ),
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
                .padding(start = NudgeySpacing.XXLarge, end = NudgeySpacing.XXLarge, bottom = NudgeySpacing.XXLarge),
        ) {
            Text(
                text = stringResource(Res.string.missions_title),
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
        }
    }
}

@Composable
private fun DailySection(
    state: MissionsUiState,
    onMissionClick: (String) -> Unit,
) {
    MissionSectionHeader(
        title = stringResource(Res.string.missions_today_section),
        resetLabel = stringResource(Res.string.missions_resets_daily),
    )
    Spacer(modifier = Modifier.height(10.dp))
    state.dailyMissions.forEach { mission ->
        MissionCardFor(mission, onMissionClick)
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
    }
}

@Composable
private fun WeeklySection(
    state: MissionsUiState,
    onMissionClick: (String) -> Unit,
) {
    MissionSectionHeader(
        title = stringResource(Res.string.missions_weekly_section),
        resetLabel = stringResource(Res.string.missions_resets_weekly),
    )
    Spacer(modifier = Modifier.height(10.dp))
    state.weeklyMissions.forEach { mission ->
        MissionCardFor(mission, onMissionClick)
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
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
    )
    Spacer(modifier = Modifier.height(10.dp))
    state.specialMissions.forEach { mission ->
        SpecialMissionCard(
            title = missionTitle(mission.definition),
            description = missionDescription(mission.definition),
            progressText = stringResource(
                Res.string.missions_progress_format,
                mission.current,
                mission.target,
            ),
            rewardXp = mission.rewardXp,
            progressFraction = mission.current.toFloat() / mission.target,
            completed = mission.completed,
            onClick = { onMissionClick(mission.id) },
        )
    }
}

@Composable
private fun MissionCardFor(
    mission: MissionProgress,
    onMissionClick: (String) -> Unit,
) {
    val visual = missionVisual(mission.definition)
    MissionCard(
        title = missionTitle(mission.definition),
        description = missionDescription(mission.definition),
        progressText = stringResource(
            Res.string.missions_progress_format,
            mission.current,
            mission.target,
        ),
        rewardXp = mission.rewardXp,
        progressFraction = mission.current.toFloat() / mission.target,
        icon = visual.icon,
        tint = visual.tint,
        container = visual.container,
        completed = mission.completed,
        onClick = { onMissionClick(mission.id) },
    )
}

@Composable
private fun CompletedSection(
    state: MissionsUiState,
    onBrowseActive: () -> Unit,
) {
    if (state.completedHistory.isEmpty() && state.expiredHistory.isEmpty()) {
        MissionSectionHeader(title = stringResource(Res.string.missions_completed))
        Spacer(modifier = Modifier.height(10.dp))
        NudgeyEmptyState(
            title = stringResource(Res.string.missions_empty_title),
            body = stringResource(Res.string.missions_completed_empty),
            slot = ThemeAssetSlot.MISSIONS_SAPLING,
            fallbackArt = MissionsRes.drawable.missions_sapling,
            actionLabel = stringResource(Res.string.missions_view_active),
            onAction = onBrowseActive,
            compact = true,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
        return
    }
    MissionSectionHeader(title = stringResource(Res.string.missions_completed))
    Spacer(modifier = Modifier.height(10.dp))
    if (state.completedHistory.isEmpty()) {
        NudgeyEmptyState(
            title = stringResource(Res.string.missions_empty_title),
            body = stringResource(Res.string.missions_completed_empty),
            slot = ThemeAssetSlot.MISSIONS_SAPLING,
            fallbackArt = MissionsRes.drawable.missions_sapling,
            actionLabel = stringResource(Res.string.missions_view_active),
            onAction = onBrowseActive,
            compact = true,
        )
    } else {
        state.completedHistory.forEach { entry ->
            HistoryRow(entry)
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        }
    }
    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
    MissionSectionHeader(title = stringResource(Res.string.missions_expired))
    Spacer(modifier = Modifier.height(10.dp))
    if (state.expiredHistory.isEmpty()) {
        NudgeyEmptyState(
            title = stringResource(Res.string.missions_empty_title),
            body = stringResource(Res.string.missions_expired_empty),
            slot = ThemeAssetSlot.MISSIONS_SAPLING,
            fallbackArt = MissionsRes.drawable.missions_sapling,
            actionLabel = stringResource(Res.string.missions_view_active),
            onAction = onBrowseActive,
            compact = true,
        )
    } else {
        state.expiredHistory.forEach { entry ->
            HistoryRow(entry)
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        }
    }
}

@Composable
private fun HistoryRow(entry: MissionHistoryEntry) {
    val visual = missionVisual(entry.definition)
    MissionHistoryCard(
        title = missionTitle(entry.definition),
        cycleLabel = missionHistoryCycleLabel(entry),
        completed = entry.completed,
        xp = entry.xp,
        icon = visual.icon,
        tint = visual.tint,
        container = visual.container,
    )
}
