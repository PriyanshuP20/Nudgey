# Nudgey · Living Forest — implementation kit v1

**Forest theme only.** An Android-first Kotlin Multiplatform feature reference, with a read-only SwiftUI iOS stub. The existing Nudgey repository was not provided; this is a separate demo project plus integration kit, not a patch to your app. The runtime uses a lightweight 2.5D scene, not a 3D game engine.

## Start here

1. Read [Product and growth specification](docs/01_product_growth.md).
2. Inspect [tree atlas preview](previews/tree_catalog.jpg), [scene preview](previews/forest_scene.jpg), and [wind loop](previews/oak_wind_preview.gif). These are asset-composed previews, **not** screenshots of an executed Android build.
3. Open this directory in Android Studio. Use JDK 17, Android SDK 35, Gradle 8.9 (or generate a wrapper with `gradle wrapper --gradle-version 8.9`), Kotlin 2.1.21 and AGP 8.7.2. Install dependencies with network access. Set `local.properties` with `sdk.dir` or configure Android Studio SDK. On macOS use Xcode 16.3 for the pinned KMP baseline or align versions to your existing project.
4. Run `:androidApp:assembleDebug`; install/run `androidApp`. The demo includes manual **+25 min** and **+20 sessions** buttons to simulate focus events. Do not ship those controls. The sample persists the demo ledger locally across restart.
5. For real Nudgey integration, copy the engine and renderer into your existing KMP modules and connect your focus-session finalization path. See [integration](docs/03_integration.md).

## Contents

| Path | Purpose |
|---|---|
| `shared/src/commonMain/...` | Pure Kotlin rule engine, deterministic layout, spatial index, ledger codec, Swift bridge |
| `shared/src/commonTest/...`, `tests/CoreChecks.kt` | Common tests and standalone JVM verification |
| `androidApp/src/main/java/...` | Compose sample, Canvas scene and mesh wind, bitmap cache, atomic demo ledger, ViewModel |
| `androidApp/src/main/assets/forest/` | 52 individually named, runtime-ready WebP images and manifest |
| `art/png/` | Editable transparent PNG or opaque terrain equivalents |
| `art/source/` | Original generated atlas + two visual concept boards (not runtime assets) |
| `iosStub/` | Read-only SwiftUI integration stub, instructions |
| `scripts/` | Reproducible artwork extraction, previews, asset QC, core check runner |
| `docs/` | Rules, art spec, integration, renderer, storage/sync, QA/release checklist |

## Verified and not verified

- **Verified:** pure Kotlin common-core source compiled and executed with installed Kotlin/JVM 1.9.0, 20 standalone checks passed, including randomized credit conservation, 10,000 deterministic slots, duplicates, rollover, and ledger round-trip. See `tests/core-results.txt`.
- **Verified:** all runtime image files open, manifests match, tree anchors/content are checked; see `tests/asset-results.txt`.
- **Not verified:** Gradle dependency resolution, Android APK compilation/instrumentation, on-device performance, accessibility or iOS framework compilation. No Android SDK, Gradle executable, emulator or Xcode is installed in this environment. The pinned project files are a starting point, not a claim of an executed build. Gradle wrapper binaries are not bundled.
- **Art quality:** the 30 tree sprites are cropped from original AI-generated artwork, normalized to 384×384; source crop resolution is preserved in the manifest. Props are either small crops from generated concept art or original procedural illustrations. The runtime uses sprite mesh deformation, not skeletal rigging; the birds/deer/squirrel move as whole cutouts. The pond/light/particles are procedural 2D effects. A high-end photoreal forest would benefit from higher-resolution authored terrain, props and multi-part animation rigs. The concept boards show art direction, not the exact appearance of the current renderer.

## Build / checks

```bash
# Standalone core verification, without Android SDK or Gradle
./scripts/test_core.sh
# Asset QA
python scripts/check_assets.py
# Optional: regenerate artwork using Pillow, NumPy, SciPy
python -m pip install -r scripts/requirements.txt
python scripts/build_art.py
python scripts/render_previews.py
# Device build with Gradle installed
# (use ./gradlew instead after generating the wrapper)
gradle :shared:jvmTest :androidApp:assembleDebug
```

Reference version choices: [KMP compatibility guide](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html), [Compose BOM](https://developer.android.com/develop/ui/compose/bom), [AtomicFile](https://developer.android.com/reference/android/util/AtomicFile). Prefer your existing Nudgey version catalog and CI rather than downgrading it to this sample baseline.
