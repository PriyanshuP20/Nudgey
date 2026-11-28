package com.littlebridge.nudgey.feature.home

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun TodayScreen(
    goal: OnboardingGoal,
    mood: DailyMood?,
    sessionsToday: Int,
    dailyGoalSessions: Int,
    streakDays: Int,
    dateLabel: String,
    missionTitle: String?,
    missionDescription: String?,
    onStartFocus: (Int) -> Unit,
    onOpenActivity: (String) -> Unit,
    onOpenMission: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val activities = rememberFeaturedActivities()
    val plan = remember(goal, mood, sessionsToday, dailyGoalSessions, activities) {
        recommendToday(goal, mood, sessionsToday, dailyGoalSessions, activities)
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backdropGradient)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XLarge)
                .padding(top = NudgeySpacing.XXLarge, bottom = NudgeySpacing.XXLarge + bottomContentPadding),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.today_title),
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.textHigh,
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textMid,
                    )
                }
                NudgeyIconButton(
                    icon = Icons.Outlined.Close,
                    contentDescription = stringResource(Res.string.today_dismiss),
                    onClick = onDismiss,
                    modifier = Modifier.testTag("today_dismiss"),
                    tint = palette.textMid,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(goal.labelRes()),
                modifier = Modifier
                    .clip(NudgeyRadius.PillShape)
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(1.dp, palette.accent.copy(alpha = 0.32f), NudgeyRadius.PillShape)
                    .padding(horizontal = NudgeySpacing.Medium, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = palette.accentInk,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            TodayCard(
                title = stringResource(Res.string.today_focus_title),
                icon = Icons.Outlined.Timer,
                accent = palette.accent,
            ) {
                Text(
                    text = stringResource(Res.string.today_focus_minutes, plan.focusMinutes),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Text(
                    text = stringResource(plan.reason.reasonRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMid,
                )
                if (streakDays > 0) {
                    Text(
                        text = stringResource(Res.string.today_streak, streakDays),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentInk,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                TodayAction(
                    label = stringResource(Res.string.today_start_focus),
                    onClick = { onStartFocus(plan.focusMinutes) },
                    testTag = "today_focus_start",
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            plan.activity?.let { activity ->
                TodayCard(
                    title = stringResource(Res.string.today_activity_title),
                    icon = activity.icon,
                    accent = activity.tint,
                ) {
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textHigh,
                    )
                    Text(
                        text = activity.duration,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMid,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    TodayAction(
                        label = stringResource(Res.string.today_try_activity),
                        onClick = { onOpenActivity(activity.id) },
                        testTag = "today_activity_start",
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            }
            TodayCard(
                title = stringResource(Res.string.today_mission_title),
                icon = Icons.Outlined.TrackChanges,
                accent = palette.accentSecondary,
            ) {
                if (missionTitle != null) {
                    Text(
                        text = missionTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textHigh,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!missionDescription.isNullOrBlank()) {
                        Text(
                            text = missionDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMid,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    TodayAction(
                        label = stringResource(Res.string.today_view_mission),
                        onClick = onOpenMission,
                        testTag = "today_mission_open",
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.today_all_missions_done),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textMid,
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.62f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.22f), shape)
            .padding(NudgeySpacing.Large),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.size(NudgeySpacing.Small))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textMid,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        content()
    }
}

@Composable
private fun TodayAction(label: String, onClick: () -> Unit, testTag: String) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(NudgeyRadius.PillShape)
            .background(palette.accent)
            .nudgeyFocusRing(NudgeyRadius.PillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = NudgeySpacing.XLarge)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccent,
        )
    }
}

private fun OnboardingGoal.labelRes(): org.jetbrains.compose.resources.StringResource = when (this) {
    OnboardingGoal.LESS_FOCUS -> Res.string.onboarding_goal_less_focus
    OnboardingGoal.BUILD_HABIT -> Res.string.onboarding_goal_build_habit
    OnboardingGoal.SLEEP_BETTER -> Res.string.onboarding_goal_sleep_better
    OnboardingGoal.REDUCE_SCROLLING -> Res.string.onboarding_goal_reduce_scrolling
}

private fun TodayReason.reasonRes(): org.jetbrains.compose.resources.StringResource = when (this) {
    TodayReason.RECOVER -> Res.string.today_reason_recover
    TodayReason.HABIT -> Res.string.today_reason_habit
    TodayReason.WIND_DOWN -> Res.string.today_reason_wind_down
    TodayReason.RESET -> Res.string.today_reason_reset
    TodayReason.GOAL_MET -> Res.string.today_reason_goal_met
}
