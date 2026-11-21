package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import org.jetbrains.compose.resources.DrawableResource

/**
 * One layout and copy system for empty states.
 *
 * The illustration is a bundled theme-art slot resolved synchronously through
 * [themePainter], so it follows the active theme without a network or bitmap
 * decode on first open. A caller supplies the bundled fallback drawable for
 * themes that do not override the slot.
 *
 * At most one primary action is rendered, keeping the next step unambiguous.
 */
/**
 * Convenience overload that resolves a theme art slot with a bundled fallback.
 */
@Composable
fun NudgeyEmptyState(
    title: String,
    body: String,
    slot: ThemeAssetSlot,
    fallbackArt: DrawableResource,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    compact: Boolean = false,
    surface: Boolean = true,
) {
    NudgeyEmptyState(
        title = title,
        body = body,
        painter = themePainter(slot, fallbackArt),
        modifier = modifier,
        actionLabel = actionLabel,
        onAction = onAction,
        compact = compact,
        surface = surface,
    )
}

@Composable
fun NudgeyEmptyState(
    title: String,
    body: String,
    painter: Painter,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    compact: Boolean = false,
    surface: Boolean = true,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val padding = if (compact) NudgeySpacing.Large else NudgeySpacing.XXLarge
    val container = if (surface) {
        Modifier
            .nudgeyStaticGlass(
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.82f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.80f),
                borderBrush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.18f),
                        palette.accent.copy(alpha = 0.28f * 0.45f),
                    ),
                ),
                shadowRadius = 12.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .padding(padding)
    } else {
        Modifier.padding(padding)
    }
    val artSize = if (compact) 96.dp else NudgeyArtSize.Standard
    val artShape = RoundedCornerShape(NudgeyRadius.Large)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(container)
            .testTag("empty_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(artSize)
                .clip(artShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.accent.copy(alpha = 0.12f),
                            palette.glassTintBottom.copy(alpha = 0.30f),
                        ),
                    ),
                )
                .border(1.dp, palette.accent.copy(alpha = 0.24f), artShape)
                .testTag("empty_state_art"),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (compact) 8.dp else 12.dp),
            )
        }
        Spacer(
            modifier = Modifier.height(
                if (compact) NudgeySpacing.Medium else NudgeySpacing.Large,
            ),
        )
        Text(
            text = title,
            style = if (compact) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            },
            color = palette.textHigh,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
        Text(
            text = body,
            modifier = Modifier.widthIn(max = NudgeyReadingMaxWidth),
            style = if (compact) {
                MaterialTheme.typography.bodySmall
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = NudgeySpacing.XLarge)
                    .testTag("empty_state_action"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.onAccent,
                )
            }
        }
    }
}
