#!/usr/bin/env python3
"""Build the far-forest backdrop from the classified Living Forest starter sprites.

This is a deterministic composite, not an approved production painting. It exists so the
2.5D scene has a painterly, sprite-consistent background instead of a flat gradient while
the production backdrop is outstanding. Run from the repository root:

    python3 scripts/generate_forest_backdrop.py
"""

from __future__ import annotations

import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
SPRITES = ROOT / "docs/LivingForest_2_5D_Starter_Assets/sprites"
OUT = ROOT / "feature/forest/src/commonMain/composeResources/drawable/forest_backdrop_day.png"

W, H = 1080, 1920


def load(path: Path) -> Image.Image:
    return Image.open(path).convert("RGBA")


def tint(im: Image.Image, color: tuple[int, int, int], strength: float) -> Image.Image:
    solid = Image.new("RGBA", im.size, (*color, 255))
    solid.putalpha(im.getchannel("A"))
    return Image.blend(im, solid, strength)


def alpha(im: Image.Image, value: float) -> Image.Image:
    out = im.copy()
    a = out.getchannel("A").point(lambda p: int(p * value))
    out.putalpha(a)
    return out


def scaled(im: Image.Image, width: int) -> Image.Image:
    height = round(width * im.height / im.width)
    return im.resize((width, height), Image.LANCZOS)


def paste_center(base: Image.Image, im: Image.Image, cx: int, root_y: int) -> None:
    base.alpha_composite(im, (round(cx - im.width / 2), round(root_y - im.height)))


def make_background() -> Image.Image:
    # Deep forest gradient with a warmer clearing near the bottom third.
    top = (7, 26, 18)
    middle = (17, 56, 36)
    bottom = (5, 18, 12)
    base = Image.new("RGBA", (W, H))
    px = base.load()
    for y in range(H):
        if y < H * 0.55:
            t = y / (H * 0.55)
            c = tuple(round(top[i] * (1 - t) + middle[i] * t) for i in range(3))
        else:
            t = (y - H * 0.55) / (H * 0.45)
            c = tuple(round(middle[i] * (1 - t) + bottom[i] * t) for i in range(3))
        for x in range(W):
            px[x, y] = (*c, 255)

    # A soft pool of daylight in the upper-right.
    glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse((-W * 0.3, -H * 0.45, W * 1.25, H * 0.48), fill=(255, 226, 148, 58))
    gd.ellipse((W * 0.38, -H * 0.25, W * 1.2, H * 0.4), fill=(255, 240, 180, 38))
    glow = glow.filter(ImageFilter.GaussianBlur(120))
    base.alpha_composite(glow)

    # Far tree wall. Trunks stay off the central clearing; canopies overlap the top.
    random.seed(20261124)
    far = [
        ("trees/willow/mature.png", 95, 1660, 760, (20, 70, 44), 0.66),
        ("trees/oak/mature_alternate.png", 280, 1730, 780, (22, 76, 47), 0.62),
        ("trees/pine/mature.png", -30, 1590, 640, (18, 64, 40), 0.70),
        ("trees/maple/mature.png", 840, 1710, 690, (24, 72, 46), 0.58),
        ("trees/cherry_blossom/mature.png", 1050, 1610, 700, (28, 76, 49), 0.52),
        ("trees/oak/mature_alternate.png", 560, 1780, 850, (18, 66, 42), 0.50),
        ("trees/pine/mature.png", 990, 1500, 560, (18, 62, 39), 0.46),
        ("trees/willow/mature.png", -80, 1350, 560, (15, 56, 36), 0.42),
        ("trees/oak/mature_alternate.png", 430, 1830, 860, (16, 58, 37), 0.46),
        ("trees/maple/mature.png", 660, 1800, 720, (18, 62, 39), 0.42),
    ]
    for path, cx, root_y, width, color, opacity in far:
        im = scaled(load(SPRITES / path), width)
        im = tint(im, color, 0.70)
        im = im.filter(ImageFilter.GaussianBlur(2.2))
        base.alpha_composite(alpha(im, opacity), (round(cx - im.width / 2), round(root_y - im.height)))

    # Midground foliage skirt: ferns, shrubs and stones hugging the edges.
    mid = [
        ("props/broadleaf_shrub.png", 85, 1770, 470, 0.62),
        ("props/roundleaf_bush.png", 1010, 1740, 430, 0.60),
        ("props/fern.png", 210, 1810, 390, 0.58),
        ("props/fern.png", 890, 1820, 360, 0.54),
        ("props/tall_grass.png", 40, 1840, 330, 0.52),
        ("props/tall_grass.png", 1050, 1860, 300, 0.50),
        ("props/mossy_boulder.png", 250, 1815, 360, 0.70),
        ("props/mossy_boulder.png", 810, 1830, 330, 0.66),
        ("props/mossy_log.png", 480, 1855, 470, 0.58),
        ("props/pink_flower_bush.png", 640, 1830, 230, 0.42),
        ("props/white_flower_bush.png", 420, 1850, 220, 0.40),
        ("props/fern.png", 280, 1500, 260, 0.28),
        ("props/fern.png", 760, 1460, 240, 0.26),
        ("props/broadleaf_shrub.png", 580, 1580, 330, 0.30),
        ("props/roundleaf_bush.png", 120, 1580, 300, 0.28),
    ]
    for path, cx, root_y, width, opacity in mid:
        im = scaled(load(SPRITES / path), width)
        im = tint(im, (18, 62, 38), 0.45)
        im = im.filter(ImageFilter.GaussianBlur(1.6))
        base.alpha_composite(alpha(im, opacity), (round(cx - im.width / 2), round(root_y - im.height)))

    # Mossy ground band and a darker foreground for depth.
    ground = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gd = ImageDraw.Draw(ground)
    gd.rectangle((0, 1640, W, H), fill=(11, 40, 25, 220))
    gd.ellipse((-W * 0.2, 1580, W * 1.15, 2080), fill=(28, 74, 42, 180))
    gd.ellipse((W * 0.42, 1500, W * 1.1, 1770), fill=(36, 96, 66, 90))
    ground = ground.filter(ImageFilter.GaussianBlur(70))
    base.alpha_composite(ground)

    # Drifting mist bands.
    mist = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    md = ImageDraw.Draw(mist)
    for y, h, value in [(930, 120, 38), (1180, 90, 28), (1500, 160, 42)]:
        md.ellipse((-W * 0.2, y, W * 1.2, y + h), fill=(206, 235, 206, value))
    mist = mist.filter(ImageFilter.GaussianBlur(46))
    base.alpha_composite(mist)

    # Broad sun shafts from the upper right.
    rays = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    rd = ImageDraw.Draw(rays)
    origin = (W * 0.82, -H * 0.1)
    for i, (spread, width, value) in enumerate(
        [(0.03, 170, 26), (0.10, 120, 22), (0.16, 80, 18), (0.23, 55, 14)]
    ):
        angle = math.radians(105 + i * 3)
        dx, dy = math.cos(angle), math.sin(angle)
        p1 = (origin[0] + dx * 2200, origin[1] + dy * 2200)
        nx, ny = -dy, dx
        quad = [
            (origin[0] + nx * width * spread, origin[1] + ny * width * spread),
            (origin[0] - nx * width * spread, origin[1] - ny * width * spread),
            (p1[0] - nx * width, p1[1] - ny * width),
            (p1[0] + nx * width, p1[1] + ny * width),
        ]
        rd.polygon(quad, fill=(255, 232, 160, value))
    rays = rays.filter(ImageFilter.GaussianBlur(34))
    base.alpha_composite(rays)

    # Tiny atmospheric sparks.
    sparks = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sd = ImageDraw.Draw(sparks)
    for _ in range(46):
        x = random.uniform(40, W - 40)
        y = random.uniform(520, 1700)
        r = random.uniform(1.2, 3.6)
        sd.ellipse((x - r, y - r, x + r, y + r), fill=(240, 255, 176, random.randint(35, 105)))
    sparks = sparks.filter(ImageFilter.GaussianBlur(1.4))
    base.alpha_composite(sparks)

    # Vignette.
    vignette = Image.new("L", (W, H), 0)
    vd = ImageDraw.Draw(vignette)
    vd.ellipse((-W * 0.35, -H * 0.15, W * 1.35, H * 1.15), fill=255)
    vignette = vignette.filter(ImageFilter.GaussianBlur(160))
    dark = Image.new("RGBA", (W, H), (2, 12, 8, 150))
    dark.putalpha(Image.eval(vignette, lambda p: 150 - int(p * 150 / 255)))
    base.alpha_composite(dark)

    return base.convert("RGB")


def make_canopy(source: str, crop_ratio: float, output: Path) -> None:
    """Crop a tree's upper canopy and feather every edge so it can be layered
    over the scene without a visible panel seam."""
    im = load(SPRITES / source)
    im = im.crop((0, 0, im.width, round(im.height * crop_ratio)))
    a = im.getchannel("A")
    import numpy as np

    arr = np.asarray(a).astype(np.float32)
    ch, cw = arr.shape
    for y in range(ch):
        t = y / max(1, ch - 1)
        if t > 0.52:
            f = max(0.0, 1.0 - (t - 0.52) / 0.48)
            arr[y, :] *= f * f
    for x in range(cw):
        t = x / max(1, cw - 1)
        if t < 0.14:
            arr[:, x] *= (t / 0.14) ** 1.5
        elif t > 0.86:
            arr[:, x] *= ((1 - t) / 0.14) ** 1.5
    im.putalpha(Image.fromarray(arr.clip(0, 255).astype("uint8")))
    im.save(output, optimize=True)
    print(f"wrote {output.relative_to(ROOT)}")


def main() -> None:
    OUT.parent.mkdir(parents=True, exist_ok=True)
    make_background().save(OUT, optimize=True)
    print(f"wrote {OUT.relative_to(ROOT)}")
    make_canopy("trees/oak/mature_alternate.png", 0.68, OUT.parent / "forest_canopy_oak.png")
    make_canopy("trees/willow/mature.png", 0.70, OUT.parent / "forest_canopy_willow.png")
    make_canopy("trees/cherry_blossom/mature.png", 0.74, OUT.parent / "forest_canopy_cherry.png")


if __name__ == "__main__":
    main()
