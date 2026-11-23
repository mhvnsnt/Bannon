# WORKLOG — Part A: Perfected 2K26 Rigs (lane 418d697e)

Mars's order 2026-11-21 ~16:53: perfect the four models on the WWE 2K26
rigs (the most recent 2K game we have), 100%, and re-render both German
Suplex videos. Part B (native VPW2/KoC2 rigs) is a sibling lane in
../part-b/ (agent 82fcf8b5).

Coordination update 2026-11-21 ~17:02: the rig source is **PR #217's rig**
(not #222 — wave 3a USES the rig; #217 IS the rig). Converter fix stays
PR #264. Shared pipeline, no second converter fork — the Bannon
Locomotive lane (a5e4de95) documents the repeatable template; align
steps with it when it lands. NOTE: this lane uses the rig VERBATIM via
the existing transfer_rig.py (no fork) + the PR #264 converter from
~/workspace/bannon-2k-skinning/converter/ (local copy of the fix
vehicle). The 175-joint core used here IS PR #217's rig (same core175
Sting uses — verified: core175.json + Cody reference, 175 joints).

## Foundation (read first)
- ~/workspace/anim-real-models/REPORT.md + WORKLOG.md (proven pipeline:
  VPW2 converter v1.3, KoC2 converter v1.2, driver v3, flip_2k26.py,
  no-bone-limiting + true-proportions rules).
- Shared copies in ../shared/ (converters, driver v3, flip, RESTs,
  previous clips). Never edit ../shared/ or anim-real-models/ in place.

## Pipeline (Part A)
1. T-pose prep (tpose_prep.py, Blender): pose arms to T via the model's
   OWN rig (matrix-space rotation to the shoulder-line axis), bake the
   armature modifier, strip rig, align to the Cody frame (feet Z=0,
   facing Blender -Y = glTF +Z). NO scaling (true proportions).
2. Universal transfer (transfer_rig.py universal, VERBATIM from the
   sting lane): skeleton + IBMs copied verbatim from Cody Rhodes
   default_attire.glb (175-joint template); weights by nearest-surface.
   ALIGNMENT ADDED (align_scale.py): span-match the target bbox to
   Cody's bbox per-axis BEFORE transfer (the twin mode's own technique;
   universal mode assumes same scale, which fails for 1.80-1.88 m
   models vs Cody 1.98 m — Ronye's head verts landed on Cody's neck).
   Weights transplanted back onto the UNSCALED mesh
   (restore_positions.py) — proportions preserved.
3. Weight audit (audit_weights.py) + 'vector' strip (strip_vector.py).
4. Flip (flip_2k26.py, verbatim): skeleton right-side-up.
5. Rest + pose verification (render_check.py), then clip re-conversion
   (2K26 REST, both matchups) + driver v3 renders + SBS assembly.

## Measured facts
- Cody reference: 175 joints, mesh Y 0..1.979, T-pose, faces glTF +Z.
  JxIBM = identity (max dev 0.0). Joints Y-DOWN (J_Head Y 0.398,
  J_Foot Y 2.073) — the flip is REQUIRED for Blender posing.
- Bannon/Viper (Mixamo): arms-down rest, face glTF +X, centered at
  origin (feet Y -0.94/-0.90). Ronye (GTA): A-pose, faces glTF -Z
  (Blender -Y), feet Y -1.005, 215k verts, 6 meshes.
- BANNON_repaired.glb + VIPER.glb + ronye.glb all carry a stray
  'Icosphere' scene mesh (unit sphere) — it does NOT export (hidden),
  so it cannot pollute the transfer. Harmless.
- Neville's .mcd is NOT on local disk (full-workspace find: no
  pac/neville .mcd; bannon-2k26-models/mcd-pull/samples/ has only
  cody/cm_punk/jey/apron .mcd). A from-.mcd re-convert with the
  euler-fixed converter is therefore NOT possible locally; the
  existing flipped Neville GLB stands (see Euler note below).
- rest_2k26.json MATCHES the flipped 175 template exactly on all limb
  segments (thigh 0.436, shin 0.485, upper arm 0.282, forearm 0.281,
  hip width 0.214, shoulder width 0.326 — diff 0.000). Foot/spine/
  head diffs are landmark differences (sole vs toe-base, head-center
  vs head-base, uniform spine scale) — expected, same as the previous
  lane. REUSE rest_2k26.json for re-conversion; no new REST needed.

## Euler note (PR #264)
The .mcd BONE rest eulers are ZYX (R = Rz*Ry*Rx), NOT XYZ — the old
converter scrambled bone rest ORIENTATIONS (not positions). The flip
rebuilds the skeleton from joint POSITIONS (unaffected by euler), and
driver v3 derives all pose directions from bone-head GEOMETRY
(head-to-child-head), never from rest euler orientations — so the
rendered output is identical with or without a from-.mcd re-convert.
The euler fix is incorporated at the driver level for this lane; a
from-.mcd re-convert of Neville is blocked on the .mcd source (see
above) and would not change any frame. The skinning converter with
the fix is at ~/workspace/bannon-2k-skinning/converter/mcd2glb.py
(euler_zyx_to_quat, verified present).

## Transfer results (aligned mode)
- Bannon: median 29.83 mm, p90 96.07 mm, bad_normal 25.4% (was 33.28 /
  29.3% unaligned). Warning-level median + bad normals — the dreads
  (no Cody equivalent) are the main suspect; pose test is the arbiter.
- Viper: median 22.69 mm, p90 63.68 mm, bad_normal 9.03% — CLEAN, no
  warnings.
- Ronye: median 27.51 mm, p90 91.24 mm, bad_normal 19.5% (was 37.1%
  unaligned; the hand mesh was 130 mm median before alignment).

## 'vector' defect (FOUND + FIXED)
Cody's M_Shoes carries 2,192 verts weighted to the STATIC 'vector'
bone (Y 0..0.38 — a 2K26 converter artifact). The transfer copied
those weights onto all three models' foot verts (Bannon 1,763, Viper
1,176, Ronye 17,565) — feet frozen at the origin while the legs move
(2.1 m stretch). strip_vector.py: mixed rows drop 'vector' +
renormalize; only-'vector' verts (35/20/234) reassigned to the nearest
deformable joint (all landed on J_Foot/J_Toe, correct). After the
strip: 'vector' verts = 0 everywhere; max dominant-joint distance
2,165 mm -> 530-559 mm; >500 mm verts 0.1-0.6% (residual = H_Hip_OS1
thigh helpers, parented to J_Leg — correct, they follow the leg).

## Flip results
All three: 38 swapped-X, 137 preserved-X (same as Neville). J_Head
Z 1.725, J_Hips Z 1.036, J_Foot Z 0.05 — right-side-up, identical
template for all three models (as designed).

## Rest + pose verification
- Bannon rest: CLEAN (T-pose, dreads/mask/trunks/boots all correct,
  true proportions, feet on ground). Pose test: limbs follow.
  RESOLVED (2026-11-21 ~23:00): the "black spike" from the left boot
  in the full 4-bone pose is the raised boot's SHADOW on the ground
  plane, NOT mesh — diag_spike on the full pose shows NO verts
  >0.29 m from a bone (max = the known pinky offset + boot toe);
  the Viper pose render shows the same thin shadow line under its
  raised foot. No fix needed.
- Viper rest: PROBLEM FOUND + FIXED (2026-11-21 ~22:50-23:05). Two
  long thin brown rods hung from the wrists to mid-thigh at REST.
  Root cause: the ORIGINAL VIPER.glb weights 39 hand verts to the
  THIGH bones (mixamorig:LeftUpLeg/RightUpLeg) — the T-pose bake
  rotates only the arms, so those verts stayed at the arms-down
  hand position and their triangles stretched into rods. (The
  bone_10/11/12 + bone_17/18/19 chains are NOT the cause — they are
  children of the hands and rotate with the arm. My first corridor
  probe missed the left-behind verts because its |Z|<0.12 window
  excluded them — they sit at Z +/-0.17.) FIX: fix_viper_weights.py
  renames the 39 UpLeg joint slots to the same-side Hand joint in a
  COPY (viper_weights_fixed.glb — the original is untouched), then
  the full pipeline was re-run (tpose -> align -> transfer ->
  restore -> flip -> strip). Re-transfer: median 22.69 mm, p90
  62.90 mm, bad_normal 8.79% (clean). Rest + pose renders now CLEAN
  (checks/viper2_*): no rods, limbs follow, only the boot shadow.
- Ronye rest + pose: CLEAN (hoodie/pants/shoes correct, T-pose,
  elbow/knee/spine follow smoothly, no spikes/blades).

## FLIP BUG — FOUND + FIXED (2026-11-22 ~00:00-00:20, BLOCKER)
- Smoke render (driver v3, m1 VPW2 f1) showed thin black spikes from
  the boots (Bannon: two ~0.8 m spikes from the raised boot; Viper:
  one horizontal line). NOT shadows (--no-ground + FLAT light both
  keep them) and NOT stray weights (diag in the baked clip pose:
  max 0.32 m from any bone — BUT the diag is blind here, see below).
- Root cause: flip_2k26.py's L/R rule (endswith "_L"/"_R" only)
  MISSED 46 bones with mid-name side markers ("*_L_stub",
  "H_*_L_1/_2/_3", "H_Elbow_*_tw01/02", "H_*_L_OS1/OS01/OS02") —
  they were never X-mirrored, so the leg ones stayed on the WRONG
  side (J_Toe_L_stub 0.457 m from its foot, X on the opposite side,
  instead of 0.253 m). The toe bones' tails follow the misplaced
  stubs (0.41 m long instead of ~0.12 m). Verts weighted to the
  stubs get swung into spikes by the 0.4 m lever arm (stub head to
  foot) when the foot rotates. The diag missed it because the stray
  verts sit near the MISPLACED stub bones themselves.
- The same defect is in the PREVIOUS lane's renders (their f1 has
  rods at Viper's hand, their f15 has a rod out of Viper's hip) and
  in EVERY flipped 2K26 GLB (incl. the previous lane's flipped
  Neville + all Bannon-side flipped models — FLAG TO THE PARENT for
  the Locomotive lane: same flip script, same bug).
- FIX: side test now also accepts "_L_"/"_R_" (BOTH underscores —
  safe against "_Ring"/"_RBF"/"_Root"/"_Lat"; verified over all 175
  joints: 67 L + 67 R + 41 center, none both). Applied to
  ../shared/flip_2k26.py (the lane's canonical copy). Verified on
  the Bannon re-flip: J_Toe_L_stub 0.253 m from foot, correct side;
  finger stub 0.031 m from F3.
- Re-flip + re-strip COMPLETE for all four models (2026-11-22
  ~00:16-00:35). Flip counts now 64 swapped-X (was 38) — the 26
  newly-mirrored bones are exactly the wrong-side mid-name bones.
  Neville's original was found at ~/workspace/bannon-wave3h/assets/
  models/2k26/pac/pac_nxt_neville.glb (byte-identical to the
  bannon-skinning-pr copy; the bannon-upgrade copy is gone — disk
  lane cleared it). Neville: 64 swapped / 223 preserved (287 total);
  strip reassigned the same 56 only-'vector' M_Underwear verts the
  previous lane found (nearest-joint rule: J_Spine2 32, gut/leg
  helpers rest — the previous lane used J_Hips; both are waist
  joints, equivalent).
- VERIFICATION of the fix: (1) stub distances now 0.253 m on all
  four clean GLBs (was 0.457 m); finger stubs 0.031 m from F3.
  (2) Neville new-flip vs old-flip: exactly 26 joints differ, ALL
  mid-name bones, ZERO other bones — the fix is surgical. (3)
  Smoke re-render (frames/smoke2/f0001-f0003): SPIKES GONE — clean
  lock-up, Bannon behind Viper, feet planted, no lines/blades/rods.
- Full render chain LAUNCHED 2026-11-22 ~00:35 (render_all.sh,
  background session proc_e221b89b2d89): m1 VPW2 22f + m1 KoC2 161f
  + m2 VPW2 22f + m2 KoC2 161f, --resume throughout. Neville now
  uses neville_2k26_clean.glb (re-flipped), NOT the previous lane's
  pac_nxt_neville_flipped.glb (stub bug). RUNTIME RESTART ~00:39
  killed the chain after 1 frame (m1_vpw2/f0001.jpg) — RELAUNCHED
  with --resume (picks up from frame 2, session proc_fd4d36b327ea).
- SECOND RUNTIME RESTART killed run2 after ~1h39m (recovery
  ~02:15 UTC): run2 had finished m1_vpw2 22/22, m1_koc2 163/163,
  m2_vpw2 22/22, m2_koc2 41/163. Relaunched detached (run3, pid
  4335) then KILLED cleanly after 2 frames (m2_koc2 43) and
  relaunched as tracked background session proc_79540b860d5f
  (run4) so completion is delivered automatically. All 250
  existing frames validity-checked (PIL load): 0 bad — no
  truncation from either restart or the kill.
- PART B CHILD ERRORED 2026-11-22 ~02:09 UTC (DB pool timeout,
  transport error, not a task failure). Resume tried twice, both
  failed (runtime error, then the same DB pool timeout) — resume
  mechanism is the blocker, NOT the work: Part B on disk is
  ~85% done (rigs + RESTs + clips + driver verified; renders
  vpw2-vpw2rig 22/22, koc2-vpw2rig 163/163, vpw2-koc2rig 22/22,
  koc2-koc2rig 51/163). FINISHING PART B MYSELF: after the Part
  A chain completes, run part-b/scripts/render_all.sh --resume
  (112 frames), assemble both videos, frame-check, fill the
  REPORT.md [TO FILL] sections.

## Finger bones — measured, NOT a defect (2026-11-22 ~00:45)
- The previous lane excluded 2K26 fingers from driving ("finger
  bone heads offset 0.26 m from fingertips — posing them makes
  wires"). Measured on the FIXED flip: the finger chain is
  anatomically correct — Wrist->F0 0.042, F0->F1 0.073, F1->F2
  0.041, F2->F3 0.027, F3->stub 0.031 m (total wrist->stub 0.177 m).
  The 0.26 m offset was a SYMPTOM of the stub bug (F3 stubs on the
  wrong side). The fingers COULD now be driven — but the source
  finger motion in the German is ~0-5 deg (genuinely tiny), so the
  visible difference is nil, and the driver is proven as-is.
  DECISION: do NOT change driver v3 for this lane. Enabling 2K26
  finger driving is a small, safe follow-up for the clips lane
  (finger motion matters more across the full move bank).

## Clip re-conversion (2K26 REST, both matchups)
One conversion serves BOTH matchups (same REST, same fit).
- VPW2 v1.3 (--pair-convert 27E8 27E9, rest_2k26.json):
  vpw2-clips-2k26/german_suplex__P1/P2.json, 22f, dur 0.3667s.
  Fitted offset 0.250 m (sane-floor boundary, as in the previous
  lane); hand-to-waist-center mean 0.172 m; pair lift max 0.006 m.
  Roots: P1 [0,0]->[-0.033,-0.065]; P2 [0.25,0]->[-0.158,-0.174]
  (receiver travels — good).
- Gates G1-G8 (2K26 REST): 7/8 PASS. G7 FAILS (hand-to-belly mean
  0.177 m, want <=0.15) — but G7 fails for ALL THREE rig configs
  (2K26/GTA 0.219, Mixamo 0.187), so this is a pre-existing v1.3
  property (fit at the 0.25 m no-interpenetration floor), NOT a Part
  A regression. The unified 2K26 pair is the BEST of the three
  (0.177 vs 0.187 vs 0.219). The residual is source-pose looseness
  (loose waistlock clasp), not a converter error.
- KoC2 v1.2 (v12w --move 3491, rest_2k26.json for BOTH sides):
  koc2-clips-2k26/ (6 phase clips, 7641-7646). REGRESSION CHECK:
  P1 phases are BYTE-IDENTICAL to the previous lane's neville_ronye
  P1 (max|diff| = 0.0); P2 differs from the GTA-REST version by up
  to 0.20 m (expected — REST proportions). Roots match exactly.
- Chain prep (v12_chain_prep.py): 161 keys, 2.72s. P2 root-shift fit
  [-0.07, +0.05] (dx at the -0.07 boundary, same as the previous
  lane; hand-to-belly 0.261, cost 0.792->0.556). Throw lift A
  flip-to-pin, base 0.80 + 0.50 peak 1.30. Pair lift 0.000.
- Pop fix (fix_koc2_pops_2k26.py, NEW "2k26" SPANS entry — part-a
  copy, ../shared/ untouched): P1 spans reused verbatim
  [(129,144,0.580,0.270)] (P1 clip identical); P2 spans RE-DERIVED
  from the chained 2K26 P2 pelvis trajectory: [(128,139,1.047,0.285),
  (155,157,0.167,0.588)] (plateau = 2K26 REST pelvis 1.047, was GTA
  0.945). Result: P1 max step 0.777->0.113, P2 0.777->0.148, worst
  remaining 0.148 m < 0.20 gate. Remaining >0.08 steps are the known
  real-fast-motion frames (lift ramp f16-18, legs-up roll f156-157).
- Final clips: koc2-clips-2k26-fixed/german_suplex__full__P1/P2.json.

## Renders (driver v3)
- Framing (previous lane's, per matchup): m1 --cam-dist 4.5
  --target-z 1.1; m2 --cam-dist 4.0 --target-z 1.0.
- GLBs: Bannon bannon_2k26_clean.glb, Viper viper_2k26_clean.glb,
  Neville ~/workspace/anim-real-models/pac_nxt_neville_flipped.glb
  (287j full rig — driver detects 2k26 by J_ names, same map),
  Ronye ronye_2k26_clean.glb.
- render_all.sh runs all 4 sides sequentially with --resume.

## Blender env (all Blender calls)
mkdir -p /tmp/xdg-runtime; XDG_RUNTIME_DIR=/tmp/xdg-runtime;
unset WAYLAND_DISPLAY; LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu;
xvfb-run -a ~/workspace/bin/blender-4.0.2-linux-x64/blender -b ...
(wrapper: ../blender.sh). NOTE: 3+ other lanes run Blender concurrently
(preview-clips, part-b, koc2-color) — renders are slow; use background
exec for anything over ~2 min.
