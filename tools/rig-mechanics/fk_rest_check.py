#!/usr/bin/env python3
"""Compute world-space rest positions of key joints by composing node TRS
(plain glTF FK, no inverse bind matrices). Answers: is the rest pose upright?
Usage: python3 fk_rest_check.py <glb>
"""
import json, struct, sys, math

def load_glb_json(path):
    with open(path, 'rb') as f:
        magic, ver, length = struct.unpack('<III', f.read(12))
        assert magic == 0x46546C67, f"{path}: not a GLB"
        clen, ctype = struct.unpack('<II', f.read(8))
        return json.loads(f.read(clen))

def quat_to_mat(q):
    x, y, z, w = q
    return [
        [1 - 2*(y*y + z*z), 2*(x*y - z*w), 2*(x*z + y*w)],
        [2*(x*y + z*w), 1 - 2*(x*x + z*z), 2*(y*z - x*w)],
        [2*(x*z - y*w), 2*(y*z + x*w), 1 - 2*(x*x + y*y)],
    ]

def mat_mul(a, b):
    return [[sum(a[i][k]*b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]

def mat_vec(m, v):
    return [sum(m[i][k]*v[k] for k in range(3)) for i in range(3)]

def main():
    j = load_glb_json(sys.argv[1])
    nodes = j.get('nodes', [])
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    # world TRS per node
    world = {}
    def compute(nidx):
        if nidx in world:
            return world[nidx]
        n = nodes[nidx]
        R = quat_to_mat(n.get('rotation', [0, 0, 0, 1]))
        t = n.get('translation', [0, 0, 0])
        p = parent.get(nidx)
        if p is None:
            world[nidx] = (R, t)
        else:
            pR, pt = compute(p)
            world[nidx] = (mat_mul(pR, R), [pt[i] + mat_vec(pR, t)[i] for i in range(3)])
        return world[nidx]
    for i in range(len(nodes)):
        compute(i)
    by_name = {}
    for i, n in enumerate(nodes):
        by_name[n.get('name', f'node{i}')] = i
    print(f"{'joint':16s} {'world X':>8s} {'world Y':>8s} {'world Z':>8s}")
    for name in ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
                 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L', 'J_MiddleF3_L',
                 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
                 'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
                 'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R']:
        idx = by_name.get(name)
        if idx is None:
            print(f"{name:16s} MISSING")
            continue
        _, pos = world[idx]
        print(f"{name:16s} {pos[0]:8.3f} {pos[1]:8.3f} {pos[2]:8.3f}")
    # verdict
    hips = world[by_name['J_Hips']][1]
    head = world[by_name['J_Head']][1]
    foot = world[by_name['J_Foot_L']][1]
    print()
    print(f"hips Y={hips[1]:.3f} head Y={head[1]:.3f} foot Y={foot[1]:.3f}")
    if head[1] > hips[1] > foot[1]:
        print("VERDICT: UPRIGHT rest pose under plain glTF FK (head above hips above feet)")
    else:
        print("VERDICT: INVERTED or sideways rest pose under plain glTF FK")
    # also check the mesh bounding box (POSITION min/max) for the true model extents
    print()
    print("mesh POSITION bounds (from accessors, model space):")
    accs = j.get('accessors', [])
    for m in j.get('meshes', [])[:1]:
        for p in m.get('primitives', [])[:1]:
            pa = accs[p['attributes']['POSITION']]
            print(f"  min={pa.get('min')} max={pa.get('max')}")

if __name__ == '__main__':
    main()
