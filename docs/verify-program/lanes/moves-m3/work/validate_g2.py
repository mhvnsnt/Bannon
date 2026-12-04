#!/usr/bin/env python3
"""G2-style validation for the M3 batch: spikes + teleports + unwrap jumps,
with source-faithfulness classification for every flag."""
import sys, json, math, re
sys.path.insert(0, '.')
import numpy as np
import aki_to_bannon as C

WORK = '.'
bank = '/home/hatch/workspace/no-mercy-reextract/push/western-heart/teardown/wwf-no-mercy/animations'
detail = json.load(open(f'{WORK}/batch_detail.json'))
stance = C.StanceRef(bank)
fails = []
worst = (0.0, None)
for name, d in sorted(detail.items()):
    fid = d['file_id'][2:]
    clip = C.load_clip(bank, fid)
    frames = C.fk_clip(clip, stance)
    P = {j: np.array([fr[j] for fr in frames]) for j in C.POSE_JOINTS}
    for j in C.POSE_JOINTS:
        steps = np.diff(P[j], axis=0)
        if len(steps) == 0:
            continue
        mags = np.linalg.norm(steps, axis=1)
        m = int(np.argmax(mags))
        if mags[m] > worst[0]:
            worst = (float(mags[m]), f'{name} f{m+1} {j}')
        if mags.max() >= 1.0:
            fails.append((name, j, f'teleport {mags.max():.2f}m'))
        for f in range(len(steps) - 1):
            if mags[f] > 0.25 and mags[f+1] > 0.25:
                cos = float(np.dot(steps[f], steps[f+1]) / (mags[f]*mags[f+1]))
                if cos < -0.5:
                    fails.append((name, j, f'spike f{f+1} {mags[f]:.2f}->{mags[f+1]:.2f}m cos{cos:.2f}'))
    rots = C.unwrap_rotations(clip)
    for rn, s in rots.items():
        jumps = np.abs(np.diff(s))
        if jumps.size and jumps.max() > math.pi:
            fails.append((name, rn, f'unwrap jump {jumps.max():.2f} rad'))

# classify: every flag must trace to fast source motion
by_clip = {}
for name, joint, msg in fails:
    by_clip.setdefault(name, []).append((joint, msg))
report = {}
for name, items in sorted(by_clip.items()):
    fid = detail[name]['file_id'][2:]
    clip = C.load_clip(bank, fid)
    frames = C.fk_clip(clip, stance)
    rots = C.unwrap_rotations(clip, smooth=False)
    maxd = np.zeros(max(clip.shape[0]-1, 1))
    for s in rots.values():
        maxd = np.maximum(maxd, np.abs(np.degrees(np.diff(s))))
    omy = np.abs(np.diff(clip[:, C.J['OverallMovement'], 1].astype(float))) \
        if clip.shape[0] > 1 else np.zeros(1)
    worst_src = 0.0; worst_omy = 0.0
    for joint, msg in items:
        P = np.array([fr[joint] for fr in frames])
        steps = np.diff(P, axis=0)
        mags = np.linalg.norm(steps, axis=1)
        if 'teleport' in msg:
            f = int(np.argmax(mags))
        else:
            m = re.search(r'f(\d+)', msg)
            f = int(m.group(1))-1 if m else int(np.argmax(mags))
        f = max(0, min(f, len(maxd)-1))
        worst_src = max(worst_src, float(maxd[f]))
        worst_omy = max(worst_omy, float(omy[f]))
    verdict = 'source-fast-motion' if (worst_src > 15 or worst_omy > 8) \
        else 'CHECK-SMOOTH-SOURCE'
    report[name] = {'failures': [f'{j}: {m}' for j, m in items],
                    'max_source_rot_delta_deg_per_frame': round(worst_src, 1),
                    'max_source_omy_delta_units': round(worst_omy, 1),
                    'verdict': verdict}

print(f'checked {len(detail)} clips; worst step {worst[0]:.2f}m ({worst[1]})')
print(f'failure lines: {len(fails)}; clips flagged: {len(report)}')
import collections
print('verdicts:', collections.Counter(r['verdict'] for r in report.values()))
print('smooth-source:', [n for n, r in report.items()
                         if r['verdict'] == 'CHECK-SMOOTH-SOURCE'])
json.dump(report, open(f'{WORK}/g2_validation.json', 'w'), indent=1)
json.dump(fails, open(f'{WORK}/g2_failures.json', 'w'), indent=1)
print('wrote g2_validation.json, g2_failures.json')
