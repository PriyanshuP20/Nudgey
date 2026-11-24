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

SPECIES = {
    "oak":    dict(height=1.00, radius=1.00, spread=1.00, crown=1.00, primary=1.00, up=0.45, needle=False,
                   bark=(92, 65, 43),
                   palette=[(96, 132, 52), (117, 151, 62), (82, 116, 46), (132, 162, 70), (90, 124, 50)]),
    "pine":   dict(height=1.38, radius=0.78, spread=0.62, crown=0.52, primary=1.25, up=0.20, needle=True,
                   bark=(64, 47, 34),
                   palette=[(45, 76, 38), (58, 92, 45), (38, 64, 33), (70, 105, 54)]),
    "birch":  dict(height=1.14, radius=0.64, spread=0.82, crown=0.78, primary=0.92, up=0.62, needle=False,
                   bark=(198, 193, 174),
                   palette=[(119, 154, 72), (145, 174, 84), (102, 139, 62), (160, 185, 96), (128, 160, 76)]),
    "maple":  dict(height=1.02, radius=1.06, spread=1.08, crown=1.10, primary=1.05, up=0.42, needle=False,
                   bark=(83, 59, 44),
                   palette=[(177, 91, 38), (201, 112, 43), (142, 67, 31), (211, 139, 54), (162, 79, 30)]),
    "cherry": dict(height=0.94, radius=0.86, spread=0.98, crown=1.06, primary=0.98, up=0.48, needle=False,
                   bark=(76, 50, 42),
                   palette=[(232, 158, 184), (246, 186, 205), (209, 128, 157), (250, 204, 219), (224, 142, 173)]),
}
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

def make_bark(base_color=(92, 65, 43), name="oak") -> tuple[Image.Image, Image.Image, Image.Image]:
    w, h = 512, 1024
    rng = random.Random(20261124)
    rgb = np.zeros((h, w, 3), dtype=np.float32)
    base = np.array(base_color, dtype=np.float32)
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
    im.save(TEXTURES / f"{name}_bark_basecolor.png", optimize=True)
    normal_im.save(TEXTURES / f"{name}_bark_normal.png", optimize=True)
    rough_im.save(TEXTURES / f"{name}_bark_roughness.png", optimize=True)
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


def make_leaf_cluster(seed: int = 1, size: int = 512, palette=None, needles: bool = False) -> Image.Image:
    rng = random.Random(seed)
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    palette = palette or [
        (94, 128, 48), (112, 144, 55), (74, 108, 42), (128, 154, 62),
        (84, 118, 44), (142, 164, 68), (66, 96, 39),
    ]
    cx, cy = size * 0.5, size * 0.52
    if needles:
        for i in range(620):
            a = rng.uniform(0, math.tau)
            r = rng.uniform(0.06, 0.46) * size
            x = cx + math.cos(a) * r
            y = cy + math.sin(a) * r * 0.9
            ln = rng.uniform(0.05, 0.14) * size
            ang = a + rng.uniform(-0.5, 0.5)
            col = rng.choice(palette)
            d.line([(x, y), (x + math.cos(ang) * ln, y + math.sin(ang) * ln)],
                   fill=(*col, 236), width=rng.choice([1, 2]))
    for i in range(0 if needles else 96):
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


def make_leaf_atlas(name="oak", palette=None, needles=False) -> Image.Image:
    im = make_leaf_cluster(7 + sum(map(ord, name)), 512, palette=palette, needles=needles)
    im.save(TEXTURES / f"{name}_leaf_cluster.png", optimize=True)
    return im


def make_grass() -> tuple[Image.Image, Image.Image]:
    w = h = 1024
    rng = random.Random(44)
    rgb = np.zeros((h, w, 3), dtype=np.float32)
    for y in range(h):
        for x in range(w):
            n = fbm(x / 30.0, y / 30.0, 4, 11)
            n2 = fbm(x / 8.0, y / 8.0, 2, 4)
            base = np.array([50, 76, 39], dtype=np.float32)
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


def make_grass_tuft_texture() -> Image.Image:
    size = 256
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    rng = random.Random(73)
    for i in range(26):
        base_x = size * 0.5 + rng.uniform(-0.20, 0.20) * size
        height = rng.uniform(0.40, 0.92) * size
        bend = rng.uniform(-0.25, 0.25) * size
        width = rng.uniform(1.5, 4.0)
        green = (rng.randint(66, 110), rng.randint(108, 158), rng.randint(42, 72), 245)
        tip = (min(255, green[0] + 26), min(255, green[1] + 32), green[2], 245)
        points = []
        for step in range(9):
            t = step / 8
            x = base_x + bend * t * t + math.sin(t * 5.2 + i) * 3.0
            y = size - 2 - height * t
            points.append((x, y))
        for j in range(len(points) - 1):
            t = j / max(1, len(points) - 1)
            col = tuple(int(green[k] * (1 - t) + tip[k] * t) for k in range(4))
            d.line([points[j], points[j + 1]], fill=col, width=max(1, int(width * (1.0 - t * 0.75))))
    im = im.filter(ImageFilter.GaussianBlur(0.35))
    im.save(TEXTURES / "forest_grass_tuft.png", optimize=True)
    return im


def make_flower_texture() -> Image.Image:
    size = 128
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    rng = random.Random(91)
    # stem and two leaves
    d.line([(size * 0.5, size - 2), (size * 0.5 + 2, size * 0.32)], fill=(66, 104, 44, 245), width=3)
    d.ellipse((size * 0.42, size * 0.62, size * 0.62, size * 0.72), fill=(74, 116, 48, 235))
    # five-petal blossom
    cx, cy = size * 0.5, size * 0.26
    petal = [(250, 205, 214), (255, 227, 146), (244, 166, 195), (230, 236, 250)]
    for i in range(5):
        a = i / 5 * math.tau
        px = cx + math.cos(a) * size * 0.105
        py = cy + math.sin(a) * size * 0.09
        r = size * 0.085
        d.ellipse((px - r, py - r, px + r, py + r), fill=(*rng.choice(petal), 235))
    d.ellipse((cx - 8, cy - 8, cx + 8, cy + 8), fill=(247, 201, 86, 255))
    im = im.filter(ImageFilter.GaussianBlur(0.25))
    im.save(TEXTURES / "forest_flower.png", optimize=True)
    return im


def make_water_normal() -> Image.Image:
    size = 512
    rng = random.Random(33)
    arr = np.zeros((size, size, 2), dtype=np.float32)
    for i in range(9):
        freq = 1.5 * (i + 1)
        amp = 1.0 / (i + 1)
        phase = rng.uniform(0, math.tau)
        yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
        arr[..., 0] += amp * np.cos((xx / size * freq + yy / size * freq * 0.6) * math.tau + phase)
        arr[..., 1] += amp * np.sin((xx / size * freq * 0.7 - yy / size * freq) * math.tau + phase * 0.7)
    nx, ny, nz = arr[..., 0] * 0.06, arr[..., 1] * 0.06, np.ones_like(arr[..., 0])
    ln = np.sqrt(nx * nx + ny * ny + nz * nz)
    normal = np.dstack((nx / ln * 0.5 + 0.5, ny / ln * 0.5 + 0.5, nz / ln * 0.5 + 0.5))
    im = Image.fromarray((normal * 255).astype(np.uint8), "RGB")
    im.save(TEXTURES / "forest_water_normal.png", optimize=True)
    return im


def make_canopy_texture() -> Image.Image:
    size = 512
    rng = random.Random(37)
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    n = np.zeros((size, size), dtype=np.float32)
    for i in range(4):
        n += (0.5 + 0.5 * np.sin(xx / size * (7 + i * 5) + yy / size * (5 + i * 3) + i * 1.7)) * (0.5 ** i)
    n = (n - n.min()) / (n.max() - n.min())
    dark = np.array([34, 58, 33], dtype=np.float32)
    light = np.array([112, 142, 66], dtype=np.float32)
    rgb = dark * (1 - n[..., None]) + light * n[..., None]
    # small leaf flecks keep the distant canopy from looking like flat cloth
    for _ in range(2600):
        x, y = rng.randrange(size), rng.randrange(size)
        r = rng.randint(2, 7)
        c = rng.choice([(44, 72, 38), (78, 106, 50), (60, 90, 44), (96, 126, 58)])
        y0, y1 = max(0, y - r), min(size, y + r)
        x0, x1 = max(0, x - r), min(size, x + r)
        rgb[y0:y1, x0:x1] = np.array(c, dtype=np.float32) * (0.85 + 0.15 * rng.random())
    im = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB")
    im = im.filter(ImageFilter.GaussianBlur(0.6))
    im.save(TEXTURES / "forest_canopy.png", optimize=True)
    return im


def make_petal_texture() -> Image.Image:
    size = 128
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for i in range(30, 0, -1):
        t = i / 30
        w = size * 0.34 * t
        h = size * 0.46 * t
        col = (int(246 - 24 * t), int(178 + 34 * t), int(198 + 26 * t), int(80 + 175 * (1 - t)))
        d.ellipse((size / 2 - w, size / 2 - h, size / 2 + w, size / 2 + h), fill=col)
    # notch at the tip
    d.polygon([(size * 0.43, size * 0.08), (size * 0.50, size * 0.20), (size * 0.57, size * 0.08)], fill=(0, 0, 0, 0))
    im.save(TEXTURES / "forest_petal.png", optimize=True)
    return im


def make_litter_texture() -> Image.Image:
    size = 512
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    rng = random.Random(121)
    for _ in range(420):
        x, y = rng.uniform(0, size), rng.uniform(0, size)
        w = rng.uniform(3, 11)
        h = w * rng.uniform(0.35, 0.7)
        angle = rng.uniform(0, math.tau)
        pts = []
        for k in range(4):
            a = angle + k * math.pi / 2
            pts.append((x + math.cos(a) * w, y + math.sin(a) * h))
        col = rng.choice([(92, 74, 42), (120, 94, 50), (76, 92, 44), (132, 106, 58), (64, 66, 38)])
        d.polygon(pts, fill=(*col, 220))
    im = im.filter(ImageFilter.GaussianBlur(0.3))
    im.save(TEXTURES / "forest_litter.png", optimize=True)
    return im


def make_moss_texture() -> Image.Image:
    size = 256
    rng = random.Random(131)
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for _ in range(900):
        x = rng.uniform(0.15, 0.85) * size
        y = rng.uniform(0.15, 0.85) * size
        r = rng.uniform(1.5, 5.0)
        col = rng.choice([(46, 78, 36), (58, 94, 42), (66, 104, 46), (40, 68, 34)])
        d.ellipse((x - r, y - r, x + r, y + r), fill=(*col, 225))
    im = im.filter(ImageFilter.GaussianBlur(0.5))
    im.save(TEXTURES / "forest_moss.png", optimize=True)
    return im


def make_shadow_blob() -> Image.Image:
    size = 256
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    d = np.sqrt((xx - size / 2) ** 2 + (yy - size / 2) ** 2) / (size / 2)
    alpha = np.clip((1.0 - d) ** 1.8, 0.0, 1.0) * 0.62
    rgba = np.zeros((size, size, 4), dtype=np.uint8)
    rgba[..., 0:3] = 7
    rgba[..., 3] = (alpha * 255).astype(np.uint8)
    im = Image.fromarray(rgba, "RGBA")
    im.save(TEXTURES / "forest_shadow_blob.png", optimize=True)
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
            faces.extend([
        [base, base + 1, base + 2], [base, base + 2, base + 3],
        [base, base + 2, base + 1], [base, base + 3, base + 2],
    ])
    return np.asarray(verts), np.asarray(faces), np.asarray(uvs)


def build_tree(species: str, stage: int, seed: int = 20261124, lod: bool = False):
    cfg = SPECIES[species]
    rng = random.Random(seed + stage * 97 + sum(map(ord, species)))
    scale = [0.16, 0.32, 0.55, 0.78, 0.92, 1.0][stage]
    trunk_h = [0.28, 0.58, 1.25, 2.55, 3.85, 4.9][stage] * cfg["height"]
    trunk_r = [0.045, 0.065, 0.10, 0.16, 0.23, 0.29][stage] * cfg["radius"]
    primary = max(0, round([0, 0, 3, 6, 10, 14][stage] * cfg["primary"]))
    secondary_per = [0, 0, 2, 2, 3, 3][stage]
    tip_leaf_counts = [0, 1, 2, 2, 3, 3][stage]
    if lod:
        tip_leaf_counts = max(0, tip_leaf_counts - 1)
    crown_cards = [8, 12, 22, 34, 48, 64][stage]
    if lod:
        crown_cards = max(6, (crown_cards * 9) // 16)
    tree_v, tree_f, tree_uv = [], [], []
    trunk_pts = []
    for i in range(7):
        t = i / 6
        trunk_pts.append([math.sin(t * 2.2) * 0.06 * scale, t * trunk_h, math.cos(t * 1.7) * 0.04 * scale])
    trunk_pts = np.asarray(trunk_pts)
    radii = np.linspace(trunk_r, trunk_r * 0.28, 7)
    v, f, uv = tube(trunk_pts, radii, 7 if lod else 10, uv_scale=(2.0, 4.0))
    tree_v.append(v); tree_f.append(f); tree_uv.append(uv)
    tips = []
    for k in range(6 if stage >= 2 else 3):
        a = k / (6 if stage >= 2 else 3) * math.tau + 0.2
        root_pts = branch_path(
            (0, 0.05, 0),
            (math.cos(a), -0.32, math.sin(a)),
            0.55 * scale, -0.1, 3,
        )
        v, f, uv = tube(root_pts, np.linspace(trunk_r * 0.62, 0.012 * scale, len(root_pts)), 4 if lod else 6, (1.5, 2.0))
        tree_v.append(v); tree_f.append(f); tree_uv.append(uv)
    for b in range(primary):
        h = trunk_h * (0.35 + 0.52 * (b + 0.5) / max(1, primary))
        a = b * 2.3999632 + rng.uniform(-0.25, 0.25)
        out = (0.55 + rng.uniform(0.0, 0.45)) * cfg["spread"]
        direction = (math.cos(a) * out, cfg["up"] + rng.uniform(-0.1, 0.3), math.sin(a) * out)
        length = (1.0 + rng.uniform(0.0, 0.55)) * scale
        path = branch_path((0, h, 0), direction, length, 0.55, 3 if lod else 4)
        rad = np.linspace(trunk_r * 0.40, trunk_r * 0.10, len(path))
        v, f, uv = tube(path, rad, 5 if lod else 7, (1.2, 2.2))
        tree_v.append(v); tree_f.append(f); tree_uv.append(uv)
        tip = path[-1]
        tips.append(tip)
        for s in range(secondary_per):
            sa = a + (s - (secondary_per - 1) / 2) * 0.55 + rng.uniform(-0.2, 0.2)
            sd = (math.cos(sa), rng.uniform(0.45, 0.9), math.sin(sa))
            spath = branch_path(tip, sd, length * rng.uniform(0.45, 0.7), 0.35, 2 if lod else 3)
            srad = np.linspace(trunk_r * 0.11, trunk_r * 0.035, len(spath))
            v, f, uv = tube(spath, srad, 4 if lod else 5, (1.0, 1.5))
            tree_v.append(v); tree_f.append(f); tree_uv.append(uv)
            tips.append(spath[-1])
    centers = []
    scales = []
    crown_y = trunk_h * 0.78
    for tip in tips:
        for _ in range(tip_leaf_counts):
            centers.append(tip + np.array([rng.uniform(-0.30, 0.30), rng.uniform(-0.15, 0.24), rng.uniform(-0.30, 0.30)]) * scale)
            scales.append(rng.uniform(0.52, 0.78) * scale)
    for _ in range(crown_cards):
        a = rng.uniform(0, math.tau)
        r = math.sqrt(rng.random()) * 1.45 * cfg["crown"] * scale
        centers.append(np.array([math.cos(a) * r, crown_y + rng.uniform(-0.55, 0.7) * cfg["crown"] * scale, math.sin(a) * r]))
        scales.append(rng.uniform(0.58, 0.88) * (0.82 if cfg["needle"] else 1.0) * scale)
    lv, lf, luv = leaf_cards(centers, scales, rng)
    # Render both card faces without back-face normal flipping: duplicate the
    # geometry with reversed winding and use a single-sided material.
    lf = np.vstack([lf, lf[:, ::-1]])
    tv = np.vstack(tree_v)
    tf = np.vstack([f + sum(len(x) for x in tree_v[:i]) for i, f in enumerate(tree_f)])
    tuv = np.vstack(tree_uv)
    return tv, tf, tuv, lv, lf, luv


def export_tree(species, stage, bark, leaf, lod=False):
    tv, tf, tuv, lv, lf, luv = build_tree(species, stage, lod=lod)
    label = species.capitalize()
    suffix = "Lod" if lod else ""
    bark_mat = PBRMaterial(
        name=f"{label}BarkStage{stage}{suffix}",
        baseColorTexture=bark[0],
        normalTexture=bark[1],
        roughnessFactor=0.88,
        metallicFactor=0.0,
        doubleSided=False,
    )
    leaf_mat = PBRMaterial(
        name=f"{label}LeavesStage{stage}{suffix}",
        baseColorTexture=leaf,
        alphaMode="MASK",
        alphaCutoff=0.35,
        doubleSided=False,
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
    # Foliage reads as translucent: bias card normals toward the sky so leaves
    # catch ambient light instead of turning black side-on.
    leaf_centers = leaf_mesh.vertices.mean(axis=0)
    outward = leaf_mesh.vertices - leaf_centers
    lengths = np.linalg.norm(outward, axis=1, keepdims=True) + 1e-6
    outward /= lengths
    leaf_normals = outward * 0.55 + np.array([0.0, 1.0, 0.0]) * 0.9
    leaf_normals /= np.linalg.norm(leaf_normals, axis=1, keepdims=True) + 1e-6
    leaf_mesh.vertex_normals = leaf_normals
    scene = trimesh.Scene()
    scene.add_geometry(bark_mesh, geom_name=f"{species}_{stage}_bark")
    scene.add_geometry(leaf_mesh, geom_name=f"{species}_{stage}_leaves")
    out = MODELS / f"{species}_stage_{stage}{'_lod' if lod else ''}.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, "
          f"{len(tv) + len(lv)} verts, {len(tf) + len(lf)} tris")
    return out


def ground_height(x: float, z: float) -> float:
    """Shared terrain height field. Keep this in sync with FilamentForestView."""
    r = math.sqrt(x * x + z * z)
    h = 0.18 * math.sin(x * 0.22 + 0.3) * math.cos(z * 0.19 - 0.2)
    h += 0.30 * math.exp(-((x - 15.0) ** 2 + (z - 9.0) ** 2) / 90.0)
    h -= 0.48 * math.exp(-((x + 19.0) ** 2 + (z + 13.0) ** 2) / 26.0)
    if r > 18.0:
        h += (r - 18.0) * 0.035
        h += 0.85 * math.exp(-((r - 44.0) ** 2) / 420.0) * (0.55 + 0.45 * math.sin(x * 0.08 + z * 0.06))
    return h


def add_quad(verts, faces, uvs, corners, uv_rect=(0.0, 1.0, 1.0, 1.0, 1.0, 0.0, 0.0, 0.0)):
    base = len(verts)
    verts.extend(corners)
    uvs.extend([
        (uv_rect[0], uv_rect[1]),
        (uv_rect[2], uv_rect[3]),
        (uv_rect[4], uv_rect[5]),
        (uv_rect[6], uv_rect[7]),
    ])
    faces.extend([
        [base, base + 1, base + 2], [base, base + 2, base + 3],
        [base, base + 2, base + 1], [base, base + 3, base + 2],
    ])


def build_undergrowth(grass_tex, leaf_tex, flower_tex) -> Path:
    rng = random.Random(601)
    grass_v, grass_f, grass_uv = [], [], []
    leaf_v, leaf_f, leaf_uv = [], [], []
    flower_v, flower_f, flower_uv = [], [], []
    log_v, log_f, log_uv = [], [], []

    def clear_of_pond(x, z, radius=5.2):
        return (x + 19.0) ** 2 + (z + 13.0) ** 2 > radius * radius

    for _ in range(520):
        a = rng.uniform(0, math.tau)
        r = 2.2 + math.sqrt(rng.random()) * 20.0
        x, z = math.cos(a) * r, math.sin(a) * r
        if not clear_of_pond(x, z):
            continue
        y = ground_height(x, z) + 0.01
        h = rng.uniform(0.45, 1.05)
        w = h * rng.uniform(0.60, 0.90)
        lean = rng.uniform(-0.14, 0.14)
        for k in range(3):
            aa = rng.uniform(0, math.pi) + k * math.pi / 3
            dx, dz = math.cos(aa) * w * 0.5, math.sin(aa) * w * 0.5
            add_quad(grass_v, grass_f, grass_uv, [
                (x - dx, y, z - dz),
                (x + dx, y, z + dz),
                (x + dx + lean, y + h, z + dz + lean),
                (x - dx + lean, y + h, z - dz + lean),
            ])
    # Reeds around the pond rim.
    for _ in range(120):
        a = rng.uniform(0, math.tau)
        r = rng.uniform(4.2, 6.0)
        x, z = -19.0 + math.cos(a) * r, -13.0 + math.sin(a) * r
        y = ground_height(x, z) + 0.01
        h = rng.uniform(0.7, 1.25)
        w = rng.uniform(0.10, 0.20)
        for k in range(2):
            aa = a + k * math.pi / 2
            dx, dz = math.cos(aa) * w, math.sin(aa) * w
            add_quad(grass_v, grass_f, grass_uv, [
                (x - dx, y, z - dz), (x + dx, y, z + dz),
                (x + dx, y + h, z + dz), (x - dx, y + h, z - dz),
            ])

    # Midground shrub layer: larger leaf cards that break up the empty
    # transition between the grove floor and the distant ring.
    for _ in range(220):
        a = rng.uniform(0, math.tau)
        r = 10.0 + math.sqrt(rng.random()) * 16.0
        x, z = math.cos(a) * r, math.sin(a) * r
        y = ground_height(x, z) + 0.02
        for k in range(4):
            aa = a + k / 4 * math.tau + rng.uniform(-0.25, 0.25)
            length = rng.uniform(1.2, 2.2)
            width = length * rng.uniform(0.50, 0.78)
            hx, hz = math.cos(aa), math.sin(aa)
            px, pz = -hz, hx
            rise = length * rng.uniform(0.60, 0.95)
            tipx, tipz = x + hx * length * 0.45, z + hz * length * 0.45
            add_quad(leaf_v, leaf_f, leaf_uv, [
                (x - px * width * 0.25, y, z - pz * width * 0.25),
                (x + px * width * 0.25, y, z + pz * width * 0.25),
                (tipx + px * width * 0.5, y + rise, tipz + pz * width * 0.5),
                (tipx - px * width * 0.5, y + rise, tipz - pz * width * 0.5),
            ])

    for _ in range(260):
        a = rng.uniform(0, math.tau)
        r = 2.8 + math.sqrt(rng.random()) * 17.0
        x, z = math.cos(a) * r, math.sin(a) * r
        if not clear_of_pond(x, z):
            continue
        y = ground_height(x, z) + 0.015
        for k in range(5):
            aa = a + k / 5 * math.tau + rng.uniform(-0.2, 0.2)
            length = rng.uniform(0.55, 1.08)
            width = length * rng.uniform(0.45, 0.68)
            hx, hz = math.cos(aa), math.sin(aa)
            px, pz = -hz, hx
            rise = length * rng.uniform(0.55, 1.0)
            tipx, tipz = x + hx * length * 0.55, z + hz * length * 0.55
            add_quad(leaf_v, leaf_f, leaf_uv, [
                (x - px * width * 0.25, y, z - pz * width * 0.25),
                (x + px * width * 0.25, y, z + pz * width * 0.25),
                (tipx + px * width * 0.5, y + rise, tipz + pz * width * 0.5),
                (tipx - px * width * 0.5, y + rise, tipz - pz * width * 0.5),
            ])

    for _ in range(210):
        a = rng.uniform(0, math.tau)
        r = 2.5 + math.sqrt(rng.random()) * 18.0
        x, z = math.cos(a) * r, math.sin(a) * r
        if not clear_of_pond(x, z):
            continue
        y = ground_height(x, z) + 0.01
        h = rng.uniform(0.15, 0.34)
        w = h * rng.uniform(0.6, 0.9)
        for k in range(2):
            aa = a + k * math.pi / 2
            dx, dz = math.cos(aa) * w * 0.5, math.sin(aa) * w * 0.5
            add_quad(flower_v, flower_f, flower_uv, [
                (x - dx, y, z - dz), (x + dx, y, z + dz),
                (x + dx, y + h, z + dz), (x - dx, y + h, z - dz),
            ])

    for _ in range(7):
        a = rng.uniform(0, math.tau)
        r = rng.uniform(4.0, 17.0)
        x, z = math.cos(a) * r, math.sin(a) * r
        if not clear_of_pond(x, z, 7.0):
            continue
        y = ground_height(x, z) + 0.14
        length = rng.uniform(1.3, 2.5)
        log = trimesh.creation.cylinder(radius=rng.uniform(0.14, 0.24), height=length, sections=8)
        log.apply_transform(trimesh.transformations.rotation_matrix(math.pi / 2, [1, 0, 0]))
        log.apply_transform(trimesh.transformations.rotation_matrix(a, [0, 1, 0]))
        log.apply_translation((x, y, z))
        base = len(log_v)
        log_v.extend(np.asarray(log.vertices).tolist())
        log_f.extend((np.asarray(log.faces) + base).tolist())
        for v in log.vertices:
            log_uv.append((0.5 + math.atan2(v[2] - z, v[0] - x) / math.tau, (v[1] - y) / max(0.2, length)))

    def mesh(vertices, faces, uvs, material, up_normals=False):
        result = trimesh.Trimesh(
            vertices=np.asarray(vertices), faces=np.asarray(faces),
            visual=TextureVisuals(uv=np.asarray(uvs), material=material), process=False,
        )
        if up_normals and len(result.vertices):
            result.vertex_normals = np.tile([0.0, 1.0, 0.0], (len(result.vertices), 1))
        return result

    grass_mat = PBRMaterial(
        name="ForestGrassTufts", baseColorTexture=grass_tex, alphaMode="MASK",
        alphaCutoff=0.35, doubleSided=False, roughnessFactor=0.9, metallicFactor=0.0,
        emissiveFactor=[0.05, 0.10, 0.035],
    )
    fern_mat = PBRMaterial(
        name="ForestFerns", baseColorTexture=leaf_tex, alphaMode="MASK",
        alphaCutoff=0.4, doubleSided=False, roughnessFactor=0.85, metallicFactor=0.0,
        emissiveFactor=[0.035, 0.065, 0.02],
    )
    flower_mat = PBRMaterial(
        name="ForestFlowers", baseColorTexture=flower_tex, alphaMode="MASK",
        alphaCutoff=0.35, doubleSided=False, roughnessFactor=0.8, metallicFactor=0.0,
    )
    log_mat = PBRMaterial(
        name="ForestLogs", baseColorTexture=leaf_tex, roughnessFactor=0.94, metallicFactor=0.0,
        doubleSided=False,
    )
    scene = trimesh.Scene()
    scene.add_geometry(mesh(grass_v, grass_f, grass_uv, grass_mat, up_normals=True), geom_name="grass_tufts")
    scene.add_geometry(mesh(leaf_v, leaf_f, leaf_uv, fern_mat, up_normals=True), geom_name="ferns")
    scene.add_geometry(mesh(flower_v, flower_f, flower_uv, flower_mat, up_normals=True), geom_name="flowers")
    scene.add_geometry(mesh(log_v, log_f, log_uv, log_mat), geom_name="fallen_logs")
    out = MODELS / "forest_undergrowth.glb"
    scene.export(out, file_type="glb", include_normals=True)
    tris = len(grass_f) + len(leaf_f) + len(flower_f) + len(log_f)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, {tris} tris")
    return out


def build_distant_forest(species_assets) -> Path:
    """A real 3D forest ring built from the authored LOD silhouettes."""
    rng = random.Random(733)
    scene = trimesh.Scene()
    for species, (bark, leaf) in species_assets.items():
        base, atlas, label = _combined_geometry(species, 5, bark, leaf)
        base.visual.material.baseColorFactor = [0.50, 0.60, 0.52, 1.0]
        copies = []
        for i in range(9):
            angle = rng.uniform(0, math.tau)
            radius = rng.uniform(30.0, 54.0)
            x, z = math.cos(angle) * radius, math.sin(angle) * radius
            y = ground_height(x, z)
            scale = rng.uniform(0.72, 1.08)
            yaw = rng.uniform(0, math.tau)
            copy = base.copy()
            transform = (
                trimesh.transformations.translation_matrix((x, y, z))
                @ trimesh.transformations.rotation_matrix(yaw, [0, 1, 0])
                @ np.diag([scale, scale, scale, 1.0])
            )
            copy.apply_transform(transform)
            copies.append(copy)
        merged = trimesh.util.concatenate(copies)
        scene.add_geometry(merged, geom_name=f"wild_{species}")
    out = MODELS / "forest_distant.glb"
    scene.export(out, file_type="glb", include_normals=True)
    tris = sum(len(geom.faces) for geom in scene.geometry.values())
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, {tris} tris, {len(scene.geometry)} draws")
    return out


def build_backdrop(canopy_tex) -> Path:
    """Opaque distant canopy mass; one draw, fogged by a custom material."""
    rng = random.Random(912)
    verts, faces, uvs = [], [], []
    def add_blob(cx, cy, cz, radius, squash):
        blob = trimesh.creation.icosphere(subdivisions=1, radius=radius)
        points = np.asarray(blob.vertices)
        noise = np.array([hnoise(p[0] * 3 + cx, p[2] * 3 + cz, 4) for p in points])
        blob.vertices = points * (0.82 + noise * 0.32)[:, None]
        blob.apply_scale((1.0, squash, 1.0))
        blob.apply_translation((cx, cy, cz))
        uv = []
        for vtx in blob.vertices:
            uv.append((0.5 + math.atan2(vtx[2] - cz, vtx[0] - cx) / math.tau,
                       0.5 - math.asin(np.clip((vtx[1] - cy) / (radius + 1e-6), -1, 1)) / math.pi))
        base = len(verts)
        verts.extend(np.asarray(blob.vertices).tolist())
        faces.extend((np.asarray(blob.faces) + base).tolist())
        uvs.extend(uv)
    for _ in range(320):
        a = rng.uniform(0, math.tau)
        r = rng.uniform(32.0, 68.0)
        x, z = math.cos(a) * r, math.sin(a) * r
        y = ground_height(x, z) + rng.uniform(2.4, 6.8)
        add_blob(x, y, z, rng.uniform(1.8, 4.6), rng.uniform(0.62, 0.92))
    for _ in range(180):
        a = rng.uniform(0, math.tau)
        r = rng.uniform(31.0, 66.0)
        x, z = math.cos(a) * r, math.sin(a) * r
        y = ground_height(x, z) + rng.uniform(0.9, 2.8)
        add_blob(x, y, z, rng.uniform(2.2, 5.0), rng.uniform(0.55, 0.8))
    mat = PBRMaterial(name="BackdropCanopy", baseColorTexture=canopy_tex, roughnessFactor=1.0, metallicFactor=0.0, doubleSided=False)
    mesh = trimesh.Trimesh(vertices=np.asarray(verts), faces=np.asarray(faces), visual=TextureVisuals(uv=np.asarray(uvs), material=mat), process=False)
    scene = trimesh.Scene()
    scene.add_geometry(mesh, geom_name="distant_canopy")
    out = MODELS / "forest_backdrop.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, {len(faces)} tris, 1 draw")
    return out


def build_ground_detail(litter_tex, moss_tex) -> Path:
    rng = random.Random(515)
    litter_v, litter_f, litter_uv = [], [], []
    moss_v, moss_f, moss_uv = [], [], []
    for _ in range(900):
        a = rng.uniform(0, math.tau)
        r = 2.0 + math.sqrt(rng.random()) * 24.0
        x, z = math.cos(a) * r, math.sin(a) * r
        y = ground_height(x, z) + 0.025
        size = rng.uniform(0.18, 0.55)
        h = size * 0.5
        add_quad(litter_v, litter_f, litter_uv, [
            (x - h, y, z - h), (x + h, y, z - h),
            (x + h, y, z + h), (x - h, y, z + h),
        ])
    for _ in range(260):
        a = rng.uniform(0, math.tau)
        r = 2.5 + math.sqrt(rng.random()) * 20.0
        x, z = math.cos(a) * r, math.sin(a) * r
        y = ground_height(x, z) + 0.018
        size = rng.uniform(0.5, 1.5)
        h = size * 0.5
        add_quad(moss_v, moss_f, moss_uv, [
            (x - h, y, z - h), (x + h, y, z - h),
            (x + h, y, z + h), (x - h, y, z + h),
        ])
    def mesh(v, f, uv, mat, name):
        return trimesh.Trimesh(vertices=np.asarray(v), faces=np.asarray(f),
            visual=TextureVisuals(uv=np.asarray(uv), material=mat), process=False)
    litter_mat = PBRMaterial(name="ForestLitter", baseColorTexture=litter_tex, alphaMode="MASK", alphaCutoff=0.3, doubleSided=False, roughnessFactor=0.95, metallicFactor=0.0)
    moss_mat = PBRMaterial(name="ForestMoss", baseColorTexture=moss_tex, alphaMode="MASK", alphaCutoff=0.3, doubleSided=False, roughnessFactor=1.0, metallicFactor=0.0)
    scene = trimesh.Scene()
    scene.add_geometry(mesh(litter_v, litter_f, litter_uv, litter_mat, "litter"), geom_name="leaf_litter")
    scene.add_geometry(mesh(moss_v, moss_f, moss_uv, moss_mat, "moss"), geom_name="moss_patches")
    out = MODELS / "forest_ground_detail.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB")
    return out


def build_falling_leaves(leaf_tex) -> Path:
    rng = random.Random(991)
    verts, faces, uvs = [], [], []
    for _ in range(240):
        a = rng.uniform(0, math.tau)
        r = 1.0 + math.sqrt(rng.random()) * 15.0
        cx, cz = math.cos(a) * r, math.sin(a) * r
        cy = rng.uniform(3.8, 9.5)
        size = rng.uniform(0.10, 0.20)
        tilt = rng.uniform(0, math.pi)
        spin = rng.uniform(0, math.tau)
        right = np.array([math.cos(spin), math.sin(tilt) * 0.35, math.sin(spin)])
        right /= np.linalg.norm(right) + 1e-6
        up = np.array([-math.sin(spin) * math.sin(tilt), math.cos(tilt), math.cos(spin) * math.sin(tilt)])
        up /= np.linalg.norm(up) + 1e-6
        hw, hh = size * 0.5, size * 0.34
        base = len(verts)
        seed = rng.random()
        for dx, dy, du, dv in [(-1, -1, 0.0, 0.0), (1, -1, 0.96, 0.0), (1, 1, 0.96, 0.96), (-1, 1, 0.0, 0.96)]:
            point = np.array([cx, cy, cz]) + right * dx * hw + up * dy * hh
            verts.append(point.tolist())
            uvs.append((seed + du, dv))
        faces.extend([[base, base + 1, base + 2], [base, base + 2, base + 3],
                      [base, base + 2, base + 1], [base, base + 3, base + 2]])
    mat = PBRMaterial(name="FallingLeaves", baseColorTexture=leaf_tex, alphaMode="MASK",
                      alphaCutoff=0.4, doubleSided=False, roughnessFactor=0.8, metallicFactor=0.0)
    mesh = trimesh.Trimesh(vertices=np.asarray(verts), faces=np.asarray(faces),
                           visual=TextureVisuals(uv=np.asarray(uvs), material=mat), process=False)
    scene = trimesh.Scene()
    scene.add_geometry(mesh, geom_name="falling_leaves")
    out = MODELS / "forest_falling_leaves.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, {len(faces)} tris, 1 draw")
    return out


def build_petal_asset(petal_tex) -> Path:
    """A tiny three-plane petal for CPU-instanced falling petals."""
    verts, faces, uvs = [], [], []
    s = 0.11
    for plane in range(3):
        base = len(verts)
        if plane == 0:
            corners = [(-s, -s, 0), (s, -s, 0), (s, s, 0), (-s, s, 0)]
        elif plane == 1:
            corners = [(-s, 0, -s), (s, 0, -s), (s, 0, s), (-s, 0, s)]
        else:
            corners = [(0, -s, -s), (0, s, -s), (0, s, s), (0, -s, s)]
        verts.extend(corners)
        uvs.extend([(0, 1), (1, 1), (1, 0), (0, 0)])
        faces.extend([[base, base + 1, base + 2], [base, base + 2, base + 3],
                      [base, base + 2, base + 1], [base, base + 3, base + 2]])
    mat = PBRMaterial(name="FallingPetal", baseColorTexture=petal_tex, alphaMode="MASK",
                      alphaCutoff=0.3, doubleSided=False, roughnessFactor=0.8, metallicFactor=0.0)
    mesh = trimesh.Trimesh(vertices=np.asarray(verts), faces=np.asarray(faces),
                           visual=TextureVisuals(uv=np.asarray(uvs), material=mat), process=False)
    scene = trimesh.Scene()
    scene.add_geometry(mesh, geom_name="petal")
    out = MODELS / "forest_petal.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, {len(faces)} tris, 1 draw")
    return out


def make_butterfly_atlas() -> Image.Image:
    size = 256
    im = Image.new("RGBA", (size, size), (0, 0, 0, 255))
    d = ImageDraw.Draw(im)
    # Wing pattern occupies the left half; the right half is the dark body colour.
    d.rectangle((0, 0, 127, size), fill=(27, 20, 18, 255))
    d.rectangle((128, 0, size, size), fill=(43, 31, 24, 255))
    rng = random.Random(77)
    for _ in range(90):
        x = rng.uniform(8, 120)
        y = rng.uniform(8, 248)
        r = rng.uniform(4, 18)
        col = rng.choice([(225, 122, 34), (242, 168, 55), (187, 82, 28), (247, 202, 93)])
        d.ellipse((x - r, y - r, x + r, y + r), fill=(*col, 255))
    for k in range(7):
        x = 10 + k * 17
        d.line([(x, 0), (x + 54, 256)], fill=(54, 32, 20, 255), width=2)
    d.rectangle((124, 0, 130, size), fill=(34, 22, 18, 255))
    im.save(TEXTURES / "forest_butterfly.png", optimize=True)
    return im


def build_butterfly_asset(atlas) -> Path:
    verts, faces, uvs = [], [], []
    def quad(corners, uv):
        base = len(verts)
        verts.extend(corners)
        uvs.extend(uv)
        faces.extend([[base, base + 1, base + 2], [base, base + 2, base + 3],
                      [base, base + 2, base + 1], [base, base + 3, base + 2]])
    # Left and right forewings.
    quad([(0.0, 0.02, 0.02), (-0.34, 0.07, 0.18), (-0.44, 0.12, 0.02), (-0.16, 0.04, -0.10)],
         [(0.50, 0.10), (0.00, 0.10), (0.02, 0.95), (0.48, 0.80)])
    quad([(0.0, 0.02, 0.02), (0.34, 0.07, 0.18), (0.44, 0.12, 0.02), (0.16, 0.04, -0.10)],
         [(0.50, 0.10), (1.00, 0.10), (0.98, 0.95), (0.52, 0.80)])
    # Left and right hindwings.
    quad([(0.0, 0.005, -0.04), (-0.30, 0.04, -0.16), (-0.34, 0.06, -0.32), (-0.10, 0.01, -0.26)],
         [(0.50, 0.30), (0.04, 0.24), (0.08, 0.98), (0.48, 0.95)])
    quad([(0.0, 0.005, -0.04), (0.30, 0.04, -0.16), (0.34, 0.06, -0.32), (0.10, 0.01, -0.26)],
         [(0.50, 0.30), (0.96, 0.24), (0.92, 0.98), (0.52, 0.95)])
    # Body.
    body = trimesh.creation.cylinder(radius=0.035, height=0.28, sections=6)
    body.apply_transform(trimesh.transformations.rotation_matrix(math.pi / 2, [1, 0, 0]))
    body.apply_translation((0.0, 0.0, -0.06))
    base = len(verts)
    verts.extend(np.asarray(body.vertices).tolist())
    faces.extend((np.asarray(body.faces) + base).tolist())
    uvs.extend([(0.75, 0.75)] * len(body.vertices))
    # Antennae as thin dark triangles.
    for side in (-1, 1):
        base = len(verts)
        verts.extend([(0.0, 0.03, 0.08), (side * 0.05, 0.15, 0.30), (side * 0.09, 0.12, 0.26)])
        uvs.extend([(0.75, 0.75)] * 3)
        faces.append([base, base + 1, base + 2])
    mat = PBRMaterial(name="CopseButterfly", baseColorTexture=atlas, roughnessFactor=0.65, metallicFactor=0.0, doubleSided=True)
    mesh = trimesh.Trimesh(vertices=np.asarray(verts), faces=np.asarray(faces),
                           visual=TextureVisuals(uv=np.asarray(uvs), material=mat), process=False)
    scene = trimesh.Scene()
    scene.add_geometry(mesh, geom_name="butterfly")
    out = MODELS / "forest_butterfly.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, {len(faces)} tris")
    return out


def build_water(normal_tex, leaf_tex) -> Path:
    rng = random.Random(844)
    cx, cz = -19.0, -13.0
    water_y = ground_height(cx, cz) + 0.30
    disc = trimesh.creation.cylinder(radius=4.4, height=0.03, sections=48)
    disc.apply_transform(trimesh.transformations.rotation_matrix(math.pi / 2, [1, 0, 0]))
    disc.apply_translation((cx, water_y, cz))
    water_mat = PBRMaterial(
        name="PondWater",
        baseColorFactor=[0.075, 0.155, 0.135, 0.78],
        normalTexture=normal_tex,
        metallicFactor=0.72,
        roughnessFactor=0.10,
        alphaMode="BLEND",
        doubleSided=False,
    )
    water = trimesh.Trimesh(
        vertices=np.asarray(disc.vertices), faces=np.asarray(disc.faces),
        visual=TextureVisuals(uv=np.asarray([[0.5 + v[0] / 9.0, 0.5 + v[2] / 9.0] for v in disc.vertices]), material=water_mat),
        process=False,
    )
    pad_mat = PBRMaterial(name="LilyPads", baseColorTexture=leaf_tex, alphaMode="MASK", alphaCutoff=0.4, roughnessFactor=0.6, metallicFactor=0.0, doubleSided=True)
    pad_v, pad_f, pad_uv = [], [], []
    for i in range(14):
        a = rng.uniform(0, math.tau)
        r = rng.uniform(1.0, 3.9)
        x, z = cx + math.cos(a) * r, cz + math.sin(a) * r
        size = rng.uniform(0.20, 0.42)
        base = len(pad_v)
        pad_v.extend([(x - size, water_y + 0.02, z - size), (x + size, water_y + 0.02, z - size),
                      (x + size, water_y + 0.02, z + size), (x - size, water_y + 0.02, z + size)])
        pad_uv.extend([(0, 1), (1, 1), (1, 0), (0, 0)])
        pad_f.extend([[base, base + 1, base + 2], [base, base + 2, base + 3]])
    pads = trimesh.Trimesh(vertices=np.asarray(pad_v), faces=np.asarray(pad_f), visual=TextureVisuals(uv=np.asarray(pad_uv), material=pad_mat), process=False)
    scene = trimesh.Scene()
    scene.add_geometry(water, geom_name="pond_water")
    scene.add_geometry(pads, geom_name="lily_pads")
    out = MODELS / "forest_water.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB")
    return out


def build_shadow_asset(blob_tex) -> Path:
    mat = PBRMaterial(
        name="TreeContactShadow", baseColorTexture=blob_tex,
        alphaMode="BLEND", doubleSided=False, roughnessFactor=1.0, metallicFactor=0.0,
    )
    verts = [(-0.5, 0.0, -0.5), (0.5, 0.0, -0.5), (0.5, 0.0, 0.5), (-0.5, 0.0, 0.5)]
    uvs = [(0, 1), (1, 1), (1, 0), (0, 0)]
    faces = [[0, 1, 2], [0, 2, 3]]
    mesh = trimesh.Trimesh(vertices=np.asarray(verts), faces=np.asarray(faces), visual=TextureVisuals(uv=np.asarray(uvs), material=mat), process=False)
    scene = trimesh.Scene()
    scene.add_geometry(mesh, geom_name="contact_shadow")
    out = MODELS / "forest_shadow.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB")
    return out


def build_active_ring() -> Path:
    mat = PBRMaterial(
        name="ActiveTreeRing",
        baseColorFactor=[0.24, 0.44, 0.20, 1.0],
        emissiveFactor=[0.18, 0.52, 0.14],
        roughnessFactor=0.55,
        metallicFactor=0.0,
        doubleSided=False,
    )
    ring = trimesh.creation.torus(major_radius=1.25, minor_radius=0.035, major_segments=56, minor_segments=6)
    ring.apply_transform(trimesh.transformations.rotation_matrix(math.pi / 2, [1, 0, 0]))
    ring.apply_translation((0.0, 0.055, 0.0))
    mesh = trimesh.Trimesh(
        vertices=np.asarray(ring.vertices), faces=np.asarray(ring.faces),
        visual=TextureVisuals(uv=np.zeros((len(ring.vertices), 2)), material=mat), process=False,
    )
    scene = trimesh.Scene()
    scene.add_geometry(mesh, geom_name="active_ring")
    out = MODELS / "forest_active_ring.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB")
    return out


def _combined_geometry(species, stage, bark, leaf):
    tv, tf, tuv, lv, lf, luv = build_tree(species, stage, lod=True)
    label = species.capitalize()
    size = 1024
    atlas = Image.new("RGBA", (size, size), (0, 0, 0, 255))
    atlas.paste(bark[0].convert("RGBA").resize((512, 1024)), (0, 0))
    atlas.paste(leaf.convert("RGBA"), (512, 512))
    normal_atlas = Image.new("RGB", (size, size), (128, 128, 255))
    normal_atlas.paste(bark[1].convert("RGB").resize((512, 1024)), (0, 0))

    bark_uv = np.asarray(tuv, dtype=np.float64).copy()
    bark_uv[:, 0] = (bark_uv[:, 0] % 1.0) * 0.5
    bark_uv[:, 1] = bark_uv[:, 1] % 1.0
    leaf_uv = np.asarray(luv, dtype=np.float64).copy()
    leaf_uv[:, 0] = 0.5 + np.clip(leaf_uv[:, 0], 0.0, 0.999) * 0.5
    leaf_uv[:, 1] = np.clip(leaf_uv[:, 1], 0.0, 0.999) * 0.5
    verts = np.vstack([tv, lv])
    faces = np.vstack([tf, lf + len(tv)])
    uvs = np.vstack([bark_uv, leaf_uv])

    mat = PBRMaterial(
        name=f"{label}CombinedStage{stage}",
        baseColorTexture=atlas,
        normalTexture=None,
        alphaMode="MASK",
        alphaCutoff=0.5,
        doubleSided=False,
        roughnessFactor=0.80,
        metallicFactor=0.0,
    )
    mesh = trimesh.Trimesh(
        vertices=verts, faces=faces, vertex_normals=None,
        visual=TextureVisuals(uv=uvs, material=mat), process=False,
    )
    _ = mesh.vertex_normals
    normals = np.asarray(mesh.vertex_normals, dtype=np.float64).copy()
    centers = verts[len(tv):].mean(axis=0)
    outward = verts[len(tv):] - centers
    outward /= np.linalg.norm(outward, axis=1, keepdims=True) + 1e-6
    mixed = outward * 0.55 + np.array([0.0, 1.0, 0.0]) * 0.9
    mixed /= np.linalg.norm(mixed, axis=1, keepdims=True) + 1e-6
    normals[len(tv):] = mixed
    mesh.vertex_normals = normals
    return mesh, atlas, label


def export_tree_combined(species, stage, bark, leaf):
    """Single-draw completed-tree LOD: bark and foliage share one atlas/material."""
    mesh, atlas, label = _combined_geometry(species, stage, bark, leaf)
    atlas.save(TEXTURES / f"{species}_combined_atlas.png", optimize=True)
    scene = trimesh.Scene()
    scene.add_geometry(mesh, geom_name=f"{species}_{stage}_combined")
    out = MODELS / f"{species}_stage_{stage}_lod_combined.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB, {len(mesh.faces)} tris, 1 draw call")
    return out


def build_terrain(grass, rock_tex):
    size = 100.0
    n = 110
    verts = []
    faces = []
    uvs = []
    for iy in range(n + 1):
        for ix in range(n + 1):
            x = (ix / n - 0.5) * size
            z = (iy / n - 0.5) * size
            h = ground_height(x, z)
            verts.append((x, h, z))
            uvs.append((ix / n * 22.0, iy / n * 22.0))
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
    for i in range(13):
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
        radius = rng.uniform(6.0, 34.0) if i < 11 else rng.uniform(12.0, 30.0)
        sx, sy, sz = rng.uniform(0.7, 2.2), rng.uniform(0.45, 1.4), rng.uniform(0.7, 2.0)
        mesh.apply_scale((sx, sy, sz))
        x, z = math.cos(angle) * radius, math.sin(angle) * radius
        mesh.apply_translation((x, ground_height(x, z) + sy * 0.22, z))
        _ = mesh.vertex_normals
        scene.add_geometry(mesh, geom_name=f"rock_{i}")
    out = MODELS / "forest_terrain.glb"
    scene.export(out, file_type="glb", include_normals=True)
    print(f"{out.name}: {out.stat().st_size / 1024:.0f} KiB")
    return out


def main():
    print("Generating PBR textures...")
    species_assets = {}
    for name, cfg in SPECIES.items():
        species_assets[name] = (
            make_bark(cfg["bark"], name),
            make_leaf_atlas(name, cfg["palette"], cfg["needle"]),
        )
    grass = make_grass()
    rock_tex = make_rock_texture()
    grass_tuft = make_grass_tuft_texture()
    flower_tex = make_flower_texture()
    water_normal = make_water_normal()
    shadow_blob = make_shadow_blob()
    petal_tex = make_petal_texture()
    butterfly_tex = make_butterfly_atlas()
    print("Generating tree stages...")
    for name in SPECIES:
        bark, leaf = species_assets[name]
        for stage in range(6):
            export_tree(name, stage, bark, leaf)
        export_tree(name, 5, bark, leaf, lod=True)
    print("Generating terrain...")
    build_terrain(grass, rock_tex)
    oak_leaf = species_assets["oak"][1]
    oak_bark = species_assets["oak"][0][0]
    print("Generating undergrowth...")
    build_undergrowth(grass_tuft, oak_leaf, flower_tex)
    print("Generating distant forest...")
    build_distant_forest(species_assets)
    print("Generating petal...")
    build_petal_asset(petal_tex)
    print("Generating butterfly...")
    build_butterfly_asset(butterfly_tex)
    print("Generating water...")
    build_water(water_normal, oak_leaf)
    print("Generating contact shadow...")
    build_shadow_asset(shadow_blob)
    build_active_ring()
    meta = {
        "schemaVersion": 1,
        "classification": "PROTOTYPE",
        "generator": "scripts/generate_filament_forest_assets.py",
        "species": list(SPECIES),
        "stages": 6,
        "treeFiles": [f"{name}_stage_{i}.glb" for name in SPECIES for i in range(6)]
            + [f"{name}_stage_5_lod.glb" for name in SPECIES],
        "heroFiles": ["copse_sakura_living_mobile.glb", "copse_ancient_oak_ultra.glb"],
        "environmentFiles": ["forest_terrain.glb", "forest_undergrowth.glb", "forest_distant.glb", "forest_water.glb", "forest_shadow.glb", "forest_petal.glb", "forest_butterfly.glb"],
        "terrain": "forest_terrain.glb",
        "runtimeTextures": [
            "oak_leaf_cluster.png", "pine_leaf_cluster.png", "birch_leaf_cluster.png",
            "maple_leaf_cluster.png", "cherry_leaf_cluster.png", "forest_petal.png",
            "forest_water_normal.png", "oak_leaf_veins.png",
        ],
        "nightEnvironmentFiles": ["forest_night_ibl.ktx", "forest_night_skybox.ktx"],
        "note": "Bark, ground, rock, grass and petal source textures are embedded in the GLBs; only foliage/decal textures used by custom Filament materials remain loose.",
    }
    (MODELS / "manifest.json").write_text(json.dumps(meta, indent=2) + "\n")
    print("done")


if __name__ == "__main__":
    main()
