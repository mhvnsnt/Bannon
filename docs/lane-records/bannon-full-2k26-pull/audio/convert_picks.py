#!/usr/bin/env python3
"""Convert the v1 pick list (decoded .wav) to normalized .ogg for the repo.

Beds/pops: RMS-normalized to tier targets (keeps the quiet->loud crowd
character). Hits: peak-normalized to 0.89 (-1 dBFS, transient-correct).
Output: repo-files/assets/audio/2k26/*.ogg + clips-manifest.json
(source wem id, pack, features, role for every clip).
"""
import json
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.abspath(__file__))
WAV = os.path.join(ROOT, 'wav')
OUT = os.path.join(ROOT, 'repo-files', 'assets', 'audio', '2k26')

# (clip_id, wav_relpath, mode, target) — mode rms|peak
PICKS = [
    # crowd beds (heat tiers) — sustained crowd clips from crowds_1.pck
    ('bed_quiet', 'crowds_1/sfx/1011416557.wav', 'rms', 0.08),
    ('bed_med',   'crowds_1/sfx/492814031.wav',  'rms', 0.13),
    ('bed_loud',  'crowds_1/sfx/153353181.wav',  'rms', 0.19),
    # crowd pops — swell-and-fade reactions from crowds_1.pck
    ('pop_small', 'crowds_1/sfx/28013131.wav',   'rms', 0.14),
    ('pop_med',   'crowds_1/sfx/360943639.wav',  'rms', 0.16),
    ('pop_big',   'crowds_1/sfx/293969023.wav',  'rms', 0.18),
    # hits — impact transients from sfx banks (bank 2188604470 embeds)
    ('hit_light_1', 'bnk-media/2188604470/409591304.wav', 'peak', 0.89),
    ('hit_light_2', 'bnk-media/2188604470/813332980.wav', 'peak', 0.89),
    ('hit_med_1',   'bnk-media/2188604470/328417945.wav', 'peak', 0.89),
    ('hit_med_2',   'bnk-media/2188604470/637512857.wav', 'peak', 0.89),
    ('hit_heavy_1', 'bnk-media/2188604470/114120433.wav', 'peak', 0.89),
    ('hit_heavy_2', 'bnk-media/2188604470/427974390.wav', 'peak', 0.89),
    ('hit_heavy_3', 'bnk-media/2188604470/780918567.wav', 'peak', 0.89),
]

SOURCE_PACK = {
    'crowds_1': 'fg-03 sound/crowds_1.pck (Wwise .wem, Vorbis 48kHz)',
    'bnk-media/2188604470': 'fg-03 sound/sfx.pck bank 2188604470 (embedded .wem)',
}


def main():
    feats = json.load(open(os.path.join(ROOT, 'features.json')))
    os.makedirs(OUT, exist_ok=True)
    manifest = []
    for clip_id, rel, mode, target in PICKS:
        src = os.path.join(WAV, rel)
        if not os.path.exists(src):
            print(f'MISSING {rel} — skipping {clip_id}')
            continue
        f = feats[rel]
        base = f['rms'] if mode == 'rms' else f['peak']
        gain = target / base if base > 0 else 1.0
        dst = os.path.join(OUT, clip_id + '.ogg')
        r = subprocess.run(['ffmpeg', '-hide_banner', '-loglevel', 'error', '-y',
                            '-i', src, '-af', f'volume={gain:.4f}',
                            '-c:a', 'libvorbis', '-q:a', '4', dst],
                           capture_output=True, text=True)
        if r.returncode != 0:
            print(f'FAIL {clip_id}: {r.stderr[:300]}')
            continue
        size = os.path.getsize(dst)
        wem_id = os.path.splitext(os.path.basename(rel))[0]
        pack = 'crowds_1' if rel.startswith('crowds_1') else 'bnk-media/2188604470'
        manifest.append({'clip': clip_id, 'file': f'assets/audio/2k26/{clip_id}.ogg',
                         'bytes': size, 'wem_id': wem_id, 'source': SOURCE_PACK[pack],
                         'duration_s': f['duration'], 'channels': f['channels'],
                         'role': clip_id.split('_')[0] + ('_' + clip_id.split('_')[1]
                                 if '_' in clip_id else ''),
                         'gain_applied': round(gain, 4),
                         'src_rms': f['rms'], 'src_peak': f['peak'],
                         'src_crest_db': f['crest_db']})
        print(f'{clip_id}: {size} B gain={gain:.3f} ({mode} {base:.3f} -> {target})')
    json.dump(manifest, open(os.path.join(OUT, 'clips-manifest.json'), 'w'), indent=1)
    total = sum(m['bytes'] for m in manifest)
    print(f'{len(manifest)} clips, total {total} B ({total / 1e6:.2f} MB)')
    return 0


if __name__ == '__main__':
    sys.exit(main())
