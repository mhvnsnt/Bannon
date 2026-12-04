#!/usr/bin/env python3
"""Rigid-assign skin weights on the VPW2 trio GLBs (one-hot dominant joint).

Why: the nearest-surface transfer + 3 cm smoothing left the VPW2 weights
too diffuse at the joints — under the standard multi-joint pose the parts
lag and separate (upper arm swings but the forearm dangles; boots gap at
the knee). VPW2 models are SEGMENTED parts (each part is rigid in the
source game), so one-hot assignment to the dominant joint is the correct
treatment: each part follows its bone as a unit. The inter-part gaps are
a source-assembly property and remain; the stretching/tearing goes away.

Only WEIGHTS_0 changes (one-hot at the argmax slot); JOINTS_0, geometry,
and textures are untouched. Row sums stay 1.0.

Usage: python3 rigid_weights.py <glb> [glb ...]
"""
import json
import struct
import sys

import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}


def load_glb(path):
    d = open(path, "rb").read()
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(d[20:20 + ln])
    off = 20 + ln
    blen, _ = struct.unpack_from("<II", d, off)
    return js, bytearray(d[off + 8:off + 8 + blen])


def acc_arr(js, bbin, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    nc = NCOMP[a["type"]]
    return np.frombuffer(bbin, dtype=DT[a["componentType"]],
                         count=n * nc, offset=o).reshape(n, nc).copy()


def write_arr(js, bbin, idx, arr):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    arr = np.ascontiguousarray(arr, dtype=DT[a["componentType"]])
    bbin[o:o + arr.nbytes] = arr.tobytes()


def align4(n):
    return (n + 3) & ~3


def write_glb(js, bbin, path):
    jb = json.dumps(js, separators=(",", ":")).encode("utf-8")
    jb += b" " * (align4(len(jb)) - len(jb))
    bin_pad = align4(len(bbin)) - len(bbin)
    bbin = bytes(bbin) + b"\x00" * bin_pad
    total = 12 + 8 + len(jb) + 8 + len(bbin)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack("<II", len(bbin), 0x004E4942))
        f.write(bbin)


def main():
    for path in sys.argv[1:]:
        js, bbin = load_glb(path)
        n_verts = n_changed = 0
        for m in js["meshes"]:
            for pr in m["primitives"]:
                at = pr["attributes"]
                if "WEIGHTS_0" not in at:
                    continue
                W = acc_arr(js, bbin, at["WEIGHTS_0"]).astype(np.float64)
                dom = W.argmax(axis=1)
                one_hot = np.zeros_like(W)
                one_hot[np.arange(len(W)), dom] = 1.0
                n_changed += int((np.abs(W - one_hot).max(axis=1) > 1e-6).sum())
                n_verts += len(W)
                write_arr(js, bbin, at["WEIGHTS_0"],
                          one_hot.astype(np.float32))
        write_glb(js, bbin, path)
        print(f"{path}: rigid-assigned {n_verts} verts "
              f"({n_changed} changed)")


if __name__ == "__main__":
    main()
