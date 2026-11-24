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

## Hero sakura asset

The downloaded `copse_sakura_living_ultra.glb` (14.6 MB, 337k tris) is converted to a
81,991-triangle, 4.56 MB, five-draw hero with `scripts/optimize_sakura_asset.py`. It is not
shipped unchanged. See `docs/forest/SAKURA_HERO_ASSET.md`.

```bash
python3 -m venv --system-site-packages /tmp/forest-venv
/tmp/forest-venv/bin/pip install fast-simplification
/tmp/forest-venv/bin/python scripts/optimize_sakura_asset.py --blossom-ratio 0.18
```

## Custom materials

Requires Filament `matc`:

```bash
matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_leaf.filamat scripts/forest_leaf.mat

matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_falling_leaf.filamat scripts/forest_falling_leaf.mat

matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_petal_solid.filamat scripts/forest_petal_solid.mat
```

The compiled `.filamat` files are committed so Android builds do not require host Filament tools.
