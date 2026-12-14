package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.feature.progress.progressGreen

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.progress.resources.Res as ProgressRes
import com.littlebridge.nudgey.feature.progress.resources.progress_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
internal fun ProgressStreakCalendarCard(
    data: CalendarData,
    currentStreak: Int,
    showStreakNumbers: Boolean = true,
    canGoNext: Boolean,
    isCurrentMonth: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    var dragAmount by remember { mutableFloatStateOf(0f) }
    ProgressGlassCard(
        modifier = modifier.pointerInput(canGoNext) {
            detectHorizontalDragGestures(
                onDragStart = { dragAmount = 0f },
                onHorizontalDrag = { _, delta -> dragAmount += delta },
                onDragEnd = {
                    when {
                        dragAmount > 80f -> onPrevious()
                        dragAmount < -80f && canGoNext -> onNext()
                    }
                    dragAmount = 0f
                },
                onDragCancel = { dragAmount = 0f },
            )
        },
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.progress_streak_calendar),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = nudgeySemanticColors().text,
                    )
                    Text(
                        text = stringResource(Res.string.progress_streak_calendar_subtitle),
                        modifier = Modifier.padding(top = 3.dp),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp, lineHeight = 15.sp),
                        color = nudgeySemanticColors().textMuted,
                    )
                    if (!isCurrentMonth) {
                        TextButton(
                            onClick = onToday,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.progress_calendar_today),
                                style = MaterialTheme.typography.labelMedium,
                                color = nudgeySemanticColors().lime,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(NudgeyRadius.Medium))
                        .background(palette.glassBorderTop.copy(alpha = 0.035f))
                        .border(1.dp, nudgeySemanticColors().borderSoft, RoundedCornerShape(NudgeyRadius.Medium))
                        .padding(horizontal = 5.dp, vertical = NudgeySpacing.XSmall),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CalendarArrow(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        label = stringResource(Res.string.progress_calendar_previous),
                        enabled = true,
                        onClick = onPrevious,
                    )
                    Text(
                        text = progressMonthYear(data.year, data.month),
                        modifier = Modifier
                            .clip(RoundedCornerShape(NudgeyRadius.Medium))
                            .clickable(role = Role.Button, onClick = onMonthClick)
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 5.dp)
                            .testTag("progress_calendar_month"),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = nudgeySemanticColors().text,
                        maxLines = 1,
                    )
                    CalendarArrow(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        label = stringResource(Res.string.progress_calendar_next),
                        enabled = canGoNext,
                        onClick = onNext,
                    )
                }
            }
            Spacer(modifier = Modifier.height(15.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        repeat(7) { index ->
                            Text(
                                text = progressWeekdayShort(index),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = nudgeySemanticColors().textFaint,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    CalendarGrid(data)
                }
                Column(
                    modifier = Modifier
                        .width(132.dp)
                        .padding(start = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .height(120.dp)
                            .fillMaxWidth()
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        nudgeySemanticColors().lime.copy(alpha = 0.17f),
                                        progressGreen().copy(alpha = 0.03f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    ) {
                        Image(
                            painter = themePainter(ThemeAssetSlot.PROGRESS_SAPLING, ProgressRes.drawable.progress_sapling),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                        )
                    }
                    Text(
                        text = if (showStreakNumbers) {
                            progressStreakGrowing(currentStreak)
                        } else {
                            stringResource(Res.string.progress_calm_streak_growing)
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = nudgeySemanticColors().lime,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                    Text(
                        text = stringResource(
                            nudgeyTheme().copy.streakCalendarDescription,
                        ),
                        modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.5.sp, lineHeight = 13.sp),
                        color = nudgeySemanticColors().textMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarArrow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .testTag("calendar_arrow")
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) nudgeySemanticColors().textMuted else nudgeySemanticColors().textFaint.copy(alpha = 0.35f),
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun CalendarGrid(data: CalendarData) {
    val total = data.leadingEmpty + data.days.size
    val rows = (total + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(rows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                repeat(7) { column ->
                    val index = row * 7 + column - data.leadingEmpty
                    if (index in data.days.indices) {
                        CalendarDayCell(data.days[index], modifier = Modifier.weight(1f))
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDayData,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val dateLabel = progressDateShort(day.epochDay)
    val todayLabel = stringResource(Res.string.a11y_calendar_today)
    val focusedLabel = stringResource(Res.string.a11y_calendar_focused)
    val noFocusLabel = stringResource(Res.string.a11y_calendar_no_focus)
    val futureLabel = stringResource(Res.string.a11y_calendar_future)
    val stateLabel = when {
        day.isToday && day.focused -> "$todayLabel, $focusedLabel"
        day.isToday -> "$todayLabel, $noFocusLabel"
        day.focused -> focusedLabel
        day.future -> futureLabel
        else -> noFocusLabel
    }
    val background = when {
        day.isToday && day.focused -> nudgeySemanticColors().lime.copy(alpha = 0.22f)
        day.isToday -> nudgeySemanticColors().lime.copy(alpha = 0.06f)
        day.focused -> nudgeySemanticColors().lime.copy(alpha = 0.13f)
        else -> palette.glassBorderTop.copy(alpha = 0.02f)
    }
    val border = when {
        day.isToday -> nudgeySemanticColors().lime.copy(alpha = 0.80f)
        day.focused -> nudgeySemanticColors().lime.copy(alpha = 0.28f)
        else -> nudgeySemanticColors().borderSoft
    }
    Box(
        modifier = modifier
            .height(30.dp)
            .clip(CircleShape)
            .background(background)
            .border(if (day.isToday) 1.2.dp else 1.dp, border, CircleShape)
            .testTag(if (day.isToday) "streak_today" else "streak_day_${day.epochDay}")
            .semantics {
                contentDescription = dateLabel
                stateDescription = stateLabel
            },
        contentAlignment = Alignment.Center,
    ) {
        when {
            day.isToday -> {
                Text(
                    text = day.day.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = nudgeySemanticColors().lime,
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(nudgeySemanticColors().lime),
                )
            }
            day.focused -> Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = nudgeySemanticColors().lime,
                modifier = Modifier.size(14.dp),
            )
            else -> Text(
                text = day.day.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (day.future) nudgeySemanticColors().textFaint.copy(alpha = 0.55f) else nudgeySemanticColors().textMuted,
            )
        }
    }
}

@Composable
internal fun ProgressMilestoneCard(
    milestones: List<StreakMilestoneData>,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProgressGlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(15.dp)) {
            ProgressSectionHeader(
                title = stringResource(Res.string.progress_streak_milestones),
                trailingLabel = stringResource(Res.string.progress_view_all),
                onTrailingClick = onViewAll,
            )
            Text(
                text = stringResource(Res.string.progress_streak_milestones_desc),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp, lineHeight = 15.sp),
                color = nudgeySemanticColors().textMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .height(1.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = NudgeySpacing.XLarge)
                        .background(nudgeySemanticColors().lime.copy(alpha = 0.32f)),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    milestones.forEach { milestone ->
                        key(milestone.milestone.name) {
                            ProgressMilestoneNode(milestone)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressMilestoneNode(milestone: StreakMilestoneData) {
    val reduceMotion = rememberReduceMotion()
    // Saved guard: the lock → motif swap is celebrated once, and never replayed
    // after rotation or a data refresh that happens to re-emit unlocked = true.
    var celebrated by rememberSaveable(milestone.milestone.name) { mutableStateOf(false) }
    val celebrateNow = milestone.unlocked && !celebrated
    LaunchedEffect(milestone.unlocked) {
        if (milestone.unlocked) celebrated = true
    }
    val enterDuration = motionDuration(NudgeyMotion.Emphasized, reduceMotion)
    val exitDuration = motionDuration(NudgeyMotion.Fast, reduceMotion)
    Column(
        modifier = Modifier.width(58.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (milestone.unlocked) {
                        nudgeySemanticColors().lime.copy(alpha = 0.15f)
                    } else {
                        nudgeySemanticColors().glassSoft
                    },
                )
                .border(
                    1.dp,
                    if (milestone.unlocked) nudgeySemanticColors().lime.copy(alpha = 0.45f) else nudgeySemanticColors().borderSoft,
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = milestone.unlocked,
                transitionSpec = {
                    if (celebrateNow) {
                        (scaleIn(initialScale = 0.6f, animationSpec = tween(enterDuration)) +
                            fadeIn(tween(enterDuration))) togetherWith
                            (scaleOut(targetScale = 0.6f, animationSpec = tween(exitDuration)) +
                                fadeOut(tween(exitDuration)))
                    } else {
                        fadeIn(tween(NudgeyMotion.Instant)) togetherWith
                            fadeOut(tween(NudgeyMotion.Instant))
                    }
                },
                label = "streakMilestoneUnlock",
            ) { unlocked ->
                Icon(
                    imageVector = if (unlocked) themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves) else Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = if (unlocked) nudgeySemanticColors().lime else nudgeySemanticColors().textFaint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = progressDayCount(milestone.days),
            modifier = Modifier.padding(top = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = if (milestone.unlocked) nudgeySemanticColors().text else nudgeySemanticColors().textMuted,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Text(
            text = progressMilestoneName(milestone.milestone),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.4.sp, lineHeight = 9.sp),
            color = nudgeySemanticColors().textFaint,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}