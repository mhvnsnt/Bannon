# Bannon — CAS Appearance Variants Inventory (per category, per game)

**Date:** 2026-11-22/23. **Lane:** inventory only. **Status:** workspace record only — nothing here is live, wired into a CAS picker, or playable in-game.

**Rule followed throughout:** do NOT invent counts. Every number below is either
measured from a file in hand in this run, or quoted from a named workspace record
with that record cited — and where the two disagree, the disagreement is recorded,
not smoothed over. A string label is NOT a part count. A `%03d` format string proves
a numbered catalogue exists somewhere; it does NOT give its range or total.
A Bannon-original style name is NOT a 2K26 value and is labelled as such every time.

## 0. Definitions (read before quoting any number)

- **In hand** = a mesh / texture / file on disk in `~/workspace`, or a decoded table
  in the repo that this lane could point at by exact path. Swappable only where the
  swap-proof lane measured it.
- **Named** = a name/label exists in a source in hand (a string, a DLC announcement,
  a book fact, a Bannon-original list), but the part file itself is NOT in hand.
- **Choosable** = pickable right now. Two different meanings, kept separate:
  (a) **in-game choosable** — pickable in the live hosted Bannon build through a
  CAS picker. **Zero 2K26 CAS appearance variants are in-game choosable**
  (see §1.3: CAS scores 1 = structure only, no picker wired to 2K26 data);
  (b) **brick-choosable** — choosable in a headless workspace brick
  (`bannon-cas-parts`, `bannon-hair-growth-bricks`), i.e. data-layer only,
  no render, no live build. Every "choosable" number in §2 is (b) unless it
  says in-game.
- **Count-only** = a verified total with no names and no per-category split attached.
- **UNVERIFIED** = no file in hand and no public source in hand supplies the number.
  The honest answer for almost every per-category 2K26 total is UNVERIFIED (see §1.1).

## 1. 2K26 — headline (2K26 first, as tasked)

### 1.1 The one sentence that governs this whole file

**Per-category 2K26 totals are UNVERIFIED everywhere in hand.** No public source
publishes them, no decoded table in hand splits them, and no in-game count was run.
Do NOT quote a per-category 2K26 total (e.g. "2K26 has N hairstyles") from this file —
this file contains no such number, because none exists in hand.

### 1.2 Verified 2K26 aggregates (counts only, NO per-category split)

| Aggregate | Count | Exact source |
|---|---|---|
| Island CAS parts — Available | **1,617** | Island decode, cited in `~/workspace/bannon-2k-art-replacement-map.md:145`; repeated in `~/workspace/bannon-cas-parts-full-catalog.md` §1, `~/workspace/bannon-hair-growth-research.md:129-131`, `~/workspace/bannon-cas-swappable-inventory.md` App. L1.1 |
| Island CAS parts — Purchasable | **1,096** | Same source as above |
| Island CAS parts — Rewards | **122** | Same source as above |
| Island CAS parts — DLC | **2** | Same source as above |
| Combined total | **NOT QUOTED** | The four buckets' disjointness is not stated in any file, so 1,617+1,096+122+2 = 2,837 is NOT claimed (per `bannon-cas-parts-full-catalog.md` §1). The swappable-inventory appendix L1.1 does quote 2,837 as a sum — do not treat that as a verified combined total. |
| OrionRewards rows | **861 rows** | `OrionRewards.jsfb`, decoded; `~/workspace/bannon-2k26-choosable-inventory.md` §1 #12 |
| OrionRewards type 8 = CAS-part reward | **113 / 113 joined** | Same source; largest verified NAMED-able CAS-part subset in hand is still count-only by category — the 113 are not split by category anywhere |
| OrionRewards type 11 = weapon-prop reward | 17 / 17 joined | Same source (not appearance) |
| OrionRewards type 10 = superstar reward | 5 / 6 (charIds 1465–1469 named: Bobby Newton, Marshall Thompson, Odette Beaumont, Dahlia Hex, Delilah Hex) | Same source (not appearance) |
| Island files inventoried | 808 files, incl. **CASPartsRegistry 4 files** | `~/workspace/bannon-2k26-show-universe-island.md:136`; full path list repo `assets/data/godwithin/island-files.txt` (896 paths incl. dupes) |
| Island `.jsfb` decoded | 408 (12 bf02 + 396 bf03, 1.7 MB) → 637 KB compact tables, registries 12/12 | Repo `assets/data/godwithin/island.json` + `assets/data/godwithin/island/`; `~/workspace/bannon-2k26-choosable-inventory.md` §1 #12 |
| SDB strings, total | **714,104** (674,030 main + 40,074 Orion) | Repo `assets/data/wwe2k26-sdb/` (12 `.strings.json` + `_manifest.json`), PR #227 merged 2026-11-21 |
| SDB ENG file in workspace | **112,310 entries**, 8,548,195 B, SHA-256 `49b46193…` (live-verified) | `~/workspace/bannon-show-mode-play/ENG.strings.json` (also kept as `~/workspace/bannon-cas-sdb-eng.json`, same size) |
| CAS screens parsed | **1 / 83** — `CAS_Screens.jsfb`, 159,872 B, file id `CasS`, 332 strings | `~/workspace/bannon-2k26-choosable-inventory.md` §3; `~/workspace/bannon-2k-art-replacement-map.md:26`. 82/83 screens unparsed. |

What would supply the per-category split: decode the Island `CASPartsRegistry`
4 files (the 1,617/1,096/122/2 aggregate proves the table exists) + grep the full
714,104-string SDB (only the 112,310-string ENG file was grepped here and in the
prior lanes). The per-category split was **never run**.

### 1.3 2K26 suite structure (verified, structure — not part counts)

- **200 CAS save slots; 2,000 Create-An-Image slots** (doubled from 100 / 1,000 in
  2K25/2K24); **60 attire layers + 40 head/body layers; 40+ body templates;
  2 attire slots per superstar** (in-ring look + entrance look each);
  **two-tone hair** (colour A + colour B, Blend Point / Blend Sharpness);
  body/face morphing. Source: `~/workspace/bannon-cas-parts-full-catalog.md` §3,
  `~/workspace/bannon-hair-growth-research.md` §3. Caveat, carried from the
  research lane: the "two attire slots, each in-ring + entrance" count was
  documented for 2K25 (Operation Sports guide) and carried into 2K26 structure;
  it was not separately re-verified for 2K26 in that lane — the beard lane
  (`bannon-beard-geometry-verified.md` §1) records it as VERIFIED by the research
  lane. Do not overstate beyond that.
- **Hair is a head/body-layer part, not an attire-layer part** — changing attire
  never changes hair (`bannon-hair-growth-research.md` §3).
- **2K26 has NO hair growth.** Hair/beard growth in Bannon is Bannon-original,
  built on static 2K26 parts. There is no 2K26 growth timer, stage table, or
  tonic item to copy (`bannon-hair-growth-research.md` §3).
- **Hair vs Hair is NOT a match type in 2K26** (nor 2K14/2K20 per public lists);
  Bannon's Hair vs Hair is Bannon-original. `ENG.strings.json` does contain
  "Defeat Legado del Lotharios in a Mask vs. Hair Match" — "Mask vs. Hair Match"
  IS a 2K26 string; Hair vs Hair as a standalone match type is still NOT in the
  31-type list (`bannon-beard-geometry-verified.md` §3).
- **CAS in-game choosable: NO.** Only the parsed screen is `CAS_Screens.jsfb`
  (332 strings); no CAS picker is wired to 2K26 data; CAS scores 1 (structure)
  in the 28-system inventory (`bannon-2k26-choosable-inventory.md` §3).
  The CAS-parts brick (31/31 tests) and the swap bricks (158/158 + 27/27) are
  headless workspace drafts, not live, not appended, not rendered on a phone.

### 1.4 2K26 — ENG.strings.json: exact CAS labels in hand (labels, NOT part counts)

Measured this lane by direct grep of `~/workspace/bannon-show-mode-play/ENG.strings.json`
(112,310 entries). A label proves the category/menu exists in 2K26 CAS; it does
not give how many variants sit under it. String IDs are given so the next lane can
re-grep without re-deriving them.

**Numbered-catalogue format strings — 20 distinct values** (each proves a numbered
catalogue exists somewhere; the range/total is NOT in the SDB):

| Format string | String ID |
|---|---|
| `Hair %03d` | 3378041560 |
| `Facial Hair Combo %03d` | 3676216745 |
| `Goatees %03d` | 3657965868 |
| `Mustaches %03d` | 4233866567 |
| `Sideburns %03d` | 1101853469 |
| `Face Paint %03d` | 1681314170 |
| `Body Paint Front %03d` / `Body Paint Back %03d` / `Body Paint Arms %03d` / `Body Paint Legs %03d` | 4008675765 / 478415542 / 2006206733 / 4257184321 |
| `Body Hair Front %03d` / `Body Hair Back %03d` / `Body Hair Arms %03d` / `Body Hair Legs %03d` | 3689739818 / 696743209 / 987203293 / 2248133134 |
| `Eyebrows %03d` | 975564126 |
| `Eyes %03d` | 2522698361 |
| `Eyelids %03d` | 3360583261 |
| `Teeth %03d` | 2694284266 |
| `Scars %03d` | 2971165335 |
| `Masks %03d` | 680642988 |
| `Mask Designs %03d` | 3673836207 |

Note: there is NO `Hair %d` / `Beard %d` / `Tattoo %d` numbered string in ENG
(per the swappable-inventory appendix L1.5); the numbered tattoo catalogue, if it
exists, is not evidenced by an ENG format string. `Masks %03d` / `Mask Designs %03d`
are mask formats, not face-paint formats.

**Category labels (distinct values, with IDs where this lane re-verified them):**

| Category (task list) | Distinct ENG labels in hand | Count of labels | What the labels do NOT give |
|---|---|---|---|
| Hair (all lengths) | `HAIR` (1385107559), `HAIR & FACIAL PARTS`, `CHOOSE HAIR`, `HAIR SHAVE DESIGNS` (31141036, 601057085), `Hair %03d` (3378041560) | 5 distinct values | No hair-variant total; no named hairstyle list |
| Hair colour + two-tone | `HAIR COLOR` (1900094573), `FACIAL HAIR COLOR` (173957401), `HAIR DYE` (1257308335, 2832530532), `TWO TONE HAIR COLOR` (46313563), plus help text id 3342891912: "Hair and Facial Hair can have up to two colors. Apply a different color choice to Color 1 and Color 2… Blend Point… Blend Sharpness…" | 5 distinct values + 1 help text | **0 named/enumerated colour values** in hand |
| Beard / facial hair | `FACIAL HAIR` (1917337796), `FACIAL HAIR (BEARD)` (2547315555), `FACIAL HAIR (FULL BEARD)` (1765401971), `FACIAL HAIR (MOUSTACHE)` (1146528600), `FACIAL HAIR (GOATEE)` (1591248525), `FACIAL HAIR (SIDEBURNS)` (2542055134), `BEARD` (3075077194), `GOATEE` (116870808), `MOUSTACHE` (1877970262), `SIDEBURNS` (1003989207), `RUGGED MOUSTACHE` (2782809068), `RED BEARD` (3320500768), `Facial Hair Combo %03d`, `Goatees %03d`, `Mustaches %03d`, `Sideburns %03d` | **11 verified 2K26 labels** in the CAS-parts catalog sense (the first 11 rows of the beard lane's table: FACIAL HAIR, FULL BEARD, BEARD, MOUSTACHE, GOATEE, SIDEBURNS, RUGGED MOUSTACHE + the 4 `%03d` formats); 16 distinct values counting `RED BEARD` and the bare labels separately | No per-style counts; no string-ID → mesh-region mapping inside `M_Combinations` |
| Mustache | `FACIAL HAIR (MOUSTACHE)`, `MOUSTACHE`, `RUGGED MOUSTACHE`, `Mustaches %03d` | 4 distinct values | No mustache-variant total |
| Goatee | `FACIAL HAIR (GOATEE)`, `GOATEE`, `Goatees %03d` | 3 distinct values | No goatee-variant total |
| Sideburns | `FACIAL HAIR (SIDEBURNS)`, `SIDEBURNS`, `Sideburns %03d` | 3 distinct values | No sideburn-variant total |
| Full beard | `FACIAL HAIR (FULL BEARD)`, `BEARD`, `RED BEARD` | 3 distinct values | No full-beard-variant total |
| Face paint | `FACE PAINT` (2868286490), `NO FACE PAINT`, `FACE PAINT & FACE TATTOO` (986963959), `Face Paint %03d` (1681314170), `Body Paint Front/Back/Arms/Legs %03d` (4 formats above) | 4 distinct values + 4 body-paint formats | **0 named face-paint parts** in hand; 0 face-paint meshes/textures in hand |
| Eyelashes | `EYELASHES` (469317607) | 1 distinct value | No `%03d` format; no named eyelash variants. Mesh exists 4/4 (see §2.2) |
| Eyebrows | `EYEBROWS` (3818767875, 3948107073), `LEFT EYEBROW` (2070908919), `RIGHT EYEBROW` (563636263), `Eyebrows %03d` (975564126) | 4 distinct values | No brow mesh/node/texture in hand; brows are painted into `head_color.dds` |
| Eyes | `EYES`, `EYE (LEFT)`, `EYE (RIGHT)`, `LEFT EYE`, `RIGHT EYE`, `EYE LIDS`, `EYELID HEIGHT`, `EYE SOCKET DEPTH`, `EYE MAKEUP`, `Eyes %03d` (2522698361), `Eyelids %03d` (3360583261) | 11 distinct values | No named eye variants; eye-colour values unenumerated |
| Eye color | `EYE COLOR` (333320635) | 1 distinct value | **0 named eye-colour values** in hand |
| Teeth | `TEETH` (308203145), `REMOVE TEETH`, `TOOTH %d` (1102596186), `Teeth %03d` (2694284266) | 4 distinct values | No named teeth variants |
| Skin tones | `SKIN TONE` (520251581), `SKIN COLOR` (2886589093), `SKIN COLOR PICKUP` (1126646811) | 3 distinct values | **0 named skin tones** in hand; 40+ body templates is structure only |
| Scars | `MARKS & SCARS` (48492991), `SCARS`, `MOVABLE SCARS` (2030692780, 3885397327), `MOVABLE SCARS (BACK)` (2553452891), `(LEFT ARM)` (1291386288), `(LEFT LEG)` (2915274055), `(RIGHT ARM)` (3197337267), `(RIGHT LEG)` (1604849220), `(TORSO)` (1784224344), `Scars %03d` (2971165335), `BATTLE SCARS` | 9 distinct movable-scar values + `MARKS & SCARS` / `SCARS` / `BATTLE SCARS` | No scar-variant total; no scar mesh/texture in hand |
| Tattoos | `FACE TATTOO` (33634485), `FACE PAINT & FACE TATTOO`, `BODY TATTOO` (2683996218), `BODY TATTOO (ARM)` (2531293273), `(BACK)` (3164403528), `(LEFT ARM)` (2064015447), `(LEFT LEG)` (1571260351), `(LEG)` (3143917572), `(RIGHT ARM)` (2305680212), `(RIGHT LEG)` (2949383356), `(TORSO)` (1750504355) | 9 distinct body-tattoo values + face tattoo | **0 tattoo files in hand** (no mesh, texture, or image); no tattoo-variant total; no `Tattoo %03d` format in ENG |
| Body hair | `BODY HAIR` (957102611), `BODY HAIR (ARM)` (2184086977), `(BACK)` (1151642464), `(CHEST)` (3851273558), `(LEFT ARM)` (1132979731), `(LEFT LEG)` (1845755470), `(LEG)` (434682058), `(RIGHT ARM)` (2964221755), `(RIGHT LEG)` (2636805990), `(STOMACH)` (1524447868), `Body Hair Arms/Back/Front/Legs %03d` (4 formats) | **10 distinct body-hair values** + 4 formats | No body-hair-variant total; no body-hair mesh/texture in hand |

Keyword-mention counts (carried, method-dependent — these are string mentions,
NOT part counts; do not quote them as totals): per the swappable-inventory
appendix L1.5 (ENG, short strings only): hair 71, beard 7, mustache/moustache 14,
tattoo 24, face paint 23, mask 105, hairstyle 0, eyebrow 6, eyelash 3, eye color 3,
teeth 22, skin 38, attire 328, outfit 38, shave/bald 9, hair dye/color 6,
"create-a-superstar" 21. A raw substring grep gives larger numbers (e.g. "hair"
also matches "chair") — that is why the short-string method is the one cited.

## 2. 2K26 — what is actually in hand (meshes, textures, bricks)

### 2.1 The 4 fighter GLBs (the only character geometry on disk)

Source: `~/workspace/bannon-list3-work/glb/` — Finn Bálor 2019
(`finn_balor_2019.glb`, 3,551,084 B, 17 meshes, 177 skin joints, 71,927 tris),
Big Cass (`big_cass.glb`, 4,040,840 B, 14 meshes, 175 joints, 90,344 tris),
Elias (`elias.glb`, 3,706,116 B, 19 meshes, 310 joints, 72,333 tris),
Enzo Amore (`enzo_amore.glb`, 3,580,532 B, 20 meshes, 462 joints, 72,224 tris).
Total 4 fighters: 15,078,128 B, 308,828 tris. 80 stock GLBs / 936 charIds are
repo-only, 0 on disk — no stock hairstyle / beard / outfit / mask can be counted
or swapped from here. 247 workspace GLBs scanned for beard/mustache/goatee
names: **0 hits** in mesh + node + material names
(`~/workspace/bannon-beard-scan.txt`, `~/workspace/bannon-beard-allglb.txt`).

| Category | In hand (mesh/texture, per fighter) | Named | Choosable (brick, data-layer) | Exact source |
|---|---|---|---|---|
| Hair — `M_Hair` mesh | **4/4** (1 per fighter; Finn 9,001 verts / 6,872 tris; Cass 9,277 / 9,596; Elias 8,685 / 8,142; Enzo 7,101 / 7,459). Elias also `M_H_Other` (913 verts, back/top of head, 0 chin-zone verts — NOT a beard). `hair_color.dds` file exists **only for Enzo**; Finn/Cass/Elias hair tint is `COLOR_0` vertex colour + flow/rai maps. Elias `BaseModel/CAS/headhair_mask.dds` is the only CAS-directory file in hand. | 11 named in CAS brick (10 Bannon-original + Chun-Li Hair Buns DLC, not in hand) | 10 (Bannon-original, data only) | `~/workspace/bannon-cas-swappable-inventory.md` §§2,5; `~/workspace/bannon-cas-parts-full-catalog.md` §§3–4; `~/workspace/bannon-hair-growth-models.md` §1 |
| Hair joints / rig | Elias **132 influencing** (134 in skin incl. 2 grouping nodes); Enzo **285 influencing** (287 in skin incl. 2 grouping nodes); Finn/Cass **0**. Total influencing **417**. **0 of 417 driven by any clip in hand** (135 mod clips: 74 distinct bone hashes, 0 hair; chop 4662 not in workspace; VPW2 clips position-only, 18 keys, no hair). `skeleton_ref_26.json`: 166 joints, 0 hair keys. | — | — | `~/workspace/bannon-hair-growth-models.md` §§1–2; `~/workspace/bannon-cas-swap-proof.md` §3 (counting-convention note: 132 vs 134, 277 vs 287 — same geometry, different convention) |
| Beard / facial hair — `M_Combinations` mesh | **4/4** (Finn 5,932 verts / 3,114 tris; Cass 4,650 / 2,672; Elias 3,988 / 3,059; Enzo 4,647 / 4,601). Front-only lower-face shell, chin-to-brow; 100% rigid to `J_Head` in all four. **No mesh/node named beard/mustache/goatee exists** — the name is `M_Combinations`, not `M_Beard`. `combinations_color.dds` (strand-card texture) exists **only for Enzo**; Finn/Cass/Elias carry it FLAT (`jm_combinations_flat`, flow/rai only, no colour DDS). Painted beard in `head_color.dds` on `M_Head`: **4/4 eye-checked** (Finn full beard + moustache; Cass full beard + moustache + soul patch; Elias full dark beard; Enzo full beard + moustache). No beard joint (`J_Beard` / `J_Mustache` absent); Elias alone has `FA_Comb01`. | 21 named in CAS brick (10 Bannon-original + 11 verified 2K26 ENG labels, §1.4) | 10 (Bannon-original, data only) | `~/workspace/bannon-beard-geometry-verified.md` §§1–3; `~/workspace/bannon-cas-parts-full-catalog.md` §4; `~/workspace/_beard-scan/tex/` (eye-checked PNGs) |
| Face paint | **0 named parts; carrier `M_Combinations` in hand 4/4, meaning UNVERIFIED** (geometry alone cannot distinguish beard from face paint on that mesh; `combinations_color.dds` only Enzo). No paint mesh/texture as such. | 0 | 0 | `~/workspace/bannon-cas-swap-proof.md` §2 row 16; `~/workspace/bannon-cas-swappable-inventory.md` §6 |
| Eyelashes | `M_TransB_eyelash` / `M_transB_eyelash` mesh **4/4** (450–458 verts, 584 tris); `eyelash_color.dds` **4/4** | 0 named variants | 0 named; mesh swap PROVEN 12/12 pairs (see §2.3) | `~/workspace/bannon-cas-swappable-inventory.md` §§2,5; `~/workspace/bannon-cas-swap-proof.md` §2 row 9 |
| Eyebrows | **0** meshes/nodes/textures; brows painted into `head_color.dds` (moves only bundled with a skin-texture swap) | 0 | 0 independent | `~/workspace/bannon-cas-swap-proof.md` §2 row 8; `~/workspace/bannon-cas-swappable-inventory.md` §6 |
| Eyes | `M_EYE` mesh **4/4** (626 verts Finn/Cass/Elias, 578 Enzo; 1,104 tris); `eye_color.dds` **4/4** (Enzo also per-eye L/R) | 0 named variants | 0 named; mesh swap PROVEN 12/12 | `~/workspace/bannon-cas-swappable-inventory.md` §§2,5 |
| Eye color | `eye_color.dds` texture **4/4** | **0 named colour values** | 0 named; texture swap 12/12 (file-level, UV unmeasured) | Same as above |
| Teeth | `M_Teeth` **4/4** (4,700 verts Finn/Cass/Enzo, 4,960 Elias; 7,898 tris) + `M_Tongue` + `M_MouthBag` 4/4; joints `J_Jaw`, `J_Tongue1–4`, `J_lowerTeeth`, `J_upperTeeth` 4/4 | 0 named variants | 0 named; mesh swap PROVEN 12/12 | Same as above |
| Skin tones | `M_Body` **4/4** + `M_Head` **4/4**; tone = `head_color.dds` + `body_color.dds` texture swap, both exist all 4 | **0 named tones** | 0 named; texture swap 12/12 (file-level, UV unmeasured) | `~/workspace/bannon-cas-swap-proof.md` §2 row 4 |
| Scars | **0** scar meshes/textures in hand | 0 | 0 | `~/workspace/bannon-cas-swappable-inventory.md` §6 (no scar entry — nothing in hand); ENG labels §1.4 only |
| Tattoos | **0** tattoo meshes/textures/images in hand | 0 | 0 | `~/workspace/bannon-cas-swap-proof.md` §2 row 6; `~/workspace/bannon-cas-swappable-inventory.md` §6 |
| Body hair | **0** body-hair meshes/textures in hand | 0 | 0 | ENG labels §1.4 only |
| Face / body (carriers, for context) | `M_Head` 4/4 (Finn 4,310 verts, Cass 4,307, Elias 4,040, Enzo 3,936); `M_Body` 4/4 (12,699–12,767 verts); `M_Head_Caruncle` Elias+Enzo only; `M_transB_eyeshadow` Elias only; `M_Pierce` (nose piercing) Enzo only. **0 morph targets in any GLB** — body/face sliders have no mechanism; change = whole-mesh swap only. | — | Mesh swaps PROVEN 12/12 (face, body) | `~/workspace/bannon-cas-swappable-inventory.md` §§2,5–6 |

Per-model mesh counts: Finn 17, Cass 14, Elias 19, Enzo 20. Each model has exactly
**1 attire** (BaseModel + one Attire MCD), no alternates. `.mcd` files in workspace:
36 total (28 weapons/props + 8 fighter); the 8 fighter `.mcd` files in `mcd-stage/`
contain zero beard/facial/mustache/goatee/sideburn strings.

### 2.2 Hair / beard stages — clean-shaven / stubble / short / medium / long / very-long

**2K26 in-hand per-stage variants: 0 for every stage, for both hair and beard.**
Each fighter has exactly ONE `M_Hair` (their own haircut) and exactly ONE
`head_color.dds` (their own default painted beard). No clean-shaven / stubble /
short / long `head_color` variants exist in hand — not even clean-shaven: every
fighter has a painted beard by default. Per-stage variants must be AUTHORED per
fighter (or a `M_Combinations` card set per stage). No new beard mesh is needed —
the carriers already exist. Source: `~/workspace/bannon-beard-geometry-verified.md`
§5; `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js`
(`beardVisualFor()`: `variantNeeded: true` — always true today;
`perStageVariants: {count: 0}`).

What DOES exist per stage is Bannon-original, data-layer only (NOT 2K26 values):

| Stage (task wording) | Hair — Bannon-original named style (brick) | Beard — Bannon-original named style (brick) | In-hand 2K26 geometry variant for that stage |
|---|---|---|---|
| Clean-shaven / bald | `bald` — "Bald / shaved", 0 mm | `clean-shaven`, 0 mm | 0 (hide `M_Hair` = bald is PROVEN on all 4 as a hide; clean-shaven beard needs an authored no-beard `head_color` — none in hand) |
| Stubble | `buzz` — "Buzz cut", 3 mm | `stubble`, 1 mm | 0 |
| Short | `crew` (10 mm) + `short-crop` (15 mm) | `short-beard`, 10 mm (also `goatee` 10 mm, `soul-patch` 3 mm, `moustache-only` 5 mm in the short range) | 0 |
| Medium | `medium`, 60 mm (also `mohawk`, 60 mm) | `medium-beard`, 30 mm (also `mutton-chops` 20 mm, `full-beard` 30 mm) | 0 |
| Long | `long`, 150 mm (also `ponytail`, `topknot`, 150 mm) | `long-beard`, 80 mm | 0 |
| Very long | `very-long`, 300 mm | `very-long-beard`, 150 mm | 0 |

Brick source: `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js`
(`HAIR_STAGES` 6 stages, `BEARD_STAGES` 6 stages, `HAIR_STYLES` 10, `BEARD_STYLES` 10,
`DYE_COLORS` 11; tests 21/21). Growth curve is Bannon-defined mapping of the RDR2
decelerating curve (2, 2, 4, 8, 12, 20, 20 days/stage; beard stalls at long-beard,
tonic ×2/×4/×8 unlocks very-long) — see §7 for RDR2. Hair caps 300 mm, beard 150 mm
in the brick (Bannon-defined caps, not measurements).

**Hair colour variants + two-tone (2K26):** feature VERIFIED (ENG strings §1.4 +
help text id 3342891912: up to two colours, Blend Point, Blend Sharpness).
**Colour values in hand: 0 named/enumerated 2K26 colours.** Bannon brick:
**11 dye colours, choosable as data** — natural, black, brown, blonde, red, grey,
white, blue, purple, green, pink (`DYE_COLORS`, `bannon-hair-growth.js:561`).
`hair_color.dds` file exists only for Enzo, so a DDS colour swap is proven only
with Enzo as donor (3/12 pairs TEXTURE, 9/12 REFUSED — §2.3).

### 2.3 Cross-character swap proof (12 ordered pairs among the 4 fighters)

Source: `~/workspace/bannon-cas-swap-proof.md` §2 (brick
`~/workspace/bannon-cas-swap/bannon-cas-swap.js`, 158/158 tests pass) +
parallel lane (`~/workspace/bannon-cas-swap/src/`, 27/27 tests pass).
"PROVEN" = mesh + joint-compat; "TEXTURE" = file-level DDS swap, UV unmeasured;
"DATA" = data-layer assignment on the 4 data-only characters (custom, Bannon/Marquis,
Finxsse, Maime — no models); "REFUSED" = no geometry/file to swap.

| Category | PROVEN (of 12 pairs) | TEXTURE (of 12) | UNVERIFIED | REFUSED (of 12) | Note |
|---|---|---|---|---|---|
| Hairstyles (`M_Hair`) | **6/12** | — | — | 6/12 | Finn/Cass rig-less hair goes anywhere; Elias hair REFUSED on Finn/Cass (132/132 strand joints missing) and on Enzo (108/132 missing); Enzo hair REFUSED on Finn/Cass (277/278 missing) and on Elias (258/278 missing). Bald (hide `M_Hair`) PROVEN on all 4. Parallel lane also registers an UNRIGGED fallback (`elias-hair`/`enzo-hair`, rigid to `J_Head`, strands frozen) — the two lanes disagree on rigged-hair rule; reconcile before landing (§2.4). |
| Beard / facial hair | **0/12** (Lane 3, as geometry) | — | — | 12/12 | CONFLICT — see §2.4. Data-layer: 10 Bannon styles choosable (DATA 4/4). |
| Skin (tone = texture) | — | **12/12** | — | — | File-level only; UV unmeasured |
| Hair colour | — | **3/12** (Enzo donor only) | — | 9/12 | Only Enzo has `hair_color.dds` |
| Tattoos | 0/12 | — | — | **12/12** | Nothing in hand |
| Eyes (`M_EYE`) | **12/12** | — | — | 0 | Enzo 578 verts vs 626 others — topology differs, noted |
| Eyebrows (independent) | 0/12 | — | — | **12/12** | Bundled with skin-texture swap only |
| Eyelashes | **12/12** | — | — | 0 | Name case differs (`M_TransB` vs `M_transB`) — same mesh |
| Eye color | — | **12/12** | — | — | File-level only; UV unmeasured |
| Teeth (`M_Teeth`) | **12/12** | — | — | 0 | Elias 4,960 verts vs 4,700 others |
| Face paint | — | — | **3/12** (Enzo donor only) | 9/12 | Carrier `M_Combinations`, meaning UNVERIFIED |
| Masks | 0/12 | — | — | **12/12** | 0 in hand; Vega Mask DLC catalogued, not in hand; Maime wire mask DATA 1/4 (book fact, no mesh) |
| Totals (Lane 3, 16 categories × 12 pairs) | **87 PROVEN** | **27 TEXTURE** | **3 UNVERIFIED** | **75 REFUSED** | Of 192 ordered pairs. No morph targets in any GLB. |

### 2.4 Beard conflict, recorded honestly (do not pick a side silently)

- Lane 3 (`bannon-cas-swap-proof.md` §2 row 3, §6): beard REFUSED 12/12 as
  geometry — "no beard mesh/node/texture on any model" — measured before the
  texture check.
- Lane 1 / beard-verification lane (`bannon-beard-geometry-verified.md`,
  `bannon-cas-swappable-inventory.md` App. L1.2, `bannon-cas-every-part-swappable.md`
  "Beard — the conflict, reconciled"): beard geometry IS present on all 4 models
  as `M_Combinations` (front-face chin-to-brow overlay) + painted beard in
  `head_color.dds` on all 4 (eye-checked). The old "no beard mesh" claim is retired
  — it conflated naming with geometry. No mesh/node is literally NAMED beard
  (0 hits in 247 GLBs) — that narrow claim still stands.
- Reconciliation used in this inventory: **`M_Combinations` EXISTS and is the
  beard/face-paint carrier (present 4/4), but geometry alone cannot tell beard
  from face paint, and a whole-mesh beard swap is NOT proven** until the
  `combinations_color.dds` texture check + a render eye-check confirm which
  Combinations texture is beard vs face paint. "Big Cass beard on Enzo" is NOT
  proven. Beard is swappable as a DATA style (10 Bannon styles) and as a
  painted-texture/card variant once authored — not as a proven mesh transplant.
- Related caveat: Finn/Cass `M_Combinations` is `J_Head`-driven; Elias/Enzo
  versions are weighted only to the static `vector` root in the GLB as exported.

### 2.5 CAS-parts brick — named / choosable per category (re-run this lane)

Brick: `~/workspace/bannon-cas-parts/bannon-cas-parts.js`
(namespace `BANNON_CAS_PARTS`); tests `bannon-cas-parts.test.cjs` — **31 passed,
0 failed** (re-run this lane). `countByCategory()` output this lane:

| Brick category | Named | Choosable (brick, data-layer) | Composition |
|---|---|---|---|
| hairstyle | **11** | **10** | 10 Bannon-original + Chun-Li Hair Buns (DLC, not in hand) |
| beard | **21** | **10** | 10 Bannon-original + 11 verified 2K26 ENG labels (§1.4) |
| face-paint | 0 | 0 | — |
| mask | 1 | 0 | Vega Mask (Street Fighter Elite Pack DLC, catalogued, not in hand) |
| tattoo | 0 | 0 | — |
| top | 3 | 0 | Ryu Top, Bison Top, Chun-Li Dress (DLC, not in hand) |
| bottom | 2 | 0 | Ryu Pants, Bison Pants (DLC, not in hand) |
| shoes | 2 | 0 | Bison Boots, Chun-Li Boots (DLC, not in hand) |
| gloves | 1 | 0 | Ryu Fingerless Gloves (DLC, not in hand) |
| hat | 1 | 0 | Ryu Headband (DLC, not in hand) |
| glasses | 0 | 0 | — |
| accessory | 3 | 0 | Akuma Neckbeads, Chun-Li Wristbands + 1 unnamed Ringside Pass Season 6 part |
| entrance-gear | 1 | 0 | Bison Cape (DLC, not in hand) |
| belt | 0 | 0 | (99 belts exist as a separate championship registry, not CAS parts) |
| body-morph | 0 | 0 | — |
| skin-tone | 0 | 0 | — |
| **Total** | **46 named** | **20 choosable** | 10 hair + 10 beard, all Bannon-original |

Note on a stale count: the swappable-inventory appendix L1.1 records "35 named,
20 choosable" from an earlier disk state (10+10 Bannon + 14 SF Elite + 1 RP S6).
The brick as run today reports 46 named / 20 choosable — the difference is the
11 verified 2K26 ENG beard labels now counted as named in the beard category.
Choosable is unchanged (20). The 14 named Street Fighter Elite Pack parts are:
Ryu Top, Ryu Pants, Ryu Headband, Ryu Fingerless Gloves, Bison Top, Bison Pants,
Bison Cape, Bison Boots, Akuma Neckbeads, Vega Mask, Chun-Li Wristbands,
Chun-Li Hair Buns, Chun-Li Dress, Chun-Li Boots. The pack announcement says
15 parts; **the 15th name was NOT captured — do not invent it.** Plus 5 Persona
characters' parts assignable to customs — names not in hand. Ringside Pass
Season 6: 6 new CAS parts — names NOT in hand.
Source: `~/workspace/bannon-cas-parts-full-catalog.md` §§2–3.

Mods on disk contribute **0 CAS clothing/hair parts**: `~/workspace/bannon-mods/`
7.9 GB measured, 110 files in extracted + mega-batch, 0 character / superstar /
costume / CAS files by name; the only hair files are the 4 fighters' own hair
textures + Elias `headhair_mask.dds` (`bannon-cas-swappable-inventory.md` App. L1.6).

## 3. 2K25 / 2K24 / 2K23 / 2K22 / 2K20 / 2K19 / 2K14, SmackDown vs Raw

Per-category appearance-variant counts: **0 in hand for every game in this
section, for every category in the task list.** No CAS parts table, no per-category
count, and no named appearance-variant list is in hand for any of them. What IS
in hand is structure / catalogue-only material, listed so the zero is evidenced,
not asserted.

| Game | Appearance-variant counts in hand (all categories) | What IS in hand / structure | Exact source |
|---|---|---|---|
| 2K25 | **0 / 0 / 0** (in hand / named / choosable) | 100 CAS slots / 1,000 image slots (2K26 doubled from these); two attire slots per superstar, each in-ring + entrance (Operation Sports guide, carried — see §1.3 caveat); "hundreds of outfits, hairstyles" (marketing only, no counts). No native 2K25 game files decoded in hand — catalogue only (QuietTry 2K25→26 arena ports, Unlocked Moves Plus 1.2, Punjabi Prison / Dumpster Match, LUCHA AAA pack — none pulled). | `~/workspace/bannon-all-games-2k.md` §2; `~/workspace/bannon-cas-parts-full-catalog.md` §6 |
| 2K24 | **0 / 0 / 0** | Same slot baseline as 2K25 (100 / 1,000); "hundreds of outfits, hairstyles, and physical features" (2K24 marketing, no counts). No native 2K24 files decoded in hand — catalogue only (QuietTry 2K24→26 ports, Ultimate X, Dumpster/HIAC Deathmatch — none pulled). 2K24 guide cited for CAS menu shape only: hairstyle changed under Attire menu → Hair tab, created superstars only; roster superstars can only dye hair (except bald wrestlers). | `~/workspace/bannon-all-games-2k.md` §3; `~/workspace/bannon-hair-growth-research.md` §3 |
| 2K23 | **0 / 0 / 0** | No native 2K23 files decoded in hand — catalogue only (QuietTry 2K23→26 ports, UFC Arena 2K23 — none pulled). 2K23_WarGames UI files inside the 2K26 UI catalogue are 2K26 references, not 2K23 extractions. | `~/workspace/bannon-all-games-2k.md` §4 |
| 2K22 | **0 / 0 / 0** | No native 2K22 files decoded in hand — catalogue only (UFC Arena 2K22, CakeTools 2K22, Elimination Chamber arenas — none pulled). `2k22_HUD` files inside the 2K26 match-type registry are 2K26 references, not 2K22 extractions. | `~/workspace/bannon-all-games-2k.md` §5 |
| 2K20 | **0 / 0 / 0** | No native 2K20 files decoded in hand. One port family only, source year NOT pinned as 2K20 in the records (do not overstate): Finn Bálor entrance port (83.0 MB, 114 entries), Elias ports (167 MB, 141 entries), Enzo and Cass ports (1,036.7 MB, 181 entries) — these are the source of the 4 fighter GLBs counted under 2K26 in §2. Hair vs Hair NOT a match type in 2K20 (GameFAQs). | `~/workspace/bannon-all-games-2k.md` §6 |
| 2K19 | **0 / 0 / 0** | Second-strongest game in hand for motion/arenas, NOT for CAS appearance: 973 clips in Bannon format, 279 YANM clips, 8 arena GLBs (geometry only, 0 textures), 102 PNG textures + texmap (775 entries). Character and edit trees exist in the repo under `assets/reference/wwe2k19/extracted/` (character and edit subtrees only) — **no per-category CAS count was ever extracted from them in any record in hand.** "Thousands of parts" (whole Creation Suite, not CAS-only — marketing). PAC unpacker exists in-repo (`tools/yobj2glb/pac_unpack.py`, 21,821 B) but no `.pac` file is in hand in this workspace, so no end-to-end CAS unpack was run. | `~/workspace/bannon-all-games-2k.md` §7; `~/workspace/bannon-other-games-extract.md` §4; `~/workspace/bannon-cas-parts-full-catalog.md` §6 |
| 2K14 | **0 / 0 / 0** | Recomp only, no game data: `~/workspace/bannon-sdks/wwe2k/wwe2k14-recomp` v1.0.1, BSD-3, 11 MB (target Title Update 1.0.3, title id 545408B2). No 2K14 game files, clips, models, arenas, movesets, modes, audio, or images decoded or extracted in hand. Hair vs Hair NOT a match type (full match-type list checked). | `~/workspace/bannon-all-games-2k.md` §8 |
| SmackDown vs Raw (series, incl. Here Comes The Pain) | **0 / 0 / 0** | Recomp only, no game data: `~/workspace/bannon-sdks/hctp-recomp` v0.3.7, GPL-3.0, 6.2 MB (FFNY HCTP mod, not the Yuke's HCTP game). Build needs owner's own SLUS-20787 disc. Hair vs Hair last existed as a story-only device in this era, not a selectable match type in the 2K era. The SvR 2008 six-sided ring mod exists only as a YouTube Shorts video; no download found. | `~/workspace/bannon-all-games-2k.md` §9; `~/workspace/bannon-cas-parts-full-catalog.md` §6 |

## 4. Def Jam

| Game | Appearance-variant counts in hand (all categories) | What IS in hand | Exact source |
|---|---|---|---|
| Def Jam Vendetta (2003) | **0 / 0 / 0** | Recomp v0.7.3 GPL-3.0 in hand (`~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip`, 51,267,037 B, 459 files, SHA-256 `7bbf8ad2…`) — code/tools only, no game files. Face Club arena decoded (7,719 tris, 6,563 textured 85.0%) — arena geometry, not appearance variants. No CAS/CAW variant counts. | `~/workspace/bannon-all-games-indie-defjam.md` §1a; `~/workspace/bannon-other-games-extract.md` §3 |
| Def Jam: Fight for NY (2004) | **0 / 0 / 0** | FFNY recomp comoria08 v1.2.0 MIT in hand (`~/workspace/bannon-predecoded/defjam_recomp/`, 69 files, 8.4 MB) — code only, needs owner's own USA disc. Decoded Def Jam data in repo `assets/moves/def-jam/` — format spec + indexes + `def-jam-waza-index.json` only; **no Def Jam clip bank, no appearance-variant table.** Design-only, from the records: Create-a-fighter via police sketch; 5 fighting styles (pick 1–3); Charisma stat set via clothes/tattoos/jewellery changes the Blazin' fill rate — **no counts of clothes/tattoo/jewellery variants in hand.** | `~/workspace/bannon-all-games-indie-defjam.md` §1b |
| Def Jam HCTP (mod) | **0 / 0 / 0** | hctp-recomp v0.3.7 GPL-3.0, 6.2 MB — code only. No appearance-variant counts. | `~/workspace/bannon-all-games-indie-defjam.md` §1c |

## 5. VPW2 (Virtual Pro Wrestling 2, AKI/N64)

| Category | In hand / Named / Choosable |
|---|---|
| All appearance categories (hair, beard, face paint, eyelashes, eyebrows, mustache, sideburns, goatee, full beard, scars, tattoos, eyes, eye color, teeth, skin tones, body hair, hair colour) | **0 / 0 / 0 for every category.** No VPW2 CAS/appearance-variant table, mesh, or texture is in hand. What VPW2 contributes is MOTION only: 6,291 NPY clips in western-heart (4,813 move + 1,478 system), 98 wrestler movesets in Bannon (14,118 moves / 10,765 linked / 3,353 unlinked; 1,101 clips used / 5,190 unused), 15 Bannon clips converted in workspace (`~/workspace/bannon-all-clips-100/vpw2-clips/`, 523 frames). No VPW2 NPY file exists in this workspace. |

Source: `~/workspace/bannon-all-games-tekken-vpw2-koc2.md` §1. (WWF No Mercy, same AKI
family, counted separately there: 499 Bannon JSON clips in repo — also motion only,
0 appearance variants in hand.)

## 6. Tekken (7 / 5 Devil Within / 3)

| Category | In hand / Named / Choosable |
|---|---|
| All appearance categories | **0 / 0 / 0 for every category.** No Tekken character-creator / customisation variant table, mesh, or texture is in hand. What Tekken contributes is MOTION + frame data only: King `.tkmvst` ONLY as a GitHub Actions artifact (run 44858568891, artifact `king-tkmvst`, 14,386,774 B, 15,773,258 B file, TKM21.0, 2,787 moves, expires 2027-02-19 — NOT on disk, NOT in the repo); Bannon repo `assets/moves/ik/tekken/` 383 clip JSONs (T3 230 / T7 96 / T5DW 54 / MADE 3), PARTIAL for all 383 (single-fighter only, no receiver, root x/z dropped), 0 mapped to a named Bannon library move; TekkenDocs frame data `~/workspace/bannon-predecoded/tekkendocs/data/wavuConvertedCsv/` — 43 CSVs, 23,739 lines, timing/damage only, no animation, no appearance data. T3 divmot decode solved; DW keyframe curves decoded (220 clips, 214 decoded, 6 missing — carried); DW 152 pack moves `verified: false`. |

Source: `~/workspace/bannon-all-games-tekken-vpw2-koc2.md` §2;
`~/workspace/bannon-other-games-extract.md` §1.

## 7. Wrestling Empire / MDickie

| Category | In hand / Named / Choosable |
|---|---|
| All appearance categories | **0 / 0 / 0 for every category.** The game itself is NOT bought, NOT in hand ($19.99 Steam, lowest $4.99; purchase is an owner decision). What is in hand is ENGINE LOGIC (decompiled C#, repo `docs/verify-program/lanes/w3b-we-engine/`: `DFOGOCNBECG` 92,013 lines / 379 methods, `NEGAFEHECNL` 35,595 lines; PR #140 open) + WECCL loader (`~/workspace/bannon-predecoded/WECCL/`, 133 files, 3.7 MB, MIT — a loader, not a moveset dump) + MDickie move-data JSONs in repo (data, not wired). **No WE clip bank exists; no WE appearance-variant table exists.** Design-only, from the records: CAW combinatorial pattern + Workshop (pattern only); 350 characters across 10 rosters — a roster count, not an appearance-variant count. No Unity Animator → Bannon clip pipeline exists. |

Source: `~/workspace/bannon-all-games-indie-defjam.md` §2;
`~/workspace/bannon-other-games-extract.md` §5.

## 8. RDR2, Witcher 3, GTA 6 — DOCUMENTED-ONLY (no files in hand for any of them)

These three are the ONLY non-2K games with enumerated appearance-variant numbers
anywhere in the records — and every number below is **public-guide / studio-statement
documentation, NOT a file in hand, NOT choosable in Bannon**. Zero RDR2 / Witcher 3 /
GTA 6 files exist in `~/workspace` (no .rpf, no .bundle/.redfur, no RAGE archives,
no strings). Do not present any of these as in-hand counts.

### 8.1 Red Dead Redemption 2 (Arthur / John — story mode; Online is different)

Source: `~/workspace/bannon-hair-growth-research.md` §4;
`~/workspace/bannon-hair-physics-sources.md` §1. Documented-only.

| Category | Documented count (public guides, 4+ sources agreeing) | Choosable in Bannon |
|---|---|---|
| Hair stages (levels) | Head hair max **level 7**; beard max **level 10**. Both grow naturally only to level 7 (beard stall phrased as 6 in one source — **the exact 6-vs-7 stall boundary is UNVERIFIED**); Hair Tonic required for beard levels 8, 9, 10. Growth applied at screen fades only, one increment per fade. Rates (in-game days/stage, stages 1→7): **2, 2, 4, 8, 12, 20, 20** (≈68 days to level 7). Tonic: $3.75/bottle, 1 dose ×2, 2 doses ×4, 3 doses ×8; beard 8–9 ≈ 2 in-game weeks each with tonic, 10 ≈ 3 weeks. Pomade: barber-applied 5 in-game days, self-applied 2 days. | 0 — documented-only; Bannon's brick maps this curve onto its own 6-stage ladders (Bannon-defined mapping, §2.2) |
| Hair styles | **10 named**: Left Parted, Left Parted Fade, Middle Parted, Middle Parted Fade, Right Parted, Right Parted Fade, Swept Back, Swept Back Fade (each 7 lengths); Buzzed (2 lengths); Bald | 0 |
| Beard / facial hair — full beards | **21 named**: Extra Clean Shaven, Clean Shaven, Flying Fork (6 lengths), The English (7), Maltese (7), Burnside (6), Soup-Saviour (9), Goatee (7), The Josiah (7), Leg O'Mutton (9), Pennant (9), Apron (9), French Fork (6), Forked Spartan (9), Dundreary (6), Spartan (8), Presidential (9), Brigadier (7), Verdi (5), Picador (7), Forked Dutchman (7) | 0 |
| Mustache | **3 named**: Natural (9 lengths), Pencil (9), Handlebar (7) | 0 |
| Chin | **2 named**: Natural (9), Double Fork Chin (9) | 0 |
| Sideburns | **2 named**: Natural (9), Dundreary Sideburns (9) | 0 |
| Hair colour / dye | Not enumerated as a variant count in the records in hand (pomade is a timed buff, not a colour list) | 0 |
| Face paint / eyelashes / eyebrows / scars / tattoos / eyes / eye color / teeth / skin tones / body hair | **0 documented counts in hand** for RDR2 in these records | 0 |
| Barbers | 3 (Valentine, Saint Denis, Blackwater); beard also trimmable free at camp shaving kit (mustache/chin/sideburns separately); head hair barber-only; prices $0.25–$1.50/service | — |
| Red Dead Online | **No growth at all** — buy a style at any barber, applies instantly | — |

### 8.2 The Witcher 3: Wild Hunt (Geralt — beard growth only)

Source: `~/workspace/bannon-hair-growth-research.md` §1;
`~/workspace/bannon-hair-physics-sources.md` §2. Documented-only.

| Category | Documented count | Choosable in Bannon |
|---|---|---|
| Beard stages | Vanilla **0–4** (0 shaved, 1 stubble, 2 short ~4 cm, 3 short full ~5.5 cm, 4 full ~7 cm). Guides variously say 3 visible stages after the shave. The 9-stage count (0–8) is a MOD extension (Beard Growth Lock / Beardmo), NOT vanilla. Rate **~4 in-game days per stage** — from the Beardmo mod doc's "same as vanilla" claim, **not CDPR-confirmed** (best-available). Shaved → full ≈ 16 in-game days. Freeze rule: picking a specific beard style stops growth; clean shave / light beard keeps growing; "Beard and Hairstyle" DLC freezes the chosen look permanently. | 0 |
| Hair styles | **6 standard + 1 unlockable = 7 named**: "Loosely gathered, tied behind the head" (default), "Shaved except for a ponytail", "Long and loose", "Loose, not too long", "Shaved on the sides, short on top, and a ponytail", "The Elven rebel cut", plus "Queen's pageboy" (Jean-Louis Ludovic, Beauclair, after quest *Of Sheers and a Witcher I Sing*). **Head hair does NOT grow** — barber only. | 0 |
| Beard styles | **5 named** (base game): clean shaven; full beard trimmed short; bushy goatee + short mustache; friendly mutton chops; mustache + soul patch. (Blood and Wine adds further named variants in some listings — treat the 5-style list as the base-game menu.) | 0 |
| Barbers | 8 locations (Claywich, Oxenfurt, Novigrad ×2, Skellige ×2, Toussaint ×3 incl. Ludovic); haircut 10 crowns, beard 5 crowns, doubled in Toussaint; no preview | — |
| All other categories (face paint, eyelashes, eyebrows, scars, tattoos, eyes, eye color, teeth, skin tones, body hair, hair colour) | **0 documented counts in hand** | 0 |

### 8.3 GTA 6 — strand PHYSICS yes, growth NO, files ZERO

Source: `~/workspace/bannon-hair-physics-sources.md` §3 (correction to the task
premise, 2026-11-22). Documented-only, and the documentation says NO growth.

| Category | Documented position |
|---|---|
| Hair/beard growth | **NO growth system exists.** Rockstar North head of development Rob Nelson, Aug 2026 previews (to Davy Jones and to TGG): growth was considered and cut — realism vs customizability, GTA 6 chose customizability. Post-launch guides (game released Nov 19, 2026; lane ran Nov 22, 2026) agree: hair never grows on its own; days pass / sleep in the safehouse bed, hair stays as last left. **There is no GTA 6 growth table to copy, under any circumstances.** Pre-release wiki pages listing "hair/beard growth" as confirmed were wrong (extrapolated from trailer shots of different looks in different scenes). Do NOT cite the pre-release claim. |
| Hair physics | **Strand-based, YES** (documented-only): individual strands react to movement/wind, root-to-tip simulation, shoulder/other-strand collision, self-shadowing, translucent-fibre edge glow; applies to all characters incl. NPCs; also body hair / arm hair with separate animation layers. Sources: Trailer 1 (Dec 2023), Trailer 2 (May 2025, captured in-game on PS5), "An Extended Look" (26 min, Aug 27, 2026, in-game on PS5); Digital Foundry frame-by-frame analysis. No graphics spec sheet published; "RAGE 9" is a fan label, not official. |
| Grooming tiers (instead of growth) | Safehouse mirror = **reductive only** (cut shorter, trim beard down, shave off; cannot add length or unlock a style). Barbers/salons = **additive, instant** (18 Hair and Beauty Salon locations reported; each has signature styles + standard ones; walk in buzzcut, walk out long hair / full beard in seconds). Salons also do dye, makeup, nails (Lucia). Sara's Unisex Salon (Ultimate Edition only) adds signature styles incl. facial hair for Jason. |
| Styles (examples only, NOT an enumerated total) | Jason: short fades/crops through longer styles and mullets; facial hair clean-shaven, stubble with lighter/heavier mustache, or full beard. Lucia: braids, buns, bobs, cornrows, plus wigs. **No enumerated style total is in hand for GTA 6 — do not quote one.** |
| Files in hand | **0.** No game files, no extracted assets, no RAGE engine code, no decrypted archives, no PC release in hand, no OpenIV-style extractor for GTA 6 in hand, no GTA 6 copy in workspace. Blocked: closed console-first Rockstar game, encrypted proprietary RAGE archives. |
| All other categories (face paint, eyelashes, eyebrows, scars, tattoos, eyes, eye color, teeth, skin tones, body hair as variant counts) | **0 counts in hand** |

### 8.4 GTA V / GTA Online / GTA: San Andreas (from the same research lane)

Source: `~/workspace/bannon-hair-growth-research.md` §2. Documented-only, no files
in hand, no enumerated totals in hand.

- **GTA V (story): no growth in any GTA game.** 7 barber shops; each protagonist
  has his OWN catalog (Franklin / Michael / Trevor examples only — Fade $25,
  Corn Rows $150, Lexington $180, Trailer Cut $20, Mullet $60, beards Clean Shave
  $20 / Stubble $30 / Full Spartan $65 / Long Stubbled $30 / The Gerry $65, etc.).
  **No full catalog total is in hand for any protagonist.** Purely cosmetic, no
  gameplay effect.
- **GTA Online:** barber from the start; far larger catalog, expanded by almost
  every update (male hairstyles Close Shave $500 / Buzzcut $170 up to Curtains
  $6,980 and Shaggy Mullet $5,995; beards Light Stubble $150 up to Handlebar
  $5,000 and Otto & Patch $4,300). Barbers also sell **eyebrows, chest hair,
  contact lenses, face paint and makeup** — **no variant counts in hand for any
  of those.** Stored server-side (Rockstar cloud save). Hair independent of outfits.
- **GTA: San Andreas (2004):** haircuts are NOT purely cosmetic — each grants
  Respect + Sex Appeal percentages (e.g. Cornrow +30%/+30% $500, FlatTop
  +25%/+25% $500, High Fade +20%/+20% $150, Jheri Curl +5%/+25% $350, Cesar
  +5%/+15% $50). 7 barbers in 3 shop types. **No full style total in hand.**
- **The Sims / Cyberpunk 2077 / most RPGs:** static mirror/barber picks, no growth
  timer; not documented further in the records because they add nothing beyond
  GTA's static model (`bannon-hair-growth-research.md` §5). **0 counts in hand.**

## 9. Other commercial / industry-standard character creators in hand

"Other" here means: every other commercial game named in the workspace `bannon-*.md`
records that has a character creator / customisation system. For every one of them,
**per-category appearance-variant counts in hand are 0, for every category** —
unless §8 already covered it. The table exists so no named game is silently dropped.

| Game / system | Appearance-variant counts in hand | Position in the records (one line + exact source) |
|---|---|---|
| Casual Pro Wrestling ($14.99 Steam, v0.19.3) | **0 / 0 / 0** — game NOT bought, NOT in hand; study dir `~/workspace/bannon-study/casual-pro-wrestling/` is EMPTY (0 files). Design-only: CAW combinatorial pattern + 3D-model import via Codeberg package + custom mp3/ogg entrance themes + Workshop (pattern only, do not copy the Codeberg package code). No variant counts. | `~/workspace/bannon-all-games-indie-defjam.md` §3; `~/workspace/bannon-other-games-extract.md` §6 |
| Neckbreaker: Visceral Pro Wrestling (Steve Masson) | **0 / 0 / 0** — UNRELEASED, no build in hand (Steam 3083730, TBA, no price/date/demo). Design-only: creation suite (named, no counts). | `~/workspace/bannon-all-games-indie-defjam.md` §4 |
| Ultra Violence (Gackdaw) | **0 / 0 / 0** — UNRELEASED, no store page/publisher, no update since Sep 2021. Design-only: Create-A-Wrestler + Create-A-Ring (per-side rope config) + Create-A-Weapon. No variant counts. Pre-alpha footage mentions tattoo needles implanted in an opponent's head — a finisher visual, not a tattoo-variant count. | `~/workspace/bannon-all-games-indie-defjam.md` §5 |
| Ultra Pro Wrestling (HyperFocus) | **0 / 0 / 0** — UNRELEASED, no game/demo. Design-only: CAW, Create-A-Promotion, Create-A-PPV, entrances, taunts (300 claimed in stretch goals — a claim, not a count in hand). **Do-not-copy flag:** animations reportedly extracted from other companies' titles — never import UPW assets. | `~/workspace/bannon-all-games-indie-defjam.md` §6 |
| The Wrestling Code (Virtual Basement, UE5) | **0 / 0 / 0** — UNRELEASED, no assets available. Design-only: Creation Suite (named, no counts); 170+ wrestlers confirmed (40–60 at launch). | `~/workspace/bannon-all-games-indie-defjam.md` §7 |
| Fire Pro Wrestling (World / Returns / 2 / G) | **0 / 0 / 0** — game NOT in hand ($29.99 Steam, not bought). Only the save-tool manual notes are in hand (`~/workspace/bannon-predecoded/firepro-save-tool-manual-notes.md`, 1 file — the manual IS the pre-decoded part; no Fire Pro save file in hand). Parts Craft DLC (Steam app 1120550) price not verified. No variant counts. Logic/rules brain only (timed grapple, CPU Logic). | `~/workspace/bannon-all-games-indie-defjam.md` §9; `~/workspace/bannon-other-games-extract.md` §7 |
| TNA iMPACT! (PS2, 2008) | **0 / 0 / 0** — archive + ring geometry decoded (3.5 GB RAR, 36 pieces, SHA 36/36; ISO 981 files; 168 TIM PNGs; `tna_sixsided_ring.glb` 1,066,044 B, 17 meshes, 1,482 tris). **No TNA appearance-variant / CAS table in hand; no TNA animation pipeline exists.** TNA 360 recomp (83 files, 8.0 MB) is code only. | `~/workspace/bannon-other-games-extract.md` §2 |
| King of Colosseum 2 (PS2, Spike) | **0 / 0 / 0** — 0 decoded. Roster/slots/text data only, no motion, no appearance variants. MVS bitstream uncracked (longest pole). Raw files in WH PR #1814 (open, 81,672 files). Marketing claim "150+ wrestlers, 2,800+ moves" is NOT an extracted count. | `~/workspace/bannon-all-games-tekken-vpw2-koc2.md` §3 |
| WWE WrestleMania XIX (GameCube, 2003) | **0 / 0 / 0** — 1,495 extracted files in WH PR #1817 (open); WMXIX static recomp 111 files, 1.3 MB, GPL-3.0, in hand (code only). Retarget build (YANM → ycg FK → Mixamo → Bannon clip) does not exist. No appearance-variant counts. | `~/workspace/bannon-other-games-extract.md` §7 |
| RetroMania Wrestling / Action Arcade Wrestling / WrestleQuest / WWE 2K Battlegrounds / AEW: Fight Forever / Pro Wrestling Sim / Backyard Wrestling 1–2 / AWZ / Micro Titans / Brass Town / Pro Wrestling X / Journey of Wrestling | **0 / 0 / 0 for every game** — all NOT IN HAND (survey prices only, nothing bought). Design-only systems (momentum-gated grapple tiers, power-ups, Hype Meter, class styles, exploding barbed wire spec, etc.). No character-creator variant counts in hand for any of them. | `~/workspace/bannon-all-games-indie-defjam.md` §8 |
| Legends of Wrestling I/II/Showdown; Lucha Libre AAA: Héroes del Ring; WCW games; ECW Hardcore Revolution / Anarchy Rulz; WWF SmackDown! 2: Know Your Role; Giant Gram 2000 / Toukon Retsuden / All Star Pro-Wrestling; Virtua Fighter 5 / Dead or Alive 4 / SoulCalibur II/III; Urban Reign | **0 / 0 / 0** — match-type/system lists NOT verified for several; say unknown, do not invent (per the survey). Urban Reign recomp v1.4.1 GPL-3.0 in hand (code only) + named-moves JSON in repo (240,698 B) — motion/names only, no appearance variants. | `~/workspace/bannon-all-games-indie-defjam.md` §9 |
| Sims / Cyberpunk 2077 (industry-standard creators) | **0 / 0 / 0** — static mirror/barber picks, no growth timer; no counts in hand (see §8.4). No files in hand. | `~/workspace/bannon-hair-growth-research.md` §5 |
| Unreal Groom / MetaHuman grooms (industry-standard hair tech, not a game) | **0 downloaded / 0 fitted.** Free listings only, NOT files in hand: Fab "FREE Sample — MetaHuman Hairstyle Male 11 Groom" ($0, .mhpkg + .abc, 400k–800k edges/groom), Fab "MHC: Wild Wolf Cut" ($0), ArtStation "[FREE] Professional MetaHuman Groom — Nomad Wave Undercut" ($0). Built for MetaHuman heads, not 2K26 heads; phone/PWA performance check undone. Blender 5.0.1 hair dynamics + Principled Hair BSDF IS in hand on disk (`~/workspace/_cape-jones-parking-lot-2d/tools/blender-5.0.1-linux-x64/`) — a DCC authoring tool, not a runtime, not a variant count. | `~/workspace/bannon-hair-physics-sources.md` §§4–5 |

## 10. Master matrix — in hand / named / choosable (brick), by category

"In hand" here = a 2K26 mesh/texture file on disk (4 fighters) OR a documented-only
enumerated list from §8 (marked DOC). "Named" = a name/label in a source in hand.
"Choosable" = brick-choosable (data-layer, headless) unless it says in-game.
**In-game choosable is 0 for every cell** — no CAS picker exists in the live build.

| Category | 2K26 in hand | 2K26 named | 2K26 brick-choosable | Other games with a number in hand |
|---|---|---|---|---|
| Hair — clean-shaven/bald | 4× `M_Hair` (1/fighter); 0 per-stage variants | 11 (10 Bannon + Chun-Li Hair Buns) | 10 (Bannon) | RDR2: 10 styles DOC; Witcher: 7 styles DOC; GTA 6: examples only, 0 total |
| Hair — stubble/buzz | 0 per-stage variants | (in the 11 above) | (in the 10 above) | RDR2: Buzzed DOC (2 lengths) |
| Hair — short | 0 per-stage variants | (in the 11 above) | (in the 10 above) | — |
| Hair — medium | 0 per-stage variants | (in the 11 above) | (in the 10 above) | — |
| Hair — long | 0 per-stage variants | (in the 11 above) | (in the 10 above) | — |
| Hair — very long | 0 per-stage variants | (in the 11 above) | (in the 10 above) | — |
| Hair colour + two-tone | 0 named colour values; feature VERIFIED; `hair_color.dds` Enzo only | 5 labels + 1 help text (§1.4) | 11 dye colours (Bannon) | GTA 6 salons do dye (no count); GTA Online: no count |
| Beard — clean-shaven | 0 per-stage variants (every fighter has a painted beard by default) | 21 (10 Bannon + 11 ENG labels) | 10 (Bannon) | RDR2: Clean Shaven / Extra Clean Shaven DOC; Witcher: clean shaven DOC |
| Beard — stubble | 0 per-stage variants | (in the 21 above) | (in the 10 above) | RDR2: stubble is a stage, not a named style |
| Beard — short | 0 per-stage variants | (in the 21 above) | (in the 10 above) | RDR2: 21 full-beard names DOC (lengths per style) |
| Beard — medium | 0 per-stage variants | (in the 21 above) | (in the 10 above) | — |
| Beard — long | 0 per-stage variants | (in the 21 above) | (in the 10 above) | — |
| Beard — very long | 0 per-stage variants | (in the 21 above) | (in the 10 above) | RDR2: beard max level 10 DOC; Witcher: full ~7 cm DOC |
| Mustache | `M_Combinations` 4/4 (carrier, unproven split) | 4 labels + `Mustaches %03d` | 0 named mustache-only as a 2K26 part (Bannon `moustache-only` is a beard-style entry) | RDR2: 3 mustaches DOC; Witcher: in beard styles DOC |
| Sideburns | `M_Combinations` 4/4 (carrier, unproven split) | 3 labels + `Sideburns %03d` | 0 | RDR2: 2 sideburns DOC |
| Goatee | `M_Combinations` 4/4 (carrier, unproven split) | 3 labels + `Goatees %03d` | 0 named as a 2K26 part (Bannon `goatee` is a beard-style entry) | RDR2: Goatee (7 lengths) DOC |
| Full beard | Painted `head_color.dds` 4/4 + `M_Combinations` 4/4 | 3 labels | 0 named as a 2K26 part (Bannon `full-beard` is a beard-style entry) | RDR2: 21 full-beard names DOC; Witcher: full beard trimmed short DOC |
| Face paint | 0 parts; carrier `M_Combinations` 4/4 UNVERIFIED | 4 labels + 5 `%03d` formats (1 face + 4 body paint) | 0 | GTA Online: face paint sold, no count DOC |
| Eyelashes | `M_TransB_eyelash` 4/4 + `eyelash_color.dds` 4/4 | 1 label (`EYELASHES`) | 0 named variants | 0 elsewhere |
| Eyebrows | 0 (painted into `head_color.dds`) | 4 labels + `Eyebrows %03d` | 0 | GTA Online: eyebrows sold, no count DOC |
| Scars | 0 | 9 movable-scar values + `MARKS & SCARS` / `SCARS` + `Scars %03d` | 0 | 0 elsewhere |
| Tattoos | 0 | 9 body-tattoo values + `FACE TATTOO` | 0 | Def Jam FFNY: tattoos affect Charisma (design-only, no count); UV pre-alpha: tattoo needles as a finisher visual (no count) |
| Eyes | `M_EYE` 4/4 | 11 labels + `Eyes %03d` / `Eyelids %03d` | 0 named variants | 0 elsewhere |
| Eye color | `eye_color.dds` 4/4 | 1 label (`EYE COLOR`) | 0 named values | GTA Online: contact lenses sold, no count DOC |
| Teeth | `M_Teeth` 4/4 | 4 labels + `Teeth %03d` | 0 named variants | 0 elsewhere |
| Skin tones | `head_color` + `body_color` 4/4 (texture swap) | 3 labels (`SKIN TONE` / `SKIN COLOR` / `SKIN COLOR PICKUP`) | 0 named tones | 0 elsewhere |
| Body hair | 0 | 10 labels + 4 `%03d` formats | 0 | GTA 6: body/arm hair simulated (documented-only, no count); GTA Online: chest hair sold, no count DOC |

## 11. What is still blocked (exact blockers, plain words)

1. **Per-category 2K26 totals — UNVERIFIED, no route in hand except a decode.**
   Needs: decode the Island `CASPartsRegistry` 4 files + grep the full 714,104-string
   SDB (only ENG 112,310 grepped). Public sources publish no per-category totals
   for 2K26/25/24/19/14 — only "hundreds of outfits, hairstyles" (2K24) and
   "thousands of parts" (2K19, whole Creation Suite). Do not invent a list.
2. **82/83 CAS screens unparsed** — only `CAS_Screens.jsfb` (159,872 B, 332 strings)
   is parsed. Decode the rest for the full in-game menu.
3. **Beard/face-paint split inside `M_Combinations` — open.** Needs a visual/texture
   check of `combinations_color.dds` per model + a render eye-check, and the
   string-ID → mesh-region mapping (mustache vs beard vs sideburn zones).
   Finn/Cass Combinations is `J_Head`-driven; Elias/Enzo versions are weighted
   only to the static `vector` root.
4. **Per-stage variants — 0 in hand.** Clean-shaven / stubble / short / long
   `head_color` variants (or `M_Combinations` card sets per stage) must be
   authored per fighter. No new beard mesh is needed; the carriers exist.
5. **Stock models — 0 on disk.** 80 stock GLBs / 936 charIds are repo-only
   (PRs #358–#367 / #385). No stock hairstyle / beard / outfit / mask can be
   counted or swapped from here. The 4-fighter pattern (beard painted in
   `head_color.dds`) is established, not counted, for stock.
6. **Rigged hair cannot move between models.** Elias needs 132 strand joints,
   Enzo 277; Finn/Cass have zero; rigs share only 20–24 strand names. Needs
   authored hair joints, a re-rig, or the parallel lane's unrigged fallback
   (hair shape rigid to the head, strands frozen) — reconcile the two swap
   engines first (rigged hair: refuse vs unrigged fallback; clothing:
   transplant-ADD vs shared-slot strict).
7. **0 hair joints driven by any clip in hand** (0/417). Hair moves only via
   `J_Head` in every clip. Procedural jiggle or baked strand animation still
   needs building; `skeleton_ref_26.json` (166 joints) has 0 hair keys.
8. **0 morph targets in any GLB** — body/face sliders have no mechanism;
   change = whole-mesh swap only.
9. **DLC parts are catalogued, not in hand** — 14 named Street Fighter Elite Pack
   parts + 6 unnamed Ringside Pass Season 6 parts need the DLC packs (paid items —
   owner call; do NOT buy without owner say-so; paid items stay on the one-time list).
10. **Tattoos / masks / face paint / glasses / belts as files — 0 in hand.**
    Nothing of those types has ever been extracted to the workspace.
11. **Eyebrows / eye colour / skin tone as enumerated values — 0.** They live in
    textures never enumerated per variant.
12. **Other games' appearance tables — 0 in hand, by design or by blocker:**
    RDR2/Witcher/GTA 6 have no files in hand (documented-only); GTA 6 has no
    growth table at all; 2K25–2K22/2K20 have no native files decoded in hand;
    2K14/SvR are recomp-only; VPW2/Tekken are motion-only in hand; Wrestling
    Empire / CPW / Neckbreaker / UV / UPW / Wrestling Code are unreleased or
    not bought (design study only).
13. **Nothing here is live.** The CAS-parts brick (31/31), hair-growth brick
    (21/21), and swap bricks (158/158 + 27/27) are headless workspace drafts.
    Landing + wiring into a CAS picker + Blender/phone eye-checks are all owed.
    The CAS-parts lane's `MODEL_SLOTS` table is wrong in 4 places against the
    GLBs (gives Finn/Cass/Enzo tops they do not have, omits Elias eyeshadow/
    caruncle and Finn/Cass kneepad/elbowpad meshes) — swap logic must use the
    GLB matrix in `bannon-cas-swappable-inventory.md` §2, not `MODEL_SLOTS`.

## 12. Sources (exact paths — every number above traces to one of these)

- `~/workspace/bannon-show-mode-play/ENG.strings.json` (112,310 entries, 8,548,195 B;
  also `~/workspace/bannon-cas-sdb-eng.json`) — §1.4 labels + `%03d` formats,
  re-grepped this lane (distinct-value counts; string IDs listed inline).
- `~/workspace/bannon-2k-art-replacement-map.md:145` — Island 1,617 / 1,096 / 122 / 2.
- `~/workspace/bannon-2k26-choosable-inventory.md` §§1 #12, 3 — OrionRewards 861 rows
  (type 8 113/113, type 11 17/17, type 10 5/6), SDB 714,104, CAS 1/83 screens,
  CAS scores 1 / not choosable in-game, 200/2,000 slots, 936 charIds.
- `~/workspace/bannon-2k26-show-universe-island.md:136` — Island 808 files,
  CASPartsRegistry 4 files.
- `~/workspace/bannon-cas-parts-full-catalog.md` — full 2K26 catalog record (§§1–6),
  11 verified beard labels, 14 SF DLC names, suite structure, per-category 0s.
- `~/workspace/bannon-beard-geometry-verified.md` — beard geometry, painted
  `head_color.dds` 4/4, `M_Combinations` 4/4, 5 CAS facial-hair categories, 0
  per-stage variants, Mask vs Hair string.
- `~/workspace/bannon-cas-swappable-inventory.md` (§§0–8 + App. L1.1–L1.9) — GLB
  mesh/texture matrices, 247-GLB 0-hit scan, SDB mention counts, mods 0 CAS parts,
  stock GLBs repo-only.
- `~/workspace/bannon-cas-swap-proof.md` (§§2–3, 6) — 12-pair swap matrix
  (87 PROVEN / 27 TEXTURE / 3 UNVERIFIED / 75 REFUSED of 192), hair-joint refusals.
- `~/workspace/bannon-cas-every-part-swappable.md` — coordinator record, beard
  conflict reconciliation, 35-named (superseded — see §2.5 note) vs 46-named today.
- `~/workspace/bannon-cas-parts/bannon-cas-parts.js` + `bannon-cas-parts.test.cjs`
  (31/31, re-run this lane; `countByCategory()` output in §2.5).
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js` + `.test.cjs`
  (21/21) — 6+6 stages, 10+10 Bannon styles, 11 dye colours, `perStageVariants: 0`.
- `~/workspace/bannon-hair-growth-models.md` — hair rigs (417 influencing, 0 driven),
  beard correction, `skeleton_ref_26.json` 166 joints / 0 hair.
- `~/workspace/bannon-hair-growth-research.md` — RDR2 / Witcher 3 / GTA V/Online/SA /
  2K26 research (documented-only for RDR2/Witcher/GTA; 2K26 structure + Hair vs Hair).
- `~/workspace/bannon-hair-physics-sources.md` — RDR2 / Witcher 3 / GTA 6
  (GTA 6: strand physics YES, growth NO; 0 files in hand for all three).
- `~/workspace/bannon-all-games-2k.md` — 2K25/24/23/22/20/19/14 + SvR (0 decoded
  in hand except 2K26/2K19 motion/arenas; recomp-only for 2K14/SvR).
- `~/workspace/bannon-all-games-tekken-vpw2-koc2.md` — VPW2 (motion only), Tekken
  (383 clips PARTIAL, King artifact only), KoC2 (0 decoded).
- `~/workspace/bannon-all-games-indie-defjam.md` — Def Jam / Wrestling Empire /
  CPW / Neckbreaker / UV / UPW / Wrestling Code / other indie games (design-only).
- `~/workspace/bannon-other-games-extract.md` — TNA PHM decoded (ring only),
  Def Jam Face Club (arena only), 2K19 PAC unpacker exists / no `.pac` in hand,
  WE/CPW status.
- `~/workspace/bannon-closed-source-closest-equivalents.md` — closed-source
  equivalents (carried; no appearance-variant counts in hand).
- `~/workspace/_beard-scan/scan.py` + `out.txt` + `comb.py` + `tex/` — 247-GLB scan,
  `M_Combinations` bboxes, eye-checked textures.
