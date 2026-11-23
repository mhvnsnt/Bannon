#!/usr/bin/env python3
"""Per-record hips-type discriminator + validation of per-record fixes.

Neutral hips candidates (clip quat at upright standing):
  Type A: X(-90)*rest = [0.5,-0.5,0.5,0.5]
  Type B: X(+90)*rest = [0.5,-0.5,-0.5,-0.5]  (180 deg from A as rotations)
Discriminator: median angular distance of clip_hips(t) to each candidate
over ALL frames + per-frame vote fractions. Candidates are antipodal, so
the vote should be near-unanimous for a real record.
Fix: Type A -> local = X(+90)*clip ; Type B -> local = X(-90)*clip.
All other joints: identity (legs/spine/chest measured C=I in both types).
Then validate all records with per-record fixes.
"""
import sys, math, json, glob
sys.path.insert(0, '/home/hatch/workspace/bannon-2k26-models/tools')
import numpy as np
from mcd import MCD

MCD_PATH = '/home/hatch/workspace/bannon-2k26-models/mcd-pull/samples/cm_punk_baseModel.mcd'
DEC = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode'
FRAME = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-frame'

def qmul(a, b):
    ax, ay, az, aw = a; bx, by, bz, bw = b
    return np.array([aw*bx + ax*bw + ay*bz - az*by,
                     aw*by - ax*bz + ay*bw + az*bx,
                     aw*bz + ax*by - ay*bx + az*bw,
                     aw*bw - ax*bx - ay*by - az*bz])
def qrot(q, v):
    x, y, z, w = q
    t = 2.0 * np.cross([x, y, z], v)
    return v + w * t + np.cross([x, y, z], t)
def qinv(q): return np.array([-q[0], -q[1], -q[2], q[3]])
def qangle(a, b):
    return math.degrees(2 * math.acos(min(1.0, abs(float(np.dot(a, b))))))
def euler_q(rx, ry, rz):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    return qmul(qz, qmul(qy, qx))
def axq(axis, deg):
    a = np.array(axis, dtype=float); a /= np.linalg.norm(a)
    r = math.radians(deg) / 2
    return np.array([a[0]*math.sin(r), a[1]*math.sin(r), a[2]*math.sin(r), math.cos(r)])

m = MCD(MCD_PATH)
BONES = {b['name']: b for b in m.bones}
PARENT = {b['name']: (m.bones[b['parent']]['name'] if b['parent'] >= 0 else None) for b in m.bones}
REST_Q = {n: euler_q(*BONES[n]['rot']) for n in BONES}
REST_T = {n: np.array(BONES[n]['pos'], dtype=float) for n in BONES}
CHAIN = ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
         'J_Clavicle_L', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
         'J_Clavicle_R', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
         'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
         'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R']

REST_HIPS = REST_Q['J_Hips']
CAND_A = qmul(axq([1,0,0], -90), REST_HIPS)   # Type A neutral
CAND_B = qmul(axq([1,0,0], 90), REST_HIPS)    # Type B neutral
print(f"candidates {180 - qangle(CAND_A, CAND_B):.0f}deg apart (antipodal = 180)")

TYPES = {}
print("\n=== per-record hips-type discrimination (all frames) ===")
for path in sorted(glob.glob(f'{DEC}/output/records/*.json')):
    rec = json.load(open(path))
    clip = {t['name']: t for t in rec['tracks']}
    qs = [np.array(q) for q in clip['J_Hips']['quat']]
    dA = [qangle(q, CAND_A) for q in qs]
    dB = [qangle(q, CAND_B) for q in qs]
    medA, medB = float(np.median(dA)), float(np.median(dB))
    voteA = float(np.mean([a < b for a, b in zip(dA, dB)]))
    typ = 'A' if medA < medB else 'B'
    TYPES[f"m{rec['motionId']} rec{rec['recordIndex']}"] = typ
    flag = '' if abs(medA - medB) > 20 else '  <-- CLOSE, unreliable'
    print(f"  m{rec['motionId']} rec{rec['recordIndex']:4d} type {typ}  medA={medA:5.1f} medB={medB:5.1f} voteA={voteA:.2f}{flag}")
json.dump(TYPES, open(f'{FRAME}/output/hips_types.json', 'w'), indent=2)

# ---- validate with per-record hips fixes, identity elsewhere ----
XP90 = axq([1,0,0], 90)
XM90 = axq([1,0,0], -90)
def fk(rec, frame, typ):
    clip = rec['clip']
    wpos, wrot = {}, {}
    for name in ['J_Root'] + [n for n in CHAIN if n != 'J_Root']:
        p = PARENT[name]
        pw = wpos[p] if p in wpos else np.zeros(3)
        pr = wrot[p] if p in wrot else np.array([0, 0, 0, 1.0])
        if name in clip and name in ('J_Hips', 'J_Root'):
            cp = np.array(clip[name]['pos'][frame], dtype=float)
            t = np.array([cp[0], -cp[1], -cp[2]])
        else:
            t = REST_T[name]
        if name in clip:
            cq = np.array(clip[name]['quat'][frame], dtype=float)
            if name == 'J_Hips':
                lq = qmul(XP90, cq) if typ == 'A' else qmul(XM90, cq)
            else:
                lq = cq
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos

print("\n=== validation: per-record hips fix + identity elsewhere ===")
below = 0; total = 0; maxd = 0.0; pitches = []; contacts = []
per_joint_below = {n: 0 for n in CHAIN}
for path in sorted(glob.glob(f'{DEC}/output/records/*.json')):
    rec = json.load(open(path))
    rec['clip'] = {t['name']: t for t in rec['tracks']}
    typ = TYPES[f"m{rec['motionId']} rec{rec['recordIndex']}"]
    n = rec['frames']
    rb = 0; rmax = 0.0; rp, rc = [], []
    for f in range(0, n, 2):
        w = fk(rec, f, typ)
        for jn in CHAIN:
            total += 1
            if w[jn][1] > 5:
                below += 1; rb += 1; per_joint_below[jn] += 1
                maxd = max(maxd, float(w[jn][1])); rmax = max(rmax, float(w[jn][1]))
        if -w['J_Hips'][1] > 85:
            v = w['J_Head'] - w['J_Hips']
            rp.append(math.degrees(math.acos(np.clip(-v[1]/np.linalg.norm(v), -1, 1))))
            rc.append(min(abs(w['J_Foot_L'][1]), abs(w['J_Foot_R'][1])) < 15)
    pitches += rp; contacts += rc
    pm = float(np.mean(rp)) if rp else float('nan')
    cm = float(np.mean(rc)) if rc else float('nan')
    print(f"  m{rec['motionId']} rec{rec['recordIndex']:4d} [{typ}] below={rb:4d} maxd={rmax:6.1f} standPitch={pm:5.1f} contact={cm:.2f}")
print(f"\nTOTAL: below={100*below/total:.2f}% maxd={maxd:.1f}cm | stand pitch mean={np.mean(pitches):.1f} med={np.median(pitches):.1f} | contact={np.mean(contacts):.2f}")
print("per-joint below-floor counts:", {k: v for k, v in sorted(per_joint_below.items(), key=lambda x: -x[1]) if v > 0})
