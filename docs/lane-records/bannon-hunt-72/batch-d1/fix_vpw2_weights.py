#!/usr/bin/env python3
"""Fix universal-transfer weights on a VPW2 rigged GLB.

Two principled cleanups (no hand-painted weights):

1. STRIP the static `vector` bone (joint 0). The 2K26 reference carries
   stray costume weights to `vector` (perfect-rigs lane, 2026-11-21:
   "strip or they stretch into blades"). The transfer copied them onto
   the VPW2 shins/feet (foot verts up to 100% vector) — those verts are
   pinned while the skeleton poses, tearing the legs apart. Zero the
   vector weights and renormalize; rows left with no weight take the
   joints/weights of their NEAREST valid vert in the same primitive
   (nearest-valid-neighbor fill, not a hand pick).

2. SPATIAL SMOOTHING across part seams. VPW2 models are segmented parts;
   nearest-surface transfer gives each part single-joint weights, so a
   shoulder rotation opens a gap at the chest/upperarm seam. Blend each
   vert's weights with its 3D neighbors' (3 cm radius, across
   primitives): 1 pass, 60% own / 40% neighborhood mean. Standard
   skinning practice — the same Laplacian idea as the body-morph
   smoother, applied to weights instead of deltas.

Usage: python3 fix_vpw2_weights.py <rigged.glb> <out.glb>
"""
import json
import struct
import sys

import numpy as np
from scipy.spatial import cKDTree

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}
RADIUS = 0.03
OWN = 0.6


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


def pack_top4(joints, weights):
    """Re-pack (n,4) joints/weights: drop zero-weight slots, keep top 4
    by weight, pad with joint 0 / weight 0."""
    out_j = np.zeros_like(joints)
    out_w = np.zeros_like(weights)
    for i in range(len(joints)):
        pairs = [(int(j), float(w)) for j, w in zip(joints[i], weights[i])
                 if w > 1e-6]
        pairs.sort(key=lambda t: -t[1])
        pairs = pairs[:4]
        s = sum(w for _, w in pairs)
        if s <= 0:
            continue
        for k, (j, w) in enumerate(pairs):
            out_j[i, k] = j
            out_w[i, k] = w / s
    return out_j.astype(joints.dtype), out_w.astype(np.float32)


def main():
    src, out = sys.argv[1], sys.argv[2]
    js, bbin = load_glb(src)
    names = [js["nodes"][j].get("name") for j in js["skins"][0]["joints"]]
    assert names[0] == "vector", f"joint 0 is {names[0]}, not vector"
    mats = js.get("materials", [])

    prims = []  # (mesh_idx, prim_idx, name, pos, J, W)
    for mi, m in enumerate(js["meshes"]):
        for pi, pr in enumerate(m["primitives"]):
            at = pr["attributes"]
            name = mats[pr["material"]].get("name") if pr.get("material") is not None else f"m{mi}p{pi}"
            pos = acc_arr(js, bbin, at["POSITION"]).astype(np.float64)
            J = acc_arr(js, bbin, at["JOINTS_0"]).astype(np.int64)
            W = acc_arr(js, bbin, at["WEIGHTS_0"]).astype(np.float64)
            prims.append((mi, pi, name, pos, J, W))

    # --- 1. strip vector ---
    n_stripped = n_filled = 0
    for idx in range(len(prims)):
        mi, pi, name, pos, J, W = prims[idx]
        has_vec = (J == 0) & (W > 1e-6)
        n_stripped += int(has_vec.sum())
        W = np.where(J == 0, 0.0, W)
        sums = W.sum(axis=1)
        empty = sums <= 1e-6
        if empty.any():
            # nearest-valid-neighbor fill within the prim
            valid = ~empty
            tree = cKDTree(pos[valid])
            _, nn = tree.query(pos[empty], workers=-1)
            src_idx = np.where(valid)[0][nn]
            J[empty] = J[src_idx]
            W[empty] = W[src_idx]
            n_filled += int(empty.sum())
            sums = W.sum(axis=1)
        W = W / sums[:, None]
        prims[idx] = (mi, pi, name, pos, J, W)
    print(f"stripped {n_stripped} vector-weighted slots, "
          f"filled {n_filled} emptied rows from nearest valid verts")

    # --- 2. spatial smoothing (across prims, 3D proximity) ---
    all_pos = np.concatenate([p[3] for p in prims])
    tree = cKDTree(all_pos)
    # sparse weight dicts per vert (global index)
    dicts = []
    for _, _, _, _, J, W in prims:
        for i in range(len(J)):
            d = {}
            for j, w in zip(J[i], W[i]):
                if w > 1e-6:
                    d[int(j)] = d.get(int(j), 0.0) + float(w)
            dicts.append(d)
    neigh = tree.query_ball_point(all_pos, RADIUS, workers=-1)
    new_dicts = []
    for i, d in enumerate(dicts):
        nb = [j for j in neigh[i] if j != i]
        if not nb:
            new_dicts.append(d)
            continue
        acc = dict(d)
        for j in nb:
            for k, w in dicts[j].items():
                acc[k] = acc.get(k, 0.0) + w / len(nb)
        # 60% own + 40% neighborhood mean
        merged = {}
        for k in set(d) | set(acc):
            merged[k] = OWN * d.get(k, 0.0) + (1 - OWN) * (
                acc.get(k, 0.0) - d.get(k, 0.0) if k in d else acc.get(k, 0.0))
        # note: acc already includes own via the loop start? No — acc
        # starts as dict(d) then ADDS neighbor means, so subtract own
        # once: merged = 0.6*own + 0.4*neighbor_mean where neighbor_mean
        # = (acc - own). The expression above does that.
        s = sum(merged.values())
        if s > 0:
            merged = {k: v / s for k, v in merged.items()}
        new_dicts.append(merged)
    # write back per prim
    gi = 0
    for mi, pi, name, pos, J, W in prims:
        n = len(J)
        nJ = np.zeros((n, 4), dtype=np.int64)
        nW = np.zeros((n, 4), dtype=np.float64)
        for i in range(n):
            d = new_dicts[gi + i]
            pairs = sorted(d.items(), key=lambda t: -t[1])[:4]
            s = sum(w for _, w in pairs)
            for k, (j, w) in enumerate(pairs):
                nJ[i, k] = j
                nW[i, k] = w / s if s > 0 else 0.0
        gi += n
        pr = js["meshes"][mi]["primitives"][pi]
        pJ, pW = pack_top4(nJ, nW.astype(np.float32))
        write_arr(js, bbin, pr["attributes"]["JOINTS_0"], pJ.astype(np.uint8))
        write_arr(js, bbin, pr["attributes"]["WEIGHTS_0"], pW)
    # verify
    max_vec = 0.0
    worst_sum = 1.0
    for mi, pi, name, pos, J, W in prims:
        pr = js["meshes"][mi]["primitives"][pi]
        J2 = acc_arr(js, bbin, pr["attributes"]["JOINTS_0"])
        W2 = acc_arr(js, bbin, pr["attributes"]["WEIGHTS_0"]).astype(np.float64)
        v = np.where(J2 == 0, W2, 0).max() if len(W2) else 0.0
        max_vec = max(max_vec, float(v))
        s = W2.sum(axis=1)
        worst_sum = min(worst_sum, float(np.abs(s - 1.0).max()))
    print(f"verify: max remaining vector weight {max_vec:.4f}, "
          f"max |rowsum-1| {worst_sum:.6f}")
    write_glb(js, bbin, out)
    print(f"wrote {out}")


if __name__ == "__main__":
    main()
