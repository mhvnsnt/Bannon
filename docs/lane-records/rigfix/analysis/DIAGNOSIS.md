# RigFix — Diagnosis Notes (work in progress, 2026-11-20)

## Mars's complaint (2026-11-20 ~08:47, replying to the getup strip)
"The models and rigs, their body parts are so twisted around in the wrong
direction and so weird looking" — arms, legs, bodies twisted. He can't
explain exactly what's wrong; we must LOOK, find the cause, fix it the
industry-standard way for the WHOLE roster, and SHOW him the fix.

## Step 1 — Rest-pose renders (Blender 4.0.2, EEVEE, decompressed GLBs)
Sample: 6 in-game defaults spanning the rig families.
- BANNON_rigged.glb (UniRig 58-joint, main character) — CLEAN at rest.
  Front + profile renders viewed: arms hang naturally, fists inward, legs
  straight, no twist. before/BANNON_rigged_decomp_{front,side}.png
- VIPER.glb (58-joint, weight-transfer source) — CLEAN at rest. Same.
  before/VIPER_decomp_{front,side}.png
- cain_elias_attire01.glb (Tripo 50-joint Mixamo) — CLEAN at rest
  (re-rendered with animation cleared, 14:38). Standing straight, arms
  hang down in a relaxed A-pose, fists relaxed, legs straight, feet
  forward — no twist. The earlier boxing pose was the file's embedded
  CMU135_04_boxing clip playing at frame 1 in Blender, NOT the bind pose.
  MINOR FILE DEFECT (invisible in-game, do NOT fix): the RIGHT thumb's
  last two bones are misplaced — RightHandThumb2 tail and RightHandThumb3
  sit ~0.6–1.3 m from the hand (both 0.934 m long vs 0.034 m on the left
  thumb, whose chain is perfect). The mesh does not follow them (the hand
  renders normally) and the engine never drives finger bones, so this has
  zero visible effect — re-exporting a 58 MB GLB for an invisible finger
  bone is churn + risk. The bad thumb also skewed the skeleton-framed
  render (1.72 m X span pulled the camera off-center — his left arm is
  cut off at the frame edge; framing should exclude finger bones).
  before/cain_elias_attire01_decomp_front.png + _side.png (side view
  re-rendered 15:07 to /tmp, then copied in — first two attempts failed
  on transient "Disk quota exceeded" while saving; the /tmp run skipped
  the JSON dump and framed from the 19 mapped bones only, excluding the
  broken thumb — skeleton size (0.444, 0.141, 1.657), properly framed).
  SIDE VIEW CONFIRMED CLEAN: profile shows him standing straight, head
  forward (bandana, sunglasses, beard, long gray hair), tattooed arm
  hanging straight down, studded wristband, fingerless glove, hand
  relaxed with fingers down, legs straight, feet forward — no twist.
  Rest pose is clean from BOTH angles.
- titan_attire01.glb (52-joint, 2 skins) — CLEAN at rest. Big masked
  wrestler, blue/yellow TITAN singlet, arms hang naturally, fists inward,
  legs straight. before/titan_attire01_decomp_{front,side}.png
  PER-ARMATURE DUMP DONE 2026-11-20 15:12
  (before/titan_attire01_armatures.json): the file holds TWO T-pose
  armatures, NOT an A-pose + a T-pose. MixamoRig (52 bones, ~0.4 m
  miniature, Hips z=0.02) deforms NOTHING — dead weight. MixamoRig.001
  (52 bones, full scale, Hips z=0.04, arms 0.23 m) deforms Mesh_0
  (skin=0 joints = the .001 rig; mesh node is a child of MixamoRig.001).
  The MESH's stored vertices are A-pose while the skeleton's rest pose
  is T-pose — the skin's inverse bind matrices bridge them, so the
  render shows A-pose at rest and the skeleton is T-pose. BOTH rigs
  have straight T-pose arms, so Titan is a DEGENERATE-REST case for the
  pole fix (cross(restFwd_u, restFwd_f) ≈ 0 — the fallback, cross with
  local X, must cover him). ENGINE BIND RESOLVES CORRECTLY: scene
  roots are [52, 106] — MixamoRig (miniature) traverses FIRST
  (LeftArm at traversal #27), MixamoRig.001 LAST (LeftArm at #81), and
  the engine's bones dict is last-write-wins, so the retarget drives
  the CORRECT (deforming) rig. Fragile-by-luck — if the scene order
  were reversed Titan would freeze in A-pose — but it works, and the
  pole fix calibrates from the same bones dict, so it calibrates from
  the right rig too. Do NOT "clean up" the duplicate rig (re-export
  churn + risk for zero visible gain).
- WILDEBEEST_rigged.glb (22-joint rigid Numbered) — CLEAN at rest
  (re-rendered with skeleton framing 14:27). Low-poly No Mercy Rhino
  ("RHINO" singlet, black trunks, knee pads, lace-up boots, long hair),
  arms hang straight down, fists slightly forward, legs straight, feet
  forward, symmetric, no twist. Faces −Y in Blender space (like Pantera).
  Skeleton + mesh are BOTH ~1/10 scale (character 0.177 m tall, bones
  1–4 cm) but CONSISTENT with each other; the engine's fitScale
  normalizes this (bone-based hgt ≈ mesh height, no mismatch). NOT a
  defect in practice — do not touch the file.
  before/WILDEBEEST_rigged_decomp_{front,side}.png
- pantera_attire03.glb (53-joint + Tail1–4) — CLEAN at rest. Bind pose is
  a full T-POSE (arms straight out horizontal), symmetric, paws down,
  tail curving naturally. NOTE for the fix: a straight T-pose arm has a
  degenerate rest bend plane (cross(restFwd_u, restFwd_f) ≈ 0) — the
  pole fix MUST use the fallback (cross with local X) for T-pose models.
  before/pantera_attire03_decomp_{front,side}.png (both viewed, clean).
- Facing differs by family in bind pose: BANNON/VIPER/Titan face +X in
  Blender space; Pantera faces −Y; Cain faces ±Y. The engine already
  handles this per-model (yawOffset) — the retarget fix works in parent
  space from each model's own rest pose, so facing is not a factor.
- BLENDER ARTIFACT (not a repo defect): Blender 4.0's glTF importer adds
  a 2 m Icosphere (42 verts, no material, collection 'glTF_not_exported')
  to every import. The repo GLBs each contain exactly ONE mesh (verified
  by parsing the GLB JSON chunks). Do NOT "clean" the repo files.

## Bone-orientation analysis (from matrix_local — verified correct)
- Blender Bone.head/tail are NOT armature-space for these imports (they read
  as parent-relative offsets); pose-bone head/tail ARE the true positions.
  Dump script fixed to use pose bones.
- BANNON/VIPER rest frames are consistent and standard Mixamo-style:
  limb local +Y runs along the bone, local +X points FORWARD (the facing
  direction) on all four limbs, symmetric left/right. No roll inconsistency
  in the rest pose. The GLB bone orientations are FINE.
- Axis analysis across all 6 samples (from matrix_local, the reliable
  columns — see analysis below):
  - BANNON/VIPER: identical skeletons; L/R arm X axes 0.0° apart
    (perfectly symmetric roll), legs 2.3°. Clean.
  - CAIN: arms 7.6° apart, legs 13.5° — natural stance variation. Clean.
  - WILDEBEEST: arms 20.0° apart (largest A-pose asymmetry; rigid
    auto-rig built from part positions), legs 0.9°. Minor rest asymmetry,
    NOT the in-game twist (BANNON/VIPER are perfectly symmetric yet twist
    in-game — proving the twist comes from the engine).
  - PANTERA: T-pose; arm Y axes point opposite directions (correct for
    T-pose) and arm X axes are mirrored (left forward, right backward,
    170.7° apart). Render is symmetric and clean — this is a mirrored roll
    CONVENTION, not a defect. The pole fix is per-chain, so mirrored
    conventions are handled naturally (each chain calibrates from its own
    bones).
  - TITAN: has TWO armatures (104 bones dumped in the merged dump).
    RESOLVED 2026-11-20 15:12 by per-armature dump
    (before/titan_attire01_armatures.json): BOTH armatures are T-pose
    rigs with mirrored arm rolls like Pantera (left X forward, right X
    backward — a mirrored roll CONVENTION, not a defect). MixamoRig is
    a ~0.4 m miniature that deforms nothing; MixamoRig.001 is the
    full-scale deforming rig. The engine binds to the correct rig by
    scene traversal order (see the Titan entry above). The pole fix's
    degenerate fallback covers Titan's straight T-pose arms.

## Engine retarget — the prime suspect (from code reading)
BANNON_v150.html updateFighterModel() (~L17274) + _aimLocal() (~L17261):
- The engine's own comments admit it: "PROVEN — the raw models render
  perfect; it's this per-bone physics retarget that mangles them (reversed
  arms/twist)." GLB_NATIVE_POSE holds the clean bind pose while calm; the
  retarget runs during action states (attack/grab/hurt/down/getup/falling/
  dive) and locomotion. The getup strip Mars complained about is an ACTION
  state — retarget running.
- Mechanism: per-bone aim. Each mapped bone's localFwd (direction to first
  child bone) is aimed at the physics segment direction via _aimLocal,
  which builds a rotation from a direction pair + an UP AXIS chosen as the
  world axis least parallel to the target. The ROLL is therefore arbitrary
  (not the bone's rest roll) and can flip discontinuously when the target
  direction crosses an up-axis selection boundary. Each bone is aimed
  INDEPENDENTLY — the elbow/knee bend plane is unconstrained.
- The aim DIRECTION math is correct (verified by reading: _qw = _qd * _rlq
  maps rest-forward to target). The ROLL is the defect.
- Clip block (~L17440): clips apply as rest*clip (relative) or absolute
  (clipAbs). Known trap documented in-code: composing rest*clip on an
  absolute-convention capture applies the rest rotation twice (~169 deg on
  a Mixamo thigh folds the leg over the body). Secondary suspect.

## Reproduction (delegated, agent 30136f1d)
Headless-harness repro: boot game, BANNON vs VIPER, pose getup + Gore clip
+ guard, each with retarget ON vs OFF; dump per-bone quaternions + local X
axis in world space; measure roll error vs facing. Report + screenshots to
~/workspace/bannon-rigfix/repro/REPRO_REPORT.md.

REPLICA RESULTS ARRIVED 2026-11-20 ~14:50 (repro/replica_run1.log) —
HYPOTHESIS CONFIRMED WITH NUMBERS. The browser-harness run FAILED at
selectAndFight (browser closed, run2.log), so the agent built a standalone
replica (repro/retarget_replica.cjs: real GLB bone data + real `_aimLocal`
+ real pose joint positions) for the math proof. Measurements:
- GETUP (Mars's complaint pose): RightForeArm XvsFwd 127° (dRest +108.5°),
  RightHand 151° (dRest +124°), LeftForeArm 100° (dRest +77°), LeftHand
  112° (dRest +83°). Forearms/hands point BACKWARD.
- GUARD: forearms 120–131° (dRest +97 to +113°), hands 136–157° (dRest
  +107 to +130°). Fists point backward in guard.
- GORE contact: RightArm twist +41–43°, RightForeArm +31°, RightHand
  +25°, LeftShoulder −20°.
- SPINE: twist 0.0° in ALL poses — the spine path is fine (as analyzed).
- `_aimLocal` UNIT TEST: sweeping the target direction produces roll jumps
  up to 180° (live RightArm), 177° (downFwd/XZ), 90° (YZ). The up-axis
  flip is real and maximal.
- GORE PHASE SWEEP: up-axis flips mid-move (X→Z) causing ~14° jumps
  between adjacent phases (RightLeg, LeftForeArm).

FULL REPORT LANDED 2026-11-20 15:07 (repro/REPRO_REPORT.md, 20 KB) —
read it in full. Refinements beyond the numbers above:
- BEND PLANES ARE NOT THE PROBLEM. The physics skeleton's elbow/knee
  bends are anatomically correct in every pose, and the retargeted
  model's joint positions reproduce them (model bends match physics
  bends within a few degrees in all 12 checks). The bones point the
  right WAY; they are rotated around their own axes. The elbow points
  the right direction; the forearm is twisted ~100° around itself, so
  the fist/palm faces the wrong way. The defect is pure roll.
- Twist vs dRest: two different measures. Twist = rotation about the
  bone's own long axis; dRest = the X-axis direction change (what the
  eye sees). RightForeArm in guard: twist +0.4° but dRest +112.9° —
  the pure minimal swing from hanging-rest to guard carries the X axis
  backward; _aimLocal's arbitrary roll never corrects it. The pole fix
  supplies exactly that correction (rest pole → target pole).
- CLIP BLOCK EXONERATED for AKI clips: AKI_SPEAR_P1 (the Gore) has no
  bone tracks, so sampleBones returns null and the clip block never
  drives bones for it; getup/guard have no clip. The rest*clip vs
  clipAbs question stays open ONLY for clips WITH bone tracks
  (e.g. GEN_WALK_FWD via STATE_CLIP) — out of scope, separate small
  question.
- CLAMP NEVER BITES (pre-clamp aim max 136° limbs vs 170° limit) and
  the ARM LEASH doesn't fix it (removing it changes Gore numbers by
  only 2–5°). FEET ARE FINE (dRest −22° to +3°; their large XvsFwd is
  a rest-offset artifact, not twist).
- RIGHT SIDE IS WORSE THAN LEFT, consistently (guard RightForeArm
  +112.9° vs Left +97.0°; Gore RightArm twist +41.2° vs LeftArm −6.2°;
  unit test RightArm flips 180°, LeftArm 0° on the same sweep).
  Mirrored rest orientations put the sides at different offsets from
  their aim frames. THE FIX MUST BE VERIFIED PER-SIDE, not assumed
  symmetric.
- HEAD INHERITS THE NECK'S TWIST: Head has no child bone → never aimed
  → holds rest; its Gore XvsFwd 60.1° comes entirely from the Neck
  aim (chest→head swing — head turning into the lunge, mostly
  intended; twist only −8°). Any neck fix fixes the head.
- VIPER IS IDENTICAL TO BANNON (same rig, every replica number matches
  exactly). The bug hits the whole Mixamo-rigged roster identically.
- MODEL FRONT IS +X, NOT −X: the engine comment claiming canon rigs
  author front on −X and need a +π yaw offset is WRONG for
  BANNON/VIPER (rest renders show the face pointing +X in Blender and
  glTF space). rotation.y = facing with no offset is correct for them.
  (Whether other rig families need yawOffset is separate.)
- LABEL CORRECTION: the step-1 "front"/"side" render labels are
  SWAPPED for BANNON/VIPER — `..._front.png` (camera from −Y) shows
  the side profile; `..._side.png` (camera from +X) shows the face
  head-on. The renders themselves are fine; the names are wrong.
- LIVE HARNESS COULD NOT RUN: OOM-killed twice (machine oversubscribed
  — load 18–62, 4+ concurrent Chromiums from other lanes, ~2.8 GB RAM
  free). The harness script is ready (rigfix_repro.cjs, syntax-checked,
  match-start retry, 300 s GLB wait, long settles) — it needs a QUIET
  machine, not a code fix. Live cross-validation of the replica is
  outstanding; the replica is validated instead by verbatim ports of
  the engine functions + the Blender bone-dump cross-check on rest axes
  (LeftForeArm rest 23.2° vs Blender 23°).
- RENDERS (repro/render_{rest,getup,gore45,guard}_34.png +
  render_guard_front.png, regenerated 15:47–15:53 from the corrected
  run-3 quaternions): Blender renders of the real BANNON GLB with the
  replica's converged quaternions applied — the twist as the engine
  computes it. POSE-TRANSFER VERIFIED bone-by-bone
  (verify_replica_poses.py): Blender world-space X-vs-facing vs the
  replica's XvsFwd, max difference rest 0.0°, getup 0.0°, Gore 0.1°,
  guard 0.1° (all 19 bones × 4 poses) — the renders show the
  replica's poses EXACTLY. VIEWED BY ME: rest is clean (arms hang
  naturally, fists inward); guard reads as a guard stance but the
  fists' palms face outward/backward instead of inward toward the
  face; getup reads as a rising fighter with the fists wrong-way-round;
  Gore shows the right arm dangling with the elbow cocked outward
  instead of driving with the lunge (RightArm twist +41°). THE
  CLEAREST IMAGE is render_guard_front.png (true front): both fists
  face INWARD TOWARD EACH OTHER instead of forward, elbows flared out
  sideways like chicken wings, wrists turned the wrong way — a
  wrestler's guard should have elbows tucked and fists forward. Legs
  read clean in every pose, matching the numbers. HONEST CAVEAT: the
  twist is subtler in the 3/4 views than in the front view — the
  numbers are the strong proof, and the decisive visual proof will be
  BEFORE/AFTER pairs of the same pose once the fix lands.
- AIM-FUNCTION SPLIT (correction, landed in run 3): Spine1/Spine2/Neck
  use setFromUnitVectors (swing-only, engine L17384), NOT _aimLocal;
  the first replica run applied _aimLocal to all bones. Fixing the
  split changed only 13 of 76 bone-pose values by >0.05°, max 1.7°
  XvsFwd (Spine2, Gore) — ALL LIMB NUMBERS IDENTICAL. Verdict
  unaffected. The Spine bone itself (pelvis→spineMid) IS classed as a
  limb and uses _aimLocal, but its twist is still ~0° (−0.3°) because
  its aim stays near-vertical.
- HISTORICAL NOTE (from engine comments, L17251 + L17347): `_aimLocal`
  was itself introduced to fix a roll defect — the OLD
  setFromUnitVectors aim had "ambiguous roll for a near-horizontal
  guard arm (that is the arm-reversal)". The replica shows _aimLocal
  traded it for a DIFFERENT roll defect (97–130° in guard). The roll
  was never actually fixed; it changed shape. (This is why the pole
  fix is the right answer: neither bare aim helper constrains roll —
  only the bend-plane pole does.)
- VIPER vs BANNON: 1363/1363 replica values match EXACTLY.
- Measured at commit 2bf2c80e (muse/web-upgrade tip). The clone's
  working tree also carries uncommitted playability-lane changes (639
  added lines in a build-info block + a parts block) — verified by
  diff to touch nothing in the retarget, the bone map, the pose
  tables, the GLB, or the Gore clip. The repro task did NOT modify the
  repo.

## Fix direction (CONFIRMED by repro)
Industry-standard: TWO-BONE IK with pole targets for limbs (the physics
skeleton already supplies shoulder/elbow/wrist and hip/knee/ankle positions;
the elbow/knee position DEFINES the bend plane, so roll is correct by
construction — no arbitrary up axis). SCOPE (from the repro numbers): the
pole covers ALL limb bones — shoulder, upper, fore, hand, thigh, shin,
foot — NOT just upper + fore (hands are the worst offenders). Spine/neck/
head KEEP setFromUnitVectors (repro shows spine twist = 0.0° — already
swing-only). Implemented as surgical in-place edits in BANNON_v150.html
+ BANNON_v150.src.html (same code, mirrored), so it covers the WHOLE roster
at once (all models share the retarget path). Full design:
analysis/FIX_DESIGN.md. Per-model GLB surgery is NOT the fix.
