#!/usr/bin/env python3
"""Compose the 1024x500 Google Play feature graphic from real app captures."""
from __future__ import annotations

import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

from pathlib import Path

ROOT = str(Path(__file__).resolve().parents[2])
FONT_DIR = f"{ROOT}/core/designsystem/src/commonMain/composeResources/font"
RAW_DIR = f"{ROOT}/build/ui-verification/playstore-2026-12-30/raw"
OUT_DIR = f"{ROOT}/docs/playstore/2026-12-30"
BG = f"{ROOT}/core/designsystem/src/commonMain/composeResources/drawable/forest_update_backdrop.png"
ICON = f"{ROOT}/docs/Nudgey_Exact_Icon_Assets/png/nudgey-mindful-pause-512.png"
FONT_MANROPE_XB = f"{FONT_DIR}/manrope_extra_bold.ttf"
FONT_MANROPE_B = f"{FONT_DIR}/manrope_bold.ttf"
FONT_MANROPE_SB = f"{FONT_DIR}/manrope_semibold.ttf"
FONT_INTER_R = f"{FONT_DIR}/inter_regular.ttf"
FONT_INTER_SB = f"{FONT_DIR}/inter_semibold.ttf"

W, H = 1024, 500
STATUS_BAR = 76
NAV_BAR = 126
ACCENT = (200, 255, 110)
WHITE = (244, 250, 246)


def font(path: str, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(path, size)


def cover_crop(img: Image.Image, w: int, h: int, focus_y: float = 0.5) -> Image.Image:
    sw, sh = img.size
    scale = max(w / sw, h / sh)
    nw, nh = round(sw * scale), round(sh * scale)
    resized = img.resize((nw, nh), Image.LANCZOS)
    left = (nw - w) // 2
    top = round((nh - h) * focus_y)
    return resized.crop((left, top, left + w, top + h))


def fit_font(path: str, size: int, text: str, max_width: int) -> ImageFont.FreeTypeFont:
    while size > 10:
        f = font(path, size)
        if f.getlength(text) <= max_width:
            return f
        size -= 1
    return font(path, 10)


def rounded_image(img: Image.Image, radius: int) -> Image.Image:
    img = img.convert("RGBA")
    mask = Image.new("L", img.size, 0)
    d = ImageDraw.Draw(mask)
    d.rounded_rectangle((0, 0, img.width - 1, img.height - 1), radius=radius, fill=255)
    img.putalpha(mask)
    return img


def make_phone(raw_path: str, height: int, bezel: int = 7, radius_outer: int = 26, radius_inner: int = 20):
    raw = Image.open(raw_path).convert("RGB").crop((0, STATUS_BAR, 1080, 2460 - NAV_BAR))
    sw = round(height * raw.width / raw.height)
    raw = raw.resize((sw, height), Image.LANCZOS)
    fw, fh = sw + bezel * 2, height + bezel * 2
    frame = Image.new("RGBA", (fw, fh), (0, 0, 0, 0))
    fd = ImageDraw.Draw(frame)
    fd.rounded_rectangle((0, 0, fw - 1, fh - 1), radius=radius_outer, fill=(7, 18, 13, 255))
    fd.rounded_rectangle((0, 0, fw - 1, fh - 1), radius=radius_outer, outline=(255, 255, 255, 46), width=1)

    mask = Image.new("L", (sw, height), 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle((0, 0, sw - 1, height - 1), radius=radius_inner, fill=255)
    scr = raw.convert("RGBA")
    scr.putalpha(mask)
    frame.alpha_composite(scr, (bezel, bezel))

    # subtle inner stroke
    ed = Image.new("RGBA", (fw, fh), (0, 0, 0, 0))
    edraw = ImageDraw.Draw(ed)
    edraw.rounded_rectangle(
        (bezel, bezel, bezel + sw - 1, bezel + height - 1),
        radius=radius_inner,
        outline=(255, 255, 255, 34),
        width=1,
    )
    frame.alpha_composite(ed)
    return frame


def paste_with_shadow(canvas: Image.Image, phone: Image.Image, center, angle=0.0, shadow_alpha=210, blur=16):
    if angle:
        phone = phone.rotate(angle, resample=Image.BICUBIC, expand=True)
    x = round(center[0] - phone.width / 2)
    y = round(center[1] - phone.height / 2)

    shadow = Image.new("RGBA", phone.size, (0, 0, 0, 0))
    alpha = phone.split()[3]
    shadow.paste((0, 0, 0, shadow_alpha), (0, 0), alpha)
    blur_layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    blur_layer.alpha_composite(shadow, (x, y + 12))
    blur_layer = blur_layer.filter(ImageFilter.GaussianBlur(blur))
    canvas.alpha_composite(blur_layer)
    canvas.alpha_composite(phone, (x, y))


def draw_tracked(draw, pos, text, fnt, fill, tracking=0.0):
    x, y = pos
    for ch in text:
        draw.text((x, y), ch, font=fnt, fill=fill)
        x += draw.textlength(ch, font=fnt) + tracking


def draw_chip(canvas: Image.Image, xy, text, fnt, *, pad_x=15, height=36, icon=True, accent=ACCENT):
    x, y = xy
    tw = fnt.getlength(text)
    icon_w = 16 if icon else 0
    width = round(pad_x * 2 + icon_w + tw)
    layer = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.rounded_rectangle((0, 0, width - 1, height - 1), radius=height // 2, fill=(8, 28, 18, 175), outline=(200, 255, 110, 72), width=1)
    if icon:
        cx, cy = pad_x + 5, height // 2
        # small leaf-ish mark: two arcs / dot with ring
        d.ellipse((cx - 5, cy - 5, cx + 5, cy + 5), outline=accent + (255,), width=2)
        d.ellipse((cx - 2, cy - 2, cx + 2, cy + 2), fill=accent + (255,))
    tx = pad_x + icon_w
    bbox = fnt.getbbox(text)
    th = bbox[3] - bbox[1]
    d.text((tx, (height - th) // 2 - bbox[1]), text, font=fnt, fill=(236, 247, 240, 255))
    canvas.alpha_composite(layer, (x, y))
    return width


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    bg = cover_crop(Image.open(BG).convert("RGB"), W, H, focus_y=0.28)
    bg = bg.filter(ImageFilter.GaussianBlur(0.6)).convert("RGBA")

    # deep-green gradient wash: darker on left/bottom for copy contrast, subtle top-right light
    overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    for x in range(W):
        t = x / W
        # left dark -> transparent by ~65%
        a = int(205 * max(0.0, 1 - t / 0.66) ** 1.25)
        od.line([(x, 0), (x, H)], fill=(2, 13, 8, a))
    for y in range(H):
        t = y / H
        a = int(150 * max(0.0, (t - 0.55) / 0.45) ** 1.5)
        od.line([(0, y), (W, y)], fill=(1, 8, 5, a))
    bg.alpha_composite(overlay)

    # soft green glow behind phones
    glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse((520, 80, 1020, 560), fill=(120, 255, 80, 55))
    glow = glow.filter(ImageFilter.GaussianBlur(85))
    bg.alpha_composite(glow)

    # phones: left Missions, right Progress (behind), center Home (front)
    phone_home = make_phone(os.path.join(RAW_DIR, "01-home.png"), height=405, bezel=8, radius_outer=30, radius_inner=23)
    phone_missions = make_phone(os.path.join(RAW_DIR, "05-missions.png"), height=330, bezel=7, radius_outer=26, radius_inner=20)
    phone_progress = make_phone(os.path.join(RAW_DIR, "04-progress.png"), height=330, bezel=7, radius_outer=26, radius_inner=20)
    paste_with_shadow(bg, phone_missions, center=(648, 300), angle=5.5)
    paste_with_shadow(bg, phone_progress, center=(908, 300), angle=-5.5)
    paste_with_shadow(bg, phone_home, center=(785, 272), angle=0, shadow_alpha=225, blur=18)

    # ---- left copy ----
    # icon + wordmark
    icon = Image.open(ICON).convert("RGBA").resize((54, 54), Image.LANCZOS)
    icon = rounded_image(icon, 15)
    icon_shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    isd = ImageDraw.Draw(icon_shadow)
    isd.rounded_rectangle((44, 38, 44 + 54, 38 + 54), radius=15, fill=(0, 0, 0, 150))
    bg.alpha_composite(icon_shadow.filter(ImageFilter.GaussianBlur(9)))
    bg.alpha_composite(icon, (44, 36))
    d = ImageDraw.Draw(bg)
    d.text((110, 47), "Nudgey", font=font(FONT_MANROPE_XB, 31), fill=WHITE + (255,))

    # headline
    head1 = "Focus doesn't have"
    head2_a = "to feel like "
    head2_b = "a fight."
    size = 44
    max_w = 500
    f1 = fit_font(FONT_MANROPE_XB, size, head1, max_w)
    f2 = f1
    while f2.getlength(head2_a + head2_b) > max_w and f2.size > 24:
        f2 = font(FONT_MANROPE_XB, f2.size - 1)
    head_size = min(f1.size, f2.size)
    fh = font(FONT_MANROPE_XB, head_size)
    x = 46
    y1 = 112
    lh = round(head_size * 1.14)
    # soft text shadow
    shadow_layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow_layer)
    sd.text((x, y1 + 3), head1, font=fh, fill=(0, 0, 0, 170))
    sd.text((x, y1 + lh + 3), head2_a, font=fh, fill=(0, 0, 0, 170))
    sd.text((x + fh.getlength(head2_a), y1 + lh + 3), head2_b, font=fh, fill=(0, 0, 0, 170))
    bg.alpha_composite(shadow_layer.filter(ImageFilter.GaussianBlur(5)))
    d = ImageDraw.Draw(bg)
    d.text((x, y1), head1, font=fh, fill=WHITE + (255,))
    d.text((x, y1 + lh), head2_a, font=fh, fill=WHITE + (255,))
    d.text((x + fh.getlength(head2_a), y1 + lh), head2_b, font=fh, fill=ACCENT + (255,))

    # subtitle
    sub_font = font(FONT_INTER_R, 18)
    sub_lines = [
        "Start a session, take mindful breaks, and",
        "watch a living world grow with every minute",
        "you spend on what matters.",
    ]
    sy = y1 + lh * 2 + 16
    for i, line in enumerate(sub_lines):
        d.text((x, sy + i * 25), line, font=sub_font, fill=(217, 233, 224, 255))

    # chips 2x2
    chip_font = font(FONT_MANROPE_SB, 15)
    chips = [
        "Flexible focus sessions",
        "Mindful breaks & missions",
        "Grow a living world",
        "Track streaks & progress",
    ]
    cy = sy + 25 * len(sub_lines) + 16
    widths = [round(15 * 2 + 16 + chip_font.getlength(t)) for t in chips]
    row_h = 36
    gap_x, gap_y = 10, 9
    draw_chip(bg, (x, cy), chips[0], chip_font)
    draw_chip(bg, (x + widths[0] + gap_x, cy), chips[1], chip_font)
    draw_chip(bg, (x, cy + row_h + gap_y), chips[2], chip_font)
    draw_chip(bg, (x + widths[2] + gap_x, cy + row_h + gap_y), chips[3], chip_font)

    # bottom badges
    badge_font = font(FONT_MANROPE_SB, 13)
    by = cy + (row_h * 2 + gap_y) + 14
    bw1 = draw_chip(bg, (x, by), "Calm by design", badge_font, pad_x=13, height=32)
    draw_chip(bg, (x + bw1 + 8, by), "Guest mode", badge_font, pad_x=13, height=32)

    out = os.path.join(OUT_DIR, "feature-graphic-1024x500.png")
    bg.convert("RGB").save(out, "PNG", optimize=True)
    print("wrote", out)


if __name__ == "__main__":
    main()
