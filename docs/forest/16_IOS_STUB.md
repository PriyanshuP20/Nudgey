# 16 — iOS Stub

- `core/domain/forest` and `core/data/forest` are common KMP code.
- `feature/forest` compiles for `iosSimulatorArm64`; the Canvas/compose code is platform-portable.
- There is no runnable iOS application shell in this repository, so no user-facing iOS forest screen
  or SwiftUI summary has been delivered.
- The shared models already expose `ForestSummary` (species, stage, progress, sessions, seconds,
  tree count) for a future SwiftUI/Compose shell.
- Do not duplicate growth logic in Swift. Future path: consume the KMP repository/state, show a
  summary/collection, and add a native renderer only when the iOS app shell exists.
- No expect/actual gaps were introduced; the feature compiles on the shared iOS target.
