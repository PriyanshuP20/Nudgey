# 15 — Android Integration

- `NudgeyApp` injects `ForestRepository`, collects `ForestState`, syncs when flags/session count
  change, and passes forest card slots to Home/Progress.
- Routes: `forest/growing`, `forest/world`, `forest/collection`; guarded by
  `LIVING_FOREST` + Forest theme; excluded from bottom navigation; back handling returns to the
  previous/Home route.
- `feature/forest` provides `ForestSummaryCard`, `GrowingTreeScreen`, `ForestWorldScreen`,
  `MyForestScreen`, `ForestTreeDetail` and shared artwork.
- Assets live in Compose resources; no new Android permissions, services or alarms.
- Export/delete integration is in `SqlDelightUserDataManager`.
- Device verification: Home card, backfill, world renderer with five seeded trees, pond, lighting
  toggle, tree detail and collection navigation were exercised on SM-X115. The seed data was removed
  after QA.
- Remaining: full TalkBack/200%/RTL pass, release build, screenshots for the new screens.
