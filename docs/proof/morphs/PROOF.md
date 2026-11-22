# Proof — BANNON_MORPHS renders (eye-checked PASS, 2026-11-21)

Blender 4.0.2, Cycles CPU, 32 samples, 768x1024, same setup as the
body-morphs lane (`verify/render_proof.py` in the lane workdir).
Model: Melissa Kennedy GLBs from `bannon-body-morphs/out/` (read in
place, not copied). Body-only in all shots (outfit hidden) so the body
change is unambiguous. All six renders eye-checked by the lane.

## Pair 1 — morph-target path: Body_Chyna 0 vs 1

- `morph_000.png` — blend GLB, Body_Chyna shape key 0 (shipped Melissa).
- `morph_100.png` — same GLB, Body_Chyna 1.
- **Verdict PASS.** The blend visibly changes the body: broader
  shoulders, thicker arms, more muscular torso, wider hips/thighs.
  This is the morph-target drive path the brick's `setBodyMorph`
  uses for `Body_*` ids.

## Pair 2 — deform path: Forge3D bulk+belly on a morph-less GLB

- `deform_000.png` — baked50 GLB (carries **no** morph targets —
  2K26-style), no deform. Baseline reads midway between morph_000
  and morph_100, as expected for a 50% bake.
- `deform_100.png` — same GLB, Forge3D `bulk=1` + `belly=1` applied
  with the real pulled `morphs.py` (stub-package import, union bounds).
- **Verdict PASS.** Measured on M_Body: width 1.617 → 2.463 (+52%),
  depth 0.334 → 0.533 (+60%). The torso, belly, hips and thighs are
  massively wider; the deform path moves a body that has no morph
  targets at all.
- **Known characteristic (not a defect):** at full strength the
  X-scale about the centerline also lengthens the outstretched arms
  (hands move outward) — that is the pulled Forge3D behavior,
  faithfully ported. Mid-range slider values read naturally.

## Pair 3 — derived head deform: headWidth 0 vs 1

- `head_000.png` / `head_100.png` — baked50 GLB, `headWidth=1` vs
  baseline. `head_000_crop.png` / `head_100_crop.png` are 2x crops of
  the head region from the same renders; `head_000_vs_100.png` is the
  side-by-side of the two crops (same crop box both sides).
- **Verdict PASS.** The face is markedly wider in the 100 shot
  (face, jaw and hair all broaden); the hands are provably unmoved —
  M_Body width 1.617 → 1.617.
- **Fix history:** the first version of this pair used the raw
  height-only head mask and the render proof caught it moving the
  hands (width 1.617 → 1.732). The brick + render transcription now
  gate the head/jaw masks by a centerline factor, and the node
  harness regression-tests the gate (0/21 far-out head-height points
  move). These are the re-rendered, gated versions.

## What is NOT proven here (honest gaps)

- No FACS face render: no Bannon GLB carries face morph targets, so
  there is nothing to render a `jawOpen`-style slider on. The brick
  reports those honestly as `no-morph-targets` until the M_Head /
  CASBodyAdjustments decode lands or a morph-capable face GLB exists.
- The renders drive the deform through the real Python `morphs.py`;
  the brick's JS port is proven equal to that Python numerically
  (16/16, max abs diff 1.0e-8), and the brick harness proves the
  wiring (28/28) — the render + numeric + harness evidence together
  cover the runtime path.
