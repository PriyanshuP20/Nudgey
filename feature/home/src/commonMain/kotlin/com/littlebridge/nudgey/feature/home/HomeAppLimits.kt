package com.littlebridge.nudgey.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kashif_e.backdrop.Backdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.app_limits_limit_reached
import com.littlebridge.nudgey.localization.app_limits_rules_count
import com.littlebridge.nudgey.localization.app_limits_rules_count_one
import com.littlebridge.nudgey.localization.app_limits_time_left
import org.jetbrains.compose.resources.stringResource

/**
 * Slim Home summary for App limits. It is intentionally passive: it only
 * appears once a rule exists and opens the full rules screen on tap.
 */
@Composable
fun HomeAppLimitsCard(
    count: Int,
    remainingMinutes: Int,
    totalMinutes: Int,
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val usedFraction = if (totalMinutes <= 0) {
        0f
    } else {
        ((totalMinutes - remainingMinutes).toFloat() / totalMinutes).coerceIn(0f, 1f)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyGlassSurface(
                backdrop = backdrop,
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.32f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.34f),
                blurRadius = 10.dp,
                lensHeight = 14.dp,
                lensAmount = 18.dp,
                shadowRadius = 12.dp,
                shadowColor = Color.Black.copy(alpha = 0.24f),
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(NudgeySpacing.Large)
            .testTag("home_app_limits"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.HourglassEmpty,
                    contentDescription = null,
                    tint = palette.accentInk,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (count == 1) {
                        stringResource(Res.string.app_limits_rules_count_one)
                    } else {
                        stringResource(Res.string.app_limits_rules_count, count)
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textHigh,
                )
                Text(
                    text = if (remainingMinutes <= 0) {
                        stringResource(Res.string.app_limits_limit_reached)
                    } else {
                        stringResource(Res.string.app_limits_time_left, remainingMinutes)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (remainingMinutes <= 0) palette.danger else palette.textMid,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textMid,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(palette.glassBorderBottom),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(usedFraction)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (usedFraction >= 1f) palette.danger else palette.accent),
            )
        }
    }
}
