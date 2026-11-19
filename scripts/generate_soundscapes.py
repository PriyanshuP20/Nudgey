#!/usr/bin/env python3
"""Generate the three original focus soundscapes shipped in res/raw.

The loops are synthesized from filtered noise and simple tonal events. Noise is
built in the frequency domain, which makes every loop exactly periodic over the
30-second window; events wrap circularly at the boundary. Run from the repo root:

    python3 scripts/generate_soundscapes.py

Requires numpy and ffmpeg (libopus).
"""

from __future__ import annotations

import math
import subprocess
import wave
from pathlib import Path

import numpy as np

SAMPLE_RATE = 48_000
DURATION_SECONDS = 30
SAMPLES = SAMPLE_RATE * DURATION_SECONDS
OUT_DIR = Path("app/src/main/res/raw")


def periodic_noise(
    rng: np.random.Generator,
    *,
    low_hz: float,
    high_hz: float,
    slope: float,
    phase_random: bool = True,
) -> np.ndarray:
    """Periodic noise shaped between low_hz and high_hz with a 1/f**slope tilt."""
    freqs = np.fft.rfftfreq(SAMPLES, d=1.0 / SAMPLE_RATE)
    freqs[0] = 1.0
    magnitude = np.ones_like(freqs)
    magnitude *= 1.0 / np.power(freqs, slope)
    magnitude *= np.exp(-np.square(np.maximum(freqs - high_hz, 0.0) / (high_hz * 0.55)))
    magnitude *= 1.0 / (1.0 + np.square(low_hz / freqs))
    phase = rng.uniform(0.0, 2.0 * math.pi, size=freqs.shape) if phase_random else np.zeros_like(freqs)
    spectrum = magnitude * np.exp(1j * phase)
    noise = np.fft.irfft(spectrum, n=SAMPLES)
    return noise / (np.max(np.abs(noise)) + 1e-9)


def pan_gains(pan: float) -> tuple[float, float]:
    angle = (pan + 1.0) * math.pi / 4.0
    return math.cos(angle), math.sin(angle)


def add_event(
    left: np.ndarray,
    right: np.ndarray,
    start_seconds: float,
    samples: np.ndarray,
    pan: float,
    gain: float = 1.0,
) -> None:
    """Add an event circularly so the loop stays seamless."""
    start = int(start_seconds * SAMPLE_RATE) % SAMPLES
    indices = (start + np.arange(samples.size)) % SAMPLES
    left_gain, right_gain = pan_gains(pan)
    left[indices] += samples * gain * left_gain
    right[indices] += samples * gain * right_gain


def bubble(rng: np.random.Generator, duration: float = 0.09) -> np.ndarray:
    length = int(duration * SAMPLE_RATE)
    t = np.arange(length) / SAMPLE_RATE
    start_hz = rng.uniform(320.0, 520.0)
    end_hz = start_hz * rng.uniform(1.7, 2.6)
    phase = 2.0 * math.pi * (start_hz * t + (end_hz - start_hz) * t * t / (2.0 * duration))
    envelope = np.exp(-t / (duration * 0.35)) * np.minimum(1.0, t / 0.004)
    return np.sin(phase) * envelope


def bird_chirp(rng: np.random.Generator) -> np.ndarray:
    duration = rng.uniform(0.14, 0.34)
    length = int(duration * SAMPLE_RATE)
    t = np.arange(length) / SAMPLE_RATE
    base = rng.uniform(1_900.0, 3_600.0)
    sweep = rng.uniform(-700.0, 1_200.0)
    vibrato = 90.0 * np.sin(2.0 * math.pi * rng.uniform(14.0, 24.0) * t)
    phase = 2.0 * math.pi * (base * t + sweep * t * t / (2.0 * duration) + vibrato * t)
    envelope = np.sin(np.pi * t / duration) ** 1.6
    return np.sin(phase) * envelope


def droplet(rng: np.random.Generator) -> np.ndarray:
    duration = rng.uniform(0.012, 0.035)
    length = int(duration * SAMPLE_RATE)
    t = np.arange(length) / SAMPLE_RATE
    frequency = rng.uniform(1_400.0, 4_200.0)
    envelope = np.exp(-t / (duration * 0.30))
    return np.sin(2.0 * math.pi * frequency * t) * envelope


def normalize(left: np.ndarray, right: np.ndarray, target_rms: float = 0.18) -> tuple[np.ndarray, np.ndarray]:
    peak = max(np.max(np.abs(left)), np.max(np.abs(right)), 1e-9)
    left = left / peak
    right = right / peak
    rms = math.sqrt((np.mean(left**2) + np.mean(right**2)) / 2.0)
    scale = target_rms / max(rms, 1e-9)
    left = np.tanh(left * scale)
    right = np.tanh(right * scale)
    return left, right


def write_wav(path: Path, left: np.ndarray, right: np.ndarray) -> None:
    pcm = np.stack([left, right], axis=1)
    pcm = np.clip(pcm * 32767.0, -32768, 32767).astype("<i2")
    with wave.open(str(path), "wb") as handle:
        handle.setnchannels(2)
        handle.setsampwidth(2)
        handle.setframerate(SAMPLE_RATE)
        handle.writeframes(pcm.tobytes())


def ocean(rng: np.random.Generator) -> tuple[np.ndarray, np.ndarray]:
    left = periodic_noise(rng, low_hz=40.0, high_hz=900.0, slope=1.45)
    right = periodic_noise(rng, low_hz=40.0, high_hz=900.0, slope=1.45)
    t = np.arange(SAMPLES) / SAMPLE_RATE
    swell = 0.62 + 0.30 * np.sin(2.0 * math.pi * 4.0 * t / DURATION_SECONDS - math.pi / 2.0)
    swell += 0.08 * np.sin(2.0 * math.pi * 13.0 * t / DURATION_SECONDS + 0.7)
    left *= swell
    right *= swell
    for _ in range(38):
        start = rng.uniform(0.0, DURATION_SECONDS)
        add_event(left, right, start, bubble(rng), rng.uniform(-0.85, 0.85), rng.uniform(0.05, 0.22))
    return normalize(left, right, target_rms=0.19)


def rain(rng: np.random.Generator) -> tuple[np.ndarray, np.ndarray]:
    left = periodic_noise(rng, low_hz=900.0, high_hz=9_000.0, slope=0.25)
    right = periodic_noise(rng, low_hz=900.0, high_hz=9_000.0, slope=0.25)
    rumble_l = periodic_noise(rng, low_hz=30.0, high_hz=180.0, slope=1.2)
    rumble_r = periodic_noise(rng, low_hz=30.0, high_hz=180.0, slope=1.2)
    left = 0.82 * left + 0.18 * rumble_l
    right = 0.82 * right + 0.18 * rumble_r
    for _ in range(420):
        start = rng.uniform(0.0, DURATION_SECONDS)
        add_event(left, right, start, droplet(rng), rng.uniform(-1.0, 1.0), rng.uniform(0.02, 0.16))
    return normalize(left, right, target_rms=0.20)


def forest(rng: np.random.Generator) -> tuple[np.ndarray, np.ndarray]:
    left = periodic_noise(rng, low_hz=120.0, high_hz=4_500.0, slope=0.85)
    right = periodic_noise(rng, low_hz=120.0, high_hz=4_500.0, slope=0.85)
    t = np.arange(SAMPLES) / SAMPLE_RATE
    gust = 0.72 + 0.20 * np.sin(2.0 * math.pi * 3.0 * t / DURATION_SECONDS) + 0.08 * np.sin(
        2.0 * math.pi * 11.0 * t / DURATION_SECONDS + 1.1
    )
    left *= gust
    right *= gust
    for _ in range(22):
        start = rng.uniform(0.0, DURATION_SECONDS)
        add_event(left, right, start, bird_chirp(rng), rng.uniform(-0.9, 0.9), rng.uniform(0.10, 0.32))
    return normalize(left, right, target_rms=0.15)


def encode(wav: Path, ogg: Path) -> None:
    subprocess.run(
        [
            "ffmpeg",
            "-loglevel",
            "error",
            "-y",
            "-i",
            str(wav),
            "-c:a",
            "libopus",
            "-b:a",
            "64k",
            "-ar",
            str(SAMPLE_RATE),
            "-ac",
            "2",
            str(ogg),
        ],
        check=True,
    )


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    build_dir = OUT_DIR / ".build"
    build_dir.mkdir(exist_ok=True)
    rng = np.random.default_rng(20261119)
    generators = {
        "soundscape_ocean": ocean,
        "soundscape_rain": rain,
        "soundscape_forest": forest,
    }
    for name, generator in generators.items():
        left, right = generator(rng)
        wav_path = build_dir / f"{name}.wav"
        ogg_path = OUT_DIR / f"{name}.ogg"
        write_wav(wav_path, left, right)
        encode(wav_path, ogg_path)
        print(f"{ogg_path}  {ogg_path.stat().st_size / 1024:.0f} KiB")


if __name__ == "__main__":
    main()
