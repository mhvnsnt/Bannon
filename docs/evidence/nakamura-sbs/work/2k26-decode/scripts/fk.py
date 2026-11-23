#!/usr/bin/env python3
"""Internal FK + stick render (verification ONLY, never move proof).

Forward-kinematics the decoded clip onto the CM Punk GLB bind skeleton and
renders 3D stick figures to judge which rotation hypothesis is right:
  H1: local rot = clip quat (absolute)
  H2: local rot = clip quat * bind quat
  H3: local rot = bind quat * clip quat
Local translation = GLB bind translation, EXCEPT J_Hips / J_Root /
J_anim_origin (clip pos, cm) -- all other bones' clip pos groups are
skipped (rest 0) and must use the skeleton rest offsets.
"""
import json, sys
import numpy as np

WORK = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode'
BIND = json.load(open('/tmp/bind.json'))
HIER = json.load(open('/tmp/hierarchy.json'))

# core body chain in FK order (parents before children)
CHAIN = ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
         'J_Clavicle_L', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
         'J_Clavicle_R', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
         'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
         'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R']
SEGMENTS = [('J_Root', 'J_Hips'), ('J_Hips', 'J_Spine1'), ('J_Spine1', 'J_Spine2'),
            ('J_Spine2', 'J_Chest'), ('J_Chest', 'J_Neck'), ('J_Neck', 'J_Head'),
            ('J_Chest', 'J_Clavicle_L'), ('J_Clavicle_L', 'J_Shoulder_L'),
            ('J_Shoulder_L', 'J_Elbow_L'), ('J_Elbow_L', 'J_Wrist_L'),
            ('J_Chest', 'J_Clavicle_R'), ('J_Clavicle_R', 'J_Shoulder_R'),
            ('J_Shoulder_R', 'J_Elbow_R'), ('J_Elbow_R', 'J_Wrist_R'),
            ('J_Hips', 'J_Leg_L'), ('J_Leg_L', 'J_Knee_L'), ('J_Knee_L', 'J_Foot_L'),
            ('J_Foot_L', 'J_Toe_L'),
            ('J_Hips', 'J_Leg_R'), ('J_Leg_R', 'J_Knee_R'), ('J_Knee_R', 'J_Foot_R'),
            ('J_Foot_R', 'J_Toe_R')]
POS_FROM_CLIP = {'J_Hips', 'J_Root', 'J_anim_origin', 'base', 'vector'}

def qmul(a, b):
    ax, ay, az, aw = a; bx, by, bz, bw = b
    return np.array([aw*bx + ax*bw + ay*bz - az*by,
                     aw*by - ax*bz + ay*bw + az*bx,
                     aw*bz + ax*by - ay*bx + az*bw,
                     aw*bw - ax*bx - ay*by - az*bz])

def qrot(q, v):
    # rotate vector v by quat q (x,y,z,w)
    x, y, z, w = q
    t = 2.0 * np.cross([x, y, z], v)
    return v + w * t + np.cross([x, y, z], t)

def bind_t(name):
    t = BIND[name].get('t') or [0, 0, 0]
    return np.array(t, dtype=float) * 100.0  # m -> cm

def bind_q(name):
    r = BIND[name].get('r') or [0, 0, 0, 1]
    return np.array(r, dtype=float)

def fk_frame(rec, frame, hypo):
    """World positions (cm) of CHAIN bones at one frame under a hypothesis."""
    clip = {t['name']: t for t in rec['tracks']}
    wpos, wrot = {}, {}
    wpos['cm_punk'] = np.zeros(3); wrot['cm_punk'] = np.array([0, 0, 0, 1.0])
    for name in ['J_Root', 'J_anim_origin', 'J_Dock', 'J_Opponent']:
        pass
    order = ['J_Root'] + [n for n in CHAIN if n != 'J_Root']
    for name in order:
        parent = HIER[name]
        t = clip[name]['pos'][frame] if (name in clip and name in POS_FROM_CLIP) else bind_t(name)
        t = np.array(t, dtype=float)
        if name in clip:
            cq = np.array(clip[name]['quat'][frame], dtype=float)
            bq = bind_q(name)
            if hypo == 'H1': lq = cq
            elif hypo == 'H2': lq = qmul(cq, bq)
            elif hypo == 'H3': lq = qmul(bq, cq)
            else: raise ValueError(hypo)
        else:
            lq = bind_q(name)
        wrot[name] = qmul(wrot[parent], lq)
        wpos[name] = wpos[parent] + qrot(wrot[parent], t)
    return wpos

def pose_report(rec, frame, hypo):
    w = fk_frame(rec, frame, hypo)
    feet_y = min(w['J_Foot_L'][1], w['J_Foot_R'][1])
    return {
        'hips': np.round(w['J_Hips'], 1).tolist(),
        'head': np.round(w['J_Head'], 1).tolist(),
        'footL': np.round(w['J_Foot_L'], 1).tolist(),
        'footR': np.round(w['J_Foot_R'], 1).tolist(),
        'wristL': np.round(w['J_Wrist_L'], 1).tolist(),
        'wristR': np.round(w['J_Wrist_R'], 1).tolist(),
        'root': np.round(w['J_Root'], 1).tolist(),
        'feet_min_y': round(float(feet_y), 1),
        'height_head_minus_feet': round(float(w['J_Head'][1] - feet_y), 1),
    }

if __name__ == '__main__':
    import matplotlib
    matplotlib.use('Agg')
    import matplotlib.pyplot as plt
    rec = json.load(open(f'{WORK}/output/records/m33025_kinshasa-1_rec559.json'))
    fig = plt.figure(figsize=(15, 5))
    for i, hypo in enumerate(['H1', 'H2', 'H3']):
        w = fk_frame(rec, 0, hypo)
        rep = pose_report(rec, 0, hypo)
        print(hypo, json.dumps(rep))
        ax = fig.add_subplot(1, 3, i + 1, projection='3d')
        for a, b in SEGMENTS:
            xs = [w[a][0], w[b][0]]; ys = [w[a][1], w[b][1]]; zs = [w[a][2], w[b][2]]
            ax.plot(xs, ys, zs, 'b-', lw=2)
        for n, p in w.items():
            ax.scatter([p[0]], [p[1]], [p[2]], s=8, c='r')
        ax.set_title(f'{hypo} rec559 frame0 (static hold)')
        ax.set_xlabel('X cm'); ax.set_ylabel('Y cm'); ax.set_zlabel('Z cm')
        for axis in (ax.xaxis, ax.yaxis, ax.zaxis):
            pass
        ax.set_box_aspect((1, 1, 1))
        lim = 120
        ax.set_xlim(-lim, lim); ax.set_ylim(-lim, lim); ax.set_zlim(-lim, lim)
    plt.tight_layout()
    out = f'{WORK}/output/fk-hypothesis-rec559.png'
    plt.savefig(out, dpi=100)
    print('wrote', out)
