# Living Forest QA evidence

Captured on the Samsung SM-X115 (Android 16, 800 x 1340) on 24 November 2026 from the debug build.
These are QA evidence captures, not the stable screen registry in `docs/screenshots/`.

The first six images use the 25-tree QA seed (25 completed trees, an active young oak, 213 h
focused). The last three show the clean install after that seed was removed. Reference direction
comes from the seven mockups in
[`../../LivingForest_2_5D_Starter_Assets/`](../../LivingForest_2_5D_Starter_Assets/).

| File | State |
|---|---|
| `01_25_tree_world.png` | Active young oak with pond, waterfall, framing willow/cherry, bird, squirrel, butterflies, mushrooms and selection ring |
| `02_25_tree_wide.png` | Zoomed-out 25-tree grove with organically jittered placement |
| `03_tree_detail.png` | Tree detail sheet with tree art, Sessions and Focus-time pills |
| `04_collection.png` | Collection grid with per-species glow, active-card border and tree art |
| `05_lighting_evening.png` | Evening lighting |
| `06_lighting_night.png` | Night lighting |
| `07_fresh_seed_world.png` | Clean install My Forest world with the active acorn |
| `08_fresh_seed_collection.png` | Clean install collection with one active seed |
| `09_fresh_seed_detail.png` | Clean install seed detail (`Sessions 0`, `Focus time 0 min`) |

## Art and QA caveats

The runtime art is the 2.5D starter pack plus a sprite-derived backdrop
(`forest_backdrop_day.png`) and feathered canopies. All 110 runtime assets are classified
`PROTOTYPE`, licence status `UNREVIEWED`; the release gate still fails. The far backdrop is a
composite, not an approved painted master; Pine, Maple, Cherry and Willow only have mature cutouts,
so their early stages use generic starter saplings. See
[`../../forest/21_KNOWN_LIMITATIONS.md`](../../forest/21_KNOWN_LIMITATIONS.md) and
[`../../forest/ART_ASSET_INVENTORY.md`](../../forest/ART_ASSET_INVENTORY.md).

The 25-tree seed was fake QA data and was removed; the device was left in the clean Oak · Seed
state. Running `:app:connectedDebugAndroidTest` uninstalls the debug app and deletes its local
database, so back up local data before device tests. See
[`../../forest/18_TESTING_STRATEGY.md`](../../forest/18_TESTING_STRATEGY.md).
