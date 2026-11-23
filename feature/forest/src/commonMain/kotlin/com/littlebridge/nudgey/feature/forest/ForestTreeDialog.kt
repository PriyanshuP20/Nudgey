package com.littlebridge.nudgey.feature.forest

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.forest.forestStageLabel
import com.littlebridge.nudgey.core.designsystem.forest.forestSpeciesLabel
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.forest_close
import com.littlebridge.nudgey.localization.forest_detail_focus_label
import com.littlebridge.nudgey.localization.forest_detail_minutes_value
import com.littlebridge.nudgey.localization.forest_detail_permanent
import com.littlebridge.nudgey.localization.forest_detail_sessions_label
import com.littlebridge.nudgey.localization.forest_still_growing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NudgeyTreeDialog(
    title: String,
    onDismiss: () -> Unit,
    species: ForestSpecies,
    stage: ForestStage,
    painter: Painter,
    sessions: Long,
    seconds: Long,
    active: Boolean,
) {
    val palette = nudgeyTheme().palette
    NudgeyGlassDialog(
        title = title,
        onDismiss = onDismiss,
        closeContentDescription = stringResource(Res.string.forest_close),
        closeIcon = Icons.Outlined.Close,
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(228.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                palette.accent.copy(alpha = 0.20f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0.92f)
                        val scale = forestArtScale(stage)
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Text(
            text = "${forestSpeciesLabel(species)} · ${forestStageLabel(stage)}",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textHigh,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
        ) {
            DetailStatPill(
                icon = Icons.Outlined.Eco,
                label = stringResource(Res.string.forest_detail_sessions_label),
                value = sessions.toString(),
            )
            DetailStatPill(
                icon = Icons.Outlined.Schedule,
                label = stringResource(Res.string.forest_detail_focus_label),
                value = stringResource(
                    Res.string.forest_detail_minutes_value,
                    (seconds / 60L).toInt(),
                ),
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Text(
            text = stringResource(
                if (active) Res.string.forest_still_growing else Res.string.forest_detail_permanent,
            ),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelMedium,
            color = if (active) palette.accentInk else palette.textMid,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RowScope.DetailStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.glassTintTop.copy(alpha = 0.52f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
            .padding(horizontal = NudgeySpacing.Small, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accentInk,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMid,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textHigh,
                maxLines = 1,
            )
        }
    }
}
