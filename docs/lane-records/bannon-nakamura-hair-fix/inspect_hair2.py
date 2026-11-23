#!/usr/bin/env python3
"""Finer hair analysis: where is the X>=0 (shaved-side) hair, where is
the long lock, and where is the J_Hair joint?"""
import json
import struct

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
gltf, buf = read_glb(NOAH)
hair = next(m for m in gltf["meshes"] if m["name"] == "M_Hair")
prim = hair["primitives"][0]
pos = acc_array(gltf, buf, prim["attributes"]["POSITION"]).astype(float)
idx = acc_array(gltf, buf, prim["indices"]).reshape(-1, 3)

# X>=0 side: max X per Y band + Z range (is it side hair or back/top?)
print("X>=0 hair verts: max X and Z range per Y band")
for lo, hi in ((1.85, 1.98), (1.75, 1.85), (1.65, 1.75), (1.55, 1.65), (1.50, 1.55)):
    sel = (pos[:, 0] >= 0) & (pos[:, 1] >= lo) & (pos[:, 1] < hi)
    if sel.sum():
        print("  Y %.2f..%.2f: n=%4d Xmax=%.3f Z %.3f..%.3f" % (
            lo, hi, sel.sum(), pos[sel, 0].max(),
            pos[sel, 2].min(), pos[sel, 2].max()))
    else:
        print("  Y %.2f..%.2f: n=0" % (lo, hi))

# X<0 side: min X per Y band + Z range (the long lock)
print("X<0 hair verts: min X and Z range per Y band")
for lo, hi in ((1.85, 1.98), (1.75, 1.85), (1.65, 1.75), (1.55, 1.65), (1.50, 1.55)):
    sel = (pos[:, 0] < 0) & (pos[:, 1] >= lo) & (pos[:, 1] < hi)
    print("  Y %.2f..%.2f: n=%4d Xmin=%.3f Z %.3f..%.3f" % (
        lo, hi, sel.sum(), pos[sel, 0].min(),
        pos[sel, 2].min(), pos[sel, 2].max()))

# candidate mirror selection: triangles whose centroid is X < -0.02, Y < 1.88
cen = pos[idx].mean(axis=1)
sel_tri = (cen[:, 0] < -0.02) & (cen[:, 1] < 1.88)
used = np.unique(idx[sel_tri])
print("\nmirror candidate: %d tris (of %d), %d verts used" % (
    sel_tri.sum(), len(idx), len(used)))
print("  selected verts Y %.3f..%.3f X %.3f..%.3f Z %.3f..%.3f" % (
    pos[used, 1].min(), pos[used, 1].max(), pos[used, 0].min(),
    pos[used, 0].max(), pos[used, 2].min(), pos[used, 2].max()))
# how many of the selected verts are shared with unselected tris?
sel_set = set(idx[sel_tri].ravel().tolist())
unsel = np.unique(idx[~sel_tri])
shared = len(sel_set.intersection(set(unsel.tolist())))
print("  verts shared with unselected tris: %d (seam verts)" % shared)

# J_Hair joint: index in skin joints + node transform + parent
joints = gltf["skins"][0]["joints"]
jnames = [gltf["nodes"][j].get("name") for j in joints]
ji = jnames.index("J_Hair")
node = gltf["nodes"][joints[ji]]
print("\nJ_Hair: skin-joint index %d, node %d, name %r" % (
    ji, joints[ji], node.get("name")))
print("  translation %s rotation %s" % (
    node.get("translation"), node.get("rotation")))
# parent of J_Hair node
for ni, nd in enumerate(gltf["nodes"]):
    if "children" in nd and joints[ji] in nd["children"]:
        print("  parent node %d %r" % (ni, nd.get("name")))
# Hair_b11 root parent (do the hair chains hang off J_Hair?)
for nm in ("Hair_b11", "Hair_b05", "Hair_b04", "Hair_b10"):
    if nm in jnames:
        nj = joints[jnames.index(nm)]
        for ni, nd in enumerate(gltf["nodes"]):
            if "children" in nd and nj in nd["children"]:
                print("  %s parent: %r" % (nm, nd.get("name")))
