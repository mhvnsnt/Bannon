#!/usr/bin/env python3
"""FK-verify a decoded 2K26 clip against AnimIT's 166-joint rest skeleton.

Method mirrors AnimIT Porter/engine/k26/k26.py clip_world():
  local t = rest_t + clip offset; local R = clip quaternion (absolute local).
Checks: bone lengths constant across frames, root path continuity,
feet heights sane, then renders 6 frames as 3D skeleton plots (internal
eyes-on check only - NOT a Mars showcase).
"""
import json, math, sys
import numpy as np

def fnv(s):
    h = 0xcbf29ce484222325
    for c in s.encode():
        h = ((h ^ c) * 0x100000001b3) & 0xffffffffffffffff
    return h

def euler_zyx(a):
    x, y, z = a
    cx, sx, cy, sy, cz, sz = np.cos(x), np.sin(x), np.cos(y), np.sin(y), np.cos(z), np.sin(z)
    Rx = np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
    Ry = np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])
    Rz = np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
    return Rz @ Ry @ Rx

def quat_mat(q):
    w, x, y, z = q
    return np.array([[1-2*(y*y+z*z), 2*(x*y-w*z), 2*(x*z+w*y)],
                     [2*(x*y+w*z), 1-2*(x*x+z*z), 2*(y*z-w*x)],
                     [2*(x*z-w*y), 2*(y*z+w*x), 1-2*(x*x+y*y)]])

def main(clip_path, skel_path, out_png):
    sk = json.load(open(skel_path))
    names = {fnv(n): n for n in sk}
    rest_t = {n: np.array(b['transform'][:3]) for n, b in sk.items()}
    rest_r = {n: euler_zyx(b['transform'][3:]) for n, b in sk.items()}
    parent = {n: b['parent'] for n, b in sk.items()}

    doc = json.load(open(clip_path))
    frames = doc['frames']
    # named tracks only; keep last non-None translation (k26.py masking rule)
    named = {}
    for b in doc['bones']:
        n = names.get(int(b['hash'], 16))
        if not n:
            continue
        t, last = [], None
        for v in b['t']:
            last = v if v is not None else last
            t.append(last)
        first = next((v for v in t if v is not None), [0.0, 0.0, 0.0])
        named[n] = ([np.array(v if v is not None else first) for v in t],
                    [quat_mat(q) for q in b['q']])
    print(f"clip {doc['clip_hash']}: {frames} frames, {len(named)} named tracks of {len(doc['bones'])}")

    def fk(f):
        W = {}
        def get(n):
            if n in W:
                return W[n]
            p = parent.get(n)
            pp, pr = get(p) if p else (np.zeros(3), np.eye(3))
            b = named.get(n)
            lt = rest_t.get(n, np.zeros(3)) + (b[0][f] if b else 0)
            lr = b[1][f] if b else rest_r.get(n, np.eye(3))
            W[n] = (pp + pr @ lt, pr @ lr)
            return W[n]
        for n in sk:
            get(n)
        return W

    # bone-length constancy across frames (rigid-body check)
    body = ['J_Hips','J_Spine1','J_Spine2','J_Chest','J_Neck','J_Head',
            'J_Shoulder_L','J_Elbow_L','J_Wrist_L','J_Shoulder_R','J_Elbow_R','J_Wrist_R',
            'J_Leg_L','J_Knee_L','J_Foot_L','J_Toe_L','J_Leg_R','J_Knee_R','J_Foot_R','J_Toe_R']
    pairs = [(n, parent[n]) for n in body if parent.get(n) in body or parent.get(n) == 'J_Root']
    sample_frames = list(range(0, frames, max(1, frames // 12)))
    lens = {}
    for f in sample_frames:
        W = fk(f)
        for a, b in pairs:
            lens.setdefault((a, b), []).append(float(np.linalg.norm(W[a][0] - W[b][0])))
    worst = 0.0
    for (a, b), vals in lens.items():
        spread = max(vals) - min(vals)
        worst = max(worst, spread)
        if spread > 0.5:
            print(f"  WARN bone {b}->{a}: length varies {min(vals):.1f}..{max(vals):.1f} cm")
    print(f"bone-length max spread over {len(sample_frames)} sampled frames: {worst:.3f} cm")

    # root path + feet heights
    roots, feet_l, feet_r, hips = [], [], [], []
    for f in range(frames):
        W = fk(f)
        roots.append(W['J_Root'][0].copy())
        feet_l.append(W['J_Foot_L'][0].copy())
        feet_r.append(W['J_Foot_R'][0].copy())
        hips.append(W['J_Hips'][0].copy())
    roots = np.array(roots); feet_l = np.array(feet_l); feet_r = np.array(feet_r); hips = np.array(hips)
    steps = np.linalg.norm(np.diff(roots, axis=0), axis=1)
    print(f"root path: total {steps.sum():.1f} cm, max single-frame step {steps.max():.2f} cm")
    print(f"root Y (up=-Y in 2K26 conv, so height = -Y): range {-roots[:,1].max():.1f}..{-roots[:,1].min():.1f} cm")
    print(f"hips height range: {-hips[:,1].max():.1f}..{-hips[:,1].min():.1f} cm")
    print(f"foot L height range: {-feet_l[:,1].max():.1f}..{-feet_l[:,1].min():.1f} cm; "
          f"foot R: {-feet_r[:,1].max():.1f}..{-feet_r[:,1].min():.1f} cm")

    # render 6 frames
    import matplotlib
    matplotlib.use('Agg')
    import matplotlib.pyplot as plt
    fig = plt.figure(figsize=(15, 8))
    pick = [int(frames * q) for q in (0.0, 0.2, 0.4, 0.6, 0.8, 0.999)]
    edges = [(n, parent[n]) for n in body if parent.get(n) in body]
    edges += [('J_Hips', 'J_Root')]
    for i, f in enumerate(pick):
        W = fk(f)
        ax = fig.add_subplot(2, 3, i + 1, projection='3d')
        for a, b in edges:
            pa, pb = W[a][0], W[b][0]
            ax.plot([pa[0], pb[0]], [-pa[1], -pb[1]], [pa[2], pb[2]], 'b-', lw=2)
        pts = np.array([W[n][0] for n in body])
        ax.scatter(pts[:, 0], -pts[:, 1], pts[:, 2], c='r', s=12)
        ax.set_title(f'frame {f}/{frames}')
        ax.set_xlim(-120, 120); ax.set_ylim(-20, 220); ax.set_zlim(-120, 120)
        ax.set_xlabel('X'); ax.set_ylabel('height'); ax.set_zlabel('Z')
    fig.suptitle(f"FK check: {doc['clip_hash']} motion {doc['motion_id']} ({frames} frames)")
    fig.tight_layout()
    fig.savefig(out_png, dpi=90)
    print(f"rendered {out_png}")

if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3])
