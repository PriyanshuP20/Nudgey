# ASSET_VALIDATION_REPORT

Run date: 24 November 2026. Tool: `scripts/forest_asset_audit.py`.
Commands:

```bash
python3 scripts/forest_asset_audit.py --root .
python3 scripts/forest_asset_audit.py --root . --release
```

## Development audit result

| Check | Result |
| --- | --- |
| Runtime assets present | 110 / 110 |
| Legacy tree stages | 30 / 30, 384×384, alpha (retained, unused by the new renderer) |
| Legacy tree LODs | 5 / 5, 192×192 |
| Legacy environment prototypes | 17 / 17 |
| Starter-pack sprites | 54 / 54, decode + runtime-size match |
| Generated composites | 4 / 4 (backdrop + three feathered canopies) |
| Runtime classification | 110 PROTOTYPE, 0 APPROVED_PRODUCTION |
| Kit manifest anchors | 35 tree/LOD entries verified |
| Packaged/source hash comparison | verified (development copies) |
| Decoded runtime memory | 55.41 MiB all runtime assets; 23.94 MiB starter sprites; 8.99 MiB generated composites |
| Licence registry | 0 / 110 approved; all `UNREVIEWED` |
| Structural errors | 0 |
| Production contract | 0 / 447 authored; 447 missing |
| Missing by type | tree layers 210, environment 154, tree rigs 30, selection 30, wildlife 17, audio 6 |
| **Release gate** | **FAIL** |

## Release audit result

Exit code **1**. The gate refuses release because:

- No production composite/layer/rig/selection asset is present or approved.
- All 110 runtime assets are prototypes and licences are unreviewed.
- Wildlife frames, terrain/water/environment production assets and audio are missing.
- No approved `production_manifest.json` exists.

This is the expected result until art production is completed. Development builds may continue to
use the classified prototype set; they must not be represented as production art.

## Tooling

- `forestAssetAudit` (Gradle) runs the development audit and reports gaps.
- `forestAssetReleaseGate` runs `--release` and fails with exit 1 while mandatory artwork/licences
  are missing.
- The validator checks dimensions, alpha, anchors, manifest references, hashes, production paths,
  licence status, missing layers/frames and decoded memory; it does not judge aesthetic quality.
