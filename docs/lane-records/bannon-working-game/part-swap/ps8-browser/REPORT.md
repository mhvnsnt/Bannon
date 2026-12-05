# PS-8 REPORT — 54-category part browser + placement offsets + layer-stack UI

**Lane:** PS-8 (`ps8-browser/`), subagent session `2b16e21e`
**Date:** 2026-11-23 (evening EST)
**PR:** [#516](https://github.com/mhvnsnt/Bannon/pull/516) — OPEN, mergeable, 1 commit, 11 files, +2559/−567
**Branch:** `muse/partswap-ps8-browser` @ `0ce9fa457fa0be066e74cb3692b386a8b24ab8df`
**Base:** main @ `f32d408d51dfdc3ce25a81a98147a6a5b8539a55` (#514 merge)
**Do NOT merge from here** — parent merges after verification.

## What it is

The visible payoff of the universal part swapper Mars ordered 2026-11-23 14:42.
Every picker in the creation suite now browses the real 14,440-part 2K26 catalog
instead of the hardcoded placeholder lists. Three new components + the face/attire
panels + the three body screens rewritten on the catalog, and the serializer now
round-trips everything the UI can pick.

## Files (11)

| File | Change |
|---|---|
| `src/components/wwe2k/PartBrowser.tsx` | NEW (364 lines) — the browser |
| `src/components/wwe2k/PlacementPanel.tsx` | NEW (149 lines) — per-part offsets |
| `src/components/wwe2k/LayerStackPanel.tsx` | NEW (499 lines) — WH-style stack |
| `src/components/wwe2k/BodyPartsScreen.tsx` | rewritten (+278/−38) — 22 rows on the catalog |
| `src/components/wwe2k/UpperBodyScreen.tsx` | rewritten (+74/−85) — catalog rows |
| `src/components/wwe2k/LowerBodyScreen.tsx` | rewritten (+155/−135) — bottoms/tights/underwear/knee/socks/kickpads/boots |
| `src/pages/CreationSuite.tsx` | edited (+560/−212) — face + attire panels, Layer Stack view |
| `src/data/caw2k26.ts` | edited (+213/−67) — 54 partCounts, slot-status table, PartPlacement |
| `src/data/layers.ts` | edited (+196/−22) — category matching, stack ops, counters |
| `src/data/schemas.ts` | edited (+10) — `Caw2k26` + `EyeColor` on the save profile |
| `src/types/character.ts` | edited (+61/−8) — serializer round-trip |

## What the user sees

- **PartBrowser** — category tabs with live counts + status badges (PROVEN green /
  TEXTURE amber / UNMAPPED gray, with title tooltips), search across name/itemId/
  partId, sort (catalog order / A–Z / part number), 50-per-page paging, single- and
  toggle-select modes, a None row, and the legacy options kept alongside the catalog.
- **Face panels** — head shape/other, eyes, brows, lashes, lips, teeth; scars +
  blemishes as toggles with live counts and NO /3 cap; face paint + make-up; hair +
  facial hair (goatee/mustache/sideburns tabs) + shave designs + two-tone + a primary
  hair-colour picker (needed for Big Cash's gray).
- **Body screen** — 22 rows: 14 sliders incl. the 6 new split-region sliders
  (back, buttocks, upper/lower arms, upper/lower legs), skin colour, skin texture,
  body hair, body paint, veins, and a Body Layers stack row.
- **Attire screens** — tops, tops 2 (brassiere), jackets, outfits, elbow pads;
  bottoms, tights, underwear, knee pads L/R, socks, kickpads, boots; headwear,
  masks, accessories (8 categories). The old row-click-immediately-wears behaviour
  is gone — rows open the picker; picking applies.
- **LayerStackPanel** — the stack for the selected surface: delete, hide/show,
  recolor, layer up/down, embedded PlacementPanel for mesh layers. Header shows
  "n layers · 2K: 40" (body) / "2K: 60" (attire) with an explicit note that Bannon
  does not cap layers — the 2K numbers are reference only, never enforced (NO CAPS).
- **PlacementPanel** — 9 sliders (position ±0.5 m, rotation ±180°, scale 0.5–2×)
  + Reset + an honest note that the offsets save and reload but the engine does not
  apply them yet (CUSTOMIZE v1.4.0 has no placement-offset API).

## Design decisions (the load-bearing ones — full list in DESIGN.md)

1. **NO CAPS overrides "layer stack enforces 60/40."** The brief's 60/40 is
   displayed as reference only; nothing enforces it. Same for the scars "0/3" label.
2. **Unproven slots are SHOWN with badges, never hidden.** 25 proven (mesh) /
   23 mechanism (texture) / 6 unmapped (BODY_TYPE, HEAD_TYPE, CASTextures,
   SkinColors, HORN, KICKPADS). The table lives in `caw2k26.ts`, cited to the
   merged slots JSON + PS-2 #483; PS-9 keeps it in sync.
3. **Category matching uses the FULL category prefix** (`<idPrefix><category_lower>_`),
   not the bare idPrefix — 13 prefixes are shared across categories. Two true
   collisions need exclusion: UNDERWEAR vs UNDERWEAR_DESIGN, MASK vs MASK_DESIGN.
4. **Teeth/scars/blemishes stay as the profile already stores them** (string /
   string[]), round-tripped via EquippedItems (`teeth_`/`scar_`/`blemish_`) — the
   wiring doc's "add teeth?: FEquippedItem" was written blind; the fields exist.
5. **SkinColors → `torso.base`; CASTextures → new `bodyDetail.skinTexture`.**
   The caw2k26 table lists both as torso.base — they'd fight over one slot.
6. **EYELASHE → `face.eyelashes`** (native string, now round-tripped);
   **EYE → new `faceExtras.eyes`** (`face.eyes` is morph numbers, no part slot).
   `faceExtras.eyelashes` dropped (superseded).
7. **Layer-stack UI operates on the profile's equipped items directly**
   (LayerOrder = stack order, Opacity = hide, ColorOverride = recolor), NOT via the
   LayerStack model (lossy bridge, no numeric placement). Move reassigns LayerOrder
   1..n globally across the stack (fixes the all-`LayerOrder: 1` default tie).
8. **Placement offsets in `caw2k26.placement` keyed by itemId**, WH offsets shape
   `{position:[x,y,z], rotation:[x,y,z], scale:[1,1,1]}`. Persist + re-apply =
   save-profile round-trip. Engine application is a follow-up.
9. **Legacy options KEPT alongside catalog pickers** (wiring doc §1.6 "extend").
   Picking a catalog part replaces the legacy item in that slot.
10. **Out of scope:** face morph sliders (no onChange today), Model/MixParts panels
    (frontend lane), ThreePreview (doesn't read profile parts — browser is
    profile-level; engine application is the loader/brick's job).

## Proof

### Static
- `tsc --noEmit` clean on all six pure-TS modules (`caw2k26.ts`,
  `caw2k26-parts.ts`, `caw2k26-parts-wiring.ts`, `schemas.ts`, `layers.ts`,
  `character.ts`).
- All 13 TSX files transpile via esbuild (syntax + JSX OK), incl. the
  2,365-line CreationSuite.

### Logic harness — `proof/logic.ts`, 75/75 PASS
Catalog totals (54 categories / 14,440 parts, wiring counts match the table);
slot table 25/23/6 + per-category checks; category matching incl. both collisions
+ legacy-id non-match; `setCategoryItem` (replace/keep/clear/legacy); stack ops;
counters; new-save round-trip (teeth, lashes, scars, blemishes, eye color,
6 sliders, outfit→upperBody, socks→footwear, faceExtras, twoTone, skinTexture,
placement); old-save round-trip (defaults: teeth `'clean'`, lashes `'standard'`,
scars empty, eye color `'#ff0000'`, sliders 50, no caw2k26); part lookup by itemId.

### Category coverage — 54/54
Static check over every `PartBrowser categories={[...]}` prop + BodyPartsScreen
row configs: every one of the 54 table categories is reachable from a browser in
the UI; none missing, none named that isn't in the table.

### Playwright proof — 17 screenshots, all eye-checked
Harness (`proof/`) bundles the real CreationSuite with esbuild (heavy creators +
ThreePreview + supabase/firebase stubbed), serves it, and drives it in Chromium.
The run scripts a **Big Cash build** — BOTTOMS pants + OUTFITS singlet + JACKETS
vest on entrance slot 1 + HAIR + gray `#808080` hair colour + a scar + a +0.05 m
X placement offset on the top — clicks Save, reads `localStorage['customSuperstar']`,
asserts, reloads, and re-verifies the picks persist.

**8/8 save checks PASS** (bottoms, outfit, top, hair, scar in EquippedItems;
jacket on entrance1; hair colour gray 0.502; placement offset stored). The save
JSON (`proof/big-cash-save.json`) shows the real ids:
`shirt_2k26_tops_1`, `outfit_2k26_outfits_2`, `lower_2k26_bottoms_1`,
`hair_2k26_hair_1` (gray), `scar_2k26_scars_3`, entrance1
`jacket_2k26_jackets_1`, `Caw2k26.placement['shirt_2k26_tops_1'].position
[0.05, 0, 0]`.

Screenshots (`proof/shots/`): 01 menu · 02 hair browser (734 parts, PROVEN) ·
03 hair search ('12' → 83 matches) · 04 paging · 05/05b scars (1 layer, no cap) ·
06 makeup · 07 head & face (HEAD SHAPE UNMAPPED, HEAD OTHER TEXTURE) · 08 body ·
09 body stack (1 layer · 2K: 40, scar row) · 10 body type (125 parts, UNMAPPED) ·
11 upper tops · 12 lower bottoms (946 parts, legacy trunks current) ·
13 layer stack (3 layers · 2K: 60, Hide/recolor/up-down/delete) ·
14/14b placement (OFFSET STORED, X 0.050 m) · 15 Big Cash hair (Hair #1 + #808080) ·
16 reloaded menu · 17 reloaded Upper Body (Tops #1 still selected after reload).

Console noise in the run: 3 failed resource loads — an Unsplash background image
(blocked by the sandbox proxy) + favicon 404. Pre-existing external assets, not
PS-8 code; verified by a request probe.

### CI on the PR
PR-scoped checks (validate, integration, instruction-gate, guard, gate, integrity,
deletion-guard, Build Node.js Backend, Verify Unreal Module Wiring) fail on the PR
head — but the IDENTICAL profile fails on the #514 head (merged) and on main
itself. Repo-wide CI failures, not caused by this change. PR is `mergeable: true`.

## Known limits / follow-ups (not blockers)

- **Engine-side offset application** — offsets persist and re-apply at the profile
  level; CUSTOMIZE v1.4.0's `setPart` takes no offsets, so nothing moves the part
  in the engine yet. The UI says so. Follow-up brick work.
- **Beards are PS-7** — 0 beard meshes; beards are baked into head+face texture.
  The facial-hair browsers (GOATEE/MUSTACHE/SIDEBURNS) are texture-mechanism
  pickers; PS-7 owns the real beard path. Big Cash's gray beard is PS-7's
  acceptance case.
- **ThreePreview doesn't read profile parts** — the browser is profile-level; the
  3D preview showing picked parts is the loader/brick's job (same as before PS-8).
- **Part names are ID-only** ("Tops #1") except 16 CASTextures slot names — that's
  the catalog data, not a UI gap. No names exist to show.
- **`reorderEquippedItem` is dead code** (no call sites) — the LayerStackPanel
  needs cross-list reassignment and has its own `moveLayer`. Kept as a tested
  single-list helper.
- **CHEST shows "1 PART(S)" on the default profile** — the zone count counts a
  non-default slider as a part (pre-existing rule); John Bannon's default chest
  slider is off-default. Not a bug.
- **"1 LAYERS" grammar** in the scars/blemishes labels was fixed to "1 layer"
  before the final proof run.

## Harness notes (for the next lane that drives this UI)

- K2 lists are pick-or-open: first click selects, second opens. `rowButton` must
  match the label span exactly; gate the second click on an `expectText` marker
  that appears ONLY at the destination — row sublabels contain the destination's
  words ('Head Shape', '2K: 60'), which silently skips the second click.
- `goBack` must click the LAST 'Back'-matching button (the shell's B prompt):
  content holds its own Back buttons ('Back to Face', and the Body screen's
  'Back' row).
- PartBrowser grid buttons contain two spans (name + `#partId`), so button text
  reads e.g. `Tops #1#1` — match on the name span.
- `goBack` from `cawSection='body'` falls through to the menu; there is no
  renderBackButton on the Body screen, only the B prompt.
