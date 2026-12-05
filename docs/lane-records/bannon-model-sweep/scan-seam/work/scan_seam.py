#!/usr/bin/env python3
"""scan_seam.py — S1 seam scan: posed seam-gap measurement for shipped Bannon GLBs.

Generalizes bannon-brock-mil-round2/work/measure_seam_gap2.py (Blender,
hardcoded sub00/sub01/sub02/sub03 pairs) to any shipped GLB, using the
pure-numpy rest-relative skinning from
bannon-crush-pokethrough-program/scans/scan_poke.py (same 2K26 idle pose,
both JOINTS influence sets, normalized-uint8 weights) plus pose LOC
applied the way Blender composes it (Mp = M @ P, P = T(loc) R(q)).

Method per file:
  1. Classify body type from GLB content:
     - yobj_multimesh: >=2 subNN_yCS_skin meshes -> full pair-gap
       measurement between every adjacent pair of skin meshes.
     - single_mbody: M_Body present (2K stock / .mcd) -> no part
       seams; count flipped triangles on M_Body (+M_Head) under the
       idle pose, and measure the M_Head<->M_Body pair gap (neck seam).
     - tripo_single: one skinned mesh under assets/characters/ -> seam N/A.
     - single_other: one skinned mesh, other source (KoC2/VPW2 merged)
       -> seam N/A; pose N/A if no J_ rig.
     - multi_other: >=2 skinned meshes, no YOBJ/M_ naming (wk-style)
       -> generic pair measurement IF a J_ rig is present, else
       unposable (record + flag for eye-check).
  2. Pose with the 2K26 idle pose (rest-relative, JOINTS_0+JOINTS_1).
  3. Pair gaps: verts within 5 mm of the other mesh in BIND are seam
     verts; their POSED distance to the nearest posed vert on the other
     mesh is the gap (both directions, cKDTree).
  4. Flips: triangle whose posed geometric normal points opposite its
     bind geometric normal (dot < 0), as in diag_flip_direct.py.

Usage:
  scan_seam.py <glb> [--pose PATH] [--shipped PATH] [--owner X]
  scan_seam.py --targets targets.jsonl --out results.jsonl [--pose PATH]
    targets lines: {"shipped":..., "local":..., "sha":...}
    batch mode appends per-file JSON records (resumable: skips shipped
    paths already in --out). Exit 0 always in batch mode.
"""
import argparse
import json
import os
import re
import sys

import numpy as np

sys.path.insert(0, os.path.expanduser(
    "~/workspace/bannon-crush-pokethrough-program/scans"))
import scan_poke as sp  # noqa: E402  (read_glb, acc_data, quat fns, node_local)

try:
    from scipy.spatial import cKDTree
except ImportError:
    cKDTree = None

POSE_DEFAULT = os.path.expanduser(
    "~/workspace/bannon-newer-models-landing/conv-ws3/idle_pose_2k26.json")

SEAM_BIND_MM = 0.005      # bind distance defining a seam vert (round-2)
MIN_SEAM_VERTS = 5        # fewer -> meshes not adjacent, skip pair


def region(y):
    if y < 0.30:
        return "foot"
    if y < 0.60:
        return "knee"
    if y < 0.90:
        return "thigh"
    if y < 1.10:
        return "hip"
    if y < 1.50:
        return "torso"
    if y < 1.70:
        return "shoulder"
    return "head"


def skinning_matrices(js, pose):
    """Rest-relative skinning matrices S[k] = W_posed[j] @ inv(W_rest[j]),
    as in scan_poke, PLUS pose loc composed Blender-style (Mp = M @ P)."""
    nodes = js["nodes"]
    name_of = {i: n.get("name") for i, n in enumerate(nodes)}
    skin = js["skins"][0]
    joints = skin["joints"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    rest_local = {i: sp.node_local(nodes[i]) for i in range(len(nodes))}
    pose_P = {}
    for name, b in pose["bones"].items():
        q = b["q"][0] if isinstance(b["q"][0], list) else b["q"]
        P = np.eye(4)
        P[:3, :3] = sp.quat_mat_wxyz(np.array(q, dtype=np.float64))
        loc = b.get("loc")
        if loc is not None:
            P[:3, 3] = np.array(loc, dtype=np.float64)
        pose_P[name] = P
    W_rest, W_posed = {}, {}
    order = []
    stack = [i for i in range(len(nodes)) if i not in parent]
    while stack:
        n = stack.pop()
        order.append(n)
        stack.extend(nodes[n].get("children", []))
    applied = 0
    for n in order:
        M = rest_local[n]
        p = parent.get(n)
        W_rest[n] = (W_rest[p] @ M) if p is not None and p in W_rest else M
        nm = name_of[n]
        if nm in pose_P:
            Mp = M @ pose_P[nm]
            applied += 1
        else:
            Mp = M
        W_posed[n] = (W_posed[p] @ Mp) if p is not None and p in W_posed else Mp
    S = np.zeros((len(joints), 4, 4))
    for k, jn in enumerate(joints):
        S[k] = W_posed[jn] @ np.linalg.inv(W_rest[jn])
    return S, applied


def pose_prim(js, blob, prim, S):
    """Return (bind_pos, posed_pos, tris) for one skinned primitive.
    Handles JOINTS_1/WEIGHTS_1 and normalized uint8 weights (scan_poke)."""
    at = prim["attributes"]
    pos = sp.acc_data(js, blob, at["POSITION"]).astype(np.float64)
    J0 = sp.acc_data(js, blob, at["JOINTS_0"])
    W0 = sp.acc_data(js, blob, at["WEIGHTS_0"]).astype(np.float64)
    a0 = js["accessors"][at["WEIGHTS_0"]]
    if a0.get("normalized") and a0["componentType"] == 5121:
        W0 = W0 / 255.0
    sets = [(J0, W0)]
    if "JOINTS_1" in at and "WEIGHTS_1" in at:
        J1 = sp.acc_data(js, blob, at["JOINTS_1"])
        W1 = sp.acc_data(js, blob, at["WEIGHTS_1"]).astype(np.float64)
        a1 = js["accessors"][at["WEIGHTS_1"]]
        if a1.get("normalized") and a1["componentType"] == 5121:
            W1 = W1 / 255.0
        sets.append((J1, W1))
    v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
    out = np.zeros((len(pos), 3))
    for J, W in sets:
        for c in range(4):
            w = W[:, c]
            if not np.any(w):
                continue
            mm = S[J[:, c]]
            out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
    tris = None
    if "indices" in prim:
        tris = sp.acc_data(js, blob, prim["indices"]).astype(np.int64).ravel().reshape(-1, 3)
    return pos, out, tris


BIND_COINCIDENT_MM = 0.001  # bind-mean below this = true coincident seam
# (Brock pilot: true seams bind-mean 0.00-0.48 mm; leg-leg contact 4.77 mm;
#  layered face parts 1.87 mm; the 1 mm line separates them cleanly.)


def pair_gap(bind_a, posed_a, bind_b, posed_b):
    """Seam gap between two meshes. Returns None if not adjacent in bind.

    Records BOTH bind and posed distances: a true seam is COINCIDENT in
    bind (mean ~0 mm — the meshes share a seam edge) and opens under
    pose. Non-coincident adjacencies (two legs touching, layered face
    parts) are not seams even if the posed distance is large.
    """
    tree_b = cKDTree(bind_b)
    d_a, _ = tree_b.query(bind_a, k=1, workers=1)
    seam_a = d_a < SEAM_BIND_MM
    tree_a = cKDTree(bind_a)
    d_b, _ = tree_a.query(bind_b, k=1, workers=1)
    seam_b = d_b < SEAM_BIND_MM
    n_seam = int(seam_a.sum() + seam_b.sum())
    if n_seam < MIN_SEAM_VERTS:
        return None
    d_bind = np.concatenate([d_a[seam_a], d_b[seam_b]])
    tree_pb = cKDTree(posed_b)
    d_pa, _ = tree_pb.query(posed_a[seam_a], k=1, workers=1)
    tree_pa = cKDTree(posed_a)
    d_pb, _ = tree_pa.query(posed_b[seam_b], k=1, workers=1)
    d_all = np.concatenate([d_pa, d_pb])
    # worst locations (posed coords of worst A-side seam verts)
    worst = []
    if len(d_pa):
        idx = np.where(seam_a)[0]
        order = np.argsort(d_pa)[-5:][::-1]
        for w in order:
            p = posed_a[idx[w]]
            worst.append({"gap_mm": round(float(d_pa[w]) * 1000, 1),
                          "x": round(float(p[0]), 3),
                          "y": round(float(p[1]), 3),
                          "z": round(float(p[2]), 3)})
    seam_y = float(np.concatenate([posed_a[seam_a][:, 1],
                                   posed_b[seam_b][:, 1]]).mean()) if n_seam else 0.0
    seam_x = float(np.concatenate([posed_a[seam_a][:, 0],
                                   posed_b[seam_b][:, 0]]).mean()) if n_seam else 0.0
    bind_mean = float(d_bind.mean()) * 1000
    return {
        "n_seam_verts": n_seam,
        "bind_mean_mm": round(bind_mean, 2),
        "bind_max_mm": round(float(d_bind.max()) * 1000, 2),
        "seam_class": ("coincident" if bind_mean < BIND_COINCIDENT_MM * 1000
                       else "contact_or_layered"),
        "mean_gap_mm": round(float(d_all.mean()) * 1000, 2),
        "p90_gap_mm": round(float(np.percentile(d_all, 90)) * 1000, 2),
        "max_gap_mm": round(float(d_all.max()) * 1000, 2),
        "n_over_5mm": int((d_all > 0.005).sum()),
        "n_over_10mm": int((d_all > 0.010).sum()),
        "region": region(seam_y),
        "side": "L" if seam_x < -0.02 else ("R" if seam_x > 0.02 else "mid"),
        "worst": worst,
    }


def flip_count(bind_pos, posed_pos, tris):
    """Triangles whose posed geometric normal opposes the bind normal
    (diag_flip_direct.py definition). Returns (n_flipped, n_tris, region)."""
    if tris is None or len(tris) == 0:
        return 0, 0, None
    a, b, c = tris[:, 0], tris[:, 1], tris[:, 2]
    nb = np.cross(bind_pos[b] - bind_pos[a], bind_pos[c] - bind_pos[a])
    np_ = np.cross(posed_pos[b] - posed_pos[a], posed_pos[c] - posed_pos[a])
    lb = np.linalg.norm(nb, axis=1)
    lp = np.linalg.norm(np_, axis=1)
    ok = (lb > 1e-12) & (lp > 1e-12)
    dot = np.einsum("ij,ij->i", nb[ok] / lb[ok, None], np_[ok] / lp[ok, None])
    flipped = dot < 0
    n_flip = int(flipped.sum())
    reg = None
    if n_flip:
        fidx = np.where(ok)[0][flipped]
        cents = (posed_pos[a[fidx]] + posed_pos[b[fidx]]
                 + posed_pos[c[fidx]]) / 3.0
        reg = region(float(cents[:, 1].mean()))
    return n_flip, int(len(tris)), reg


SKIN_YOBJ = re.compile(r"^sub\d+_yCS_skin$")


def scan(path, pose, shipped=""):
    js, blob = sp.read_glb(path)
    for bv in js.get("bufferViews", []):
        if "EXT_meshopt_compression" in bv.get("extensions", {}):
            return {"status": "SKIP", "reason": "meshopt (use decomp copy)"}
    if cKDTree is None:
        return {"status": "ERROR", "reason": "scipy not available"}
    if not js.get("skins"):
        return {"status": "SKIP", "reason": "unrigged (no skins)",
                "body_type": "unrigged"}
    meshes = js.get("meshes", [])
    # skinned meshes: name -> list of prims (posed per prim, merged)
    skinned = {}
    for m in meshes:
        prims = [p for p in m["primitives"] if "JOINTS_0" in p["attributes"]]
        if prims:
            skinned[m.get("name") or ""] = prims
    mesh_names = sorted(skinned.keys())
    yobj_skin = [n for n in mesh_names if SKIN_YOBJ.match(n)]
    has_j = any((n.get("name") or "").startswith("J_")
                for n in js.get("nodes", []))
    has_mbody = "M_Body" in skinned
    if len(yobj_skin) >= 2:
        body_type = "yobj_multimesh"
    elif has_mbody:
        body_type = "single_mbody"
    elif len(skinned) == 1:
        body_type = ("tripo_single" if shipped.startswith("assets/characters/")
                     else "single_other")
    elif len(skinned) >= 2:
        body_type = "multi_other"
    else:
        return {"status": "SKIP", "reason": "no skinned meshes",
                "body_type": "unrigged", "mesh_names": mesh_names}

    base = {"body_type": body_type, "mesh_names": mesh_names,
            "n_skinned_meshes": len(skinned), "has_j_rig": has_j}
    if body_type in ("tripo_single", "single_other"):
        return dict(base, status="NA",
                    reason="single mesh, no part seams",
                    worst_max_mm=0.0, pairs=[], flips={})
    if not has_j:
        return dict(base, status="UNPOSABLE",
                    reason="no J_ rig — 2K26 idle pose cannot apply; eye-check only",
                    worst_max_mm=None, pairs=[], flips={})

    S, applied = skinning_matrices(js, pose)
    base["pose_bones_applied"] = applied

    def posed_mesh(name):
        """Merge all prims of a mesh into bind/posed/tris arrays."""
        bps, pps, trs, off = [], [], [], 0
        for p in skinned[name]:
            bp, pp, tr = pose_prim(js, blob, p, S)
            bps.append(bp)
            pps.append(pp)
            if tr is not None:
                trs.append(tr + off)
            off += len(bp)
        tris = np.vstack(trs) if trs else None
        return np.vstack(bps), np.vstack(pps), tris

    pairs = []
    flips = {}
    if body_type == "yobj_multimesh":
        targets = yobj_skin
    elif body_type == "single_mbody":
        targets = ["M_Body"] + (["M_Head"] if "M_Head" in skinned else [])
    else:  # multi_other: all skinned meshes (unclassified adjacency)
        targets = mesh_names
    posed = {n: posed_mesh(n) for n in targets}
    # flips on the body meshes (posed)
    for n in targets:
        bp, pp, tr = posed[n]
        nf, nt, reg = flip_count(bp, pp, tr)
        flips[n] = {"n_flipped": nf, "n_tris": nt, "flip_region": reg}
    # pair gaps
    for i in range(len(targets)):
        for j in range(i + 1, len(targets)):
            a, b = targets[i], targets[j]
            g = pair_gap(posed[a][0], posed[a][1], posed[b][0], posed[b][1])
            if g is not None:
                g["pair"] = f"{a} <> {b}"
                pairs.append(g)
    pairs.sort(key=lambda g: -g["max_gap_mm"])
    coinc = [g for g in pairs if g["seam_class"] == "coincident"]
    coinc.sort(key=lambda g: -g["max_gap_mm"])
    worst = coinc[0]["max_gap_mm"] if coinc else 0.0
    total_flips = sum(f["n_flipped"] for f in flips.values())
    return dict(base, status="OK", pairs=pairs,
                worst_pair=coinc[0]["pair"] if coinc else None,
                worst_max_mm=worst,
                worst_max_mm_any=pairs[0]["max_gap_mm"] if pairs else 0.0,
                n_coincident_pairs=len(coinc),
                flips=flips,
                total_flips=total_flips)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("glb", nargs="?")
    ap.add_argument("--targets")
    ap.add_argument("--out")
    ap.add_argument("--pose", default=POSE_DEFAULT)
    ap.add_argument("--shipped", default="")
    ap.add_argument("--owner", default="")
    args = ap.parse_args()
    pose = json.load(open(args.pose))
    if args.targets:
        done = set()
        if args.out and os.path.exists(args.out):
            for l in open(args.out):
                try:
                    done.add(json.loads(l)["shipped"])
                except Exception:
                    pass
        print(f"resume: {len(done)} already done", flush=True)
        out = open(args.out, "a")
        n = 0
        for line in open(args.targets):
            line = line.strip()
            if not line:
                continue
            t = json.loads(line)
            if t["shipped"] in done:
                continue
            try:
                r = scan(t["local"], pose, shipped=t["shipped"])
            except Exception as e:
                r = {"status": "ERROR",
                     "reason": f"{type(e).__name__}: {e}"}
            r["local"] = t["local"]
            r["shipped"] = t["shipped"]
            r["sha"] = t.get("sha")
            r["owner"] = t.get("owner", "")
            out.write(json.dumps(r) + "\n")
            out.flush()
            n += 1
            if n % 25 == 0:
                print(f"scanned {n}", flush=True)
        print(f"done: {n} files -> {args.out}")
    else:
        r = scan(args.glb, pose, shipped=args.shipped)
        r["local"] = args.glb
        r["shipped"] = args.shipped
        r["owner"] = args.owner
        print(json.dumps(r, indent=1))


if __name__ == "__main__":
    main()
