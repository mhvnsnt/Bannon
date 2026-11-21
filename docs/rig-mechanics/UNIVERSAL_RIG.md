# The 2K26 Universal Rig — Phase 1 findings

**Date:** 2026-11-20 · **Workdir:** `~/workspace/bannon-2k26-rig-mechanics/`
**Order (Mars ~18:17 EST):** upgrade all our rigs/skeletons from the WWE 2K26
files — 2K has one perfect universal rig/skeleton that goes to every one of
theirs. This doc proves it, joint by joint, from the real files.

## Headline verdict

**CONFIRMED: one universal rig, in two variants (male / female).** Every 2K26
character shares the same 175-joint core skeleton — same names, same
hierarchy, same order. The male and female variants differ on 70 joints
(fingers ~15% smaller, shoulders narrower, torso helpers reshaped, face
per-person). Everything else — spine, legs, arms — is byte-identical across
every body type, from Alexa Bliss (5'1") to Nia Jax (6'0", 270 lbs) to Big E.
Per-character proportions live in the MESH vertices, not the skeleton.

## Evidence

Checked 97 GLBs across ~40 distinct characters (2K26 stock + JOEMASHUPS
mods), from `~/workspace/bannon-2k26-models/payload/assets/models/2k26/`
(66 GLBs, no bakedfile01 duplicates) and
`~/workspace/joemashups-wireup/converted/` (31 GLBs). Verification script:
`verify_universal.py` (results: `verify_universal.json`). Earlier tools in
this workdir: `compare_skeletons.py`, `dump_glb_skeleton.py`,
`dump_full_rig.py`, `fk_rest_check.py`, `ibm_bind_check.py`.
Full comparison data: `skeleton_comparison.json` (original 17-GLB run).
Full 175-joint table (Cody Rhodes): `cody_rhodes_full_rig.md`.

| Character | Joints | Core-175 subset? |
|---|---|---|
| Cody Rhodes (default) | 175 | exact |
| CM Punk (aj_lee_husband) | 175 | exact |
| Big E NXT (JOEMASHUPS) | 175 | exact |
| Rusev WM42 (JOEMASHUPS) | 175 | exact |
| Bianca Belair | 232 | yes (+57 hair) |
| Alexa Bliss | 267 | yes (+92 hair) |
| PAC '26 (JOEMASHUPS) | 287 | yes (+112 hair) |
| Nia Jax (default) | 309 | yes (+134 cloth sim) |
| Nia Jax (Queen of the Ring) | 328 | yes (+153 cloth sim) |
| Rhea Ripley | 352 | yes (+177 hair/cloth) |
| Roman Reigns WM41 | 363 | yes (+188 cloth sim) |
| Kelly Kelly (JOEMASHUPS) | 509 | yes (+334 hair/cloth) |

Every 2K26 character's joint list CONTAINS the full 175-joint core (0 core
joints missing in any 2K26 character file — 93/93 in the 97-GLB verification
run). The extras are always per-attire simulation chains appended after the
core: `Hair_b*` (hair bones) and `Ct_sim_*` (cloth simulation bones). Attire
files are supersets of baseModel by bone NAME (also verified by the mcd2glb
converter authors).

**Exceptions (all explained, none break the claim):**
- `cena_towel_prop.glb` — a PROP (a towel), not a character: 2 joints.
- `randy_orton_retro*.glb` (3 files) — the SES_HEAD 2K24 ports of 2K15-era
  Orton: missing 26 joints, ALL of them `H_*` helper bones (biceps, delts,
  lats, pecs, neck helpers, shoulder pads, toe stubs). The full `J_*`
  keyframed skeleton is intact. Older games' rigs are a SUBSET of the 2K26
  rig — the helper layer grew over the years; the animated core is stable.
- Hierarchy check: the only "mismatches" across all 97 GLBs are `J_Root`
  and `vector`, whose parent is the per-file scene-root node (named after
  the character, e.g. `cody_rhodes`). That is a file-naming artifact, not a
  skeleton difference — the hierarchy matches on all 173 skeleton joints.

## The 175-joint core (Cody Rhodes = canonical male)

Full table with parents, bind translations, bind rotations:
`cody_rhodes_full_rig.md`. Structure:

- **Root / util (11):** `vector` (scene-root helper), `J_Root`, `J_Dock`,
  `J_Opponent`, `J_Cam_Offset`, `J_Cam1`, `J_Cam1_fov`, `J_Cam2`,
  `J_Cam2_fov`, `J_FootIK_R`, `J_FootIK_L`, `J_anim_origin`
- **Spine (6):** `J_Hips`, `J_Spine1`, `J_Spine2`, `J_Chest`, `J_Neck`,
  `J_Head`
- **Face (9):** `J_Jaw`, `J_Tongue1–4`, `J_lowerTeeth`, `J_Eye_L/R`,
  `J_upperTeeth`
- **Arms ×2 (8 + 58 fingers):** `J_Clavicle`, `J_Shoulder`, `J_Elbow`,
  `J_Wrist`; each finger `F0/F1/F2/F3` + `F3_stub` (Index/Middle/Ring/Pinky),
  thumb `F1/F2/F3` + `F3_stub` — 29 finger joints per hand
- **Legs ×2 (10):** `J_Leg`, `J_Knee`, `J_Foot`, `J_Toe`, `J_Toe_stub`
- **Collar RBF drivers (8):** `J_Collar_RBF_1–8` (radial-basis-function
  pose drivers for the collar/shoulder region)
- **Helper bones `H_*` (~75, NOT keyframed):** twist bones (`H_Elbow_tw01/02`,
  `H_Neck_tw`), muscle/volume bones (`H_Bicep`, `H_Delt`, `H_Pec_1–3`,
  `H_Lat_1–3`, `H_Leg_Vol_*`, `H_Quad_Jig`), jiggle bones (`H_Pec_Jig`,
  `H_Lat_Jig`, `H_Gut_Jig`, `H_Quad_Jig`), corrective bones
  (`H_Knee_Upper/Lower`, `H_Kn_OS01/02`, `H_Hip_OS1`), shoulder pads
  (`H_Shld_Pad`), traps (`H_Trap`), neck (`H_Neck_1/2`), foot duplicates
  (`H_Foot`, `H_Toe`, `H_Toe_stub` — mirror the J_ foot chain)

## Male vs female variant (70 joints)

Identical joint NAMES and hierarchy. The 70 differing joints (the SAME set
in all 8 female GLBs checked — Alexa, Bianca, Iyo, Liv, Nia ×2 attires,
Rhea, Kelly Kelly; zero per-person differences in the variant set):

- **Fingers (38):** Index/Middle/Ring/Pinky F0–F3 × 2 hands (32) + Thumb
  F1–F3 × 2 hands (6; the thumb has no F0) — female ~0.85× male
  (e.g. IndexF1 0.0730 → 0.0621 m)
- **Shoulders (2):** `J_Shoulder_L/R` 0.1901 → 0.1621 m (~0.85×)
- **Face (9):** Jaw, Tongue1–4, lowerTeeth, upperTeeth, Eye_L/R — also the
  ONLY per-person differences between men (Cody vs any other male: exactly
  these 9, verified across 12 male GLBs)
- **Torso helpers (21):** `H_Bicep`, `H_Delt_2`, `H_Lat_1–3`, `H_Pec_1–3`,
  `H_Shld_Pad`, `H_Trap` (both sides) + `H_Collar_RBF_7`

**Identical between variants (105 joints):** all spine, all legs, upper
arms, forearms, clavicles, neck helpers, root/util, all RBF drivers except
RBF_7's helper, all jiggle/volume bones except the reshaped torso set.

(Correction 2026-11-20: the first pass reported 74 differing joints — that
counted a nonexistent thumb F0 (2) and H_Neck_1/2 (2), which do not differ.
The verified number is 70.)

## Bind-pose measurements (male, metres, glTF space)

| Bone | Length (parent → child) |
|---|---|
| Hips height | 1.087 |
| Spine1 → Spine2 → Chest | 0.065 + 0.135 + 0.135 |
| Chest → Neck → Head | 0.226 + 0.135 |
| Clavicle → Shoulder | 0.190 (male) / 0.162 (female) |
| Shoulder → Elbow (upper arm) | 0.282 |
| Elbow → Wrist (forearm) | 0.281 |
| Hip → Knee (thigh) | 0.437 |
| Knee → Foot (shin) | 0.485 |
| Foot → Toe | 0.122 |

Mesh extents (Cody, all meshes): X span 1.72 m (T-pose armspan), Y 0–1.98 m
(height), Z depth 0.40 m. The mesh is upright; see the frame note below.

## Frame convention — READ THIS BEFORE ANY RETARGET

**The .mcd native frame is Y-DOWN.** From the mcd2glb converter's own
docstring (verified against the real files): game units are cm, Y-down-ish
(head at y≈−195, feet at y≈0), face toward −Z. glTF conversion:
`pos_gltf = (x, −y, −z) × 0.01` (180° rotation about X + cm→m).
Bone Euler `(rx,ry,rz)` → glTF Euler `(rx,−ry,−rz)`, XYZ order.

**The GLB joint world positions are INVERTED relative to the upright mesh —
verified twice, by independent methods that agree exactly:**

| Joint | World Y (plain-TRS FK) | World Y (from IBMs) |
|---|---|---|
| J_Head | 0.398 | 0.398 |
| J_Hips | 1.087 | 1.087 |
| J_Foot_L | 2.073 | 2.073 |

Head below hips, feet above hips. The mesh itself is upright (Y 0→1.98 m).
This is NOT a converter bug in the IBMs: the inverse bind matrices are
computed with the SAME convention as the node transforms, so bind-pose
skinning is exact (jointWorld × IBM = identity at rest) and the renders are
correct. The cause is the bone-local frame: bone-local +X points along the
bone toward the child, and the J_Hips bind rotation
`(0.7071, −0.7071, 0, 0)` maps local +X to world −Y — so the spine chain
extends DOWNWARD in glTF world space and the legs extend UPWARD.

**Consequences:**
1. Any FK that composes GLB node TRS reproduces the inverted bind pose.
   (This is exactly what the movement lane hit: its FK bake was BLOCKED on
   this — see `~/workspace/bannon-movement/fix/fk-bake/VALIDATION.md`.)
2. The converter's Euler composition order (Rx·Ry·Rz, column-vector) is an
   ASSUMPTION, flagged in its own docstring: "the convention only matters
   for future animation retargeting." The rotation-frame conversion for
   2K clip rotations → Bannon's upright frame is NOT yet solved: it needs
   the clip rotations conjugated by the frame change (or a brute-force
   search over rotation conventions, validated against a rendered pose).
3. The root-motion channel (positions only) is UNAFFECTED and validates
   exactly (movement lane: motion 24 + entrance 8407, 10/10 checks PASS).

**Rule for Phase 2:** retarget by NAME, never by joint index (attire files
interleave extra bones, so joint order differs between files even though the
core set is identical). Match bind rotations per bone from the GLB; do not
assume the GLB joint world positions are anatomical.

## Where the skeleton lives in the files

- The full skeleton is in the .mcd files' BONE chunk: `[size][f32 2.0]
  [f32 0.1][u32 count][records ~33B: u32 flags, u16 idx, u16 parent,
  6f pos+euler, u8]` — parsed by `tools/mcd2glb/mcd.py` (`_parse_bones`).
- baseModel.mcd carries the 175-bone core; Attire.mcd files carry supersets
  (core + hair/cloth). The GLB uses a UNIFIED skeleton (base bones first,
  then each file's new bones by name) with skin indices remapped through
  bone names.
- 157 .mcd files in hand (6 extracted CAKs on the VM `/data/2k` + 52 local
  in `~/workspace/joemashups-wireup/extracted/`). NOTHING is missing for the
  rig itself — the skeleton is fully in hand. The remaining 8 unextracted
  CAKs would add more characters/attires, not a different skeleton.

## What this unlocks

- **Auto-rig lane:** the 175-joint core (male + female variants) is the
  reference rig for every unrigged model. Note sent to
  `~/workspace/bannon-auto-rig/UNIVERSAL_RIG_NOTE.md`.
- **Phase 2:** retarget Bannon's models onto this rig (proof set first).
  Bannon's current rigs are Mixamo-style (~65 joints); the 2K rig has full
  fingers, face, and helper bones Bannon lacks.
- **Phase 3:** 2K26's clip rotations animate THESE joints — once the
  rotation-frame conversion is solved, every 2K26 clip retargets onto any
  model on this rig, including Bannon's.
