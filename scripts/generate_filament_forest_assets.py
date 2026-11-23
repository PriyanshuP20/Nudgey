#!/usr/bin/env python3
"""Generate reproducible prototype GLB/PBR assets for the Filament forest.

This builds real mesh geometry:
  * a branching oak with tapered trunk/branch tubes and alpha-cutout leaf cards;
  * six growth-stage oak variants with different structure/density;
  * a heightfield terrain with grass and moss materials;
  * mossy rock meshes.

Textures are generated deterministically and embedded in the GLBs. These are
prototype assets, not approved production artwork. Re-run from the repo root:

    python3 scripts/generate_filament_forest_assets.py

Outputs to app/src/main/assets/forest3d/models and .../textures.
"""

from __future__ import annotations

import json
import math
import random
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter
import trimesh
from trimesh.visual.material import PBRMaterial
from trimesh.visual.texture import TextureVisuals

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app/src/main/assets/forest3d"
MODELS = ASSETS / "models"
TEXTURES = ASSETS / "textures"
MODELS.mkdir(parents=True, exist_ok=True)
TEXTURES.mkdir(parents=True, exist_ok=True)


def hnoise(x: float, y: float, seed: int = 0) -> float:
    n = (round(x * 1000) * 374761393 + round(y * 1000) * 668265263 + seed * 2246822519) & 0xFFFFFFFF
    n = (n ^ (n >> 13)) * 1274126177 & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def smooth_noise(x: float, y: float, seed: int = 0) -> float:
    xi, yi = math.floor(x), math.floor(y)
    xf, yf = x - xi, y - yi
    u = xf * xf * (3 - 2 * xf)
    v = yf * yf * (3 - 2 * yf)
    a = hnoise(xi, yi, seed)
    b = hnoise(xi + 1, yi, seed)
    c = hnoise(xi, yi + 1, seed)
    d = hnoise(xi + 1, yi + 1, seed)
    return (a * (1 - u) + b * u) * (1 - v) + (c * (1 - u) + d * u) * v


def fbm(x: float, y: float, octaves: int = 4, seed: int = 0) -> float:
    total = 0.0
    amp = 0.5
    freq = 1.0
    norm = 0.0
    for i in range(octaves):
        total += smooth_noise(x * freq, y * freq, seed + i * 17) * amp
        norm += amp
        amp *= 0.5
        freq *= 2.0
    return total / norm


# ---------------------------------------------------------------- textures

def make_bark() -> tuple[Image.Image, Image.Image, Image.Image]:
    w, h = 512, 1024
    rng = random.Random(20261124)
    rgb = np.zeros((h, w, 3), dtype=np.float32)
    base = np.array([92, 65, 43], dtype=np.float32)
    for y in range(h):
        for x in range(w):
            ridges = 0.5 + 0.5 * math.sin(x * 0.16 + math.sin(y * 0.013) * 3.2)
            cracks = max(0.0, math.sin(x * 0.10 + y * 0.007) - 0.72) * 2.2
            n = fbm(x / 34.0, y / 90.0, 4, 7)
            tone = 0.72 + 0.36 * ridges + 0.30 * n - 0.5 * cracks
            moss = max(0.0, (y / h - 0.78) * 3.0) * max(0.0, 0.45 - abs(x / w - 0.5))
            c = base * tone
            c[1] += moss * 34
            c[2] += moss * 8
            rgb[y, x] = np.clip(c, 0, 255)
    # knots
    im = Image.fromarray(rgb.astype(np.uint8), "RGB")
    d = ImageDraw.Draw(im)
    for kx, ky, kr in [(170, 280, 24), (350, 610, 31), (250, 840, 17)]:
        for i in range(5):
            rr = kr - i * 4
            d.ellipse((kx - rr, ky - rr * 2, kx + rr, ky + rr * 2), outline=(44 + i * 8, 31 + i * 6, 21 + i * 4), width=2)
    im = im.filter(ImageFilter.GaussianBlur(0.35))
    # normal map from luminance
    lum = np.array(im.convert("L"), dtype=np.float32) / 255.0
    gy, gx = np.gradient(lum)
    nx = -gx * 5.0
    ny = -gy * 5.0
    nz = np.ones_like(nx)
    length = np.sqrt(nx * nx + ny * ny + nz * nz)
    normal = np.dstack(((nx / length * 0.5 + 0.5), (ny / length * 0.5 + 0.5), (nz / length * 0.5 + 0.5)))
    normal_im = Image.fromarray((normal * 255).astype(np.uint8), "RGB")
    rough = np.clip(0.58 + (1.0 - lum) * 0.32, 0, 1)
    rough_im = Image.fromarray((np.dstack([rough, rough, rough]) * 255).astype(np.uint8), "RGB")
    im.save(TEXTURES / "oak_bark_basecolor.png", optimize=True)
    normal_im.save(TEXTURES / "oak_bark_normal.png", optimize=True)
    rough_im.save(TEXTURES / "oak_bark_roughness.png", optimize=True)
    return im, normal_im, rough_im


def leaf_polygon(cx, cy, length, width, angle, color, veins=True):
    """A lobed oak leaf polygon."""
    pts = []
    steps = 18
    for i in range(steps):
        t = i / (steps - 1)
        # lobed silhouette: wider in the middle, with 4 side lobes
        side = abs(math.sin(t * math.pi * 4.5)) * 0.20 + 0.24
        px = (t - 0.5) * length
        py = side * width
        pts.append((px, py))
    for i in range(steps - 1, -1, -1):
        t = i / (steps - 1)
        side = abs(math.sin(t * math.pi * 4.5)) * 0.20 + 0.24
        pts.append(((t - 0.5) * length, -side * width))
    ca, sa = math.cos(angle), math.sin(angle)
    return [ (cx + x * ca - y * sa, cy + x * sa + y * ca) for x, y in pts ]


def make_leaf_cluster(seed: int = 1, size: int = 512, palette=None) -> Image.Image:
    rng = random.Random(seed)
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    palette = palette or [
        (94, 128, 48), (112, 144, 55), (74, 108, 42), (128, 154, 62),
        (84, 118, 44), (142, 164, 68), (66, 96, 39),
    ]
    cx, cy = size * 0.5, size * 0.52
    for i in range(96):
        a = rng.uniform(0, math.tau)
        r = rng.uniform(0.08, 0.43) * size
        px = cx + math.cos(a) * r * rng.uniform(0.6, 1.0)
        py = cy + math.sin(a) * r * rng.uniform(0.55, 0.9)
        length = rng.uniform(0.10, 0.19) * size
        width = length * rng.uniform(0.30, 0.44)
        angle = rng.uniform(0, math.tau)
        col = rng.choice(palette)
        poly = leaf_polygon(px, py, length, width, angle, col)
        d.polygon(poly, fill=(*col, 238))
        if rng.random() < 0.35:
            # subtle darker vein line
            d.line([(px - math.cos(angle) * length * 0.4, py - math.sin(angle) * length * 0.4),
                    (px + math.cos(angle) * length * 0.4, py + math.sin(angle) * length * 0.4)],
                   fill=(48, 66, 28, 120), width=1)
    # soften only very slightly so alpha cutout keeps crisp leaves
    im = im.filter(ImageFilter.GaussianBlur(0.35))
    return im


def make_leaf_atlas() -> Image.Image:
    im = make_leaf_cluster(7, 512)
    im.save(TEXTURES / "oak_leaf_cluster.png", optimize=True)
    return im


def make_grass() -> tuple[Image.Image, Image.Image]:
    w = h = 1024
    rng = random.Random(44)
    rgb = np.zeros((h, w, 3), dtype=np.float32)
    for y in range(h):
        for x in range(w):
            n = fbm(x / 30.0, y / 30.0, 4, 11)
            n2 = fbm(x / 8.0, y / 8.0, 2, 4)
            base = np.array([58, 92, 40], dtype=np.float32)
            c = base * (0.58 + 0.55 * n + 0.18 * n2)
            # dry blades / soil flecks
            if hnoise(x / 2, y / 2, 5) > 0.985:
                c = np.array([125, 103, 59], dtype=np.float32)
            rgb[y, x] = np.clip(c, 0, 255)
    im = Image.fromarray(rgb.astype(np.uint8), "RGB")
    # small blade strokes
    d = ImageDraw.Draw(im)
    for i in range(4000):
        x = rng.uniform(0, w)
        y = rng.uniform(0, h)
        l = rng.uniform(2, 6)
        c = tuple(int(v) for v in (rng.randint(50, 90), rng.randint(85, 135), rng.randint(35, 60)))
        d.line([(x, y), (x + rng.uniform(-2, 2), y - l)], fill=c, width=1)
    im = im.filter(ImageFilter.GaussianBlur(0.3))
    lum = np.array(im.convert("L"), dtype=np.float32) / 255.0
    gy, gx = np.gradient(lum)
    nx, ny, nz = -gx * 3.0, -gy * 3.0, np.ones_like(gx)
    ln = np.sqrt(nx * nx + ny * ny + nz * nz)
    normal = np.dstack((nx / ln * 0.5 + 0.5, ny / ln * 0.5 + 0.5, nz / ln * 0.5 + 0.5))
    nim = Image.fromarray((normal * 255).astype(np.uint8), "RGB")
    im.save(TEXTURES / "forest_ground_basecolor.png", optimize=True)
    nim.save(TEXTURES / "forest_ground_normal.png", optimize=True)
    return im, nim


def make_rock_texture() -> tuple[Image.Image, Image.Image]:
    w = h = 512
    rgb = np.zeros((h, w, 3), dtype=np.float32)
    for y in range(h):
        for x in range(w):
            n = fbm(x / 20.0, y / 20.0, 4, 21)
            c = np.array([82, 86, 70], dtype=np.float32) * (0.62 + 0.55 * n)
            moss = max(0.0, fbm(x / 40.0, y / 40.0, 3, 8) - 0.52) * 2.2
            c[1] += moss * 38
            c[0] -= moss * 8
            rgb[y, x] = np.clip(c, 0, 255)
    im = Image.fromarray(rgb.astype(np.uint8), "RGB")
    im.save(TEXTURES / "rock_moss_basecolor.png", optimize=True)
    return im


# ---------------------------------------------------------------- mesh helpers

def tube(points, radii, sections=8, uv_scale=(1.0, 1.0)):
    """Build a tapered tube with UVs around/along the path."""
    points = np.asarray(points, dtype=np.float64)
    radii = np.asarray(radii, dtype=np.float64)
    n = len(points)
    verts = []
    uvs = []
    for i in range(n):
        if i == 0:
            tangent = points[1] - points[0]
        elif i == n - 1:
            tangent = points[-1] - points[-2]
        else:
            tangent = points[i + 1] - points[i - 1]
        tangent = tangent / (np.linalg.norm(tangent) + 1e-9)
        up = np.array([0.0, 1.0, 0.0])
        if abs(np.dot(tangent, up)) > 0.92:
            up = np.array([1.0, 0.0, 0.0])
        side = np.cross(tangent, up)
        side = side / (np.linalg.norm(side) + 1e-9)
        other = np.cross(tangent, side)
        for s in range(sections):
            a = math.tau * s / sections
            off = side * math.cos(a) * radii[i] + other * math.sin(a) * radii[i]
            verts.append(points[i] + off)
            uvs.append((s / sections * uv_scale[0], (i / (n - 1)) * uv_scale[1]))
    faces = []
    for i in range(n - 1):
        for s in range(sections):
            a = i * sections + s
            b = i * sections + (s + 1) % sections
            c = (i + 1) * sections + s
            d = (i + 1) * sections + (s + 1) % sections
            faces.append([a, c, b])
            faces.append([b, c, d])
    return np.asarray(verts), np.asarray(faces), np.asarray(uvs)


def catmull(points, t):
    """Simple quadratic-ish interpolation through points."""
    if len(points) == 2:
        p = np.asarray(points[0]) * (1 - t) + np.asarray(points[1]) * t
        return p
    # piecewise linear with a smooth midpoint is enough for branch curves
    seg = min(int(t * (len(points) - 1)), len(points) - 2)
    local = t * (len(points) - 1) - seg
    p0 = np.asarray(points[seg])
    p1 = np.asarray(points[seg + 1])
    return p0 * (1 - local) + p1 * local


def branch_path(start, direction, length, curve, steps=4):
    start = np.asarray(start, dtype=np.float64)
    direction = np.asarray(direction, dtype=np.float64)
    direction = direction / (np.linalg.norm(direction) + 1e-9)
    pts = [start]
    for i in range(1, steps + 1):
        t = i / steps
        # curve upward/outward gradually
        dir_i = direction + np.array([0, curve * t, 0])
        dir_i = dir_i / (np.linalg.norm(dir_i) + 1e-9)
        pts.append(pts[-1] + dir_i * (length / steps))
    return np.asarray(pts)


def leaf_cards(centers, scales, rng):
    verts = []
    faces = []
    uvs = []
    for center, scale in zip(centers, scales):
        for k in range(2):
            angle = rng.uniform(0, math.tau)
            tilt = rng.uniform(0.3, 1.2)
            # make a card basis from random spherical orientation
            n = np.array([math.sin(tilt) * math.cos(angle), math.cos(tilt), math.sin(tilt) * math.sin(angle)])
            n = n / (np.linalg.norm(n) + 1e-9)
            up = np.array([0, 1, 0])
            if abs(np.dot(n, up)) > 0.95:
                up = np.array([1, 0, 0])
            right = np.cross(up, n)
            right = right / (np.linalg.norm(right) + 1e-9)
            up2 = np.cross(n, right)
            c = np.asarray(center) + n * rng.uniform(-0.12, 0.12) * scale
            hw = scale * rng.uniform(0.48, 0.64)
            hh = hw * rng.uniform(0.8, 1.1)
            base = len(verts)
            for dx, dy in [(-1, -1), (1, -1), (1, 1), (-1, 1)]:
                verts.append(c + right * dx * hw + up2 * dy * hh)
            uvs.extend([(0, 1), (1, 1), (1, 0), (0, 0)])
            faces.extend([[base, base + 1, base + 2], [base, base + 2, base + 3]])
    return np.asarray(verts), np.asarray(faces), np.asarray(uvs)


def build_oak(stage: int, seed: int = 20261124):
    rng = random.Random(seed + stage * 97)
    scale = [0.16, 0.32, 0.55, 0.78, 0.92, 1.0][stage]
    trunk_h = [0.28, 0.58, 1.25, 2.55, 3.85, 4.9][stage]
    trunk_r = [0.045, 0.065, 0.10, 0.16, 0.23, 0.29][stage]
    primary = [0, 0, 3, 6, 10, 14][stage]
    secondary_per = [0, 0, 2, 2, 3, 3][stage]
    cards_per_tip = [4, 8, 12, 15, 18, 22][stage]
    tree_v, tree_f, tree_uv = [], [], []
    trunk_pts = []
    for i in range(7):
        t = i / 6
        trunk_pts.append([math.sin(t * 2.2) * 0.06 * scale, t * trunk_h, math.cos(t * 1.7) * 0.04 * scale])
    trunk_pts = np.asarray(trunk_pts)
    radii = np.linspace(trunk_r, trunk_r * 0.28, 7)
    v, f, uv = tube(trunk_pts, radii, 10, uv_scale=(2.0, 4.0))
    tree_v.append(v); tree_f.append(f); tree_uv.append(uv)
    tips = []
    for k in range(6 if stage >= 2 else 3):
        a = k / (6 if stage >= 2 else 3) * math.tau + 0.2
        root_pts = branch_path(
            (0, 0.05, 0),
            (math.cos(a), -0.32, math.sin(a)),
            0.55 * scale, -0.1, 3,
        )
        v, f, uv = tube(root_pts, np.linspace(trunk_r * 0.62, 0.012 * scale, len(root_pts)), 6, (1.5, 2.0))
        tree_v.append(v); tree_f.append(f); tree_uv.append(uv)
    for b in range(primary):
        h = trunk_h * (0.35 + 0.52 * (b + 0.5) / max(1, primary))
        a = b * 2.3999632 + rng.uniform(-0.25, 0.25)
        out = 0.55 + rng.uniform(0.0, 0.45)
        direction = (math.cos(a) * out, 0.45 + rng.uniform(-0.1, 0.3), math.sin(a) * out)
        length = (1.0 + rng.uniform(0.0, 0.55)) * scale
        path = branch_path((0, h, 0), direction, length, 0.55, 4)
        rad = np.linspace(trunk_r * 0.40, trunk_r * 0.10, len(path))
        v, f, uv = tube(path, rad, 7, (1.2, 2.2))
        tree_v.append(v); tree_f.append(f); tree_uv.append(uv)
        tip = path[-1]
        tips.append(tip)
        for s in range(secondary_per):
            sa = a + (s - (secondary_per - 1) / 2) * 0.55 + rng.uniform(-0.2, 0.2)
            sd = (math.cos(sa), rng.uniform(0.45, 0.9), math.sin(sa))
            spath = branch_path(tip, sd, length * rng.uniform(0.45, 0.7), 0.35, 3)
            srad = np.linspace(trunk_r * 0.11, trunk_r * 0.035, len(spath))
            v, f, uv = tube(spath, srad, 5, (1.0, 1.5))
            tree_v.append(v); tree_f.append(f); tree_uv.append(uv)
            tips.append(spath[-1])
    centers = []
    scales = []
    crown_y = trunk_h * 0.78
    for tip in tips:
        for _ in range(max(1, cards_per_tip // 2)):
            centers.append(tip + np.array([rng.uniform(-0.35, 0.35), rng.uniform(-0.18, 0.28), rng.uniform(-0.35, 0.35)]) * scale)
            scales.append(rng.uniform(0.38, 0.62) * scale)
    for _ in range(max(8, cards_per_tip * max(1, primary))):
        a = rng.uniform(0, math.tau)
        r = math.sqrt(rng.random()) * 1.45 * scale
        centers.append(np.array([math.cos(a) * r, crown_y + rng.uniform(-0.55, 0.7) * scale, math.sin(a) * r]))
        scales.append(rng.uniform(0.42, 0.70) * scale)
    lv, lf, luv = leaf_cards(centers, scales, rng)
    tv = np.vstack(tree_v)
    tf = np.vstack([f + sum(len(x) for x in tree_v[:i]) for i, f in enumerate(tree_f)])
    tuv = np.vstack(tree_uv)
    return tv, tf, tuv, lv, lf, luv


def export_oak(stage, bark, leaf):
    tv, tf, tuv, lv, lf, luv = build_oak(stage)
    bark_mat = PBRMaterial(
        name=f"OakBarkStage{stage}",
        baseColorTexture=bark[0],
        normalTexture=bark[1],
        roughnessFactor=0.88,
        metallicFactor=0.0,
        doubleSided=True,
    )
    leaf_mat = PBRMaterial(
        name=f"OakLeavesStage{stage}",
        baseColorTexture=leaf,
        alphaMode="MASK",
        alphaCutoff=0.35,
        doubleSided=True,
        roughnessFactor=0.68,
        metallicFactor=0.0,
    )
    bark_mesh = trimesh.Trimesh(
        vertices=tv, faces=tf, vertex_normals=None,
        visual=TextureVisuals(uv=tuv, material=bark_mat), process=False,
    )
    leaf_mesh = trimesh.Trimesh(
        vertices=lv, faces=lf, vertex_normals=None,
        visual=TextureVisuals(uv=luv, material=leaf_mat), process=False,
    )
    _ = bark_mesh.vertex_normals
    _ = leaf_mesh.vertex_normals
    scene = trimesh.Scene()
    scene.add_geometry(bark_mesh, geom_name=f"oak_{stage}_bark")
    scene.add_geometry(leaf_mesh, geom_name=f"oak_{stage}_leaves")
    out = MODELS / f"oak_stage_{stage}.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, "
          f"{len(tv) + len(lv)} verts, {len(tf) + len(lf)} tris")
    return out


def build_terrain(grass, rock_tex):
    size = 40.0
    n = 150
    verts = []
    faces = []
    uvs = []
    for iy in range(n + 1):
        for ix in range(n + 1):
            x = (ix / n - 0.5) * size
            z = (iy / n - 0.5) * size
            r = math.sqrt(x * x + z * z)
            h = 0.22 * math.sin(x * 0.28 + 0.4) * math.cos(z * 0.24 - 0.2)
            h += 0.45 * math.exp(-((x - 7) ** 2 + (z - 3) ** 2) / 26.0)
            h -= 0.65 * math.exp(-((x + 8) ** 2 + (z + 7) ** 2) / 20.0)
            h -= max(0.0, r - 15.0) * 0.18
            verts.append((x, h, z))
            uvs.append((ix / n * 8.0, iy / n * 8.0))
    for iy in range(n):
        for ix in range(n):
            a = iy * (n + 1) + ix
            b = a + 1
            c = a + n + 1
            d = c + 1
            faces.append((a, c, b))
            faces.append((b, c, d))
    mat = PBRMaterial(
        name="ForestGround",
        baseColorTexture=grass[0],
        normalTexture=grass[1],
        roughnessFactor=0.96,
        metallicFactor=0.0,
        doubleSided=True,
    )
    terrain = trimesh.Trimesh(
        vertices=np.asarray(verts), faces=np.asarray(faces),
        visual=TextureVisuals(uv=np.asarray(uvs), material=mat), process=False,
    )
    _ = terrain.vertex_normals
    scene = trimesh.Scene()
    scene.add_geometry(terrain, geom_name="terrain")

    rock_mat = PBRMaterial(name="MossRock", baseColorTexture=rock_tex, roughnessFactor=0.92, metallicFactor=0.0, doubleSided=True)
    rng = random.Random(901)
    for i in range(9):
        base = trimesh.creation.icosphere(subdivisions=2, radius=1.0)
        verts_r = np.array(base.vertices, dtype=np.float64)
        # deterministic lumpy displacement
        for j in range(len(verts_r)):
            p = verts_r[j]
            nval = 0.82 + 0.28 * hnoise(p[0] * 3 + i, p[2] * 3 + i * 2, 12)
            verts_r[j] = p * nval
        # spherical UVs
        uvs_r = []
        for p in verts_r:
            u = 0.5 + math.atan2(p[2], p[0]) / math.tau
            v = 0.5 - math.asin(np.clip(p[1] / (np.linalg.norm(p) + 1e-9), -1, 1)) / math.pi
            uvs_r.append((u, v))
        mesh = trimesh.Trimesh(
            vertices=verts_r, faces=base.faces,
            visual=TextureVisuals(uv=np.asarray(uvs_r), material=rock_mat), process=False,
        )
        angle = rng.uniform(0, math.tau)
        radius = rng.uniform(7.0, 15.0)
        sx, sy, sz = rng.uniform(0.8, 2.2), rng.uniform(0.5, 1.5), rng.uniform(0.8, 2.0)
        mesh.apply_scale((sx, sy, sz))
        mesh.apply_translation((math.cos(angle) * radius, 0.2 + sy * 0.2, math.sin(angle) * radius))
        _ = mesh.vertex_normals
        scene.add_geometry(mesh, geom_name=f"rock_{i}")
    out = MODELS / "forest_terrain.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB")
    return out


def main():
    print("Generating PBR textures...")
    bark = make_bark()
    leaf = make_leaf_atlas()
    grass = make_grass()
    rock_tex = make_rock_texture()
    print("Generating oak stages...")
    for stage in range(6):
        export_oak(stage, bark, leaf)
    print("Generating terrain...")
    build_terrain(grass, rock_tex)
    meta = {
        "schemaVersion": 1,
        "classification": "PROTOTYPE",
        "generator": "scripts/generate_filament_forest_assets.py",
        "species": ["oak"],
        "stages": 6,
        "treeFiles": [f"oak_stage_{i}.glb" for i in range(6)],
        "terrain": "forest_terrain.glb",
        "textures": [
            "oak_bark_basecolor.png", "oak_bark_normal.png", "oak_bark_roughness.png",
            "oak_leaf_cluster.png", "forest_ground_basecolor.png",
            "forest_ground_normal.png", "rock_moss_basecolor.png",
        ],
    }
    (MODELS / "manifest.json").write_text(json.dumps(meta, indent=2) + "\n")
    print("done")


if __name__ == "__main__":
    main()
