# 03 — Integrate into existing Nudgey KMP app

## Architecture boundary

`focus finalized event → durable focus session transaction → forest ledger/reducer → read-only ForestState → Compose screens/Canvas`

Common Kotlin must stay free of Android APIs. The sample's `shared` engine can be merged into your existing `commonMain`. Android-only scene files use Compose UI and native Canvas mesh drawing. Keep them in `androidMain` if your app uses a single Compose Multiplatform module, or in your Android feature module as shown. iOS receives only the shared domain state and SwiftUI stub for v1, not the Android renderer.

### File mapping

| Sample source | Integration destination |
|---|---|
| `ForestEngine.kt`, `ForestCodec.kt`, `ForestLayout.kt` | commonMain / domain / forest |
| `LocalForestRepository.kt` | Android prototype only; replace with existing DB transaction |
| `ForestAssets.kt`, `ForestCanvas.kt` | androidMain / feature/forest/render |
| `MainActivity.kt` | demo navigation and screens; extract `GrowingScreen`, `CollectionScreen`, dialog and forest tab into existing navigation; remove demo actions |
| `assets/forest` | Android assets or platform-specific Compose resource loader |
| `iosStub/ForestStubView.swift` | iOS application feature folder |

Do not replace existing theme, nav bar, app icon, auth flow or session timer. Add routes `forest/growing`, `forest/world`, `forest/collection`; use existing back navigation and bottom bar as appropriate. A focus CTA should use existing timer launch action (not a new independently ticking timer). Your admin dashboard and config wire format are not present here; do not assume a particular endpoint. Map values from actual repository contracts.

### Event hook

Place after a terminal session result is persisted. The exact adapter types are placeholders for your existing application types; the engine itself is concrete.

```kotlin
// existing session terminal data; seconds exclude pause and mindful breaks
val event = FocusEvent(
    sessionId = stableSessionId,
    focusedSeconds = actualActiveSeconds,
    completed = terminalStatusIsCompleted,
    endedAtEpochMs = persistedEndedAt
)
// Demo implementation, single process
val result = forestRepository.record(event)
// production: same database transaction, or transactional outbox
// render result.state; if nonempty, show optional result.newTrees celebration
```

Use a persisted session ID, not a random UUID generated on each UI callback. The demo creates UUIDs only because each button press deliberately simulates a distinct new session. Do not call from `LaunchedEffect`, `ON_RESUME`, `onPause`, timer redraw, or activity recreation. If your focus engine has a monotonic clock, preserve accumulated actual active seconds across process death and never use the device wall-clock delta alone. Clock edits cannot create credit.

The sample's `LocalForestRepository` uses a per-instance mutex and AtomicFile for prototype single-process local persistence. Create exactly one writer per profile; `load()` and `record()` run on IO. On corruption, show an error and preserve original data; never silently reset. Android AtomicFile protects interrupted writes but is not a full database: durability/error reporting, process-level synchronization and backup handling should be verified on device. For production, use your existing session store and transaction. `ForestCodec` is demo v1 only, not a server protocol.

### UI integration and state hoisting

Create a common or Android ViewModel owned by existing profile/nav scope; collect with `collectAsStateWithLifecycle`. Load the forest asynchronously and expose loading/data/error. Asset loading also runs IO; share the bitmap cache across screens, not per tile or tree. Enable camera gestures only in world route. Keep `ForestState` immutable; handle session commit off UI thread. Use `result.newTrees` for a best-effort animation; persist a last-seen celebration ID if you want celebration after restart. Animations cannot be the authority to grant credits. Use a state-backed event queue or dismissible UI; no regrant on recomposition.

For home card, show just `TreePortrait(active, assets, reduceMotion=true)` if artwork is needed; a static `Image` is preferable while idle. On progress overview display percent plus two independent counters. Add `View forest` as a proper button and accessible collection route. Do not nest map pan inside a scrollable home card; give the dedicated map its own viewport.

### Existing Nudgey feature flag / admin dashboard integration

Recommended flags: `forest.enabled`, `forest.world.enabled`, `forest.ambient_motion.enabled`, `forest.wildlife.enabled`. Flags affect visibility and visual effects only; do not discard earned progress. If the feature is off, continue storing focus history. Rebuild the forest from canonical history when enabled, or keep the reducer active with no UI. Store growth rules as independently versioned structured config, not boolean values. `growth_rules_v1.json` is an example payload; glue to your actual typed remote config. Validate version, stage monotonicity, cap, and min duration before activation. The shipped demo is pinned to V1: dynamic config migration is a production adapter task. See `docs/05_storage_sync.md` for pinning and replay strategy.

### iOS

Do not use android.graphics on iOS. The stub calls `ForestBridge` in the KMP framework, displays tree summary/progress, and supports an optional v1 ledger string. Production iOS renderer later may use Compose Multiplatform Canvas with a portable mesh abstraction or native SpriteKit; domain and asset IDs remain stable. See `iosStub/README.md`.
