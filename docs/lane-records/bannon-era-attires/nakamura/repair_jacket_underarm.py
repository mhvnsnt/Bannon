#!/usr/bin/env python3
"""Surgical underarm repair for the Nakamura entrance jacket.

The blanket pass-3 repair (repair_nakamura_jacket.py) closed the underarm
hole but tore the chest panel edge: adjacent panel-edge verts got
different nearest-J_ targets and separated under pose. This script
touches ONLY the underarm band (|x| in [0.16,0.40], y in [1.38,1.65])
and transfers arm-subtree weight (anything under J_Shoulder_L/R,
including J_Shoulder itself) to the nearest TORSO bone (chest/spine/
clavicle) — the underarm fabric must follow the torso, not the arm.
Everything else keeps its original weights.

Usage: python3 repair_jacket_underarm.py <glb>
Writes in place (keeps *.glb.bak from the first repair if absent).
"""
import json
import os
import shutil
import struct
import sys

import numpy as np

JACKET_KEY = ("sub00_yCS_trans", 6697)
BAND = (0.16, 0.40, 1.38, 1.65)  # |x| min/max, y min/max
TORSO_BONES = {"J_Chest", "J_Spine1", "J_Spine2",
               "J_Clavicle_L", "J_Clavicle_R"}


def load_glb(path):
    d = bytearray(open(path, "rb").read())
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(bytes(d[20:20 + ln]))
    blen = struct.unpack_from("<I", d, 20 + ln)[0]
    bin_off = 20 + ln + 8
    return d, js, bin_off


def acc_bytes(js, ai):
    a = js["accessors"][ai]
    bv = js["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    return off, a["count"], a["componentType"], a["type"]


def acc_data(d, bin_off, js, ai):
    off, n, ct, typ = acc_bytes(js, ai)
    fmt = {5121: ("B", 1), 5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[ct]
    per = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[typ]
    return np.frombuffer(bytes(d), dtype=f"<{fmt[0]}", count=n * per,
                           offset=bin_off + off).reshape(n, per).copy()


def put_data(d, bin_off, js, ai, arr):
    off, n, ct, typ = acc_bytes(js, ai)
    fmt = {5121: ("B", 1), 5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[ct]
    raw = np.ascontiguousarray(arr, dtype=f"<{fmt[0]}").tobytes()
    d[bin_off + off:bin_off + off + len(raw)] = raw


def repair(path):
    d, js, bin_off = load_glb(path)
    nodes = js["nodes"]
    skin = js["skins"][0]
    jnames = [nodes[j]["name"] for j in skin["joints"]]
    jindex = {nm: i for i, nm in enumerate(jnames)}
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i

    # Arm subtree: J_Shoulder_L/R + all descendants.
    arm_roots = {jindex["J_Shoulder_L"], jindex["J_Shoulder_R"]}
    arm = set()
    for ji in range(len(jnames)):
        i = skin["joints"][ji]
        while i is not None:
            if i in {skin["joints"][r] for r in arm_roots}:
                arm.add(ji)
                break
            i = parent.get(i)
    print(f"{path}: {len(arm)} arm-subtree joints")

    # Rest world positions of torso bones, from the IBMs.
    ibms = acc_data(d, bin_off, js, skin["inverseBindMatrices"])
    rest = {}
    for i, nm in enumerate(jnames):
        if nm in TORSO_BONES:
            m = ibms[i].reshape(4, 4, order="F")
            rest[i] = np.linalg.inv(m)[:3, 3]
    rest_idx = np.array(list(rest.keys()))
    rest_xyz = np.stack([rest[i] for i in rest_idx])

    x0, x1, y0, y1 = BAND
    for mi, m in enumerate(js["meshes"]):
        pr = m["primitives"][0]
        pos = acc_data(d, bin_off, js, pr["attributes"]["POSITION"])
        if (m["name"], len(pos)) != JACKET_KEY:
            continue
        attrs = pr["attributes"]
        has_set1 = "JOINTS_1" in attrs
        j0 = acc_data(d, bin_off, js, attrs["JOINTS_0"]).astype(np.int64)
        w0 = acc_data(d, bin_off, js, attrs["WEIGHTS_0"])
        if has_set1:
            j1 = acc_data(d, bin_off, js, attrs["JOINTS_1"]).astype(np.int64)
            w1 = acc_data(d, bin_off, js, attrs["WEIGHTS_1"])
        moved = 0
        in_band = 0
        for v in range(len(pos)):
            if not (x0 <= abs(pos[v, 0]) <= x1 and y0 <= pos[v, 1] <= y1):
                continue
            in_band += 1
            combined = {}
            for jset, wset in ((j0, w0), (j1, w1)) if has_set1 else ((j0, w0),):
                for k in range(4):
                    if wset[v, k] > 0:
                        ji = int(jset[v, k])
                        combined[ji] = combined.get(ji, 0.0) + float(wset[v, k])
            if not combined:
                continue
            keep = {}
            transfer = 0.0
            for ji, wt in combined.items():
                if ji in arm:
                    transfer += wt
                else:
                    keep[ji] = wt
            if transfer <= 0:
                continue
            dist = ((rest_xyz - pos[v]) ** 2).sum(axis=1)
            target = int(rest_idx[int(np.argmin(dist))])
            keep[target] = keep.get(target, 0.0) + transfer
            s = sum(keep.values())
            out = sorted(((ji, wt / s) for ji, wt in keep.items()),
                         key=lambda t: -t[1])
            assert len(out) <= 8, f"vert {v}: {len(out)} influences"
            row_j0 = np.zeros(4, dtype=np.int64)
            row_w0 = np.zeros(4, dtype=np.float32)
            row_j1 = np.zeros(4, dtype=np.int64)
            row_w1 = np.zeros(4, dtype=np.float32)
            for k, (ji, wt) in enumerate(out):
                if k < 4:
                    row_j0[k] = ji
                    row_w0[k] = wt
                else:
                    row_j1[k - 4] = ji
                    row_w1[k - 4] = wt
            j0[v] = row_j0
            w0[v] = row_w0
            if has_set1:
                j1[v] = row_j1
                w1[v] = row_w1
            moved += 1
        put_data(d, bin_off, js, attrs["JOINTS_0"], j0)
        put_data(d, bin_off, js, attrs["WEIGHTS_0"], w0.astype(np.float32))
        if has_set1:
            put_data(d, bin_off, js, attrs["JOINTS_1"], j1)
            put_data(d, bin_off, js, attrs["WEIGHTS_1"], w1.astype(np.float32))
        print(f"  mesh[{mi}] {m['name']} ({len(pos)}v): {in_band} verts in "
              f"underarm band, {moved} repaired")
    if not os.path.exists(path + ".bak"):
        shutil.copy2(path, path + ".bak")
    open(path, "wb").write(bytes(d))
    print(f"  WROTE {path}")


if __name__ == "__main__":
    for p in sys.argv[1:]:
        repair(p)
