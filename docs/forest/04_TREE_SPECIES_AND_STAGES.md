# 04 — Tree Species and Stages

| Species | Identity | Stage art |
| --- | --- | --- |
| Oak | Strength, consistency | 0..5 |
| Pine | Resilience, concentration | 0..5 |
| Japanese Maple | Creativity, transformation | 0..5 |
| Cherry Blossom | Mindfulness, appreciation | 0..5 |
| Weeping Willow | Calm, balance | 0..5 |

Six stages: Seed, Sprout, Sapling, Young tree, Mature tree, Fully grown. Each species has a distinct
silhouette; the kit sprites are authored composites, not recolors.

## Current asset status

- 30 stage PNGs are packaged in `feature/forest/src/commonMain/composeResources/drawable`.
- Five 192×192 LODs and 17 environment PNGs are packaged.
- Stage 5 is used for every completed tree; the active tree uses its current stage.
- Early stages are scaled around the root anchor for visibility; the root anchor is 0.5/0.92.
- **Gap:** the specification requests 1024/512/256 native-resolution art and separate
  trunk/canopy layers. The kit source is 384×384 composite crops; no higher-resolution or layered
  masters exist in this repository. Do not describe upscaled crops as native high-resolution art.

## Species unlock/selection

Specified thresholds: Oak 0, Pine 1, Maple 3, Cherry 5, Willow 8 completed trees. The current engine
uses a deterministic five-species rotation and has no persisted active/next species or selection UI.
This is a tracked limitation, not a claim of delivery.
