#!/usr/bin/env python3
"""Build the landed clip set for the AnimIT K26 PR.

Selects a verified sample set from the decoded clips (out/decoded-*/),
rounds floats (t: 4 decimals, q: 6 decimals — quat-norm drift <= ~1e-6,
measured 6.3e-7 worst case), and writes:
  landing/assets/moves/2k26/clips-animit/<clip_hash>.json   (one per clip)
  landing/assets/moves/2k26/clips-animit/clips-manifest.json
  landing/assets/moves/2k26/clips-animit/decode-report.json (ALL decoded clips' stats)

Selection (deterministic, documented in docs/2K26-CLIPS-ANIMIT.md):
  - motions with <= 6 clips: all variants
  - motion 40 (54 clips): 6 spread across the frame-count range
  - motions 130/132/133: one full same-length pair (likely attacker/receiver)
    + 2 singles
  - motion 825 (16 clips): all (small clips)
  - entrance 8407: body clip only (the 1361-frame 64-track clip)
"""
import json, os, shutil

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, 'landing', 'assets', 'moves', '2k26', 'clips-animit')
os.makedirs(OUT, exist_ok=True)

# motion -> {name, source file, archive}
META = {
    23: ('Ground Reversal - ? (motion 23)', 'MotionArea_00023_00028.clips', 'bakedfile01'),
    24: ('Ground Attack Reversal - Head', 'MotionArea_00023_00028.clips', 'bakedfile01'),
    25: ('Ground Reversal - ? (motion 25)', 'MotionArea_00023_00028.clips', 'bakedfile01'),
    26: ('Ground Reversal - ? (motion 26)', 'MotionArea_00023_00028.clips', 'bakedfile01'),
    27: ('Ground Reversal - ? (motion 27)', 'MotionArea_00023_00028.clips', 'bakedfile01'),
    40: ('Punch reversal (Hogan / Keith Lee / Trent Seven)', 'MotionArea_00028_00154.clips', 'bakedfile01'),
    54: ('Running Forearm vs Apron', 'MotionArea_00028_00154.clips', 'bakedfile01'),
    130: ('Supine Upper Breaker - Kick to Head', 'MotionArea_00028_00154.clips', 'bakedfile01'),
    132: ('Corner Front Breaker - Right Elbow to Head', 'MotionArea_00028_00154.clips', 'bakedfile01'),
    133: ('Rear Kneeling Breaker - Back Elbow to Gut', 'MotionArea_00028_00154.clips', 'bakedfile01'),
    825: ('Kick Reversal - Holding Foot', 'MotionArea_00760_00975.clips', 'bakedfile03'),
    1294: ('Double Chokeslam 2', 'MotionArea_01000_01300.clips', 'bakedfile03'),
    50378: ('Chokeslam 2', 'MotionArea_50375_50990.clips', 'bakedfile03'),
    50552: ('Chokeslam 4', 'MotionArea_50375_50990.clips', 'bakedfile03'),
    65535: ('Entrance 8407 body (CaeAdvanced 1008407)', '1008407.clips', 'bakedfile03'),
}

DECODED_DIRS = ['out/decoded-motionarea', 'out/decoded-1008407', 'out/decoded-00028',
                'out/decoded-00028b', 'out/decoded-00760', 'out/decoded-01000', 'out/decoded-50375']

# gather all decoded clips
all_clips = []  # (motion, clip_hash, dir, file, frames, tracks)
for d in DECODED_DIRS:
    m = json.load(open(os.path.join(WORK, d, 'manifest.json')))
    for c in m['clips']:
        all_clips.append((c['motion_id'], c['clip_hash'], d, c['file'], c['frames'], c['tracks'], c['finite'], c['reduced']))

by_motion = {}
for c in all_clips:
    by_motion.setdefault(c[0], []).append(c)

def pick_pair_plus_singles(clips, pair_frames):
    """One full same-length pair + 2 singles (different frame counts)."""
    by_frames = {}
    for c in clips:
        by_frames.setdefault(c[4], []).append(c)
    picked = list(by_frames[pair_frames])
    rest = [c for c in clips if c[4] != pair_frames]
    rest.sort(key=lambda c: c[4])
    picked.append(rest[0])
    picked.append(rest[-1])
    return picked

selected = []
# small motions: all
for mid in (23, 24, 25, 26, 27, 54, 1294, 50378, 50552):
    selected.extend(by_motion[mid])
# motion 40: 6 spread by frame count
m40 = sorted(by_motion[40], key=lambda c: c[4])
idx = [0, 10, 21, 32, 43, len(m40) - 1]
selected.extend(m40[i] for i in idx)
# 130/132/133: pair + 2 singles
selected.extend(pick_pair_plus_singles(by_motion[130], 382))
selected.extend(pick_pair_plus_singles(by_motion[132], 364))
selected.extend(pick_pair_plus_singles(by_motion[133], 331))
# 825: all 16
selected.extend(by_motion[825])
# entrance: body clip only (64 tracks, 1361 frames)
body = [c for c in by_motion[65535] if c[5] == 64]
assert len(body) == 1, body
selected.extend(body)

print(f'selected {len(selected)} clips of {len(all_clips)} decoded')

def rnd(x, n):
    r = round(x, n)
    return 0.0 if r == 0 else r

manifest_clips = []
total_bytes = 0
for (mid, chash, d, fname, frames, tracks, finite, reduced) in sorted(selected, key=lambda c: (c[0], c[1])):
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

manifest = {
    'format': 'bannon-2k26-decoded-clips v1 (AnimIT ClipBridge JSON shape, floats rounded t:4dp q:6dp)',
    'decoder': 'isMrSUL/AnimIT K26 ClipDecoder (MIT) @ 0fb2c28, via tools/2k26-clips-animit/K26Decode',
    'game': 'WWE 2K26 v1.06',
    'conventions': '60 fps; +X left, -Y up, -Z forward, centimetres; rotations are absolute local quaternions [w,x,y,z]; translations are offsets from the rest local translation',
    'clips': len(manifest_clips),
    'total_bytes': total_bytes,
    'entries': manifest_clips,
}
with open(os.path.join(OUT, 'clips-manifest.json'), 'w') as f:
    json.dump(manifest, f, indent=1)

# full decode report (all 124, landed or not)
report = {
    'decoded_total': len(all_clips),
    'landed': len(manifest_clips),
    'by_motion': {str(mid): {'clips': len(v), 'landed': sum(1 for c in v if c in selected)}
                  for mid, v in sorted(by_motion.items())},
    'clips': [{'clip_hash': c[1], 'motion_id': c[0], 'frames': c[4], 'tracks': c[5],
               'finite': c[6], 'reduced': c[7], 'landed': c in selected} for c in sorted(all_clips)],
}
with open(os.path.join(OUT, 'decode-report.json'), 'w') as f:
    json.dump(report, f, indent=1)

print(f'landed {len(manifest_clips)} clips, {total_bytes/1e6:.1f} MB total')
print('by motion:', {str(k): sum(1 for c in selected if c[0] == k) for k in sorted(by_motion)})
