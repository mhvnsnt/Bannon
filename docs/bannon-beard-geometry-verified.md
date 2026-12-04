# Bannon — Beard / Facial-Hair Geometry VERIFIED from the Actual Files

**Date:** 2026-11-22. **Owner correction 2026-11-22:** "there actually IS beard
geometry / beard mesh on a lot of them" — the hair lane was wrong saying "no beard
mesh and no beard node exists in any model". **Verdict: the owner was right.**
The beard IS on the models. The earlier lane only searched mesh/node NAMES for
"beard" and never looked at the textures. Everything below was measured from the
files, eye-checked on the textures.

## 1. The headline, corrected

| Earlier claim (hair lane) | What the files actually show |
|---|---|
| "No beard mesh, beard joint, or beard style table anywhere in hand" | **WRONG in substance.** All 4 fighters have a full beard painted into `head_color.dds` on `M_Head` (eye-checked). The 2K26 CAS facial-hair parts system exists in the SDB strings in hand. |
| "No mesh or node named beard/mustache/goatee exists in any GLB" | True, and still true — 0 hits in all 247 workspace GLBs (mesh + node + material names) and 0 "beard" strings in any of the 4 fighters' `.mcd` files. The beard is real; it is just not NAMED `M_Beard`. |
| "Beard can only live in head texture or M_Combinations — unverified" | **VERIFIED both.** Beard is in BOTH: painted in `head_color.dds` (all 4) AND `M_Combinations` is a strand-card mesh (textured on Enzo). |
| "Beard geometry: no beard mesh/rig — beard is texture/overlay only until one is authored" | Partly wrong: no separate beard MESH or JOINT, correct — but no new beard mesh needs authoring. What is missing is per-stage VARIANTS of the textures/cards that already exist. |
| "No 2K26 hair/beard style list in hand" | **WRONG for categories.** SDB strings in hand list 5 CAS facial-hair categories + numbered formats. Only the style COUNTS / parts table are missing. |
| "Attire base count TBD (null)" | **VERIFIED by the research lane:** 2 attire slots per superstar (in-ring + entrance), 200 CAS slots, 2,000 image slots. Brick now records 2 as base. |

## 2. Per-model beard inventory (measured from the files)

Method: parsed the JSON chunk of every GLB in the workspace (247 files), grepped
mesh/node/material names for beard|mustache|moustache|goatee|facial|sideburn|
stubble|chin (0 hits anywhere); measured M_Head / M_Combinations / M_Hair vertex
bboxes from POSITION accessors; `strings` on the four fighters' BaseModel +
Attire `.mcd` files; converted each fighter's `head_color.dds` and Enzo's
`combinations_color.dds` to PNG and eye-checked them.

| Model | Beard in head_color.dds (eye-checked) | M_Combinations | Beard mesh named M_Beard? | Beard joint? |
|---|---|---|---|---|
| Finn Bálor 2019 | **YES — full beard + moustache, painted** (2048×2048) | Present, 3,114 tris, FLAT (`jm_combinations_flat`, no color DDS), chin Z max 0.156 vs head 0.153 (flush) | No | No |
| Big Cass | **YES — full beard + moustache + soul patch, painted** (2048×2048) | Present, 2,672 tris, FLAT, chin Z max 0.163 vs head 0.150 | No | No |
| Elias | **YES — full dark beard, painted** (2048×2048) | Present, 3,059 tris, FLAT, chin Z max 0.190 vs head 0.144 (4.7 cm proud); only model with `FA_Comb01` node | No | No |
| Enzo Amore | **YES — full beard + moustache, painted** (1024×1024) | Present, 4,601 tris, **TEXTURED with hair-strand alpha cards** (`combinations_color.dds`, `jm_combinations`, eye-checked: strand cards on black), chin Z max 0.179 vs head 0.157 | No | No |

- **4 of 4 fighters in hand have a beard.** Only these 4 human/fighter GLBs exist
  in the workspace: `M_Head` occurs in exactly 12 GLB files = 4 fighters × 3
  copies (`glb/`, `glb-textured/`, `bannon-fix-rigs-wiring/glb16/`). The 80 stock
  GLBs / 936 charIds live in the repo only, not on disk — they could not be
  checked here, but the pattern is established: scanned superstars carry their
  beard in the head texture.
- **Beard delivery in 2K26, as the files show it:** (a) scanned superstar's own
  beard baked into `head_color.dds` on `M_Head`; (b) CAS facial-hair parts as
  `M_Combinations` strand-card mesh + `combinations_color.dds` (created
  superstars / alternate looks). There is no third carrier in hand.
- **Elias `M_H_Other` is NOT a beard** (0 chin-zone verts; back/top of head).
- **Face joints** (all models): `J_Jaw`, `J_Tongue1–4`, `J_lowerTeeth`,
  `J_upperTeeth`, `J_Eye_L/R`. None beard-related.

## 3. The 2K26 CAS facial-hair parts system — in the strings in hand

Source: `~/workspace/bannon-show-mode-play/ENG.strings.json` (112,310 strings;
the full SDB is 714,104 strings in repo PR #227 — only this ENG file was
grepped here). Word-boundary search for hair/beard/mustache/goatee/sideburn/
stubble/shave/bald, short strings only (65 distinct):

- **Categories:** `FACIAL HAIR`, `FACIAL HAIR (BEARD)`, `FACIAL HAIR (FULL
  BEARD)`, `FACIAL HAIR (GOATEE)`, `FACIAL HAIR (MOUSTACHE)`, `FACIAL HAIR
  (SIDEBURNS)`, `BEARD`, `GOATEE`, `MOUSTACHE`, `SIDEBURNS`, `RUGGED
  MOUSTACHE`, `RED BEARD`.
- **Numbered formats (counts in a parts table NOT in hand):** `Facial Hair Combo
  %03d`, `Goatees %03d`, `Mustaches %03d`, `Sideburns %03d`, `Hair %03d`.
- **Colour:** `FACIAL HAIR COLOR`, `HAIR COLOR`, `HAIR DYE`, `TWO TONE HAIR
  COLOR`, and the verbatim rule "Hair and Facial Hair can have up to two
  colors."
- **Body hair:** `BODY HAIR (ARM)`, `(BACK)`, `(CHEST)`, `(LEFT ARM)`,
  `(LEFT LEG)`, `(LEG)`, `(RIGHT ARM)`, `(RIGHT LEG)`, `(STOMACH)` + matching
  `%03d` formats.
- **Match type:** `Defeat Legado del Lotharios in a Mask vs. Hair Match` —
  "Mask vs. Hair Match" IS a 2K26 string. (Hair vs Hair as a standalone match
  type is still NOT in the 31-type list; last real one was SmackDown vs Raw era.)
- **Shave designs:** `HAIR SHAVE DESIGNS` + "In Hair Shave Design, you can add
  a shave design to hair styles where the scalp is exposed."

## 4. What was corrected in the brick

Files: `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js` (714 →
~830 lines), `.test.cjs` (19 → 21 tests), plus `bannon-hair-growth-models.md`
§§1, 3, 4, 5, 6.

- **`BEARD_INVENTORY` (new, verified):** per-fighter painted-beard detail,
  M_Combinations textured/flat split, `FA_Comb01` (Elias only), 0 beard joints,
  0 named beard meshes, 0 per-stage variants. `getBeardInventory()`.
- **`CAS_FACIAL_HAIR_2K26` (new, verified):** the 5 categories, 5 numbered
  formats, body-hair categories, colour strings + two-colour rule, Mask vs Hair
  string. `getCasFacialHairCategories()`.
- **`beardVisualFor(character, fighterId)` (new):** returns carrier
  (`head_color.dds` painted beard + M_Combinations cards where textured),
  the fighter's default painted beard, and `variantNeeded: true` — always true
  today, because no per-stage head_color variants exist (not even clean-shaven:
  every fighter has a painted beard by default).
- **`checkHairVsHairBooking(a, b)` (new):** the missing lucha rule — refuses to
  BOOK a Hair vs Hair match when either man has < 3 mm of hair (nothing worth
  losing; Bannon-defined 3 mm threshold, labelled). Booking check only:
  an already-bald loser still resolves as a ceremonial cut once booked.
- **Attire base corrected:** `baseSlotCount2K26` is now **2** (two attire slots
  per superstar — in-ring + entrance), with 200 CAS slots and 2,000 image slots
  recorded alongside, not conflated. Was null/TBD.
- **`missing()` corrected:** attire count VERIFIED, dye VERIFIED as a 2K26
  feature, barber styles PARTIAL (categories verified, counts missing), HvH
  rules PARTIAL (Mask vs Hair string in hand), beard geometry CORRECTED.
- **Tests: 21/21 passed** (`node --check` clean). New tests: beard inventory
  (4/4 painted beards, Enzo-only textured cards, 0 joints, 0 named meshes,
  0 variants), CAS categories (5), `beardVisualFor` + booking check, updated
  `missing()` assertions.

## 5. What now works / what is still blocked

**Now works (data + rules, headless-proven):**
- Beard state, growth, barber, dye, Hair vs Hair, mode persistence — unchanged
  and still passing — PLUS honest visual mapping: every beard stage/style now
  resolves to its real carrier (painted head texture + strand cards) instead
  of "texture-only, unverified".
- Booking a Hair vs Hair match now refuses hairless men (lucha rule).
- Attire slots: first 2 slots are now correctly labelled 2K26-base.

**Still blocked (exact blockers, plain words):**
- **Per-stage beard variants: 0 in hand.** Each fighter has exactly ONE
  head_color (their own default beard). Clean-shaven / stubble / short / long
  head_color variants must be AUTHORED per fighter (or a M_Combinations card
  set per stage). No new beard mesh is needed — the carriers already exist.
- **CAS style counts / IDs: not in hand.** Categories are verified; the parts
  table (how many beards, goatees, mustaches, and their IDs) needs a decode —
  and the full 714,104-string SDB in the repo was not re-grepped here (only the
  112,310-string ENG file).
- **No beard joints:** beard length cannot be rig-driven; it is a texture/card
  swap. Strand motion (if wanted) is procedural only — no clip in hand drives
  any hair joint, beard or scalp.
- **80 stock GLBs / 936 charIds:** repo-only, not on disk — the "a lot of them"
  pattern could not be counted there. Spot-check them when a repo checkout
  lands; the expectation from this audit is that most bearded scanned
  superstars carry the beard the same way (painted head texture).
- **In-ring shaving ceremony:** still owed as a build step (flagged in the
  booking check note).

## 6. Evidence paths (workspace)

- Scan script + raw output: `~/workspace/_beard-scan/scan.py`,
  `~/workspace/_beard-scan/out.txt` (247 GLBs, 0 beard-name hits),
  `~/workspace/_beard-scan/comb.py` (M_Combinations / M_Head vertex bboxes).
- Eye-checked textures (PNG conversions): `~/workspace/_beard-scan/tex/
  elias_head.png`, `cass_head.png`, `finn_head.png`,
  `BaseModel_head_color.png` (Enzo head), `575_Default_Attire_combinations_
  color.png` (Enzo strand cards), `575_Default_Attire_combinations_ALPHA_
  color.png`.
- Sources: 4 fighters' `.mcd` in `bannon-list3-work/mcd-stage/` (EliasPorts,
  EnzoAndCassPorts, FinnBalorEntrancePort); strings file
  `bannon-show-mode-play/ENG.strings.json`.
- Corrected brick + tests: `bannon-hair-growth-bricks/bannon-hair-growth.js`,
  `bannon-hair-growth.test.cjs` (21/21 passed); corrected audit
  `bannon-hair-growth-models.md` §§1, 3, 4, 5, 6.
