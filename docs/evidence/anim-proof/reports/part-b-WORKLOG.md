# WORKLOG — Part B: German Suplex on the SOURCE GAMES' NATIVE RIGS
(lane 7b734d6d, started 2026-11-21 ~17:00)

Task: TWO SBS videos (VPW2 German left, KoC2 German right, 2.72s,
freeze-pad, same format as lane eec9cdbe):
  (3) Bannon German suplexes Viper, on the VPW2 NATIVE RIG.
  (4) Neville (PAC, retro NXT) German suplexes Ronye, on the KoC2
      NATIVE RIG.
Workdir: ~/workspace/anim-perfect-rigs/part-b/ (shared/ is READ-ONLY:
all scripts copied into part-b/scripts/ before any modification;
PYTHONDONTWRITEBYTECODE=1 so no __pycache__ lands in shared/).

## DESIGN DECISIONS (measured, not assumed)

### D1 — Native rig joint positions come from the SOURCE MODELS, not rest_bannon
The task allows both ("derive from the clip RESTs ... or from the
source models' joint positions mapped anatomically"). The Bannon REST
(1.67 m head, pelvis 0.90) does NOT fit the models:
  Mixamo (Bannon/Viper): pelvis 1.085 (+18.5 cm vs Bannon REST),
    leg 0.959 (+14%), arm 0.468 (-36%), torso 0.520 (-34%).
  2K26 (Neville): pelvis 1.047, leg 0.921, arm 0.563, torso 0.697.
  GTA (Ronye): pelvis 0.945, leg 0.820, arm 0.533, torso 0.667.
A vertex rotating about a pivot offset by delta errs by up to
2*delta*sin(theta/2) — an 18 cm pelvis offset means up to 25 cm of
mesh error at a 90 deg bend: the mesh would visibly DETACH at every
joint, failing the task's own pose test ("no detached pieces").
So each native rig is built at its model's anatomical joint positions
(measured from the source GLB bone heads). The REST JSONs are then
built build_rest.py-style (Bannon REST *directions* = the stance pose
the converter FK needs as its zero, *lengths* measured from the native
rigs) — per-segment spine this time (fixes the previous lane's
"refinement owed": spine segments 1.36/0.61/1.15 -> 1.00).

### D2 — ONE rig STRUCTURE per video, instantiated per model where the skeletons differ
Video 3: Bannon + Viper share the Mixamo skeleton EXACTLY (identical
bone lengths) -> one VPW2 rig at Mixamo positions serves both exactly.
Video 4: Neville (2K26, 1.99 m) and Ronye (GTA, 1.84 m) differ by
15 cm in height, 10 cm in pelvis height, 7 cm in shin length. One
shared set of joint positions would leave 7-12 cm pivot offsets for
one model (up to ~17 cm mesh error at 90 deg bends) — visibly broken.
So the KoC2 native rig STRUCTURE (28 joints, KoC2 hierarchy incl.
clavicles) is instantiated per model: Neville's at 2K26 positions,
Ronye's at GTA positions; clips converted per character
(--rest/--rest2, exactly as the previous lane did for neville_ronye).
This deviates from the literal "one rig / one REST for video 4's pair"
in the task text, in favor of the task's own verification criteria
(no detached pieces, true proportions). Flagged in the final report.

### D3 — Native rig structure (bones = converter hierarchy segments)
VPW2 (26 joints): Hips(pelvis->spineLow) Spine Spine1 Spine2 Neck
Head(head->head_top extension, the driver needs a Head bone),
Shoulder_L/R(chest->shL), Arm, ForeArm, Hand, Finger(haL->fiL, ONE
bone per hand — all 5 fingers move as a unit, source curl is 0-5 deg),
Hip_L/R(pelvis->hipL connector, undriven), UpLeg, Leg, Foot(ankL->ftL),
Toe(ftL->toL).
KoC2 (28 joints): same + Clavicle_L/R(chest->clavL, driven as the
generic Shoulder — clavL lies on the chest->shL line so the swing is
~exact) and Shoulder_L/R(clavL->shL, undriven, rigid with clavicle).
Driver changes (copy of v3): build_bone_map 'vpw2'/'koc2' (near-
identity), detect_kind by bare "Hips"+"Finger_L" (+ "Clavicle_L" ->
koc2), facing from the TOE bones (native Foot bones point DOWN, so
foot-based facing is degenerate), Finger_L/R posed 1:1 from
(haL->fiL), Foot/Toe posed 1:1 from (ankL->ftL)/(ftL->toL) (the v3
_toe_base logic assumes the Foot bone spans ankle->toe-base FORWARD,
wrong for the native ankle->sole Foot bone), per-kind BONE_SEGMENTS
for the ratio validation.

### D4 — Weight transfer = bone-map sum + renormalize (per the task)
No nearest-surface transfer. Per-mesh overrides replicate the previous
lane's 2K26 costume fixes (wristbands -> Hand only, kneepads -> Leg
only, underwear drops 'vector', orphans -> Hips). 2K26 fingers map to
the single native Finger bone (no offset-lever problem: the Finger
bone's head is AT haL, unlike the 2K26 F3 heads).

## 2026-11-21 ~17:00-17:15 — Setup + reading (DONE)
- Read REPORT.md + WORKLOG.md (lane eec9cdbe), driver v3, VPW2 v1.3,
  KoC2 v1.2 + wrapper + chain prep + pop fix, build_rest.py,
  assemble_sbs.py, flip_2k26.py, measure_rig.py, probe_rig.py,
  rig_measurements.json (Mixamo section; 2K26/GTA via probe).
- Existing RESTs (shared/): mixamo pelvis 1.085 / 2k26 1.0469 /
  gta 0.9453; spine segments (uniform scaling): mixamo
  0.121/0.140/0.072/0.153/0.145; 2k26 0.154/0.179/0.092/0.195/0.185;
  gta 0.149/0.173/0.089/0.188/0.178.
- Mixamo facts (rig_measurements.json): mesh centered at origin
  (bbox z -0.94..+0.94), faces +X, Left bones at -Y; ankle
  (LeftFoot head) z=-0.8188, sole z=-0.94 -> ankle->sole 0.121 m
  (NOT the 0.07 build_rest.py assumed — measure per model);
  wrist->middle-fingertip 0.158; toe-bone tail extends past the mesh
  (ankle->toe-tail 0.369, mesh toe tip ~0.256 from the ankle).

## 2026-11-21 ~17:15-17:35 — Environment + probe (DONE)
- Disk: workspace 112G logical (quota ~143G, ~31G headroom). All 4
  models present; VPW2 bank anim_27E8/27E9.npy present; KoC2 MVS
  file07641-7646.bin present; Blender 4.0.2 + libEGL + xvfb-run +
  ffmpeg + numpy 1.26.4 present.
- probe_native.py run on Bannon/Neville/Ronye (Viper skipped — same
  skeleton as Bannon, verified identical bone heads in the build):
  evidence/probe_{bannon,neville,ronye}.json.
- Neville (flipped 2K26): 287 bones, 14 meshes, 1.99m, eyes face -Y
  (foot-facing is -X — WRONG, confirms the WORKLOG: use eye-based
  facing for 2K26). J_Clavicle_L head (0.023,-0.062,1.532) is ABOVE
  the shoulder line, not on chest->shL — so the native clavL is the
  chest + 0.59*(shL-chest) midpoint (0.59 = the Bannon REST's
  clavicle fraction), not the J_Clavicle head. Finger F0 centroid
  only 0.026 from the wrist (2K26 hand bones are stubs); fingertip
  from the MESH (middle-finger verts' max extent): wrist->tip 0.237.
  H_Hip_L_OS1 / H_Kn_L_OS* bones sit on the WRONG side in the
  flipped GLB (they don't end in _L/_R so the flip didn't X-swap
  them) — but their VERTS are on the correct side, so name-based
  transfer mapping is still right. H_ bone parents checked:
  H_Hip/H_Kn/H_Knee_Upper/H_Quad_Jig -> UpLeg (parent J_Leg_L);
  H_Leg_Vol_* -> Hips (parent J_Hips); H_Lat_* -> Spine1 (parent
  J_Spine2); H_Pec_* -> Spine2 (parent J_Chest); H_Gut_Jig_* ->
  Spine (parent J_Spine1); H_Bicep/H_Delt/H_Ebw_Out -> Arm (parent
  J_Shoulder_L); H_Elbow_*_tw -> ForeArm; H_Knee_Lower -> Leg;
  H_Neck_*_1 -> Spine2, H_Neck_*_2 -> Head, H_Neck_tw/H_Trap_* ->
  Neck; Hair_* -> Head (all 112 hair groups); J_Eye/Jaw/Tongue/
  Teeth -> Head; 'vector' -> DROP (orphans -> Hips).
- Ronye (GTA): 98 bones, 6 meshes, 1.84m, eyes face -Y (foot-facing
  is garbage (0.5,0.866,0) — confirms eye-based for GTA). Spine:
  pelvis->Spine0 0.021, Spine0->Spine2 0.171, Spine2->Spine3 0.113,
  Spine3->Neck_1 0.249, Neck_1->Head 0.113 (total 0.666). RIGHT hand
  fingers genuinely shorter/curled in the source (wrist->tip L
  0.210 vs R 0.153) — real asymmetry, REST averages L/R (palm/
  finger 0.091). RB_* roll bones map to their limb (ArmRoll->Arm,
  ForeArmRoll->ForeArm, ThighRoll->UpLeg, Neck_1->Neck); MH_Elbow->
  Arm, MH_Knee->UpLeg; FB_*/FACIAL_* -> Head; IK_*/PH_*/SKEL_ROOT/
  SKEL_Spine_Root have NO weights (verified in the probe).
- Bannon (Mixamo): bone_10/11/12 (children of RightHand) and
  bone_17/18/19 (children of LeftHand) are the middle-finger
  continuation chains (Middle2/3 equivalents — the named Middle2/3
  bones have NO weights) -> Finger_R / Finger_L.

## 2026-11-21 ~17:35-17:50 — Native rig build (DONE)
- scripts/build_native_rigs.py: per model, import source GLB,
  compute native joints from source bone heads + mesh measurements
  (sole_z = mesh bbox min z; toe tip = farthest foot-weighted vert
  along the facing; fingertip = middle-finger verts' max extent /
  bone tail), build the native armature, transfer weights by bone
  map (sum + renormalize; FORCE overrides M_*_Wrist->Hand,
  M_*_kneepad->Leg; 'vector' dropped; orphans->Hips), re-parent
  meshes, delete the old armature, export GLB. FAILS loudly on any
  weighted-but-unmapped source bone (none occurred).
- NOTE: the first build exec was SIGTERM'd by the 180s tool timeout
  (tail -60 buffered all output) — but all 4 GLBs + joints JSONs
  had already been written before the kill. Lesson: long Blender
  jobs go via nohup + log file, never a piped exec.
- Outputs: rigs/{bannon,viper}_vpw2.glb, rigs/{neville,ronye}_
  koc2.glb + evidence/joints_*.json. Measured segments:
  - vpw2 (Mixamo): spine 0.088/0.103/0.118/0.133/0.077 (total
    0.520), thigh 0.4745, shin 0.4856, upperarm 0.2343, forearm
    0.2337, palm/finger 0.0789, sole 0.1212 (Bannon) / 0.0811
    (Viper — his mesh feet are genuinely smaller; same skeleton),
    toe 0.232/0.19, hip_hw 0.110, sh_hw 0.198. Viper's rig keeps
    his own foot joints (per-model accuracy; the REST uses
    Bannon's — the 4 cm sole difference is negligible for the
    toe bone, ~0.7 cm error at 10 deg bend).
  - koc2_2k26 (Neville): spine 0.065/0.135/0.135/0.226/0.135
    (total 0.697), thigh 0.4365, shin 0.4848, upperarm 0.282,
    forearm 0.281, palm/finger 0.1187 (mesh fingertip — the
    previous lane's 0.094 was bone-based), sole 0.0653, toe
    0.3055, hip_hw 0.107, sh_hw 0.163.
  - koc2_gta (Ronye): spine 0.021/0.171/0.113/0.249/0.113
    (total 0.666), thigh 0.4065, shin 0.413, upperarm 0.2742,
    forearm 0.2592, palm/finger 0.0907 (L/R avg), sole 0.0975,
    toe 0.2273, hip_hw 0.096, sh_hw 0.200.
  - Toe tips sit 3-5 cm ABOVE the sole on all models (the front
    of the shoe/boot) — correct, not an error.

## 2026-11-21 ~17:50-18:00 — Rig verification (DONE, with one script bug)
- scripts/verify_rigs.py: rest render (native vs source) + pose
  test (elbow 90 / knee 90 / spine 20 / shoulder 45 / finger 30 /
  toe 30) for all 4 models. 12 renders, all complete.
- REST RENDERS IDENTICAL for all 4 (eye-checked Bannon, Viper,
  Neville, Ronye native vs source PNGs — same pose, same
  proportions, same textures). Bone counts correct (26 VPW2 /
  28 KoC2), vertex groups native-only.
- POSE TEST: mesh follows cleanly on all 4 (elbow/knee/spine/
  shoulder bends, kneepads follow the shin, wristbands stay on
  the wrists — no blades, no explosions, no detached pieces).
- BUG in verify_rigs.py's pose test (NOT in the rigs): it set each
  pose bone's matrix ABSOLUTELY (from its rest matrix), ignoring
  the parent chain — so Finger_L/Toe_L (children of the posed
  ForeArm_L/Leg_L) stayed at their rest position while the hand/
  foot moved, stretching finger verts into thin wires (visible
  on Viper's pose render, both hands). The DRIVER poses
  parent-relatively (apply()'s C-formulation), so this cannot
  affect the renders — but the pose test is being re-run with
  parent-relative rotations (scripts/probe_weights.py) to prove
  it. Neville/Ronye pose renders show no wires (fingers small /
  hidden in sleeves/boots).
- "42 verts with weight-sum off 1.0" appears for EVERY model
  including the SOURCES — a systematic artifact of the check,
  not a transfer defect (same count on source and native).
  probe_weights.py identifies them (see below).

## 2026-11-21 ~18:00-18:10 — RESTs + driver (DONE)
- scripts/build_rest.py (part-b copy, rewritten): per-segment
  spine (5 measured lengths per rig, replacing the uniform
  spine_factor) + measured sole/toe/palm/finger. Outputs:
  rest_vpw2.json (pelvis 1.137, head 1.641, leg 1.081, arm
  0.626, torso 0.520), rest_koc2_2k26.json (pelvis 1.042, head
  1.721, leg 0.987, arm 0.800, torso 0.697), rest_koc2_gta.json
  (pelvis 0.972, head 1.622, leg 0.917, arm 0.715, torso 0.666).
- scripts/render_clip_blender_v3.py (part-b copy, extended):
  build_bone_map 'vpw2'/'koc2' (near-identity; koc2 Shoulder ->
  Clavicle_L/R), detect_kind by bare Hips+Finger_L (Clavicle_L
  -> koc2), toe-based facing, Finger_L/R posed 1:1 from
  (haL->fiL) with the per-finger loop skipped, Foot/Toe posed
  1:1 from (ankL->ftL)/(ftL->toL), per-kind validation segments
  (Foot vs (ank,ft), Toe vs (ft,to), Finger vs (ha,fi)), CHILD
  Hand->Finger, Finger_ prefix guard (4-part generics only),
  Finger_L/R in the apply order. Syntax-checked. Original
  mixamo/2k26/gta paths untouched (guarded by kind checks).

## 2026-11-21 ~18:10-18:25 — VPW2 clips (DONE, gates 7/8 both rigs)
- --pair-convert 27E8 27E9 with native RESTs:
  - vpw2-rig (rest_vpw2/rest_vpw2): fitted offset 0.250 m,
    hand-to-belly mean 0.197 m, pair lift max 0.013 m (vs the
    previous lane's 0.069 for Mixamo — the native REST grounds
    better).
  - koc2-rig (rest_koc2_2k26/rest_koc2_gta): fitted offset
    0.250 m, hand-to-belly mean 0.194 m, pair lift max 0.005 m
    (vs 0.042 for 2K/GTA).
- --verify G1-G8: BOTH rigs 7/8, only G7 fails (hand-to-belly
  0.197/0.194 vs the 0.15 bar — same as the previous lane's
  0.187/0.219; a clip property, the L palm is loose while the
  R palm is on the belly).

## 2026-11-21 ~18:25-18:45 — KoC2 clips (DONE, pop gate passes)
- Wrapper --move 3491 --name german_suplex per rig combo (64f
  phase1 + 55f phase2_hold + 41f phase3_release per side).
- CHAIN PREP BUG FOUND + FIXED (my part-b copy of
  v12_chain_prep.py): the flip detection used ABSOLUTE
  head-pelvis thresholds +/-0.55 m, calibrated to the Bannon
  REST torso (0.785 m). The VPW2 native torso is 0.50 m, so its
  lock-up hdiff (0.50) was already below +0.55 (flip_start
  misfired at f0) and its fully-inverted hdiff (-0.49) never
  reached -0.55 (flip_end never found) — the throw lift
  silently never applied and the whole flip phase pinned at
  the REST pelvis height (113-key plateau). Fix: thresholds
  RELATIVE to the rig's torso (0.70 x the lock-up head-pelvis
  height = max hdiff over f0-13), which reproduces the original
  behaviour exactly for the Bannon REST (0.70 x 0.785 = 0.55).
  After the fix: vpw2 flip window f14-24 (peak 1.52 m), koc2
  f14-25 (peak 1.31 m).
- Pop spans re-derived per rig (my part-b copy of
  fix_koc2_pops_v12.py, plateau = native REST pelvis):
  - vpw2: P1 (135,141,0.3110,0.3024), P2 (128,136,1.1373,0.3535)
  - koc2: P1 (131,143,0.3797,0.3137), P2 (128,138,0.9723,0.3241)
  The P2 plateau (f30-136/138) is the HOLD phase — the receiver
  IS held at constant height — so only the release transition
  is smoothed (as the previous lane did). The f155 legs-up-roll
  steps (0.10-0.18) are below the 0.20 gate: no f155 span.
- GATE: no pelvis step > 0.20 remains in any fixed clip (worst
  0.178 at koc2 P2 f155, real roll motion). Fixed clips in
  koc2-clips/{vpw2-rig,koc2-rig}-fixed/.

## Viper spike — ROOT CAUSE FOUND + FIXED (2026-11-21 ~23:20-00:15)

- Pose2 test (parent-relative posing): Bannon, Neville, Ronye
  CLEAN. Viper had thin dark spikes hanging from BOTH fists.
- diag_stray.py: 19 verts near Viper's left hand carry
  UpLeg_L 0.92-0.97 weights. The SOURCE Viper GLB has the exact
  same 19 verts (same positions, mixamorig:LeftUpLeg) — the stray
  weights are PRE-EXISTING in the source model, faithfully
  preserved by the transfer. Bannon has 14 similar verts but no
  wires.
- diag_topo.py + diag_src_topo.py: the source mesh itself FUSES
  the fingertips to the thigh at a ~19-vert contact patch (patch
  verts have edge-neighbours weighted to BOTH finger bones and
  thigh bones; Bannon's stray verts have ONLY thigh neighbours —
  his mesh does not fuse). When the forearm bends, the hand moves
  ~0.3 m from the thigh and the fused triangles stretch into
  wires. Forearm-only isolation render confirmed the mechanism
  (wire appears with ONLY ForeArm_L 90 deg).
- FIX v1 (fix_viper_fusion.py, vert_separate): 57 patch verts,
  51 split — wires PERSISTED. diag_stretch.py (pose ForeArm_L
  90 deg, triangle area ratio) showed 25 triangles ratio > 5
  (worst 97x): (a) the glTF exporter MERGED coincident split
  duplicates back into their originals, averaging weights
  (v501: Finger 0.5 + UpLeg 0.48); (b) vert_separate moves a face
  only when ALL its edges at the vertex are specified, so MIXED
  triangles (2 finger verts + 1 thigh vert) stayed thigh-side.
- FIX v2 (fix_viper_fusion_v2.py, from the clean pre-fusion
  GLB): face-level separation — for every MIXED face (both
  hand-side and leg-side verts by largest-weight group),
  duplicate each leg-side vertex FOR THAT FACE ONLY, jitter the
  duplicate 0.5 mm toward the hand side (prevents exporter
  merge), weight it Finger_L/R 1.0. 49 mixed faces, 70 duplicate
  verts, no triangles deleted (no holes). BUT the index-based
  weight assignment did not survive: all 70 duplicates came out
  weighted to 'neutral_bone' (the glTF fallback for unweighted
  verts) — diag_stretch still showed 22 bad triangles.
- FIX v2 weights (fix_viper_weights.py): reassigned all 70
  neutral_bone verts to Finger_L (29, y < 0) / Finger_R (41,
  y > 0) by Y sign (0 near-midline). VERIFIED by diag_stretch:
  25 -> 3 triangles ratio > 5, and the 3 remaining (ratio
  5.2-5.7) are NORMAL elbow-crease skin at the left elbow
  (Arm/ForeArm blends, ~0.05 m displacement) — not wires.
  Pose2 re-render (pose2_viper_fixed.png + zoom) eye-checked:
  NO wires on either hand, all six bends clean, rest render
  identical to pre-fix. Viper rig VERIFIED.
- Pre-fix GLB kept as rigs/viper_vpw2_prefusion.glb.
- NOTE for the record: the previous lane's real-model videos
  (original Mixamo rig) would show the same wires on Viper when
  his arms bend — this is a source-model defect, not a Part B
  regression. Part B's Viper is now cleaner than the source.

## Driver test render (2026-11-22 ~00:30, 3 frames VPW2 video 3)

- Driver works on the native VPW2 rig: kind detected vpw2 both
  characters, no L/R swap; toe-based facing fwd=(1.0,-0.02,0)
  (Mixamo faces +X); geometry lengths exact (Arm 0.234, ForeArm
  0.234, UpLeg 0.474, Leg 0.485, Foot 0.121 Bannon / 0.081
  Viper); IK clamps 0/88 attacker, 1/88 receiver; shared dz
  0.0000; RECV root channel present (--recv-offset ignored).
- Ratios: Shoulder 1.04, Head/Neck 1.00. Toe 1.92 (Bannon) /
  2.86 (Viper) is a glTF LEAF-LENGTH ARTIFACT, not a proportion
  error: glTF stores no bone lengths, and Blender's importer
  guesses leaf-bone length = parent-bone length (Toe <- Foot
  0.121 / 0.081; Finger <- Hand 0.0789, which happens to equal
  the true finger length, so its ratio is 1.00). The clip's
  ft->to is rigid at 0.232 (== the true Toe bone 0.2298) and the
  Toe/Finger posing is swing-only + head-positioned, so the
  guessed length never affects the render. Viper Foot 1.49 is
  REAL but expected + harmless: Viper's sole (0.081) is 4 cm
  shorter than Bannon's REST foot (0.121) — the D2 shared-REST
  consequence, noted at build time.
- Frames f_0001/f_0003 eye-checked: waistlock from behind at
  t=0 (Bannon black behind, arms around Viper white), lift
  starting at t=0.033, heads tucked per the clip, both grounded,
  true proportions, no mesh defects.
- All 8 clips verified: VPW2 22 keys / 0.367 s, KoC2 161 keys /
  2.717 s. Workspace 116 G logical (quota ~143 G, ~27 G
  headroom) — renders fit.

## Full renders (started 2026-11-22 ~00:36)

- scripts/render_all.sh: four sides sequential with --resume
  (re-runnable after a runtime restart). ~15 s/frame: VPW2
  sides ~6 min each, KoC2 sides ~40 min each, ~90 min total.

