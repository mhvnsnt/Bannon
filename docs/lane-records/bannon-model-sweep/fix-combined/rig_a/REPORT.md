# C-RIG-A — Flipped-Frame Rig Fix (Full Model Sweep)

**Lane:** rig-reframe A (fix-combined/rig_a.csv, 11 files)
**Workdir:** `~/workspace/bannon-model-sweep/fix-combined/rig_a/`
**Date:** 2026-11-24/25 EST
**Standard:** `~/workspace/bannon-model-standard/MODEL-STANDARD.md` v1.2
(defect class 9 flipped-frame rigs, class 10 one-sided UV mis-maps)
**Base:** main @ `61a17460` (PR #575 merged after #576; all 11 blobs
verified identical at the new head — see §6)

## Result

**11/11 fixed, 0 unfixable.** One PR vs main (DO NOT MERGE — parent
merges after origin verification). All files pass the corrected diag
(J_Head y 1.776, IBM 0/175), pose identically to the canonical
reference (FK worst 0.16 mm), gates PASS before → PASS after, and
eye-check clean front + threeq (normal standing figures, both legs
striped on the refs).

## 1. The defect (as briefed, then corrected by analysis)

S2's diagnosis: the skeleton is in the raw converter's FLIPPED frame
(J_Head bind y=0.398 vs canonical ~1.78) while the mesh is canonical;
under any pose the arms stretch into long drooping arcs and fingers
trail below the feet. Poke counts on these files are stretch
artifacts, not real poke-through.

Two corrections to the briefed diagnosis, both proven numerically:

### 1a. diag_flip.py's "163/175 IBM failures" is a DIAG BUG

`diag_flip.py` reads MAT4 IBM accessors with a C-order reshape
(row-major), but glTF stores MAT4 **column-major**. With the correct
reading, IBM × bind = I holds **0/175 on every file** — the flipped
goldust file AND the known-good canonical referee_2_00 alike
(worst err 0.0000). The IBMs were never broken; only the frame was.
The brief's acceptance criterion ("diag_flip.py must show 0 IBM
failures") is unachievable with correct IBMs under the buggy diag.
This lane verified with a corrected diagnostic
(`work/diag_fixed.py`, column-major read) and kept the original
diag's numbers in the per-file table for traceability.
**Follow-up owed:** fix `scan-gap193/diag_flip.py` (one-line transpose)
so the rig_b lane and the standard's §9 don't inherit the wrong
numbers.

### 1b. A pure PS-6 flip F(x,y,z)=(-x,C-y,z) is WRONG for the arms

The brief prescribed the PS-6 flip (verified by PS-6 on hair donors —
head chain only). Joint-by-joint comparison against the canonical
reference (referee_2_00, same skeleton family: identical
translations, 117/175 locals already identical) plus mesh-weighted
centroid checks prove:

- **Spine chain:** F is EXACT (0.00°, 0.1 mm).
- **Legs:** F is near-exact (knees 30 mm, feet 64 mm — conjugation
  geometry, see below).
- **Arms:** F MIRRORS them — F(J_Wrist_L) lands at x=-0.67, where the
  RIGHT arm mesh is (mesh centroid +0.75). The arms need
  G=(x,C-y,z), a reflection no rigid reframe can produce.

Root cause (local-rotation analysis vs canonical): the converter
mangled specific joints' LOCAL rotations, not the whole skeleton:
- `J_Hips` = R_canon · Rz180 (exact, 0.00°).
- `J_Leg_L/R` + 8 `H_Leg_Vol_*` = Rz180-conjugated canonical (0.17°).
- `J_Clavicle_L/R` 157.48° off with no clean frame model (best
  octahedral-group fit 20.75°).
- `J_Shoulder_L/R` 2.72°, fingers 0.94–3.33°, `J_ThumbF1_L/R` 66.19°
  (mesh proves the hand bind pose matches canonical within 7–15 mm,
  so these are frame errors, not genuine pose).
- Face joints (jaw/tongue/teeth translations, eyes 120° axis
  permutation) and H_* helpers differ too — but they are unposed
  leaves whose locals cancel in skinning (W_posed·IBM reduces to the
  parent's transform), so they were LEFT ALONE. The eyes also differ
  180° between goldust and the refs (per-character), confirming
  they are not part of the defect.

### 1c. The fix actually applied

Transplant the canonical LOCAL ROTATIONS (from referee_2_00) for the
19 affected J_* joints — hips, 2 clavicles, 2 shoulders, 2 legs,
8 finger joints, 2 thumbs — keep every translation / helper / face
joint untouched, recompute ALL 175 IBMs from the actual new world
binds (IBM = inv(worldBind), spec column-major float32).
`work/reframe.py`. This produces EXACTLY the canonical skeleton:
rest positions vs canonical worst 0.25 mm (fingertip stubs), idle-pose
FK vs canonical worst 0.16 mm, median 0.00 mm both.

C derivation (per geometry, all three anchors agree exactly):
C = 2.1741 — hips 2×1.0870, head 0.398+1.776, neck 0.527+1.647.

## 2. UV remap (7 referee bases, defect class 10)

All 7 refs also carry the one-sided UV mis-map (left leg brown vs
right striped). Fix (`work/uv_remap.py`): remap the brown (left)
leg's UVs to overlap the striped (right) leg's by COPYING the paired
right-leg UV onto each left-leg vert (paired 1:1 by mirrored mesh
position, v-matched among seam twins). The mirror formula
(u' = 1.313 − u) was verified (uL+uR median 1.3131, axis 0.6566,
matching S2's f_10 value) but NOT used for the remap: the per-pair
sum has std 0.13 (two UV clusters, different axes), so the formula
cannot give exact overlap; copying does.

Two catches, both fixed before shipping:
1. **Seam twins:** 73 leg positions carry duplicate verts; the
   first-candidate pairing mismatched 18 verts (|dv| up to 0.68).
   Fixed by v-matched pairing (max |dv| now 0.0024).
2. **Thigh selection:** the first pass selected only J_Leg/Knee/
   Foot/Toe-dominated verts (647/file) and MISSED the thigh, whose
   verts are dominated by H_Hip_*_OS1 (147) + J_Hips (29) — the
   AFTER render showed a striped shin under a brown thigh. Fixed by
   expanding the selection to all leg-side joints (J_* + H_Hip/H_Kn/
   H_Leg_Vol/H_Knee/H_Quad/H_Foot/H_Toe) plus J_Hips verts below
   y=1.05, split L/R by mesh position (907–921 verts/file).
   Unpaired center-seam verts (12–14/file, x≈0) are mirrored only
   if they sample brown; the kept ones sample black (0,0,0), not
   brown — verified per texel.
3. **Waistband:** the second AFTER render still showed a brown
   band at the waistband top. First attempt (remap only the 2–5
   verts whose exact texel was brown) left a visible patch: 65/402
   waistband triangles still sampled brown at their centroids —
   verts sitting on stripe texels still live in the brown-block UV
   neighborhood (u 0.65–0.90, v 0.42–0.56) and their triangles'
   interiors cross brown. Final fix: remap ALL pants-island
   (v < 0.70; the shirt island sits at v ~0.9) J_Hips verts at
   y [1.05, 1.14) — 73–91/file — copying their mirrored good-side
   twins' UVs (max pair dist 3.31 mm). Verified at triangle level:
   0/402 waistband triangles sample brown on all sampled files.

Verification: both legs now sample identical colors (e.g. 50_2019:
L meanRGB 32,31,30 brown 0.009 = R exactly; was L 0.049 vs R 0.009).

## 3. Per-file results

C = 2.1741 on all 11 (hips/head/neck agree). IBM worst
|IBM × bind − I| after recompute: 4.44e-16 (goldust family) /
5.55e-16 (refs) at write time; 1.09e-07 / 1.01e-07 on re-read
(float32 rounding). Gates: PASS → PASS on all 11 (goldust family
carries the same pre-existing C1 lean-zone WARN, taper 0.1392 /
dip 0.0557, before and after — mesh untouched).

| File | J_Head y before → after | IBM fail (buggy diag / corrected) before → after | UV | Render |
|---|---|---|---|---|
| pablo_goldust_blackreign | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | — | PASS |
| pablo_goldust_abstract | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | — | PASS |
| pablo_goldust_minotaur | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | — | PASS |
| goldust/default_attire | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | — | PASS |
| referee_50_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | L leg 980v | PASS |
| referee_2_30/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | L leg 980v | PASS |
| referee_2_40/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | L leg 980v | PASS |
| referee_90_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | L leg 998v | PASS |
| referee_80_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | L leg 980v | PASS |
| referee_10_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | L leg 992v | PASS |
| referee_20_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | L leg 994v | PASS |

\* The buggy diag still reports 163/175 after the fix — it misreads
every file's IBMs, including known-good canonical ones. The corrected
diag (0/175) is the true state; see §1a.

Dedupe: the 4 Goldust-geometry paths share ONE skeleton (locals
identical to 0.0000°/0.0000 mm); the 7 refs share it too except
face joints (eyes 180°, jaw/tongue/teeth translations ≤37 mm —
their own faces, untouched). One fix procedure applied to all 11.

## 4. Renders (eye-check)

`renders/` — front + threeq, real 2K26 idle pose, PNG 768×1024,
before + after per file (44 PNGs). Eye-check verdicts:

- **Goldust + 3 Pablo:** BEFORE shows drooping arm arcs, trailing
  finger strands, tangled legs. AFTER: normal standing figures,
  arms at sides, gloved hands normal, legs straight, designs intact
  (gold/black bodysuit; Black Reign bob + beard; Abstract
  black-and-white; Minotaur Picasso paint).
- **7 refs:** BEFORE shows the same stretch plus one brown leg vs
  one striped leg. AFTER: normal standing referees, striped shirts,
  BOTH legs striped, bare forearms (short sleeves) as in the source.
- Pre-existing, untouched, noted: a dark gray chest patch on the
  refs (in the source texture, visible in BEFORE renders too);
  small dark mark on Goldust's left shoulder (texture).

## 5. Tools (in work/)

- `reframe.py` — the rig fix (canonical rotation transplant + IBM
  recompute + C derivation + GLB rebuild).
- `uv_remap.py` — the UV remap (expanded leg selection, v-matched
  pairing, texture-sampled fallback).
- `diag_fixed.py` — corrected flipped-frame diagnostic (column-major
  IBM read). `verify_fix.py` — rest + idle-pose FK comparison vs
  canonical. `hash_geom.py`, `fetch.py`, `run_batch.py`,
  `redo_uv.py`, `render_rig.py` (PNG 768×1024 idle renderer).

## 6. PR

- Branch: `muse/sweep-rig-a`, base main @ `61a17460` (see note).
- NOTE: main moved during the lane — PR #575 (web-upgrade) merged
  after #576, so main went 9ecf777b → 61a17460. All 11 target blobs
  verified byte-identical at the new head before pushing; the branch
  is based on 61a17460.
- **PR #578 — https://github.com/mhvnsnt/Bannon/pull/578** (open,
  mergeable, 1 commit, head `9bc2802895c3e7a39ec2513964335d1000cbe779`).
  11/11 blobs verified on origin via the compare API. NOT merged
  (parent merges after origin verification).

## 7. Follow-ups owed (not this lane's scope)

1. Fix `scan-gap193/diag_flip.py` MAT4 transpose bug (one line) —
   it reports 163/175 IBM failures on ALL files, good and bad.
   The rig_b lane must use the corrected diag.
2. The brief's PS-6-flip prescription is wrong for full bodies
   (mirrors the arms) — the rig_b lane should use this lane's
   transplant fix (`work/reframe.py`), not a pure F reframe.
3. The texture-uv lane owns the same UV mis-map on female refs +
   referee_2_00/00_2019 — it should use the expanded leg selection
   (H_Hip helpers dominate the thigh) and v-matched pairing from
   `work/uv_remap.py`, or it will ship brown thighs — plus the
   waistband pass (ALL pants-island J_Hips verts at y 1.05–1.14,
   not just brown-sampling ones — a brown gate leaves triangles
   whose interiors cross brown), or it will ship a brown patch
   at the waistband top.
