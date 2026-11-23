# WORKLOG — Nakamura KoC2 moves on the REAL KoC2 model (koc2-video lane)

Lane: render Nakamura's 6 KoC2 moves on his REAL KoC2 model
(`work/koc2-model/nakamura.glb`) — the real-model half of the Nakamura
side-by-side video Mars asked for 2026-11-20 ~13:13. The motion lane
already rendered all 6 on the GENERIC body (`renders/`, eye-verified);
this lane renders the same 6 clips with the attacker switched to the real
GLB, receiver staying the generic BANNON body. Same framing/camera/
offsets so the two sets compare directly. No repo pushes.

Workdir: `~/workspace/nakamura-side-by-side/work/koc2-video/`
Outputs: `~/workspace/nakamura-side-by-side/renders/koc2-real/` (mp4+gif)
Frames: `~/workspace/nakamura-side-by-side/work/frames-koc2-real/`
Status: **DONE** — all 6 moves rendered + verified (2026-11-21 ~06:53 UTC).

## Tools (copies in this workdir — the lanes' originals untouched)

- `render_nakamura_blender.py` — copy of the motion lane's
  `work/tools/render_clip_blender.py` (with its `valid_jpeg` frame-level
  resume), adapted: two-GLB support (`--glb` attacker + `--recv-glb`
  receiver), Nakamura Rig (j-bone map, explicit facing), +90 deg object
  rotation, world-space camera vectors, flat-gray material for the
  material-less Nakamura mesh.
- `compose_nakamura.py` — copy of the motion lane's `compose.py`,
  adapted: workspace Blender path (`blender` is NOT on PATH — apt
  Blender was wiped by a reboot), `--recv-glb` passthrough.
- `batch_koc2_real.sh` — the 6-move batch (resumable per-move via
  skip-if-done + per-frame via `valid_jpeg`).
- `inspect_glb.py`, `front_check.py` — GLB inspection scripts (facing,
  bone sides, true front).

## (1) L/R VERIFICATION — done 2026-11-20 ~20:30 EST

### MVS j3-6 = LEFT: CONFIRMED (the model lane's caveat, resolved)

Three independent known MVS motions agree:

1. **Golden Left** (2008[110] → 2011[701], MVS 636, 71f) — a left-hand
   punch (ゴールデンレフト). At the punch frame (f41, t=0.68s) the clip's
   LEFT hand is at x=+0.526 m (fully extended, chin height) while the
   right hand sits back at x=−0.024 m — 0.55 m further forward. Raw MVS:
   j3 shoulder rotates 85 deg vs j7's 43 deg. The punching arm is j3/j4
   → clip L. **j3 = the game's LEFT arm.**
2. **Dragon Left Arm** (2008[1660] → 2011[2251], MVS 543, 117f) — a taunt
   showing off the left arm. At peak (f85) the left hand is higher
   (0.83 vs 0.69 m) and further forward (0.42 vs 0.23 m) than the right.
3. **Fighting stance** (MVS file 0, idle): left hand leads (+0.334 vs
   +0.271 m forward) — orthodox stance, consistent. (Legs mixed in the
   mean pose — dynamic idle + dropped root; not used as evidence.)

The `.mdl` "right side listed first" section order does NOT transfer to
MVS numbering (different grouping schemes; section order is mesh layout).
Discounted.

### The pipeline mirrors L/R vs the real game (finding for the parent)

Confirmed j3=left + the driver's geometry proves the DELIVERED generic
renders are L/R-mirrored vs the real KoC2 game:
- The driver's R maps clip +Z (clip-left) to `fwd x up`, which for any
  real body points at the anatomical RIGHT (empirically: BANNON's
  `LeftArm` bone sits at −Y = `fwd x up` = the anatomical right arm —
  the anim-side-by-side WORKLOG's own "mirrored bone names" finding).
- So clip-left motion (the game's TRUE left arm, per Golden Left) lands
  on the anatomical RIGHT arm in every render this pipeline produces.
- The 6 moves are all two-sided grapples + a two-footed dropkick, so the
  mirror is nearly invisible in them — they read correctly either way.
- True-to-game fix (parent call, NOT done here): mirror clip Z + use the
  naive bone map. That would make the real-model set mirrored vs the
  generic set, so this lane matches the generic set instead (the task's
  stated verification criterion).

### Nakamura GLB geometry (empirical, Blender inspection)

- j3_shoulder_L at +X (anatomical LEFT, per the model lane's pose
  render); j7_shoulder_R at −X. j13_hip_L +X, j26_hip_R −X.
- **TRUE FRONT = −Y** (face-detail bones + nose protrude −Y; chest
  protrudes −Y; the model lane's bind render is shot from −Y).
- **FOOT-FACING TRAP: the driver's foot-bone auto-facing is 180 deg
  WRONG for this GLB.** The .mdl foot joint sits slightly BEHIND the
  ankle (heel offset), so the foot bones point +Y = the model's BACK
  (horizontal component only +0.07; the bone is mostly vertical).
  The Nakamura Rig uses an EXPLICIT fwd=(0,−1,0), never the foot bones.
- Consequences for the bone map: with true facing, R maps clip +Z to
  −X (anatomical right). The ONLY geometrically consistent map is the
  SWAPPED one — clip L → j7/j8/j9 (arms) + j26/j27 (legs), clip R →
  j3/j4/j5 + j13/j14. The naive map (clip L → j3) is BROKEN on this GLB:
  cross-body arms with true facing, front/back flip with foot-facing.
- Object rotation +90 deg about Z maps the armature front (−Y) to world
  +X (BANNON's facing); world-left becomes −Y for both bodies, camera
  on the +Y side for both. Receiver offset in the receiver's armature
  space (= world space, BANNON unrotated).

### Mapping verification (Golden Left test render)

- Renders Golden Left (MVS 636) on BOTH bodies with the adapted driver
  and checks the SAME arm punches on both. (Result below.)

## (2) Driver adaptation — done 2026-11-20 ~20:45 EST

- `Rig` gains a `nakamura` kind: `NAKAMURA_BONES` map (swapped L/R),
  SPINE_2 (j2_spine, j11_chest), explicit fwd=(0,−1,0). Mixamo path
  unchanged (foot facing, prefix, SPINE_3/2 auto-detect).
- `main()`: `--recv-glb`, two Rig instances, receiver offset in the
  receiver's armature space, camera from the attacker's WORLD fwd/left.
- `import_glb()`: `rot_z` param (Nakamura +90 deg); flat-gray material
  (0.75, 0.72, 0.68 — the model lane's bind-render color) added to
  material-less meshes only (Nakamura; BANNON keeps its texture).
- Retarget, grounding, framing, `valid_jpeg` resume, static-frame copy:
  UNCHANGED from the motion lane's proven driver.

## (3) Golden Left smoke test — leg-map bug found + fixed (2026-11-21 ~02:00 EST)

First smoke render (Golden Left, 45f, Nakamura body) looked wrong: the
figure sat too low with legs cut off at the bottom of frame, f_0020 was
an L-sit, f_0042 bent over with the punching arm hanging down.

**Diagnosis** (`diagnose_pose.py` — bakes punch frame 41 and prints posed
bone directions vs clip directions): the retarget math was EXACT — every
driven bone direction matched its clip segment to 2 decimals. The bug
was the LEG MAP + grounding, from the .mdl leg chain having FOUR points
for the clip's TWO leg segments:

- .mdl leg joints (rest heights): hip 1.065, mid-thigh 0.975, knee
  0.578, ankle 0.070. The thigh is split into two bones (j13+j14) for
  deformation, and the section names are shifted by one: j15_ankle's
  head (0.578) IS the anatomical knee, j16_foot's head (0.070) IS the
  anatomical ankle.
- The first map drove j14 (a THIGH bone) with the shin segment and left
  j15 (the real shin) undriven. `ankle_z` then measured the KNEE, and
  grounding sank the body 0.42 m (dz=−0.417, pelvis at 0.48 m) with the
  foot mesh buried under the mat. (BANNON escapes this because its leg
  chain is longer than the clip's — the same hip-root offset cancels;
  for Nakamura the errors compounded.)
- The arms are NOT affected (arm chain points are the true joints:
  shoulder 0.234, elbow 0.498, wrist 0.773; j8=upper arm, j9=forearm).

**Fix** (in `render_nakamura_blender.py` only): j13+j14 BOTH take the
thigh segment (new canonical `LeftThigh2`/`RightThigh2`), the shin
segment drives j15/j28, and `ankle_z` now reads the true ankle (j15/j28
tail). Re-ran the diagnostic: dz=+0.035 (was −0.417), pelvis at 0.93 m,
all bone directions still exact vs the clip.

**The clip itself is a spinning punch** (proven by the generic-body
control render, 45f, motion lane's proven driver): f_0020 shows the
back with crossed airborne legs on the generic body too, and f_0042
reads as a clear forward punch with the torso leaning back. The
f_0020 weirdness was the clip, not the driver.

**Second bug — the +90 deg object rotation silently did nothing**
(found 2026-11-21 ~02:30, eye-check of the leg-fixed re-render): the
figure faced AWAY from the camera (back view) and the f_0020 legs
extended screen-left instead of toward the camera — consistent with
rotation = 0 deg. Direct test (`test_rotation*.py`): `rotation_euler`
read (0,0,1.571) but `matrix_world` stayed identity, even on the
evaluated object after `view_layer.update()` / `frame_set(1)`. Root
cause: glTF import leaves `rotation_mode = QUATERNION`, and setting
`rotation_euler` on a quaternion-mode object does NOT propagate to
`matrix_world` (the depsgraph builds the matrix from the quaternion;
a fresh cube in XYZ mode updated fine). **Fix:** set
`arm.rotation_mode = "XYZ"` before `rotation_euler` in `main()`.
Verified: matrix_world is now the +90 deg Z rotation, armspan along
world Y, front at world +X. Re-render of Golden Left with BOTH fixes
is in progress (`test/golden-real/`, session proc_778a386b584c).

**Smoke test VERIFIED (2026-11-21 ~02:45, 45f re-render with both
fixes, exit 0):** f_0001 profile stance with the raised foot behind
and the planted foot on the ground; f_0020 mid-spin with the back to
camera and legs foreshortened toward the camera; f_0042 a clear
forward punch with the torso leaning back — ALL THREE match the
generic-body frames, and the SAME (near-side) arm punches on both
bodies. The driver is approved for the batch. (The Nakamura punch
hand lands ~0.1 m shorter than the clip's — his arm bones are shorter
than the clip's segments; directions are exact, the read is the same.)

## Renders (6 moves, same offsets as the motion lane)

| Move | Frames | Recv offset | Status |
|---|---|---|---|
| Dropkick | 100 | 0.65 (default) | DONE + VERIFIED 03:35 UTC |
| German Suplex Whip | 94 | 0.20 | DONE + VERIFIED 03:47 UTC |
| Masterpiece German Hold | 166 | 0.20 | DONE + VERIFIED 04:40 UTC |
| Shining Triangle | 206 | 0.10 | DONE + VERIFIED 05:52 UTC |
| Back Roll Necklock | 232 | 0.20 | DONE + VERIFIED 06:30 UTC |
| Cross Armbar | 239 | 0.15 | DONE + VERIFIED 06:53 UTC |
| **Total** | **1,037** | | |

## Eye-verification (each render vs its generic-body reference)

- **Dropkick — VERIFIED 2026-11-21 ~03:35 UTC.** Technical: 100/100
  frames, 960x540, 60fps, full decode OK (`verify_koc2_real.sh`).
  Eye: all 8 pairs on `verify/nakamura-dropkick_vs_generic.png` match
  the generic reference pose-for-pose; full-size spot frames f_0001 /
  f_0010 / f_0042 confirm the motion reads the same on the real body.
  NOTE (checked, not a defect): the attacker is the flat-gray low-poly
  Nakamura (the KoC2 GLB has no materials — koc2_gray by design, same
  as the approved smoke test) and the receiver is the textured brown
  BANNON; at f_0001 Nakamura is already mid-run on the right attacking
  leftward, and at f_0042 his two feet drive into the receiver's chest
  as the receiver flips back — the same read as the generic set. (An
  early misread of f_0042 suggested the bodies were swapped; the
  f_0001/f_0010 frames + a Blender parenting diagnostic prove the
  assignment is correct: nakamura mesh -> nakamura_arm, BANNON mesh ->
  Armature, P1 clip on Nakamura, P2 on BANNON.)
- **German Suplex Whip — VERIFIED 2026-11-21 ~03:47 UTC.** Technical:
  94/94 frames, 960x540, 60fps, full decode OK. Eye: all 8 pairs on
  the comparison sheet match the generic reference pose-for-pose
  (waistlock, lift, arch-back throw, landing, bridge); full-size spot
  frame t=0.6 s shows the throw peak identical to the generic — gray
  Nakamura bridging on the mat, brown BANNON upside-down overhead.
- **Masterpiece German Hold — VERIFIED 2026-11-21 ~04:40 UTC.**
  Technical: 166/166 frames, 960x540, 60fps, full decode OK. Eye:
  all 8 pairs on the comparison sheet match the generic reference
  pose-for-pose (waistlock, lift, vertical hold, bridge, release);
  full-size spot frame t=1.2 s shows the hold peak identical to the
  generic — gray Nakamura bridging with his back arched, brown
  BANNON held vertical upside-down, legs straight up.
- **Shining Triangle — VERIFIED 2026-11-21 ~05:52 UTC.** Technical:
  206/206 frames, 960x540, 60fps, full decode OK. Eye: all 8 pairs on
  the comparison sheet match the generic reference pose-for-pose
  (clinch, leap into the triangle, airborne lock, takedown to the
  mat, grounded choke); full-size spot frame t=2.8 s shows the
  grounded triangle identical to the generic — gray Nakamura sitting
  up on the receiver's chest applying the lock, brown BANNON flat
  on his back.
- **Back Roll Necklock — VERIFIED 2026-11-21 ~06:30 UTC.** Technical:
  232/232 frames, 960x540, 60fps, full decode OK. Eye: all 8 pairs on
  the comparison sheet match the generic reference pose-for-pose
  (neck grab, back roll, inverted roll-through, grounded necklock);
  full-size spot frame t=3.6 s shows the final necklock identical to
  the generic — gray Nakamura on his back applying the lock, brown
  BANNON arched over him.
- **Cross Armbar — VERIFIED 2026-11-21 ~06:53 UTC.** Technical:
  239/239 frames, 960x540, 60fps, full decode OK. Eye: all 8 pairs on
  the comparison sheet match the generic reference pose-for-pose
  (arm grab, roll to the mat, armbar extension, hold, sit-up);
  full-size spot frame t=1.2 s shows the armbar lock identical to
  the generic — gray Nakamura on his back, legs crossed over the
  receiver, brown BANNON's arm trapped across the hips.

## (5) BATCH COMPLETE — 2026-11-21 ~06:49 UTC

`batch_koc2_real.sh` exited 0 ("KOC2-REAL BATCH DONE"). All 6 moves
rendered + verified (technical + eye vs generic references): 1,037
frames total, mp4+gif each in `renders/koc2-real/`. No driver changes
in this lane; no repo pushes. Two runtime restarts during the run
(~05:15 UTC at Shining Triangle f_0116, ~05:26 UTC at f_0134) — the
batch's per-move skip + per-frame valid_jpeg resume recovered both
with zero lost frames.

## (4) Batch resume — 2026-11-20 22:13 EST (new lane, runtime restart killed the prior one mid-batch)

- Prior lane had rendered Dropkick f_0001–f_0025 (25/100) before being
  killed; `renders/koc2-real/` was empty. No driver changes — the
  approved driver is used as-is.
- Resumed `batch_koc2_real.sh` 2026-11-21 ~03:14 UTC via runtime-managed
  background exec (session proc_4e30d7c8cf21), log
  `work/koc2-video/batch-run-2026-11-21.log`. No system libEGL (reboot
  wiped it); batch fell back to the cached `egl-extract/` libs, EEVEE
  surfaceless rendering confirmed working. Blender 4.0.2 workspace copy.
- f_0026 confirmed rendered ~03:15 UTC — per-frame resume working.
  Measured rate ~7 s/frame (f_0026→f_0047 in ~147 s) → ~1,012 frames
  ≈ 2 h total.
- Remaining at resume: Dropkick 75f + German Suplex Whip 94f +
  Masterpiece German Hold 166f + Shining Triangle 206f + Back Roll
  Necklock 232f + Cross Armbar 239f = 1,012 frames.
- **RUNTIME RESTART ~05:15 UTC killed the batch mid-Shining-Triangle**
  (session proc_4e30d7c8cf21, last saved frame f_0116/206). Verified
  on disk after the restart: 3 moves done + verified (Dropkick,
  German Suplex Whip, Masterpiece German Hold); Shining Triangle at
  116/206 frames; Blender + egl-extract intact (workspace copies).
  Relaunched the same batch command ~05:18 UTC — it skips the 3 done
  moves and resumes Shining Triangle at f_0117 via valid_jpeg.
- **SECOND RUNTIME RESTART ~05:26 UTC** killed the relaunched batch
  (session proc_1516208f9ce5, last saved frame f_0134/206). Verified:
  Shining Triangle at 134/206 on disk; 3 done moves intact. Relaunched
  again ~05:27 UTC (session proc_11b4ce140554), same command.
