# TREE_RIG_SPECIFICATION

## Rules

- The rig is authored metadata; it is not generated at runtime from the sprite.
- Each branch node has a parent, a pivot in 1024-frame coordinates, a length/angle limit, a wind
  weight and optional foliage attachments.
- The root/trunk base is fixed at the ground anchor; no node may translate the root.
- Parent-child transforms are hierarchical; child rotations inherit parent motion.
- Wind is a smoothed global gust value multiplied by per-node weight and species response.
- Stage transitions use a crossfade or an authored growth sequence; a rig may not move the root.

## Required fields

| Field | Type | Notes |
| --- | --- | --- |
| `schemaVersion` | int | Rig schema version |
| `assetId` | string | Matches the stage asset ID |
| `frame` | int | 1024 |
| `groundAnchor` | [x,y] | 0.5, 0.92 |
| `species` | string | oak/pine/maple/cherry/willow |
| `stage` | int | 0..5 |
| `status` | enum | `AUTHORED`/`TEMPLATE`; release requires `AUTHORED` |
| `wind` | object | direction/base intensity/gust/max displacement |
| `nodes` | array | branch nodes |
| `parts` | array | layer-to-node attachments |
| `crossfade` | object | stage transition duration/reduced-motion behavior |
| `selectionBounds` | string | path to JSON bounds |

Node fields: `id`, `parentId`, `pivot` [x,y], `restAngle`, `minAngle`, `maxAngle`, `windWeight`,
`kind` (`trunk`/`branch`/`canopy`/`root`), optional `foliageLayer`.

## Example (template, not an authored asset)

```json
{
  "schemaVersion": 1,
  "assetId": "tree.oak.stage_4",
  "frame": 1024,
  "groundAnchor": [0.5, 0.92],
  "species": "oak",
  "stage": 4,
  "status": "TEMPLATE",
  "wind": {
    "directionDegrees": 12,
    "baseIntensity": 0.35,
    "gustIntensity": 0.65,
    "maxDisplacementPx": 18
  },
  "nodes": [
    {"id": "root", "parentId": null, "pivot": [512, 942], "restAngle": 0, "windWeight": 0, "kind": "root"},
    {"id": "trunk", "parentId": "root", "pivot": [512, 942], "restAngle": 0, "minAngle": -2, "maxAngle": 2, "windWeight": 0.05, "kind": "trunk"},
    {"id": "canopy_a", "parentId": "trunk", "pivot": [512, 620], "restAngle": 0, "minAngle": -3, "maxAngle": 3, "windWeight": 0.8, "kind": "canopy"}
  ],
  "parts": [
    {"layer": "trunk_root", "nodeId": "trunk"},
    {"layer": "canopy_primary", "nodeId": "canopy_a"}
  ],
  "crossfade": {"durationMs": 550, "reducedMotionMs": 0}
}
```

## Validation

- JSON schema valid; all parent IDs exist; no cycles; pivots in frame; angles ordered.
- Root pivot equals the ground anchor; root wind weight zero.
- Every required layer is attached or explicitly absent.
- `status` must be `AUTHORED`; `ASSET_VALIDATION_REPORT` and release gate must pass.
- Current repository has **no authored rigs**; this example is a contract template only.
