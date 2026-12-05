#!/usr/bin/env python3
"""diag_fixed.py — CORRECTED flipped-frame diagnostic.

diag_flip.py in scan-gap193 reads MAT4 IBM accessors as row-major
(C-order reshape), but glTF stores MAT4 column-major — so it reports
163/175 IBM failures on EVERY file, including known-good canonical
ones (referee_2_00). This version reads MAT4 correctly (transpose
after C-order reshape) and reports the true IBM x bind = I state,
plus joint bind positions and the derived flip constant C.
Usage: diag_fixed.py <glb> [glb ...]
"""
import json, struct, sys
import numpy as np


def load(path):
    data = open(path, "rb").read()
    clen, _ = struct.unpack("<II", data[12:20])
    gltf = json.loads(data[20:20 + clen])
    blen, _ = struct.unpack("<II", data[20 + clen:28 + clen])
    return gltf, data[28 + clen:28 + clen + blen]


def acc_array(gltf, bin_data, idx):
    a = gltf["accessors"][idx]
    bv = gltf["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[a["type"]]
    dt = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
          5125: np.uint32, 5126: np.float32}[a["componentType"]]
    arr = np.frombuffer(bin_data, dtype=dt, count=a["count"] * ncomp,
                        offset=off)
    if a["type"] == "MAT4":
        # glTF MAT4 is COLUMN-major: transpose after C-order reshape.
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


def diagnose(path):
    gltf, bin_data = load(path)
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
    pos = {}
    for ni in joints:
        pos[nodes[ni].get("name")] = world[ni][:3, 3]
    bad = 0; worst = 0.0
    for ji, ni in enumerate(joints):
        err = np.abs(ibms[ji] @ world[ni] - np.eye(4)).max()
        worst = max(worst, err)
        if err > 1e-3:
            bad += 1
    return {"joints": len(joints), "pos": pos, "ibm_bad": bad,
            "ibm_worst": worst}


def main():
    for path in sys.argv[1:]:
        d = diagnose(path)
        print(f"== {path}")
        print(f"  joints: {d['joints']}")
        for name in ("J_Head", "J_Neck", "J_Hips", "J_Foot_L", "J_Foot_R",
                     "J_Shoulder_L", "J_Wrist_L", "J_Knee_L"):
            if name in d["pos"]:
                p = d["pos"][name]
                print(f"  bind {name}: ({p[0]:+.3f},{p[1]:+.3f},{p[2]:+.3f})")
        print(f"  IBM x bind != I (spec-correct): {d['ibm_bad']}/{d['joints']}, "
              f"worst err {d['ibm_worst']:.6f}")


if __name__ == "__main__":
    main()
