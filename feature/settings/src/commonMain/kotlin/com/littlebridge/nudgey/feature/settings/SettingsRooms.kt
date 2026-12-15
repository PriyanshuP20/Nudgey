package com.littlebridge.nudgey.feature.settings

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyThemeBundles
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource

/** Minimum width at which the tune chips sit in one row instead of a 2x2 grid. */
private val TuneTrackWideBreakpoint = 600.dp

/** The five themes shown as representative swatches on the Style room. */
private val RepresentativeThemes = listOf(
    ThemeChoice.FOREST,
    ThemeChoice.FIRE,
    ThemeChoice.OCEAN,
    ThemeChoice.LIGHT,
    ThemeChoice.DARK_PLAIN,
)

/**
 * One room of the keeper's workshop: a tinted header band with an icon
 * medallion, a heading, an optional status strip, then a divider and the room's
 * rows inside a single glass card.
 *
 * The one-shot entrance (fade + 12dp rise, [index] * 40ms stagger) is skipped
 * under reduced motion and on low-RAM devices. The animated values are read
 * only inside [graphicsLayer], so entrance ticks never recompose the rows.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsRoom(
    title: String,
    icon: ImageVector,
    tint: Color,
    container: Color,
    tag: String,
    index: Int,
    modifier: Modifier = Modifier,
    status: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val skipEntrance = reduceMotion || LocalNudgeyLowRam.current
    val risePx = with(LocalDensity.current) { 12.dp.toPx() }
    val entrance = remember { Animatable(if (skipEntrance) 1f else 0f) }

    LaunchedEffect(entrance, skipEntrance) {
        if (skipEntrance) {
            entrance.snapTo(1f)
        } else {
            entrance.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = NudgeyMotion.Emphasized,
                    delayMillis = index.coerceAtLeast(0) * 40,
                    easing = NudgeyMotion.EnterEasing,
                ),
            )
        }
    }

    GlassSection(
        modifier = modifier
            .testTag(tag)
            .graphicsLayer {
                alpha = entrance.value
                translationY = (1f - entrance.value) * risePx
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            container.copy(alpha = 0.22f),
                            container.copy(alpha = 0.03f),
                        ),
                    ),
                )
                .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SettingsIconTile(
                    icon = icon,
                    tint = tint,
                    container = container,
                )
                Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                Text(
                    text = title,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                    ),
                    color = palette.textHigh,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (status != null) {
                // FlowRow rather than Row: on narrow phones and at large font the
                // three lamp labels wrap onto extra lines instead of clipping.
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = NudgeySpacing.Small),
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                    verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
                    content = status,
                )
            }
        }
        SettingsDivider(startPadding = NudgeySpacing.Large)
        content()
    }
}

/**
 * The optional "Tune your grove" capability track: a label and four chips in a
 * 2x2 grid (one row of four when width allows, one column at large font so
 * labels never break mid-word). Chips reflect real state and open the matching
 * dialog; nothing here is required or scored.
 */
@Composable
internal fun SettingsTuneTrack(
    tune: SettingsTuneState,
    onLimits: () -> Unit,
    onNotifications: () -> Unit,
    onDnd: () -> Unit,
    onGoal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fontScale = LocalDensity.current.fontScale
    val chips = buildList {
        if (tune.limitsAvailable) {
            add(
                TuneChipSpec(
                    tag = "settings_tune_limits",
                    icon = Icons.Outlined.HourglassEmpty,
                    label = stringResource(Res.string.app_limits_title),
                    tuned = tune.limits,
                    onClick = onLimits,
                ),
            )
        }
        add(
            TuneChipSpec(
                tag = "settings_tune_notifications",
                icon = Icons.Outlined.NotificationsActive,
                label = stringResource(Res.string.settings_notifications_title),
                tuned = tune.notifications,
                onClick = onNotifications,
            ),
        )
        add(
            TuneChipSpec(
                tag = "settings_tune_dnd",
                icon = Icons.Outlined.DarkMode,
                label = stringResource(Res.string.settings_dnd_title),
                tuned = tune.dnd,
                onClick = onDnd,
            ),
        )
        add(
            TuneChipSpec(
                tag = "settings_tune_goal",
                icon = Icons.Outlined.TrackChanges,
                label = stringResource(Res.string.settings_tune_goal),
                tuned = tune.goal,
                onClick = onGoal,
            ),
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_tune_track"),
    ) {
        SettingsSectionLabel(
            text = stringResource(nudgeyTheme().copy.settingsTuneTitle),
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = when {
                fontScale > 1.3f -> 1
                maxWidth >= TuneTrackWideBreakpoint -> 4
                else -> 2
            }
            Column(verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small)) {
                chips.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small)) {
                        row.forEach { chip ->
                            SettingsTuneChip(spec = chip, modifier = Modifier.weight(1f))
                        }
                        repeat(columns - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private data class TuneChipSpec(
    val tag: String,
    val icon: ImageVector,
    val label: String,
    val tuned: Boolean,
    val onClick: () -> Unit,
)

@Composable
private fun SettingsTuneChip(
    spec: TuneChipSpec,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    val onLabel = stringResource(Res.string.focus_state_on)
    val offLabel = stringResource(Res.string.focus_state_off)
    Row(
        modifier = modifier
            .testTag(spec.tag)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                if (spec.tuned) {
                    palette.accent.copy(alpha = 0.10f)
                } else {
                    palette.glassTintTop.copy(alpha = 0.05f)
                },
            )
            .border(
                width = 1.dp,
                color = if (spec.tuned) {
                    palette.accent.copy(alpha = 0.60f)
                } else {
                    // glassBorderTop @ 0.28 is ~1.1:1 and disappears on the chip
                    // fill; textMid keeps the untuned outline >= 3:1 without
                    // competing with the tuned accent border.
                    palette.textMid.copy(alpha = 0.72f)
                },
                shape = shape,
            )
            .nudgeyFocusRing(shape)
            .clickable(role = Role.Button, onClick = spec.onClick)
            .semantics { stateDescription = if (spec.tuned) onLabel else offLabel }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    if (spec.tuned) {
                        palette.accent.copy(alpha = 0.24f)
                    } else {
                        palette.glassTintTop.copy(alpha = 0.10f)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Tuned state lives in the medallion so the label keeps the full
            // width; the trailing seal is gone and text may wrap freely.
            Icon(
                imageVector = if (spec.tuned) Icons.Filled.Check else spec.icon,
                contentDescription = null,
                tint = if (spec.tuned) palette.accent else palette.textMid,
                modifier = Modifier.size(if (spec.tuned) 16.dp else 15.dp),
            )
        }
        Spacer(modifier = Modifier.width(NudgeySpacing.Small))
        Text(
            text = spec.label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 17.sp,
            ),
            color = palette.textHigh,
        )
    }
}

/**
 * Compact, display-only readout of how many capabilities are tuned, with four
 * ticks that fill from the left. The row is a single merged semantics node.
 */
@Composable
internal fun SettingsHarmonyChip(
    tuned: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val safeTotal = total.coerceAtLeast(0)
    val safeTuned = tuned.coerceIn(0, safeTotal)
    val countLabel = stringResource(Res.string.settings_tuned_count, safeTuned, safeTotal)
    val tuneLabel = stringResource(nudgeyTheme().copy.settingsTuneTitle)
    Row(
        modifier = modifier
            .testTag("settings_harmony")
            .clip(SettingsPillShape)
            .background(palette.accent.copy(alpha = 0.10f))
            .border(1.dp, palette.accent.copy(alpha = 0.30f), SettingsPillShape)
            .padding(horizontal = NudgeySpacing.Medium, vertical = 6.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$tuneLabel, $countLabel"
            },
        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = countLabel,
            // Merged chip description speaks the full sentence; drop the
            // duplicate text from the accessibility tree.
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textHigh,
            maxLines = 1,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(safeTotal) { tick ->
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (tick < safeTuned) {
                                palette.accent
                            } else {
                                palette.glassBorderTop.copy(alpha = 0.55f)
                            },
                        ),
                )
            }
        }
    }
}

/**
 * Three honest keeper stats — current streak, sessions today, best streak —
 * in equal-weight chips that let their labels wrap to two lines.
 */
@Composable
internal fun SettingsKeeperStats(
    streakDays: Int,
    sessionsToday: Int,
    bestStreakDays: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
    ) {
        SettingsKeeperStat(
            value = streakDays.toString(),
            label = stringResource(Res.string.home_current_streak),
            tag = "settings_keeper_streak",
            modifier = Modifier.weight(1f),
        )
        SettingsKeeperStat(
            value = sessionsToday.toString(),
            label = stringResource(Res.string.settings_keeper_today),
            tag = "settings_keeper_today",
            modifier = Modifier.weight(1f),
        )
        SettingsKeeperStat(
            value = bestStreakDays.toString(),
            label = stringResource(Res.string.profile_stat_best_streak),
            tag = "settings_keeper_best",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SettingsKeeperStat(
    value: String,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.Medium)
    Column(
        modifier = modifier
            .testTag(tag)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.glassTintTop.copy(alpha = 0.34f),
                        palette.glassTintBottom.copy(alpha = 0.24f),
                    ),
                ),
            )
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.30f), shape)
            .padding(horizontal = NudgeySpacing.Small, vertical = 10.dp)
            .semantics(mergeDescendants = true) {
                // Label-first so TalkBack says "Current streak: 0" rather than
                // reading the bare number before its meaning.
                contentDescription = "$label: $value"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
            ),
            color = palette.textHigh,
            maxLines = 1,
        )
        Text(
            text = label,
            modifier = Modifier
                .padding(top = 2.dp)
                // The chip's merged contentDescription already speaks the
                // label and value; clear the children so TalkBack does not
                // repeat "0, Current streak" after it.
                .clearAndSetSemantics {},
            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 14.sp),
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * A small label-plus-lamp status marker. On/off is encoded by both fill (dot
 * shape) and [stateDescription], never colour alone.
 */
@Composable
internal fun SettingsStatusLamp(
    label: String,
    on: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val onLabel = stringResource(Res.string.focus_state_on)
    val offLabel = stringResource(Res.string.focus_state_off)
    Row(
        modifier = modifier
            .clip(SettingsPillShape)
            .background(
                if (on) {
                    palette.accent.copy(alpha = 0.10f)
                } else {
                    palette.glassTintTop.copy(alpha = 0.06f)
                },
            )
            .border(
                width = 1.dp,
                color = if (on) {
                    palette.accent.copy(alpha = 0.40f)
                } else {
                    palette.glassBorderTop.copy(alpha = 0.24f)
                },
                shape = SettingsPillShape,
            )
            .padding(horizontal = NudgeySpacing.Small, vertical = 4.dp)
            .semantics(mergeDescendants = true) {
                stateDescription = if (on) onLabel else offLabel
            },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (on) palette.accent else Color.Transparent)
                .then(
                    if (on) {
                        Modifier
                    } else {
                        Modifier.border(1.dp, palette.textLow, CircleShape)
                    },
                ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium, lineHeight = 14.sp),
            color = if (on) palette.textHigh else palette.textMid,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * An inline preview of the current theme: five real palettes with the active
 * choice ringed. Dots are decorative; the row is one tap target that opens the
 * Appearance dialog (no new apply behaviour). [selectedLabel] is spoken as the
 * current selection so TalkBack does not announce five unlabelled dots.
 */
@Composable
internal fun SettingsThemeSwatches(
    selected: ThemeChoice,
    selectedLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val systemDark = isSystemInDarkTheme()
    val appearanceLabel = stringResource(Res.string.settings_appearance)
    val choices = if (selected in RepresentativeThemes) {
        RepresentativeThemes
    } else {
        RepresentativeThemes.dropLast(1) + selected
    }
    Row(
        modifier = modifier
            .testTag("settings_theme_swatches")
            .heightIn(min = 48.dp)
            .clip(SettingsPillShape)
            .nudgeyFocusRing(SettingsPillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = appearanceLabel
                stateDescription = selectedLabel
            }
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        choices.forEach { choice ->
            val swatch = NudgeyThemeBundles.of(choice.resolve(systemDark)).palette
            val isSelected = choice == selected
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            palette.textHigh
                        } else {
                            palette.glassBorderTop.copy(alpha = 0.50f)
                        },
                        shape = CircleShape,
                    )
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(swatch.accent, swatch.accentSecondary),
                        ),
                    ),
            )
        }
    }
}

/**
 * A quiet leaf preview for the Quiet room. It breathes with a single ambient
 * loop only while [animate] and motion are allowed; otherwise it is a static
 * still frame. The pulse is read inside the Canvas draw pass, so no
 * recomposition happens per frame.
 */
@Composable
internal fun SettingsBreathingLeaf(
    animate: Boolean,
    modifier: Modifier = Modifier,
    tagged: Boolean = true,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isFire = theme.id.isFire
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val active = animate && !reduceMotion && !lowRam
    val transition = rememberInfiniteTransition(label = "settingsBreathingLeaf")
    val pulse: State<Float>? = if (active) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.FocusGlow,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "settingsBreathingLeafPulse",
        )
    } else {
        null
    }
    Canvas(
        modifier = modifier
            .size(36.dp)
            .then(if (tagged) Modifier.testTag("settings_breathing_leaf") else Modifier),
    ) {
        val breathe = pulse?.value ?: 0.45f
        val accent = palette.accent
        val glowRadius = size.minDimension * (0.42f + 0.10f * breathe)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.10f + 0.16f * breathe),
                    Color.Transparent,
                ),
                center = center,
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = center,
        )
        val leafScale = 0.90f + 0.10f * breathe
        withTransform({ scale(leafScale, leafScale, pivot = center) }) {
            if (isFire) {
                // Ember's quiet room breathes a flame, not a leaf.
                val flame = Path().apply {
                    moveTo(center.x, size.height * 0.08f)
                    cubicTo(
                        size.width * 0.72f,
                        size.height * 0.28f,
                        size.width * 0.78f,
                        size.height * 0.58f,
                        center.x,
                        size.height * 0.90f,
                    )
                    cubicTo(
                        size.width * 0.22f,
                        size.height * 0.58f,
                        size.width * 0.28f,
                        size.height * 0.28f,
                        center.x,
                        size.height * 0.08f,
                    )
                    close()
                }
                drawPath(
                    path = flame,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.accentTertiary.copy(alpha = 0.96f),
                            palette.accent.copy(alpha = 0.55f),
                        ),
                        start = Offset(center.x, size.height * 0.08f),
                        end = Offset(center.x, size.height * 0.90f),
                    ),
                )
                drawLine(
                    color = palette.onAccent.copy(alpha = 0.34f),
                    start = Offset(center.x, size.height * 0.24f),
                    end = Offset(center.x, size.height * 0.78f),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                return@withTransform
            }
            val leaf = Path().apply {
                moveTo(center.x, size.height * 0.10f)
                cubicTo(
                    size.width * 0.92f,
                    size.height * 0.30f,
                    size.width * 0.86f,
                    size.height * 0.74f,
                    center.x,
                    size.height * 0.92f,
                )
                cubicTo(
                    size.width * 0.14f,
                    size.height * 0.74f,
                    size.width * 0.08f,
                    size.height * 0.30f,
                    center.x,
                    size.height * 0.10f,
                )
                close()
            }
            drawPath(
                path = leaf,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.92f),
                        accent.copy(alpha = 0.48f),
                    ),
                    start = Offset(center.x, size.height * 0.10f),
                    end = Offset(center.x, size.height * 0.92f),
                ),
            )
            drawLine(
                color = palette.onAccent.copy(alpha = 0.32f),
                start = Offset(center.x, size.height * 0.20f),
                end = Offset(center.x, size.height * 0.82f),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}
