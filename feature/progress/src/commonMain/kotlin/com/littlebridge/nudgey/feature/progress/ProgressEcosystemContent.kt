package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationBloom
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationEvent
import com.littlebridge.nudgey.core.designsystem.component.NudgeyCelebrationKind
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.home_start_focus
import com.littlebridge.nudgey.localization.progress_arrival_body
import com.littlebridge.nudgey.localization.progress_arrival_title
import com.littlebridge.nudgey.localization.progress_ecosystem_continue
import com.littlebridge.nudgey.localization.progress_ecosystem_field_notes
import com.littlebridge.nudgey.localization.progress_ecosystem_field_notes_body
import com.littlebridge.nudgey.localization.progress_ecosystem_field_notes_hint
import com.littlebridge.nudgey.localization.progress_ecosystem_next_body
import com.littlebridge.nudgey.localization.progress_ecosystem_next_remaining
import com.littlebridge.nudgey.localization.progress_ecosystem_new_stage_body
import com.littlebridge.nudgey.localization.progress_ecosystem_new_stage_title
import com.littlebridge.nudgey.localization.progress_ecosystem_next_title
import com.littlebridge.nudgey.localization.progress_ecosystem_title
import com.littlebridge.nudgey.localization.progress_ecosystem_week_active_days
import com.littlebridge.nudgey.localization.progress_ecosystem_week_days_sentence
import com.littlebridge.nudgey.localization.progress_ecosystem_week_empty_body
import com.littlebridge.nudgey.localization.progress_ecosystem_week_empty_title
import com.littlebridge.nudgey.localization.progress_ecosystem_week_fewer
import com.littlebridge.nudgey.localization.progress_ecosystem_week_first
import com.littlebridge.nudgey.localization.progress_ecosystem_week_focus
import com.littlebridge.nudgey.localization.progress_ecosystem_week_more
import com.littlebridge.nudgey.localization.progress_ecosystem_week_sessions
import com.littlebridge.nudgey.localization.progress_ecosystem_week_title_grove
import com.littlebridge.nudgey.localization.progress_ecosystem_week_title_reef
import com.littlebridge.nudgey.localization.streak_milestone_banner
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The living-world Progress screen for Forest/Ocean. Detailed analytics live
 * behind the Field Notes tabs; the first view is the world, the next stage and
 * the week.
 */
internal data class ProgressAnalyticsActions(
    val onOverviewChartMode: (OverviewChartMode) -> Unit,
    val onFocusChartMode: (FocusChartMode) -> Unit,
    val onPreviousMonth: () -> Unit,
    val onNextMonth: () -> Unit,
    val onMilestones: () -> Unit,
    val onCurrentMonth: () -> Unit,
    val onMonthClick: () -> Unit,
    val onManageGoals: () -> Unit,
    val onGoalClick: (GoalItemData) -> Unit,
    val onGoalListRange: (GoalListRange) -> Unit,
)

@Composable
internal fun ProgressEcosystemContent(
    state: ProgressUiState,
    variant: EcosystemVariant,
    phase: androidx.compose.runtime.State<Float>,
    showFieldNotes: Boolean,
    onShowFieldNotes: (Boolean) -> Unit,
    rangeLabel: String,
    onRangeClick: () -> Unit,
    onSelectTab: (ProgressTab) -> Unit,
    analytics: ProgressAnalyticsActions,
    onOpenGarden: () -> Unit,
    onShareReport: (String, String) -> Unit,
    onOpenProfile: (() -> Unit)?,
    onInfo: (String, String) -> Unit,
    onStartFocus: () -> Unit,
    milestoneBannerDays: Int,
) {
    val semantic = nudgeySemanticColors()
    val wide = LocalWideContent.current
    val fontScale = LocalDensity.current.fontScale
    val heroHeight = (if (wide) 330f else 388f).dp +
        ((fontScale.coerceIn(1f, 2f) - 1f) * 46f).dp
    val overview = state.overview

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = NudgeySpacing.Large,
                    end = NudgeySpacing.Large,
                    top = NudgeySpacing.Large,
                    bottom = NudgeySpacing.Medium,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.progress_ecosystem_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = semantic.text,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            ProgressDateChip(
                label = rangeLabel,
                onClick = onRangeClick,
                modifier = Modifier.testTag("progress_date_chip"),
            )
        }

        LivingEcosystemHero(
            variant = variant,
            stage = overview.treeStage,
            sessions = overview.treeSessions,
            target = overview.treeTargetSessions,
            phase = phase,
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)
                .padding(horizontal = NudgeySpacing.Large)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(NudgeyRadius.XXLarge)),
        )

        Spacer(Modifier.height(NudgeySpacing.Large))

        NextTransformationCard(
            variant = variant,
            stage = overview.treeStage,
            sessions = overview.treeSessions,
            target = overview.treeTargetSessions,
            onOpenGarden = onOpenGarden,
            modifier = Modifier.padding(horizontal = NudgeySpacing.Large),
        )

        Spacer(Modifier.height(NudgeySpacing.Large))

        WeeklyReflectionCard(
            reflection = overview.weeklyReflection,
            variant = variant,
            onStartFocus = onStartFocus,
            modifier = Modifier.padding(horizontal = NudgeySpacing.Large),
        )

        if (milestoneBannerDays > 0) {
            Spacer(Modifier.height(NudgeySpacing.Medium))
            MilestoneBanner(days = milestoneBannerDays, modifier = Modifier.padding(NudgeySpacing.Large))
        }

        Spacer(Modifier.height(NudgeySpacing.Large))

        FieldNotesSection(
            state = state,
            showFieldNotes = showFieldNotes,
            onShowFieldNotes = onShowFieldNotes,
            onSelectTab = onSelectTab,
            analytics = analytics,
            onShareReport = onShareReport,
            onOpenProfile = onOpenProfile,
            onInfo = onInfo,
            onStartFocus = onStartFocus,
            wide = wide,
            modifier = Modifier.padding(horizontal = NudgeySpacing.Large),
        )

        Spacer(Modifier.height(NudgeySpacing.XXLarge))
    }
}

@Composable
private fun MilestoneBanner(days: Int, modifier: Modifier = Modifier) {
    val semantic = nudgeySemanticColors()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(NudgeyRadius.Medium))
            .background(semantic.lime.copy(alpha = 0.12f))
            .border(
                width = 1.dp,
                color = semantic.lime.copy(alpha = 0.38f),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(NudgeyRadius.Medium),
            )
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(NudgeySpacing.Large),
    ) {
        NudgeyCelebrationBloom(
            event = NudgeyCelebrationEvent(
                id = "streak-milestone-$days",
                kind = NudgeyCelebrationKind.STREAK_MILESTONE,
            ),
            modifier = Modifier.matchParentSize(),
        )
        Text(
            text = stringResource(Res.string.streak_milestone_banner, days),
            style = MaterialTheme.typography.bodyMedium,
            color = semantic.text,
        )
    }
}

@Composable
private fun NextTransformationCard(
    variant: EcosystemVariant,
    stage: ProgressTreeStage,
    sessions: Int,
    target: Int,
    onOpenGarden: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = nudgeySemanticColors()
    val next = nextEcosystemStage(stage)
    val copy = gardenCopyFor(
        if (variant == EcosystemVariant.GROVE) GardenVariant.GROVE else GardenVariant.REEF,
    )
    val previewStage = next ?: stage
    val description = stringResource(ecosystemStageDescriptionRes(variant, previewStage))
    ProgressGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("progress_tide_garden")
            .clickable(onClick = onOpenGarden),
    ) {
        Row(
            modifier = Modifier.padding(NudgeySpacing.Large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EcosystemStagePortrait(
                variant = variant,
                stage = previewStage,
                size = 76.dp,
            )
            Spacer(Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.progress_ecosystem_next_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = semantic.text,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (next == null) {
                        stringResource(copy.completeRes)
                    } else {
                        val untilNext = sessionsUntilNextStage(sessions, target).coerceAtLeast(1)
                        pluralStringResource(
                            Res.plurals.progress_ecosystem_next_remaining,
                            untilNext,
                            untilNext,
                            progressTreeStageLabel(next),
                        )
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = semantic.lime,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (next == null) stringResource(Res.string.progress_ecosystem_next_body) else description,
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.textMuted,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = semantic.lime,
            )
        }
    }
}

@Composable
private fun WeeklyReflectionCard(
    reflection: WeeklyReflection?,
    variant: EcosystemVariant,
    onStartFocus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = nudgeySemanticColors()
    val fontScale = LocalDensity.current.fontScale
    ProgressGlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            Text(
                text = stringResource(
                    if (variant == EcosystemVariant.GROVE) {
                        Res.string.progress_ecosystem_week_title_grove
                    } else {
                        Res.string.progress_ecosystem_week_title_reef
                    },
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = semantic.text,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(NudgeySpacing.Medium))
            if (reflection == null) {
                Text(
                    text = stringResource(Res.string.progress_ecosystem_week_empty_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = semantic.text,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.progress_ecosystem_week_empty_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.textMuted,
                )
                TextButton(onClick = onStartFocus) {
                    Text(stringResource(Res.string.home_start_focus))
                }
            } else {
                if (fontScale > 1.3f) {
                    // Three columns clip "Active days" and wrap "8h 45m" at
                    // 200% text; stack the real week instead.
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium),
                    ) {
                        ReflectionMetric(
                            value = reflection.sessions.toString(),
                            label = stringResource(Res.string.progress_ecosystem_week_sessions),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ReflectionMetric(
                            value = reflection.activeDays.toString(),
                            label = stringResource(Res.string.progress_ecosystem_week_active_days),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ReflectionMetric(
                            value = progressDuration(reflection.focusMinutes),
                            label = stringResource(Res.string.progress_ecosystem_week_focus),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium),
                    ) {
                        ReflectionMetric(
                            value = reflection.sessions.toString(),
                            label = stringResource(Res.string.progress_ecosystem_week_sessions),
                            modifier = Modifier.weight(1f),
                        )
                        ReflectionMetric(
                            value = reflection.activeDays.toString(),
                            label = stringResource(Res.string.progress_ecosystem_week_active_days),
                            modifier = Modifier.weight(1f),
                        )
                        ReflectionMetric(
                            value = progressDuration(reflection.focusMinutes),
                            label = stringResource(Res.string.progress_ecosystem_week_focus),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(NudgeySpacing.Medium))
                Text(
                    text = weeklyReflectionSentence(reflection),
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.textMuted,
                )
            }
        }
    }
}

@Composable
private fun weeklyReflectionSentence(reflection: WeeklyReflection): String {
    val difference = reflection.sessions - reflection.previousSessions
    return when {
        reflection.previousSessions == 0 -> pluralStringResource(
            Res.plurals.progress_ecosystem_week_first,
            reflection.sessions,
            reflection.sessions,
        )
        difference > 0 -> pluralStringResource(
            Res.plurals.progress_ecosystem_week_more,
            difference,
            difference,
        )
        difference < 0 -> stringResource(Res.string.progress_ecosystem_week_fewer)
        else -> pluralStringResource(
            Res.plurals.progress_ecosystem_week_days_sentence,
            reflection.activeDays,
            reflection.activeDays,
        )
    }
}

@Composable
private fun ReflectionMetric(value: String, label: String, modifier: Modifier = Modifier) {
    val semantic = nudgeySemanticColors()
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = semantic.text,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = semantic.textMuted,
            maxLines = 1,
        )
    }
}

@Composable
internal fun EcosystemStageCelebration(
    variant: EcosystemVariant,
    stageOrdinal: Int,
    onDismiss: () -> Unit,
) {
    val stage = ProgressTreeStage.entries.getOrNull(stageOrdinal) ?: return
    val semantic = nudgeySemanticColors()
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // The 132 dp portrait plus 200% text exceeds landscape height; let
            // the card scroll instead of clipping its only action.
            val maxDialogHeight = maxHeight * 0.88f
            ProgressGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxDialogHeight)
                    .testTag("progress_ecosystem_celebration"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(NudgeySpacing.XLarge),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    EcosystemStagePortrait(
                        variant = variant,
                        stage = stage,
                        size = 132.dp,
                    )
                    Spacer(Modifier.height(NudgeySpacing.Large))
                    Text(
                        text = stringResource(Res.string.progress_ecosystem_new_stage_title),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = semantic.text,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(
                            Res.string.progress_ecosystem_new_stage_body,
                            progressTreeStageLabel(stage),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.textMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(NudgeySpacing.Large))
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.progress_ecosystem_continue))
                    }
                }
        }
    }
}
}

/**
 * Arrival moment for a completed session that landed without a stage-up.
 * Same dialog shell and portrait as [EcosystemStageCelebration], but its own
 * copy: it never claims a transformation, because the stage did not change.
 */
@Composable
internal fun EcosystemArrivalCelebration(
    variant: EcosystemVariant,
    stageOrdinal: Int,
    onDismiss: () -> Unit,
) {
    val stage = ProgressTreeStage.entries.getOrNull(stageOrdinal) ?: return
    val semantic = nudgeySemanticColors()
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // The 132 dp portrait plus 200% text exceeds landscape height; let
            // the card scroll instead of clipping its only action.
            val maxDialogHeight = maxHeight * 0.88f
            ProgressGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxDialogHeight)
                    .testTag("progress_ecosystem_arrival"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(NudgeySpacing.XLarge),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    EcosystemStagePortrait(
                        variant = variant,
                        stage = stage,
                        size = 132.dp,
                    )
                    Spacer(Modifier.height(NudgeySpacing.Large))
                    Text(
                        text = stringResource(Res.string.progress_arrival_title),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = semantic.text,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(Res.string.progress_arrival_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.textMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(NudgeySpacing.Large))
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.progress_ecosystem_continue))
                    }
                }
        }
    }
}
}

@Composable
private fun FieldNotesSection(
    state: ProgressUiState,
    showFieldNotes: Boolean,
    onShowFieldNotes: (Boolean) -> Unit,
    onSelectTab: (ProgressTab) -> Unit,
    analytics: ProgressAnalyticsActions,
    onShareReport: (String, String) -> Unit,
    onOpenProfile: (() -> Unit)?,
    onInfo: (String, String) -> Unit,
    onStartFocus: () -> Unit,
    wide: Boolean,
    modifier: Modifier = Modifier,
) {
    val semantic = nudgeySemanticColors()
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.progress_ecosystem_field_notes),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = semantic.text,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(Res.string.progress_ecosystem_field_notes_body),
            style = MaterialTheme.typography.bodySmall,
            color = semantic.textMuted,
        )
        Spacer(Modifier.height(NudgeySpacing.Medium))
        ProgressTabs(
            selected = state.selectedTab,
            onSelect = { tab ->
                onSelectTab(tab)
                onShowFieldNotes(true)
            },
        )
        Spacer(Modifier.height(NudgeySpacing.Medium))
        if (!showFieldNotes) {
            Text(
                text = stringResource(Res.string.progress_ecosystem_field_notes_hint),
                style = MaterialTheme.typography.bodySmall,
                color = semantic.textMuted,
                modifier = Modifier.testTag("progress_field_notes_hint"),
            )
        } else {
            when (state.selectedTab) {
                ProgressTab.OVERVIEW -> ProgressOverviewTab(
                    state = state,
                    onChartMode = analytics.onOverviewChartMode,
                    onSelectTab = onSelectTab,
                    onOpenProfile = onOpenProfile,
                    onOpenGarden = {},
                    onShareReport = onShareReport,
                    onInfo = onInfo,
                    onStartFocus = onStartFocus,
                    wide = wide,
                    fieldNotes = true,
                )
                ProgressTab.FOCUS_TIME -> ProgressFocusTab(
                    state = state,
                    onChartMode = analytics.onFocusChartMode,
                    onInfo = onInfo,
                    wide = wide,
                )
                ProgressTab.STREAK -> ProgressStreakTab(
                    state = state,
                    onPreviousMonth = analytics.onPreviousMonth,
                    onNextMonth = analytics.onNextMonth,
                    onInfo = onInfo,
                    onMilestones = analytics.onMilestones,
                    onStartFocus = onStartFocus,
                    onCurrentMonth = analytics.onCurrentMonth,
                    onMonthClick = analytics.onMonthClick,
                    wide = wide,
                )
                ProgressTab.GOALS -> ProgressGoalsTab(
                    state = state,
                    onGoalListRange = analytics.onGoalListRange,
                    onManageGoals = analytics.onManageGoals,
                    onGoalClick = analytics.onGoalClick,
                    wide = wide,
                )
            }
        }
    }
}
