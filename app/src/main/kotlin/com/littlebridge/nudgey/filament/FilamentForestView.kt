package com.littlebridge.nudgey.filament

import android.content.Context
import android.graphics.PixelFormat
import android.util.Log
import android.view.Choreographer
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.Surface
import android.view.SurfaceView
import com.google.android.filament.Camera
import com.google.android.filament.ColorGrading
import com.google.android.filament.Engine
import com.google.android.filament.Filament
import com.google.android.filament.EntityManager
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.Material
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.Skybox
import com.google.android.filament.SwapChain
import com.google.android.filament.View
import com.google.android.filament.Viewport
import com.google.android.filament.android.DisplayHelper
import com.google.android.filament.android.UiHelper
import com.google.android.filament.gltfio.AssetLoader
import com.google.android.filament.gltfio.FilamentAsset
import com.google.android.filament.gltfio.FilamentInstance
import com.google.android.filament.gltfio.ResourceLoader
import com.google.android.filament.gltfio.UbershaderProvider
import com.google.android.filament.utils.KTX1Loader
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Filament-backed 3D forest surface.
 *
 * Phase 1 keeps the lifecycle deliberately explicit: the engine is created when the
 * SurfaceView has a surface, renders on the Choreographer timeline, and is fully
 * released when the surface disappears or the Compose node leaves composition.
 *
 * Prototype assets only. Production art remains gated by the forest asset audit.
 */
class FilamentForestView(context: Context) : SurfaceView(context), UiHelper.RendererCallback,
    Choreographer.FrameCallback {

    private var engine: Engine? = null
    private var renderer: Renderer? = null
    private var scene: Scene? = null
    private var view: View? = null
    private var camera: Camera? = null
    private var cameraEntity = 0
    private var swapChain: SwapChain? = null
    private var ibl: IndirectLight? = null
    private var skybox: Skybox? = null
    private var iblCubemap: com.google.android.filament.Texture? = null
    private var colorGrading: ColorGrading? = null
    private var sunEntity = 0
    private var sunLightManager: LightManager? = null
    private var indirectLight: IndirectLight? = null
    private var cameraDistance = 28.0
    private var cameraAzimuth = 45.0
    private var cameraElevation = 37.0
    private var scaleDetector: ScaleGestureDetector? = null
    private var lastX = 0f
    private var lastY = 0f
    private var assetLoader: AssetLoader? = null
    private var materialProvider: UbershaderProvider? = null
    private var resourceLoader: ResourceLoader? = null
    private var terrainAsset: FilamentAsset? = null
    private var treeAsset: FilamentAsset? = null
    private var forestAsset: FilamentAsset? = null
    private var completedTreeCount = 0
    private var activeStageName = "YOUNG"
    private var loopActive = false
    private var nativeSurface: Surface? = null
    private var swapWidth = 0
    private var swapHeight = 0
    private var released = false
    private var widthPx = 1
    private var heightPx = 1
    private val uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK)
    private var displayHelper: DisplayHelper? = null

    init {
        holder.setFormat(PixelFormat.OPAQUE)
        setZOrderOnTop(false)
        keepScreenOn = true
        scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                zoomBy(1.0f / detector.scaleFactor.coerceAtLeast(0.01f))
                return true
            }
        })
        uiHelper.setRenderCallback(this)
        uiHelper.attachTo(this)
    }

    override fun onNativeWindowChanged(surface: Surface) {
        if (released) return
        nativeSurface = surface
        ensureScene()
        createSwapChainIfReady()
        if (!loopActive) {
            loopActive = true
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    private fun createSwapChainIfReady() {
        val engine = engine ?: return
        val surface = nativeSurface ?: return
        if (widthPx <= 1 || heightPx <= 1) return
        if (swapChain != null && swapWidth == widthPx && swapHeight == heightPx) return
        swapChain?.let { engine.destroySwapChain(it) }
        swapChain = null
        try {
            swapChain = engine.createSwapChain(surface)
            swapWidth = widthPx
            swapHeight = heightPx
        } catch (t: Throwable) {
            Log.e(TAG, "Could not create swap chain", t)
        }
    }

    override fun onDetachedFromSurface() {
        loopActive = false
        Choreographer.getInstance().removeFrameCallback(this)
        val engine = engine
        swapChain?.let { engine?.destroySwapChain(it) }
        swapChain = null
        nativeSurface = null
    }

    override fun onResized(width: Int, height: Int) {
        widthPx = width.coerceAtLeast(1)
        heightPx = height.coerceAtLeast(1)
        ensureScene()
        createSwapChainIfReady()
        updateViewport(widthPx, heightPx)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!loopActive || released) return
        val renderer = renderer
        val view = view
        val swapChain = swapChain
        if (renderer != null && view != null && swapChain != null) {
            try {
                val started = renderer.beginFrame(swapChain, frameTimeNanos)
                if (started) {
                    renderer.render(view)
                    renderer.endFrame()
                }

            } catch (t: Throwable) {
                Log.e(TAG, "Filament frame failed", t)
                loopActive = false
            }
        }
        if (loopActive) Choreographer.getInstance().postFrameCallback(this)
    }

    private fun updateCamera() {
        val camera = camera ?: return
        val targetX = 0.0
        val targetY = 3.0
        val targetZ = 0.0
        val az = Math.toRadians(cameraAzimuth)
        val el = Math.toRadians(cameraElevation)
        val x = targetX + Math.cos(az) * Math.cos(el) * cameraDistance
        val y = targetY + Math.sin(el) * cameraDistance
        val z = targetZ + Math.sin(az) * Math.cos(el) * cameraDistance
        camera.lookAt(x, y, z, targetX, targetY, targetZ, 0.0, 1.0, 0.0)
    }

    fun recenter() {
        cameraDistance = 28.0
        cameraAzimuth = 45.0
        cameraElevation = 37.0
        updateCamera()
    }

    fun zoomBy(factor: Float) {
        cameraDistance = (cameraDistance * factor).coerceIn(8.0, 30.0)
        updateCamera()
    }

    fun setLightingMode(mode: String) {
        val manager = sunLightManager ?: return
        when (mode) {
            "EVENING" -> {
                manager.setColor(sunEntity, 1.0f, 0.68f, 0.40f)
                manager.setIntensity(sunEntity, 75_000.0f)
                indirectLight?.intensity = 18_000.0f
            }
            "NIGHT" -> {
                manager.setColor(sunEntity, 0.55f, 0.68f, 0.85f)
                manager.setIntensity(sunEntity, 12_000.0f)
                indirectLight?.intensity = 5_000.0f
            }
            "MORNING" -> {
                manager.setColor(sunEntity, 1.0f, 0.86f, 0.64f)
                manager.setIntensity(sunEntity, 125_000.0f)
                indirectLight?.intensity = 34_000.0f
            }
            else -> {
                manager.setColor(sunEntity, 1.0f, 0.945f, 0.82f)
                manager.setIntensity(sunEntity, 100_000.0f)
                indirectLight?.intensity = 30_000.0f
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector?.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount == 1) {
                    val dx = event.x - lastX
                    val dy = event.y - lastY
                    cameraAzimuth = (cameraAzimuth + dx * 0.22).mod(360.0)
                    cameraElevation = (cameraElevation - dy * 0.18).coerceIn(22.0, 58.0)
                    lastX = event.x
                    lastY = event.y
                    updateCamera()
                }
            }
        }
        return true
    }

    fun configureForest(completedTrees: Int, activeStage: String) {
        completedTreeCount = completedTrees.coerceAtLeast(0)
        activeStageName = activeStage
    }

    fun release() {
        released = true
        loopActive = false
        Choreographer.getInstance().removeFrameCallback(this)
        uiHelper.detach()
        releaseRenderingResources()
    }

    private fun ensureScene() {
        if (engine != null) {
            return
        }
        try {
            Filament.init()
            System.loadLibrary("gltfio-jni")
            System.loadLibrary("filament-utils-jni")
            val engine = Engine.create()
            this.engine = engine
            val renderer = engine.createRenderer()
            displayHelper = DisplayHelper(context).also { it.attach(renderer, display) }
            renderer.clearOptions = Renderer.ClearOptions().apply {
                clear = true
                setClearColor(0.03, 0.16, 0.07, 1.0)
            }
            val scene = engine.createScene()
            val view = engine.createView()
            val cameraEntity = EntityManager.get().create()
            val camera = engine.createCamera(cameraEntity)
            this.renderer = renderer
            this.scene = scene
            this.view = view
            this.cameraEntity = cameraEntity
            this.camera = camera

            view.setScene(scene)
            view.setCamera(camera)
            view.isShadowingEnabled = true
            view.isPostProcessingEnabled = false
            view.isFrustumCullingEnabled = false
            view.setVisibleLayers(0xFF, 0xFF)
            view.shadowType = View.ShadowType.PCF
            view.renderQuality.hdrColorBuffer = View.QualityLevel.MEDIUM
            view.dynamicResolutionOptions = View.DynamicResolutionOptions().apply {
                enabled = true
                minScale = 0.60f
                maxScale = 1.0f
                sharpness = 0.9f
            }

            val grading = ColorGrading.Builder()
                .toneMapping(ColorGrading.ToneMapping.ACES)
                .build(engine)
            view.colorGrading = grading
            this.colorGrading = grading

            camera.setProjection(
                31.5,
                widthPx.toDouble() / heightPx.toDouble(),
                0.08,
                120.0,
                Camera.Fov.VERTICAL,
            )
            updateCamera()

            val sun = EntityManager.get().create()
            sunEntity = sun
            val shadowOptions = LightManager.ShadowOptions().apply {
                mapSize = 1024
                shadowCascades = 1
                constantBias = 0.0015f
                normalBias = 1.0f
                shadowFar = 35.0f
            }
            sunLightManager = engine.lightManager
            LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(1.0f, 0.945f, 0.82f)
                .intensity(100_000.0f)
                .direction(-0.45f, -1.0f, -0.35f)
                .castShadows(true)
                .shadowOptions(shadowOptions)
                .build(engine, sun)
            scene.addEntity(sun)

            loadEnvironment(engine, scene)
            loadModels(engine, scene)
            compileMaterials(engine, scene)
            engine.flushAndWait()
            updateViewport(widthPx, heightPx)
            val pos = DoubleArray(3)
            camera.getPosition(pos)
            Log.i(TAG, "camera ready: ${scene.renderableCount} renderables, ${scene.lightCount} lights")
            swapChain = engine.createSwapChain(holder.surface)
            Log.i(TAG, "Filament scene ready ${widthPx}x$heightPx")
        } catch (t: Throwable) {
            Log.e(TAG, "Could not initialize Filament", t)
            releaseRenderingResources()
        }
    }

    private fun loadEnvironment(engine: Engine, scene: Scene) {
        val iblBuffer = readAsset("forest3d/env/default_env_ibl.ktx")
        val iblBundle = KTX1Loader.createIndirectLight(engine, iblBuffer)
        iblBundle.indirectLight?.intensity = 30_000.0f
        iblCubemap = iblBundle.cubemap
        ibl = iblBundle.indirectLight
        indirectLight = iblBundle.indirectLight
        skybox = Skybox.Builder()
            .color(0.018f, 0.062f, 0.038f, 1.0f)
            .build(engine)
        scene.indirectLight = iblBundle.indirectLight
        scene.skybox = Skybox.Builder()
            .color(0.018f, 0.062f, 0.038f, 1.0f)
            .build(engine)
    }

    private fun loadModels(engine: Engine, scene: Scene) {
        val provider = UbershaderProvider(engine)
        val loader = AssetLoader(engine, provider, EntityManager.get())
        val resources = ResourceLoader(engine)
        materialProvider = provider
        assetLoader = loader
        resourceLoader = resources

        fun load(path: String, label: String): FilamentAsset? {
            val asset = loader.createAsset(readAsset(path))
            if (asset == null) {
                Log.e(TAG, "$label asset failed to load")
                return null
            }
            // gltfio only publishes ready renderables after its ResourceLoader has
            // decoded/uploaded images and buffers. Without this the material
            // instances exist but every textured renderable is silently skipped.
            resources.loadResources(asset)
            Log.i(TAG, "$label entities=${asset.entities.size} bbox=${asset.boundingBox.center.contentToString()}")
            scene.addEntities(asset.entities)
            configureShadows(engine, asset)
            asset.releaseSourceData()
            return asset
        }

        terrainAsset = load("forest3d/models/forest_terrain.glb", "Terrain")
        val stageIndex = when (activeStageName) {
            "SEED" -> 0
            "SPROUT" -> 1
            "SAPLING" -> 2
            "YOUNG" -> 3
            "MATURE" -> 4
            else -> 5
        }
        treeAsset = load("forest3d/models/oak_stage_$stageIndex.glb", "ActiveOak")
        treeAsset?.let { active ->
            val activeScale = when (activeStageName) {
                "SEED" -> 0.85f
                "SPROUT" -> 1.0f
                "SAPLING" -> 1.25f
                "YOUNG" -> 1.8f
                else -> 1.0f
            }
            val tm = engine.transformManager
            tm.setTransform(tm.getInstance(active.root), floatArrayOf(
                activeScale, 0f, 0f, 0f,
                0f, activeScale, 0f, 0f,
                0f, 0f, activeScale, 0f,
                0f, 0.05f, 0f, 1f,
            ))
        }

        if (completedTreeCount > 0) {
            val visibleCompleted = completedTreeCount.coerceAtMost(12)
            val instances = arrayOfNulls<FilamentInstance>(visibleCompleted)
            val mature = loader.createInstancedAsset(
                readAsset("forest3d/models/oak_stage_5.glb"),
                instances,
            )
            if (mature != null) {
                resources.loadResources(mature)
                val transforms = engine.transformManager
                instances.forEachIndexed { index, instance ->
                    if (instance == null) return@forEachIndexed
                    scene.addEntities(instance.entities)
                    configureShadowsForEntities(engine, instance.entities, cast = false)
                    var angle = index * 2.3999632
                    // The camera sits on the +X/+Z diagonal. Keep the front wedge
                    // open so the active tree is not hidden by a foreground canopy.
                    if (angle % (Math.PI * 2) in 0.25..1.85) angle += Math.PI
                    val radius = 7.2 + 0.86 * kotlin.math.sqrt(index + 0.6)
                    val x = (kotlin.math.cos(angle) * radius * 1.08).toFloat()
                    val z = (kotlin.math.sin(angle) * radius * 0.94).toFloat()
                    val scale = (0.82 + ((index * 19) % 25) / 100.0).toFloat()
                    val yaw = (angle * 0.7).toFloat()
                    val c = kotlin.math.cos(yaw) * scale
                    val s = kotlin.math.sin(yaw) * scale
                    val matrix = floatArrayOf(
                        c, 0f, -s, 0f,
                        0f, scale, 0f, 0f,
                        s, 0f, c, 0f,
                        x, 0.1f, z, 1f,
                    )
                    transforms.setTransform(transforms.getInstance(instance.root), matrix)
                }
                forestAsset = mature
                mature.releaseSourceData()
                Log.i(TAG, "Placed $visibleCompleted completed oak instances")
            }
        }
    }

    private fun compileMaterials(engine: Engine, scene: Scene) {
        val renderables = engine.renderableManager
        val entities = engine.entityManager
        val materials = mutableSetOf<Material>()
        scene.forEach { entity ->
            if (entities.isAlive(entity) && renderables.hasComponent(entity)) {
                val instance = renderables.getInstance(entity)
                val primitives = renderables.getPrimitiveCount(instance)
                for (i in 0 until primitives) {
                    renderables.getMaterialInstanceAt(instance, i)?.material?.let { materials.add(it) }
                }
            }
        }
        materials.forEach { material ->
            material.compile(
                Material.CompilerPriorityQueue.HIGH,
                Material.UserVariantFilterBit.ALL,
                null,
                null,
            )
        }
        engine.flush()
        Log.i(TAG, "Compiled ${materials.size} material variant sets")
    }

    private fun configureShadows(engine: Engine, asset: FilamentAsset) {
        configureShadowsForEntities(engine, asset.renderableEntities)
    }

    private fun configureShadowsForEntities(engine: Engine, entities: IntArray, cast: Boolean = true) {
        val manager = engine.renderableManager
        entities.forEach { entity ->
            val instance = manager.getInstance(entity)
            if (instance != 0) {
                manager.setCastShadows(instance, cast)
                manager.setReceiveShadows(instance, true)
                manager.setPriority(instance, 7)
                manager.setCulling(instance, false)
            }
        }
    }

    private fun updateViewport(width: Int, height: Int) {
        val view = view ?: return
        val camera = camera ?: return
        view.viewport = Viewport(0, 0, width, height)
        camera.setProjection(
            31.5,
            width.toDouble() / height.toDouble(),
            0.08,
            120.0,
            Camera.Fov.VERTICAL,
        )
    }

    private fun readAsset(path: String): ByteBuffer {
        val bytes = context.assets.open(path).use { it.readBytes() }
        return ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).apply {
            put(bytes)
            flip()
        }
    }

    private fun releaseRenderingResources() {
        val engine = engine ?: return
        try {
            val loader = assetLoader
            terrainAsset?.let { loader?.destroyAsset(it) }
            treeAsset?.let { loader?.destroyAsset(it) }
            forestAsset?.let { loader?.destroyAsset(it) }
            terrainAsset = null
            treeAsset = null
            forestAsset = null
            loader?.destroy()
            assetLoader = null
            materialProvider?.destroy()
            materialProvider = null
            resourceLoader?.destroy()
            resourceLoader = null
            swapChain?.let { engine.destroySwapChain(it) }
            swapChain = null
            engine.destroyEntity(cameraEntity)
            cameraEntity = 0
            camera = null
            colorGrading?.let { engine.destroyColorGrading(it) }
            colorGrading = null
            skybox?.let { engine.destroySkybox(it) }
            skybox = null
            ibl?.let { engine.destroyIndirectLight(it) }
            ibl = null
            indirectLight = null
            sunLightManager = null
            sunEntity = 0
            iblCubemap?.let { engine.destroyTexture(it) }
            iblCubemap = null
            view?.let { engine.destroyView(it) }
            view = null
            renderer?.let { engine.destroyRenderer(it) }
            renderer = null
            scene?.let { engine.destroyScene(it) }
            scene = null
            engine.destroy()
        } catch (t: Throwable) {
            Log.e(TAG, "Filament release failed", t)
        } finally {
            this.engine = null
        }
    }

    private companion object {
        const val TAG = "FilamentForest"
    }
}
