# WMXIX 70-bone skeleton — notes

**Bannon locations:** `src/data/wmxix-skeleton-70.ts` (typed module),
`assets/data/wmxix-skeleton-70.json` (same data + `_meta` conventions),
`assets/data/wmxix-ycg-groups.json` (the animation hinge rig).
Landed 2026-11-19 by the wrestling full-pull wiring lane.

**Rig option, not a replacement:** Bannon's clips and engine use the
Mixamo rig (`mixamorig*` bones). This XIX 70-bone skeleton is a different
hierarchy (Bip-named, with face bones and `_s` twist bones). It lands as
a **rig option / reference skeleton** — e.g. for the YANM retarget target,
or for a future XIX-rigged model — not as a swap-in for the engine rig.
If a future lane rigs a XIX model to this skeleton, it also needs a
bone-map entry (cf. `tools/unirig/rename_bones.cjs`) before engine clips
will drive it.

## Files

| File | What it is |
|---|---|
| `wmxix-skeleton-70.json` | Clean Bannon-consumable skeleton: 70 bones with hierarchy, raw file values, world-frame local transforms (meters + quaternions), and FK rest-pose world positions. |
| `wmxix-skeleton-70.ts` | Same data as a typed TS module (`WMXIX_SKELETON_70`), in Bannon's `src/data/*.ts` style. Validated by parsing as JS (node): 70 bones, bone 0 = Bip, bone 69 = Bip L Toe0. |
| `ycg-groups.json` | The ANIMATION rig: `.ycg` joint-group map (copy of `teardown/wwe-wrestlemania-xix/docs/ycg-group-mapping.json`). 42 records = 8 singles + 5 L/R pairs + 8 3-chains; every record is a 1-DOF hinge. This is what YANM clips drive — not the 70 bones directly. |

## Source

Measured from `model/wrestler/000_0.ymg` (Triple H slot), 64-byte bone slots
at file `0xF3BC`. Source files in western-heart:
`teardown/wwe-wrestlemania-xix/WRESTLER-SKELETON.md` (human table) and
`teardown/wwe-wrestlemania-xix/docs/wrestler-skeleton-000.json` (machine
table). The skeleton is universal across slots (every `.ymg` carries the
same 70-bone table).

## Conventions (all measured, from the repo docs)

- **File coords are Y-Z-X order.** World local position = `[file_y, file_x,
  file_z]` (permutation (1,0,2)) per `WMXIX-ASSEMBLY-SOLUTION.md`. This
  permutation produces a vertical skeleton; every other permutation gives
  a horizontal one.
- **Units are cm-ish: /100 → meters.** Rest skeleton: head bone y = 0.695,
  toe bones y = −1.028 (1.723 m head-to-toe; 1.594 m head-to-foot-bone).
- **Local rotation** = file euler with R = Rx @ Ry @ Rz (per
  `YOBJ-SKINNING-SOLUTION.md`), conjugated by the axis permutation
  (P @ R @ P^T) into world frame, stored as a quaternion `[w, x, y, z]`.
- **Verified:** chaining `local_pos_m` + `local_rot_quat_wxyz` through FK
  reproduces `rest_world_pos_m` with max diff 3.2e-06 (quaternion rounding
  only). The JSON and TS files are self-consistent.
- **Root offset:** Bip world position is [−1.027, 0, 0] m — the −1.03 m X
  offset is the Yukes authoring convention (Bip file pos [0, −102.695, 0]).
  Use `rest_world_pos_m_root0` (root recentered to the origin) for engine
  use.
- **Rest pose:** standing, arms out to the sides (hands at z ±0.74 m),
  legs split slightly (feet at z ±0.10 m). Pelvis at y = 0.
- **Anatomy:** Bip → Pelvis → Spine → Spine1 → Neck → Head (+12 face
  bones: lips, teeth, eyes, brows); R/L clavicle → upper arm (+`_s`
  twist bone) → forearm → hand (+`_s`) → 5 × 3-segment fingers; R/L
  thigh (+`_s`) → calf → foot → toe. In file coords, anatomical R = +y,
  L = −y (thighs at ±10.40).

## Two rigs — do not confuse them

1. **The 70-bone mesh skeleton (this file).** Bone positions, hierarchy,
   rest pose. Used to place mesh batches (translation-only assembly) and
   as a rigging target.
2. **The 42-record ycg hinge rig (`ycg-groups.json`).** The animation rig:
   8 singles + 5 L/R pairs + 8 3-chains, every record a 1-DOF hinge with
   a uniform axis per group (local X for 13 groups, local Z for 6, local
   Y for 2). YANM animation clips drive these 21 groups (29 tracks incl.
   detail tracks). 3-chain rule, measured: rec3 = −(rec1+rec2) (holds
   foot/hand world orientation to ≤0.03°).

## Known limits

- The two repo docs disagree on vertex handling: the 2026-10-15 skinning
  solution uses full-matrix FK with verts at s16/64; the 2026-10-17
  assembly solution uses translation-only placement with verts at /2500.
  The BONE table is the same in both; only the vertex transform differs.
  This skeleton file follows the assembly solution's axis permutation
  (the one the wiring inventory calls canonical and DOL-verified) and the
  skinning solution's rotation order (Rx @ Ry @ Rz). The FK check above
  proves the combination is self-consistent.
- Absolute anatomical L/R of the ycg sides rests on the ymg convention
  link (ycg y+ = R); absolute proof needs an in-game pose (see
  `TEARDOWN.md` §5c). For retargeting, map side-bits consistently — the
  result is correct up to a global mirror.
