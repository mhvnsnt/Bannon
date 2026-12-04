#!/usr/bin/env python3
"""Feature analysis of decoded .wav files -> features.json + classification.
Numpy-vectorized (the pure-stdlib version was 20+ min for 511 files).

Features: duration, channels, sr, peak, RMS, crest (dB), attack time (to 90%
peak), sustain (mid-third RMS / first-10% RMS), decay (last-10% RMS / peak
window RMS), zero-crossing rate, spectral centroid (rFFT on a mid slice).
Classification (heuristic, content-based — Wwise banks carry no names):
  bed    duration>=4s, crest<10dB, sustain>0.5        (crowd ambience loop)
  pop    duration 1.5-8s, attack<0.4s, RMS high       (crowd cheer/pop)
  hit    duration<1.2s, crest>10dB, attack<0.08s     (strike impact)
  thud   duration 0.3-2s, crest 6-12dB, slow decay    (body slam / mat thud)
  bell   duration 1-6s, crest<12dB, slow decay        (ring bell)
  sting  duration 0.5-4s, else                        (UI / misc one-shot)
  voice  mono, duration 0.3-4s                        (announcer/line fragment)
  long   duration>=15s                                (theme-length music)
Usage: analyze.py [wavdir] [outfile.json]
"""
import json
import os
import sys
import wave
from collections import Counter

import numpy as np

ROOT = os.path.dirname(os.path.abspath(__file__))


def features(path):
    w = wave.open(path, 'rb')
    nch, sw, sr, n = w.getnchannels(), w.getsampwidth(), w.getframerate(), w.getnframes()
    raw = w.readframes(n)
    w.close()
    if sw == 2:
        samples = np.frombuffer(raw, dtype='<i2').astype(np.float32) / 32768.0
    elif sw == 4:
        samples = np.frombuffer(raw, dtype='<i4').astype(np.float32) / 2147483648.0
    else:
        return None
    if nch > 1:
        samples = samples.reshape(-1, nch).mean(axis=1)
    dur = n / sr
    if n == 0:
        return {'duration': 0}
    peak = float(np.max(np.abs(samples))) or 1e-9
    rms = float(np.sqrt(np.mean(samples ** 2)))
    crest = 20 * np.log10(peak / (rms or 1e-9))
    above = np.argmax(np.abs(samples) >= 0.9 * peak)
    attack = float(above / sr) if peak > 0 else dur
    win = max(1, int(sr * 0.1))
    nw = n // win
    wins = np.sqrt(np.mean(samples[:nw * win].reshape(nw, win) ** 2, axis=1)) if nw else np.array([rms])
    k = max(1, len(wins) // 10)
    first = float(wins[:k].mean())
    mid = wins[len(wins) // 3:2 * len(wins) // 3] if len(wins) >= 3 else wins
    mid_rms = float(mid.mean())
    last = float(wins[-k:].mean())
    sustain = mid_rms / (first or 1e-9)
    decay = last / (float(wins.max()) or 1e-9)
    seg = samples[:min(n, sr * 3)]
    zcr = float(np.sum(seg[1:] * seg[:-1] < 0) / max(1, len(seg) / sr))
    # spectral centroid on a 1s mid slice
    mid0 = n // 2
    sl = samples[mid0:mid0 + sr] * np.hanning(min(sr, n - mid0))
    if len(sl) > 1024:
        spec = np.abs(np.fft.rfft(sl))
        freqs = np.fft.rfftfreq(len(sl), 1 / sr)
        centroid = float((freqs * spec).sum() / (spec.sum() or 1e-9))
    else:
        centroid = 0.0
    return {'duration': round(dur, 3), 'channels': nch, 'sr': sr,
            'peak': round(peak, 4), 'rms': round(rms, 4),
            'crest_db': round(float(crest), 1), 'attack_s': round(attack, 3),
            'sustain': round(float(sustain), 2), 'decay': round(float(decay), 2),
            'zcr': round(zcr, 1), 'centroid_hz': round(centroid, 0)}


def classify(f):
    d, c, a, s = f['duration'], f['crest_db'], f['attack_s'], f['sustain']
    if d >= 15:
        return 'long'
    if f['channels'] == 1 and 0.3 <= d <= 4 and f['rms'] > 0.02:
        return 'voice?'
    if d >= 4 and c < 10 and s > 0.5:
        return 'bed'
    if 1.5 <= d <= 8 and a < 0.4 and f['rms'] > 0.05:
        return 'pop'
    if d < 1.2 and c > 10 and a < 0.08:
        return 'hit'
    if 0.3 <= d <= 2 and 6 <= c <= 14 and f['decay'] > 0.15:
        return 'thud'
    if 1 <= d <= 6 and c < 12 and f['decay'] > 0.2:
        return 'bell?'
    return 'sting'


def main():
    wavdir = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, 'wav')
    outpath = sys.argv[2] if len(sys.argv) > 2 else os.path.join(ROOT, 'features.json')
    results = {}
    for dirpath, _, files in os.walk(wavdir):
        for fn in sorted(files):
            if not fn.endswith('.wav'):
                continue
            p = os.path.join(dirpath, fn)
            rel = os.path.relpath(p, wavdir)
            try:
                f = features(p)
            except Exception as e:
                print('ERR', rel, e)
                continue
            if f is None:
                continue
            f['class'] = classify(f)
            results[rel] = f
    json.dump(results, open(outpath, 'w'), indent=1)
    print(f'{len(results)} files analyzed -> {outpath}')
    print(Counter(v['class'] for v in results.values()))


if __name__ == '__main__':
    main()
