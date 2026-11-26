#!/usr/bin/env python3
"""Sintetiza los efectos de la motosierra (rev.ogg y hit.ogg) sin usar audios de terceros."""
import os, subprocess, tempfile
import numpy as np
from scipy.io import wavfile
from scipy.signal import butter, lfilter

SR = 44100
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/slendytubbies/sounds/voice/chainsaw')
rng = np.random.default_rng(42)

def band(x, lo, hi):
    b, a = butter(2, [lo / (SR / 2), hi / (SR / 2)], btype='band'); return lfilter(b, a, x)
def lowp(x, f):
    b, a = butter(2, f / (SR / 2)); return lfilter(b, a, x)
def env(n, att, rel):
    e = np.ones(n); a, r = int(att * SR), int(rel * SR)
    e[:a] = np.linspace(0, 1, a); e[-r:] = np.linspace(1, 0, r); return e
def engine(t, f0, pulse):
    ph = 2 * np.pi * np.cumsum(f0) / SR
    s = sum(np.sin(k * ph) / k for k in range(1, 14))          # armonicos: sonido de motor de 2 tiempos
    return s * (1 + 0.7 * np.sin(2 * np.pi * pulse * t))        # pulsos del motor
def norm(x, peak=0.85): return x / (np.max(np.abs(x)) + 1e-9) * peak

def rev():
    n = int(0.45 * SR); t = np.arange(n) / SR
    f0 = 68 + 14 * np.sin(2 * np.pi * 5 * t)                    # el motor sube y baja
    x = engine(t, f0, 31) * 0.6 + band(rng.normal(size=n), 1800, 5500) * 0.25 * (1 + np.sin(2 * np.pi * 62 * t))
    return norm(x * env(n, 0.03, 0.08))

def hit():
    n = int(0.55 * SR); t = np.arange(n) / SR
    f0 = 105 + 25 * np.sin(2 * np.pi * 7 * t)
    tear = band(rng.normal(size=n), 400, 3500) * (0.6 + 0.4 * np.sin(2 * np.pi * 90 * t)) * np.exp(-t * 3.0)   # desgarro
    thump = np.sin(2 * np.pi * 70 * t) * np.exp(-t * 18) * 2.2                                              # golpe grave
    x = engine(t, f0, 40) * 0.45 + tear * 0.9 + thump + lowp(rng.normal(size=n), 900) * 0.4 * np.exp(-t * 6)
    return norm(x * env(n, 0.005, 0.12))

for name, fn in (('rev', rev), ('hit', hit)):
    with tempfile.TemporaryDirectory() as d:
        w = os.path.join(d, name + '.wav'); wavfile.write(w, SR, (fn() * 32767).astype(np.int16))
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', w, '-ac', '1', '-ar', str(SR), '-c:a', 'libvorbis', '-q:a', '5',
                        os.path.join(OUT, name + '.ogg')], check=True)
    print('ok', name)
