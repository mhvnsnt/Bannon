#!/usr/bin/env python3
"""Inspect the NOAH base M_Hair mesh: side distribution, skinning joints,
and the KoC2 hair prim (backup option). Decides the restyle approach."""
import json
import struct
import sys

import numpy as np

FMT = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}
NP = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
      5125: np.uint32, 5126: np.float32}


def read_glb(path):
    d = open(path, "rb").read()
    jl = struct.unpack("<I", d[12:16])[0]
    gltf = json.loads(d[20:20 + jl])
    bo = 20 + jl
    bl = struct.unpack("<I", d[bo:bo + 4])[0]
    return gltf, bytearray(d[bo + 8:bo + 8 + bl])


def acc_array(gltf, buf, ai):
    a = gltf["accessors"][ai]
    bv = gltf["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"] * NC[a["type"]] * struct.calcsize(FMT[a["componentType"]])
    raw = bytes(buf[off:off + n])
    return np.frombuffer(raw, dtype=NP[a["componentType"]]).reshape(
        a["count"], NC[a["type"]])


NOAH = "/home/hatch/workspace/bannon-nakamura-noah-swap/noah_base.glb"
KOC2 = "/home/hatch/workspace/creator-koc2-renders/glb_fullcolor/shinsuke-nakamura.glb"

gltf, buf = read_glb(NOAH)
hair = next(m for m in gltf["meshes"] if m["name"] == "M_Hair")
prim = hair["primitives"][0]
pos = acc_array(gltf, buf, prim["attributes"]["POSITION"]).astype(float)
print("M_Hair: %d verts, %d tris" % (len(pos), len(acc_array(gltf, buf, prim["indices"])) // 3))
print("  bounds X %.3f..%.3f Y %.3f..%.3f Z %.3f..%.3f" % (
    pos[:, 0].min(), pos[:, 0].max(), pos[:, 1].min(), pos[:, 1].max(),
    pos[:, 2].min(), pos[:, 2].max()))
print("  attrs: %s" % sorted(prim["attributes"].keys()))

# head mesh bounds (mirror plane = head center X)
head = next(m for m in gltf["meshes"] if m["name"] in ("M_Head", "M_H_Head", "M_Face"))
hp = acc_array(gltf, buf, head["primitives"][0]["attributes"]["POSITION"]).astype(float)
print("head mesh %s: X %.3f..%.3f (center %.4f) Y %.3f..%.3f" % (
    head["name"], hp[:, 0].min(), hp[:, 0].max(),
    (hp[:, 0].min() + hp[:, 0].max()) / 2, hp[:, 1].min(), hp[:, 1].max()))

# side distribution by Y band
print("\nverts by X side and Y band (X<0 vs X>0):")
for lo, hi in ((1.90, 1.98), (1.80, 1.90), (1.70, 1.80), (1.60, 1.70), (1.50, 1.60)):
    band = (pos[:, 1] >= lo) & (pos[:, 1] < hi)
    n_neg = int(((pos[:, 0] < 0) & band).sum())
    n_pos = int(((pos[:, 0] >= 0) & band).sum())
    print("  Y %.2f..%.2f: X<0: %4d  X>=0: %4d" % (lo, hi, n_neg, n_pos))

# skinning joints for the hair
joints = gltf["skins"][0]["joints"]
jnames = [gltf["nodes"][j].get("name") for j in joints]
j0 = acc_array(gltf, buf, prim["attributes"]["JOINTS_0"])
w0 = acc_array(gltf, buf, prim["attributes"]["WEIGHTS_0"])
from collections import Counter
c = Counter()
for v in range(len(pos)):
    for k in range(4):
        if w0[v, k] > 0:
            c[jnames[j0[v, k]]] += 1
print("\nhair skinning joints (vert-influences):")
for name, n in c.most_common(12):
    print("  %-28s %d" % (name, n))
# JOINTS_1?
if "JOINTS_1" in prim["attributes"]:
    j1 = acc_array(gltf, buf, prim["attributes"]["JOINTS_1"])
    w1 = acc_array(gltf, buf, prim["attributes"]["WEIGHTS_1"])
    c1 = Counter()
    for v in range(len(pos)):
        for k in range(4):
            if w1[v, k] > 0:
                c1[jnames[j1[v, k]]] += 1
    print("JOINTS_1 joints:")
    for name, n in c1.most_common(12):
        print("  %-28s %d" % (name, n))
else:
    print("no JOINTS_1 on hair")

# ---- KoC2 hair prim (backup) ----
g2, b2 = read_glb(KOC2)
print("\nKoC2 meshes:")
for i, m in enumerate(g2["meshes"]):
    nprim = len(m["primitives"])
    tot = 0
    for p in m["primitives"]:
        tot += len(acc_array(g2, b2, p["indices"])) // 3
    print("  [%2d] %-28s %d prims, %d tris" % (i, m.get("name"), nprim, tot))
# prim 17 per PLAN.md — find which mesh/prim that is
k = 0
for i, m in enumerate(g2["meshes"]):
    for pi, p in enumerate(m["primitives"]):
        if k == 17:
            pp = acc_array(g2, b2, p["attributes"]["POSITION"]).astype(float)
            print("\nKoC2 prim 17 = mesh %d prim %d (%s): %d verts, %d tris" % (
                i, pi, m.get("name"), len(pp),
                len(acc_array(g2, b2, p["indices"])) // 3))
            print("  bounds X %.3f..%.3f Y %.3f..%.3f Z %.3f..%.3f" % (
                pp[:, 0].min(), pp[:, 0].max(), pp[:, 1].min(), pp[:, 1].max(),
                pp[:, 2].min(), pp[:, 2].max()))
            print("  attrs: %s" % sorted(p["attributes"].keys()))
        k += 1
