#!/usr/bin/env python3
"""Read inverse bind matrices from a GLB and compute the TRUE bind pose
(joint world matrix = inverse(IBM)). Compares against plain-TRS FK.
Usage: python3 ibm_bind_check.py <glb>
"""
import json, struct, sys

def load_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, "not a GLB"
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20+clen])
    off = 20 + clen
    blen, btype = struct.unpack('<II', data[off:off+8])
    binchunk = data[off+8:off+8+blen]
    return j, binchunk

def read_accessor(j, binchunk, idx):
    acc = j['accessors'][idx]
    bv = j['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    comp = {5126: ('f', 4), 5123: ('H', 2), 5125: ('I', 4), 5121: ('B', 1)}[acc['componentType']]
    ncomp = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[acc['type']]
    stride = bv.get('byteStride', comp[1] * ncomp)
    out = []
    for i in range(acc['count']):
        vals = struct.unpack_from('<' + comp[0]*ncomp, binchunk, off + i*stride)
        out.append(vals)
    return out

def mat4_inv(m):
    # m is 16 floats, column-major (glTF). Invert via adjugate.
    a = [[m[c*4+r] for c in range(4)] for r in range(4)]  # row-major
    # Gauss-Jordan
    n = 4
    aug = [row[:] + [1.0 if i == j else 0.0 for j in range(n)] for i, row in enumerate(a)]
    for col in range(n):
        piv = max(range(col, n), key=lambda r: abs(aug[r][col]))
        aug[col], aug[piv] = aug[piv], aug[col]
        d = aug[col][col]
        aug[col] = [x / d for x in aug[col]]
        for r in range(n):
            if r != col and aug[r][col] != 0:
                f = aug[r][col]
                aug[r] = [aug[r][k] - f * aug[col][k] for k in range(2*n)]
    return [aug[r][c] for r in range(n) for c in range(n)]  # row-major inverse

def main():
    j, binchunk = load_glb(sys.argv[1])
    nodes = j.get('nodes', [])
    skin = j['skins'][0]
    joints = skin['joints']
    ibms = read_accessor(j, binchunk, skin['inverseBindMatrices'])
    print(f"{len(ibms)} IBMs for {len(joints)} joints")
    print(f"{'joint':16s} {'bind X':>8s} {'bind Y':>8s} {'bind Z':>8s}")
    bind_pos = {}
    for ji, nidx in enumerate(joints):
        name = nodes[nidx].get('name', f'node{nidx}')
        inv = mat4_inv(ibms[ji])
        # translation = last column of row-major inverse
        pos = (inv[3], inv[7], inv[11])
        bind_pos[name] = pos
    for name in ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
                 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
                 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
                 'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
                 'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R']:
        p = bind_pos.get(name)
        if p:
            print(f"{name:16s} {p[0]:8.3f} {p[1]:8.3f} {p[2]:8.3f}")
    hips = bind_pos['J_Hips']; head = bind_pos['J_Head']; foot = bind_pos['J_Foot_L']
    print()
    print(f"hips Y={hips[1]:.3f} head Y={head[1]:.3f} foot Y={foot[1]:.3f}")
    if head[1] > hips[1] > foot[1]:
        print("VERDICT: TRUE bind pose (from IBMs) is UPRIGHT")
    else:
        print("VERDICT: TRUE bind pose (from IBMs) is also inverted/sideways")
    # also print the full bind Y range
    ys = [p[1] for p in bind_pos.values()]
    print(f"bind Y range across all joints: {min(ys):.3f} .. {max(ys):.3f}")

if __name__ == '__main__':
    main()
