"""YANM FK composition search harness.

Loads the ch10002 YOBJ skeleton (rest orientations + local offsets, both
confirmed by exact T-pose reproduction) and a YANM clip, then tries every
combination of rotation composition / Euler order / axis permutation / sign
and scores the resulting pose for anatomical plausibility.
"""
import sys, math, struct, itertools
sys.path.insert(0, '.')
sys.path.insert(0, '/tmp/w4tools')
from yobj import load as load_yobj
from yanm_decode import load as load_yanm
import numpy as np

YOBJ_PATH = '/home/hatch/workspace/wrestling-full-pull/other-games/wwe2k19/extracted/ch/ch10002/78A17BDD2410BB2D/0000.yobj'

def load_skeleton():
    yobj = load_yobj(YOBJ_PATH)
    d = yobj.data
    parent = {b['index']: b['parent'] for b in yobj.bones}
    name2idx = {b['name']: b['index'] for b in yobj.bones}
    off = {}; rest = {}
    for b in yobj.bones:
        o = yobj.bones_off + b['index']*0x50
        off[b['index']] = np.array(struct.unpack_from('>fff', d, o+0x10))
        rest[b['index']] = struct.unpack_from('>fff', d, o+0x20)
    return yobj, parent, name2idx, off, rest

def Rx(a):
    c,s = math.cos(a), math.sin(a); return np.array([[1,0,0],[0,c,-s],[0,s,c]])
def Ry(a):
    c,s = math.cos(a), math.sin(a); return np.array([[c,0,s],[0,1,0],[-s,0,c]])
def Rz(a):
    c,s = math.cos(a), math.sin(a); return np.array([[c,-s,0],[s,c,0],[0,0,1]])
RM = {'x': Rx, 'y': Ry, 'z': Rz}
def euler(v, order):
    R = np.eye(3)
    for ax in order:
        R = RM[ax](v[ax]) @ R
    return R

U = math.radians(360.0/256.0)

def fk(yobj, parent, name2idx, off, rest, yanm, frame, mode, anim_order='xyz', perm=(0,1,2), sign=1):
    tracks = {}
    for b in yanm.bones:
        if b['bone'] and b['bone'] in name2idx:
            k = yanm.track(b, 'part_a')
            if k: tracks[b['bone']] = k
    R = {}; T = {}
    Rrest_world = {}
    for i in sorted(off.keys()):
        p = parent[i]
        name = yobj.bones[i]['name']
        Rr = euler(dict(zip('xyz', rest[i])), 'xyz')
        # rest-world chain (for world_extrinsic mode)
        if p is None or p not in Rrest_world:
            Rrest_world[i] = Rr
        else:
            Rrest_world[i] = Rrest_world[p] @ Rr
        Ra = np.eye(3)
        if name in tracks:
            v = yanm.sample(tracks[name], frame)
            if name in ('J_Elbow_L','J_Elbow_R'):
                v = (0.0 if v[0]==-128 else v[0], v[1], 0.0 if v[2]==-128 else v[2])
            w = (v[perm[0]], v[perm[1]], v[perm[2]])
            Ra = euler({'x': sign*w[0]*U, 'y': sign*w[1]*U, 'z': sign*w[2]*U}, anim_order)
        if mode == 'world_extrinsic':
            Rw = Ra @ Rrest_world[i]
            if p is None or p not in R:
                R[i] = Rw; T[i] = off[i]
            else:
                R[i] = Rw
                T[i] = T[p] + R[p] @ off[i]
            continue
        if mode=='rest_anim': Rloc = Rr @ Ra
        elif mode=='anim_rest': Rloc = Ra @ Rr
        elif mode=='anim_only': Rloc = Ra
        elif mode=='rest_inv_anim': Rloc = Rr.T @ Ra
        elif mode=='anim_rest_inv': Rloc = Ra @ Rr.T
        elif mode=='conj': Rloc = Rr @ Ra @ Rr.T
        elif mode=='conj_inv': Rloc = Rr.T @ Ra @ Rr
        else: raise ValueError(mode)
        if p is None or p not in R:
            R[i] = Rloc; T[i] = off[i]
        else:
            R[i] = R[p] @ Rloc
            T[i] = T[p] + R[p] @ off[i]
    return T

def plausibility(T, name2idx):
    """Lower is better. Penalizes feet off ground, knees wrong height, head wrong height."""
    def g(n): return T[name2idx[n]]
    head_h = -g('J_Head')[1]
    lh, rh = g('J_Wrist_L'), g('J_Wrist_R')
    hands_d = np.linalg.norm(lh-rh)
    fl, fr = -g('J_Foot_L')[1], -g('J_Foot_R')[1]
    kl, kr = -g('J_Knee_L')[1], -g('J_Knee_R')[1]
    s = 0.0
    s += abs(fl-5) + abs(fr-5)          # feet on ground (~5cm)
    s += abs(kl-55) + abs(kr-55)        # knees ~55cm
    s += abs(head_h-180) * 0.5          # head ~180cm
    s += max(0, 100-hands_d) * 0.2      # hands not crossed
    s += max(0, hands_d-170) * 0.2      # hands not over-spread
    return s, (head_h, hands_d, fl, fr, kl, kr)

if __name__ == '__main__':
    clip = sys.argv[1] if len(sys.argv) > 1 else '/home/hatch/workspace/pac-toolchain/unpack-moves/ingame/motion/body/45_mpc/C05784EC95E0A00D/B018/00000000.yanm'
    frames = [int(x) for x in sys.argv[2].split(',')] if len(sys.argv) > 2 else [0]
    yobj, parent, name2idx, off, rest = load_skeleton()
    yanm = load_yanm(clip)
    results = []
    for mode in ('rest_anim','anim_rest','anim_only','rest_inv_anim','anim_rest_inv','conj','conj_inv','world_extrinsic'):
        for order in ('xyz','zyx'):
            for perm in ((0,1,2),(2,0,1),(2,1,0)):
                for sign in (1,-1):
                    tot = 0; detail = None
                    for f in frames:
                        T = fk(yobj, parent, name2idx, off, rest, yanm, f, mode, order, perm, sign)
                        s, detail = plausibility(T, name2idx)
                        tot += s
                    results.append((tot, mode, order, perm, sign, detail))
    results.sort()
    print(f"clip: {clip}  frames: {frames}")
    for tot, mode, order, perm, sign, detail in results[:10]:
        h, hd, fl, fr, kl, kr = detail
        print(f"  score={tot:6.1f} {mode:16s} order={order} perm={perm} sign={sign:+d} | head={h:.0f} hands={hd:.0f} feet=({fl:.0f},{fr:.0f}) knees=({kl:.0f},{kr:.0f})")
