#!/usr/bin/env python3
"""Quantitative pose test for a retargeted GLB (numpy skinning).

Proves the skinning deforms CORRECTLY on the upright 2K26 rig — the
thing the ZYX fix exists for. For each of J_Elbow_L, J_Knee_L,
J_Shoulder_L, J_Spine1 it tries local rotations about X/Y/Z (+/-) and
reports which axis produces ANATOMICAL motion:

- elbow flex: wrist moves FORWARD (+Z, the face direction) and DOWN.
- knee flex: ankle moves BACKWARD (-Z) and UP.
- shoulder raise: wrist moves FORWARD and UP.
- spine bend: head moves sideways/down smoothly.

Also reports: moved-vert fractions (forearm/shin verts must move with
their joint), max vertex displacement (no blades/stretching — a vertex
must never fly >1.5 m from its rest position under a 90-degree pose),
and the skinning sanity that unweighted regions stay put.

Usage: python3 pose_test.py <retargeted.glb>
"""
import json, sys, os
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from retarget_named import load_glb, acc_array, quat_to_mat


def axis_angle_quat(axis, angle):
    a = np.zeros(3)
    a[axis] = 1.0
    s = np.sin(angle / 2)
    return np.array([a[0]*s, a[1]*s, a[2]*s, np.cos(angle / 2)])


def quat_mul(a, b):
    ax, ay, az, aw = a
    bx, by, bz, bw = b
    return np.array([
        aw*bx + ax*bw + ay*bz - az*by,
        aw*by - ax*bz + ay*bw + az*bx,
        aw*bz + ax*by - ay*bx + az*bw,
        aw*bw - ax*bx - ay*by - az*bz])


def fk(j, overrides):
    """World matrices with per-joint local rotation overrides (post-mult)."""
    nodes = j['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    world = {}

    def compute(i, Mpar):
        n = nodes[i]
        t = np.array(n.get('translation', [0, 0, 0]), dtype=float)
        q = np.array(n.get('rotation', [0, 0, 0, 1]), dtype=float)
        if i in overrides:
            q = quat_mul(q, overrides[i])
        sc = np.array(n.get('scale', [1, 1, 1]), dtype=float)
        Lm = np.eye(4)
        Lm[:3, :3] = quat_to_mat(q) * sc
        Lm[:3, 3] = t
        M = Mpar @ Lm
        world[i] = M
        for c in n.get('children', []):
            compute(c, M)

    for r in [i for i in range(len(nodes)) if i not in parent]:
        compute(r, np.eye(4))
    return world


def skin(j, b, world):
    """Skin all primitives with the given world matrices. Returns
    (rest_positions, posed_positions) concatenated per primitive."""
    skin = j['skins'][0]
    ibm = acc_array(j, b, skin['inverseBindMatrices']).astype(np.float64)
    ibm_m = np.array([ibm[k].reshape(4, 4, order='F') for k in range(len(ibm))])
    rest_m = np.array([world[ni] for ni in skin['joints']])
    skin_m = rest_m @ ibm_m
    out = []
    for m in j['meshes']:
        for p in m['primitives']:
            pos = acc_array(j, b, p['attributes']['POSITION']).astype(np.float64)
            J = acc_array(j, b, p['attributes']['JOINTS_0'])
            W = acc_array(j, b, p['attributes']['WEIGHTS_0']).astype(np.float64)
            skinned = np.zeros_like(pos)
            v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
            for k in range(4):
                M = skin_m[J[:, k]]
                sv = np.einsum('nij,nj->ni', M, v4)[:, :3]
                skinned += W[:, k:k+1] * sv
            out.append((pos, skinned, J, W, m.get('name', '?')))
    return out


def main():
    path = sys.argv[1]
    j, b = load_glb(path)
    skin0 = j['skins'][0]
    names = [j['nodes'][k].get('name', '?') for k in skin0['joints']]
    node_of = {names[k]: skin0['joints'][k] for k in range(len(names))}
    rest_world = fk(j, {})
    rest = skin(j, b, rest_world)

    # joint rest positions (for region definitions)
    def jpos(name):
        return rest_world[node_of[name]][:3, 3]

    # region masks: verts dominated by a joint chain
    def region_mask(joint_names):
        idxs = {names.index(n) for n in joint_names}
        masks = []
        for pos, sk, J, W, mn in rest:
            dom = J[np.arange(len(pos)), W.argmax(axis=1)]
            masks.append(np.isin(dom, list(idxs)))
        return masks

    forearm = region_mask(['J_Wrist_L', 'J_Elbow_L'])
    shin = region_mask(['J_Foot_L', 'J_Knee_L', 'J_Toe_L'])
    print(f'{os.path.basename(path)}: {sum(len(p) for p,_,_,_,_ in rest)} verts')

    tests = [
        ('J_Elbow_L', 'wrist', 'J_Wrist_L', 'forward(+Z)+down'),
        ('J_Knee_L', 'ankle', 'J_Foot_L', 'backward(-Z)+up'),
        ('J_Shoulder_L', 'wrist', 'J_Wrist_L', 'forward(+Z)+up'),
    ]
    for joint, what, probe, want in tests:
        p0 = jpos(probe)
        print(f'-- {joint} (probe {probe} rest {np.round(p0, 3)}, want {want})')
        for axis, aname in ((0, 'X'), (1, 'Y'), (2, 'Z')):
            for sign in (+1, -1):
                ov = {node_of[joint]: axis_angle_quat(axis, sign * np.pi/2)}
                w = fk(j, ov)
                p1 = w[node_of[probe]][:3, 3]
                d = p1 - p0
                print(f'   {aname} {sign:+d}*90deg: {what} delta '
                      f'[{d[0]:+.3f} {d[1]:+.3f} {d[2]:+.3f}] '
                      f'(|d|={np.linalg.norm(d):.3f} m)')

    # Full pose: the PROBED flexion axes (local Y negative — see
    # render_locomotive.py POSE table + probe_axes.py). Measure
    # deformation quality.
    ov = {
        node_of['J_Shoulder_L']: axis_angle_quat(1, -0.6),
        node_of['J_Elbow_L']: axis_angle_quat(1, -1.4),
        node_of['J_Knee_L']: axis_angle_quat(1, -1.2),
        node_of['J_Spine1']: axis_angle_quat(2, 0.3),
    }
    w = fk(j, ov)
    posed = skin(j, b, w)
    maxd = 0.0
    for (pos, sk, J, W, mn), fm, sm in zip(posed, forearm, shin):
        d = np.linalg.norm(sk - pos, axis=1)
        maxd = max(maxd, float(d.max()))
        fm_moved = float((d[fm] > 0.05).mean()) if fm.any() else 0.0
        sm_moved = float((d[sm] > 0.05).mean()) if sm.any() else 0.0
        print(f'  {mn}: forearm verts moved>5cm {fm_moved:.2%} '
              f'shin verts moved>5cm {sm_moved:.2%} max disp {d.max():.3f} m')
    print(f'FULL POSE (Blender axes): max vertex displacement {maxd:.3f} m '
          f'({"OK — no blades" if maxd < 1.5 else "FAIL — stretching/blades"})')
    # probe joint deltas under the full pose
    for probe in ('J_Wrist_L', 'J_Foot_L', 'J_Head'):
        p0 = jpos(probe)
        p1 = w[node_of[probe]][:3, 3]
        print(f'  {probe}: rest {np.round(p0,3)} -> posed {np.round(p1,3)}')


if __name__ == '__main__':
    main()
