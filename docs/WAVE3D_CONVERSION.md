# Wave 3d — direct-download lane 2 follow-ups: conversion record

**Branch:** `muse/wave3d-followup` · **Date:** 2026-11-21 · **Workdir:** `~/workspace/joemashups-convert-wave3d/`

## Result

9 mods → **33 GLBs converted, 32 landed** (one dropped as a pixel-identical
duplicate — see below), gate 33/33 PASS (both gates) on everything converted,
all renders look-checked.
7 roster entries (8 index slugs — the two Benoit packs share one entry),
all wired as CHAR_MODEL_DEFAULTS in both HTMLs in the branch.

| Character | Canon | Source | Attires | Rig |
|---|---|---|---|---|
| The Miz '26 | — (new non-book character, name TBD) | Breezus, 2K26 | Not Cursed (default) + 2026 | 193-joint |
| Gorgon | Gorgon | Breezus, 2K25/2K26 | Mabel WWF (default), Viscera 1999, Viscera Ministry, Viscera 2006, Big Daddy V, Big Daddy Voodoo | 175–209-joint |
| Terry Funk | — (real name; Mangle attire for Jack Slade PENDING Mars) | tkn57, 2K23 | Default | 418-joint |
| Chris Benoit | Jack Crippler | tkn57, 2K23 | Primary 10 + 2006 10 = 20 | 199-joint |
| Luke Gallows 2010 | Big LG | Themayorofawsometown, 2K23 | Default (SES 2010 — in the default window) | 199-joint |
| Farooq '99 | Maroon | AlcLegacy, 2K25 | Default (APA '99) | 209-joint |
| Bradshaw '99 | The Secretary of Defense | AlcLegacy, 2K25 | Acolytes '99 | 346-joint |

## Sources (verified vs MANIFEST.md Lane 2 before starting)

All 9 in `~/workspace/joemashups-pull/sources/pwm-free/` — byte counts exact:
THE_MIZ_26_by_Breezus.zip (110,541,316 B), The V Pack/ (5 zips, 177,992,126 B),
VISCERA_1999_by_Breezus.zip (52,344,221 B), TERRY_FUNK_TK_by_tkn57.rar
(37,155,808 B), CHRIS_BENOIT_by_tkn57.rar (123,313,766 B),
CHRIS_BENOIT_2006_10_ATTIRES_by_tkn57.rar (153,838,454 B),
SES_LUKE_GALLOWS_2010/ (41 files, 36,337,886 B),
JBL_JUDGEMENT_DAY_04_by_MopeLovesAsians.7z (1,051,688 B),
ACOLYTES_99_by_AlcLegacy.rar (97,690,276 B).

## Converter: PR #221's version (NOT #215)

Fetched from `muse/wave3c-huntc` @ 1f72319f, hash-verified against the branch
blobs: mcd.py d89c0048… (the .mdl skeleton fix), mcd2glb.py 35550df2…,
dds_load.py f7d958d2…, verify_gate.py 5c431f43…, gen_model_wiring.py 9db73812….
The .mdl fix matters here: Funk, both Benoit packs, and Gallows are 2K23
`.mdl` — all 22 landed GLBs from those packs came out rigged (199–418
joints). Without the fix they would have been static.

## Findings

- **Benoit packs are texture variants, not geometry variants.** All 10
  primary-pack 476_Attire.mdl files are byte-identical (md5 46cd3d80…); all
  10 2006-pack 828_Attire.mdl files are byte-identical (md5 eb98ab67…).
  The 10 attires per pack differ ONLY in textures (all 10 texture-dir
  fingerprints differ). All 20 were converted anyway — the mod ships 10
  attires per pack and Mars's rule is every version stays an attire.
  Converted GLBs confirm it: identical mesh/vert/tri counts, byte counts
  differing by 0–4 B (label string only).
- **The 2006 pack ships TWO bases** (BaseModel + BaseModel_2007, different
  hashes eac1bd… vs b77623…). No per-attire mapping exists in the mod.
  Attire 1 was converted on the 2007 base as an 11th variant — and DROPPED:
  its render is pixel-identical to attire 1 (mean pixel diff 0.005, max
  channel-sum diff 37, 4 pixels of 786,432 differ by >30; identical mesh/
  vert/tri counts). The two bases differ in file bytes but produce the same
  visible model. The variant was converted and gated PASS, then dropped as
  a duplicate — it is NOT in the repo, and the CHRIS_BENOIT entry carries
  20 models, not 21.
- **The Miz '26 ships TWO versions** (218_The_Miz_2026 + 218_The_Miz_Not_Cursed)
  — bases AND attires differ (not duplicates). Same outfit (black "HELLO
  I'M CURSED!" singlet, pink/blue boots); the difference is the HAIR:
  the '26 version has short cropped hair, the Not Cursed version has the
  iconic tall spiky Miz hair. Both converted; the default is Not Cursed —
  the spiky hair is unmistakably The Miz, the short hair could be anyone.
- **JBL Judgement Day '04 is TEXTURE-ONLY** (2 .dds files, no model files
  of any kind) — it retextures the stock 2K22 JBL slot. Nothing to
  convert. The Secretary of Defense gets his model from Bradshaw '99.
  Flagged, not faked.

## Texturing fixes (this lane's `texture_glbs.py` copy, landed)

- HAIR_COLOR entries for all 7 new slugs (Gorgon black, Funk grey-blonde,
  Benoit dark brown, Gallows black, Farooq black, Bradshaw dark brown;
  the_miz already present from wave 3c).
- `l_elbowpad` → `r_elbowpad` alias: the Acolytes mods ship ONLY the right
  elbow-pad texture but the models have BOTH pad meshes (matched pair).
- `l_wrists`/`r_wrists` → `l_wrist`/`r_wrist` + `l_kneepads`/`r_kneepads`
  → `l_kneepad`/`r_kneepad` aliases: plural mesh names vs singular texture
  names (Farooq wrists, Gallows kneepads). Same class as the wave-3a
  Jericho wrist fix, which never reached the #221 copy.
- `l_kneepad`/`r_kneepad` near-black flat (0.08,0.08,0.08): Funk's mod
  ships NO kneepad texture at all, and his whole outfit samples black
  (tights/tops/shoes dominant (0,0,0)). Textured kneepads are unaffected
  (texture wins first).
- Zero DEFAULT_FLAT grey in any GLB after the fixes (gate run 1 caught 4
  GLBs; all resolved in the re-texture).

## Gate fixes (this lane's `verify_gate.py` copy, landed)

- **Torso-only body N/A rule (A2):** the primary Benoit pack's M_Body spans
  only Y 1.13–1.76 (torso + arms — the legs ARE the M_Tights mesh), so the
  thigh/shin regions have no body verts to sample. A region with no verts
  is now N/A instead of a failure, PROVIDED at least one discriminating
  region has verts and passes (chest alone discriminates decisively:
  fixed 91–100% vs flipped 76%, threshold 85%). The check still fails if
  NO body region has verts at all. All 10 primary Benoit GLBs pass on
  chest 100% + face 99% under this rule.
- The painted-face rule (PR #215) fired correctly on Funk (head 40% skin
  — N/A, logged; thigh/chest/shin pass).
- B2 "no in-archive reference" for all 33 converted: none of these mods ships a
  reference screenshot. Manual look-checks against the wrestlers' known
  looks are the real B2 — done by eye, not skipped.

## Gate: 33/33 PASS (both gates) on everything converted; 32/32 landed

- Gate A0–A4 (verify_gate.py): run 1 was 19 PASS / 14 FAIL (Benoit primary
  ×10 A2 no-verts, Bradshaw/Farooq/Gallows/Funk A3 unresolved textures);
  after the fixes above, run 2 was 14 PASS / 0 FAIL — **33/33 on
  everything converted** (the 2007-base variant passed too, before it was
  dropped as a duplicate). Full re-run on the landed 32: **32 PASS,
  0 FAIL** (`gate_wave3d_full2.log`).
- Gate A5/A6 (verify_gate_jboy.py): run 1 was 22 PASS / 11 FAIL (Benoit
  primary ×10 A2 no-verts + Funk painted face — the JBOY gate lacked both
  A2 rules); after porting both rules, run 2: **11 PASS, 0 FAIL**, for
  **33/33 on everything converted**. Full re-run on the landed 32:
  **32 PASS, 0 FAIL** (30 in `gate_wave3d_jboy_full2.log`, killed by a
  runtime restart 2 short; the remaining 2 Miz models passed in
  `gate_wave3d_jboy_miz.log`). The JBOY gate lands in this PR
  (`tools/mcd2glb/verify_gate_jboy.py`) — it is not on PR #221's branch,
  and it is the only gate copy with A5/A6 until the merged gate lands.

## Wiring verification (in the branch, both HTMLs)

- 7/7 keys have CHAR_MODEL_DEFAULTS rows: `THE_MIZ`, `GORGON`,
  `TERRY_FUNK`, `CHRIS_BENOIT`, `LUKE_GALLOWS`, `FAROOQ`, `BRADSHAW` —
  each pointing at its wave-3d GLB, in both `BANNON_v150.html` and
  `BANNON_v150.src.html`.
- `model_sources.json`: 34 → 41 characters, 7 new entries (CHRIS_BENOIT
  built from two slugs — the primary pack creates it with 10 models, the
  2006 pack appends 10 more via the merge path, which never demotes the
  default), 0 lost, 0 changed. The diff is large because the merge script
  re-serializes the file with sorted keys — content-verified identical for
  all 34 pre-existing entries.
- MODEL_LIBRARY: 32/32 wave-3d GLBs in both HTMLs (108 total library rows).
- Generator: the FIXED refreshing version from PR #221, with the 6 wave-3d
  keys added to NEW_CANON (THE_MIZ was already listed from wave 3c) and a
  dedupe fix: a character that is BOTH in NEW_CANON and a candidate
  (THE_MIZ, TERRY_FUNK) used to get two identical defaults rows; the
  generator now dedupes (37 generated rows, each key exactly once).
- THE_MIZ MERGE NOTE: on this branch the default is the Not Cursed look
  (spiky hair). PR #221's Miz '09 is being re-wired to the same new
  real-name character (follow-up commit on muse/wave3c-huntc); when the
  PRs merge, all three Miz models land on THE_MIZ and the default ('09,
  Mars's favorite, vs '26, newest) is Mars's call.

## Renders

32 Blender Cycles CPU renders (768×1024, 3/4 front view) in `renders/` for
the landed models (the 2007-base render survives in the workdir as the drop
evidence), all look-checked by eye — **32/32 PASS**. No in-archive
references exist in any of the 9 mods, so the look-checks are against the
wrestlers' known looks. Verdicts:

- **Miz ×2:** both the "HELLO I'M CURSED!" singlet + pink/blue boots;
  Not Cursed has the iconic spiky hair, '26 has short cropped hair.
- **Gorgon ×6:** Mabel is the purple "WHOOMP THERE IT IS" overalls (the
  default, instantly recognizable); Viscera 1999 + Ministry are the black
  Ministry look with shades + mohawk (distinct models — different heads,
  3,936 vs 4,382 head verts); Viscera 2006 is the purple "love machine"
  pajamas with the open-chest design painted into the attire texture
  (verified: the source attire texture is 14.7% skin-toned by design);
  Big Daddy V is the tattooed singlet + suspenders; Voodoo is the
  "VOODOO MURDERERS" tank + durag. Skin showing at knees/shins on the
  Big Daddy V / Viscera models is the source geometry (tights mesh spans
  Y 0.35–1.31, shoes to 0.43) — the tights texture is solid black, so
  nothing is mis-textured.
- **Funk:** Chainsaw Charlie look — black "FUNK" tee, red bandana, long
  grey-blonde hair, face paint (the reason the gate's face check is N/A),
  near-black kneepads reading as dark grey gear.
- **Benoit ×20:** primary pack is clean-shaven, 2006 pack is bearded; all
  20 tights designs distinct and fully textured (the two packs share some
  designs on different sculpts).
- **Gallows:** bald SES 2010 look — black tank, camo shorts, black
  kneepads (the alias fix, both knees textured).
- **Farooq + Bradshaw:** matching black Acolytes '99 tights with the
  red/white symbol, chest tattoos, both elbow pads + both wristbands
  textured (the alias fixes).
- **No Anderson-goatee-class flaw found** — no flat grey chunky polygons
  on any face; no untextured meshes anywhere.

## Landing checks

- Gitleaks: full-tree scan found 81 findings, ALL pre-existing — 26 each
  in `BANNON_v150.html`, `BANNON_v150.src.html`, and `index.html` (which
  this PR never touches), plus 1 each in `fbtest.txt`,
  `firebase-applet-config.json`, `merged_BANNON_v150.html`. **0 hits on
  any line this PR adds**, and a scoped scan of every new wave-3d file
  (GLBs, tools, docs, model_sources.json) is clean.
- NO-SPARSE-COMMIT: staged diff is 43 additions + 4 modifications,
  **0 deletions**. The 4 modified files are the two HTMLs,
  `src/data/model_sources.json`, and `tools/models/gen_model_wiring.py`.
  The GLBs were staged with `git add --sparse` (assets/models/2k26/ is
  outside this clone's sparse-checkout definition).
- Blob SHAs verified live via the API: 47/47 match, 0 mismatch.
- PR: [#251](https://github.com/mhvnsnt/Bannon/pull/251) (open, mergeable,
  `muse/wave3d-followup` @ `71f11b21` vs `muse/web-upgrade`).
