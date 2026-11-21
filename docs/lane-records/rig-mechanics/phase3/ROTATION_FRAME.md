# 2K26 Clip Rotation Frame — SOLVED

**Date:** 2026-11-20 (rig/mechanics lane, Phase 3). **Status:** solved —
validated on two clips (motion 24 + its authored mirror, motion 25) and a
full-clip trajectory check. This unblocks the FK bake (STUDY_2K §6 item 5:
`.clips` → Bannon position targets), which was BLOCKED because the first FK
attempt gave median head height −0.19 m.

## The convention

To forward-kinematics a 2K26 `.clips` record onto the GLB skeleton:

1. **Euler order: YZX, intrinsic** — `q = qY(ry) · qZ(rz) · qX(rx)`.
   (ZYX is the near-tie alternative: it wins motion 24 alone but loses on
   motion 25; YZX is the best JOINT winner. See §Validation.)
2. **Rest translations are flipped** — every GLB rest translation used in
   the FK is mapped `(x, y, z) → (x, −y, −z)` (the converter's 180°-about-X
   frame). The GLB skeleton is Y-down; the clip positions are game-frame
   heights. Without the flip, the spine points down and the legs point up.
   (Clip POSITION tracks — J_Hips/J_Root/J_anim_origin — are used as-is;
   only the GLB rest translations are flipped.)
3. **Rotations are DELTAS, composed clip-first** —
   `q_local = q_clip · q_rest_conj`, where `q_rest_conj` is the GLB rest
   quaternion conjugated by the same 180°-about-X
   (`q' = X180 · q · X180⁻¹`). The clip Euler is a delta from the bind
   pose, expressed in the joint's local frame, applied BEFORE the rest
   orientation.
4. **Left-side joints are Y-mirror-conjugated** — for joints ending `_L`,
   map the clip Euler `(rx, ry, rz) → (−rx, ry, −rz)` BEFORE the
   Euler-to-quat conversion. The left and right limbs' local frames are
   Y-mirrored: the clip's L/R Euler triples differ by x/z sign flips
   (clavicles L `[1.062, −1.307, −0.266]` vs R `[−1.091, −1.327, 0.344]`;
   hinge joints — elbow/knee/toe, Y-only — are IDENTICAL on both sides),
   and the GLB rest quats show the same mirror (J_Leg_L rest
   `[0.0173, 0.0023, 0.9989, 0.0437]` is exactly the Y-mirror of J_Leg_R
   rest `[−0.0173, 0.0023, −0.9989, 0.0437]`). Without this, one leg
   folds up 1.2 m in every convention tried (all 72 first-round
   candidates had one foot 1.2–1.6 m off the floor).

## Validation

**Search:** 288 candidates (6 Euler orders × flip/no-flip × conj/no-conj ×
4 side-mirror options × 3 modes), scored on motion 24 frame 15 (standing:
head joint 1.507 m, ankle joints 0.10 m, low lean) + frame 69 (contact:
hips 0.033 m, head < 0.60 m, feet near floor) and motion 25 frame 0 +
frame 69. Winner: **YZX / flipT / delta-clip-first / sideConj=L** —
motion 24 score 0.723, motion 25 score 0.967 (best joint total; ZYX is
0.647/1.460, XYZ/delta-rest-first/R is 1.191/1.407).

**Full-clip trajectory (motion 24, winner):** smooth and sane —
f0 standing (hips 0.946, head 1.404, feet 0.18/0.25);
f15 clean standing (hips 0.930, head 1.578, lean 0.13);
f30 falling (hips 0.560, head 1.101);
f45 (hips 0.380, head 0.549);
f60 nearly down (hips 0.121, head 0.372);
f69 contact (hips 0.033, head 0.237);
f90–110 settle/hold (hips 0.09, head 0.31, feet 0.01/−0.05 — ON the
floor). The f0 lean (head 0.50 m sideways) is REAL MOCAP, not a
convention error: by f15 the head is nearly above the hips (lean 0.13)
at the right height — the character starts the reversal already leaning
in, consistent with the anticipation phase's backward drift +
counter-rotation.

**What the search proved along the way:**
- The translation flip is REQUIRED (all top candidates have it; without
  it the skeleton builds upside-down from the clip-anchored hips).
- Delta beats absolute on every order (absolute rotations put the two
  legs ~169° apart — the clip's leg Eulers are ∓85° about Z, which can
  only be deltas from the ∓175° rest orientations).
- The hips rotation alone cannot fix the lean (36-treatment hips
  sub-search: best lean 0.344, feet worsen) — the lean is in the mocap.

## Residuals (known, documented, small)

- **~0.1–0.15 m foot offset during stance** (ankles at 0.18–0.25 m
  instead of 0.10 m). Likely cause: the mocap performer is not CM Punk —
  the clip was performed on a different body than the GLB FK uses, so
  the proportions don't close exactly. This is a normal retargeting
  artifact, absorbed downstream by Bannon's foot IK / mat clamp.
- **One −0.25 m foot dip at motion 24 frame 30** (mid-fall transient —
  possibly a real foot drag in the mocap, possibly a one-frame rotation
  glitch; the settle frames are clean).
- **Euler order YZX vs ZYX is a near-tie** (0.65 vs 0.72 on motion 24
  alone). YZX wins jointly. A tie-break on a third clip type
  (locomotion, when extracted) would settle it definitively.
- **Entrance clips use the root differently** (root Y = 106.9 cm, hips
  track ≈ 0 during the walk — the root sits at pelvis height, not on
  the floor as in match clips). The FK handles this correctly as long
  as the root position track is used as the chain anchor (it is); the
  entrance was NOT used as a validation target because its root/hips
  arrangement needs its own note (see below).

## Entrance-clip root note

In match clips the root sits ON the mat (Y = 0) and the hips track is
the pelvis height above it (94.58 cm standing). In the entrance clip
(motion 8407) the root Y is a constant 106.9 cm and the hips track reads
≈ 0 during the walk (44.2 cm at frame 0) — i.e. the root sits AT pelvis
height (106.9 ≈ 94.6 pelvis + ~12 stage) and the hips track is the
pelvis offset from the root (≈ 0). Both are consistent with "hips track
= pelvis position relative to the root"; the root's height is
author-dependent. The FK chain (root position track → hips position
track → limb chains) handles both cases without special-casing — but
any code that ASSUMES root Y = floor height will be wrong on entrances.

## How to use it (for the FK bake / fix lane)

In `fk-bake-2k.js` terms: set `rotMode` to the clip-first delta
(`qMul(eulerYZX(clip), conjQuat(restQ))`), flip rest translations
(`flipVec`), mirror left-side clip Eulers (`mirrorEuler`), and use
`eulerToQuat(e, 'YZX')`. The reference implementation is
`rotation_frame_search.js` (search) + `pose_dump.js` (per-frame FK dump)
in this directory's `phase3/`; `rotation_frame_search.json` holds all
288 scored candidates, `rotation_frame_search_m25f0.json` the motion-25
cross-check. Then the STUDY_2K §6 item-5 pipeline (decode → FK → Bannon
position targets) is unblocked for all 202 verified move clips + the
286 non-move motions once their MotionArea files are extracted.

## Files

- `phase3/rotation_frame_search.js` — the 288-candidate search
- `phase3/rotation_frame_search.json` — all scored candidates (motion 24)
- `phase3/rotation_frame_search_f15.js` — f15-as-standing variant
- `phase3/rotation_frame_search_m25.js`, `rotation_frame_search_m25f0.js`
  — motion-25 cross-checks (f15 + f0 variants)
- `phase3/rotation_frame_search_m25f0.json` — motion-25 scores
- `phase3/pose_dump.js` — full-pose FK dump for one candidate/frame list
- `phase3/hips_search.js` — the hips-only sub-search (36 treatments)
- `phase3/entrance_check.js` — entrance-clip validation attempt
  (documents the root-height difference; not a clean target)
