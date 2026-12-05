# PS-8b design note — creator 2K26 presentation

Mars's order (2026-11-23 ~19:17, on the PS-8 hair-browser proof shot):
legacy/procedural listed FIRST and one SELECTED, preview an empty stub,
parts tiny text-only rows. Must look like WWE 2K26's menus.

## Verified facts the design rests on

- `PartBrowser` renders the LEGACY section ABOVE the catalog grid (after the
  None row). 9 call sites pass legacyOptions — moving the block inside
  PartBrowser fixes all of them at once.
- Defaults that are legacy ids: hair `'hair_short'` (character.ts:329
  createDefaultProfile, :268 fromSaveProfile fallback, CreationSuite:739/755
  clear paths), teeth `'clean'`, eyelashes `'standard'`. Facial hair default
  `'none'` is already right. Body template `'heavyweight_A'` stays (BODY_TYPE
  is unmapped — no 2K26 part to default to); its None row gets labeled.
- First catalog part WITH a partId per category (verified in
  caw2k26-parts.ts; rec 0 is hash-only for TEETH/EYELASHE):
  HAIR #1 `hair_2k26_hair_1`, TEETH #1 `teeth_2k26_teeth_1`,
  EYELASHES #1 `lash_2k26_eyelashe_1`.
- NO part→mesh join exists for catalog parts (partfit decode REPORT §12.3:
  aux u64s don't match bf01/bf03 catalogs; the bakedfile02 catalog is the
  missing step). Per-catalog-part pictures are IMPOSSIBLE from data in hand
  — any assignment would be a guess. Honest visuals come from DONOR GLBs
  (152 M_Hair donors, 83 distinct characters) + PS-7's beard PNGs.
- The brick (CUSTOMIZE v1.5.0) is the only thing that can put a hair/beard
  on a model: setHair(f, donorUrl), setColor(f, 'HAIR', hex),
  addBeard(f, style, {color, opacity}). Beard styles: full/goatee/mustache/
  sideburns, PNGs at assets/creation/beards/beard_*_punk.png (in repo).
- ThreePreview must use the GLOBAL THREE (r128, window.THREE) — the same
  instance as the brick + engine. An npm `three` import would be a second
  instance and the brick's ops on the preview model would break. The current
  component's `import * as THREE from 'three'` is replaced by window.THREE.
- K2Shell's left panel is a fixed 440px + px-6 padding — at 412px it
  overflows and crushes the preview. Mobile needs stacked layout.
- The React app has no working vite build in-repo (root package.json is the
  daemon; no react/three deps) and the deploy does not build it — the proof
  harness (esbuild, own package.json) is the build. Out of scope to fix;
  noted in the handoff.

## Design

1. LEGACY LAST: legacy block moves after the pager in PartBrowser. Defaults
   become the first real 2K26 part (hair/teeth/lashes) or NONE (facial hair,
   paint, headwear, masks, accessories). Legacy options stay for old
   profiles, at the bottom, still labeled LEGACY.
2. DONOR HAIR GALLERY: visual tiles (rendered from donor GLBs on the
   PS-3 Albert target via the brick's setHair) above the HAIR catalog.
   Picking one stores `hair_donor_<character>` (round-trips: 'hair_'
   prefix). The 734-part catalog stays below, text rows — no honest picture
   exists for catalog parts until the bf02 catalog lands (routed follow-up).
3. FACIAL HAIR VISUAL: 4 style tiles (PS-7 PNGs) above the picker; every
   catalog row shows its category's swatch (GOATEE→goatee PNG, etc.).
   Style picks store `beard_style_<style>`; catalog picks map to their
   category's addBeard style in the preview. New Beard Colour input
   (mirrors Hair Colour) — the UI had no way to set beard colour.
4. PREVIEW: ThreePreview rewritten — loads the real GLB (active attire
   model's GLB, else BANNON_rigged.glb), applies hair (donor via setHair,
   colour via setColor) + beard (addBeard) through the brick. Catalog hair
   picks can't be applied (no mesh) — the preview keeps the model's own
   hair and says so in a caption. No brick / no THREE / load failure → an
   honest text state, NEVER a procedural stand-in (the cylinder+sphere is
   deleted).
5. MOBILE: K2Shell stacks below md — preview on top (300px), panel
   full-width below. PartBrowser tiles get bigger (image area + text-sm).

## Proven 2026-11-24 (probe3): setHair "succeeds" but MISPLACES on the Tripo rig

The design assumed setHair would FAIL on the Bannon model (no J_Head).
Wrong: the brick reports `{ok:true, meshes:["M_Hair"]}` and the hair mesh
IS copied — but placed at 2K26 head height (bbox y 1.384–1.97) on a model
whose head top is y 0.94 (the Tripo model is centred at the origin, feet
at −0.94). The hair floats 0.5m above the head, invisible in frame, with
no failure reported. The preview now VERIFIES placement after setHair
(`hairPlacementOk`: the copied hair's centre must be within 0.4m of the
head point = top of the body box, hair meshes excluded) and resets +
reports honestly on a miss. addBeard, by contrast, fails cleanly on
Bannon (`no-head-mesh`, before any compositing — no side effects; the
silver face in the probe shot is Bannon's own face texture).

## Proven 2026-11-24 (probe2): the RAF loop starves the main thread

A trivial `page.evaluate(() => 1+1)` took 15–23s with the preview
rendering at a fixed 20fps under SwiftShader — that, not any app bug, is
why the proof run's clicks and waits kept timing out (the Back navigation
itself always worked; it just took ~90s to become observable). The preview
now paces adaptively: the next frame waits max(50ms, last render time)
after the last render finished, so rendering never takes more than ~half
the main thread; rotation scales with elapsed time so turntable speed is
constant at any frame rate. On a real phone GPU (16ms frames) this runs at
20fps; under SwiftShader it degrades gracefully instead of hanging the UI.
