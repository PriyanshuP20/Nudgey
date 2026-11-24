# Forest asset pipeline (prototype)

All Filament forest artwork is generated procedurally. It is **prototype** content and is not
approved production art.

## Trees and environment

```bash
python3 scripts/generate_filament_forest_assets.py
```

Outputs to `app/src/main/assets/forest3d/models/` and `.../textures/`:

- `oak|pine|birch|maple|cherry_stage_0..5.glb`
- `*_stage_5_lod.glb` (completed-tree LOD)
- `forest_terrain.glb`, `forest_undergrowth.glb`, `forest_distant.glb`
- `forest_water.glb`, `forest_shadow.glb`, `forest_active_ring.glb`, `forest_petal.glb`
- embedded PNG textures inside each GLB plus source textures for runtime materials

The script also writes `models/manifest.json`.

## Sky and IBL

Requires Filament 1.81 host tools (`cmgen`). Generated from a procedural HDR equirectangular map:

```bash
python3 scripts/generate_forest_sky.py /path/to/filament/bin/cmgen
```

Outputs `env/forest_ibl.ktx` and `env/forest_skybox.ktx` (256 px base).

## Cherry hero asset

The shipped cherry hero comes from the `Copse_Cinematic_Cherry_Filament` pack generated with
ChatGPT. Copy its mobile GLB into the app assets:

```bash
cp ~/Downloads/Copse_Cinematic_Cherry_Filament/assets/copse_sakura_living_mobile.glb \
  app/src/main/assets/forest3d/models/
```

The pack also contains `hero` (127k tris) and `ultra` (337k tris) variants. The mobile 38k-triangle
variant is the runtime choice; the others are retained in the source pack only. See
`docs/forest/SAKURA_HERO_ASSET.md` and `docs/forest/sakura-pack/`.

## Ancient oak showcase

The `Copse_Ancient_Oak_Filament_Ultra` pack contributes one completed-oak showcase:

```bash
cp ~/Downloads/Copse_Ancient_Oak_Filament_Ultra/assets/copse_ancient_oak_ultra.glb \
  app/src/main/assets/forest3d/models/
```

It is a 436k-triangle, 806-mesh, 14.4 MB asset with a 12-second animation. It is used for one oak
only and must move behind a quality tier before release. See `docs/forest/OAK_HERO_ASSET.md`.

## Environment systems

- `forest_water.mat` — animated water normals; compile with `matc`.
- `forest_petal_solid.mat` — unlit flat hero-petal material.
- `forest_butterfly.glb` — six ambient butterflies are CPU-instanced by the app.
- `generate_forest_sky.py` now emits both day and night HDR skies/IBLs.

## Custom materials

Requires Filament `matc`:

```bash
matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_leaf.filamat scripts/forest_leaf.mat

matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_falling_leaf.filamat scripts/forest_falling_leaf.mat

matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_petal_solid.filamat scripts/forest_petal_solid.mat

matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_water.filamat scripts/forest_water.mat
```

The compiled `.filamat` files are committed so Android builds do not require host Filament tools.
