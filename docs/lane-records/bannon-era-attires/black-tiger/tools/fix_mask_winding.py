#!/usr/bin/env python3
"""Fix YOBJ strip-parity winding on the DIMMA mask meshes.

The w4-2k19 yobj_to_gltf.py strip->triangle conversion flips ~49% of the
mask triangles (first 16 flags are a perfect 1010... alternation — the
strip-parity class A5 exists to catch). The stored per-vertex normals are
the author's correct outward normals, so: for each triangle whose
geometric normal disagrees with the mean vertex normal (dot < 0), swap
indices 1 and 2. Vertex normals are kept as-is.

Rewrites the index accessor bytes in place (same size, same offsets).
"""
import json
import struct
import sys

import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}
TARGETS = ("sub00_yCS_trans", "sub01_yCS_trans")


def load_glb(path):
    data = bytearray(open(path, "rb").read())
    magic, version, _t = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and version == 2, path
    jlen, _jt = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blen, _bt = struct.unpack("<II", data[off:off + 8])
    bin_off = off + 8
    return js, data, bin_off


def acc_view(js, data, bin_off, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    off = bin_off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"] * NCOMP[a["type"]]
    return np.frombuffer(data, dtype=DT[a["componentType"]], count=n,
                         offset=off).reshape(a["count"], NCOMP[a["type"]])


def main():
    src, dst = sys.argv[1], sys.argv[2]
    js, data, bin_off = load_glb(src)
    total_flipped = 0
    for mesh in js["meshes"]:
        if mesh["name"] not in TARGETS:
            continue
        pr = mesh["primitives"][0]
        pos = acc_view(js, data, bin_off,
                       pr["attributes"]["POSITION"]).astype(np.float64)
        nrm = acc_view(js, data, bin_off,
                       pr["attributes"]["NORMAL"]).astype(np.float64)
        idx_acc = js["accessors"][pr["indices"]]
        bv = js["bufferViews"][idx_acc["bufferView"]]
        off = bin_off + bv.get("byteOffset", 0) + idx_acc.get("byteOffset", 0)
        n = idx_acc["count"]
        idx = np.frombuffer(data, dtype=DT[idx_acc["componentType"]],
                            count=n, offset=off).reshape(-1, 3).copy()
        v0, v1, v2 = pos[idx[:, 0]], pos[idx[:, 1]], pos[idx[:, 2]]
        geo = np.cross(v1 - v0, v2 - v0)
        gn = geo / np.maximum(np.linalg.norm(geo, axis=1, keepdims=True), 1e-12)
        vn = (nrm[idx[:, 0]] + nrm[idx[:, 1]] + nrm[idx[:, 2]]) / 3
        vn = vn / np.maximum(np.linalg.norm(vn, axis=1, keepdims=True), 1e-12)
        flip = (gn * vn).sum(1) < 0
        idx[flip] = idx[flip][:, [0, 2, 1]]
        # write back in place
        raw = idx.reshape(-1).astype(DT[idx_acc["componentType"]]).tobytes()
        data[off:off + len(raw)] = raw
        print(f"  {mesh['name']}: flipped {int(flip.sum())}/{len(idx)} tris")
        total_flipped += int(flip.sum())
    open(dst, "wb").write(bytes(data))
    print(f"wrote {dst} ({len(data)} bytes), {total_flipped} tris flipped")


if __name__ == "__main__":
    main()
