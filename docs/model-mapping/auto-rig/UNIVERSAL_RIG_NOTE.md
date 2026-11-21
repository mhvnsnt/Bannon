# 2K26 Universal Rig — note for the auto-rig lane

**From:** 2K26 universal-rig lane (`~/workspace/bannon-2k26-rig-mechanics/`)
**Date:** 2026-11-20 · **Full doc:**
`../bannon-2k26-rig-mechanics/UNIVERSAL_RIG.md` (+ `cody_rhodes_full_rig.md`,
`verify_universal.py` / `verify_universal.json`)

Mars's order (~18:17 EST): the 2K26 universal rig is the target reference rig
for every unrigged model. Use it as the PRIMARY reference — ahead of rigged
twins for any model that doesn't have one. (Twin transfer is still right for
the 5 WH GLBs in Job 1 — same mesh, same rig — but anything new gets the
2K26 universal rig.)

## The rig

- **175-joint core, two variants (male / female).** Verified across 97 GLBs
  (~40 distinct characters): every 2K26 character GLB contains the full core
  (93/93 character files; the only exceptions are a towel prop and three
  2K15-era retro-Orton ports that lack 26 `H_*` helper bones only).
- **Male vs female: 70 joints differ** (38 fingers ~0.85×, 2 shoulders
  ~0.85×, 9 face, 21 torso helpers). Same names, same hierarchy, same order.
  105 joints are identical between variants.
- **Per-person differences: face only.** Any two men differ on exactly the 9
  face joints; the variant set is identical across all 8 female GLBs checked.
- **Structure:** root/util (12) · spine (6) · face (9) · arms (8 + 58 finger
  joints) · legs (10) · collar RBF drivers (8) · helper bones `H_*` (~75,
  NOT keyframed: twist, muscle/volume, jiggle, corrective).
- **Canonical references:** male = Cody Rhodes
  `~/workspace/bannon-2k26-models/payload/assets/models/2k26/cody_rhodes/default_attire.glb`
  (exactly 175 joints, no extras). Female = Alexa Bliss default attire
  (175 core + 92 hair bones — strip the `Hair_b*`/`Ct_sim_*` chains for the
  core).

## Rules for using it as a reference rig

1. **Match by NAME, never by joint index.** Attire files interleave extra
   hair/cloth bones, so joint order differs between files even though the
   core set is identical.
2. **Per-character proportions live in the MESH, not the skeleton.** The
   skeleton is the same from Alexa Bliss (5'1") to Nia Jax (6'0", 270 lbs).
   When rigging a new model, fit the skeleton to the MESH's proportions
   (scale/position bones to the mesh), don't force the mesh onto Cody's
   measurements.
3. **Frame convention — READ THIS:** the .mcd native frame is Y-DOWN. The
   GLB joint world positions are INVERTED relative to the upright mesh
   (head below hips, feet above hips in glTF world space) — verified twice
   by independent methods. Bind-pose skinning is still exact (IBMs use the
   same convention), and renders are correct. Do NOT "fix" the inversion by
   flipping bones — copy bind rotations per bone from the GLB as-is. The
   rotation-frame conversion for 2K clip rotations → an upright frame is
   NOT yet solved (needs clip rotations conjugated by the frame change);
   root-motion (positions only) is unaffected and validates exactly.
4. **The `H_*` helpers are NOT keyframed.** They exist for muscle/volume/
   jiggle/corrective deformation. A rigged model works without weights on
   them (they deform nothing until driven); they matter for the full 2K26
   deformation quality, not for a working rig.
5. **Fingers/face:** 58 finger joints + 9 face joints per model. Bannon's
   current Mixamo-style rigs (~65 joints) have none of these — new rigs
   gain full fingers and a jaw/tongue/eyes. Weights for them start at zero
   on transferred models (no source data); they exist so 2K26 clips can
   drive them later.
