#!/usr/bin/env python3
"""fix_viper_weights.py — repair the source weight defect in VIPER.glb.

ROOT CAUSE (found 2026-11-21): in the ORIGINAL VIPER.glb, ~40 hand verts
are weighted to the THIGH bones (mixamorig:LeftUpLeg / RightUpLeg).
The T-pose bake rotates only the arms, so those verts stay at the
arms-down hand position while the hand moves to the T-pose — the
connecting triangles stretch into the two brown rods seen at rest.

The bone_10/11/12 + bone_17/18/19 chains are NOT the problem: they are
children of RightHand/LeftHand (extra finger chains), so they rotate
with the arm. Only the UpLeg weights are strays.

FIX: for verts in the hand region, rename any UpLeg joint slot to the
same-side Hand joint (weights unchanged, no renormalization needed).
Left side = +Z in the original glTF frame (LeftUpLeg t.z = +0.110).

Reads the ORIGINAL (never modifies it), writes viper_weights_fixed.glb.
Usage: python3 fix_viper_weights.py
"""
import json
import struct

import numpy as np

SRC = "/home/hatch/workspace/bannon-wave3e/assets/models/VIPER.glb"
DST = "/home/hatch/workspace/anim-perfect-rigs/part-a/viper_weights_fixed.glb"


def read_glb(path):
    with open(path, "rb") as f:
        data = bytearray(f.read())
    jlen = struct.unpack("<I", data[12:16])[0]
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blen = struct.unpack("<I", data[off:off + 4])[0]
    blob_off = off + 8
    return data, js, blob_off, blen


def acc_arr(js, data, blob_off, ai):
    a = js["accessors"][ai]
    bv = js["bufferViews"][a["bufferView"]]
    off = blob_off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    stride = bv.get("byteStride")
    n = a["count"]
    comps = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[a["type"]]
    dt = {5120: "<i1", 5121: "u1", 5122: "<i2", 5123: "<u2",
          5125: "<u4", 5126: "<f4"}[a["componentType"]]
    esz = np.dtype(dt).itemsize
    if stride is None or stride == comps * esz:
        return np.frombuffer(data, dtype=dt, count=n * comps,
                             offset=off).reshape(n, comps).copy(), off
    raw = np.frombuffer(data, dtype=np.uint8, count=n * stride,
                        offset=off).reshape(n, stride)
    return (raw[:, :comps * esz].copy().view(dt).reshape(n, comps)), off


def main():
    data, js, blob_off, _ = read_glb(SRC)
    joints = js["skins"][0]["joints"]
    names = [js["nodes"][j].get("name") for j in joints]
    idx = {nm: i for i, nm in enumerate(names)}
    L_LEG = idx["mixamorig:LeftUpLeg"]
    R_LEG = idx["mixamorig:RightUpLeg"]
    L_HAND = idx["mixamorig:LeftHand"]
    R_HAND = idx["mixamorig:RightHand"]
    print(f"LeftUpLeg={L_LEG} RightUpLeg={R_LEG} "
          f"LeftHand={L_HAND} RightHand={R_HAND}")

    total_fixed = 0
    for m in js["meshes"]:
        for p in m["primitives"]:
            at = p["attributes"]
            if "JOINTS_0" not in at:
                continue
            P, _ = acc_arr(js, data, blob_off, at["POSITION"])
            J, joff = acc_arr(js, data, blob_off, at["JOINTS_0"])
            W, _ = acc_arr(js, data, blob_off, at["WEIGHTS_0"])
            P = P.astype(float)
            # Hand region in the ORIGINAL frame: hands hang at the
            # sides, Z +/-0.25..0.50, Y -0.45..0.05 (mid-thigh).
            in_hand = ((np.abs(P[:, 2]) > 0.25) & (np.abs(P[:, 2]) < 0.50)
                       & (P[:, 1] > -0.45) & (P[:, 1] < 0.05)
                       & (np.abs(P[:, 0]) < 0.30))
            fixed = 0
            for v in np.where(in_hand)[0]:
                side_left = P[v, 2] > 0
                leg = L_LEG if side_left else R_LEG
                hand = L_HAND if side_left else R_HAND
                for s in range(J.shape[1]):
                    if J[v, s] == leg and W[v, s] > 0:
                        J[v, s] = hand
                        fixed += 1
            if fixed:
                # Write the patched JOINTS_0 back into the blob in
                # place (same dtype/size — a pure index rename).
                a = js["accessors"][at["JOINTS_0"]]
                bv = js["bufferViews"][a["bufferView"]]
                stride = bv.get("byteStride")
                comps = J.shape[1]
                dt = {5121: "u1", 5123: "<u2", 5125: "<u4"}[
                    a["componentType"]]
                esz = np.dtype(dt).itemsize
                flat = J.astype(dt)
                if stride is None or stride == comps * esz:
                    data[joff:joff + flat.nbytes] = flat.tobytes()
                else:
                    for v in range(J.shape[0]):
                        o = joff + v * stride
                        data[o:o + comps * esz] = flat[v].tobytes()
                print(f"  {m.get('name', '?')}: fixed {fixed} "
                      f"UpLeg slots in the hand region")
                total_fixed += fixed
    with open(DST, "wb") as f:
        f.write(data)
    print(f"fixed {total_fixed} UpLeg slots total -> {DST}")


if __name__ == "__main__":
    main()
