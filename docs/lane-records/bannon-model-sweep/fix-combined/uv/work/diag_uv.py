#!/usr/bin/env python3
"""diag_uv.py — diagnose + fix the one-sided UV mis-map on referee bases.

Mechanism (S2, proven on referee_f_10): the outfit is painted on M_Body;
one leg's UVs are mirrored about u~=0.6565 but the body texture is NOT
symmetric — stripes live at low u, skin-tone at high u. One leg samples
stripes, the other samples skin (solid brown / pale+brown-patch).

Per-vertex correspondence analysis (referee_f_10, this lane) refined the
fix beyond S2's single-axis formula:
  - thigh+shin: clean mirror, uL+uR = 1.31312 (axis 0.65656, std 0.0003)
  - foot-top: mirror about a DIFFERENT axis (uL+uR ~= 1.433)
  - toe: no clean single-axis mirror
  - ~11 seam verts are IDENTITY pairs (uL == uR already — mirroring them
    would PUSH them into the skin region)
So a single global u' = 1.313 - u is WRONG for foot/toe/seam verts.

FIX (this lane): per-vertex UV copy from the anatomically corresponding
good-leg vertex — u'_bad = u_good(matched). By construction the bad leg
then samples EXACTLY what the good leg samples, whatever the island
layout. Correspondence = mirrored-position nearest neighbour with a
v-band constraint (resolves foot top-vs-sole ambiguity). Unmatched verts
(a few centre-seam duplicates at x=0): mirror fallback u' = 2*axis - u
ONLY if u > axis (already-good-side verts stay untouched). v is NEVER
changed (the defect is purely in u; |vL-vR| median is 0.00004).

Verification (all must pass or the file is NOT written):
  - bad side confirmed: bad leg's island sits at higher u AND its
    sampled skin fraction exceeds the good leg's (or mean sampled colour
    differs materially for light textures)
  - post-remap area-weighted sampling: bad leg stripe/skin fractions
    match the good leg's within 3pp
  - UV-span check: no remapped triangle's UV edge exceeds the good
    leg's max UV edge by >0.05 (catches bad matches / smearing)
  - parsed-level audit of the written GLB: every accessor except
    M_Body TEXCOORD_0 is byte-identical; only selected leg-vertex u
    values differ; v values identical everywhere.

Writer: patches TEXCOORD_0 float32 u-values in place in the BIN chunk
and updates that accessor's min/max in the JSON chunk (same-length
space padding when possible so no offsets move).

Usage:
  diag_uv.py diagnose <glb>
  diag_uv.py fix <in.glb> <out.glb>
"""
import hashlib
import io
import json
import struct
import sys

import numpy as np
from PIL import Image
from scipy.spatial import cKDTree

sys.path.insert(0, "/home/hatch/workspace/bannon-crush-pokethrough-program/scans")
import scan_poke as sp

LEG_JOINT_SUBS = ("J_Knee_", "J_Foot_", "J_Toe_", "H_Foot_", "H_Toe_",
                  "H_Knee_", "H_Hip_", "H_Kn_")

# Stage-B straggler sweep: the mirrored island extends past the
# joint-classified legs (J_Hips hip/pelvis, bicep-top, elbow-out helper,
# leg volume helpers) — but ONLY within this joint family. The forearm
# island (J_Elbow_L, J_Wrist_L, J_Hand_L, ...) is v-shifted, NOT
# u-mirrored: on referee_f_90 a J_Elbow_L vert's mirror-sum landed on
# the toe cluster by coincidence (1.0887 vs 1.0812) and remapping it
# tore a 0.609 UV edge. Restrict stage B + the final sweep to the
# leg/hip/upper-arm family; anything else on a cluster is reported as
# a warning, never remapped.
STAGEB_JOINT_SUBS = LEG_JOINT_SUBS + ("J_Hips", "H_Bicep_", "H_Ebw_Out",
                                      "H_Leg_")


def _in_stageb_family(joint_name):
    return any(s in joint_name for s in STAGEB_JOINT_SUBS)


def body_mesh(js):
    for m in js["meshes"]:
        if m["name"] == "M_Body":
            return m
    raise RuntimeError("no M_Body mesh")


def extract_body_texture(js, blob):
    m = body_mesh(js)
    mat = js["materials"][m["primitives"][0]["material"]]
    tex_idx = mat["pbrMetallicRoughness"]["baseColorTexture"]["index"]
    img_idx = js["textures"][tex_idx]["source"]
    img = js["images"][img_idx]
    bv = js["bufferViews"][img["bufferView"]]
    raw = blob[bv.get("byteOffset", 0): bv.get("byteOffset", 0) + bv["byteLength"]]
    return (Image.open(io.BytesIO(raw)).convert("RGB"),
            hashlib.sha1(raw).hexdigest(), img_idx)


def classify_texels(rgb):
    r = rgb[:, :, 0].astype(np.int16)
    g = rgb[:, :, 1].astype(np.int16)
    b = rgb[:, :, 2].astype(np.int16)
    stripe = ((r < 70) & (g < 70) & (b < 70)) | ((r > 200) & (g > 200) & (b > 200))
    skin = (r > g + 12) & (g >= b) & (r >= 60) & (r <= 235) & (g >= 30)
    return stripe, skin


def leg_masks(js, blob):
    m = body_mesh(js)
    pr = m["primitives"][0]
    pos = sp.acc_data(js, blob, pr["attributes"]["POSITION"]).astype(np.float64)
    uv = sp.acc_data(js, blob, pr["attributes"]["TEXCOORD_0"]).astype(np.float64)
    idx = sp.acc_data(js, blob, pr["indices"]).astype(np.int64)
    joints = sp.acc_data(js, blob, pr["attributes"]["JOINTS_0"])
    weights = sp.acc_data(js, blob, pr["attributes"]["WEIGHTS_0"]).astype(np.float64)
    if "JOINTS_1" in pr["attributes"]:
        j1 = sp.acc_data(js, blob, pr["attributes"]["JOINTS_1"])
        w1 = sp.acc_data(js, blob, pr["attributes"]["WEIGHTS_1"]).astype(np.float64)
        joints = np.concatenate([joints, j1], axis=1)
        weights = np.concatenate([weights, w1], axis=1)
    dom = joints[np.arange(len(pos)), weights.argmax(axis=1)]
    skin = js["skins"][0]
    names = [js["nodes"][j].get("name", "") for j in skin["joints"]]
    side = np.array([None] * len(pos), dtype=object)
    for i, j in enumerate(dom):
        nm = names[j]
        if any(s in nm for s in LEG_JOINT_SUBS):
            if nm.endswith("_L") or "_L_" in nm or nm.endswith("_L_stub"):
                side[i] = "L"
            elif nm.endswith("_R") or "_R_" in nm or nm.endswith("_R_stub"):
                side[i] = "R"
    return {"pos": pos, "uv": uv, "idx": idx, "side": side, "names": names,
            "dom_joint": dom, "prim": pr}


def tri_sample(uv, idx, side, pos, rgb):
    """Area-weighted per-leg texture sampling at triangle centroids.
    Returns {side: {stripe, skin, other, mean_rgb, n_tris, area}}."""
    stripe, skin = classify_texels(rgb)
    h, w = stripe.shape
    tris = idx.reshape(-1, 3)
    tside = []
    for t in tris:
        s = [side[v] for v in t]
        s = [x for x in s if x is not None]
        tside.append(s[0] if s and len(set(s)) == 1 else None)
    tside = np.array(tside, dtype=object)
    cuv = uv[tris].mean(axis=1)
    a, b, c = pos[tris[:, 0]], pos[tris[:, 1]], pos[tris[:, 2]]
    area = 0.5 * np.linalg.norm(np.cross(b - a, c - a), axis=1)
    px = np.clip((cuv[:, 0] * w).astype(int), 0, w - 1)
    py = np.clip((cuv[:, 1] * h).astype(int), 0, h - 1)  # glTF v=0 is TOP
    is_stripe = stripe[py, px]
    is_skin = skin[py, px]
    samp_rgb = rgb[py, px].astype(np.float64)
    out = {}
    for sd in ("L", "R"):
        m = tside == sd
        tot = area[m].sum()
        out[sd] = {
            "stripe": float(area[m & is_stripe].sum() / tot) if tot else 0.0,
            "skin": float(area[m & is_skin].sum() / tot) if tot else 0.0,
            "other": float(area[m & ~is_stripe & ~is_skin].sum() / tot) if tot else 0.0,
            "mean_rgb": (area[m, None] * samp_rgb[m]).sum(axis=0).tolist() if tot else [0, 0, 0],
            "n_tris": int(m.sum()),
            "area": float(tot),
        }
        if tot:
            out[sd]["mean_rgb"] = [v / tot for v in out[sd]["mean_rgb"]]
    return out


def uv_edge_stats(uv, idx, side, sd):
    """Max/percentile UV edge lengths for one leg's triangles."""
    tris = idx.reshape(-1, 3)
    keep = np.array([all(side[v] == sd for v in t) for t in tris])
    t = tris[keep]
    e = np.concatenate([
        np.linalg.norm(uv[t[:, 0]] - uv[t[:, 1]], axis=1),
        np.linalg.norm(uv[t[:, 1]] - uv[t[:, 2]], axis=1),
        np.linalg.norm(uv[t[:, 2]] - uv[t[:, 0]], axis=1)])
    return {"max": float(e.max()), "p999": float(np.percentile(e, 99.9)),
            "p99": float(np.percentile(e, 99.0)), "n": int(len(e))}


def _discover_clusters(sums, min_members=10):
    """Cluster mirror-sums (u_bad + u_good) from matched pairs.
    Returns sorted cluster centres (median of each >=min_members group
    within a 0.01 window)."""
    if len(sums) == 0:
        return []
    order = np.argsort(sums)
    ss = np.asarray(sums)[order]
    clusters = []
    start = 0
    for i in range(1, len(ss) + 1):
        if i == len(ss) or ss[i] - ss[start] > 0.01:
            if i - start >= min_members:
                clusters.append(float(np.median(ss[start:i])))
            start = i
    return clusters


def _pick_cluster_consistent(cands, u_bad, uv, clusters):
    """Nearest-first candidate whose (u_bad + u_cand) is within 0.01 of
    a mirror cluster. cands are (distance, good_idx) sorted by
    distance. Returns the good idx or None."""
    for _, j in cands:
        s = u_bad + uv[j, 0]
        if min((abs(s - c) for c in clusters), default=9) < 0.01:
            return j
    return None


def match_legs(pos, uv, side, bad, good):
    """Two-pass bad->good matching (see module docstring for the
    duplicate problem). Distance threshold 10mm: the hip-top
    triangulation is asymmetric (true counterparts 5-8mm away in
    mirrored position), while the v-band + cluster-consistency +
    nearest-first ordering keep wrong matches out. Cluster discovery
    iterates once: spurious clusters (formed by wrong pass-1 matches,
    e.g. sums 1.1407/1.4856) fall below the membership threshold after
    pass 2 and drop out of the second pass.

    Returns (bad_idx, good_idx_or_-1, dist, n_repick, clusters,
    n_flagged, candidates).
    """
    B = np.nonzero(side == bad)[0]
    G = np.nonzero(side == good)[0]
    tree = cKDTree(pos[G] * np.array([-1, 1, 1]))
    d, nn = tree.query(pos[B], k=12)
    # candidate lists: (dist, good_idx) passing v + distance, nearest first
    candidates = []
    for k in range(len(B)):
        cands = []
        for cand in range(12):
            j = G[nn[k, cand]]
            if abs(uv[B[k], 1] - uv[j, 1]) < 0.05 and d[k, cand] < 0.010:
                cands.append((float(d[k, cand]), int(j)))
        candidates.append(cands)
    # pass 1: nearest candidate
    gmatch = np.array([c[0][1] if c else -1 for c in candidates])
    gdist = np.array([c[0][0] if c else np.inf for c in candidates])
    n_repick_total = 0
    clusters = []
    for _ in range(2):
        matched = gmatch >= 0
        sums = uv[B[matched], 0] + uv[gmatch[matched], 0]
        clusters = _discover_clusters(sums)
        if not clusters:
            break
        n_repick = 0
        for k in range(len(B)):
            if gmatch[k] < 0 or not candidates[k]:
                continue
            best = _pick_cluster_consistent(candidates[k], uv[B[k], 0],
                                            uv, clusters)
            if best is not None and best != gmatch[k]:
                gmatch[k] = best
                n_repick += 1
        n_repick_total += n_repick
        if n_repick == 0:
            break
    matched = gmatch >= 0
    n_flagged = 0
    for k in range(len(B)):
        if gmatch[k] < 0:
            continue
        s = uv[B[k], 0] + uv[gmatch[k], 0]
        if min((abs(s - c) for c in clusters), default=9) >= 0.01:
            n_flagged += 1
    cand_idx = [[j for _, j in c] for c in candidates]
    return B, gmatch, gdist, n_repick_total, clusters, n_flagged, cand_idx


def repair_outliers(remap_set, gmatch_map, candidates_map, new_uv, uv,
                    idx, pos):
    """Pass 3: neighbourhood-consistency repair.

    A correct remap is CONTINUOUS: every triangle's verts are UV-close
    (pre-remap max UV edge is ~0.027 — triangles never span a UV seam,
    duplicates handle that). A remapped vert whose u' sits >0.05 from
    the median u' of its triangle neighbours (also remapped, or
    unremapped neighbours at their original u) is a wrong-duplicate
    match: re-pick the position+v candidate closest to the neighbours'
    median. Iterates (neighbours' medians improve as outliers are
    fixed). Returns the number of verts re-picked.

    remap_set: set of vert indices remapped so far. gmatch_map /
    candidates_map: dicts vert -> matched good vert / candidate list
    (only for copy-remapped verts; fallback verts have no candidates).
    """
    tris = idx.reshape(-1, 3)
    nbrs = {int(v): set() for v in remap_set}
    for t in tris:
        for a in range(3):
            for b in range(3):
                if a != b and t[a] in nbrs:
                    nbrs[int(t[a])].add(int(t[b]))
    n_fix = 0
    for _ in range(5):
        changed = 0
        for v in remap_set:
            if v not in gmatch_map or len(candidates_map.get(v, [])) < 2:
                continue
            ns = [n for n in nbrs[int(v)]]
            if not ns:
                continue
            med = float(np.median([new_uv[n, 0] for n in ns]))
            if abs(new_uv[v, 0] - med) <= 0.05:
                continue
            best, best_err = None, None
            for j in candidates_map[v]:
                err = abs(uv[j, 0] - med)
                if best_err is None or err < best_err:
                    best, best_err = j, err
            if best is not None and best != gmatch_map[v] and best_err <= 0.05:
                gmatch_map[v] = best
                new_uv[v, 0] = uv[best, 0]
                changed += 1
        n_fix += changed
        if changed == 0:
            break
    return n_fix


def sample_skin_mask(uv, rgb):
    """Per-vertex booleans: does this vertex's UV sample skin / stripe?"""
    stripe, skin = classify_texels(rgb)
    h, w = stripe.shape
    px = np.clip((uv[:, 0] * w).astype(int), 0, w - 1)
    py = np.clip((uv[:, 1] * h).astype(int), 0, h - 1)
    return skin[py, px], stripe[py, px]


def match_pool(query_idx, pool_idx, pos, uv, clusters):
    """Match query verts to pool verts by mirrored position + v-band
    (10mm, k=12), nearest-first among cluster-consistent candidates.
    Returns (match dict vert->pool vert, candidates dict vert->[pool
    verts]). Verts with no cluster-consistent candidate keep their
    nearest match (the caller decides by the mirror-sum criterion)."""
    if not len(query_idx) or not len(pool_idx):
        return {}, {}
    tree = cKDTree(pos[pool_idx] * np.array([-1, 1, 1]))
    d, nn = tree.query(pos[query_idx], k=12)
    if d.ndim == 1:
        d, nn = d[:, None], nn[:, None]
    match, candidates = {}, {}
    for k, v in enumerate(query_idx):
        cands = []
        for cand in range(d.shape[1]):
            j = pool_idx[nn[k, cand]]
            if abs(uv[v, 1] - uv[j, 1]) < 0.05 and d[k, cand] < 0.010:
                cands.append((float(d[k, cand]), int(j)))
        candidates[v] = [j for _, j in cands]
        if not cands:
            continue
        best = _pick_cluster_consistent(cands, uv[v, 0], uv, clusters)
        match[v] = best if best is not None else cands[0][1]
    return match, candidates


def diagnose(glb_path, verbose=True):
    js, blob = sp.read_glb(glb_path)
    tex, tex_sha, img_idx = extract_body_texture(js, blob)
    rgb = np.asarray(tex)
    lm = leg_masks(js, blob)
    pos, uv, side = lm["pos"], lm["uv"], lm["side"]
    fracs = tri_sample(uv, lm["idx"], side, pos, rgb)
    stats = {}
    for sd in ("L", "R"):
        m = side == sd
        u, v = uv[m, 0], uv[m, 1]
        stats[sd] = {
            "n_verts": int(m.sum()),
            "u_min": float(u.min()), "u_max": float(u.max()),
            "u_mean": float(u.mean()), "u_median": float(np.median(u)),
            "v_min": float(v.min()), "v_max": float(v.max()),
            "y_min": float(pos[m, 1].min()), "y_max": float(pos[m, 1].max()),
            "x_mean": float(pos[m, 0].mean()),
        }
    # bad side: higher-u island (mirrored copy sits right of the good
    # island) — cross-checked against sampled skin fraction below.
    bad = "L" if stats["L"]["u_mean"] > stats["R"]["u_mean"] else "R"
    good = "R" if bad == "L" else "L"
    diag = {
        "tex_size": [int(rgb.shape[1]), int(rgb.shape[0])],
        "tex_sha1": tex_sha, "tex_image_idx": img_idx,
        "fracs": fracs, "leg_stats": stats, "bad_side": bad,
    }
    if verbose:
        print(f"texture {rgb.shape[1]}x{rgb.shape[0]} sha1={tex_sha[:12]}")
        for sd in ("L", "R"):
            s, f = stats[sd], fracs[sd]
            print(f"  leg {sd}: n={s['n_verts']} u=[{s['u_min']:.4f},{s['u_max']:.4f}] "
                  f"mean={s['u_mean']:.4f} y=[{s['y_min']:.3f},{s['y_max']:.3f}] "
                  f"x_mean={s['x_mean']:+.3f}")
            print(f"         sample: stripe={f['stripe']:.3f} skin={f['skin']:.3f} "
                  f"other={f['other']:.3f} mean_rgb={[round(c) for c in f['mean_rgb']]}")
        print(f"  BAD leg (higher-u island): {bad}")
    return diag, js, blob, lm, rgb


def apply_fix(in_path, out_path):
    diag, js, blob, lm, rgb = diagnose(in_path, verbose=True)
    bad, good = diag["bad_side"], ("R" if diag["bad_side"] == "L" else "L")
    fracs = diag["fracs"]
    pos, uv, side = lm["pos"], lm["uv"], lm["side"]
    # --- confirm the defect on the bad side ---
    d_rgb = float(np.linalg.norm(np.array(fracs[bad]["mean_rgb"]) -
                                 np.array(fracs[good]["mean_rgb"])))
    skin_gap = fracs[bad]["skin"] - fracs[good]["skin"]
    print(f"  defect check: skin_gap={skin_gap:+.3f} mean-rgb-dist={d_rgb:.1f} "
          f"good_stripe={fracs[good]['stripe']:.3f}")
    if fracs[good]["stripe"] < 0.5:
        raise RuntimeError(f"good leg {good} stripe frac only "
                           f"{fracs[good]['stripe']:.3f} — no striped "
                           f"reference; refusing to guess")
    if skin_gap < 0.05 and d_rgb < 15:
        raise RuntimeError("legs sample nearly identically — defect NOT "
                           "confirmed; refusing to guess")
    # ============ STAGE A: joint-classified leg verts ============
    B, gmatch, gdist, n_repick, clusters, n_flagged, candidates = match_legs(
        pos, uv, side, bad, good)
    matched = gmatch >= 0
    print(f"  [A] matched {matched.sum()}/{len(B)} bad-leg verts "
          f"(median dist {np.median(gdist[matched])*1000:.3f}mm, "
          f"max {gdist[matched].max()*1000:.3f}mm)")
    print(f"  [A] mirror-sum clusters: {[round(c, 4) for c in clusters]}; "
          f"pass-2 re-picked {n_repick}, {n_flagged} without a "
          f"cluster-consistent candidate")
    if matched.mean() < 0.95:
        raise RuntimeError(f"only {matched.mean():.1%} of bad-leg verts "
                           f"matched — refusing to guess")
    if not clusters:
        raise RuntimeError("no mirror-sum cluster found — island layout "
                           "not understood; refusing to guess")
    sums = uv[B[matched], 0] + uv[gmatch[matched], 0]
    counts = [int((np.abs(sums - c) < 0.01).sum()) for c in clusters]
    axis = float(clusters[int(np.argmax(counts))] / 2)
    n_mirror = max(counts)
    print(f"  [A] fallback mirror axis={axis:.5f} ({n_mirror}/{matched.sum()} "
          f"pairs on the dominant cluster)")
    new_uv = uv.copy()
    gmatch_map, candidates_map = {}, {}
    remap_set = set()
    n_copy = n_fallback = n_noop = 0
    for k, i in enumerate(B):
        i = int(i)
        remap_set.add(i)
        if gmatch[k] >= 0:
            gmatch_map[i] = int(gmatch[k])
            candidates_map[i] = [int(c) for c in candidates[k]]
            new_u = uv[gmatch[k], 0]
            if abs(new_u - uv[i, 0]) < 1e-6:
                n_noop += 1
            else:
                n_copy += 1
            new_uv[i, 0] = new_u
        else:
            if uv[i, 0] > axis:
                new_uv[i, 0] = 2 * axis - uv[i, 0]
                n_fallback += 1
            else:
                n_noop += 1
    print(f"  [A] remap: {n_copy} copied from good leg, {n_fallback} mirror "
          f"fallback, {n_noop} unchanged (already correct)")
    # ============ STAGE B: straggler sweep ============
    # The mirrored island extends past the joint-leg set (J_Hips hip /
    # pelvis verts up to y~1.15, waistband boundary verts, bicep-top).
    # Criterion (NOT skin-sampling — at some v the mirrored zone is
    # striped, so skin-sampling misses boundary verts whose triangles
    # then tear): a vert is in the mirrored island iff its matched
    # good-side counterpart satisfies (u + u_good) on a mirror cluster
    # AND u > u_good + 0.05 (it is the high-u mirrored copy, not a
    # shared-UV vert). The v-constrained matching protects the
    # v-shifted forearm/hand islands (they cannot match, so they are
    # never touched — the arm question stays out of scope).
    good_pool = np.array([i for i in range(len(pos))
                          if side[i] == good
                          or (side[i] is None and pos[i, 0] < 0.005)])
    strag_cands = [int(i) for i in range(len(pos))
                   if int(i) not in remap_set]
    match_b, cand_b = match_pool(strag_cands, good_pool, pos, uv, clusters)
    n_b_copy = n_b_nomatch = n_b_offcluster = n_b_skip = 0
    b_joints = {}
    b_y = []
    for v in strag_cands:
        if v not in match_b:
            n_b_nomatch += 1
            continue
        j = match_b[v]
        s = uv[v, 0] + uv[j, 0]
        on_cluster = min((abs(s - c) for c in clusters), default=9) < 0.01
        if not on_cluster or not (uv[v, 0] > uv[j, 0] + 0.05):
            n_b_offcluster += 1
            continue
        # joint-family guard: only the leg/hip/upper-arm island is
        # u-mirrored; a forearm/hand vert on a cluster by coincidence
        # (referee_f_90 J_Elbow_L) must NOT be remapped.
        if not _in_stageb_family(lm["names"][lm["dom_joint"][v]]):
            n_b_skip += 1
            continue
        new_uv[v, 0] = uv[j, 0]
        gmatch_map[v] = j
        candidates_map[v] = cand_b[v]
        remap_set.add(v)
        n_b_copy += 1
        b_joints[lm["names"][lm["dom_joint"][v]]] = \
            b_joints.get(lm["names"][lm["dom_joint"][v]], 0) + 1
        b_y.append(float(pos[v, 1]))
    print(f"  [B] straggler sweep: {len(strag_cands)} verts outside stage A "
          f"-> {n_b_copy} remapped (mirror-island), {n_b_offcluster} not "
          f"mirrored, {n_b_nomatch} unmatched, {n_b_skip} skipped "
          f"(outside joint family)")
    if n_b_copy:
        print(f"      remapped joints: {b_joints}, "
              f"y range [{min(b_y):.3f},{max(b_y):.3f}]")
    # ============ PASS 3: neighbourhood-consistency repair ============
    n_rep3 = repair_outliers(remap_set, gmatch_map, candidates_map, new_uv,
                             uv, lm["idx"], pos)
    print(f"  pass-3 neighbourhood repair: {n_rep3} verts re-picked")
    # ============ VERIFY ============
    fracs2 = tri_sample(new_uv, lm["idx"], side, pos, rgb)
    ds = abs(fracs2[bad]["stripe"] - fracs2[good]["stripe"])
    dk = abs(fracs2[bad]["skin"] - fracs2[good]["skin"])
    print(f"  post-remap legs: bad stripe={fracs2[bad]['stripe']:.3f} "
          f"skin={fracs2[bad]['skin']:.3f} vs good stripe="
          f"{fracs2[good]['stripe']:.3f} skin={fracs2[good]['skin']:.3f} "
          f"(dStripe={ds:.3f} dSkin={dk:.3f})")
    if ds > 0.03 or dk > 0.03:
        raise RuntimeError("post-remap legs still differ by >3pp — "
                           "remap wrong; refusing to write")
    e_good = uv_edge_stats(uv, lm["idx"], side, good)
    e_bad_after = uv_edge_stats(new_uv, lm["idx"], side, bad)
    e_bad_before = uv_edge_stats(uv, lm["idx"], side, bad)
    print(f"  UV edges (legs): good max={e_good['max']:.4f} p999={e_good['p999']:.4f} | "
          f"bad before max={e_bad_before['max']:.4f} | bad after max="
          f"{e_bad_after['max']:.4f} p999={e_bad_after['p999']:.4f}")
    if e_bad_after["max"] > e_good["max"] + 0.02:
        raise RuntimeError("remapped UV max edge exceeds good leg's max "
                           "by >0.02 — bad match smearing; refusing to write")
    if e_bad_after["p999"] > e_good["p999"] + 0.02:
        raise RuntimeError("remapped UV p999 edge exceeds good leg's "
                           "p999 by >0.02 — systematic bad matches; "
                           "refusing to write")
    # global UV-edge check: no triangle anywhere may gain a long UV edge
    tris = lm["idx"].reshape(-1, 3)
    def max_edge(u):
        e = np.concatenate([
            np.linalg.norm(u[tris[:, 0]] - u[tris[:, 1]], axis=1),
            np.linalg.norm(u[tris[:, 1]] - u[tris[:, 2]], axis=1),
            np.linalg.norm(u[tris[:, 2]] - u[tris[:, 0]], axis=1)])
        return float(e.max())
    ge_before, ge_after = max_edge(uv), max_edge(new_uv)
    print(f"  global max UV edge: before {ge_before:.4f} after {ge_after:.4f}")
    if ge_after > ge_before + 0.02:
        raise RuntimeError("global UV edge grew by >0.02 — smearing "
                           "somewhere; refusing to write")
    # final sweep check: no remaining mirror-island vert outside the
    # remap set (same criterion as stage B, evaluated on new UVs)
    leftovers = [int(i) for i in range(len(pos))
                 if int(i) not in remap_set]
    match_l, _ = match_pool(leftovers, good_pool, pos, new_uv, clusters)
    still_bad = []
    still_bad_excluded = {}
    for i in leftovers:
        if i not in match_l:
            continue
        j = match_l[i]
        s = new_uv[i, 0] + new_uv[j, 0]
        on_cluster = min((abs(s - c) for c in clusters), default=9) < 0.01
        if on_cluster and new_uv[i, 0] > new_uv[j, 0] + 0.05:
            if _in_stageb_family(lm["names"][lm["dom_joint"][i]]):
                still_bad.append(i)
            else:
                # on a cluster by coincidence (e.g. forearm island) —
                # warn, never remap; the eye-check is the backstop.
                jn = lm["names"][lm["dom_joint"][i]]
                still_bad_excluded[jn] = still_bad_excluded.get(jn, 0) + 1
    print(f"  final sweep: {len(leftovers)} verts outside remap set, "
          f"{len(still_bad)} still on a mirror cluster"
          + (f", {sum(still_bad_excluded.values())} on-cluster but "
             f"outside joint family {still_bad_excluded}" if
             still_bad_excluded else ""))
    if still_bad:
        raise RuntimeError(f"{len(still_bad)} mirror-island verts remain "
                           f"unfixed (e.g. {still_bad[:5]}) — refusing "
                           f"to write")
    # --- write: patch u-values in place + update accessor min/max ---
    raw = bytearray(open(in_path, "rb").read())
    json_len = struct.unpack_from("<I", raw, 12)[0]
    json_padded_len = json_len + (-json_len % 4)
    bin_off = 12 + 8 + json_padded_len + 8
    pr = lm["prim"]
    acc_idx = pr["attributes"]["TEXCOORD_0"]
    acc = js["accessors"][acc_idx]
    assert acc["componentType"] == 5126 and acc["type"] == "VEC2", \
        f"unexpected UV accessor: {acc}"
    bv = js["bufferViews"][acc["bufferView"]]
    base = bin_off + bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    assert bv.get("byteStride", 8) == 8, "unexpected UV byteStride"
    changed_idx = np.nonzero(np.abs(new_uv[:, 0] - uv[:, 0]) > 1e-6)[0]
    for i in changed_idx:
        struct.pack_into("<f", raw, base + int(i) * 8, float(new_uv[i, 0]))
    js2 = json.loads(raw[20:20 + json_len].decode("utf-8"))
    acc2 = js2["accessors"][acc_idx]
    acc2["min"] = [float(new_uv[:, 0].min()), float(new_uv[:, 1].min())]
    acc2["max"] = [float(new_uv[:, 0].max()), float(new_uv[:, 1].max())]
    new_json = json.dumps(js2, separators=(",", ":")).encode("utf-8")
    if len(new_json) <= json_padded_len:
        new_json_padded = new_json + b" " * (json_padded_len - len(new_json))
        out = bytearray(raw)
        out[20:20 + json_padded_len] = new_json_padded
    else:
        pad = (-len(new_json)) % 4
        new_json_padded = new_json + b" " * pad
        out = bytearray()
        out += raw[:12]
        out += struct.pack("<I", len(new_json_padded)) + b"JSON" + new_json_padded
        out += struct.pack("<I", len(raw) - bin_off) + b"BIN\x00"
        out += raw[bin_off:]
        struct.pack_into("<I", out, 8, len(out))
    open(out_path, "wb").write(bytes(out))
    # --- parsed-level audit: only M_Body TEXCOORD_0 u-values differ ---
    js_n, blob_n = sp.read_glb(out_path)
    assert len(js_n["accessors"]) == len(js["accessors"])
    for ai in range(len(js["accessors"])):
        if ai == acc_idx:
            continue
        a_old = sp.acc_data(js, blob, ai)
        a_new = sp.acc_data(js_n, blob_n, ai)
        if a_old.dtype != a_new.dtype or a_old.shape != a_new.shape \
                or not np.array_equal(a_old, a_new):
            raise RuntimeError(f"accessor {ai} changed — writer bug; "
                               f"refusing to ship")
    uv_old = sp.acc_data(js, blob, acc_idx)
    uv_new = sp.acc_data(js_n, blob_n, acc_idx)
    dv = np.abs(uv_new[:, 1] - uv_old[:, 1]).max()
    du = uv_new[:, 0] - uv_old[:, 0]
    n_diff = int((np.abs(du) > 1e-6).sum())
    outside = [int(i) for i in np.nonzero(np.abs(du) > 1e-6)[0]
               if int(i) not in remap_set]
    if dv > 0:
        raise RuntimeError(f"v values changed (max {dv}) — writer bug")
    if outside:
        raise RuntimeError(f"{len(outside)} changed verts outside the "
                           f"remap set — writer bug")
    print(f"  wrote {out_path} ({len(out)} bytes, was {len(raw)}); audit: "
          f"{n_diff} u-values changed, all in remap set, v untouched, "
          f"all other accessors byte-identical")
    return {
        "bad_side": bad, "good_side": good, "axis_fallback": axis,
        "mirror_sum_clusters": clusters,
        "n_mirror_pairs": n_mirror, "n_matched": int(matched.sum()),
        "n_repicked_pass2": n_repick, "n_repaired_pass3": n_rep3,
        "n_unclustered": n_flagged,
        "n_bad_verts": int(len(B)), "n_copied": n_copy,
        "n_fallback": n_fallback, "n_noop": n_noop,
        "n_stageB_remapped": n_b_copy, "stageB_joints": b_joints,
        "stageB_y_range": [min(b_y), max(b_y)] if b_y else None,
        "n_stageB_skipped_family": n_b_skip,
        "final_sweep_excluded": still_bad_excluded,
        "n_changed_u": n_diff,
        "tex_sha1": diag["tex_sha1"], "tex_size": diag["tex_size"],
        "fracs_before": fracs, "fracs_after": fracs2,
        "uv_edges": {"good": e_good, "bad_before": e_bad_before,
                     "bad_after": e_bad_after},
        "global_uv_edge": {"before": ge_before, "after": ge_after},
        "leg_stats": diag["leg_stats"],
    }


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "diagnose":
        diagnose(sys.argv[2])
    elif cmd == "fix":
        rec = apply_fix(sys.argv[2], sys.argv[3])
        print(json.dumps({k: v for k, v in rec.items()
                          if k not in ("leg_stats", "fracs_before",
                                       "fracs_after")},
                         indent=1, default=str))
    else:
        print("usage: diag_uv.py diagnose <glb> | fix <in.glb> <out.glb>")
        sys.exit(2)
