package com.littlebridge.nudgey.feature.forest

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.forest.forestStageLabel
import com.littlebridge.nudgey.core.designsystem.forest.forestSpeciesLabel
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestLayout
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.core.domain.forest.SpatialIndex
import com.littlebridge.nudgey.core.domain.forest.WorldPoint
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.forest_collection
import com.littlebridge.nudgey.localization.forest_lifetime_focus
import com.littlebridge.nudgey.localization.forest_lifetime_focus_minutes
import com.littlebridge.nudgey.localization.forest_lighting
import com.littlebridge.nudgey.localization.forest_recenter
import com.littlebridge.nudgey.localization.forest_tree_count
import com.littlebridge.nudgey.localization.forest_tree_label
import com.littlebridge.nudgey.localization.forest_world_title
import com.littlebridge.nudgey.localization.forest_zoom_in
import com.littlebridge.nudgey.localization.forest_zoom_out
import com.littlebridge.nudgey.localization.forest_back
import kotlinx.coroutines.isActive
import org.jetbrains.compose.resources.stringResource
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val PROP_ROTATION = listOf(
    ForestProp.ROCK,
    ForestProp.FERN,
    ForestProp.FLOWERS,
    ForestProp.MUSHROOMS,
    ForestProp.GRASS,
    ForestProp.ROCK,
    ForestProp.FERN,
)

@Composable
fun ForestWorldScreen(
    state: ForestState,
    onBack: () -> Unit,
    onCollection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val activePosition = remember(state.active.index) { ForestLayout.position(state.active.index) }
    val assets = rememberForestSceneAssets(state.active.species, state.active.stage)
    val trees = remember(state) { forestRenderTrees(state) }
    val bounds = remember(trees) { forestBounds(trees) }
    val index = remember(trees) { SpatialIndex(trees, point = { it.position }, chunk = 512f) }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var camera by remember { mutableStateOf(ForestCamera.centeredOn(activePosition)) }
    var lighting by remember { mutableStateOf(ForestLighting.DAY) }
    var selected by remember { mutableStateOf<ForestRenderTree?>(null) }
    LaunchedEffect(state.active.id) {
        camera = ForestCamera.centeredOn(activePosition).clamp(bounds, viewport)
    }

    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            time.floatValue = 0f
            return@LaunchedEffect
        }
        val start = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now -> time.floatValue = (now - start) / 1_000_000_000f }
        }
    }

    val visibleTrees = remember(camera, viewport, index) {
        if (viewport.width <= 0 || viewport.height <= 0) {
            emptyList()
        } else {
            val scale = camera.scaleFor(viewport.width)
            val halfW = viewport.width / (2f * scale)
            val halfH = viewport.height / (2f * scale)
            index.query(
                left = camera.centerX - halfW - 450f,
                top = camera.centerY - halfH - 700f,
                right = camera.centerX + halfW + 450f,
                bottom = camera.centerY + halfH + 350f,
            )
        }
    }
    val sortedTrees = remember(visibleTrees) { visibleTrees.sortedBy { it.position.y } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backdropGradient))
            .testTag("forest_world"),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { viewport = it }
                .pointerInput(camera, viewport, trees) {
                    detectTapGestures { tap ->
                        selected = hitTestForest(trees, camera, viewport, tap)
                    }
                }
                .pointerInput(camera, viewport, bounds) {
                    detectTransformGestures { centroid, pan, zoomChange, _ ->
                        if (viewport.width <= 0) return@detectTransformGestures
                        val oldScale = camera.scaleFor(viewport.width)
                        val newZoom = (camera.zoom * zoomChange)
                            .coerceIn(ForestCamera.MIN_ZOOM, ForestCamera.MAX_ZOOM)
                        val newScale = viewport.width / ForestCamera.BASE_WORLD_WIDTH * newZoom
                        if (oldScale <= 0f || newScale <= 0f) return@detectTransformGestures
                        val focusX = centroid.x - viewport.width / 2f
                        val focusY = centroid.y - viewport.height / 2f
                        val nextCenterX = camera.centerX - pan.x / newScale -
                            focusX * (1f / newScale - 1f / oldScale)
                        val nextCenterY = camera.centerY - pan.y / newScale -
                            focusY * (1f / newScale - 1f / oldScale)
                        camera = ForestCamera(nextCenterX, nextCenterY, newZoom)
                            .clamp(bounds, viewport)
                    }
                },
        ) {
            val t = if (reduceMotion) 0f else time.floatValue
            val scale = camera.scaleFor(size.width.roundToInt())
            fun screen(point: WorldPoint): Offset = Offset(
                x = size.width / 2f + (point.x - camera.centerX) * scale,
                y = size.height / 2f + (point.y - camera.centerY) * scale,
            )

            drawRect(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF071C14),
                        Color(0xFF103325),
                        Color(0xFF06140E),
                    ),
                ),
            )
            drawImage(
                image = assets.ground,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(assets.ground.width, assets.ground.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = 0.26f,
                filterQuality = FilterQuality.Medium,
            )
            val glade = screen(activePosition)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3A6B4D).copy(alpha = 0.34f),
                        Color(0xFF2B5740).copy(alpha = 0.12f),
                        Color.Transparent,
                    ),
                    center = glade,
                    radius = 330f * scale,
                ),
                radius = 330f * scale,
                center = glade,
            )

            // Distant forest silhouettes give the clearing depth without
            // rendering another full row of detailed trees.
            val distant = listOf(
                ForestSpecies.OAK to WorldPoint(camera.centerX - 230f, camera.centerY - 125f),
                ForestSpecies.PINE to WorldPoint(camera.centerX + 245f, camera.centerY - 165f),
                ForestSpecies.MAPLE to WorldPoint(camera.centerX - 20f, camera.centerY - 285f),
            )
            distant.forEach { (species, point) ->
                val image = assets.mature[species] ?: return@forEach
                val root = screen(point)
                val sprite = 540f * scale
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, image.height),
                    dstOffset = IntOffset(
                        (root.x - sprite / 2f).roundToInt(),
                        (root.y - sprite * 0.92f).roundToInt(),
                    ),
                    dstSize = IntSize(sprite.roundToInt(), sprite.roundToInt()),
                    alpha = 0.24f,
                    colorFilter = ColorFilter.tint(Color(0xFF1C4A36), BlendMode.SrcIn),
                    filterQuality = FilterQuality.Low,
                )
            }

            if (state.completed.size >= 5) {
                val pond = screen(WorldPoint(activePosition.x + 300f, activePosition.y + 280f))
                val pondW = 540f * scale
                val pondH = 230f * scale
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF2B8C82).copy(alpha = 0.72f),
                            Color(0xFF0B3B32).copy(alpha = 0.9f),
                        ),
                        center = pond,
                        radius = pondW / 2f,
                    ),
                    topLeft = Offset(pond.x - pondW / 2f, pond.y - pondH / 2f),
                    size = Size(pondW, pondH),
                )
                repeat(3) { ripple ->
                    val pulse = ((t * 0.12f + ripple * 0.33f) % 1f)
                    drawOval(
                        color = Color.White.copy(alpha = 0.12f * (1f - pulse)),
                        topLeft = Offset(
                            pond.x - pondW * (0.18f + pulse * 0.24f),
                            pond.y - pondH * (0.16f + pulse * 0.18f),
                        ),
                        size = Size(pondW * (0.36f + pulse * 0.48f), pondH * (0.32f + pulse * 0.36f)),
                        style = Stroke(width = 1.4f * scale),
                    )
                }
            }

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFE7A0).copy(alpha = 0.12f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.78f, -size.height * 0.08f),
                    radius = size.width * 0.95f,
                ),
            )

            fun drawProp(prop: ForestProp, x: Float, y: Float, worldSize: Float) {
                val image = assets.props[prop] ?: return
                val point = screen(WorldPoint(x, y))
                val sizePx = worldSize * scale
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, image.height),
                    dstOffset = IntOffset(
                        (point.x - sizePx / 2f).roundToInt(),
                        (point.y - sizePx).roundToInt(),
                    ),
                    dstSize = IntSize(sizePx.roundToInt(), sizePx.roundToInt()),
                    alpha = 0.9f,
                    filterQuality = FilterQuality.Medium,
                )
            }

            // A fixed clearing around the active tree keeps the first seed from
            // feeling like an empty green screen.
            drawProp(ForestProp.ROCK, activePosition.x - 225f, activePosition.y + 80f, 110f)
            drawProp(ForestProp.FERN, activePosition.x - 180f, activePosition.y - 30f, 102f)
            drawProp(ForestProp.FLOWERS, activePosition.x + 190f, activePosition.y + 48f, 96f)
            drawProp(ForestProp.MUSHROOMS, activePosition.x + 135f, activePosition.y - 18f, 82f)
            drawProp(ForestProp.FALLEN_LOG, activePosition.x - 300f, activePosition.y + 118f, 174f)
            drawProp(ForestProp.GRASS, activePosition.x + 255f, activePosition.y + 108f, 88f)
            drawProp(ForestProp.FERN, activePosition.x + 300f, activePosition.y - 52f, 96f)
            drawProp(ForestProp.FLOWERS, activePosition.x - 320f, activePosition.y + 36f, 90f)

            // Static ground props, deterministic per tree and never duplicated.
            sortedTrees.forEach { tree ->
                val hash = tree.index * 37 + if (tree.active) 11 else 3
                val prop = PROP_ROTATION[(hash % PROP_ROTATION.size + PROP_ROTATION.size) % PROP_ROTATION.size]
                val image = assets.props[prop] ?: return@forEach
                val propSize = when (prop) {
                    ForestProp.FALLEN_LOG -> 170f
                    ForestProp.ROCK -> 110f
                    ForestProp.FLOWERS -> 96f
                    ForestProp.MUSHROOMS -> 82f
                    ForestProp.GRASS -> 82f
                    ForestProp.FERN -> 104f
                    else -> 90f
                } * scale
                val point = screen(
                    WorldPoint(
                        x = tree.position.x + ((hash % 180) - 90).toFloat() * 1.2f,
                        y = tree.position.y + (((hash / 11) % 80) - 40).toFloat() * 0.5f,
                    ),
                )
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, image.height),
                    dstOffset = IntOffset(
                        (point.x - propSize / 2f).roundToInt(),
                        (point.y - propSize).roundToInt(),
                    ),
                    dstSize = IntSize(propSize.roundToInt(), propSize.roundToInt()),
                    alpha = 0.86f,
                    filterQuality = FilterQuality.Medium,
                )
            }

            // Foreground framing foliage keeps the clearing from ending at a
            // hard viewport edge.
            val frameY = camera.centerY + viewport.height / (2f * camera.scaleFor(viewport.width))
            drawProp(ForestProp.FERN, camera.centerX - 360f, frameY - 40f, 220f)
            drawProp(ForestProp.GRASS, camera.centerX + 340f, frameY - 70f, 230f)
            drawProp(ForestProp.FERN, camera.centerX + 390f, frameY - 10f, 180f)

            sortedTrees.forEach { tree ->
                val root = screen(tree.position)
                val shadowW = 170f * scale
                val shadowH = 66f * scale
                drawImage(
                    image = assets.shadow,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(assets.shadow.width, assets.shadow.height),
                    dstOffset = IntOffset(
                        (root.x - shadowW / 2f).roundToInt(),
                        (root.y - shadowH / 2f).roundToInt(),
                    ),
                    dstSize = IntSize(shadowW.roundToInt(), shadowH.roundToInt()),
                    alpha = 0.56f,
                    filterQuality = FilterQuality.Low,
                )
                if (tree.active) {
                    drawOval(
                        color = palette.accent.copy(alpha = 0.16f),
                        topLeft = Offset(root.x - 120f * scale, root.y - 24f * scale),
                        size = Size(240f * scale, 48f * scale),
                    )
                    drawOval(
                        color = palette.accentInk.copy(alpha = 0.78f),
                        topLeft = Offset(root.x - 74f * scale, root.y - 17f * scale),
                        size = Size(148f * scale, 34f * scale),
                        style = Stroke(width = 1.8f * scale),
                    )
                }

                val spritePx = 320f * scale
                val image = if (tree.active) {
                    assets.active
                } else {
                    assets.mature[tree.species] ?: assets.active
                }
                val drawImage = if (spritePx < 92f) {
                    assets.lod[tree.species] ?: image
                } else {
                    image
                }
                val sway = if (reduceMotion) {
                    0f
                } else {
                    val amplitude = when (tree.species) {
                        ForestSpecies.WILLOW -> 2.4f
                        ForestSpecies.CHERRY -> 1.4f
                        ForestSpecies.MAPLE -> 1.1f
                        ForestSpecies.OAK -> 0.9f
                        ForestSpecies.PINE -> 0.6f
                    }
                    sin(t * 0.65f + tree.index * 0.71f) * amplitude
                }
                withTransform({ rotate(degrees = sway, pivot = root) }) {
                    drawImage(
                        image = drawImage,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(drawImage.width, drawImage.height),
                        dstOffset = IntOffset(
                            (root.x - spritePx / 2f).roundToInt(),
                            (root.y - spritePx * 0.92f).roundToInt(),
                        ),
                        dstSize = IntSize(spritePx.roundToInt(), spritePx.roundToInt()),
                        filterQuality = FilterQuality.Medium,
                    )
                }
            }

            // Butterflies and birds are single-frame cutouts with procedural
            // bob/flap transforms; this is documented as a V1 art limitation.
            if (state.completed.size >= 1) {
                repeat(3) { index ->
                    val point = screen(
                        WorldPoint(
                            x = activePosition.x + sin(t * 0.42f + index * 2.1f) * 190f,
                            y = activePosition.y - 170f + cos(t * 0.55f + index) * 62f,
                        ),
                    )
                    val sizePx = (26f + index * 4f) * scale
                    withTransform({
                        scale(
                            scaleX = 1f + 0.22f * sin(t * 7f + index),
                            scaleY = 1f,
                            pivot = point,
                        )
                    }) {
                        assets.wildlife[ForestWildlife.BUTTERFLY]?.let { image ->
                            drawImage(
                                image = image,
                                srcOffset = IntOffset.Zero,
                                srcSize = IntSize(image.width, image.height),
                                dstOffset = IntOffset(
                                    (point.x - sizePx / 2f).roundToInt(),
                                    (point.y - sizePx / 2f).roundToInt(),
                                ),
                                dstSize = IntSize(sizePx.roundToInt(), sizePx.roundToInt()),
                                alpha = 0.92f,
                            )
                        }
                    }
                }
            }
            if (state.completed.size >= 3) {
                repeat(2) { index ->
                    val x = activePosition.x - 800f +
                        ((t * 18f + index * 700f) % 1600f)
                    val point = screen(WorldPoint(x, activePosition.y - 520f - index * 60f))
                    val sizePx = 42f * scale
                    assets.wildlife[ForestWildlife.BIRD]?.let { image ->
                        drawImage(
                            image = image,
                            srcOffset = IntOffset.Zero,
                            srcSize = IntSize(image.width, image.height),
                            dstOffset = IntOffset(
                                (point.x - sizePx / 2f).roundToInt(),
                                (point.y - sizePx / 2f).roundToInt(),
                            ),
                            dstSize = IntSize(sizePx.roundToInt(), sizePx.roundToInt()),
                            alpha = 0.8f,
                        )
                    }
                }
            }
            if (state.completed.size >= 15) {
                val point = screen(
                    WorldPoint(
                        x = activePosition.x + 280f,
                        y = activePosition.y + 18f,
                    ),
                )
                val sizePx = 54f * scale
                assets.wildlife[ForestWildlife.SQUIRREL]?.let { image ->
                    drawImage(
                        image = image,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(image.width, image.height),
                        dstOffset = IntOffset(
                            (point.x - sizePx / 2f).roundToInt(),
                            (point.y - sizePx).roundToInt(),
                        ),
                        dstSize = IntSize(sizePx.roundToInt(), sizePx.roundToInt()),
                    )
                }
            }
            if (state.completed.size >= 25) {
                val point = screen(
                    WorldPoint(
                        x = activePosition.x - 520f,
                        y = activePosition.y + 40f,
                    ),
                )
                val sizePx = 150f * scale
                assets.wildlife[ForestWildlife.DEER]?.let { image ->
                    drawImage(
                        image = image,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(image.width, image.height),
                        dstOffset = IntOffset(
                            (point.x - sizePx / 2f).roundToInt(),
                            (point.y - sizePx).roundToInt(),
                        ),
                        dstSize = IntSize(sizePx.roundToInt(), sizePx.roundToInt()),
                    )
                }
            }

            val fireflyCount = when (lighting) {
                ForestLighting.NIGHT -> 14
                ForestLighting.EVENING -> 9
                ForestLighting.MORNING -> 4
                ForestLighting.DAY -> 2
            }
            repeat(fireflyCount) { index ->
                val point = screen(
                    WorldPoint(
                        x = activePosition.x + sin(t * 0.4f + index * 1.7f) * 260f,
                        y = activePosition.y - 80f + cos(t * 0.57f + index) * 110f,
                    ),
                )
                val twinkle = 0.35f + 0.35f * sin(t * 2.1f + index)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.accentGlow.copy(alpha = twinkle), Color.Transparent),
                        center = point,
                        radius = 10f * scale,
                    ),
                    radius = 10f * scale,
                    center = point,
                )
                drawCircle(
                    color = palette.accentInk.copy(alpha = twinkle),
                    radius = 1.8f * scale,
                    center = point,
                )
            }

            val petalColor = when (state.active.species) {
                ForestSpecies.CHERRY -> Color(0xFFFFC1D4)
                ForestSpecies.MAPLE -> Color(0xFFE8873A)
                ForestSpecies.WILLOW -> Color(0xFFD7E6A2)
                ForestSpecies.OAK -> Color(0xFFB0F76C)
                ForestSpecies.PINE -> Color(0xFF9BCB7A)
            }
            repeat(10) { index ->
                val drift = (t * 16f + index * 41f) % 430f
                val point = screen(
                    WorldPoint(
                        x = activePosition.x - 220f + (index * 79f) % 440f +
                            sin(t * 0.8f + index) * 36f,
                        y = activePosition.y - 320f + drift,
                    ),
                )
                drawOval(
                    color = petalColor.copy(alpha = 0.58f),
                    topLeft = Offset(point.x, point.y),
                    size = Size(4f * scale, 2f * scale),
                )
            }

            when (lighting) {
                ForestLighting.MORNING -> {
                    drawRect(Color(0xFFFFD98A).copy(alpha = 0.06f))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFE7A0).copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.82f, 0f),
                            radius = size.width * 0.7f,
                        ),
                        radius = size.width * 0.7f,
                        center = Offset(size.width * 0.82f, 0f),
                    )
                }
                ForestLighting.DAY -> Unit
                ForestLighting.EVENING -> drawRect(Color(0xFFFF8A3D).copy(alpha = 0.10f))
                ForestLighting.NIGHT -> drawRect(Color(0xFF061A2A).copy(alpha = 0.42f))
            }
            drawImage(
                image = assets.sunlight,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(assets.sunlight.width, assets.sunlight.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = 0.06f,
                filterQuality = FilterQuality.Low,
            )
            drawImage(
                image = assets.vignette,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(assets.vignette.width, assets.vignette.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = 0.55f,
                filterQuality = FilterQuality.Low,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SceneControl(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                description = stringResource(Res.string.forest_back),
                onClick = onBack,
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column {
                Text(
                    text = stringResource(Res.string.forest_world_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Text(
                    text = stringResource(Res.string.forest_tree_count, state.completed.size + 1),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
                Text(
                    text = if (state.totalSeconds >= 3600L) {
                        stringResource(
                            Res.string.forest_lifetime_focus,
                            (state.totalSeconds / 3600L).toInt(),
                        )
                    } else {
                        stringResource(
                            Res.string.forest_lifetime_focus_minutes,
                            (state.totalSeconds / 60L).toInt(),
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
                Text(
                    text = "${forestSpeciesLabel(state.active.species)} · ${forestStageLabel(state.active.stage)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentInk,
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = NudgeySpacing.Large)
                .clip(RoundedCornerShape(50))
                .background(palette.glassTintTop.copy(alpha = 0.76f))
                .border(1.dp, palette.glassBorderTop.copy(alpha = 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SceneControl(
                icon = Icons.Outlined.MyLocation,
                description = stringResource(Res.string.forest_recenter),
                onClick = {
                    camera = ForestCamera.centeredOn(activePosition)
                        .clamp(bounds, viewport)
                },
            )
            SceneControl(
                icon = Icons.Outlined.Remove,
                description = stringResource(Res.string.forest_zoom_out),
                onClick = {
                    camera = camera.zoomedBy(1f / 1.25f).clamp(bounds, viewport)
                },
            )
            SceneControl(
                icon = Icons.Outlined.Add,
                description = stringResource(Res.string.forest_zoom_in),
                onClick = {
                    camera = camera.zoomedBy(1.25f).clamp(bounds, viewport)
                },
            )
            SceneControl(
                icon = Icons.Outlined.GridView,
                description = stringResource(Res.string.forest_collection),
                onClick = onCollection,
            )
            SceneControl(
                icon = Icons.Outlined.LightMode,
                description = stringResource(Res.string.forest_lighting),
                onClick = { lighting = lighting.next() },
            )
        }
    }

    selected?.let { tree ->
        ForestTreeDetailDialog(
            tree = tree,
            onDismiss = { selected = null },
        )
    }
}

@Composable
private fun SceneControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(palette.glassTintTop.copy(alpha = 0.72f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.40f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = palette.textHigh,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
private fun ForestTreeDetailDialog(
    tree: ForestRenderTree,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val painter = forestTreePainter(tree.species, tree.stage)
    NudgeyTreeDialog(
        title = stringResource(Res.string.forest_tree_label, tree.index + 1),
        onDismiss = onDismiss,
        species = tree.species,
        stage = tree.stage,
        painter = painter,
        sessions = tree.sessions,
        seconds = tree.seconds,
        active = tree.active,
    )
}
