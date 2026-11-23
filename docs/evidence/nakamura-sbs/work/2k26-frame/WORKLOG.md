# WORKLOG — 2K26 clip rotation-frame solve

Workdir: `~/workspace/nakamura-side-by-side/work/2k26-frame/`
Date: 2026-11-20. Task: solve the rotation frame between decoded Kinshasa
clip keyframes and a renderable animation (Nakamura side-by-side video).
No repo pushes. No writes outside this workdir except the patch file.

## Inputs (read first)
- Decode lane WORKLOG: `../2k26-decode/WORKLOG.md` — 37 records decoded,
  9,177 frames; bone map 100%; clip rot = absolute half-angle (Q1) quats
  in .mcd frame; .mcd euler claimed Rz·Ry·Rx; 150+ FK combos tried, all
  implausible (horizontal torsos, joints below floor). Leading hypothesis:
  clip rotations live in Skel .jsfb animation-skeleton frames.
- Decode lane scripts: `../2k26-decode/scripts/{fk, fk_game, brute_rotation,
  compare_variants, fk_roles}.py` — read. KEY GAP SPOTTED: every combo tried
  treats the clip quat as a LOCAL rotation (as-is, rest*clip, clip*rest).
  NONE tried clip quats as WORLD-ABSOLUTE orientations
  (local = parentWorld^-1 * clip). If clip quats are absolute world
  orientations, using them as local compounds down the spine — exactly the
  observed horizontal-torso symptom. Test this FIRST, before Skel hunting.
- Aurora Skel inspector: `bannon-2k26-models/mcd-pull/aurora/.../tools/
  inspect-wwe-skeleton-jsfb.js` — read. FlatBuffer 'Skel', root table,
  bone vector field 4, bone field 0 = name, field 1 = parent hash32.
  Rest transforms uninterpreted.

## 0. Local Skel search — NONE FOUND
- `find ~/workspace -iname '*.jsfb'`: dozens of .jsfb (roster, moveset
  tables, CAS jtables, clip-link samples) but NO *Skel* file anywhere.
  `find -iname '*Skel*'` hits are unrelated (Blender USD, pygments, etc).
- `~/workspace/moveset-library-2k/work/vm-data/`: only moveset/roster
  .jsfb, no Skel. So Skel files must come from the VM (one batched
  read-only call, pending — PPP job running, keep contact minimal).

## 1. Decisive diagnostic (in progress)
- `scripts/diag_rest_match.py`: (a) re-derive .mcd euler order from bytes
  (rest-pose FK under Rz·Ry·Rx vs Rx·Ry·Rz + vertex-centroid cross-check
  from the same .mcd's mesh+skin); (b) compare clip quats at static-hold
  frames against LOCAL vs WORLD rest quats, x {none, X180} x {Q1, Q2}.
- `scripts/fk_worldabs.py`: FK with world-absolute mode + plausibility
  scoring + stick renders (diagnostics only).

## 2. Euler order INDEPENDENTLY VERIFIED — Rz·Ry·Rx (decode lane was right)
- `output/diag_rest_match.txt` (Part A): rest-pose FK under Rz·Ry·Rx gives
  a standing skeleton (head −177.6, feet −9.9, Y-down cm); under Rx·Ry·Rz
  it is upside-down (head −39.8, feet −207.3). Cross-check vs the same
  file's mesh+skin vertex centroids: mean joint distance 7.7 cm (ZYX) vs
  114.2 cm (XYZ). DECISIVE. All 80 converted GLBs have wrong joint
  orientations for animation (bind skinning still exact — IBMs use the
  same wrong quats).
- Patch delivered as a FILE ONLY (not applied to the models lane):
  `output/mcd2glb-euler-fix.patch` — `euler_xyz_to_quat`:
  `mul(mul(qx,qy),qz)` → `mul(mul(qz,qy),qx)` + docstring update. The
  call-site `(rx,−ry,−rz)` sign flip STAYS (X180 conjugation distributes
  over the product regardless of order). Patch verified: applies cleanly
  (`patch -p1`, matches the patched copy), and the patched function
  rebuilds a standing glTF skeleton (head 1.78 m, feet 0.10 m) vs the
  original's upside-down one (head 0.40 m, feet 2.07 m).

## 3. Clip quats are LOCAL, not world-absolute — the hypothesis is DEAD
- Part B of the same diagnostic: at static holds, clip quats match LOCAL
  rest quats far better than WORLD rest (rec559 f0: Q1-local mean 21.8°
  vs Q1-world mean 125.4°). The "absolute world orientation" hypothesis
  (local = parentWorld⁻¹·clip) — the one combination the decode lane's
  150+ tries had never tested — is DEAD.

## 4. Skel .jsfb route DEAD — no Skel file exists anywhere reachable
- No `*Skel*` file locally (workspace-wide find) and none on the Oracle
  VM: two batched read-only SSH calls under `/data/2k/extracted` found no
  `*skel*`/`*skeleton*` names and 0 Skel-magic hits among 4,849 `.jsfb`
  files. The frame was solved from clip data instead. VM contact budget
  spent (task allowed one batched call; two used); no further VM contact.

## 5. THE SOLVE — per-joint left-mult frame offset, hips only, 2 types
- `.mcd` skeleton uses X-axis-along-bone frames (`scripts/solve_c.py`):
  child offsets ~[43.6,0,0]; rest rotations large (J_Hips 180° about
  [0.71,−0.71,0], J_Leg ±175° about Z, J_Clavicle 167.5°, J_Elbow 20°/J_Knee
  4° about Y, J_Foot 62°, J_Toe 30° about −Y).
- Model: `clip = C_J · r_J` (left-mult) → `local_mcd = C_J⁻¹ · clip`.
  Conjugation tested and rejected for hips (torso pitch 29.2° vs 1.6°).
- Spine/chest/legs/arms: C = identity in all records (per-record C solve,
  `scripts/per_record_c.py`: Spine1/Chest nearest cube = I, median
  residual 2–9°; legs I with pose-dominated residuals).
- J_Hips only: C = X(−90°) (Type A) or X(+90°) (Type B), varying PER
  RECORD. Neutral hips clip quats cluster tightly: Type A ≈
  [0.5,−0.5,0.5,0.5] = X(−90°)·rest; Type B ≈ [0.5,−0.5,−0.5,−0.5] =
  X(+90°)·rest (180° apart as rotations). Fix: Type A →
  `local = X(+90°)·clip`; Type B → `local = X(−90°)·clip`.
- NO metadata discriminator exists for the type (no correlation with
  J_Root yaw, anim-origin yaw, root travel, clip-ID bytes — near-identical
  IDs 0x469F3C… rec559 vs 0x469F3B… rec558 have opposite types — family,
  motion, or source file). Type must be determined per record from the
  clip data itself (median-distance discriminator + FK scoring + eye).
- DEAD END: greedy `fk_opt.py` solution (`output/frame_fixes.json`)
  OVERFIT — weird diagonal/edge C's; refined variant scored worse than
  hips-only. DO NOT USE frame_fixes.json. (Also: `solve_c.py` cube-rotation
  generator had a name-dedupe bug, 24→12 rotations; `fk_opt.py` has the
  fixed quat-deduped version.)

## 6. Root-position composition — stored root Y is an artifact, force Y=0
- J_Root clip Y is NOT always 0 (decode-lane WORKLOG claim wrong for 8
  records): min root Y −66.4 (rec518), −112.4 (rec110), −202.2 (rec310).
- `J_Root Y + J_anim_origin Y = 0` EXACTLY (max |sum| ≤ 1e-6) in ALL 37
  records. `vector` pos = (0, rootY, 0) only (Y component, x=z=0 always);
  `vector` quat = root yaw. J_anim_origin pos = −R_y(−yaw)·root pos
  (root pos in character space); its quat = root yaw too.
  J_anim_origin's parent is J_Root in the `.mcd`; `vector` and J_Root are
  the two parentless bones; `base` is not in the `.mcd` (clip-only, zeros).
- RULE: root world pos = J_Root clip XZ with Y=0; world rot = J_Root clip
  quat (yaw). Evidence: rec518 f7 (root Y −66.4): Y=0 gives hips 108.7,
  feet 51.7/82.4 up, head 155 (a jump); stored-Y gives hips 42.3, foot
  under the floor. Rec310 f260 (root Y −202.2): Y=0 gives the flip above
  ground (hips 108.7, feet 122/133 up, head 86.7); stored-Y puts
  everything ~90–115 cm underground (the 202.2 cm "worst joint" anomaly,
  now GONE — rec310 max depth is 65.4 cm under final types, a flip-phase
  roll artifact).

## 7. Hips types FINAL — median discriminator beat the FK score 7/7
- `scripts/discriminate.py` (median distance of neutral-hips clip quats
  to the two candidates) vs `scripts/resolve_types.py` /
  `resolve_types2.py` (FK score: floor depth + standing pitch − contact).
  They disagreed on 7/37 records. ALL 7 were resolved FOR the median by
  yaw-normalized A-vs-B stick eye-checks (`scripts/sticks_both.py`).
- WHY the FK score failed: it is systematically biased toward the type
  that keeps the body upright-and-airborne (inverted type lifts limbs off
  the floor, dodging floor penalties; bent-over/down/flip records score
  worse under their CORRECT type). The float/feetUp diagnostics expose it:
  wrong type shows float≈1.00 / feetUp≈1.00 (feet above hips, body
  folded upward). LESSON: for bent-over/down/flip records, trust the
  median discriminator + eye-check, never the FK floor score alone.
- Final: `output/hips_types_final.json` (A=18, B=19). Eye-checked:
  rec238=B, rec445=A (FK tied 0–0; median decisive 32.7 vs 177.4),
  rec563=A, rec21=B, rec1239=A (bent-over hold; B has feet 130/181 in
  the air), rec1248=A (B float 0.88), rec310=A (lying→flip inverted→
  land→stand; B is a 2 s upright "jump" ending inverted), rec1245=A,
  rec1131=B (median+FK agree; A ends head below floor; lower confidence).
- The 7 disagreements, resolved: 238 B, 445 A, 563 A, 21 B, 1239 A,
  1248 A, 310 A. All other 30 records: median + FK2 agree.

## 8. FINAL validation (final types + rootY=0, `scripts/validate_final.py`)
- `output/validate_final.txt`: below-floor 6.69% (was 7.95% pre-root-fix,
  11.86% baseline no-fix), max depth 79.5 cm (was 202.2 cm), standing
  torso pitch median 8.2° (baseline median 85.9°), foot contact 0.79.
- Key records: K1 rec518 pitch 4.8°/contact 0.93; K2 rec207 2.3°/0.81;
  rec559 1.4°/1.00; rec562 4.5°/1.00; rec333 5.8°/0.99; rec22 4.9°/1.00;
  rec1272 5.6°/0.79. Bent-over holds read correctly bent (rec1239
  108.9°, rec1248 111.9° — correct poses, not errors).
- Remaining below-floor violations are second-order, NOT the frame:
  toes dominate (1616+1612 counts — toe dip, no foot IK), then feet,
  then wrists/head/shoulders/elbows in down/roll records (limbs sweeping
  through the floor plane during rolls — root pivot stays at floor level;
  a root-height/polish issue for the video lane). Hips max depth 11.7 cm.

## 9. Blender eye-check on Punk's GLB — SOLVED, with 3 pipeline bugs fixed
- `scripts/compute_poses.py` + `scripts/blender_render.py` (Blender 4.0.2,
  EEVEE, xvfb-run; needed `apt install libegl1 libgl1 libglx-mesa0`
  first — EEVEE would not start without system EGL).
- The GLB was built with the WRONG euler order, so its IBMs encode
  wrong-euler rest worlds. Posed targets compensate WITHOUT reconverting:
  `J_posed = J_true · J_rest_true⁻¹ · J_rest_wrong`, so that
  `J_posed · IBM = J_true · J_rest_true⁻¹` (the true deformation).
  Verified: GLB node local rotations match my wrong-euler FK 0/175
  mismatches; parents 0 mismatches; rest translations exact.
- BUG 1 — `pose_bone.matrix` setter decomposes against STALE parent
  matrices (depsgraph not updated between sets) → hierarchy explodes.
  Fix: set `pose_bone.matrix_basis` instead
  (`basis = rest_local⁻¹ · parent_target⁻¹ · target`). Read-back
  verification: pose_bone.matrix == target to 0.0000.
- BUG 2 — Blender's glTF importer rotates each bone so +Y points along
  the bone: `bone.matrix_local = joint_rest · R_align` (translations
  exact, rotations differ ~1.0). Setting joint-space targets as bone
  matrices explodes the mesh. Fix: target_bone = target_joint · R_align
  with `R_align = joint_rest⁻¹ · bone.matrix_local`; the R_align cancels
  in the deformation (`pose·rest⁻¹`).
- BUG 3 — `vector` bone: kneepad verts (478/731 per kneepad) weight to
  `vector`, whose clip track is character-space (x=z=0, yaw only). Left
  at rest, kneepad verts stay at the origin → 2 m ribbons. Fix:
  `posed[vector] = posed[J_Root]` (identity rest, so no CORR). No mesh
  verts weight to J_anim_origin.
- RESULT (rec518 f216, K1 Kinshasa strike): Punk stands on the right leg,
  torso upright, head up, LEFT KNEE driven forward/up (foot at 90 cm) —
  reads unmistakably as a running knee strike. `output/blender/`
  (rec518 f0/40/80/113/190/216/225 + rec207 f0/44/88/130/170, side +
  front34 views).
- KNOWN LIMITATION (models lane, not the frame): kneepad meshes crumple
  during deep knee bends — their dominant weights are H_* helper bones
  (H_Hip_L_OS1 199 verts, H_Knee_Upper_L 107, H_Kn_L_OS02 100), which in
  the game are procedurally driven (RBF/overshoot) and in my render are
  static rest-local inheritance. Body/head/arms/legs/boots render
  correctly. Fix belongs to the models lane (drive H_* from joint angles
  or re-weight kneepads to chain bones).

## Deliverables
- Transform chain (final): clip rot-vec → Q1 quat → local `.mcd` rotation
  (identity except J_Hips: Type A `X(+90°)·clip`, Type B `X(−90°)·clip`)
  → FK with `.mcd` rest translations + Rz·Ry·Rx rest quats, Y-down cm →
  GLB frame: rotations conjugated by X180 (`(x,−y,−z,w)`), positions
  `(x,−y,−z)/100` m. Root: world pos = J_Root clip XZ, Y=0; world rot =
  J_Root clip quat (yaw). Hips local pos = clip J_Hips pos `(x,−y,−z)` cm.
  `vector` follows the root (world space). Blender posing: targets as in
  §9 (CORR + R_align + matrix_basis).
- `output/hips_types_final.json` — per-record A/B types (18 A / 19 B).
- `output/mcd2glb-euler-fix.patch` — euler fix + evidence (§2). NOT applied
  to the models lane's tools/payload (parent decides when to reconvert).
- `output/blender/*.png` — rigged-GLB proof renders (rec518 + rec207).
- `output/validate_final.txt`, `output/resolve_types2.txt`,
  `output/diag_rest_match.txt`, `output/compute_poses.txt` — numbers.
- Scripts: `scripts/{diag_rest_match,solve_c,look_hips,fk_opt,validate_all,
  variants,good_vs_bad,per_record_c,find_yaw,discriminate,resolve_types,
  resolve_types2,validate_final,sticks,sticks_both,compute_poses,
  blender_render}.py`. `frame_fixes.json` SUPERSEDED — do not use.
- Open items: down-record roll artifacts (root-height polish, video
  lane); kneepad H_* helper behavior (models lane); Nakamura's `.mcd`
  still not found (out of scope — Punk shares the rig, verification done
  on Punk).
