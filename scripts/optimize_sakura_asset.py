#!/usr/bin/env python3
"""Build a mobile hero cherry from the downloaded sakura GLB.

The source is a 337k-triangle scene containing the tree, dense blossom petals,
pollen, butterflies, a songbird and falling particles. The hero export keeps the
bark and foliage at full detail and simplifies the blossom geometry to a
configurable ratio, replacing the petal atlases with flat material colours.

This is a staging tool: the output remains prototype/hero content until the
source asset's licence and production review are complete.
"""
from __future__ import annotations

import argparse
import os
from pathlib import Path

import numpy as np
import fast_simplification
import trimesh
from trimesh.visual.material import PBRMaterial

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "app/src/main/assets/forest3d/models/sakura_hero.glb"
DEFAULT_INPUT = Path.home() / "Downloads/copse_sakura_living_ultra.glb"

BLOSSOM_COLORS = {
    "Sakura pale blush petals": (0.86, 0.40, 0.53, 1.0),
    "Sakura deeper pink petals": (0.70, 0.20, 0.36, 1.0),
    "Sakura ivory blossoms": (0.96, 0.66, 0.72, 1.0),
}


def simplify(mesh: trimesh.Trimesh, ratio: float) -> trimesh.Trimesh:
    faces = mesh.faces
    target = max(16, int(len(faces) * ratio))
    if target >= len(faces):
        return mesh
    vertices, new_faces = fast_simplification.simplify(
        np.asarray(mesh.vertices, dtype=np.float64),
        np.asarray(faces, dtype=np.int64),
        target_count=target,
    )
    return trimesh.Trimesh(vertices=vertices, faces=new_faces, process=False)


def merge(meshes: list[trimesh.Trimesh], material) -> trimesh.Trimesh | None:
    if not meshes:
        return None
    merged = trimesh.util.concatenate(meshes)
    merged.visual = trimesh.visual.TextureVisuals(material=material)
    return merged


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("input", nargs="?", default=str(DEFAULT_INPUT))
    parser.add_argument("--blossom-ratio", type=float, default=0.18)
    args = parser.parse_args()

    scene = trimesh.load(args.input, force="scene", process=False)
    meshes = scene.dump(concatenate=False)
    bark, leaves = [], []
    blossoms = {key: [] for key in BLOSSOM_COLORS}
    for mesh in meshes:
        material = getattr(mesh.visual, "material", None)
        name = getattr(material, "name", "") or ""
        if name == "Sakura fissured cherry bark | PBR normal":
            bark.append(mesh)
        elif name == "Spring serrated young foliage":
            leaves.append(mesh)
        elif name in BLOSSOM_COLORS:
            blossoms[name].append(mesh)

    if not bark:
        raise SystemExit("No bark meshes found in source asset")

    source_bark_material = bark[0].visual.material
    bark_material = PBRMaterial(
        name="SakuraHeroBark",
        baseColorTexture=(
            source_bark_material.baseColorTexture.resize((512, 512))
            if getattr(source_bark_material, "baseColorTexture", None) is not None else None
        ),
        normalTexture=(
            source_bark_material.normalTexture.resize((512, 512))
            if getattr(source_bark_material, "normalTexture", None) is not None else None
        ),
        roughnessFactor=0.91,
        metallicFactor=0.0,
    )
    out_scene = trimesh.Scene()
    bark_mesh = merge(bark, bark_material)
    out_scene.add_geometry(bark_mesh, geom_name="sakura_hero_bark")

    leaf_color = (0.255, 0.451, 0.251, 1.0)
    leaf_mesh = merge(leaves, PBRMaterial(name="SakuraHeroLeaves", baseColorFactor=leaf_color,
                                         roughnessFactor=0.8, metallicFactor=0.0, doubleSided=True))
    if leaf_mesh is not None:
        out_scene.add_geometry(leaf_mesh, geom_name="sakura_hero_leaves")

    total_before = sum(len(m.faces) for key in blossoms for m in blossoms[key])
    total_after = 0
    for name, group in blossoms.items():
        if not group:
            continue
        simplified = [simplify(m, args.blossom_ratio) for m in group]
        material = PBRMaterial(name=f"SakuraHero_{name.split()[-2]}", baseColorFactor=BLOSSOM_COLORS[name],
                               roughnessFactor=0.76, metallicFactor=0.0, doubleSided=True)
        merged = merge(simplified, material)
        if merged is None:
            continue
        total_after += len(merged.faces)
        out_scene.add_geometry(merged, geom_name=f"sakura_hero_{name.split()[-2].lower()}")
        print(f"  {name}: {sum(len(m.faces) for m in group)} -> {len(merged.faces)} tris")

    out_scene.export(OUT, file_type="glb", include_normals=True)
    print(f"blossoms {total_before} -> {total_after} tris")
    print(f"hero tris {sum(len(g.faces) for g in out_scene.geometry.values())}")
    print(f"{OUT} ({OUT.stat().st_size / 1024 / 1024:.2f} MiB)")


if __name__ == "__main__":
    main()
