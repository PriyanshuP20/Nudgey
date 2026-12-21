#!/usr/bin/env python3
"""Generate the bundled focus cue loops (deterministic, offline).

Usage: python3 scripts/audio/generate_focus_sounds.py
Requires numpy and ffmpeg with libopus. Outputs Opus-in-Ogg loops into
app/src/main/res/raw/ matching the existing 48 kHz stereo 30 s soundscapes.
"""
from __future__ import annotations

import subprocess
import tempfile
from pathlib import Path

import numpy as np

SR = 48_000
DURATION = 30.0
OUT_DIR = Path(__file__).resolve().parents[2] / "app/src/main/res/raw"


def midi(note: int) -> float:
    return 440.0 * 2.0 ** ((note - 69) / 12.0)


def add_wrapped(buf: np.ndarray, start: int, signal: np.ndarray, pan: float, gain: float) -> None:
    """Add a stereo signal to a circular buffer so loop seams stay silent."""
    n = buf.shape[0]
    idx = (start + np.arange(signal.shape[0])) % n
    # Equal-power pan: pan 0.5 is centred.
    left = np.sqrt(1.0 - pan)
    right = np.sqrt(pan)
    buf[idx, 0] += signal * gain * left
    buf[idx, 1] += signal * gain * right


def encode_ogg(samples: np.ndarray, name: str, bitrate: str = "64k") -> None:
    samples = np.clip(samples, -0.98, 0.98)
    pcm = (samples * 32767.0).astype("<i2")
    with tempfile.NamedTemporaryFile(suffix=".wav") as wav:
        import wave

        with wave.open(wav.name, "wb") as f:
            f.setnchannels(2)
            f.setsampwidth(2)
            f.setframerate(SR)
            f.writeframes(pcm.tobytes())
        out = OUT_DIR / name
        subprocess.run(
            [
                "ffmpeg", "-y", "-loglevel", "error", "-i", wav.name,
                "-c:a", "libopus", "-b:a", bitrate, "-ar", str(SR), "-ac", "2",
                str(out),
            ],
            check=True,
        )
        print(f"wrote {out.relative_to(OUT_DIR.parents[2])} ({out.stat().st_size // 1024} KB)")


def normalize(samples: np.ndarray, peak_db: float = -3.0) -> np.ndarray:
    peak = np.max(np.abs(samples))
    if peak <= 0:
        return samples
    target = 10.0 ** (peak_db / 20.0)
    return samples * (target / peak)


def generate_music() -> np.ndarray:
    rng = np.random.default_rng(20261222)
    n = int(SR * DURATION)
    buf = np.zeros((n, 2), dtype=np.float64)

    # Warm, slow four-chord ambient progression: Cmaj7 · Am7 · Fmaj7 · G6.
    chords = [
        (48, 55, 59, 64),  # C3 G3 B3 E4
        (45, 52, 55, 60),  # A2 E3 G3 C4
        (41, 48, 52, 57),  # F2 C3 E3 A3
        (43, 50, 59, 64),  # G2 D3 B3 E4
    ]
    chord_len = DURATION / len(chords)  # 7.5 s
    chord_samples = int(SR * chord_len)

    # Soft, overlapping pad layer with gentle detune and breathy movement.
    pad_len = int(SR * (chord_len + 2.0))
    t_pad = np.arange(pad_len) / SR
    attack = 1.6
    release = 1.6
    env = np.ones(pad_len)
    a_count = int(SR * attack)
    r_count = int(SR * release)
    env[:a_count] = 0.5 - 0.5 * np.cos(np.pi * np.arange(a_count) / a_count)
    env[-r_count:] = 0.5 + 0.5 * np.cos(np.pi * np.arange(r_count) / r_count)

    for c, notes in enumerate(chords):
        start = int((c * chord_len - 1.0) * SR)
        for voice, note in enumerate(notes):
            f = midi(note)
            detune = 0.12 + 0.03 * voice
            phase = rng.uniform(0, 2 * np.pi)
            wave = (
                np.sin(2 * np.pi * f * t_pad + phase)
                + 0.42 * np.sin(2 * np.pi * (f + detune) * t_pad + phase * 1.7)
                + 0.16 * np.sin(2 * np.pi * (2 * f) * t_pad + phase * 0.6)
                + 0.07 * np.sin(2 * np.pi * (3 * f) * t_pad + phase * 2.1)
            )
            lfo = 1.0 + 0.10 * np.sin(2 * np.pi * (0.10 + 0.015 * voice) * t_pad + voice)
            signal = wave * env * lfo
            pan = 0.34 + 0.10 * (voice % 2) + 0.04 * voice
            add_wrapped(buf, start, signal, pan=min(max(pan, 0.25), 0.75), gain=0.036)

        # Warm root bass under each chord.
        root = midi(notes[0] - 12)
        bass_env = env * (0.75 + 0.25 * np.sin(2 * np.pi * 0.08 * t_pad + c))
        bass = np.sin(2 * np.pi * root * t_pad) + 0.18 * np.sin(2 * np.pi * 2 * root * t_pad)
        add_wrapped(buf, start, bass * bass_env, pan=0.5, gain=0.055)

    # Sparse soft bell/pluck arpeggio, one note per beat, circular tails.
    beat = 0.9375  # 64 bpm -> 8 beats per 7.5 s chord
    pattern = [0, 2, 1, 3, 2, 1, 3, 2]
    for step in range(32):
        chord = chords[(step // 8) % len(chords)]
        note = chord[pattern[step % len(pattern)]] + 12
        f = midi(note)
        length = int(SR * 1.6)
        t = np.arange(length) / SR
        decay = np.exp(-t / 0.42)
        attack = np.minimum(1.0, t / 0.012)
        pluck = (
            np.sin(2 * np.pi * f * t)
            + 0.24 * np.sin(2 * np.pi * 2 * f * t) * np.exp(-t / 0.22)
            + 0.08 * np.sin(2 * np.pi * 3.01 * f * t) * np.exp(-t / 0.12)
        )
        pan = 0.38 if step % 2 == 0 else 0.62
        add_wrapped(buf, int(step * beat * SR), pluck * decay * attack, pan=pan, gain=0.052)

    # High airy shimmer every other chord to keep the loop alive.
    for c in range(0, len(chords), 2):
        start = int(c * chord_len * SR)
        length = int(SR * 5.0)
        t = np.arange(length) / SR
        f = midi(chords[c][-1] + 24)
        shimmer = np.sin(2 * np.pi * f * t) * np.exp(-t / 1.6) * np.minimum(1.0, t / 0.4)
        add_wrapped(buf, start, shimmer, pan=0.5, gain=0.012)

    return normalize(buf, -3.0)


def generate_embers() -> np.ndarray:
    """Warm fire-bed loop: low rumble, soft hiss and irregular gentle crackles."""
    rng = np.random.default_rng(5521)
    n = int(SR * DURATION)
    # Periodic low-passed noise bed (FFT synthesis keeps the loop seamless).
    freqs = np.fft.rfftfreq(n, 1.0 / SR)
    spectrum_mag = 1.0 / (1.0 + (freqs / 170.0) ** 2.4)
    spectrum_mag[freqs < 25.0] = 0.0
    channels = []
    common = rng.uniform(0, 2 * np.pi, freqs.shape[0])
    for _ in range(2):
        phases = common + 0.5 * rng.normal(0.0, 1.0, freqs.shape[0])
        bed = np.fft.irfft(spectrum_mag * np.exp(1j * phases), n=n)
        channels.append(bed / (np.std(bed) + 1e-9))
    stereo = np.column_stack(channels) * 0.030
    t = np.arange(n) / SR
    # Soft warm airy hiss with two slow cycles across the loop.
    hiss_mag = np.exp(-((freqs - 1400.0) / 1300.0) ** 2)
    for ch in range(2):
        phase = rng.uniform(0, 2 * np.pi, freqs.shape[0])
        hiss = np.fft.irfft(hiss_mag * np.exp(1j * phase), n=n)
        hiss = hiss / (np.std(hiss) + 1e-9)
        breathe = 0.55 + 0.25 * np.sin(2 * np.pi * 2 * t / DURATION + ch * 0.8)
        stereo[:, ch] += hiss * 0.018 * breathe

    # Crackles: short filtered pops with circular tails; clustered like embers.
    crackle_count = 86
    for index in range(crackle_count):
        start_sec = rng.uniform(0.0, DURATION)
        length = int(SR * rng.uniform(0.018, 0.075))
        tt = np.arange(length) / SR
        decay = rng.uniform(0.010, 0.030)
        freq = rng.uniform(420.0, 2300.0)
        pop = (
            rng.normal(0.0, 1.0, length) * np.exp(-tt / decay)
            + 0.55 * np.sin(2 * np.pi * freq * tt) * np.exp(-tt / (decay * 1.7))
        ) * np.minimum(1.0, tt / 0.0015)
        pop *= rng.uniform(0.035, 0.105)
        pan = rng.uniform(0.28, 0.72)
        mono = pop * (1.0 - 0.35 * abs(pan - 0.5))
        start = int(start_sec * SR)
        idx = (start + np.arange(length)) % n
        stereo[idx, 0] += mono * np.sqrt(1.0 - pan)
        stereo[idx, 1] += mono * np.sqrt(pan)

    stereo *= 0.16 / (np.sqrt(np.mean(stereo ** 2)) + 1e-9)
    # Gentle soft-knee keeps crackles from making the bed inaudibly quiet.
    stereo = np.tanh(stereo / 0.55) * 0.5
    return normalize(stereo, -5.0)


def generate_tick_tock() -> np.ndarray:
    n = int(SR * DURATION)
    buf = np.zeros((n, 2), dtype=np.float64)
    rng = np.random.default_rng(4107)

    def click(freq: float, tau: float, length: float, pan: float, gain: float) -> np.ndarray:
        count = int(SR * length)
        t = np.arange(count) / SR
        env = np.exp(-t / tau)
        body = (
            np.sin(2 * np.pi * freq * t)
            + 0.36 * np.sin(2 * np.pi * freq * 2.45 * t) * np.exp(-t / (tau * 0.55))
            + 0.14 * np.sin(2 * np.pi * freq * 4.1 * t) * np.exp(-t / (tau * 0.3))
        )
        transient = rng.normal(0, 1, count) * np.exp(-t / 0.0025) * 0.16
        sig = (body * env + transient) * np.minimum(1.0, t / 0.0015)
        mono = np.column_stack([sig * np.sqrt(1 - pan), sig * np.sqrt(pan)])
        return mono * gain

    for second in range(int(DURATION)):
        is_tick = second % 2 == 0
        sig = click(
            freq=1020.0 if is_tick else 760.0,
            tau=0.016 if is_tick else 0.021,
            length=0.14,
            pan=0.46 if is_tick else 0.54,
            gain=0.38 if is_tick else 0.42,
        )
        add_wrapped(buf, second * SR, sig[:, 0] + sig[:, 1], pan=0.5, gain=1.0)
    return normalize(buf, -2.0)


def generate_white_noise() -> np.ndarray:
    rng = np.random.default_rng(8912)
    n = int(SR * DURATION)
    freqs = np.fft.rfftfreq(n, 1.0 / SR)
    # Gentle pink-ish tilt, high-passed to remove rumble and rolled off above
    # 5 kHz for a soft hiss; FFT synthesis keeps the loop exactly periodic.
    rolloff = 1.0 / (1.0 + (freqs / 5200.0) ** 4)
    highpass = (freqs ** 2) / (freqs ** 2 + 90.0 ** 2)
    tilt = 1.0 / np.sqrt(np.maximum(freqs, 80.0))
    magnitude = tilt * highpass * rolloff
    channels = []
    common = rng.uniform(0, 2 * np.pi, freqs.shape[0])
    for ch in range(2):
        # A shared uniform phase with a small per-channel perturbation keeps
        # the loop centred while giving the two channels slightly different
        # noise (phase remains uniform around the circle, so no click seam).
        phases = common + 0.65 * rng.normal(0.0, 1.0, freqs.shape[0])
        spectrum = magnitude * np.exp(1j * phases)
        spectrum[0] = 0.0
        signal = np.fft.irfft(spectrum, n=n)
        channels.append(signal / np.std(signal))
    stereo = np.column_stack(channels)
    # Slow breathing LFO that completes two full cycles over the loop.
    t = np.arange(n) / SR
    lfo = 0.92 + 0.08 * np.sin(2 * np.pi * 2 * t / DURATION)
    stereo = stereo * lfo[:, None]
    # Target RMS about -20 dBFS; normalize() then guards peak.
    stereo *= 0.10 / np.sqrt(np.mean(stereo ** 2))
    return normalize(stereo, -6.0)


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    encode_ogg(generate_music(), "soundscape_music.ogg", "64k")
    encode_ogg(generate_embers(), "soundscape_embers.ogg", "56k")
    encode_ogg(generate_tick_tock(), "soundscape_tick_tock.ogg", "48k")
    encode_ogg(generate_white_noise(), "soundscape_white_noise.ogg", "56k")


if __name__ == "__main__":
    main()
