# Bannon — Hair Growth System: Models Audit (hair rigs in hand)

**Date:** 2026-11-22. **Owner order 2026-11-22.** **Scope:** the 4 fighter GLBs in
`~/workspace/bannon-list3-work/glb/` (plain, untextured GLBs; textured twins exist in
`glb-textured/` with the same geometry). All numbers below were measured from the files
(GLB JSON chunk + JOINTS_0/WEIGHTS_0 skin weights + POSITION bboxes), not copied from
any prior doc. Clip-bone identification uses the AnimIT bone hash, verified here to be
FNV-1a 64 of the bone name (FNV-1a("J_Root") = `1F4DA262FC146772`, present in the clips).

**Headline:** only 2 of the 4 models have a hair rig at all. **Zero** hair joints are
driven by **any** clip in hand. **CORRECTION 2026-11-22 (owner: "there IS beard
geometry on a lot of them"):** the first version of this doc said "no beard mesh,
beard joint, or beard style table anywhere in hand". That was WRONG in substance.
The beard IS on the models — it is painted into `head_color.dds` on `M_Head` for
**all four fighters** (eye-checked on the textures, see §3), and the 2K26 CAS
facial-hair parts system exists in the strings in hand. What is true is only the
narrow version: no mesh/node/material is NAMED beard, and no beard JOINT exists.
Full verification: `~/workspace/bannon-beard-geometry-verified.md`.

## 1. Per-model hair rig status (measured)

| Model | Nodes | Skin joints | Meshes | Tris | Hair joints in skin | Hair joints influencing ≥1 vert | Hair mesh |
|---|---|---|---|---|---|---|---|
| Finn Bálor 2019 (`finn_balor_2019.glb`, 3,551,084 B) | 195 | 177 | 17 | 71,927 | **0** | 0 | M_Hair 6,872 tris / 9,001 verts |
| Big Cass (`big_cass.glb`, 4,040,840 B) | 190 | 175 | 14 | 90,344 | **0** | 0 | M_Hair 9,596 tris / 9,277 verts |
| Elias (`elias.glb`, 3,706,116 B) | 330 | 310 | 19 | 72,333 | **134** | **132** | M_Hair 8,142 tris / 8,685 verts |
| Enzo Amore (`enzo_amore.glb`, 3,580,532 B) | 483 | 462 | 20 | 72,224 | **287** | **285** | M_Hair 7,459 tris / 7,101 verts |

No GLB contains any glTF animation (`animations: 0` in all four).

### Finn Bálor 2019 — no hair rig (mesh only)
- Hair-named joints: **0**. The only hair item is the mesh node `M_Hair`.
- `M_Hair` skinning: 9,001/9,001 vert refs to `J_Head` (+ 38 overlapping refs to
  `H_Neck_tw`). The whole haircut is rigid to the head.
- Hair extent Y 1.81–1.97 (head Y 1.58–1.96): short hair, sits on top of the head.
- No beard mesh/node. Face joints present: `J_Jaw`, `J_Tongue1–4`, `J_lowerTeeth`,
  `J_upperTeeth`, `J_Eye_L/R`.

### Big Cass — no hair rig (mesh only)
- Hair-named joints: **0**. Only the mesh node `M_Hair`.
- `M_Hair` skinning: 9,277/9,277 vert refs to `J_Head`. Rigid to the head.
- Hair extent Y 1.84–2.01: short hair.
- No beard mesh/node. Same face joints as Finn.

### Elias — real hair rig, 132 driven joints (best rigged model)
- Hair-named nodes: **135** = `J_Hair` + `J_Hair_b` + 19 strand roots
  (`Hair_b00`–`Hair_b18`) + 113 chain links, plus the `M_Hair` mesh node.
- Skin hair joints: **134**; **132 influence ≥1 vert**. The 2 zero-influence joints
  are grouping nodes, not dead strands: `J_Hair_b` (parent of all 19 strands) and
  `Hair_b18` (strand root; its chain `Hair_b18_00`–`_04` does influence verts).
- Strand chains: 19 roots, depths (nodes incl. root) 4–9 — histogram 9:1, 8:8,
  7:3, 6:4, 5:2, 4:1. Longest chain is `Hair_b14` (9 nodes). These are long
  chains: real strand-length growth is representable.
- `M_Hair` skinning: 21,552 hair vert-refs, driven **only** by hair joints (no
  `J_Head` refs). `J_Hair` alone carries 6,163 refs — the scalp-cap mass; strand
  joints carry ~30–360 refs each (top: `Hair_b07_01` 362, `Hair_b07_00` 314).
- Hair extent Y 1.45–1.97 (head bottom 1.57): **long hair, hangs ~12 cm below the
  chin** to the upper chest. Longest hair in hand.
- Extra head piece `M_H_Other` (1,412 tris, material `h_other`, texture
  `h_other_color.dds`): Y 1.73–1.92, **0 verts in the chin zone**, 387 back verts,
  193 front verts — a back/top-of-head second hair chunk, NOT a beard. Driven by
  `J_Head` (913 refs) / `H_Neck_tw` / `J_Neck` / `J_Chest`; **no hair joints**.
- Only model with an `FA_Comb01` node. Also has `M_Head_Caruncle` (672 tris).
- `J_Hair` parent is `J_Head` (translation ~0, identity rotation).

### Enzo Amore — biggest hair rig, 285 driven joints, but shallow tufts
- Hair-named nodes: **288** = `J_Hair` + `J_Hair_b` + **158 strand roots**
  (`Hair_b00`–`Hair_b157`) + 127 chain links, plus the `M_Hair` mesh node.
- Skin hair joints: **287**; **285 influence ≥1 vert**. The 2 zero-influence
  joints are `J_Hair` and `J_Hair_b` — pure grouping roots (unlike Elias, where
  `J_Hair` carries the scalp cap).
- Strand chains: 158 roots, depths (nodes incl. root) histogram 2:93, 1:49,
  3:15, 5:1. **Mostly 1–2 nodes: a many-short-tufts rig, not long strands.**
  Longest chain is `Hair_b157` (5 nodes).
- `M_Hair` skinning: 6,299 hair vert-refs across 285 joints (top chain
  `Hair_b157`: 698/511/456/431/329 refs) **BUT `J_Head` also drives 4,402 vert
  refs of `M_Hair`** — a large part of Enzo's hair mesh is rigid-to-head and
  only the minority is strand-driven. Growth by strand scaling would be patchy.
- Hair extent Y 1.58–2.02, X ±0.19 (widest hair in hand).
- Also has `M_Head_Caruncle` (672 tris) and `M_Pierce` (182 tris, nose piercing).
- `J_Hair` parent is `J_Head`.

### `H_` prefix is NOT hair — do not miscount
All four models have **74 `H_`-prefixed nodes**, and they are helpers/twists/jiggle
(`H_Neck_tw`, `H_Trap_L/R`, `H_Elbow_*_tw`, `H_Delt_*`, `H_Lat_Jig_*`,
`H_Pec_Jig_*`, `H_Gut_Jig_*`, `H_Quad_Jig_*`, `H_*_RBF_*`), present identically
in the rig-less Finn/Cass. Only `J_Hair` / `Hair_b*` are hair. (The task's
"132-joint" Elias and "285-joint" Enzo figures are the **influencing** counts,
confirmed here: 134/287 in skin minus the 2 grouping nodes each.)

### Zero-influence joints (context)
53–61 skin joints per model influence no verts at all (`vector`, `J_Root`,
`J_Dock`, `J_Opponent`, cameras, `J_FootIK_*`, fingertip `F3` joints, jiggle/RBF
helpers). That is normal — the only hair-relevant zero-influence joints are the
2 grouping nodes per rigged model listed above.

## 2. Driven vs undriven — which hair joints any clip in hand drives

**Answer: none. 0 of 417 hair joints (132 Elias + 285 Enzo) are driven by any
clip in hand.**

### The 135 decoded mod clips (2K26 AnimIT, local)
- Location: `bannon-modded-move-packs/landing/stage/assets/moves/2k26/clips-animit/`
  — 135 clip JSONs (+ `clips-manifest.json`: 234 entries total, 97 stock + 137
  mod rows / 135 files; the local dir holds the 135 mod files).
- Track counts: 26 tracks (30 files) / 64 tracks (25) / 73 tracks (80).
- **Distinct bone hashes across all 135 clips: 74.** Bone hash = FNV-1a 64 of the
  bone name (verified against `J_Root`).
- **72 of 74 map to named core joints:** `J_Root`, `J_Hips`, `J_Spine1/2`,
  `J_Chest`, `J_Neck`, `J_Head`, clavicles, shoulders, elbows, wrists, all finger
  joints, legs, knees, feet, toes, `J_Dock`, `J_Opponent`, `J_FootIK_L/R`,
  `J_Cam1/2` + `_fov`, `J_Cam_Offset`, `J_anim_origin`, `vector`. Tested against
  610 candidate names (`skeleton_ref_26.json` + all four GLBs' node names,
  including every `Hair_b*` chain joint, `J_Hair`, `J_Hair_b`, `FA_Comb01`).
- **Hair names among clip bones: none.** `J_Hair`, `J_Hair_b`, `Hair_b00` hashes
  do not appear in any clip.
- 2 hashes remain unidentified — `9A7CE19BAA54C278` (in ~all clips; bone index 0
  in 73-track clips, before `J_Root`) and `4914E7A0F409752C` (3 files, all
  26-track; bone index 0, before `J_Hips`). Both sit at bone index 0, **before
  `J_Root`** — root-level bones, not descendants of `J_Head` where every hair
  joint lives — and no hair name (including guesses `J_Beard`, `J_Mustache`,
  `Hair`, `J_Ponytail`, `J_Fringe`, etc.) hashes to either. Most likely a
  clip/skeleton root whose name is not in any GLB or `skeleton_ref_26` in hand.
  They are provably not hair joints by position + name-hash exclusion.

### Chop 4662 ('Reach - Chop', the 1 live clip)
- The chop JSON (`17926A6CD2694320.json`, 138f, 73 tracks per the manifest and
  `bannon-all-clips-100/inventory.md`) is **NOT in this workspace** — it lives in
  the repo (PR #353). It could not be inspected directly here.
- Inference, flagged as such: the 73-track bone set is the same across all 80
  local 73-track clips (74 distinct hashes total = the 73-track set + the one
  26-track-only root hash), so the chop's 73 tracks are the same core set with
  **no hair tracks**. A repo-side check of the chop file would confirm it.

### VPW2 clips (15 files, `bannon-all-clips-100/vpw2-clips/`)
- FK position-only poses: 18 keys (`pelvis`, `spineLow/Mid`, `chest`, `neck`,
  `head`, `shL/R`, `elL/R`, `haL/R`, `hipL/R`, `knL/R`, `ftL/R`). No joint
  rotations, no hair.

### The reference skeleton has no hair either
- `bannon-models-fighting/skeleton_ref_26.json`: **166 joints, zero hair keys,
  zero `FA_` keys.** Jiggle params exist only for `H_*_Jig` helpers
  (lat/pec/gut/quad) — none for hair. The skeleton the clip pipeline decodes
  against structurally cannot carry hair, so the clip pipeline cannot drive hair
  today even in principle.

### Consequence
In every clip in hand, hair moves **only via `J_Head`**: the whole haircut
follows the head rigidly and every strand joint sits at rest pose. Hair is
effectively rigid in all 135 clips + the chop. No secondary hair motion exists
in hand.

## 3. Face / beard geometry — CORRECTED 2026-11-22 (owner was right)

**The beard IS on the models. Verified eye-checked, not inferred.**

- **Painted beard in `head_color.dds` (M_Head) — 4 of 4 fighters.** Each fighter's
  2048×2048 head texture (Enzo 1024×1024) shows a full painted beard + moustache:
  Finn Bálor (full beard + moustache), Big Cass (full beard + moustache + soul
  patch), Elias (full dark beard), Enzo Amore (full beard + moustache). This is
  how 2K26 does a scanned superstar's beard: it is baked into the head texture,
  not a separate mesh. The first version of this doc missed it because it only
  searched mesh/node NAMES for "beard" — the texture was never looked at.
- **No mesh/node/material NAMED beard/mustache/goatee/facial-hair exists** in any
  of the 247 GLBs in the workspace (mesh + node + material name scan, 0 hits),
  nor in any of the four fighters' `.mcd` source files (strings scan: only
  `FA_Comb01` and `Hair_b*` match). The beard is real; it is just not named
  `M_Beard`. "No beard mesh" was true only in that narrow name sense.
- **No beard JOINT exists** in any model (no `J_Beard` / `J_Mustache` node in any
  GLB or `.mcd`). Beard length cannot be driven by a rig joint — it is a
  texture / card swap.
- **M_Combinations is the facial-hair card mesh — VERIFIED, not a guess.**
  Front-face overlay mesh, chin-to-brow, 100% `J_Head`-driven, present in all
  four models (Finn 3,114 tris, Cass 2,672, Elias 3,059, Enzo 4,601). Its chin-zone
  Z max vs M_Head Z max: Finn 0.156/0.153 (flush), Cass 0.163/0.150, Elias
  0.190/0.144 (4.7 cm proud), Enzo 0.179/0.157. Enzo carries it TEXTURED with
  hair-strand alpha cards (`combinations_color.dds`, material `jm_combinations`,
  eye-checked: strand cards on black); Finn/Elias/Cass carry it FLAT
  (`jm_combinations_flat`, only `combinations_flow`/`rai` DDS, no color DDS).
  `FA_Comb01` node exists only on Elias (BaseModel + Attire `.mcd` and GLB).
- **2K26 CAS facial-hair parts system EXISTS in the strings in hand**
  (`bannon-show-mode-play/ENG.strings.json`, 112,310 strings): FACIAL HAIR
  (BEARD), (FULL BEARD), (GOATEE), (MOUSTACHE), (SIDEBURNS), "Facial Hair Combo
  %03d", "Goatees %03d", "Mustaches %03d", "Sideburns %03d", "Hair %03d",
  HAIR DYE, TWO TONE HAIR COLOR, FACIAL HAIR COLOR ("Hair and Facial Hair can
  have up to two colors"), BODY HAIR (ARM/BACK/CHEST/LEG/STOMACH/LEFT/RIGHT),
  and "Mask vs. Hair Match". Categories verified; individual style COUNTS are
  not in hand (no CAS parts table).
- **Per-stage beard variants do NOT exist in hand.** Each fighter has exactly
  ONE `head_color.dds` (their own default beard). Growing a beard from
  clean-shaven to long needs new head_color variants authored per stage, or a
  M_Combinations card set per stage. The brick now reports this honestly via
  `beardVisualFor()` (variantNeeded is always true today).
- Face joints in hand (all models): `J_Jaw`, `J_Tongue1–4`, `J_lowerTeeth`,
  `J_upperTeeth`, `J_Eye_L/R`. None are beard-related.

## 4. Do any 2K26 files in hand describe hair styles / beard styles / attire slots?

**CORRECTED 2026-11-22: YES for the categories — the SDB strings in hand DO
describe them.** `bannon-show-mode-play/ENG.strings.json` (112,310 strings)
contains the CAS categories: FACIAL HAIR (BEARD), (FULL BEARD), (GOATEE),
(MOUSTACHE), (SIDEBURNS), "Facial Hair Combo %03d", "Goatees %03d", "Mustaches
%03d", "Sideburns %03d", "Hair %03d", HAIR DYE, TWO TONE HAIR COLOR, FACIAL
HAIR COLOR, BODY HAIR categories, and "Mask vs. Hair Match". What is still NOT
in hand is the CAS parts table itself (individual style counts / IDs) and the
full 714,104-string SDB (repo PR #227) — only this 112,310-string ENG file was
grepped here. Do not invent style counts.

Searched: all four characters' `.mtls` files (binary; readable material names
only — `hair`, `h_other`, `combinations`, `tops`, `bottoms`, `shoes`, `u_acce`,
etc.), texture filenames (`hair_color/flow/rai.dds`, `hair_ALPHA_*`,
`headhair_mask.dds`), `wiring-manifest.json`, `convert-results.json`,
`texture-report.json`, the clips manifest, `skeleton_ref_26.json`, and workspace
`.md` records.

What IS in hand:
- **Per-character structure:** BaseModel + one Attire MCD each (Finn
  `576_Default_Attire`, Enzo `575_Default_Attire`, Elias `Attire`, Cass
  `Attire`). One attire per model; no alternate-attire variants in hand.
- **Mesh-level slot split, not a slot table:** the slot structure exists as
  meshes/materials (`M_Tops`, `M_Bottoms`, `M_Shoes`, `M_Hair`,
  `M_Combinations`, `M_U_Acce`, …) and texture sets, with no file defining slot
  IDs, style IDs, or which styles exist.
- **One CAS artifact:** Elias `BaseModel/CAS/headhair_mask.dds` — a mask texture
  only. No CAS parts table in hand.
- **Prior research lane** (`bannon-hair-growth-research.md` §3, 2026-11-22):
  2K26 has NO hair growth; hair is a head/body-layer CAS part independent of
  attire; 200 CAS slots / 2,000 image slots; no complete 2K26 hair catalog in
  hand; the SDB strings (714,104 strings, repo PR #227) were NOT grepped for
  hair in that lane and are not in this workspace. That SDB grep is still the
  open follow-up (needs repo access).
- Attire-slot counts (2 per superstar, in-ring + entrance) from that lane are
  carried over from 2K25 documentation, not separately re-verified for 2K26.

## 5. What a growth system needs, and what is feasible now

### Feasible NOW (no new rig, no new clips)
1. **Style swap** — hair is a separate mesh (`M_Hair`, + `M_H_Other` on Elias),
   so whole haircuts can be swapped between models/attires, and recoloured via
   `hair_color.dds` / two-tone blending (a 2K26 CAS feature per the research
   lane). Works for all four models.
2. **Shave / bald** — hide `M_Hair` (+ `M_H_Other`) = bald. Works for all four.
3. **Uniform scale of `M_Hair`** — a crude length illusion; rigid, follows
   `J_Head`, no strand motion. Works for all four, looks worst on Elias/Enzo
   (long/strand hair stretched as a solid).
4. **Beard, texture + cards — VERIFIED, and now wired.** The beard lives in
   `head_color.dds` (painted, all 4 fighters) + `M_Combinations` strand cards
   (textured on Enzo). Barber beard styles map to head_color variants /
   card sets; `beardVisualFor()` reports carrier + variantNeeded. Shave =
   swap to a no-beard head_color variant (must be authored — none in hand).
5. **State side** — the persistent stage index + timer design already exists
   (`bannon-hair-growth-bricks/`: scalp/beard mm, stages, freeze rule). The
   state machine is buildable now; only its visuals are limited to the swaps
   above.

### Needs a hair-system build
1. **Any per-frame strand motion.** No clip drives strand joints (§2). Options:
   (a) procedural secondary motion — spring/jiggle on the `Hair_b` chains,
   following the existing `H_*_Jig` param pattern (a hair jig table must be
   authored; none exists); (b) find/re-decode clips with hair tracks (the
   73-track set in hand has none — hair tracks, if they exist, are in undecoded
   banks among the 5,277 parsed / 169 AnimIT-full records); (c) bake authored
   strand animation per style.
2. **True length growth on rigged models** — progressively extend/scale the
   `Hair_b` chains. Representable on Elias (19 chains, 4–9 deep). On Enzo the
   tufts are 1–2 deep, so chain extension buys almost nothing; Enzo growth
   needs longer chains authored or a mesh morph.
3. **Finn / Cass: any rigged growth at all.** No hair rig exists. Needs a rig
   authored from scratch, or a transplant of the Elias/Enzo strand rigs
   retargeted to their heads (unproven — different head meshes, no shared hair
   skeleton in hand).
4. **Beard growth visuals.** No beard mesh or rig exists for ANY model — correct
   in the narrow sense — BUT the beard itself exists (painted head_color +
   M_Combinations cards, §3). What is missing is per-stage VARIANTS: a
   clean-shaven / stubble / short / long head_color per fighter, or a
   M_Combinations card set per stage. Author those; no new beard mesh needed.
5. **Clip pipeline.** `skeleton_ref_26.json` must gain the hair joints and the
   AnimIT bone-hash map must include them, or clips will keep ignoring hair
   even if hair tracks are found.

### Growth readiness ranking
1. **Elias** — only model where driven-hair growth is representable today
   (132 joints, long chains, `J_Hair` scalp cap). Prototype growth here.
2. **Enzo** — second (285 joints, but shallow tufts + large rigid-to-head
   portion of `M_Hair`).
3. **Finn Bálor / Big Cass** — mesh-only: swap / scale / hide only, until a rig
   is authored.

## 6. Method note
- GLB parsing: Python stdlib only (`struct`/`json`) on the JSON chunk and BIN
  chunk; skin influence counted from `JOINTS_0`/`WEIGHTS_0` with weight > 0.
- Clip bone identification: FNV-1a 64 of the bone name, verified by exact match
  on `J_Root` and 71 other core joints; 610 candidate names tested (166 from
  `skeleton_ref_26.json` + all node names from all four GLBs).
- Open verifications: (a) chop 4662's bone list, repo-side (file not in
  workspace); (b) DONE 2026-11-22 — `M_Combinations` carries hair-strand alpha
  cards (Enzo `combinations_color.dds`, eye-checked) and the painted beard is
  in `head_color.dds` on all four fighters (eye-checked); (c) DONE 2026-11-22 —
  SDB grep for hair/beard strings in `ENG.strings.json` (112,310 strings):
  5 CAS facial-hair categories + numbered formats + dye/two-tone + "Mask vs.
  Hair Match" (see §3). Still open: style COUNTS (no CAS parts table in hand);
  the full 714,104-string SDB (repo PR #227) was not re-grepped here.
