# MASTER ENGINEERING PROMPT — COPSE LIVING FOREST

## ROLE AND PRIMARY OBJECTIVE

Act as a Principal Graphics Engineer, Senior Android Engineer, Technical Artist, Physics Simulation Engineer, and Mobile Game Engine Architect.

Your task is to **implement a production-grade, visually realistic, fully animated, interactive 3D living forest** inside my existing Kotlin Multiplatform application, Copse.

Use Google's open-source **Filament physically based rendering engine** as the primary rendering backend.

Official repository: https://github.com/google/filament

Do not deliver a static mockup, 2D image, sprite-based forest, WebView, fake 3D perspective, or a collection of rotating GLB models.

I want a genuine persistent 3D ecosystem that feels alive even when the user is not interacting with it.

The finished forest should exhibit believable natural lighting, physical materials, seasonal changes, tree growth, animated vegetation, environmental interactions, wildlife, atmospheric depth, and responsive touch controls.

**Visual target:** A premium, miniature cinematic forest environment with realistic materials and physically believable motion. The environment should feel like a carefully crafted modern 3D game, not a cartoon, flat illustration, generic low-poly scene, or AI-generated image.

Optimize everything for real Android mobile devices.

---

## 1. EXISTING PROJECT INTEGRATION

First, inspect the existing repository completely.

Determine:

- Kotlin Multiplatform module structure.
- Android application architecture.
- Existing Jetpack Compose UI.
- Navigation and screen ownership.
- Focus session tracking and persistence.
- Existing forest and tree-growth features.
- Available 3D models, textures, animations, and art assets.
- Dependency management and version catalog.
- Application lifecycle handling.
- Current testing and build configuration.
- iOS module structure and stub implementations.

Do not rewrite working functionality unnecessarily.

Build the forest as an independent, reusable rendering and simulation module that integrates into the existing application.

Use the actual project architecture rather than assuming arbitrary package names.

### Technology stack

**Android**
- Kotlin.
- Jetpack Compose.
- Google Filament.
- gltfio for glTF/GLB loading.
- Filament material system and material compiler.
- Kotlin Coroutines and StateFlow for application state.
- Existing project persistence mechanism.
- Android NDK/C++ only where it provides a justified benefit.

**Shared KMP**
- Forest growth domain logic.
- Species definitions.
- Focus reward calculations.
- Persistent world state.
- Simulation configuration.
- Weather and environment state models.
- Platform-independent interfaces.

**iOS**
- Preserve buildability of existing shared modules.
- Provide platform abstractions and a functional placeholder if the iOS rendering backend is not implemented.
- Do not pretend Android Filament bindings work on iOS.
- Design a future Metal/Filament C++ integration path without blocking Android delivery.

### Filament dependencies

Use a mutually compatible set of officially published Filament dependencies, initially evaluating version `1.81.0`:

```kotlin
implementation(
    "com.google.android.filament:filament-android:1.81.0"
)
implementation(
    "com.google.android.filament:gltfio-android:1.81.0"
)
implementation(
    "com.google.android.filament:filament-utils-android:1.81.0"
)
```

Verify the version against Maven Central and the official APIs before implementation.

Avoid deprecated or unsupported APIs.

---

## 2. TARGET VISUAL DIRECTION

Create a dense, natural, beautiful forest that looks physically grounded.

### Environment composition

The world must include:

- Mature oak trees with branching crowns.
- Tall pine trees with layered needles.
- Birch trees with realistic pale bark.
- Maple trees with broad seasonal foliage.
- Flowering cherry trees with delicate blossoms.
- Naturally varied undergrowth.
- Moss-covered rocks.
- Grass patches of different heights.
- Ferns and wildflowers.
- Fallen twigs, leaves, and branches.
- Exposed tree roots.
- Realistic forest ground.
- Small terrain elevation changes.
- Organic walking paths.
- Optional stream and water areas.
- Butterflies, birds, and woodland animals.
- Atmospheric lighting and distant forest depth.

Avoid obvious repeated meshes, unnatural perfect spacing, tiled patterns, and flat terrain.

Trees should vary in trunk width, height, branch orientation, crown density, age, and coloration.

Use seeded variation so the forest remains consistent between sessions.

### Camera

Implement a premium isometric-inspired 3D camera.

Initial settings:

- Perspective camera with a relatively long focal length for reduced perspective distortion.
- Approximately 35–45 degrees downward viewing angle.
- Smooth camera pan.
- Pinch-to-zoom.
- Controlled rotation where appropriate.
- Stable framing of the active tree.
- Smooth transitions between overview and close-up.
- No camera clipping through trees or terrain.

At distant zoom, the forest should appear as one cohesive natural ecosystem.

At close zoom, individual leaves, branches, bark, animals, rocks, and grass should remain visually convincing.

---

## 3. PHYSICALLY BASED RENDERING

Use Filament's actual PBR functionality.

Do not fake natural lighting with flat colors or permanent texture highlights.

### Materials

Implement material definitions for:

**Tree bark**
- Base-color texture.
- Roughness.
- Normal mapping.
- Ambient occlusion.
- Variation in bark depth, knots, and cracks.

**Leaves**
- Double-sided or appropriate two-sided rendering.
- Cutout or masked transparency where suitable.
- Natural translucency or approximate light transmission.
- Different color variations.
- Wind deformation weights.
- Realistic roughness and specular response.

**Ground**
- Blended soil, grass, fallen leaves, and moss.
- Normal maps.
- Roughness variation.
- Localized wetness.
- Surface-detail variation without obvious repetition.

**Rocks**
- Irregular silhouettes.
- Surface normal details.
- Roughness variation.
- Moss accumulation.

**Water**
- Animated surface normals.
- Environment-dependent reflections.
- Depth-dependent coloration where practical.
- Ripples caused by rain and interaction.
- Mobile-appropriate approximation rather than computationally expensive fluid simulation.

### Lighting

Implement:

1. Directional sunlight with physically meaningful intensity.
2. Image-based lighting using suitable HDR environment data.
3. Natural sky and ambient fill.
4. Soft, convincing tree shadows.
5. Contact shadows where supported.
6. Screen-space ambient occlusion.
7. Tone mapping and color grading.
8. Subtle bloom.
9. Atmospheric fog and depth.
10. Dynamic exposure adjustments.

Prioritize correct exposure, material response, coherent shadowing, and color balance over excessive effects.

Do not use exaggerated bloom, oversaturation, artificial neon, or permanently golden lighting.

### Day and night cycle

Support:

- Early morning.
- Midday.
- Golden hour.
- Sunset.
- Night.
- Dawn.

Animate the transition of sun direction, light intensity, sky appearance, and environmental colors.

At night, retain enough carefully controlled illumination for users to recognize their forest.

Use application-configurable time rather than assuming the simulated world must always follow device time.

---

## 4. REALISTIC VEGETATION PHYSICS

The forest must never look frozen.

Develop a believable, performant vegetation motion system.

### Wind simulation

Create a global wind field with:

- Wind direction.
- Base velocity.
- Gust intensity.
- Turbulence.
- Spatial variation.
- Time-varying variation.
- Local shelter factors.

Do not animate all vegetation with the same sine wave.

### Tree movement

Trees should respond differently based on their physical characteristics.

**Oak**
- Heavy trunk.
- Minimal trunk movement.
- Larger branch sway.
- Gentle independent movement of leaf clusters.

**Pine**
- Long flexible upper branches.
- Subtle needle-cluster movement.
- More pronounced motion toward the top.

**Birch**
- Flexible narrow branches.
- Light, frequent canopy motion.
- Delayed movement along hanging branches.

**Maple**
- Heavy broad-leaf canopy.
- Layered branch and foliage motion.

**Cherry**
- Delicate branch motion.
- Independent blossom movement.
- Occasional falling petals.

### Implementation requirements

Use a hybrid animation system:

- GPU vertex deformation for high-volume foliage.
- Hierarchical branch animation or skeletal animation for selected close-up trees.
- Per-instance wind phase variations.
- Vertex attributes or weights to distinguish trunk, branch, and canopy regions.
- Spring-damper approximations for major moving structures where needed.
- Distance-dependent animation quality.
- Fixed-step CPU simulation for physically interactive objects only.

Do not run a full rigid-body solver for every leaf.

Create a reusable wind material or shader using Filament's custom material system and precompiled materials.

### Falling leaves

Implement a particle or instanced-object system with:

- Gravity.
- Air resistance.
- Turbulence.
- Rotational motion.
- Occasional collision with ground.
- Fade or settling behavior.
- Camera-distance-dependent emission limits.

Leaf behavior should change with wind intensity and season.

---

## 5. PHYSICS AND INTERACTIONS

Filament is the renderer, not a physics engine.

Create a separate simulation layer that supplies object transforms and animation parameters to Filament.

### Physics architecture

Start with lightweight deterministic simulation for vegetation and environmental effects.

Use a dedicated physics library such as Bullet only when actual rigid-body or collision requirements justify it.

Avoid introducing a large native dependency without benchmarking.

Support:

- Gravity.
- Ground collision.
- Raycasting.
- Simple environmental collision shapes.
- Object interaction.
- Wind-driven displacement.
- Leaf and debris motion.
- Basic animal-ground interactions.

### Touch interaction

When the user taps a tree:

1. Identify the tree using picking or raycasting.
2. Play a localized branch or foliage response.
3. Highlight the selected tree subtly.
4. Present its growth information in Compose.
5. Allow a smooth close-up camera transition.

When the user swipes through the environment:

- Smoothly move the camera.
- Preserve stable frame pacing.
- Avoid moving the world itself unnecessarily.
- Avoid input conflicts with Compose.

Optional interactions:

- Tap leaves to produce a subtle rustle.
- Tap water to create ripples.
- Tap a bird and allow it to fly away.
- Tap a resting animal and trigger a reaction.

All interactions must be spatially believable.

---

## 6. THE LIVING FOREST ECOSYSTEM

The world should exhibit ambient activity without user input.

### Wildlife

Implement a modular wildlife system that supports:

- Birds.
- Butterflies.
- Squirrels.
- Rabbits.
- Deer fawns.

Use skeletal GLB animations where available.

For a deer fawn, support:

- Idle breathing.
- Ear twitching.
- Head turning.
- Grazing.
- Walking.
- Resting.
- Looking around.
- Reacting to nearby movement.

Use animation blending and meaningful behavioral transitions.

Create an animal state machine:

```text
Idle
  -> Explore
  -> Walk
  -> Graze
  -> Rest
  -> React
  -> ReturnToIdle
```

Animals must not move randomly in straight lines through trees.

Implement walkable-region constraints, obstacle avoidance, and simple pathfinding.

Use lightweight agents instead of running full complex animal physics continuously.

### Ambient forest life

Examples:

- Butterflies move between flowers.
- Birds land on available branches.
- Squirrels occasionally climb trunks.
- Deer wander between clearings.
- Leaves move in gusts.
- Small insects appear near foliage.
- Tree shadows change with sunlight.
- Grass bends subtly in the wind.

Activity must remain low-frequency and natural.

Avoid turning the forest into a chaotic collection of constant animations.

---

## 7. FOCUS SESSIONS DRIVE TREE GROWTH

This is a central product requirement.

The forest is not just decorative. It represents the user's accumulated focus and productivity.

### Core growth mechanics

Each completed focus session contributes toward growing the currently active tree.

Growth is determined by:

- Number of valid completed sessions.
- Total eligible focus duration.
- Configurable growth thresholds.
- Tree species-specific progression rules.

Use a deterministic, testable formula with configuration-driven parameters.

Do not depend on frame count, device uptime, or animation playback to calculate progression.

### Growth stages

Support at least six visual stages:

| Stage | Visual appearance |
|---|---|
| 0 | Seed or newly planted sprout |
| 1 | Young seedling with first leaves |
| 2 | Small sapling |
| 3 | Growing juvenile tree |
| 4 | Mature developing tree |
| 5 | Fully grown tree |

Growth should involve actual 3D model transitions or carefully authored morphing and skeletal transformations.

Do not simply scale a miniature mature tree from 0 to 100%.

Leaves, branches, and trunk proportions should change naturally.

### Forest progression

When a tree reaches full maturity:

1. Mark it as completed.
2. Preserve its species, appearance, and history.
3. Place it permanently into the user's persistent forest.
4. Select an appropriate new planting location.
5. Introduce a new seedling.
6. Continue the growth cycle with future focus sessions.

The forest should gradually grow from a small clearing into an increasingly rich woodland.

### Persistence

Save:

- Unique tree IDs.
- Species.
- Growth stage.
- Exact accumulated growth.
- Position.
- Rotation.
- Appearance variation seed.
- Completion date.
- Associated focus-session history or stable references.
- Current active tree.
- World-generation seed.

Ensure:

- No duplicate session rewards.
- No lost growth on app restart.
- No repeated mature-tree insertion.
- No unexpected resetting.
- Deterministic restoration after process death.

The visible world must be reconstructed reliably from persisted data.

---

## 8. ASSET PIPELINE — BLENDER TO FILAMENT

Create a real, reusable 3D asset pipeline.

### Required primary assets

Implement support for five launch species:

1. Oak.
2. Pine.
3. Birch.
4. Maple.
5. Cherry blossom.

Each species requires:

- Six visually distinct growth stages.
- Correct geometry.
- Bark and foliage materials.
- Appropriate UV mapping.
- Texture data.
- Shadow-casting geometry.
- Animation support.
- Appropriate collision representation.
- Multiple distance-appropriate LODs.

### Asset formats

Use:

- Blender `.blend` as editable source where assets are newly authored.
- `.glb` for runtime 3D models.
- Compatible compressed textures.
- Filament `.mat` source definitions.
- Compiled `.filamat` assets where needed.
- Structured metadata for pivots, bounds, collision shapes, growth stages, and animation clips.

Provide a documented asset conversion pipeline.

### Asset quality

Close-up trees should exhibit:

- Real branching structure.
- Distinctive silhouette for each species.
- Bark texture and depth.
- Irregular branch distribution.
- Leaf clusters with realistic thickness and variation.
- Natural crown density.
- Believable roots and trunk transitions.

Avoid primitive cylinders and spheres presented as finished trees.

If production-quality source assets are absent, create a reproducible Blender authoring pipeline and clearly distinguish generated prototype assets from final-quality authored artwork.

Do not falsely claim that procedural placeholder meshes are photorealistic assets.

### Loading

Implement asynchronous model loading, validation, caching, and controlled release of native rendering resources.

Avoid decoding heavy assets on the main thread.

---

## 9. TERRAIN AND WORLD GENERATION

Create an extensible, continuous forest world.

### Terrain

Support:

- Smooth elevation changes.
- Natural depressions.
- Gentle hills.
- Clearings.
- Organic paths.
- Soil variation.
- Ground-cover variation.
- Small rock formations.
- Vegetation clustering.

Do not create an obviously square platform with a hard rectangular edge.

Design a soft, natural visual boundary using denser distant trees, terrain elevation, vegetation, or atmospheric fog.

### Procedural placement

Use deterministic seeded algorithms for:

- Tree distribution.
- Shrub clusters.
- Grass patches.
- Rocks.
- Wildflowers.
- Fallen branches.
- Walking paths.

Apply constraints:

- No major mesh intersections.
- Appropriate tree spacing.
- Valid animal movement regions.
- Consistent terrain alignment.
- Clearly visible active tree.
- Natural distribution rather than regular grids.

### World streaming

Support logical world chunks or spatial partitions.

Only fully update nearby content.

Distant content may use simplified geometry, animation, and lighting.

Avoid loading the entire potential forest at maximum detail.

---

## 10. SEASONS AND WEATHER

Build a configurable environment simulation.

### Seasons

**Spring**
- Fresh leaf colors.
- Blossoms.
- Increased flowers.
- Subtle petal particles.

**Summer**
- Dense green canopy.
- Rich grass.
- Strong midday sunlight.

**Autumn**
- Yellow, orange, and red foliage.
- Sparse falling leaves.
- Warmer earth colors.

**Winter**
- Reduced foliage for deciduous trees.
- Bare branches.
- Frost or optional snow.
- Softer, colder lighting.

Different species must react differently.

Pine trees should not behave like deciduous cherry trees.

### Weather

Support:

- Clear.
- Overcast.
- Light rain.
- Heavy rain.
- Windy.
- Misty.

Weather changes must influence multiple systems coherently.

For example, rain should affect:

- Ground roughness and wetness.
- Lighting.
- Sky appearance.
- Atmospheric visibility.
- Water ripples.
- Leaf movement.
- Rain particles.
- Animal behavior.

Weather should be configurable and deterministic for testing.

Do not require live weather network access for the initial release.

---

## 11. COMPOSE AND FILAMENT INTEGRATION

The forest must behave as a native Android screen.

Use Filament to render the 3D world.

Use Jetpack Compose for interface overlays and app navigation.

Example conceptual layering:

```text
ForestScreen
|
+-- Filament Rendering Surface
|   |
|   +-- 3D Terrain
|   +-- Trees
|   +-- Vegetation
|   +-- Wildlife
|   +-- Environmental Effects
|   +-- Camera
|
+-- Compose UI Overlay
    |
    +-- Focus Timer
    +-- Active Tree Progress
    +-- Tree Information
    +-- Forest Overview
    +-- Controls
```

Use `AndroidView` with an appropriate surface integration.

Evaluate `SurfaceView` versus `TextureView` based on composition, transparency, performance, and device compatibility.

Use Filament's recommended surface and swap-chain lifecycle handling.

### Lifecycle

Correctly manage:

- App foreground and background transitions.
- Surface creation and destruction.
- Activity recreation.
- Navigation away from the forest.
- GPU resource cleanup.
- Coroutines and background simulation.
- Memory pressure.
- Application process death.
- Render-loop suspension and resumption.

Never leak Filament Engine, Scene, Texture, Buffer, Material, SwapChain, or related native resources.

Stop unnecessary rendering when the screen is not visible.

---

## 12. PERFORMANCE AND QUALITY

Target realistic mobile performance.

### Performance goals

| Metric | Target |
|---|---|
| Mid/high-range Android | 60 FPS where feasible |
| Lower-end supported Android | Stable 30 FPS |
| Frame time at 60 FPS | Under 16.7 ms |
| Frame time at 30 FPS | Under 33.3 ms |
| Initial interaction | Responsive after scene readiness |
| Idle background scene | Minimal CPU/GPU activity |
| Memory | Defined and profiled per device tier |

These are measurable targets, not guarantees across all devices.

### Rendering optimizations

Implement and benchmark:

- Frustum culling.
- Distance-based LOD.
- Instancing where applicable.
- Texture compression.
- Mipmapping.
- Mesh optimization.
- Material reuse.
- Reduced draw-call overhead.
- Reusable particle systems.
- Shadow quality tiers.
- Dynamic resolution.
- Adaptive graphics quality.
- Reduced update frequency for distant simulation.
- Scene streaming.
- Texture memory tracking.

Do not assume instancing or draw-call batching is automatic for every imported model.

Do not use high-poly trees everywhere.

### Quality tiers

Implement:

**Low**
- Simpler foliage geometry.
- Lower shadow resolution.
- Reduced particle count.
- Limited post-processing.
- Simplified animation.

**Medium**
- Balanced foliage quality.
- Dynamic shadows.
- Natural wind.
- Moderate ambient wildlife.

**High**
- Higher-detail tree models.
- Enhanced foliage shading.
- Improved shadow quality.
- Denser vegetation.
- More sophisticated environmental effects.

**Ultra**
- Optional quality tier for capable hardware only.

Provide explicit device capability checks and fallbacks.

---

## 13. REQUIRED SOFTWARE ARCHITECTURE

Organize the system into clear modules or components.

Use the existing repository structure where possible.

Suggested responsibilities:

```text
forest/
|
+-- domain/
|   +-- ForestState
|   +-- TreeGrowthEngine
|   +-- TreeSpecies
|   +-- ForestProgression
|   +-- FocusRewardCalculator
|
+-- simulation/
|   +-- SimulationClock
|   +-- WindField
|   +-- WeatherSimulator
|   +-- VegetationMotion
|   +-- WildlifeBehavior
|   +-- CollisionWorld
|
+-- rendering/
|   +-- ForestRenderer
|   +-- FilamentEngineManager
|   +-- ForestScene
|   +-- CameraController
|   +-- TerrainRenderer
|   +-- VegetationRenderer
|   +-- LightingController
|   +-- AtmosphereController
|   +-- ParticleRenderer
|   +-- AnimationController
|   +-- AssetRepository
|   +-- RenderQualityManager
|
+-- interaction/
|   +-- ForestInputController
|   +-- ScenePicker
|   +-- TreeSelection
|
+-- persistence/
|   +-- ForestRepository
|   +-- ForestWorldSerializer
|
+-- ui/
    +-- ForestScreen
    +-- ForestViewModel
    +-- ForestProgressOverlay
    +-- TreeDetailsOverlay
```

Separate rendering state from persistent business state.

Use a fixed simulation timestep, render interpolation where necessary, and independent state updates.

Avoid recreating GPU assets during normal Compose recomposition.

Expose observable high-level state without publishing every animated vertex transform through StateFlow.

---

## 14. IMPLEMENTATION ORDER

Implement in the following order.

### Phase 1 — Rendering foundation

Deliver a working Android screen with:

- Properly initialized Filament renderer.
- Camera.
- Terrain.
- Sunlight.
- Image-based lighting.
- Shadows.
- One textured 3D oak tree.
- Basic Compose integration.
- Lifecycle-safe rendering loop.

The scene must compile and display on a supported Android device.

### Phase 2 — Photorealistic environmental quality

Add:

- PBR bark and foliage.
- Ground materials.
- Realistic terrain details.
- Atmospheric depth.
- Natural post-processing.
- Multiple properly authored tree species.

### Phase 3 — Living vegetation

Add:

- GPU-driven canopy wind.
- Hierarchical branch movement.
- Grass animation.
- Falling leaves.
- Spatially varied wind fields.

### Phase 4 — Wildlife

Add:

- Deer fawn or another properly rigged animal.
- Idle and walking animations.
- Behavior state machine.
- Obstacle-aware movement.
- Animation transitions.

### Phase 5 — Growth and persistence

Connect real focus sessions to actual tree growth and persistent forest expansion.

Implement all growth invariants, save/load restoration, and tests.

### Phase 6 — Weather and seasonal systems

Add time-of-day transitions, seasonal materials, atmosphere, and configurable weather.

### Phase 7 — Production optimization

Implement profiling, quality tiers, device compatibility testing, performance tuning, and leak detection.

Complete each phase with working, verifiable deliverables before moving to the next.

---

## 15. TESTING REQUIREMENTS

Write automated tests for:

- Tree growth calculations.
- Session reward idempotency.
- Growth-stage boundaries.
- Mature-tree completion.
- World serialization.
- Repeated app restarts.
- Deterministic procedural placement.
- Simulation consistency.
- Animal state transitions.
- Weather state transitions.
- Rendering lifecycle state management.

Provide device-level tests or reproducible manual procedures for:

- Pan and zoom interactions.
- Touch picking.
- Surface recreation.
- Repeated navigation.
- Foreground/background transitions.
- Graphics backend fallback.
- Memory stability.
- Frame-rate measurement.
- Large forest stress testing.

Use actual GPU profiling and Android performance tools to identify bottlenecks.

---

## 16. DELIVERABLES

Deliver actual implementation files, not only documentation.

Required deliverables:

1. Working Android Filament forest renderer.
2. KMP-compatible forest domain models and logic.
3. Real scene geometry and usable GLB assets.
4. Editable source assets or reproducible generation scripts for newly authored assets.
5. PBR material files and compiled shader assets.
6. Tree wind animation system.
7. Basic physics and interaction system.
8. At least one animated wildlife character.
9. Tree growth and forest persistence integration.
10. Compose-based forest UI integration.
11. Configurable environment and graphical quality.
12. Automated tests.
13. Asset authoring and export instructions.
14. GPU/CPU profiling results.
15. Architecture and integration documentation.
16. Known limitations and a clear remaining-work backlog.

For each implementation phase, provide:

- Files created or modified.
- Key architectural decisions.
- Exact dependencies.
- Working implementation.
- Build results.
- Tests executed.
- Visual verification method.
- Remaining issues.

Never describe unimplemented features as finished.

---

## 17. NON-NEGOTIABLE ACCEPTANCE CRITERIA

The forest must visibly demonstrate that it is truly alive.

On launching the screen:

- A genuine 3D forest is rendered through Google Filament.
- Lighting changes across realistic bark and leaf materials.
- Trees cast appropriate shadows.
- Leaves move independently and naturally.
- Grass responds to wind.
- The camera moves smoothly.
- At least one animal demonstrates convincing motion.
- Touching a tree triggers an environmental response.
- The active tree reflects actual saved focus progress.
- A completed tree remains in the forest after restarting the app.
- The next seedling can grow from future focus sessions.
- The environment renders at the appropriate quality for the device.

**The biggest requirement is visual authenticity.**

A technically successful scene with plain green spheres, cylinders, crude low-poly trees, flat lighting, and repetitive animations is not an acceptable final visual implementation.

Realistic appearance must come from a combination of real geometry, quality source artwork, PBR materials, natural lighting, coherent animation, and carefully tuned environmental composition.

## FINAL EXECUTION INSTRUCTION

Start by auditing the real existing project and producing an actionable implementation plan.

Then immediately implement Phase 1.

Do not stop at architecture diagrams, sample snippets, or theoretical explanations.

Work directly in the repository, compile the Android target, run the available tests, fix encountered issues, and provide evidence of the working scene.

Continue phase by phase, maintaining working builds and tests, until the forest is a genuine, visually convincing, persistent, interactive 3D world.

The intended outcome is a forest users want to revisit because every completed focus session meaningfully changes their personal living environment.
