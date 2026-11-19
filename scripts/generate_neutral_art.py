#!/usr/bin/env python3
"""Generate the neutral Simple Light and Plain Dark theme artwork.

Everything is drawn from grayscale geometry: rings, line glyphs, and soft
paper-like gradients. No forest or ocean motifs. Run from the repository root:

    python3 scripts/generate_neutral_art.py light
    python3 scripts/generate_neutral_art.py plain
"""
from __future__ import annotations

import math
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

OUT = Path("core/designsystem/src/commonMain/composeResources/drawable")
OUT.mkdir(parents=True, exist_ok=True)

S = 3

INK = (24, 24, 27, 255)
ZINC_800 = (39, 39, 42, 255)
ZINC_700 = (63, 63, 70, 255)
ZINC_500 = (113, 113, 122, 255)
ZINC_400 = (161, 161, 170, 255)
ZINC_300 = (212, 212, 216, 255)
ZINC_200 = (228, 228, 231, 255)
ZINC_100 = (244, 244, 245, 255)
ZINC_50 = (250, 250, 250, 255)
WHITE = (255, 255, 255, 255)
TRANSPARENT = (0, 0, 0, 0)

PREFIX = "light_"
HOME_GRADIENT = [(0.0, (247, 247, 248)), (0.55, (252, 252, 253)), (1.0, (255, 255, 255))]
BACKDROP_GRADIENT = [(0.0, (250, 250, 250)), (0.55, (247, 247, 248)), (1.0, (239, 239, 241))]


def configure(mode: str) -> None:
    """Swap the grayscale ramp and output prefix for the selected polarity."""
    global PREFIX, INK, ZINC_800, ZINC_700, ZINC_500, ZINC_400
    global ZINC_300, ZINC_200, ZINC_100, ZINC_50, WHITE, HOME_GRADIENT, BACKDROP_GRADIENT
    if mode == "plain":
        PREFIX = "plain_"
        INK = (250, 250, 250, 255)
        ZINC_800 = (244, 244, 245, 255)
        ZINC_700 = (228, 228, 231, 255)
        ZINC_500 = (161, 161, 170, 255)
        ZINC_400 = (113, 113, 122, 255)
        ZINC_300 = (63, 63, 70, 255)
        ZINC_200 = (39, 39, 42, 255)
        ZINC_100 = (24, 24, 27, 255)
        ZINC_50 = (18, 18, 20, 255)
        WHITE = (9, 9, 11, 255)
        HOME_GRADIENT = [(0.0, (24, 24, 27)), (0.55, (18, 18, 20)), (1.0, (11, 11, 13))]
        BACKDROP_GRADIENT = [(0.0, (11, 11, 13)), (0.55, (17, 17, 19)), (1.0, (9, 9, 11))]
    else:
        PREFIX = "light_"
        INK = (24, 24, 27, 255)
        ZINC_800 = (39, 39, 42, 255)
        ZINC_700 = (63, 63, 70, 255)
        ZINC_500 = (113, 113, 122, 255)
        ZINC_400 = (161, 161, 170, 255)
        ZINC_300 = (212, 212, 216, 255)
        ZINC_200 = (228, 228, 231, 255)
        ZINC_100 = (244, 244, 245, 255)
        ZINC_50 = (250, 250, 250, 255)
        WHITE = (255, 255, 255, 255)
        HOME_GRADIENT = [(0.0, (247, 247, 248)), (0.55, (252, 252, 253)), (1.0, (255, 255, 255))]
        BACKDROP_GRADIENT = [(0.0, (250, 250, 250)), (0.55, (247, 247, 248)), (1.0, (239, 239, 241))]


def lerp(a: int, b: int, t: float) -> int:
    return round(a + (b - a) * t)


def mix(a: tuple[int, int, int], b: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    return tuple(lerp(a[i], b[i], t) for i in range(3))


def gradient(size: tuple[int, int], stops: list[tuple[float, tuple[int, int, int]]]) -> Image.Image:
    w, h = size
    strip = Image.new("RGB", (1, h))
    px = strip.load()
    for y in range(h):
        t = y / max(1, h - 1)
        lo, hi = stops[0], stops[-1]
        for i in range(len(stops) - 1):
            if stops[i][0] <= t <= stops[i + 1][0]:
                lo, hi = stops[i], stops[i + 1]
                break
        span = max(0.0001, hi[0] - lo[0])
        px[0, y] = mix(lo[1], hi[1], (t - lo[0]) / span)
    return strip.resize((w, h), Image.BILINEAR)


def new_rgba(w: int, h: int) -> tuple[Image.Image, ImageDraw.ImageDraw]:
    img = Image.new("RGBA", (w * S, h * S), TRANSPARENT)
    return img, ImageDraw.Draw(img)


def finish(img: Image.Image, size: tuple[int, int]) -> Image.Image:
    return img.resize(size, Image.LANCZOS)


def soft_disc(img: Image.Image, center: tuple[float, float], radius: float, color: tuple[int, int, int], alpha: int) -> None:
    layer = Image.new("RGBA", img.size, TRANSPARENT)
    d = ImageDraw.Draw(layer)
    x, y = center
    d.ellipse((x - radius, y - radius, x + radius, y + radius), fill=(*color, alpha))
    layer = layer.filter(ImageFilter.GaussianBlur(max(1, int(radius / 5))))
    img.alpha_composite(layer)


def ring(d: ImageDraw.ImageDraw, center: tuple[float, float], radius: float, color=None, width: int = 3) -> None:
    color = ZINC_300 if color is None else color
    x, y = center
    d.ellipse((x - radius, y - radius, x + radius, y + radius), outline=color, width=width)


def rings(img: Image.Image, center: tuple[float, float], radii: list[float], color=ZINC_200, width: int = 3) -> None:
    d = ImageDraw.Draw(img)
    for i, r in enumerate(radii):
        ring(d, center, r, color, width if i == 0 else max(1, width - 1))


def dots(img: Image.Image, center: tuple[float, float], points: list[tuple[float, float]], color=None, radius: float = 4) -> None:
    color = ZINC_400 if color is None else color
    d = ImageDraw.Draw(img)
    x, y = center
    for dx, dy in points:
        d.ellipse((x + dx - radius, y + dy - radius, x + dx + radius, y + dy + radius), fill=color)


def line(d: ImageDraw.ImageDraw, points: list[tuple[float, float]], color=None, width: int = 10) -> None:
    color = INK if color is None else color
    d.line(points, fill=color, width=width, joint="curve")


def cap_line(d: ImageDraw.ImageDraw, points: list[tuple[float, float]], color=None, width: int = 10) -> None:
    color = INK if color is None else color
    line(d, points, color, width)
    r = width / 2
    for x, y in (points[0], points[-1]):
        d.ellipse((x - r, y - r, x + r, y + r), fill=color)


def glyph(name: str, d: ImageDraw.ImageDraw, cx: float, cy: float, r: float, color=None) -> None:
    """Draw one simple line glyph inside radius r."""
    color = ZINC_700 if color is None else color
    lw = max(4, int(r * 0.12))
    if name == "target":
        ring(d, (cx, cy), r * 0.72, color, lw)
        ring(d, (cx, cy), r * 0.40, color, max(3, lw - 2))
        d.ellipse((cx - r * 0.10, cy - r * 0.10, cx + r * 0.10, cy + r * 0.10), fill=color)
    elif name == "walk":
        head = r * 0.20
        d.ellipse((cx - head, cy - r * 0.72, cx + head, cy - r * 0.32), fill=color)
        cap_line(d, [(cx, cy - r * 0.24), (cx, cy + r * 0.18)], color, lw)
        cap_line(d, [(cx, cy - r * 0.05), (cx - r * 0.38, cy + r * 0.30)], color, lw)
        cap_line(d, [(cx, cy - r * 0.05), (cx + r * 0.36, cy + r * 0.24)], color, lw)
        cap_line(d, [(cx, cy + r * 0.16), (cx - r * 0.30, cy + r * 0.68)], color, lw)
        cap_line(d, [(cx, cy + r * 0.16), (cx + r * 0.30, cy + r * 0.64)], color, lw)
    elif name == "stretch":
        head = r * 0.20
        d.ellipse((cx - head, cy - r * 0.72, cx + head, cy - r * 0.32), fill=color)
        cap_line(d, [(cx, cy - r * 0.22), (cx, cy + r * 0.24)], color, lw)
        cap_line(d, [(cx, cy - r * 0.10), (cx - r * 0.52, cy - r * 0.58)], color, lw)
        cap_line(d, [(cx, cy - r * 0.10), (cx + r * 0.52, cy - r * 0.58)], color, lw)
        cap_line(d, [(cx, cy + r * 0.22), (cx - r * 0.28, cy + r * 0.68)], color, lw)
        cap_line(d, [(cx, cy + r * 0.22), (cx + r * 0.28, cy + r * 0.68)], color, lw)
    elif name == "read":
        cap_line(d, [(cx - r * 0.62, cy - r * 0.42), (cx, cy - r * 0.56)], color, lw)
        cap_line(d, [(cx, cy - r * 0.56), (cx + r * 0.62, cy - r * 0.42)], color, lw)
        cap_line(d, [(cx - r * 0.62, cy - r * 0.42), (cx - r * 0.62, cy + r * 0.42)], color, lw)
        cap_line(d, [(cx + r * 0.62, cy - r * 0.42), (cx + r * 0.62, cy + r * 0.42)], color, lw)
        cap_line(d, [(cx - r * 0.62, cy + r * 0.42), (cx, cy + r * 0.28)], color, lw)
        cap_line(d, [(cx, cy + r * 0.28), (cx + r * 0.62, cy + r * 0.42)], color, lw)
        cap_line(d, [(cx, cy - r * 0.56), (cx, cy + r * 0.28)], color, lw)
    elif name == "music":
        d.ellipse((cx - r * 0.46, cy + r * 0.20, cx - r * 0.10, cy + r * 0.56), fill=color)
        cap_line(d, [(cx - r * 0.10, cy + r * 0.38), (cx - r * 0.10, cy - r * 0.56)], color, lw)
        cap_line(d, [(cx - r * 0.10, cy - r * 0.56), (cx + r * 0.40, cy - r * 0.42)], color, lw)
        cap_line(d, [(cx + r * 0.40, cy - r * 0.42), (cx + r * 0.40, cy + r * 0.10)], color, lw)
        d.ellipse((cx + r * 0.20, cy + r * 0.02, cx + r * 0.56, cy + r * 0.38), fill=color)
    elif name == "journal":
        d.rounded_rectangle(
            (cx - r * 0.50, cy - r * 0.62, cx + r * 0.50, cy + r * 0.62),
            radius=r * 0.10,
            outline=color,
            width=lw,
        )
        for i, yy in enumerate((-0.30, 0.0, 0.30)):
            cap_line(d, [(cx - r * 0.26, cy + r * yy), (cx + r * 0.26, cy + r * yy)], color, max(3, lw - 2))
    elif name == "timer":
        ring(d, (cx, cy + r * 0.06), r * 0.62, color, lw)
        cap_line(d, [(cx, cy + r * 0.06), (cx, cy - r * 0.34)], color, lw)
        cap_line(d, [(cx, cy + r * 0.06), (cx + r * 0.26, cy + r * 0.22)], color, lw)
        cap_line(d, [(cx - r * 0.24, cy - r * 0.70), (cx + r * 0.24, cy - r * 0.70)], color, lw)
    elif name == "flag":
        cap_line(d, [(cx - r * 0.46, cy - r * 0.66), (cx - r * 0.46, cy + r * 0.66)], color, lw)
        d.polygon(
            [
                (cx - r * 0.42, cy - r * 0.62),
                (cx + r * 0.52, cy - r * 0.42),
                (cx - r * 0.42, cy - r * 0.10),
            ],
            fill=color,
        )
        cap_line(d, [(cx - r * 0.62, cy + r * 0.66), (cx - r * 0.30, cy + r * 0.66)], color, lw)
    elif name == "chart":
        for i, (xx, hh) in enumerate(((-0.44, 0.34), (0.0, 0.64), (0.44, 0.48))):
            cap_line(
                d,
                [(cx + r * xx, cy + r * 0.58), (cx + r * xx, cy + r * (0.58 - hh * 1.4))],
                color,
                max(8, int(r * 0.20)),
            )
    elif name == "person":
        d.ellipse((cx - r * 0.26, cy - r * 0.66, cx + r * 0.26, cy - r * 0.14), outline=color, width=lw)
        d.arc((cx - r * 0.62, cy + r * 0.02, cx + r * 0.62, cy + r * 0.92), 200, 340, fill=color, width=lw)
    elif name == "bell":
        d.arc((cx - r * 0.62, cy - r * 0.62, cx + r * 0.62, cy + r * 0.48), 180, 360, fill=color, width=lw)
        cap_line(d, [(cx - r * 0.62, cy + r * 0.04), (cx - r * 0.62, cy + r * 0.36)], color, lw)
        cap_line(d, [(cx + r * 0.62, cy + r * 0.04), (cx + r * 0.62, cy + r * 0.36)], color, lw)
        cap_line(d, [(cx - r * 0.72, cy + r * 0.38), (cx + r * 0.72, cy + r * 0.38)], color, lw)
        cap_line(d, [(cx - r * 0.10, cy + r * 0.52), (cx + r * 0.10, cy + r * 0.52)], color, lw)
        d.ellipse((cx - r * 0.13, cy + r * 0.58, cx + r * 0.13, cy + r * 0.82), fill=color)
    elif name == "gear":
        ring(d, (cx, cy), r * 0.48, color, lw)
        ring(d, (cx, cy), r * 0.22, color, lw)
        for i in range(10):
            a = math.radians(i * 36)
            inner = (cx + math.cos(a) * r * 0.52, cy + math.sin(a) * r * 0.52)
            outer = (cx + math.cos(a) * r * 0.74, cy + math.sin(a) * r * 0.74)
            cap_line(d, [inner, outer], color, max(8, int(r * 0.16)))
    elif name == "check":
        ring(d, (cx, cy), r * 0.68, color, lw)
        cap_line(d, [(cx - r * 0.34, cy + r * 0.02), (cx - r * 0.06, cy + r * 0.32), (cx + r * 0.42, cy - r * 0.30)], color, lw)
    elif name == "stage_dot":
        ring(d, (cx, cy), r * 0.70, ZINC_300, 3)
        d.ellipse((cx - r * 0.26, cy - r * 0.26, cx + r * 0.26, cy + r * 0.26), fill=color)
    elif name == "stage_triangle":
        ring(d, (cx, cy), r * 0.70, ZINC_300, 3)
        d.polygon([(cx, cy - r * 0.36), (cx - r * 0.36, cy + r * 0.28), (cx + r * 0.36, cy + r * 0.28)], outline=color, width=lw)
    elif name == "stage_diamond":
        ring(d, (cx, cy), r * 0.70, ZINC_300, 3)
        d.polygon([(cx, cy - r * 0.42), (cx + r * 0.42, cy), (cx, cy + r * 0.42), (cx - r * 0.42, cy)], outline=color, width=lw)
    elif name == "stage_hex":
        ring(d, (cx, cy), r * 0.70, ZINC_300, 3)
        points = [
            (cx + math.cos(math.radians(60 * i - 90)) * r * 0.38,
             cy + math.sin(math.radians(60 * i - 90)) * r * 0.38)
            for i in range(6)
        ]
        d.polygon(points, outline=color, width=lw)


def medallion(name: str, size: int, glyph_name: str, glow: bool = False) -> None:
    img, d = new_rgba(size, size)
    c = size * S / 2
    radius = size * S * 0.43
    if glow:
        soft_disc(img, (c, c), radius * 1.18, ZINC_300[:3], 90)
    soft_disc(img, (c, c), radius * 1.04, ZINC_500[:3], 26)
    d.ellipse((c - radius, c - radius, c + radius, c + radius), fill=ZINC_50)
    ring(d, (c, c), radius, ZINC_300, max(2, int(size * S * 0.006)))
    ring(d, (c, c), radius * 0.90, ZINC_200, max(1, int(size * S * 0.003)))
    dots(img, (c, c), [(-0.62, -0.46), (0.66, -0.30), (0.44, 0.66)], ZINC_300, radius * 0.014)
    glyph(glyph_name, d, c, c, radius * 0.72)
    finish(img, (size, size)).save(OUT / f"{PREFIX}{name}.png", optimize=True)


def activity_card(name: str, glyph_name: str) -> None:
    w, h = 720, 680
    img, d = new_rgba(w, h)
    margin = 34 * S
    d.rounded_rectangle(
        (margin, margin, w * S - margin, h * S - margin),
        radius=44 * S,
        fill=ZINC_50,
        outline=ZINC_200,
        width=3 * S,
    )
    # abstract corner rings
    rings(img, (w * S * 0.80, h * S * 0.24), [70 * S, 96 * S, 122 * S], ZINC_200, 2 * S)
    glyph(glyph_name, d, w * S * 0.5, h * S * 0.54, 150 * S)
    dots(img, (w * S * 0.2, h * S * 0.2), [(0, 0), (28 * S, 20 * S), (-16 * S, 34 * S)], ZINC_300, 4 * S)
    finish(img, (w, h)).save(OUT / f"{PREFIX}{name}.png", optimize=True)


def home_card() -> None:
    w, h = 1200, 560
    img = gradient((w, h), HOME_GRADIENT).convert("RGBA")
    layer = Image.new("RGBA", img.size, TRANSPARENT)
    rings(layer, (w * 0.82, h * 0.48), [170, 230, 300, 370], ZINC_200, 2)
    dots(layer, (w * 0.82, h * 0.48), [(-260, -90), (120, -170), (220, 110), (-40, 200)], ZINC_300, 3)
    soft_disc(layer, (w * 0.84, h * 0.50), 140, ZINC_300[:3], 44)
    # subtle diagonal paper lines
    d = ImageDraw.Draw(layer)
    for i in range(5):
        x = w * 0.58 + i * 46
        d.line([(x, h), (x + 180, 0)], fill=(*ZINC_200[:3], 60), width=2)
    img.alpha_composite(layer)
    img.convert("RGB").save(OUT / f"{PREFIX}home_card_bg.png", optimize=True)


def hero_lines(name: str, size: tuple[int, int], glyph_name: str | None = None) -> None:
    w, h = size
    img, d = new_rgba(w, h)
    cx, cy = w * S * 0.76, h * S * 0.50
    rings(img, (cx, cy), [90 * S, 135 * S, 180 * S, 225 * S], ZINC_200, 2 * S)
    dots(img, (cx, cy), [(-130 * S, -70 * S), (60 * S, -110 * S), (130 * S, 60 * S), (-40 * S, 120 * S)], ZINC_300, 4 * S)
    if glyph_name:
        glyph(glyph_name, d, cx, cy, 70 * S)
    finish(img, (w, h)).save(OUT / f"{PREFIX}{name}.png", optimize=True)


def backdrop() -> None:
    w, h = 1200, 2000
    img = gradient((w, h), BACKDROP_GRADIENT).convert("RGBA")
    layer = Image.new("RGBA", img.size, TRANSPARENT)
    d = ImageDraw.Draw(layer)
    for i in range(14):
        ring(d, (w * 0.82, h * 0.18), 90 + i * 54, (*ZINC_200[:3], 90), 2)
    for y in range(0, h, 96):
        d.line([(0, y), (w, y)], fill=(*ZINC_200[:3], 28), width=1)
    for x in range(0, w, 96):
        d.line([(x, 0), (x, h)], fill=(*ZINC_200[:3], 20), width=1)
    dots(layer, (w * 0.82, h * 0.18), [(-220, 160), (170, 220), (-120, -240), (240, -80)], ZINC_300, 4)
    # soft wash behind the hero copy
    soft_disc(layer, (w * 0.42, h * 0.30), 360, WHITE[:3], 110)
    img.alpha_composite(layer)
    img.convert("RGB").save(OUT / f"{PREFIX}backdrop.png", optimize=True)


def hero_bell() -> None:
    w, h = 512, 780
    img, d = new_rgba(w, h)
    cx, cy = w * S * 0.50, h * S * 0.54
    rings(img, (cx, cy), [150 * S, 200 * S, 250 * S], ZINC_200, 2 * S)
    dots(img, (cx, cy), [(-130 * S, -120 * S), (140 * S, -40 * S), (110 * S, 150 * S)], ZINC_300, 4 * S)
    soft_disc(img, (cx, cy), 170 * S, ZINC_300[:3], 34)
    glyph("bell", d, cx, cy, 120 * S)
    finish(img, (w, h)).save(OUT / f"{PREFIX}settings_hero_bell.png", optimize=True)


def logo() -> None:
    size = 512
    img, d = new_rgba(size, size)
    c = size * S / 2
    box = (36 * S, 36 * S, 476 * S, 476 * S)
    d.rounded_rectangle(box, radius=108 * S, fill=ZINC_50, outline=ZINC_300, width=4 * S)
    # simple n mark: two posts and an arch
    lw = 36 * S
    cap_line(d, [(196 * S, 344 * S), (196 * S, 214 * S)], ZINC_800, lw)
    cap_line(d, [(196 * S, 214 * S), (196 * S, 196 * S), (316 * S, 196 * S), (316 * S, 344 * S)], ZINC_800, lw)
    d.ellipse((286 * S, 150 * S, 334 * S, 198 * S), fill=ZINC_400)
    finish(img, (size, size)).save(OUT / f"{PREFIX}logo.png", optimize=True)


def main(mode: str) -> None:
    configure(mode)
    home_card()
    backdrop()
    logo()

    activity_card("home_activity_walk", "walk")
    activity_card("home_activity_read", "read")
    activity_card("home_activity_music", "music")
    activity_card("home_activity_stretch", "stretch")
    activity_card("activity_forest", "target")
    activity_card("activity_leaves", "read")
    activity_card("activity_stones", "target")
    activity_card("activity_walk", "walk")

    medallion("activity_sapling", 512, "target")
    medallion("activity_sapling_bright", 512, "target")
    medallion("activity_sapling_dim", 512, "target")
    medallion("activity_sapling_glow", 512, "target", glow=True)
    medallion("focus_sapling", 512, "timer")
    medallion("missions_sapling", 600, "flag")
    medallion("progress_tide_garden", 600, "chart")
    medallion("profile_sapling", 600, "person")
    hero_bell()
    medallion("settings_hero_gear", 600, "gear")
    medallion("notifications_bell", 512, "bell")
    medallion("notifications_all_caught_up", 600, "check")
    medallion("recommendation_walk", 480, "walk")
    medallion("recommendation_music", 480, "music")
    medallion("recommendation_journal", 480, "journal")
    medallion("garden_jellyfish", 600, "stage_dot")
    medallion("garden_manta", 600, "stage_triangle")
    medallion("garden_turtle", 600, "stage_hex")

    hero_lines("focus_settings_hero_leaves", (800, 600), "timer")

    label = "Plain Dark" if mode == "plain" else "Simple Light"
    print(f"generated {label} artwork in", OUT)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "light")
