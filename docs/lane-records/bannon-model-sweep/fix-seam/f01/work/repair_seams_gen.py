#!/usr/bin/env python3
"""repair_seams_gen.py — GENERALIZED v4+v5A seam weight repair (F-S1).

Merges bannon-brock-mil-round2/work/repair_seams4.py (v4: wide cosine
falloff band) + repair_seams5.py Part A (neck/delt pairs, ascending-t
blend order) and generalizes the PAIR LIST: the caller passes the
qualifying pairs (from ranked_seam.json) instead of the hardcoded 5.

Mechanism (unchanged from round-2): seam verts (bind-coincident,
<5 mm to the other mesh) on BOTH sides get IDENTICAL weights, so the
meshes move together under pose; the transition spreads over a wide
distance-based cosine band so no shear band forms inside either mesh.
POSITION bytes untouched. Weights re-normalized per vert.

Pair kinds and targets (round-2 precedent + wrist analog):
  chest    torso/delt (sub01<>sub02/03): 100% J_Chest, band 8 cm [v4]
  neck     neck/torso (sub00<>sub01): 50/50 J_Neck/J_Chest, band 6 cm [v4]
  neckdelt neck/delt (sub00<>sub02/03): 50/50 J_Neck/J_Chest, band 6 cm [v5A]
  wrist_L  L wrist (sub02<>sub04): 100% J_Wrist_L, band 6 cm [new]
           — the sub02/sub04 seam is the WRIST (joint at x=0.727, the
           meshes meet at x~0.70-0.74; the elbow joint sits INSIDE
           sub02). Same mechanism: identical weights both sides.
  wrist_R  R wrist (sub03<>sub05): 100% J_Wrist_R, band 6 cm [new]

NEVER v3 (hard SET + 2-ring falloff tore slits) or v5 Part B /
repair_delt_flips.py (tore armpits open — ABANDONED). This script
contains neither mechanism.

Safety: aborts if any WEIGHTS accessor is not float32 (uint8-normalized
weights would be destroyed by a float write — no file in batch b01 is
uint8, verified on file 1). No backup files are written (disk is full);
the driver keeps the pre-repair copy until AFTER is verified.

Usage:
  repair_seams_gen.py <glb> <pairs.json>
  pairs.json: {"pairs": [{"a": "sub01_yCS_skin", "b": "sub03_yCS_skin",
                          "kind": "chest"}, ...]}
Writes in place.
"""
import json, math, struct, sys
import numpy as np

KINDS = {
    # kind: (band_m, priority, target_fn(jidx) -> {joint_index: weight})
    # Priority breaks ties at equal t (round-2's sequential order:
    # v4 chest+neck first, v5A neckdelt last). At a triple junction
    # (sub00/sub01/sub02 corner) a vert can sit ON two seams with t=1
    # from two kinds; without priority the two sides pick different
    # targets and a ~3 mm residual gap survives (gideon run 1). With
    # neckdelt > neck > chest, every triple-junction vert converges to
    # the 50/50 J_Neck/J_Chest target on ALL sides -> 0.0 mm.
    # (neck and neckdelt share the same target, so a neck-vs-neckdelt
    # tie is harmless either way; the chest-vs-neck tie is the one
    # that matters, and neck wins it.)
    "chest": (0.08, 0, lambda j: {j["J_Chest"]: 1.0}),
    "neck": (0.06, 1, lambda j: {j["J_Neck"]: 0.5, j["J_Chest"]: 0.5}),
    "neckdelt": (0.06, 2, lambda j: {j["J_Neck"]: 0.5, j["J_Chest"]: 0.5}),
    "wrist_L": (0.06, 0, lambda j: {j["J_Wrist_L"]: 1.0}),
    "wrist_R": (0.06, 0, lambda j: {j["J_Wrist_R"]: 1.0}),
}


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


def nearest_dists(A, B):
    out = np.empty(len(A))
    for i in range(0, len(A), 512):
        chunk = A[i:i + 512]
        d2 = ((chunk[:, None, :] - B[None, :, :]) ** 2).sum(axis=2)
        out[i:i + 512] = np.sqrt(d2.min(axis=1))
    return out


def repair(path, pairs):
    d, js, bin_off = load_glb(path)
    nodes = js["nodes"]
    joints = js["skins"][0]["joints"]
    jidx = {nodes[j]["name"]: i for i, j in enumerate(joints)}
    meshes = {m["name"]: m for m in js["meshes"]}
    names = sorted({p["a"] for p in pairs} | {p["b"] for p in pairs})
    data = {}
    for name in names:
        m = meshes[name]
        pr = m["primitives"][0]
        attrs = pr["attributes"]
        # SAFETY: weights must be float32; uint8-normalized would be
        # destroyed by the float write path.
        for wk in ("WEIGHTS_0", "WEIGHTS_1"):
            if wk in attrs:
                a = js["accessors"][attrs[wk]]
                assert a["componentType"] == 5126, (
                    f"{name} {wk} componentType {a['componentType']} "
                    f"!= float32 — aborting, do not run on uint8 weights")
        pos = acc_data(d, bin_off, js, attrs["POSITION"])
        J0 = acc_data(d, bin_off, js, attrs["JOINTS_0"])
        W0 = acc_data(d, bin_off, js,
                      attrs["WEIGHTS_0"]).astype(np.float64)
        J1 = W1 = None
        if "JOINTS_1" in attrs:
            J1 = acc_data(d, bin_off, js, attrs["JOINTS_1"])
            W1 = acc_data(d, bin_off, js,
                          attrs["WEIGHTS_1"]).astype(np.float64)
        data[name] = {"pos": pos, "J0": J0, "W0": W0, "J1": J1, "W1": W1,
                      "attrs": attrs}
    plan = {name: {} for name in data}
    for p in pairs:
        a_name, b_name, kind = p["a"], p["b"], p["kind"]
        band, prio, tgt_fn = KINDS[kind]
        tgt = tgt_fn(jidx)
        for src, dst in ((a_name, b_name), (b_name, a_name)):
            dd = nearest_dists(data[src]["pos"], data[dst]["pos"])
            seam_idx = np.where(dd < 0.005)[0]
            if len(seam_idx) == 0:
                print(f"  {src} <- {dst} ({kind}): NO seam verts!")
                continue
            d_seam = nearest_dists(data[src]["pos"],
                                   data[src]["pos"][seam_idx])
            inside = np.where(d_seam < band)[0]
            for v in inside:
                t = 0.5 * (1.0 + math.cos(math.pi * d_seam[v] / band))
                if t < 1e-3:
                    continue
                plan[src].setdefault(int(v), []).append(
                    (tgt, float(t), prio))
            print(f"  {src} <- {dst} ({kind}): seam {len(seam_idx)} "
                  f"verts, band {len(inside)} verts")
    total = 0
    for name, verts in plan.items():
        if not verts:
            continue
        dd = data[name]
        J0, W0, J1, W1 = dd["J0"], dd["W0"], dd["J1"], dd["W1"]
        for v, blends in verts.items():
            cur = {}
            for J, W in ((J0, W0), (J1, W1)):
                if J is None:
                    continue
                for k in range(4):
                    w = float(W[v][k])
                    if w > 1e-6:
                        cur[int(J[v][k])] = cur.get(int(J[v][k]),
                                                    0.0) + w
            # ascending (t, priority) (v5 fix + triple-junction fix):
            # the largest claim applies last at full strength, so a t=1
            # seam claim is never diluted; at equal t the higher
            # priority kind wins, so all sides of a triple junction
            # converge to the same target.
            for tgt, t, _prio in sorted(blends,
                                        key=lambda bt: (bt[1], bt[2])):
                nxt = {j: w * (1 - t) for j, w in cur.items()}
                for j, w in tgt.items():
                    nxt[j] = nxt.get(j, 0.0) + w * t
                cur = nxt
            cur = {j: w for j, w in cur.items() if w > 1e-4}
            max_inf = 8 if J1 is not None else 4
            if len(cur) > max_inf:
                cur = dict(sorted(cur.items(),
                                  key=lambda kv: -kv[1])[:max_inf])
            tot = sum(cur.values())
            if tot <= 1e-9:
                continue
            cur = {j: w / tot for j, w in cur.items()}
            items = sorted(cur.items(), key=lambda kv: -kv[1])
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
                    J1[v][k - 4] = j
                    W1[v][k - 4] = w
            total += 1
        print(f"  {name}: seam repair: {len(verts)} verts")
        attrs = dd["attrs"]
        write_acc(d, bin_off, js, attrs["JOINTS_0"], J0)
        write_acc(d, bin_off, js, attrs["WEIGHTS_0"],
                  W0.astype(np.float32))
        if J1 is not None:
            write_acc(d, bin_off, js, attrs["JOINTS_1"], J1)
            write_acc(d, bin_off, js, attrs["WEIGHTS_1"],
                      W1.astype(np.float32))
    open(path, "wb").write(bytes(d))
    print(f"{path}: seam repair: {total} verts, {len(pairs)} pairs")


if __name__ == "__main__":
    spec = json.load(open(sys.argv[2]))
    repair(sys.argv[1], spec["pairs"])
