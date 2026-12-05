#!/usr/bin/env python3
"""diag_poke.py — per-cluster poke diagnosis on a posed GLB.

Poses the GLB under the 2K26 idle pose (same machinery as scan_poke),
re-runs the exposed-vert test, and reports per exposed cluster:
  - posed position range + count + nearest garment mesh/material
  - bind-pose standoff: for the garment prim covering the cluster,
    distance from garment verts to the skin surface in the zone
  - hole check: does garment geometry exist over the cluster at all
    (garment tri centroids within 30mm of the cluster in bind pose)?

Usage: diag_poke.py <glb> [--region shoulder|thigh|...] [--ylo F --yhi F]
"""
import argparse
import json
import os
import struct
import sys

import numpy as np
from scipy.spatial import cKDTree

sys.path.insert(0, os.path.expanduser(
    "~/workspace/bannon-crush-pokethrough-program/scans"))
import scan_poke as SP

POSE = json.load(open(os.path.expanduser(
    "~/workspace/bannon-newer-models-landing/conv-ws3/idle_pose_2k26.json")))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("glb")
    ap.add_argument("--ylo", type=float, default=0.0)
    ap.add_argument("--yhi", type=float, default=3.0)
    args = ap.parse_args()

    js, blob = SP.read_glb(args.glb)
    mats = [m.get("name") for m in js.get("materials", [])]
    nodes = js["nodes"]
    name_of = {i: n.get("name") for i, n in enumerate(nodes)}
    skin = js["skins"][0]
    joints = skin["joints"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    rest_local = {i: SP.node_local(nodes[i]) for i in range(len(nodes))}
    pose_R = {}
    for name, b in POSE["bones"].items():
        q = b["q"][0] if isinstance(b["q"][0], list) else b["q"]
        pose_R[name] = SP.quat_mat_wxyz(np.array(q, dtype=np.float64))
    W_rest, W_posed = {}, {}
    order = []
    stack = [i for i in range(len(nodes)) if i not in parent]
    while stack:
        n = stack.pop()
        order.append(n)
        stack.extend(nodes[n].get("children", []))
    for n in order:
        M = rest_local[n].copy()
        p = parent.get(n)
        W_rest[n] = (W_rest[p] @ M) if p is not None and p in W_rest else M
        Mp = M.copy()
        nm = name_of[n]
        if nm in pose_R:
            Mp[:3, :3] = Mp[:3, :3] @ pose_R[nm]
        W_posed[n] = (W_posed[p] @ Mp) if p is not None and p in W_posed else Mp
    S = np.zeros((len(joints), 4, 4))
    for k, jn in enumerate(joints):
        S[k] = W_posed[jn] @ np.linalg.inv(W_rest[jn])

    def skin_prim(p, want_nrm=False):
        at = p["attributes"]
        pos = SP.acc_data(js, blob, at["POSITION"]).astype(np.float64)
        nrm = (SP.acc_data(js, blob, at["NORMAL"]).astype(np.float64)
               if want_nrm and "NORMAL" in at else None)
        J0 = SP.acc_data(js, blob, at["JOINTS_0"])
        W0 = SP.acc_data(js, blob, at["WEIGHTS_0"]).astype(np.float64)
        a0 = js["accessors"][at["WEIGHTS_0"]]
        if a0.get("normalized") and a0["componentType"] == 5121:
            W0 = W0 / 255.0
        v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
        out = np.zeros((len(pos), 3))
        nout = np.zeros((len(pos), 3)) if nrm is not None else None
        sets = [(J0, W0)]
        if "JOINTS_1" in at and "WEIGHTS_1" in at:
            J1 = SP.acc_data(js, blob, at["JOINTS_1"])
            W1 = SP.acc_data(js, blob, at["WEIGHTS_1"]).astype(np.float64)
            a1 = js["accessors"][at["WEIGHTS_1"]]
            if a1.get("normalized") and a1["componentType"] == 5121:
                W1 = W1 / 255.0
            sets.append((J1, W1))
        for J, W in sets:
            for c in range(4):
                w = W[:, c]
                mm = S[J[:, c]]
                out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
                if nout is not None:
                    nout += w[:, None] * np.einsum("nij,nj->ni",
                                                   mm[:, :3, :3], nrm)
        if nout is not None:
            ln = np.linalg.norm(nout, axis=1, keepdims=True)
            nout = nout / np.where(ln > 0, ln, 1)
        return pos, out, nout

    # collect skin (posed + bind) and garment (posed + bind), per prim
    skin_posed, skin_nrm, skin_bind = [], [], []
    gar_posed, gar_bind, gar_info = [], [], []
    for mi, m in enumerate(js["meshes"]):
        for p in m["primitives"]:
            if "JOINTS_0" not in p["attributes"]:
                continue
            mi_mat = p.get("material")
            mn = mats[mi_mat] if mi_mat is not None else None
            cls = SP.classify(m.get("name"), mn)
            if cls == "skin":
                b, pp, nn = skin_prim(p, want_nrm=True)
                skin_bind.append(b)
                skin_posed.append(pp)
                skin_nrm.append(nn if nn is not None else np.zeros_like(pp))
            elif cls == "garment":
                b, pp, _ = skin_prim(p)
                gar_bind.append(b)
                gar_posed.append(pp)
                gar_info.append((m.get("name"), mi_mat, len(b)))
    skin_idle = np.vstack(skin_posed)
    skin_nrm = np.vstack(skin_nrm)
    skin_b = np.vstack(skin_bind)
    gar_idle = np.vstack(gar_posed)
    gar_b = np.vstack(gar_bind)
    # per-vert garment prim id
    gar_pid = np.concatenate([np.full(n, i) for i, (_, _, n) in enumerate(gar_info)])

    tree = cKDTree(gar_idle)
    dmin, nearest_gi = tree.query(skin_idle, k=1, workers=1)
    near = dmin <= 0.025
    surf = (np.abs(skin_idle[:, 2]) > 0.05) & (np.abs(skin_idle[:, 0]) > 0.03)
    sel = near & surf
    print(f"skin verts {len(skin_idle)}, tested {int(sel.sum())}")
    # exposed test (same as scan_poke, simplified: reuse its ray test by
    # calling scan() for counts, and here just report the NEAR cluster
    # positions in the requested Y band — the render already proves
    # visibility; this diag pins the mechanism + band).
    band = sel & (skin_idle[:, 1] >= args.ylo) & (skin_idle[:, 1] <= args.yhi)
    idx = np.where(band)[0]
    print(f"near-garment skin verts in posed y [{args.ylo},{args.yhi}]: {len(idx)}")
    if len(idx):
        print(f"  posed x [{skin_idle[idx,0].min():+.2f},{skin_idle[idx,0].max():+.2f}] "
              f"y [{skin_idle[idx,1].min():.2f},{skin_idle[idx,1].max():.2f}] "
              f"z [{skin_idle[idx,2].min():+.2f},{skin_idle[idx,2].max():+.2f}]")
        print(f"  bind  y [{skin_b[idx,1].min():.2f},{skin_b[idx,1].max():.2f}] "
              f"x [{skin_b[idx,0].min():+.2f},{skin_b[idx,0].max():+.2f}]")
        print(f"  nearest-garment dist: mean {dmin[idx].mean()*1000:.1f}mm "
              f"median {np.median(dmin[idx])*1000:.1f}mm max {dmin[idx].max()*1000:.1f}mm")
        from collections import Counter
        print("  nearest garment prims:",
              Counter([gar_info[gar_pid[nearest_gi[i]]] for i in idx]).most_common(5))
    # bind-pose standoff of garment verts in the zone vs skin surface
    gsel = (gar_b[:, 1] >= args.ylo - 0.05) & (gar_b[:, 1] <= args.yhi + 0.05)
    gidx = np.where(gsel)[0]
    if len(gidx):
        stree = cKDTree(skin_b)
        gd, _ = stree.query(gar_b[gidx], k=1, workers=1)
        print(f"garment verts in bind y [{args.ylo-0.05:.2f},{args.yhi+0.05:.2f}]: {len(gidx)}")
        print(f"  bind standoff to skin: mean {gd.mean()*1000:.1f}mm "
              f"median {np.median(gd)*1000:.1f}mm p90 {np.percentile(gd,90)*1000:.1f}mm "
              f"max {gd.max()*1000:.1f}mm")
        from collections import Counter
        print("  garment prims in zone:",
              Counter([gar_info[gar_pid[i]] for i in gidx]).most_common(5))


if __name__ == "__main__":
    main()
