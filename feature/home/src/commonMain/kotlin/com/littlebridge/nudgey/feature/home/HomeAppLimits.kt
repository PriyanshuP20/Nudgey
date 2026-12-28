package com.littlebridge.nudgey.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashif_e.backdrop.Backdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainterOrNull
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.app_gate_pause_body
import com.littlebridge.nudgey.localization.app_gate_pause_choice
import com.littlebridge.nudgey.localization.app_limits_limit_reached
import com.littlebridge.nudgey.localization.app_limits_rules_count
import com.littlebridge.nudgey.localization.app_limits_rules_count_one
import com.littlebridge.nudgey.localization.app_limits_time_left
import com.littlebridge.nudgey.localization.home_app_limits_manage
import com.littlebridge.nudgey.localization.home_app_limits_more
import com.littlebridge.nudgey.localization.home_app_limits_subtitle
import com.littlebridge.nudgey.localization.home_app_limits_title
import org.jetbrains.compose.resources.stringResource

private const val MAX_VISIBLE_APPS = 3

/**
 * Pure context check so the discovery card can be tested without Compose. Low
 * mood or a met daily goal are the two moments when an outcome-framed message
 * is useful; otherwise the card stays quiet and mechanical.
 */
internal fun shouldSurfaceAppLimitsOutcome(
    checkInMood: DailyMood?,
    sessionsToday: Int,
    dailyGoalSessions: Int,
): Boolean = checkInMood == DailyMood.LOW ||
    (dailyGoalSessions > 0 && sessionsToday >= dailyGoalSessions)

/**
 * Discovery card for App limits. It is always available when the feature is on,
 * but it only speaks to outcomes when the user's context makes that relevant.
 * Tap always opens the full rules screen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeAppLimitsCard(
    count: Int,
    remainingMinutes: Int,
    totalMinutes: Int,
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    apps: List<String> = emptyList(),
    showUsageStats: Boolean = true,
    checkInMood: DailyMood? = null,
    sessionsToday: Int = 0,
    dailyGoalSessions: Int = FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val usedFraction = if (totalMinutes <= 0) {
        0f
    } else {
        ((totalMinutes - remainingMinutes).toFloat() / totalMinutes).coerceIn(0f, 1f)
    }
    val limitReached = remainingMinutes <= 0
    val outcomeFocused = shouldSurfaceAppLimitsOutcome(
        checkInMood = checkInMood,
        sessionsToday = sessionsToday,
        dailyGoalSessions = dailyGoalSessions,
    )
    // Outcome moments get the stronger glass and hero art; otherwise the card
    // stays a quiet capability hint and does not compete with focus content.
    val tintAlpha = if (outcomeFocused) 0.48f else 0.26f
    val art = if (outcomeFocused && theme.isDark) {
        themePainterOrNull(ThemeAssetSlot.APP_LIMITS_HERO)
    } else {
        null
    }
    val subtitle = when {
        checkInMood == DailyMood.LOW -> stringResource(Res.string.app_gate_pause_body)
        outcomeFocused -> stringResource(Res.string.app_gate_pause_choice)
        else -> stringResource(Res.string.home_app_limits_subtitle)
    }
    val visibleApps = apps.filter { it.isNotBlank() }.distinct().take(MAX_VISIBLE_APPS)
    val hiddenApps = (apps.filter { it.isNotBlank() }.distinct().size - visibleApps.size)
        .coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = tintAlpha),
                tintBottom = palette.glassTintBottom.copy(alpha = tintAlpha),
                blurRadius = 10.dp,
                lensHeight = 14.dp,
                lensAmount = 18.dp,
                shadowRadius = 18.dp,
                shadowColor = palette.accent.copy(alpha = 0.16f),
                sheenAlpha = palette.glassSheen.alpha,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
            )
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_app_limits"),
    ) {
        BoxWithConstraints {
            val compact = maxWidth < 420.dp
            Column(
                modifier = Modifier.padding(
                    horizontal = NudgeySpacing.Large,
                    vertical = NudgeySpacing.Medium,
                ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LimitIconTile(compact = compact)
                    Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.home_app_limits_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (compact) 17.sp else 18.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = if (compact) 21.sp else 22.sp,
                            ),
                            color = palette.accentInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium.copy(lineHeight = 15.sp),
                            color = palette.textMid,
                            maxLines = if (compact) 3 else 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (art != null) {
                        Image(
                            painter = art,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .offset(x = if (compact) 4.dp else 12.dp)
                                .padding(start = NudgeySpacing.Small)
                                .size(
                                    width = if (compact) 78.dp else 126.dp,
                                    height = if (compact) 68.dp else 96.dp,
                                )
                                .alpha(0.92f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))

                if (showUsageStats) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Stat(
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Layers,
                                        contentDescription = null,
                                        tint = palette.accentInk,
                                        modifier = Modifier.size(15.dp),
                                    )
                                },
                                text = if (count == 1) {
                                    stringResource(Res.string.app_limits_rules_count_one)
                                } else {
                                    stringResource(Res.string.app_limits_rules_count, count)
                                },
                                color = palette.textHigh,
                                weight = FontWeight.SemiBold,
                            )
                            StatDivider()
                            Stat(
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = if (limitReached) palette.danger else palette.textMid,
                                        modifier = Modifier.size(15.dp),
                                    )
                                },
                                text = if (limitReached) {
                                    stringResource(Res.string.app_limits_limit_reached)
                                } else {
                                    stringResource(Res.string.app_limits_time_left, remainingMinutes)
                                },
                                color = if (limitReached) palette.danger else palette.textMid,
                                weight = FontWeight.Medium,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                        if (!compact) {
                            Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                            ManagePill()
                        }
                    }
                }

                // An empty progress rail before any app limit exists reads as a
                // broken/loading state. Only draw usage progress once rules exist.
                if (showUsageStats && count > 0) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small + 2.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(palette.textHigh.copy(alpha = 0.14f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(usedFraction)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (limitReached) {
                                        Brush.horizontalGradient(listOf(palette.danger, palette.danger))
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(palette.accent, palette.accentSecondary),
                                        )
                                    },
                                ),
                        )
                    }
                }

                if (visibleApps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small + 2.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                        verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                    ) {
                        visibleApps.forEach { label ->
                            AppChip(label = label)
                        }
                        if (hiddenApps > 0) {
                            AppChip(label = stringResource(Res.string.home_app_limits_more, hiddenApps))
                        }
                    }
                }
                if (compact) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        ManagePill()
                    }
                }
            }
        }
    }
}

@Composable
private fun LimitIconTile(compact: Boolean) {
    val palette = nudgeyTheme().palette
    val tileSize = if (compact) 48.dp else 54.dp
    val corner = if (compact) 15.dp else 18.dp
    Box(
        modifier = Modifier
            .size(tileSize)
            .clip(RoundedCornerShape(corner))
            .background(palette.accent.copy(alpha = 0.14f))
            .border(1.dp, palette.accent.copy(alpha = 0.46f), RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.HourglassEmpty,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(if (compact) 23.dp else 26.dp),
        )
        Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = palette.accentInk.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 3.dp, end = 4.dp)
                .size(if (compact) 9.dp else 11.dp),
        )
    }
}

@Composable
private fun Stat(
    icon: @Composable () -> Unit,
    text: String,
    color: Color,
    weight: FontWeight,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        icon()
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = weight,
                letterSpacing = 0.sp,
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatDivider() {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .padding(horizontal = NudgeySpacing.Small)
            .width(1.dp)
            .height(14.dp)
            .background(palette.glassBorderTop.copy(alpha = 0.45f)),
    )
}

@Composable
private fun ManagePill() {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .clip(NudgeyRadius.PillShape)
            .background(
                Brush.horizontalGradient(
                    listOf(palette.accent, palette.accentSecondary),
                ),
            )
            .padding(horizontal = NudgeySpacing.Medium, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(Res.string.home_app_limits_manage),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.onAccent,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.onAccent,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun AppChip(label: String) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .clip(NudgeyRadius.PillShape)
            .background(palette.accent.copy(alpha = 0.07f))
            .border(1.dp, palette.accent.copy(alpha = 0.28f), NudgeyRadius.PillShape)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(palette.accent),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
            color = palette.textHigh,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
