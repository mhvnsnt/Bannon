#!/usr/bin/env python3
"""Strip static-`vector` (joint 0) weights from 2K-converted GLBs.

Same defect Batch A fixed with repair_skin.py (2026-11-21): the fixed
converter leaves real weight on the static `vector` bone on some meshes
(Miz '26 M_L_Kneepad, Vince '98 M_Shoes — up to 100% of a vert's
weight). Those verts freeze at bind pose while the skeleton moves.

Fix: zero the vector weights, renormalize rows to sum 1.0. Rows left
with no weight take the joints/weights of their nearest valid vert in
the same primitive (nearest-valid-neighbor fill). No smoothing, no
other weight changes.

Usage: python3 strip_vector.py <glb> [glb ...]
"""
import json
import struct
import sys

import numpy as np
from scipy.spatial import cKDTree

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
        skin = js["skins"][0]
        jnames = [js["nodes"][j].get("name") for j in skin["joints"]]
        vec = {i for i, nm in enumerate(jnames)
               if nm and nm.lower() == "vector"}
        if not vec:
            print(f"{path}: no vector joint — skip")
            continue
        n_stripped = n_filled = 0
        for m in js["meshes"]:
            for pr in m["primitives"]:
                at = pr["attributes"]
                if "JOINTS_0" not in at or "WEIGHTS_0" not in at:
                    continue
                J = acc_arr(js, bbin, at["JOINTS_0"]).astype(np.int64)
                W = acc_arr(js, bbin, at["WEIGHTS_0"]).astype(np.float64)
                has_vec = np.isin(J, list(vec)) & (W > 1e-6)
                if not has_vec.any():
                    continue
                n_stripped += int(has_vec.sum())
                W = np.where(np.isin(J, list(vec)), 0.0, W)
                sums = W.sum(axis=1)
                empty = sums <= 1e-6
                if empty.any():
                    pos = acc_arr(js, bbin,
                                  at["POSITION"]).astype(np.float64)
                    valid = ~empty
                    tree = cKDTree(pos[valid])
                    _, nn = tree.query(pos[empty], workers=-1)
                    src = np.where(valid)[0][nn]
                    J[empty] = J[src]
                    W[empty] = W[src]
                    n_filled += int(empty.sum())
                    sums = W.sum(axis=1)
                W = W / sums[:, None]
                write_arr(js, bbin, at["JOINTS_0"],
                          J.astype(DT[js["accessors"][at["JOINTS_0"]]
                                      ["componentType"]]))
                write_arr(js, bbin, at["WEIGHTS_0"],
                          W.astype(np.float32))
        write_glb(js, bbin, path)
        print(f"{path}: stripped {n_stripped} vector slots, "
              f"filled {n_filled} emptied rows")


if __name__ == "__main__":
    main()
