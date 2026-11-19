#!/usr/bin/env python3
"""Generate the Ocean website brand assets and social card.

Run from the website directory:

    python3 scripts/generate-ocean-brand.py

The mark comes from the app's Ocean launcher icon so the site and Android app
share the same visual identity.
"""

from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parents[1]
APP_ICON = ROOT.parent / "app/src/main/res/mipmap-xxxhdpi/ic_launcher_ocean.png"
BRAND = ROOT / "public/images/brand"
OG = ROOT / "public/og"
FONTS = "/System/Library/Fonts/Avenir Next.ttc"

INK = (234, 253, 249)
BODY = (169, 198, 204)
DIM = (120, 152, 160)
TEAL = (79, 227, 208)
NAVY = (2, 18, 31)


def font(size: int, index: int = 0) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(FONTS, size, index=index)


def rounded_icon(size: int) -> Image.Image:
    source = Image.open(APP_ICON).convert("RGBA").resize((size, size), Image.LANCZOS)
    return source


def save_icon(image: Image.Image, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)


def main() -> None:
    base = Image.open(APP_ICON).convert("RGBA")
    icon_512 = base.resize((512, 512), Image.LANCZOS)
    icon_192 = base.resize((192, 192), Image.LANCZOS)
    icon_180 = base.resize((180, 180), Image.LANCZOS)
    icon_96 = base.resize((96, 96), Image.LANCZOS)
    icon_32 = base.resize((32, 32), Image.LANCZOS)

    save_icon(icon_512, BRAND / "nudgey-icon.png")
    save_icon(icon_512, ROOT / "src/app/icon.png")
    save_icon(icon_192, BRAND / "nudgey-mark-192.png")
    save_icon(icon_192, BRAND / "nudgey-mark-ocean-192.png")
    save_icon(icon_180, BRAND / "apple-touch-icon.png")
    save_icon(icon_32, BRAND / "favicon-32.png")
    icon_96.save(BRAND / "nudgey-mark-ocean-96.webp", "WEBP", quality=92)
    icon_192.save(BRAND / "nudgey-mark-ocean-192.webp", "WEBP", quality=92)

    # 1200x630 social card using the Ocean hero artwork.
    background = Image.open(ROOT / "public/images/art/ocean-hero.webp").convert("RGB")
    target_ratio = 1200 / 630
    source_ratio = background.width / background.height
    if source_ratio > target_ratio:
        new_width = int(background.height * target_ratio)
        left = max(0, (background.width - new_width) // 2)
        background = background.crop((left, 0, left + new_width, background.height))
    else:
        new_height = int(background.width / target_ratio)
        top = max(0, (background.height - new_height) // 3)
        background = background.crop((0, top, background.width, top + new_height))
    background = background.resize((1200, 630), Image.LANCZOS)

    overlay = Image.new("RGBA", background.size, (0, 0, 0, 0))
    pixels = overlay.load()
    for x in range(1200):
        alpha = int(248 * max(0.0, 1.0 - x / 980.0) ** 0.85)
        for y in range(630):
            pixels[x, y] = (*NAVY, alpha)
    background = Image.alpha_composite(background.convert("RGBA"), overlay)

    bottom = Image.new("RGBA", background.size, (0, 0, 0, 0))
    bottom_draw = ImageDraw.Draw(bottom)
    for y in range(360, 630):
        alpha = int(190 * ((y - 360) / 270.0) ** 1.4)
        bottom_draw.rectangle([0, y, 1200, y], fill=(*NAVY, alpha))
    background = Image.alpha_composite(background, bottom)

    glow = Image.new("RGBA", background.size, (0, 0, 0, 0))
    glow_draw = ImageDraw.Draw(glow)
    glow_draw.ellipse([860, 40, 1240, 420], fill=(*TEAL, 42))
    glow = glow.filter(ImageFilter.GaussianBlur(80))
    background = Image.alpha_composite(background, glow)

    draw = ImageDraw.Draw(background)
    draw.rounded_rectangle([60, 108, 124, 112], radius=2, fill=TEAL)
    draw.text((60, 142), "Make room for", font=font(68), fill=INK)
    draw.text((60, 220), "what matters.", font=font(68), fill=TEAL)
    draw.text(
        (60, 344),
        "A little more mindful. Every day.",
        font=font(27, 5),
        fill=BODY,
    )
    draw.text(
        (60, 520),
        "NUDGEY  —  DIGITAL WELLBEING, ANDROID-FIRST",
        font=font(15, 2),
        fill=DIM,
    )

    icon = rounded_icon(112)
    mask = Image.new("L", icon.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, 112, 112], radius=26, fill=255)
    background.paste(icon, (1026, 68), mask)

    OG.mkdir(parents=True, exist_ok=True)
    background.convert("RGB").save(OG / "nudgey-og-ocean.jpg", quality=92)
    print("generated Ocean brand assets and social card")


if __name__ == "__main__":
    main()
