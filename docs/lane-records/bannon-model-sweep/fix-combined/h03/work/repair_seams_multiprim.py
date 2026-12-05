#!/usr/bin/env python3
"""repair_seams_multiprim.py — repair_seams_general.py + multi-prim meshes.

C-S1 patch (2026-11-24): wk meshes carry MULTIPLE primitives per mesh
(mesh_07 = boots/hand/leg/me in 4 prims). The F-S2 tool reads only
primitives[0], so it found NO seam verts and skipped every wk seam
whose verts live on later prims (inoue mesh_03<>mesh_13,
mesh_11<>mesh_19; hansen mesh_07<>mesh_15). This copy merges ALL prims
per mesh exactly like scan_seam.py's posed_mesh(), with per-prim
write-back (offsets, per-prim JOINTS_1 presence, per-prim u8 flags).
Same proven mechanism otherwise (v4 wide cosine band + v5A targets).
Use ONLY for multi_other (wk) files; YOBJ files use the F-S2 tool.

repair_seams_general.py — generalized round-2 seam repair (v4 + v5A).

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


def nearest_idx(A, B):
    """(dists, indices) of the nearest point in B for each point in A."""
    dd = np.empty(len(A))
    ii = np.empty(len(A), dtype=np.int64)
    for i in range(0, len(A), 512):
        chunk = A[i:i + 512]
        d2 = ((chunk[:, None, :] - B[None, :, :]) ** 2).sum(axis=2)
        ii[i:i + 512] = d2.argmin(axis=1)
        dd[i:i + 512] = np.sqrt(d2.min(axis=1))
    return dd, ii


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
        # MULTI-PRIM (wk): merge ALL prims of the mesh, exactly like
        # scan_seam.py's posed_mesh() — the F-S2 tool read only prim 0
        # and skipped every wk seam whose verts live on later prims.
        poss, J0s, W0s, J1s, W1s = [], [], [], [], []
        prims, vprim = [], []
        any_j1 = False
        for pr in m["primitives"]:
            at = pr["attributes"]
            ppos = acc_data(d, off, js, at["POSITION"]).astype(np.float64)
            n = len(ppos)
            pJ0 = acc_data(d, off, js, at["JOINTS_0"])
            w0a = js["accessors"][at["WEIGHTS_0"]]
            pW0 = acc_data(d, off, js, at["WEIGHTS_0"]).astype(np.float64)
            u8_0 = bool(w0a.get("normalized")) and w0a["componentType"] == 5121
            if u8_0:
                pW0 = pW0 / 255.0
            has_j1 = "JOINTS_1" in at and "WEIGHTS_1" in at
            u8_1 = False
            if has_j1:
                any_j1 = True
                pJ1 = acc_data(d, off, js, at["JOINTS_1"])
                w1a = js["accessors"][at["WEIGHTS_1"]]
                pW1 = acc_data(d, off, js, at["WEIGHTS_1"]).astype(np.float64)
                u8_1 = bool(w1a.get("normalized")) and w1a["componentType"] == 5121
                if u8_1:
                    pW1 = pW1 / 255.0
            else:
                pJ1 = np.zeros((n, 4), dtype=np.int32)
                pW1 = np.zeros((n, 4), dtype=np.float64)
            start = sum(len(x) for x in poss)
            prims.append({"attrs": at, "start": start, "count": n,
                          "u8_0": u8_0, "u8_1": u8_1, "has_j1": has_j1})
            vprim.extend([len(prims) - 1] * n)
            poss.append(ppos); J0s.append(pJ0); W0s.append(pW0)
            J1s.append(pJ1); W1s.append(pW1)
        pos = np.vstack(poss)
        J0 = np.vstack(J0s); W0 = np.vstack(W0s)
        J1 = np.vstack(J1s) if any_j1 else None
        W1 = np.vstack(W1s) if any_j1 else None
        u8_0 = any(p["u8_0"] for p in prims)
        u8_1 = any(p["u8_1"] for p in prims)
        role = mesh_role(name, pos, J0, W0, jname)
        data[name] = {"pos": pos, "J0": J0, "W0": W0, "J1": J1, "W1": W1,
                      "attrs": prims[0]["attrs"], "u8_0": u8_0, "u8_1": u8_1,
                      "role": role, "prims": prims,
                      "vprim": np.array(vprim, dtype=np.int32)}
        print(f"  {name}: role={role} u8={u8_0}/{u8_1} "
              f"prims={len(prims)} verts={len(pos)}")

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

    # UNIFIED-GROUP PLAN (wk): per-pair targets CONFLICT when one
    # vert belongs to two repair pairs — the last t=1 claim wins and
    # its counterpart on the other mesh keeps the other pair's target
    # (hansen run 2: 23<>24 stuck at 12.97mm, 23<>27 pushed 3.78 ->
    # 9.78mm). Instead, group ALL coincident seam verts across ALL
    # repair pairs into connected components over the 5mm bind graph
    # and give each group ONE target = mean J_-only weights of its
    # members. Coincident verts on different meshes then get
    # IDENTICAL weights by construction. Band verts blend toward
    # their nearest seam vert's group target (wide cosine band, 6cm).
    # J_Shoulder* is excluded from targets (round-2: the shoulder
    # transform is broken under the direct-applied 2K26 pose — the
    # v4 chest target excludes it for the same reason).
    def vert_jonly(nm, v):
        dd = data[nm]
        acc = {}
        for J, W in ((dd["J0"], dd["W0"]), (dd["J1"], dd["W1"])):
            if J is None:
                continue
            for k in range(4):
                w = float(W[v][k])
                j = int(J[v][k])
                n = jname[j]
                if w > 1e-6 and n.startswith("J_") and not n.startswith("J_Shoulder"):
                    acc[j] = acc.get(j, 0.0) + w
        tot = sum(acc.values())
        if tot <= 1e-9:
            return {}
        return {j: w / tot for j, w in acc.items()}

    pair_seams = []  # (a, b, sa, sb)
    seam_verts = {name: set() for name in data}
    for a, b in pairs:
        ra, rb = data[a]["role"], data[b]["role"]
        sa = seam_idx(a, b)
        sb = seam_idx(b, a)
        if len(sa) == 0 or len(sb) == 0:
            print(f"  {a} <> {b} ({ra}/{rb}): NO seam verts — skip")
            continue
        print(f"  {a} <> {b} ({ra}/{rb}): seam n={len(sa)}/{len(sb)}")
        pair_seams.append((a, b, sa, sb))
        seam_verts[a].update(int(v) for v in sa)
        seam_verts[b].update(int(v) for v in sb)

    # union-find over coincident seam verts (edges: bind dist < 5mm,
    # across the two sides of each repair pair)
    parent = {}
    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x
    def union(x, y):
        rx, ry = find(x), find(y)
        if rx != ry:
            parent[rx] = ry
    for nm, vs in seam_verts.items():
        for v in vs:
            parent[(nm, v)] = (nm, v)
    for a, b, sa, sb in pair_seams:
        dd, ii = nearest_idx(data[a]["pos"][sa], data[b]["pos"][sb])
        for i, v in enumerate(sa):
            if dd[i] < SEAM_BIND:
                union((a, int(v)), (b, int(sb[ii[i]])))
        dd, ii = nearest_idx(data[b]["pos"][sb], data[a]["pos"][sa])
        for j, v in enumerate(sb):
            if dd[j] < SEAM_BIND:
                union((b, int(v)), (a, int(sa[ii[j]])))
    groups = {}
    for node in parent:
        groups.setdefault(find(node), []).append(node)
    print(f"  unified groups: {len(groups)} "
          f"({sum(len(g) for g in groups.values())} seam verts)")
    # one target per group = mean J_-only weights of its members
    vert_target = {}
    n_noj = 0
    for root, members in groups.items():
        acc = {}
        for nm, v in members:
            for j, w in vert_jonly(nm, v).items():
                acc[j] = acc.get(j, 0.0) + w / len(members)
        tot = sum(acc.values())
        if tot <= 1e-9:
            n_noj += len(members)
            continue
        tgt = {j: w / tot for j, w in acc.items()}
        for nm, v in members:
            vert_target[(nm, v)] = tgt
    if n_noj:
        print(f"  {n_noj} seam verts have no J_ weights — left unrepaired")

    BAND = 0.06
    plan = {name: {} for name in data}
    for nm, vs in seam_verts.items():
        if not vs:
            continue
        sidx = np.array(sorted(vs), dtype=np.int64)
        # band verts blend toward their nearest seam vert's group
        # target; seam verts without a target keep their weights
        # (they still anchor the band distance so neighbors blend
        # toward the nearest TARGETED seam vert instead — handled by
        # restricting the target lookup to targeted verts below).
        tgt_idx = [i for i, v in enumerate(sidx)
                   if (nm, int(v)) in vert_target]
        if not tgt_idx:
            continue
        tpos = data[nm]["pos"][sidx[tgt_idx]]
        d_seam, n_seam = nearest_idx(data[nm]["pos"], tpos)
        inside = np.where(d_seam < BAND)[0]
        for v in inside:
            t = 0.5 * (1.0 + math.cos(math.pi * d_seam[v] / BAND))
            if t < 1e-3:
                continue
            sv = int(sidx[tgt_idx[n_seam[v]]])
            plan[nm].setdefault(int(v), []).append(
                (vert_target[(nm, sv)], float(t)))
        print(f"    {nm}: band {len(inside)} verts "
              f"({len(vs)} seam verts, {len(tgt_idx)} targeted)")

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
            # verts on a prim without JOINTS_1 hold only 4 influences
            # — cap the list there (revolt's hands crashed the writer
            # otherwise). Multi-prim: the cap is per-vert via vprim.
            pi = int(dd["vprim"][v])
            has_j1 = dd["prims"][pi]["has_j1"]
            max_items = 8 if has_j1 else 4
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
            pu8 = dd["prims"][pi]["u8_0"] or dd["prims"][pi]["u8_1"]
            if pu8:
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
                # write back as raw uint8 below via the u8 flag path;
                # keyed (prim, local vert) for multi-prim write-back.
                lv = v - dd["prims"][pi]["start"]
                dd.setdefault("u8_rows", {})[(pi, lv)] = q8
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
        # per-prim write-back: slice the merged arrays by prim offset.
        for pi, pr in enumerate(dd["prims"]):
            at = pr["attrs"]
            s0, s1 = pr["start"], pr["start"] + pr["count"]
            write_acc(d, off, js, at["JOINTS_0"], J0[s0:s1])
            if pr["u8_0"]:
                # raw uint8 bytes for repaired rows only; untouched
                # rows keep their original bytes.
                w0a = js["accessors"][at["WEIGHTS_0"]]
                bv = js["bufferViews"][w0a["bufferView"]]
                base = off + bv.get("byteOffset", 0) + w0a.get("byteOffset", 0)
                for (qpi, lv), q8 in dd.get("u8_rows", {}).items():
                    if qpi != pi:
                        continue
                    for k in range(4):
                        d[base + lv * 4 + k] = int(q8[k])
            else:
                write_acc(d, off, js, at["WEIGHTS_0"],
                          W0[s0:s1].astype(np.float32))
            if pr["has_j1"]:
                write_acc(d, off, js, at["JOINTS_1"], J1[s0:s1])
                if pr["u8_1"]:
                    w1a = js["accessors"][at["WEIGHTS_1"]]
                    bv = js["bufferViews"][w1a["bufferView"]]
                    base = off + bv.get("byteOffset", 0) + w1a.get("byteOffset", 0)
                    for (qpi, lv), q8 in dd.get("u8_rows", {}).items():
                        if qpi != pi:
                            continue
                        for k in range(4):
                            d[base + lv * 4 + k] = int(q8[k + 4])
                else:
                    write_acc(d, off, js, at["WEIGHTS_1"],
                              W1[s0:s1].astype(np.float32))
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
