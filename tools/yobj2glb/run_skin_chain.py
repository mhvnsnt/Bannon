#!/usr/bin/env python3
"""run_skin_chain.py — the canonical YOBJ skin-repair chain.

Runs the full post-conversion skin-repair chain in the PROVEN order
(2026-11-22/23, crush-regression lane + model-gap misc lane + 2K19-B
lane). Each step fixes a distinct defect class; the order matters
because later steps assume earlier steps' output.

ORDER (do not reorder):
  1. repair_far_weights.py — far-weight defect: verts weighted to
     joints >0.40 m away get flung sideways under pose (JEAN: thigh
     verts 0.56-0.93 on J_Foot/J_Toe -> 0.14-0.17 m flaps). Rule:
     >0.05 weight on a joint >0.40 m from the vert -> largest near
     influence. Skips hair by default (long hair legitimately hangs
     0.6 m+ from J_Head — MAGDALENA: 1,097 hair verts 100%
     J_Head-weighted would have been moved to torso joints,
     detaching the hair). Pass --skip-substr hair,ydefault for .pac
     models with a hair under-cap.
  2. repair_chest_skin3.py — chest-tear defect (v6 recipe): chest
     verts on shoulder-descended helpers flip under the retargeted
     idle (130/3249 chest tris). Gradual transfer to torso bones,
     rim verts keep original weights (seam rule — v4's hard boundary
     opened dark gaps; v7's wider falloff put the transition on the
     clavicle ridge and brought the seam lines back).
  3. repair_clavicle_anchor.py — clavicle-anchor defect (v2):
     armpit-flap verts are predominantly CLAVICLE-weighted and pin
     while neighbours swing. Rule: same-side clavicle weight >0.05
     on a vert |x|>=0.25 below the shoulder joint -> J_Shoulder.
     (Raise X_MIN for very wide bodies, chest half-width >0.25 m.)
  4. smooth_skin.py — 2 iterations, cap-aware (only below the
     shoulders; smoothing above opens dark gaps at the shoulder
     tops). Uses the FIXED smooth_skin (renormalizes over the
     influences actually written — top 4 on 4-influence prims, top 8
     on 8-influence prims; the unfixed version renormalized over the
     top 8 but wrote only 4, breaking weight sums to 0.847).
  5. [optional, --tights-mat N] .pac tights chain: transfer_weights
     (nearest-skin weights) -> smooth_skin4 --only-mat N (2 iters;
     the _4 variant renormalizes over top 4) -> weld_seam_weights
     LAST (smoothing splits the tights panel seams; the post-smooth
     weld re-unifies them).
  6. renormalize_weights.py — ALWAYS LAST: renormalize every vert's
     influences to sum 1.0. The converter emits under-normalized
     verts (min 0.75-0.88 on YOBJ hands) and any influence-drop step
     can break sums; this guarantees the gate's C3 check passes.

After the chain, run gate_crush.py on the output. C3 must PASS.
C2 (skin-collapse) is the defect DETECTOR — the v6 repair is a
chest-tear fix, not a full re-skin, so a repaired model still reads
~0.55 on C2; verify the repair by diag_flip.py (flip count must
drop) + the render eye-check. Full C2 compliance needs the
converter-level bone remap (follow-up).

Usage:
  run_skin_chain.py <in.glb> <out.glb> [--tights-mat N]
      [--tools-dir DIR] [--skip STEP,...] [--keep-intermediates]
"""
import argparse
import os
import shutil
import subprocess
import sys


def run(cmd, label):
    print(f"  [{label}] {' '.join(cmd)}")
    r = subprocess.run(cmd, capture_output=True, text=True)
    out = (r.stdout + r.stderr).strip()
    if out:
        for line in out.splitlines()[-3:]:
            print(f"    {line}")
    if r.returncode != 0:
        raise RuntimeError(f"{label} failed (exit {r.returncode})")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("inp")
    ap.add_argument("out")
    ap.add_argument("--tights-mat", type=int, default=None,
                    help="material index of .pac tights (runs step 5)")
    ap.add_argument("--tools-dir",
                    default=os.path.dirname(os.path.abspath(__file__)),
                    help="dir holding the repair scripts")
    ap.add_argument("--skip-substr", default="hair",
                    help="mesh-name substrings the far-weight step "
                         "skips (default 'hair'; use 'hair,ydefault' "
                         "for .pac models with a hair under-cap)")
    ap.add_argument("--skip", default="",
                    help="comma-separated steps to skip: far,chest,"
                         "clavicle,smooth,tights,renorm")
    ap.add_argument("--keep-intermediates", action="store_true")
    args = ap.parse_args()
    skip = {s.strip() for s in args.skip.split(",") if s.strip()}
    td = args.tools_dir
    py = sys.executable

    def tool(name):
        p = os.path.join(td, name)
        if not os.path.exists(p):
            raise FileNotFoundError(f"tool not found: {p}")
        return p

    work = args.out + ".chain"
    shutil.copy2(args.inp, work)
    inter = []
    try:
        if "far" not in skip:
            tmp = work + ".far"
            run([py, tool("repair_far_weights.py"), work, tmp,
                 "--skip-substr", args.skip_substr],
                "1 far-weight")
            os.replace(tmp, work)
        if "chest" not in skip:
            # in-place
            run([py, tool("repair_chest_skin3.py"), work],
                "2 chest-tear (v6)")
        if "clavicle" not in skip:
            tmp = work + ".clav"
            run([py, tool("repair_clavicle_anchor.py"), work, tmp],
                "3 clavicle-anchor")
            os.replace(tmp, work)
        if "smooth" not in skip:
            # in-place, 2 iters
            run([py, tool("smooth_skin.py"), work, "--iters", "2"],
                "4 smooth")
        if args.tights_mat is not None and "tights" not in skip:
            m = str(args.tights_mat)
            tmp = work + ".tw"
            run([py, tool("transfer_weights.py"), work, tmp,
                 "--target-mat", m], "5a tights transfer")
            os.replace(tmp, work)
            run([py, tool("smooth_skin4.py"), work, "--iters", "2",
                 "--only-mat", m], "5b tights smooth")
            tmp = work + ".weld"
            run([py, tool("weld_seam_weights.py"), work, tmp,
                 "--target-mat", m], "5c tights weld (LAST)")
            os.replace(tmp, work)
        if "renorm" not in skip:
            tmp = work + ".renorm"
            run([py, tool("renormalize_weights.py"), work, tmp],
                "6 renormalize (LAST)")
            os.replace(tmp, work)
        os.replace(work, args.out)
        print(f"chain complete: {args.inp} -> {args.out}")
    finally:
        if not args.keep_intermediates:
            for suffix in (".chain", ".chain.far", ".chain.clav",
                           ".chain.tw", ".chain.weld", ".chain.renorm"):
                p = args.out + suffix
                if os.path.exists(p):
                    os.remove(p)


if __name__ == "__main__":
    main()
