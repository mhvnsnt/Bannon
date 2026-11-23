#!/usr/bin/env python3
"""renormalize_weights.py — renormalize per-vertex skin weights to sum 1.0.

Canonical fix for the smooth_skin influence-drop defect (default-upgrades
lane, 2026-11-23): smooth_skin.py drops excess influences WITHOUT
renormalizing, so verts come out of smoothing with sums as low as 0.847
(shaolin 0.884, tanaka 0.847). Under-normalized weights make verts lag
their bones under pose (linear blend skinning scales the posed position
by the sum) — visible as seam slits and sagging. The converter itself
also emits some under-normalized verts (tanaka ORIG min sum 0.884 on
the hand meshes), so renormalize unconditionally.

Rule: for each vertex, divide all its influences (JOINTS_0+JOINTS_1,
WEIGHTS_0+WEIGHTS_1) by their sum. Verts summing to 0 keep a zero
vector (no bone can own them — flagged by the gate instead). Zero
weights stay zero (no phantom influences). Idempotent.

Run AFTER any step that drops or moves influences (smoothing,
far-weight strip, chest transfer, clavicle anchor) and as the LAST
skin step before the gate.

Usage: python3 renormalize_weights.py <in.glb> <out.glb>
"""
import argparse
import json
import struct
import sys

import numpy as np

CTYPE = {5120: ("i1", 1), 5121: ("u1", 1), 5122: ("i2", 2),
         5123: ("u2", 2), 5125: ("u4", 4), 5126: ("f4", 4)}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4,
         "MAT2": 4, "MAT3": 9, "MAT4": 16}


def load_glb(path):
    with open(path, "rb") as f:
        data = f.read()
    magic, ver, _length = struct.unpack_from("<III", data, 0)
    assert magic == 0x46546C67, "not a GLB"
    off = 12
    js = None
    bin_data = b""
    bin_off = 0
    while off + 8 <= len(data):
        clen, ctype = struct.unpack_from("<II", data, off)
        off += 8
        chunk = data[off:off + clen]
        if ctype == 0x4E4F534A:
            js = json.loads(chunk)
        elif ctype == 0x004E4942:
            bin_data = chunk
            bin_off = off
        off += clen
    return js, bytearray(data), bin_off


def acc_view(js, data, bin_off, ai):
    a = js["accessors"][ai]
    bv = js["bufferViews"][a["bufferView"]]
    dt, size = CTYPE[a["componentType"]]
    ncomp = NCOMP[a["type"]]
    count = a["count"]
    stride = bv.get("byteStride", ncomp * size)
    start = bin_off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    return data, start, stride, count, ncomp, np.dtype(dt)


def read_w(js, data, bin_off, ai):
    _, start, stride, count, ncomp, dt = acc_view(js, data, bin_off, ai)
    if stride == ncomp * dt.itemsize:
        return np.frombuffer(data, dtype=dt, count=count * ncomp,
                             offset=start).reshape(count, ncomp).astype(
                                 np.float64).copy()
    out = np.empty((count, ncomp), dtype=np.float64)
    for i in range(count):
        out[i] = np.frombuffer(
            data[start + i * stride:start + i * stride + ncomp * dt.itemsize],
            dtype=dt)
    return out


def write_w(js, data, bin_off, ai, arr):
    _, start, stride, count, ncomp, dt = acc_view(js, data, bin_off, ai)
    arr = arr.astype(dt)
    if stride == ncomp * dt.itemsize:
        data[start:start + count * ncomp * dt.itemsize] = arr.tobytes()
    else:
        for i in range(count):
            data[start + i * stride:
                 start + i * stride + ncomp * dt.itemsize] = arr[i].tobytes()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("inp")
    ap.add_argument("out")
    args = ap.parse_args()
    js, data, bin_off = load_glb(args.inp)
    n_fixed = 0
    n_zero = 0
    worst_before = 1.0
    for mesh in js.get("meshes", []):
        for pr in mesh["primitives"]:
            attrs = pr["attributes"]
            if "WEIGHTS_0" not in attrs:
                continue
            w0 = read_w(js, data, bin_off, attrs["WEIGHTS_0"])
            w1 = (read_w(js, data, bin_off, attrs["WEIGHTS_1"])
                  if "WEIGHTS_1" in attrs else None)
            s = w0.sum(axis=1) + (w1.sum(axis=1) if w1 is not None else 0.0)
            worst_before = min(worst_before, float(s.min()))
            bad = np.abs(s - 1.0) > 1e-4
            n_fixed += int(bad.sum())
            n_zero += int((s <= 0).sum())
            scale = np.ones_like(s)
            nz = s > 0
            scale[nz] = 1.0 / s[nz]
            write_w(js, data, bin_off, attrs["WEIGHTS_0"],
                    w0 * scale[:, None])
            if w1 is not None:
                write_w(js, data, bin_off, attrs["WEIGHTS_1"],
                        w1 * scale[:, None])
    # Byte-slice safety (AGENTS.md 2026-11-23): slice-assign ONLY with a
    # RHS whose length EXACTLY equals the slice length — a mismatched
    # RHS resizes the bytearray and shifts every later bufferView,
    # destroying the file. write_w() converts to the accessor dtype
    # first, so tobytes() always matches the slice. Verify after:
    # output size must equal input size, and the file must re-load.
    in_size = len(data)
    with open(args.out, "wb") as f:
        f.write(data)
    import os
    out_size = os.path.getsize(args.out)
    assert out_size == in_size, (
        f"SIZE CHANGED {in_size} -> {out_size} — byte-slice bug, "
        "output is corrupt, do not use")
    # Re-load check: the output must parse as a GLB.
    load_glb(args.out)
    print(f"{args.inp}: renormalized {n_fixed} verts "
          f"(worst sum before: {worst_before:.4f}, zero-sum verts: {n_zero})"
          f" -> {args.out} (size verified {out_size} B)")


if __name__ == "__main__":
    main()
