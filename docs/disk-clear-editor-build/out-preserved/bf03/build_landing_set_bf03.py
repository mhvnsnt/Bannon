#!/usr/bin/env python3
"""Build the bf03 follow-up landing set for the AnimIT K26 PR (PR #231).

Lands ALL 45 decoded clips for the 11 easy-moves motions (powerbombs,
suplexes, clotheslines, chop) pulled by pull-animit-bf03.sh — these are
the headline moves, only 45 clips, so no sampling: everything lands.

Reads the 7 decode manifests (out/decoded-bf03-*/), rounds floats
(t: 4 decimals, q: 6 decimals — same as build_landing_set.py), and:
  - writes landing/assets/moves/2k26/clips-animit/<clip_hash>.json
  - MERGES new entries into landing/.../clips-manifest.json (52 -> 97)
  - MERGES new stats into landing/.../decode-report.json (124 -> 169)
"""
import json, os

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, 'landing', 'assets', 'moves', '2k26', 'clips-animit')
os.makedirs(OUT, exist_ok=True)

# motion -> {name, source file, archive} (names from verify-motion-ids-animit.js)
META = {
    50005: ('Powerbomb 3', 'MotionArea_50000_50369.clips', 'bakedfile03'),
    50079: ('Powerbomb 9', 'MotionArea_50000_50369.clips', 'bakedfile03'),
    50199: ('Chokeslam 1', 'MotionArea_50000_50369.clips', 'bakedfile03'),
    11753: ('Powerbomb 16', 'MotionArea_11750_11800.clips', 'bakedfile03'),
    11752: ('Suplex 11', 'MotionArea_11750_11800.clips', 'bakedfile03'),
    4022: ('Suplex 8', 'MotionArea_04020_04050.clips', 'bakedfile03'),
    15409: ('German Suplex 7', 'MotionArea_15400_15430.clips', 'bakedfile03'),
    11704: ('Sliding Clothesline 1', 'MotionArea_11700_11750.clips', 'bakedfile03'),
    11706: ('Kneeling Clothesline', 'MotionArea_11700_11750.clips', 'bakedfile03'),
    18152: ('Sliding Clothesline 2', 'MotionArea_18150_18200.clips', 'bakedfile03'),
    4662: ('Reach - Chop', 'MotionArea_04650_05000.clips', 'bakedfile03'),
}

DECODED_DIRS = ['out/decoded-bf03-50000', 'out/decoded-bf03-11750',
                'out/decoded-bf03-04020', 'out/decoded-bf03-15400',
                'out/decoded-bf03-11700', 'out/decoded-bf03-18150',
                'out/decoded-bf03-04650']

# gather all decoded clips in this batch
all_clips = []  # (motion, clip_hash, dir, file, frames, tracks, finite, reduced)
for d in DECODED_DIRS:
    m = json.load(open(os.path.join(WORK, d, 'manifest.json')))
    for c in m['clips']:
        all_clips.append((c['motion_id'], c['clip_hash'], d, c['file'],
                          c['frames'], c['tracks'], c['finite'], c['reduced']))
print(f'batch decoded: {len(all_clips)} clips')
assert len(all_clips) == 45, all_clips
assert all(c[6] for c in all_clips), 'non-finite clip in batch'

def rnd(x, n):
    r = round(x, n)
    return 0.0 if r == 0 else r

manifest_clips = []
total_bytes = 0
for (mid, chash, d, fname, frames, tracks, finite, reduced) in sorted(all_clips, key=lambda c: (c[0], c[1])):
    doc = json.load(open(os.path.join(WORK, d, fname)))
    for b in doc['bones']:
        b['t'] = [[rnd(v, 4) for v in v3] for v3 in b['t']]
        b['q'] = [[rnd(v, 6) for v in v4] for v4 in b['q']]
    name, src_file, archive = META[mid]
    doc['move_name'] = name
    doc['source_file'] = src_file
    doc['source_archive'] = archive
    doc['rounded'] = 't:4dp q:6dp'
    out_path = os.path.join(OUT, chash + '.json')
    assert not os.path.exists(out_path), f'hash collision with first batch: {chash}'
    with open(out_path, 'w') as f:
        json.dump(doc, f, separators=(',', ':'))
    sz = os.path.getsize(out_path)
    total_bytes += sz
    manifest_clips.append({
        'clip_hash': chash, 'motion_id': mid, 'move_name': name,
        'frames': frames, 'fps': 60, 'duration_s': round(frames / 60, 3),
        'tracks': tracks, 'reduced': reduced, 'finite': finite,
        'source_file': src_file, 'source_archive': archive,
        'file': chash + '.json', 'bytes': sz,
    })

# merge into the existing manifest (52 -> 97)
mpath = os.path.join(OUT, 'clips-manifest.json')
manifest = json.load(open(mpath))
assert manifest['clips'] == 52, manifest['clips']
manifest['entries'].extend(manifest_clips)
manifest['entries'].sort(key=lambda e: (e['motion_id'], e['clip_hash']))
manifest['clips'] = len(manifest['entries'])
manifest['total_bytes'] = sum(e['bytes'] for e in manifest['entries'])
with open(mpath, 'w') as f:
    json.dump(manifest, f, indent=1)

# merge into the decode report (124 -> 169)
rpath = os.path.join(OUT, 'decode-report.json')
report = json.load(open(rpath))
assert report['decoded_total'] == 124 and report['landed'] == 52
by_motion = {int(k): v for k, v in report['by_motion'].items()}
for (mid, chash, d, fname, frames, tracks, finite, reduced) in sorted(all_clips):
    by_motion.setdefault(mid, {'clips': 0, 'landed': 0})
    by_motion[mid]['clips'] += 1
    by_motion[mid]['landed'] += 1
    report['clips'].append({'clip_hash': chash, 'motion_id': mid, 'frames': frames,
                            'tracks': tracks, 'finite': finite, 'reduced': reduced,
                            'landed': True})
report['clips'].sort(key=lambda c: (c['motion_id'], c['clip_hash']))
report['by_motion'] = {str(k): v for k, v in sorted(by_motion.items())}
report['decoded_total'] = len(report['clips'])
report['landed'] = sum(1 for c in report['clips'] if c['landed'])
with open(rpath, 'w') as f:
    json.dump(report, f, indent=1)

print(f'landed {len(manifest_clips)} new clips, {total_bytes/1e6:.1f} MB this batch')
print(f'manifest now: {manifest["clips"]} clips, {manifest["total_bytes"]/1e6:.1f} MB total')
print(f'report now: decoded_total={report["decoded_total"]}, landed={report["landed"]}')
print('by motion (this batch):')
for mid in sorted(META):
    v = [c for c in all_clips if c[0] == mid]
    fr = sorted(c[4] for c in v)
    tr = sorted(set(c[5] for c in v))
    print(f'  {mid} {META[mid][0]}: {len(v)} clips, frames {fr[0]}-{fr[-1]}, tracks {tr}')
