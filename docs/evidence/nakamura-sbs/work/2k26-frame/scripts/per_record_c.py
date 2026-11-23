#!/usr/bin/env python3
"""Decisive per-record C computation: C_J = clip_J * rest_J^-1 at standing
frames (where pose ~= rest, so clip ~= C * rest under the left model).
For each record x joint, find the nearest cube rotation to C and report
the residual. If C clusters cleanly per record (or per family), the frame
offset is per-record-family, not per-skeleton.
"""
import sys, math, json, glob, itertools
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
def axis_angle(q):
    q = np.array(q, dtype=float); w = np.clip(q[3], -1, 1)
    ang = 2 * math.acos(abs(w)); s = math.sqrt(max(0.0, 1 - w*w))
    if s < 1e-6: return np.array([1.0, 0, 0]), 0.0
    ax = q[:3] / s
    if w < 0: ax = -ax
    return ax, math.degrees(ang)

def cube_rots():
    cands = [('I', axq([1,0,0], 0))]
    for ax, nm in [([1,0,0],'X'), ([0,1,0],'Y'), ([0,0,1],'Z')]:
        for d in (90, -90, 180):
            cands.append((f'{nm}{d:+d}', axq(ax, d)))
    for diag in ([1,1,1], [1,1,-1], [1,-1,1], [-1,1,1]):
        for d in (120, -120):
            cands.append((f'D{diag}{d:+d}', axq(diag, d)))
    for edge in ([1,1,0], [1,-1,0], [1,0,1], [1,0,-1], [0,1,1], [0,1,-1]):
        cands.append((f'E{edge}180', axq(edge, 180)))
    out = []
    for n, q in cands:
        if not any(abs(float(np.dot(q, q2))) > 0.9999 for _, q2 in out):
            out.append((n, q))
    return out
CUBE = cube_rots()

m = MCD(MCD_PATH)
BONES = {b['name']: b for b in m.bones}
REST_Q = {n: euler_q(*BONES[n]['rot']) for n in BONES}

JOINTS = ['J_Hips', 'J_Leg_L', 'J_Leg_R', 'J_Spine1', 'J_Chest']
FAM = {}
rg = json.load(open(f'{DEC}/output/role-guesses.json'))
for r in rg['records']:
    FAM[(r['motion'], r['recordIndex'])] = (r['family'], r['guess']['role'], r['guess']['phase'])

print("Per-record nearest cube C (left model), from standing frames (hipsY>85).")
print("resid = angle(C_record, nearest cube). Small resid + consistent C = solved.")
for path in sorted(glob.glob(f'{DEC}/output/records/*.json')):
    rec = json.load(open(path))
    clip = {t['name']: t for t in rec['tracks']}
    n = rec['frames']
    stand = [f for f in range(n) if clip['J_Hips']['pos'][f][1] > 85]
    if len(stand) < 3:
        print(f"m{rec['motionId']} rec{rec['recordIndex']:4d} {FAM.get((rec['motionId'], rec['recordIndex']), ('?','?','?'))}: only {len(stand)} standing frames, skip")
        continue
    # sample up to 8 standing frames spread out
    idx = sorted(set(stand[::max(1, len(stand)//8)][:8]))
    line = [f"m{rec['motionId']} rec{rec['recordIndex']:4d} {FAM.get((rec['motionId'], rec['recordIndex']))} n={len(stand)}"]
    for j in JOINTS:
        # C per frame, then nearest cube by median residual
        Cs = [qmul(np.array(clip[j]['quat'][f]), qinv(REST_Q[j])) for f in idx]
        best = None
        for cname, C in CUBE:
            res = [qangle(c, C) for c in Cs]
            med = float(np.median(res))
            if best is None or med < best[0]:
                best = (med, cname)
        # also report the raw C axis-angle at the first standing frame
        ax, ang = axis_angle(Cs[0])
        line.append(f"{j[2:]}:{best[1]}(med{best[0]:.0f})")
    print(' | '.join(line))
