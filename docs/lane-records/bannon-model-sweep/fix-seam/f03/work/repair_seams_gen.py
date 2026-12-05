#!/usr/bin/env python3
"""repair_seams_gen.py — generalized seam weight repair (F-S3 lane).

Builds DIRECTLY on the round-2 proven method (repair_seams4.py v4 +
repair_seams5.py Part A):
  - seam verts = bind distance < 5 mm to the other mesh, BOTH sides
  - identical target weights at the seam, fading out over a WIDE
    distance-based cosine band (no hard SET, no 2-ring falloff)
  - blends applied in ASCENDING t order (v5A fix: t=1 seam claims
    are never diluted by lower-t band claims)
  - POSITION bytes untouched; only JOINTS/WEIGHTS change

Generalizations vs v4/v5 (which hardcoded the 5 Brock/Mil pairs):
  - pairs + kinds come from a JSON file (the fix queue for the file)
  - pair kinds and their (proven or anatomical) targets:
      chest : torso/delt  -> 100% J_Chest            (v4 proven, band 8cm)
      neck  : neck/torso, neck/delt, M_Body/M_Head
              -> 50/50 J_Neck/J_Chest               (v4+v5A proven, band 6cm)
      wrist : arm/hand (sub02<>sub04, sub03<>sub05)
              -> 100% J_Wrist_{dominant side}       (anatomical: the joint
              at the seam; side taken from the seam verts' own dominant
              wrist bone, NOT from the scan's side label — YOBJ weights
              are L/R-mirrored vs mesh position. Band 6cm)
  - multi-prim meshes handled (positions merged per mesh, edits per prim)
  - uint8-normalized WEIGHTS_0 handled: read /255, write back with
    largest-remainder quantization so each vert sums to exactly 255
    (v4/v5 would silently truncate float weights to 0/1 on uint8 files)
  - cKDTree distances (exact, fast) instead of the O(n*m) chunked loop
  - NO backup file is written (disk is full; the original is re-fetchable
    from origin by SHA — revert = re-fetch)

NEVER use: repair_seams.py v3 (hard SET tore slits), repair_seams5.py
Part B / repair_delt_flips.py (tore armpits open — ABANDONED).

Usage:
  repair_seams_gen.py <glb> <pairs.json> [--dry-run]
  pairs.json: [{"a": "sub01_yCS_skin", "b": "sub02_yCS_skin",
                "kind": "chest"}, ...]
  Prints a JSON summary to stdout. Exit 0 on success.
"""
import argparse
import json
import math
import struct
import sys

import numpy as np
from scipy.spatial import cKDTree

BAND = {"chest": 0.08, "neck": 0.06, "wrist": 0.06}
SEAM_BIND_M = 0.005


def load_glb(path):
    d = bytearray(open(path, "rb").read())
    jl = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(d[20:20 + jl])
    return d, js, 20 + jl + 8


def acc_data(d, off, js, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    base = off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    comp = {5120: ("b", 1), 5121: ("B", 1), 5122: ("h", 2),
            5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[a["componentType"]]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[a["type"]]
    stride = bv.get("byteStride")
    if stride and stride != comp[1] * ncomp:
        out = np.empty((a["count"], ncomp),
                       dtype=np.int32 if comp[0] != "f" else np.float32)
        for i in range(a["count"]):
            out[i] = struct.unpack_from("<" + comp[0] * ncomp,
                                        d, base + i * stride)
        return out
    return np.frombuffer(bytes(d[base:base + a["count"] * ncomp * comp[1]]),
                         dtype=np.dtype("<" + comp[0])
                         ).reshape(a["count"], ncomp).copy()


def write_acc(d, off, js, idx, arr):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    base = off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    comp = {5120: "b", 5121: "B", 5122: "h", 5123: "H",
            5125: "I", 5126: "f"}[a["componentType"]]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[a["type"]]
    stride = bv.get("byteStride")
    if stride and stride != struct.calcsize(comp) * ncomp:
        for i, row in enumerate(arr):
            struct.pack_into("<" + comp * ncomp, d, base + i * stride,
                             *row)
    else:
        dt = {"b": np.int8, "B": np.uint8, "h": np.int16,
              "H": np.uint16, "I": np.uint32, "f": np.float32}[comp]
        flat = np.ascontiguousarray(arr, dtype=dt).tobytes()
        assert len(flat) == a["count"] * ncomp * struct.calcsize(comp)
        d[base:base + len(flat)] = flat


def quantize_u8_row(weights):
    """Largest-remainder quantization of a 0..1 weight row to uint8
    summing to exactly 255 (keeps C3 exact on uint8 files)."""
    w = np.asarray(weights, dtype=np.float64)
    if w.sum() <= 0:
        return np.zeros(len(w), dtype=np.uint8)
    w = w / w.sum()
    raw = w * 255.0
    base = np.floor(raw).astype(np.int64)
    rem = 255 - int(base.sum())
    frac = raw - base
    order = np.argsort(-frac)
    for k in order[:max(rem, 0)]:
        base[k] += 1
    # if rem < 0 (cannot happen with floor) guard anyway
    return base.astype(np.uint8)


def mesh_prims(js, name):
    """All skinned prims of the (first) mesh with this name."""
    for m in js["meshes"]:
        if m.get("name") == name:
            return [p for p in m["primitives"]
                    if "JOINTS_0" in p["attributes"]]
    raise KeyError(f"mesh {name!r} not found")


def read_mesh(d, off, js, name):
    """Merged positions + per-prim joint/weight arrays for one mesh."""
    prims = mesh_prims(js, name)
    pos_parts, prim_data = [], []
    for p in prims:
        at = p["attributes"]
        pos = acc_data(d, off, js, at["POSITION"]).astype(np.float64)
        J0 = acc_data(d, off, js, at["JOINTS_0"])
        a0 = js["accessors"][at["WEIGHTS_0"]]
        W0 = acc_data(d, off, js, at["WEIGHTS_0"]).astype(np.float64)
        u8_0 = a0["componentType"] == 5121 and a0.get("normalized")
        if u8_0:
            W0 = W0 / 255.0
        J1 = W1 = None
        u8_1 = False
        if "JOINTS_1" in at:
            J1 = acc_data(d, off, js, at["JOINTS_1"])
            a1 = js["accessors"][at["WEIGHTS_1"]]
            W1 = acc_data(d, off, js, at["WEIGHTS_1"]).astype(np.float64)
            u8_1 = a1["componentType"] == 5121 and a1.get("normalized")
            if u8_1:
                W1 = W1 / 255.0
        pos_parts.append(pos)
        prim_data.append({"attrs": at, "n": len(pos), "J0": J0, "W0": W0,
                          "J1": J1, "W1": W1, "u8_0": u8_0, "u8_1": u8_1})
    pos = np.vstack(pos_parts) if pos_parts else np.zeros((0, 3))
    return {"pos": pos, "prims": prim_data}


def vert_weights(md, gidx):
    """Merged per-vert weight dict {joint_idx: weight} for global vert."""
    off = 0
    for pr in md["prims"]:
        if gidx < off + pr["n"]:
            v = gidx - off
            cur = {}
            for J, W in ((pr["J0"], pr["W0"]), (pr["J1"], pr["W1"])):
                if J is None:
                    continue
                for k in range(4):
                    w = float(W[v][k])
                    if w > 1e-6:
                        cur[int(J[v][k])] = cur.get(int(J[v][k]), 0.0) + w
            return cur, pr, v
        off += pr["n"]
    raise IndexError(gidx)


def set_vert_weights(md, gidx, cur):
    """Write a normalized weight dict back into the prim arrays.
    Caller must have capped len(cur) to the prim's capacity (4 slots
    without JOINTS_1, 8 with) — see repair()."""
    off = 0
    for pr in md["prims"]:
        if gidx < off + pr["n"]:
            v = gidx - off
            items = sorted(cur.items(), key=lambda kv: -kv[1])
            J0, W0, J1, W1 = pr["J0"], pr["W0"], pr["J1"], pr["W1"]
            W0[v][:] = 0.0
            J0[v][:] = 0
            if W1 is not None:
                W1[v][:] = 0.0
                J1[v][:] = 0
            for k, (j, w) in enumerate(items):
                if k < 4:
                    J0[v][k] = j
                    W0[v][k] = w
                else:
                    assert J1 is not None, "influence overflow: >4 weights "\
                        "on a prim without JOINTS_1"
                    J1[v][k - 4] = j
                    W1[v][k - 4] = w
            return
        off += pr["n"]
    raise IndexError(gidx)


def repair(path, pairs, dry_run=False):
    d, js, bin_off = load_glb(path)
    nodes = js["nodes"]
    joints = js["skins"][0]["joints"]
    jidx = {nodes[j]["name"]: i for i, j in enumerate(joints)}
    jname = {i: nodes[j]["name"] for i, j in enumerate(joints)}
    names = sorted({p["a"] for p in pairs} | {p["b"] for p in pairs})
    data = {n: read_mesh(d, bin_off, js, n) for n in names}

    # plan: {mesh: {gvert: [(target_dict, t), ...]}}
    plan = {n: {} for n in names}
    report_pairs = []
    for pr in pairs:
        a_name, b_name, kind = pr["a"], pr["b"], pr["kind"]
        if kind not in BAND:
            raise ValueError(f"unknown pair kind {kind!r} "
                             f"for {a_name} <> {b_name}")
        band = BAND[kind]
        # resolve target (wrist needs the dominant wrist bone first)
        tgt = None
        if kind == "chest":
            tgt = {jidx["J_Chest"]: 1.0}
        elif kind == "neck":
            tgt = {jidx["J_Neck"]: 0.5, jidx["J_Chest"]: 0.5}
        # seam verts on both sides (bind < 5 mm)
        tree_a = cKDTree(data[a_name]["pos"])
        tree_b = cKDTree(data[b_name]["pos"])
        d_a, _ = tree_b.query(data[a_name]["pos"], k=1, workers=1)
        d_b, _ = tree_a.query(data[b_name]["pos"], k=1, workers=1)
        seam_a = np.where(d_a < SEAM_BIND_M)[0]
        seam_b = np.where(d_b < SEAM_BIND_M)[0]
        if kind == "wrist":
            agg = {}
            for md, idxs in ((data[a_name], seam_a),
                             (data[b_name], seam_b)):
                for v in idxs:
                    cur, _, _ = vert_weights(md, int(v))
                    for j, w in cur.items():
                        if jname[j].startswith("J_Wrist"):
                            agg[j] = agg.get(j, 0.0) + w
            if not agg:
                raise ValueError(f"wrist pair {a_name} <> {b_name}: "
                                 "no J_Wrist weight on seam verts")
            wj = max(agg.items(), key=lambda kv: kv[1])[0]
            tgt = {wj: 1.0}
        tgt_names = {jname[j]: round(w, 2) for j, w in tgt.items()}
        n_band = 0
        for src, dst, seam_idx in ((a_name, b_name, seam_a),
                                   (b_name, a_name, seam_b)):
            if len(seam_idx) == 0:
                continue
            tree_seam = cKDTree(data[src]["pos"][seam_idx])
            d_seam, _ = tree_seam.query(data[src]["pos"], k=1, workers=1)
            inside = np.where(d_seam < band)[0]
            for v in inside:
                t = 0.5 * (1.0 + math.cos(math.pi * d_seam[v] / band))
                if t < 1e-3:
                    continue
                plan[src].setdefault(int(v), []).append((tgt, float(t)))
            n_band += len(inside)
        report_pairs.append({
            "pair": f"{a_name} <> {b_name}", "kind": kind,
            "target": tgt_names, "band_m": band,
            "seam_verts": int(len(seam_a) + len(seam_b)),
            "band_verts": int(n_band)})
        print(f"  {a_name} <> {b_name} ({kind}, target {tgt_names}): "
              f"seam {len(seam_a) + len(seam_b)} verts, "
              f"band {n_band} verts", flush=True)

    total = 0
    for name, verts in plan.items():
        if not verts:
            continue
        md = data[name]
        for v, blends in verts.items():
            cur, pr, _ = vert_weights(md, v)
            # influence capacity of this prim: 4 slots without
            # JOINTS_1, 8 with (M_Body/M_Head have no JOINTS_1)
            cap = 8 if pr["J1"] is not None else 4
            # ascending t: largest claim applies last at full strength
            for tgt, t in sorted(blends, key=lambda bt: bt[1]):
                nxt = {j: w * (1 - t) for j, w in cur.items()}
                for j, w in tgt.items():
                    nxt[j] = nxt.get(j, 0.0) + w * t
                cur = nxt
            cur = {j: w for j, w in cur.items() if w > 1e-4}
            if len(cur) > cap:
                cur = dict(sorted(cur.items(),
                                  key=lambda kv: -kv[1])[:cap])
            tot = sum(cur.values())
            if tot <= 1e-9:
                continue
            cur = {j: w / tot for j, w in cur.items()}
            set_vert_weights(md, v, cur)
            total += 1
        print(f"  {name}: {len(verts)} verts edited", flush=True)
        if not dry_run:
            for pr in md["prims"]:
                at = pr["attrs"]
                write_acc(d, bin_off, js, at["JOINTS_0"], pr["J0"])
                if pr["u8_0"]:
                    wq = np.zeros_like(pr["W0"], dtype=np.uint8)
                    for r in range(len(pr["W0"])):
                        wq[r] = quantize_u8_row(pr["W0"][r])
                    write_acc(d, bin_off, js, at["WEIGHTS_0"], wq)
                else:
                    write_acc(d, bin_off, js, at["WEIGHTS_0"],
                              pr["W0"].astype(np.float32))
                if pr["J1"] is not None:
                    write_acc(d, bin_off, js, at["JOINTS_1"], pr["J1"])
                    if pr["u8_1"]:
                        wq = np.zeros_like(pr["W1"], dtype=np.uint8)
                        for r in range(len(pr["W1"])):
                            wq[r] = quantize_u8_row(pr["W1"][r])
                        write_acc(d, bin_off, js, at["WEIGHTS_1"], wq)
                    else:
                        write_acc(d, bin_off, js, at["WEIGHTS_1"],
                                  pr["W1"].astype(np.float32))
    if not dry_run:
        open(path, "wb").write(bytes(d))
    print(f"{path}: seam repair gen: {total} verts", flush=True)
    return {"path": path, "verts_edited": total, "pairs": report_pairs,
            "dry_run": dry_run}


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("glb")
    ap.add_argument("pairs")
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()
    pairs = json.load(open(args.pairs))
    out = repair(args.glb, pairs, dry_run=args.dry_run)
    print(json.dumps(out))
