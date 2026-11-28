#!/usr/bin/env python3
"""Streaming decode + feature analysis for the 85 music .wem files.

Disk-safe: decodes ONE .wem at a time to a temp WAV in /tmp, computes
features with numpy, deletes the temp WAV immediately. Never holds more
than one decoded file (~35 MB max). Output: features-music.json.
"""
import glob
import json
import os
import subprocess
import sys
import tempfile
import wave

import numpy as np

ROOT = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ROOT)
from opusww2ogg import convert as opus_convert  # noqa: E402


def features(wav_path):
    w = wave.open(wav_path, 'rb')
    nch, sw, sr, n = w.getnchannels(), w.getsampwidth(), w.getframerate(), w.getnframes()
    raw = w.readframes(n)
    w.close()
    s = np.frombuffer(raw, dtype='<i2').astype(np.float32) / 32768.0
    if nch > 1:
        s = s.reshape(-1, nch).mean(axis=1)
    dur = n / sr
    rms = float(np.sqrt(np.mean(s ** 2)))
    peak = float(np.max(np.abs(s))) if len(s) else 0.0
    crest = float(20 * np.log10(peak / rms)) if rms > 0 else 99.0
    # attack: time to first exceed 50% of peak
    idx = np.argmax(np.abs(s) > 0.5 * peak) if peak > 0 else 0
    attack = float(idx / sr)
    # decay: RMS of last 10% / RMS of first 10%
    k = max(1, len(s) // 10)
    first = float(np.sqrt(np.mean(s[:k] ** 2))) or 1e-9
    last = float(np.sqrt(np.mean(s[-k:] ** 2)))
    decay = last / first
    # sustain: RMS of middle 50% / RMS of first 10%
    mid = s[len(s) // 4: 3 * len(s) // 4]
    sustain = float(np.sqrt(np.mean(mid ** 2))) / first
    # spectral centroid + flatness on a mid slice (200Hz-8kHz)
    sl = s[len(s) // 2: len(s) // 2 + sr] if len(s) > sr else s
    spec = np.abs(np.fft.rfft(sl * np.hanning(len(sl)))) + 1e-9
    freqs = np.fft.rfftfreq(len(sl), 1 / sr)
    m = (freqs >= 200) & (freqs <= 8000)
    spec_b, f_b = spec[m], freqs[m]
    centroid = float(np.sum(f_b * spec_b) / np.sum(spec_b))
    flatness = float(np.exp(np.mean(np.log(spec_b))) / np.mean(spec_b))
    return {'duration': round(dur, 2), 'channels': nch, 'sr': sr,
            'rms': round(rms, 4), 'peak': round(peak, 4),
            'crest_db': round(crest, 1), 'attack_s': round(attack, 3),
            'decay': round(decay, 3), 'sustain': round(sustain, 3),
            'centroid_hz': round(centroid), 'flatness': round(flatness, 3)}


def main():
    files = sorted(glob.glob(os.path.join(ROOT, 'extracted/music_1/music_1/sfx/*.wem')) +
                   glob.glob(os.path.join(ROOT, 'extracted/music_2/music_2/sfx/*.wem')))
    print(f'{len(files)} music .wem files')
    out = {}
    failed = []
    for i, f in enumerate(files):
        wid = os.path.basename(f)[:-4]
        with tempfile.TemporaryDirectory(dir='/tmp') as td:
            wav = os.path.join(td, wid + '.wav')
            opus = os.path.join(td, wid + '.opus')
            try:
                opus_convert(f, opus)
            except Exception as e:
                failed.append(wid)
                print(f'[{i + 1}/{len(files)}] {wid} DEMUX-FAIL {e}')
                continue
            r = subprocess.run(['ffmpeg', '-hide_banner', '-loglevel', 'error', '-y',
                                '-i', opus, wav], capture_output=True, text=True)
            if r.returncode != 0 or not os.path.exists(wav):
                failed.append(wid)
                print(f'[{i + 1}/{len(files)}] {wid} DECODE-FAIL')
                continue
            try:
                out[wid] = features(wav)
                out[wid]['wem_bytes'] = os.path.getsize(f)
                out[wid]['pack'] = 'music_1.pck' if 'music_1' in f else 'music_2.pck'
            except Exception as e:
                failed.append(wid)
                print(f'[{i + 1}/{len(files)}] {wid} ANALYZE-FAIL {e}')
        if (i + 1) % 20 == 0:
            print(f'  ... {i + 1}/{len(files)} done')
    json.dump(out, open(os.path.join(ROOT, 'features-music.json'), 'w'), indent=1)
    print(f'analyzed {len(out)} files, {len(failed)} failed: {failed}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
