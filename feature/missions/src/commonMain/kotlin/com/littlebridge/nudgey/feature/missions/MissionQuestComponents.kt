package com.littlebridge.nudgey.feature.missions

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassPill
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.nudgeySpring
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.WarmAmber
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.missions.resources.Res as MissionsRes
import com.littlebridge.nudgey.feature.missions.resources.missions_sapling
import com.littlebridge.nudgey.localization.*
import kotlin.math.ceil
import org.jetbrains.compose.resources.stringResource

/**
 * One weekly glass board. Rows are separated by hairlines and each opens the
 * mission detail; the surface itself is not scrollable.
 */
@Composable
internal fun MissionWeeklyBoard(
    missions: List<MissionProgress>,
    onMissionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    MissionGlassSection(
        modifier = modifier.testTag("missions_weekly_board"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
        ) {
            if (showHeader) {
                MissionSectionHeader(
                    title = stringResource(Res.string.missions_weekly_section),
                    resetLabel = stringResource(Res.string.missions_resets_weekly),
                )
            }
            missions.forEachIndexed { index, mission ->
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .height(1.dp)
                            .background(palette.glassBorderTop.copy(alpha = 0.12f)),
                    )
                }
                WeeklyMissionRow(
                    mission = mission,
                    onClick = { onMissionClick(mission.id) },
                )
            }
        }
    }
}

@Composable
internal fun WeeklyMissionRow(
    mission: MissionProgress,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val visual = missionVisual(mission.definition)
    val fraction = missionFraction(mission)
    val title = missionTitle(mission.definition)
    val progressLabel = stringResource(
        Res.string.missions_progress_format,
        mission.current,
        mission.target,
    )
    val completedStatus = if (mission.completed) {
        stringResource(Res.string.missions_status_completed)
    } else {
        null
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { completedStatus?.let { stateDescription = it } }
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.Top,
    ) {
        MissionIconTile(
            icon = visual.icon,
            tint = visual.tint,
            container = visual.container,
            size = 40.dp,
            iconSize = 20.dp,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = NudgeySpacing.Medium),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textHigh,
                )
                if (mission.completed) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .size(15.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.padding(top = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MissionProgressBar(
                    fraction = fraction,
                    modifier = Modifier.weight(1f),
                    contentDescription = "$title, $progressLabel",
                )
                Text(
                    text = progressLabel,
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = palette.textMid,
                    maxLines = 1,
                )
            }
        }
        MissionXpPill(
            xp = mission.rewardXp,
            completed = mission.completed,
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}

/**
 * Gilded expedition card for special missions. The sapling art is the crest; a
 * single slow sheen crosses the glass unless motion or memory is constrained.
 */
@Composable
internal fun MissionExpeditionCard(
    mission: MissionProgress,
    onMissionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowSheen: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val animateSheen = allowSheen && !reduceMotion && !lowRam
    val sheen: State<Float> = if (animateSheen) {
        rememberInfiniteTransition(label = "missionExpeditionSheen").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.FocusGlow,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "missionExpeditionSheenValue",
        )
    } else {
        remember { mutableStateOf(0f) }
    }
    val fraction = missionFraction(mission)
    val dots = mission.target.coerceIn(1, 7)
    val litDots = ceil(fraction * dots).toInt().coerceIn(0, dots)
    val completedStatus = if (mission.completed) {
        stringResource(Res.string.missions_status_completed)
    } else {
        null
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { onMissionClick(mission.id) }
            .semantics { completedStatus?.let { stateDescription = it } },
    ) {
        MissionGlassSection {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 188.dp),
            ) {
                Image(
                    painter = themePainter(
                        ThemeAssetSlot.MISSIONS_SAPLING,
                        MissionsRes.drawable.missions_sapling,
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .width(166.dp)
                        .height(150.dp),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to palette.glassOverlaySolid.copy(alpha = 0.94f),
                                0.66f to palette.glassOverlaySolid.copy(alpha = 0.46f),
                                1f to Color.Transparent,
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(WarmAmber.copy(alpha = 0.12f), Color.Transparent),
                            ),
                        ),
                )
                Canvas(modifier = Modifier.matchParentSize()) {
                    val p = sheen.value
                    if (p <= 0f) return@Canvas
                    val centerX = size.width * (p * 1.5f - 0.25f)
                    val halfBand = 48.dp.toPx()
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                WarmAmber.copy(alpha = 0.10f),
                                Color.Transparent,
                            ),
                            start = Offset(centerX - halfBand, 0f),
                            end = Offset(centerX + halfBand, size.height),
                        ),
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .padding(NudgeySpacing.Large),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MissionIconTile(
                            icon = Icons.Outlined.Star,
                            tint = WarmAmber,
                            container = WarmAmber.copy(alpha = 0.18f),
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                        Text(
                            text = missionTitle(mission.definition),
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.textHigh,
                        )
                        if (mission.completed) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = palette.accentInk,
                                modifier = Modifier
                                    .padding(start = 6.dp)
                                    .size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = missionDescription(mission.definition),
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        ),
                        color = palette.textMid,
                    )
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.missions_progress_format,
                                mission.current,
                                mission.target,
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.textMid,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                        MissionXpPill(
                            xp = mission.rewardXp,
                            completed = mission.completed,
                        )
                    }
                    ExpeditionDotPath(
                        dots = dots,
                        litDots = if (mission.completed) dots else litDots,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            WarmAmber.copy(alpha = 0.55f),
                            palette.glassBorderTop.copy(alpha = 0.12f),
                        ),
                    ),
                    shape = MissionCardShape,
                ),
        )
    }
}

@Composable
private fun ExpeditionDotPath(
    dots: Int,
    litDots: Int,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(dots) { index ->
            Box(
                modifier = Modifier
                    .size(if (index < litDots) 9.dp else 7.dp)
                    .clip(CircleShape)
                    .background(
                        if (index < litDots) {
                            WarmAmber
                        } else {
                            palette.glassBorderTop.copy(alpha = 0.30f)
                        },
                    ),
            )
        }
    }
}

/**
 * Completed and expired history. Completed entries get the warm trophy shelf;
 * expired entries keep the quiet history row styling. Empty branches preserve
 * the existing copy and "View active missions" action.
 */
@Composable
internal fun MissionCompletedShelf(
    completed: List<MissionHistoryEntry>,
    expired: List<MissionHistoryEntry>,
    onBrowseActive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    var selectedHistory by remember { mutableStateOf<MissionHistoryEntry?>(null) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("missions_completed_shelf"),
    ) {
        if (completed.isEmpty() && expired.isEmpty()) {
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
            return@Column
        }

        MissionSectionHeader(title = stringResource(Res.string.missions_completed))
        Spacer(modifier = Modifier.height(10.dp))
        if (completed.isEmpty()) {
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .nudgeyStaticGlass(
                        shape = MissionCardShape,
                        tintTop = palette.glassTintTop.copy(alpha = 0.92f),
                        tintBottom = palette.glassTintBottom.copy(alpha = 0.88f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                WarmAmber.copy(alpha = 0.34f),
                                palette.glassBorderTop.copy(alpha = 0.12f),
                            ),
                        ),
                        shadowRadius = 10.dp,
                        sheenAlpha = palette.glassSheen.alpha * 0.8f,
                    ),
            ) {
                completed.forEachIndexed { index, entry ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = NudgeySpacing.Medium)
                                .height(1.dp)
                                .background(palette.glassBorderTop.copy(alpha = 0.12f)),
                        )
                    }
                    TrophyRow(
                        entry = entry,
                        onClick = { selectedHistory = entry },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
        MissionSectionHeader(title = stringResource(Res.string.missions_expired))
        Spacer(modifier = Modifier.height(10.dp))
        if (expired.isEmpty()) {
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
            expired.forEach { entry ->
                val visual = missionVisual(entry.definition)
                MissionHistoryCard(
                    title = missionTitle(entry.definition),
                    cycleLabel = missionHistoryCycleLabel(entry),
                    completed = false,
                    xp = entry.xp,
                    icon = visual.icon,
                    tint = visual.tint,
                    container = visual.container,
                    onClick = { selectedHistory = entry },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }
        }
    }
    selectedHistory?.let { entry ->
        MissionHistoryDialog(
            entry = entry,
            onDismiss = { selectedHistory = null },
        )
    }
}

@Composable
private fun MissionHistoryDialog(
    entry: MissionHistoryEntry,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    MissionDialog(
        title = missionTitle(entry.definition),
        onDismiss = onDismiss,
    ) {
        MissionPeriodPill(label = missionPeriodLabel(entry.definition.period))
        Text(
            text = if (entry.completed) {
                stringResource(Res.string.missions_status_completed)
            } else {
                stringResource(Res.string.missions_status_expired)
            },
            modifier = Modifier
                .padding(top = 8.dp)
                .testTag("mission_history_status"),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (entry.completed) palette.accentInk else palette.textMid,
        )
        Text(
            text = missionHistoryCycleLabel(entry),
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMid,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        MissionDialogBody(missionDescription(entry.definition))
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        MissionXpPill(xp = entry.xp, completed = entry.completed)
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        MissionDialogBody(missionWhy(entry.definition))
        Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
        MissionDialogButton(
            label = stringResource(Res.string.settings_close),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TrophyRow(
    entry: MissionHistoryEntry,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("missions_history_row")
            .clickable(role = Role.Button, onClick = onClick)
            .padding(NudgeySpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MissionIconTile(
            icon = Icons.Outlined.EmojiEvents,
            tint = WarmAmber,
            container = WarmAmber.copy(alpha = 0.18f),
            size = 40.dp,
            iconSize = 20.dp,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = NudgeySpacing.Medium),
        ) {
            Text(
                text = missionTitle(entry.definition),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textHigh,
            )
            Text(
                text = missionHistoryCycleLabel(entry),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = palette.textMid,
            )
        }
        if (entry.xp > 0) {
            Text(
                text = stringResource(Res.string.missions_reward_xp, entry.xp),
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.accentInk,
                maxLines = 1,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.textMid,
            modifier = Modifier.padding(start = 4.dp).size(18.dp),
        )
    }
}

/**
 * Screen-owned reward beat. The chip has no animation of its own; the screen
 * controls enter/exit and timing.
 */
@Composable
internal fun MissionRewardChip(
    reward: MissionReward,
    stageLabel: String?,
    modifier: Modifier = Modifier,
) {
    if (reward.xp <= 0 && reward.levelUp == null) return
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(50)
    val label = if (reward.levelUp != null) {
        stringResource(
            Res.string.missions_level_format,
            reward.levelUp,
            stageLabel.orEmpty(),
        )
    } else {
        stringResource(Res.string.missions_reward_xp, reward.xp)
    }
    Box(
        modifier = modifier
            .testTag("missions_reward_chip")
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = palette.accentGlow.copy(alpha = 0.55f),
                spotColor = palette.accentGlow.copy(alpha = 0.65f),
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(palette.accent, palette.accentSecondary),
                ),
            )
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.24f), shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = palette.onAccent,
            maxLines = 1,
        )
    }
}

internal fun missionFraction(mission: MissionProgress): Float {
    if (mission.target <= 0) return 0f
    return (mission.current.toFloat() / mission.target).coerceIn(0f, 1f)
}
