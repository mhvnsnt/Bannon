# PS-3 REPORT — limb-aware fit + morph-aware fit

**PR:** [#511](https://github.com/mhvnsnt/Bannon/pull/511) — open, mergeable, 1 commit
`50a04d06a9f7`, base `muse/web-upgrade` @ `92c59826`, 71 files, +2412/−87.
**Do NOT merge** (sweep owns merges).

**Workdir:** `~/workspace/bannon-working-game/part-swap/ps3-fit/`
**Program:** part-swap, PS-3. PS-2 merged as #483 (2026-11-23 14:14 EST, 22/24 slots proven).
**Brick:** BANNON_CUSTOMIZE v1.3.0 (105,267 → 132,369 bytes), spliced byte-identically
into `BANNON_v150.html` + `BANNON_v150.src.html`.

## What shipped

### 1. Limb-aware fit (`fit:'limb'`, ELBOW_PADS + KNEE_PADS only)
- **Joint anchor, y/z-only** (`_anchorLimb`): the pad's centre is placed on the
  anchor joint's bind position in y/z; x keeps the body-centre fit (elbow pads
  sit 3cm outboard of the joint — full anchoring would drag them inboard).
  Anchor = among the mesh's top-weighted joints (top 8, both JOINTS_0+1), the
  one closest to the fitted bounds centre that exists in the target skeleton.
  Donor joint POSITIONS are unusable (raw-conversion skeletons are Y-mirrored);
  only the joint NAME transfers, the position comes from the target.
- **Per-station limb push-out** (`_pushOutOfLimb`): 12 stations along the pad's
  long axis, each with its own elliptical profile from the target's verts there
  (the limb slopes ~13°, tapers, and sits up to 14mm off the pad's centreline).
  Pad verts inside the ellipse are pushed out to surface + 3%/12mm, in the
  perpendicular plane only (axial coordinate untouched). Stations with no
  target verts inherit the nearest non-empty one.
- **Garment-aware profile**: the stations profile the DRESSED limb — each
  ellipse expands to the target's skin-tight UNDER garments (TIGHTS, BOTTOMS,
  UNDERWEAR, TOPS, OUTFITS, SOCKS, SHOES, resolved by `_meshSlotFor`). A
  garment vert counts when outside the body ellipse but within 3.5cm of it,
  tested against the BODY radii (a loose garment cannot chain in); only radii
  grow, the centre stays the body's. Outer layers (jackets) are EXCLUDED — the
  pad belongs under them, and distance cannot separate a jacket sleeve (≤2.5cm
  off the arm at the elbow) from tights; the layer comes from the slot map.
- **Numbers (all measured, not guessed)**: push cap 8cm (legitimate dressed
  pushes reach 7.6cm at the knee front); clearance 3%+12mm (the ellipse
  undershoots a boxy limb cross-section by up to 8mm at the diagonal bins,
  plus ~3mm facet sag — the body push-out's 5mm left tights poke-through);
  cutoff 0.15m arm / 0.20m leg (the same leg's thigh at the top stations sits
  0.15–0.16m from the knee joint); leg-axis same-side-of-midline filter (the
  first cut's 0.25m cutoff let the other leg's inner thigh contaminate the
  profile and exploded both kneepads across the midline). Chains (mesh name
  contains 'chain') skip limb treatment and keep the PS-2 body fit. No
  resolvable joint: body-centre fit, no crash.

### 2. Morph-aware fit
- `_morphedPositions(mesh)` CPU-evaluates `base + Σ influence×delta` from the
  GLB morph targets + live influences (threshold |v|>0.001); null when no
  active morphs.
- `_refBox` fits against the CURRENT surface: meshes WITH morph targets get
  manual bounds from current positions (morphed when active, base when not;
  donor always base); meshes WITHOUT morphs keep Box3. **three's Box3 is
  WRONG on morphed meshes** — `computeBoundingBox` expands the box by the
  morph extremes at FULL weight regardless of live influence (Tensai M_Body:
  Box3 x ±0.929 vs true base ±0.86 — identical at influence 0.5 and 1.0).
  At weight 0 the old code fitted against a box 7cm too big.
- `_pushOutOfBody` and `_pushOutOfLimb` both take morphed positions (the
  first cut wired only the body push-out; the limb push-out read base
  positions and the Tensai kneepads rendered as fragments inside the leg).
- No new wrap hook: the existing `_reapply` → `applyCustomization` → `setPart`
  re-swap after `applyShapeMorphs` becomes morph-aware automatically. Bone
  scale needs no work (parts follow the skeleton); SCULPT needs none (CPU
  position edits — the fit reads sculpted bounds, and SCULPT re-prepares each
  apply so donor meshes sculpt too). Only GPU morph-target morphs were
  invisible to the fit.

### 3. Slots flipped to proven
ELBOW_PADS + KNEE_PADS: `fit:'body'`→`'limb'`, status `mechanism`→`proven`.
**24/24 mesh slots now proven.** `src/data/customize-wiring.ts`:
`fit?: 'head' | 'body' | 'limb'`.

## Proof

- **Harness:** 160 passed / 9 failed — the 9 are exactly PS-2's baseline
  pre-existing catalog-data failures. **All 28 PS-3 checks pass.**
- **Browser proof, final bytes (125,590-byte script):** limb 3/3, morph 10/10,
  morph05 2/2, sculpt 6/6, hair 2/2, bron 1/1 — all batches exit 0.
- **Morph loop (clean 0→1.0):** TIGHTS x ±0.233→±0.241, z −0.157..0.176→
  −0.203..0.226, tracking the morphed body (x ±0.86→±0.89). Dose-response
  monotonic (w0.5: ±0.237, z −0.178..0.201). The blend GLB SHIPS with
  Body_Tensai at 0.5 — the batch zeroes it first for a clean baseline.
- **Hardest case, KNEE_PADS on morphed Tensai (dressed leg):** two clean white
  pads, R x −0.252..0.006, y 0.436–0.732, z −0.157..0.153, no tights
  poke-through in bind or posed. Each pad's x-range extends 6mm past the
  midline at the top rim (the dressed thighs meet there); the pads stay
  ~12mm apart and render as two separate pads with a visible gap.
- **Albert (no regression):** knee R x −0.259..−0.007 (no midline cross),
  y-centre 0.582 = J_Knee; elbow clean, no puffiness from the 12mm clearance.
- **ELBOW_PADS on Tensai:** pads stay hidden under the jacket sleeves (correct
  layering). The black lump at the elbow in the close-up is Sting's own sleeve
  fold — proven by a hide-the-pads control render (pixel-identical with the
  pads hidden).
- **Bron JACKETS on Tensai:** PASS bind + posed — the clean JACKETS visual
  under morph (spiked shoulders, fitted sleeves, open-front panels clean).
- Per-slot report: `docs/2k26-customize/PS3-SLOT-PROOF.md` (in the PR).
  Renders: 62 `ps3-*.png` in `docs/2k26-customize/renders/` (in the PR).

## Known limits (NOT PS-3 scope, carried forward)

- **#306 per-height-band scaling** (PS-2 handoff item 2, confirmed worse under
  morph): the CM Punk JACKETS chest panels sink into the broader morphed chest
  (fit scales by arm span, not chest width); BOTTOMS front thigh panels sink
  into the morphed thighs (per-axis scale doesn't track local thigh growth +
  the push-out skips two-column leg bands). Mechanism + bounds pass; the
  visual fix is per-band chest/thigh scaling — PS-6 or a dedicated lane.
- **swapHair hides only the same-named mesh** (PS-2 handoff item 3): M_Hair2
  stays visible. Untouched.
- **Sculpt renders in the PR are from run 2** (5mm clearance): the sculpt limb
  slots' pads grow ~7mm under the final 12mm clearance. Mechanism identical;
  re-run the sculpt batch if pixel-exact renders matter.
- **Melissa blend unused**: the secondary morph target (Body_Chyna, ±1.7cm,
  subtle) was prepared but the Tensai blend (±6.9cm) decided everything.
  Available in `assets/glb/target_melissa_blend.glb` for a female-target pass.

## Files in the PR (71)

- `tools/bricks-2k26/BANNON_CUSTOMIZE.html` v1.3.0 + both engine copies (spliced)
- `assets/creation/wwe2k26-customize-slots.json`
- `src/data/customize-wiring.ts`, `tools/customize/harness.cjs`
- `docs/CUSTOMIZE-API.md`, `docs/2K26-CUSTOMIZE.md`,
  `docs/2k26-customize/PS3-SLOT-PROOF.md`, 62 renders
- NOT touched: `BANNON_BODY_MORPHS.html` (morph-aware fit is all in CUSTOMIZE)

## Workdir contents (for the next lane)

- `BRIEF.md`, `BANNON_CUSTOMIZE.html` (edited brick), `wwe2k26-customize-slots.json`
- `proof/` — `ps3-proof.html/js`, `shoot-ps3.cjs` (batches: smoke, limb, morph,
  morph05, sculpt, hair, bron, all), `diag-knee.cjs`, `diag-hide-tights.cjs`,
  `diag-hide-elbowpad.cjs`, `sculpt.js` (verbatim SCULPT module), `brick.js`,
  `bodymorphs.js`, `vendor/` (three + GLTFLoader)
- `assets/glb/` — targets (Albert, Astrid, Kelly, Tensai blend, Melissa blend)
  + all PS-2 donors + Bron jacket donor (symlinks to real files)
- Push scripts (workdir root): `fetch_base.py`, `splice.py`, `api_push.py`,
  `create_pr.py`, `COMMIT_MSG.txt`, `PR_BODY.md`, `api_tree/` (base @
  92c59826), `push.log`
- `renders/` — 62 ps3-*.png + the diag renders (renamed to ps3-* so the push
  glob catches them)
- `docs/` — the two edited docs + `2k26-customize/PS3-SLOT-PROOF.md`
- `tools/customize/harness.cjs` — the edited harness
