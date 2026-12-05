#!/usr/bin/env python3
"""Generate the deterministic Ember / Fire theme artwork pack.

The output is intentionally reproducible: re-running the script leaves every
file byte-identical, so a designed asset can replace any single generated PNG
without the generator fighting it. Run from the repository root:

    python3 scripts/generate_fire_art.py

All imagery is drawn from primitive shapes (no baked text, no photographic
faces, no Forest/Ocean motifs). One warm light source per scene, basalt
negatives, molten gradients and sparse ember sparks.
"""
from __future__ import annotations

import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

OUT = Path("core/designsystem/src/commonMain/composeResources/drawable")
NODPI = Path("app/src/main/res/drawable-nodpi")
OUT.mkdir(parents=True, exist_ok=True)
NODPI.mkdir(parents=True, exist_ok=True)

# Palette from docs/superpowers/specs/2026-12-05-fire-theme-design.md §2.
BASALT = (20, 13, 11)        # #140D0B
SURFACE = (33, 18, 15)       # #21120F
ELEVATED = (43, 25, 20)      # #2B1914
STONE = (12, 7, 6)
MOLTEN = (255, 113, 56)      # #FF7138
AMBER = (255, 170, 82)       # #FFAA52
GOLD = (255, 209, 138)       # #FFD18A
EMBER = (185, 56, 36)        # #B93824
INK = (255, 244, 234)        # #FFF4EA
PALE = (255, 233, 201)


def lerp(a: float, b: float, t: float) -> float:
    return a + (b - a) * t


def mix(a: tuple[int, int, int], b: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    return tuple(round(lerp(a[i], b[i], t)) for i in range(3))


def clamp(v: float, lo: float = 0.0, hi: float = 1.0) -> float:
    return max(lo, min(hi, v))


def gradient(size: tuple[int, int], stops: list[tuple[float, tuple[int, int, int]]]) -> Image.Image:
    """Vertical gradient; row-at-a-time so large backdrops stay fast."""
    w, h = size
    img = Image.new("RGB", size)
    px = img.load()
    for y in range(h):
        t = y / max(1, h - 1)
        lo, hi = stops[0], stops[-1]
        for i in range(len(stops) - 1):
            if stops[i][0] <= t <= stops[i + 1][0]:
                lo, hi = stops[i], stops[i + 1]
                break
        local = (t - lo[0]) / max(0.0001, hi[0] - lo[0])
        color = mix(lo[1], hi[1], clamp(local))
        for x in range(w):
            px[x, y] = color
    return img.convert("RGBA")


def glow_layer(
    size: tuple[int, int],
    center: tuple[float, float],
    radius: float,
    color: tuple[int, int, int],
    alpha: int,
    power: float = 2.1,
    blur: bool = True,
) -> Image.Image:
    layer = Image.new("RGBA", size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    cx, cy = center
    steps = max(10, int(radius / 3))
    for i in range(steps, 0, -1):
        t = i / steps
        a = round(alpha * (1 - t) ** power)
        if a <= 0:
            continue
        d.ellipse((cx - i, cy - i, cx + i, cy + i), fill=(*color, a))
    if blur and radius > 12:
        layer = layer.filter(ImageFilter.GaussianBlur(max(2, int(radius / 11))))
    return layer


def add_glow(
    img: Image.Image,
    center: tuple[float, float],
    radius: float,
    color: tuple[int, int, int],
    alpha: int,
    power: float = 2.1,
) -> None:
    img.alpha_composite(glow_layer(img.size, center, radius, color, alpha, power))


def apply_vignette(img: Image.Image, strength: int = 130) -> None:
    w, h = img.size
    mask = Image.new("L", img.size, 0)
    d = ImageDraw.Draw(mask)
    d.ellipse((-w * 0.14, -h * 0.10, w * 1.14, h * 1.10), fill=255)
    mask = mask.filter(ImageFilter.GaussianBlur(max(6, int(min(w, h) * 0.09))))
    dark = Image.new("RGBA", img.size, (*BASALT, 0))
    dark.putalpha(mask.point(lambda a: round((255 - a) * strength / 255)))
    img.alpha_composite(dark)


def mottle(img: Image.Image, seed: int, count: int = 22, alpha: int = 16) -> None:
    """Low-frequency stone variation; blur keeps PNG compression cheap."""
    rng = random.Random(seed)
    w, h = img.size
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    for _ in range(count):
        x, y = rng.uniform(0, w), rng.uniform(0, h)
        rx, ry = rng.uniform(w * 0.08, w * 0.34), rng.uniform(h * 0.05, h * 0.20)
        d.ellipse((x - rx, y - ry, x + rx, y + ry), fill=(*ELEVATED, rng.randint(alpha // 2, alpha)))
    img.alpha_composite(layer.filter(ImageFilter.GaussianBlur(max(10, int(min(w, h) * 0.06)))))


def ridge(
    img: Image.Image,
    y_frac: float,
    amp_frac: float,
    seed: int,
    fill: tuple[int, int, int] = STONE,
    rim_alpha: int = 95,
    rim_color: tuple[int, int, int] = MOLTEN,
) -> None:
    """Layered volcanic ridgeline with a warm rim on the lit edge."""
    rng = random.Random(seed)
    w, h = img.size
    step = max(8, w // 90)
    amp = h * amp_frac
    base = h * y_frac
    f1, f2 = rng.uniform(1.6, 3.2), rng.uniform(4.5, 8.0)
    p1, p2 = rng.uniform(0, 6.28), rng.uniform(0, 6.28)
    pts = []
    for x in range(-step, w + step * 2, step):
        y = (
            base
            + math.sin(x / w * f1 * 6.283 + p1) * amp
            + math.sin(x / w * f2 * 6.283 + p2) * amp * 0.34
            + math.sin(x / (w * 0.07) + p2) * amp * 0.07
        )
        pts.append((x, y))
    if rim_alpha:
        rim = Image.new("RGBA", img.size, (0, 0, 0, 0))
        rd = ImageDraw.Draw(rim)
        rd.line(pts, fill=(*rim_color, rim_alpha), width=max(3, w // 180), joint="curve")
        img.alpha_composite(rim.filter(ImageFilter.GaussianBlur(max(4, w // 110))))
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.polygon(pts + [(w + step * 2, h + 4), (-step, h + 4)], fill=(*fill, 255))
    img.alpha_composite(layer)


def cracks(
    img: Image.Image,
    top_frac: float,
    count: int,
    seed: int,
    color: tuple[int, int, int] = MOLTEN,
    alpha: int = 105,
) -> None:
    rng = random.Random(seed)
    w, h = img.size
    soft = Image.new("RGBA", img.size, (0, 0, 0, 0))
    sd = ImageDraw.Draw(soft)
    sharp = Image.new("RGBA", img.size, (0, 0, 0, 0))
    cd = ImageDraw.Draw(sharp)
    for _ in range(count):
        x = rng.uniform(0, w)
        y = rng.uniform(h * top_frac, h)
        pts = [(x, y)]
        for _ in range(rng.randint(3, 6)):
            x += rng.uniform(-w * 0.09, w * 0.09)
            y += rng.uniform(-h * 0.025, h * 0.045)
            pts.append((x, y))
        sd.line(pts, fill=(*color, alpha), width=max(4, w // 130), joint="curve")
        cd.line(pts, fill=(*mix(color, GOLD, 0.45), min(255, alpha + 90)), width=max(1, w // 420), joint="curve")
    img.alpha_composite(soft.filter(ImageFilter.GaussianBlur(max(3, w // 160))))
    img.alpha_composite(sharp)


def embers(
    img: Image.Image,
    count: int,
    seed: int,
    region: tuple[float, float, float, float] = (0.0, 0.0, 1.0, 1.0),
    intensity: float = 1.0,
    gold: float = 0.0,
) -> None:
    """Sparse, soft embers: tiny bright cores with a faint halo."""
    rng = random.Random(seed)
    w, h = img.size
    x0, y0, x1, y1 = region
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    for _ in range(count):
        x = rng.uniform(w * x0, w * x1)
        y = rng.uniform(h * y0, h * y1)
        r = rng.uniform(1.0, max(1.8, min(w, h) * 0.0045)) * intensity
        color = mix(AMBER, GOLD, rng.uniform(0.0, 0.35 + gold * 0.5))
        a = round(rng.randint(65, 150) * intensity)
        d.ellipse((x - r * 2.6, y - r * 2.6, x + r * 2.6, y + r * 2.6), fill=(*color, a // 6))
        d.ellipse((x - r, y - r, x + r, y + r), fill=(*color, a))
        d.ellipse((x - r * 0.38, y - r * 0.38, x + r * 0.38, y + r * 0.38), fill=(*INK, min(255, a + 60)))
    img.alpha_composite(layer)


def flame_points(
    cx: float, by: float, w: float, h: float, seed: float = 0.0, lean: float = 0.0
) -> list[tuple[float, float]]:
    pts: list[tuple[float, float]] = []
    for i in range(15):
        t = i / 14
        x = cx - (w / 2) * (math.sin(math.pi * t) ** 0.72) + lean * h * t * t
        y = by - h * t + math.sin(t * 7 + seed) * w * 0.035
        pts.append((x, y))
    for i in range(14, -1, -1):
        t = i / 14
        x = cx + (w / 2) * (math.sin(math.pi * t) ** 0.72) * (1 - 0.22 * t) + lean * h * t * t
        y = by - h * t + math.sin(t * 7 + seed + 1.1) * w * 0.035
        pts.append((x, y))
    return pts


def flame(
    img: Image.Image,
    cx: float,
    by: float,
    h: float,
    w: float,
    seed: int = 1,
    lean: float = 0.0,
    strength: float = 1.0,
) -> None:
    """Layered flame: deep ember shell -> orange -> amber -> gold core."""
    add_glow(img, (cx, by - h * 0.42), h * 0.78, EMBER, round(58 * strength), 2.4)
    add_glow(img, (cx, by - h * 0.32), h * 0.45, MOLTEN, round(42 * strength), 2.2)
    colors = [EMBER, MOLTEN, AMBER, GOLD, PALE]
    for i, scale in enumerate((1.0, 0.80, 0.58, 0.36, 0.17)):
        layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
        d = ImageDraw.Draw(layer)
        pts = flame_points(cx, by, w * scale, h * scale, seed * 0.7 + i, lean)
        alpha = round((190 if i == 0 else 235) * strength)
        d.polygon(pts, fill=(*colors[i], alpha))
        if i == 0:
            layer = layer.filter(ImageFilter.GaussianBlur(max(1, int(h * 0.018))))
        img.alpha_composite(layer)


def sprout(
    img: Image.Image,
    cx: float,
    by: float,
    scale: float,
    stage: str,
    seed: int,
) -> None:
    """Ember sprout: a dark stem carrying flame buds; brighter by stage."""
    stages = {
        "dim": ([EMBER, mix(EMBER, STONE, 0.45), mix(EMBER, BASALT, 0.3)], 22, 0.55),
        "base": ([EMBER, MOLTEN, AMBER], 78, 0.85),
        "bright": ([MOLTEN, AMBER, GOLD], 140, 1.0),
        "glow": ([AMBER, GOLD, PALE], 190, 1.15),
    }
    palette, glow_alpha, s = stages[stage]
    top = by - scale * 0.92 * s
    add_glow(img, (cx, top), scale * 0.62, palette[-1], glow_alpha, 2.3)
    stem = [
        (cx, by),
        (cx - scale * 0.06, by - scale * 0.32 * s),
        (cx + scale * 0.04, by - scale * 0.62 * s),
        (cx, top),
    ]
    rim = Image.new("RGBA", img.size, (0, 0, 0, 0))
    rd = ImageDraw.Draw(rim)
    rd.line(stem, fill=(*MOLTEN, round(90 * s)), width=max(3, int(scale * 0.075)), joint="curve")
    img.alpha_composite(rim.filter(ImageFilter.GaussianBlur(max(2, int(scale * 0.03)))))
    d = ImageDraw.Draw(img)
    d.line(stem, fill=(12, 7, 6, 255), width=max(2, int(scale * 0.045)), joint="curve")
    # two side buds and a crown flame
    for side, frac in ((-1, 0.48), (1, 0.63)):
        bx = cx + side * scale * 0.20 * s
        byy = by - scale * frac * s
        d.line([(cx, byy + scale * 0.12), (bx, byy)], fill=(16, 9, 7, 255), width=max(2, int(scale * 0.035)))
        flame(img, bx, byy, scale * 0.27 * s, scale * 0.13 * s, seed + int(side * 3), lean=side * 0.12, strength=s)
    flame(img, cx, top + scale * 0.05, scale * 0.47 * s, scale * 0.25 * s, seed, lean=0.07, strength=s)
    # basalt shard base
    d = ImageDraw.Draw(img)
    d.polygon(
        [
            (cx - scale * 0.34, by + scale * 0.07),
            (cx - scale * 0.20, by - scale * 0.035),
            (cx + scale * 0.03, by + scale * 0.01),
            (cx + scale * 0.24, by - scale * 0.045),
            (cx + scale * 0.35, by + scale * 0.07),
        ],
        fill=(*STONE, 255),
    )
    if stage in ("bright", "glow"):
        embers(img, 8 if stage == "bright" else 13, seed + 90, (0.15, 0.18, 0.85, 0.85), 0.9, gold=0.5)


def person(
    img: Image.Image,
    cx: float,
    base_y: float,
    scale: float,
    pose: str,
    seed: int = 0,
) -> None:
    """Distinct lifestyle silhouettes with a molten rim on the fire side."""
    rim = Image.new("RGBA", img.size, (0, 0, 0, 0))
    body = Image.new("RGBA", img.size, (0, 0, 0, 0))
    rr, bd = ImageDraw.Draw(rim), ImageDraw.Draw(body)
    dark = (10, 6, 5, 255)
    hot = (255, 138, 76, 78)

    def limb(points, width, joint="curve"):
        width = max(1, int(width * 1.28))
        for draw, color, wd in ((rr, hot, width + max(3, int(scale * 0.03))), (bd, dark, width)):
            draw.line(points, fill=color, width=wd, joint=joint)
            for px, py in points:
                draw.ellipse((px - wd / 2, py - wd / 2, px + wd / 2, py + wd / 2), fill=color)

    head_r = scale * 0.11
    hy = base_y - scale * (0.88 if pose != "read" and pose != "journal" else 0.72)
    if pose == "walk":
        hip = (cx, base_y - scale * 0.40)
        shoulder = (cx + scale * 0.03, base_y - scale * 0.74)
        limb([shoulder, hip], scale * 0.115)
        limb([hip, (cx - scale * 0.24, base_y)], scale * 0.075)
        limb([hip, (cx + scale * 0.27, base_y - scale * 0.04)], scale * 0.075)
        limb([shoulder, (cx - scale * 0.28, base_y - scale * 0.50)], scale * 0.058)
        limb([shoulder, (cx + scale * 0.31, base_y - scale * 0.56)], scale * 0.058)
    elif pose == "stretch":
        hip = (cx, base_y - scale * 0.42)
        shoulder = (cx, base_y - scale * 0.76)
        limb([shoulder, hip], scale * 0.11)
        limb([hip, (cx - scale * 0.26, base_y)], scale * 0.072)
        limb([hip, (cx + scale * 0.26, base_y)], scale * 0.072)
        limb([shoulder, (cx - scale * 0.30, base_y - scale * 1.16)], scale * 0.055)
        limb([shoulder, (cx + scale * 0.30, base_y - scale * 1.16)], scale * 0.055)
    elif pose == "music":
        hip = (cx, base_y - scale * 0.40)
        shoulder = (cx - scale * 0.04, base_y - scale * 0.74)
        limb([shoulder, hip], scale * 0.11)
        limb([hip, (cx - scale * 0.17, base_y)], scale * 0.072)
        limb([hip, (cx + scale * 0.18, base_y)], scale * 0.072)
        limb([shoulder, (cx + scale * 0.23, base_y - scale * 0.53)], scale * 0.055)
        limb([shoulder, (cx - scale * 0.20, base_y - scale * 0.55)], scale * 0.055)
        head_r *= 1.05
    else:  # read / journal — seated, leaning toward the light
        hip = (cx, base_y - scale * 0.10)
        shoulder = (cx + scale * 0.15, base_y - scale * 0.56)
        limb([shoulder, hip], scale * 0.12)
        limb([hip, (cx + scale * 0.36, base_y - scale * 0.08)], scale * 0.075)
        limb([hip, (cx - scale * 0.22, base_y + scale * 0.01)], scale * 0.075)
        limb([shoulder, (cx + scale * 0.42, base_y - scale * 0.24)], scale * 0.055)
        limb([shoulder, (cx + scale * 0.34, base_y - scale * 0.30)], scale * 0.055)

    for draw, color in ((rr, hot), (bd, dark)):
        draw.ellipse((cx - head_r, hy - head_r, cx + head_r, hy + head_r), fill=color)
    img.alpha_composite(rim.filter(ImageFilter.GaussianBlur(max(2, int(scale * 0.025)))))
    img.alpha_composite(body)

    d = ImageDraw.Draw(img)
    if pose == "music":
        # headphones and rising sound arcs, distinct from Ocean's notes
        d.arc(
            (cx - head_r * 1.35, hy - head_r * 1.35, cx + head_r * 1.35, hy + head_r * 1.35),
            185, 355, fill=(*AMBER, 220), width=max(2, int(scale * 0.035)),
        )
        for side in (-1, 1):
            ex = cx + side * head_r * 1.2
            d.ellipse((ex - head_r * 0.32, hy - head_r * 0.38, ex + head_r * 0.32, hy + head_r * 0.38), fill=(*MOLTEN, 235))
        for i in range(3):
            r = scale * (0.20 + i * 0.09)
            d.arc((cx + scale * 0.30 - r, hy - r, cx + scale * 0.30 + r, hy + r), 305, 55, fill=(*AMBER, 150 - i * 32), width=2)
    elif pose in ("read", "journal"):
        # open book / journal lit by the fire
        bx, by = cx + scale * 0.50, base_y - scale * 0.26
        bw, bh = scale * 0.30, scale * 0.17
        d.polygon([(bx - bw, by - bh * 0.35), (bx - scale * 0.02, by), (bx - scale * 0.02, by + bh), (bx - bw, by + bh * 0.65)], fill=(*GOLD, 220))
        d.polygon([(bx + bw, by - bh * 0.35), (bx + scale * 0.02, by), (bx + scale * 0.02, by + bh), (bx + bw, by + bh * 0.65)], fill=(*AMBER, 215))
        d.line([(bx, by), (bx, by + bh)], fill=(*EMBER, 220), width=2)
    if pose == "walk":
        # a short trail of disturbed embers behind the stride
        for i in range(5):
            x = cx - scale * (0.42 + i * 0.13)
            y = base_y + scale * 0.02 + (i % 2) * scale * 0.02
            d.ellipse((x - 3, y - 2, x + 3, y + 2), fill=(*AMBER, 90 - i * 12))


def gear(img: Image.Image, cx: float, cy: float, r: float, seed: int) -> None:
    add_glow(img, (cx, cy), r * 1.5, MOLTEN, 78, 2.3)
    teeth = 10
    outer: list[tuple[float, float]] = []
    for i in range(teeth * 4):
        a = i / (teeth * 4) * math.tau
        phase = i % 4
        rr = r * (1.17 if phase in (1, 2) else 0.96)
        outer.append((cx + math.cos(a) * rr, cy + math.sin(a) * rr))
    d = ImageDraw.Draw(img)
    d.polygon(outer, fill=(*mix(STONE, EMBER, 0.35), 245))
    for fill, scale, alpha in ((EMBER, 0.94, 210), (MOLTEN, 0.82, 230), (AMBER, 0.66, 240), (GOLD, 0.48, 250)):
        d = ImageDraw.Draw(img)
        pts = [(cx + (x - cx) * scale, cy + (y - cy) * scale) for x, y in outer]
        d.polygon(pts, fill=(*fill, alpha))
    d = ImageDraw.Draw(img)
    d.ellipse((cx - r * 0.27, cy - r * 0.27, cx + r * 0.27, cy + r * 0.27), fill=(0, 0, 0, 0))
    d.arc((cx - r * 0.80, cy - r * 0.80, cx + r * 0.80, cy + r * 0.80), 190, 320, fill=(*PALE, 190), width=max(2, int(r * 0.035)))
    embers(img, 7, seed, (0.15, 0.1, 0.85, 0.8), 0.8)


def bell(img: Image.Image, cx: float, cy: float, s: float, seed: int, bright: bool = True) -> None:
    add_glow(img, (cx, cy + s * 0.08), s * 1.15, AMBER if bright else EMBER, 70 if bright else 34, 2.3)
    layers = [EMBER, MOLTEN, AMBER, GOLD] if bright else [EMBER, mix(EMBER, STONE, 0.4), MOLTEN]
    for i, color in enumerate(layers):
        sc = 1.0 - i * 0.13
        top = cy - s * 0.52 * sc
        bottom = cy + s * 0.38 * sc
        half_top, half_bottom = s * 0.22 * sc, s * 0.56 * sc
        d = ImageDraw.Draw(img)
        d.polygon(
            [
                (cx - half_top, top),
                (cx + half_top, top),
                (cx + half_top * 1.5, cy - s * 0.02),
                (cx + half_bottom, bottom),
                (cx - half_bottom, bottom),
                (cx - half_top * 1.5, cy - s * 0.02),
            ],
            fill=(*color, 220 + i * 10),
        )
    d = ImageDraw.Draw(img)
    d.ellipse((cx - s * 0.56, cy + s * 0.33, cx + s * 0.56, cy + s * 0.45), fill=(*GOLD, 235))
    d.ellipse((cx - s * 0.15, cy + s * 0.47, cx + s * 0.15, cy + s * 0.61), fill=(*AMBER, 235))
    d.ellipse((cx - s * 0.11, cy - s * 0.60, cx + s * 0.11, cy - s * 0.48), fill=(*MOLTEN, 235))
    d.arc((cx - s * 0.72, cy + s * 0.18, cx + s * 0.72, cy + s * 0.90), 20, 65, fill=(*PALE, 150), width=2)
    if bright:
        embers(img, 6, seed, (0.2, 0.08, 0.8, 0.65), 0.7)


def stone_base(img: Image.Image, cx: float, by: float, w: float, seed: int) -> None:
    rng = random.Random(seed)
    d = ImageDraw.Draw(img)
    d.ellipse((cx - w * 0.6, by - w * 0.11, cx + w * 0.6, by + w * 0.13), fill=(*STONE, 255))
    for i in range(5):
        x = cx + rng.uniform(-w * 0.65, w * 0.65)
        s = rng.uniform(w * 0.05, w * 0.12)
        d.polygon([(x - s, by + w * 0.05), (x - s * 0.4, by - s * 0.9), (x + s * 0.7, by - s * 0.3), (x + s, by + w * 0.05)], fill=(*ELEVATED, 255))
    d.arc((cx - w * 0.57, by - w * 0.10, cx + w * 0.57, by + w * 0.11), 195, 345, fill=(*MOLTEN, 110), width=3)


def basalt_scene(
    size: tuple[int, int],
    seed: int,
    light: tuple[float, float],
    light_radius: float,
    light_alpha: int,
    ridges: int = 2,
    crack_count: int = 8,
    ember_count: int = 16,
    vertical_stops: list[tuple[float, tuple[int, int, int]]] | None = None,
) -> Image.Image:
    """One light source, layered basalt ridges, molten fissures, ember sparks."""
    stops = vertical_stops or [(0.0, BASALT), (0.55, SURFACE), (1.0, ELEVATED)]
    img = gradient(size, stops)
    mottle(img, seed)
    w, h = size
    add_glow(img, (w * light[0], h * light[1]), light_radius, EMBER, light_alpha, 2.5)
    add_glow(img, (w * light[0], h * light[1]), light_radius * 0.55, MOLTEN, int(light_alpha * 0.65), 2.2)
    for i in range(ridges):
        ridge(img, 0.70 + i * 0.10, 0.055 + i * 0.015, seed + 10 + i, fill=mix(STONE, ELEVATED, i * 0.22), rim_alpha=100 - i * 30)
    cracks(img, 0.72, crack_count, seed + 31, alpha=95)
    embers(img, ember_count, seed + 51, (0.05, 0.08, 0.95, 0.86), 1.0)
    apply_vignette(img, 125)
    return img


def transparent_canvas(size: tuple[int, int]) -> Image.Image:
    return Image.new("RGBA", size, (0, 0, 0, 0))


def save(img: Image.Image, path: Path, quantize: bool = False) -> None:
    if quantize:
        img.convert("RGB").quantize(colors=192, method=Image.Quantize.MEDIANCUT).save(path, optimize=True)
    elif img.mode == "RGBA":
        img.save(path, optimize=True, compress_level=9)
    else:
        img.convert("RGB").save(path, optimize=True, compress_level=9)


# --- scene slots -----------------------------------------------------------

def scene_slot(name: str, size: tuple[int, int], seed: int, motif: str, light: tuple[float, float]) -> None:
    img = basalt_scene(
        size, seed, light, min(size) * 0.52, 88,
        ridges=2, crack_count=7, ember_count=14,
    )
    w, h = size
    d = ImageDraw.Draw(img)
    if motif == "read":
        person(img, w * 0.40, h * 0.96, h * 0.30, "read", seed)
    elif motif == "music":
        person(img, w * 0.52, h * 0.96, h * 0.30, "music", seed)
    elif motif == "stretch":
        person(img, w * 0.50, h * 0.96, h * 0.27, "stretch", seed)
    elif motif == "walk":
        person(img, w * 0.56, h * 0.96, h * 0.30, "walk", seed)
    elif motif == "embers":  # ACTIVITY_LEAVES -> rising ember wisps
        rng = random.Random(seed)
        for i in range(8):
            x = w * (0.07 + i * 0.118)
            height = h * rng.uniform(0.48, 0.76)
            phase = rng.uniform(0, 6.28)
            sway = w * rng.uniform(0.035, 0.07)
            pts = [
                (x + math.sin(t * 3.2 + phase) * sway * t, h * 0.97 - t * height)
                for t in (j / 20 for j in range(21))
            ]
            glow = Image.new("RGBA", size, (0, 0, 0, 0))
            gd = ImageDraw.Draw(glow)
            gd.line(pts, fill=(*MOLTEN, 110), width=max(4, w // 120), joint="curve")
            img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(max(5, w // 90))))
            d = ImageDraw.Draw(img)
            d.line(pts, fill=(*AMBER, 130), width=max(2, w // 300), joint="curve")
            flame(img, pts[-1][0], pts[-1][1] + h * 0.02, h * 0.10, w * 0.042, seed + i, strength=0.85)
    elif motif == "stones":  # ACTIVITY_STONES -> basalt field with molten seams
        rng = random.Random(seed)
        for i in range(17):
            x, y = rng.uniform(0, w), rng.uniform(h * 0.63, h)
            rx, ry = rng.uniform(w * 0.04, w * 0.13), rng.uniform(h * 0.02, h * 0.055)
            d.ellipse((x - rx, y - ry, x + rx, y + ry), fill=(*mix(ELEVATED, STONE, rng.uniform(0.2, 0.8)), 245))
            d.arc((x - rx, y - ry, x + rx, y + ry), 195, 345, fill=(*AMBER, rng.randint(50, 110)), width=2)
    elif motif == "hearth":  # ACTIVITY_FOREST -> a ring of basalt stones around a fire
        stone_base(img, w * 0.5, h * 0.90, w * 0.55, seed)
        flame(img, w * 0.5, h * 0.88, h * 0.35, w * 0.20, seed)
    elif motif == "journal":
        person(img, w * 0.44, h * 0.96, h * 0.28, "journal", seed)
    # a soft warm light pool on the ground under every subject
    add_glow(img, (w * light[0], h * 0.93), w * 0.35, AMBER, 32, 2.4)
    apply_vignette(img, 55)
    save(img.convert("RGB"), OUT / f"fire_{name}.png")


def home_card(size: tuple[int, int], seed: int) -> None:
    img = basalt_scene(size, seed, (0.80, 0.36), size[1] * 0.85, 118, ridges=2, crack_count=6, ember_count=14)
    w, h = size
    stone_base(img, w * 0.80, h * 0.86, w * 0.22, seed)
    flame(img, w * 0.80, h * 0.84, h * 0.58, w * 0.10, seed, lean=0.05)
    person(img, w * 0.58, h * 0.99, h * 0.29, "walk", seed)
    # keep the left 55% dark for the live CTA
    dark = Image.new("RGBA", size, (0, 0, 0, 0))
    dd = ImageDraw.Draw(dark)
    dd.rectangle((0, 0, int(w * 0.56), h), fill=(*BASALT, 190))
    img.alpha_composite(dark.filter(ImageFilter.GaussianBlur(int(w * 0.06))))
    apply_vignette(img, 70)
    save(img.convert("RGB"), OUT / "fire_home_card_bg.png")


def recommendation(name: str, seed: int, motif: str) -> None:
    img = basalt_scene((480, 480), seed, (0.70, 0.28), 210, 82, ridges=1, crack_count=4, ember_count=8)
    w, h = img.size
    if motif == "walk":
        person(img, w * 0.55, h * 0.94, h * 0.42, "walk", seed)
    elif motif == "music":
        person(img, w * 0.50, h * 0.94, h * 0.42, "music", seed)
    else:
        person(img, w * 0.46, h * 0.94, h * 0.40, "journal", seed)
    add_glow(img, (w * 0.70, h * 0.90), 110, AMBER, 38)
    apply_vignette(img, 55)
    save(img.convert("RGB"), OUT / f"fire_recommendation_{name}.png")


# --- transparent slots -----------------------------------------------------

def ember_slot(name: str, size: tuple[int, int], seed: int, stage: str, scale_frac: float = 0.55) -> None:
    img = transparent_canvas(size)
    w, h = size
    stone_base(img, w * 0.5, h * 0.90, w * 0.56, seed)
    sprout(img, w * 0.5, h * 0.88, min(w, h) * scale_frac, stage, seed)
    save(img, OUT / f"fire_{name}.png")


def hero_leaves(size: tuple[int, int], seed: int) -> None:
    """Focus hero: rising ember wisps instead of leaves or fireflies."""
    rng = random.Random(seed)
    img = transparent_canvas(size)
    w, h = size
    add_glow(img, (w * 0.5, h * 0.80), w * 0.42, EMBER, 44, 2.4)
    for i in range(9):
        x = w * (0.06 + i * 0.111) + rng.uniform(-w * 0.02, w * 0.02)
        height = h * rng.uniform(0.48, 0.82)
        phase = rng.uniform(0, 6.28)
        sway = w * rng.uniform(0.035, 0.075)
        pts = [
            (
                x + math.sin(t * 3.4 + phase) * sway * t + math.sin(t * 1.6 + phase) * sway * 0.5,
                h * 0.98 - t * height,
            )
            for t in (j / 24 for j in range(25))
        ]
        glow = Image.new("RGBA", size, (0, 0, 0, 0))
        gd = ImageDraw.Draw(glow)
        gd.line(pts, fill=(*MOLTEN, 120), width=max(4, int(w * 0.014)), joint="curve")
        img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(max(5, int(w * 0.012)))))
        d = ImageDraw.Draw(img)
        d.line(pts, fill=(*AMBER, 150), width=max(2, int(w * 0.006)), joint="curve")
        tip = pts[-1]
        flame(img, tip[0], tip[1] + h * 0.025, h * rng.uniform(0.11, 0.17), w * 0.045, seed + i, lean=0.08, strength=0.95)
    embers(img, 16, seed + 7, (0.05, 0.10, 0.95, 0.92), 0.85)
    save(img, OUT / "fire_focus_hero_leaves.png")


def settings_hero(name: str, size: tuple[int, int], seed: int, kind: str) -> None:
    img = transparent_canvas(size)
    w, h = size
    if kind == "gear":
        gear(img, w * 0.5, h * 0.48, min(w, h) * 0.27, seed)
    else:
        bell(img, w * 0.5, h * 0.50, min(w, h) * 0.44, seed)
    save(img, OUT / f"fire_{name}.png")


def notification_bell(size: tuple[int, int], seed: int) -> None:
    img = transparent_canvas(size)
    bell(img, size[0] * 0.5, size[1] * 0.48, min(size) * 0.42, seed)
    save(img, OUT / "fire_notification_bell.png")


def all_caught_up(size: tuple[int, int], seed: int) -> None:
    img = transparent_canvas(size)
    w, h = size
    add_glow(img, (w * 0.5, h * 0.58), w * 0.40, AMBER, 44, 2.4)
    d = ImageDraw.Draw(img)
    d.ellipse((w * 0.20, h * 0.24, w * 0.80, h * 0.84), outline=(*GOLD, 105), width=max(2, w // 150))
    stone_base(img, w * 0.5, h * 0.76, w * 0.42, seed)
    flame(img, w * 0.5, h * 0.74, h * 0.30, w * 0.16, seed, strength=0.82)
    save(img, OUT / "fire_all_caught_up.png")


def logo(size: tuple[int, int], seed: int) -> None:
    img = transparent_canvas(size)
    w, h = size
    add_glow(img, (w * 0.5, h * 0.56), w * 0.42, MOLTEN, 58, 2.4)
    d = ImageDraw.Draw(img)
    d.ellipse((w * 0.12, h * 0.12, w * 0.88, h * 0.88), outline=(*EMBER, 150), width=max(3, w // 64))
    flame(img, w * 0.5, h * 0.79, h * 0.58, w * 0.30, seed, lean=0.06)
    flame(img, w * 0.54, h * 0.75, h * 0.31, w * 0.13, seed + 5, lean=-0.05, strength=0.9)
    embers(img, 9, seed + 11, (0.18, 0.12, 0.82, 0.7), 0.7)
    save(img, OUT / "fire_logo.png")


def garden_stage(name: str, size: tuple[int, int], seed: int, stage: str) -> None:
    img = transparent_canvas(size)
    w, h = size
    stone_base(img, w * 0.5, h * 0.86, w * 0.54, seed)
    if stage == "spark":
        add_glow(img, (w * 0.5, h * 0.79), w * 0.28, EMBER, 62, 2.4)
        flame(img, w * 0.5, h * 0.82, h * 0.13, w * 0.07, seed, strength=0.75)
        embers(img, 3, seed + 3, (0.4, 0.55, 0.6, 0.8), 0.55)
    elif stage == "flame":
        flame(img, w * 0.5, h * 0.83, h * 0.44, w * 0.18, seed)
        embers(img, 7, seed + 3, (0.25, 0.3, 0.75, 0.85), 0.7)
    elif stage == "blaze":
        add_glow(img, (w * 0.5, h * 0.62), w * 0.44, MOLTEN, 76, 2.3)
        flame(img, w * 0.37, h * 0.84, h * 0.42, w * 0.14, seed + 1, lean=-0.12)
        flame(img, w * 0.63, h * 0.84, h * 0.46, w * 0.15, seed + 2, lean=0.12)
        flame(img, w * 0.5, h * 0.84, h * 0.60, w * 0.18, seed + 3)
        embers(img, 15, seed + 4, (0.15, 0.15, 0.85, 0.9), 0.95)
    else:  # everlasting
        add_glow(img, (w * 0.5, h * 0.55), w * 0.46, GOLD, 68, 2.4)
        d = ImageDraw.Draw(img)
        d.ellipse((w * 0.17, h * 0.16, w * 0.83, h * 0.82), outline=(*GOLD, 130), width=max(2, w // 150))
        flame(img, w * 0.5, h * 0.83, h * 0.56, w * 0.21, seed, strength=1.1)
        embers(img, 16, seed + 5, (0.15, 0.1, 0.85, 0.9), 1.0, gold=0.6)
    save(img, OUT / f"fire_garden_{name}.png")


def app_limits_hero(size: tuple[int, int], seed: int) -> None:
    img = transparent_canvas(size)
    w, h = size
    add_glow(img, (w * 0.5, h * 0.52), w * 0.38, MOLTEN, 52, 2.4)
    d = ImageDraw.Draw(img)
    pad = w * 0.03
    body = (pad, h * 0.14, w - pad, h * 0.88)
    d.rounded_rectangle(body, radius=w * 0.10, fill=(16, 10, 8, 255), outline=(*MOLTEN, 145), width=max(2, w // 150))
    d.rounded_rectangle((w * 0.20, h * 0.19, w * 0.80, h * 0.79), radius=w * 0.05, fill=(*SURFACE, 255), outline=(*EMBER, 170), width=2)
    # a molten seal: circle + small flame, no text
    d.ellipse((w * 0.34, h * 0.32, w * 0.66, h * 0.64), fill=(*EMBER, 170))
    d.ellipse((w * 0.37, h * 0.35, w * 0.63, h * 0.61), outline=(*GOLD, 180), width=max(2, w // 140))
    flame(img, w * 0.5, h * 0.59, h * 0.22, w * 0.13, seed, strength=0.95)
    d = ImageDraw.Draw(img)
    d.rounded_rectangle((w * 0.44, h * 0.83, w * 0.56, h * 0.855), radius=w * 0.02, fill=(*MOLTEN, 120))
    embers(img, 8, seed + 4, (0.12, 0.08, 0.88, 0.9), 0.75)
    save(img, OUT / "fire_app_limits_hero.png")


# --- full-bleed backdrops --------------------------------------------------

def first_session(size: tuple[int, int], seed: int) -> None:
    w, h = size
    img = gradient(size, [(0.0, (11, 7, 6)), (0.45, BASALT), (0.72, SURFACE), (1.0, (16, 9, 7))])
    mottle(img, seed, 20, 13)
    # upper 50% is deliberately quiet for the live glass card
    add_glow(img, (w * 0.68, h * 0.66), w * 0.72, EMBER, 78, 2.5)
    add_glow(img, (w * 0.68, h * 0.70), w * 0.38, MOLTEN, 52, 2.2)
    ridge(img, 0.74, 0.035, seed + 2, fill=mix(STONE, ELEVATED, 0.2), rim_alpha=90)
    ridge(img, 0.88, 0.025, seed + 3, fill=STONE, rim_alpha=55)
    stone_base(img, w * 0.64, h * 0.885, w * 0.36, seed)
    flame(img, w * 0.64, h * 0.87, h * 0.15, w * 0.12, seed)
    person(img, w * 0.36, h * 0.90, h * 0.15, "journal", seed)
    cracks(img, 0.80, 6, seed + 9, alpha=75)
    embers(img, 13, seed + 13, (0.10, 0.42, 0.95, 0.90), 0.9)
    shade = Image.new("RGBA", size, (0, 0, 0, 0))
    sd = ImageDraw.Draw(shade)
    sd.rectangle((0, 0, w, int(h * 0.50)), fill=(*BASALT, 235))
    img.alpha_composite(shade.filter(ImageFilter.GaussianBlur(int(h * 0.06))))
    apply_vignette(img, 110)
    save(img, OUT / "first_session_fire.png")


def garden_backdrop(size: tuple[int, int], seed: int) -> None:
    w, h = size
    img = gradient(size, [(0.0, BASALT), (0.48, SURFACE), (1.0, ELEVATED)])
    mottle(img, seed, 26, 15)
    add_glow(img, (w * 0.5, h * 0.65), w * 0.62, EMBER, 96, 2.4)
    add_glow(img, (w * 0.5, h * 0.69), w * 0.31, MOLTEN, 72, 2.2)
    for i in range(3):
        ridge(img, 0.60 + i * 0.11, 0.045 + i * 0.012, seed + i, fill=mix(STONE, SURFACE, i * 0.28), rim_alpha=105 - i * 25)
    stone_base(img, w * 0.5, h * 0.79, w * 0.40, seed)
    flame(img, w * 0.5, h * 0.78, h * 0.14, w * 0.08, seed)
    cracks(img, 0.74, 10, seed + 21, alpha=100)
    embers(img, 18, seed + 31, (0.08, 0.30, 0.92, 0.92), 1.0)
    apply_vignette(img, 120)
    save(img, OUT / "fire_garden_backdrop.png")


def update_hero(size: tuple[int, int], seed: int) -> None:
    w, h = size
    img = gradient(size, [(0.0, BASALT), (0.52, SURFACE), (1.0, ELEVATED)])
    mottle(img, seed, 22, 14)
    add_glow(img, (w * 0.76, h * 0.68), w * 0.58, EMBER, 92, 2.4)
    add_glow(img, (w * 0.76, h * 0.72), w * 0.28, MOLTEN, 60, 2.2)
    ridge(img, 0.70, 0.05, seed + 2, fill=mix(STONE, SURFACE, 0.3), rim_alpha=100)
    ridge(img, 0.86, 0.03, seed + 3, fill=STONE, rim_alpha=60)
    stone_base(img, w * 0.76, h * 0.85, w * 0.25, seed)
    flame(img, w * 0.76, h * 0.84, h * 0.19, w * 0.09, seed, lean=0.06)
    embers(img, 15, seed + 8, (0.30, 0.32, 0.98, 0.92), 0.95)
    shade = Image.new("RGBA", size, (0, 0, 0, 0))
    ImageDraw.Draw(shade).rectangle((0, 0, int(w * 0.62), int(h * 0.58)), fill=(*BASALT, 225))
    img.alpha_composite(shade.filter(ImageFilter.GaussianBlur(int(w * 0.09))))
    apply_vignette(img, 115)
    save(img, OUT / "fire_update_hero.png")


def value_prop(page: int) -> None:
    size = (941, 2050)
    seed = 100 + page
    w, h = size
    img = gradient(size, [(0.0, (11, 7, 6)), (0.38, BASALT), (0.70, SURFACE), (1.0, (17, 10, 8))])
    mottle(img, seed, 26, 14)
    if page == 1:
        # Put down the phone, walk toward the ember horizon.
        add_glow(img, (w * 0.60, h * 0.66), w * 0.92, EMBER, 92, 2.5)
        add_glow(img, (w * 0.60, h * 0.70), w * 0.46, MOLTEN, 66, 2.2)
        ridge(img, 0.72, 0.035, seed, fill=mix(STONE, SURFACE, 0.25), rim_alpha=105)
        ridge(img, 0.86, 0.022, seed + 1, fill=STONE, rim_alpha=60)
        stone_base(img, w * 0.60, h * 0.90, w * 0.24, seed)
        flame(img, w * 0.60, h * 0.88, h * 0.13, w * 0.085, seed)
        person(img, w * 0.38, h * 0.90, h * 0.20, "walk", seed)
        cracks(img, 0.82, 8, seed + 4, alpha=85)
    elif page == 2:
        # The ember sprout: small habits, steady flame.
        add_glow(img, (w * 0.58, h * 0.64), w * 0.80, EMBER, 92, 2.5)
        add_glow(img, (w * 0.58, h * 0.68), w * 0.40, AMBER, 55, 2.2)
        ridge(img, 0.79, 0.030, seed, fill=mix(STONE, SURFACE, 0.3), rim_alpha=95)
        ridge(img, 0.92, 0.020, seed + 1, fill=STONE, rim_alpha=50)
        sprout(img, w * 0.58, h * 0.87, w * 0.60, "bright", seed)
        cracks(img, 0.86, 6, seed + 4, alpha=70)
    else:
        # A calm fire; company and warmth without noise.
        add_glow(img, (w * 0.52, h * 0.68), w * 0.95, EMBER, 96, 2.5)
        add_glow(img, (w * 0.52, h * 0.72), w * 0.50, AMBER, 62, 2.2)
        ridge(img, 0.76, 0.032, seed, fill=mix(STONE, SURFACE, 0.25), rim_alpha=100)
        ridge(img, 0.90, 0.022, seed + 1, fill=STONE, rim_alpha=55)
        stone_base(img, w * 0.55, h * 0.90, w * 0.38, seed)
        flame(img, w * 0.55, h * 0.88, h * 0.14, w * 0.10, seed)
        person(img, w * 0.28, h * 0.92, h * 0.16, "stretch", seed)
        cracks(img, 0.84, 7, seed + 4, alpha=80)
    embers(img, 16, seed + 12, (0.07, 0.40, 0.95, 0.94), 0.95)
    # Live headline/body copy occupies the top ~42%; keep it near-black.
    shade = Image.new("RGBA", size, (0, 0, 0, 0))
    ImageDraw.Draw(shade).rectangle((0, 0, w, int(h * 0.43)), fill=(*BASALT, 245))
    img.alpha_composite(shade.filter(ImageFilter.GaussianBlur(int(h * 0.06))))
    apply_vignette(img, 115)
    save(img, NODPI / f"nudgey_value_prop_fire_{page}.png")


def notification_art(state: str, seed: int) -> None:
    size = (220, 216)
    w, h = size
    img = gradient(size, [(0.0, BASALT), (0.6, SURFACE), (1.0, ELEVATED)])
    add_glow(img, (w * 0.5, h * 0.70), 105, EMBER, 95 if state != "paused" else 48, 2.4)
    add_glow(img, (w * 0.5, h * 0.74), 58, MOLTEN, 70 if state != "paused" else 28, 2.2)
    ridge(img, 0.72, 0.055, seed, fill=STONE, rim_alpha=80)
    d = ImageDraw.Draw(img)
    d.ellipse((w * 0.22, h * 0.74, w * 0.78, h * 0.95), fill=(*STONE, 255))
    if state == "active":
        flame(img, w * 0.5, h * 0.80, h * 0.47, w * 0.25, seed)
        embers(img, 10, seed + 2, (0.12, 0.18, 0.88, 0.85), 0.8)
    elif state == "paused":
        flame(img, w * 0.5, h * 0.82, h * 0.20, w * 0.14, seed, strength=0.55)
        embers(img, 4, seed + 2, (0.25, 0.35, 0.75, 0.85), 0.5)
    elif state == "break":
        add_glow(img, (w * 0.5, h * 0.78), 72, AMBER, 44, 2.5)
        flame(img, w * 0.5, h * 0.83, h * 0.13, w * 0.10, seed, strength=0.62)
    else:  # completed
        add_glow(img, (w * 0.5, h * 0.56), 92, GOLD, 70, 2.4)
        d = ImageDraw.Draw(img)
        d.ellipse((w * 0.16, h * 0.20, w * 0.84, h * 0.88), outline=(*GOLD, 130), width=2)
        flame(img, w * 0.5, h * 0.82, h * 0.50, w * 0.26, seed, strength=1.05)
        embers(img, 12, seed + 2, (0.10, 0.14, 0.90, 0.86), 0.9, gold=0.6)
    apply_vignette(img, 95)
    # Rounded corners match Ocean's notification artwork on the device.
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, w - 1, h - 1), radius=36, fill=255)
    img.putalpha(mask)
    save(img, NODPI / f"fire_notif_art_{state}.png")


def main() -> None:
    # 33 ThemeAssetSlot resources.
    home_card((1200, 560), 11)
    scene_slot("home_activity_walk", (720, 680), 21, "walk", (0.76, 0.24))
    scene_slot("home_activity_read", (720, 680), 22, "read", (0.30, 0.26))
    scene_slot("home_activity_music", (720, 680), 23, "music", (0.78, 0.28))
    scene_slot("home_activity_stretch", (720, 680), 24, "stretch", (0.26, 0.24))
    scene_slot("activity_forest", (720, 680), 31, "hearth", (0.50, 0.32))
    scene_slot("activity_leaves", (720, 680), 32, "embers", (0.28, 0.26))
    scene_slot("activity_stones", (720, 680), 33, "stones", (0.70, 0.28))
    scene_slot("activity_walk", (720, 680), 34, "walk", (0.76, 0.22))
    ember_slot("activity_sapling", (512, 512), 41, "base")
    ember_slot("activity_sapling_bright", (512, 512), 42, "bright")
    ember_slot("activity_sapling_dim", (512, 512), 43, "dim")
    ember_slot("activity_sapling_glow", (512, 512), 44, "glow")
    ember_slot("focus_sapling", (512, 512), 51, "base")
    hero_leaves((800, 600), 61)
    ember_slot("missions_sapling", (600, 600), 52, "bright")
    ember_slot("progress_sapling", (600, 600), 53, "glow")
    ember_slot("profile_sapling", (600, 600), 54, "base")
    settings_hero("settings_hero_bell", (512, 512), 62, "bell")
    settings_hero("settings_hero_gear", (600, 600), 63, "gear")
    notification_bell((512, 512), 64)
    all_caught_up((600, 600), 65)
    recommendation("walk", 71, "walk")
    recommendation("music", 72, "music")
    recommendation("journal", 73, "journal")
    logo((512, 512), 81)
    garden_stage("coral", (600, 600), 82, "spark")
    garden_stage("jellyfish", (600, 600), 83, "flame")
    garden_stage("manta", (600, 600), 84, "blaze")
    garden_stage("turtle", (600, 600), 85, "everlasting")
    garden_backdrop((1080, 1920), 86)
    app_limits_hero((600, 600), 87)
    update_hero((1080, 1920), 88)

    # First-session backdrop + onboarding + notification state art.
    first_session((941, 2050), 91)
    for page in (1, 2, 3):
        value_prop(page)
    for state, seed in (("active", 101), ("paused", 102), ("break", 103), ("completed", 104)):
        notification_art(state, seed)


if __name__ == "__main__":
    main()
    print(f"Generated Fire art in {OUT} and {NODPI}")
