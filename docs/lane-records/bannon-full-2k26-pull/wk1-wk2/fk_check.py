#!/usr/bin/env python3
"""FK a converted WK GLB's skeleton and print key joint world positions.

Validates the bone rest orientations (Euler order) and the coordinate
map: a correct skeleton puts the head ~1.6 m up, hands at ~+/-0.8 m x,
feet near y=0. A wrong Euler order crumples the limbs.
Usage: fk_check.py <glb>
"""
import json, math, struct, sys
import numpy as np


def load_glb(path):
    data = open(path, 'rb').read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20 + clen])
    return j


def quat_to_mat(q):
    x, y, z, w = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def main():
    j = load_glb(sys.argv[1])
    nodes = j['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    world = {}

    def compute(i):
        if i in world:
            return world[i]
        n = nodes[i]
        t = np.array(n.get('translation', [0, 0, 0]), dtype=float)
        r = quat_to_mat(n.get('rotation', [0, 0, 0, 1]))
        M = np.eye(4)
        M[:3, :3] = r
        M[:3, 3] = t
        if i in parent:
            M = compute(parent[i]) @ M
        world[i] = M
        return M

    for i in range(len(nodes)):
        compute(i)
    names = {}
    for i, n in enumerate(nodes):
        if 'name' in n:
            names[n['name']] = i
    print(f"{'joint':22s} {'x':>7s} {'y':>7s} {'z':>7s}")
    for name in ['null', 'Bip', 'Bip Pelvis', 'Bip Spine', 'Bip Spine1',
                 'Bip Neck', 'Bip Head', 'Bip HeadNub',
                 'Bip L Thigh', 'Bip L Calf', 'Bip L Foot', 'Bip L Toe0',
                 'Bip R Thigh', 'Bip R Calf', 'Bip R Foot', 'Bip R Toe0',
                 'Bip L Clavicle', 'Bip L UpperArm', 'Bip L Forearm',
                 'Bip L Hand', 'Bip L Finger2',
                 'Bip R Clavicle', 'Bip R UpperArm', 'Bip R Forearm',
                 'Bip R Hand', 'Bip R Finger2']:
        if name in names:
            p = world[names[name]][:3, 3]
            print(f'{name:22s} {p[0]:7.3f} {p[1]:7.3f} {p[2]:7.3f}')
    # mesh bounds
    import collections
    mn = [1e9] * 3
    mx = [-1e9] * 3
    for a in j['accessors']:
        if a.get('type') == 'VEC3' and 'min' in a and 'max' in a:
            # POSITION accessors are the ones with big ranges; just
            # take the union of all VEC3 min/max as an approximation
            pass
    # use mesh POSITION accessor min/max properly
    for m in j['meshes']:
        for p in m['primitives']:
            a = j['accessors'][p['attributes']['POSITION']]
            for k in range(3):
                mn[k] = min(mn[k], a['min'][k])
                mx[k] = max(mx[k], a['max'][k])
    print(f"mesh bounds X[{mn[0]:.2f},{mx[0]:.2f}] "
          f"Y[{mn[1]:.2f},{mx[1]:.2f}] Z[{mn[2]:.2f},{mx[2]:.2f}]")
    print(f"height: {mx[1] - mn[1]:.3f} m")


if __name__ == '__main__':
    main()
