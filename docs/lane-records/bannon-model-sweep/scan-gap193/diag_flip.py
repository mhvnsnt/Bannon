#!/usr/bin/env python3
"""diag_flip.py — flipped-frame rig proof for a GLB (numpy, no Blender).

Checks: J_Head/J_Hips/J_Foot world bind positions (flipped frame has
J_Head y~0.40 vs canonical ~1.78), mesh head y-range, and IBM x bind = I
consistency per joint.
Usage: diag_flip.py <glb-path>
"""
import json, struct, sys
import numpy as np


def acc_array(gltf, bin_data, idx):
    a = gltf["accessors"][idx]
    bv = gltf["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[a["type"]]
    dt = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
          5125: np.uint32, 5126: np.float32}[a["componentType"]]
    arr = np.frombuffer(bin_data, dtype=dt, count=a["count"] * ncomp, offset=off)
    if a["type"] == "MAT4":
        # glTF MAT4 accessors are COLUMN-major: a C-order reshape reads
        # the TRANSPOSE. Transpose back — without this every file
        # (including the canonical referee_2_00) reports 163/175 IBM
        # failures. Fixed 2026-11-24 (rig_b lane).
        return arr.reshape(a["count"], 4, 4).transpose(0, 2, 1).astype(np.float64)
    return arr.reshape(a["count"], ncomp).astype(np.float64)


def node_matrix(n):
    if "matrix" in n:
        return np.array(n["matrix"], dtype=np.float64).reshape(4, 4).T
    T = np.eye(4); R = np.eye(4); S = np.eye(4)
    if "translation" in n:
        T[:3, 3] = n["translation"]
    if "rotation" in n:
        x, y, z, w = n["rotation"]
        R[:3, :3] = np.array([
            [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
            [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
            [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    if "scale" in n:
        S[:3, :3] = np.diag(n["scale"])
    return T @ R @ S


def main(path):
    data = open(path, "rb").read()
    clen, _ = struct.unpack("<II", data[12:20])
    gltf = json.loads(data[20:20 + clen])
    blen, _ = struct.unpack("<II", data[20 + clen:28 + clen])
    bin_data = data[28 + clen:28 + clen + blen]
    nodes = gltf["nodes"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    world = {}

    def get_world(i):
        if i in world:
            return world[i]
        m = node_matrix(nodes[i])
        if i in parent:
            m = get_world(parent[i]) @ m
        world[i] = m
        return m

    for i in range(len(nodes)):
        get_world(i)
    sk = gltf["skins"][0]
    joints = sk["joints"]
    ibms = acc_array(gltf, bin_data, sk["inverseBindMatrices"])
    print(f"joints: {len(joints)}")
    for name in ("J_Head", "J_Neck", "J_Hips", "J_Foot_L", "J_Foot_R",
                 "J_Shoulder_L", "J_Wrist_L"):
        for ni in joints:
            if nodes[ni].get("name") == name:
                p = world[ni][:3, 3]
                print(f"  bind {name}: world pos=({p[0]:.3f},{p[1]:.3f},{p[2]:.3f})")
    bad = 0; worst = 0.0
    for ji, ni in enumerate(joints):
        err = np.abs(ibms[ji] @ world[ni] - np.eye(4)).max()
        worst = max(worst, err)
        if err > 1e-3:
            bad += 1
    print(f"IBM x bind != I: {bad}/{len(joints)} joints, worst err {worst:.3f}")
    for m in gltf["meshes"]:
        if m["name"] in ("M_Head", "M_Body"):
            prim = m["primitives"][0]
            pos = acc_array(gltf, bin_data, prim["attributes"]["POSITION"])
            print(f"  mesh {m['name']}: y[{pos[:,1].min():.2f},{pos[:,1].max():.2f}]")


if __name__ == "__main__":
    main(sys.argv[1])
