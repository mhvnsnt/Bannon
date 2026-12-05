# S2 Gap Scan — Report (gap193)

**Lane:** S2-RESUME-2 (Full Model Sweep), resumed after two runtime-restart drains.
**Workdir:** `~/workspace/bannon-model-sweep/scan-gap193/`
**Date completed:** 2026-11-24
**Standard:** `~/workspace/bannon-model-standard/MODEL-STANDARD.md` (Mars, 2026-11-24: "stop bringing them to me broken")

## Method

The scan itself (gate C1/C2/C3 + probe + poke) was complete before this lane: 193 files in
`results_merged.jsonl`, fetched pinned to repo ref `9ebfa7b3`. This lane eye-checked all 191
flagged files (`render_list.csv`) by rendering each one front + three-quarter JPEG in the real
2K26 idle pose (`idle_pose_2k26.json`) under Blender, and looking at every render. One
adjudication row per file was appended to `eyecheck.jsonl` as work progressed
(chunk-and-resume discipline: renders in ≤15-file chunks, GLBs deleted after each sub-batch —
workspace disk is effectively full at ~147G logical).

**Judgment rules applied:**
- C1-WARN lean zone = eye-check only, never morph on the number.
- C3 uint8-normalized false-FAILs verified, never flagged as C3 FAIL (no C3 FAILs in this set).
- Poke mechanism judged per cluster (STANDOFF vs CHORD), not the mean.
- **The render is ground truth.** Scanner numbers that contradict a clean render are proxy
  artifacts (see Adjudication notes).

## Counts

| Verdict | Files |
|---|---|
| Scanned | 193 |
| Flagged for eye-check | 191 |
| Not flagged (clean, no eye-check needed) | 2 (`pablo_minotaur`, `tank_shackle`) |
| **Adjudicated-artifact** (no fix) | **148** |
| **Visible-defect** (fix queued) | **43** |

### Fix queue by class (43 files)

| Fix class | Files | Notes |
|---|---|---|
| rig-reframe | 21 | 4 Goldust-geometry + 17 male referee bases (flipped-frame rig) |
| texture-uv | 17 | One-sided UV mis-map on female referee bases + 2 normal-pose male refs |
| missing-garment | 2 | magdalena_abadon (no bottoms/footwear), yamamoto_wk2 (no top) |
| poke-tighten | 2 | chris_jericho_2003_entrance, iron_tusk_hawk_nwa_entrance |
| graft-cleanup | 1 | vincent_jean_graft (extra head + shoulder mass) |

**No crush fixes were queued.** Every C1/C2 FAIL in this set was adjudicated a proxy artifact or
anatomy on the render (see below).

## Batches

`batches/` — 43 fix files in 3 batches, worst-first, grouped by fix class:

| Batch | Files | Contents |
|---|---|---|
| `gap_fix_b01.csv` | 15 | graft-cleanup 1 + rig-reframe 14 (incl. all 4 Goldust-geometry paths together) |
| `gap_fix_b02.csv` | 15 | rig-reframe 7 + texture-uv 8 |
| `gap_fix_b03.csv` | 13 | texture-uv 9 + missing-garment 2 + poke-tighten 2 |

The 4 Goldust-geometry paths (one shared geometry — fix once, apply to all 4) are together in
b01 as required.

## Ranked worst-20 (from `ranked_gap193.json`)

| # | Fix class | File | Gates | Poke |
|---|---|---|---|---|
| 1 | graft-cleanup | `2k26/vincent_jean/vincent_jean_graft` | PASS/PASS/PASS | 721 |
| 2–5 | rig-reframe | 3 Pablo Goldust attires + `2k26/goldust/default_attire` (one geometry) | WARN/PASS/PASS | 253 |
| 6–21 | rig-reframe | 17 male referee bases (`referee_50_2019`, `2_30`, `2_40`, `90_2019`, `80_2019`, `10_2019`, `20_2019`, `2_10`, `2_50`, `2_90_blocklogo2`, `40_2019`, `60_2019`, `10_ecw_oldschool_2`, `2_20`, `2_80_scratchlogo2`, `30_2019`, `70_2019`) | PASS/PASS/PASS | 0–6 |

## New defect classes found

### 1. One-sided UV mis-map (`texture-uv`, 17 files)
Proven on `assets/models/2k26/referee_f_10/base.glb`: the outfit is painted on M_Body; the
legs' UVs are mirrored about u=0.6565 but the body texture is not symmetric (stripes at u<0.62,
skin-tone at u>0.62). Area-weighted: one leg 73% in stripes, the other 94% in skin region.
Renders as one brown leg vs one striped leg (on light-texture variants: pale leg + brown knee
patch). The poke scanner correctly finds no leg exposure — there is no separate garment mesh;
this is UV, not poke. **Fix:** remap the brown leg's UVs to overlap the striped leg's
(u' = 1.313 − u); verify both legs render striped. Affected: 15 female `referee_f_*` bases +
`referee_2_00` and `referee_00_2019` (normal-pose male bases). NOT affected:
`ring_bell_staff_2017` (all-black texture makes the mis-map invisible — adjudicated clean, noted)
and the named referees (prior lane adjudicated clean). All 17 flipped-frame referee bases ALSO
carry this mis-map (noted in each row) — the fix lane should remap leg UVs in the same pass as
the rig re-frame.

### 2. Flipped-frame rig on male referee bases (`rig-reframe`, 17 files)
Same class as goldust. Proven on `assets/models/2k26/referee_50_2019/base.glb` with
`diag_flip.py`: J_Head bind y=0.398, J_Foot y=2.073, J_Hips y=1.087; mesh canonical (M_Head y
1.55–1.98); 163/175 joints fail IBM × bind = I (worst 2.158) — identical numbers to goldust.
Visual signature: arms stretch into long drooping arcs, fingers trail in thin strands below the
feet, legs tangle/cross. **Critical: bind-pose scan values do NOT distinguish flipped from
normal rigs** (referee_2_00 shares referee_10_2019's values and renders normal) — every verdict
rests on the render alone. Their poke counts (0–6) are stretch artifacts — do not poke-fix.
**Fix:** re-frame skeleton to canonical (PS-6 flip) + recompute IBMs from actual world bind.

### 3. Missing garment (`missing-garment`, 2 files)
- `magdalena_abadon`: nude waist-down, no bottoms/footwear. GLB mesh list is skin + eyes + hair
  + one yDefault (bra) — no gear mesh exists.
- `yamamoto_wk2`: bare-breasted female, only bottoms/kneepads/boots. Material list has `pantu`
  but NO top/bra material. Corroborated by `yamamoto_wk2_alt`, which wears a t-shirt.
**Fix:** graft bottoms+boots / top from donor; DESIGN is Mars's call (mesh-surgery precedent).
Both need new geometry — no existing garment to tighten.

## Adjudication notes (proxy artifacts — no fix)

- **C2 FAIL on clothed wk meshes is a shirt artifact** (kea_wk2_alt 0.9132, misawa_wk1 0.6255):
  the C2 proxy counts upper-chest verts in the shoulder zone; on wk meshes with a loose t-shirt
  (no skin/garment labels) the shirt's shoulder/sleeve verts flood the zone. Both renders show
  normal torsos with no pinch, no squash band, no armpit-crown crease. No morph.
- **C1 FAIL on tightrope is anatomy** (taper 0.0215, dip 0.1706): the torso zoom shows a smooth
  hourglass waist with no crush band or crease — the dip is a slim female waist, not a crush.
  Probe FLAG 0.819 shows no visible armpit pinch; poke 540 (hip 320 via M_Nail, thigh 85 via
  M_Fishnets) shows no visible skin through any garment — nail/fishnet classification artifact.
- **C1 FAILs on lean male builds are V-taper anatomy** (johnny_mundo_default, the NOAH trio):
  taper-only, no visible crush on the render. No morph.
- **Poke STANDOFF clusters** (foot-in-boot, hip-under-belt, shirt-layer standoff) adjudicated
  artifact wherever the render shows no skin through the garment — including the 150-count
  chris_jericho_1999_entrance and the 540-count tightrope.
- **wk files** carry no skin/garment labels, so gates are INCONCLUSIVE/SKIP and poke is SKIP —
  those 88 files were judged on the render alone. All clean except yamamoto_wk2 (missing top).
- **Unrigged static meshes** (pablo_attire01/attire02, johnny_mundo_default): rigging is a
  sweep-level decision, not a crush/poke fix. Renders show intact figures; the small/profile
  framing is a bind-pose render artifact of the missing armature.
- **Seam observations** are flagged in notes as "NOTE for S1" (S1 owns the seam fix queue);
  S1's Hansen wk2 inner-thigh tear finding is noted on hansen_wk2 / hansen_wk2_alt — no tear is
  visible at idle in these views.

## Pre-existing findings (from prior lanes, included in outputs)

- vincent_jean_graft — bad graft left a whole extra head + shoulder mass (graft-cleanup).
- chris_jericho_2003_entrance — visible poke-through at BOTH shoulder tops (poke-tighten).
- goldust/default_attire + 3 Pablo attires — flipped-frame rig, one shared geometry
  (rig-reframe ×4). Poke 253 is a stretch artifact, not real poke-through.
- iron_tusk_hawk_nwa_entrance — visible poke-through at right lower thigh/upper knee
  (poke-tighten; non-entrance file clean).

## Outputs

- `ranked_gap193.json` — all 193 files: shipped path, C1/C2/C3 verdicts + values, poke status
  (+ exposed count/regions/diagnosis), eye-check verdict, fix class + notes.
- `batches/gap_fix_b01.csv`, `gap_fix_b02.csv`, `gap_fix_b03.csv` — 43 fix files, worst-first.
- `eyecheck.jsonl` — 191 adjudication rows (148 adjudicated-artifact, 43 visible-defect).
- `renders/` — 385 front+threeq JPEGs; `sheets/` — per-chunk contact sheets.
- `diag_flip.py` — flipped-frame diagnostic (joint bind positions + IBM × bind = I check).


## CORRECTION (2026-11-24, C-RIG-A / PR #578)

Two items in this report's flipped-frame-rig diagnosis were WRONG:

1. **"163/175 IBM failures" is a DIAG BUG, not a finding.**
   `diag_flip.py` read glTF MAT4 accessors with a C-order reshape
   (row-major), but glTF stores MAT4 column-major — so it reported
   163/175 IBM failures on EVERY file, including known-good
   canonical ones (referee_2_00). With the corrected read
   (transpose after reshape — fixed in `diag_flip.py` by the
   rig_b lane; see also `fix-combined/rig_a/work/diag_fixed.py`),
   IBM x bind = I holds 0/175 on the flipped files AND the
   canonical reference. The IBMs were never broken; only the
   frame was.
2. **The prescribed fix (pure PS-6 flip) is WRONG for full
   bodies.** F(x,y,z)=(−x,C−y,z) is exact for the spine and
   near-exact for the legs, but it MIRRORS the arms (F(J_Wrist_L)
   lands where the RIGHT-arm mesh is). The PS-6 flip was proven
   on hair donors (head chain only). The correct fix, proven by
   C-RIG-A on 11 files: transplant the canonical local rotations
   for the 19 affected J_* joints from a known-good same-family
   skeleton (referee_2_00) + recompute ALL IBMs from actual
   world binds (`fix-combined/rig_a/work/reframe.py`). Rest vs
   canonical worst 0.25mm, idle-pose FK worst 0.16mm.

The flipped-frame CONCLUSION stands — it rests on J_Head bind
y=0.398 (node translations, unaffected by the MAT4 bug) and on
the renders (drooping arm arcs, trailing fingers), both of which
are real. Only the IBM evidence and the prescribed fix were wrong.
