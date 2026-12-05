#!/usr/bin/env python3
"""repair_seams_general.py — generalized round-2 seam repair (v4 + v5A).

Same proven mechanism as bannon-brock-mil-round2/work/repair_seams4.py
(v4: wide cosine falloff band) + repair_seams5.py Part A (neck/delt
pairs, ascending-t blend order), generalized to ANY qualifying pair
from scan-seam/ranked_seam.json — not just the 5 hardcoded round-2 pairs.

Mechanism: seam verts (bind-coincident, <5 mm to the other mesh) on
BOTH sides get IDENTICAL weights, so the meshes move together under
pose. The transition spreads over a wide distance-based cosine band
so no edge stretches enough to flip or tear (v3's hard SET + 2-ring
falloff TORE SLITS — never use it; v5 Part B tore armpits open —
ABANDONED, never use it).

Targets by pair role (proven targets where round-2 proved them):
  head <> torso   50/50 J_Neck/J_Chest, band 6 cm  (v4 neck)
  head <> arm     50/50 J_Neck/J_Chest, band 6 cm  (v5A neck/delt)
  torso <> arm    100% J_Chest,          band 8 cm  (v4 chest)
  arm <> hand     100% J_Wrist_{side},   band 4 cm  (wrist seam: the
                  arm-side seam verts follow a FROZEN elbow-twist
                  helper while the hand side follows the wrist —
                  the wrist bone is the anatomically correct target)
  anything else   averaged J_-only target from both sides' seam verts
                  (helpers excluded — frozen helpers must not enter
                  the target), band 6 cm.

Roles are detected from mesh geometry + dominant bones (NOT sub index:
revolt/wisteria/forest_isle shift the body subs by +7).
POSITION bytes untouched. Weights are renormalized per vert; uint8
normalized WEIGHTS are handled in 0-1 space and written back with
largest-remainder rounding so each vert sums to exactly 255.

Usage:
  repair_seams_general.py <glb> <shipped-path> [--dry-run]
Pairs come from ranked_seam.json (qualifies=true). Writes in place.
"""
import json, math, os, struct, sys
import numpy as np

RANKED = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/ranked_seam.json")
# Raw S1 results carry ALL adjacent pairs (ranked_seam.json keeps only
# coincident ones). Near-miss seams live here: a true torso/arm seam
# whose bind mean is 1.02 mm (cedar sub01<>sub03) misses the 1.0 mm
# coincidence cutoff by 0.02 mm but opens 36.8 mm under pose — it must
# be repaired like any other seam. Rule: non-coincident, bind mean
# < 1.5 mm, posed mean > 2.0 mm, posed max > 5.0 mm, and it OPENS
# (posed mean > 2x bind mean — layered face parts keep posed == bind).
RAW_RESULTS = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/work/results_all.jsonl")
SEAM_BIND = 0.005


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


def mesh_role(name, pos, J0, W0, jname):
    """head / torso / arm / hand / leg / foot / other, from geometry +
    dominant bones (index-independent)."""
    if name == "M_Head":
        return "head"
    if name == "M_Body":
        return "torso"
    # dominant-bone fractions over the whole mesh
    acc = {}
    for k in range(4):
        for j, w in zip(J0[:, k], W0[:, k]):
            if w > 1e-6:
                acc[int(j)] = acc.get(int(j), 0.0) + float(w)
    tot = sum(acc.values()) or 1.0
    frac = {jname[j]: w / tot for j, w in acc.items()}
    finger_f = sum(v for n, v in frac.items()
                   if ("F0_" in n or "F1_" in n or "F2_" in n or "F3_" in n)
                   and n.startswith("J_"))
    mn, mx = pos.min(0), pos.max(0)
    xmax = max(abs(mn[0]), abs(mx[0]))
    ymid = (mn[1] + mx[1]) / 2
    # head bones: J_Head alone can be diluted (revolt's sub00 carries
    # J_Tongue/J_Eye weights that swamp J_Head) — count the whole head set.
    head_bones = {"J_Head", "J_Eye_L", "J_Eye_R", "J_Jaw",
                  "J_Tongue1", "J_Tongue2", "J_Tongue3", "J_Tongue4"}
    head_f = sum(v for n, v in frac.items() if n in head_bones)
    if head_f > 0.5 or (ymid > 1.6 and xmax < 0.35):
        return "head"
    if finger_f > 0.25:
        return "hand"
    if ymid < 0.15 and xmax < 0.35:
        return "foot"
    if ymid < 1.0 and xmax < 0.35:
        return "leg"
    if xmax > 0.5:
        return "arm"
    return "torso"


def quantize_u8(weights):
    """Largest-remainder rounding of float weights (sum 1.0) to uint8
    values summing to exactly 255."""
    scaled = np.array(weights, dtype=np.float64) * 255.0
    base = np.floor(scaled).astype(int)
    rem = 255 - int(base.sum())
    order = np.argsort(-(scaled - base))
    for i in order[:rem]:
        base[i] += 1
    return base


def repair(path, shipped, dry_run=False, extra_pairs=()):
    rank = json.load(open(RANKED))
    rec = next(f for f in rank["files"] if f["shipped"] == shipped)
    pairs = [(p["pair"].split(" <> ")[0], p["pair"].split(" <> ")[1])
             for p in rec["pairs"] if p.get("qualifies")]
    # explicit extra pairs (same proven mechanism; for non-qualifying
    # pairs with a real >5mm opening the S1 mean screen missed — e.g.
    # machine_tiger's neck pair 1.9/13.33, wrist-R pairs 1.6-1.9/6.5-7.7)
    for ep in extra_pairs:
        pr = tuple(s.strip() for s in ep.split(" <> "))
        if len(pr) == 2 and pr not in pairs and (pr[1], pr[0]) not in pairs:
            print(f"  extra pair included: {ep}")
            pairs.append(pr)
    # near-miss seams (see RAW_RESULTS note above)
    if os.path.exists(RAW_RESULTS):
        for line in open(RAW_RESULTS):
            rr = json.loads(line)
            if rr.get("shipped") != shipped:
                continue
            for p in rr.get("pairs", []):
                if p.get("seam_class") == "coincident":
                    continue
                bm = p.get("bind_mean_mm", 99)
                mean = p.get("mean_gap_mm", 0)
                mx = p.get("max_gap_mm", 0)
                if bm < 1.5 and mean > 2.0 and mx > 5.0 and mean > bm * 2:
                    pr = (p["pair"].split(" <> ")[0],
                          p["pair"].split(" <> ")[1])
                    if pr not in pairs and (pr[1], pr[0]) not in pairs:
                        print(f"  near-miss seam included: {p['pair']} "
                              f"(bind {bm}mm, posed {mean}/{mx}mm)")
                        pairs.append(pr)
            break
    if not pairs:
        print("no qualifying pairs — nothing to do")
        return 0
    d, js, off = load_glb(path)
    nodes = js["nodes"]
    joints = js["skins"][0]["joints"]
    jidx = {nodes[j]["name"]: i for i, j in enumerate(joints)}
    jname = {i: nodes[j].get("name") for i, j in enumerate(joints)}
    meshes = {m["name"]: m for m in js["meshes"]}

    need = set()
    for a, b in pairs:
        need.add(a); need.add(b)
    data = {}
    for name in sorted(need):
        m = meshes[name]
        # MULTIPRIM PATCH (h03, wk files): the original reads only
        # primitives[0]; wk meshes split across 2-4 prims, and the seam
        # verts live in later prims ("NO seam verts" on 5 of this
        # lane's wk pairs). Concatenate ALL prims; blend logic below
        # works on the concatenated arrays unchanged; write-back
        # splits per prim. Float weights only — u8 prims raise.
        poss, J0s, W0s, J1s, W1s = [], [], [], [], []
        prims, maxinf = [], []
        any_j1 = False
        for pr in m["primitives"]:
            at = pr["attributes"]
            n = len(acc_data(d, off, js, at["POSITION"]))
            w0a = js["accessors"][at["WEIGHTS_0"]]
            u8_0 = bool(w0a.get("normalized")) and w0a["componentType"] == 5121
            if u8_0:
                raise RuntimeError(f"{name}: u8 WEIGHTS_0 in a prim — "
                                   "multiprim variant is float-only; "
                                   "use the original tool")
            has_j1 = "JOINTS_1" in at
            if has_j1:
                w1a = js["accessors"][at["WEIGHTS_1"]]
                u8_1 = bool(w1a.get("normalized")) and w1a["componentType"] == 5121
                if u8_1:
                    raise RuntimeError(f"{name}: u8 WEIGHTS_1 in a prim — "
                                       "multiprim variant is float-only")
                any_j1 = True
            off0 = sum(p["count"] for p in prims)
            prims.append({"offset": off0, "count": n, "attrs": at,
                          "has_j1": has_j1})
            maxinf.extend([8 if has_j1 else 4] * n)
            poss.append(acc_data(d, off, js, at["POSITION"]).astype(np.float64))
            J0s.append(acc_data(d, off, js, at["JOINTS_0"]))
            W0s.append(acc_data(d, off, js, at["WEIGHTS_0"]).astype(np.float64))
            if has_j1:
                J1s.append(acc_data(d, off, js, at["JOINTS_1"]))
                W1s.append(acc_data(d, off, js, at["WEIGHTS_1"]).astype(np.float64))
            else:
                J1s.append(np.zeros((n, 4), dtype=np.int32))
                W1s.append(np.zeros((n, 4), dtype=np.float64))
        pos = np.concatenate(poss)
        J0 = np.concatenate(J0s)
        W0 = np.concatenate(W0s)
        J1 = np.concatenate(J1s) if any_j1 else None
        W1 = np.concatenate(W1s) if any_j1 else None
        role = mesh_role(name, pos, J0, W0, jname)
        data[name] = {"pos": pos, "J0": J0, "W0": W0, "J1": J1, "W1": W1,
                      "attrs": m["primitives"][0]["attributes"],
                      "u8_0": False, "u8_1": False, "role": role,
                      "prims": prims,
                      "maxinf": np.array(maxinf, dtype=np.int32)}
        print(f"  {name}: role={role} prims={len(prims)} "
              f"verts={len(pos)} u8=False/False")

    def seam_idx(src, dst):
        dd = nearest_dists(data[src]["pos"], data[dst]["pos"])
        return np.where(dd < SEAM_BIND)[0]

    def j_only_mean(name, idx):
        """Mean J_-only weight distribution over verts idx."""
        dd = data[name]
        acc = {}
        for J, W in ((dd["J0"], dd["W0"]), (dd["J1"], dd["W1"])):
            if J is None:
                continue
            for v in idx:
                for k in range(4):
                    w = float(W[v][k])
                    j = int(J[v][k])
                    if w > 1e-6 and jname[j].startswith("J_"):
                        acc[j] = acc.get(j, 0.0) + w
        tot = sum(acc.values())
        if tot <= 1e-9:
            return {}
        return {j: w / tot for j, w in acc.items()}

    plan = {name: {} for name in data}
    for a, b in pairs:
        ra, rb = data[a]["role"], data[b]["role"]
        key = tuple(sorted((ra, rb)))
        # seam verts on both sides (needed for wrist-side + fallback)
        sa = seam_idx(a, b)
        sb = seam_idx(b, a)
        if len(sa) == 0 or len(sb) == 0:
            print(f"  {a} <> {b} ({ra}/{rb}): NO seam verts — skip")
            continue
        if key == ("arm", "head") or key == ("head", "torso"):
            tgt = {jidx["J_Neck"]: 0.5, jidx["J_Chest"]: 0.5}
            band = 0.06
            why = "neck 50/50 (v4/v5A)"
        elif key == ("arm", "torso"):
            tgt = {jidx["J_Chest"]: 1.0}
            band = 0.08
            why = "chest 100% (v4)"
        elif key == ("arm", "hand"):
            # side-matched wrist bone: most J_Wrist weight on the pair,
            # in ABSOLUTE terms (fraction of total seam-vert weight —
            # the J_-only-normalized mean hides trace weights: revolt's
            # R-side seam verts carry a 0.005 trace of J_Wrist_R that
            # normalizes to ~0.5 within the tiny J_ mass and picks the
            # WRONG side). Below 0.05 absolute, fall back to the hand
            # mesh's finger-bone side.
            cand = {}
            for nm, idx in ((a, sa), (b, sb)):
                dd = data[nm]
                for J, W in ((dd["J0"], dd["W0"]), (dd["J1"], dd["W1"])):
                    if J is None:
                        continue
                    for v in idx:
                        for k in range(4):
                            w = float(W[v][k])
                            j = int(J[v][k])
                            if w > 1e-6 and jname[j].startswith("J_Wrist"):
                                cand[j] = cand.get(j, 0.0) + w / len(idx)
            if cand and max(cand.values()) < 0.05:
                cand = {}
            if not cand:
                # seam verts carry NO J_ weights at all (revolt's L
                # wrist: 100% twist helpers) — side-match from the hand
                # mesh's dominant finger bones instead.
                hand = a if data[a]["role"] == "hand" else b
                dd = data[hand]
                side_acc = {}
                for J, W in ((dd["J0"], dd["W0"]), (dd["J1"], dd["W1"])):
                    if J is None:
                        continue
                    for v in range(len(W)):
                        for k in range(4):
                            w = float(W[v][k])
                            n = jname[int(J[v][k])]
                            if w > 1e-6 and n.startswith("J_") and (
                                    "F0_" in n or "F1_" in n or "F2_" in n
                                    or "F3_" in n):
                                side = n.rsplit("_", 1)[1]
                                side_acc[side] = (side_acc.get(side, 0.0)
                                                  + w)
                if side_acc:
                    side = max(side_acc, key=side_acc.get)
                    wj = jidx.get(f"J_Wrist_{side}")
                    if wj is not None:
                        cand = {wj: 1.0}
            if not cand:
                print(f"  {a} <> {b}: no J_Wrist in seam weights "
                      f"and no finger side — skip")
                continue
            wj = max(cand, key=cand.get)
            tgt = {wj: 1.0}
            band = 0.04
            why = f"wrist {jname[wj]} 100%"
        else:
            # fallback: averaged J_-only target from both sides
            ma, mb = j_only_mean(a, sa), j_only_mean(b, sb)
            tgt = {}
            for j in set(ma) | set(mb):
                tgt[j] = (ma.get(j, 0.0) + mb.get(j, 0.0)) / 2.0
            tot = sum(tgt.values())
            if tot <= 1e-9:
                print(f"  {a} <> {b} ({ra}/{rb}): no J_ weights — skip")
                continue
            tgt = {j: w / tot for j, w in tgt.items()}
            band = 0.06
            why = "avg J_-only fallback"
        print(f"  {a} <> {b} ({ra}/{rb}): {why} band={band*100:.0f}cm "
              f"seam n={len(sa)}/{len(sb)}")
        for src, dst, sidx in ((a, b, sa), (b, a, sb)):
            d_seam = nearest_dists(data[src]["pos"],
                                   data[src]["pos"][sidx])
            inside = np.where(d_seam < band)[0]
            for v in inside:
                t = 0.5 * (1.0 + math.cos(math.pi * d_seam[v] / band))
                if t < 1e-3:
                    continue
                plan[src].setdefault(int(v), []).append((tgt, float(t)))
            print(f"    {src}: band {len(inside)} verts")

    if dry_run:
        print("dry run — no write")
        return sum(len(v) for v in plan.values())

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
                        cur[int(J[v][k])] = cur.get(int(J[v][k]), 0.0) + w
            # ascending t (v5 fix): the largest claim applies last at
            # full strength, so a t=1 seam claim is never diluted.
            for tgt, t in sorted(blends, key=lambda bt: bt[1]):
                nxt = {j: w * (1 - t) for j, w in cur.items()}
                for j, w in tgt.items():
                    nxt[j] = nxt.get(j, 0.0) + w * t
                cur = nxt
            cur = {j: w for j, w in cur.items() if w > 1e-4}
            # meshes without JOINTS_1 hold only 4 influences — cap the
            # list there (revolt's hands crashed the writer otherwise).
            max_items = int(dd["maxinf"][v]) if "maxinf" in dd else (8 if J1 is not None else 4)
            if len(cur) > max_items:
                cur = dict(sorted(cur.items(),
                                  key=lambda kv: -kv[1])[:max_items])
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
            if dd["u8_0"] or dd["u8_1"]:
                # uint8 normalized: quantize the COMBINED 8 slots to
                # sum exactly 255 (largest remainder).
                w8 = [w for _, w in items] + [0.0] * (8 - len(items))
                q8 = quantize_u8(w8)
                for k, (j, w) in enumerate(items):
                    if k < 4:
                        J0[v][k] = j
                        W0[v][k] = q8[k] / 255.0
                    else:
                        J1[v][k - 4] = j
                        W1[v][k - 4] = q8[k] / 255.0
                # write back as raw uint8 below via the u8 flag path
                dd.setdefault("u8_rows", {})[v] = q8
            else:
                for k, (j, w) in enumerate(items):
                    if k < 4:
                        J0[v][k] = j
                        W0[v][k] = w
                    else:
                        J1[v][k - 4] = j
                        W1[v][k - 4] = w
            total += 1
        print(f"  {name}: repaired {len(verts)} verts")
        # MULTIPRIM PATCH: split the concatenated arrays back per
        # prim and write each prim's own accessors (float only — the
        # loader raises on u8 prims, so the u8 branches are dead here).
        for pr in dd["prims"]:
            o, n = pr["offset"], pr["count"]
            at = pr["attrs"]
            write_acc(d, off, js, at["JOINTS_0"], J0[o:o + n])
            write_acc(d, off, js, at["WEIGHTS_0"],
                      W0[o:o + n].astype(np.float32))
            if pr["has_j1"]:
                write_acc(d, off, js, at["JOINTS_1"], J1[o:o + n])
                write_acc(d, off, js, at["WEIGHTS_1"],
                          W1[o:o + n].astype(np.float32))
    open(path, "wb").write(bytes(d))
    print(f"{path}: seam repair general: {total} verts")
    return total


if __name__ == "__main__":
    dry = "--dry-run" in sys.argv
    args = [a for a in sys.argv[1:] if a != "--dry-run"]
    extra = []
    if "--extra" in args:
        i = args.index("--extra")
        extra = args[i + 1:]
        args = args[:i]
    repair(args[0], args[1], dry_run=dry, extra_pairs=extra)
