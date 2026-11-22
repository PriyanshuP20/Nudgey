package com.littlebridge.nudgey.feature.forest

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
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
import com.littlebridge.nudgey.localization.forest_detail_permanent
import com.littlebridge.nudgey.localization.forest_detail_sessions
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
                .size(180.dp)
                .clipToBounds(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0.92f)
                        val scale = forestArtScale(stage)
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
        Text(
            text = "${forestSpeciesLabel(species)} · ${forestStageLabel(stage)}",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textHigh,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Text(
            text = stringResource(
                Res.string.forest_detail_sessions,
                sessions.toInt(),
                (seconds / 60L).toInt(),
            ),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMid,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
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
