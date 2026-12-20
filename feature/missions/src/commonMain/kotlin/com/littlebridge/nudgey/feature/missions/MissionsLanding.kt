package com.littlebridge.nudgey.feature.missions

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.missions.resources.Res as MissionsRes
import com.littlebridge.nudgey.feature.missions.resources.missions_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Compact level identity. The plant and growth ring stay recognizable, but the
 * former 326 dp hero is reduced to a header so today's next action is visible.
 */
@Composable
internal fun MissionLevelHeader(
    state: MissionsUiState,
    onHelp: () -> Unit,
    onLevel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val stageLabel = missionLevelStageLabel(state.levelStage)
    val plantScale = 0.88f + state.levelStage.ordinal.coerceIn(0, 4) * 0.03f
    val reduceMotion = rememberReduceMotion()
    val progress by animateFloatAsState(
        targetValue = state.experienceProgress,
        animationSpec = if (reduceMotion) snap() else tween(NudgeyMotion.Standard),
        label = "missionLevelProgress",
    )
    val animatedXp by animateIntAsState(
        targetValue = state.levelXp,
        animationSpec = if (reduceMotion) snap() else tween(NudgeyMotion.Standard),
        label = "missionLevelXp",
    )
    val levelDescription = if (state.levelXpSpan > 0) {
        stringResource(
            Res.string.missions_level_a11y,
            state.level,
            stageLabel,
            state.levelXp,
            state.levelXpSpan,
        )
    } else {
        stringResource(Res.string.missions_level_a11y_max, state.level, stageLabel)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                start = NudgeySpacing.XLarge,
                end = NudgeySpacing.Large,
                top = NudgeySpacing.Large,
                bottom = NudgeySpacing.Medium,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(NudgeyRadius.Large))
                .clickable(role = Role.Button, onClick = onLevel)
                .testTag("missions_level_badge")
                .semantics(mergeDescendants = true) {
                    contentDescription = levelDescription
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val stroke = 2.5.dp.toPx()
                    val inset = stroke / 2f
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.16f),
                        radius = (size.minDimension - stroke) / 2f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                    )
                    if (progress > 0f) {
                        drawArc(
                            color = palette.accent,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                            size = androidx.compose.ui.geometry.Size(
                                size.width - stroke,
                                size.height - stroke,
                            ),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                stroke,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            ),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.glassTintTop.copy(alpha = 0.42f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = themePainter(
                            ThemeAssetSlot.MISSIONS_SAPLING,
                            MissionsRes.drawable.missions_sapling,
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .graphicsLayer {
                                scaleX = plantScale
                                scaleY = plantScale
                            }
                            .then(
                                if (theme.id.isFire) {
                                    Modifier.testTag("missions_identity_ornament")
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = NudgeySpacing.Medium, end = NudgeySpacing.Small),
            ) {
                Text(
                    text = stringResource(
                        Res.string.missions_level_format,
                        state.level,
                        stageLabel,
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textHigh,
                )
                if (state.levelXpSpan > 0) {
                    Text(
                        text = stringResource(
                            Res.string.missions_xp_format,
                            animatedXp,
                            state.levelXpSpan,
                        ),
                        modifier = Modifier.padding(top = 1.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = palette.textMid,
                    )
                    MissionProgressBar(
                        fraction = progress,
                        modifier = Modifier.padding(top = 5.dp),
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.missions_level_max),
                        modifier = Modifier.padding(top = 1.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = palette.textMid,
                    )
                }
            }
        }
        MissionsHelpButton(onClick = onHelp)
    }
}

/**
 * Wave 2 Pilgrimage — daily stepping-stone state, a pure visual mapping of
 * existing completion state: LIT (claimed, accent-filled with check) →
 * NEXT (first incomplete, pulsing, "a session lights this stone") →
 * DORMANT (locked ahead). Completed always wins over next. No claim logic,
 * XP, or state changes — rendering inputs only.
 */
internal enum class MissionStoneState { LIT, NEXT, DORMANT }

internal fun missionStoneState(completed: Boolean, isNext: Boolean): MissionStoneState = when {
    completed -> MissionStoneState.LIT
    isNext -> MissionStoneState.NEXT
    else -> MissionStoneState.DORMANT
}

/** Compact daily journey: text plus connected markers, not another dashboard card. */
@Composable
internal fun DailyMissionProgress(
    missions: List<MissionProgress>,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val safeTotal = missions.size
    val safeCompleted = missions.count { it.completed }
    val firstIncomplete = missions.indexOfFirst { !it.completed }
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val animateCurrent = !reduceMotion && !lowRam && safeCompleted < safeTotal
    val pulse = if (animateCurrent) {
        rememberInfiniteTransition(label = "dailyTrailPulse").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = tween(NudgeyMotion.Ambient.Pulse),
                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
            ),
            label = "dailyTrailPulseValue",
        )
    } else {
        androidx.compose.runtime.rememberUpdatedState(0f)
    }
    val summary = stringResource(
        Res.string.missions_daily_journey_a11y,
        safeCompleted,
        safeTotal,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("missions_daily_meter")
            .semantics(mergeDescendants = true) { contentDescription = summary }
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.missions_daily_journey),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textHigh,
            )
            Text(
                text = stringResource(
                    Res.string.missions_progress_format,
                    safeCompleted,
                    safeTotal,
                ),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textMid,
            )
        }
        if (safeTotal > 0) {
            Row(
                modifier = Modifier.padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(safeTotal) { index ->
                    val mission = missions.getOrNull(index)
                    val visual = mission?.let { missionVisual(it.definition) }
                    val stoneState = missionStoneState(
                        completed = mission?.completed == true,
                        isNext = index == firstIncomplete,
                    )
                    val completionScale by animateFloatAsState(
                        targetValue = if (stoneState == MissionStoneState.LIT) 1f else 0.92f,
                        animationSpec = if (reduceMotion) {
                            snap()
                        } else {
                            tween(NudgeyMotion.Standard)
                        },
                        label = "dailyTrailMarkerScale",
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                val pulseScale = if (stoneState == MissionStoneState.NEXT && animateCurrent) {
                                    1f + 0.07f * pulse.value
                                } else {
                                    1f
                                }
                                scaleX = completionScale * pulseScale
                                scaleY = completionScale * pulseScale
                            }
                            .clip(CircleShape)
                            .background(
                                when (stoneState) {
                                    MissionStoneState.LIT -> palette.accent
                                    MissionStoneState.NEXT -> palette.accent.copy(alpha = 0.16f)
                                    MissionStoneState.DORMANT -> palette.glassTintTop.copy(alpha = 0.40f)
                                },
                            )
                            .border(
                                width = 1.5.dp,
                                color = when (stoneState) {
                                    MissionStoneState.DORMANT -> palette.textLow.copy(alpha = 0.45f)
                                    else -> palette.accent
                                },
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            stoneState == MissionStoneState.LIT -> Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = palette.onAccent,
                                modifier = Modifier.size(12.dp),
                            )
                            visual != null -> Icon(
                                imageVector = visual.icon,
                                contentDescription = null,
                                tint = if (stoneState == MissionStoneState.NEXT) palette.accentInk else palette.textLow,
                                modifier = Modifier.size(12.dp),
                            )
                            else -> Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(palette.textLow.copy(alpha = 0.55f)),
                            )
                        }
                    }
                    if (index < safeTotal - 1) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(
                                    if (stoneState == MissionStoneState.LIT) {
                                        palette.accent.copy(alpha = 0.55f)
                                    } else {
                                        palette.glassBorderTop.copy(alpha = 0.22f)
                                    },
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun FeaturedMissionCard(
    mission: MissionProgress,
    actions: MissionActionSet,
    confirming: Boolean,
    confirmFailed: Boolean,
    onAction: (MissionAction) -> Unit,
    onConfirm: (String) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val visual = missionVisual(mission.definition)
    val primary = actions.primary
    val primaryVisual = missionActionVisual(primary)
    val primaryConfirm = primary.kind == MissionActionKind.CONFIRM
    val confirmingLabel = stringResource(Res.string.missions_confirming)
    val confirmLabel = missionConfirmLabel(mission.definition)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("missions_featured")
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        MissionGlassSection {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(NudgeySpacing.Large),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    MissionIconTile(
                        icon = visual.icon,
                        tint = visual.tint,
                        container = visual.container,
                        size = 48.dp,
                        iconSize = 24.dp,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = NudgeySpacing.Medium),
                    ) {
                        Text(
                            text = stringResource(Res.string.missions_your_next_mission),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.3.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.accentInk,
                        )
                        Text(
                            text = missionTitle(mission.definition),
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .semantics { heading() },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = palette.textHigh,
                        )
                    }
                    MissionXpPill(xp = mission.rewardXp)
                }
                Text(
                    text = missionDescription(mission.definition),
                    modifier = Modifier.padding(top = NudgeySpacing.Small),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMid,
                )
                if (mission.target > 1) {
                    Row(
                        modifier = Modifier.padding(top = NudgeySpacing.Medium),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MissionProgressBar(
                            fraction = missionFraction(mission),
                            modifier = Modifier.weight(1f),
                            contentDescription = stringResource(
                                Res.string.missions_progress_format,
                                mission.current,
                                mission.target,
                            ),
                        )
                        Text(
                            text = stringResource(
                                Res.string.missions_progress_format,
                                mission.current,
                                mission.target,
                            ),
                            modifier = Modifier.padding(start = NudgeySpacing.Small),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMid,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Box(
                    modifier = Modifier
                        .testTag("missions_featured_action")
                        .semantics {
                            if (confirming) stateDescription = confirmingLabel
                        },
                ) {
                    MissionPrimaryButton(
                        label = if (primaryConfirm && confirming) {
                            confirmingLabel
                        } else {
                            primaryVisual.label
                        },
                        onClick = { onAction(primary) },
                        enabled = primary.kind != MissionActionKind.UNAVAILABLE && !confirming,
                        icon = primaryVisual.icon,
                    )
                }
                if (actions.confirm != null) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    Box(modifier = Modifier.testTag("missions_featured_confirm")) {
                        MissionSecondaryButton(
                            label = confirmLabel,
                            onClick = { onConfirm(mission.id) },
                            enabled = !confirming,
                        )
                    }
                }
                if (primary.kind == MissionActionKind.UNAVAILABLE) {
                    Text(
                        text = stringResource(Res.string.missions_need_focus),
                        modifier = Modifier.padding(top = NudgeySpacing.Small),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textLow,
                    )
                }
                if (confirmFailed) {
                    Text(
                        text = stringResource(Res.string.missions_confirm_failed),
                        modifier = Modifier
                            .padding(top = NudgeySpacing.Small)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.danger,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(1.5.dp, visual.tint.copy(alpha = 0.48f), MissionCardShape),
        )
    }
}

@Composable
internal fun DailyMissionList(
    missions: List<MissionProgress>,
    confirmingId: String?,
    failedId: String? = null,
    onMissionClick: (String) -> Unit,
    onAction: (MissionAction) -> Unit,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (missions.isEmpty()) return
    val palette = nudgeyTheme().palette
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.missions_other_missions),
            modifier = Modifier
                .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small)
                .semantics { heading() },
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = nudgeyTheme().palette.textHigh,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("missions_quest_trail")
                .padding(horizontal = NudgeySpacing.XLarge),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val x = 11.dp.toPx()
                drawLine(
                    color = palette.accent.copy(alpha = 0.16f),
                    start = androidx.compose.ui.geometry.Offset(x, 12.dp.toPx()),
                    end = androidx.compose.ui.geometry.Offset(x, size.height - 12.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                missions.forEach { mission ->
                    DailyMissionRow(
                        mission = mission,
                        confirming = confirmingId == mission.id,
                        failed = failedId == mission.id,
                        onMissionClick = { onMissionClick(mission.id) },
                        onAction = onAction,
                        onConfirm = onConfirm,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyMissionRow(
    mission: MissionProgress,
    confirming: Boolean,
    failed: Boolean,
    onMissionClick: () -> Unit,
    onAction: (MissionAction) -> Unit,
    onConfirm: (String) -> Unit,
) {
    val palette = nudgeyTheme().palette
    val visual = missionVisual(mission.definition)
    val action = missionActionSet(mission)
    val actionVisual = missionActionVisual(action.primary)
    val title = missionTitle(mission.definition)
    val confirmLabel = missionConfirmLabel(mission.definition)
    val status = if (mission.completed) {
        stringResource(Res.string.missions_status_completed)
    } else {
        null
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .clickable(role = Role.Button, onClick = onMissionClick)
            .testTag("missions_quest_stop")
            .semantics { status?.let { stateDescription = it } }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    if (mission.completed) {
                        palette.accent
                    } else {
                        palette.glassTintTop.copy(alpha = 0.48f)
                    },
                )
                .border(
                    width = 1.5.dp,
                    color = if (mission.completed) {
                        palette.accent
                    } else {
                        palette.textLow.copy(alpha = 0.45f)
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (mission.completed) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
        MissionIconTile(
            icon = visual.icon,
            tint = visual.tint,
            container = visual.container,
            modifier = Modifier.padding(start = NudgeySpacing.Medium),
            size = 38.dp,
            iconSize = 19.dp,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = NudgeySpacing.Medium),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (mission.completed) palette.textMid else palette.textHigh,
            )
            Text(
                text = if (mission.completed) {
                    stringResource(Res.string.missions_status_completed)
                } else if (action.confirm != null) {
                    stringResource(Res.string.missions_confirm_hint)
                } else {
                    missionDescription(mission.definition)
                },
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
            if (failed && !mission.completed) {
                Text(
                    text = stringResource(Res.string.missions_confirm_failed),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.danger,
                )
            }
        }
        if (mission.completed) {
            MissionXpPill(
                xp = mission.rewardXp,
                completed = true,
                modifier = Modifier.padding(start = NudgeySpacing.Small),
            )
        } else if (action.primary.kind != MissionActionKind.UNAVAILABLE) {
            if (action.confirm != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(
                            enabled = !confirming,
                            role = Role.Button,
                            onClick = { onConfirm(mission.id) },
                        )
                        .semantics { contentDescription = "$confirmLabel, $title" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { onAction(action.primary) }
                        .semantics { contentDescription = "${actionVisual.label}, $title" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = actionVisual.icon,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        } else {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = stringResource(Res.string.missions_action_unavailable),
                tint = palette.textLow,
                modifier = Modifier.padding(start = NudgeySpacing.Small).size(18.dp),
            )
        }
    }
}

@Composable
internal fun WeeklyMissionPreview(
    missions: List<MissionProgress>,
    focusDays: List<Boolean>,
    todayWeekIndex: Int,
    onMissionClick: (String) -> Unit,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val completed = missions.count { it.completed }
    val focusDayCount = focusDays.count { it }
    val focusDaysLabel = pluralStringResource(
        Res.plurals.missions_week_focus_days,
        focusDayCount,
        focusDayCount,
    )
    val dayLabels = listOf(
        stringResource(Res.string.missions_weekday_mon),
        stringResource(Res.string.missions_weekday_tue),
        stringResource(Res.string.missions_weekday_wed),
        stringResource(Res.string.missions_weekday_thu),
        stringResource(Res.string.missions_weekday_fri),
        stringResource(Res.string.missions_weekday_sat),
        stringResource(Res.string.missions_weekday_sun),
    )
    val next = nextWeeklyMission(missions)
    Column(modifier = modifier.fillMaxWidth().testTag("missions_weekly_preview")) {
        MissionSectionHeader(
            title = stringResource(Res.string.missions_weekly_section),
            trailingLabel = stringResource(Res.string.missions_view_all),
            trailingTestTag = "missions_weekly_view_all",
            trailingContentDescription = stringResource(Res.string.missions_view_all_weekly),
            onTrailingClick = onViewAll,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (missions.isEmpty()) {
            Text(
                text = stringResource(Res.string.missions_weekly_empty),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
            return@Column
        }
        MissionGlassSection {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("missions_week_strip")
                        .semantics(mergeDescendants = true) {
                            contentDescription = focusDaysLabel
                        },
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
                ) {
                    dayLabels.forEachIndexed { index, label ->
                        val focused = focusDays.getOrElse(index) { false }
                        val isToday = index == todayWeekIndex
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = if (isToday) palette.accentInk else palette.textLow,
                                maxLines = 1,
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (focused) {
                                            palette.accent
                                        } else {
                                            palette.glassTintTop.copy(alpha = 0.45f)
                                        },
                                    )
                                    .border(
                                        width = if (isToday) 1.5.dp else 1.dp,
                                        color = if (isToday || focused) {
                                            palette.accent
                                        } else {
                                            palette.textLow.copy(alpha = 0.38f)
                                        },
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (focused) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = palette.onAccent,
                                        modifier = Modifier.size(10.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.padding(top = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            Res.string.missions_weekly_preview_progress,
                            completed,
                            missions.size,
                        ),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMid,
                    )
                    Text(
                        text = focusDaysLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textLow,
                    )
                }
                MissionProgressBar(
                    fraction = if (missions.isEmpty()) 0f else completed.toFloat() / missions.size,
                    modifier = Modifier.padding(top = 7.dp),
                    contentDescription = stringResource(
                        Res.string.missions_weekly_preview_progress,
                        completed,
                        missions.size,
                    ),
                )
                Text(
                    text = if (next == null) {
                        stringResource(Res.string.missions_week_complete)
                    } else {
                        stringResource(
                            Res.string.missions_week_next_up,
                            missionTitle(next.definition),
                            next.current,
                            next.target,
                        )
                    },
                    modifier = Modifier.padding(top = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentInk,
                )
                missions.take(2).forEach { mission ->
                    WeeklyMissionRow(
                        mission = mission,
                        onClick = { onMissionClick(mission.id) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun SpecialMissionPreview(
    missions: List<MissionProgress>,
    onMissionClick: (String) -> Unit,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(modifier = modifier.fillMaxWidth().testTag("missions_special_preview")) {
        MissionSectionHeader(
            title = stringResource(Res.string.missions_special_section),
            trailingLabel = stringResource(Res.string.missions_view_all),
            trailingTestTag = "missions_special_view_all",
            trailingContentDescription = stringResource(Res.string.missions_view_all_special),
            onTrailingClick = onViewAll,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (missions.isEmpty()) {
            Text(
                text = stringResource(Res.string.missions_special_empty),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
            return@Column
        }
        val mission = missions.first()
        val visual = missionVisual(mission.definition)
        MissionGlassSection {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onMissionClick(mission.id) }
                    .padding(NudgeySpacing.Medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MissionIconTile(
                    icon = visual.icon,
                    tint = visual.tint,
                    container = visual.container,
                    size = 42.dp,
                    iconSize = 21.dp,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = NudgeySpacing.Medium),
                ) {
                    Text(
                        text = missionTitle(mission.definition),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textHigh,
                    )
                    Text(
                        text = stringResource(Res.string.missions_special_preview_hint),
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMid,
                    )
                }
                MissionXpPill(xp = mission.rewardXp, completed = mission.completed)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.textMid,
                    modifier = Modifier.padding(start = NudgeySpacing.XSmall).size(18.dp),
                )
            }
        }
    }
}

@Composable
internal fun MissionHistoryLink(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("missions_history_link")
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.EmojiEvents,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = stringResource(Res.string.missions_view_history),
            modifier = Modifier
                .weight(1f)
                .padding(start = NudgeySpacing.Medium),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textHigh,
        )
        Text(
            text = stringResource(Res.string.missions_history_count, count),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMid,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.textMid,
            modifier = Modifier.padding(start = NudgeySpacing.XSmall).size(18.dp),
        )
    }
}

@Composable
internal fun MissionChapterHeader(
    title: String,
    subtitle: String?,
    onBack: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MissionsBackButton(onClick = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = NudgeySpacing.Medium),
        ) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textHigh,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
            }
        }
        MissionsHelpButton(onClick = onHelp)
    }
}

@Composable
internal fun MissionsErrorBanner(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val refreshLabel = stringResource(Res.string.missions_refresh)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("missions_error_banner")
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .background(palette.danger.copy(alpha = 0.10f))
            .border(1.dp, palette.danger.copy(alpha = 0.34f), RoundedCornerShape(NudgeyRadius.Medium))
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = NudgeySpacing.Medium, end = NudgeySpacing.XSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.missions_error_inline),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMid,
        )
        TextButton(onClick = onRetry) {
            Text(refreshLabel)
        }
    }
}

@Composable
internal fun MissionCompletionNotice(modifier: Modifier = Modifier) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .testTag("missions_completion_notice")
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
            .clip(RoundedCornerShape(50))
            .background(palette.accent.copy(alpha = 0.14f))
            .border(1.dp, palette.accent.copy(alpha = 0.42f), RoundedCornerShape(50))
            .padding(horizontal = NudgeySpacing.Medium, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(Res.string.missions_mission_complete),
            modifier = Modifier.padding(start = 6.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.accentInk,
        )
    }
}

@Composable
internal fun AllDailyMissionsComplete(
    completed: Int,
    total: Int,
    xp: Int,
    onViewWeekly: () -> Unit,
    onViewSpecial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    MissionGlassSection(modifier = modifier.testTag("missions_daily_complete")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NudgeySpacing.XLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(palette.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = stringResource(Res.string.missions_daily_all_complete_title),
                modifier = Modifier
                    .padding(top = NudgeySpacing.Medium)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.missions_daily_all_complete_body),
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMid,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(
                    Res.string.missions_daily_all_complete_stats,
                    completed,
                    total,
                    xp,
                ),
                modifier = Modifier.padding(top = NudgeySpacing.Medium),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = palette.accentInk,
            )
            Row(
                modifier = Modifier.padding(top = NudgeySpacing.Large),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                MissionSecondaryButton(
                    label = stringResource(Res.string.missions_tab_weekly),
                    onClick = onViewWeekly,
                    modifier = Modifier.weight(1f),
                )
                MissionSecondaryButton(
                    label = stringResource(Res.string.missions_tab_special),
                    onClick = onViewSpecial,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
internal fun MissionsEmpty(
    title: String,
    body: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    NudgeyEmptyState(
        title = title,
        body = body,
        slot = ThemeAssetSlot.MISSIONS_SAPLING,
        fallbackArt = MissionsRes.drawable.missions_sapling,
        actionLabel = actionLabel,
        onAction = onAction,
        compact = true,
        modifier = modifier,
    )
}

internal data class MissionActionVisual(
    val label: String,
    val icon: ImageVector,
)

@Composable
internal fun missionActionVisual(action: MissionAction): MissionActionVisual = when (action.kind) {
    MissionActionKind.START_FOCUS -> MissionActionVisual(
        label = stringResource(Res.string.missions_start_focus),
        icon = Icons.Filled.PlayArrow,
    )
    MissionActionKind.START_BREAK -> MissionActionVisual(
        label = stringResource(Res.string.missions_start_break),
        icon = Icons.Outlined.Spa,
    )
    MissionActionKind.OPEN_APP_LIMITS -> MissionActionVisual(
        label = stringResource(Res.string.missions_open_app_limits),
        icon = Icons.Outlined.Lock,
    )
    MissionActionKind.CONFIRM -> MissionActionVisual(
        label = stringResource(Res.string.missions_mark_done),
        icon = Icons.Filled.Check,
    )
    MissionActionKind.COMPLETED -> MissionActionVisual(
        label = stringResource(Res.string.missions_status_completed),
        icon = Icons.Filled.Check,
    )
    MissionActionKind.UNAVAILABLE -> MissionActionVisual(
        label = stringResource(Res.string.missions_action_unavailable),
        icon = Icons.Outlined.Lock,
    )
}
