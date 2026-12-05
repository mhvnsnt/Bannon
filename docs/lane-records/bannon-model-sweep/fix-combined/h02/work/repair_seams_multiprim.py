#!/usr/bin/env python3
"""repair_seams_multiprim.py — repair_seams_general.py (v4 + v5A) for
multi-primitive meshes (wk files).

WHY: wk meshes (mesh_NN) carry 1-4 primitives each, and the prims span
DIFFERENT body regions (nishimura_wk1 mesh_11: prim0 = 7-vert neck
patch, prim1 = hand at x 0.72-0.94, prim2 = left thigh). The general
tool reads primitives[0] only, so it found NO seam verts for the thigh
pairs (the seam lives in prim2) and skipped the repair (0 verts) —
and its whole-mesh role detection called the thigh mesh "head".

CHANGES vs the general tool (mechanism identical: identical weights on
both sides of the seam + wide cosine falloff band; v3/v5B never used):
  1. All prims of each needed mesh are loaded and merged for seam
     detection; the plan is computed per prim and written back per prim.
  2. Mesh roles are computed from the SEAM VERTS of each pair (positions
     + dominant bones at the junction), not from the whole merged mesh
     — a multi-region mesh has no single role.
  3. Pair list: same sources as the general tool (ranked_seam.json
     qualifies + --extra + near-miss auto-include from results_all.jsonl).
  4. Unified target per connected component of fallback pairs: pairs
     sharing a mesh can share SEAM VERTS; per-pair targets make the
     shared verts fly ~100mm (nishimura_wk1). One junction = one target.
  5. Protected verts: verts that are seam verts of ANY pair in the file
     keep their weights unless they are seam verts of THIS pair — a 6cm
     band otherwise swallows the next pair's seam and opens it.
  6. GARMENT GUARD: pairs whose seam verts sit on loose garments / hair
     (shirt_body, nekutai, hukua, kami, ...) are SKIPPED — weight repair
     warps them (nakanishi shirts ballooned in the after renders).
     Tight body-following materials (leg/asi/pants/pantu/boots) repair
     normally. Garment verts are also excluded from bands.

Usage:
  repair_seams_multiprim.py <glb> <shipped-path> [--dry-run] [--extra P ...]
"""
import json, math, os, struct, sys
import numpy as np

RANKED = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/ranked_seam.json")
RAW_RESULTS = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/work/results_all.jsonl")
SEAM_BIND = 0.005
# GARMENT GUARD (h02, 2026-11-24): loose garments + hair must NOT be
# weight-repaired — reweighting a shirt to leg/chest-mixed targets
# warps it (nakanishi_wk1 + wk2_alt: shirts ballooned/twisted in the
# after renders). Tight body-following materials (leg/asi/hiza/karada/
# body/arm/ude/pants/pantu/boots/kutu/face mats) are allowed: they
# follow the underlying body part. A pair is skipped when either side's
# seam verts sit on a blocklisted-material prim; blocklisted verts are
# also excluded from bands.
GARMENT_MATS = {"shirt_body", "shirt_arm", "si_tsyatu", "si_tsyatusode",
                "nekutai", "hukua", "hukub", "rogo", "rogob",
                "kami", "kamia", "kamib", "botan"}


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
    """head / torso / arm / hand / leg / foot / other — same rules as the
    general tool, but called on the SEAM VERTS of one pair here."""
    if name == "M_Head":
        return "head"
    if name == "M_Body":
        return "torso"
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
    for ep in extra_pairs:
        pr = tuple(s.strip() for s in ep.split(" <> "))
        if len(pr) == 2 and pr not in pairs and (pr[1], pr[0]) not in pairs:
            print(f"  extra pair included: {ep}")
            pairs.append(pr)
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
    meshes = {}
    for m in js["meshes"]:
        meshes.setdefault(m["name"], m)
    mats = [m.get("name", "?") for m in js.get("materials", [])]

    need = set()
    for a, b in pairs:
        need.add(a)
        need.add(b)
    # per-mesh: list of prim dicts + merged arrays + prim offsets
    data = {}
    for name in sorted(need):
        m = meshes[name]
        prims = []
        for pi, pr in enumerate(m["primitives"]):
            at = pr["attributes"]
            if "JOINTS_0" not in at:
                continue
            pos = acc_data(d, off, js, at["POSITION"]).astype(np.float64)
            J0 = acc_data(d, off, js, at["JOINTS_0"])
            w0a = js["accessors"][at["WEIGHTS_0"]]
            W0 = acc_data(d, off, js, at["WEIGHTS_0"]).astype(np.float64)
            u8_0 = bool(w0a.get("normalized")) and w0a["componentType"] == 5121
            if u8_0:
                W0 = W0 / 255.0
            J1 = W1 = None
            u8_1 = False
            if "JOINTS_1" in at:
                J1 = acc_data(d, off, js, at["JOINTS_1"])
                w1a = js["accessors"][at["WEIGHTS_1"]]
                W1 = acc_data(d, off, js, at["WEIGHTS_1"]).astype(np.float64)
                u8_1 = (bool(w1a.get("normalized"))
                        and w1a["componentType"] == 5121)
                if u8_1:
                    W1 = W1 / 255.0
            prims.append({"pi": pi, "pos": pos, "J0": J0, "W0": W0,
                          "J1": J1, "W1": W1, "attrs": at,
                          "u8_0": u8_0, "u8_1": u8_1,
                          "mat": (mats[pr["material"]]
                                  if "material" in pr else "?")})
        offs = []
        o = 0
        for pr in prims:
            offs.append(o)
            o += len(pr["pos"])
        pos_m = (np.vstack([pr["pos"] for pr in prims])
                 if prims else np.zeros((0, 3)))
        J0_m = (np.vstack([pr["J0"] for pr in prims])
                if prims else np.zeros((0, 4), dtype=np.int32))
        W0_m = (np.vstack([pr["W0"] for pr in prims])
                if prims else np.zeros((0, 4)))
        has_j1 = any(pr["J1"] is not None for pr in prims)
        if has_j1:
            J1_m = np.vstack([
                pr["J1"] if pr["J1"] is not None
                else np.zeros((len(pr["pos"]), 4), dtype=np.int32)
                for pr in prims])
            W1_m = np.vstack([
                pr["W1"] if pr["W1"] is not None
                else np.zeros((len(pr["pos"]), 4))
                for pr in prims])
        else:
            J1_m = W1_m = None
        data[name] = {"prims": prims, "offs": offs, "pos": pos_m,
                      "J0": J0_m, "W0": W0_m, "J1": J1_m, "W1": W1_m}
        print(f"  {name}: {len(prims)} prims, {len(pos_m)} verts total")

    def seam_idx(src, dst):
        dd = nearest_dists(data[src]["pos"], data[dst]["pos"])
        return np.where(dd < SEAM_BIND)[0]

    def prim_of(name, v):
        # merged vert index -> prim dict holding it
        dd = data[name]
        pi = 0
        for k, o in enumerate(dd["offs"]):
            if v >= o:
                pi = k
            else:
                break
        return dd["prims"][pi]

    def seam_mats(name, idx):
        return {prim_of(name, int(v))["mat"] for v in idx}

    def j_only_mean(name, idx):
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

    # ---- protected verts: verts that are seam verts of ANY pair in
    # the file (within SEAM_BIND of any other mesh), not just the pairs
    # being repaired. wk meshes are small fragments with many adjacent
    # seams; a 6cm band around one pair's seam swallows the NEXT pair's
    # seam verts and pulls them half-way to this pair's target, opening
    # that pair (tanaka_wk2: the ripple spread ring by ring, 2 -> 3 ->
    # 4 newly-open pairs across 3 attempts). Protected verts keep their
    # original weights unless they are seam verts of THIS pair.
    protected = {}
    names = list(data.keys())
    for nm in names:
        prot = np.zeros(len(data[nm]["pos"]), dtype=bool)
        for other in names:
            if other == nm:
                continue
            dd = nearest_dists(data[nm]["pos"], data[other]["pos"])
            prot |= dd < SEAM_BIND
        protected[nm] = prot
        print(f"  {nm}: {int(prot.sum())}/{len(prot)} protected seam verts")

    # plan: (mesh, prim_idx) -> {vert: [(tgt, t), ...]}
    plan = {}
    # ---- pass 1: per-pair seam verts, roles, target class ----
    pair_info = []
    for a, b in pairs:
        sa = seam_idx(a, b)
        sb = seam_idx(b, a)
        if len(sa) == 0 or len(sb) == 0:
            print(f"  {a} <> {b}: NO seam verts — skip")
            continue
        # GARMENT GUARD: skip pairs whose seam verts sit on loose
        # garments / hair (weight repair warps them — nakanishi shirts).
        gm = (seam_mats(a, sa) | seam_mats(b, sb)) & GARMENT_MATS
        if gm:
            print(f"  {a} <> {b}: GARMENT ({sorted(gm)}) — skip, "
                  f"not repairable by weight repair")
            continue
        # roles from the SEAM VERTS (multi-region meshes have no
        # single whole-mesh role)
        ra = mesh_role(a, data[a]["pos"][sa], data[a]["J0"][sa],
                       data[a]["W0"][sa], jname)
        rb = mesh_role(b, data[b]["pos"][sb], data[b]["J0"][sb],
                       data[b]["W0"][sb], jname)
        key = tuple(sorted((ra, rb)))
        pair_info.append({"a": a, "b": b, "sa": sa, "sb": sb,
                          "ra": ra, "rb": rb, "key": key})
    # ---- pass 2: unified target per connected component of FALLBACK
    # pairs. Pairs sharing a mesh can share SEAM VERTS (nishimura_wk1:
    # 1 vert belongs to both the mesh_11<>mesh_22 and mesh_11<>mesh_13
    # seams); with per-pair targets the last-processed pair wins the
    # tie and the vert flies ~100mm under pose, which alone lifts the
    # pair mean over threshold (5.97mm from 2 flyaway verts). One
    # junction = one target: pool all seam verts of the component.
    # Special-target pairs (neck/chest/wrist) keep their proven targets.
    parent = {}

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    def union(x, y):
        parent[find(x)] = find(y)

    fb_idx = [i for i, pi in enumerate(pair_info)
              if pi["key"] not in (("arm", "head"), ("head", "torso"),
                                   ("arm", "torso"), ("arm", "hand"))]
    for i in fb_idx:
        parent[i] = i
    mesh_to_pairs = {}
    for i in fb_idx:
        for m in (pair_info[i]["a"], pair_info[i]["b"]):
            mesh_to_pairs.setdefault(m, []).append(i)
    for m, lst in mesh_to_pairs.items():
        for j in lst[1:]:
            union(lst[0], j)
    comp_target = {}
    comps = {}
    for i in fb_idx:
        comps.setdefault(find(i), []).append(i)
    for root, members in comps.items():
        pooled = {}
        n_tot = 0
        for i in members:
            pi = pair_info[i]
            for nm, idx in ((pi["a"], pi["sa"]), (pi["b"], pi["sb"])):
                dd = data[nm]
                for J, W in ((dd["J0"], dd["W0"]), (dd["J1"], dd["W1"])):
                    if J is None:
                        continue
                    for v in idx:
                        for k in range(4):
                            w = float(W[v][k])
                            j = int(J[v][k])
                            if w > 1e-6 and jname[j].startswith("J_"):
                                pooled[j] = pooled.get(j, 0.0) + w
                n_tot += len(idx)
        tot = sum(pooled.values())
        if tot <= 1e-9:
            print(f"  component {members}: no J_ weights — skip")
            for i in members:
                pair_info[i]["skip"] = "no J_ weights"
            continue
        tgt = {j: w / tot for j, w in pooled.items()}
        for i in members:
            comp_target[i] = tgt
        print(f"  fallback component {[pair_info[i]['a'] + '<>' + pair_info[i]['b'] for i in members]}: "
              f"unified target {{{', '.join(jname[j] + ': %.2f' % w for j, w in sorted(tgt.items(), key=lambda kv: -kv[1])[:4])}}}")
    # ---- pass 3: plan ----
    for ii, pi in enumerate(pair_info):
        if pi.get("skip"):
            continue
        a, b, sa, sb = pi["a"], pi["b"], pi["sa"], pi["sb"]
        ra, rb, key = pi["ra"], pi["rb"], pi["key"]
        if key == ("arm", "head") or key == ("head", "torso"):
            tgt = {jidx["J_Neck"]: 0.5, jidx["J_Chest"]: 0.5}
            band = 0.06
            why = "neck 50/50 (v4/v5A)"
        elif key == ("arm", "torso"):
            tgt = {jidx["J_Chest"]: 1.0}
            band = 0.08
            why = "chest 100% (v4)"
        elif key == ("arm", "hand"):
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
                hand = a if ra == "hand" else b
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
            # fallback: unified component target (see pass 2) — one
            # junction, one target, so shared seam verts can't split.
            tgt = comp_target.get(ii)
            if tgt is None:
                print(f"  {a} <> {b} ({ra}/{rb}): no component target "
                      f"— skip")
                continue
            band = 0.06
            why = "unified J_-only fallback"
        print(f"  {a} <> {b} ({ra}/{rb}): {why} band={band*100:.0f}cm "
              f"seam n={len(sa)}/{len(sb)}")
        for src, sidx in ((a, sa), (b, sb)):
            dd = data[src]
            d_seam = nearest_dists(dd["pos"], dd["pos"][sidx])
            inside = np.where(d_seam < band)[0]
            # protect other pairs' seam verts (tanaka ripple fix):
            # keep this pair's own seam verts + unprotected band verts.
            # Also exclude loose-garment verts from bands entirely.
            own = set(int(v) for v in sidx)
            prot = protected[src]
            inside = np.array([v for v in inside
                               if (int(v) in own or not prot[int(v)])
                               and prim_of(src, int(v))["mat"]
                               not in GARMENT_MATS])
            n_prim = {}
            for v in inside:
                t = 0.5 * (1.0 + math.cos(math.pi * d_seam[v] / band))
                if t < 1e-3:
                    continue
                # which prim holds merged vert v?
                pi = 0
                for k, o in enumerate(dd["offs"]):
                    if v >= o:
                        pi = k
                    else:
                        break
                lv = int(v - dd["offs"][pi])
                plan.setdefault((src, pi), {}).setdefault(lv, []).append(
                    (tgt, float(t)))
                n_prim[pi] = n_prim.get(pi, 0) + 1
            print(f"    {src}: band {len(inside)} verts {n_prim}")

    if dry_run:
        print("dry run — no write")
        return sum(len(v) for v in plan.values())

    total = 0
    for (name, pi), verts in plan.items():
        if not verts:
            continue
        dd = data[name]["prims"][pi]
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
            for tgt, t in sorted(blends, key=lambda bt: bt[1]):
                nxt = {j: w * (1 - t) for j, w in cur.items()}
                for j, w in tgt.items():
                    nxt[j] = nxt.get(j, 0.0) + w * t
                cur = nxt
            cur = {j: w for j, w in cur.items() if w > 1e-4}
            max_items = 8 if J1 is not None else 4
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
                w8 = [w for _, w in items] + [0.0] * (8 - len(items))
                q8 = quantize_u8(w8)
                for k, (j, w) in enumerate(items):
                    if k < 4:
                        J0[v][k] = j
                        W0[v][k] = q8[k] / 255.0
                    else:
                        J1[v][k - 4] = j
                        W1[v][k - 4] = q8[k] / 255.0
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
        print(f"  {name} prim{pi}: repaired {len(verts)} verts")
        at = dd["attrs"]
        write_acc(d, off, js, at["JOINTS_0"], J0)
        if dd["u8_0"]:
            w0a = js["accessors"][at["WEIGHTS_0"]]
            bv = js["bufferViews"][w0a["bufferView"]]
            base = off + bv.get("byteOffset", 0) + w0a.get("byteOffset", 0)
            for v, q8 in dd.get("u8_rows", {}).items():
                for k in range(4):
                    d[base + v * 4 + k] = int(q8[k])
        else:
            write_acc(d, off, js, at["WEIGHTS_0"], W0.astype(np.float32))
        if J1 is not None:
            write_acc(d, off, js, at["JOINTS_1"], J1)
            if dd["u8_1"]:
                w1a = js["accessors"][at["WEIGHTS_1"]]
                bv = js["bufferViews"][w1a["bufferView"]]
                base = off + bv.get("byteOffset", 0) + w1a.get("byteOffset", 0)
                for v, q8 in dd.get("u8_rows", {}).items():
                    for k in range(4):
                        d[base + v * 4 + k] = int(q8[k + 4])
            else:
                write_acc(d, off, js, at["WEIGHTS_1"], W1.astype(np.float32))
    open(path, "wb").write(bytes(d))
    print(f"{path}: seam repair multiprim: {total} verts")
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
