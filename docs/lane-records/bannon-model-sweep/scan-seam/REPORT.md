# S1 — Seam Scan Report (Full Model Sweep)

**Lane:** S1 seam scan (measurement only — no fixes, no PRs).
**Date:** 2026-11-24. **Standard:** `~/workspace/bannon-model-standard/MODEL-STANDARD.md`.
**Workdir:** `~/workspace/bannon-model-sweep/scan-seam/`.
**Measured against:** repo main @ `9ebfa7b3c57d43996edfb53702029fa717a9a74a`
(main was still at the inventory commit when the scan ran; every blob
SHA-verified against the main tree before measuring).

## What was measured

670 shipped GLBs in the inventory; 664 measured (abyss 1 path + black_tiger
5 paths skipped — owned by other lanes). Every file opened, body-typed,
and (where a J_ rig exists) posed with the real 2K26 idle pose
(Entrance 8407 frame 1355, `idle_pose_2k26.json`, md5 `7a3ddd8a…` —
identical in conv-ws3, conv-ws7 and jericho-eras). Seam gaps open UNDER
POSE, so bind-pose measurement would find nothing — all gaps below are
posed gaps.

## Method

`work/scan_seam.py` — generalizes round-2 `measure_seam_gap2.py` (which
hardcoded the 5 Brock/Mil pairs and ran in Blender) to any shipped GLB,
using the pure-numpy rest-relative skinning from the crush/poke program's
`scan_poke.py` (same idle pose, both JOINTS influence sets, normalized
uint8 weights) plus pose LOC composed Blender-style (`Mp = M @ P`).

Per file:
1. **Classify body type** from GLB content: `yobj_multimesh` (≥2
   `subNN_yCS_skin` meshes), `single_mbody` (M_Body present),
   `tripo_single` (one skinned mesh, `assets/characters/`), `single_other`
   (one skinned mesh, other source — KoC2/VPW2 merged), `multi_other`
   (≥2 skinned meshes, no YOBJ/M_ naming — wk-style), `unrigged`.
2. **Pose** every skinned mesh with the idle pose (60 bones applied on
   J_-rigged files).
3. **Pair gaps:** for every pair of body meshes, verts within 5 mm of the
   other mesh in BIND are seam verts; their POSED distance to the nearest
   posed vert on the other mesh is the gap (both directions, cKDTree).
   Both bind and posed distances are recorded per pair.
4. **Flips:** triangles whose posed geometric normal opposes the bind
   normal (the `diag_flip_direct.py` definition), per body mesh.

### The coincidence rule (what counts as a seam)

Not every adjacent pair is a seam. A TRUE seam is COINCIDENT in bind —
the two meshes share a seam edge (bind mean ≈ 0 mm). Two other classes
show large posed distances but are NOT seams:

- **Contact adjacencies:** two legs touching in bind (bind mean 4.77 mm)
  separate 46 mm when the pose spreads the legs — normal articulation,
  not a hole.
- **Layered parts:** face-detail meshes over the head (bind mean 1.9–3.7 mm)
  keep their posed distance ≈ bind distance — nothing opens.

Rule: `seam_class = coincident` iff bind mean < 1.0 mm. On the Brock
pilot the line separates cleanly (true seams 0.00–0.48 mm; contact/layered
1.87–4.77 mm). Only coincident pairs can enter the fix queue.

## Validation (pilot)

The numpy measurement reproduces the round-2 Blender measurement exactly:

| File | Round-2 (Blender) | This scan (numpy) |
|---|---|---|
| Brock pre-fix, torso/delt | mean 22–24 mm, max 68–85 mm | mean 21.6–23.7 mm, max 68.4–84.5 mm |
| Brock pre-fix, neck/torso | max 29 mm | max 29.5 mm |
| Brock fixed, all 5 pairs | 0.0 mm | 0.0 mm |
| Mil fixed, all 5 pairs | 0.0 mm | ≤0.03 mm |
| Brock hand flips | 607 / 547 | 607 / 547 |
| Brock neck flips (post-v5A) | 20 | 20 |

Renders (front + threeq, real idle pose, `renders/pilot/`):

- **brick_preseam3** (84.5 mm max): huge black wedges at both shoulders
  + black neck patch — the measured gap IS the black line.
- **red_cloud** (32.9 mm max, mean 6.0 mm): clear black slits at both
  inner shoulders — a ~30 mm gap renders as a visible black line.
- **brick_fixed** (shoulders 0.0 mm): shoulders clean; the 26.1 mm
  hip/thigh gap is NOT visible at idle (trunks cover the junction) but
  is a real coincident-seam opening at a standard-listed location
  (waist/crotch) — it stays in the fix queue.
- **osprey** (elbow max 6.7 mm, mean 0.55 mm, 2 verts >5 mm): NO black
  line at the elbow (cropped views) — a small localized opening does not
  render as a line.
- **jericho_00** (neck max 3.25 mm, mean 0.34 mm): no black lines —
  clean control.
- **test_default** (neck max 16.3 mm, mean 0.51 mm, 4 verts, back of
  neck): NO black line at front+threeq — a 16 mm pinhole at 4 verts is
  invisible at the standard's gate views.

## Fix threshold (render-validated)

**FIX iff a coincident pair has mean_gap > 2.0 mm AND max_gap > 5.0 mm.**

The pilot data is bimodal with a wide empty middle: visible black lines
have mean 6.0–24 mm with 22–49 seam verts open over 5 mm; invisible
localized openings have mean 0.5–0.7 mm with 2–4 verts open. The 2.0 mm
mean bar sits ~3× above the highest invisible mean and ~3× below the
lowest visible mean. Max alone over-flags (the 16 mm pinhole, the 7 mm
elbow nicks); mean alone would admit a uniform sub-5 mm slit, which
renders sub-pixel. Both conditions together = "renders as a visible
black line".

Files that fail the rule but have a coincident pair opening >10 mm max
are listed as **pinhole class** in `eyecheck_seam.csv` (invisible at
front+threeq idle, worth an eye-check, not a fix-lane job).

## Results

**664 of 664 files measured, 0 errors.** (4 downloads failed transiently
with the GitHub stream-CANCEL error during the run; all 4 succeeded on
retry, including the_rock_a0_2002 which took 3 attempts.) 61 meshopt
files measured on lossless decompressed copies. 127 files used the
128-lane's already-downloaded, SHA-verified local copies (no re-download).

### Counts

| Status | n | Meaning |
|---|---|---|
| OK (posed + measured) | 532 | gap + flip numbers in `ranked_seam.json` |
| NA (seam N/A) | 105 | single-mesh body, no part seams |
| SKIP (unrigged) | 25 | no skin/rig at all — static mesh, cannot animate |
| UNPOSABLE | 2 | multi-mesh, no J_ rig — idle pose cannot apply |

| Body type | n |
|---|---|
| single_mbody (2K stock / .mcd) | 367 |
| yobj_multimesh | 132 |
| tripo_single | 56 |
| single_other (KoC2/VPW2 merged) | 49 |
| multi_other (wk-style) | 35 |
| unrigged | 25 |

### Fix queue: 99 files

Rule: a coincident pair qualifies with mean_gap > 2.0 mm AND max_gap > 5.0 mm
(render-validated, see Threshold). 383 qualifying pairs total.

| By body type | n | By owner | n |
|---|---|---|---|
| yobj_multimesh | 72 | sweep | 95 |
| multi_other (wk) | 17 | 128-lane (fix waits for that lane) | 4 |
| single_mbody (neck seams) | 10 | | |

Qualifying pairs by region: shoulder 292, hip 65, thigh 21, torso 5.
77 of the 99 fix files have a hip/thigh qualifying pair — the hip/thigh
seams are nearly universal in the queue, not a Brock/Mil one-off. Only 22
files are shoulder-only. Typical YOBJ fix file needs ~5 pairs repaired
(n_fix_pairs: 27 files with 5, 22 with 6).

Batches (worst-first, 20 files each): `batches/seam_fix_b01.csv` …
`seam_fix_b05.csv` (20/20/20/20/15 sweep files) +
`batches/seam_fix_128_b01.csv` (4 128-lane files: both red_cloud
Tatankas, lion_of_punjab, celtic_fury — measured here read-only, fix
waits for the 128-lane report). `clean_seam.csv`: 565 files below
threshold. `eyecheck_seam.csv`: 507 files for the eye-check pass
(UNPOSABLE first, then most-flipped first).

### Worst 20 (fix queue)

| Max mm | Mean mm | Type | Worst pair | File |
|---|---|---|---|---|
| 154.5 | 17.69 | multi_other | mesh_23 <> mesh_24 | `assets/models/wk2/stan_hansen/hansen_wk2_alt.glb` |
| 107.8 | 9.42 | multi_other | mesh_21 <> mesh_22 | `assets/models/wk1/osamu_nishimura/nishimura_wk1_alt.glb` |
| 106.7 | 8.55 | multi_other | mesh_11 <> mesh_16 | `assets/models/wk1/arashi/arashi_wk1.glb` |
| 102.4 | 10.45 | multi_other | mesh_11 <> mesh_22 | `assets/models/wk1/osamu_nishimura/nishimura_wk1.glb` |
| 97.9 | 9.57 | multi_other | mesh_11 <> mesh_12 | `assets/models/wk2/minoru_tanaka/tanaka_wk2.glb` |
| 97.9 | 3.89 | multi_other | mesh_09 <> mesh_10 | `assets/models/wk2/minoru_tanaka/tanaka_wk2_alt.glb` |
| 91.0 | 18.97 | multi_other | mesh_11 <> mesh_19 | `assets/models/wk2/slick_willy/inoue_wk2_alt.glb` |
| 91.0 | 20.11 | multi_other | mesh_03 <> mesh_13 | `assets/models/wk2/slick_willy/inoue_wk2_alt2.glb` |
| 88.9 | 3.82 | multi_other | mesh_13 <> mesh_16 | `assets/models/wk1/zenith/misawa_wk1.glb` |
| 87.8 | 6.76 | multi_other | mesh_16 <> mesh_18 | `assets/models/wk2/kazunari_murakami/murakami_wk2.glb` |
| 87.8 | 6.76 | multi_other | mesh_11 <> mesh_13 | `assets/models/wk2/kazunari_murakami/murakami_wk2_alt.glb` |
| 84.3 | 9.50 | multi_other | mesh_11 <> mesh_14 | `assets/models/wk1/great_white_north/nakanishi_wk1.glb` |
| 84.3 | 9.50 | multi_other | mesh_11 <> mesh_15 | `assets/models/wk2/great_white_north/nakanishi_wk2_alt.glb` |
| 68.8 | 2.62 | multi_other | mesh_15 <> mesh_17 | `assets/models/wk2/ryuji_tatsu/tenryu_wk2_alt.glb` |
| 59.3 | 2.20 | multi_other | mesh_18 <> mesh_19 | `assets/models/wk2/slick_willy/inoue_wk2.glb` |
| 50.4 | 11.73 | yobj_multimesh | sub00 <> sub03 (neck/L-delt) | `assets/models/2k19/kiko_tanaka/kiko_tanaka_nwo.glb` |
| 47.4 | 7.60 | yobj_multimesh | sub01 <> sub03 (torso/L-delt) | `assets/models/2k19/takeshi_rikio/takeshi_rikio_default.glb` |
| 45.1 | 10.43 | yobj_multimesh | sub01 <> sub03 (torso/L-delt) | `assets/models/2k19/suicide/suicide_default.glb` |
| 45.1 | 10.43 | yobj_multimesh | sub01 <> sub03 (torso/L-delt) | `assets/models/2k19/suicide/suicide_x.glb` |
| 42.9 | 8.37 | yobj_multimesh | sub08 <> sub10 | `assets/models/2k19/revolt/revolt_default.glb` |

The 10 single-mbody fix files are all neck seams (M_Body <> M_Head):
Kevin Nash 22.4 mm, Scott Steiner 20.4, Mars/Bronson Reed 18.9,
Ricochet PWG 18.1, Cactus Jack ×4 (17.7–17.8), The Rock a0_2002 17.2 —
all mean 4.4–5.7 mm, 40%+ of neck seam verts open. The neck seam on
single-mesh files is a real defect class, not a YOBJ-only one.

Pinhole class (max > 10 mm but mean < 2 mm — invisible at front+threeq,
in `eyecheck_seam.csv`, NOT the fix queue): 6 files — hansen_wk2
(56.7 mm max / 1.21 mean), kea_wk2 ×2 (42.4 / 1.28), finn_balor_2026
(16.5 / 0.49), test_default (16.3 / 0.51), cm_punk_wm42 (15.8 / 0.49).
The wk pinholes are likely 1–2 flyaway verts (same max-inflation pattern
as the wk fix files) — the eye-check pass should confirm.

### Flips (secondary data — the single-mesh black-line cause)

Median total flips under the idle pose: single_mbody 1,228, yobj 1,194
(p90 ~1,300) — the ~1,200 baseline is the fingertip class on essentially
every file (same class as the YOBJ hand flips 607/547), plus ~100–150
armpit/upper-back tris. Max: Goldust body 1,976 (4 attires share it).
multi_other (wk) median is 92 — wk meshes flip far less. Flips are NOT
in the fix queue (the pipeline-level fix belongs to the converter lane);
they set the eye-check order in `eyecheck_seam.csv`.

## New defect classes / findings for the sweep

- **wk thigh tears (worst in the scan):** the 15 worst fix files are all
  wk1/wk2, with inner-thigh coincident seams opening to 59–154 mm max
  (mean 2.2–20.1 mm). Render-validated on hansen_wk2_alt
  (`renders/pilot/hansen_wk2_alt_*` + `hansen_thigh_front.png`): both
  inner thighs torn open with a dangling skin flap — far worse than any
  shoulder wedge. wk meshes carry no skin/garment labels, so the torn
  parts include GARMENT meshes (Hansen's chaps) — the fix lanes must
  identify parts by mesh index + region from `ranked_seam.json` and
  eye-check first. The fix mechanism (weight repair) is the same.
  NOTE: wk max values are inflated by flyaway verts (one vert flying
  154 mm lifts every pair on its mesh) — use the MEAN to judge severity
  on wk files.
- **Hip/thigh + waist seams never measured before:** the round-2 lane
  measured only the 5 shoulder/neck pairs. The hip<>leg pairs
  (sub06<>sub07/sub08) open 17–26 mm on the FIXED Brock/Mil bodies and
  the waist pair (sub01<>sub06) 7.7 mm — real coincident seams at
  standard-listed locations (waist/crotch). 77 of the 99 fix files have
  a hip/thigh qualifying pair. Attire often hides them at idle, but
  they are the same defect class as the shoulder seams.
- **Left-delt asymmetry:** among YOBJ fix files, the worst pair is on
  the LEFT delt in 54 files vs 8 on the right (sub01<>sub03: 29,
  sub00<>sub03: 25; sub01<>sub02: 7, sub00<>sub02: 1). The left
  shoulder seam fails far more often — cause unknown (idle-pose
  asymmetry or converter-side weight difference); recorded for the
  converter lane.
- **Single-mesh neck seams are real:** 10 single_mbody files qualify
  via the M_Body <> M_Head pair alone (mean 4.4–5.7 mm, 40%+ of neck
  seam verts open) — the neck seam is not a YOBJ-only defect. The fix
  is the same weight repair at the neck ring.
- **Unrigged shipped characters:** 25 shipped files have no skin/rig at
  all (single static mesh, 1 node) — they cannot animate. Seam N/A, but
  a character that can't move is a sweep-level defect, not a seam one.
  (Mostly Tripo attire01 files where attire02+ is rigged.)
- **Single-mesh black lines come from flips, not pair gaps:** M_Body
  files carry a ~1,200 median flipped triangles under the idle pose,
  dominated by fingertip-class flips (same class as the YOBJ hand flips
  607/547) plus a small armpit/upper-back component (~100–150 tris).
  With single-sided materials these render as holes in Three.js — the
  eye-check pass, not the seam fix queue, owns them.
- **Wrist seam class (sub02<>sub04):** a consistent 6–7 mm max / ~0.6 mm
  mean localized opening on several 2K19 YOBJ files — below the fix
  threshold (invisible at idle per the osprey render). 5 files DO
  qualify via the wrist pair with higher means — the mean rule separates
  the two classes. (CORRECTION 2026-11-24, via F-S2 lane: sub02<>sub04
  is the WRIST seam — YOBJ sub02/sub03 are whole arms, sub04/sub05 are
  hands — not an elbow seam as first written.)
- **Same character, different attires, different seams:** hansen_wk2
  is pinhole-clean while hansen_wk2_alt is the worst file in the scan;
  the 4 Cactus Jack attires share one neck seam. Seam state is per-FILE,
  not per-character — the fix queue is correctly file-level.

## Outputs

- `ranked_seam.json` — every measured file, worst-first, with per-pair
  gaps, body type, owner, fix flag.
- `batches/seam_fix_bNN.csv` — sweep-owned fix batches (20 files each,
  worst-first). Fix = v4 + v5-Part-A weight repair (round-2 proven);
  v3 and v5 Part B are FAILED methods — do not use.
- `batches/seam_fix_128_bNN.csv` — 128-lane-owned fix files, batched
  separately: measured here read-only; their FIX waits for that lane's
  report.
- `clean_seam.csv` — measured files below threshold (no fix).
- `eyecheck_seam.csv` — single-mesh / unposable / pinhole files flagged
  for the eye-check pass.
- `work/` — `scan_seam.py`, `fetch_scan.py`, `build_outputs.py`,
  `meta.jsonl` (blob SHAs), `results*.jsonl` (raw per-file records),
  pilot JSONs + renders.

## Caveats

- Gaps are measured under ONE pose (the idle frame). A seam that holds
  at idle could open under other poses; the fix lanes eye-check
  before/after at idle per the standard.
- `multi_other` (wk-style) files with no J_ rig cannot be posed with
  the 2K26 idle pose — marked UNPOSABLE, eye-check only.
- Meshopt files were measured on lossless decompressed copies
  (`decomp_meshopt.py`); decoded geometry is bit-identical.
- Hip/thigh and waist gaps are often attire-hidden at idle; they are
  queued because they are real coincident-seam openings at named
  locations, not because they show in the idle renders.
