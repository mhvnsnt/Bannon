# Aja Smith follow-up — hem-extension repair (lane h3d)

Follow-up to PR #474 (W2 repair, 13/14 files), which HELD OUT
`referee_aja_smith/default_attire.glb` on an eye-check fail: after the body
merge + two radial-inflation passes, a waist coverage gap remained between
the top's hem and the pants' waistband (belt buckle floating on bare skin;
normal-ray exposure test: 176 waist verts exposed) plus small shin/hip/knee
pokes. This PR lands the repaired file. Nothing here is called "perfected"
— that word is Mars's call only.

## Refined diagnosis

The follow-up lane re-measured the gap instead of assuming it:

- The hem is a clean curve (y 1.177 front → 1.225 back), NOT ragged, and
  the hem and the waistband OVERLAP in y at every angle around the waist.
- An axis-ray test (ray from the torso axis outward at each exposed vert's
  angle/height) is decisive: **0 HOLE verts, 117 POKE + 9 grazing** of 126
  exposed torso waist verts (this lane's exposure baseline uses a fixed
  ±0.12 m ray window and a torso-column restriction; h3c's 176 used a
  different window/band — same defect). The donor belly/hips bulge
  radially PAST the pants waistband (up to 13 mm, front-oblique,
  y 1.11–1.21) while the shirt hem sits just above that band. The visible
  bare band is belly outside BOTH garments, not a y-gap between them.
- No clean hem loop exists for stitching new geometry (34 fragmented
  boundary loops from UV seams), so the extension is a rigid hem shift +
  radial safeguards, not added triangles.

## Repair (`scripts/extend_hem.py`, from the pass-2 inflated file)

1. **M_Tops stretch:** −30 mm at y ≤ 1.30, smoothstep ramp to 0 at y 1.45
   (1,153 verts). Below 1.30 the shirt shifts rigidly — zero distortion;
   the ramp zone stretches ≤ 20%. Sleeves (y ≥ 1.46) untouched.
2. **Shirt radial safeguard:** stretched hem verts pushed radially out to
   body_radius(θ, new y) + 6 mm where short (202 verts, max 20.2 mm) —
   the belly/hips are wider lower down than at the hem's old height.
3. **M_Bottoms waistband safeguard:** y 1.08–1.18 pushed out to
   body_radius(θ, y) + 5 mm where short (361 verts, max 25.6 mm; auto-0
   at the back where the pants are already 30–40 mm proud).

## Leg pokes (`scripts/push_legs2.py`, two passes)

The renders after the waist fix still showed a shin streak, a knee patch
and a hip slit. Targeted push, not blanket inflation — per-vert axis rays:
for each M_Bottoms vert (y 0.22–1.08) the first M_Body hit along the ray
from the axis is the body radius at that exact (θ, y); the vert is pushed
out to body + 4 mm only if the body is within 20 mm of it (guard rejects
far-side hits) and within 4 mm of or past it. Two discarded approaches are
documented in the script header (binned radius maps ballooned the legs:
v1 pushed 1,199 verts up to the 30 mm guard with a pelvis-contaminated
axis; v2's max-filter spread knee-cap maxima over 1,491 verts).

- Pass 1: 723 verts, max 13.2 mm.
- Pass 2: the per-leg axis is extended to y 0.95 by linear extrapolation
  — below the crotch split a central-axis ray hits the inner thigh first,
  so the guard had rejected the outer-hip / back-of-knee verts at
  y 0.82–0.95. 41 further verts (y 0.82–0.94), max 11.5 mm.

## Exposure-test result (the arbiter)

Normal-ray exposure test, Möller–Trumbore rays from each M_Body vert along
its normal vs M_Tops + M_Bottoms, ±0.12 m window:

| band | before (pass-2 file) | after (this PR) |
|---|---|---|
| waist, torso-column (y 1.05–1.35) | 126 | **0** |
| shin (y 0.15–0.55) | 97 | **0** |
| knee (y 0.55–0.85) | 221 | **0** |
| hip/thigh (y 0.85–1.05) | 30 | **0** |

(The leg counts before the repair include inner-leg ray artifacts — rays
passing through the inter-leg gap — so the render, not the count, was the
arbiter for legs. The final renders show the shin streak, knee patch and
hip slit all gone at bind and in the idle pose.)

## Gates (final file)

V1/V2/V3/V5/V6/V7 PASS (175 joints = core175; IBMs byte-identical; weights
sum to 1, max |sum−1| = 4.84e-08; rest identity 0.0002 mm); flip-check
CLEAN; pose test PASS (no blades, 0.697 m); real 2K26 clip playback PASS
(Reach-Chop 17926A6CD2694320 f10–80); gate A0/A1/A5 (99.69%)/A7 PASS;
A10 PASS (0 vector verts); A11(a) PASS (1.0000); A11(b) PASS (single-set
source). Bind + posed renders (EEVEE 768×1024) eye-checked.

## V4 exception (documented, extends the pass-2 exception)

V4m/V4b fail ONLY on M_Tops.POSITION + M_Bottoms.POSITION — the two meshes
deliberately edited three times (radial inflation pass 2, hem extension,
leg-poke repair). Per the STEER, a lone V4 fail after a deliberate geometry
edit is expected, not a defect. All other checks pass. POSITION accessor
min/max recomputed after every edit; the GLB passes the v2 validity
checker (multi-buffer + meshopt-aware).

## Caveat (same as Victoria's)

The donor head/body is the female-ref face (Alexa Bliss donor) — a
stand-in until Aja's own head/body sources land. The merge makes the ref
COMPLETE and poseable; it does not make her look like Aja Smith.

## Files

- `assets/models/2k26/referee_aja_smith/default_attire.glb` (repaired)
- `src/data/model_sources.json`: REFEREE_AJA_SMITH row rig
  `183-joint 2K26` → `175-joint 2K26 universal (named retarget, female-ref
  donor)` (accurate per file — female-ref donor, like #474)
- This doc: `docs/rig-mechanics/AJA-SMITH-FOLLOWUP.md`

Lane workdir: `~/workspace/bannon-working-game/universal-rig/w2-repair/`
(scripts `extend_hem.py`, `push_legs2.py`, `diag_gap3d.py`, `diag_slit.py`;
results `results/referee_aja_smith__default_attire.json`).
