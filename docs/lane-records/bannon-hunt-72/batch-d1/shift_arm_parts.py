#!/usr/bin/env python3
"""Shift the VPW2 trios' upper-arm/forearm parts inward to the pivots.

Root cause (measured on Saito): the VPW2 arm parts sit OUTBOARD of Cody's
skeleton pivots — the upper arm's inner end is 5.5 cm outside the shoulder
pivot (X 0.255 vs 0.200), the forearm's inner end 5.9 cm outside the elbow
pivot (X 0.531 vs 0.472). Under rotation each part swings on that lever
arm and a gap opens at the shoulder/elbow, even with rigid weights. The
fix shifts each part along X until its inner end coincides with its pivot
(upper arm -> shoulder, forearm -> elbow). Part lengths, total arm reach,
and height are unchanged; the parts just overlap more at the joints (right
for rigid segmented parts). Weights are untouched (they ride on the verts).

Parts are identified by bounding box (not prim index): the upper arm is
the prim spanning X ~0.25..0.67 (left) with Y ~1.5..1.72; the forearm
spans X ~0.53..0.88 with Y ~1.47..1.66. Pivots are read from the skin's
inverse bind matrices. Legs already align (thigh top vs hip, shin top vs
knee) and are not touched.

Usage: python3 shift_arm_parts.py <glb> [glb ...]
"""
import json
import struct
import sys

import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}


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
    # keep the POSITION min/max honest
    if arr.shape[1] == 3:
        a["min"] = [float(v) for v in arr.min(axis=0)]
        a["max"] = [float(v) for v in arr.max(axis=0)]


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


def joint_pos(js, bbin, name):
    nodes = js["nodes"]
    skin = js["skins"][0]
    ibm = acc_arr(js, bbin, skin["inverseBindMatrices"]).reshape(-1, 4, 4)
    for ji, jn in enumerate(skin["joints"]):
        if nodes[jn].get("name") == name:
            return np.linalg.inv(ibm[ji].T)[:3, 3]
    raise KeyError(name)


def main():
    for path in sys.argv[1:]:
        js, bbin = load_glb(path)
        shoulder = joint_pos(js, bbin, "J_Shoulder_L")[0]  # +X (left)
        elbow = joint_pos(js, bbin, "J_Elbow_L")[0]
        print(f"{path}: shoulder X={shoulder:.3f} elbow X={elbow:.3f}")
        m = js["meshes"][0]
        n_shifted = 0
        for pi, pr in enumerate(m["primitives"]):
            pos = acc_arr(js, bbin, pr["attributes"]["POSITION"]).astype(np.float64)
            xmin, xmax = pos[:, 0].min(), pos[:, 0].max()
            ymin, ymax = pos[:, 1].min(), pos[:, 1].max()
            xext = xmax - xmin
            # left upper arm: X ~0.25..0.67 (extent ~0.42), Y ~1.5..1.72
            # left forearm:  X ~0.53..0.88 (extent ~0.35), Y ~1.47..1.66
            # (the hand has a similar X range to the forearm but extent
            # ~0.16 — the extent test keeps it out)
            side = 0
            if 0.2 < xmin < 0.30 and xext > 0.35 and ymin > 1.45 and ymax > 1.65:
                side, pivot = +1, shoulder  # left upper arm
            elif 0.45 < xmin < 0.60 and xext > 0.25 and 1.40 < ymin < 1.50 and ymax < 1.70:
                side, pivot = +1, elbow  # left forearm
            elif -0.30 < xmax < -0.2 and xext > 0.35 and ymin > 1.45 and ymax > 1.65:
                side, pivot = -1, shoulder  # right upper arm
            elif -0.60 < xmax < -0.45 and xext > 0.25 and 1.40 < ymin < 1.50 and ymax < 1.70:
                side, pivot = -1, elbow  # right forearm
            else:
                continue
            inner = xmin if side > 0 else xmax
            target = side * pivot
            dx = target - inner
            assert abs(dx) < 0.12, f"prim {pi}: shift {dx:.3f} too big"
            pos[:, 0] += dx
            write_arr(js, bbin, pr["attributes"]["POSITION"],
                      pos.astype(np.float32))
            n_shifted += 1
            print(f"  prim {pi}: {'L' if side > 0 else 'R'} "
                  f"{'upper-arm' if pivot == shoulder else 'forearm'} "
                  f"shift X {dx*1000:+.1f} mm")
        assert n_shifted == 4, f"expected 4 arm parts, shifted {n_shifted}"
        write_glb(js, bbin, path)
        print(f"wrote {path}")


if __name__ == "__main__":
    main()
