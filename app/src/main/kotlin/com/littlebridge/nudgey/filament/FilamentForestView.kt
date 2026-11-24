package com.littlebridge.nudgey.filament

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import com.google.android.filament.MaterialInstance
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.Skybox
import com.google.android.filament.SwapChain
import com.google.android.filament.Texture
import com.google.android.filament.TextureSampler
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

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
    private var skyboxTexture: com.google.android.filament.Texture? = null
    private var nightIbl: IndirectLight? = null
    private var nightSkybox: Skybox? = null
    private var nightIblCubemap: com.google.android.filament.Texture? = null
    private var nightSkyboxTexture: com.google.android.filament.Texture? = null
    private var usingNightEnvironment = false
    private var autoSun = true
    private var dayCycleStartNanos = 0L
    private var lastSunUpdateNanos = 0L
    private var lightingMode = "AUTO"
    private var colorGrading: ColorGrading? = null
    private var sunEntity = 0
    private var fillEntity = 0
    private var sunLightManager: LightManager? = null
    private var indirectLight: IndirectLight? = null
    private var cameraDistance = 30.0
    private var cameraAzimuth = 45.0
    private var cameraElevation = 14.0
    private var scaleDetector: ScaleGestureDetector? = null
    private var lastX = 0f
    private var lastY = 0f
    private var assetLoader: AssetLoader? = null
    private var materialProvider: UbershaderProvider? = null
    private var resourceLoader: ResourceLoader? = null
    private var terrainAsset: FilamentAsset? = null
    private var undergrowthAsset: FilamentAsset? = null
    private var distantForestAsset: FilamentAsset? = null
    private var waterAsset: FilamentAsset? = null
    private var waterMaterial: Material? = null
    private var waterInstance: MaterialInstance? = null
    private var waterNormalTexture: Texture? = null
    private var activeRingAsset: FilamentAsset? = null
    private var fallingLeafAsset: FilamentAsset? = null
    private var fallingLeafMaterial: Material? = null
    private var fallingLeafInstance: MaterialInstance? = null
    private var fallingLeafTexture: Texture? = null
    private val petalInstances = arrayOfNulls<FilamentInstance>(24)
    private val petalParticles = mutableListOf<PetalParticle>()
    private var butterflyAsset: FilamentAsset? = null
    private val butterflyInstances = arrayOfNulls<FilamentInstance>(6)
    private val butterflyParticles = mutableListOf<ButterflyParticle>()
    private var leafMaterial: Material? = null
    private val leafTextures = mutableMapOf<String, Texture>()
    private val leafMaterialInstances = mutableMapOf<String, MaterialInstance>()
    private val windTrees = mutableListOf<WindTree>()
    private var activeTreeAsset: FilamentAsset? = null
    private var heroTreeAsset: FilamentAsset? = null
    private var ultraOakAsset: FilamentAsset? = null
    private var ultraOakLeafInstance: MaterialInstance? = null
    private var ultraOakLeafTexture: Texture? = null
    private var heroPetalMaterial: Material? = null
    private val heroPetalInstances = mutableMapOf<String, MaterialInstance>()
    private val forestAssets = mutableListOf<FilamentAsset>()
    private var forestSpecs: List<ForestTreeSpec> = emptyList()
    private var forestContentLoaded = false
    private var forestReloadPending = false
    private var activeStageName = "YOUNG"
    private var activeSpeciesId = "oak"
    private var loopActive = false
    private var nativeSurface: Surface? = null
    private var swapWidth = 0
    private var swapHeight = 0
    private var released = false
    private var widthPx = 1
    private var heightPx = 1
    private val uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK)
    private var displayHelper: DisplayHelper? = null
    private var fpsWindowStartNanos = 0L
    private var fpsFrames = 0
    private var lastFps = 0f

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
                if (forestReloadPending) {
                    forestReloadPending = false
                    reloadForestContent()
                }
                updateAutoSun(frameTimeNanos)
                updateWind(frameTimeNanos)
                updatePetals(frameTimeNanos)
                updateButterflies(frameTimeNanos)
                heroTreeAsset?.instance?.animator?.applyAnimation(
                    0,
                    (frameTimeNanos / 1_000_000_000.0f) % 12.0f,
                )
                ultraOakAsset?.instance?.animator?.applyAnimation(
                    0,
                    (frameTimeNanos / 1_000_000_000.0f) % 12.0f,
                )
                ultraOakLeafInstance?.setParameter("time", frameTimeNanos / 1_000_000_000.0f)
                waterInstance?.setParameter("time", frameTimeNanos / 1_000_000_000.0f)
                leafMaterialInstances.values.forEach {
                    it.setParameter("time", frameTimeNanos / 1_000_000_000.0f)
                }
                val started = renderer.beginFrame(swapChain, frameTimeNanos)
                if (started) {
                    renderer.render(view)
                    renderer.endFrame()
                    trackFrameRate(frameTimeNanos)
                }

            } catch (t: Throwable) {
                Log.e(TAG, "Filament frame failed", t)
                loopActive = false
            }
        }
        if (loopActive) Choreographer.getInstance().postFrameCallback(this)
    }

    private fun updateWind(nowNanos: Long) {
        val engine = engine ?: return
        if (windTrees.isEmpty()) return
        val seconds = nowNanos / 1_000_000_000.0f
        val transforms = engine.transformManager
        val gust = 0.72f + 0.28f * sin(seconds * 0.18f + 1.1f)
        windTrees.forEach { tree ->
            val yaw = sin(seconds * 0.72f + tree.phase) * 0.014f * tree.amplitude * gust
            val c = cos(yaw)
            val s = sin(yaw)
            val m = tree.baseMatrix.copyOf()
            val b0 = tree.baseMatrix[0]
            val b2 = tree.baseMatrix[2]
            val b8 = tree.baseMatrix[8]
            val b10 = tree.baseMatrix[10]
            m[0] = c * b0 - s * b8
            m[2] = c * b2 - s * b10
            m[8] = s * b0 + c * b8
            m[10] = s * b2 + c * b10
            m[12] = tree.baseMatrix[12] + sin(seconds * 0.53f + tree.phase * 1.7f) * 0.030f * tree.amplitude * gust
            m[14] = tree.baseMatrix[14] + cos(seconds * 0.47f + tree.phase * 1.3f) * 0.020f * tree.amplitude * gust
            transforms.setTransform(transforms.getInstance(tree.rootEntity), m)
        }
    }

    private fun trackFrameRate(nowNanos: Long) {
        if (fpsWindowStartNanos == 0L) {
            fpsWindowStartNanos = nowNanos
            return
        }
        fpsFrames++
        val elapsed = nowNanos - fpsWindowStartNanos
        if (elapsed >= 2_000_000_000L) {
            lastFps = fpsFrames * 1_000_000_000f / elapsed
            fpsFrames = 0
            fpsWindowStartNanos = nowNanos
            val scale = view?.getLastDynamicResolutionScale(FloatArray(2))?.get(0) ?: -1f
            val history = Array(4) { Renderer.FrameInfo() }
            val count = renderer?.getFrameInfoHistory(history) ?: 0
            val gpuMs = if (count > 0) history[0].gpuFrameDuration / 1_000_000.0 else -1.0
            val intervalMs = if (count > 0) history[0].displayPresentInterval / 1_000_000.0 else -1.0
            Log.i(TAG, "fps=${"%.1f".format(lastFps)} scale=${"%.2f".format(scale)} gpuMs=${"%.2f".format(gpuMs)} intervalMs=${"%.2f".format(intervalMs)} renderables=${scene?.renderableCount ?: 0}")
        }
    }

    private fun updateCamera() {
        val camera = camera ?: return
        val targetX = 0.0
        val targetY = 2.4
        val targetZ = 0.0
        val az = Math.toRadians(cameraAzimuth)
        val el = Math.toRadians(cameraElevation)
        val x = targetX + Math.cos(az) * Math.cos(el) * cameraDistance
        val y = targetY + Math.sin(el) * cameraDistance
        val z = targetZ + Math.sin(az) * Math.cos(el) * cameraDistance
        camera.lookAt(x, y, z, targetX, targetY, targetZ, 0.0, 1.0, 0.0)
    }

    fun recenter() {
        cameraDistance = 30.0
        cameraAzimuth = 45.0
        cameraElevation = 14.0
        updateCamera()
    }

    fun zoomBy(factor: Float) {
        cameraDistance = (cameraDistance * factor).coerceIn(11.0, 60.0)
        updateCamera()
    }

    fun setLightingMode(mode: String) {
        lightingMode = mode
        if (mode == "AUTO") {
            autoSun = true
            dayCycleStartNanos = 0L
            lastSunUpdateNanos = 0L
            return
        }
        autoSun = false
        val manager = sunLightManager ?: return
        when (mode) {
            "EVENING" -> {
                useNightEnvironment(false)
                manager.setColor(sunEntity, 1.0f, 0.62f, 0.34f)
                manager.setIntensity(sunEntity, 75_000.0f)
                manager.setDirection(sunEntity, -0.80f, -0.55f, -0.40f)
                ibl?.intensity = 18_000.0f
            }
            "NIGHT" -> {
                useNightEnvironment(true)
                manager.setColor(sunEntity, 0.48f, 0.62f, 0.92f)
                manager.setIntensity(sunEntity, 8_000.0f)
                manager.setDirection(sunEntity, -0.30f, -0.80f, -0.42f)
                nightIbl?.intensity = 5_000.0f
            }
            "MORNING" -> {
                useNightEnvironment(false)
                manager.setColor(sunEntity, 1.0f, 0.83f, 0.60f)
                manager.setIntensity(sunEntity, 120_000.0f)
                manager.setDirection(sunEntity, -0.70f, -0.80f, -0.25f)
                ibl?.intensity = 34_000.0f
            }
            else -> {
                useNightEnvironment(false)
                manager.setColor(sunEntity, 1.0f, 0.945f, 0.82f)
                manager.setIntensity(sunEntity, 132_000.0f)
                manager.setDirection(sunEntity, -0.45f, -1.0f, -0.35f)
                ibl?.intensity = 52_000.0f
            }
        }
    }

    private fun useNightEnvironment(night: Boolean) {
        if (usingNightEnvironment == night) return
        val scene = scene ?: return
        scene.skybox = if (night) nightSkybox else skybox
        scene.indirectLight = if (night) nightIbl else ibl
        usingNightEnvironment = night
        view?.fogOptions = (view?.fogOptions ?: View.FogOptions()).apply {
            color = if (night) {
                floatArrayOf(0.025f, 0.040f, 0.070f)
            } else {
                floatArrayOf(0.58f, 0.66f, 0.60f)
            }
        }
    }

    private fun updateAutoSun(nowNanos: Long) {
        if (!autoSun) return
        val manager = sunLightManager ?: return
        if (dayCycleStartNanos == 0L) {
            dayCycleStartNanos = nowNanos
        }
        if (nowNanos - lastSunUpdateNanos < 100_000_000L) return
        lastSunUpdateNanos = nowNanos
        val seconds = (nowNanos - dayCycleStartNanos) / 1_000_000_000.0f
        val hour = (9.0f + seconds / 180.0f * 24.0f) % 24.0f
        val dayFraction = ((hour - 6.0f) / 13.0f).coerceIn(0.0f, 1.0f)
        val elevation = if (hour in 6.0f..19.0f) sin(dayFraction * Math.PI.toFloat()) else -0.25f
        val night = elevation <= 0.02f
        useNightEnvironment(night)
        if (night) {
            manager.setColor(sunEntity, 0.42f, 0.56f, 0.88f)
            manager.setIntensity(sunEntity, 7_500.0f)
            manager.setDirection(sunEntity, -0.30f, -0.78f, -0.42f)
            nightIbl?.intensity = 5_500.0f
        } else {
            val azimuth = dayFraction * Math.PI.toFloat()
            val elevationAngle = elevation * (Math.PI.toFloat() / 2.0f)
            val cosEl = cos(elevationAngle)
            val sx = cos(azimuth) * cosEl
            val sy = sin(elevationAngle)
            val sz = sin(azimuth) * cosEl
            manager.setDirection(sunEntity, -sx, -sy, -sz)
            val warm = (1.0f - (elevation / 0.35f)).coerceIn(0.0f, 1.0f)
            manager.setColor(
                sunEntity,
                1.0f,
                0.95f - 0.32f * warm,
                0.82f - 0.52f * warm,
            )
            manager.setIntensity(sunEntity, 15_000.0f + 120_000.0f * elevation)
            ibl?.intensity = 12_000.0f + 42_000.0f * elevation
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

    fun configureForest(trees: List<ForestTreeSpec>, activeStage: String, activeSpecies: String) {
        val species = activeSpecies.lowercase()
        if (trees == forestSpecs && activeStage == activeStageName && species == activeSpeciesId) return
        forestSpecs = trees
        activeStageName = activeStage
        activeSpeciesId = species
        if (forestContentLoaded) forestReloadPending = true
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
            view.isShadowingEnabled = false
            view.isPostProcessingEnabled = false
            // MSAA multiplies the cost of alpha-tested foliage, the dominant
            // fill-rate expense on mobile. FXAA keeps silhouettes readable at a
            // fraction of the bandwidth.
            view.multiSampleAntiAliasingOptions.enabled = false
            view.antiAliasing = View.AntiAliasing.NONE
            view.isFrustumCullingEnabled = true
            view.setVisibleLayers(0xFF, 0xFF)
            view.shadowType = View.ShadowType.PCF
            view.renderQuality.hdrColorBuffer = View.QualityLevel.MEDIUM
            view.dynamicResolutionOptions = View.DynamicResolutionOptions().apply {
                enabled = true
                minScale = 0.45f
                maxScale = 1.0f
                sharpness = 0.9f
            }
            view.fogOptions = View.FogOptions().apply {
                enabled = true
                distance = 18.0f
                cutOffDistance = 96.0f
                maximumOpacity = 0.72f
                height = 0.0f
                heightFalloff = 0.0f
                density = 0.014f
                color = floatArrayOf(0.58f, 0.66f, 0.60f)
                inScatteringStart = 0.0f
                inScatteringSize = 0.0f
                fogColorFromIbl = false
            }
            view.ambientOcclusionOptions = View.AmbientOcclusionOptions().apply {
                enabled = false
            }

            val grading = ColorGrading.Builder()
                .toneMapping(ColorGrading.ToneMapping.ACES)
                .exposure(1.08f)
                .contrast(1.07f)
                .saturation(0.92f)
                .vibrance(0.04f)
                .whiteBalance(6500.0f, 0.0f)
                .build(engine)
            view.colorGrading = grading
            this.colorGrading = grading

            camera.setProjection(
                50.0,
                widthPx.toDouble() / heightPx.toDouble(),
                0.08,
                160.0,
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
                shadowFar = 26.0f
            }
            sunLightManager = engine.lightManager
            LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(1.0f, 0.945f, 0.82f)
                .intensity(132_000.0f)
                .direction(-0.45f, -1.0f, -0.35f)
                .castShadows(false)
                .shadowOptions(shadowOptions)
                .build(engine, sun)
            scene.addEntity(sun)

            val fill = EntityManager.get().create()
            fillEntity = fill
            LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(0.58f, 0.72f, 0.86f)
                .intensity(22_000.0f)
                .direction(0.65f, -0.35f, 0.55f)
                .castShadows(false)
                .build(engine, fill)
            // fill light temporarily disabled for profiling

            loadEnvironment(engine, scene)
            setLightingMode(lightingMode)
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
        val iblBuffer = readAsset("forest3d/env/forest_ibl.ktx")
        val iblBundle = KTX1Loader.createIndirectLight(engine, iblBuffer)
        iblBundle.indirectLight?.intensity = 52_000.0f
        iblCubemap = iblBundle.cubemap
        ibl = iblBundle.indirectLight
        indirectLight = iblBundle.indirectLight
        scene.indirectLight = iblBundle.indirectLight

        val skyBuffer = readAsset("forest3d/env/forest_skybox.ktx")
        val skyBundle = KTX1Loader.createSkybox(engine, skyBuffer)
        skyboxTexture = skyBundle.cubemap
        skybox = skyBundle.skybox
        scene.skybox = skyBundle.skybox

        val nightIblBuffer = readAsset("forest3d/env/forest_night_ibl.ktx")
        val nightIblBundle = KTX1Loader.createIndirectLight(engine, nightIblBuffer)
        nightIblBundle.indirectLight?.intensity = 5_000.0f
        nightIblCubemap = nightIblBundle.cubemap
        nightIbl = nightIblBundle.indirectLight

        val nightSkyBuffer = readAsset("forest3d/env/forest_night_skybox.ktx")
        val nightSkyBundle = KTX1Loader.createSkybox(engine, nightSkyBuffer)
        nightSkyboxTexture = nightSkyBundle.cubemap
        nightSkybox = nightSkyBundle.skybox
        usingNightEnvironment = false
    }

    private fun loadModels(engine: Engine, scene: Scene) {
        val provider = UbershaderProvider(engine)
        val loader = AssetLoader(engine, provider, EntityManager.get())
        val resources = ResourceLoader(engine)
        materialProvider = provider
        assetLoader = loader
        resourceLoader = resources
        loadLeafShader(engine)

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
        terrainAsset?.let { configureShadowsForEntities(engine, it.renderableEntities, cast = false) }

        undergrowthAsset = load("forest3d/models/forest_undergrowth.glb", "Undergrowth")
        undergrowthAsset?.let { configureShadowsForEntities(engine, it.renderableEntities, cast = false) }

        distantForestAsset = load("forest3d/models/forest_distant.glb", "DistantForest")
        distantForestAsset?.let { configureShadowsForEntities(engine, it.renderableEntities, cast = false) }

        // ground detail disabled: the prototype decal material is not shipping quality

        // Distant canopy backdrop disabled: the prototype blob silhouettes do
        // not meet the visual bar. The real-tree ring carries distance for now.
        waterAsset = load("forest3d/models/forest_water.glb", "Water")
        waterAsset?.let {
            configureShadowsForEntities(engine, it.renderableEntities, cast = false)
            applyWaterMaterial(engine, it)
        }

        activeRingAsset = load("forest3d/models/forest_active_ring.glb", "ActiveRing")
        activeRingAsset?.let {
            configureShadowsForEntities(engine, it.renderableEntities, cast = false)
            val tm = engine.transformManager
            tm.setTransform(tm.getInstance(it.root), floatArrayOf(
                1f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f,
                0f, 0f, 1f, 0f,
                0f, terrainHeight(0f, 0f), 0f, 1f,
            ))
        }

        loadPetalSystem(engine, scene, loader, resources)
        loadButterflies(engine, scene, loader, resources)

        loadForestContent(engine, scene)
    }

    /**
     * Loads the active tree plus one instanced mature asset per completed
     * species. Completed trees are placed on a stable golden-angle spiral, so
     * adding a tree never moves an existing one.
     */
    private fun loadForestContent(engine: Engine, scene: Scene) {
        val loader = assetLoader ?: return
        val resources = resourceLoader ?: return
        val stageIndex = stageIndex(activeStageName)
        val activeSpecies = forestSpecs.firstOrNull { it.active }?.species ?: activeSpeciesId
        activeTreeAsset = loadTree(
            engine,
            scene,
            loader,
            resources,
            activeSpecies,
            stageIndex,
            active = true,
        )
        activeTreeAsset?.let { active ->
            val base = floatArrayOf(
                1f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f,
                0f, 0f, 1f, 0f,
                0f, terrainHeight(0f, 0f) + 0.05f, 0f, 1f,
            )
            val tm = engine.transformManager
            tm.setTransform(tm.getInstance(active.root), base)
            windTrees += WindTree(active.root, base, 0.0f, 1.15f)
        }

        val completed = forestSpecs.filterNot { it.active }
        val heroTree = completed.firstOrNull { it.species.equals("cherry", ignoreCase = true) }
        if (heroTree != null) {
            heroTreeAsset = loadHeroTree(engine, scene, loader, resources, heroTree.index)
        }
        // Ultra showcase tree: 436k triangles / 806 meshes. Keep this behind a
        // quality tier before public release.
        val ultraOak = completed
            .filter { it.species.equals("oak", ignoreCase = true) }
            .minByOrNull { tree ->
                val p = placementPosition(tree.index, "oak")
                val angle = atan2(p[1], p[0])
                var delta = angle - (Math.PI / 4.0).toFloat()
                while (delta > Math.PI) delta -= (Math.PI * 2).toFloat()
                while (delta < -Math.PI) delta += (Math.PI * 2).toFloat()
                kotlin.math.abs(delta)
            }
        if (ultraOak != null) {
            ultraOakAsset = loadUltraOak(engine, scene, loader, resources, ultraOak.index)
        }
        val instanced = completed.filterNot {
            (heroTree != null && it.index == heroTree.index) ||
                (ultraOak != null && it.index == ultraOak.index)
        }
        val bySpecies = instanced.groupBy { it.species }
        bySpecies.forEach { (species, trees) ->
            val instances = arrayOfNulls<FilamentInstance>(trees.size)
            val model = "forest3d/models/${species.lowercase()}_stage_5_lod.glb"
            val asset = runCatching {
                loader.createInstancedAsset(readAsset(model), instances)
            }.getOrNull()
            if (asset == null) {
                Log.e(TAG, "Could not load instanced $species forest asset")
                return@forEach
            }
            resources.loadResources(asset)
            scene.addEntities(asset.entities)
            instances.forEachIndexed { speciesIndex, instance ->
                if (instance == null) return@forEachIndexed
                if (instance.root != asset.root) scene.addEntities(instance.entities)
                val tree = trees[speciesIndex]
                applyLeafMaterial(engine, instance.entities, species)
                configureShadowsForEntities(engine, instance.entities, cast = false)
                val matrix = placementMatrix(tree.index, tree.species)
                engine.transformManager.setTransform(
                    engine.transformManager.getInstance(instance.root),
                    matrix,
                )
                val amplitude = when (tree.species.lowercase()) {
                    "birch" -> 1.35f
                    "cherry" -> 1.15f
                    "maple" -> 1.05f
                    "pine" -> 0.62f
                    else -> 0.82f
                }
                windTrees += WindTree(instance.root, matrix, tree.index * 0.73f, amplitude)
            }
            asset.releaseSourceData()
            forestAssets += asset
            Log.i(TAG, "Placed ${trees.size} completed $species instances")
        }

        // contact shadows disabled for draw-call profiling
        forestContentLoaded = true
        Log.i(TAG, "Forest content: active=$activeSpecies stage=$stageIndex completed=${completed.size}")
    }

    private fun loadTree(
        engine: Engine,
        scene: Scene,
        loader: AssetLoader,
        resources: ResourceLoader,
        species: String,
        stage: Int,
        active: Boolean,
    ): FilamentAsset? {
        val model = "forest3d/models/${species.lowercase()}_stage_$stage.glb"
        return try {
            val asset = loader.createAsset(readAsset(model)) ?: return null
            resources.loadResources(asset)
            scene.addEntities(asset.entities)
            configureShadowsForEntities(engine, asset.renderableEntities, cast = active)
            if (active) {
                applyLeafMaterial(engine, asset.renderableEntities, species)
            }
            if (active) {
                asset.entities.forEach { entity ->
                    Log.i(TAG, "entity $entity name=${asset.getName(entity)}")
                }
            }
            asset.releaseSourceData()
            Log.i(TAG, "Loaded $model (${asset.entities.size} entities)")
            asset
        } catch (t: Throwable) {
            Log.e(TAG, "Could not load $model", t)
            null
        }
    }

    private fun loadPetalSystem(engine: Engine, scene: Scene, loader: AssetLoader, resources: ResourceLoader) {
        if (fallingLeafMaterial == null) {
            val payload = readAsset("forest3d/materials/forest_falling_leaf.filamat")
            fallingLeafMaterial = Material.Builder().payload(payload).build(engine)
        }
        val material = fallingLeafMaterial ?: return
        if (fallingLeafTexture == null) {
            fallingLeafTexture = createTexture(engine, "forest3d/textures/forest_petal.png")
        }
        if (fallingLeafInstance == null) {
            fallingLeafInstance = material.createInstance().apply {
                setParameter(
                    "baseColorMap",
                    fallingLeafTexture,
                    TextureSampler(
                        TextureSampler.MinFilter.LINEAR_MIPMAP_LINEAR,
                        TextureSampler.MagFilter.LINEAR,
                        TextureSampler.WrapMode.CLAMP_TO_EDGE,
                    ),
                )
                setParameter("time", 0.0f)
                setParameter("speed", 0.05f)
                setParameter("drift", 0.8f)
            }
        }
        val mi = fallingLeafInstance ?: return
        val asset = runCatching {
            loader.createInstancedAsset(readAsset("forest3d/models/forest_petal.glb"), petalInstances)
        }.getOrNull() ?: return
        resources.loadResources(asset)
        scene.addEntities(asset.entities)
        val manager = engine.renderableManager
        val transforms = engine.transformManager
        val rng = java.util.Random(991L)
        petalParticles.clear()
        petalInstances.forEachIndexed { index, instance ->
            if (instance == null) return@forEachIndexed
            if (instance.root != asset.root) scene.addEntities(instance.entities)
            instance.entities.forEach { entity ->
                if (!manager.hasComponent(entity)) return@forEach
                val renderable = manager.getInstance(entity)
                for (primitive in 0 until manager.getPrimitiveCount(renderable)) {
                    manager.setMaterialInstanceAt(renderable, primitive, mi)
                }
            }
            configureShadowsForEntities(engine, instance.entities, cast = false)
            val angle = rng.nextDouble() * Math.PI * 2.0
            val radius = 2.0 + rng.nextDouble() * 13.0
            val particle = PetalParticle(
                startX = (cos(angle) * radius).toFloat(),
                startY = 4.2f + rng.nextFloat() * 5.4f,
                startZ = (sin(angle) * radius).toFloat(),
                phase = rng.nextFloat(),
                speed = 0.035f + rng.nextFloat() * 0.035f,
                drift = 0.4f + rng.nextFloat() * 0.7f,
                scale = 0.7f + rng.nextFloat() * 0.8f,
                spin = 0.7f + rng.nextFloat() * 1.6f,
            )
            petalParticles += particle
            transforms.setTransform(transforms.getInstance(instance.root), petalMatrix(particle, 0.0f))
        }
        fallingLeafAsset = asset
        fallingLeafAsset?.releaseSourceData()
        Log.i(TAG, "Petal system: ${petalParticles.size} falling petals")
    }

    private fun updatePetals(nowNanos: Long) {
        val engine = engine ?: return
        if (petalParticles.isEmpty()) return
        val transforms = engine.transformManager
        val seconds = nowNanos / 1_000_000_000.0f
        petalInstances.forEachIndexed { index, instance ->
            if (instance == null || index >= petalParticles.size) return@forEachIndexed
            val particle = petalParticles[index]
            transforms.setTransform(
                transforms.getInstance(instance.root),
                petalMatrix(particle, seconds),
            )
        }
    }

    private fun petalMatrix(particle: PetalParticle, seconds: Float): FloatArray {
        val speed = particle.speed
        val cycle = ((seconds * speed + particle.phase) % 1.0f + 1.0f) % 1.0f
        val x = particle.startX + sin(seconds * 0.8f + particle.phase * 11.0f) * particle.drift
        val y = particle.startY - cycle * (particle.startY - 0.15f)
        val z = particle.startZ + cos(seconds * 0.63f + particle.phase * 8.0f) * particle.drift * 0.75f
        val yaw = seconds * particle.spin + particle.phase * 6.283f
        val pitch = sin(seconds * 1.1f + particle.phase * 9.0f) * 0.65f
        val cy = cos(yaw)
        val sy = sin(yaw)
        val cp = cos(pitch)
        val sp = sin(pitch)
        val sc = particle.scale
        return floatArrayOf(
            cy * sc, 0f, -sy * cp * sc, 0f,
            sy * sp * sc, cp * sc, cy * sp * sc, 0f,
            sy * cp * sc, -sp * sc, cy * cp * sc, 0f,
            x, y, z, 1f,
        )
    }

    private fun applyWaterMaterial(engine: Engine, asset: FilamentAsset) {
        if (waterMaterial == null) {
            val payload = readAsset("forest3d/materials/forest_water.filamat")
            waterMaterial = Material.Builder().payload(payload).build(engine)
        }
        val material = waterMaterial ?: return
        if (waterInstance == null) {
            if (waterNormalTexture == null) {
                waterNormalTexture = createTexture(engine, "forest3d/textures/forest_water_normal.png", srgb = false)
            }
            waterInstance = material.createInstance().apply {
                setParameter(
                    "normalMap",
                    waterNormalTexture,
                    TextureSampler(
                        TextureSampler.MinFilter.LINEAR_MIPMAP_LINEAR,
                        TextureSampler.MagFilter.LINEAR,
                        TextureSampler.WrapMode.REPEAT,
                    ),
                )
                setParameter("time", 0.0f)
                setParameter("shallowColor", 0.16f, 0.30f, 0.27f)
                setParameter("deepColor", 0.025f, 0.075f, 0.075f)
            }
        }
        val mi = waterInstance ?: return
        val manager = engine.renderableManager
        asset.renderableEntities.forEach { entity ->
            if (!manager.hasComponent(entity)) return@forEach
            val name = asset.getName(entity)?.lowercase().orEmpty()
            if ("water" !in name) return@forEach
            val renderable = manager.getInstance(entity)
            for (primitive in 0 until manager.getPrimitiveCount(renderable)) {
                manager.setMaterialInstanceAt(renderable, primitive, mi)
            }
        }
    }

    private fun loadLeafShader(engine: Engine) {
        if (leafMaterial != null) return
        try {
            val payload = readAsset("forest3d/materials/forest_leaf.filamat")
            leafMaterial = Material.Builder().payload(payload).build(engine)
        } catch (t: Throwable) {
            Log.e(TAG, "Could not load custom leaf material", t)
        }
    }

    private fun applyLeafMaterial(engine: Engine, entities: IntArray, species: String) {
        val material = leafMaterial ?: return
        val mi = leafMaterialInstances.getOrPut(species.lowercase()) {
            createLeafMaterialInstance(engine, material, species.lowercase())
        }
        val manager = engine.renderableManager
        entities.forEach { entity ->
            if (!manager.hasComponent(entity)) return@forEach
            val renderable = manager.getInstance(entity)
            val primitives = manager.getPrimitiveCount(renderable)
            for (primitive in 0 until primitives) {
                val current = manager.getMaterialInstanceAt(renderable, primitive) ?: continue
                if (current.material.blendingMode == Material.BlendingMode.MASKED) {
                    manager.setMaterialInstanceAt(renderable, primitive, mi)
                }
            }
        }
    }

    private fun createLeafMaterialInstance(
        engine: Engine,
        material: Material,
        species: String,
    ): MaterialInstance {
        val mi = material.createInstance()
        val texture = createLeafTexture(engine, species)
        val sampler = TextureSampler(
            TextureSampler.MinFilter.LINEAR_MIPMAP_LINEAR,
            TextureSampler.MagFilter.LINEAR,
            TextureSampler.WrapMode.CLAMP_TO_EDGE,
        )
        mi.setParameter("baseColorMap", texture, sampler)
        mi.setParameter("fogColor", 0.58f, 0.66f, 0.60f)
        mi.setParameter("fogStart", 22.0f)
        mi.setParameter("fogEnd", 92.0f)
        val wind = when (species) {
            "birch" -> 0.060f
            "cherry" -> 0.048f
            "maple" -> 0.040f
            "pine" -> 0.020f
            else -> 0.034f
        }
        mi.setParameter("windStrength", wind)
        mi.setParameter("time", 0.0f)
        leafTextures[species] = texture
        return mi
    }

    private fun createLeafTexture(engine: Engine, species: String): Texture =
        createTexture(engine, "forest3d/textures/${species}_leaf_cluster.png")

    private fun createTexture(engine: Engine, path: String, srgb: Boolean = true): Texture {
        val bitmap = context.assets.open(path).use { BitmapFactory.decodeStream(it) }
        val levels = 1 + (31 - Integer.numberOfLeadingZeros(maxOf(bitmap.width, bitmap.height)))
        val texture = Texture.Builder()
            .width(bitmap.width)
            .height(bitmap.height)
            .levels(levels)
            .sampler(Texture.Sampler.SAMPLER_2D)
            .format(if (srgb) Texture.InternalFormat.SRGB8_A8 else Texture.InternalFormat.RGBA8)
            .build(engine)
        for (level in 0 until levels) {
            val width = maxOf(1, bitmap.width shr level)
            val height = maxOf(1, bitmap.height shr level)
            val scaled = if (width == bitmap.width && height == bitmap.height) {
                bitmap
            } else {
                Bitmap.createScaledBitmap(bitmap, width, height, true)
            }
            val pixels = IntArray(width * height)
            scaled.getPixels(pixels, 0, width, 0, 0, width, height)
            val buffer = ByteBuffer.allocateDirect(width * height * 4).order(ByteOrder.nativeOrder())
            pixels.forEach { color ->
                buffer.put((color shr 16).toByte())
                buffer.put((color shr 8).toByte())
                buffer.put(color.toByte())
                buffer.put((color ushr 24).toByte())
            }
            buffer.rewind()
            texture.setImage(
                engine,
                level,
                0,
                0,
                width,
                height,
                Texture.PixelBufferDescriptor(buffer, Texture.Format.RGBA, Texture.Type.UBYTE),
            )
            if (scaled !== bitmap) scaled.recycle()
        }
        bitmap.recycle()
        return texture
    }

    private fun placementMatrix(index: Int, species: String): FloatArray {
        val p = placementPosition(index, species)
        val x = p[0]
        val z = p[1]
        val speciesOffset = when (species.lowercase()) {
            "pine" -> 0.6f
            "birch" -> 1.1f
            "maple" -> 1.7f
            "cherry" -> 2.3f
            else -> 0.0f
        }
        val scale = (0.86 + ((index * 37) % 19) / 100.0).toFloat()
        val yaw = (index * 1.618 + speciesOffset).toFloat()
        val c = cos(yaw) * scale
        val s = sin(yaw) * scale
        return floatArrayOf(
            c, 0f, -s, 0f,
            0f, scale, 0f, 0f,
            s, 0f, c, 0f,
            x, terrainHeight(x, z) + 0.06f, z, 1f,
        )
    }

    private fun stageIndex(stage: String): Int = when (stage) {
        "SEED" -> 0
        "SPROUT" -> 1
        "SAPLING" -> 2
        "YOUNG" -> 3
        "MATURE" -> 4
        "COMPLETE" -> 5
        else -> 3
    }

    private fun reloadForestContent() {
        val engine = engine ?: return
        val scene = scene ?: return
        removeForestContent(engine, scene)
        loadForestContent(engine, scene)
        compileMaterials(engine, scene)
        engine.flush()
    }

    private fun loadHeroTree(
        engine: Engine,
        scene: Scene,
        loader: AssetLoader,
        resources: ResourceLoader,
        index: Int,
    ): FilamentAsset? {
        return try {
            val asset = loader.createAsset(readAsset("forest3d/models/copse_sakura_living_mobile.glb")) ?: return null
            resources.loadResources(asset)
            scene.addEntities(asset.entities)
            applyHeroPetalMaterial(engine, asset)
            configureShadowsForEntities(engine, asset.renderableEntities, cast = false)
            asset.releaseSourceData()
            val matrix = placementMatrix(index, "cherry").copyOf()
            // The hero sakura is authored at ~6.8 m; bring it in line with the
            // procedural mature cherry silhouette.
            for (i in intArrayOf(0, 1, 2, 4, 5, 6, 8, 9, 10)) matrix[i] *= 0.78f
            engine.transformManager.setTransform(
                engine.transformManager.getInstance(asset.root),
                matrix,
            )
            heroTreeAsset = asset
            Log.i(TAG, "Placed production sakura hero at completed index $index")
            asset
        } catch (t: Throwable) {
            Log.e(TAG, "Could not load sakura hero", t)
            null
        }
    }

    private fun applyHeroPetalMaterial(engine: Engine, asset: FilamentAsset) {
        if (heroPetalMaterial == null) {
            val payload = readAsset("forest3d/materials/forest_petal_solid.filamat")
            heroPetalMaterial = Material.Builder().payload(payload).build(engine)
        }
        val material = heroPetalMaterial ?: return
        fun instance(key: String, color: FloatArray): MaterialInstance =
            heroPetalInstances.getOrPut(key) {
                material.createInstance().apply {
                    setParameter("color", color[0], color[1], color[2])
                }
            }
        val blush = instance("blush", floatArrayOf(0.86f, 0.36f, 0.50f))
        val rose = instance("rose", floatArrayOf(0.68f, 0.17f, 0.33f))
        val ivory = instance("ivory", floatArrayOf(0.96f, 0.63f, 0.70f))
        val manager = engine.renderableManager
        asset.renderableEntities.forEach { entity ->
            if (!manager.hasComponent(entity)) return@forEach
            val name = asset.getName(entity)?.lowercase().orEmpty()
            val replacement = when {
                "blush" in name -> blush
                "rose" in name -> rose
                "cream" in name -> ivory
                else -> null
            } ?: return@forEach
            val renderable = manager.getInstance(entity)
            for (primitive in 0 until manager.getPrimitiveCount(renderable)) {
                manager.setMaterialInstanceAt(renderable, primitive, replacement)
            }
        }
    }

    private fun loadUltraOak(
        engine: Engine,
        scene: Scene,
        loader: AssetLoader,
        resources: ResourceLoader,
        index: Int,
    ): FilamentAsset? {
        return try {
            val asset = loader.createAsset(readAsset("forest3d/models/copse_ancient_oak_ultra.glb")) ?: return null
            resources.loadResources(asset)
            scene.addEntities(asset.entities)
            applyUltraOakLeaves(engine, asset)
            configureShadowsForEntities(engine, asset.renderableEntities, cast = false)
            asset.releaseSourceData()
            val matrix = placementMatrix(index, "oak").copyOf()
            for (i in intArrayOf(0, 1, 2, 4, 5, 6, 8, 9, 10)) matrix[i] *= 0.55f
            engine.transformManager.setTransform(
                engine.transformManager.getInstance(asset.root),
                matrix,
            )
            ultraOakAsset = asset
            Log.i(TAG, "Placed ancient oak ultra at completed index $index (${asset.renderableEntities.size} renderables)")
            asset
        } catch (t: Throwable) {
            Log.e(TAG, "Could not load ancient oak ultra", t)
            null
        }
    }

    private fun applyUltraOakLeaves(engine: Engine, asset: FilamentAsset) {
        val material = leafMaterial ?: return
        if (ultraOakLeafTexture == null) {
            ultraOakLeafTexture = createTexture(engine, "forest3d/textures/oak_leaf_veins.png")
        }
        if (ultraOakLeafInstance == null) {
            ultraOakLeafInstance = material.createInstance().apply {
                setParameter(
                    "baseColorMap",
                    ultraOakLeafTexture,
                    TextureSampler(
                        TextureSampler.MinFilter.LINEAR_MIPMAP_LINEAR,
                        TextureSampler.MagFilter.LINEAR,
                        TextureSampler.WrapMode.CLAMP_TO_EDGE,
                    ),
                )
                setParameter("fogColor", 0.58f, 0.66f, 0.60f)
                setParameter("fogStart", 22.0f)
                setParameter("fogEnd", 92.0f)
                setParameter("windStrength", 0.030f)
                setParameter("time", 0.0f)
            }
        }
        val mi = ultraOakLeafInstance ?: return
        val manager = engine.renderableManager
        var replaced = 0
        asset.renderableEntities.forEach { entity ->
            if (!manager.hasComponent(entity)) return@forEach
            val name = asset.getName(entity)?.lowercase().orEmpty()
            if ("foliage" !in name) return@forEach
            val renderable = manager.getInstance(entity)
            for (primitive in 0 until manager.getPrimitiveCount(renderable)) {
                manager.setMaterialInstanceAt(renderable, primitive, mi)
                replaced++
            }
        }
        Log.i(TAG, "Ultra oak leaf override: $replaced primitives")
    }

    private fun loadButterflies(engine: Engine, scene: Scene, loader: AssetLoader, resources: ResourceLoader) {
        val asset = runCatching {
            loader.createInstancedAsset(readAsset("forest3d/models/forest_butterfly.glb"), butterflyInstances)
        }.getOrNull() ?: return
        resources.loadResources(asset)
        scene.addEntities(asset.entities)
        val manager = engine.renderableManager
        val transforms = engine.transformManager
        val rng = java.util.Random(4471L)
        butterflyParticles.clear()
        butterflyInstances.forEachIndexed { index, instance ->
            if (instance == null) return@forEachIndexed
            if (instance.root != asset.root) scene.addEntities(instance.entities)
            instance.entities.forEach { entity ->
                if (manager.hasComponent(entity)) {
                    configureShadowsForEntities(engine, instance.entities, cast = false)
                }
            }
            val particle = ButterflyParticle(
                radius = 3.5f + rng.nextFloat() * 8.0f,
                height = 1.2f + rng.nextFloat() * 2.2f,
                speed = 0.18f + rng.nextFloat() * 0.22f,
                phase = rng.nextFloat() * 6.283f,
                scale = 0.20f + rng.nextFloat() * 0.14f,
            )
            butterflyParticles += particle
            transforms.setTransform(transforms.getInstance(instance.root), butterflyMatrix(particle, 0.0f))
        }
        asset.releaseSourceData()
        butterflyAsset = asset
        Log.i(TAG, "Ambient butterflies: ${butterflyParticles.size}")
    }

    private fun updateButterflies(nowNanos: Long) {
        val engine = engine ?: return
        if (butterflyParticles.isEmpty()) return
        val seconds = nowNanos / 1_000_000_000.0f
        val transforms = engine.transformManager
        butterflyInstances.forEachIndexed { index, instance ->
            if (instance == null || index >= butterflyParticles.size) return@forEachIndexed
            transforms.setTransform(
                transforms.getInstance(instance.root),
                butterflyMatrix(butterflyParticles[index], seconds),
            )
        }
    }

    private fun butterflyMatrix(particle: ButterflyParticle, seconds: Float): FloatArray {
        val angle = particle.phase + seconds * particle.speed
        val x = cos(angle) * particle.radius + sin(seconds * 0.7f + particle.phase) * 0.45f
        val z = sin(angle) * particle.radius * 0.85f + cos(seconds * 0.6f + particle.phase) * 0.35f
        val y = particle.height + sin(seconds * 1.6f + particle.phase * 2.0f) * 0.28f
        val yaw = angle + (Math.PI / 2.0).toFloat()
        val roll = sin(seconds * 12.0f + particle.phase) * 0.42f
        val pitch = sin(seconds * 2.1f + particle.phase) * 0.20f
        val cy = cos(yaw)
        val sy = sin(yaw)
        val cr = cos(roll)
        val sr = sin(roll)
        val cp = cos(pitch)
        val sp = sin(pitch)
        val sc = particle.scale
        // Ry * Rz * Rx
        val r00 = cy * cr - sy * sp * sr
        val r01 = -cy * sr - sy * sp * cr
        val r02 = sy * cp
        val r10 = sr * cp
        val r11 = cr * cp
        val r12 = -sp
        val r20 = -sy * cr - cy * sp * sr
        val r21 = sy * sr - cy * sp * cr
        val r22 = cy * cp
        return floatArrayOf(
            r00 * sc, r10 * sc, r20 * sc, 0f,
            r01 * sc, r11 * sc, r21 * sc, 0f,
            r02 * sc, r12 * sc, r22 * sc, 0f,
            x, y, z, 1f,
        )
    }

    private fun loadContactShadows(
        engine: Engine,
        scene: Scene,
        loader: AssetLoader,
        resources: ResourceLoader,
        completed: List<ForestTreeSpec>,
    ) {
        val count = minOf(completed.size + 1, 8)
        val instances = arrayOfNulls<FilamentInstance>(count)
        val asset = runCatching {
            loader.createInstancedAsset(readAsset("forest3d/models/forest_shadow.glb"), instances)
        }.getOrNull() ?: return
        resources.loadResources(asset)
        scene.addEntities(asset.entities)
        val transforms = engine.transformManager
        instances.forEachIndexed { i, instance ->
            if (instance == null) return@forEachIndexed
            if (instance.root != asset.root) scene.addEntities(instance.entities)
            configureShadowsForEntities(engine, instance.entities, cast = false)
            val x: Float
            val z: Float
            val scale: Float
            if (i < completed.size) {
                val tree = completed[i]
                val p = placementPosition(tree.index, tree.species)
                x = p[0]
                z = p[1]
                scale = 2.9f + (tree.index * 11 % 7) * 0.22f
            } else {
                x = 0f
                z = 0f
                scale = 1.5f
            }
            val y = terrainHeight(x, z) + 0.035f
            transforms.setTransform(transforms.getInstance(instance.root), floatArrayOf(
                scale, 0f, 0f, 0f,
                0f, 1f, 0f, 0f,
                0f, 0f, scale, 0f,
                x, y, z, 1f,
            ))
        }
        asset.releaseSourceData()
        forestAssets += asset
        Log.i(TAG, "Placed $count contact shadows")
    }

    private fun placementPosition(index: Int, species: String): FloatArray {
        val speciesOffset = when (species.lowercase()) {
            "pine" -> 0.6f
            "birch" -> 1.1f
            "maple" -> 1.7f
            "cherry" -> 2.3f
            else -> 0.0f
        }
        val angle = (index * 2.3999632 + speciesOffset).toDouble()
        val radius = 7.6 + 1.02 * sqrt(index + 0.6)
        return floatArrayOf(
            (cos(angle) * radius).toFloat(),
            (sin(angle) * radius * 0.94).toFloat(),
        )
    }

    /** Shared height field with scripts/generate_filament_forest_assets.py. */
    private fun terrainHeight(x: Float, z: Float): Float {
        val r = sqrt(x * x + z * z)
        var h = (0.18 * sin(x * 0.22f + 0.3f) * cos(z * 0.19f - 0.2f)).toFloat()
        h += (0.30 * kotlin.math.exp(((-(x - 15f) * (x - 15f) - (z - 9f) * (z - 9f)) / 90f).toDouble())).toFloat()
        h -= (0.48 * kotlin.math.exp(((-(x + 19f) * (x + 19f) - (z + 13f) * (z + 13f)) / 26f).toDouble())).toFloat()
        if (r > 18f) {
            h += (r - 18f) * 0.035f
            h += (0.85 * kotlin.math.exp((-(r - 44f) * (r - 44f) / 420f).toDouble()) *
                (0.55f + 0.45f * sin(x * 0.08f + z * 0.06f))).toFloat()
        }
        return h
    }

    private fun removeForestContent(engine: Engine, scene: Scene) {
        val loader = assetLoader ?: return
        activeTreeAsset?.let {
            scene.removeEntities(it.entities)
            loader.destroyAsset(it)
        }
        activeTreeAsset = null
        heroTreeAsset?.let {
            scene.removeEntities(it.entities)
            loader.destroyAsset(it)
        }
        heroTreeAsset = null
        ultraOakAsset?.let {
            scene.removeEntities(it.entities)
            loader.destroyAsset(it)
        }
        ultraOakAsset = null
        forestAssets.forEach {
            scene.removeEntities(it.entities)
            loader.destroyAsset(it)
        }
        forestAssets.clear()
        windTrees.clear()
        forestContentLoaded = false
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
                manager.setPriority(instance, if (cast) 7 else 4)
                manager.setCulling(instance, true)
            }
        }
    }

    private fun updateViewport(width: Int, height: Int) {
        val view = view ?: return
        val camera = camera ?: return
        view.viewport = Viewport(0, 0, width, height)
        camera.setProjection(
            50.0,
            width.toDouble() / height.toDouble(),
            0.08,
            160.0,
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
            undergrowthAsset?.let { loader?.destroyAsset(it) }
            distantForestAsset?.let { loader?.destroyAsset(it) }
            waterAsset?.let { loader?.destroyAsset(it) }
            activeRingAsset?.let { loader?.destroyAsset(it) }
            fallingLeafAsset?.let { loader?.destroyAsset(it) }
            activeTreeAsset?.let { loader?.destroyAsset(it) }
            heroTreeAsset?.let { loader?.destroyAsset(it) }
            ultraOakAsset?.let { loader?.destroyAsset(it) }
            butterflyAsset?.let { loader?.destroyAsset(it) }
            butterflyInstances.fill(null)
            butterflyParticles.clear()
            forestAssets.forEach { loader?.destroyAsset(it) }
            petalInstances.fill(null)
            petalParticles.clear()
            fallingLeafInstance?.let { engine.destroyMaterialInstance(it) }
            fallingLeafInstance = null
            fallingLeafTexture?.let { engine.destroyTexture(it) }
            fallingLeafTexture = null
            fallingLeafMaterial?.let { engine.destroyMaterial(it) }
            fallingLeafMaterial = null
            leafMaterialInstances.values.forEach { engine.destroyMaterialInstance(it) }
            leafMaterialInstances.clear()
            ultraOakLeafInstance?.let { engine.destroyMaterialInstance(it) }
            ultraOakLeafInstance = null
            ultraOakLeafTexture?.let { engine.destroyTexture(it) }
            ultraOakLeafTexture = null
            leafTextures.values.forEach { engine.destroyTexture(it) }
            leafTextures.clear()
            leafMaterial?.let { engine.destroyMaterial(it) }
            leafMaterial = null
            heroPetalInstances.values.forEach { engine.destroyMaterialInstance(it) }
            heroPetalInstances.clear()
            heroPetalMaterial?.let { engine.destroyMaterial(it) }
            heroPetalMaterial = null
            waterInstance?.let { engine.destroyMaterialInstance(it) }
            waterInstance = null
            waterNormalTexture?.let { engine.destroyTexture(it) }
            waterNormalTexture = null
            waterMaterial?.let { engine.destroyMaterial(it) }
            waterMaterial = null
            terrainAsset = null
            undergrowthAsset = null
            distantForestAsset = null
            waterAsset = null
            fallingLeafAsset = null
            activeRingAsset = null
            activeTreeAsset = null
            heroTreeAsset = null
            ultraOakAsset = null
            butterflyAsset = null
            forestAssets.clear()
            windTrees.clear()
            forestContentLoaded = false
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
            autoSun = true
            dayCycleStartNanos = 0L
            lastSunUpdateNanos = 0L
            usingNightEnvironment = false
            fillEntity = 0
            nightIbl?.let { engine.destroyIndirectLight(it) }
            nightIbl = null
            nightSkybox?.let { engine.destroySkybox(it) }
            nightSkybox = null
            nightIblCubemap?.let { engine.destroyTexture(it) }
            nightIblCubemap = null
            nightSkyboxTexture?.let { engine.destroyTexture(it) }
            nightSkyboxTexture = null
            iblCubemap?.let { engine.destroyTexture(it) }
            iblCubemap = null
            skyboxTexture?.let { engine.destroyTexture(it) }
            skyboxTexture = null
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

private data class ButterflyParticle(
    val radius: Float,
    val height: Float,
    val speed: Float,
    val phase: Float,
    val scale: Float,
)

private data class PetalParticle(
    val startX: Float,
    val startY: Float,
    val startZ: Float,
    val phase: Float,
    val speed: Float,
    val drift: Float,
    val scale: Float,
    val spin: Float,
)

private data class WindTree(
    val rootEntity: Int,
    val baseMatrix: FloatArray,
    val phase: Float,
    val amplitude: Float,
)

/** Immutable scene description; keeps Filament independent of persistence types. */
data class ForestTreeSpec(
    val index: Int,
    val species: String,
    val stage: String,
    val active: Boolean,
)
