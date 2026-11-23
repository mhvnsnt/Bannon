#!/usr/bin/env python3
"""Smooth skin weights across mesh topology (misc-lane variant).

Adapted from the 2K19-B lane's smooth_skin.py (~/workspace/
bannon-newer-models-landing/conv-2k19b/) for retargeted GLBs that
carry ONLY JOINTS_0/WEIGHTS_0 (4 influences, no set 1):
- the original renormalizes over the top 8 and drops influences 5-8
  when no JOINTS_1 exists, leaving weight sums < 1.0; this variant
  keeps the top 4 and renormalizes over those 4 (sums stay 1.0).
- --only-mat N restricts smoothing to one material index (e.g. the
  tights mesh after a weight transfer, whose nearest-neighbour
  weights are noisy and deform lumpy).

Original docstring follows.

Smooth skin weights across mesh topology (fallback for the chest
tears if the stray-transfer repair alone is not enough).

WHY: the YOBJ merge produces HARD weight boundaries — adjacent verts
100% on different bones (e.g. a pec vert 100% J_Shoulder_L next to a
pec vert 100% J_Chest). The idle pose rotates the shoulders ~60 deg,
so triangles spanning a hard boundary shear and flip. Real 2K weights
are smooth across the armpit. Smoothing averages each vert's weights
with its topological neighbours (2 iterations), widening every
transition zone. Face/head verts (y >= 1.65) and the hair mesh are
excluded; leg weights are smoothed too (same hard-boundary class, and
the game will stress them under full animations).

CAP RULE (2026-11-22, v3 lesson): smoothing the shoulder-CAP verts
(|x| >= 0.20 on sub00/sub01) blurs their shoulder weights toward the
torso and opens dark gaps at the shoulder tops (the cap no longer
follows the shoulder). Cap verts are excluded from smoothing entirely
— neither smoothed nor used as neighbours — matching the transfer
repair's cap rule.

Only JOINTS_0/1 / WEIGHTS_0/1 binary data changes. Weight sums stay
1.0. Top 8 influences kept per vert.
"""
import argparse
import json
import os
import shutil
import struct
import sys

import numpy as np

NECK_Y = 1.65
CAP_X = 0.20  # shoulder-cap verts (|x| >= CAP_X) on the chest mesh
# (+ sub00) are excluded from smoothing entirely (see CAP RULE).
# The chest mesh is AUTO-DETECTED per GLB (sub01 on most, sub08 on
# revolt / forest_isle / wisteria_wave) — hardcoding sub01 left the
# sub08 chests' cap verts unprotected.
EXCLUDE_SUBSTR = ("hair",)


def load_glb(path):
    d = bytearray(open(path, "rb").read())
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(bytes(d[20:20 + ln]))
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


def detect_chest_mesh(d, bin_off, js):
    """The chest mesh is the skin mesh with the most verts in the
    torso band y in [1.30, 1.65] AND |x| < 0.25. The |x| cut is
    essential: the hands hang at y ~1.3-1.44 in the A-pose and would
    win a y-only count; arms are at |x| > 0.25 too."""
    best, best_n = None, -1
    for m in js["meshes"]:
        if "skin" not in m["name"]:
            continue
        pr = m["primitives"][0]
        attrs = pr["attributes"]
        if "JOINTS_0" not in attrs:
            continue
        pos = acc_data(d, bin_off, js, attrs["POSITION"])
        n = int(((pos[:, 1] >= 1.30) & (pos[:, 1] <= 1.65)
                 & (np.abs(pos[:, 0]) < 0.25)).sum())
        if n > best_n:
            best, best_n = m["name"], n
    return best


def smooth(path, iters=2, backup=False, only_mat=None):
    d, js, bin_off = load_glb(path)
    chest = detect_chest_mesh(d, bin_off, js)
    cap_meshes = {chest, "sub00_yCS_skin"}
    total_changed = 0
    for m in js["meshes"]:
        if any(s in m["name"] for s in EXCLUDE_SUBSTR):
            continue
        pr = m["primitives"][0]
        if only_mat is not None and pr.get("material") != only_mat:
            continue
        attrs = pr["attributes"]
        if "JOINTS_0" not in attrs or "indices" not in pr:
            continue
        pos = acc_data(d, bin_off, js, attrs["POSITION"])
        idx = acc_data(d, bin_off, js, pr["indices"]).reshape(-1)
        nv = len(pos)
        below = pos[:, 1] < NECK_Y
        if m["name"] in cap_meshes:
            # Cap verts keep their shoulder weights (see CAP RULE above).
            below = below & (np.abs(pos[:, 0]) < CAP_X)
        if not below.any():
            continue
        # Adjacency (below-neck verts only).
        adj = [set() for _ in range(nv)]
        tris = idx.reshape(-1, 3)
        for a, b, c in tris:
            for u, v in ((a, b), (b, c), (c, a)):
                if below[u] and below[v]:
                    adj[u].add(v)
                    adj[v].add(u)
        has_set1 = "JOINTS_1" in attrs
        j0 = acc_data(d, bin_off, js, attrs["JOINTS_0"]).astype(np.int64)
        w0 = acc_data(d, bin_off, js, attrs["WEIGHTS_0"])
        if has_set1:
            j1 = acc_data(d, bin_off, js, attrs["JOINTS_1"]).astype(np.int64)
            w1 = acc_data(d, bin_off, js, attrs["WEIGHTS_1"])
        # Combined weight dicts.
        W = []
        for v in range(nv):
            comb = {}
            sets = ((j0, w0), (j1, w1)) if has_set1 else ((j0, w0),)
            for jset, wset in sets:
                for k in range(4):
                    if wset[v, k] > 0:
                        ji = int(jset[v, k])
                        comb[ji] = comb.get(ji, 0.0) + float(wset[v, k])
            W.append(comb)
        for _ in range(iters):
            newW = []
            for v in range(nv):
                if not below[v] or not adj[v]:
                    newW.append(W[v])
                    continue
                acc = dict(W[v])
                for u in adj[v]:
                    for ji, wt in W[u].items():
                        acc[ji] = acc.get(ji, 0.0) + wt
                n = 1 + len(adj[v])
                newW.append({ji: wt / n for ji, wt in acc.items()})
            W = newW
        # Write back: top 8, renormalized, strongest in set 0.
        changed = 0
        for v in range(nv):
            if not below[v]:
                continue
            keep = 8 if has_set1 else 4
            out = sorted(W[v].items(), key=lambda t: -t[1])[:keep]
            s = sum(wt for _, wt in out)
            if s <= 0:
                continue
            out = [(ji, wt / s) for ji, wt in out]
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
            if not (np.array_equal(row_j0, j0[v])
                    and np.allclose(row_w0, w0[v], atol=1e-4)):
                changed += 1
            j0[v] = row_j0
            w0[v] = row_w0
            if has_set1:
                j1[v] = row_j1
                w1[v] = row_w1
        if changed:
            put_data(d, bin_off, js, attrs["JOINTS_0"], j0)
            put_data(d, bin_off, js, attrs["WEIGHTS_0"],
                     w0.astype(np.float32))
            if has_set1:
                put_data(d, bin_off, js, attrs["JOINTS_1"], j1)
                put_data(d, bin_off, js, attrs["WEIGHTS_1"],
                         w1.astype(np.float32))
            print(f"  {m['name']}: smoothed {changed} verts")
            total_changed += changed
    if backup and not os.path.exists(path + ".bak"):
        shutil.copy2(path, path + ".bak")
    open(path, "wb").write(bytes(d))
    print(f"{path}: smoothed {total_changed} verts ({iters} iters)")


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("glbs", nargs="+")
    ap.add_argument("--iters", type=int, default=2)
    ap.add_argument("--backup", action="store_true")
    ap.add_argument("--only-mat", type=int, default=None)
    args = ap.parse_args()
    for p in args.glbs:
        smooth(p, iters=args.iters, backup=args.backup,
               only_mat=args.only_mat)
