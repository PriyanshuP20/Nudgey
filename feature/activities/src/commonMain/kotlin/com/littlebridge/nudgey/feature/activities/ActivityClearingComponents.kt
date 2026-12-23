@file:OptIn(ExperimentalLayoutApi::class)

package com.littlebridge.nudgey.feature.activities

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyWorldState
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.activities.resources.Res as ActivitiesRes
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_bright
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_dim
import com.littlebridge.nudgey.feature.activities.resources.activity_sapling_glow
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.activity_completed_streak
import com.littlebridge.nudgey.localization.activity_today
import com.littlebridge.nudgey.localization.activity_trail_complete
import com.littlebridge.nudgey.localization.activity_tried
import org.jetbrains.compose.resources.stringResource

// The Clearing's progress, choice and trail surfaces. Every value shown here is
// derived from real catalogue or completed-session data by the caller; these
// composables hold no business logic and own no persistent state.

/**
 * Explorer crest: tried/total ring plus streak and today chips.
 *
 * The whole strip is one merged accessibility node. Individual chips stay
 * tagged for tests but have no separate semantics, so TalkBack reads a single
 * label-first summary instead of repeating the numbers.
 */
@Composable
internal fun ActivityExplorerCrest(
    tried: Int,
    total: Int,
    completedToday: Int,
    streakDays: Int,
    modifier: Modifier = Modifier,
) {
    val triedLabel = stringResource(Res.string.activity_tried)
    val streakLabel = stringResource(Res.string.activity_completed_streak)
    val todayLabel = stringResource(Res.string.activity_today)
    val safeTotal = total.coerceAtLeast(0)
    val safeTried = tried.coerceIn(0, safeTotal)
    val fraction = if (safeTotal > 0) safeTried.toFloat() / safeTotal else 0f
    val summary = "$triedLabel: $safeTried / $safeTotal, $streakLabel: $streakDays, $todayLabel: $completedToday"
    val stacked = LocalDensity.current.fontScale >= 1.5f

    if (stacked) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .testTag("activity_explorer_crest")
                .semantics(mergeDescendants = true) {
                    contentDescription = summary
                    progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                },
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {
            ExplorerProgressRing(
                fraction = fraction,
                tried = safeTried,
                total = safeTotal,
            )
            ExplorerStats(
                tried = safeTried,
                total = safeTotal,
                streakDays = streakDays,
                completedToday = completedToday,
                triedLabel = triedLabel,
                streakLabel = streakLabel,
                todayLabel = todayLabel,
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .testTag("activity_explorer_crest")
                .semantics(mergeDescendants = true) {
                    contentDescription = summary
                    progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                },
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExplorerProgressRing(
                fraction = fraction,
                tried = safeTried,
                total = safeTotal,
            )
            Box(modifier = Modifier.weight(1f)) {
                ExplorerStats(
                    tried = safeTried,
                    total = safeTotal,
                    streakDays = streakDays,
                    completedToday = completedToday,
                    triedLabel = triedLabel,
                    streakLabel = streakLabel,
                    todayLabel = todayLabel,
                )
            }
        }
    }
}

@Composable
private fun ExplorerStats(
    tried: Int,
    total: Int,
    streakDays: Int,
    completedToday: Int,
    triedLabel: String,
    streakLabel: String,
    todayLabel: String,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
    ) {
        CrestStat(
            value = "$tried / $total",
            label = triedLabel,
            tag = "activity_tried_stat",
        )
        CrestStat(
            value = streakDays.toString(),
            label = streakLabel,
            tag = "activity_streak_stat",
        )
        CrestStat(
            value = completedToday.toString(),
            label = todayLabel,
            tag = "activity_today_stat",
        )
    }
}

@Composable
private fun ExplorerProgressRing(
    fraction: Float,
    tried: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = nudgeyTween(NudgeyMotion.Slow),
        label = "explorerRing",
    )
    Box(
        modifier = modifier.size(64.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = palette.glassBorderTop.copy(alpha = 0.55f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (animatedFraction > 0f) {
                drawArc(
                    color = palette.accent,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFraction,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = "$tried/$total",
            // The crest merges one label-first summary; the ring's pixels are
            // decorative in the accessibility tree.
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 13.sp,
            ),
            color = palette.textHigh,
            maxLines = 1,
        )
    }
}

@Composable
private fun CrestStat(
    value: String,
    label: String,
    tag: String,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.32f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.30f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            // The crest speaks the summary; keep the tag for tests without
            // making each number a separate TalkBack stop.
            .clearAndSetSemantics { testTag = tag },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
            ),
            color = palette.textHigh,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 13.sp,
            ),
            color = palette.textMid,
            maxLines = 1,
        )
    }
}

private val ActivityEnergy.icon: ImageVector
    get() = when (this) {
        ActivityEnergy.LOW -> Icons.Outlined.Spa
        ActivityEnergy.MEDIUM -> Icons.Outlined.WbSunny
        ActivityEnergy.HIGH -> Icons.Outlined.Bolt
    }

/**
 * Wave 2 Foraging — trail sapling state, derived only from tried/total:
 * dormant seed (dim) → sprouting (bright) → trail crest (glow). Pure so the
 * mapping is host-testable without a composition.
 */
internal fun activityTrailSaplingSlot(tried: Int, total: Int): ThemeAssetSlot {
    val safeTotal = total.coerceAtLeast(0)
    val safeTried = tried.coerceIn(0, safeTotal)
    return when {
        safeTotal == 0 || safeTried == 0 -> ThemeAssetSlot.ACTIVITY_SAPLING_DIM
        safeTried >= safeTotal -> ThemeAssetSlot.ACTIVITY_SAPLING_GLOW
        else -> ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT
    }
}

/**
 * Wave 2 Foraging — "today's conditions over the clearing": ambient alpha
 * scales with world presence, but only in living worlds (Forest/Ocean).
 * Fire and plain themes keep their current rendering (alpha 0 = no layer).
 */
internal fun activityConditionsAlpha(presence: Float, livingWorld: Boolean): Float =
    if (!livingWorld) 0f else 0.25f + 0.55f * presence.coerceIn(0f, 1f)

/**
 * Energy stops generated only from the energies actually present in the
 * catalogue. No dead High stop, no invented data. In living worlds the dial
 * sits over a presence-scaled ambient field ("conditions over the
 * clearing"); selection semantics and tags are unchanged.
 */
@Composable
internal fun ActivityMoodDial(
    selected: ActivityEnergy?,
    available: List<ActivityEnergy>,
    onSelect: (ActivityEnergy) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (available.isEmpty()) return
    val themeId = nudgeyTheme().id
    val conditionsAlpha = activityConditionsAlpha(
        presence = LocalNudgeyWorldState.current.presence,
        livingWorld = themeId.isForest || themeId.isOcean,
    )
    Box(modifier = modifier.fillMaxWidth()) {
        if (conditionsAlpha > 0f) {
            NudgeyAmbientField(
                modifier = Modifier.matchParentSize(),
                alphaScale = conditionsAlpha,
            )
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {
            available.forEach { energy ->
                val label = stringResource(energy.label)
                val isSelected = selected == energy
                EnergyStop(
                    icon = energy.icon,
                    label = label,
                    selected = isSelected,
                    tag = "activity_energy_${energy.name.lowercase()}",
                    onClick = { onSelect(energy) },
                )
            }
        }
    }
}

@Composable
private fun EnergyStop(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    val container by animateColorAsState(
        targetValue = if (selected) {
            palette.accent.copy(alpha = 0.18f)
        } else {
            palette.glassTintTop.copy(alpha = 0.50f)
        },
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "energyContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) palette.accentInk else palette.textMid,
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "energyContent",
    )
    Column(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .clip(shape)
            .background(container)
            .border(
                width = if (selected) 2.dp else 1.dp,
                // textMid keeps the unselected outline >= 3:1 in light themes.
                color = if (selected) palette.accent else palette.textMid,
                shape = shape,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 14.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                lineHeight = 13.sp,
            ),
            color = content,
            maxLines = 1,
        )
    }
}

private val TimeTokenSpecs = listOf(
    ActivityDurationFilter.FIVE to "activity_time_5",
    ActivityDurationFilter.TEN to "activity_time_10",
    ActivityDurationFilter.FIFTEEN_PLUS to "activity_time_15",
    ActivityDurationFilter.THIRTY_PLUS to "activity_time_30",
)

/**
 * The four time stops. Tapping the selected stop is passed through unchanged:
 * the caller owns the tap-again-to-clear toggle.
 */
@Composable
internal fun ActivityTimeTokens(
    selected: ActivityDurationFilter,
    onSelect: (ActivityDurationFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
    ) {
        TimeTokenSpecs.forEach { (filter, tag) ->
            TimeToken(
                label = stringResource(filter.label),
                selected = selected == filter,
                tag = tag,
                onClick = { onSelect(filter) },
            )
        }
    }
}

@Composable
private fun TimeToken(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val shape = NudgeyRadius.PillShape
    val container by animateColorAsState(
        targetValue = if (selected) {
            palette.accent.copy(alpha = 0.18f)
        } else {
            palette.glassTintTop.copy(alpha = 0.50f)
        },
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "timeContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) palette.accentInk else palette.textMid,
        animationSpec = nudgeyTween(NudgeyMotion.Fast),
        label = "timeContent",
    )
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .clip(shape)
            .background(container)
            .border(
                width = if (selected) 2.dp else 1.dp,
                // textMid keeps the unselected outline >= 3:1 in light themes.
                color = if (selected) palette.accent else palette.textMid,
                shape = shape,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = content,
            maxLines = 1,
        )
    }
}

/**
 * One category trail. The tagged node owns the selectable state so the
 * contract test can read `Selected` from either semantics tree, and the merged
 * description always names the category, its tried/total and completion.
 */
@Composable
internal fun ActivityTrailCard(
    category: ActivityCategory,
    tried: Int,
    total: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeId = nudgeyTheme().id
    val palette = nudgeyTheme().palette
    val livingWorld = themeId.isForest || themeId.isOcean
    val categoryLabel = stringResource(category.label)
    val triedLabel = stringResource(Res.string.activity_tried)
    val completeLabel = stringResource(Res.string.activity_trail_complete)
    val safeTotal = total.coerceAtLeast(0)
    val safeTried = tried.coerceIn(0, safeTotal)
    val complete = safeTotal > 0 && safeTried >= safeTotal
    val fraction = if (safeTotal > 0) safeTried.toFloat() / safeTotal else 0f
    // Wave 2 Foraging: the trail's sapling growth state (decorative; the
    // merged description above carries the same information for TalkBack).
    val saplingSlot = activityTrailSaplingSlot(safeTried, safeTotal)
    val saplingFallback = when (saplingSlot) {
        ThemeAssetSlot.ACTIVITY_SAPLING_GLOW -> ActivitiesRes.drawable.activity_sapling_glow
        ThemeAssetSlot.ACTIVITY_SAPLING_BRIGHT -> ActivitiesRes.drawable.activity_sapling_bright
        else -> ActivitiesRes.drawable.activity_sapling_dim
    }
    val description = buildString {
        append(categoryLabel)
        append(", ")
        append(safeTried)
        append(" / ")
        append(safeTotal)
        append(' ')
        append(triedLabel)
        if (complete) {
            append(", ")
            append(completeLabel)
        }
    }
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = nudgeyTween(NudgeyMotion.Slow),
        label = "trailProgress",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .nudgeyStaticGlass(
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.82f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.88f),
                borderBrush = null,
                shadowRadius = if (selected) 14.dp else 10.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clip(shape)
            .background(if (selected) palette.accent.copy(alpha = 0.10f) else Color.Transparent)
            .border(
                width = if (selected) 2.dp else 1.dp,
                // textMid keeps the unselected outline >= 3:1 in light themes.
                color = if (selected) palette.accent else palette.textMid,
                shape = shape,
            )
            .selectable(selected = selected, role = Role.Button, onClick = onClick)
            .testTag("activity_trail_${category.name.lowercase()}")
            .semantics(mergeDescendants = true) {
                contentDescription = description
            }
            .padding(NudgeySpacing.Medium),
    ) {
        // Wave 2 Foraging: sapling growth state as a corner watermark behind
        // the content — living worlds only, so FIRE/plain cards are
        // unchanged, and title width is never squeezed (long locales safe).
        if (livingWorld) {
            Image(
                painter = themePainter(saplingSlot, saplingFallback),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(44.dp)
                    .alpha(0.5f)
                    .clip(RoundedCornerShape(NudgeyRadius.Medium)),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(NudgeyRadius.Medium))
                        .background(
                            if (selected) {
                                palette.accent.copy(alpha = 0.22f)
                            } else {
                                palette.glassTintTop.copy(alpha = 0.65f)
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = categoryLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.textHigh,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$safeTried / $safeTotal $triedLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = palette.textMid,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                // Non-colour selected cue. The tag/description above are the
                // accessibility surface, so this icon stays decorative.
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(NudgeyRadius.PillShape)
                    .background(palette.glassBorderTop.copy(alpha = 0.45f)),
            ) {
                if (animatedFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .height(6.dp)
                            .background(palette.accent),
                    )
                }
            }
            if (complete) {
                Row(
                    modifier = Modifier
                        .clip(NudgeyRadius.PillShape)
                        .background(palette.accent.copy(alpha = 0.16f))
                        .border(
                            width = 1.dp,
                            color = palette.accent.copy(alpha = 0.50f),
                            shape = NudgeyRadius.PillShape,
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = completeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.accentInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
