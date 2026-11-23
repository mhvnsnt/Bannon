# Bannon — CAS swappable inventory (measured from files, 2026-11-22/23)

Owner order 2026-11-22, Lane 3 (swap proof). **Workspace only — nothing
pushed, merged, or live.** This file is the measured ground truth the swap
brick (`bannon-cas-swap/bannon-cas-swap.js`) encodes. Every number below was
measured from the 4 fighter GLBs in `~/workspace/bannon-list3-work/glb/` and
the texture `.dds` files in `~/workspace/bannon-list3-work/mcd-stage/` on
2026-11-23. Nothing is copied from another lane's claims without re-measure.

## 0. Sources measured

- `finn_balor_2019.glb` 3,551,084 B, 195 nodes, 17 meshes, 71,927 tris
- `big_cass.glb` 4,040,840 B, 190 nodes, 14 meshes, 90,344 tris
- `elias.glb` 3,706,116 B, 330 nodes, 19 meshes, 72,333 tris
- `enzo_amore.glb` 3,580,532 B, 483 nodes, 20 meshes, 72,224 tris
- Total 4 fighters: 15,078,128 B, 308,828 tris.
- Textures: per-character `.dds` under `mcd-stage/` — FinnBalorEntrancePort
  (Finn), EnzoAndCassPorts (Big Cass, Enzo Amore), EliasPorts (Elias).
  Color (`*_color.dds`) files only: Finn 12 (27,264,712 B), Cass 9
  (15,948,428 B), Elias 12 (19,225,624 B), Enzo 22 (12,979,792 B) —
  55 files, 75,418,556 B. All `.dds` per character (incl. `_nrm`,
  `_flow`, `_rai`): Finn 26 (97,871,240 B), Cass 21 (70,913,360 B),
  Elias 29 (91,935,132 B), Enzo 46 (37,144,816 B).
- All 4 GLBs: 0 embedded animations, 0 embedded images/textures,
  1 material (`2k26_default`), max 4 influences/vertex (`JOINTS_0` only),
  **0 morph targets in any primitive of any model** (checked `targets`).
- Hair-growth brick: `bannon-hair-growth-bricks/` — 19/19 tests pass
  (re-run 2026-11-23). CAS-parts lane: `bannon-cas-parts/` — 24/24 tests
  pass on final re-run 2026-11-23 (one earlier run showed 19 passed /
  2 failed while a parallel lane was editing the file; do not quote that
  run — the file changed under measurement).

## 1. Shared skeleton — why most meshes transplant cleanly

- Common nodes across all 4 models: **184**. Common skin joints: **175**.
- Common `J_` nodes: **100** — Finn and Cass have exactly the same 100;
  Elias and Enzo add only `J_Hair` + `J_Hair_b` (102 each).
- `H_` helpers: 74 in every model (twists/jiggle/RBF — NOT hair).
- Every model has a `J_Opponent` node (paired-opponent root, not a skeleton).
- Consequence: **every donor mesh except `M_Hair` is joint-compatible with
  every other model** — all of its weight>0 driving joints (excluding the
  static `vector` root) exist in the recipient's skin. The ONLY
  cross-character joint failures in the whole 4x4 matrix are the two rigged
  hair meshes (see §3). Joint compat was computed from `JOINTS_0` +
  `WEIGHTS_0` (weight>0 only), not from node-name lists.

## 2. Mesh presence matrix (X = mesh exists on that model)

| Mesh | Finn | Cass | Elias | Enzo | Category |
|---|---|---|---|---|---|
| M_Body | X | X | X | X | body |
| M_Head | X | X | X | X | face |
| M_Hair | X | X | X | X | hairstyles |
| M_Combinations | X | X | X | X | beard / face paint (carrier, UNVERIFIED) |
| M_EYE | X | X | X | X | eyes |
| M_Teeth | X | X | X | X | teeth |
| M_Tongue | X | X | X | X | (mouth interior, not a CAS category) |
| M_MouthBag | X | X | X | X | (mouth interior, not a CAS category) |
| M_TransB_eyelash / M_transB_eyelash | X | X | X | X | eyelashes (name case differs only) |
| M_Shoes | X | X | X | X | clothing |
| M_Bottoms | — | X | X | X | clothing |
| M_Tops | — | — | X | — | clothing |
| M_Jacket | X | — | — | — | clothing |
| M_Underwear | X | — | — | — | clothing |
| M_Socks | — | — | — | X | clothing |
| M_Outfit | — | — | — | X | clothing |
| M_L_Wrist | X | — | X | X | clothing / accessories |
| M_R_Wrist | X | — | X | X | clothing / accessories |
| M_R_wrist | — | X | — | — | clothing / accessories |
| M_L_Kneepad | X | — | — | — | clothing |
| M_R_Kneepad | X | — | — | — | clothing |
| M_R_Elbowpad | X | — | — | — | clothing |
| M_U_Acce | — | — | X | X | accessories |
| M_U_Acce2 | — | — | X | — | accessories |
| M_U_acce | — | X | — | — | accessories |
| M_L_a_acce | — | X | — | — | accessories |
| M_L_A_Acce | — | — | — | X | accessories |
| M_R_A_Acce | — | — | — | X | accessories |
| M_H_Other | — | — | X | — | hairstyles (2nd hair chunk) |
| M_Head_Caruncle | — | — | X | X | (eye-corner detail, not a CAS category) |
| M_transB_eyeshadow | — | — | X | — | (eyeshadow, no CAS slot of its own) |
| M_Pierce | — | — | — | X | accessories (nose piercing) |

Per-model mesh counts: Finn 17, Cass 14, Elias 19, Enzo 20.

### Correction to the parallel CAS-parts lane (measured, not assumed)

`bannon-cas-parts/bannon-cas-parts.js` `MODEL_SLOTS` is WRONG in four
places against the GLBs (re-measured 2026-11-23):

- It gives Finn `M_Tops`, `M_U_Acce`, `M_L_a_acce`, `M_R_wrist` — Finn
  has NONE of those. Finn's clothing is `M_Jacket` + `M_Underwear` +
  kneepads + elbowpad + wrists; he has no tops/bottoms/U_Acce at all.
- It gives Big Cass `M_Tops` — Cass has no `M_Tops` (his top half is
  bare `M_Body` + `M_U_acce`).
- It gives Enzo `M_Tops` — Enzo has no `M_Tops` (he has `M_Outfit` +
  `M_Socks` instead).
- It omits Elias `M_transB_eyeshadow`, `M_Head_Caruncle` and Finn/Cass
  kneepad/elbowpad meshes from the slot lists.

The swap brick uses the table above, not `MODEL_SLOTS`. The CAS-parts
catalogue (DLC names, OrionRewards 113-part count, suite structure) was
NOT re-measured here and is cited, not claimed, in the proof record.

## 3. Hair — the only joint-incompatible transplant

Weight>0 driving joints (excluding static `vector`):

| M_Hair donor | Driving joints | Hair joints | Finn skin has | Cass skin has | Elias skin has | Enzo skin has |
|---|---|---|---|---|---|---|
| Finn | 2 (`J_Head`, `H_Neck_tw`) | 0 | all | all | all | all |
| Cass | 1 (`J_Head`) | 0 | all | all | all | all |
| Elias | 133 (`J_Hair` + 132 strand joints) | 132 | **0 of 132** | **0 of 132** | all | 24 of 132 |
| Enzo | 279 (`J_Head` + 277 strand joints + `J_Hair`/`J_Hair_b` grouping) | 277 | **1 of 278** (`J_Head` only) | **1 of 278** | 20 of 278 | all |

Cross-character `M_Hair` verdicts (measured missing-joint counts):

- Finn hair -> Cass / Elias / Enzo: PROVEN (2 joints, all shared).
- Cass hair -> Finn / Elias / Enzo: PROVEN (1 joint, shared).
- Elias hair -> Finn: REFUSED — 132/132 hair joints missing (Finn has
  0 hair joints). Elias hair -> Cass: REFUSED — 132/132 missing.
  Elias hair -> Enzo: REFUSED — 108/132 missing (only 24 strand names
  coincide; chain links `Hair_b00_01`… do not exist on Enzo).
- Enzo hair -> Finn: REFUSED — 277/278 missing. Enzo hair -> Cass:
  REFUSED — 277/278 missing. Enzo hair -> Elias: REFUSED — 258/278
  missing (only 20 coincide, e.g. `Hair_b100` is Enzo-only).
- Hide hair (bald): PROVEN on all 4 — removing a mesh needs no joints.
- `M_H_Other` (Elias only, 1,412 tris, back/top of head, driven by
  `J_Head`/`H_Neck_tw`/`J_Neck`/`J_Chest`) -> anyone: PROVEN by joints.
  It is NOT a beard: 0 verts in the chin zone (measured by the hair-models
  lane, confirmed by bbox Y 1.73–1.92 here).

Hair extent (bbox Y): Finn 1.806–1.975 (short), Cass 1.84–2.009 (short),
Elias 1.448–1.97 (long, ~12 cm below chin), Enzo 1.583–2.024 (widest,
X +/-0.19). Hair moves only via `J_Head` in every clip in hand — 0 of
417 hair joints (132 Elias + 285 Enzo) are driven by any decoded clip.

## 4. Beard — no geometry anywhere

- **No mesh or node named beard / mustache / moustache / goatee /
  facial-hair exists in any of the 4 GLBs** (0 hits for all spellings).
  No `*beard*` / `*tattoo*` / `*mask*` / `*brow*` / `*paint*` texture
  file exists anywhere under `mcd-stage/` (one false hit:
  `headhair_mask.dds`, a hair mask, not a face mask).
- A beard on these models can only live in (a) the `M_Head` texture
  (`head_color.dds`, exists for all 4) or (b) the `M_Combinations`
  front-face overlay mesh (exists all 4; Finn 3,114 tris, Cass 2,672,
  Elias 3,059, Enzo 4,601; chin-to-brow, all verts front-facing).
- Geometry alone **cannot distinguish beard from face paint from any
  other facial overlay** on `M_Combinations`. The texture/visual check
  of `combinations_color.dds` was NOT done — the carrier is UNVERIFIED.
- `combinations_color.dds` exists ONLY for Enzo (plus
  `combinations_ALPHA_color.dds`). Finn, Cass and Elias have only
  `combinations_flow.dds` / `combinations_rai.dds` (no color map).
- `M_Combinations` skinning anomaly (measured): Finn and Cass versions
  are `J_Head`-driven; Elias and Enzo versions are weighted ONLY to the
  static `vector` root — on those two the overlay does not follow the
  head in the GLB as exported. A transplanted overlay onto Elias/Enzo
  inherits that caveat.
- Beard as a *style* exists only in the hair-growth brick as
  Bannon-original data (10 beard styles, Bannon-defined growth
  1.2 mm/day) — data-layer only, no geometry. "Big Cass beard on Enzo"
  is therefore REFUSED as a geometry swap: there is no Cass beard mesh
  or beard texture file to take.

## 5. Texture files per character (color maps — the swappable layer)

| Texture (color) | Finn | Cass | Elias | Enzo | Mesh it colours |
|---|---|---|---|---|---|
| head_color.dds | X | X | X | X | M_Head (skin, brows painted in) |
| body_color.dds | X | X | X | X | M_Body (skin, tattoos painted in if any) |
| eye_color.dds | X | X | X | X | M_EYE (eye color) |
| eyelash_color.dds | X | X | X | X | M_TransB_eyelash |
| hair_color.dds | — | — | — | X | M_Hair (hair color) |
| hair_ALPHA_color.dds | — | — | — | X | M_Hair (alpha variant) |
| combinations_color.dds | — | — | — | X | M_Combinations (beard/paint carrier, UNVERIFIED) |
| combinations_ALPHA_color.dds | — | — | — | X | M_Combinations (alpha variant) |
| tops_color.dds | — | — | X | — | M_Tops |
| bottoms_color.dds | — | X | X | X | M_Bottoms |
| shoes_color.dds | X | X | X | X | M_Shoes |
| jacket_color.dds | X | — | — | — | M_Jacket |
| underwear_color.dds | X | — | — | — | M_Underwear |
| socks_color.dds | — | — | — | X | M_Socks |
| outfit_color.dds | — | — | — | X | M_Outfit |
| h_other_color.dds | — | — | X | — | M_H_Other |
| pierce_color.dds | — | — | — | X | M_Pierce |
| u_acce_color.dds | — | X | X | X | M_U_Acce / M_U_acce |
| u_acce2_color.dds | — | — | X | — | M_U_Acce2 |
| eye_l_color.dds / eye_r_color.dds | — | — | — | X | M_EYE (per-eye variant) |
| head_flush.dds (Elias only) | — | — | X | — | M_Head (flush variant) |
| headhair_mask.dds (Elias CAS only) | — | — | X | — | (hair mask, CAS artifact) |

Notes:

- Finn/Cass/Elias hair has NO `hair_color.dds` — hair colour there lives
  in `COLOR_0` vertex colours on `M_Hair` (+ `hair_flow`/`hair_rai`
  maps). Hair-colour swap via DDS is proven only with Enzo as donor.
- `M_EYE` vertex counts: Finn/Cass/Elias 626, Enzo 578 — mesh swap is
  joint-compatible but the eye meshes are not identical topology.
- `M_Teeth` vertex counts: Finn/Cass/Enzo 4,700, Elias 4,960.
- `M_Body` vertex counts: Finn/Cass 12,699 (identical), Elias 12,767,
  Enzo 12,725. `M_Head`: Finn 4,310, Cass 4,307, Elias 4,040, Enzo 3,936.
  Body/head bboxes are near-identical across models (body X +/-0.86,
  Y 0.00–1.69; head X +/-0.14, Y 1.57–1.97) — same scale, same skeleton.
- All 4 GLBs carry `COLOR_0` vertex colours on `M_Hair`, `M_Head`,
  `M_Body`, `M_Teeth`, `M_Combinations` — skin/hair tint is partly
  vertex colour, partly texture. A texture-only swap does not move the
  vertex tint.

## 6. Categories with NO geometry and NO texture in hand

| Category | Geometry? | Texture? | Verdict | Supply (exact file/pack needed) |
|---|---|---|---|---|
| Eyebrows (independent) | No brow mesh/node | No brow texture | REFUSED (independent); brows are painted into `head_color.dds`, so they move only bundled with a skin-texture swap | A brow mesh or a separable brow texture / CAS brow part table |
| Tattoos | No tattoo mesh | No tattoo texture | REFUSED | A tattoo image file via the 2,000 Create-An-Image slots — none in hand |
| Masks | No mask mesh | No mask texture | REFUSED | Vega Mask (Street Fighter Elite Pack DLC, catalogued not in hand) or an authored mask mesh; Maime's wire mask is book-only, no mesh |
| Face paint (as a proven part) | No paint mesh | No paint texture file; `combinations_color.dds` only Enzo, meaning UNVERIFIED | UNVERIFIED (Enzo donor) / REFUSED (other donors) | Texture/visual check of `combinations_color.dds` + a named face-paint part table |
| Beard (as geometry) | No beard mesh | No beard texture | REFUSED (geometry); DATA only via hair-growth brick | A beard mesh, or the `combinations_color.dds` texture check proving the carrier |
| Body morph (sliders) | **0 morph targets in any GLB** | n/a | REFUSED (morph); body change = whole `M_Body` mesh swap only | Morph targets authored per model, or a 2K26 morph table decode |
| Face morph (sliders) | 0 morph targets | n/a | REFUSED (morph); face change = whole `M_Head` mesh swap only | Same as body morph |

## 7. Characters

### Model-backed (geometry proven where the table says so)

- Finn Bálor 2019 (`finn_balor_2019.glb`) — 177 skin joints, 17 meshes.
- Big Cass (`big_cass.glb`) — 175 skin joints, 14 meshes.
- Elias (`elias.glb`) — 310 skin joints, 19 meshes, 132-joint hair rig.
- Enzo Amore (`enzo_amore.glb`) — 462 skin joints, 20 meshes, 285-joint
  hair rig (mostly 1–2-node tufts), nose piercing `M_Pierce`.

### Data-only (no model in hand — data-layer swaps only)

- **Custom character** — no model file. Part assignment works at the
  data layer (CAS-parts catalog names + hair-growth Bannon-original
  styles); every mesh/texture swap REFUSES with "no model in hand".
- **Bannon / Marquis Deshaun Whitacre** — book-named. "Bannon" is
  Marquis's persona / defense mechanism, not a separate body (Book 1
  notes; cast file: "Marquis Whitacre (The Free Agent)",
  Protagonist/Redeemed Anti-Hero). No model in hand. Data layer only.
- **Finxsse** — book-named. Cast file: AWE Asset, "The Street Avenger
  (Independent brawler)", Independent Variable; Book 5 Level 99 Team
  Resistance with Maime. No model in hand. Data layer only.
- **Maime** — book-named. Book 5 Level 99: "Maime turned around, the
  wire mask glinting in the drone light", Team Resistance (Maime,
  Finxsse, Stick-Up, Cain Elias, Atlas Vance); runs SUNDAY NIGHT CORE
  UNLOCKED pirate feed (rosters record); also the inner antagonist voice
  born in the jail cell — a part of Marquis, not a separate body, per the
  book notes. The wire mask is a book fact with NO mesh in hand. No
  model in hand. Data layer only.

## 8. 2K26 suite structure (cited, not re-measured)

From the CAS-parts lane / public-source lane (NOT re-verified here):
200 CAS save slots, 2,000 Create-An-Image slots, 60 attire layers +
40 head/body layers, 2 attire slots per superstar (each in-ring +
entrance). Street Fighter Elite Pack: 15 parts announced, 14 names
captured (Vega Mask is the mask; Chun-Li Hair Buns is the hairstyle).
OrionRewards type 8: 113/113 CAS-part join — largest verified CAS-part
count in hand (repo-side, names need the Sdb join). No published
per-category part totals exist for 2K26/25/24/19/14 — any per-category
total must come from counting in-game or decoding the parts tables.
82/83 CAS screens unparsed (only `CAS_Screens.jsfb`, 159,872 B,
332 strings, parsed).


---

# APPENDIX — Lane 1 CAS Swappability Inventory (owner order 2026-11-22)

**Lane 1, added 2026-11-23. This appendix does NOT overwrite Lane 3's sections
above (§0–§8); it adds the Lane 1 measurements (SDB grep, .mcd staging,
mods on disk, repo Island totals, per-category named-parts table) and records
one direct disagreement with Lane 3 §4 — see "Beard correction" below. Where
Lane 1 and Lane 3 both measured the same GLB fact, Lane 3's matrix (§2) is
the authority and is NOT repeated here except to confirm agreement.**

## L1.1 Per-category counts (measured from files in hand)

Status key: **in-hand** = mesh/texture file on disk, swappable now.
**named** = named in a source, file not in hand. **count-only** = a verified
total with no names attached. **0** = nothing in hand at all.

| Category | In-hand (swappable now) | Named, not in hand | Count-only (repo) | Zero / note |
|---|---|---|---|---|
| Clothing | 15 mesh instances: tops Jacket (Finn), Tops (Elias), Outfit (Enzo); Bottoms 3 models; Shoes 4/4; Socks (Enzo); Underwear (Finn); kneepads + elbowpad (Finn) | 7 SF DLC (Ryu Top/Pants, Bison Top/Pants/Cape/Boots, Chun-Li Dress/Boots) | — | Cass has no top mesh; Finn has no Bottoms (Underwear instead) |
| Hairstyles | 4 M_Hair meshes (1/model); rigs Elias 132 driven joints, Enzo 285, Finn/Cass 0 | 1 (Chun-Li Hair Buns, DLC) | — | 2K26 total hairstyles NOT in hand |
| Beard / facial hair | M_Combinations 4/4 (see correction) + head_color.dds 4/4 | 0 | — | 10 Bannon-original styles, choosable via overlay/texture |
| Skin | M_Body 4/4 + M_Head 4/4; tone = texture swap | 0 named tones | — | 40+ body templates is 2K26 structure (public source), values not in hand |
| Hair (system) | M_Hair 4/4; two-tone colour confirmed by SDB string; 11 Bannon dye colours | 0 | — | hair_color.dds FILE on disk only for Enzo (see L1.4); Finn/Cass/Elias hair tint is vertex COLOR_0 + flow/rai maps |
| Tattoos | 0 | 0 | — | SDB ENG "tattoo" 24 mentions only |
| Eyes | M_EYE 4/4 (626 verts Finn/Cass/Elias, 578 Enzo; 1,104 tris); eye_color 4/4 | 0 | — | 4 variants, 1 per model |
| Eyebrows | 0 meshes; painted into head_color.dds | 0 | — | SDB ENG "eyebrow" 6 mentions |
| Eyelashes | M_TransB_eyelash 4/4 (450–458 verts, 584 tris); eyelash_color 4/4 | 0 | — | 4 variants, 1 per model |
| Eye color | eye_color.dds texture 4/4 | 0 named values | — | Distinct eye-colour count unmeasured |
| Teeth | M_Teeth 4/4 (4,700–4,960 verts, 7,898 tris) + M_Tongue + M_MouthBag 4/4; J_Jaw, J_Tongue1–4, lower/upperTeeth 4/4 | 0 | — | 1 variant per model |
| Face | M_Head 4/4; M_Combinations 4/4; M_Head_Caruncle (Elias+Enzo); M_transB_eyeshadow (Elias); M_Pierce (Enzo) | 0 | — | Face morphing: 2K26 feature, no values in hand; 0 morph targets in any GLB (Lane 3 §0) |
| Body | M_Body 4/4, 1 variant per model | 0 | — | Body morph: 0 morph targets; swap = whole M_Body only |
| Accessories | 19 mesh instances (Finn 5, Cass 3, Elias 5, Enzo 6 — wrists, U_Acce/U_Acce2, A_Acce, Pierce) | 3 (Akuma Neckbeads, Chun-Li Wristbands, RP S6 part 1 unnamed) | — | Mesh names differ per model (M_L_Wrist vs M_L_a_acce vs M_L_A_Acce) — swaps need a name map |
| Masks | 0 | 1 (Vega Mask, SF DLC) | — | SDB "Masks %03d" format string; range not in SDB |
| Face paint | 0 named parts; carrier M_Combinations in hand | 0 | — | Same carrier as beard — texture check open |

**Named-parts total (CAS brick, current disk state): 35 named, 20 choosable**
— 10 Bannon hair + 10 Bannon beard (choosable), 14 SF Elite Pack + 1 RP S6
(catalogued/missing). Per-category named/choosable: hairstyle 11/10, beard
10/10, mask 1/0, top 3/0, bottom 2/0, shoes 2/0, gloves 1/0, hat 1/0,
accessory 3/0, entrance-gear 1/0, face-paint 0/0, tattoo 0/0, glasses 0/0,
belt 0/0, body-morph 0/0, skin-tone 0/0. (An earlier read of the brick showed
19 entries; the file changed under measurement — Lane 3 §0 records the brick
at 24/24 tests passing on final re-run 2026-11-23, and the disk now carries
the full 10+10 Bannon starter sets. This appendix uses the current disk state.)

**Largest verified 2K26 CAS-part counts (repo, counts only, no per-category
split):** Island decode — Available **1,617** / Purchasable **1,096** /
Rewards **122** / DLC **2** (total 2,837); OrionRewards 861 rows, type 8 =
**113/113** CAS-part join. These are all-parts totals; the hair/beard/
tattoo/mask/etc. subsets were never split out.

## L1.2 Beard correction — disagreement with Lane 3 §4, recorded honestly

**Owner correction (2026-11-22): beard geometry IS on a lot of models. Lane 1
measured it on 4/4 models in hand: M_Combinations — Finn 5,932 verts / 3,114
tris, Cass 4,650 / 2,672, Elias 3,988 / 3,059, Enzo 4,647 / 4,601 — chin-to-
brow (Finn Y 1.69–1.78, Cass 1.68–1.85, Elias 1.61–1.83, Enzo 1.62–1.83),
all verts front-facing. That IS facial geometry in the beard zone, and the
earlier "no beard mesh" claim is retired — it conflated naming with geometry.**
What is simultaneously true, and where Lane 3 §4's measurements stand:
no mesh/node in any of the **247 workspace GLBs** is *named* beard/mustache/
goatee/facial-hair (re-measured this lane: 247 files, 0 hits); the geometry's
file name is M_Combinations. Geometry alone cannot distinguish beard from
face paint on M_Combinations (texture/visual check of
combinations_color.dds still open), and Lane 3's skinning finding is
confirmed as a caveat: Finn/Cass M_Combinations is J_Head-driven, while
Elias/Enzo versions are weighted only to the static `vector` root in the
GLB as exported — a transplanted overlay onto Elias/Enzo inherits that.
**Lane 1 verdict: treat M_Combinations as the beard/face-paint facial-
geometry carrier (present 4/4), NOT as absent. Lane 3's "REFUSED (geometry)"
verdict is disputed per the owner correction; what remains REFUSED is a
separately-named beard mesh and a proven beard-vs-paint assignment per model.**

## L1.3 .mcd staging (measured this lane)

`bannon-list3-work/mcd-stage/` — **307 files: 36 .mcd, 209 .dds, 32 .DDS,
30 .mtls.** Of the 36 .mcd: **8 character** (4 BaseModel + 4 Attire — exactly
1 attire per model, no alternate-attire variants in hand) and **28
weapon/prop** across 13 unique weapon types (many duplicates across packs:
0005 table ×6, 4412 door ×4, 6333 guitar ×3, 4328 chair ×3, etc.).
No CAS parts table in any .mcd (binary; strings are not plaintext mesh
names — weak evidence only, per the hair-models lane). Texture-name counts
in mcd-stage: hair_flow/rai 4 each, eye_color 4, eyelash_color 4,
combinations_flow/rai 4 each, head_color 2+2 (.dds/.DDS case split),
body_color 2+2. Elias `BaseModel/CAS/headhair_mask.dds` is the only
CAS-directory file in hand.

## L1.4 Texture file vs GLB image-name nuance (correction to a first draft)

The textured GLBs *reference* image names `hair_color` (Cass, Enzo) and
`combinations_color` (Cass, Enzo), but the `.dds` FILES on disk exist only
for Enzo (Lane 3 §5 table: hair_color.dds and combinations_color.dds —
Enzo only; Finn/Cass/Elias have only flow/rai maps for those slots, and
their hair/skin tint lives partly in COLOR_0 vertex colours). A swap that
needs the .dds file therefore has Enzo as its only proven donor for hair
colour and combinations colour; Finn/Cass/Elias can only donate vertex
tint + flow/rai.

## L1.5 SDB strings (measured this lane — string mentions, NOT part counts)

ENG.strings.json downloaded live from the live host (200, 8,548,195 B,
**112,310 keys**; file kept at `bannon-cas-sdb-eng.json`); total SDB
**714,104** strings across 12 files + 6 Orion DBs (PR #227). Keyword
mentions in ENG: hair 71, beard 7, mustache/moustache 14, tattoo 24,
face paint 23, mask 105, hairstyle 0, eyebrow 6, eyelash 3, eye color 3,
teeth 22, skin 38, attire 328, outfit 38, shave/bald 9, hair dye/color 6,
"create-a-superstar" 21. Format strings proving numbered catalogues exist
somewhere (ranges NOT in the SDB): "Facial Hair Combo %03d",
"Masks %03d", "Body Paint Front / Back / Arms / Legs %03d". No "Hair %d" /
"Beard %d" / "Tattoo %d" numbered strings in ENG. Two-tone hair confirmed
by SDB string: "Hair and Facial Hair can have up to two colors… Blend
Point… Blend Sharpness…". Orion + non-ENG SDB files NOT grepped this lane.

## L1.6 Mods on disk (measured this lane)

**7.9 GB total** (measured; the task note said 5.6 GB — on-disk total is
7.9 GB: mega-batch 2.6 GB, eras-2k26-b4g.zip 1.5 GB, extracted 1.3 GB,
EnzoAndCassPorts.zip 1.1 GB, remainder smaller packs). Extracted +
mega-batch = **110 files, 0 character / superstar / costume / CAS files
by name**; listings grep: the only hair files are the 4 fighters' own hair
textures + Elias headhair_mask.dds; eras listing: 0 CAS/hair/attire hits.
**Mods contribute 0 CAS clothing/hair parts.** (altbelts-2k26.zip is belts
as props, not CAS parts.)

## L1.7 Repo checks (read-only, GitHub connected, this lane)

`assets/data/godwithin/island/` exists on main; `island.json` counts:
cas_parts_registry 4, features_orion 396, quests 21. The 1,617 / 1,096 /
122 / 2 Island CAS totals are cited from workspace records of the Island
decode; no per-category split was found in the repo files checked this
lane (code search on bare numbers returns numeric noise; the registries
themselves were not downloaded). 80 stock GLBs / 936 charIds are repo-only
(PRs #358–#367 / #385); **0 stock GLBs on disk**, so no stock hairstyle /
beard / outfit / mask can be counted or swapped from here, and stock models
were NOT scanned for beard-named meshes.

## L1.8 2K26 CAS structure facts (verified, public source — structure, not parts)

200 CAS slots, 2,000 Create-An-Image slots, 60 attire layers + 40 head/body
layers, 40+ body templates, two attire slots per superstar (each in-ring +
entrance), two-tone hair colour blending, deeper body/face morphing. Hair is
a head/body-layer part, independent of attire. ("Two attire slots" carried
over from 2K25 documentation, not separately re-verified for 2K26.)

## L1.9 What is missing and why (Lane 1)

1. **Per-category 2K26 part totals** — no public source publishes them and no
   decoded table in hand splits them. Needs: decode of the CAS parts tables.
2. **The parts tables themselves** — only 1 of 83 CAS screens parsed
   (CAS_Screens.jsfb, 159,872 B, 332 strings); 82/83 unparsed. The 4 CAS
   registries in island.json are counts only in hand.
3. **Stock-model parts** — 936 charIds / 80 stock GLBs are repo-only, 0 on
   disk. Needs: repo pull of the stock GLBs (or the audit's per-model mesh
   lists, if they exist).
4. **Tattoos / masks / face paint / glasses / belts as files** — 0 in hand;
   nothing of those types has ever been extracted to the workspace.
5. **Eyebrows / eye colour / skin tone as enumerated values** — 0; they live
   in textures never enumerated per variant.
6. **Beard-vs-face-paint disambiguation** — open; needs a visual check of
   combinations_color.dds per model.
7. **SDB Orion + non-ENG** — not grepped (ENG only). The SDB is strings, not
   a parts table; it cannot yield part counts by itself.
8. **CAS brick MODEL_SLOTS errors** — Lane 3 §2 (confirmed against the GLB
   matrix): the brick wrongly gives Finn M_Tops/M_U_Acce/M_L_a_acce/M_R_wrist,
   Cass M_Tops, Enzo M_Tops, and omits Elias eyeshadow/caruncle and Finn/Cass
   kneepad/elbowpad meshes. Any swap logic must use the GLB matrix, not
   MODEL_SLOTS, until the brick is fixed.
