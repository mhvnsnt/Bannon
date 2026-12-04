#!/usr/bin/env python3
"""Decisive diagnostic for the 2K26 rotation frame.

PART A — independently re-derive the .mcd euler order from the sample .mcd
bytes (cm_punk_baseModel.mcd): FK the REST pose under both candidate orders
(Rz*Ry*Rx vs Rx*Ry*Rz) and check which yields a standing human (head ~-180,
feet ~0, Y-down cm). Cross-check against the same file's mesh+skin: the
weighted vertex centroid of each bone's top-influence verts is ground truth
for where that joint sits in model space.

PART B — clip quats: LOCAL or WORLD-ABSOLUTE? At static-hold frames
(rec559 f0, rec445 f0), compare each tracked bone's clip quat against its
LOCAL rest quat and its WORLD rest quat (product of local rests down the
chain), x {no conj, X180 conj} x {Q1, Q2}. The decode lane only ever
compared against LOCAL rest and only ever applied clip quats as LOCAL
rotations. If clip quats match WORLD rest, the correct FK mode is
local = parentWorld^-1 * clip — never tried in the 150+ combos.
"""
import sys, math, json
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

def qrot(q, v):
    x, y, z, w = q
    t = 2.0 * np.cross([x, y, z], v)
    return v + w * t + np.cross([x, y, z], t)

def qinv(q):
    return np.array([-q[0], -q[1], -q[2], q[3]])

def qangle(a, b):
    d = abs(float(np.dot(a, b)))
    return math.degrees(2 * math.acos(min(1.0, d)))

def euler_q(rx, ry, rz, order):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    if order == 'ZYX':  # R = Rz*Ry*Rx
        return qmul(qz, qmul(qy, qx))
    else:               # R = Rx*Ry*Rz
        return qmul(qx, qmul(qy, qz))

def conj_x180(q):
    return np.array([q[0], -q[1], -q[2], q[3]])

def rotvec_to_quat(v, rule):
    v = np.array(v, dtype=float)
    ln = np.linalg.norm(v)
    if ln < 1e-9: return np.array([0, 0, 0, 1.0])
    if rule == 'Q1':
        s = math.sin(ln) / ln
        return np.array([s*v[0], s*v[1], s*v[2], math.cos(ln)])
    s = math.sin(ln/2) / ln
    return np.array([s*v[0], s*v[1], s*v[2], math.cos(ln/2)])

m = MCD(MCD_PATH)
BONES = {b['name']: b for b in m.bones}
PARENT = {b['name']: (m.bones[b['parent']]['name'] if b['parent'] >= 0 else None) for b in m.bones}
ORDER = [b['name'] for b in m.bones]  # parents precede children in .mcd order

print(f"loaded {len(m.bones)} bones, {len(m.models)} models")
print(f"J_Root parent: {PARENT.get('J_Root')}; root bones: {[n for n in ORDER if PARENT[n] is None]}")

# ---------- PART A: euler order from rest pose ----------
def rest_fk(order):
    wpos, wrot = {}, {}
    for name in ORDER:
        p = PARENT[name]
        pw = wpos[p] if p in wpos else np.zeros(3)
        pr = wrot[p] if p in wrot else np.array([0, 0, 0, 1.0])
        lq = euler_q(*BONES[name]['rot'], order)
        t = np.array(BONES[name]['pos'], dtype=float)
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos, wrot

print("\n=== PART A: rest-pose FK under each euler order (Y-down cm; standing = head ~-180, feet ~0) ===")
for order in ['ZYX', 'XYZ']:
    wpos, _ = rest_fk(order)
    keys = ['J_Hips', 'J_Head', 'J_Foot_L', 'J_Foot_R', 'J_Wrist_L', 'J_Wrist_R', 'J_Toe_L', 'J_Toe_R']
    print(f"  {order} (R={'Rz*Ry*Rx' if order=='ZYX' else 'Rx*Ry*Rz'}):")
    for k in keys:
        print(f"    {k:10s} {np.round(wpos[k], 1).tolist()}")
    ys = [wpos[n][1] for n in wpos]
    print(f"    all-joint Y range: [{min(ys):.1f}, {max(ys):.1f}]")

# vertex-centroid cross-check: top-influence verts per bone, model space (Y-down cm)
print("\n=== PART A2: mesh vertex centroids (ground truth from same .mcd) vs FK joint pos ===")
cent = {}
for mod in m.models:
    pos = m.positions(mod)
    sidx, sw = m.skin_data(mod)
    if not pos or not sidx: continue
    for v in range(mod['verts']):
        k = int(np.argmax(sw[v]))
        if sw[v][k] < 0.5: continue
        bi = sidx[v][k]
        if bi >= len(m.bones): continue
        nm = m.bones[bi]['name']
        c = cent.setdefault(nm, [np.zeros(3), 0])
        c[0] += np.array(pos[v]); c[1] += 1
for order in ['ZYX', 'XYZ']:
    wpos, _ = rest_fk(order)
    print(f"  {order}:")
    tot = []
    for nm in ['J_Hips', 'J_Head', 'J_Foot_L', 'J_Foot_R', 'J_Wrist_L', 'J_Wrist_R', 'J_Elbow_L', 'J_Knee_L']:
        if nm not in cent: print(f"    {nm}: no verts"); continue
        cc = cent[nm][0] / cent[nm][1]
        d = float(np.linalg.norm(cc - wpos[nm]))
        tot.append(d)
        print(f"    {nm:10s} centroid {np.round(cc,1).tolist()} (n={cent[nm][1]}) FK {np.round(wpos[nm],1).tolist()} dist={d:.1f}cm")
    print(f"    mean centroid distance: {np.mean(tot):.1f}cm")

# ---------- PART B: clip quat vs local/world rest ----------
print("\n=== PART B: clip quat vs LOCAL vs WORLD rest quat (static holds) ===")
REST_LOCAL = {n: euler_q(*BONES[n]['rot'], 'ZYX') for n in BONES}
_, REST_WORLD = rest_fk('ZYX')
# rest_fk returns world ROTATIONS as 2nd value; recompute properly
def world_rots(order):
    wr = {}
    for name in ORDER:
        p = PARENT[name]
        pr = wr[p] if p in wr else np.array([0, 0, 0, 1.0])
        wr[name] = qmul(pr, euler_q(*BONES[name]['rot'], order))
    return wr
REST_WORLD = world_rots('ZYX')

TESTS = [('m33025_kinshasa-1_rec559.json', 0), ('m33025_kinshasa-1_rec445.json', 0)]
for fname, fr in TESTS:
    rec = json.load(open(f'{DEC}/output/records/{fname}'))
    clip = {t['name']: t for t in rec['tracks']}
    print(f"\n-- {fname} frame {fr} ({len(clip)} tracks) --")
    print(f"  {'bone':14s} {'Q1 loc':>7s} {'Q1 wld':>7s} {'Q1c loc':>7s} {'Q1c wld':>7s} {'Q2 loc':>7s} {'Q2 wld':>7s}")
    agg = {k: [] for k in ['Q1loc', 'Q1wld', 'Q1cloc', 'Q1cwld', 'Q2loc', 'Q2wld']}
    for name in sorted(clip):
        if name not in BONES: continue
        rv = clip[name]['rot'][fr]
        q1 = np.array(clip[name]['quat'][fr], dtype=float)
        q1c = conj_x180(q1)
        q2 = rotvec_to_quat(rv, 'Q2')
        vals = {
            'Q1loc': qangle(q1, REST_LOCAL[name]),
            'Q1wld': qangle(q1, REST_WORLD[name]),
            'Q1cloc': qangle(q1c, REST_LOCAL[name]),
            'Q1cwld': qangle(q1c, REST_WORLD[name]),
            'Q2loc': qangle(q2, REST_LOCAL[name]),
            'Q2wld': qangle(q2, REST_WORLD[name]),
        }
        for k, v in vals.items(): agg[k].append(v)
        print(f"  {name:14s} {vals['Q1loc']:7.1f} {vals['Q1wld']:7.1f} {vals['Q1cloc']:7.1f} {vals['Q1cwld']:7.1f} {vals['Q2loc']:7.1f} {vals['Q2wld']:7.1f}")
    print("  MEANS (deg):")
    for k, v in agg.items():
        print(f"    {k:7s} mean={np.mean(v):6.1f} median={np.median(v):6.1f} min={np.min(v):5.1f} max={np.max(v):6.1f}")
