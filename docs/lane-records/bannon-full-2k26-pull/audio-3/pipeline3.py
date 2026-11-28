#!/usr/bin/env python3
"""Lane (d3) VM-side pipeline: fg-03 .pck -> features -> picked .ogg clips.

Runs ON the Oracle VM (local workspace is over quota — only the final small
.ogg clips + JSON come back). Two subcommands:

  pipeline2.py analyze <pack.pck>... [--pckdir DIR] [--work DIR]
      Extract each .pck (AKPK + embedded .bnk media), decode every .wem to
      a temp WAV (vgmstream for Wwise Vorbis 0xFFFF, opusww2ogg+ffmpeg for
      Wwise Opus 0x3041), compute features, write features-<pack>.json.
      .wem files are KEPT under work/ until the pick step converts them
      (a batch's .wem total is ~ the .pck total, a few hundred MB).

  pipeline2.py pick [--work DIR] [--out DIR] [--features DIR]
      Read all features-*.json, pick clips by role rules, convert picks to
      normalized .ogg under out/ + write clips-manifest-v2.json (NEW rows
      only; merged with the v1 manifest at land time).

  pipeline2.py clean [--work DIR]
      Delete extracted .wem dirs (keeps .pck staging + features + out/).

Requires: python3 + numpy, ffmpeg, vgmstream-cli (./vgmstream-cli),
pck_extract.py, bnk_extract_media.py, opusww2ogg.py, analyze.py (same dir).
"""
import glob
import json
import math
import os
import shutil
import struct
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

import numpy as np  # noqa: E402

from analyze import classify as analyze_classify  # noqa: E402
from opusww2ogg import convert as opus_convert  # noqa: E402
from pck_extract import parse_pck, codec_of  # noqa: E402
from bnk_extract_media import extract_media  # noqa: E402

VGMC = os.path.join(HERE, 'vgmstream-cli')


def wem_codec(path):
    with open(path, 'rb') as f:
        head = f.read(64)
    c = codec_of(head)
    if 'fmt=0xffff' in c:
        return 'vorbis'
    if 'fmt=0x3041' in c:
        return 'opus'
    return 'other:' + c


def decode_wem(wem_path, wav_path, tmpdir):
    """Decode one .wem to a .wav. Returns True on success."""
    codec = wem_codec(wem_path)
    if codec == 'opus':
        opus = os.path.join(tmpdir, 'x.opus')
        try:
            opus_convert(wem_path, opus)
        except Exception as e:
            print(f'  DEMUX-FAIL {os.path.basename(wem_path)}: {e}')
            return False
        r = subprocess.run(['ffmpeg', '-hide_banner', '-loglevel', 'error', '-y',
                            '-i', opus, wav_path], capture_output=True, text=True)
        return r.returncode == 0 and os.path.exists(wav_path)
    # Vorbis (and anything else): vgmstream first, ffmpeg as fallback
    r = subprocess.run([VGMC, '-o', wav_path, wem_path],
                       stdout=subprocess.DEVNULL, stderr=subprocess.PIPE)
    if r.returncode == 0 and os.path.exists(wav_path) and os.path.getsize(wav_path) > 0:
        return True
    r2 = subprocess.run(['ffmpeg', '-hide_banner', '-loglevel', 'error', '-y',
                         '-i', wem_path, wav_path], capture_output=True, text=True)
    return r2.returncode == 0 and os.path.exists(wav_path)


def features(wav_path):
    import wave
    w = wave.open(wav_path, 'rb')
    nch, sw, sr, n = w.getnchannels(), w.getsampwidth(), w.getframerate(), w.getnframes()
    raw = w.readframes(n)
    w.close()
    if sw == 2:
        s = np.frombuffer(raw, dtype='<i2').astype(np.float32) / 32768.0
    elif sw == 4:
        s = np.frombuffer(raw, dtype='<i4').astype(np.float32) / 2147483648.0
    else:
        return None
    if nch > 1:
        s = s.reshape(-1, nch).mean(axis=1)
    if n == 0:
        return {'duration': 0}
    dur = n / sr
    peak = float(np.max(np.abs(s))) or 1e-9
    rms = float(np.sqrt(np.mean(s ** 2)))
    crest = 20 * math.log10(peak / (rms or 1e-9))
    above = np.argmax(np.abs(s) >= 0.9 * peak)
    attack = float(above / sr)
    win = max(1, int(sr * 0.1))
    nw = n // win
    wins = np.sqrt(np.mean(s[:nw * win].reshape(nw, win) ** 2, axis=1)) if nw else np.array([rms])
    k = max(1, len(wins) // 10)
    first = float(wins[:k].mean())
    mid = wins[len(wins) // 3:2 * len(wins) // 3] if len(wins) >= 3 else wins
    mid_rms = float(mid.mean())
    last = float(wins[-k:].mean())
    sustain = mid_rms / (first or 1e-9)
    decay = last / (float(wins.max()) or 1e-9)
    # spectral centroid + flatness on a mid slice (200Hz-8kHz)
    mid0 = n // 2
    sl = s[mid0:mid0 + sr] if n - mid0 >= sr else s
    if len(sl) > 1024:
        spec = np.abs(np.fft.rfft(sl * np.hanning(len(sl)))) + 1e-9
        freqs = np.fft.rfftfreq(len(sl), 1 / sr)
        m = (freqs >= 200) & (freqs <= 8000)
        spec_b, f_b = spec[m], freqs[m]
        centroid = float((f_b * spec_b).sum() / spec_b.sum())
        flatness = float(np.exp(np.mean(np.log(spec_b))) / np.mean(spec_b))
    else:
        centroid, flatness = 0.0, 1.0
    f = {'duration': round(dur, 3), 'channels': nch, 'sr': sr,
         'peak': round(peak, 4), 'rms': round(rms, 4),
         'crest_db': round(float(crest), 1), 'attack_s': round(attack, 3),
         'sustain': round(float(sustain), 2), 'decay': round(float(decay), 2),
         'centroid_hz': round(centroid, 0), 'flatness': round(flatness, 3)}
    f['class'] = analyze_classify(f)
    return f


def cmd_analyze(packs, pckdir, work):
    os.makedirs(work, exist_ok=True)
    for pack in packs:
        pck_path = os.path.join(pckdir, pack)
        stem = os.path.splitext(pack)[0]
        dest = os.path.join(work, stem)
        print(f'=== {pack} ===')
        info = parse_pck(pck_path)
        data = info.pop('_data')
        print(f"  banks={len(info['banks'])} sounds={len(info['sounds'])} "
              f"externals={len(info['externals'])} langs={info['langs']}")
        for group in ('banks', 'sounds', 'externals'):
            for e in info[group]:
                blob = data[e['offset']:e['offset'] + e['size']]
                sub = os.path.join(dest, e['lang']) if e['lang'] else dest
                os.makedirs(sub, exist_ok=True)
                with open(os.path.join(sub, f"{e['id']}.{e['ext']}"), 'wb') as fh:
                    fh.write(blob)
        # embedded .bnk media (complete files only — stub filter inside)
        bnk_files = glob.glob(os.path.join(dest, '**', '*.bnk'), recursive=True)
        n_embed = 0
        for b in bnk_files:
            n_embed += len(extract_media(b, os.path.join(dest, 'bnk-media')))
        print(f'  extracted -> {dest} (+{n_embed} embedded wem)')
        json.dump(info, open(os.path.join(work, f'inventory-{stem}.json'), 'w'), indent=1)
        # decode + analyze every .wem (one temp WAV at a time)
        wems = sorted(glob.glob(os.path.join(dest, '**', '*.wem'), recursive=True))
        print(f'  decoding {len(wems)} .wem ...')
        feats = {}
        failed = []
        with tempfile.TemporaryDirectory(dir='/tmp') as td:
            for i, wem in enumerate(wems):
                rel = os.path.relpath(wem, dest)
                wav = os.path.join(td, 'x.wav')
                if os.path.exists(wav):
                    os.remove(wav)
                if not decode_wem(wem, wav, td):
                    failed.append(rel)
                    continue
                try:
                    f = features(wav)
                except Exception as e:
                    failed.append(rel + f' (analyze: {e})')
                    continue
                if f is None:
                    failed.append(rel + ' (bad wav)')
                    continue
                f['wem'] = rel
                f['wem_bytes'] = os.path.getsize(wem)
                f['pack'] = pack
                f['codec'] = wem_codec(wem)
                feats[rel] = f
                if (i + 1) % 100 == 0:
                    print(f'    ... {i + 1}/{len(wems)}')
        json.dump(feats, open(os.path.join(work, f'features-{stem}.json'), 'w'), indent=1)
        from collections import Counter
        print(f'  analyzed {len(feats)} files, {len(failed)} failed -> features-{stem}.json')
        print(' ', Counter(v['class'] for v in feats.values()))
        for fl in failed[:10]:
            print('   FAIL', fl)
    return 0


# ---------------- pick rules ----------------
# (role, clip prefix, max count, selector) — selectors take (rel, feat) -> score or None
def _chant_bed(rel, f):
    # Chants are rhythmic crowd shouts, NOT steady-state murmur: crest runs
    # 15-21 dB (the v1 bed rule crest<12 matched ZERO of 252 long chants).
    # Long + sustained + audible is the right bed test for chants.
    if f['duration'] >= 8 and f['crest_db'] < 22 and f['sustain'] > 0.8 and f['rms'] > 0.05:
        return f['rms'] * min(f['duration'], 40)
    return None


def _chant_pop(rel, f):
    if 1.5 <= f['duration'] <= 10 and f['attack_s'] < 0.5 and f['rms'] > 0.05:
        return f['rms']
    return None


def _comm(rel, f):
    # commentary stinger: voice-length, mono preferred, audible
    if 1.0 <= f['duration'] <= 8 and f['rms'] > 0.03 and f['crest_db'] > 6:
        return f['rms'] * (1.0 if f['channels'] == 1 else 0.7)
    return None


def _vo(rel, f):
    if 0.5 <= f['duration'] <= 5 and f['rms'] > 0.03:
        return f['rms']
    return None


def _theme(rel, f):
    if 30 <= f['duration'] <= 240 and f['channels'] == 2 and 0.08 <= f['rms'] <= 0.35 \
            and 0.05 <= f['flatness'] <= 0.6 and f['sustain'] > 0.5:
        return f['rms']
    return None


def _bell(rel, f):
    # real bell: tonal (flatness < 0.25), 1-6 s, slow decay, mid centroid
    if 1 <= f['duration'] <= 6 and f['flatness'] < 0.25 and f['decay'] > 0.15 \
            and 500 <= f['centroid_hz'] <= 5000:
        return -f['flatness']  # lowest flatness wins
    return None


def _hit(rel, f):
    if f['duration'] < 1.2 and f['crest_db'] > 10 and f['attack_s'] < 0.08 and f['rms'] > 0.05:
        return f['rms']
    return None


def _pop(rel, f):
    if 1.5 <= f['duration'] <= 8 and f['attack_s'] < 0.4 and f['rms'] > 0.08:
        return f['rms']
    return None


# pack -> roles to pull from it (pack stem prefix match)
# d3 packs: lines_3/music_6/music_4 (v5 wave), music_7/music_8 +
# game_mode_1/3-8 (v6 wave), lines_ps_1/lines_tses (v7 wave).
PACK_ROLES = [
    ('lines_3', [('comm', 'comm', 8, _comm, 'rms', 0.16)]),
    ('music_6', [('theme', 'theme_2k26', 5, _theme, 'rms', 0.14)]),
    ('music_4', [('theme', 'theme_2k26', 5, _theme, 'rms', 0.14)]),
    ('music_7', [('theme', 'theme_2k26', 5, _theme, 'rms', 0.14)]),
    ('music_8', [('theme', 'theme_2k26', 5, _theme, 'rms', 0.14)]),
    ('game_mode_1', [('bell', 'bell', 1, _bell, 'peak', 0.89),
                     ('hit', 'hit_heavy', 2, _hit, 'peak', 0.89),
                     ('pop', 'pop', 1, _pop, 'rms', 0.18)]),
    ('game_mode_3', [('bell', 'bell', 1, _bell, 'peak', 0.89),
                     ('hit', 'hit_heavy', 1, _hit, 'peak', 0.89)]),
    ('game_mode_4', [('bell', 'bell', 1, _bell, 'peak', 0.89),
                     ('hit', 'hit_heavy', 1, _hit, 'peak', 0.89)]),
    ('game_mode_5', [('bell', 'bell', 1, _bell, 'peak', 0.89),
                     ('hit', 'hit_heavy', 1, _hit, 'peak', 0.89)]),
    ('game_mode_6', [('bell', 'bell', 1, _bell, 'peak', 0.89),
                     ('hit', 'hit_heavy', 1, _hit, 'peak', 0.89)]),
    ('game_mode_7', [('bell', 'bell', 1, _bell, 'peak', 0.89),
                     ('hit', 'hit_heavy', 1, _hit, 'peak', 0.89)]),
    ('game_mode_8', [('bell', 'bell', 1, _bell, 'peak', 0.89),
                     ('hit', 'hit_heavy', 1, _hit, 'peak', 0.89)]),
    ('lines_ps_1', [('comm', 'comm', 8, _comm, 'rms', 0.16)]),
    ('lines_tses', [('comm', 'comm', 8, _comm, 'rms', 0.16)]),
]

# numbering continues from v4 (d2): comm 1-28, themes 01-20, vo 1-6,
# chant_bed 1-3, chant_pop 1-2, bell 1, pop 1/2/4, hit_heavy 1-3.
# NOTE: cmd_pick defaults to these; pass --counters explicitly per wave
# anyway so a re-run never restarts numbering.
START_NUM = {'theme_2k26': 21, 'hit_heavy': 4, 'pop': 5, 'comm': 29,
             'vo': 7, 'chant_bed': 4, 'chant_pop': 3, 'bell': 2}


def cmd_pick(work, out, only_packs=None, counters=None, manifest_name='clips-manifest-v5.json',
             only_roles=None):
    os.makedirs(out, exist_ok=True)
    feat_files = sorted(glob.glob(os.path.join(work, 'features-*.json')))
    all_feats = {}
    for ff in feat_files:
        all_feats.update(json.load(open(ff)))
    print(f'{len(all_feats)} analyzed files across {len(feat_files)} packs')
    manifest = []
    counters = dict(counters) if counters else dict(START_NUM)
    seen_triples = set()  # (duration, rms, centroid) — the chants pack ships
    # the same audio twice under two wem IDs; never pick both copies.
    for stem, roles in PACK_ROLES:
        if only_packs is not None and stem not in only_packs:
            continue
        # EXACT pack match (a stem prefix would collide: lines_ts vs lines_tsms)
        pack_feats = {r: f for r, f in all_feats.items()
                      if f['pack'] == stem + '.pck'}
        if not pack_feats:
            continue
        for role, prefix, maxn, sel, mode, target in roles:
            if only_roles is not None and role not in only_roles:
                continue
            scored = []
            for rel, f in pack_feats.items():
                s = sel(rel, f)
                if s is not None:
                    scored.append((s, rel, f))
            scored.sort(key=lambda t: -t[0])
            # dedupe identical audio shipped under two wem IDs (before truncation)
            deduped = []
            for s, rel, f in scored:
                triple = (f['duration'], f['rms'], f['centroid_hz'])
                if triple in seen_triples:
                    continue
                seen_triples.add(triple)
                deduped.append((s, rel, f))
            scored = deduped
            # diversity for commentary: spread across durations
            if role == 'comm' and len(scored) > maxn:
                scored.sort(key=lambda t: t[2]['duration'])
                step = len(scored) / maxn
                scored = [scored[min(len(scored) - 1, int(i * step))] for i in range(maxn)]
            else:
                scored = scored[:maxn]
            for s, rel, f in scored:
                n = counters.get(prefix, 1)
                counters[prefix] = n + 1
                if prefix == 'theme_2k26':
                    clip_id = f'{prefix}_{n:02d}'
                elif prefix in ('hit_heavy', 'pop'):
                    clip_id = f'{prefix}_{n}'
                else:
                    clip_id = f'{prefix}_{n}'
                wem_path = os.path.join(work, os.path.splitext(f['pack'])[0], rel)
                if not os.path.exists(wem_path):
                    print(f'  SKIP {clip_id}: wem gone ({rel})')
                    continue
                base = f['rms'] if mode == 'rms' else f['peak']
                gain = target / base if base > 0 else 1.0
                dst = os.path.join(out, clip_id + '.ogg')
                with tempfile.TemporaryDirectory(dir='/tmp') as td:
                    wav = os.path.join(td, 'x.wav')
                    if not decode_wem(wem_path, wav, td):
                        print(f'  FAIL decode {clip_id} ({rel})')
                        continue
                    r = subprocess.run(['ffmpeg', '-hide_banner', '-loglevel', 'error', '-y',
                                        '-i', wav, '-af', f'volume={gain:.4f}',
                                        '-c:a', 'libvorbis', '-q:a', '4', dst],
                                       capture_output=True, text=True)
                if r.returncode != 0:
                    print(f'  FAIL convert {clip_id}: {r.stderr[:200]}')
                    continue
                size = os.path.getsize(dst)
                wem_id = os.path.splitext(os.path.basename(rel))[0]
                manifest.append({'clip': clip_id, 'file': f'assets/audio/2k26/{clip_id}.ogg',
                                 'bytes': size, 'wem_id': wem_id,
                                 'source': f"fg-03 sound/{f['pack']} (Wwise .wem, {f['codec']})",
                                 'duration_s': f['duration'], 'channels': f['channels'],
                                 'role': role, 'gain_applied': round(gain, 4),
                                 'src_rms': f['rms'], 'src_peak': f['peak'],
                                 'src_crest_db': f['crest_db']})
                print(f'  {clip_id}: wem {wem_id} {f["duration"]}s {role} '
                      f'-> {size} B gain={gain:.3f}')
    json.dump(manifest, open(os.path.join(out, manifest_name), 'w'), indent=1)
    total = sum(m['bytes'] for m in manifest)
    from collections import Counter
    print(f'{len(manifest)} new clips, total {total / 1e6:.2f} MB: '
          f'{dict(Counter(m["role"] for m in manifest))}')
    return 0


def cmd_clean(work):
    n = 0
    for d in glob.glob(os.path.join(work, '*')):
        if os.path.isdir(d):
            shutil.rmtree(d)
            n += 1
    print(f'removed {n} extracted dirs under {work} (features/inventory/out kept)')
    return 0


def main(argv):
    if not argv:
        print(__doc__)
        return 2
    cmd = argv[0]
    rest = argv[1:]
    work = os.path.join(HERE, 'work')
    out = os.path.join(HERE, 'out')
    pckdir = '/data/2k/extracted/2k26/sound'
    packs = []
    only_packs = None
    counters = None
    only_roles = None
    manifest_name = 'clips-manifest-v5.json'
    i = 0
    while i < len(rest):
        a = rest[i]
        if a == '--work':
            work = rest[i + 1]; i += 2
        elif a == '--out':
            out = rest[i + 1]; i += 2
        elif a == '--pckdir':
            pckdir = rest[i + 1]; i += 2
        elif a == '--only-packs':
            only_packs = set(rest[i + 1].split(',')); i += 2
        elif a == '--only-roles':
            only_roles = set(rest[i + 1].split(',')); i += 2
        elif a == '--counters':
            counters = json.loads(rest[i + 1]); i += 2
        elif a == '--manifest':
            manifest_name = rest[i + 1]; i += 2
        else:
            packs.append(a); i += 1
    if cmd == 'analyze':
        return cmd_analyze(packs, pckdir, work)
    if cmd == 'pick':
        return cmd_pick(work, out, only_packs, counters, manifest_name, only_roles)
    if cmd == 'clean':
        return cmd_clean(work)
    print(__doc__)
    return 2


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
