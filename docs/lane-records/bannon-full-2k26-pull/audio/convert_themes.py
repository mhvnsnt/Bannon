#!/usr/bin/env python3
"""Pick entrance themes from features-music.json, convert to .ogg, wire in.

Selection: long stereo music (30–240 s), RMS 0.08–0.35, flatness 0.05–0.6
(musical, not noise), sustain > 0.5. Ranked by entrance energy (RMS) with
centroid diversity (heavy / mid / bright) so the pool doesn't sound alike.
Top 10 -> repo-files/assets/audio/2k26/theme_2k26_XX.ogg (Vorbis q3,
RMS-normalized to 0.14), clips-manifest.json extended, and the THEMES
table in the module file patched in place (replaces the placeholder).

Disk-safe: one temp .opus + one temp .wav at a time in /tmp.
"""
import json
import os
import subprocess
import sys
import tempfile

ROOT = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ROOT)
from opusww2ogg import convert as opus_convert  # noqa: E402

OUT = os.path.join(ROOT, 'repo-files', 'assets', 'audio', '2k26')
MODULE = os.path.join(ROOT, 'repo-files', 'src', 'modules', 'BANNON_AUDIO_2K26.js')
N_THEMES = 10
TARGET_RMS = 0.14


def pick_themes(feats):
    cands = []
    for wid, v in feats.items():
        if not (30 <= v['duration'] <= 240):
            continue
        if v['channels'] != 2:
            continue
        if not (0.08 <= v['rms'] <= 0.35):
            continue
        if not (0.05 <= v['flatness'] <= 0.6):
            continue
        if v['sustain'] < 0.5:
            continue
        cands.append((wid, v))
    # diversity: split into centroid bands, take the loudest from each in rotation
    bands = {'heavy': [], 'mid': [], 'bright': []}
    for wid, v in cands:
        c = v['centroid_hz']
        bands['heavy' if c < 1200 else 'bright' if c > 2200 else 'mid'].append((wid, v))
    for b in bands.values():
        b.sort(key=lambda kv: -kv[1]['rms'])
    picks = []
    order = ['heavy', 'mid', 'bright', 'mid', 'heavy', 'bright', 'mid', 'heavy', 'mid', 'bright']
    idx = {'heavy': 0, 'mid': 0, 'bright': 0}
    for band in order:
        if len(picks) >= N_THEMES:
            break
        lst = bands[band]
        if idx[band] < len(lst):
            picks.append(lst[idx[band]])
            idx[band] += 1
    # fill from any band if a band ran dry
    if len(picks) < N_THEMES:
        all_sorted = sorted(cands, key=lambda kv: -kv[1]['rms'])
        for kv in all_sorted:
            if len(picks) >= N_THEMES:
                break
            if kv not in picks:
                picks.append(kv)
    return picks


def wem_path(wid, pack):
    sub = 'music_1' if pack == 'music_1.pck' else 'music_2'
    return os.path.join(ROOT, 'extracted', sub, sub, 'sfx', wid + '.wem')


def main():
    feats = json.load(open(os.path.join(ROOT, 'features-music.json')))
    picks = pick_themes(feats)
    print(f'{len(feats)} music files analyzed, {len(picks)} themes picked')
    os.makedirs(OUT, exist_ok=True)
    manifest_path = os.path.join(OUT, 'clips-manifest.json')
    manifest = json.load(open(manifest_path))
    # drop any previous theme rows (idempotent re-run)
    manifest = [m for m in manifest if not m['clip'].startswith('theme_')]
    theme_rows = []
    for i, (wid, v) in enumerate(picks, 1):
        clip_id = f'theme_2k26_{i:02d}'
        src = wem_path(wid, v['pack'])
        dst = os.path.join(OUT, clip_id + '.ogg')
        gain = TARGET_RMS / v['rms']
        with tempfile.TemporaryDirectory(dir='/tmp') as td:
            opus = os.path.join(td, wid + '.opus')
            opus_convert(src, opus)
            r = subprocess.run(['ffmpeg', '-hide_banner', '-loglevel', 'error', '-y',
                                '-i', opus, '-af', f'volume={gain:.4f}',
                                '-c:a', 'libvorbis', '-q:a', '3', dst],
                               capture_output=True, text=True)
        if r.returncode != 0:
            print(f'FAIL {clip_id}: {r.stderr[:200]}')
            continue
        size = os.path.getsize(dst)
        manifest.append({'clip': clip_id, 'file': f'assets/audio/2k26/{clip_id}.ogg',
                         'bytes': size, 'wem_id': wid,
                         'source': f"fg-03 sound/{v['pack']} (Wwise Opus .wem, 48kHz)",
                         'duration_s': v['duration'], 'channels': v['channels'],
                         'role': 'theme', 'gain_applied': round(gain, 4),
                         'src_rms': v['rms'], 'src_peak': v['peak'],
                         'src_crest_db': v['crest_db']})
        theme_rows.append(
            f"    {{ id: '2k26_theme_{i:02d}', name: '2K26 Entrance Theme {i:02d} (wem {wid})', "
            f"url: A + '{clip_id}.ogg', artist: 'WWE 2K26', assign: [] }},")
        print(f'{clip_id}: wem {wid} {v["duration"]}s cent={v["centroid_hz"]} rms={v["rms"]} '
              f'-> {size} B gain={gain:.3f}')
    json.dump(manifest, open(manifest_path, 'w'), indent=1)
    total = sum(m['bytes'] for m in manifest)
    print(f'manifest: {len(manifest)} clips, total {total / 1e6:.2f} MB')

    # patch the module's THEMES table
    mod = open(MODULE, encoding='utf-8').read()
    placeholder = '    /* THEME ROWS — added by the music probe (batch 3) */'
    assert placeholder in mod, 'THEME ROWS placeholder not found in module'
    mod = mod.replace(placeholder, '\n'.join(theme_rows))
    mod = mod.replace('themes pending music probe', f'{len(theme_rows)} 2K26 themes')
    open(MODULE, 'w', encoding='utf-8').write(mod)
    print(f'module patched: {len(theme_rows)} theme rows')
    return 0


if __name__ == '__main__':
    sys.exit(main())
