#!/usr/bin/env python3
"""Greedy per-joint frame-offset solve by FK plausibility.

Model: clip = C_J * r_J (left-mult) per joint => local_mcd = C_J^-1 * clip.
Also tests conj/right for completeness. C_J searched over the 24 proper
cube rotations (axis permutations). Calibration: the two static holds
rec559 (standing, hips 93.3) + rec445 (kneel/crouch, hips 71.7).
Scoring is per-group so unfixed children don't pollute a parent's score:
  hips/spine: torso pitch from vertical + head height above hips
  legs: foot near floor + knee between + no joints below floor
  arms: wrists above floor + no below-floor
Global score (floor violations + feet + torso) used for refinement passes.
"""
import sys, math, json
sys.path.insert(0, '/home/hatch/workspace/bannon-2k26-models/tools')
import numpy as np
from mcd import MCD

MCD_PATH = '/home/hatch/workspace/bannon-2k26-models/mcd-pull/samples/cm_punk_baseModel.mcd'
DEC = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode'
OUT = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-frame/output'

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
def euler_q(rx, ry, rz):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    return qmul(qz, qmul(qy, qx))
def axq(axis, deg):
    a = np.array(axis, dtype=float); a /= np.linalg.norm(a)
    r = math.radians(deg) / 2
    return np.array([a[0]*math.sin(r), a[1]*math.sin(r), a[2]*math.sin(r), math.cos(r)])

def cube_rots():
    """All 24 proper rotations of the cube, deduped by quat."""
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
assert len(CUBE) == 24, len(CUBE)
print(f"cube rotations: {len(CUBE)}")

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

def apply_fix(cq, fix):
    if fix is None: return cq
    model, C = fix
    if model == 'left': return qmul(qinv(C), cq)
    if model == 'right': return qmul(cq, qinv(C))
    return qmul(qinv(C), qmul(cq, C))  # conj

def fk(rec, frame, fixes):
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
            lq = apply_fix(np.array(clip[name]['quat'][frame], dtype=float), fixes.get(name))
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos

def load(fname):
    rec = json.load(open(f'{DEC}/output/records/{fname}'))
    rec['clip'] = {t['name']: t for t in rec['tracks']}
    return rec

CAL = [(load('m33025_kinshasa-1_rec559.json'), [0, 15, 30]),
       (load('m33025_kinshasa-1_rec445.json'), [0, 15, 30])]

def torso_score(w):
    """0 = perfect upright torso. Y-down: up is -y."""
    hips, head = w['J_Hips'], w['J_Head']
    v = head - hips
    L = np.linalg.norm(v)
    pitch = math.degrees(math.acos(np.clip(-v[1]/L, -1, 1)))  # from vertical
    # head should be ~69cm above hips (torso length) when upright
    return pitch + 0.5 * abs((-v[1]) - 69.0)

def leg_score(w, side):
    fl, fr = w[f'J_Foot_{side}'], w[f'J_Knee_{side}']
    hips = w['J_Hips']
    s = 0.0
    s += min(abs(fl[1]), 60)          # foot near floor (cap: kneeling foot may tuck)
    s += max(0.0, fl[1] - 5) * 3      # foot below floor: bad
    s += max(0.0, fr[1] - 5) * 3      # knee below floor: bad
    s += max(0.0, -fr[1] - (-hips[1] + 5))  # knee above hips: bad (unless high kick)
    return s

def floor_score(w):
    return sum(max(0.0, w[n][1] - 5) for n in CHAIN) * 2.0

def global_score(fixes):
    tot = 0.0
    for rec, frames in CAL:
        for f in frames:
            w = fk(rec, f, fixes)
            tot += torso_score(w) + leg_score(w, 'L') + leg_score(w, 'R') + floor_score(w)
    return tot

def group_score(fixes, group):
    tot = 0.0
    for rec, frames in CAL:
        for f in frames:
            w = fk(rec, f, fixes)
            if group == 'torso': tot += torso_score(w) + floor_score(w)
            elif group == 'legL': tot += leg_score(w, 'L') + floor_score(w)
            elif group == 'legR': tot += leg_score(w, 'R') + floor_score(w)
            elif group == 'arm': tot += floor_score(w) + max(0.0, w['J_Wrist_L'][1]-5)*3 + max(0.0, w['J_Wrist_R'][1]-5)*3
    return tot

GROUPS = {'J_Hips': 'torso', 'J_Spine1': 'torso', 'J_Spine2': 'torso', 'J_Chest': 'torso',
          'J_Neck': 'torso', 'J_Head': 'torso',
          'J_Leg_L': 'legL', 'J_Knee_L': 'legL', 'J_Foot_L': 'legL', 'J_Toe_L': 'legL',
          'J_Leg_R': 'legR', 'J_Knee_R': 'legR', 'J_Foot_R': 'legR', 'J_Toe_R': 'legR',
          'J_Clavicle_L': 'arm', 'J_Shoulder_L': 'arm', 'J_Elbow_L': 'arm', 'J_Wrist_L': 'arm',
          'J_Clavicle_R': 'arm', 'J_Shoulder_R': 'arm', 'J_Elbow_R': 'arm', 'J_Wrist_R': 'arm'}
ORDER = ['J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
         'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
         'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R',
         'J_Clavicle_L', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
         'J_Clavicle_R', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R']

fixes = {}
print(f"\nbaseline global score (no fixes): {global_score(fixes):.1f}")
print("\n=== greedy pass (group scores) ===")
for name in ORDER:
    g = GROUPS[name]
    base = group_score(fixes, g)
    cands = [(group_score({**fixes, name: (model, C)}, g), model, cname)
             for model in ['left', 'conj', 'right'] for cname, C in CUBE]
    cands.sort(key=lambda x: x[0])
    best, second = cands[0], cands[1]
    # identity candidate = ('left', I) is in the list; take best only if it beats no-fix
    if best[0] < base - 1.0:
        fixes[name] = (best[1], dict(CUBE)[best[2]])
        print(f"  {name:14s} {g:6s} {base:7.1f} -> {best[1]:5s} {best[2]:>14s} {best[0]:7.1f} (2nd {second[1]} {second[2]} {second[0]:.1f})")
    else:
        print(f"  {name:14s} {g:6s} {base:7.1f} -> identity (best {best[1]} {best[2]} {best[0]:.1f}, no gain)")

print(f"\nglobal score after greedy: {global_score(fixes):.1f}")
print("\n=== refinement passes (global score, joint-wise) ===")
for it in range(3):
    changed = False
    for name in ORDER:
        base = global_score(fixes)
        cands = [(global_score({**fixes, name: (model, C)}), model, cname)
                 for model in ['left', 'conj', 'right'] for cname, C in CUBE]
        cands.sort(key=lambda x: x[0])
        best = cands[0]
        cur = fixes.get(name)
        cur_s = base
        if best[0] < cur_s - 1.0:
            fixes[name] = (best[1], dict(CUBE)[best[2]])
            print(f"  pass{it} {name:14s} -> {best[1]} {best[2]} ({cur_s:.1f} -> {best[0]:.1f})")
            changed = True
    print(f"  pass {it} done, global={global_score(fixes):.1f}, changed={changed}")
    if not changed: break

print("\n=== FINAL FIXES ===")
out = {}
for name in ORDER:
    if name in fixes:
        model, C = fixes[name]
        cname = [n for n, q in CUBE if np.allclose(q, C) or np.allclose(-q, C)][0]
        print(f"  {name:14s} {model} {cname}")
        out[name] = {'model': model, 'C': cname, 'quat': [float(x) for x in C]}
    else:
        print(f"  {name:14s} identity")
        out[name] = {'model': 'identity', 'C': 'I', 'quat': [0, 0, 0, 1]}
json.dump(out, open(f'{OUT}/frame_fixes.json', 'w'), indent=2)
print(f"\nglobal score: no-fix vs solved = see above; wrote {OUT}/frame_fixes.json")

# report solved poses
for rec, frames in CAL:
    for f in [frames[0]]:
        w = fk(rec, f, fixes)
        print(f"\n{rec['motionName']} rec{rec['recordIndex']} f{f} SOLVED (Y-down cm):")
        for n in ['J_Hips', 'J_Head', 'J_Foot_L', 'J_Foot_R', 'J_Knee_L', 'J_Knee_R',
                  'J_Wrist_L', 'J_Wrist_R', 'J_Elbow_L', 'J_Elbow_R', 'J_Toe_L', 'J_Toe_R']:
            print(f"  {n:10s} {np.round(w[n],1).tolist()}")
        v = w['J_Head'] - w['J_Hips']
        print(f"  torso pitch from vertical: {math.degrees(math.acos(np.clip(-v[1]/np.linalg.norm(v),-1,1))):.1f}deg")
