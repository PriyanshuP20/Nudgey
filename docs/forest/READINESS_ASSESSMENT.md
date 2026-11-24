# READINESS_ASSESSMENT

Date: 24 November 2026. Independent gates; engineering progress does not imply release approval.

| Area | Status | Evidence / blocker |
| --- | --- | --- |
| Engineering | **PARTIAL** | Core engine, ledger/projector, Home/Progress, Growing Tree, Canvas world, collection and tree details compile. Species selection, celebrations, timeline/settings and runtime manifest loader remain. |
| Artwork | **BLOCKED** | 0/447 production assets authored; 110 runtime assets are PROTOTYPE (54 starter sprites + 4 generated composites + 52 legacy); no 1024 masters, layers or rigs. |
| Animation | **PROTOTYPE ONLY** | Root-pinned sprite sway/particles; no authored branch rig, layered growth or frame wildlife. |
| Visual quality | **NOT APPROVED** | 25-tree SM-X115 pass using the starter kit and a generated sprite-derived backdrop; collection/detail restyled. Visual direction matches the supplied mockups but has no production review or visual regression suite. |
| Performance | **UNVERIFIED** | SM-X115 released run sustains ~60 fps with one 54.5 fps gesture dip; 55.41 MiB decoded runtime set. No 1k/10k, memory, thermal or battery certification. |
| Platform compatibility | **PARTIAL** | Android debug and AndroidTest build; iOS feature compile only, no runnable iOS shell. |
| Licensing | **BLOCKED** | 0/110 runtime licences approved; all starter, generated and legacy provenance UNREVIEWED. |
| Production integration | **BLOCKED** | Feature flags default off; local-only; no backend forest endpoint/admin controls; runtime art is compile-time Compose resources, not a manifest-backed approved pipeline. |
| Accessibility | **PARTIAL** | Collection fallback, controls and reduced motion exist; no full TalkBack/200%/RTL certification. |
| Release | **NO-GO** | `forestAssetReleaseGate` fails; release checklist incomplete. |

## Gate rules

- Engineering may continue on prototype assets and debug/internal builds.
- Artwork cannot be marked approved from an engineering test.
- The public Release requires `./gradlew forestAssetReleaseGate` to pass **and** all other gates to
  be signed off independently.
- The current prototype label must remain visible in art documentation until every asset is
  replaced/approved.


## Filament living-forest track (24 November 2026)

The Filament implementation is an internal prototype track and does not change the release gates
above.

| Area | Status | Evidence / blocker |
| --- | --- | --- |
| Filament engineering | **PARTIAL** | Five species × six stages load from the ledger; custom materials, LODs, distant ring, undergrowth, water, falling petals and CPU wind implemented. No picking, wildlife, seasons or weather yet. |
| Filament performance | **PARTIAL** | SM-X115: ~39.7 fps at 0.45 dynamic scale with 26 trees and 103 renderables. 30 fps low-tier target met; 60 fps high-tier unverified. |
| Filament artwork | **BLOCKED** | Procedural prototype meshes/textures, plus one cherry hero from the ChatGPT-generated Filament pack (mobile variant: 38,186 tris/3.64 MB, 12 s animation, butterflies/birds/petals). Pack licence is asserted as original generated content; art-direction/production review is unresolved. One ancient oak ultra (436k tris/806 meshes) is staged as a completed oak showcase, bringing the scene to 1,083 renderables at ~33.5 fps. No authored masters, branch rigs or wind masks. `forestAssetReleaseGate` remains closed. |
| Filament animation | **PROTOTYPE ONLY** | Instance-level gusting sway, baked hero bough/wildlife animation, CPU falling petals and six ambient butterflies. Moving water and auto day/night sun are implemented. No GPU grass deformation, ground-animal state machines or growth-stage transition. |
| Filament compatibility | **ANDROID ONLY** | Device-verified debug build on SM-X115. No iOS renderer, no quality-tier certification. |

See `docs/forest/FILAMENT_PHASE2.md`.
