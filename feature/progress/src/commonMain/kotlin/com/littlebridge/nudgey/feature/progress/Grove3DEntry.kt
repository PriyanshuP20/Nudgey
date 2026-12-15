package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.progress_garden_enter_3d
import com.littlebridge.nudgey.localization.progress_garden_enter_3d_a11y
import org.jetbrains.compose.resources.stringResource

/**
 * Remembers a launcher that opens the fullscreen 3D garden for [world].
 *
 * [stageOrdinal] is always the tree ordinal 0..4
 * ([ProgressTreeStage.ordinal]), never a garden stage index; [withinStage]
 * is the within-stage fraction, [presence] the 0..1 world presence, and
 * [sessionsToNext] the sessions remaining until the next stage. The
 * platform actuals turn these into the garden Activity extras (Android)
 * or a no-op (iOS, where there is no 3D garden yet).
 */
@Composable
internal expect fun rememberGrove3DLauncher(
    stageOrdinal: Int,
    withinStage: Float,
    presence: Float,
    world: GardenVariant,
    sessionsToNext: Int,
): () -> Unit

/**
 * The `world` Intent-extra id for a [GardenVariant]. Kept in common code
 * so the platform actuals stay dumb; the garden Activity accepts exactly
 * these ids.
 */
internal fun grove3DWorldExtra(world: GardenVariant): String = when (world) {
    GardenVariant.GROVE -> "grove"
    GardenVariant.REEF -> "reef"
    GardenVariant.EMBER -> "ember"
}

/**
 * Primary, discoverable entry into the 3D garden: a small glass pill for
 * the hero's top-end corner. At least 48dp tall with button semantics;
 * the visible label stays short and the fuller accessibility string is
 * the button's on-click label.
 */
@Composable
internal fun Grove3DChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val label = stringResource(Res.string.progress_garden_enter_3d)
    val a11yLabel = stringResource(Res.string.progress_garden_enter_3d_a11y)
    Row(
        modifier = modifier
            .nudgeyStaticGlass(
                shape = CircleShape,
                tintTop = palette.glassTintTop.copy(alpha = 0.70f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.86f),
                borderBrush = Brush.verticalGradient(
                    listOf(palette.glassBorderTop, palette.glassBorderBottom),
                ),
                shadowRadius = 0.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clickable(role = Role.Button, onClickLabel = a11yLabel, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = NudgeySpacing.Medium, vertical = NudgeySpacing.Small)
            .testTag("progress_garden_3d_chip"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textHigh,
            maxLines = 1,
        )
    }
}
