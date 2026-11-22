# 13 — Remote Configuration

## Implemented

- Typed flags: `LIVING_FOREST` (master) and `LIVING_FOREST_WORLD` (reserved for the immersive world
  variant), both default off.
- Rule version 1 is pinned in code and snapshotted per environment.
- Existing server flag/config system can disable the feature without deleting forest data.

## Not implemented

- Forest thresholds/species unlock thresholds are not in the admin registry.
- No remote growth-rules JSON, validation, per-tree rule pinning enforcement beyond V1, or admin
  preview/rollback for forest rules.
- No remote asset-manifest verification or graphics-quality override.

## Safe design

Use monotonic thresholds, positive duration bounds, known species IDs and schema versions; validate
before publish; cache last-known-good; pin rules to newly planted trees; never alter a partially
grown tree; disabling the feature hides UI but preserves data.
