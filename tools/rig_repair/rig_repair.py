#!/usr/bin/env python3
"""rig_repair.py - reusable weight-paint repair / transfer for skinned GLBs.

usage:
  rig_repair.py detect  MODEL.glb [--json out.json]
  rig_repair.py transfer --target HQ.glb --source RIGGED.glb --out OUT.glb [--report r.json]
                         [--k 6] [--smooth 3] [--island-frac 0.002]

detect   : zero-weight verts, weight-sum error, >4 influences, NaN, open/boundary
           edges (holes), non-manifold edges, disconnected islands (on position-
           welded topology) and floating parts (small islands far from the body).
transfer : takes the geometry + textures of TARGET (e.g. the untouched HQ original)
           and the skeleton/IBMs of SOURCE (e.g. the canonical 58-joint mixamorig rig),
           both in the same bind space, then:
             1. re-transfers weights from SOURCE body surface (k-NN inverse-distance),
             2. welds: every vertex sharing a position gets identical weights
                (UV/normal seams can no longer tear open into holes),
             3. small/floating islands are bound rigidly to the body weights at
                their attach point (no floating chunks),
             4. Laplacian smooth on welded topology, normalize, limit to 4 influences.
           The original files are never modified; OUT must be a new path.
Requires numpy + scipy only.
"""
import sys, json, struct, argparse, os
import numpy as np
from scipy.spatial import cKDTree
from scipy.sparse import coo_matrix, csr_matrix, diags
from scipy.sparse.csgraph import connected_components

CT = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16, 5125: np.uint32, 5126: np.float32}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}

def load(p):
    b = open(p, "rb").read()
    L = struct.unpack("<I", b[12:16])[0]
    j = json.loads(b[20:20 + L])
    o = 20 + L; bl = struct.unpack("<I", b[o:o + 4])[0]
    return j, b[o + 8:o + 8 + bl]

def acc(j, bin_, i):
    a = j["accessors"][i]; bv = j["bufferViews"][a["bufferView"]]
    dt = np.dtype(CT[a["componentType"]]); n = NC[a["type"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    stride = bv.get("byteStride", 0) or dt.itemsize * n
    raw = np.frombuffer(bin_, np.uint8, count=stride * (a["count"] - 1) + dt.itemsize * n, offset=off)
    arr = np.lib.stride_tricks.as_strided(raw, (a["count"], dt.itemsize * n), (stride, 1)).copy().view(dt).reshape(a["count"], n)
    if a.get("normalized"):
        arr = arr.astype(np.float32) / np.iinfo(dt).max
    return arr

def prim0(j, bin_):
    pr = j["meshes"][0]["primitives"][0]; A = pr["attributes"]
    d = {k: acc(j, bin_, v) for k, v in A.items()}
    d["IDX"] = acc(j, bin_, pr["indices"]).reshape(-1, 3).astype(np.int64)
    return pr, d

def weld(P, tol=1e-6):
    q = np.round(P / tol).astype(np.int64)
    _, inv = np.unique(q, axis=0, return_inverse=True)
    return inv.ravel()

def topo(F, wid, nW):
    Fw = wid[F]
    e = np.concatenate([Fw[:, [0, 1]], Fw[:, [1, 2]], Fw[:, [2, 0]]])
    e = e[e[:, 0] != e[:, 1]]
    es = np.sort(e, 1)
    u, cnt = np.unique(es, axis=0, return_counts=True)
    A = coo_matrix((np.ones(len(u)), (u[:, 0], u[:, 1])), shape=(nW, nW)).tocsr(); A = A + A.T
    return u, cnt, A

def detect(path):
    j, b = load(path); pr, d = prim0(j, b)
    P, F = d["POSITION"], d["IDX"]
    W = d.get("WEIGHTS_0"); r = {"file": path, "verts": int(len(P)), "tris": int(len(F))}
    if W is not None:
        W = W.astype(np.float64); s = W.sum(1)
        r.update(zero_weight_verts=int((s < 1e-6).sum()), weight_sum_maxdev=float(np.abs(s - 1).max()),
                 nan=int(np.isnan(W).sum()))
    wid = weld(P); nW = wid.max() + 1
    u, cnt, A = topo(F, wid, nW)
    r["boundary_edges_holes"] = int((cnt == 1).sum()); r["nonmanifold_edges"] = int((cnt > 2).sum())
    nc, lab = connected_components(A, directed=False)
    sizes = np.bincount(lab); main = sizes.argmax()
    r["islands"] = int(nc); r["main_island_frac"] = float(sizes[main] / nW)
    Pw = np.zeros((nW, 3)); Pw[wid] = P
    H = P[:, 1].max() - P[:, 1].min()
    tree = cKDTree(Pw[lab == main]); small = np.where(sizes < 0.002 * nW)[0]
    fl = 0
    for c in small:
        dist, _ = tree.query(Pw[lab == c], k=1)
        if dist.min() > 0.01 * H: fl += 1
    r["small_islands"] = int(len(small)); r["floating_parts"] = int(fl)
    if W is not None:
        # seam tear: welded verts whose weights disagree (opens holes when posed)
        J = d["JOINTS_0"].astype(np.int64); nj = int(J.max()) + 1
        dense = np.zeros((len(P), nj), np.float32); np.add.at(dense, (np.arange(len(P))[:, None], J), W)
        m = np.zeros((nW, nj)); np.add.at(m, wid, dense); m /= np.bincount(wid, minlength=nW)[:, None]
        r["seam_tear_verts"] = int((np.abs(dense - m[wid]).sum(1) > 0.05).sum())
    return r

BAND = None
def limb_separate(js, bs, Pw, Dw, Adj=None):
    names = [js["nodes"][k]["name"].replace(":", "").replace("mixamorig", "") for k in js["skins"][0]["joints"]]
    ibm = acc(js, bs, js["skins"][0]["inverseBindMatrices"]).reshape(-1, 4, 4).transpose(0, 2, 1)
    bp = np.linalg.inv(ibm)[:, :3, 3]; ix = {n: i for i, n in enumerate(names)}
    segs = []
    for S in ("Left", "Right"):
        for a_, b_, arm in ((S+"Arm", S+"ForeArm", S), (S+"ForeArm", S+"Hand", S), (S+"Hand", S+"HandMiddle1", S),
                            (S+"Shoulder", S+"Arm", None), (S+"UpLeg", S+"Leg", None), (S+"Leg", S+"Foot", None), (S+"Foot", S+"ToeBase", None)):
            if a_ in ix and b_ in ix: segs.append((ix[a_], bp[ix[a_]], bp[ix[b_]], arm))
    for a_, b_ in (("Hips", "Spine"), ("Spine", "Spine1"), ("Spine1", "Spine2"), ("Spine2", "Neck"), ("Neck", "Head")):
        segs.append((ix[a_], bp[ix[a_]], bp[ix[b_]], None))
    D = np.full((len(Pw), len(segs)), np.inf)
    for k, (_, A, C, _) in enumerate(segs):
        ab = C - A; t = np.clip(((Pw - A) @ ab) / max(ab @ ab, 1e-12), 0, 1)
        D[:, k] = np.linalg.norm(Pw - (A + t[:, None] * ab), axis=1)
    best = D.argmin(1)
    armset = {S: [i for i, n in enumerate(names) if n.startswith((S+"Arm", S+"ForeArm", S+"Hand"))] for S in ("Left", "Right")}
    aw = {S: Dw[:, armset[S]].sum(1) for S in armset}; tot = aw["Left"] + aw["Right"]
    moved = 0; locked = np.zeros(len(Pw), bool)
    if Adj is not None:
        # topology pass: below the armpit, arms/hands are separate rings from the torso/legs (slice check).
        # Every component of the below-armpit subgraph that is not the body column is a limb part and is
        # bound to its nearest arm/finger segment, whatever the auto-skin said (fixes hands glued to hips).
        ylim = min(bp[ix["LeftArm"]][1], bp[ix["RightArm"]][1])
        while True:   # highest cut height where both arms separate from the body column
            ylim -= 0.02
            sub = np.where(Pw[:, 1] < ylim)[0]; As = Adj[sub][:, sub]
            ncs, ls = connected_components(As, directed=False); sz = np.bincount(ls)
            if (sz > 0.01 * len(sub)).sum() >= 3 or ylim < bp[ix["Hips"]][1]: break
        print("limb_separate: arm cut height", round(float(ylim), 3), file=sys.stderr)
        body = set(np.argsort(-sz)[:1])  # largest = legs+hips column
        armsegs = [(k, sg) for k, sg in enumerate(segs) if sg[3]]
        fing = [(ix[n], bp[ix[n]], bp[ix[n[:-1] + "3"]]) for n in names if n[:-1].endswith(("Index", "Middle", "Ring", "Pinky", "Thumb")) and n.endswith("1")]
        allseg = [(b_, a_, c_) for _, (b_, a_, c_, _) in armsegs] + fing
        for c in range(ncs):
            if c in body or sz[c] < 20: continue
            vv = sub[ls == c]; Q = Pw[vv]
            Dd = np.stack([np.linalg.norm(Q - (a_ + np.clip(((Q - a_) @ (c_ - a_)) / max((c_ - a_) @ (c_ - a_), 1e-12), 0, 1)[:, None] * (c_ - a_)), axis=1) for _, a_, c_ in allseg], 1)
            bi = np.array([b_ for b_, _, _ in allseg])[Dd.argmin(1)]
            armw = sum(Dw[vv][:, armset[S]].sum(1) for S in armset) if True else 0
            bad = armw < 0.95
            Dw[vv[bad]] = 0; Dw[vv[bad], bi[bad]] = 1; moved += bad.sum(); locked[vv] = True
        # fused band (armpit down to the cut height): inner upper arm glued to the lats. Torso half-width is
        # measured on the body column just below the cut; anything outside it in the band is arm.
        bodyv = sub[ls == next(iter(body))]; sl = bodyv[Pw[bodyv, 1] > ylim - 0.03]
        zt = np.abs(Pw[sl, 2] - Pw[sl, 2].mean()).max() if len(sl) else 0.15
        global BAND; BAND = (float(ylim), float(min(bp[ix["LeftArm"]][1], bp[ix["RightArm"]][1])), float(zt))
        band = np.where((Pw[:, 1] >= ylim) & (Pw[:, 1] < BAND[1]) & (np.abs(Pw[:, 2]) > zt))[0]
        for S, sg in (("Left", 1), ("Right", -1)):
            vv = band[np.sign(Pw[band, 2]) == np.sign(bp[ix[S + "Arm"]][2])]
            armw = Dw[vv][:, armset[S]].sum(1); bad = armw < 0.95
            Dw[vv[bad]] = 0; Dw[vv[bad], ix[S + "Arm"]] = 1; moved += bad.sum(); locked[vv] = True
        print("limb_separate: band", BAND, file=sys.stderr)
    for k, (bone, _, _, arm) in enumerate(segs):
        sel = best == k
        bad = sel & ~locked & ((aw[arm] < 0.5) if arm else (tot > 0.5))
        Dw[bad] = 0; Dw[bad, bone] = 1; moved += bad.sum()
    return Dw, moved

def cut_fused(js, bs, T, wid, Dw_w, keep_r=0.45):
    """Cut A-pose fusion between arms and torso: drop triangles that bridge an arm-labelled region and the
    body away from the real shoulder joint, then cap every new opening so no holes remain.
    Returns new (P, N, UV, F, Dvert) arrays."""
    names = [js["nodes"][k]["name"].replace(":", "").replace("mixamorig", "") for k in js["skins"][0]["joints"]]
    ibm = acc(js, bs, js["skins"][0]["inverseBindMatrices"]).reshape(-1, 4, 4).transpose(0, 2, 1)
    bp = np.linalg.inv(ibm)[:, :3, 3]; ix = {n: i for i, n in enumerate(names)}
    P, N, UV, F = T["POSITION"].astype(np.float64), T["NORMAL"].astype(np.float64), T["TEXCOORD_0"].astype(np.float64), T["IDX"]
    lab = np.zeros(len(Dw_w), np.int8)
    for code, S in ((1, "Left"), (2, "Right")):
        cols = [i for i, n in enumerate(names) if n.startswith((S+"Arm", S+"ForeArm", S+"Hand"))]
        lab[Dw_w[:, cols].sum(1) > 0.5] = code
    Lt = lab[wid[F]]; mixed = ~((Lt[:, 0] == Lt[:, 1]) & (Lt[:, 1] == Lt[:, 2]))
    C = P[F].mean(1); cut = mixed.copy()
    for code, S in ((1, "Left"), (2, "Right")):
        a0, a1 = bp[ix[S+"Arm"]], bp[ix[S+"ForeArm"]]; r = keep_r * np.linalg.norm(a1 - a0)
        side = mixed & (Lt == code).any(1)
        near = np.linalg.norm(C - a0, axis=1) < r
        if BAND is not None:  # only cut inside the fused armpit band
            near = ~((C[:, 1] >= BAND[0]) & (C[:, 1] < BAND[1] - 0.02))
        cut[side & near] = False
    Fk = F[~cut]
    # cap openings: boundary edges (welded) of the kept mesh that were interior before
    Fw = wid[Fk]; e = np.concatenate([Fk[:, [0, 1]], Fk[:, [1, 2]], Fk[:, [2, 0]]]); ew = wid[e]
    key = np.sort(ew, 1); u, inv, cnt = np.unique(key, axis=0, return_inverse=True, return_counts=True)
    bnd = e[cnt[inv.ravel()] == 1]
    Fall = wid[F]; ea = np.sort(np.concatenate([Fall[:, [0, 1]], Fall[:, [1, 2]], Fall[:, [2, 0]]]), 1)
    ua, ca = np.unique(ea, axis=0, return_counts=True); orig_b = set(map(tuple, ua[ca == 1]))
    bnd = np.array([b for b in bnd if tuple(sorted((wid[b[0]], wid[b[1]]))) not in orig_b])
    nxt = {}
    for a_, b_ in bnd: nxt[wid[a_]] = (wid[b_], a_, b_)
    rep = {}
    for a_, b_ in bnd: rep.setdefault(wid[a_], a_)
    P2, N2, UV2, D2 = [P], [N], [UV], []
    newF = []; nv = len(P); seen = set(); loops = 0
    Dvert = Dw_w[wid]
    extraD = []
    for start in list(nxt):
        if start in seen: continue
        loop = []; cur = start
        while cur in nxt and cur not in seen:
            seen.add(cur); w2, a_, b_ = nxt[cur]; loop.append((a_, b_)); cur = w2
        if len(loop) < 3 or cur != start: continue
        vs = np.array([a_ for a_, _ in loop]); c = P[vs].mean(0)
        P2.append(c[None]); nn = N[vs].mean(0); N2.append((nn / max(np.linalg.norm(nn), 1e-9))[None])
        UV2.append(UV[vs[np.argmin(np.linalg.norm(P[vs] - c, axis=1))]][None]); extraD.append(Dvert[vs].mean(0))
        for a_, b_ in loop: newF.append((b_, a_, nv))   # reversed winding closes the hole outward
        nv += 1; loops += 1
    Pn = np.concatenate(P2); Nn = np.concatenate(N2); UVn = np.concatenate(UV2)
    Dn = np.concatenate([Dvert, np.array(extraD).reshape(-1, Dvert.shape[1])])
    Fn = np.concatenate([Fk, np.array(newF, np.int64).reshape(-1, 3)])
    return Pn, Nn, UVn, Fn, Dn, dict(cut_tris=int(cut.sum()), caps=loops, cap_tris=len(newF))

def transfer(a):
    jt, bt = load(a.target); prt, T = prim0(jt, bt)
    js, bs = load(a.source); prs, S = prim0(js, bs)
    Pt, Ps = T["POSITION"].astype(np.float64), S["POSITION"].astype(np.float64)
    nj = len(js["skins"][0]["joints"])
    Js, Ws = S["JOINTS_0"].astype(np.int64), S["WEIGHTS_0"].astype(np.float64)
    Ds = np.zeros((len(Ps), nj)); np.add.at(Ds, (np.arange(len(Ps))[:, None], Js), Ws)
    Ds /= np.maximum(Ds.sum(1, keepdims=True), 1e-9)
    H = Pt[:, 1].max() - Pt[:, 1].min()
    wid = weld(Pt); nW = wid.max() + 1
    Pw = np.zeros((nW, 3)); Pw[wid] = Pt
    # 1. transfer on welded verts
    dist, ix = cKDTree(Ps).query(Pw, k=a.k)
    w = 1.0 / np.maximum(dist, 1e-5) ** 2; w /= w.sum(1, keepdims=True)
    Ds32 = Ds.astype(np.float32); Dw = np.zeros((nW, nj), np.float32)
    for c0 in range(0, nW, 100000):   # chunked: keeps peak memory < 1 GB on 1M+ vert meshes
        Dw[c0:c0+100000] = np.einsum("nk,nkj->nj", w[c0:c0+100000].astype(np.float32), Ds32[ix[c0:c0+100000]])
    # 3. islands
    u, cnt, A = topo(T["IDX"], wid, nW)
    nc, lab = connected_components(A, directed=False); sizes = np.bincount(lab); main = sizes.argmax()
    mi = np.where(lab == main)[0]; tree = cKDTree(Pw[mi]); fixed_isl = 0
    for c in np.where(sizes < a.island_frac * nW)[0]:
        vv = np.where(lab == c)[0]; dd, nn = tree.query(Pw[vv], k=1)
        anchor = mi[nn[dd.argmin()]]
        Dw[vv] = Dw[anchor]; fixed_isl += 1
    # 3b. limb separation (A-pose auto-skin fix): nearest bind-pose bone segment decides arm vs body
    if a.limb_separate:
        Dw, moved = limb_separate(js, bs, Pw, Dw, A); limb_moved = int(moved)
    else: limb_moved = 0
    # 4. smooth (welded topology = seam-safe), keep rigid islands rigid
    deg = np.asarray(A.sum(1)).ravel(); Lr = diags(1 / np.maximum(deg, 1)) @ A
    for _ in range(a.smooth):
        Dw = 0.5 * Dw + 0.5 * (Lr @ Dw)
    cutinfo = None
    if a.cut_fused:
        Pn, Nn, UVn, Fn, Dv, cutinfo = cut_fused(js, bs, T, wid, Dw)
        T = dict(T); T["POSITION"], T["NORMAL"], T["TEXCOORD_0"], T["IDX"] = Pn.astype(np.float32), Nn.astype(np.float32), UVn.astype(np.float32), Fn
    else:
        Dv = Dw[wid]
    # limit 4 + normalize
    top = np.argsort(-Dv, 1)[:, :4]; tw = np.take_along_axis(Dv, top, 1)
    tw[tw < 1e-3] = 0; tw /= np.maximum(tw.sum(1, keepdims=True), 1e-9)
    J4 = top.astype(np.uint8 if nj < 256 else np.uint16); W4 = tw.astype(np.float32)
    # build output = source JSON (skeleton, skin, IBMs) + target geometry/material/textures
    out = json.loads(json.dumps(js)); blob = bytearray(); out["bufferViews"] = []; out["accessors"] = []
    def addbv(data, target=None):
        while len(blob) % 4: blob.append(0)
        bv = {"buffer": 0, "byteOffset": len(blob), "byteLength": len(data)}
        if target: bv["target"] = target
        blob.extend(data); out["bufferViews"].append(bv); return len(out["bufferViews"]) - 1
    def addacc(arr, ct, typ, target=None, mm=False):
        arr = np.ascontiguousarray(arr)
        a_ = {"bufferView": addbv(arr.tobytes(), target), "componentType": ct, "count": int(arr.shape[0]), "type": typ}
        if mm: a_["min"] = arr.min(0).tolist(); a_["max"] = arr.max(0).tolist()
        out["accessors"].append(a_); return len(out["accessors"]) - 1
    # keep source non-mesh accessors (skin IBMs, animations) by copying
    def copyacc(i):
        a_ = dict(js["accessors"][i]); bv = js["bufferViews"][a_["bufferView"]]
        data = bs[bv.get("byteOffset", 0):bv.get("byteOffset", 0) + bv["byteLength"]]
        a_["bufferView"] = addbv(data); out["accessors"].append(a_); return len(out["accessors"]) - 1
    for sk in out["skins"]:
        sk["inverseBindMatrices"] = copyacc(sk["inverseBindMatrices"])
    for an in out.get("animations", []):
        for sm in an["samplers"]:
            sm["input"] = copyacc(sm["input"]); sm["output"] = copyacc(sm["output"])
    attrs = {"POSITION": addacc(T["POSITION"].astype(np.float32), 5126, "VEC3", 34962, True),
             "NORMAL": addacc(T["NORMAL"].astype(np.float32), 5126, "VEC3", 34962),
             "TEXCOORD_0": addacc(T["TEXCOORD_0"].astype(np.float32), 5126, "VEC2", 34962),
             "JOINTS_0": addacc(J4, 5121 if J4.dtype == np.uint8 else 5123, "VEC4", 34962),
             "WEIGHTS_0": addacc(W4, 5126, "VEC4", 34962)}
    idx = addacc(T["IDX"].astype(np.uint32).ravel()[:, None], 5125, "SCALAR", 34963)
    out["meshes"] = [{"name": "STICKUP_HQ", "primitives": [{"attributes": attrs, "indices": idx, "material": 0, "mode": 4}]}]
    out["materials"] = jt["materials"]; out["samplers"] = jt.get("samplers", []); out["textures"] = jt["textures"]
    out["images"] = []
    for im in jt["images"]:
        bv = jt["bufferViews"][im["bufferView"]]
        out["images"].append({"mimeType": im["mimeType"], "bufferView": addbv(bt[bv.get("byteOffset", 0):bv.get("byteOffset", 0) + bv["byteLength"]])})
    for k in ("extensionsUsed", "extensionsRequired"):
        out.pop(k, None)
    out["asset"] = {"version": "2.0", "generator": "TRIPPEDD tools/rig_repair transfer v1"}
    while len(blob) % 4: blob.append(0)
    out["buffers"] = [{"byteLength": len(blob)}]
    jb = json.dumps(out, separators=(",", ":")).encode(); jb += b" " * (-len(jb) % 4)
    assert not os.path.exists(a.out) or a.force, "refusing to overwrite " + a.out
    with open(a.out, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, 28 + len(jb) + len(blob)))
        f.write(struct.pack("<II", len(jb), 0x4E4F534A)); f.write(jb)
        f.write(struct.pack("<II", len(blob), 0x004E4942)); f.write(blob)
    rep = {"target": a.target, "source": a.source, "out": a.out, "joints": nj, "islands": int(nc),
           "islands_bound_rigid": fixed_isl, "limb_separate_moved": limb_moved, "cut_fused": cutinfo, "before_target": detect(a.target), "before_source": detect(a.source), "after": detect(a.out)}
    if a.report: json.dump(rep, open(a.report, "w"), indent=1)
    print(json.dumps(rep, indent=1))

if __name__ == "__main__":
    ap = argparse.ArgumentParser(); sp = ap.add_subparsers(dest="cmd")
    d = sp.add_parser("detect"); d.add_argument("model"); d.add_argument("--json")
    t = sp.add_parser("transfer")
    for k in ("target", "source", "out"): t.add_argument("--" + k, required=True)
    t.add_argument("--report"); t.add_argument("--k", type=int, default=6); t.add_argument("--smooth", type=int, default=3)
    t.add_argument("--island-frac", type=float, default=0.002); t.add_argument("--force", action="store_true"); t.add_argument("--limb-separate", action="store_true"); t.add_argument("--cut-fused", action="store_true")
    a = ap.parse_args()
    if a.cmd == "detect":
        r = detect(a.model); print(json.dumps(r, indent=1))
        if a.json: json.dump(r, open(a.json, "w"), indent=1)
    else:
        transfer(a)
