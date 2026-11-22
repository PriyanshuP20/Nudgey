package com.littlebridge.nudgey.feature.forest

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.forest.forestSpeciesLabel
import com.littlebridge.nudgey.core.designsystem.forest.forestStageLabel
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.forest.ForestSummary
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.forest_my_forest
import com.littlebridge.nudgey.localization.forest_sessions_to_go
import com.littlebridge.nudgey.localization.forest_minutes_to_go
import com.littlebridge.nudgey.localization.home_forest_minutes
import com.littlebridge.nudgey.localization.home_forest_next
import com.littlebridge.nudgey.localization.home_forest_seed
import com.littlebridge.nudgey.localization.home_forest_sessions
import com.littlebridge.nudgey.localization.home_forest_title
import org.jetbrains.compose.resources.stringResource

/**
 * Shared Home/Progress summary card. It is intentionally static; the only
 * moving forest surface is the Growing Tree screen.
 */
@Composable
fun ForestSummaryCard(
    summary: ForestSummary,
    painter: Painter,
    onClick: () -> Unit,
    onMyForest: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "living_forest_card",
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val hasStarted = summary.totalSessions > 0L || summary.totalSeconds > 0L
    Column(
        modifier = modifier
            .fillMaxWidth()
            .nudgeyStaticGlass(
                shape = shape,
                tintTop = palette.glassTintTop.copy(alpha = 0.58f),
                tintBottom = palette.glassTintBottom.copy(alpha = 0.64f),
                borderBrush = Brush.verticalGradient(
                    listOf(palette.glassBorderTop, palette.glassBorderBottom),
                ),
                shadowRadius = 12.dp,
                sheenAlpha = palette.glassSheen.alpha,
            )
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(NudgeySpacing.Large)
            .testTag(testTag),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.home_forest_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textHigh,
                )
                Text(
                    text = "${forestSpeciesLabel(summary.species)} · ${forestStageLabel(summary.stage)}",
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                if (hasStarted) {
                    Text(
                        text = stringResource(
                            Res.string.home_forest_sessions,
                            summary.sessions.toInt(),
                            summary.targetSessions.toInt(),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textHigh,
                    )
                    Text(
                        text = stringResource(
                            Res.string.home_forest_minutes,
                            (summary.seconds / 60L).toInt(),
                            (summary.targetSeconds / 60L).toInt(),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textHigh,
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    ForestProgressBar(progress = summary.progress)
                    Spacer(modifier = Modifier.height(7.dp))
                    val next = summary.nextStage
                    if (next != null) {
                        Text(
                            text = stringResource(
                                Res.string.home_forest_next,
                                forestStageLabel(next),
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentInk,
                        )
                        if (summary.nextStageRemainingSessions > 0) {
                            Text(
                                text = stringResource(
                                    Res.string.forest_sessions_to_go,
                                    summary.nextStageRemainingSessions.toInt(),
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMid,
                            )
                        }
                        if (summary.nextStageRemainingSeconds > 0) {
                            Text(
                                text = stringResource(
                                    Res.string.forest_minutes_to_go,
                                    (summary.nextStageRemainingSeconds / 60L).toInt(),
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMid,
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(Res.string.home_forest_seed),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMid,
                    )
                }
            }
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Box(
                modifier = Modifier
                    .size(100.dp)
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
                            val scale = forestArtScale(summary.stage)
                            scaleX = scale
                            scaleY = scale
                        },
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
        Text(
            text = stringResource(Res.string.forest_my_forest),
            modifier = Modifier
                .nudgeyFocusRing(RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .clickable(role = Role.Button, onClick = onMyForest)
                .padding(horizontal = NudgeySpacing.Small, vertical = 6.dp)
                .testTag("living_forest_view"),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.accentInk,
        )
    }
}

@Composable
internal fun ForestProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(palette.glassBorderBottom),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(palette.accent),
        )
    }
}
