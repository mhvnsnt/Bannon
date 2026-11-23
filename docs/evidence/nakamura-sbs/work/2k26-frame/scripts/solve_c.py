#!/usr/bin/env python3
"""Solve the per-joint frame offset C between clip quats and .mcd local quats.

Model candidates (C = constant per-joint rotation, r(t) = true .mcd local):
  conj:  clip = C * r * C^-1   (change of joint-frame basis)
  left:  clip = C * r
  right: clip = r * C
At hold frames r(t) ~= rest_local (small pose deviation), so the true
(model, C) makes angle(clip, model(rest)) small. C is searched over the 24
proper rotations of the cube (frame differences between skeletons are
axis permutations) + identity is included in that set.

Also prints .mcd rest eulers (axis-angle) and hold-frame static-ness.
"""
import sys, math, json, itertools
sys.path.insert(0, '/home/hatch/workspace/bannon-2k26-models/tools')
import numpy as np
from mcd import MCD

MCD_PATH = '/home/hatch/workspace/bannon-2k26-models/mcd-pull/samples/cm_punk_baseModel.mcd'
DEC = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode'

def qmul(a, b):
    ax, ay, az, aw = a; bx, by, bz, bw = b
    return np.array([aw*bx + ax*bw + ay*bz - az*by,
                     aw*by - ax*bz + ay*bw + az*bx,
                     aw*bz + ax*by - ay*bx + az*bw,
                     aw*bw - ax*bx - ay*by - az*bz])

def qinv(q):
    return np.array([-q[0], -q[1], -q[2], q[3]])

def qangle(a, b):
    return math.degrees(2 * math.acos(min(1.0, abs(float(np.dot(a, b))))))

def euler_q(rx, ry, rz):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    return qmul(qz, qmul(qy, qx))  # Rz*Ry*Rx (verified Part A)

def axis_angle(q):
    q = np.array(q, dtype=float)
    w = np.clip(q[3], -1, 1)
    ang = 2 * math.acos(abs(w))
    s = math.sqrt(max(0.0, 1 - w*w))
    if s < 1e-6: return np.array([1.0, 0, 0]), 0.0
    ax = q[:3] / s
    if w < 0: ax = -ax
    return ax, math.degrees(ang)

def cube_rots():
    """24 proper rotations of the cube as (name, quat)."""
    rots = []
    for perm in itertools.permutations([0, 1, 2]):
        for signs in itertools.product([1, -1], repeat=3):
            M = np.zeros((3, 3))
            for i, p in enumerate(perm):
                M[i, p] = signs[i]
            if round(np.linalg.det(M)) != 1: continue
            # matrix -> quat
            t = np.trace(M)
            if t > 0:
                s = math.sqrt(t + 1) * 2
                q = np.array([(M[2, 1] - M[1, 2]) / s, (M[0, 2] - M[2, 0]) / s,
                              (M[1, 0] - M[0, 1]) / s, 0.25 * s])
            elif M[0, 0] > M[1, 1] and M[0, 0] > M[2, 2]:
                s = math.sqrt(1 + M[0, 0] - M[1, 1] - M[2, 2]) * 2
                q = np.array([0.25 * s, (M[0, 1] + M[1, 0]) / s,
                              (M[0, 2] + M[2, 0]) / s, (M[2, 1] - M[1, 2]) / s])
            elif M[1, 1] > M[2, 2]:
                s = math.sqrt(1 + M[1, 1] - M[0, 0] - M[2, 2]) * 2
                q = np.array([(M[0, 1] + M[1, 0]) / s, 0.25 * s,
                              (M[1, 2] + M[2, 1]) / s, (M[0, 2] - M[2, 0]) / s])
            else:
                s = math.sqrt(1 + M[2, 2] - M[0, 0] - M[1, 1]) * 2
                q = np.array([(M[0, 2] + M[2, 0]) / s, (M[1, 2] + M[2, 1]) / s,
                              0.25 * s, (M[1, 0] - M[0, 1]) / s])
            q = q / np.linalg.norm(q)
            ax, ang = axis_angle(q)
            if ang < 0.5:
                name = 'I'
            else:
                axn = 'XYZ'[int(np.argmax(np.abs(ax)))]
                sgn = '+' if ax[int(np.argmax(np.abs(ax)))] > 0 else '-'
                name = f'{axn}{sgn}{ang:.0f}'
            rots.append((name, q))
    # dedupe by name (keep first)
    seen, out = set(), []
    for n, q in rots:
        if n not in seen:
            seen.add(n); out.append((n, q))
    return out

CUBE = cube_rots()
print(f"cube rotations: {len(CUBE)}: {[n for n, _ in CUBE]}")

m = MCD(MCD_PATH)
BONES = {b['name']: b for b in m.bones}
REST = {n: euler_q(*BONES[n]['rot']) for n in BONES}

CHAIN = ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
         'J_Clavicle_L', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
         'J_Clavicle_R', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
         'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
         'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R']

print("\n=== .mcd rest rotations (Rz*Ry*Rx), axis-angle ===")
for n in CHAIN:
    ax, ang = axis_angle(REST[n])
    e = BONES[n]['rot']
    print(f"  {n:14s} euler=({e[0]:+.3f},{e[1]:+.3f},{e[2]:+.3f}) axis={np.round(ax,2).tolist()} angle={ang:6.1f}deg  pos={np.round(BONES[n]['pos'],1).tolist()}")

# hold frames: rec559 + rec445, all frames (check static-ness first)
HOLDS = [('m33025_kinshasa-1_rec559.json', None), ('m33025_kinshasa-1_rec445.json', None)]
clips = {}
for fname, _ in HOLDS:
    rec = json.load(open(f'{DEC}/output/records/{fname}'))
    clips[fname] = {t['name']: t for t in rec['tracks']}
    n = rec['frames']
    # static-ness: max rot-vec range per track
    mx = 0
    for t in rec['tracks']:
        rv = np.array(t['rot'])
        mx = max(mx, float(np.max(rv.max(0) - rv.min(0))))
    print(f"\n{fname}: {n} frames, max per-track rot-vec range = {mx:.4f} rad ({'STATIC' if mx < 0.05 else 'MOVING'})")

print("\n=== per-joint best (model, C): mean angle(clip, model(rest)) over hold frames ===")
print("    (identity baseline = angle(clip, rest); winner should be << baseline if a frame offset exists)")
results = {}
for name in CHAIN:
    if name not in BONES: continue
    # gather clip quats across hold frames
    qs = []
    for fname in clips:
        t = clips[fname].get(name)
        if t is None: continue
        for f in range(0, len(t['quat']), 5):  # sample every 5th frame
            qs.append(np.array(t['quat'][f], dtype=float))
    if not qs: continue
    rest = REST[name]
    scored = []
    for model in ['conj', 'left', 'right']:
        for cname, C in CUBE:
            if model == 'conj': pred = qmul(C, qmul(rest, qinv(C)))
            elif model == 'left': pred = qmul(C, rest)
            else: pred = qmul(rest, C)
            angs = [qangle(q, pred) for q in qs]
            scored.append((float(np.mean(angs)), model, cname))
    scored.sort()
    base = float(np.mean([qangle(q, rest) for q in qs]))
    best, second = scored[0], scored[1]
    results[name] = {'baseline_I': round(base, 1), 'best': [round(best[0], 1), best[1], best[2]],
                     'second': [round(second[0], 1), second[1], second[2]]}
    flag = '  << OFFSET' if best[0] < base - 15 else ''
    print(f"  {name:14s} baseline(I)={base:6.1f}  best={best[1]:5s} {best[2]:>6s} {best[0]:6.1f}  2nd={second[1]:5s} {second[2]:>6s} {second[0]:6.1f}{flag}")

json.dump(results, open('/home/hatch/workspace/nakamura-side-by-side/work/2k26-frame/output/c_solve.json', 'w'), indent=2)
print('\nwrote output/c_solve.json')
