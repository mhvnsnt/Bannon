#!/usr/bin/env python3
"""Find the per-record yaw D that explains C_hips.

Model: clip_hips = X(-90) * r_hips * D, D = yaw rotation.
Then C_measured = clip*rest^-1 ~= X(-90-yaw), so:
  C=X-90 -> yaw 0 | C=X+90 -> yaw 180 | C=I -> yaw -90 | C=X180 -> yaw +90.
Candidates for D: J_Root yaw, J_anim_origin yaw, `vector` yaw, root travel
direction. Correlate each candidate with yaw_implied per record.
"""
import sys, math, json, glob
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
def yaw_of_quat(q):
    """Yaw (deg about +Y) of a quat, assuming near-pure yaw; else None."""
    q = np.array(q, dtype=float)
    # yaw from quat: atan2(2(wy+xz), 1-2(y^2+z^2)) for Y-up... use rotation matrix
    x, y, z, w = q
    # R = ...; yaw = atan2(R[0,2], R[0,0]) for column-vector, Y-up, facing -Z convention free
    r02 = 2*(x*z + w*y)
    r00 = 1 - 2*(y*y + z*z)
    return math.degrees(math.atan2(r02, r00))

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
CUBE = dict(cube_rots())

m = MCD(MCD_PATH)
BONES = {b['name']: b for b in m.bones}
REST_HIPS = euler_q(*BONES['J_Hips']['rot'])

# C -> implied yaw under model clip = X(-90)*r*D, D=yaw: C = X(-90-yaw)
C_YAW = {'X-90': 0, 'X+90': 180, 'I': -90, 'X+180': 90, 'X-180': 90}

print("rec | C_hips(med resid) | yaw_implied | rootYaw f0/mid | animOrigin yaw | vector yaw | travel dir (deg, atan2(x,z) clip frame)")
for path in sorted(glob.glob(f'{DEC}/output/records/*.json')):
    rec = json.load(open(path))
    clip = {t['name']: t for t in rec['tracks']}
    n = rec['frames']
    stand = [f for f in range(n) if clip['J_Hips']['pos'][f][1] > 85]
    if len(stand) < 3:
        print(f"m{rec['motionId']} rec{rec['recordIndex']:4d}: <3 standing frames"); continue
    idx = sorted(set(stand[::max(1, len(stand)//8)][:8]))
    Cs = [qmul(np.array(clip['J_Hips']['quat'][f]), qinv(REST_HIPS)) for f in idx]
    best = min(((float(np.median([qangle(c, C) for c in Cs])), nm) for nm, C in CUBE.items()))
    med, cname = best
    yaw_imp = C_YAW.get(cname, None)
    def yaw_track(nm, f):
        if nm not in clip: return None
        return yaw_of_quat(np.array(clip[nm]['quat'][f]))
    ry0 = yaw_track('J_Root', 0); rym = yaw_track('J_Root', n//2)
    ao = yaw_track('J_anim_origin', 0); vv = yaw_track('vector', 0)
    # travel direction: root pos end - start in clip XZ (Y-up cm)
    rp = np.array(clip['J_Root']['pos'])
    d = rp[-1][[0, 2]] - rp[0][[0, 2]]
    trav = math.degrees(math.atan2(d[0], d[1])) if np.linalg.norm(d) > 5 else None
    # also dominant travel direction via total displacement magnitude
    print(f"m{rec['motionId']} rec{rec['recordIndex']:4d} | {cname:>6s} (med{med:4.0f}) | yaw_imp={yaw_imp} | "
          f"root {ry0:6.0f}/{rym:6.0f} | animOrg {ao if ao is None else round(ao)} | vec {vv if vv is None else round(vv)} | trav {trav if trav is None else round(trav)}")
