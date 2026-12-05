#!/usr/bin/env python3
"""probe_facing.py — stride-aware facing probe (v1+v2 combined).

U5's probes ignored byteStride (michiko02 POSITION is interleaved,
byteStride 8); this one honors it. v1: foot-vs-ankle dominant axis.
v2: shoulder band picks the lateral axis, foot-vs-ankle picks the sign
along the facing axis. Prints one JSON line per file:
  {name, v1, v2, agree_axis, facing, blender_cam, side}
facing = v2 when the v2 shoulder ratio is strong (>=1.5), else v1.
side=true when v1/v2 disagree on axis (render a side view too).
Usage: probe_facing.py <glb...> ; writes facing.json next to first arg
if --out is given, else prints JSON lines.
"""
import argparse
import json
import os
import struct
import sys

import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32,
      5121: np.uint8, 5120: np.int8, 5122: np.int16}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}
GLTF2BLENDER = {"X": (1, 0), "-X": (-1, 0), "Z": (0, -1), "-Z": (0, 1)}


def load(path):
    data = open(path, "rb").read()
    jlen = struct.unpack("<I", data[12:16])[0]
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = b""
    if off < len(data):
        blen = struct.unpack("<I", data[off:off + 4])[0]
        bin_data = data[off + 8:off + 8 + blen]
    return js, bin_data


def positions(js, bin_data):
    outs = []
    for m in js.get("meshes", []):
        for p in m.get("primitives", []):
            ai = p["attributes"].get("POSITION")
            if ai is None:
                continue
            a = js["accessors"][ai]
            bv = js["bufferViews"][a["bufferView"]]
            dt = DT[a["componentType"]]
            n = NCOMP[a["type"]]
            base = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
            stride = bv.get("byteStride")
            if stride is None or stride == n * np.dtype(dt).itemsize:
                arr = np.frombuffer(bin_data, dtype=dt,
                                    count=a["count"] * n,
                                    offset=base).reshape(a["count"], n)
            else:
                raw = np.frombuffer(bin_data, dtype=np.uint8,
                                    count=a["count"] * stride,
                                    offset=base).reshape(a["count"], stride)
                arr = raw[:, :n * np.dtype(dt).itemsize].copy().view(dt)
                arr = arr.reshape(a["count"], n)
            outs.append(np.asarray(arr, dtype=np.float64))
    return np.concatenate(outs) if outs else np.zeros((0, 3))


def probe(path):
    js, bin_data = load(path)
    pos = positions(js, bin_data)
    ymin, ymax = pos[:, 1].min(), pos[:, 1].max()
    H = ymax - ymin
    foot = pos[pos[:, 1] < ymin + 0.05 * H]
    ankle = pos[(pos[:, 1] >= ymin + 0.05 * H) &
                (pos[:, 1] < ymin + 0.14 * H)]
    fc = foot[:, [0, 2]].mean(axis=0)
    ac = ankle[:, [0, 2]].mean(axis=0)
    d = fc - ac
    # v1: dominant axis of foot-ankle delta
    ax = 0 if abs(d[0]) >= abs(d[1]) else 1
    sgn = 1 if d[ax] >= 0 else -1
    v1 = ("-" if sgn < 0 else "") + ("X" if ax == 0 else "Z")
    v1_ratio = abs(d[ax]) / max(abs(d[1 - ax]), 1e-9)
    # v2: shoulder band lateral axis
    sh = pos[(pos[:, 1] >= ymin + 0.78 * H) &
             (pos[:, 1] < ymin + 0.88 * H)]
    ex = sh[:, 0].max() - sh[:, 0].min()
    ez = sh[:, 2].max() - sh[:, 2].min()
    lateral = 0 if ex >= ez else 1
    fax = 1 - lateral
    sgn2 = 1 if d[fax] >= 0 else -1
    v2 = ("-" if sgn2 < 0 else "") + ("X" if fax == 0 else "Z")
    v2_ratio = max(ex, ez) / max(min(ex, ez), 1e-9)
    agree_axis = (("X" in v1) == ("X" in v2))
    facing = v2 if v2_ratio >= 1.5 else v1
    return {
        "name": os.path.splitext(os.path.basename(path))[0],
        "v1": v1, "v1_ratio": round(v1_ratio, 2),
        "v2": v2, "v2_ratio": round(v2_ratio, 2),
        "agree_axis": agree_axis, "facing": facing,
        "blender_cam": GLTF2BLENDER[facing],
        "side": not agree_axis,
        "height_raw": float(H),
    }


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("glbs", nargs="+")
    ap.add_argument("--out", default=None)
    args = ap.parse_args()
    results = {}
    for g in args.glbs:
        r = probe(g)
        results[r["name"]] = r
        print(json.dumps(r), flush=True)
    if args.out:
        with open(args.out, "w") as f:
            json.dump(results, f, indent=1)
        print(f"wrote {args.out} ({len(results)} files)", flush=True)


if __name__ == "__main__":
    main()
