package com.littlebridge.nudgey.feature.missions

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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
import androidx.compose.ui.platform.LocalLayoutDirection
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
import androidx.compose.ui.unit.LayoutDirection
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
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin
import org.jetbrains.compose.resources.stringResource

/**
 * The daily summary strip that replaces the old level card. It is deliberately
 * not clickable: the crest owns level/XP and this only mirrors today's mission
 * count.
 */
@Composable
internal fun MissionDailyMeter(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val gems = total.coerceIn(0, 8)
    val lit = completed.coerceIn(0, gems)
    val summary = stringResource(Res.string.missions_today_section) + ": " +
        stringResource(Res.string.missions_progress_format, completed, total) + ", " +
        stringResource(Res.string.missions_resets_daily)
    MissionGlassSection(
        modifier = modifier
            .semantics(mergeDescendants = true) { contentDescription = summary }
            .testTag("missions_daily_meter"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NudgeySpacing.Large, vertical = 13.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(Res.string.missions_today_section),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textHigh,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        Res.string.missions_progress_format,
                        completed,
                        total,
                    ),
                    modifier = Modifier.padding(start = NudgeySpacing.Small),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textMid,
                    maxLines = 1,
                )
            }
            if (gems > 0) {
                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(gems) { index ->
                        DailyGem(filled = index < lit)
                    }
                }
            }
            Text(
                text = stringResource(Res.string.missions_resets_daily),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun DailyGem(filled: Boolean) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier = Modifier
            .size(11.dp)
            .rotate(45f)
            .clip(shape)
            .background(if (filled) palette.accent else palette.glassTintTop.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                color = if (filled) palette.accent else palette.glassBorderTop.copy(alpha = 0.30f),
                shape = shape,
            ),
    )
}

/**
 * Chapter tabs with a deterministic Dp-driven pill. Icon row: Today, DateRange,
 * Star and a trophy. At large font scale the icons drop out and labels wrap to
 * two lines so the full chapter name survives.
 */
@Composable
internal fun MissionChapterTabs(
    selected: MissionTab,
    counts: Map<MissionTab, Int>,
    onSelect: (MissionTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val fontScale = LocalDensity.current.fontScale
    val largeFont = fontScale > 1.3f
    val reduceMotion = rememberReduceMotion()
    val tabHeight = 60.dp + ((fontScale.coerceIn(1f, 2f) - 1f) * 36f).dp
    val specs = listOf(
        ChapterTabSpec(
            tab = MissionTab.DAILY,
            label = stringResource(Res.string.missions_tab_daily),
            icon = themeMotif(Icons.Outlined.Today, Icons.Outlined.Waves),
        ),
        ChapterTabSpec(
            tab = MissionTab.WEEKLY,
            label = stringResource(Res.string.missions_tab_weekly),
            icon = themeMotif(Icons.Outlined.DateRange, Icons.Outlined.Waves),
        ),
        ChapterTabSpec(
            tab = MissionTab.SPECIAL,
            label = stringResource(Res.string.missions_tab_special),
            icon = themeMotif(Icons.Outlined.AutoAwesome, Icons.Outlined.Star),
        ),
        ChapterTabSpec(
            tab = MissionTab.COMPLETED,
            label = stringResource(Res.string.missions_tab_completed),
            icon = Icons.Outlined.EmojiEvents,
        ),
    )
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val backdrop = LocalMissionGlassBackdrop.current
    val track = if (backdrop != null) {
        Modifier.nudgeyGlassPill(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.30f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.38f),
            shadowRadius = 10.dp,
        )
    } else {
        Modifier
            .clip(shape)
            .background(palette.glassTintTop)
    }
    val gap = NudgeySpacing.XSmall
    val layoutDirection = LocalLayoutDirection.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(tabHeight + gap * 2)
            .then(track)
            .clip(shape)
            .border(1.dp, palette.accent.copy(alpha = 0.25f), shape)
            .padding(gap)
            .selectableGroup()
            .testTag("missions_chapters"),
    ) {
        if (specs.isEmpty()) return@BoxWithConstraints
        val slotWidth = ((maxWidth - gap * (specs.size - 1)) / specs.size).coerceAtLeast(0.dp)
        val slotHeight = maxHeight.coerceAtLeast(0.dp)
        val selectedIndex = specs.indexOfFirst { it.tab == selected }.coerceAtLeast(0)
        val slotOffset = if (layoutDirection == LayoutDirection.Rtl) {
            (slotWidth + gap) * (specs.size - 1 - selectedIndex)
        } else {
            (slotWidth + gap) * selectedIndex
        }
        val spring = if (reduceMotion) snap<Dp>() else nudgeySpring<Dp>()
        val pillX by animateDpAsState(
            targetValue = slotOffset,
            animationSpec = spring,
            label = "missionChapterPillX",
        )
        val pillWidth by animateDpAsState(
            targetValue = slotWidth,
            animationSpec = spring,
            label = "missionChapterPillWidth",
        )
        Box(
            modifier = Modifier
                .absoluteOffset(x = pillX, y = 0.dp)
                .width(pillWidth)
                .height(slotHeight)
                .clip(RoundedCornerShape(NudgeyRadius.Medium))
                .background(palette.accent),
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            specs.forEach { spec ->
                val count = counts[spec.tab] ?: 0
                val isSelected = spec.tab == selected
                val contentColor = if (isSelected) palette.onAccent else palette.textMid
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(tabHeight)
                        .clip(RoundedCornerShape(NudgeyRadius.Medium))
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(spec.tab) },
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = "${spec.label}, $count"
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        if (!largeFont) {
                            Icon(
                                imageVector = spec.icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Text(
                            text = spec.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = contentColor,
                            textAlign = TextAlign.Center,
                            maxLines = if (largeFont) 2 else 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = if (isSelected) contentColor else palette.textMid,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private data class ChapterTabSpec(
    val tab: MissionTab,
    val label: String,
    val icon: ImageVector,
)

/**
 * The daily mission trail: a decorative vine on the start side, with each
 * mission as a glass stop. Exactly one ambient pulse is owned here and only the
 * first incomplete node reads it.
 */
@Composable
internal fun MissionQuestTrail(
    missions: List<MissionProgress>,
    onMissionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val pulse: State<Float> = if (!reduceMotion && !lowRam) {
        rememberInfiniteTransition(label = "missionTrailPulse").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Pulse,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "missionTrailPulseValue",
        )
    } else {
        remember { mutableStateOf(0f) }
    }
    val firstIncomplete = missions.indexOfFirst { !it.completed }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("missions_quest_trail"),
    ) {
        QuestVine(modifier = Modifier.matchParentSize())
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium),
        ) {
            missions.forEachIndexed { index, mission ->
                MissionQuestStop(
                    mission = mission,
                    completed = mission.completed,
                    isNext = index == firstIncomplete,
                    pulse = pulse,
                    onClick = { onMissionClick(mission.id) },
                )
            }
        }
    }
}

@Composable
private fun QuestVine(modifier: Modifier = Modifier) {
    val palette = nudgeyTheme().palette
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier = modifier) {
        if (size.height <= 0f) return@Canvas
        val inset = 9.dp.toPx()
        val centerX = if (rtl) size.width - inset else inset
        val mirror = if (rtl) -1f else 1f
        val amplitude = 2.5.dp.toPx()
        val path = Path()
        val segments = 28
        path.moveTo(centerX, 0f)
        for (i in 1..segments) {
            val fraction = i.toFloat() / segments
            val wave = sin(fraction * PI * 3.0).toFloat() * amplitude
            path.lineTo(centerX + wave * mirror, size.height * fraction)
        }
        drawPath(
            path = path,
            color = palette.glassBorderTop.copy(alpha = 0.28f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun MissionQuestStop(
    mission: MissionProgress,
    completed: Boolean,
    isNext: Boolean,
    pulse: State<Float>,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val visual = missionVisual(mission.definition)
    val fraction = missionFraction(mission)
    val completedStatus = if (completed) {
        stringResource(Res.string.missions_status_completed)
    } else {
        null
    }
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp)
                .testTag("missions_quest_stop")
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { completedStatus?.let { stateDescription = it } },
        ) {
            MissionGlassSection {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(NudgeySpacing.Medium),
                    verticalAlignment = Alignment.Top,
                ) {
                    MissionIconWithRing(
                        visual = visual,
                        fraction = fraction,
                        completed = completed,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = NudgeySpacing.Medium),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = missionTitle(mission.definition),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = palette.textHigh,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (completed) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = palette.accentInk,
                                    modifier = Modifier
                                        .padding(start = 6.dp)
                                        .size(16.dp),
                                )
                            }
                        }
                        Text(
                            text = missionDescription(mission.definition),
                            modifier = Modifier.padding(top = 3.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 16.5.sp,
                            ),
                            color = palette.textMid,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.padding(top = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MissionProgressBar(
                                fraction = fraction,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                            MissionXpPill(
                                xp = mission.rewardXp,
                                completed = completed,
                            )
                        }
                    }
                }
            }
            if (completed) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .border(
                            width = 1.5.dp,
                            color = palette.accent.copy(alpha = 0.55f),
                            shape = MissionCardShape,
                        ),
                )
            }
        }
        QuestStatusNode(
            completed = completed,
            isNext = isNext,
            pulse = pulse,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 26.dp),
        )
    }
}

@Composable
private fun QuestStatusNode(
    completed: Boolean,
    isNext: Boolean,
    pulse: State<Float>,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier.size(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (completed) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = palette.accent.copy(alpha = 0.35f),
                        shape = CircleShape,
                    ),
            )
        }
        if (isNext) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        val p = pulse.value
                        alpha = 0.35f - p * 0.18f
                        scaleX = 1f + p * 0.55f
                        scaleY = 1f + p * 0.55f
                    }
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.55f)),
            )
        }
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(
                    when {
                        completed -> palette.accent
                        isNext -> palette.accent.copy(alpha = 0.20f)
                        else -> palette.glassTintTop.copy(alpha = 0.70f)
                    },
                )
                .border(
                    width = 1.5.dp,
                    color = when {
                        completed -> palette.accent
                        isNext -> palette.accent
                        else -> palette.textLow.copy(alpha = 0.55f)
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(9.dp),
                )
            }
        }
    }
}

@Composable
private fun MissionIconWithRing(
    visual: MissionVisual,
    fraction: Float,
    completed: Boolean,
) {
    val palette = nudgeyTheme().palette
    val ringColor = if (completed) palette.accent else palette.accentInk
    Box(
        modifier = Modifier.size(56.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 3.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = palette.glassTintTop.copy(alpha = 0.22f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            val sweep = fraction.coerceIn(0f, 1f) * 360f
            if (sweep > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        MissionIconTile(
            icon = visual.icon,
            tint = visual.tint,
            container = visual.container,
            size = 42.dp,
            iconSize = 21.dp,
        )
    }
}

/**
 * One weekly glass board. Rows are separated by hairlines and each opens the
 * mission detail; the surface itself is not scrollable.
 */
@Composable
internal fun MissionWeeklyBoard(
    missions: List<MissionProgress>,
    onMissionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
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
            MissionSectionHeader(
                title = stringResource(Res.string.missions_weekly_section),
                resetLabel = stringResource(Res.string.missions_resets_weekly),
            )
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
private fun WeeklyMissionRow(
    mission: MissionProgress,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val visual = missionVisual(mission.definition)
    val fraction = missionFraction(mission)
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
                    text = missionTitle(mission.definition),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textHigh,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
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
                )
                Text(
                    text = stringResource(
                        Res.string.missions_progress_format,
                        mission.current,
                        mission.target,
                    ),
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { onMissionClick(mission.id) },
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
                            modifier = Modifier.padding(start = 10.dp),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.textHigh,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = missionDescription(mission.definition),
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        ),
                        color = palette.textMid,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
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
                    TrophyRow(entry = entry)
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
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }
        }
    }
}

@Composable
private fun TrophyRow(entry: MissionHistoryEntry) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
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

private fun missionFraction(mission: MissionProgress): Float {
    if (mission.target <= 0) return 0f
    return (mission.current.toFloat() / mission.target).coerceIn(0f, 1f)
}
