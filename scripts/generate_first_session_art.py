#!/usr/bin/env python3
"""Generate bright, text-free full-bleed art for the first-session card.

Two backdrops, one per identity:
  * first_session_ocean.png  — sunlit underwater: light rays, fish, bubbles,
    seaweed and coral, sandy rippled floor.
  * first_session_forest.png — light botanical: soft green wash, drifting
    leaves, leafy branch, grasses and mossy stones.

Deterministic and replaceable: swap either PNG for a designed asset with the
same name. Run from the repository root:

    python3 scripts/generate_first_session_art.py
"""
from __future__ import annotations

import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

OUT = Path("core/designsystem/src/commonMain/composeResources/drawable")
OUT.mkdir(parents=True, exist_ok=True)

W, H = 940, 2040  # roughly a 9:19.5 phone aspect
random.seed(20261129)


def lerp(a: int, b: int, t: float) -> int:
    return round(a + (b - a) * t)


def mix(a, b, t):
    return tuple(lerp(a[i], b[i], t) for i in range(3))


def vertical_gradient(size, stops):
    w, h = size
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        t = y / max(1, h - 1)
        for i in range(len(stops) - 1):
            p0, c0 = stops[i]
            p1, c1 = stops[i + 1]
            if p0 <= t <= p1:
                lt = (t - p0) / max(1e-6, p1 - p0)
                c = mix(c0, c1, lt)
                break
        else:
            c = stops[-1][1]
        for x in range(w):
            px[x, y] = c
    return img


def paste_layer(base, layer):
    base.paste(layer, (0, 0), layer)


# ---------------------------------------------------------------- ocean ----
def ocean_art():
    img = vertical_gradient(
        (W, H),
        [
            (0.0, (226, 250, 250)),
            (0.18, (166, 235, 237)),
            (0.45, (112, 214, 220)),
            (0.72, (74, 187, 199)),
            (1.0, (48, 156, 172)),
        ],
    )
    rays = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    rd = ImageDraw.Draw(rays)
    for i in range(9):
        x = int(W * (0.08 + i * 0.10))
        spread = 120 + i * 14
        rd.polygon(
            [
                (x - 30, -20),
                (x + 30, -20),
                (x + spread, int(H * 0.62)),
                (x - spread, int(H * 0.62)),
            ],
            fill=(255, 255, 245, 26),
        )
    rays = rays.filter(ImageFilter.GaussianBlur(42))
    paste_layer(img, rays)

    d = ImageDraw.Draw(img, "RGBA")
    # Bubbles rising on the left and right.
    for _ in range(26):
        bx = random.randint(30, int(W * 0.34))
        by = random.randint(int(H * 0.05), int(H * 0.72))
        r = random.randint(4, 15)
        d.ellipse([bx - r, by - r, bx + r, by + r], outline=(255, 255, 255, 150), width=2)
        d.ellipse([bx - r + 3, by - r + 3, bx - r + 8, by - r + 8], fill=(255, 255, 255, 170))
    for _ in range(14):
        bx = random.randint(int(W * 0.66), W - 30)
        by = random.randint(int(H * 0.06), int(H * 0.62))
        r = random.randint(3, 11)
        d.ellipse([bx - r, by - r, bx + r, by + r], outline=(255, 255, 255, 120), width=2)

    # Small fish schools in the upper-right.
    for cx, cy, scale in [
        (0.80, 0.16, 1.0), (0.86, 0.19, 0.8), (0.74, 0.20, 0.7),
        (0.83, 0.23, 0.6), (0.70, 0.17, 0.55),
    ]:
        x, y = int(W * cx), int(H * cy)
        s = int(18 * scale)
        d.polygon([(x - s, y), (x + s, y - s // 2), (x + s, y + s // 2)], fill=(28, 86, 96, 180))
        d.polygon([(x + s, y), (x + s + s // 2, y - s // 2), (x + s + s // 2, y + s // 2)], fill=(28, 86, 96, 150))

    # Sandy rippled floor.
    floor_top = int(H * 0.86)
    for y in range(floor_top, H):
        t = (y - floor_top) / max(1, H - floor_top)
        base = mix((214, 244, 240), (176, 224, 221), t)
        for x in range(W):
            wave = int(6 * math.sin(x / 38 + t * 6) + 3 * math.sin(x / 13))
            yy = y + wave
            c = base if 0 <= yy < H else base
            img.putpixel((x, y), c)

    d = ImageDraw.Draw(img, "RGBA")
    # Seaweed fronds from both bottom corners.
    for side in (0, 1):
        base_x = 40 if side == 0 else W - 40
        for k in range(6):
            length = random.randint(180, 420)
            lean = random.randint(-120, 120)
            pts = []
            for j in range(10):
                t = j / 9
                px = base_x + lean * t + 26 * math.sin(t * 7 + k)
                py = H - 20 - length * t
                pts.append((px, py))
            d.line(pts, fill=(26, 132, 108, 170), width=10, joint="curve")
            for px, py in pts[2::2]:
                d.ellipse([px - 14, py - 8, px + 14, py + 8], fill=(36, 158, 126, 130))

    # Coral clusters bottom-left and bottom-right.
    for cx, cy in [(int(W * 0.12), int(H * 0.93)), (int(W * 0.88), int(H * 0.94))]:
        for _ in range(16):
            ang = random.uniform(0, math.tau)
            rad = random.randint(10, 92)
            x = cx + int(rad * math.cos(ang))
            y = cy - abs(int(rad * math.sin(ang)))
            d.ellipse([x - 14, y - 30, x + 14, y + 12], fill=(255, 176, 150, 190))
            d.ellipse([x - 8, y - 14, x + 8, y + 4], fill=(255, 205, 178, 200))

    img.save(OUT / "first_session_ocean.png")


# --------------------------------------------------------------- forest ----
def forest_art():
    img = vertical_gradient(
        (W, H),
        [
            (0.0, (250, 253, 244)),
            (0.3, (238, 250, 226)),
            (0.62, (221, 244, 211)),
            (1.0, (196, 232, 196)),
        ],
    )
    glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse([int(W * 0.45), -200, int(W * 1.1), int(H * 0.4)], fill=(255, 255, 235, 90))
    glow = glow.filter(ImageFilter.GaussianBlur(120))
    paste_layer(img, glow)

    d = ImageDraw.Draw(img, "RGBA")

    def leaf(cx, cy, length, width, angle, color):
        pts = []
        for i in range(13):
            t = i / 12
            along = length * t
            half = width * math.sin(math.pi * t)
            nx = cx + along * math.cos(angle)
            ny = cy + along * math.sin(angle)
            px = nx - half * math.sin(angle)
            py = ny + half * math.cos(angle)
            pts.append((px, py))
        for i in range(12, -1, -1):
            t = i / 12
            along = length * t
            half = width * math.sin(math.pi * t)
            nx = cx + along * math.cos(angle)
            ny = cy + along * math.sin(angle)
            px = nx + half * math.sin(angle)
            py = ny - half * math.cos(angle)
            pts.append((px, py))
        d.polygon(pts, fill=color)

    # Leafy branch in the top-left.
    for i in range(9):
        angle = math.radians(20 + i * 22)
        leaf(-20, 30 + i * 26, 220 + (i % 3) * 60, 44, angle, (92, 156, 70, 210))
    # Drifting leaves.
    for _ in range(16):
        x = random.randint(0, W)
        y = random.randint(int(H * 0.05), int(H * 0.72))
        leaf(x, y, random.randint(26, 58), 12, math.radians(random.randint(0, 360)), (110, 168, 84, 150))

    # Grasses and mossy stones along the bottom.
    for cx, cy, rw in [
        (int(W * 0.12), int(H * 0.96), 160),
        (int(W * 0.86), int(H * 0.97), 190),
    ]:
        d.ellipse([cx - rw, cy - 90, cx + rw, cy + 120], fill=(150, 190, 138, 220))
        d.ellipse([cx - rw // 2, cy - 120, cx + rw // 2, cy + 40], fill=(178, 208, 160, 200))
        for i in range(7):
            angle = math.radians(-20 + i * 26)
            leaf(cx, cy - 40, 150 + (i % 3) * 50, 30, angle, (70, 140, 64, 190))

    img.save(OUT / "first_session_forest.png")


if __name__ == "__main__":
    ocean_art()
    forest_art()
    for name in ("first_session_ocean.png", "first_session_forest.png"):
        p = OUT / name
        print(f"wrote {p} ({p.stat().st_size:,} bytes, {W}x{H})")
