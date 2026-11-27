# C-UV — Texture-UV Fix (Full Model Sweep)

**Lane:** texture_uv (fix-combined/texture_uv.csv, 17 files)
**Workdir:** `~/workspace/bannon-model-sweep/fix-combined/uv/`
**Date:** 2026-11-24/25 EST
**Standard:** `~/workspace/bannon-model-standard/MODEL-STANDARD.md` v1.1
(defect class 10 one-sided UV mis-map)
**Base:** main @ `61a17460` (PR #575 merged during the lane; all 17 blobs
verified identical at the new head before pushing)

## Result

**17/17 fixed, 0 unfixable.** One PR vs main (DO NOT MERGE — parent
merges after origin verification). Gates C1/C2/C3 identical before →
after on all 17. All 17 eye-checked (front + threeq, real 2K26 idle
pose, before/after + leg A/B sheets): both legs striped, knee + hip
patches gone, no other texture change.

## The defect

Leg UVs are mirrored about u=0.6566 against an ASYMMETRIC body texture
(stripes at low u, skin-tone at high u): the left leg samples skin —
solid brown on 15 files, pale leg + brown knee patch on the two light
textures (`referee_f_90`, `referee_f_60`) — while the right leg
samples stripes.

## The fix (`work/diag_uv.py`)

Per-vertex UV copy from the anatomically corresponding good-leg vertex
— u'_bad = u_good(matched); v NEVER changed. Matching =
mirrored-position nearest neighbour (10mm, k=12) + v-band 0.05 +
mirror-sum cluster-consistent re-pick (pass 2) + neighbourhood
repair (pass 3). S2's single-axis formula (u' = 1.313 − u) is WRONG as
a blanket fix: thigh+shin mirror about 1.3131, foot-top about 1.4333,
toe is bimodal, ~11 seam verts are identity pairs.

Stage B (straggler sweep): the mirrored island extends past the legs
to J_Hips hip/pelvis verts (up to y≈1.15) + bicep-top — remapped by
the mirror-sum criterion (NOT skin-sampling: at some v the mirrored
zone is striped, so skin-sampling misses boundary verts whose
triangles then tear).

**f_90 catch (joint-family guard):** a J_Elbow_L vert's mirror-sum
landed on the toe cluster by coincidence (1.0887 vs 1.0812) and
remapping it tore a 0.609 UV edge. Stage B + the final sweep are now
restricted to the leg/hip/upper-arm joint family
(`STAGEB_JOINT_SUBS`); anything else on a cluster is reported, never
remapped. The forearm island is v-shifted, NOT u-mirrored — out of
scope (see follow-ups).

Verification per file (all must pass or the file is NOT written):
defect confirmed from the file's own UVs + texture; post-remap
area-weighted stripe/skin fractions match the good leg within 3pp;
leg UV max edge ≤ good leg's max; global UV edge growth ≤ 0.02;
final sweep 0 leftovers; parsed-level audit (only M_Body TEXCOORD_0
u-values differ; all other accessors byte-identical).

## C-RIG-A cross-check (parent steer)

Verified against rig_a's three catches with rig_a's own definitions
(`work/crosscheck_riga.py`, `work/crosscheck.jsonl`): **17/17 PASS**.
(1) Seam twins v-matched (max |dv| 0.0091, p99 0.0024).
(2) Thigh: H_Hip-dominated verts in stage A; J_Leg_/H_Quad_ have NO
dominant verts on these files; thigh triangles brown 0 after fix.
(3) Waistband triangles (y 1.05–1.14, pants island) brown 0 after
fix on all 17 (was 24–25/file). Leg-triangle brown counts match the
good leg exactly (residual brown-centroid triangles are the foot
sole, which samples brown on BOTH legs in the source texture; the
two first-run FAILs were 6 texel-boundary straddles, max |dUV|
0.0024 — verified by hand, criterion corrected to twin parity).

## Per-file results

See `work/results.jsonl` (gates, fix record, eye-check per file) and
the PR body table. All 17: bad leg L, axis 0.65656, ~863–878 stage-A
verts matched, 99–131 stage-B remapped, ~972–1000 u-values changed.

## Renders

`renders/` — front + threeq before/after + leg A/B sheet per file
(85 PNGs).

## PR

- Branch: `muse/sweep-texuv`, base main @ `61a17460`.
- **PR #582 — https://github.com/mhvnsnt/Bannon/pull/582** (open,
  mergeable, 1 commit, head `ad95c307c44c62e8966ef9f14ca516a889af9b88`).
  17/17 blobs verified on origin via the compare API. NOT merged
  (parent merges after origin verification).

## Follow-ups owed (not this lane's scope)

1. Forearm white band: the bad forearm's island differs from the good
   forearm by a v-translation (~−0.225) plus mixed u-mirrors — whether
   it is a converter defect or source 2K layout needs a separate
   diagnosis. This lane's v-constraint guarantees it was never touched.
2. Pre-existing gray/dark chest patch on the refs (source texture).
