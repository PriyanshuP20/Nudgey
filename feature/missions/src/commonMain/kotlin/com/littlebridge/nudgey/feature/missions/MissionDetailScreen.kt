package com.littlebridge.nudgey.feature.missions

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.missions.resources.Res as MissionsRes
import com.littlebridge.nudgey.feature.missions.resources.missions_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
fun MissionDetailScreen(
    missionId: String?,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onStartFocus: () -> Unit = {},
    onStartBreak: () -> Unit = {},
    onOpenAppLimits: () -> Unit = {},
    viewModel: MissionDetailViewModel = koinViewModel(),
) {
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val confirmState by viewModel.confirmState.collectAsStateWithLifecycle()
    val id = missionId?.takeIf { it.isNotBlank() }
    val mission = id?.let(state::mission)
    val missionTitleText = mission?.let { missionTitle(it.definition) }.orEmpty()
    val actionSet = mission?.let(::missionActionSet)
    val confirming = confirmState.pending && confirmState.missionId == mission?.id
    val confirmFailed = confirmState.failed && confirmState.missionId == mission?.id
    val confirmingLabel = stringResource(Res.string.missions_confirming)

    LaunchedEffect(state.loaded, state.error, mission) {
        if (state.loaded && !state.error && mission == null) onBack()
    }

    MissionsPage(
        modifier = modifier,
        bottomContentPadding = 140.dp,
        isRefreshing = state.refreshing,
        onRefresh = viewModel::refresh,
        bottomBar = if (mission != null && !mission.completed && actionSet != null) {
            {
                val dockBackdrop = LocalMissionGlassBackdrop.current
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
                            listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                                MaterialTheme.colorScheme.background,
                            ),
                        ),
                    )
                }
                val primary = actionSet.primary
                val primaryVisual = missionActionVisual(primary)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(dockSurface)
                        .clip(dockShape)
                        .navigationBarsPadding()
                        .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .testTag("mission_action_primary")
                                .semantics {
                                    if (confirming) stateDescription = confirmingLabel
                                },
                        ) {
                        MissionPrimaryButton(
                            label = if (primary.kind == MissionActionKind.CONFIRM && confirming) {
                                confirmingLabel
                            } else {
                                primaryVisual.label
                            },
                            onClick = {
                                when (primary.kind) {
                                    MissionActionKind.START_FOCUS -> onStartFocus()
                                    MissionActionKind.START_BREAK -> onStartBreak()
                                    MissionActionKind.OPEN_APP_LIMITS -> onOpenAppLimits()
                                    MissionActionKind.CONFIRM -> {
                                        haptics.perform(NudgeyHaptic.MISSION_CLAIM)
                                        viewModel.confirmHabit(primary.missionId)
                                    }
                                    MissionActionKind.COMPLETED,
                                    MissionActionKind.UNAVAILABLE,
                                    -> Unit
                                }
                            },
                            enabled = primary.kind != MissionActionKind.UNAVAILABLE && !confirming,
                            icon = primaryVisual.icon,
                        )
                        }
                        if (primary.kind == MissionActionKind.UNAVAILABLE) {
                            Text(
                                text = stringResource(Res.string.missions_need_focus),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = NudgeySpacing.XSmall),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textLow,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                        if (confirmFailed) {
                            Text(
                                text = stringResource(Res.string.missions_confirm_failed),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = NudgeySpacing.XSmall)
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.danger,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
            }
        } else {
            null
        },
    ) {
        // Stable marker for navigation tests.
        androidx.compose.foundation.layout.Box(
            androidx.compose.ui.Modifier.testTag("mission_detail"),
        )
        MissionDetailHero(
            onBack = onBack,
            visual = mission?.let { missionVisual(it.definition) },
            useSapling = mission?.definition?.rule == MissionId.FOCUS_25 || mission == null,
        )
        if (state.error && mission == null) {
            MissionsEmpty(
                title = stringResource(Res.string.missions_error_title),
                body = stringResource(Res.string.missions_error_body),
                actionLabel = stringResource(Res.string.missions_retry),
                onAction = viewModel::refresh,
            )
            return@MissionsPage
        }
        if (id == null || mission == null) {
            return@MissionsPage
        }
        Column(
            modifier = Modifier
                .padding(horizontal = NudgeySpacing.XLarge)
                .semantics { paneTitle = missionTitleText },
        ) {
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            MissionPeriodPill(label = missionPeriodLabel(mission.definition.period))
            Text(
                text = missionTitleText,
                modifier = Modifier
                    .padding(top = 10.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    lineHeight = 37.sp,
                ),
                color = palette.textHigh,
            )
            Text(
                text = missionDescription(mission.definition),
                modifier = Modifier.padding(top = 5.dp),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp,
                ),
                color = palette.textMid,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            MissionXpPill(
                xp = mission.rewardXp,
                completed = mission.completed,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            MissionProgressCard(mission = mission)
            if (mission.completed) {
                Spacer(modifier = Modifier.height(10.dp))
                MissionCompletedCard(rewardXp = mission.rewardXp)
            }
            if (mission.definition.manual && !mission.completed && mission.definition.rule != null) {
                Spacer(modifier = Modifier.height(10.dp))
                ManualMissionCard(
                    canConfirm = mission.canConfirm,
                    confirming = confirming,
                    confirmLabel = missionConfirmLabel(mission.definition),
                    onConfirm = {
                        haptics.perform(NudgeyHaptic.MISSION_CLAIM)
                        viewModel.confirmHabit(mission.id)
                    },
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
            val steps = missionSteps(mission.definition)
            if (steps.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.missions_what_to_do),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                steps.forEachIndexed { index, step ->
                    MissionStepRow(
                        step = step,
                        isLast = index == steps.lastIndex,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            }
            MissionWhyCard(why = missionWhy(mission.definition))
            Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
        }
    }
}

@Composable
private fun MissionDetailHero(
    onBack: () -> Unit,
    visual: MissionVisual?,
    useSapling: Boolean,
) {
    val palette = nudgeyTheme().palette
    Box(modifier = Modifier.fillMaxWidth().height(326.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(330.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            (visual?.tint ?: palette.accent).copy(alpha = 0.22f),
                            palette.accentSecondary.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        if (useSapling) {
            Image(
                painter = themePainter(ThemeAssetSlot.MISSIONS_SAPLING, MissionsRes.drawable.missions_sapling),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 42.dp, end = NudgeySpacing.XLarge, bottom = NudgeySpacing.XSmall)
                    .fillMaxWidth()
                    .height(282.dp),
            )
        } else if (visual != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(184.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                visual.container,
                                palette.glassTintTop.copy(alpha = 0.62f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .border(1.dp, visual.tint.copy(alpha = 0.42f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                MissionIconTile(
                    icon = visual.icon,
                    tint = visual.tint,
                    container = visual.container,
                    size = 112.dp,
                    iconSize = 54.dp,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )
        MissionsBackButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = NudgeySpacing.XLarge, top = 10.dp)
                .align(Alignment.TopStart),
        )
    }
}

@Composable
private fun MissionProgressCard(mission: MissionProgress) {
    val palette = nudgeyTheme().palette
    MissionGlassSection {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.missions_progress_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textHigh,
                )
                Text(
                    text = stringResource(
                        Res.string.missions_progress_format,
                        mission.current,
                        mission.target,
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (mission.completed) palette.accentInk else palette.textHigh,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            MissionProgressBar(
                fraction = mission.current.toFloat() / mission.target,
                modifier = Modifier.height(7.dp),
                contentDescription = stringResource(
                    Res.string.missions_progress_format,
                    mission.current,
                    mission.target,
                ),
            )
        }
    }
}

@Composable
private fun MissionCompletedCard(rewardXp: Int) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NudgeyRadius.Large))
            .background(palette.accent.copy(alpha = 0.08f))
            .border(1.dp, palette.accent.copy(alpha = 0.32f), RoundedCornerShape(NudgeyRadius.Large))
            .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium)
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(palette.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = palette.onAccent,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = if (rewardXp > 0) {
                stringResource(Res.string.missions_detail_completed, rewardXp)
            } else {
                stringResource(Res.string.missions_detail_completed_no_xp)
            },
            modifier = Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.accentInk,
        )
    }
}

@Composable
private fun ManualMissionCard(
    canConfirm: Boolean,
    confirming: Boolean,
    confirmLabel: String,
    onConfirm: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    MissionGlassSection {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            Text(
                text = stringResource(Res.string.missions_manual_note),
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = palette.textMid,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            if (canConfirm) {
                Box(modifier = Modifier.testTag("mission_action_confirm")) {
                    MissionSecondaryButton(
                        label = if (confirming) {
                            stringResource(Res.string.missions_confirming)
                        } else {
                            confirmLabel
                        },
                        onClick = onConfirm,
                        enabled = !confirming,
                    )
                }
            } else {
                Text(
                    text = stringResource(Res.string.missions_need_focus),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textLow,
                )
            }
        }
    }
}

@Composable
private fun MissionStepRow(
    step: MissionStep,
    isLast: Boolean,
) {
    val palette = nudgeyTheme().palette
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(palette.glassTintTop)
                    .border(1.dp, palette.accent.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when (step.icon) {
                        MissionStepIcon.START -> Icons.Filled.PlayArrow
                        MissionStepIcon.TIMER -> Icons.Outlined.Timer
                        MissionStepIcon.CHECK -> Icons.Filled.Check
                    },
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(21.dp),
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(palette.accent.copy(alpha = 0.22f)),
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = NudgeySpacing.Large, top = 3.dp, bottom = if (isLast) 0.dp else 18.dp),
        ) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                ),
                color = palette.textHigh,
            )
            Text(
                text = step.description,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun MissionWhyCard(why: String) {
    val palette = nudgeyTheme().palette
    MissionGlassSection {
        Row(
            modifier = Modifier.padding(NudgeySpacing.Large),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(WarmAmber.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = WarmAmber,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.padding(start = NudgeySpacing.Medium)) {
                Text(
                    text = stringResource(Res.string.missions_why_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textHigh,
                )
                Text(
                    text = why,
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                    color = palette.textMid,
                )
            }
        }
    }
}
