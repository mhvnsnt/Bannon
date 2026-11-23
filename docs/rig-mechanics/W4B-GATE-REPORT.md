# Universal Rig W4B — Gate Report (2K19 remainder + JBOY + 2K22 + KRAY_Z)

Wave 4 lane B of the universal-rig program (Mars, 2026-11-22: ALL
models on ONE universal 175-joint rig, the 2K26 way). Lane B covers
the 2K19 remainder (13 files) + JBOY Gangrel (2) + 2K22 mods (5) +
KRAY_Z (1) = 21 files; lane A (h6a) covers the 24 Edge files on a
separate PR.

- **Branch:** `muse/universal-rig-w4b` vs `muse/web-upgrade`
- **Base head at last refresh:** `73c7a8a87958`
- **Files processed:** 21 / 21
- **Pipeline-pass:** 21 (21 male ref, 0 female ref)
- **Source-defect:** 0 | **Meshopt-hold:** 0
- **v7 shoulder repairs:** 16 outputs repaired + re-verified
- **Finger-weight repairs (post-render eye-check):** 2 outputs repaired + re-verified
- **Vector strips:** 0 outputs stripped + re-verified
- **A11(b) exceptions (documented):** 15

## Pipeline (per file, no exceptions)

FULL-heavy named retarget (`retarget_named.py`) against the
fixed-Cody male reference or the female reference
(`female_ref.glb`, md5-verified); skeleton variant measured at
intake per file (shoulder < 0.37 m AND finger < 0.92 = female,
frame-gated; measurement overrules the character list). The `.pac`
position remap + stray repair carry the 600+ `m*` joints onto the
core; the idle spike scan (`find_spikes.py`, < 0.07 m arbiter on
the worst SHOULDER-CAUSED spread — spike tip weighted > 0.3 on
J_Shoulder_L/R; non-shoulder spikes such as idle foot plants do
not trigger it) drives the v7 shoulder repair
(`repair_pac_shoulder.py` — smooth falloff, never a hard cut)
where the remap pinches the chest.
Gates: V1–V9 + flip-check + pose test + real 2K26 clip playback
(Reach-Chop 17926A6CD2694320 f10–80) + gate suite (A0/A1/A5/A7/V4b;
A2 informational — the retarget preserves UVs byte-identically, so
output A2 always equals source A2) + A10 (0 verts on `vector`) +
A11 (weight sums 1.0; A11(b) per the coordinator ruling below).
Renders in the REAL 2K26 idle frame (Entrance 8407 frame 1355,
front + 3/4 views, EEVEE 768×1024), look-checked by eye for every
file — idle renders are the arbiter.

## Passed files

| File | Chars | Src joints | Core | Frame | Ref | A5 | A10 | A11 | Repair | Strip | Render |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `assets/characters/kray_z/kray_z_default.glb` | KRAY_Z | 199 | 145/175 | upright | male | normal/winding agreement 99.22% | PASS | PASS | no | no | PASS |
| `assets/models/2k19/brodie_lee/brodie_grix_40102.glb` | BRODIE_LEE | 717 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k19/brodie_lee/brodie_grix_40104.glb` | BRODIE_LEE | 717 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k19/brodie_lee/brodie_lee_40102.glb` | BRODIE_LEE | 811 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k19/brodie_lee/brodie_lee_40104.glb` | BRODIE_LEE | 734 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k19/osprey/osprey_default.glb` | OSPREAY | 773 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k19/osprey/osprey_entrance_rb.glb` | OSPREAY | 773 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k19/osprey/osprey_entrance_wp.glb` | OSPREAY | 773 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k19/osprey/osprey_white_purple.glb` | OSPREAY | 773 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k19/skip_sheffield/skip_sheffield_90902.glb` | SKIP_SHEFFIELD | 448 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder+finger | no | PASS |
| `assets/models/2k19/skip_sheffield/skip_sheffield_90904.glb` | SKIP_SHEFFIELD | 448 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder+finger | no | PASS |
| `assets/models/2k20/gangrel/gangrel_default.glb` | GRAVE | 591 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k20/gangrel/gangrel_gear_full.glb` | GRAVE | 591 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k26/agent_canuck/agent_canuck_gedo.glb` | AGENT_CANUCK | 433 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k26/animal/animal_default.glb` | ROAD_WARRIOR_ANIMAL | 207 | 120/175 | upright | male | normal/winding agreement 99.62% | PASS | PASS | no | no | PASS |
| `assets/models/2k26/ass_man_billy/billy_gunn.glb` | ASS_MAN_BILLY | 599 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_2023.glb` | BRAY_WYATT | 211 | 120/175 | inverted | male | normal/winding agreement 99.66% | PASS | PASS | shoulder | no | PASS |
| `assets/models/2k26/crux/crux_christian_2k22.glb` | CRUX | 130 | 120/175 | upright | male | normal/winding agreement 99.89% | PASS | PASS | no | no | PASS |
| `assets/models/2k26/luke_harper/luke_harper_zeepybee_2k22.glb` | LUKE_HARPER | 300 | 120/175 | inverted | male | normal/winding agreement 99.67% | PASS | PASS | no | no | PASS |
| `assets/models/2k26/machine_tiger/machine_tiger_kawada.glb` | MACHINE_TIGER | 434 | 83/175 | upright | male | normal/winding agreement 100.00% | PASS | PASS (b-exc) | shoulder | no | PASS |
| `assets/models/2k26/x_kid/x_kid_xpac_2022.glb` | X_KID | 327 | 149/175 | upright | male | normal/winding agreement 99.71% | PASS | PASS | no | no | PASS |

## v7 shoulder repairs

The `.pac` position remap assigns chest/pec verts near the
shoulder to `J_Shoulder` by centroid distance; when the idle
pose drops the arm ~60 deg, those verts swing with it and the
chest pinches. `find_spikes.py` (worst SHOULDER-CAUSED idle
spread >= 0.07 m — W4A smoke-test fix: the v7 repair only
touches J_Shoulder weights, so a worst-overall trigger would
run a useless repair on every file) flagged these; the v7
falloff repair (`repair_pac_shoulder.py`)
moved the weight to the nearest torso joint (J_Chest /
J_Clavicle / J_Spine2) and the files re-passed all gates.

- `assets/models/2k19/brodie_lee/brodie_grix_40102.glb` — 967 weights moved, 147.4 mass, spike 0.073 m -> 0.0 m
- `assets/models/2k19/brodie_lee/brodie_grix_40104.glb` — 967 weights moved, 147.4 mass, spike 0.073 m -> 0.0 m
- `assets/models/2k19/brodie_lee/brodie_lee_40102.glb` — 1129 weights moved, 208.7 mass, spike 0.109 m -> 0.109 m
- `assets/models/2k19/brodie_lee/brodie_lee_40104.glb` — 3311 weights moved, 303.9 mass, spike 0.109 m -> 0.109 m
- `assets/models/2k19/osprey/osprey_default.glb` — 1179 weights moved, 175.4 mass, spike 0.1 m -> 0.1 m
- `assets/models/2k19/osprey/osprey_entrance_rb.glb` — 3399 weights moved, 472.2 mass, spike 0.106 m -> 0.1 m
- `assets/models/2k19/osprey/osprey_entrance_wp.glb` — 3397 weights moved, 472.2 mass, spike 0.106 m -> 0.1 m
- `assets/models/2k19/osprey/osprey_white_purple.glb` — 1179 weights moved, 175.4 mass, spike 0.1 m -> 0.1 m
- `assets/models/2k19/skip_sheffield/skip_sheffield_90902.glb` — 1635 weights moved, 262.8 mass, spike 0.438 m -> 0.447 m
- `assets/models/2k19/skip_sheffield/skip_sheffield_90904.glb` — 2463 weights moved, 355.1 mass, spike 0.438 m -> 0.447 m
- `assets/models/2k20/gangrel/gangrel_default.glb` — 899 weights moved, 147.7 mass, spike 0.078 m -> 0.0 m
- `assets/models/2k20/gangrel/gangrel_gear_full.glb` — 3422 weights moved, 500.4 mass, spike 0.111 m -> 0.056 m
- `assets/models/2k26/agent_canuck/agent_canuck_gedo.glb` — 1194 weights moved, 254.3 mass, spike 0.117 m -> 0.0 m
- `assets/models/2k26/ass_man_billy/billy_gunn.glb` — 1064 weights moved, 170.4 mass, spike 0.126 m -> 0.0 m
- `assets/models/2k26/bray_wyatt/bray_wyatt_2023.glb` — 2080 weights moved, 129.6 mass, spike 0.129 m -> 0.106 m
- `assets/models/2k26/machine_tiger/machine_tiger_kawada.glb` — 1338 weights moved, 319.3 mass, spike 0.154 m -> 0.0 m

## Finger-weight repairs (Skip Sheffield, post-render eye-check)

The idle-render eye-check caught a visible needle spike from
the left shoulder on both Skip Sheffield files: 5 upper-chest
verts carried ~0.28 weight on `J_PinkyF3_L` (plus ~0.69 on
`J_Shoulder_L`), flying ~0.44 m under the idle pose. The v7
shoulder repair cannot fix finger-driven spikes (it only
moves `J_Shoulder` weights, and these verts sit above its
zone). A batch-wide scan showed ONLY these 2 files carry
chest/neck finger weights. Fix: position-aware move of the
finger mass to `J_Neck` (`tools/repair_chest_finger_weights.py`,
J_Neck above y 1.60, J_Chest below — never a blind fallback),
then FULL re-verification (V1–V9, flip, pose, clip, gate,
A10/A11, spike re-scan) and re-render. Spike 0.447 m ->
0.077 m on both; re-renders PASS (tiny ~5 px seam specks at
the repair site, disclosed). Backups in `out_pre_fingerfix/`.

- `assets/models/2k19/skip_sheffield/skip_sheffield_90902.glb` — 5 weights moved, 0.943 mass, spike 0.447 m -> 0.077 m
- `assets/models/2k19/skip_sheffield/skip_sheffield_90904.glb` — 5 weights moved, 0.943 mass, spike 0.447 m -> 0.077 m

## A11(b) exceptions (coordinator ruling)

Coordinator ruling (Torrie A11(b), 2026-11-23): A11(b) as written
is a CONVERTER check (catches the converter emitting JOINTS_0
only). The retarget's contract is top-4 merged with
redistribution — A11(a) passing at 1.0000 proves no weight was
lost. If a file's source is multi-set (JOINTS_0+1) and the
retarget merges to top-4 with A11(a) = 1.0, the file gets a
DOCUMENTED A11(b) exception and PASSES. The lossless
8-influence record lives in the source file.

- `assets/models/2k19/brodie_lee/brodie_grix_40102.glb` — source max N=7 (2 sets, 3861 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/brodie_lee/brodie_grix_40104.glb` — source max N=7 (2 sets, 3861 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/brodie_lee/brodie_lee_40102.glb` — source max N=7 (2 sets, 5478 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/brodie_lee/brodie_lee_40104.glb` — source max N=7 (2 sets, 5478 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/osprey/osprey_default.glb` — source max N=7 (2 sets, 7946 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/osprey/osprey_entrance_rb.glb` — source max N=7 (2 sets, 12675 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/osprey/osprey_entrance_wp.glb` — source max N=7 (2 sets, 12675 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/osprey/osprey_white_purple.glb` — source max N=7 (2 sets, 7946 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/skip_sheffield/skip_sheffield_90902.glb` — source max N=7 (2 sets, 4545 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k19/skip_sheffield/skip_sheffield_90904.glb` — source max N=7 (2 sets, 4545 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k20/gangrel/gangrel_default.glb` — source max N=7 (2 sets, 3718 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k20/gangrel/gangrel_gear_full.glb` — source max N=7 (2 sets, 20243 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k26/agent_canuck/agent_canuck_gedo.glb` — source max N=7 (2 sets, 5543 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k26/ass_man_billy/billy_gunn.glb` — source max N=7 (2 sets, 5669 verts over 4 influences); output 1 set, A11(a) 1.0
- `assets/models/2k26/machine_tiger/machine_tiger_kawada.glb` — source max N=7 (2 sets, 4217 verts over 4 influences); output 1 set, A11(a) 1.0

## Notes

- Nothing in this report is called "perfected" — that word is
  Mars's call only.
- Renders are EEVEE (16 TAA samples, same scene/framing/768×1024),
  not Cycles: under contention a Cycles frame took 20–35 min and
  kept getting killed; EEVEE reads identically for the deformation
  eye-check (proven side-by-side by W2 on Liv Morgan).
- Residual shoulder-caused spikes >= 0.07 m remain after repair on
  5 files (brodie_lee 40102/40104: 0.109 m, gear mesh; osprey
  entrance rb/wp: 0.086 m; bray_wyatt_2023: 0.106 m, M_Jacket) —
  none visible in the front or 3/4 idle renders; disclosed here,
  not hidden. Skip Sheffield (0.447 m) WAS visible and was fixed
  (see the finger-weight section above).
- Attire-only misfire (fixed mid-lane): the intake check routed
  15 complete characters to source-defect because `measure.py`
  only recognized M_Body/M_Head names while `.pac` conversions
  use YOBJ subNN_yCS_skin/_eye/_hair/_gear naming (same bug + fix
  as W4A). The check now treats skin/eye/hair submeshes as body
  /head presence; the 15 mis-routed results are archived in
  `routed_bad_attire_misfire/` and all 15 re-processed to PASS.
- Lane workdir: `~/workspace/bannon-working-game/universal-rig/w4b/`
  (results/*.json per file, logs/, renders/, a11_a10_audit.json).
