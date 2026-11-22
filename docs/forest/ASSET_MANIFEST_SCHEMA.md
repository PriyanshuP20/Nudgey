# ASSET_MANIFEST_SCHEMA

Machine-readable prototype: `docs/forest/art/forest_asset_manifest.prototype.json`.
Contract: `docs/forest/art/production_assets.json`.
Licence registry: `docs/forest/art/asset_licenses.json`.
Validator: `scripts/forest_asset_audit.py`.

## Top level

| Field | Type | Required | Meaning |
| --- | --- | --- | --- |
| `schemaVersion` | int | yes | Manifest schema version |
| `assetVersion` | string | yes | Art pack version |
| `classification` | enum | yes | `PROTOTYPE` or `APPROVED_PRODUCTION` |
| `releaseApproved` | bool | yes | Must be true only after all approvals |
| `generatedAt` | ISO date | yes | Manifest creation date |
| `assets` | array | yes | File entries |

## Asset entry

| Field | Type | Required | Meaning |
| --- | --- | --- | --- |
| `id` | string | yes | Stable logical ID (`tree.oak.stage_3.composite`) |
| `type` | enum | yes | tree_stage/tree_lod/tree_layer/tree_rig/tree_selection/wildlife_animation/environment/audio |
| `species` | string? | tree/wildlife | Species ID |
| `stage` | int? | tree | Stage 0..5 |
| `layer` | string? | tree | composite/trunk_root/canopy_primary/… |
| `path` | string | yes | Relative runtime/source path |
| `format` | enum | yes | png/webp/json/ogg |
| `width`,`height` | int | visual | Native/runtime pixel dimensions |
| `sourceWidth`,`sourceHeight` | int? | optional | Original authored crop |
| `classification` | enum | yes | `PROTOTYPE`/`APPROVED_PRODUCTION`/`MISSING` |
| `licenseStatus` | enum | yes | `UNREVIEWED`/`APPROVED`/`REJECTED` |
| `hash` | string | yes | SHA-256 of the file |
| `groundAnchor` | [x,y] | visual | Root/ground anchor in frame |
| `renderBounds` | [l,t,r,b] | optional | Runtime render bounds |
| `selectionBounds` | string | optional | JSON selection polygon path |
| `rig` | string | optional | Rig JSON path |
| `lod` | object | optional | Path/width/height |
| `animation` | object | optional | Frames/FPS/atlas/pivot/states |
| `version` | int | yes | Asset revision |
| `origin` | string | yes | Provenance/authoring source |
| `dependsOn` | array | optional | Required layers/rig/audio |
| `acceptance` | string | optional | A1–A8 reference |

## Release rules

- Every production contract ID must exist and be `APPROVED_PRODUCTION` with `licenseStatus=APPROVED`.
- Prototype entries may exist for development but fail the release gate.
- Unknown/missing layers, anchors, rig references or animation frames fail.
- Decoded texture budgets are checked; files are hashed; paths cannot escape the asset root.
- The runtime must be manifest-driven for replacement. The current Compose-resource mapping is a
  prototype integration and is itself a release task: move runtime art to manifest-backed assets or
  generate the manifest mapping at build time without hardcoded per-asset code.
