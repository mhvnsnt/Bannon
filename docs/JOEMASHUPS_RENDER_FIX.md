# JOEMASHUPS Render Fix Report

**Date:** 2026-11-20 (evening, EST)
**Workdir:** `~/workspace/joemashups-wireup/`
**Status:** ROOT CAUSE PROVEN + FIXED. All 31 GLBs re-converted + re-textured
with the fixed converter. Re-render running; per-model verification follows.

## What Mars said

Mars rejected all 31 renders (~17:30–17:37 EST 2026-11-20, main chat):
the models weren't put together like the source — textures thrown on
randomly, parts assembled wrong. He will NOT hand-correct piece by piece;
it has to be right the first time, exactly like the source. Correction
~17:37: even Torrie Wilson and Kelly Kelly are done wrong too — NO render
in the batch is good. The source files are the only reference.

His defect spec (~17:33, general across the models — the acceptance
checklist):
- EVERY model has a weird skin-colored pattern across the thigh.
- A weird black square across the chest.
- A lot of them have a weird black mark across the face.
- Hair color is mostly right, but some have the WRONG beard color.
- None of the textures are on right; many things misplaced.

Standing rule from Mars: do it right the first time going forward — verify
every model against the source before showing him anything.

## Root cause: the converter flipped V. One line.

**The fault is in `mcd.py`, line 370 (both copies + 2 more copies):**

```python
# BEFORE (wrong):
return [(vals[2*i], 1.0-vals[2*i+1]) for i in range(nv)]
# AFTER (fixed):
return [(vals[2*i], vals[2*i+1]) for i in range(nv)]
```

2K stores UVs in DirectX convention (v=0 at the TOP of the texture), which
is ALREADY glTF convention — glTF also puts v=0 at the top. The parser's
`(u, 1-v)` flip was written on the assumption that a flip was needed
(OpenGL-style bottom-left origin). It wasn't. The flip mirrored every
texture vertically, so every mesh sampled the wrong rows of its texture:

- Thigh verts (raw V ≈ 0.5–0.75, bottom of the texture) flipped to
  v ≈ 0.25–0.5 → the UNDERWEAR rows (black with white tribal designs).
  That's the "weird skin-colored pattern across the thigh" / black thighs.
- Abdomen verts (raw V ≈ 0.0–0.35, torso island at the top) flipped to
  v ≈ 0.65–1.0 → the HAND island rows. That's the hand-print on the
  stomach.
- Chest verts flipped into black/dark regions → the black square across
  the chest.
- Face verts flipped into the beard/hairline rows → the black mark across
  the face (and wrong-looking beards — see "Beard color" below).

### How it was proven (not guessed)

1. **Shift test KILLS the vertex-shift hypothesis** (~17:36–17:41):
   triangle UV-span as a function of UV shift. Orton retro M_Body
   (12,726 verts, 23,168 tris): shift 0 total_span=252.1, long_tris=0;
   best alternative (+1) 690.8 / 361 long. Kelly M_Body (12,699 verts):
   shift 0 = 242.7 / 0 long; best alternative (+1) 2818.2 / 4457 long.
   Shift 0 is optimal by 2.7× (Orton) and 11.6× (Kelly). UVs are
   vertex-correct — no shift, no vertex-order mismatch. The old lane's
   prime suspects (TEXCOORD offset / vertex-order mismatch) are DEAD.
2. **Semantic sampling test** (~17:41): sampling Orton body_color.dds at
   parsed UVs for 3D-defined regions. Raw V: thigh 72% SKIN / 20% BLACK /
   6% OTHER (n=175), chest 100% SKIN (n=188), shin 96% SKIN (n=108).
   Flipped V: chest 31% SKIN / 43% BLACK, shin 61% SKIN. Raw V gives
   correct semantics; the flip makes it worse. (The 20% BLACK on the thigh
   is inner-thigh/groin verts near the underwear boundary — expected, not
   a defect.)
3. **GLB verification** (~17:41): M_Body material is jm_body, embedded
   body JPEG matches body_color.dds (mean abs diff 0.5) and NOT
   underwear_color.dds (diff 70.1). GLB TEXCOORD_0 matches the parser's
   UVs EXACTLY (0 mismatches / 12,726). Right texture, right UVs — the
   fault is the UV *transform*, not assignment, texture choice, or vertex
   mapping.
4. **Decisive experiment — 4-way Blender render test** (~17:43–17:49):
   retro Orton rendered with 4 UV conventions (as-is, V-flip, U-flip,
   U+V-flip) against the modder's own in-game screenshot
   (`Screenshot (2900).png` in the SES_HEAD archive).
   `diag/uv-variants/uv_variants_4up.png` (left to right: A as-is,
   B V-flip, C U-flip, D U+V-flip):
   - A (as-is, parser's flip): black chest bib, hand-print abdomen,
     black tribal thighs — reproduces EVERY defect Mars reported.
   - **B (V-flip = RAW V): CORRECT.** Clean bare chest, tribal tattoo on
     the left upper arm, black trunks with white tribal wings, white
     wrist tape, black knee pads, black lace-up boots — matches the
     source screenshot piece for piece.
   - C (U-flip): black V across chest, black hands — wrong.
   - D (U+V-flip): white chest panel, black arms, trunks on the torso —
     wrong.
   The old lane's claim ("all 4 flip conventions tested, none explains
   it") is EMPIRICALLY REFUTED — the test evidently never ran through
   Blender, or tested the wrong thing. Raw V is the answer.
5. **Cross-format confirmation** (~17:49–17:56): V-flip renders of Kelly
   Kelly, Torrie Wilson (.mcd, JOEMASHUPS 2K26) and Neville (.mcd)
   `diag/uv-variants/vflip_check_3up.png` — all three correct. **Neville's
   yellow trunks ARE THERE** (grey trunks, yellow/gold panel, Union Jack
   on the front) — the "Neville yellow-trunk mystery" was the same V-flip
   fault. Long hair + little goatee visible, per Mars's spec. The fix
   holds across .mdl (2K24) and .mcd (2K26), male and female models,
   body/head/outfit/accessory meshes.

### Beard color — SECOND FAULT, found in the first fixed render

No beard textures exist in the mods (no `*beard*`, `*facial*`, `*goatee*`
files in `extracted/`; no hair textures either — hair parts get flat
colors from the `HAIR_COLOR` table in `texture_glbs.py`). The first fixed
render (Austin Theory Vision) showed a FULL GREY/WHITE beard, while the
source `head_color.DDS` has a DARK short beard. Diagnosis by mesh bounds
(Y is up; head spans Y 1.57–1.96):

- `M_Combinations` sits at Y 1.65–1.84 on the lower face (jaw/chin/mouth)
  — **it is the facial-hair mesh** (beard/mustache shell). Present on
  exactly the 14 bearded/stubble GLBs (Theory, Bron ×2, Punk ×2, Edge,
  Finn, Logan, PAC ×2, Roman ×2, Rusev, Test); absent on all clean-shaven
  men (Orton ×5, Cena, Big E, El Grande, IShowSpeed, Nemeth, Neville) and
  all women. Big E's and Neville's beards are painted on the head texture
  only (no geometry mesh) — the V-flip fix covers those.
- `texture_glbs.py` colored it from `FLAT_COLOR` grey **(0.16, 0.16, 0.17)**.
  glTF baseColorFactor is linear, so 0.16 renders as ~0.43 sRGB — LIGHT
  GREY under the render sun. That's Mars's "wrong beard color" defect.
- **Fix (2026-11-20 ~23:30):** moved `"combinations"` from `FLAT_COLOR`
  into `HAIR_PARTS` in `texture_glbs.py` — the beard now takes the
  wrestler's `HAIR_COLOR` (same as the scalp hair), with the attire
  overrides. All 14 values sanity-checked against the source head
  textures (dark brown/black for Theory, Punk, Roman, PAC, Finn, Bron,
  Test; light brown for Edge/Logan). All 31 GLBs re-textured with the
  fix; renders re-run after.
- **Fix VERIFIED on the Austin Theory re-render (run 2, 2026-11-21
  ~00:07 UTC):** beard-region mean color went from (67.2, 58.3, 56.6)
  — neutral grey, R−B spread 10.6 — to (66.0, 53.0, 47.2) — warm
  brown, R−B spread 18.8. Brightest beard pixels (146, 99, 77) are
  clearly brown. The beard is dark warm brown, matching the source
  head texture's dark beard. The beard's full-jaw extent is the mod's
  own geometry (M_Combinations covers the jaw in the source .mcd) —
  source-faithful, not a defect.
- The scalp-hair flat colors render lighter than their numbers (linear
  0.15 ≈ sRGB 0.42) — verified plausible on the renders, not a defect.

### What was ruled out (old lane + this lane)

- UV convention flips as a class — NO, the flip itself was the bug; the
  old lane's "tested all 4" claim does not survive the Blender test.
- Seam-triangle interpolation (0 long-UV/short-3D triangles).
- COLOR_0 (all white in untextured GLB, stripped in textured; an earlier
  "garbage COLOR_0" reading was an analysis bug, VEC3 read as VEC4).
- Texture data (embedded JPEG pixel-correct vs source DDS).
- Stale renders / texture differences (R1/R2/R3 body textures 0%
  different in torso region; all three BaseModel.mdl files byte-identical).
- Vertex shift / vertex-order mismatch (shift test, item 1 above).

## The fix

**Converter fix (all 4 copies of `mcd.py`):**
- `~/workspace/joemashups-wireup/payload/tools/mcd2glb/mcd.py` (line 370)
- `~/workspace/bannon-2k26-models/payload/tools/mcd2glb/mcd.py` (line 370)
- `~/workspace/bannon-2k26-models/tools/mcd.py` (line 323)
- `~/workspace/bannon-2k26-models/scratch/tools/models/mcd.py` (line 323)

All four now return raw `(u, v)`. No other flip exists in the pipeline
(`texture_glbs.py`, `mcd2glb.py`, `batch_convert_joemashups.py` contain no
image or UV flips — verified by grep).

**NOTE for the 2K26-models lane:** the 119 GLBs in the 2K26-models payload
were converted with the flipped UVs. They are untextured geometry proofs
today, so the flip is invisible — but their UVs are wrong for when
textures are added. That payload needs a re-conversion with the fixed
converter before its GLBs are textured. (Not this lane's job; flagged
here so it isn't forgotten.)

**Re-conversion (2026-11-20 ~22:58):** `reconvert_fixed.py` — driven from
`converted/index.json` (the recorded source list per GLB), NOT from
`batch_convert_joemashups.py`'s JOBS list (JOBS is missing PAC, Neville,
and the retro Ortons). **31/31 re-converted, 0 failures.** Geometry
verified identical to the old conversion for 27/31; the 4 exceptions are
the outfit variants, which are now CORRECT 3-way merges (base + default +
outfit) where the old index recorded the outfit-only counts (8 meshes =
bald barefoot mannequin + singlet fragments — the old lane's outfit fix
re-converted them but never updated the index):

| GLB | Old (index) | New (correct 3-way) |
|-----|-------------|---------------------|
| big_e_outfit | 8 / 26,632 / 47,744 | 15 / 47,001 / 65,466 |
| bron_breakker_outfit | 8 / 26,625 / 47,230 | 17 / 63,005 / 89,666 |
| kendal_grey_outfit | 8 / 93,092 / 112,694 | 20 / 218,162 / 257,937 |
| pac_26_outfit | 8 / 25,547 / 46,006 | 19 / 54,550 / 81,004 |

Index updated with the new counts (31 GLBs, 161,263,380 bytes).

**Re-texture (2026-11-20 ~23:04–23:16):** `texture_glbs.py` — the first
run was killed by a runtime restart (SIGTERM) after 28/31; the remaining
3 (test_default, torrie_wilson_default, cena_towel_prop) were textured
directly and merged into `texture-report.json`. All 31 textured GLBs in
`converted-textured/` are fresh. **Re-texture 2 (2026-11-20 ~23:32):**
full re-run under nohup with the beard fix (`combinations` → hair color);
also regenerates `texture-report.json` cleanly (the run-1 report was a
merge — see the note below, now superseded).

**Re-render:** `render_fixed.py` — Cycles CPU, 32 samples, 768×1024, 3/4
front view. All 31 GLBs from `converted-textured/` to
`renders/<name>_front.png`. The rejected v1 renders are archived in
`renders/rejected-v1/` with a README (DO NOT SHOW TO MARS). Run 1
(~23:19) was killed by a runtime restart after 4/31 renders — and those 4
predate the beard fix, so run 2 re-renders all 31 from the re-textured
GLBs.

## Canon mapping updates (same session)

`CANON_MAPPING.md` + `roster-meta-joemashups.json` updated 2026-11-20:

- **Finn Bálor → Finn Mac** (book character, Mars's ruling ~17:37).
  Spelling: Finn Mac, NO K. Book 4, Police Faction "Chaplain", nightstick
  "like a cross", Finn "The Priest" Mac, finisher The Confession, Canon
  00, LP 7/Exp 11. "Balor" proposal WITHDRAWN. **MANIFEST GAP: Finn Mac
  is NOT in the roster manifest — the manifest needs an entry when the
  mapping lands.**
- **Austin Theory → The Algorithm** (book character — Book 6 line 535:
  "Logan Paul / Austin Theory Archetype"). The book says The Algorithm is
  based on BOTH men, so the Theory mod wires to The Algorithm as an
  additional model. "Theory" proposal WITHDRAWN. **FLAGGED for Mars: one
  canon character, two real-person models** (Logan Paul Vision + Austin
  Theory Vision) — he decides whether that stands.
- **Big E = Goliath APPROVED** (~17:37, condition satisfied — the book
  re-check found NO book character based on Big E; the one "Big E" book
  hit was "big enough", a false positive).
- **Book re-check of all 12 proposals** (manifest archetypes + all seven
  books, name greps + context reads): 9 stand (El Dorado, Blondie,
  Breaker, Dawn, Showoff, High Chief, Grey, Bulgar, Speed), 1 approved
  (Goliath), 2 withdrawn for book characters (Theory, Balor). Aaron
  Reiner IS Scott Steiner (chainmail headpiece, "33 and a 1/3" promo,
  Frankensteiner — Book 5 Pt 2), a DIFFERENT Steiner from Bron Breakker
  (Rick's son), so Breaker stands. Mars confirmed ~18:05: Reiner IS Scott
  Steiner; Gorgon IS Viscera/Big Daddy V (three era models wanted);
  Sam Kennedy IS Shane McMahon (young + older models wanted).
- **Razor's default = 2000s Edge** (Mars ~17:38): Edge 2000 + Edge 2001/02
  (Brood + Edge & Christian eras) become the default when the hunt lands;
  Rated RKO demotes to 2nd/3rd attire. Until then Rated RKO is a
  placeholder default.
- **Resolved names recorded:** Vain Abel Elias = Kane, Cain Elias =
  Undertaker (brothers; "Vain" not "Vane", "Cain" not "Kane"); Crux =
  Christian ("Cruz" was a typo per Mars ~18:03).
- **Procedural-last rule** (Mars ~17:40 + clarification ~18:07): the
  procedural model is NOT deleted when a real model arrives — it moves to
  the VERY BACK as the legacy model, kept in the roster data as the last
  attire slot, never the default. The merge script keeps the `proc` block
  on every character and always defaults to a real GLB; presenting proc
  as a selectable last attire (vs. the fallback field it is today) is a
  game-side follow-up.

## Permanent fix (Mars's order, 2026-11-20 ~19:15)

Mars: when a model comes over, it comes over perfectly — no texture ever
flipped upside down or backwards, nothing ever broken. Two parts:

### 1. One canonical fixed converter, everywhere

- **All 5 copies of `mcd.py` fixed + unified** (byte-identical, md5
  8433a88b…): joemashups payload, models payload/tools/scratch,
  real-crowd-arena tools. The 5th copy (real-crowd-arena) was found by a
  workspace audit — it already had the V fix (copied from the fixed
  payload) but lacked the .mdl + u32 support; synced to canonical.
- **All 5 copies of `mcd2glb.py` unified** (byte-identical, md5
  4a99f6fe…): the tools/ + real-crowd-arena copies were missing the
  last-wins dedup fix; the scratch copy was also missing the unified
  skeleton remap (attire verts bound to bones ≥175 would point at
  nonexistent joints). All synced from the canonical payload version.
- **Full pipeline audit for the same bug class:** `mcd2glb.py` (no UV
  flips; position transform is a proper rotation, `(x, −y, −z)`; winding
  reversal correct for glTF CCW), `texture_glbs.py` (no flips; beard
  fix in both copies), all 5 `batch_convert*.py` (no flips),
  all 4 `convert_tex.py` (2K19 texture converters — no image flips).
  No copy of any converter in the 2K model pipeline carries a flip bug.
- **The fix lands in the repo** with this payload (`tools/mcd2glb/`):
  the canonical converter + the gate + the gate docs. A workdir-only
  fix isn't permanent.

### 2. The verification gate (`tools/mcd2glb/verify_gate.py`)

Every converted model passes through it before delivery — to Mars, to a
PR, to the game. A failure stops the line. Stage A (fast): structure
(A1), UV orientation by skin-region sampling (A2 — catches V-flips),
texture assignment (A3 — right texture on the right mesh, no DEFAULT_FLAT
grey, body/head pixel-match vs source DDS), parts completeness (A4 —
every source mesh present, minus the converter's documented skips).
Stage B (`--render`): render sanity (B1 — no black bibs/blobs) + reference
match (B2 — vs the mod's own screenshot when one ships). **Proven with a
negative control:** the fixed Orton GLB with UVs flipped back to the bug
FAILS A2 (thigh 29%, shin 60%); the fixed GLB passes (thigh 70%, shin
100%). Documentation: `docs/PIPELINE_GATE.md` (in the payload).

## Per-model verification

**Reference rule:** the SES_HEAD retro Ortons (3) are checked against the
mod's own in-archive screenshots. The JOEMASHUPS mods (27 wrestlers + the
Cena towel prop) ship NO reference screenshots — none in their archives,
and their PWM pages are a Nuxt JS shell with "No details available". For
those, verification is eyes-on render vs the mod's own texture files
(`diag/verify-textures/`, 347 PNGs) + Mars's 5-item defect checklist
(clean thighs, clean chest, clean face, correct beard color, all parts
attached) + the automated gate (`verify_gate.py` — Stage A + B). The gap
is recorded here per model, not guessed.

Contact sheets: `diag/verify-sheets/verify_sheet_01.png` … `_05.png`
(6 renders per sheet). Face/beard crops:
`diag/verify-sheets/face_crops_01.png` (+ `_02` when the last 9 render).

| # | GLB | Reference checked against | Verdict |
|---|-----|---------------------------|---------|
| 1 | austin_theory_vision | Mod textures (no screenshot ships). Gate A1–A4 PASS. | ✅ PASS — clean chest/thighs/face; beard brown (verified numerically: mean (66,53,47), brightest (146,99,77)); fur vest, PRESSURE pants, boots all attached. |
| 2 | big_e_nxt | Mod textures (no screenshot ships). | ✅ PASS — singlet + trim + logo correct; clean skin; beard painted on head texture (no beard mesh on this model — correct per source). |
| 3 | big_e_outfit | Mod textures (no screenshot ships). | ✅ PASS — outfit variant: singlet straps down, bare chest clean; 3-way merge (base+default+outfit) correct. |
| 4 | bron_breakker_backlash | Mod textures (no screenshot ships). | ✅ PASS — spiked jacket + red diamond + "23" patch legible; beard brown-grey matching greying hair; clean skin. |
| 5 | bron_breakker_outfit | Mod textures (no screenshot ships). | ✅ PASS — same as backlash (outfit variant), all parts attached. |
| 6 | cm_punk_joemashups | Mod textures (no screenshot ships). | ✅ PASS — C M varsity jacket, star boots; beard brown-grey matching greying hair (face crop verified; the earlier grey numeric reading was the navy collar polluting the sample band). |
| 7 | cm_punk_wm42 | Mod textures (no screenshot ships). | ✅ PASS — white jacket + logo patch legible; beard brown-grey; clean skin. |
| 8 | edge_rated_rko | Mod textures (no screenshot ships). | ✅ PASS — blonde hair + stubble; vest logo patch; "Rated R Superstar" pants text legible, right side up; clean chest. |
| 9 | el_grande_americano_default | Mod textures (no screenshot ships). | ✅ PASS — black/gold mask + singlet + cape + gold-fringed kneepads; clean skin. |
| 10 | finn_balor_2026 | Mod textures (no screenshot ships). | ✅ PASS — black jacket, bare chest clean; dark brown stubble; clean thighs. |
| 11 | ishowspeed_wm42 | Mod textures (no screenshot ships). | ✅ PASS — bare chest clean; red cape flares up behind the head — faithful to the source bind pose (documented in LANDING.md, not a bug); SPEED GANG pants correct. |
| 12 | john_cena_snme | Mod textures (no screenshot ships). | ✅ PASS — "LAST TIME IS NOW" tee legible; denim shorts, cap, wristbands, sneakers + red socks; clean skin. |
| 13 | kelly_kelly_default | Mod textures (no screenshot ships). | ✅ PASS — pink polka-dot set, white belt + lace-up boots; clean skin everywhere. |
| 14 | kendal_grey_default | Mod textures (no screenshot ships). | ✅ PASS — blue studded bodysuit + arm bands + thigh-highs + white boots; clean skin. |
| 15 | kendal_grey_outfit | Mod textures (no screenshot ships). | ✅ PASS — outfit variant, same bodysuit; all parts attached. |
| 16 | logan_paul_vision | Mod textures (no screenshot ships). | ✅ PASS — bare chest clean; blonde hair + blonde beard matching; black studded pants + gold V logo; clean thighs. |
| 17 | nic_nemeth_2026 | Mod textures (no screenshot ships). | ✅ PASS — American flag jacket (stars left, stripes right — correct orientation); bare chest clean; pants + white boots correct. |
| 18 | pac_26_default | Mod textures (no screenshot ships). | ✅ PASS — navy singlet, black towel, wristbands; full dark beard; clean skin. |
| 19 | pac_26_outfit | Mod textures (no screenshot ships). | ✅ PASS — outfit variant: singlet top down, bare chest clean, towel still on; 3-way merge correct. |
| 20 | pac_nxt_neville | Mod textures (no screenshot ships). | ✅ PASS — **Mars's spec, all of it: grey trunks with YELLOW/GOLD panel + UNION JACK on the left hip; long hair; little goatee** (painted on head texture, no beard mesh — correct per source). Bare chest/thighs clean; white wrist tape; grey kneepads/boots. |
| 21 | randy_orton_rated_rko | Mod textures (no screenshot ships). | ✅ PASS — the worst v1 case, now clean: bare chest (no black square), black trunks with red/white tribal, tribal tattoo on LEFT upper arm, white wrist tape, clean thighs/face. |
| 22 | randy_orton_retro | SES_HEAD `Screenshot (2900).png` (in-archive) — side-by-side in `diag/verify-sheets/retro_orton_sidebyside.png`. | ✅ PASS — matches the screenshot exactly: bare chest clean (no black square, no hand-print), tribal tattoo on LEFT upper arm, black trunks with white tribal wings, white wrist tape, black kneepads, black boots. The worst v1 case, now exact. |
| 23 | randy_orton_retro_polo | SES_HEAD `Screenshot (2915).png` (in-archive) — same side-by-side. | ✅ PASS — matches: red/maroon polo with collar, black pants, black belt, black shoes. |
| 24 | randy_orton_retro_tee | SES_HEAD `Screenshot (2908).png` (in-archive) — same side-by-side. | ✅ PASS — matches: black tee, "RANDY ORTON / LEGEND KILLER TOUR" text legible and right-side up, black pants, black shoes. |
| 25 | randy_orton_wm42 | Mod textures (no screenshot ships). | ✅ PASS — modern Orton: full sleeve tattoos on BOTH arms, bare chest clean, black trunks with blue tribal, kneepads with blue logos; clean thighs/face. |
| 26 | roman_reigns_joemashups | Mod textures (no screenshot ships). Face crop: `face_crops_02.png`. | ✅ PASS — long dark hair + full dark beard (brown, matches hair); tribal tattoo on right chest/shoulder; black pants; red/black gloves; bare chest clean. |
| 27 | roman_reigns_wm42 | Mod textures (no screenshot ships). Face crop: `face_crops_02.png`. | ✅ PASS — same hair + beard; red Ula Fala necklace; gold/white gloves; black pants with gold logo; bare chest clean. |
| 28 | rusev_wm42 | Mod textures (no screenshot ships). Face crop: `face_crops_02.png`. | ✅ PASS — bald, full light-brown/blonde beard; chest hair on body texture (source-faithful); black trunks with gold "RUSEV" waistband + lion logo; clean thighs. |
| 29 | test_default | Mod textures (no screenshot ships). Face crop: `diag/verify-sheets/test_face.png`. | ✅ PASS — bare chest clean; black pants with moon/sun designs + "E" belt buckle; elbow pads + white wrist tape; goatee dark grey-brown matching his grey-streaked hair. |
| 30 | torrie_wilson_default | Mod textures (no screenshot ships). | ✅ PASS — pink polka-dot bikini set + belt, pink flared leg covers, black pads, long blonde curly hair; clean skin everywhere. |
| 31 | cena_towel_prop | Mod textures (no screenshot ships). Gate A1–A4 PASS. | ✅ PASS — black towel with "LAST TIME IS NOW" text legible and right-side up along its length (zoomed crop: `diag/verify-sheets/towel_zoom.png`); texture on the right mesh. Renders tiny in the full-body frame — it's a prop, not a wrestler. |

**Verified: 31/31 PASS, 0 FAIL** (eyes-on, against each model's source
textures; the 3 retro Ortons additionally against the mod's own in-archive
screenshots, side-by-side). All 14 bearded models checked for beard color
(face crops: `face_crops_01.png`, `face_crops_02.png`, `test_face.png`).

### Automated gate — final run: 31/31 PASS, 0 FAIL

`python3 -u verify_gate.py --render` (full Stage A + B, all 31 models,
2026-11-21 ~03:10 UTC). Log: `verify_gate_final.log`. Report:
`verify-gate-report.json` (31 entries, all checks true).

The run before this one (27 PASS / 4 FAIL) failed 4 models on A2 only —
a gate bug, not model bugs: the skin classifier required `r > 95`, which
dark skin (Big E, IShowSpeed) never reaches. The classifier is now
tone-agnostic (`r > 40 and r > g + 5 and g >= b - 5 and r - b > 10 and
r < 250`). The 4 models now pass with margin (Big E: thigh 64% / chest
100% / shin 100% / face 83%; Speed: 69% / 100% / 100% / 97%; Roman
wm42: face 89%, was 58% marginal). The flipped-UV negative control still
fails A2 decisively with the new classifier (thigh 29%, shin 69%).

## Landing

**LANDED 2026-11-21 ~04:05 UTC as Bannon PR #198**
(https://github.com/mhvnsnt/Bannon/pull/198) — branch
`muse/joemashups-2k26` @ ef5c7f1e, vs `muse/web-upgrade`, open +
mergeable, no merges (for Mars's review). 48 files, +6,359/−1,187:
31 textured GLBs + 2 JSON + 5 docs + 6 converter/gate tools + merge
script + the 3 wiring files (`model_sources.json` 34 → 53 characters,
`BANNON_v150.html` + `.src.html` bricks regenerated). Gitleaks clean.
Blob SHAs verified live via the API (retro Orton GLB, `mcd.py`, this
report). Push note: the first push attempt 408'd on the 227 MB pack —
fixed with `http.postBuffer 1G` + HTTP/1.1.

Per `LANDING.md` (branch + PR vs muse/web-upgrade, no merges, gitleaks
before push) — AFTER the renders verify. If the execution-risk flag fires
on git work, stop all git work and leave a staged landing plan instead.
Do NOT wire wrong GLBs into the game.
