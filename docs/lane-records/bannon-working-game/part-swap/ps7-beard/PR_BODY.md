# PS-7: texture beard via head/face — `addBeard` (CUSTOMIZE v1.5.0)

Part-swap program, lane PS-7. Base: `main` (#514 PS-6 + #516 PS-8
merged; every file touched here is byte-identical between the PS-6
branch head and main).

## What it does

**Beards are NOT parts.** The 122 facial-hair jtable entries (GOATEE
53 + MUSTACHE 43 + SIDEBURNS 26) are all texture-mechanism,
`FACIAL_HAIR_FULL_BEARD` has no jtable, and a mesh-name sweep across
six GLBs found zero beard meshes. 2K26 bakes the beard into the head
mesh + face texture — so the beard in Bannon is a composite layer on
`M_Head`, cut from CM Punk's real 2K26 face texture and tinted at
runtime. No new mesh slot invented.

- **`addBeard` / `removeBeard` / `getBeard` / `listBeardStyles`.**
  Four styles (`full`, `goatee`, `mustache`, `sideburns`), each a
  grayscale strand-pattern PNG under `assets/creation/beards/` + a
  fixed UV rect. The rect is shared across 2K26 `M_Head` meshes — all
  of them share one UV template (chin tip `(0.5, 0.997)`, nose tip
  `(0.5, 0.456)` on Punk, Goldust, Nash, Albert) — so the same rect
  lands on the same anatomy on every head, no per-head lookup. Color
  is a runtime tint by relative luminance (default Punk's natural
  brown `#ad715f`; Big Cash's gray is `#8a8378`). The beard layers
  UNDER face paint (base → beard → paint → logos).
- **`tools/customize/extract_beard.py`** builds the PNGs from Punk's
  `head_caruncle_color` (the repo's `cm_punk/default_attire.glb`
  texture is pixel-identical to the Pablo v3 donor). Region polygons
  read off a gridded crop by eye (programmatic RGB profiling fails on
  hairy textures — Hawk v4 lesson); strands are Punk's luminance;
  strength is darkness vs an inpainted skin field; lips excluded.
- **`M_Combinations` handling.** Bearded characters carry an
  `M_Combinations` mesh (Nash 5,456 verts, Punk 5,804, Albert 1,531)
  — 2K26's hair-shader facial-hair card, flat white in our pipeline
  (no hair shader — the Hawk face v4 defect). It covers the chin, so
  it hides the texture beard: `addBeard` hides it while a beard is
  on; `removeBeard` / `reset` restore it. It is the ONLY
  facial-hair-adjacent mesh in 2K26 and is NOT a beard donor —
  grafting it would reproduce the Hawk mustache-blob defect — so the
  mesh path (brief path b) is ruled out with evidence, and the
  texture path is the complete 2K26 mechanism.
- **State.** The beard is part of the saved state;
  `applyCustomization` re-applies it (re-hiding the card);
  `reset` clears it + restores the card.

## Proof

`docs/2k26-customize/PS7-BEARD-PROOF.md` + 11 renders, all
eye-checked. **Nash gray full beard (the acceptance case):** chin
delta 0.143, cheek 0.09, lip 0, forehead 0; front, 3/4, and posed
renders pass. Goatee (mustache + chin only, cheeks clean), layering
(red paint over the beard, beard at full strength outside it),
round-trip (save/reset/re-apply), and Albert (same rect on a
different head — chin 0.188, cheek 0.228) all pass, 0 assertion
failures.

Harness: **230 passed / 9 failed** — the 9 are the PS-2 baseline
catalog-data failures, zero regressions. 20 new PS-7 checks pass.
Also fixes the harness's stale paint-registry count (31 → 32; main's
registry gained `john_ford_stubble` after PS-6 ran).

## Files

- `tools/bricks-2k26/BANNON_CUSTOMIZE.html` (v1.4.0 → v1.5.0) +
  spliced into `BANNON_v150.html` + `BANNON_v150.src.html`
  (byte-identical blocks, verified by `splice.py`)
- `tools/customize/harness.cjs` (20 beard checks + registry-count fix)
- `tools/customize/extract_beard.py` (new)
- `assets/creation/beards/beard_{full,goatee,mustache,sideburns}_punk.png` (new)
- `docs/2K26-CUSTOMIZE.md`, `docs/CUSTOMIZE-API.md` (beard API + PS-7 section)
- `docs/2k26-customize/PS7-BEARD-PROOF.md` (new) + 11 renders

## Known limits

- On heads whose beard is BAKED into the texture (Nash's circle
  goatee), the new beard layers OVER the baked beard — the dense core
  covers it (same caveat as face paint on baked-paint heads).
- All four styles are cut from Punk's beard; other donors are future
  extractor runs, not new code.
- Tint is hex-only in v1.
