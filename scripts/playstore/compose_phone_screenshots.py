#!/usr/bin/env python3
"""Compose Play Store screenshots + feature graphic from real Nudgey captures."""
from __future__ import annotations

import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

from pathlib import Path

ROOT = str(Path(__file__).resolve().parents[2])
FONT_DIR = f"{ROOT}/core/designsystem/src/commonMain/composeResources/font"
RAW_DIR = f"{ROOT}/build/ui-verification/playstore-2026-12-30/raw"
OUT_DIR = f"{ROOT}/docs/playstore/2026-12-30"
PHONE_DIR = f"{OUT_DIR}/phone"
BG_FOREST = f"{ROOT}/app/src/main/res/drawable-nodpi/nudgey_splash_background.png"
BG_OCEAN = f"{ROOT}/core/designsystem/src/commonMain/composeResources/drawable/ocean_backdrop.jpg"
ICON = f"{ROOT}/docs/Nudgey_Exact_Icon_Assets/png/nudgey-mindful-pause-512.png"
FONT_MANROPE_XB = f"{FONT_DIR}/manrope_extra_bold.ttf"
FONT_MANROPE_B = f"{FONT_DIR}/manrope_bold.ttf"
FONT_MANROPE_SB = f"{FONT_DIR}/manrope_semibold.ttf"
FONT_INTER_R = f"{FONT_DIR}/inter_regular.ttf"
FONT_INTER_M = f"{FONT_DIR}/inter_medium.ttf"
FONT_INTER_SB = f"{FONT_DIR}/inter_semibold.ttf"

W, H = 1080, 2400
STATUS_BAR = 76
NAV_BAR = 126


def font(path: str, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(path, size)


def cover(img: Image.Image, w: int, h: int) -> Image.Image:
    sw, sh = img.size
    scale = max(w / sw, h / sh)
    nw, nh = round(sw * scale), round(sh * scale)
    resized = img.resize((nw, nh), Image.LANCZOS)
    left = (nw - w) // 2
    top = (nh - h) // 2
    return resized.crop((left, top, left + w, top + h))


def vertical_gradient(size, top_color, mid_color, bottom_color, mid_pos=0.52):
    w, h = size
    grad = Image.new("RGBA", (1, h))
    px = grad.load()
    for y in range(h):
        t = y / max(1, h - 1)
        if t <= mid_pos:
            k = t / mid_pos
            c = tuple(round(top_color[i] + (mid_color[i] - top_color[i]) * k) for i in range(4))
        else:
            k = (t - mid_pos) / (1 - mid_pos)
            c = tuple(round(mid_color[i] + (bottom_color[i] - mid_color[i]) * k) for i in range(4))
        px[0, y] = c
    return grad.resize((w, h))


def tracked_text(draw: ImageDraw.ImageDraw, pos, text, fnt, fill, tracking=0.0):
    x, y = pos
    for ch in text:
        draw.text((x, y), ch, font=fnt, fill=fill)
        x += draw.textlength(ch, font=fnt) + tracking


def fit_font(path: str, size: int, text: str, max_width: int) -> ImageFont.FreeTypeFont:
    while size > 20:
        f = font(path, size)
        if f.getlength(text) <= max_width:
            return f
        size -= 2
    return font(path, 20)


def compose_phone(
    raw_path: str,
    out_path: str,
    eyebrow: str,
    lines: list[str],
    *,
    accent=(200, 255, 110),
    background_path: str = BG_FOREST,
    frame_color=(10, 21, 16),
    gradient_colors=((2, 12, 8, 220), (3, 16, 10, 105), (1, 8, 5, 225)),
    screen_crop=(0, STATUS_BAR, 1080, 2460 - NAV_BAR),
):
    # Background
    bg = cover(Image.open(background_path).convert("RGB"), W, H)
    bg = bg.filter(ImageFilter.GaussianBlur(radius=1.2))
    bg = bg.convert("RGBA")
    bg.alpha_composite(vertical_gradient((W, H), *gradient_colors))

    # Text block
    text_layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(text_layer)
    eyebrow_font = font(FONT_MANROPE_B, 28)
    tracked_text(d, (82, 124), eyebrow.upper(), eyebrow_font, accent + (255,), tracking=4.2)

    head_size = 84
    max_text_w = 930
    head_font = font(FONT_MANROPE_XB, head_size)
    for line in lines:
        head_font = fit_font(FONT_MANROPE_XB, head_font.size, line, max_text_w)
    y = 176
    line_height = int(head_font.size * 1.16)
    for i, line in enumerate(lines):
        color = accent + (255,) if i == len(lines) - 1 else (245, 250, 246, 255)
        d.text((82, y), line, font=head_font, fill=color)
        y += line_height

    # soft shadow behind text for legibility
    shadow = text_layer.filter(ImageFilter.GaussianBlur(radius=12))
    shadow_alpha = shadow.split()[3].point(lambda a: int(a * 0.55))
    shadow.putalpha(shadow_alpha)
    bg.alpha_composite(Image.new("RGBA", (W, H), (0, 0, 0, 0)))
    bg.alpha_composite(shadow, (0, 4))
    bg.alpha_composite(text_layer)

    # Prepare screen
    raw = Image.open(raw_path).convert("RGB").crop(screen_crop)
    screen_h = 1842
    screen_w = round(screen_h * raw.width / raw.height)  # ~880
    raw = raw.resize((screen_w, screen_h), Image.LANCZOS)

    bezel = 17
    radius_outer = 62
    radius_inner = 46
    frame_w = screen_w + bezel * 2
    frame_h = screen_h + bezel * 2
    fx = (W - frame_w) // 2
    fy = 462

    # glow + shadow
    glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.rounded_rectangle(
        (fx - 30, fy - 20, fx + frame_w + 30, fy + frame_h + 40),
        radius=radius_outer + 40,
        fill=accent + (70,),
    )
    glow = glow.filter(ImageFilter.GaussianBlur(radius=65))
    bg.alpha_composite(glow)

    shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    sd.rounded_rectangle(
        (fx + 8, fy + 28, fx + frame_w + 8, fy + frame_h + 28),
        radius=radius_outer,
        fill=(0, 0, 0, 220),
    )
    shadow = shadow.filter(ImageFilter.GaussianBlur(radius=42))
    bg.alpha_composite(shadow)

    # frame
    frame = Image.new("RGBA", (frame_w, frame_h), (0, 0, 0, 0))
    fd = ImageDraw.Draw(frame)
    fd.rounded_rectangle((0, 0, frame_w - 1, frame_h - 1), radius=radius_outer, fill=frame_color + (255,))
    fd.rounded_rectangle((0, 0, frame_w - 1, frame_h - 1), radius=radius_outer, outline=(255, 255, 255, 34), width=2)
    # inner bezel line
    fd.rounded_rectangle((bezel - 2, bezel - 2, frame_w - bezel + 1, frame_h - bezel + 1), radius=radius_inner + 2, outline=(0, 0, 0, 180), width=3)
    bg.alpha_composite(frame, (fx, fy))

    # screen with rounded mask
    mask = Image.new("L", (screen_w, screen_h), 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle((0, 0, screen_w - 1, screen_h - 1), radius=radius_inner, fill=255)
    screen = raw.convert("RGBA")
    screen.putalpha(mask)
    bg.alpha_composite(screen, (fx + bezel, fy + bezel))

    # subtle screen edge stroke
    edge = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ed = ImageDraw.Draw(edge)
    ed.rounded_rectangle(
        (fx + bezel, fy + bezel, fx + bezel + screen_w - 1, fy + bezel + screen_h - 1),
        radius=radius_inner,
        outline=(255, 255, 255, 26),
        width=1,
    )
    bg.alpha_composite(edge)

    bg.convert("RGB").save(out_path, "PNG", optimize=True)


PHONE_SHOTS = [
    dict(
        raw="01-home.png",
        out="01-home.png",
        eyebrow="Calm focus timer",
        lines=["Focus without", "the fight."],
    ),
    dict(
        raw="02-break.png",
        out="02-break.png",
        eyebrow="Mindful breaks",
        lines=["A pause that", "resets you."],
    ),
    dict(
        raw="03-completion.png",
        out="03-completion.png",
        eyebrow="Gentle celebration",
        lines=["Every session", "adds a leaf."],
    ),
    dict(
        raw="04-progress.png",
        out="04-progress.png",
        eyebrow="A living world",
        lines=["Watch your", "focus grow."],
    ),
    dict(
        raw="05-missions.png",
        out="05-missions.png",
        eyebrow="Small missions",
        lines=["Small steps.", "Real progress."],
    ),
    dict(
        raw="06-activities.png",
        out="06-activities.png",
        eyebrow="Try something instead",
        lines=["Better than", "scrolling."],
    ),
    dict(
        raw="07-focus-mode.png",
        out="07-focus-mode.png",
        eyebrow="Focus mode",
        lines=["Your rhythm.", "Your breaks."],
    ),
    dict(
        raw="08-ocean-home.png",
        out="08-ocean-home.png",
        eyebrow="Make it yours",
        lines=["A theme for", "every mood."],
        accent=(127, 243, 228),
        background_path=BG_OCEAN,
        frame_color=(5, 22, 29),
        gradient_colors=((1, 14, 20, 220), (2, 24, 32, 100), (1, 10, 14, 228)),
    ),
]


def compose_contact_sheet(paths: list[str], out_path: str):
    cols, rows = 4, 2
    tw = 360
    th = round(tw * H / W)
    pad = 22
    sheet = Image.new("RGB", (cols * tw + (cols + 1) * pad, rows * th + (rows + 1) * pad), (5, 12, 9))
    for i, p in enumerate(paths):
        img = Image.open(p).convert("RGB").resize((tw, th), Image.LANCZOS)
        r, c = divmod(i, cols)
        x = pad + c * (tw + pad)
        y = pad + r * (th + pad)
        sheet.paste(img, (x, y))
    sheet.save(out_path, "PNG", optimize=True)


def main():
    os.makedirs(PHONE_DIR, exist_ok=True)
    outputs = []
    for spec in PHONE_SHOTS:
        raw = os.path.join(RAW_DIR, spec["raw"])
        out = os.path.join(PHONE_DIR, spec["out"])
        kwargs = {k: v for k, v in spec.items() if k not in {"raw", "out"}}
        compose_phone(raw, out, **kwargs)
        outputs.append(out)
        print("wrote", out)
    compose_contact_sheet(outputs, os.path.join(OUT_DIR, "contact-sheet.png"))
    print("wrote contact sheet")


if __name__ == "__main__":
    main()
