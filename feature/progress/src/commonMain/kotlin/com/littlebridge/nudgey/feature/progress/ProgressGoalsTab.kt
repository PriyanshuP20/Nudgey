package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
internal fun ProgressGoalsTab(
    state: ProgressUiState,
    onGoalListRange: (GoalListRange) -> Unit,
    onManageGoals: () -> Unit,
    onGoalClick: (GoalItemData) -> Unit,
    modifier: Modifier = Modifier,
) {
    val goals = state.goals
    ProgressMetricGrid(
        metrics = listOf(
            ProgressMetricSpec(
                label = stringResource(Res.string.progress_metric_daily_goals),
                value = progressFraction(goals.dailyCurrent, goals.dailyTarget),
                icon = Icons.Outlined.TrackChanges,
                tint = ProgressColors.Lime,
                container = Color(0xFF183D26),
                accentText = progressPercent(percent(goals.dailyCurrent, goals.dailyTarget)),
            ),
            ProgressMetricSpec(
                label = stringResource(Res.string.progress_metric_weekly_goals),
                value = progressFraction(goals.weeklyCurrent, goals.weeklyTarget),
                icon = Icons.Outlined.CalendarMonth,
                tint = ProgressColors.Purple,
                container = Color(0xFF2C1D43),
                accentText = progressPercent(percent(goals.weeklyCurrent, goals.weeklyTarget)),
            ),
            ProgressMetricSpec(
                label = stringResource(Res.string.progress_metric_monthly_goals),
                value = progressFraction(goals.monthlyCurrent, goals.monthlyTarget),
                icon = Icons.Outlined.EmojiEvents,
                tint = ProgressColors.Gold,
                container = Color(0xFF382D12),
                accentText = progressPercent(percent(goals.monthlyCurrent, goals.monthlyTarget)),
            ),
            ProgressMetricSpec(
                label = stringResource(Res.string.progress_metric_habit_days),
                value = progressFraction(goals.habitDays, goals.habitRangeDays),
                icon = Icons.Outlined.Eco,
                tint = ProgressColors.Lime,
                container = Color(0xFF183D26),
                accentText = progressPercent(percent(goals.habitDays, goals.habitRangeDays)),
            ),
        ),
        modifier = modifier,
    )
    Spacer(modifier = Modifier.height(14.dp))
    GoalsListCard(
        state = state,
        onGoalListRange = onGoalListRange,
        onGoalClick = onGoalClick,
    )
    Spacer(modifier = Modifier.height(14.dp))
    GoalCategoriesCard(
        categories = goals.categories,
        onManageGoals = onManageGoals,
    )
    Spacer(modifier = Modifier.height(14.dp))
    ProgressQuoteCard(
        title = stringResource(Res.string.progress_quote_goals_title),
        body = stringResource(Res.string.progress_quote_goals_body),
    )
}

@Composable
private fun GoalsListCard(
    state: ProgressUiState,
    onGoalListRange: (GoalListRange) -> Unit,
    onGoalClick: (GoalItemData) -> Unit,
) {
    val goals = state.goals
    ProgressGlassCard {
        Column(modifier = Modifier.padding(14.dp)) {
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
                        color = ProgressColors.Text,
                    )
                    Text(
                        text = progressDateSpan(goals.listRange),
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = ProgressColors.TextMuted,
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
    val fraction = if (item.target <= 0) 0f else item.current.toFloat() / item.target
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = RoundedCornerShape(16.dp),
                tintTop = Color.White.copy(alpha = 0.055f),
                tintBottom = Color.White.copy(alpha = 0.025f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.12f),
                        ProgressColors.BorderSoft,
                    ),
                ),
                shadowRadius = 5.dp,
                sheenAlpha = 0.05f,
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
                color = ProgressColors.Text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = progressGoalDescription(item),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.5.sp, lineHeight = 12.sp),
                color = ProgressColors.TextMuted,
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
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (fraction >= 1f) ProgressColors.Lime else ProgressColors.TextMuted,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ProgressColors.TextMuted,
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
        Column(modifier = Modifier.padding(14.dp)) {
            ProgressSectionHeader(
                title = stringResource(Res.string.progress_goal_categories),
                trailingLabel = stringResource(Res.string.progress_manage_goals),
                onTrailingClick = onManageGoals,
            )
            Spacer(modifier = Modifier.height(10.dp))
            categories.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { category ->
                        GoalCategoryTile(
                            category = category,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.028f))
            .border(1.dp, ProgressColors.BorderSoft, RoundedCornerShape(16.dp))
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
            color = ProgressColors.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = categoryValue(category),
            modifier = Modifier.padding(top = 1.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
            color = ProgressColors.TextMuted,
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

private fun goalVisual(kind: GoalItemKind): GoalVisual = when (kind) {
    GoalItemKind.SESSIONS -> GoalVisual(Icons.Outlined.TrackChanges, ProgressColors.Purple, Color(0xFF2C1D43))
    GoalItemKind.GOAL_DAYS -> GoalVisual(Icons.Outlined.CalendarMonth, ProgressColors.Lime, Color(0xFF183D26))
    GoalItemKind.MINUTES -> GoalVisual(Icons.Outlined.Schedule, ProgressColors.Blue, Color(0xFF1A2D45))
    GoalItemKind.STREAK -> GoalVisual(Icons.Outlined.LocalFireDepartment, ProgressColors.Coral, Color(0xFF3C241D))
}

private fun goalCategoryVisual(kind: GoalCategoryKind): GoalVisual = when (kind) {
    GoalCategoryKind.FOCUS -> GoalVisual(Icons.Outlined.Eco, ProgressColors.Lime, Color(0xFF183D26))
    GoalCategoryKind.CONSISTENCY -> GoalVisual(Icons.Outlined.CalendarMonth, ProgressColors.Purple, Color(0xFF2C1D43))
    GoalCategoryKind.FOCUS_TIME -> GoalVisual(Icons.Outlined.Schedule, ProgressColors.Blue, Color(0xFF1A2D45))
    GoalCategoryKind.STREAK -> GoalVisual(Icons.Outlined.LocalFireDepartment, ProgressColors.Coral, Color(0xFF3C241D))
}

private fun percent(current: Int, target: Int): Int {
    if (target <= 0) return 0
    return (current.toFloat() / target * 100).roundToInt().coerceIn(0, 100)
}
