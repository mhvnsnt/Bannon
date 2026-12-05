# PS-7 Report — Beard via Head/Face (CUSTOMIZE v1.5.0)

Part-swap program, lane PS-7. 2026-11-23 ~17:55–23:30 EST.
**PR #517 OPEN + MERGEABLE** — https://github.com/mhvnsnt/Bannon/pull/517
(branch `muse/partswap-ps7-beard` @ `557224f0a0c5`, base main @ `3efde87e`,
1 commit, 25 files, +1190/−19, 25/25 blobs verified on origin).
Do NOT merge — parent merges after verification.

## Verdict

**Done. Gray beard for Big Cash works in-game.** `addBeard(fighter,
'full', { color: '#8a8378' })` puts a full gray beard on Kevin Nash,
proven in the browser against the real v1.5.0 brick + the real repo
Nash GLB, front + 3/4 + posed, all eye-checked. The same call works
on Albert (a different head shape and skin tone) with zero changes —
the fixed UV rect transfers because all 2K26 heads share one UV
template.

**Path ruling (documented, per the brief's done criteria): the
texture path (a) is the complete 2K26 mechanism; the mesh path (b)
is ruled OUT with evidence.** 2K26 has no beard mesh anywhere — the
122 facial-hair entries are all texture-mechanism, and the only
facial-hair-adjacent mesh (`M_Combinations`) is a hair-shader card
that renders as a flat white blob in our pipeline; grafting it would
reproduce the Hawk face v4 mustache-blob defect. No new mesh slot
was invented.

## What was verified first (the 122 entries)

- Jtable counts (bf02-CAS, file_id CASP): GOATEE 53 records (46,224 B),
  MUSTACHE 43 (37,368 B), SIDEBURNS 26 (22,296 B) = 122.
  `FACIAL_HAIR_FULL_BEARD`: NO jtable exists.
- Slots file (532-GLB survey): GOATEE/MUSTACHE/SIDEBURNS all
  `kind: "texture"`, meshes `["M_Head"]` only.
- `src/data/caw2k26.ts` on main: all three `partCount` 53/43/26,
  `bannonTarget: 'hair.facialHair'`, slot table `kind: 'texture',
  status: 'mechanism'`; PS-8's browser badges them TEXTURE.
- PS-1 decode REPORT §9 (exe strings): the `FACIAL_HAIR_*` enum exists
  but no FULL_BEARD jtable — "consistent with beards baked into
  head/face, not mesh parts."
- Aux-hash resolution attempted and exhausted: 0/40 aux u64s resolved
  against 44,051 catalog hashes (including 0/44 for the HAIR control)
  — the aux u64s need the bf02 CAS asset catalog, not in hand (PS-1's
  known gap). Dead end; does not affect the verdict.
- Mesh-name sweep across 6 GLBs (Nash, Punk wm42, Punk donor, Mil,
  Hawk v4, Animal NWA v9): zero beard-like mesh names.
- `M_Head_Caruncle` is NOT a beard mesh: 446 verts confined to the eye
  region — lacrimal-caruncle (eye-corner) detail. `head_caruncle_color`
  is 2K26's name for the full head texture.

## What was built

**`tools/bricks-2k26/BANNON_CUSTOMIZE.html` v1.4.0 → v1.5.0**
(149,332 → 159,287 bytes), spliced byte-identically into
`BANNON_v150.html` + `BANNON_v150.src.html`:

- `addBeard(f, style, { color, opacity, url })` → Promise. Style is a
  `beardStyles` key (`full` / `goatee` / `mustache` / `sideburns`) or
  a direct image URL (treated as the `full` rect). Color is a
  `#rgb`/`#rrggbb` tint (default Punk's natural brown `#ad715f` —
  the dense-beard median measured by the extractor; Big Cash's gray
  is `#8a8378`, warm gray — neutral `#808080` read blue on skin).
  Follows `setFacePaint`'s shape exactly (load → validate → composite
  → rollback on failure; `{ ok, reason }` errors, never throws).
- `removeBeard(f)`, `getBeard(f)`, `listBeardStyles()`.
- `_tintImage` / `_tintImageData` (pure, node-testable) /
  `_parseHexColor`: the PNGs are grayscale strand patterns, so the
  tint scales by relative luminance (a strand at lum 0.5 comes out
  exactly the tint color); alpha untouched.
- Layer order on `M_Head`: base → beard → face paint → logos
  (beard layer pushed FIRST in `_layersForMesh`). Paint wins
  overlaps; the wear-off hook fading paint reveals the beard.
- `M_Combinations` handling (the finding that made the acceptance
  case work — see below): `addBeard` hides the card while a beard is
  on (`_hidCombinations` flag, `includeHidden` find so re-applies
  are idempotent); `removeBeard` / `reset` restore it
  (`_restoreCombinations`).
- State: `st.beard = { style, color, url, opacity }` (+ runtime-only
  `_image` / `_rect` / `_hidCombinations`, stripped on save);
  `applyCustomization` merges + re-applies via `addBeard`;
  `reset` clears it + restores the card.
- BODY_MORPHS untouched (0 matches for addLogo/_composite/uvAtPoint —
  it has no composite machinery).

**`tools/customize/extract_beard.py`** (new) + 4 PNGs under
`assets/creation/beards/` (full 560×334, goatee 314×267, mustache
262×91, sideburns 570×227; 576 KB total). Source: Punk's
`head_caruncle_color` from the repo's `cm_punk/default_attire.glb`
(pixel-identical to the Pablo v3 donor, mean abs diff 0.0 — the
extractor accepts a JPG or a GLB). Method: eye-read region polygons
off a gridded crop (Hawk v4 lesson — luminance, local variance, and
speckle density all failed to separate stubble from skin);
luminance strands (hue removed, no skin-tone leak); strength =
darkness vs an inpainted + heavily blurred skin field; lips excluded
(the `transfer_beard.py` rect, feathered); dense core reaches alpha
1.0. Two tune cycles: strength scale 0.15 → 0.12 (the 0.15 core left
the mustache at ~0.73 alpha, so Nash's dark mustache showed through
in brown patches) and gray `#808080` → `#8a8378` (warm).

**`tools/customize/harness.cjs`** — 20 new PS-7 checks (registry +
rect validity, tint math, hex parsing, failure paths, layer order,
round-trip, reset, card-restore paths). Also fixes the stale
paint-registry expectation 31 → 32 (main's registry gained a 32nd
design, `john_ford_stubble`, after PS-6 ran).

**Docs** — `docs/2K26-CUSTOMIZE.md` (v1.5.0, nine operations, PS-7
section, and a correction: the old "beard mesh" note is now
identified as the `M_Combinations` card), `docs/CUSTOMIZE-API.md`
(beard API section + quick-start + version line),
`docs/2k26-customize/PS7-BEARD-PROOF.md` (new) + 11 renders.

## The shared UV template (why one rect works on every head)

Chin tip `(0.5, 0.997)` and nose tip `(0.5, 0.456)` — identical on
Punk, Goldust, Nash, Albert. The chin is exact on every head measured
(0.997 on Nash AND Albert in the browser proof). The nose-tip vertex
varies slightly by head (Punk 0.456, Nash 0.464, Albert 0.469 — the
nose tip is a rounded cluster, so the max-z vertex differs), but the
beard's top edge (mustache v 0.505) sits well below the nose either
way. The same `(u, v)` is the same anatomy, so a beard cut from
Punk's texture lands on the right place on every head.

## M_Combinations (the card that hid the beard)

Bearded characters carry an `M_Combinations` mesh (Nash 5,456 verts,
Punk 5,804, Albert 1,531) — 2K26's hair-shader facial-hair card,
rendered by the hair shader in-game and flat white in our pipeline
(no hair shader — the Hawk face v4 defect, where the card was
detached from the GLB as a floating mustache blob). It covers the
chin/mouth region, so the FIRST proof run's before/after renders
looked identical: the white card hid the texture beard underneath
(the texture deltas proved the beard had landed — chin 0.143). The
fix is in the brick, not just the proof: `addBeard` hides the card
while a beard is on; `removeBeard` / `reset` restore it. This is the
ONLY facial-hair-adjacent mesh in 2K26, and it is not a beard donor.

## Proof

- **Harness:** `node tools/customize/harness.cjs` — **230 passed,
  9 failed**; the 9 are exactly the PS-2 baseline pre-existing
  catalog-data failures (the named-catalog workdir files are gone
  from the workspace), zero regressions. 20/20 beard checks pass.
- **Browser proof:** `node proof/shoot-ps7.cjs --batch=all` —
  **5/5 cases, 0 assertion failures** (nash, goatee, layering,
  roundtrip, albert). Nash: landmarks chin (0.5, 0.997) / nose
  (0.495, 0.464); deltas chin 0.143, cheek 0.09, lip 0, forehead 0.
  Albert: chin (0.5, 0.997) / nose (0.5, 0.469); deltas chin 0.188,
  cheek 0.228, lip 0, forehead 0. Layering: 2 layers live.
  Round-trip: save/reset/re-apply brings the beard back with its
  color + re-hides the card.
- **Renders: 11/11 eye-checked PASS** (front, 3/4, posed, goatee,
  layering, round-trip, removal, Albert front + 3/4, both befores).
  Two assertion bugs found and fixed during the run (both test bugs,
  not product bugs): the goatee correctly does NOT touch the cheek
  point (style-dependent expectation), and the nose-tip tolerance is
  ±0.02 (the max-z vertex varies by head). One test-asset bug: the
  first layering render used a from-memory data-URL "red square"
  that was a broken PNG (PIL: broken data stream; Chromium loaded it
  transparent) — replaced with a real red PNG file; the re-run shows
  the red strip over the beard correctly.
- **Splice:** `splice.py` guards passed (base == lane copy for all 4
  whole files); the v1.5.0 block is byte-identical in both engines +
  the brick file; both spliced blocks `node --check` clean; engine
  script-block count unchanged (297 each).

## Known limits (documented in the proof doc + 2K26-CUSTOMIZE.md)

- On heads whose beard is BAKED into the texture, the new beard
  layers OVER the baked beard — the dense core covers it (same
  caveat as face paint on baked-paint heads).
- All four styles are cut from Punk's beard; other donors are future
  extractor runs, not new code.
- Tint is hex-only in v1; named colors / HSL are a UI concern.
- All 2K26 hair renders white in the proof rig (flat hair-shader
  materials, no hair shader — the same in every PS-2/PS-3/PS-6 proof
  render, not a PS-7 issue).

## Files (workdir)

- `BANNON_CUSTOMIZE.html` (v1.5.0), `tools/customize/harness.cjs`,
  `tools/customize/extract_beard.py`, `assets/creation/beards/*.png`
- `proof/ps7-proof.html`, `proof/ps7-proof.js`, `proof/shoot-ps7.cjs`,
  `proof/brick.js` (extracted), `proof/vendor/` (three + GLTFLoader,
  copied from PS-6), `proof-assets/paint-red.png`
- `assets/glb/nash_default.glb` (repo file, 4,723,860 B),
  `assets/glb/target_albert.glb` (PS-2 copy)
- `renders/ps7-*.png` (11) + `renders/ps7-results-all.json`
- `docs/2K26-CUSTOMIZE.md`, `docs/CUSTOMIZE-API.md`,
  `docs/2k26-customize/PS7-BEARD-PROOF.md`
- `fetch_base.py`, `splice.py`, `api_push.py`, `create_pr.py`,
  `COMMIT_MSG.txt`, `PR_BODY.md`, `api_tree/` (base 3efde87e)
- `work/` (extractor dev copy, textures, gridded crops, previews,
  pristine base copies, nash_repo.glb)
- `node_modules` is a SYMLINK to `../ps6-hair/node_modules`
  (playwright-core) — do not push it.

## Follow-ups (not PS-7 scope)

- PS-9 (gate) keeps the slot table in sync (PS-8 note).
- Engine-side placement-offset application is still owed (PS-8 note;
  CUSTOMIZE has no placement-offset API).
- A live hair-chain driver is still future work (PS-6 note).
- Other beard donors (longer beard, different curl) are future
  extractor runs.
- The `john_ford_stubble` paint design (32nd registry entry) is a
  face-paint stubble — worth a look if a stubble-only beard style
  is ever wanted, but it is paint, not a beard asset.
