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
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.forest.forestStageLabel
import com.littlebridge.nudgey.core.designsystem.forest.forestSpeciesLabel
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.forest.ForestLayout
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.core.domain.forest.SpatialIndex
import com.littlebridge.nudgey.core.domain.forest.WorldPoint
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.forest_back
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
import kotlinx.coroutines.isActive
import org.jetbrains.compose.resources.stringResource
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val PER_TREE_PROPS = listOf(
    ForestProp.FERN,
    ForestProp.GRASS,
    ForestProp.DAISIES,
    ForestProp.MOSSY_STONES,
    ForestProp.BROADLEAF_BUSH,
    ForestProp.WILDFLOWERS,
    ForestProp.TALL_GRASS,
)

private val DISTANT_TREES = listOf(
    DistantTree(ForestSpecies.WILLOW, -520f, -90f, 520f, 0.34f),
    DistantTree(ForestSpecies.CHERRY, 490f, -150f, 480f, 0.32f),
    DistantTree(ForestSpecies.OAK, -265f, -430f, 470f, 0.30f),
    DistantTree(ForestSpecies.PINE, 235f, -520f, 400f, 0.28f),
    DistantTree(ForestSpecies.MAPLE, 430f, -380f, 410f, 0.26f),
    DistantTree(ForestSpecies.PINE, -450f, -430f, 360f, 0.25f),
    DistantTree(ForestSpecies.OAK, 45f, -670f, 470f, 0.22f),
)

private data class DistantTree(
    val species: ForestSpecies,
    val dx: Float,
    val dy: Float,
    val width: Float,
    val alpha: Float,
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
    val forestCenter = remember(trees) {
        if (trees.isEmpty()) {
            activePosition
        } else {
            WorldPoint(
                x = trees.sumOf { it.position.x.toDouble() }.toFloat() / trees.size,
                y = trees.sumOf { it.position.y.toDouble() }.toFloat() / trees.size,
            )
        }
    }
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
                left = camera.centerX - halfW - 520f,
                top = camera.centerY - halfH - 820f,
                right = camera.centerX + halfW + 520f,
                bottom = camera.centerY + halfH + 420f,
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
            val zoom = camera.zoom

            fun screen(point: WorldPoint): Offset = Offset(
                x = size.width / 2f + (point.x - camera.centerX) * scale,
                y = size.height / 2f + (point.y - camera.centerY) * scale,
            )

            fun drawAnchored(
                image: ImageBitmap,
                centerX: Float,
                bottomY: Float,
                width: Float,
                alpha: Float = 1f,
                tint: Color? = null,
                quality: FilterQuality = FilterQuality.Medium,
            ) {
                if (width <= 0f) return
                val height = width * image.height / image.width
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, image.height),
                    dstOffset = IntOffset(
                        (centerX - width / 2f).roundToInt(),
                        (bottomY - height).roundToInt(),
                    ),
                    dstSize = IntSize(width.roundToInt(), height.roundToInt()),
                    alpha = alpha,
                    colorFilter = tint?.let { ColorFilter.tint(it, BlendMode.SrcIn) },
                    filterQuality = quality,
                )
            }

            fun drawWorldProp(
                prop: ForestProp,
                dx: Float,
                dy: Float,
                width: Float,
                alpha: Float = 1f,
                tint: Color? = null,
            ) {
                val image = assets.props[prop] ?: return
                val point = screen(WorldPoint(activePosition.x + dx, activePosition.y + dy))
                drawAnchored(
                    image = image,
                    centerX = point.x,
                    bottomY = point.y,
                    width = width * scale,
                    alpha = alpha,
                    tint = tint,
                )
            }

            fun drawCanopy(
                image: ImageBitmap,
                centerX: Float,
                bottomY: Float,
                width: Float,
                alpha: Float,
                tint: Color? = null,
            ) {
                val srcH = (image.height * 0.68f).roundToInt()
                val height = width * srcH / image.width
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, srcH),
                    dstOffset = IntOffset(
                        (centerX - width / 2f).roundToInt(),
                        (bottomY - height).roundToInt(),
                    ),
                    dstSize = IntSize(width.roundToInt(), height.roundToInt()),
                    alpha = alpha,
                    colorFilter = tint?.let { ColorFilter.tint(it, BlendMode.SrcIn) },
                    filterQuality = FilterQuality.Medium,
                )
            }

            // Base wash, then the far painted forest. The plate is intentionally
            // screen-anchored with mild parallax so the hand-cut sprites still
            // carry the world's motion.
            drawRect(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF05150F),
                        Color(0xFF0C2B1E),
                        Color(0xFF04110B),
                    ),
                ),
            )
            val parallaxX = (camera.centerX - activePosition.x) * scale * 0.08f
            val parallaxY = (camera.centerY - activePosition.y) * scale * 0.05f
            drawCover(
                image = assets.backdrop,
                width = size.width * 1.14f,
                height = size.height * 1.14f,
                offsetX = parallaxX - size.width * 0.07f,
                offsetY = parallaxY - size.height * 0.07f,
                alpha = 0.94f,
                quality = FilterQuality.Low,
            )

            // Ground light and the active glade.
            val glade = screen(activePosition)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7BAE58).copy(alpha = 0.30f),
                        Color(0xFF3E7448).copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = glade.copy(y = glade.y + 30f * scale),
                    radius = 520f * scale,
                ),
                radius = 520f * scale,
                center = glade.copy(y = glade.y + 30f * scale),
            )
            drawImage(
                image = assets.ground,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(assets.ground.width, assets.ground.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = 0.24f,
                filterQuality = FilterQuality.Low,
            )

            // Far tree wall: darker and softer than the interactive sprites.
            DISTANT_TREES.forEach { distant ->
                val image = assets.mature[distant.species] ?: return@forEach
                val point = screen(
                    WorldPoint(activePosition.x + distant.dx, activePosition.y + distant.dy),
                )
                drawAnchored(
                    image = image,
                    centerX = point.x,
                    bottomY = point.y,
                    width = distant.width * scale,
                    alpha = distant.alpha,
                    tint = Color(0xFF163D28),
                    quality = FilterQuality.Low,
                )
            }

            // Water is part of the home clearing; it gives the eye a resting point.
            drawWorldProp(ForestProp.WATERFALL, 330f, -20f, 320f, alpha = 0.92f)
            drawWorldProp(ForestProp.POND, 240f, 270f, 620f, alpha = 1f)
            drawAnchored(
                image = assets.mistSmall,
                centerX = screen(WorldPoint(activePosition.x + 250f, activePosition.y + 300f)).x,
                bottomY = screen(WorldPoint(activePosition.x + 250f, activePosition.y + 300f)).y,
                width = 420f * scale,
                alpha = 0.28f,
                quality = FilterQuality.Low,
            )

            // Midground clearing: asymmetric, hand-placed mossy forms.
            drawWorldProp(ForestProp.MOSSY_LOG, -430f, 235f, 390f)
            drawWorldProp(ForestProp.MOSSY_BOULDER, -300f, 185f, 290f)
            drawWorldProp(ForestProp.BOULDER, 470f, 250f, 250f)
            drawWorldProp(ForestProp.STUMP, 520f, 150f, 200f)
            drawWorldProp(ForestProp.MOSSY_STONES, 300f, 300f, 220f, alpha = 0.9f)
            drawWorldProp(ForestProp.FERN, -270f, 105f, 165f)
            drawWorldProp(ForestProp.FERN, 300f, 125f, 180f)
            drawWorldProp(ForestProp.FERN, -130f, 185f, 145f)
            drawWorldProp(ForestProp.BROADLEAF_BUSH, -520f, 20f, 240f)
            drawWorldProp(ForestProp.ROUNDLEAF_BUSH, 690f, 75f, 230f)
            drawWorldProp(ForestProp.PINK_FLOWERS, 230f, 95f, 170f)
            drawWorldProp(ForestProp.WHITE_FLOWERS, -360f, 90f, 165f)
            drawWorldProp(ForestProp.WILDFLOWERS, -80f, 235f, 230f)
            drawWorldProp(ForestProp.DAISIES, 130f, 220f, 190f)
            drawWorldProp(ForestProp.MUSHROOMS_RED, 95f, 5f, 95f)
            drawWorldProp(ForestProp.MUSHROOMS_BROWN, -150f, 45f, 105f)
            drawWorldProp(ForestProp.TALL_GRASS, -610f, 155f, 185f)
            drawWorldProp(ForestProp.GRASS, 610f, 225f, 180f)

            // Midground saplings keep the eye moving between the hero tree and
            // the painted depths without implying extra owned trees.
            drawWorldProp(ForestProp.YOUNG_TREE, -340f, 165f, 230f, alpha = 0.92f)
            drawWorldProp(ForestProp.YOUNG_TREE, 360f, 120f, 245f, alpha = 0.92f)
            drawWorldProp(ForestProp.YOUNG_OAK, 455f, 190f, 250f, alpha = 0.90f)
            drawWorldProp(ForestProp.SAPLING_LARGE, -230f, -35f, 165f, alpha = 0.88f)
            drawWorldProp(ForestProp.SAPLING_MEDIUM, 235f, -60f, 150f, alpha = 0.86f)
            drawWorldProp(ForestProp.BROADLEAF_BUSH, -500f, -160f, 260f, alpha = 0.80f)
            drawWorldProp(ForestProp.ROUNDLEAF_BUSH, 585f, -120f, 250f, alpha = 0.80f)

            // A deterministic patch of undergrowth at every owned tree.
            sortedTrees.forEach { tree ->
                if (tree.active) return@forEach
                val hash = tree.index * 37 + 11
                val prop = PER_TREE_PROPS[(hash % PER_TREE_PROPS.size + PER_TREE_PROPS.size) % PER_TREE_PROPS.size]
                val image = assets.props[prop] ?: return@forEach
                val point = screen(
                    WorldPoint(
                        x = tree.position.x + ((hash % 190) - 95) * 1.35f,
                        y = tree.position.y + (((hash / 13) % 70) - 25) * 0.8f,
                    ),
                )
                val width = when (prop) {
                    ForestProp.FERN -> 125f
                    ForestProp.TALL_GRASS -> 120f
                    ForestProp.BROADLEAF_BUSH -> 150f
                    ForestProp.MOSSY_STONES -> 125f
                    else -> 100f
                } * scale
                drawAnchored(image, point.x, point.y, width, alpha = 0.82f)
            }

            // Selection light sits on the ground beneath the active tree.
            val ringPulse = 0.88f + 0.08f * sin(t * 1.7f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.24f * ringPulse),
                        Color.Transparent,
                    ),
                    center = glade,
                    radius = 190f * scale,
                ),
                topLeft = Offset(glade.x - 190f * scale, glade.y - 60f * scale),
                size = Size(380f * scale, 120f * scale),
            )
            drawAnchored(
                image = assets.selectionRing,
                centerX = glade.x,
                bottomY = glade.y + 52f * scale,
                width = 340f * scale,
                alpha = ringPulse,
            )

            // A soft canopy aura makes the growing tree the focal point.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = glade.copy(y = glade.y - 150f * scale),
                    radius = 240f * scale,
                ),
                radius = 240f * scale,
                center = glade.copy(y = glade.y - 150f * scale),
            )

            // The owned trees, back-to-front.
            sortedTrees.forEach { tree ->
                val root = screen(tree.position)
                val width = if (tree.active) activeTreeWidth(tree.stage) else speciesTreeWidth(tree.species)
                val image = if (tree.active) {
                    assets.active
                } else {
                    assets.mature[tree.species] ?: assets.active
                }
                val spriteWidth = width * scale
                val shadowW = spriteWidth * 0.56f
                val shadowH = shadowW * 0.30f
                drawImage(
                    image = assets.shadow,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(assets.shadow.width, assets.shadow.height),
                    dstOffset = IntOffset(
                        (root.x - shadowW / 2f).roundToInt(),
                        (root.y - shadowH / 2f).roundToInt(),
                    ),
                    dstSize = IntSize(shadowW.roundToInt(), shadowH.roundToInt()),
                    alpha = if (tree.active) 0.62f else 0.48f,
                    filterQuality = FilterQuality.Low,
                )
                val sway = if (reduceMotion) {
                    0f
                } else {
                    val amplitude = when (tree.species) {
                        ForestSpecies.WILLOW -> 1.5f
                        ForestSpecies.CHERRY -> 1.0f
                        ForestSpecies.MAPLE -> 0.85f
                        ForestSpecies.OAK -> 0.70f
                        ForestSpecies.PINE -> 0.45f
                    }
                    sin(t * 0.55f + tree.index * 0.83f) * amplitude
                }
                withTransform({ rotate(degrees = sway, pivot = root) }) {
                    drawAnchored(
                        image = image,
                        centerX = root.x,
                        bottomY = root.y,
                        width = spriteWidth,
                        alpha = if (tree.active) 1f else 0.97f,
                    )
                }
            }

            // Foreground framing. It fades as the user zooms in, so detail work
            // never fights the large canopy silhouettes.
            val frameAlpha = (((zoom - 0.5f) / 0.35f).coerceIn(0f, 1f) *
                ((1.55f - zoom) / 0.4f).coerceIn(0f, 1f))
            if (frameAlpha > 0.01f) {
                val frameParallaxX = (camera.centerX - activePosition.x) * scale * 0.16f
                val frameParallaxY = (camera.centerY - activePosition.y) * scale * 0.08f
                assets.mature[ForestSpecies.WILLOW]?.let { willow ->
                    drawAnchored(
                        image = willow,
                        centerX = -size.width * 0.12f + frameParallaxX,
                        bottomY = size.height * 0.86f + frameParallaxY,
                        width = size.width * 0.78f,
                        alpha = 0.94f * frameAlpha,
                    )
                }
                assets.mature[ForestSpecies.CHERRY]?.let { cherry ->
                    drawAnchored(
                        image = cherry,
                        centerX = size.width * 1.01f + frameParallaxX,
                        bottomY = size.height * 0.80f + frameParallaxY,
                        width = size.width * 0.62f,
                        alpha = 0.92f * frameAlpha,
                    )
                }
                assets.props[ForestProp.FERN]?.let { fern ->
                    drawAnchored(
                        image = fern,
                        centerX = size.width * 0.06f + frameParallaxX,
                        bottomY = size.height * 1.03f,
                        width = size.width * 0.46f,
                        alpha = 0.92f * frameAlpha,
                    )
                    drawAnchored(
                        image = fern,
                        centerX = size.width * 0.97f + frameParallaxX,
                        bottomY = size.height * 1.05f,
                        width = size.width * 0.40f,
                        alpha = 0.88f * frameAlpha,
                    )
                }
                assets.props[ForestProp.TALL_GRASS]?.let { grass ->
                    drawAnchored(
                        image = grass,
                        centerX = size.width * 0.18f,
                        bottomY = size.height * 1.04f,
                        width = size.width * 0.34f,
                        alpha = 0.75f * frameAlpha,
                    )
                }
            }

            // Canopy ceiling: crop off the trunks so these read as overhead foliage,
            // not as trees growing out of the sky.
            val canopyAlpha = (((zoom - 0.4f) / 0.4f).coerceIn(0f, 1f) *
                ((1.8f - zoom) / 0.6f).coerceIn(0f, 1f))
            val canopyParallaxX = (camera.centerX - activePosition.x) * scale * 0.16f
            if (canopyAlpha > 0.01f) {
                drawAnchored(
                    image = assets.canopyOak,
                    centerX = size.width * 0.58f + canopyParallaxX * 0.4f,
                    bottomY = size.height * 0.33f,
                    width = size.width * 0.92f,
                    alpha = 0.82f * canopyAlpha,
                )
                drawAnchored(
                    image = assets.canopyWillow,
                    centerX = size.width * 0.02f + canopyParallaxX * 0.5f,
                    bottomY = size.height * 0.29f,
                    width = size.width * 0.68f,
                    alpha = 0.70f * canopyAlpha,
                )
            }

            // Wildlife. The perched bird and squirrel replace the old sliding
            // cutouts with grounded silhouettes; butterflies still cycle frames.
            assets.wildlife[ForestWildlife.BIRD]?.let { bird ->
                val point = screen(WorldPoint(activePosition.x + 300f, activePosition.y - 280f))
                drawAnchored(
                    image = bird,
                    centerX = point.x,
                    bottomY = point.y,
                    width = 150f * scale,
                    alpha = 0.96f,
                )
            }
            if (state.completed.size >= 5) {
                assets.wildlife[ForestWildlife.SQUIRREL]?.let { squirrel ->
                    val point = screen(WorldPoint(activePosition.x + 300f, activePosition.y + 225f))
                    drawAnchored(
                        image = squirrel,
                        centerX = point.x,
                        bottomY = point.y,
                        width = 72f * scale,
                    )
                }
            }
            if (state.completed.size >= 15) {
                assets.wildlife[ForestWildlife.DEER]?.let { deer ->
                    val point = screen(WorldPoint(activePosition.x - 520f, activePosition.y + 100f))
                    drawAnchored(
                        image = deer,
                        centerX = point.x,
                        bottomY = point.y,
                        width = 155f * scale,
                        alpha = 0.95f,
                    )
                }
            }

            repeat(3) { index ->
                val point = screen(
                    WorldPoint(
                        x = activePosition.x + sin(t * 0.42f + index * 2.1f) * 220f,
                        y = activePosition.y - 180f + cos(t * 0.55f + index) * 78f,
                    ),
                )
                val butterfly = when ((index + (t * 5f).toInt()) % 4) {
                    0 -> ForestWildlife.BUTTERFLY_A
                    1 -> ForestWildlife.BUTTERFLY_B
                    2 -> ForestWildlife.BUTTERFLY_C
                    else -> ForestWildlife.BUTTERFLY_D
                }
                assets.wildlife[butterfly]?.let { image ->
                    val width = (38f + index * 5f) * scale
                    drawImage(
                        image = image,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(image.width, image.height),
                        dstOffset = IntOffset(
                            (point.x - width / 2f).roundToInt(),
                            (point.y - width / 2f).roundToInt(),
                        ),
                        dstSize = IntSize(width.roundToInt(), width.roundToInt()),
                        alpha = 0.95f,
                    )
                }
            }

            val fireflyCount = when (lighting) {
                ForestLighting.NIGHT -> 18
                ForestLighting.EVENING -> 12
                ForestLighting.MORNING -> 6
                ForestLighting.DAY -> 5
            }
            repeat(fireflyCount) { index ->
                val image = assets.fireflies[index % assets.fireflies.size]
                val point = screen(
                    WorldPoint(
                        x = activePosition.x + sin(t * 0.35f + index * 1.7f) * 360f,
                        y = activePosition.y - 60f + cos(t * 0.47f + index) * 165f,
                    ),
                )
                val pulse = 0.35f + 0.45f * (0.5f + 0.5f * sin(t * 2.2f + index))
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, image.height),
                    dstOffset = IntOffset(
                        (point.x - 14f * scale).roundToInt(),
                        (point.y - 14f * scale).roundToInt(),
                    ),
                    dstSize = IntSize((28f * scale).roundToInt(), (28f * scale).roundToInt()),
                    alpha = pulse,
                    filterQuality = FilterQuality.Low,
                )
            }

            drawImage(
                image = assets.fireflyCluster,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(assets.fireflyCluster.width, assets.fireflyCluster.height),
                dstOffset = IntOffset(
                    (size.width * 0.05f).roundToInt(),
                    (size.height * 0.72f).roundToInt(),
                ),
                dstSize = IntSize(
                    (size.width * 0.38f).roundToInt(),
                    (size.width * 0.38f * assets.fireflyCluster.height / assets.fireflyCluster.width).roundToInt(),
                ),
                alpha = when (lighting) {
                    ForestLighting.NIGHT -> 0.55f
                    ForestLighting.EVENING -> 0.38f
                    else -> 0.18f
                },
                filterQuality = FilterQuality.Low,
            )

            val petalColor = when (state.active.species) {
                ForestSpecies.CHERRY -> Color(0xFFFFC1D4)
                ForestSpecies.MAPLE -> Color(0xFFE8873A)
                ForestSpecies.WILLOW -> Color(0xFFD7E6A2)
                ForestSpecies.OAK -> Color(0xFFB0F76C)
                ForestSpecies.PINE -> Color(0xFF9BCB7A)
            }
            repeat(12) { index ->
                val drift = (t * 15f + index * 37f) % 460f
                val point = screen(
                    WorldPoint(
                        x = activePosition.x - 260f + (index * 83f) % 520f +
                            sin(t * 0.8f + index) * 38f,
                        y = activePosition.y - 340f + drift,
                    ),
                )
                drawOval(
                    color = petalColor.copy(alpha = 0.62f),
                    topLeft = Offset(point.x, point.y),
                    size = Size(4.5f * scale, 2.2f * scale),
                )
            }

            // Layered atmosphere: low ground mist, then lighting, then shafts.
            drawCover(
                image = assets.mist,
                width = size.width,
                height = size.height,
                offsetX = 0f,
                offsetY = sin(t * 0.04f) * 18f + 40f * scale,
                alpha = when (lighting) {
                    ForestLighting.MORNING -> 0.26f
                    ForestLighting.DAY -> 0.18f
                    ForestLighting.EVENING -> 0.20f
                    ForestLighting.NIGHT -> 0.12f
                },
                quality = FilterQuality.Low,
            )

            when (lighting) {
                ForestLighting.MORNING -> drawRect(Color(0xFFFFD98A).copy(alpha = 0.06f))
                ForestLighting.DAY -> Unit
                ForestLighting.EVENING -> drawRect(Color(0xFFFF8A3D).copy(alpha = 0.14f))
                ForestLighting.NIGHT -> drawRect(Color(0xFF061A2A).copy(alpha = 0.50f))
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF0BE).copy(alpha = 0.20f),
                        Color(0xFFFFDD8A).copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.80f, -size.height * 0.04f),
                    radius = size.width * 0.72f,
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.80f, -size.height * 0.04f),
                blendMode = BlendMode.Screen,
            )
            drawCover(
                image = assets.sunShafts,
                width = size.width,
                height = size.height,
                offsetX = 0f,
                offsetY = 0f,
                alpha = when (lighting) {
                    ForestLighting.MORNING -> 1f
                    ForestLighting.DAY -> 0.92f
                    ForestLighting.EVENING -> 0.70f
                    ForestLighting.NIGHT -> 0.20f
                },
                quality = FilterQuality.Low,
                blendMode = BlendMode.Screen,
            )

            // Soft procedural god rays add the volumetric light that the
            // low-alpha atmospheric plate cannot carry on its own.
            val rayColor = Color(0xFFFFE6A8)
            val raySpecs = listOf(
                Triple(18f, 0.69f, 190f),
                Triple(22f, 0.78f, 105f),
                Triple(15f, 0.60f, 240f),
            )
            raySpecs.forEachIndexed { index, (degrees, xFraction, rayWidth) ->
                val origin = Offset(size.width * xFraction, -size.height * 0.08f)
                val rayLength = size.height * 1.35f
                withTransform({ rotate(degrees, pivot = origin) }) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                rayColor.copy(alpha = 0.15f + index * 0.02f),
                                rayColor.copy(alpha = 0.07f),
                                Color.Transparent,
                            ),
                            startX = origin.x - rayWidth / 2f,
                            endX = origin.x + rayWidth / 2f,
                        ),
                        topLeft = Offset(origin.x - rayWidth / 2f, origin.y),
                        size = Size(rayWidth, rayLength),
                        blendMode = BlendMode.Screen,
                    )
                }
            }

            drawImage(
                image = assets.vignette,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(assets.vignette.width, assets.vignette.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = 0.42f,
                filterQuality = FilterQuality.Low,
            )

            // Header/footer legibility without losing the forest edge.
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.22f),
                    0.22f to Color.Transparent,
                ),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    0.80f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.30f),
                ),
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
                    val target = if (camera.zoom < 0.68f) forestCenter else activePosition
                    camera = ForestCamera.centeredOn(target)
                        .copy(zoom = camera.zoom)
                        .clamp(bounds, viewport)
                },
            )
            SceneControl(
                icon = Icons.Outlined.Remove,
                description = stringResource(Res.string.forest_zoom_out),
                onClick = {
                    val zoomed = camera.zoomedBy(1f / 1.25f)
                    val target = if (zoomed.zoom < 0.55f) forestCenter else null
                    camera = (target?.let { ForestCamera.centeredOn(it).copy(zoom = zoomed.zoom) } ?: zoomed)
                        .clamp(bounds, viewport)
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

private fun activeTreeWidth(stage: ForestStage): Float = when (stage) {
    ForestStage.SEED -> 80f
    ForestStage.SPROUT -> 120f
    ForestStage.SAPLING -> 210f
    ForestStage.YOUNG -> 360f
    ForestStage.MATURE -> 420f
    ForestStage.COMPLETE -> 440f
}

private fun speciesTreeWidth(species: ForestSpecies): Float = when (species) {
    ForestSpecies.OAK -> 330f
    ForestSpecies.PINE -> 290f
    ForestSpecies.MAPLE -> 300f
    ForestSpecies.CHERRY -> 320f
    ForestSpecies.WILLOW -> 350f
}

private fun DrawScope.drawCover(
    image: ImageBitmap,
    width: Float,
    height: Float,
    offsetX: Float,
    offsetY: Float,
    alpha: Float,
    quality: FilterQuality,
    blendMode: BlendMode = BlendMode.SrcOver,
) {
    if (width <= 0f || height <= 0f) return
    val scale = maxOf(width / image.width, height / image.height)
    val dstW = image.width * scale
    val dstH = image.height * scale
    drawImage(
        image = image,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(image.width, image.height),
        dstOffset = IntOffset(
            ((width - dstW) / 2f + offsetX).roundToInt(),
            ((height - dstH) / 2f + offsetY).roundToInt(),
        ),
        dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
        alpha = alpha,
        blendMode = blendMode,
        filterQuality = quality,
    )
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
