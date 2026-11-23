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
     influence. Skips hair + ydefault by default (long hair
     legitimately hangs 0.6 m+ from J_Head — MAGDALENA: 1,097 hair
     verts 100% J_Head-weighted would have been moved to torso
     joints, detaching the hair; the .pac hair under-cap is named
     sub01_yDefault, not hair, so 'hair' alone does not skip it).
  2. repair_knee_weight.py — knee-weight defect: 2K19 skin carries
     >0.5 J_Knee weight on upper-thigh verts 12-32 cm above the knee;
     the idle's asymmetric knee bend (R 16.1 deg vs L 6.7 deg)
     swings them 86-109 mm while neighbours move ~40 mm (MAGDALENA
     thigh lump). The far-weight repair (0.40 m threshold) does NOT
     catch it -- the knee is only 0.21 m away. Fix: height falloff,
     knee+0.10 m keep / knee+0.25 m zero, removed weight -> J_Leg.
  3. repair_chest_skin3.py — chest-tear defect (v6 recipe): chest
     verts on shoulder-descended helpers flip under the retargeted
     idle (130/3249 chest tris). Gradual transfer to torso bones,
     rim verts keep original weights (seam rule — v4's hard boundary
     opened dark gaps; v7's wider falloff put the transition on the
     clavicle ridge and brought the seam lines back).
  4. repair_clavicle_anchor.py — clavicle-anchor defect (v2):
     armpit-flap verts are predominantly CLAVICLE-weighted and pin
     while neighbours swing. Rule: same-side clavicle weight >0.05
     on a vert |x|>=0.25 below the shoulder joint -> J_Shoulder.
     (Raise X_MIN for very wide bodies, chest half-width >0.25 m.)
  5. smooth_skin.py — 2 iterations, cap-aware (only below the
     shoulders; smoothing above opens dark gaps at the shoulder
     tops). Uses the FIXED smooth_skin (renormalizes over the
     influences actually written — top 4 on 4-influence prims, top 8
     on 8-influence prims; the unfixed version renormalized over the
     top 8 but wrote only 4, breaking weight sums to 0.847).
  6. [optional, --tights-mat N] .pac tights chain: ALL SKIN REPAIRS
     (steps 1-5) run BEFORE the transfer -- the far-weight repair
     run AFTER the transfer DIVERGED the tights weights from the
     skin's (tights sit ~5 mm outside the skin, so their "largest
     near influence" differs; sunk verts went 12 -> 27). Chain:
     transfer_weights_surface (barycentric interpolation from the
     nearest skin TRIANGLE -- nearest-VERTEX transfer copies weights
     from skin verts 21-29 mm away at the knee while the surface is
     ~3 mm away, and the garment tracks the wrong local deformation;
     include ALL skin mats covering the garment's span, default
     6,7,8 -- legs alone left JEAN's waistband 218 mm from any skin
     tri) -> smooth_skin4 --only-mat N (2 iters; the _4 variant
     renormalizes over top 4) -> weld_seam_weights LAST (smoothing
     splits the tights panel seams; the post-smooth weld re-unifies
     them).
  7. [optional, --tighten / --inflate] garment geometry fix --
     DIAGNOSE FIRST with diag_skin_exposed_ray.py (the normal-ray
     test; the centroid diag_skin_exposed.py false-flags coarse
     garments). STANDOFF (garment >8 mm off the skin at the exposed
     verts): --tighten pulls the garment toward the skin. CHORD
     (garment close but skin bulges through flat coarse facets):
     --inflate pushes garment verts ~5 mm outward along the skin
     normal. Tightening makes chord-effect patches WORSE -- never
     tighten a chord diagnosis. Geometry moves run after the weight
     steps; validate_retarget V4 fails after ANY geometry edit by
     design (it asserts POSITION bytes identical to the source), so
     run validate BEFORE this step.
  8. renormalize_weights.py — ALWAYS LAST: renormalize every vert's
     influences to sum 1.0. The converter emits under-normalized
     verts (min 0.75-0.88 on YOBJ hands) and any influence-drop step
     can break sums; this guarantees the gate's C3 check passes.

After the chain, run gate_crush.py on the output. C3 must PASS.
C2 (skin-collapse) is the defect DETECTOR — the v6 repair is a
chest-tear fix, not a full re-skin, so a repaired model still reads
~0.55 on C2; verify the repair by diag_flip.py (flip count must
drop) + the render eye-check. Full C2 compliance needs the
converter-level bone remap (follow-up). diag_flip caveat: finger
flips on J_F3 joints (weight 1.0) are CONJUGATION artifacts -- the
direct-pose render shows clean hands; do not "repair" rigidly
weighted fingers.

Usage:
  run_skin_chain.py <in.glb> <out.glb> [--tights-mat N]
      [--tights-skin-mats 6,7,8] [--tighten MAT[,YLO,YHI]]
      [--inflate MAT[,YLO,YHI]] [--tools-dir DIR]
      [--skip STEP,...] [--keep-intermediates]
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
                    help="material index of .pac tights (runs step 6)")
    ap.add_argument("--tights-skin-mats", default="6,7,8",
                    help="skin mats covering the tights span, for the "
                         "surface transfer (default 6,7,8 -- legs "
                         "alone left JEAN's waistband 218 mm from any "
                         "skin tri)")
    ap.add_argument("--tighten", default=None, metavar="MAT[,YLO,YHI]",
                    help="standoff fix (step 7): pull garment mat MAT "
                         "toward the skin in y band YLO-YHI "
                         "(defaults 0.40-0.75). Diagnose FIRST with "
                         "diag_skin_exposed_ray.py -- never tighten a "
                         "chord diagnosis")
    ap.add_argument("--inflate", default=None, metavar="MAT[,YLO,YHI]",
                    help="chord fix (step 7): push garment mat MAT "
                         "~5 mm outward along the skin normal in y "
                         "band YLO-YHI (defaults 0.55-0.85). Diagnose "
                         "FIRST with diag_skin_exposed_ray.py")
    ap.add_argument("--tools-dir",
                    default=os.path.dirname(os.path.abspath(__file__)),
                    help="dir holding the repair scripts")
    ap.add_argument("--skip-substr", default="hair,ydefault",
                    help="mesh-name substrings the far-weight step "
                         "skips (default 'hair,ydefault' -- the .pac "
                         "hair under-cap is named sub01_yDefault, "
                         "not hair)")
    ap.add_argument("--skip", default="",
                    help="comma-separated steps to skip: far,knee,"
                         "chest,clavicle,smooth,tights,garment,renorm")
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
        if "knee" not in skip:
            tmp = work + ".knee"
            run([py, tool("repair_knee_weight.py"), work, tmp,
                 "--skip-substr", args.skip_substr],
                "2 knee-weight")
            os.replace(tmp, work)
        if "chest" not in skip:
            # in-place
            run([py, tool("repair_chest_skin3.py"), work],
                "3 chest-tear (v6)")
        if "clavicle" not in skip:
            tmp = work + ".clav"
            run([py, tool("repair_clavicle_anchor.py"), work, tmp],
                "4 clavicle-anchor")
            os.replace(tmp, work)
        if "smooth" not in skip:
            # in-place, 2 iters
            run([py, tool("smooth_skin.py"), work, "--iters", "2"],
                "5 smooth")
        if args.tights_mat is not None and "tights" not in skip:
            m = str(args.tights_mat)
            tmp = work + ".tw"
            run([py, tool("transfer_weights_surface.py"), work, tmp,
                 "--target-mat", m,
                 "--skin-mats", args.tights_skin_mats],
                "6a tights surface transfer")
            os.replace(tmp, work)
            run([py, tool("smooth_skin4.py"), work, "--iters", "2",
                 "--only-mat", m], "6b tights smooth")
            tmp = work + ".weld"
            run([py, tool("weld_seam_weights.py"), work, tmp,
                 "--target-mat", m], "6c tights weld (LAST)")
            os.replace(tmp, work)
        if "garment" not in skip:
            # geometry moves: after the weight steps, before renorm.
            # Diagnose FIRST with diag_skin_exposed_ray.py.
            for flag, name, dflt in (
                    (args.tighten, "tighten_garment.py", (0.40, 0.75)),
                    (args.inflate, "inflate_garment.py", (0.55, 0.85))):
                if flag is None:
                    continue
                parts = flag.split(",")
                gm = parts[0]
                ylo = parts[1] if len(parts) > 1 else str(dflt[0])
                yhi = parts[2] if len(parts) > 2 else str(dflt[1])
                tmp = work + ".garment"
                run([py, tool(name), work, tmp,
                     "--target-mat", gm,
                     "--skin-mats", args.tights_skin_mats,
                     "--ylo", ylo, "--yhi", yhi],
                    f"7 garment {name.split('_')[0]} mat {gm}")
                os.replace(tmp, work)
        if "renorm" not in skip:
            tmp = work + ".renorm"
            run([py, tool("renormalize_weights.py"), work, tmp],
                "8 renormalize (LAST)")
            os.replace(tmp, work)
        os.replace(work, args.out)
        print(f"chain complete: {args.inp} -> {args.out}")
    finally:
        if not args.keep_intermediates:
            for suffix in (".chain", ".chain.far", ".chain.knee",
                           ".chain.clav", ".chain.tw", ".chain.weld",
                           ".chain.garment", ".chain.renorm"):
                p = args.out + suffix
                if os.path.exists(p):
                    os.remove(p)


if __name__ == "__main__":
    main()
