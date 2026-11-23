package com.littlebridge.nudgey.feature.forest

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlassDialog
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.forest.forestStageLabel
import com.littlebridge.nudgey.core.designsystem.forest.forestSpeciesLabel
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.forest_back
import com.littlebridge.nudgey.localization.forest_close
import com.littlebridge.nudgey.localization.forest_detail_permanent
import com.littlebridge.nudgey.localization.forest_detail_sessions
import com.littlebridge.nudgey.localization.forest_empty_body
import com.littlebridge.nudgey.localization.forest_empty_title
import com.littlebridge.nudgey.localization.forest_my_forest
import com.littlebridge.nudgey.localization.forest_start_focus
import com.littlebridge.nudgey.localization.forest_tree_count
import com.littlebridge.nudgey.localization.forest_tree_label
import com.littlebridge.nudgey.localization.home_forest_minutes
import com.littlebridge.nudgey.localization.home_forest_sessions
import org.jetbrains.compose.resources.stringResource

private data class ForestTreeItem(
    val id: String,
    val index: Int,
    val species: ForestSpecies,
    val stage: ForestStage,
    val sessions: Long,
    val seconds: Long,
    val active: Boolean,
)

@Composable
fun MyForestScreen(
    state: ForestState,
    onBack: () -> Unit,
    onStartFocus: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val items = remember(state) {
        buildList {
            val active = state.active
            add(
                ForestTreeItem(
                    id = active.id,
                    index = active.index,
                    species = active.species,
                    stage = active.stage,
                    sessions = active.sessions,
                    seconds = active.seconds,
                    active = true,
                ),
            )
            state.completed.asReversed().forEach { tree ->
                add(
                    ForestTreeItem(
                        id = tree.id,
                        index = tree.index,
                        species = tree.species,
                        stage = ForestStage.COMPLETE,
                        sessions = tree.allocatedSessions,
                        seconds = tree.allocatedSeconds,
                        active = false,
                    ),
                )
            }
        }
    }
    var selected by remember { mutableStateOf<ForestTreeItem?>(null) }
    val forestCount = state.completed.size + 1
    val empty = forestCount == 0 && state.bankSessions == 0L && state.bankSeconds == 0L

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backdropGradient)),
    ) {
        Image(
            painter = forestBackdropPainter(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.42f,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xD908170F),
                            Color(0xF006110B),
                        ),
                    ),
                ),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("forest_world"),
            contentPadding = PaddingValues(
                start = NudgeySpacing.XLarge,
                end = NudgeySpacing.XLarge,
                top = NudgeySpacing.Small,
                bottom = NudgeySpacing.XXLarge,
            ),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(NudgeySpacing.Medium),
        ) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NudgeyIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.forest_back),
                            onClick = onBack,
                            tint = palette.textHigh,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = stringResource(Res.string.forest_tree_count, forestCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textMid,
                        )
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    Text(
                        text = stringResource(Res.string.forest_my_forest),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textHigh,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                }
            }
            if (empty) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = NudgeySpacing.XXLarge),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = forestTreePainter(ForestSpecies.OAK, ForestStage.SEED),
                            contentDescription = null,
                            modifier = Modifier.size(150.dp),
                        )
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        Text(
                            text = stringResource(Res.string.forest_empty_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textHigh,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(Res.string.forest_empty_body),
                            modifier = Modifier.padding(top = 6.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMid,
                            textAlign = TextAlign.Center,
                        )
                        if (onStartFocus != null) {
                            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(palette.accent, palette.accentSecondary),
                                        ),
                                    )
                                    .clickable(role = Role.Button, onClick = onStartFocus)
                                    .padding(horizontal = NudgeySpacing.XXLarge, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = stringResource(Res.string.forest_start_focus),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = palette.onAccent,
                                )
                            }
                        }
                    }
                }
            } else {
                items(items, key = { it.id }) { tree ->
                    ForestTreeTile(
                        tree = tree,
                        onClick = { selected = tree },
                    )
                }
            }
        }
    }

    selected?.let { tree ->
        NudgeyTreeDialog(
            title = stringResource(Res.string.forest_tree_label, tree.index + 1),
            onDismiss = { selected = null },
            species = tree.species,
            stage = tree.stage,
            painter = forestTreePainter(tree.species, tree.stage),
            sessions = tree.sessions,
            seconds = tree.seconds,
            active = tree.active,
        )
    }
}

@Composable
private fun ForestTreeTile(
    tree: ForestTreeItem,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val accent = forestAccent(tree.species)
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF163D27),
                        Color(0xFF081B12),
                    ),
                ),
            )
            .border(
                width = if (tree.active) 1.4.dp else 1.dp,
                color = if (tree.active) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.10f),
                shape = shape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(NudgeySpacing.Medium)
            .testTag("forest_tree_${tree.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(148.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.22f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Image(
                painter = forestTreePainter(tree.species, tree.stage),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0.92f)
                        val scale = forestArtScale(tree.stage)
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
        Text(
            text = forestSpeciesLabel(tree.species),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textHigh,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = if (tree.active) forestStageLabel(tree.stage) else {
                stringResource(Res.string.forest_tree_label, tree.index + 1)
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (tree.active) accent else palette.textMid,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun forestAccent(species: ForestSpecies): Color = when (species) {
    ForestSpecies.OAK -> Color(0xFF9BE86A)
    ForestSpecies.WILLOW -> Color(0xFFCFEA89)
    ForestSpecies.CHERRY -> Color(0xFFFFA9C4)
    ForestSpecies.MAPLE -> Color(0xFFFF925F)
    ForestSpecies.PINE -> Color(0xFF8AD9B2)
}
