#!/usr/bin/env python3
"""Generate first-pass Ocean theme artwork.

The output is intentionally deterministic and replaceable: swap any generated
PNG for a designed asset with the same name. Run from the repository root:

    python3 scripts/generate_ocean_art.py
"""
from __future__ import annotations

import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

OUT = Path("core/designsystem/src/commonMain/composeResources/drawable")
OUT.mkdir(parents=True, exist_ok=True)

DEEP = (2, 18, 31)
ABYSS = (1, 12, 20)
MID = (6, 40, 58)
TEAL = (28, 115, 122)
AQUA = (79, 227, 208)
SEAFOAM = (168, 255, 241)
CORAL = (255, 122, 107)
CORAL_DARK = (190, 74, 74)
SAND = (244, 213, 141)
SAND_DARK = (196, 160, 98)
SUN = (255, 188, 120)
WHITE = (234, 253, 249)


def lerp(a: int, b: int, t: float) -> int:
    return round(a + (b - a) * t)


def mix(a: tuple[int, int, int], b: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    return tuple(lerp(a[i], b[i], t) for i in range(3))


def gradient(size: tuple[int, int], stops: list[tuple[float, tuple[int, int, int]]]) -> Image.Image:
    w, h = size
    img = Image.new("RGB", size)
    px = img.load()
    for y in range(h):
        t = y / max(1, h - 1)
        lo = stops[0]
        hi = stops[-1]
        for i in range(len(stops) - 1):
            if stops[i][0] <= t <= stops[i + 1][0]:
                lo, hi = stops[i], stops[i + 1]
                break
        span = max(0.0001, hi[0] - lo[0])
        local = (t - lo[0]) / span
        color = mix(lo[1], hi[1], local)
        for x in range(w):
            px[x, y] = color
    return img


def add_noise(img: Image.Image, amount: int = 7, seed: int = 1) -> None:
    rng = random.Random(seed)
    px = img.load()
    w, h = img.size
    for y in range(0, h, 2):
        for x in range(0, w, 2):
            r = px[x, y]
            n = rng.randint(-amount, amount)
            px[x, y] = tuple(max(0, min(255, r[i] + n)) for i in range(3))


def glow(img: Image.Image, center: tuple[int, int], radius: int, color: tuple[int, int, int], alpha: int) -> None:
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    x, y = center
    for i in range(radius, 0, -2):
        a = round(alpha * (1 - i / radius) ** 2)
        d.ellipse((x - i, y - i, x + i, y + i), fill=(*color, a))
    layer = layer.filter(ImageFilter.GaussianBlur(radius // 5))
    img.alpha_composite(layer) if img.mode == "RGBA" else img.paste(
        Image.alpha_composite(img.convert("RGBA"), layer).convert("RGB")
    )


def rays(img: Image.Image, origin: tuple[int, int], count: int = 6, length: int = 1400, width: int = 90, alpha: int = 18) -> None:
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    x, y = origin
    for i in range(count):
        angle = math.radians(-70 + i * (140 / max(1, count - 1)))
        end = (x + math.sin(angle) * length, y + math.cos(angle) * length)
        d.polygon(
            [
                (x - width * 0.15, y),
                (x + width * 0.15, y),
                (end[0] + width * 0.55, end[1]),
                (end[0] - width * 0.55, end[1]),
            ],
            fill=(*SEAFOAM, alpha),
        )
    layer = layer.filter(ImageFilter.GaussianBlur(24))
    if img.mode == "RGBA":
        img.alpha_composite(layer)
    else:
        img.paste(Image.alpha_composite(img.convert("RGBA"), layer).convert("RGB"))


def waves(img: Image.Image, horizon: float, rows: int = 4, alpha: int = 70) -> None:
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    w, h = img.size
    for row in range(rows):
        base = h * (horizon + row * 0.055)
        points = []
        for x in range(-20, w + 21, 20):
            y = base + math.sin(x / 110 + row * 1.7) * h * 0.018 + math.sin(x / 41 + row) * h * 0.006
            points.append((x, y))
        points += [(w + 20, h), (-20, h)]
        d.polygon(points, fill=(*TEAL, alpha + row * 18))
    layer = layer.filter(ImageFilter.GaussianBlur(5))
    if img.mode == "RGBA":
        img.alpha_composite(layer)
    else:
        img.paste(Image.alpha_composite(img.convert("RGBA"), layer).convert("RGB"))


def bubbles(d: ImageDraw.ImageDraw, size: tuple[int, int], count: int, seed: int, color=AQUA) -> None:
    rng = random.Random(seed)
    w, h = size
    for _ in range(count):
        x = rng.randint(0, w)
        y = rng.randint(0, h)
        r = rng.randint(2, 11)
        d.ellipse((x - r, y - r, x + r, y + r), outline=(*color, rng.randint(40, 110)), width=1)


def kelp(d: ImageDraw.ImageDraw, size: tuple[int, int], seed: int, color=(*TEAL, 150), count: int = 8) -> None:
    rng = random.Random(seed)
    w, h = size
    for _ in range(count):
        x = rng.randint(0, w)
        height = rng.randint(h // 5, h // 2)
        sway = rng.randint(-30, 30)
        points = []
        for i in range(0, 17):
            t = i / 16
            points.append(
                (
                    x + math.sin(t * 3.2 + seed) * 18 + sway * t,
                    h - t * height,
                )
            )
        d.line(points, fill=color, width=rng.randint(5, 14), joint="curve")


def coral(d: ImageDraw.ImageDraw, origin: tuple[int, int], scale: float, color=CORAL, seed: int = 1) -> None:
    rng = random.Random(seed)
    x, y = origin
    for branch in range(6):
        angle = math.radians(-90 + rng.randint(-55, 55))
        length = scale * rng.uniform(0.55, 1.2)
        ex = x + math.cos(angle) * length
        ey = y + math.sin(angle) * length
        d.line([(x, y), (ex, ey)], fill=color, width=max(3, int(scale * 0.08)), joint="curve")
        for twig in range(2):
            ta = angle + rng.uniform(-0.6, 0.6)
            d.line(
                [(ex, ey), (ex + math.cos(ta) * length * 0.45, ey + math.sin(ta) * length * 0.45)],
                fill=color,
                width=max(2, int(scale * 0.045)),
                joint="curve",
            )
    d.ellipse((x - scale * 0.12, y - scale * 0.12, x + scale * 0.12, y + scale * 0.12), fill=CORAL_DARK)


def person(d: ImageDraw.ImageDraw, x: int, y: int, scale: int, color=(15, 35, 43, 210), pose: str = "walk") -> None:
    head_r = max(4, scale // 9)
    d.ellipse((x - head_r, y - scale, x + head_r, y - scale + head_r * 2), fill=color)
    neck_y = y - scale + head_r * 2
    hip_y = y - scale * 0.38
    d.line([(x, neck_y), (x, hip_y)], fill=color, width=max(4, scale // 7), joint="curve")
    if pose == "walk":
        d.line([(x, hip_y), (x - scale * 0.22, y)], fill=color, width=max(4, scale // 8))
        d.line([(x, hip_y), (x + scale * 0.25, y - scale * 0.06)], fill=color, width=max(4, scale // 8))
        d.line([(x, neck_y + scale * 0.08), (x - scale * 0.28, neck_y + scale * 0.32)], fill=color, width=max(3, scale // 10))
        d.line([(x, neck_y + scale * 0.08), (x + scale * 0.3, neck_y + scale * 0.24)], fill=color, width=max(3, scale // 10))
    elif pose == "stretch":
        d.line([(x, hip_y), (x - scale * 0.18, y)], fill=color, width=max(4, scale // 8))
        d.line([(x, hip_y), (x + scale * 0.18, y)], fill=color, width=max(4, scale // 8))
        d.line([(x, neck_y + scale * 0.05), (x - scale * 0.28, neck_y - scale * 0.3)], fill=color, width=max(3, scale // 10))
        d.line([(x, neck_y + scale * 0.05), (x + scale * 0.28, neck_y - scale * 0.3)], fill=color, width=max(3, scale // 10))
    else:
        d.line([(x, hip_y), (x - scale * 0.16, y)], fill=color, width=max(4, scale // 8))
        d.line([(x, hip_y), (x + scale * 0.16, y)], fill=color, width=max(4, scale // 8))


def shell(d: ImageDraw.ImageDraw, center: tuple[int, int], size: int, color=SAND, outline=CORAL) -> None:
    x, y = center
    d.ellipse((x - size, y - size * 0.8, x + size, y + size * 0.8), fill=color)
    for i in range(7):
        a = math.radians(200 + i * 24)
        d.line([(x, y + size * 0.35), (x + math.cos(a) * size, y + math.sin(a) * size)], fill=outline, width=max(2, size // 18))
    d.arc((x - size * 0.7, y - size * 0.7, x + size * 0.7, y + size * 0.7), 200, 340, fill=outline, width=max(2, size // 20))


def finish(img: Image.Image, seed: int = 1) -> Image.Image:
    add_noise(img, amount=5, seed=seed)
    return img


def ocean_scene(
    name: str,
    size: tuple[int, int],
    *,
    seed: int,
    sun: tuple[float, float] | None,
    horizon: float,
    motif: str,
    sand: bool = False,
) -> None:
    img = gradient(size, [(0.0, DEEP), (0.55, MID), (1.0, ABYSS)]).convert("RGBA")
    w, h = size
    if sun:
        glow(img, (int(w * sun[0]), int(h * sun[1])), int(min(w, h) * 0.42), SUN, 70)
        rays(img, (int(w * sun[0]), int(h * sun[1])), count=6, length=max(w, h), width=int(w * 0.1), alpha=16)
    d = ImageDraw.Draw(img)
    kelp(d, size, seed, (*TEAL, 110), count=7)
    waves(img, horizon)
    if sand:
        d = ImageDraw.Draw(img)
        d.polygon([(0, h), (0, h * 0.82), (w * 0.2, h * 0.86), (w * 0.5, h * 0.8), (w, h * 0.86), (w, h)], fill=(*SAND, 235))
    d = ImageDraw.Draw(img)
    if motif == "walk":
        person(d, int(w * 0.58), int(h * 0.9), int(h * 0.22), pose="walk")
        for i in range(6):
            d.ellipse((w * 0.18 + i * 24, h * 0.9 + i * 6, w * 0.18 + i * 24 + 10, h * 0.9 + i * 6 + 4), fill=(*SAND_DARK, 150))
    elif motif == "stretch":
        person(d, int(w * 0.5), int(h * 0.9), int(h * 0.24), pose="stretch")
    elif motif == "read":
        cx, cy = int(w * 0.5), int(h * 0.68)
        d.polygon([(cx - 150, cy - 20), (cx - 10, cy + 20), (cx - 10, cy + 115), (cx - 150, cy + 65)], fill=(*WHITE, 235))
        d.polygon([(cx + 150, cy - 20), (cx + 10, cy + 20), (cx + 10, cy + 115), (cx + 150, cy + 65)], fill=(*WHITE, 225))
        d.line([(cx, cy + 20), (cx, cy + 115)], fill=(*TEAL, 220), width=4)
        for i in range(4):
            d.line([(cx - 130, cy + 10 + i * 18), (cx - 35, cy + 35 + i * 18)], fill=(*TEAL, 110), width=2)
            d.line([(cx + 35, cy + 35 + i * 18), (cx + 130, cy + 10 + i * 18)], fill=(*TEAL, 110), width=2)
        shell(d, (cx + 180, cy + 150), 42)
    elif motif == "music":
        for i, (nx, ny, scale) in enumerate([(0.28, 0.42, 1.0), (0.72, 0.35, 0.8), (0.82, 0.62, 0.55)]):
            nx, ny = int(w * nx), int(h * ny)
            r = int(26 * scale)
            d.ellipse((nx - r, ny - r, nx + r, ny + r), fill=(*AQUA, 190))
            d.line([(nx + r, ny), (nx + r, ny - int(90 * scale))], fill=(*AQUA, 190), width=max(3, int(7 * scale)))
            d.line([(nx + r, ny - int(90 * scale)), (nx + r + int(34 * scale), ny - int(76 * scale))], fill=(*AQUA, 190), width=max(3, int(7 * scale)))
        shell(d, (int(w * 0.5), int(h * 0.8)), 70, color=(*SAND, 240), outline=CORAL)
    elif motif == "reef":
        for i in range(5):
            coral(d, (int(w * (0.12 + i * 0.19)), int(h * 0.9)), h * 0.22, color=(CORAL if i % 2 == 0 else SAND), seed=seed + i)
        for i in range(4):
            fx = int(w * (0.2 + i * 0.2))
            fy = int(h * (0.3 + (i % 2) * 0.12))
            d.ellipse((fx - 18, fy - 8, fx + 18, fy + 8), fill=(*SEAFOAM, 130))
            d.polygon([(fx - 18, fy), (fx - 32, fy - 12), (fx - 30, fy + 8)], fill=(*SEAFOAM, 110))
    elif motif == "kelp":
        kelp(d, size, seed + 3, (*AQUA, 140), count=14)
        for i in range(5):
            d.ellipse((w * 0.15 + i * w * 0.17, h * 0.15, w * 0.15 + i * w * 0.17 + 10, h * 0.15 + 10), fill=(*SEAFOAM, 150))
    elif motif == "pebbles":
        rng = random.Random(seed)
        for i in range(18):
            cx, cy = rng.randint(0, w), rng.randint(int(h * 0.68), h)
            rx, ry = rng.randint(18, 55), rng.randint(11, 30)
            tone = mix(SAND, TEAL, rng.uniform(0.0, 0.5))
            d.ellipse((cx - rx, cy - ry, cx + rx, cy + ry), fill=(*tone, 230), outline=(*SAND_DARK, 90), width=2)
    elif motif == "calm":
        glow(img, (int(w * 0.7), int(h * 0.28)), int(min(w, h) * 0.45), SUN, 85)
        d = ImageDraw.Draw(img)
        for i in range(5):
            y = h * (0.52 + i * 0.07)
            d.arc((w * 0.1, y - 20, w * 0.9, y + 20), 200, 340, fill=(*SEAFOAM, 90 - i * 10), width=3)
    d = ImageDraw.Draw(img)
    bubbles(d, size, 28, seed, TEAL)
    bubbles(d, size, 12, seed + 8, SEAFOAM)
    finish(img, seed).convert("RGB").save(OUT / f"ocean_{name}.png", optimize=True)


def coral_art(name: str, size: tuple[int, int], seed: int, accent=CORAL, glow_alpha: int = 120) -> None:
    img = Image.new("RGBA", size, (0, 0, 0, 0))
    w, h = size
    glow(img, (w // 2, int(h * 0.62)), int(min(w, h) * 0.38), accent, glow_alpha)
    d = ImageDraw.Draw(img)
    coral(d, (w // 2, int(h * 0.9)), h * 0.54, color=accent, seed=seed)
    for i in range(5):
        x, y = w // 2 + (i - 2) * int(w * 0.09), int(h * 0.28 + (i % 2) * h * 0.05)
        d.ellipse((x - 8, y - 8, x + 8, y + 8), fill=(*SEAFOAM, 160))
    d.ellipse((w * 0.5 - 12, h * 0.83 - 12, w * 0.5 + 12, h * 0.83 + 12), fill=(*SAND, 230))
    finish(img, seed).save(OUT / f"ocean_{name}.png", optimize=True)


def hero_leaves(name: str, size: tuple[int, int], seed: int) -> None:
    img = Image.new("RGBA", size, (0, 0, 0, 0))
    w, h = size
    d = ImageDraw.Draw(img)
    for i in range(8):
        x = int(w * (0.08 + i * 0.12))
        points = [(x + math.sin(t * 2.5 + seed) * 22, h * 0.92 - t * h * 0.62) for t in [j / 20 for j in range(21)]]
        d.line(points, fill=(*TEAL, 150), width=12, joint="curve")
        for leaf in range(3):
            lx, ly = points[6 + leaf * 5]
            d.ellipse((lx - 22, ly - 9, lx + 22, ly + 9), fill=(*AQUA, 120))
    for i in range(10):
        d.ellipse((w * 0.1 + i * w * 0.08, h * 0.2 + (i % 3) * 20, w * 0.1 + i * w * 0.08 + 8, h * 0.2 + (i % 3) * 20 + 8), fill=(*SEAFOAM, 120))
    finish(img, seed).save(OUT / f"ocean_{name}.png", optimize=True)


def shell_hero(name: str, size: tuple[int, int], seed: int, bell: bool = False) -> None:
    img = Image.new("RGBA", size, (0, 0, 0, 0))
    w, h = size
    glow(img, (w // 2, int(h * 0.5)), int(min(w, h) * 0.38), AQUA, 100)
    d = ImageDraw.Draw(img)
    shell(d, (w // 2, int(h * 0.54)), int(min(w, h) * 0.28), color=(*SAND, 245), outline=CORAL)
    if bell:
        d.ellipse((w * 0.5 - 18, h * 0.38 - 18, w * 0.5 + 18, h * 0.38 + 18), fill=(*AQUA, 220))
        d.line([(w * 0.5, h * 0.38 + 18), (w * 0.5, h * 0.53)], fill=(*WHITE, 200), width=5)
        d.arc((w * 0.5 - 30, h * 0.55, w * 0.5 + 30, h * 0.62), 0, 180, fill=(*WHITE, 180), width=4)
    for i in range(6):
        x, y = w * (0.2 + i * 0.12), h * (0.18 + (i % 3) * 0.06)
        d.ellipse((x - 7, y - 7, x + 7, y + 7), fill=(*SEAFOAM, 150))
    finish(img, seed).save(OUT / f"ocean_{name}.png", optimize=True)


def recommendation(name: str, seed: int, motif: str) -> None:
    size = (480, 480)
    ocean_scene(
        name,
        size,
        seed=seed,
        sun=(0.7, 0.25),
        horizon=0.58,
        motif=motif,
        sand=True,
    )


def main() -> None:
    # Hero card behind the Home focus CTA.
    ocean_scene("home_card_bg", (1200, 560), seed=11, sun=(0.78, 0.18), horizon=0.46, motif="reef")
    # Home activity tiles.
    ocean_scene("home_activity_walk", (720, 680), seed=21, sun=(0.76, 0.2), horizon=0.58, motif="walk", sand=True)
    ocean_scene("home_activity_read", (720, 680), seed=22, sun=(0.3, 0.22), horizon=0.62, motif="read", sand=True)
    ocean_scene("home_activity_music", (720, 680), seed=23, sun=(0.78, 0.24), horizon=0.6, motif="music")
    ocean_scene("home_activity_stretch", (720, 680), seed=24, sun=(0.24, 0.2), horizon=0.6, motif="stretch", sand=True)
    # Activity library art.
    ocean_scene("activity_forest", (720, 680), seed=31, sun=(0.78, 0.2), horizon=0.6, motif="reef")
    ocean_scene("activity_leaves", (720, 680), seed=32, sun=(0.28, 0.22), horizon=0.64, motif="kelp")
    ocean_scene("activity_stones", (720, 680), seed=33, sun=(0.7, 0.24), horizon=0.7, motif="pebbles", sand=True)
    ocean_scene("activity_walk", (720, 680), seed=34, sun=(0.76, 0.18), horizon=0.6, motif="walk", sand=True)
    # Growth art.
    coral_art("activity_sapling", (512, 512), seed=41, accent=CORAL)
    coral_art("activity_sapling_bright", (512, 512), seed=42, accent=AQUA, glow_alpha=160)
    coral_art("activity_sapling_dim", (512, 512), seed=43, accent=(94, 150, 156), glow_alpha=50)
    coral_art("activity_sapling_glow", (512, 512), seed=44, accent=SEAFOAM, glow_alpha=180)
    coral_art("focus_sapling", (512, 512), seed=51, accent=AQUA)
    coral_art("missions_sapling", (512, 512), seed=52, accent=CORAL)
    coral_art("progress_sapling", (512, 512), seed=53, accent=SEAFOAM)
    coral_art("profile_sapling", (512, 512), seed=54, accent=SAND)
    # Settings/notification illustrations.
    hero_leaves("focus_settings_hero_leaves", (800, 600), seed=61)
    shell_hero("settings_hero_bell", (512, 512), seed=62, bell=True)
    shell_hero("notifications_bell", (512, 512), seed=63, bell=True)
    ocean_scene("notifications_all_caught_up", (512, 512), seed=64, sun=(0.7, 0.28), horizon=0.56, motif="calm", sand=True)
    # Recommendations.
    recommendation("recommendation_walk", 71, "walk")
    recommendation("recommendation_music", 72, "music")
    recommendation("recommendation_journal", 73, "read")


if __name__ == "__main__":
    main()
    print(f"Generated Ocean art in {OUT}")
