# Living Forest QA evidence

Captured on the Samsung SM-X115 (Android 16, 800 x 1340) on 23 November 2026 from the debug build.
These are QA evidence captures, not the stable screen registry in `docs/screenshots/`. The first six
images used the 25-tree QA seed; the remaining images show the clean post-test install after that
seed was removed.

| File | State |
|---|---|
| `01_25_tree_world.png` | 25-tree QA world, all five species, pond and wildlife |
| `02_25_tree_zoom.png` | Maximum zoom on the active Oak, showing the baked prototype halo edge |
| `03_25_tree_detail.png` | Tree detail sheet (`Tree 6 · Oak · Fully grown`, permanent) |
| `04_25_tree_collection.png` | Collection grid with species/stage labels |
| `05_lighting_day.png` | Daylight lighting state |
| `06_lighting_evening.png` | Evening lighting state |
| `07_fresh_home.png` | Clean install Home card (`Oak · Seed`, no completed trees) |
| `08_fresh_seed_world.png` | Clean install My Forest world with the active seed |
| `09_fresh_seed_collection.png` | Clean install collection with one active seed |
| `10_fresh_seed_detail.png` | Clean install seed detail (`Sessions 0 / 20`, `Minutes 0 / 500`) |
| `11_prototype_halo_artifact.png` | Enlarged crop of the baked rectangular glow on prototype art |

## Caveat

`:app:connectedDebugAndroidTest` uninstalls the debug app after its run, deleting the local database.
The 25-tree QA seed and the prior local focus history on this device were lost that way. The app was
reinstalled and the clean Oak · Seed state was verified. See
[`../../forest/18_TESTING_STRATEGY.md`](../../forest/18_TESTING_STRATEGY.md) for the reusable warning.

The rectangular glow/box fringing in `02` and `11` is a defect in the generated prototype sprites,
not the Canvas renderer. Production layer masters must be clean; the release gate still blocks the
prototype set. See [`../../forest/21_KNOWN_LIMITATIONS.md`](../../forest/21_KNOWN_LIMITATIONS.md).
