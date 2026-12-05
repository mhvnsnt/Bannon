#!/usr/bin/env python3
"""push_skin_in.py — push residual poking skin verts inward under a garment.

For the last few exposed verts where inflating the garment further
would flip rim tris (Jericho: 6 delt-top verts, 0.8-3.9mm deep, at
the jersey's top edge). The STANDARD's rule: fix from the side that
doesn't change the visible design — the jersey already covers these
verts, so pushing the skin in 8mm under it is invisible.

Method: pose the GLB (2K26 idle), run the scan_poke exposed test,
take the exposed verts in the requested region/box, map them back
to (mesh, prim, local vert) in BIND pose, and move each target vert
+ neighbors within --radius inward along the bind vertex normal
(-normal) by --push * cosine falloff. POSITION only.

Usage: push_skin_in.py <glb> <out> [--region shoulder] [--push 0.008]
       [--radius 0.025] [--ylo 1.60] [--yhi 1.70]
"""
import argparse
import io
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
    ap.add_argument("out")
    ap.add_argument("--region", default="shoulder")
    ap.add_argument("--push", type=float, default=0.008)
    ap.add_argument("--radius", type=float, default=0.025)
    ap.add_argument("--ylo", type=float, default=0.0)
    ap.add_argument("--yhi", type=float, default=3.0)
    args = ap.parse_args()

    js, blob = SP.read_glb(args.glb)
    blob = bytearray(blob)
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

    def skin_prim(p):
        at = p["attributes"]
        pos = SP.acc_data(js, blob, at["POSITION"]).astype(np.float64)
        nrm = (SP.acc_data(js, blob, at["NORMAL"]).astype(np.float64)
               if "NORMAL" in at else None)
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

    # pool skin (posed + bind + identity) and garment (posed + tris)
    skin_posed, skin_nrm, skin_bind = [], [], []
    skin_id = []  # (mesh_idx, prim_idx, local_vert) per pooled vert
    gar_posed, gar_tris = [], []
    gar_offset = 0
    for mi, m in enumerate(js["meshes"]):
        for pi, p in enumerate(m["primitives"]):
            if "JOINTS_0" not in p["attributes"]:
                continue
            mi_mat = p.get("material")
            mn = mats[mi_mat] if mi_mat is not None else None
            cls = SP.classify(m.get("name"), mn)
            if cls == "skin":
                b, pp, nn = skin_prim(p)
                skin_bind.append(b)
                skin_posed.append(pp)
                skin_nrm.append(nn if nn is not None else np.zeros_like(pp))
                skin_id.extend([(mi, pi, v) for v in range(len(b))])
            elif cls == "garment":
                _, pp, _ = skin_prim(p)
                gt = (SP.acc_data(js, blob, p["indices"]).astype(np.int64)
                      .ravel().reshape(-1, 3) + gar_offset)
                gar_posed.append(pp)
                gar_tris.append(gt)
                gar_offset += len(pp)
    skin_idle = np.vstack(skin_posed)
    skin_nrm = np.vstack(skin_nrm)
    gar_idle = np.vstack(gar_posed)
    gar_tris = np.vstack(gar_tris)
    skin_id = np.array(skin_id, dtype=object)

    # exposed test (same as scan_poke)
    tree = cKDTree(gar_idle)
    dmin, _ = tree.query(skin_idle, k=1, workers=1)
    near = dmin <= 0.025
    surf = (np.abs(skin_idle[:, 2]) > 0.05) & (np.abs(skin_idle[:, 0]) > 0.03)
    sel = near & surf
    sv = skin_idle[sel]
    nv = skin_nrm[sel]
    sel_idx = np.where(sel)[0]
    cents = (gar_idle[gar_tris[:, 0]] + gar_idle[gar_tris[:, 1]]
             + gar_idle[gar_tris[:, 2]]) / 3.0
    ctree = cKDTree(cents)
    EPS, MAXD, BACKD = 1e-9, 0.05, 0.030
    hit_front = np.zeros(len(sv), dtype=bool)
    back_dist = np.full(len(sv), np.inf)
    for i in range(0, len(sv), 100):
        org = sv[i:i + 100] + nv[i:i + 100] * 0.001
        d = nv[i:i + 100]
        idx_lists = ctree.query_ball_point(sv[i:i + 100], r=0.12, workers=1)
        tri_idx = np.unique(np.concatenate(
            [np.asarray(ix, dtype=np.int64) for ix in idx_lists if len(ix)])) \
            if any(len(ix) for ix in idx_lists) else np.array([], dtype=np.int64)
        if len(tri_idx) == 0:
            continue
        T = gar_tris[tri_idx]
        A = gar_idle[T[:, 0]]; B = gar_idle[T[:, 1]]; C = gar_idle[T[:, 2]]
        chf = np.zeros(len(org), dtype=bool)
        chb_d = np.full(len(org), np.inf)
        for s in range(0, len(A), 256):
            a, b, c = A[s:s + 256], B[s:s + 256], C[s:s + 256]
            e1, e2 = b - a, c - a
            pvec = np.cross(d[:, None, :], e2[None, :, :])
            det = np.einsum("nkj,nkj->nk", e1[None, :, :], pvec)
            ok = np.abs(det) > EPS
            inv = np.where(ok, 1.0 / np.where(ok, det, 1), 0)
            tvec = org[:, None, :] - a[None, :, :]
            u = np.einsum("nkj,nkj->nk", tvec, pvec) * inv
            qvec = np.cross(tvec, e1[None, :, :])
            v = np.einsum("nkj,nkj->nk", d[:, None, :], qvec) * inv
            t = np.einsum("nkj,nkj->nk", e2[None, :, :], qvec) * inv
            bary = ok & (u >= 0) & (v >= 0) & (u + v <= 1)
            chf |= (bary & (t > 0) & (t <= MAXD)).any(axis=1)
            back_t = np.where(bary & (t < 0) & (t >= -BACKD), -t, np.inf)
            chb_d = np.minimum(chb_d, back_t.min(axis=1))
        hit_front[i:i + 100] = chf
        back_dist[i:i + 100] = chb_d
    hit_back = np.isfinite(back_dist)
    cand = (~hit_front) & hit_back
    exposed = np.zeros(len(sv), dtype=bool)
    if cand.any():
        ci = np.where(cand)[0]
        near_lists = tree.query_ball_point(sv[ci], r=0.040, workers=1)
        for k, vi in enumerate(ci):
            nbrs = near_lists[k]
            if len(nbrs) < 3:
                continue
            offs = gar_idle[np.asarray(nbrs)] - sv[vi]
            nrm = nv[vi]
            a = np.array([1.0, 0.0, 0.0]) if abs(nrm[0]) < 0.9 \
                else np.array([0.0, 1.0, 0.0])
            t1 = np.cross(nrm, a); t1 /= np.linalg.norm(t1)
            t2 = np.cross(nrm, t1)
            u = offs @ t1; v = offs @ t2
            r = np.hypot(u, v)
            keep = r > 1e-6
            if keep.sum() < 3:
                continue
            ang = np.sort(np.arctan2(v[keep], u[keep]))
            gaps = np.diff(np.concatenate([ang, ang[:1] + 2 * np.pi]))
            if gaps.max() < np.pi:
                exposed[vi] = True
    ev_sel = np.where(exposed)[0]
    targets = []
    for vi in ev_sel:
        p = sv[vi]
        if SP.region(float(p[1])) != args.region:
            continue
        if not (args.ylo <= p[1] <= args.yhi):
            continue
        targets.append((sel_idx[vi], float(back_dist[vi] * 1000.0)))
    print(f"exposed in region={args.region} y[{args.ylo},{args.yhi}]: "
          f"{len(targets)} verts")
    for pooled, dep in targets:
        mi, pi, lv = skin_id[pooled]
        p = skin_idle[pooled]
        print(f"  mesh[{mi}] prim{pi} vert{lv} posed "
              f"({p[0]:+.2f},{p[1]:.2f},{p[2]:+.2f}) depth {dep:.1f}mm")
    if not targets:
        print("nothing to push — copying input unchanged")
        import shutil
        shutil.copy(args.glb, args.out)
        return

    # bind-pose push: per target mesh, push target verts + neighbors
    # within --radius inward along the bind vertex normal
    by_mesh = {}
    for pooled, dep in targets:
        mi, pi, lv = skin_id[pooled]
        by_mesh.setdefault((mi, pi), []).append((lv, dep))
    for (mi, pi), tvs in by_mesh.items():
        m = js["meshes"][mi]
        p = m["primitives"][pi]
        at = p["attributes"]
        pos = SP.acc_data(js, blob, at["POSITION"]).astype(np.float64)
        nrm = SP.acc_data(js, blob, at["NORMAL"]).astype(np.float64)
        kdt = cKDTree(pos)
        move = np.zeros((len(pos), 3))
        for lv, dep in tvs:
            amt = args.push  # fixed push; depth <= 4mm, push 8mm
            nbrs = kdt.query_ball_point(pos[lv], r=args.radius, workers=1)
            for nb in nbrs:
                dist = np.linalg.norm(pos[nb] - pos[lv])
                fall = 0.5 * (1.0 + np.cos(np.pi * dist / args.radius))
                cand_move = -nrm[nb] * (amt * fall)
                # keep the largest push per vert (overlapping targets)
                if np.linalg.norm(cand_move) > np.linalg.norm(move[nb]):
                    move[nb] = cand_move
        n_moved = int((np.linalg.norm(move, axis=1) > 0.0005).sum())
        max_mv = float(np.linalg.norm(move, axis=1).max())
        new = pos + move
        a = js["accessors"][at["POSITION"]]
        bv = js["bufferViews"][a["bufferView"]]
        o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
        data = np.ascontiguousarray(new, dtype=np.float32).tobytes()
        assert len(data) == bv["byteLength"]
        blob[o:o + len(data)] = data
        a["min"] = new.min(axis=0).tolist()
        a["max"] = new.max(axis=0).tolist()
        print(f"  mesh[{mi}] {m.get('name')}: {len(tvs)} targets, "
              f"{n_moved} verts moved, max {max_mv * 1000:.1f}mm")

    jstr = json.dumps(js, separators=(",", ":")).encode()
    jstr += b" " * ((4 - len(jstr) % 4) % 4)
    total = 12 + 8 + len(jstr) + 8 + len(blob)
    buf = io.BytesIO()
    buf.write(struct.pack("<III", 0x46546C67, 2, total))
    buf.write(struct.pack("<II", len(jstr), 0x4E4F534A))
    buf.write(jstr)
    buf.write(struct.pack("<II", len(blob), 0x004E4942))
    buf.write(bytes(blob))
    open(args.out, "wb").write(buf.getvalue())
    print(f"wrote {args.out}")


if __name__ == "__main__":
    main()
