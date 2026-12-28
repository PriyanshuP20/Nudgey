package com.littlebridge.nudgey.feature.progress.garden

import android.annotation.SuppressLint
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.feature.progress.GardenVariant
import com.littlebridge.nudgey.feature.progress.ProgressTreeStage
import com.littlebridge.nudgey.feature.progress.gardenCopyFor
import com.littlebridge.nudgey.feature.progress.progressTreeStageLabelRes
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.progress_ecosystem_next_remaining
import com.littlebridge.nudgey.localization.progress_garden_3d_hint
import com.littlebridge.nudgey.localization.progress_garden_3d_reset_view
import com.littlebridge.nudgey.localization.settings_back
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import kotlin.coroutines.resume

/**
 * Fullscreen 3D garden (productionized from the spike activity).
 *
 * Hosts the bundled `assets/grove3d/index.html` scene in a plain
 * FrameLayout-hosted WebView inside its own window. Task 0's compositing
 * gate proved Compose overlays do not paint over this WebView on the
 * target device (DOM_OVERLAY_FALLBACK), so the top/bottom bars are the
 * in-page DOM bars driven through `window.Grove3D.setOverlay(...)`, and
 * the page back button reaches Kotlin via the `Grove3DClose` shim ->
 * [GroveBridge.onClose].
 *
 * Fallback contract: if the page never signals readiness
 * (`window.__groveReady`) within [READY_TIMEOUT_MS], or the main frame
 * fails to load, the activity finishes back to the Canvas hero — never a
 * black page, never a crash.
 *
 * Intent extras (all optional): `world` grove/reef/ember (default grove),
 * `stage` Int (default 1), `within` Float (default 1f), `presence` Float
 * (default 0.3f), `reducedMotion` Boolean (default: platform animation
 * scale, mirroring the design-system read; entries pass the resolved
 * Compose value), `sessionsToNext` Int (absent = stage label only).
 * QA overrides: `qaStage`/`qaWithin` replace stage/within when present;
 * `qaForceFail=true` suppresses readiness so the fallback fires immediately.
 */
class Grove3DActivity : ComponentActivity() {

    private var webView: WebView? = null
    private var params: Grove3DParams = resolveGrove3DParams(
        world = null,
        stage = null,
        within = null,
        presence = null,
        reducedMotion = null,
        sessionsToNext = null,
        platformReducedMotion = false,
        qaStage = null,
        qaWithin = null,
        qaForceFail = null,
    )
    private var readyJob: Job? = null

    @Volatile private var pageFinished = false
    @Volatile private var ready = false
    @Volatile private var overlayWorldName: String? = null
    @Volatile private var overlayStageText: String? = null
    @Volatile private var overlayStageTitle: String? = null
    @Volatile private var overlayStageDetail: String? = null
    @Volatile private var overlayProgress: Float? = null
    @Volatile private var overlayBackLabel: String? = null
    @Volatile private var overlayHintLabel: String? = null
    @Volatile private var overlayResetLabel: String? = null

    private val debuggable: Boolean
        get() = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    /** Bridge page -> Kotlin. JavascriptInterface methods run off the UI thread. */
    private inner class GroveBridge {
        @JavascriptInterface
        fun onReady() {
            ready = true
        }

        @JavascriptInterface
        fun onClose() {
            runOnUiThread { if (!isFinishing) finish() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        params = resolveGrove3DParams(
            world = intent.getStringExtra(EXTRA_WORLD),
            stage = intent.takeIf { it.hasExtra(EXTRA_STAGE) }?.getIntExtra(EXTRA_STAGE, 0),
            within = intent.takeIf { it.hasExtra(EXTRA_WITHIN) }?.getFloatExtra(EXTRA_WITHIN, 0f),
            presence = intent.takeIf { it.hasExtra(EXTRA_PRESENCE) }?.getFloatExtra(EXTRA_PRESENCE, 0f),
            reducedMotion = intent.takeIf { it.hasExtra(EXTRA_REDUCED_MOTION) }
                ?.getBooleanExtra(EXTRA_REDUCED_MOTION, false),
            sessionsToNext = intent.takeIf { it.hasExtra(EXTRA_SESSIONS_TO_NEXT) }
                ?.getIntExtra(EXTRA_SESSIONS_TO_NEXT, 0),
            platformReducedMotion = readPlatformReducedMotion(),
            qaStage = intent.takeIf { it.hasExtra(EXTRA_QA_STAGE) }?.getIntExtra(EXTRA_QA_STAGE, 0),
            qaWithin = intent.takeIf { it.hasExtra(EXTRA_QA_WITHIN) }?.getFloatExtra(EXTRA_QA_WITHIN, 0f),
            qaForceFail = intent.takeIf { it.hasExtra(EXTRA_QA_FORCE_FAIL) }
                ?.getBooleanExtra(EXTRA_QA_FORCE_FAIL, false),
            qaHour = intent.takeIf { it.hasExtra(EXTRA_QA_HOUR) }
                ?.getFloatExtra(EXTRA_QA_HOUR, 0f),
            qaDebug = intent.getBooleanExtra(EXTRA_QA_DEBUG, false) ||
                (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0,
        )

        @SuppressLint("SetJavaScriptEnabled")
        val created = WebView(this).apply {
            setBackgroundColor(0)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            addJavascriptInterface(GroveBridge(), BRIDGE_NAME)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = false
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
            }
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                    if (debuggable) {
                        Log.i(
                            TAG,
                            "[${message.messageLevel()}] ${message.message()} " +
                                "@${message.sourceId()}:${message.lineNumber()}",
                        )
                    }
                    return true
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    injectBridgeShim(view)
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    super.onPageFinished(view, url)
                    pageFinished = true
                    // Re-inject in case the page set __groveReady before the
                    // onPageStarted shim ran; the shim forwards that state.
                    injectBridgeShim(view)
                    pushBridgeState()
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest?,
                    error: WebResourceError?,
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true && !ready && !isFinishing) {
                        finish()
                    }
                }

                override fun onRenderProcessGone(
                    view: WebView,
                    detail: RenderProcessGoneDetail?,
                ): Boolean {
                    // Renderer died (OOM/crash): destroying the WebView and
                    // finishing guarantees the user is never trapped on a
                    // dead renderer. Null the field (and detach) BEFORE
                    // destroy, mirroring onDestroy, so onDestroy cannot
                    // double-destroy or reuse the dead WebView.
                    if (webView === view) webView = null
                    (view.parent as? ViewGroup)?.removeView(view)
                    view.destroy()
                    if (!isFinishing) finish()
                    return true
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest?,
                ): Boolean {
                    // The garden is a self-contained asset page; never navigate away.
                    return request?.url?.toString() != ASSET_URL
                }
            }
        }
        webView = created
        setContentView(FrameLayout(this).apply { addView(created) })
        created.loadUrl(ASSET_URL)

        resolveOverlayStrings()
        startReadyWatchdog()
    }

    override fun onResume() {
        super.onResume()
        webView?.onResume()
        webView?.evaluateJavascript(VISIBILITY_CHANGE_JS, null)
    }

    override fun onPause() {
        webView?.onPause()
        webView?.evaluateJavascript(VISIBILITY_CHANGE_JS, null)
        super.onPause()
    }

    override fun onDestroy() {
        readyJob?.cancel()
        readyJob = null
        val view = webView
        webView = null
        if (view != null) {
            view.webChromeClient = null
            view.removeJavascriptInterface(BRIDGE_NAME)
            view.stopLoading()
            (view.parent as? ViewGroup)?.removeView(view)
            view.removeAllViews()
            view.destroy()
        }
        super.onDestroy()
    }

    /**
     * Forwards page readiness signals into Kotlin. The page calls the
     * globals `window.Grove3DReady` / `window.Grove3DClose`; Android's
     * injected object is not callable as a function, so these shims
     * forward to [GroveBridge]. Under `qaForceFail` the ready shim is a
     * no-op and the watchdog finishes immediately (simulated init failure).
     */
    private fun injectBridgeShim(view: WebView) {
        val readyShim = if (params.forceFail) {
            ""
        } else {
            "window.Grove3DReady = function(){ if (window.$BRIDGE_NAME) window.$BRIDGE_NAME.onReady(); };"
        }
        val script = "window.Grove3DClose = function(){ if (window.$BRIDGE_NAME) " +
            "window.$BRIDGE_NAME.onClose(); };" +
            readyShim +
            if (params.forceFail) {
                ""
            } else {
                "if (window.__groveReady === true && window.$BRIDGE_NAME) window.$BRIDGE_NAME.onReady();"
            }
        view.evaluateJavascript(script, null)
    }

    /**
     * Polls `window.__groveReady` (and the bridge flag) until the deadline.
     * `qaForceFail` simulates a WebGL init failure: readiness is never
     * accepted and the activity finishes immediately (init failures fall
     * back at once per spec); a page that merely never signals ready
     * still gets the full [READY_TIMEOUT_MS] budget.
     */
    private fun startReadyWatchdog() {
        readyJob?.cancel()
        readyJob = lifecycleScope.launch {
            val deadline = SystemClock.uptimeMillis() + READY_TIMEOUT_MS
            while (!ready && !params.forceFail && SystemClock.uptimeMillis() < deadline) {
                if (evaluateBoolean(READY_JS)) {
                    ready = true
                    break
                }
                delay(READY_POLL_MS)
            }
            if (!ready && !isFinishing && !isDestroyed) {
                finish()
            }
        }
    }

    private suspend fun evaluateBoolean(script: String): Boolean {
        val view = webView ?: return false
        return suspendCancellableCoroutine { continuation ->
            view.evaluateJavascript(script) { value ->
                if (continuation.isActive) {
                    continuation.resume(value == "true")
                }
            }
        }
    }

    private fun pushBridgeState() {
        val view = webView ?: return
        val p = params
        val script = buildString {
            append("window.Grove3D && window.Grove3D.setWorld(")
                .append(jsStringLiteral(p.world)).append(");")
            append("window.Grove3D && window.Grove3D.setReducedMotion(")
                .append(p.reducedMotion).append(");")
            append("window.Grove3D && window.Grove3D.setGrowth(")
                .append(p.stage).append(",")
                .append(p.within).append(",")
                .append(p.presence).append(");")
            p.qaHour?.let {
                append("window.Grove3D && window.Grove3D.setTimeOfDayOverride(")
                    .append(it.toString()).append(");")
            }
            append("window.Grove3D && window.Grove3D.setDebugEnabled(")
                .append(p.debugEnabled).append(");")
            overlayCall()?.let { append(it) }
        }
        view.evaluateJavascript(script, null)
    }

    private fun pushOverlayOnly() {
        val view = webView ?: return
        overlayCall()?.let { view.evaluateJavascript(it, null) }
    }

    private fun overlayCall(): String? {
        val worldName = overlayWorldName ?: return null
        val stageText = overlayStageText ?: return null
        // Optional structured card fields: when present the page renders
        // title/detail/progress; stageText stays as the legacy fallback.
        val stageTitlePart = overlayStageTitle?.let {
            ",stageTitle:" + jsStringLiteral(it)
        } ?: ""
        val stageDetailPart = overlayStageDetail?.let {
            ",stageDetail:" + jsStringLiteral(it)
        } ?: ""
        val progressPart = overlayProgress?.let {
            ",progress:" + it.coerceIn(0f, 1f).toString()
        } ?: ""
        // backLabel/hintLabel/resetLabel are optional in the payload: when
        // absent the page keeps its harmless hardcoded defaults.
        val backLabelPart = overlayBackLabel?.let {
            ",backLabel:" + jsStringLiteral(it)
        } ?: ""
        val hintLabelPart = overlayHintLabel?.let {
            ",hintLabel:" + jsStringLiteral(it)
        } ?: ""
        val resetLabelPart = overlayResetLabel?.let {
            ",resetLabel:" + jsStringLiteral(it)
        } ?: ""
        return "window.Grove3D && window.Grove3D.setOverlay({" +
            "worldName:" + jsStringLiteral(worldName) + "," +
            "stageText:" + jsStringLiteral(stageText) +
            stageTitlePart + stageDetailPart + progressPart +
            backLabelPart + hintLabelPart + resetLabelPart + "});"
    }

    /**
     * Resolves the DOM overlay twin text. World name and terminal wording
     * come from the variant's garden copy; stage labels come from the
     * shipped 5-stage tree mapping ([progressTreeStageLabelRes]) indexed
     * by the tree ordinal (the `stage` extra is a tree ordinal 0..4, not
     * a garden-copy index). Runs off the page-load path; if resource
     * resolution fails the page keeps its own defaults (world label,
     * empty stage pill) rather than the activity crashing.
     */
    private fun resolveOverlayStrings() {
        val p = params
        val copy = gardenCopyFor(gardenVariantForWorld(p.world))
        val themeId = themeIdForWorld(p.world)
        val twin = resolveGrove3DStageTwin(p.stage, p.sessionsToNext)
        lifecycleScope.launch {
            runCatching {
                val worldName = getString(copy.titleRes)
                val stageLabel = getString(
                    progressTreeStageLabelRes(
                        themeId,
                        ProgressTreeStage.entries[twin.stageOrdinal],
                    ),
                )
                val stageDetail: String
                val stageText = when (twin) {
                    is Grove3DStageTwin.Complete -> {
                        stageDetail = getString(copy.completeRes)
                        "$stageLabel · $stageDetail"
                    }
                    is Grove3DStageTwin.UntilNext -> {
                        val nextLabel = getString(
                            progressTreeStageLabelRes(
                                themeId,
                                ProgressTreeStage.entries[twin.nextOrdinal],
                            ),
                        )
                        val remaining = getPluralString(
                            Res.plurals.progress_ecosystem_next_remaining,
                            twin.sessionsToNext,
                            twin.sessionsToNext,
                            nextLabel,
                        )
                        stageDetail = remaining
                        "$stageLabel · $remaining"
                    }
                    is Grove3DStageTwin.StageOnly -> {
                        stageDetail = ""
                        stageLabel
                    }
                }
                overlayWorldName = worldName
                overlayStageText = stageText
                overlayStageTitle = stageLabel
                overlayStageDetail = stageDetail
                overlayProgress = p.within.coerceIn(0f, 1f)
                // The shipped back string (same resource the Compose garden
                // back button uses), so the DOM back button is localized.
                overlayBackLabel = getString(Res.string.settings_back)
                overlayHintLabel = getString(Res.string.progress_garden_3d_hint)
                overlayResetLabel = getString(Res.string.progress_garden_3d_reset_view)
            }.onSuccess {
                if (pageFinished && !isFinishing) pushOverlayOnly()
            }
        }
    }

    /** Mirrors the design-system platform read (animator/transition scale 0 = reduced). */
    private fun readPlatformReducedMotion(): Boolean {
        val animator = Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        val transition = Settings.Global.getFloat(
            contentResolver,
            Settings.Global.TRANSITION_ANIMATION_SCALE,
            1f,
        )
        return minOf(animator, transition) == 0f
    }

    companion object {
        const val EXTRA_WORLD = "world"
        const val EXTRA_STAGE = "stage"
        const val EXTRA_WITHIN = "within"
        const val EXTRA_PRESENCE = "presence"
        const val EXTRA_REDUCED_MOTION = "reducedMotion"
        const val EXTRA_SESSIONS_TO_NEXT = "sessionsToNext"
        const val EXTRA_QA_STAGE = "qaStage"
        const val EXTRA_QA_WITHIN = "qaWithin"
        const val EXTRA_QA_FORCE_FAIL = "qaForceFail"
        const val EXTRA_QA_HOUR = "qaHour"
        const val EXTRA_QA_DEBUG = "qaDebug"

        private const val TAG = "Grove3D"
        private const val ASSET_URL = "file:///android_asset/grove3d/index.html"
        private const val BRIDGE_NAME = "Grove3DBridge"
        private const val READY_TIMEOUT_MS = 3_750L
        private const val READY_POLL_MS = 50L
        private const val READY_JS = "window.__groveReady === true"
        private const val VISIBILITY_CHANGE_JS =
            "document.dispatchEvent(new Event('visibilitychange'))"
    }
}

/** Resolved bridge parameters. `sessionsToNext == null` means the extra was absent. */
internal data class Grove3DParams(
    val world: String,
    val stage: Int,
    val within: Float,
    val presence: Float,
    val reducedMotion: Boolean,
    val sessionsToNext: Int?,
    val forceFail: Boolean,
    val qaHour: Float? = null,
    val debugEnabled: Boolean = false,
)

internal val GROVE_3D_WORLDS = setOf("grove", "reef", "ember")

/**
 * Pure extra resolution (null = extra absent). Defaults per brief:
 * grove / stage 1 / within 1f / presence 0.3f / platform reduced-motion.
 * QA extras override stage/within when present.
 */
internal fun resolveGrove3DParams(
    world: String?,
    stage: Int?,
    within: Float?,
    presence: Float?,
    reducedMotion: Boolean?,
    sessionsToNext: Int?,
    platformReducedMotion: Boolean,
    qaStage: Int?,
    qaWithin: Float?,
    qaForceFail: Boolean?,
    qaHour: Float? = null,
    qaDebug: Boolean? = null,
): Grove3DParams = Grove3DParams(
    world = world?.lowercase()?.takeIf { it in GROVE_3D_WORLDS } ?: "grove",
    stage = (qaStage ?: stage ?: 1).coerceIn(0, 4),
    within = (qaWithin ?: within)?.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 1f,
    presence = presence?.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.3f,
    reducedMotion = reducedMotion ?: platformReducedMotion,
    sessionsToNext = sessionsToNext?.takeIf { it >= 0 },
    forceFail = qaForceFail == true,
    qaHour = qaHour?.takeIf { it.isFinite() }?.coerceIn(0f, 24f),
    debugEnabled = qaDebug == true,
)

internal fun gardenVariantForWorld(world: String): GardenVariant = when (world) {
    "reef" -> GardenVariant.REEF
    "ember" -> GardenVariant.EMBER
    else -> GardenVariant.GROVE
}

/**
 * Theme identity whose shipped 5-stage label mapping
 * ([progressTreeStageLabelRes]) applies to a 3D world. Grove uses the
 * forest (else) branch; reef the ocean branch; ember the fire branch
 * (whose shipped mapping merges Blooming/Rooted into Everlasting).
 */
internal fun themeIdForWorld(world: String): ThemeId = when (world) {
    "reef" -> ThemeId.OCEAN
    "ember" -> ThemeId.FIRE
    else -> ThemeId.FOREST
}

/**
 * Pure stage-twin decision for the DOM overlay. The `stage` extra is a
 * tree ordinal 0..4 ([ProgressTreeStage]); [nextOrdinal] is always the
 * immediate successor, and the terminal "fully grown" wording
 * ([Complete]) is produced only at ordinal 4 with sessions supplied.
 */
internal sealed interface Grove3DStageTwin {
    val stageOrdinal: Int

    /** No sessions supplied: stage label alone, at any ordinal. */
    data class StageOnly(override val stageOrdinal: Int) : Grove3DStageTwin

    /** Sessions supplied below the terminal ordinal: "N sessions until &lt;next stage&gt;". */
    data class UntilNext(
        override val stageOrdinal: Int,
        val nextOrdinal: Int,
        val sessionsToNext: Int,
    ) : Grove3DStageTwin

    /** Ordinal 4 with sessions supplied: stage label plus terminal wording. */
    data class Complete(override val stageOrdinal: Int) : Grove3DStageTwin
}

internal fun resolveGrove3DStageTwin(stageOrdinal: Int, sessionsToNext: Int?): Grove3DStageTwin {
    val ordinal = stageOrdinal.coerceIn(0, 4)
    val sessions = sessionsToNext?.takeIf { it >= 0 } ?: return Grove3DStageTwin.StageOnly(ordinal)
    return if (ordinal >= 4) {
        Grove3DStageTwin.Complete(ordinal)
    } else {
        // Mirror the Progress hero: at exact 20-session multiples the
        // shipped math holds the user at 20/20 (sessionsToNext == 0), so
        // coerce to 1 rather than reading "0 sessions until <next>".
        Grove3DStageTwin.UntilNext(ordinal, ordinal + 1, sessions.coerceAtLeast(1))
    }
}

/** Double-quoted JS string literal with the characters evaluateJavascript needs escaped. */
internal fun jsStringLiteral(value: String): String =
    "\"" + escapeJsStringContent(value) + "\""

internal fun escapeJsStringContent(value: String): String = buildString {
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            '\u2028' -> append("\\u2028")
            '\u2029' -> append("\\u2029")
            else -> if (ch.code < 0x20) {
                append("\\u")
                append(ch.code.toString(16).padStart(4, '0'))
            } else {
                append(ch)
            }
        }
    }
}
