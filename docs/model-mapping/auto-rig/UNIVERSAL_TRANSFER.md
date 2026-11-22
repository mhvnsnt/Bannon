# Tier-2 Universal Transfer — rigging a static 2K model from the universal rig

Sting (Toxin) arrived from wave 3a (PR #222) as 7 STATIC GLBs: 0 bones,
0 skins, 0 joints. His WTF 2K23 `.mdl` files contain 0 bones by parse —
the mod export stripped the skeleton, a property of the mod files, not a
converter gap (the PR #221 `.mdl` skeleton fix cannot help: there are no
bones to parse). This document records how he was rigged, and how the
same transfer rigs any other static 2K model.

## The route: copy the skeleton verbatim, transfer only the weights

`tools/rigging/auto-rig/transfer_rig.py`, function `universal_transfer`.

- **Skeleton + inverse bind matrices: copied VERBATIM from the canonical
  male reference** (Cody Rhodes' 2K26 default attire GLB — exactly 175
  joints). Not fitted, not re-posed, not moved upright.
- **Skin weights: transferred by nearest-surface** (KD-tree + normal
  alignment, k=5) from the reference's verts to the target's verts.
- **Mesh data: untouched.** POSITION / NORMAL / TEXCOORD_0 / indices /
  materials are byte-identical to the static input (validator V7 proves
  it per primitive).

Why verbatim, not fitted:

1. **The 2K skeleton is a template.** Cody Rhodes' and Titus O'Neil's
   joint world positions are IDENTICAL on all 175 core joints, and
   J x IBM = identity for every joint of both files (max |M-I| = 0).
   Per-character proportions live in the MESH, not the skeleton — there
   is nothing to fit.
2. **The 2K skeleton frame is Y-DOWN** (180 deg about X vs the mesh;
   see PR #217 `phase3/ROTATION_FRAME.md`). Moving Sting's skeleton
   upright would break the FK convention every 2K clip relies on — he
   would flip upside-down under FK, and be the only 2K model in a
   different frame. The transferred rig keeps the Y-down frame.
3. **Twin transfer (Tier 1) does not apply** — no same-mesh twin exists
   for Sting, and its gates (p90 < 20 mm, median < 5 mm) are for
   same-model pairs.
4. **PR #217's `retarget_blender.py` does not apply** — it renames bones
   of an EXISTING rig in place, and Sting has no rig.

Precondition (checked, not assumed): the reference's rest skin map
M = J x IBM must be identity (< 1e-3) for every joint, else abort.
Gates: abort median > 50 mm or p90 > 200 mm (wrong pose/scale); warn
median > 25 mm, p90 > 100 mm, bad-normal > 10%. Female models raise
NotImplementedError (the Alexa Bliss Hair_b*/Ct_sim_* strip is not
implemented yet).

## Verification (Sting, all 7 attires — identical geometry)

- **Transfer:** median 8.11 mm, p90 20.94 mm, max 324.60 mm;
  bad-normal 14.74% (5,781/39,223). Per-mesh: M_Body median 5.88 mm.
  M_U_Acce (fringe) median 122.15 mm — no Cody counterpart, takes
  chest/jacket weights (correct behavior for a chest accessory). Face
  interior meshes (teeth/tongue/mouthbag/eyes/caruncle) have high
  bad-normal rates but small distances (3.6–6.8 mm medians) — nearby
  head verts carry head/jaw weights regardless.
- **Numeric V1–V11 (`validate_universal.py`): ALL PASS on all 7**,
  1 warning each. V4: IBMs byte-identical to the reference. V7: mesh
  bytes identical per primitive. V10 (donor-relative weighted
  centroids — absolute V10/V11 fail BY DESIGN on 2K files, Cody
  himself measures 1.45 m on J_Head): median 10 mm, p90 55 mm,
  max 76 mm. V11 rest identity: max delta 1.18e-07 m. V9: zero-weight
  joint set differs from the donor only by J_Leg_L/R — benign: on
  Cody they carry only 12/7 verts at max weight 0.032 (mean 0.015),
  zero dominant verts; Sting's thigh region is dominated by
  H_Hip_L_OS1/J_Hips/H_Hip_R_OS1 instead. Cosmetically nil.
- **Pose test (`pose_universal.py`, numpy, comparative vs the donor
  under the identical naive pose):** elbow moved 9.6% of verts (Cody
  8.2%), knee 9.5% (8.9%), shoulder 12.8% (11.7%), spine 68.7%
  (68.7%). Moved centroids within 25 mm on every joint. Same top
  meshes. Max displacements nearly identical (elbow 1.174 m vs
  1.181 m — the Y-down pivot artifact, identical on both by design).
  No NaN. Fringe moves with elbow (436 verts) and shoulder (528).
- **Compression round-trip (`compress_roundtrip_multi.py`, R1–R5):
  ALL PASS on all 7.** Diagnosed gltfpack behaviors: quantizes
  float32 WEIGHTS_0 to normalized UBYTE; welds 233 exact-duplicate
  verts (0.59%); merges M_Head + M_Head_Caruncle (same material,
  15 -> 14 meshes) and strips mesh names; normalizes zero-weight
  joint slots (skinning-identical). Residual: 15/38,990 verts
  (0.038%) differ — 13 dropped a <= 0.006-weight pair, 2 shoe verts
  differ <= 0.06 (weld-twin averaging). R2 IBM exact (max_diff 0.0),
  R3 names/order exact, R5 positions p99 0.061 mm. (Round-trip is
  validation-only: the landed GLBs are PLAIN, like PR #222's.)
- **Gate (PR #222's `verify_gate.py`, checks A0/A1/A2 run directly
  on the rigged GLBs): 7/7 PASS.** A1 now reads 175 joints (was 0).
  A2 identical to the wave-3a run (thigh 67%, chest 92%, shin 100%,
  painted faces N/A). A3/A4 unchanged by construction — the mesh
  bytes are identical, so the texture-assignment and parts-complete
  results from the 3a run still hold.
- **Blender renders (Cycles, 768x1024, same setup as the wave-3a
  renderer): 7 rest fronts, all look-checked** — textured, assembled,
  correct per-attire colors (havoc89/havoc93 bright green, iquit
  purple, njpw_rude white/silver, cotc_xv gold, poster teal-green,
  vs_rich91 pink). See `sting-renders/`.
- **Comparative naive-pose renders (Sting havoc89 vs Cody, same
  Blender pose: J_Elbow_L 90 deg + J_Knee_L 90 deg): identical
  behavior.** Both forearms swing across the body to the hip; both
  lower legs fold back with the boot crumpling at the ankle; nothing
  detaches, no tears, fringe follows the arm. See
  `sting-renders/sting_havoc89_posed.png` and
  `sting-renders/cody_posed.png`.

## What the posed renders do and do not prove

The naive-posed shape is NOT anatomically correct — on EITHER file.
A naive local rotation in the Y-down frame swings limbs around
inverted pivots. That is a property of the 2K frame, not a transfer
defect: the donor shows it identically, and the numeric pose test
confirms Sting's weights behave like Cody's to within 1.4 points /
25 mm. Correct posed deformation belongs to the FK bake
(PR #217's solved rotation frame — YZX intrinsic deltas, flipped
rest translations, left-side Y-mirror conjugation), which is a
program-level open item owned by the FK-bake / 2K-skinning lanes,
not by this transfer. Nobody has yet proven a posed 2K-native GLB
deforms correctly in the engine; rest pose works (identity).

## Wiring (this commit)

- `src/data/model_sources.json`: STING entry — `default_model` =
  `sting_havoc89.glb`, 4 attire slots (ring1 havoc89, entrance1
  vs_rich91, ring2 cotc_xv, entrance2 njpw_rude — first four
  chronologically, same precedent as SCOTT_HALL's 7-attire entry on
  PR #215, whose 3 extra attires are library-only), all 7
  `model_sources` entries `rigged: true`, status `rigged`,
  rig "175-joint 2K26 universal (auto-rig, Cody Rhodes donor)".
  I Quit, Havoc '93 and Superstar Poster are library-only until the
  4-slot attire schema grows.
- `tools/models/gen_model_wiring.py`: STING added to NEW_CANON (the
  wave-3a comment said he gets his row when the auto-rig follow-up
  rigs him — this is that follow-up).
- `BANNON_v150.html` + `BANNON_v150.src.html`: regenerated —
  CHAR_MODEL_DEFAULTS STING row (havoc89), 7 MODEL_LIBRARY rows
  (no more "(static — display only)"), CHAR_ALT_MODELS STING row
  with the 3 non-default slotted attires, BANNON_MODEL_SOURCES
  brick with the rigged STING entry. Verified in the branch itself.

## Running it

```
python3 tools/rigging/auto-rig/transfer_rig.py universal \
  <reference_rigged.glb> <target_static.glb> <out.glb>
python3 tools/rigging/auto-rig/validate_universal.py \
  <reference.glb> <rigged.glb>
python3 tools/rigging/auto-rig/pose_universal.py \
  <reference.glb> <rigged.glb>
python3 tools/rigging/auto-rig/compress_roundtrip_multi.py \
  <plain.glb> <compressed.glb> <roundtrip.glb>
```

Per-attire transfer stats: `sting-maps/sting_<attire>.map.json`.

## Merge note

`tools/rigging/auto-rig/transfer_rig.py` here SUPERSEDES PR #207's
copy: it contains both the twin mode (Tier 1, unchanged) and the
universal mode (Tier 2, new). At merge time, newest-wins on this
file is correct. The twin-mode validators (`validate_rigged.py`,
`pose_test.py`, `compress_roundtrip.py`) live only on PR #207's
branch; the universal-mode validators live here.
