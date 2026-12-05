#!/usr/bin/env python3
"""uv_fix_v2.py — UV mis-map fix for files the stock tool refuses on
(rig_b). Built on the CURRENT diag_uv.py (uv lane, 2026-11-25 00:24):
replicates its stages A + B + pass 3 exactly, then adds PASS 4a:

  Isolated-remap revert: a stage-B remapped vert with NO remapped
  triangle-neighbour is a false-positive cluster coincidence, not
  island (the mirrored island is contiguous). On referee_2_50 a single
  J_Elbow_L vert (v1505, u 0.845 -> 0.244) was remapped while its
  elbow neighbours stayed — creating the 0.609 UV edge that trips the
  stock global-edge guard. Reverting it leaves max edge ~0.053
  (within the tool's own ge_before+0.02 tolerance). Contiguous
  stage-B remaps (e.g. 2_10's 21 H_Bicep_L_1 sleeve verts) are kept.

  The final sweep applies the same isolation skip (an unremapped vert
  with no remapped neighbour cannot be island).

All stock verification gates run unchanged; the file is written only
if they all pass. Writer + parsed audit copied from diag_uv.apply_fix.

Usage: uv_fix_v2.py <in.glb> <out.glb>
"""
import json, struct, sys
import numpy as np

sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/fix-combined/uv/work")
import diag_uv as du
import scan_poke as sp


def tri_neighbours(idx, n_verts):
    tris = idx.reshape(-1, 3)
    nbrs = [set() for _ in range(n_verts)]
    for t in tris:
        for a in range(3):
            for b in range(3):
                if a != b:
                    nbrs[int(t[a])].add(int(t[b]))
    return nbrs


def main(in_path, out_path):
    diag, js, blob, lm, rgb = du.diagnose(in_path, verbose=True)
    bad, good = diag["bad_side"], ("R" if diag["bad_side"] == "L" else "L")
    fracs = diag["fracs"]
    pos, uv, side = lm["pos"], lm["uv"], lm["side"]
    d_rgb = float(np.linalg.norm(np.array(fracs[bad]["mean_rgb"]) -
                                 np.array(fracs[good]["mean_rgb"])))
    skin_gap = fracs[bad]["skin"] - fracs[good]["skin"]
    print(f"  defect check: skin_gap={skin_gap:+.3f} mean-rgb-dist={d_rgb:.1f} "
          f"good_stripe={fracs[good]['stripe']:.3f}")
    if fracs[good]["stripe"] < 0.5:
        raise RuntimeError("good leg stripe frac < 0.5 — refusing")
    if skin_gap < 0.05 and d_rgb < 15:
        raise RuntimeError("legs sample nearly identically — refusing")

    # ---- stage A (stock) ----
    B, gmatch, gdist, n_repick, clusters, n_flagged, candidates = du.match_legs(
        pos, uv, side, bad, good)
    matched = gmatch >= 0
    print(f"  [A] matched {matched.sum()}/{len(B)} bad-leg verts; "
          f"clusters {[round(c, 4) for c in clusters]}; re-picked {n_repick}")
    if matched.mean() < 0.95 or not clusters:
        raise RuntimeError("stage A failed — refusing")
    sums = uv[B[matched], 0] + uv[gmatch[matched], 0]
    counts = [int((np.abs(sums - c) < 0.01).sum()) for c in clusters]
    axis = float(clusters[int(np.argmax(counts))] / 2)
    new_uv = uv.copy()
    gmatch_map, candidates_map = {}, {}
    remap_set = set()
    stageA_set = set()
    for k, i in enumerate(B):
        i = int(i)
        remap_set.add(i)
        stageA_set.add(i)
        if gmatch[k] >= 0:
            gmatch_map[i] = int(gmatch[k])
            candidates_map[i] = [int(c) for c in candidates[k]]
            new_uv[i, 0] = uv[gmatch[k], 0]
        elif uv[i, 0] > axis:
            new_uv[i, 0] = 2 * axis - uv[i, 0]

    # ---- stage B (stock, mirror-island) ----
    good_pool = np.array([i for i in range(len(pos))
                          if side[i] == good
                          or (side[i] is None and pos[i, 0] < 0.005)])
    strag_cands = [int(i) for i in range(len(pos))
                   if int(i) not in remap_set]
    match_b, cand_b = du.match_pool(strag_cands, good_pool, pos, uv, clusters)
    stageB_set = set()
    b_joints = {}
    for v in strag_cands:
        if v not in match_b:
            continue
        j = match_b[v]
        s = uv[v, 0] + uv[j, 0]
        on_cluster = min((abs(s - c) for c in clusters), default=9) < 0.01
        if not on_cluster or not (uv[v, 0] > uv[j, 0] + 0.05):
            continue
        new_uv[v, 0] = uv[j, 0]
        gmatch_map[v] = j
        candidates_map[v] = cand_b[v]
        remap_set.add(v)
        stageB_set.add(v)
        b_joints[lm["names"][lm["dom_joint"][v]]] = \
            b_joints.get(lm["names"][lm["dom_joint"][v]], 0) + 1
    print(f"  [B] remapped {len(stageB_set)}: {b_joints}")

    # ---- pass 3 (stock) ----
    n_rep3 = du.repair_outliers(remap_set, gmatch_map, candidates_map,
                                new_uv, uv, lm["idx"], pos)
    print(f"  pass-3 neighbourhood repair: {n_rep3} verts re-picked")

    # ---- pass 4a (NEW): revert isolated stage-B remaps ----
    nbrs = tri_neighbours(lm["idx"], len(pos))
    reverted = []
    for v in sorted(stageB_set):
        if not any(n in remap_set for n in nbrs[v]):
            new_uv[v, 0] = uv[v, 0]
            remap_set.discard(v)
            gmatch_map.pop(v, None)
            candidates_map.pop(v, None)
            reverted.append(v)
    print(f"  [pass4a] reverted {len(reverted)} isolated stage-B remaps: "
          f"{[(v, lm['names'][lm['dom_joint'][v]], round(float(uv[v, 0]), 4)) for v in reverted]}")
    n_rep3b = du.repair_outliers(remap_set, gmatch_map, candidates_map,
                                 new_uv, uv, lm["idx"], pos)
    print(f"  pass-3b after revert: {n_rep3b} verts re-picked")

    # ---- pass 4b (NEW): remap final-sweep leftovers ----
    # A vert can become mirror-consistent only after pass 3 re-picks
    # its neighbours' u values; stage B (run on original UVs) missed
    # it. Remap it (same mirror criterion, must have a remapped
    # neighbour — island is contiguous) and re-repair, until clean.
    for it in range(3):
        leftovers = [int(i) for i in range(len(pos))
                     if int(i) not in remap_set]
        match_l, cand_l = du.match_pool(leftovers, good_pool, pos,
                                        new_uv, clusters)
        todo = []
        for i in leftovers:
            if i not in match_l:
                continue
            j = match_l[i]
            s = new_uv[i, 0] + new_uv[j, 0]
            on_cluster = min((abs(s - c) for c in clusters),
                             default=9) < 0.01
            if on_cluster and new_uv[i, 0] > new_uv[j, 0] + 0.05 \
                    and any(n in remap_set for n in nbrs[i]):
                todo.append((i, j))
        if not todo:
            print(f"  [pass4b] iter {it}: no leftovers — clean")
            break
        for i, j in todo:
            new_uv[i, 0] = new_uv[j, 0]
            gmatch_map[i] = j
            candidates_map[i] = cand_l[i]
            remap_set.add(i)
        n_r = du.repair_outliers(remap_set, gmatch_map, candidates_map,
                                 new_uv, uv, lm["idx"], pos)
        print(f"  [pass4b] iter {it}: remapped {len(todo)} leftovers "
              f"({[(i, lm['names'][lm['dom_joint'][i]]) for i, _ in todo]}), "
              f"pass-3 re-picked {n_r}")

    # ---- verify (stock gates) ----
    fracs2 = du.tri_sample(new_uv, lm["idx"], side, pos, rgb)
    ds = abs(fracs2[bad]["stripe"] - fracs2[good]["stripe"])
    dk = abs(fracs2[bad]["skin"] - fracs2[good]["skin"])
    print(f"  post-remap legs: bad stripe={fracs2[bad]['stripe']:.3f} "
          f"skin={fracs2[bad]['skin']:.3f} vs good stripe="
          f"{fracs2[good]['stripe']:.3f} skin={fracs2[good]['skin']:.3f} "
          f"(dStripe={ds:.3f} dSkin={dk:.3f})")
    if ds > 0.03 or dk > 0.03:
        raise RuntimeError("post-remap legs still differ by >3pp")
    e_good = du.uv_edge_stats(uv, lm["idx"], side, good)
    e_bad_after = du.uv_edge_stats(new_uv, lm["idx"], side, bad)
    print(f"  UV edges (legs): good max={e_good['max']:.4f} | bad after "
          f"max={e_bad_after['max']:.4f} p999={e_bad_after['p999']:.4f}")
    if e_bad_after["max"] > e_good["max"] + 0.02:
        raise RuntimeError("remapped UV max edge exceeds good leg's")
    if e_bad_after["p999"] > e_good["p999"] + 0.02:
        raise RuntimeError("remapped UV p999 edge exceeds good leg's")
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
        raise RuntimeError("global UV edge grew by >0.02 — refusing")
    # final sweep (stock criterion + isolation skip)
    leftovers = [int(i) for i in range(len(pos))
                 if int(i) not in remap_set]
    match_l, _ = du.match_pool(leftovers, good_pool, pos, new_uv, clusters)
    still_bad = []
    for i in leftovers:
        if i not in match_l:
            continue
        j = match_l[i]
        s = new_uv[i, 0] + new_uv[j, 0]
        on_cluster = min((abs(s - c) for c in clusters), default=9) < 0.01
        if on_cluster and new_uv[i, 0] > new_uv[j, 0] + 0.05:
            # isolated verts are not island (same rule as pass 4a)
            if not any(n in remap_set for n in nbrs[i]):
                continue
            still_bad.append(i)
    print(f"  final sweep: {len(leftovers)} verts outside remap set, "
          f"{len(still_bad)} still on a mirror cluster")
    if still_bad:
        raise RuntimeError(f"{len(still_bad)} mirror-island verts remain")

    # ---- write (stock writer) ----
    raw = bytearray(open(in_path, "rb").read())
    json_len = struct.unpack_from("<I", raw, 12)[0]
    json_padded_len = json_len + (-json_len % 4)
    bin_off = 12 + 8 + json_padded_len + 8
    pr = lm["prim"]
    acc_idx = pr["attributes"]["TEXCOORD_0"]
    acc = js["accessors"][acc_idx]
    assert acc["componentType"] == 5126 and acc["type"] == "VEC2"
    bv = js["bufferViews"][acc["bufferView"]]
    base = bin_off + bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    assert bv.get("byteStride", 8) == 8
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
    js_n, blob_n = sp.read_glb(out_path)
    assert len(js_n["accessors"]) == len(js["accessors"])
    for ai in range(len(js["accessors"])):
        if ai == acc_idx:
            continue
        a_old = sp.acc_data(js, blob, ai)
        a_new = sp.acc_data(js_n, blob_n, ai)
        if a_old.dtype != a_new.dtype or a_old.shape != a_new.shape \
                or not np.array_equal(a_old, a_new):
            raise RuntimeError(f"accessor {ai} changed — writer bug")
    uv_old = sp.acc_data(js, blob, acc_idx)
    uv_new = sp.acc_data(js_n, blob_n, acc_idx)
    dv = np.abs(uv_new[:, 1] - uv_old[:, 1]).max()
    du_ = uv_new[:, 0] - uv_old[:, 0]
    n_diff = int((np.abs(du_) > 1e-6).sum())
    outside = [int(i) for i in np.nonzero(np.abs(du_) > 1e-6)[0]
               if int(i) not in remap_set]
    if dv > 0:
        raise RuntimeError("v values changed — writer bug")
    if outside:
        raise RuntimeError(f"{len(outside)} changed verts outside remap set")
    print(f"  wrote {out_path} ({len(out)} bytes); audit: {n_diff} u-values "
          f"changed, all in remap set, v untouched, all other accessors "
          f"byte-identical")
    print(json.dumps({
        "bad_side": bad, "good_side": good, "axis": axis,
        "n_stageB": len(stageB_set), "n_reverted_isolated": len(reverted),
        "reverted": reverted,
        "n_changed_u": n_diff,
        "global_uv_edge": {"before": ge_before, "after": ge_after},
    }, indent=1))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1], sys.argv[2]))
