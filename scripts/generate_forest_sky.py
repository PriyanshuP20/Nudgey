#!/usr/bin/env python3
"""Generate the Copse sky dome and Filament IBL from a procedural equirect map.

The sky is authored as linear HDR so it can drive both the visible skybox and
image-based lighting. Requires the Filament `cmgen` host tool; pass its path as
the first argument (defaults to `cmgen` on PATH).
"""
from __future__ import annotations

import math
import struct
import subprocess
import sys
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ENV = ROOT / "app/src/main/assets/forest3d/env"
BUILD = ROOT / "build/forest-sky"
W, H = 2048, 1024
SUN = np.array([0.46, 0.58, 0.40], dtype=np.float32)
SUN /= np.linalg.norm(SUN)

ZENITH = np.array([0.085, 0.205, 0.315], dtype=np.float32)
HORIZON = np.array([0.50, 0.60, 0.54], dtype=np.float32)
GROUND = np.array([0.035, 0.055, 0.032], dtype=np.float32)
SUN_COLOR = np.array([6.8, 4.8, 2.7], dtype=np.float32)


def fbm(phi: np.ndarray, theta: np.ndarray) -> np.ndarray:
    value = np.zeros_like(phi)
    amp = 0.5
    total = 0.0
    for i in range(5):
        freq = 2.0 ** (i + 1)
        value += amp * (
            0.55 * np.sin(phi * freq + theta * (freq * 0.63) + i * 1.7)
            + 0.45 * np.cos(phi * (freq * 0.77) - theta * freq * 0.41 + i * 2.3)
        )
        total += amp
        amp *= 0.5
    return value / total


def build_equirect() -> np.ndarray:
    x = (np.arange(W, dtype=np.float32) + 0.5) / W
    y = (np.arange(H, dtype=np.float32) + 0.5) / H
    u, v = np.meshgrid(x, y)
    phi = (u - 0.5) * (2.0 * math.pi)
    theta = v * math.pi
    dx = np.sin(theta) * np.cos(phi)
    dy = np.cos(theta)
    dz = np.sin(theta) * np.sin(phi)
    up = np.clip(dy, 0.0, 1.0)

    t = np.power(up, 0.55)[..., None]
    sky = HORIZON * (1.0 - t) + ZENITH * t
    # Thin, wind-combed cloud sheets. Kept subtle so the canopy remains the
    # visual subject.
    cloud = fbm(phi, theta)
    cloud = np.clip((cloud - 0.10) * 4.3, 0.0, 1.0)
    cloud *= np.clip(dy * 2.2, 0.0, 1.0) * (1.0 - np.clip((dy - 0.72) / 0.28, 0.0, 1.0) * 0.6)
    sky = sky + cloud[..., None] * np.array([0.30, 0.27, 0.21], dtype=np.float32)

    cos_sun = np.clip(dx * SUN[0] + dy * SUN[1] + dz * SUN[2], 0.0, 1.0)
    glow = np.power(cos_sun, 9.0) * 0.55 + np.power(cos_sun, 90.0) * 2.2
    disc = np.power(cos_sun, 2400.0) * 30.0
    sky = sky + (glow + disc)[..., None] * SUN_COLOR

    below = np.clip(-dy * 9.0, 0.0, 1.0)[..., None]
    sky = sky * (1.0 - below) + GROUND * below
    return np.clip(sky, 0.0, 60.0).astype(np.float32)



def build_night_equirect() -> np.ndarray:
    x = (np.arange(W, dtype=np.float32) + 0.5) / W
    y = (np.arange(H, dtype=np.float32) + 0.5) / H
    u, v = np.meshgrid(x, y)
    phi = (u - 0.5) * (2.0 * math.pi)
    theta = v * math.pi
    dx = np.sin(theta) * np.cos(phi)
    dy = np.cos(theta)
    dz = np.sin(theta) * np.sin(phi)
    up = np.clip(dy, 0.0, 1.0)
    zenith = np.array([0.003, 0.007, 0.018], dtype=np.float32)
    horizon = np.array([0.018, 0.030, 0.052], dtype=np.float32)
    sky = horizon * (1.0 - np.power(up, 0.45)[..., None]) + zenith * np.power(up, 0.45)[..., None]
    cloud = fbm(phi, theta)
    cloud = np.clip((cloud - 0.30) * 2.4, 0.0, 1.0) * np.clip(dy * 1.8, 0.0, 1.0)
    sky = sky + cloud[..., None] * np.array([0.004, 0.006, 0.010], dtype=np.float32)

    # Deterministic stars in the upper hemisphere.
    rng = np.random.default_rng(1207)
    for _ in range(4200):
        sx = rng.uniform(0, W - 1)
        sy = rng.uniform(0, H * 0.48)
        ix, iy = int(sx), int(sy)
        star_dir_y = math.cos((iy + 0.5) / H * math.pi)
        if star_dir_y < 0.03:
            continue
        brightness = rng.uniform(0.10, 1.6) ** 2
        warm = rng.uniform(0.75, 1.0)
        sky[iy, ix] += np.array([brightness * warm, brightness * (0.9 + 0.1 * warm), brightness], dtype=np.float32)
        if ix + 1 < W:
            sky[iy, ix + 1] += 0.35 * brightness

    moon = np.array([-0.45, 0.55, 0.38], dtype=np.float32)
    moon /= np.linalg.norm(moon)
    cos_moon = np.clip(dx * moon[0] + dy * moon[1] + dz * moon[2], 0.0, 1.0)
    glow = np.power(cos_moon, 180.0) * 0.55 + np.power(cos_moon, 900.0) * 2.4
    disc = np.power(cos_moon, 9000.0) * 18.0
    sky = sky + (glow + disc)[..., None] * np.array([0.68, 0.80, 1.0], dtype=np.float32)
    below = np.clip(-dy * 10.0, 0.0, 1.0)[..., None]
    sky = sky * (1.0 - below) + np.array([0.004, 0.007, 0.010], dtype=np.float32) * below
    return np.clip(sky, 0.0, 30.0).astype(np.float32)


def write_hdr(path: Path, image: np.ndarray) -> None:
    """Write a flat Radiance RGBE image; cmgen/stb accept the legacy layout."""
    h, w, _ = image.shape
    rgbe = np.zeros((h, w, 4), dtype=np.uint8)
    maximum = image.max(axis=2)
    nonzero = maximum > 1e-8
    exponent = np.zeros_like(maximum)
    exponent[nonzero] = np.floor(np.log2(maximum[nonzero])) + 1.0
    scale = np.zeros_like(maximum)
    scale[nonzero] = 256.0 / np.power(2.0, exponent[nonzero])
    rgbe[..., :3] = np.clip(image * scale[..., None], 0, 255).astype(np.uint8)
    rgbe[..., 3] = np.clip(exponent + 128.0, 0, 255).astype(np.uint8)
    # Guard the one ambiguous byte pattern stb uses to detect new-style RLE.
    if rgbe.shape[1] >= 8 and tuple(rgbe[0, 0]) == (2, 2, 2, 2) and (rgbe[0, 1, 3] & 0x80) == 0:
        rgbe[0, 0, 0] = 3
    with path.open("wb") as f:
        f.write(b"#?RADIANCE\nFORMAT=32-bit_rle_rgbe\n\n")
        f.write(f"-Y {h} +X {w}\n".encode("ascii"))
        f.write(rgbe.tobytes())
    print(f"sky: {path} ({path.stat().st_size / 1024:.0f} KiB) max={image.max():.1f}")

def main() -> None:
    cmgen = sys.argv[1] if len(sys.argv) > 1 else "cmgen"
    ENV.mkdir(parents=True, exist_ok=True)
    BUILD.mkdir(parents=True, exist_ok=True)

    day = build_equirect()
    day_hdr = BUILD / "forest_sky_equirect.hdr"
    write_hdr(day_hdr, day)
    preview_day = np.clip(day / (1.0 + day), 0.0, 1.0) ** (1 / 2.2)
    Image.fromarray((preview_day * 255).astype(np.uint8)).save(BUILD / "forest_sky_preview.png")
    install(cmgen, day_hdr, "day", {"deploy_day_ibl.ktx": "forest_ibl.ktx", "deploy_day_skybox.ktx": "forest_skybox.ktx"})

    night = build_night_equirect()
    night_hdr = BUILD / "forest_night_sky_equirect.hdr"
    write_hdr(night_hdr, night)
    preview_night = np.clip(night / (1.0 + night), 0.0, 1.0) ** (1 / 2.2)
    Image.fromarray((preview_night * 255).astype(np.uint8)).save(BUILD / "forest_night_sky_preview.png")
    install(cmgen, night_hdr, "night", {"deploy_night_ibl.ktx": "forest_night_ibl.ktx", "deploy_night_skybox.ktx": "forest_night_skybox.ktx"})


def install(cmgen: str, hdr: Path, label: str, names: dict[str, str]) -> None:
    deploy = BUILD / f"deploy_{label}"
    deploy.mkdir(exist_ok=True)
    subprocess.run(
        [cmgen, "--type=ktx", "--format=ktx", "--size=256", "--deploy", str(deploy), str(hdr)],
        check=True,
    )
    for source_name, target_name in names.items():
        source = deploy / source_name
        if not source.exists():
            raise SystemExit(f"cmgen did not produce {source}")
        target = ENV / target_name
        target.write_bytes(source.read_bytes())
        print(f"installed {target} ({target.stat().st_size / 1024:.0f} KiB)")

if __name__ == "__main__":
    main()
