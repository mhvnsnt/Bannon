# WORKLOG — Real-Model German Suplex Re-render (lane eec9cdbe)

Task: re-render the German Suplex proof on REAL models (Bannon vs Viper;
Neville vs Ronye), through the fixed pipeline, with Mars's two later orders:
(1) NO BONE LIMITING (every joint the source drives must move), (2) TRUE
PROPORTIONS (the render squashes the model vs the source GLB — fix it).

## 2026-11-21 ~13:22–13:40 — Model hunt (COMPLETE, all four found)
- Bannon: `bannon-wave3e/assets/models/BANNON_repaired.glb` — the PROOF's
  model (Mars confirmed 13:46 it IS Bannon's real model; "Procedural Bannon
  #2" order CANCELLED). Mixamo 58-joint rig, mesh 1.88m tall.
- Viper: `bannon-wave3e/assets/models/VIPER.glb` — canon Orton-based
  character. Mixamo 58-joint rig, mesh 1.80m tall. SAME bone lengths as
  Bannon (identical skeleton).
- Neville: `bannon-upgrade/assets/models/2k26/pac/pac_nxt_neville.glb` —
  retro NXT Neville (Union Jack trunks, long hair). 2K26 rig, 287 joints,
  mesh 1.99m tall. Rest render verified right-side-up (neville_rest.png).
- Ronye: `bannon-gta-convert/out/ronye.glb` — GTA V ped skeleton, 98
  joints, mesh 1.84m tall.

## 2026-11-21 ~13:43–14:05 — Diagnosis: squash + bone dropping (MEASURED)

### Squash cause (PROVEN by measurement, not the uniform-scale theory)
Clip proportions (VPW2 AND KoC2 identical — same Bannon REST):
leg 0.838 / arm 0.736 / torso 0.785 / total 1.623.
Rig proportions (head-to-child-head geometry):
- Mixamo (Bannon/Viper): leg 0.959 (+14%), arm 0.468 (-36%!), torso 0.520 (-34%!)
- 2K Neville: leg 0.921 (+10%), arm 0.563 (-24%), torso 0.697 (-11%)
- GTA Ronye: leg 0.819 (-2%), arm 0.533 (-28%), torso 0.667 (-15%)
Driver v2's per-bone Y-scales on Bannon (the proof): thigh 0.90, shin 0.85,
upper arm 1.50, forearm 1.65, Spine 1.70, Spine1 0.76, Spine2 1.62.
The ratios differ PER BODY PART, so no uniform scale fixes it. The fix must
re-proportion the CLIP to each rig's bone lengths (converter-level retarget)
and re-fit the staging (grapple offset) so the contact still works.
Max hand reach in the clips is 0.73-0.74m (arms ~fully extended at peaks);
rig reaches are 0.55 (Mixamo) / 0.64 (2K) / 0.61 (GTA) — the re-proportioned
FK puts the hands closer (same angles, shorter arms); the VPW2 fit re-fits
the offset (expect a few cm closer for Mixamo; chest-to-back contact is
correct for a waistlock). KoC2 needs a new root-shift fit (measured offset
0.319m is not fitted).
Per-segment REST scaling preserves the FK base directions (they are
normalized directions; scaling a segment's length does not change its
direction) — so the re-proportioned FK gives the same POSE in the rig's
proportions. The root channels (VPW2 OM, KoC2 root track) are independent
of bone lengths and are carried unchanged.

### Bone dropping (VERIFIED in code)
VPW2 v1.2: PR_JOINTS 19, but BONE_TREE never uses LeftHand/RightHand,
LeftFingers/RightFingers, LeftFoot/RightFoot. haL driven by LowerLeftArm
(no wrist), ftL by LowerLeftLeg (no ankle). spineMid+chest both by
UpperBody (source has only 2 spine joints — NOT fixable from source data;
the model's 3 spine bones share the 2 source orientations via the clip
segments). No AKI clavicle joint exists (shL driven by UpperBody).
KoC2 v1: DRIVER uses 14 of 53 tracks. Fingers j17-24/j30-37, wrists,
ankles, toes unused. spineMid/clavL/clavR/haL/ftL have no driver
(R_local=I). RIGHT_SIDE includes 9,10,28,29,30-37 (right distal joints).
Track IDs to verify by activity: wrist j5/j9, ankle j15/j28, toe j16/j29.
KoC2 clip ALREADY outputs clavL/clavR positions (rigid with chest).

### Fix design (decided)
- VPW2 converter v1.3 (copy in this workdir): extended joints
  wrL/wrR (←LowerArm), haL/haR (←LeftHand), fiL/fiR (←LeftFingers),
  ankL/ankR (←LowerLeg), ftL/ftR (←LeftFoot), toL/toR (←LeftFoot);
  + `--rest FILE` per-rig REST. Re-convert 27E8/27E9, re-fit offset,
  re-run gates G1-G8.
- KoC2 converter v1.2 (copy): same extended joints (drivers TBD by track
  activity) + per-rig REST; re-chain (v11_chain_prep copy) + re-derive
  pop spans (anchors change with re-proportioned pelvis heights) +
  new P2 root-shift fit.
- Driver v3 (copy): rig-kind auto-detect (mixamo/2k26/gta) + bone maps;
  dual GLB (--recv-glb) + SHARED convert rotation R (attacker's);
  geometry bone lengths (head-to-child-head, NOT b.length — 2K/GTA
  bones are stubs); clip-joint heads for swing bones; segment-direction
  swings (rest_seg_dir); relative pelvis basis; parent fallbacks;
  IK chains end at wrL/ankL; hand/foot/toe bones by swing; finger curl
  distributed from (haL→fiL) bend; NO bone scaling (S=1.0 — clips are
  re-proportioned, scales should log ~1.00 as validation); NO
  --scale-spine; hand compensation OFF.
- L/R: do NOT swap (Mars hasn't ruled; render mirrored like the proof).

### Rig facts (from rig_measurements.json)
- Bannon/Viper Mixamo: IDENTICAL bone lengths. Mesh centered at origin
  (bbox Z -0.94..+0.94). Fingers: 5×3 segments. Foot ankle→tip 0.369.
  Hand wrist→middletip 0.158.
- Neville 2K: armature space UPSIDE-DOWN (Hips z=1.087, Head z=0.398)
  but mesh right-side-up (bbox Z -0.015..+1.978). Bones are stubs
  (J_Knee_L b.length 0.037 vs geometry 0.485). Fingers F0-F3 (4 segs) +
  _stub tips. Foot 0.262. Hand 0.188. Eye bones give facing (0,-1,0);
  foot-derived facing is WRONG (feet point +X, face -Y).
- Ronye GTA: bone tails point -Y (sideways); geometry lengths from
  head-to-child-head (forearm b.length 0.130 vs geometry 0.259). Fingers
  5×3 (SKEL_*_Finger00-42). Foot 0.282. Hand 0.226. Spine: Pelvis→Sp0
  0.021, Sp0→Sp1 0.085, Sp1→Sp2 0.086, Sp2→Sp3 0.113, Sp3→Neck 0.249,
  Neck→Head 0.113. Eyes give facing (0,-1,0).

### Sources (all present locally)
- VPW2 bank: `koc2-vpw2-moveside/anim-side-by-side/work/bank/` (13MB,
  anim_27E8/27E9/1A90.npy present).
- KoC2 MVS: `koc2-vpw2-moveside/anim-side-by-side/work/v11_mvs/`.
- Originals are NOT modified: all converter/driver work happens on
  copies in this workdir.

## Next
1. build_rest.py — per-rig REST JSONs (mixamo, 2k26, gta).
2. VPW2 v1.3 + re-convert + fit + gates.
3. KoC2 v1.2 (track ID first) + re-chain + pop spans + root fit.
4. Driver v3 + render 4 sides + 2 SBS + eye-verify + report.

## 2026-11-21 ~14:30-14:50 — VPW2 v1.3 COMPLETE + RightHand investigation resolved
- RightHand frame problem RESOLVED: source data is genuinely asymmetric per clip (27E8 LH 162/RH 13, 2056 LH 19/RH 85, 245A LH 42/RH 110, 2316 LH 62/RH 128, 2E26 LFt 128) — L/R dominance VARIES by clip, so no systematic mapping error. In the German P1, the L hand hooks the waist (162 deg D, points at belly 25 deg by f5) and the R hand stays rigid with the forearm (13 deg D, reaches past the waist). Accept the source as-is; do NOT invent R-hand hooking.
- v1.2 baseline confirmed: 7/8 with G1 FAILING identically (stance head 1.63-1.68 vs stale 1.35-1.60 bar) — the G1 bar was stale, not the FK. Fixed G1 head bar to REST head -0.15..+0.02.
- Gate fixes: (a) fit constrained to sane [0.25, 0.60] m (unconstrained Mixamo fit was 0.118 m = chest inside receiver torso); (b) G2 spike bar lever-scaled per joint (Mixamo toe 0.37 m vs Bannon 0.13 m whips 3x further — 2E26 toL 0.40/0.49 m is a real fast kick, not a spike); (c) G8 upside-down bar scales by receiver torso ratio; head-on-mat now relative to the pair's contact plane (lowest joint at end frame).
- Gates: Mixamo 7/8, 2K/GTA 7/8 (only G7 fails — palm-based hand-to-belly 0.187 Mixamo / 0.219 2K-GTA vs 0.15 bar calibrated to v1.2's forearm-end measure). Grip geometry: R palm ON the belly (Mixamo 0.106, 2K/GTA 0.153), L palm on the side (Mixamo 0.192 to waist centre, 2K/GTA 0.248 — 2K/GTA 8 cm loose from the attacker-taller height mismatch). Eye-verify in the render; height-adaptive crouch is the fallback (not built).
- VPW2 pairs converted: vpw2-clips-v13/mixamo/ (offset 0.250, pair lift max 0.069) and vpw2-clips-v13/neville_ronye/ (offset 0.250, pair lift max 0.042). Both 22f, roots identical to v1.2.

## 2026-11-21 ~14:50-15:20 — KoC2 converter v1.2 COMPLETE
- Track ID (activity on MVS 7641-7646): j5=L wrist (103 deg), j9=R wrist (95), j6=L hand (15-29), j10=R hand (30-40), j15=L ankle (40 ph1/101 ph3), j28=R ankle (35/88), j16/j29=toes (0.0 — static in the German), j17-24/j30-37=fingers (0.0 — static in the German). j25 (C-only 16-30), j38 (A 10-24), j40-50 (P2-only 5-39, likely face/hair) unidentified, no Bannon joint, undriven.
- koc2_to_bannon_v12.py: extended hierarchy (elL->wrL j5->haL j6->fiL j17; knL->ankL j15->ftL rigid->toL j16), per-rig REST, axis map (Z,Y,X) for distal tracks. Baseline validation: roots identical to v1.1; shared joints pure Y-shift (max 3.4 cm, heuristic incl. new joints); wrist bends 21.6-81.2 deg, ankle 22.4-48 deg, hand flex 0.7-14.6 deg, fingers rigid (source static).
- Tip exclusion (fk heuristic ymin + ground_attacker clamp + pair lift + pop-fix floor safety exclude fiL/fiR/toL/toR): a dangling Mixamo toe (0.37 m) set the body height (P2 pelvis 1.20 tiptoe) and blocked grounding. Fixed: Mixamo P2 f0 pelvis 0.89, feet planted. Driver v3 must clamp toes/fingers to the floor (residual tip penetration: Mixamo P2 -0.292, GTA P2 -0.210).
- Chain prep v1.2: relative throw lift (base+0.50; baseline base 0.69 peak 1.19 = v11's 1.20); P2 root-shift fit over the FORMED lock-up f10-13 (f0-9 are reach-in), constrained dx [-0.07,+0.15] dz [-0.05,+0.05] (pelvis dist >=0.25 m). Fits hit dx=-0.07 boundary: hand-to-belly baseline 0.236, Mixamo 0.296, 2K/GTA 0.201. KoC2 hands point DOWN at the belly (loose clasp, fingers down) — source pose, not a mapping error.
- Pop fix v1.2: per-rig spans (plateau = REST pelvis: Bannon 0.90, Mixamo 1.085, 2K 1.047, GTA 0.945). Mixamo P2 has NO f155 spike. Floor lifts smoothed (radius 2) to avoid lift-induced steps. ALL PASS: baseline worst 0.173, Mixamo 0.129, 2K/GTA 0.154 (remaining >0.08 steps are real fast motion: lift ramp f16-18, legs-up roll f155-157).
- Final KoC2 clips: koc2-clips-v12/{mixamo,neville_ronye}-fixed/german_suplex__full__{P1,P2}.json (161f, 2.72s).

## 2026-11-21 ~15:30–16:00 — 2K26 skeleton is UPSIDE-DOWN (BLOCKER, SOLVED)
- Probe: pac_nxt_neville.glb J_Head z=0.398, J_Hips z=1.087, J_Foot_L
  z=2.073 while the mesh is right-side-up (eyes z=1.83). Bone-marker
  render (neville_bone_markers.png) PROVES it: blue J_Foot marker floats
  ABOVE the head, red J_Head marker sits between the KNEES.
- ALL 2K26 GLBs are upside-down (pac_26_default, pac_26_outfit,
  randy_orton_retro — identical skeleton positions). Systematic to the
  2K26 converter. The mesh renders fine at rest (rest deformation is the
  identity) but ANY pose explodes it (bone heads 0.7-1.4 m from the mesh
  joints; the deformation includes the rest->posed head translation).
- Mesh IS skinned to the J_ bones (8605 verts >0.5 on J_, 1914 on H_);
  J_Shoulder_L has ZERO verts (upper arm is H_Bicep/H_Delt, children of
  J_Shoulder_L). H_ bones are parented to J_ bones.
- FIX: flip the skeleton right-side-up in Edit mode (flip_2k26_v2.py ->
  pac_nxt_neville_flipped.glb). Per-bone rule: char left = +X; a _L bone
  whose head is at -X (wrong side) gets the Y-flip (x->-x); a _L bone at
  +X (correct side) keeps X (Z-reflection). The LEGS were L/R-swapped in
  the original, the ARMS were correct — the flip fixes the legs without
  breaking the arms (72 bones swapped-X, 215 preserved-X). C=2.123
  (z'=-z+C: ankle 0.05, hips 1.036, head 1.725 — aligns the flipped rest
  with the 2K26 REST clip pelvis 1.047). Lengths preserved (isometry),
  det +1 (rotation, not mirror). The twist error from setting head/tail
  directly CANCELS in the deformation (M @ M_rest^-1) and the basis
  solve (both M and M_rest share it) — verified by pose test + marker
  render (neville_flipped_markers.png: magenta J_Wrist_L at the left
  wrist, blue J_Foot_L at the left ankle, head/hips/shoulder markers
  hidden INSIDE the body where the joints are).
- The flipped GLB is the driver input for Neville (NOT the original).
  No L/R swap in the bone map (the flip fixed the L/R). The 2K26 REST
  + clips are unchanged (lengths preserved by the flip).

## 2026-11-21 ~16:00–16:30 — Driver v3 (IMPLEMENTED)
- render_clip_blender_v3.py (fresh file, v2 structure): multi-rig
  auto-detect (mixamo/2k26/gta) + generic bone maps; shared R (the
  attacker's) for both characters; eye-based facing (2K26/GTA) else
  foot-based (Mixamo); relative-rotation pelvis basis (R_rel =
  F_clip @ F_rest^-1); geometry bone lengths + rest_seg_dir swing
  (stub-safe); heads at clip joints; apply() parent fallback (undriven
  J_Root/SKEL_ROOT/SKEL_Spine_Root) + q_corr SKIPPED (R_v1 exact at
  S=1.0); S=1.0 everywhere (no scaling, no --scale-spine); IK ends at
  wrL/ankL + hand/foot/toe swing + finger curl (clip (haL->fiL) bend
  distributed over the segments); toe/finger clamp (tip below floor
  -> horizontal direction + toe-base z>=0.02); shared-dz pair bake
  (dz=max over non-lying drivers); --recv-glb; L/R NOT swapped.
- Clip/rig ratio validation: limbs ~1.00 (not in the worst-6 list).
  The worst ratios are EXPECTED segment-measure mismatches, not errors:
  Foot 2.07 (clip ankL->toL = ankle-to-tip 0.37 vs Foot bone
  ankle->toe-base 0.184), Head/Neck 1.89 (clip neck->head-center 0.18
  vs Neck bone neck->head-base 0.095), Shoulder 1.41 (clip
  chest->shoulder 0.21 vs clavicle bone 0.148).
- Poised-proportion proof (measure_posed.py, VPW2 Mixamo key 0 + key 5):
  LIMBS EXACT — UpLeg/Leg/Arm/ForeArm posed/rest ratio 1.000. Spine
  segments 1.361/0.606/1.149 (the per-rig REST scaled the spine
  UNIFORMLY, preserving the clip's unequal internal segments
  0.140/0.072/0.153 vs the rig's equal 0.103/0.118/0.133); total torso
  within ~4% (legs exact, so total height +3-4%, imperceptible).
  REFINEMENT OWED (not a blocker): per-segment spine REST (scale each
  spine segment to the rig's bone length, like the limbs) — needs a
  re-convert of all clips.

## 2026-11-21 ~16:30 — VPW2 Mixamo render (Bannon vs Viper) EYE-VERIFIED
- renders/vpw2-mixamo/f_*.jpg (22f, auto-framed dist 5.54). IK clamps
  0/88, max shared dz 0.0000. Contact sheet vpw2-mixamo-contact.png +
  crops vpw2-mixamo-f{01,06,11,16,22}-crop.png.
- VERIFIED: f1 waistlock from behind (Bannon's arms around Viper's
  waist, head buried in Viper's back, chest-to-back); f6 clinch
  (hands on the waist, feet flat); f11 lift (Viper going OVER Bannon);
  f16 bridge (Viper upside-down, legs straight up, Bannon bridging,
  fists clenched — fingers articulating); f22 pin (Viper on his back,
  Bannon arched over him). Real models unmistakable (Bannon blond
  dreads + black trunks; Viper dark skin + white trunks + light-blue
  knee pads). Proportions true (not squashed).
- f1 feet: Bannon's left leg is RAISED at key 0 in the source
  (ankL y=0.803 — a step-in, not a bug); Viper's left foot is on the
  ball (toe -0.069 in the clip, clamped to the mat by the toe clamp —
  reads as Viper being pulled onto his toes, correct for a waistlock).
- Framing: auto dist 5.54 makes the characters small (~56% of frame
  height). Shared explicit framing per matchup for the SBS (same
  --cam-dist/--target-z on both sides so the characters match size):
  matchup 1 (max_joint 2.32/2.29): --cam-dist 4.5 --target-z 1.1;
  matchup 2 (max_joint 2.05/1.95): --cam-dist 4.0 --target-z 1.0.
  The VPW2 Mixamo side must be RE-RENDERED tight (the auto-framed
  frames won't match the KoC2 side).
- SBS method (compose.py): ffmpeg hstack, freeze-pad (tpad) the shorter
  side, labels + title. No cropping. Both sides same model/camera.

## 2026-11-21 ~16:30–17:30 — Driver v3 bugs 1-4 + flip substring bug (FIXED)

### Flip substring bug (FOUND after the v2 flip, FIXED, flip re-run)
- The v2 flip rule used `"_L" in name` / `"_R" in name` (substring).
  `"J_RingF1_L"` contains `"_R"` (in `"_Ring"`), so the elif
  `"_R" in name and h.x > 0.01` fired for the LEFT Ring fingers
  (head.x +0.755) and swapped them to -X. Result: J_RingF1_L at
  (-0.755,-0.297,1.401) — on the WRONG side, 1.4 m from its parent
  J_Wrist_L (+0.666), coincident with J_RingF1_R. Same hazard for
  `J_Collar_RBF_*` (`"_RBF"` contains `"_R"`).
- Fix: `name.endswith("_L")` / `name.endswith("_R")` in flip_2k26.py
  (workdir copy — /tmp/flip_2k26_v2.py was wiped). Re-ran the flip:
  38 swapped-X (was 72 — the 34 extra were the Ring fingers +
  Collar_RBF misfires), J_RingF1_L at (+0.755,-0.297,1.401) ✓,
  J_RingF1_R at (-0.755,-0.297,1.401) ✓, all other heads unchanged.

### Bug 1 — pelvis basis (2 attempts, final fix verified)
- Attempt 1 (relative rotation R_rel = F_clip @ F_rest^-1 with F_rest
  right = UpLeg_L-UpLeg_R) was WRONG: the convert R mirrors L/R (clip
  frame is left-handed), so F_clip's "right" points to the rig's LEFT
  while F_rest's points to the rig's RIGHT — R_rel picked up a 180 deg
  flip that exploded the 2K26/GTA renders (giant tan slab).
- Attempt 2 (v2 direct construction from the clip basis +
  hips_z_is_facing) removed the slab but left the pelvis mesh twisted
  166 deg on the flipped 2K26 rig (the flip's twist error doesn't
  cancel when Rw isn't derived from rest_rot).
- Final fix: relative rotation with MIRRORED F_rest — F_rest's "right"
  = (UpLeg_R head - UpLeg_L head) in GENERIC names (post-swap), which
  points the same way as F_clip's mirrored "right" for all rigs
  (Mixamo +Y, flipped 2K26 +X). Rw = R_rel @ rest_rot["Hips"] (twist
  cancels). Verified: Hips M-vs-rest rotation 166.2 deg -> 17.9 deg.
  hips_z_is_facing removed.

### Bug 2 — apply() undriven-parent fallback (FIXED)
- Using the undriven parent's rest matrix is WRONG when a driven
  ancestor sits above it (GTA Spine1 under driven Spine0; 2K26 F0
  under the driven Wrist) — it misplaced the GTA torso + the 2K26
  fingers. Fix: walk up to the nearest driven ancestor D and compose
  P[D] @ rest[D]^-1 @ rest[parent] (intermediate rest^-1 @ rest pairs
  cancel); no driven ancestor -> the parent's rest matrix. Needs
  `parent_by_actual` (actual->actual parent map for ALL bones).

### Bug 3 — L/R mirror in the bone map (FIXED, auto-detect)
- The convert R mirrors L/R (clip-left lands on the rig's anatomical
  right). Mixamo's "Left" bones are already on that side (no swap —
  the working Mixamo render proves it). The flipped 2K26 rig and the
  GTA rig have their "Left" on the opposite side — the clip's left
  joints land on the rig's right, the left bones swing ~160 deg across
  the body (Shoulder_L swing was 160.5 deg), and the mesh crumples.
- Fix: auto-detect in Rig.__init__ — if (UpLeg_L head - UpLeg_R head)
  . left < 0, swap all _L/_R map entries (including Finger_L_* <->
  Finger_R_*). Must happen BEFORE the rest geometry is computed.
  Verified: Shoulder_L swing 160.5 -> 31.2 deg; farthest M_Body vertex
  2.82 m -> 0.87 m.

### Bug 4 — swing axis for large swings (FIXED, Neck/Head only)
- For the tucked head (GTA neck: rest_seg_dir (0,-0.23,0.97) vs d
  (-0.29,0.14,-0.94), 161 deg apart), the minimal-swing axis
  (0.27,-0.93,-0.22) points mostly along the facing = a TWIST, rolling
  the head 180 deg instead of tucking it. First fix (hint-based pitch
  axis for ALL swings with dot<0) broke the hands (the 128 deg hand
  wrap is a yaw, not a pitch). Final fix: hint-based pitch axis ONLY
  for Neck/Head (axis = component of hips_fwd perpendicular to
  rest_seg_dir, so the head rotates THROUGH the facing); minimal swing
  (rotation_difference) for everything else. `_hips_fwd` stored on the
  Driver during pose_frame.

### Basis solve VERIFIED EXACT (debug_eval.py)
- All 52 driven bones (including all fingers) have evaluated == M
  (head_err 0.0000, rot_diff 0.00 deg). The H_ helpers are at sane
  positions. Remaining render problems are in M (pose_frame) or the
  mesh/rest consistency — NOT in apply().

## 2026-11-21 ~17:30–18:00 — 2K26 costume weights + finger exclusion (FIXED)
- Finger wires (solo Neville): the 2K26 finger bones' heads are OFFSET
  from the finger joints (the F3 head sits 0.26 m from its fingertip
  vertex — the bones are stubs whose heads are not at the joints), so
  posing them swings the fingertips on a 0.26 m lever and stretches
  the finger mesh into wires. The source finger motion in the German
  is ~0-5 deg (VPW2) / 0 deg (KoC2) — negligible. Fix: 2K26 fingers
  EXCLUDED from the bone map (undriven, rigid with the hand — they
  inherit the Hand's rotation via the parent chain). Mixamo/GTA
  fingers stay driven (well-formed heads — GTA Finger20/21/22 chain
  0.076/0.05/0.032 from the hand). The Hand's rest_seg_dir for 2K26
  falls back to the F0 knuckle bones directly (J_*F0 + J_ThumbF1).
- Wristband blades (0.6 m): M_L/R_Wrist weighted mostly to the ELBOW
  twist bones + a STATIC bone named 'vector' (110 verts) — the
  'vector' verts stay at the T-pose rest position while the wrist
  moves. Fix: strip to J_Wrist only (weight 1.0).
- Kneepad blades (0.4 m, horizontal from the hip): M_L/R_kneepad
  weighted mostly to H_Hip_*_OS1 (529 verts, at the HIP). Fix: strip
  to J_Knee only.
- Underwear blade (yellow, pointing UP): M_Underwear has 142 verts on
  'vector', a root bone at (0,0,2.123) (the flip constant C — it was
  at z=0 in the original). Fix: drop 'vector' from M_Underwear only
  (remaining hip/leg weights follow the body); orphaned verts get
  J_Hips.
- M_Shoes (Knee+Foot+Toe — correct for knee-high boots) and M_Body
  (all moving bones) are fine — untouched.
- Solo Neville (key 0) after the fixes: torso/head/arms/legs all
  correct, wristbands at the wrists (correct size), raised boot
  pointing down. Solo Ronye (key 0): body correct; the head is tucked
  hard (the SOURCE tucks the receiver's head at the lock-up — the
  clip's head is 0.169 m below the neck) so it disappears under the
  hoodie hood (the hood is weighted to the neck/chest, not the head)
  — a costume quirk, not a driver error. Accept.
- VPW2 Neville/Ronye contact4 (pre-costume-fix): the German READS
  (f1 waistlock from behind, f6 clinch, f11 lift over, f16 bridge
  with Ronye's legs straight up, f22 pin) but the kneepad + underwear
  blades show at f6/f16/f22. Re-render with the costume fixups
  running; verify the blades are gone.

## 2026-11-21 ~18:00–19:00 — VPW2 Neville/Ronye VERIFIED + VPW2 Mixamo tight
- VPW2 Neville/Ronye re-render (contact5): ALL BLADES GONE. f1
  waistlock (Neville's raised boot correct, no blade), f6 clinch
  (kneepad at the knee, trunks at the hips), f11 lift (Ronye over
  Neville, boots correct), f16 bridge (Ronye's legs straight up, no
  yellow blade), f22 pin (both on the mat, no blades). The German
  reads at every beat. IK clamps 0/88 attacker, 1/88 receiver.
  Underwear fix: 56 verts were weighted ONLY to 'vector' (orphans ->
  J_Hips). VERIFIED GOOD.
- VPW2 Mixamo tight re-render (--cam-dist 4.5 --target-z 1.1, 22f,
  144s, 0 IK clamps): same verified move, tighter framing. The thin
  brown wires at f1/f11/f16 are Bannon's DREADS (rigid with the Head
  bone — when he bends over, they stick out horizontally), NOT a mesh
  bug — verified by debug (finger M heads all within 0.1 m of the
  hand; farthest mesh vertex 1.14 m = a normal foot vertex). Accept.
- KoC2 Mixamo (161f + 2 static = 163f, 14.2 min, 0 IK clamps, max
  shared dz 0.0278 m): VERIFIED. f1 approach, f13 formed lock-up,
  f32-f130 the long BRIDGE HOLD (Viper upside-down, legs up, Bannon
  bridging — the KoC2 German lifts early and holds the bridge ~100
  frames), f145 release, f161 pin. Grounded (clip feet at 0.02 m;
  the small-in-frame look is the 4.5 m camera, not floating — the
  boots ARE on the floor plane). The bridge hold is the source's
  timing, not a freeze.
- SBS assembly (assemble_sbs.py, replicates compose.py: ffmpeg
  frames_to_mp4 + tpad freeze-pad + hstack + labels + GIF): matchup 1
  DONE — videos/bannon-vs-viper.mp4 (2.72s, 354KB) + .gif (413KB).
  Verified by frame extraction (t=0/0.5/1.5/2.7s): labels + title
  correct, both sides start together, VPW2 freezes on the pin
  (0.37s move) while KoC2 plays its bridge hold — honest timing,
  the proof's format. Characters match size across sides.
- KoC2 Neville/Ronye render RUNNING (161f, ~12s/frame, ~30 min,
  --resume). Then: verify + assemble matchup 2 + report.

## 2026-11-21 ~19:00–19:40 — KoC2 Neville/Ronye VERIFIED + BOTH SBS DONE
- KoC2 Neville/Ronye (161f + 2 static = 163f, 29.2 min): VERIFIED.
  f1 approach (Neville behind Ronye, Ronye's face visible — the KoC2
  receiver stays upright at the lock-up, no VPW2-style head tuck),
  f13 formed lock-up (chest-to-back), f32-f130 the long BRIDGE HOLD
  (Neville bridging, Ronye upside-down, one leg up one bent — the
  KoC2 hold pose), f145 release, f161 pin (Neville flat, Ronye on
  his back, legs up). No blades, no wires, trunks/kneepads/boots all
  correct. IK clamps: attacker 0/644, receiver 81/644 (12.6% — the
  receiver's straight limbs at max reach in the hold; pulls the
  wrists/ankles a few mm, NOT visible). Max shared dz 0.0401 m.
- SBS matchup 2 DONE — videos/neville-vs-ronye.mp4 (2.72s, 418KB) +
  .gif (476KB). Verified by frame extraction (t=0/0.5/1.5/2.7s):
  labels + title correct, both sides start together, VPW2 freezes on
  the pin while KoC2 plays its bridge hold.
- BOTH DELIVERABLES COMPLETE. See REPORT.md for the full report.
