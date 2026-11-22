# 06 — QA and production release gate

The sample is a reference implementation. Do not declare it production ready before completing all device/backend/integration gates. The following is an executable test plan for your actual Nudgey repo. Only the standalone shared logic and asset integrity are verified in this kit.

| Area | Acceptance test | Status in kit |
|---|---|---|
| Stage boundaries | Just below/at each dual threshold; 20 short sessions fail time gate; long time fails session gate | Core checks pass |
| Tree completion | Archive oak, plant pine, maintain stable previous ID | Core checks pass |
| Species sequence | 100 eligible sessions at 25 min = five completed species, new oak | Core checks pass |
| Carryover | Time or session surplus conserved, one event can complete multiple trees | Core checks pass |
| Abandon / short | No count if abandoned or <5m; actual seconds kept | Core checks pass |
| Duplicate / conflict | Same event no-op, conflicting payload rejects; identical replay | Core checks pass |
| Ledger parse | Corruption rejected, duplicate invalid, round trip matches state | Core checks pass |
| Layout | 10k unique positions; index query matches brute force | Core checks pass |
| Asset contract | All stage files decode, 5 LODs, manifests and root anchors | Asset checks pass |
| Android assemble | Resolve pinned build, lint, compile, install, navigate all tabs | Pending |
| Session integration | Pause/resume/end/force close; completed record persisted once | Pending |
| Persistence | Kill between session and grant, process restart, AtomicFile failure and disk full; production DB transaction retry | Pending |
| Account | guest-to-user migration, logout, account switching, deletion/export | Pending |
| Sync | Simultaneous offline devices, ack retry, backfill canonical order, server validation | Pending |
| Remote config | Rule pinning, rollback, invalid config, flag disabled/enabled | Pending |
| Zoom/pan | Tap correct overlapping tree at min/max zoom, recenter at 1000 trees, orientation recreation | Pending |
| Motion | Root immobility, stage animation, foreground/background, reduced motion, power saver | Pending |
| Accessibility | TalkBack, font scale 200%, contrast, accessible list and dialog, keyboard/D-pad, reduced motion | Pending |
| Localization | English/Hindi/Spanish strings, decimal/duration plural forms, no baked labels, RTL layout if supported | Pending |
| iOS | Compile framework with Xcode + run stub; null/corrupt summary handling | Pending |
| Performance | 1/10/100/1000/10000 trees; jank, decoded memory, GPU/CPU, battery, cold start, map gestures on midrange phone | Pending |

Manual acceptance journey: launch fresh guest → start focus → pause/resume → complete 2/5/10/15/20 sessions → verify six-stage artwork and counters → close/reopen → confirm tree #1 (oak) permanent and pine active → tap tree and browse accessible collection → complete five trees → wildlife unlocked and world expansion → sign in/merge offline → no duplication → disable/re-enable flags → same forest → export/delete. Simulated buttons in provided demo make 20-session boundary quick to reach. Remove in production.

## Suggested implementation order

P0: merge common engine; align event policy; write actual database migration and multi-device sync; pin rule snapshots; unit/integration tests. P0: integrate Android routes and asset loader; check all UI and lifecycle states; connect existing focus finalization. P1: device optimization, high-resolution art replacements if required, localization, screen-reader validation, reduced motion, cloud conflict recovery. P1: ship behind config flag in internal track, then staged rollout. P2: richer water, rigged birds/wildlife, seasonal foliage, chunk-specific ground and visual atmosphere, optional forest exploration improvements. iOS stub at v1; port renderer when iOS app is ready. Avoid making artificial game chores compete with focus.
