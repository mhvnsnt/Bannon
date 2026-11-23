# Bannon CAS Appearance Variants — brick record

Date: 2026-11-22/23. Workspace only. Not merged, not appended, not live.
Namespace: `BANNON_CAS_APPEARANCE_VARIANTS`.

## Files (this lane only — no other lane's files were edited)

- `~/workspace/bannon-cas-appearance-variants/bannon-cas-appearance-variants.js`
  — the brick. `node --check` clean.
- `~/workspace/bannon-cas-appearance-variants/bannon-cas-appearance-variants.test.cjs`
  — headless tests, no network, no files. Run:
  `node bannon-cas-appearance-variants.test.cjs`
- This record: `~/workspace/bannon-cas-appearance-variants-brick.md`

## What it does

Extends (imports, does not duplicate) the three existing bricks:

- `bannon-cas-parts/bannon-cas-parts.js` (CAS parts brick)
- `bannon-cas-swap/bannon-cas-swap.js` (swap brick)
- `bannon-hair-growth-bricks/bannon-hair-growth.js` (hair growth brick)

Full variant coverage in 18 categories, one `setVariant(appearance,
category, value)` dispatcher plus named setters:
`hairstyle, hair-color, two-tone, beard, mustache, sideburns, goatee,
full-beard, face-paint, eyelashes, eyebrows, scars, tattoos, eyes,
eye-color, teeth, skin-tone, body-hair`.

## Test counts

- **This brick: 96 passed, 0 failed** (`node --check` clean on both files).
- Upstream, re-run after this lane (untouched by this lane):
  - CAS parts: **31 passed, 0 failed**.
  - Swap `src` harness (`test/cas-swap.test.cjs`): **29 passed, 0 failed**.
  - Swap top-level test: 157 passed, **1 failed (pre-existing**, in the
    other lane's file — not touched, not re-litigated here).
  - Hair-growth test: **1 pre-existing failure** — a stale assertion
    expecting the old linear scalp rate 1.0 (`scalp rate 1.0 (got
    undefined, want 1)`); the brick itself moved to the RDR2 curve.
    Not touched by this lane.

## Verified carriers used (no inventions)

- **Beard**: head_color.dds painted beard on M_Head (4/4 fighters) +
  **M_Combinations** strand-card mesh (4/4 fighters, **0 named beard
  meshes, 0 beard joints**, 100% rigid to J_Head). Textured
  combinations_color.dds on Enzo only; flat on Finn/Cass/Elias.
- **Hair joints: 417 influencing, 0 driven by clips** — no clip in hand
  animates hair (Elias 133 / Enzo 279 driving joints per the swap
  brick's HAIR_TOTAL_JOINTS, hair-joints.json).
- **Suite base**: 200 CAS slots / 2,000 image slots / 60 attire + 40
  head-body layers / 2 attire slots per superstar (parts brick,
  public-source lane). Bannon extension: **10,000 practical cap**.
- **Hair colour / two-tone**: HAIR DYE, TWO TONE HAIR COLOR, FACIAL
  HAIR COLOR and "Hair and Facial Hair can have up to two colors" are
  VERIFIED SDB strings (ENG.strings.json, via the hair brick). The 11
  dye colours are BANNON-DEFINED.
- **Body hair**: 9 regions VERIFIED from SDB categories (ARM / BACK /
  CHEST / LEFT ARM / LEFT LEG / LEG / RIGHT ARM / RIGHT LEG / STOMACH).
  Levels (none/light/medium/heavy) are BANNON-DEFINED; no
  geometry/texture in hand — assignment is data-only.
- **Face paint**: NO face-paint mesh/texture exists as such; candidate
  carrier M_Combinations is UNVERIFIED (beard vs paint vs other overlay).
- **Eyebrows**: NO brow mesh/node/texture — painted into head_color.dds,
  move ONLY bundled with a skin-texture swap, never alone.
- **Eyelashes**: M_TransB_eyelash (Finn/Cass) vs M_transB_eyelash
  (Elias/Enzo) — case differs, treated as DIFFERENT meshes by the
  reconciled swap brick (shared-slot rule, no transplant-ADD, no refit
  in hand). Same-case swap PROVEN; cross-case REFUSES with a refit-step
  supply. Eyes (M_EYE) PROVEN, teeth (M_Teeth) PROVEN, skin/eye-colour
  TEXTURE (UV NOT measured). 0 morph targets in any GLB — face/body
  change is whole-mesh swap only.
- **Scars / tattoos**: NO scar or tattoo mesh/texture/image in hand.
  Scars are recorded in data (visual MISSING); tattoos are PLANNED in
  data only (`planned-not-choosable`, imageSlot bound 1–2000).
- **Facial-hair components**: mustache / beard length / sideburns /
  goatee / soul-patch compose to the 10 Bannon beard styles.
  **Sideburns-only has NO Bannon style and refuses MISSING** —
  "Sideburns %03d" is catalogued (ENG.strings.json id 1101853469) but
  no parts-table mapping links it to M_Combinations.

## Per-stage variants

- Hair ladder (hair brick): bald 0 / buzz 3 / short 15 / medium 60 /
  long 150 / very-long 300 mm. Beard ladder: clean-shaven 0 / stubble 1
  / short-beard 10 / medium-beard 30 / long-beard 80 / very-long-beard
  150 mm. Task shorthand (clean-shaven/stubble/short/medium/long/
  very-long) maps onto both ladders (`stageVariant('hair'|'beard', id)`,
  `listStageVariants`, `hairStageVariant`, `beardStageVariant`).
- Beard stage visuals are **missing per stage**: `head_color_<stage>.dds`
  must be authored for every stage — only each fighter's own default
  painted beard exists. `beardStageVariant` returns the variant name,
  the M_Combinations card transform (scaleY/opacity/sway, via the hair
  brick's `beardGrowthVisual`), and `variantNeeded: true`.
- Hair stages are choosable in data (length-gated by the hair brick's
  RDR2 curve); no per-stage M_Hair mesh is authored in hand.

## Bald-start rule (bio-based, no guessing)

Precedence in `getGrowthRule(characterId)`:

1. **Owner override** in this brick's registry (`setGrowthRule`) —
   a non-unknown value REQUIRES a `bioSource` citation or it REFUSES.
2. **The 4 fighters in hand: can-grow both tracks** (M_Hair + painted
   beard, eye-checked — parts brick; hair-brick audit fightersInHand).
3. **The hair brick's book audit** (§2d, OTTR TXT grep 2026-11-22,
   86 book-named): scalp can-grow 16 / never-grows **0** / unknown 70;
   beard can-grow 6 / never-grows **0** / unknown 80. Read off a bald
   probe state's `baldStart` field (the audit functions are NOT
   exported by the hair brick).
4. **UNKNOWN** — mechanics treat unknown as can-grow, reporting stays
   unknown.

No NEVER-GROWS classification has book evidence anywhere; never-grows
is an owner decision, never a book fact. Bald NOW but nature unknown —
Locomotive, Gunner, Bill Dozer — stay UNKNOWN. Registry overrides are
passed through as the hair brick's own `baldStart`, so the hair brick
enforces them natively too (`neverGrowsSkipped` on fades);
`applyFadeWithRule` also reverts any step a never-grows track takes.
`daysToStageWithRule` returns BLOCKED (unreachable, not a day count)
for a never-grows track.

## What is choosable now (18 categories)

`choosableSummary().byStatus`: **choosable 14, unverified 1, bundled 1,
missing 2.**

- Choosable (14): hairstyle, hair-color, two-tone, beard, mustache,
  sideburns, goatee, full-beard, eyelashes (same-case), eyes, eye-color,
  teeth, skin-tone, body-hair (data-only visual).
- Unverified (1): face-paint (design stored as data; M_Combinations
  meaning unproven).
- Bundled only (1): eyebrows (move only with a skin-texture swap).
- Missing visual (2): scars (data record only), tattoos (plan only).
- Beard styles are choosable in DATA, but every per-stage beard VISUAL
  is missing until its `head_color_<stage>.dds` is authored.

## What is still blocked

From `missing()` in the brick:

- Per-stage beard visuals: 0 `head_color_<stage>.dds` variants in hand.
- Per-stage hair meshes: no authored per-stage M_Hair mesh in hand.
- Face-paint proof: combinations_color.dds texture/visual check not done.
- Eyebrows as an independent part: no brow mesh/node/texture.
- Scars visual / tattoos visual / body-hair visual: no textures in hand.
- Sideburns-only: no parts-table mapping (ENG id 1101853469).
- Hair joints driven by clips: 0 — no clip animates the 417 joints.
- Growth-rule bios: 70 scalp / 80 beard UNKNOWNs of 86 are owner calls.
- Morph targets: 0 in any GLB (whole-mesh swap only).
- Render proof: headless only; no Blender/phone render of any variant.

## Notes for the parent lane

- **Parallel-lane changes landed mid-task** (not edited by this lane,
  adapted to): the hair brick gained a bald-start audit (§2d,
  BALD_START_AUDIT / classifyBaldStart / setBaldStartRule, plus
  beardZones and a freeze rule) and the swap brick gained a reconciled
  shared-slot rule (case-sensitive mesh names; no transplant-ADD). This
  brick delegates to both as currently written. One inconsistency
  inside the hair brick itself, NOT fixed here (other lane's file):
  `classifyBaldStart` does not consult its own `fightersInHand`, so a
  probe of `finn_balor_2019` returns unknown — this brick covers that
  with the explicit 4-fighter file-evidence step.
- The hair brick's first `node --check`-era failure seen during this
  task (`classifyBaldStart is not defined`) was the file mid-write by
  the parallel lane; on re-run the function exists at line 845 and all
  96 tests pass.
- `/tmp` is 100% full (512M tmpfs) from another lane's `/tmp/rartest`
  (492M); it caused one transient ENOSPC in the swap harness run, not
  in this brick's tests. Not cleaned here — another lane's files.
- Pre-existing upstream failures (see Test counts) are in other lanes'
  files and were left untouched per the task constraint.
