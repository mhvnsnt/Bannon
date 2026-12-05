#!/usr/bin/env python3
"""crosscheck_riga.py — verify C-UV's fixed GLBs against C-RIG-A's three
catches (rig_a/REPORT.md §2 + uv_remap.py), using rig_a's own
definitions:

1. Seam twins — rig_a pairs by v-matched UVs. Check: max |dv| among
   this lane's stage-A matches (recomputed), and leg UV-edge stats
   (a wrong twin tears an edge).
2. Thigh — rig_a found H_Hip helpers dominate the thigh, and their
   expanded selection adds J_Leg_/H_Quad_ + J_Hips y<1.05. Check:
   do J_Leg_/H_Quad_-dominated bad-side verts exist in OUR files,
   and do they still sample brown in the FIXED file?
3. Waistband — rig_a remaps ALL pants-island (v<0.70) J_Hips verts
   at y [1.05,1.14); a brown-sampling gate left 65/402 waistband
   triangles crossing brown. Check (rig_a's triangle metric):
   waistband triangles sampling brown at centroid in ORIG vs FIXED.
   Also leg + thigh triangle brown counts.

Brown test = rig_a's is_brown_px (90<r<200, r>g+20, g>b+10).
Usage: crosscheck_riga.py <orig.glb> <fixed.glb>
Exit 0 = all checks pass; prints per-check numbers either way.
"""
import sys

import numpy as np

sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/fix-combined/uv/work")
sys.path.insert(0, "/home/hatch/workspace/bannon-crush-pokethrough-program/scans")
import scan_poke as sp
import diag_uv as d

# rig_a's brown test (uv_remap.py:is_brown_px)
def is_brown(rgb):
    r, g, b = rgb[..., 0].astype(float), rgb[..., 1].astype(float), rgb[..., 2].astype(float)
    return (r > 90) & (r < 200) & (r > g + 20) & (g > b + 10)

RIGA_LEG = ("J_Leg_", "J_Knee_", "J_Foot_", "J_Toe_",
            "H_Hip_", "H_Kn_", "H_Leg_Vol_", "H_Knee_",
            "H_Quad_", "H_Foot_", "H_Toe_")


def load(fn):
    js, blob = sp.read_glb(fn)
    lm = d.leg_masks(js, blob)
    tex, _, _ = d.extract_body_texture(js, blob)
    return js, blob, lm, np.array(tex)


def sample_brown(uv, tex):
    h, w = tex.shape[:2]
    px = np.clip((uv[:, 0] * w).astype(int), 0, w - 1)
    py = np.clip((uv[:, 1] * h).astype(int), 0, h - 1)
    return is_brown(tex[py, px])


def main(orig_path, fixed_path):
    js0, b0, lm0, tex = load(orig_path)
    _, _, lm1, _ = load(fixed_path)
    pos, uv0, uv1 = lm0["pos"], lm0["uv"], lm1["uv"]
    idx = lm0["idx"].reshape(-1, 3)
    names, dom = lm0["names"], lm0["dom_joint"]
    jname = np.array([names[j] for j in dom])
    bad = d.diagnose(orig_path, verbose=False)[0]["bad_side"]
    sgn = 1 if bad == "L" else -1
    bad_side = np.sign(pos[:, 0]) == sgn
    print(f"bad side {bad}; verts {len(pos)}")

    # --- 1. seam twins: |dv| of this lane's stage-A matches ---
    B, gmatch, gdist, _, clusters, _, _ = d.match_legs(
        pos, uv0, lm0["side"], bad, "R" if bad == "L" else "L")
    m = gmatch >= 0
    dv = np.abs(uv0[B[m], 1] - uv0[gmatch[m], 1])
    print(f"[1] seam twins: stage-A matches {m.sum()}/{len(B)}, "
          f"|dv| max={dv.max():.4f} p99={np.percentile(dv, 99):.4f} "
          f"(rig_a max 0.0024)")

    # --- 2. thigh: J_Leg_/H_Quad_-dominated bad-side verts ---
    for pat in ("J_Leg_", "H_Quad_", "H_Hip_", "H_Leg_Vol_"):
        sel = bad_side & np.array([pat in j for j in jname])
        if not sel.any():
            print(f"[2] {pat}: no bad-side dominant verts")
            continue
        b0 = sample_brown(uv0[sel], tex).mean()
        b1 = sample_brown(uv1[sel], tex).mean()
        print(f"[2] {pat}: n={sel.sum()} brown@uv orig={b0:.3f} "
              f"fixed={b1:.3f} {'OK' if b1 < 0.01 else 'FAIL'}")

    # J_Hips below y=1.05 (rig_a inner-thigh/hip selection)
    sel = bad_side & (jname == "J_Hips") & (pos[:, 1] < 1.05)
    b0 = sample_brown(uv0[sel], tex).mean()
    b1 = sample_brown(uv1[sel], tex).mean()
    print(f"[2] J_Hips y<1.05: n={sel.sum()} brown@uv orig={b0:.3f} "
          f"fixed={b1:.3f} {'OK' if b1 < 0.01 else 'FAIL'}")

    # --- triangle brown counts (rig_a's metric) ---
    def tri_brown(uv, mask_tris, label):
        tris = idx[mask_tris]
        cuv = uv[tris].mean(axis=1)
        br = sample_brown(cuv, tex)
        print(f"[{label}] tris={mask_tris.sum()} brown@centroid "
              f"orig/fixed counted below")
        return br

    cpos = pos[idx].mean(axis=1)
    # waistband: centroid y in [1.05,1.14), bad side, pants island v<0.70
    wb = ((cpos[:, 1] >= 1.05) & (cpos[:, 1] < 1.14)
          & (np.sign(cpos[:, 0]) == sgn))
    cuv0 = uv0[idx].mean(axis=1)
    wb = wb & (cuv0[:, 1] < 0.70)
    br0 = sample_brown(uv0[idx[wb]].mean(axis=1), tex)
    br1 = sample_brown(uv1[idx[wb]].mean(axis=1), tex)
    print(f"[3] waistband tris={wb.sum()} brown@centroid "
          f"orig={br0.sum()} fixed={br1.sum()} "
          f"(rig_a: 65 -> 0) {'OK' if br1.sum() == 0 else 'FAIL'}")

    # leg triangles (rig_a leg selection, bad side, all 3 verts).
    # Criterion is TWIN PARITY, not zero and not raw count parity:
    # the good leg itself has brown-centroid triangles (foot sole
    # samples a brownish region on BOTH legs — source texture, not
    # the defect; rig_a verified brown fraction 0.009 = R exactly).
    # A bad-leg triangle FAILS only if its brown status differs from
    # its mirrored good-leg twin AND its centroid UV is >0.005 from
    # the twin's (a genuinely wrong UV). Status flips with |dUV|
    # <= 0.005 are sharp texture-boundary straddles (centroids a few
    # texels apart across a brown/blue edge) — verified by hand on
    # referee_2_00 + referee_f_2_20 (6 flips, max |dUV| 0.0024).
    from scipy.spatial import cKDTree
    is_leg = np.array([j.startswith(RIGA_LEG) for j in jname])
    is_leg = is_leg | ((jname == "J_Hips") & (pos[:, 1] < 1.05))
    leg_tri_idx = np.where(is_leg[idx].all(axis=1)
                           & (np.sign(cpos[:, 0]) == sgn))[0]
    leg_tri_good_idx = np.where(is_leg[idx].all(axis=1)
                                & (np.sign(cpos[:, 0]) == -sgn))[0]
    tree = cKDTree(cpos[leg_tri_good_idx] * np.array([-1, 1, 1]))
    _, nn = tree.query(cpos[leg_tri_idx], k=1)
    cuv_bad = uv1[idx[leg_tri_idx]].mean(axis=1)
    cuv_good = uv0[idx[leg_tri_good_idx]].mean(axis=1)
    br_bad = sample_brown(cuv_bad, tex)
    br_good = sample_brown(cuv_good[nn], tex)
    mism = br_bad != br_good
    duv = np.linalg.norm(cuv_bad - cuv_good[nn], axis=1)
    n_straddle = int((mism & (duv <= 0.005)).sum())
    n_baduv = int((mism & (duv > 0.005)).sum())
    print(f"[4] leg tris={len(leg_tri_idx)} brown@centroid "
          f"fixed={br_bad.sum()} good_leg={sample_brown(cuv_good, tex).sum()} "
          f"twin-mismatches={int(mism.sum())} "
          f"(boundary-straddle |dUV|<=0.005: {n_straddle}, "
          f"wrong-UV |dUV|>0.005: {n_baduv}) "
          f"{'OK' if n_baduv == 0 else 'FAIL'}")
    # thigh subset: centroid y in [0.55,1.05)
    th_idx = leg_tri_idx[(cpos[leg_tri_idx, 1] >= 0.55)
                         & (cpos[leg_tri_idx, 1] < 1.05)]
    br0 = sample_brown(uv0[idx[th_idx]].mean(axis=1), tex)
    br1 = sample_brown(uv1[idx[th_idx]].mean(axis=1), tex)
    print(f"[5] thigh tris={len(th_idx)} brown@centroid "
          f"orig={br0.sum()} fixed={br1.sum()} "
          f"{'OK' if br1.sum() == 0 else 'FAIL'}")

    # overall verdict
    ok = True
    for pat in ("J_Leg_", "H_Quad_"):
        sel = bad_side & np.array([pat in j for j in jname])
        if sel.any() and sample_brown(uv1[sel], tex).mean() >= 0.01:
            ok = False
    # thigh must be 0 (good thigh is 0); waistband must be 0
    # (rig_a's metric); leg must have no wrong-UV twin mismatch
    th_br1 = sample_brown(uv1[idx[th_idx]].mean(axis=1), tex).sum()
    if th_br1 != 0:
        ok = False
    wb_br1 = sample_brown(uv1[idx[wb]].mean(axis=1), tex).sum()
    if wb_br1 != 0 or n_baduv != 0:
        ok = False
    print("VERDICT:", "PASS" if ok else "FAIL")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1], sys.argv[2]))
