#!/usr/bin/env python3
"""Writes core/src/main/res/raw/page_flip.wav, the reader's page-turn sound.

The sound is synthesised here from filtered noise, so it carries no third-party
licence. It is two layers: the swish of paper moving, and the soft flap of the
page landing. Change the numbers below and run again to tune it.
"""
import array
import math
import pathlib
import random
import sys
import wave

RATE = 22050
SECONDS = 0.38
PEAK = 0.70  # about -3 dBFS; the app's volume setting scales it down from here
SEED = 7  # the same file every run

SWISH_BAND = (1100.0, 6500.0)
SWISH_RISE = 0.070
SWISH_FALL = 0.075  # time constant of the decay after the rise
RUSTLE_STEP = 0.006  # how often the paper's loudness flutters
FLAP_AT = 0.215
FLAP_BAND = (180.0, 1400.0)
FLAP_FALL = 0.028
FLAP_LEVEL = 0.9
EDGE_FADE = 0.006


def low_pass(samples, cutoff):
    keep = math.exp(-2.0 * math.pi * cutoff / RATE)
    out, held = [], 0.0
    for value in samples:
        held = (1.0 - keep) * value + keep * held
        out.append(held)
    return out


def band_pass(samples, band):
    low, high = band
    for _ in range(2):  # twice, for a steeper edge
        samples = [value - slow for value, slow in zip(samples, low_pass(samples, low))]
        samples = low_pass(samples, high)
    return samples


def swish_level(at):
    if at < SWISH_RISE:
        return math.sin(0.5 * math.pi * at / SWISH_RISE) ** 2
    return math.exp(-(at - SWISH_RISE) / SWISH_FALL)


def flap_level(at):
    if at < FLAP_AT:
        return 0.0
    since = at - FLAP_AT
    return min(since / 0.004, 1.0) * math.exp(-since / FLAP_FALL)


def synthesise():
    noise = random.Random(SEED)
    count = int(RATE * SECONDS)
    step = int(RATE * RUSTLE_STEP)
    flutter = [noise.uniform(0.35, 1.0) for _ in range(count // step + 2)]
    swish = band_pass([noise.uniform(-1.0, 1.0) for _ in range(count)], SWISH_BAND)
    flap = band_pass([noise.uniform(-1.0, 1.0) for _ in range(count)], FLAP_BAND)
    mixed = []
    for i in range(count):
        at = i / RATE
        part = (i % step) / step
        rustle = flutter[i // step] * (1.0 - part) + flutter[i // step + 1] * part
        edge = min(1.0, at / EDGE_FADE, (SECONDS - at) / EDGE_FADE)
        mixed.append(edge * (swish[i] * swish_level(at) * rustle + FLAP_LEVEL * flap[i] * flap_level(at)))
    loudest = max(abs(value) for value in mixed)
    return array.array("h", (round(value / loudest * PEAK * 32767) for value in mixed))


def main():
    target = pathlib.Path(__file__).resolve().parents[2] / "core/src/main/res/raw/page_flip.wav"
    samples = synthesise()
    if sys.byteorder == "big":
        samples.byteswap()
    with wave.open(str(target), "wb") as out:
        out.setnchannels(1)
        out.setsampwidth(2)
        out.setframerate(RATE)
        out.writeframes(samples.tobytes())
    print(f"{target.name}: {len(samples) / RATE:.2f} s, {target.stat().st_size} bytes")


if __name__ == "__main__":
    main()
