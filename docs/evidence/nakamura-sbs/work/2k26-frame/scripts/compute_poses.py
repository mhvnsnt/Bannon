#!/usr/bin/env python3
"""Compute Blender-space posed joint matrices for clip frames (Part 1 of 2).

Full hierarchy (all 175 .mcd bones), not just the chain:
- Chain bones: J_posed = J_true * J_rest_true^-1 * J_rest_wrong (compensates
  the GLB's wrong-euler inverse-bind matrices so the mesh deforms truly).
- Other bones: J_posed = parent_J_posed * rest_local (GLB rest, wrong euler)
  i.e. they inherit the posed parent with their bind local transform.
- Parentless non-chain bones (vector): J_posed = GLB rest world.

Also outputs the GLB rest worlds (Blender space) so the Blender script can
verify the coordinate conversion against the imported armature.

Coordinate conversion .mcd (Y-down cm) -> Blender (Z-up m):
  Blender = Rx(-90deg) * mcd * 0.01 (rotation conjugated, pos rotated+scaled).
Root Y forced to 0 (anim-origin split artifact).
"""
import sys, math, json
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
def euler_q(rx, ry, rz, order):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    if order == 'ZYX': return qmul(qz, qmul(qy, qx))
    return qmul(qx, qmul(qy, qz))
def axq(axis, deg):
    a = np.array(axis, dtype=float); a /= np.linalg.norm(a)
    r = math.radians(deg) / 2
    return np.array([a[0]*math.sin(r), a[1]*math.sin(r), a[2]*math.sin(r), math.cos(r)])
def q_to_R(q):
    x, y, z, w = q
    return np.array([
        [1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
        [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
        [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]])
def mat_from_trs(t, q):
    M = np.eye(4); M[:3, :3] = q_to_R(q); M[:3, 3] = t
    return M

m = MCD(MCD_PATH)
BONES = {b['name']: b for b in m.bones}
PARENT = {b['name']: (m.bones[b['parent']]['name'] if b['parent'] >= 0 else None) for b in m.bones}
ORDER = [b['name'] for b in m.bones]
REST_T = {n: np.array(BONES[n]['pos'], dtype=float) for n in BONES}

CHAIN = set(['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
         'J_Clavicle_L', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
         'J_Clavicle_R', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
         'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
         'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R'])

def rest_worlds(order):
    W = {}
    for name in ORDER:
        p = PARENT[name]
        L = mat_from_trs(REST_T[name], euler_q(*BONES[name]['rot'], order))
        W[name] = L if p is None else W[p] @ L
    return W

W_TRUE = rest_worlds('ZYX')
W_WRONG = rest_worlds('XYZ')
CORR = {n: np.linalg.inv(W_TRUE[n]) @ W_WRONG[n] for n in ORDER}
# GLB rest local (wrong euler) per bone, in .mcd space
REST_LOCAL = {}
for n in ORDER:
    p = PARENT[n]
    REST_LOCAL[n] = W_WRONG[n] if p is None else np.linalg.inv(W_WRONG[p]) @ W_WRONG[n]

MX = q_to_R(axq([1, 0, 0], -90))
def to_blender(Mmcd):
    R = Mmcd[:3, :3]; t = Mmcd[:3, 3]
    Mb = np.eye(4)
    Mb[:3, :3] = MX @ R @ MX.T
    Mb[:3, 3] = MX @ t * 0.01
    return Mb

REST_LOCAL_B = {n: to_blender(REST_LOCAL[n]) for n in ORDER}
REST_WORLD_B = {n: to_blender(W_WRONG[n]) for n in ORDER}

def fk_frame(rec, frame, typ):
    clip = rec['clip']
    W = {}
    XP90 = axq([1, 0, 0], 90); XM90 = axq([1, 0, 0], -90)
    for name in ORDER:
        p = PARENT[name]
        if name in clip and name in ('J_Hips', 'J_Root'):
            cp = np.array(clip[name]['pos'][frame], dtype=float)
            t = np.array([cp[0], -cp[1], -cp[2]])
            if name == 'J_Root':
                t[1] = 0.0
        else:
            t = REST_T[name]
        if name in clip:
            cq = np.array(clip[name]['quat'][frame], dtype=float)
            if name == 'J_Hips':
                lq = qmul(XP90, cq) if typ == 'A' else qmul(XM90, cq)
            else:
                lq = cq
        else:
            lq = euler_q(*BONES[name]['rot'], 'ZYX')
        L = mat_from_trs(t, lq)
        W[name] = L if p is None else W[p] @ L
    return W

def compute_poses(fname, typ, frames):
    rec = json.load(open(f'{DEC}/output/records/{fname}'))
    rec['clip'] = {t['name']: t for t in rec['tracks']}
    out = {}
    for f in frames:
        W = fk_frame(rec, f, typ)
        posed = {}
        for name in ORDER:
            p = PARENT[name]
            if name in CHAIN:
                posed[name] = to_blender(W[name] @ CORR[name])
            elif p is None:
                posed[name] = REST_WORLD_B[name]
            else:
                posed[name] = posed[p] @ REST_LOCAL_B[name]
        out[str(f)] = {n: posed[n].tolist() for n in ORDER}
        # vector: the engine's character-anchor bone (kneepads weight to it).
        # Its clip track is the character-space residual (x=z=0, yaw only);
        # in world space it must follow the root, else kneepad verts stay at
        # the origin and stretch into ribbons. Rest is identity, so no CORR.
        out[str(f)]['vector'] = posed['J_Root'].tolist()
        w = {n: W[n][:3, 3] for n in CHAIN}
        print(f"  {fname} f{f} [{typ}]: hipsH={-w['J_Hips'][1]:.1f} headH={-w['J_Head'][1]:.1f} "
              f"footL={-w['J_Foot_L'][1]:.1f} footR={-w['J_Foot_R'][1]:.1f}")
    tag = fname.replace('.json', '')
    op = f'{FRAME}/output/poses_{tag}.json'
    json.dump({'record': fname, 'type': typ,
               'rest_world_blender': {n: REST_WORLD_B[n].tolist() for n in ORDER},
               'frames': out}, open(op, 'w'))
    print('wrote', op)

if __name__ == '__main__':
    err = max(float(np.abs(W_TRUE[n] @ CORR[n] - W_WRONG[n]).max()) for n in ORDER)
    print(f"rest-pose correction check: max |W_true*C - W_wrong| = {err:.2e} (expect ~0)")
    hb = to_blender(W_TRUE['J_Head'])
    print(f"rest J_Head in Blender space: {np.round(hb[:3, 3], 3)} (expect ~(0, -0.02, 1.78))")
    compute_poses('m42582_kinshasa-2_rec207.json', 'A', [0, 44, 88, 130, 150, 170, 185])
    compute_poses('m33025_kinshasa-1_rec518.json', 'A', [0, 40, 80, 113, 150, 190, 216, 225])
