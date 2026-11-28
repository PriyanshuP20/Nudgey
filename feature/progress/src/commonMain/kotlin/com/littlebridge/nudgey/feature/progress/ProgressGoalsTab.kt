package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.localization.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
internal fun ProgressGoalsTab(
    state: ProgressUiState,
    onGoalListRange: (GoalListRange) -> Unit,
    onManageGoals: () -> Unit,
    onGoalClick: (GoalItemData) -> Unit,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
) {
    val goals = state.goals
    val palette = nudgeyTheme().palette
    val metrics = listOf(
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_daily_goals),
            value = progressFraction(goals.dailyCurrent, goals.dailyTarget),
            icon = Icons.Outlined.TrackChanges,
            tint = nudgeySemanticColors().lime,
            container = palette.accent.copy(alpha = 0.14f),
            accentText = progressPercent(percent(goals.dailyCurrent, goals.dailyTarget)),
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_weekly_goals),
            value = progressFraction(goals.weeklyCurrent, goals.weeklyTarget),
            icon = Icons.Outlined.CalendarMonth,
            tint = nudgeySemanticColors().purple,
            container = palette.accent.copy(alpha = 0.14f),
            accentText = progressPercent(percent(goals.weeklyCurrent, goals.weeklyTarget)),
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_monthly_goals),
            value = progressFraction(goals.monthlyCurrent, goals.monthlyTarget),
            icon = Icons.Outlined.EmojiEvents,
            tint = nudgeySemanticColors().gold,
            container = palette.accent.copy(alpha = 0.14f),
            accentText = progressPercent(percent(goals.monthlyCurrent, goals.monthlyTarget)),
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_habit_days),
            value = progressFraction(goals.habitDays, goals.habitRangeDays),
            icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
            tint = nudgeySemanticColors().lime,
            container = palette.accent.copy(alpha = 0.14f),
            accentText = progressPercent(percent(goals.habitDays, goals.habitRangeDays)),
        ),
    )
    if (wide) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XLarge),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                ProgressMetricGrid(metrics = metrics, columns = 2)
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                GoalsListCard(
                    state = state,
                    onGoalListRange = onGoalListRange,
                    onGoalClick = onGoalClick,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                GoalCategoriesCard(
                    categories = goals.categories,
                    onManageGoals = onManageGoals,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                ProgressQuoteCard(
                    title = stringResource(Res.string.progress_quote_goals_title),
                    body = stringResource(Res.string.progress_quote_goals_body),
                )
            }
        }
    } else {
        ProgressMetricGrid(metrics = metrics, modifier = modifier)
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        GoalsListCard(
            state = state,
            onGoalListRange = onGoalListRange,
            onGoalClick = onGoalClick,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        GoalCategoriesCard(
            categories = goals.categories,
            onManageGoals = onManageGoals,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        ProgressQuoteCard(
            title = stringResource(Res.string.progress_quote_goals_title),
            body = stringResource(Res.string.progress_quote_goals_body),
        )
    }
}

@Composable
private fun GoalsListCard(
    state: ProgressUiState,
    onGoalListRange: (GoalListRange) -> Unit,
    onGoalClick: (GoalItemData) -> Unit,
) {
    val goals = state.goals
    ProgressGlassCard {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = progressGoalListTitle(state.goalListRange),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = nudgeySemanticColors().text,
                    )
                    Text(
                        text = progressDateSpan(goals.listRange),
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = nudgeySemanticColors().textMuted,
                    )
                }
                ProgressSegmentedControl(
                    options = listOf(
                        GoalListRange.DAILY to stringResource(Res.string.progress_chart_daily),
                        GoalListRange.WEEKLY to stringResource(Res.string.progress_chart_weekly),
                        GoalListRange.MONTHLY to stringResource(Res.string.progress_chart_monthly),
                    ),
                    selected = state.goalListRange,
                    onSelect = { onGoalListRange(it as GoalListRange) },
                )
            }
            Spacer(modifier = Modifier.height(11.dp))
            goals.items.forEach { item ->
                GoalRow(
                    item = item,
                    onClick = { onGoalClick(item) },
                )
                Spacer(modifier = Modifier.height(7.dp))
            }
        }
    }
}

@Composable
private fun GoalRow(
    item: GoalItemData,
    onClick: () -> Unit,
) {
    val visual = goalVisual(item.kind)
    val palette = nudgeyTheme().palette
    val fraction = if (item.target <= 0) 0f else item.current.toFloat() / item.target
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(NudgeyRadius.Medium),
                tintTop = palette.glassBorderTop.copy(alpha = 0.055f),
                tintBottom = palette.glassBorderBottom.copy(alpha = 0.025f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.12f),
                        palette.glassBorderBottom,
                    ),
                ),
                shadowRadius = 5.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProgressIconTile(
            icon = visual.icon,
            tint = visual.tint,
            container = visual.container,
            size = 38.dp,
            iconSize = 19.dp,
        )
        Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
            Text(
                text = progressGoalTitle(item),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = nudgeySemanticColors().text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = progressGoalDescription(item),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.5.sp, lineHeight = 12.sp),
                color = nudgeySemanticColors().textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProgressTrackBar(
                    fraction = fraction,
                    modifier = Modifier.weight(1f),
                    height = 5.dp,
                )
                Text(
                    text = progressGoalProgress(item),
                    modifier = Modifier.padding(start = NudgeySpacing.Small),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (fraction >= 1f) nudgeySemanticColors().lime else nudgeySemanticColors().textMuted,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = nudgeySemanticColors().textMuted,
                    modifier = Modifier.padding(start = 2.dp).size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun GoalCategoriesCard(
    categories: List<GoalCategoryData>,
    onManageGoals: () -> Unit,
) {
    ProgressGlassCard {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            ProgressSectionHeader(
                title = stringResource(Res.string.progress_goal_categories),
                trailingLabel = stringResource(Res.string.progress_manage_goals),
                onTrailingClick = onManageGoals,
            )
            Spacer(modifier = Modifier.height(10.dp))
            categories.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(NudgeySpacing.Small),
                ) {
                    row.forEach { category ->
                        GoalCategoryTile(
                            category = category,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            }
        }
    }
}

@Composable
private fun GoalCategoryTile(
    category: GoalCategoryData,
    modifier: Modifier = Modifier,
) {
    val visual = goalCategoryVisual(category.kind)
    val palette = nudgeyTheme().palette
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .background(palette.glassBorderTop.copy(alpha = 0.028f))
            .border(1.dp, nudgeySemanticColors().borderSoft, RoundedCornerShape(NudgeyRadius.Medium))
            .padding(10.dp),
    ) {
        ProgressIconTile(
            icon = visual.icon,
            tint = visual.tint,
            container = visual.container,
            size = 30.dp,
            iconSize = 15.dp,
        )
        Text(
            text = progressGoalCategoryLabel(category.kind),
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = nudgeySemanticColors().text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = categoryValue(category),
            modifier = Modifier.padding(top = 1.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
            color = nudgeySemanticColors().textMuted,
            maxLines = 1,
        )
        Row(
            modifier = Modifier.padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressTrackBar(
                fraction = category.percent / 100f,
                modifier = Modifier.weight(1f),
                height = 4.dp,
            )
            Text(
                text = progressPercent(category.percent),
                modifier = Modifier.padding(start = 6.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = visual.tint,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun categoryValue(category: GoalCategoryData): String = when (category.kind) {
    GoalCategoryKind.FOCUS_TIME -> "${progressDuration(category.current)} / ${progressDuration(category.target)}"
    GoalCategoryKind.FOCUS -> progressFraction(category.current, category.target)
    GoalCategoryKind.CONSISTENCY -> progressFraction(category.current, category.target)
    GoalCategoryKind.STREAK -> progressFraction(category.current, category.target)
}

private data class GoalVisual(
    val icon: ImageVector,
    val tint: Color,
    val container: Color,
)

@Composable
private fun goalVisual(kind: GoalItemKind): GoalVisual = when (kind) {
    GoalItemKind.SESSIONS -> GoalVisual(
        Icons.Outlined.TrackChanges,
        nudgeySemanticColors().purple,
        nudgeySemanticColors().purple.copy(alpha = 0.14f),
    )
    GoalItemKind.GOAL_DAYS -> GoalVisual(
        Icons.Outlined.CalendarMonth,
        nudgeySemanticColors().lime,
        nudgeySemanticColors().lime.copy(alpha = 0.14f),
    )
    GoalItemKind.MINUTES -> GoalVisual(
        Icons.Outlined.Schedule,
        nudgeySemanticColors().blue,
        nudgeySemanticColors().blue.copy(alpha = 0.14f),
    )
    GoalItemKind.STREAK -> GoalVisual(
        Icons.Outlined.LocalFireDepartment,
        nudgeySemanticColors().coral,
        nudgeySemanticColors().coral.copy(alpha = 0.16f),
    )
}

@Composable
private fun goalCategoryVisual(kind: GoalCategoryKind): GoalVisual = when (kind) {
    GoalCategoryKind.FOCUS -> GoalVisual(
        themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
        nudgeySemanticColors().lime,
        nudgeySemanticColors().lime.copy(alpha = 0.14f),
    )
    GoalCategoryKind.CONSISTENCY -> GoalVisual(
        Icons.Outlined.CalendarMonth,
        nudgeySemanticColors().purple,
        nudgeySemanticColors().purple.copy(alpha = 0.14f),
    )
    GoalCategoryKind.FOCUS_TIME -> GoalVisual(
        Icons.Outlined.Schedule,
        nudgeySemanticColors().blue,
        nudgeySemanticColors().blue.copy(alpha = 0.14f),
    )
    GoalCategoryKind.STREAK -> GoalVisual(
        Icons.Outlined.LocalFireDepartment,
        nudgeySemanticColors().coral,
        nudgeySemanticColors().coral.copy(alpha = 0.16f),
    )
}

private fun percent(current: Int, target: Int): Int {
    if (target <= 0) return 0
    return (current.toFloat() / target * 100).roundToInt().coerceIn(0, 100)
}