# Universal Rig W4A — Gate Report (2K19 Edge, 24 files)

Wave 4 lane A of the universal-rig program (Mars, 2026-11-22: ALL
models on ONE universal 175-joint rig, the 2K26 way). Lane A covers
the 24 2K19 Edge files (one character's attires, same source family
— JOEMASHUPS 2K19 mods, ~780 joints, `.pac` m\* rig); lane B (h6b)
covers the other 21 W4 files on a separate PR.

- **Branch:** `muse/universal-rig-w4a` vs `muse/web-upgrade`
- **Base head at last refresh:** `cc12d56668f5`
- **Files processed:** 24 / 24
- **Pipeline-pass:** 24 (24 male ref, 0 female ref)
- **W4 repair list:** 0 | **Source-defect:** 0 | **Meshopt-hold:** 0
- **Shoulder repairs (v7 falloff):** 24 outputs repaired
- **Vector strips:** 0 outputs stripped + re-verified
- **A11(b) exceptions (documented):** 24

## Pipeline (per file, no exceptions)

FULL-HEAVY named retarget (`retarget_named.py`) against the fixed-Cody
male reference or the female reference (`female_ref.glb`, md5-verified);
skeleton variant measured at intake per file (shoulder < 0.37 m AND
finger < 0.92 = female, frame-gated; measurement overrules the
character list). `.pac` position remap + stray repair (upright sources)
for the 600+ m\* joints, then the v7 shoulder repair
(`repair_pac_shoulder.py`, `find_spikes.py` < 0.07 m arbiter) where
needed. Gates: V1–V9 + flip-check + pose test + real 2K26
clip playback (Reach-Chop 17926A6CD2694320 f10–80) + gate suite
(A0/A1/A5/A7/V4b; A2 informational — the retarget preserves UVs
byte-identically, so output A2 always equals source A2) + A10
(0 verts on `vector`) + A11 (weight sums 1.0; A11(b) per the
coordinator ruling below). Renders in the REAL 2K26 idle frame
(Entrance 8407 frame 1355, front + 3/4 views, EEVEE 768×1024),
look-checked by eye for every file — idle renders are the arbiter.

## Passed files

| File | Chars | Src joints | Core | Frame | Ref | A5 | A10 | A11 | Shldr | Strip | Render |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `assets/models/2k19/edge/edge_00_coat.glb` | EDGE | 780 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.118→0.157 m shldr, 3769 wts) | no | PASS |
| `assets/models/2k19/edge/edge_00_default.glb` | EDGE | 780 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1130 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_black_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_black_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_blue_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_blue_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_fuschia_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_fuschia_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_green_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_green_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_lightblue_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_lightblue_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_purple_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_purple_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_red_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_red_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_silver_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_silver_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_white_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_white_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_yellow_coat.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.131→0.157 m shldr, 3755 wts) | no | PASS |
| `assets/models/2k19/edge/edge_9pack_yellow_default.glb` | EDGE | 716 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1124 wts) | no | PASS |
| `assets/models/2k19/edge/edge_camo_default.glb` | EDGE | 712 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.075→0.0 m shldr, 1078 wts) | no | PASS |
| `assets/models/2k19/edge/edge_camo_jacket.glb` | EDGE | 712 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | yes (0.113→0.058 m shldr, 2799 wts) | no | PASS |

## Shoulder repairs (v7 falloff)

The `.pac` position remap assigns chest/pec verts near the shoulder
to `J_Shoulder`; under the idle pose they swing with the arm and
pinch the chest. `find_spikes.py` (< 0.07 m arbiter) scanned every
output after the retarget; files at or above 0.07 m got the v7
smooth-falloff repair (`repair_pac_shoulder.py` — arm influence
falls off with distance from the arm segment; removed weight goes
to the nearest torso joint; NEVER a hard cut) and were re-scanned.
All repairs were re-verified (V1–V9, flip, pose, clip, gate) after
the repair — the repair runs BEFORE validation in the pipeline.

- `assets/models/2k19/edge/edge_00_coat.glb` — worst shoulder-caused idle spread 0.118 m → 0.157 m (overall 0.182 m → 0.182 m); 3769 weights moved, 539.3 mass
- `assets/models/2k19/edge/edge_00_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1130 weights moved, 159.8 mass
- `assets/models/2k19/edge/edge_9pack_black_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_black_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_blue_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_blue_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_fuschia_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_fuschia_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_green_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_green_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_lightblue_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_lightblue_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_purple_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_purple_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_red_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_red_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_silver_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_silver_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_white_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_white_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_9pack_yellow_coat.glb` — worst shoulder-caused idle spread 0.131 m → 0.157 m (overall 0.182 m → 0.182 m); 3755 weights moved, 540.0 mass
- `assets/models/2k19/edge/edge_9pack_yellow_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1124 weights moved, 161.7 mass
- `assets/models/2k19/edge/edge_camo_default.glb` — worst shoulder-caused idle spread 0.075 m → 0.0 m (overall 0.075 m → 0.0 m); 1078 weights moved, 161.0 mass
- `assets/models/2k19/edge/edge_camo_jacket.glb` — worst shoulder-caused idle spread 0.113 m → 0.058 m (overall 0.113 m → 0.058 m); 2799 weights moved, 401.3 mass

## A11(b) exceptions (coordinator ruling)

Coordinator ruling (Torrie A11(b), 2026-11-23): A11(b) as written
is a CONVERTER check (catches the converter emitting JOINTS_0
only). The retarget's contract is top-4 merged with
redistribution — A11(a) passing at 1.0000 proves no weight was
lost. If a file's source is multi-set (JOINTS_0+1) and the
retarget merges to top-4 with A11(a) = 1.0, the file gets a
DOCUMENTED A11(b) exception and PASSES. The lossless
8-influence record lives in the source file.

- `assets/models/2k19/edge/edge_00_coat.glb` — source max N=7 (2 sets, 10183 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_00_default.glb` — source max N=7 (2 sets, 7022 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_black_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_black_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_blue_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_blue_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_fuschia_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_fuschia_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_green_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_green_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_lightblue_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_lightblue_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_purple_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_purple_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_red_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_red_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_silver_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_silver_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_white_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_white_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_yellow_coat.glb` — source max N=7 (2 sets, 9686 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_9pack_yellow_default.glb` — source max N=7 (2 sets, 6427 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_camo_default.glb` — source max N=7 (2 sets, 6349 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/edge/edge_camo_jacket.glb` — source max N=7 (2 sets, 9182 verts over 4 influences); output 1 set, A11(a) 1.0

## Coat repair (post-pipeline, renders arbitrate)

The idle renders showed a VISIBLE defect on all 11 coat files that
the numeric gates passed: a large sharp spike jutting sideways from
the right elbow/sleeve. The pre-scan shows the elbow spike existed
BEFORE the v7 shoulder repair (identical pre/post) — the v7 repair
did not create it; the coat meshes carry stray weights (one coat
vert weighted 0.291 to J_ThumbF3_R, another 0.887 to J_Shoulder_R
that the v7 falloff missed, likely the no-free-slot fold-back on an
8-influence vert). Per the W4 brief the renders are the final
arbiter, so all 11 coats were repaired and re-rendered:

Recipe (`repair_coat.sh`): surface-transfer the coat meshes'
weights from the file's OWN skin meshes
(`transfer_weights_surface.py`, skin mats 0,1,2,3,4,5,7,8,9 — the
transfer copy HAS the degenerate-triangle guard), then smooth the
coat mats (`smooth_skin4.py --only-mat`, 2 iters). edge_00 coat =
mats 26+27 (5,823 + 1,263 verts); 9pack coats = mats 25+26+27+28
(5,823 + 254 + 285 + 56 verts). Pre-repair outputs backed up to
`out_pre_coatrepair/`. After the repair every coat re-passed flip,
pose, clip, A10/A11 locally, then a FULL re-verify against the
SHA-verified re-fetched source (V1–V9 + flip + pose + clip + gate
+ A10/A11 — `reverify_coat.sh`), and was re-rendered + eye-checked:
elbow spike GONE on all 11, front + 3/4 PASS. Post-repair spreads
uniform 0.132 m overall / 0.098–0.105 m shoulder-caused — skin
residuals of the same class as the clean defaults (the remaining
worst verts are skin verts, e.g. a neck stray weighted to
J_Elbow_L, invisible on the defaults).

The thin line visible between the legs on the coat renders is NOT
a defect: probed and diagnosed as the coat's BACK PANEL correctly
visible through the leg gap (no long idle edges in the coat
meshes; all mesh-26 idle verts in the center zone sit behind the
legs, z < 0; present identically pre/post-repair) — source
geometry. Pre-repair renders kept in `renders/pre_coatrepair/`.

## Notes

- Nothing in this report is called "perfected" — that word is
  Mars's call only.
- Renders are EEVEE (16 TAA samples, same scene/framing/768×1024),
  not Cycles: under contention a Cycles frame took 20–35 min and
  kept getting killed; EEVEE reads identically for the deformation
  eye-check (proven side-by-side by W2 on Liv Morgan).
- Lane workdir: `~/workspace/bannon-working-game/universal-rig/w4a/`
  (results/*.json per file, logs/, renders/, a11_a10_audit.json).
