#!/usr/bin/env python3
"""Coverage analysis: for each M_Head vertex on the X>=0 (mirrored)
side, how far is the nearest M_Hair vertex? Exposed scalp = head verts
with no hair within ~1.5 cm. Prints the exposed band (Y range, X/Z) so
the mirror selection can be tuned to cover it."""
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


import sys
gltf, buf = read_glb(sys.argv[1] if len(sys.argv) > 1 else
    "/home/hatch/workspace/bannon-nakamura-hair-fix/raja_era_koc2_v6.glb")
head = next(m for m in gltf["meshes"] if m["name"] == "M_Head")
hp = acc_array(gltf, buf, head["primitives"][0]["attributes"]["POSITION"]
               ).astype(float)
hair = next(m for m in gltf["meshes"] if m["name"] == "M_Hair")
ep = acc_array(gltf, buf, hair["primitives"][0]["attributes"]["POSITION"]
               ).astype(float)

# head verts on the X>=0 side, above the jaw (Y > 1.70), excluding the
# face front (Z > 0.05 is face/forehead — hair never covers it) and the
# very top (Y > 1.93 is crown, covered).
side = (hp[:, 0] >= 0.02) & (hp[:, 1] > 1.70) & (hp[:, 1] < 1.95) \
    & (hp[:, 2] < 0.06)
pts = hp[side]
print("head side verts (X>=0.02, Y 1.70-1.95, Z<0.06): %d" % len(pts))
# nearest-hair distance (chunked; hair is 9k verts)
dmin = np.full(len(pts), 1e9)
for i in range(0, len(pts), 512):
    d = np.linalg.norm(pts[i:i + 512, None, :] - ep[None, :, :], axis=2)
    dmin[i:i + 512] = d.min(axis=1)
for thresh in (0.010, 0.015, 0.020):
    ex = pts[dmin > thresh]
    print("exposed (>%.0fmm from any hair): %d verts" % (
        thresh * 1000, len(ex)))
    if len(ex):
        print("  Y %.3f..%.3f X %.3f..%.3f Z %.3f..%.3f" % (
            ex[:, 1].min(), ex[:, 1].max(), ex[:, 0].min(), ex[:, 0].max(),
            ex[:, 2].min(), ex[:, 2].max()))
# same for the X<0 side (control — the original lock side)
side0 = (hp[:, 0] <= -0.02) & (hp[:, 1] > 1.70) & (hp[:, 1] < 1.95) \
    & (hp[:, 2] < 0.06)
pts0 = hp[side0]
dmin0 = np.full(len(pts0), 1e9)
for i in range(0, len(pts0), 512):
    d = np.linalg.norm(pts0[i:i + 512, None, :] - ep[None, :, :], axis=2)
    dmin0[i:i + 512] = d.min(axis=1)
print("control X<0 side: %d verts, exposed (>15mm): %d" % (
    len(pts0), int((dmin0 > 0.015).sum())))
