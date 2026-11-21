package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme

/**
 * Visible keyboard focus for custom clickable surfaces. Material buttons and
 * text fields already draw their own focus treatment; this is for rows, tabs,
 * icon actions and other hand-built controls.
 */
fun Modifier.nudgeyFocusRing(
    shape: Shape = CircleShape,
    color: Color? = null,
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val palette = nudgeyTheme().palette
    this
        .onFocusChanged { focused = it.isFocused }
        .then(
            if (focused) {
                Modifier.border(2.dp, color ?: palette.accentInk, shape)
            } else {
                Modifier
            },
        )
}

/** Wraps an arbitrary icon-only action with a hover/long-press tooltip. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NudgeyTooltip(
    text: String,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip {
                Text(text = text)
            }
        },
        state = rememberTooltipState(isPersistent = false),
    ) {
        content()
    }
}

/**
 * Shared icon-only action: a ripple, a visible keyboard focus ring and a
 * tooltip on hover/long-press. The content description is always present, so
 * the tooltip is an enhancement rather than the only label.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NudgeyIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
    tooltip: String = contentDescription,
) {
    val palette = nudgeyTheme().palette
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip {
                Text(text = tooltip)
            }
        },
        state = rememberTooltipState(isPersistent = false),
    ) {
        IconButton(
            onClick = onClick,
            modifier = modifier.nudgeyFocusRing(CircleShape),
            enabled = enabled,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (tint == Color.Unspecified) palette.textMid else tint,
            )
        }
    }
}
